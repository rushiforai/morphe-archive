package app.morphe.patches.antigravity

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Member
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal const val STRING = "Ljava/lang/String;"
internal const val OBJECT = "Ljava/lang/Object;"
internal const val CONTEXT = "Landroid/content/Context;"

// ホスト側の探索と同じ完全一致文字列を使う。先頭・末尾の空白もアンカーの一部。
private val rules by lazy {
    extensionResource("hook-discovery.tsv").bufferedReader().useLines { lines ->
        lines.filterNot { it.isBlank() || it.startsWith('#') }.map { it.split('\t') }.toList()
    }
}

internal fun anchors(id: String) = rules.single { it[0] == id }[3].split('|')

internal fun anchoredClass(id: String): ClassDef {
    val strings = anchors(id)
    return classDefByStrings(strings.first(), StringComparisonType.EQUALS).single { owner ->
        strings.drop(1).all { text -> owner.methods.any { it.hasString(text) } }
    }
}

internal fun anchoredMethod(id: String, matches: (Method) -> Boolean): Method {
    val text = anchors(id).single()
    return classDefByStrings(text, StringComparisonType.EQUALS)
        .flatMap { it.methods }.single { matches(it) && it.hasString(text) }
}

internal val Member.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)
internal val Member.isPublic get() = AccessFlags.PUBLIC.isSet(accessFlags)
internal val MethodReference.params get() = parameterTypes.map { it.toString() }
internal fun MethodReference.signature(result: String, vararg args: String) =
    returnType == result && params == args.asList()

internal val Method.code get() = checkNotNull(implementation) { "Missing code: $this" }.instructions.toList()
internal val Method.locals get() = checkNotNull(implementation).registerCount - MethodUtil.getParameterRegisterCount(this)
internal val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
internal val Instruction.intConstant get() = when (opcode) {
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> (this as NarrowLiteralInstruction).narrowLiteral
    else -> null
}

internal fun Method.hasString(value: String) = implementation?.instructions?.any {
    (it.ref as? StringReference)?.string == value
} == true

internal fun Method.checkedInstance(): Method = apply {
    check(isPublic && !isStatic && implementation != null) { "Expected public instance method: $this" }
}

internal fun ClassDef.constructor(vararg params: String): Method {
    check(AccessFlags.PUBLIC.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags)) { type }
    return methods.single { it.name == "<init>" && it.signature("V", *params) }.checkedInstance().also {
        check(AccessFlags.CONSTRUCTOR.isSet(it.accessFlags)) { it }
    }
}

internal fun ClassDef.publicField(reference: FieldReference, static: Boolean = false): Field {
    check(AccessFlags.PUBLIC.isSet(accessFlags) && reference.definingClass == type) { reference }
    return fields.single { it.name == reference.name }.also {
        check(it.type == reference.type && it.isPublic && it.isStatic == static) { reference }
    }
}

internal fun ClassDef.singletonField(): Field = publicField(staticFields.single { it.type == type }, static = true)

internal fun String.binaryName(): String {
    check(startsWith('L') && endsWith(';') && length > 2) { this }
    return substring(1, length - 1).replace('/', '.')
}

internal fun mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single { it == method }

internal fun Instruction.arguments(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> error("Unexpected invocation: $opcode")
}

/** 直線区間だけを遡る。分岐を越えて別の値を採用せず、移動と型確認では元の値を保つ。 */
internal data class RegisterSource(val register: Int, val instruction: Instruction? = null)

internal fun List<Instruction>.source(before: Int, register: Int): RegisterSource {
    var current = register
    for (index in before - 1 downTo 0) {
        val insn = this[index]
        if (insn is OffsetInstruction || !insn.opcode.canContinue()) return RegisterSource(current, insn)
        if (!insn.opcode.setsRegister() || insn.opcode == Opcode.CHECK_CAST) continue
        val dest = (insn as OneRegisterInstruction).registerA
        if (insn.opcode.setsWideRegister() && current == dest + 1) return RegisterSource(current, insn)
        if (dest != current) continue
        when (insn.opcode) {
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                current = (insn as TwoRegisterInstruction).registerB
            else -> return RegisterSource(current, insn)
        }
    }
    return RegisterSource(current)
}

/** 未解決のゲッターも対応先のない解決値も許さず、例外を投げる本体を丸ごと置換する。 */
internal fun injectSymbols(symbols: Map<String, String>) {
    val owner = mutableClassDefBy("Lapp/antigravitypatch/ResolvedSymbols;")
    val getters = owner.methods.filterNot { it.name == "<init>" }
    check(getters.size == symbols.size && getters.map { it.name }.toSet() == symbols.keys)
    for (getter in getters) {
        val value = symbols.getValue(getter.name)
        check(getter.isPublic && getter.isStatic && getter.signature(STRING) && getter.locals >= 1 && value.isNotEmpty())
        val body = checkNotNull(getter.implementation)
        check(body.tryBlocks.isEmpty())
        repeat(body.instructions.size) { body.removeInstruction(0) }
        body.addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(value)))
        body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
    }
}
