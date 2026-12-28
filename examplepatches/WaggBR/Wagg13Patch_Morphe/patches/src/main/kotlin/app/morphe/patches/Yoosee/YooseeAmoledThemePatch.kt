package app.morphe.patches.yoosee

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.Inflater

/**
 * Yoosee ships a Light theme even in values-night (Theme.Yoosee's parent stays
 * Theme.AppCompat.Light.NoActionBar) and every screen background is a light
 * color token, so the AMOLED variant forces black surfaces and light
 * foregrounds. Modeled on PicsArtAmoledThemePatch.
 *
 * Contained scope: only unambiguous surface tokens and unambiguous text
 * tokens are rewritten. `white_100` is both the dominant background (287
 * layout uses) AND the dominant white text color (240 uses), so the token
 * itself is never touched — layout roots, the bottom tab bar, white shape
 * drawable solids (cards) and dark layout text colors are repointed instead.
 * `black`/`black_60`/`black_40` are an alpha scale used as both
 * background and text, so the tokens are left alone; only their use as
 * android:textColor in layouts is repointed to a light gray. `black_90`
 * is flipped as a token (see AMOLED_TEXT_COLORS) because code resolves it
 * for the events date strip and it has no layout backgrounds. Cards use a
 * dark gray (#1F1F23) so they stay visible against the pure-black screen
 * background instead of blending into it.
 */

// Screen/fragment/activity surfaces -> pure black, in every configuration.
private val AMOLED_SURFACE_COLORS = mapOf(
    "fragment_bacground" to "#FF000000",
    "bg_activity" to "#FF000000",
    "home_bg_color" to "#FF000000",
    "bg_color" to "#FF000000",
    "bg_light" to "#FF000000",
    "activity_color" to "#FF000000",
    "color_F5F5F5" to "#FF000000",
    "cardview_light_background" to "#FF000000",
)

// Unambiguous dark text tokens (values in 6.48.1: #444242 / #333333 / #333333) -> light.
// black_90 is also flipped (alpha preserved): the events date strip resolves
// it in code (DateBean.dateNormalColor via getColor), and it has zero layout
// backgrounds in 6.48.1. The 3 drawables that use it as a solid fill are
// pinned back to the literal value in the drawable loop below.
private val AMOLED_TEXT_COLORS = mapOf(
    "text_color_black" to "#FFE8E8E8",
    "title_black" to "#FFFFFFFF",
    "black2" to "#FFE8E8E8",
    "black_90" to "#E6E8E8E8",
)

private const val AMOLED_SURFACE_TOKEN = "yoa_surface_black"
private const val AMOLED_SURFACE_REF = "@color/$AMOLED_SURFACE_TOKEN"

// Cards / bottom tab bar: dark gray, deliberately lighter than the AMOLED
// pure-black screen background so the elevations stay distinguishable.
private const val AMOLED_CARD_TOKEN = "yoa_card_surface"
private const val AMOLED_CARD_REF = "@color/$AMOLED_CARD_TOKEN"
private const val AMOLED_TEXT_PRIMARY_TOKEN = "yoa_text_primary"

private val AMOLED_WHITE_REFS = setOf(
    "@color/white_100",
    "@color/white",
    "@color/text_color_white",
    "@android:color/white",
    "#ffffff",
    "#ffffffff",
)

// Dark android:textColor refs in layouts -> light gray (never the tokens
// themselves: black_90 & friends are also used as backgrounds/scrims).
private val AMOLED_DARK_TEXT_REFS = setOf(
    "@color/black",
    "@color/black_90",
    "@color/black_60",
    "@color/black_40",
    "@color/black_38",
    "@color/black_35",
    "@color/black2",
    "@color/black_100",
    "@color/color_333333",
    "@color/text_color_black",
    "@color/title_black",
    "#333333",
    "#000000",
    "#e6000000",
    "#99000000",
    "#66000000",
)

private val AMOLED_LIGHT_ROOT_BACKGROUNDS = setOf(
    "@color/white_100",
    "@color/white",
    "@android:color/white",
    "#ffffff",
    "#ffffffff",
)

private val AMOLED_BLACK_STYLES = setOf("Theme.Yoosee", "CustomDarkModeTheme")

@Suppress("unused")
val yooseeAmoledThemePatch = resourcePatch(
    name = "Yoosee AMOLED Black Theme",
    description = "Forces true-black screen surfaces with dark-gray cards and bottom bar, " +
        "and turns black text light gray (AMOLED-friendly).",
    default = false,
) {
    compatibleWith(YOOSEE_COMPATIBILITY)
    dependsOn(yooseeEquityOrderIconTintPatch)

    execute {
        decode("res/**")
        val resDir = get("res")

        // Local black PNG icons on the Conta screen (help/feedback "?" and
        // about "!" rows): near-black pixels become light gray, alpha kept.
        // Pure-Kotlin PNG codec: the Manager runs patches on Android, where
        // desktop-only APIs (javax.imageio/AWT) do not exist. Remote order
        // icons are handled by the tint patch.
        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("drawable") }
            ?.forEach { dir ->
                dir.listFiles { file ->
                    file.isFile && file.extension == "png" && file.name in setOf("help.png", "ic_about.png")
                }?.forEach { file ->
                    runCatching { recolorDarkPngPixels(file) }
                }
            }

        // Colors: surface tokens to black, text tokens to light, plus the
        // dedicated surface token used by layouts/styles below.
        val palette = AMOLED_SURFACE_COLORS + AMOLED_TEXT_COLORS +
            mapOf(
                AMOLED_SURFACE_TOKEN to "#FF000000",
                AMOLED_CARD_TOKEN to "#FF1F1F23",
                AMOLED_TEXT_PRIMARY_TOKEN to "#FFE8E8E8",
            )
        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?.forEach { dir ->
                if (!dir.resolve("colors.xml").isFile) return@forEach
                document("res/${dir.name}/colors.xml").use { doc ->
                    val colors = doc.getElementsByTagName("color")
                    val existing = buildMap {
                        for (i in 0 until colors.length) {
                            val node = colors.item(i) as? Element ?: continue
                            put(node.getAttribute("name"), node)
                        }
                    }

                    palette.forEach { (name, value) ->
                        val node = existing[name]
                        if (node != null) {
                            node.textContent = value
                        } else {
                            doc.documentElement.appendChild(
                                doc.createElement("color").apply {
                                    setAttribute("name", name)
                                    textContent = value
                                },
                            )
                        }
                    }
                }
            }

        // Layout roots: a white root background becomes AMOLED black.
        // Inner views stay untouched, except: the bottom tab bar
        // (activity_gw_main: @id/main_tabs + @id/v_navigator, both white_100)
        // becomes dark-gray card surface, and dark android:textColor on
        // non-edit views becomes light gray so text survives on dark cards.
        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("layout") }
            ?.forEach { dir ->
                dir.listFiles { file -> file.isFile && file.extension == "xml" }
                    ?.forEach { file ->
                        document("res/${dir.name}/${file.name}").use { doc ->
                            val root = doc.documentElement
                            if (root.tagName == "merge") return@use
                            val background = root.getAttribute("android:background").trim().lowercase()
                            if (background in AMOLED_LIGHT_ROOT_BACKGROUNDS) {
                                root.setAttribute("android:background", AMOLED_SURFACE_REF)
                            } else if (background in AMOLED_SURFACE_COLORS.keys.map { "@color/$it" }) {
                                root.setAttribute("android:background", AMOLED_SURFACE_REF)
                            }

                            // Screen roots without any background (events tab,
                            // main activity) would show the light window color
                            // as white bands beside inset content.
                            if (file.name in setOf("fragment_event.xml", "activity_gw_main.xml") &&
                                root.getAttribute("android:background").isBlank()
                            ) {
                                root.setAttribute("android:background", AMOLED_SURFACE_REF)
                            }

                            val nodes = doc.getElementsByTagName("*")
                            for (i in 0 until nodes.length) {
                                val node = nodes.item(i) as? Element ?: continue
                                if (file.name == "activity_gw_main.xml" &&
                                    node.getAttribute("android:id") in setOf("@id/main_tabs", "@id/v_navigator")
                                ) {
                                    node.setAttribute("android:background", AMOLED_CARD_REF)
                                }
                                // Inner white backgrounds (setting rows, event
                                // container frame, title bars) -> dark gray card.
                                // Exception: the events screen container must be
                                // pure black, not gray — its inset black content
                                // frame would otherwise show gray side bands.
                                if (node !== root) {
                                    val nodeBg = node.getAttribute("android:background").trim().lowercase()
                                    if (nodeBg in AMOLED_WHITE_REFS) {
                                        val ref = if (file.name == "fragment_smart_guard.xml") {
                                            AMOLED_SURFACE_REF
                                        } else {
                                            AMOLED_CARD_REF
                                        }
                                        node.setAttribute("android:background", ref)
                                    }
                                }
                                if (node.tagName.contains("EditText")) continue
                                val textColor = node.getAttribute("android:textColor").trim().lowercase()
                                if (textColor in AMOLED_DARK_TEXT_REFS) {
                                    node.setAttribute("android:textColor", "@color/$AMOLED_TEXT_PRIMARY_TOKEN")
                                }
                            }
                        }
                    }
            }

        // Drawable solids: white shape fills (cards) and white selector color
        // items become the dark-gray card surface.
        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("drawable") }
            ?.forEach { dir ->
                dir.listFiles { file -> file.isFile && file.extension == "xml" && !file.name.contains("splash") }
                    ?.forEach { file ->
                        document("res/${dir.name}/${file.name}").use { doc ->
                            val nodes = doc.getElementsByTagName("*")
                            for (i in 0 until nodes.length) {
                                val node = nodes.item(i) as? Element ?: continue
                                when (node.tagName) {
                                    "solid" -> {
                                        val color = node.getAttribute("android:color").trim().lowercase()
                                        if (color in AMOLED_WHITE_REFS) {
                                            node.setAttribute("android:color", AMOLED_CARD_REF)
                                        } else if (color == "@color/black_90" && file.name in setOf(
                                                "shape_radius16_black90.xml",
                                                "yoosee_shape_bg_ai_switch_definition_land_dialog.xml",
                                                "yoosee_shape_bg_bird_detail_wifi_bg.xml",
                                            )
                                        ) {
                                            // Token flipped for code-resolved text;
                                            // these fills must stay dark.
                                            node.setAttribute("android:color", "#e6000000")
                                        }
                                    }
                                    "item" -> {
                                        val drawable = node.getAttribute("android:drawable").trim().lowercase()
                                        if (drawable in AMOLED_WHITE_REFS) {
                                            node.setAttribute("android:drawable", AMOLED_CARD_REF)
                                        }
                                        // Color selectors used as textColor (e.g.
                                        // selector_filter_option): dark default
                                        // state becomes light gray; selected /
                                        // pressed states are untouched.
                                        val itemColor = node.getAttribute("android:color").trim().lowercase()
                                        if (itemColor in AMOLED_DARK_TEXT_REFS) {
                                            node.setAttribute(
                                                "android:color",
                                                "@color/$AMOLED_TEXT_PRIMARY_TOKEN",
                                            )
                                        }
                                    }
                                    "path" -> {
                                        // Explicit *_black vector icons (event
                                        // type glyphs) vanish on black surfaces.
                                        if (file.name.contains("_black")) {
                                            val fill = node.getAttribute("android:fillColor").trim().lowercase()
                                            if (fill in setOf("#000000", "#ff000000")) {
                                                node.setAttribute(
                                                    "android:fillColor",
                                                    "@color/$AMOLED_TEXT_PRIMARY_TOKEN",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            }

        // App themes: black window background in day and night configurations.
        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?.forEach { dir ->
                if (!dir.resolve("styles.xml").isFile) return@forEach
                document("res/${dir.name}/styles.xml").use { doc ->
                    val styles = doc.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as? Element ?: continue
                        val items = style.getElementsByTagName("item")
                        // Style-based dark text (TextAppearance etc.) -> light gray.
                        // Style-based white backgrounds (setting rows
                        // bg_setting_white_itme, title bars bg_title_black)
                        // -> dark gray card surface.
                        for (j in 0 until items.length) {
                            val item = items.item(j) as? Element ?: continue
                            val value = item.textContent.trim().lowercase()
                            if (item.getAttribute("name") == "android:textColor" &&
                                value in AMOLED_DARK_TEXT_REFS
                            ) {
                                item.textContent = "@color/$AMOLED_TEXT_PRIMARY_TOKEN"
                            } else if (
                                item.getAttribute("name") in setOf("android:background", "android:colorBackground") &&
                                value in AMOLED_WHITE_REFS
                            ) {
                                item.textContent = AMOLED_CARD_REF
                            }
                        }
                        if (style.getAttribute("name") !in AMOLED_BLACK_STYLES) continue
                        var windowBackground: Element? = null
                        for (j in 0 until items.length) {
                            val item = items.item(j) as? Element ?: continue
                            if (item.getAttribute("name") == "android:windowBackground") {
                                windowBackground = item
                            }
                        }
                        if (windowBackground != null) {
                            windowBackground.textContent = AMOLED_SURFACE_REF
                        } else {
                            style.appendChild(
                                doc.createElement("item").apply {
                                    setAttribute("name", "android:windowBackground")
                                    textContent = AMOLED_SURFACE_REF
                                },
                            )
                        }
                    }
                }
            }
    }
}

// ----------------------------------------------------------------------------
// Minimal PNG codec (8-bit, non-interlaced). No desktop-only APIs: this runs
// inside the Manager on Android too. Unsupported files are left untouched.
// ----------------------------------------------------------------------------

private fun recolorDarkPngPixels(file: File) {
    val (width, height, rgba) = decodePngToRgba(file.readBytes()) ?: return
    for (i in 0 until width * height) {
        val o = i * 4
        val alpha = rgba[o + 3].toInt() and 0xFF
        val r = rgba[o].toInt() and 0xFF
        val g = rgba[o + 1].toInt() and 0xFF
        val b = rgba[o + 2].toInt() and 0xFF
        if (alpha > 0 && maxOf(r, g, b) < 0x80) {
            rgba[o] = 0xE8.toByte()
            rgba[o + 1] = 0xE8.toByte()
            rgba[o + 2] = 0xE8.toByte()
        }
    }
    file.writeBytes(encodePngRgba(width, height, rgba))
}

private fun decodePngToRgba(bytes: ByteArray): Triple<Int, Int, ByteArray>? {
    val signature = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    if (bytes.size < 8 || !signature.indices.all { bytes[it] == signature[it] }) return null

    var width = 0
    var height = 0
    var bitDepth = 0
    var colorType = -1
    var interlace = 0
    var palette: ByteArray? = null
    var transparency: ByteArray? = null
    val compressed = ByteArrayOutputStream()

    var pos = 8
    while (pos + 12 <= bytes.size) {
        val length = readBe32(bytes, pos)
        val type = String(bytes, pos + 4, 4, Charsets.US_ASCII)
        val dataStart = pos + 8
        if (length < 0 || dataStart + length > bytes.size) return null
        when (type) {
            "IHDR" -> {
                width = readBe32(bytes, dataStart)
                height = readBe32(bytes, dataStart + 4)
                bitDepth = bytes[dataStart + 8].toInt() and 0xFF
                colorType = bytes[dataStart + 9].toInt() and 0xFF
                interlace = bytes[dataStart + 12].toInt() and 0xFF
            }
            "PLTE" -> palette = bytes.copyOfRange(dataStart, dataStart + length)
            "tRNS" -> transparency = bytes.copyOfRange(dataStart, dataStart + length)
            "IDAT" -> compressed.write(bytes, dataStart, length)
            "IEND" -> break
        }
        pos = dataStart + length + 4
    }

    if (width <= 0 || height <= 0 || bitDepth != 8 || interlace != 0) return null
    val channels = when (colorType) {
        0, 3 -> 1
        2 -> 3
        4 -> 2
        6 -> 4
        else -> return null
    }
    if (colorType == 3 && palette == null) return null

    val raw = inflateAll(compressed.toByteArray()) ?: return null
    val stride = width * channels
    val expected = height * (stride + 1)
    if (raw.size < expected) return null

    val rows = Array(height) { ByteArray(stride) }
    for (y in 0 until height) {
        val offset = y * (stride + 1)
        val filter = raw[offset].toInt() and 0xFF
        val line = raw.copyOfRange(offset + 1, offset + 1 + stride)
        val prev = if (y > 0) rows[y - 1] else null
        when (filter) {
            0 -> Unit
            1 -> for (x in channels until stride) {
                line[x] = (line[x].toInt() + line[x - channels].toInt()).toByte()
            }
            2 -> if (prev != null) for (x in 0 until stride) {
                line[x] = (line[x].toInt() + prev[x].toInt()).toByte()
            }
            3 -> for (x in 0 until stride) {
                val left = if (x >= channels) line[x - channels].toInt() and 0xFF else 0
                val up = prev?.get(x)?.toInt()?.and(0xFF) ?: 0
                line[x] = (line[x].toInt() + (left + up) / 2).toByte()
            }
            4 -> for (x in 0 until stride) {
                val a = if (x >= channels) line[x - channels].toInt() and 0xFF else 0
                val b = prev?.get(x)?.toInt()?.and(0xFF) ?: 0
                val c = if (prev != null && x >= channels) prev[x - channels].toInt() and 0xFF else 0
                line[x] = (line[x].toInt() + paethPredictor(a, b, c)).toByte()
            }
            else -> return null
        }
        rows[y] = line
    }

    val rgba = ByteArray(width * height * 4)
    for (y in 0 until height) {
        val row = rows[y]
        for (x in 0 until width) {
            val si = x * channels
            val di = (y * width + x) * 4
            when (colorType) {
                0 -> {
                    val v = row[si]
                    rgba[di] = v; rgba[di + 1] = v; rgba[di + 2] = v; rgba[di + 3] = 0xFF.toByte()
                }
                2 -> {
                    rgba[di] = row[si]; rgba[di + 1] = row[si + 1]; rgba[di + 2] = row[si + 2]; rgba[di + 3] = 0xFF.toByte()
                }
                3 -> {
                    val index = row[si].toInt() and 0xFF
                    val pal = palette!!
                    if (index * 3 + 2 >= pal.size) return null
                    rgba[di] = pal[index * 3]
                    rgba[di + 1] = pal[index * 3 + 1]
                    rgba[di + 2] = pal[index * 3 + 2]
                    rgba[di + 3] = if (transparency != null && index < transparency.size) {
                        transparency[index]
                    } else {
                        0xFF.toByte()
                    }
                }
                4 -> {
                    val v = row[si]
                    rgba[di] = v; rgba[di + 1] = v; rgba[di + 2] = v; rgba[di + 3] = row[si + 1]
                }
                6 -> {
                    rgba[di] = row[si]; rgba[di + 1] = row[si + 1]; rgba[di + 2] = row[si + 2]; rgba[di + 3] = row[si + 3]
                }
            }
        }
    }
    return Triple(width, height, rgba)
}

private fun encodePngRgba(width: Int, height: Int, rgba: ByteArray): ByteArray {
    val raw = ByteArrayOutputStream()
    for (y in 0 until height) {
        raw.write(0)
        raw.write(rgba, y * width * 4, width * 4)
    }
    val deflater = Deflater()
    deflater.setInput(raw.toByteArray())
    deflater.finish()
    val compressed = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (!deflater.finished()) {
        val n = deflater.deflate(buffer)
        if (n > 0) compressed.write(buffer, 0, n)
    }
    deflater.end()

    val out = ByteArrayOutputStream()
    out.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
    val ihdr = ByteArrayOutputStream()
    writeBe32(ihdr, width)
    writeBe32(ihdr, height)
    ihdr.write(8) // bit depth
    ihdr.write(6) // RGBA
    ihdr.write(0); ihdr.write(0); ihdr.write(0)
    writePngChunk(out, "IHDR", ihdr.toByteArray())
    writePngChunk(out, "IDAT", compressed.toByteArray())
    writePngChunk(out, "IEND", ByteArray(0))
    return out.toByteArray()
}

private fun writePngChunk(out: ByteArrayOutputStream, type: String, data: ByteArray) {
    writeBe32(out, data.size)
    val typeBytes = type.toByteArray(Charsets.US_ASCII)
    out.write(typeBytes)
    out.write(data)
    val crc = CRC32()
    crc.update(typeBytes)
    crc.update(data)
    writeBe32(out, crc.value.toInt())
}

private fun inflateAll(data: ByteArray): ByteArray? {
    val inflater = Inflater()
    inflater.setInput(data)
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    return try {
        while (!inflater.finished()) {
            val n = inflater.inflate(buffer)
            if (n == 0 && !inflater.finished()) return null
            out.write(buffer, 0, n)
        }
        out.toByteArray()
    } catch (_: Exception) {
        null
    } finally {
        inflater.end()
    }
}

private fun paethPredictor(a: Int, b: Int, c: Int): Int {
    val p = a + b - c
    val pa = kotlin.math.abs(p - a)
    val pb = kotlin.math.abs(p - b)
    val pc = kotlin.math.abs(p - c)
    return if (pa <= pb && pa <= pc) a else if (pb <= pc) b else c
}

private fun readBe32(bytes: ByteArray, offset: Int): Int =
    ((bytes[offset].toInt() and 0xFF) shl 24) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
        (bytes[offset + 3].toInt() and 0xFF)

private fun writeBe32(out: ByteArrayOutputStream, value: Int) {
    out.write((value ushr 24) and 0xFF)
    out.write((value ushr 16) and 0xFF)
    out.write((value ushr 8) and 0xFF)
    out.write(value and 0xFF)
}
