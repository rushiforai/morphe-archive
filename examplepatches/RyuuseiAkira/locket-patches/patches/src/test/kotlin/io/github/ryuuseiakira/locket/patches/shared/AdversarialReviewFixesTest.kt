// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/AdversarialReviewFixesTest.kt
// Kotlin / JUnit 5 test suite for adversarial review P0/P1 Hermes HBC fixes & CI-unconditional synthetic rewriter coverage

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AdversarialReviewFixesTest {

    @Test
    fun `P0-1 instructionRegAccess includes frameSize-7 for Construct and ConstructLong and excludes it for CallBuiltin`() {
        val frameSize = 20
        val thisSlot = frameSize - 7 // 13
        val arg1Slot = frameSize - 8 // 12

        // OP_CONSTRUCT (0x50): [op, dst, callee, argc=2]
        val constructCode = byteArrayOf(HbcOpcodes.OP_CONSTRUCT, 1, 2, 2)
        val constructAccess = HbcOpcodes.instructionRegAccess(constructCode, 0, constructCode.size, frameSize)
        assertEquals(listOf(1), constructAccess.writes.toList())
        assertTrue(2 in constructAccess.reads, "OP_CONSTRUCT must read callee register")
        assertTrue(thisSlot in constructAccess.reads, "OP_CONSTRUCT must read implicit this slot (frameSize - 7 = $thisSlot)")
        assertTrue(arg1Slot in constructAccess.reads, "OP_CONSTRUCT must read arg slot (frameSize - 8 = $arg1Slot)")

        // OP_CONSTRUCT_LONG (0x57): [op, dst, callee, argc_u32_le=3]
        val frameSizeLong = 24
        val longThisSlot = frameSizeLong - 7 // 17
        val constructLongCode = byteArrayOf(
            HbcOpcodes.OP_CONSTRUCT_LONG, 3, 4,
            3, 0, 0, 0,
        )
        val constructLongAccess = HbcOpcodes.instructionRegAccess(
            constructLongCode,
            0,
            constructLongCode.size,
            frameSizeLong,
        )
        assertEquals(listOf(3), constructLongAccess.writes.toList())
        assertTrue(4 in constructLongAccess.reads, "OP_CONSTRUCT_LONG must read callee register")
        assertTrue(
            longThisSlot in constructLongAccess.reads,
            "OP_CONSTRUCT_LONG must read implicit this slot (frameSize - 7 = $longThisSlot)",
        )
        assertTrue((frameSizeLong - 8) in constructLongAccess.reads)
        assertTrue((frameSizeLong - 9) in constructLongAccess.reads)

        // OP_CALL_BUILTIN (0x59): [op, dst, builtinIdx, argc=2] -> excludes frameSize - 7
        val callBuiltinCode = byteArrayOf(HbcOpcodes.OP_CALL_BUILTIN, 5, 0x0a, 2)
        val callBuiltinAccess = HbcOpcodes.instructionRegAccess(callBuiltinCode, 0, callBuiltinCode.size, frameSize)
        assertEquals(listOf(5), callBuiltinAccess.writes.toList())
        assertFalse(
            thisSlot in callBuiltinAccess.reads,
            "OP_CALL_BUILTIN must exclude frameSize - 7 ($thisSlot)",
        )
        assertTrue(arg1Slot in callBuiltinAccess.reads, "OP_CALL_BUILTIN must read explicit arg slot ($arg1Slot)")

        // OP_CALL_BUILTIN_LONG (0x5a): [op, dst, builtinIdx, argc_u32_le=2] -> excludes frameSize - 7
        val callBuiltinLongCode = byteArrayOf(
            HbcOpcodes.OP_CALL_BUILTIN_LONG, 6, 0x0b,
            2, 0, 0, 0,
        )
        val callBuiltinLongAccess = HbcOpcodes.instructionRegAccess(
            callBuiltinLongCode,
            0,
            callBuiltinLongCode.size,
            frameSize,
        )
        assertEquals(listOf(6), callBuiltinLongAccess.writes.toList())
        assertFalse(
            thisSlot in callBuiltinLongAccess.reads,
            "OP_CALL_BUILTIN_LONG must exclude frameSize - 7 ($thisSlot)",
        )
        assertTrue(arg1Slot in callBuiltinLongAccess.reads)
    }

    @Test
    fun `P0-2 CustomQuickReactions deduplicates distinct IntArray instances with identical codepoints`() {
        val m1 = HermesMutation.CustomQuickReactions(
            emojiCodePoints = listOf(intArrayOf(0x2764, 0xFE0F), intArrayOf(0x1F525)),
            pinOrder = true,
        )
        val m2 = HermesMutation.CustomQuickReactions(
            emojiCodePoints = listOf(intArrayOf(0x2764, 0xFE0F), intArrayOf(0x1F525)),
            pinOrder = true,
        )
        val mDiff = HermesMutation.CustomQuickReactions(
            emojiCodePoints = listOf(intArrayOf(0x2764, 0xFE0F), intArrayOf(0x1F602)),
            pinOrder = true,
        )

        assertEquals(m1, m2, "CustomQuickReactions with distinct IntArrays of identical codepoints must be equal")
        assertEquals(m1.hashCode(), m2.hashCode(), "Equal CustomQuickReactions must share hashCode")
        assertNotEquals(m1, mDiff, "Distinct emoji codepoints must not compare equal")

        // Distinct IntArray instances with identical codepoints must deduplicate cleanly in patchTagged
        // (i.e. proceed past singleton conflict validation instead of throwing Conflicting singleton error).
        val stubBundle = buildBundle(
            strings = listOf("stubFn"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val dedupErr = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                stubBundle,
                listOf(
                    TaggedMutation("PatchA", m1),
                    TaggedMutation("PatchB", m2),
                ),
            )
        }
        assertFalse(
            dedupErr.message.orEmpty().contains("Conflicting singleton"),
            "Identical CustomQuickReactions with distinct IntArrays must deduplicate, got: ${dedupErr.message}",
        )

        val conflictErr = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                stubBundle,
                listOf(
                    TaggedMutation("PatchA", m1),
                    TaggedMutation("PatchC", mDiff),
                ),
            )
        }
        assertTrue(
            conflictErr.message.orEmpty().contains("Conflicting singleton"),
            "Conflicting CustomQuickReactions configs must fail fast, got: ${conflictErr.message}",
        )
    }

    @Test
    fun `P0-3 and P1-23 VideoUploadRewriter rejects non-identifier All and relocates to GetByIdLong on 8-bit and 16-bit overflow`() {
        // 1. Rejects non-identifier "All"
        val nonIdentBundle = buildSyntheticVideoUploadBundle(
            allAtIndex = null,
            useShortGetForImages = false,
            nonIdentifierAll = true,
        )
        val nonIdentErr = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(nonIdentBundle, HermesMutation.EnableCameraRollVideoUpload())
        }
        assertTrue(
            nonIdentErr.message.orEmpty().contains("All") &&
                nonIdentErr.message.orEmpty().contains("Identifier"),
            "Expected StringKind::Identifier error for 'All', got: ${nonIdentErr.message}",
        )

        // 2. 8-bit overflow (OP_GET_BY_ID_SHORT with allId = 300 > 0xff) -> upgrades to 8-byte OP_GET_BY_ID_LONG + relocates
        val overflow8Bundle = buildSyntheticVideoUploadBundle(
            allAtIndex = 300,
            useShortGetForImages = true,
            nonIdentifierAll = false,
        )
        val res8 = HermesPatcher.patch(overflow8Bundle, HermesMutation.EnableCameraRollVideoUpload())
        assertValidSha1Footer(res8.bytes)
        assertEquals(4, res8.appliedSites.size, "Expected all 4 VideoUpload sites to apply")
        val doc8 = HbcDocument.parse(res8.bytes)
        val useCameraRollMeta8 = doc8.readFunctionMeta(0)
        val useCameraRollCode8 = doc8.copySlice(useCameraRollMeta8.codeOffset, useCameraRollMeta8.codeSize)
        assertTrue(
            containsGetByIdLongForString(useCameraRollCode8, 300),
            "8-bit overflow must upgrade OP_GET_BY_ID_SHORT to OP_GET_BY_ID_LONG(300)",
        )
        validateAllFunctions(doc8)

        // 3. 16-bit overflow (OP_GET_BY_ID with allId = 65540 > 0xffff) -> upgrades to 8-byte OP_GET_BY_ID_LONG + relocates
        val overflow16Bundle = buildSyntheticVideoUploadBundle(
            allAtIndex = 65540,
            useShortGetForImages = false,
            nonIdentifierAll = false,
        )
        val res16 = HermesPatcher.patch(overflow16Bundle, HermesMutation.EnableCameraRollVideoUpload())
        assertValidSha1Footer(res16.bytes)
        assertEquals(4, res16.appliedSites.size)
        val doc16 = HbcDocument.parse(res16.bytes)
        val useCameraRollMeta16 = doc16.readFunctionMeta(0)
        val useCameraRollCode16 = doc16.copySlice(useCameraRollMeta16.codeOffset, useCameraRollMeta16.codeSize)
        assertTrue(
            containsGetByIdLongForString(useCameraRollCode16, 65540),
            "16-bit overflow must upgrade OP_GET_BY_ID to OP_GET_BY_ID_LONG(65540)",
        )
        validateAllFunctions(doc16)
    }

    @Test
    fun `P1-1 HbcRelocator exceptionHandlerEndMap keeps exclusive handler end before inserted block`() {
        // Function bytecode:
        //  0: LoadConstTrue r0 (2B)    <-- tryStart = 0
        //  2: LoadConstFalse r1 (2B)
        //  4: Ret r0 (2B)              <-- insertOff = 4 == tryEnd (exclusive)
        //  6: Catch r2 (2B)            <-- catchTarget = 6
        //  8: Ret r2 (2B)
        val origCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_TRUE, 0,
            HbcOpcodes.OP_LOAD_CONST_FALSE, 1,
            HbcOpcodes.OP_RET, 0,
            HbcOpcodes.OP_CATCH, 2,
            HbcOpcodes.OP_RET, 2,
        )
        val bundle = buildBundle(
            strings = listOf("tryEndFn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = origCode,
                    frameSize = 12,
                    exceptionHandlers = listOf(Triple(0, 4, 6)),
                ),
            ),
        )
        val doc = HbcDocument.parse(bundle)
        val orig = doc.readFunctionMeta(0)
        val inserted = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_NULL, 3,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 4,
        )
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = 4,
            insertedBlock = inserted,
            label = "tryEndTest",
            redirectTargetsAtInsertOff = false,
        )
        assertEquals(4, outcome.origEndToNewPc.getValue(4), "origEndToNewPc must stay before inserted block")
        assertEquals(8, outcome.origToNewPc.getValue(4), "origToNewPc must land after inserted block")

        HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "tryEndTest",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )

        val reparsed = HbcDocument.parse(doc.toFinalBytes())
        val updated = reparsed.readFunctionMeta(0)
        val handlers = HbcRelocator.readExceptionHandlers(reparsed, updated)
        assertEquals(1, handlers.size)
        val (newStart, newEnd, newTarget) = handlers.single()
        assertEquals(0, newStart)
        assertEquals(4, newEnd, "Exclusive try end must NOT expand over the 4-byte inserted block")
        assertEquals(10, newTarget, "Catch target must shift past the inserted block (6 + 4 = 10)")
        validateAllFunctions(reparsed)
    }

    @Test
    fun `P1-2 relocateSmallFunction with explicitExceptionHandlers emptyList clears flag and zeroes infoOffset`() {
        val origCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_TRUE, 0,
            HbcOpcodes.OP_RET, 0,
            HbcOpcodes.OP_CATCH, 1,
            HbcOpcodes.OP_RET, 1,
        )
        val bundle = buildBundle(
            strings = listOf("fullReplaceFn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = origCode,
                    frameSize = 12,
                    exceptionHandlers = listOf(Triple(0, 4, 4)),
                ),
            ),
        )
        val doc = HbcDocument.parse(bundle)
        val orig = doc.readFunctionMeta(0)
        assertTrue((orig.flags and HbcDocument.FLAG_HAS_EXCEPTION_HANDLER) != 0)
        assertTrue(orig.infoOffset > 0)

        val replacement = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_FALSE, 0, HbcOpcodes.OP_RET, 0)
        HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = replacement,
            newFrameSize = 8,
            newHighestReadCacheIndex = 0,
            siteLabel = "fullReplace",
            explicitExceptionHandlers = emptyList(),
        )

        val reparsed = HbcDocument.parse(doc.toFinalBytes())
        val updated = reparsed.readFunctionMeta(0)
        assertEquals(0, updated.flags and HbcDocument.FLAG_HAS_EXCEPTION_HANDLER)
        assertEquals(0, updated.infoOffset)
        assertTrue(HbcRelocator.readExceptionHandlers(reparsed, updated).isEmpty())
        validateAllFunctions(reparsed)
    }

    @Test
    fun `P1-3 relocateSmallFunction promotes to LargeFuncHeader when frameSize exceeds 127 and round-trips cleanly`() {
        val origCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = buildBundle(
            strings = listOf("wideFrameFn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = origCode,
                    useLargeHeader = false,
                    frameSize = 20,
                ),
            ),
        )
        val doc = HbcDocument.parse(bundle)
        val orig = doc.readFunctionMeta(0)
        assertFalse(orig.overflowed)
        assertEquals(20, orig.frameSize)

        HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = origCode,
            newFrameSize = 140,
            newHighestReadCacheIndex = 2,
            siteLabel = "promoteLarge",
        )

        val finalBytes = doc.toFinalBytes()
        assertValidSha1Footer(finalBytes)
        val reparsed = HbcDocument.parse(finalBytes)
        val updated = reparsed.readFunctionMeta(0)
        assertTrue(updated.overflowed, "frameSize > 127 must auto-promote to LargeFuncHeader (FLAG_OVERFLOWED)")
        assertEquals(140, updated.frameSize)
        assertEquals(2, updated.highestReadCacheIndex)
        assertEquals(0, updated.flags and HbcDocument.FLAG_HAS_DEBUG_INFO)
        validateAllFunctions(reparsed)
    }

    @Test
    fun `P1-4 KeepDeletedLockets standalone requires string and object and guards typeof object before caching`() {
        // Missing "object" must fail cleanly in collectRequiredStrings (proving standalone declaration).
        val missingObjectBundle = buildSyntheticKeepDeletedLocketsBundle(includeStringAndObject = false)
        val err = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(missingObjectBundle, HermesMutation.KeepDeletedLockets())
        }
        assertTrue(
            err.message.orEmpty().contains("object") || err.message.orEmpty().contains("string"),
            "Standalone KeepDeletedLockets must require 'string' and 'object', got: ${err.message}",
        )

        // With "string" & "object" present, standalone KeepDeletedLockets (no other mutations) succeeds!
        val fullBundle = buildSyntheticKeepDeletedLocketsBundle(includeStringAndObject = true)
        val res = HermesPatcher.patch(fullBundle, HermesMutation.KeepDeletedLockets())
        assertValidSha1Footer(res.bytes)
        assertTrue(res.appliedSites.size >= 4, "Expected KeepDeletedLockets sites to apply standalone")

        val doc = HbcDocument.parse(res.bytes)
        val objectStrId = doc.resolveStringIds(setOf("object")).getValue("object")
        val stringStrId = doc.resolveStringIds(setOf("string")).getValue("string")
        // Verify HistoryCell (fn#4) loads both "object" and "string" for non-null object & uid checks.
        val hcMeta = doc.readFunctionMeta(4)
        val hcCode = doc.copySlice(hcMeta.codeOffset, hcMeta.codeSize)
        assertTrue(containsLoadConstString(hcCode, objectStrId), "Expected typeof === 'object' guard in HistoryCell")
        assertTrue(containsLoadConstString(hcCode, stringStrId), "Expected typeof === 'string' guard in HistoryCell")
        validateAllFunctions(doc)
    }

    @Test
    fun `P1-5 relocateSmallFunction unconditionally clears FLAG_HAS_DEBUG_INFO and zeroes infoOffset without handlers`() {
        val origCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_TRUE, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = buildBundle(
            strings = listOf("debugInfoFn"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = origCode,
                    frameSize = 12,
                    flags = 0x05 or HbcDocument.FLAG_HAS_DEBUG_INFO,
                ),
            ),
            includeDebugTrailer = true,
        )
        val doc = HbcDocument.parse(bundle)
        val orig = doc.readFunctionMeta(0)
        assertTrue((orig.flags and HbcDocument.FLAG_HAS_DEBUG_INFO) != 0)

        HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = origCode,
            newFrameSize = 12,
            newHighestReadCacheIndex = 0,
            siteLabel = "clearDebugFlag",
        )

        val reparsed = HbcDocument.parse(doc.toFinalBytes())
        val updated = reparsed.readFunctionMeta(0)
        assertEquals(0, updated.flags and HbcDocument.FLAG_HAS_DEBUG_INFO, "FLAG_HAS_DEBUG_INFO must be cleared")
        assertEquals(0, updated.infoOffset, "infoOffset must be zeroed when no exception table is emitted")
        validateAllFunctions(reparsed)
    }

    @Test
    fun `P1-6 repurposeExclusiveStringInPlace respects maxStringId ceiling`() {
        val strings = MutableList(80) { i ->
            when (i) {
                0 -> "anchorFn"
                10 -> "low_donor_010" // 13 bytes, index <= 50
                70 -> "high_donor_70" // 13 bytes, index > 50
                else -> "pad_$i"
            }
        }
        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0, HbcOpcodes.OP_RET, 0),
                ),
            ),
        )

        // When candidate list puts high_donor_70 first, maxStringId=50 must skip #70 and repurpose #10.
        val doc1 = HbcDocument.parse(bundle)
        doc1.repurposeExclusiveStringInPlace(
            candidates = listOf("high_donor_70", "low_donor_010"),
            targetValue = "Akira Patches",
            requireIdentifier = true,
            maxStringId = 50,
        )
        val reparsed1 = HbcDocument.parse(doc1.toFinalBytes())
        val resolved1 = reparsed1.resolveStringIds(setOf("Akira Patches", "high_donor_70"))
        assertEquals(10, resolved1["Akira Patches"], "Must repurpose index 10 <= maxStringId(50)")
        assertEquals(70, resolved1["high_donor_70"], "Index 70 > maxStringId(50) must stay untouched")

        // When the ONLY candidate exceeds maxStringId, it must throw IllegalArgumentException.
        val doc2 = HbcDocument.parse(bundle)
        assertFailsWith<IllegalArgumentException> {
            doc2.repurposeExclusiveStringInPlace(
                candidates = listOf("high_donor_70"),
                targetValue = "Akira Patches",
                requireIdentifier = true,
                maxStringId = 50,
            )
        }
    }

    @Test
    fun `P1-23 domain rewriters synthetic bundle covers ShowEmailLogin AlwaysShowZoomButton and SpoofZodiacSeason in CI`() {
        val bundledEmailAuthJson = """{"sign_in_auth_type_config": "email_primary_phone_secondary"}"""
        val strings = listOf(
            "androidAuthConfig",
            "android_auth_config",
            bundledEmailAuthJson,
            "Home",
            "CameraZoomOverlay",
            "minZoom",
            "neutralZoom",
            "getStarSignSeason",
            "getMonth",
            "getDate",
            "starSignCaptionImageUrl",
            "iconUrl",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "show_email_login",
            "always_show_zoom_button",
            "spoof_zodiac_season",
            "spoof_zodiac_mmdd",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }
        fun getById(dst: Int, obj: Int, cache: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, dst.toByte(), obj.toByte(), cache.toByte(), sid(s).toByte(), 0,
        )
        fun loadStr(dst: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, dst.toByte(), sid(s).toByte(), 0,
        )

        // fn#0: androidAuthConfig
        val authCode = loadStr(0, "android_auth_config") + byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#1: Home (with CameraZoomOverlay + GetById minZoom/neutralZoom + Less r3, r1, r2)
        val homeCode = loadStr(0, "CameraZoomOverlay") +
            getById(1, 0, 1, "minZoom") +
            getById(2, 0, 2, "neutralZoom") +
            byteArrayOf(
                0x12, 3, 1, 2, // OP_LESS r3, r1, r2
                HbcOpcodes.OP_RET, 3,
            )

        // fn#2: getStarSignSeason (getMonth/getDate/starSignCaptionImageUrl/iconUrl + StoreToEnvironment slot=0)
        val zodiacCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) +
            loadStr(1, "getMonth") +
            loadStr(1, "getDate") +
            loadStr(1, "starSignCaptionImageUrl") +
            loadStr(1, "iconUrl") +
            byteArrayOf(
                HbcOpcodes.OP_LOAD_CONST_INT, 2, 0x91.toByte(), 0x01, 0x00, 0x00, // 401
                HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 0, 2, // env[0] = mmdd
                HbcOpcodes.OP_RET, 2,
            )

        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = sid("androidAuthConfig"), code = authCode, frameSize = 16),
                SyntheticFunction(nameId = sid("Home"), code = homeCode, frameSize = 24),
                SyntheticFunction(nameId = sid("getStarSignSeason"), code = zodiacCode, frameSize = 24),
            ),
            nonIdentifierStrings = setOf(bundledEmailAuthJson),
        )

        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ShowEmailLogin(configKey = "show_email_login"),
                HermesMutation.AlwaysShowZoomButton(configKey = "always_show_zoom_button"),
                HermesMutation.SpoofZodiacSeason(
                    configKey = "spoof_zodiac_season",
                    mmddValueKey = "spoof_zodiac_mmdd",
                ),
            ),
        )
        assertValidSha1Footer(result.bytes)
        assertEquals(3, result.appliedSites.size)
        val reparsed = HbcDocument.parse(result.bytes)
        // AlwaysShowZoomButton must preserve Home's frameSize strictly.
        assertEquals(24, reparsed.readFunctionMeta(1).frameSize)
        validateAllFunctions(reparsed)
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun buildSyntheticVideoUploadBundle(
        allAtIndex: Int?,
        useShortGetForImages: Boolean,
        nonIdentifierAll: Boolean,
    ): ByteArray {
        val coreStrings = listOf(
            "",
            "?anon_0_",
            "Home",
            "useCameraRoll",
            "getFileSize",
            "MediaTypeOptions",
            "Images",
            "mediaTypes",
            "requestMediaLibraryPermissionsAsync",
            "launchImageLibraryAsync",
            "too_large_file_error_message",
            "useCameraRoll - openCameraRoll",
            "MediaTypes",
            "cameraRollImage",
            "type",
            "fileType",
            "uri",
            "onSuccess",
            "reset",
            "current",
            "startLoading",
            "HomeCaptureStage",
            "MEDIA_PROCESSING",
            "onRecordingFinished",
            "generateCroppedVideo",
            "Home-onRecordingFinished",
            "video_recording_error",
            "video",
            "replace",
            "file://",
        )
        val strings = ArrayList<String>(maxOf(coreStrings.size + 2, (allAtIndex ?: 0) + 2))
        strings.addAll(coreStrings)
        if (allAtIndex == null) {
            strings.add("All")
        } else {
            while (strings.size < allAtIndex) {
                strings.add("pad_${strings.size}")
            }
            strings.add("All")
        }

        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }
        fun getById(dst: Int, obj: Int, cache: Int, s: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, dst.toByte(), obj.toByte(), cache.toByte(),
            (sid(s) and 0xff).toByte(), ((sid(s) ushr 8) and 0xff).toByte(),
        )
        fun getByIdShort(dst: Int, obj: Int, cache: Int, s: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, dst.toByte(), obj.toByte(), cache.toByte(), sid(s).toByte(),
        )
        fun putById(obj: Int, v: Int, s: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_PUT_BY_ID, obj.toByte(), v.toByte(), 0,
            (sid(s) and 0xff).toByte(), ((sid(s) ushr 8) and 0xff).toByte(),
        )
        fun putNewOwn(obj: Int, v: Int, s: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, obj.toByte(), v.toByte(),
            (sid(s) and 0xff).toByte(), ((sid(s) ushr 8) and 0xff).toByte(),
        )
        fun loadStr(dst: Int, s: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, dst.toByte(),
            (sid(s) and 0xff).toByte(), ((sid(s) ushr 8) and 0xff).toByte(),
        )

        // fn#0: useCameraRoll initializer ("")
        val useCameraRollCode = loadStr(0, "useCameraRoll") +
            loadStr(1, "getFileSize") +
            byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 2) +
            getById(3, 2, 1, "MediaTypeOptions") +
            (if (useShortGetForImages) getByIdShort(4, 3, 2, "Images") else getById(4, 3, 2, "Images")) +
            putById(2, 4, "mediaTypes") +
            byteArrayOf(HbcOpcodes.OP_RET, 2)

        // fn#1: openCameraRoll generator ("?anon_0_")
        val maxFileBytes = 104_857_600 // 100 MiB
        val openCameraRollCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_NEW_OBJECT, 3, // rPayload = 3
            HbcOpcodes.OP_NEW_OBJECT, 4, // rAsset = 4
            HbcOpcodes.OP_LOAD_CONST_INT, 5,
            (maxFileBytes and 0xff).toByte(),
            ((maxFileBytes ushr 8) and 0xff).toByte(),
            ((maxFileBytes ushr 16) and 0xff).toByte(),
            ((maxFileBytes ushr 24) and 0xff).toByte(),
            HbcOpcodes.OP_JGREATER, 6, 4, 5,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 6,
        ) + loadStr(6, "requestMediaLibraryPermissionsAsync") +
            loadStr(6, "launchImageLibraryAsync") +
            loadStr(6, "too_large_file_error_message") +
            loadStr(6, "useCameraRoll - openCameraRoll") +
            // env[0].MediaTypes.cameraRollImage -> 4 + 6 + 6 = 16 bytes (>= MIN_REPLACEMENT_WINDOW_LEN=14)
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 0, 1) +
            getById(2, 2, 1, "MediaTypes") +
            getById(2, 2, 2, "cameraRollImage") +
            putNewOwn(3, 2, "type") +
            getById(7, 4, 3, "uri") +
            byteArrayOf(HbcOpcodes.OP_RET, 3)

        // fn#2: Home onSuccess closure ("")
        val onSuccessOut = ByteArrayOutputStream()
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_GET_ENVIRONMENT, 5, 0)) // homeEnvReg = 5
        onSuccessOut.write(loadStr(1, ""))
        onSuccessOut.write(loadStr(1, "reset"))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 6)) // undefThisReg = 6
        // captureButtonRef.current?.startLoading()
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 5, 1))
        onSuccessOut.write(getById(1, 1, 1, "current"))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_LOAD_CONST_NULL, 2))
        // JEqual r1, r2 -> skips GetById(6B) + Call1(4B) = 10B; JEqual itself is 4B -> rel = 14
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_JEQUAL, 14, 1, 2))
        onSuccessOut.write(getById(3, 1, 2, "startLoading"))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_CALL1, 3, 3, 1))
        // setCaptureStage(HomeCaptureStage.MEDIA_PROCESSING)
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 5, 2))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_GET_ENVIRONMENT, 3, 1))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 3, 3, 0))
        onSuccessOut.write(getById(3, 3, 3, "HomeCaptureStage"))
        onSuccessOut.write(getById(3, 3, 4, "MEDIA_PROCESSING"))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_CALL2, 0, 2, 6, 3))
        onSuccessOut.write(byteArrayOf(HbcOpcodes.OP_RET, 0))
        val onSuccessCode = onSuccessOut.toByteArray()

        // fn#3: onRecordingFinished generator body (depth >= 3)
        val recGenBody = byteArrayOf(HbcOpcodes.OP_GET_ENVIRONMENT, 0, 3) +
            loadStr(1, "generateCroppedVideo") +
            loadStr(1, "Home-onRecordingFinished") +
            loadStr(1, "video_recording_error") +
            byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#4: onRecordingFinished generator wrapper (creates fn#3)
        val recGenWrapper = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 1, 0, 3, 0,
            HbcOpcodes.OP_RET, 1,
        )

        // fn#5: named "onRecordingFinished" inner closure
        val recNamedClosure = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0, HbcOpcodes.OP_RET, 0)

        // fn#6: onRecordingFinished factory closure (depth >= 2; creates generator fn#4 & named closure fn#5)
        val recFactory = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 2,
            HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE, 1, 0, 4, 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 2, 0, 5, 0,
            HbcOpcodes.OP_RET, 2,
        )

        // fn#7: hop-1 wrapper created by Home (creates fn#6)
        val hop1Wrapper = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 1, 0, 6, 0,
            HbcOpcodes.OP_RET, 1,
        )

        // fn#8: Home (creates fn#2 -> putNewOwn onSuccess, creates hop-1 wrapper fn#7, refs useCameraRoll)
        val homeCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_NEW_OBJECT, 1,
            HbcOpcodes.OP_CREATE_CLOSURE, 2, 0, 2, 0,
        ) + putNewOwn(1, 2, "onSuccess") +
            loadStr(3, "useCameraRoll") +
            byteArrayOf(
                HbcOpcodes.OP_CREATE_CLOSURE, 4, 0, 7, 0,
                HbcOpcodes.OP_RET, 1,
            )

        return buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = useCameraRollCode, frameSize = 16, readCacheCount = 4),
                SyntheticFunction(nameId = sid("?anon_0_"), code = openCameraRollCode, frameSize = 20, readCacheCount = 5),
                SyntheticFunction(nameId = sid(""), code = onSuccessCode, frameSize = 20, readCacheCount = 6),
                SyntheticFunction(nameId = sid("?anon_0_"), code = recGenBody, frameSize = 12),
                SyntheticFunction(nameId = sid(""), code = recGenWrapper, frameSize = 12),
                SyntheticFunction(nameId = sid("onRecordingFinished"), code = recNamedClosure, frameSize = 8),
                SyntheticFunction(nameId = sid(""), code = recFactory, frameSize = 12),
                SyntheticFunction(nameId = sid(""), code = hop1Wrapper, frameSize = 12),
                SyntheticFunction(nameId = sid("Home"), code = homeCode, frameSize = 16),
            ),
            nonIdentifierStrings = if (nonIdentifierAll) setOf("All") else emptySet(),
        )
    }

    private fun buildSyntheticKeepDeletedLocketsBundle(includeStringAndObject: Boolean): ByteArray {
        val strings = mutableListOf(
            "", "?anon_0_", "bow-tie", // 7-byte exclusive donor -> "Deleted"
            "deleteMomentV2", "addDeletedMoments", "setDeletedMoments", "deletedMomentsInitTimestamp",
            "deletedMoments", "unsortedMoments", "filteredAndSorted", "momentsByFriend", "splice",
            "deleted_moment", "deletedMomentUids", "deleteMoment", "canonical_uid", "moments",
            "locket", ":", "VolumeKeyModule", "NativeModules", "__turboModuleProxy", "nativeModuleProxy", "addListener",
            "RNFBConfigModule", "getConstants", "JSON", "parse", "Object", "keys", "length",
            "default", "View", "Text", "jsx", "jsxs", "children", "style", "pointerEvents", "none",
            "position", "absolute", "top", "left", "flexDirection", "row", "alignItems", "center",
            "backgroundColor", "#d32f2f", "opacity", "borderRadius", "paddingHorizontal", "paddingVertical",
            "color", "#FFFFFF", "fontSize", "fontWeight", "700",
            "currentMomentIndex", "shouldVideoPlay", "VideoMoment", "FadeInFastImage",
            "AbusiveContentPreview", "HistoryCellBottomData", "item", "androidVideoPlayerEnabled",
            "capture", "history", "videoPlaybackEnabled",
        )
        if (includeStringAndObject) {
            strings.add("string")
            strings.add("object")
        }
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }
        fun getByIdShort(dst: Int, obj: Int, cache: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, dst.toByte(), obj.toByte(), cache.toByte(), sid(s).toByte(),
        )
        fun putNewOwnShort(obj: Int, v: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, obj.toByte(), v.toByte(), sid(s).toByte(),
        )
        fun loadStr(dst: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, dst.toByte(), sid(s).toByte(), 0,
        )

        // fn#0: deleteMoment generator
        val deleteMomentCode = byteArrayOf(HbcOpcodes.OP_LOAD_PARAM, 2, 1) +
            getByIdShort(9, 2, 1, "canonical_uid") +
            loadStr(1, "deleteMomentV2") +
            loadStr(3, "addDeletedMoments") +
            byteArrayOf(HbcOpcodes.OP_RET, 9)

        // fn#1 & fn#2: setDeletedMoments & addDeletedMoments mutator closures
        val mutatorCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 2,
        ) + getByIdShort(2, 1, 1, "deletedMoments") +
            getByIdShort(3, 1, 2, "unsortedMoments") +
            getByIdShort(3, 1, 3, "filteredAndSorted") +
            getByIdShort(3, 1, 4, "momentsByFriend") +
            getByIdShort(3, 2, 5, "splice") +
            byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0, HbcOpcodes.OP_RET, 0)

        // fn#3: History reducer hosting fn#1 & fn#2
        val reducerCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) +
            loadStr(1, "setDeletedMoments") +
            loadStr(1, "addDeletedMoments") +
            loadStr(1, "deletedMomentsInitTimestamp") +
            byteArrayOf(
                HbcOpcodes.OP_CREATE_CLOSURE, 2, 0, 1, 0,
                HbcOpcodes.OP_CREATE_CLOSURE, 3, 0, 2, 0,
                HbcOpcodes.OP_RET, 3,
            )

        // fn#4: HistoryCell
        val hc = ByteArrayOutputStream()
        hc.write(
            byteArrayOf(
                HbcOpcodes.OP_CREATE_ENVIRONMENT, 26,
                HbcOpcodes.OP_LOAD_PARAM, 1, 1,
                HbcOpcodes.OP_GET_ENVIRONMENT, 27, 0,
            ) + getByIdShort(2, 1, 1, "item") +
                getByIdShort(3, 2, 2, "canonical_uid") +
                byteArrayOf(HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 26, 19, 3) +
                getByIdShort(3, 1, 3, "currentMomentIndex") +
                getByIdShort(4, 1, 4, "shouldVideoPlay") +
                getByIdShort(5, 1, 5, "VideoMoment") +
                getByIdShort(6, 1, 6, "FadeInFastImage") +
                getByIdShort(7, 1, 7, "androidVideoPlayerEnabled") +
                byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 27, 6) +
                getByIdShort(8, 8, 8, "default") +
                getByIdShort(8, 8, 9, "View") +
                byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 27, 7) +
                getByIdShort(8, 8, 10, "jsx") +
                getByIdShort(16, 27, 11, "AbusiveContentPreview") +
                byteArrayOf(
                    HbcOpcodes.OP_NEW_ARRAY, 17, 2, 0,
                    HbcOpcodes.OP_NEW_OBJECT, 18,
                    HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 17, 16, 0,
                    HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 17, 8, 1,
                ) + putNewOwnShort(18, 17, "children") +
                getByIdShort(16, 27, 12, "HistoryCellBottomData") +
                byteArrayOf(HbcOpcodes.OP_RET, 18),
        )

        return buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("bow-tie", "RNFBConfigModule", "deleteMoment", "#d32f2f", "#FFFFFF", "700", "capture", "history"),
            functions = listOf(
                SyntheticFunction(nameId = sid("?anon_0_"), code = deleteMomentCode, frameSize = 20, readCacheCount = 4),
                SyntheticFunction(nameId = sid(""), code = mutatorCode, frameSize = 18, readCacheCount = 6),
                SyntheticFunction(nameId = sid(""), code = mutatorCode, frameSize = 18, readCacheCount = 6),
                SyntheticFunction(nameId = sid(""), code = reducerCode, frameSize = 16, readCacheCount = 2),
                SyntheticFunction(nameId = sid(""), code = hc.toByteArray(), frameSize = 59, readCacheCount = 13),
            ),
        )
    }

    private fun containsGetByIdLongForString(code: ByteArray, targetStringId: Int): Boolean {
        var pos = 0
        while (pos < code.size) {
            val g = HbcDecoder.decodeGetById(code, pos)
            if (g != null && code[pos] == HbcOpcodes.OP_GET_BY_ID_LONG && g.stringId == targetStringId) {
                return true
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    private fun containsLoadConstString(code: ByteArray, targetStringId: Int): Boolean {
        var pos = 0
        while (pos < code.size) {
            if (HbcDecoder.matchLoadConstString(code, pos, targetStringId) != null) {
                return true
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    private fun validateAllFunctions(doc: HbcDocument) {
        for (i in 0 until doc.functionCount) {
            val meta = doc.readFunctionMeta(i)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            HbcValidator.validateFunction(
                doc = doc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, meta),
                highestWriteCacheIndex = meta.highestWriteCacheIndex,
            )
        }
    }

    @Test
    fun `isParamIntact and hookBeforeAllReturns block clobbered p0 return-void hooks`() {
        fun buildFixture(regCount: Int, smali: String): MutableMethod = ImmutableMethod(
            "Ltest/Fixture;",
            "m",
            emptyList<ImmutableMethodParameter>(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(regCount),
        ).toMutable().apply { addInstructions(0, smali) }

        val intact = buildFixture(2, "const/4 v0, 0x1\nreturn-void")
        assertTrue(intact.isParamIntact(0))
        intact.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
            "invoke-static/range {p0 .. p0}, Ltest/Hook;->onDone(Ljava/lang/Object;)V"
        }

        val narrowClobbered = buildFixture(2, "const/4 p0, 0x0\nreturn-void")
        assertFalse(narrowClobbered.isParamIntact(0))
        assertFailsWith<PatchException> {
            narrowClobbered.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
                "invoke-static/range {p0 .. p0}, Ltest/Hook;->onDone(Ljava/lang/Object;)V"
            }
        }
        narrowClobbered.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
            "invoke-static {}, Ltest/Hook;->clear()V"
        }

        val wideClobbered = buildFixture(2, "const-wide/16 v0, 0x1\nreturn-void")
        assertFalse(wideClobbered.isParamIntact(0), "Wide write to v0..v1 must flag clobbered high-half p0")
        assertFailsWith<PatchException> {
            wideClobbered.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
                "invoke-static {p0}, Ltest/Hook;->onDone(Ljava/lang/Object;)V"
            }
        }
    }
}
