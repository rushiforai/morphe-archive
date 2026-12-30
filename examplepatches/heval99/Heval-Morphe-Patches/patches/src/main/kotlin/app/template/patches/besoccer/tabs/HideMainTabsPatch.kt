package app.template.patches.besoccer.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_BESOCCER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide main tabs"
private const val HOME = "Lcom/rdf/resultados_futbol/ui/home/BeSoccerHomeActivity;"
private const val BOTTOM_BAR = "Lcom/google/android/material/bottomnavigation/BottomNavigationView;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"

internal object HomeOnCreateFingerprint : Fingerprint(
    definingClass = HOME,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** A bottom tab "Hide main tabs" can remove: its menu item id and its option. Matches always stays. */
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
    HideableTab("nav_favorites", "hideFavorites", "Favorites"),
    HideableTab("nav_explore", "hideExplore", "Explore"),
    HideableTab("nav_transfers", "hideTransfers", "Transfers", default = true),
    HideableTab("nav_news", "hideNews", "News", default = true),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

// 2026-12-23, 6.8.0: onCreate walks the bottom bar's menu once to set the tab titles. Each chosen tab is
// made invisible there; its item stays in the menu, so opening its page from the side menu, a link or the
// app's own start page setting works as before.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BESOCCER)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        val ids = hidden.map { resourceId(ResourceType.ID, it.id).toInt() }

        val method = HomeOnCreateFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        // (BottomNavigationView) .getMenu(): the first cast that is followed by a getMenu() call.
        val menu = insns.indices.firstOrNull { i ->
            insns[i].opcode == Opcode.CHECK_CAST && ((insns[i] as ReferenceInstruction).reference as TypeReference).type == BOTTOM_BAR &&
                insns.getOrNull(i + 1)?.methodRef()?.name == "getMenu"
        } ?: throw PatchException("$PATCH: the bottom bar's menu is not read in onCreate")
        // item = menu.getItem(i); item.getClass(); titles = this.titles; id = item.getItemId()
        val get = (menu..minOf(menu + 12, insns.size - 6)).firstOrNull {
            insns[it].methodRef()?.let { ref -> ref.definingClass == "Landroid/view/Menu;" && ref.name == "getItem" } == true
        } ?: throw PatchException("$PATCH: the tab loop was not found")
        val item = (insns[get + 1] as? OneRegisterInstruction)?.registerA
        val titles = insns[get + 3]
        val readId = insns[get + 4]
        val id = insns[get + 5]
        if (insns[get + 1].opcode != Opcode.MOVE_RESULT_OBJECT || insns[get + 2].methodRef()?.name != "getClass" ||
            titles.opcode != Opcode.IGET_OBJECT || readId.methodRef()?.name != "getItemId" ||
            (readId as FiveRegisterInstruction).registerC != item || id.opcode != Opcode.MOVE_RESULT
        ) {
            throw PatchException("$PATCH: the tab loop reads its items differently")
        }
        // Both are written by the loop right after this point, before anything reads them.
        val a = (titles as OneRegisterInstruction).registerA
        val b = (id as OneRegisterInstruction).registerA
        if (setOf(item, a, b).size != 3 || maxOf(item!!, a, b) > 15) throw PatchException("$PATCH: unusable registers v$item, v$a, v$b")
        method.requireNoBranchTargetAt(get + 2, PATCH)

        val checks = ids.withIndex().joinToString("\n") { (n, tab) ->
            """
                const v$b, $tab
                if-ne v$a, v$b, :keep$n
                const/4 v$b, 0x0
                invoke-interface { v$item, v$b }, $MENU_ITEM->setVisible(Z)$MENU_ITEM
                :keep$n
                nop
            """
        }
        method.addInstructionsWithLabelsChecked(
            get + 2,
            """
                invoke-interface { v$item }, $MENU_ITEM->getItemId()I
                move-result v$a
                $checks
            """,
        )
    }
}
