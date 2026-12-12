package dev.utaa.linimal.patches.features.unsend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.utaa.linimal.patches.core.LinimalResourceIds
import dev.utaa.linimal.patches.features.readers.GET_PROFILE_METHOD
import dev.utaa.linimal.patches.features.readers.MESSAGE_COMMON_MARKER
import dev.utaa.linimal.patches.features.readers.PROFILE_MARKER
import dev.utaa.linimal.patches.features.readers.PROFILE_MID_MARKER
import dev.utaa.linimal.patches.features.readers.READ_COUNT_REQUIRED_METHOD
import dev.utaa.linimal.patches.features.readers.SENDER_MID_MARKER
import dev.utaa.linimal.patches.features.readers.SERVER_MESSAGE_ID_MARKER
import dev.utaa.linimal.patches.features.readers.TEXT_VIEW
import dev.utaa.linimal.patches.features.readers.labeledStringField
import dev.utaa.linimal.patches.features.readers.messageBindEntryShape
import dev.utaa.linimal.patches.features.readers.messageCommonGetter
import dev.utaa.linimal.patches.features.readers.messageFieldsFromToString
import dev.utaa.linimal.patches.features.readers.readReceiptReadersPatch
import dev.utaa.linimal.patches.features.readers.timestampHolder
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.recordFeatureStatus
import dev.utaa.linimal.patches.status.recordUnappliedFeatureStatus
import dev.utaa.linimal.patches.status.recordUnsafeFeatureStatus
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.LONG
import dev.utaa.linimal.patches.util.OBJECT
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.exceptionHandlerAddresses

private const val EXTENSION_PACKAGE = "Ldev/utaa/linimal/extension/features/unsend"
private const val BRIDGE_TYPE = "$EXTENSION_PACKAGE/KeepUnsentMessagesBridge;"
private const val HOOKS_TYPE = "$EXTENSION_PACKAGE/KeepUnsentMessagesHooks;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val LINE_SETTINGS_TYPE = "Ljp/naver/line/android/settings/e;"

private const val BRIDGE_OWN_MID = "myMid"
private const val BRIDGE_MAIN_DESTROY = "interceptMainDestroy"
private const val BRIDGE_MAIN_SYNC = "interceptMainSyncUpdate"
private const val BRIDGE_SQUARE_UNSENT = "shouldKeepSquareUnsent"
private const val BRIDGE_MESSAGE_BOUND = "onMessageBound"

private const val HOOK_IS_ENABLED = "$HOOKS_TYPE->isFeatureEnabled()$BOOLEAN"
private const val HOOK_MAIN_UNSENT =
    "$HOOKS_TYPE->shouldKeepMainUnsent($STRING$STRING)$BOOLEAN"
private const val HOOK_MAIN_SYNC =
    "$HOOKS_TYPE->shouldKeepMainSyncUnsent($STRING$LONG$STRING)$BOOLEAN"
private const val HOOK_SQUARE_UNSENT =
    "$HOOKS_TYPE->shouldKeepSquareUnsent($STRING$LONG$STRING$BOOLEAN$STRING)$BOOLEAN"
private const val HOOK_MESSAGE_BOUND =
    "$HOOKS_TYPE->onMessageBound($TEXT_VIEW$STRING$LONG$BOOLEAN)$VOID"

private const val ROW_TIMESTAMP_ID_NAME = "chat_ui_row_timestamp"

private val MAIN_OP_IDS = listOf(PatchId.KEEP_UNSENT_MESSAGES_MAIN_OPERATION)
private val MAIN_SYNC_IDS = listOf(PatchId.KEEP_UNSENT_MESSAGES_MAIN_SYNC)
private val SQUARE_IDS = listOf(PatchId.KEEP_UNSENT_MESSAGES_SQUARE)
private val ROW_BADGE_IDS = listOf(PatchId.KEEP_UNSENT_MESSAGES_ROW_BADGE)

/** 通常チャットの送信取消ハンドラ（`kk8.a1.<init>` 相当）。 */
private val mainDestroyHandlerInitFingerprint = Fingerprint(
    name = "<init>",
    returnType = VOID,
    filters = listOf(
        fieldAccess(name = NOTIFIED_DESTROY_MESSAGE_FIELD, opcode = Opcode.SGET_OBJECT),
        methodCall(
            definingClass = LINE_SETTINGS_TYPE,
            name = "getInstanceDeprecated",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

/** 通常チャットの既存メッセージ同期更新クラス（`ke8.j.<clinit>` 相当）。 */
private val mainSyncUpdaterClinitFingerprint = Fingerprint(
    name = "<clinit>",
    returnType = VOID,
    filters = listOf(
        fieldAccess(name = "KEY_MENTION", opcode = Opcode.SGET_OBJECT),
        fieldAccess(name = "TEXT_REPLACE", opcode = Opcode.SGET_OBJECT),
        fieldAccess(name = "KEY_EMOTICON_VER", opcode = Opcode.SGET_OBJECT),
        fieldAccess(name = "TEXT_STICON_OWNERSHIP", opcode = Opcode.SGET_OBJECT),
    ),
)

/** 通常チャットの `ChatHistoryMessageData.toString()`。 */
private val mainChatMessageToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    strings = listOf(
        CHAT_HISTORY_MESSAGE_DATA_MARKER,
        MAIN_MSG_SERVER_ID_MARKER,
        MAIN_MSG_CHAT_ID_MARKER,
        MAIN_MSG_SENDER_MID_MARKER,
        MAIN_MSG_TYPE_MARKER,
    ),
)

/** オープンチャットの `ChatHistoryMessageData.toString()`。 */
private val squareChatMessageToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    strings = listOf(
        CHAT_HISTORY_MESSAGE_DATA_MARKER,
        MAIN_MSG_SERVER_ID_MARKER,
        MAIN_MSG_CHAT_ID_MARKER,
        SQUARE_MSG_SENDER_ID_MARKER,
        SQUARE_MSG_IS_NORMAL_MARKER,
    ),
)

/** オープンチャットの送信取消タスク（`UpdateToUnsentSquareMessageTask$updateToUnsentMessage$2`）。 */
private val squareUnsentTaskFingerprint = Fingerprint(
    name = "invokeSuspend",
    custom = { _, classDef -> hasDebugMetadataSource(classDef, SQUARE_UNSENT_TASK_SOURCE) },
)

/** 自分のアカウントの Profile。`toString()` の marker から mid の field を求めます。 */
private val profileToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    strings = listOf(PROFILE_MARKER, PROFILE_MID_MARKER),
)

/** `ChatMessageCommonViewData.toString()`。 */
private val messageCommonToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = STRING,
    parameters = emptyList(),
    strings = listOf(MESSAGE_COMMON_MARKER, SERVER_MESSAGE_ID_MARKER, SENDER_MID_MARKER),
)

/** メッセージ行 bind。非難読化の `isReadCountRequired()` と TextView の setText を両方持ちます。 */
private val readCountBindFingerprint = Fingerprint(
    returnType = VOID,
    filters = listOf(
        methodCall(
            name = READ_COUNT_REQUIRED_METHOD,
            returnType = BOOLEAN,
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            definingClass = TEXT_VIEW,
            name = "setText",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

private fun rowTimestampHolderFingerprint(timestampId: Int) = Fingerprint(
    name = "<init>",
    filters = listOf(literal(timestampId)),
)

/**
 * 相手が送信取り消ししたメッセージを端末に残し、時刻の下に「送信取消済」を表示するための注入を行います。
 */
val keepUnsentMessagesPatch = bytecodePatch(
    name = "Keep unsent messages",
    description = "相手が送信を取り消したメッセージを端末に残し、時刻の下に「送信取消済」と表示できるようにします。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) {
            PatchAvailability.REQUIRED
        } else {
            PatchAvailability.UNAVAILABLE
        }
    }
    dependsOn(readReceiptReadersPatch)

    execute {
        val bridge = mutableClassDefByOrNull(BRIDGE_TYPE)
        if (bridge == null) {
            val all = MAIN_OP_IDS + MAIN_SYNC_IDS + SQUARE_IDS + ROW_BADGE_IDS
            recordUnsafeFeatureStatus(all, 1, 1, "KeepUnsentMessagesBridgeMissing")
            return@execute
        }

        applyOwnMid(bridge)
        applyMainDestroyOperation(bridge)
        applyMainSyncProtection(bridge)
        applySquareUnsentProtection(bridge)
        applyRowBadgeBind(bridge)
    }
}

private fun BytecodePatchContext.applyMainDestroyOperation(bridge: MutableClass) {
    val initMatches = mainDestroyHandlerInitFingerprint.matchAllOrNull().orEmpty()
    val initMatch = initMatches.singleOrNull()
    if (initMatch == null) {
        recordUnappliedFeatureStatus(MAIN_OP_IDS, 1, initMatches.size, "KeepUnsentMainHandlerNotUnique")
        return
    }
    val handlerClass = initMatch.classDef
    val initInstructions = initMatch.originalMethod.implementation?.instructions?.toList().orEmpty()
    val notifiedDestroyField = initInstructions
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .singleOrNull { it.name == NOTIFIED_DESTROY_MESSAGE_FIELD }
    val opTypeEnum = notifiedDestroyField?.definingClass
    val superClass = handlerClass.superclass?.let { classDefByOrNull(it) }
    val opTypeField = if (opTypeEnum != null && superClass != null) {
        superClass.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == opTypeEnum }
    } else {
        null
    }
    val handleMethod = handlerClass.methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == OBJECT &&
            method.parameterTypes.size == 3 &&
            method.parameterTypes[2].toString() == CONTINUATION
    }
    if (notifiedDestroyField == null || opTypeField == null || handleMethod == null) {
        recordUnsafeFeatureStatus(MAIN_OP_IDS, 1, 1, "KeepUnsentMainHandlerStructureMismatch")
        return
    }

    val implementation = handleMethod.implementation
    val instructions = implementation?.instructions?.toList().orEmpty()
    val parameterTypes = handleMethod.parameterTypes.map(CharSequence::toString)
    val shape = implementation?.let {
        mainDestroyHandlerShape(
            isStatic = AccessFlags.STATIC.isSet(handleMethod.accessFlags),
            parameterTypes = parameterTypes,
            registerCount = it.registerCount,
            instructions = instructions,
            handlerAddresses = exceptionHandlerAddresses(it),
        )
    }
    val operationType = parameterTypes.getOrNull(1)
    val operationClass = operationType?.let { classDefByOrNull(it) }
    val operationParams = operationClass?.methods
        ?.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == VOID &&
                method.parameterTypes.map(CharSequence::toString) == listOf(STRING_BUILDER)
        }
        ?.mapNotNull { method ->
            operationParamFieldsFromAppend(
                operationClass.type,
                method.implementation?.instructions?.toList().orEmpty(),
            )
        }
        ?.singleOrNull()

    if (shape == null || operationType == null || operationParams == null) {
        recordUnsafeFeatureStatus(MAIN_OP_IDS, 1, 1, "KeepUnsentMainHandlerShapeMismatch")
        return
    }

    val bridgeParams = listOf(handlerClass.type, parameterTypes[0], operationType)
    val bridgeDescriptor = "(${bridgeParams.joinToString("")})$OBJECT"
    // v0..v1: ローカル、v2=handler, v3=u0, v4=operation
    val bridgeMethod = newStaticMethod(
        bridge.type,
        BRIDGE_MAIN_DESTROY,
        bridgeParams,
        OBJECT,
        registerCount = 5,
    )
    bridgeMethod.addInstructionsWithLabels(
        0,
        """
            iget-object v0, v2, ${opTypeField.smali()}
            sget-object v1, ${notifiedDestroyField.smali()}
            if-ne v0, v1, :linimalMainDestroyPassThrough
            if-eqz v4, :linimalMainDestroyPassThrough
            iget-object v0, v4, ${operationParams.chatIdField.smali()}
            iget-object v1, v4, ${operationParams.serverMessageIdField.smali()}
            invoke-static { v0, v1 }, $HOOK_MAIN_UNSENT
            move-result v0
            if-eqz v0, :linimalMainDestroyPassThrough
            new-instance v0, ${shape.successResultType}
            const/4 v1, 0x0
            invoke-direct { v0, v1 }, ${shape.successResultCtor.smali()}
            return-object v0
            :linimalMainDestroyPassThrough
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
    bridge.addUnsentMethod(bridgeMethod)

    handleMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { v${shape.firstParamRegister} .. v${shape.lastParamRegister} }, $BRIDGE_TYPE->$BRIDGE_MAIN_DESTROY$bridgeDescriptor
            move-result-object v${shape.scratchRegister}
            if-eqz v${shape.scratchRegister}, :linimalContinueMainDestroy
            return-object v${shape.scratchRegister}
        """.trimIndent(),
        ExternalLabel("linimalContinueMainDestroy", handleMethod.getInstruction(0)),
    )
    recordFeatureStatus(MAIN_OP_IDS, 1, 1, "KeepUnsentMainOperationInjected")
}

private fun BytecodePatchContext.applyMainSyncProtection(bridge: MutableClass) {
    val messageMatches = mainChatMessageToStringFingerprint.matchAllOrNull().orEmpty()
    val messageFields = messageMatches.singleOrNull()?.let { match ->
        mainChatMessageFieldsFromToString(
            match.originalClassDef.type,
            match.originalMethod.implementation?.instructions?.toList().orEmpty(),
        )
    }
    if (messageFields == null) {
        recordUnappliedFeatureStatus(MAIN_SYNC_IDS, 1, messageMatches.size, "KeepUnsentMainMessageModelNotResolved")
        return
    }

    val clinitMatches = mainSyncUpdaterClinitFingerprint.matchAllOrNull().orEmpty()
    val clinitMatch = clinitMatches.singleOrNull()
    if (clinitMatch == null) {
        recordUnappliedFeatureStatus(MAIN_SYNC_IDS, 1, clinitMatches.size, "KeepUnsentMainSyncUpdaterNotUnique")
        return
    }
    val updaterClass = clinitMatch.classDef
    val updateMethod = updaterClass.methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == messageFields.type &&
            method.returnType != VOID
    }
    if (updateMethod == null) {
        recordUnsafeFeatureStatus(MAIN_SYNC_IDS, 1, 1, "KeepUnsentMainSyncMethodNotFound")
        return
    }

    val incomingType = updateMethod.parameterTypes[0].toString()
    val incomingClass = classDefByOrNull(incomingType)
    val incomingTypeField = incomingClass?.fields?.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == messageFields.messageType.type
    }
    val messageTypeClass = classDefByOrNull(messageFields.messageType.type)
    val isUnsentMethod = messageTypeClass?.methods?.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.name == IS_UNSENT_MESSAGE_METHOD &&
            it.parameterTypes.isEmpty() &&
            it.returnType == BOOLEAN
    }
    val implementation = updateMethod.implementation
    val instructions = implementation?.instructions?.toList().orEmpty()
    val shape = implementation?.let {
        mainSyncUpdateShape(
            isStatic = AccessFlags.STATIC.isSet(updateMethod.accessFlags),
            parameterTypes = updateMethod.parameterTypes.map(CharSequence::toString),
            registerCount = it.registerCount,
            instructions = instructions,
            skipTypePredicate = { type -> hasToStringMarker(type, SYNC_SKIP_MARKER) },
            handlerAddresses = exceptionHandlerAddresses(it),
        )
    }
    val skipMatchesReturnType = shape != null && isAssignableTo(shape.skipResultType, updateMethod.returnType)

    if (incomingTypeField == null || isUnsentMethod == null || shape == null || !skipMatchesReturnType) {
        recordUnsafeFeatureStatus(MAIN_SYNC_IDS, 1, 1, "KeepUnsentMainSyncShapeMismatch")
        return
    }

    val bridgeParams = listOf(incomingType, messageFields.type)
    val bridgeDescriptor = "(${bridgeParams.joinToString("")})$OBJECT"
    // v0..v4: ローカル、v5=incomingDto, v6=existingMessage
    val bridgeMethod = newStaticMethod(
        bridge.type,
        BRIDGE_MAIN_SYNC,
        bridgeParams,
        OBJECT,
        registerCount = 7,
    )
    bridgeMethod.addInstructionsWithLabels(
        0,
        """
            if-eqz v5, :linimalMainSyncPassThrough
            if-eqz v6, :linimalMainSyncPassThrough
            iget-object v0, v5, ${incomingTypeField.smali()}
            if-eqz v0, :linimalMainSyncPassThrough
            invoke-virtual { v0 }, ${isUnsentMethod.smali()}
            move-result v0
            if-eqz v0, :linimalMainSyncPassThrough
            iget-object v0, v6, ${messageFields.messageType.smali()}
            if-eqz v0, :linimalMainSyncPassThrough
            invoke-virtual { v0 }, ${isUnsentMethod.smali()}
            move-result v0
            if-nez v0, :linimalMainSyncPassThrough
            iget-object v1, v6, ${messageFields.chatId.smali()}
            iget-wide v2, v6, ${messageFields.serverMessageId.smali()}
            iget-object v4, v6, ${messageFields.senderMid.smali()}
            invoke-static { v1, v2, v3, v4 }, $HOOK_MAIN_SYNC
            move-result v0
            if-eqz v0, :linimalMainSyncPassThrough
            new-instance v0, ${shape.skipResultType}
            iget-wide v1, v6, ${messageFields.localMessageId.smali()}
            invoke-direct { v0, v1, v2 }, ${shape.skipResultCtor.smali()}
            return-object v0
            :linimalMainSyncPassThrough
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
    bridge.addUnsentMethod(bridgeMethod)

    updateMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { v${shape.incomingParamRegister} .. v${shape.existingParamRegister} }, $BRIDGE_TYPE->$BRIDGE_MAIN_SYNC$bridgeDescriptor
            move-result-object v${shape.scratchRegister}
            if-eqz v${shape.scratchRegister}, :linimalContinueMainSync
            check-cast v${shape.scratchRegister}, ${updateMethod.returnType}
            return-object v${shape.scratchRegister}
        """.trimIndent(),
        ExternalLabel("linimalContinueMainSync", updateMethod.getInstruction(0)),
    )
    recordFeatureStatus(MAIN_SYNC_IDS, 1, 1, "KeepUnsentMainSyncInjected")
}

private fun BytecodePatchContext.applySquareUnsentProtection(bridge: MutableClass) {
    val messageMatches = squareChatMessageToStringFingerprint.matchAllOrNull().orEmpty()
    val messageFields = messageMatches.singleOrNull()?.let { match ->
        squareChatMessageFieldsFromToString(
            match.originalClassDef.type,
            match.originalMethod.implementation?.instructions?.toList().orEmpty(),
        )
    }
    if (messageFields == null) {
        recordUnappliedFeatureStatus(SQUARE_IDS, 1, messageMatches.size, "KeepUnsentSquareMessageModelNotResolved")
        return
    }

    val taskMatches = squareUnsentTaskFingerprint.matchAllOrNull().orEmpty()
    val taskMatch = taskMatches.singleOrNull()
    if (taskMatch == null) {
        recordUnappliedFeatureStatus(SQUARE_IDS, 1, taskMatches.size, "KeepUnsentSquareTaskNotUnique")
        return
    }

    val taskMethod = taskMatch.method
    val implementation = taskMethod.implementation
    val instructions = implementation?.instructions?.toList().orEmpty()
    val shape = implementation?.let {
        squareUnsentTaskShape(
            instructions = instructions,
            messageDataType = messageFields.type,
            handlerAddresses = exceptionHandlerAddresses(it),
        )
    }
    val lambdaClass = shape?.let { classDefByOrNull(it.transactionLambdaType) }
    val lambdaInvoke = lambdaClass?.methods?.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "invoke" && it.parameterTypes.isEmpty()
    }
    val memberLookup = if (shape != null && lambdaInvoke != null) {
        squareMyMemberIdLookupShape(
            instructions = lambdaInvoke.implementation?.instructions?.toList().orEmpty(),
            taskDepsType = shape.taskDepsType,
            chatIdWrapperType = shape.chatIdWrapperType,
        )
    } else {
        null
    }
    val baseSuperOk = memberLookup != null &&
        classDefByOrNull(memberLookup.baseChatWrapperType)?.superclass == shape?.chatIdWrapperType &&
        classDefByOrNull(memberLookup.threadChatWrapperType)?.superclass == shape?.chatIdWrapperType

    if (shape == null || memberLookup == null || !baseSuperOk) {
        recordUnsafeFeatureStatus(SQUARE_IDS, 1, 1, "KeepUnsentSquareTaskShapeMismatch")
        return
    }

    val bridgeParams = listOf(shape.taskDepsType, shape.chatIdWrapperType, shape.messageDataType)
    val bridgeDescriptor = "(${bridgeParams.joinToString("")})$BOOLEAN"
    // v0..v5: ローカル、v6=taskDeps, v7=chatIdWrapper, v8=messageData
    val bridgeMethod = newStaticMethod(
        bridge.type,
        BRIDGE_SQUARE_UNSENT,
        bridgeParams,
        BOOLEAN,
        registerCount = 9,
    )
    // 設定 OFF 時は DB 照会（chatDataRepo.a）へ入らず即座に false を返します。
    bridgeMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOK_IS_ENABLED
            move-result v0
            if-eqz v0, :linimalSquarePassThrough
            if-eqz v6, :linimalSquarePassThrough
            if-eqz v7, :linimalSquarePassThrough
            if-eqz v8, :linimalSquarePassThrough
            instance-of v0, v7, ${memberLookup.baseChatWrapperType}
            if-eqz v0, :linimalSquareCheckThread
            check-cast v7, ${memberLookup.baseChatWrapperType}
            iget-object v5, v7, ${memberLookup.baseChatIdField.smali()}
            goto :linimalSquareLookupMyId
            :linimalSquareCheckThread
            instance-of v0, v7, ${memberLookup.threadChatWrapperType}
            if-eqz v0, :linimalSquarePassThrough
            check-cast v7, ${memberLookup.threadChatWrapperType}
            iget-object v5, v7, ${memberLookup.threadBaseChatIdField.smali()}
            :linimalSquareLookupMyId
            iget-object v0, v6, ${memberLookup.chatDataRepoField.smali()}
            if-eqz v0, :linimalSquareNullMyId
            invoke-interface { v0, v5 }, ${memberLookup.chatDataLookupMethod.smali()}
            move-result-object v0
            if-eqz v0, :linimalSquareNullMyId
            iget-object v5, v0, ${memberLookup.myMemberIdField.smali()}
            goto :linimalSquareCallHook
            :linimalSquareNullMyId
            const/4 v5, 0x0
            :linimalSquareCallHook
            iget-object v0, v8, ${messageFields.chatId.smali()}
            iget-wide v1, v8, ${messageFields.serverMessageId.smali()}
            iget-object v3, v8, ${messageFields.senderId.smali()}
            iget-boolean v4, v8, ${messageFields.isNormalMessage.smali()}
            invoke-static/range { v0 .. v5 }, $HOOK_SQUARE_UNSENT
            move-result v0
            return v0
            :linimalSquarePassThrough
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
    bridge.addUnsentMethod(bridgeMethod)

    taskMethod.addInstructionsWithLabels(
        shape.injectionIndex,
        """
            invoke-static { v${shape.taskDepsRegister}, v${shape.chatIdWrapperRegister}, v${shape.messageDataRegister} }, $BRIDGE_TYPE->$BRIDGE_SQUARE_UNSENT$bridgeDescriptor
            move-result v${shape.scratchRegister}
            if-eqz v${shape.scratchRegister}, :linimalContinueSquareUnsent
            sget-object v${shape.scratchRegister}, ${shape.unitInstanceField.smali()}
            return-object v${shape.scratchRegister}
        """.trimIndent(),
        ExternalLabel("linimalContinueSquareUnsent", taskMethod.getInstruction(shape.injectionIndex)),
    )
    recordFeatureStatus(SQUARE_IDS, 1, 1, "KeepUnsentSquareInjected")
}

private fun BytecodePatchContext.applyRowBadgeBind(bridge: MutableClass) {
    val messageMatches = messageCommonToStringFingerprint.matchAllOrNull().orEmpty()
    val message = messageMatches.singleOrNull()?.let { match ->
        messageFieldsFromToString(
            match.originalClassDef.type,
            match.originalMethod.implementation?.instructions?.toList().orEmpty(),
        )
    }
    val otherUser = message?.isOtherUserMessage
    if (message == null || otherUser == null) {
        recordUnappliedFeatureStatus(ROW_BADGE_IDS, 1, messageMatches.size, "KeepUnsentRowFieldsNotResolved")
        return
    }
    val matches = readCountBindFingerprint.matchAllOrNull().orEmpty()
    val match = matches.singleOrNull()
    if (match == null) {
        recordUnappliedFeatureStatus(ROW_BADGE_IDS, 1, matches.size, "KeepUnsentRowEntryNotUnique")
        return
    }
    val method = match.method
    val implementation = method.implementation
    val instructions = implementation?.instructions?.toList().orEmpty()
    // ReadReceiptReadersPatch が後段の setVisibility を編集していても影響しないよう、
    // isReadCountRequired() の呼び出し元から messageHolderType だけを独立に抽出します。
    val messageHolderType = messageHolderTypeFromReadCountBind(instructions)
    val getter = messageHolderType?.let { messageCommonGetter(instructions, it, message.type) }
    if (implementation == null || messageHolderType == null || getter == null) {
        recordUnsafeFeatureStatus(ROW_BADGE_IDS, 1, 1, "KeepUnsentRowEntryShapeMismatch")
        return
    }

    val timestampId = LinimalResourceIds.id(ROW_TIMESTAMP_ID_NAME)
    if (timestampId == null) {
        recordUnappliedFeatureStatus(ROW_BADGE_IDS, 1, 0, "KeepUnsentTimestampResourceNotFound")
        return
    }
    val holders = rowTimestampHolderFingerprint(timestampId).matchAllOrNull().orEmpty().mapNotNull { candidate ->
        timestampHolder(
            candidate.originalMethod.implementation?.instructions?.toList().orEmpty(),
            timestampId,
        ) { holderType ->
            classDefByOrNull(holderType)?.fields
                ?.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == TEXT_VIEW }
                ?.singleOrNull()
        }
    }
    val parameterTypes = method.parameterTypes.map(CharSequence::toString)
    val resolved = holders.mapNotNull { holder ->
        messageBindEntryShape(
            definingClass = method.definingClass,
            isStatic = AccessFlags.STATIC.isSet(method.accessFlags),
            parameterTypes = parameterTypes,
            registerCount = implementation.registerCount,
            instructions = instructions,
            messageHolderType = messageHolderType,
            viewsOwnerType = holder.ownerType,
            handlerAddresses = exceptionHandlerAddresses(implementation),
        )?.let { holder to it }
    }.distinctBy { (holder, _) -> holder.holderField.smali() }
    val (holder, entry) = resolved.singleOrNull() ?: run {
        recordUnappliedFeatureStatus(ROW_BADGE_IDS, 1, resolved.size, "KeepUnsentTimestampHolderNotUnique")
        return
    }

    val holderParameterIndex = entry.parameterTypes.size - 1
    val locals = 5
    val bridgeMethod = newStaticMethod(
        bridge.type,
        BRIDGE_MESSAGE_BOUND,
        entry.parameterTypes,
        VOID,
        registerCount = locals + entry.parameterTypes.size,
    )
    val self = locals
    val messageHolder = locals + holderParameterIndex
    // v0 = 時刻、v1 = chat ID、v2-v3 = server ID、v4 = 他人のメッセージか。
    bridgeMethod.addInstructionsWithLabels(
        0,
        """
            invoke-virtual/range { v$messageHolder .. v$messageHolder }, ${getter.smali()}
            move-result-object v4
            iget-object v1, v4, ${message.chatId.smali()}
            iget-wide v2, v4, ${message.serverMessageId.smali()}
            iget-boolean v4, v4, ${otherUser.smali()}
            invoke-virtual/range { v$self .. v$self }, ${entry.viewsGetter.smali()}
            move-result-object v0
            if-eqz v0, :linimalUnsentNoViews
            iget-object v0, v0, ${holder.holderField.smali()}
            if-eqz v0, :linimalUnsentNoViews
            iget-object v0, v0, ${holder.textField.smali()}
            invoke-static/range { v0 .. v4 }, $HOOK_MESSAGE_BOUND
            :linimalUnsentNoViews
            return-void
        """.trimIndent(),
    )
    bridge.addUnsentMethod(bridgeMethod)

    val descriptor = "(${entry.parameterTypes.joinToString("")})$VOID"
    method.addInstructions(
        0,
        "invoke-static/range { v${entry.firstRegister} .. v${entry.lastRegister} }, " +
            "$BRIDGE_TYPE->$BRIDGE_MESSAGE_BOUND$descriptor",
    )
    recordFeatureStatus(ROW_BADGE_IDS, 1, 1, "KeepUnsentRowBadgeInjected")
}

/**
 * 自分の mid を返す `myMid(Context)String` を生成します。
 *
 * <p>`getProfile()L<Profile>;` を持つインターフェース（`Ldw3/b;` 相当）の static singleton key と、
 * その key を `(Context, <keySuper>)Object` で引く lookup メソッド（`Lbd0/f;.a` 相当）を動的解決して
 * 直接呼び出します。</p>
 */
private fun BytecodePatchContext.applyOwnMid(bridge: MutableClass) {
    val profile = profileToStringFingerprint.matchAllOrNull().orEmpty().singleOrNull() ?: return
    val profileType = profile.originalClassDef.type
    val midField = labeledStringField(
        profileType,
        profile.originalMethod.implementation?.instructions?.toList().orEmpty(),
        PROFILE_MID_MARKER,
    ) ?: return

    val profileHolders = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (
            AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
            classDef.methods.any {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == GET_PROFILE_METHOD &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == profileType
            }
        ) {
            profileHolders += classDef
        }
    }
    val holder = profileHolders.singleOrNull() ?: return
    val keyField = holder.fields.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.type.startsWith("L") &&
            it.type != STRING
    } ?: return
    val keySuperType = classDefByOrNull(keyField.type)?.superclass?.takeIf { it != OBJECT } ?: return

    val lookupRef = Fingerprint(
        filters = listOf(
            fieldAccess(
                definingClass = holder.type,
                name = keyField.name,
                type = keyField.type,
                opcode = Opcode.SGET_OBJECT,
            ),
            methodCall(
                parameters = listOf(CONTEXT, keySuperType),
                returnType = OBJECT,
                opcode = Opcode.INVOKE_STATIC,
            ),
        ),
    ).matchAllOrNull().orEmpty()
        .asSequence()
        .flatMap { it.originalMethod.implementation?.instructions?.toList().orEmpty().asSequence() }
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter {
            it.returnType == OBJECT &&
                it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, keySuperType)
        }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .singleOrNull() ?: return

    // v0..v1: ローカル、v2: Context
    val method = newStaticMethod(bridge.type, BRIDGE_OWN_MID, listOf(CONTEXT), STRING, registerCount = 3)
    method.addInstructionsWithLabels(
        0,
        """
            if-eqz v2, :linimalNoOwnMid
            sget-object v1, ${keyField.smali()}
            invoke-static { v2, v1 }, ${lookupRef.smali()}
            move-result-object v0
            if-eqz v0, :linimalNoOwnMid
            check-cast v0, ${holder.type}
            invoke-interface { v0 }, ${holder.type}->$GET_PROFILE_METHOD()$profileType
            move-result-object v0
            if-eqz v0, :linimalNoOwnMid
            iget-object v0, v0, ${midField.smali()}
            return-object v0
            :linimalNoOwnMid
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
    bridge.addUnsentMethod(method)
}

private fun BytecodePatchContext.isAssignableTo(subType: String, superType: String): Boolean {
    if (subType == superType || superType == OBJECT) {
        return true
    }
    val visited = mutableSetOf<String>()
    val queue = ArrayDeque<String>()
    queue += subType
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        if (!visited.add(current)) {
            continue
        }
        val classDef = classDefByOrNull(current) ?: continue
        val parent = classDef.superclass
        if (parent == superType) {
            return true
        }
        if (parent != null && parent != OBJECT) {
            queue += parent
        }
        for (iface in classDef.interfaces) {
            if (iface == superType) {
                return true
            }
            queue += iface
        }
    }
    return false
}

private fun BytecodePatchContext.hasToStringMarker(type: String, marker: String): Boolean {
    val classDef = classDefByOrNull(type) ?: return false
    val toString = classDef.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "toString" && it.parameterTypes.isEmpty()
    } ?: return false
    val instructions = toString.implementation?.instructions?.toList().orEmpty()
    return constStringIndex(instructions, marker) != null
}

private fun hasDebugMetadataSource(classDef: ClassDef, source: String): Boolean =
    classDef.annotations.any { annotation ->
        annotation.elements.any { element ->
            element.name == "c" && (element.value as? StringEncodedValue)?.value == source
        }
    }

private fun newStaticMethod(
    definingClass: String,
    name: String,
    parameterTypes: List<String>,
    returnType: String,
    registerCount: Int,
): MutableMethod {
    val implementation = MutableMethodImplementation(registerCount)
    when (returnType) {
        VOID -> implementation.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        BOOLEAN -> {
            implementation.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
            implementation.addInstruction(BuilderInstruction11x(Opcode.RETURN, 0))
        }
        else -> {
            implementation.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
            implementation.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
        }
    }
    return MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            parameterTypes.map { type -> ImmutableMethodParameter(type, null, null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            implementation,
        ),
    )
}

private fun MutableClass.addUnsentMethod(method: MutableMethod) {
    methods.removeAll { it.name == method.name && it.parameterTypes == method.parameterTypes }
    directMethods.removeAll { it.name == method.name && it.parameterTypes == method.parameterTypes }
    methods.add(method)
    directMethods.add(method)
}

private fun FieldReference.smali(): String = "$definingClass->$name:$type"

private fun MethodReference.smali(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
