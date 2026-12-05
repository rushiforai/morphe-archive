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
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.11.01")),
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
                    it.parameterTypes.map(CharSequence::toString) == listOf("Lpup;", "Z")
            }
        val rowBackgroundBody = checkNotNull(rowBackground.implementation).instructions.toList()
        check(rowBackground.implementation!!.registerCount == 8 &&
            rowBackgroundBody[1].opcode == Opcode.IF_EQZ &&
            (rowBackgroundBody[2] as? ReferenceInstruction)?.reference.toString() == "Ljkk;->bg_list_item_pinned:I" &&
            (rowBackgroundBody[4] as? ReferenceInstruction)?.reference.toString() == "Lvkk;->stencils_contact_bg_2:I")
        rowBackground.addInstructionsWithLabels(1, """
            if-eqz p2, :native_row_background
            invoke-virtual {p1}, Lpup;->e()Ljava/lang/String;
            move-result-object v0
            invoke-static {p0, v0}, $FOLD->useStandardDocumentsBackground(Landroid/view/View;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :native_row_background
            const/4 p2, 0x0
        """.trimIndent(), ExternalLabel("native_row_background", rowBackgroundBody[1]))

        val messageMenuType = "Lcom/zing/zalo/ui/chat/contextmenu/MessageContextMenuView;"
        val messageMenu = mutableClassDefBy(messageMenuType).methods.single {
            it.name == "r6" && it.returnType == "Landroid/view/View;" &&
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
            it.name == "n5" && it.returnType == "Landroid/view/View;" &&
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
            it.name == "M7" && it.returnType == "V" &&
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
            it.name == "n5" && it.returnType == "Landroid/view/View;"
        }
        val chatBody = checkNotNull(chatLayout.implementation).instructions.toList()
        val chatReturn = chatBody.indices.single { chatBody[it].opcode == Opcode.RETURN_OBJECT }
        val chatRoot = (chatBody[chatReturn] as OneRegisterInstruction).registerA
        check(chatRoot == 0)
        chatLayout.addInstructions(chatReturn, """
            move-object/from16 v1, p0
            iget-object v2, v1, Lvrv;->e:Landroid/os/Bundle;
            invoke-static {v1, v0, v2}, $FOLD->watchChatForUnfold(Ljava/lang/Object;Landroid/view/View;Landroid/os/Bundle;)V
        """)
        val pickerClass = "Lcom/zing/zalo/ui/picker/QuickPickerView;"
        val pickerHeader = mutableClassDefBy(pickerClass).methods.single {
            it.name == "B5" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        pickerHeader.addInstructions(0, """
            invoke-static {p0}, $FOLD->fitExpandedPickerHeader(Ljava/lang/Object;)V
        """.trimIndent())
        val pickerRelease = mutableClassDefBy(pickerClass).methods.single {
            it.name == "T0" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(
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
            (releaseBody[it] as? ReferenceInstruction)?.reference.toString() == "$pickerClass->o7()V"
        }
        check((releaseBody[closeCall - 2] as NarrowLiteralInstruction).narrowLiteral == 8)
        pickerRelease.addInstructionsWithLabels(positionRead + 2, """
            invoke-static {p0, p2, v3}, $FOLD->shouldCloseExpandedPhotoPicker(Ljava/lang/Object;Landroid/view/MotionEvent;F)Z
            move-result v4
            if-eqz v4, :native_picker_release
            const/4 v1, 0x0
            goto/16 :close_expanded_picker
        """.trimIndent(), ExternalLabel("native_picker_release", nativeRelease),
            ExternalLabel("close_expanded_picker", releaseBody[closeCall - 2]))
        val pickerClose = mutableClassDefBy(pickerClass).methods.single {
            it.name == "o7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val pickerCloseBody = checkNotNull(pickerClose.implementation).instructions
        val pickerCloseCall = pickerCloseBody.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() ==
                "Lff2;->m(Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;Landroid/view/View;FILandroid/animation/AnimatorListenerAdapter;)V"
        }
        check(pickerCloseCall >= 0)
        pickerClose.addInstructionsWithLabels(pickerCloseCall, """
            invoke-static {v2, v0, v3, v1, v4}, $FOLD->settleFoldPhotoPicker(Landroid/view/View;Landroid/view/View;FILandroid/animation/AnimatorListenerAdapter;)Z
            move-result v5
            if-eqz v5, :native_picker_close
            return-void
        """.trimIndent(), ExternalLabel("native_picker_close", pickerCloseBody[pickerCloseCall]))
        for (name in listOf("q7", "r7")) {
            val settle = mutableClassDefBy(pickerClass).methods.single {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            val body = checkNotNull(settle.implementation).instructions
            val call = body.indices.single {
                (body[it] as? ReferenceInstruction)?.reference.toString() ==
                    "Lff2;->g(Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;JLandroid/view/View;FIFLandroid/animation/AnimatorListenerAdapter;)V"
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
            it.name == "v7" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        for (method in listOf(compose, picker)) {
            val body = checkNotNull(method.implementation).instructions
            val callIndex = body.indices.single { index ->
                val instruction = body[index]
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference.toString() == "$pickerClass->p6()I"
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
        val contactLayout = contacts.methods.single { it.name == "n5" && it.returnType == "Landroid/view/View;" }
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
        val contactClick = contacts.methods.single { it.name == "f7" && it.returnType == "V" }
        val clickBody = checkNotNull(contactClick.implementation).instructions
        val clickIndex = clickBody.indices.single {
            (clickBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Ldoc;->t(Ljava/lang/Class;Landroid/os/Bundle;I)V"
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
            it.name == "n5" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
        }
        val settingsBody = checkNotNull(settingsLayout.implementation).instructions.toList()
        val settingsReturn = settingsBody.indices.first { settingsBody[it].opcode == Opcode.RETURN_OBJECT }
        check((settingsBody[settingsReturn] as OneRegisterInstruction).registerA == 9)
        val rootLookup = settingsReturn - 4
        check((settingsBody[rootLookup] as? ReferenceInstruction)?.reference.toString() ==
            "${settingsBase}->J1:Lmk1;")
        // Preserve the owner before the native method replaces p0 with its detached root.
        settingsLayout.addInstructions(settingsReturn, """
            invoke-static {v0, v9}, $FOLD->wrapSettingsRoot(Ljava/lang/Object;Landroid/view/View;)Landroid/view/View;
            move-result-object v9
        """.trimIndent())
        settingsLayout.replaceInstruction(rootLookup, "move-object v0, p0")
        settingsLayout.addInstructions(rootLookup + 1, "iget-object v9, v9, ${settingsBase}->J1:Lmk1;")
        val settingsClick = settings.methods.single { it.name == "c7" && it.returnType == "V" }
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
                "Lvrv;->V4()Lcom/zing/zalo/zview/b;")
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
            it.name == "w5" && it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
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
                it.name == "n5" && it.returnType == "Landroid/view/View;" &&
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
                iget-object v1, v0, Lvrv;->e:Landroid/os/Bundle;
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
                    iget-object v0, p0, Lvrv;->e:Landroid/os/Bundle;
                    invoke-static {p0, v0}, $FOLD->configureFoldDiscovery(Ljava/lang/Object;Landroid/os/Bundle;)V
                """.trimIndent())
            }
        }

        val tabClick = mutableClassDefBy("Luk1;").methods.single { it.name == "onClick" }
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
            .methods.single { it.name == "n5" && it.returnType == "Landroid/view/View;" }
        val previewBody = checkNotNull(photoPreview.implementation).instructions.toList()
        val previewReturn = previewBody.indices.single { previewBody[it].opcode == Opcode.RETURN_OBJECT }
        val previewRoot = (previewBody[previewReturn] as OneRegisterInstruction).registerA
        photoPreview.addInstructions(previewReturn, """
            invoke-static/range {v$previewRoot .. v$previewRoot}, $FOLD->watchFullScreenPhotoEditor(Landroid/view/View;)V
        """)
        val openPickerPreview = mutableClassDefBy(pickerClass).methods.single {
            it.name == "h7" && it.parameterTypes == listOf("Z") && it.returnType == "V"
        }
        val openPreviewBody = checkNotNull(openPickerPreview.implementation).instructions.toList()
        check(openPickerPreview.implementation!!.registerCount == 11)
        val previewTagIndex = openPreviewBody.indices.single {
            ((openPreviewBody[it] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "LANDING_PAGE_VIEW_TAG"
        }
        check((openPreviewBody[previewTagIndex - 2] as ReferenceInstruction).reference.toString() ==
            "Lglk;->quick_picker_fragment:I")
        check((openPreviewBody[previewTagIndex - 2] as OneRegisterInstruction).registerA == 2)
        check((openPreviewBody[previewTagIndex - 1] as ReferenceInstruction).reference.toString() ==
            "$pickerClass->m2:Lcom/zing/zalo/ui/picker/landingpage/LandingPageView;")
        val editorRead = openPreviewBody[previewTagIndex - 1] as TwoRegisterInstruction
        check(editorRead.registerA == 3 && editorRead.registerB == 9)
        check((openPreviewBody[previewTagIndex] as OneRegisterInstruction).registerA == 6)
        openPickerPreview.addInstructions(previewTagIndex, """
            iget-object v6, v9, $pickerClass->r1:Lcom/zing/zalo/ui/widget/TouchInterceptionFrameLayout;
            invoke-static {v6, v2, v3}, $FOLD->photoEditorContainer(Landroid/view/View;ILjava/lang/Object;)I
            move-result v2
        """)

        val mediaLayout = mutableClassDefBy("Lcom/zing/zalo/ui/picker/mediapicker/MediaPickerView;")
            .methods.single { it.name == "n5" && it.returnType == "Landroid/view/View;" }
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
            .methods.single { it.name == "Y1" && it.parameterTypes == listOf("I") && it.returnType == "V" }
        val profileBody = checkNotNull(ownProfile.implementation).instructions.toList()
        val profilePrivacy = profileBody.indices.single {
            profileBody[it].opcode == Opcode.CONST_CLASS &&
                (profileBody[it] as? ReferenceInstruction)?.reference.toString() == privacyClass
        }
        val profileNavigation = profilePrivacy + 5
        check((profileBody[profileNavigation] as? ReferenceInstruction)?.reference.toString() ==
            "Lcom/zing/zalo/zview/b;->S0(Ljava/lang/Class;Landroid/os/Bundle;IZ)V")
        check((profileBody[profilePrivacy - 2] as? ReferenceInstruction)?.reference.toString() ==
            "Lvrv;->V4()Lcom/zing/zalo/zview/b;")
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

        val personalAction = mutableClassDefBy("Lf0i;").methods.single { it.name == "d0" && it.returnType == "V" }
        val personalBody = checkNotNull(personalAction.implementation).instructions.toList()
        val personalPrivacy = personalBody.indices.single {
            personalBody[it].opcode == Opcode.CONST_CLASS &&
                (personalBody[it] as? ReferenceInstruction)?.reference.toString() == privacyClass
        }
        check(personalBody[personalPrivacy - 1].opcode == Opcode.IF_EQZ)
        val personalNavigation = personalBody[personalPrivacy - 2]
        check((personalNavigation as? ReferenceInstruction)?.reference.toString() == "Lvrv;->l:Ldoc;")
        personalAction.addInstructionsWithLabels(personalPrivacy - 2, """
            const-class v2, $privacyClass
            invoke-static {v5, v2, v4, v3}, $privacyHook
            move-result v0
            if-eqz v0, :native_personal_privacy
            return-void
        """, ExternalLabel("native_personal_privacy", personalNavigation))

        val documentsBody = checkNotNull(personalAction.implementation).instructions.toList()
        val documentsCall = documentsBody.indices.single {
            (documentsBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "La120;->j(Ldoc;Landroid/os/Bundle;Lcom/zing/zalo/control/ContactProfile;)V"
        }
        check(documentsBody[documentsCall + 1].opcode == Opcode.GOTO)
        personalAction.addInstructionsWithLabels(documentsCall, """
            invoke-static {v5, v0}, $FOLD->openPersonalDocuments(Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v4
            if-nez v4, :documents_handled
        """.trimIndent(), ExternalLabel("documents_handled", documentsBody[documentsCall + 1]))

        val businessCall = documentsBody.indices.single {
            (documentsBody[it] as? ReferenceInstruction)?.reference.toString() == "Lfrx;->M(Ldoc;)V"
        }
        check(documentsBody[businessCall + 1].opcode == Opcode.GOTO_16)
        // The other zBusiness branch already targets this native view.
        check(businessCall < documentsCall)
        personalAction.addInstructionsWithLabels(businessCall, """
            const-class v0, Lcom/zing/zalo/business_account/business_tools/BusinessToolsView;
            invoke-static {v5, v0}, $FOLD->openPersonalBusiness(Ljava/lang/Object;Ljava/lang/Class;)Z
            move-result v0
            if-nez v0, :business_handled
        """.trimIndent(), ExternalLabel("business_handled", documentsBody[businessCall + 1]))

        val qrWalletClass = "Lcom/zing/zalo/ui/zviews/QRCodeViewerView;"
        for ((destination, destinationRegister, argumentsRegister) in
            listOf(Triple(accountClass, 2, 4), Triple(qrWalletClass, 4, 2))) {
            val body = checkNotNull(personalAction.implementation).instructions.toList()
            val call = body.indices.single {
                body[it].opcode == Opcode.CONST_CLASS &&
                    (body[it] as? ReferenceInstruction)?.reference.toString() == destination
            } + 1
            val nativeCall = body[call] as FiveRegisterInstruction
            check((nativeCall as ReferenceInstruction).reference.toString() ==
                "Ldoc;->t(Ljava/lang/Class;Landroid/os/Bundle;I)V" &&
                nativeCall.registerD == destinationRegister && nativeCall.registerE == argumentsRegister &&
                body[call + 1].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16))
            personalAction.addInstructionsWithLabels(call, """
                invoke-static {v5, v$destinationRegister, v$argumentsRegister}, $FOLD->openPersonalDestination(Ljava/lang/Object;Ljava/lang/Class;Landroid/os/Bundle;)Z
                move-result v6
                if-nez v6, :personal_destination_handled
            """.trimIndent(), ExternalLabel("personal_destination_handled", body[call + 1]))
        }

        val miniAppLaunch = mutableClassDefBy("Lyfg;").methods.single {
            it.name == "a" && it.returnType == "V" && it.parameterTypes == listOf("Ldoc;", "Lexa;")
        }
        val miniAppBody = checkNotNull(miniAppLaunch.implementation).instructions.toList()
        check(miniAppLaunch.implementation!!.registerCount == 16)
        val miniAppWindow = miniAppBody.indices.single {
            miniAppBody[it].opcode == Opcode.SGET_OBJECT &&
                (miniAppBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lcom/zing/zalo/ui/WebViewMPActivity;->Companion:Lwss;"
        }
        val openedInMain = miniAppBody.indices.last {
            it > miniAppWindow && miniAppBody[it].opcode == Opcode.SGET_OBJECT &&
                (miniAppBody[it] as? ReferenceInstruction)?.reference.toString() ==
                "Lpbo;->OPEN_IN_MAIN_TASK:Lpbo;"
        }
        check(miniAppBody[openedInMain - 1].opcode == Opcode.IF_EQZ &&
            (miniAppBody[openedInMain - 1] as OneRegisterInstruction).registerA == 15)
        miniAppLaunch.addInstructionsWithLabels(miniAppWindow, """
            invoke-static {p0, v1, v6}, $FOLD->openPersonalStyleMiniApp(Ljava/lang/Object;Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v0
            if-nez v0, :mini_app_in_fold
        """.trimIndent(), ExternalLabel("mini_app_in_fold", miniAppBody[openedInMain - 1]))

        val closeMiniAppWindow = mutableClassDefBy("Lcom/zing/zalo/ui/zviews/MPWebView;").methods.single {
            it.name == "S8" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val nativeMiniAppClose = checkNotNull(closeMiniAppWindow.implementation).instructions.first()
        closeMiniAppWindow.addInstructionsWithLabels(0, """
            invoke-static {p0}, $FOLD->closeEmbeddedStyleMiniApp(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native_mini_app_close
            return-void
        """.trimIndent(), ExternalLabel("native_mini_app_close", nativeMiniAppClose))

        val infoDispatch = mutableClassDefBy("Lfc1;").methods.single {
            it.name == "M" && it.parameterTypes.map(CharSequence::toString) == listOf("La04;")
        }
        infoDispatch.addInstructions(0, """
            invoke-static {p0, p1}, $FOLD->traceInfoDispatch(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        val groupInfoDispatch = mutableClassDefBy("Lx04;").methods.single {
            it.name == "M" && it.parameterTypes.map(CharSequence::toString) == listOf("La04;")
        }
        val groupInfoStart = checkNotNull(groupInfoDispatch.implementation).instructions.first()
        check(groupInfoDispatch.implementation!!.registerCount == 6)
        groupInfoDispatch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $FOLD->useDirectGroupInfoDispatch(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native_group_info
            invoke-super {p0, p1}, Lfc1;->M(La04;)V
            return-void
        """.trimIndent(), ExternalLabel("native_group_info", groupInfoStart))

        val chatChildNavigation = mutableClassDefBy("Lcom/zing/zalo/ui/chat/ChatView;").methods.single {
            it.name == "se" && it.parameterTypes.map(CharSequence::toString) ==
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
            it.name == "f6" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        val dialogBody = checkNotNull(chatDialog.implementation).instructions.toList()
        val deleteConfirmations = setOf(
            "${chatDialogClass}->u6(Ljava/lang/Object;)Ling;",
            "${chatDialogClass}->s6(Ljava/lang/Object;)Ling;",
            "${chatDialogClass}->A6(Ljava/lang/Object;)Ling;",
            "${chatDialogClass}->p6(Ljava/lang/Object;)Lww;",
            "${chatDialogClass}->r6(Ljava/lang/Object;)Lww;",
        )
        val confirmationCalls = dialogBody.indices.filter {
            (dialogBody[it] as? ReferenceInstruction)?.reference.toString() in deleteConfirmations
        }
        check(confirmationCalls.size == deleteConfirmations.size)
        for (index in confirmationCalls.asReversed()) {
            val call = dialogBody[index] as FiveRegisterInstruction
            val originalNull = dialogBody[index - 2]
            check(originalNull.opcode == Opcode.CONST_4 &&
                (originalNull as OneRegisterInstruction).registerA == 6 &&
                (originalNull as NarrowLiteralInstruction).narrowLiteral == 0)
            // The stock dialog also reads v6 as a null reference in its exception handlers.
            chatDialog.addInstructions(index, "const/4 v6, 0x0")
            val restoreDialogNull = checkNotNull(chatDialog.implementation).instructions[index]
            chatDialog.addInstructionsWithLabels(index, """
                invoke-static {v${call.registerC}, v${call.registerD}}, Lapp/template/extension/zalo/messages/ThanosEffect;->deleteForMeImmediately(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v6
                if-eqz v6, :restore_dialog_null
                const/4 v6, 0x0
                return-object v6
            """.trimIndent(), ExternalLabel("restore_dialog_null", restoreDialogNull))
        }

        val chatPresenter = mutableClassDefBy("Le94;")
        val deleteMessages = chatPresenter.methods.single {
            it.name == "P4" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Object;", "Z", "Z")
        }
        deleteMessages.addInstructions(0, """
            invoke-static {p0, p1}, Lapp/template/extension/zalo/messages/ThanosEffect;->captureDeletedMessages(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())

        val deleteSnackbar = chatPresenter.methods.single {
            it.name == "L9" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z")
        }
        val snackbarBody = checkNotNull(deleteSnackbar.implementation)
        check(snackbarBody.registerCount == 8)
        val showSnackbar = snackbarBody.instructions.elementAt(4)
        check(showSnackbar.opcode == Opcode.IF_EQZ && (showSnackbar as OneRegisterInstruction).registerA == 7)
        // Use Zalo's existing dismiss path for the delete-only snackbar.
        deleteSnackbar.addInstructions(0, "const/4 p2, 0x0")

        val globalSearch = mutableClassDefBy("Lvy10;").methods.single {
            it.name == "e" && it.parameterTypes.map(CharSequence::toString) ==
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
            it.name == "L0" && it.returnType == "Lvrv;" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("I", "Ljava/lang/Class;", "Landroid/os/Bundle;", "I", "Ljava/lang/String;", "I", "Z")
        }
        val nativeContainerShow = checkNotNull(showInContainer.implementation).instructions.first()
        showInContainer.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p7}, $FOLD->openChatProfileCard(Ljava/lang/Object;ILjava/lang/Class;Landroid/os/Bundle;ILjava/lang/String;IZ)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :native_show_in_container
            check-cast v0, Lvrv;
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
            invoke-static {p1, p2, p3, p5}, $FOLD->routeSearchChat(Ljava/lang/Class;Landroid/os/Bundle;II)Z
            move-result v0
            if-eqz v0, :native_show_screen
            :fold_show_complete
            return-void
        """.trimIndent(), ExternalLabel("native_show_screen", originalShow))

        val searchResult = mutableClassDefBy("Lqjb;").methods.single {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;", "Z")
        }
        val resultBody = checkNotNull(searchResult.implementation).instructions.toList()
        check(searchResult.implementation!!.registerCount == 8)
        val resultNavigation = resultBody.indices.single {
            (resultBody[it] as? ReferenceInstruction)?.reference.toString() == "Lvrv;->l:Ldoc;"
        }
        check((resultBody[resultNavigation - 1] as? ReferenceInstruction)?.reference.toString() ==
            "Lqjb;->a:Lcom/zing/zalo/ui/zviews/BaseZaloView;")
        searchResult.addInstructionsWithLabels(resultNavigation, """
            invoke-static {v5, v6}, $FOLD->openChatFromGlobalSearch(Ljava/lang/Object;Landroid/os/Bundle;)Z
            move-result v0
            if-eqz v0, :native_search_result
            return-void
        """.trimIndent(), ExternalLabel("native_search_result", resultBody[resultNavigation]))

        bakeStringStub(FOLD, "installedMarker", "installed")
        attachZenSettings("attachProSetting")
    }
}
