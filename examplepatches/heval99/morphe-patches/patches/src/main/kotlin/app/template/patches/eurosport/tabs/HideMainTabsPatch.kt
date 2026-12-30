package app.template.patches.eurosport.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_EUROSPORT
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide main tabs"

// The enum of the four bottom tabs (name, label, icon, route).
internal object MainTabFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("HOME", "home", "WATCH", "watch", "RESULTS", "results", "SPORTS", "sports"),
    custom = { _, classDef -> classDef.superclass == "Ljava/lang/Enum;" },
)

/** A bottom tab "Hide main tabs" can remove: its enum name and its option. Home always stays. */
private class HideableTab(val tab: String, key: String, title: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("WATCH", "hideWatch", "Watch", default = true),
    HideableTab("RESULTS", "hideResults", "Results"),
    HideableTab("SPORTS", "hideSports", "Sports"),
)

private fun Instruction.calls(name: String) = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.name == name

// 2026-12-23, 8.36.0: the bar (Compose) draws one button per enum entry in a loop. A chosen entry goes on with
// the next one before anything is drawn. The enum itself is unchanged, because links, the start page setting
// and the navigation graph look their page up in it.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EUROSPORT)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.tab }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }

        val tab = MainTabFingerprint.classDef
        val entries = tab.staticFields.filter { it.type != tab.type && it.type != "[${tab.type}" }.singleOrNull()
            ?: throw PatchException("$PATCH: ${tab.type} has no single entries list")
        val bar = Fingerprint(
            name = "invoke",
            returnType = "Ljava/lang/Object;",
            parameters = List(3) { "Ljava/lang/Object;" },
            filters = listOf(fieldAccess(definingClass = tab.type, name = entries.name)),
        ).method

        // for (tab in entries): sget, iterator(), result, [hasNext(), result, if-eqz, next(), result, cast]
        val insns = bar.implementation!!.instructions.toList()
        val read = insns.indices.filter {
            insns[it].opcode == Opcode.SGET_OBJECT && (insns[it] as ReferenceInstruction).reference.let { ref ->
                ref is FieldReference && ref.definingClass == tab.type && ref.name == entries.name
            }
        }.singleOrNull() ?: throw PatchException("$PATCH: the bar does not read the tabs once")
        val next = read + 3
        val cast = read + 8
        if (cast + 2 >= insns.size || !insns[read + 1].calls("iterator") || !insns[next].calls("hasNext") ||
            insns[read + 5].opcode != Opcode.IF_EQZ || !insns[read + 6].calls("next") || insns[cast].opcode != Opcode.CHECK_CAST ||
            ((insns[cast] as ReferenceInstruction).reference as TypeReference).type != tab.type
        ) {
            throw PatchException("$PATCH: the bar's loop looks different")
        }
        // The next two instructions write these registers, so they are free here.
        if (insns[cast + 1].opcode != Opcode.SGET_OBJECT || insns[cast + 2].opcode != Opcode.SGET_OBJECT) {
            throw PatchException("$PATCH: no free registers in the bar's loop")
        }
        val item = (insns[cast] as OneRegisterInstruction).registerA
        val name = (insns[cast + 1] as OneRegisterInstruction).registerA
        val test = (insns[cast + 2] as OneRegisterInstruction).registerA
        if (setOf(item, name, test).size != 3 || maxOf(item, name, test) > 15) {
            throw PatchException("$PATCH: unusable registers v$item, v$name, v$test")
        }
        bar.requireNoBranchTargetAt(cast + 1, PATCH)

        val checks = hidden.joinToString("\n") {
            """
                const-string v$test, "$it"
                invoke-virtual { v$test, v$name }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$test
                if-nez v$test, :next_tab
            """
        }
        bar.addInstructionsWithLabelsChecked(
            cast + 1,
            """
                invoke-virtual { v$item }, Ljava/lang/Enum;->name()Ljava/lang/String;
                move-result-object v$name
                $checks
            """,
            ExternalLabel("next_tab", bar.implementation!!.instructions[next]),
        )
    }
}
