package arpit.morphe.patches.callisthenicslab.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Calisthenics Lab — Flutter (Dart AOT) app with an R8-obfuscated Android shell.
     *
     * The patch input is the split-merged standalone APK pulled from the device
     * (base + arm64-v8a + locale + density splits merged with APKEditor, split
     * requirements stripped). It is self-contained and arm64-v8a only, so no split
     * container is needed; a bare store `base.apk` has neither native libraries nor
     * the config resources and is not usable.
     *
     * The merged APK's inherited Play signatures are broken by the merge
     * (`apksigner`: DOES NOT VERIFY), so the normal Morphe re-sign step is required.
     * Because of that, the PairIP patch is mandatory for the app to launch.
     *
     * No `signatures` entry: the input does not verify, so its signer certificates
     * cannot be used to gate compatibility.
     */
    val COMPATIBILITY_CALISTHENICSLAB = Compatibility(
        name = "Calisthenics Lab",
        packageName = "com.musclemind.calisthenicslabapp",
        apkFileType = ApkFileType.APK,
        // Orange of the adaptive launcher icon background (`ic_launcher_background`).
        appIconColor = 0xFF6B35,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the APK manifest.
                version = "2026.11.9",
                versionCode = 2026110901,
            )
        )
    )
}
