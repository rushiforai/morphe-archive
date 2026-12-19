package app.template.patches.fotmob.navigation

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalPageFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// The extension entry point (extensions/fotmob, glass/): static, never throws, and returns at once
// below Android 12L, while the feature is off, when the bar has no parent or when it is already wrapped.
internal const val FLOATING_NAVIGATION_BAR_CLASS = "Lapp/template/extension/fotmob/glass/FloatingNavigationBar;"

private const val LABEL = "Floating navigation bar"

// FloatingNavigationBar.FEATURE in the extension must match the id.
internal val FLOATING_NAVIGATION_BAR = HevalFeature(
    id = "fotmob.floating_navigation_bar",
    name = LABEL,
    description = "Turns the bottom bar into a floating glass bar.",
    category = FotMobControlsCategory.TABS,
    default = false,
    // The bar is wrapped once, when the main screen is created.
    restartRequired = true,
)

// The bar's settings page (#260, ported from hxreborn): glass, labels, selection and size, with a
// live preview. The page saves its values in the app's own preferences file and the bar reads them
// when it is created; with nothing changed the bar looks as before.
internal const val NAVIGATION_BAR_PAGE_CLASS = "app.template.extension.fotmob.glass.NavigationBarPage"

internal val FLOATING_NAVIGATION_BAR_PAGE = HevalPageFeature(
    id = "fotmob.floating_navigation_bar_page",
    name = "Navigation bar",
    description = "Glass, labels and size of the floating navigation bar.",
    category = FotMobControlsCategory.TABS,
    page = NAVIGATION_BAR_PAGE_CLASS,
    dependencies = listOf(FLOATING_NAVIGATION_BAR.id),
    icon = "sliders",
)

// A Heval Controls feature (2026-12-14, 245). The patch and the switch are both off by default, since
// it changes the look of the whole main screen. Everything else happens at run time in the extension: it moves the inflated bar out of
// the list column into the glass wrapper at the bottom of the screen's root FrameLayout (no layout is
// edited, no placeholder keeps the bar's id) and pads the page's lists above the glass.
@Suppress("unused")
val floatingNavigationBarPatch = fotMobControls.featurePatch(
    FLOATING_NAVIGATION_BAR,
    default = false,
) {
    classDefBy(FLOATING_NAVIGATION_BAR_CLASS)

    // MainActivity.onCreate stores the bar found by id right after setContentView, so the bar is
    // attached to its parent by then. Searched in the current code, since other patches (main tabs,
    // GmsCore, update prompts) edit onCreate after the fingerprint matched.
    val barId = resourceId(ResourceType.ID, "bottomNavigationView").toInt()
    val onCreate = MainActivityBottomBarFingerprint.method
    val instructions = onCreate.instructions.toList()
    val stores = instructions.indices.filter { index ->
        val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
        val cast = (instructions.getOrNull(index - 1) as? ReferenceInstruction)?.reference as? TypeReference
        index > 0 && instructions[index].opcode == Opcode.IPUT_OBJECT && field?.definingClass == MAIN_ACTIVITY &&
            field.type == BOTTOM_NAVIGATION_VIEW &&
            instructions[index - 1].opcode == Opcode.CHECK_CAST && cast?.type == BOTTOM_NAVIGATION_VIEW
    }
    val store = stores.singleOrNull()
        ?: throw PatchException("MainActivity.onCreate stores a cast BottomNavigationView ${stores.size} times, expected once")

    // const id/bottomNavigationView, invoke findViewById(I), move-result-object, check-cast, iput-object.
    val lookup = instructions.subList(maxOf(0, store - 5), store - 1)
    val findsBar = lookup.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == barId } &&
        lookup.any { insn ->
            val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
            call?.name == "findViewById" && call.parameterTypes.map(CharSequence::toString) == listOf("I")
        }
    if (!findsBar) throw PatchException("MainActivity.onCreate no longer finds id/bottomNavigationView right before storing the bar")

    // iput-object bar, activity, MainActivity->field: registerA is the bar. invoke-static writes no
    // register, and iput's 4-bit operands keep the bar register in invoke-static range.
    val bar = (instructions[store] as TwoRegisterInstruction).registerA
    onCreate.requireNoBranchTargetAt(store + 1, LABEL)
    onCreate.addInstructionChecked(
        store + 1,
        "invoke-static { v$bar }, $FLOATING_NAVIGATION_BAR_CLASS->install(Landroid/view/View;)V",
    )
    // The settings page is read by the extension; it has no hook of its own.
    classDefBy("L${NAVIGATION_BAR_PAGE_CLASS.replace('.', '/')};")
    fotMobControls.register(FLOATING_NAVIGATION_BAR_PAGE)
}
