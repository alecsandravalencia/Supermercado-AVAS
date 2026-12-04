package com.example.miprimeraaplicacion.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt


@Composable
fun rememberShakeDetector(
    enabled: Boolean,
    onShake: () -> Unit
): Boolean {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnShake by rememberUpdatedState(onShake)

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }

    val sensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    DisposableEffect(sensorManager, sensor, lifecycleOwner, enabled) {

        if (sensorManager == null || sensor == null || !enabled) {
            return@DisposableEffect onDispose { }
        }

        val listener = ShakeListener { currentOnShake() }

        fun startListening() {
            sensorManager.registerListener(
                listener,
                sensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        fun stopListening() {
            sensorManager.unregisterListener(listener)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> startListening()
                Lifecycle.Event.ON_STOP -> stopListening()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            startListening()
        }

        onDispose {
            stopListening()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return sensor != null
}

// Cuenta "sacudidas" fuertes: se necesitan 3 en menos de 1,2 segundos.
// Después de detectar una agitada hay una pausa de 2 segundos (evita disparos repetidos).
private class ShakeListener(
    private val onShake: () -> Unit
) : SensorEventListener {

    private var firstJoltTime = 0L
    private var lastJoltTime = 0L
    private var lastShakeTime = 0L
    private var joltCount = 0

    override fun onSensorChanged(event: SensorEvent) {
        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH

        // 1 g = reposo (solo gravedad). Una agitada fuerte supera con facilidad 2,5 g.
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce < SHAKE_THRESHOLD_G) return

        val now = event.timestamp / 1_000_000L

        if (now - lastShakeTime < COOLDOWN_MS) return
        if (now - lastJoltTime < MIN_TIME_BETWEEN_JOLTS_MS) return

        lastJoltTime = now

        if (joltCount == 0 || now - firstJoltTime > WINDOW_MS) {
            joltCount = 0
            firstJoltTime = now
        }

        joltCount++

        if (joltCount >= REQUIRED_JOLTS) {
            joltCount = 0
            lastShakeTime = now
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No necesitamos este dato.
    }

    private companion object {
        const val SHAKE_THRESHOLD_G = 2.5f
        const val MIN_TIME_BETWEEN_JOLTS_MS = 150L
        const val WINDOW_MS = 1_200L
        const val COOLDOWN_MS = 2_000L
        const val REQUIRED_JOLTS = 3
    }
}
