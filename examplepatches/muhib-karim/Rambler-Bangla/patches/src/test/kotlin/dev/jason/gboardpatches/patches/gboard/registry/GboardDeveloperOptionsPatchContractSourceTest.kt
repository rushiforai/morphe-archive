package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.countExact
import dev.jason.gboardpatches.patches.gboard.shared.repoPath
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardDeveloperOptionsPatchContractSourceTest {
    @Test
    fun publicPatchIsActiveWhileMarkerImplementationRemainsAvailable() {
        val registry = repoText(REGISTRY_PATH, normalizeCrlf = false)
        val activeRegistry = registry.replace(Regex("(?s)/\\*.*?\\*/"), "")
        assertTrue(registry.contains("val gboardDeveloperOptionsPatch = gboardPublicResourcePatch("))
        assertTrue(activeRegistry.contains("val gboardDeveloperOptionsPatch = gboardPublicResourcePatch("))
        assertEquals(1, registry.countExact("name = \"Developer options\""))
        listOf("gboardPatchesSettingsPatch", "gboardDeveloperOptionsFeatureMarkerPatch").forEach { assertTrue(registry.contains(it)) }

        assertTrue("Developer options feature marker source missing", Files.isRegularFile(repoPath(MARKER_PATH)))
        val marker = repoText(MARKER_PATH, normalizeCrlf = false)
        listOf("gboardDeveloperOptionsFeatureMarkerPatch", "applyFeatureMarker(DEVELOPER_OPTIONS_FEATURE_MARKER_NAME)", "dev.jason.gboardpatches.feature.developer_options")
            .forEach { assertTrue(marker.contains(it)) }
        listOf("ensurePackageQueries()", "<queries>", "\"queries\"").forEach { assertFalse(marker.contains(it)) }
        val sharedSettings = repoText(SETTINGS_PATCH_PATH, normalizeCrlf = false)
        HARDCODED_GBOARD_PACKAGES.forEach { pkg ->
            assertFalse("Marker must not name $pkg", marker.contains("\"$pkg\""))
            assertFalse("Package visibility must not be globally injected by the shared settings patch", sharedSettings.contains(pkg))
        }
    }

    @Test
    fun extensionRegistersMarkerGatedDirectRootAction() {
        val avail = repoText(AVAILABILITY_PATH, normalizeCrlf = false)
        val featureRegistry = repoText(FEATURE_REGISTRY_PATH, normalizeCrlf = false)
        assertTrue("Developer options settings feature missing", Files.isRegularFile(repoPath(FEATURE_PATH)))
        val feature = repoText(FEATURE_PATH, normalizeCrlf = false)
        val contract = repoText(CONTRACT_PATH, normalizeCrlf = false)
        val activity = repoText(ACTIVITY_PATH, normalizeCrlf = false)
        val orchestrator = repoText(ORCHESTRATOR_PATH, normalizeCrlf = false)

        assertTrue(avail.contains("FEATURE_DEVELOPER_OPTIONS"))
        assertTrue(avail.contains("dev.jason.gboardpatches.feature.developer_options"))
        assertTrue(featureRegistry.contains("new GboardDeveloperOptionsSettingsFeature("))
        listOf("FEATURE_DEVELOPER_OPTIONS", "public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host)", "GboardPatchesSettingsContract.openTargetSettingsHeader(host, TARGET_HEADER_KEY_RESOURCE_ID)", "0x7f140a6d")
            .forEach { assertTrue(feature.contains(it)) }
        listOf("openFeature(", "DeveloperSettingsFragment", ":android:show_fragment").forEach { assertFalse(feature.contains(it)) }
        listOf(
            "default void openRootEntry(FeatureHost host)",
            "void submit(Intent intent);",
            "public static void openTargetSettingsHeader(FeatureHost host, int headerKeyResourceId)",
            "submit(host, adapter -> adapter.openTargetSettingsHeader(headerKeyResourceId))",
            "default void openTargetSettingsHeader(int headerKeyResourceId)",
        ).forEach { assertTrue(contract.contains(it)) }
        listOf("() -> feature.openRootEntry(host)", "GboardPatchesSettingsOrchestrator.Event.featureIntent(intent)", "case EXECUTE_INTENT:", "intent.apply(this);")
            .forEach { assertTrue(activity.contains(it)) }
        assertFalse(activity.contains("() -> host.openFeature(feature)"))
        assertTrue(orchestrator.contains("case FEATURE_INTENT:") && orchestrator.contains("EffectKind.EXECUTE_INTENT"))
    }

    @Test
    fun activityUsesCurrentPackageExact1853HeaderNavigationAndGuardsUnverifiedPackages() {
        val activity = repoText(ACTIVITY_PATH, normalizeCrlf = false)
        listOf(
            "ENTER_PREF_HEADER", "18.5.4.993608717-release-arm64-v8a", "targetPackageVersionName(packageName)",
            "SUPPORTED_DEVELOPER_OPTIONS_TARGET_VERSION.equals(", "intent.putExtra(ENTER_PREF_HEADER_EXTRA, headerKeyResourceId)",
            "new ComponentName(packageName, GBOARD_SETTINGS_ACTIVITY_CLASS)", "String currentPackage = getPackageName();",
            "if (!GboardPackageIdentity.isSupported(this)) {", "showUnsupportedDeveloperOptionsPackageDialog(",
            "tryLaunchUnverifiedDeveloperOptions(", "catch (Throwable throwable)", "getPackageInfo(packageName, 0)",
        ).forEach { assertTrue(activity.contains(it)) }
        listOf("isSupportedTargetPackage(", ":android:show_fragment", "DeveloperSettingsFragment", "versionName.startsWith(", "17.0.10", "fallbackFragment")
            .forEach { assertFalse(activity.contains(it)) }
        HARDCODED_GBOARD_PACKAGES.forEach { pkg -> assertFalse("Activity must not name $pkg", activity.contains("\"$pkg\"")) }
    }

    private companion object {
        const val REGISTRY_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt"
        const val MARKER_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/developeroptions/GboardDeveloperOptionsFeatureMarkerPatch.kt"
        const val SETTINGS_PATCH_PATH = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/shared/GboardPatchesSettingsPatch.kt"
        const val AVAILABILITY_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesFeatureAvailability.java"
        const val FEATURE_REGISTRY_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsFeatureRegistry.java"
        const val FEATURE_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/developeroptions/GboardDeveloperOptionsSettingsFeature.java"
        const val CONTRACT_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsContract.java"
        const val ACTIVITY_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsActivity.java"
        const val ORCHESTRATOR_PATH = "extensions/extension/src/main/java/dev/jason/gboardpatches/extension/settings/GboardPatchesSettingsOrchestrator.java"
        val HARDCODED_GBOARD_PACKAGES = listOf("com.google.android.inputmethod.latin", "com.google.android.inputmethod.latin.jason.dev", "dev.jason.com.google.android.inputmethod.latin")
    }
}
