/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.system

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.returnEarly
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY

/**
 * Hides the activity from the recents preview: sets
 * `setRecentsScreenshotEnabled(false)` (or the hidden
 * `setDisablePreviewScreenshots` fallback pre-API 33). The patch forces
 * the enabled argument to true.
 */
private object SetRecentsScreenshotEnabledFingerprint : Fingerprint(
    definingClass = "Lk93/c4;",
    name = "J",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Z",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("app_switcher_card_hidden_switch_failed")
)

/**
 * Adds an invisible 1x1 FLAG_SECURE window over the activity on
 * API 31–33 (in addition to hiding the preview) so Android cannot store a
 * snapshot of the screen in the app switcher. No-oping it leaves only
 * the preview toggle, which the sibling fingerprint forces on.
 */
private object AddSecureWindowFingerprint : Fingerprint(
    definingClass = "Lk93/c4;",
    name = "K",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("app_switcher_card_secure_window_failed")
)

/**
 * Screen-capture detection holder. Its constructor sets `C` to
 * `SDK_INT >= 34`; both registration paths (activity screen-capture
 * callback and the API 35 screen-recording callback) are gated on that
 * field. Forcing it false after the original store leaves the returned
 * disposables intact while never registering either callback.
 */
private object ScreenCaptureDetectionInitFingerprint : Fingerprint(
    definingClass = "Lj61/b4;",
    name = "<init>",
    parameters = listOf("Lh50/h;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

@Suppress("unused")
val claudeAllowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Allows screenshots/screen recording and shows Claude in the " +
            "recents preview instead of blanking it with a secure window. Also stops " +
            "the app from registering screen-capture detection callbacks.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        AddSecureWindowFingerprint.match().method.returnEarly()

        // static (Activity, boolean): p0 = activity, p1 = enabled flag.
        SetRecentsScreenshotEnabledFingerprint.match().method.addInstructions(
            0,
            "const/16 p1, 0x1"
        )

        val initMatch = ScreenCaptureDetectionInitFingerprint.match()
        val initMethod = initMatch.method
        val owner = initMatch.originalClassDef.type
        val storeIndex = initMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_BOOLEAN &&
                    (this as? ReferenceInstruction)?.reference.let { ref ->
                        ref is FieldReference &&
                                ref.definingClass == owner &&
                                ref.name == "C" &&
                                ref.type == "Z"
                    }
        }
        val storeInstruction = initMethod.getInstruction<TwoRegisterInstruction>(storeIndex)
        val zeroRegister = initMethod
            .getFreeRegisterProvider(storeIndex + 1, 1, storeInstruction.registerB)
            .getFreeRegister4Bit()
        initMethod.addInstructions(
            storeIndex + 1,
            """
                const/4 v$zeroRegister, 0x0
                iput-boolean v$zeroRegister, v${storeInstruction.registerB}, $owner->C:Z
            """.trimIndent()
        )
    }
}
