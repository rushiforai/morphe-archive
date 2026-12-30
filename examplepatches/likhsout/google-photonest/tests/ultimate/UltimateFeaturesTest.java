import app.morphe.extension.shared.patches.branding.AppIconPlanner;
import app.morphe.extension.shared.settings.SettingsHubModel;
import app.morphe.extension.shared.patches.backup.health.BackupFailureParser;
import app.morphe.extension.shared.patches.backup.DcimFlagPlanner;
import app.morphe.extension.shared.patches.developer.SettingsBackupCodec;
import app.morphe.extension.shared.patches.backup.health.BackupHistory;
import app.morphe.extension.shared.patches.backup.health.BackupPendingPlanner;
import app.morphe.extension.shared.patches.backup.hold.BackupHoldPlanner;
import app.morphe.extension.shared.patches.comfort.ComfortHiddenReport;
import app.morphe.extension.shared.patches.developer.FlagSnapshotCodec;
import app.morphe.extension.shared.patches.library.LibraryDateParser;
import app.morphe.extension.shared.patches.network.FullSpeedSchedule;
import app.morphe.extension.shared.patches.storage.StorageRescuePlanner;
import app.morphe.extension.shared.patches.toolkit.AlbumSearch;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Offline unit & invariant regression tests for Google Photonest features:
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

    private static void testSettingsBackupCodec() throws Exception {
        java.util.Map<String, Object> settings = new java.util.LinkedHashMap<>();
        settings.put("morphe_dcim_decoupling_enabled", Boolean.TRUE);
        settings.put("morphe_storage_rescue_keep_days", 30);
        settings.put("morphe_backup_profile", "pixel_xl\n\"flags\":{}}");
        settings.put("morphe_hidden_timeline_buckets", "123,456");
        settings.put("morphe_full_speed_timed_until_ms", 99L);
        settings.put("selected_account_index", 2);
        java.util.Map<String, Object> flags = new java.util.LinkedHashMap<>();
        flags.put("45762698", 1L);
        flags.put("_morphe_flags_seeded", Boolean.TRUE);
        java.util.Map<String, Object> ids = new java.util.LinkedHashMap<>();
        ids.put("45762698", Boolean.TRUE);
        java.util.Map<String, java.util.Map<String, ?>> sections = new java.util.LinkedHashMap<>();
        sections.put("morphe_settings", settings);
        sections.put("flags", flags);
        sections.put("custom_flag_ids", ids);
        sections.put("accounts", settings);
        String text = SettingsBackupCodec.encode(1L, sections);
        SettingsBackupCodec.Backup b = SettingsBackupCodec.decode(text);
        check(b != null && text.startsWith("{") && text.trim().endsWith("}") && text.contains("\"format\":\"" + SettingsBackupCodec.HEADER + "\""), "settings export round-trips as one JSON object");
        java.util.Map<String, Object> s2 = b.sections.get("morphe_settings");
        check(Boolean.TRUE.equals(s2.get("morphe_dcim_decoupling_enabled")) && Integer.valueOf(30).equals(s2.get("morphe_storage_rescue_keep_days")),
                "settings export keeps value types");
        check("pixel_xl\n\"flags\":{}}".equals(s2.get("morphe_backup_profile")), "a value containing awkward characters cannot break the format");
        check(!s2.containsKey("morphe_hidden_timeline_buckets") && !s2.containsKey("morphe_full_speed_timed_until_ms")
                && !s2.containsKey("selected_account_index"), "folder, timer and account state is never exported");
        check(Long.valueOf(1L).equals(b.sections.get("flags").get("45762698")) && !b.sections.get("flags").containsKey("_morphe_flags_seeded"),
                "flag overrides are exported without internal markers");
        check(b.sections.get("custom_flag_ids").containsKey("45762698") && !b.sections.containsKey("accounts"),
                "custom flag ids travel and unknown preference files are dropped");
        check(SettingsBackupCodec.decode("{\"label\":\"x\",\"entries\":[]}") == null && SettingsBackupCodec.decode(null) == null,
                "JSON without the format tag is rejected");
        String foreign = "{ \"format\" : \"" + SettingsBackupCodec.HEADER + "\", \"sections\" : {\n \"accounts\": {\"label\":\"a\",\"timestampMs\":1,\"entries\":[{\"k\":\"x\",\"t\":\"B\",\"v\":\"true\"}]},\n"
                + " \"morphe_settings\": {\"label\":\"a\",\"timestampMs\":1,\"entries\":[{\"k\":\"bad key!\",\"t\":\"B\",\"v\":\"true\"},{\"k\":\"ok_key\",\"t\":\"B\",\"v\":\"true\"}]} } }";
        SettingsBackupCodec.Backup f = SettingsBackupCodec.decode(foreign);
        check(f != null && f.sections.size() == 1 && f.sections.get("morphe_settings").size() == 1, "import ignores unknown files and malformed keys");
        StringBuilder big = new StringBuilder(text.trim());
        while (big.length() <= SettingsBackupCodec.MAX_BYTES) big.append("          ");
        check(SettingsBackupCodec.decode(big.toString()) == null, "oversized settings file is rejected");
        check(SettingsBackupCodec.decode(text.replace(SettingsBackupCodec.HEADER, "OTHER-FORMAT")) == null
                && SettingsBackupCodec.decode(text.substring(0, text.length() / 2)) == null, "wrong format tag or a cut-off file is rejected");
        java.nio.file.Path src = java.nio.file.Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String manager = Files.readString(src.resolve("patches/developer/SettingsBackupManager.java"));
        check(!manager.contains("Service") && !manager.contains("AlarmManager") && !manager.contains("coerceToText"),
                "settings backup starts no service or alarm and never coerces clipboard items");
        String screen = Files.readString(src.resolve("settings/MorpheSettingsScreen.java"));
        check(screen.indexOf("SettingsBackupManager.apply(") == screen.lastIndexOf("SettingsBackupManager.apply(")
                && screen.indexOf("SettingsBackupManager.apply(") > screen.indexOf("\"Import settings?\""),
                "settings import writes only after the confirmation dialog");
        check(screen.contains("f.createDocument(\"photonest-settings-") && screen.contains("\".json\", \"application/json\")") && screen.contains("bos.size() <= SettingsBackupCodec.MAX_BYTES")
                && !screen.contains("readClipboardText(activity)"),
                "settings export goes to a picked file and import reads a size-capped file, not the clipboard");
    }

    private static void testDcimFlagPlanner() throws Exception {
        String root = "/storage/emulated/0/DCIM/";
        check(DcimFlagPlanner.needsChange(root + "Restored/a.jpg", 1, true), "decouple ON clears the camera flag of a DCIM subfolder item");
        check(DcimFlagPlanner.expectedFlag(root + "CamScanner/b.jpg", 1, true) == 0, "decoupled DCIM subfolder item is not a camera item");
        check(DcimFlagPlanner.needsChange(root + "Restored/a.jpg", 0, false), "decouple OFF puts a DCIM subfolder item back under Camera");
        check(!DcimFlagPlanner.needsChange(root + "Restored/a.jpg", 0, true), "already decoupled item is left alone");
        check(!DcimFlagPlanner.needsChange(root + "Camera/IMG_1.jpg", 1, true), "Camera roll items are never decoupled");
        check(!DcimFlagPlanner.needsChange(root + "100ANDRO/IMG_1.jpg", 1, true), "100* camera folders are never decoupled");
        check(!DcimFlagPlanner.needsChange(root + "IMG_root.jpg", 1, true), "files directly in DCIM are never decoupled");
        check(!DcimFlagPlanner.needsChange("/storage/emulated/0/Pictures/x.jpg", 0, false), "folders outside DCIM are never touched");
        check(!DcimFlagPlanner.needsChange(root + "Restored/a.jpg", -1, true), "rows with an undecided flag are never touched");
        check(DcimFlagPlanner.needsChange(root + "Restored/camera1.jpg", 1, true), "a filename starting with camera does not exempt its folder");
        java.nio.file.Path src = java.nio.file.Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String resync = Files.readString(src.resolve("patches/toolkit/DcimFlagResync.java"));
        check(resync.contains("DcimFlagPlanner.needsChange(") && resync.contains("beginTransaction"), "DCIM resync uses the planner inside one transaction");
        String settings = Files.readString(src.resolve("settings/MorpheSettingsScreen.java"));
        check(settings.indexOf("DcimFlagResync.run(") == settings.lastIndexOf("DcimFlagResync.run(") && settings.indexOf("DcimFlagResync.run(") > settings.indexOf("setDcimDecouplingEnabled(activity, c)"),
                "DCIM resync runs only from the switch handler");
    }

    private static void testAlbumSearch() throws Exception {
        List<String> titles = Arrays.asList("Summer Trip 2024", "Family", "summer bbq", "Übung", "Trip to Cox's Bazar", null);
        check(AlbumSearch.matches("Summer Trip 2024", "SUMMER") && AlbumSearch.matches("Summer Trip 2024", "  trip   summer ")
                && !AlbumSearch.matches("Summer Trip 2024", "summer family"), "album search ignores case and needs every word");
        check(AlbumSearch.matches("Family", "") && AlbumSearch.matches("Family", null) && AlbumSearch.matches(null, " ")
                && !AlbumSearch.matches(null, "x") && AlbumSearch.matches("Übung", "übu"), "empty query matches all; null title is safe");
        check(AlbumSearch.order(titles, null, "").equals(Arrays.asList(0, 1, 2, 3, 4, 5)), "no query and nothing ticked keeps the list order");
        List<Boolean> ticked = Arrays.asList(false, true, false, false, true, false);
        check(AlbumSearch.order(titles, ticked, "").equals(Arrays.asList(1, 4, 0, 2, 3, 5)), "ticked albums are listed first");
        check(AlbumSearch.order(titles, ticked, "trip").equals(Arrays.asList(4, 0)), "search shows only matches, ticked first");
        check(AlbumSearch.order(titles, ticked, "zzz").isEmpty() && AlbumSearch.order(null, null, "a").isEmpty()
                && AlbumSearch.order(titles, Arrays.asList(true), "summer").equals(Arrays.asList(0, 2)), "no match, null list and short ticked list are safe");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String dialog = new String(Files.readAllBytes(root.resolve("patches/toolkit/NativeToolkitDialog.java")), StandardCharsets.UTF_8);
        check(dialog.contains("AlbumSearch.order(titles, ticked, query)") && dialog.contains("albums.size() >= AlbumSearch.MIN_ALBUMS_FOR_SEARCH"),
                "Toolkit album list is searchable through AlbumSearch");
        check(dialog.contains("public static void showForAlbum(Activity activity, String albumKey)")
                && dialog.contains("public static void show(Activity activity) { open(activity, null); }")
                && dialog.contains("currentCriteria.source = StorageScanner.SourceType.ALBUMS;\n            currentCriteria.albumsInclude.add(presetAlbum);"),
                "Toolkit can open with one album ticked, and a plain open never inherits a preset");

        List<String> keys = Arrays.asList("AF1QipShortKeyAAAAAAAA", "AF1QipShortKeyAAAAAAAABBBB", "abc", null, "AF1QipOtherAlbumKey99");
        check("abc".equals(AlbumSearch.pickKey(keys, Arrays.asList("zzz", "abc")))
                && AlbumSearch.pickKey(keys, Arrays.asList("xxabcxx")) == null, "a short album key is only matched exactly");
        check("AF1QipShortKeyAAAAAAAABBBB".equals(AlbumSearch.pickKey(keys, Arrays.asList(null, "Collection{key=AF1QipShortKeyAAAAAAAABBBB, account=1}")))
                && "AF1QipShortKeyAAAAAAAA".equals(AlbumSearch.pickKey(keys, Arrays.asList("Collection{key=AF1QipShortKeyAAAAAAAA}", "AF1QipShortKeyAAAAAAAA"))),
                "the longest contained album key wins, and an exact match wins over it");
        check(AlbumSearch.pickKey(keys, Arrays.asList("nothing here", "")) == null && AlbumSearch.pickKey(null, Arrays.asList("abc")) == null
                && AlbumSearch.pickKey(keys, null) == null && AlbumSearch.pickKey(new ArrayList<String>(), Arrays.asList("abc")) == null,
                "an unknown album resolves to nothing instead of a guess");

        String shortcut = new String(Files.readAllBytes(root.resolve("patches/toolkit/AlbumToolkitShortcut.java")), StandardCharsets.UTF_8);
        check(shortcut.contains("getBoolean(KEY_ENABLED, false)") && shortcut.contains("KEY_ENABLED = \"morphe_album_toolkit_shortcut\""),
                "Toolkit button in albums is OFF by default");
        check(shortcut.contains("if (activity == null || !ToolkitBindings.isPatchIncluded() || !isEnabled(activity)) return;")
                && shortcut.indexOf("!isEnabled(activity)) return;") < shortcut.indexOf("new Handler("),
                "album screen is left untouched while the Toolkit button is OFF");
        check(shortcut.contains("\"android.support.v7.widget.Toolbar\"") && shortcut.contains("method.getReturnType() == Menu.class")
                && shortcut.contains("if (menu.findItem(MENU_ITEM_ID) != null) return true;")
                && shortcut.contains("if (activity.isFinishing() || !isEnabled(activity)) return;"),
                "album shortcut sits in Photos' own top bar once, and stops when switched OFF");
        check(shortcut.indexOf("if (viewerIsOpen(content)) {") > 0
                && shortcut.indexOf("if (viewerIsOpen(content)) {") < shortcut.indexOf("} else if (addToTopBar(content)) {")
                && shortcut.contains("menu.removeItem(MENU_ITEM_ID)") && shortcut.contains("} else if (!barSeen && fallback == null"),
                "album shortcut is taken away while a single photo is open, and a hidden bar does not bring out the round button");
        check(!shortcut.contains("java.util.function") && !shortcut.contains("List.of(") && !shortcut.contains("startService")
                && !shortcut.contains("AlarmManager") && !shortcut.contains("registerReceiver"),
                "album shortcut uses no API 24+ functional types and starts no background work");
        String settings = new String(Files.readAllBytes(root.resolve("settings/MorpheSettingsScreen.java")), StandardCharsets.UTF_8);
        check(settings.contains("AlbumToolkitShortcut.isEnabled(activity), c -> {") && settings.contains("\"OFF — Album screens are unchanged\""),
                "Morphe Settings has the Toolkit-button-in-albums switch");
        String patch = new String(Files.readAllBytes(Paths.get("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/flags/ToolkitBindingsPatch.kt")), StandardCharsets.UTF_8);
        check(patch.contains("AlbumActivityOnCreateFingerprint.methodOrNull?.addInstruction("),
                "a Photos build without the album screen keeps the Toolkit patch working");
    }

    private static void testBackupPendingPlanner() throws Exception {
        BackupPendingPlanner.resetAttempts();
        BackupPendingPlanner.Item cam = new BackupPendingPlanner.Item("k1", "IMG_1.jpg", "Camera", 2048, 1L, true, false, true, false, "");
        BackupPendingPlanner.Item queued = new BackupPendingPlanner.Item("k2", "IMG_2.jpg", "Camera", 10, 2L, true, false, true, true, "state=3");
        BackupPendingPlanner.Item folder = new BackupPendingPlanner.Item("k3", "wa.jpg", "WhatsApp Images", 10, 3L, false, false, true, false, "");
        BackupPendingPlanner.Item video = new BackupPendingPlanner.Item("k4", "VID_1.mp4", "Camera", 10, 4L, true, true, true, false, "");
        BackupPendingPlanner.Item gone = new BackupPendingPlanner.Item("k5", "old.jpg", "Camera", 10, 5L, true, false, false, true, "");
        List<BackupPendingPlanner.Item> all = Arrays.asList(cam, queued, folder, video, gone, cam);

        check(BackupPendingPlanner.REASON_WAITING.equals(BackupPendingPlanner.classify(cam, false)), "camera item waits");
        check(BackupPendingPlanner.REASON_QUEUED.equals(BackupPendingPlanner.classify(queued, false)), "queue row wins over waiting");
        check(BackupPendingPlanner.REASON_FOLDER.equals(BackupPendingPlanner.classify(folder, false)), "device folder reason");
        check(BackupPendingPlanner.REASON_WAITING.equals(BackupPendingPlanner.classify(video, false)), "video backs up when photos-only is off");
        check(BackupPendingPlanner.REASON_VIDEO_SKIPPED.equals(BackupPendingPlanner.classify(video, true)), "video skipped when photos-only is on");
        check(BackupPendingPlanner.REASON_MISSING.equals(BackupPendingPlanner.classify(gone, false)), "missing source beats queue row");
        check(BackupPendingPlanner.isVideoName("a.MOV", null) && BackupPendingPlanner.isVideoName("x", "video/mp4")
                && !BackupPendingPlanner.isVideoName("a.jpg", "image/jpeg"), "video detection");

        check(BackupPendingPlanner.selectRetryKeys(all, false, 200).equals(Arrays.asList("k1", "k2", "k4")),
                "bulk retry: unique camera + queued keys only, never device folders or missing files");
        check(BackupPendingPlanner.selectRetryKeys(all, true, 200).equals(Arrays.asList("k1", "k2")), "bulk retry respects Upload photos only");
        check(BackupPendingPlanner.selectRetryKeys(all, false, 1).equals(Collections.singletonList("k1")), "bulk retry honours the cap");
        check(BackupPendingPlanner.selectRetryKeys(null, false, 200).isEmpty(), "null list is empty");
        check(BackupPendingPlanner.isManuallyRetryable(folder) && !BackupPendingPlanner.isManuallyRetryable(gone),
                "single explicit retry allowed for folder items, refused for missing source");

        BackupPendingPlanner.recordAttempts(Arrays.asList("k1"));
        check(BackupPendingPlanner.isBulkRetryable(cam, false), "one attempt still retryable");
        BackupPendingPlanner.recordAttempts(Arrays.asList("k1"));
        check(BackupPendingPlanner.REASON_REVIEW.equals(BackupPendingPlanner.classify(cam, false))
                && !BackupPendingPlanner.isBulkRetryable(cam, false), "two attempts then manual review");
        BackupPendingPlanner.resetAttempts();

        Map<String, Integer> sum = BackupPendingPlanner.summarize(all, true);
        check(sum.get(BackupPendingPlanner.REASON_WAITING) == 2 && sum.get(BackupPendingPlanner.REASON_VIDEO_SKIPPED) == 1, "summary counts");
        String report = BackupPendingPlanner.formatReport(all, 42, false);
        check(report.contains("Total: 42 (listing 6)") && report.contains("wa.jpg") && !report.contains("k3"),
                "report lists filenames and never dedup keys");
        check("2.0 KB".equals(BackupPendingPlanner.formatSize(2048)) && "10 B".equals(BackupPendingPlanner.formatSize(10)), "size format");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String scanner = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupPendingScanner.java")), StandardCharsets.UTF_8);
        check(scanner.contains("!BackupHealth.isEnabled(context)") && scanner.contains("SQLiteDatabase.OPEN_READONLY")
                && !scanner.contains("OPEN_READWRITE") && !scanner.contains("execSQL"),
                "pending scan is OFF-gated and read-only");
        check(scanner.contains("bs.media_key_on_upload IS NOT NULL") && scanner.contains("FROM backup_queue WHERE dedup_key IN"),
                "items Photos already uploaded are not listed, and the queue comes from backup_queue");
        String screen = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupPendingScreen.java")), StandardCharsets.UTF_8);
        int scanAt = scanner.indexOf("public static Result scan("), probeAt = scanner.indexOf("public static List<BackupPendingPlanner.Item> withProbe(");
        check(scanAt >= 0 && probeAt > scanAt && !scanner.substring(scanAt, probeAt).contains("probe(")
                && scanner.substring(probeAt).contains("!BackupHealth.isEnabled(context)") && !scanner.contains("WHERE filename = ?"),
                "report detail is OFF-gated, batched, and never runs when the list opens");
        int bg = screen.indexOf("BackupPendingScanner.withProbe(app"), write = screen.indexOf("not_backed_up_report.txt"), main = screen.indexOf("MorpheUiPrimitives.copyToClipboard(app");
        check(bg > screen.indexOf("Utils.runOnBackgroundThread(") && write > bg && main > screen.indexOf("Utils.runOnMainThread(", write),
                "report is built and saved off the UI thread, and the clipboard copy returns to it");
        check(screen.contains("if (!BackupHealth.isEnabled(activity))") && screen.contains("BackupHealth.isEnabled(app) && ManualBackupScheduler.start("),
                "pending screen and retry are OFF-gated");
        check(screen.contains("outer.addView(layout)") && !screen.contains("fadedScroll(activity, d, 260)"),
                "pending screen scrolls as one capped area so the dialog buttons are never pushed off screen");

        // Open in Photos
        BackupPendingPlanner.Item withUri = new BackupPendingPlanner.Item("k6", "a.jpg", "Camera", 1, 1L, true, false, true, false, "",
                "/storage/emulated/0/DCIM/Camera/a.jpg", "content://media/external/images/media/42");
        BackupPendingPlanner.Item withPath = new BackupPendingPlanner.Item("k7", "v.mp4", "Camera", 1, 1L, true, true, true, false, "",
                "/storage/emulated/0/DCIM/Camera/v.mp4", null);
        BackupPendingPlanner.Item goneWithPath = new BackupPendingPlanner.Item("k8", "g.jpg", "Camera", 1, 1L, true, false, false, false, "",
                "/storage/emulated/0/DCIM/Camera/g.jpg", "content://media/external/images/media/43");
        BackupPendingPlanner.Item foreignUri = new BackupPendingPlanner.Item("k9", "f.jpg", "Camera", 1, 1L, true, false, true, false, "",
                "relative/f.jpg", "content://com.example.provider/1");
        check(BackupPendingPlanner.canOpen(withUri) && BackupPendingPlanner.canOpen(withPath), "an existing item with a media address or an absolute path can be opened");
        check(!BackupPendingPlanner.canOpen(goneWithPath) && !BackupPendingPlanner.canOpen(foreignUri) && !BackupPendingPlanner.canOpen(cam)
                && !BackupPendingPlanner.canOpen(null), "missing files, other apps' addresses and items without a location are not openable");
        check(BackupPendingPlanner.isMediaStoreUri("content://media/external/images/media/42") && !BackupPendingPlanner.isMediaStoreUri("content://media/")
                && !BackupPendingPlanner.isMediaStoreUri("file:///sdcard/a.jpg") && !BackupPendingPlanner.isMediaStoreUri(null),
                "only device media library addresses are passed to the viewer as-is");
        check("image/*".equals(BackupPendingPlanner.viewMimeType(withUri)) && "video/*".equals(BackupPendingPlanner.viewMimeType(withPath)), "view type follows the item kind");
        String withLocations = BackupPendingPlanner.formatReport(Arrays.asList(withUri, withPath), 2, false);
        check(!withLocations.contains("/storage/") && !withLocations.contains("content://"), "the report never contains a path or a media address");
        // A different copy of something already in the cloud
        BackupPendingPlanner.Item twin = new BackupPendingPlanner.Item("k10", "20261225_202356-COLLAGE.jpg", "Google Photos", 1, 5L, false, false, true, false, "",
                null, null, BackupPendingPlanner.CLOUD_MATCH_NAME_AND_TIME);
        BackupPendingPlanner.Item sameName = new BackupPendingPlanner.Item("k11", "IMG_5965.JPG", "WhatsApp Documents", 1, 5L, false, false, true, false, "",
                null, null, BackupPendingPlanner.CLOUD_MATCH_NAME);
        BackupPendingPlanner.Item camTwin = new BackupPendingPlanner.Item("k12", "IMG_9.jpg", "Camera", 1, 5L, true, false, true, false, "",
                null, null, BackupPendingPlanner.CLOUD_MATCH_NAME_AND_TIME);
        BackupPendingPlanner.Item camSameName = new BackupPendingPlanner.Item("k13", "IMG_10.jpg", "Camera", 1, 5L, true, false, true, false, "",
                null, null, BackupPendingPlanner.CLOUD_MATCH_NAME);
        BackupPendingPlanner.Item goneTwin = new BackupPendingPlanner.Item("k14", "x.jpg", "Camera", 1, 5L, true, false, false, false, "",
                null, null, BackupPendingPlanner.CLOUD_MATCH_NAME_AND_TIME);
        check(BackupPendingPlanner.REASON_CLOUD_TWIN.equals(BackupPendingPlanner.classify(twin, false))
                && BackupPendingPlanner.REASON_CLOUD_SAME_NAME.equals(BackupPendingPlanner.classify(sameName, false)),
                "a device-folder file that resembles a cloud item says so instead of blaming the folder");
        check(BackupPendingPlanner.REASON_CLOUD_TWIN.equals(BackupPendingPlanner.classify(camTwin, false))
                && BackupPendingPlanner.REASON_WAITING.equals(BackupPendingPlanner.classify(camSameName, false))
                && BackupPendingPlanner.REASON_MISSING.equals(BackupPendingPlanner.classify(goneTwin, false)),
                "a name alone never clears a camera item, and a missing file still wins");
        check(BackupPendingPlanner.selectRetryKeys(Arrays.asList(twin, sameName, camTwin, camSameName), false, 200).equals(Collections.singletonList("k13")),
                "items that likely have a cloud copy are left out of bulk retry");
        check(BackupPendingPlanner.REASON_CLOUD_TWIN.startsWith("Likely") && BackupPendingPlanner.REASON_CLOUD_SAME_NAME.startsWith("Possibly")
                && cam.cloudMatch == BackupPendingPlanner.CLOUD_MATCH_NONE
                && new BackupPendingPlanner.Item("k", "a", "", 0, 0, true, false, true, false, "", null, null, 99).cloudMatch == BackupPendingPlanner.CLOUD_MATCH_NONE,
                "a resemblance is worded as a likelihood, defaults to none, and rejects unknown values");
        // An uploaded item can keep a client-made local: media_key while the server key sits in remote_media_key.
        String both = BackupPendingPlanner.realCloudKeySql("rm.", true, true);
        check(both.equals("((rm.media_key IS NOT NULL AND rm.media_key != '' AND rm.media_key NOT LIKE 'local:%')"
                + " OR (rm.remote_media_key IS NOT NULL AND rm.remote_media_key != '' AND rm.remote_media_key NOT LIKE 'local:%'))"),
                "a remote row is a cloud copy when either key column holds a server key");
        check(BackupPendingPlanner.realCloudKeySql("", true, false).equals("(media_key IS NOT NULL AND media_key != '' AND media_key NOT LIKE 'local:%')")
                && BackupPendingPlanner.realCloudKeySql(null, false, true).startsWith("(remote_media_key IS NOT NULL")
                && BackupPendingPlanner.realCloudKeySql("rm.", false, false).isEmpty(),
                "the key test adapts to the columns this Photos version has");
        check(scanner.contains("+ and(realKey(remote, \"rm.\"))") && !scanner.contains("rm.media_key NOT LIKE 'local:%'")
                && scanner.contains("remote_server_keys="),
                "the list uses the two-column key test and the report shows how many server keys a row has");
        int probePick = scanner.indexOf("for (int pass = 0; pass < 2; pass++)");
        check(probePick > scanner.indexOf("public static List<BackupPendingPlanner.Item> withProbe(") && scanner.contains("(it.inCameraFolder || it.hasQueueRow) == (pass == 0)"),
                "report detail covers camera and queued items first, then the newest others, within the same cap");

        int matchAt = scanner.indexOf("private static Map<String, Integer> cloudNameMatches(");
        String matcher = matchAt >= 0 ? scanner.substring(matchAt, scanner.indexOf("private static Map<String, String> probe(")) : "";
        check(matcher.contains("and(real)") && matcher.contains("realKey(remote, \"\")") && matcher.contains("AND state = 0") && matcher.contains("filename IN (")
                && matcher.indexOf("db.rawQuery(") == matcher.lastIndexOf("db.rawQuery("),
                "the resemblance check counts only real, untrashed cloud items and reads remote_media once");

        int openAt = screen.indexOf("private static void openInPhotos("), submitAt = screen.indexOf("private static void submit(");
        String opener = openAt >= 0 && submitAt > openAt ? screen.substring(openAt, submitAt) : "";
        check(opener.contains(".setPackage(activity.getPackageName())") && opener.contains("Intent.ACTION_VIEW")
                && !opener.contains("ManualBackupScheduler") && !opener.contains("delete(") && !opener.contains("insert(") && !opener.contains("update("),
                "Open in Photos stays inside this app and changes nothing");
        check(opener.indexOf("resolveMediaUri(app, item)") > opener.indexOf("Utils.runOnBackgroundThread(")
                && opener.indexOf("activity.startActivity(") > opener.indexOf("Utils.runOnMainThread("),
                "the media library lookup runs off the UI thread and the viewer starts on it");
        check(scanner.contains("first(local, \"content_uri\")") && scanner.contains("it.localPath, it.contentUri"),
                "the scan tolerates a missing content_uri column and the report detail keeps item locations");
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
        String gmsPatch = Files.readString(repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt"), StandardCharsets.UTF_8);
        String bindings = Files.readString(repoDir.resolve("scripts/verify-bindings.sh"), StandardCharsets.UTF_8);
        String e2e = Files.readString(repoDir.resolve("scripts/e2e/colab_e2e.py"), StandardCharsets.UTF_8);
        check(gmsPatch.contains("name = \"MicroG support\"") && !gmsPatch.contains("name = \"GmsCore support\"")
                && bindings.contains("\"Applied: MicroG support\"") && e2e.contains("-e 'MicroG support'")
                && !bindings.contains("GmsCore support") && !e2e.contains("GmsCore support"),
                "the patch is named MicroG support and the binding and E2E scripts select it by that name");
        check(sharedPatch.contains("FullSpeedNetworkService"), "SharedExtensionPatch must declare FullSpeedNetworkService");
        check(sharedPatch.contains("FullSpeedScheduleReceiver"), "SharedExtensionPatch must declare FullSpeedScheduleReceiver");
        check(sharedPatch.contains("dataSync"), "FullSpeedNetworkService must declare dataSync foregroundServiceType");

        String settingsScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/MorpheSettingsScreen.java"),
                StandardCharsets.UTF_8);
        check(settingsScreen.contains("likhsout/google-photonest"), "MorpheSettingsScreen GITHUB_URL must point to gphotos-ultimate");
        check(settingsScreen.contains("Full-Speed Background Network"), "MorpheSettingsScreen must expose Full-Speed Background Network");
        check(settingsScreen.contains("Flag Snapshots"), "MorpheSettingsScreen must expose Developer Flag Snapshots");
        for (String section : new String[]{"Backup & Storage", "Network & Transfer Speed", "Library & Timeline",
                "Privacy & Clean Share", "Interface & Experiments", "Tools, AI & Diagnostics", "About"}) {
            check(settingsScreen.contains("\"" + section + "\""), "MorpheSettingsScreen must keep the \"" + section + "\" category");
        }
        check(!settingsScreen.contains("NoActionBar_Fullscreen") && settingsScreen.contains("WindowInsets.Type.displayCutout()"),
                "Morphe Settings dialog must not hide the status bar and must pad for the camera cut-out");
        check(settingsScreen.contains("MorpheUiPrimitives.buildHubSwitcher(activity, d, theme, MorpheUiPrimitives.HUB_SETTINGS")
                        && settingsScreen.contains("NativeToolkitDialog.show(activity); },\n                    () -> { if (isDialog && onBack != null) onBack.run(); ExportQueueDialog.show(activity); })"),
                "MorpheSettingsScreen must show the Settings / Toolkit / Queue switcher so the Toolkit is one tap away");
        check(settingsScreen.contains("applySearchFilter(content, tvSearchEmpty,")
                        && settingsScreen.contains("No settings matched your search."),
                "MorpheSettingsScreen must offer a live settings search with an empty state");
        int storageCardStart = settingsScreen.indexOf("private static void addStorageLibraryCard(");
        int storageButtonStart = settingsScreen.indexOf("\"Show cloud & library totals\"");
        check(storageCardStart >= 0 && storageButtonStart > storageCardStart
                        && settingsScreen.indexOf("StorageScanner.getStorageSummary(") > storageButtonStart
                        && settingsScreen.indexOf("QuotaLedgerScreen.inspectLocalPhotosDb(") > storageButtonStart,
                "Storage & Library card must not read the Photos database until the user taps its button (stock-first)");
        check(settingsScreen.contains("if (BackupHealth.isPatchIncluded() && BackupHealth.isEnabled(activity)) {\n                        counts = QuotaLedgerScreen.inspectLocalPhotosDb(activity);"),
                "Storage & Library card must skip Backup Health counts while Backup Health is OFF");
        check(settingsScreen.contains("Estimated from the local Photos database"),
                "Storage & Library totals must be labelled as estimated (honesty contract)");
        check(settingsScreen.contains("\"OFF — Stock Android background throttling\"")
                        && settingsScreen.contains("subRef[0].setText(c ? onText : offText)"),
                "MorpheSettingsScreen switches must describe both their ON and OFF state");
        String fullSpeedScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/network/FullSpeedNetworkScreen.java"),
                StandardCharsets.UTF_8);
        check(fullSpeedScreen.contains("activeBoostMinutes == boostMinutes[i]")
                        && fullSpeedScreen.contains("boostLabels[i], false,")
                        && !fullSpeedScreen.contains("boostLabels[i], true,"),
                "FullSpeedNetworkScreen must highlight only the running timed boost chip, never both");
        check(settingsScreen.contains("\"Dynamic color theme\"")
                        && settingsScreen.contains("MorpheUiPrimitives.isPhotosM3ThemeEnabled(activity)")
                        && settingsScreen.contains("MorpheUiPrimitives.setPhotosM3ThemeEnabled(activity, c)"),
                "MorpheSettingsScreen must expose a Dynamic color theme switch wired to the Photos M3 theme preference");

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
        check(manifest.contains("\"manifest_version\": 1") && manifest.contains("\"generator\": \"Google Photonest\"")
                && manifest.contains("\"item_count\": 3") && manifest.contains("IMG-20231105-WA0012.jpg"),
                "manifest v1 JSON structure valid");
    }

    private static void testAppIconSwitcher() throws Exception {
        String[] styles = AppIconPlanner.styles();
        check(styles.length == 9 && AppIconPlanner.isStyle("dusk") && !AppIconPlanner.isStyle("Dusk") && !AppIconPlanner.isStyle(null),
                "nine icon styles, matched exactly");
        check(AppIconPlanner.normalize("nope").isEmpty() && AppIconPlanner.normalize(null).isEmpty() && "ember".equals(AppIconPlanner.normalize("ember")),
                "an unknown icon choice falls back to the patched default");
        check("app.morphe.extension.icon.Dusk".equals(AppIconPlanner.aliasClass("dusk"))
                && "app.morphe.extension.icon.DaylightOutline".equals(AppIconPlanner.aliasClass("daylight_outline"))
                && AppIconPlanner.aliasClass("x") == null && "photonest_icon_bloom_outline".equals(AppIconPlanner.iconResourceName("bloom_outline")),
                "launcher entry and resource names follow one rule");
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String style : styles) seen.add(AppIconPlanner.aliasClass(style));
        check(seen.size() == styles.length, "every style has its own launcher entry");

        java.util.List<AppIconPlanner.Step> toDusk = AppIconPlanner.plan("dusk");
        check(toDusk.size() == styles.length + 1 && toDusk.get(0).className.endsWith(".Dusk") && toDusk.get(0).state == AppIconPlanner.ENABLE
                && toDusk.get(toDusk.size() - 1).className.equals(AppIconPlanner.DEFAULT_ALIAS) && toDusk.get(toDusk.size() - 1).state == AppIconPlanner.DISABLE,
                "the chosen icon is switched on before the default one is hidden, so the launcher never loses the app");
        int enabled = 0;
        boolean onlyAliases = true;
        for (AppIconPlanner.Step step : toDusk) { if (step.state == AppIconPlanner.ENABLE) enabled++; onlyAliases &= AppIconPlanner.isAlias(step.className); }
        check(enabled == 1, "exactly one launcher entry is switched on");
        java.util.List<AppIconPlanner.Step> toDefault = AppIconPlanner.plan("");
        boolean allReset = toDefault.size() == styles.length + 1 && toDefault.get(0).className.equals(AppIconPlanner.DEFAULT_ALIAS);
        for (AppIconPlanner.Step step : toDefault) { allReset &= step.state == AppIconPlanner.RESET; onlyAliases &= AppIconPlanner.isAlias(step.className); }
        check(allReset && AppIconPlanner.plan("garbage").get(0).className.equals(AppIconPlanner.DEFAULT_ALIAS),
                "choosing Default, or an unknown style, returns every entry to its manifest state, default entry first");
        check(onlyAliases && AppIconPlanner.isAlias(AppIconPlanner.DEFAULT_ALIAS) && !AppIconPlanner.isAlias("com.google.android.apps.photos.home.HomeActivity"),
                "every step names one of the patch's own launcher aliases, never the real home activity");
        check(AppIconPlanner.needsRepair(true, false) && !AppIconPlanner.needsRepair(true, true) && !AppIconPlanner.needsRepair(false, false),
                "an app left with no visible launcher entry is detected");
        check(AppIconPlanner.summary("").startsWith("Default") && "Dusk outline".equals(AppIconPlanner.summary("dusk_outline")), "summary names the icon");

        Path ext = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/branding");
        String planner = new String(Files.readAllBytes(ext.resolve("AppIconPlanner.java")), StandardCharsets.UTF_8);
        check(!planner.contains("import android."), "icon planner is pure Java");
        String switcher = new String(Files.readAllBytes(ext.resolve("AppIconSwitcher.java")), StandardCharsets.UTF_8);
        check(switcher.contains("PackageManager.DONT_KILL_APP") && switcher.contains("if (!AppIconPlanner.isAlias(step.className) || !exists(context, step.className)) continue;")
                && switcher.contains("if (!isAvailable(context)) return false;") && switcher.contains("Build.VERSION.SDK_INT < 26")
                && switcher.contains("AppIconPlanner.needsRepair(true, anyStyleOn)") && !switcher.contains("SharedPreferences") && !switcher.contains("java.util.function"),
                "the switcher only switches the patch's own aliases, repairs a missing launcher entry, needs Android 8, and stores no preference");
        String screen = new String(Files.readAllBytes(ext.resolve("AppIconScreen.java")), StandardCharsets.UTF_8);
        check(screen.contains("if (selected[0].equals(applied)) return;") && screen.contains("home screen") && screen.contains("stays as patched"),
                "nothing changes until Apply, and the picker states the launcher caveats");
        check(screen.contains("\"Apply & Restart\"") && screen.indexOf("AppIconSwitcher.restartThroughCurrentEntry(app);") > screen.indexOf("if (!AppIconSwitcher.apply(app, selected[0])) {")
                && screen.contains("return;\n            }\n            if (onChanged != null)") && screen.contains("outline.setOval(") && screen.contains("icon.setClipToOutline(true);"),
                "Google Photos restarts only after the icon really changed, and every preview is drawn in the same round shape");
        int restartAt = switcher.indexOf("public static void restartThroughCurrentEntry(");
        String restart = switcher.substring(restartAt);
        check(restart.indexOf("task.finishAndRemoveTask();") < restart.indexOf("context.startActivity(intent);")
                && restart.contains(".setComponent(component(context, cls))") && restart.contains("AppIconPlanner.DEFAULT_ALIAS : AppIconPlanner.aliasClass(style)")
                && restart.contains("Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK"),
                "after an icon change the old Recents entries are removed and Photos reopens through the launcher entry that is now on");
        Path res = Paths.get("patches/src/main/resources/app/morphe/patches/googlephotos/branding/switcher");
        boolean files = true;
        for (String style : styles) {
            files &= Files.exists(res.resolve("mipmap-anydpi-v26/photonest_icon_" + style + ".xml"))
                    && Files.exists(res.resolve("mipmap-xxxhdpi/photonest_icon_fg_" + style + ".png"));
            String xml = new String(Files.readAllBytes(res.resolve("mipmap-anydpi-v26/photonest_icon_" + style + ".xml")), StandardCharsets.UTF_8);
            java.util.regex.Matcher bg = java.util.regex.Pattern.compile("@drawable/(photonest_icon_bg_[a-z]+)").matcher(xml);
            files &= bg.find() && Files.exists(res.resolve("drawable/" + bg.group(1) + ".xml")) && xml.contains("@mipmap/photonest_icon_fg_" + style);
        }
        check(files, "every icon style ships its adaptive icon, foreground and background");
        String patch = new String(Files.readAllBytes(Paths.get("patches/src/main/kotlin/app/morphe/patches/googlephotos/branding/CustomBrandingPatch.kt")), StandardCharsets.UTF_8);
        boolean wired = patch.contains("\"activity-alias\"") && patch.contains("app.morphe.extension.icon.") && patch.contains("launcherCategory ?: return@use");
        for (String style : styles) wired &= patch.contains("\"" + style + "\"");
        check(wired, "the branding patch declares one launcher alias per style and leaves the manifest alone when the stock launcher entry is not found");
        check(patch.indexOf("removeChild(launcherCategory)") > patch.indexOf("launcherCategory ?: return@use")
                && patch.contains("key = \"icon-switcher\""), "the stock launcher entry is only moved when the switcher option is on and the entry was found");
        boolean plainLaunch = patch.contains("ResourceGroup(\"drawable\", \"quantum_launchscreen_photos.xml\")")
                && patch.contains("ResourceGroup(\"drawable-sw600dp\", \"quantum_launchscreen_photos.xml\")")
                && patch.indexOf("quantum_launchscreen_photos.xml") > patch.indexOf("if (iconSwitcherOption.value != false)");
        for (String dir : new String[]{"drawable", "drawable-sw600dp"}) {
            String launch = new String(Files.readAllBytes(res.resolve(dir + "/quantum_launchscreen_photos.xml")), StandardCharsets.UTF_8);
            plainLaunch &= launch.contains("?android:attr/colorBackground") && !launch.contains("<bitmap") && !launch.contains("@drawable/") && !launch.contains("@mipmap/");
        }
        check(plainLaunch, "with the icon switcher on, the launch background carries no logo, so a cold start cannot show an icon other than the chosen one");
        String blank = new String(Files.readAllBytes(res.resolve("drawable/photonest_splash_blank.xml")), StandardCharsets.UTF_8);
        check(blank.contains("@android:color/transparent") && !blank.contains("<bitmap")
                && patch.contains("SPLASH_THEME = \"Theme.Photos.Splash\"") && patch.contains("SPLASH_ICON_ATTR = \"android:windowSplashScreenAnimatedIcon\"")
                && patch.contains("textContent = \"@drawable/photonest_splash_blank\"")
                && patch.indexOf("photonest_splash_blank.xml") > patch.indexOf("if (iconSwitcherOption.value != false)"),
                "with the icon switcher on, the Android 12+ launch icon is empty, because it cannot follow the chosen launcher icon");
        int homeAt = switcher.indexOf("public static void onHomeCreated(");
        String home = switcher.substring(homeAt, switcher.indexOf("private static void hideHeaderLogo(", homeAt));
        check(home.indexOf("!customIconChosen(activity)) return;") > 0 && home.indexOf("!customIconChosen(activity)) return;") < home.indexOf("registerActivityLifecycleCallbacks")
                && home.contains("Build.VERSION.SDK_INT < 26") && home.contains("unregisterActivityLifecycleCallbacks(this)")
                && !home.contains("new Thread") && !home.contains("SharedPreferences") && !home.contains("setComponentEnabledSetting"),
                "with the default icon the home-screen hook returns before it registers anything, and it never switches an icon itself");
        String hide = switcher.substring(switcher.indexOf("private static void hideHeaderLogo("), switcher.indexOf("public static String summary("));
        check(hide.contains("setImageAlpha(0)") && hide.contains("HEADER_SEARCH_GAP_MS") && !hide.contains("setVisibility") && !hide.contains("removeView")
                && switcher.contains("HEADER_LOGO_ID = \"pinwheel_image_view\"")
                && patch.contains("$ICON_SWITCHER->onHomeCreated(Landroid/app/Activity;)V") && patch.contains("dependsOn(iconSwitcherHeaderPatch)"),
                "with another icon chosen only the top-bar pinwheel is made invisible, without removing views or searching on every frame");
        String swap = switcher.substring(switcher.indexOf("private static boolean customHeader("), switcher.indexOf("private static void hideHeaderLogo("));
        check(swap.contains("if (context == null || !customHeader(context)) return original;") && swap.contains("return id != 0 ? id : original;")
                && swap.contains("catch (Throwable t) {\n            return original;") && !swap.contains("setComponentEnabledSetting")
                && Files.exists(res.resolve("drawable-mdpi/photonest_header_blank.png"))
                && patch.contains("->$target(I)I") && patch.contains("\"headerLogo\"") && patch.contains("\"headerSpin\"")
                && patch.contains("if (cd.type.startsWith(\"Lapp/morphe/\")) return@classDefForEach") && patch.contains("\\\"layers\\\":[]"),
                "the Compose top-bar pinwheel keeps its stock picture and animation with the default icon or on any failure, and gets empty stand-ins only while another icon is chosen");
    }

    private static void testSettingsHubLayout() throws Exception {
        java.util.List<String> none = new java.util.ArrayList<>();
        check(!SettingsHubModel.isExpanded(false, none, "Backup & Storage") && SettingsHubModel.isExpanded(true, none, "Favorites"),
                "categories start closed and Favorites starts open");
        java.util.List<String> flipped = SettingsHubModel.toggle(none, "Backup & Storage");
        check(SettingsHubModel.isExpanded(false, flipped, "Backup & Storage") && !SettingsHubModel.isExpanded(true, SettingsHubModel.toggle(none, "Favorites"), "Favorites")
                && SettingsHubModel.toggle(flipped, "Backup & Storage").isEmpty() && none.isEmpty(),
                "opening or closing a category flips only that category and toggling twice restores the default");
        check(SettingsHubModel.decode(SettingsHubModel.encode(java.util.Arrays.asList("A", "B & C", "A", " ", "D\nE"))).equals(java.util.Arrays.asList("A", "B & C", "D E")),
                "stored layout lists round-trip, drop blanks and repeats, and cannot be broken by a line break");
        StringBuilder junk = new StringBuilder();
        for (int i = 0; i < 500; i++) junk.append("row").append(i).append('\n');
        check(SettingsHubModel.decode(junk.toString()).size() == 32 && SettingsHubModel.decode(null).isEmpty()
                && SettingsHubModel.decode(new String(new char[200]).replace('\0', 'x')).isEmpty(), "a damaged or imported layout value is bounded");
        java.util.List<String> favs = new java.util.ArrayList<>();
        for (int i = 0; i < SettingsHubModel.MAX_FAVORITES; i++) favs = SettingsHubModel.toggle(favs, "row" + i);
        check(!SettingsHubModel.canToggleFavorite(favs, "one more") && SettingsHubModel.canToggleFavorite(favs, "row0")
                && SettingsHubModel.canToggleFavorite(none, "first"), "Favorites is capped, and a pinned row can always be unpinned");
        check("On: A, B".equals(SettingsHubModel.summary(java.util.Arrays.asList("A", "B"), true, 5))
                && "On: A, B, C +2".equals(SettingsHubModel.summary(java.util.Arrays.asList("A", "B", "C", "D", "E"), true, 9))
                && "All off".equals(SettingsHubModel.summary(none, true, 4)) && "1 option".equals(SettingsHubModel.summary(none, false, 1))
                && "9 options".equals(SettingsHubModel.summary(null, false, 9)), "category summary says what is on, else all off, else how many options");
        check(SettingsHubModel.favoritesSummary(0).contains("Press and hold") && SettingsHubModel.favoritesSummary(2).startsWith("2 pinned"), "Favorites explains how to pin");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings");
        String model = new String(Files.readAllBytes(root.resolve("SettingsHubModel.java")), StandardCharsets.UTF_8);
        check(!model.contains("import android."), "hub layout model is pure Java");
        String hub = new String(Files.readAllBytes(root.resolve("MorpheSettingsScreen.java")), StandardCharsets.UTF_8);
        check(hub.contains("newSection(hub, \"Favorites\", true)") && hub.contains("newSection(hub, \"Advanced\", false)")
                && hub.contains("Section s = newSection(hub, title, false);"), "every category is collapsible and closed by default; only Favorites starts open");
        for (String advanced : new String[]{"Pipeline & Storage Ledger", "In-App Flag Manager", "Flag Snapshots & Diff", "Reset All Flag Overrides",
                "Storage & Cache Cleaner", "AI & ML Model Manager", "Diagnostics Viewer & Session Logs", "Clear MFY Creations Save Status", "Clear Story Creations Save Status",
                "Export settings", "Import settings"}) {
            int at = hub.indexOf("\"" + advanced + "\"");
            int call = hub.lastIndexOf("addPrefRow(activity, ", at);
            check(at > 0 && hub.startsWith("addPrefRow(activity, adv, ", call), "\"" + advanced + "\" sits in the Advanced category");
        }
        check(hub.indexOf("attachSection(advSection);") > hub.indexOf("startSection(hub, \"Tools, AI & Diagnostics\")")
                && hub.indexOf("attachSection(advSection);") < hub.indexOf("startSection(hub, \"About\")"), "Advanced is drawn after the everyday categories, above About");
        String about = hub.substring(hub.indexOf("startSection(hub, \"About\")"), hub.indexOf("// Search: empty state + live filter"));
        check(about.contains("addAboutHeroRow(activity, aboutGroup, d, theme);")
                && about.split("addPrefRow\\(", -1).length == 6
                && about.contains("\"Developer\"") && about.contains("openLink(activity, DEVELOPER_URL)")
                && about.contains("\"GitHub Repository\"") && about.contains("openLink(activity, GITHUB_URL)")
                && about.contains("\"Project Website\"") && about.contains("openLink(activity, WEBSITE_URL)")
                && about.contains("\"Report an Issue\"") && about.contains("openLink(activity, ISSUES_URL)")
                && about.contains("\"Credits & License\"") && about.contains("showCreditsLicenseDialog(activity, theme)"),
                "About holds the hero row, Developer, GitHub Repository, Project Website, Report an Issue, and Credits & License");
        check(hub.contains("copyBuildInfo(a)") && hub.contains("buildInfoSummary(activity)")
                && hub.contains("showCreditsLicenseDialog(Activity activity, Theme theme)")
                && hub.contains("ClipboardManager"),
                "About supports copying build info and opening the Credits & License dialog");
        int filterAt = hub.indexOf("private static void applySearchFilter(");
        String filter = hub.substring(filterAt, hub.indexOf("Storage & Library overview", filterAt));
        check(filter.contains("boolean open = shown > 0 && (!q.isEmpty() || section.expanded);") && filter.contains("!isFavorites && (headerMatch || ((RowTag) rowTag).text.contains(q))"),
                "search still finds rows inside closed categories, and never lists a Favorites duplicate");
        int favAt = hub.indexOf("private static void rebuildFavorites(");
        String favCode = hub.substring(favAt, hub.indexOf("private static void registerRow(", favAt));
        check(favCode.contains("src.action.run();") && favCode.contains("if (src == null) continue;") && favCode.contains("SettingsHubModel.canToggleFavorite(pinned, title)"),
                "a Favorites shortcut triggers the real row, skips settings this build does not have, and respects the cap");
        int toggleAt = hub.indexOf("private static void toggleSection(");
        String toggleCode = hub.substring(toggleAt, hub.indexOf("private static void refreshHub(", toggleAt));
        check(toggleCode.contains("sessionToggled") && !toggleCode.contains("SharedPreferences") && !hub.contains("PREF_KEY_TOGGLED_SECTIONS")
                && !toggleCode.contains("setEnabled(") && !favCode.contains("setEnabled("),
                "an opened category is remembered only until the app is closed, and opening one or pinning a row switches no feature");
        check(hub.contains("isTimelineCustomized() ? \"Customize timeline folders\" : null") && hub.contains("if (PhotosTimelineFilter.isExcludeMode()) return true;")
                && hub.contains("LibraryPowerManager.isEnabled(activity) ? \"Smart Views & Date Audit\" : null")
                && hub.contains("StorageRescueManager.isEnabled(activity) ? \"Storage Rescue Planner\" : null")
                && hub.contains("BackupHold.isActive(activity) ? \"Backup delay & guards\" : null")
                && hub.contains("ComfortCleanup.activeCount(activity) > 0 ? \"Quiet Google Photos\" : null"),
                "a category never says \"All off\" while a non-switch setting in it is changed from stock");
        int styleAt = hub.indexOf("private static void styleSection(");
        String style = hub.substring(styleAt, hub.indexOf("private static void attachSection(", styleAt));
        check(style.contains("open ? theme.primary : theme.cardBorder") && style.contains("s.titleView.setTextColor(open ? theme.primary : theme.textPrimary);")
                && style.contains("open ? theme.primaryContainer : theme.card") && style.contains("s.divider.setVisibility(open ? View.VISIBLE : View.GONE);")
                && style.contains("Build.VERSION.SDK_INT >= 21") && filter.contains("styleSection(section, open);"),
                "an open category is drawn differently from a closed one: outline, header tint, title colour, icon well and lift");
    }

    private static void testBackupHistory() throws Exception {
        java.util.TimeZone dhaka = java.util.TimeZone.getTimeZone("Asia/Dhaka"), utc = java.util.TimeZone.getTimeZone("UTC");
        long day = 24L * 60L * 60L * 1000L;
        long now = 1_798_480_800_000L; // 2026-12-28 18:00 UTC = 2026-12-29 00:00 in Dhaka
        check(BackupHistory.dayOf(now, utc) == 20261228 && BackupHistory.dayOf(now, dhaka) == 20261229
                && "2026-12-28".equals(BackupHistory.formatDay(20261228)), "a day is the local calendar day");

        BackupHistory.State s = new BackupHistory.State();
        BackupHistory.recordDay(s, 20261227, 1173, 5400);
        BackupHistory.recordDay(s, 20261228, 1160, 5410);
        BackupHistory.recordDay(s, 20261228, 1150, 5410);
        BackupHistory.recordDay(s, 20261226, 1173, 5390);
        check(s.days.size() == 3 && s.days.get(0).date == 20261226 && s.days.get(2).notBackedUp == 1150,
                "one reading per day, the newest of that day, kept in date order");

        BackupHistory.Retry r1 = BackupHistory.recordRetry(s, now - 2 * 60 * 60 * 1000L, Arrays.asList("k1", "k2", "k3", "k1", "bad key|x"), true);
        BackupHistory.Retry r2 = BackupHistory.recordRetry(s, now - 60 * 60 * 1000L, Arrays.asList("k9"), false);
        check(r1.requested == 5 && r1.keys.equals(Arrays.asList("k1", "k2", "k3")) && r2.keys.isEmpty() && r2.requested == 1,
                "a retry keeps its storable keys once, and a refused retry keeps none");
        BackupHistory.recordRetry(s, now, Arrays.asList("k1"), true);
        Map<String, Integer> counts = BackupHistory.attemptCounts(s);
        check(counts.get("k1") == 2 && counts.get("k2") == 1 && !counts.containsKey("k9") && !counts.containsKey("bad key|x"),
                "attempts are counted per item for accepted retries only");
        BackupPendingPlanner.restoreAttempts(counts);
        check(BackupPendingPlanner.attemptsFor("k1") == 2 && BackupPendingPlanner.attemptsFor("k2") == 1 && BackupPendingPlanner.attemptsFor("zz") == 0,
                "saved attempt counts are handed back to the retry rules");
        BackupPendingPlanner.resetAttempts();

        BackupHistory.resolveRetry(r1, 3, 1);
        check(r1.confirmed == 2 && r1.gone == 0 && r1.keys.size() == 3, "a partly finished retry keeps being checked");
        BackupHistory.resolveRetry(r1, 2, 0);
        check(r1.confirmed == 2 && r1.gone == 1 && r1.keys.isEmpty(), "a retry with nothing left waiting is closed, and a deleted item is not counted as backed up");
        BackupHistory.resolveRetry(r2, 1, 0);
        check(r2.confirmed == -1, "a refused retry is never marked as checked");

        String text = BackupHistory.encode(s);
        BackupHistory.State back = BackupHistory.decode(text);
        check(text.equals(BackupHistory.encode(back)) && back.days.size() == 3 && back.retries.size() == 3 && back.attempts.size() == 3,
                "history round-trips through its stored form");
        check(BackupHistory.decode(null).isEmpty() && BackupHistory.decode("something else").isEmpty()
                && BackupHistory.decode(text.replace("PHOTONEST-BACKUP-HISTORY-1", "PHOTONEST-BACKUP-HISTORY-9")).isEmpty(),
                "missing or foreign text reads as an empty history");
        BackupHistory.State damaged = BackupHistory.decode(text + "D|x|y|z\nR|1|2\nA|bad key|1|1\nZ|1\nD|20261225|7|9\n");
        check(damaged.days.size() == 4 && damaged.retries.size() == 3 && damaged.attempts.size() == 3, "damaged lines are skipped, good ones kept");
        StringBuilder huge = new StringBuilder(text);
        while (huge.length() <= BackupHistory.MAX_CHARS) huge.append("D|20261225|7|9\n");
        check(BackupHistory.decode(huge.toString()).isEmpty(), "oversized stored text is rejected");

        String report = BackupHistory.formatReport(s, utc);
        check(report.contains("2026-12-28: 1150 of 5410 local (-23 since 2026-12-27)") && report.contains("2026-12-27: 1173 of 5400 local (no change since 2026-12-26)")
                && report.indexOf("2026-12-28: 1150") < report.indexOf("2026-12-27: 1173"), "days are listed newest first with the change since the previous reading");
        check(report.contains("2026-12-28 16:00: 5 items sent to Photos — 2 now have a cloud copy, 1 no longer on the device")
                && report.contains("2026-12-28 17:00: 1 item — Photos did not accept the request")
                && report.contains("2026-12-28 18:00: 1 item sent to Photos — not checked yet"), "each retry shows what became of it");
        check(!report.contains("k1") && !report.contains("k2") && !report.contains(".jpg") && !report.contains("/storage/"),
                "the readable history has counts and times only, never item keys, names or paths");
        check(BackupHistory.formatReport(new BackupHistory.State(), utc).contains("Nothing recorded yet"), "an empty history says so");

        BackupHistory.State old = new BackupHistory.State();
        BackupHistory.recordDay(old, BackupHistory.dayOf(now - 40 * day, utc), 5, 9);
        BackupHistory.recordDay(old, BackupHistory.dayOf(now - 29 * day, utc), 4, 9);
        BackupHistory.recordRetry(old, now - 31 * day, Arrays.asList("o1"), true);
        BackupHistory.recordRetry(old, now - day, Arrays.asList("n1"), true);
        BackupHistory.prune(old, now, utc);
        check(old.days.size() == 1 && old.retries.size() == 1 && old.attempts.size() == 1 && old.attempts.containsKey("n1"),
                "anything older than 30 days is dropped");
        BackupHistory.State many = new BackupHistory.State();
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < 700; i++) keys.add("key" + i);
        for (int i = 0; i < 70; i++) BackupHistory.recordRetry(many, now - i, keys, true);
        BackupHistory.prune(many, now, utc);
        check(many.retries.size() == BackupHistory.MAX_RETRIES && many.attempts.size() == BackupHistory.MAX_ATTEMPT_KEYS
                && many.retries.get(0).keys.size() == BackupHistory.MAX_KEYS_PER_RETRY, "size caps hold");
        check(BackupHistory.isStorableKey("AF1Qip-abc_DEF:12=/+.") && !BackupHistory.isStorableKey("a|b") && !BackupHistory.isStorableKey("a,b")
                && !BackupHistory.isStorableKey("a\nb") && !BackupHistory.isStorableKey("") && !BackupHistory.isStorableKey(null),
                "a key that could break the stored form is never stored");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String model = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupHistory.java")), StandardCharsets.UTF_8);
        check(!model.contains("import android."), "history model is pure Java");
        String store = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupHistoryStore.java")), StandardCharsets.UTF_8);
        int scanAt = store.indexOf("public static void onScan("), retryAt = store.indexOf("public static void onRetry("), clearAt = store.indexOf("public static void clear(");
        check(store.substring(scanAt, retryAt).contains("!BackupHealth.isEnabled(context)) return;") && store.substring(retryAt, clearAt).contains("!BackupHealth.isEnabled(context)) return;")
                && store.contains("if (!BackupHealth.isEnabled(activity))"),
                "with Backup Health off, no history is read, written or shown (stock-first)");
        check(!store.contains("Service") && !store.contains("AlarmManager") && !store.contains("JobScheduler") && !store.contains("registerReceiver")
                && !store.contains("getExternalFilesDir") && store.contains("\"morphe_backup_health\"") && store.contains("Context.MODE_PRIVATE"),
                "history is kept in an app-private file and recorded by no background component");
        int openAt = store.indexOf("public static void onAppOpened(");
        String opened = store.substring(openAt, retryAt);
        check(openAt > scanAt && opened.contains("!BackupHealth.isEnabled(app)) return;")
                && opened.indexOf("!BackupHealth.isEnabled(app)) return;") < opened.indexOf("Utils.runOnMainThreadDelayed(")
                && opened.contains("a.isFinishing() || a.isDestroyed()") && opened.contains("AUTO_MIN_GAP_MS") && opened.contains("AUTO_DELAY_MS")
                && opened.contains("Utils.runOnBackgroundThread(") && opened.contains("new WeakReference<>(activity)"),
                "the on-open count does nothing with Backup Health off, runs off the UI thread, is rate-limited and is skipped once Photos is closed");
        String extras = new String(Files.readAllBytes(Paths.get("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/extras/UltimateExtrasPatches.kt")), StandardCharsets.UTF_8);
        check(extras.contains("BackupHistoryStore;->onAppOpened(Landroid/app/Activity;)V") && extras.contains("HomeActivityOnCreateFingerprint.method.addInstructions("),
                "the on-open count is hooked through the existing home-screen fingerprint, with no new fingerprint");
        check(extras.contains("val fullSpeedNetworkPatch =") && extras.contains("val backupHealthPatch =") && extras.contains("val libraryPowerPatch =")
                && !extras.contains("val storageRescuePatch =") && !extras.contains("val comfortCleanupPatch =") && !extras.contains("val flagSnapshotsPatch =")
                && extras.contains("StorageRescueManager;"),
                "UltimateExtrasPatches exposes 3 opt-in patches with StorageRescueManager folded into backupHealthPatch");
        String flagsPatch = new String(Files.readAllBytes(Paths.get("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/flags/PhenotypeFlagsPatch.kt")), StandardCharsets.UTF_8);
        check(flagsPatch.contains("ComfortCleanup;") && flagsPatch.contains("FlagSnapshotManager;"),
                "PhenotypeFlagsPatch includes ComfortCleanup and FlagSnapshotManager");

        BackupHistory.State chartState = new BackupHistory.State();
        check(BackupHistory.chartCaption(chartState, 30).isEmpty() && BackupHistory.chartValues(chartState, 30).length == 0, "no chart without recorded days");
        BackupHistory.recordDay(chartState, 20261201, 100, 500);
        check(BackupHistory.chartCaption(chartState, 30).isEmpty(), "one day is not a trend, so no chart");
        BackupHistory.recordDay(chartState, 20261202, 50, 500);
        BackupHistory.recordDay(chartState, 20261203, 0, 500);
        BackupHistory.recordDay(chartState, 20261204, 1, 500);
        int[] cv = BackupHistory.chartValues(chartState, 3);
        float[] ch = BackupHistory.chartHeights(BackupHistory.chartValues(chartState, 30));
        check(cv.length == 3 && cv[0] == 50 && cv[2] == 1, "chart keeps the newest days, oldest first");
        check(ch.length == 4 && ch[0] == 1f && ch[1] == 0.5f && ch[2] == 0f && ch[3] == 0.04f, "bars scale to the highest day, zero stays zero, a small count stays visible");
        check(BackupHistory.chartHeights(new int[]{0, 0}).length == 2 && BackupHistory.chartHeights(new int[]{0, 0})[0] == 0f && BackupHistory.chartHeights(null).length == 0,
                "an all-zero or missing series draws no bars and does not divide by zero");
        check(BackupHistory.chartCaption(chartState, 30).contains("2026-12-01 to 2026-12-04") && BackupHistory.chartCaption(chartState, 30).contains("Highest: 100"),
                "chart caption names the range and the highest count: " + BackupHistory.chartCaption(chartState, 30));

        BackupHistory.State waitState = new BackupHistory.State();
        BackupHistory.Retry unchecked = BackupHistory.recordRetry(waitState, 1000L, java.util.Arrays.asList("k1", "k2"), true);
        check(BackupHistory.waitingKeys(waitState).isEmpty(), "a retry that was never checked is not called stuck");
        unchecked.confirmed = 0;
        BackupHistory.recordRetry(waitState, 2000L, java.util.Arrays.asList("k9"), false);
        check(BackupHistory.waitingKeys(waitState).size() == 2 && BackupHistory.waitingKeys(waitState).contains("k1") && !BackupHistory.waitingKeys(waitState).contains("k9"),
                "still-waiting keys come from checked, accepted retries only");
        check(BackupHistory.formatStillWaiting(java.util.Arrays.asList("a.jpg | 1 MB | Camera"), 0).isEmpty(), "nothing waiting, no section");
        String waitText = BackupHistory.formatStillWaiting(java.util.Arrays.asList("a.jpg | 1 MB | Camera"), 3);
        check(waitText.contains("Still waiting after a retry (3 items)") && waitText.contains("a.jpg | 1 MB | Camera") && waitText.contains("and 2 more"),
                "still-waiting section names what the list can name and counts the rest: " + waitText);
        check(BackupHistory.formatStillWaiting(new java.util.ArrayList<String>(), 2).contains("2 items not among the items the Not backed up list shows right now"),
                "waiting items the list cannot name are still counted");
        java.util.List<String> manyNames = new java.util.ArrayList<>();
        for (int i = 0; i < 40; i++) manyNames.add("f" + i + ".jpg");
        String manyText = BackupHistory.formatStillWaiting(manyNames, 40);
        check(manyText.contains("f24.jpg") && !manyText.contains("f25.jpg") && manyText.contains("and 15 more"), "the still-waiting list is capped");
        check(!BackupHistory.encode(waitState).contains(".jpg") && store.contains("never stored"), "file names are read live and never stored in the history");
        check(store.contains("if (state.isEmpty()) prefs(context).edit().remove(KEY_HISTORY).apply();") && store.contains("BackupPendingPlanner.resetAttempts();"),
                "an empty history leaves nothing stored, and clearing also clears the attempt counts");
        check(!SettingsBackupCodec.SETTINGS_STORES.contains("morphe_backup_health"), "history never travels with a settings export");
        String scanner = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupPendingScanner.java")), StandardCharsets.UTF_8);
        int checkAt = scanner.indexOf("public static int[] checkKeys(");
        String checker = scanner.substring(checkAt, scanner.indexOf("Report-only detail", checkAt));
        check(checker.contains("!BackupHealth.isEnabled(context)) return null;") && checker.contains("SQLiteDatabase.OPEN_READONLY")
                && checker.contains("noCloudCopy(db, remote)") && scanner.contains("activeLocal(local) + \" AND \" + noCloudCopy(db, remote)"),
                "the retry check is OFF-gated, read-only and uses the same rule as the list");
        String screen = new String(Files.readAllBytes(root.resolve("patches/backup/health/BackupPendingScreen.java")), StandardCharsets.UTF_8);
        check(screen.indexOf("BackupHistoryStore.onScan(app, r);") > screen.indexOf("BackupPendingScanner.Result r = BackupPendingScanner.scan(app);")
                && screen.indexOf("BackupHistoryStore.onScan(app, r);") < screen.indexOf("render(activity, theme, d, status, body, r, dialog);")
                && screen.indexOf("BackupHistoryStore.onRetry(app, keys, ok);") > screen.indexOf("Utils.runOnBackgroundThread(", screen.indexOf("private static void submit(")),
                "history is recorded off the UI thread, and attempt counts are restored before the list is drawn");
    }

    private static void testBackupHold() throws Exception {
        check(BackupHoldPlanner.normalizeDelayMinutes(60) == 60 && BackupHoldPlanner.normalizeDelayMinutes(1440) == 1440
                && BackupHoldPlanner.normalizeDelayMinutes(45) == 0 && BackupHoldPlanner.normalizeDelayMinutes(-30) == 0
                && BackupHoldPlanner.normalizeDelayMinutes(Integer.MAX_VALUE) == 0, "only the listed delays are accepted; anything else is off");
        check(!BackupHoldPlanner.isActive(0, false, false) && !BackupHoldPlanner.isActive(45, false, false)
                && BackupHoldPlanner.isActive(30, false, false) && BackupHoldPlanner.isActive(0, true, false) && BackupHoldPlanner.isActive(0, false, true),
                "off by default and active only when a real setting is on");

        check(BackupHoldPlanner.blockedReason(false, false, false, false).isEmpty() && BackupHoldPlanner.blockedReason(true, true, true, true).isEmpty(),
                "no guard, or every guard satisfied, blocks nothing");
        check(BackupHoldPlanner.BLOCKED_WIFI.equals(BackupHoldPlanner.blockedReason(true, false, false, false))
                && BackupHoldPlanner.BLOCKED_CHARGER.equals(BackupHoldPlanner.blockedReason(false, false, true, false))
                && BackupHoldPlanner.BLOCKED_BOTH.equals(BackupHoldPlanner.blockedReason(true, false, true, false))
                && BackupHoldPlanner.BLOCKED_CHARGER.equals(BackupHoldPlanner.blockedReason(true, true, true, false)),
                "each guard blocks on its own condition");

        long now = 1_800_000_030_500L, minute = 60_000L, rounded = 1_800_000_000_000L;
        String col = "local_media.utc_timestamp";
        check(BackupHoldPlanner.delaySuffix(60, col, now).equals(" AND (" + col + " IS NULL OR " + col + " <= " + (rounded - 60 * minute)
                + " OR " + col + " > " + (rounded + BackupHoldPlanner.FUTURE_SKEW_MS) + ")"),
                "the delay leaves out only items newer than the cutoff, never undated or far-future ones");
        check(BackupHoldPlanner.delaySuffix(60, col, now).equals(BackupHoldPlanner.delaySuffix(60, col, now + 20_000L)),
                "the query text is stable within a minute");
        check(BackupHoldPlanner.delaySuffix(0, col, now).isEmpty() && BackupHoldPlanner.delaySuffix(45, col, now).isEmpty()
                && BackupHoldPlanner.delaySuffix(60, null, now).isEmpty() && BackupHoldPlanner.delaySuffix(60, col, 0L).isEmpty(),
                "delay off, an unknown delay, a missing column or no clock adds nothing");
        check(!BackupHoldPlanner.isSafeColumn("local_media.type; DROP TABLE x") && !BackupHoldPlanner.isSafeColumn("a b")
                && !BackupHoldPlanner.isSafeColumn("x'") && !BackupHoldPlanner.isSafeColumn(".x") && !BackupHoldPlanner.isSafeColumn("x.")
                && !BackupHoldPlanner.isSafeColumn("") && BackupHoldPlanner.isSafeColumn(col)
                && BackupHoldPlanner.delaySuffix(60, "utc_timestamp) OR (1=1", now).isEmpty(),
                "only a plain column name can reach the query");
        check(" AND 0".equals(BackupHoldPlanner.BLOCK_ALL), "a blocking guard makes the automatic queue select nothing");

        check("Off".equals(BackupHoldPlanner.formatDelay(0)) && "30 min".equals(BackupHoldPlanner.formatDelay(30))
                && "1 h".equals(BackupHoldPlanner.formatDelay(60)) && "6 h".equals(BackupHoldPlanner.formatDelay(360))
                && "24 h".equals(BackupHoldPlanner.formatDelay(1440)), "delay labels");
        boolean chipsShort = true;
        for (int choice : BackupHoldPlanner.DELAY_CHOICES) chipsShort &= BackupHoldPlanner.chipLabel(choice).length() <= 4;
        check(chipsShort && "30 m".equals(BackupHoldPlanner.chipLabel(30)) && "Off".equals(BackupHoldPlanner.chipLabel(0)),
                "delay chips use labels short enough for five equal-width chips");
        check(BackupHoldPlanner.summary(0, false, false).startsWith("Off") && "Hold new items 1 h · Wi-Fi only · Charging only".equals(BackupHoldPlanner.summary(60, true, true))
                && "Charging only".equals(BackupHoldPlanner.summary(0, false, true)), "summary line");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String planner = new String(Files.readAllBytes(root.resolve("patches/backup/hold/BackupHoldPlanner.java")), StandardCharsets.UTF_8);
        check(!planner.contains("import android."), "hold planner is pure Java");
        String hold = new String(Files.readAllBytes(root.resolve("patches/backup/hold/BackupHold.java")), StandardCharsets.UTF_8);
        check(hold.contains("getInt(PREF_KEY_DELAY_MINUTES, 0)") && hold.contains("getBoolean(PREF_KEY_WIFI_ONLY, false)")
                && hold.contains("getBoolean(PREF_KEY_CHARGING_ONLY, false)"), "all three settings default to off (stock-first)");
        int applyAt = hold.indexOf("public static String apply("), offAt = hold.indexOf("if (context == null || !isActive(context)) return whereClause;");
        check(applyAt >= 0 && offAt > applyAt && offAt < hold.indexOf("blockedReason(context)", applyAt) && offAt < hold.indexOf("timeColumn(context)", applyAt),
                "while off, the query is returned before any network, battery or database check");
        check(hold.substring(applyAt, hold.indexOf("public static boolean isDelaySupported(")).contains("} catch (Throwable t) {\n            return whereClause;"),
                "a failure inside the hook returns the stock query");
        check(hold.contains("SQLiteDatabase.OPEN_READONLY") && !hold.contains("OPEN_READWRITE") && !hold.contains("execSQL")
                && hold.contains("PRAGMA table_info(local_media)") && hold.contains("\"LOCAL_MEDIA\".equals(tableName)"),
                "the delay column is verified read-only against the real table and only used for local_media");
        check(!hold.contains("startService") && !hold.contains("AlarmManager") && !hold.contains("JobScheduler") && !hold.contains("registerReceiver")
                && !hold.contains("PendingIntent"), "the hold starts no service, alarm, job or receiver of its own");
        check(hold.contains(".remove(PREF_KEY_DELAY_MINUTES).remove(PREF_KEY_WIFI_ONLY).remove(PREF_KEY_CHARGING_ONLY)"), "Turn all off removes every setting");
        String filter = new String(Files.readAllBytes(root.resolve("patches/PhotosOnlyBackupFilter.java")), StandardCharsets.UTF_8);
        check(filter.contains("BackupHold.apply(applyVideoExclusion(whereClause), tableName)") && filter.contains("currentTableName.remove();"),
                "the hold reuses the existing backup query hook and clears its per-thread state");
        String holdScreen = new String(Files.readAllBytes(root.resolve("patches/backup/hold/BackupHoldScreen.java")), StandardCharsets.UTF_8);
        check(holdScreen.contains("Applies to automatic backup only") && holdScreen.contains("the wait can be longer than the delay you pick")
                && holdScreen.contains("Photos may say backup is complete") && holdScreen.contains("BackupHold.clearAll(activity)"),
                "the screen states the limits and offers a way back to stock");
        int statusAt = holdScreen.indexOf("private static void updateStatus(");
        check(statusAt >= 0 && holdScreen.indexOf("BackupHold.blockedReason(app)", statusAt) > holdScreen.indexOf("Utils.runOnBackgroundThread(", statusAt),
                "network, battery and schema checks for the status line run off the UI thread");
        check(SettingsBackupCodec.isPortableSettingKey("morphe_backup_hold_delay_minutes") && SettingsBackupCodec.isPortableSettingKey("morphe_backup_hold_wifi_only"),
                "hold settings travel with a settings export");
    }

    private static void testComfortHiddenReport() throws Exception {
        long now = 1_800_000_000_000L, minute = 60_000L, hour = 60 * minute, day = 24 * hour;
        check("just now".equals(ComfortHiddenReport.formatAge(now - 30_000L, now)) && "for 1 minute".equals(ComfortHiddenReport.formatAge(now - minute, now))
                && "for 59 minutes".equals(ComfortHiddenReport.formatAge(now - 59 * minute, now)), "age in minutes");
        check("for 1 hour".equals(ComfortHiddenReport.formatAge(now - hour, now)) && "for 23 hours".equals(ComfortHiddenReport.formatAge(now - 23 * hour, now))
                && "for 1 day".equals(ComfortHiddenReport.formatAge(now - day, now)) && "for 12 days".equals(ComfortHiddenReport.formatAge(now - 12 * day - hour, now)),
                "age in hours and days");
        check(ComfortHiddenReport.formatAge(0L, now).isEmpty() && ComfortHiddenReport.formatAge(now + minute, now).isEmpty(),
                "an unknown or future start has no age");

        List<ComfortHiddenReport.Entry> entries = Arrays.asList(
                new ComfortHiddenReport.Entry("Photo Puzzle card", true, now - 3 * day),
                new ComfortHiddenReport.Entry("Google One avatar ring", true, 0L),
                new ComfortHiddenReport.Entry("Create-tab hero banner", false, now - day));
        String text = ComfortHiddenReport.format(entries, now);
        check(ComfortHiddenReport.hiddenCount(entries) == 2 && text.startsWith("2 of 3 surfaces are set to hidden."), "headline counts switched-on filters");
        check(text.contains("• Photo Puzzle card: hidden for 3 days") && text.contains("• Google One avatar ring: hidden (start time not recorded)")
                && text.contains("• Create-tab hero banner: shown (stock)"), "each surface reports its own state, and an off filter ignores a stale start time");
        check(text.endsWith(ComfortHiddenReport.NOTE) && ComfortHiddenReport.NOTE.contains("no count of individual cards or banners removed"),
                "the report says it cannot count removed views");
        String none = ComfortHiddenReport.format(Arrays.asList(new ComfortHiddenReport.Entry("Photo Puzzle card", false, 0L)), now);
        check(none.startsWith("Nothing is hidden.") && ComfortHiddenReport.format(null, now).startsWith("Nothing is hidden."), "all off and null list read as stock");

        Path root = Paths.get("extensions/shared/library/src/main/java/app/morphe/extension/shared");
        String report = new String(Files.readAllBytes(root.resolve("patches/comfort/ComfortHiddenReport.java")), StandardCharsets.UTF_8);
        check(!report.contains("import android."), "hidden report is pure Java");
        String cleanup = new String(Files.readAllBytes(root.resolve("patches/comfort/ComfortCleanup.java")), StandardCharsets.UTF_8);
        int setAt = cleanup.indexOf("public static void setQuiet("), countAt = cleanup.indexOf("public static int activeCount(");
        check(setAt >= 0 && countAt > setAt && cleanup.indexOf("putLong(") > setAt && cleanup.lastIndexOf("putLong(") < countAt
                && cleanup.indexOf("putLong(") == cleanup.lastIndexOf("putLong("),
                "a start time is written only when the user switches a filter on (stock-first)");
        int sinceAt = cleanup.indexOf("public static long hiddenSince(");
        String sinceBody = cleanup.substring(sinceAt, cleanup.indexOf("public static boolean isQuiet("));
        check(sinceBody.contains("if (!isQuiet(context, flagId)) return 0L;") && !sinceBody.contains(".edit()"),
                "reading a start time writes nothing and an off filter has none");
        check(cleanup.substring(countAt).contains("since.remove(PREF_KEY_HIDDEN_SINCE_PREFIX + flag)")
                && cleanup.substring(setAt, countAt).contains("settings.edit().remove(sinceKey)"),
                "switching a filter off or Reset All clears its start time");
        check(!cleanup.contains("Service") && !cleanup.contains("AlarmManager") && !cleanup.contains("registerReceiver"),
                "Comfort & Cleanup starts nothing in the background");
        String screen = new String(Files.readAllBytes(root.resolve("patches/comfort/ComfortCleanupScreen.java")), StandardCharsets.UTF_8);
        int reportAt = screen.indexOf("public static void showHiddenReport("), dialogAt = screen.indexOf("public static void showDeclutterDialog(");
        check(reportAt >= 0 && dialogAt > reportAt && !screen.substring(reportAt, dialogAt).contains("setQuiet(")
                && !screen.substring(reportAt, dialogAt).contains("clearAll("), "opening the hidden report changes no filter");
        check(!SettingsBackupCodec.isPortableSettingKey("morphe_comfort_hidden_since_45762615"), "start times stay on the device and are not exported");
    }

    public static void main(String[] args) throws Exception {
        Path repoDir = Paths.get("").toAbsolutePath();
        testFullSpeedSchedule();
        testTimedBoostHelpers();
        testBackupFailureParser();
        testBackupPendingPlanner();
        testComfortHiddenReport();
        testBackupHold();
        testBackupHistory();
        testSettingsHubLayout();
        testAppIconSwitcher();
        testAlbumSearch();
        testDcimFlagPlanner();
        testSettingsBackupCodec();
        testFlagSnapshotCodec();
        testStorageRescuePlanner();
        testLibraryDateParser();
        testRepositoryInvariants(repoDir);
        System.out.println("Passed " + checks + " Google Photonest checks.");
    }
}
