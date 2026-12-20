package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardGrammarCheckerPatchContractTest {
    @Test
    fun grammarCheckerPublicPatchUsesExactMorpheMetadata() = assertGboardPublicPatch(
        gboardGrammarCheckerFlagPatch,
        "Grammar Checker",
        listOf(gboardPatchesExtensionCarrierPatch, gboardGrammarCheckerFlagValuePatch, gboardGrammarCheckerFeatureMarkerPatch),
    )

    @Test
    fun grammarCheckerMarkerProducerMatchesTheRuntimeConsumerExactly() =
        assertGrammarMarkerRuntimeContract(read(MARKER_PATH), read(AVAIL_PATH), read(RUNTIME_PATH))

    @Test
    fun grammarCheckerRuntimeContractRejectsSiblingFeatureRedirect() = assertMutatedFails(
        runtimeMutate = {
            it.replaceFirst(
                Regex("""(featureKeys\.put\(\s*FLAG_GRAMMAR_CHECKER,\s*GboardPatchesFeatureAvailability\.)FEATURE_GRAMMAR_CHECKER"""),
                "$1FEATURE_INLINE_SUGGESTIONS",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsCommentedMarkerCall() = assertMutatedFails(
        markerMutate = { it.replaceFirst("        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)", "        // applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)") },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsUnreachableMarkerCall() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
                "        if (false) {\n            applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)\n        }",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsUnreachableMarkerCallWithoutBraces() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
                "        if (false) applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsMarkerCallAfterFinalizeReturn() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
                "        return@finalize\n        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsMarkerCallAfterThrowingPrefix() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                "        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
                "        error(\"stop\")\n        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractIgnoresCommentDecoysAroundDirectMarkerCall() {
        val marker = read(MARKER_PATH)
        val mutated = marker.replaceFirst(
            "        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
            "        // return@finalize\n        /* error(\"stop\") */\n        applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)",
        )
        assertTrue(marker != mutated)
        assertGrammarMarkerRuntimeContract(mutated, read(AVAIL_PATH), read(RUNTIME_PATH))
    }

    @Test
    fun grammarCheckerMarkerContractRejectsFinalizeInsideBracedIf() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                Regex("""    finalize\s*\{\s*applyFeatureMarker\(GRAMMAR_CHECKER_FEATURE_MARKER_NAME\)\s*}"""),
                "    if (false) {\n        finalize {\n            applyFeatureMarker(GRAMMAR_CHECKER_FEATURE_MARKER_NAME)\n        }\n    }",
            )
        },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsFinalizeBehindNoBraceIf() = assertMutatedFails(
        markerMutate = { it.replaceFirst("    finalize {", "    if (false) finalize {") },
    )

    @Test
    fun grammarCheckerMarkerContractRejectsCommentedMarkerConstant() = assertMutatedFails(
        markerMutate = {
            it.replaceFirst(
                Regex("""private const val GRAMMAR_CHECKER_FEATURE_MARKER_NAME\s*=\s*\"dev\.jason\.gboardpatches\.feature\.grammar_checker\""""),
                "// private const val GRAMMAR_CHECKER_FEATURE_MARKER_NAME =\n//     \"dev.jason.gboardpatches.feature.grammar_checker\"",
            )
        },
    )

    @Test
    fun grammarCheckerRuntimeContractRejectsCommentedRuntimeFlagConstant() = assertMutatedFails(
        runtimeMutate = {
            it.replaceFirst(
                Regex("""public static final String FLAG_GRAMMAR_CHECKER\s*=\s*\"enable_grammar_checker\";"""),
                "// public static final String FLAG_GRAMMAR_CHECKER = \"enable_grammar_checker\";",
            )
        },
    )

    @Test
    fun grammarCheckerRuntimeContractRejectsCommentedRuntimeMapCall() = assertMutatedFails(
        runtimeMutate = {
            it.replaceFirst(
                Regex("""featureKeys\.put\(\s*FLAG_GRAMMAR_CHECKER,\s*GboardPatchesFeatureAvailability\.FEATURE_GRAMMAR_CHECKER\s*\);"""),
                "// featureKeys.put(FLAG_GRAMMAR_CHECKER, GboardPatchesFeatureAvailability.FEATURE_GRAMMAR_CHECKER);",
            )
        },
    )

    @Test
    fun grammarCheckerAvailabilityContractRejectsCommentedMarkerConstant() = assertMutatedFails(
        availMutate = {
            it.replaceFirst(
                Regex("""public static final String FEATURE_GRAMMAR_CHECKER\s*=\s*\"dev\.jason\.gboardpatches\.feature\.grammar_checker\";"""),
                "// public static final String FEATURE_GRAMMAR_CHECKER = \"dev.jason.gboardpatches.feature.grammar_checker\";",
            )
        },
    )

    @Test
    fun generatedInventoryKeepsTheGrammarCheckerTargetOnlyAndEnabledByDefault() {
        assertPublishedInventoryRow("Grammar Checker")
    }

    private fun read(path: String) = repoText(path, normalizeCrlf = false)

    private fun assertMutatedFails(
        markerMutate: (String) -> String = { it },
        availMutate: (String) -> String = { it },
        runtimeMutate: (String) -> String = { it },
    ) {
        val m0 = read(MARKER_PATH); val a0 = read(AVAIL_PATH); val r0 = read(RUNTIME_PATH)
        val m1 = markerMutate(m0); val a1 = availMutate(a0); val r1 = runtimeMutate(r0)
        assertTrue(m1 != m0 || a1 != a0 || r1 != r0)
        assertThrows(AssertionError::class.java) { assertGrammarMarkerRuntimeContract(m1, a1, r1) }
    }

    private fun assertGrammarMarkerRuntimeContract(marker: String, avail: String, runtime: String) =
        assertFeatureFlagMarkerRuntimeContract(marker, avail, runtime, GRAMMAR_CONTRACT)

    private companion object {
        const val MARKER_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardGrammarCheckerFeatureMarkerPatch.kt"
        const val AVAIL_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesFeatureAvailability.java"
        const val RUNTIME_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/featureflags/GboardFeatureFlagsRuntime.java"
        val GRAMMAR_CONTRACT = FeatureFlagMarkerRuntimeContract(
            "gboardGrammarCheckerFeatureMarkerPatch", "GRAMMAR_CHECKER_FEATURE_MARKER_NAME",
            "dev.jason.gboardpatches.feature.grammar_checker", "FEATURE_GRAMMAR_CHECKER",
            "FLAG_GRAMMAR_CHECKER", "enable_grammar_checker",
            listOf("dev.jason.gboardpatches.feature.device_intelligence", "dev.jason.gboardpatches.feature.inline_suggestions", "dev.jason.gboardpatches.feature.key_shape_selection"),
        )
    }
}
