package es.toni.karoo

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("toni", Context.MODE_PRIVATE)

    var cp: Int
        get() = sp.getInt("cp", DEFAULT_CP)
        set(v) = sp.edit().putInt("cp", v).apply()

    var wPrime: Int
        get() = sp.getInt("wprime", DEFAULT_WPRIME)
        set(v) = sp.edit().putInt("wprime", v).apply()

    var warmupMin: Int
        get() = sp.getInt("warmup", DEFAULT_WARMUP_MIN)
        set(v) = sp.edit().putInt("warmup", v).apply()

    companion object {
        const val DEFAULT_CP = 270        // W, FTP de trabajo actual
        const val DEFAULT_WPRIME = 19000  // J
        const val DEFAULT_WARMUP_MIN = 10 // min que no cuentan para el desacople
    }
}
