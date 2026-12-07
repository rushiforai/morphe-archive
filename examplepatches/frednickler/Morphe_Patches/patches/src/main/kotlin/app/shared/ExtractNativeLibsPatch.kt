package app.shared

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Shared internal resource patch that sets `android:extractNativeLibs="true"` in
 * `AndroidManifest.xml`.
 *
 * ### Why this is needed
 * Apps targeting Android 15/16 (`targetSdkVersion >= 35`) such as Swellnet and True Surf ship
 * with `android:extractNativeLibs="false"`, which requires every `.so` inside the APK to be
 * stored uncompressed and aligned on a 16 KB boundary on 16 KB page-size devices. Because
 * `morphe-patcher`'s `ApkUtils` aligns `.so` entries to 4 KB (`1024 * 4`), installing a repacked
 * APK with `extractNativeLibs="false"` fails on modern physical devices with:
 * `INSTALL_FAILED_NO_MATCHING_ABIS: Failed to extract native libraries, res=-113`.
 *
 * Setting `android:extractNativeLibs="true"` in `AndroidManifest.xml` allows Android's
 * PackageManager to extract native libraries cleanly on both 4 KB and 16 KB devices — whether
 * patched via Morphe Manager or locally.
 */
internal val extractNativeLibsPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: return@use
            application.setAttribute("android:extractNativeLibs", "true")
        }
    }
}
