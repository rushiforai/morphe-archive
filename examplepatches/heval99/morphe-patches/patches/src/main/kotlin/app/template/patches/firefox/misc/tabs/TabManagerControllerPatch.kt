package app.template.patches.firefox.misc.tabs

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode

internal const val TABS_TRAY = "Lorg/mozilla/fenix/tabstray"
internal const val CONTROLLER = "$TABS_TRAY/controller/DefaultTabManagerController;"
internal const val STATE = "$TABS_TRAY/redux/state/TabsTrayState;"

/** The extension knows the open tab manager's controller (weakly): the taps we add to the tab manager go through it. */
internal val tabManagerControllerPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_FIREFOX)

    extendWith("extensions/firefox.mpe")

    execute {
        val constructor = firefoxClass(CONTROLLER).methods.singleOrNull { it.name == "<init>" }
            ?: throw PatchException("$CONTROLLER has not exactly one constructor")
        val end = constructor.insns().withIndex().singleOrNull { it.value.opcode == Opcode.RETURN_VOID }?.index
            ?: throw PatchException("$CONTROLLER-><init> has not exactly one return")
        constructor.requireNoBranchTargetAt(end, "The tab manager's controller")
        constructor.addInstructionsChecked(
            end,
            "invoke-static/range {p0 .. p0}, Lapp/template/extension/firefox/TabManager;->opened($CONTROLLER)V",
        )
    }
}
