// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/UnlockGoldPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockGoldPatch (M14)

package io.github.ryuuseiakira.locket.patches.locket.gold

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockGoldPatchTest {

    @Test
    fun `patch metadata, category, default enabled state, compatibility, and dependencies are configured properly`() {
        assertEquals("Unlock Gold", unlockGoldPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, unlockGoldPatch.category)
        assertTrue(unlockGoldPatch.default)
        assertTrue(unlockGoldPatch.options.isEmpty())
        val compat = unlockGoldPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)
        assertTrue(spoofSignaturePatch in unlockGoldPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockGoldPatch.dependencies)
        assertTrue(unlockGoldPatch.description?.contains("Toggle in Settings: Restart") == true)
    }

    @Test
    fun `Unlock Gold GuardWithRNFBConfig mutations rewrite all 3 Gold targets cleanly on synthetic HBC v96 bundle`() {
        val strings = listOf(
            "androidGoldSubscriptionOverride",
            "GoldSubscriptionWatcher",
            "androidYearOfTheHorseIconEnabled",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
            "android_gold_subscription_override",
        )
        val stockFalse = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_FALSE, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val stockWatcher = byteArrayOf(
            HbcOpcodes.OP_NEW_OBJECT, 0x00,
            HbcOpcodes.OP_RET, 0x00,
        )
        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule", "android_gold_subscription_override"),
            functions = listOf(
                SyntheticFunction(nameId = 0, code = stockFalse, frameSize = 4),
                SyntheticFunction(nameId = 1, code = stockWatcher, frameSize = 4),
                SyntheticFunction(nameId = 2, code = stockFalse, frameSize = 4),
            ),
        )

        val mutations = listOf(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGoldSubscriptionOverride",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "GoldSubscriptionWatcher",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidYearOfTheHorseIconEnabled",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )

        val res = HermesPatcher.patch(bundle, mutations)
        assertValidSha1Footer(res.bytes)
        assertEquals(3, res.appliedSites.size)

        val doc = HbcDocument.parse(res.bytes)
        for (fnIdx in 0..2) {
            val meta = doc.readFunctionMeta(fnIdx)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(
                doc = doc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
                highestWriteCacheIndex = meta.highestWriteCacheIndex,
            )
            val expectedOp = if (fnIdx == 1) HbcOpcodes.OP_LOAD_CONST_NULL else HbcOpcodes.OP_LOAD_CONST_TRUE
            assertTrue(
                code.contains(expectedOp),
                "Expected stub return opcode 0x${(expectedOp.toInt() and 0xff).toString(16)} in fn#$fnIdx.",
            )
        }
    }
}
