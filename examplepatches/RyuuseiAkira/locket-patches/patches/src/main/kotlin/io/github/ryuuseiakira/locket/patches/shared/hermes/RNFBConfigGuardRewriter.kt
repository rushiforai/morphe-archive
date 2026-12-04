// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/RNFBConfigGuardRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cached JS RNFBConfigModule guard emitter & function wrapper

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS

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
        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        val moduleStrId = stringIds.getValue("RNFBConfigModule")
        val getConstantsId = stringIds["getConstants"]

        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy' strings."
        }

        val lblReadKey = asm.createLabel("readKey")
        val lblTryLegacy = asm.createLabel("tryLegacy")
        val lblHaveModule = asm.createLabel("haveModule")
        val lblTryDirect = asm.createLabel("tryDirect")

        // Fast path: r1 = global["RNFBConfigModule"]; if (r1) goto readKey
        asm.getGlobalObject(r0)
        asm.loadConstString(r2, moduleStrId)
        asm.getByVal(r1, r0, r2)
        asm.jmpTrue(r1, lblReadKey)

        // Cold path 1: Bridgeless / TurboModule: global.__turboModuleProxy("RNFBConfigModule")
        if (turboProxyId != null) {
            asm.getProp(dst = r1, obj = r0, keyScratchReg = r2, stringId = turboProxyId)
            asm.jmpFalse(r1, if (legacyProxyId != null) lblTryLegacy else onFalse)
            asm.loadConstString(r2, moduleStrId)
            asm.call2(dst = r1, callee = r1, thisArg = r0, arg0 = r2)
            if (legacyProxyId != null) {
                asm.jmpTrue(r1, lblHaveModule)
            } else {
                asm.jmpFalse(r1, onFalse)
            }
        }

        // Cold path 2: Old Architecture fallback: global.nativeModuleProxy?.["RNFBConfigModule"]
        if (legacyProxyId != null) {
            asm.bind(lblTryLegacy)
            asm.getProp(dst = r1, obj = r0, keyScratchReg = r2, stringId = legacyProxyId)
            asm.jmpFalse(r1, onFalse)
            asm.loadConstString(r2, moduleStrId)
            asm.getByVal(r1, r1, r2)
            asm.jmpFalse(r1, onFalse)
        }

        // Cold path 3a: mod.getConstants() -> cache on global["RNFBConfigModule"]
        if (turboProxyId != null && legacyProxyId != null) {
            asm.bind(lblHaveModule)
        }
        if (getConstantsId != null) {
            asm.getProp(dst = r2, obj = r1, keyScratchReg = r0, stringId = getConstantsId)
            asm.jmpFalse(r2, lblTryDirect)
            asm.call1(dst = r0, callee = r2, thisArg = r1)
            asm.jmpFalse(r0, lblTryDirect)

            // Cache truthy constants object on global["RNFBConfigModule"]
            asm.getGlobalObject(r1)
            asm.loadConstString(r2, moduleStrId)
            asm.putByVal(obj = r1, keyReg = r2, valReg = r0)
            asm.mov(r1, r0)
            asm.jmp(lblReadKey)
        }

        // Cold path 3b: direct module fallback when getConstants() is absent
        if (getConstantsId != null) {
            asm.bind(lblTryDirect)
        }
        asm.getGlobalObject(r0)
        asm.loadConstString(r2, moduleStrId)
        asm.putByVal(obj = r0, keyReg = r2, valReg = r1)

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
        return guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.loadConstInt(0, mutation.intValue)
            asm.ret(0)
        }
    }

    fun applyGuardDoubleWithRNFBConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardDoubleWithRNFBConfig,
    ): RelocationResult {
        val orig = findUniqueTarget(doc, stringIds, mutation.functionName, mutation.requiredStrings)
        return guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.loadConstDouble(0, mutation.doubleValue)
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
    ): RelocationResult {
        require(!orig.overflowed) {
            "fn#${orig.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} ($siteLabel) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val keyStrId = stringIds.getValue(configKey)

        // r0..r2 (3 locals) + Call2 (8 outgoing slots) = frameSize >= 11.
        // Functions with orig.frameSize >= minFrameSize keep their exact frameSize (preserving stack-top ops).
        val newFrameSize = maxOf(orig.frameSize, minFrameSize)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded fn#${orig.index} ($siteLabel) frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 160)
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

        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        asm.bind(lblStub)
        emitStub(asm)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }
}
