package app.bin0culars.patches.reddit.layout.postpanel

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.POSTS_READING
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.bin0culars.patches.reddit.shared.ScreenCreateViewFingerprint
import app.bin0culars.patches.reddit.shared.screenCreateViewRegisters
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/PostSidePanelPatch;"
private const val PROFILE_DETAILS_SCREEN_CLASS = "Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;"
private const val COMMENT_COMPOSER_SCREEN_CLASS = "Lcom/reddit/reply/composer/CommentComposerScreen;"

private fun findProfilePresentationGetter(
    presentationName: String,
    presentationReturnType: String,
): Pair<MutableMethod, Reference>? =
    classDefByOrNull(PROFILE_DETAILS_SCREEN_CLASS)
        ?.let(::mutableClassDefBy)
        ?.methods
        ?.firstOrNull { method ->
            method.name == presentationName &&
                method.returnType == presentationReturnType &&
                method.parameterTypes.isEmpty()
        }
        ?.let { getter ->
            getter.implementation?.instructions?.toList()
                ?.takeIf {
                    it.size >= 2 &&
                        it[0].opcode == Opcode.IGET_OBJECT &&
                        it[1].opcode == Opcode.RETURN_OBJECT
                }
                ?.let { (it[0] as? ReferenceInstruction)?.reference }
                ?.let { getter to it }
        }

private fun hookProfileDetailsPresentation(
    pagerClassType: String,
    sheetClass: String,
    modalClass: String,
    presentationName: String,
    presentationReturnType: String,
) {
    val (getter, originalField) = findProfilePresentationGetter(presentationName, presentationReturnType) ?: return
    val profileClass = mutableClassDefBy(PROFILE_DETAILS_SCREEN_CLASS)

    ImmutableMethod(
        PROFILE_DETAILS_SCREEN_CLASS,
        "bin0culars_profilePresentation",
        listOf(ImmutableMethodParameter(PROFILE_DETAILS_SCREEN_CLASS, null, null)),
        presentationReturnType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(5),
    ).toMutable().apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->usePanelIfRequested(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                invoke-static { p0 }, $EXTENSION_CLASS->useSheet(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :dialog
                invoke-static { }, $pagerClassType->bin0culars_postSheet()$sheetClass
                move-result-object v0
                return-object v0
                :dialog
                new-instance v0, $modalClass
                const/4 v1, 0x1
                const/4 v2, 0x0
                const/16 v3, 0x1e
                invoke-direct { v0, v1, v2, v2, v3 }, $modalClass-><init>(ZLkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function2;I)V
                return-object v0
                :original
                iget-object v0, p0, $originalField
                return-object v0
            """,
        )
    }.also(profileClass.methods::add)

    val helperRef =
        "$PROFILE_DETAILS_SCREEN_CLASS->bin0culars_profilePresentation($PROFILE_DETAILS_SCREEN_CLASS)$presentationReturnType"
    getter.replaceInstruction(0, "invoke-static { p0 }, $helperRef")
    getter.addInstruction(1, "move-result-object p0")
}

private fun hookCommentComposerPresentation(
    pagerClassType: String,
    sheetClass: String,
    modalClass: String,
    presentationName: String,
    presentationReturnType: String,
) {
    val method = classDefByOrNull(COMMENT_COMPOSER_SCREEN_CLASS)
        ?.let(::mutableClassDefBy)
        ?.methods
        ?.firstOrNull { method ->
            method.name == presentationName &&
                method.returnType == presentationReturnType &&
                method.parameterTypes.isEmpty() &&
                method.implementation != null
        } ?: return

    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $EXTENSION_CLASS->usePanelOverOpenPanel(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :original
            invoke-static { p0 }, $EXTENSION_CLASS->useSheet(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :dialog
            invoke-static { }, $pagerClassType->bin0culars_postSheet()$sheetClass
            move-result-object v0
            return-object v0
            :dialog
            new-instance v0, $modalClass
            const/4 v1, 0x1
            const/4 v2, 0x0
            const/16 v3, 0x1e
            invoke-direct { v0, v1, v2, v2, v3 }, $modalClass-><init>(ZLkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function2;I)V
            return-object v0
            :original
            nop
        """,
    )
}

private fun hookScreenPushTarget() {
    val pushMatch = ScreenPushFingerprint.instructionMatches[1]
    val vMain = (pushMatch.instruction as FiveRegisterInstruction).registerF
    ScreenPushFingerprint.method.addInstructions(
        pushMatch.index,
        """
            invoke-static { v$vMain }, $EXTENSION_CLASS->pushAsMainScreen(Z)Z
            move-result v$vMain
        """.trimIndent(),
    )
}

@Suppress("unused")
val postSidePanelPatch = patch(
    name = "Post side panel",
    description = "Opens posts in a panel on the right on tablets in landscape, or in a bottom sheet on phones. Each can be turned on or off in Settings → bin0culars mods.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.POSTS)
    dependsOn(binocularsModsSettingsPatch)
    extendWith("extensions/extension.mpe")
    execute {
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "post_side_panel",
                section = BinocularsModsSection.POSTS,
                title = "Post side panel",
                summary = "On wide screens, posts open in a panel on the right and the feed stays visible behind it. Tap the dimmed feed or press Back to close the panel.",
                aiHint = "Open threads in a split-screen drawer beside the feed on tablets",
                default = true,
                group = POSTS_READING,
            ),
        )
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "post_side_panel_width",
                section = BinocularsModsSection.POSTS,
                title = "Panel width",
                summary = "Starting width of the panel, in grid columns. Drag the panel's edge to resize it.",
                aiHint = "How wide the split-screen post drawer starts before you drag it",
                parentKey = "post_side_panel",
                choices = listOf(
                    BinocularsModsChoice("one", "One column"),
                    BinocularsModsChoice("two", "Two columns"),
                ),
                defaultChoice = "one",
                group = POSTS_READING,
            ),
        )
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "post_side_panel_remember_width",
                section = BinocularsModsSection.POSTS,
                title = "Remember dragged width",
                summary = "Open the next post at the width you last dragged the panel to. Turn off to always start at the Panel width above.",
                aiHint = "Keep your custom resized drawer size between threads instead of resetting",
                parentKey = "post_side_panel",
                default = true,
                group = POSTS_READING,
            ),
        )
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "post_side_panel_dim",
                section = BinocularsModsSection.POSTS,
                title = "Feed dimming",
                summary = "How dark the feed behind the panel gets. Light is Reddit's own level.",
                aiHint = "How strongly the background list darkens while reading a thread",
                parentKey = "post_side_panel",
                choices = listOf(
                    BinocularsModsChoice("off", "Off"),
                    BinocularsModsChoice("light", "Light"),
                    BinocularsModsChoice("medium", "Medium"),
                    BinocularsModsChoice("strong", "Strong"),
                ),
                defaultChoice = "medium",
                group = POSTS_READING,
            ),
        )
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "post_bottom_sheet",
                section = BinocularsModsSection.POSTS,
                title = "Post bottom sheet",
                summary = "On phones, posts open in a sheet over the feed. Swipe down at the top of a post, or tap the feed above it, to go back.",
                aiHint = "Pop threads up in a draggable card over the phone feed",
                default = false,
                group = POSTS_READING,
            ),
        )

        val modalClass = ModalPresentationFingerprint.instructionMatches.first().methodReference.definingClass
        val sheetCtor = BottomSheetPresentationFingerprint.instructionMatches.first().methodReference
        val sheetClass = sheetCtor.definingClass
        val sheetCtorRef =
            "${sheetCtor.definingClass}->${sheetCtor.name}(${sheetCtor.parameterTypes.joinToString("")})${sheetCtor.returnType}"
        val pagerClass = PostDetailPagerPresentationFingerprint.classDef

        ImmutableMethod(
            pagerClass.type,
            "bin0culars_postSheet",
            emptyList(),
            sheetClass,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(12),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    new-instance v0, $sheetClass
                    const/4 v1, 0x1
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    const/4 v4, 0x0
                    const/4 v5, 0x0
                    const/4 v6, 0x0
                    const/4 v7, 0x0
                    const/4 v8, 0x0
                    const/4 v9, 0x0
                    const/4 v10, 0x0
                    const/16 v11, 0x7ffe
                    invoke-direct/range { v0 .. v11 }, $sheetCtorRef
                    return-object v0
                """.trimIndent(),
            )
        }.also(pagerClass.methods::add)

        PostDetailPagerPresentationFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->usePanel(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :full_screen
                invoke-static { p0 }, $EXTENSION_CLASS->useSheet(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :dialog
                invoke-static { }, ${pagerClass.type}->bin0culars_postSheet()$sheetClass
                move-result-object v0
                return-object v0
                :dialog
                new-instance v0, $modalClass
                const/4 v1, 0x1
                const/4 v2, 0x0
                const/16 v3, 0x1e
                invoke-direct { v0, v1, v2, v2, v3 }, $modalClass-><init>(ZLkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function2;I)V
                return-object v0
                :full_screen
                nop
            """,
        )

        val pagerPresentationMethod = PostDetailPagerPresentationFingerprint.method
        hookProfileDetailsPresentation(
            pagerClassType = pagerClass.type,
            sheetClass = sheetClass,
            modalClass = modalClass,
            presentationName = pagerPresentationMethod.name,
            presentationReturnType = pagerPresentationMethod.returnType,
        )
        hookCommentComposerPresentation(
            pagerClassType = pagerClass.type,
            sheetClass = sheetClass,
            modalClass = modalClass,
            presentationName = pagerPresentationMethod.name,
            presentationReturnType = pagerPresentationMethod.returnType,
        )
        hookScreenPushTarget()

        val createViewMethod = ScreenCreateViewFingerprint.method
        val (returnIndex, screenRegister, viewRegister) = screenCreateViewRegisters()

        val invokeInstruction = when {
            screenRegister < 16 && viewRegister < 16 ->
                "invoke-static { v$screenRegister, v$viewRegister }, $EXTENSION_CLASS->onScreenViewCreated(Ljava/lang/Object;Landroid/view/View;)V"

            viewRegister == screenRegister + 1 ->
                "invoke-static/range { v$screenRegister .. v$viewRegister }, $EXTENSION_CLASS->onScreenViewCreated(Ljava/lang/Object;Landroid/view/View;)V"

            else ->
                throw PatchException("Registers v$screenRegister and v$viewRegister cannot be passed to onScreenViewCreated (registers >= 16 and not consecutive)")
        }

        createViewMethod.replaceInstruction(returnIndex, invokeInstruction)
        createViewMethod.addInstruction(returnIndex + 1, "return-object v$viewRegister")

        val helperMethodRef = FeedCardOpenPostFingerprint.classDef.methods
            .asSequence()
            .filter { it.implementation != null }
            .flatMap { it.instructions.asSequence() }
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { ref ->
                val params = ref.parameterTypes.map { it.toString() }
                ref.returnType == "V" &&
                    params.size == 3 &&
                    params[0] == "Landroid/content/Context;" &&
                    params[1] == "Lcom/reddit/screen/BaseScreen;" &&
                    params[2].startsWith("L") &&
                    params[2].endsWith(";")
            } ?: throw PatchException("Could not find helper method reference in ${FeedCardOpenPostFingerprint.classDef.type}")

        val helperReference = "${helperMethodRef.definingClass}->${helperMethodRef.name}(${helperMethodRef.parameterTypes.joinToString("")})${helperMethodRef.returnType}"

        FeedCardOpenPostFingerprint.method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v1, p1
                move-object/from16 v2, p3
                invoke-static { v2 }, $EXTENSION_CLASS->usePanel(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :card_transition
                const/4 v0, 0x0
                invoke-static { v1, v2, v0 }, $helperReference
                return-void
                :card_transition
                nop
            """,
        )
    }
}
