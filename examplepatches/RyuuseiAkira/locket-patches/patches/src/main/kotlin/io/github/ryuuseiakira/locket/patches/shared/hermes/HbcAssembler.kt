// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcAssembler.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Symbolic HBC v96 bytecode assembler with label & register verification

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_ADD
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL4
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CATCH
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEC
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_GLOBAL_OBJECT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_INC
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JEQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JNOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_DOUBLE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_INT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_ZERO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MUL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_OBJECT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_REIFY_ARGUMENTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_SUB
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_TYPEOF

/**
 * Symbolic bytecode builder for Hermes HBC v96.
 *
 * Enforces `Reg8` bounds (`0..255`), verifies that every referenced [Label] is bound before
 * [finish], allocates read-cache indices safely, and requires `doc.isIdentifier(stringId)` on
 * every `GetById*` / `PutNewOwnById*` emission.
 */
internal class HbcAssembler(
    private val doc: HbcDocument,
    initialReadCacheIndex: Int = 1,
    initialCapacity: Int = 256,
) {
    class Label(val name: String = "") {
        internal var boundOffset: Int = -1
        internal val fixupInstrOffsets = ArrayList<Int>(4)
    }

    private val buf = ByteArrayList(initialCapacity)
    private val labels = ArrayList<Label>(8)
    private var nextCache: Int = initialReadCacheIndex.coerceAtLeast(1)
    private var maxCacheUsed: Int = (initialReadCacheIndex - 1).coerceIn(0, 0xff)

    val pc: Int
        get() = buf.size

    val highestReadCacheIndex: Int
        get() = maxCacheUsed.coerceAtLeast(0)

    fun createLabel(name: String = ""): Label = Label(name).also { labels.add(it) }

    fun bind(label: Label) {
        require(label.boundOffset < 0) { "Label '${label.name}' already bound at +${label.boundOffset}." }
        label.boundOffset = buf.size
        for (instrOff in label.fixupInstrOffsets) {
            buf.patchI32Le(instrOff + 1, label.boundOffset - instrOff)
        }
        label.fixupInstrOffsets.clear()
    }

    fun emitRaw(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size - offset) {
        buf.addBytes(bytes, offset, length)
    }

    fun emitByte(b: Byte) = buf.addByte(b)
    fun emitByte(v: Int) = buf.addByte(v)
    fun emitU16Le(v: Int) = buf.addU16Le(v)
    fun emitI32Le(v: Int) = buf.addI32Le(v)

    fun getGlobalObject(dst: Int) {
        checkReg8(dst, "dst")
        buf.addByte(OP_GET_GLOBAL_OBJECT)
        buf.addByte(dst)
    }

    fun mov(dst: Int, src: Int) {
        checkReg8(dst, "dst")
        checkReg8(src, "src")
        buf.addByte(OP_MOV)
        buf.addByte(dst)
        buf.addByte(src)
    }

    fun typeOf(dst: Int, src: Int) {
        checkReg8(dst, "dst")
        checkReg8(src, "src")
        buf.addByte(OP_TYPEOF)
        buf.addByte(dst)
        buf.addByte(src)
    }

    fun add(dst: Int, lhs: Int, rhs: Int) {
        checkReg8(dst, "dst")
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        buf.addByte(OP_ADD)
        buf.addByte(dst)
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun sub(dst: Int, lhs: Int, rhs: Int) {
        checkReg8(dst, "dst")
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        buf.addByte(OP_SUB)
        buf.addByte(dst)
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun mul(dst: Int, lhs: Int, rhs: Int) {
        checkReg8(dst, "dst")
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        buf.addByte(OP_MUL)
        buf.addByte(dst)
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun inc(dst: Int, src: Int) {
        checkReg8(dst, "dst")
        checkReg8(src, "src")
        buf.addByte(OP_INC)
        buf.addByte(dst)
        buf.addByte(src)
    }

    fun dec(dst: Int, src: Int) {
        checkReg8(dst, "dst")
        checkReg8(src, "src")
        buf.addByte(OP_DEC)
        buf.addByte(dst)
        buf.addByte(src)
    }

    fun newObject(dst: Int) {
        checkReg8(dst, "dst")
        buf.addByte(OP_NEW_OBJECT)
        buf.addByte(dst)
    }

    fun newArray(dst: Int, sizeHint: Int) {
        checkReg8(dst, "dst")
        require(sizeHint in 0..0xffff) { "NewArray sizeHint $sizeHint out of 16-bit range." }
        buf.addByte(OP_NEW_ARRAY)
        buf.addByte(dst)
        buf.addU16Le(sizeHint)
    }

    fun putOwnByIndex(arrReg: Int, valReg: Int, index: Int) {
        checkReg8(arrReg, "arrReg")
        checkReg8(valReg, "valReg")
        require(index in 0..0xff) { "PutOwnByIndex index $index out of 8-bit range." }
        buf.addByte(OP_DEFINE_OWN_BY_INDEX)
        buf.addByte(arrReg)
        buf.addByte(valReg)
        buf.addByte(index)
    }

    fun getEnvironment(dst: Int, level: Int) {
        checkReg8(dst, "dst")
        require(level in 0..0xff) { "GetEnvironment level $level out of 8-bit range." }
        buf.addByte(OP_GET_ENVIRONMENT)
        buf.addByte(dst)
        buf.addByte(level)
    }

    fun createEnvironment(dst: Int) {
        checkReg8(dst, "dst")
        buf.addByte(OP_CREATE_ENVIRONMENT)
        buf.addByte(dst)
    }

    fun storeToEnv(envReg: Int, slot: Int, valReg: Int) {
        checkReg8(envReg, "envReg")
        checkReg8(valReg, "valReg")
        require(slot in 0..0xffff) { "Environment slot $slot out of 16-bit range." }
        if (slot <= 0xff) {
            buf.addByte(OP_STORE_TO_ENVIRONMENT)
            buf.addByte(envReg)
            buf.addByte(slot)
            buf.addByte(valReg)
        } else {
            buf.addByte(OP_STORE_TO_ENVIRONMENT_L)
            buf.addByte(envReg)
            buf.addU16Le(slot)
            buf.addByte(valReg)
        }
    }

    fun loadParam(dst: Int, paramIdx: Int) {
        checkReg8(dst, "dst")
        require(paramIdx in 0..0xff) { "LoadParam index $paramIdx out of 8-bit range." }
        buf.addByte(OP_LOAD_PARAM)
        buf.addByte(dst)
        buf.addByte(paramIdx)
    }

    fun loadConstOp(opcode: Byte, dst: Int) {
        checkReg8(dst, "dst")
        buf.addByte(opcode)
        buf.addByte(dst)
    }

    fun loadConstInt(dst: Int, value: Int) {
        checkReg8(dst, "dst")
        when {
            value == 0 -> {
                buf.addByte(OP_LOAD_CONST_ZERO)
                buf.addByte(dst)
            }
            value in 0..0xff -> {
                buf.addByte(OP_LOAD_CONST_UINT8)
                buf.addByte(dst)
                buf.addByte(value)
            }
            else -> {
                buf.addByte(OP_LOAD_CONST_INT)
                buf.addByte(dst)
                buf.addI32Le(value)
            }
        }
    }

    fun loadConstDouble(dst: Int, value: Double) {
        checkReg8(dst, "dst")
        if (value == 0.0 && java.lang.Double.doubleToRawLongBits(value) == 0L) {
            buf.addByte(OP_LOAD_CONST_ZERO)
            buf.addByte(dst)
        } else {
            val bits = java.lang.Double.doubleToRawLongBits(value)
            buf.addByte(OP_LOAD_CONST_DOUBLE)
            buf.addByte(dst)
            buf.addI32Le(bits.toInt())
            buf.addI32Le((bits ushr 32).toInt())
        }
    }

    fun loadConstString(dst: Int, stringId: Int) {
        checkReg8(dst, "dst")
        require(stringId >= 0) { "Negative stringId=$stringId." }
        if (stringId <= 0xffff) {
            buf.addByte(OP_LOAD_CONST_STRING)
            buf.addByte(dst)
            buf.addU16Le(stringId)
        } else {
            buf.addByte(OP_LOAD_CONST_STRING_LONG_INDEX)
            buf.addByte(dst)
            buf.addI32Le(stringId)
        }
    }

    fun loadFromEnv(dst: Int, envReg: Int, slot: Int) {
        checkReg8(dst, "dst")
        checkReg8(envReg, "envReg")
        require(slot in 0..0xffff) { "Environment slot $slot out of 16-bit range." }
        if (slot <= 0xff) {
            buf.addByte(OP_LOAD_FROM_ENVIRONMENT)
            buf.addByte(dst)
            buf.addByte(envReg)
            buf.addByte(slot)
        } else {
            buf.addByte(OP_LOAD_FROM_ENVIRONMENT_L)
            buf.addByte(dst)
            buf.addByte(envReg)
            buf.addU16Le(slot)
        }
    }

    fun getById(dst: Int, obj: Int, stringId: Int, explicitCacheIdx: Int? = null) {
        checkReg8(dst, "dst")
        checkReg8(obj, "obj")
        require(doc.isIdentifier(stringId)) {
            "Refusing to emit GetById for non-identifier stringId=$stringId; use getByVal/getProp instead."
        }
        val cacheIdx = if (explicitCacheIdx != null) {
            require(explicitCacheIdx in 0..0xff) {
                "Read cache index $explicitCacheIdx exceeded 8-bit HBC limit."
            }
            explicitCacheIdx
        } else if (nextCache <= 0xff) {
            nextCache++
        } else {
            0 // hbc::PROPERTY_CACHING_DISABLED
        }
        if (cacheIdx > maxCacheUsed) maxCacheUsed = cacheIdx

        when {
            stringId <= 0xff -> {
                buf.addByte(OP_GET_BY_ID_SHORT)
                buf.addByte(dst)
                buf.addByte(obj)
                buf.addByte(cacheIdx)
                buf.addByte(stringId)
            }
            stringId <= 0xffff -> {
                buf.addByte(OP_GET_BY_ID)
                buf.addByte(dst)
                buf.addByte(obj)
                buf.addByte(cacheIdx)
                buf.addU16Le(stringId)
            }
            else -> {
                buf.addByte(OP_GET_BY_ID_LONG)
                buf.addByte(dst)
                buf.addByte(obj)
                buf.addByte(cacheIdx)
                buf.addI32Le(stringId)
            }
        }
    }

    fun getByVal(dst: Int, obj: Int, keyReg: Int) {
        checkReg8(dst, "dst")
        checkReg8(obj, "obj")
        checkReg8(keyReg, "keyReg")
        buf.addByte(OP_GET_BY_VAL)
        buf.addByte(dst)
        buf.addByte(obj)
        buf.addByte(keyReg)
    }

    fun putByVal(obj: Int, keyReg: Int, valReg: Int) {
        checkReg8(obj, "obj")
        checkReg8(keyReg, "keyReg")
        checkReg8(valReg, "valReg")
        buf.addByte(OP_PUT_BY_VAL)
        buf.addByte(obj)
        buf.addByte(keyReg)
        buf.addByte(valReg)
    }

    /** Safe property read: uses `GetById` if [stringId] is an identifier, else `LoadConstString + GetByVal`. */
    fun getProp(dst: Int, obj: Int, keyScratchReg: Int, stringId: Int) {
        if (doc.isIdentifier(stringId)) {
            getById(dst, obj, stringId)
        } else {
            loadConstString(keyScratchReg, stringId)
            getByVal(dst, obj, keyScratchReg)
        }
    }

    fun putNewOwnById(obj: Int, valReg: Int, stringId: Int) {
        checkReg8(obj, "obj")
        checkReg8(valReg, "valReg")
        require(doc.isIdentifier(stringId)) {
            "Refusing to emit PutNewOwnById for non-identifier stringId=$stringId."
        }
        when {
            stringId <= 0xff -> {
                buf.addByte(OP_PUT_NEW_OWN_BY_ID_SHORT)
                buf.addByte(obj)
                buf.addByte(valReg)
                buf.addByte(stringId)
            }
            stringId <= 0xffff -> {
                buf.addByte(OP_PUT_NEW_OWN_BY_ID)
                buf.addByte(obj)
                buf.addByte(valReg)
                buf.addU16Le(stringId)
            }
            else -> {
                buf.addByte(OP_PUT_NEW_OWN_BY_ID_LONG)
                buf.addByte(obj)
                buf.addByte(valReg)
                buf.addI32Le(stringId)
            }
        }
    }

    fun createClosure(dst: Int, envReg: Int, funcIdx: Int) {
        checkReg8(dst, "dst")
        checkReg8(envReg, "envReg")
        require(funcIdx >= 0) { "Negative funcIdx=$funcIdx." }
        if (funcIdx <= 0xffff) {
            buf.addByte(OP_CREATE_CLOSURE)
            buf.addByte(dst)
            buf.addByte(envReg)
            buf.addU16Le(funcIdx)
        } else {
            buf.addByte(OP_CREATE_CLOSURE_LONG_INDEX)
            buf.addByte(dst)
            buf.addByte(envReg)
            buf.addI32Le(funcIdx)
        }
    }

    fun call1(dst: Int, callee: Int, thisArg: Int) {
        checkReg8(dst, "dst"); checkReg8(callee, "callee"); checkReg8(thisArg, "thisArg")
        buf.addByte(OP_CALL1)
        buf.addByte(dst)
        buf.addByte(callee)
        buf.addByte(thisArg)
    }

    fun call2(dst: Int, callee: Int, thisArg: Int, arg0: Int) {
        checkReg8(dst, "dst"); checkReg8(callee, "callee"); checkReg8(thisArg, "thisArg"); checkReg8(arg0, "arg0")
        buf.addByte(OP_CALL2)
        buf.addByte(dst)
        buf.addByte(callee)
        buf.addByte(thisArg)
        buf.addByte(arg0)
    }

    fun call3(dst: Int, callee: Int, thisArg: Int, arg0: Int, arg1: Int) {
        checkReg8(dst, "dst"); checkReg8(callee, "callee"); checkReg8(thisArg, "thisArg")
        checkReg8(arg0, "arg0"); checkReg8(arg1, "arg1")
        buf.addByte(OP_CALL3)
        buf.addByte(dst)
        buf.addByte(callee)
        buf.addByte(thisArg)
        buf.addByte(arg0)
        buf.addByte(arg1)
    }

    fun call4(dst: Int, callee: Int, thisArg: Int, arg0: Int, arg1: Int, arg2: Int) {
        checkReg8(dst, "dst"); checkReg8(callee, "callee"); checkReg8(thisArg, "thisArg")
        checkReg8(arg0, "arg0"); checkReg8(arg1, "arg1"); checkReg8(arg2, "arg2")
        buf.addByte(OP_CALL4)
        buf.addByte(dst)
        buf.addByte(callee)
        buf.addByte(thisArg)
        buf.addByte(arg0)
        buf.addByte(arg1)
        buf.addByte(arg2)
    }

    fun ret(reg: Int) {
        checkReg8(reg, "reg")
        buf.addByte(OP_RET)
        buf.addByte(reg)
    }

    fun catchReg(dst: Int) {
        checkReg8(dst, "dst")
        buf.addByte(OP_CATCH)
        buf.addByte(dst)
    }

    /**
     * Emits `try { rDst = JSON.parse(rInput) } catch (_) { goto onError }` using a native HBC
     * exception handler and returns the `(tryStart, tryEnd, catchPc)` handler triple.
     * Callers MUST register the returned triple via `HbcRelocator.relocateSmallFunction(explicitExceptionHandlers = ...)`.
     * Uses `rTmp0` and `rTmp1` as scratch (`rTmp0 != rTmp1`).
     */
    fun emitSafeJsonParse(
        rDst: Int,
        rInput: Int,
        rTmp0: Int,
        rTmp1: Int,
        jsonStrId: Int,
        parseStrId: Int,
        onError: Label,
    ): Triple<Int, Int, Int> {
        require(rTmp0 != rTmp1) { "emitSafeJsonParse requires distinct scratch registers (got r$rTmp0)." }
        require(rInput != rTmp0 && rInput != rTmp1) {
            "emitSafeJsonParse requires input r$rInput distinct from scratch registers r$rTmp0, r$rTmp1."
        }
        val lblOk = createLabel("safeJsonParseOk")
        getGlobalObject(rTmp0)
        getProp(rTmp0, rTmp0, rTmp1, jsonStrId)
        jmpFalse(rTmp0, onError)
        getProp(rTmp1, rTmp0, rTmp1, parseStrId)
        jmpFalse(rTmp1, onError)
        val tryStart = pc
        call2(rDst, rTmp1, rTmp0, rInput)
        val tryEnd = pc
        jmp(lblOk)
        val catchPc = pc
        catchReg(rTmp1)
        jmp(onError)
        bind(lblOk)
        return Triple(tryStart, tryEnd, catchPc)
    }

    fun jmp(target: Label) {
        val instrOff = buf.size
        buf.addByte(OP_JMP_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
    }

    /** Emits `JmpLong` directly to an already-known byte offset [targetPc] within this assembler buffer. */
    fun jmpAbsolute(targetPc: Int) {
        val instrOff = buf.size
        buf.addByte(OP_JMP_LONG)
        buf.addI32Le(targetPc - instrOff)
    }

    fun jmpTrue(reg: Int, target: Label) {
        checkReg8(reg, "reg")
        val instrOff = buf.size
        buf.addByte(OP_JMP_TRUE_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(reg)
    }

    fun jmpFalse(reg: Int, target: Label) {
        checkReg8(reg, "reg")
        val instrOff = buf.size
        buf.addByte(OP_JMP_FALSE_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(reg)
    }

    fun jStrictEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JSTRICT_EQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jStrictNotEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JSTRICT_NOT_EQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JEQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jNotEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JNOT_EQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jLess(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JLESS_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jLessEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JLESS_EQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jGreater(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JGREATER_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    fun jGreaterEqual(lhs: Int, rhs: Int, target: Label) {
        checkReg8(lhs, "lhs")
        checkReg8(rhs, "rhs")
        val instrOff = buf.size
        buf.addByte(OP_JGREATER_EQUAL_LONG)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        buf.addByte(lhs)
        buf.addByte(rhs)
    }

    /**
     * Re-emits any Hermes jump opcode (`0x8e..0xbf`) decoded from [origCode] at [pos] in its
     * 32-bit long form targeting [target], preserving all trailing register operands verbatim.
     */
    fun emitReboundJump(origCode: ByteArray, pos: Int, jmp: JumpMatch, target: Label) {
        val op = origCode[pos].toInt() and 0xff
        require(op in 0x8e..0xbf) { "Opcode 0x${op.toString(16)} at +$pos is not a jump opcode." }
        val longOp = (op or 1).toByte()
        val tailOff = if (jmp.isLong) pos + 5 else pos + 2
        val tailLen = pos + jmp.len - tailOff
        val instrOff = buf.size
        buf.addByte(longOp)
        buf.addI32Le(resolveOrDefer(target, instrOff))
        if (tailLen > 0) buf.addBytes(origCode, tailOff, tailLen)
    }

    fun finish(): ByteArray {
        for (label in labels) {
            require(label.fixupInstrOffsets.isEmpty()) {
                val details = label.fixupInstrOffsets.joinToString(", ") { insnPc ->
                    val opHex = (buf.byteAt(insnPc).toInt() and 0xff).toString(16).padStart(2, '0')
                    "+$insnPc(op=0x$opHex)"
                }
                "Unbound label '${label.name}' has unresolved jump fixup(s) at [$details]."
            }
        }
        return buf.toByteArray()
    }

    private fun checkReg8(reg: Int, role: String) {
        require(reg in 0..0xff) { "Register $role=r$reg out of 8-bit Reg8 range [0, 255]." }
    }

    private fun resolveOrDefer(label: Label, instrOff: Int): Int {
        if (label.boundOffset >= 0) {
            return label.boundOffset - instrOff
        }
        label.fixupInstrOffsets.add(instrOff)
        return 0
    }
}
