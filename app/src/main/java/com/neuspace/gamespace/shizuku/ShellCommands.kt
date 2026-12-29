package com.neuspace.gamespace.shizuku

import com.neuspace.gamespace.data.DisplayProfile
import com.neuspace.gamespace.data.GameProfile
import com.neuspace.gamespace.data.TouchProfile
import java.util.Locale

/**
 * Pure Kotlin (no Android imports) so it is unit-testable on the JVM.
 * Note: pointer_speed affects mouse/pointer only, NOT raw touch sensitivity.
 */
object ShellCommands {

    fun pointerSpeedCmd(value: Int): String =
        "settings put system pointer_speed ${value.coerceIn(-7, 7)}"

    fun longPressCmd(ms: Int): String =
        "settings put secure long_press_timeout ${ms.coerceIn(100, 1000)}"

    fun tapTimeoutCmd(ms: Int): String =
        "settings put secure tap_duration $ms"

    fun multiTouchTapCmd(ms: Int): String =
        "settings put secure multi_tap_timeout $ms"

    fun peakRefreshCmd(hz: Float): String =
        "settings put system peak_refresh_rate ${formatHz(hz)}"

    fun minRefreshCmd(hz: Float): String =
        "settings put system min_refresh_rate ${formatHz(hz)}"

    fun getPointerSpeedCmd(): String =
        "settings get system pointer_speed"

    fun getPeakRefreshCmd(): String =
        "settings get system peak_refresh_rate"

    fun applyProfileCmds(profile: GameProfile): List<String> =
        cmds(profile.touch, profile.display)

    fun revertCmds(original: TouchProfile, display: DisplayProfile): List<String> =
        cmds(original, display)

    // Fixed order: pointer -> long_press -> tap -> multi -> peak -> min (skip null display values).
    private fun cmds(touch: TouchProfile, display: DisplayProfile): List<String> =
        buildList {
            add(pointerSpeedCmd(touch.pointerSpeed))
            add(longPressCmd(touch.longPressTimeoutMs))
            add(tapTimeoutCmd(touch.tapTimeoutMs))
            add(multiTouchTapCmd(touch.multiTouchTapTimeoutMs))
            display.peakRefreshRateHz?.let { add(peakRefreshCmd(it)) }
            display.minRefreshRateHz?.let { add(minRefreshCmd(it)) }
        }

    private fun formatHz(hz: Float): String =
        String.format(Locale.US, "%.1f", hz)
}
