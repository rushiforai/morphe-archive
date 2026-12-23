package app.morphe.extension.syncforreddit.ui.fonts;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * The app font on text Sync does not draw in a font of its own: Material's sheets, dialogs, and
 * menus, the settings' own words, and this bundle's dialogs, which all draw in the system's.
 *
 * <p>Each window is walked on every layout pass, which is when new text arrives, and a text view
 * in a system sans font is given the app font at the weight and style it had. A font Sync or this
 * bundle handed out is left alone, and so are monospace and serif, which say something.
 */
public final class Everywhere {
    private Everywhere() {}

    /** Every screen open, so a change of app font reaches all of them. */
    private static final Set<Activity> open =
            Collections.newSetFromMap(new WeakHashMap<>());

    /** What each text view was in before the app font was given, and what it was given. */
    private static final Map<TextView, Typeface[]> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The windows already being watched. */
    private static final Map<View, Boolean> watched = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Text views given room for letters that reach past their width, and the padding added. */
    private static final Map<TextView, Integer> roomy = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Watches every screen as it is made. Called once, as the app starts. */
    public static void watch(Application app) {
        try {
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, @Nullable Bundle state) {
                    open.add(activity);
                    listen();
                    window(activity.getWindow());
                }
                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityResumed(Activity activity) {}
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
                @Override
                public void onActivityDestroyed(Activity activity) {
                    open.remove(activity);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not watch the screens: " + ex);
        }
    }

    /** The settings listened to, which change with the account. */
    @Nullable
    private static android.content.SharedPreferences listeningTo;

    /**
     * Listens for the app font changing, once there are settings to listen to: there are none as
     * the app starts, and another account has settings of its own, font included.
     */
    private static void listen() {
        if (!SyncUpSettings.ready()) return;
        android.content.SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo) return;
        boolean switched = listeningTo != null;
        listeningTo = store;
        Fonts.forget();
        SyncUpSettings.whenChanged(Fonts.KEY, Everywhere::changed);
        // A style may hold the font while it is chosen, so the font can change with the style
        // or with the style's own switch for its choices, with nothing written to the font's key.
        SyncUpSettings.whenChanged(
                app.morphe.extension.syncforreddit.settings.StyleLocks.STYLE, Everywhere::maybe);
        SyncUpSettings.whenChanged("sync_up_expressive_locks", Everywhere::maybe);
        if (switched) Logger.printDebug(() -> "fonts: following another account's settings");
    }

    /** A sheet or dialog, which is a window of its own. */
    public static void dialog(@Nullable Dialog dialog) {
        if (dialog != null) window(dialog.getWindow());
    }

    /** The root of something drawn in a window of its own, such as one of Sync's sheets. */
    public static void view(@Nullable View root) {
        if (root == null) return;
        View top = root.getRootView();
        follow(top != null ? top : root);
    }

    private static void window(@Nullable Window window) {
        if (window == null) return;
        follow(window.getDecorView());
    }

    private static void follow(View root) {
        if (watched.containsKey(root)) return;
        watched.put(root, true);
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> walk(root));
        root.post(() -> walk(root));
    }

    /** Whether text not drawn in a font of Sync's or ours follows the app font. */
    private static boolean on() {
        return !Fonts.SYNC.equals(Fonts.appFont())
                && SyncUpSettings.flag(Fonts.EVERYWHERE, true);
    }

    private static void walk(View view) {
        try {
            if (Fonts.anyOverhanging) room(view);
            if (!on()) {
                // Nothing to walk for where nothing was ever given, which is the default.
                if (!given.isEmpty()) giveBack(view);
                return;
            }
            dress(view);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not walk a window: " + ex);
        }
    }

    private static void dress(View view) {
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            Typeface now = text.getTypeface();
            Typeface[] was = given.get(text);
            if (was != null && now == was[1]) return;
            if (!Fonts.isOurs(now) && isSystemSans(now)) {
                Typeface app = forStyleOf(now);
                if (app != null) {
                    given.put(text, new Typeface[] {now, app});
                    text.setTypeface(app);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) dress(group.getChildAt(at));
        }
    }

    /**
     * Gives a text view drawn in a font whose letters reach past their width room for them, so
     * the last letter is not cut off at the view's end: from Android 15 the view measures itself
     * by where its letters reach, and below that it is padded at the end. Undone where a view is
     * used again in another font.
     */
    private static void room(View view) {
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            boolean wants = Fonts.overhangs(text.getTypeface());
            Integer added = roomy.get(text);
            if (wants == (added != null)) return;
            if (Build.VERSION.SDK_INT >= 35) {
                text.setUseBoundsForWidth(wants);
                if (wants) roomy.put(text, 0); else roomy.remove(text);
            } else if (wants) {
                int pad = Math.round(text.getTextSize() * 0.3f);
                text.setPaddingRelative(text.getPaddingStart(), text.getPaddingTop(),
                        text.getPaddingEnd() + pad, text.getPaddingBottom());
                roomy.put(text, pad);
            } else {
                text.setPaddingRelative(text.getPaddingStart(), text.getPaddingTop(),
                        Math.max(0, text.getPaddingEnd() - added), text.getPaddingBottom());
                roomy.remove(text);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) room(group.getChildAt(at));
        }
    }

    private static void giveBack(View view) {
        if (view instanceof TextView) {
            Typeface[] was = given.remove(view);
            TextView text = (TextView) view;
            if (was != null && text.getTypeface() == was[1]) text.setTypeface(was[0]);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) giveBack(group.getChildAt(at));
        }
    }

    /** Whether a font is the system's sans, which is what a view with no font of its own has. */
    private static boolean isSystemSans(@Nullable Typeface typeface) {
        if (typeface == null) return true;
        if (sameFamily(typeface, Typeface.MONOSPACE) || sameFamily(typeface, Typeface.SERIF)) {
            return false;
        }
        return true;
    }

    private static boolean sameFamily(Typeface typeface, Typeface family) {
        if (typeface.equals(family)) return true;
        for (int style = 0; style < 4; style++) {
            if (typeface.equals(Typeface.create(family, style))) return true;
        }
        return false;
    }

    /** The app font at the weight and style a system font had. */
    @Nullable
    private static Typeface forStyleOf(@Nullable Typeface typeface) {
        int family = Fonts.indexOf(Fonts.appFont());
        if (family < 0) return null;
        int weight = 400;
        boolean italic = false;
        if (typeface != null) {
            italic = typeface.isItalic();
            weight = Build.VERSION.SDK_INT >= 28 ? typeface.getWeight()
                    : typeface.isBold() ? 700 : 400;
        }
        int index = italic ? Fonts.ITALIC
                : weight <= 350 ? 0 : weight <= 450 ? 1 : weight <= 550 ? 2 : weight <= 650 ? 3 : 4;
        return Fonts.family(family, index);
    }

    /** Makes every screen again only where the font read now is not the one in use. */
    private static void maybe() {
        String was = Fonts.appFont();
        Fonts.forget();
        if (!was.equals(Fonts.appFont())) changed();
    }

    /** Every screen is made again in the new font: what Sync has already drawn keeps the old. */
    private static void changed() {
        Fonts.forget();
        // After the list it was chosen in has closed: a sheet still closing as its screen is
        // made again is brought back with it.
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            for (Activity screen : new java.util.ArrayList<>(open)) {
                if (!screen.isFinishing()) screen.recreate();
            }
        }, 450);
    }
}
