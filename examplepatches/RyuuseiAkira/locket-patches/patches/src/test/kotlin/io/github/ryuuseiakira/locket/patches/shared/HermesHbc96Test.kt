// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/HermesHbc96Test.kt
// Kotlin / JUnit 5 test suite for the layered Hermes HBC v96 patching engine

package io.github.ryuuseiakira.locket.patches.shared

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.i32Le
import io.github.ryuuseiakira.locket.patches.shared.hermes.ChatGhostRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CommunityEnhancementsRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.FunctionMeta
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcAssembler
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.MomentSaveShareRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.RNFBConfigGuardRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.RelocationResult
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.UnsendDeleteRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.FeedAndSocialRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.VideoPlaybackRewriter
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HermesHbc96Test {

    @Test
    fun `patches LoadConstString Call2 for boolean zero null undefined and true`() {
        val cases = listOf(
            "fnTrue" to ("android_gold_subscription_override" to HbcOpcodes.OP_LOAD_CONST_TRUE),
            "fnFalse" to ("android_history_ads_enabled" to HbcOpcodes.OP_LOAD_CONST_FALSE),
            "fnZero" to ("sentry_sample_rate" to HbcOpcodes.OP_LOAD_CONST_ZERO),
        )
        val prefix = byteArrayOf(0x29, 0x00, 0x00, 0x51, 0x02, 0x01, 0x00)
        val strings = mutableListOf("getBoolean", "getNumber")
        val functions = mutableListOf<SyntheticFunction>()
        val mutations = mutableListOf<HermesMutation>()

        for ((fnName, pair) in cases) {
            val (keyName, opcode) = pair
            val getter = if (opcode == HbcOpcodes.OP_LOAD_CONST_ZERO) "getNumber" else "getBoolean"
            val getterId = strings.indexOf(getter)
            val fnId = strings.size.also { strings.add(fnName) }
            val keyId = strings.size.also { strings.add(keyName) }
            val seq = byteArrayOf(
                HbcOpcodes.OP_GET_BY_ID, 0x01, 0x02, 0x03, getterId.toByte(), 0x00,
                HbcOpcodes.OP_LOAD_CONST_STRING, 0x00, keyId.toByte(), 0x00,
                HbcOpcodes.OP_CALL2, 0x04, 0x01, 0x02, 0x00,
                HbcOpcodes.OP_RET, 0x04,
            )
            functions.add(SyntheticFunction(nameId = fnId, code = prefix + seq, readCacheCount = 3))
            mutations.add(HermesMutation.RemoteConfigReturnConst(fnName, getter, keyName, opcode))
        }

        val bundle = buildBundle(strings = strings, functions = functions)
        val result = HermesPatcher.patch(bundle, mutations)

        assertEquals(3, result.appliedSites.size)
        for ((index, site) in result.appliedSites.withIndex()) {
            val expectedOp = (mutations[index] as HermesMutation.RemoteConfigReturnConst).returnOpcode
            val actualSlice = result.bytes.copyOfRange(site.patchOffset, site.patchOffset + 5)
            assertTrue(
                byteArrayOf(expectedOp, 0x04, HbcOpcodes.OP_RET, 0x04, HbcOpcodes.OP_UNREACHABLE)
                    .contentEquals(actualSlice),
            )
        }
        assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `patches GetByIdLong and LoadConstStringLongIndex when string indices exceed uint16`() {
        val strings = MutableList(65542) { index ->
            when (index) {
                0 -> "androidGoldSubscriptionOverride"
                65538 -> "getBoolean"
                65539 -> "android_gold_subscription_override"
                else -> "s"
            }
        }
        val getterId = 65538
        val keyId = 65539
        val seq = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_LONG, 0x01, 0x02, 0x00,
            (getterId and 0xff).toByte(),
            ((getterId ushr 8) and 0xff).toByte(),
            ((getterId ushr 16) and 0xff).toByte(),
            ((getterId ushr 24) and 0xff).toByte(),
            HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX, 0x05,
            (keyId and 0xff).toByte(),
            ((keyId ushr 8) and 0xff).toByte(),
            ((keyId ushr 16) and 0xff).toByte(),
            ((keyId ushr 24) and 0xff).toByte(),
            HbcOpcodes.OP_CALL2, 0x00, 0x01, 0x02, 0x05,
            HbcOpcodes.OP_RET, 0x00,
        )
        val bundle = buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = seq)),
            includeStringKindTable = false,
        )

        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.RemoteConfigReturnConst(
                "androidGoldSubscriptionOverride",
                "getBoolean",
                "android_gold_subscription_override",
                HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        val site = result.appliedSites.single()
        assertEquals(0, site.register)
        val actualSlice = result.bytes.copyOfRange(site.patchOffset, site.patchOffset + 5)
        assertTrue(byteArrayOf(0x78, 0x00, 0x5c, 0x00, 0x00).contentEquals(actualSlice))
    }

    @Test
    fun `matches PutNewOwnById accurately and ignores unaligned operand bytes`() {
        val strings = listOf("targetFn", "prop", "trapStr")
        val fakeOperandDouble = byteArrayOf(
            0x70, 0x00,
            HbcOpcodes.OP_GET_BY_ID, 0x00, 0x00, 0x00, 0x02, 0x00, 0x00, 0x00,
        )
        val decoyCode = fakeOperandDouble + byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x00, HbcOpcodes.OP_RET, 0x00)
        val realCode = byteArrayOf(
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 0x01, 0x02, 0x02, 0x00,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )

        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = decoyCode),
                SyntheticFunction(nameId = 0, code = realCode),
            ),
        )
        val res = HermesPatcher.patch(
            bundle,
            HermesMutation.FunctionEarlyReturn(
                functionName = "targetFn",
                replacement = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00, HbcOpcodes.OP_RET, 0x00),
                requiredStrings = listOf("trapStr"),
            ),
        )
        assertEquals(1, res.appliedSites.single().functionIndex)
        assertValidSha1Footer(res.bytes)
    }

    @Test
    fun `patches function resolved via LargeFuncHeader overflow entry`() {
        val seq = byteArrayOf(
            0x37, 0x02, 0x03, 0x01, 0x01, 0x00,
            0x73, 0x04, 0x02, 0x00,
            0x53, 0x07, 0x02, 0x03, 0x04,
            0x5c, 0x07,
        )
        val bundle = buildBundle(
            strings = listOf("androidGoldSubscriptionOverride", "getBoolean", "android_gold_subscription_override"),
            functions = listOf(SyntheticFunction(nameId = 0, code = seq, useLargeHeader = true, readCacheCount = 1)),
        )

        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.RemoteConfigReturnConst(
                "androidGoldSubscriptionOverride",
                "getBoolean",
                "android_gold_subscription_override",
                HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        val site = result.appliedSites.single()
        assertEquals(7, site.register)
        val actualSlice = result.bytes.copyOfRange(site.patchOffset, site.patchOffset + 5)
        assertTrue(byteArrayOf(0x78, 0x07, 0x5c, 0x07, 0x00).contentEquals(actualSlice))
    }

    @Test
    fun `patches synchronous helper early return and async JmpTrue and JmpTrueLong generators`() {
        val strings = listOf("?anon_0_", "initAppsFlyer", "appsFlyer", "forceUpgrade", "getNumSentLockets")
        val syncCode = byteArrayOf(
            0x37, 0x01, 0x02, 0x00, 0x02, 0x00,
            0x76, 0x00, 0x5c, 0x00,
        )
        val shortGenCode = byteArrayOf(
            HbcOpcodes.OP_START_GENERATOR,
            HbcOpcodes.OP_RESUME_GENERATOR, 0x00, 0x01,
            HbcOpcodes.OP_JMP_TRUE, 0x08, 0x01,
            0x73, 0x02, 0x04, 0x00,
            HbcOpcodes.OP_COMPLETE_GENERATOR, 0x5c, 0x00,
        )
        val longGenCode = byteArrayOf(
            HbcOpcodes.OP_START_GENERATOR,
            HbcOpcodes.OP_RESUME_GENERATOR, 0x00, 0x01,
            HbcOpcodes.OP_JMP_TRUE_LONG, 0x0b, 0x00, 0x00, 0x00, 0x01,
            0x73, 0x02, 0x03, 0x00,
            HbcOpcodes.OP_COMPLETE_GENERATOR, 0x5c, 0x00,
        )

        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 1, code = syncCode),
                SyntheticFunction(nameId = 0, code = shortGenCode),
                SyntheticFunction(nameId = 0, code = longGenCode),
            ),
        )

        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.FunctionEarlyReturn(
                    functionName = "initAppsFlyer",
                    replacement = byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 0x00, HbcOpcodes.OP_RET, 0x00),
                    requiredStrings = listOf("appsFlyer"),
                ),
                HermesMutation.GeneratorEarlyReturn(
                    functionName = "?anon_0_",
                    requiredStrings = listOf("getNumSentLockets"),
                    returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                ),
                HermesMutation.GeneratorEarlyReturn(
                    functionName = "?anon_0_",
                    requiredStrings = listOf("forceUpgrade"),
                    returnOpcode = HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
                ),
            ),
        )

        assertEquals(3, result.appliedSites.size)
        val s1 = result.appliedSites[1]
        assertEquals(1, s1.functionIndex)
        assertTrue(
            byteArrayOf(HbcOpcodes.OP_LOAD_CONST_FALSE, 0x01, HbcOpcodes.OP_COMPLETE_GENERATOR, HbcOpcodes.OP_RET, 0x01)
                .contentEquals(result.bytes.copyOfRange(s1.patchOffset, s1.patchOffset + 5)),
        )
        val s2 = result.appliedSites[2]
        assertEquals(2, s2.functionIndex)
        assertTrue(
            byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x01, HbcOpcodes.OP_COMPLETE_GENERATOR, HbcOpcodes.OP_RET, 0x01)
                .contentEquals(result.bytes.copyOfRange(s2.patchOffset, s2.patchOffset + 5)),
        )
        assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `patches ForceEntryJumpTrue for short JmpTrue and long JmpTrueLong and validates operands`() {
        val strings = listOf("shortInit", "longInit", "badInit", "integrations", "SENTRY_DEFAULT_SAMPLE_RATE")
        val shortFn = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0x00, 0x01,
            HbcOpcodes.OP_JMP_TRUE, 0x07, 0x00,
            HbcOpcodes.OP_NEW_OBJECT, 0x00,
            HbcOpcodes.OP_RET, 0x00,
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x01, 0x03, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val longFn = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0x02, 0x01,
            HbcOpcodes.OP_JMP_TRUE_LONG, 0x0a, 0x00, 0x00, 0x00, 0x02,
            HbcOpcodes.OP_NEW_OBJECT, 0x02,
            HbcOpcodes.OP_RET, 0x02,
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x00, 0x04, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val badFn = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00,
            HbcOpcodes.OP_JMP_TRUE, 0x05, 0x00,
            HbcOpcodes.OP_RET, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )

        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = shortFn),
                SyntheticFunction(nameId = 1, code = longFn),
                SyntheticFunction(nameId = 2, code = badFn),
            ),
        )

        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ForceEntryJumpTrue("shortInit", listOf("integrations")),
                HermesMutation.ForceEntryJumpTrue("longInit", listOf("SENTRY_DEFAULT_SAMPLE_RATE")),
            ),
        )
        assertEquals(2, result.appliedSites.size)
        assertTrue(
            byteArrayOf(HbcOpcodes.OP_JMP, 0x07, HbcOpcodes.OP_UNREACHABLE)
                .contentEquals(result.bytes.copyOfRange(result.appliedSites[0].patchOffset, result.appliedSites[0].patchOffset + 3)),
        )
        assertTrue(
            byteArrayOf(HbcOpcodes.OP_JMP_LONG, 0x0a, 0x00, 0x00, 0x00, HbcOpcodes.OP_UNREACHABLE)
                .contentEquals(result.bytes.copyOfRange(result.appliedSites[1].patchOffset, result.appliedSites[1].patchOffset + 6)),
        )
        assertValidSha1Footer(result.bytes)

        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(bundle, HermesMutation.ForceEntryJumpTrue("badInit"))
        }
    }

    @Test
    fun `patchTagged aggregates every failing mutation and attributes missing strings to owning patches`() {
        val badFn = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00,
            HbcOpcodes.OP_JMP_TRUE, 0x05, 0x00,
            HbcOpcodes.OP_RET, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val bundle = buildBundle(
            strings = listOf("badA", "badB"),
            functions = listOf(
                SyntheticFunction(nameId = 0, code = badFn),
                SyntheticFunction(nameId = 1, code = badFn),
            ),
        )

        // Apply-phase failures from two patches are reported together instead of stopping at the first.
        val applyError = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                bundle,
                listOf(
                    TaggedMutation("PatchA", HermesMutation.ForceEntryJumpTrue("badA")),
                    TaggedMutation("PatchB", HermesMutation.ForceEntryJumpTrue("badB")),
                ),
            )
        }
        val applyMessage = applyError.message.orEmpty()
        assertTrue(applyMessage.startsWith("2 Hermes bundle mutations failed across 2 patch(es): PatchA, PatchB."), applyMessage)
        assertTrue(applyMessage.contains("\n- [PatchA] ForceEntryJumpTrue(badA): "), applyMessage)
        assertTrue(applyMessage.contains("\n- [PatchB] ForceEntryJumpTrue(badB): "), applyMessage)
        assertEquals(1, applyError.suppressed.size)

        // Missing strings are attributed to the patch that needs them; a single failure keeps the legacy format.
        val missingError = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                bundle,
                listOf(TaggedMutation("PatchC", HermesMutation.ForceEntryJumpTrue("absentFn", listOf("absentKey")))),
            )
        }
        assertEquals(
            "[PatchC] ForceEntryJumpTrue(absentFn): Target Hermes bundle is missing required string(s): absentFn, absentKey.",
            missingError.message,
        )
    }

    @Test
    fun `rejects unsupported Hermes bytecode version and corrupted SHA-1 footer`() {
        val seq = byteArrayOf(
            0x37, 0x01, 0x02, 0x00, 0x01, 0x00,
            0x73, 0x00, 0x02, 0x00,
            0x53, 0x00, 0x01, 0x02, 0x00,
            0x5c, 0x00,
        )
        val target = HermesMutation.RemoteConfigReturnConst(
            "androidGoldSubscriptionOverride",
            "getBoolean",
            "android_gold_subscription_override",
            HbcOpcodes.OP_LOAD_CONST_TRUE,
        )

        val wrongVersionBundle = buildBundle(
            version = 95,
            strings = listOf("androidGoldSubscriptionOverride", "getBoolean", "android_gold_subscription_override"),
            functions = listOf(SyntheticFunction(nameId = 0, code = seq)),
        )
        assertFailsWith<IllegalArgumentException> { HermesPatcher.patch(wrongVersionBundle, target) }

        val corruptedFooterBundle = buildBundle(
            strings = listOf("androidGoldSubscriptionOverride", "getBoolean", "android_gold_subscription_override"),
            functions = listOf(SyntheticFunction(nameId = 0, code = seq)),
        )
        corruptedFooterBundle[corruptedFooterBundle.lastIndex] =
            (corruptedFooterBundle[corruptedFooterBundle.lastIndex].toInt() xor 0xff).toByte()
        assertFailsWith<IllegalArgumentException> { HermesPatcher.patch(corruptedFooterBundle, target) }
    }

    @Test
    fun `rejects bundle missing target function or containing ambiguous call sites`() {
        val seq = byteArrayOf(
            0x37, 0x01, 0x02, 0x00, 0x01, 0x00,
            0x73, 0x00, 0x02, 0x00,
            0x53, 0x00, 0x01, 0x02, 0x00,
            0x5c, 0x00,
        )
        val target = HermesMutation.RemoteConfigReturnConst(
            "androidGoldSubscriptionOverride",
            "getBoolean",
            "android_gold_subscription_override",
            HbcOpcodes.OP_LOAD_CONST_TRUE,
        )

        val missingFnBundle = buildBundle(
            strings = listOf("androidGoldSubscriptionOverride", "getBoolean", "android_gold_subscription_override", "other"),
            functions = listOf(SyntheticFunction(nameId = 3, code = seq)),
        )
        assertFailsWith<IllegalArgumentException> { HermesPatcher.patch(missingFnBundle, target) }

        val duplicateCallBundle = buildBundle(
            strings = listOf("androidGoldSubscriptionOverride", "getBoolean", "android_gold_subscription_override"),
            functions = listOf(SyntheticFunction(nameId = 0, code = seq + seq)),
        )
        assertFailsWith<IllegalArgumentException> { HermesPatcher.patch(duplicateCallBundle, target) }
    }

    @Test
    fun `hermesIdentifierHash matches HBC v96 identifier table hashes`() {
        assertEquals(0x7ed1937f, HermesPatcher.hermesIdentifierHash("constructor"))
        assertEquals(0x0001d735, HermesPatcher.hermesIdentifierHash("t"))
        assertEquals(0x00018a52, HermesPatcher.hermesIdentifierHash("c"))
        assertEquals(0xcc9ef5af.toInt(), HermesPatcher.hermesIdentifierHash("useAnimatedStyle"))
    }

    @Test
    fun `GuardWithRNFBConfig handles non-identifier keys, exception tables, and stack-top frames`() {
        val strings = listOf(
            "isApiLevelInRange",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "take_photo_api_levels",
        )
        val nonIdents = setOf("RNFBConfigModule", "take_photo_api_levels")
        val origBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = nonIdents,
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = origBody,
                    frameSize = 2,
                    exceptionHandlers = listOf(Triple(0, 2, 2)),
                ),
            ),
        )
        val res = HermesPatcher.patch(
            bundle,
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isApiLevelInRange",
                configKey = "take_photo_api_levels",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
        assertValidSha1Footer(res.bytes)
        val site = res.appliedSites.single()
        assertEquals(11, site.register) // bumped 2 -> 11 (r0..r2 + 8 Call2 outgoing slots)

        // Verify exception handler table was relocated and shifted by exact prefixLen.
        val doc = HbcDocument.parse(res.bytes)
        val updated = doc.readFunctionMeta(0)
        assertTrue(updated.infoOffset > bundle.size - HbcDocument.SHA1_SIZE)
        assertEquals(1, i32Le(res.bytes, updated.infoOffset))
        val shiftedStart = i32Le(res.bytes, updated.infoOffset + 4)
        val shiftedEnd = i32Le(res.bytes, updated.infoOffset + 8)
        assertTrue(shiftedStart > 0)
        assertEquals(shiftedStart + 2, shiftedEnd)

        // Stack-top Construct preserves exact frameSize when orig.frameSize >= 11.
        // Initialize both stack-top arg slots r3 (frameSize - 8) and r4 (frameSize - 7 = implicit `this`)
        // before OP_CONSTRUCT (as real Hermes bytecode does) so the prologue's Call2 outgoing window [3, 11)
        // does not clobber a live register.
        val constructBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x03,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x04,
            HbcOpcodes.OP_CONSTRUCT, 0x00, 0x00, 0x02,
            HbcOpcodes.OP_RET, 0x00,
        )
        val constructBundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = nonIdents,
            functions = listOf(SyntheticFunction(nameId = 0, code = constructBody, frameSize = 11)),
        )
        val constructRes = HermesPatcher.patch(
            constructBundle,
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isApiLevelInRange",
                configKey = "take_photo_api_levels",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
        assertValidSha1Footer(constructRes.bytes)
        assertEquals(11, constructRes.appliedSites.single().register)
    }

    @Test
    fun `ForceSelfGoldBadge and ForceGoldAvatarRing pass full VM validation with non-identifier keys`() {
        val strings = listOf(
            "",
            "currentUser",
            "mutateUser",
            "updateCurrentUser",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "gold_badge_enabled",
            "Object",
            "assign",
            "badge",
            "locket_gold",
            "getDynamicStyles",
            "OUTER_CIRCLE_SIZE_VARIANTS",
            "withBorderInGold",
            "DEFAULT_BORDER_COLOR",
            "YELLOW",
        )
        val nonIdents = setOf("RNFBConfigModule", "gold_badge_enabled")

        val memoBody = byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 0x00,
            HbcOpcodes.OP_LOAD_CONST_NULL, 0x01,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x00, 0x01, 0x01,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x00, 0x01, 0x02,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x00, 0x01, 0x03,
            HbcOpcodes.OP_RET, 0x00,
        )
        // getDynamicStyles with CallBuiltin (frameSize=19) and JmpTrue -> YELLOW branch
        val stylesBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x00, 14, 0, // OUTER_CIRCLE_SIZE_VARIANTS
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x01, 15, 0, // withBorderInGold
            HbcOpcodes.OP_JMP_TRUE, 9, 1,                 // +8 -> +17 (YELLOW)
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x02, 16, 0, // +11 DEFAULT_BORDER_COLOR
            HbcOpcodes.OP_JMP, 6,                         // +15 -> +21
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x02, 17, 0, // +17 YELLOW
            HbcOpcodes.OP_CALL_BUILTIN, 0x00, 0x00, 0x01, // +21 stack-top CallBuiltin
            HbcOpcodes.OP_RET, 0x02,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = nonIdents,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = memoBody, frameSize = 3),
                SyntheticFunction(nameId = 13, code = stylesBody, frameSize = 19),
            ),
        )
        val res = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ForceSelfGoldBadge(configKey = "gold_badge_enabled"),
                HermesMutation.ForceGoldAvatarRing(configKey = "withBorderInGold"),
            ),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(2, res.appliedSites.size)
        assertEquals(15, res.appliedSites[0].register) // r0..r5 + 9 Call3 outgoing slots
        assertEquals(19, res.appliedSites[1].register) // preserved exact frameSize on CallBuiltin fn
    }

    @Test
    fun `FixHistoryReactionPayload repurposes exclusive identifier and rewrites payload`() {
        val strings = listOf(
            "?anon_0_",
            "",
            "owner_uid",
            "reaction",
            "intensity",
            "reactToMoment",
            "holly-berry",
        )
        val genCode = byteArrayOf(
            HbcOpcodes.OP_START_GENERATOR,
            HbcOpcodes.OP_RESUME_GENERATOR, 0x00, 0x01,
            HbcOpcodes.OP_JMP_TRUE, 0x04, 0x01,
            HbcOpcodes.OP_LOAD_CONST_STRING, 0x04, 0x05, 0x00, // reactToMoment
            HbcOpcodes.OP_LOAD_PARAM, 0x03, 0x03,              // intensity param
            HbcOpcodes.OP_NEW_OBJECT, 0x02,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x02, 0x00, 0x02, // owner_uid
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x02, 0x01, 0x03, // reaction
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0x02, 0x03, 0x04, // intensity
            HbcOpcodes.OP_COMPLETE_GENERATOR,
            HbcOpcodes.OP_RET, 0x02,
        )
        val bundle = buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = genCode, frameSize = 8)),
        )
        val res = HermesPatcher.patch(bundle, HermesMutation.FixHistoryReactionPayload())
        assertValidSha1Footer(res.bytes)
        assertTrue(String(res.bytes, StandardCharsets.ISO_8859_1).contains("from_memory"))
        val site = res.appliedSites.single()
        assertEquals(HbcOpcodes.OP_LOAD_CONST_TRUE, res.bytes[site.patchOffset])
    }

    @Test
    fun `HbcValidator rejects non-identifier GetById, undersized Call3 frames, and unaligned jumps`() {
        val bundle = buildBundle(
            strings = listOf("identKey", "stringOnlyKey"),
            nonIdentifierStrings = setOf("stringOnlyKey"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)

        // 1. Non-identifier GetById must fail closed.
        val badGetById = byteArrayOf(HbcOpcodes.OP_GET_BY_ID_SHORT, 0, 0, 0, 1, HbcOpcodes.OP_RET, 0)
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, badGetById, frameSize = 4, highestReadCacheIndex = 1)
        }

        // 2. Call3 using r4 in frameSize=12 (safe local limit = 12 - 9 = 3) must fail closed.
        val badCall3Frame = byteArrayOf(HbcOpcodes.OP_CALL3, 4, 2, 1, 3, 4, HbcOpcodes.OP_RET, 4)
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, badCall3Frame, frameSize = 12, highestReadCacheIndex = 0)
        }

        // 3. Unaligned jump landing in the middle of a multi-byte instruction must fail closed.
        val badJump = byteArrayOf(HbcOpcodes.OP_JMP, 3, HbcOpcodes.OP_LOAD_CONST_STRING, 0, 0, 0, HbcOpcodes.OP_RET, 0)
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, badJump, frameSize = 4, highestReadCacheIndex = 0)
        }

        // 4. Exception handler targeting a mid-instruction byte must fail closed.
        val validCode = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_STRING, 0, 0, 0, HbcOpcodes.OP_RET, 0)
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(
                doc = doc,
                code = validCode,
                frameSize = 4,
                highestReadCacheIndex = 0,
                exceptionHandlers = listOf(Triple(0, 4, 2)), // +2 is mid-instruction!
            )
        }

        // 5. HbcAssembler rejects unbound labels on finish() and negative Reg8 indices on emit.
        assertFailsWith<IllegalArgumentException> {
            val asm = HbcAssembler(doc)
            val unbound = asm.createLabel("dangling")
            asm.jmp(unbound)
            asm.finish()
        }
        assertFailsWith<IllegalArgumentException> {
            HbcAssembler(doc).ret(-1)
        }
    }

    @Test
    fun `insertAndAdjustJumpsWithMap tracks exact PCs when pre-insert short jumps widen`() {
        // +0: Jmp +4 (short, crosses insertOff=2 -> widens by +3B to JmpLong!)
        // +2: LoadConstUndefined r0 (insertOff = 2)
        // +4: Ret r0
        val orig = byteArrayOf(
            HbcOpcodes.OP_JMP, 4,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val filler = ByteArray(140) { HbcOpcodes.OP_ASYNC_BREAK_CHECK }
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(orig, insertOff = 2, insertedBlock = filler, label = "mapTest")

        // Jmp widened 2B -> 5B, so filler was actually inserted at +5 (not +2),
        // orig +2 shifted to 5 + 140 = 145, and orig +4 shifted to 147.
        assertEquals(5, outcome.insertedAtPc)
        assertEquals(145, outcome.origToNewPc[2])
        assertEquals(147, outcome.origToNewPc[4])
    }

    @Test
    fun `insertAndAdjustJumps automatically widens overflowing short Addr8 jumps to long Addr32`() {
        // Jmp +4 (short) -> LoadConstUndefined r0 (2B) -> Ret r0 (2B)
        val orig = byteArrayOf(
            HbcOpcodes.OP_JMP, 4,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        // Insert 140 bytes between Jmp (+0) and Ret (+4), overflowing signed 8-bit max (+127).
        val filler = ByteArray(140) { HbcOpcodes.OP_ASYNC_BREAK_CHECK }
        val patched = HbcRelocator.insertAndAdjustJumps(orig, insertOff = 2, insertedBlock = filler, label = "widenTest")

        assertEquals(HbcOpcodes.OP_JMP_LONG, patched[0])
        // New target PC for Ret: 5 (widened JmpLong) + 140 (filler) + 2 (LoadConstUndefined) = 147
        assertEquals(147, i32Le(patched, 1))
        assertEquals(HbcOpcodes.OP_RET, patched[147])
    }

    @Test
    fun `LocketBundleSession queues and drains tagged mutations deterministically`() {
        LocketBundleSession.reset()
        assertEquals(0, LocketBundleSession.pendingCount())
        queueBundleMutations(
            "TestPatch",
            HermesMutation.ForceGoldAvatarRing("withBorderInGold"),
            HermesMutation.ForceSelfGoldBadge("gold_badge_enabled"),
        )
        assertEquals(2, LocketBundleSession.pendingCount())
        val drained = LocketBundleSession.drain()
        assertEquals(2, drained.size)
        assertEquals("TestPatch", drained[0].ownerPatch)
        assertEquals(0, LocketBundleSession.pendingCount())
    }

    @Test
    fun `applies all real Locket mutations sequentially when bundle path is supplied`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val expectedSha256 = System.getenv("LOCKET_EXPECTED_SHA256")

        val gold = HermesPatcher.patch(
            rawBundle,
            HermesMutation.RemoteConfigReturnConst(
                "androidGoldSubscriptionOverride",
                "getBoolean",
                "android_gold_subscription_override",
                HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
        assertValidSha1Footer(gold.bytes)

        if (!expectedSha256.isNullOrBlank()) {
            val actualSha256 = MessageDigest.getInstance("SHA-256")
                .digest(gold.bytes)
                .joinToString("") { "%02x".format(it) }
            assertEquals(expectedSha256.lowercase(), actualSha256)
        }

        val earlyReturnUndefined = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0x00, HbcOpcodes.OP_RET, 0x00)
        val productionMutations = listOf(
            // Settings menu
            HermesMutation.RemoteConfigReturnConst("betaFeaturesEnabled", "getBoolean", "beta_features_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.InjectSettingsRowInAccountManagementSheet(),
            // Unlock Gold
            HermesMutation.GuardWithRNFBConfig("androidGoldSubscriptionOverride", "android_gold_subscription_override", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("GoldSubscriptionWatcher", "android_gold_subscription_override", HbcOpcodes.OP_LOAD_CONST_NULL),
            HermesMutation.GuardWithRNFBConfig("androidYearOfTheHorseIconEnabled", "android_gold_subscription_override", HbcOpcodes.OP_LOAD_CONST_TRUE),
            // Gold ring & self-only badge
            HermesMutation.ForceGoldAvatarRing("withBorderInGold"),
            HermesMutation.ForceSelfGoldBadge("gold_badge_enabled"),
            // Unified Ghost mode (Moments + Chat + React-without-viewing)
            HermesMutation.GhostMomentManualView("android_mark_moment_as_viewed"),
            HermesMutation.GhostReactWithoutViewing("android_mark_moment_as_viewed", "reactToMoment"),
            HermesMutation.GuardWithRNFBConfig("androidBackgroundBlurEnabled", "android_background_blur_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidHapticsEnabled", "android_haptics_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("isApiLevelInRange", "take_photo_api_levels", HbcOpcodes.OP_LOAD_CONST_FALSE),
            // Ads
            HermesMutation.GuardWithRNFBConfig("androidHistoryAdsEnabled", "android_history_ads_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidHistoryAdsReportingEnabled", "android_history_ads_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("isUserEligibleForAds", "android_history_ads_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE, listOf("historyAdsEarliestLegalNoticeDate")),
            // Hide upsells
            HermesMutation.GuardWithRNFBConfig("androidSubscribeGoldButtonEnabled", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("getFeatureDiscoveryPopupConfig", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_LOAD_CONST_NULL, listOf("feature_discovery_popup_config")),
            HermesMutation.GuardWithRNFBConfig("settingsUpsellFeatures", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_NEW_OBJECT, listOf("android_upsell_features")),
            HermesMutation.GuardWithRNFBConfig("rewardedReferralsConfig", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_LOAD_CONST_NULL, listOf("rewarded_referrals_popup_config")),
            HermesMutation.GuardWithRNFBConfig("linkReferralsEnabled", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE, listOf("rewardedReferralsConfig", "gold")),
            HermesMutation.GuardWithRNFBConfig("isEligibleForRewardedReferralsPopup", "android_subscribe_gold_button_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE, listOf("linkReferralsEnabled", "isPaidGoldSubscriber")),
            // Bypass forced updates
            HermesMutation.GeneratorEarlyReturn("?anon_0_", listOf("forceUpgradeVersionPattern", "recommendUpgradeVersionPattern"), HbcOpcodes.OP_LOAD_CONST_UNDEFINED),
            HermesMutation.GeneratorEarlyReturn("?anon_0_", listOf("currentUser", "getNumSentLockets"), HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GeneratorEarlyReturn("?anon_0_", listOf("logPromptedForStoreReview", "requestReview"), HbcOpcodes.OP_LOAD_CONST_UNDEFINED),
            // Disable tracking
            HermesMutation.RemoteConfigReturnConst("androidReadopsAmplitudeLogging", "getBoolean", "android_readops_amplitude_logging", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.RemoteConfigReturnConst("androidSendDebugInfo", "getBoolean", "android_send_debug_info", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.RemoteConfigReturnConst("sentryPerformanceTracking", "getBoolean", "sentry_performance_tracking", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.RemoteConfigReturnConst("sentrySessionTracking", "getBoolean", "sentry_session_tracking", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.RemoteConfigReturnConst("sentryTombstone", "getBoolean", "sentry_tombstone", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.RemoteConfigReturnConst("sentrySampleRate", "getNumber", "sentry_sample_rate", HbcOpcodes.OP_LOAD_CONST_ZERO),
            HermesMutation.RemoteConfigReturnConst("sentryTracesSampleRate", "getNumber", "sentry_trace_sample_rate", HbcOpcodes.OP_LOAD_CONST_ZERO),
            HermesMutation.RemoteConfigReturnConst("sentryProfilesSampleRate", "getNumber", "sentry_profiles_sample_rate", HbcOpcodes.OP_LOAD_CONST_ZERO),
            HermesMutation.ForceEntryJumpTrue("getSentryInitConfig", listOf("SENTRY_DEFAULT_SAMPLE_RATE", "integrations")),
            HermesMutation.FunctionEarlyReturn("identifySentryUser", earlyReturnUndefined, listOf("setUser", "id")),
            HermesMutation.FunctionEarlyReturn("initAppsFlyer", earlyReturnUndefined, listOf("appsFlyer", "initSdk")),
            HermesMutation.FunctionEarlyReturn("logAppsFlyerEvent", earlyReturnUndefined, listOf("logEvent")),
            HermesMutation.FunctionEarlyReturn("logEventToAppsFlyer", earlyReturnUndefined, listOf("logAppsFlyerEvent")),
            HermesMutation.FunctionEarlyReturn("enableAdServicesAttributionTokenCollection", earlyReturnUndefined),
            HermesMutation.FunctionEarlyReturn("initAmplitudeFlags", earlyReturnUndefined, listOf("Identify", "identify")),
            HermesMutation.FunctionEarlyReturn("logEventToAmplitudeIfEnabled", earlyReturnUndefined, listOf("isAmplitudeEventRemotelyEnabled", "logEvent")),
            HermesMutation.FunctionEarlyReturn("setAnalyticsUserId", earlyReturnUndefined, listOf("setUserId", "user_uid")),
            HermesMutation.FunctionEarlyReturn("logEventToFirebase", earlyReturnUndefined, listOf("logEvent", "Failed to log event \"")),
            HermesMutation.FunctionEarlyReturn("trackEvent", earlyReturnUndefined, listOf("Skipping event tracking, the EventsTracker is silent", "eventsQueue")),
            HermesMutation.FunctionEarlyReturn("setNativeTelemetryEnabled", earlyReturnUndefined, listOf("CameraDebug", "setTelemetryEnabled")),
            // History reactions + camera roll video upload + default back camera (runtime-guarded)
            HermesMutation.FixHistoryReactionPayload(),
            HermesMutation.EnableCameraRollVideoUpload(maxSizeValueKey = "maxSize"),
            HermesMutation.GuardInitialCameraFacing("cameraPosition"),
            // Wave-3 camera enhancements (captureMethod bypass, async capture overrides, snapshot fallback catch filter)
            HermesMutation.BypassCaptureMethodTakePhoto("take_photo_api_levels"),
            HermesMutation.ReturnTrueFromAsyncCaptureOverrides,
            HermesMutation.FilterSnapshotFallbackCatch("Camera is not ready for a snapshot"),
            // 7 next-wave patches (High-quality media, Overlays, Save moments, Chat ghost, Screenshot privacy, Captions, Unmirror)
            HermesMutation.GuardDoubleWithRNFBConfig("androidUploadThumbnailImageQuality", "android_use_thumbnails_in_timeline", 0.92, valueKey = "android_upload_thumbnail_image_quality"),
            HermesMutation.GuardIntWithRNFBConfig("androidUploadThumbnailImageSize", "android_use_thumbnails_in_timeline", 1440, valueKey = "android_upload_thumbnail_image_size"),
            HermesMutation.GuardWithRNFBConfig("androidUseThumbnailsInTimeline", "android_use_thumbnails_in_timeline", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.UpgradeCameraQualityAndVideoConfig("android_use_thumbnails_in_timeline", 1080, 15_000),
            HermesMutation.GuardWithRNFBConfig("androidMusicCaptionSendEnabled", "android_overlay_items_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.UnlockAllCaptionOverlays("android_overlay_items_enabled"),
            HermesMutation.UnlockMomentSavingAndSharing("android_history_share_config"),
            HermesMutation.GuardChatReadReceipts("read_receipts"),
            HermesMutation.GuardWithRNFBConfig("androidUnsendMessageEnabled", "android_unsend_message_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.UnlockUnsendAndDelete("android_unsend_message_enabled", skipConfirmation = false),
            HermesMutation.GuardWithRNFBConfig("captureScreenshot", "captureScreenshot", HbcOpcodes.OP_LOAD_CONST_NULL),
            HermesMutation.UnlockUnlimitedCaptions("MULTILINE_MAX_CHARS", 12, 1000, 240, uncapHistoryLines = true),
            HermesMutation.UnmirrorFrontCameraSelfie("is_mirrored"),
            // Wave-2 patches (QR code & scanner, Catch Up deck, Custom quick reactions, Account export & copy link)
            HermesMutation.UnlockQrCode("android_qr_code_config"),
            HermesMutation.GuardWithRNFBConfig("androidQrCodeDiscoveryTooltipsEnabled", "android_qr_code_config", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidCatchUpEnabled", "android_catch_up_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidCatchUpSkeletonDismissEnabled", "android_catch_up_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.UnlockCatchUpPreview("android_catch_up_enabled"),
            HermesMutation.GuardWithRNFBConfig("isCatchUpAlwaysOpenDebugActive", "android_catch_up_debug_always_open", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.CustomQuickReactions(
                configKey = "quick_reaction_params",
                emojiCodePoints = FeedAndSocialRewriter.parseEmojiCodePoints("❤️ 🔥 😂 😭 💀"),
                pinOrder = true,
            ),
            HermesMutation.GuardWithRNFBConfig("androidUserDataExportEnabled", "android_user_data_export_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidCopyLinkEnabled", "android_user_data_export_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            // Wave-4 Phase 1 patches (Zoom tap stops, Exact timestamps)
            HermesMutation.ZoomTapStops("neutralZoom", defaultStops = listOf(0.5, 1.0, 2.0, 3.0)),
            HermesMutation.ExactTimestamps("createdAtString", use24Hour = false, alwaysShowInChat = false),
            // Wave-4 Phase 2 patches (Anti-unsend, Copy text, Full-res avatar save, Volume zoom & timer)
            HermesMutation.AntiUnsend("deletedMessageUids", showBadge = true),
            HermesMutation.CopyText("getBodyText"),
            HermesMutation.FullResAvatarSave,
            HermesMutation.VolumeZoomAndTimer(defaultStops = listOf(0.5, 1.0, 2.0, 3.0)),
            HermesMutation.ViewfinderDrawerStageSync,
            // Wave-4 Phase 3 patches (Streak & nudge silencer)
            HermesMutation.StreakNudgeSilencer("streak_count", hideStreakCountersDefault = false),
            // Wave-5 Stage 1 patches (CommandChannel, AppChatLock, DefaultStartTab, SelfieScreenFlash)
            HermesMutation.CommandChannel,
            HermesMutation.AppChatLock,
            HermesMutation.DefaultStartTab(),
            HermesMutation.SelfieScreenFlash(),
            // Always-on flash (hold icon)
            HermesMutation.AlwaysOnTorch("torchMode", "delayLongPress", "enableTorch"),
            // Wave-5 Stage 2 patches (FriendDirectorySync, LocalFriendMute, BulkSaveMoments, ChatExport, VideoPlaybackControl)
            HermesMutation.FriendDirectorySync,
            HermesMutation.LocalFriendMute("toggleFriendHidden", "friendsMinusHidden"),
            HermesMutation.BulkSaveMoments,
            HermesMutation.ChatExport,
            HermesMutation.VideoPlaybackControl(
                configKey = "videoPlaybackEnabled",
                autoplayModeValueKey = "autoPlay",
                startMutedValueKey = "VOLUME_MUTED",
                cellularValueKey = "cellular",
            ),
            // Wave B Tier 1 patches (Weather/Location reCAPTCHA, 5 reCAPTCHA gates, Monthly Rewind 24/7, Show usernames)
            HermesMutation.GuardWithRNFBConfig("androidLocationCaptionRecaptchaEnabled", "android_location_caption_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidFriendingRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidGroupMembershipRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidUsernamesRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidDataExportRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidSignupRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.UnlockMonthlyRewind247("widget_rewind_monthly_schedule"),
            HermesMutation.ShowUsernamesInFriendLists,
            // Wave C Tier 2 patches (CapCameraPhotoResolution, FasterPhotoFallback, 11 GuardWithRNFBConfig gates)
            HermesMutation.CapCameraPhotoResolution,
            HermesMutation.FasterPhotoFallback("qualityPrioritization"),
            HermesMutation.GuardWithRNFBConfig("androidUploadUseWebpThumbnail", "android_upload_use_webp_thumbnail", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidOrientationRotationEnabled", "android_orientation_rotation_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidCameraRollHomePreviewEnabled", "android_camera_roll_home_preview", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidRollcallBannerHomeEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidRollcallBannerProfileEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidHistoryFriendCardEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidUsernameTipEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("getDismissedHomeQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("getDismissedProfileQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("getDismissedAddByUsernameTip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidGalleryFlashListEnabled", "android_gallery_flash_list_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
        )

        // Single-pass patch matching real Morphe finalize execution!
        val fullResult = HermesPatcher.patch(rawBundle, productionMutations)
        assertValidSha1Footer(fullResult.bytes)
        // Multi-site mutations: GhostMomentManualView (+5: includes historyCellMetadataDeps H1), GhostReactWithoutViewing (+1, sharing dispatcher),
        // EnableCameraRollVideoUpload (+3), UpgradeCameraQualityAndVideoConfig (+1), UnlockMomentSavingAndSharing (+2),
        // GuardChatReadReceipts (+6, sharing ghostActionDispatcher with GhostMomentManualView),
        // UnlockUnsendAndDelete (+6), UnlockUnlimitedCaptions (+3), UnmirrorFrontCameraSelfie (+3),
        // UnlockCatchUpPreview (+1), ZoomTapStops (+1: useZoom maxZoom mirror M7), ExactTimestamps (+3), AntiUnsend (+6), CopyText (+4),
        // VolumeZoomAndTimer (+5), StreakNudgeSilencer (+1), CommandChannel (+1), AppChatLock (+1),
        // DefaultStartTab (+1), SelfieScreenFlash (+3), AlwaysOnTorch (+9), FriendDirectorySync (+1),
        // LocalFriendMute (+1), VideoPlaybackControl (+9: HistoryCell + onPressMute + onLoad + 7) = +77 extra sites.
        assertEquals(productionMutations.size + 77, fullResult.appliedSites.size)

        // Verify all Hermes-wired runtime option value keys + Wave-5/torch keys + quick-reaction split strings resolve in the real bundle.
        val stockDoc = HbcDocument.parse(rawBundle)
        val runtimeValueKeys = setOf(
            "android_upload_thumbnail_image_size",
            "android_upload_thumbnail_image_quality",
            "android_camera_video_recording",
            "maximumDuration",
            "MULTILINE_MAX_LINES",
            "maxLength",
            "MAX_CHARS",
            "max_lines",
            "maxSize",
            "default_reactions",
            "suggestions_enabled",
            "android_catch_up_debug_always_open",
            "unsend_message_confirmation_title",
            "maxZoom",
            "hour12",
            "showsTimestamp",
            "pendingDeletions",
            "ttl",
            "deletedAt",
            "enableStreakRecord",
            "initialRoute",
            "coldStart",
            "initialPage",
            "HomeFauxFlash",
            "fauxFlash",
            "brightness",
            "torchMode",
            "delayLongPress",
            "enableTorch",
            "useBrightness",
            "deleted_moment",
            "deletedMomentUids",
            "overlayItemsConfig",
            "weatherCaptionData",
            "toggleFriendHidden",
            "friendsMinusHidden",
            "videoPlaybackEnabled",
            "autoPlay",
            "VOLUME_MUTED",
            "cellular",
            "widget_rewind_monthly_schedule",
            "RewindScheduleJsonCodec",
            "android_mark_moment_as_viewed",
            "read_receipts",
            "reactToMoment",
            "split",
            "|",
        )
        val resolvedKeys = stockDoc.resolveStringIds(runtimeValueKeys)
        assertEquals(runtimeValueKeys, resolvedKeys.keys, "Every runtime option valueKey must exist in the Locket bundle.")

        // Also verify alternate option modes (skipConfirmation = true, uncapHistoryLines = false,
        // pinOrder = false, alwaysOpenFromWidget = true) and reverse AccountManagementSheet composition.
        val skipConfirmResult = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.UnlockCatchUpPreview("android_catch_up_enabled"),
                HermesMutation.InjectSettingsRowInAccountManagementSheet(),
                HermesMutation.GuardWithRNFBConfig("isCatchUpAlwaysOpenDebugActive", "android_catch_up_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
                HermesMutation.UnlockMomentSavingAndSharing("android_history_share_config"),
                HermesMutation.UnlockUnsendAndDelete("android_unsend_message_enabled", skipConfirmation = true),
                HermesMutation.UnlockUnlimitedCaptions("MULTILINE_MAX_CHARS", 12, 1000, 240, uncapHistoryLines = false),
                HermesMutation.CustomQuickReactions(
                    configKey = "quick_reaction_params",
                    emojiCodePoints = FeedAndSocialRewriter.parseEmojiCodePoints("👨‍👩‍👧‍👦 🫶 💯"),
                    pinOrder = false,
                ),
            ),
        )
        assertValidSha1Footer(skipConfirmResult.bytes)
        assertEquals(2 + 1 + 1 + 3 + 7 + 4 + 1, skipConfirmResult.appliedSites.size)

        // Verify 3-way composition on captureButtonOnPress (fn#52297) and 2-way composition on captureStage useEffect (fn#52263) in reverse order too!
        val reverseComposition = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.FilterSnapshotFallbackCatch("Camera is not ready for a snapshot"),
                HermesMutation.BypassCaptureMethodTakePhoto("take_photo_api_levels"),
                HermesMutation.UnmirrorFrontCameraSelfie("is_mirrored"),
                HermesMutation.AlwaysOnTorch("torchMode", "delayLongPress", "enableTorch"),
                HermesMutation.ViewfinderDrawerStageSync,
            ),
        )
        assertValidSha1Footer(reverseComposition.bytes)
        assertEquals(1 + 1 + 4 + 10 + 1, reverseComposition.appliedSites.size)

        // Verify Wave-5 Stage 1 bidirectional compositions:
        // (1) CommandChannel <-> VolumeZoomAndTimer (both orders)
        val cmdVolReverse = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.CommandChannel,
                HermesMutation.VolumeZoomAndTimer(),
            ),
        )
        assertValidSha1Footer(cmdVolReverse.bytes)
        assertEquals(2 + 6, cmdVolReverse.appliedSites.size)

        // (2) DefaultStartTab <-> AppChatLock (both orders on shared HomeTabs fn#49659)
        val homeTabsReverse = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.DefaultStartTab(),
                HermesMutation.AppChatLock,
            ),
        )
        assertValidSha1Footer(homeTabsReverse.bytes)
        assertEquals(2 + 2, homeTabsReverse.appliedSites.size)

        // Regression: verify HomeTabs short-circuit JmpTrue after DraftConversation lands on the
        // AppChatLock:chatRoute JmpLong trampoline (not skipping past it) and frameSize stays compact.
        val postDoc = HbcDocument.parse(homeTabsReverse.bytes)
        val chatRouteSite = homeTabsReverse.appliedSites.single { it.label == "AppChatLock:chatRoute" }
        val homeTabsMeta = postDoc.readFunctionMeta(chatRouteSite.functionIndex)
        assertTrue(
            homeTabsMeta.frameSize <= 52,
            "Expected compact HomeTabs frameSize after two Wave-5 passes, got ${homeTabsMeta.frameSize}.",
        )
        val htCode = postDoc.copySlice(homeTabsMeta.codeOffset, homeTabsMeta.codeSize)
        val sids = postDoc.resolveStringIds(setOf("DraftConversation", "GroupConversation"))
        val draftId = sids.getValue("DraftConversation")
        val groupId = sids.getValue("GroupConversation")
        var pos = 0
        var sawDraft = false
        var draftJmpTarget = -1
        var sawGroup = false
        var groupStrictEqEnd = -1
        while (pos < htCode.size) {
            val op = htCode[pos]
            val len = HbcOpcodes.stepInstruction(htCode, pos, htCode.size)
            val strId = when (op) {
                HbcOpcodes.OP_LOAD_CONST_STRING -> HbcOpcodes.readU16Le(htCode, pos + 2)
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> HbcOpcodes.readI32Le(htCode, pos + 2)
                else -> null
            }
            if (strId == draftId && !sawDraft) {
                sawDraft = true
            } else if (sawDraft && draftJmpTarget < 0) {
                val jmp = HbcDecoder.decodeJump(htCode, pos, htCode.size)
                if (jmp != null) draftJmpTarget = jmp.targetRelPc
            }
            if (strId == groupId && !sawGroup) {
                sawGroup = true
            } else if (sawGroup && groupStrictEqEnd < 0 && op == HbcOpcodes.OP_STRICT_EQ) {
                groupStrictEqEnd = pos + len
                break
            }
            pos += len
        }
        assertTrue(draftJmpTarget > 0 && groupStrictEqEnd > 0, "Could not locate DraftConversation/GroupConversation anchors.")
        assertEquals(
            groupStrictEqEnd,
            draftJmpTarget,
            "DraftConversation JmpTrue must land directly on AppChatLock:chatRoute trampoline at +$groupStrictEqEnd.",
        )
        assertEquals(
            HbcOpcodes.OP_JMP_LONG,
            htCode[draftJmpTarget],
            "Instruction at redirected DraftConversation jump target must be the JmpLong trampoline.",
        )
    }

    @Test
    fun `GuardIntWithRNFBConfig and GuardDoubleWithRNFBConfig relocate and pass HbcValidator`() {
        val strings = listOf(
            "androidUploadThumbnailImageSize",
            "androidUploadThumbnailImageQuality",
            "android_use_thumbnails_in_timeline",
            "android_upload_thumbnail_image_size",
            "android_upload_thumbnail_image_quality",
            "__turboModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "__lp_cfg",
        )
        val stockBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UINT8, 0x00, 0x2a,
            HbcOpcodes.OP_RET, 0x00,
        )
        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = stockBody, frameSize = 4),
                SyntheticFunction(nameId = 1, code = stockBody, frameSize = 4),
            ),
        )
        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.GuardIntWithRNFBConfig("androidUploadThumbnailImageSize", "android_use_thumbnails_in_timeline", 1440, valueKey = "android_upload_thumbnail_image_size"),
                HermesMutation.GuardDoubleWithRNFBConfig("androidUploadThumbnailImageQuality", "android_use_thumbnails_in_timeline", 0.92, valueKey = "android_upload_thumbnail_image_quality"),
            ),
        )
        assertEquals(2, result.appliedSites.size)
        assertValidSha1Footer(result.bytes)

        val doc = HbcDocument.parse(result.bytes)
        val sizeMeta = doc.readFunctionMeta(0)
        val qualMeta = doc.readFunctionMeta(1)
        val sizeCode = doc.copySlice(sizeMeta.codeOffset, sizeMeta.codeSize)
        val qualCode = doc.copySlice(qualMeta.codeOffset, qualMeta.codeSize)
        assertTrue(sizeCode.contains(HbcOpcodes.OP_LOAD_CONST_INT), "Expected LoadConstInt for 1440.")
        assertTrue(qualCode.contains(HbcOpcodes.OP_LOAD_CONST_DOUBLE), "Expected LoadConstDouble for 1.0.")
    }

    @Test
    fun `findDeadLowRegisters treats registers read in Catch handlers as live`() {
        // +0: LoadConstZero r0 (2B)
        // +2: Ret r0 (2B)          <-- atPc = 2; inside try [0..4) -> catch at +4
        // +4: Catch r5 (2B)
        // +6: Mov r1, r2 (3B)      <-- reads r2 only inside Catch handler!
        // +9: Ret r1 (2B)
        val code = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_ZERO, 0,
            HbcOpcodes.OP_RET, 0,
            0x5d, 5, // Catch r5
            HbcOpcodes.OP_MOV, 1, 2,
            HbcOpcodes.OP_RET, 1,
        )
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = code,
            atPc = 2,
            frameSize = 14, // maxReg = 14 - 8 - 1 = 5
            exclude = emptySet(),
            count = 3,
            exceptionHandlers = listOf(Triple(0, 4, 4)),
        )
        assertTrue(0 !in dead, "r0 is read by Ret r0 at +2.")
        assertTrue(2 !in dead, "r2 is read in Catch handler at +6 and must not be reused as scratch.")
        assertEquals(3, dead.size)
    }

    @Test
    fun `parseEmojiCodePoints segments variation selectors, ZWJ clusters, and contiguous emojis`() {
        // Space-separated with VS-16 ("❤️" = U+2764 U+FE0F) and supplementary planes
        val classic = FeedAndSocialRewriter.parseEmojiCodePoints("❤️ 🔥 😂 😭 💀")
        assertEquals(5, classic.size)
        assertEquals(listOf(0x2764, 0xFE0F), classic[0].toList())
        assertEquals(listOf(0x1F525), classic[1].toList())
        assertEquals(listOf(0x1F602), classic[2].toList())

        // Contiguous + comma-separated + multi-codepoint ZWJ sequence ("👨‍💻" = Man + ZWJ + Laptop)
        val contiguousAndZwj = FeedAndSocialRewriter.parseEmojiCodePoints("🔥💀,👨‍💻")
        assertEquals(3, contiguousAndZwj.size)
        assertEquals(listOf(0x1F525), contiguousAndZwj[0].toList())
        assertEquals(listOf(0x1F480), contiguousAndZwj[1].toList())
        assertEquals(listOf(0x1F468, 0x200D, 0x1F4BB), contiguousAndZwj[2].toList())

        assertFailsWith<IllegalArgumentException> {
            FeedAndSocialRewriter.parseEmojiCodePoints(" ,  ")
        }
        assertFailsWith<IllegalArgumentException> {
            FeedAndSocialRewriter.parseEmojiCodePoints("1 2 3 4 5 6 7 8 9 10")
        }
    }

    @Test
    fun `ZoomTapStops relocates getNextZoomValue with customizable JSON stop array loop and passes HbcValidator`() {
        val strings = listOf(
            "getNextZoomValue",
            "useZoom",
            "minZoom",
            "neutralZoom",
            "maxZoom",
            "string",
            "number",
            "JSON",
            "parse",
            "Array",
            "isArray",
            "length",
            "__turboModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        val stockBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_LOAD_PARAM, 2, 2,
            HbcOpcodes.OP_LOAD_PARAM, 1, 3,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(nameId = 0, code = stockBody, paramCount = 4, frameSize = 4),
            ),
        )
        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.ZoomTapStops(
                configKey = "neutralZoom",
                defaultStops = listOf(0.5, 1.0, 3.0),
                stopsValueKey = "maxZoom",
            ),
        )
        assertEquals(1, result.appliedSites.size)
        assertValidSha1Footer(result.bytes)

        val doc = HbcDocument.parse(result.bytes)
        val meta = doc.readFunctionMeta(0)
        val code = doc.copySlice(meta.codeOffset, meta.codeSize)
        assertTrue(meta.frameSize >= 17, "Relocated getNextZoomValue must enlarge frameSize >= 17.")
        assertTrue(code.contains(HbcOpcodes.OP_TYPEOF), "Expected TypeOf check on RNFBConfigModule['maxZoom'].")
        assertTrue(code.contains(HbcOpcodes.OP_SUB), "Expected Sub for float epsilon zoom comparison.")
        assertTrue(code.contains(HbcOpcodes.OP_INC), "Expected Inc in dynamic zoom stop loop.")
    }

    @Test
    fun `Wave-4 Phase 1 alternate modes (custom 0_5-1-3 zoom, 24h + always chat timestamps) pass HbcValidator on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.ZoomTapStops("neutralZoom", defaultStops = listOf(0.5, 1.0, 3.0)),
                HermesMutation.ExactTimestamps("createdAtString", use24Hour = true, alwaysShowInChat = true),
            ),
        )
        assertValidSha1Footer(result.bytes)
        // ZoomTapStops (2: useZoom maxZoom mirror + getNextZoomValue) + ExactTimestamps (4: shortDateString, createdAtString, getShortDateString, conversationsStateReducer)
        assertEquals(6, result.appliedSites.size)
    }

    @Test
    fun `AlwaysOnTorch applies solo and composes bidirectionally with all camera and Home patches on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val torchMutation = HermesMutation.AlwaysOnTorch(
            configKey = "torchMode",
            holdDelayValueKey = "delayLongPress",
            autoOffValueKey = "enableTorch",
        )

        // 1. Solo AlwaysOnTorch pass on real Locket bundle.
        val solo = HermesPatcher.patch(rawBundle, torchMutation)
        assertValidSha1Footer(solo.bytes)
        assertEquals(10, solo.appliedSites.size)

        val expectedSuffixes = listOf(
            ":Home",
            ":onToggleFlash",
            ":flashReducer",
            ":cameraFlip",
            ":captureStageAutoOff",
            ":HomeCameraView",
            ":CameraOverlayButton",
            ":CameraOverlayFlashButton",
            ":IconButton",
            ":FallbackFlashButton",
        )
        assertEquals(
            expectedSuffixes.map { "AlwaysOnTorch(torchMode)$it" },
            solo.appliedSites.map { it.label },
        )

        // Re-parse the emitted bundle and statically validate every relocated function via HbcValidator.
        val soloDoc = HbcDocument.parse(solo.bytes)
        for (site in solo.appliedSites) {
            val meta = soloDoc.readFunctionMeta(site.functionIndex)
            val code = soloDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(soloDoc, meta)
            HbcValidator.validateFunction(
                doc = soloDoc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
            )
        }

        // Verify Home kept its original compact frameSize (125) and VIDEO_RECORDING jump targets our JmpLong trampoline.
        val homeSite = solo.appliedSites.single { it.label.endsWith(":Home") }
        val homeMeta = soloDoc.readFunctionMeta(homeSite.functionIndex)
        assertEquals(125, homeMeta.frameSize, "Home frameSize should remain unchanged at 125.")
        val homeCode = soloDoc.copySlice(homeMeta.codeOffset, homeMeta.codeSize)
        val homeSids = soloDoc.resolveStringIds(setOf("VIDEO_RECORDING"))
        val videoRecId = homeSids.getValue("VIDEO_RECORDING")
        var pos = 0
        var sawVideoRec = false
        var torchJmpTarget = -1
        while (pos < homeCode.size) {
            val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
            val g = HbcDecoder.decodeGetById(homeCode, pos)
            if (g != null && g.stringId == videoRecId && !sawVideoRec) {
                sawVideoRec = true
            } else if (sawVideoRec) {
                val jmp = HbcDecoder.decodeJump(homeCode, pos, homeCode.size)
                if (jmp != null) {
                    torchJmpTarget = jmp.targetRelPc
                    break
                }
            }
            pos += len
        }
        assertTrue(torchJmpTarget > 0, "Expected VIDEO_RECORDING JStrictNotEqual jump in patched Home.")
        assertEquals(
            HbcOpcodes.OP_JMP_LONG,
            homeCode[torchJmpTarget],
            "VIDEO_RECORDING early-exit jump must land on the inserted JmpLong torchMode trampoline.",
        )

        // Verify CameraOverlayButton bumped c(10) -> c(12) and IconButton bumped c(7) -> c(10).
        fun readMemoCacheSize(siteSuffix: String): Int {
            val site = solo.appliedSites.single { it.label.endsWith(siteSuffix) }
            val meta = soloDoc.readFunctionMeta(site.functionIndex)
            val code = soloDoc.copySlice(meta.codeOffset, meta.codeSize)
            val cId = soloDoc.resolveStringIds(setOf("c")).getValue("c")
            var p = 0
            var sawC = false
            while (p < code.size) {
                val len = HbcOpcodes.stepInstruction(code, p, code.size)
                val g = HbcDecoder.decodeGetById(code, p)
                if (g != null && g.stringId == cId) sawC = true
                else if (sawC && code[p] == HbcOpcodes.OP_LOAD_CONST_UINT8) return code[p + 2].toInt() and 0xff
                p += len
            }
            return -1
        }
        assertEquals(12, readMemoCacheSize(":CameraOverlayButton"))
        assertEquals(10, readMemoCacheSize(":IconButton"))

        // 2. Full camera/Home stacked composition: existing patches BEFORE AlwaysOnTorch.
        val cameraHomeStack = listOf(
            HermesMutation.GuardInitialCameraFacing("cameraPosition"),
            HermesMutation.DefaultStartTab(),
            HermesMutation.SelfieScreenFlash(),
            HermesMutation.BypassCaptureMethodTakePhoto("take_photo_api_levels"),
            HermesMutation.FilterSnapshotFallbackCatch("Camera is not ready for a snapshot"),
            HermesMutation.VolumeZoomAndTimer(),
        )
        val forwardStacked = HermesPatcher.patch(rawBundle, cameraHomeStack + torchMutation)
        assertValidSha1Footer(forwardStacked.bytes)
        assertEquals(1 + 2 + 4 + 1 + 1 + 6 + 10, forwardStacked.appliedSites.size)

        // 3. Reverse stacked composition: AlwaysOnTorch BEFORE all other camera/Home patches!
        val reverseStacked = HermesPatcher.patch(rawBundle, listOf(torchMutation) + cameraHomeStack)
        assertValidSha1Footer(reverseStacked.bytes)
        assertEquals(forwardStacked.appliedSites.size, reverseStacked.appliedSites.size)

        for (bytes in listOf(forwardStacked.bytes, reverseStacked.bytes)) {
            val doc = HbcDocument.parse(bytes)
            for (site in forwardStacked.appliedSites.map { it.functionIndex }.distinct()) {
                val meta = doc.readFunctionMeta(site)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = exc,
                )
            }
        }
    }

    @Test
    fun `AlwaysOnTorch rewrites synthetic fixture across all 7 sites and passes HbcValidator`() {
        val strings = listOf(
            "Home", "", "CameraOverlayButton",
            "useCameraDevice", "HomeCaptureStage", "VIDEO_RECORDING", "torchMode", "torch",
            "useState", "off", "on", "back", "front", "hasTorch",
            "POSTCAPTURE", "SENDING", "MEDIA_LOADING", "PRECAPTURE", "runOnUI",
            "useCameraDebugOverlayEnabled", "onPreviewStarted", "onPreviewStopped", "isActive",
            "HapticPressable", "withHapticFeedback", "isDisabled", "animatedStyle",
            "onPress", "onPressIn", "hitSlop", "disabled", "children", "style", "jsx", "c",
            "onLongPress", "delayLongPress", "bind", "number", "onToggleFlash", "flashMode",
            "ic_flash_small", "WHITE", "YELLOW", "default", "backgroundColor", "#000000",
            "isCameraRollEnabled", "onCameraRollPress", "flashAvailable", "GOLD_PRIMARY",
            "ic_flash_big_off", "ic_flash_big_on", "IconButton", "iconContainer", "borderRadius",
            "enableTorch", "useBrightness", "cameraPosition",
            "locket", ":", "brightness", "0", "1", "VolumeKeyModule", "NativeModules", "addListener",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // Helper builders using raw HBC v96 bytes (all string IDs < 255).
        fun getByIdShort(dst: Int, obj: Int, cache: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, dst.toByte(), obj.toByte(), cache.toByte(), sid(s).toByte(),
        )
        fun putNewOwnShort(obj: Int, v: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, obj.toByte(), v.toByte(), sid(s).toByte(),
        )
        fun loadStr(dst: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, dst.toByte(), sid(s).toByte(), 0,
        )
        fun createClosure(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_CLOSURE, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )
        fun createGenClosure(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )
        fun createGen(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_GENERATOR, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )

        // fn#0: Home
        val homeCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 11,
            HbcOpcodes.OP_GET_ENVIRONMENT, 9, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 3,
            HbcOpcodes.OP_LOAD_CONST_ZERO, 12,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 13, 1,
            // cameraPosition + setCameraPosition stored at slots 74 & 75
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 11, 74, 5,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 11, 75, 6,
            // useCameraDevice(r5) -> r8
        ) + getByIdShort(1, 9, 1, "useCameraDevice") + byteArrayOf(
            HbcOpcodes.OP_CALL2, 8, 1, 3, 5,
            // useState("off") -> flashMode r7 (slot 83), setFlashMode (slot 84)
        ) + getByIdShort(1, 9, 2, "useState") + loadStr(2, "off") + byteArrayOf(
            HbcOpcodes.OP_CALL2, 4, 1, 3, 2,
            HbcOpcodes.OP_GET_BY_VAL, 7, 4, 12,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 11, 83, 7,
            HbcOpcodes.OP_GET_BY_VAL, 4, 4, 13,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 11, 84, 4,
            // torchMode (r10) computed after VIDEO_RECORDING check
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 9, 29,
        ) + getByIdShort(1, 1, 3, "HomeCaptureStage") + getByIdShort(1, 1, 4, "VIDEO_RECORDING") + byteArrayOf(
            HbcOpcodes.OP_MOV, 10, 2,
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 7, 14, 1, // +4 + 3 = +7 (jumps over Mov r10, r2)
            HbcOpcodes.OP_MOV, 10, 2,
            // Create child closures: fn#1 (onToggleFlash), fn#3 (flipWrap), fn#7 (captureStageEffect)
        ) + createClosure(1, 11, 1) + createGenClosure(1, 11, 3) + createClosure(1, 11, 7) + byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 1,
        ) + putNewOwnShort(1, 10, "torchMode") + byteArrayOf(
            HbcOpcodes.OP_RET, 1,
        )

        // fn#1: onToggleFlash -> calls fn#2 (flashReducer)
        val onToggleFlashCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 0, 84,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 1,
        ) + createClosure(1, 1, 2) + byteArrayOf(
            HbcOpcodes.OP_CALL2, 1, 2, 0, 1,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#2: flashReducer(prev)
        val flashReducerCode = loadStr(0, "off") + byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 1, 1,
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 8, 1, 0,
        ) + loadStr(0, "on") + byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#3: flipWrap -> fn#4 (flipGen) -> fn#5 (flipTimeout) -> fn#6 (flipPosReducer)
        val flipWrapCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) + createGen(0, 0, 4) + byteArrayOf(HbcOpcodes.OP_RET, 0)
        val flipGenCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) + createClosure(0, 0, 5) + byteArrayOf(HbcOpcodes.OP_RET, 0)
        val flipTimeoutCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 2,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 3, 1, 75,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 2,
        ) + createClosure(2, 2, 6) + byteArrayOf(
            HbcOpcodes.OP_CALL2, 2, 3, 0, 2,
            HbcOpcodes.OP_RET, 0,
        )
        val flipPosReducerCode = loadStr(0, "back") + byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 1, 1,
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 8, 1, 0,
        ) + loadStr(0, "front") + byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#7: captureStageEffect
        val stageEffectCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 3, 0, 16,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 1,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 29,
        ) + getByIdShort(2, 2, 1, "HomeCaptureStage") + getByIdShort(2, 2, 2, "PRECAPTURE") + byteArrayOf(
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 9, 3, 2,
        ) + getByIdShort(2, 1, 3, "runOnUI") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#8: HomeCameraView + fn#9: onPreviewStarted
        val onPreviewStartedCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 0, 24,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 1,
            HbcOpcodes.OP_LOAD_CONST_TRUE, 0,
            HbcOpcodes.OP_CALL2, 0, 2, 1, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val homeCamViewCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 3,
            HbcOpcodes.OP_LOAD_CONST_ZERO, 10,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 11, 1,
        ) + getByIdShort(1, 0, 1, "useCameraDebugOverlayEnabled") + byteArrayOf(
            HbcOpcodes.OP_GET_BY_VAL, 7, 1, 10,
            HbcOpcodes.OP_GET_BY_VAL, 2, 1, 11,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 24, 2,
        ) + createClosure(4, 0, 9) + byteArrayOf(
            HbcOpcodes.OP_CALL3, 5, 1, 3, 4, 2,
            HbcOpcodes.OP_NEW_OBJECT, 6,
            HbcOpcodes.OP_LOAD_CONST_TRUE, 8,
        ) + putNewOwnShort(6, 8, "torchMode") +
            putNewOwnShort(6, 8, "isActive") +
            putNewOwnShort(6, 5, "onPreviewStarted") +
            putNewOwnShort(6, 5, "onPreviewStopped") +
            byteArrayOf(HbcOpcodes.OP_RET, 6)

        // fn#10: CameraOverlayButton (c(10))
        val overlayBtnCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 9, 0,
        ) + getByIdShort(2, 9, 1, "c") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 8,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 1, 10,
            HbcOpcodes.OP_CALL2, 3, 2, 8, 1,
        ) + getByIdShort(7, 0, 2, "isDisabled") +
            getByIdShort(6, 0, 3, "onPress") +
            getByIdShort(4, 0, 4, "style") +
            getByIdShort(10, 0, 5, "children") +
            getByIdShort(5, 0, 6, "animatedStyle") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UINT8, 1, 2,
            HbcOpcodes.OP_GET_BY_VAL, 0, 3, 1,
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 13, 0, 10, // +4 + 3 + 4 + 2 = +13 -> missPc
            HbcOpcodes.OP_LOAD_CONST_UINT8, 0, 6,
            HbcOpcodes.OP_GET_BY_VAL, 4, 3, 0,
            HbcOpcodes.OP_JMP, 43, // jumps to Ret r4 (len of miss block below)
        ) + getByIdShort(12, 9, 7, "jsx") + getByIdShort(11, 9, 8, "HapticPressable") + byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 0,
            HbcOpcodes.OP_LOAD_CONST_TRUE, 13,
        ) + putNewOwnShort(0, 13, "withHapticFeedback") +
            putNewOwnShort(0, 6, "onPress") +
            putNewOwnShort(0, 10, "children") + byteArrayOf(
            HbcOpcodes.OP_CALL3, 0, 12, 8, 11, 0,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 1, 6,
            HbcOpcodes.OP_PUT_BY_VAL, 3, 1, 0,
            HbcOpcodes.OP_MOV, 4, 0,
            HbcOpcodes.OP_RET, 4,
        )
        // Fix exact Jmp offset over miss block in overlayBtnCode:
        // miss block = 5+5+2+2+4+4+4+6+3+4+3 = 42 bytes; Jmp is 2 bytes so rel = 2 + 42 = 44!
        val overlayBtnFixed = overlayBtnCode.copyOf().also { buf ->
            val jmpIdx = buf.indexOf(HbcOpcodes.OP_JMP)
            buf[jmpIdx + 1] = (buf.size - 2 - jmpIdx).toByte()
        }

        // fn#11: CameraOverlayFlashButton
        val overlayFlashBtnCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 8,
        ) + getByIdShort(5, 0, 1, "onToggleFlash") +
            getByIdShort(2, 0, 2, "flashMode") +
            loadStr(6, "ic_flash_small") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 0, 1, 4) +
            getByIdShort(0, 0, 3, "default") +
            getByIdShort(4, 0, 4, "WHITE") +
            byteArrayOf(HbcOpcodes.OP_JMP, 16) +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 0, 1, 4) +
            getByIdShort(0, 0, 3, "default") +
            getByIdShort(4, 0, 5, "YELLOW") +
            getByIdShort(7, 1, 6, "jsx") +
            getByIdShort(6, 1, 7, "CameraOverlayButton") +
            byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 1) +
            putNewOwnShort(1, 5, "onPress") +
            putNewOwnShort(1, 4, "children") +
            byteArrayOf(
                HbcOpcodes.OP_CALL3, 1, 7, 8, 6, 1,
                HbcOpcodes.OP_RET, 1,
            )

        // fn#12: IconButton (c(7))
        val iconBtnCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
        ) + getByIdShort(3, 1, 1, "c") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 12,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 2, 7,
            HbcOpcodes.OP_CALL2, 3, 3, 12, 2,
        ) + getByIdShort(6, 0, 2, "onPress") +
            getByIdShort(5, 0, 3, "onPressIn") +
            getByIdShort(4, 0, 4, "style") +
            getByIdShort(8, 0, 5, "disabled") +
            getByIdShort(7, 0, 6, "hitSlop") +
            getByIdShort(9, 0, 7, "children") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_ZERO, 2,
            HbcOpcodes.OP_GET_BY_VAL, 0, 3, 2,
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 13, 0, 9,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 0, 6,
            HbcOpcodes.OP_GET_BY_VAL, 0, 3, 0,
            HbcOpcodes.OP_JMP, 36,
        ) + getByIdShort(11, 1, 8, "jsx") + byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 10, 1, 14,
            HbcOpcodes.OP_NEW_OBJECT, 1,
        ) + putNewOwnShort(1, 6, "onPress") +
            putNewOwnShort(1, 9, "children") + byteArrayOf(
            HbcOpcodes.OP_CALL3, 1, 11, 12, 10, 1,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 2, 6,
            HbcOpcodes.OP_PUT_BY_VAL, 3, 2, 1,
            HbcOpcodes.OP_MOV, 0, 1,
            HbcOpcodes.OP_RET, 0,
        )
        val iconBtnFixed = iconBtnCode.copyOf().also { buf ->
            val jmpIdx = buf.indexOf(HbcOpcodes.OP_JMP)
            buf[jmpIdx + 1] = (buf.size - 2 - jmpIdx).toByte()
        }

        // fn#13: Fallback flash button renderer
        val fallbackBtnCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 7,
        ) + getByIdShort(5, 0, 1, "isCameraRollEnabled") +
            getByIdShort(4, 0, 2, "onCameraRollPress") +
            getByIdShort(9, 0, 3, "onToggleFlash") +
            getByIdShort(2, 0, 4, "flashMode") +
            getByIdShort(0, 0, 5, "flashAvailable") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 6, 1, 10) +
            getByIdShort(6, 6, 6, "default") +
            getByIdShort(12, 6, 7, "GOLD_PRIMARY") +
            loadStr(5, "ic_flash_big_off") +
            loadStr(5, "ic_flash_big_on") +
            getByIdShort(11, 1, 8, "jsx") +
            getByIdShort(10, 1, 9, "IconButton") +
            byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 2) +
            getByIdShort(12, 1, 10, "iconContainer") +
            putNewOwnShort(2, 12, "style") +
            byteArrayOf(
                HbcOpcodes.OP_CALL3, 2, 11, 7, 10, 2,
                HbcOpcodes.OP_RET, 2,
            )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "#000000"),
            functions = listOf(
                SyntheticFunction(nameId = sid("Home"), code = homeCode, paramCount = 2, frameSize = 30),
                SyntheticFunction(nameId = sid(""), code = onToggleFlashCode, paramCount = 1, frameSize = 11),
                SyntheticFunction(nameId = sid(""), code = flashReducerCode, paramCount = 2, frameSize = 2),
                SyntheticFunction(nameId = sid(""), code = flipWrapCode, paramCount = 1, frameSize = 2),
                SyntheticFunction(nameId = sid(""), code = flipGenCode, paramCount = 1, frameSize = 2),
                SyntheticFunction(nameId = sid(""), code = flipTimeoutCode, paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid(""), code = flipPosReducerCode, paramCount = 2, frameSize = 2),
                SyntheticFunction(nameId = sid(""), code = stageEffectCode, paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid(""), code = homeCamViewCode, paramCount = 2, frameSize = 22),
                SyntheticFunction(nameId = sid(""), code = onPreviewStartedCode, paramCount = 1, frameSize = 11),
                SyntheticFunction(nameId = sid("CameraOverlayButton"), code = overlayBtnFixed, paramCount = 2, frameSize = 23),
                SyntheticFunction(nameId = sid(""), code = overlayFlashBtnCode, paramCount = 2, frameSize = 23),
                SyntheticFunction(nameId = sid(""), code = iconBtnFixed, paramCount = 2, frameSize = 23),
                SyntheticFunction(nameId = sid(""), code = fallbackBtnCode, paramCount = 2, frameSize = 24),
            ),
        )

        val res = HermesPatcher.patch(
            bundle,
            HermesMutation.AlwaysOnTorch("torchMode", "delayLongPress", "enableTorch", "useBrightness"),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(10, res.appliedSites.size)

        val postDoc = HbcDocument.parse(res.bytes)
        for (site in res.appliedSites) {
            val meta = postDoc.readFunctionMeta(site.functionIndex)
            HbcValidator.validateFunction(
                doc = postDoc,
                code = postDoc.copySlice(meta.codeOffset, meta.codeSize),
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
            )
        }

        // Verify Home preserves compact frameSize and mirrors live globalThis["cameraPosition"] + emits locket:brightness:1/0.
        val homeMeta = postDoc.readFunctionMeta(0)
        assertEquals(30, homeMeta.frameSize, "Synthetic Home frameSize must remain unchanged.")
        val homePatched = postDoc.copySlice(homeMeta.codeOffset, homeMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                homePatched,
                listOf(
                    sid("cameraPosition"),
                    sid("useBrightness"),
                    sid("locket"),
                    sid("brightness"),
                    sid("1"),
                    sid("0"),
                    sid("VolumeKeyModule"),
                    sid("addListener"),
                ),
            ),
            "Home trampoline must mirror live globalThis['cameraPosition'] and signal locket:brightness:1/0 on front-camera torch transitions.",
        )

        // Verify onToggleFlash reads live globalThis["cameraPosition"] and checks frontBoostValueKey ("useBrightness").
        val toggleMeta = postDoc.readFunctionMeta(1)
        val togglePatched = postDoc.copySlice(toggleMeta.codeOffset, toggleMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(togglePatched, listOf(sid("cameraPosition"), sid("useBrightness"), sid("front"), sid("back"))),
            "onToggleFlash must read live globalThis['cameraPosition'] and gate front-camera torch latch on useBrightness.",
        )
    }

    @Test
    fun `Wave-5 Stage 2 mutations apply solo, deduplicate singletons, and compose bidirectionally on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        fun assertAllSitesValid(bytes: ByteArray, siteFunctionIndices: List<Int>) {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            for (fnIdx in siteFunctionIndices.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = exc,
                )
            }
        }

        // 1. Solo verification for each of the 5 Stage 2 mutations + CommandChannel.
        val soloCmd = HermesPatcher.patch(rawBundle, HermesMutation.CommandChannel)
        assertEquals(2, soloCmd.appliedSites.size)
        assertAllSitesValid(soloCmd.bytes, soloCmd.appliedSites.map { it.functionIndex })

        val soloFds = HermesPatcher.patch(rawBundle, HermesMutation.FriendDirectorySync)
        assertEquals(2, soloFds.appliedSites.size)
        assertEquals(
            listOf("FriendDirectorySync:nativeModules", "FriendDirectorySync:sync"),
            soloFds.appliedSites.map { it.label },
        )
        assertAllSitesValid(soloFds.bytes, soloFds.appliedSites.map { it.functionIndex })

        val soloLfm = HermesPatcher.patch(rawBundle, HermesMutation.LocalFriendMute())
        assertEquals(2, soloLfm.appliedSites.size)
        assertEquals(
            listOf("LocalFriendMute(toggleFriendHidden):isVisibleInHistory", "LocalFriendMute(toggleFriendHidden):isEligible"),
            soloLfm.appliedSites.map { it.label },
        )
        assertAllSitesValid(soloLfm.bytes, soloLfm.appliedSites.map { it.functionIndex })

        val soloBsm = HermesPatcher.patch(rawBundle, HermesMutation.BulkSaveMoments)
        assertEquals(1, soloBsm.appliedSites.size)
        assertEquals(61, soloBsm.appliedSites.single().register, "HistoryProvider frameSize must stay unchanged at 61.")
        assertAllSitesValid(soloBsm.bytes, soloBsm.appliedSites.map { it.functionIndex })

        val soloCe = HermesPatcher.patch(rawBundle, HermesMutation.ChatExport)
        assertEquals(1, soloCe.appliedSites.size)
        assertEquals(25, soloCe.appliedSites.single().register, "ConversationsProvider frameSize must stay unchanged at 25.")
        assertAllSitesValid(soloCe.bytes, soloCe.appliedSites.map { it.functionIndex })

        val soloVpc = HermesPatcher.patch(
            rawBundle,
            HermesMutation.VideoPlaybackControl(
                configKey = "videoPlaybackEnabled",
                autoplayModeValueKey = "autoPlay",
                startMutedValueKey = "VOLUME_MUTED",
                cellularValueKey = "cellular",
            ),
        )
        assertEquals(10, soloVpc.appliedSites.size)
        val vpcDoc = HbcDocument.parse(soloVpc.bytes)
        val historyCellSite = soloVpc.appliedSites.single { it.label.endsWith(":HistoryCell") }
        val vmSite = soloVpc.appliedSites.single { it.label.endsWith(":VideoMoment") }
        val onLoadSite = soloVpc.appliedSites.single { it.label.endsWith(":onLoad") }
        val focusEffectSite = soloVpc.appliedSites.single { it.label.endsWith(":focusEffect") }
        val cacheGenSite = soloVpc.appliedSites.single { it.label.endsWith(":cacheVideoAsync") }
        val tsSite = soloVpc.appliedSites.single { it.label.endsWith(":onTouchStart") }
        val teSite = soloVpc.appliedSites.single { it.label.endsWith(":onTouchEnd") }
        val muteSite = soloVpc.appliedSites.single { it.label.endsWith(":onPressMute") }
        val rewindSite = soloVpc.appliedSites.single { it.label.endsWith(":RewindVideoCard") }
        assertTrue(focusEffectSite.functionIndex >= 0, "Expected focusEffect site to be patched.")
        assertTrue(muteSite.functionIndex >= 0, "Expected onPressMute site to be patched.")
        assertTrue(rewindSite.functionIndex >= 0, "Expected RewindVideoCard site to be patched.")
        assertEquals(59, vpcDoc.readFunctionMeta(historyCellSite.functionIndex).frameSize, "HistoryCell frameSize must stay 59.")
        assertEquals(23, vpcDoc.readFunctionMeta(vmSite.functionIndex).envSize, "VideoMoment envSize must expand to 23.")
        assertEquals(2, vpcDoc.readFunctionMeta(onLoadSite.functionIndex).paramCount, "onLoad paramCount must be 2.")
        assertEquals(18, vpcDoc.readFunctionMeta(cacheGenSite.functionIndex).frameSize, "_cacheVideoAsync frameSize must stay 18 for Construct.")
        assertEquals(2, vpcDoc.readFunctionMeta(tsSite.functionIndex).paramCount, "onTouchStart paramCount must be 2.")
        assertEquals(2, vpcDoc.readFunctionMeta(teSite.functionIndex).paramCount, "onTouchEnd paramCount must be 2.")
        assertAllSitesValid(soloVpc.bytes, soloVpc.appliedSites.map { it.functionIndex })

        // 2. Singleton deduplication when multiple patches enqueue CommandChannel, FriendDirectorySync, and ViewfinderDrawerStageSync.
        val dedupRes = HermesPatcher.patchTagged(
            rawBundle,
            listOf(
                TaggedMutation("PatchA", HermesMutation.CommandChannel),
                TaggedMutation("PatchA", HermesMutation.FriendDirectorySync),
                TaggedMutation("PatchB", HermesMutation.CommandChannel),
                TaggedMutation("PatchB", HermesMutation.FriendDirectorySync),
                TaggedMutation("PatchB", HermesMutation.BulkSaveMoments),
                TaggedMutation("PatchC", HermesMutation.BulkSaveMoments),
                TaggedMutation("PatchC", HermesMutation.ChatExport),
                TaggedMutation("PatchD", HermesMutation.ChatExport),
                TaggedMutation("PatchD", HermesMutation.ViewfinderDrawerStageSync),
                TaggedMutation("PatchE", HermesMutation.ViewfinderDrawerStageSync),
            ),
        )
        assertEquals(2 + 2 + 1 + 1 + 1, dedupRes.appliedSites.size)
        assertAllSitesValid(dedupRes.bytes, dedupRes.appliedSites.map { it.functionIndex })

        // 3. Bidirectional composition on ConversationsProvider (ChatExport <-> AntiUnsend <-> ExactTimestamps).
        val chatForward = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.ExactTimestamps(),
                HermesMutation.AntiUnsend(),
                HermesMutation.ChatExport,
            ),
        )
        val chatReverse = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.ChatExport,
                HermesMutation.AntiUnsend(),
                HermesMutation.ExactTimestamps(),
            ),
        )
        assertEquals(4 + 7 + 1, chatForward.appliedSites.size)
        assertEquals(chatForward.appliedSites.size, chatReverse.appliedSites.size)
        for (res in listOf(chatForward, chatReverse)) {
            assertAllSitesValid(res.bytes, res.appliedSites.map { it.functionIndex })
            val convSite = res.appliedSites.first { it.label.endsWith(":ConversationsProvider") }
            val convDoc = HbcDocument.parse(res.bytes)
            assertEquals(25, convDoc.readFunctionMeta(convSite.functionIndex).frameSize)
        }

        // 4. Bidirectional composition on HistoryProvider (BulkSaveMoments <-> GhostMomentManualView).
        val histForward = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GhostMomentManualView(), HermesMutation.BulkSaveMoments),
        )
        val histReverse = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.BulkSaveMoments, HermesMutation.GhostMomentManualView()),
        )
        assertEquals(6 + 1, histForward.appliedSites.size)
        assertEquals(histForward.appliedSites.size, histReverse.appliedSites.size)
        for (res in listOf(histForward, histReverse)) {
            assertAllSitesValid(res.bytes, res.appliedSites.map { it.functionIndex })
            val hpSite = res.appliedSites.first { it.label.endsWith(":HistoryProvider") }
            val hpDoc = HbcDocument.parse(res.bytes)
            assertEquals(61, hpDoc.readFunctionMeta(hpSite.functionIndex).frameSize)
        }

        // 5. Full CommandChannel + VolumeZoomAndTimer + all 5 Stage 2 mutations (both orders).
        val stage2All = listOf(
            HermesMutation.FriendDirectorySync,
            HermesMutation.LocalFriendMute(),
            HermesMutation.BulkSaveMoments,
            HermesMutation.ChatExport,
            HermesMutation.VideoPlaybackControl(),
        )
        val cmdVolStage2A = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.CommandChannel, HermesMutation.VolumeZoomAndTimer()) + stage2All,
        )
        val cmdVolStage2B = HermesPatcher.patch(
            rawBundle,
            stage2All.reversed() + listOf(HermesMutation.VolumeZoomAndTimer(), HermesMutation.CommandChannel),
        )
        assertEquals(2 + 6 + 2 + 2 + 1 + 1 + 10, cmdVolStage2A.appliedSites.size)
        assertEquals(cmdVolStage2A.appliedSites.size, cmdVolStage2B.appliedSites.size)
        assertAllSitesValid(cmdVolStage2A.bytes, cmdVolStage2A.appliedSites.map { it.functionIndex })
        assertAllSitesValid(cmdVolStage2B.bytes, cmdVolStage2B.appliedSites.map { it.functionIndex })
    }

    @Test
    fun `UnlockMonthlyRewind247 and ShowUsernamesInFriendLists pass HbcValidator on synthetic bundle`() {
        val strings = listOf(
            "androidWidgetRewindMonthlySchedule",
            "widget_rewind_monthly_schedule",
            "RewindScheduleJsonCodec",
            "safeParse",
            "AddFriendFromContact",
            "username",
            "mutualFriendCount",
            "LocketText",
            "children",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // fn#0: androidWidgetRewindMonthlySchedule -> LoadFromEnv -> GetById(RewindScheduleJsonCodec) -> GetById(safeParse) -> Call2
        val rewindCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 2, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, sid("widget_rewind_monthly_schedule").toByte(), 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 2, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 1, 1, sid("RewindScheduleJsonCodec").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 0, 1, 2, sid("safeParse").toByte(),
            HbcOpcodes.OP_CALL2, 0, 0, 1, 3,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#1: AddFriendFromContact with structural mutual-friends guard before <LocketText>{username}</LocketText>
        // +0: GetByIdShort r4, r0, 1, "mutualFriendCount" (5B)
        // +5: GetByIdShort r5, r0, 2, "username" (5B)
        // +10: GetByIdShort r6, r0, 3, "LocketText" (5B)
        // +15: LoadConstZero r7 (2B)
        // +17: JmpFalse +7 -> +24 (jmp2) (3B)
        // +20: LessEq r1, r4, r7 (4B)
        // +24: JmpFalse +9 -> +33 (jmp3) (3B)
        // +27: Not r2, r5 (3B)
        // +30: Not r1, r2 (3B)
        // +33: JmpFalse +12 -> +45 (afterRender) (3B)
        // +36: NewObject r3 (2B)
        // +38: PutNewOwnByIdShort r3, r5, "children" (4B)
        // +42: Ret r3 (2B)
        // +44: LoadConstNull r3 (2B) -- note +33+11=+44
        val addFriendCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 4, 0, 0, sid("mutualFriendCount").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 0, 0, sid("username").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 6, 0, 0, sid("LocketText").toByte(),
            HbcOpcodes.OP_LOAD_CONST_ZERO, 7,
            HbcOpcodes.OP_JMP_FALSE, 7, 1,    // +17 -> +24 (jmp2)
            0x13, 1, 4, 7,                    // +20: LessEq r1, r4, r7
            HbcOpcodes.OP_JMP_FALSE, 9, 1,    // +24 -> +33 (jmp3)
            0x0b, 2, 5,                       // +27: Not r2, r5
            0x0b, 1, 2,                       // +30: Not r1, r2
            HbcOpcodes.OP_JMP_FALSE, 11, 1,   // +33 -> +44 (afterRender)
            HbcOpcodes.OP_NEW_OBJECT, 3,      // +36
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 3, 5, sid("children").toByte(), // +38
            HbcOpcodes.OP_RET, 3,             // +42
            HbcOpcodes.OP_LOAD_CONST_NULL, 3, // +44
            HbcOpcodes.OP_RET, 3,             // +46
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "widget_rewind_monthly_schedule"),
            functions = listOf(
                SyntheticFunction(nameId = sid("androidWidgetRewindMonthlySchedule"), code = rewindCode, frameSize = 12),
                SyntheticFunction(nameId = sid("AddFriendFromContact"), code = addFriendCode, frameSize = 10),
            ),
        )

        val res = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.UnlockMonthlyRewind247("widget_rewind_monthly_schedule"),
                HermesMutation.ShowUsernamesInFriendLists,
            ),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(2, res.appliedSites.size)

        val doc = HbcDocument.parse(res.bytes)
        val rewindSite = res.appliedSites[0]
        assertEquals(0, rewindSite.functionIndex)
        val rewindMeta = doc.readFunctionMeta(0)
        HbcValidator.validateFunction(
            doc = doc,
            code = doc.copySlice(rewindMeta.codeOffset, rewindMeta.codeSize),
            frameSize = rewindMeta.frameSize,
            highestReadCacheIndex = rewindMeta.highestReadCacheIndex,
        )

        val userSite = res.appliedSites[1]
        assertEquals(1, userSite.functionIndex)
        assertEquals(3, userSite.byteCount)
        assertEquals(HbcOpcodes.OP_JMP, res.bytes[userSite.patchOffset])
        assertEquals(10.toByte(), res.bytes[userSite.patchOffset + 1]) // +17 -> +27 (Not r2, r5)
        assertEquals(HbcOpcodes.OP_UNREACHABLE, res.bytes[userSite.patchOffset + 2])
        val userMeta = doc.readFunctionMeta(1)
        HbcValidator.validateFunction(
            doc = doc,
            code = doc.copySlice(userMeta.codeOffset, userMeta.codeSize),
            frameSize = userMeta.frameSize,
            highestReadCacheIndex = userMeta.highestReadCacheIndex,
        )
    }

    @Test
    fun `Wave B Tier 1 Hermes mutations (UnlockMonthlyRewind247, ShowUsernamesInFriendLists, 6 reCAPTCHA guards) pass HbcValidator on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        fun assertAllSitesValid(bytes: ByteArray, siteFunctionIndices: List<Int>) {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            for (fnIdx in siteFunctionIndices.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = exc,
                )
            }
        }

        // 1. Solo UnlockMonthlyRewind247
        val soloRewind = HermesPatcher.patch(
            rawBundle,
            HermesMutation.UnlockMonthlyRewind247("widget_rewind_monthly_schedule"),
        )
        assertEquals(1, soloRewind.appliedSites.size)
        assertEquals("UnlockMonthlyRewind247(widget_rewind_monthly_schedule)", soloRewind.appliedSites.single().label)
        assertAllSitesValid(soloRewind.bytes, soloRewind.appliedSites.map { it.functionIndex })

        // 2. Solo ShowUsernamesInFriendLists (structural HbcDecoder match -> valid Jmp/JmpLong + Unreachable)
        val soloUsernames = HermesPatcher.patch(rawBundle, HermesMutation.ShowUsernamesInFriendLists)
        val userSite = soloUsernames.appliedSites.single()
        assertEquals("ShowUsernamesInFriendLists", userSite.label)
        assertTrue(userSite.functionIndex >= 0, "ShowUsernamesInFriendLists must resolve AddFriendFromContact function index.")
        val patchedOp = soloUsernames.bytes[userSite.patchOffset]
        assertTrue(
            patchedOp == HbcOpcodes.OP_JMP || patchedOp == HbcOpcodes.OP_JMP_LONG,
            "Expected OP_JMP or OP_JMP_LONG at ShowUsernamesInFriendLists site, got 0x${(patchedOp.toInt() and 0xff).toString(16)}.",
        )
        assertEquals(
            HbcOpcodes.OP_UNREACHABLE,
            soloUsernames.bytes[userSite.patchOffset + userSite.byteCount - 1],
            "Expected trailing OP_UNREACHABLE padding byte.",
        )
        assertAllSitesValid(soloUsernames.bytes, listOf(userSite.functionIndex))

        // 3. All 6 reCAPTCHA GuardWithRNFBConfig mutations (FixWeatherLocationOverlays + BypassRecaptchaGates)
        val recaptchaMutations = listOf(
            HermesMutation.GuardWithRNFBConfig("androidLocationCaptionRecaptchaEnabled", "android_location_caption_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidFriendingRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidGroupMembershipRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidUsernamesRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidDataExportRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidSignupRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
        )
        val recaptchaRes = HermesPatcher.patch(rawBundle, recaptchaMutations)
        assertEquals(6, recaptchaRes.appliedSites.size)
        assertAllSitesValid(recaptchaRes.bytes, recaptchaRes.appliedSites.map { it.functionIndex })

        // 4. Combined Wave B Tier 1 Hermes batch (all 8 mutations together)
        val combined = HermesPatcher.patch(
            rawBundle,
            recaptchaMutations + listOf(
                HermesMutation.UnlockMonthlyRewind247("widget_rewind_monthly_schedule"),
                HermesMutation.ShowUsernamesInFriendLists,
            ),
        )
        assertEquals(8, combined.appliedSites.size)
        assertAllSitesValid(combined.bytes, combined.appliedSites.map { it.functionIndex })
    }

    @Test
    fun `CapCameraPhotoResolution and FasterPhotoFallback rewrite usePhotoOutput with RNFBConfig guard and pass HbcValidator`() {
        val strings = listOf(
            "usePhotoOutput",
            "CommonResolutions",
            "UHD_4_3",
            "FHD_4_3",
            "qualityPrioritization",
            "balanced",
            "speed",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        val photoOutputCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 1, 0, 0, sid("CommonResolutions").toByte(), 0,
            HbcOpcodes.OP_GET_BY_ID, 2, 1, 0, sid("UHD_4_3").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, sid("balanced").toByte(), 0,
            HbcOpcodes.OP_NEW_OBJECT, 4,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 4, 3, sid("qualityPrioritization").toByte(),
            HbcOpcodes.OP_RET, 4,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("balanced", "speed", "RNFBConfigModule"),
            functions = listOf(
                SyntheticFunction(nameId = sid("usePhotoOutput"), code = photoOutputCode, frameSize = 8),
            ),
        )

        val res = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.CapCameraPhotoResolution,
                HermesMutation.FasterPhotoFallback("qualityPrioritization"),
            ),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(2, res.appliedSites.size)

        val capSite = res.appliedSites[0]
        assertEquals("CapCameraPhotoResolution", capSite.label)
        assertEquals(0, capSite.functionIndex)
        assertEquals(2, capSite.byteCount)

        val speedSite = res.appliedSites[1]
        assertEquals("FasterPhotoFallback(qualityPrioritization)", speedSite.label)
        assertEquals(0, speedSite.functionIndex)

        val doc = HbcDocument.parse(res.bytes)
        val meta = doc.readFunctionMeta(0)
        val code = doc.copySlice(meta.codeOffset, meta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(code, listOf(sid("FHD_4_3"), sid("speed"), sid("RNFBConfigModule"), sid("qualityPrioritization"))),
            "Guarded usePhotoOutput must contain FHD_4_3, speed, RNFBConfigModule, and qualityPrioritization.",
        )
        HbcValidator.validateFunction(
            doc = doc,
            code = code,
            frameSize = meta.frameSize,
            highestReadCacheIndex = meta.highestReadCacheIndex,
        )
    }

    @Test
    fun `Wave C Tier 2 Hermes mutations (CapCameraPhotoResolution, FasterPhotoFallback, 11 GuardWithRNFBConfig) pass HbcValidator on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        fun assertAllSitesValid(bytes: ByteArray, siteFunctionIndices: List<Int>) {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            for (fnIdx in siteFunctionIndices.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = exc,
                )
            }
        }

        val stockDoc = HbcDocument.parse(rawBundle)
        val expectedIds = stockDoc.resolveStringIds(setOf("FHD_4_3", "speed", "qualityPrioritization", "RNFBConfigModule"))
        val fhdId = expectedIds.getValue("FHD_4_3")
        val speedId = expectedIds.getValue("speed")

        // 1. Solo CapCameraPhotoResolution on real usePhotoOutput.
        val soloCap = HermesPatcher.patch(rawBundle, HermesMutation.CapCameraPhotoResolution)
        val capSite = soloCap.appliedSites.single()
        assertEquals("CapCameraPhotoResolution", capSite.label)
        val patchedFhd = when (capSite.byteCount) {
            1 -> soloCap.bytes[capSite.patchOffset].toInt() and 0xff
            2 -> HbcOpcodes.readU16Le(soloCap.bytes, capSite.patchOffset)
            4 -> HbcOpcodes.readI32Le(soloCap.bytes, capSite.patchOffset)
            else -> error("Unexpected operand width ${capSite.byteCount}")
        }
        assertEquals(fhdId, patchedFhd, "CapCameraPhotoResolution must rewrite UHD_4_3 operand to FHD_4_3.")
        assertAllSitesValid(soloCap.bytes, listOf(capSite.functionIndex))

        // 2. Solo FasterPhotoFallback on real usePhotoOutput (runtime-guarded behind RNFBConfigModule["qualityPrioritization"]).
        val soloFaster = HermesPatcher.patch(rawBundle, HermesMutation.FasterPhotoFallback("qualityPrioritization"))
        val fasterSite = soloFaster.appliedSites.single()
        assertEquals("FasterPhotoFallback(qualityPrioritization)", fasterSite.label)
        val fasterDoc = HbcDocument.parse(soloFaster.bytes)
        val fasterMeta = fasterDoc.readFunctionMeta(fasterSite.functionIndex)
        val fasterCode = fasterDoc.copySlice(fasterMeta.codeOffset, fasterMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                fasterCode,
                listOf(speedId, expectedIds.getValue("qualityPrioritization"), expectedIds.getValue("RNFBConfigModule")),
            ),
            "FasterPhotoFallback must guard 'speed' swap behind RNFBConfigModule['qualityPrioritization'].",
        )
        assertAllSitesValid(soloFaster.bytes, listOf(fasterSite.functionIndex))

        // 3. Forward & reverse composition on shared usePhotoOutput.
        val photoFwd = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.CapCameraPhotoResolution, HermesMutation.FasterPhotoFallback("qualityPrioritization")),
        )
        val photoRev = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.FasterPhotoFallback("qualityPrioritization"), HermesMutation.CapCameraPhotoResolution),
        )
        assertEquals(2, photoFwd.appliedSites.size)
        assertEquals(2, photoRev.appliedSites.size)
        assertEquals(photoFwd.appliedSites[0].functionIndex, photoFwd.appliedSites[1].functionIndex)
        assertAllSitesValid(photoFwd.bytes, photoFwd.appliedSites.map { it.functionIndex })
        assertAllSitesValid(photoRev.bytes, photoRev.appliedSites.map { it.functionIndex })

        // 4. All 11 new Wave C GuardWithRNFBConfig mutations across 6 feature patches.
        val waveCGuards = listOf(
            HermesMutation.GuardWithRNFBConfig("androidUploadUseWebpThumbnail", "android_upload_use_webp_thumbnail", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidOrientationRotationEnabled", "android_orientation_rotation_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidCameraRollHomePreviewEnabled", "android_camera_roll_home_preview", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidRollcallBannerHomeEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidRollcallBannerProfileEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidHistoryFriendCardEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("androidUsernameTipEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE),
            HermesMutation.GuardWithRNFBConfig("getDismissedHomeQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("getDismissedProfileQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("getDismissedAddByUsernameTip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
            HermesMutation.GuardWithRNFBConfig("androidGalleryFlashListEnabled", "android_gallery_flash_list_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE),
        )
        val guardsRes = HermesPatcher.patch(rawBundle, waveCGuards)
        assertEquals(11, guardsRes.appliedSites.size)
        assertAllSitesValid(guardsRes.bytes, guardsRes.appliedSites.map { it.functionIndex })

        // 5. Combined Wave C batch (all 13 mutations together) + singleton deduplication check.
        val combined = HermesPatcher.patchTagged(
            rawBundle,
            listOf(
                TaggedMutation("CapA", HermesMutation.CapCameraPhotoResolution),
                TaggedMutation("CapB", HermesMutation.CapCameraPhotoResolution),
                TaggedMutation("FastA", HermesMutation.FasterPhotoFallback("qualityPrioritization")),
                TaggedMutation("FastB", HermesMutation.FasterPhotoFallback("qualityPrioritization")),
            ) + waveCGuards.map { TaggedMutation("WaveC", it) },
        )
        assertEquals(13, combined.appliedSites.size)
        assertAllSitesValid(combined.bytes, combined.appliedSites.map { it.functionIndex })
    }

    @Test
    fun `deduplicateSingletonEntries deduplicates identical singleton configs and rejects conflicting configs by class`() {
        val bundle = buildBundle(
            strings = listOf("stubFn"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        // Conflicting GhostReactWithoutViewing singleton configs must fail fast by m::class (L3).
        val conflictErr = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patchTagged(
                bundle,
                listOf(
                    TaggedMutation(
                        "PatchA",
                        HermesMutation.GhostReactWithoutViewing("android_mark_moment_as_viewed", "reactToMoment"),
                    ),
                    TaggedMutation(
                        "PatchB",
                        HermesMutation.GhostReactWithoutViewing("android_mark_moment_as_viewed", "otherKey"),
                    ),
                ),
            )
        }
        assertTrue(
            conflictErr.message?.contains("Conflicting singleton Hermes mutation configs") == true,
            "Expected conflicting singleton error, got: ${conflictErr.message}",
        )

        // Identical duplicate GhostReactWithoutViewing singleton configs deduplicate cleanly on real bundle.
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val dedup = HermesPatcher.patchTagged(
            rawBundle,
            listOf(
                TaggedMutation("PatchA", HermesMutation.GhostReactWithoutViewing()),
                TaggedMutation("PatchB", HermesMutation.GhostReactWithoutViewing()),
            ),
        )
        assertValidSha1Footer(dedup.bytes)
        assertEquals(3, dedup.appliedSites.size, "Identical duplicate GhostReactWithoutViewing entries must apply once (3 sites).")
    }

    // =========================================================================
    // M14: ALWAYS-EXECUTING SYNTHETIC HBC v96 FIXTURE TESTS (CI-SAFE)
    // =========================================================================

    @Test
    fun `C3 HbcValidator and HbcRelocator reject SwitchImm 0x85 cleanly`() {
        val bundle = buildBundle(
            strings = listOf("switchFn"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)
        // SwitchImm (0x85) is 18 bytes: op + reg + tblOff(4) + defaultOff(4) + minVal(4) + maxVal(4)
        val switchCode = ByteArray(20)
        switchCode[0] = HbcOpcodes.OP_SWITCH_IMM
        switchCode[18] = HbcOpcodes.OP_RET
        switchCode[19] = 0x00

        val valErr = assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, switchCode, frameSize = 4, highestReadCacheIndex = 0)
        }
        assertTrue(valErr.message?.contains("SwitchImm") == true, "Expected SwitchImm validator error, got: ${valErr.message}")

        val relocErr = assertFailsWith<IllegalArgumentException> {
            HbcRelocator.insertAndAdjustJumpsWithMap(
                origCode = switchCode,
                insertOff = 0,
                insertedBlock = byteArrayOf(HbcOpcodes.OP_ASYNC_BREAK_CHECK),
                label = "switchTest",
            )
        }
        assertTrue(relocErr.message?.contains("SwitchImm") == true, "Expected SwitchImm relocator error, got: ${relocErr.message}")
    }

    @Test
    fun `H8 and M3 cover Throw vs DirectEval liveness, ReifyArguments, DelById extraction, and insertOff alignment`() {
        // 1. H8: Throw (0x5f) does NOT fall through, whereas DirectEval (0x5e) DOES fall through!
        val afterThrowCode = byteArrayOf(
            HbcOpcodes.OP_THROW, 0,          // +0 (2B): throws r0, does not fall through
            HbcOpcodes.OP_RET, 5,            // +2 (2B): unreachable read of r5
        )
        assertFalse(
            HbcDecoder.canReadBeforeWrite(afterThrowCode, roots = listOf(0), targetReg = 5, frameSize = 8),
            "OP_THROW (0x5f) must not fall through to post-throw read of r5.",
        )

        val afterDirectEvalCode = byteArrayOf(
            0x5e, 1, 0, 0,                   // +0 (4B): DirectEval r1, r0, isStrict=0 (falls through!)
            HbcOpcodes.OP_RET, 5,            // +4 (2B): reachable read of r5
        )
        assertTrue(
            HbcDecoder.canReadBeforeWrite(afterDirectEvalCode, roots = listOf(0), targetReg = 5, frameSize = 8),
            "DirectEval (0x5e) must fall through to subsequent read of r5.",
        )

        // 2. H8: ReifyArguments (0x83) reads AND writes its Reg8 operand.
        val reifyCode = byteArrayOf(HbcOpcodes.OP_REIFY_ARGUMENTS, 3, HbcOpcodes.OP_RET, 3)
        val reifyAccess = HbcOpcodes.instructionRegAccess(reifyCode, 0, reifyCode.size)
        assertTrue(3 in reifyAccess.reads, "ReifyArguments (0x83) must include r3 in reads.")
        assertTrue(3 in reifyAccess.writes, "ReifyArguments (0x83) must include r3 in writes.")

        // 3. M3: DelById (0x47) extracted as stringId & required identifierId, and validated by HbcValidator.
        val delByIdCode = byteArrayOf(
            HbcOpcodes.OP_DEL_BY_ID, 0, 1, 0x01, 0x00, // DelById r0, r1, stringId=1
            HbcOpcodes.OP_RET, 0,
        )
        assertEquals(1, HbcDecoder.extractStringId(delByIdCode, 0, delByIdCode.size))
        assertEquals(1, HbcDecoder.extractRequiredIdentifierId(delByIdCode, 0, delByIdCode.size))

        val bundle = buildBundle(
            strings = listOf("identKey", "nonIdentKey"),
            nonIdentifierStrings = setOf("nonIdentKey"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)
        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, delByIdCode, frameSize = 4, highestReadCacheIndex = 0)
        }

        // 4. M3: HbcRelocator rejects mid-instruction unaligned insertOff.
        val multiByteCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, 0, 0, // 4B at +0..+3
            HbcOpcodes.OP_RET, 0,                      // 2B at +4..+5
        )
        assertFailsWith<IllegalArgumentException> {
            HbcRelocator.insertAndAdjustJumpsWithMap(
                origCode = multiByteCode,
                insertOff = 2, // mid-instruction!
                insertedBlock = byteArrayOf(HbcOpcodes.OP_ASYNC_BREAK_CHECK),
                label = "unalignedTest",
            )
        }
    }

    @Test
    fun `H9 HbcAssembler caps read-cache allocation at 255 with 0 fallback and HbcValidator rejects over 255`() {
        val bundle = buildBundle(
            strings = listOf("propA"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)

        // Start right near the 8-bit ceiling (254): 1st allocates 254, 2nd allocates 255, 3rd falls back to 0 (uncached)!
        val asm = HbcAssembler(doc, initialReadCacheIndex = 254)
        asm.getById(0, 1, 0) // cacheIdx = 254
        asm.getById(0, 1, 0) // cacheIdx = 255
        asm.getById(0, 1, 0) // cacheIdx = 0 (PROPERTY_CACHING_DISABLED)
        asm.ret(0)
        val code = asm.finish()

        assertEquals(255, asm.highestReadCacheIndex)
        val g0 = checkNotNull(HbcDecoder.decodeGetById(code, 0, code.size))
        val g1 = checkNotNull(HbcDecoder.decodeGetById(code, g0.len, code.size))
        val g2 = checkNotNull(HbcDecoder.decodeGetById(code, g0.len + g1.len, code.size))
        assertEquals(254, g0.cacheIdx)
        assertEquals(255, g1.cacheIdx)
        assertEquals(0, g2.cacheIdx, "Read cache allocation past 255 must fall back to 0 (PROPERTY_CACHING_DISABLED).")

        HbcValidator.validateFunction(doc, code, frameSize = 4, highestReadCacheIndex = asm.highestReadCacheIndex)

        assertFailsWith<IllegalArgumentException> {
            HbcValidator.validateFunction(doc, code, frameSize = 4, highestReadCacheIndex = 256)
        }
    }

    @Test
    fun `H10 resolveStringIds prefers StringKind Identifier over earlier StringKind String duplicate`() {
        val bundle = buildBundle(
            strings = listOf("dupProp", "dupProp", "fnName"),
            nonIdentifierIndices = setOf(0), // index 0 = StringKind::String, index 1 = StringKind::Identifier
            functions = listOf(SyntheticFunction(nameId = 2, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)
        assertFalse(doc.isIdentifier(0), "Index 0 must be StringKind::String.")
        assertTrue(doc.isIdentifier(1), "Index 1 must be StringKind::Identifier.")
        val resolved = doc.resolveStringIds(setOf("dupProp", "fnName"))
        assertEquals(1, resolved["dupProp"], "resolveStringIds must prefer StringKind::Identifier (1) over earlier StringKind::String (0).")
        assertEquals(2, resolved["fnName"])
    }

    @Test
    fun `H11 applyFunctionEarlyReturn pads torn instructions, clears exception handlers, and generatorPostResumeOffset skips LoadParam`() {
        // 1. Torn instruction (6-byte GetById at +0) + exception handler table: early return overwrites 4 bytes -> pads +4,+5 with OP_UNREACHABLE and clears FLAG_HAS_EXCEPTION_HANDLER.
        val tornCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 0, 1, 0, 0x01, 0x00, // 6B at +0..+5
            HbcOpcodes.OP_RET, 0,                          // 2B at +6..+7
        )
        val bundle = buildBundle(
            strings = listOf("earlyFn", "propX"),
            functions = listOf(
                SyntheticFunction(
                    nameId = 0,
                    code = tornCode,
                    frameSize = 4,
                    exceptionHandlers = listOf(Triple(0, 6, 6)),
                ),
            ),
        )
        val res = HermesPatcher.patch(
            bundle,
            HermesMutation.FunctionEarlyReturn(
                functionName = "earlyFn",
                replacement = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_NULL, 0x00, HbcOpcodes.OP_RET, 0x00),
                requiredStrings = listOf("propX"),
            ),
        )
        assertValidSha1Footer(res.bytes)
        val doc = HbcDocument.parse(res.bytes)
        val meta = doc.readFunctionMeta(0)
        assertEquals(0, meta.flags and HbcDocument.FLAG_HAS_EXCEPTION_HANDLER, "Unconditional early return must clear FLAG_HAS_EXCEPTION_HANDLER.")
        val patchedCode = doc.copySlice(meta.codeOffset, meta.codeSize)
        assertEquals(HbcOpcodes.OP_UNREACHABLE, patchedCode[4], "Torn tail byte +4 must be padded with OP_UNREACHABLE.")
        assertEquals(HbcOpcodes.OP_UNREACHABLE, patchedCode[5], "Torn tail byte +5 must be padded with OP_UNREACHABLE.")
        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = meta.frameSize,
            highestReadCacheIndex = meta.highestReadCacheIndex,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, meta),
        )

        // 2. generatorPostResumeOffset steps past LoadParam* preceding ResumeGenerator.
        val parameterizedGen = byteArrayOf(
            HbcOpcodes.OP_START_GENERATOR,          // +0 (1B)
            HbcOpcodes.OP_LOAD_PARAM, 2, 1,         // +1 (3B)
            HbcOpcodes.OP_LOAD_PARAM, 3, 2,         // +4 (3B)
            HbcOpcodes.OP_RESUME_GENERATOR, 0, 1,   // +7 (3B) -> doneReg = r1
            HbcOpcodes.OP_JMP_TRUE, 7, 1,           // +10 (3B) -> +17 (CompleteGenerator)
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, 0, 0, // +13 (4B)
            HbcOpcodes.OP_COMPLETE_GENERATOR,       // +17 (1B)
            HbcOpcodes.OP_RET, 0,                   // +18 (2B)
        )
        assertEquals(7, HbcDecoder.findGeneratorResumeOffset(parameterizedGen))
        assertEquals(13, HbcDecoder.generatorPostResumeOffset(parameterizedGen))
    }

    @Test
    fun `H12 RNFBConfigGuardRewriter uses nullish check and avoids caching raw TurboModule on lblTryDirect`() {
        val strings = listOf(
            "fnStub",
            "__turboModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "maxSize",
        )
        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule"),
            functions = listOf(SyntheticFunction(nameId = 0, code = byteArrayOf(HbcOpcodes.OP_RET, 0x00))),
        )
        val doc = HbcDocument.parse(bundle)
        val sids = doc.resolveStringIds(strings.toSet())

        // 1. emitReadConfigValue uses OP_LOAD_CONST_NULL + OP_JNOT_EQUAL_LONG (nullish `!= null` check, NOT strict `!== undefined`).
        val asmVal = HbcAssembler(doc)
        RNFBConfigGuardRewriter.emitReadConfigValue(
            asm = asmVal,
            rConst = 1,
            rDst = 0,
            rTmp = 2,
            valueKeyId = sids.getValue("maxSize"),
        ) { dst -> asmVal.loadConstInt(dst, 512) }
        asmVal.ret(0)
        val valCode = asmVal.finish()
        assertTrue(valCode.contains(HbcOpcodes.OP_LOAD_CONST_NULL), "emitReadConfigValue must emit OP_LOAD_CONST_NULL.")
        assertTrue(valCode.contains(HbcOpcodes.OP_JNOT_EQUAL_LONG), "emitReadConfigValue must emit JNotEqualLong (!= null).")
        assertFalse(valCode.contains(HbcOpcodes.OP_LOAD_CONST_UNDEFINED), "emitReadConfigValue must not check !== undefined (which lets null through).")
        HbcValidator.validateFunction(doc, valCode, frameSize = 8, highestReadCacheIndex = asmVal.highestReadCacheIndex)

        // 2. emitLoadConfigObject with ONLY __turboModuleProxy (no nativeModuleProxy) must jump to onMissing if getConstants() is falsy,
        //    never emitting a direct Mov fallback that would cache a raw TurboModule HostObject.
        val asmLoad = HbcAssembler(doc)
        val lblLoaded = asmLoad.createLabel("loaded")
        val lblMissing = asmLoad.createLabel("missing")
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asmLoad,
            doc = doc,
            stringIds = sids,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            onLoaded = lblLoaded,
            onMissing = lblMissing,
        )
        asmLoad.bind(lblLoaded)
        asmLoad.ret(1)
        asmLoad.bind(lblMissing)
        asmLoad.loadConstOp(HbcOpcodes.OP_LOAD_CONST_NULL, 1)
        asmLoad.ret(1)
        val loadCode = asmLoad.finish()
        HbcValidator.validateFunction(doc, loadCode, frameSize = 11, highestReadCacheIndex = asmLoad.highestReadCacheIndex)

        // Verify the two JmpFalse branches right after Call1(getConstants) / GetProp(getConstants) land on lblMissing (OP_LOAD_CONST_NULL), NOT on PutByVal!
        var call1Pc = -1
        var p = 0
        while (p < loadCode.size) {
            if (loadCode[p] == HbcOpcodes.OP_CALL1) {
                call1Pc = p
                break
            }
            p += HbcOpcodes.stepInstruction(loadCode, p, loadCode.size)
        }
        assertTrue(call1Pc >= 0, "Expected Call1 for getConstants() on TurboModule path.")
        val afterCall1 = call1Pc + HbcOpcodes.stepInstruction(loadCode, call1Pc, loadCode.size)
        val falsyJmp = checkNotNull(HbcDecoder.decodeJump(loadCode, afterCall1, loadCode.size))
        assertEquals(
            HbcOpcodes.OP_LOAD_CONST_NULL,
            loadCode[falsyJmp.targetRelPc],
            "Falsy getConstants() on TurboModule must branch to onMissing, never caching raw TurboModule.",
        )
    }

    @Test
    fun `H4 and M1 MomentSaveShareRewriter sets video mp4 mime type and intercepts canShare and canDelete before React Compiler memo check`() {
        val strings = listOf(
            "useCurrentHistoryMoment",
            "",
            "?anon_0_",
            "useShareMoment",
            "Error watermarking memory image",
            "celebrity",
            "canShare",
            "canDelete",
            "isOwnMoment",
            "tiktok_watermark",
            "tikTokWatermark",
            "moment_uids",
            "getCdnDownloadUrl",
            "thumbnail_url",
            "video_url",
            "jpg",
            "mp4",
            "markImage",
            "open",
            "type",
            "video/mp4",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "android_history_share_config",
            "android_unsend_message_enabled",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // fn#0: useCurrentHistoryMoment (with stack-top Call so frameSize=22 is preserved)
        // Computes canShare (r6) = !contact.celebrity and canDelete (r5) = !flag BEFORE memo check (`JStrictNotEqual`), then builds object { canShare: r6, canDelete: r5 }.
        val useCurrCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 0, 1, sid("isOwnMoment").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 2, sid("celebrity").toByte(),
            0x0b, 6, 2, // Not r6, r2 (canShare)
            0x0b, 5, 1, // Not r5, r1 (canDelete)
            // Simulated React Compiler memo check comparing r6 & r5 before cache-miss object construction:
            HbcOpcodes.OP_JSTRICT_NOT_EQUAL, 4, 6, 3,
            HbcOpcodes.OP_NEW_OBJECT, 4,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 4, 6, sid("canShare").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 4, 5, sid("canDelete").toByte(),
            HbcOpcodes.OP_RET, 4,
        )

        // fn#1: Rewind watermark mapper
        val rewindCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 1, 0, 1, sid("tiktok_watermark").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 2, sid("moment_uids").toByte(),
            HbcOpcodes.OP_NEW_OBJECT, 3,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 3, 1, sid("tikTokWatermark").toByte(),
            HbcOpcodes.OP_RET, 3,
        )

        // fn#2: useShareMoment generator (?anon_0_, thumbnail_url -> Call2, "jpg", LoadFromEnv -> markImage, LoadFromEnv -> open -> Call2)
        val shareCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 1, 1, // r1 = moment
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, sid("useShareMoment").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, sid("Error watermarking memory image").toByte(), 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 1, sid("getCdnDownloadUrl").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 1, 2, sid("thumbnail_url").toByte(),
            HbcOpcodes.OP_CALL2, 4, 2, 0, 3,
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, sid("jpg").toByte(), 0,
            HbcOpcodes.OP_MOV, 6, 5, // separates jpgSwapInsertOff from markBlockStartOff (matching real downloadFile call)
            // markImage block preceded by LoadFromEnvironment
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 6, 0, 1,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 7, 6, 3, sid("markImage").toByte(),
            HbcOpcodes.OP_CALL2, 4, 7, 6, 5,
            // Share.open block preceded by LoadFromEnvironment
            HbcOpcodes.OP_NEW_OBJECT, 8,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 9, 0, 2,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 10, 9, 4, sid("open").toByte(),
            HbcOpcodes.OP_CALL2, 4, 10, 9, 8,
            HbcOpcodes.OP_RET, 4,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf(
                "RNFBConfigModule",
                "android_history_share_config",
                "android_unsend_message_enabled",
                "video/mp4",
                "Error watermarking memory image",
            ),
            functions = listOf(
                SyntheticFunction(nameId = sid("useCurrentHistoryMoment"), code = useCurrCode, frameSize = 22),
                SyntheticFunction(nameId = sid(""), code = rewindCode, frameSize = 8),
                SyntheticFunction(nameId = sid("?anon_0_"), code = shareCode, frameSize = 24),
            ),
        )

        val res = HermesPatcher.patch(
            bundle,
            HermesMutation.UnlockMomentSavingAndSharing("android_history_share_config"),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(3, res.appliedSites.size)

        val doc = HbcDocument.parse(res.bytes)
        // Verify H4: useShareMoment trampoline references both "video/mp4" and "type" and passes HbcValidator.
        val shareMeta = doc.readFunctionMeta(2)
        val sharePatched = doc.copySlice(shareMeta.codeOffset, shareMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(sharePatched, listOf(sid("video/mp4"), sid("type"), sid("video_url"), sid("mp4"))),
            "Patched useShareMoment must set shareOptions['type'] = 'video/mp4' when sharing videos (H4).",
        )
        HbcValidator.validateFunction(doc, sharePatched, shareMeta.frameSize, shareMeta.highestReadCacheIndex)

        // Verify M1: canShare JmpLong trampoline is inserted BEFORE the memo check (`JStrictNotEqual`)!
        val currMeta = doc.readFunctionMeta(0)
        val currPatched = doc.copySlice(currMeta.codeOffset, currMeta.codeSize)
        var firstJmpLong = -1
        var firstMemoCheck = -1
        var p = 0
        while (p < currPatched.size) {
            if (firstJmpLong < 0 && currPatched[p] == HbcOpcodes.OP_JMP_LONG) firstJmpLong = p
            if (firstMemoCheck < 0 && currPatched[p] == HbcOpcodes.OP_JSTRICT_NOT_EQUAL) firstMemoCheck = p
            p += HbcOpcodes.stepInstruction(currPatched, p, currPatched.size)
        }
        assertTrue(
            firstJmpLong in 0 until firstMemoCheck,
            "canShare trampoline (+$firstJmpLong) must execute BEFORE React Compiler memo check (+$firstMemoCheck) (M1).",
        )
        HbcValidator.validateFunction(doc, currPatched, currMeta.frameSize, currMeta.highestReadCacheIndex)

        // Also compose M1 canDelete (UnsendDeleteRewriter.patchHistoryCanDelete) on top of canShare on the same fn#0!
        val patchCanDelete = UnsendDeleteRewriter::class.java.getDeclaredMethod(
            "patchHistoryCanDelete",
            HbcDocument::class.java,
            Map::class.java,
            Int::class.javaPrimitiveType,
            String::class.java,
        )
        patchCanDelete.isAccessible = true
        val sids = doc.resolveStringIds(strings.toSet())
        doc.indexWantedFunctions(setOf(sids.getValue("useCurrentHistoryMoment")))
        patchCanDelete.invoke(
            UnsendDeleteRewriter,
            doc,
            sids,
            sids.getValue("android_unsend_message_enabled"),
            "UnlockUnsendAndDelete",
        )
        val currAfterBoth = doc.readFunctionMeta(0)
        val bothCode = doc.copySlice(currAfterBoth.codeOffset, currAfterBoth.codeSize)
        var jmpLongCountBeforeMemo = 0
        p = 0
        while (p < bothCode.size) {
            if (bothCode[p] == HbcOpcodes.OP_JSTRICT_NOT_EQUAL) break
            if (bothCode[p] == HbcOpcodes.OP_JMP_LONG) jmpLongCountBeforeMemo++
            p += HbcOpcodes.stepInstruction(bothCode, p, bothCode.size)
        }
        assertEquals(2, jmpLongCountBeforeMemo, "Both canShare and canDelete trampolines must precede React Compiler memo check (M1).")
        HbcValidator.validateFunction(doc, bothCode, currAfterBoth.frameSize, currAfterBoth.highestReadCacheIndex)
    }

    @Test
    fun `H1 H2 and M6 cover HistoryCell useMemo 12 to 13 deps, videoPlaybackEnabled guard, and M_set cap plus OP_DEL_BY_VAL`() {
        val strings = listOf(
            "",
            "HistoryCellMetadata",
            "showGoldBadge", "showCelebrityBadge", "senderFirstName", "senderUserId", "itsMe", "captionOverlay",
            "group_id", "canonical_uid", "momentUid",
            "currentMomentIndex", "shouldVideoPlay", "VideoMoment", "FadeInFastImage", "androidVideoPlayerEnabled",
            "capture", "history", "videoPlaybackEnabled",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
            "markAsRead", "read_receipts", "conversations", "conversation_uid", "lastReadAt", "unread",
            "navigation", "setParams", "createdAt", "actions", "timestamp", "id", "data", "set",
            "Date", "now", "markMomentAsViewed", "android_mark_moment_as_viewed", "addViewedMoment", "type",
            "dispatchFn",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // fn#0: HistoryCell metadata closure (2 Ret r0 exits, loads item before group_id and itsMe before PutNewOwnById 'itsMe')
        val metaClosureCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 5, // item env slot = 5
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 1, sid("group_id").toByte(),
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 7, // itsMe env slot = 7
            HbcOpcodes.OP_NEW_OBJECT, 0,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("itsMe").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("showGoldBadge").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("showCelebrityBadge").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("senderFirstName").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("senderUserId").toByte(),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 0, 2, sid("captionOverlay").toByte(),
            HbcOpcodes.OP_JMP_FALSE, 5, 3,
            HbcOpcodes.OP_RET, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#1: HistoryCell (frameSize=59) containing BOTH:
        //  (a) GetById('canonical_uid') -> StoreToEnvironment r26, 19, ... + NewArray r10, 12 + PutOwnByIndex[0..11] + CreateClosure r11, r26, fn#0 + Call3(..., r11, r10)
        //  (b) Sub + StrictEq/JmpFalse/'capture'/StrictNeq/JmpTrue/'history'/StrictEq (shouldVideoPlay block)
        val hcAsmBytes = java.io.ByteArrayOutputStream()
        hcAsmBytes.write(byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 26,
            HbcOpcodes.OP_LOAD_PARAM, 1, 1,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, sid("canonical_uid").toByte(),
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 26, 19, 2,
            // Refs required by patchHistoryCellVideoFocus:
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 1, 2, sid("currentMomentIndex").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 4, 1, 3, sid("shouldVideoPlay").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 1, 4, sid("VideoMoment").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 6, 1, 5, sid("FadeInFastImage").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 7, 1, 6, sid("androidVideoPlayerEnabled").toByte(),
            // shouldVideoPlay stock block:
            // Sub r8, r3 (currIdx), r4 (idx)
            HbcOpcodes.OP_SUB, 8, 3, 4,
            // 0: StrictEq r12, r4 (idx), r9 (zero)
            HbcOpcodes.OP_STRICT_EQ, 12, 4, 9,
            // 1: JmpFalse +11 -> pc4 (len: 3 + 4 + 4 = 11)
            HbcOpcodes.OP_JMP_FALSE, 11, 12,
            // 2: LoadConstString r13, "capture" (4B)
            HbcOpcodes.OP_LOAD_CONST_STRING, 13, sid("capture").toByte(), 0,
            // 3: StrictNeq r12, r14 (screen), r13 (4B)
            0x11, 12, 14, 13,
            // 4: JmpTrue +11 -> blockEndPc (len: 3 + 4 + 4 = 11)
            HbcOpcodes.OP_JMP_TRUE, 11, 12,
            // 5: LoadConstString r13, "history" (4B)
            HbcOpcodes.OP_LOAD_CONST_STRING, 13, sid("history").toByte(), 0,
            // 6: StrictEq r12, r14 (screen), r13 (4B)
            HbcOpcodes.OP_STRICT_EQ, 12, 14, 13,
            // 12-item useMemo dependency array:
            HbcOpcodes.OP_NEW_ARRAY, 10, 12, 0,
        ))
        for (i in 0 until 12) {
            hcAsmBytes.write(byteArrayOf(HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 10, 1, i.toByte()))
        }
        hcAsmBytes.write(byteArrayOf(
            HbcOpcodes.OP_CREATE_CLOSURE, 11, 26, 0, 0, // fn#0
            HbcOpcodes.OP_CALL3, 15, 5, 6, 11, 10,
            HbcOpcodes.OP_RET, 15,
        ))

        // fn#2: dummy target for ensureUniversalDispatcher (H2 OP_DEL_BY_VAL verification)
        val dispTargetCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "capture", "history", "android_mark_moment_as_viewed"),
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = metaClosureCode, frameSize = 4, readCacheCount = 1),
                SyntheticFunction(nameId = sid(""), code = hcAsmBytes.toByteArray(), frameSize = 59, readCacheCount = 6),
                SyntheticFunction(nameId = sid("dispatchFn"), code = dispTargetCode, frameSize = 4),
            ),
        )

        val patchMetaProps = ChatGhostRewriter::class.java.getDeclaredMethod(
            "patchHistoryCellMetadataProps",
            HbcDocument::class.java,
            Map::class.java,
            String::class.java,
        )
        patchMetaProps.isAccessible = true

        val patchVideoFocus = VideoPlaybackRewriter::class.java.getDeclaredMethod(
            "patchHistoryCellVideoFocus",
            HbcDocument::class.java,
            Map::class.java,
            HermesMutation.VideoPlaybackControl::class.java,
        )
        patchVideoFocus.isAccessible = true

        // Test BOTH FWD (H1 then M6) and REV (M6 then H1) composition on HistoryCell fn#1!
        for (order in listOf("FWD", "REV")) {
            val doc = HbcDocument.parse(bundle.copyOf())
            val sids = doc.resolveStringIds(strings.toSet())
            doc.indexWantedFunctions(setOf(sids.getValue(""), sids.getValue("dispatchFn")))
            if (order == "FWD") {
                patchMetaProps.invoke(ChatGhostRewriter, doc, sids, "GhostTest")
                patchVideoFocus.invoke(VideoPlaybackRewriter, doc, sids, HermesMutation.VideoPlaybackControl())
            } else {
                patchVideoFocus.invoke(VideoPlaybackRewriter, doc, sids, HermesMutation.VideoPlaybackControl())
                patchMetaProps.invoke(ChatGhostRewriter, doc, sids, "GhostTest")
            }

            val hcMeta = doc.readFunctionMeta(1)
            assertEquals(59, hcMeta.frameSize, "[$order] HistoryCell frameSize must stay 59.")
            val hcCode = doc.copySlice(hcMeta.codeOffset, hcMeta.codeSize)
            HbcValidator.validateFunction(doc, hcCode, hcMeta.frameSize, hcMeta.highestReadCacheIndex)

            // H1: Verify NewArray expanded 12 -> 13 and PutOwnByIndex index 12 exists!
            var foundNewArray13 = false
            var foundPutIdx12 = false
            var p = 0
            while (p < hcCode.size) {
                if (hcCode[p] == HbcOpcodes.OP_NEW_ARRAY && HbcOpcodes.readU16Le(hcCode, p + 2) == 13) {
                    foundNewArray13 = true
                }
                if (hcCode[p] == HbcOpcodes.OP_DEFINE_OWN_BY_INDEX && (hcCode[p + 3].toInt() and 0xff) == 12) {
                    foundPutIdx12 = true
                }
                p += HbcOpcodes.stepInstruction(hcCode, p, hcCode.size)
            }
            assertTrue(foundNewArray13, "[$order] H1 must expand HistoryCell useMemo deps NewArray 12 -> 13.")
            assertTrue(foundPutIdx12, "[$order] H1 must store canonical_uid into deps[12].")

            // M6: Verify HistoryCell videoPlaybackEnabled guard references RNFBConfigModule + videoPlaybackEnabled!
            assertTrue(
                HbcDecoder.containsAllStringRefs(hcCode, listOf(sids.getValue("RNFBConfigModule"), sids.getValue("videoPlaybackEnabled"))),
                "[$order] M6 must guard HistoryCell video focus check on RNFBConfigModule['videoPlaybackEnabled'].",
            )
        }

        // H2: Verify ensureUniversalDispatcher emits OP_DEL_BY_VAL (0x4b) to release M.set[momentUid].
        val dispDoc = HbcDocument.parse(bundle.copyOf())
        val dispSids = dispDoc.resolveStringIds(strings.toSet())
        val ensureDisp = ChatGhostRewriter::class.java.getDeclaredMethod(
            "ensureUniversalDispatcher",
            HbcDocument::class.java,
            Map::class.java,
            FunctionMeta::class.java,
            String::class.java,
        )
        ensureDisp.isAccessible = true
        ensureDisp.invoke(ChatGhostRewriter, dispDoc, dispSids, dispDoc.readFunctionMeta(2), "GhostTest")
        val dispMeta = dispDoc.readFunctionMeta(2)
        val dispCode = dispDoc.copySlice(dispMeta.codeOffset, dispMeta.codeSize)
        assertTrue(dispCode.contains(0x4b.toByte()), "H2 universal dispatcher must emit OP_DEL_BY_VAL (0x4b) to delete M.set[momentUid].")
        HbcValidator.validateFunction(dispDoc, dispCode, dispMeta.frameSize, dispMeta.highestReadCacheIndex)
    }

    @Test
    fun `H7 CommandChannel wires live config sync with PutByVal on synthetic MainNavigator fixture`() {
        val strings = listOf(
            "MainNavigator", "",
            "useNavigationContainerRef", "useAuthState", "useNavigationMode", "main_navigation",
            "active", "incrementSessionCount", "AppState", "addEventListener",
            "VolumeKeyEvent", "VolumeKeyModule", "remove", "DeviceEventEmitter", "addListener", "NativeModules",
            "type", "key", "value", "navigate", "reset", "config", "lock", "fauxFlash",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
            "HomeTabs", "ConversationStack", "Home", "data", "set", "getCurrentRoute", "name",
            "isReady", "current", "dispatch", "CommonActions", "goBack", "length", "routes", "index",
            "getRootState", "canGoBack", "params", "object", "string", "boolean", "number", "function",
            "scrollToHistory", "History", "openSettings", "LocketPatches", "LocketBridge", "emit",
            "markAsRead", "markMomentAsViewed", "friendsMinusHidden", "deletedMoment", "cellular",
            "JSON", "parse", "stringify", "globalThis",
            "friends", "moments", "conversations", "chat", "commands", "locket", ":", "[]",
            "Object", "values", "slice", "authUserId", "hiddenFriendUids", "total", "uid", "items",
            "draft", "drafts", "POSTCAPTURE", "caption", "draftId", "id",
            "setTextCaption", "setMediaToUpload", "goToCaptureStage",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // fn#1: AppState handler closure (paramCount=2, contains "active", "incrementSessionCount")
        val handlerCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, sid("active").toByte(), 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 2, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 1, sid("incrementSessionCount").toByte(),
            HbcOpcodes.OP_RET, 3,
        )

        // fn#2: AppState useEffect closure (paramCount=1, loads env[1][3] -> AppState, addEventListener, and env[0][4] handler)
        val effectCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 1,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 3, // rnModEnvSlot = 3
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, sid("AppState").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 2, sid("addEventListener").toByte(),
            HbcOpcodes.OP_GET_ENVIRONMENT, 4, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 5, 4, 4, // handlerEnvSlot = 4
            HbcOpcodes.OP_CALL3, 0, 3, 2, 5, 5,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#0: MainNavigator (useNavigationContainerRef -> Call1 -> StoreToEnv slot 2, CreateClosure fn#1 -> StoreToEnv slot 4, CreateClosure fn#2)
        val mainNavCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, sid("useNavigationContainerRef").toByte(),
            HbcOpcodes.OP_CALL1, 3, 2, 1,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 2, 3, // navRefEnvSlot = 2
            HbcOpcodes.OP_GET_BY_ID_SHORT, 4, 1, 2, sid("useAuthState").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 1, 3, sid("useNavigationMode").toByte(),
            HbcOpcodes.OP_LOAD_CONST_STRING, 6, sid("main_navigation").toByte(), 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 7, 0, 1, 0, // fn#1 handler
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 4, 7, // handlerEnvSlot = 4
            HbcOpcodes.OP_CREATE_CLOSURE, 8, 0, 2, 0, // fn#2 effect
            HbcOpcodes.OP_RET, 8,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "VolumeKeyEvent", "main_navigation", "config"),
            functions = listOf(
                SyntheticFunction(nameId = sid("MainNavigator"), code = mainNavCode, paramCount = 1, frameSize = 20),
                SyntheticFunction(nameId = sid(""), code = handlerCode, paramCount = 2, frameSize = 8),
                SyntheticFunction(nameId = sid(""), code = effectCode, paramCount = 1, frameSize = 16),
            ),
        )

        val res = HermesPatcher.patch(bundle, HermesMutation.CommandChannel)
        assertValidSha1Footer(res.bytes)
        assertEquals(2, res.appliedSites.size)

        val doc = HbcDocument.parse(res.bytes)
        val handlerMeta = doc.readFunctionMeta(1)
        val handlerPatched = doc.copySlice(handlerMeta.codeOffset, handlerMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(handlerPatched, listOf(sid("config"), sid("RNFBConfigModule"))),
            "CommandChannel handler must handle live 'config' updates on RNFBConfigModule (H7).",
        )
        assertTrue(handlerPatched.contains(HbcOpcodes.OP_PUT_BY_VAL), "CommandChannel 'config' branch must write RNFBConfigModule[key] via PutByVal.")
        HbcValidator.validateFunction(doc, handlerPatched, handlerMeta.frameSize, handlerMeta.highestReadCacheIndex)

        val effectMeta = doc.readFunctionMeta(2)
        HbcValidator.validateFunction(doc, doc.copySlice(effectMeta.codeOffset, effectMeta.codeSize), effectMeta.frameSize, effectMeta.highestReadCacheIndex)
    }

    @Test
    fun `M4 and M5 cover KeepHolidayCaptions plus UnlockOverlays FWD and REV and StreakNudgeSilencer calendarMinimumStreakVisualizationCount`() {
        // 1. M4: KeepHolidayCaptions + UnlockAllCaptionOverlays in BOTH FWD and REV orders on synthetic isItemEnabled.
        val overlayStrings = listOf(
            "isItemEnabled",
            "parseAndroidOverlayItemsEnabled", "local", "source", "caption", "type", "has",
            "startDate", "endDate", "dailyStartHour",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
            "android_overlay_items_enabled",
        )
        fun osid(s: String): Int = overlayStrings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        val isItemEnabledCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 1, osid("parseAndroidOverlayItemsEnabled").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 0, 2, osid("source").toByte(),
            HbcOpcodes.OP_LOAD_CONST_STRING, 4, osid("local").toByte(), 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 5, 1, 9, // supportedLocalTypes env slot = 9
            HbcOpcodes.OP_GET_BY_ID_SHORT, 6, 5, 3, osid("has").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 7, 0, 4, osid("caption").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 8, 7, 5, osid("type").toByte(),
            // Date-window checks strictly AFTER source === "local"
            HbcOpcodes.OP_GET_BY_ID_SHORT, 9, 0, 6, osid("startDate").toByte(),
            HbcOpcodes.OP_GET_BY_ID_SHORT, 10, 0, 7, osid("endDate").toByte(),
            HbcOpcodes.OP_LOAD_CONST_TRUE, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val overlayBundle = buildBundle(
            strings = overlayStrings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "android_overlay_items_enabled", "local"),
            functions = listOf(
                SyntheticFunction(nameId = osid("isItemEnabled"), code = isItemEnabledCode, paramCount = 2, frameSize = 18),
            ),
        )
        val fwd = HermesPatcher.patch(
            overlayBundle,
            listOf(
                HermesMutation.UnlockAllCaptionOverlays("android_overlay_items_enabled"),
                HermesMutation.KeepHolidayCaptions("isItemEnabled"),
            ),
        )
        val rev = HermesPatcher.patch(
            overlayBundle,
            listOf(
                HermesMutation.KeepHolidayCaptions("isItemEnabled"),
                HermesMutation.UnlockAllCaptionOverlays("android_overlay_items_enabled"),
            ),
        )
        for ((tag, res) in listOf("FWD" to fwd, "REV" to rev)) {
            assertValidSha1Footer(res.bytes)
            assertEquals(2, res.appliedSites.size, "[$tag] Expected 2 applied sites on isItemEnabled.")
            val doc = HbcDocument.parse(res.bytes)
            val meta = doc.readFunctionMeta(0)
            HbcValidator.validateFunction(doc, doc.copySlice(meta.codeOffset, meta.codeSize), meta.frameSize, meta.highestReadCacheIndex)
        }

        // 2. M5: StreakNudgeSilencer populates calendarMinimumStreakVisualizationCount in getStreakConfig.
        val streakStrings = listOf(
            "getAvailableNotificationSettings", "getStreakConfig",
            "androidNotificationPreferences", "new_rollcall_posts", "live_activities", "rollcall_prompt",
            "new_moments", "memory_moments", "daily_reminder",
            "streak_config", "enabled", "enableStreakRecord", "minimumDisplayCount",
            "widgetStreakVisibilitySettingEnabled", "calendarMinimumStreakVisualizationCount",
            "streak_count",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
        )
        fun ssid(s: String): Int = streakStrings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        val notifPrefsCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, ssid("androidNotificationPreferences").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, ssid("new_rollcall_posts").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, ssid("live_activities").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, ssid("rollcall_prompt").toByte(), 0,
            HbcOpcodes.OP_NEW_OBJECT, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val streakCfgCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, ssid("streak_config").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 1, ssid("enabled").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, ssid("enableStreakRecord").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, ssid("minimumDisplayCount").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 4, ssid("widgetStreakVisibilitySettingEnabled").toByte(), 0,
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, ssid("calendarMinimumStreakVisualizationCount").toByte(), 0,
            HbcOpcodes.OP_NEW_OBJECT, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val streakBundle = buildBundle(
            strings = streakStrings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "streak_config", "streak_count"),
            functions = listOf(
                SyntheticFunction(nameId = ssid("getAvailableNotificationSettings"), code = notifPrefsCode, frameSize = 8),
                SyntheticFunction(nameId = ssid("getStreakConfig"), code = streakCfgCode, frameSize = 8),
            ),
        )
        val streakRes = HermesPatcher.patch(
            streakBundle,
            HermesMutation.StreakNudgeSilencer(configKey = "streak_count", hideStreakCountersDefault = true),
        )
        assertValidSha1Footer(streakRes.bytes)
        assertEquals(2, streakRes.appliedSites.size)
        val streakDoc = HbcDocument.parse(streakRes.bytes)
        val cfgMeta = streakDoc.readFunctionMeta(1)
        val cfgCode = streakDoc.copySlice(cfgMeta.codeOffset, cfgMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(cfgCode, listOf(ssid("calendarMinimumStreakVisualizationCount"), ssid("minimumDisplayCount"))),
            "M5 getStreakConfig stub must populate calendarMinimumStreakVisualizationCount.",
        )
        HbcValidator.validateFunction(streakDoc, cfgCode, cfgMeta.frameSize, cfgMeta.highestReadCacheIndex)
    }

    @Test
    fun `VideoMoment synthetic fixture emits collapsable-false touch catcher, TouchableOpacity speakerBadge, and mute toggle`() {
        val strings = listOf(
            "", "videosBeingCachedAtom", "VideoMoment", "cacheVideoAsync", "purgeVideoCache",
            "cacheSizeMB", "videoUrl", "thumbnailUrl", "shouldVideoPlay", "isLocalMoment",
            "onPlaybackStateChanged", "disableFocus", "size", "style", "cameraWidth", "appWidth",
            "useState", "useEffect", "useMemo", "useCallback", "onLoad", "View", "Text", "jsxs", "jsx",
            "children", "uri", "paused", "muted", "Video loading error",
            "TouchableOpacity", "activeOpacity", "hitSlop", "onPress", "collapsable",
            "position", "absolute", "top", "left", "right", "bottom",
            "onTouchStart", "onTouchEnd", "pointerEvents", "none", "width", "height",
            "borderRadius", "backgroundColor", "borderWidth", "borderColor",
            "justifyContent", "alignItems", "flexDirection", "row", "center",
            "marginLeft", "marginRight", "borderStyle", "solid",
            "borderLeftWidth", "borderRightWidth", "borderTopWidth", "borderBottomWidth",
            "borderLeftColor", "borderRightColor", "borderTopColor", "borderBottomColor", "transparent",
            "transform", "rotate", "45deg", "-45deg",
            "rgba(0, 0, 0, 0.25)", "rgba(255, 255, 255, 0.2)", "#FFFFFF",
            "nativeEvent", "pageX", "pageY", "locationX", "locationY", "timestamp", "number",
            "Date", "now", "Math", "abs", "round",
            "videoPlaybackEnabled", "autoPlay", "VOLUME_MUTED", "cellular", "always", "off",
            "audioTracks", "length", "sound", "volume", "hasAudio", "duration",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
            "globalThis",
        )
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
        fun createClosure(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_CLOSURE, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )
        fun createGenClosure(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )
        fun createGen(dst: Int, env: Int, fnIdx: Int) = byteArrayOf(
            HbcOpcodes.OP_CREATE_GENERATOR, dst.toByte(), env.toByte(), (fnIdx and 0xff).toByte(), (fnIdx ushr 8).toByte(),
        )

        // fn#1: getVideoBufferConfig (paramCount=1, refs cacheSizeMB) -> repurposed to onTouchStart
        val bufCfgCode = byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 0) +
            putNewOwnShort(0, 0, "cacheSizeMB") +
            byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#3: focusEffect
        val focusEffectCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#4 -> fn#5 -> fn#6 -> fn#7 (_cacheVideoAsync generator)
        val loadEffectCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) + createClosure(0, 0, 5) + byteArrayOf(HbcOpcodes.OP_RET, 0)
        val loadVideoCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) + createGenClosure(0, 0, 6) + byteArrayOf(HbcOpcodes.OP_RET, 0)
        val cacheWrapCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) + createGen(0, 0, 7) + byteArrayOf(HbcOpcodes.OP_RET, 0)
        val cacheGenCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 3,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 2, // isLocalSlot = 2
            HbcOpcodes.OP_JMP_TRUE, 11, 2, // jumps over two 4B loadStr = 8B + 3B = 11 -> CompleteGenerator
        ) + loadStr(3, "Video loading error") + loadStr(4, "VideoMoment") + byteArrayOf(
            HbcOpcodes.OP_COMPLETE_GENERATOR,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#8: onLoad closure
        val onLoadCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#9: style-array useMemo closure () => [env[11]] -> repurposed to onPressMute!
        val styleArrMemoCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 3,
            HbcOpcodes.OP_NEW_ARRAY, 2, 1, 0,
            HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 2, 1, 0,
            HbcOpcodes.OP_RET, 2,
        )

        // fn#10: source { uri } useMemo closure -> repurposed to onTouchEnd!
        val srcMemoCode = byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 0,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 0,
        ) + putNewOwnShort(0, 2, "uri") + byteArrayOf(HbcOpcodes.OP_RET, 0)

        // fn#2: VideoMoment inner component
        val vmCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 10,
            HbcOpcodes.OP_LOAD_PARAM, 1, 1,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 11,
            HbcOpcodes.OP_GET_ENVIRONMENT, 12, 0,
        ) + getByIdShort(2, 1, 1, "videoUrl") + byteArrayOf(
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 10, 0, 2, // videoUrlSlot = 0
        ) + getByIdShort(3, 1, 2, "shouldVideoPlay") + byteArrayOf(
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 10, 1, 3, // shouldPlaySlot = 1
        ) + getByIdShort(4, 1, 3, "isLocalMoment") + byteArrayOf(
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 10, 2, 4, // isLocalSlot = 2
        ) + getByIdShort(5, 1, 4, "size") + byteArrayOf(
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 10, 3, 5, // sizeEnvSlot = 3
        ) + getByIdShort(6, 1, 5, "style") +
            getByIdShort(7, 1, 6, "thumbnailUrl") +
            getByIdShort(7, 1, 7, "onPlaybackStateChanged") +
            getByIdShort(8, 12, 8, "cameraWidth") +
            // reactReg = r12
            getByIdShort(9, 12, 9, "useState") +
            // First useEffect (focusEffect fn#3)
            getByIdShort(9, 12, 10, "useEffect") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 13, 1, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 3, 0,
            ) + createClosure(14, 10, 3) + byteArrayOf(
                HbcOpcodes.OP_CALL3, 14, 9, 11, 14, 13,
            ) +
            // Second useEffect (loadEffect fn#4)
            getByIdShort(9, 12, 11, "useEffect") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 13, 2, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 2, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 4, 1,
            ) + createClosure(14, 10, 4) + byteArrayOf(
                HbcOpcodes.OP_CALL3, 14, 9, 11, 14, 13,
            ) +
            // onLoad useCallback (fn#8) -> dst r15
            getByIdShort(9, 12, 12, "useCallback") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 13, 1, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 3, 0,
            ) + createClosure(14, 10, 8) + byteArrayOf(
                HbcOpcodes.OP_CALL3, 15, 9, 11, 14, 13,
            ) +
            // bufferConfig useMemo (loads bufferCfgModSlot = 13)
            getByIdShort(9, 12, 13, "useMemo") + byteArrayOf(
                HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 14, 12, 13,
                HbcOpcodes.OP_NEW_ARRAY, 13, 0, 0,
                HbcOpcodes.OP_CALL3, 16, 9, 11, 14, 13,
            ) +
            // style-array useMemo (fn#9)
            getByIdShort(9, 12, 14, "useMemo") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 13, 1, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 6, 0,
            ) + createClosure(14, 10, 9) + byteArrayOf(
                HbcOpcodes.OP_CALL3, 17, 9, 11, 14, 13,
            ) +
            // source { uri } useMemo (fn#10)
            getByIdShort(9, 12, 15, "useMemo") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 13, 1, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 13, 2, 0,
            ) + createClosure(14, 10, 10) + byteArrayOf(
                HbcOpcodes.OP_CALL3, 18, 9, 11, 14, 13,
            ) +
            // Root <View> JSX
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 19, 12, 7) + // jsxModSlot = 7
            getByIdShort(19, 19, 16, "jsxs") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 20, 12, 3) + // rnModSlot = 3
            getByIdShort(20, 20, 17, "View") +
            byteArrayOf(HbcOpcodes.OP_NEW_OBJECT, 21) + // viewPropsReg = 21
            putNewOwnShort(21, 17, "style") +
            byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 22, 2, 0, // rootChildrenArrayReg = 22
                HbcOpcodes.OP_NEW_OBJECT, 23, // videoPropsReg = 23
            ) +
            putNewOwnShort(23, 15, "onLoad") +
            putNewOwnShort(23, 3, "paused") +
            putNewOwnShort(23, 3, "muted") +
            putNewOwnShort(23, 3, "disableFocus") +
            byteArrayOf(
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 22, 23, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 22, 23, 1,
            ) +
            putNewOwnShort(21, 22, "children") +
            byteArrayOf(
                HbcOpcodes.OP_CALL3, 0, 19, 11, 20, 21,
                HbcOpcodes.OP_RET, 0,
            )

        // fn#0: CJS module containing videosBeingCachedAtom, VideoMoment, cacheVideoAsync, purgeVideoCache
        val cjsCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) +
            loadStr(1, "videosBeingCachedAtom") +
            loadStr(1, "VideoMoment") +
            loadStr(1, "cacheVideoAsync") +
            loadStr(1, "purgeVideoCache") +
            createClosure(2, 0, 1) + // getVideoBufferConfig
            byteArrayOf(HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 13, 2) + // bufferCfgModSlot = 13
            createClosure(3, 0, 2) + // VideoMoment
            byteArrayOf(HbcOpcodes.OP_RET, 3)

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf(
                "RNFBConfigModule", "always", "off", "rgba(0, 0, 0, 0.25)", "rgba(255, 255, 255, 0.2)",
                "#FFFFFF", "45deg", "-45deg", "transparent",
            ),
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = cjsCode, paramCount = 1, frameSize = 10, environmentSize = 16),
                SyntheticFunction(nameId = sid(""), code = bufCfgCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = vmCode, paramCount = 2, frameSize = 40, environmentSize = 12),
                SyntheticFunction(nameId = sid(""), code = focusEffectCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = loadEffectCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = loadVideoCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = cacheWrapCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = cacheGenCode, paramCount = 1, frameSize = 18),
                SyntheticFunction(nameId = sid(""), code = onLoadCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = styleArrMemoCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = srcMemoCode, paramCount = 1, frameSize = 4),
            ),
        )

        val doc = HbcDocument.parse(bundle)
        val sids = doc.resolveStringIds(strings.toSet())
        doc.indexWantedFunctions(setOf(sids.getValue("")))
        val patchVmMod = VideoPlaybackRewriter::class.java.getDeclaredMethod(
            "patchVideoMomentSuite",
            HbcDocument::class.java,
            Map::class.java,
            HermesMutation.VideoPlaybackControl::class.java,
        )
        patchVmMod.isAccessible = true
        val reloc = patchVmMod.invoke(VideoPlaybackRewriter, doc, sids, HermesMutation.VideoPlaybackControl()) as RelocationResult
        assertEquals(7, reloc.sites.size, "patchVideoMomentModule must patch 7 sites including onPressMute.")
        assertTrue(reloc.sites.any { it.label.endsWith(":onPressMute") }, "Expected :onPressMute site.")

        // Validate all 7 patched functions with HbcValidator.
        for (site in reloc.sites) {
            val meta = doc.readFunctionMeta(site.functionIndex)
            HbcValidator.validateFunction(doc, doc.copySlice(meta.codeOffset, meta.codeSize), meta.frameSize, meta.highestReadCacheIndex)
        }

        // Verify VideoMoment (fn#2): children expanded 2 -> 5, collapsable=false catcher, TouchableOpacity speakerBadge, single pointerEvents="none" (only pausedBadge).
        val vmMeta = doc.readFunctionMeta(2)
        val vmPatched = doc.copySlice(vmMeta.codeOffset, vmMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                vmPatched,
                listOf(sid("collapsable"), sid("TouchableOpacity"), sid("activeOpacity"), sid("hitSlop"), sid("onPress")),
            ),
            "VideoMoment must emit collapsable=false touch catcher and TouchableOpacity speakerBadge.",
        )
        var foundNewArray5 = false
        var foundChild2 = false
        var foundChild3 = false
        var foundChild4 = false
        var pointerEventsPuts = 0
        var p = 0
        while (p < vmPatched.size) {
            if (vmPatched[p] == HbcOpcodes.OP_NEW_ARRAY && HbcOpcodes.readU16Le(vmPatched, p + 2) == 5) {
                foundNewArray5 = true
            }
            if (vmPatched[p] == HbcOpcodes.OP_DEFINE_OWN_BY_INDEX) {
                when (vmPatched[p + 3].toInt() and 0xff) {
                    2 -> foundChild2 = true
                    3 -> foundChild3 = true
                    4 -> foundChild4 = true
                }
            }
            val put = HbcDecoder.decodePutNewOwnById(vmPatched, p, vmPatched.size)
            if (put != null && put.stringId == sid("pointerEvents")) {
                pointerEventsPuts++
            }
            p += HbcOpcodes.stepInstruction(vmPatched, p, vmPatched.size)
        }
        assertTrue(foundNewArray5, "VideoMoment must expand root View children array 2 -> 5.")
        assertTrue(foundChild2 && foundChild3 && foundChild4, "VideoMoment must populate children [2], [3], and [4].")
        assertEquals(1, pointerEventsPuts, "Only pausedBadge should set pointerEvents='none'; TouchableOpacity speakerBadge must NOT set pointerEvents='none'.")

        // Verify fn#9 (onPressMute) toggles !mutedState (contains OP_NOT).
        val muteMeta = doc.readFunctionMeta(9)
        val muteCode = doc.copySlice(muteMeta.codeOffset, muteMeta.codeSize)
        assertTrue(muteCode.contains(HbcOpcodes.OP_NOT), "onPressMute (fn#33307) must negate mutedState via OP_NOT.")

        // Verify fn#10 (onTouchEnd) no longer contains brittle locationX corner math.
        val teMeta = doc.readFunctionMeta(10)
        val teCode = doc.copySlice(teMeta.codeOffset, teMeta.codeSize)
        assertFalse(
            HbcDecoder.containsAllStringRefs(teCode, listOf(sid("locationX"))),
            "onTouchEnd (fn#33312) must not use brittle locationX corner math.",
        )
    }

    @Test
    fun `KeepDeletedLockets synthetic fixture validates self-delete passthrough, mutators, and HistoryCell Deleted pill FWD and REV`() {
        val strings = listOf(
            "", "bow-tie", // 7-byte exclusive donor repurposed to "Deleted"
            "deleteMomentV2", "addDeletedMoments", "setDeletedMoments", "deletedMomentsInitTimestamp",
            "deletedMoments", "unsortedMoments", "filteredAndSorted", "momentsByFriend", "splice",
            "deleted_moment", "deletedMomentUids", "deleteMoment", "canonical_uid", "moments",
            "locket", ":", "VolumeKeyModule", "NativeModules", "__turboModuleProxy", "nativeModuleProxy", "addListener",
            "RNFBConfigModule", "getConstants", "JSON", "parse", "Object", "keys", "length", "string", "object",
            "default", "View", "Text", "jsx", "jsxs", "children", "style", "pointerEvents", "none",
            "position", "absolute", "top", "left", "flexDirection", "row", "alignItems", "center",
            "backgroundColor", "#d32f2f", "opacity", "borderRadius", "paddingHorizontal", "paddingVertical",
            "color", "#FFFFFF", "fontSize", "fontWeight", "700",
            // HistoryCell + GhostMode + VideoPlaybackControl anchors for FWD/REV composition:
            "currentMomentIndex", "shouldVideoPlay", "VideoMoment", "FadeInFastImage",
            "AbusiveContentPreview", "HistoryCellBottomData", "item", "androidVideoPlayerEnabled",
            "capture", "history", "videoPlaybackEnabled",
            "showGoldBadge", "showCelebrityBadge", "senderFirstName", "senderUserId", "itsMe", "captionOverlay",
            "group_id", "momentUid",
        )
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

        // fn#0: deleteMoment generator (frameSize=19, carries exception handler [14, 24) -> 24)
        val deleteMomentCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 2, 1,
        ) + getByIdShort(9, 2, 1, "canonical_uid") +
            loadStr(1, "deleteMomentV2") +
            loadStr(3, "addDeletedMoments") + byteArrayOf(
            HbcOpcodes.OP_RET, 9,
            HbcOpcodes.OP_CATCH, 4,
            HbcOpcodes.OP_RET, 4,
        )
        // Exception handler covers loadStr("deleteMomentV2")..Ret r9 -> Catch r4
        val excStart = 3 + 5 // after LoadParam(3) + GetByIdShort(5) = 8
        val excEnd = deleteMomentCode.size - 4 // right before Catch(2) + Ret(2)
        val excTarget = excEnd

        // fn#1 & fn#2: setDeletedMoments & addDeletedMoments mutator closures
        val mutatorCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 2, // draftEnvSlot = 2
        ) + getByIdShort(2, 1, 1, "deletedMoments") +
            getByIdShort(3, 1, 2, "unsortedMoments") +
            getByIdShort(3, 1, 3, "filteredAndSorted") +
            getByIdShort(3, 1, 4, "momentsByFriend") +
            getByIdShort(3, 2, 5, "splice") + byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#3: History reducer hosting fn#1 & fn#2
        val reducerCode = byteArrayOf(HbcOpcodes.OP_CREATE_ENVIRONMENT, 0) +
            loadStr(1, "setDeletedMoments") +
            loadStr(1, "addDeletedMoments") +
            loadStr(1, "deletedMomentsInitTimestamp") + byteArrayOf(
            HbcOpcodes.OP_CREATE_CLOSURE, 2, 0, 1, 0,
            HbcOpcodes.OP_CREATE_CLOSURE, 3, 0, 2, 0,
            HbcOpcodes.OP_RET, 3,
        )

        // fn#4: HistoryCell metadata closure for GhostMode composition
        val metaClosureCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 5,
        ) + getByIdShort(3, 2, 1, "group_id") + byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 7,
            HbcOpcodes.OP_NEW_OBJECT, 0,
        ) + putNewOwnShort(0, 2, "itsMe") +
            putNewOwnShort(0, 2, "showGoldBadge") +
            putNewOwnShort(0, 2, "showCelebrityBadge") +
            putNewOwnShort(0, 2, "senderFirstName") +
            putNewOwnShort(0, 2, "senderUserId") +
            putNewOwnShort(0, 2, "captionOverlay") + byteArrayOf(
            HbcOpcodes.OP_JMP_FALSE, 5, 3,
            HbcOpcodes.OP_RET, 0,
            HbcOpcodes.OP_RET, 0,
        )

        // fn#5: HistoryCell (frameSize=59) with Deleted badge + GhostMode metadataDeps + VideoPlaybackControl focus anchors
        val hcBytes = java.io.ByteArrayOutputStream()
        hcBytes.write(
            byteArrayOf(
                HbcOpcodes.OP_CREATE_ENVIRONMENT, 26,
                HbcOpcodes.OP_LOAD_PARAM, 1, 1,
                HbcOpcodes.OP_GET_ENVIRONMENT, 27, 0, // modEnvReg = 27
            ) + getByIdShort(2, 1, 1, "item") + // momentReg = 2
                getByIdShort(3, 2, 2, "canonical_uid") + byteArrayOf(
                HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 26, 19, 3,
            ) + getByIdShort(3, 1, 3, "currentMomentIndex") +
                getByIdShort(4, 1, 4, "shouldVideoPlay") +
                getByIdShort(5, 1, 5, "VideoMoment") +
                getByIdShort(6, 1, 6, "FadeInFastImage") +
                getByIdShort(7, 1, 7, "androidVideoPlayerEnabled") +
                // rnModSlot = 6 (.default.View), jsxModSlot = 7 (.jsx)
                byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 27, 6) +
                getByIdShort(8, 8, 8, "default") +
                getByIdShort(8, 8, 9, "View") +
                byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 27, 7) +
                getByIdShort(8, 8, 10, "jsx") +
                // shouldVideoPlay block (M6)
                byteArrayOf(
                    HbcOpcodes.OP_SUB, 8, 3, 4,
                    HbcOpcodes.OP_STRICT_EQ, 12, 4, 9,
                    HbcOpcodes.OP_JMP_FALSE, 11, 12,
                ) + loadStr(13, "capture") + byteArrayOf(
                    0x11, 12, 14, 13,
                    HbcOpcodes.OP_JMP_TRUE, 11, 12,
                ) + loadStr(13, "history") + byteArrayOf(
                    HbcOpcodes.OP_STRICT_EQ, 12, 14, 13,
                    // 12-item useMemo deps (H1)
                    HbcOpcodes.OP_NEW_ARRAY, 10, 12, 0,
                ),
        )
        for (i in 0 until 12) {
            hcBytes.write(byteArrayOf(HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 10, 1, i.toByte()))
        }
        hcBytes.write(
            byteArrayOf(
                HbcOpcodes.OP_CREATE_CLOSURE, 11, 26, 4, 0, // fn#4
                HbcOpcodes.OP_CALL3, 15, 5, 6, 11, 10,
            ) + getByIdShort(16, 27, 11, "AbusiveContentPreview") + byteArrayOf(
                HbcOpcodes.OP_NEW_ARRAY, 17, 2, 0, // cardChildrenReg = 17
                HbcOpcodes.OP_NEW_OBJECT, 18,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 17, 16, 0,
                HbcOpcodes.OP_DEFINE_OWN_BY_INDEX, 17, 15, 1,
            ) + putNewOwnShort(18, 17, "children") +
                getByIdShort(16, 27, 12, "HistoryCellBottomData") + byteArrayOf(
                HbcOpcodes.OP_RET, 18,
            ),
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("bow-tie", "RNFBConfigModule", "deleteMoment", "#d32f2f", "#FFFFFF", "700", "capture", "history"),
            functions = listOf(
                SyntheticFunction(
                    nameId = sid(""),
                    code = deleteMomentCode,
                    paramCount = 2,
                    frameSize = 19,
                    flags = 0x06,
                    exceptionHandlers = listOf(Triple(excStart, excEnd, excTarget)),
                ),
                SyntheticFunction(nameId = sid(""), code = mutatorCode, paramCount = 2, frameSize = 15),
                SyntheticFunction(nameId = sid(""), code = mutatorCode, paramCount = 2, frameSize = 15),
                SyntheticFunction(nameId = sid(""), code = reducerCode, paramCount = 1, frameSize = 10),
                SyntheticFunction(nameId = sid(""), code = metaClosureCode, paramCount = 1, frameSize = 4),
                SyntheticFunction(nameId = sid(""), code = hcBytes.toByteArray(), paramCount = 2, frameSize = 59),
            ),
        )

        // 1. Standalone KeepDeletedLockets pass
        val kdl = HermesPatcher.patch(bundle, HermesMutation.KeepDeletedLockets())
        assertValidSha1Footer(kdl.bytes)
        assertEquals(4, kdl.appliedSites.size, "KeepDeletedLockets must patch 4 sites (selfDelete + 2 mutators + HistoryCellBadge).")

        val kdlDoc = HbcDocument.parse(kdl.bytes)
        val deletedId = checkNotNull(kdlDoc.resolveStringIds(setOf("Deleted"))["Deleted"]) {
            "Expected 'bow-tie' donor to be repurposed in-place to 'Deleted'."
        }
        assertEquals(sid("bow-tie"), deletedId)

        // Verify deleteMoment (fn#0) preserved frameSize=19 and shifted its exception handler cleanly!
        val dmMeta = kdlDoc.readFunctionMeta(0)
        assertEquals(19, dmMeta.frameSize, "deleteMoment frameSize must stay 19.")
        val dmExc = HbcRelocator.readExceptionHandlers(kdlDoc, dmMeta)
        assertEquals(1, dmExc.size, "deleteMoment must retain its exception handler.")
        assertTrue(dmExc[0].first > excStart, "Exception handler start must shift past inserted 5-byte JmpLong stub.")
        HbcValidator.validateFunction(kdlDoc, kdlDoc.copySlice(dmMeta.codeOffset, dmMeta.codeSize), dmMeta.frameSize, dmMeta.highestReadCacheIndex, dmExc)

        // Verify both mutators (fn#1, fn#2) emit Immer deleted_moment=true & locket:Deleted: bridge call.
        for (mutIdx in listOf(1, 2)) {
            val mm = kdlDoc.readFunctionMeta(mutIdx)
            val mc = kdlDoc.copySlice(mm.codeOffset, mm.codeSize)
            assertTrue(
                HbcDecoder.containsAllStringRefs(
                    mc,
                    listOf(sid("deleteMoment"), sid("deletedMomentUids"), deletedId, sid("deleted_moment"), sid("VolumeKeyModule"), sid("addListener")),
                ),
                "Mutator fn#$mutIdx must handle self-delete bypass, deletedMomentUids, VolumeKeyModule bridge, and draft.moments[uid].deleted_moment.",
            )
            HbcValidator.validateFunction(kdlDoc, mc, mm.frameSize, mm.highestReadCacheIndex)
        }

        // Verify HistoryCell (fn#5) preserved frameSize=59 and expanded NewArray 2 -> 3 with crimson #d32f2f Deleted badge!
        val hcMeta = kdlDoc.readFunctionMeta(5)
        assertEquals(59, hcMeta.frameSize, "HistoryCell frameSize must stay 59.")
        val hcPatched = kdlDoc.copySlice(hcMeta.codeOffset, hcMeta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(hcPatched, listOf(deletedId, sid("#d32f2f"), sid("deleted_moment"), sid("pointerEvents"))),
            "HistoryCell must render top-left crimson Deleted badge.",
        )
        HbcValidator.validateFunction(kdlDoc, hcPatched, hcMeta.frameSize, hcMeta.highestReadCacheIndex)

        // 2. FWD & REV composition of KeepDeletedLockets + GhostMode + VideoPlaybackControl on HistoryCell (fn#5)!
        val patchMetaProps = ChatGhostRewriter::class.java.getDeclaredMethod(
            "patchHistoryCellMetadataProps",
            HbcDocument::class.java,
            Map::class.java,
            String::class.java,
        ).apply { isAccessible = true }
        val patchVideoFocus = VideoPlaybackRewriter::class.java.getDeclaredMethod(
            "patchHistoryCellVideoFocus",
            HbcDocument::class.java,
            Map::class.java,
            HermesMutation.VideoPlaybackControl::class.java,
        ).apply { isAccessible = true }

        for (order in listOf("FWD", "REV")) {
            val compDoc = HbcDocument.parse(bundle.copyOf())
            compDoc.repurposeExclusiveStringInPlace(listOf("bow-tie"), "Deleted", requireIdentifier = false)
            val compSids = compDoc.resolveStringIds((strings - "bow-tie" + "Deleted").toSet())
            compDoc.indexWantedFunctions(setOf(compSids.getValue("")))
            if (order == "FWD") {
                CommunityEnhancementsRewriter.applyKeepDeletedLockets(compDoc, compSids, HermesMutation.KeepDeletedLockets())
                patchMetaProps.invoke(ChatGhostRewriter, compDoc, compSids, "GhostTest")
                patchVideoFocus.invoke(VideoPlaybackRewriter, compDoc, compSids, HermesMutation.VideoPlaybackControl())
            } else {
                patchVideoFocus.invoke(VideoPlaybackRewriter, compDoc, compSids, HermesMutation.VideoPlaybackControl())
                patchMetaProps.invoke(ChatGhostRewriter, compDoc, compSids, "GhostTest")
                CommunityEnhancementsRewriter.applyKeepDeletedLockets(compDoc, compSids, HermesMutation.KeepDeletedLockets())
            }
            val finalHcMeta = compDoc.readFunctionMeta(5)
            assertEquals(59, finalHcMeta.frameSize, "[$order] Composed HistoryCell frameSize must stay 59.")
            val finalHcCode = compDoc.copySlice(finalHcMeta.codeOffset, finalHcMeta.codeSize)
            HbcValidator.validateFunction(compDoc, finalHcCode, finalHcMeta.frameSize, finalHcMeta.highestReadCacheIndex)
        }
    }

    @Test
    fun `InjectCaptionsPickerShortcuts synthetic OverlaySheet fixture is standalone idempotent and emits caption plus weather pills`() {
        val strings = listOf(
            "", "build-outline", // 13-byte exclusive donor repurposed standalone to "Akira Patches"
            "overlays_sheet_title", "contentContainerStyle", "sectionTitle", "sectionItemsContainer",
            "children", "View", "Text", "HapticPressable", "jsx", "jsxs", "style", "onPress",
            "RNFBConfigModule", "getConstants", "overlayItemsConfig", "weatherCaptionData",
            "VolumeKeyModule", "NativeModules", "__turboModuleProxy", "nativeModuleProxy", "addListener",
            "apply", "bind", "locket", ":", "open", "caption", "weather",
            "\u2728", " ", "Custom", "Captions", "\uD83D\uDCCD", "Weather", "&", "Location",
            "backgroundColor", "#2C2C2E", "borderRadius", "borderWidth", "borderColor", "#FFB800",
            "paddingHorizontal", "paddingVertical", "color", "#FFFFFF", "fontSize", "fontWeight", "700",
        )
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

        // fn#0: OverlaySheet render function (modEnv slots: 1=RN, 3=HapticPressable, 7=jsx, 9=styles)
        val overlaySheetCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 11, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 10,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 11, 1, // slotRn = 1
        ) + getByIdShort(2, 2, 1, "View") + byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 3, 11, 3, // slotHaptic = 3
        ) + getByIdShort(3, 3, 2, "HapticPressable") + byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 4, 11, 7, // slotJsx = 7
        ) + getByIdShort(4, 4, 3, "jsx") + byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 6, 11, 9, // slotStyles = 9
        ) + getByIdShort(6, 6, 4, "contentContainerStyle") +
            loadStr(7, "overlays_sheet_title") + byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 1,
            HbcOpcodes.OP_NEW_ARRAY, 5, 0, 0, // r5 = sections children
            // Overwrite r11 before PutNewOwnByIdShort 'children' (matching real OverlaySheet +0494)!
            HbcOpcodes.OP_MOV, 11, 10,
        ) + putNewOwnShort(1, 5, "children") + byteArrayOf(
            HbcOpcodes.OP_RET, 1,
        )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf(
                "build-outline", "RNFBConfigModule", "overlays_sheet_title",
                "\u2728", " ", "\uD83D\uDCCD", "&", "#2C2C2E", "#FFB800", "#FFFFFF", "700",
            ),
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = overlaySheetCode, paramCount = 2, frameSize = 24),
            ),
        )

        // Queue TWICE via patchTagged (mirroring CaptionOverlaysAndCopyPatch + FixWeatherLocationOverlaysPatch) with NO SettingsMenu patch!
        val res = HermesPatcher.patchTagged(
            bundle,
            listOf(
                TaggedMutation("UnlockOverlays", HermesMutation.InjectCaptionsPickerShortcuts),
                TaggedMutation("WeatherSpoofer", HermesMutation.InjectCaptionsPickerShortcuts),
            ),
        )
        assertValidSha1Footer(res.bytes)
        assertEquals(1, res.appliedSites.size, "InjectCaptionsPickerShortcuts must deduplicate cleanly to 1 applied site.")

        val postDoc = HbcDocument.parse(res.bytes)
        val akiraId = checkNotNull(postDoc.resolveStringIds(setOf("Akira Patches"))["Akira Patches"]) {
            "Standalone InjectCaptionsPickerShortcuts must repurpose 'build-outline' to 'Akira Patches'."
        }
        assertEquals(sid("build-outline"), akiraId)

        val meta = postDoc.readFunctionMeta(0)
        val patchedCode = postDoc.copySlice(meta.codeOffset, meta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                patchedCode,
                listOf(
                    akiraId,
                    sid("overlayItemsConfig"),
                    sid("weatherCaptionData"),
                    sid("VolumeKeyModule"),
                    sid("open"),
                    sid("caption"),
                    sid("weather"),
                    sid("Custom"),
                    sid("Captions"),
                    sid("Weather"),
                    sid("Location"),
                ),
            ),
            "Patched OverlaySheet must reference Akira Patches, config keys, VolumeKeyModule, and caption/weather pill strings.",
        )
        HbcValidator.validateFunction(postDoc, patchedCode, meta.frameSize, meta.highestReadCacheIndex)
    }

    @Test
    fun `SettingsMenuRewriter synthetic AccountManagementSheet fixture repurposes 13-byte donor to Akira Patches`() {
        val strings = listOf(
            "AccountManagementSheet",
            "flame-outline", // 13-byte exclusive donor repurposed to "Akira Patches"
            "credit-card-wireless-outline", // 29-byte exclusive donor repurposed to "com.locket.locket://x/extras"
            "ActivityIndicator", "betaFeaturesEnabled", "jsx", "Cell", "LocketVectorDrawable",
            "giftIcon", "ic_settings", "resourceName", "style", "icon", "title", "onPress",
            "Linking", "openURL", "bind",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }
        fun getByIdShort(dst: Int, obj: Int, cache: Int, s: String) = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, dst.toByte(), obj.toByte(), cache.toByte(), sid(s).toByte(),
        )

        // Build beta block first so we know its exact byte length for JmpFalse!
        val betaBlock = byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 6, 1, 2) +
            getByIdShort(6, 6, 3, "jsx") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 7, 1, 3) +
            getByIdShort(7, 7, 4, "Cell") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 8, 1, 4) +
            getByIdShort(8, 8, 5, "LocketVectorDrawable") +
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 9, 1, 5) +
            getByIdShort(9, 9, 6, "giftIcon") +
            byteArrayOf(HbcOpcodes.OP_CALL3, 10, 6, 2, 7, 9) // rUndef=2, rBetaOut=10

        val amsCode = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0, // rEnvBase = 1
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 2, // rUndef = 2
            HbcOpcodes.OP_NEW_ARRAY, 3, 4, 0, // rMemoArr = 3
            HbcOpcodes.OP_LOAD_CONST_ZERO, 4, // rSlotReg = 4
            // ActivityIndicator -> rnSlot = 1
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 5, 1, 1,
        ) + getByIdShort(5, 5, 1, "ActivityIndicator") +
            // betaFeaturesEnabled() -> Call1 -> JmpFalse over betaBlock
            byteArrayOf(HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 5, 1, 6) +
            getByIdShort(5, 5, 2, "betaFeaturesEnabled") +
            byteArrayOf(
                HbcOpcodes.OP_CALL1, 5, 5, 2,
                HbcOpcodes.OP_JMP_FALSE, (3 + betaBlock.size).toByte(), 5,
            ) + betaBlock + byteArrayOf(
                // Memo store: PutByVal r3, r4, r10; Mov r11, r10
                HbcOpcodes.OP_PUT_BY_VAL, 3, 4, 10,
                HbcOpcodes.OP_MOV, 11, 10,
                HbcOpcodes.OP_RET, 11,
            )

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("flame-outline", "credit-card-wireless-outline"),
            functions = listOf(
                SyntheticFunction(nameId = sid("AccountManagementSheet"), code = amsCode, paramCount = 1, frameSize = 32),
            ),
        )

        val res = HermesPatcher.patch(bundle, HermesMutation.InjectSettingsRowInAccountManagementSheet())
        assertValidSha1Footer(res.bytes)
        assertEquals(1, res.appliedSites.size)
        assertEquals("InjectSettingsRowInAccountManagementSheet(Akira Patches)", res.appliedSites.single().label)

        val postDoc = HbcDocument.parse(res.bytes)
        val akiraId = checkNotNull(postDoc.resolveStringIds(setOf("Akira Patches"))["Akira Patches"]) {
            "Expected 13-byte 'flame-outline' donor to be repurposed in-place to 'Akira Patches'."
        }
        assertEquals(sid("flame-outline"), akiraId)
        val urlId = checkNotNull(postDoc.resolveStringIds(setOf("com.locket.locket://x/extras"))["com.locket.locket://x/extras"]) {
            "Expected deep link donor to be repurposed in-place."
        }
        assertEquals(sid("credit-card-wireless-outline"), urlId)

        val meta = postDoc.readFunctionMeta(0)
        val patchedCode = postDoc.copySlice(meta.codeOffset, meta.codeSize)
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedCode, listOf(akiraId, urlId, sid("Linking"), sid("openURL"))),
            "Patched AccountManagementSheet must wire Akira Patches title and Linking.openURL deep link.",
        )
        HbcValidator.validateFunction(postDoc, patchedCode, meta.frameSize, meta.highestReadCacheIndex)
    }

    @Test
    fun `C1 matchLoadConstString returns null on non-match and C2 HbcValidator rejects live register in Call3 outgoing window`() {
        // 1. C1: HbcDecoder.matchLoadConstString returns null on non-match, 4 on short match, 6 on long match.
        val probeStrings = listOf("hostname", "open.spotify.com", "youtube.com")
        val getByIdCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 1, 0, 0, // GetByIdShort r2, r1, "hostname"
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, 1, 0,  // LoadConstString r3, "open.spotify.com" (id=1)
            HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX, 4, 2, 0, 0, 0, // LoadConstStringLongIndex r4, "youtube.com" (id=2)
            HbcOpcodes.OP_RET, 2,
        )
        assertEquals(null, HbcDecoder.matchLoadConstString(getByIdCode, 0, 1), "Non-LoadConstString opcode must return null.")
        assertEquals(null, HbcDecoder.matchLoadConstString(getByIdCode, 5, 2), "Mismatched string ID must return null.")
        assertEquals(4, HbcDecoder.matchLoadConstString(getByIdCode, 5, 1), "Matching OP_LOAD_CONST_STRING must return 4.")
        assertEquals(6, HbcDecoder.matchLoadConstString(getByIdCode, 9, 2), "Matching OP_LOAD_CONST_STRING_LONG_INDEX must return 6.")

        // 2. C2: HbcValidator must reject a non-dst register inside Call3's outgoing window [frameSize-9, frameSize) read before write.
        val badCall3Code = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 7, 42,      // r7 is inside [16 - 9, 16) = [7, 16)
            HbcOpcodes.OP_CALL3, 1, 0, 0, 0, 0,         // Call3 clobbers [7, 16)
            HbcOpcodes.OP_RET, 7,                        // Reads clobbered r7 -> must fail validation!
        )
        val goodCall3Code = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_LOAD_CONST_UINT8, 7, 42,
            HbcOpcodes.OP_CALL3, 1, 0, 0, 0, 0,
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 7,       // Overwrites r7 before reading -> valid
            HbcOpcodes.OP_RET, 7,
        )
        val syntheticDoc = HbcDocument.parse(
            buildBundle(
                strings = probeStrings,
                functions = listOf(
                    SyntheticFunction(nameId = 0, code = goodCall3Code, paramCount = 1, frameSize = 16),
                ),
            ),
        )
        assertFailsWith<IllegalArgumentException>("HbcValidator must reject live register inside Call3 outgoing window (C2).") {
            HbcValidator.validateFunction(syntheticDoc, badCall3Code, frameSize = 16, highestReadCacheIndex = 0)
        }
        HbcValidator.validateFunction(syntheticDoc, goodCall3Code, frameSize = 16, highestReadCacheIndex = 0)
    }

    @Test
    fun `C1 SpoofMusicCaption splices isValidMusicUrl trampoline strictly after GetById hostname on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val result = HermesPatcher.patch(rawBundle, HermesMutation.SpoofMusicCaption())
        assertValidSha1Footer(result.bytes)

        val doc = HbcDocument.parse(result.bytes)
        val urlSite = result.appliedSites.single { it.label.endsWith(":isValidMusicUrl") }
        val meta = doc.readFunctionMeta(urlSite.functionIndex)
        val code = doc.copySlice(meta.codeOffset, meta.codeSize)
        val exc = HbcRelocator.readExceptionHandlers(doc, meta)
        HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)

        val ids = doc.resolveStringIds(setOf("hostname", "youtube", "soundcloud", "spotify.com"))
        val hostnameId = ids.getValue("hostname")
        val youtubeId = ids.getValue("youtube")
        val soundcloudId = ids.getValue("soundcloud")

        var hostnameGetPc = -1
        var trampolineJmpPc = -1
        var youtubeLoadPc = -1
        var soundcloudLoadPc = -1
        var pc = 0
        while (pc < code.size) {
            val op = code[pc]
            val len = HbcOpcodes.stepInstruction(code, pc, code.size)
            val g = HbcDecoder.decodeGetById(code, pc)
            if (g != null && g.stringId == hostnameId && hostnameGetPc < 0) {
                hostnameGetPc = pc
            }
            if (op == HbcOpcodes.OP_JMP_LONG && trampolineJmpPc < 0) {
                val target = HbcDecoder.decodeJump(code, pc, code.size)?.targetRelPc ?: -1
                if (target > pc) {
                    trampolineJmpPc = pc
                }
            }
            if (HbcDecoder.matchLoadConstString(code, pc, youtubeId) != null && youtubeLoadPc < 0) {
                youtubeLoadPc = pc
            }
            if (HbcDecoder.matchLoadConstString(code, pc, soundcloudId) != null && soundcloudLoadPc < 0) {
                soundcloudLoadPc = pc
            }
            pc += len
        }
        assertTrue(hostnameGetPc >= 0, "Expected GetById(..., 'hostname') in relocated isValidMusicUrl.")
        assertTrue(trampolineJmpPc > hostnameGetPc, "C1: isValidMusicUrl trampoline jump ($trampolineJmpPc) must be spliced AFTER GetById('hostname') ($hostnameGetPc).")
        assertTrue(youtubeLoadPc > hostnameGetPc && soundcloudLoadPc > hostnameGetPc, "C1: youtube ($youtubeLoadPc) and soundcloud ($soundcloudLoadPc) checks must appear after GetById('hostname') ($hostnameGetPc).")
    }
}
