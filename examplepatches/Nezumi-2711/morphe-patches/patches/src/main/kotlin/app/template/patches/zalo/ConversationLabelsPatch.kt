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
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CHAT_FILTER_KEY = "features@comm4work@chat_label@enable_chat_filter"
private const val MANAGE_TAG_KEY = "features@comm4work@chat_label@enable_manage_tag"
private const val CHAT_TAG_SETTING = "SETTING_CHAT_TAG_"
private const val SHOW_TAG_ON_TAB_SETTING = "SETTING_SHOW_CHAT_TAG_ON_TAB_MSG_"

// Synthetic switch-on-int supplier (fz3.a()Ljava/lang/Object;, h6b): one case per feature flag/setting.
// The cases for the chat-label flags and user settings 45 / 46 all live in this one method.
private object ChatLabelFlagsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    // Filters match in bytecode order (d8 lays the switch cases out 7, 6, 5, 3).
    filters = listOf(
        string(SHOW_TAG_ON_TAB_SETTING),
        string(CHAT_TAG_SETTING),
        string(MANAGE_TAG_KEY),
        string(CHAT_FILTER_KEY),
    ),
)

private const val CONVERSATION_LABELS = "Lapp/template/extension/zalo/labels/ConversationLabels;"
private const val MESSAGES_VIEW = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;"

// i74 (Conversation label setting), gng (Messages repository) are obfuscated and pinned to Zalo 26.12.01;
// MessagesView and ManageConversationLabelSetting keep their real names.

/** i74.b(): whether Conversation label ("Ưu tiên / Khác") is on; read once and cached by i74.a(). */
private object ChatLabelSettingFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    filters = listOf(
        string("MIGRATE_SETTING_38_COMPLETED_"),
        string("Setting 38 = "),
    ),
)

/** MessagesView.V6(): hands `gng.u(mqg.l())` (the list for the current label tab) to the adapter. */
private object MessagesTabListFingerprint : Fingerprint(
    definingClass = MESSAGES_VIEW,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lgng;", name = "u", returnType = "Ljava/util/List;"),
    ),
)

/** MessagesView.X7(index, show, ...): updateTabUI, shows or hides the label tab bar and selects a tab. */
private object MessagesTabUiFingerprint : Fingerprint(
    definingClass = MESSAGES_VIEW,
    returnType = "V",
    parameters = listOf("I", "Z", "Z", "Z", "Z"),
    filters = listOf(string("updateTabUI -> exception")),
)

/** MainTabView.T6(): on Back, whether Messages is off its first label tab, so Back goes there instead of leaving Zalo. */
private object BackToFirstTabFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("android.new_back_behaviour.enable"),
        methodCall(definingClass = MESSAGES_VIEW, name = "o7", parameters = listOf(), returnType = "I"),
    ),
)

/** ManageConversationLabelSetting.V6: inflates the Conversation label settings (separate switch, tags, filters). */
private object LabelSettingViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/ManageConversationLabelSetting;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "item_separate_focused_and_other", type = "I")),
)

/** Indices of every [opcode] in [method], last first, so inserting at one keeps the others valid. */
private fun indicesOf(method: MutableMethod, opcode: Opcode) =
    method.implementation!!.instructions.withIndex().filter { it.value.opcode == opcode }.map { it.index }.reversed()

/**
 * MessagesView.X7 ends with `if (scrollToTop) { list = this.n2; if (list != null) list.S0(0) }`, and R8 loads n2
 * into the register of `this`. At the return p0 is therefore the RecyclerView (or null) whenever Zalo asks to
 * scroll to the top (Back, or a tap on a tab with the same label index). Runs [call] before that `if`, where
 * every path joins and p0 is still `this`. The `if` is replaced in place, so branches to it reach the call.
 */
private fun beforeScrollToTop(method: MutableMethod, call: String) {
    val code = method.implementation!!.instructions.toList()
    val thisRegister = method.implementation!!.registerCount - 6 // p0, then I, Z, Z, Z, Z
    val overwrites = code.indices.filter {
        val instruction = code[it]
        instruction is OneRegisterInstruction && instruction.opcode.setsRegister() && instruction.registerA == thisRegister
    }
    check(overwrites.size == 1) { "MessagesView.X7: expected p0 to be overwritten once, found ${overwrites.size}" }
    val load = overwrites.single()
    val list = (code[load] as? ReferenceInstruction)?.reference as? FieldReference
    check(list?.definingClass == MESSAGES_VIEW && list.type == "Landroidx/recyclerview/widget/RecyclerView;") {
        "MessagesView.X7: p0 is not overwritten by the message list"
    }
    val end = code.lastIndex
    check(indicesOf(method, Opcode.RETURN_VOID) == listOf(end)) { "MessagesView.X7: expected one return-void, at the end" }
    val scroll = code[load - 1]
    check(scroll is BuilderInstruction21t && scroll.opcode == Opcode.IF_EQZ &&
        scroll.registerA == thisRegister + 4 && scroll.target.location.index == end) {
        "MessagesView.X7: the scroll to the top is not behind its own flag"
    }
    // Nothing may jump past the call.
    check(code.take(load - 1).none { it is BuilderOffsetInstruction && it.target.location.index >= load }) {
        "MessagesView.X7: a branch skips the scroll check"
    }
    val skip = scroll.target
    method.replaceInstruction(load - 1, call)
    method.addInstruction(load, BuilderInstruction21t(Opcode.IF_EQZ, scroll.registerA, skip))
}

// bo4.f()ArrayList (tag list). When it is empty, the local tag version is <= 0 and the server-side
// last-sync time is > 0 it falls back to the template tags (fake local ids 0..5) that the server rejects.
private object TagListFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lrlr;", name = "S", returnType = "J", parameters = listOf()),
        fieldAccess(definingClass = "Lmn4;", name = "e", type = "Ljava/util/ArrayList;"),
    ),
)

// hzr.w()V periodic "UpdateMainThread" tick; it runs the chat-label sync (fo4.b().c()) once
// now - rlr.S() >= interval.
private object PeriodicTagSyncFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("UpdateMainThread -> syncChatLabelData isTriggerSyncDataInterval = "),
        methodCall(definingClass = "Lfo4;", name = "c", returnType = "V", parameters = listOf()),
    ),
)

@Suppress("unused")
val conversationLabelsPatch = patch(
    name = "Conversation labels",
    description = "Unlocks Zalo's conversation labels, synced with Zalo Web/PC, and adds a glass tab bar to filter Messages by label, unread, personal or groups.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CONVERSATION_LABELS)

        // Hide the template tags: make the `rlr.S() > 0` check in bo4.f() always false so the
        // fake-id template tags are never added (the server rejects them with error 112).
        check(TagListFingerprint.matchAll(1..1).size == 1)
        TagListFingerprint.method.let { tagList ->
            val list = tagList.implementation!!.instructions.toList()
            val call = list.indexOfFirst {
                it.opcode == Opcode.INVOKE_STATIC &&
                    (it as ReferenceInstruction).reference.toString() == "Lrlr;->S()J"
            }
            check(call >= 0 && list[call + 1].opcode == Opcode.MOVE_RESULT_WIDE)
            val register = (list[call + 1] as OneRegisterInstruction).registerA
            tagList.addInstruction(call + 2, "const-wide/16 v$register, 0x0")
        }

        // Sync once at app start when the device has no tags: the periodic sync check compares
        // now - rlr.S() with the interval; report last-sync = 0 once per process when the local
        // tag version is <= 0 (checked by the extension).
        check(PeriodicTagSyncFingerprint.matchAll(1..1).size == 1)
        PeriodicTagSyncFingerprint.method.let { tick ->
            val list = tick.implementation!!.instructions.toList()
            val sync = list.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == "Lfo4;->c()V"
            }
            check(sync >= 0)
            val call = (sync - 1 downTo 0).first {
                list[it].opcode == Opcode.INVOKE_STATIC &&
                    (list[it] as ReferenceInstruction).reference.toString() == "Lrlr;->S()J"
            }
            check(list[call + 1].opcode == Opcode.MOVE_RESULT_WIDE)
            val register = (list[call + 1] as OneRegisterInstruction).registerA
            check(register + 1 < 16)
            tick.addInstructions(call + 2, """
                invoke-static {v$register, v${register + 1}}, $CONVERSATION_LABELS->lastTagSync(J)J
                move-result-wide v$register
            """.trimIndent())
        }

        check(ChatLabelFlagsFingerprint.matchAll(1..1).size == 1)
        val method = ChatLabelFlagsFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        fun stringIndex(value: String) = instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == value
        }.also { check(it >= 0) { "missing string $value" } }

        // vpl.f(key, default) feature-flag read, then move-result vX: overwrite vX with the value
        // that turns the feature fully on. Returns the move-result index.
        fun forceFlag(key: String, value: Int) {
            val start = stringIndex(key)
            val moveResult = (start + 1 until instructions.size)
                .first { instructions[it].opcode == Opcode.MOVE_RESULT }
            check(moveResult - start <= 3)
            val register = (instructions[moveResult] as OneRegisterInstruction).registerA
            check(register < 16)
            method.addInstruction(moveResult + 1, "const/4 v$register, 0x$value")
        }

        // Setting default: the invoke-static following the setting-name string takes the int default as
        // an argument register that holds 0; the method keeps v8 == 1 live (it is also the "true" flag
        // argument), so swap that register for v8. Only the default changes: a value the user set wins.
        fun defaultToOne(settingName: String, defaultArgIndex: Int) {
            val start = stringIndex(settingName)
            // The settings read is the first int-returning static call (skips k9o.c(String)String).
            val invoke = (start + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.INVOKE_STATIC &&
                    (instructions[it] as ReferenceInstruction).reference.toString().endsWith(")I")
            }
            val call = instructions[invoke] as FiveRegisterInstruction
            val registers = listOf(call.registerC, call.registerD, call.registerE, call.registerF)
                .take(call.registerCount).toMutableList()
            check(registers.last() == 8) { "expected v8 (true) as last arg of $settingName" }
            check(registers[defaultArgIndex] == 7) { "expected v7 (0) default for $settingName" }
            registers[defaultArgIndex] = 8
            val reference = (call as ReferenceInstruction).reference
            method.replaceInstruction(invoke,
                "invoke-static {${registers.joinToString { "v$it" }}}, $reference")
        }

        // Edit bottom-up so earlier indices stay valid. Order by position in the method.
        // Setting 45 (SETTING_CHAT_TAG_): xe6.b(StringBuilder, uid, default, true) - arg index 2.
        // Setting 46 (SETTING_SHOW_CHAT_TAG_ON_TAB_MSG_): avj.r(default, key, true) - arg index 0.
        val edits = listOf<Pair<Int, () -> Unit>>(
            stringIndex(CHAT_FILTER_KEY) to { forceFlag(CHAT_FILTER_KEY, 2) },
            stringIndex(MANAGE_TAG_KEY) to { forceFlag(MANAGE_TAG_KEY, 1) },
            stringIndex(CHAT_TAG_SETTING) to { defaultToOne(CHAT_TAG_SETTING, 2) },
            stringIndex(SHOW_TAG_ON_TAB_SETTING) to { defaultToOne(SHOW_TAG_ON_TAB_SETTING, 0) },
        )
        edits.sortedByDescending { it.first }.forEach { it.second() }

        // ---- the tab bar ----
        listOf(
            ChatLabelSettingFingerprint, MessagesTabListFingerprint, MessagesTabUiFingerprint,
            LabelSettingViewFingerprint, BackToFirstTabFingerprint,
        ).forEach { fingerprint ->
            check(fingerprint.matchAll(1..1).size == 1) { "${fingerprint.javaClass.simpleName} did not match once" }
        }

        // 1. Force Conversation label on while the tab bar is enabled: tabs 0 and 1 are Zalo's own
        //    Focused and Other, and its split returns the whole list for index 2 and up.
        val labelSetting = ChatLabelSettingFingerprint.method
        check(labelSetting.implementation!!.registerCount >= 1)
        labelSetting.addInstructionsWithLabels(0, """
            invoke-static {}, $LABEL_TABS->forceChatLabels()Z
            move-result v0
            if-eqz v0, :nezumi_original_label_setting
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("nezumi_original_label_setting", labelSetting.getInstruction(0)))

        // 2. Filter the Messages list by the selected tab, right where V6 gets it (after Zalo's own funnel filter).
        val tabList = MessagesTabListFingerprint.method
        val repositoryCall = MessagesTabListFingerprint.instructionMatches.first().index
        val listResult = tabList.getInstruction(repositoryCall + 1)
        check(listResult.opcode == Opcode.MOVE_RESULT_OBJECT) { "MessagesView.V6: no move-result-object after gng.u" }
        val list = (listResult as OneRegisterInstruction).registerA
        val tabListView = tabList.implementation!!.registerCount - 1
        check(list < 16 && tabListView < 16) { "MessagesView.V6: registers v$list/v$tabListView out of range" }
        tabList.addInstructions(repositoryCall + 2, """
            invoke-static {v$tabListView, v$list}, $LABEL_TABS->filter(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object v$list
        """.trimIndent())

        // 3. After Zalo updated its label tabs, put the glass bar in their place.
        val tabUi = MessagesTabUiFingerprint.method
        beforeScrollToTop(tabUi, "invoke-static/range {p0 .. p0}, $LABEL_TABS->onTabUi(Ljava/lang/Object;)V")

        // 4. Back leaves Zalo from "All", the bar's first tab, as it does from Zalo's own first tab.
        val backToFirstTab = BackToFirstTabFingerprint.method
        val indexCall = BackToFirstTabFingerprint.instructionMatches.last().index
        val indexResult = backToFirstTab.getInstruction(indexCall + 1)
        check(indexResult.opcode == Opcode.MOVE_RESULT) { "MainTabView.T6: no move-result after MessagesView.o7" }
        val tabIndex = (indexResult as OneRegisterInstruction).registerA
        backToFirstTab.addInstructions(indexCall + 2, """
            invoke-static/range {v$tabIndex .. v$tabIndex}, $LABEL_TABS->backIndex(I)I
            move-result v$tabIndex
        """.trimIndent())

        // 5. Zalo's own settings: hide its Focused/Other switch while the tab bar keeps that split on.
        //    The Conversation label row of Messages settings stays: it leads to tag management.
        val labelSettingView = LabelSettingViewFingerprint.method
        indicesOf(labelSettingView, Opcode.RETURN_OBJECT).forEach { index ->
            val register = labelSettingView.getInstruction<OneRegisterInstruction>(index).registerA
            check(register < 16) { "ManageConversationLabelSetting.V6: return register v$register out of range" }
            labelSettingView.replaceInstruction(index,
                "invoke-static {v$register}, $LABEL_TABS->onLabelSettingView(Landroid/view/View;)V")
            labelSettingView.addInstruction(index + 1, "return-object v$register")
        }

        registerHooks(PatchId.CONVERSATION_LABELS, TagListFingerprint.method, PeriodicTagSyncFingerprint.method, method,
            labelSetting, tabList, tabUi, backToFirstTab, labelSettingView)
        attachNezumiSettings("attachConversationLabels")
    }
}
