package app.template.patches.mailcom.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_MAILCOM
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HOST = "Lcom/unitedinternet/portal/ui/HostActivity;"

// Whether the main screen has at least two modules, i.e. whether it shows its bottom bar (9.23.4: q1, R8-renamed).
internal object HasBottomBarFingerprint : Fingerprint(
    definingClass = HOST,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "size"),
        literal(2),
    ),
)

// Gives an intent to the module that takes it and selects that module's tab.
internal object SelectModuleFingerprint : Fingerprint(
    definingClass = HOST,
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(string("No module found to handle intent: ")),
)

// Back on the main screen. R8 merged it with every other back callback of the app.
internal object HostBackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("Blocking back due to ppp-force mode layer loading", StringComparisonType.STARTS_WITH),
        methodCall(name = "onBackPressed", returnType = "Z", parameters = listOf()),
        methodCall(definingClass = "Landroid/app/Activity;", name = "finishAfterTransition"),
    ),
)

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun <T : Any> List<T>.only(what: String): T =
    singleOrNull() ?: throw PatchException("Hide Files: expected one $what, found $size")

/**
 * Where Back would close the app, it goes to E-Mail if another module is open, exactly as a tap on the E-Mail tab
 * does. The names are renamed ones, so they are read from the method that selects a module for an intent:
 * `position = t1(module.type); if (position == n1()) ...; x0.U(new Lri8(position, previous))`.
 */
private fun BytecodePatchContext.backLeadsToMail() {
    val code = SelectModuleFingerprint.method.implementation!!.instructions.toList()
    fun call(what: String, matches: (MethodReference) -> Boolean) = code.filter { insn -> insn.method()?.let(matches) == true }.only(what)

    val currentTab = call("current tab") { it.definingClass == HOST && it.returnType == "I" && it.parameterTypes.isEmpty() }.method()!!
    val tabOfCall = call("tab of a module") { it.definingClass == HOST && it.returnType == "I" && it.parameterTypes.size == 1 }
    val tabOf = tabOfCall.method()!!
    val moduleType = tabOf.parameterTypes.single().toString()
    val made = code.indices.filter { code[it].method()?.let { m -> m.name == "<init>" && m.parameterTypes.joinToString("") == "II" } == true }
        .only("tab selection")
    val selection = code[made].method()!!
    // The constructor takes the new tab first and the previous one second.
    val tabResult = (code[code.indexOf(tabOfCall) + 1] as OneRegisterInstruction).registerA
    if ((code[made] as FiveRegisterInstruction).registerD != tabResult) throw PatchException("Hide Files: the new tab is not the first argument")
    val select = code[made + 1].method()?.takeIf { it.returnType == "V" && it.parameterTypes.size == 1 }
        ?: throw PatchException("Hide Files: the tab selection is not used right away")
    val viewModel = code.take(made).last { it.opcode == Opcode.IGET_OBJECT }.let { (it as ReferenceInstruction).reference as FieldReference }
    if (viewModel.definingClass != HOST || viewModel.type != select.definingClass) throw PatchException("Hide Files: no view model takes the tab selection")

    // Both are looked up by the name the app gives its E-Mail module, not by a position.
    if (classDefBy(moduleType).methods.none { it.name == "valueOf" && it.returnType == moduleType }) {
        throw PatchException("Hide Files: $moduleType is no enum with valueOf")
    }

    HostBackFingerprint.method.apply {
        val leave = HostBackFingerprint.instructionMatches.last().index
        val host = getInstruction<FiveRegisterInstruction>(leave).registerC
        val branch = implementation!!.instructions.take(leave).last { it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == host }
        // Only `return-void` follows, so v0 to v3 are free there.
        if (((branch as ReferenceInstruction).reference as TypeReference).type != HOST || host < 4 ||
            getInstruction(leave + 1).opcode != Opcode.RETURN_VOID
        ) {
            throw PatchException("Hide Files: Back on the main screen ends differently")
        }
        requireNoBranchTargetAt(leave, "Hide Files")
        addInstructionsWithLabelsChecked(
            leave,
            """
                invoke-virtual { v$host }, $currentTab
                move-result v0
                const-string v1, "MAIL"
                invoke-static { v1 }, $moduleType->valueOf(Ljava/lang/String;)$moduleType
                move-result-object v1
                invoke-virtual { v$host, v1 }, $tabOf
                move-result v1
                if-eq v0, v1, :leave
                if-ltz v1, :leave
                iget-object v2, v$host, $viewModel
                if-eqz v2, :leave
                new-instance v3, ${selection.definingClass}
                invoke-direct { v3, v1, v0 }, $selection
                invoke-virtual { v2, v3 }, $select
                return-void
            """,
            ExternalLabel("leave", getInstruction(leave)),
        )
    }
}

// 2026-12-26, 9.23.4, issue #317. The bar holds E-Mail and Photos/Files only, so without Files the app's own rule for
// a single module applies: no bar. The Files module itself stays: links, the app's own notices and a restored screen
// still open it, and Back then leads to E-Mail instead of out of the app.
@Suppress("unused")
val hideFilesPatch = bytecodePatch(
    name = "Hide Files",
    description = "Hides the bottom bar with the Photos/Files tab.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAILCOM)

    execute {
        HasBottomBarFingerprint.method.returnEarly(false)
        backLeadsToMail()
    }
}
