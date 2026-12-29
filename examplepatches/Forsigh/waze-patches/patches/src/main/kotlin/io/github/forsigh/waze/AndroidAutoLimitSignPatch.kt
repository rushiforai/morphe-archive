package io.github.forsigh.waze

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets

/**
 * Android Auto speed-limit sign size (5.30 only).
 *
 * The phone cluster is a normal View tree and is handled by `Speedometer & limit sign`. The car
 * speedometer is not: Waze draws it from `speedometer.scn` inside the shared Godot pack
 * `assets/res/godot/waze_map_scenes.pck`. In that scene `SpeedLimitNode` is a Sprite2D whose
 * children contain the sign background and `SpeedLimitLabel`; its `scale` is the one knobs that
 * grows the whole sign without touching the speed dial.
 *
 * Measured on 5.30.0.0: `SpeedLimitNode.scale` is (0.919, 0.9), stored as one Vector2 pair in the
 * scene. The pair is unique in that scene, so the edit is a guarded in-place float multiply: the
 * pack layout and file length stay identical, and the guard fails loudly if Waze ever changes the
 * stock value instead of silently scaling the wrong node.
 */
private const val CAR_SCENES_PACK = "assets/res/godot/waze_map_scenes.pck"
private const val CAR_SPEEDOMETER_SCENE = "speedometer.scn"
private const val STOCK_SIGN_X = 0.919f
private const val STOCK_SIGN_Y = 0.9f

private class CarPackEntry(val offset: Int, val size: Int)

private fun carPackEntry(data: ByteArray, suffix: String): CarPackEntry {
    val b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    if (data.size < 100 || data[0] != 'G'.code.toByte() || data[1] != 'D'.code.toByte() ||
        data[2] != 'P'.code.toByte() || data[3] != 'C'.code.toByte()
    ) {
        throw PatchException("$CAR_SCENES_PACK is not a Godot pack")
    }
    val version = b.getInt(4)
    val base = b.getLong(24)
    var p = 96
    val count = b.getInt(p)
    p += 4
    repeat(count) {
        val pathLength = b.getInt(p)
        p += 4
        if (pathLength <= 0 || p + pathLength > data.size) {
            throw PatchException("$CAR_SCENES_PACK: bad path length")
        }
        val path = String(data, p, pathLength, StandardCharsets.UTF_8).trimEnd('\u0000')
        p += pathLength
        val offset = b.getLong(p)
        val size = b.getLong(p + 8)
        p += 16
        p += 16 // md5
        if (version >= 2) p += 4 // per-file flags
        if (path.endsWith(suffix)) {
            return CarPackEntry((base + offset).toInt(), size.toInt())
        }
    }
    throw PatchException("$CAR_SCENES_PACK: $suffix not found")
}

/** First offset of [needle] in this array, or -1. */
private fun ByteArray.indexOfBytes(needle: ByteArray, start: Int = 0): Int {
    if (needle.isEmpty() || needle.size > size) return -1
    var at = start.coerceAtLeast(0)
    while (at <= size - needle.size) {
        var match = true
        for (i in needle.indices) {
            if (this[at + i] != needle[i]) {
                match = false
                break
            }
        }
        if (match) return at
        at++
    }
    return -1
}

/** Offsets of the one stock (0.919, 0.9) pair inside the scene. */
private fun findStockSignScale(scene: ByteArray): List<Int> {
    val needle = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
        .putFloat(STOCK_SIGN_X).putFloat(STOCK_SIGN_Y).array()
    val hits = ArrayList<Int>()
    var at = scene.indexOfBytes(needle)
    while (at >= 0) {
        hits += at
        at = scene.indexOfBytes(needle, at + 1)
    }
    return hits
}

private val carLimitSignResourcePatch = resourcePatch {
    execute {
        val chosen = (androidAutoLimitSignPatch.options["size"]!!.value as String).trim()
        if (chosen.equals("stock", ignoreCase = true)) {
            patchLog("androidAutoLimitSignPatch: stock size kept, the pack is untouched")
            return@execute
        }
        val factor = chosen.removeSuffix("x").removeSuffix("X").toFloatOrNull()
            ?: throw PatchException("AA limit sign size '$chosen' is not Stock, 1.15x, 1.3x, 1.5x or 2x")
        val pack = get(CAR_SCENES_PACK)
        if (!pack.isFile) throw PatchException("$CAR_SCENES_PACK not found")
        val before = pack.length()
        val data = pack.readBytes()
        val entry = carPackEntry(data, CAR_SPEEDOMETER_SCENE)
        val scene = data.copyOfRange(entry.offset, entry.offset + entry.size)
        val hits = findStockSignScale(scene)
        if (hits.size != 1) {
            throw PatchException(
                "androidAutoLimitSignPatch: expected one SpeedLimitNode.scale pair " +
                    "($STOCK_SIGN_X, $STOCK_SIGN_Y) in $CAR_SPEEDOMETER_SCENE, found ${hits.size}",
            )
        }
        val b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val at = entry.offset + hits.single()
        b.putFloat(at, STOCK_SIGN_X * factor)
        b.putFloat(at + 4, STOCK_SIGN_Y * factor)
        pack.writeBytes(data)
        if (pack.length() != before) throw PatchException("$CAR_SCENES_PACK changed size")
        patchLog(
            "androidAutoLimitSignPatch: $CAR_SPEEDOMETER_SCENE SpeedLimitNode.scale " +
                "($STOCK_SIGN_X, $STOCK_SIGN_Y) x$factor",
        )
    }
}

@Suppress("unused")
val androidAutoLimitSignPatch: Patch = bytecodePatch(
    name = "Android Auto limit sign size",
    description = "Makes the speed-limit sign bigger on the Android Auto speedometer without changing the phone cluster.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("UI Customization")
    dependsOn(carLimitSignResourcePatch)

    val size by stringOption(
        key = "size",
        default = "1.3",
        values = linkedMapOf(
            "stock" to "Stock",
            "1.15" to "1.15x",
            "1.3" to "1.3x",
            "1.5" to "1.5x",
            "2" to "2x",
        ),
        title = "AA limit sign size",
        description = "Scales the whole sign (background and number) on the car speedometer only.",
        required = true,
    )

    execute {
        markPresent("aa-limit-sign-size")
        val value = size!!.trim().lowercase().removeSuffix("x")
        requireChoice("androidAutoLimitSignPatch", "size", value, setOf("stock", "1.15", "1.3", "1.5", "2"))
    }
}
