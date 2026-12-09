// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppHooks.java
// Java / Android API 26+ / Runtime DEX bridge hooks & URL tracking sanitizer for WhatsApp X0R

package app.zaxor.extension.whatsapp;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class WhatsAppHooks {

    private static final Map<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();
    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "igshid", "igsh", "gclid", "si", "mc_eid", "mc_cid", "ref", "ref_src", "spm"
    ));

    private WhatsAppHooks() {
    }

    public static void recordHit(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            HIT_COUNTS.computeIfAbsent(featureId, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }

    public static int getHitCount(String featureId) {
        AtomicInteger c = HIT_COUNTS.get(featureId);
        return c != null ? c.get() : 0;
    }

    public static boolean isHideReadReceiptsActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_READ_RECEIPTS);
        if (on) recordHit(WhatsAppPatchFeature.HIDE_READ_RECEIPTS.featureId);
        return on;
    }

    public static boolean isHideTypingActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_TYPING_INDICATOR);
        if (on) recordHit(WhatsAppPatchFeature.HIDE_TYPING_INDICATOR.featureId);
        return on;
    }

    public static boolean isFreezeLastSeenActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.FREEZE_LAST_SEEN);
        if (on) recordHit(WhatsAppPatchFeature.FREEZE_LAST_SEEN.featureId);
        return on;
    }

    public static boolean isKeepDeletedMessagesActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.KEEP_DELETED_MESSAGES);
        if (on) recordHit(WhatsAppPatchFeature.KEEP_DELETED_MESSAGES.featureId);
        return on;
    }

    public static boolean isBlockFalcoTelemetryActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.BLOCK_FALCO_TELEMETRY);
        if (on) recordHit(WhatsAppPatchFeature.BLOCK_FALCO_TELEMETRY.featureId);
        return on;
    }

    public static boolean isRemoveMetaAiActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.REMOVE_META_AI);
        if (on) recordHit(WhatsAppPatchFeature.REMOVE_META_AI.featureId);
        return on;
    }

    public static boolean isHdMediaQualityActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HD_MEDIA_QUALITY);
        if (on) recordHit(WhatsAppPatchFeature.HD_MEDIA_QUALITY.featureId);
        return on;
    }

    public static boolean isSuppressSoftwareExpiredActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.SUPPRESS_SOFTWARE_EXPIRED);
        if (on) recordHit(WhatsAppPatchFeature.SUPPRESS_SOFTWARE_EXPIRED.featureId);
        return on;
    }

    public static boolean isMicrogCompatActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.MICROG_COMPATIBILITY);
        if (on) recordHit(WhatsAppPatchFeature.MICROG_COMPATIBILITY.featureId);
        return on;
    }

    public static boolean isLocalBackupFriendlyActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.ENABLE_LOCAL_BACKUP);
        if (on) recordHit(WhatsAppPatchFeature.ENABLE_LOCAL_BACKUP.featureId);
        return on;
    }

    public static String sanitizeUrlIfEnabled(String url) {
        if (url == null) return null;
        String current = url;
        if (WhatsAppWaveVHelpers.isCleanSharedUrlsActive()) {
            current = WhatsAppWaveVHelpers.cleanSharedUrl(current);
        }
        if (!WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.SANITIZE_SHARING_LINKS)) {
            return current;
        }
        String cleaned = stripTrackingParams(current);
        if (!cleaned.equals(current)) {
            recordHit(WhatsAppPatchFeature.SANITIZE_SHARING_LINKS.featureId);
        }
        return cleaned;
    }

    public static String stripTrackingParams(String input) {
        if (input == null || !input.contains("?") || (!input.startsWith("http://") && !input.startsWith("https://"))) {
            return input;
        }
        int hashIdx = input.indexOf('#');
        String fragment = hashIdx >= 0 ? input.substring(hashIdx) : "";
        String withoutFrag = hashIdx >= 0 ? input.substring(0, hashIdx) : input;
        int qIdx = withoutFrag.indexOf('?');
        if (qIdx < 0) return input;
        String base = withoutFrag.substring(0, qIdx);
        String query = withoutFrag.substring(qIdx + 1);
        if (query.isEmpty()) return base + fragment;

        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        return kept.length() > 0 ? base + "?" + kept + fragment : base + fragment;
    }

    public static String formatHitStats() {
        if (HIT_COUNTS.isEmpty()) {
            return WhatsAppI18n.t("No runtime hook triggers recorded yet.", "Chưa ghi nhận lượt kích hoạt hook nào.");
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HIT_COUNTS.entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        return sb.toString().trim();
    }

    static void resetStatsForTests() {
        HIT_COUNTS.clear();
    }
}
