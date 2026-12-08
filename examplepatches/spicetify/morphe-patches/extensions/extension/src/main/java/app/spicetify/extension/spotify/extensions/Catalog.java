package app.spicetify.extension.spotify.extensions;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What the library tools read from Spotify's metadata service: its {@code MultigetEntity} and
 * {@code GetEntity} answers, both {@code {1 item*: MetadataItem{2 artist, 3 album, 4 track}}}. The
 * extensions patch checks the field numbers against the APK.
 */
final class Catalog {
    /** {@code Album.type} of a compilation. */
    static final int COMPILATION = 3;

    /** {@code Track{1 gid, 2 name, 3 album, 4 artist*, 7 duration (sint32, ms), 10 external_id*}}. */
    static final class Song {
        String uri;
        String name = "";
        final List<String> artists = new ArrayList<>();
        final List<String> artistUris = new ArrayList<>();
        String album = "";
        long millis;
        /** The recording's code, the same on each release of it, or null. */
        String isrc;
    }

    /** {@code Album{1 gid, 2 name, 4 type, 6 date, 11 disc*}}. */
    static final class Album {
        String uri;
        String name = "";
        int type;
        /** Its release date as yyyymmdd, or 0 when it has none. */
        int date;
        final List<String> tracks = new ArrayList<>();
    }

    /** {@code Artist{2 name, 5 album_group*, 6 single_group*, 7 compilation_group*, 8 appears_on_group*}}. */
    static final class Artist {
        String name = "";
        /** Its releases' URIs: albums, singles, compilations and appearances, in that order. */
        final Set<String> releases = new LinkedHashSet<>();
    }

    private Catalog() {}

    /** {@code MultiRequest{1 uris*}}. */
    static byte[] multiget(List<String> uris) {
        Wire.Writer request = new Wire.Writer();
        for (String uri : uris) request.string(1, uri);
        return request.toByteArray();
    }

    static List<Song> songs(byte[] answer) throws IOException {
        List<Song> songs = new ArrayList<>();
        for (Wire.Reader track : items(answer, 4)) songs.add(song(track));
        return songs;
    }

    static List<Album> albums(byte[] answer) throws IOException {
        List<Album> albums = new ArrayList<>();
        for (Wire.Reader album : items(answer, 3)) albums.add(album(album));
        return albums;
    }

    static Artist artist(byte[] answer) throws IOException {
        List<Wire.Reader> found = items(answer, 2);
        if (found.isEmpty()) throw new IOException("Spotify knows no such artist");
        Wire.Reader reader = found.get(0);
        Artist artist = new Artist();
        while (reader.next()) {
            switch (reader.field()) {
                case 2:
                    artist.name = reader.string();
                    break;
                case 5:
                case 6:
                case 7:
                case 8:
                    // A group holds the versions of one release; the first is the one Spotify shows.
                    Wire.Reader group = reader.message();
                    while (group.next()) {
                        if (group.field() != 1) {
                            group.skip();
                            continue;
                        }
                        String gid = named(group.message())[0];
                        if (gid != null) artist.releases.add("spotify:album:" + gid);
                        break;
                    }
                    break;
                default:
                    reader.skip();
            }
        }
        return artist;
    }

    /** A local file's song from its URI, {@code spotify:local:artist:album:title:seconds}, or null. */
    static Song local(String uri) {
        String[] parts = uri.split(":", -1);
        if (parts.length != 6 || !"local".equals(parts[1])) return null;
        try {
            Song song = new Song();
            song.uri = uri;
            song.artists.add(URLDecoder.decode(parts[2], "UTF-8"));
            song.album = URLDecoder.decode(parts[3], "UTF-8");
            song.name = URLDecoder.decode(parts[4], "UTF-8");
            song.millis = Long.parseLong(parts[5]) * 1000;
            return song;
        } catch (UnsupportedEncodingException | IllegalArgumentException unreadable) {
            return null;
        }
    }

    private static List<Wire.Reader> items(byte[] answer, int kind) throws IOException {
        List<Wire.Reader> found = new ArrayList<>();
        Wire.Reader response = new Wire.Reader(answer);
        while (response.next()) {
            if (response.field() != 1) {
                response.skip();
                continue;
            }
            Wire.Reader item = response.message();
            while (item.next()) {
                if (item.field() == kind) found.add(item.message());
                else item.skip();
            }
        }
        return found;
    }

    private static Song song(Wire.Reader track) throws IOException {
        Song song = new Song();
        while (track.next()) {
            switch (track.field()) {
                case 1:
                    song.uri = "spotify:track:" + Esperanto.base62(track.bytes());
                    break;
                case 2:
                    song.name = track.string();
                    break;
                case 3:
                    song.album = named(track.message())[1];
                    break;
                case 4:
                    String[] artist = named(track.message());
                    song.artists.add(artist[1]);
                    if (artist[0] != null) song.artistUris.add("spotify:artist:" + artist[0]);
                    break;
                case 7:
                    song.millis = zigzag(track.varint());
                    break;
                case 10:
                    externalId(track.message(), song);
                    break;
                default:
                    track.skip();
            }
        }
        return song;
    }

    private static Album album(Wire.Reader reader) throws IOException {
        Album album = new Album();
        while (reader.next()) {
            switch (reader.field()) {
                case 1:
                    album.uri = "spotify:album:" + Esperanto.base62(reader.bytes());
                    break;
                case 2:
                    album.name = reader.string();
                    break;
                case 4:
                    album.type = (int) reader.varint();
                    break;
                case 6:
                    album.date = date(reader.message());
                    break;
                case 11:
                    Esperanto.readDisc(reader.message(), album.tracks);
                    break;
                default:
                    reader.skip();
            }
        }
        return album;
    }

    /** The base62 id, or null without one, and the name of an {@code {1 gid, 2 name}} message. */
    private static String[] named(Wire.Reader entity) throws IOException {
        String[] named = {null, ""};
        while (entity.next()) {
            if (entity.field() == 1) named[0] = Esperanto.base62(entity.bytes());
            else if (entity.field() == 2) named[1] = entity.string();
            else entity.skip();
        }
        return named;
    }

    /** {@code ExternalId{1 type, 2 id}}: keeps an ISRC. */
    private static void externalId(Wire.Reader external, Song song) throws IOException {
        String type = "";
        String id = "";
        while (external.next()) {
            if (external.field() == 1) type = external.string();
            else if (external.field() == 2) id = external.string();
            else external.skip();
        }
        if ("isrc".equalsIgnoreCase(type) && !id.isEmpty()) song.isrc = id;
    }

    /** {@code Date{1 year, 2 month, 3 day}}, each a sint32. */
    private static int date(Wire.Reader date) throws IOException {
        long[] parts = new long[3];
        while (date.next()) {
            if (date.field() >= 1 && date.field() <= 3) parts[date.field() - 1] = zigzag(date.varint());
            else date.skip();
        }
        return (int) (parts[0] * 10_000 + parts[1] * 100 + parts[2]);
    }

    /** A sint32 or sint64 as protobuf sends it. */
    private static long zigzag(long value) {
        return (value >>> 1) ^ -(value & 1);
    }
}
