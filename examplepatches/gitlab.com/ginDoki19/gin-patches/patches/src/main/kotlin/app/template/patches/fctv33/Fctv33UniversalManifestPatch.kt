package app.template.patches.fctv33

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import org.w3c.dom.Element

/** The stock APK has phone and TV launchers but incorrectly requires leanback on all devices. */
internal val fctv33UniversalManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FCTV33)
    execute {
        check(packageMetadata.packageName == "com.fctv77.app" && packageMetadata.versionName == "3.0.324" && packageMetadata.versionCode == "324") { "Unsupported FCTV33 version." }
        val androidNs = "http://schemas.android.com/apk/res/android"
        document("AndroidManifest.xml").use { doc ->
            val features = doc.getElementsByTagName("uses-feature")
            val leanback = (0 until features.length).map { features.item(it) as Element }
                .filter { it.getAttributeNS(androidNs, "name") == "android.software.leanback" }
            check(leanback.size == 1) { "Expected exactly one leanback feature." }
            val required = leanback.single().getAttributeNS(androidNs, "required")
            check(required == "true" || required == "false") { "Unexpected leanback requirement: $required" }
            leanback.single().setAttributeNS(androidNs, "android:required", "false")
        }
    }
}
