package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.registersUsed
import app.tweakbox.patches.reddit.signedout.LINK
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ENTRY = "Lapp/tweakbox/extension/reddit/SignedOutEntry;"
private const val AUTO_REFRESH = "Lapp/tweakbox/extension/reddit/HistoryAutoRefresh;"
private const val STRING = "Ljava/lang/String;"
private const val CONTINUATION = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
private const val INCOGNITO_PARAMS = "Lcom/reddit/incognito/domain/IncognitoAuthParams;"
private const val FBP_ACTIVITY = "Lcom/reddit/fullbleedplayer/common/FbpActivity;"
private const val FBP_VIDEO_PARAMS = "Lcom/reddit/fullbleedplayer/common/FbpActivityVideoParams;"
private const val FBP_IMAGE_PARAMS = "Lcom/reddit/fullbleedplayer/common/FbpActivityImageParams;"

private object PostDetailArgsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("PostDetailScreenArguments(analyticsScreenData=", ", linkKindWithId=", ", promoted="),
)

private object PostDetailVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/postdetail/refactor/events/handlers/PostDetailScreenVisibilityChangedEventHandler;",
    name = "handleEvent",
    parameters = listOf("Lcom/reddit/postdetail/refactor/events/PostDetailScreenVisibilityChangedEvent;", "L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/concurrent/atomic/AtomicBoolean;"),
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "compareAndSet",
            location = MatchAfterWithin(3),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
    ),
)

private object MarkLinkAsReadFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/link/impl/data/repository/RedditLinkRepository\$markLinkAsRead\$2;",
    name = "invokeSuspend",
)

private fun viewerReadCheck(lambda: String) = Fingerprint(
    definingClass = "Lcom/reddit/fullbleedplayer/data/events/OnScrollPositionChangedHandler\$$lambda;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(definingClass = LINK, name = "isRead"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

private object PostPagerFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerViewModel\$handleEvent\$1;",
    name = "invokeSuspend",
)

private object FbpOnCreateFingerprint : Fingerprint(
    definingClass = FBP_ACTIVITY,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("fbp_background_playback_owner_id"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_OBJECT),
        opcode(Opcode.INSTANCE_OF, location = MatchAfterImmediately()),
    ),
)

private object FbpImagePromotedFingerprint : Fingerprint(
    definingClass = FBP_IMAGE_PARAMS,
    parameters = emptyList(),
    returnType = "Z",
)

private object FbpVideoPromotedFingerprint : Fingerprint(
    definingClass = FBP_VIDEO_PARAMS,
    name = "toString",
    strings = listOf(", promoted="),
)

/**
 * Records confirmed user visits to Post Detail (including Apollo cache hits) and Full Bleed Player
 * (image/video/gallery posts opened from Saved or Search), ignoring list rendering, prefetch and rotation.
 */
internal fun installPostVisits() {
    wirePostDetailVisibility()
    wireFullBleedPlayerOpen()
    wireMarkedRead()
}

/** Follows Reddit's own "mark as read", which its History is built from. */
private fun wireMarkedRead() {
    val marks = MarkLinkAsReadFingerprint.match().classDef
    val repository = marks.fields.single { it.name == "this\$0" }.type
    Fingerprint(
        definingClass = repository,
        parameters = listOf(STRING, CONTINUATION),
        returnType = "Ljava/lang/Object;",
        filters = listOf(newInstance(marks.type)),
    ).match().method.addInstruction(0, "invoke-static/range {p1 .. p1}, $ENTRY->markedRead($STRING)V")

    for (name in listOf("markLinkAsRead\$1", "process\$3\$1")) {
        val check = viewerReadCheck(name).match()
        val result = check.instructionMatches[1]
        val register = (result.instruction as OneRegisterInstruction).registerA
        check.method.addInstructions(
            result.index + 1,
            """
                invoke-static/range {v$register .. v$register}, $AUTO_REFRESH->alreadyRead(Z)Z
                move-result v$register
            """,
        )
    }

    replaceSignedOutBridge(ENTRY, "linkPromoted", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getPromoted()Z
            move-result v0
            return v0
        """
    }
    replaceSignedOutBridge(ENTRY, "openedLinkId", locals = 1) {
        """
            check-cast p0, $LINK
            invoke-virtual {p0}, $LINK->getKindWithId()$STRING
            move-result-object v0
            return-object v0
        """
    }
    val pager = PostPagerFingerprint.match().method
    val promoted = pager.body.instructions.withIndex().filter { (_, it) ->
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference)
            .let { ref -> ref.definingClass == LINK && ref.name == "getPromoted" }
    }
    check(promoted.isNotEmpty()) { "The post pager no longer checks for ads" }
    for ((index, instruction) in promoted.asReversed()) {
        val link = instruction.registersUsed.first()
        pager.addInstruction(index, "invoke-static/range {v$link .. v$link}, $ENTRY->postOpening(Ljava/lang/Object;)V")
    }
}

private fun wirePostDetailVisibility() {
    val argsMatch = PostDetailArgsFingerprint.match()
    val argsClass = argsMatch.classDef
    val toStringInsns = argsMatch.method.implementation?.instructions?.toList()
        ?: error("Missing PostDetailScreenArguments.toString implementation")

    val linkFields = fieldsAfterString(toStringInsns, ", linkKindWithId=", Opcode.IGET_OBJECT, 2)
    val linkIdField = linkFields[0]
    val linkKindWithIdField = linkFields[1]
    val promotedField = fieldsAfterString(toStringInsns, ", promoted=", Opcode.IGET_BOOLEAN, 1).single()
    val incognitoField = argsClass.fields.single { it.type == INCOGNITO_PARAMS }
    val linkField = argsClass.fields.single { it.type == LINK }

    listOf(linkIdField, linkKindWithIdField, promotedField).forEach { ref ->
        val field = argsClass.fields.single { it.name == ref.name && it.type == ref.type }
        check(AccessFlags.PUBLIC.isSet(field.accessFlags)) { "$field is not public" }
    }
    listOf(incognitoField, linkField).forEach {
        check(AccessFlags.PUBLIC.isSet(it.accessFlags)) { "$it is not public" }
    }

    replaceSignedOutBridge(ENTRY, "postVisitId", locals = 2) {
        """
            check-cast p0, ${argsClass.type}
            iget-object v0, p0, $linkKindWithIdField
            if-eqz v0, :fallback
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :fallback
            return-object v0
            :fallback
            iget-object v0, p0, $linkIdField
            return-object v0
        """
    }
    val visibility = PostDetailVisibilityFingerprint.match()
    val argsField = visibility.classDef.fields.single { it.type == argsClass.type }
    val selfReg = (visibility.instructionMatches[0].instruction as TwoRegisterInstruction).registerB
    val branchIndex = visibility.instructionMatches[3].index
    val scratch = visibility.method.findFreeRegister(branchIndex + 1)

    replaceSignedOutBridge(ENTRY, "postVisitBlocked", locals = 2) {
        """
            check-cast p0, ${argsClass.type}
            iget-boolean v0, p0, $promotedField
            if-eqz v0, :check_incognito
            const/4 v0, 0x1
            return v0
            :check_incognito
            iget-object v0, p0, $incognitoField
            if-eqz v0, :check_link
            const/4 v0, 0x1
            return v0
            :check_link
            iget-object v0, p0, $linkField
            if-eqz v0, :allowed
            invoke-virtual {v0}, $LINK->getPromoted()Z
            move-result v0
            return v0
            :allowed
            const/4 v0, 0x0
            return v0
        """
    }

    visibility.method.addInstructions(
        branchIndex + 1,
        """
            iget-object v$scratch, v$selfReg, $argsField
            invoke-static/range {v$scratch .. v$scratch}, $ENTRY->postVisited(Ljava/lang/Object;)V
        """.trimIndent(),
    )
}

private fun wireFullBleedPlayerOpen() {
    val onCreate = FbpOnCreateFingerprint.match()
    val iput = onCreate.instructionMatches[0]
    val paramsReg = (iput.instruction as TwoRegisterInstruction).registerA
    val paramsType = (iput.instruction as ReferenceInstruction).reference as FieldReference
    val ifaceType = paramsType.type

    val imagePromotedMethod = FbpImagePromotedFingerprint.match().method
    val videoToString = FbpVideoPromotedFingerprint.match().method.implementation?.instructions?.toList()
        ?: error("Missing FbpActivityVideoParams.toString implementation")
    val videoPromotedField = fieldsAfterString(videoToString, ", promoted=", Opcode.IGET_BOOLEAN, 1).single()
    val videoPromotedDef = FbpVideoPromotedFingerprint.classDef.fields.single {
        it.name == videoPromotedField.name && it.type == videoPromotedField.type
    }
    check(AccessFlags.PUBLIC.isSet(videoPromotedDef.accessFlags)) { "$videoPromotedDef is not public" }

    replaceSignedOutBridge(ENTRY, "mediaVisitId", locals = 1) {
        """
            check-cast p0, $ifaceType
            invoke-interface {p0}, $ifaceType->getLinkId()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """
    }
    replaceSignedOutBridge(ENTRY, "mediaVisitPromoted", locals = 2) {
        """
            instance-of v0, p0, $FBP_VIDEO_PARAMS
            if-eqz v0, :check_image
            check-cast p0, $FBP_VIDEO_PARAMS
            iget-boolean v0, p0, $videoPromotedField
            return v0
            :check_image
            instance-of v0, p0, $FBP_IMAGE_PARAMS
            if-eqz v0, :not_promoted
            check-cast p0, $FBP_IMAGE_PARAMS
            invoke-virtual {p0}, $imagePromotedMethod
            move-result v0
            return v0
            :not_promoted
            const/4 v0, 0x0
            return v0
        """
    }

    val insertIndex = iput.index + 1
    val scratch = onCreate.method.findFreeRegister(insertIndex)
    onCreate.method.addInstructionsWithLabels(
        insertIndex,
        """
            move-object/from16 v$scratch, p1
            if-nez v$scratch, :tweakbox_fbp_done
            invoke-static/range {v$paramsReg .. v$paramsReg}, $ENTRY->mediaPostVisited(Ljava/lang/Object;)V
            :tweakbox_fbp_done
            nop
        """.trimIndent(),
    )
}

private fun fieldsAfterString(
    instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    marker: String,
    opcode: Opcode,
    count: Int,
): List<FieldReference> {
    val start = instructions.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == marker
    }
    check(start >= 0) { "Marker string $marker not found" }
    val found = mutableListOf<FieldReference>()
    for (i in (start + 1) until minOf(instructions.size, start + 12)) {
        val insn = instructions[i]
        if (insn.opcode == opcode) {
            found += (insn as ReferenceInstruction).reference as FieldReference
            if (found.size == count) return found
        }
    }
    error("Expected $count $opcode fields after $marker, found ${found.size}")
}
