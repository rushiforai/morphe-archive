package app.template.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Theme fixes for Zalo's overlay mini chat (chat heads). Its view context has a mixed theme: Zalo's
 * own attributes (themeId, TextColor1) are light, but the Z-design tokens declared by
 * {@code BaseThemeDefault.Dark} / {@code BaseThemeDefault.Light} (such as {@code layer_container_selected})
 * resolve to the Dark values, so light-mode views drawn from them come out dark.
 */
public final class MiniChatTheme {
    private MiniChatTheme() { }

    private static final String TAG = "MiniChatTheme";

    // Resolved once; 0 = not available in this build.
    private static boolean resolved;
    private static int lightStyle;
    private static int bannerDrawable;
    private static int fillAttr;

    private static void resolve(Context context) {
        if (resolved) return;
        Resources resources = context.getResources();
        String pkg = context.getPackageName();
        int style = resources.getIdentifier("BaseThemeDefault.Light", "style", pkg);
        if (style == 0) style = resources.getIdentifier("BaseThemeDefault_Light", "style", pkg);
        lightStyle = style;
        bannerDrawable = resources.getIdentifier("bg_group_topic_banner", "drawable", pkg);
        fillAttr = resources.getIdentifier("layer_container_selected", "attr", pkg);
        resolved = true;
    }

    /**
     * Re-resolves the pinned-message banner background against the Light theme when the context's own
     * theme resolves its fill differently (only in the mini chat; the normal chat is left untouched).
     */
    public static void pinBanner(View banner) {
        try {
            Context context = banner.getContext();
            if (ZaloUi.isDarkMode(context)) return;
            resolve(context);
            int style = lightStyle;
            int drawable = bannerDrawable;
            int attr = fillAttr;
            if (style == 0 || drawable == 0 || attr == 0) return;
            ContextThemeWrapper light = new ContextThemeWrapper(context, style);
            TypedValue current = new TypedValue();
            TypedValue expected = new TypedValue();
            boolean hasCurrent = context.getTheme().resolveAttribute(attr, current, true);
            boolean hasExpected = light.getTheme().resolveAttribute(attr, expected, true);
            if (!hasExpected) return;
            if (hasCurrent && current.type == expected.type && current.data == expected.data
                    && current.resourceId == expected.resourceId) return;
            banner.setBackground(light.getDrawable(drawable));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "pinned banner theme fix failed", failure);
        }
    }

    /**
     * Runs after each {@code setTheme} of Zalo's light/dark switch. The mini chat draws with the application's
     * theme, which lives as long as the process, and Zalo applies each new style on top of the previous ones.
     * Android's per-theme cache does not tell "light, dark" from "dark, light" there, so after switching back it
     * returned drawables and color lists of the other mode. A theme built from only the new style has a clean key.
     */
    public static void onThemeSet(Context context, int style) {
        // Activities start from their own manifest theme.
        if (context instanceof Activity) return;
        try {
            Resources.Theme fresh = context.getResources().newTheme();
            fresh.applyStyle(android.R.style.Theme_DeviceDefault_Light_DarkActionBar, true);
            fresh.applyStyle(style, true);
            context.getTheme().setTo(fresh);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "theme reset failed", failure);
        }
    }
}
