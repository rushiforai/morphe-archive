package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * SkipStats, after huhridge's desktop {@code skipStats.js}: counts the songs the user leaves early,
 * for each song, its album and the playlist it played from. As on desktop, a playlist's menu lists
 * which of its songs have been skipped. Desktop's auto-skip after so many skips isn't ported.
 */
final class SkipStats extends Port {
    static final String ID = "skip_stats";
    /** Songs, albums and playlists together; past it the one skipped longest ago goes. */
    static final LocalData COUNTS = new LocalData(ID, 3000, true);
    private static final String SKIPS = "skips";
    private static final String NAME = "name";
    private static final String BY = "by";
    private static final int LISTED = 50;
    private static final int PAGE = 500;

    SkipStats() {
        super(ID, "huhridge/huh-spicetify-extensions/skipStats/skipStats.js", "SkipStats",
                "Count the songs you skip, by song, album and playlist. A playlist's menu shows its skipped songs."
                        + " Auto-skips don't count.");
    }

    @Override
    void onSwitch(Context context, boolean on) {
        Plays.switched(context, false);
    }

    /** One skip of {@code song} by the user. */
    static void count(Context context, Esperanto.PlayerState song) throws JSONException {
        add(context, song.trackUri, song.title, song.artistName);
        if (song.albumUri != null && song.albumUri.startsWith("spotify:album:")) {
            add(context, song.albumUri, song.albumName, null);
        }
        String list = song.contextUri;
        if (list != null && Esperanto.isLikedSongs(list)) {
            add(context, Esperanto.LIKED_SONGS, "Liked Songs", null);
        } else if (list != null && list.startsWith("spotify:playlist:")) {
            add(context, list, song.contextName, null);
        }
        Extensions.status(ID, "Counted a skip of " + (song.title == null ? "a song" : song.title));
    }

    private static void add(Context context, String uri, String name, String by) throws JSONException {
        JSONObject old = COUNTS.get(context, uri);
        JSONObject entry = new JSONObject().put(SKIPS, old == null ? 1 : old.optInt(SKIPS) + 1);
        // A state without the name keeps the one an earlier skip gave. put leaves out a null.
        entry.put(NAME, name != null || old == null ? name : old.opt(NAME));
        entry.put(BY, by);
        COUNTS.put(context, uri, entry);
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout stats = SpotifyStyle.column(rows.getContext());
        rows.addView(stats);
        draw(stats);
    }

    private static void draw(LinearLayout stats) {
        Context context = stats.getContext();
        stats.removeAllViews();
        Map<String, JSONObject> all = COUNTS.all(context);
        listRow(stats, "Most skipped songs", "song", ranked(all,
                uri -> !uri.startsWith("spotify:album:") && !uri.startsWith("spotify:playlist:")));
        listRow(stats, "Playlists you skip in", "playlist", ranked(all, uri -> uri.startsWith("spotify:playlist:")));
        listRow(stats, "Most skipped albums", "album", ranked(all, uri -> uri.startsWith("spotify:album:")));
        LocalData.clearRow(stats, ID, "Clear skip stats", "Every skip counted so far will be forgotten.", () -> {
            COUNTS.clear(context);
            draw(stats);
        });
    }

    private static void listRow(LinearLayout stats, String title, String noun, List<JSONObject> entries) {
        Context context = stats.getContext();
        SpotifyStyle.actionRow(stats, title, LocalData.count(entries.size(), noun), view -> Skips.tap(ID,
                () -> show(context, title, entries.isEmpty() ? "No skips counted yet." : null, entries)));
    }

    /** The entries of the uris {@code wanted}, most skips first, and the latest first among equals. */
    private static List<JSONObject> ranked(Map<String, JSONObject> all, Predicate<String> wanted) {
        List<JSONObject> found = new ArrayList<>();
        for (Map.Entry<String, JSONObject> entry : all.entrySet()) {
            if (wanted.test(entry.getKey())) found.add(entry.getValue());
        }
        Collections.reverse(found);
        found.sort((a, b) -> b.optInt(SKIPS) - a.optInt(SKIPS)); // a stable sort
        return found;
    }

    private static void show(Context context, String title, String message, List<JSONObject> entries) {
        SpotifySheet sheet = new SpotifySheet(context, title, message);
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        for (JSONObject entry : entries.subList(0, Math.min(LISTED, entries.size()))) {
            String by = entry.optString(BY);
            SpotifyStyle.infoRow(rows, entry.optString(NAME, "Unnamed"),
                    LocalData.count(entry.optInt(SKIPS), "skip") + (by.isEmpty() ? "" : " · " + by));
        }
        sheet.scrolling(rows).secondary("Close").show();
    }

    @Override
    List<Action> playlistActions(String uri) {
        return Collections.singletonList(new Action("See skip stats",
                activity -> read(activity, uri, new ArrayList<>(), RandomSong.LOADING_RETRIES)));
    }

    /** Lists the playlist's songs on the bridge thread, a page at a time as Shuffle+ does, then shows them. */
    private static void read(Activity activity, String playlist, List<String> uris, int retries) {
        byte[] request = Esperanto.playlistGet(playlist, uris.size(), PAGE);
        PlayerBridge.call(Esperanto.PLAYLIST, "Get", request, RandomSong.step(body -> {
            Esperanto.PlaylistPage page = Esperanto.parsePlaylistGet(body);
            if (page.loading && retries > 0) {
                PlayerBridge.postDelayed(() -> read(activity, playlist, uris, retries - 1),
                        RandomSong.LOADING_RETRY_MILLIS);
                return;
            }
            uris.addAll(page.uris);
            if (!page.uris.isEmpty() && uris.size() < page.length) {
                read(activity, playlist, uris, retries);
                return;
            }
            Set<String> songs = new HashSet<>(uris);
            activity.runOnUiThread(() -> Skips.tap(ID, () -> showPlaylist(activity, playlist, songs)));
        }, (reason, e) -> RandomSong.tell(activity, ID, "Couldn't read the playlist: " + reason)));
    }

    private static void showPlaylist(Activity activity, String playlist, Set<String> songs) {
        Map<String, JSONObject> all = COUNTS.all(activity);
        JSONObject counted = all.get(playlist);
        List<JSONObject> skipped = ranked(all, songs::contains);
        String message = (counted == null ? "No skips" : LocalData.count(counted.optInt(SKIPS), "skip"))
                + " while playing it. " + (skipped.isEmpty() ? "You haven't skipped any of its songs."
                : "Below are its songs you've skipped, wherever they played.");
        show(activity, "Skip stats", message, skipped);
    }
}
