package io.github.luckylunch6727.twitch.extension.theatre;

import android.view.View;

import io.github.luckylunch6727.twitch.extension.danmaku.DanmakuController;
import io.github.luckylunch6727.twitch.extension.latency.LatencyGuard;
import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;

/**
 * Injection points in the theatre (the player screen). Every method catches everything,
 * so a problem in this code can never crash the app.
 */
@SuppressWarnings("unused")
public final class TheatreHooks {
    private TheatreHooks() {
    }

    /**
     * Injection point. Called when the app decided to open a stream in the React Native theatre.
     * The other hooks are in the native theatre, so the stream is sent there instead.
     *
     * @param route The value {@code RNTheatreRouteDecision.Route}.
     * @return A refusal, so the app falls back to the native theatre, or the given value.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Enum<?> rnTheatreRoute(Enum<?> route) {
        try {
            if (route != null && (Features.hideLandscapeChat() || Features.danmaku())) {
                Logger.d("Opening the stream in the native theatre instead of the React Native theatre");
                return Enum.valueOf((Class) route.getDeclaringClass(), "RefuseUltralightUnsupported");
            }
        } catch (Throwable t) {
            Logger.e("rnTheatreRoute failed", t);
        }
        return route;
    }

    /**
     * Injection point. Called while rendering the theatre, with the orientation of the rendered state.
     *
     * @return If the chat must be rendered as hidden.
     */
    public static boolean shouldHideLandscapeChat(boolean isPortrait) {
        try {
            return !isPortrait && Features.hideLandscapeChat() && Settings.HIDE_LANDSCAPE_CHAT.get();
        } catch (Throwable t) {
            Logger.e("shouldHideLandscapeChat failed", t);
            return false;
        }
    }

    /**
     * Injection point. Called after the theatre was rendered.
     *
     * @param root Root view of the theatre layout (contains player_pane and the chat containers).
     */
    public static void afterRender(View root, boolean isPortrait) {
        if (root == null) return;
        try {
            Settings.init(root.getContext());
            if (Features.hideLandscapeChat()) {
                LandscapeChatHider.apply(root, isPortrait);
            }
        } catch (Throwable t) {
            Logger.e("Hide landscape chat failed", t);
        }
        try {
            if (Features.danmaku()) {
                DanmakuController.get().onTheatreRender(root, isPortrait);
            }
        } catch (Throwable t) {
            Logger.e("Danmaku render hook failed", t);
        }
        try {
            if (Features.spoilerProtection()) LatencyGuard.get().onTheatreRender(root);
        } catch (Throwable t) {
            Logger.e("Spoiler protection render hook failed", t);
        }
    }

    /**
     * Injection point. Called after the player overlay set up the landscape chat mode button.
     */
    public static void onChatModeButtonBound(View button) {
        try {
            if (button != null && Features.hideLandscapeChat()) {
                Settings.init(button.getContext());
                LandscapeChatHider.applyToChatModeButton(button);
            }
        } catch (Throwable t) {
            Logger.e("onChatModeButtonBound failed", t);
        }
    }

    /**
     * Injection point. Start of TheatreModeFragment.onViewCreated().
     */
    public static void onTheatreViewCreated(Object fragment, View view) {
        try {
            if (view != null) Settings.init(view.getContext());
            if (Features.danmaku()) DanmakuController.get().onTheatreViewCreated(fragment);
        } catch (Throwable t) {
            Logger.e("onTheatreViewCreated failed", t);
        }
        try {
            if (Features.spoilerProtection()) LatencyGuard.get().onTheatreViewCreated(fragment);
        } catch (Throwable t) {
            Logger.e("Spoiler protection onTheatreViewCreated failed", t);
        }
    }

    /**
     * Injection point. Start of TheatreModeFragment.onDestroyView().
     */
    public static void onTheatreViewDestroyed(Object fragment) {
        try {
            if (Features.danmaku()) DanmakuController.get().onTheatreViewDestroyed(fragment);
        } catch (Throwable t) {
            Logger.e("onTheatreViewDestroyed failed", t);
        }
        try {
            if (Features.spoilerProtection()) LatencyGuard.get().onTheatreViewDestroyed(fragment);
        } catch (Throwable t) {
            Logger.e("Spoiler protection onTheatreViewDestroyed failed", t);
        }
    }
}
