package app.dabrogost.extension.twitch.emotes;

import android.util.Log;

/**
 * Runtime hook entry points invoked from Twitch's WebSocket listener and OkHttp GQL/image
 * interceptor. All methods fail open on unexpected errors so chat never crashes.
 */
public final class ThirdPartyEmotesHooks {
    private ThirdPartyEmotesHooks() {
    }

    /**
     * Hooked from React Native's {@code WebSocketModule} text-message callback before the message
     * is dispatched to JS. Injects 7TV/BTTV/FFZ emote tags into IRC {@code PRIVMSG}/{@code USERNOTICE}
     * frames and prefetches channel sets on {@code ROOMSTATE}.
     */
    public static String transformWebSocketMessage(String text) {
        if (text == null || text.isEmpty() || !ThirdPartyEmoteConfig.isEffectiveEnabled()) {
            return text;
        }
        try {
            return EmoteMessageRewriter.transformIrcWebSocketFrame(
                    text, ThirdPartyEmoteConfig.Snapshot.live());
        } catch (Throwable t) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed rewriting WebSocket IRC message; failing open", t);
            return text;
        }
    }

    public static boolean shouldInspectGqlRequest(String requestJson) {
        if (!ThirdPartyEmoteConfig.isEffectiveEnabled()) {
            return false;
        }
        try {
            return EmoteMessageRewriter.shouldInspectGqlRequest(
                    requestJson, ThirdPartyEmoteConfig.Snapshot.live());
        } catch (Throwable t) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed checking GQL request for 3P emotes", t);
            return false;
        }
    }

    public static String trySynthesizeEmoteCardResponse(String requestJson) {
        if (!ThirdPartyEmoteConfig.isEffectivePreviewEnabled()) {
            return null;
        }
        try {
            return EmoteMessageRewriter.trySynthesizeEmoteCardResponse(
                    requestJson, ThirdPartyEmoteConfig.Snapshot.live());
        } catch (Throwable t) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed synthesizing EmoteCard response", t);
            return null;
        }
    }

    public static String rewriteGqlResponse(String requestJson, String responseJson) {
        if (!ThirdPartyEmoteConfig.isEffectiveEnabled()) {
            return null;
        }
        try {
            return EmoteMessageRewriter.rewriteGqlResponse(
                    requestJson, responseJson, ThirdPartyEmoteConfig.Snapshot.live());
        } catch (Throwable t) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed rewriting GQL response for 3P emotes", t);
            return null;
        }
    }

    public static EmoteImageCache.CachedImage tryLoadSyntheticEmoteImage(String url) {
        if (!ThirdPartyEmoteConfig.isPatchEnabled()) {
            return null;
        }
        try {
            EmoteImageCache.ParsedEmoteUrl parsed = EmoteImageCache.parseSyntheticEmoteUrl(url);
            if (parsed == null) {
                return null;
            }
            return EmoteImageCache.resolveSyntheticEmote(parsed);
        } catch (Throwable t) {
            Log.w(ThirdPartyEmoteConfig.TAG, "Failed loading synthetic 3P emote image: " + url, t);
            return null;
        }
    }
}
