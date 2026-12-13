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
     *
     * AndroidX compares with the root view's stable insets; this only has the insets Maps was given, and insets that
     * Maps' views rebuild on the way down can lack stable insets. They count only when present: with a missing stable
     * bottom the navigation bar came out 0 (Maps laid out its whole screen under the head unit's bottom bar) and the
     * keyboard as the bar's height. Ported from fangkampanat's ApiCompat
     * (https://github.com/fangkampanat/google-maps-automotive-patches, GPL-3.0); thanks.
     */
    static Insets insets(WindowInsets insets, int types, boolean ignoringVisibility) {
        Insets result = Insets.NONE;
        for (int type = STATUS_BARS; type <= DISPLAY_CUTOUT; type <<= 1) {
            if ((types & type) != 0) result = Insets.max(result, insetsFor(insets, type, ignoringVisibility));
        }
        return result;
    }

    private static Insets insetsFor(WindowInsets insets, int type, boolean ignoringVisibility) {
        Insets system = insets.getSystemWindowInsets();
        Insets stable = insets.hasStableInsets() ? insets.getStableInsets() : null;
        switch (type) {
            case STATUS_BARS: {
                int top = ignoringVisibility && stable != null ? Math.max(stable.top, system.top) : system.top;
                return Insets.of(0, top, 0, 0);
            }
            case NAVIGATION_BARS:
                if (stable == null) return Insets.of(system.left, 0, system.right, system.bottom);
                if (ignoringVisibility) return Insets.of(stable.left, 0, stable.right, stable.bottom);
                return Insets.of(system.left, 0, system.right, Math.min(system.bottom, stable.bottom));
            case IME: {
                // Without a stable bottom the keyboard and the navigation bar can't be told apart. Android has no
                // largest keyboard size, so ignoring visibility gives none.
                if (stable == null || ignoringVisibility) return Insets.NONE;
                int bottom = system.bottom - stable.bottom;
                return bottom > 0 ? Insets.of(0, 0, 0, bottom) : Insets.NONE;
            }
            case SYSTEM_GESTURES:
                return insets.getSystemGestureInsets();
            case MANDATORY_SYSTEM_GESTURES:
                return insets.getMandatorySystemGestureInsets();
            case TAPPABLE_ELEMENT:
                return insets.getTappableElementInsets();
            case DISPLAY_CUTOUT: {
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout == null) return Insets.NONE;
                return Insets.of(cutout.getSafeInsetLeft(), cutout.getSafeInsetTop(),
                        cutout.getSafeInsetRight(), cutout.getSafeInsetBottom());
            }
            default:   // CAPTION_BAR: Android 10 has none.
                return Insets.NONE;
        }
    }

    /** WindowInsets.isVisible(types): every asked type is there (gesture and tappable areas always count as shown). */
    static boolean isVisible(WindowInsets insets, int types) {
        for (int type = STATUS_BARS; type <= DISPLAY_CUTOUT; type <<= 1) {
            if ((types & type) == 0) continue;
            if (type == SYSTEM_GESTURES || type == MANDATORY_SYSTEM_GESTURES || type == TAPPABLE_ELEMENT) continue;
            if (insetsFor(insets, type, false).equals(Insets.NONE)) return false;
        }
        return true;
    }

    static WindowInsets consumedInsets() {
        return new WindowInsets.Builder().build().consumeDisplayCutout().consumeStableInsets().consumeSystemWindowInsets();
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
