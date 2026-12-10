package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FOLD = "Lapp/template/extension/zalo/messages/FoldMessages;"

private val foldEmptyChatArtwork = resourcePatch {
    execute {
        for ((name, asset) in mapOf("lazy-cat.jpg" to "zen_lazy_cat.jpg", "telegram-pattern.png" to "zen_telegram_pattern.png")) {
            val file = get("assets/$asset")
            file.parentFile.mkdirs()
            checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("zalo/fold/$name"))
                .use { source -> file.outputStream().use { source.copyTo(it) } }
        }
        val target = get("assets/zen_chat_doodle.png")
        target.parentFile.mkdirs()
        checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("zalo/fold/chat-doodle.png"))
            .use { source -> target.outputStream().use { source.copyTo(it) } }
    }
}

@Suppress("unused")
val foldMessagesPatch = bytecodePatch(
    name = "Tin nhắn hai cột cho máy gập",
    description = "Beta. Mở cuộc trò chuyện bên cạnh danh sách trên màn hình rộng.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))
    dependsOn(foldEmptyChatArtwork)
    extendWith("extensions/extension.mpe")

    execute {
        val frameType = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;"
        val frame = mutableClassDefBy(frameType)
        check(frame.methods.none { it.name == "dispatchTouchEvent" })
        val touch = MutableMethod(ImmutableMethod(
            frameType, "dispatchTouchEvent",
            listOf(ImmutableMethodParameter("Landroid/view/MotionEvent;", emptySet(), null)),
            "Z", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
        ))
        touch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/FoldDockSwipe;->dispatch(Landroid/view/View;Landroid/view/MotionEvent;)I
            move-result v0
            if-eqz v0, :native
            const/4 v1, 0x2
            if-ne v0, v1, :consume
            invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
            move-result-object v1
            const/4 v0, 0x3
            invoke-virtual {v1, v0}, Landroid/view/MotionEvent;->setAction(I)V
            invoke-super {p0, v1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
            invoke-virtual {v1}, Landroid/view/MotionEvent;->recycle()V
            :consume
            const/4 v0, 0x1
            return v0
            :native
            invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
            move-result v0
            return v0
        """)
        frame.methods.add(touch)

        val rowBackground = mutableClassDefBy("Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;")
            .methods.single {
                it.name == "c0" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Lxeq;", "Z")
            }
        val rowBackgroundBody = checkNotNull(rowBackground.implementation).instructions.toList()
        check(rowBackground.implementation!!.registerCount == 8 &&
            rowBackgroundBody[1].opcode == Opcode.IF_EQZ &&
            (rowBackgroundBody[2] as? ReferenceInstruction)?.reference.toString() == "Ld0l;->bg_list_item_pinned:I" &&
            (rowBackgroundBody[4] as? ReferenceInstruction)?.reference.toString() == "Lp0l;->stencils_contact_bg_2:I")
        rowBackground.addInstructionsWithLabels(1, """
            if-eqz p2, :native_row_background
            invoke-virtual {p1}, Lxeq;->e()Ljava/lang/String;
            move-result-object v0
            invoke-static {p0, v0}, $FOLD->useStandardDocumentsBackground(Landroid/view/View;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :native_row_background
            const/4 p2, 0x0
        """.trimIndent(), ExternalLabel("native_row_background", rowBackgroundBody[1]))

        val messageMenuType = "Lcom/zing/zalo/ui/chat/contextmenu/MessageContextMenuView;"
        val messageMenu = mutableClassDefBy(messageMenuType).methods.single {
            it.name == "s6" && it.returnType == "Landroid/view/View;" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
        }
        val messageMenuBody = checkNotNull(messageMenu.implementation).instructions.toList()
        val messageMenuReturn = messageMenuBody.indices.single { messageMenuBody[it].opcode == Opcode.RETURN_OBJECT }
        val messageMenuRoot = (messageMenuBody[messageMenuReturn] as OneRegisterInstruction).registerA
        messageMenu.addInstructions(messageMenuReturn, """
            invoke-static/range {v$messageMenuRoot .. v$messageMenuRoot}, $FOLD->centerMessageMenuPreview(Landroid/view/View;)V
        """.trimIndent())

        val view = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/msg/MessagesView;").methods.single {
            it.name == "o5" && it.returnType == "Landroid/view/View;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                    "Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"
                )
        }
        val viewInstructions = checkNotNull(view.implementation).instructions
        val returnIndex = viewInstructions.indices.single { viewInstructions[it].opcode == Opcode.RETURN_OBJECT }
        val root = (viewInstructions[returnIndex] as OneRegisterInstruction).registerA
        check(root == 2)
        view.addInstructionsWithLabels(
            returnIndex,
            """
                move-object/from16 v0, p0
                move-object v1, v$root
                invoke-static {v0, v1}, $FOLD->wrap(Ljava/lang/Object;Landroid/view/View;)Landroid/view/View;
                move-result-object v$root
            """,
        )

        val open = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/msg/MessagesView;").methods.single {
            it.name == "P7" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                    "Landroid/os/Bundle;", "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
                )
        }
        val original = checkNotNull(open.implementation).instructions.first()
        open.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, $FOLD->open(Ljava/lang/Object;Landroid/os/Bundle;)Z
                move-result v0
                if-eqz v0, :original
                return-void
            """,
            ExternalLabel("original", original),
        )
        val chatLayout = mutableClassDefBy("Lcom/zing/zalo/ui/chat/ChatView;").methods.single {
            it.name == "o5" && it.returnType == "Landroid/view/View;"
        }
        val chatBody = checkNotNull(chatLayout.implementation).instructions.toList()
        val chatReturn = chatBody.indices.single { chatBody[it].opcode == Opcode.RETURN_OBJECT }
        val chatRoot = (chatBody[chatReturn] as OneRegisterInstruction).registerA
        check(chatRoot == 0)
        chatLayout.addInstructions(chatReturn, """
            move-object/from16 v1, p0
            iget-object v2, v1, Ltfw;->e:Landroid/os/Bundle;
            invoke-static {v1, v0, v2}, $FOLD->watchChatForUnfold(Ljava/lang/Object;Landroid/view/View;Landroid/os/Bundle;)V
        """)
        val pickerClass = "Lcom/zing/zalo/ui/picker/QuickPickerView;"
        val pickerHeader = mutableClassDefBy(pickerClass).methods.single {
            it.name == "C5" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        pickerHeader.addInstructions(0, """
            invoke-static {p0}, $FOLD->fitExpandedPickerHeader(Ljava/lang/Object;)V
        """.trimIndent())
        val pickerRelease = mutableClassDefBy(pickerClass).methods.single {
            it.name == "U0" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;", "Landroid/view/MotionEvent;", "Z",
            )
        }
        val releaseBody = checkNotNull(pickerRelease.implementation).instructions.toList()
        check(pickerRelease.implementation!!.registerCount == 6)
        val positionRead = releaseBody.indices.single {
            (releaseBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;->getPosition()F"
        }
        check((releaseBody[positionRead + 1] as OneRegisterInstruction).registerA == 3)
        val nativeRelease = releaseBody[positionRead + 2]
        check((nativeRelease as? ReferenceInstruction)?.reference.toString() == "${pickerClass}->D1:Z")
        val closeCall = releaseBody.indices.single {
            (releaseBody[it] as? ReferenceInstruction)?.reference.toString() == "$pickerClass->p7()V"
        }
        check((releaseBody[closeCall - 2] as NarrowLiteralInstruction).narrowLiteral == 8)
        val releaseCleanup = releaseBody.single {
            it.opcode == Opcode.IPUT_BOOLEAN && (it as? ReferenceInstruction)?.reference.toString() == "$pickerClass->W2:Z"
        }
        // [Antigravity 2026-12-06] Fix VerifyError in QuickPickerView.T0: v3 (p1) holds Float after getPosition(),
        // so read r1 into free local v0 and store booleans in v0 instead of clobbering v4 (p2 = MotionEvent).
        pickerRelease.addInstructionsWithLabels(positionRead + 2, """
            iget-object v0, p0, ${pickerClass}->r1:Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;
            invoke-static {p0, v0}, $FOLD->protectQuickPickerRelease(Ljava/lang/Object;Landroid/view/View;)Z
            move-result v0
            if-eqz v0, :check_fold_picker_close
            const/4 v1, 0x0
            goto/16 :reset_picker_drag
            :check_fold_picker_close
            invoke-static {p0, p2, v3}, $FOLD->shouldCloseExpandedPhotoPicker(Ljava/lang/Object;Landroid/view/MotionEvent;F)Z
            move-result v0
            if-eqz v0, :native_picker_release
            const/4 v1, 0x0
            goto/16 :close_expanded_picker
        """.trimIndent(), ExternalLabel("native_picker_release", nativeRelease),
            ExternalLabel("close_expanded_picker", releaseBody[closeCall - 2]),
            ExternalLabel("reset_picker_drag", releaseCleanup))
        val pickerClose = mutableClassDefBy(pickerClass).methods.single {
            it.name == "p7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val pickerCloseBody = checkNotNull(pickerClose.implementation).instructions
        val pickerCloseCall = pickerCloseBody.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() ==
                "Lstx;->o(Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;Landroid/view/View;FILandroid/animation/AnimatorListenerAdapter;)V"
        }
        check(pickerCloseCall >= 0)
        pickerClose.addInstructionsWithLabels(pickerCloseCall, """
            invoke-static {v2, v0, v3, v1, v4}, $FOLD->settleFoldPhotoPicker(Landroid/view/View;Landroid/view/View;FILandroid/animation/AnimatorListenerAdapter;)Z
            move-result v5
            if-eqz v5, :native_picker_close
            return-void
        """.trimIndent(), ExternalLabel("native_picker_close", pickerCloseBody[pickerCloseCall]))
        for (name in listOf("r7", "s7")) {
            val settle = mutableClassDefBy(pickerClass).methods.single {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            val body = checkNotNull(settle.implementation).instructions
            val call = body.indices.single {
                (body[it] as? ReferenceInstruction)?.reference.toString() ==
                    "Lstx;->j(Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;JLandroid/view/View;FIFLandroid/animation/AnimatorListenerAdapter;)V"
            }
            settle.addInstructionsWithLabels(call, """
                invoke-static {v1, v4, v5, v6, v8}, $FOLD->settleFoldPhotoPicker(Landroid/view/View;Landroid/view/View;FILandroid/animation/AnimatorListenerAdapter;)Z
                move-result v0
                if-eqz v0, :native_picker_settle
                return-void
            """.trimIndent(), ExternalLabel("native_picker_settle", body[call]))
        }
        val compose = mutableClassDefBy("Lcom/zing/zalo/ui/widget/ChatComposePanelNew;").methods.single {
            it.name == "i" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val picker = mutableClassDefBy(pickerClass).methods.single {
            it.name == "w7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        for (method in listOf(compose, picker)) {
            val body = checkNotNull(method.implementation).instructions
            val callIndex = body.indices.single { index ->
                val instruction = body[index]
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference.toString() == "$pickerClass->q6()I"
            }
            val receiver = (body[callIndex] as FiveRegisterInstruction).registerC
            val result = body[callIndex + 1]
            check(result.opcode == Opcode.MOVE_RESULT)
            val height = (result as OneRegisterInstruction).registerA
            check(receiver != height)
            method.addInstructions(callIndex + 2, """
                invoke-static {v$receiver, v$height}, $FOLD->fitAttachmentPicker(Ljava/lang/Object;I)I
                move-result v$height
            """)
        }
        val contacts = mutableClassDefBy("Lcom/zing/zalo/zalocontact/ui/zaloview/ContactTabZaloView;")
        val contactLayout = contacts.methods.single { it.name == "o5" && it.returnType == "Landroid/view/View;" }
        val contactBody = checkNotNull(contactLayout.implementation).instructions
        val contactReturn = contactBody.indices.single {
            contactBody[it].opcode == Opcode.RETURN_OBJECT &&
                (contactBody[it] as OneRegisterInstruction).registerA == 9
        }
        contactLayout.addInstructions(contactReturn, """
            move-object/from16 v0, p0
            invoke-static {v0, v9}, $FOLD->wrap(Ljava/lang/Object;Landroid/view/View;)Landroid/view/View;
            move-result-object v9
        """)
        val contactClick = contacts.methods.single { it.name == "g7" && it.returnType == "V" }
        val clickBody = checkNotNull(contactClick.implementation).instructions
        val clickIndex = clickBody.indices.single {
            (clickBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lryc;->t(Ljava/lang/Class;Landroid/os/Bundle;I)V"
        }
        val contactNavigation = clickIndex - 7
        val contactOriginal = clickBody[contactNavigation]
        check((contactOriginal as? ReferenceInstruction)?.reference.toString() ==
            "Lcom/zing/zalo/ui/zviews/BaseZaloView;->D1:Lcom/zing/zalo/ui/zviews/BaseZaloView;")
        contactClick.addInstructionsWithLabels(contactNavigation, """
            invoke-static {p0, v0}, $FOLD->openFromContacts(Ljava/lang/Object;Landroid/content/Intent;)Z
            move-result v1
            if-eqz v1, :contact_original
            return-void
        """, ExternalLabel("contact_original", contactOriginal))

        val settings = mutableClassDefBy("Lcom/zing/zalo/ui/settings/SettingV2View;")
        val settingsBase = "Lcom/zing/zalo/ui/settings/BaseSettingView;"
        val settingsLayout = mutableClassDefBy(settingsBase).methods.single {
            it.name == "o5" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
        }
        val settingsBody = checkNotNull(settingsLayout.implementation).instructions.toList()
        val settingsReturn = settingsBody.indices.first { settingsBody[it].opcode == Opcode.RETURN_OBJECT }
        check((settingsBody[settingsReturn] as OneRegisterInstruction).registerA == 9)
        val rootLookup = settingsReturn - 4
        check((settingsBody[rootLookup] as? ReferenceInstruction)?.reference.toString() ==
            "${settingsBase}->J1:Lun1;")
        // Preserve the owner before the native method replaces p0 with its detached root.
        settingsLayout.addInstructions(settingsReturn, """
            invoke-static {v0, v9}, $FOLD->wrapSettingsRoot(Ljava/lang/Object;Landroid/view/View;)Landroid/view/View;
            move-result-object v9
        """.trimIndent())
        settingsLayout.replaceInstruction(rootLookup, "move-object v0, p0")
        settingsLayout.addInstructions(rootLookup + 1, "iget-object v9, v9, ${settingsBase}->J1:Lun1;")
        val settingsClick = settings.methods.single { m ->
            m.returnType == "V" &&
                (m.parameterTypes.isEmpty() || m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")) &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CONST_CLASS &&
                        (ins as? ReferenceInstruction)?.reference.toString() ==
                        "Lcom/zing/zalo/ui/settings/SettingAccountAndSecurityV2View;"
                } == true
        }
        val settingsCalls = checkNotNull(settingsClick.implementation).instructions
        val settingsDestinations = setOf(
            "SettingAccountAndSecurityV2View", "SettingPrivateV2View", "SettingNotificationV2View",
            "SettingMessageV2View", "SettingCallV2View", "SettingTimelineV2View", "SettingContactView",
            "SettingThemeV2View", "AboutView",
        ).map { "Lcom/zing/zalo/ui/settings/$it;" }.toSet()
        val settingCallIndices = settingsCalls.indices.filter { index ->
            index > 0 &&
                (settingsCalls[index] as? ReferenceInstruction)?.reference.toString() ==
                    "Lcom/zing/zalo/zview/b;->S0(Ljava/lang/Class;Landroid/os/Bundle;IZ)V" &&
                settingsCalls[index - 1].opcode == Opcode.CONST_CLASS &&
                (settingsCalls[index - 1] as? ReferenceInstruction)?.reference.toString() in settingsDestinations
        }
        check(settingCallIndices.size == settingsDestinations.size)
        for (index in settingCallIndices.asReversed()) {
            val nativeLookupIndex = index - 4
            val nativeLookup = settingsCalls[nativeLookupIndex]
            check((nativeLookup as? ReferenceInstruction)?.reference.toString() ==
                "Ltfw;->W4()Lcom/zing/zalo/zview/b;")
            check(settingsCalls[index - 2].opcode == Opcode.IF_EQZ)
            val destination = (settingsCalls[index - 1] as ReferenceInstruction).reference
            settingsClick.addInstructionsWithLabels(nativeLookupIndex, """
                const-class v3, $destination
                invoke-static {p0, v3, v1, v2}, $FOLD->openSetting(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;I)Z
                move-result v0
                if-eqz v0, :setting_original
                return-void
            """, ExternalLabel("setting_original", nativeLookup))
        }

        val mainAction = mutableClassDefBy("Lcom/zing/zalo/ui/maintab/MainTabView;").methods.single {
            it.name == "x5" && it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                it.returnType == "Z"
        }
        val mainBody = checkNotNull(mainAction.implementation).instructions
        val settingsIconCall = mainBody.indices.single { index ->
            index >= 4 && mainBody[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                (mainBody[index] as? ReferenceInstruction)?.reference.toString() ==
                    "Lcom/zing/zalo/zview/b;->R0(Ljava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)V" &&
                (mainBody[index - 4] as? ReferenceInstruction)?.reference.toString() ==
                    "Lcom/zing/zalo/ui/settings/SettingV2View;"
        }
        val nativeSettings = mainBody[settingsIconCall]
        val afterSettings = mainBody[settingsIconCall + 1]
        mainAction.addInstructionsWithLabels(settingsIconCall, """
            invoke-static {}, $FOLD->openSettingsInList()Z
            move-result v6
            if-nez v6, :after_settings
            const/4 v6, 0x0
            goto :native_settings
        """, ExternalLabel("native_settings", nativeSettings), ExternalLabel("after_settings", afterSettings))

        val discovery = "Lcom/zing/zalo/ui/maintab/more/MoreTabView;"
        val timeline = "Lcom/zing/zalo/social/presentation/timeline/view/TimelineView;"
        for (type in listOf(discovery, timeline)) {
            val dockPage = mutableClassDefBy(type).methods.single {
                it.name == "o5" && it.returnType == "Landroid/view/View;" &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
            }
            val body = checkNotNull(dockPage.implementation).instructions.toList()
            // The timeline's earlier exits return null when its native page could not be created.
            val returnIndex = body.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val result = (body[returnIndex] as OneRegisterInstruction).registerA
            check(result in 2..15)
            // Preserve the native return's branch target so every successful exit wraps the page.
            dockPage.replaceInstruction(returnIndex, "move-object/from16 v0, p0")
            dockPage.addInstructions(returnIndex + 1, """
                iget-object v1, v0, Ltfw;->e:Landroid/os/Bundle;
                invoke-static {v0, v$result, v1}, $FOLD->wrapDockDetail(Ljava/lang/Object;Landroid/view/View;Landroid/os/Bundle;)Landroid/view/View;
                move-result-object v$result
                return-object v$result
            """.trimIndent())
            if (type == discovery) {
                check(dockPage.implementation!!.registerCount == 7)
                val discoveryLayout = body.indices.last {
                    (body[it] as? ReferenceInstruction)?.reference.toString() ==
                        "${discovery}->H1:Lcom/zing/zalo/zinstant/discovery/DiscoveryZinstantLayout;"
                }
                check(body[discoveryLayout].opcode == Opcode.IGET_OBJECT &&
                    (body[discoveryLayout] as TwoRegisterInstruction).registerA == 3 &&
                    (body[discoveryLayout] as TwoRegisterInstruction).registerB == 3)
                val weakReference = body[discoveryLayout + 3] as FiveRegisterInstruction
                check((weakReference as ReferenceInstruction).reference.toString() ==
                    "Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V" &&
                    weakReference.registerC == 6 && weakReference.registerD == 3)
                // The stock tail reuses p0 for the layout. Write it to a dead local instead.
                dockPage.replaceInstruction(discoveryLayout,
                    "iget-object v2, p0, ${discovery}->H1:Lcom/zing/zalo/zinstant/discovery/DiscoveryZinstantLayout;")
                dockPage.replaceInstruction(discoveryLayout + 3,
                    "invoke-direct {v6, v2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V")
                dockPage.addInstructions(0, """
                    iget-object v0, p0, Ltfw;->e:Landroid/os/Bundle;
                    invoke-static {p0, v0}, $FOLD->configureFoldDiscovery(Ljava/lang/Object;Landroid/os/Bundle;)V
                """.trimIndent())
            }
        }

        val tabClick = mutableClassDefBy("Lco1;").methods.single { it.name == "onClick" }
        val tabBody = checkNotNull(tabClick.implementation).instructions
        val tabCast = tabBody.indices.single { index ->
            val instruction = tabBody[index]
            instruction.opcode == Opcode.CHECK_CAST &&
                (instruction as? ReferenceInstruction)?.reference.toString() ==
                    "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;"
        }
        val tabRegister = (tabBody[tabCast] as OneRegisterInstruction).registerA
        check(tabRegister == 14)
        val dockSwitches = (tabCast + 1 until tabBody.size).filter { index ->
            (tabBody[index] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/zing/v4/view/ViewPager;->setCurrentItem(IZ)V"
        }
        check(dockSwitches.size == 2)
        for (index in dockSwitches) {
            val call = tabBody[index] as FiveRegisterInstruction
            tabClick.replaceInstruction(index,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, $FOLD->switchDockPage(Landroid/view/View;IZ)V")
        }
        tabClick.addInstructionsWithLabels(tabCast + 1, """
            invoke-static {v14, v7}, $FOLD->onMainTabClick(Landroid/view/View;I)Z
            move-result v0
            if-eqz v0, :native_tab
            return-void
        """, ExternalLabel("native_tab", tabBody[tabCast + 1]))
        val photoPreview = mutableClassDefBy("Lcom/zing/zalo/ui/picker/landingpage/LandingPageView;")
            .methods.single { it.name == "o5" && it.returnType == "Landroid/view/View;" }
        val previewBody = checkNotNull(photoPreview.implementation).instructions.toList()
        val previewReturn = previewBody.indices.single { previewBody[it].opcode == Opcode.RETURN_OBJECT }
        val previewRoot = (previewBody[previewReturn] as OneRegisterInstruction).registerA
        photoPreview.addInstructions(previewReturn, """
            invoke-static/range {v$previewRoot .. v$previewRoot}, $FOLD->watchFullScreenPhotoEditor(Landroid/view/View;)V
        """)
        val measurePhotoPreview = mutableClassDefBy("Lcom/zing/zalo/ui/widget/layout/FixUsableHeightFrameLayout;")
            .methods.single { it.name == "onMeasure" && it.parameterTypes == listOf("I", "I") && it.returnType == "V" }
        check(measurePhotoPreview.implementation!!.registerCount == 13)
        val nativeMeasurePhoto = measurePhotoPreview.implementation!!.instructions.first()
        measurePhotoPreview.addInstructionsWithLabels(0, """
            invoke-static {p0}, $FOLD->usePhotoEditorHostBounds(Landroid/view/View;)Z
            move-result v0
            if-eqz v0, :native_measure_photo
            invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V
            return-void
        """.trimIndent(), ExternalLabel("native_measure_photo", nativeMeasurePhoto))
        val openPickerPreview = mutableClassDefBy(pickerClass).methods.single {
            it.name == "i7" && it.parameterTypes == listOf("Z") && it.returnType == "V"
        }
        val previewOpenBody = checkNotNull(openPickerPreview.implementation).instructions.toList()
        val previewTag = previewOpenBody.indices.single {
            ((previewOpenBody[it] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "LANDING_PAGE_VIEW_TAG"
        }
        check(openPickerPreview.implementation!!.registerCount == 11)
        check((previewOpenBody[previewTag - 2] as ReferenceInstruction).reference.toString() ==
            "La1l;->quick_picker_fragment:I")
        check((previewOpenBody[previewTag - 2] as OneRegisterInstruction).registerA == 2)
        val previewEditor = previewOpenBody[previewTag - 1] as TwoRegisterInstruction
        check(previewEditor.registerA == 3 && previewEditor.registerB == 9)
        check((previewOpenBody[previewTag] as OneRegisterInstruction).registerA == 6)
        openPickerPreview.addInstructions(previewTag, """
            iget-object v6, v9, $pickerClass->r1:Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;
            invoke-static {v6, v2, v3, v9}, $FOLD->photoEditorContainer(Landroid/view/View;ILjava/lang/Object;Ljava/lang/Object;)I
            move-result v2
        """)
        val childHostLookup = mutableClassDefBy("Lt3t;").methods.single {
            it.name == "findViewById" && it.parameterTypes == listOf("I") &&
                it.returnType == "Landroid/view/View;"
        }
        val childLookupBody = checkNotNull(childHostLookup.implementation).instructions.toList()
        val viewRootRead = childLookupBody.indices.single {
            (childLookupBody[it] as? ReferenceInstruction)?.reference.toString() == "Ltfw;->x:Landroid/view/View;"
        }
        val childFindCallIndex = viewRootRead + 2
        val childFindCall = childLookupBody[childFindCallIndex] as FiveRegisterInstruction
        check((childFindCall as ReferenceInstruction).reference.toString() ==
            "Landroid/view/View;->findViewById(I)Landroid/view/View;")
        childHostLookup.replaceInstruction(childFindCallIndex,
            "invoke-static {v${childFindCall.registerC}, v${childFindCall.registerD}}, $FOLD->findOverlayOrChildView(Landroid/view/View;I)Landroid/view/View;")

        val mediaLayout = mutableClassDefBy("Lcom/zing/zalo/ui/picker/mediapicker/MediaPickerView;")
            .methods.single { it.name == "o5" && it.returnType == "Landroid/view/View;" }
        val mediaBody = checkNotNull(mediaLayout.implementation).instructions
        val mediaIndex = mediaBody.indices.single { index ->
            (mediaBody[index] as? ReferenceInstruction)?.reference.toString() ==
                "Landroidx/recyclerview/widget/RecyclerView;->setLayoutManager(Landroidx/recyclerview/widget/k;)V"
        }
        val mediaCall = mediaBody[mediaIndex] as FiveRegisterInstruction
        mediaLayout.addInstructions(mediaIndex + 1, """
            invoke-static {v12, v${mediaCall.registerC}, v${mediaCall.registerD}}, $FOLD->configureMediaGrid(Ljava/lang/Object;Landroid/view/View;Ljava/lang/Object;)V
        """)
        val privacyClass = "Lcom/zing/zalo/ui/settings/SettingPrivateV2View;"
        val privacyHook = "$FOLD->openProfilePrivacy(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;I)Z"
        val ownProfile = mutableClassDefBy("Lcom/zing/zalo/social/presentation/profile/own_profile/MyProfileView;")
            .methods.single { it.name == "a2" && it.parameterTypes == listOf("I") && it.returnType == "V" }
        val profileBody = checkNotNull(ownProfile.implementation).instructions.toList()
        val profilePrivacy = profileBody.indices.single {
            profileBody[it].opcode == Opcode.CONST_CLASS &&
                (profileBody[it] as? ReferenceInstruction)?.reference.toString() == privacyClass
        }
        val profileNavigation = profilePrivacy + 5
        check((profileBody[profileNavigation] as? ReferenceInstruction)?.reference.toString() ==
            "Lcom/zing/zalo/zview/b;->S0(Ljava/lang/Class;Landroid/os/Bundle;IZ)V")
        check((profileBody[profilePrivacy - 2] as? ReferenceInstruction)?.reference.toString() ==
            "Ltfw;->W4()Lcom/zing/zalo/zview/b;")
        ownProfile.addInstructionsWithLabels(profileNavigation, """
            invoke-static {v3, v7, v1, v0}, $privacyHook
            move-result v2
            if-eqz v2, :native_privacy
            return-void
        """, ExternalLabel("native_privacy", profileBody[profileNavigation]))
        ownProfile.addInstructions(profilePrivacy - 2, "move-object v3, v6")
        val accountClass = "Lcom/zing/zalo/ui/settings/SettingAccountAndSecurityV2View;"
        val profileAccount = profileBody.indices.single {
            (profileBody[it] as? ReferenceInstruction)?.reference.toString() == accountClass
        }
        val profileAccountCall = profileBody[profileAccount + 1]
        check((profileAccountCall as? ReferenceInstruction)?.reference.toString() ==
            "Lcom/zing/zalo/zview/b;->S0(Ljava/lang/Class;Landroid/os/Bundle;IZ)V")
        ownProfile.addInstructionsWithLabels(profileAccount - 2, """
            const-class v7, $accountClass
            invoke-static {v6, v7, v1, v0}, $privacyHook
            move-result v2
            if-eqz v2, :native_account
            return-void
        """, ExternalLabel("native_account", profileBody[profileAccount - 2]))

        val personalAction = mutableClassDefBy("Ltei;").methods.single { it.name == "N" && it.returnType == "V" }
        val personalBody = checkNotNull(personalAction.implementation).instructions.toList()
        check(personalBody.take(10).any {
            it.opcode == Opcode.MOVE_OBJECT_FROM16 &&
                (it as TwoRegisterInstruction).registerA == 1
        })
        val personalPrivacy = personalBody.indices.single {
            personalBody[it].opcode == Opcode.CONST_CLASS &&
                (personalBody[it] as? ReferenceInstruction)?.reference.toString() == privacyClass
        }
        check(personalBody[personalPrivacy - 1].opcode == Opcode.IF_EQZ)
        val personalNavigation = personalBody[personalPrivacy - 2]
        check((personalNavigation as? ReferenceInstruction)?.reference.toString() == "Ltfw;->l:Lryc;")
        val ownerReg = (personalNavigation as TwoRegisterInstruction).registerB
        val privacyNativeCall = personalBody[personalPrivacy + 1] as FiveRegisterInstruction
        val privacyBundleReg = privacyNativeCall.registerE
        val privacyFlagReg = privacyNativeCall.registerF
        personalAction.addInstructionsWithLabels(personalPrivacy - 2, """
            const-class v8, $privacyClass
            invoke-static {v$ownerReg, v8, v$privacyBundleReg, v$privacyFlagReg}, $privacyHook
            move-result v8
            if-eqz v8, :native_personal_privacy
            return-void
        """, ExternalLabel("native_personal_privacy", personalNavigation))

        val documentsBody = checkNotNull(personalAction.implementation).instructions.toList()
        val documentsCall = documentsBody.indices.single {
            (documentsBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lcs20;->i(Lryc;Landroid/os/Bundle;Lcom/zing/zalo/control/ContactProfile;)V"
        }
        check(documentsBody[documentsCall + 1].opcode == Opcode.GOTO)
        val bundleReg = (documentsBody[documentsCall] as FiveRegisterInstruction).registerD
        personalAction.addInstructionsWithLabels(documentsCall, """
            iget-object v8, v1, Ltei;->c:Ljava/lang/Object;
            invoke-static {v8, v$bundleReg}, $FOLD->openPersonalDocuments(Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v8
            if-nez v8, :documents_handled
        """.trimIndent(), ExternalLabel("documents_handled", documentsBody[documentsCall + 1]))

        val businessCall = documentsBody.indices.single {
            (documentsBody[it] as? ReferenceInstruction)?.reference.toString() == "Lrgy;->D(Lryc;)V"
        }
        check(documentsBody[businessCall + 1].opcode == Opcode.GOTO_16)
        // The other zBusiness branch already targets this native view.
        check(businessCall < documentsCall)
        personalAction.addInstructionsWithLabels(businessCall, """
            iget-object v8, v1, Ltei;->c:Ljava/lang/Object;
            const-class v9, Lcom/zing/zalo/business_account/business_tools/BusinessToolsView;
            invoke-static {v8, v9}, $FOLD->openPersonalBusiness(Ljava/lang/Object;Ljava/lang/Class;)Z
            move-result v8
            if-nez v8, :business_handled
        """.trimIndent(), ExternalLabel("business_handled", documentsBody[businessCall + 1]))

        val qrWalletClass = "Lcom/zing/zalo/ui/zviews/QRCodeViewerView;"
        for (destination in listOf(accountClass, qrWalletClass)) {
            val body = checkNotNull(personalAction.implementation).instructions.toList()
            val call = body.indices.single {
                body[it].opcode == Opcode.CONST_CLASS &&
                    (body[it] as? ReferenceInstruction)?.reference.toString() == destination
            } + 1
            val nativeCall = body[call] as FiveRegisterInstruction
            check((nativeCall as ReferenceInstruction).reference.toString() ==
                "Lryc;->t(Ljava/lang/Class;Landroid/os/Bundle;I)V" &&
                body[call + 1].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16))
            val destinationRegister = nativeCall.registerD
            val argumentsRegister = nativeCall.registerE
            personalAction.addInstructionsWithLabels(call, """
                iget-object v8, v1, Ltei;->c:Ljava/lang/Object;
                invoke-static {v8, v$destinationRegister, v$argumentsRegister}, $FOLD->openPersonalDestination(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;)Z
                move-result v8
                if-nez v8, :personal_destination_handled
            """.trimIndent(), ExternalLabel("personal_destination_handled", body[call + 1]))
        }

        val miniAppLaunch = mutableClassDefBy("Livg;").methods.single {
            it.name == "a" && it.returnType == "V" && it.parameterTypes == listOf("Lryc;", "Lj6b;")
        }
        val miniAppBody = checkNotNull(miniAppLaunch.implementation).instructions.toList()
        check(miniAppLaunch.implementation!!.registerCount == 14)
        val miniAppWindow = miniAppBody.indices.single {
            miniAppBody[it].opcode == Opcode.SGET_OBJECT &&
                (miniAppBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/zing/zalo/ui/WebViewMPActivity;->Companion:Lzet;"
        }
        val openedInMain = miniAppBody.indices.last {
            it > miniAppWindow && miniAppBody[it].opcode == Opcode.SGET_OBJECT &&
                (miniAppBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lhuo;->OPEN_IN_MAIN_TASK:Lhuo;"
        }
        check(miniAppBody[openedInMain - 1].opcode == Opcode.IF_EQZ &&
            (miniAppBody[openedInMain - 1] as OneRegisterInstruction).registerA == 13)
        miniAppLaunch.addInstructionsWithLabels(miniAppWindow, """
            invoke-static {p0, v1, v6}, $FOLD->openPersonalStyleMiniApp(Ljava/lang/Object;Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v0
            if-nez v0, :mini_app_in_fold
        """.trimIndent(), ExternalLabel("mini_app_in_fold", miniAppBody[openedInMain - 1]))

        val closeMiniAppWindow = mutableClassDefBy("Lcom/zing/zalo/ui/zviews/MPWebView;").methods.single {
            it.name == "Y8" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val nativeMiniAppClose = checkNotNull(closeMiniAppWindow.implementation).instructions.first()
        closeMiniAppWindow.addInstructionsWithLabels(0, """
            invoke-static {p0}, $FOLD->closeEmbeddedStyleMiniApp(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native_mini_app_close
            return-void
        """.trimIndent(), ExternalLabel("native_mini_app_close", nativeMiniAppClose))

        val infoDispatch = mutableClassDefBy("Lkf1;").methods.single {
            it.name == "O" && it.parameterTypes.map(CharSequence::toString) == listOf("Lm44;")
        }
        infoDispatch.addInstructions(0, """
            invoke-static {p0, p1}, $FOLD->traceInfoDispatch(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        // Group ChatInfo option handler (mf1.O) is deliberately left untouched. The old hook routed
        // untraced presenters and option type 11/13 to kf1.O; in 26.12.01 the native special branches
        // are types 1 and 13, and kf1.O only switches on 1..9, so routing type 13 there dropped the
        // group album/files/link rows: tapping "Ảnh/Video" in Thông tin nhóm did nothing.

        val chatChildNavigation = mutableClassDefBy("Lcom/zing/zalo/ui/chat/ChatView;").methods.single {
            it.name == "ye" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("I", "I", "Landroid/os/Bundle;", "Ljava/lang/Class;")
        }
        val chatChildStart = checkNotNull(chatChildNavigation.implementation).instructions.first()
        check(chatChildNavigation.implementation!!.registerCount == 12)
        chatChildNavigation.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p4}, $FOLD->openChatNotificationSettings(Ljava/lang/Object;IILandroid/os/Bundle;Ljava/lang/Class;)Z
            move-result v0
            if-eqz v0, :native_chat_child
            return-void
        """.trimIndent(), ExternalLabel("native_chat_child", chatChildStart))

        val chatDialogClass = "Lcom/zing/zalo/ui/chat/dialog/ChatDialogView;"
        val chatDialog = mutableClassDefBy(chatDialogClass).methods.single {
            it.name == "g6" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        val dialogBody = checkNotNull(chatDialog.implementation).instructions.toList()
        val deleteAndRecallConfirmations = mapOf(
            "${chatDialogClass}->u6(Ljava/lang/Object;)Lw2h;" to "deleteForMeImmediately",
            "${chatDialogClass}->w6(Ljava/lang/Object;)Lw2h;" to "deleteForMeImmediately",
            "${chatDialogClass}->B6(Ljava/lang/Object;)Lw2h;" to "deleteForMeImmediately",
            "${chatDialogClass}->s6(Ljava/lang/Object;)Ltx;" to "deleteForMeImmediately",
            "${chatDialogClass}->t6(Ljava/lang/Object;)Ltx;" to "deleteForMeImmediately",
            "${chatDialogClass}->p6(Ljava/lang/Object;)Lw2h;" to "deleteForMeImmediately",
            "${chatDialogClass}->v6(Ljava/lang/Object;)Lw2h;" to "deleteForMeImmediately",
            "${chatDialogClass}->x6(Ljava/lang/Object;)Lw2h;" to "recallImmediately",
        )
        val confirmationCalls = dialogBody.indices.filter {
            (dialogBody[it] as? ReferenceInstruction)?.reference.toString() in deleteAndRecallConfirmations.keys
        }
        check(confirmationCalls.size == deleteAndRecallConfirmations.size)
        for (index in confirmationCalls.asReversed()) {
            val call = dialogBody[index] as FiveRegisterInstruction
            val handlerMethod = deleteAndRecallConfirmations.getValue((call as ReferenceInstruction).reference.toString())
            val originalNull = dialogBody[index - 2]
            check(originalNull.opcode == Opcode.CONST_4 &&
                (originalNull as OneRegisterInstruction).registerA == 6 &&
                (originalNull as NarrowLiteralInstruction).narrowLiteral == 0)
            // The stock dialog also reads v6 as a null reference in its exception handlers.
            chatDialog.addInstructions(index, "const/4 v6, 0x0")
            val restoreDialogNull = checkNotNull(chatDialog.implementation).instructions[index]
            chatDialog.addInstructionsWithLabels(index, """
                invoke-static {v${call.registerC}, v${call.registerD}}, Lapp/template/extension/zalo/messages/ThanosEffect;->$handlerMethod(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v6
                if-eqz v6, :restore_dialog_null
                const/4 v6, 0x0
                return-object v6
            """.trimIndent(), ExternalLabel("restore_dialog_null", restoreDialogNull))
        }

        val chatPresenter = mutableClassDefBy("Lrd4;")
        val deleteMessages = chatPresenter.methods.single {
            it.name == "T4" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Object;", "Z", "Z")
        }
        deleteMessages.addInstructions(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/ThanosEffect;->captureDeletedMessages(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        val deleteMultiMessages = chatPresenter.methods.single {
            it.name == "U4" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/util/List;", "Z")
        }
        deleteMultiMessages.addInstructions(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/ThanosEffect;->captureDeletedMessages(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        val recallMessage = chatPresenter.methods.single {
            it.name == "Y7" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lh04;")
        }
        recallMessage.addInstructions(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/ThanosEffect;->captureRecalledMessages(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        val recallMultiMessages = chatPresenter.methods.single {
            it.name == "fa" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/util/List;")
        }
        recallMultiMessages.addInstructions(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/ThanosEffect;->captureRecalledMessages(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        val deleteSnackbar = chatPresenter.methods.single {
            it.name == "U9" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z")
        }
        val snackbarBody = checkNotNull(deleteSnackbar.implementation)
        check(snackbarBody.registerCount == 7)
        val showSnackbar = snackbarBody.instructions.elementAt(3)
        check(showSnackbar.opcode == Opcode.IF_EQZ && (showSnackbar as OneRegisterInstruction).registerA == 6)
        // Use Zalo's existing dismiss path for the delete-only snackbar.
        deleteSnackbar.addInstructions(0, "const/4 p2, 0x0")

        val globalSearch = mutableClassDefBy("Ljp20;").methods.single {
            it.name == "f" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lcom/zing/zalo/zview/b;", "Landroid/os/Bundle;")
        }
        val searchInstructions = checkNotNull(globalSearch.implementation).instructions.toList()
        val searchDestination = searchInstructions.indices.single {
            searchInstructions[it].opcode == Opcode.CONST_CLASS &&
                (searchInstructions[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/zing/zalo/globalsearch/view/GlobalSearchViewV3;"
        }
        val searchNavigation = searchInstructions.indices.first { it > searchDestination &&
            (searchInstructions[it] as? ReferenceInstruction)?.reference.toString() ==
            "Lcom/zing/zalo/zview/b;->R0(Ljava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)V"
        }
        check(globalSearch.implementation!!.registerCount == 10)
        globalSearch.addInstructionsWithLabels(searchNavigation, """
            invoke-static {v2, p1}, $FOLD->openGlobalSearchInList(Ljava/lang/Class;Landroid/os/Bundle;)Z
            move-result v0
            if-eqz v0, :native_global_search
            return-void
        """.trimIndent(), ExternalLabel("native_global_search", searchInstructions[searchNavigation]))

        val navigation = mutableClassDefBy("Lcom/zing/zalo/zview/b;")
        val showInContainer = navigation.methods.single {
            it.name == "L0" && it.returnType == "Ltfw;" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("I", "Ljava/lang/Class;", "Landroid/os/Bundle;", "I", "Ljava/lang/String;", "I", "Z")
        }
        val nativeContainerShow = checkNotNull(showInContainer.implementation).instructions.first()
        showInContainer.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p7}, $FOLD->openChatProfileCard(Ljava/lang/Object;ILjava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :native_show_in_container
            check-cast v0, Ltfw;
            return-object v0
        """.trimIndent(), ExternalLabel("native_show_in_container", nativeContainerShow))

        val showScreen = navigation.methods.single {
            it.name == "R0" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Class;", "Landroid/os/Bundle;", "I", "Ljava/lang/String;", "I", "Z")
        }
        check(showScreen.implementation!!.registerCount == 16)
        val originalShow = showScreen.implementation!!.instructions.first()
        showScreen.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2, p3, p5}, $FOLD->openPersonalTool(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;II)Z
            move-result v0
            if-nez v0, :fold_show_complete
            invoke-static {p0, p1, p2, p3, p5}, $FOLD->openStrangerInbox(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;II)Z
            move-result v0
            if-nez v0, :fold_show_complete
            invoke-static {p1, p2, p3, p5}, $FOLD->routeSearchChat(Ljava/lang/Class;Landroid/os/Bundle;II)Z
            move-result v0
            if-nez v0, :fold_show_complete
            invoke-static/range {p0 .. p6}, $FOLD->routeChatScreenToFullScreen(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)Z
            move-result v0
            if-eqz v0, :native_show_screen
            :fold_show_complete
            return-void
        """.trimIndent(), ExternalLabel("native_show_screen", originalShow))

        val strangerRowClick = mutableClassDefBy("Lsnp;").methods.single {
            it.name == "e" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroidx/recyclerview/widget/RecyclerView;", "I", "Landroid/view/View;")
        }
        val strangerClickCode = checkNotNull(strangerRowClick.implementation).instructions.toList()
        check(strangerRowClick.implementation!!.registerCount == 5)
        val strangerHost = strangerClickCode.indices.single {
            (strangerClickCode[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/zing/zalo/ui/zviews/BaseZaloView;->D1:Lcom/zing/zalo/ui/zviews/BaseZaloView;"
        }
        val strangerHostRead = strangerClickCode[strangerHost] as TwoRegisterInstruction
        check(strangerHostRead.registerA == 1 && strangerHostRead.registerB == 1)
        val strangerLaunch = strangerClickCode.indices.single {
            (strangerClickCode[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lryc;->t(Ljava/lang/Class;Landroid/os/Bundle;I)V"
        }
        val strangerLaunchCall = strangerClickCode[strangerLaunch] as FiveRegisterInstruction
        check(strangerLaunchCall.registerE == 2 && strangerClickCode[strangerLaunch + 1].opcode == Opcode.RETURN_VOID)
        strangerRowClick.addInstructionsWithLabels(strangerHost, """
            invoke-static {v1, v2}, $FOLD->openChatFromStrangerInbox(Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v0
            if-nez v0, :stranger_chat_opened
        """.trimIndent(), ExternalLabel("stranger_chat_opened", strangerClickCode[strangerLaunch + 1]))

        val searchResult = mutableClassDefBy("Lhtb;").methods.single {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;", "Z")
        }
        val resultBody = checkNotNull(searchResult.implementation).instructions.toList()
        check(searchResult.implementation!!.registerCount == 8)
        val resultNavigation = resultBody.indices.single {
            (resultBody[it] as? ReferenceInstruction)?.reference.toString() == "Ltfw;->l:Lryc;"
        }
        check((resultBody[resultNavigation - 1] as? ReferenceInstruction)?.reference.toString() ==
            "Lhtb;->a:Lcom/zing/zalo/ui/zviews/BaseZaloView;")
        searchResult.addInstructionsWithLabels(resultNavigation, """
            invoke-static {v5, v6}, $FOLD->openChatFromGlobalSearch(Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v0
            if-eqz v0, :native_search_result
            return-void
        """.trimIndent(), ExternalLabel("native_search_result", resultBody[resultNavigation]))

        val menuClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;"
        val menuLayout = mutableClassDefBy(menuClass).methods.single {
            it.name == "e7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val menuLayoutBody = checkNotNull(menuLayout.implementation).instructions
        val previewPosition = menuLayoutBody.indices.single {
            (menuLayoutBody[it] as? ReferenceInstruction)?.reference.toString() == "${menuClass}->P6(${menuClass}Z)V"
        }
        menuLayout.addInstructions(previewPosition,
            "invoke-static {p0}, $FOLD->fitConversationContextMenuPreview(Ljava/lang/Object;)V")

        bakeStringStub(FOLD, "installedMarker", "installed")
        attachZenSettings("attachProSetting")
    }
}
