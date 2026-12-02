package com.tarsislimadev.android.radio.app.fm

import android.content.Context
import android.content.pm.PackageManager
import java.lang.reflect.Method
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FmReceiverImpl private constructor(
    private val context: Context,
    private val backend: FmReceiverBackend
) : FmReceiver {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _isEnabled = MutableStateFlow(false)
    override val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

    private val _currentFrequency = MutableStateFlow<Double?>(null)
    override val currentFrequency: StateFlow<Double?> = _currentFrequency.asStateFlow()

    private val _signalStrength = MutableStateFlow(0)
    override val signalStrength: StateFlow<Int> = _signalStrength.asStateFlow()

    private val _state = MutableStateFlow(FmReceiverState.Disabled)
    override val state: StateFlow<FmReceiverState> = _state.asStateFlow()

    override val isSupported: Boolean = backend.isSupported

    init {
        if (!isSupported) {
            _state.value = FmReceiverState.Unsupported
        }
    }

    override fun enable() {
        if (!isSupported) return
        scope.launch {
            withContext(Dispatchers.Main) { _state.value = FmReceiverState.Tuning }
            try {
                backend.enable()
                withContext(Dispatchers.Main) {
                    _isEnabled.value = true
                    _state.value = FmReceiverState.Enabled
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    _isEnabled.value = false
                    _state.value = FmReceiverState.Disabled
                }
            }
        }
    }

    override fun disable() {
        if (!isSupported) return
        scope.launch {
            backend.disable()
            withContext(Dispatchers.Main) {
                _isEnabled.value = false
                _currentFrequency.value = null
                _signalStrength.value = 0
                _state.value = FmReceiverState.Disabled
            }
        }
    }

    override fun tuneTo(frequency: Double) {
        if (!isEnabled.value || !isSupported) return
        scope.launch {
            withContext(Dispatchers.Main) { _state.value = FmReceiverState.Tuning }
            try {
                backend.tuneTo(frequency)
                withContext(Dispatchers.Main) {
                    _currentFrequency.value = frequency
                    _state.value = FmReceiverState.Enabled
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { _state.value = FmReceiverState.Enabled }
            }
        }
    }

    override fun seekUp() {
        if (!isEnabled.value || !isSupported) return
        scope.launch {
            withContext(Dispatchers.Main) { _state.value = FmReceiverState.Tuning }
            try {
                val freq = backend.seekUp()
                withContext(Dispatchers.Main) {
                    if (freq != null) _currentFrequency.value = freq
                    _state.value = FmReceiverState.Enabled
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { _state.value = FmReceiverState.Enabled }
            }
        }
    }

    override fun seekDown() {
        if (!isEnabled.value || !isSupported) return
        scope.launch {
            withContext(Dispatchers.Main) { _state.value = FmReceiverState.Tuning }
            try {
                val freq = backend.seekDown()
                withContext(Dispatchers.Main) {
                    if (freq != null) _currentFrequency.value = freq
                    _state.value = FmReceiverState.Enabled
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { _state.value = FmReceiverState.Enabled }
            }
        }
    }

    override fun scan(): Flow<List<Double>> = flow {
        if (!isEnabled.value || !isSupported) {
            emit(emptyList())
        } else {
            withContext(Dispatchers.Main) { _state.value = FmReceiverState.Scanning }
            try {
                val found = backend.scan()
                withContext(Dispatchers.Main) { _state.value = FmReceiverState.Enabled }
                emit(found)
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { _state.value = FmReceiverState.Enabled }
                emit(emptyList())
            }
        }
    }

    companion object {
        var enableVendorApis: Boolean = true

        fun create(context: Context): FmReceiver {
            val supported = context.packageManager.hasSystemFeature("android.hardware.fm_radio")
            val backend = if (supported && enableVendorApis) {
                VendorFmReceiverBackend.create(context) ?: StubFmReceiverBackend
            } else {
                StubFmReceiverBackend
            }
            return FmReceiverImpl(context, backend)
        }
    }
}

internal interface FmReceiverBackend {
    val isSupported: Boolean
    fun enable()
    fun disable()
    fun tuneTo(frequency: Double)
    fun seekUp(): Double?
    fun seekDown(): Double?
    fun scan(): List<Double>
}

internal object StubFmReceiverBackend : FmReceiverBackend {
    override val isSupported: Boolean = false
    override fun enable() {}
    override fun disable() {}
    override fun tuneTo(frequency: Double) {}
    override fun seekUp(): Double? = null
    override fun seekDown(): Double? = null
    override fun scan(): List<Double> = emptyList()
}

internal class VendorFmReceiverBackend private constructor(
    private val manager: Any?,
    private val fmRadioClass: Class<*>,
    private val context: Context
) : FmReceiverBackend {

    override val isSupported: Boolean = manager != null

    private fun hasFmPermission(): Boolean {
        return try {
            context.checkSelfPermission("android.permission.RECEIVE_FM_RADIO") == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            true
        }
    }

    private fun invoke(name: String, vararg args: Any?): Any? {
        if (manager == null) return null
        return try {
            val method = findMethod(name, args.size)
            if (method == null) return null
            method.isAccessible = true
            method.invoke(manager, *args)
        } catch (_: Exception) {
            null
        }
    }

    private fun findMethod(name: String, argCount: Int): Method? {
        return fmRadioClass.declaredMethods.firstOrNull { it.name == name && it.parameterCount == argCount }
    }

    override fun enable() {
        if (!hasFmPermission()) return
        invoke("open", null)
    }

    override fun disable() {
        invoke("close")
    }

    override fun tuneTo(frequency: Double) {
        invoke("tune", (frequency * 1000).toInt())
    }

    override fun seekUp(): Double? = (invoke("seekUp") as? Number)?.toDouble()
    override fun seekDown(): Double? = (invoke("seekDown") as? Number)?.toDouble()
    override fun scan(): List<Double> {
        return (invoke("scan") as? List<*>)
            ?.mapNotNull { it as? Number }
            ?.map { it.toDouble() }
            ?: emptyList()
    }

    companion object {
        fun create(context: Context): VendorFmReceiverBackend? {
            return try {
                val cls = Class.forName("android.media.FmRadioManager")
                val service = context.getSystemService("fmradio")
                if (service == null || !cls.isInstance(service)) null
                else VendorFmReceiverBackend(service, cls, context)
            } catch (_: Exception) {
                null
            }
        }
    }
}
