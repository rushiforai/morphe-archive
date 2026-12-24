package app.tweakbox.patches.reddit.dock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.tweakbox.patches.reddit.chat.replaceBridge
import app.tweakbox.patches.reddit.network.redditSessionPatch
import app.tweakbox.patches.reddit.recovery.historyScreenPatch
import app.tweakbox.patches.reddit.settings.COMPOSE
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.body
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val DOCK = "Lapp/tweakbox/extension/reddit/Dock;"
private const val SHORTCUTS = "Lapp/tweakbox/extension/reddit/DockShortcuts;"
private const val ICONS = "Lcom/reddit/ui/compose/icons/IconEnum;"
private const val BOTTOM_NAV_SCREEN = "Lcom/reddit/launch/bottomnav/BottomNavScreen;"
internal const val BOTTOM_NAV_TAB = "Lcom/reddit/launch/bottomnav/BottomNavTab;"
private const val BASE_SCREEN = "Lcom/reddit/screen/BaseScreen;"
private const val SEARCH_CORRELATION = "Lcom/reddit/domain/model/search/SearchCorrelation;"

private object DockResources

@Suppress("unused")
val dockPatch = patch(
    name = "Customize navigation bar",
    description = "Lets you reorder, hide and add tabs in the bottom navigation bar, including Chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch, historyScreenPatch, redditSessionPatch)

    executeNamed("Customize navigation bar") {
        checkNotNull(DockResources::class.java.getResourceAsStream("/reddit/dock/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        val profile = Fingerprint(
            definingClass = "Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;",
            name = "<init>",
            parameters = listOf("Landroid/os/Bundle;"),
        ).match().method
        replaceBridge(SHORTCUTS, "newSavedProfile", 1) {
            """
                new-instance v0, ${profile.definingClass}
                invoke-direct {v0, p0}, $profile
                return-object v0
            """
        }
        hookTabList()
        hookTabClick()
        hookChatTab()
        wireGlobalSearch()
        wireIcon()
    }
}

/** Hand the finished list to the extension just before Reddit turns it into its immutable list. */
private fun hookTabList() {
    val method = BottomTabListFingerprint.match().method
    val instructions = method.body.instructions.toList()
    val add = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { call ->
            call.definingClass == "Ljava/util/ArrayList;" && call.name == "add"
        }
    }
    check(add >= 0) { "Missing ArrayList.add in $method" }
    val list = (instructions[add] as FiveRegisterInstruction).registerC
    val finish = (add until instructions.size).first {
        it > add && instructions[it].opcode == Opcode.INVOKE_STATIC &&
            (instructions[it] as FiveRegisterInstruction).let { call -> call.registerCount == 1 && call.registerC == list }
    }
    // The loop's exit branches to the finishing call, so take over that instruction and put Reddit's call after it.
    val reddit = (instructions[finish] as ReferenceInstruction).reference as MethodReference
    // Remember the builder, which holds Reddit's models for the tabs it left out.
    method.addInstruction(0, "invoke-static {p0}, $DOCK->begin(Ljava/lang/Object;)V")
    method.replaceInstruction(finish + 1, "invoke-static {v$list}, $DOCK->arrange(Ljava/util/List;)V")
    method.addInstruction(finish + 2, "invoke-static {v$list}, $reddit")
}

/** Intercept shortcut tab taps before Reddit selects a tab, and wire activity + screen-push bridges from the same method. */
private fun hookTabClick() {
    val method = BottomNavClickFingerprint.match().method
    val instructions = method.body.instructions.toList()
    val sheetInit = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_DIRECT && ((it as ReferenceInstruction).reference as MethodReference).let { call ->
            call.definingClass == "Lcom/reddit/screens/loggedoutbottomsheet/LoggedOutBottomSheetScreen;" &&
                call.name == "<init>"
        }
    }
    check(sheetInit >= 0) { "Missing LoggedOutBottomSheetScreen.<init> in $method" }
    val activityCall = (sheetInit - 1 downTo 0).asSequence()
        .map { instructions[it] }
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "Landroid/app/Activity;" }
        ?: error("Missing getActivity() call in $method")
    val pushCall = (sheetInit + 1 until instructions.size).asSequence()
        .map { instructions[it] }
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull {
            it.returnType == "V" && it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                it.parameterTypes[1].toString() == BASE_SCREEN
        }
        ?: error("Missing screen push call in $method")

    val unit = kotlinUnitField()
    val scratch = method.findFreeRegister(0)
    method.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $DOCK->handleTap(Ljava/lang/Object;)Z
            move-result v$scratch
            if-eqz v$scratch, :tweakbox_dock_continue
            sget-object v$scratch, $unit
            return-object v$scratch
            :tweakbox_dock_continue
            nop
        """,
    )

    replaceBridge(SHORTCUTS, "activityOf", 1) {
        """
            check-cast p0, ${activityCall.definingClass}
            invoke-virtual {p0}, $activityCall
            move-result-object v0
            return-object v0
        """
    }
    replaceBridge(SHORTCUTS, "pushScreen", 1) {
        """
            check-cast p1, $BASE_SCREEN
            const/4 v0, 0
            invoke-static {p0, p1, v0}, $pushCall
            return-void
        """
    }
}

/** Reddit files its chat screens under Notifications. With a Chat tab in the bar they must not claim that tab. */
private fun hookChatTab() {
    mapOf(ChatListTabFingerprint to "chatTab", ChatDiscoverTabFingerprint to "nestedChatTab").forEach { (screen, hook) ->
        val match = screen.match()
        val original = match.method
        val field = (original.body.instructions.first { it.opcode == Opcode.SGET_OBJECT } as ReferenceInstruction).reference
        val replacement = MutableMethod(
            ImmutableMethod(
                match.classDef.type, original.name, original.parameters, original.returnType, original.accessFlags,
                original.annotations, original.hiddenApiRestrictions, MutableMethodImplementation(2),
            ),
        )
        replacement.addInstructions(
            0,
            """
                sget-object v0, $field
                invoke-static {v0}, $DOCK->$hook(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $BOTTOM_NAV_TAB
                return-object v0
            """,
        )
        match.classDef.methods.remove(original)
        match.classDef.methods.add(replacement)
    }
}

/** Wire native global Search launch using the same `typeaheadNavigator` path Reddit's app shortcut uses. */
private fun wireGlobalSearch() {
    val method = BottomNavAppShortcutFingerprint.match().method
    val instructions = method.body.instructions.toList()
    val labelIndex = instructions.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == "typeaheadNavigator"
    }
    check(labelIndex >= 0) { "Missing typeaheadNavigator string in $method" }
    val navigatorField = (labelIndex - 1 downTo 0).asSequence()
        .map { instructions[it] }
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .firstOrNull { it.definingClass == BOTTOM_NAV_SCREEN }
        ?: error("Missing typeaheadNavigator field read in $method")
    val correlationInit = (labelIndex + 1 until instructions.size).asSequence()
        .map { instructions[it] }
        .filter { it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull {
            it.definingClass == SEARCH_CORRELATION && it.name == "<init>" && it.parameterTypes.size == 9
        }
        ?: error("Missing SearchCorrelation.<init> in $method")
    val openSearchIndex = (labelIndex + 1 until instructions.size).firstOrNull { idx ->
        val insn = instructions[idx]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE &&
            insn.opcode != Opcode.INVOKE_INTERFACE && insn.opcode != Opcode.INVOKE_INTERFACE_RANGE
        ) {
            return@firstOrNull false
        }
        val call = (insn as ReferenceInstruction).reference as MethodReference
        call.returnType == "V" && call.parameterTypes.size == 2 &&
            call.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            call.parameterTypes[1].toString() == SEARCH_CORRELATION
    } ?: error("Missing openSearch call in $method")
    val openSearchOpcode = if (instructions[openSearchIndex].opcode == Opcode.INVOKE_INTERFACE ||
        instructions[openSearchIndex].opcode == Opcode.INVOKE_INTERFACE_RANGE
    ) {
        "invoke-interface"
    } else {
        "invoke-virtual"
    }
    val openSearch = (instructions[openSearchIndex] as ReferenceInstruction).reference as MethodReference

    replaceBridge(SHORTCUTS, "openGlobalSearch", 11) {
        """
            move-object v0, p0
            check-cast v0, $BOTTOM_NAV_SCREEN
            iget-object v0, v0, $navigatorField
            if-eqz v0, :tweakbox_dock_search_done
            new-instance v1, $SEARCH_CORRELATION
            sget-object v2, Lcom/reddit/domain/model/search/OriginElement;->SEARCH_BAR:Lcom/reddit/domain/model/search/OriginElement;
            sget-object v3, Lcom/reddit/domain/model/search/OriginPageType;->HOME:Lcom/reddit/domain/model/search/OriginPageType;
            sget-object v4, Lcom/reddit/domain/model/search/SearchSource;->DEFAULT:Lcom/reddit/domain/model/search/SearchSource;
            const/4 v5, 0
            const/4 v6, 0
            const/4 v7, 0
            const/4 v8, 0
            const/16 v9, 0x58
            const/4 v10, 0
            invoke-direct/range {v1 .. v10}, $correlationInit
            $openSearchOpcode {v0, p1, v1}, $openSearch
            :tweakbox_dock_search_done
            return-void
        """
    }
}

/** Reddit's Icon composable, found by the icon vector type Reddit's icon enum hands out. */
private fun wireIcon() {
    // The enum's static icon getters all share one shape: (composer, int) -> vector, and the enum has hundreds.
    val getter = Fingerprint(definingClass = ICONS, name = "<clinit>").match().classDef.methods.first {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 2 && it.parameterTypes[1] == "I" &&
            it.returnType != "V" && it.returnType != "I" && it.name != "<clinit>"
    }
    val vector = getter.returnType
    val composer = getter.parameterTypes.first().toString()
    val icon = Fingerprint(
        parameters = listOf(vector, "Ljava/lang/String;", "L", "J", "Z", composer, "I", "I"),
        returnType = "V",
    ).originalMethod
    replaceBridge(COMPOSE, "renderIcon", 9) {
        """
            move-object v0, p0
            check-cast v0, $vector
            const/4 v1, 0
            const/4 v2, 0
            const-wide/16 v3, 0
            const/4 v5, 0
            move-object v6, p1
            check-cast v6, $composer
            const/16 v7, 0x30
            const/16 v8, 0x1c
            invoke-static/range {v0 .. v8}, $icon
            return-void
        """
    }
}
