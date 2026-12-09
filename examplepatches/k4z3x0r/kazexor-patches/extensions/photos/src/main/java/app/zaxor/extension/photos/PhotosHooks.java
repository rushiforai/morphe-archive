// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosHooks.java
// Java / Android API 26+ / Runtime-toggleable bytecode hook entrypoints & live telemetry counters for Photos X0R

package app.zaxor.extension.photos;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public final class PhotosHooks {

    private static final ConcurrentHashMap<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();

    /** Dynamic BooleanSupplier for Google Photos' debug.photos.disable_udon switch. */
    public static final BooleanSupplier MAGIC_EDITOR_OFF_SUPPLIER = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS);
            if (hide) recordHit("hide_ai_magic_editor");
            return hide;
        }
    };

    private static final String[] AI_PROMO_WORDS = {
            "ask_photos", "ellmann", "agent_chat", "gemini", "remix", "bluejay",
            "kefir", "soba", "looks", "mft", "my_fits", "outfit", "magic", "udon",
            "genai", "gen_ai", "help_me_edit"
    };

    private static final String[] PRINT_SHOP_WORDS = {
            "print", "photobook", "photo_book", "canvas", "wall_art", "retail_print", "mug", "store_promo"
    };

    private static final String[] MEMORY_NAG_WORDS = {
            "memory", "memories", "creation", "try_this", "cinematic", "collage_promo", "highlight_video"
    };

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "msclkid", "igsh", "igshid", "si", "ref_src",
            "_ga", "_gl", "mc_cid", "mc_eid", "hl_ref", "ved", "ei"
    )));

    private PhotosHooks() {
    }

    public static void recordHit(String key) {
        if (key == null) return;
        AtomicInteger c = HIT_COUNTS.get(key);
        if (c == null) {
            AtomicInteger created = new AtomicInteger(0);
            AtomicInteger prev = HIT_COUNTS.putIfAbsent(key, created);
            c = prev != null ? prev : created;
        }
        c.incrementAndGet();
    }

    public static int getHitCount(String key) {
        AtomicInteger c = HIT_COUNTS.get(key);
        return c != null ? c.get() : 0;
    }

    public static String formatHitSummary() {
        if (HIT_COUNTS.isEmpty()) return "none yet";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HIT_COUNTS.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append('=').append(e.getValue().get());
        }
        return sb.toString();
    }

    // ---- Clean Feed, AI & Promos ----

    public static boolean shouldHideAiTools() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS);
        if (active) recordHit("hide_ai_tools");
        return active;
    }

    public static boolean shouldBlockCreateAiAction(Object action) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)) return false;
        if (!(action instanceof Enum<?>)) return false;
        String name = ((Enum<?>) action).name();
        switch (name) {
            case "LAUNCH_PHOTO_REMIX":
            case "LAUNCH_VIDEO_REMIX":
            case "LAUNCH_PHOTO_TO_VIDEO":
            case "LAUNCH_MY_FITS":
            case "LAUNCH_OUTFIT_CREATION":
            case "LAUNCH_MOODS":
            case "LAUNCH_OSWALD":
                recordHit("hide_ai_create_action");
                return true;
            default:
                return false;
        }
    }

    public static List<Object> filterCreateTools(List<?> tools, String titleIdsCsv) {
        if (tools == null) return Collections.emptyList();
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)
                || titleIdsCsv == null || titleIdsCsv.isEmpty()) {
            return new ArrayList<>(tools);
        }
        String[] parts = titleIdsCsv.split(",");
        int[] ids = new int[parts.length];
        int validCount = 0;
        for (String part : parts) {
            try {
                ids[validCount++] = Integer.parseInt(part.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        List<Object> kept = new ArrayList<>(tools.size());
        for (Object tool : tools) {
            if (!hasAnyIntField(tool, ids, validCount)) {
                kept.add(tool);
            } else {
                recordHit("hide_ai_create_tool");
            }
        }
        return kept;
    }

    private static boolean hasAnyIntField(Object obj, int[] ids, int count) {
        if (obj == null || count == 0) return false;
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (f.getType() != int.class || Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                int val = f.getInt(obj);
                for (int i = 0; i < count; i++) {
                    if (val == ids[i]) return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    /**
     * Unified runtime-toggleable promo filter for FeaturePromoManagerMixin.
     * Preserves privacy/legal notices and broken-state warnings (storage full / payment failed).
     */
    public static boolean shouldSuppressPromo(Object category, String id, Object surface) {
        String catName = category instanceof Enum<?> ? ((Enum<?>) category).name() : "";
        if ("URGENT_PRIVACY_LEGAL".equals(catName) || "BROKEN_STATE".equals(catName)) {
            return false;
        }
        String surfName = surface instanceof Enum<?> ? ((Enum<?>) surface).name() : "";
        String lowerId = id != null ? id.toLowerCase(Locale.ROOT) : "";

        // 1. AI & Gemini promos
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)) {
            if ("ASK_PHOTOS".equals(surfName) || "MY_FITS".equals(surfName)) {
                recordHit("hide_ai_promo");
                return true;
            }
            for (String w : AI_PROMO_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_ai_promo");
                    return true;
                }
            }
        }

        // 2. Print & shop offers
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_PRINT_SHOP_OFFERS)) {
            for (String w : PRINT_SHOP_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_print_promo");
                    return true;
                }
            }
        }

        // 3. Google One & storage upsells
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS)) {
            if ("MONETIZATION".equals(catName)
                    || "BACKUP".equals(catName)
                    || "GNP_IN_APP".equals(catName)
                    || lowerId.contains("google_one")
                    || lowerId.contains("storage")
                    || lowerId.contains("winback")) {
                recordHit("hide_storage_promo");
                return true;
            }
        }

        // 4. Memories & Creations launch nags
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_MEMORIES_NAGS)) {
            if (PhotosSettings.isFeatureActive(PhotosPatchFeature.RESTORE_MADE_FOR_YOU)
                    && (lowerId.contains("made_for_you") || lowerId.contains("creation"))) {
                return false;
            }
            if ("GTM".equals(catName) || "FREE_FEATURES".equals(catName)) {
                recordHit("hide_memories_nag");
                return true;
            }
            for (String w : MEMORY_NAG_WORDS) {
                if (lowerId.contains(w)) {
                    recordHit("hide_memories_nag");
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean shouldHideStorageCard() {
        boolean hide = PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS);
        if (hide) recordHit("hide_storage_card");
        return hide;
    }

    public static boolean shouldBlockTelemetry() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.REMOVE_TELEMETRY);
        if (active) recordHit("block_telemetry");
        return active;
    }

    // ---- Camera, DCIM & Local Media ----

    public static boolean filterAskPhotosReady(boolean originalReady) {
        if (!originalReady) return false;
        return !shouldHideAiTools();
    }

    public static int filterAskPhotosState(int originalState) {
        return shouldHideAiTools() ? 1 : originalState;
    }

    public static List<?> filterCreateToolsDefault(List<?> items) {
        String csv = PhotosSettings.getBuildDefault("photos_create_ai_title_ids");
        return filterCreateTools(items, csv);
    }

    /**
     * Unified deterministic DCIM camera folder decision (eliminates collision between
     * ONLY_REAL_CAMERA_DCIM and ENABLE_DCIM_BACKUP_CONTROL):
     * Returns 0 (not forced Camera -> individual toggle) when ENABLE_DCIM_BACKUP_CONTROL is active,
     * else 1 (DCIM/Camera only) / 0 (non-Camera DCIM) when ONLY_REAL_CAMERA_DCIM is active,
     * else -1 (delegate to stock logic).
     */
    public static int cameraFolderDecision(String rawPath) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL)) {
            recordHit("dcim_backup_control");
            return 0;
        }
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM)) {
            return -1;
        }
        if (rawPath == null || rawPath.isEmpty()) return 0;
        String lower = rawPath.replace('\\', '/').toLowerCase(Locale.ROOT);
        if (lower.contains("/mars_files/")) {
            return 0;
        }
        boolean isRealCamera = lower.contains("/dcim/camera/")
                || lower.endsWith("/dcim/camera")
                || lower.equals("dcim/camera");
        recordHit(isRealCamera ? "dcim_camera_match" : "dcim_non_camera_separated");
        return isRealCamera ? 1 : 0;
    }

    public static boolean shouldEnableDcimBackupControl() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL);
        if (active) recordHit("dcim_backup_control");
        return active;
    }

    public static boolean filterInCameraFolderFlag(boolean originalInCamera) {
        if (!originalInCamera) return false;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION)) {
            return true;
        }
        recordHit("fix_dcim_classification");
        return false;
    }

    public static boolean shouldRelaxLocalMediaReadGuard() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.INDEPENDENT_MEDIA_SCANNER);
        if (active) recordHit("independent_media_scanner");
        return active;
    }

    // ---- Auto-Download AI Models (MDD), Made for You, Upload Photos Only, Timeline Filter, Floating Bar, Story Fonts, Exynos, Phenotype ----

    public static boolean shouldAutoSeedAiModels() {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_DOWNLOAD_AI_MODELS)) {
            return false;
        }
        String mode = PhotosSettings.getAiModelsBypassMode();
        boolean active = "auto_seed".equals(mode) || "bypass_mdd_wait".equals(mode);
        if (active) recordHit("auto_download_ai_models");
        return active;
    }

    public static boolean shouldBypassMddWait() {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_DOWNLOAD_AI_MODELS)) {
            return false;
        }
        recordHit("mdd_wait_bypass");
        return true;
    }

    public static boolean shouldRestoreMadeForYou() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RESTORE_MADE_FOR_YOU);
        if (active) recordHit("restore_made_for_you");
        return active;
    }

    public static boolean shouldAllowLocalCreationDownload() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.RESTORE_MADE_FOR_YOU);
        if (active) recordHit("creation_local_download");
        return active;
    }

    public static boolean shouldUploadPhotosOnly() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.UPLOAD_PHOTOS_ONLY);
        if (active) recordHit("upload_photos_only");
        return active;
    }

    public static boolean shouldSkipVideoBackup(String mimeOrPath) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.UPLOAD_PHOTOS_ONLY)) {
            return false;
        }
        if (mimeOrPath == null) return false;
        String lower = mimeOrPath.toLowerCase(Locale.ROOT);
        boolean isVideo = lower.startsWith("video/")
                || lower.endsWith(".mp4")
                || lower.endsWith(".mkv")
                || lower.endsWith(".mov")
                || lower.endsWith(".webm")
                || lower.endsWith(".3gp")
                || lower.endsWith(".avi");
        if (isVideo) recordHit("upload_photos_only_skip_video");
        return isVideo;
    }

    public static boolean shouldShowFolderInTimeline(String folderPathOrBucket) {
        return PhotosTimelineFilter.shouldShowFolder(folderPathOrBucket);
    }

    public static String rewriteTimelineSql(String sql) {
        return PhotosTimelineFilter.rewriteTimelineSql(sql);
    }

    public static int getFloatingTabBarStyleCode() {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.FLOATING_TAB_BAR)) {
            return 0;
        }
        String style = PhotosSettings.getFloatingTabBarStyle();
        recordHit("floating_tab_bar_" + style);
        if ("compact".equals(style)) return 1;
        if ("minimal".equals(style)) return 2;
        return 0;
    }

    public static boolean shouldEnableStoryFontsAndCarousel() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.STORY_FONTS_MEMORY_CAROUSEL);
        if (active) recordHit("story_fonts_memory_carousel");
        return active;
    }

    public static boolean shouldApplyExynosVideoCompat() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.EXYNOS_VIDEO_COMPAT);
        if (active) recordHit("exynos_video_compat");
        return active;
    }

    public static boolean isExynosEncoderName(String codecName) {
        if (codecName == null) return false;
        String lower = codecName.toLowerCase(Locale.ROOT);
        return lower.startsWith("omx.exynos.") || lower.startsWith("c2.exynos.");
    }

    public static boolean filterPhenotypeBool(String flagName, boolean original) {
        return PhotosPhenotypeManager.resolveBooleanFlag(flagName, original);
    }

    public static long filterPhenotypeLong(String flagName, long original) {
        return PhotosPhenotypeManager.resolveLongFlag(flagName, original);
    }

    public static String filterPhenotypeString(String flagName, String original) {
        return PhotosPhenotypeManager.resolveStringFlag(flagName, original);
    }

    // ---- Spoof Features (Pixel XL / Pixel 5 / Pixel 9 Pro XL / Auto) ----

    public static String resolveEffectiveSpoofProfile() {
        String profile = PhotosSettings.getSpoofProfile();
        if ("auto".equals(profile)) {
            return "pixel_xl";
        }
        return profile;
    }

    public static String spoofBuildManufacturer(String original) { return spoofBuildField("MANUFACTURER", original); }
    public static String spoofBuildBrand(String original) { return spoofBuildField("BRAND", original); }
    public static String spoofBuildModel(String original) { return spoofBuildField("MODEL", original); }
    public static String spoofBuildDevice(String original) { return spoofBuildField("DEVICE", original); }
    public static String spoofBuildProduct(String original) { return spoofBuildField("PRODUCT", original); }
    public static String spoofBuildFingerprint(String original) { return spoofBuildField("FINGERPRINT", original); }

    public static String spoofBuildField(String fieldName, String original) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SPOOF_FEATURES) || fieldName == null) {
            return original;
        }
        String profile = resolveEffectiveSpoofProfile();
        recordHit("spoof_build_" + profile);
        if ("MANUFACTURER".equals(fieldName) || "BRAND".equals(fieldName)) {
            return "Google";
        }
        if ("pixel_5".equals(profile)) {
            switch (fieldName) {
                case "MODEL": return "Pixel 5";
                case "DEVICE":
                case "PRODUCT": return "redfin";
                case "FINGERPRINT": return "google/redfin/redfin:14/UP1A.231105.001/10817346:user/release-keys";
                default: return original;
            }
        } else if ("pixel_9_pro_xl".equals(profile)) {
            switch (fieldName) {
                case "MODEL": return "Pixel 9 Pro XL";
                case "DEVICE":
                case "PRODUCT": return "komodo";
                case "FINGERPRINT": return "google/komodo/komodo:15/AP3A.241005.015/12366759:user/release-keys";
                default: return original;
            }
        } else {
            switch (fieldName) {
                case "MODEL": return "Pixel XL";
                case "DEVICE":
                case "PRODUCT": return "marlin";
                case "FINGERPRINT": return "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys";
                default: return original;
            }
        }
    }

    public static Boolean checkSpoofedSystemFeature(String featureName) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SPOOF_FEATURES) || featureName == null) {
            return null;
        }
        String profile = resolveEffectiveSpoofProfile();
        if ("com.google.android.feature.PIXEL_EXPERIENCE".equals(featureName)) {
            recordHit("spoof_feature_hit");
            return Boolean.TRUE;
        }
        if ("pixel_xl".equals(profile)) {
            if ("com.google.android.apps.photos.NEXUS_PRELOAD".equals(featureName)
                    || "com.google.android.apps.photos.PIXEL_2016_PRELOAD".equals(featureName)) {
                recordHit("spoof_feature_hit");
                return Boolean.TRUE;
            }
        } else if ("pixel_5".equals(profile)) {
            if ("com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE".equals(featureName)
                    || "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE".equals(featureName)) {
                recordHit("spoof_feature_hit");
                return Boolean.TRUE;
            }
            if (featureName.startsWith("com.google.android.apps.photos.PIXEL_2021")
                    || featureName.startsWith("com.google.android.apps.photos.PIXEL_2022")
                    || featureName.startsWith("com.google.android.apps.photos.PIXEL_2023")
                    || featureName.startsWith("com.google.android.apps.photos.PIXEL_2024")) {
                return Boolean.FALSE;
            }
        } else if ("pixel_9_pro_xl".equals(profile)) {
            if ("com.google.android.apps.photos.PIXEL_2024_EXPERIENCE".equals(featureName)) {
                recordHit("spoof_feature_hit");
                return Boolean.TRUE;
            }
        }
        return null;
    }

    public static boolean filterHasSystemFeature(PackageManager pm, String featureName) {
        Boolean override = checkSpoofedSystemFeature(featureName);
        if (override != null) return override;
        return pm != null && featureName != null && pm.hasSystemFeature(featureName);
    }

    public static boolean filterHasSystemFeature(PackageManager pm, String featureName, int version) {
        Boolean override = checkSpoofedSystemFeature(featureName);
        if (override != null) return override;
        return pm != null && featureName != null && pm.hasSystemFeature(featureName, version);
    }

    public static boolean shouldFixSelectedAccount() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.FIX_SELECTED_ACCOUNT);
        if (active) recordHit("fix_selected_account");
        return active;
    }

    public static boolean shouldDisablePlayAutoUpdates() {
        boolean active = PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_PLAY_AUTO_UPDATES);
        if (active) recordHit("disable_play_updates");
        return active;
    }

    // ---- Share Link Sanitizer ----

    public static void sanitizeOutgoingIntent(Intent intent) {
        if (intent == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.SANITIZE_SHARED_LINKS)) {
            return;
        }
        try {
            String action = intent.getAction();
            if (!Intent.ACTION_SEND.equals(action)
                    && !Intent.ACTION_SEND_MULTIPLE.equals(action)
                    && !Intent.ACTION_VIEW.equals(action)) {
                return;
            }
            CharSequence extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extraText != null) {
                String orig = extraText.toString();
                String cleaned = sanitizeTextUrls(orig);
                if (!cleaned.equals(orig)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                    recordHit("sanitize_shared_link");
                }
            }
            Uri data = intent.getData();
            if (data != null && ("http".equalsIgnoreCase(data.getScheme()) || "https".equalsIgnoreCase(data.getScheme()))) {
                String origUrl = data.toString();
                String cleanedUrl = sanitizeSingleUrl(origUrl);
                if (!cleanedUrl.equals(origUrl)) {
                    String mimeType = intent.getType();
                    if (mimeType != null) {
                        intent.setDataAndType(Uri.parse(cleanedUrl), mimeType);
                    } else {
                        intent.setData(Uri.parse(cleanedUrl));
                    }
                    recordHit("sanitize_shared_link");
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Share intent sanitize skipped", e);
        }
    }

    public static String sanitizeTextUrls(String text) {
        if (text == null || text.isEmpty()) return "";
        String lower = text.toLowerCase(Locale.ROOT);
        if (!lower.contains("http://") && !lower.contains("https://")) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        while (i < n) {
            int httpIdx = lower.indexOf("http://", i);
            int httpsIdx = lower.indexOf("https://", i);
            int start;
            if (httpIdx < 0) start = httpsIdx;
            else if (httpsIdx < 0) start = httpIdx;
            else start = Math.min(httpIdx, httpsIdx);
            if (start < 0) {
                out.append(text, i, n);
                break;
            }
            out.append(text, i, start);
            int end = start;
            while (end < n && !Character.isWhitespace(text.charAt(end))) {
                end++;
            }
            int urlEnd = end;
            while (urlEnd > start && isTrailingUrlPunctuation(text.charAt(urlEnd - 1))) {
                urlEnd--;
            }
            String token = text.substring(start, urlEnd);
            out.append(sanitizeSingleUrl(token));
            if (urlEnd < end) {
                out.append(text, urlEnd, end);
            }
            i = end;
        }
        return out.toString();
    }

    private static boolean isTrailingUrlPunctuation(char c) {
        return c == '.' || c == ',' || c == ';' || c == '!' || c == '?'
                || c == ')' || c == ']' || c == '}' || c == '>' || c == '"' || c == '\'';
    }

    public static String sanitizeSingleUrl(String url) {
        if (url == null || url.isEmpty()) return "";
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int firstHash = url.indexOf('#');
        if (firstHash >= 0 && firstHash < qIdx) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String frag = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + frag;

        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) {
            return base + frag;
        }
        return base + "?" + kept + frag;
    }

    // ---- Zero-Scratch Haptics Call-Site Wrappers ----

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_HAPTICS)) {
            recordHit("disable_haptics");
            return false;
        }
        return view != null && view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_HAPTICS)) {
            recordHit("disable_haptics");
            return false;
        }
        return view != null && view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long millis) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_HAPTICS)) {
            recordHit("disable_haptics");
            return;
        }
        if (vibrator != null) vibrator.vibrate(millis);
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_HAPTICS)) {
            recordHit("disable_haptics");
            return;
        }
        if (vibrator != null && effect != null) vibrator.vibrate(effect);
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect effect, VibrationAttributes attrs) {
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DISABLE_HAPTICS)) {
            recordHit("disable_haptics");
            return;
        }
        if (vibrator != null && effect != null) {
            if (Build.VERSION.SDK_INT >= 33 && attrs != null) {
                vibrator.vibrate(effect, attrs);
            } else {
                vibrator.vibrate(effect);
            }
        }
    }
}
