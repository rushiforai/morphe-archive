package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.text.format.DateFormat;
import android.util.Log;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Which of the user's playlists have a song, after the desktop listPlaylistsWithSong: it reads each
 * playlist the user can add to, and lists those that hold the song with where and since when.
 */
final class ListPlaylistsWithSong extends Port {
    static final String ID = "list_playlists_with_song";
    private static final String TITLE = "Playlists with this song";

    ListPlaylistsWithSong() {
        super(ID, "huhridge/huh-spicetify-extensions/listPlaylistsWithSong/listPlaylistsWithSong.js", TITLE,
                "Choose Spicetify in a song's menu to see which of the playlists you can add to already have it.");
    }

    @Override
    List<Action> trackActions(String uri) {
        if (!uri.startsWith("spotify:track:")) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE,
                activity -> LibraryRead.start(activity, ID, TITLE, read -> find(read, activity, uri))));
    }

    private static LibraryRead.Found find(LibraryRead read, Activity activity, String song)
            throws IOException, InterruptedException {
        List<Library.Item> playlists = read.playlists();
        playlists.removeIf(item -> Esperanto.isLikedSongs(item.uri)); // the desktop checks playlists only
        java.text.DateFormat date = DateFormat.getMediumDateFormat(activity);
        List<LibraryRead.Row> rows = new ArrayList<>();
        int mine = 0;
        int unreadable = 0;
        for (int i = 0; i < playlists.size(); i++) {
            Library.Item playlist = playlists.get(i);
            read.progress("Reading playlist " + (i + 1) + " of " + playlists.size());
            boolean[] theirs = {false};
            int[] found = {0, 0}; // the song's number from 1, and when it was added
            try {
                read.readPlaylist(playlist.uri, (page, start) -> {
                    theirs[0] = Boolean.FALSE.equals(page.editable);
                    int at = page.uris.indexOf(song);
                    if (at >= 0) {
                        found[0] = start + at + 1;
                        found[1] = page.addedAt.get(at);
                    }
                    return !theirs[0] && at < 0;
                });
            } catch (IOException e) {
                if (!PlayerBridge.connected()) throw e;
                Log.w("Spicetify", "Couldn't read " + playlist.uri, e);
                unreadable++;
                continue;
            }
            if (theirs[0]) continue;
            mine++;
            if (found[0] == 0) continue;
            String where = "#" + found[0] + (found[1] == 0 ? "" : ", added " + date.format(new Date(found[1] * 1000L)));
            rows.add(new LibraryRead.Row(playlist.title == null ? playlist.uri : playlist.title, where, sheet -> {
                sheet.dismiss();
                Links.open(activity, ID, playlist.uri);
            }));
        }
        String message = (rows.isEmpty() ? "Not in any of the " + mine : "In " + rows.size() + " of the " + mine)
                + " playlists you can add to" + (unreadable == 0 ? "" : "; " + unreadable + " couldn't be read");
        return new LibraryRead.Found(message, rows);
    }
}
