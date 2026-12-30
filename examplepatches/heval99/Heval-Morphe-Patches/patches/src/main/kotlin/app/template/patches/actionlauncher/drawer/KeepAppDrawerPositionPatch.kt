package app.template.patches.actionlauncher.drawer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ACTIONLAUNCHER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Keep app drawer position"
private const val DRAWER_LIST = "Lcom/android/launcher3/allapps/AllAppsRecyclerView;"

// The drawer's search field listener. Closing the drawer empties the field, which runs it too.
internal object DrawerSearchChangedFingerprint : Fingerprint(
    name = "afterTextChanged",
    returnType = "V",
    parameters = listOf("Landroid/text/Editable;"),
    strings = listOf("all_apps_search_query"),
)

/**
 * Every close of the drawer empties the search field. For an empty text the listener drops the search
 * results, if there are any, and then always scrolls the list to the top. Now it scrolls only when there
 * were results: closing after a search still ends at the top of the full list, any other close leaves the
 * list where it was.
 *
 * The scroll is the only ()V call on the app drawer's list, whose class keeps its name.
 */
@Suppress("unused")
val keepAppDrawerPositionPatch = bytecodePatch(
    name = PATCH,
    description = "The app drawer opens where you left it instead of at the top.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ACTIONLAUNCHER)

    execute {
        DrawerSearchChangedFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val scroll = code.indices.singleOrNull { index ->
                val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == DRAWER_LIST && call.returnType == "V" && call.parameterTypes.isEmpty()
            } ?: throw PatchException("$PATCH: not exactly one scroll of the list in $definingClass->$name")

            // results = this.results; if (results != null) { ... }; list = container.list; list.scrollToTop()
            val check = (1 until scroll).singleOrNull { index ->
                val results = (code[index - 1] as? ReferenceInstruction)?.reference as? FieldReference
                code[index].opcode == Opcode.IF_EQZ && code[index - 1].opcode == Opcode.IGET_OBJECT &&
                    results?.type == "Ljava/util/ArrayList;" &&
                    (code[index] as BuilderOffsetInstruction).target.location.index == scroll - 1
            } ?: throw PatchException("$PATCH: the check for search results was not found in $definingClass->$name")
            requireNoBranchTargetAt(check, PATCH)

            val results = (code[check] as OneRegisterInstruction).registerA
            addInstructionsWithLabelsChecked(
                check,
                "if-eqz v$results, :keep",
                ExternalLabel("keep", getInstruction(scroll + 1)),
            )
        }
    }
}
