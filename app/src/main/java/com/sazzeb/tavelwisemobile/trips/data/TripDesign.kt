package com.sazzeb.tavelwisemobile.trips.data

import android.graphics.Bitmap
import android.graphics.Path

/** Geometry uses the source frame's coordinate system. Conversion to pixels belongs to the viewport. */
internal data class LayerBounds(val x: Float, val y: Float, val width: Float, val height: Float)
internal data class Stroke(val width: Float, val color: Int)
internal data class LayerStyle(val fill: Int, val radius: Float, val oval: Boolean, val stroke: Stroke?)
internal data class GlyphPlacement(val path: Path, val x: Float, val y: Float)

internal sealed interface LayerContent {
    data class Text(val value: String, val fontSize: Float, val glyphs: List<GlyphPlacement>) : LayerContent
    data class Group(val children: List<DesignLayer>, val scrollable: Boolean) : LayerContent
    data class Image(val bitmap: Bitmap) : LayerContent
    data object Shape : LayerContent
}

internal data class DesignLayer(
    val bounds: LayerBounds,
    val style: LayerStyle,
    val content: LayerContent,
    val action: TripAction?,
    val label: String?,
    val anchor: String?
)

internal sealed interface TripAction {
    data class Open(val screen: Int, val dark: Boolean?) : TripAction
    data class Scroll(val anchor: String) : TripAction
    data class OpenUrl(val url: String) : TripAction
    data object FriendsHome : TripAction
    data object SearchHome : TripAction
    data object Back : TripAction
}

internal data class CountryDirectory(val name: String, val countries: List<CountryDestination>)

internal data class CountryDestination(val name: String, val screen: Int, val flag: Bitmap)

internal data class TimedAction(val delayMillis: Long, val action: TripAction)
internal data class TripDesign(
    val title: String,
    val width: Float,
    val height: Float,
    val background: Int,
    val layers: List<DesignLayer>,
    val timer: TimedAction?,
    val countryDirectories: Map<Int, CountryDirectory> = emptyMap()
)
