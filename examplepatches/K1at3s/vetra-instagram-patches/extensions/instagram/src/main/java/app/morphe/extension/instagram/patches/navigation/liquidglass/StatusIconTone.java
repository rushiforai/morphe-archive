package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;

/**
 * As on iOS, the status bar's icons turn white over dark content and black over light content.
 * Used where the feed runs behind the status bar in light theme, under only a faint tint.
 * <p>
 * Each frame: {@link #follow} while that is so, then {@link #endFrame}. A frame without the
 * former puts back the icons Instagram had.
 */
final class StatusIconTone {
    private static final long SETTLED_MS = 200;

    /** The page last followed: the window's decor view has no activity to take a window from. */
    private View page;
    private BackdropSampler sampler;
    private final int[] location = new int[2];
    private final Rect strip = new Rect();
    private int sampleHeight;
    private final Runnable sampleSettled = this::sample;
    private boolean wanted, active, following;
    /** Whether Instagram had dark icons before we took them over, and what we show now. */
    private boolean hostDark, shownDark;

    /** @param inset the status bar's height */
    void follow(View page, int inset) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        wanted = true;
        following = true;
        if (this.page != page) {
            if (this.page != null) this.page.removeCallbacks(sampleSettled);
            this.page = page;
            sampler = new BackdropSampler(page, this::onLuminance);
        }
        // The lower half of the clock's row down to the status bar's edge, in the page's terms.
        page.getLocationInWindow(location);
        int bottom = inset * 3 / 4 - location[1];
        strip.set(-location[0], bottom, -location[0] + page.getWidth(), bottom);
        sampleHeight = inset / 2;
        sampler.maybeSample(strip, sampleHeight);
        // And once more when scrolling has stopped: no frame follows to ask again.
        page.removeCallbacks(sampleSettled);
        page.postDelayed(sampleSettled, SETTLED_MS);
    }

    void endFrame() {
        if (!wanted && following) {
            following = false;
            page.removeCallbacks(sampleSettled);
            if (active) {
                active = false;
                apply(hostDark);
            }
        }
        wanted = false;
    }

    private void sample() {
        if (following) sampler.sampleNow(strip, sampleHeight);
    }

    private void onLuminance(float luminance) {
        WindowInsetsController controller = controller();
        // A sample that arrives after we let go changes nothing.
        if (!following || controller == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        if (!active) {
            hostDark = (controller.getSystemBarsAppearance()
                    & WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0;
            shownDark = hostDark;
            active = true;
        }
        boolean dark = darkIcons(luminance, shownDark);
        if (dark != shownDark) apply(dark);
    }

    /** Black icons over light content; the gap between the thresholds stops flicker. */
    static boolean darkIcons(float luminance, boolean current) {
        if (luminance > 0.55f) return true;
        if (luminance < 0.45f) return false;
        return current;
    }

    private void apply(boolean dark) {
        shownDark = dark;
        WindowInsetsController controller = controller();
        if (controller == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        controller.setSystemBarsAppearance(dark ? WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS : 0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
    }

    private WindowInsetsController controller() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        Window window = page == null ? null : BackdropSampler.windowOf(page.getContext());
        return window == null ? null : window.getInsetsController();
    }
}
