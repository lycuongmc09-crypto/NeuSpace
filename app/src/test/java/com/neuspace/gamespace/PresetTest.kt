package com.neuspace.gamespace

import com.neuspace.gamespace.data.GameCatalog
import com.neuspace.gamespace.data.Presets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetTest {

    @Test
    fun lienquanPointerSpeedInRangeAndNonZero() {
        val pointerSpeed = Presets.LIENQUAN.touch.pointerSpeed
        assertTrue("pointerSpeed=$pointerSpeed must be in -7..7", pointerSpeed in -7..7)
        assertNotEquals(0, pointerSpeed)
    }

    @Test
    fun allContainsFourPresets() {
        assertEquals(4, Presets.ALL.size)
        assertEquals(
            setOf(Presets.LIENQUAN, Presets.PUBG, Presets.MLBB, Presets.BALANCED),
            Presets.ALL.toSet()
        )
        assertEquals(
            listOf("lienquan", "pubg", "mlbb", "balanced"),
            Presets.ALL.map { it.id }
        )
    }

    @Test
    fun lienquanIdAndPackageAreConstants() {
        assertEquals("lienquan", Presets.LIENQUAN.id)
        assertEquals("com.garena.game.kgvn", Presets.LIENQUAN.packageName)
    }

    @Test
    fun balancedDisplayIsNull() {
        // Theo code thật (Presets.BALANCED): cả peak lẫn min đều null = không đụng display.
        assertNull(Presets.BALANCED.display.peakRefreshRateHz)
        assertNull(Presets.BALANCED.display.minRefreshRateHz)
        assertEquals("", Presets.BALANCED.packageName)
    }

    @Test
    fun profileForPackageKnownLienquan() {
        val profile = GameCatalog.profileForPackage("com.garena.game.kgvn")
        assertNotNull(profile)
        assertEquals(Presets.LIENQUAN, profile)
    }

    @Test
    fun profileForPackageUnknownReturnsNull() {
        assertNull(GameCatalog.profileForPackage("com.example.unknown"))
    }
}
