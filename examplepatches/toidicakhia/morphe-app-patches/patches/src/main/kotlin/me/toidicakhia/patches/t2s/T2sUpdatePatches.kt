package me.toidicakhia.patches.t2s

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * T2S checks raw.githubusercontent.com for a latest_version JSON on a 7-day
 * throttle and shows an "update available" row in the navigation drawer when
 * the remote version code exceeds 1326 (0x52e). Returning a wrapped failure
 * from the check before it touches the network/cache, and no-oping the drawer
 * observer that inflates the banner, hides the in-app update prompt entirely.
 */
@Suppress("unused")
val t2sDisableInAppUpdateCheckPatch = patch(
    name = "Disable in-app update check",
    description = "Skips the GitHub-hosted latest-version check and hides the update-available prompt.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        // Drawer observer that inflates the update-available row: return null.
        T2sUpdateBannerObserverFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        // Latest-version repository check: return a failed result
        // (Ll/lm4$a is the erased failure value of the Ll/lm4 result class,
        // matching the suspend method's Object return type) without fetching
        // or parsing anything.
        T2sUpdateCheckFingerprint.matchSingle().method.addInstructions(
            0,
            """
                new-instance v0, Ll/lm4${'$'}a;
                new-instance v1, Ljava/lang/Exception;
                const-string v2, "Update check disabled"
                invoke-direct {v1, v2}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V
                invoke-direct {v0, v1}, Ll/lm4${'$'}a;-><init>(Ljava/lang/Throwable;)V
                return-object v0
            """.trimIndent(),
        )
    }
}

/**
 * Sets the manifest versionCode to Int.MAX_VALUE so Google Play never
 * overwrites the patched app, while spoofing PackageInfo version-code reads
 * back to the genuine 1326. Build-time only, opt-in.
 */
@Suppress("unused")
val t2sDisablePlayStoreAutoUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never " +
        "overwrites patched T2S, while returning the genuine versionCode inside the app. " +
        "Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(T2S_COMPATIBILITY),
    packageName = "hesoft.T2S",
    mainActivityType = "Lhesoft/T2S/AppActivity;",
    helperMethodPrefix = "t2s",
    onlyWhenPackageMatches = true,
)
