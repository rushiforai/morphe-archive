package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * Both the splash startup gate and MainActivity ask Lo89;->I to turn the
 * remote min/latest version codes into NONE/SOFT/HARD. Returning NONE skips
 * both the soft update prompt and the blocking hard-update screen.
 */
@Suppress("unused")
val vtvgotvBypassForcedUpdatesPatch = patch(
    name = "Bypass forced updates",
    description = "Prevents the remote force-update check from showing soft or blocking update screens.",
    default = false,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        ForceUpdateLevelFingerprint.matchSingle().method.addInstructions(
            0,
            """
                sget-object v0, Lkr2;->x:Lkr2;
                return-object v0
            """.trimIndent(),
        )
    }
}

/**
 * Sets the manifest versionCode to Int.MAX_VALUE so Google Play never
 * overwrites the patched app, while spoofing PackageInfo version-code reads
 * back to the genuine 270101. Build-time only, opt-in.
 */
@Suppress("unused")
val vtvgotvDisablePlayStoreAutoUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never " +
        "overwrites patched VTV Go for Smart TV, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(VTVGOTV_COMPATIBILITY),
    packageName = "vn.vtv.vtvgotv",
    mainActivityType = "Lvn/vtv/vtvgotv/MainActivity;",
    helperMethodPrefix = "vtvgotv",
)
