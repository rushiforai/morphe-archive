// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcValidator.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Static HBC v96 VM-invariant bytecode verifier

package io.github.ryuuseiakira.locket.patches.shared.hermes

/**
 * Verifies Hermes HBC v96 VM invariants on every relocated or synthesized function before it is
 * committed into the bundle:
 *
 * 1. Every instruction decodes cleanly to exact `code.size` boundaries.
 * 2. Every register operand is `< frameSize`.
 * 3. Every `GetById*` / `PutById*` / `PutNewOwnById*` string operand has `StringKind::Identifier`
 *    when the bundle carries a `stringKindTable` (preventing `libhermes.so` `SIGSEGV`).
 * 4. Every jump target and exception-handler `(start, end, target)` lands on an exact instruction boundary.
 * 5. Every `Call1`–`Call4` satisfies `frameSize >= outgoingSlots` AND keeps all call operand
 *    registers below `frameSize - outgoingSlots` (preventing caller-frame smash).
 * 6. `highestReadCacheIndex >= maxUsedReadCacheIndex`.
 */
internal object HbcValidator {

    @JvmOverloads
    fun validateFunction(
        doc: HbcDocument,
        code: ByteArray,
        frameSize: Int,
        highestReadCacheIndex: Int,
        exceptionHandlers: List<Triple<Int, Int, Int>> = emptyList(),
        highestWriteCacheIndex: Int = -1,
    ) {
        require(highestReadCacheIndex in 0..0xff) {
            "Function highestReadCacheIndex ($highestReadCacheIndex) out of 8-bit range [0, 255]."
        }
        if (highestWriteCacheIndex >= 0) {
            require(highestWriteCacheIndex in 0..0xff) {
                "Function highestWriteCacheIndex ($highestWriteCacheIndex) out of 8-bit range [0, 255]."
            }
        }
        val validPcs = HashSet<Int>(code.size / 2 + 1)
        val jumpTargets = ArrayList<Pair<Int, Int>>()
        val fixedCallChecks = ArrayList<Triple<Int, Int, IntArray>>() // (callPc, nextPc, writes)
        val stackTopCallChecks = ArrayList<Triple<Int, Int, IntArray>>() // (callPc, nextPc, writes)
        var maxReadCache = -1
        var maxWriteCache = -1
        var pos = 0

        while (pos < code.size) {
            validPcs.add(pos)
            val opByte = code[pos]
            val opId = opByte.toInt() and 0xff
            require(opId in HbcOpcodes.OPCODE_LENGTHS.indices) {
                "Invalid HBC v96 opcode 0x${opId.toString(16)} at +$pos."
            }
            require(opId != (HbcOpcodes.OP_SWITCH_IMM.toInt() and 0xff)) {
                "SwitchImm (0x85) at +$pos carries an IP-relative jump table and cannot be validated/relocated safely."
            }
            val len = HbcOpcodes.OPCODE_LENGTHS[opId]
            require(pos + len <= code.size) {
                "Truncated instruction 0x${opId.toString(16)} at +$pos (len=$len, size=${code.size})."
            }

            val access = HbcOpcodes.instructionRegAccess(code, pos, code.size, frameSize)
            for (r in access.writes) {
                require(r in 0 until frameSize) {
                    "Write register r$r out of frameSize $frameSize at +$pos."
                }
            }
            for (r in access.reads) {
                require(r in 0 until frameSize) {
                    "Read register r$r out of frameSize $frameSize at +$pos."
                }
            }

            val strId = HbcDecoder.extractStringId(code, pos, code.size)
            if (strId != null) {
                require(strId in 0 until doc.stringCount) {
                    "String operand stringId=$strId on opcode 0x${opId.toString(16)} at +$pos exceeds stringCount ${doc.stringCount}."
                }
            }

            val identId = HbcDecoder.extractRequiredIdentifierId(code, pos, code.size)
            if (identId != null) {
                require(identId in 0 until doc.stringCount) {
                    "Identifier stringId=$identId at +$pos exceeds stringCount ${doc.stringCount}."
                }
                require(doc.isIdentifier(identId)) {
                    "Opcode 0x${opId.toString(16)} at +$pos requires StringKind::Identifier, but stringId=$identId is StringKind::String."
                }
            }

            val getById = HbcDecoder.decodeGetById(code, pos, code.size)
            if (getById != null && getById.cacheIdx > maxReadCache) {
                maxReadCache = getById.cacheIdx
            }

            val putById = HbcDecoder.decodePutById(code, pos, code.size)
            if (putById != null && putById.cacheIdx > maxWriteCache) {
                maxWriteCache = putById.cacheIdx
            }

            val jmp = HbcDecoder.decodeJump(code, pos, code.size)
            if (jmp != null) {
                jumpTargets.add(pos to jmp.targetRelPc)
            }

            val closure = HbcDecoder.decodeCreateClosure(code, pos, code.size, generatorsOnly = null)
            if (closure != null) {
                require(closure.funcIdx in 0 until doc.functionCount) {
                    "Closure target fn#${closure.funcIdx} at +$pos exceeds functionCount ${doc.functionCount}."
                }
            }

            if (opByte == HbcOpcodes.OP_CALL_DIRECT || opByte == HbcOpcodes.OP_CALL_DIRECT_LONG_INDEX) {
                val callDirectIdx = if (opByte == HbcOpcodes.OP_CALL_DIRECT) {
                    HbcOpcodes.readU16Le(code, pos + 3)
                } else {
                    HbcOpcodes.readU32Le(code, pos + 3).toInt()
                }
                require(callDirectIdx in 0 until doc.functionCount) {
                    "CallDirect target fn#$callDirectIdx at +$pos exceeds functionCount ${doc.functionCount}."
                }
            }

            val outgoingSlots = HbcOpcodes.fixedCallOutgoingSlots(opByte)
            if (outgoingSlots > 0) {
                require(frameSize >= outgoingSlots) {
                    "Call opcode 0x${opId.toString(16)} at +$pos requires frameSize >= $outgoingSlots (got $frameSize)."
                }
                val safeLocalLimit = frameSize - outgoingSlots
                for (r in access.reads) {
                    require(r < safeLocalLimit) {
                        "Call opcode 0x${opId.toString(16)} at +$pos reads r$r inside outgoing StackFrameLayout [$safeLocalLimit, $frameSize)."
                    }
                }
                val safeResultLimit = frameSize - HbcOpcodes.CALL_HEADER_SLOTS
                for (r in access.writes) {
                    require(r < safeResultLimit) {
                        "Call opcode 0x${opId.toString(16)} at +$pos writes r$r inside CallerExtraRegistersAtEnd [$safeResultLimit, $frameSize)."
                    }
                }
                fixedCallChecks.add(Triple(pos, pos + len, access.writes))
            }

            if (HbcOpcodes.isStackTopCallOpcode(opByte)) {
                val argc = stackTopCallArgCount(code, pos)
                val calleeReg = stackTopCallCalleeReg(code, pos)
                require(argc >= 0L && frameSize.toLong() >= HbcOpcodes.CALL_HEADER_SLOTS.toLong() + argc) {
                    "Stack-top call opcode 0x${opId.toString(16)} at +$pos requires frameSize >= ${HbcOpcodes.CALL_HEADER_SLOTS} + $argc (got $frameSize)."
                }
                val safeHeaderLimit = frameSize - HbcOpcodes.CALL_HEADER_SLOTS
                for (r in access.writes) {
                    require(r < safeHeaderLimit) {
                        "Stack-top call opcode 0x${opId.toString(16)} at +$pos writes r$r inside CallerExtraRegistersAtEnd [$safeHeaderLimit, $frameSize)."
                    }
                }
                if (calleeReg != null) {
                    require(calleeReg < safeHeaderLimit) {
                        "Stack-top call opcode 0x${opId.toString(16)} at +$pos reads callee r$calleeReg inside CallerExtraRegistersAtEnd [$safeHeaderLimit, $frameSize)."
                    }
                }
                stackTopCallChecks.add(Triple(pos, pos + len, access.writes))
            }

            pos += len
        }

        for ((srcPc, tgtPc) in jumpTargets) {
            require(tgtPc in validPcs) {
                "Jump at +$srcPc targets +$tgtPc which is not a valid instruction boundary (codeSize=${code.size})."
            }
        }

        for ((idx, eh) in exceptionHandlers.withIndex()) {
            val (start, end, target) = eh
            require(start <= end) {
                "Exception handler #$idx start (+$start) exceeds end (+$end)."
            }
            require(start in validPcs) {
                "Exception handler #$idx start +$start is not on an instruction boundary."
            }
            require(end == code.size || end in validPcs) {
                "Exception handler #$idx end +$end is not on an instruction boundary."
            }
            require(target in validPcs) {
                "Exception handler #$idx target +$target is not on an instruction boundary."
            }
        }

        for ((callPc, nextPc, writes) in fixedCallChecks) {
            val outgoingSlots = HbcOpcodes.fixedCallOutgoingSlots(code[callPc])
            val safeLocalLimit = frameSize - outgoingSlots
            val postCallRoots = collectPostCallRoots(code, callPc, nextPc, exceptionHandlers)
            for (r in safeLocalLimit until frameSize) {
                if (r in writes) continue
                require(!HbcDecoder.canReadBeforeWrite(code, postCallRoots, r, frameSize)) {
                    val opHex = (code[callPc].toInt() and 0xff).toString(16)
                    "Register r$r is live across Call opcode 0x$opHex at +$callPc inside its outgoing StackFrameLayout [$safeLocalLimit, $frameSize)."
                }
            }
        }

        val safeHeaderLimit = frameSize - HbcOpcodes.CALL_HEADER_SLOTS
        for ((callPc, nextPc, writes) in stackTopCallChecks) {
            val postCallRoots = collectPostCallRoots(code, callPc, nextPc, exceptionHandlers)
            for (r in safeHeaderLimit until frameSize) {
                if (r in writes) continue
                require(!HbcDecoder.canReadBeforeWrite(code, postCallRoots, r, frameSize)) {
                    val opHex = (code[callPc].toInt() and 0xff).toString(16)
                    "Register r$r is live across stack-top call opcode 0x$opHex at +$callPc inside CallerExtraRegistersAtEnd [$safeHeaderLimit, $frameSize)."
                }
            }
        }

        if (maxReadCache > 0) {
            require(highestReadCacheIndex >= maxReadCache) {
                "Function highestReadCacheIndex ($highestReadCacheIndex) < max used read cache ($maxReadCache)."
            }
        }
        if (highestWriteCacheIndex >= 0 && maxWriteCache > 0) {
            require(highestWriteCacheIndex >= maxWriteCache) {
                "Function highestWriteCacheIndex ($highestWriteCacheIndex) < max used write cache ($maxWriteCache)."
            }
        }
    }

    private fun collectPostCallRoots(
        code: ByteArray,
        callPc: Int,
        nextPc: Int,
        exceptionHandlers: List<Triple<Int, Int, Int>>,
    ): List<Int> {
        val roots = ArrayList<Int>(2)
        if (nextPc < code.size) roots.add(nextPc)
        for ((ehStart, ehEnd, ehTarget) in exceptionHandlers) {
            if (callPc in ehStart until ehEnd) roots.add(ehTarget)
        }
        return roots
    }

    private fun stackTopCallArgCount(code: ByteArray, pos: Int): Long = when (code[pos]) {
        HbcOpcodes.OP_CALL, HbcOpcodes.OP_CONSTRUCT, HbcOpcodes.OP_CALL_BUILTIN ->
            (code[pos + 3].toInt() and 0xff).toLong()
        HbcOpcodes.OP_CALL_DIRECT, HbcOpcodes.OP_CALL_DIRECT_LONG_INDEX ->
            (code[pos + 2].toInt() and 0xff).toLong()
        HbcOpcodes.OP_CALL_LONG, HbcOpcodes.OP_CONSTRUCT_LONG, HbcOpcodes.OP_CALL_BUILTIN_LONG ->
            HbcOpcodes.readU32Le(code, pos + 3)
        else -> -1L
    }

    private fun stackTopCallCalleeReg(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        HbcOpcodes.OP_CALL, HbcOpcodes.OP_CONSTRUCT, HbcOpcodes.OP_CALL_LONG, HbcOpcodes.OP_CONSTRUCT_LONG ->
            code[pos + 2].toInt() and 0xff
        else -> null
    }
}
