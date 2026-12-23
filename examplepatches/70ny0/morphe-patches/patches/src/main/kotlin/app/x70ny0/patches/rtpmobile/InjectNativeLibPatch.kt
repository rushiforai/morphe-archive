package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import org.w3c.dom.Element

// The genuine token-manager authentication (the identifier, endpoint and signing scheme) lives in
// a small native library instead of in the dex, so it is not sitting in plain sight in the patched
// app. This patch drops that library into the app, for every ABI the app actually ships, and makes
// sure the libraries are unpacked at install time.
private val ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

@Suppress("unused")
val injectNativeLibPatch = rawResourcePatch(
    "Content loading support",
    "Adds a component the content-loading fix needs.",
    false,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        // Only add the library for ABIs the app already ships, so no stray ABI directory is
        // introduced. Falls back to arm64 (the only ABI the store build carries) if the probe
        // finds nothing.
        val present = ABIS.filter { listApkEntries("lib/$it").isNotEmpty() }
            .ifEmpty { listOf("arm64-v8a") }

        var added = 0
        for (abi in present) {
            val source = object {}.javaClass.getResourceAsStream("/rtpmobile/$abi/libnetutil.so")
                ?: continue
            source.use { input ->
                get("lib/$abi/libnetutil.so").outputStream().use { output -> input.copyTo(output) }
            }
            added++
        }
        if (added == 0) throw PatchException("no native library could be added for any ABI")

        // The app ships extractNativeLibs=false (libraries mapped straight from the apk). Flip it so
        // the installer unpacks the added library and the dynamic loader can find it.
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:extractNativeLibs", "true")
        }
    }
}
