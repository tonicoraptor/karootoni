package es.toni.karoo

import android.content.Context
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.RideState
import io.hammerhead.karooext.models.StreamState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Calcula cada segundo, mientras la salida graba:
 *  - W' balance con el modelo diferencial de Skiba (Froncioni-Skiba-Clarke).
 *  - Desacople potencia/pulso (Pw:HR) de la primera mitad frente a la segunda,
 *    descartando los primeros minutos de calentamiento.
 *
 * Vive mientras vive el servicio de la extensión, así que sigue calculando
 * aunque el campo no esté en la página que tienes delante.
 */
object RideEngine {
    private val _wbalKj = MutableStateFlow<Double?>(null)
    private val _wbalPct = MutableStateFlow<Double?>(null)
    private val _decoupling = MutableStateFlow<Double?>(null)
    val wbalKj: StateFlow<Double?> get() = _wbalKj
    val wbalPct: StateFlow<Double?> get() = _wbalPct
    val decoupling: StateFlow<Double?> get() = _decoupling

    // Últimas lecturas de los sensores y cuándo llegaron
    @Volatile private var power = 0.0
    @Volatile private var powerAt = 0L
    @Volatile private var hr = 0.0
    @Volatile private var hrAt = 0L
    @Volatile private var rideState: RideState = RideState.Idle

    // Parámetros (se leen de los ajustes al empezar cada salida)
    private var cp = Prefs.DEFAULT_CP.toDouble()
    private var wPrime = Prefs.DEFAULT_WPRIME.toDouble()
    private var warmupS = Prefs.DEFAULT_WARMUP_MIN * 60

    // Estado de la salida
    private var wbal = wPrime
    private var recordedS = 0
    // Sumas acumuladas de potencia y pulso tras el calentamiento (una por segundo válido)
    private val cumP = ArrayList<Double>()
    private val cumHr = ArrayList<Double>()

    private var started = false

    fun start(context: Context, karoo: KarooSystemService, scope: CoroutineScope) {
        if (started) return
        started = true
        val appContext = context.applicationContext
        reset(appContext)

        scope.launch {
            karoo.streamDataFlow(DataType.Type.POWER).collect { s ->
                if (s is StreamState.Streaming) {
                    s.dataPoint.singleValue?.let { power = it.toDouble(); powerAt = System.currentTimeMillis() }
                }
            }
        }
        scope.launch {
            karoo.streamDataFlow(DataType.Type.HEART_RATE).collect { s ->
                if (s is StreamState.Streaming) {
                    s.dataPoint.singleValue?.let { hr = it.toDouble(); hrAt = System.currentTimeMillis() }
                }
            }
        }
        scope.launch {
            karoo.consumerFlow<RideState>().collect { state ->
                // Salida nueva: de reposo a grabando
                if (rideState is RideState.Idle && state is RideState.Recording) reset(appContext)
                rideState = state
            }
        }
        scope.launch {
            while (isActive) {
                delay(1000)
                if (rideState is RideState.Recording) tick()
            }
        }
    }

    @Synchronized
    private fun reset(context: Context) {
        val prefs = Prefs(context)
        cp = prefs.cp.toDouble()
        wPrime = prefs.wPrime.toDouble()
        warmupS = prefs.warmupMin * 60
        wbal = wPrime
        recordedS = 0
        cumP.clear()
        cumHr.clear()
        publish()
    }

    @Synchronized
    private fun tick() {
        val now = System.currentTimeMillis()
        // Si el potenciómetro lleva más de 3 s callado, cuenta como 0 W (parado o sin señal)
        val p = if (now - powerAt <= 3000) power else 0.0
        val h = if (now - hrAt <= 3000) hr else 0.0

        // W' balance, paso de 1 s
        if (p > cp) {
            wbal -= (p - cp)
        } else {
            wbal += (cp - p) * (wPrime - wbal) / wPrime
        }
        if (wbal > wPrime) wbal = wPrime

        // Desacople: solo segundos con pulso válido, después del calentamiento
        recordedS++
        if (recordedS > warmupS && h > 40) {
            val lastP = if (cumP.isEmpty()) 0.0 else cumP[cumP.size - 1]
            val lastH = if (cumHr.isEmpty()) 0.0 else cumHr[cumHr.size - 1]
            cumP.add(lastP + p)
            cumHr.add(lastH + h)
        }
        publish()
    }

    private fun publish() {
        _wbalKj.value = wbal / 1000.0
        _wbalPct.value = 100.0 * wbal / wPrime
        _decoupling.value = computeDecoupling()
    }

    /** (EF1 - EF2) / EF1 × 100, con EF = potencia media / pulso medio. Necesita 20 min de datos. */
    private fun computeDecoupling(): Double? {
        val n = cumP.size
        if (n < 20 * 60) return null
        val half = n / 2
        val p1 = cumP[half - 1]
        val h1 = cumHr[half - 1]
        val p2 = cumP[n - 1] - p1
        val h2 = cumHr[n - 1] - h1
        if (h1 <= 0 || h2 <= 0 || p1 <= 0) return null
        val ef1 = p1 / h1
        val ef2 = p2 / h2
        return (ef1 - ef2) / ef1 * 100.0
    }
}
