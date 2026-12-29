/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5197
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import android.net.Uri;

import androidx.annotation.Nullable;

import com.google.android.libraries.youtube.media.interfaces.HttpHeader;

import app.morphe.extension.shared.patches.MediaHttpHeader;
import app.morphe.extension.shared.patches.MediaHttpRequest;
import app.morphe.extension.shared.patches.WebMediaRequest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Keeps account headers and InnerTube context consistent without reading or logging credentials. */
final class GhostRequestHeaders {
    private static final String PLAYER = "/youtubei/v1/player";
    private static final String NEXT = "/youtubei/v1/next";
    private static final String WATCH = "/youtubei/v1/get_watch";
    private static final String REEL = "/youtubei/v1/reel/reel_item_watch";
    private static final String SEARCH = "/youtubei/v1/search";

    private GhostRequestHeaders() {}

    /** Null means keep the entire signed request. A private request may itself have a null body. */
    private record AnonymousRequest(@Nullable byte[] body, @Nullable String id, boolean reel, boolean page) {}

    static Map<String, String> sanitize(String url, Map<String, String> headers, @Nullable byte[] body) {
        if (url == null || !targetPath(url)) return headers;
        AnonymousRequest request = playbackRequest(url, body);
        if (request == null) return headers;
        if (request.page() && hasAuthorization(headers)) GhostSave.watch(request.id(), request.reel());
        return strip(headers, request.body() == body ? null : request.body());
    }

    // The next instruction takes the replacement before any observer can retain the headers.
    private static final class RewrittenHeaders extends LinkedHashMap<String, String> {
        private byte[] replacement;

        RewrittenHeaders(int size, byte[] replacement) {
            super(size);
            this.replacement = replacement;
        }
    }

    @Nullable
    static byte[] takeBody(Map<String, String> headers, @Nullable byte[] original) {
        if (!(headers instanceof RewrittenHeaders rewritten) || rewritten.replacement == null) return original;
        byte[] body = rewritten.replacement;
        rewritten.replacement = null;
        return body;
    }

    /**
     * @return If the URL is the native search request of the app, which the account saves to its search history.
     * Only the exact HTTPS first-party endpoint matches, not a suggestion, music search or lookalike host.
     */
    static boolean isSearchRequest(@Nullable String url) {
        if (url == null) return false;

        // The query and fragment are not needed, and the parser rejects some characters of them.
        int end = url.length();
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '?' || c == '#') {
                end = i;
                break;
            }
        }
        try {
            URI uri = new URI(url.substring(0, end));
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getRawUserInfo() == null
                    && (uri.getPort() == -1 || uri.getPort() == 443)
                    && isFirstPartyHost(uri.getHost())
                    && SEARCH.equals(uri.getRawPath());
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    private static boolean isFirstPartyHost(@Nullable String host) {
        if (host == null) return false;

        host = host.toLowerCase(Locale.ROOT);
        return host.equals("youtubei.googleapis.com") || host.equals("youtube.com") || host.endsWith(".youtube.com");
    }

    /** The account headers of a search are removed only while a Ghost session or timer is active. */
    static Map<String, String> searchHeaders(Map<String, String> headers, boolean ghostSession, @Nullable byte[] body) {
        if (!ghostSession) return headers;
        if (hasAuthorization(headers)) GhostSave.search();
        byte[] anonymous = anonymousSearchBody(body);
        return strip(headers, anonymous == body ? null : anonymous);
    }

    @Nullable
    private static byte[] anonymousSearchBody(@Nullable byte[] body) {
        GhostRequestBody request = GhostRequestBody.parse(body);
        return request == null ? body : request.anonymize(body, false, false);
    }

    /** Same as {@link #searchHeaders} for a request that native code starts. */
    static MediaHttpRequest sanitizeNativeSearch(MediaHttpRequest request) {
        if (!(request instanceof WebMediaRequest bridge) || !isSearchRequest(bridge.patch_getUrl())) return request;
        byte[] body = bridge.patch_getBody();
        return withoutIdentity(bridge, body, anonymousSearchBody(body), null);
    }

    static MediaHttpRequest sanitizeNative(MediaHttpRequest request) {
        if (!(request instanceof WebMediaRequest bridge)) return request;
        String url = bridge.patch_getUrl();
        if (url == null || !targetPath(url)) return request;

        byte[] body = bridge.patch_getBody();
        AnonymousRequest anonymous = playbackRequest(url, body);
        return anonymous == null ? request : withoutIdentity(bridge, body, anonymous.body(), anonymous);
    }

    private static MediaHttpRequest withoutIdentity(WebMediaRequest bridge, byte[] original, byte[] body,
                                                    @Nullable AnonymousRequest playback) {
        ArrayList<HttpHeader> headers = bridge.patch_getHeaders();
        if (headers == null) return body == original ? bridge : bridge.patch_withBody(body);

        ArrayList<HttpHeader> filtered = null;
        for (int i = 0; i < headers.size(); i++) {
            HttpHeader header = headers.get(i);
            if ((Object) header instanceof MediaHttpHeader named && remove(named.patch_getName(), body != original)) {
                if ("authorization".equalsIgnoreCase(named.patch_getName())) {
                    if (playback == null) GhostSave.search();
                    else if (playback.page()) GhostSave.watch(playback.id(), playback.reel());
                }
                if (filtered == null) {
                    filtered = new ArrayList<>(headers.size() - 1);
                    filtered.addAll(headers.subList(0, i));
                }
            } else if (filtered != null) {
                filtered.add(header);
            }
        }
        if (filtered == null && body == original) return bridge;
        return bridge.patch_withBodyAndHeaders(body, filtered == null ? headers : filtered);
    }

    private static boolean targetPath(String url) {
        return url.contains(PLAYER) || url.contains(NEXT) || url.contains(WATCH) || url.contains(REEL)
                || url.contains("/api/stats/") || url.contains("/ptracking") || url.contains("/initplayback");
    }

    @Nullable
    private static Uri parseTarget(String url) {
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        if (host == null || !"https".equals(uri.getScheme())) return null;
        return host.equals("youtube.com") || host.endsWith(".youtube.com") || host.endsWith(".googlevideo.com")
                || host.equals("youtubei.googleapis.com") ? uri : null;
    }

    @Nullable
    private static AnonymousRequest playbackRequest(String url, @Nullable byte[] body) {
        Uri uri = parseTarget(url);
        if (uri == null) return null;
        String path = uri.getPath();
        if (path == null) return null;

        boolean shortRequest = path.equals(REEL);
        boolean playerRequest = path.equals(PLAYER) || path.equals(WATCH);
        boolean videoRequest = shortRequest || playerRequest || path.equals(NEXT);
        if (!videoRequest && !isPlaybackTrackingPath(path) && !path.equals("/initplayback")) return null;

        GhostRequestBody request = videoRequest ? GhostRequestBody.parse(body) : null;
        boolean nested = shortRequest || path.equals(WATCH);
        String id = queryId(uri);
        if (id == null && request != null) id = request.videoId(nested);
        if (!GhostPlayPatch.shouldStripHeaders(id, shortRequest, playerRequest)) return null;

        // Unknown continuations, even without a video ID, may still belong to the private watch page.
        if (request == null) return new AnonymousRequest(body, null, false, false);
        if (id == null && path.equals(NEXT) && request.isCommentsContinuation()) return null;
        boolean page = shortRequest || ((path.equals(NEXT) || path.equals(WATCH))
                && (id != null || request.isPlaylistStart(nested)));
        return new AnonymousRequest(request.anonymize(body, nested, path.equals(WATCH)), id, shortRequest, page);
    }

    private static boolean hasAuthorization(Map<String, String> headers) {
        for (var header : headers.entrySet()) {
            if ("authorization".equalsIgnoreCase(header.getKey())) {
                return header.getValue() != null && !header.getValue().isEmpty();
            }
        }
        return false;
    }

    static boolean isPlaybackTrackingPath(String path) {
        return path.equals("/api/stats/watchtime") || path.equals("/api/stats/playback")
                || path.equals("/api/stats/delayplay") || path.equals("/api/stats/atr")
                || path.equals("/api/stats/ptracking") || path.equals("/ptracking");
    }

    @Nullable
    static String queryId(Uri uri) {
        if (!uri.isHierarchical()) return null;
        String id = uri.getQueryParameter("docid");
        if (id == null) id = uri.getQueryParameter("v");
        if (id == null) id = uri.getQueryParameter("video_id");
        if (id == null) id = uri.getQueryParameter("id");
        return GhostPlayPatch.validVideoId(id) ? id : null;
    }

    static Map<String, String> strip(Map<String, String> headers, @Nullable byte[] replacement) {
        if (replacement == null && !hasIdentity(headers)) return headers;

        Map<String, String> filtered = replacement == null
                ? new LinkedHashMap<>(headers.size()) : new RewrittenHeaders(headers.size(), replacement);
        for (Map.Entry<String, String> header : headers.entrySet()) {
            if (!remove(header.getKey(), replacement != null)) filtered.put(header.getKey(), header.getValue());
        }
        return filtered;
    }

    private static boolean hasIdentity(Map<String, String> headers) {
        for (String key : headers.keySet()) {
            if (remove(key, false)) return true;
        }
        return false;
    }

    private static boolean remove(@Nullable String name, boolean bodyChanged) {
        return (bodyChanged && "content-length".equalsIgnoreCase(name))
                || "authorization".equalsIgnoreCase(name) || "x-goog-pageid".equalsIgnoreCase(name)
                || "cookie".equalsIgnoreCase(name) || "x-goog-visitor-id".equalsIgnoreCase(name)
                || "x-youtube-identity-token".equalsIgnoreCase(name) || "x-goog-authuser".equalsIgnoreCase(name);
    }
}
