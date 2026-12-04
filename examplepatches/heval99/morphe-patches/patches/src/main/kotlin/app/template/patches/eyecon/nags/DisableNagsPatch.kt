package app.template.patches.eyecon.nags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides rating prompts and promo cards.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // 1. The "rate us" dialog is never built (the caller sees "not shown").
        RateUsDialogFingerprint.method.returnEarly(false)

        // 2. The push-triggered popup entry cancels itself when the static isRateUsDone() check
        // (its first call) is true, so that check answers true everywhere.
        val entry = RatePopupEntryFingerprint.method
        val check = entry.implementation!!.instructions.firstNotNullOfOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { insn.opcode == Opcode.INVOKE_STATIC }
        }
        if (check == null || check.returnType != "Z" || check.parameterTypes.isNotEmpty()) {
            throw PatchException("Disable nags: ${entry.definingClass}->${entry.name} does not start with a static ()Z check")
        }
        val rateDone = mutableClassDefBy(check.definingClass).methods.singleOrNull {
            it.name == check.name && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        } ?: throw PatchException("Disable nags: isRateUsDone check ${check.definingClass}->${check.name} not found")
        // Make sure it really is the rate-us state read (pref "eia_done"), not another static check
        // that took its place after R8 inlined it.
        val readsRateDone = rateDone.implementation!!.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == RATE_DONE_KEY
        }
        if (!readsRateDone) {
            throw PatchException("Disable nags: ${rateDone.definingClass}->${rateDone.name} does not read \"$RATE_DONE_KEY\"")
        }
        rateDone.returnEarly(true)

        // 3. The Google in-app review listener does nothing (it only launches the review flow
        // or logs the failure).
        GoogleReviewCompleteFingerprint.method.returnEarly()

        // 4. Default-SMS promo: the card and the full-screen promo flags read false after their
        // remote-config lookups, the state a server with both promos off gives. The SMS tab itself
        // keeps working.
        val promo = SmsPromoRefreshFingerprint.method
        for (key in listOf(SMS_PROMO_CARD_KEY, SMS_PROMO_FULLSCREEN_KEY)) {
            val insns = promo.implementation!!.instructions.toList()
            val at = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key }
            if (at < 0) throw PatchException("Disable nags: ${promo.name} lost \"$key\"")
            val call = insns.getOrNull(at + 1)
            val callRef = (call as? ReferenceInstruction)?.reference as? MethodReference
            val result = insns.getOrNull(at + 2)
            if (call?.opcode != Opcode.INVOKE_STATIC || callRef?.returnType != "Z" || result?.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Disable nags: \"$key\" is not read through a static (String)Z call in ${promo.name}")
            }
            if (insns[at + 2].location.labels.isNotEmpty() || insns.getOrNull(at + 3)?.location?.labels?.isNotEmpty() == true) {
                throw PatchException("Disable nags: branch target next to the \"$key\" read")
            }
            val register = (result as OneRegisterInstruction).registerA
            promo.addInstructionChecked(at + 3, "const/${if (register < 16) "4" else "16"} v$register, 0x0")
        }
    }
}
