package app.template.patches.bookly.misc.consent

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BOOKLY
import app.template.patches.shared.misc.ads.alwaysJumpWithoutConsentForm
import app.template.patches.shared.misc.ads.neverShowRequiredConsentForm
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The splash screen (onboarding) and MainActivity both start the consent check. Bookly starts Google's ads only while
// UMP's canRequestAds() is true, which it is not without an answer. "Privacy options" in the settings calls
// showPrivacyOptionsForm itself and still opens the form.
@Suppress("unused")
val skipAdConsentFormPatch = bytecodePatch(
    name = "Skip ad consent form",
    description = "Skips the ad consent form.",
) {
    compatibleWith(COMPATIBILITY_BOOKLY)

    execute {
        // 1. The form for users who have not answered yet.
        LoadAndShowConsentFormFingerprint.method.neverShowRequiredConsentForm()

        // 2. The privacy options form, shown at start to users who turned personalised ads off in an older Bookly. The
        // check always takes the app's own way out for when that form is not available: finish(false, callback). The
        // move to the new consent stays pending, so nothing is recorded as answered.
        ConsentCheckedFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val show = ConsentCheckedFingerprint.instructionMatches.single().index
            val branch = (show downTo 0).firstOrNull { code[it].opcode == Opcode.IF_EQZ }
                ?: throw PatchException("Skip ad consent form: the privacy options form is shown without a check")
            val without = (code[branch] as BuilderOffsetInstruction).target.location.index
            val finish = (code[without] as? ReferenceInstruction)?.reference as? MethodReference
            if (finish?.returnType != "V" || code[without + 1].opcode != Opcode.RETURN_VOID ||
                finish.parameterTypes.map(CharSequence::toString) != listOf("Z", "Lkotlin/jvm/functions/Function0;")
            ) {
                throw PatchException("Skip ad consent form: without a privacy options form the check does not finish at once")
            }
            alwaysJumpWithoutConsentForm(branch)
        }
    }
}
