// patches/src/test/kotlin/app/zaxor/patches/gboard/GboardExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, zero-R8 & non-root policy tests for Gboard X0R

package app.zaxor.patches.gboard

import app.zaxor.patches.gboard.flags.gboardAccessPointsRedesignPatch
import app.zaxor.patches.gboard.flags.gboardAdvancedVoiceBluetoothPatch
import app.zaxor.patches.gboard.flags.gboardAiWritingToolsPatch
import app.zaxor.patches.gboard.flags.gboardClipboardCharLimitPatch
import app.zaxor.patches.gboard.flags.gboardClipboardGridColumnsPatch
import app.zaxor.patches.gboard.flags.gboardClipboardQuickPasteIncognitoPatch
import app.zaxor.patches.gboard.flags.gboardClipboardRaiseLimitPatch
import app.zaxor.patches.gboard.flags.gboardClipboardRetentionPatch
import app.zaxor.patches.gboard.flags.gboardCloseProactiveSuggestionsPatch
import app.zaxor.patches.gboard.flags.gboardCursorTrackpadPatch
import app.zaxor.patches.gboard.flags.gboardCustomToolbarCountPatch
import app.zaxor.patches.gboard.flags.gboardDeviceIntelligencePatch
import app.zaxor.patches.gboard.flags.gboardExpressiveUiPatch
import app.zaxor.patches.gboard.flags.gboardGrammarCheckerPatch
import app.zaxor.patches.gboard.flags.gboardKeyBorderShapesPatch
import app.zaxor.patches.gboard.flags.gboardOcrScanTextPatch
import app.zaxor.patches.gboard.flags.gboardQuickSuperInsertPatch
import app.zaxor.patches.gboard.flags.gboardRamblerDictationPatch
import app.zaxor.patches.gboard.flags.gboardRemoveTranslateLimitPatch
import app.zaxor.patches.gboard.flags.gboardVoiceTypingIncognitoPatch
import app.zaxor.patches.gboard.flags.gboardZeroBottomInsetPatch
import app.zaxor.patches.gboard.privacy.gboardBlockTelemetryPatch
import app.zaxor.patches.gboard.privacy.gboardDisableCloudBackupPatch
import app.zaxor.patches.gboard.privacy.gboardDisablePhenotypeSyncPatch
import app.zaxor.patches.gboard.privacy.gboardForceIncognitoPatch
import app.zaxor.patches.gboard.privacy.gboardHardenComponentsBrellaPatch
import app.zaxor.patches.gboard.privacy.gboardStripPermissionsOfflinePatch
import app.zaxor.patches.gboard.settings.gboardSettingsMenuPatch
import app.zaxor.patches.gboard.shared.GboardConstants
import app.zaxor.patches.gboard.shared.GboardFeatureId
import app.zaxor.patches.gboard.system.gboardAmoledBlackThemePatch
import app.zaxor.patches.gboard.system.gboardChangePackageNamePatch
import app.zaxor.patches.gboard.system.gboardCrashHandlerLogsPatch
import app.zaxor.patches.gboard.system.gboardCustomAppNamePatch
import app.zaxor.patches.gboard.system.gboardFloatingSettingsPillPatch
import app.zaxor.patches.gboard.system.gboardHighRefreshRatePatch
import app.zaxor.patches.gboard.system.gboardIndependentVibrationPatch
import app.zaxor.patches.gboard.system.gboardLocalSnippetVaultPatch
import app.zaxor.patches.gboard.system.gboardModernHapticsPatch
import app.zaxor.patches.gboard.system.gboardScreenComfortDimmerPatch
import app.zaxor.patches.gboard.wavev.gboardBlockVoiceFeedbackTelemetryPatch
import app.zaxor.patches.gboard.wavev.gboardCompactSuggestionStripPatch
import app.zaxor.patches.gboard.wavev.gboardCustomHapticDurationCapPatch
import app.zaxor.patches.gboard.wavev.gboardDisableAiProofreadNagsPatch
import app.zaxor.patches.gboard.wavev.gboardGifStickerCacheCapPatch
import app.zaxor.patches.gboard.wavev.gboardHideStickerEmojiPromosPatch
import app.zaxor.patches.gboard.wavev.gboardHighContrastLongPressHintsPatch
import app.zaxor.patches.gboard.wavev.gboardLandscapeSplitPrefGuardPatch
import app.zaxor.patches.gboard.wavev.gboardLocalShortcutBackupJsonPatch
import app.zaxor.patches.gboard.wavev.gboardSensitiveClipboardAutoExpirePatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GboardExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        gboardSettingsMenuPatch,
        // Typing & Smart Input (10)
        gboardGrammarCheckerPatch,
        gboardCursorTrackpadPatch,
        gboardCloseProactiveSuggestionsPatch,
        gboardQuickSuperInsertPatch,
        gboardDeviceIntelligencePatch,
        gboardRemoveTranslateLimitPatch,
        gboardAiWritingToolsPatch,
        gboardOcrScanTextPatch,
        gboardRamblerDictationPatch,
        gboardAdvancedVoiceBluetoothPatch,
        // Toolbar & Layout (6)
        gboardAccessPointsRedesignPatch,
        gboardCustomToolbarCountPatch,
        gboardKeyBorderShapesPatch,
        gboardZeroBottomInsetPatch,
        gboardExpressiveUiPatch,
        gboardVoiceTypingIncognitoPatch,
        // Clipboard Power (5)
        gboardClipboardRetentionPatch,
        gboardClipboardRaiseLimitPatch,
        gboardClipboardGridColumnsPatch,
        gboardClipboardCharLimitPatch,
        gboardClipboardQuickPasteIncognitoPatch,
        // Haptics & Themes (5)
        gboardAmoledBlackThemePatch,
        gboardModernHapticsPatch,
        gboardIndependentVibrationPatch,
        gboardScreenComfortDimmerPatch,
        gboardHighRefreshRatePatch,
        // Privacy & Offline (6)
        gboardForceIncognitoPatch,
        gboardBlockTelemetryPatch,
        gboardDisablePhenotypeSyncPatch,
        gboardDisableCloudBackupPatch,
        gboardHardenComponentsBrellaPatch,
        gboardStripPermissionsOfflinePatch,
        // System & Cloning (5)
        gboardFloatingSettingsPillPatch,
        gboardCrashHandlerLogsPatch,
        gboardLocalSnippetVaultPatch,
        gboardCustomAppNamePatch,
        gboardChangePackageNamePatch,
        // Wave V UX, Accessibility, Clipboard Hygiene & Storage Guards (10)
        gboardDisableAiProofreadNagsPatch,
        gboardCompactSuggestionStripPatch,
        gboardHighContrastLongPressHintsPatch,
        gboardSensitiveClipboardAutoExpirePatch,
        gboardHideStickerEmojiPromosPatch,
        gboardCustomHapticDurationCapPatch,
        gboardBlockVoiceFeedbackTelemetryPatch,
        gboardLandscapeSplitPrefGuardPatch,
        gboardLocalShortcutBackupJsonPatch,
        gboardGifStickerCacheCapPatch,
    )

    private val optInPatches = setOf(
        gboardQuickSuperInsertPatch,
        gboardAiWritingToolsPatch,
        gboardOcrScanTextPatch,
        gboardRamblerDictationPatch,
        gboardForceIncognitoPatch,
        gboardStripPermissionsOfflinePatch,
        gboardCustomAppNamePatch,
        gboardChangePackageNamePatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/gboard").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Gboard patch has valid metadata, category, defaults, and verified official signatures`() {
        assertEquals(48, allPatches.size, "Expected 48 Gboard patches (1 base + 47 features).")
        assertEquals(48, allPatches.mapNotNull { it.name }.toSet().size, "All Gboard patch names must be unique.")

        for (p in allPatches) {
            assertFalse(p.name.isNullOrBlank())
            assertFalse(p.description.isNullOrBlank())
            if (p in optInPatches) {
                assertFalse(p.default, "Opt-in patch ${p.name} must default to OFF.")
            } else {
                assertTrue(p.default, "Core patch ${p.name} must default to ON.")
            }
            val compat = p.compatibility?.singleOrNull()
            assertNotNull(compat)
            assertEquals(GboardConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(compat.signatures?.contains(GboardConstants.GBOARD_SIGNATURE_SHA256) == true)
        }
    }

    @Test
    fun `Kotlin GboardFeatureId stays 1-to-1 with Java GboardPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/gboard")
        val extRoot = File(repoRoot, "extensions/gboard/src/main/java/app/zaxor/extension/gboard")

        val featureJava = File(extRoot, "GboardPatchFeature.java").readText()
        val enumRe = Regex("""[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""", RegexOption.DOT_MATCHES_ALL)
        val javaIds = enumRe.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(47, javaIds.size, "Expected 47 enum entries in GboardPatchFeature.java.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRe = Regex("""(?:markGboardFeatureApplied\(|featureId\s*=\s*)GboardFeatureId\.([A-Z0-9_]+)""")
        val markedConsts = markRe.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(47, markedConsts.size, "All 47 Gboard feature patches must wire GboardFeatureId.")
    }

    @Test
    fun `Gboard suite is strictly non-root, zero R8 descriptors, and zero forbidden tokens`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/gboard"),
            File(repoRoot, "extensions/gboard/src/main/java/app/zaxor/extension/gboard"),
        )
        val forbidden = listOf(
            "org.lsposed", "HiddenApiBypass", "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"", "SYSTEM_ALERT_WINDOW", "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES", "MANAGE_EXTERNAL_STORAGE", "de.robv.android.xposed",
        )
        val r8Re = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbidden) {
                    assertFalse(text.contains(tok), "Forbidden token '$tok' found in ${f.name}")
                }
                assertEquals(null, r8Re.find(text)?.value, "Hardcoded R8 descriptor found in ${f.name}")
            }
        }
    }
}
