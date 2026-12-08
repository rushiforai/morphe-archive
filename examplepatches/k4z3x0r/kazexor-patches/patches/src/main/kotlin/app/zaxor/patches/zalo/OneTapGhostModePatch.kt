package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val oneTapGhostModePatch = patch(
    name = "One-tap Ghost Mode",
    description = "Master 1-tap stealth toggle in Zaxor Settings that enables all 6 privacy shields (read receipts, delivery receipts, typing, voice recording, story views, and online status) and restores your prior settings cleanly when turned off.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 26), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.ONE_TAP_GHOST_MODE, selfReportedHook = true)
        attachZaxorSettings("attachOneTapGhostMode")
    }
}
