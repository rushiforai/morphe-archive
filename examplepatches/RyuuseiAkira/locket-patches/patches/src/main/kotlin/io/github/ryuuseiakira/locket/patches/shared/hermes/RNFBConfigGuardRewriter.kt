// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/RNFBConfigGuardRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cached JS RNFBConfigModule guard emitter & function wrapper

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_START_GENERATOR

/**
 * Emits a cached synchronous runtime toggle check against `LocketPatchesRuntime`'s published
 * `RNFBConfigModule` constants map.
 *
 * **Fast path (all calls after the first per JS VM):** reads the cached constants snapshot from
 * `global["RNFBConfigModule"]` via `LoadConstString + GetByVal` (~7 instructions, zero TurboModule
 * lookups, zero JNI/HashMap allocations).
 *
 * **Cold path (first call only):** resolves `global.__turboModuleProxy("RNFBConfigModule")`
 * (Bridgeless / New Architecture) with null-guarded fallback to
 * `global.nativeModuleProxy["RNFBConfigModule"]`, invokes `mod.getConstants()` first so
 * `JavaInteropTurboModule` never receives arbitrary property lookups, caches the returned truthy
 * constants object onto `global["RNFBConfigModule"]` via `PutByVal`, and reads `[configKey]` via
 * `LoadConstString + GetByVal` (100% safe for `StringKind::String` keys).
 */
internal object RNFBConfigGuardRewriter {

    /**
     * Resolves and caches the `RNFBConfigModule` constants object into [r1] (using [r0] and [r2]
     * as scratch registers). Jumps to [onLoaded] with `r1 = constants`, or to [onMissing] when the
     * native module cannot be resolved.
     */
    fun emitLoadConfigObject(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        r0: Int,
        r1: Int,
        r2: Int,
        onLoaded: HbcAssembler.Label,
        onMissing: HbcAssembler.Label,
    ) {
        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        val moduleStrId = stringIds.getValue("RNFBConfigModule")
        val getConstantsId = stringIds["getConstants"]

        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy' strings."
        }

        val lblTryLegacy = if (turboProxyId != null && legacyProxyId != null) asm.createLabel("tryLegacy") else null
        val lblTryDirect = if (legacyProxyId != null && getConstantsId != null) asm.createLabel("tryDirect") else null
        val needsCacheBlock = (turboProxyId != null && getConstantsId != null) || legacyProxyId != null
        val lblCacheConstants = if (needsCacheBlock) asm.createLabel("cacheConstants") else null

        // Fast path: r1 = global["RNFBConfigModule"]; if (r1) goto onLoaded
        asm.getGlobalObject(r0)
        asm.loadConstString(r2, moduleStrId)
        asm.getByVal(r1, r0, r2)
        asm.jmpTrue(r1, onLoaded)

        // Cold path 1: Bridgeless / TurboModule: global.__turboModuleProxy("RNFBConfigModule")
        // Never cache a raw TurboModule HostObject directly: require a truthy getConstants() object.
        if (turboProxyId != null) {
            val onTurboMiss = lblTryLegacy ?: onMissing
            asm.getProp(dst = r1, obj = r0, keyScratchReg = r2, stringId = turboProxyId)
            asm.jmpFalse(r1, onTurboMiss)
            asm.loadConstString(r2, moduleStrId)
            asm.call2(dst = r1, callee = r1, thisArg = r0, arg0 = r2)
            asm.jmpFalse(r1, onTurboMiss)
            if (getConstantsId != null) {
                asm.getProp(dst = r2, obj = r1, keyScratchReg = r0, stringId = getConstantsId)
                asm.jmpFalse(r2, onMissing)
                asm.call1(dst = r0, callee = r2, thisArg = r1)
                asm.jmpFalse(r0, onMissing)
                asm.jmp(lblCacheConstants!!)
            } else {
                asm.jmp(onMissing)
            }
        }

        // Cold path 2: Old Architecture fallback: global.nativeModuleProxy?.["RNFBConfigModule"]
        if (legacyProxyId != null) {
            if (lblTryLegacy != null) asm.bind(lblTryLegacy)
            asm.getProp(dst = r1, obj = r0, keyScratchReg = r2, stringId = legacyProxyId)
            asm.jmpFalse(r1, onMissing)
            asm.loadConstString(r2, moduleStrId)
            asm.getByVal(r1, r1, r2)
            asm.jmpFalse(r1, onMissing)

            if (getConstantsId != null) {
                asm.getProp(dst = r2, obj = r1, keyScratchReg = r0, stringId = getConstantsId)
                asm.jmpFalse(r2, lblTryDirect!!)
                asm.call1(dst = r0, callee = r2, thisArg = r1)
                asm.jmpFalse(r0, lblTryDirect)
                asm.jmp(lblCacheConstants!!)

                // Direct module fallback strictly for legacy nativeModuleProxy when getConstants() is absent/falsy.
                asm.bind(lblTryDirect)
            }
            asm.mov(r0, r1)
        }

        // Cache truthy constants object in r0 onto global["RNFBConfigModule"], return in r1.
        if (lblCacheConstants != null) {
            asm.bind(lblCacheConstants)
            asm.getGlobalObject(r1)
            asm.loadConstString(r2, moduleStrId)
            asm.putByVal(obj = r1, keyReg = r2, valReg = r0)
            asm.mov(r1, r0)
            asm.jmp(onLoaded)
        }
    }

    /**
     * Reads `rConst[valueKeyId]` into [rDst] (using [rTmp] as scratch). If the key is nullish
     * (`== null`, i.e. `null` or `undefined`), invokes [emitFallback] to populate [rDst] with the
     * patch-time default (preserving falsy values `0`, `false`, and `""`).
     */
    fun emitReadConfigValue(
        asm: HbcAssembler,
        rConst: Int,
        rDst: Int,
        rTmp: Int,
        valueKeyId: Int,
        emitFallback: (Int) -> Unit,
    ) {
        require(rConst != rTmp && rDst != rTmp) {
            "emitReadConfigValue requires rTmp ($rTmp) distinct from rConst ($rConst) and rDst ($rDst)."
        }
        val lblDone = asm.createLabel("cfgValDone")
        asm.loadConstString(rTmp, valueKeyId)
        asm.getByVal(rDst, rConst, rTmp)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rTmp)
        asm.jNotEqual(rDst, rTmp, lblDone)
        emitFallback(rDst)
        asm.bind(lblDone)
    }

    fun emitCachedConfigCheck(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        r0: Int,
        r1: Int,
        r2: Int,
        configKeyId: Int,
        onTrue: HbcAssembler.Label,
        onFalse: HbcAssembler.Label,
    ) {
        val lblReadKey = asm.createLabel("readKey")
        emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = r0,
            r1 = r1,
            r2 = r2,
            onLoaded = lblReadKey,
            onMissing = onFalse,
        )

        // readKey: if (r1[configKey]) goto onTrue else goto onFalse
        asm.bind(lblReadKey)
        asm.loadConstString(r2, configKeyId)
        asm.getByVal(r2, r1, r2)
        asm.jmpTrue(r2, onTrue)
        asm.jmp(onFalse)
    }

    fun applyGuardWithRNFBConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardWithRNFBConfig,
    ): RelocationResult {
        val orig = findUniqueTarget(doc, stringIds, mutation.functionName, mutation.requiredStrings)
        return guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.loadConstOp(mutation.stubReturnOpcode, 0)
            asm.ret(0)
        }
    }

    fun applyGuardIntWithRNFBConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardIntWithRNFBConfig,
    ): RelocationResult {
        val orig = findUniqueTarget(doc, stringIds, mutation.functionName, mutation.requiredStrings)
        val valueKeyId = mutation.valueKey?.let(stringIds::getValue)
        return guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            if (valueKeyId != null) {
                emitReadConfigValue(asm, rConst = 1, rDst = 0, rTmp = 2, valueKeyId = valueKeyId) { dst ->
                    asm.loadConstInt(dst, mutation.intValue)
                }
            } else {
                asm.loadConstInt(0, mutation.intValue)
            }
            asm.ret(0)
        }
    }

    fun applyGuardDoubleWithRNFBConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardDoubleWithRNFBConfig,
    ): RelocationResult {
        val orig = findUniqueTarget(doc, stringIds, mutation.functionName, mutation.requiredStrings)
        val valueKeyId = mutation.valueKey?.let(stringIds::getValue)
        return guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            if (valueKeyId != null) {
                emitReadConfigValue(asm, rConst = 1, rDst = 0, rTmp = 2, valueKeyId = valueKeyId) { dst ->
                    asm.loadConstDouble(dst, mutation.doubleValue)
                }
            } else {
                asm.loadConstDouble(0, mutation.doubleValue)
            }
            asm.ret(0)
        }
    }

    internal fun findUniqueTarget(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        functionName: String,
        requiredStrings: List<String>,
    ): FunctionMeta {
        val fnNameId = stringIds.getValue(functionName)
        val requiredIds = requiredStrings.map(stringIds::getValue)
        val candidates = doc.functionsNamed(fnNameId)
            .filter { HbcDecoder.containsAllStringRefs(doc, it, requiredIds) }
        require(candidates.size == 1) {
            "Expected 1 '$functionName' function matching $requiredStrings, found ${candidates.size}."
        }
        return candidates.single()
    }

    internal fun guardFunctionBody(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int = 3 + CALL2_OUTGOING_SLOTS,
        emitStub: (HbcAssembler) -> Unit,
    ): RelocationResult = guardFunctionBodyWithFallback(
        doc = doc,
        stringIds = stringIds,
        orig = orig,
        configKey = configKey,
        siteLabel = siteLabel,
        minFrameSize = minFrameSize,
    ) { asm, _, _ -> emitStub(asm) }

    internal fun guardFunctionBodyWithFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int = 3 + CALL2_OUTGOING_SLOTS,
        emitStub: (asm: HbcAssembler, lblOrig: HbcAssembler.Label, extraExceptionHandlers: MutableList<Triple<Int, Int, Int>>) -> Unit,
    ): RelocationResult {
        require(!orig.overflowed) {
            "fn#${orig.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} ($siteLabel) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(origCode.isEmpty() || origCode[0] != OP_START_GENERATOR) {
            "Refusing to prepend prologue guard before StartGenerator in fn#${orig.index} ($siteLabel)."
        }
        val keyStrId = stringIds.getValue(configKey)

        val maxOrigFixedOutgoing = HbcOpcodes.maxFixedCallOutgoingSlots(origCode)
        val stubLocalRegs = (minFrameSize - CALL2_OUTGOING_SLOTS).coerceAtLeast(3)
        val newFrameSize = maxOf(orig.frameSize, minFrameSize)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded fn#${orig.index} ($siteLabel) frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }
        if (orig.frameSize < newFrameSize) {
            require(!HbcDecoder.containsStackTopCallOp(origCode)) {
                "Cannot grow frameSize (${orig.frameSize} -> $newFrameSize) on fn#${orig.index} ($siteLabel) containing stack-top call ops."
            }
        }
        require(newFrameSize >= maxOrigFixedOutgoing) {
            "Guarded fn#${orig.index} ($siteLabel) frameSize ($newFrameSize) < required call outgoing slots ($maxOrigFixedOutgoing)."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 320)
        val lblStub = asm.createLabel("stub")
        val lblOrig = asm.createLabel("orig")

        emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = keyStrId,
            onTrue = lblStub,
            onFalse = lblOrig,
        )

        // Reset clobbered stub registers back to `undefined` on fallthrough so original code (including
        // lazy-arguments opcodes 0x81..0x83 and uninitialized register reads) sees a pristine frame.
        asm.bind(lblOrig)
        val resetCount = minOf(stubLocalRegs, newFrameSize)
        for (r in 0 until resetCount) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val extraHandlers = ArrayList<Triple<Int, Int, Int>>(2)
        asm.bind(lblStub)
        emitStub(asm, lblOrig, extraHandlers)

        val explicitHandlers = if (extraHandlers.isNotEmpty()) {
            HbcRelocator.remapExceptionHandlers(doc, orig, delta = prefixLen) + extraHandlers
        } else null

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
            explicitExceptionHandlers = explicitHandlers,
        )
    }
}
