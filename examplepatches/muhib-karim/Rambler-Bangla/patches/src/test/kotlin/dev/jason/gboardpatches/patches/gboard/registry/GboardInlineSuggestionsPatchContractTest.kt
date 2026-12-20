package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardInlineSuggestionsPatchContractTest {
    @Test
    fun inlineSuggestionsPublicPatchUsesExactMorpheMetadata() = assertGboardPublicPatch(
        gboardInlineSuggestionsFlagPatch,
        "Inline Suggestions",
        listOf(gboardPatchesExtensionCarrierPatch, gboardInlineSuggestionsFlagValuePatch, gboardInlineSuggestionsFeatureMarkerPatch),
    )

    @Test
    fun inlineSuggestionsMarkerProducerMatchesTheRuntimeConsumerExactly() = assertInlineMarkerRuntimeContract()

    @Test
    fun inlineSuggestionsRuntimeContractRejectsSiblingFeatureRedirect() = assertMutatedFails(
        runtimeMutate = {
            it.replaceFirst(
                Regex("""(featureKeys\.put\(\s*FLAG_INLINE_SUGGESTIONS,\s*GboardPatchesFeatureAvailability\.)FEATURE_INLINE_SUGGESTIONS"""),
                "$1FEATURE_GRAMMAR_CHECKER",
            )
        },
    )

    @Test
    fun inlineSuggestionsRuntimeContractRejectsOverloadMaskingBrokenZeroArgumentMap() = assertMutatedFails(
        runtimeMutate = { runtimeSource ->
            val broken = runtimeSource.replaceFirst(
                Regex("""(featureKeys\.put\(\s*FLAG_INLINE_SUGGESTIONS,\s*GboardPatchesFeatureAvailability\.)FEATURE_INLINE_SUGGESTIONS"""),
                "$1FEATURE_GRAMMAR_CHECKER",
            )
            val sig = "    private static Map<String, String> createFlagToFeatureKeyMap() {"
            val decoy = """
                private static Map<String, String> createFlagToFeatureKeyMap(String ignored) {
                    Map<String, String> featureKeys = new HashMap<String, String>();
                    featureKeys.put(
                            FLAG_INLINE_SUGGESTIONS,
                            GboardPatchesFeatureAvailability.FEATURE_INLINE_SUGGESTIONS);
                    return featureKeys;
                }

            """.trimIndent()
            val idx = broken.indexOf(sig).also { if (it < 0) throw AssertionError("Missing zero-argument runtime map factory") }
            broken.substring(0, idx) + decoy + broken.substring(idx)
        },
    )

    @Test
    fun inlineSuggestionsMarkerContractRejectsWrongMarkerLiteral() = assertMutatedFails(
        markerMutate = { it.replaceFirst(INLINE_MARKER, "dev.jason.gboardpatches.feature.grammar_checker") },
    )

    @Test
    fun inlineSuggestionsMarkerContractRejectsWrongMarkerCall() = assertMutatedFails(
        markerMutate = { it.replaceFirst("applyFeatureMarker(INLINE_SUGGESTIONS_FEATURE_MARKER_NAME)", "applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)") },
    )

    @Test
    fun inlineSuggestionsMarkerContractRejectsGuardedExecutableMarkerToken() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(INLINE_SUGGESTIONS_FEATURE_MARKER_NAME)",
                "        if (false) {\n            applyFeatureMarker(INLINE_SUGGESTIONS_FEATURE_MARKER_NAME)\n        }",
            )
        },
    )

    @Test
    fun inlineSuggestionsMarkerContractRejectsExtraExecutableMarkerToken() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(INLINE_SUGGESTIONS_FEATURE_MARKER_NAME)",
                "        applyFeatureMarker(INLINE_SUGGESTIONS_FEATURE_MARKER_NAME)\n        applyFeatureMarker(KEY_SHAPE_SELECTION_FEATURE_MARKER_NAME)",
            )
        },
    )

    @Test
    fun generatedInventoryKeepsTheInlineSuggestionsTargetOnlyAndEnabledByDefault() {
        assertPublishedInventoryRow("Inline Suggestions")
    }

    private fun read(path: String) = repoText(path, normalizeCrlf = false)

    private fun assertMutatedFails(markerMutate: (String) -> String = { it }, runtimeMutate: (String) -> String = { it }) {
        val m0 = read(INLINE_MARKER_PATH); val r0 = read(FEATURE_FLAGS_RUNTIME_PATH)
        val m1 = markerMutate(m0); val r1 = runtimeMutate(r0)
        assertTrue(m1 != m0 || r1 != r0)
        assertThrows(AssertionError::class.java) { assertInlineMarkerRuntimeContract(m1, read(FEATURE_AVAILABILITY_PATH), r1) }
    }

    private fun assertInlineMarkerRuntimeContract(
        markerSource: String = read(INLINE_MARKER_PATH),
        availabilitySource: String = read(FEATURE_AVAILABILITY_PATH),
        runtimeSource: String = read(FEATURE_FLAGS_RUNTIME_PATH),
    ) = assertFeatureFlagMarkerRuntimeContract(markerSource, availabilitySource, runtimeSource, INLINE_CONTRACT)

    private companion object {
        const val INLINE_MARKER = "dev.jason.gboardpatches.feature.inline_suggestions"
        const val INLINE_MARKER_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardInlineSuggestionsFeatureMarkerPatch.kt"
        const val FEATURE_AVAILABILITY_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesFeatureAvailability.java"
        const val FEATURE_FLAGS_RUNTIME_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/featureflags/GboardFeatureFlagsRuntime.java"
        val INLINE_CONTRACT = FeatureFlagMarkerRuntimeContract(
            "gboardInlineSuggestionsFeatureMarkerPatch", "INLINE_SUGGESTIONS_FEATURE_MARKER_NAME",
            INLINE_MARKER, "FEATURE_INLINE_SUGGESTIONS", "FLAG_INLINE_SUGGESTIONS",
            "enable_inline_suggestions_on_client_side",
            listOf("dev.jason.gboardpatches.feature.device_intelligence", "dev.jason.gboardpatches.feature.grammar_checker", "dev.jason.gboardpatches.feature.key_shape_selection"),
        )
    }
}
