// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderHooks.java
// Java / Android API 26+ / Fast-path runtime hook bridge & live HookStatus telemetry

package app.zaxor.extension.tinder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class TinderHooks {

    private static final ConcurrentHashMap<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();

    private TinderHooks() {
    }

    public static void recordHit(String featureId) {
        if (featureId == null || featureId.isEmpty()) return;
        AtomicInteger counter = HIT_COUNTS.get(featureId);
        if (counter == null) {
            AtomicInteger created = new AtomicInteger(0);
            AtomicInteger existing = HIT_COUNTS.putIfAbsent(featureId, created);
            counter = existing != null ? existing : created;
        }
        counter.incrementAndGet();
    }

    public static int getHitCount(String featureId) {
        AtomicInteger c = HIT_COUNTS.get(featureId);
        return c != null ? c.get() : 0;
    }

    public static Map<String, Integer> snapshotHitCounts() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (TinderPatchFeature f : TinderPatchFeature.values()) {
            int hits = getHitCount(f.featureId);
            if (hits > 0) {
                out.put(f.featureId, hits);
            }
        }
        return Collections.unmodifiableMap(out);
    }

    // ---- Swipe & Discovery ----

    public static boolean shouldForceUnlimitedRewind(boolean originalEligible) {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.UNLIMITED_REWIND)) {
            recordHit(TinderPatchFeature.UNLIMITED_REWIND.featureId);
            TinderSwipeStats.recordRewind();
            return true;
        }
        if (originalEligible) {
            TinderSwipeStats.recordRewind();
        }
        return originalEligible;
    }

    public static void recordSwipeType(Object swipeTypeObj) {
        if (swipeTypeObj == null) return;
        boolean statsActive = TinderSettings.isFeatureActive(TinderPatchFeature.SWIPE_STATS);
        boolean guardActive = TinderSettings.isFeatureActive(TinderPatchFeature.DAILY_SWIPE_GUARD);
        boolean sessionBudgetActive = TinderWaveVController.isSessionSwipeBudgetActive();
        if (!statsActive && !guardActive && !sessionBudgetActive) return;
        String name = String.valueOf(swipeTypeObj).toUpperCase(java.util.Locale.ROOT);
        boolean counted = false;
        if (name.contains("SUPER")) {
            if (statsActive) recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
            if (statsActive || guardActive) TinderSwipeStats.recordSuperLike();
            counted = true;
        } else if (name.contains("LIKE")) {
            if (statsActive) recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
            if (statsActive || guardActive) TinderSwipeStats.recordLike();
            counted = true;
        } else if (name.contains("PASS")) {
            if (statsActive) recordHit(TinderPatchFeature.SWIPE_STATS.featureId);
            if (statsActive || guardActive) TinderSwipeStats.recordPass();
            counted = true;
        }
        if (counted && sessionBudgetActive) {
            TinderWaveVController.recordSessionSwipe(TinderRuntime.getTopHostActivity());
        }
        if (counted && guardActive) {
            int todayTotal = TinderSwipeStats.getTodayLikes()
                    + TinderSwipeStats.getTodayPasses()
                    + TinderSwipeStats.getTodaySuperLikes();
            int milestone = TinderVaultStore.evaluateSwipeGuardMilestone(todayTotal);
            if (milestone > 0) {
                recordHit(TinderPatchFeature.DAILY_SWIPE_GUARD.featureId);
                int limit = TinderVaultStore.getEffectiveDailySwipeLimit();
                android.app.Activity host = TinderRuntime.getTopHostActivity();
                if (host != null) {
                    final String msg = milestone >= 100
                            ? TinderI18n.t(
                                    "Daily swipe goal reached (" + todayTotal + "/" + limit + "). Take a short break or snooze +25 in Tinder X0R.",
                                    "Đã chạm hạn mức quẹt hôm nay (" + todayTotal + "/" + limit + "). Nghỉ một chút hoặc gia hạn +25 trong Tinder X0R.")
                            : TinderI18n.t(
                                    "80% of daily swipe budget used (" + todayTotal + "/" + limit + ").",
                                    "Đã dùng 80% hạn mức quẹt hôm nay (" + todayTotal + "/" + limit + ").");
                    host.runOnUiThread(() -> {
                        try {
                            android.widget.Toast.makeText(host, msg, android.widget.Toast.LENGTH_LONG).show();
                        } catch (Throwable ignored) {
                        }
                    });
                }
            }
        }
    }

    public static String appendVersionBadge(String originalVersion) {
        if (originalVersion == null) return null;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.VERSION_WATERMARK)) {
            return originalVersion;
        }
        if (originalVersion.contains("Tinder X0R")) {
            return originalVersion;
        }
        recordHit(TinderPatchFeature.VERSION_WATERMARK.featureId);
        return originalVersion + " · Tinder X0R";
    }

    // ---- Ads & Upsells ----

    public static boolean filterShowAdsFlag(boolean originalShouldShowAds) {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_SWIPE_ADS)) {
            if (originalShouldShowAds) {
                recordHit(TinderPatchFeature.REMOVE_SWIPE_ADS.featureId);
                TinderSwipeStats.recordAdBlocked();
            }
            return false;
        }
        return originalShouldShowAds;
    }

    public static boolean shouldBlockSwipeAds() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_SWIPE_ADS)) {
            recordHit(TinderPatchFeature.REMOVE_SWIPE_ADS.featureId);
            TinderSwipeStats.recordAdBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockSponsoredMessages() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_SPONSORED_MESSAGES)) {
            recordHit(TinderPatchFeature.REMOVE_SPONSORED_MESSAGES.featureId);
            TinderSwipeStats.recordAdBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockOfferPill() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_OFFER_PILL)) {
            recordHit(TinderPatchFeature.REMOVE_OFFER_PILL.featureId);
            TinderSwipeStats.recordUpsellBlocked();
            return true;
        }
        return false;
    }

    public static boolean isPlanBannerRemovalActive() {
        return TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_PLAN_BANNERS);
    }

    public static void recordPlanBannerBlocked() {
        recordHit(TinderPatchFeature.REMOVE_PLAN_BANNERS.featureId);
        TinderSwipeStats.recordUpsellBlocked();
    }

    public static boolean shouldBlockPlanBanners() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_PLAN_BANNERS)) {
            recordPlanBannerBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockUpsellDialogs() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.REMOVE_UPSELL_DIALOGS)) {
            recordHit(TinderPatchFeature.REMOVE_UPSELL_DIALOGS.featureId);
            TinderSwipeStats.recordUpsellBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockLikesYouUpsell() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_LIKES_YOU_UPSELL)) {
            recordHit(TinderPatchFeature.DISABLE_LIKES_YOU_UPSELL.featureId);
            TinderSwipeStats.recordUpsellBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockRewardedVideo() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_REWARDED_VIDEO_SHEETS)) {
            recordHit(TinderPatchFeature.DISABLE_REWARDED_VIDEO_SHEETS.featureId);
            TinderSwipeStats.recordAdBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockPaywallFlow() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_PAYWALL_FLOW)) {
            recordHit(TinderPatchFeature.DISABLE_PAYWALL_FLOW.featureId);
            TinderSwipeStats.recordUpsellBlocked();
            return true;
        }
        return false;
    }

    public static boolean shouldBlockDynamicPaywall() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_DYNAMIC_PAYWALL)) {
            recordHit(TinderPatchFeature.DISABLE_DYNAMIC_PAYWALL.featureId);
            TinderSwipeStats.recordUpsellBlocked();
            return true;
        }
        return false;
    }

    /**
     * Suppresses automatic CMP consent nags (isFromSettings == false) while preserving manual Privacy Preferences opening.
     */
    public static boolean shouldBlockConsentPrompt(boolean isFromSettings) {
        if (isFromSettings) {
            return false;
        }
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_CONSENT_PROMPT)) {
            recordHit(TinderPatchFeature.DISABLE_CONSENT_PROMPT.featureId);
            return true;
        }
        return false;
    }

    // ---- Privacy & Stealth ----

    public static boolean shouldBlockScreenshotDetection() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_SCREENSHOT_DETECTION)) {
            recordHit(TinderPatchFeature.BLOCK_SCREENSHOT_DETECTION.featureId);
            return true;
        }
        return false;
    }

    public static boolean shouldBlockTypingIndicator() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.GHOST_TYPING_INDICATOR)) {
            recordHit(TinderPatchFeature.GHOST_TYPING_INDICATOR.featureId);
            return true;
        }
        return false;
    }

    public static boolean shouldBlockTrackers() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.BLOCK_TRACKERS)) {
            recordHit(TinderPatchFeature.BLOCK_TRACKERS.featureId);
            return true;
        }
        return false;
    }

    // ---- Interface & System ----

    public static boolean shouldFixWebViewPreconnect() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.FIX_WEBVIEW_PRECONNECT)) {
            recordHit(TinderPatchFeature.FIX_WEBVIEW_PRECONNECT.featureId);
            return true;
        }
        return false;
    }

    public static boolean shouldBlockHaptics() {
        if (TinderSettings.isFeatureActive(TinderPatchFeature.DISABLE_HAPTICS)) {
            recordHit(TinderPatchFeature.DISABLE_HAPTICS.featureId);
            return true;
        }
        return false;
    }
}
