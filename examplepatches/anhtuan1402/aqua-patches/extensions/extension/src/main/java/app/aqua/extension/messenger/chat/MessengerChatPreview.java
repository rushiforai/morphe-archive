package app.aqua.extension.messenger.chat;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * Long-press chat preview hooks for Messenger (HushMessenger-style native preview layout).
 *
 * <p>Messenger's native {@code InboxThreadPreviewDialogFragment} stacks the live chat view over its
 * native scrollable menu inside a {@code LinearLayout} capped at ~88% of screen height. By default,
 * Messenger restricts the chat to 45% (max 380dp) on tall screens / 30% on short screens and lets
 * it shrink down to 160dp for long menus.
 *
 * <p>With Bigger chat preview enabled:
 * <ul>
 *   <li>The chat receives {@link #SHARE} (65%) of the preview height cap (never smaller than stock).</li>
 *   <li>The chat never shrinks for a long menu — the menu scrolls smoothly inside its existing
 *       {@code ScrollView} in the remaining space.</li>
 *   <li>The transparent tap overlay ({@code preview_tap}) forwards drags past touch-slop down to
 *       the chat view underneath so users can scroll messages directly inside the preview, while a
 *       normal tap still opens the conversation.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class MessengerChatPreview {
    /** The chat's share of the preview stack's maximum height cap. */
    private static final float SHARE = 0.65f;

    private MessengerChatPreview() { }

    public static boolean previewOnLongPressEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
            MessengerPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS
        );
    }

    public static boolean biggerPreviewEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.BIGGER_CHAT_PREVIEW,
            MessengerPrefs.DEFAULT_BIGGER_CHAT_PREVIEW
        );
    }

    /** Overrides Messenger's MobileConfig preview enable gates (normal + E2EE). */
    public static boolean overridePreviewGate(boolean original) {
        return previewOnLongPressEnabled() || original;
    }

    /** Overrides Messenger's cold-start preview suppression gates so preview works immediately. */
    public static boolean overridePreviewBlockGate(boolean original) {
        return !previewOnLongPressEnabled() && original;
    }

    /**
     * Overrides the preview eligibility disallow reason enum returned by Messenger's static check
     * (e.g. MESSAGE_REQUEST_OR_SPAM, RESTRICTED, DISAPPEARING_MESSAGES, AI_THREAD).
     * Returning {@code null} tells Messenger the thread is eligible for long-press preview.
     */
    public static Object overrideDisallowedReason(Object original) {
        return previewOnLongPressEnabled() ? null : original;
    }

    /**
     * Chat height in the preview: Messenger's stock height, or {@link #SHARE} of the preview cap
     * ({@code most}) whenever that is taller and Bigger chat preview is enabled.
     */
    public static int height(int stock, int most) {
        try {
            if (most <= 0 || !biggerPreviewEnabled()) return stock;
            return Math.max(stock, Math.round(most * SHARE));
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /**
     * Minimum height the chat may shrink to when the menu is long: Messenger's stock value, or no
     * shrinking at all ({@code height}) when Bigger chat preview is enabled.
     */
    public static int least(int stock, int height) {
        try {
            return biggerPreviewEnabled() ? height : stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /**
     * Attaches a drag-forwarding touch listener to the preview's {@code preview_tap} overlay so a
     * vertical drag scrolls the chat underneath while a quick tap still opens the conversation.
     */
    public static void tapLayer(View layer) {
        try {
            if (layer == null) return;
            if (!biggerPreviewEnabled() && !previewOnLongPressEnabled()) return;
            int slop = ViewConfiguration.get(layer.getContext()).getScaledTouchSlop();
            layer.setOnTouchListener(new Drag(slop));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Holds onto a press until pointer movement exceeds touch slop. Once dragging begins, it
     * cancels the tap layer's own press (so lifting the finger won't open the chat) and forwards
     * the initial down plus subsequent events to the chat view directly underneath.
     */
    private static final class Drag implements View.OnTouchListener {
        private final int slop;
        private MotionEvent down;
        private View target;
        private boolean dragging;

        Drag(int slop) {
            this.slop = slop;
        }

        @Override
        public boolean onTouch(View layer, MotionEvent event) {
            try {
                return handle(layer, event);
            } catch (Throwable ignored) {
                reset();
                return false;
            }
        }

        private boolean handle(View layer, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    reset();
                    down = MotionEvent.obtain(event);
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (!dragging && !start(layer, event)) return false;
                    forward(layer, event);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    boolean was = dragging;
                    if (was) forward(layer, event);
                    reset();
                    return was;
                default:
                    if (!dragging) return false;
                    forward(layer, event);
                    return true;
            }
        }

        private boolean start(View layer, MotionEvent event) {
            if (down == null || Math.hypot(event.getX() - down.getX(), event.getY() - down.getY()) <= slop) {
                return false;
            }
            View chat = chatUnder(layer, down);
            if (chat == null) return false;
            target = chat;
            dragging = true;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            try {
                layer.onTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
            ViewParent parent = layer.getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
            forward(layer, down);
            return true;
        }

        private static View chatUnder(View layer, MotionEvent press) {
            if (!(layer.getParent() instanceof ViewGroup)) return null;
            ViewGroup parent = (ViewGroup) layer.getParent();
            for (int i = parent.indexOfChild(layer) - 1; i >= 0; i--) {
                View below = parent.getChildAt(i);
                if (below == null || below.getVisibility() != View.VISIBLE) continue;
                float x = press.getX() + layer.getX() - below.getX();
                float y = press.getY() + layer.getY() - below.getY();
                return x >= 0 && y >= 0 && x < below.getWidth() && y < below.getHeight() ? below : null;
            }
            return null;
        }

        private void forward(View layer, MotionEvent event) {
            MotionEvent copy = MotionEvent.obtain(event);
            copy.offsetLocation(layer.getX() - target.getX(), layer.getY() - target.getY());
            try {
                target.dispatchTouchEvent(copy);
            } finally {
                copy.recycle();
            }
        }

        private void reset() {
            if (down != null) down.recycle();
            down = null;
            target = null;
            dragging = false;
        }
    }
}
