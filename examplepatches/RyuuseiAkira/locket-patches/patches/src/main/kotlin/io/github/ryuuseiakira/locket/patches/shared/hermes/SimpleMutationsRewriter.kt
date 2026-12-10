// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/SimpleMutationsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Fixed-size in-place HBC v96 mutation rewriters

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_COMPLETE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_START_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_UNREACHABLE

internal object SimpleMutationsRewriter {

    private const val MIN_REMOTE_CONFIG_CALL2_LEN: Int = 16

    fun applyRemoteConfigReturnConst(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.RemoteConfigReturnConst,
    ): AppliedSite {
        val fnNameId = stringIds.getValue(mutation.functionName)
        val getterId = stringIds.getValue(mutation.getterMethodName)
        val keyId = stringIds.getValue(mutation.configKey)

        val candidates = doc.functionsNamed(fnNameId)
        require(candidates.size == 1) {
            "Expected 1 '${mutation.functionName}' function, found ${candidates.size}."
        }
        val fn = candidates.single()
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        var matchedRelCallOff = -1
        var matchedReturnReg = -1
        var matchCount = 0

        if (code.size >= MIN_REMOTE_CONFIG_CALL2_LEN) {
            var pos = 0
            while (pos < code.size) {
                val insLen = HbcOpcodes.stepInstruction(code, pos, code.size)
                val getLen = HbcDecoder.matchGetById(code, pos, getterId)
                if (getLen <= 0) {
                    pos += insLen
                    continue
                }
                val rFn = code[pos + 1]
                val rObj = code[pos + 2]
                val next = pos + getLen
                val strMatch = HbcDecoder.matchLoadConstString(code, next, keyId)
                if (strMatch == null) {
                    pos += insLen
                    continue
                }
                val rArg = code[next + 1]
                val callPos = next + strMatch
                if (callPos + 7 <= code.size &&
                    code[callPos] == OP_CALL2 &&
                    code[callPos + 2] == rFn &&
                    code[callPos + 3] == rObj &&
                    code[callPos + 4] == rArg
                ) {
                    val rDst = code[callPos + 1]
                    if (code[callPos + 5] == OP_RET && code[callPos + 6] == rDst) {
                        matchCount++
                        matchedRelCallOff = callPos
                        matchedReturnReg = rDst.toInt() and 0xff
                        pos = callPos + 7
                        continue
                    }
                }
                pos += insLen
            }
        }

        require(matchCount == 1) {
            "Expected 1 patchable Call2 site in '${mutation.functionName}' for '${mutation.configKey}', found $matchCount."
        }
        val retOpId = mutation.returnOpcode.toInt() and 0xff
        val retOpLen = if (retOpId in HbcOpcodes.OPCODE_LENGTHS.indices) HbcOpcodes.OPCODE_LENGTHS[retOpId] else -1
        require(retOpLen == 2) {
            "RemoteConfigReturnConst requires a 2-byte LoadConst opcode (got 0x${retOpId.toString(16)} with len=$retOpLen)."
        }

        val absOff = fn.codeOffset + matchedRelCallOff
        val rDstByte = matchedReturnReg.toByte()
        val patchBytes = byteArrayOf(mutation.returnOpcode, rDstByte, OP_RET, rDstByte, OP_UNREACHABLE)
        val patchedCode = code.copyOf()
        System.arraycopy(patchBytes, 0, patchedCode, matchedRelCallOff, patchBytes.size)
        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = fn.frameSize,
            highestReadCacheIndex = fn.highestReadCacheIndex,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            highestWriteCacheIndex = fn.highestWriteCacheIndex,
        )
        doc.writeBytes(absOff, patchBytes)

        return AppliedSite(
            label = mutation.label,
            functionIndex = fn.index,
            patchOffset = absOff,
            byteCount = 5,
            register = matchedReturnReg,
        )
    }

    fun applyFunctionEarlyReturn(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FunctionEarlyReturn,
    ): AppliedSite {
        require(mutation.replacement.isNotEmpty()) {
            "Replacement bytes for ${mutation.label} must not be empty."
        }
        val fnNameId = stringIds.getValue(mutation.functionName)
        val reqIds = mutation.requiredStrings.map(stringIds::getValue)
        val matching = doc.functionsNamed(fnNameId).filter { fn ->
            fn.codeSize >= mutation.replacement.size &&
                doc.byteAt(fn.codeOffset) != OP_START_GENERATOR &&
                HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(matching.size == 1) {
            "Expected 1 synchronous match for ${mutation.label}, found ${matching.size}."
        }
        val fn = matching.single()
        require(fn.frameSize >= 1) {
            "Function fn#${fn.index} (${mutation.label}) has frameSize=${fn.frameSize} < 1."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        var boundary = 0
        while (boundary < mutation.replacement.size) {
            val step = HbcOpcodes.stepInstruction(origCode, boundary, origCode.size)
            require(step > 0 && boundary + step <= origCode.size) {
                "Truncated instruction at +$boundary in fn#${fn.index} (${mutation.label})."
            }
            boundary += step
        }
        val patchedCode = origCode.copyOf()
        System.arraycopy(mutation.replacement, 0, patchedCode, 0, mutation.replacement.size)
        for (i in mutation.replacement.size until boundary) {
            patchedCode[i] = OP_UNREACHABLE
        }

        val clearExcFlag = !fn.overflowed && (fn.flags and FLAG_HAS_EXCEPTION_HANDLER) != 0
        val excHandlers = if (clearExcFlag) emptyList() else HbcRelocator.readExceptionHandlers(doc, fn)
        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = fn.frameSize,
            highestReadCacheIndex = fn.highestReadCacheIndex,
            exceptionHandlers = excHandlers,
            highestWriteCacheIndex = fn.highestWriteCacheIndex,
        )

        doc.writeBytes(fn.codeOffset, patchedCode, 0, boundary)
        if (clearExcFlag) {
            doc.clearSmallFuncExceptionHandlerFlag(fn.index)
        }

        return AppliedSite(
            label = mutation.label,
            functionIndex = fn.index,
            patchOffset = fn.codeOffset,
            byteCount = boundary,
            register = 0,
        )
    }

    fun applyGeneratorEarlyReturn(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GeneratorEarlyReturn,
    ): AppliedSite {
        val fnNameId = stringIds.getValue(mutation.functionName)
        val reqIds = mutation.requiredStrings.map(stringIds::getValue)
        val matching = doc.functionsNamed(fnNameId).mapNotNull { fn ->
            val code = doc.copySlice(fn.codeOffset, fn.codeSize)
            val resumePos = HbcDecoder.findGeneratorResumeOffset(code)
            val relOff = HbcDecoder.generatorPostResumeOffset(code)
            if (resumePos >= 0 && relOff >= 0 && HbcDecoder.containsAllStringRefs(code, reqIds)) {
                Triple(fn, resumePos, relOff)
            } else {
                null
            }
        }
        require(matching.size == 1) {
            "Expected 1 generator match for ${mutation.label}, found ${matching.size}."
        }
        val (fn, resumePos, relOff) = matching.single()
        require(fn.frameSize >= 1) {
            "Generator fn#${fn.index} (${mutation.label}) has frameSize=${fn.frameSize} < 1."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val doneReg = origCode[resumePos + 2]
        val doneRegInt = doneReg.toInt() and 0xff
        require(doneRegInt in 0 until fn.frameSize) {
            "Generator fn#${fn.index} (${mutation.label}) doneReg r$doneRegInt out of frameSize ${fn.frameSize}."
        }

        val stub = byteArrayOf(mutation.returnOpcode, doneReg, OP_COMPLETE_GENERATOR, OP_RET, doneReg)
        val overwriteEnd = relOff + stub.size
        var boundary = relOff
        while (boundary < overwriteEnd) {
            val step = HbcOpcodes.stepInstruction(origCode, boundary, origCode.size)
            require(step > 0 && boundary + step <= origCode.size) {
                "Truncated instruction at +$boundary in generator fn#${fn.index} (${mutation.label})."
            }
            boundary += step
        }

        val patchedCode = origCode.copyOf()
        System.arraycopy(stub, 0, patchedCode, relOff, stub.size)
        for (i in overwriteEnd until boundary) {
            patchedCode[i] = OP_UNREACHABLE
        }

        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = fn.frameSize,
            highestReadCacheIndex = fn.highestReadCacheIndex,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            highestWriteCacheIndex = fn.highestWriteCacheIndex,
        )

        val absOff = fn.codeOffset + relOff
        doc.writeBytes(absOff, patchedCode, relOff, boundary - relOff)

        return AppliedSite(
            label = mutation.label,
            functionIndex = fn.index,
            patchOffset = absOff,
            byteCount = boundary - relOff,
            register = doneRegInt,
        )
    }

    fun applyForceEntryJumpTrue(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ForceEntryJumpTrue,
    ): AppliedSite {
        val fnNameId = stringIds.getValue(mutation.functionName)
        val reqIds = mutation.requiredStrings.map(stringIds::getValue)
        val matching = doc.functionsNamed(fnNameId).filter { fn ->
            fn.codeSize >= 6 &&
                doc.byteAt(fn.codeOffset) != OP_START_GENERATOR &&
                HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(matching.size == 1) {
            "Expected 1 synchronous match for ${mutation.label}, found ${matching.size}."
        }
        val fn = matching.single()
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        require(code[0] == OP_LOAD_PARAM && (code[2].toInt() and 0xff) == 1) {
            "Expected LoadParam rDst, 1 at entry of ${mutation.label}."
        }
        val paramReg = code[1].toInt() and 0xff
        val jmpRel = 3
        val jmpAbs = fn.codeOffset + jmpRel

        val jmpLen: Int
        val relOffset: Int
        val patchedCode = code.copyOf()
        when (code[jmpRel]) {
            OP_JMP_TRUE -> {
                require(jmpRel + 3 <= code.size) { "Truncated JmpTrue in ${mutation.label}." }
                require((code[jmpRel + 2].toInt() and 0xff) == paramReg) {
                    "Expected JmpTrue on r$paramReg in ${mutation.label}."
                }
                relOffset = code[jmpRel + 1].toInt()
                jmpLen = 3
                patchedCode[jmpRel] = OP_JMP
                patchedCode[jmpRel + 2] = OP_UNREACHABLE
            }
            OP_JMP_TRUE_LONG -> {
                require(jmpRel + 6 <= code.size) { "Truncated JmpTrueLong in ${mutation.label}." }
                require((code[jmpRel + 5].toInt() and 0xff) == paramReg) {
                    "Expected JmpTrueLong on r$paramReg in ${mutation.label}."
                }
                relOffset = HbcOpcodes.readI32Le(code, jmpRel + 1)
                jmpLen = 6
                patchedCode[jmpRel] = OP_JMP_LONG
                patchedCode[jmpRel + 5] = OP_UNREACHABLE
            }
            else -> throw IllegalArgumentException(
                "Expected JmpTrue or JmpTrueLong after LoadParam in ${mutation.label}, " +
                    "found 0x${(code[jmpRel].toInt() and 0xff).toString(16)}.",
            )
        }

        val targetRel = jmpRel + relOffset
        require(targetRel in (jmpRel + jmpLen) until code.size) {
            "Disabled branch target (+$targetRel) out of bounds [${jmpRel + jmpLen}, ${code.size}) in ${mutation.label}."
        }
        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = fn.frameSize,
            highestReadCacheIndex = fn.highestReadCacheIndex,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            highestWriteCacheIndex = fn.highestWriteCacheIndex,
        )
        doc.writeBytes(jmpAbs, patchedCode, srcOffset = jmpRel, length = jmpLen)

        return AppliedSite(
            label = mutation.label,
            functionIndex = fn.index,
            patchOffset = jmpAbs,
            byteCount = jmpLen,
            register = paramReg,
        )
    }
}
