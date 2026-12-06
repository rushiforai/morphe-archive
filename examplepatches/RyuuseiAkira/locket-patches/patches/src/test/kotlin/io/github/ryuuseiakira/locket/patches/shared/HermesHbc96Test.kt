// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/HermesHbc96Test.kt
// Kotlin / JUnit 5 test suite for the layered Hermes HBC v96 patching engine

package io.github.ryuuseiakira.locket.patches.shared

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.i32Le
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcAssembler
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.MomentSaveShareRewriter
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.Wave2FeaturesRewriter
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
            functions.add(SyntheticFunction(nameId = fnId, code = prefix + seq))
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
            functions = listOf(SyntheticFunction(nameId = 0, code = seq, useLargeHeader = true)),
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
            HbcOpcodes.OP_JMP_TRUE, 0x10, 0x01,
            0x73, 0x02, 0x04, 0x00,
            HbcOpcodes.OP_COMPLETE_GENERATOR, 0x5c, 0x00,
        )
        val longGenCode = byteArrayOf(
            HbcOpcodes.OP_START_GENERATOR,
            HbcOpcodes.OP_RESUME_GENERATOR, 0x00, 0x01,
            HbcOpcodes.OP_JMP_TRUE_LONG, 0x15, 0x00, 0x00, 0x00, 0x01,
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
        val constructBody = byteArrayOf(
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
            "propeller-3",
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
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val expectedSha256 = System.getenv("LOCKET_EXPECTED_SHA256")
        val rawBundle = bundlePath.readBytes()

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
            // Privacy / UI / Camera
            HermesMutation.GhostMomentManualView("android_mark_moment_as_viewed"),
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
            HermesMutation.FunctionEarlyReturn("captureScreenshot", byteArrayOf(HbcOpcodes.OP_LOAD_CONST_NULL, 0x00, HbcOpcodes.OP_RET, 0x00)),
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
                emojiCodePoints = Wave2FeaturesRewriter.parseEmojiCodePoints("❤️ 🔥 😂 😭 💀"),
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
            // Wave-4 Phase 3 patches (Streak & nudge silencer)
            HermesMutation.StreakNudgeSilencer("streak_count", hideStreakCountersDefault = false),
        )

        // Single-pass patch matching real Morphe finalize execution!
        val fullResult = HermesPatcher.patch(rawBundle, productionMutations)
        assertValidSha1Footer(fullResult.bytes)
        // Multi-site mutations: GhostMomentManualView (+4), EnableCameraRollVideoUpload (+3),
        // UpgradeCameraQualityAndVideoConfig (+1), UnlockMomentSavingAndSharing (+2),
        // GuardChatReadReceipts (+6, sharing ghostActionDispatcher with GhostMomentManualView),
        // UnlockUnsendAndDelete (+6), UnlockUnlimitedCaptions (+3), UnmirrorFrontCameraSelfie (+3),
        // UnlockCatchUpPreview (+1), ExactTimestamps (+3), AntiUnsend (+6), CopyText (+1),
        // VolumeZoomAndTimer (+5), StreakNudgeSilencer (+1) = +45 extra sites over productionMutations.size.
        assertEquals(productionMutations.size + 45, fullResult.appliedSites.size)

        // Verify all 20 Hermes-wired runtime option value keys + quick-reaction split strings resolve in the real bundle.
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
                    emojiCodePoints = Wave2FeaturesRewriter.parseEmojiCodePoints("👨‍👩‍👧‍👦 🫶 💯"),
                    pinOrder = false,
                ),
            ),
        )
        assertValidSha1Footer(skipConfirmResult.bytes)
        assertEquals(2 + 1 + 1 + 3 + 7 + 4 + 1, skipConfirmResult.appliedSites.size)

        // Verify 3-way composition on captureButtonOnPress (fn#52297) in reverse order too!
        val reverseComposition = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.FilterSnapshotFallbackCatch("Camera is not ready for a snapshot"),
                HermesMutation.BypassCaptureMethodTakePhoto("take_photo_api_levels"),
                HermesMutation.UnmirrorFrontCameraSelfie("is_mirrored"),
            ),
        )
        assertValidSha1Footer(reverseComposition.bytes)
        assertEquals(1 + 1 + 4, reverseComposition.appliedSites.size)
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
        val classic = Wave2FeaturesRewriter.parseEmojiCodePoints("❤️ 🔥 😂 😭 💀")
        assertEquals(5, classic.size)
        assertEquals(listOf(0x2764, 0xFE0F), classic[0].toList())
        assertEquals(listOf(0x1F525), classic[1].toList())
        assertEquals(listOf(0x1F602), classic[2].toList())

        // Contiguous + comma-separated + multi-codepoint ZWJ sequence ("👨‍💻" = Man + ZWJ + Laptop)
        val contiguousAndZwj = Wave2FeaturesRewriter.parseEmojiCodePoints("🔥💀,👨‍💻")
        assertEquals(3, contiguousAndZwj.size)
        assertEquals(listOf(0x1F525), contiguousAndZwj[0].toList())
        assertEquals(listOf(0x1F480), contiguousAndZwj[1].toList())
        assertEquals(listOf(0x1F468, 0x200D, 0x1F4BB), contiguousAndZwj[2].toList())

        assertFailsWith<IllegalArgumentException> {
            Wave2FeaturesRewriter.parseEmojiCodePoints(" ,  ")
        }
        assertFailsWith<IllegalArgumentException> {
            Wave2FeaturesRewriter.parseEmojiCodePoints("1 2 3 4 5 6 7 8 9 10")
        }
    }

    @Test
    fun `ZoomTapStops relocates getNextZoomValue with customizable JSON stop array loop and passes HbcValidator`() {
        val strings = listOf(
            "getNextZoomValue",
            "neutralZoom",
            "maxZoom",
            "string",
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
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        val result = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.ZoomTapStops("neutralZoom", defaultStops = listOf(0.5, 1.0, 3.0)),
                HermesMutation.ExactTimestamps("createdAtString", use24Hour = true, alwaysShowInChat = true),
            ),
        )
        assertValidSha1Footer(result.bytes)
        // ZoomTapStops (1) + ExactTimestamps (4: shortDateString, createdAtString, getShortDateString, conversationsStateReducer)
        assertEquals(5, result.appliedSites.size)
    }
}
