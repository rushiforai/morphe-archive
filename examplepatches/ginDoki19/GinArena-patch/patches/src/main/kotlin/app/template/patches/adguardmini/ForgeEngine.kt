package app.template.patches.adguardmini

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Data-driven bytecode forging engine.
 *
 * Instead of one hand-written patch block per edit (which is how unlock
 * patches usually drift apart), every edit here is a small declarative value
 * describing WHAT to forge, and the engine handles WHERE and HOW:
 *
 *   - register math (no `.registers` growth — always reuses an existing
 *     parameter register, exactly like the audited mod does),
 *   - the `iput` seam for data-class constructors (insert immediately before
 *     the field write, never before super-init, assert the value register),
 *   - anti-double-patch (a second run is a no-op instead of stacking edits),
 *   - post-write verification (re-reads the patched method and throws if the
 *     forged instruction is not where it must be),
 *   - fail-closed fingerprints (required targets abort the patch; optional
 *     targets are skipped and reported).
 *
 * All injected code is straight-line (no labels), so it is verifier-safe at
 * any insertion point after the superclass call.
 */

/** A value the engine can materialise into one smali instruction. */
internal sealed interface ForgeValue {
    /** `sget-object <reg>, <ref>` — full field ref, e.g. `"LB/d;->Premium:LB/d;"`. */
    data class StaticField(val ref: String) : ForgeValue

    /** `const-string <reg>, "<text>"`. */
    data class Literal(val text: String) : ForgeValue

    /** 32-bit int/boolean literal (`const/4`, `const/16` or `const`). */
    data class Num(val value: Long) : ForgeValue
}

internal sealed interface ForgeEdit {
    /** Make the method return [value] immediately (body becomes unreachable). */
    data class ReturnNow(val value: ForgeValue) : ForgeEdit

    /** Overwrite parameter [paramIndex] with [value] at instruction 0; the body keeps running. */
    data class OverwriteParam(val paramIndex: Int, val value: ForgeValue) : ForgeEdit

    /** Overwrite each field's incoming parameter immediately before its `iput` (data-class ctor seams). */
    data class CtorSeams(val seams: List<Seam>) : ForgeEdit

    /** Overwrite parameter [paramIndex] immediately before the single invoke whose reference contains [ref]. */
    data class BeforeInvoke(val ref: String, val paramIndex: Int, val value: ForgeValue) : ForgeEdit

    /** Turn the method into a no-op (`return-void`). */
    object ReturnVoid : ForgeEdit
}

/** One constructor seam: [field] is written from parameter [paramIndex]; forge [value] in first. */
internal data class Seam(val field: String, val paramIndex: Int, val value: ForgeValue)

// ---------------------------------------------------------------------------
// Low-level helpers
// ---------------------------------------------------------------------------

private fun MutableMethod.isStaticMethod(): Boolean = accessFlags and AccessFlags.STATIC.value != 0

private fun paramWord(descriptor: String): Int = if (descriptor == "J" || descriptor == "D") 2 else 1

/** p-numbered registers (`p0` = this on instance methods) as a descriptor list. */
private fun MutableMethod.pDescriptors(): List<String> {
    val params = parameterTypes.map { it.toString() }
    return if (isStaticMethod()) params else listOf("Ljava/lang/Object;") + params
}

/** v-register that holds p[pIndex]. */
private fun MutableMethod.vRegOfP(pIndex: Int): Int {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no code")
    val descriptors = pDescriptors()
    if (pIndex !in descriptors.indices) {
        throw PatchException("$definingClass->$name: p$pIndex out of range (${descriptors.size} registers)")
    }
    val totalWords = descriptors.sumOf { paramWord(it) }
    val lowest = impl.registerCount - totalWords
    var reg = lowest
    for (i in 0 until pIndex) reg += paramWord(descriptors[i])
    return reg
}

/** Highest existing v-register — safe scratch for zero-param methods. */
private fun MutableMethod.lastVReg(): Int {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no code")
    return impl.registerCount - 1
}

private fun MutableMethod.insnList(): List<Instruction> = instructions.toList()

private fun ForgeValue.render(reg: Int): String = when (this) {
    is ForgeValue.StaticField -> "sget-object v$reg, $ref"
    is ForgeValue.Literal -> "const-string v$reg, \"$text\""
    is ForgeValue.Num -> when {
        value in -8..7 -> "const/4 v$reg, 0x${Integer.toHexString(value.toInt())}"
        value in -32768..32767 -> "const/16 v$reg, 0x${Integer.toHexString(value.toInt())}"
        else -> "const v$reg, 0x${Integer.toHexString(value.toInt())}"
    }
}

private fun ForgeValue.returnInsn(reg: Int): String = when (this) {
    is ForgeValue.Num -> "return v$reg"
    else -> "return-object v$reg"
}

private fun ForgeValue.returnOpcode(): Opcode = when (this) {
    is ForgeValue.Num -> Opcode.RETURN
    else -> Opcode.RETURN_OBJECT
}

/** Does [insn] already materialise exactly [value]? (register-agnostic). */
private fun matchesValue(insn: Instruction, value: ForgeValue): Boolean = when (value) {
    is ForgeValue.StaticField ->
        insn.opcode == Opcode.SGET_OBJECT &&
            (insn as? ReferenceInstruction)?.reference.let { it is FieldReference && it.toString() == value.ref }

    is ForgeValue.Literal ->
        insn.opcode == Opcode.CONST_STRING &&
            (insn as? ReferenceInstruction)?.reference.let {
                it is StringReference && (it.toString() == value.text || it.toString() == "\"${value.text}\"")
            }

    is ForgeValue.Num ->
        insn.opcode in NUM_OPS && (insn as? WideLiteralInstruction)?.wideLiteral == value.value
}

private val NUM_OPS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

private fun destRegister(insn: Instruction): Int = (insn as? OneRegisterInstruction)?.registerA ?: -1

private fun isIputOfField(insn: Instruction, fieldName: String): Boolean {
    if (!insn.opcode.name.startsWith("iput")) return false
    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return ref.name == fieldName
}

/** Index of the first instruction after `invoke-direct {p0}, Super-><init>`. */
private fun MutableMethod.superInitEndIndex(): Int {
    val thisReg = vRegOfP(0)
    insnList().forEachIndexed { index, insn ->
        if (insn.opcode != Opcode.INVOKE_DIRECT) return@forEachIndexed
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
        if (ref.name != "<init>") return@forEachIndexed
        val receiver = (insn as? FiveRegisterInstruction)?.registerC
            ?: (insn as? RegisterRangeInstruction)?.startRegister
            ?: return@forEachIndexed
        if (receiver == thisReg) return index + 1
    }
    throw PatchException("$definingClass->$name: superclass <init> call not found")
}

// ---------------------------------------------------------------------------
// Double-patch detection
// ---------------------------------------------------------------------------

/** True when [edit] has already been applied to this method (idempotency guard). */
internal fun MutableMethod.hasForged(edit: ForgeEdit): Boolean {
    val insns = insnList()
    if (insns.isEmpty()) return false
    return when (edit) {
        is ForgeEdit.ReturnNow ->
            matchesValue(insns[0], edit.value) && insns.getOrNull(1)?.opcode == edit.value.returnOpcode()

        is ForgeEdit.OverwriteParam -> {
            val reg = vRegOfP(edit.paramIndex)
            matchesValue(insns[0], edit.value) && destRegister(insns[0]) == reg
        }

        is ForgeEdit.CtorSeams -> {
            val snapshot = insnList()
            edit.seams.all { seam ->
                val idx = seam.iputIndex(snapshot, this)
                idx > 0 && matchesValue(snapshot[idx - 1], seam.value)
            }
        }

        is ForgeEdit.BeforeInvoke -> {
            val idx = singleInvokeIndex(edit.ref)
            idx > 0 && matchesValue(insnList()[idx - 1], edit.value)
        }

        ForgeEdit.ReturnVoid -> insns[0].opcode == Opcode.RETURN_VOID
    }
}

private fun Seam.iputIndex(insns: List<Instruction>, method: MutableMethod): Int {
    val hits = insns.withIndex().filter { (_, insn) -> isIputOfField(insn, field) }
    if (hits.size != 1) {
        throw PatchException(
            "${method.definingClass}->${method.name}: ctor seam '$field' expected 1 iput, found ${hits.size}",
        )
    }
    return hits[0].index
}

private fun MutableMethod.singleInvokeIndex(refContains: String): Int {
    val hits = insnList().withIndex().filter { (_, insn) ->
        insn.opcode.name.startsWith("invoke") &&
            (insn as? ReferenceInstruction)?.reference.let {
                it is MethodReference && it.toString().contains(refContains)
            }
    }
    if (hits.size != 1) {
        throw PatchException(
            "$definingClass->$name: expected exactly 1 invoke matching '$refContains', found ${hits.size}",
        )
    }
    return hits[0].index
}

// ---------------------------------------------------------------------------
// Application + verification
// ---------------------------------------------------------------------------

/** Apply [edit] and re-verify the result. Throws [PatchException] on any mismatch. */
internal fun MutableMethod.applyForge(edit: ForgeEdit) {
    when (edit) {
        is ForgeEdit.ReturnNow -> {
            val reg = if (pDescriptors().isEmpty()) lastVReg() else vRegOfP(pDescriptors().size - 1)
            addInstructions(0, "${edit.value.render(reg)}\n${edit.value.returnInsn(reg)}")
            val insns = insnList()
            if (!matchesValue(insns[0], edit.value) || insns.getOrNull(1)?.opcode != edit.value.returnOpcode()) {
                throw PatchException("$definingClass->$name: ReturnNow verification failed")
            }
        }

        is ForgeEdit.OverwriteParam -> {
            val reg = vRegOfP(edit.paramIndex)
            addInstructions(0, edit.value.render(reg))
            val first = insnList().first()
            if (!matchesValue(first, edit.value) || destRegister(first) != reg) {
                throw PatchException("$definingClass->$name: OverwriteParam p${edit.paramIndex} verification failed")
            }
        }

        is ForgeEdit.CtorSeams -> {
            val superEnd = superInitEndIndex()
            val snapshot = insnList()
            val inserts = mutableListOf<Pair<Int, String>>() // iputIndex -> smali
            for (seam in edit.seams) {
                val idx = seam.iputIndex(snapshot, this)
                val reg = vRegOfP(seam.paramIndex)
                val valueReg = (snapshot[idx] as? TwoRegisterInstruction)?.registerA ?: -1
                if (valueReg != reg) {
                    throw PatchException(
                        "$definingClass->$name: seam '${seam.field}' iput writes v$valueReg but p${seam.paramIndex} is v$reg",
                    )
                }
                if (idx < superEnd) {
                    // iput must come after the super-init instruction itself; landing exactly
                    // at superEnd (first slot after super-init) is valid — that is the seam.
                    throw PatchException("$definingClass->$name: seam '${seam.field}' iput is before super-init")
                }
                if (matchesValue(snapshot[idx - 1], seam.value)) continue // already forged
                inserts += idx to seam.value.render(reg)
            }
            // Insert in descending index order so earlier inserts never shift later targets.
            inserts.sortedByDescending { it.first }.forEach { (idx, smali) -> addInstructions(idx, smali) }
            // Verify every seam.
            val after = insnList()
            for (seam in edit.seams) {
                val idx = seam.iputIndex(after, this)
                if (!matchesValue(after[idx - 1], seam.value)) {
                    throw PatchException("$definingClass->$name: seam '${seam.field}' verification failed")
                }
            }
        }

        is ForgeEdit.BeforeInvoke -> {
            val idx = singleInvokeIndex(edit.ref)
            if (idx > 0 && matchesValue(insnList()[idx - 1], edit.value)) return // already forged
            val reg = vRegOfP(edit.paramIndex)
            addInstructions(idx, edit.value.render(reg))
            val after = insnList()
            val newIdx = singleInvokeIndex(edit.ref)
            if (newIdx == 0 || !matchesValue(after[newIdx - 1], edit.value)) {
                throw PatchException("$definingClass->$name: BeforeInvoke '${edit.ref}' verification failed")
            }
        }

        ForgeEdit.ReturnVoid -> {
            addInstructions(0, "return-void")
            if (insnList().first().opcode != Opcode.RETURN_VOID) {
                throw PatchException("$definingClass->$name: ReturnVoid verification failed")
            }
        }
    }
}

/**
 * Apply [edit] to an already-resolved [method].
 *
 * Fingerprint RESOLUTION happens at the call site, inside the patch's execute
 * block: pass `fp.method` for required targets — Morphe's accessor throws when
 * unmatched, which preserves the fail-closed behaviour — and `fp.methodOrNull`
 * for optional ones (null skips, reported by the return value). The accessors
 * are context-parameter functions in the Morphe patcher versions the Gradle
 * build resolves, so they must never be called from top-level helpers.
 * Already-forged methods are left untouched (idempotent re-runs).
 */
internal fun forge(method: MutableMethod?, edit: ForgeEdit): Boolean {
    if (method == null) return false
    if (method.hasForged(edit)) return false
    method.applyForge(edit)
    return true
}

/** Fail-closed guard: the string-anchored enum must carry the expected constants. */
internal fun assertEnumConstants(enumClass: ClassDef, expected: Collection<String>) {
    val fields = enumClass.staticFields.map { it.name }.toSet()
    val missing = expected.filterNot { it in fields }
    if (missing.isNotEmpty()) {
        throw PatchException(
            "enum anchor ${enumClass.type} is missing constants $missing (found $fields)",
        )
    }
}

/** Fail-closed guard: [companionClass] must resolve to `<enumClass>$a` of [enumClass]. */
internal fun assertCompanionOf(enumClass: ClassDef, companionClass: ClassDef, role: String) {
    val enumType = enumClass.type
    val expected = enumType.dropLast(1) + "\$a;"
    val actual = companionClass.type
    if (actual != expected) {
        throw PatchException("$role: companion mismatch — resolved $actual, expected $expected")
    }
}

/**
 * Fail-closed guard for model classes whose companion is string-anchored:
 * [companionFp] must resolve to `<modelType>$a` of the literal [modelType]
 * (e.g. modelType `"LB/e;"` -> companion `"LB/e$a;"`).
 */
internal fun assertCompanionType(companionClass: ClassDef, modelType: String, role: String) {
    val expected = modelType.dropLast(1) + "\$a;"
    val actual = companionClass.type
    if (actual != expected) {
        throw PatchException("$role: companion mismatch — resolved $actual, expected $expected")
    }
}
