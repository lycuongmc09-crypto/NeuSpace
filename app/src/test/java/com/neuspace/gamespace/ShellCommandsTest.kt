package com.neuspace.gamespace

import com.neuspace.gamespace.data.DisplayProfile
import com.neuspace.gamespace.data.Presets
import com.neuspace.gamespace.data.TouchProfile
import com.neuspace.gamespace.shizuku.ShellCommands
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellCommandsTest {

    @Test
    fun pointerSpeedClampsBelowRange() {
        val cmd = ShellCommands.pointerSpeedCmd(-99)
        assertTrue("cmd=$cmd must contain -7", cmd.contains("-7"))
        assertEquals("settings put system pointer_speed -7", cmd)
    }

    @Test
    fun pointerSpeedClampsAboveRange() {
        val cmd = ShellCommands.pointerSpeedCmd(99)
        assertTrue("cmd=$cmd must contain ' 7'", cmd.contains(" 7"))
        assertEquals("settings put system pointer_speed 7", cmd)
    }

    @Test
    fun peakRefreshFormat() {
        assertEquals(
            "settings put system peak_refresh_rate 120.0",
            ShellCommands.peakRefreshCmd(120f)
        )
    }

    @Test
    fun applyProfileCmdsOrderAndValuesForLienquan() {
        // Giá trị preset thật: pointer=3, longPress=250, tap=100, multi=150, peak=120.0, min=null.
        val cmds = ShellCommands.applyProfileCmds(Presets.LIENQUAN)

        assertEquals(
            listOf(
                "settings put system pointer_speed 3",
                "settings put secure long_press_timeout 250",
                "settings put secure tap_duration 100",
                "settings put secure multi_tap_timeout 150",
                "settings put system peak_refresh_rate 120.0"
            ),
            cmds
        )

        val pointerIndex = cmds.indexOfFirst { it.contains("pointer_speed") }
        val peakIndex = cmds.indexOfFirst { it.contains("peak_refresh_rate") }
        assertTrue("pointer (index=$pointerIndex) must come before peak (index=$peakIndex)",
            pointerIndex >= 0 && peakIndex >= 0 && pointerIndex < peakIndex)
        // min=null trong preset thật nên không được có lệnh min_refresh_rate.
        assertTrue(cmds.none { it.contains("min_refresh_rate") })
    }

    @Test
    fun revertCmdsUsesPassedOriginalValues() {
        val originalTouch = TouchProfile(
            pointerSpeed = -2,
            longPressTimeoutMs = 500,
            tapTimeoutMs = 80,
            multiTouchTapTimeoutMs = 200
        )
        val originalDisplay = DisplayProfile(
            peakRefreshRateHz = 90.0f,
            minRefreshRateHz = 60.0f
        )

        assertEquals(
            listOf(
                "settings put system pointer_speed -2",
                "settings put secure long_press_timeout 500",
                "settings put secure tap_duration 80",
                "settings put secure multi_tap_timeout 200",
                "settings put system peak_refresh_rate 90.0",
                "settings put system min_refresh_rate 60.0"
            ),
            ShellCommands.revertCmds(originalTouch, originalDisplay)
        )
    }

    @Test
    fun revertCmdsSkipsNullDisplayValues() {
        val cmds = ShellCommands.revertCmds(
            TouchProfile(pointerSpeed = 0, longPressTimeoutMs = 400, tapTimeoutMs = 100, multiTouchTapTimeoutMs = 150),
            DisplayProfile(peakRefreshRateHz = null, minRefreshRateHz = null)
        )

        assertEquals(
            listOf(
                "settings put system pointer_speed 0",
                "settings put secure long_press_timeout 400",
                "settings put secure tap_duration 100",
                "settings put secure multi_tap_timeout 150"
            ),
            cmds
        )
    }
}
