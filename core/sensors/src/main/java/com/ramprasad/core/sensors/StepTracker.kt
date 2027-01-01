package com.ramprasad.core.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.*
import android.os.Build
import android.os.SystemClock

/** Prefer per-step events. Some devices expose only a cumulative counter. */
class StepTracker(context: Context, private val onProgress: (Int) -> Unit) : SensorEventListener {
    private val app = context.applicationContext
    private val sensors = app.getSystemService(SensorManager::class.java)
    private var walk: WalkProgress? = null

    companion object {
        private val types = listOf(Sensor.TYPE_STEP_DETECTOR, Sensor.TYPE_STEP_COUNTER)

        fun available(context: Context) =
            types.any {
                context.getSystemService(SensorManager::class.java).getDefaultSensor(it) != null
            }

        fun allowed(context: Context) =
            Build.VERSION.SDK_INT < 29 ||
                context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) ==
                    PackageManager.PERMISSION_GRANTED
    }

    /**
     * Start a new session on the main thread. Repeated starts keep the current count. Returns false
     * if permission or hardware is unavailable.
     */
    fun start(): Boolean {
        if (walk != null) return true
        if (!allowed(app)) return false
        val session = WalkProgress(SystemClock.elapsedRealtimeNanos())
        val registered =
            types.any { type ->
                val sensor = sensors.getDefaultSensor(type) ?: return@any false
                try {
                    sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL, 0)
                } catch (_: SecurityException) {
                    false
                }
            }

        if (registered) walk = session
        return registered
    }

    /** Stop listening and discard the baseline, including any queued callbacks. */
    fun stop() {
        walk = null
        sensors.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onSensorChanged(event: SensorEvent) {
        val total =
            if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) event.values[0].toLong() else null
        walk?.let { onProgress(it.record(event.timestamp, total)) }
    }
}
