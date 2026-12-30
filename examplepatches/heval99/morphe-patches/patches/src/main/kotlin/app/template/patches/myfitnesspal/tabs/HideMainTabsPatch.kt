package app.template.patches.myfitnesspal.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MYFITNESSPAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide main tabs"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

internal fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** Stores the finished tab list in the main screen's state (c.x0): static, three switches and the date style. */
internal fun Method.isTabListBuilder() = definingClass.startsWith("Lcom/myfitnesspal/feature/main/ui/") && AccessFlags.STATIC.isSet(accessFlags) &&
    parameterTypes.map(CharSequence::toString).let { it.size == 4 && it.take(3).all { type -> type == "Z" } } &&
    implementation?.instructions?.toList().orEmpty().count { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()!!.run { type == ARRAY_LIST && definingClass == returnType } } == 1

internal object MainTabsFingerprint : Fingerprint(
    returnType = "L",
    custom = { method, _ -> method.isTabListBuilder() },
)

/** A bottom tab "Hide main tabs" can remove. Today, Add and More always stay. The app itself puts More back when it is not in the header. */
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
    HideableTab("meal_planner", "hidePlan", "Plan", default = true),
    HideableTab("progress", "hideProgress", "Progress"),
    HideableTab("coach", "hideCoach", "Coach"),
)

// 2026-12-23, 26.50.0: the chosen tabs are taken out of the finished list. A tab the app left out itself is simply not
// there. Links still open the pages.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYFITNESSPAL)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        MainTabsFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            // Each tab is an object with one instance; its constructor names it.
            val tabs = code.mapNotNull { insn -> insn.fieldRef()?.takeIf { insn.opcode == Opcode.SGET_OBJECT && it.type == it.definingClass } }
                .distinctBy { it.type }
                .flatMap { field ->
                    classDefBy(field.type).methods.filter { it.name == "<init>" }.flatMap { init ->
                        init.implementation!!.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                    }.map { it to field }
                }.toMap()
            val store = code.indices.single { code[it].opcode == Opcode.IPUT_OBJECT && code[it].fieldRef()!!.type == ARRAY_LIST }
            val list = (code[store] as TwoRegisterInstruction).registerA
            // v0 last held a list to go through; from here on it is not read again.
            if (list == 0 || list > 15 || code.drop(store).any { it is TwoRegisterInstruction && it.registerA == 0 }) {
                throw PatchException("$PATCH: the code around the tab list changed in $definingClass->$name")
            }
            requireNoBranchTargetAt(store, "$PATCH (tab list)")
            addInstructionsChecked(
                store,
                hidden.joinToString("\n") { id ->
                    val tab = tabs[id] ?: throw PatchException("$PATCH: no $id tab in $definingClass->$name")
                    "sget-object v0, $tab\ninvoke-virtual {v$list, v0}, $ARRAY_LIST->remove(Ljava/lang/Object;)Z"
                },
            )
        }
    }
}
