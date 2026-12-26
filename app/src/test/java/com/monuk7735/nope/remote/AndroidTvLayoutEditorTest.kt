package com.monuk7735.nope.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.models.database.AndroidTvButtonCatalog
import com.monuk7735.nope.remote.models.database.AndroidTvButtonDBModel
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class AndroidTvLayoutEditorTest {

    private val gson = Gson()

    @Test
    fun testAndroidTvButtonCatalog_containsAllStandardKeys() {
        val allButtons = AndroidTvButtonCatalog.createAllAvailableButtons()
        assertTrue("Catalog should contain standard set of buttons", allButtons.size >= 20)

        val keyCodes = allButtons.map { it.keyCodeName }.toSet()
        val expectedKeys = listOf(
            "KEYCODE_POWER",
            "ACTION_KEYBOARD",
            "KEYCODE_DEL",
            "KEYCODE_DPAD_UP",
            "KEYCODE_DPAD_DOWN",
            "KEYCODE_DPAD_LEFT",
            "KEYCODE_DPAD_RIGHT",
            "KEYCODE_DPAD_CENTER",
            "KEYCODE_BACK",
            "KEYCODE_HOME",
            "KEYCODE_MENU",
            "KEYCODE_SETTINGS",
            "KEYCODE_TV_INPUT",
            "KEYCODE_VOLUME_UP",
            "KEYCODE_VOLUME_DOWN",
            "KEYCODE_VOLUME_MUTE",
            "KEYCODE_CHANNEL_UP",
            "KEYCODE_CHANNEL_DOWN",
            "KEYCODE_MEDIA_PLAY_PAUSE",
            "KEYCODE_MEDIA_STOP",
            "KEYCODE_MEDIA_REWIND",
            "KEYCODE_MEDIA_FAST_FORWARD",
            "KEYCODE_MEDIA_PREVIOUS",
            "KEYCODE_MEDIA_NEXT",
            "KEYCODE_SEARCH",
        )

        for (expected in expectedKeys) {
            assertTrue("Expected key $expected in catalog", keyCodes.contains(expected))
        }
    }

    @Test
    fun testAndroidTvDefaultButtons_validPlacement() {
        val defaultButtons = AndroidTvButtonCatalog.getDefaultOnScreenButtons()
        assertFalse(defaultButtons.isEmpty())

        val hCount = 5
        val vCount = 10

        // Check each button is within bounds
        for (btn in defaultButtons) {
            assertTrue(
                "Button ${btn.name} must be placed within bounds",
                btn.isPlacedInGrid(hCount, vCount),
            )
        }

        // Check no two buttons occupy the same cell
        val slots = defaultButtons.map { it.gridCol to it.gridRow }
        assertEquals("No overlapping buttons in default layout", slots.size, slots.toSet().size)

        // Verify no default buttons are placed in reserved bottom corners
        for (btn in defaultButtons) {
            assertFalse(
                "Button ${btn.name} must not be in reserved corners",
                btn.isReservedCorner(hCount, vCount),
            )
        }

        // Verify specific user layout: power top center, vol +/- vertical center
        val power = defaultButtons.first { it.keyCodeName == "KEYCODE_POWER" }
        assertEquals(2, power.gridCol)
        assertEquals(0, power.gridRow)

        val volUp = defaultButtons.first { it.keyCodeName == "KEYCODE_VOLUME_UP" }
        assertEquals(2, volUp.gridCol)
        assertEquals(7, volUp.gridRow)

        val volDown = defaultButtons.first { it.keyCodeName == "KEYCODE_VOLUME_DOWN" }
        assertEquals(2, volDown.gridCol)
        assertEquals(8, volDown.gridRow)
    }

    @Test
    fun testAndroidTvButton_gridPlacementAndValidation() {
        val inBounds = AndroidTvButtonDBModel(
            name = "Power",
            keyCodeName = "KEYCODE_POWER",
            gridCol = 1,
            gridRow = 0,
        )
        assertTrue(inBounds.isPlacedInGrid(5, 10))

        val bottomRowNonCorner = AndroidTvButtonDBModel(
            name = "Vol Down",
            keyCodeName = "KEYCODE_VOLUME_DOWN",
            gridCol = 2,
            gridRow = 9,
        )
        assertTrue(
            "Row 9 center is valid in 10-row grid (0..9)",
            bottomRowNonCorner.isPlacedInGrid(5, 10),
        )

        val bottomLeftCorner = AndroidTvButtonDBModel(
            name = "BottomLeft",
            keyCodeName = "KEYCODE_INFO",
            gridCol = 0,
            gridRow = 9,
        )
        assertTrue(bottomLeftCorner.isReservedCorner(5, 10))
        assertFalse(
            "Bottom-left corner is reserved for Numbers",
            bottomLeftCorner.isPlacedInGrid(5, 10),
        )

        val bottomRightCorner = AndroidTvButtonDBModel(
            name = "BottomRight",
            keyCodeName = "KEYCODE_INFO",
            gridCol = 4,
            gridRow = 9,
        )
        assertTrue(bottomRightCorner.isReservedCorner(5, 10))
        assertFalse(
            "Bottom-right corner is reserved for More Buttons",
            bottomRightCorner.isPlacedInGrid(5, 10),
        )

        val outOfBoundsRow = AndroidTvButtonDBModel(
            name = "Out",
            keyCodeName = "KEYCODE_INFO",
            gridCol = 2,
            gridRow = 10,
        )
        assertFalse("Row 10 is out of bounds in 10-row grid", outOfBoundsRow.isPlacedInGrid(5, 10))

        val outOfBoundsCol = AndroidTvButtonDBModel(
            name = "Out",
            keyCodeName = "KEYCODE_INFO",
            gridCol = 5,
            gridRow = 2,
        )
        assertFalse("Col 5 is out of bounds in 5-col grid", outOfBoundsCol.isPlacedInGrid(5, 10))

        val nullCoords = AndroidTvButtonDBModel(
            name = "Unplaced",
            keyCodeName = "KEYCODE_INFO",
        )
        assertFalse(nullCoords.isPlacedInGrid(5, 10))
    }

    @Test
    fun testSavedTvDeviceDBModel_effectiveButtonsAndDigits() {
        val device = SavedTvDeviceDBModel(
            name = "Living Room TV",
            host = "192.168.1.100",
        )

        val onScreen = device.getEffectiveOnScreenButtons()
        val offScreen = device.getEffectiveOffScreenButtons()
        assertFalse(onScreen.isEmpty())
        assertFalse(offScreen.isEmpty())

        val allDigits = device.getAllDigits()
        assertTrue("Default catalog should not include separate digit buttons", allDigits.isEmpty())

        val deviceWithDigits = device.copy(
            offScreenButtons = offScreen + (0..9).map {
                AndroidTvButtonDBModel(name = "$it", keyCodeName = "KEYCODE_$it")
            },
        )
        val customDigits = deviceWithDigits.getAllDigits()
        assertEquals(
            "Should have all 10 digits 0..9 when explicitly present",
            10,
            customDigits.size,
        )
        for (i in 0..9) {
            assertEquals(i, customDigits[i].getDigitValue())
        }

        val nonDigits = deviceWithDigits.getAllOffScreenNonDigits()
        for (btn in nonDigits) {
            assertNull("Non-digits list should not contain digits", btn.getDigitValue())
        }
    }

    @Test
    fun testAndroidTvButtonDBModel_jsonRoundtrip() {
        val buttons = listOf(
            AndroidTvButtonDBModel(
                name = "Power",
                keyCodeName = "KEYCODE_POWER",
                gridCol = 0,
                gridRow = 0,
                offsetX = 10f,
                offsetY = 20f,
            ),
            AndroidTvButtonDBModel(
                name = "Keyboard",
                keyCodeName = "ACTION_KEYBOARD",
                gridCol = 4,
                gridRow = 0,
            ),
            AndroidTvButtonDBModel(
                name = "OK",
                keyCodeName = "KEYCODE_DPAD_CENTER",
                gridCol = 2,
                gridRow = 3,
            ),
        )

        val json = gson.toJson(buttons)
        val deserialized: List<AndroidTvButtonDBModel> =
            gson.fromJson(json, object : TypeToken<List<AndroidTvButtonDBModel>>() {}.type)

        assertEquals(buttons.size, deserialized.size)
        for (i in buttons.indices) {
            assertEquals(buttons[i].id, deserialized[i].id)
            assertEquals(buttons[i].name, deserialized[i].name)
            assertEquals(buttons[i].keyCodeName, deserialized[i].keyCodeName)
            assertEquals(buttons[i].gridCol, deserialized[i].gridCol)
            assertEquals(buttons[i].gridRow, deserialized[i].gridRow)
            assertEquals(buttons[i].offsetX, deserialized[i].offsetX, 0.01f)
            assertEquals(buttons[i].offsetY, deserialized[i].offsetY, 0.01f)
        }
    }

    @Test
    fun testAndroidTvButton_remoteKeyCodeResolution() {
        val power = AndroidTvButtonDBModel(name = "Power", keyCodeName = "KEYCODE_POWER")
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_POWER, power.getRemoteKeyCode())
        assertFalse(power.isKeyboardAction())

        val keyboard = AndroidTvButtonDBModel(name = "Keyboard", keyCodeName = "ACTION_KEYBOARD")
        assertTrue(keyboard.isKeyboardAction())
        assertNull(keyboard.getRemoteKeyCode())

        val ok = AndroidTvButtonDBModel(name = "OK", keyCodeName = "KEYCODE_DPAD_CENTER")
        assertEquals("OK", ok.getTextIcon())
        assertNull(ok.getIcon())

        val home = AndroidTvButtonDBModel(name = "Home", keyCodeName = "KEYCODE_HOME")
        assertNotNull(home.getIcon())
        assertNull(home.getTextIcon())
    }
}
