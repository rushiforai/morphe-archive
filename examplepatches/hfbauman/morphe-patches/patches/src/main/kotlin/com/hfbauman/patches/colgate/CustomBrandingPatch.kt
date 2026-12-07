package com.hfbauman.patches.colgate

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.hfbauman.patches.colgate.ColgateConstants.COMPATIBILITY_COLGATE_CONNECT
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream

@Suppress("unused")
val customBrandingPatch = resourcePatch(
    name = "Custom branding",
    description = "Changes the app name and/or recolors the red launcher icon to blue.",
    default = false
) {
    compatibleWith(COMPATIBILITY_COLGATE_CONNECT)

    val appName by stringOption(
        key = "appName",
        default = "Colgate Offline",
        title = "App name",
        description = "Custom launcher name for the app. Leave empty to keep the original name."
    )

    val blueIcon by booleanOption(
        key = "blueIcon",
        default = true,
        title = "Blue app icon",
        description = "Recolors the red Colgate launcher icons to blue across all densities."
    )

    execute {
        val customName = appName?.trim()
        if (!customName.isNullOrEmpty()) {
            document("AndroidManifest.xml").use { doc ->
                val appNode = doc.getElementsByTagName("application").item(0)
                val labelAttr = appNode?.attributes?.getNamedItem("android:label")
                if (labelAttr != null) {
                    labelAttr.nodeValue = customName
                }
            }
        }

        if (blueIcon == true) {
            val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
            val iconNames = listOf("ic_launcher.png", "ic_launcher_round.png")
            for (density in densities) {
                for (suffix in listOf("-v4", "")) {
                    for (iconName in iconNames) {
                        val relPath = "res/mipmap-$density$suffix/$iconName"
                        val file = try {
                            get(relPath, true)
                        } catch (_: Exception) {
                            null
                        }
                        if (file != null && file.exists() && file.isFile) {
                            recolorPngRedToBlue(file)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pure-JVM / Android-API-26-safe PNG red-to-blue recolorer (supports 8-bit RGB and RGBA PNGs).
 */
private fun recolorPngRedToBlue(file: File) {
    val bytes = file.readBytes()
    if (bytes.size < 33) return

    // Verify PNG signature
    val sig = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    for (i in sig.indices) {
        if (bytes[i] != sig[i]) return
    }

    val input = DataInputStream(ByteArrayInputStream(bytes))
    input.skipBytes(8)

    var width = 0
    var height = 0
    var bitDepth = 0
    var colorType = 0
    var ihdrData: ByteArray? = null
    val idatStream = ByteArrayOutputStream()

    while (input.available() >= 12) {
        val length = input.readInt()
        val typeBytes = ByteArray(4)
        input.readFully(typeBytes)
        val type = String(typeBytes, Charsets.US_ASCII)
        val data = ByteArray(length)
        if (length > 0) input.readFully(data)
        input.readInt() // CRC

        when (type) {
            "IHDR" -> {
                ihdrData = data
                val ihdrIn = DataInputStream(ByteArrayInputStream(data))
                width = ihdrIn.readInt()
                height = ihdrIn.readInt()
                bitDepth = ihdrIn.readUnsignedByte()
                colorType = ihdrIn.readUnsignedByte()
            }
            "IDAT" -> idatStream.write(data)
            "IEND" -> break
        }
    }

    // Only handle 8-bit RGB (2) or RGBA (6)
    val bpp = when (colorType) {
        2 -> 3
        6 -> 4
        else -> return
    }
    if (bitDepth != 8 || width <= 0 || height <= 0 || ihdrData == null) return

    val raw = InflaterInputStream(ByteArrayInputStream(idatStream.toByteArray()), Inflater()).use { it.readBytes() }
    val stride = width * bpp
    if (raw.size < height * (stride + 1)) return

    val recon = ByteArray(height * stride)
    for (y in 0 until height) {
        val filter = raw[y * (stride + 1)].toInt() and 0xFF
        val rowInOffset = y * (stride + 1) + 1
        val rowOutOffset = y * stride
        val prevRowOffset = (y - 1) * stride

        for (x in 0 until stride) {
            val rawByte = raw[rowInOffset + x].toInt() and 0xFF
            val a = if (x >= bpp) recon[rowOutOffset + x - bpp].toInt() and 0xFF else 0
            val b = if (y > 0) recon[prevRowOffset + x].toInt() and 0xFF else 0
            val c = if (x >= bpp && y > 0) recon[prevRowOffset + x - bpp].toInt() and 0xFF else 0

            val value = when (filter) {
                0 -> rawByte
                1 -> (rawByte + a) and 0xFF
                2 -> (rawByte + b) and 0xFF
                3 -> (rawByte + ((a + b) ushr 1)) and 0xFF
                4 -> (rawByte + paethPredictor(a, b, c)) and 0xFF
                else -> rawByte
            }
            recon[rowOutOffset + x] = value.toByte()
        }
    }

    // Recolor red pixels -> crisp cobalt/royal blue while preserving white & neutral grays
    var idx = 0
    while (idx < recon.size) {
        val r = recon[idx].toInt() and 0xFF
        val g = recon[idx + 1].toInt() and 0xFF
        val b = recon[idx + 2].toInt() and 0xFF
        val maxGB = if (g > b) g else b
        if (r > maxGB) {
            val redness = r - maxGB
            val newR = b
            val newG = (g + (redness * 35) / 100).coerceAtMost(255)
            val newB = r
            recon[idx] = newR.toByte()
            recon[idx + 1] = newG.toByte()
            recon[idx + 2] = newB.toByte()
        }
        idx += bpp
    }

    // Re-encode with filter type 0 (None)
    val filteredOut = ByteArrayOutputStream(height * (stride + 1))
    for (y in 0 until height) {
        filteredOut.write(0)
        filteredOut.write(recon, y * stride, stride)
    }

    val compressedIdat = ByteArrayOutputStream()
    DeflaterOutputStream(compressedIdat, Deflater(Deflater.DEFAULT_COMPRESSION)).use {
        it.write(filteredOut.toByteArray())
    }

    val outPng = ByteArrayOutputStream()
    val dataOut = DataOutputStream(outPng)
    dataOut.write(sig)
    writeChunk(dataOut, "IHDR", ihdrData)
    writeChunk(dataOut, "IDAT", compressedIdat.toByteArray())
    writeChunk(dataOut, "IEND", ByteArray(0))
    dataOut.flush()

    file.writeBytes(outPng.toByteArray())
}

private fun paethPredictor(a: Int, b: Int, c: Int): Int {
    val p = a + b - c
    val pa = kotlin.math.abs(p - a)
    val pb = kotlin.math.abs(p - b)
    val pc = kotlin.math.abs(p - c)
    return when {
        pa <= pb && pa <= pc -> a
        pb <= pc -> b
        else -> c
    }
}

private fun writeChunk(out: DataOutputStream, type: String, data: ByteArray) {
    val typeBytes = type.toByteArray(Charsets.US_ASCII)
    out.writeInt(data.size)
    out.write(typeBytes)
    if (data.isNotEmpty()) out.write(data)
    val crc = CRC32()
    crc.update(typeBytes)
    if (data.isNotEmpty()) crc.update(data)
    out.writeInt(crc.value.toInt())
}
