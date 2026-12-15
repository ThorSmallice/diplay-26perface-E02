package com.shilapi.xcertplay

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import com.geely.lib.oneosapi.input.IInputListener
import com.geely.lib.oneosapi.input.IInputManager
import com.shilapi.xcertplay.airplay.CarPlayMediaButton
import com.shilapi.xcertplay.network.GeelyHeadUnit

/**
 * Geely/Lynk steering-wheel media keys.
 *
 * The head unit maps the wheel's keys to vendor key codes and routes them only through its own input
 * stack - no standard Android KeyEvent is produced - so a media session or accessibility service
 * never sees them. Its input service (`com.geely.inputservice.InputService`) is exported and its
 * `registerListener` has no permission check, so we subscribe to the raw codes there (exactly how
 * the car's own `KeyInputController` does) and forward them to the active CarPlay session.
 *
 * With [AirPlayPersistence.loadCarBluetoothAudio] on, the car's own Bluetooth (AVRCP) control drives
 * the iPhone's music, so forwarding the media keys too would double-fire; only the microphone key is
 * registered then, for the long-press Siri shortcut.
 *
 * The microphone key's long press is answered by the car's HiCar app, which registers for the same
 * code and cannot be intercepted from here; disable HiCar over ADB if Siri should answer instead
 * (see docs/COMPATIBILITY.md).
 *
 * Silently does nothing off this head unit ([GeelyHeadUnit.detected]).
 */
internal object GeelyWheelKeys {
    private const val TAG = "DiPlay-GeelyWheel"
    private const val INPUT_PACKAGE = "com.geely.inputservice"
    private const val INPUT_CLASS = "com.geely.inputservice.InputService"

    private const val RETRY_MILLIS = 3_000L

    private val handler = Handler(Looper.getMainLooper())
    private var appContext: Context? = null
    private var bound = false
    private var manager: IInputManager? = null
    private var listener: IInputListener? = null
    private var registeredCodes: IntArray = intArrayOf()
    private var lastEvent = "none"
    private var eventCount = 0L
    private var lastBindError = "none"

    /** Binds while a CarPlay session is active; safe to call repeatedly. */
    @Synchronized
    fun start(context: Context) {
        if (!GeelyHeadUnit.detected) return
        appContext = context.applicationContext
        if (bound) return
        bindLocked()
    }

    /** Unbinds when the CarPlay session ends. */
    @Synchronized
    fun stop() {
        listener?.let { registered ->
            val packageName = appContext?.packageName ?: return@let
            runCatching { manager?.unregisterListener(registered, packageName) }
        }
        listener = null
        manager = null
        registeredCodes = intArrayOf()
        handler.removeCallbacksAndMessages(null)
        val context = appContext
        if (bound && context != null) runCatching { context.unbindService(connection) }
        bound = false
    }

    private fun bindLocked() {
        val context = appContext ?: return
        val intent = Intent().setComponent(ComponentName(INPUT_PACKAGE, INPUT_CLASS))
        bound = runCatching { context.bindService(intent, connection, Context.BIND_AUTO_CREATE) }
            .getOrDefault(false)
        lastBindError = if (bound) "none" else "bindService returned false"
        Log.i(TAG, "bind geely input service requested=$bound")
        WheelKeyLog.note("Geely wheel input bind requested=$bound target=$INPUT_PACKAGE/$INPUT_CLASS")
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val context = appContext ?: return
            val input = IInputManager.Stub.asInterface(service)
            val registered = object : IInputListener.Stub() {
                override fun onKeyCodeEvent(keyCode: Int, event: Int, softKeyFunction: Int) {
                    noteEvent("keyCodeEvent", keyCode, event, softKeyFunction)
                }
                override fun onShortClick(keyCode: Int, softKeyFunction: Int) {
                    noteEvent("shortClick", keyCode, -1, softKeyFunction)
                    forward(keyCode)
                }
                override fun onHoldingPressStarted(keyCode: Int, softKeyFunction: Int) {
                    noteEvent("holdStart", keyCode, -1, softKeyFunction)
                }
                override fun onHoldingPressStopped(keyCode: Int, softKeyFunction: Int) {
                    noteEvent("holdStop", keyCode, -1, softKeyFunction)
                }
                override fun onLongPressTriggered(keyCode: Int, softKeyFunction: Int) {
                    noteEvent("longPress", keyCode, -1, softKeyFunction)
                    Log.i(TAG, "long press key=$keyCode func=$softKeyFunction")
                    // The microphone key's long press: Siri, once the car's HiCar app is disabled.
                    if (keyCode == GeelyWheelKeyCodes.KEY_VOICE_ASSIST) {
                        Log.i(TAG, "Siri requested=${CarPlayMediaKeys.onExternalSiriKey()}")
                    }
                }
                override fun onDoubleClick(keyCode: Int, softKeyFunction: Int) {
                    noteEvent("doubleClick", keyCode, -1, softKeyFunction)
                }
            }
            synchronized(this@GeelyWheelKeys) {
                manager = input
                listener = registered
            }
            runCatching {
                // With CarPlay audio on the car's Bluetooth, the head unit's own AVRCP already drives
                // the iPhone's music, so forwarding play/pause and skip over iAP2 as well would
                // double-fire. Keep only the microphone key (long press -> Siri) then.
                val bluetoothAudio = AirPlayPersistence.loadCarBluetoothAudio(context)
                val codes = GeelyWheelKeyCodes.registeredCodes(bluetoothAudio)
                registeredCodes = codes
                if (bluetoothAudio) {
                    Log.i(TAG, "car Bluetooth audio on: media keys pass to the head unit, only the Siri key is wired")
                }
                input.registerListener(registered, context.packageName, codes)
                codes
            }
                .onSuccess { Log.i(TAG, "registered for wheel key codes=${it.joinToString()}") }
                .onFailure {
                    lastBindError = "registerListener ${it.javaClass.simpleName}"
                    WheelKeyLog.note("Geely wheel registerListener failed ${it.javaClass.simpleName}")
                    Log.w(TAG, "registerListener failed", it)
                }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            val retry: Boolean
            synchronized(this@GeelyWheelKeys) {
                manager = null
                listener = null
                retry = appContext != null
            }
            if (retry) {
                // The car service is persistent; rebind shortly after an unexpected drop.
                handler.postDelayed({
                    synchronized(this@GeelyWheelKeys) {
                        if (appContext != null && manager == null) {
                            bound = false
                            bindLocked()
                        }
                    }
                }, RETRY_MILLIS)
            }
        }
    }

    private fun forward(keyCode: Int) {
        val index = when (keyCode) {
            GeelyWheelKeyCodes.KEY_PLAY_PAUSE -> CarPlayMediaButton.PLAY_PAUSE
            GeelyWheelKeyCodes.KEY_NEXT -> CarPlayMediaButton.NEXT
            GeelyWheelKeyCodes.KEY_PREVIOUS -> CarPlayMediaButton.PREVIOUS
            else -> return
        }
        CarPlayMediaKeys.onExternalMediaKey(index)
    }

    @Synchronized
    fun report(): String = "Geely wheel input: detected=${GeelyHeadUnit.detected} " +
        "serviceInstalled=${runCatching { appContext?.packageManager?.getPackageInfo(INPUT_PACKAGE, 0) != null }.getOrDefault(false)} " +
        "bindRequested=$bound connected=${manager != null} registered=${registeredCodes.joinToString().ifEmpty { "none" }} " +
        "callbacks=$eventCount last=$lastEvent error=$lastBindError"

    @Synchronized
    private fun noteEvent(kind: String, keyCode: Int, event: Int, softKeyFunction: Int) {
        eventCount++
        lastEvent = "$kind key=$keyCode event=$event function=$softKeyFunction"
        WheelKeyLog.note("Geely wheel $lastEvent")
    }
}
