package app.spicetify.extension.spotify.extensions;

import java.util.List;

/**
 * Image opener: opens a song's or playlist's cover, or an artist's picture, at its largest size. The
 * desktop one also opens an artist's banner and gallery, which the Web API doesn't give.
 */
final class ImageOpener extends Port {
    static final String ID = "image_opener";
    private static final String COVER = "Open cover image";

    ImageOpener() {
        super(ID, "Resxt/Spicetify-Extensions/image-opener/dist/image-opener.js", "Image opener",
                "Opens a song's or playlist's cover, or an artist's picture, from the Spicetify item in its menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        return Links.opens(ID, uri, Links.TRACK, COVER,
                track -> Links.image(track.getJSONObject("album").optJSONArray("images")));
    }

    @Override
    List<Action> artistActions(String uri) {
        return Links.opens(ID, uri, Links.ARTIST, "Open artist image",
                artist -> Links.image(artist.optJSONArray("images")));
    }

    @Override
    List<Action> playlistActions(String uri) {
        return Links.opens(ID, uri, Links.PLAYLIST, COVER,
                playlist -> Links.image(playlist.optJSONArray("images")));
    }
}
