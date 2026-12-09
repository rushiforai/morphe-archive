// extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatHooks.java
package app.zaxor.extension.snapchat;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class SnapchatHooks {
    private SnapchatHooks() {}

    public static boolean isDisableAdsActive() {
        return SnapchatSettings.isFeatureActive(SnapchatPatchFeature.DISABLE_ADS_BLIZZARD);
    }

    public static boolean filterAdEnabledBool(boolean orig) {
        return isDisableAdsActive() ? false : orig;
    }

    public static boolean isDisableLocationActive() {
        return SnapchatSettings.isFeatureActive(SnapchatPatchFeature.DISABLE_LOCATION);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return SnapchatSettings.isFeatureActive(SnapchatPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    public static boolean isHideMyAiOrTeamSnapActive() {
        return SnapchatSettings.isFeatureActive(SnapchatPatchFeature.HIDE_MY_AI_TEAM_SNAP);
    }

    public static boolean shouldHideChatLabel(String label) {
        if (label == null || !isHideMyAiOrTeamSnapActive()) return false;
        String clean = label.trim();
        return "My AI".equalsIgnoreCase(clean) || "Team Snapchat".equalsIgnoreCase(clean);
    }

    public static void filterChatHierarchy(View root) {
        if (root == null || !isHideMyAiOrTeamSnapActive()) return;
        try {
            scanViews(root, 0);
        } catch (Throwable ignored) {}
    }

    private static void scanViews(View v, int depth) {
        if (v == null || depth > 14) return;
        if (v instanceof TextView) {
            CharSequence txt = ((TextView) v).getText();
            if (txt != null && shouldHideChatLabel(txt.toString())) {
                View row = v;
                for (int i = 0; i < 4 && row.getParent() instanceof ViewGroup; i++) {
                    ViewGroup p = (ViewGroup) row.getParent();
                    if (p.getClass().getName().contains("RecyclerView")) {
                        row.setVisibility(View.GONE);
                        ViewGroup.LayoutParams lp = row.getLayoutParams();
                        if (lp != null) { lp.height = 0; row.setLayoutParams(lp); }
                        return;
                    }
                    row = p;
                }
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int n = Math.min(vg.getChildCount(), 40);
            for (int i = 0; i < n; i++) scanViews(vg.getChildAt(i), depth + 1);
        }
    }
}
