package twitchster.extension.twitch;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;

/**
 * Lets the landscape player use the strip beside the camera cutout. Twitch's window already
 * reaches under the cutout; its layout then moves the player and chat inward by the cutout's
 * inset. A listener on the activity's content view removes that inset in landscape before
 * Twitch's views see it. System bar insets, and everything in portrait, are left as they are.
 *
 * Derived from ReTwitch's DisplayCutoutHook (GPLv3, see NOTICE). Android 11 and newer.
 */
final class Cutout {
    private static final int TAG_KEY = 0x7e715c07;

    private Cutout() {
    }

    static void apply(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        Window window = activity.getWindow();
        View content = window != null ? window.findViewById(android.R.id.content) : null;
        // Older Twitch (PurpleTV) pads the window root itself for the cutout, above the content.
        int root = Tweaks.id(activity, "action_bar_root");
        View above = root != 0 && window != null ? window.findViewById(root) : null;
        if (above != null) content = above;
        if (content == null || content.getTag(TAG_KEY) != null) return;
        // Twitch already asks for this; only a window left on the default is raised.
        WindowManager.LayoutParams params = window.getAttributes();
        if (params != null && params.layoutInDisplayCutoutMode
                == WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT) {
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            window.setAttributes(params);
        }
        content.setOnApplyWindowInsetsListener(new Listener());
        content.setTag(TAG_KEY, Boolean.TRUE);
        content.requestApplyInsets();
    }

    private static final int HIDDEN_KEY = 0x7e715c08;
    static volatile String state = "never ran";
    /** Whether the stream player fills the landscape screen, so it may use the strip beside the camera. */
    static volatile boolean playerFilling;
    private static int hides;
    private static final int WATCH_KEY = 0x7e715c0d;

    /**
     * While the bars should be hidden, a check every half second hides them again: showing the
     * bars does not always lay the window out again, so the layout pass alone can miss it.
     */
    private static void backgrounds(View decor, boolean hide) {
        for (int id : new int[]{android.R.id.statusBarBackground, android.R.id.navigationBarBackground}) {
            View strip = decor.findViewById(id);
            if (strip == null) continue;
            // The window sets these strips' visibility again by itself, but not their alpha.
            float alpha = hide ? 0f : 1f;
            if (strip.getAlpha() != alpha) strip.setAlpha(alpha);
        }
    }

    private static void watch(Activity activity, View decor) {
        if (decor.getTag(WATCH_KEY) != null) return;
        decor.setTag(WATCH_KEY, Boolean.TRUE);
        decor.postDelayed(new Runnable() {
            @Override
            public void run() {
                decor.setTag(WATCH_KEY, null);
                try {
                    if (activity.isFinishing() || !decor.isAttachedToWindow()) return;
                    // A menu or dialog has the focus: leave the bars alone until it closes, or
                    // hiding them again each half second makes the menu jump.
                    if (!decor.hasWindowFocus()) return;
                    immersive(activity, decor);
                } catch (Throwable ignored) {
                }
            }
        }, 500);
    }
    private static final int MODE_KEY = 0x7e715c0a;
    private static final int FLAG_KEY = 0x7e715c0c;

    /**
     * The landscape player fills the screen without the status and navigation bars, which come
     * back with a swipe from the edge. Current Twitch does this itself; older Twitch (PurpleTV)
     * keeps the status bar. The player counts as filling the screen when it is at least 70%
     * of the window's height, so the mini player and portrait are left alone.
     */
    static void immersive(Activity activity, View decor) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || !Settings.on(Settings.FULL_WIDTH)) return;
        Window window = activity.getWindow();
        if (window == null) return;
        boolean landscape = activity.getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        boolean player = false;
        View view = Tweaks.player(activity, decor);
        if (landscape && view != null && view.isShown() && decor.getHeight() > 0
                && view.getHeight() >= decor.getHeight() * 0.7f) {
            player = true;
        }
        boolean filling = player;
        // Only the player goes under the camera; lists and the home screen keep clear of it.
        if (filling != playerFilling) {
            playerFilling = filling;
            View root = window.findViewById(android.R.id.content);
            int above = Tweaks.id(activity, "action_bar_root");
            View fit = above != 0 ? window.findViewById(above) : null;
            if (fit != null) fit.requestApplyInsets();
            else if (root != null) root.requestApplyInsets();
        }
        // PurpleTV's compact landscape home uses the whole screen as well.
        if (landscape && Tweaks.purpleHome && Settings.on(Settings.HIDE_NAV)) player = true;
        // The window itself must reach into the camera strip in landscape; portrait keeps the app's own setting.
        WindowManager.LayoutParams params = window.getAttributes();
        Object saved = decor.getTag(MODE_KEY);
        // Older Twitch (PurpleTV) does not keep its screens clear of the camera by itself, so there
        // the window reaches into the strip only while the player fills the screen.
        boolean reach = landscape;
        if (reach && params.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS) {
            if (saved == null) decor.setTag(MODE_KEY, params.layoutInDisplayCutoutMode);
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            window.setAttributes(params);
        } else if (!reach && saved != null) {
            decor.setTag(MODE_KEY, null);
            params.layoutInDisplayCutoutMode = (Integer) saved;
            window.setAttributes(params);
        }
        boolean hidden = decor.getTag(HIDDEN_KEY) != null;
        android.view.WindowInsetsController controller = window.getInsetsController();
        if (controller == null) return;
        // The app may show the bars again by itself; while the player fills the screen they go each time.
        WindowInsets now = decor.getRootWindowInsets();
        boolean barShown = now != null && now.isVisible(WindowInsets.Type.statusBars()) && decor.hasWindowFocus();
        if (player && hidden && barShown) hidden = false;
        if (player && !hidden) hides++;
        state = "landscape=" + landscape + " player=" + filling + " (" + (view == null ? "none" : view.getWidth() + "x" + view.getHeight())
                + " of " + decor.getWidth() + "x" + decor.getHeight() + ") wantHidden=" + player + " statusShown=" + barShown
                + " fullscreenFlag=" + ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0)
                + " cutoutMode=" + params.layoutInDisplayCutoutMode + " hides=" + hides
                + " insets=" + (now == null ? "-" : now.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()));
        if (player) watch(activity, decor);
        // The window paints its own strip where the status bar was; with the bar hidden it is a gray line over chat.
        backgrounds(decor, player);
        // Older Twitch (PurpleTV) keeps the status bar with the window's own flags, which the
        // insets controller does not override: the legacy fullscreen flags are set as well.
        int legacy = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (player) {
            if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                decor.setTag(FLAG_KEY, Boolean.TRUE);
            }
            int ui = decor.getSystemUiVisibility();
            if ((ui & legacy) != legacy) decor.setSystemUiVisibility(ui | legacy);
            if (!hidden) {
                controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.systemBars());
                decor.setTag(HIDDEN_KEY, Boolean.TRUE);
            }
        } else if (hidden) {
            decor.setTag(HIDDEN_KEY, null);
            if (decor.getTag(FLAG_KEY) != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                decor.setTag(FLAG_KEY, null);
            }
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~legacy);
            controller.show(WindowInsets.Type.systemBars());
        }
    }

    private static final class Listener implements View.OnApplyWindowInsetsListener {
        @Override
        public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
            WindowInsets result = insets;
            try {
                // Only the strips at the sides go, so portrait, where the cutout is at the top, is as before.
                // The window's own shape is not asked: right after a rotation it is still the old one.
                Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                // Current Twitch's home lays itself out around the camera; older Twitch (PurpleTV) is
                // given the strip only while its player fills the screen.
                boolean older = false;
                if (Settings.on(Settings.FULL_WIDTH) && (!older || playerFilling) && (cutout.left != 0 || cutout.right != 0)) {
                    result = new WindowInsets.Builder(insets)
                            .setInsets(WindowInsets.Type.displayCutout(), Insets.of(0, cutout.top, 0, cutout.bottom))
                            .setDisplayCutout(null)
                            .build();
                }
            } catch (Throwable ignored) {
            }
            return view.onApplyWindowInsets(result);
        }
    }
}
