package semicoloncolonel.mobilestream.patches.carrotweather.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.carrotweather.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// CARROT Weather shows a banner "ad" to free users across its pages (the main
// forecast, alerts, daily details, and secret locations). These are the app's
// own joke drawables (AdHelper.adList: assassin_ad, sexbot_ad, girlfriend_ad,
// and so on), not a third-party ad network, and tapping one opens a Premium
// upsell.
//
// The banner is a single Compose composable, AdBannerKt.AdBanner, which takes
// an isMember callback and renders nothing when it returns true:
//
//     if (isMember()) { /* no ad */ } else { /* draw the banner */ }
//
// This forces that check to true at the one call site in the composable, so the
// app's own "member has no ad" path runs and the banner is never drawn. It does
// not touch any other membership check, so no Premium feature is unlocked.
// ─────────────────────────────────────────────────────────────────────────────

private const val AD_BANNER = "Lcom/grailr/carrotweather/ads/AdBannerKt;"

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides the banner ad that the app shows to free users.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = mutableClassDefBy(AD_BANNER).methods.single { it.name == "AdBanner" }
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("AdBanner has no code")

        // The isMember() result: the only Boolean.booleanValue() in the composable.
        val booleanValueIndex = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Ljava/lang/Boolean;" && ref.name == "booleanValue"
                } == true
        }
        if (booleanValueIndex < 0) throw PatchException("AdBanner membership check not found")

        val moveResult = instructions[booleanValueIndex + 1]
        if (moveResult.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("AdBanner membership result not where expected")
        }
        val register = (moveResult as OneRegisterInstruction).registerA

        // Force the result to true, so the following "if member, skip the ad"
        // branch always skips the banner.
        method.addInstruction(booleanValueIndex + 2, "const/16 v$register, 0x1")
    }
}
