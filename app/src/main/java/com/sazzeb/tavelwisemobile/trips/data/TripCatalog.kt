package com.sazzeb.tavelwisemobile.trips.data

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.core.graphics.PathParser
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.zip.GZIPInputStream

/** Opens the APK's uncompressed pack for one read at a time. Only recently used photos stay resident. */
internal class TripCatalog(private val assets: AssetManager) {
    private val index = assets.open("trips/catalog.json").bufferedReader().use { JSONObject(it.readText()) }
    val start = index.getInt("start")
    private val screens = index.getJSONArray("screens")
    private val photos = index.getJSONArray("photos")
    private val paths = index.getJSONArray("glyphPaths").let { paths ->
        List(paths.length()) { requireNotNull(PathParser.createPathFromPathData(paths.getString(it))) }
    }
    private val photosById = object : LruCache<Int, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: Int, value: Bitmap) = value.byteCount
    }

    private companion object {
        const val CONTINENT_PICKER = 1
        const val FIRST_CONTINENT_DIRECTORY = 80
        const val WORLD_DIRECTORY = 87
    }

    // Read the same names and destination IDs used by the worldwide directory.
    private val countryDirectories by lazy {
        assets.openFd("trips/screens.twpack").use { pack ->
            pack.createInputStream().use { stream ->
                (FIRST_CONTINENT_DIRECTORY..WORLD_DIRECTORY).associateWith { directory ->
                    val span = screens.getJSONArray(directory).getJSONArray(0)
                    val bytes = stream.channel.readSpan(pack.startOffset + span.getLong(0), span.getInt(1))
                    val root = decodeFrame(bytes)
                    val layers = root.getJSONArray("children")
                    val list = (0 until layers.length()).map(layers::getJSONObject)
                        .first { it.optBoolean("scroll") }.getJSONArray("children")
                    val flags = (0 until list.length()).map(list::getJSONObject)
                        .filter { it.optString("label").startsWith("flag-") && it.has("image") }
                        .associate { it.getJSONArray("action").getInt(1) to it.getInt("image") }
                    val countries = (0 until list.length()).mapNotNull { index ->
                        val row = list.getJSONObject(index)
                        val name = row.optString("text")
                        val action = row.optJSONArray("action")
                        if (name.isBlank() || name == "›" || name == "Pilot" || action?.optString(0) != "open") null
                        else {
                            val destination = action.getInt(1)
                            CountryDestination(row.getString("label"), destination,
                                stream.channel.readPhoto(pack.startOffset, flags.getValue(destination)))
                        }
                    }.distinctBy { it.name }
                    CountryDirectory(root.getString("title").substringAfter(" · "), countries)
                }
            }
        }
    }

    private fun decodeFrame(bytes: ByteArray) =
        GZIPInputStream(bytes.inputStream()).bufferedReader().use { JSONObject(it.readText()) }

    fun load(screen: Int, dark: Boolean): TripDesign = assets.openFd("trips/screens.twpack").use { pack ->
        pack.createInputStream().use { stream ->
            fun bytes(span: JSONArray) = stream.channel.readSpan(pack.startOffset + span.getLong(0), span.getInt(1))
            val frame = bytes(screens.getJSONArray(screen).getJSONArray(if (dark) 1 else 0))
            val root = decodeFrame(frame)
            TripDesignDecoder(paths, dark) { id ->
                stream.channel.readPhoto(pack.startOffset, id)
            }.decode(root).let { if (screen == CONTINENT_PICKER) it.copy(countryDirectories = countryDirectories) else it }
        }
    }

    private fun FileChannel.readPhoto(packOffset: Long, id: Int): Bitmap = photosById.get(id) ?: run {
        val span = photos.getJSONArray(id)
        val bytes = readSpan(packOffset + span.getLong(0), span.getInt(1))
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IOException("Unreadable trip photo $id")
        photosById.put(id, bitmap)
        bitmap
    }

    private fun FileChannel.readSpan(offset: Long, length: Int): ByteArray {
        val buffer = ByteBuffer.allocate(length)
        while (buffer.hasRemaining()) {
            if (read(buffer, offset + buffer.position()) <= 0) throw IOException("Incomplete trip asset at $offset")
        }
        return buffer.array()
    }
}
