package app.southstar21.extension.x.navbar;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.shared.bar.BarIcon;
import app.southstar21.extension.shared.bar.BarSide;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.SideLook;
import app.southstar21.extension.x.Safe;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/**
 * X's round button for a new post, message or list, in our bar. X still composes its own and does all of it: the
 * tap, the long press and its menu, what TalkBack reads. That one lies unseen over ours, which the bar draws.
 */
public final class PostButton {
    public static final BooleanSetting IN_BAR = new BooleanSetting("x_post_button_in_bar",
            "Post button in the bar", "X's + button stands beside the bar instead of above it.", false, true);

    /** Where X's button has to be, in px. */
    static final class Spot {
        final int center, bottom, size;

        Spot(int center, int bottom, int size) {
            this.center = center;
            this.bottom = bottom;
            this.size = size;
        }

        /** The bar has shown its button, and so said where it is. */
        boolean known() {
            return size > 0;
        }

        boolean same(Spot other) {
            return other != null && center == other.center && bottom == other.bottom && size == other.size;
        }
    }

    /** The button will be in the bar, but isn't yet: X's is only unseen. */
    private static final Spot SOON = new Spot(0, 0, 0);
    private static final int HALF_GAP_DP = 4;
    /** How large X's own button is. */
    private static final int THEIRS_DP = 56;
    /** Just enough for X to still count it as there, for TalkBack among others. */
    private static final float UNSEEN = 1.01f / 255f;
    /** A page with a button after another one: the bar's stays, rather than going in and out. */
    private static final long GONE_MS = 90;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** A Compose state with the {@link Spot}, or null while X's button is X's own to show. */
    private static Object state;
    /** Another, with how much of the page's width our bar's view leaves to X's button: see {@link BarPlace}. */
    private static Object free;
    /** Another, with the {@link SideLook} X's own floating buttons have, or null for X's colors. */
    private static Object look;
    private static final Map<Object, WeakReference<ButtonAnchor>> ANCHORS = new WeakHashMap<>();

    /** How many of X's buttons are on the page, and whether X shows them now. */
    private static int buttons;
    private static boolean visible;
    /** X's button is being composed: the next icon is its icon. */
    private static boolean composing;
    private static volatile int icon;

    private PostButton() {
    }

    static void start() {
        state = Bridge.newState(null);
        free = Bridge.newState(0);
        look = Bridge.newState(null);
    }

    /** Gives X's own buttons, wherever ours isn't in their place, the colors the bar has now. */
    static void dress(Context context) {
        if (look == null) return;
        SideLook now = SideLook.now(context, XApp.INSTANCE.dark(context));
        if (!now.equals(Bridge.readState(look))) Bridge.writeState(look, now);
    }

    static void undress() {
        if (look != null) Bridge.writeState(look, null);
    }

    /** Read while X composes a button, which is composed again for another one. Null for X's own. */
    static SideLook look() {
        return look == null ? null : (SideLook) Bridge.readState(look);
    }

    static Spot spot() {
        return state == null ? null : (Spot) Bridge.readState(state);
    }

    /** Asked while X composes our bar's place, which is composed again for another answer. */
    static int free() {
        return free == null ? 0 : (Integer) Bridge.readState(free);
    }

    private static final Map<Object, WeakReference<Function0<Object>>> SHIELDS = new WeakHashMap<>();

    /** Always the same one for the same, for Compose to see that nothing changed. X asks it as it measures. */
    static synchronized Function0<Object> shield(Function0<Object> theirs) {
        WeakReference<Function0<Object>> kept = SHIELDS.get(theirs);
        Function0<Object> shield = kept == null ? null : kept.get();
        if (shield == null) {
            shield = () -> free() > 0 ? (Object) 0 : theirs.invoke();
            SHIELDS.put(theirs, new WeakReference<>(shield));
        }
        return shield;
    }

    // region What X composes

    /** The anchor X's button gets instead of {@code theirs}, always the same one for the same. */
    static synchronized Object anchor(Object theirs) {
        WeakReference<ButtonAnchor> kept = ANCHORS.get(theirs);
        ButtonAnchor anchor = kept == null ? null : kept.get();
        if (anchor == null) ANCHORS.put(theirs, new WeakReference<>(anchor = new ButtonAnchor(theirs)));
        return anchor;
    }

    /** X is about to compose its button, shown or not. */
    static Object composes(boolean shown, Object modifier) {
        composing = true;
        if (visible != shown) {
            visible = shown;
            changed();
        }
        return Bridge.ownLayer(modifier, LAYER);
    }

    static void composed() {
        composing = false;
    }

    /** X composes an icon, any icon. */
    static void draws(Object of) {
        if (!composing) return;
        composing = false;
        int now = Bridge.iconId(of);
        if (now == icon) return;
        icon = now;
        changed();
    }

    static void appeared(int more) {
        buttons = Math.max(0, buttons + more);
        changed();
    }

    /** Runs as Compose draws: unseen, and as large as ours, so that all of ours can be touched. */
    private static final Function1<Object, Object> LAYER = layer -> {
        try {
            Spot spot = spot();
            if (spot != null) Bridge.layer(layer, spot.known() ? Math.max(1f, spot.size / theirs()) : 1f, UNSEEN);
        } catch (Throwable t) {
            NavBar.stopped("Putting X's button under ours", t);
        }
        return Safe.nothing();
    };

    private static float theirs() {
        return THEIRS_DP * Resources.getSystem().getDisplayMetrics().density;
    }

    // endregion

    /** Not from here: X is composing. */
    private static void changed() {
        MAIN.removeCallbacks(TELL);
        MAIN.postDelayed(TELL, there() ? 0 : GONE_MS);
    }

    private static final Runnable TELL = NavBar::postButton;

    private static boolean there() {
        return buttons > 0 && visible && icon != 0;
    }

    /** X's button as our bar shows it. */
    static final class Look {
        private int shownIcon;
        private BarSide side;

        /** @return the button for what's on the page now, the same one while nothing about it changed; null for none */
        BarSide now(Context context) {
            return there() ? of(context, icon) : null;
        }

        private BarSide of(Context context, int id) {
            if (side != null && shownIcon == id) return side;
            shownIcon = id;
            return side = new BarSide(BarIcon.resource(context, id, 0));
        }
    }

    /** For the previews: the icon last seen, once there was one. */
    static BarSide preview(Context context) {
        return icon == 0 || !IN_BAR.get() ? null : new Look().of(context, icon);
    }

    // region Where it is

    /** X is composing the page with our bar in it. */
    static void soon(boolean inBar) {
        if (state == null) return;
        if (!inBar) write(null);
        else if (spot() == null) write(SOON);
    }

    private static void write(Spot now) {
        if (spot() != now) Bridge.writeState(state, now);
    }

    private static void makeRoom(int px) {
        if (free() != px) Bridge.writeState(free, px);
    }

    /**
     * What to leave free for a button whose center is {@code center} px from the page's end: to halfway between
     * the bar and the button. Never less than nothing, which X takes for an error: a button on its way in or out
     * may be past the page's end.
     */
    static int room(int center, float width, float density) {
        return Math.max(0, Math.round(center + width / 2f + HALF_GAP_DP * density));
    }

    /** Follows the button in the bar, for the one of X's under it. */
    static final class Follower {
        private final int[] inWindow = new int[2];
        private Spot seen;
        private int room;
        private Runnable later;

        /** The button is X's own again. */
        void leave() {
            seen = null;
            if (state == null) return;
            write(null);
            makeRoom(0);
        }

        /**
         * Before a frame. X places its button anew for each step, so it hears of it once the bar has settled.
         *
         * @param there whether the bar has a button, at {@code button} in {@code host}
         */
        void follow(BarPlace place, boolean there, RectF button) {
            if (state == null) return;
            if (!there) {
                // On its way back into the bar, or not out yet: X's stays unseen, where it was.
                if (spot() == null) write(SOON);
                makeRoom(0);
                return;
            }
            View host = place.host;
            if (host.getWidth() == 0) {
                // A page X has just made: its bar isn't laid out yet, and nothing can be measured by it.
                if (spot() == null) write(SOON);
                return;
            }
            // The host stands where the page does, whatever is left free beside it at the moment.
            button.offset(0f, host.getY());
            place.getLocationInWindow(inWindow);
            boolean rtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            Spot now = new Spot(Math.round(rtl ? button.centerX() : host.getWidth() - button.centerX()),
                    Math.round(place.getRootView().getHeight() - inWindow[1] - button.centerY()), Math.round(button.height()));
            Spot told = spot();
            boolean settled = now.same(told);
            if (!settled && (now.same(seen) || told == null || !told.known())) {
                write(now);
                settled = true;
            }
            if (settled) room = room(now.center, button.width(), Resources.getSystem().getDisplayMetrics().density);
            // On its way out it's most likely to the place it had before: it can be touched from the start.
            makeRoom(room);
            if (settled) return;
            seen = now;
            if (later != null) return;
            // There may be no frame after this one to see that it has settled.
            later = () -> {
                later = null;
                place.invalidate();
            };
            place.postDelayed(later, 60);
        }
    }

    // endregion
}
