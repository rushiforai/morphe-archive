package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.PatchException

internal data class NativePattern(
    val bytes: ByteArray,
    val mask: ByteArray = ByteArray(bytes.size) { 0xff.toByte() },
) {
    fun find(library: ByteArray, name: String): Int {
        if (bytes.isEmpty() || bytes.size != mask.size || mask.all { it == 0.toByte() }) {
            throw PatchException("Invalid native pattern: $name")
        }
        var match = -1
        for (at in 0..library.size - bytes.size) {
            if (bytes.indices.all { index ->
                ((library[at + index].toInt() xor bytes[index].toInt()) and mask[index].toInt()) == 0
            }) {
                if (match >= 0) throw PatchException("Found native target more than once: $name")
                match = at
            }
        }
        if (match < 0) throw PatchException("Could not find native target: $name")
        return match
    }
}
