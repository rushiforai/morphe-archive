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

    private static final int STATUS_BARS = 1, NAVIGATION_BARS = 1 << 1, CAPTION_BAR = 1 << 2, IME = 1 << 3,
            SYSTEM_GESTURES = 1 << 4, MANDATORY_SYSTEM_GESTURES = 1 << 5, TAPPABLE_ELEMENT = 1 << 6,
            DISPLAY_CUTOUT = 1 << 7;

    /**
     * WindowInsets.getInsets(types) from Android 10's insets, the way AndroidX's WindowInsetsCompat does it there: the
     * status bar is the top of the system window insets, the navigation bar the rest, the keyboard what the bottom
     * has beyond the stable navigation bar.
     */
    static Insets insets(WindowInsets insets, int types, boolean ignoringVisibility) {
        Insets result = Insets.NONE;
        Insets system = ignoringVisibility ? insets.getStableInsets() : insets.getSystemWindowInsets();
        Insets stable = insets.getStableInsets();
        if ((types & STATUS_BARS) != 0) result = Insets.max(result, Insets.of(0, system.top, 0, 0));
        if ((types & NAVIGATION_BARS) != 0) {
            int bottom = ignoringVisibility ? stable.bottom : Math.min(system.bottom, stable.bottom);
            result = Insets.max(result, Insets.of(system.left, 0, system.right, bottom));
        }
        if ((types & IME) != 0 && !ignoringVisibility) {
            int keyboard = insets.getSystemWindowInsetBottom() - stable.bottom;
            if (keyboard > 0) result = Insets.max(result, Insets.of(0, 0, 0, insets.getSystemWindowInsetBottom()));
        }
        if ((types & SYSTEM_GESTURES) != 0) result = Insets.max(result, insets.getSystemGestureInsets());
        if ((types & MANDATORY_SYSTEM_GESTURES) != 0) result = Insets.max(result, insets.getMandatorySystemGestureInsets());
        if ((types & TAPPABLE_ELEMENT) != 0) result = Insets.max(result, insets.getTappableElementInsets());
        if ((types & DISPLAY_CUTOUT) != 0) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                result = Insets.max(result, Insets.of(cutout.getSafeInsetLeft(), cutout.getSafeInsetTop(),
                        cutout.getSafeInsetRight(), cutout.getSafeInsetBottom()));
            }
        }
        // CAPTION_BAR: Android 10 has none.
        return result;
    }

    static boolean isVisible(WindowInsets insets, int types) {
        if ((types & IME) != 0) {
            return insets.getSystemWindowInsetBottom() - insets.getStableInsetBottom() > 0;
        }
        return !insets(insets, types & ~IME, false).equals(Insets.NONE);
    }

    static WindowInsets consumedInsets() {
        return new WindowInsets.Builder().build().consumeDisplayCutout().consumeStableInsets().consumeSystemWindowInsets();
    }

    /** Window.setDecorFitsSystemWindows on Android 10: the matching system UI flags, as AndroidX's WindowCompat sets. */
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
