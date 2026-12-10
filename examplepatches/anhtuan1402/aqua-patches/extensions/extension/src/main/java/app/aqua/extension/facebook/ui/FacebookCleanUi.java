package app.aqua.extension.facebook.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Locale;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;

/**
 * Clean UI controller for Facebook:
 * - Hides Meta AI plugins, search pills, and floating AI buttons
 * - Hides unwanted navigation bar tabs (Reels, Video, Marketplace, Friends, Dating)
 * - Blocks in-app update prompts / Play Store upgrade redirects.
 */
@SuppressWarnings("unused")
public final class FacebookCleanUi {
    private static final String TAG = "AquaFbCleanUi";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private FacebookCleanUi() { }

    public static boolean shouldHideMetaAi() {
        return FacebookPrefs.bool(FacebookPrefs.HIDE_META_AI, FacebookPrefs.DEFAULT_HIDE_META_AI);
    }

    public static boolean shouldBlockUpdatePrompts() {
        return FacebookPrefs.bool(
            FacebookPrefs.DISABLE_UPDATE_PROMPTS,
            FacebookPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS
        );
    }

    /** Hooked at the start of FbFragmentActivity.startActivity(Intent) to block self-update redirects. */
    public static boolean shouldBlockActivityIntent(Intent intent) {
        if (intent == null || !shouldBlockUpdatePrompts()) return false;
        try {
            if (intent.getComponent() != null) {
                String cls = intent.getComponent().getClassName();
                if (cls.contains("AppUpdate") || cls.contains("SelfUpdate") || cls.contains("ForceUpgrade")) {
                    return true;
                }
            }
            Uri data = intent.getData();
            if (data != null) {
                String s = data.toString().toLowerCase(Locale.US);
                if ((s.startsWith("market://") || s.contains("play.google.com/store/apps/details"))
                    && s.contains("com.facebook.katana")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // Non-fatal.
        }
        return false;
    }

    /** Hooked in TabBarContainerLayout.onLayout(...) to hide selected tabs and bind Menu long-press. */
    public static void onTabBarLayout(ViewGroup tabBar) {
        if (tabBar == null) return;
        try {
            boolean hideReels = FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.HIDE_TAB_REELS, FacebookPrefs.DEFAULT_HIDE_TAB_REELS
            ) || FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.FOCUS_MODE, FacebookPrefs.DEFAULT_FOCUS_MODE
            );
            boolean hideVideo = FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.HIDE_TAB_VIDEO, FacebookPrefs.DEFAULT_HIDE_TAB_VIDEO
            );
            boolean hideMarketplace = FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.HIDE_TAB_MARKETPLACE, FacebookPrefs.DEFAULT_HIDE_TAB_MARKETPLACE
            );
            boolean hideFriends = FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.HIDE_TAB_FRIENDS, FacebookPrefs.DEFAULT_HIDE_TAB_FRIENDS
            );
            boolean hideDating = FacebookPrefs.bool(
                tabBar.getContext(), FacebookPrefs.HIDE_TAB_DATING, FacebookPrefs.DEFAULT_HIDE_TAB_DATING
            );

            int count = tabBar.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = tabBar.getChildAt(i);
                if (child == null) continue;
                String desc = collectLabel(child).toLowerCase(Locale.ROOT);

                if (!desc.isEmpty()) {
                    boolean shouldHide =
                        (hideReels && (desc.contains("reels") || desc.contains("thước phim")))
                        || (hideVideo && (desc.contains("video") || desc.contains("watch")))
                        || (hideMarketplace && desc.contains("marketplace"))
                        || (hideFriends && (desc.contains("friends") || desc.contains("bạn bè")))
                        || (hideDating && (desc.contains("dating") || desc.contains("hẹn hò")));

                    int desired = shouldHide ? View.GONE : View.VISIBLE;
                    if (child.getVisibility() != desired) {
                        child.setVisibility(desired);
                    }
                }
            }
        } catch (Throwable failure) {
            Log.d(TAG, "Tab bar clean skipped", failure);
        }
    }

    /** Sweeps the active window for Meta AI buttons / pills and triggers tab bar refresh. */
    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        MAIN.postDelayed(() -> sweepActivity(activity), 260L);
    }

    /** Called live when the user flips a Clean UI / Tab switch in Aqua Settings. */
    public static void refresh(Activity activity) {
        Activity target = activity != null ? activity : FacebookEnv.currentActivity();
        if (target != null) {
            MAIN.post(() -> sweepActivity(target));
        }
    }

    private static void sweepActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;

        boolean hideMetaAi = FacebookPrefs.bool(
            activity,
            FacebookPrefs.HIDE_META_AI,
            FacebookPrefs.DEFAULT_HIDE_META_AI
        );
        sweepTree((ViewGroup) decor, hideMetaAi, 0);
    }

    private static void sweepTree(ViewGroup group, boolean hideMetaAi, int depth) {
        if (depth > 14) return;
        if (group.getClass().getName().endsWith("TabBarContainerLayout")) {
            onTabBarLayout(group);
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            if (hideMetaAi) {
                CharSequence desc = child.getContentDescription();
                String text = child instanceof TextView && ((TextView) child).getText() != null
                    ? ((TextView) child).getText().toString()
                    : "";
                String combined = ((desc != null ? desc.toString() : "") + " " + text)
                    .trim()
                    .toLowerCase(Locale.ROOT);
                if (!combined.isEmpty()
                    && (combined.contains("meta ai")
                        || combined.contains("ask meta ai")
                        || combined.contains("hỏi meta ai")
                        || combined.contains("ai studio"))) {
                    if (child.getVisibility() != View.GONE) {
                        child.setVisibility(View.GONE);
                    }
                    continue;
                }
            }
            if (child instanceof ViewGroup) {
                sweepTree((ViewGroup) child, hideMetaAi, depth + 1);
            }
        }
    }

    private static String collectLabel(View view) {
        StringBuilder sb = new StringBuilder();
        if (view.getContentDescription() != null) {
            sb.append(view.getContentDescription()).append(' ');
        }
        if (view instanceof TextView && ((TextView) view).getText() != null) {
            sb.append(((TextView) view).getText()).append(' ');
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c != null && c.getContentDescription() != null) {
                    sb.append(c.getContentDescription()).append(' ');
                }
                if (c instanceof TextView && ((TextView) c).getText() != null) {
                    sb.append(((TextView) c).getText()).append(' ');
                }
            }
        }
        return sb.toString().trim();
    }
}
