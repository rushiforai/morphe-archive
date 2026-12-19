package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayInputStream
import java.io.DataInputStream

/** Reads the analyzed startup VM's constant tables without executing its native runtime. */
internal object PairipStrings {
    data class Binding(val type: String, val names: Int, val values: Int, val count: Int)

    fun recover(asset: ByteArray): Map<String, Map<String, String>> {
        val build = StepsAppBuild.forAsset(asset)
        val reader = Reader(asset)
        return build.bindings.associate { binding ->
            val names = reader.array(binding.names, binding.count).map(reader::string)
            val values = reader.array(binding.values, binding.count).map(reader::string)
            if (names.toSet().size != names.size || names.any { !it.matches(Regex("[A-Za-z][A-Za-z0-9]*")) }) {
                throw PatchException("StepsApp has invalid or duplicate protected field names.")
            }
            binding.type to names.zip(values).toMap()
        }
    }

    fun recoverDex(asset: ByteArray): ByteArray {
        val build = StepsAppBuild.forAsset(asset)
        val offset = build.recoveredDexOffset
        val size = Reader(asset).u32(offset + 32).toInt()
        if (size != build.recoveredDexSize || offset + size > asset.size ||
            !asset.copyOfRange(offset, offset + 4).contentEquals(byteArrayOf(100, 101, 120, 10))) {
            throw PatchException("StepsApp embedded lifecycle DEX has an unexpected header.")
        }
        return asset.copyOfRange(offset, offset + size).also {
            StepsAppBuild.requireHash(it, build.recoveredDexSha256, "embedded lifecycle DEX")
        }
    }

    internal class Reader(private val bytes: ByteArray) {
        private fun range(at: Int, count: Int) {
            if (at < 0 || count < 0 || at.toLong() + count > bytes.size) {
                throw PatchException("StepsApp protected table points outside its asset.")
            }
        }

        fun u16(at: Int): Int {
            range(at, 2)
            return (bytes[at].toInt() and 255) or ((bytes[at + 1].toInt() and 255) shl 8)
        }

        fun u32(at: Int): Long {
            range(at, 4)
            return (0..3).fold(0L) { value, index ->
                value or ((bytes[at + index].toLong() and 255) shl (index * 8))
            }
        }

        fun address(at: Int): Int {
            if (bytes.isEmpty()) throw PatchException("Empty StepsApp protected asset.")
            return ((u32(at) xor (bytes.size.toLong() xor 0xffffffffL)) % bytes.size).toInt()
        }

        fun array(at: Int, expectedCount: Int): List<Int> {
            val count = (u16(at) xor at xor 0xffff) and 0xffff
            if (count != expectedCount || count !in 1..100) {
                throw PatchException("StepsApp protected array has an unexpected length.")
            }
            range(at + 2, count * 4)
            return List(count) { address(at + 2 + it * 4) }
        }

        fun string(at: Int): String {
            val descriptor = address(at)
            val data = address(descriptor)
            val key = address(descriptor + 4)
            val length = u16(data) xor u16(key)
            range(data, length + 2)
            range(key, minOf(length + 2, 256))
            val encoded = ByteArray(length + 2)
            encoded[0] = (length ushr 8).toByte()
            encoded[1] = length.toByte()
            for (index in 0 until length) {
                encoded[index + 2] = (bytes[data + index + 2].toInt() xor
                    bytes[key + ((index + 2) and 255)].toInt()).toByte()
            }
            try {
                return DataInputStream(ByteArrayInputStream(encoded)).use { it.readUTF() }
            } catch (error: java.io.UTFDataFormatException) {
                throw PatchException("StepsApp protected string has invalid modified UTF-8.", error)
            }
        }
    }
}
