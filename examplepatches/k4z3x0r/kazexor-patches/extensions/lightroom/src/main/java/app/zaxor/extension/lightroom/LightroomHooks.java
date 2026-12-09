// extensions/lightroom/src/main/java/app/zaxor/extension/lightroom/LightroomHooks.java
package app.zaxor.extension.lightroom;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class LightroomHooks {
    private LightroomHooks() {}

    public static boolean isDisableAdsActive() {
        return LightroomSettings.isFeatureActive(LightroomPatchFeature.DISABLE_ADS_MEDIATION);
    }

    public static boolean isDisableTelemetryActive() {
        return LightroomSettings.isFeatureActive(LightroomPatchFeature.DISABLE_TELEMETRY);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return LightroomSettings.isFeatureActive(LightroomPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    public static boolean isDisableAdobeAnalyticsActive() {
        return LightroomSettings.isFeatureActive(LightroomPatchFeature.DISABLE_ADOBE_ANALYTICS);
    }

    private static final String[] PROMO_KEYWORDS = new String[]{"discover more", "try premium", "free trial", "upgrade now"};

    public static boolean isCleanPromoClutterActive() {
        return LightroomSettings.isFeatureActive(LightroomPatchFeature.CLEAN_PROMO_CLUTTER);
    }

    public static boolean isPromoBannerText(String text) {
        if (text == null || text.isEmpty() || !isCleanPromoClutterActive()) return false;
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        for (String kw : PROMO_KEYWORDS) {
            if (lower.contains(kw)) return true;
        }
        return false;
    }

    public static void filterPromoBanners(View root) {
        if (root == null || !isCleanPromoClutterActive()) return;
        try {
            walkPromoTree(root, 0);
        } catch (Throwable ignored) {}
    }

    private static void walkPromoTree(View view, int depth) {
        if (view == null || depth > 14) return;
        if (view instanceof TextView) {
            CharSequence cs = ((TextView) view).getText();
            if (cs != null && cs.length() <= 64 && isPromoBannerText(cs.toString())) {
                View parent = (view.getParent() instanceof View) ? (View) view.getParent() : view;
                if (parent.getHeight() > 0 && parent.getHeight() < 320) {
                    parent.setVisibility(View.GONE);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) walkPromoTree(vg.getChildAt(i), depth + 1);
        }
    }
}
