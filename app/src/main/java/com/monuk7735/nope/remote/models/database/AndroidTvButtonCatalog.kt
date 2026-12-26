package com.monuk7735.nope.remote.models.database

object AndroidTvButtonCatalog {

    fun createAllAvailableButtons(): List<AndroidTvButtonDBModel> = listOf(
        // Power & System
        AndroidTvButtonDBModel(name = "Power", keyCodeName = "KEYCODE_POWER"),
        AndroidTvButtonDBModel(name = "Keyboard", keyCodeName = "ACTION_KEYBOARD"),
        AndroidTvButtonDBModel(name = "Backspace", keyCodeName = "KEYCODE_DEL"),
        AndroidTvButtonDBModel(name = "Settings", keyCodeName = "KEYCODE_SETTINGS"),
        AndroidTvButtonDBModel(name = "Input", keyCodeName = "KEYCODE_TV_INPUT"),
        AndroidTvButtonDBModel(name = "Menu", keyCodeName = "KEYCODE_MENU"),
        AndroidTvButtonDBModel(name = "Search", keyCodeName = "KEYCODE_SEARCH"),

        // Navigation
        AndroidTvButtonDBModel(name = "Up", keyCodeName = "KEYCODE_DPAD_UP"),
        AndroidTvButtonDBModel(name = "Down", keyCodeName = "KEYCODE_DPAD_DOWN"),
        AndroidTvButtonDBModel(name = "Left", keyCodeName = "KEYCODE_DPAD_LEFT"),
        AndroidTvButtonDBModel(name = "Right", keyCodeName = "KEYCODE_DPAD_RIGHT"),
        AndroidTvButtonDBModel(name = "OK", keyCodeName = "KEYCODE_DPAD_CENTER"),
        AndroidTvButtonDBModel(name = "Back", keyCodeName = "KEYCODE_BACK"),
        AndroidTvButtonDBModel(name = "Home", keyCodeName = "KEYCODE_HOME"),

        // Volume & Audio
        AndroidTvButtonDBModel(name = "Volume Up", keyCodeName = "KEYCODE_VOLUME_UP"),
        AndroidTvButtonDBModel(name = "Volume Down", keyCodeName = "KEYCODE_VOLUME_DOWN"),
        AndroidTvButtonDBModel(name = "Mute", keyCodeName = "KEYCODE_VOLUME_MUTE"),

        // Channels
        AndroidTvButtonDBModel(name = "Channel Up", keyCodeName = "KEYCODE_CHANNEL_UP"),
        AndroidTvButtonDBModel(name = "Channel Down", keyCodeName = "KEYCODE_CHANNEL_DOWN"),

        // Media Controls
        AndroidTvButtonDBModel(name = "Play/Pause", keyCodeName = "KEYCODE_MEDIA_PLAY_PAUSE"),
        AndroidTvButtonDBModel(name = "Stop", keyCodeName = "KEYCODE_MEDIA_STOP"),
        AndroidTvButtonDBModel(name = "Rewind", keyCodeName = "KEYCODE_MEDIA_REWIND"),
        AndroidTvButtonDBModel(
            name = "Fast Forward",
            keyCodeName = "KEYCODE_MEDIA_FAST_FORWARD",
        ),
        AndroidTvButtonDBModel(name = "Previous", keyCodeName = "KEYCODE_MEDIA_PREVIOUS"),
        AndroidTvButtonDBModel(name = "Next", keyCodeName = "KEYCODE_MEDIA_NEXT"),
    )

    fun getDefaultOnScreenButtons(): List<AndroidTvButtonDBModel> = listOf(
        AndroidTvButtonDBModel(
            name = "Power",
            keyCodeName = "KEYCODE_POWER",
            gridCol = 2,
            gridRow = 0,
        ),
        AndroidTvButtonDBModel(
            name = "Up",
            keyCodeName = "KEYCODE_DPAD_UP",
            gridCol = 2,
            gridRow = 2,
        ),
        AndroidTvButtonDBModel(
            name = "Left",
            keyCodeName = "KEYCODE_DPAD_LEFT",
            gridCol = 1,
            gridRow = 3,
        ),
        AndroidTvButtonDBModel(
            name = "OK",
            keyCodeName = "KEYCODE_DPAD_CENTER",
            gridCol = 2,
            gridRow = 3,
        ),
        AndroidTvButtonDBModel(
            name = "Right",
            keyCodeName = "KEYCODE_DPAD_RIGHT",
            gridCol = 3,
            gridRow = 3,
        ),
        AndroidTvButtonDBModel(
            name = "Down",
            keyCodeName = "KEYCODE_DPAD_DOWN",
            gridCol = 2,
            gridRow = 4,
        ),
        AndroidTvButtonDBModel(
            name = "Back",
            keyCodeName = "KEYCODE_BACK",
            gridCol = 1,
            gridRow = 6,
        ),
        AndroidTvButtonDBModel(
            name = "Home",
            keyCodeName = "KEYCODE_HOME",
            gridCol = 2,
            gridRow = 6,
        ),
        AndroidTvButtonDBModel(
            name = "Menu",
            keyCodeName = "KEYCODE_MENU",
            gridCol = 3,
            gridRow = 6,
        ),
        AndroidTvButtonDBModel(
            name = "Volume Up",
            keyCodeName = "KEYCODE_VOLUME_UP",
            gridCol = 2,
            gridRow = 7,
        ),
        AndroidTvButtonDBModel(
            name = "Volume Down",
            keyCodeName = "KEYCODE_VOLUME_DOWN",
            gridCol = 2,
            gridRow = 8,
        ),
    )

    fun getDefaultOffScreenButtons(): List<AndroidTvButtonDBModel> {
        val defaultOnScreenKeyCodes = getDefaultOnScreenButtons().map { it.keyCodeName }.toSet()
        return createAllAvailableButtons().filter { it.keyCodeName !in defaultOnScreenKeyCodes }
    }
}
