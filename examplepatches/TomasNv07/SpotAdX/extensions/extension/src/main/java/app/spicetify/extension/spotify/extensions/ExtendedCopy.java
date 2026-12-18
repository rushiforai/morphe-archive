package app.spicetify.extension.spotify.extensions;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Extended copy: copies a song's, artist's or playlist's name, ID, URI or link from its menu. The
 * desktop one has no link, since desktop Spotify copies one itself, and also copies the item's data.
 */
final class ExtendedCopy extends Port {
    static final String ID = "extended_copy";

    ExtendedCopy() {
        super(ID, "Pithaya/spicetify-apps/extensions/extended-copy/dist/extended-copy.js", "Extended copy",
                "Copies a song's, artist's or playlist's name, ID, URI or link from the Spicetify item in its menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        return copies(uri, Links.TRACK);
    }

    @Override
    List<Action> artistActions(String uri) {
        return copies(uri, Links.ARTIST);
    }

    @Override
    List<Action> playlistActions(String uri) {
        return copies(uri, Links.PLAYLIST);
    }

    private static List<Action> copies(String uri, String type) {
        String id = Links.id(uri, type);
        if (id == null) return Collections.emptyList();
        // Made from the id, so it carries no tracking parameters.
        String link = "https://open.spotify.com/" + type + "/" + id;
        return Arrays.asList(
                new Action("Copy name", activity -> Links.lookUp(activity, ID, uri, Links::name,
                        name -> Links.copy(activity, ID, name))),
                new Action("Copy ID", activity -> Links.copy(activity, ID, id)),
                new Action("Copy URI", activity -> Links.copy(activity, ID, uri)),
                new Action("Copy link", activity -> Links.copy(activity, ID, link)));
    }
}
