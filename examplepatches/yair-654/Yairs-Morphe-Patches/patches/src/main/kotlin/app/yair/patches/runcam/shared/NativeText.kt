package app.yair.patches.runcam.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile

/*
 * The app's screens are compiled Dart code in lib/<cpu>/libapp.so. Text inside it can be swapped for other
 * text of exactly the same length, without changing anything else in the file. Dart keeps English text as
 * one byte per character and other text (like Chinese) as two bytes per character, so both forms exist.
 */

/** One text swap. [expected] is how many times [old] must be found in each libapp.so. */
internal class TextSwap(val old: String, val new: String, val twoBytesPerChar: Boolean = false, val expected: Int = 1) {
    init {
        require(old.length == new.length) { "\"$new\" must have exactly ${old.length} characters, like \"$old\"" }
    }

    fun bytes(text: String): ByteArray =
        if (twoBytesPerChar) text.toByteArray(Charsets.UTF_16LE) else text.toByteArray(Charsets.ISO_8859_1)
}

/** Applies [swaps] to every libapp.so of the APK (one per CPU type). */
internal fun swapTextInDartCode(swaps: List<TextSwap>) {
    val libraries = listApkEntries("lib/").filter { it.endsWith("/libapp.so") }
    if (libraries.isEmpty()) throw PatchException("No libapp.so found. Is this the RunCam app?")

    for (path in libraries) {
        val file = resourceFile(path)
        val bytes = file.readBytes()
        for (swap in swaps) {
            val found = replaceAll(bytes, swap.bytes(swap.old), swap.bytes(swap.new))
            if (found != swap.expected) {
                throw PatchException("Found \"${swap.old}\" $found times in $path, expected ${swap.expected}")
            }
        }
        file.writeBytes(bytes)
    }
}

private fun replaceAll(data: ByteArray, old: ByteArray, new: ByteArray): Int {
    var count = 0
    var i = 0
    while (i <= data.size - old.size) {
        var match = true
        for (k in old.indices) {
            if (data[i + k] != old[k]) {
                match = false
                break
            }
        }
        if (match) {
            System.arraycopy(new, 0, data, i, new.size)
            count++
            i += old.size
        } else {
            i++
        }
    }
    return count
}
