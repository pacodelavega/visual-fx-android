package com.example.fx.policy

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Unified degradation contract for tactile visual effects.
 *
 * - FULL: API 33+ AGSL shaders, sensor-driven lighting, and optional haptics.
 * - FALLBACK: Pure-Compose gradients, hairline bevels, and lightweight springs (API < 33 / low-RAM / power save).
 * - OFF: Static crafted surface with zero shaders and zero active motion sensors.
 */
enum class EffectTier {
    OFF,
    FALLBACK,
    FULL,
}

@Immutable
data class EffectsPolicy(
    val tier: EffectTier,
    val sensorsEnabled: Boolean,
    val hapticsEnabled: Boolean,
    val isAmbient: Boolean = false,
) {
    val allowsAgsl: Boolean get() = tier == EffectTier.FULL && !isAmbient
    val allowsFallbackFx: Boolean get() = tier == EffectTier.FALLBACK && !isAmbient
    val allowsSensors: Boolean get() = sensorsEnabled && tier != EffectTier.OFF && !isAmbient
    val allowsHaptics: Boolean get() = hapticsEnabled && tier != EffectTier.OFF && !isAmbient

    companion object {
        val StaticOff = EffectsPolicy(
            tier = EffectTier.OFF,
            sensorsEnabled = false,
            hapticsEnabled = false,
        )
    }
}

val LocalEffectsPolicy = staticCompositionLocalOf { EffectsPolicy.StaticOff }

/**
 * Resolves [EffectsPolicy] from user preferences, hardware capabilities, and system accessibility/power state.
 * Call inside the root theme composable and provide via `CompositionLocalProvider(LocalEffectsPolicy provides policy)`.
 */
@Composable
fun rememberEffectsPolicy(
    userEffectsEnabled: Boolean,
    userSensorsEnabled: Boolean = true,
    userHapticsEnabled: Boolean = true,
    isAmbient: Boolean = false,
    forceTierOverride: EffectTier? = null,
): EffectsPolicy {
    val context = LocalContext.current
    return remember(
        context,
        userEffectsEnabled,
        userSensorsEnabled,
        userHapticsEnabled,
        isAmbient,
        forceTierOverride,
    ) {
        resolveEffectsPolicy(
            context = context,
            userEffectsEnabled = userEffectsEnabled,
            userSensorsEnabled = userSensorsEnabled,
            userHapticsEnabled = userHapticsEnabled,
            isAmbient = isAmbient,
            forceTierOverride = forceTierOverride,
        )
    }
}

fun resolveEffectsPolicy(
    context: Context,
    userEffectsEnabled: Boolean,
    userSensorsEnabled: Boolean = true,
    userHapticsEnabled: Boolean = true,
    isAmbient: Boolean = false,
    forceTierOverride: EffectTier? = null,
): EffectsPolicy {
    if (isAmbient || !userEffectsEnabled || isSystemReduceMotionEnabled(context)) {
        return EffectsPolicy(
            tier = EffectTier.OFF,
            sensorsEnabled = false,
            hapticsEnabled = false,
            isAmbient = isAmbient,
        )
    }

    if (forceTierOverride != null) {
        val safeTier = if (
            forceTierOverride == EffectTier.FULL &&
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            EffectTier.FALLBACK
        } else {
            forceTierOverride
        }
        return EffectsPolicy(
            tier = safeTier,
            sensorsEnabled = userSensorsEnabled && safeTier != EffectTier.OFF,
            hapticsEnabled = userHapticsEnabled && safeTier != EffectTier.OFF,
            isAmbient = false,
        )
    }

    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    val isLowRam = activityManager?.isLowRamDevice == true
    val isPowerSave = powerManager?.isPowerSaveMode == true
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val tier = when {
        supportsAgsl && !isLowRam && !isPowerSave -> EffectTier.FULL
        else -> EffectTier.FALLBACK
    }

    return EffectsPolicy(
        tier = tier,
        sensorsEnabled = userSensorsEnabled && !isPowerSave,
        hapticsEnabled = userHapticsEnabled && !isPowerSave,
        isAmbient = false,
    )
}

private fun isSystemReduceMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale <= 0f
    } catch (_: Throwable) {
        false
    }
}
