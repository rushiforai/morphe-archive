/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Copyright 2026 Hushfeed contributors <https://github.com/SysAdminDoc/hushfeed>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.pilascat.patches.x.applock

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.pilascat.patches.shared.Constants.COMPATIBILITY_X

private const val USE_BIOMETRIC = "android.permission.USE_BIOMETRIC"

private val appLockManifestPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val declared = manifest.elements("uses-permission").any {
                it.attribute("android:name") == USE_BIOMETRIC
            }
            if (!declared) {
                manifest.root.appendChild("uses-permission") {
                    setAttribute("android:name", USE_BIOMETRIC)
                }
            }
        }
    }
}

@Suppress("unused")
val appLockPatch = patch(
    name = "App lock",
    description = "Asks for the fingerprint, face or screen lock when the app opens and when it returns " +
        "after the chosen delay. The preview in recent apps stays blank.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    dependsOn(appLockManifestPatch)

    extendWith("extensions/extension.mpe")

    val timeoutMinutes by intOption(
        key = "timeoutMinutes",
        default = 0,
        values = mapOf(
            "Right away" to 0,
            "After 1 minute" to 1,
            "After 5 minutes" to 5,
            "After 15 minutes" to 15
        ),
        title = "Lock again after",
        description = "How long the app can stay in the background before it asks again.",
        required = true
    )

    execute {
        ApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $APP_LOCK_CLASS->install(Landroid/app/Application;)V"
        )

        AppLockTimeoutMinutesFingerprint.method.addInstructions(
            0,
            """
                const v0, $timeoutMinutes
                return v0
            """
        )
    }
}
