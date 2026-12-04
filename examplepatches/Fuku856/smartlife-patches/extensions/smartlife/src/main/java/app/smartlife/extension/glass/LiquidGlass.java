/*
 * Liquid glass navigation bar for SmartLife.
 *
 * Adapted from the "Liquid Glass bottom bar" patch of nich87-patches
 * (https://github.com/Nich87/nich87-patches, GPLv3). The Apple Music mini-player parts are
 * not ported; the tab bar is a TabWidget instead of a BottomNavigationView, and the backdrop
 * comes from GlassBackdropLayout instead of Apple Music's BlurTarget.
 */
package app.smartlife.extension.glass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TabWidget;

import app.smartlife.extension.SmartLifeSettings;

public final class LiquidGlass {
    static final String TAG = "SmartLifeLiquidGlass";
    /** Fallback ink when no tab label color can be read (SmartLife's brand blue). */
    static final int ACTIVE_LIGHT = 0xff207cff;
    static final int ACTIVE_DARK = 0xff4a95ff;

    private LiquidGlass() {}

    static int bottomMarginDp() {
        try {
            return SmartLifeSettings.liquidGlassBottomMarginDp();
        } catch (Throwable t) {
            return 8;
        }
    }

    static int sideMarginDp() {
        try {
            return SmartLifeSettings.liquidGlassSideMarginDp();
        } catch (Throwable t) {
            return 16;
        }
    }

    static boolean refraction() {
        try {
            return SmartLifeSettings.liquidGlassRefraction();
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean labels() {
        try {
            return SmartLifeSettings.liquidGlassLabels();
        } catch (Throwable t) {
            return true;
        }
    }

    static boolean enabled() {
        try {
            return SmartLifeSettings.liquidGlassNavigation();
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Whether animations are on (the developer option "Animator duration scale" is not off).
     * ValueAnimator.areAnimatorsEnabled() only exists on Android 8.0 (API 26) and newer; the
     * extension runs on 7.0, so older versions read the setting it is based on.
     */
    static boolean animatorsEnabled(Context context) {
        if (Build.VERSION.SDK_INT >= 26) return ValueAnimator.areAnimatorsEnabled();
        try {
            return Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f;
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Called by GlassBackdropLayout (the tab content container) once it is attached. Finds the
     * sibling TabWidget and turns it into a floating glass capsule.
     */
    static void install(GlassBackdropLayout content) {
        content.post(() -> {
            try {
                installWhenReady(content);
            } catch (Throwable t) {
                Log.e(TAG, "Liquid glass install failed", t);
            }
        });
    }

    private static void installWhenReady(GlassBackdropLayout content) {
        // Installed once per content view: it is installed again on every attach, and the
        // background alone is no guard (INavBar.c() may have replaced it while detached).
        if (content.controller != null || !(content.getParent() instanceof ViewGroup)) return;
        ViewGroup host = (ViewGroup) content.getParent();
        View tabs = host.findViewById(android.R.id.tabs);
        if (!(tabs instanceof TabWidget)) {
            Log.w(TAG, "No TabWidget next to the tab content; glass not installed");
            return;
        }
        TabWidget navigation = (TabWidget) tabs;
        if (navigation.getBackground() instanceof GlassDrawable) return;  // Another content view.

        Backdrop backdrop = backdrop(content, navigation);
        GlassController controller = new GlassController(navigation, content, find(host, "tab_divider"), backdrop);
        content.controller = controller;
        for (ViewParent parent = navigation.getParent();
                parent instanceof ViewGroup;
                parent = parent.getParent()) {
            ((ViewGroup) parent).setClipChildren(false);
            ((ViewGroup) parent).setClipToPadding(false);
            if (parent == host) break;
        }
        controller.layout.apply();
        navigation.setBackground(controller.material);
        navigation.addOnAttachStateChangeListener(controller);
        if (navigation.isAttachedToWindow()) controller.attach();
        Log.i(TAG, backdrop == null ? "Installed glass material without refraction"
                : "Installed live AGSL glass");
    }

    static Backdrop backdrop(GlassBackdropLayout target, View surface) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                RenderNode source = target.backdropNode();
                // Null when the refraction switch is off.
                return source == null ? null : new GlassBackdrop(source, target, surface);
            } catch (RuntimeException exception) {
                Log.w(TAG, "Refractive backdrop unavailable", exception);
            }
        }
        return null;
    }

    /**
     * Called by the patch at the start of HomeThemeService.applyTheme: true to keep the home
     * theme engine off a view the glass bar manages. The engine re-applies its properties on
     * every pre-draw, so the bar height, background and the tab content's bottom margin would
     * be put back each frame. Only views of the patched tab layout are skipped, and only while
     * liquid glass is on.
     */
    @SuppressWarnings("unused")
    public static boolean skipTheme(View view, String name) {
        try {
            if (view == null || name == null || !enabled()) return false;
            switch (name) {
                case "home_tab_content":
                    return view instanceof GlassBackdropLayout;
                case "home_tab_bar":
                case "home_tab_divider":
                    return nextToBackdrop(view);
                default:
                    return false;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean nextToBackdrop(View view) {
        if (!(view.getParent() instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) view.getParent();
        for (int i = 0; i < parent.getChildCount(); i++) {
            if (parent.getChildAt(i) instanceof GlassBackdropLayout) return true;
        }
        return false;
    }

    private static boolean layoutStopReported;

    /**
     * Tells the user once per process that the bar paused adapting its layout, with what kept
     * changing, so a fight with the app's own layout can be reported.
     */
    static void reportLayoutStopped(Context context, String what) {
        if (layoutStopReported) return;
        layoutStopReported = true;
        try {
            boolean japanese = "ja".equals(java.util.Locale.getDefault().getLanguage());
            String message = (japanese
                    ? "Liquid Glass: アプリと位置調整が競合したため一時停止しました（"
                    : "Liquid glass: paused adjusting the layout after a conflict with the app (")
                    + what + (japanese ? "）" : ")");
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }

    static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    interface Backdrop {
        boolean draw(Canvas canvas, RectF bounds, float cornerRadius, boolean dark, float parallax,
                     float engagement, int opacity);
        void drawLens(Canvas canvas, RectF bounds, boolean dark, float press, ViewGroup menu,
                      int activeColor, Paint composite);
        void release();
    }
}
