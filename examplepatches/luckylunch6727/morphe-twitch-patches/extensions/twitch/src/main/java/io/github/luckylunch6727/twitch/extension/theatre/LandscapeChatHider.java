package io.github.luckylunch6727.twitch.extension.theatre;

import android.view.View;
import android.view.ViewTreeObserver;

import java.util.Map;
import java.util.WeakHashMap;

import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

/**
 * Second line of defense of "Hide landscape chat".
 * <p>
 * The main change is in the patch: the theatre renders its chat state as "Hidden" in landscape,
 * so the app itself hides the column chat and widens the player. This class additionally hides
 * views that other presenters may show on their own (the overlaid chat and its input),
 * and the chat mode button. Views hidden here are shown again in portrait.
 */
final class LandscapeChatHider {
    /** Views that this class hid, so only those are shown again. */
    private static final Map<View, Boolean> HIDDEN = new WeakHashMap<>();
    /** Roots that already have a layout listener. */
    private static final Map<View, Boolean> OBSERVED = new WeakHashMap<>();
    /** Last decision per root, used by the layout listener. */
    private static final Map<View, Boolean> HIDE_STATE = new WeakHashMap<>();

    private static final String[] CHAT_VIEW_IDS = {
            "chat_wrapper",
            "one_chat_overlay_container",
            "one_chat_message_input_view_container",
            "chat_mode_button",
    };

    private LandscapeChatHider() {
    }

    static void apply(View root, boolean isPortrait) {
        boolean hide = !isPortrait && Settings.HIDE_LANDSCAPE_CHAT.get();
        HIDE_STATE.put(root, hide);
        update(root, hide);
        observe(root);
    }

    static void applyToChatModeButton(View button) {
        boolean hide = Utils.isLandscape(button.getContext()) && Settings.HIDE_LANDSCAPE_CHAT.get();
        setHidden(button, hide);
    }

    private static void update(View root, boolean hide) {
        for (String idName : CHAT_VIEW_IDS) {
            View view = Utils.findViewByName(root, idName);
            if (view != null) setHidden(view, hide);
        }
    }

    private static void setHidden(View view, boolean hide) {
        if (hide) {
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
                HIDDEN.put(view, Boolean.TRUE);
            }
        } else if (HIDDEN.remove(view) != null && view.getVisibility() == View.GONE) {
            view.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Chat presenters can show their containers again between two renders of the theatre,
     * for example when a new overlaid message arrives. Hide them again after every layout.
     */
    private static void observe(View root) {
        if (OBSERVED.containsKey(root)) return;
        OBSERVED.put(root, Boolean.TRUE);
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                try {
                    if (Boolean.TRUE.equals(HIDE_STATE.get(root))) {
                        // Do not trust the stored state after the setting was turned off.
                        if (Settings.HIDE_LANDSCAPE_CHAT.get()) update(root, true);
                    }
                } catch (Throwable ignored) {
                    // Never break the layout pass.
                }
            }
        });
    }
}
