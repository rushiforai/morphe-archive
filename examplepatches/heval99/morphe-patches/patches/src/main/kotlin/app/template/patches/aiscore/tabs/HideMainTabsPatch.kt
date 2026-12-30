package app.template.patches.aiscore.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_AISCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide main tabs"
internal const val TAB_LABEL = "BottomNavTabItem(homeTab="

/** The tab model; its toString names it. */
internal object BottomNavTabItemFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf(TAB_LABEL),
)

/** A bottom tab "Hide main tabs" can remove: the icons it can have and its option. Matches always stays. */
private class HideableTab(val icons: List<String>, key: String, title: String, description: String, default: Boolean = false) {
    val option = booleanOption(key = key, default = default, title = "Hide $title", description = description, required = true)
}

private val HIDEABLE_TABS = listOf(
    HideableTab(listOf("ic_tab_main_nav_live"), "hideLive", "Live", "Removes the Live tab from the bottom bar."),
    HideableTab(
        listOf("ic_tab_main_nav_tips", "ic_tab_main_nav_world_cup"), "hideTips", "Tips",
        "Removes the Tips tab, and the World Cup tab that takes its place during the tournament.", default = true,
    ),
    HideableTab(listOf("ic_tab_main_nav_favorite"), "hideFavorites", "Favorites", "Removes the Favorites tab from the bottom bar."),
    HideableTab(listOf("ic_tab_main_nav_leagues"), "hideLeagues", "Leagues", "Removes the Leagues tab from the bottom bar."),
)

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.typeRef() = (this as? ReferenceInstruction)?.reference as? TypeReference

// 2026-12-23: one method makes the five tabs, puts them in a list and then, in a loop, in a map by id
// (h61.h). The bar, the page of a tab and every "go to tab" call look a tab up in that map and check for a
// missing one, so a chosen tab is left out there. Asking for a missing tab selects the bar's second one.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_AISCORE)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        if (hidden.size == HIDEABLE_TABS.size) {
            throw PatchException("$PATCH: keep at least one tab next to Matches")
        }
        val icons = hidden.flatMap { it.icons }.map { resourceId(ResourceType.DRAWABLE, it).toInt() }

        // The icon is the constructor's first int (p2).
        val model = BottomNavTabItemFingerprint.classDef
        val constructor = model.methods.single { it.name == "<init>" }
        if (constructor.parameterTypes.drop(1).map { it.toString() } != listOf("I", "I", "Ljava/lang/Class;")) {
            throw PatchException("$PATCH: the tab model's constructor changed: ${constructor.parameterTypes}")
        }
        val firstInt = constructor.implementation!!.registerCount - 3
        val iconField = constructor.implementation!!.instructions.single {
            it.opcode == Opcode.IPUT && (it as OneRegisterInstruction).registerA == firstInt
        }.fieldRef()!!

        val list = Fingerprint(
            returnType = "Ljava/util/LinkedHashMap;",
            parameters = listOf(),
            custom = { method, _ ->
                method.implementation?.instructions?.count { it.opcode == Opcode.NEW_INSTANCE && it.typeRef()?.type == model.type } == 5
            },
        ).method
        list.apply {
            val code = implementation!!.instructions.toList()
            // Loop: size, if-ge (head), get, move-result-object, add, move-object, check-cast, id, put, goto head.
            val put = code.indexOfLast { it.methodRef()?.name == "put" }
            val cast = put - 2
            val head = code.indexOfLast { it.opcode == Opcode.IF_GE }
            if (put < 2 || code[cast].opcode != Opcode.CHECK_CAST || code[cast].typeRef()?.type != model.type ||
                code[put - 1].opcode != Opcode.IGET_OBJECT || code[put + 1].opcode != Opcode.GOTO || put - head != 7
            ) {
                throw PatchException("$PATCH: the loop that fills the tab map changed in $definingClass->$name")
            }
            val item = (code[cast] as OneRegisterInstruction).registerA
            // The last constructor call's class and icon registers: written before the list, not used after it.
            val lastModel = code.indexOfLast { it.opcode == Opcode.NEW_INSTANCE && it.typeRef()?.type == model.type }
            val (first, second) = (lastModel + 1 until lastModel + 5)
                .filter { code[it].opcode == Opcode.CONST_CLASS || code[it].opcode == Opcode.CONST }
                .map { (code[it] as OneRegisterInstruction).registerA }.takeLast(2)
                .also { if (it.size != 2 || it[0] == it[1] || it.any { r -> r > 15 }) throw PatchException("$PATCH: no scratch registers in $definingClass->$name") }
            if (code.drop(lastModel + 6).any { (it as? OneRegisterInstruction)?.registerA in listOf(first, second) }) {
                throw PatchException("$PATCH: v$first or v$second is used again in $definingClass->$name")
            }
            requireNoBranchTargetAt(put - 1, "$PATCH (tab map)")
            addInstructionsWithLabelsChecked(
                put - 1,
                "iget v$first, v$item, $iconField\n" + icons.joinToString("\n") { "const v$second, $it\nif-eq v$first, v$second, :next_tab" },
                ExternalLabel("next_tab", code[head]),
            )
        }
    }
}
