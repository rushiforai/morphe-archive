package app.ayham.extension.music.automix;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * A playlist's songs in its order (analyse-queue.md rule 1, for best-mix.md rule 9.1): its own pages
 * through YouTube Music's browse API, 100 songs a page, up to 10,000 songs. With the app's sign-in
 * (Morphe's AuthUtils, as the app sends it) a private playlist reads too; without one, a public one.
 * Songs greyed out there (not playable here) are left out. Radios and mixes (RD...) have no end: none.
 */
final class PlaylistSongs {
    private static final String TAG = "AyhamBestMix";
    private static final String AUTH = "app.morphe.extension.shared.innertube.utils.AuthUtils";
    /** 10,000 songs at 100 a page. */
    static final int MAX_PAGES = 100;

    private PlaylistSongs() {
    }

    /** One page: its songs (greyed out ones left out) and the next page's token, or null. */
    static final class Page {
        final List<String> ids = new ArrayList<>();
        /** Each song's {title, artist} as the playlist lists it (Best Mix's Apple lookups). */
        final Map<String, String[]> names = new java.util.HashMap<>();
        String next;
        /** A nextContinuationData token: the playlist shelf's next part in older pages, but also the section
         *  list's (the suggestions under the playlist, no songs); the shelf's continuationCommand wins. */
        String nextData;
        int greyed;
        /** The greyed out songs (not playable here: left out of Best Mix and Analyse the queue). */
        final List<String> greyedIds = new ArrayList<>();
        /** Every row's song in the page's order, greyed out ones too (the player's playlist index counts them). */
        final List<String> rows = new ArrayList<>();
    }

    /** A playlist with an end: not a radio or a mix (RD...), and not a song played on its own. */
    static boolean listed(String playlistId) {
        return playlistId != null && !playlistId.isEmpty() && !playlistId.startsWith("RD");
    }

    /** The browse id of a playlist's page. */
    static String browseId(String playlistId) {
        return playlistId.startsWith("VL") ? playlistId : "VL" + playlistId;
    }

    /**
     * A browse answer read: every listed song (musicResponsiveListItemRenderer's playlistItemData),
     * in order, and the last continuation token. The shape differs between clients and pages: the
     * walk looks for the renderers wherever they are.
     */
    @SuppressWarnings("unchecked")
    static Page parse(Object json) {
        Page p = new Page();
        walk(json, p);
        if (p.next == null) p.next = p.nextData;
        return p;
    }

    @SuppressWarnings("unchecked")
    private static void walk(Object o, Page p) {
        if (o instanceof Map) {
            Map<String, Object> m = (Map<String, Object>) o;
            Object item = m.get("musicResponsiveListItemRenderer");
            if (item instanceof Map) {
                Map<String, Object> r = (Map<String, Object>) item;
                Object data = r.get("playlistItemData");
                String id = data instanceof Map ? str(((Map<String, Object>) data).get("videoId")) : null;
                boolean greyed = String.valueOf(r.get("musicItemRendererDisplayPolicy")).contains("GREY_OUT");
                if (id != null) p.rows.add(id);
                if (id != null && greyed) {
                    p.greyed++;
                    p.greyedIds.add(id);
                } else if (id != null) {
                    p.ids.add(id);
                    p.names.put(id, new String[]{column(r, 0), column(r, 1)});
                }
                return;
            }
            Object cmd = m.get("continuationCommand");
            if (cmd instanceof Map && str(((Map<String, Object>) cmd).get("token")) != null) p.next = str(((Map<String, Object>) cmd).get("token"));
            Object next = m.get("nextContinuationData");
            if (next instanceof Map && str(((Map<String, Object>) next).get("continuation")) != null) p.nextData = str(((Map<String, Object>) next).get("continuation"));
            for (Object v : m.values()) walk(v, p);
        } else if (o instanceof List) {
            for (Object v : (List<Object>) o) walk(v, p);
        }
    }

    /** The first text run of flex column [k] (0: the title, 1: the artist), or null. */
    @SuppressWarnings("unchecked")
    private static String column(Map<String, Object> r, int k) {
        try {
            Object cols = r.get("flexColumns");
            Map<String, Object> col = (Map<String, Object>) ((Map<String, Object>) ((List<Object>) cols).get(k)).get("musicResponsiveListItemFlexColumnRenderer");
            List<Object> runs = (List<Object>) ((Map<String, Object>) col.get("text")).get("runs");
            return str(((Map<String, Object>) runs.get(0)).get("text"));
        } catch (Throwable t) {
            return null;
        }
    }

    private static String str(Object o) {
        return o instanceof String && !((String) o).isEmpty() ? (String) o : null;
    }

    /**
     * The songs of [playlistId] in its order, each once (their titles and artists into [names]); null
     * when its pages can't be read. On a worker thread. The greyed out songs (not playable here) go
     * into [notPlayable] when given, and the row at [dropRow] (the player's playlist index: greyed out
     * rows count) is left out, -1: none.
     */
    static List<String> fetch(String playlistId, Map<String, String[]> names, java.util.Set<String> notPlayable, int dropRow) {
        if (!listed(playlistId)) return null;
        Map<String, String> auth = authHeaders();
        boolean signedIn = signedIn(auth);
        // signed in: the app's own client and sign-in (a private playlist too); else the web player's, public only
        java.util.Set<String> grey = new java.util.HashSet<>();
        List<String> ids = signedIn ? pages(playlistId, true, auth, names, grey, dropRow) : null;
        if (ids == null || ids.isEmpty()) {
            grey.clear();
            ids = pages(playlistId, false, null, names, grey, dropRow);
        }
        if (notPlayable != null) notPlayable.addAll(grey);
        return ids == null || ids.isEmpty() ? null : ids; // an empty read (a queue id YT ties to no page): none
    }

    /** The app's sign-in headers carry an Authorization (a key there with no value: not signed in). */
    static boolean signedIn(Map<String, String> auth) {
        String a = auth != null ? auth.get("Authorization") : null;
        return a != null && !a.isEmpty();
    }

    /**
     * The read ends after page [i] (read with [token]): no next page, the same token again, or a page
     * with no rows at all. A page whose every song is greyed out has rows: the read goes on.
     */
    static boolean lastPage(Page p, String token, int i) {
        return p.next == null || p.next.equals(token) || p.rows.isEmpty() && i > 0;
    }

    /** One page's rows taken:[row] counts every row so far; greyed out ones into [grey], the one at [dropRow] left out. */
    static void take(Page p, int[] row, int dropRow, LinkedHashSet<String> out, java.util.Set<String> grey) {
        java.util.Set<String> greyed = new java.util.HashSet<>(p.greyedIds);
        for (String id : p.rows) {
            boolean drop = row[0]++ == dropRow;
            if (greyed.contains(id)) grey.add(id);
            else if (!drop) out.add(id);
        }
    }

    private static List<String> pages(String playlistId, boolean app, Map<String, String> auth, Map<String, String[]> names,
                                      java.util.Set<String> grey, int dropRow) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        String token = null;
        int greyed = 0;
        int[] row = {0};
        try {
            for (int i = 0; i < MAX_PAGES; i++) {
                Page p = parse(Json.parse(post(app, auth, browseId(playlistId), token)));
                take(p, row, dropRow, out, grey);
                names.putAll(p.names);
                greyed += p.greyed;
                if (lastPage(p, token, i)) break;
                token = p.next;
            }
        } catch (Throwable t) {
            // (the class only: a network error's message can carry hosts or parts of the answer)
            Log.w(TAG, "playlist " + (app ? "(app client)" : "(web client)") + " not read: " + t.getClass().getSimpleName());
            return out.isEmpty() ? null : new ArrayList<>(out);
        }
        Log.i(TAG, "playlist " + playlistId.substring(0, Math.min(4, playlistId.length())) + "… read " + (app ? "with the app's sign-in" : "as a guest") + ": " + out.size() + " songs" + (greyed > 0 ? ", " + greyed + " not playable here" : ""));
        return new ArrayList<>(out);
    }

    private static String post(boolean app, Map<String, String> auth, String browseId, String token) throws Exception {
        Map<String, Object> client = new java.util.LinkedHashMap<>();
        if (app) {
            client.put("clientName", "ANDROID_MUSIC");
            client.put("clientVersion", appVersion());
            client.put("androidSdkVersion", android.os.Build.VERSION.SDK_INT);
        } else {
            client.put("clientName", "WEB_REMIX");
            client.put("clientVersion", "1.20251101.01.00");
        }
        client.put("hl", "en");
        // where the phone is: YT greys out the songs it can't play there by it (rule 9.1)
        client.put("gl", gl());
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("context", java.util.Collections.singletonMap("client", client));
        if (token == null) body.put("browseId", browseId);
        else body.put("continuation", token);
        String host = app ? "youtubei.googleapis.com" : "music.youtube.com";
        HttpURLConnection h = (HttpURLConnection) new URL("https", host, "/youtubei/v1/browse?prettyPrint=false").openConnection();
        try {
            h.setConnectTimeout(8000);
            h.setReadTimeout(15000);
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/json");
            if (app && auth != null) {
                for (Map.Entry<String, String> e : auth.entrySet()) if (e.getValue() != null && !e.getValue().isEmpty()) h.setRequestProperty(e.getKey(), e.getValue());
                h.setRequestProperty("User-Agent", "com.google.android.apps.youtube.music/" + appVersion() + " (Linux; U; Android " + android.os.Build.VERSION.RELEASE + ") gzip");
            }
            try (OutputStream out = h.getOutputStream()) {
                out.write(Json.write(body).getBytes(StandardCharsets.UTF_8));
            }
            int code = h.getResponseCode();
            if (code != 200) throw new java.io.IOException("HTTP " + code);
            try (InputStream in = h.getInputStream()) {
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                for (int n; (n = in.read(buf)) > 0; ) {
                    b.write(buf, 0, n);
                    if (b.size() > 16 * 1024 * 1024) throw new java.io.IOException("page too large");
                }
                return b.toString("UTF-8");
            }
        } finally {
            h.disconnect();
        }
    }

    /** The country YT is asked for: the mobile network's, else the SIM's, else the language setting's, else US. */
    private static String gl() {
        String network = null, sim = null;
        try {
            android.content.Context c = Automix.context();
            android.telephony.TelephonyManager tm = c == null ? null
                    : (android.telephony.TelephonyManager) c.getSystemService(android.content.Context.TELEPHONY_SERVICE);
            if (tm != null) {
                network = tm.getNetworkCountryIso();
                sim = tm.getSimCountryIso();
            }
        } catch (Throwable t) {
            // no telephony (a tablet, the tests): the next ones
        }
        String locale = null;
        try {
            locale = java.util.Locale.getDefault().getCountry();
        } catch (Throwable t) {
            // none
        }
        return country(network, sim, locale);
    }

    /** The first two-letter country of [network], [sim] and [locale], upper case; else "US". */
    static String country(String... candidates) {
        for (String s : candidates) {
            if (s == null) continue;
            String c = s.trim();
            if (c.length() == 2 && Character.isLetter(c.charAt(0)) && Character.isLetter(c.charAt(1))) return c.toUpperCase(java.util.Locale.ROOT);
        }
        return "US";
    }

    /** Morphe's AuthUtils request headers (Authorization, visitor id, page id), or null without them. */
    @SuppressWarnings("unchecked")
    private static Map<String, String> authHeaders() {
        try {
            return (Map<String, String>) Class.forName(AUTH).getMethod("getRequestHeader").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String appVersion() {
        try {
            android.content.Context c = Automix.context();
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "9.30.53";
        }
    }
}
