package app.template.patches.soundhound.consent

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOUNDHOUND
import app.template.patches.shared.misc.ads.alwaysJumpWithoutConsentForm
import app.template.patches.soundhound.ads.disableAdsPatch
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The splash screen waits for ConsentManager's callback before it opens the app. The consent check still runs; its answer
// always takes the way for "no form available", finish(callback, activity), which stock also ends in after the form, after
// an error and when no answer is needed. No other app code reads the answer, and the app has no privacy options to reopen it.
@Suppress("unused")
val skipAdConsentFormPatch = bytecodePatch(
    name = "Skip ad consent form",
    description = "Skips the ad consent form. Also turns on \"Disable ads\".",
) {
    compatibleWith(COMPATIBILITY_SOUNDHOUND)

    // SoundHound starts its ads whatever the answer is, so without the form there must be no ads either.
    dependsOn(disableAdsPatch)

    execute {
        ConsentCheckedFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val branch = ConsentCheckedFingerprint.instructionMatches.last().index
            // Without a form: INSTANCE.finish(callback, activity).
            val without = (code[branch] as BuilderOffsetInstruction).target.location.index
            val finish = (code[without + 1] as? ReferenceInstruction)?.reference as? MethodReference
            if (finish?.definingClass != CONSENT_MANAGER || finish.returnType != "V" ||
                finish.parameterTypes.map(CharSequence::toString) != listOf("Lkotlin/jvm/functions/Function0;", "Landroid/app/Activity;")
            ) {
                throw PatchException("Skip ad consent form: without a form the consent check does not finish at once")
            }
            alwaysJumpWithoutConsentForm(branch)
        }
    }
}
