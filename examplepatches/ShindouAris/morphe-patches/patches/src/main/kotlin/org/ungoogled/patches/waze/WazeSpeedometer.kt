package org.ungoogled.patches.waze

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/** 5.30.5.0 Godot PCK v2. Keep all other scenes and append the edited PackedScene on a 16-byte boundary. */
internal fun stackSpeedometer(stock: ByteArray): ByteArray {
    fun digest(data: ByteArray) = MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }
    if (digest(stock) != "b0f1de18c626f73979a1a8f5ce0fa9f7bc11db6f8cb22cc8c5fc1e751b5cfdae")
        throw PatchException("Unexpected Waze map scene pack")

    val entry = 3052 // Directory entry for the exported speedometer.scn
    val directory = ByteBuffer.wrap(stock).order(ByteOrder.LITTLE_ENDIAN)
    val base = directory.getLong(24)
    val start = (base + directory.getLong(entry)).toInt()
    val size = directory.getLong(entry + 8).toInt()
    val scene = ByteBuffer.allocate(size + 20).order(ByteOrder.LITTLE_ENDIAN)
    // Add a Vector2 to the variant table, then the (scale, variant) pair to SpeedNode.
    scene.put(stock, start, 2651).putInt(10).putFloat(1f).putFloat(1f)
    scene.put(stock, start + 2651, 125).putInt(37).putInt(35)
    scene.put(stock, start + 2776, size - 2776)
    scene.putInt(2280, 36) // variant count
    scene.putInt(2708, 187) // node array length
    scene.putInt(2760, 4) // SpeedNode properties
    scene.putFloat(2288, -2f).putFloat(2292, -182f)
    scene.putFloat(2558, -2.44f).putFloat(2562, 56.32f)
    scene.putFloat(2570, 1.44f).putFloat(2574, 1.44f)

    val output = stock.copyOf((stock.size + scene.capacity() + 15) and -16)
    scene.array().copyInto(output, stock.size)
    ByteBuffer.wrap(output).order(ByteOrder.LITTLE_ENDIAN).apply {
        position(entry)
        putLong(stock.size - base)
        putLong(scene.capacity().toLong())
        put(MessageDigest.getInstance("MD5").digest(scene.array()))
    }
    if (digest(output) != "94843d3ea8d08dd9ac3339a1a0360c3e6a90bd334fecf5b83b51ec5375a94807")
        throw PatchException("Invalid speedometer scene")
    return output
}
