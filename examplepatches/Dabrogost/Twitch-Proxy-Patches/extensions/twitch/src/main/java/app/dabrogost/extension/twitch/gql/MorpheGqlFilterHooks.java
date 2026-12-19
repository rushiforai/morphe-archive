package app.dabrogost.extension.twitch.gql;

import app.dabrogost.extension.twitch.chat.ChatFeaturesConfig;
import app.dabrogost.extension.twitch.chat.ChatFeaturesHooks;
import app.dabrogost.extension.twitch.emotes.ThirdPartyEmoteConfig;
import app.dabrogost.extension.twitch.emotes.ThirdPartyEmotesHooks;

import java.util.List;

/**
 * Installs {@link MorpheGqlFilterInterceptor#INSTANCE} onto every OkHttpClient.Builder
 * constructed by Twitch and React Native, and dispatches incoming React Native WebSocket text
 * frames to active GQL/chat filters and third-party emote rewriters.
 */
public final class MorpheGqlFilterHooks {
    private MorpheGqlFilterHooks() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void installOnBuilder(List interceptors) {
        if (interceptors != null) {
            interceptors.remove(MorpheGqlFilterInterceptor.INSTANCE);
            interceptors.add(MorpheGqlFilterInterceptor.INSTANCE);
        }
    }

    /**
     * Hooked once at entry of React Native's {@code WebSocketModule} text-message callback.
     *
     * @return {@code null} to drop the frame, or the (possibly rewritten) text payload to deliver.
     */
    public static String onWebSocketTextMessage(String text) {
        if (text == null) {
            return null;
        }
        if (GqlFeedFilter.shouldDropWebSocketMessage(text)) {
            return null;
        }
        String current = text;
        if (ChatFeaturesConfig.isAnyChatFeaturePatchEnabled()) {
            current = ChatFeaturesHooks.processWebSocketMessage(current);
            if (current == null) {
                return null;
            }
        }
        if (ThirdPartyEmoteConfig.isPatchEnabled()) {
            return ThirdPartyEmotesHooks.transformWebSocketMessage(current);
        }
        return current;
    }
}
