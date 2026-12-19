package es.toni.karoo

import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.KarooExtension
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class ToniExtension : KarooExtension("toni", "0.1") {
    private val karooSystem by lazy { KarooSystemService(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val types by lazy {
        listOf(
            WbalKjDataType(extension),
            WbalPctDataType(extension),
            DecouplingDataType(extension),
        )
    }

    override fun onCreate() {
        super.onCreate()
        karooSystem.connect { connected ->
            if (connected) RideEngine.start(this, karooSystem, scope)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        karooSystem.disconnect()
        super.onDestroy()
    }
}
