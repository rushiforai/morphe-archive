package app.morphe.patches.vtmgo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch

@Suppress("unused")
val standaloneBaseInstallPatch = patch(
    name = "Standalone base install",
    description = "Makes the merged VTM GO APK install on its own. VTM GO normally only " +
            "installs as a bundle of split files from the Play Store; this removes the " +
            "\"needs the other pieces\" flag so Android accepts the single merged file."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        val androidNs = "http://schemas.android.com/apk/res/android"

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.removeAttributeNS(androidNs, "requiredSplitTypes")
            root.removeAttributeNS(androidNs, "splitTypes")
        }
    }
}
