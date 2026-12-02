/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.wellbeing;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.blockauthor.FeedVisibility;
import app.czyeru.extension.tiktok.cleardisplay.RememberClearDisplayPatch;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.settings.preference.SettingsUi;
import app.czyeru.extension.tiktok.settings.preference.ShimmerTitle;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Locale;

/**
 * Only the curtain App lock shares with Hushfeed's session lock (keeping the feed behind a cover
 * out of screen reader and keyboard reach). The session lock itself isn't ported.
 */
public final class SessionLockOverlay {
    private SessionLockOverlay() {
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * Keeps a wheel turned over {@code cover} from scrolling what is under it. Shared with the
     * catcher, the app lock's cover, the start page's cover and the profile grid's sort hold,
     * which swallow every touch for the same reason the hold's panel does.
     */
    public static void keepTheWheel(View cover) {
        cover.setOnGenericMotionListener((view, event) -> isWheel(event));
    }

    /**
     * Takes everything behind the panel out of the reading order and out of keyboard reach, or
     * puts it back.
     *
     * <p>The panel covers the feed for anyone looking at it, and covers nothing at all for
     * anyone swiping through it with a screen reader, or pressing Tab on a keyboard or d-pad,
     * which walked into the video and the like and comment buttons underneath. Each view's own
     * settings are kept so that putting them back does not hand TikTok values this project
     * invented. Shared with the catcher {@code PausePlayback} puts up on returning to the app and
     * the app lock's cover, which are the same shape: one view over a root that has to be the
     * only thing on the page, apart from the tab bar the hold and the catcher stop above.
     */
    public static void hideBehind(ViewGroup root, View panel, boolean hidden) {
        hideBehind(root, panel, hidden, null);
    }

    /**
     * As {@link #hideBehind(ViewGroup, View, boolean)}, leaving {@code keep} and everything in it
     * readable and in reach. The panel stops above the tab bar so messages, profiles and search
     * still work, and that has to hold for a screen reader and a keyboard too. The bar sits deep
     * inside the same child of the root as the feed, so the curtain goes around it a level at a
     * time instead of over that whole child.
     */
    public static void hideBehind(ViewGroup root, View panel, boolean hidden, View keep) {
        if (!hidden) {
            // Everything this panel curtained, wherever it sits now, so a tree TikTok rebuilt
            // under the panel is still handed back.
            for (View view : new java.util.ArrayList<>(curtained.keySet())) lift(view, panel);
            return;
        }
        if (root == null) return;
        // Only what is under the panel. The hold and the catcher share a root, and either one
        // curtaining again as the bar moves must not take the other one, put up over it later.
        // A panel TikTok already took off this root covers nothing in it.
        int above = root.indexOfChild(panel);
        if (above >= 0) curtainAround(root, above, panel, keep);
    }

    // Merged from Hushfeed at b05529fe9.
    private static final java.util.WeakHashMap<View, Curtained> curtained =
            new java.util.WeakHashMap<>();

    /**
     * Whether the event is a mouse wheel or a touchpad scroll. Android hands those to the views
     * under the pointer, front to back, until one takes it, rather than to the view a touch went
     * down on, so a cover that swallows every touch still let them through to the feed.
     */
    static boolean isWheel(MotionEvent event) {
        return event.isFromSource(InputDevice.SOURCE_CLASS_POINTER)
                && event.getActionMasked() == MotionEvent.ACTION_SCROLL;
    }

    /** Curtains the first {@code count} children of {@code group}, going around {@code keep}. */
    private static void curtainAround(ViewGroup group, int count, View panel, View keep) {
        for (int index = 0; index < count; index++) {
            View child = group.getChildAt(index);
            if (child == keep) {
                // A bar right under the root, curtained before it could be found, and whatever
                // an earlier pass curtained inside it while the bar was found further down.
                lift(child, panel);
                if (keep instanceof ViewGroup) {
                    for (View view : new java.util.ArrayList<>(curtained.keySet())) {
                        if (encloses((ViewGroup) keep, view)) lift(view, panel);
                    }
                }
                continue;
            }
            if (keep != null && child instanceof ViewGroup && encloses((ViewGroup) child, keep)) {
                // Its own stop only, even when it was curtained whole before the bar was there to
                // find, as on a cold start. On the S22 that is TikTok's full-screen pager around
                // the feed and the tabs, an empty Tab stop that pages on an arrow key.
                curtain(child, panel, false);
                steerAround(child);
                ViewGroup page = (ViewGroup) child;
                curtainAround(page, page.getChildCount(), panel, keep);
                continue;
            }
            curtain(child, panel, true);
        }
    }

    private static void lift(View view, View panel) {
        Curtained state = curtained.get(view);
        if (state == null) return;
        state.panels.remove(panel);
        state.whole.remove(panel);
        // The sets are weak, so a panel collected before it lifted leaves them too: what no panel
        // is over any more is handed back whichever panel lifts next.
        hideInside(view, state);
        if (!state.panels.isEmpty()) return;
        curtained.remove(view);
        // A curtain can come off with nothing removed or hidden, as when the panel that put it up
        // was collected before it lifted. A pause waiting under it for the cover to come off
        // (HoldPanel) hears about it on the layout pass this asks for.
        view.requestLayout();
        if (state.focusable) {
            // Focusable again means TikTok set it after the last pass, and its latest word stands.
            boolean refocused = view.isFocusable();
            int now = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? view.getFocusable() : View.FOCUSABLE;
            // Going not focusable dropped this too, and making a view focusable doesn't bring it
            // back. First, because it sets FOCUSABLE over AUTO.
            if (state.focusableInTouchMode) view.setFocusableInTouchMode(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                view.setFocusable(refocused ? now : state.focusableMode);
            } else {
                view.setFocusable(true);
            }
        }
    }

    // Merged from Hushfeed at b05529fe9.
    /** What a curtained view said about itself before a panel covered it, and which panels are over it. */
    private static final class Curtained {
        int importance;
        /** Its descendant focusability, or -1 for a view that is not a ViewGroup. */
        final int focusability;
        boolean focusable;
        /** NOT_FOCUSABLE, FOCUSABLE or FOCUSABLE_AUTO from API 26, which is what it is put back to. */
        int focusableMode;
        boolean focusableInTouchMode;
        final java.util.Set<View> panels = java.util.Collections.newSetFromMap(
                new java.util.WeakHashMap<>());
        /** The panels hiding everything inside it as well, rather than only its own stop. */
        final java.util.Set<View> whole = java.util.Collections.newSetFromMap(
                new java.util.WeakHashMap<>());
        /** Whether its descendants are blocked from focus. */
        boolean hidden;
        /** The importance for accessibility a panel last set on it, or -1 while none is over it. */
        int set = -1;

        Curtained(View view) {
            importance = view.getImportantForAccessibility();
            focusability = view instanceof ViewGroup
                    ? ((ViewGroup) view).getDescendantFocusability() : -1;
            focusable = view.isFocusable();
            focusableMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? view.getFocusable() : 0;
            focusableInTouchMode = view.isFocusableInTouchMode();
        }
    }

    /** Curtains {@code view} and, when {@code whole}, everything in it. */
    private static void curtain(View view, View panel, boolean whole) {
        Curtained state = curtained.get(view);
        if (state == null) {
            state = new Curtained(view);
            curtained.put(view, state);
        }
        // Per panel, not a flag: the hold panel and the tap catcher share this, and the later
        // one lifting must not hand the feed back while the earlier one is up. A panel
        // curtaining twice, as the hold does on a relayout, counts once.
        state.panels.add(panel);
        // Per panel too. On a cold start the hold and the catcher both hide the page whole, and
        // as each finds the bar inside it, the page must open up once neither hides it whole.
        if (whole) state.whole.add(panel);
        else state.whole.remove(panel);
        hideInside(view, state);
        // Blocking covers what is inside, not the view: the catcher under a hold is focusable
        // itself. Read every pass, since TikTok can make a view focusable under the panel, as a
        // click listener does to one left on FOCUSABLE_AUTO, and that is what goes back after.
        if (view.isFocusable()) {
            state.focusable = true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) state.focusableMode = view.getFocusable();
            // Going not focusable dropped this on an earlier pass, so a view that had it keeps it.
            state.focusableInTouchMode |= view.isFocusableInTouchMode();
            view.setFocusable(false);
        }
        // Cleared after the block, so wherever the window puts focus next is not back in here.
        View focused = whole ? view.findFocus() : view.isFocused() ? view : null;
        if (focused != null) focused.clearFocus();
    }

    /**
     * Wraps the window's callback once, as the idle wait does, so the keys that move focus skip
     * the views a curtain goes around. TikTok's pager around the feed and the tabs pages on an
     * arrow key whatever its own focus says, and on the S22 DPAD_RIGHT on the last tab paged it
     * over to the creator's profile under the hold. Focus in there is in the tab bar, so those
     * keys go to the bar alone, then to the window's own focus search, which finds the hold.
     */
    private static void steerAround(View view) {
        try {
            Activity activity = activityOf(view.getContext());
            Window window = activity == null ? null : activity.getWindow();
            if (window == null || STEERED.containsKey(window)) return;
            Window.Callback inner = window.getCallback();
            if (inner == null) return;
            InvocationHandler steer = (proxy, method, args) -> {
                try {
                    if (args != null && args.length == 1 && args[0] instanceof KeyEvent
                            && "dispatchKeyEvent".equals(method.getName())) {
                        View kept = keptPart(window, (KeyEvent) args[0]);
                        if (kept != null) {
                            // Someone is at the keyboard, for an idle wait wrapped inside this.
                            return kept.dispatchKeyEvent((KeyEvent) args[0]);
                        }
                    }
                    return method.invoke(inner, args);
                } catch (InvocationTargetException ex) {
                    throw ex.getCause() != null ? ex.getCause() : ex;
                }
            };
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, steer));
            STEERED.put(window, Boolean.TRUE);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not keep the arrow keys off the page under the hold", ex);
        }
    }

    private static boolean encloses(ViewGroup group, View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == group) return true;
        }
        return false;
    }

    // Merged from Hushfeed at b05529fe9.
    /** Windows whose callback keeps the keys that move focus off what a curtain goes around. */
    private static final java.util.WeakHashMap<Window, Boolean> STEERED = new java.util.WeakHashMap<>();

    /** Hides what is inside {@code view} while any panel over it hides it whole, and hands it back after. */
    private static void hideInside(View view, Curtained state) {
        int now = view.getImportantForAccessibility();
        // Set otherwise since the last pass means TikTok set it, and that is what goes back.
        if (state.set != -1 && now != state.set) state.importance = now;
        boolean whole = !state.whole.isEmpty();
        // A view a panel only goes around is out of the reading order itself, its children kept:
        // TalkBack's scroll actions on the pager around the feed and the tabs paged it sideways.
        int importance = whole ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                : !state.panels.isEmpty() ? View.IMPORTANT_FOR_ACCESSIBILITY_NO : state.importance;
        if (now != importance) view.setImportantForAccessibility(importance);
        state.set = state.panels.isEmpty() ? -1 : importance;
        if (state.focusability == -1) return;
        if (whole) {
            state.hidden = true;
            ((ViewGroup) view).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        } else if (state.hidden) {
            state.hidden = false;
            ((ViewGroup) view).setDescendantFocusability(state.focusability);
        }
    }

    /**
     * Where a key that moves focus goes while focus is inside a view a curtain goes around: the
     * child of the innermost one on the focus path. Null for any other key, or focus elsewhere.
     */
    private static View keptPart(Window window, KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_TAB:
                break;
            default:
                return null;
        }
        View decor = window.peekDecorView();
        View focused = decor == null ? null : decor.findFocus();
        for (View view = focused; view != null && view.getParent() instanceof View;
                view = (View) view.getParent()) {
            Curtained state = curtained.get((View) view.getParent());
            if (state != null && !state.panels.isEmpty() && state.whole.isEmpty()) return view;
        }
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
