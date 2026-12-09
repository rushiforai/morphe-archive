import app.morphe.extension.shared.patches.backup.health.BackupFailureParser;
import app.morphe.extension.shared.patches.developer.FlagSnapshotCodec;
import app.morphe.extension.shared.patches.library.LibraryDateParser;
import app.morphe.extension.shared.patches.network.FullSpeedSchedule;
import app.morphe.extension.shared.patches.storage.StorageRescuePlanner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Offline unit & invariant regression tests for GPhotos Ultimate features:
 * - Full-Speed Background Network scheduler & policy gates
 * - Backup Health failure classifier & summary counts
 * - Developer Mode Phenotype flag snapshot codec & diff engine
 * - Repository manifest, settings, and hygiene invariants
 */
public final class UltimateFeaturesTest {
    private static int checks = 0;

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void testFullSpeedSchedule() {
        // 1. Normalization
        check(FullSpeedSchedule.normalizeMinutes(0) == 0, "normalize 0");
        check(FullSpeedSchedule.normalizeMinutes(1439) == 1439, "normalize 1439");
        check(FullSpeedSchedule.normalizeMinutes(1440) == 0, "normalize 1440 wraps to 0");
        check(FullSpeedSchedule.normalizeMinutes(-60) == 1380, "normalize -60 wraps to 23:00");
        check(FullSpeedSchedule.normalizeMinutes(1500) == 60, "normalize 1500 wraps to 01:00");

        // 2. Same-day window: 09:00 (540) to 17:00 (1020)
        check(!FullSpeedSchedule.isWithinWindow(539, 540, 1020), "08:59 outside 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(540, 540, 1020), "09:00 inclusive in 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(720, 540, 1020), "12:00 inside 09:00-17:00");
        check(FullSpeedSchedule.isWithinWindow(1019, 540, 1020), "16:59 inside 09:00-17:00");
        check(!FullSpeedSchedule.isWithinWindow(1020, 540, 1020), "17:00 exclusive in 09:00-17:00");
        check(!FullSpeedSchedule.isWithinWindow(0, 540, 1020), "00:00 outside 09:00-17:00");

        // 3. Overnight wrap-around window: 23:00 (1380) to 07:00 (420)
        check(!FullSpeedSchedule.isWithinWindow(1379, 1380, 420), "22:59 outside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(1380, 1380, 420), "23:00 inclusive in 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(1439, 1380, 420), "23:59 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(0, 1380, 420), "00:00 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(180, 1380, 420), "03:00 inside 23:00-07:00");
        check(FullSpeedSchedule.isWithinWindow(419, 1380, 420), "06:59 inside 23:00-07:00");
        check(!FullSpeedSchedule.isWithinWindow(420, 1380, 420), "07:00 exclusive in 23:00-07:00");
        check(!FullSpeedSchedule.isWithinWindow(720, 1380, 420), "12:00 outside 23:00-07:00");

        // 4. 24-hour window (start == end)
        check(FullSpeedSchedule.isWithinWindow(0, 600, 600), "equal start/end is always active (00:00)");
        check(FullSpeedSchedule.isWithinWindow(600, 600, 600), "equal start/end is always active (10:00)");
        check(FullSpeedSchedule.isWithinWindow(1439, 0, 0), "00:00-00:00 always active");

        // 5. Minutes until next transition
        check(FullSpeedSchedule.minutesUntilNextTransition(600, 540, 1020) == 420, "10:00 -> 17:00 = 420m");
        check(FullSpeedSchedule.minutesUntilNextTransition(1200, 540, 1020) == 780, "20:00 -> next 09:00 = 780m");
        check(FullSpeedSchedule.minutesUntilNextTransition(1410, 1380, 420) == 450, "23:30 -> 07:00 = 450m");
        check(FullSpeedSchedule.minutesUntilNextTransition(120, 1380, 420) == 300, "02:00 -> 07:00 = 300m");
        check(FullSpeedSchedule.minutesUntilNextTransition(720, 1380, 420) == 660, "12:00 -> 23:00 = 660m");
        check(FullSpeedSchedule.minutesUntilNextTransition(300, 600, 600) == 0, "24h window has 0 transition");

        // 6. Policy gate evaluation & strict stock-first OFF invariant
        check(!FullSpeedSchedule.shouldBoostNow(false, false, 720, 1380, 420, false, true, false, true),
                "Master OFF must always disable boost");
        check(!FullSpeedSchedule.shouldBoostNow(false, true, 1400, 1380, 420, false, true, false, true),
                "Master OFF must ignore active schedule window");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, true, false, false),
                "Master ON + always + Wi-Fi connected => boost active");
        check(!FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, false, false, true),
                "Wi-Fi only guard blocks boost on mobile data");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, false, false, false, false),
                "Wi-Fi only OFF allows boost on mobile data");
        check(!FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, false, true, true, false),
                "Charging only guard blocks boost on battery");
        check(FullSpeedSchedule.shouldBoostNow(true, false, 720, 1380, 420, true, true, true, true),
                "Wi-Fi + charging guards satisfied => boost active");
        check(!FullSpeedSchedule.shouldBoostNow(true, true, 720, 1380, 420, true, true, false, false),
                "Scheduled mode outside window => standby");
        check(FullSpeedSchedule.shouldBoostNow(true, true, 1400, 1380, 420, true, true, false, false),
                "Scheduled mode inside overnight window => active");

        // 7. Formatting helpers
        check("00:00".equals(FullSpeedSchedule.formatTime(0)), "format 00:00");
        check("07:05".equals(FullSpeedSchedule.formatTime(425)), "format 07:05");
        check("23:00".equals(FullSpeedSchedule.formatTime(1380)), "format 23:00");
        check("23:00 – 07:00".equals(FullSpeedSchedule.formatWindow(1380, 420)), "format overnight window");
        check("24h (Always)".equals(FullSpeedSchedule.formatWindow(0, 0)), "format 24h window");
        check(FullSpeedSchedule.formatBytes(0).equals("0 B"), "format 0 B");
        check(FullSpeedSchedule.formatBytes(1536).contains("KB"), "format KB");
        check(FullSpeedSchedule.formatBytes(5 * 1024 * 1024L).contains("MB"), "format MB");
        check(FullSpeedSchedule.formatBytesPerSec(2 * 1024 * 1024L).contains("MB/s"), "format MB/s");
    }

    private static void testBackupFailureParser() {
        check(BackupFailureParser.parse(null).isEmpty(), "null log lines return empty");
        check(BackupFailureParser.parse(Collections.emptyList()).isEmpty(), "empty log lines return empty");

        List<String> lines = Arrays.asList(
                "12-07 10:00:00.000 I/MORPHE_BACKUP: [sanitizeGmsBackupSettings] SUCCESS: enabled=true",
                "12-07 10:00:01.000 E/OtherTag: Unrelated error",
                "12-07 10:00:02.000 E/MORPHE_BACKUP: Pixel spoof identity mismatch failed",
                "12-07 10:00:03.000 E/MORPHE_BACKUP: resolveBackupAccount returned -1 for GmsCore auth error",
                "12-07 10:00:04.000 E/MORPHE_BACKUP: Storage full quota exceeded error",
                "12-07 10:00:05.000 E/MORPHE_BACKUP: SecurityException permission denied reading media",
                "12-07 10:00:06.000 E/MORPHE_BACKUP: Socket timeout while connecting to upload host",
                "12-07 10:00:07.000 E/MORPHE_BACKUP: HTTP 503 server unavailable rejected upload",
                "12-07 10:00:08.000 E/MORPHE_BACKUP: Unexpected exception during stage"
        );
        List<BackupFailureParser.Failure> parsed = BackupFailureParser.parse(lines);
        check(parsed.size() == 7, "expected 7 parsed errors, got " + parsed.size());
        check(BackupFailureParser.CATEGORY_IDENTITY.equals(parsed.get(0).category), "cat Identity");
        check(BackupFailureParser.CATEGORY_ACCOUNT.equals(parsed.get(1).category), "cat Account");
        check(BackupFailureParser.CATEGORY_QUOTA.equals(parsed.get(2).category), "cat Quota");
        check(BackupFailureParser.CATEGORY_PERMISSION.equals(parsed.get(3).category), "cat Permission");
        check(BackupFailureParser.CATEGORY_NETWORK.equals(parsed.get(4).category), "cat Network");
        check(BackupFailureParser.CATEGORY_SERVER.equals(parsed.get(5).category), "cat Server");
        check(BackupFailureParser.CATEGORY_OTHER.equals(parsed.get(6).category), "cat Other");

        Map<String, Integer> summary = BackupFailureParser.summarizeByCategory(parsed);
        check(summary.size() == 7, "summary has 7 distinct categories");
        check(Integer.valueOf(1).equals(summary.get(BackupFailureParser.CATEGORY_NETWORK)), "network count = 1");
    }

    private static void testFlagSnapshotCodec() {
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("45763041", Boolean.TRUE);
        base.put("3013", Long.valueOf(1L));
        base.put("3649", Float.valueOf(-1.672f));
        base.put("45659267", "hello \"quoted\"\nline2");
        base.put("_internal_skip", Boolean.TRUE);

        String json = FlagSnapshotCodec.encode("Before test", 1733590000000L, base);
        check(json.contains("\"label\":\"Before test\""), "snapshot includes label");
        check(!json.contains("_internal_skip"), "internal _ keys excluded from snapshots");

        FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(json);
        check(decoded != null, "decode succeeds");
        check("Before test".equals(decoded.label), "decoded label matches");
        check(decoded.timestampMs == 1733590000000L, "decoded timestamp matches");
        check(Boolean.TRUE.equals(decoded.flags.get("45763041")), "decoded boolean matches");
        check(Long.valueOf(1L).equals(decoded.flags.get("3013")), "decoded long matches");
        check("hello \"quoted\"\nline2".equals(decoded.flags.get("45659267")), "decoded escaped string matches");

        Map<String, Object> current = new LinkedHashMap<>();
        current.put("45763041", Boolean.FALSE); // changed
        current.put("3013", Long.valueOf(1L));  // unchanged
        current.put("45754250", Boolean.FALSE); // added
        // 3649 and 45659267 removed

        FlagSnapshotCodec.Diff diff = FlagSnapshotCodec.diff(decoded.flags, current);
        check(diff.added.size() == 1 && diff.added.containsKey("45754250"), "diff added = 1");
        check(diff.removed.size() == 2 && diff.removed.containsKey("3649") && diff.removed.containsKey("45659267"), "diff removed = 2");
        check(diff.changed.size() == 1 && diff.changed.containsKey("45763041"), "diff changed = 1");
        check(!diff.isEmpty(), "diff non-empty");

        FlagSnapshotCodec.Diff emptyDiff = FlagSnapshotCodec.diff(decoded.flags, decoded.flags);
        check(emptyDiff.isEmpty(), "identical maps produce empty diff");
    }

    private static void testRepositoryInvariants(Path repoDir) throws Exception {
        String sharedPatch = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/extension/SharedExtensionPatch.kt"),
                StandardCharsets.UTF_8);
        check(sharedPatch.contains("FullSpeedNetworkService"), "SharedExtensionPatch must declare FullSpeedNetworkService");
        check(sharedPatch.contains("FullSpeedScheduleReceiver"), "SharedExtensionPatch must declare FullSpeedScheduleReceiver");
        check(sharedPatch.contains("dataSync"), "FullSpeedNetworkService must declare dataSync foregroundServiceType");

        String settingsScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/MorpheSettingsScreen.java"),
                StandardCharsets.UTF_8);
        check(settingsScreen.contains("mjyoke1111/gphotos-ultimate"), "MorpheSettingsScreen GITHUB_URL must point to gphotos-ultimate");
        check(settingsScreen.contains("Full-Speed Background Network"), "MorpheSettingsScreen must expose Full-Speed Background Network");
        check(settingsScreen.contains("Flag Snapshots"), "MorpheSettingsScreen must expose Developer Flag Snapshots");

        String verifyScript = Files.readString(repoDir.resolve("scripts/verify-bindings.sh"), StandardCharsets.UTF_8);
        check(!verifyScript.contains("/home/akashsriram/"), "verify-bindings.sh must not hardcode developer paths");

        // Regression guards for Android cold-start startForegroundService() 5-second timeout safety
        String netManager = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedNetworkManager.java"),
                StandardCharsets.UTF_8);
        check(netManager.contains("postDelayed") && netManager.contains("sInitScheduled"),
                "FullSpeedNetworkManager.init must defer cold-start syncState onto main looper once");
        check(netManager.contains("if (sServiceRunning)") && netManager.contains("refreshIfRunning()"),
                "FullSpeedNetworkManager.startService must avoid redundant startForegroundService calls");
        check(netManager.contains("catch (IllegalStateException"),
                "FullSpeedNetworkManager.startService must try startService() first and fall back on IllegalStateException");
        check(netManager.contains("public static void applyConfig("),
                "FullSpeedNetworkManager must expose atomic applyConfig");

        String netService = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedNetworkService.java"),
                StandardCharsets.UTF_8);
        int onCreateIdx = netService.indexOf("public void onCreate()");
        int onStartIdx = netService.indexOf("public int onStartCommand(");
        check(onCreateIdx >= 0 && onStartIdx > onCreateIdx
                        && netService.substring(onCreateIdx, onStartIdx).contains("startAsForeground("),
                "FullSpeedNetworkService.onCreate must promote to foreground immediately");
        check(!netService.contains("return START_STICKY;"),
                "FullSpeedNetworkService must use START_NOT_STICKY to avoid cold-restart RemoteServiceException loops");
        check(!netService.contains("getApplicationInfo().icon"),
                "FullSpeedNetworkService must use a monochrome vector status-bar icon, not launcher adaptive icon");
        check(netService.contains("public void onTimeout(int startId, int fgsType)"),
                "FullSpeedNetworkService must handle Android 15+ dataSync FGS timeout gracefully");
        check(netService.contains("ACTION_STOP_NOW") && netService.contains("Stop Boost"),
                "FullSpeedNetworkService must expose interactive Stop Boost notification action");

        String ledgerScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/backup/health/QuotaLedgerScreen.java"),
                StandardCharsets.UTF_8);
        check(ledgerScreen.contains("setVerticalFadingEdgeEnabled(true)"),
                "QuotaLedgerScreen must enable vertical fading edge to avoid hard descender clipping");

        String snapManager = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/developer/FlagSnapshotManager.java"),
                StandardCharsets.UTF_8);
        check(snapManager.contains("importSnapshotJson("),
                "FlagSnapshotManager must support validated JSON import");

        String rescueManager = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/storage/StorageRescueManager.java"),
                StandardCharsets.UTF_8);
        check(rescueManager.contains("PREF_KEY_ENABLED") && rescueManager.contains("getBoolean(PREF_KEY_ENABLED, false)"),
                "StorageRescueManager must default OFF (stock-first)");
        check(!rescueManager.contains("OPEN_READWRITE") && !rescueManager.contains(".delete("),
                "StorageRescueManager v1 must remain strictly read-only / non-destructive");

        String libraryManager = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/library/LibraryPowerManager.java"),
                StandardCharsets.UTF_8);
        check(libraryManager.contains("PREF_KEY_ENABLED") && libraryManager.contains("getBoolean(PREF_KEY_ENABLED, false)"),
                "LibraryPowerManager must default OFF (stock-first)");

        check(settingsScreen.contains("Storage Rescue Planner"), "MorpheSettingsScreen must expose Storage Rescue Planner");
        check(settingsScreen.contains("Smart Views & Date Audit"), "MorpheSettingsScreen must expose Library Power");
        check(settingsScreen.contains("setHorizontalFadingEdgeEnabled(true)"),
                "MorpheSettingsScreen overview chips row must enable smooth horizontal fading edge");
        check(settingsScreen.contains("setOnApplyWindowInsetsListener"),
                "MorpheSettingsScreen must handle system nav-bar insets cleanly across Android 6-16");

        // Android 15-16 FGS timeout, Stop Boost broadcast routing, & action validation invariants
        check(netService.contains("public void onTimeout(int startId, int fgsType)")
                        && !netService.contains("stopSelf(startId)"),
                "FullSpeedNetworkService.onTimeout must call unconditional stopSelf() on Android 15-16");
        check(netService.contains("PendingIntent.getBroadcast(this, STOP_ACTION_REQUEST_CODE"),
                "Stop Boost notification action must route via non-exported broadcast receiver");

        String schedReceiver = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedScheduleReceiver.java"),
                StandardCharsets.UTF_8);
        check(schedReceiver.contains("ACTION_STOP_NOW.equals(action)")
                        && schedReceiver.contains("ACTION_SCHEDULE_TICK.equals(action)")
                        && schedReceiver.contains("ACTION_TIMED_EXPIRE.equals(action)"),
                "FullSpeedScheduleReceiver must explicitly validate allowed intent actions");

        check(netManager.contains("if (timedUntilMs > 0L && !FullSpeedSchedule.isTimedBoostActive(System.currentTimeMillis(), timedUntilMs))"),
                "FullSpeedNetworkManager.isEnabled must return false after timed boost expiry");

        // Clipboard import DoS / URI safety invariants
        String snapScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/developer/FlagSnapshotScreen.java"),
                StandardCharsets.UTF_8);
        check(!snapScreen.contains("coerceToText"),
                "FlagSnapshotScreen must not synchronously coerce external content:// clipboard URIs");

        check(snapManager.contains("MAX_SNAPSHOT_BYTES") && snapManager.contains("sanitizeLabel"),
                "FlagSnapshotManager must enforce UTF-8 byte cap and label sanitization");

        // Storage Rescue master enable & Library Power FUSE / stock-first invariants
        String rescueScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/storage/StorageRescueScreen.java"),
                StandardCharsets.UTF_8);
        check(rescueScreen.contains("Enable Storage Rescue") && rescueScreen.contains("applyConfig("),
                "StorageRescueScreen must expose stock-first master toggle persisted via applyConfig");

        String libraryScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/library/LibraryPowerScreen.java"),
                StandardCharsets.UTF_8);
        check(libraryScreen.contains("if (initiallyEnabled)") && libraryScreen.contains("executor.shutdownNow()"),
                "LibraryPowerScreen must gate scans on master toggle and cancel on dismiss");
        check(libraryManager.contains("sidecarDirCache") && libraryManager.contains("buildReadOnlyCloudIndex(appContext, scanned)"),
                "LibraryPowerManager must cache .json dir listings and filter SQLite cloud index against local items");
    }

    private static void testTimedBoostHelpers() {
        long now = 1_700_000_000_000L;
        check(!FullSpeedSchedule.isTimedBoostActive(now, 0L), "timed boost inactive at 0");
        check(!FullSpeedSchedule.isTimedBoostActive(now, now), "timed boost inactive at exact expiry");
        check(!FullSpeedSchedule.isTimedBoostActive(now, now - 1000L), "timed boost inactive in past");
        check(FullSpeedSchedule.isTimedBoostActive(now, now + 60_000L), "timed boost active in future");

        check(FullSpeedSchedule.remainingMinutes(now, 0L) == 0, "remainingMinutes 0 when unset");
        check(FullSpeedSchedule.remainingMinutes(now, now) == 0, "remainingMinutes 0 at expiry");
        check(FullSpeedSchedule.remainingMinutes(now, now + 1L) == 1, "remainingMinutes rounds up sub-minute to 1");
        check(FullSpeedSchedule.remainingMinutes(now, now + 60_000L) == 1, "remainingMinutes exact 1m");
        check(FullSpeedSchedule.remainingMinutes(now, now + 61_000L) == 2, "remainingMinutes 61s -> 2m");
        check(FullSpeedSchedule.remainingMinutes(now, now + 3_600_000L) == 60, "remainingMinutes 1h -> 60m");

        check("0s".equals(FullSpeedSchedule.formatDuration(0L)), "formatDuration 0s");
        check("45s".equals(FullSpeedSchedule.formatDuration(45_000L)), "formatDuration 45s");
        check("12m".equals(FullSpeedSchedule.formatDuration(12 * 60_000L)), "formatDuration 12m");
        check("1h".equals(FullSpeedSchedule.formatDuration(60 * 60_000L)), "formatDuration 1h");
        check("1h 24m".equals(FullSpeedSchedule.formatDuration(84 * 60_000L)), "formatDuration 1h 24m");
    }

    private static void testStorageRescuePlanner() {
        check(StorageRescuePlanner.isRawHeicOrMotion("IMG_001.DNG", "image/x-adobe-dng"), "DNG is RAW");
        check(StorageRescuePlanner.isRawHeicOrMotion("photo.heic", "image/heic"), "HEIC is skipped");
        check(StorageRescuePlanner.isRawHeicOrMotion("MVIMG_20250101_120000.jpg", "image/jpeg"), "MVIMG is Motion Photo");
        check(StorageRescuePlanner.isRawHeicOrMotion("PXL_20250101_120000.MP.jpg", "image/jpeg"), ".MP.jpg is Motion Photo");
        check(!StorageRescuePlanner.isRawHeicOrMotion("PXL_20250101_120000.jpg", "image/jpeg"), "standard JPEG is eligible");

        check(StorageRescuePlanner.isVideo("VID_001.mp4", "video/mp4"), "MP4 is video");
        check(StorageRescuePlanner.isVideo("clip.MOV", ""), "MOV extension is video");
        check(!StorageRescuePlanner.isVideo("photo.jpg", "image/jpeg"), "JPEG is not video");

        long now = 1_750_000_000_000L;
        long day = StorageRescuePlanner.MILLIS_PER_DAY;
        check(StorageRescuePlanner.isProtectedByRecentFloor(now - 5 * day, now, 30), "5d old protected under 30d floor");
        check(!StorageRescuePlanner.isProtectedByRecentFloor(now - 40 * day, now, 30), "40d old eligible under 30d floor");
        check(StorageRescuePlanner.isProtectedByRecentFloor(now - 500 * day, now, StorageRescuePlanner.KEEP_FOREVER), "Forever protects all");
        check(!StorageRescuePlanner.isProtectedByRecentFloor(now - 1000L, now, 0), "0d protects none");
        check(StorageRescuePlanner.isProtectedByRecentFloor(0L, now, 30), "unknown capture time fails closed under active recency floor");

        long jpgSaved = StorageRescuePlanner.estimateSavedBytes("a.jpg", "image/jpeg", 10_000_000L);
        check(jpgSaved == 5_800_000L, "JPEG 0.42 ratio estimates 58% saved");
        long vidSaved = StorageRescuePlanner.estimateSavedBytes("v.mp4", "video/mp4", 100_000_000L);
        check(vidSaved == 45_000_000L, "Video 0.55 ratio estimates 45% saved");
        check(StorageRescuePlanner.estimateSavedBytes("raw.dng", "image/x-adobe-dng", 25_000_000L) == 0L, "RAW estimates 0 saved by default");
        check(StorageRescuePlanner.estimateSavedBytes("raw.dng", "image/x-adobe-dng", 20_000_000L, false) == 15_000_000L,
                "RAW estimates 75% saved when skipRawHeicMotion=false");
        check(StorageRescuePlanner.estimateSavedBytes("MVIMG_20250101_120000.jpg", "image/jpeg", 10_000_000L, false) == 5_800_000L,
                "Motion Photo estimates JPEG savings when skipRawHeicMotion=false");

        List<StorageRescuePlanner.MediaItem> items = Arrays.asList(
                new StorageRescuePlanner.MediaItem("PXL_old_verified.jpg", "image/jpeg", 8_000_000L, now - 60 * day, true, "Camera"),
                new StorageRescuePlanner.MediaItem("PXL_recent_verified.jpg", "image/jpeg", 6_000_000L, now - 5 * day, true, "Camera"),
                new StorageRescuePlanner.MediaItem("PXL_old_unverified.jpg", "image/jpeg", 5_000_000L, now - 90 * day, false, "Camera"),
                new StorageRescuePlanner.MediaItem("RAW_shot.dng", "image/x-adobe-dng", 24_000_000L, now - 100 * day, true, "Camera"),
                new StorageRescuePlanner.MediaItem("VID_4k.mp4", "video/mp4", 120_000_000L, now - 50 * day, true, "Camera"),
                new StorageRescuePlanner.MediaItem("tiny.jpg", "image/jpeg", 50_000L, now - 50 * day, true, "Camera")
        );

        StorageRescuePlanner.Policy pol = new StorageRescuePlanner.Policy(30, true, false);
        StorageRescuePlanner.Plan plan = StorageRescuePlanner.buildDryRunPlan(items, pol, now);
        check(plan.totalScannedCount == 6, "totalScannedCount == 6");
        check(plan.skippedRawHeicMotionCount == 1, "RAW skipped == 1");
        check(plan.skippedVideoCount == 0, "videos not skipped");
        check(plan.skippedSmallOrOtherCount == 1, "tiny JPEG skipped == 1");
        check(plan.reencodeCandidateCount == 4, "4 reencode candidates (3 JPEGs + 1 video)");
        check(plan.verifiedFreeableCount == 4, "4 old cloud-verified items freeable");
        check(plan.protectedRecentCount == 1, "1 recent verified item protected");
        check(plan.unverifiedKeptLocalCount == 1, "1 unverified item kept local");
        check(plan.estimatedQuotaSavedBytes > 50_000_000L, "estimated savings > 50 MB");
        check(!plan.largestCandidates.isEmpty() && "VID_4k.mp4".equals(plan.largestCandidates.get(0).filename),
                "largest candidate sorted first");

        StorageRescuePlanner.Policy noVidPol = new StorageRescuePlanner.Policy(30, true, true);
        StorageRescuePlanner.Plan noVid = StorageRescuePlanner.buildDryRunPlan(items, noVidPol, now);
        check(noVid.skippedVideoCount == 1 && noVid.reencodeCandidateCount == 3, "skipVideos excludes video candidate");
        String noVidReport = StorageRescuePlanner.formatPlanReport(noVid, noVidPol);
        check(!noVidReport.contains("VID_4k.mp4 — 114.4 MB [Camera] (cloud-verified, ~"),
                "skipVideos report must NOT print estimated saved on skipped video");

        StorageRescuePlanner.Plan includeRaw = StorageRescuePlanner.buildDryRunPlan(items, new StorageRescuePlanner.Policy(30, false, false), now);
        check(includeRaw.skippedRawHeicMotionCount == 0 && includeRaw.reencodeCandidateCount == 5,
                "skipRawHeicMotion=false includes RAW item as reencode candidate");

        // Control-character round-trip check for FlagSnapshotCodec
        java.util.Map<String, Object> ctrlFlags = new java.util.LinkedHashMap<>();
        ctrlFlags.put("45763041", "a\bb\fc\u0007d");
        String ctrlJson = FlagSnapshotCodec.encode("Ctrl\tLabel", 1_750_000_000_000L, ctrlFlags);
        check(!ctrlJson.contains("\u0007") && ctrlJson.contains("\\u0007"), "FlagSnapshotCodec escapes ASCII control chars");
        FlagSnapshotCodec.Snapshot ctrlDecoded = FlagSnapshotCodec.decode(ctrlJson);
        check(ctrlDecoded != null && "a\bb\fc\u0007d".equals(ctrlDecoded.flags.get("45763041")),
                "FlagSnapshotCodec round-trips escaped control characters");

        String report = StorageRescuePlanner.formatPlanReport(plan, pol);
        check(report.contains("Dry-Run Estimate (zero files modified)"), "report must declare dry-run zero-modification");
        check(report.toLowerCase().contains("estimated"), "report must label savings as estimated");
        check(!report.toLowerCase().contains("reclaimed"), "report must NEVER claim bytes were reclaimed in dry-run");
    }

    private static void testLibraryDateParser() {
        LibraryDateParser.ParsedDate pxl = LibraryDateParser.parseFromFilename("PXL_20250412_183045123.jpg");
        check(pxl != null && "2025-04-12 18:30:45 UTC".equals(pxl.formattedUtc)
                && LibraryDateParser.SOURCE_FILENAME.equals(pxl.source), "parse PXL_ filename");

        LibraryDateParser.ParsedDate img = LibraryDateParser.parseFromFilename("IMG_20240819_142210.jpg");
        check(img != null && "2024-08-19 14:22:10 UTC".equals(img.formattedUtc), "parse IMG_ filename");

        LibraryDateParser.ParsedDate wa = LibraryDateParser.parseFromFilename("IMG-20231105-WA0012.jpg");
        check(wa != null && "2023-11-05 12:00:00 UTC".equals(wa.formattedUtc), "parse WhatsApp WA filename");

        LibraryDateParser.ParsedDate shot = LibraryDateParser.parseFromFilename("Screenshot_20260115-091233.png");
        check(shot != null && "2026-01-15 09:12:33 UTC".equals(shot.formattedUtc), "parse Screenshot_ filename");

        LibraryDateParser.ParsedDate spaced = LibraryDateParser.parseFromFilename("2024-03-21 11.45.00.jpg");
        check(spaced != null && "2024-03-21 11:45:00 UTC".equals(spaced.formattedUtc), "parse YYYY-MM-DD HH.MM.SS");

        check(LibraryDateParser.parseFromFilename("IMG_20230229_120000.jpg") == null, "reject non-leap Feb 29");
        check(LibraryDateParser.parseFromFilename("IMG_20240229_120000.jpg") != null, "accept leap-year Feb 29");
        check(LibraryDateParser.parseFromFilename("random_vacation.jpg") == null, "null when no date pattern");

        String sidecar = "{\"title\":\"a.jpg\",\"creationTime\":{\"timestamp\":\"1700000000\"},\"photoTakenTime\":{\"timestamp\":\"1609459200\",\"formatted\":\"Jan 1, 2021\"}}";
        LibraryDateParser.ParsedDate sc = LibraryDateParser.parseFromTakeoutSidecarJson(sidecar);
        check(sc != null && sc.epochMs == 1_609_459_200_000L
                && "2021-01-01 00:00:00 UTC".equals(sc.formattedUtc)
                && LibraryDateParser.SOURCE_TAKEOUT_SIDECAR.equals(sc.source), "parse Takeout photoTakenTime");

        check(!LibraryDateParser.hasDateDrift(pxl.epochMs + 3600_000L, pxl.epochMs), "1h difference is not >24h drift");
        check(LibraryDateParser.hasDateDrift(pxl.epochMs + 90_000_000L, pxl.epochMs), ">24h difference is date drift");
        check(LibraryDateParser.hasDateDrift(0L, pxl.epochMs), "missing dateTaken is drift");

        check(LibraryDateParser.isScreenshot("Screenshot_20260115-091233.png", "Screenshots"), "detect screenshot");
        check(LibraryDateParser.isMessagingMedia("IMG-20231105-WA0012.jpg", "WhatsApp Images"), "detect messaging media");
        check(LibraryDateParser.isLargeVideo("video/mp4", 60L * 1024 * 1024, LibraryDateParser.DEFAULT_LARGE_VIDEO_BYTES), "detect large video");
        check(!LibraryDateParser.isLargeVideo("video/mp4", 10L * 1024 * 1024, LibraryDateParser.DEFAULT_LARGE_VIDEO_BYTES), "small video not large");

        List<LibraryDateParser.MediaRecord> recs = Arrays.asList(
                new LibraryDateParser.MediaRecord("Screenshot_20260115-091233.png", "Screenshots", "image/png", 1_200_000L, shot.epochMs, true, shot),
                new LibraryDateParser.MediaRecord("IMG-20231105-WA0012.jpg", "WhatsApp Images", "image/jpeg", 450_000L, shot.epochMs, false, wa),
                new LibraryDateParser.MediaRecord("VID_20250412_183045.mp4", "Camera", "video/mp4", 80_000_000L, pxl.epochMs, false, pxl)
        );
        LibraryDateParser.LibrarySummary sum = LibraryDateParser.summarize(recs);
        check(sum.totalItems == 3, "summary totalItems == 3");
        check(sum.screenshotCount == 1, "summary screenshotCount == 1");
        check(sum.messagingCount == 1, "summary messagingCount == 1");
        check(sum.largeVideoCount == 1, "summary largeVideoCount == 1");
        check(sum.localOnlyCount == 2, "summary localOnlyCount == 2");
        check(sum.driftedDateCount == 1 && sum.driftedSamples.size() == 1, "summary driftedDateCount == 1");

        String manifest = LibraryDateParser.exportManifestJson(recs, 1_760_000_000_000L);
        check(manifest.contains("\"manifest_version\": 1") && manifest.contains("\"generator\": \"GPhotos Ultimate\"")
                && manifest.contains("\"item_count\": 3") && manifest.contains("IMG-20231105-WA0012.jpg"),
                "manifest v1 JSON structure valid");
    }

    public static void main(String[] args) throws Exception {
        Path repoDir = Paths.get("").toAbsolutePath();
        testFullSpeedSchedule();
        testTimedBoostHelpers();
        testBackupFailureParser();
        testFlagSnapshotCodec();
        testStorageRescuePlanner();
        testLibraryDateParser();
        testRepositoryInvariants(repoDir);
        System.out.println("Passed " + checks + " GPhotos Ultimate checks.");
    }
}
