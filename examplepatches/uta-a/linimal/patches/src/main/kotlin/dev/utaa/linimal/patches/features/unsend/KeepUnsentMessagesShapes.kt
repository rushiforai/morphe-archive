package dev.utaa.linimal.patches.features.unsend

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.utaa.linimal.patches.features.readers.READ_COUNT_REQUIRED_METHOD
import dev.utaa.linimal.patches.features.readers.labeledStringField
import dev.utaa.linimal.patches.util.BOOLEAN
import dev.utaa.linimal.patches.util.LONG
import dev.utaa.linimal.patches.util.STRING
import dev.utaa.linimal.patches.util.VOID
import dev.utaa.linimal.patches.util.branchTargetAddress
import dev.utaa.linimal.patches.util.instructionAddress
import dev.utaa.linimal.patches.util.instructionWritesRegister
import dev.utaa.linimal.patches.util.isDivertedInjectionIndex

/*
 * 送信取り消しメッセージ保持パッチで使う命令列の形状判定。
 * Android や patcher の context に依存しない純粋関数として定義し、合成命令列で unit test します。
 */

internal const val NOTIFIED_DESTROY_MESSAGE_FIELD = "NOTIFIED_DESTROY_MESSAGE"
internal const val UNSENT_MODE_SILENT = "SILENT"
internal const val UNSENT_MODE_NO_MARK = "NO_MARK"
internal const val UNSENT_MODE_NORMAL = "NORMAL"

internal const val OPERATION_PARAM1_MARKER = ", param1:"
internal const val OPERATION_PARAM2_MARKER = ", param2:"

internal const val CHAT_HISTORY_MESSAGE_DATA_MARKER = "ChatHistoryMessageData(localMessageId="
internal const val MAIN_MSG_SERVER_ID_MARKER = ", serverMessageId="
internal const val MAIN_MSG_CHAT_ID_MARKER = ", chatId="
internal const val MAIN_MSG_SENDER_MID_MARKER = ", senderMid="
internal const val MAIN_MSG_TYPE_MARKER = ", type="
internal const val SQUARE_MSG_SENDER_ID_MARKER = ", senderId="
internal const val SQUARE_MSG_IS_NORMAL_MARKER = ", isNormalMessage="

internal const val SYNC_SKIP_MARKER = "Skip(localMessageId="
internal const val IS_UNSENT_MESSAGE_METHOD = "isUnsentMessage"

internal const val SQUARE_UNSENT_TASK_SOURCE =
    "com.linecorp.line.square.domainrepo.impl.bo.chat.task.UpdateToUnsentSquareMessageTask\$updateToUnsentMessage\$2"

/** 通常チャット送信取消ハンドラ（`kk8.a1.b` 相当）の注入形状。 */
internal data class MainDestroyHandlerShape(
    val firstParamRegister: Int,
    val lastParamRegister: Int,
    val scratchRegister: Int,
    val successResultType: String,
    val successResultCtor: MethodReference,
)

/**
 * 通常チャットの送信取消ハンドラ（`b(u0, ee, Continuation)Object`）の入口注入形状を検証します。
 */
internal fun mainDestroyHandlerShape(
    isStatic: Boolean,
    parameterTypes: List<String>,
    registerCount: Int,
    instructions: List<Instruction>,
    handlerAddresses: Set<Int> = emptySet(),
): MainDestroyHandlerShape? {
    if (isStatic || parameterTypes.size != 3) {
        return null
    }
    if (parameterTypes.any { !isReferenceType(it) }) {
        return null
    }
    val parameterRegisterCount = 1 + parameterTypes.size
    val firstParam = registerCount - parameterRegisterCount
    if (firstParam < 1) {
        return null
    }
    if (isDivertedInjectionIndex(instructions, 0, handlerAddresses)) {
        return null
    }
    val hasSilent = instructions.any { it.opcode == Opcode.SGET_OBJECT && fieldReference(it)?.name == UNSENT_MODE_SILENT }
    val hasNoMark = instructions.any { it.opcode == Opcode.SGET_OBJECT && fieldReference(it)?.name == UNSENT_MODE_NO_MARK }
    val hasNormal = instructions.any { it.opcode == Opcode.SGET_OBJECT && fieldReference(it)?.name == UNSENT_MODE_NORMAL }
    if (!hasSilent || !hasNoMark || !hasNormal) {
        return null
    }
    if (registerReadBeforeWrite(instructions, 0, 0, handlerAddresses)) {
        return null
    }

    val ctors = instructions.indices.mapNotNull { index ->
        val insn = instructions[index]
        val ref = methodReference(insn)
        if (
            insn.opcode == Opcode.INVOKE_DIRECT &&
            ref != null &&
            ref.name == "<init>" &&
            ref.returnType == VOID &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(BOOLEAN)
        ) {
            val next = instructions.getOrNull(index + 1)
            val receiver = invokeRegisters(insn)?.firstOrNull()
            if (next?.opcode == Opcode.RETURN_OBJECT && (next as? OneRegisterInstruction)?.registerA == receiver) {
                ref
            } else {
                null
            }
        } else {
            null
        }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    val successCtor = ctors.singleOrNull() ?: return null

    return MainDestroyHandlerShape(
        firstParamRegister = firstParam,
        lastParamRegister = firstParam + 2,
        scratchRegister = 0,
        successResultType = successCtor.definingClass,
        successResultCtor = successCtor,
    )
}

/** Operation Thrift クラス（`jm8.ee` 相当）の `param1`（chatId）と `param2`（serverMessageId）。 */
internal data class OperationParamFields(
    val chatIdField: FieldReference,
    val serverMessageIdField: FieldReference,
)

/**
 * `Operation` の `(StringBuilder)V` helper 命令列から `", param1:"` と `", param2:"` に続く
 * String field を一意に抽出します。
 */
internal fun operationParamFieldsFromAppend(
    operationType: String,
    instructions: List<Instruction>,
): OperationParamFields? {
    val param1 = firstStringFieldAfterMarker(operationType, instructions, OPERATION_PARAM1_MARKER) ?: return null
    val param2 = firstStringFieldAfterMarker(operationType, instructions, OPERATION_PARAM2_MARKER) ?: return null
    if (param1.name == param2.name) {
        return null
    }
    return OperationParamFields(chatIdField = param1, serverMessageIdField = param2)
}

/** 通常チャットのローカルメッセージモデル（`ne8.b` 相当）のフィールド群。 */
internal data class MainChatMessageFields(
    val type: String,
    val localMessageId: FieldReference,
    val serverMessageId: FieldReference,
    val chatId: FieldReference,
    val senderMid: FieldReference,
    val messageType: FieldReference,
)

/**
 * `ChatHistoryMessageData.toString()`（通常チャット側、`, senderMid=` と `, type=` を持つ）の命令列から
 * 必要な 5 フィールドを抽出します。
 */
internal fun mainChatMessageFieldsFromToString(
    type: String,
    instructions: List<Instruction>,
): MainChatMessageFields? {
    val headIndex = constStringIndex(instructions, CHAT_HISTORY_MESSAGE_DATA_MARKER) ?: return null
    val serverMarkerIndex = constStringIndex(instructions, MAIN_MSG_SERVER_ID_MARKER) ?: return null
    val chatMarkerIndex = constStringIndex(instructions, MAIN_MSG_CHAT_ID_MARKER) ?: return null
    val senderMarkerIndex = constStringIndex(instructions, MAIN_MSG_SENDER_MID_MARKER) ?: return null
    val typeMarkerIndex = constStringIndex(instructions, MAIN_MSG_TYPE_MARKER) ?: return null
    if (!(headIndex < serverMarkerIndex && serverMarkerIndex < chatMarkerIndex &&
            chatMarkerIndex < senderMarkerIndex && senderMarkerIndex < typeMarkerIndex)
    ) {
        return null
    }

    val localMessageId = firstFieldAfter(type, instructions, headIndex, Opcode.IGET_WIDE, LONG) ?: return null
    // R8 が `k4/h0.a(serverId, ", chatId=", chatId, sb)` にアウトライン化してもインラインでも、
    // `serverMarkerIndex` 以降で `localMessageId` と異なる最初の long field が必ず `serverMessageId` です。
    val serverMessageId = firstFieldAfter(
        type,
        instructions,
        serverMarkerIndex,
        Opcode.IGET_WIDE,
        LONG,
        excludeName = localMessageId.name,
    ) ?: return null
    val chatId = firstFieldAfter(type, instructions, chatMarkerIndex, Opcode.IGET_OBJECT, STRING) ?: return null
    val senderMid = firstFieldAfter(type, instructions, senderMarkerIndex, Opcode.IGET_OBJECT, STRING) ?: return null
    val messageType = firstFieldAfter(type, instructions, typeMarkerIndex, Opcode.IGET_OBJECT, null) ?: return null

    if (chatId.name == senderMid.name) {
        return null
    }
    return MainChatMessageFields(
        type = type,
        localMessageId = localMessageId,
        serverMessageId = serverMessageId,
        chatId = chatId,
        senderMid = senderMid,
        messageType = messageType,
    )
}

/** 通常チャット再同期アップデータ（`ke8.j.a` 相当）の注入形状。 */
internal data class MainSyncUpdateShape(
    val incomingParamRegister: Int,
    val existingParamRegister: Int,
    val scratchRegister: Int,
    val skipResultType: String,
    val skipResultCtor: MethodReference,
)

/**
 * 既存メッセージ更新メソッド（`a(incomingDto, existingMessage)result`）の入口注入形状を検証します。
 */
internal fun mainSyncUpdateShape(
    isStatic: Boolean,
    parameterTypes: List<String>,
    registerCount: Int,
    instructions: List<Instruction>,
    skipTypePredicate: (String) -> Boolean,
    handlerAddresses: Set<Int> = emptySet(),
): MainSyncUpdateShape? {
    if (isStatic || parameterTypes.size != 2 || parameterTypes.any { !isReferenceType(it) }) {
        return null
    }
    val parameterRegisterCount = 1 + parameterTypes.size
    val firstParam = registerCount - parameterRegisterCount
    if (firstParam < 1) {
        return null
    }
    if (isDivertedInjectionIndex(instructions, 0, handlerAddresses)) {
        return null
    }
    if (registerReadBeforeWrite(instructions, 0, 0, handlerAddresses)) {
        return null
    }
    val skipCtors = instructions.mapNotNull { insn ->
        val ref = methodReference(insn)
        if (
            insn.opcode == Opcode.INVOKE_DIRECT &&
            ref != null &&
            ref.name == "<init>" &&
            ref.returnType == VOID &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(LONG) &&
            skipTypePredicate(ref.definingClass)
        ) {
            ref
        } else {
            null
        }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    val skipCtor = skipCtors.singleOrNull() ?: return null

    return MainSyncUpdateShape(
        incomingParamRegister = firstParam + 1,
        existingParamRegister = firstParam + 2,
        scratchRegister = 0,
        skipResultType = skipCtor.definingClass,
        skipResultCtor = skipCtor,
    )
}

/** オープンチャットのローカルメッセージモデル（`rc6.d` 相当）のフィールド群。 */
internal data class SquareChatMessageFields(
    val type: String,
    val serverMessageId: FieldReference,
    val chatId: FieldReference,
    val senderId: FieldReference,
    val isNormalMessage: FieldReference,
)

/**
 * Square の `ChatHistoryMessageData.toString()`（`, senderId=` と `, isNormalMessage=` を持つ）から
 * 必要な 4 フィールドを抽出します。
 */
internal fun squareChatMessageFieldsFromToString(
    type: String,
    instructions: List<Instruction>,
): SquareChatMessageFields? {
    val headIndex = constStringIndex(instructions, CHAT_HISTORY_MESSAGE_DATA_MARKER) ?: return null
    val serverMarkerIndex = constStringIndex(instructions, MAIN_MSG_SERVER_ID_MARKER) ?: return null
    val chatMarkerIndex = constStringIndex(instructions, MAIN_MSG_CHAT_ID_MARKER) ?: return null
    val normalMarkerIndex = constStringIndex(instructions, SQUARE_MSG_IS_NORMAL_MARKER) ?: return null
    if (!(headIndex < serverMarkerIndex && serverMarkerIndex < chatMarkerIndex && chatMarkerIndex < normalMarkerIndex)) {
        return null
    }

    val localMessageId = firstFieldAfter(type, instructions, headIndex, Opcode.IGET_WIDE, LONG) ?: return null
    val serverMessageId = firstFieldAfter(
        type,
        instructions,
        serverMarkerIndex,
        Opcode.IGET_WIDE,
        LONG,
        excludeName = localMessageId.name,
    ) ?: return null
    val chatId = firstFieldAfter(type, instructions, chatMarkerIndex, Opcode.IGET_OBJECT, STRING) ?: return null
    val senderId = labeledStringField(type, instructions, SQUARE_MSG_SENDER_ID_MARKER) ?: return null
    val isNormalMessage = firstFieldAfter(type, instructions, normalMarkerIndex, Opcode.IGET_BOOLEAN, BOOLEAN)
        ?: return null

    if (chatId.name == senderId.name) {
        return null
    }
    return SquareChatMessageFields(
        type = type,
        serverMessageId = serverMessageId,
        chatId = chatId,
        senderId = senderId,
        isNormalMessage = isNormalMessage,
    )
}

/** オープンチャット送信取消タスク（`u76.q5.invokeSuspend` 相当）の注入形状。 */
internal data class SquareUnsentTaskShape(
    val injectionIndex: Int,
    val taskDepsType: String,
    val taskDepsRegister: Int,
    val chatIdWrapperType: String,
    val chatIdWrapperRegister: Int,
    val messageDataType: String,
    val messageDataRegister: Int,
    val scratchRegister: Int,
    val unitInstanceField: FieldReference,
    val transactionLambdaType: String,
)

/**
 * `UpdateToUnsentSquareMessageTask$updateToUnsentMessage$2.invokeSuspend` の形状を検証します。
 */
internal fun squareUnsentTaskShape(
    instructions: List<Instruction>,
    messageDataType: String,
    handlerAddresses: Set<Int> = emptySet(),
): SquareUnsentTaskShape? {
    val lambdaInitIndices = instructions.indices.filter { index ->
        val insn = instructions[index]
        val ref = methodReference(insn)
        (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            ref != null &&
            ref.name == "<init>" &&
            ref.returnType == VOID &&
            ref.parameterTypes.size == 7 &&
            ref.parameterTypes[2].toString() == STRING &&
            ref.parameterTypes[3].toString() == BOOLEAN &&
            ref.parameterTypes[4].toString() == messageDataType
    }
    val lambdaInitIndex = lambdaInitIndices.singleOrNull() ?: return null
    val lambdaInitRef = methodReference(instructions[lambdaInitIndex]) ?: return null
    val lambdaInitRegs = invokeRegisters(instructions[lambdaInitIndex]) ?: return null
    // regs: [0]=lambda, [1]=taskDeps, [2]=chatIdWrapper, [3]=serverMsgIdStr, [4]=isMarkEnabled(Z), [5]=messageData, [6]=senderName, [7..8]=createdTime(J)
    if (lambdaInitRegs.size != 9) {
        return null
    }
    val taskDepsType = lambdaInitRef.parameterTypes[0].toString()
    val chatIdWrapperType = lambdaInitRef.parameterTypes[1].toString()
    if (!isReferenceType(taskDepsType) || !isReferenceType(chatIdWrapperType)) {
        return null
    }
    val taskDepsReg = lambdaInitRegs[1]
    val chatIdWrapperReg = lambdaInitRegs[2]
    val flagReg = lambdaInitRegs[4]
    val messageDataReg = lambdaInitRegs[5]
    if (taskDepsReg !in 0..15 || chatIdWrapperReg !in 0..15 || messageDataReg !in 0..15 || flagReg !in 0..15) {
        return null
    }
    val injectionIndex = lambdaInitIndex + 1
    val txInvoke = instructions.getOrNull(injectionIndex) ?: return null
    if (txInvoke.opcode != Opcode.INVOKE_INTERFACE) {
        return null
    }
    val txArgs = invokeRegisters(txInvoke) ?: return null
    if (txArgs.size != 2 || txArgs[1] != lambdaInitRegs[0]) {
        return null
    }
    if (isDivertedInjectionIndex(instructions, injectionIndex, handlerAddresses)) {
        return null
    }
    if (flagReg == taskDepsReg || flagReg == chatIdWrapperReg || flagReg == messageDataReg ||
        registerIsEverReadFrom(instructions, injectionIndex, flagReg)
    ) {
        return null
    }
    val unitFields = instructions.indices.mapNotNull { index ->
        val insn = instructions[index]
        val next = instructions.getOrNull(index + 1)
        if (
            insn.opcode == Opcode.SGET_OBJECT &&
            next?.opcode == Opcode.RETURN_OBJECT &&
            (insn as? OneRegisterInstruction)?.registerA == (next as? OneRegisterInstruction)?.registerA
        ) {
            fieldReference(insn)
        } else {
            null
        }
    }.distinctBy { "${it.definingClass}->${it.name}:${it.type}" }
    val unitField = unitFields.singleOrNull() ?: return null

    return SquareUnsentTaskShape(
        injectionIndex = injectionIndex,
        taskDepsType = taskDepsType,
        taskDepsRegister = taskDepsReg,
        chatIdWrapperType = chatIdWrapperType,
        chatIdWrapperRegister = chatIdWrapperReg,
        messageDataType = messageDataType,
        messageDataRegister = messageDataReg,
        scratchRegister = flagReg,
        unitInstanceField = unitField,
        transactionLambdaType = lambdaInitRef.definingClass,
    )
}

/** オープンチャット送信取消 lambda（`u76.p5.invoke` 相当）から抽出する自分のメンバー ID 解決情報。 */
internal data class SquareMyMemberIdLookupShape(
    val baseChatWrapperType: String,
    val baseChatIdField: FieldReference,
    val threadChatWrapperType: String,
    val threadBaseChatIdField: FieldReference,
    val chatDataRepoField: FieldReference,
    val chatDataLookupMethod: MethodReference,
    val myMemberIdField: FieldReference,
)

/**
 * `u76.p5.invoke()` の命令列から、自分の Square メンバー ID を引くための型・フィールド・メソッドを抽出します。
 */
internal fun squareMyMemberIdLookupShape(
    instructions: List<Instruction>,
    taskDepsType: String,
    chatIdWrapperType: String,
): SquareMyMemberIdLookupShape? {
    val lookupIndices = instructions.indices.filter { index ->
        val prev = instructions.getOrNull(index - 1)
        val curr = instructions[index]
        val next1 = instructions.getOrNull(index + 1)
        val next2 = instructions.getOrNull(index + 2)
        val next3 = instructions.getOrNull(index + 3)
        val repoField = prev?.let { fieldReference(it) }
        val lookupRef = methodReference(curr)
        val memberIdField = next3?.let { fieldReference(it) }
        prev?.opcode == Opcode.IGET_OBJECT &&
            repoField?.definingClass == taskDepsType &&
            curr.opcode == Opcode.INVOKE_INTERFACE &&
            lookupRef != null &&
            lookupRef.definingClass == repoField.type &&
            lookupRef.parameterTypes.map(CharSequence::toString) == listOf(STRING) &&
            isReferenceType(lookupRef.returnType) &&
            next1?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            next2?.opcode == Opcode.IF_EQZ &&
            next3?.opcode == Opcode.IGET_OBJECT &&
            memberIdField?.definingClass == lookupRef.returnType &&
            memberIdField.type == STRING
    }
    val lookupIndex = lookupIndices.singleOrNull() ?: return null
    val repoField = fieldReference(instructions[lookupIndex - 1]) ?: return null
    val lookupMethod = methodReference(instructions[lookupIndex]) ?: return null
    val memberIdField = fieldReference(instructions[lookupIndex + 3]) ?: return null

    // lookupIndex の直前から後ろ向きに、直近の Thread / Base ラッパーの baseChatId 抽出ペア（2 箇所）を特定。
    val castFieldPairs = mutableListOf<FieldReference>()
    for (i in (lookupIndex - 2) downTo 0) {
        val checkCast = instructions[i]
        val iget = instructions[i + 1]
        if (checkCast.opcode == Opcode.CHECK_CAST && iget.opcode == Opcode.IGET_OBJECT) {
            val castType = typeReference(checkCast) ?: continue
            val field = fieldReference(iget) ?: continue
            if (field.definingClass == castType && field.type == STRING) {
                castFieldPairs += field
                if (castFieldPairs.size == 2) {
                    break
                }
            }
        }
    }
    if (castFieldPairs.size != 2) {
        return null
    }
    val baseField = castFieldPairs[1]
    val threadField = castFieldPairs[0]
    if (baseField.definingClass == threadField.definingClass || chatIdWrapperType.isEmpty()) {
        return null
    }

    return SquareMyMemberIdLookupShape(
        baseChatWrapperType = baseField.definingClass,
        baseChatIdField = baseField,
        threadChatWrapperType = threadField.definingClass,
        threadBaseChatIdField = threadField,
        chatDataRepoField = repoField,
        chatDataLookupMethod = lookupMethod,
        myMemberIdField = memberIdField,
    )
}

/**
 * メッセージ行 bind メソッドから、`isReadCountRequired()Z` を呼ぶ種別オブジェクトの取得元型
 * （`messageHolderType`、`bg1/h` 相当）だけを独立に抽出します。
 *
 * <p>`ReadReceiptReadersPatch` が `setVisibility` 周辺へ命令を挿入した後でも影響を受けません。</p>
 */
internal fun messageHolderTypeFromReadCountBind(instructions: List<Instruction>): String? {
    val kindTypes = instructions.indices.mapNotNull { index ->
        val insn = instructions[index]
        val ref = methodReference(insn)
        if (
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ref != null &&
            ref.name == READ_COUNT_REQUIRED_METHOD &&
            ref.returnType == BOOLEAN &&
            ref.parameterTypes.isEmpty()
        ) {
            val kindReg = invokeRegisters(insn)?.singleOrNull() ?: return@mapNotNull null
            // 直前の `invoke-virtual {msg}, <holder>-><getKind>()<kind>` + `move-result-object kindReg` を辿る。
            val moveResult = instructions.getOrNull(index - 1)
            val getKind = instructions.getOrNull(index - 2)
            val getKindRef = getKind?.let { methodReference(it) }
            if (
                moveResult?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (moveResult as? OneRegisterInstruction)?.registerA == kindReg &&
                getKind?.opcode == Opcode.INVOKE_VIRTUAL &&
                getKindRef != null &&
                getKindRef.returnType == ref.definingClass &&
                getKindRef.parameterTypes.isEmpty()
            ) {
                getKindRef.definingClass
            } else {
                null
            }
        } else {
            null
        }
    }.distinct()
    return kindTypes.singleOrNull()
}

internal fun constStringIndex(instructions: List<Instruction>, text: String): Int? =
    instructions.indices.singleOrNull { index ->
        val opcode = instructions[index].opcode
        (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
            ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }

private fun firstStringFieldAfterMarker(
    definingClass: String,
    instructions: List<Instruction>,
    marker: String,
): FieldReference? {
    val index = constStringIndex(instructions, marker) ?: return null
    return firstFieldAfter(definingClass, instructions, index, Opcode.IGET_OBJECT, STRING)
}

private fun firstFieldAfter(
    definingClass: String,
    instructions: List<Instruction>,
    afterIndex: Int,
    opcode: Opcode,
    expectedType: String?,
    excludeName: String? = null,
): FieldReference? = (afterIndex + 1 until instructions.size).asSequence()
    .map { instructions[it] }
    .filter { it.opcode == opcode }
    .mapNotNull { fieldReference(it) }
    .firstOrNull {
        it.definingClass == definingClass &&
            (expectedType == null || it.type == expectedType) &&
            (excludeName == null || it.name != excludeName)
    }

private fun isReferenceType(descriptor: String): Boolean =
    descriptor.startsWith("L") || descriptor.startsWith("[")

private fun fieldReference(instruction: Instruction): FieldReference? =
    (instruction as? ReferenceInstruction)?.reference as? FieldReference

private fun methodReference(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

private fun typeReference(instruction: Instruction): String? =
    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type

private fun invokeRegisters(instruction: Instruction): List<Int>? = when (instruction) {
    is FiveRegisterInstruction -> listOf(
        instruction.registerC,
        instruction.registerD,
        instruction.registerE,
        instruction.registerF,
        instruction.registerG,
    ).take(instruction.registerCount)
    is RegisterRangeInstruction -> (0 until instruction.registerCount).map { instruction.startRegister + it }
    else -> null
}

/**
 * [startIndex] 以降で、最初に [register] へアクセスする命令が「読み取り」になり得る場合に true を返します。
 *
 * <p>入口から書き込み命令 `W` までの間に `register` の読み取りが無く、かつ途中の分岐先（switch case 含む）
 * および例外ハンドラ先頭が `W` を飛び越していない（あるいは飛び越す経路で `register` を読まない）
 * 場合のみ安全（false）と判定します。</p>
 */
internal fun registerReadBeforeWrite(
    instructions: List<Instruction>,
    startIndex: Int,
    register: Int,
    handlerAddresses: Set<Int> = emptySet(),
): Boolean {
    var address = 0
    val addresses = instructions.map { insn -> address.also { address += insn.codeUnits } }
    val indexByAddress = addresses.withIndex().associate { (index, value) -> value to index }

    var maxForwardTargetAddress = -1
    for (i in startIndex until instructions.size) {
        val insn = instructions[i]
        if (instructionReadsRegister(insn, register)) {
            return true
        }
        val currentAddress = addresses[i]
        if (instructionWritesRegister(insn, register)) {
            if (maxForwardTargetAddress > currentAddress) {
                return true
            }
            // W より後ろへ飛ぶ例外ハンドラが存在する場合、そのハンドラ以降で register が読まれないことまで確認する。
            val laterHandlerIndex = handlerAddresses
                .filter { it > currentAddress }
                .mapNotNull { indexByAddress[it] }
                .minOrNull()
            return laterHandlerIndex != null && registerIsEverReadFrom(instructions, laterHandlerIndex, register)
        }
        if (insn is OffsetInstruction) {
            val targetAddress = branchTargetAddress(instructions, i) ?: return true
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                val payload = indexByAddress[targetAddress]?.let { instructions[it] } as? SwitchPayload ?: return true
                for (element in payload.switchElements) {
                    val caseAddr = currentAddress + element.offset
                    if (caseAddr < currentAddress) {
                        return registerIsEverReadFrom(instructions, i, register)
                    }
                    if (caseAddr > maxForwardTargetAddress) {
                        maxForwardTargetAddress = caseAddr
                    }
                }
            } else {
                if (targetAddress < currentAddress) {
                    return registerIsEverReadFrom(instructions, i, register)
                }
                if (targetAddress > maxForwardTargetAddress) {
                    maxForwardTargetAddress = targetAddress
                }
            }
        }
    }
    return false
}

/** [startIndex] 以降（末尾まで）に [register] を読む命令が 1 つでもあれば true を返します。 */
internal fun registerIsEverReadFrom(
    instructions: List<Instruction>,
    startIndex: Int,
    register: Int,
): Boolean = (startIndex until instructions.size).any { instructionReadsRegister(instructions[it], register) }

/** 命令が [register] を入力（wide 入力の上位半分・2addr の registerA を含む）として読むかどうか。 */
internal fun instructionReadsRegister(instruction: Instruction, register: Int): Boolean {
    val opcode = instruction.opcode
    val name = opcode.name
    return when (instruction) {
        is FiveRegisterInstruction -> {
            val regs = listOf(
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
            ).take(instruction.registerCount)
            register in regs
        }
        is RegisterRangeInstruction -> {
            register in instruction.startRegister until (instruction.startRegister + instruction.registerCount)
        }
        is ThreeRegisterInstruction -> {
            val writesA = opcode.setsRegister() || opcode.setsWideRegister()
            val aWide = !writesA && opcode == Opcode.APUT_WIDE
            val bWide = isWideBinarySourceB(opcode)
            val cWide = isWideBinarySourceC(opcode)
            val readsA = !writesA && matchesReg(instruction.registerA, register, aWide)
            val readsB = matchesReg(instruction.registerB, register, bWide)
            val readsC = matchesReg(instruction.registerC, register, cWide)
            readsA || readsB || readsC
        }
        is TwoRegisterInstruction -> {
            // dexlib2 の Opcode.name は "add-int/2addr" のような smali mnemonic を返します。
            val is2Addr = name.endsWith("/2addr")
            val writesA = opcode.setsRegister() || opcode.setsWideRegister()
            val readsA = (!writesA || is2Addr) && matchesReg(instruction.registerA, register, isWideTwoRegA(opcode))
            val readsB = matchesReg(instruction.registerB, register, isWideTwoRegB(opcode))
            readsA || readsB
        }
        is OneRegisterInstruction -> {
            val writesA = opcode.setsRegister() || opcode.setsWideRegister()
            if (writesA) {
                false
            } else {
                val wide = opcode == Opcode.RETURN_WIDE || opcode == Opcode.SPUT_WIDE
                matchesReg(instruction.registerA, register, wide)
            }
        }
        else -> false
    }
}

private fun matchesReg(baseReg: Int, targetReg: Int, wide: Boolean): Boolean =
    baseReg == targetReg || (wide && baseReg + 1 == targetReg)

private fun isWideTwoRegA(opcode: Opcode): Boolean = when (opcode) {
    Opcode.IPUT_WIDE,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR,
    Opcode.REM_LONG_2ADDR, Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR,
    Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    -> true
    else -> false
}

private fun isWideTwoRegB(opcode: Opcode): Boolean = when (opcode) {
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE,
    Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT, Opcode.LONG_TO_DOUBLE,
    Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR,
    Opcode.REM_LONG_2ADDR, Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR,
    Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    -> true
    else -> false
}

private fun isWideBinarySourceB(opcode: Opcode): Boolean = when (opcode) {
    Opcode.CMP_LONG, Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE,
    Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG,
    Opcode.AND_LONG, Opcode.OR_LONG, Opcode.XOR_LONG,
    Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG,
    Opcode.ADD_DOUBLE, Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE,
    -> true
    else -> false
}

private fun isWideBinarySourceC(opcode: Opcode): Boolean = when (opcode) {
    Opcode.CMP_LONG, Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE,
    Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG,
    Opcode.AND_LONG, Opcode.OR_LONG, Opcode.XOR_LONG,
    Opcode.ADD_DOUBLE, Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE,
    -> true
    else -> false
}
