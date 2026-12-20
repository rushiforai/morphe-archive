package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.dexbacked.DexBuffer
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.w3c.dom.Document
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

internal val DEX_PUB = AccessFlags.PUBLIC.value
internal val DEX_PRIV = AccessFlags.PRIVATE.value
internal val DEX_PROT = AccessFlags.PROTECTED.value
internal val DEX_STATIC = AccessFlags.STATIC.value
internal val DEX_FINAL = AccessFlags.FINAL.value
internal val DEX_CTOR = AccessFlags.CONSTRUCTOR.value
internal val DEX_ABSTRACT = AccessFlags.ABSTRACT.value
internal val DEX_ENUM = AccessFlags.ENUM.value
internal val DEX_PUB_STATIC = DEX_PUB or DEX_STATIC
internal val DEX_PUB_FINAL = DEX_PUB or DEX_FINAL
internal val DEX_PRIV_FINAL = DEX_PRIV or DEX_FINAL
internal val DEX_STATIC_CTOR = DEX_STATIC or DEX_CTOR
internal val DEX_PUB_CTOR = DEX_PUB or DEX_CTOR
internal val DEX_PUB_ABSTRACT = DEX_PUB or DEX_ABSTRACT
internal val DEX_PUB_ENUM = DEX_PUB or DEX_ENUM

internal fun dexParams(vararg types: String): List<ImmutableMethodParameter> =
    types.map { ImmutableMethodParameter(it, emptySet(), null) }

internal fun dexField(owner: String, name: String, type: String, flags: Int = DEX_PUB): ImmutableField =
    ImmutableField(owner, name, type, flags, null, emptySet(), emptySet())

internal fun dexFieldRef(owner: String, name: String, type: String) =
    ImmutableFieldReference(owner, name, type)

internal fun dexMethodRef(owner: String, name: String, params: List<String> = emptyList(), ret: String = "V") =
    ImmutableMethodReference(owner, name, params, ret)

internal fun dexStrRef(value: String) = ImmutableStringReference(value)
internal fun dexTypeRef(type: String) = ImmutableTypeReference(type)

internal fun dexImpl(regs: Int, vararg insns: Instruction) =
    ImmutableMethodImplementation(regs, insns.toList(), emptyList(), emptyList())

internal fun dexMutableImpl(regs: Int, vararg insns: Instruction) =
    MutableMethodImplementation(dexImpl(regs, *insns))

internal fun dexMethod(
    owner: String,
    name: String,
    params: List<String> = emptyList(),
    ret: String = "V",
    flags: Int = DEX_PUB,
    regs: Int = 2,
    smali: String? = null,
    withLabels: Boolean = false,
    impl: MethodImplementation? = if (smali == null && !AccessFlags.ABSTRACT.isSet(flags)) dexImpl(regs, retVoidInsn()) else null,
): MutableMethod = ImmutableMethod(
    owner,
    name,
    params.map { ImmutableMethodParameter(it, emptySet(), null) },
    ret,
    flags,
    emptySet(),
    emptySet(),
    if (AccessFlags.ABSTRACT.isSet(flags)) null else (impl ?: MutableMethodImplementation(regs)),
).toMutable().apply {
    if (smali != null) {
        val text = smali.trimIndent()
        if (withLabels) addInstructionsWithLabels(0, text) else addInstructions(0, text)
    }
}

internal fun dexVoidMethod(
    owner: String,
    name: String,
    params: List<String> = emptyList(),
    regs: Int = 4,
    isStatic: Boolean = false,
    smali: String? = null,
): MutableMethod = dexMethod(
    owner = owner,
    name = name,
    params = params,
    ret = "V",
    flags = if (isStatic) DEX_PUB_STATIC else DEX_PUB,
    regs = regs,
    smali = smali,
)

internal fun dexClass(
    type: String,
    flags: Int = DEX_PUB,
    superClass: String = TYPE_OBJECT,
    interfaces: List<String> = emptyList(),
    fields: List<Field> = emptyList(),
    methods: List<Method> = emptyList(),
): ImmutableClassDef = ImmutableClassDef(type, flags, superClass, interfaces, null, emptySet(), fields, methods)

internal fun dexMutableClass(
    type: String,
    flags: Int = DEX_PUB,
    superClass: String = TYPE_OBJECT,
    interfaces: List<String> = emptyList(),
    fields: List<Field> = emptyList(),
    methods: List<Method> = emptyList(),
): MutableClass = MutableClass(dexClass(type, flags, superClass, interfaces, fields, methods))

internal fun dexLookup(classes: List<ClassDef>): (String) -> MutableClass {
    val byType = classes.associateBy { it.type }
    val mutables = hashMapOf<String, MutableClass>()
    return { type -> mutables.getOrPut(type) { MutableClass(byType.getValue(type)) } }
}

internal fun dexConfigClass(): MutableClass = dexMutableClass(DYNAMIC_CONFIG_TYPE, flags = DEX_PUB_FINAL)

internal fun dexEnumClass(type: String, vararg entries: Pair<String, String>): ImmutableClassDef {
    val body = entries.mapIndexed { i, (field, label) ->
        "new-instance v0, $type\nconst-string v1, \"$label\"\nconst/4 v2, 0x$i\ninvoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V\nsput-object v0, $type->$field:$type"
    }.joinToString("\n", postfix = "\nreturn-void")
    return dexClass(type, DEX_PUB, TYPE_ENUM, methods = listOf(dexMethod(type, "<clinit>", flags = DEX_STATIC_CTOR, regs = 4, smali = body)))
}

internal fun runClinitConfig(
    state: RamblerPatchRunState,
    expectedStrings: Map<String, String> = emptyMap(),
    expectedBools: Map<String, Boolean> = emptyMap(),
): Pair<Map<String, String>, Map<String, Boolean>> {
    val cls = dexConfigClass()
    rewriteDynamicConfigClinitOnClass(cls, state)
    return clinitAssignments(cls).also { (strs, bools) ->
        expectedBools.forEach { (k, v) -> assertEquals(v, bools[k]) }
        expectedStrings.forEach { (k, v) -> assertEquals(v, strs[k]) }
    }
}

internal fun clinitAssignments(cls: MutableClass): Pair<Map<String, String>, Map<String, Boolean>> {
    val insns = cls.methods.single { it.name == "<clinit>" }.insns
    val strs = mutableMapOf<String, String>()
    val bools = mutableMapOf<String, Boolean>()
    var lastStr: String? = null
    var lastInt: Int? = null
    for (insn in insns) {
        when (insn.opcode) {
            Opcode.CONST_STRING -> lastStr = insn.stringRefOrNull
            Opcode.CONST_4 -> lastInt = (insn as? NarrowLiteralInstruction)?.narrowLiteral
            Opcode.SPUT_OBJECT -> {
                val name = insn.fieldRefOrNull?.name
                if (name != null && lastStr != null) strs[name] = lastStr
            }
            Opcode.SPUT_BOOLEAN -> {
                val name = insn.fieldRefOrNull?.name
                if (name != null && lastInt != null) bools[name] = lastInt != 0
            }
            else -> Unit
        }
    }
    return strs to bools
}

internal fun dexSerialize(vararg classes: ClassDef): ByteArray {
    val pool = DexPool(Opcodes.getDefault())
    classes.forEach(pool::internClass)
    val store = MemoryDataStore()
    pool.writeTo(store)
    assertTrue("Expected non-empty serialized DEX", store.data.isNotEmpty())
    return store.data
}

internal fun dexVerifyBranches(vararg classes: ClassDef): Map<String, List<Pair<Int, Int>>> {
    val dex = DexBackedDexFile(Opcodes.getDefault(), DexBuffer(dexSerialize(*classes)))
    val result = mutableMapOf<String, List<Pair<Int, Int>>>()
    for (cls in dex.classes) {
        for (method in cls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val addrs = insns.buildCodeAddresses()
            val valid = addrs.toSet()
            val branches = mutableListOf<Pair<Int, Int>>()
            for (i in insns.indices) {
                val insn = insns[i] as? OffsetInstruction ?: continue
                val pc = addrs[i]
                assertTrue("${method.name} @0x${pc.toString(16)} must not have zero branch offset", insn.codeOffset != 0)
                val target = pc + insn.codeOffset
                assertTrue(
                    "${method.name} @0x${pc.toString(16)} target 0x${target.toString(16)} not in $valid",
                    target in valid,
                )
                branches += pc to insn.codeOffset
            }
            result[method.name] = branches
        }
    }
    return result
}

internal fun calledMethodNames(method: Method): List<String> =
    method.insns.mapNotNull { it.methodRefOrNull?.name }

internal fun countMethodCalls(method: Method, owner: String? = null, name: String): Int =
    method.insns.count { insn ->
        val ref = insn.methodRefOrNull ?: return@count false
        ref.name == name && (owner == null || ref.definingClass == owner)
    }

internal inline fun assertPatchThrows(message: String = "Expected PatchException", block: () -> Unit) {
    var threw = false
    try {
        block()
    } catch (_: PatchException) {
        threw = true
    }
    assertTrue(message, threw)
}

internal fun parseTestXml(xml: String, namespaceAware: Boolean = true): Document =
    DocumentBuilderFactory.newInstance().apply { isNamespaceAware = namespaceAware }
        .newDocumentBuilder().parse(InputSource(StringReader(xml.trimIndent())))

internal fun nopInsn() = ImmutableInstruction10x(Opcode.NOP)
internal fun retVoidInsn() = ImmutableInstruction10x(Opcode.RETURN_VOID)
internal fun retInsn(r: Int) = ImmutableInstruction11x(Opcode.RETURN, r)
internal fun retObjInsn(r: Int) = ImmutableInstruction11x(Opcode.RETURN_OBJECT, r)
internal fun retWideInsn(r: Int) = ImmutableInstruction11x(Opcode.RETURN_WIDE, r)
internal fun moveExInsn(r: Int) = ImmutableInstruction11x(Opcode.MOVE_EXCEPTION, r)
internal fun const4Insn(r: Int, lit: Int) = ImmutableInstruction11n(Opcode.CONST_4, r, lit)
internal fun constInsn(r: Int, lit: Int) = ImmutableInstruction31i(Opcode.CONST, r, lit)
internal fun constWide16Insn(r: Int, lit: Int) = ImmutableInstruction21s(Opcode.CONST_WIDE_16, r, lit)
internal fun constWideInsn(r: Int, lit: Long) = ImmutableInstruction51l(Opcode.CONST_WIDE, r, lit)
internal fun constStrInsn(r: Int, value: String) = ImmutableInstruction21c(Opcode.CONST_STRING, r, dexStrRef(value))
internal fun checkCastInsn(r: Int, type: String) = ImmutableInstruction21c(Opcode.CHECK_CAST, r, dexTypeRef(type))
internal fun moveWideInsn(dst: Int, src: Int) = ImmutableInstruction12x(Opcode.MOVE_WIDE, dst, src)
internal fun ifEqzInsn(r: Int, off: Int) = ImmutableInstruction21t(Opcode.IF_EQZ, r, off)
internal fun addIntLit8Insn(rA: Int, rB: Int, lit: Int) = ImmutableInstruction22b(Opcode.ADD_INT_LIT8, rA, rB, lit)
internal fun igetInsn(rA: Int, rB: Int, ref: Reference) = ImmutableInstruction22c(Opcode.IGET, rA, rB, ref)
internal fun igetBoolInsn(rA: Int, rB: Int, ref: Reference) = ImmutableInstruction22c(Opcode.IGET_BOOLEAN, rA, rB, ref)
internal fun iputInsn(rA: Int, rB: Int, ref: Reference) = ImmutableInstruction22c(Opcode.IPUT, rA, rB, ref)
internal fun agetObjInsn(rA: Int, rB: Int, rC: Int) = ImmutableInstruction23x(Opcode.AGET_OBJECT, rA, rB, rC)
internal fun invokeVirtInsn(cnt: Int, c: Int, d: Int = 0, e: Int = 0, f: Int = 0, g: Int = 0, ref: MethodReference) =
    ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, cnt, c, d, e, f, g, ref)
internal fun invokeDirectInsn(cnt: Int, c: Int, d: Int = 0, e: Int = 0, f: Int = 0, g: Int = 0, ref: MethodReference) =
    ImmutableInstruction35c(Opcode.INVOKE_DIRECT, cnt, c, d, e, f, g, ref)
internal fun invokeStaticInsn(cnt: Int, c: Int, d: Int = 0, e: Int = 0, f: Int = 0, g: Int = 0, ref: MethodReference) =
    ImmutableInstruction35c(Opcode.INVOKE_STATIC, cnt, c, d, e, f, g, ref)
internal fun invokeDirectRangeInsn(start: Int, cnt: Int, ref: MethodReference) =
    ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, start, cnt, ref)
