package com.sazzeb.tavelwisemobile.trips.data

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import org.json.JSONArray
import org.json.JSONObject

/** The pack format is confined to the data package. UI code consumes typed layers and commands. */
internal class TripDesignDecoder(
    private val paths: List<Path>,
    private val dark: Boolean,
    private val image: (Int) -> Bitmap
) {
    fun decode(root: JSONObject) = TripDesign(
        root.getString("title"), root.number("w"), root.number("h"),
        Color.parseColor(root.getString("fill")), layers(root.getJSONArray("children")),
        root.optJSONArray("timer")?.let { TimedAction(it.getLong(0), action(it.getJSONArray(1))) }
    )

    private fun layers(nodes: JSONArray) = List(nodes.length()) { layer(nodes.getJSONObject(it)) }

    private fun layer(node: JSONObject): DesignLayer {
        val bounds = LayerBounds(node.number("x"), node.number("y"), node.number("w"), node.number("h"))
        val fill = when {
            !dark && node.has("radius") && node.optString("fill") == "#ff170c24" -> 0xff5d16be.toInt()
            node.has("fill") -> Color.parseColor(node.getString("fill"))
            node.has("text") -> Color.BLACK
            else -> Color.TRANSPARENT
        }
        val style = LayerStyle(fill, node.optDouble("radius", 0.0).toFloat(), node.optBoolean("oval"),
            node.optJSONArray("stroke")?.let { Stroke(it.getDouble(0).toFloat(), Color.parseColor(it.getString(1))) })
        val content = when {
            node.has("text") -> {
                val glyphs = node.getJSONArray("glyphs")
                val placements = List(glyphs.length() / 3) { index ->
                    val offset = index * 3
                    GlyphPlacement(paths[glyphs.getInt(offset)], glyphs.getDouble(offset + 1).toFloat(),
                        glyphs.getDouble(offset + 2).toFloat())
                }
                LayerContent.Text(node.getString("text"), node.number("font"), placements)
            }
            node.has("children") -> LayerContent.Group(layers(node.getJSONArray("children")), node.optBoolean("scroll"))
            node.has("image") -> LayerContent.Image(image(node.getInt("image")))
            else -> LayerContent.Shape
        }
        return DesignLayer(bounds, style, content, node.optJSONArray("action")?.let(::action),
            node.optionalString("label"), node.optionalString("anchor"))
    }

    private fun action(command: JSONArray): TripAction = when (command.getString(0)) {
        "open" -> TripAction.Open(command.getInt(1), if (command.length() > 2) command.getBoolean(2) else null)
        "scroll" -> TripAction.Scroll(command.getString(1))
        "url" -> TripAction.OpenUrl(command.getString(1))
        "friendsHome" -> TripAction.FriendsHome
        "searchHome" -> TripAction.SearchHome
        "back" -> TripAction.Back
        else -> error("Unknown trip action: ${command.getString(0)}")
    }

    private fun JSONObject.number(key: String) = getDouble(key).toFloat()
    private fun JSONObject.optionalString(key: String) = if (has(key)) getString(key) else null
}
