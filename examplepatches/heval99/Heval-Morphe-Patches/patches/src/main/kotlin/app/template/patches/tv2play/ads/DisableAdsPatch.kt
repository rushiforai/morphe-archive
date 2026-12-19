package app.template.patches.tv2play.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TV2PLAY
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * TV 2 Play fetches a programme's ad data together with its streams (MediaAdUseCase.getMediaAd)
 * and, when playback starts from the beginning, opens it as a MediaAdStream before the programme.
 * Client-side ads (vendors other than "Dai") are played by ImaAdStreamController, which first
 * checks the ad URL: a blank URL ends the ad break at once and the session opens the programme's
 * main stream from the streams the same response delivered.
 *
 * The patch answers "blank" at every ad URL check in ImaAdStreamController.verify, so no IMA ad
 * request is made and each client-side ad break finishes the way the app already handles an empty
 * one. The ad data request itself stays (it carries the programme's streams), and the server-side
 * paths stay stock: "Dai" ads are rejected before the URL checks, and Yospace live streams are
 * video streams that never reach this controller. Ads stitched into live channels therefore stay.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes the ads played before videos.",
) {
    compatibleWith(COMPATIBILITY_TV2PLAY)

    execute {
        val verify = ImaAdStreamVerifyFingerprint.method
        val label = "${verify.definingClass}->verify"
        val insns = verify.instructions.toList()

        // Every isBlank(ad URL) result is forced to true right after its move-result.
        val checks = insns.indices.filter { index ->
            val ref = (insns[index] as? ReferenceInstruction)?.reference as? MethodReference
            insns[index].opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == "Lkotlin/text/StringsKt__StringsKt;" && ref.name == "isBlank"
        }
        if (checks.isEmpty()) throw PatchException("$label no longer checks the ad URL with isBlank")

        // Insert from the last check backwards so the earlier indices stay valid.
        for (call in checks.reversed()) {
            val move = insns.getOrNull(call + 1)
            if (move?.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("$label: isBlank at $call is not followed by move-result (${move?.opcode})")
            }
            val register = (move as OneRegisterInstruction).registerA
            verify.requireNoBranchTargetAt(call + 2, "$label blank ad URL")
            verify.addInstructionsChecked(call + 2, "${const(register)} v$register, 0x1")
        }
    }
}

private fun const(register: Int) = if (register < 16) "const/4" else "const/16"
