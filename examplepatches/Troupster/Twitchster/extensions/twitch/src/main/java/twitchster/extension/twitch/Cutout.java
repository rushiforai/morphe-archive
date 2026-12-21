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

    private static final class Listener implements View.OnApplyWindowInsetsListener {
        @Override
        public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
            WindowInsets result = insets;
            try {
                // Only the strips at the sides go, so portrait, where the cutout is at the top, is as before.
                // The window's own shape is not asked: right after a rotation it is still the old one.
                Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                if (Settings.on(Settings.FULL_WIDTH) && (cutout.left != 0 || cutout.right != 0)) {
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
