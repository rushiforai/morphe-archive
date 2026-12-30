package app.southstar21.extension.x.settings;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;

import app.southstar21.extension.x.Safe;
import app.southstar21.extension.x.XHooks;
import app.southstar21.extension.x.compat.Compatibility;
import app.southstar21.extension.x.navbar.Bridge;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/**
 * Our row in X's sidebar, called by the settings row patch: right above X's own Settings, or above Piko's row
 * below that, where Piko has one. X draws it, with the function it has for its own rows; only the picture on
 * it is ours. Everything here runs on the thread that composes.
 */
@SuppressWarnings("unused")
public final class SidebarRow {
    private SidebarRow() {
    }

    private static final CardGuard GUARD = CardGuard.SIDEBAR;
    /** The size X gives the icon of a small row. A big one shows its icon as large as it was made. */
    private static final float SMALL_ICON_DP = 20;

    // region The row X is composing, told in four calls right after each other

    private static Object icon, metrics;
    private static String title;

    public static void icon(Object given) {
        icon = given;
    }

    public static void title(String given) {
        title = given;
    }

    /** X's sizes for the sidebar it shows. */
    public static void metrics(Object given) {
        metrics = given;
    }

    public static void begunBig(Object composer) {
        begun(composer, true);
    }

    public static void begunSmall(Object composer) {
        begun(composer, false);
    }

    // endregion

    // Icons of X's own kind, known by which one it is. X would show its Settings icon for them.
    private static Object bigIcon, smallIcon;

    /**
     * X is about to draw a row of its sidebar, and Compose won't skip it. Ours becomes a part of that row, before
     * what X draws of it: that way it's there each time X composes the row, also when it does so on its own, and
     * stays with the row when Compose skips it.
     */
    private static void begun(Object composer, boolean big) {
        Object ours, sizes = metrics;
        try {
            if (icon == null || icon == bigIcon || icon == smallIcon || !GUARD.allows()) return;
            String piko = Compatibility.pikoSidebarTitle();
            Object settings = settingsIcon();
            if (piko != null ? !piko.equals(title) : icon != settings) return;
            if (bigIcon == null) {
                int drawable = Bridge.iconId(settings);
                bigIcon = newIcon(drawable);
                smallIcon = newIcon(drawable);
            }
            ours = big ? bigIcon : smallIcon;
            if (ours == null || sizes == null) return;
            GUARD.watch(false);
        } catch (Throwable t) {
            GUARD.failed(t);
            return;
        }
        // From here it's X's own row. Of ours only the click and the picture run in it, which never throw.
        if (big) bigRow("southstar21 Patches", ours, OPEN, sizes, composer);
        else smallRow("southstar21 Patches", ours, OPEN, sizes, composer);
    }

    // region The picture

    /** What draws the icon of a row: X's own, or for our row the logo in its place. */
    public static Object picture(Object theirs, Object icon) {
        if (icon == null) return theirs;
        return icon == bigIcon ? BIG_LOGO : icon == smallIcon ? SMALL_LOGO : theirs;
    }

    private static final Function2<Object, Object, Object> BIG_LOGO = logo(true), SMALL_LOGO = logo(false);

    private static Function2<Object, Object, Object> logo(boolean big) {
        Function1<Object, Object> make = context -> make((Context) context, big);
        return (composer, changed) -> {
            boolean dark;
            Object place;
            try {
                dark = !Bridge.isLight(Bridge.palette(composer));
                place = Bridge.emptyModifier();
                if (place == null) return Safe.nothing();
            } catch (Throwable t) {
                GUARD.failed(t);
                return Safe.nothing();
            }
            Function1<Object, Object> update = view -> {
                if (view instanceof LogoIcon) ((LogoIcon) view).setDark(dark);
                return Safe.nothing();
            };
            Bridge.androidView(make, place, update, composer, 0, 0);
            return Safe.nothing();
        };
    }

    private static View make(Context context, boolean big) {
        try {
            float density = context.getResources().getDisplayMetrics().density;
            int size = big ? context.getDrawable(Bridge.iconId(settingsIcon())).getIntrinsicWidth()
                    : Math.round(SMALL_ICON_DP * density);
            LogoIcon view = new LogoIcon(context, size, GUARD);
            shown = new WeakReference<>(view);
            return view;
        } catch (Throwable t) {
            GUARD.failed(t);
            return new View(context);
        }
    }

    // endregion
    // region Opening the menu

    /** The menu has grown over the whole screen by then. */
    private static final long COVERED_MS = 600;
    private static WeakReference<View> shown = new WeakReference<>(null);

    private static final Function0<Object> OPEN = () -> {
        View from = shown.get();
        MenuCard.open(from != null && from.isAttachedToWindow() ? from : null);
        Safe.hook("Closing the sidebar", () -> // i18n: skip
                new Handler(Looper.getMainLooper()).postDelayed(() -> close(from), COVERED_MS));
        return Safe.nothing();
    };

    /** The way Back closes it. Under the menu, once that covers it: on the way back X's page is there again. */
    private static void close(View from) {
        Safe.hook("Closing the sidebar", () -> { // i18n: skip
            Activity activity = from == null ? XHooks.activity() : MenuCard.activity(from.getContext());
            // Without the menu in front of it X's window has the focus, and Back would mean something else.
            if (activity != null && from != null && from.isAttachedToWindow() && !activity.hasWindowFocus()) {
                activity.onBackPressed();
            }
        });
    }

    // endregion
    // region X's own, which the patch gives their bodies

    /** The icon of X's own Settings in the sidebar. */
    public static Object settingsIcon() {
        return null;
    }

    public static Object newIcon(int drawable) {
        return null;
    }

    /** X's row for the pages its sidebar leads to. {@code metrics} as X gave them to the row beside it. */
    public static void bigRow(String title, Object icon, Function0<?> onClick, Object metrics, Object composer) {
    }

    /** X's row for what's below them. */
    public static void smallRow(String title, Object icon, Function0<?> onClick, Object metrics, Object composer) {
    }

    // endregion
}
