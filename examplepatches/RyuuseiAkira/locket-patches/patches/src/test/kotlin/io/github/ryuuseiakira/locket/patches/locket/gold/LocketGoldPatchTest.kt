// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/LocketGoldPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for consolidated LocketGoldPatch (Review Focus #3)

package io.github.ryuuseiakira.locket.patches.locket.gold

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketGoldPatchTest {

    @Test
    fun `patch metadata, category, default enabled state, compatibility, dependencies, and goldColor option are configured properly`() {
        assertEquals("Locket Gold & cosmetics", locketGoldPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, locketGoldPatch.category)
        assertTrue(locketGoldPatch.default)

        val compat = locketGoldPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)
        assertTrue(spoofSignaturePatch in locketGoldPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in locketGoldPatch.dependencies)
        assertTrue(locketGoldPatch.description?.contains("Toggle in Settings: Restart") == true)

        assertEquals(setOf("goldColor"), locketGoldPatch.options.keys)
        @Suppress("UNCHECKED_CAST")
        val colorOption = checkNotNull(locketGoldPatch.options["goldColor"] as? Option<String?>)
        assertEquals("#FFD871", HermesMutation.STOCK_GOLD_HEX)
        assertEquals(HermesMutation.STOCK_GOLD_HEX, colorOption.default)
        assertFalse(colorOption.required)
        assertEquals(HermesMutation.ALLOWED_GOLD_HEX_COLORS, colorOption.values?.values?.toSet())
    }

    @Test
    fun `default stock goldColor skips GOLD_COLOR feature and ReplaceGoldAccentColor mutation while applying UnlockGold, GoldRing, and GoldBadge`() {
        for (stockInput in listOf(null, HermesMutation.STOCK_GOLD_HEX, " #ffd871 ")) {
            val plan = buildLocketGoldExecutionPlan(stockInput)
            assertFalse(plan.applyCustomGoldColor, "Stock input '$stockInput' must not enable custom Gold colour.")
            assertEquals(
                listOf(PatchFeatureId.UNLOCK_GOLD, PatchFeatureId.GOLD_RING, PatchFeatureId.GOLD_BADGE),
                plan.appliedFeatures,
                "Stock input '$stockInput' must not mark PatchFeatureId.GOLD_COLOR applied.",
            )
            assertFalse(
                PatchFeatureId.GOLD_COLOR in plan.appliedFeatures,
                "PatchFeatureId.GOLD_COLOR must be skipped when goldColor is stock #FFD871.",
            )
            assertEquals(
                0,
                plan.mutations.count { it is HermesMutation.ReplaceGoldAccentColor },
                "Default stock #FFD871 must queue 0 ReplaceGoldAccentColor mutations.",
            )
            assertEquals(5, plan.mutations.size)
            assertTrue(plan.mutations.any { it is HermesMutation.ForceGoldAvatarRing && it.configKey == "withBorderInGold" })
            assertTrue(plan.mutations.any { it is HermesMutation.ForceSelfGoldBadge && it.configKey == "gold_badge_enabled" })
        }
    }

    @Test
    fun `non-stock allowed goldColor marks GOLD_COLOR applied and queues ReplaceGoldAccentColor`() {
        val pinkPlan = buildLocketGoldExecutionPlan(" #ff2d65 ")
        assertTrue(pinkPlan.applyCustomGoldColor)
        assertEquals(
            listOf(
                PatchFeatureId.UNLOCK_GOLD,
                PatchFeatureId.GOLD_RING,
                PatchFeatureId.GOLD_BADGE,
                PatchFeatureId.GOLD_COLOR,
            ),
            pinkPlan.appliedFeatures,
        )
        val replaceMutations = pinkPlan.mutations.filterIsInstance<HermesMutation.ReplaceGoldAccentColor>()
        assertEquals(1, replaceMutations.size)
        assertEquals("#FF2D65", replaceMutations.single().targetHex)
        assertEquals(6, pinkPlan.mutations.size)

        // Amber (#FFB800) is distinct from Stock Locket yellow (#FFD871) and must apply ReplaceGoldAccentColor.
        val amberPlan = buildLocketGoldExecutionPlan("#FFB800")
        assertTrue(amberPlan.applyCustomGoldColor)
        assertTrue(PatchFeatureId.GOLD_COLOR in amberPlan.appliedFeatures)
        assertEquals(
            "#FFB800",
            amberPlan.mutations.filterIsInstance<HermesMutation.ReplaceGoldAccentColor>().single().targetHex,
        )
    }

    @Test
    fun `goldColor option validator and execution planner reject invalid hex values`() {
        @Suppress("UNCHECKED_CAST")
        val colorOption = checkNotNull(locketGoldPatch.options["goldColor"] as? Option<String?>)
        val prev = colorOption.value
        try {
            colorOption.value = null
            assertEquals(null, colorOption.value)
            colorOption.value = "#FF2D65"
            assertEquals("#FF2D65", colorOption.value)
            colorOption.value = " #19f1ff "
            assertEquals(" #19f1ff ", colorOption.value)

            assertFailsWith<Exception> { colorOption.value = "#123456" }
            assertFailsWith<Exception> { colorOption.value = "not-a-hex" }
        } finally {
            colorOption.value = prev
        }

        assertFailsWith<IllegalArgumentException> { buildLocketGoldExecutionPlan("#123456") }
        assertFailsWith<IllegalArgumentException> { buildLocketGoldExecutionPlan("") }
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
