/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5545
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */
package app.morphe.extension.shared.runtime;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Share-target configuration and link validation shared by YouTube and RVX Runtime. */
public final class GhostProtocol {
    public static final String SERVICE = RuntimeProtocol.PACKAGE + ".GhostService";
    public static final String SHARE_ACTIVITY = RuntimeProtocol.PACKAGE + ".GhostShareActivity";
    public static final String URL_ACTIVITY = RuntimeProtocol.YOUTUBE + ".UrlActivity";
    public static final String EXTRA_LINK = RuntimeProtocol.PACKAGE + ".extra.GHOST_SHARED_LINK";
    public static final String EXTRA_SELF_SHARE = RuntimeProtocol.PACKAGE + ".extra.GHOST_SELF_SHARE";
    // Matches the stock VIEW filter on Android 13+ but cannot select a video in an unpatched host.
    public static final String HANDOFF_DATA = "https://www.youtube.com/watch?rvx_ghost=";
    public static final String AUTHORITY = RuntimeProtocol.PACKAGE + ".ghost";
    public static final String TAKE = "takeShare";

    private static final String DESCRIPTOR = RuntimeProtocol.PACKAGE + ".IGhostShareTarget";
    private static final int CONFIGURE = IBinder.FIRST_CALL_TRANSACTION;
    private static final int VERSION = 1;
    private static final int MAX_LINK_LENGTH = 2048;
    private static final int MAX_SHARED_TEXT_LENGTH = 4096;
    private static final int MAX_SHARED_LINKS = 8;
    private static final String SHORT_HOST = "youtu.be";
    private static final String SITE = "https://www.youtube.com";
    private static final String SHORTS = "/shorts/";
    private static final String LIVE = "/live/";
    private static final String TRAILING_PUNCTUATION = ".,;:!?)]}>'\"";

    private static final class SharePatterns {
        static final Pattern URL = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);
        static final Pattern PLAYLIST = Pattern.compile("[a-zA-Z0-9_-]{2,128}");
        static final Pattern TIMESTAMP = Pattern.compile("(?:[0-9]{1,8}|(?:[0-9]{1,8}[hms]){1,3})");
        static final Pattern INDEX = Pattern.compile("[0-9]{1,6}");
        static final Pattern CHANNEL = Pattern.compile("/(?:@[\\p{L}\\p{N}_.-]+|(?:channel|c|user)/[\\w-][\\w.-]*)");
    }

    private GhostProtocol() {}

    public abstract static class Endpoint extends Binder {
        protected abstract boolean configure(boolean enabled);

        @Override
        protected final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != CONFIGURE) return super.onTransact(code, data, reply, flags);
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > 256) return false;
            data.enforceInterface(DESCRIPTOR);
            if (data.dataAvail() != 2 * Integer.BYTES || data.readInt() != VERSION) return false;
            int enabled = data.readInt();
            if (enabled != 0 && enabled != 1) return false;
            boolean accepted = configure(enabled == 1);
            reply.writeNoException();
            reply.writeInt(accepted ? 1 : 0);
            return true;
        }
    }

    public static boolean configure(IBinder endpoint, boolean enabled) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeInt(VERSION);
            data.writeInt(enabled ? 1 : 0);
            if (!endpoint.transact(CONFIGURE, data, reply, 0)) return false;
            reply.readException();
            return reply.dataAvail() == Integer.BYTES && reply.readInt() == 1;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public record Video(String id, boolean shorts) {}

    public static boolean validVideoId(String id) {
        if (id == null || id.length() != 11) return false;
        for (int i = 0; i < 11; i++) {
            char c = id.charAt(i);
            if (!(c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-')) {
                return false;
            }
        }
        return true;
    }

    public static Video parseVideo(String url) {
        URI uri = parseUri(url, true);
        if (uri == null) return null;
        if ("vnd.youtube".equalsIgnoreCase(uri.getScheme())) {
            return toVideo(firstSegment(uri.getRawSchemeSpecificPart()), false);
        }
        return isYouTubeWebUri(uri) ? parseWebVideo(uri, url) : null;
    }

    private static Video parseWebVideo(URI uri, String url) {
        String path = uri.getRawPath();
        if (SHORT_HOST.equalsIgnoreCase(uri.getHost())) return toVideo(firstSegment(path), false);
        if (path.equals("/watch") || path.equals("/watch/")) return toVideo(queryValue(url, "v"), false);
        String prefix = path.startsWith(SHORTS) ? SHORTS : path.startsWith(LIVE) ? LIVE
                : path.startsWith("/embed/") ? "/embed/" : path.startsWith("/v/") ? "/v/" : null;
        return prefix == null ? null : toVideo(firstSegment(path.substring(prefix.length())), prefix.equals(SHORTS));
    }

    private static Video toVideo(String id, boolean shorts) {
        return validVideoId(id) ? new Video(id, shorts) : null;
    }

    /** Legacy targets keep the original URL; the cross-package target accepts canonical destinations only. */
    public static String findSharedLink(CharSequence text, boolean sanitize) {
        if (text == null) return null;
        int bound = Math.min(text.length(), MAX_SHARED_TEXT_LENGTH);
        Matcher matcher = SharePatterns.URL.matcher(text).region(0, bound);
        for (int found = 0; found < MAX_SHARED_LINKS && matcher.find(); found++) {
            int end = matcher.end();
            // Do not treat a truncated token as a different valid URL in the runtime target.
            if (sanitize && end == bound && bound < text.length() && !Character.isWhitespace(text.charAt(bound))) {
                break;
            }
            int start = matcher.start();
            while (end > start && TRAILING_PUNCTUATION.indexOf(text.charAt(end - 1)) >= 0) end--;
            if (end - start > MAX_LINK_LENGTH) continue;
            String url = text.subSequence(start, end).toString();
            if (sanitize) {
                String safe = sanitizeSharedLink(url);
                if (safe != null) return safe;
            } else if (isYouTubeWebUri(parseUri(url, true))) {
                return url;
            }
        }
        return null;
    }

    /** Canonicalizes a video for replay, including stock vnd.youtube links. */
    public static String sanitizeVideoLink(String url) {
        URI uri = parseUri(url, false);
        if (uri == null) return null;
        if ("vnd.youtube".equalsIgnoreCase(uri.getScheme())) {
            Video video = parseVideo(url);
            return video == null ? null : videoUrl(video, "", url, uri.getRawFragment());
        }
        return sanitizeWebLink(uri, url, true);
    }

    /** Rebuilds recognized destinations without credentials, redirects or unrecognized query values. */
    public static String sanitizeSharedLink(String url) {
        return sanitizeWebLink(parseUri(url, false), url, false);
    }

    private static String sanitizeWebLink(URI uri, String url, boolean videoOnly) {
        if (!isYouTubeWebUri(uri) || !uri.getHost().equalsIgnoreCase(uri.getRawAuthority())) return null;
        String path = uri.getRawPath();
        Video video = parseWebVideo(uri, url);
        if (video != null) {
            // A canonical video path must end with the ID, not an unrelated suffix.
            if (!path.equals("/watch") && !path.equals("/watch/")
                    && !path.equals("/" + video.id) && !path.equals("/" + video.id + "/")
                    && !matchesVideoPath(path, video.id)) return null;
            return videoUrl(video, path, url, uri.getRawFragment());
        }
        if (videoOnly || SHORT_HOST.equalsIgnoreCase(uri.getHost())) return null;
        if (path.equals("/playlist")) {
            String playlist = queryValue(url, "list");
            return matches(SharePatterns.PLAYLIST, playlist) ? SITE + "/playlist?list=" + playlist : null;
        }
        if (path.isEmpty() || path.equals("/")) return SITE + "/";
        return path.length() <= 128 && SharePatterns.CHANNEL.matcher(path).matches() ? SITE + path : null;
    }

    private static String videoUrl(Video video, String path, String url, String fragment) {
        StringBuilder safe = new StringBuilder(SITE);
        if (video.shorts) safe.append(SHORTS).append(video.id);
        else if (path.startsWith(LIVE)) safe.append(LIVE).append(video.id);
        else safe.append("/watch?v=").append(video.id);

        String time = queryValue(url, "t");
        if (time == null) time = queryValue(url, "start");
        if (time == null && fragment != null && fragment.startsWith("t=")) time = fragment.substring(2);
        if (matches(SharePatterns.TIMESTAMP, time)) appendQuery(safe, "t", time);
        if (!video.shorts) {
            String playlist = queryValue(url, "list");
            if (matches(SharePatterns.PLAYLIST, playlist)) {
                appendQuery(safe, "list", playlist);
                String index = queryValue(url, "index");
                if (matches(SharePatterns.INDEX, index)) appendQuery(safe, "index", index);
            }
        }
        return safe.toString();
    }

    private static boolean matchesVideoPath(String path, String id) {
        if (path.endsWith("/")) path = path.substring(0, path.length() - 1);
        return path.equals(SHORTS + id) || path.equals(LIVE + id)
                || path.equals("/embed/" + id) || path.equals("/v/" + id);
    }

    private static boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value).matches();
    }

    private static void appendQuery(StringBuilder url, String name, String value) {
        url.append(url.indexOf("?") < 0 ? '?' : '&').append(name).append('=').append(value);
    }

    private static boolean isYouTubeWebUri(URI uri) {
        if (uri == null || !"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        String host = uri.getHost();
        return SHORT_HOST.equalsIgnoreCase(host) || "youtube.com".equalsIgnoreCase(host)
                || "www.youtube.com".equalsIgnoreCase(host) || "m.youtube.com".equalsIgnoreCase(host);
    }

    private static URI parseUri(String url, boolean ignoreQueryAndFragment) {
        if (url == null || url.isEmpty() || url.length() > MAX_LINK_LENGTH) return null;
        try {
            if (ignoreQueryAndFragment) {
                int query = url.indexOf('?');
                int fragment = url.indexOf('#');
                if (query < 0) query = url.length();
                if (fragment < 0) fragment = url.length();
                url = url.substring(0, Math.min(query, fragment));
            }
            return new URI(url);
        } catch (URISyntaxException ignored) {
            return null;
        }
    }

    private static String firstSegment(String value) {
        int start = 0;
        while (start < value.length() && value.charAt(start) == '/') start++;
        int end = value.indexOf('/', start);
        return value.substring(start, end < 0 ? value.length() : end);
    }

    private static String queryValue(String url, String name) {
        int start = url.indexOf('?');
        int fragment = url.indexOf('#');
        int end = fragment < 0 ? url.length() : fragment;
        if (start < 0 || start >= end) return null;
        for (start++; start < end; ) {
            int next = url.indexOf('&', start);
            if (next < 0 || next > end) next = end;
            int equals = start + name.length();
            if (equals < next && url.charAt(equals) == '=' && url.startsWith(name, start)) {
                return url.substring(equals + 1, next);
            }
            start = next + 1;
        }
        return null;
    }
}
