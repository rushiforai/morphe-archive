/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.codepush

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.fantalab.patches.shared.COMPATIBILITY

/** `MainApplication$a.getJSBundleFile()`, the React Native host's bundle path hook. */
internal object FantalabJsBundleFileFingerprint : Fingerprint(
    definingClass = "Lcom/fantalab/app/MainApplication\$a;",
    name = "getJSBundleFile",
    returnType = "Ljava/lang/String;",
)

/**
 * `CodePush.getDeploymentKey()`, obfuscated as `a.g()`. `getConfiguration()` puts its value in
 * the map read by `codePush.sync`, so an empty key makes the sync a no-op.
 */
internal object CodePushDeploymentKeyFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/codepush/react/a;",
    name = "g",
    returnType = "Ljava/lang/String;",
)

/**
 * Points the React Native host at the embedded bundle and blanks the deployment key. Both edits
 * are needed: either one alone leaves the app running the CodePush copy.
 */
val disableCodePushPatch = patch(
    name = "Disable CodePush (use embedded bundle)",
    description = "Makes the app run the JS bundle shipped in the APK instead of the CodePush " +
        "bundle downloaded into app data, and disables the CodePush deployment key so no OTA " +
        "bundle is fetched. Required for the premium patch to take effect.",
) {
    compatibleWith(COMPATIBILITY)

    execute {
        // React Native falls back to getBundleAssetName() ("index.android.bundle") when
        // getJSBundleFile() returns null.
        FantalabJsBundleFileFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // getConfiguration() puts this key in the map read by codePush.sync; an empty key makes
        // the sync call a no-op.
        CodePushDeploymentKeyFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """,
        )
    }
}
