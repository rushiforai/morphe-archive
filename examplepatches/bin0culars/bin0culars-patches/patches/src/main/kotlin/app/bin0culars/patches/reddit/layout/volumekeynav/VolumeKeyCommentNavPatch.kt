package app.bin0culars.patches.reddit.layout.volumekeynav

import app.bin0culars.patches.reddit.layout.autoscroll.MainActivityResumeFingerprint
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.POSTS_GESTURES
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/VolumeKeyCommentNavPatch;"
private const val COMMENTS_PARAMS_CLASS = "Lcom/reddit/comments/models/CommentsParams;"
private const val SCREEN_PAGER_CLASS = "Lcom/reddit/screen/widget/ScreenPager;"

private fun isCommentListInit(method: Method, ownerType: String, stateType: String): Boolean {
    if (method.name != "<init>") return false
    val params = method.parameterTypes.map { it.toString() }
    val instructions = method.implementation?.instructions
    val storedTypes = if (COMMENTS_PARAMS_CLASS in params && stateType in params && instructions != null) {
        instructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == ownerType }
            .map { it.type }
            .toSet()
    } else {
        emptySet()
    }
    return COMMENTS_PARAMS_CLASS in storedTypes && stateType in storedTypes
}

internal fun fillBridge(
    name: String,
    locals: Int,
    smali: String,
    extensionClass: String = EXTENSION_CLASS,
) {
    val extClass = mutableClassDefBy(extensionClass)
    val stub = extClass.methods.firstOrNull { it.name == name }
        ?: throw PatchException("Could not find bridge stub $name in $extensionClass")
    val paramRegisters = stub.parameterTypes.sumOf {
        val type = it.toString()
        if (type == "J" || type == "D") 2 else 1
    }
    val params = stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        params,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(paramRegisters + locals),
    ).toMutable().apply {
        addInstructions(0, smali.trimIndent())
    }
    extClass.methods.remove(stub)
    extClass.methods.add(replacement)
}

@Suppress("unused")
val volumeKeyCommentNavPatch = patch(
    name = "Volume key navigation",
    description = "Volume down jumps to the next post on feeds and the next top-level comment on a post's page; volume up goes back. Normal volume while media plays. Turn it on in Settings → bin0culars mods.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(PatchCategory.POSTS)
    dependsOn(binocularsModsSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        addBinocularsModsSetting(
            BinocularsModsSetting(
                key = "volume_key_comment_nav",
                section = BinocularsModsSection.POSTS,
                title = "Volume keys jump between posts and comments",
                summary = "On feeds, volume down goes to the next post and volume up to the previous one. On a post's page they jump between top-level comments; there, while audio or video plays, the keys change the volume as usual.",
                aiHint = "Step through feed items or skip reply threads using hardware sound buttons",
                default = false,
                group = POSTS_GESTURES,
            ),
        )

        val nextRootMethod = NextRootInvokeSuspendFingerprint.method
        val nextRootInstructions = nextRootMethod.instructions.toList()
        val nextRootSuspendClass = NextRootInvokeSuspendFingerprint.classDef

        val requesterType = nextRootSuspendClass.fields
            .firstOrNull { it.name == "this\$0" }
            ?.type
            ?: RequestNextRootFingerprint.classDef.type
        val requesterClassDef = mutableClassDefBy(requesterType)
        val requestNextRootMethod = RequestNextRootFingerprint.match(requesterClassDef).method

        val stateType = nextRootInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == requesterType }
            ?.type
            ?: throw PatchException("Could not find state field type in ${nextRootMethod.name}")

        val posCallIndex = nextRootInstructions.indexOfFirst { instr ->
            (instr.opcode == Opcode.INVOKE_VIRTUAL || instr.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((instr as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.returnType == "I" && ref.parameterTypes.map { it.toString() } == listOf("I")
                } == true
        }
        if (posCallIndex == -1) {
            throw PatchException("Could not find (I)I invoke-virtual in ${nextRootMethod.name}")
        }
        val posMoveResult = nextRootInstructions.getOrNull(posCallIndex + 1)
            ?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction
            ?: throw PatchException("Instruction after position call in ${nextRootMethod.name} is not move-result")
        val posReg = posMoveResult.registerA

        val subListIndex = NextRootInvokeSuspendFingerprint.instructionMatches.first().index
        if (subListIndex <= posCallIndex) {
            throw PatchException("Expected subList after position call in ${nextRootMethod.name}")
        }
        val subListInstr = nextRootInstructions[subListIndex]
        val listReceiverReg = (subListInstr as? FiveRegisterInstruction)?.registerC
            ?: (subListInstr as? RegisterRangeInstruction)?.startRegister
            ?: throw PatchException("Unexpected subList instruction format in ${nextRootMethod.name}")
        val subListMoveResult = nextRootInstructions.getOrNull(subListIndex + 1)
            ?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
            ?: throw PatchException("Instruction after subList in ${nextRootMethod.name} is not move-result-object")
        val subListResultReg = subListMoveResult.registerA

        val rootCandidatesInvoke = when {
            listReceiverReg < 16 && subListResultReg < 16 ->
                "invoke-static { v$listReceiverReg, v$subListResultReg }, $EXTENSION_CLASS->rootCandidates(Ljava/util/List;Ljava/util/List;)Ljava/util/List;"

            subListResultReg == listReceiverReg + 1 ->
                "invoke-static/range { v$listReceiverReg .. v$subListResultReg }, $EXTENSION_CLASS->rootCandidates(Ljava/util/List;Ljava/util/List;)Ljava/util/List;"

            else ->
                throw PatchException("Registers v$listReceiverReg and v$subListResultReg cannot be passed to rootCandidates")
        }
        nextRootMethod.addInstructions(
            subListIndex + 2,
            """
                $rootCandidatesInvoke
                move-result-object v$subListResultReg
            """.trimIndent(),
        )

        val adjustInvoke = if (posReg < 16) {
            "invoke-static { v$posReg }, $EXTENSION_CLASS->adjustPosition(I)I"
        } else {
            "invoke-static/range { v$posReg .. v$posReg }, $EXTENSION_CLASS->adjustPosition(I)I"
        }
        nextRootMethod.addInstructions(
            posCallIndex + 2,
            """
                $adjustInvoke
                move-result v$posReg
            """.trimIndent(),
        )

        val initMethod = requesterClassDef.methods.firstOrNull { method ->
            method.name == "<init>" &&
                method.implementation?.instructions?.any { instr ->
                    instr.opcode == Opcode.IPUT_OBJECT &&
                        ((instr as? ReferenceInstruction)?.reference as? FieldReference)?.type == stateType
                } == true
        } ?: throw PatchException("Could not find constructor storing $stateType in $requesterType")

        val initInstructions = initMethod.instructions.toList()
        val stateIput = initInstructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .firstOrNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == stateType }
            as? TwoRegisterInstruction
            ?: throw PatchException("Could not find state iput-object in $requesterType.<init>")
        val receiverReg = stateIput.registerB
        val stateParamReg = stateIput.registerA
        val initReturnIndex = initInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (initReturnIndex == -1) {
            throw PatchException("Could not find return-void in $requesterType.<init>")
        }
        val registerRequesterInvoke = when {
            receiverReg < 16 && stateParamReg < 16 ->
                "invoke-static { v$receiverReg, v$stateParamReg }, $EXTENSION_CLASS->registerRequester(Ljava/lang/Object;Ljava/lang/Object;)V"

            stateParamReg == receiverReg + 1 ->
                "invoke-static/range { v$receiverReg .. v$stateParamReg }, $EXTENSION_CLASS->registerRequester(Ljava/lang/Object;Ljava/lang/Object;)V"

            else ->
                throw PatchException("Registers v$receiverReg and v$stateParamReg cannot be passed to registerRequester")
        }
        initMethod.addInstructions(initReturnIndex, registerRequesterInvoke)

        val pagerScreenClass = mutableClassDefBy(POST_DETAIL_PAGER_SCREEN_CLASS)
        val pagerInits = pagerScreenClass.methods.filter { it.name == "<init>" && it.implementation != null }
        if (pagerInits.isEmpty()) {
            throw PatchException("Could not find <init> in $POST_DETAIL_PAGER_SCREEN_CLASS")
        }
        pagerInits.forEach { pagerInit ->
            val pagerReturnIndex = pagerInit.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (pagerReturnIndex == -1) {
                throw PatchException("Could not find return-void in $POST_DETAIL_PAGER_SCREEN_CLASS.<init>")
            }
            val pagerInitInvoke = if (pagerInit.p0Register > 15) {
                "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onPagerScreenCreated(Ljava/lang/Object;)V"
            } else {
                "invoke-static { p0 }, $EXTENSION_CLASS->onPagerScreenCreated(Ljava/lang/Object;)V"
            }
            pagerInit.addInstructions(pagerReturnIndex, pagerInitInvoke)
        }

        val pageSelectedMethod = PagerPageSelectedFingerprint.method
        val pageSelectedP0 = pageSelectedMethod.p0Register
        val currentIdField = pageSelectedMethod.instructions
            .asSequence()
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .firstOrNull { instr ->
                val twoReg = instr as? TwoRegisterInstruction ?: return@firstOrNull false
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstOrNull false
                twoReg.registerB == pageSelectedP0 &&
                    ref.definingClass == POST_DETAIL_PAGER_SCREEN_CLASS &&
                    ref.type == "Ljava/lang/String;"
            }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Could not find current post id field in ${pageSelectedMethod.name}")
        val currentIdFieldRef = "${currentIdField.definingClass}->${currentIdField.name}:${currentIdField.type}"
        fillBridge(
            "getCurrentPostId",
            locals = 1,
            smali = """
                check-cast p0, $POST_DETAIL_PAGER_SCREEN_CLASS
                iget-object v0, p0, $currentIdFieldRef
                return-object v0
            """,
        )

        val pagerViewFields = pagerScreenClass.fields.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SCREEN_PAGER_CLASS
        }
        if (pagerViewFields.size != 1) {
            throw PatchException("Expected 1 $SCREEN_PAGER_CLASS field in $POST_DETAIL_PAGER_SCREEN_CLASS, found ${pagerViewFields.size}")
        }
        val pagerViewField = pagerViewFields.first()
        val pagerViewFieldRef = "${pagerViewField.definingClass}->${pagerViewField.name}:${pagerViewField.type}"
        fillBridge(
            "getPagerView",
            locals = 1,
            smali = """
                check-cast p0, $POST_DETAIL_PAGER_SCREEN_CLASS
                iget-object v0, p0, $pagerViewFieldRef
                return-object v0
            """,
        )

        val commentsParamsClass = classDefBy(COMMENTS_PARAMS_CLASS)
        val commentsParamsInit = commentsParamsClass.methods.firstOrNull { method ->
            method.name == "<init>" &&
                !AccessFlags.SYNTHETIC.isSet(method.accessFlags) &&
                method.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
        } ?: throw PatchException("Could not find primary <init>(String, ...) in $COMMENTS_PARAMS_CLASS")
        val commentsParamsP1 = commentsParamsInit.p0Register + 1
        val postIdField = commentsParamsInit.implementation?.instructions
            ?.asSequence()
            ?.filter { it.opcode == Opcode.IPUT_OBJECT }
            ?.firstOrNull { instr ->
                val twoReg = instr as? TwoRegisterInstruction ?: return@firstOrNull false
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstOrNull false
                twoReg.registerA == commentsParamsP1 &&
                    ref.definingClass == COMMENTS_PARAMS_CLASS &&
                    ref.type == "Ljava/lang/String;"
            }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("Could not find postId field in $COMMENTS_PARAMS_CLASS.<init>")

        val handlerClassType =
            "Lcom/reddit/comments/presentation/composables/RedditCommentListLazyItemProvider\$RenderedFirstVisibleItemHandler\$2\$1;"
        val commentListClassType = classDefByOrNull(handlerClassType)
            ?.fields
            ?.firstOrNull { it.name == "this\$0" }
            ?.type
            ?: throw PatchException("Could not find comment list class via $handlerClassType")
        val commentListClass = mutableClassDefBy(commentListClassType)
        val commentListInit = commentListClass.methods.firstOrNull { method ->
            isCommentListInit(method, commentListClass.type, stateType)
        } ?: throw PatchException("Could not find <init> storing $COMMENTS_PARAMS_CLASS and $stateType in ${commentListClass.type}")
        val commentListInitInstructions = commentListInit.instructions.toList()
        val commentsParamsField = commentListInitInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == commentListClass.type && it.type == COMMENTS_PARAMS_CLASS }
            ?: throw PatchException("Could not find $COMMENTS_PARAMS_CLASS field in ${commentListClass.type}.<init>")
        val commentListStateField = commentListInitInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == commentListClass.type && it.type == stateType }
            ?: throw PatchException("Could not find $stateType field in ${commentListClass.type}.<init>")
        val commentListReturnIndex = commentListInitInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (commentListReturnIndex == -1) {
            throw PatchException("Could not find return-void in ${commentListClass.type}.<init>")
        }
        val clP0 = commentListInit.p0Register
        val commentsParamsFieldRef = "${commentsParamsField.definingClass}->${commentsParamsField.name}:${commentsParamsField.type}"
        val postIdFieldRef = "${postIdField.definingClass}->${postIdField.name}:${postIdField.type}"
        val commentListStateFieldRef = "${commentListStateField.definingClass}->${commentListStateField.name}:${commentListStateField.type}"
        val commentListHookSmali = if (clP0 < 14) {
            val r0 = "v$clP0"
            val r1 = "v${clP0 + 1}"
            val r2 = "v${clP0 + 2}"
            """
                iget-object $r1, $r0, $commentsParamsFieldRef
                iget-object $r1, $r1, $postIdFieldRef
                iget-object $r2, $r0, $commentListStateFieldRef
                invoke-static { $r1, $r2 }, $EXTENSION_CLASS->onCommentList(Ljava/lang/String;Ljava/lang/Object;)V
            """
        } else {
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $commentsParamsFieldRef
                iget-object v1, v1, $postIdFieldRef
                iget-object v2, v0, $commentListStateFieldRef
                invoke-static { v1, v2 }, $EXTENSION_CLASS->onCommentList(Ljava/lang/String;Ljava/lang/Object;)V
            """
        }
        commentListInit.addInstructions(commentListReturnIndex, commentListHookSmali.trimIndent())

        val requestNextRootRef =
            "${requestNextRootMethod.definingClass}->${requestNextRootMethod.name}(Z)V"
        fillBridge(
            "requestNextRoot",
            locals = 1,
            smali = """
                check-cast p0, $requesterType
                const/4 v0, 0x1
                invoke-virtual { p0, v0 }, $requestNextRootRef
                return-void
            """,
        )

        val resumeMethod = MainActivityResumeFingerprint.method
        val resumeInvoke = if (resumeMethod.p0Register > 15) {
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onActivityResumed(Landroid/app/Activity;)V"
        } else {
            "invoke-static { p0 }, $EXTENSION_CLASS->onActivityResumed(Landroid/app/Activity;)V"
        }
        resumeMethod.addInstructions(0, resumeInvoke)

        val feedInitMethod = FeedListStateHolderInitFingerprint.method
        val feedHolderClass = FeedListStateHolderInitFingerprint.classDef
        val feedInitInstructions = feedInitMethod.instructions.toList()

        val listStateField = feedHolderClass.fields.firstOrNull { it.name == "\$listState" }
            ?: throw PatchException("Could not find \$listState field in ${feedHolderClass.type}")
        val lazyListStateType = listStateField.type

        val visibleIput = feedInitInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_BOOLEAN }
            .firstOrNull { instr ->
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference
                ref?.definingClass == feedHolderClass.type && ref.name == "\$isScreenVisible"
            } as? TwoRegisterInstruction
            ?: throw PatchException("Could not find \$isScreenVisible iput-boolean in ${feedHolderClass.type}.<init>")
        val visibleReg = visibleIput.registerA

        val contentOffsetTopIput = feedInitInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT }
            .firstOrNull { instr ->
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference
                ref?.definingClass == feedHolderClass.type &&
                    ref.name == "\$contentOffsetTop" &&
                    ref.type == "F"
            } as? TwoRegisterInstruction
            ?: throw PatchException("Could not find \$contentOffsetTop iput in ${feedHolderClass.type}.<init>")
        val contentOffsetTopReg = contentOffsetTopIput.registerA

        val listStateIput = feedInitInstructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .firstOrNull { instr ->
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference
                ref?.definingClass == feedHolderClass.type && ref.type == lazyListStateType
            } as? TwoRegisterInstruction
            ?: throw PatchException("Could not find \$listState iput-object in ${feedHolderClass.type}.<init>")
        val listStateReg = listStateIput.registerA

        val feedHookInvoke = when {
            visibleReg < 16 && contentOffsetTopReg < 16 && listStateReg < 16 ->
                "invoke-static { v$visibleReg, v$contentOffsetTopReg, v$listStateReg }, $EXTENSION_CLASS->onFeedListState(ZFLjava/lang/Object;)V"

            contentOffsetTopReg == visibleReg + 1 && listStateReg == contentOffsetTopReg + 1 ->
                "invoke-static/range { v$visibleReg .. v$listStateReg }, $EXTENSION_CLASS->onFeedListState(ZFLjava/lang/Object;)V"

            else ->
                throw PatchException(
                    "Registers v$visibleReg, v$contentOffsetTopReg, v$listStateReg cannot be passed to onFeedListState",
                )
        }
        feedInitMethod.addInstructions(0, feedHookInvoke)

        val lazyListStateClass = classDefBy(lazyListStateType)
        val requestScrollToItemMethod = RequestScrollToItemFingerprint.match(lazyListStateClass).method
        val requestScrollToItemRef =
            "${requestScrollToItemMethod.definingClass}->${requestScrollToItemMethod.name}(II)V"

        val feedInvokeInstructions = FeedListStateHolderInvokeSuspendFingerprint.method.instructions.toList()
        val layoutInfoCallIndex = feedInvokeInstructions.indexOfFirst { instr ->
            (instr.opcode == Opcode.INVOKE_VIRTUAL || instr.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((instr as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == lazyListStateType && ref.parameterTypes.isEmpty()
                } == true
        }
        if (layoutInfoCallIndex == -1) {
            throw PatchException("Could not find no-arg layoutInfo call on $lazyListStateType in invokeSuspend")
        }
        val layoutInfoMethodRef = (feedInvokeInstructions[layoutInfoCallIndex] as ReferenceInstruction)
            .reference as MethodReference
        val layoutInfoMethodSig =
            "${layoutInfoMethodRef.definingClass}->${layoutInfoMethodRef.name}()${layoutInfoMethodRef.returnType}"

        val viewportStartIgetIndex = (layoutInfoCallIndex + 1 until feedInvokeInstructions.size).firstOrNull { idx ->
            val instr = feedInvokeInstructions[idx]
            instr.opcode == Opcode.IGET &&
                ((instr as? ReferenceInstruction)?.reference as? FieldReference)?.type == "I"
        } ?: throw PatchException("Could not find viewportStartOffset field after layoutInfo call in invokeSuspend")
        val viewportStartField = (feedInvokeInstructions[viewportStartIgetIndex] as ReferenceInstruction)
            .reference as FieldReference
        val layoutImplClass = viewportStartField.definingClass
        val viewportStartFieldRef = "$layoutImplClass->${viewportStartField.name}:I"

        val layoutImplInit = classDefBy(layoutImplClass).methods.firstOrNull { method ->
            method.name == "<init>" &&
                method.implementation?.instructions?.any { instr ->
                    instr.opcode == Opcode.IPUT &&
                        ((instr as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                            it.definingClass == layoutImplClass &&
                                it.name == viewportStartField.name &&
                                it.type == "I"
                        } == true
                } == true
        } ?: throw PatchException("Could not find <init> storing ${viewportStartField.name} in $layoutImplClass")
        val layoutIntIputs = layoutImplInit.implementation!!.instructions
            .asSequence()
            .filter { it.opcode == Opcode.IPUT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == layoutImplClass && it.type == "I" }
            .toList()
        val itemSpacingField = layoutIntIputs.lastOrNull()
            ?: throw PatchException("Could not find mainAxisItemSpacing field in $layoutImplClass.<init>")
        val itemSpacingFieldRef = "$layoutImplClass->${itemSpacingField.name}:I"

        val itemOffsetIgetIndex = (viewportStartIgetIndex + 1 until feedInvokeInstructions.size).firstOrNull { idx ->
            val instr = feedInvokeInstructions[idx]
            instr.opcode == Opcode.IGET &&
                ((instr as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                    ref.definingClass != layoutImplClass && ref.type == "I"
                } == true
        } ?: throw PatchException("Could not find item offset iget in invokeSuspend")
        val itemOffsetField = (feedInvokeInstructions[itemOffsetIgetIndex] as ReferenceInstruction)
            .reference as FieldReference
        val itemClass = itemOffsetField.definingClass

        val itemIntGets = feedInvokeInstructions
            .drop(itemOffsetIgetIndex)
            .asSequence()
            .filter { it.opcode == Opcode.IGET }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == itemClass && it.type == "I" }
            .toList()
        val secondOffsetIdx = itemIntGets.drop(1).indexOfFirst { it.name == itemOffsetField.name }
        if (secondOffsetIdx == -1) {
            throw PatchException("Could not find second item offset read on $itemClass")
        }
        val itemSizeField = itemIntGets.getOrNull(secondOffsetIdx + 2)
            ?: throw PatchException("Could not find item size field on $itemClass")
        val itemIndexField = itemIntGets.firstOrNull {
            it.name != itemOffsetField.name && it.name != itemSizeField.name
        } ?: throw PatchException("Could not find item index field on $itemClass")

        val visibleItemsMethod = lazyListStateClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(layoutImplClass, "Z", "Z")
        } ?: throw PatchException("Could not find ($layoutImplClass, Z, Z)V method in $lazyListStateType")
        val visibleItemsField = visibleItemsMethod.implementation?.instructions
            ?.asSequence()
            ?.filter { it.opcode == Opcode.IGET_OBJECT }
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?.firstOrNull { it.definingClass == layoutImplClass && it.type == "Ljava/util/List;" }
            ?: throw PatchException("Could not find visibleItems List field on $layoutImplClass")
        val visibleItemsFieldRef = "$layoutImplClass->${visibleItemsField.name}:Ljava/util/List;"

        val itemIndexFieldRef = "$itemClass->${itemIndexField.name}:I"
        val itemOffsetFieldRef = "$itemClass->${itemOffsetField.name}:I"
        val itemSizeFieldRef = "$itemClass->${itemSizeField.name}:I"

        fillBridge(
            "feedScrollToItem",
            locals = 0,
            smali = """
                check-cast p0, $lazyListStateType
                invoke-virtual { p0, p1, p2 }, $requestScrollToItemRef
                return-void
            """,
        )
        fillBridge(
            "feedVisibleItems",
            locals = 1,
            smali = """
                check-cast p0, $lazyListStateType
                invoke-virtual { p0 }, $layoutInfoMethodSig
                move-result-object v0
                check-cast v0, $layoutImplClass
                iget-object v0, v0, $visibleItemsFieldRef
                return-object v0
            """,
        )
        fillBridge(
            "feedViewportStart",
            locals = 1,
            smali = """
                check-cast p0, $lazyListStateType
                invoke-virtual { p0 }, $layoutInfoMethodSig
                move-result-object v0
                check-cast v0, $layoutImplClass
                iget v0, v0, $viewportStartFieldRef
                return v0
            """,
        )
        fillBridge(
            "feedItemSpacing",
            locals = 1,
            smali = """
                check-cast p0, $lazyListStateType
                invoke-virtual { p0 }, $layoutInfoMethodSig
                move-result-object v0
                check-cast v0, $layoutImplClass
                iget v0, v0, $itemSpacingFieldRef
                return v0
            """,
        )
        fillBridge(
            "feedItemIndex",
            locals = 1,
            smali = """
                check-cast p0, $itemClass
                iget v0, p0, $itemIndexFieldRef
                return v0
            """,
        )
        fillBridge(
            "feedItemOffset",
            locals = 1,
            smali = """
                check-cast p0, $itemClass
                iget v0, p0, $itemOffsetFieldRef
                return v0
            """,
        )
        fillBridge(
            "feedItemSize",
            locals = 1,
            smali = """
                check-cast p0, $itemClass
                iget v0, p0, $itemSizeFieldRef
                return v0
            """,
        )
    }
}
