package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Zalo 26.11.01 names. MessagesView, TabMsgContextMenuView and the settings views keep their real
// names; u24 (Conversation label setting), p8g (Messages repository), pup (Messages row), l7j
// (context-menu option) and maf (MessagesView's listener) are obfuscated and pinned to this version.
private const val FOLDERS_MESSAGES_VIEW = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;"

/** u24.b(): whether Conversation label ("Ưu tiên / Khác") is on; read once and cached by u24.a(). */
private object ChatLabelSettingFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    filters = listOf(
        string("MIGRATE_SETTING_38_COMPLETED_"),
        string("Setting 38 = "),
    ),
)

/** MessagesView.T6(): hands `p8g.y(rbg.l())` (the list for the current label tab) to the adapter. */
private object MessagesTabListFingerprint : Fingerprint(
    definingClass = FOLDERS_MESSAGES_VIEW,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lp8g;", name = "y", returnType = "Ljava/util/List;"),
    ),
)

/** MessagesView.T7(index, show, ...): updateTabUI, shows or hides the label tab bar and selects a tab. */
private object MessagesTabUiFingerprint : Fingerprint(
    definingClass = FOLDERS_MESSAGES_VIEW,
    returnType = "V",
    parameters = listOf("I", "Z", "Z", "Z", "Z"),
    filters = listOf(string("updateTabUI -> exception")),
)

/** TabMsgContextMenuView.Y6(pup): the long-press options of a Messages row. */
private object MessagesMenuItemsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/msg/TabMsgContextMenuView;",
    returnType = "Ljava/util/List;",
    parameters = listOf("Lpup;"),
    filters = listOf(string("ENABLE_HIDDEN_CHAT_MY_CLOUD_")),
)

/** maf.e0(l7j, pup): MessagesView's handler for a picked context-menu option, by option id. */
private object MessagesMenuClickFingerprint : Fingerprint(
    definingClass = "Lmaf;",
    name = "e0",
    returnType = "V",
    parameters = listOf("Ll7j;", "Lpup;"),
)

/** ManageConversationLabelSetting.V6: inflates the Conversation label settings (separate switch, tags, filters). */
private object LabelSettingViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/ManageConversationLabelSetting;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "item_separate_focused_and_other", type = "I")),
)

/** SettingMessageV2View.c7(): sets up the Conversation label row, with a BETA badge when the server says so. */
private object LabelSettingBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingMessageV2View;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("BETA")),
)

/** Indices of every [opcode] in [method], last first, so inserting at one keeps the others valid. */
private fun indicesOf(method: MutableMethod, opcode: Opcode) =
    method.implementation!!.instructions.withIndex().filter { it.value.opcode == opcode }.map { it.index }.reversed()

/**
 * Runs [call] before every `return-void` of [method]. The return is replaced in place (so branches to it
 * now reach the call) and re-added after it.
 */
private fun beforeReturnVoid(method: MutableMethod, call: String) {
    val returns = indicesOf(method, Opcode.RETURN_VOID)
    check(returns.isNotEmpty()) { "${method.name}: no return-void" }
    returns.forEach { index ->
        method.replaceInstruction(index, call)
        method.addInstruction(index + 1, "return-void")
    }
}

@Suppress("unused")
val conversationFoldersPatch = patch(
    name = "Conversation folders",
    description = "Adds a liquid glass tab bar to the top of Messages: All, Focused, Other, Unread, Personal, " +
        "Groups and your own folders. Long-press a conversation to add it to folders. " +
        "Configurable in Nezumi Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CONVERSATION_FOLDERS)
        listOf(
            ChatLabelSettingFingerprint, MessagesTabListFingerprint, MessagesTabUiFingerprint,
            MessagesMenuItemsFingerprint, MessagesMenuClickFingerprint, LabelSettingViewFingerprint,
            LabelSettingBadgeFingerprint,
        ).forEach { fingerprint ->
            check(fingerprint.matchAll(1..1).size == 1) { "${fingerprint.javaClass.simpleName} did not match once" }
        }

        // 1. Force Conversation label on while folders are enabled: tabs 0 and 1 are Zalo's own
        //    Focused and Other, and its split returns the whole list for index 2 and up.
        val labelSetting = ChatLabelSettingFingerprint.method
        check(labelSetting.implementation!!.registerCount >= 1)
        labelSetting.addInstructionsWithLabels(0, """
            invoke-static {}, $CONVERSATION_FOLDERS->forceChatLabels()Z
            move-result v0
            if-eqz v0, :nezumi_original_label_setting
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("nezumi_original_label_setting", labelSetting.getInstruction(0)))

        // 2. Filter the Messages list by the selected tab, right where T6 gets it.
        val tabList = MessagesTabListFingerprint.method
        val repositoryCall = MessagesTabListFingerprint.instructionMatches.first().index
        val listResult = tabList.getInstruction(repositoryCall + 1)
        check(listResult.opcode == Opcode.MOVE_RESULT_OBJECT) { "MessagesView.T6: no move-result-object after p8g.y" }
        val list = (listResult as OneRegisterInstruction).registerA
        val tabListView = tabList.implementation!!.registerCount - 1
        check(list < 16 && tabListView < 16) { "MessagesView.T6: registers v$list/v$tabListView out of range" }
        tabList.addInstructions(repositoryCall + 2, """
            invoke-static {v$tabListView, v$list}, $CONVERSATION_FOLDERS->filter(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object v$list
        """.trimIndent())

        // 3. After Zalo updated its label tabs, put the glass bar in their place.
        val tabUi = MessagesTabUiFingerprint.method
        beforeReturnVoid(tabUi, "invoke-static/range {p0 .. p0}, $CONVERSATION_FOLDERS->onTabUi(Ljava/lang/Object;)V")

        // 4. "Add to folder" in a conversation's long-press menu.
        val menuItems = MessagesMenuItemsFingerprint.method
        indicesOf(menuItems, Opcode.RETURN_OBJECT).forEach { index ->
            val register = menuItems.getInstruction<OneRegisterInstruction>(index).registerA
            check(register < 16) { "TabMsgContextMenuView.Y6: return register v$register out of range" }
            menuItems.replaceInstruction(index,
                "invoke-static {v$register}, $CONVERSATION_FOLDERS->addMenuItem(Ljava/util/List;)Ljava/util/List;")
            menuItems.addInstructions(index + 1, "move-result-object v$register\nreturn-object v$register")
        }
        menuItems.addInstruction(0,
            "invoke-static/range {p1 .. p1}, $CONVERSATION_FOLDERS->rememberMenuTarget(Ljava/lang/Object;)V")

        val menuClick = MessagesMenuClickFingerprint.method
        // this, l7j and pup take the last three registers; v0 is a local, free at entry.
        check(menuClick.implementation!!.registerCount >= 4)
        menuClick.addInstructionsWithLabels(0, """
            invoke-static/range {p1 .. p2}, $CONVERSATION_FOLDERS->onMenuClick(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :nezumi_original_menu_click
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original_menu_click", menuClick.getInstruction(0)))

        // 5. Zalo's own settings: hide its Focused/Other switch (folders own it) and the whole
        //    Conversation label row in Messages settings.
        val labelSettingView = LabelSettingViewFingerprint.method
        indicesOf(labelSettingView, Opcode.RETURN_OBJECT).forEach { index ->
            val register = labelSettingView.getInstruction<OneRegisterInstruction>(index).registerA
            check(register < 16) { "ManageConversationLabelSetting.V6: return register v$register out of range" }
            labelSettingView.replaceInstruction(index,
                "invoke-static {v$register}, $CONVERSATION_FOLDERS->onLabelSettingView(Landroid/view/View;)V")
            labelSettingView.addInstruction(index + 1, "return-object v$register")
        }
        val labelBadge = LabelSettingBadgeFingerprint.method
        // At the start: c7 reuses p0 for the "BETA" string, so by its returns p0 is no longer the view.
        labelBadge.addInstruction(0, "invoke-static/range {p0 .. p0}, $CONVERSATION_FOLDERS->onLabelSettingRow(Ljava/lang/Object;)V")

        registerHooks(PatchId.CONVERSATION_FOLDERS, labelSetting, tabList, tabUi, menuItems, menuClick,
            labelSettingView, labelBadge)
        attachNezumiSettings("attachConversationFolders")
    }
}
