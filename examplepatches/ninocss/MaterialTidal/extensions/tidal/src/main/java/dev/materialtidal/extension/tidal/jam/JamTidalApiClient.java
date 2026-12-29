package dev.materialtidal.extension.tidal.jam;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.materialtidal.extension.tidal.jam.JamModels.JamTrack;

/**
 * Calls TIDAL's HTTPS v1 Search &amp; Track metadata endpoints using the host's (or guest's)
 * authenticated OAuth token provided by {@link JamTidalBridge#nativeGetAuthTokens()}.
 */
public final class JamTidalApiClient {

    private static final String TAG = "MaterialTidalJam";
    private static final int TRACK_CACHE_MAX = 64;
    private static final Map<String, JamTrack> TRACK_CACHE =
            new LinkedHashMap<>(TRACK_CACHE_MAX, 0.75f, true);

    private JamTidalApiClient() {
    }

    public static List<JamTrack> searchTracks(String query, int limit) throws IOException {
        String q = query != null ? query.trim() : "";
        if (q.isEmpty()) {
            return Collections.emptyList();
        }
        String[] auth = safeAuthTokens();
        String accessToken = auth[0];
        String clientToken = auth[1];
        if (accessToken == null || accessToken.isEmpty()) {
            throw new IOException("No TIDAL OAuth token available");
        }
        String cc = safeCountryCode();
        int lim = Math.max(1, Math.min(50, limit));
        String url = "https://api.tidal.com/v1/search/tracks?query="
                + URLEncoder.encode(q, StandardCharsets.UTF_8.name())
                + "&limit=" + lim
                + "&countryCode=" + URLEncoder.encode(cc, StandardCharsets.UTF_8.name());

        String body = httpGet(url, accessToken, clientToken);
        if (body == null || body.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, Object> root = JamJson.parseObject(body);
        List<Object> items = JamJson.arr(root, "items");
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        List<JamTrack> out = new ArrayList<>(items.size());
        for (Object itemObj : items) {
            if (!(itemObj instanceof Map)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            JamTrack t = parseApiTrack((Map<String, Object>) itemObj);
            if (t != null && !t.trackId.isEmpty()) {
                cacheTrack(t);
                out.add(t);
            }
        }
        return out;
    }

    public static JamTrack fetchTrackDetails(String trackId) {
        if (trackId == null || trackId.trim().isEmpty()) {
            return null;
        }
        String id = trackId.trim();
        synchronized (TRACK_CACHE) {
            JamTrack cached = TRACK_CACHE.get(id);
            if (cached != null) {
                return cached;
            }
        }
        try {
            String[] auth = safeAuthTokens();
            String accessToken = auth[0];
            String clientToken = auth[1];
            if (accessToken == null || accessToken.isEmpty()) {
                return null;
            }
            String cc = safeCountryCode();
            String url = "https://api.tidal.com/v1/tracks/"
                    + URLEncoder.encode(id, StandardCharsets.UTF_8.name())
                    + "?countryCode=" + URLEncoder.encode(cc, StandardCharsets.UTF_8.name());
            String body = httpGet(url, accessToken, clientToken);
            if (body == null || body.isEmpty()) {
                return null;
            }
            Map<String, Object> obj = JamJson.parseObject(body);
            JamTrack t = parseApiTrack(obj);
            if (t != null && !t.trackId.isEmpty()) {
                cacheTrack(t);
                return t;
            }
        } catch (Throwable t) {
            Log.w(TAG, "fetchTrackDetails failed for " + id + ": " + t.getMessage());
        }
        return null;
    }

    private static JamTrack parseApiTrack(Map<String, Object> m) {
        if (m == null) {
            return null;
        }
        JamTrack t = new JamTrack();
        t.trackId = JamJson.str(m, "id", "");
        t.title = JamJson.str(m, "title", "");
        t.version = JamJson.str(m, "version", "");
        t.durationSec = JamJson.intVal(m, "duration", 0);
        t.explicit = JamJson.boolVal(m, "explicit", false);
        t.trackNumber = JamJson.intVal(m, "trackNumber", 0);
        t.volumeNumber = JamJson.intVal(m, "volumeNumber", 1);

        Map<String, Object> artist = JamJson.obj(m, "artist");
        if (artist != null) {
            t.artistId = JamJson.intVal(artist, "id", 0);
            t.artist = JamJson.str(artist, "name", "");
        }
        List<Object> artists = JamJson.arr(m, "artists");
        if (artists != null && !artists.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (Object aObj : artists) {
                if (aObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> am = (Map<String, Object>) aObj;
                    if (t.artistId == 0) {
                        t.artistId = JamJson.intVal(am, "id", 0);
                    }
                    String n = JamJson.str(am, "name", "");
                    if (!n.isEmpty()) {
                        if (names.length() > 0) names.append(", ");
                        names.append(n);
                    }
                }
            }
            if (names.length() > 0) {
                t.artist = names.toString();
            }
        }

        Map<String, Object> album = JamJson.obj(m, "album");
        if (album != null) {
            t.albumId = JamJson.intVal(album, "id", 0);
            t.album = JamJson.str(album, "title", "");
            t.coverUuid = JamJson.str(album, "cover", "");
        }

        List<Object> audioModes = JamJson.arr(m, "audioModes");
        if (audioModes != null) {
            for (Object o : audioModes) {
                if (o != null) t.audioModes.add(String.valueOf(o));
            }
        }
        Map<String, Object> mediaMeta = JamJson.obj(m, "mediaMetadata");
        if (mediaMeta != null) {
            List<Object> tags = JamJson.arr(mediaMeta, "tags");
            if (tags != null) {
                for (Object o : tags) {
                    if (o != null) t.mediaTags.add(String.valueOf(o));
                }
            }
        }
        return t;
    }

    private static void cacheTrack(JamTrack t) {
        synchronized (TRACK_CACHE) {
            TRACK_CACHE.put(t.trackId, t);
            while (TRACK_CACHE.size() > TRACK_CACHE_MAX) {
                Iterator<String> it = TRACK_CACHE.keySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                } else {
                    break;
                }
            }
        }
    }

    public static final class TidalUserProfile {
        public final int userId;
        public final String displayName;
        public final String avatarUrl;

        public TidalUserProfile(int userId, String displayName, String avatarUrl) {
            this.userId = userId;
            this.displayName = displayName != null ? displayName.trim() : "";
            this.avatarUrl = avatarUrl != null ? avatarUrl.trim() : "";
        }
    }

    public static TidalUserProfile fetchMyUserProfile() {
        String[] auth = safeAuthTokens();
        String accessToken = auth[0];
        String clientToken = auth[1];
        if (accessToken == null || accessToken.isEmpty()) {
            return null;
        }
        int userId = safeUserId();
        Map<String, Object> profileV2 = null;
        Map<String, Object> userV1 = null;

        try {
            String body = httpGet("https://api.tidal.com/v2/profiles/me", accessToken, clientToken);
            if (body != null && !body.isEmpty()) {
                profileV2 = JamJson.parseObject(body);
            }
        } catch (Throwable t) {
            Log.w(TAG, "fetchMyUserProfile v2/profiles/me failed: " + t.getMessage());
        }
        if (profileV2 == null && userId > 0) {
            try {
                String body = httpGet("https://api.tidal.com/v2/profiles/" + userId, accessToken, clientToken);
                if (body != null && !body.isEmpty()) {
                    profileV2 = JamJson.parseObject(body);
                }
            } catch (Throwable t) {
                Log.w(TAG, "fetchMyUserProfile v2/profiles/" + userId + " failed: " + t.getMessage());
            }
        }

        TidalUserProfile preliminary = parseUserProfileJson(profileV2, null, userId);
        if ((preliminary == null || preliminary.displayName.isEmpty() || preliminary.avatarUrl.isEmpty()) && userId > 0) {
            try {
                String body = httpGet("https://api.tidal.com/v1/users/" + userId, accessToken, clientToken);
                if (body != null && !body.isEmpty()) {
                    userV1 = JamJson.parseObject(body);
                }
            } catch (Throwable t) {
                Log.w(TAG, "fetchMyUserProfile v1/users/" + userId + " failed: " + t.getMessage());
            }
        }
        return parseUserProfileJson(profileV2, userV1, userId);
    }

    public static TidalUserProfile parseUserProfileJson(
            Map<String, Object> profileV2,
            Map<String, Object> userV1,
            int userId
    ) {
        String name = "";
        String avatar = "";

        if (profileV2 != null) {
            name = firstNonEmpty(
                    JamJson.str(profileV2, "name", ""),
                    JamJson.str(profileV2, "displayName", "")
            );
            Map<String, Object> picObj = JamJson.obj(profileV2, "picture");
            if (picObj != null) {
                avatar = normalizeAvatarUrl(JamJson.str(picObj, "url", ""));
            } else {
                avatar = normalizeAvatarUrl(firstNonEmpty(
                        JamJson.str(profileV2, "picture", ""),
                        JamJson.str(profileV2, "imageUrl", "")
                ));
            }
            if (userId <= 0) {
                userId = JamJson.intVal(profileV2, "userId", 0);
            }
        }

        if (userV1 != null) {
            if (name.isEmpty()) {
                String fullName = JamJson.str(userV1, "fullName", "").trim();
                String nickname = JamJson.str(userV1, "nickname", "").trim();
                String first = JamJson.str(userV1, "firstName", "").trim();
                String last = JamJson.str(userV1, "lastName", "").trim();
                String combined = (first + " " + last).trim();
                String username = JamJson.str(userV1, "username", "").trim();
                if (!fullName.isEmpty()) {
                    name = fullName;
                } else if (!nickname.isEmpty()) {
                    name = nickname;
                } else if (!combined.isEmpty()) {
                    name = combined;
                } else if (!username.isEmpty()) {
                    int at = username.indexOf('@');
                    name = at > 0 ? username.substring(0, at) : username;
                }
            }
            if (avatar.isEmpty()) {
                Map<String, Object> picObj = JamJson.obj(userV1, "picture");
                if (picObj != null) {
                    avatar = normalizeAvatarUrl(JamJson.str(picObj, "url", ""));
                } else {
                    avatar = normalizeAvatarUrl(JamJson.str(userV1, "picture", ""));
                }
            }
            if (userId <= 0) {
                userId = JamJson.intVal(userV1, "id", 0);
            }
        }

        if (name.isEmpty() && avatar.isEmpty()) {
            return null;
        }
        return new TidalUserProfile(userId, name, avatar);
    }

    private static String normalizeAvatarUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return JamModels.coverUrl(trimmed, 160);
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.trim().isEmpty()) {
            return a.trim();
        }
        if (b != null && !b.trim().isEmpty()) {
            return b.trim();
        }
        return "";
    }

    private static int safeUserId() {
        try {
            return JamTidalBridge.nativeGetUserId();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String[] safeAuthTokens() {
        try {
            String[] tokens = JamTidalBridge.nativeGetAuthTokens();
            String a = tokens != null && tokens.length > 0 ? tokens[0] : null;
            String c = tokens != null && tokens.length > 1 ? tokens[1] : null;
            return new String[]{a, c};
        } catch (Throwable t) {
            return new String[]{null, null};
        }
    }

    private static String safeCountryCode() {
        try {
            String cc = JamTidalBridge.nativeGetCountryCode();
            if (cc != null && !cc.isEmpty()) {
                return cc;
            }
        } catch (Throwable ignored) {
        }
        String def = Locale.getDefault().getCountry();
        return (def != null && !def.isEmpty()) ? def : "US";
    }

    private static String httpGet(String urlStr, String accessToken, String clientToken) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(8000);
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        if (clientToken != null && !clientToken.isEmpty()) {
            conn.setRequestProperty("X-Tidal-Token", clientToken);
        }
        conn.setRequestProperty("Accept", "application/json");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                Log.w(TAG, "TIDAL API HTTP " + code + " for " + urlStr);
                return null;
            }
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                return out.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            conn.disconnect();
        }
    }
}
