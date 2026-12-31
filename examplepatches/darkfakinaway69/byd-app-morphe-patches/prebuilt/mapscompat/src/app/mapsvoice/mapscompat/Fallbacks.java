package app.mapsvoice.mapscompat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Insets;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.icu.number.FormattedNumber;
import android.icu.number.LocalizedNumberFormatter;
import android.icu.number.NumberFormatterSettings;
import android.icu.util.MeasureUnit;
import android.icu.util.ULocale;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** The Android 10 side of the shims in {@link Api} that needs more than a default value. */
@SuppressWarnings({"deprecation", "NewApi"})
final class Fallbacks {
    private static final String TAG = "MapsCompat";

    private Fallbacks() {}

    // ---- Context ----

    static Display display(Context context) {
        WindowManager windows = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        return windows == null ? null : windows.getDefaultDisplay();
    }

    /** Whether [context] shows UI: an Activity, or a context made for a display or window. */
    static boolean isUiContext(Context context) {
        Context c = context;
        for (int i = 0; i < 20 && c != null; i++) {
            if (c instanceof Activity) return true;
            if (!(c instanceof ContextWrapper)) break;
            Context base = ((ContextWrapper) c).getBaseContext();
            if (base == c) break;
            c = base;
        }
        return false;
    }

    static InstallSourceInfo installSource(PackageManager packages, String packageName) throws PackageManager.NameNotFoundException {
        String installer;
        try {
            installer = packages.getInstallerPackageName(packageName);
        } catch (IllegalArgumentException missing) {
            throw new PackageManager.NameNotFoundException(packageName);
        }
        return new InstallSourceInfo(installer);
    }

    static void pushShortcut(ShortcutManager shortcuts, ShortcutInfo shortcut) {
        try {
            if (!shortcuts.addDynamicShortcuts(Collections.singletonList(shortcut))) {
                shortcuts.updateShortcuts(Collections.singletonList(shortcut));
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "pushDynamicShortcut", error);
        }
    }

    // ---- Graphics ----

    /** Outline.setPath: Android 10 only takes convex paths; anything else gets the path's bounds. */
    static void setPath(Outline outline, Path path) {
        try {
            outline.setConvexPath(path);
        } catch (IllegalArgumentException notConvex) {
            RectF bounds = new RectF();
            path.computeBounds(bounds, true);
            outline.setRect(Math.round(bounds.left), Math.round(bounds.top), Math.round(bounds.right), Math.round(bounds.bottom));
        }
    }

    // ---- Window and insets ----

    /** WindowInsets.Type's bits. */
    private static final int STATUS = 1, NAVIGATION = 2, CAPTION = 4, KEYBOARD = 8, GESTURES = 16, FIXED_GESTURES = 32,
            TAPS = 64, CUTOUT = 128;

    /**
     * WindowInsets.getInsets(types), and with [hiddenToo] getInsetsIgnoringVisibility(types).
     * <p>
     * Android 10 has one set of insets for all that covers the window now, and a stable one: the bars, hidden or not. So
     * the top is the status bar, and the sides are the navigation bar. At the bottom, the stable part is the navigation bar
     * and anything above that the keyboard. Insets that Maps' views build themselves can come without stable ones:
     * then all of the bottom counts as the navigation bar, or Maps would put its screen under the head unit's bottom bar.
     * How large a hidden keyboard would be isn't known.
     */
    static Insets insets(WindowInsets window, int types, boolean hiddenToo) {
        Insets now = window.getSystemWindowInsets();
        boolean stableKnown = window.hasStableInsets();
        Insets stable = stableKnown ? window.getStableInsets() : now;
        int left = 0, top = 0, right = 0, bottom = 0;
        if ((types & STATUS) != 0) top = hiddenToo ? Math.max(now.top, stable.top) : now.top;
        if ((types & NAVIGATION) != 0) {
            left = hiddenToo ? stable.left : now.left;
            right = hiddenToo ? stable.right : now.right;
            bottom = hiddenToo ? stable.bottom : Math.min(now.bottom, stable.bottom);
        }
        if ((types & KEYBOARD) != 0 && stableKnown && !hiddenToo) bottom = Math.max(bottom, now.bottom - stable.bottom);

        Insets all = Insets.max(Insets.NONE, Insets.of(left, top, right, bottom));
        if ((types & GESTURES) != 0) all = Insets.max(all, window.getSystemGestureInsets());
        if ((types & FIXED_GESTURES) != 0) all = Insets.max(all, window.getMandatorySystemGestureInsets());
        if ((types & TAPS) != 0) all = Insets.max(all, window.getTappableElementInsets());
        DisplayCutout cutout = (types & CUTOUT) != 0 ? window.getDisplayCutout() : null;
        if (cutout == null) return all;
        return Insets.max(all, Insets.of(cutout.getSafeInsetLeft(), cutout.getSafeInsetTop(), cutout.getSafeInsetRight(),
                cutout.getSafeInsetBottom()));
    }

    /**
     * WindowInsets.isVisible(types): whether all of them take up room now. The areas for gestures and taps are always
     * there; Android 10 has no caption bar.
     */
    static boolean isVisible(WindowInsets window, int types) {
        for (int bar : new int[]{STATUS, NAVIGATION, CAPTION, KEYBOARD, CUTOUT}) {
            if ((types & bar) != 0 && Insets.NONE.equals(insets(window, bar, false))) return false;
        }
        return true;
    }

    /** WindowInsets.CONSUMED: nothing left for anyone. */
    static WindowInsets consumedInsets() {
        WindowInsets empty = new WindowInsets.Builder().build();
        return empty.consumeSystemWindowInsets().consumeStableInsets().consumeDisplayCutout();
    }

    /**
     * Window.setDecorFitsSystemWindows on Android 10: the matching system UI flags, as AndroidX's WindowCompat sets.
     * Maps then draws under the bars and keeps its buttons and cards clear of them by their insets (see {@link #insets}).
     */
    static void setDecorFitsSystemWindows(Window window, boolean fits) {
        View decor = window.getDecorView();
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        int visibility = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(fits ? visibility & ~flags : visibility | flags);
    }

    /** WindowManager.getCurrentWindowMetrics on Android 10: the whole display (Maps runs full screen on a head unit). */
    static WindowMetrics windowMetrics(WindowManager windows) {
        Point size = new Point();
        windows.getDefaultDisplay().getRealSize(size);
        return new WindowMetrics(new Rect(0, 0, size.x, size.y), new WindowInsets.Builder().build());
    }

    // ---- Network ----

    private static final int MAX_CAPABILITY = 40, MAX_TRANSPORT = 10;

    static int[] capabilities(NetworkRequest request) {
        List<Integer> found = new ArrayList<>();
        for (int c = 0; c <= MAX_CAPABILITY; c++) {
            try {
                if (request.hasCapability(c)) found.add(c);
            } catch (RuntimeException ignored) {
                // Unknown capability on this version.
            }
        }
        return toArray(found);
    }

    static int[] transportTypes(NetworkRequest request) {
        List<Integer> found = new ArrayList<>();
        for (int t = 0; t <= MAX_TRANSPORT; t++) {
            try {
                if (request.hasTransport(t)) found.add(t);
            } catch (RuntimeException ignored) {
                // Unknown transport on this version.
            }
        }
        return toArray(found);
    }

    /** NetworkRequest.canBeSatisfiedBy: every requested capability, and one of the requested transports if any. */
    static boolean canBeSatisfiedBy(NetworkRequest request, NetworkCapabilities network) {
        if (network == null) return false;
        for (int c : capabilities(request)) {
            if (!network.hasCapability(c)) return false;
        }
        int[] transports = transportTypes(request);
        if (transports.length == 0) return true;
        for (int t : transports) {
            if (network.hasTransport(t)) return true;
        }
        return false;
    }

    private static int[] toArray(List<Integer> values) {
        int[] out = new int[values.size()];
        for (int i = 0; i < out.length; i++) out[i] = values.get(i);
        return out;
    }

    // ---- Percent formatting (android.icu.number, hidden on Android 10) ----

    /**
     * Maps formats a percentage as NumberFormatter.withLocale(locale).unit(PERCENT).format(value).toString() and reads
     * nothing else of these objects. On Android 10 each step returns null and keeps what it was given on this thread,
     * and the last one returns the text, formatted with java.text.
     */
    static final class Percent {
        static final MeasureUnit UNIT = percentUnit();

        private static final ThreadLocal<Locale> LOCALE = new ThreadLocal<>();
        private static final ThreadLocal<Boolean> IS_PERCENT = new ThreadLocal<>();
        private static final ThreadLocal<String> TEXT = new ThreadLocal<>();

        private static MeasureUnit percentUnit() {
            try {
                return (MeasureUnit) MeasureUnit.class.getField("PERCENT").get(null);
            } catch (Throwable hidden) {
                return null;
            }
        }

        static LocalizedNumberFormatter withLocale(ULocale locale) {
            LOCALE.set(locale == null ? Locale.getDefault() : locale.toLocale());
            IS_PERCENT.set(false);
            return null;
        }

        static NumberFormatterSettings<?> unit(LocalizedNumberFormatter formatter, MeasureUnit unit) {
            IS_PERCENT.set(unit == null || unit == UNIT || "percent".equals(unit.getSubtype()));
            return null;
        }

        static FormattedNumber format(LocalizedNumberFormatter formatter, double value) {
            Locale locale = LOCALE.get() == null ? Locale.getDefault() : LOCALE.get();
            if (Boolean.TRUE.equals(IS_PERCENT.get())) {
                NumberFormat percent = NumberFormat.getPercentInstance(locale);
                percent.setMaximumFractionDigits(0);
                TEXT.set(percent.format(value / 100d));
            } else {
                TEXT.set(NumberFormat.getInstance(locale).format(value));
            }
            return null;
        }

        static String text(FormattedNumber number) {
            if (number != null) return number.toString();
            String text = TEXT.get();
            return text == null ? "" : text;
        }
    }
}
