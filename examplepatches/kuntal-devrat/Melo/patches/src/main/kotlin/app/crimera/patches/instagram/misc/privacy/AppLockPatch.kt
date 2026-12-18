/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Copyright 2026 Hushfeed contributors <https://github.com/SysAdminDoc/hushfeed>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.privacy

import app.crimera.patches.instagram.misc.extension.hooks.instagramInitHook
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val APP_LOCK_DESCRIPTOR = "$PATCHES_DESCRIPTOR/privacy/AppLock;"

@Suppress("unused")
val appLockPatch = patch(
    name = "App lock",
    description = "Asks for your fingerprint, face or screen lock when opening Instagram and when returning to it.",
    default = true,
) {
    dependsOn(settingsPatch)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        instagramInitHook.fingerprint.method.apply {
            val superIndex = indexOfFirstInstructionOrThrow(Opcode.INVOKE_SUPER)
            addInstruction(
                superIndex + 1,
                "invoke-static/range {p0 .. p0}, $APP_LOCK_DESCRIPTOR->install(Landroid/app/Application;)V",
            )
        }

        enableSettings("appLock")
    }
}
