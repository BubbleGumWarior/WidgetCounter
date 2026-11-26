package com.widgetcounter.app.data

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.widgetcounter.app.R

/**
 * A named paint colour. [onColor] is the ink printed on the block; every pair
 * clears 4.5:1 so even the small colour-name line stays readable.
 */
data class Swatch(
    @StringRes val name: Int,
    val color: Color,
    val onColor: Color,
)

object Swatches {
    private val White = Color(0xFFFFFFFF)
    private val Ink = Color(0xFF2D3142)

    val all: List<Swatch> = listOf(
        Swatch(R.string.swatch_terracotta, Color(0xFFB84A33), White),
        Swatch(R.string.swatch_sea_glass, Color(0xFF46777A), White),
        Swatch(R.string.swatch_marigold, Color(0xFFF2A03D), Ink),
        Swatch(R.string.swatch_fern, Color(0xFF4F772D), White),
        Swatch(R.string.swatch_harbour, Color(0xFF2F6690), White),
        Swatch(R.string.swatch_plum, Color(0xFF7B4B94), White),
        Swatch(R.string.swatch_rosehip, Color(0xFFB54A6E), White),
        Swatch(R.string.swatch_sand, Color(0xFFE3D5B8), Ink),
        Swatch(R.string.swatch_ink, Color(0xFF2D3142), White),
    )

    operator fun get(index: Int): Swatch = all[index.mod(all.size)]

    /** The first swatch not already used, so a new counter in a group never repeats a colour. */
    fun nextFree(used: Collection<Int>): Int =
        all.indices.firstOrNull { it !in used } ?: (used.size % all.size)
}

/** Paper strip and ink, shared by the widgets and the app. */
object Paper {
    val day = Color(0xFFFFFFFF)
    val night = Color(0xFF1E1F24)
    val inkDay = Color(0xFF2D3142)
    val inkNight = Color(0xFFEEEBE5)
    val softInkDay = Color(0xFF5D6170)
    val softInkNight = Color(0xFFB4B1AB)
    val ruleDay = Color(0xFFDAD7D0)
    val ruleNight = Color(0xFF3C3E46)
}
