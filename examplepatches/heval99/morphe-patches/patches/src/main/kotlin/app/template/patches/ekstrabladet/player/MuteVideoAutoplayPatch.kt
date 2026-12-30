package app.template.patches.ekstrabladet.player

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.template.patches.ekstrabladet.misc.WebViewSetupFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_EKSTRABLADET
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Mute video autoplay"
private const val REQUIRES_GESTURE = "setMediaPlaybackRequiresUserGesture"

/**
 * The app lets its pages start video and sound without a tap. Android's own default (a tap is needed) goes back in.
 * Podcasts play in the app's own player, not in the page, so they still start at the first tap. Chromium lets a
 * silent video start by itself, and the site makes use of that (seen on the emulator, 2026-12-26).
 */
@Suppress("unused")
val muteVideoAutoplayPatch = bytecodePatch(
    name = PATCH,
    description = "Videos that start on their own play without sound until you tap them.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EKSTRABLADET)

    execute {
        WebViewSetupFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val at = code.indices.single { ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == REQUIRES_GESTURE }
            if (code[at].opcode != Opcode.INVOKE_VIRTUAL) throw PatchException("$PATCH: $REQUIRES_GESTURE is called differently")
            val (settings, value) = (code[at] as FiveRegisterInstruction).let { it.registerC to it.registerD }
            requireNoBranchTargetAt(at, PATCH)

            // The app's `false` is used for other calls later on, so `true` gets a register of its own.
            val required = findFreeRegister(at, settings, value)
            replaceInstruction(at, "invoke-virtual { v$settings, v$required }, Landroid/webkit/WebSettings;->$REQUIRES_GESTURE(Z)V")
            addInstructionChecked(at, "const/4 v$required, 0x1")
        }
    }
}
