package me.toidicakhia.patches.util

import app.morphe.patcher.patch.PatchException

internal class Label {
    var position: Int = -1
}

/** Minimal Hermes 96 bytecode emitter for relocated functions. */
internal class HermesBytecodeBuilder {
    private val output = java.io.ByteArrayOutputStream()
    private val branchFixups = mutableListOf<Pair<Int, Label>>()
    private val longBranchFixups = mutableListOf<Pair<Int, Label>>()

    /**
     * Offset of the first emitted byte inside the containing function body.
     * Zero for standalone bodies; a relocated block appended to an existing
     * function sets it so labels can point at offsets in the original body.
     */
    var origin: Int = 0

    fun build(): ByteArray {
        val bytes = output.toByteArray()
        branchFixups.forEach { (addressOffset, label) ->
            if (label.position < 0) {
                throw PatchException("Unresolved Hermes branch label.")
            }
            val instructionOffset = addressOffset - 1
            val delta = label.position - origin - instructionOffset
            require(delta in -128..127) { "Hermes branch out of range: $delta" }
            bytes[addressOffset] = delta.toByte()
        }
        longBranchFixups.forEach { (addressOffset, label) ->
            if (label.position < 0) {
                throw PatchException("Unresolved Hermes branch label.")
            }
            val instructionOffset = addressOffset - 1
            val delta = label.position - origin - instructionOffset
            bytes[addressOffset] = delta.toByte()
            bytes[addressOffset + 1] = (delta ushr 8).toByte()
            bytes[addressOffset + 2] = (delta ushr 16).toByte()
            bytes[addressOffset + 3] = (delta ushr 24).toByte()
        }
        return bytes
    }

    fun mark(label: Label) {
        label.position = output.size()
    }

    fun getGlobalObject(register: Int) {
        opcode(0x30)
        byte(register)
    }

    fun getEnvironment(register: Int) {
        opcode(0x29)
        byte(register)
        byte(0)
    }

    fun newArray(register: Int, length: Int) {
        opcode(0x07)
        byte(register)
        short(length)
    }

    fun loadFromEnvironment(register: Int, environment: Int, slot: Int) {
        opcode(0x2E)
        byte(register)
        byte(environment)
        byte(slot)
    }

    fun getEnvironment(register: Int, depth: Int) {
        opcode(0x29)
        byte(register)
        byte(depth)
    }

    fun createEnvironment(register: Int) {
        opcode(0x32)
        byte(register)
    }

    fun createClosure(register: Int, environment: Int, functionIndex: Int) {
        opcode(0x64)
        byte(register)
        byte(environment)
        short(functionIndex)
    }

    fun startGenerator() {
        opcode(0x86)
    }

    fun resumeGenerator(result: Int, isReturn: Int) {
        opcode(0x87)
        byte(result)
        byte(isReturn)
    }

    fun completeGenerator() {
        opcode(0x88)
    }

    fun loadParam(register: Int, index: Int) {
        opcode(0x6C)
        byte(register)
        byte(index)
    }

    fun loadConstInt(register: Int, value: Int) {
        opcode(0x6F)
        byte(register)
        int(value)
    }

    fun loadConstUInt8(register: Int, value: Int) {
        opcode(0x6E)
        byte(register)
        byte(value)
    }

    fun loadConstDouble(register: Int, value: Double) {
        opcode(0x70)
        byte(register)
        val bits = java.lang.Double.doubleToLongBits(value)
        for (index in 0 until 8) {
            byte(((bits ushr (index * 8)) and 0xFFL).toInt())
        }
    }

    fun storeToEnvironment(environment: Int, slot: Int, value: Int) {
        opcode(0x2A)
        byte(environment)
        byte(slot)
        byte(value)
    }

    fun add(dst: Int, left: Int, right: Int) {
        opcode(0x16)
        byte(dst)
        byte(left)
        byte(right)
    }

    fun sub(dst: Int, left: Int, right: Int) {
        opcode(0x1D)
        byte(dst)
        byte(left)
        byte(right)
    }

    fun newObject(register: Int) {
        opcode(0x03)
        byte(register)
    }

    fun putNewOwnById(obj: Int, value: Int, stringId: Int) {
        opcode(0x40)
        byte(obj)
        byte(value)
        short(stringId)
    }

    fun loadConstUndefined(register: Int) {
        opcode(0x76)
        byte(register)
    }

    fun loadConstString(register: Int, stringId: Int) {
        opcode(0x73)
        byte(register)
        short(stringId)
    }

    fun getById(dst: Int, obj: Int, cacheIndex: Int, stringId: Int) {
        opcode(0x37)
        byte(dst)
        byte(obj)
        byte(cacheIndex)
        short(stringId)
    }

    fun getByVal(dst: Int, obj: Int, index: Int) {
        opcode(0x49)
        byte(dst)
        byte(obj)
        byte(index)
    }

    fun putById(obj: Int, value: Int, cacheIndex: Int, stringId: Int) {
        opcode(0x3B)
        byte(obj)
        byte(value)
        byte(cacheIndex)
        short(stringId)
    }

    fun putOwnByIndex(obj: Int, value: Int, index: Int) {
        opcode(0x44)
        byte(obj)
        byte(value)
        byte(index)
    }

    fun typeOf(dst: Int, src: Int) {
        opcode(0x0D)
        byte(dst)
        byte(src)
    }

    fun not(dst: Int, src: Int) {
        opcode(0x0B)
        byte(dst)
        byte(src)
    }

    fun call1(result: Int, callee: Int, thisRegister: Int) {
        opcode(0x51)
        byte(result)
        byte(callee)
        byte(thisRegister)
    }

    fun call2(result: Int, callee: Int, thisRegister: Int, argument: Int) {
        opcode(0x53)
        byte(result)
        byte(callee)
        byte(thisRegister)
        byte(argument)
    }

    fun call3(result: Int, callee: Int, thisRegister: Int, firstArgument: Int, secondArgument: Int) {
        opcode(0x54)
        byte(result)
        byte(callee)
        byte(thisRegister)
        byte(firstArgument)
        byte(secondArgument)
    }

    fun jStrictNotEqualLong(label: Label, left: Int, right: Int) {
        opcode(0xBF)
        val addressOffset = output.size()
        int(0)
        byte(left)
        byte(right)
        longBranchFixups.add(addressOffset to label)
    }

    fun jmpTrue(label: Label, register: Int) {
        opcode(0x90)
        val addressOffset = output.size()
        byte(0)
        byte(register)
        branchFixups.add(addressOffset to label)
    }

    fun jmpFalse(label: Label, register: Int) {
        opcode(0x92)
        val addressOffset = output.size()
        byte(0)
        byte(register)
        branchFixups.add(addressOffset to label)
    }

    fun loadConstTrue(register: Int) {
        opcode(0x78)
        byte(register)
    }

    fun loadConstZero(register: Int) {
        opcode(0x7A)
        byte(register)
    }

    fun loadConstFalse(register: Int) {
        opcode(0x79)
        byte(register)
    }

    fun ret(register: Int) {
        opcode(0x5C)
        byte(register)
    }

    fun catchException(register: Int) {
        opcode(0x5D)
        byte(register)
    }

    fun tryGetById(dst: Int, obj: Int, cacheIndex: Int, stringId: Int) {
        opcode(0x39)
        byte(dst)
        byte(obj)
        byte(cacheIndex)
        short(stringId)
    }

    fun loadConstStringLongIndex(register: Int, stringId: Int) {
        opcode(0x74)
        byte(register)
        int(stringId)
    }

    fun strictEq(dst: Int, left: Int, right: Int) {
        opcode(0x0F)
        byte(dst)
        byte(left)
        byte(right)
    }

    fun neq(dst: Int, left: Int, right: Int) {
        opcode(0x10)
        byte(dst)
        byte(left)
        byte(right)
    }

    fun greaterThan(dst: Int, left: Int, right: Int) {
        opcode(0x14)
        byte(dst)
        byte(left)
        byte(right)
    }

    fun mov(dst: Int, src: Int) {
        opcode(0x08)
        byte(dst)
        byte(src)
    }

    fun jmp(label: Label) {
        opcode(0x8E)
        val addressOffset = output.size()
        byte(0)
        branchFixups.add(addressOffset to label)
    }

    fun jmpTrueLong(label: Label, register: Int) {
        opcode(0x91)
        val addressOffset = output.size()
        int(0)
        byte(register)
        longBranchFixups.add(addressOffset to label)
    }

    fun jmpLong(label: Label) {
        opcode(0x8F)
        val addressOffset = output.size()
        int(0)
        longBranchFixups.add(addressOffset to label)
    }

    /** Appends already-encoded bytecode, such as a copy of an existing body. */
    fun append(bytes: ByteArray) {
        output.write(bytes)
    }

    private fun opcode(value: Int) = byte(value)

    private fun byte(value: Int) {
        require(value in 0..0xFF) { "Hermes byte operand out of range: $value" }
        output.write(value)
    }

    private fun short(value: Int) {
        require(value in 0..0xFFFF) { "Hermes short operand out of range: $value" }
        byte(value and 0xFF)
        byte((value ushr 8) and 0xFF)
    }

    private fun int(value: Int) {
        short(value and 0xFFFF)
        short(value ushr 16)
    }
}
