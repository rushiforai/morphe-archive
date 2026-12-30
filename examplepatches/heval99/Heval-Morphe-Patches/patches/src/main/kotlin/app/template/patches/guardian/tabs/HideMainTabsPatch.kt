package app.template.patches.guardian.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_GUARDIAN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide main tabs"
internal const val GUARDIAN_TAB = "Lcom/guardian/ui/bottomnav/BottomNavConfiguration\$Item;"

internal fun Instruction.guardianTab() =
    if (opcode != Opcode.SGET_OBJECT) null else ((this as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == GUARDIAN_TAB && it.type == GUARDIAN_TAB }?.name

// The home screen model's constructor: adds each tab to the list the bar is drawn from.
internal object HomeModelFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.name == "<init>" && method.definingClass.startsWith("Lcom/guardian/feature/stream/viewmodel/") &&
            method.implementation?.instructions?.any { it.guardianTab() != null } == true
    },
)

/** A bottom tab "Hide main tabs" can remove. Home and Menu always stay: the app looks Home up, and Menu leads to the settings. */
private class HideableTab(val id: String, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("MyGuardian", "hideMyGuardian", "My Guardian"),
    HideableTab("Podcasts", "hidePodcasts", "Podcasts"),
    HideableTab("Puzzles", "hidePuzzles", "Puzzles", default = true),
)

// 2026-12-23, 6.244.23717: a chosen tab is not added to the list. Its page still opens from links.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GUARDIAN)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        // The constants are renamed, their names are not: "name" ... sput-object field.
        val fields = mutableMapOf<String, String>()
        var tabName: String? = null
        for (insn in classDefBy(GUARDIAN_TAB).methods.single { it.name == "<clinit>" }.implementation!!.instructions) {
            val reference = (insn as? ReferenceInstruction)?.reference
            if (reference is StringReference) tabName = reference.string
            if (insn.opcode == Opcode.SPUT_OBJECT && (reference as FieldReference).type == GUARDIAN_TAB) fields[tabName!!] = reference.name
        }

        HomeModelFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val adds = hidden.map { tab ->
                val field = fields[tab] ?: throw PatchException("$PATCH: the app has no $tab tab, only ${fields.keys}")
                val load = code.indices.singleOrNull { code[it].guardianTab() == field }
                    ?: throw PatchException("$PATCH: $tab is not loaded exactly once in $definingClass->$name")
                val add = code[load + 2]
                val called = (add as? ReferenceInstruction)?.reference as? MethodReference
                if (called?.name != "add" || (add as FiveRegisterInstruction).registerD != (code[load] as OneRegisterInstruction).registerA || code[load + 3].opcode == Opcode.MOVE_RESULT) {
                    throw PatchException("$PATCH: $tab is not added as expected in $definingClass->$name")
                }
                load + 2
            }
            adds.sortedDescending().forEach { removeInstruction(it) }
        }
    }
}
