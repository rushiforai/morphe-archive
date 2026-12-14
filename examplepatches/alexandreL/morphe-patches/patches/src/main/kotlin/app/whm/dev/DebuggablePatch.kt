package app.whm.dev

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.whm.shared.Constants.COMPATIBILITY_WHM
import org.w3c.dom.Element

/**
 * Patch de développement uniquement : rend l'APK debuggable pour pouvoir inspecter les
 * bases SQLite, Hive et shared_preferences via `adb shell run-as`.
 *
 * `default = false` : il n'est jamais appliqué par défaut dans un bundle de release.
 */
@Suppress("unused")
val debuggablePatch = patch(
    name = "Make app debuggable (dev)",
    description = "Active android:debuggable pour inspecter les données locales avec run-as. " +
        "À réserver au debug, ne pas publier.",
    default = false
) {
    compatibleWith(COMPATIBILITY_WHM)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            app.setAttributeNS(
                "http://schemas.android.com/apk/res/android",
                "android:debuggable",
                "true"
            )
        }
    }
}
