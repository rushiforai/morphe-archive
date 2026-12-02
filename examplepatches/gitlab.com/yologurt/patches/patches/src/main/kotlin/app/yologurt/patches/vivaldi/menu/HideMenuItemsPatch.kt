package app.yologurt.patches.vivaldi.menu

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * A menu item and how it is found in the method that builds the menu.
 *
 * @param idName Resource id name of the item.
 * @param builtByHelper The item is built by a separate method of the same class,
 *                      which the menu method calls and then adds the result.
 * @param addedByPatch The item is not in Vivaldi's menu, it is added by another patch.
 */
private class MenuItem(
    val key: String,
    val title: String,
    val idName: String,
    val default: Boolean,
    val builtByHelper: Boolean = false,
    val addedByPatch: Boolean = false,
)

private val menuItems = listOf(
    MenuItem("newTab", "New tab", "new_tab_menu_id", true, builtByHelper = true),
    MenuItem("newPrivateTab", "New private tab", "new_incognito_tab_menu_id", true, builtByHelper = true),
    MenuItem("duplicateTab", "Duplicate tab", "vivaldi_clone_tab_menu_id", true),
    MenuItem("moveTabToStack", "Move tab to stack", "add_to_group_menu_id", true),
    MenuItem("recentTabs", "Recent tabs", "recent_tabs_menu_id", false),
    MenuItem("vpn", "VPN", "vivaldi_vpn_menu_id", true),
    MenuItem("extensions", "Extensions", "extensions_menu_menu_id", false),
    MenuItem("addPageTo", "Add Page to", "add_page_to_menu_id", false),
    MenuItem("setDefaultBrowser", "Set as default browser", "set_default_browser_menu_id", true),
    MenuItem("bookmarks", "Bookmarks", "all_bookmarks_menu_id", false),
    MenuItem("history", "History", "open_history_menu_id", false),
    MenuItem("panels", "Panels", "panel_button", false, addedByPatch = true),
    MenuItem("notes", "Notes", "vivaldi_notes_menu_id", true),
    MenuItem("downloads", "Downloads", "downloads_menu_id", false),
    MenuItem("translate", "Translate", "translate_id", true),
    MenuItem("readingList", "Reading list", "menu_reading_list_id", true),
    MenuItem("capturePage", "Capture page", "capture_page_id", false),
    MenuItem("pageActions", "Page Actions", "page_actions_id", false),
    MenuItem("zoom", "Zoom", "page_zoom_id", false),
    MenuItem("help", "Help", "help_id", true),
    MenuItem("exit", "Exit", "vivaldi_exit_id", true),
)

private fun Instruction.literalOrNull() = (this as? WideLiteralInstruction)?.wideLiteral

private fun Instruction.methodReferenceOrNull() =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.matches(method: Method) =
    definingClass == method.definingClass &&
        name == method.name &&
        returnType == method.returnType &&
        parameterTypes.map { it.toString() } == method.parameterTypes.map { it.toString() }

/**
 * Stops the given items from being added to the menu. The item is still created, it is just never
 * added to the list.
 *
 * @param listTypes The type of the menu's item list and the classes it extends.
 * @param mustExist Fail if an item is not in the menu, instead of skipping it.
 */
private fun hideItems(
    method: MutableMethod,
    classDef: ClassDef,
    listTypes: Set<String>,
    items: List<MenuItem>,
    mustExist: Boolean,
) {
    if (items.isEmpty()) return
    val instructions = method.implementation!!.instructions.toList()
    val listType = method.returnType

    fun isAddCall(instruction: Instruction): Boolean {
        val reference = instruction.methodReferenceOrNull() ?: return false
        if (reference.returnType != "V") return false
        val parameters = reference.parameterTypes.map { it.toString() }
        return when (instruction.opcode) {
            // list.add(item)
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE ->
                reference.definingClass in listTypes && parameters == listOf("Ljava/lang/Object;")
            // Static helper that creates the item and adds it to the list.
            Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE ->
                parameters.lastOrNull() == listType
            else -> false
        }
    }

    fun indexOfAddAfter(start: Int, item: MenuItem): Int {
        for (index in start + 1 until instructions.size) {
            val instruction = instructions[index]
            if (isAddCall(instruction)) return index
            if (instruction.opcode == Opcode.RETURN_OBJECT) break
        }
        throw PatchException("Could not find where \"${item.title}\" is added to the menu")
    }

    fun indexOfHelperCall(item: MenuItem): Int {
        val id = resourceId(ResourceType.ID, item.idName)
        val helper = classDef.methods.firstOrNull { candidate ->
            candidate.parameterTypes.size <= 1 &&
                candidate.implementation?.instructions?.any { it.literalOrNull() == id } == true
        } ?: throw PatchException("Could not find the method that builds \"${item.title}\"")

        return instructions.indexOfFirst { it.methodReferenceOrNull()?.matches(helper) == true }
            .takeIf { it >= 0 }
            ?: throw PatchException("Could not find where \"${item.title}\" is built")
    }

    // The main menu starts with "New tab". Items before it belong to the row of icons
    // shown at the top of the menu, and the same ids appear there too.
    val mainMenuStart = indexOfHelperCall(menuItems.first { it.idName == "new_tab_menu_id" })

    val addIndices = items.mapNotNull { item ->
        val start = if (item.builtByHelper) {
            indexOfHelperCall(item)
        } else {
            val id = resourceId(ResourceType.ID, item.idName)
            (mainMenuStart until instructions.size).firstOrNull { instructions[it].literalOrNull() == id }
                ?: if (mustExist) throw PatchException("Could not find \"${item.title}\" in the menu") else null
        }
        start?.let { indexOfAddAfter(it, item) }
    }.toSet()

    addIndices.forEach { method.replaceInstruction(it, "nop") }
}

@Suppress("unused")
val hideMenuItemsPatch = patch(
    name = "Hide menu items",
    description = "Choose which of the 17 billion items Vivaldi has packed into their menu. Why we need a patch to do this beats the fuck out of me.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)

    val options = menuItems.associateWith { item ->
        booleanOption(
            key = item.key,
            default = item.default,
            title = "Hide ${item.title}",
            description = "Removes \"${item.title}\" from the main menu." +
                if (item.addedByPatch) " Only has an effect with the patch that adds it." else "",
        )
    }

    execute {
        hideItems(
            AppMenuItemsFingerprint.method,
            AppMenuItemsFingerprint.originalClassDef,
            generateSequence(AppMenuItemsFingerprint.method.returnType) { classDefByOrNull(it)?.superclass }.toSet(),
            menuItems.filter { !it.addedByPatch && options[it]!!.value == true },
            mustExist = true,
        )
    }

    // Items added by other patches are hidden after all patches have run, so it does not matter
    // which patch runs first. If the patch that adds the item is not used, there is nothing to hide.
    finalize {
        hideItems(
            AppMenuItemsFingerprint.method,
            AppMenuItemsFingerprint.originalClassDef,
            generateSequence(AppMenuItemsFingerprint.method.returnType) { classDefByOrNull(it)?.superclass }.toSet(),
            menuItems.filter { it.addedByPatch && options[it]!!.value == true },
            mustExist = false,
        )
    }
}
