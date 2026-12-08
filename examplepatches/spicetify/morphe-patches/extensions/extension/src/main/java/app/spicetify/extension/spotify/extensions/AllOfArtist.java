package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plays every song by an artist, after the desktop All Of Artist with its defaults: from their albums,
 * singles, compilations and appearances, features included, oldest release first, each recording once
 * and from the release with the most songs that isn't a compilation. The desktop saves them as a
 * playlist; this only plays them.
 */
final class AllOfArtist extends Port {
    static final String ID = "all_of_artist";
    private static final String TITLE = "Play all songs by this artist";

    /** A song to play, from the release picked for it. */
    private static final class Pick {
        final Catalog.Song song;
        final Catalog.Album album;

        Pick(Catalog.Song song, Catalog.Album album) {
            this.song = song;
            this.album = album;
        }
    }

    AllOfArtist() {
        super(ID, "pl4neta/allOfArtist/allOfArtist.js", "All of Artist",
                "Choose Spicetify in an artist's menu to play every song by them, oldest first.");
    }

    @Override
    List<Action> artistActions(String uri) {
        return Collections.singletonList(new Action(TITLE, activity -> {
            Context app = activity.getApplicationContext();
            LibraryRead.start(activity, ID, "All of Artist", read -> play(read, app, uri));
        }));
    }

    private static LibraryRead.Found play(LibraryRead read, Context app, String artistUri) throws Exception {
        read.progress("Reading the artist");
        Catalog.Artist artist = Catalog.artist(
                read.ask(Esperanto.METADATA, "GetEntity", Esperanto.getEntity(artistUri)));
        List<Catalog.Album> albums = read.albums(artist.releases);
        albums.sort(Comparator.comparingInt(album -> album.date));
        List<String> tracks = new ArrayList<>();
        for (Catalog.Album album : albums) tracks.addAll(album.tracks);
        // Keeping only the artist's songs holds the memory down: compilations are mostly other people's.
        Map<String, Catalog.Song> songs = read.songs(tracks, song -> song.artistUris.contains(artistUri));

        Map<String, Pick> picks = new LinkedHashMap<>(); // by recording
        for (Catalog.Album album : albums) {
            for (String track : album.tracks) {
                Catalog.Song song = songs.get(track);
                if (song == null) continue;
                String recording = song.isrc == null ? track : song.isrc;
                Pick kept = picks.get(recording);
                if (kept != null) {
                    boolean better = album.type != Catalog.COMPILATION
                            && (kept.album.type == Catalog.COMPILATION || album.tracks.size() > kept.album.tracks.size());
                    if (!better) continue;
                    picks.remove(recording); // so it moves to this release's place
                }
                picks.put(recording, new Pick(song, album));
            }
        }
        if (picks.isEmpty()) return new LibraryRead.Found("Found no songs by " + artist.name, new ArrayList<>());

        List<String> order = new ArrayList<>();
        for (Pick pick : picks.values()) order.add(pick.song.uri);
        read.progress("Playing " + order.size() + " songs");
        LibraryRead.checkPlayed(Esperanto.parseResult(
                read.ask(Esperanto.CONTEXT_PLAYER, "Play", Esperanto.playOrder(artistUri, order))));

        List<LibraryRead.Row> rows = new ArrayList<>();
        int place = 0;
        for (Pick pick : picks.values()) {
            int from = place++;
            int year = pick.album.date / 10_000;
            String release = year == 0 ? pick.album.name : pick.album.name + " · " + year;
            rows.add(LibraryRead.Row.song(pick.song, pick.song.uri, release, sheet -> LibraryRead.play(app, ID,
                    Esperanto.playOrder(artistUri, order.subList(from, order.size())))));
        }
        return new LibraryRead.Found("Playing " + order.size() + (order.size() == 1 ? " song" : " songs") + " by "
                + artist.name + ", oldest first", rows);
    }
}
