package app.template.patches.truecaller.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.layout.BOTTOM_BAR_VIEW
import app.template.patches.truecaller.layout.BottomBarTabsFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The extension entry point (extensions/truecaller, glass/): static, never throws, and returns at
// once while the feature is off, when the bar has no parent or when it is already wrapped.
internal const val FLOATING_NAVIGATION_BAR_CLASS = "Lapp/template/extension/truecaller/glass/FloatingNavigationBar;"

private const val LABEL = "Floating navigation bar"

// FloatingNavigationBar.FEATURE in the extension must match the id.
internal val FLOATING_NAVIGATION_BAR = HevalFeature(
    id = "truecaller.floating_navigation_bar",
    name = LABEL,
    description = "Turns the bottom bar into a floating glass bar.",
    category = TruecallerControlsCategory.TABS,
    // The bar is wrapped once, when the main screen is created.
    restartRequired = true,
)

// A Heval Controls feature, on when the patch is applied. The patch itself is opt-in, since it
// changes the look of the whole main screen. Everything else happens at run time in the extension:
// it moves the inflated bar into the glass wrapper and leaves a placeholder with the bar's id and
// stock layout params behind, so no layout is edited.
@Suppress("unused")
val floatingNavigationBarPatch = truecallerControls.featurePatch(
    FLOATING_NAVIGATION_BAR,
    default = false,
) {
    classDefBy(FLOATING_NAVIGATION_BAR_CLASS)

    // TruecallerInit.onCreate stores the bottom bar builder in the BottomBarView right after
    // setContentView, so the bar is attached to its parent by then. Searched in the current code,
    // since another patch may have edited onCreate after the fingerprint matched.
    val builderType = BottomBarTabsFingerprint.classDef.type
    val onCreate = MainScreenBottomBarFingerprint.method
    val instructions = onCreate.instructions.toList()
    val contentViews = instructions.indices.filter { index ->
        val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        (instructions[index].opcode == Opcode.INVOKE_VIRTUAL || instructions[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            call?.name == "setContentView" &&
            call.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
    }
    val contentView = contentViews.singleOrNull()
        ?: throw PatchException("TruecallerInit.onCreate calls setContentView(View) ${contentViews.size} times, expected once")
    val stores = instructions.indices.filter { index ->
        val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
        instructions[index].opcode == Opcode.IPUT_OBJECT && field?.definingClass == BOTTOM_BAR_VIEW
    }
    val store = stores.singleOrNull()
        ?: throw PatchException("TruecallerInit.onCreate stores into BottomBarView ${stores.size} times, expected once")
    val field = (instructions[store] as ReferenceInstruction).reference as FieldReference
    if (store < contentView) throw PatchException("TruecallerInit.onCreate stores the bottom bar builder before setContentView")
    if (field.type != builderType) {
        throw PatchException("TruecallerInit.onCreate stores ${field.type} into BottomBarView, expected the builder $builderType")
    }

    // iput-object builder, bar, BottomBarView->field: registerB is the bar. invoke-static writes no
    // register, and iput's 4-bit operands keep the bar register in invoke-static range.
    val bar = (instructions[store] as TwoRegisterInstruction).registerB
    onCreate.requireNoBranchTargetAt(store + 1, LABEL)
    onCreate.addInstructionChecked(
        store + 1,
        "invoke-static { v$bar }, $FLOATING_NAVIGATION_BAR_CLASS->install(Landroid/view/View;)V",
    )
}
