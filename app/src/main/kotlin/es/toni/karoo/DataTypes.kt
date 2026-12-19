package es.toni.karoo

import android.content.Context
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.internal.ViewEmitter
import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.StreamState
import io.hammerhead.karooext.models.UpdateNumericConfig
import io.hammerhead.karooext.models.ViewConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Campo numérico que muestra un valor del motor; "--" mientras no hay dato. */
open class EngineDataType(
    extension: String,
    typeId: String,
    private val source: StateFlow<Double?>,
    private val format: String? = null,
) : DataTypeImpl(extension, typeId) {

    override fun startStream(emitter: Emitter<StreamState>) {
        val job = CoroutineScope(Dispatchers.IO).launch {
            source.collect { v ->
                emitter.onNext(
                    if (v == null) StreamState.NotAvailable
                    else StreamState.Streaming(DataPoint(dataTypeId, mapOf(DataType.Field.SINGLE to v)))
                )
            }
        }
        emitter.setCancellable { job.cancel() }
    }

    override fun startView(context: Context, config: ViewConfig, emitter: ViewEmitter) {
        // Formato con decimales prestado de un tipo nativo (por defecto el Karoo muestra enteros)
        format?.let { emitter.onNext(UpdateNumericConfig(formatDataTypeId = it)) }
    }
}

class WbalKjDataType(ext: String) :
    EngineDataType(ext, "wbal-kj", RideEngine.wbalKj, DataType.Type.INTENSITY_FACTOR)

class WbalPctDataType(ext: String) :
    EngineDataType(ext, "wbal-pct", RideEngine.wbalPct)

class DecouplingDataType(ext: String) :
    EngineDataType(ext, "decoupling", RideEngine.decoupling, DataType.Type.INTENSITY_FACTOR)
