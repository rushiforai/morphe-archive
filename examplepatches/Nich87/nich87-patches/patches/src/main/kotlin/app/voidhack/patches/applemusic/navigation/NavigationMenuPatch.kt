package app.voidhack.patches.applemusic.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicNavigationExtension
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val NAV_PACKAGE = "Lcom/apple/android/music/common/"
private const val NAV_MODEL = "${NAV_PACKAGE}NavTabsViewModel;"
private const val NAV_FRAGMENT = "${NAV_PACKAGE}fragment/MusicContentFragment;"
private const val NAV_MENUS = "Lapp/voidhack/extension/applemusic/menus/NavigationMenus"
private const val NAV_HISTORY = "$NAV_MENUS\$History;"
private const val NAV_LIST = "Ljava/util/List;"
private const val BOTTOM_BAR = "Lcom/google/android/material/bottomnavigation/BottomNavigationView;"
private const val BOTTOM_BAR_WIDTH = "Lapp/voidhack/extension/applemusic/menus/BottomBarWidth;"

internal object TabletNavTabs : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        val calls = method.implementation?.instructions?.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.orEmpty()
        calls.any { it.definingClass == NAV_MODEL && it.name == "getGetBottomTabsLiveData" } &&
            calls.any { it.definingClass == NAV_FRAGMENT && it.parameterTypes.size == 5 && it.parameterTypes[1] == "J" }
    },
)

private object NavigationObserver : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == NAV_MODEL && ref.name == "getPreviousTopLevelNavDestinations"
        } == true
    },
)

internal val navigationMenuPatch = bytecodePatch {
    dependsOn(appleMusicNavigationExtension)

    execute {
        val observer = NavigationObserver.method
        val code = observer.instructions
        val references = code.mapNotNull { (it as? ReferenceInstruction)?.reference }.distinct()
        val calls = references.filterIsInstance<MethodReference>()
        val fields = references.filterIsInstance<FieldReference>()
        val destination = classDefBy(NAV_MODEL).methods.single { it.name == "getSelectedTab" }.returnType
        val id = fields.single { it.type == destination }
        val tab = mutableClassDefBy(id.definingClass)
        tab.addNavigationBridge("Tab", "navigationDestination", emptyList(), "Ljava/lang/Enum;", """
            iget-object p0, p0, $id
            return-object p0
        """)

        val fragment = mutableClassDefBy(NAV_FRAGMENT)
        val manager = calls.single { it.name == "getChildFragmentManager" }
        val find = calls.single {
            it.definingClass == manager.returnType && it.parameterTypes == listOf("Ljava/lang/String;") &&
                it.returnType == manager.definingClass
        }
        fragment.addNavigationBridge("History", "findNavigationFragment", listOf("Ljava/lang/String;"), "Ljava/lang/Object;", """
            invoke-virtual {p0}, $manager
            move-result-object p0
            invoke-virtual {p0, p1}, $find
            move-result-object p0
            return-object p0
        """)

        val model = fragment.methods.single { it.parameterTypes.isEmpty() && it.returnType == NAV_MODEL }
        val liveData = classDefBy(NAV_MODEL).methods.single { it.name == "getGetBottomTabsLiveData" }
        val transaction = calls.single {
            it.definingClass == NAV_FRAGMENT && it.parameterTypes.size == 3 &&
                it.parameterTypes.first() == destination && it.parameterTypes.last() == manager.returnType
        }
        val select = fragment.methods.single {
            it.returnType == "V" && it.parameterTypes == if (AccessFlags.STATIC.isSet(it.accessFlags))
                listOf(NAV_FRAGMENT, destination) else listOf(destination)
        }
        for (method in listOf(select, fragment.methods.single { it == transaction })) {
            method.addInstructions(0, """
                invoke-virtual {p0}, $model
                move-result-object v0
                invoke-virtual {v0}, $liveData
                move-result-object v0
                invoke-virtual {v0}, ${liveData.returnType}->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $NAV_LIST
                invoke-static {p1, v0}, $NAV_MENUS;->route(Ljava/lang/Enum;$NAV_LIST)Ljava/lang/Enum;
                move-result-object p1
                check-cast p1, $destination
            """)
        }

        val compare = code.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getPreviousTopLevelNavDestinations"
        } + 2
        val menuIterator = code.indices.last { index ->
            val instruction = code[index]
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.toString() == "Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;"
        }
        val savedState = code.indices.single { i ->
            val ref = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
            ref?.definingClass == observer.definingClass && ref.type == "Landroid/os/Bundle;"
        }
        check(compare < menuIterator && menuIterator < savedState &&
            code[compare].opcode == Opcode.INVOKE_STATIC && code[savedState + 1].opcode == Opcode.IF_EQZ)
        val compareCall = code[compare] as FiveRegisterInstruction
        val original = compareCall.registerC
        val previous = compareCall.registerD
        val host = (code.single { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == NAV_FRAGMENT }
            as OneRegisterInstruction).registerA
        val visible = (code[menuIterator] as FiveRegisterInstruction).registerC
        val bar = fields.single { it.type == BOTTOM_BAR }
        val binding = fields.single { it.definingClass == NAV_FRAGMENT && it.type == bar.definingClass }
        val limitIndex = (menuIterator until savedState).first {
            (code[it] as? ReferenceInstruction)?.reference.toString() == "Ljava/lang/Integer;->intValue()I"
        }
        val limit = (code[limitIndex] as FiveRegisterInstruction).registerC
        val scratch = (code[menuIterator + 1] as OneRegisterInstruction).registerA
        // Apple's next action after setGroupCheckable handles drawer selection.
        // Its flag is already live when it starts building the menu.
        val groupCheckable = (menuIterator until savedState).single {
            (code[it] as? ReferenceInstruction)?.reference.toString() == "Landroid/view/Menu;->setGroupCheckable(IZZ)V"
        }
        val drawerBranch = code[groupCheckable + 1]
        check(drawerBranch.opcode == Opcode.IF_EQZ && code[menuIterator + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val drawer = (drawerBranch as OneRegisterInstruction).registerA
        // Both observers copy p0 to v0 on entry and leave p0 unused afterwards.
        val bundle = (code[savedState] as OneRegisterInstruction).registerA
        observer.addInstructionsWithLabels(savedState + 1, """
            if-eqz p0, :keep_state
            const/4 v$bundle, 0
        """, ExternalLabel("keep_state", code[savedState + 1]))
        observer.addInstructionsWithLabels(menuIterator, """
            invoke-static {v$original}, $NAV_MENUS;->visibleTabs($NAV_LIST)$NAV_LIST
            move-result-object v$visible
            if-nez v$drawer, :draw_items
            iget-object v$scratch, v$host, $binding
            iget-object v$scratch, v$scratch, $bar
            invoke-static {v$scratch, v$original, v$visible, v$limit}, $BOTTOM_BAR_WIDTH->update(Landroid/view/View;${NAV_LIST}${NAV_LIST}Ljava/lang/Integer;)V
        """, ExternalLabel("draw_items", code[menuIterator]))
        observer.addInstructionsWithLabels(compare, """
            invoke-static {v$host, v$original}, $NAV_MENUS;->hasHiddenHistory($NAV_HISTORY$NAV_LIST)Z
            move-result p0
            if-eqz p0, :compare_lists
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v$previous
        """, ExternalLabel("compare_lists", code[compare]))

        val topBar = TabletNavTabs.method
        val (castIndex, cast) = topBar.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.CHECK_CAST &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type == NAV_LIST
        }
        val tabs = (cast as OneRegisterInstruction).registerA
        topBar.addInstructions(castIndex + 1, """
            invoke-static/range {v$tabs .. v$tabs}, $NAV_MENUS;->visibleTabs($NAV_LIST)$NAV_LIST
            move-result-object v$tabs
        """)
    }
}

private fun MutableClass.addNavigationBridge(
    contract: String, name: String, parameters: List<String>, result: String, body: String,
) {
    interfaces.add("$NAV_MENUS\$$contract;")
    val bridge = ImmutableMethod(type, name, parameters.map { ImmutableMethodParameter(it, null, null) },
        result, AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(parameters.size + 1)).toMutable()
    bridge.addInstructions(0, body)
    methods.add(bridge)
}
