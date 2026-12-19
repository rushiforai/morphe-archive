package app.template.patches.truecaller.misc.processtext

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.layout.navigation.MainScreenBottomBarFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ProcessTextMenu.FEATURE and ProcessTextMenu.ACTIVITY in extensions/truecaller must match.
internal const val HIDE_SEARCH_IN_TEXT_MENU = "truecaller.hide_search_in_text_menu"
internal const val PROCESS_TEXT_MENU_CLASS = "Lapp/template/extension/truecaller/ProcessTextMenu;"
private const val PROCESS_TEXT_ACTIVITY = "Lcom/truecaller/search/process_text/ProcessTextActivity;"

// A Heval Controls feature (#257): "Search in Truecaller" in other apps' text selection menu is the
// one exported ProcessTextActivity (PROCESS_TEXT filter). The manifest is not edited (that would
// re-encode the resources); the extension disables the activity through the package manager while
// the switch is on and puts it back to its manifest default while it is off. It runs when the main
// screen (TruecallerInit) is created, hence the restart.
@Suppress("unused")
val hideSearchInTextMenuPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = HIDE_SEARCH_IN_TEXT_MENU,
        name = "Hide Search in Truecaller",
        description = "Removes \"Search in Truecaller\" from the text selection menu.",
        category = TruecallerControlsCategory.CALL_LOG,
        restartRequired = true,
        default = false,
    ),
    default = true,
) {
    classDefBy(PROCESS_TEXT_MENU_CLASS)
    // Loud failure when the activity is renamed: the switch would change nothing.
    classDefBy(PROCESS_TEXT_ACTIVITY)

    // Right after TruecallerInit.onCreate's single setContentView(View): the GmsCore check keeps
    // index 0, and p0 is the activity (the stock code still uses `this` after this point, so the
    // register is not reused). invoke-static writes no register. Searched in the current code, since
    // other patches edit onCreate too.
    val onCreate = MainScreenBottomBarFingerprint.method
    val instructions = onCreate.instructions.toList()
    val contentViews = instructions.indices.filter { index ->
        val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        (instructions[index].opcode == Opcode.INVOKE_VIRTUAL || instructions[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            call?.name == "setContentView" && call.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
    }
    val contentView = contentViews.singleOrNull()
        ?: throw PatchException("TruecallerInit.onCreate calls setContentView(View) ${contentViews.size} times, expected once")
    onCreate.requireNoBranchTargetAt(contentView + 1, "Hide Search in Truecaller")
    onCreate.addInstructionChecked(
        contentView + 1,
        "invoke-static/range { p0 .. p0 }, $PROCESS_TEXT_MENU_CLASS->apply(Landroid/content/Context;)V",
    )
}
