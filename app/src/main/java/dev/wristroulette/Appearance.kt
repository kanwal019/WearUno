package dev.wristroulette

import androidx.compose.ui.graphics.Color

internal enum class WheelTheme(val label: Int, val colors: List<Color>) {
    ORIGINAL(R.string.theme_original, wheelColors),
    OCEAN(R.string.theme_ocean, listOf(
        Color(0xff5de5df), Color(0xff82baff), Color(0xffa9f4d4), Color(0xffa8a4ff),
        Color(0xff59cdfb), Color(0xffc8e8ff), Color(0xff73e8b0), Color(0xffc1bbff)
    )),
    SUNSET(R.string.theme_sunset, listOf(
        Color(0xffffb75c), Color(0xffff8091), Color(0xffffdf78), Color(0xffdf9af7),
        Color(0xffff9877), Color(0xffffc2d4), Color(0xfff0a6b8), Color(0xfff5cb99)
    ))
}

internal data class Appearance(
    val theme: WheelTheme = WheelTheme.ORIGINAL,
    val initials: List<String> = List(playerRange.last) { "" }
)
