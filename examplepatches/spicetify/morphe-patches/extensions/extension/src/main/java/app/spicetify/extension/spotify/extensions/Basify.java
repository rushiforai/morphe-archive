package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Basify, after the Phonkers Base Organization's desktop extension, English edition: skips songs by an
 * artist Phonkersbase labels blocked (or, if the user chooses, warning or unknown), and, with blocked,
 * songs whose album's label or copyright names one of Basify's blocked distributors.
 * <p>
 * Desktop asks Phonkersbase about each song's artists. Here every labelled artist is fetched instead,
 * so what plays never leaves the phone. Distributors come from Basify's own source file.
 */
final class Basify extends Skips.Rule {
    static final String ID = "basify";
    static final String ARTISTS_URL = "https://api.phonkersbase.com/api/v1/artist/all?limit=200&label=";
    static final String DISTRIBUTORS_URL =
            "https://raw.githubusercontent.com/Phonkers-Base-Organization/Basify/main/src/constants/distributors.js";
    private static final int PAGE = 200; // the most the API gives at once
    private static final int MOST_PER_LABEL = 50_000;
    private static final int REMEMBERED_ALBUMS = 200;
    /** Each filter: its Phonkersbase label, its row's title and description, and what a skip says. */
    private static final String[][] FILTERS = {
            {"blocked", "Blocked", "Blocked artists, and songs from blocked distributors", "is blocked"},
            {"warning", "Warning", "Artists Phonkersbase says to be careful with", "has a warning"},
            {"unknown", "Unknown origin", "Artists whose country of origin isn't confirmed", "has an unconfirmed origin"},
    };

    final SkipList list = new SkipList(ID, 24 * 60 * 60 * 1000L, Basify::download);
    /** Each album asked about: the blocked distributor it names, "" for none, or null while asking. */
    private final Map<String, String> albums = new LinkedHashMap<String, String>() { // guarded by itself
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > REMEMBERED_ALBUMS;
        }
    };

    Basify() {
        super(ID, "Phonkers-Base-Organization/Basify/Basify.js", "Basify",
                "Skip artists and distributors that Phonkersbase lists as blocked, and others you choose.", true);
    }

    /** The labelled artists as "a:id" with "labels name", and the distributors as "d:" and their compared form. */
    static Map<String, String> download(SkipList.Fetch fetch) throws Exception {
        Map<String, String> list = new HashMap<>();
        for (String[] filter : FILTERS) {
            for (int offset = 0, total = 1; offset < total; offset += PAGE) {
                JSONObject page = new JSONObject(fetch.get(ARTISTS_URL + filter[0] + "&offset=" + offset));
                total = Math.min(page.getJSONObject("info").getInt("total"), MOST_PER_LABEL);
                JSONArray artists = page.getJSONArray("items");
                for (int i = 0; i < artists.length(); i++) {
                    JSONObject artist = artists.getJSONObject(i);
                    // org.json's optString turns a JSON null into "null".
                    String id = artist.isNull("spotifyId") ? "" : artist.optString("spotifyId");
                    if (id.isEmpty()) continue;
                    String known = list.get("a:" + id);
                    String name = artist.isNull("name") ? "" : artist.optString("name");
                    list.put("a:" + id, known == null ? filter[0] + " " + name : filter[0] + "," + known);
                }
            }
        }
        if (list.isEmpty()) throw new IOException("Phonkersbase listed no artists");
        // One quoted name a line; a commented-out line doesn't start with the quote.
        Matcher line = Pattern.compile("(?m)^\\s*\"([^\"\\r\\n]+)\"\\s*,?\\s*(//.*)?$").matcher(fetch.get(DISTRIBUTORS_URL));
        int artists = list.size();
        while (line.find()) {
            String compared = normalize(line.group(1));
            // Matching is by substring, so a form this short would be inside almost any credit line.
            if (compared.length() > 2) list.put("d:" + compared, line.group(1));
        }
        if (list.size() == artists) throw new IOException("Found no distributors in Basify's list");
        return list;
    }

    /** Desktop's comparison form: lower case, without the copyright signs, years or punctuation. */
    static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[©℗]", "").replaceAll("\\b\\d{4}\\b", "")
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    /** The first blocked distributor one of the album's credit lines names, or "". */
    static String named(List<String> credits, Map<String, String> list) {
        for (String credit : credits) {
            String compared = normalize(credit);
            for (Map.Entry<String, String> entry : list.entrySet()) {
                if (entry.getKey().startsWith("d:") && compared.contains(entry.getKey().substring(2))) {
                    return entry.getValue();
                }
            }
        }
        return "";
    }

    @Override
    String reason(Context context, Esperanto.PlayerState state) {
        SharedPreferences preferences = Extensions.preferences(context);
        Map<String, String> skips = new HashMap<>(); // each label that's on, with what a skip says
        for (String[] filter : FILTERS) if (on(preferences, filter[0])) skips.put(filter[0], filter[3]);
        if (skips.isEmpty()) return null;
        Map<String, String> entries = list.entries(context);
        if (entries == null || state.title == null) return Skips.UNDECIDED;
        for (String uri : state.artistUris) {
            String entry = entries.get("a:" + SkipList.id(uri));
            if (entry == null) continue;
            int space = entry.indexOf(' ');
            for (String label : entry.substring(0, space).split(",")) {
                if (skips.containsKey(label)) return entry.substring(space + 1) + " " + skips.get(label);
            }
        }
        String album = state.albumUri;
        if (!skips.containsKey("blocked") || album == null || !album.startsWith("spotify:album:")) return null;
        String distributor = distributor(album, entries);
        if (distributor == null) return Skips.UNDECIDED;
        return distributor.isEmpty() ? null : "distributor " + distributor + " is blocked";
    }

    /** The blocked distributor {@code album} names, "" for none, or null while its metadata is on its way. */
    private String distributor(String album, Map<String, String> entries) {
        synchronized (albums) {
            if (albums.containsKey(album)) return albums.get(album);
            albums.put(album, null);
        }
        PlayerBridge.call(Esperanto.METADATA, "GetEntity", Esperanto.getEntity(album), RandomSong.step(
                body -> answered(album, named(Esperanto.parseAlbumCredits(body), entries)),
                (reason, e) -> {
                    Log.w("Spicetify", "Couldn't read the album's label: " + reason, e);
                    answered(album, "");
                }));
        return null;
    }

    private void answered(String album, String distributor) {
        synchronized (albums) {
            albums.put(album, distributor);
        }
        Skips.retry();
    }

    private static boolean on(SharedPreferences preferences, String label) {
        return preferences.getBoolean(ID + ":" + label, "blocked".equals(label));
    }

    @Override
    void onSwitch(Context context, boolean on) {
        if (on && Extensions.isOn(context, ID)) list.entries(context); // fetch before the first song needs it
        super.onSwitch(context, on);
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        SharedPreferences preferences = Extensions.preferences(rows.getContext());
        list.rows(rows, whileOn, "Artists from Phonkersbase (api.phonkersbase.com), distributors from Basify on"
                + " GitHub. Updated daily, about 4 MB.");
        for (String[] filter : FILTERS) {
            SpotifyStyle.toggleRow(rows, filter[1], filter[2], on(preferences, filter[0]),
                    (button, checked) -> Skips.tap(ID, () -> {
                        preferences.edit().putBoolean(ID + ":" + filter[0], checked).apply();
                        Skips.again();
                    }));
        }
    }
}
