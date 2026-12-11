package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.japaneseconversion.JAPANESE_CONVERSION_FEATURE_MARKER
import dev.jason.gboardpatches.patches.gboard.features.japaneseconversion.ZENZ_ASSETS
import dev.jason.gboardpatches.patches.gboard.features.japaneseconversion.gboardJapaneseConversionAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.japaneseconversion.gboardJapaneseConversionFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.japaneseime.JAPANESE_IME_HOOKS
import dev.jason.gboardpatches.patches.gboard.features.japaneseime.gboardJapaneseImeHooksBytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardJapaneseConversionPatchContractTest {
    @Test
    fun patchIsOptInAndPullsMarkerAssetsAndSharedHooks() {
        val patch = gboardJapaneseConversionPatch
        assertEquals("Japanese Conversion", patch.name)
        assertFalse(patch.default)
        assertTrue(patch.options.isEmpty())
        assertTrue(patch.dependencies.containsAll(listOf(
            gboardJapaneseConversionFeatureMarkerPatch,
            gboardJapaneseConversionAssetsPatch,
            gboardJapaneseImeHooksBytecodePatch,
        )))
        assertTrue(gboardJapaneseImeHooksBytecodePatch.dependencies.contains(gboardPatchesExtensionCarrierPatch))
        assertEquals("dev.jason.gboardpatches.feature.japanese_conversion", JAPANESE_CONVERSION_FEATURE_MARKER)
    }

    @Test
    fun sharedHooksRouteKeyEventsAndCandidateRowsThroughThePipeline() {
        assertEquals(
            RuntimeCallId.entries.filter { call -> call.name.startsWith("JAPANESE_IME_HOOKS_") }.toSet(),
            JAPANESE_IME_HOOKS.map { hook -> hook.call }.toSet(),
        )
        assertEquals(
            listOf(
                "Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->p(Lojj;)Z",
                "Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;" +
                    "->c(Ljava/util/List;Lozm;Z)V",
            ),
            JAPANESE_IME_HOOKS.map { hook -> hook.target.reference },
        )
    }

    @Test
    fun zenzAssetsMatchTheNativeBuildOutputs() {
        assertEquals(
            listOf("arm64-v8a/libgboardpatches_zenz.so", "zenz-v3.2-xsmall-q5_k_m.gguf"),
            ZENZ_ASSETS,
        )
    }

    @Test
    fun generatedInventoryPublishesThePatchAsDisabledByDefault() {
        val row = generatedPublishedPatches().single { row -> row.get("name").asString == "Japanese Conversion" }
        assertFalse(row.get("use").asBoolean)
    }
}
