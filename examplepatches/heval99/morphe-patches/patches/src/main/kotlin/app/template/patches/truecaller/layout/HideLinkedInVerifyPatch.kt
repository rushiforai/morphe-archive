package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// LinkedInPromo.FEATURE in extensions/truecaller must match.
internal const val HIDE_LINKEDIN_VERIFY = "truecaller.hide_linkedin_verify"
internal const val LINKEDIN_PROMO_CLASS = "Lapp/template/extension/truecaller/LinkedInPromo;"

// A Heval Controls feature (#252). The profile screen draws the sticky "Verify on LinkedIn" promo card
// only while its view state (LinkedInStickyPromoViewState, a data class with one boolean isVisible) is
// true. The state is found by its toString, and its one constructor (Z)V passes the flag through
// LinkedInPromo.linkedInPromoVisible(Z)Z first, which answers false while the switch is on and the
// stock flag otherwise. The state is rebuilt on each refresh of the screen, so no restart is needed.
// "Get verified" is a separate row with its own flag and is not touched.
@Suppress("unused")
val hideLinkedInVerifyPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = HIDE_LINKEDIN_VERIFY,
        name = "Hide Verify on LinkedIn",
        description = "Hides the Verify on LinkedIn promo on your profile.",
        category = TruecallerControlsCategory.PROFILE_MENU,
        default = false,
    ),
    default = true,
) {
    classDefBy(LINKEDIN_PROMO_CLASS)

    // 1. The state class and its isVisible field, by the data class toString.
    val toString = LinkedInStickyPromoStateToStringFingerprint.method
    val stateType = toString.definingClass
    val fields = toStringFields(toString, stateType)
    val visible = fields.singleOrNull()?.takeIf { (name, field) -> name == "isVisible" && field.type == "Z" }?.second
        ?: throw PatchException("$stateType.toString does not print one boolean isVisible: ${fields.map { it.first }}")

    // 2. Its only constructor is (Z)V and stores p1 into isVisible.
    val constructors = mutableClassDefBy(stateType).methods.filter { it.name == "<init>" }
    val constructor = constructors.singleOrNull()
        ?.takeIf { it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.implementation != null }
        ?: throw PatchException("$stateType: expected one (Z)V constructor, found ${constructors.map { it.parameterTypes }}")
    val p1 = constructor.implementation!!.registerCount - 1
    val stores = constructor.instructions.filter { insn ->
        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
        insn.opcode == Opcode.IPUT_BOOLEAN && field?.definingClass == stateType && field.name == visible.name
    }
    if (stores.size != 1 || (stores.single() as TwoRegisterInstruction).registerA != p1) {
        throw PatchException("$stateType.<init>(Z) does not store its parameter into ${visible.name} once")
    }

    // 3. Filter the flag before anything reads it (p1 is not `this`, so this may run before the super call).
    constructor.requireNoBranchTargetAt(0, "Hide Verify on LinkedIn")
    constructor.addInstructionsChecked(
        0,
        """
            invoke-static/range { p1 .. p1 }, $LINKEDIN_PROMO_CLASS->linkedInPromoVisible(Z)Z
            move-result p1
        """.trimIndent(),
    )
}
