package app.template.patches.runna.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RUNNA = Compatibility(
        name = "Runna",
        packageName = "com.runbuddy.prod",
        // APKCUBE distributes Runna as an APKS split container (base APK plus ABI
        // and density splits); the base APK alone is not installable.
        apkFileType = ApkFileType.APKS,
        // Charcoal of the launcher icon background.
        appIconColor = 0x1B1B1B,
        targets = listOf(
            AppTarget(
                // 8.63.0 as reported by the APKS container header (versionCode 2090).
                version = "8.63.0",
                versionCode = 2090,
            ),
            AppTarget(
                // 9.0.0 as reported by the merged APKS manifest (versionCode 2098,
                // targetSdk 36). Anchor re-verification for 9.0.0 lives in docs/runna.md.
                version = "9.0.0",
                versionCode = 2098,
            ),
            AppTarget(
                // 9.1.0 (APKS container versionCode 2099, BuildConfig 0x833,
                // targetSdk 36). Re-verified 2026-12-18 against the apktool tree:
                // every native anchor resolves — RevenueCat EntitlementInfosMapperKt
                // name-stable, the expo-fetch premium-rewrite callback is unchanged
                // from 9.0.0 (lambda Lzj/e$c, resolver LOj/s;), and the Hermes
                // anchors (lockedV3, FREE_TRIAL_LOCKED, subscriptionStatusV2,
                // ROUTE_PAYWALL_STACK, runna.com/events) are all present. Tree diff
                // 9.0.0 -> 9.1.0: one Embrace class, BuildConfig, two tab icons
                // (support -> messaging), the runtime-version string, and the bundle.
                version = "9.1.0",
                versionCode = 2099,
            ),
        )
    )
}
