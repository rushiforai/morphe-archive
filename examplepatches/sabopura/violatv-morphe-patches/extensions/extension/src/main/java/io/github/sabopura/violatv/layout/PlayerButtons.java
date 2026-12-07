package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeProvider;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G6. The player's controls carry a Clip button, a Cast button and a Share button, and in landscape full
 * screen a column over the video (the one-chat overlay) carries Follow or Subscribe, Bits, channel points and
 * Combos. While the switch is on, the ticked ones are hidden at each layout, found by their resource names. The
 * column's buttons are looked for only in the overlay and only in landscape, since the portrait chat names its Bits
 * button the same.
 *
 * A button is hidden by shrinking it to almost nothing (drawn as nothing, and a touch lands outside it), by an
 * accessibility delegate that keeps it and what is in it from screen readers, and by taking keyboard and D-pad
 * focus from it and what is in it. Each of these is something Twitch never sets on these buttons: it shows and
 * hides them by their visibility (a VOD that can't be clipped, no cast device, a channel without points), and
 * while it dims the portrait controls it sets their alpha and importantForAccessibility and later sets back the
 * values it kept. So what ViolaTV changed can be put back without showing a button Twitch hid meanwhile, and
 * without Twitch later putting back a value of ViolaTV's. The shrunk button keeps its place, which is empty space
 * at the edge of its row or column for the ticks a viewer starts with. Each hidden view is remembered with what
 * was changed; when its check or the switch goes off, or the feature fails, the next look at its screen puts back
 * each one ViolaTV's value still holds.
 */
public final class PlayerButtons {
    private static final int FEATURE = Features.PLAYBACK_HIDE_BUTTONS;
    /** Each button's resource names: the portrait player's overlay and the other players name Clip and Cast differently. */
    static final String[] CLIP = {"create_clip_button_compose_view", "create_clip_text_button"};
    static final String[] CAST = {"media_route_button", "cast_button"};
    static final String[] SHARE = {"share_button"};
    /** The landscape full screen's overlay, and the buttons of its column. */
    static final String OVERLAY = "one_chat_overlay_container";
    static final String[] FOLLOW = {"one_chat_follow_sub_button_container"};
    static final String[] BITS = {"bits_button"};
    static final String[] POINTS = {"channel_points_button"};
    /** The Combos button, its pills, the tooltip that points at it and the button that skips its animation. */
    static final String[] COMBOS = {"one_tap_button_container", "one_tap_pills_container", "one_tap_tooltip_container", "one_tap_skip_animation_container"};
    /**
     * The scale of a hidden button: a hundredth of a pixel or so, so nothing is drawn, and not 0, since a view that
     * can't be scaled back is hit by touches as if it had its full size.
     */
    static final float SHRUNK = 0.001f;
    /** Android 10 (API 29) and later tell a view's accessibility delegate; tests set this. */
    static int sdk = Build.VERSION.SDK_INT;

    /** Each button: its check, its names, and whether it is in the landscape overlay's column. */
    private static final int[] CHECKS = {Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST,
            Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, Features.CHECK_PLAYBACK_HIDE_BUTTONS_BITS,
            Features.CHECK_PLAYBACK_HIDE_BUTTONS_POINTS, Features.CHECK_PLAYBACK_HIDE_BUTTONS_COMBOS};
    private static final String[][] NAMES = {CLIP, CAST, SHARE, FOLLOW, BITS, POINTS, COMBOS};
    private static final int FIRST_IN_OVERLAY = 3;

    /** The views ViolaTV hid, per button, with what it changed on each. Screens call in on the main thread only. */
    @SuppressWarnings("unchecked")
    private static final Map<View, Was>[] HIDDEN = new Map[NAMES.length];
    /** [NAMES]' ids in the app (a name it doesn't have is left out), and the overlay's (0 when it has none), found once. */
    private static int[][] ids;
    private static int overlay;

    static {
        for (int i = 0; i < HIDDEN.length; i++) HIDDEN[i] = new WeakHashMap<>();
    }

    private PlayerButtons() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, PlayerButtons::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            boolean on = on();
            View column = null;
            boolean looked = false;
            for (int button = 0; button < NAMES.length; button++) {
                if (!on || !Settings.checked(CHECKS[button])) {
                    putBack(button, decor);
                    continue;
                }
                View root = decor;
                if (button >= FIRST_IN_OVERLAY) {
                    if (!looked) {
                        looked = true;
                        column = column(activity, decor);
                    }
                    if (column == null) continue;
                    root = column;
                }
                for (int id : ids(activity)[button]) {
                    View view = root.findViewById(id);
                    if (view != null) shrink(button, view);
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            for (int button = 0; button < NAMES.length; button++) putBack(button, decor);
        }
    }

    /** The landscape overlay that holds the column, or null in portrait or when the screen has none. */
    static View column(Activity activity, View decor) {
        if (activity.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return null;
        ids(activity);
        return overlay == 0 ? null : decor.findViewById(overlay);
    }

    /** Hides [view] of [button], once, remembering what it changes. */
    static void shrink(int button, View view) {
        Map<View, Was> hidden = HIDDEN[button];
        if (hidden.containsKey(view)) return;
        hidden.put(view, new Was(view));
        view.setScaleX(SHRUNK);
        view.setScaleY(SHRUNK);
        view.setAccessibilityDelegate(Unseen.DELEGATE);
        // Not focusable also means not focusable in touch mode, and a focused view lets its focus go.
        view.setFocusable(View.NOT_FOCUSABLE);
        if (view instanceof ViewGroup) ((ViewGroup) view).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        if (view.hasFocus()) view.clearFocus();
    }

    /**
     * Keeps a hidden view, and the views in it, from screen readers: it has no node (an empty provider stands in for
     * its own and its children's), and neither it nor they send or add to an event.
     */
    static final class Unseen extends View.AccessibilityDelegate {
        static final Unseen DELEGATE = new Unseen();
        static final AccessibilityNodeProvider NOTHING = new AccessibilityNodeProvider() {
        };

        @Override
        public AccessibilityNodeProvider getAccessibilityNodeProvider(View host) {
            return NOTHING;
        }

        @Override
        public void sendAccessibilityEvent(View host, int eventType) {
        }

        @Override
        public void sendAccessibilityEventUnchecked(View host, AccessibilityEvent event) {
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(View host, AccessibilityEvent event) {
            return false;
        }

        @Override
        public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
            return false;
        }
    }

    /**
     * Puts back what ViolaTV changed on the views of [button] in [decor]'s screen, and forgets them; the views of
     * other screens wait for a look at theirs. A view that fails is forgotten too, and the others still go back.
     */
    static void putBack(int button, View decor) {
        Map<View, Was> hidden = HIDDEN[button];
        if (hidden.isEmpty()) return;
        for (Iterator<Map.Entry<View, Was>> entries = hidden.entrySet().iterator(); entries.hasNext(); ) {
            Map.Entry<View, Was> entry = entries.next();
            View view = entry.getKey();
            boolean here = true;
            try {
                here = view.getRootView() == decor;
                if (here) entry.getValue().restore(view);
            } catch (Throwable ignored) {
                // A view that throws is one ViolaTV can no longer reach; it is let go.
            } finally {
                if (here) entries.remove();
            }
        }
    }

    /** What hiding a view changed, as it was: its scales, its accessibility delegate and how it and its views take focus. */
    static final class Was {
        private final float scaleX;
        private final float scaleY;
        /** Before API 29 a view doesn't tell; nothing sets one on these buttons, in Twitch or the libraries it has. */
        private final View.AccessibilityDelegate delegate;
        private final int focusable;
        private final boolean inTouchMode;
        private final int descendants;

        Was(View view) {
            scaleX = view.getScaleX();
            scaleY = view.getScaleY();
            delegate = sdk >= Build.VERSION_CODES.Q ? view.getAccessibilityDelegate() : null;
            focusable = view.getFocusable();
            inTouchMode = view.isFocusableInTouchMode();
            descendants = view instanceof ViewGroup ? ((ViewGroup) view).getDescendantFocusability() : 0;
        }

        /** Puts each back unless something else changed it since (before API 29, the delegate always goes back). */
        void restore(View view) {
            if (view.getScaleX() == SHRUNK) view.setScaleX(scaleX);
            if (view.getScaleY() == SHRUNK) view.setScaleY(scaleY);
            if (sdk < Build.VERSION_CODES.Q || view.getAccessibilityDelegate() == Unseen.DELEGATE) {
                view.setAccessibilityDelegate(delegate);
            }
            if (view.getFocusable() == View.NOT_FOCUSABLE) {
                view.setFocusable(focusable);
                if (inTouchMode) view.setFocusableInTouchMode(true);
            }
            if (view instanceof ViewGroup && ((ViewGroup) view).getDescendantFocusability() == ViewGroup.FOCUS_BLOCK_DESCENDANTS) {
                ((ViewGroup) view).setDescendantFocusability(descendants);
            }
        }
    }

    static synchronized int[][] ids(Activity activity) {
        if (ids != null) return ids;
        int[][] found = new int[NAMES.length][];
        for (int button = 0; button < NAMES.length; button++) {
            int[] some = new int[NAMES[button].length];
            int count = 0;
            for (String name : NAMES[button]) {
                int id = id(activity, name);
                if (id != 0) some[count++] = id;
            }
            found[button] = java.util.Arrays.copyOf(some, count);
        }
        overlay = id(activity, OVERLAY);
        ids = found;
        return ids;
    }

    private static int id(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
