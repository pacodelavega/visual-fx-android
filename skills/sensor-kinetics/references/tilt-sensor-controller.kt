package com.example.fx.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2

/**
 * Holds normalized tilt in [-1f..1f] for X (roll) and Y (pitch).
 *
 * IMPORTANT: Read [offset] ONLY inside draw-phase lambdas (`onDrawWithContent`, `onDrawBehind`)
 * or `Modifier.graphicsLayer { ... }` so sensor updates cause ZERO Compose recompositions.
 */
@Stable
class TiltState {
    private val _offset = mutableStateOf(Offset.Zero)
    val offset: Offset get() = _offset.value

    internal fun update(next: Offset) {
        if (abs(next.x - _offset.value.x) > 0.003f || abs(next.y - _offset.value.y) > 0.003f) {
            _offset.value = next
        }
    }

    fun setTouchOverride(normalized: Offset) {
        _offset.value = Offset(
            x = normalized.x.coerceIn(-1f, 1f),
            y = normalized.y.coerceIn(-1f, 1f),
        )
    }

    fun reset() {
        _offset.value = Offset.Zero
    }
}

/**
 * Lifecycle-aware motion controller with:
 * - TYPE_ROTATION_VECTOR -> TYPE_GRAVITY -> TYPE_ACCELEROMETER fallback chain
 * - Neutral holding-pose calibration + slow posture recentering
 * - EMA low-pass filtering + display-rate throttling
 * - Automatic unregister on ON_PAUSE, Display Always-On (AOD / Doze / Ambient), and immediate cutoff when [enabled] == false
 */
@Composable
fun rememberTiltState(
    enabled: Boolean,
    maxTiltDegrees: Float = 25f,
    smoothingAlpha: Float = 0.14f,
    minIntervalNanos: Long = 16_000_000L, // ~60 Hz cap
): TiltState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember { TiltState() }

    DisposableEffect(context, lifecycleOwner, enabled, maxTiltDegrees, smoothingAlpha, minIntervalNanos) {
        if (!enabled || isDisplayAlwaysOnOrNonInteractive(context)) {
            state.reset()
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.let { sm ->
            sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                ?: sm.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        }
        if (sensorManager == null || sensor == null) {
            state.reset()
            return@DisposableEffect onDispose {}
        }

        val maxRad = (maxTiltDegrees * PI / 180.0).toFloat().coerceAtLeast(0.1f)
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var neutralPitch: Float? = null
        var neutralRoll: Float? = null
        var smoothX = 0f
        var smoothY = 0f
        var lastDispatchNanos = 0L
        val effectiveAlpha = if (sensor.type == Sensor.TYPE_ACCELEROMETER) {
            (smoothingAlpha * 0.6f).coerceAtMost(0.10f)
        } else {
            smoothingAlpha
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.timestamp - lastDispatchNanos < minIntervalNanos) return
                lastDispatchNanos = event.timestamp

                val pitch: Float
                val roll: Float
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        pitch = orientation[1]
                        roll = orientation[2]
                    }
                    else -> {
                        val ax = event.values[0]
                        val ay = event.values[1]
                        val az = event.values[2]
                        val norm = kotlin.math.sqrt(ax * ax + ay * ay + az * az).coerceAtLeast(0.001f)
                        pitch = -asin((ay / norm).coerceIn(-1f, 1f))
                        roll = atan2(ax, az)
                    }
                }

                // Calibrate to user's natural holding posture on first sample, then gently recenter
                val refPitch = neutralPitch ?: pitch.also { neutralPitch = it }
                val refRoll = neutralRoll ?: roll.also { neutralRoll = it }
                neutralPitch = refPitch + (pitch - refPitch) * 0.004f
                neutralRoll = refRoll + (roll - refRoll) * 0.004f

                val rawX = ((roll - refRoll) / maxRad).coerceIn(-1f, 1f)
                val rawY = ((pitch - refPitch) / maxRad).coerceIn(-1f, 1f)

                smoothX += (rawX - smoothX) * effectiveAlpha
                smoothY += (rawY - smoothY) * effectiveAlpha
                state.update(Offset(smoothX, smoothY))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        var isRegistered = false
        fun register() {
            if (!isRegistered && !isDisplayAlwaysOnOrNonInteractive(context)) {
                neutralPitch = null
                neutralRoll = null
                isRegistered = sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        fun unregister() {
            if (isRegistered) {
                sensorManager.unregisterListener(listener)
                isRegistered = false
            }
        }

        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val displayListener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
            override fun onDisplayChanged(displayId: Int) {
                if (isDisplayAlwaysOnOrNonInteractive(context)) {
                    unregister()
                    state.reset()
                } else if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    register()
                }
            }
        }
        displayManager?.registerDisplayListener(displayListener, null)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> unregister()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }

        onDispose {
            displayManager?.unregisterDisplayListener(displayListener)
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
            state.reset()
        }
    }

    return state
}

/**
 * Hardware haptic primitives helper for tactile mechanical detents (Android 11+ with safe fallback).
 */
@Stable
class TactileHaptics(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val supportsLowTick: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            vibrator?.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK) == true

    private val supportsThud: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            vibrator?.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                VibrationEffect.Composition.PRIMITIVE_THUD,
            ) == true

    fun detentTick(enabled: Boolean, strength: Float = 0.38f) {
        if (!enabled || vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, strength.coerceIn(0.1f, 1f))
                .compose()
            vibrator.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        }
    }

    fun physicalSnap(enabled: Boolean) {
        if (!enabled || vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsThud) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.35f)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.55f, 12)
                .compose()
            vibrator.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        }
    }
}

private fun isDisplayAlwaysOnOrNonInteractive(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    if (powerManager?.isInteractive == false) return true

    val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY) ?: return false
    return when (display.state) {
        Display.STATE_DOZE,
        Display.STATE_DOZE_SUSPEND,
        Display.STATE_OFF,
        -> true
        else -> false
    }
}
