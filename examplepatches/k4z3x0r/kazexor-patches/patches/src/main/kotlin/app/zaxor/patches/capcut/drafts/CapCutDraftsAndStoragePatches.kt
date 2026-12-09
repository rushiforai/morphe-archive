// patches/src/main/kotlin/app/zaxor/patches/capcut/drafts/CapCutDraftsAndStoragePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 13 Drafts, Projects & Storage Patches (11 Original + 2 Eligible Upstream)

package app.zaxor.patches.capcut.drafts

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_DRAFTS
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import java.util.Locale

@Suppress("unused")
val capcutProjectNotesVaultPatch = patch(
    name = "Local project notes & shot-list vault",
    description = "Adds an offline per-project script, teleprompter cue, timecode marker, and shot-checklist studio with JSON import/export.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PROJECT_NOTES_VAULT) }
}

@Suppress("unused")
val capcutDraftMetadataInspectorPatch = patch(
    name = "On-device draft metadata inspector",
    description = "Provides a read-only symlink-safe scanner of local Projects/ displaying project disk footprint and file counts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DRAFT_METADATA_INSPECTOR) }
}

@Suppress("unused")
val capcutSafeDraftBackupExportPatch = patch(
    name = "Safe local draft backup & export",
    description = "Exports local draft metadata JSON files and project notes as a timestamped ZIP archive using non-root private storage.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.SAFE_DRAFT_BACKUP_EXPORT) }
}

@Suppress("unused")
val capcutGranularStorageCleanerPatch = patch(
    name = "Granular storage & cache cleaner",
    description = "Symlink-safe cache analyzer and cleaner that strictly whitelists and protects Projects/ user drafts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.GRANULAR_STORAGE_CLEANER) }
}

@Suppress("unused")
val capcutNoMediaCacheGuardPatch = patch(
    name = "Prevent Gallery temp-cache pollution (.nomedia)",
    description = "Maintains .nomedia markers inside CapCut external temporary cache directories so preview frames never flood Gallery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.NOMEDIA_CACHE_GUARD) }
}

@Suppress("unused")
val capcutPreExportStorageGuardPatch = patch(
    name = "Pre-export low-storage safety guard",
    description = "Checks free storage via StatFs before rendering and warns early when available space falls below 1.5 GB.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PRE_EXPORT_STORAGE_GUARD) }
}

@Suppress("unused")
val capcutExportThermalMonitorPatch = patch(
    name = "Thermal throttling monitor during export",
    description = "Monitors Android API 29+ PowerManager thermal status during export flows to warn before thermal throttling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_THERMAL_MONITOR) }
}

@Suppress("unused")
val capcutEditSessionTimerPatch = patch(
    name = "Edit session timer & eye-rest reminder",
    description = "Tracks local editing session duration and surfaces gentle eye-rest break reminders.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EDIT_SESSION_TIMER) }
}

// --- Eligible Upstream: Kveld9 / Chiggi Locale Assets Slimmer (GPL-3.0) ---
private val capcutKeepLocalesOption = stringOption(
    key = "locales",
    default = "en, vi",
    title = "Asset locales to keep",
    description = "Comma-separated language codes to preserve in assets/locales/*.json (English is always preserved).",
    required = false,
)

@Suppress("unused")
val capcutRemoveExtraLanguageAssetsPatch = patch(
    name = "Remove extra language assets",
    description = "Strips unselected assets/locales/*.json bundles from CapCut to reduce APK footprint while preserving English and chosen locales (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches & durgesh0505/chiggi_morphe_patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    capcutKeepLocalesOption()

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.REMOVE_EXTRA_LANGUAGE_ASSETS)
        val keep = (capcutKeepLocalesOption.value ?: "en")
            .split(',', ';', ' ')
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotEmpty() }
            .toMutableSet()
            .apply { add("en"); add("en-us") }

        val entries = listApkEntries("assets/locales/")
            .filter { !it.endsWith("/") && it.lowercase(Locale.ROOT).endsWith(".json") }
        for (entry in entries) {
            val baseName = entry.substringAfterLast('/').substringBeforeLast('.').lowercase(Locale.ROOT)
            if (baseName == "en" || baseName.startsWith("en-") || baseName.startsWith("en_")) continue
            val prefix = baseName.substringBefore('-').substringBefore('_')
            if (baseName in keep || prefix in keep) continue
            val f = resourceFile(entry)
            if (f.exists()) f.delete()
        }
    }
}

// --- Eligible Upstream: Kveld9 Native Ad Crash Library Slimmer (GPL-3.0) ---
private val capcutTrimSpeechOption = booleanOption(
    key = "trimSpeechEngines",
    default = false,
    title = "Also trim speech engines (breaks TTS / auto-captions)",
    description = "WARNING: Optionally zeroes libspeechengine.so / libspeechepg.so / libspeechsdk.so. Keep OFF if you use voice effects or auto-captions.",
    required = false,
)

@Suppress("unused")
val capcutRemoveUnusedAdNativeLibPatch = patch(
    name = "Remove unused native ad crash library",
    description = "Zeroes unused ad-SDK native crash reporter (libapplovin-native-crash-reporter.so) to reduce binary bloat (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    capcutTrimSpeechOption()

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.REMOVE_UNUSED_AD_NATIVE_LIB)
        val targets = mutableSetOf("libapplovin-native-crash-reporter.so")
        if (capcutTrimSpeechOption.value == true) {
            targets.addAll(listOf("libspeechengine.so", "libspeechepg.so", "libspeechsdk.so"))
        }
        val entries = listApkEntries("lib/")
            .filter { !it.endsWith("/") && it.lowercase(Locale.ROOT).endsWith(".so") }
            .filter { it.substringAfterLast('/').lowercase(Locale.ROOT) in targets }
        for (entry in entries) {
            val f = resourceFile(entry)
            if (f.exists() && f.length() > 0L) {
                f.writeBytes(byteArrayOf())
            }
        }
    }
}

@Suppress("unused")
val capcutExportBatteryGuardPatch = patch(
    name = "Pre-export low-battery safety guard",
    description = "Checks real device battery level and charging status before rendering and warns early below 15% unplugged to prevent mid-export shutdown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_BATTERY_GUARD) }
}

@Suppress("unused")
val capcutAutoTrimCacheOnBgPatch = patch(
    name = "Auto-trim temp cache on background",
    description = "Automatically trims temporary preview/thumbnail caches when exiting to background above threshold (512 MB default) while strictly protecting Projects/ drafts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.AUTO_TRIM_CACHE_ON_BG) }
}

@Suppress("unused")
val capcutPinnedProjectsLedgerPatch = patch(
    name = "Pinned projects & tag ledger",
    description = "Adds a local pin/bookmark ledger surfacing favorite CapCut drafts at the top of Draft Inspector with JSON backup integration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PINNED_PROJECTS_LEDGER) }
}

@Suppress("unused")
val capcutDraftHealthVerifierPatch = patch(
    name = "Local draft health verifier",
    description = "Scans local Projects/ folders read-only to verify valid draft metadata JSON presence and flag empty or damaged drafts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DRAFT_HEALTH_VERIFIER) }
}

@Suppress("unused")
val capcutAutoSnapshotDraftsPatch = patch(
    name = "Auto-snapshot draft metadata backups",
    description = "Creates rolling (max 5) non-root metadata ZIP snapshots on editor exit (throttled every 30 min) so draft manifests stay recoverable.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.AUTO_SNAPSHOT_DRAFTS) }
}

@Suppress("unused")
val capcutProjectStorageBreakdownPatch = patch(
    name = "Project & cache storage breakdown",
    description = "Displays ranked per-project disk footprint, cache share, and free storage ratios inside Draft Inspector.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PROJECT_STORAGE_BREAKDOWN) }
}

@Suppress("unused")
val capcutPreExportChecklistPatch = patch(
    name = "Pre-export readiness checklist summary",
    description = "Surfaces a quick non-blocking readiness check (free storage, thermal status, battery level) when entering Export.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PRE_EXPORT_CHECKLIST) }
}

@Suppress("unused")
val capcutExportHistoryLogPatch = patch(
    name = "Local export render history log",
    description = "Logs local export completion durations and timestamps (zero PII or paths) inside CapCut X0R Draft Inspector.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_HISTORY_LOG) }
}

@Suppress("unused")
val capcutLowBatteryExportWarningPatch = patch(
    name = "Low-battery export safety warning",
    description = "Warns before starting heavy video renders when device battery is at or below 20% and not charging.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.LOW_BATTERY_EXPORT_WARNING) }
}
