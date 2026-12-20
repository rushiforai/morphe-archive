package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoPath
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import java.nio.file.Files
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardTargetNativeRetirementSourceTest {
    @Test
    fun targetNativePatchesAreRetiredWithoutRemovingSharedFeatureFlagInfrastructure() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
        val includedPatches = repoText("README.md", false).substringAfter("## Included Patches").substringBefore("## Install")
        RETIRED_PATCH_NAMES.forEach { name ->
            assertFalse("$name must not remain registered", registry.contains("name = \"$name\""))
            assertFalse("$name must not remain in the active README inventory", includedPatches.contains("<code>$name</code>"))
        }
        RETIRED_REGISTRY_SYMBOLS.forEach { assertFalse("Registry must not import or depend on $it", registry.contains(it)) }
        RETIRED_SOURCE_FILES.forEach { assertFalse("$it must be deleted", Files.exists(repoPath(it))) }

        val runtime = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/featureflags/GboardFeatureFlagsRuntime.java", false)
        val availability = repoText("extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesFeatureAvailability.java", false)
        RETIRED_RUNTIME_FLAGS.forEach { assertFalse("Runtime must not retain $it", runtime.contains(it)) }
        RETIRED_AVAILABILITY_FEATURES.forEach { assertFalse("Availability must not retain $it", availability.contains(it)) }

        val composer = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/shared/GboardFlagFamilyComposer.kt", false)
        assertTrue(composer.contains("GboardVersionBindings.flagBoolGetter"))
        assertTrue(composer.contains("GboardVersionBindings.flagNameField"))

        SURVIVING_FEATURE_FLAGS.forEach { (flag, feat) ->
            assertTrue("Runtime must retain $flag", runtime.contains(flag))
            assertTrue("Runtime must retain the $feat map entry", runtime.contains(feat))
            assertTrue("Availability must retain $feat", availability.contains(feat))
        }
        SURVIVING_MARKER_FILES.forEach { assertTrue("$it must remain", Files.isRegularFile(repoPath(it))) }
    }

    private companion object {
        val RETIRED_PATCH_NAMES = listOf("Clipboard Entity Extraction", "Clipboard Item Edit", "Chinese Online Voice Input", "Enable Undo/Redo feature")
        val RETIRED_REGISTRY_SYMBOLS = listOf(
            "gboardClipboardEntityExtractionFlagPatch", "gboardClipboardEntityExtractionFeatureMarkerPatch",
            "gboardClipboardItemEditFlagPatch", "gboardClipboardItemEditFeatureMarkerPatch",
            "gboardChineseOnlineVoiceInputPatch", "gboardChineseOnlineVoiceResourcePatch", "gboardChineseOnlineVoiceBytecodePatch",
            "gboardUndoRedoAccessPointPatch", "gboardUndoRedoAccessPointBytecodePatch",
        )
        val RETIRED_SOURCE_FILES = listOf(
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/chinesevoice/GboardChineseOnlineVoiceResourcePatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/chinesevoice/GboardChineseOnlineVoiceBytecodePatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/undoredoaccesspoint/GboardUndoRedoAccessPointBytecodePatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardClipboardEntityExtractionFeatureMarkerPatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardClipboardItemEditFeatureMarkerPatch.kt",
        )
        val RETIRED_RUNTIME_FLAGS = listOf("FLAG_CLIPBOARD_ENTITY_EXTRACTION", "FLAG_CLIPBOARD_ITEM_EDIT")
        val RETIRED_AVAILABILITY_FEATURES = listOf("FEATURE_CLIPBOARD_ENTITY_EXTRACTION", "FEATURE_CLIPBOARD_ITEM_EDIT")
        val SURVIVING_FEATURE_FLAGS = mapOf(
            "FLAG_DEVICE_INTELLIGENCE" to "FEATURE_DEVICE_INTELLIGENCE",
            "FLAG_GRAMMAR_CHECKER" to "FEATURE_GRAMMAR_CHECKER",
            "FLAG_INLINE_SUGGESTIONS" to "FEATURE_INLINE_SUGGESTIONS",
            "FLAG_KEY_SHAPE_SELECTION" to "FEATURE_KEY_SHAPE_SELECTION",
        )
        val SURVIVING_MARKER_FILES = listOf(
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardDeviceIntelligenceFeatureMarkerPatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardGrammarCheckerFeatureMarkerPatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardInlineSuggestionsFeatureMarkerPatch.kt",
            "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/featureflags/GboardKeyShapeSelectionFeatureMarkerPatch.kt",
        )
    }
}
