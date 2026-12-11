package app.morphe.patches.oraimohealth.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared compatibility definition for Oraimo Health.
 * 
 * Targets are listed in most-recent-first order. The patcher applies patches
 * whose fingerprints match the installed app's bytecode, regardless of version
 * target. Version targets are used for the Morphe Manager UI and release notes.
 * 
 * To add support for a new app version:
 *   1. Add the new version to the `targets` list below.
 *   2. Verify that all patch fingerprints still match the new version's bytecode.
 *   3. Run `./gradlew generatePatchesList` to regenerate patches-list.json.
 */
val COMPATIBILITY_ORAIMO_HEALTH = Compatibility(
    name = "oraimo health",
    packageName = "com.transsion.oraimohealth",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x24C875,
    targets = listOf(
        // v2.0.9: method k3() removed, replaced by m3() in LaunchActivity
        AppTarget(version = "2.1.0"),
        // future versions can be added here; the patcher will auto-detect bytecode changes
    )
)
