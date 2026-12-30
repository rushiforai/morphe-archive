package app.template.patches.besoccer.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BESOCCER
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREFERENCES = "com.rdf.resultados_futbol.preferences"
internal const val FEATURES_DIALOG = "FeaturesInfoDialog"
internal const val SUBSCRIPTION_DIALOG = "AppBillingSubscriptionWebDialogFragment"
internal const val REVIEWED_KEY = "$PREFERENCES.reviewed"

// What the home screen does once consent is settled (6.8.0: ae1.invoke, one case of a merged lambda):
// it shows the features popup, else the subscription popup, else counts towards the rating dialog.
internal object HomePopupsFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    strings = listOf(FEATURES_DIALOG, SUBSCRIPTION_DIALOG, REVIEWED_KEY),
)

// Shows a survey that is waiting (6.8.0: yce.a).
internal object ShowSurveyFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("SurveyDialogFragment"),
)

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

// 2026-12-23, 6.8.0: each popup sits behind one `if-eqz <show>`. The flag is set to false right in front
// of that test, so the home screen takes its own "nothing to show" path (which also marks the screen as
// ready). The rating test reads a remote switch of the app, so false is a stock answer there too. The
// gambling notice and the age question are legal notices and stay.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides the new features, subscription, rating and survey popups.",
) {
    compatibleWith(COMPATIBILITY_BESOCCER)

    execute {
        val home = HomePopupsFingerprint.method
        val survey = ShowSurveyFingerprint.method
        val insns = home.implementation!!.instructions.toList()

        // Find every test before the first edit.
        val tests = listOf(FEATURES_DIALOG, SUBSCRIPTION_DIALOG, REVIEWED_KEY).map { marker ->
            val at = insns.indices.filter { insns[it].string() == marker }.singleOrNull()
                ?: throw PatchException("Disable nags: expected \"$marker\" once in ${home.definingClass}")
            val test = (at - 1 downTo maxOf(0, at - 10)).firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
                ?: throw PatchException("Disable nags: no if-eqz right before \"$marker\"")
            val register = (insns[test] as OneRegisterInstruction).registerA
            if (register > 15) throw PatchException("Disable nags: the test before \"$marker\" uses v$register")
            if (marker == REVIEWED_KEY && insns[test - 1].opcode != Opcode.IGET_BOOLEAN) {
                throw PatchException("Disable nags: the rating dialog no longer asks its remote switch first")
            }
            test to register
        }
        if (tests.map { it.first }.toSet().size != tests.size) throw PatchException("Disable nags: two popups share one test")

        tests.sortedByDescending { it.first }.forEach { (test, register) ->
            home.addInstructionsAtControlFlowLabelChecked(test, "const/4 v$register, 0x0")
        }
        survey.returnEarly()
    }
}
