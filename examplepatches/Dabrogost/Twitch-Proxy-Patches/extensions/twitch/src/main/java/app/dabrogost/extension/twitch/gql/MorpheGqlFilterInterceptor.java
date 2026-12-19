package app.dabrogost.extension.twitch.gql;

import android.util.Log;

import app.dabrogost.extension.twitch.chat.ChatFeaturesConfig;
import app.dabrogost.extension.twitch.chat.ChatFeaturesHooks;
import app.dabrogost.extension.twitch.emotes.EmoteImageCache;
import app.dabrogost.extension.twitch.emotes.ThirdPartyEmoteConfig;
import app.dabrogost.extension.twitch.emotes.ThirdPartyEmotesHooks;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * Application-level OkHttp interceptor that filters targeted Twitch GraphQL responses
 * (Stories, Continue Watching, Offline Channels, Turbo Following Upsell, Promo Banners,
 * Leaderboards, and Stream Extensions) for React Native and Native clients.
 */
public final class MorpheGqlFilterInterceptor {
    public static final MorpheGqlFilterInterceptor INSTANCE = new MorpheGqlFilterInterceptor();

    private MorpheGqlFilterInterceptor() {
    }

    public Object interceptImpl(Object chain) throws IOException {
        Object originalRequest = MorpheGqlFilterBridge.chainRequest(chain);
        boolean gqlFiltersActive = GqlFeedFilterConfig.isAnyFilterEnabled();
        boolean thirdPartyEmotesPatched = ThirdPartyEmoteConfig.isPatchEnabled();
        boolean chatFeaturesPatched = ChatFeaturesConfig.isAnyChatFeaturePatchEnabled();
        if (!gqlFiltersActive && !thirdPartyEmotesPatched && !chatFeaturesPatched) {
            return MorpheGqlFilterBridge.chainProceed(chain, originalRequest);
        }

        String url = null;
        if (GqlFeedFilterConfig.isHideBannersEnabled()
                || GqlFeedFilterConfig.isAnyPrivacyBlockEnabled()
                || thirdPartyEmotesPatched) {
            try {
                url = MorpheGqlFilterBridge.getRequestUrl(originalRequest);
            } catch (Throwable t) {
                Log.w(GqlFeedFilterConfig.TAG, "Failed reading request URL; failing open", t);
            }
        }

        if (GqlFeedFilterConfig.isHideBannersEnabled() && url != null) {
            try {
                if (GqlFeedFilter.isBannerAdRequest(url)) {
                    return MorpheGqlFilterBridge.buildEmpty204Response(originalRequest);
                }
            } catch (Throwable t) {
                Log.w(GqlFeedFilterConfig.TAG, "Failed blocking banner ad request; failing open", t);
            }
        }

        if (GqlFeedFilterConfig.isAnyPrivacyBlockEnabled() && url != null) {
            try {
                if (GqlFeedFilter.isBlockedPrivacyRequest(url)) {
                    return MorpheGqlFilterBridge.buildEmpty204Response(originalRequest);
                }
            } catch (Throwable t) {
                Log.w(GqlFeedFilterConfig.TAG, "Failed blocking privacy request; failing open", t);
            }
        }

        if (thirdPartyEmotesPatched && url != null) {
            try {
                EmoteImageCache.CachedImage syntheticImg =
                        ThirdPartyEmotesHooks.tryLoadSyntheticEmoteImage(url);
                if (syntheticImg != null) {
                    return MorpheGqlFilterBridge.buildSyntheticResponse(
                            originalRequest,
                            syntheticImg.bytes,
                            syntheticImg.contentType,
                            200,
                            "OK"
                    );
                }
            } catch (Throwable t) {
                Log.w(GqlFeedFilterConfig.TAG, "Failed serving synthetic emote image; failing open", t);
            }
        }

        String requestJson = null;
        boolean inspectFeedFilter = false;
        boolean inspectThirdPartyEmotes = false;
        boolean inspectChatFeatures = false;
        try {
            String method = MorpheGqlFilterBridge.getRequestMethod(originalRequest);
            if (url == null) {
                url = MorpheGqlFilterBridge.getRequestUrl(originalRequest);
            }
            if (GqlFeedFilter.isTargetGqlRequest(method, url)) {
                byte[] reqBytes = MorpheGqlFilterBridge.readRequestBodyBytes(originalRequest);
                if (reqBytes != null && reqBytes.length > 0) {
                    String candidate = new String(reqBytes, StandardCharsets.UTF_8);
                    // Short-circuit standalone EmoteCard tap-to-preview queries for synthetic 3P emotes
                    if (thirdPartyEmotesPatched) {
                        String syntheticCardJson =
                                ThirdPartyEmotesHooks.trySynthesizeEmoteCardResponse(candidate);
                        if (syntheticCardJson != null) {
                            return MorpheGqlFilterBridge.buildSyntheticResponse(
                                    originalRequest,
                                    syntheticCardJson.getBytes(StandardCharsets.UTF_8),
                                    "application/json",
                                    200,
                                    "OK"
                            );
                        }
                        inspectThirdPartyEmotes =
                                ThirdPartyEmotesHooks.shouldInspectGqlRequest(candidate);
                    }
                    if (chatFeaturesPatched) {
                        if (ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()) {
                            ChatFeaturesHooks.observeGqlRequest(
                                    candidate,
                                    MorpheGqlFilterBridge.getRequestHeader(originalRequest, "Authorization"),
                                    MorpheGqlFilterBridge.getRequestHeader(originalRequest, "Client-ID"),
                                    MorpheGqlFilterBridge.getRequestHeader(originalRequest, "Client-Integrity"),
                                    MorpheGqlFilterBridge.getRequestHeader(originalRequest, "X-Device-Id"),
                                    MorpheGqlFilterBridge.getRequestHeader(originalRequest, "User-Agent")
                            );
                        }
                        inspectChatFeatures = ChatFeaturesHooks.shouldInspectGqlRequest(candidate);
                    }
                    if (gqlFiltersActive) {
                        inspectFeedFilter = GqlFeedFilter.shouldInspectRequest(candidate);
                    }
                    if (inspectFeedFilter || inspectThirdPartyEmotes || inspectChatFeatures) {
                        requestJson = candidate;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(GqlFeedFilterConfig.TAG, "Failed checking GQL filter request; failing open", t);
            requestJson = null;
        }

        if (requestJson == null) {
            return MorpheGqlFilterBridge.chainProceed(chain, originalRequest);
        }

        Object requestToSend;
        try {
            requestToSend = MorpheGqlFilterBridge.rebuildRequestWithoutAcceptEncoding(originalRequest);
        } catch (Throwable t) {
            requestToSend = originalRequest;
        }

        Object response = MorpheGqlFilterBridge.chainProceed(chain, requestToSend);
        Object contentType = null;
        byte[] respBytes = null;
        try {
            int code = MorpheGqlFilterBridge.getResponseCode(response);
            if (code < 200 || code >= 300) {
                return response;
            }
            contentType = MorpheGqlFilterBridge.getResponseBodyContentType(response);
            respBytes = readDecompressedBodyBytes(response);
            if (respBytes == null) {
                return response;
            }
            byte[] outBytes = respBytes;
            if (respBytes.length > 0) {
                String respText = new String(respBytes, StandardCharsets.UTF_8);
                if (inspectFeedFilter) {
                    String filtered = GqlFeedFilter.filterResponseJson(requestJson, respText);
                    if (filtered != null) {
                        respText = filtered;
                        outBytes = respText.getBytes(StandardCharsets.UTF_8);
                    }
                }
                if (chatFeaturesPatched) {
                    ChatFeaturesHooks.observeGqlResponse(respText);
                }
                if (inspectThirdPartyEmotes) {
                    String withEmotes = ThirdPartyEmotesHooks.rewriteGqlResponse(requestJson, respText);
                    if (withEmotes != null) {
                        outBytes = withEmotes.getBytes(StandardCharsets.UTF_8);
                    }
                }
            }
            return MorpheGqlFilterBridge.rebuildResponseWithBody(response, outBytes, contentType);
        } catch (Throwable t) {
            Log.w(GqlFeedFilterConfig.TAG, "Failed filtering GQL response; failing open", t);
            if (respBytes != null) {
                try {
                    return MorpheGqlFilterBridge.rebuildResponseWithBody(response, respBytes, contentType);
                } catch (Throwable ignored) {
                }
            }
            return response;
        }
    }

    private static byte[] readDecompressedBodyBytes(Object response) throws IOException {
        byte[] raw = MorpheGqlFilterBridge.readResponseBodyBytes(response);
        if (raw == null || raw.length == 0) {
            return raw;
        }
        String encoding = MorpheGqlFilterBridge.getResponseHeader(response, "Content-Encoding");
        boolean isGzip = "gzip".equalsIgnoreCase(encoding)
                || (raw.length >= 2 && raw[0] == (byte) 0x1F && raw[1] == (byte) 0x8B);
        if (!isGzip) {
            return raw;
        }
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(raw));
             ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length * 2)) {
            byte[] buf = new byte[4096];
            int read;
            while ((read = gis.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        }
    }
}
