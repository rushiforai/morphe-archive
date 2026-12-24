package arpit.morphe.patches.tracked.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Tracked — workout and nutrition tracker (`com.tracked.mobile`).
     *
     * Tracked is an Expo / React Native app: its business logic and UI are a Hermes v99
     * bytecode bundle (`assets/index.android.bundle`) behind an R8-minified Android shell.
     * The Java layer is the RevenueCat React Native bridge, the PairIP wrapper and the
     * native Expo modules.
     *
     * The complete artifact is a Play split `.apks` container (base APK plus arm64-v8a,
     * en and xxhdpi config splits). The base manifest declares
     * `requiredSplitTypes="base__abi,base__density"`, all native libraries (including
     * `libhermesvm.so` and `libreactnative.so`) live only in the arm64-v8a split, and the
     * base APK has no `lib/` entries, so the base APK alone is not runnable. The whole
     * `.apks` container is the patch input.
     */
    val COMPATIBILITY_TRACKED = Compatibility(
        name = "Tracked",
        packageName = "com.tracked.mobile",
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Green of the launcher icon foreground (#4ADE80).
        appIconColor = 0x4ADE80,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the APKS manifest.
                version = "8.6.3",
                versionCode = 170,
            )
        )
    )
}
