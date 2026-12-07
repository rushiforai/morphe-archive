package app.artur9010.patches.eufymake.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile

/**
 * Anker Make is a Flutter app. Everything the patches need to change lives in the Dart AOT
 * snapshot (`libapp.so`), not in DEX: the DEX is an Ijiami (爱加密) shell that decrypts the real
 * classes at runtime, so it cannot be patched statically.
 *
 * The snapshot keeps string literals as plain UTF-8 bytes in its read-only data. Replacing one
 * with a literal of the exact same byte length is safe for the snapshot layout, which is why
 * [replaceLiterals] refuses anything else. The old literal must exist exactly once: a snapshot
 * where it is missing or duplicated belongs to a different build, and silently continuing would
 * ship a patch that does nothing.
 */
internal object DartSnapshot {
    /** Snapshots of every ABI the XAPK may carry. */
    private val PATHS = listOf(
        "lib/arm64-v8a/libapp.so",
        "lib/armeabi-v7a/libapp.so",
        "lib/x86_64/libapp.so",
    )

    /**
     * Replaces each key of [replacements] with its value in every `libapp.so` of the APK.
     *
     * @param appName The app name to name in a failure, such as `Anker Make`.
     * @param version The supported version to name in a failure.
     */
    fun replaceLiterals(
        appName: String,
        version: String,
        replacements: Map<String, String>,
    ) {
        replacements.keys.forEach { original ->
            val replacement = replacements.getValue(original)
            if (original.toByteArray().size != replacement.toByteArray().size) {
                throw PatchException(
                    "Bug in the patch: '$replacement' is not the same length as '$original'",
                )
            }
        }

        val paths = listApkEntries("lib/").filter { it in PATHS }
        if (paths.isEmpty()) {
            throw PatchException(
                "$appName $version has no libapp.so in the APK. Apply the patches to the full " +
                    "XAPK, not to the base APK alone.",
            )
        }

        paths.forEach { path -> patch(path, appName, version, replacements) }
    }

    private fun patch(
        path: String,
        appName: String,
        version: String,
        replacements: Map<String, String>,
    ) {
        val file = resourceFile(path)
        val bytes = file.readBytes()

        replacements.forEach { (original, replacement) ->
            val needle = original.toByteArray()
            val occurrences = bytes.indicesOf(needle)
            if (occurrences.size != 1) {
                throw PatchException(
                    "'$original' was found ${occurrences.size} times in $path. $appName " +
                        "$version is probably unsupported; re-resolve the literal against the " +
                        "new libapp.so and update Constants.kt and the patch together.",
                )
            }

            val offset = occurrences.single()
            replacement.toByteArray().copyInto(bytes, offset)
        }

        file.writeBytes(bytes)
    }

    private fun ByteArray.indicesOf(needle: ByteArray): List<Int> {
        if (needle.isEmpty() || needle.size > size) return emptyList()

        val matches = mutableListOf<Int>()
        var index = 0
        while (index <= size - needle.size) {
            if (this[index] == needle[0] && needle.indices.all { this[index + it] == needle[it] }) {
                matches += index
                index += needle.size
            } else {
                index++
            }
        }
        return matches
    }
}
