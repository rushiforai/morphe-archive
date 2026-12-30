/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Copyright 2026 HushGram contributors <https://github.com/SysAdminDoc/HushGram>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.ghostMode

import app.crimera.patches.instagram.entity.directItem.DirectItemJsonParserFingerprint
import app.crimera.patches.instagram.entity.directItem.DirectThreadKeyToStringFingerprint
import app.crimera.patches.instagram.entity.directItem.jsonKeyFieldFingerprint
import app.crimera.patches.instagram.misc.download.reserveFreeRegisters
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.Constants.PREF_DESCRIPTOR
import app.crimera.patches.instagram.utils.Constants.USER_SESSION_CLASS
import app.crimera.patches.instagram.utils.enableSettings
import app.crimera.utils.changeFirstString
import app.crimera.utils.classNameToExtension
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val KEEP_READ_EXTENSION = "$PATCHES_DESCRIPTOR/dm/KeepChatsReadLocally;"
private const val DIRECT_THREAD_KEY = "Lcom/instagram/model/direct/DirectThreadKey;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val LIST_TYPE = "Ljava/util/List;"
private const val LONG_TYPE = "Ljava/lang/Long;"
private const val MAX_ITEM_CHAIN_DEPTH = 6

private val IGET_OPCODES = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)

internal object GetStoreGetterClassNameFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getStoreGetterClassName",
)

internal object GetStoreGetterMethodNameFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getStoreGetterMethodName",
)

internal object GetStoreClassNameFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getStoreClassName",
)

internal object GetApplyLifecycleClassNameFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getApplyLifecycleClassName",
)

internal object GetApplyLifecycleMethodNameFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getApplyLifecycleMethodName",
)

internal object GetThreadIdBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getThreadId",
)

internal object GetNewestMessageIdBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getNewestMessageId",
)

internal object GetCursorOfBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getCursorOf",
)

internal object GetCursorSessionBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getCursorSession",
)

internal object GetCursorItemsBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getCursorItems",
)

internal object GetCursorItemIdBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getCursorItemId",
)

internal object MoveCursorToBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "moveCursorTo",
)

internal object GetDirectMessageItemIdBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getDirectMessageItemId",
)

internal object GetDirectThreadKeyIdBridgeFingerprint : Fingerprint(
    definingClass = KEEP_READ_EXTENSION,
    name = "getDirectThreadKeyId",
)

private fun looksLikeCursorRead(method: Method): Boolean {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return false
    val code = method.implementation?.instructions?.toList() ?: return false
    if (code.none {
            it.opcode == Opcode.IGET_OBJECT &&
                it.getReference<FieldReference>()?.let { f -> f.definingClass == USER_SESSION_CLASS && f.name == "userId" } == true
        }
    ) {
        return false
    }
    if (code.none {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.getReference<MethodReference>()?.parameterTypes?.map(CharSequence::toString) == listOf(STRING_TYPE)
        }
    ) {
        return false
    }
    val hasLookup = code.any {
        val ref = it.getReference<MethodReference>() ?: return@any false
        (it.opcode == Opcode.INVOKE_STATIC && ref.returnType == "I" && ref.parameterTypes.size == 2) ||
            (it.opcode == Opcode.INVOKE_INTERFACE && ref.returnType == "J" && ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == DIRECT_THREAD_KEY)
    }
    return hasLookup && code.any { it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == LONG_TYPE }
}

internal object CursorReadFingerprint : Fingerprint(
    returnType = LIST_TYPE,
    parameters = listOf("L", DIRECT_THREAD_KEY),
    custom = { method, _ -> looksLikeCursorRead(method) },
)

private data class LocalCursorTargets(
    val readMethod: Method,
    val at: Int,
    val owner: String,
    val cursorField: FieldReference,
    val sessionField: FieldReference,
    val storeField: FieldReference,
    val storeType: String,
    val threadMethod: MethodReference,
    val threadType: String,
    val itemsField: FieldReference,
    val cursorType: String,
    val cursorIdField: FieldReference,
    val itemType: String,
    val itemIdField: FieldReference,
    val threadIdField: FieldReference,
)

private fun Instruction.writesAnyReg(reg: Int): Boolean {
    if (this is OneRegisterInstruction && opcode.setsRegister()) {
        return registerA == reg || (opcode.setsWideRegister() && registerA + 1 == reg)
    }
    return false
}

private fun MutableMethod.addAtControlFlowLabel(insertIndex: Int, instruction: String) {
    // Shift the original instruction past our call while keeping incoming branch labels on our call.
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructions(insertIndex + 1, instruction)
    removeInstruction(insertIndex)
}

private fun BytecodePatchContext.isPublicType(type: String): Boolean =
    classDefByOrNull(type)?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } == true

private fun BytecodePatchContext.isPublicField(field: FieldReference): Boolean =
    classDefByOrNull(field.definingClass)?.fields
        ?.firstOrNull { it.name == field.name && it.type == field.type }
        ?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } == true

private fun BytecodePatchContext.isPublicMethod(ref: MethodReference): Boolean =
    classDefByOrNull(ref.definingClass)?.methods
        ?.firstOrNull {
            it.name == ref.name && it.paramList() == ref.parameterTypes.map(CharSequence::toString) &&
                it.returnType == ref.returnType
        }
        ?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } == true

private fun BytecodePatchContext.resolveDirectMessageItemIdField(itemType: String): FieldReference? {
    val parserMatch = DirectItemJsonParserFingerprint.matchOrNull() ?: return null
    val parserClass = parserMatch.originalClassDef.type
    val insns = parserMatch.method.implementation?.instructions?.toList() ?: return null
    val matches = parserMatch.instructionMatches
    val xmaIndex = matches.getOrNull(2)?.index ?: return null
    val retIndex = matches.lastOrNull()?.index ?: return null
    val baseParserClass = insns.subList(xmaIndex, retIndex)
        .firstOrNull { ins ->
            ins.opcode == Opcode.INVOKE_STATIC &&
                ins.getReference<MethodReference>()?.let { m ->
                    m.returnType == "V" && m.parameterTypes.map(CharSequence::toString).let { pts ->
                        pts.size == 3 && pts[0].startsWith("L") && pts[1].startsWith("L") && pts[2] == STRING_TYPE
                    }
                } == true
        }?.getReference<MethodReference>()?.definingClass ?: parserClass
    val itemIdField = jsonKeyFieldFingerprint("item_id", baseParserClass).matchOrNull()
        ?.instructionMatches?.lastOrNull()?.fieldReference ?: return null
    if (itemIdField.type != STRING_TYPE) return null
    val itemChain = generateSequence(classDefByOrNull(itemType)) { it.superclass?.let(::classDefByOrNull) }.toList()
    if (itemChain.none { it.type == itemIdField.definingClass }) return null
    return itemIdField
}

private fun BytecodePatchContext.findLocalCursorTargets(threadIdField: FieldReference): LocalCursorTargets? {
    val read = CursorReadFingerprint.matchAllOrNull()?.singleOrNull()?.method ?: return null
    val code = read.implementation?.instructions?.toList() ?: return null
    val self = read.localCount()
    fun readsSelf(at: Int) = (code[at] as? TwoRegisterInstruction)?.registerB == self

    val fetch = code.indices.singleOrNull { at ->
        code[at].opcode == Opcode.INVOKE_INTERFACE && code[at].getReference<MethodReference>()?.let {
            it.parameterTypes.map(CharSequence::toString) == listOf(STRING_TYPE) &&
                it.returnType.startsWith("L") && it.returnType != STRING_TYPE
        } == true
    } ?: return null
    val cursorType = code[fetch].getReference<MethodReference>()?.returnType ?: return null
    val storeAt = code.indices.drop(fetch + 1).take(2).singleOrNull { code[it].opcode == Opcode.IPUT_OBJECT }
        ?.takeIf { code[it].getReference<FieldReference>()?.type == cursorType && readsSelf(it) } ?: return null
    val cursorField = code[storeAt].getReference<FieldReference>() ?: return null
    val sessionField = code.indices
        .filter { code[it].opcode == Opcode.IGET_OBJECT && readsSelf(it) && code[it].getReference<FieldReference>()?.type == USER_SESSION_CLASS }
        .mapNotNull { code[it].getReference<FieldReference>() }
        .distinctBy { it.name }
        .singleOrNull() ?: return null

    // Find store interface ask (e.g., X.00DY.Bv8(cursor, DirectThreadKey)J) or direct walk inside reader.
    val asks = code.indices.filter { at ->
        code[at].opcode == Opcode.INVOKE_INTERFACE && code[at].getReference<MethodReference>()?.let {
            it.returnType == "J" && it.parameterTypes.map(CharSequence::toString) == listOf(cursorType, DIRECT_THREAD_KEY)
        } == true
    }
    val asked: Pair<String, Method>? = if (asks.isEmpty()) {
        null
    } else {
        val askRef = code[asks.singleOrNull() ?: return null].getReference<MethodReference>() ?: return null
        val kind = askRef.definingClass
        val impls = mutableListOf<ClassDef>()
        var extended = false
        classDefForEach { cls ->
            if (kind !in cls.interfaces) return@classDefForEach
            if (AccessFlags.INTERFACE.isSet(cls.accessFlags)) extended = true else impls.add(cls)
        }
        if (extended) return null
        val storeImpl = impls.singleOrNull() ?: return null
        val walkMethod = storeImpl.methods.singleOrNull {
            it.name == askRef.name &&
                it.paramList() == askRef.parameterTypes.map(CharSequence::toString) &&
                it.returnType == askRef.returnType &&
                it.implementation != null
        } ?: return null
        kind to walkMethod
    }

    val walk = asked?.second?.implementation?.instructions?.toList() ?: code
    val indexRef = walk.indices.filter { at ->
        walk[at].opcode == Opcode.INVOKE_STATIC && walk[at].getReference<MethodReference>()?.let {
            it.returnType == "I" && it.parameterTypes.map(CharSequence::toString).let { p -> p.size == 2 && p[0] == cursorType }
        } == true
    }.mapNotNull { walk[it].getReference<MethodReference>() }.distinctBy { it.name }.singleOrNull() ?: return null
    val threadType = indexRef.parameterTypes[1].toString()

    val threadAt = walk.indices.singleOrNull { at ->
        walk[at].opcode == Opcode.INVOKE_VIRTUAL && walk[at].getReference<MethodReference>()?.let {
            it.parameterTypes.map(CharSequence::toString) == listOf(DIRECT_THREAD_KEY) && it.returnType == threadType
        } == true
    } ?: return null
    val threadMethod = walk[threadAt].getReference<MethodReference>() ?: return null
    val storeField = if (asked == null) {
        val castAt = (threadAt - 1 downTo maxOf(0, threadAt - 4)).firstOrNull {
            code[it].opcode == Opcode.CHECK_CAST && code[it].getReference<TypeReference>()?.type == threadMethod.definingClass
        } ?: return null
        val fieldAt = castAt - 1
        if (fieldAt < 0 || code[fieldAt].opcode != Opcode.IGET_OBJECT || !readsSelf(fieldAt) ||
            (code[fieldAt] as OneRegisterInstruction).registerA != (code[castAt] as OneRegisterInstruction).registerA
        ) {
            return null
        }
        code[fieldAt].getReference<FieldReference>() ?: return null
    } else {
        val (kind, walker) = asked
        val callReg = when (val insn = walk[threadAt]) {
            is FiveRegisterInstruction -> insn.registerC
            is RegisterRangeInstruction -> insn.startRegister
            else -> return null
        }
        if (threadMethod.definingClass != walker.definingClass || callReg != walker.localCount()) {
            return null
        }
        code.indices.filter { code[it].opcode == Opcode.IGET_OBJECT && readsSelf(it) && code[it].getReference<FieldReference>()?.type == kind }
            .mapNotNull { code[it].getReference<FieldReference>() }
            .distinctBy { it.name }
            .singleOrNull() ?: return null
    }

    val itemsField = walk.indices
        .filter {
            walk[it].opcode == Opcode.IGET_OBJECT &&
                walk[it].getReference<FieldReference>()?.let { f -> f.definingClass == threadType && f.type == LIST_TYPE } == true
        }
        .mapNotNull { walk[it].getReference<FieldReference>() }
        .distinctBy { it.name }
        .singleOrNull() ?: return null

    val itemType = walk.indices.filter { at ->
        walk[at].opcode == Opcode.INVOKE_INTERFACE &&
            walk[at].getReference<MethodReference>()?.let { it.definingClass == LIST_TYPE && it.name == "get" } == true &&
            walk.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            walk.getOrNull(at + 2)?.opcode == Opcode.CHECK_CAST
    }.mapNotNull { walk[it + 2].getReference<TypeReference>()?.type }.distinct().singleOrNull() ?: return null

    val firstRead = code.indices.firstOrNull {
        it > storeAt && code[it].opcode == Opcode.IGET_OBJECT && readsSelf(it) && code[it].getReference<FieldReference>()?.type == LONG_TYPE
    } ?: return null

    // Verify p0 (this), p1 (source), p2 (key) are never overwritten before firstRead.
    for (at in 0 until firstRead) {
        if (code[at].writesAnyReg(self) || code[at].writesAnyReg(self + 1) || code[at].writesAnyReg(self + 2)) {
            return null
        }
    }

    val cursorClass = classDefByOrNull(cursorType) ?: return null
    val cursorChain = generateSequence(cursorClass) { it.superclass?.let(::classDefByOrNull) }.toList()
    val lookup = classDefByOrNull(threadType)?.methods?.singleOrNull {
        it.name == indexRef.name &&
            it.paramList() == indexRef.parameterTypes.map(CharSequence::toString) &&
            it.returnType == "I"
    } ?: return null
    val firstInsn = lookup.implementation?.instructions?.firstOrNull() ?: return null
    val cursorIdField = firstInsn.getReference<FieldReference>()?.takeIf {
        firstInsn.opcode == Opcode.IGET_OBJECT && it.type == STRING_TYPE && cursorChain.any { c -> c.type == it.definingClass }
    } ?: return null

    val itemIdField = resolveDirectMessageItemIdField(itemType) ?: return null
    val owner = read.definingClass

    // Ensure every type/field/method accessed by the zero-reflection bridges is public.
    val requiredTypes = listOf(owner, threadMethod.definingClass, threadType, cursorType, cursorIdField.definingClass, itemType, itemIdField.definingClass)
    if (requiredTypes.any { !isPublicType(it) }) return null
    if (!isPublicField(cursorField) || !isPublicField(sessionField) || !isPublicField(storeField) ||
        !isPublicField(itemsField) || !isPublicField(cursorIdField) || !isPublicField(itemIdField) ||
        !isPublicField(threadIdField) || !isPublicMethod(threadMethod)
    ) {
        return null
    }

    return LocalCursorTargets(
        readMethod = read,
        at = firstRead,
        owner = owner,
        cursorField = cursorField,
        sessionField = sessionField,
        storeField = storeField,
        storeType = threadMethod.definingClass,
        threadMethod = threadMethod,
        threadType = threadType,
        itemsField = itemsField,
        cursorType = cursorType,
        cursorIdField = cursorIdField,
        itemType = itemType,
        itemIdField = itemIdField,
        threadIdField = threadIdField,
    )
}

private fun Method.paramList(): List<String> = parameterTypes.map(CharSequence::toString)

private fun Method.localCount(): Int {
    val impl = implementation ?: return 0
    val paramRegs = parameterTypes.sumOf {
        when (it.toString()) {
            "J", "D" -> 2
            else -> 1
        }
    } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return impl.registerCount - paramRegs
}

private fun Instruction.writesReg(reg: Int): Boolean {
    val dest = (this as? OneRegisterInstruction)?.registerA ?: return false
    return opcode.setsRegister() && (dest == reg || opcode.setsWideRegister() && dest + 1 == reg)
}

private fun BytecodePatchContext.findApplyLifecycleMethod(seenMutationType: String): Method? {
    val matches = mutableListOf<Method>()
    classDefForEach { classDef ->
        for (m in classDef.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
            val params = m.paramList()
            if (params.size != 3 || params[0] != seenMutationType || params[2] != STRING_TYPE) continue
            val hasLifecycleString = m.implementation?.instructions?.any {
                it.opcode == Opcode.CONST_STRING &&
                    it.getReference<StringReference>()?.string == "Invalid lifecycleState: "
            } == true
            if (hasLifecycleString) matches.add(m)
        }
    }
    return matches.singleOrNull()
}

private fun BytecodePatchContext.findStoreGetterMethod(
    applyLifecycle: Method,
    storeType: String,
): MethodReference? {
    val matches = mutableSetOf<MethodReference>()
    classDefForEach { classDef ->
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val callsApply = insns.any {
                it.opcode == Opcode.INVOKE_STATIC &&
                    it.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == applyLifecycle.definingClass && ref.name == applyLifecycle.name
                    } == true
            }
            if (!callsApply) continue
            for (insn in insns) {
                if (insn.opcode != Opcode.INVOKE_STATIC) continue
                val ref = insn.getReference<MethodReference>() ?: continue
                if (ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == USER_SESSION_CLASS &&
                    ref.returnType == storeType
                ) {
                    matches.add(ref)
                }
            }
        }
    }
    return matches.singleOrNull()
}

private data class ReadHereTargets(
    val summaryType: String,
    val unreadMethod: Method,
    val seenMethod: Method,
    val threadKeyMethod: Method,
    val threadIdField: FieldReference,
    val newestItemChain: List<FieldReference>,
    val flagMethods: List<MethodReference>,
)

private fun lockedGetterRefs(getter: Method, holderField: FieldReference): List<String>? {
    val code = getter.implementation?.instructions?.toList() ?: return null
    if (code.size < 4 || code[0].opcode != Opcode.IGET_OBJECT) return null
    if (code[0].getReference<FieldReference>() != holderField) return null
    val self = getter.localCount()
    val held = (code[0] as TwoRegisterInstruction).registerA
    if ((code[0] as TwoRegisterInstruction).registerB != self) return null
    if (code[1].opcode != Opcode.MONITOR_ENTER || (code[1] as OneRegisterInstruction).registerA != held) {
        return null
    }
    val exit = code.indices.firstOrNull {
        code[it].opcode == Opcode.MONITOR_EXIT && (code[it] as OneRegisterInstruction).registerA == held
    } ?: return null
    if (exit < 3 || code.getOrNull(exit + 1)?.opcode != Opcode.RETURN) return null
    return code.subList(2, exit).mapNotNull { it.getReference<Reference>()?.toString() }
}

private fun traceNewestItemChain(
    method: Method,
    code: List<Instruction>,
    callIndex: Int,
    itemReg: Int,
): List<FieldReference>? {
    val self = method.localCount()
    val chain = ArrayDeque<FieldReference>()
    var use = callIndex
    var held = itemReg
    while (held != self) {
        if (chain.size == MAX_ITEM_CHAIN_DEPTH) return null
        val read = (use - 1 downTo 0).firstOrNull { code[it].writesReg(held) } ?: return null
        val field = code[read].getReference<FieldReference>() ?: return null
        if (code[read].opcode != Opcode.IGET_OBJECT) return null
        chain.addFirst(field)
        use = read
        held = (code[read] as TwoRegisterInstruction).registerB
    }
    if (chain.isEmpty() || chain.first().definingClass != method.definingClass || chain.last().type != STRING_TYPE) {
        return null
    }
    return chain.toList()
}

private fun BytecodePatchContext.findReadHereTargets(
    applyLifecycle: Method,
    storeType: String,
): ReadHereTargets? {
    val threadIdField = DirectThreadKeyToStringFingerprint.matchOrNull()
        ?.instructionMatches?.firstOrNull()?.fieldReference ?: return null
    if (threadIdField.definingClass != DIRECT_THREAD_KEY || threadIdField.type != STRING_TYPE) return null

    // Find the thread summary interface passed to DirectThreadStore.EmM(summary, seenMarker, String).
    val chatInterface = applyLifecycle.implementation?.instructions
        ?.firstOrNull { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE &&
                insn.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == storeType && ref.parameterTypes.size == 3 &&
                        ref.parameterTypes[2].toString() == STRING_TYPE
                } == true
        }
        ?.getReference<MethodReference>()
        ?.parameterTypes?.firstOrNull()?.toString() ?: return null

    val allClasses = mutableListOf<ClassDef>()
    classDefForEach { allClasses.add(it) }
    val kinds = mutableSetOf(chatInterface)
    while (true) {
        val more = allClasses.filter {
            AccessFlags.INTERFACE.isSet(it.accessFlags) &&
                it.type !in kinds && it.interfaces.any(kinds::contains)
        }
        if (more.isEmpty()) break
        more.mapTo(kinds) { it.type }
    }

    val summaryClass = allClasses.filter { cls ->
        !AccessFlags.INTERFACE.isSet(cls.accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(cls.accessFlags) &&
            !cls.type.startsWith("Lapp/morphe/extension/") &&
            cls.interfaces.any(kinds::contains) &&
            cls.methods.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.paramList() == listOf(USER_SESSION_CLASS) && it.returnType == "Z" } &&
            cls.methods.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.paramList() == listOf(STRING_TYPE, STRING_TYPE, STRING_TYPE) && it.returnType == "Z" } &&
            cls.methods.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.paramList().isEmpty() && it.returnType == DIRECT_THREAD_KEY }
    }.singleOrNull() ?: return null

    val unreadMethod = summaryClass.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
            it.paramList() == listOf(USER_SESSION_CLASS) && it.returnType == "Z"
    } ?: return null
    val unreadCode = unreadMethod.implementation?.instructions?.toList() ?: return null
    val self = unreadMethod.localCount()
    if (self < 2) return null

    val compareIndex = unreadCode.indices.singleOrNull { at ->
        unreadCode[at].opcode == Opcode.INVOKE_VIRTUAL &&
            unreadCode[at].getReference<MethodReference>()?.let { ref ->
                ref.definingClass == summaryClass.type &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf(STRING_TYPE, STRING_TYPE, STRING_TYPE) &&
                    ref.returnType == "Z"
            } == true
    } ?: return null
    val seenRef = unreadCode[compareIndex].getReference<MethodReference>() ?: return null
    val seenMethod = summaryClass.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
            it.name == seenRef.name && it.paramList() == listOf(STRING_TYPE, STRING_TYPE, STRING_TYPE) &&
            it.returnType == "Z"
    } ?: return null
    if (seenMethod.localCount() < 3) return null

    val itemReg = (unreadCode[compareIndex] as FiveRegisterInstruction).registerE
    val newestItemChain = traceNewestItemChain(unreadMethod, unreadCode, compareIndex, itemReg) ?: return null

    // Verify all bridge fields/methods are public.
    val threadKeyMethod = summaryClass.methods.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.paramList().isEmpty() && it.returnType == DIRECT_THREAD_KEY
    } ?: return null
    if (!AccessFlags.PUBLIC.isSet(threadKeyMethod.accessFlags)) return null
    for (field in newestItemChain) {
        val owner = classDefByOrNull(field.definingClass) ?: return null
        val def = owner.fields.firstOrNull { it.name == field.name && it.type == field.type } ?: return null
        if (!AccessFlags.PUBLIC.isSet(def.accessFlags)) return null
    }

    // Collect direct flag calls (e.g., E6h) and inlined locked-body getters (e.g., E6i, EOQ)
    // checked before newestItem so manual Mark as unread and pending visual items still show unread.
    val directFlags = unreadCode.indices.take(compareIndex).mapNotNull { at ->
        val insn = unreadCode[at]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
        if ((insn as FiveRegisterInstruction).registerC != self) return@mapNotNull null
        val ref = insn.getReference<MethodReference>() ?: return@mapNotNull null
        if (ref.definingClass == summaryClass.type && ref.parameterTypes.isEmpty() && ref.returnType == "Z") ref else null
    }

    val stop = unreadCode.indices.take(compareIndex)
        .firstOrNull { unreadCode[it].getReference<FieldReference>() in newestItemChain.drop(1) }
        ?: compareIndex
    val holderReads = unreadCode.indices.take(stop).filter {
        unreadCode[it].opcode == Opcode.IGET_OBJECT &&
            (unreadCode[it] as TwoRegisterInstruction).registerB == self
    }
    val inlinedFlags = when (holderReads.size) {
        0 -> emptyList()
        1 -> {
            val loadAt = holderReads.first()
            val holderField = unreadCode[loadAt].getReference<FieldReference>() ?: return null
            val holderReg = (unreadCode[loadAt] as OneRegisterInstruction).registerA
            val getters = summaryClass.methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                    it.paramList().isEmpty() && it.returnType == "Z"
            }.mapNotNull { getter -> lockedGetterRefs(getter, holderField)?.let { getter to it } }

            fun Instruction.readsHolder() =
                opcode in IGET_OPCODES && (this as TwoRegisterInstruction).registerB == holderReg
            fun Instruction.asksSummary() =
                opcode == Opcode.INVOKE_VIRTUAL &&
                    (this as FiveRegisterInstruction).registerC == self &&
                    getReference<MethodReference>()?.definingClass == summaryClass.type

            (loadAt + 1 until stop).filter { unreadCode[it].readsHolder() }.map { start ->
                val end = (start + 1 until stop).firstOrNull {
                    unreadCode[it].readsHolder() || unreadCode[it].asksSummary()
                } ?: stop
                val refs = unreadCode.subList(start, end).mapNotNull { it.getReference<Reference>()?.toString() }
                // Fail discovery rather than silently omitting an unmatched or ambiguous unread predicate.
                getters.singleOrNull { it.second == refs }?.first ?: return null
            }
        }
        else -> return null
    }

    val flagMethods = (directFlags + inlinedFlags).distinctBy { it.name }
    if (flagMethods.isEmpty()) return null
    for (flag in flagMethods) {
        val def = summaryClass.methods.firstOrNull {
            it.name == flag.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: return null
        if (!AccessFlags.PUBLIC.isSet(def.accessFlags)) return null
    }

    return ReadHereTargets(
        summaryType = summaryClass.type,
        unreadMethod = unreadMethod,
        seenMethod = seenMethod,
        threadKeyMethod = threadKeyMethod,
        threadIdField = threadIdField,
        newestItemChain = newestItemChain,
        flagMethods = flagMethods,
    )
}

@Suppress("unused")
val viewDmAnonymouslyPatch =
    bytecodePatch(
        name = "View DMs anonymously",
        default = true,
    ) {
        dependsOn(settingsPatch)
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
            val method = DMSeenFingerprint.method
            val insns = method.instructions.toList()
            val sendIndex = insns.indexOfLast { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    insn.getReference<MethodReference>()?.let { ref ->
                        ref.parameterTypes.size == 1 && ref.returnType == "Z"
                    } == true
            }

            var wiredLocalRead = false
            if (sendIndex >= 0 && insns[sendIndex] is FiveRegisterInstruction) {
                val mutationReg = (insns[sendIndex] as FiveRegisterInstruction).registerD
                val seenMutationType = insns.take(sendIndex)
                    .lastOrNull { insn ->
                        insn.opcode == Opcode.NEW_INSTANCE &&
                            insn is OneRegisterInstruction &&
                            insn.registerA == mutationReg
                    }
                    ?.getReference<TypeReference>()
                    ?.type

                val applyLifecycle = seenMutationType?.let { findApplyLifecycleMethod(it) }
                val storeType = applyLifecycle?.parameterTypes?.get(1)?.toString()
                val storeGetter = if (applyLifecycle != null && storeType != null) {
                    findStoreGetterMethod(applyLifecycle, storeType)
                } else {
                    null
                }
                val readHere = if (applyLifecycle != null && storeType != null) {
                    findReadHereTargets(applyLifecycle, storeType)
                } else {
                    null
                }

                if (applyLifecycle != null && storeType != null && storeGetter != null && readHere != null) {
                    GetStoreGetterClassNameFingerprint.changeFirstString(classNameToExtension(storeGetter.definingClass))
                    GetStoreGetterMethodNameFingerprint.changeFirstString(storeGetter.name)
                    GetStoreClassNameFingerprint.changeFirstString(classNameToExtension(storeType))
                    GetApplyLifecycleClassNameFingerprint.changeFirstString(classNameToExtension(applyLifecycle.definingClass))
                    GetApplyLifecycleMethodNameFingerprint.changeFirstString(applyLifecycle.name)

                    // Wire zero-reflection bridge readers for threadId and newestMessageId on the summary.
                    GetThreadIdBridgeFingerprint.method.addInstructions(
                        0,
                        """
                        check-cast p0, ${readHere.summaryType}
                        invoke-virtual {p0}, ${readHere.summaryType}->${readHere.threadKeyMethod.name}()$DIRECT_THREAD_KEY
                        move-result-object p0
                        if-eqz p0, :piko_no_key
                        iget-object p0, p0, ${readHere.threadIdField}
                        return-object p0
                        :piko_no_key
                        const/4 p0, 0x0
                        return-object p0
                        """.trimIndent(),
                    )
                    val chainChecks = readHere.newestItemChain.dropLast(1).joinToString("\n") {
                        "iget-object p0, p0, $it\nif-eqz p0, :piko_no_item"
                    }
                    GetNewestMessageIdBridgeFingerprint.method.addInstructions(
                        0,
                        """
                        check-cast p0, ${readHere.summaryType}
                        $chainChecks
                        iget-object p0, p0, ${readHere.newestItemChain.last()}
                        return-object p0
                        :piko_no_item
                        const/4 p0, 0x0
                        return-object p0
                        """.trimIndent(),
                    )

                    // Hook summary's unread(UserSession)Z so locally read chats stay read after refresh/restart,
                    // while still respecting manual Mark as unread and pending visual-item flags.
                    val mutableSummary = mutableClassDefBy(readHere.summaryType)
                    val mutableUnread = mutableSummary.methods.single {
                        it.name == readHere.unreadMethod.name &&
                            it.paramList() == readHere.unreadMethod.paramList() &&
                            it.returnType == "Z"
                    }
                    val flagChecks = readHere.flagMethods.joinToString("\n") { flag ->
                        """
                        invoke-virtual {v0}, ${flag.definingClass}->${flag.name}()Z
                        move-result v1
                        if-nez v1, :piko_instagram_unread
                        """.trimIndent()
                    }
                    mutableUnread.addInstructions(
                        0,
                        """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p1
                        invoke-static {v0, v1}, $KEEP_READ_EXTENSION->isReadHere(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v1
                        if-eqz v1, :piko_instagram_unread
                        $flagChecks
                        const/4 v0, 0x0
                        return v0
                        """.trimIndent(),
                        ExternalLabel("piko_instagram_unread", mutableUnread.getInstruction(0)),
                    )

                    // Hook summary's seen(accountId, itemId, senderId)Z so sync-filled unseen items
                    // matching a locally read message don't flip the row back to unread.
                    val mutableSeen = mutableSummary.methods.single {
                        it.name == readHere.seenMethod.name &&
                            it.paramList() == readHere.seenMethod.paramList() &&
                            it.returnType == "Z"
                    }
                    mutableSeen.addInstructions(
                        0,
                        """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p1
                        move-object/from16 v2, p2
                        invoke-static {v0, v1, v2}, $KEEP_READ_EXTENSION->isSeenHere(Ljava/lang/Object;$STRING_TYPE$STRING_TYPE)Z
                        move-result v0
                        if-eqz v0, :piko_instagram_seen
                        return v0
                        """.trimIndent(),
                        ExternalLabel("piko_instagram_seen", mutableSeen.getInstruction(0)),
                    )

                    val localCursor = findLocalCursorTargets(readHere.threadIdField)
                    if (localCursor != null) {
                        GetCursorOfBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.owner}
                            iget-object p0, p0, ${localCursor.cursorField}
                            return-object p0
                            """.trimIndent(),
                        )
                        GetCursorSessionBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.owner}
                            iget-object p0, p0, ${localCursor.sessionField}
                            return-object p0
                            """.trimIndent(),
                        )
                        GetCursorItemsBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.owner}
                            iget-object p0, p0, ${localCursor.storeField}
                            if-eqz p0, :piko_no_items
                            check-cast p0, ${localCursor.storeType}
                            check-cast p1, $DIRECT_THREAD_KEY
                            invoke-virtual {p0, p1}, ${localCursor.threadMethod.definingClass}->${localCursor.threadMethod.name}($DIRECT_THREAD_KEY)${localCursor.threadType}
                            move-result-object p0
                            if-eqz p0, :piko_no_items
                            iget-object p0, p0, ${localCursor.itemsField}
                            return-object p0
                            :piko_no_items
                            const/4 p0, 0x0
                            return-object p0
                            """.trimIndent(),
                        )
                        GetCursorItemIdBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.cursorType}
                            iget-object p0, p0, ${localCursor.cursorIdField}
                            return-object p0
                            """.trimIndent(),
                        )
                        MoveCursorToBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.cursorType}
                            iput-object p1, p0, ${localCursor.cursorIdField}
                            return-void
                            """.trimIndent(),
                        )
                        GetDirectMessageItemIdBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, ${localCursor.itemType}
                            iget-object p0, p0, ${localCursor.itemIdField}
                            return-object p0
                            """.trimIndent(),
                        )
                        GetDirectThreadKeyIdBridgeFingerprint.method.addInstructions(
                            0,
                            """
                            check-cast p0, $DIRECT_THREAD_KEY
                            iget-object p0, p0, ${localCursor.threadIdField}
                            return-object p0
                            """.trimIndent(),
                        )
                        val mutableReader = mutableClassDefBy(localCursor.owner).methods.single {
                            it.name == localCursor.readMethod.name &&
                                it.paramList() == localCursor.readMethod.paramList() &&
                                it.returnType == localCursor.readMethod.returnType
                        }
                        mutableReader.addAtControlFlowLabel(
                            localCursor.at,
                            "invoke-static/range {p0 .. p2}, $KEEP_READ_EXTENSION->localCursor(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }

                    val regs = method.reserveFreeRegisters(sendIndex, 5, 15)
                    val rFlag = regs[0]
                    val rSession = regs[1]
                    val rMut = regs[2]
                    val rThread = regs[3]
                    val rMsg = regs[4]
                    method.addInstructions(
                        sendIndex,
                        """
                        invoke-static {}, $PREF_DESCRIPTOR->viewDmAnonymously()Z
                        move-result v$rFlag
                        if-eqz v$rFlag, :piko_send_seen
                        move-object/from16 v$rSession, p0
                        move-object/from16 v$rMut, v$mutationReg
                        move-object/from16 v$rThread, p2
                        move-object/from16 v$rMsg, p3
                        invoke-static {v$rSession, v$rMut, v$rThread, v$rMsg}, $KEEP_READ_EXTENSION->markReadLocally(${USER_SESSION_CLASS}Ljava/lang/Object;$STRING_TYPE$STRING_TYPE)V
                        return-void
                        """.trimIndent(),
                        ExternalLabel("piko_send_seen", method.getInstruction(sendIndex)),
                    )
                    wiredLocalRead = true
                }
            }

            if (wiredLocalRead) {
                method.addInstructions(
                    1,
                    """
                    invoke-static {}, $PREF_DESCRIPTOR->shouldSkipSeenImmediately()Z
                    move-result t0
                    if-eqz t0, :piko_continue
                    return-void
                    """.trimIndent(),
                    ExternalLabel("piko_continue", method.getInstruction(1)),
                )
                enableSettings("keepChatsReadLocally")
            } else {
                method.addInstructions(
                    1,
                    """
                    invoke-static {}, $PREF_DESCRIPTOR->viewDmAnonymously()Z
                    move-result t0
                    if-eqz t0, :piko_continue
                    return-void
                    """.trimIndent(),
                    ExternalLabel("piko_continue", method.getInstruction(1)),
                )
            }
            enableSettings("viewDmAnonymously")
        }
    }
