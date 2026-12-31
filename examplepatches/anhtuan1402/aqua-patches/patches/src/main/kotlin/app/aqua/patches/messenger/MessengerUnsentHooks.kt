package app.aqua.patches.messenger

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val CQL_RESULT_SET = "Lcom/facebook/msys/mci/CQLResultSet;"
private const val BUBBLE_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val THREAD_KEY_TYPE = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val MESSAGES_NOTIFICATION_MANAGER = "Lcom/facebook/messaging/notify/client/MessagesNotificationManager;"
private const val NOTIFICATION_RECALLER = "NotificationRecaller"
private const val UNSEND_CLEAR_REASON = "UnsendMessage"
private const val RECALLED_BY_CLEARING = "new_message_notification_recalled_by_clearing"
private const val UNSENT_ROW_HELPER = "aquaUnsentRowText"
private const val UNSENT_RECALL_SINK = "$MESSENGER_KEEP_UNSENT->unsentRecall(Ljava/lang/String;)Z"

private val KEEP_UNSENT_PARAMETERS = listOf("Landroid/content/Intent;", BUBBLE_SESSION, "Ljava/lang/String;", "Ljava/util/Map;")
private val UNSENT_RECALL_PARAMETERS = listOf(BUBBLE_SESSION, "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;")
private val CLEAR_THREAD_PARAMETERS = listOf(BUBBLE_SESSION, THREAD_KEY_TYPE, "Ljava/lang/String;")
private val DROP_LOG_PARAMETERS = listOf(MESSAGES_NOTIFICATION_MANAGER, "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;")
private val STRING_LOADS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

internal data class UnsentMessageGetters(
    val rowInterface: String,
    val text: String,
    val messageId: String,
    val isUnsent: String,
    val otid: String,
    val timestamp: String,
    val sender: String,
    val contentType: String,
    val contentSubtype: String,
)

private class MessageColumn(val column: Int, val reader: String, val returns: String)

private val TEXT_COLUMN = MessageColumn(70, "getString", "Ljava/lang/String;")
private val MESSAGE_COLUMNS = listOf(
    TEXT_COLUMN,
    MessageColumn(19, "getString", "Ljava/lang/String;"), // message id
    MessageColumn(14, "getBoolean", "Z"), // is_unsent
    MessageColumn(34, "getString", "Ljava/lang/String;"), // offline threading id
    MessageColumn(74, "getLong", "J"), // timestamp
    MessageColumn(68, "getLong", "J"), // sender id
    MessageColumn(82, "getInteger", "I"), // content type
    MessageColumn(83, "getInteger", "I"), // content subtype
)

internal fun redexStringTables(classes: Iterable<ClassDef>): Map<String, Map<Int, String>> = buildMap {
    for (method in classes.asSequence().flatMap { it.methods }) {
        if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
            method.returnType != "Ljava/lang/String;" ||
            method.parameterTypes.map { it.toString() } != listOf("I")
        ) continue
        val code = method.implementation?.instructions?.toList() ?: continue
        val switch = code.firstOrNull()?.takeIf {
            it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
        } as? OffsetInstruction ?: continue
        val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        val indexAt = code.indices.associateBy { addresses[it] }
        val payload = indexAt[switch.codeOffset]?.let(code::get) as? SwitchPayload ?: continue
        val cases = payload.switchElements.mapNotNull { case ->
            val at = indexAt[case.offset] ?: return@mapNotNull null
            val load = code[at]
            val exit = code.getOrNull(at + 1)
            val string = ((load as? ReferenceInstruction)?.reference as? StringReference)?.string
            if (string == null ||
                load.opcode !in STRING_LOADS ||
                exit?.opcode != Opcode.RETURN_OBJECT ||
                (exit as OneRegisterInstruction).registerA != (load as OneRegisterInstruction).registerA
            ) {
                null
            } else {
                case.key to string
            }
        }.toMap()
        if (cases.isNotEmpty()) put(method.methodId(), cases)
    }
}

private fun Method.methodId(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.stringRefs(): Set<String> =
    implementation?.instructions?.asSequence()
        ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        ?.toSet()
        .orEmpty()

private fun List<Instruction>.tableLookupAt(at: Int, tables: Map<String, Map<Int, String>>): String? {
    val call = getOrNull(at) as? FiveRegisterInstruction ?: return null
    val table = tables[(call as? ReferenceInstruction)?.reference?.toString()] ?: return null
    val key = getOrNull(at - 1) ?: return null
    return if (call.opcode != Opcode.INVOKE_STATIC ||
        call.registerCount != 1 ||
        key.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
        (key as? OneRegisterInstruction)?.registerA != call.registerC
    ) {
        null
    } else {
        table[(key as? NarrowLiteralInstruction)?.narrowLiteral]
    }
}

private fun Method.tableStrings(tables: Map<String, Map<Int, String>>): Set<String> {
    val code = implementation?.instructions?.toList() ?: return emptySet()
    return code.indices.mapNotNull { code.tableLookupAt(it, tables) }.toSet()
}

private fun Method.readsColumn(column: MessageColumn): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) ||
        returnType != column.returns ||
        parameterTypes.map { it.toString() } != listOf("I")
    ) return false
    val code = implementation?.instructions?.toList() ?: return false
    return code.size <= 9 &&
        code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == column.column } &&
        code.any { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == CQL_RESULT_SET && it.name == column.reader
                } == true
        }
}

// 593 changed the result schema. Match an entire layout on one implementation.
private val MESSAGE_COLUMNS_593 = MESSAGE_COLUMNS.zip(listOf(61, 18, 13, 31, 63, 59, 69, 70)) { col, index ->
    MessageColumn(index, col.reader, col.returns)
}

internal fun resolveUnsentMessageGetters(classes: Iterable<ClassDef>): UnsentMessageGetters? {
    val rows = classes.asSequence()
        .filter { cls -> cls.methods.any { it.readsColumn(TEXT_COLUMN) || it.readsColumn(MESSAGE_COLUMNS_593.first()) } }
        .mapNotNull { cls ->
            if (cls.interfaces.size != 1) return@mapNotNull null
            val columns = if (cls.methods.any { it.readsColumn(TEXT_COLUMN) }) MESSAGE_COLUMNS else MESSAGE_COLUMNS_593
            val names = columns.map { column ->
                cls.methods.filter { it.readsColumn(column) }.map { it.name }.singleOrNull() ?: return@mapNotNull null
            }
            cls.interfaces.single().toString() to names
        }
        .distinct()
        .toList()
    val (rowInterface, names) = rows.singleOrNull() ?: return null
    return UnsentMessageGetters(
        rowInterface = rowInterface,
        text = names[0],
        messageId = names[1],
        isUnsent = names[2],
        otid = names[3],
        timestamp = names[4],
        sender = names[5],
        contentType = names[6],
        contentSubtype = names[7],
    )
}

internal fun ClassDef.isRowWrapper(): Boolean =
    AccessFlags.ABSTRACT.isSet(accessFlags) &&
        interfaces.size == 1 &&
        fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            .let { it.size == 1 && it[0].type == "Ljava/util/List;" } &&
        methods.any { it.name == "getCount" && it.returnType == "I" && it.parameterTypes.isEmpty() }

internal fun ClassDef.isCqlRowWrapper(getters: UnsentMessageGetters): Boolean {
    val cqlGetters = listOf(
        getters.otid to "Ljava/lang/String;",
        getters.timestamp to "J",
        getters.sender to "J",
        getters.contentType to "I",
        getters.contentSubtype to "I",
    )
    return getters.rowInterface.isNotEmpty() &&
        cqlGetters.all { (name, _) -> name.isNotEmpty() } &&
        !AccessFlags.ABSTRACT.isSet(accessFlags) &&
        !AccessFlags.INTERFACE.isSet(accessFlags) &&
        interfaces.map { it.toString() } == listOf(getters.rowInterface) &&
        methods.filter { it.name == "<init>" }.let { inits ->
            inits.isEmpty() || inits.any { it.parameterTypes.map { p -> p.toString() } == listOf(CQL_RESULT_SET) }
        } &&
        cqlGetters.all { (name, ret) ->
            methods.any {
                it.name == name && it.returnType == ret && it.parameterTypes.map { p -> p.toString() } == listOf("I")
            }
        }
}

internal fun ClassDef.hasMessageIdGetter(getters: UnsentMessageGetters): Boolean =
    getters.messageId.isNotEmpty() &&
        methods.any {
            it.name == getters.messageId &&
                it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes == listOf("I")
        }

internal fun Method.isKeepUnsentHandler(tables: Map<String, Map<Int, String>>): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) ||
        returnType != "V" ||
        parameterTypes.map(CharSequence::toString) != KEEP_UNSENT_PARAMETERS
    ) return false
    return stringRefs().any { it == "ACTION_REVOKE_MESSAGE" || it == "com.facebook.stella.ipc.messenger.ACTION_REVOKE_MESSAGE" } ||
        tableStrings(tables).any { "ACTION_REVOKE_MESSAGE" in it }
}

private fun Method.parameterRegister(n: Int): Int {
    val words = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation!!.registerCount - words + n
}

private fun MutableMethod.validateScratch() {
    val parameterWords = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if ((implementation?.registerCount ?: 0) <= parameterWords) {
        throw PatchException("Keep unsent messages: no local register in ${methodId()}")
    }
}

internal fun MutableMethod.injectKeepUnsentHandler() {
    validateScratch()
    val intentParam = 1
    if (parameterRegister(intentParam) > 15) {
        throw PatchException("Keep unsent messages: Intent param out of 4-bit register range in ${methodId()}")
    }
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $MESSENGER_KEEP_UNSENT->keepUnsent()Z
            move-result v0
            if-eqz v0, :stock_behavior
            const-string v0, "messenger_message_id"
            invoke-virtual {p$intentParam, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $MESSENGER_KEEP_UNSENT->recordUnsent(Ljava/lang/String;)V
            return-void
        """.trimIndent(),
        ExternalLabel("stock_behavior", getInstruction(0)),
    )
}

private fun MutableMethod.readsOneCqlColumn(getter: String, moveResult: Opcode, ret: Opcode): Boolean {
    val code = implementation!!.instructions.toList()
    if (code.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.CONST_16, Opcode.INVOKE_INTERFACE, moveResult, ret)) {
        return false
    }
    val read = (code[2] as ReferenceInstruction).reference as? MethodReference ?: return false
    val writes = listOf(1, 0, -1, 0, 0)
    return read.definingClass == CQL_RESULT_SET &&
        "${read.name}(${read.parameterTypes.joinToString("")})${read.returnType}" == getter &&
        code.indices.all { writes[it] < 0 || (code[it] as OneRegisterInstruction).registerA == writes[it] } &&
        implementation!!.registerCount == 4 &&
        !AccessFlags.STATIC.isSet(accessFlags)
}

private fun Instruction.fetchesOwnRow(wrapper: String): Boolean {
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    val args = this as? FiveRegisterInstruction ?: return false
    return call.definingClass == wrapper &&
        call.parameterTypes.map { it.toString() } == listOf(wrapper, "I") &&
        call.returnType.startsWith("L") &&
        args.registerCount == 2 &&
        args.registerC == 1 &&
        args.registerD == 2
}

internal fun MutableMethod.validateUnsentIndicator(getters: UnsentMessageGetters): Boolean {
    if (returnType != "Ljava/lang/String;" || parameterTypes != listOf("I")) {
        throw PatchException("Keep unsent messages: unsent_indicator hook must be (I)String in ${methodId()}")
    }
    if (readsOneCqlColumn("getString(II)Ljava/lang/String;", Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT)) {
        return true
    }
    val code = implementation!!.instructions.toList()
    // 593 outlines the column read into a shared static getter. v1 is p0 here.
    if (name == getters.text && implementation!!.registerCount == 3 &&
        !AccessFlags.STATIC.isSet(accessFlags) &&
        code.map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT)
    ) {
        val args = code[0] as FiveRegisterInstruction
        val ref = (code[0] as ReferenceInstruction).reference as MethodReference
        if (args.registerCount == 2 && args.registerC == 1 && args.registerD == 2 &&
            ref.parameterTypes.size == 2 && ref.parameterTypes[0].startsWith("L") &&
            ref.parameterTypes[1].toString() == "I" && ref.returnType == returnType &&
            code.drop(1).all { (it as OneRegisterInstruction).registerA == 0 }
        ) return true
    }
    val listShape = listOf(
        Opcode.IGET_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.CHECK_CAST,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT,
    )
    val helperShape = listOf(
        Opcode.INVOKE_STATIC,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.RETURN_OBJECT,
    )
    val shape = if (code.size == helperShape.size) helperShape else listShape
    if (code.size != shape.size ||
        code.map { it.opcode } != shape ||
        (code.last() as OneRegisterInstruction).registerA != 0 ||
        implementation!!.registerCount != 3 ||
        AccessFlags.STATIC.isSet(accessFlags) ||
        (shape == helperShape && !code[0].fetchesOwnRow(definingClass))
    ) {
        throw PatchException("Keep unsent messages: unexpected unsent_indicator shape in ${methodId()}")
    }
    return false
}

internal fun MutableMethod.injectUnsentIndicator(getters: UnsentMessageGetters) {
    val isCql = validateUnsentIndicator(getters)
    val code = implementation!!.instructions.toList()
    val returnIndex = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (isCql) {
        addInstructions(
            returnIndex,
            """
                invoke-static {p0, v0, p1}, $definingClass->$UNSENT_ROW_HELPER(${definingClass}Ljava/lang/String;I)Ljava/lang/String;
                move-result-object v0
            """.trimIndent(),
        )
        return
    }
    addInstructions(
        returnIndex,
        """
            invoke-virtual {p0, p1}, $definingClass->${getters.messageId}(I)Ljava/lang/String;
            move-result-object p1
            invoke-static {v0, p1}, $MESSENGER_KEEP_UNSENT->labelKeptUnsent(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
        """.trimIndent(),
    )
}

internal fun buildUnsentRowHelper(row: String, getters: UnsentMessageGetters): MutableMethod {
    val parameters = listOf(row, "Ljava/lang/String;", "I").map { ImmutableMethodParameter(it, null, null) }
    return MutableMethod(
        ImmutableMethod(
            row,
            UNSENT_ROW_HELPER,
            parameters,
            "Ljava/lang/String;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(12, emptyList(), null, null),
        ),
    ).apply {
        addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_KEEP_UNSENT->watchesUnsentRows()Z
                move-result v0
                if-nez v0, :watch_rows
                return-object p1
                :watch_rows
                move-object v0, p1
                invoke-virtual {p0, p2}, $row->${getters.messageId}(I)Ljava/lang/String;
                move-result-object v1
                invoke-virtual {p0, p2}, $row->${getters.otid}(I)Ljava/lang/String;
                move-result-object v2
                invoke-virtual {p0, p2}, $row->${getters.timestamp}(I)J
                move-result-wide v3
                invoke-virtual {p0, p2}, $row->${getters.sender}(I)J
                move-result-wide v5
                invoke-virtual {p0, p2}, $row->${getters.contentType}(I)I
                move-result v7
                invoke-virtual {p0, p2}, $row->${getters.contentSubtype}(I)I
                move-result v8
                invoke-static/range {v0 .. v8}, $MESSENGER_KEEP_UNSENT->labelKeptUnsentRow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJII)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}

internal fun ClassDef.checkUnsentRowHelper(getters: UnsentMessageGetters) {
    if (methods.any { it.name == UNSENT_ROW_HELPER }) {
        throw PatchException("Keep unsent messages: $type already has $UNSENT_ROW_HELPER")
    }
    val wanted = listOf(
        getters.messageId to "Ljava/lang/String;",
        getters.otid to "Ljava/lang/String;",
        getters.timestamp to "J",
        getters.sender to "J",
        getters.contentType to "I",
        getters.contentSubtype to "I",
    )
    for ((name, ret) in wanted) {
        if (methods.none {
                it.name == name && it.returnType == ret && it.parameterTypes == listOf("I") && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
        ) {
            throw PatchException("Keep unsent messages: $type missing $name(I)$ret")
        }
    }
}

internal fun MutableClass.addUnsentRowHelper(helper: MutableMethod) {
    methods.add(helper)
    directMethods.add(helper)
}

private fun MutableMethod.answersThroughStaticRowHelper(): Boolean {
    val code = implementation!!.instructions.toList()
    if (code.map { it.opcode } != listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN)) return false
    val call = (code[0] as ReferenceInstruction).reference as? MethodReference ?: return false
    val args = code[0] as FiveRegisterInstruction
    val params = call.parameterTypes.map { it.toString() }
    return call.returnType == "Z" &&
        params.size == 2 &&
        params[0].startsWith("L") &&
        params[1] == "I" &&
        args.registerCount == 2 &&
        args.registerC == 1 &&
        args.registerD == 2 &&
        (code[1] as OneRegisterInstruction).registerA == 0 &&
        (code[2] as OneRegisterInstruction).registerA == 0 &&
        implementation!!.registerCount == 3 &&
        !AccessFlags.STATIC.isSet(accessFlags)
}

internal fun MutableMethod.injectDeltaUnsent(getters: UnsentMessageGetters) {
    if (returnType != "Z" || parameterTypes != listOf("I")) {
        throw PatchException("Keep unsent messages: delta_unsent hook must be (I)Z in ${methodId()}")
    }
    if (!readsOneCqlColumn("getBoolean(II)Z", Opcode.MOVE_RESULT, Opcode.RETURN) && !answersThroughStaticRowHelper()) {
        val code = implementation!!.instructions.toList()
        if (code.size != 5 ||
            code[4].opcode != Opcode.RETURN ||
            code[0].opcode != Opcode.INVOKE_STATIC ||
            code[3].opcode != Opcode.MOVE_RESULT ||
            (code[3] as OneRegisterInstruction).registerA != 0 ||
            (code[4] as OneRegisterInstruction).registerA != 0 ||
            implementation!!.registerCount != 3 ||
            AccessFlags.STATIC.isSet(accessFlags)
        ) {
            throw PatchException("Keep unsent messages: unexpected delta_unsent shape in ${methodId()}")
        }
    }
    val returnIndex = implementation!!.instructions.toList().indexOfLast { it.opcode == Opcode.RETURN }
    addInstructions(
        returnIndex,
        """
            invoke-virtual {p0, p1}, $definingClass->${getters.messageId}(I)Ljava/lang/String;
            move-result-object p1
            invoke-static {v0, p1}, $MESSENGER_KEEP_UNSENT->suppressUnsent(ZLjava/lang/String;)Z
            move-result v0
        """.trimIndent(),
    )
}

internal fun Method.isUnsentRecall(): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) ||
        returnType != "Z" ||
        parameterTypes.map(CharSequence::toString) != UNSENT_RECALL_PARAMETERS
    ) return false
    return implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NOTIFICATION_RECALLER
    } == true
}

internal fun MutableMethod.injectUnsentRecall() {
    validateScratch()
    addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p2 .. p2}, $UNSENT_RECALL_SINK
            move-result v0
            if-eqz v0, :stock_behavior
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("stock_behavior", getInstruction(0)),
    )
}

private class UnsentClearSite(val reason: Int, val reasonRegister: Int, val idRegister: Int)

private fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.invokes(definingClass: String?, parameters: List<String>, returnType: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return (definingClass == null || reference.definingClass == definingClass) &&
        reference.returnType == returnType &&
        reference.parameterTypes.map(CharSequence::toString) == parameters
}

private fun Instruction.writes(register: Int): Boolean =
    opcode.setsRegister() &&
        this is OneRegisterInstruction &&
        (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))

private fun Method.unsentClearSite(): UnsentClearSite? {
    if (definingClass != MESSAGES_NOTIFICATION_MANAGER || RECALLED_BY_CLEARING !in stringRefs()) return null
    val code = implementation?.instructions?.toList() ?: return null
    val reasons = code.indices.filter { at ->
        val load = code[at]
        load.opcode in STRING_LOADS &&
            ((load as ReferenceInstruction).reference as StringReference).string == UNSEND_CLEAR_REASON &&
            code.getOrNull(at + 1)?.let { clear ->
                clear.invokes(MESSAGES_NOTIFICATION_MANAGER, CLEAR_THREAD_PARAMETERS, "V") &&
                    clear.argumentRegisters().lastOrNull() == (load as OneRegisterInstruction).registerA
            } == true
    }
    val reason = reasons.singleOrNull() ?: return null
    if (jumpTargets().let { reason in it || reason + 1 in it }) return null
    val recalls = code.filter { it.opcode !in STATIC_INVOKES && it.invokes(null, UNSENT_RECALL_PARAMETERS, "Z") }
    val id = recalls.singleOrNull()?.argumentRegisters()?.getOrNull(2) ?: return null
    val blockEnd = (reason + 2 until code.size).firstOrNull { !code[it].opcode.canContinue() } ?: return null
    val log = (reason + 2 until blockEnd).filter {
        code[it].opcode in STATIC_INVOKES && code[it].invokes(MESSAGES_NOTIFICATION_MANAGER, DROP_LOG_PARAMETERS, "V")
    }.singleOrNull() ?: return null
    if (code[log].argumentRegisters().getOrNull(2) != id || (reason until log).any { code[it].writes(id) }) return null
    return UnsentClearSite(reason, (code[reason] as OneRegisterInstruction).registerA, id)
}

internal fun findUnsentClearMethod(classes: Iterable<ClassDef>): Method? =
    classes.firstOrNull { it.type == MESSAGES_NOTIFICATION_MANAGER }
        ?.methods
        ?.filter { it.unsentClearSite() != null }
        ?.singleOrNull()

internal fun MutableMethod.injectUnsentClear() {
    val site = unsentClearSite()
        ?: throw PatchException("Keep unsent messages: cannot locate UnsendMessage clear site")
    val reason = "v${site.reasonRegister}"
    addInstructionsWithLabels(
        site.reason,
        """
            invoke-static/range {v${site.idRegister} .. v${site.idRegister}}, $UNSENT_RECALL_SINK
            move-result $reason
            if-eqz $reason, :stock_clear
            const-string $reason, "$UNSEND_CLEAR_REASON"
            goto :unsent_kept
        """.trimIndent(),
        ExternalLabel("stock_clear", getInstruction(site.reason)),
        ExternalLabel("unsent_kept", getInstruction(site.reason + 2)),
    )
}
