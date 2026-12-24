package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.opcode
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.tweakbox.patches.reddit.chat.ComposeAndroidViewFingerprint
import app.tweakbox.patches.reddit.chat.FillMaxWidthFingerprint
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.PackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val DETAILED = "Lapp/tweakbox/extension/reddit/DetailedComments;"
private const val COMMENT_CLICKED = "Lcom/reddit/feeds/ui/events/OnCommentClickedEvent;"
private const val SUBREDDIT_CLICKED = "Lcom/reddit/feeds/ui/events/OnClickSubreddit;"
internal const val FUNCTION_0 = "Lkotlin/jvm/functions/Function0;"
internal const val FUNCTION_1 = "Lkotlin/jvm/functions/Function1;"
internal const val FUNCTION_2 = "Lkotlin/jvm/functions/Function2;"
internal const val CARD_STRING = "Ljava/lang/String;"
internal const val CARD_LISTING_TYPE = "Lcom/reddit/listing/common/ListingType;"

private object UpdateCommentVoteStateFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = CARD_STRING,
    strings = listOf("UpdateCommentVoteState"),
)

private object UpdateCommentSaveStateFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = CARD_STRING,
    strings = listOf("UpdateCommentSaveState"),
)

/** Lets [owner] keep a Compose state that redraws whatever read it, created by [stateOf]. */
internal fun installStateBridges(owner: String, stateOf: MethodReference) {
    val mutableState = stateOf.returnType
    val state = Fingerprint(
        definingClass = mutableState,
        name = "setValue",
        parameters = listOf("Ljava/lang/Object;"),
        returnType = "V",
    ).classDef.interfaces.single()
    replaceSignedOutBridge(owner, "createMutableState", locals = 1) {
        """
            invoke-static {p0}, $stateOf
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(owner, "readMutableState", locals = 1) {
        """
            check-cast p0, $state
            invoke-interface {p0}, $state->getValue()Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(owner, "writeMutableState", locals = 0) {
        """
            check-cast p0, $mutableState
            invoke-interface {p0, p1}, $mutableState->setValue(Ljava/lang/Object;)V
            return-void
        """
    }
}

private object CommentStatsRowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "I"),
    classFingerprint = Fingerprint(strings = listOf("comment_stats_section_")),
)

/**
 * Installs optional comment cards (I12–I14) on profile Comments and Saved comments:
 * - Replaces the compact comment section composable (case 2) with our Reddit Sans header/body view
 *   followed by Reddit's own Compose VoteButtonGroup and ContentActionButton action bar.
 * - Preserves Reddit's native CommentStatsSection (views + "See More Insights") below own comments.
 * - Bridges card field extraction, navigation events, Compose action primitives, and persisted query IDs.
 */
internal fun installDetailedComments() {
    val sectionMatch = SavedCommentSectionFingerprint.match()
    val sectionClass = sectionMatch.classDef
    val sectionMethod = sectionMatch.method

    val androidView = ComposeAndroidViewFingerprint.originalMethod
    val composerType = androidView.parameterTypes[3]
    val fillMaxWidth = FillMaxWidthFingerprint.match().instructionMatches[1].fieldReference

    wireDetailedBridges(
        sectionClass = sectionClass,
        sectionMethod = sectionMethod,
        androidView = androidView,
        composerType = composerType,
        fillMaxWidth = fillMaxWidth,
    )
    wireNativeActionBarBridges(sectionMethod, composerType.toString())
    hookDetailedCardReplacement(sectionMethod)
    hookStatsRow()
}

private fun wireDetailedBridges(
    sectionClass: com.android.tools.smali.dexlib2.iface.ClassDef,
    sectionMethod: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    androidView: MethodReference,
    composerType: CharSequence,
    fillMaxWidth: FieldReference,
) {
    // Full-width Compose AndroidView bridge (same pattern as ChatHome).
    replaceSignedOutBridge(DETAILED, "renderFullWidthAndroidView", locals = 6) {
        """
            move-object v0, p0
            sget-object v1, $fillMaxWidth
            move-object v2, p1
            move-object v3, p2
            check-cast v3, $composerType
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, $androidView
            return-void
        """
    }

    // Persisted query IDs for SearchComments (parent lookup) and UpdateCommentVoteState (voting).
    val searchHash = extractPersistedQueryHash(SearchCommentsFingerprint)
    replaceSignedOutBridge(DETAILED, "searchCommentsQuery", locals = 1) {
        """
            const-string v0, "$searchHash"
            return-object v0
        """
    }
    val voteHash = extractPersistedQueryHash(UpdateCommentVoteStateFingerprint)
    replaceSignedOutBridge(DETAILED, "updateCommentVoteQuery", locals = 1) {
        """
            const-string v0, "$voteHash"
            return-object v0
        """
    }
    val saveHash = extractPersistedQueryHash(UpdateCommentSaveStateFingerprint)
    replaceSignedOutBridge(DETAILED, "updateCommentSaveQuery", locals = 1) {
        """
            const-string v0, "$saveHash"
            return-object v0
        """
    }

    // Discover the feed events holder and its single Function1 dispatch field dynamically.
    val eventsType = sectionMethod.parameterTypes[0].toString()
    val eventsClass = Fingerprint(
        definingClass = eventsType,
        name = "toString",
        parameters = emptyList(),
        returnType = CARD_STRING,
    ).classDef
    val dispatchField = eventsClass.instanceFields.single { it.type == FUNCTION_1 }

    replaceSignedOutBridge(DETAILED, "openComment", locals = 2) {
        """
            if-eqz p0, :done
            check-cast p0, $eventsType
            iget-object v0, p0, $dispatchField
            if-eqz v0, :done
            new-instance v1, $COMMENT_CLICKED
            invoke-direct {v1, p1, p2}, $COMMENT_CLICKED-><init>($CARD_STRING$CARD_STRING)V
            invoke-interface {v0, v1}, $FUNCTION_1->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            :done
            return-void
        """
    }

    replaceSignedOutBridge(DETAILED, "openSubreddit", locals = 3) {
        """
            if-eqz p0, :done
            check-cast p0, $eventsType
            iget-object v0, p0, $dispatchField
            if-eqz v0, :done
            new-instance v1, $SUBREDDIT_CLICKED
            const/4 v2, 0x0
            invoke-direct {v1, p1, p2, v2, p3}, $SUBREDDIT_CLICKED-><init>(${CARD_STRING}${CARD_STRING}Z${CARD_STRING})V
            invoke-interface {v0, v1}, $FUNCTION_1->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            :done
            return-void
        """
    }

    // Discover comment view state and metadata model fields strictly from constructor and type shapes.
    val sectionCtor = sectionClass.methods.single {
        it.name == "<init>" && it.parameterTypes.size == 3 &&
            it.parameterTypes[1] == CARD_STRING && it.parameterTypes[2] == CARD_STRING
    }
    val ctorPuts = sectionCtor.body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    require(ctorPuts.size == 3) { "Unexpected fields in saved comment section constructor" }
    val stateField = ctorPuts[0]
    val postIdField = ctorPuts[1]
    val commentIdField = ctorPuts[2]

    val stateType = sectionCtor.parameterTypes[0].toString()
    val stateClass = Fingerprint(
        definingClass = stateType,
        name = "toString",
        parameters = emptyList(),
        returnType = CARD_STRING,
    ).classDef
    val stateCtor = stateClass.methods.first { it.name == "<init>" && it.parameterTypes.size == 5 }
    val stateTypes = stateCtor.parameterTypes.map { it.toString() }
    val textWrapperType = stateTypes.groupingBy { it }.eachCount().entries.single { it.value == 2 }.key
    val textFields = stateClass.instanceFields.filter { it.type == textWrapperType }
    require(textFields.size == 2) { "Expected 2 text wrapper fields on comment view state" }
    val stateCtorPuts = stateCtor.body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    val postTitleField = stateCtorPuts.first { it.type == textWrapperType }
    val previewField = stateCtorPuts.last { it.type == textWrapperType }
    val overflowField = stateClass.instanceFields.single { it.type == "Z" }
    val remainingFields = stateClass.instanceFields.filter {
        it.type != textWrapperType && it.type != "Z"
    }
    require(remainingFields.size == 2) { "Expected metadata and video fields on comment view state" }
    val metaField = stateCtorPuts[1]
    require(metaField in remainingFields) { "Expected metadata field at constructor position 1" }
    val videoField = remainingFields.single { it != metaField }

    val metaClass = Fingerprint(
        definingClass = metaField.type,
        name = "toString",
        parameters = emptyList(),
        returnType = CARD_STRING,
    ).classDef
    require(
        metaClass.instanceFields.count { it.type == CARD_STRING } == 2 &&
            metaClass.instanceFields.count { it.type == textWrapperType } == 1 &&
            metaClass.instanceFields.count { it.type == "Z" } == 1,
    ) { "Comment metadata model changed shape" }
    val metaCtor = metaClass.methods.first { it.name == "<init>" && it.parameterTypes.size == 4 }
    val metaPuts = metaCtor.body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    val metaSubField = metaPuts.single { it.type == textWrapperType }
    val metaTimeField = metaPuts.first { it.type == CARD_STRING }
    val metaScoreField = metaPuts.last { it.type == CARD_STRING }
    val metaUpvotedField = metaPuts.single { it.type == "Z" }

    // Locate concrete "Show" classes directly from the preview composable invoked in case 2.
    val sectionInsns = sectionMethod.instructions.toList()
    val sectionOffsets = codeOffsets(sectionInsns)
    val case2Start = switchTargetIndex(sectionInsns, sectionOffsets, 2)
    val previewCallRef = (case2Start until sectionInsns.size).asSequence()
        .mapNotNull { (sectionInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .first { ref ->
            ref.returnType == "V" &&
                ref.parameterTypes.any { it == textWrapperType } &&
                ref.parameterTypes.any { it == videoField.type }
        }
    val previewMethod = Fingerprint(
        definingClass = previewCallRef.definingClass,
        name = previewCallRef.name,
        parameters = previewCallRef.parameterTypes.map { it.toString() },
        returnType = "V",
    ).originalMethod
    val instanceOfTypes = previewMethod.body.instructions
        .filter { it.opcode == Opcode.INSTANCE_OF }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .distinct()
    val showClasses = instanceOfTypes.map { type ->
        Fingerprint(
            definingClass = type,
            name = "toString",
            parameters = emptyList(),
            returnType = CARD_STRING,
        ).classDef
    }
    val textShowClass = showClasses.single { textWrapperType in it.interfaces }
    val textShowValueField = textShowClass.instanceFields.single { it.type == CARD_STRING }

    val videoShowClass = showClasses.single { videoField.type in it.interfaces }
    val videoShowUrlField = videoShowClass.instanceFields.single { it.type == CARD_STRING }

    // extractCard(sectionHolder) -> Object[10]:
    // [0]=postId, [1]=commentId, [2]=postTitle, [3]=subreddit, [4]=timePosted,
    // [5]=scoreText, [6]=hasUpvoted, [7]=preview, [8]=showOverflow, [9]=mediaUrl
    replaceSignedOutBridge(DETAILED, "extractCard", locals = 5) {
        """
            check-cast p0, ${sectionClass.type}
            const/16 v0, 0xa
            new-array v0, v0, [Ljava/lang/Object;

            iget-object v1, p0, $postIdField
            const/4 v2, 0x0
            aput-object v1, v0, v2

            iget-object v1, p0, $commentIdField
            const/4 v2, 0x1
            aput-object v1, v0, v2

            iget-object v1, p0, $stateField
            if-eqz v1, :done
            check-cast v1, $stateType

            iget-object v2, v1, $postTitleField
            instance-of v3, v2, ${textShowClass.type}
            if-eqz v3, :skip_title
            check-cast v2, ${textShowClass.type}
            iget-object v2, v2, $textShowValueField
            const/4 v3, 0x2
            aput-object v2, v0, v3
            :skip_title

            iget-object v2, v1, $metaField
            if-eqz v2, :skip_meta
            check-cast v2, ${metaField.type}

            iget-object v3, v2, $metaSubField
            instance-of v4, v3, ${textShowClass.type}
            if-eqz v4, :skip_sub
            check-cast v3, ${textShowClass.type}
            iget-object v3, v3, $textShowValueField
            const/4 v4, 0x3
            aput-object v3, v0, v4
            :skip_sub

            iget-object v3, v2, $metaTimeField
            const/4 v4, 0x4
            aput-object v3, v0, v4

            iget-object v3, v2, $metaScoreField
            const/4 v4, 0x5
            aput-object v3, v0, v4

            iget-boolean v3, v2, $metaUpvotedField
            invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v3
            const/4 v4, 0x6
            aput-object v3, v0, v4
            :skip_meta

            iget-object v2, v1, $previewField
            instance-of v3, v2, ${textShowClass.type}
            if-eqz v3, :skip_preview
            check-cast v2, ${textShowClass.type}
            iget-object v2, v2, $textShowValueField
            const/4 v3, 0x7
            aput-object v2, v0, v3
            :skip_preview

            iget-boolean v2, v1, $overflowField
            invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v2
            const/16 v3, 0x8
            aput-object v2, v0, v3

            iget-object v2, v1, $videoField
            instance-of v3, v2, ${videoShowClass.type}
            if-eqz v3, :done
            check-cast v2, ${videoShowClass.type}
            iget-object v2, v2, $videoShowUrlField
            const/16 v3, 0x9
            aput-object v2, v0, v3

            :done
            return-object v0
        """
    }
}

/** The views row under an own comment opens the comment too, outside its See More Insights button. */
private fun hookStatsRow() {
    val row = CommentStatsRowFingerprint.match()
    val ids = row.classDef.methods.single { it.name == "<init>" && it.parameterTypes.count { type -> type == CARD_STRING } == 2 }
        .body.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    require(ids.size == 2) { "Unexpected fields in comment stats section" }
    val eventsType = row.method.parameterTypes[0].toString()
    val insns = row.method.instructions.toList()
    val padding = insns.indices.first {
        val call = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
        insns[it].opcode == Opcode.INVOKE_STATIC_RANGE && call != null &&
            call.parameterTypes.map(CharSequence::toString) == listOf(call.returnType, "F", "F", "F", "F", "I")
    }
    val modifier = insns[padding].registersUsed.first()
    val modifierType = ((insns[padding] as ReferenceInstruction).reference as MethodReference).returnType
    // The parameters keep their registers in range form, whatever the method's size.
    replaceSignedOutBridge(DETAILED, "statsRowOf", locals = 4) {
        """
            check-cast p0, ${row.classDef.type}
            iget-object v0, p0, ${ids[0]}
            iget-object v1, p0, ${ids[1]}
            sget-object v2, ${modifierSource(insns, padding, modifier)}
            invoke-static {v2, p1, v0, v1}, $DETAILED->statsRow(Ljava/lang/Object;Ljava/lang/Object;$CARD_STRING$CARD_STRING)Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """
    }
    val events = (0 until padding).first {
        insns[it].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (insns[it] as TwoRegisterInstruction).registerB == row.method.body.registerCount - 3
    }.let { (insns[it] as TwoRegisterInstruction).registerA }
    val section = (0 until padding).first {
        insns[it].opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (insns[it] as TwoRegisterInstruction).registerB == row.method.body.registerCount - 4
    }.let { (insns[it] as TwoRegisterInstruction).registerA }
    require(section < 16 && events < 16) { "Comment stats registers moved: $eventsType" }
    row.method.addInstructions(
        padding,
        """
            invoke-static {v$section, v$events}, $DETAILED->statsRowOf(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$modifier
            check-cast v$modifier, $modifierType
        """,
    )
}

/** The singleton the padding call starts from. */
private fun modifierSource(insns: List<Instruction>, before: Int, register: Int): FieldReference =
    (0 until before).reversed().first {
        insns[it].opcode == Opcode.SGET_OBJECT && (insns[it] as OneRegisterInstruction).registerA == register
    }.let { (insns[it] as ReferenceInstruction).reference as FieldReference }

private fun hookDetailedCardReplacement(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val insns = method.instructions.toList()
    val offsets = codeOffsets(insns)
    val case2Start = switchTargetIndex(insns, offsets, 2)

    val a0Idx = (case2Start until insns.size).first { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes == listOf("I", "Z") && ref.returnType == "Z"
    }
    val moveResultIdx = a0Idx + 1
    require(insns[moveResultIdx].opcode == Opcode.MOVE_RESULT)
    val ifEqzIdx = moveResultIdx + 1
    require(insns[ifEqzIdx].opcode == Opcode.IF_EQZ)
    val skipBodyIdx = targetIndexOf(offsets, ifEqzIdx, insns[ifEqzIdx] as OffsetInstruction)
    // The skip branch may first settle registers that the shared ending reads. Our exit repeats those moves and then
    // passes over the skip itself, which Compose refuses once something has been drawn.
    val skipCallIdx = (skipBodyIdx until insns.size).first { insns[it].opcode == Opcode.INVOKE_VIRTUAL }
    val settle = insns.subList(skipBodyIdx, skipCallIdx).joinToString("\n") {
        require(it.opcode == Opcode.MOVE_OBJECT || it.opcode == Opcode.MOVE_OBJECT_FROM16) {
            "Unexpected ${it.opcode} before the comment section's skip"
        }
        it as TwoRegisterInstruction
        "move-object/from16 v${it.registerA}, v${it.registerB}"
    }
    val skipCall = (insns[skipCallIdx] as ReferenceInstruction).reference as MethodReference
    require(skipCall.parameterTypes.isEmpty() && skipCall.returnType == "V") { "Comment section skip moved" }
    val endRestartIdx = (skipCallIdx + 1 until insns.size).first { insns[it].opcode == Opcode.INVOKE_VIRTUAL }
    require(((insns[endRestartIdx] as ReferenceInstruction).reference as MethodReference).returnType != "V") {
        "Comment section ending moved"
    }

    val composerReg = insns[a0Idx].registersUsed[0]
    val boolReg = (insns[moveResultIdx] as OneRegisterInstruction).registerA
    val fCalls = (case2Start until a0Idx).filter { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.parameterTypes == listOf("Ljava/lang/Object;") && ref.returnType == "Z"
    }
    require(fCalls.size == 2) { "Expected 2 Composer.changed(Object) calls in case 2, found ${fCalls.size}" }
    val eventsReg = insns[fCalls[0]].registersUsed[1]
    val thisReg = insns[fCalls[1]].registersUsed[1]
    require(thisReg < 16 && eventsReg < 16 && composerReg < 16 && boolReg < 16) {
        "Unexpected high register in comment section case 2: this=$thisReg events=$eventsReg composer=$composerReg bool=$boolReg"
    }

    method.addInstructionsWithLabels(
        ifEqzIdx + 1,
        """
            invoke-static {v$thisReg, v$eventsReg, v$composerReg}, $DETAILED->render(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v$boolReg
            if-eqz v$boolReg, :tbx_native_comment
            $settle
            goto/16 :tbx_comment_end
            :tbx_native_comment
        """.trimIndent(),
        ExternalLabel("tbx_comment_end", insns[endRestartIdx]),
    )
}

private fun extractPersistedQueryHash(operation: Fingerprint): String {
    return operation.classDef.methods.asSequence()
        .filter { it.parameterTypes.isEmpty() && it.returnType == CARD_STRING }
        .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        .single { it.length == 64 && it.matches(Regex("[0-9a-f]{64}")) }
}

private fun codeOffsets(insns: List<Instruction>): IntArray {
    val offsets = IntArray(insns.size)
    var offset = 0
    for (i in insns.indices) {
        offsets[i] = offset
        offset += insns[i].codeUnits
    }
    return offsets
}

private fun targetIndexOf(offsets: IntArray, fromIdx: Int, insn: OffsetInstruction): Int {
    val targetOffset = offsets[fromIdx] + insn.codeOffset
    val idx = offsets.indexOf(targetOffset)
    require(idx >= 0) { "Branch target offset $targetOffset not found" }
    return idx
}

private fun switchTargetIndex(insns: List<Instruction>, offsets: IntArray, caseKey: Int): Int {
    val switchIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    require(switchIdx >= 0) { "packed-switch not found in comment section composable" }
    val switchInsn = insns[switchIdx] as OffsetInstruction
    val payloadIdx = targetIndexOf(offsets, switchIdx, switchInsn)
    val payload = insns[payloadIdx] as PackedSwitchPayload
    val entry = payload.switchElements.single { it.key == caseKey }
    val targetOffset = offsets[switchIdx] + entry.offset
    val targetIdx = offsets.indexOf(targetOffset)
    require(targetIdx >= 0) { "Switch case $caseKey target offset $targetOffset not found" }
    return targetIdx
}
