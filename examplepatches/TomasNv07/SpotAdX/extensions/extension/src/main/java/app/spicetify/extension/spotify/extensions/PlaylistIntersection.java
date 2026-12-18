package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The songs a list shares with another, after the desktop playlistIntersection. Its menu action picks
 * the other list from the user's playlists and Liked Songs, in place of the desktop's two steps.
 */
final class PlaylistIntersection extends Port {
    static final String ID = "playlist_intersection";
    private static final String TITLE = "Compare with a playlist";

    PlaylistIntersection() {
        super(ID, "huhridge/huh-spicetify-extensions/playlistIntersection/playlistIntersection.js",
                "Playlist intersection",
                "Choose Spicetify in a playlist's menu to see the songs it shares with another playlist.");
    }

    @Override
    List<Action> playlistActions(String uri) {
        return Collections.singletonList(new Action(TITLE, activity -> pick(activity, uri)));
    }

    private static void pick(Activity activity, String uri) {
        LibraryRead.start(activity, ID, TITLE, read -> {
            List<LibraryRead.Row> rows = new ArrayList<>();
            for (Library.Item other : read.playlists()) {
                if (Esperanto.isLikedSongs(other.uri) ? Esperanto.isLikedSongs(uri) : other.uri.equals(uri)) continue;
                String name = other.title == null ? other.uri : other.title;
                rows.add(new LibraryRead.Row(name, null, sheet -> {
                    sheet.dismiss();
                    compare(activity, uri, other.uri, name);
                }));
            }
            return new LibraryRead.Found("Pick the playlist to compare this one with", rows);
        });
    }

    private static void compare(Activity activity, String uri, String other, String name) {
        Context app = activity.getApplicationContext();
        LibraryRead.start(activity, ID, "Songs in common", read -> {
            List<String> here = read.entries(uri);
            List<String> there = read.entries(other);
            Map<String, Integer> theirs = new HashMap<>();
            for (int i = 0; i < there.size(); i++) theirs.putIfAbsent(there.get(i), i + 1);
            Map<String, Integer> common = new LinkedHashMap<>(); // each song to its number here, from 1
            for (int i = 0; i < here.size(); i++) {
                if (theirs.containsKey(here.get(i))) common.putIfAbsent(here.get(i), i + 1);
            }
            Map<String, Catalog.Song> songs = read.songs(common.keySet(), song -> true);
            List<LibraryRead.Row> rows = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : common.entrySet()) {
                String song = entry.getKey();
                rows.add(LibraryRead.Row.song(songs.get(song), song,
                        "#" + entry.getValue() + " here, #" + theirs.get(song) + " there",
                        sheet -> LibraryRead.play(app, ID, Esperanto.playContext(uri, song))));
            }
            String message = common.isEmpty() ? "No songs in common with " + name
                    : common.size() + (common.size() == 1 ? " song is" : " songs are") + " also in " + name;
            return new LibraryRead.Found(message, rows);
        });
    }
}
