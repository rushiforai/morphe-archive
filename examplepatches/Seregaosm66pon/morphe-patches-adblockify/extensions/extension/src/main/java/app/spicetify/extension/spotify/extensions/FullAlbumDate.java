package app.spicetify.extension.spotify.extensions;

import java.util.Collections;
import java.util.List;
import org.json.JSONObject;

/**
 * Display full Album date: the full release date of a song's album. The desktop one writes it on the
 * album's page, where Android has no menu of its own.
 */
final class FullAlbumDate extends Port {
    static final String ID = "full_album_date";
    private static final String TITLE = "Album release date";

    FullAlbumDate() {
        super(ID, "huhridge/huh-spicetify-extensions/fullAlbumDate/fullAlbumDate.js", "Display full Album date",
                "Shows the full release date of a song's album, from the Spicetify item in its menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        if (Links.id(uri, Links.TRACK) == null) return Collections.emptyList();
        return Collections.singletonList(new Action(TITLE, activity -> Links.lookUp(activity, ID, uri,
                FullAlbumDate::released,
                row -> InfoSheet.show(activity, ID, TITLE, Collections.singletonList(row)))));
    }

    private static InfoSheet.Row released(JSONObject track) throws Exception {
        JSONObject album = track.getJSONObject("album");
        String date = InfoSheet.date(album.getString("release_date"), album.optString("release_date_precision"));
        return new InfoSheet.Row(date, Links.name(album), null);
    }
}
