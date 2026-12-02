package app.aninetmod.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.aninetmod.patches.shared.Constants.COMPATIBILITY_ANINET

/**
 * Disables the built-in APK self-updater.
 *
 * AniNet checks `https://aninet.app/android/latest_version_info.json` and can download /
 * install `https://aninet.app/android/AniNet.apk`. That endpoint currently serves a *different*
 * build (0.1.6, self-signed with another key), so the updater can never be trusted.
 *
 * The URLs are compiled into the AOT snapshot (`lib/arm64-v8a/libapp.so`), not into dex, so the
 * patch rewrites the string table of the native library in place: each URL is replaced with a
 * same-length variant that 404s. The byte length of the ELF section is unchanged, so the shared
 * object stays loadable.
 */
@Suppress("unused")
val disableUpdaterPatch = patch(
    name = "Disable in-app updater",
    description = "Neutralises the self-updater URLs baked into libapp.so.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANINET)

    execute {
        val candidates = listApkEntries("lib/").filter { it.endsWith("/libapp.so") }
        if (candidates.isEmpty()) throw PatchException("libapp.so not found in APK")

        var patched = 0

        candidates.forEach { entry ->
            val file = resourceFile(entry)
            val bytes = file.readBytes()

            val replacements = listOf(
                // JSON metadata endpoint -> guaranteed 404 (last char only).
                "https://aninet.app/android/latest_version_info.json"
                        to "https://aninet.app/android/latest_version_info.jsoN",
                // APK download endpoint -> guaranteed 404 (last char only).
                "https://aninet.app/android/AniNet.apk"
                        to "https://aninet.app/android/AniNet.apK",
            )

            replacements.forEach { (old, new) ->
                require(old.length == new.length) { "replacement must keep the byte length" }
                val from = old.toByteArray(Charsets.US_ASCII)
                val to = new.toByteArray(Charsets.US_ASCII)
                var offset = bytes.indexOfSlice(from)
                while (offset >= 0) {
                    System.arraycopy(to, 0, bytes, offset, to.size)
                    patched++
                    offset = bytes.indexOfSlice(from, offset + to.size)
                }
            }

            file.writeBytes(bytes)
        }

        if (patched == 0) {
            throw PatchException("No updater URL found in libapp.so (unsupported version?)")
        }
    }
}

private fun ByteArray.indexOfSlice(slice: ByteArray, start: Int = 0): Int {
    if (slice.isEmpty() || slice.size > size) return -1
    var i = start
    val last = size - slice.size
    while (i <= last) {
        var j = 0
        while (j < slice.size && this[i + j] == slice[j]) j++
        if (j == slice.size) return i
        i++
    }
    return -1
}
