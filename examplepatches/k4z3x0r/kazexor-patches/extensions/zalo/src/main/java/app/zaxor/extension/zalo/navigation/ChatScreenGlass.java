package app.zaxor.extension.zalo.navigation;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Extends Zaxor's Liquid Glass styling to the Chat screen top header & composer bar and Global
 * Search screens, with an optional Soft Blur ("Blur nhẹ") look. Strictly preserves all native
 * navigation buttons (including Back) and touch targets.
 */
public final class ChatScreenGlass {
    private static final String TAG = "ChatScreenGlass";
    private static final WeakHashMap<View, Integer> STYLED_STATE = new WeakHashMap<>();

    private ChatScreenGlass() { }

    public static boolean isChatScreenGlassEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_SCREEN_GLASS, false)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true);
    }

    public static boolean isSoftBlurEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, false);
    }

    /** Pure translucent surface color helper for unit tests and glass header/composer surfaces. */
    public static int resolveSurfaceColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0xC4161A22 : 0xD912161E;
        }
        return softBlur ? 0xCCF7F9FC : 0xE2FFFFFF;
    }

    /** Pure hairline stroke color helper for unit tests and glass borders. */
    public static int resolveHairlineColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0x2EFFFFFF : 0x20FFFFFF;
        }
        return softBlur ? 0x24000000 : 0x16000000;
    }

    /** Hooked on {@code ChatView.o5} root view return. */
    public static void attachChat(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            root.post(() -> styleChatRoot(root));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachChat failed", failure);
        }
    }

    /** Hooked on {@code SearchGlobalView.o5} & {@code GlobalSearchViewV3.o5} root view return. */
    public static void attachSearch(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            root.post(() -> styleSearchRoot(root));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachSearch failed", failure);
        }
    }

    private static void styleChatRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        Context context = root.getContext();
        boolean dark = ZaloUi.isDarkMode(context, root);
        boolean softBlur = isSoftBlurEnabled(context);

        View actionBar = findViewByClassSuffix(root, "ZdsActionBar");
        if (actionBar != null) {
            applyGlassPillBackground(actionBar, dark, softBlur, false);
        }
        View composer = findViewByClassSuffix(root, "ChatInputBar");
        if (composer != null) {
            applyGlassPillBackground(composer, dark, softBlur, true);
        }
    }

    private static void styleSearchRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        Context context = root.getContext();
        boolean dark = ZaloUi.isDarkMode(context, root);
        boolean softBlur = isSoftBlurEnabled(context);

        View bar = findViewByIdName(root, "search_bar_container");
        if (bar == null) bar = findViewByClassSuffix(root, "ZdsActionBar");
        if (bar != null) {
            applyGlassPillBackground(bar, dark, softBlur, true);
        }
    }

    private static void applyGlassPillBackground(View target, boolean dark, boolean softBlur, boolean rounded) {
        if (target == null) return;
        int styleKey = (dark ? 1 : 0) | (softBlur ? 2 : 0) | (rounded ? 4 : 0);
        Integer prev = STYLED_STATE.get(target);
        if (prev != null && prev == styleKey) return;
        Context context = target.getContext();
        GradientDrawable glass = new GradientDrawable();
        glass.setColor(resolveSurfaceColor(dark, softBlur));
        glass.setStroke(ZaloUi.px(context, 1), resolveHairlineColor(dark, softBlur));
        if (rounded) {
            glass.setCornerRadius(ZaloUi.px(context, 18));
        }
        target.setBackground(glass);
        if (Build.VERSION.SDK_INT >= 21) {
            target.setElevation(ZaloUi.px(context, softBlur ? 6 : 3));
        }
        STYLED_STATE.put(target, styleKey);
    }

    private static View findViewByClassSuffix(View node, String suffix) {
        if (node == null) return null;
        if (node.getClass().getName().endsWith(suffix)) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findViewByClassSuffix(vg.getChildAt(i), suffix);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static View findViewByIdName(View root, String idName) {
        int id = root.getResources().getIdentifier(idName, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
}
