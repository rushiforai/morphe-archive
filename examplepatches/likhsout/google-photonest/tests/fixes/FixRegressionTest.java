import app.morphe.extension.shared.patches.TimelineSqlRewriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Regression checks for patch/extension fixes (#99, #101, #103/#105, #106, #14).
 * Runs offline against production helpers and repository sources.
 */
public final class FixRegressionTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) {
            throw new AssertionError(message);
        }
    }

    private static void testTimelineSqlRewriter(String[] args) {
        // 1. Folder-scoped, memories, and internal lookup/sync/backup queries must remain untouched
        for (String folderSql : new String[]{
                "SELECT * FROM media WHERE local_media.bucket_id IN (123)",
                "SELECT * FROM media WHERE local_media.bucket_id = 123",
                "SELECT * FROM media WHERE bucket_id = 456",
                "SELECT * FROM media WHERE in_primary_storage IN (1)",
                "SELECT * FROM media WHERE +local_in_camera_folder = 1",
                "SELECT * FROM media WHERE media_store_id = 99",
                "SELECT * FROM media WHERE local_media_store_id IN (1,2)",
                "SELECT * FROM memories WHERE memories.memory_key IN ('a')",
                "SELECT * FROM (SELECT _id FROM media WHERE media._id IN(?) AND burst_media.bucket_id IS NULL)",
                "SELECT * FROM remote_media CROSS JOIN media USING (dedup_key) WHERE remote_media.media_key IN(?,?) AND burst_media.bucket_id IS NULL",
                "SELECT * FROM (SELECT _id FROM media WHERE burst_media.bucket_id IS NULL) LEFT JOIN local_media ON (media.dedup_key = local_media.dedup_key) WHERE local_media.desired_state = ?",
                "SELECT * FROM ((SELECT dedup_key FROM local_media WHERE dedup_key IN (SELECT original_fingerprint FROM edits WHERE status = 3))) WHERE burst_media.bucket_id IS NULL"
        }) {
            check(TimelineSqlRewriter.isFolderQuery(folderSql), "Expected non-timeline query exemption: " + folderSql);
            check(TimelineSqlRewriter.rewriteTimelineSqlQuery(folderSql, Set.of()).equals(folderSql),
                    "Non-timeline query should not be rewritten: " + folderSql);
        }
        String mainGridLikeSql = "SELECT media.dedup_key FROM (SELECT _id FROM media LEFT JOIN burst_media USING (dedup_key) "
                + "WHERE burst_media.bucket_id IS NULL AND (media.is_hidden = 0) AND media.is_archived = 0 AND media.is_deleted = 0 LIMIT 25) AS media "
                + "LEFT JOIN burst_media ON burst_media.dedup_key = media.dedup_key AND burst_media.bucket_id IS NULL "
                + "LEFT JOIN local_media ON (media.dedup_key = local_media.dedup_key AND ((local_media.state = 0 AND local_media.desired_state = 0) OR local_media.desired_state = 1))";
        check(!TimelineSqlRewriter.isFolderQuery(mainGridLikeSql),
                "Main timeline grid query with LEFT JOIN local_media falsely marked as folder query");
        String rewrittenMainGrid = TimelineSqlRewriter.rewriteTimelineSqlQuery(mainGridLikeSql, Set.of());
        check(rewrittenMainGrid.split("remote_media rma WHERE rma.dedup_key = media.dedup_key AND rma.state = 0", -1).length - 1 == 1,
                "Top-level filter must only be injected once, not into outer LEFT JOIN burst_media");

        // 2. Neutralize v8.3 Laauf media.owner_package_name IN(...) and legacy owner_package_name IN(...)
        //    while preserving media.owner_package_name NOT IN(...)
        String v83Sql = "SELECT media.dedup_key FROM media LEFT JOIN burst_media USING (dedup_key) "
                + "WHERE burst_media.bucket_id IS NULL "
                + "AND (media.is_hidden = 0 OR (has_local = 1 AND in_camera_folder = 0) "
                + "OR (owner_package_name IN('com.android.systemui'))) "
                + "AND (media.owner_package_name IS NULL OR media.upload_origin != 3 "
                + "OR media.owner_package_name IN('com.android.systemui') "
                + "OR (media.owner_package_name IN('com.google.android.apps.photos') AND IFNULL(media.is_recommended, 1) = 1)) "
                + "AND (media.owner_package_name IS NULL OR media.owner_package_name NOT IN('com.blocked')) "
                + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
                + "AND media.is_archived = 0 AND media.is_deleted = 0";

        Set<String> cameraOnly = Set.of(TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID);
        String rewrittenDefault = TimelineSqlRewriter.rewriteTimelineSqlQuery(v83Sql, cameraOnly);
        check(rewrittenDefault.contains("0=1 AND media.owner_package_name IN('com.android.systemui')"),
                "v8.3 media.owner_package_name IN( was not neutralized");
        check(rewrittenDefault.contains("0=1 AND media.owner_package_name IN('com.google.android.apps.photos')"),
                "v8.3 recommended media.owner_package_name IN( was not neutralized");
        check(rewrittenDefault.contains("0=1 AND owner_package_name IN('com.android.systemui')"),
                "Legacy owner_package_name IN( without space was not neutralized");
        check(rewrittenDefault.contains("media.owner_package_name NOT IN('com.blocked')")
                && !rewrittenDefault.contains("0=1 AND media.owner_package_name NOT IN"),
                "NOT IN( must not be rewritten as 0=1 AND");
        check(!rewrittenDefault.contains("OR (has_local = 1 AND in_camera_folder = 0)"),
                "has_local bypass survived");
        check(rewrittenDefault.contains("bucket_id NOT IN (" + TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID + ")"),
                "Default Camera-only query must exclude unselected local_media folders");
        check(rewrittenDefault.contains("remote_media rma WHERE rma.dedup_key = media.dedup_key AND rma.state = 0"),
                "Active cloud condition missing in default query");

        // 3. Hide Camera & omit all local folders
        String rewrittenHideAll = TimelineSqlRewriter.rewriteTimelineSqlQuery(
                v83Sql + " AND local_media.in_camera_folder = 1", Set.of());
        check(rewrittenHideAll.contains("local_media.in_camera_folder = -1"),
                "Hide camera did not neutralize local_media.in_camera_folder = 1");
        check(!rewrittenHideAll.contains("media.in_camera_folder = 1"),
                "Hide camera must not allow media.in_camera_folder = 1");

        // 4. Custom folder selection + hide camera
        Set<String> customOnly = new HashSet<>(Arrays.asList("540528482"));
        String rewrittenCustom = TimelineSqlRewriter.rewriteTimelineSqlQuery(
                v83Sql + " AND local_media.in_camera_folder = 1", customOnly);
        check(rewrittenCustom.contains("local_media.bucket_id IN (540528482)"),
                "Custom bucket did not rewrite local_media.in_camera_folder");
        check(rewrittenCustom.contains("(media.is_hidden = 0 OR (EXISTS (SELECT 1 FROM local_media lmc WHERE lmc.dedup_key = media.dedup_key AND lmc.bucket_id IN (540528482)"),
                "Custom bucket did not bypass media.is_hidden = 0");

        // 5. Fallback when burst_media.bucket_id IS NULL is absent (e.g. header count query)
        String noBurstSql = "SELECT date_header_utc_timestamp, COUNT(*) FROM media "
                + "WHERE media.is_hidden = 0 AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) AND media.is_deleted = 0 GROUP BY date_header_utc_timestamp";
        String rewrittenNoBurst = TimelineSqlRewriter.rewriteTimelineSqlQuery(noBurstSql, cameraOnly);
        check(rewrittenNoBurst.indexOf("media.is_deleted = 0 AND ((") > 0,
                "Fallback top-level filter not injected after media.is_deleted = 0");

        // If invoked with --emit-sql, print the SQL scenarios for external SQLite execution
        if (args != null && args.length > 0 && "--emit-sql".equals(args[0])) {
            System.out.println("SQL_DEFAULT=" + rewrittenDefault);
            System.out.println("SQL_HIDE_ALL=" + rewrittenHideAll);
            System.out.println("SQL_CUSTOM_DL=" + TimelineSqlRewriter.rewriteTimelineSqlQuery(
                    v83Sql, new HashSet<>(Arrays.asList(TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID, "540528482"))));
            System.out.println("SQL_INCL_SCR=" + TimelineSqlRewriter.rewriteTimelineSqlQuery(
                    v83Sql, new HashSet<>(Arrays.asList(TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID, "1028075469"))));
            System.out.println("SQL_NO_BURST=" + rewrittenNoBurst);
        }
    }

    private static void testNoBareTrailingSmaliLabels(Path repoDir) throws IOException {
        Path kotlinRoot = repoDir.resolve("patches/src/main/kotlin");
        Pattern blockPattern = Pattern.compile(
                "\\.(addInstructions|replaceInstructions)\\s*\\([^)]*?\"\"\"(.*?)\"\"\"\\s*(?:\\.trimIndent\\(\\)\\s*)?(?:,\\s*)?\\)",
                Pattern.DOTALL
        );
        Pattern listLabelPattern = Pattern.compile("add\\(\"(:[A-Za-z0-9_]+)\"\\)\\s*\\n\\s*}");

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(kotlinRoot)) {
            walk.filter(p -> p.toString().endsWith(".kt")).forEach(files::add);
        }
        check(!files.isEmpty(), "No Kotlin patch files found");

        for (Path file : files) {
            String content = Files.readString(file, StandardCharsets.UTF_8);

            Matcher bm = blockPattern.matcher(content);
            while (bm.find()) {
                String smali = bm.group(2);
                String[] lines = smali.split("\\R");
                String lastNonEmpty = "";
                for (int i = lines.length - 1; i >= 0; i--) {
                    String trimmed = lines[i].trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                        lastNonEmpty = trimmed;
                        break;
                    }
                }
                check(!lastNonEmpty.startsWith(":"),
                        "Bare trailing smali label '" + lastNonEmpty + "' in " + repoDir.relativize(file)
                                + " breaks morphe-patcher 2.8.0 (append nop)");
            }

            Matcher lm = listLabelPattern.matcher(content);
            check(!lm.find(),
                    "Bare trailing buildList label in " + repoDir.relativize(file)
                            + " breaks morphe-patcher 2.8.0 (append add(\"nop\"))");
        }
    }

    private static void testRepoBundleIcon(Path repoDir) throws IOException {
        Path pngPath = repoDir.resolve("patches-bundle.png");
        check(Files.isRegularFile(pngPath), "Missing patches-bundle.png for Morphe Manager repo DP (#14)");
        byte[] bytes = Files.readAllBytes(pngPath);
        check(bytes.length >= 24, "patches-bundle.png too small");
        byte[] sig = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        for (int i = 0; i < sig.length; i++) {
            check(bytes[i] == sig[i], "patches-bundle.png invalid PNG signature");
        }
        int width = ((bytes[16] & 0xFF) << 24) | ((bytes[17] & 0xFF) << 16)
                | ((bytes[18] & 0xFF) << 8) | (bytes[19] & 0xFF);
        int height = ((bytes[20] & 0xFF) << 24) | ((bytes[21] & 0xFF) << 16)
                | ((bytes[22] & 0xFF) << 8) | (bytes[23] & 0xFF);
        check(width >= 192 && height >= 192, "patches-bundle.png dimensions unexpected: " + width + "x" + height);

        String releaseWorkflow = Files.readString(repoDir.resolve(".github/workflows/release.yml"), StandardCharsets.UTF_8);
        check(releaseWorkflow.contains("patches-bundle.png"),
                "release.yml should purge patches-bundle.png on jsDelivr");
    }

    private static void testToolkitSharedTrashAndBranding(Path repoDir) throws IOException {
        String storageScanner = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/toolkit/StorageScanner.java"),
                StandardCharsets.UTF_8);
        check(storageScanner.contains("hasSharedOnlyItems(account.dbPath, items)"),
                "StorageScanner missing hasSharedOnlyItems check for shared/conversation trash (#99)");

        String dialog = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/toolkit/NativeToolkitDialog.java"),
                StandardCharsets.UTF_8);
        check(dialog.contains("SourceType.SHARED") && dialog.contains("shared conversations"),
                "NativeToolkitDialog missing SHARED trash confirmation note (#99)");
        check(dialog.contains("\"Action Failed\""),
                "NativeToolkitDialog missing AlertDialog for long action failures (#99)");

        // Toolkit failed to open: margins() was handed getLayoutParams() of views that had none yet (NPE).
        check(!dialog.contains(".getLayoutParams(), dp("),
                "NativeToolkitDialog must use the null-safe margins(view, ...) helper, not margins(view.getLayoutParams(), ...)");

        String gmsMaps = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/gms/GmsCoreMaps.kt"),
                StandardCharsets.UTF_8);
        check(gmsMaps.contains("hooks.asReversed()") && gmsMaps.contains("invoke-static/range"),
                "GmsCoreMaps killswitch hook must insert from the last match backwards and support registers above v15");
        String settingsScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/MorpheSettingsScreen.java"),
                StandardCharsets.UTF_8);
        check(settingsScreen.contains("LocalCreationDownloader.setDcimDecouplingEnabled(activity, c)")
                        && settingsScreen.contains("LocalCreationDownloader.isDcimControlIncluded()"),
                "Morphe Settings must expose the Decouple DCIM folders toggle when the DCIM patch is included");
        check(settingsScreen.contains("if (DeviceSpoofHelper.isPatchIncluded()) addPrefRow")
                        && settingsScreen.contains("if (PhotosOnlyBackupFilter.isPatchIncluded()) addSwitchRow")
                        && settingsScreen.split("if \\(LocalCreationDownloader\\.isPatchIncluded\\(\\)\\) addPrefRow", -1).length == 3,
                "Morphe Settings rows must be hidden when their patch (or patch option) is not included");
        String toolkitBindings = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/flags/ToolkitBindingsPatch.kt"),
                StandardCharsets.UTF_8);
        check(toolkitBindings.contains("val uploadAttrDesc = uploadOptionsCtor?.second"),
                "Upload attribution enum must come from the options constructor (8.3.0 has two MANUAL_BACKUP enums)");
        String seeder = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/PhotosModelSeeder.java"),
                StandardCharsets.UTF_8);
        check(seeder.contains("ProtoPackageRewriter.rewrite("),
                "PhotosModelSeeder must rewrite protobuf length prefixes for custom package names of any length");

        String gmsSupport = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/gms/GmsCoreSupportPatch.kt"),
                StandardCharsets.UTF_8);
        String gmsConstants = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/gms/Constants.kt"),
                StandardCharsets.UTF_8);
        check(gmsSupport.contains("key = \"package-name\"")
                && gmsSupport.contains(".clone")
                && gmsConstants.contains("com.google.android.apps.photos")
                && gmsConstants.contains("app.morphe.android.apps.photos"),
                "GmsCoreSupportPatch missing package-name options (#101)");
        check(gmsSupport.contains("key = \"custom-package-name\"")
                && gmsSupport.contains("customPackageNameOption.value?.trim()?.takeIf { it.isNotEmpty() } ?: packageNameOption.value"),
                "GmsCoreSupportPatch must offer a free-text custom-package-name option that overrides the preset");
        check(gmsSupport.contains("key = \"gms-provider\"")
                && gmsSupport.contains("DEFAULT_GMS_CORE_VENDOR_GROUP_ID")
                && gmsSupport.contains("MORPHE_GMS_CORE_VENDOR_GROUP_ID"),
                "GmsCoreSupportPatch must offer gms-provider selection for app.revanced and app.morphe");

        String sharedGms = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt"),
                StandardCharsets.UTF_8);
        check(!sharedGms.contains("keepOfficialPackageNameOption"),
                "Shared GmsCoreSupportPatch unexpectedly re-added keepOfficialPackageNameOption (#101)");
        check(sharedGms.contains("DEFAULT_GMS_CORE_VENDOR_GROUP_ID = \"app.revanced\"")
                && sharedGms.contains("MORPHE_GMS_CORE_VENDOR_GROUP_ID = \"app.morphe\""),
                "Shared GmsCoreSupportPatch missing app.revanced / app.morphe vendor constants");

        for (String rel : new String[]{
                "extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/map/PhotosMapHelper.java",
                "extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/GooglePhotosAccountAvatar.java",
                "extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/LocalCreationDownloader.java",
                "extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/backup/health/QuotaLedgerScreen.java",
        }) {
            String src = Files.readString(repoDir.resolve(rel), StandardCharsets.UTF_8);
            check(!src.contains("\"app.revanced"),
                    rel + " must not hardcode app.revanced; use GmsCoreSupportPatch getters");
        }

        String timelineFilter = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/PhotosTimelineFilter.java"),
                StandardCharsets.UTF_8);
        check(timelineFilter.contains("\"main_grid_query_date_headers\"")
                        && timelineFilter.contains("ENABLE_WRITE_AHEAD_LOGGING")
                        && timelineFilter.contains("PRAGMA wal_checkpoint(TRUNCATE)")
                        && timelineFilter.contains(".commit()")
                        && timelineFilter.contains("\"all_photos\"")
                        && timelineFilter.contains("Utils.restartApp(activity)"),
                "PhotosTimelineFilter missing WAL-safe grid cache clear / restart (#106)");
    }

    private static void testHybridStorageProfile(Path repoDir) throws IOException {
        String settingsScreen = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/MorpheSettingsScreen.java"),
                StandardCharsets.UTF_8);
        int dialogIdx = settingsScreen.indexOf("private static void showBackupProfileDialog");
        check(dialogIdx >= 0, "MorpheSettingsScreen missing showBackupProfileDialog");
        String dialogBody = settingsScreen.substring(dialogIdx, Math.min(settingsScreen.length(), dialogIdx + 1400));
        check(dialogBody.contains("DeviceSpoofHelper.PROFILE_HYBRID_4K_AI"),
                "showBackupProfileDialog must expose PROFILE_HYBRID_4K_AI (#6)");
        int choiceIdx = settingsScreen.indexOf("private static void showChoiceDialog");
        check(choiceIdx >= 0, "MorpheSettingsScreen missing showChoiceDialog");
        String choiceBody = settingsScreen.substring(choiceIdx, Math.min(settingsScreen.length(), choiceIdx + 3600));
        check(choiceBody.contains("new ScrollView(") && choiceBody.contains("MeasureSpec.AT_MOST"),
                "showChoiceDialog must wrap content in a height-capped ScrollView so action buttons are never clipped");

        String spoofHelper = Files.readString(
                repoDir.resolve("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/DeviceSpoofHelper.java"),
                StandardCharsets.UTF_8);
        int effStart = spoofHelper.indexOf("getEffectiveProfile()");
        int effEnd = spoofHelper.indexOf("isStorageSaver()", effStart);
        String effBody = spoofHelper.substring(effStart, effEnd);
        check(!effBody.contains("PROFILE_HYBRID_4K_AI"),
                "getEffectiveProfile must not hardcode PROFILE_HYBRID_4K_AI to Pixel XL (#6)");
        check(spoofHelper.contains("DEFAULT_SETTING_PROFILE = PROFILE_HYBRID_4K_AI")
                        && spoofHelper.contains("public static String getDefaultProfile() { return DEFAULT_SETTING_PROFILE; }")
                        && spoofHelper.contains(".getString(PREF_KEY_PROFILE, getDefaultProfile())"),
                "DeviceSpoofHelper must default to PROFILE_HYBRID_4K_AI via getDefaultProfile()");
        check(settingsScreen.contains("Hybrid Mode (Recommended)")
                        && settingsScreen.contains("Hybrid Mode recommended"),
                "MorpheSettingsScreen must mark Hybrid Mode as recommended with suggestion text");
        check(spoofHelper.contains("PROFILE_AUTO.equalsIgnoreCase(sel) || PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)"),
                "PROFILE_HYBRID_4K_AI must behave dynamically like PROFILE_AUTO (#6)");
        check(spoofHelper.contains("public static String getAiSystemProperty(String key, String originalValue)"),
                "DeviceSpoofHelper must define getAiSystemProperty for Hybrid AI spoofing (#6)");
        check(spoofHelper.contains("if (isHybridAiEnabled() && feature != null && isModernPixelFeature(feature))"),
                "resolveAiSystemFeature must unlock modern Pixel AI features in Hybrid mode (#6)");

        String spoofPatch = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/features/SpoofFeaturesPatch.kt"),
                StandardCharsets.UTF_8);
        check(spoofPatch.contains("patchSystemPropertyReads(SYSTEM_PROPERTY_KEYS, isAiCandidate)")
                        && spoofPatch.contains("if (isAiCandidate) \"getAiSystemProperty\" else \"getSystemProperty\""),
                "SpoofFeaturesPatch must route AI candidate SystemProperties reads to getAiSystemProperty (#6)");

        String buildPatch = Files.readString(
                repoDir.resolve("patches/src/main/kotlin/app/morphe/patches/all/misc/build/BaseSpoofBuildInfoPatch.kt"),
                StandardCharsets.UTF_8);
        check(buildPatch.contains("\"MODEL\"        to \"getAiModel\"")
                        && buildPatch.contains("classDef.type.isAiBuildCandidate()"),
                "BaseSpoofBuildInfoPatch must route AI candidate Build.* reads to getAi* getters (#6)");
    }

    public static void main(String[] args) throws Exception {
        Path repoDir = Paths.get("").toAbsolutePath();
        testTimelineSqlRewriter(args);
        testNoBareTrailingSmaliLabels(repoDir);
        testRepoBundleIcon(repoDir);
        testToolkitSharedTrashAndBranding(repoDir);
        testHybridStorageProfile(repoDir);
        System.out.println("Passed " + checks + " fix regression checks.");
    }
}
