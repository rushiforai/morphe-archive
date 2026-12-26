package semicoloncolonel.mobilestream.patches.amcplus.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

// AMC+ keeps React Native and Hermes (libreactnative.so, libhermes.so) in
// the ABI split APK, not in base.apk. Patching base.apk alone, for example
// with "Use installed app" on a Play install, drops them, and the app crashes
// at launch. Refuse with a clear message instead.
//
// A dependency of every AMC+ patch, including the shared Disable auto-updates,
// which also patches other apps. So the check runs only when the input is
// AMC+, and does nothing for any other app.
internal val requireNativeLibrariesPatch = resourcePatch {
    execute {
        val packageName = document("AndroidManifest.xml").use { document ->
            (document.getElementsByTagName("manifest").item(0) as Element).getAttribute("package")
        }
        if (packageName != Constants.COMPATIBILITY.packageName) return@execute

        val present = ABIS.any { abi ->
            try {
                get("lib/$abi/libreactnative.so", true).exists()
            } catch (e: Exception) {
                false
            }
        }
        if (!present) {
            throw PatchException(
                "AMC+'s native libraries are missing from this input. Patch the full " +
                    "bundle (base plus the ABI split). Do not use " +
                    "\"Use installed app\" or a base.apk alone, because the native " +
                    "libraries are in the split and the patched app would crash.",
            )
        }
    }
}
