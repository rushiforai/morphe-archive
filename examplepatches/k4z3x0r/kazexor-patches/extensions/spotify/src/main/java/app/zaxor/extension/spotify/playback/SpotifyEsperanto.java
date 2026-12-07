// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyEsperanto.java
// Java / Android API 26+ / Protobuf request builders & state parsers for Spotify Esperanto services
// Derived from spicetify/morphe-patches, farbener/shuffle-plus-spotify & DesmondNdunda/Nightwave (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class SpotifyEsperanto {

    public static final String CONTEXT_PLAYER = "spotify.player.esperanto.proto.ContextPlayer";
    public static final String PLAYLIST = "spotify.playlist_esperanto.proto.PlaylistDataService";
    public static final String METADATA = "spotify.metadata_esperanto.proto.ClassicMetadataService";
    public static final String YOUR_LIBRARY = "spotify.your_library_esperanto.proto.YourLibraryService";
    public static final String LIKED_SONGS = "spotify:playlist:37i9dQZF1F5p3rmiWPIYgZ";

    public static final int OK = 0;
    public static final int FORBIDDEN = 1;

    private static final String BASE62_ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private SpotifyEsperanto() {
    }

    public static final class PlayerState {
        public String contextUri;
        public String trackUri;
        public String trackUid;
        public String trackTitle;
        public String artistName;
        public String mediaType;
        public String queueRevision;
        public final List<String> artistUris = new ArrayList<>();
        public boolean advertisement;
        public boolean episode;
        public boolean explicit;
        public boolean paused;
        public boolean repeatingTrack;
        public long durationMs;
        public long positionMs;
        public long parsedAtMonoMs;

        public long currentPositionMs() {
            return currentPositionMs(System.nanoTime() / 1_000_000L);
        }

        public long currentPositionMs(long nowMonoMs) {
            if (paused) return Math.max(0L, positionMs);
            long elapsed = Math.max(0L, nowMonoMs - parsedAtMonoMs);
            long est = Math.max(0L, positionMs) + elapsed;
            return durationMs > 0L ? Math.min(durationMs, est) : est;
        }
    }

    public static final class PlaylistPage {
        public final List<String> uris = new ArrayList<>();
        public int length;
        public boolean loading;
    }

    public static boolean isLikedSongs(String contextUri) {
        return contextUri != null && (LIKED_SONGS.equals(contextUri)
                || contextUri.startsWith("spotify:user:") && contextUri.endsWith(":collection"));
    }

    public static PlayerState parseState(byte[] contextPlayerState) throws IOException {
        PlayerState state = new PlayerState();
        SpotifyWire.Reader reader = new SpotifyWire.Reader(contextPlayerState);
        while (reader.next()) {
            switch (reader.field()) {
                case 2:
                    state.contextUri = reader.string();
                    break;
                case 7:
                    readProvidedTrack(reader.message(), state);
                    break;
                case 10:
                    state.positionMs = reader.varint();
                    break;
                case 11:
                    state.durationMs = reader.varint();
                    break;
                case 13:
                    state.paused = reader.varint() != 0L;
                    break;
                case 18:
                    readOptions(reader.message(), state);
                    break;
                case 25:
                    state.queueRevision = reader.string();
                    break;
                default:
                    reader.skip();
            }
        }
        state.parsedAtMonoMs = System.nanoTime() / 1_000_000L;
        return state;
    }

    private static void readOptions(SpotifyWire.Reader options, PlayerState state) throws IOException {
        while (options.next()) {
            if (options.field() == 3) {
                state.repeatingTrack = options.varint() != 0L;
            } else {
                options.skip();
            }
        }
    }

    private static void readProvidedTrack(SpotifyWire.Reader providedTrack, PlayerState state) throws IOException {
        while (providedTrack.next()) {
            if (providedTrack.field() == 1) {
                readContextTrack(providedTrack.message(), state);
            } else {
                providedTrack.skip();
            }
        }
    }

    private static void readContextTrack(SpotifyWire.Reader contextTrack, PlayerState state) throws IOException {
        Map<String, String> metadata = new TreeMap<>();
        while (contextTrack.next()) {
            switch (contextTrack.field()) {
                case 1:
                    state.trackUri = contextTrack.string();
                    break;
                case 2:
                    state.trackUid = contextTrack.string();
                    break;
                case 3:
                    readMetadataEntry(contextTrack.message(), metadata);
                    break;
                default:
                    contextTrack.skip();
            }
        }
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (entry.getKey().startsWith("artist_uri") && !entry.getValue().isEmpty()) {
                state.artistUris.add(entry.getValue());
            }
        }
        state.trackTitle = metadata.get("title");
        state.artistName = metadata.get("artist_name");
        state.mediaType = metadata.get("media.type");
        state.advertisement = "true".equals(metadata.get("is_advertisement"));
        state.explicit = "true".equals(metadata.get("is_explicit"));
        state.episode = isEpisodeUri(state.trackUri);
    }

    private static void readMetadataEntry(SpotifyWire.Reader entry, Map<String, String> metadata) throws IOException {
        String key = null;
        String value = "";
        while (entry.next()) {
            switch (entry.field()) {
                case 1:
                    key = entry.string();
                    break;
                case 2:
                    value = entry.string();
                    break;
                default:
                    entry.skip();
            }
        }
        if (key != null) {
            metadata.put(key, value);
        }
    }

    private static boolean isEpisodeUri(String uri) {
        return uri != null && (uri.startsWith("spotify:episode:")
                || uri.startsWith("spotify:podcast-chapter:")
                || uri.startsWith("spotify:clip:"));
    }

    // ---- Request Builders ----

    public static byte[] skipNext() {
        return new byte[0];
    }

    public static byte[] pause() {
        return new byte[0];
    }

    public static byte[] seekTo(long positionMs) {
        SpotifyWire.Writer w = new SpotifyWire.Writer();
        w.varint(1, Math.max(0L, positionMs));
        return w.toByteArray();
    }

    public static byte[] setRepeatingTrack(boolean repeating) {
        SpotifyWire.Writer w = new SpotifyWire.Writer();
        w.bool(1, repeating);
        return w.toByteArray();
    }

    public static byte[] getState() {
        SpotifyWire.Writer none = new SpotifyWire.Writer();
        none.varint(1, 0);
        SpotifyWire.Writer request = new SpotifyWire.Writer();
        request.message(1, none);
        request.message(2, none);
        return request.toByteArray();
    }

    public static byte[] playContext(String contextUri, String skipToTrackUri) {
        SpotifyWire.Writer context = new SpotifyWire.Writer();
        context.string(3, contextUri);
        context.string(4, "context://" + contextUri);

        SpotifyWire.Writer prepare = new SpotifyWire.Writer();
        prepare.message(1, context);
        if (skipToTrackUri != null) {
            SpotifyWire.Writer skipTo = new SpotifyWire.Writer();
            skipTo.string(4, skipToTrackUri);
            SpotifyWire.Writer options = new SpotifyWire.Writer();
            options.message(3, skipTo);
            prepare.message(2, options);
        }
        SpotifyWire.Writer request = new SpotifyWire.Writer();
        request.message(1, prepare);
        return request.toByteArray();
    }

    public static byte[] playOrder(String contextUri, List<String> trackUris, int startIndex) {
        SpotifyWire.Writer page = new SpotifyWire.Writer();
        for (String trackUri : trackUris) {
            SpotifyWire.Writer track = new SpotifyWire.Writer();
            track.string(1, trackUri);
            page.message(1, track);
        }
        SpotifyWire.Writer context = new SpotifyWire.Writer();
        context.message(1, page);
        context.string(3, contextUri);

        SpotifyWire.Writer trackIndex = new SpotifyWire.Writer();
        trackIndex.varint(1, Math.max(0, startIndex));
        SpotifyWire.Writer skipTo = new SpotifyWire.Writer();
        skipTo.message(5, trackIndex);
        SpotifyWire.Writer shufflingContext = new SpotifyWire.Writer();
        shufflingContext.bool(1, false);
        SpotifyWire.Writer overrides = new SpotifyWire.Writer();
        overrides.message(1, shufflingContext);
        SpotifyWire.Writer options = new SpotifyWire.Writer();
        options.message(3, skipTo);
        options.message(7, overrides);

        SpotifyWire.Writer prepare = new SpotifyWire.Writer();
        prepare.message(1, context);
        prepare.message(2, options);
        SpotifyWire.Writer request = new SpotifyWire.Writer();
        request.message(1, prepare);
        return request.toByteArray();
    }

    public static byte[] setQueue(List<String> nextUris, String queueRevision) {
        SpotifyWire.Writer req = new SpotifyWire.Writer();
        for (String uri : nextUris) {
            SpotifyWire.Writer track = new SpotifyWire.Writer();
            track.string(1, uri);
            req.message(1, track);
        }
        if (queueRevision != null && !queueRevision.isEmpty()) {
            req.string(3, queueRevision);
        }
        return req.toByteArray();
    }

    public static byte[] playlistGet(String uri, int start, int length) {
        SpotifyWire.Writer range = new SpotifyWire.Writer();
        range.varint(1, start);
        range.varint(2, length);
        SpotifyWire.Writer query = new SpotifyWire.Writer();
        query.bytes(1, packedVarints(4, 3, 7, 6));
        query.bool(8, false);
        query.message(4, range);

        SpotifyWire.Writer playlist = new SpotifyWire.Writer();
        playlist.bool(49, true);
        SpotifyWire.Writer item = new SpotifyWire.Writer();
        item.bool(1, true);
        SpotifyWire.Writer policy = new SpotifyWire.Writer();
        policy.message(1, playlist);
        policy.message(4, item);

        SpotifyWire.Writer request = new SpotifyWire.Writer();
        request.string(1, uri);
        request.message(2, query);
        request.message(3, policy);
        return request.toByteArray();
    }

    public static byte[] getEntity(String uri) {
        SpotifyWire.Writer req = new SpotifyWire.Writer();
        req.string(1, uri);
        return req.toByteArray();
    }

    public static byte[] yourLibraryPlaylists(int limit) {
        SpotifyWire.Writer filters = new SpotifyWire.Writer();
        filters.varint(1, 2); // FILTER_PLAYLIST
        SpotifyWire.Writer header = new SpotifyWire.Writer();
        header.varint(12, Math.max(1, limit));
        header.message(14, filters);
        header.bool(17, true);
        header.bool(26, true);
        SpotifyWire.Writer req = new SpotifyWire.Writer();
        req.message(1, header);
        return req.toByteArray();
    }

    // ---- Response Parsers ----

    public static int parseResult(byte[] body) throws IOException {
        SpotifyWire.Reader r = new SpotifyWire.Reader(body);
        while (r.next()) {
            if (r.field() == 1) {
                return (int) r.varint();
            }
            r.skip();
        }
        return OK;
    }

    public static PlaylistPage parsePlaylistGet(byte[] body) throws IOException {
        PlaylistPage page = new PlaylistPage();
        SpotifyWire.Reader root = new SpotifyWire.Reader(body);
        while (root.next()) {
            if (root.field() == 2) {
                SpotifyWire.Reader data = root.message();
                while (data.next()) {
                    switch (data.field()) {
                        case 1:
                            readPlaylistItem(data.message(), page.uris);
                            break;
                        case 4:
                            page.length = (int) data.varint();
                            break;
                        case 6:
                            page.loading = data.varint() != 0L;
                            break;
                        default:
                            data.skip();
                    }
                }
            } else {
                root.skip();
            }
        }
        return page;
    }

    private static void readPlaylistItem(SpotifyWire.Reader item, List<String> uris) throws IOException {
        while (item.next()) {
            if (item.field() == 18) {
                String uri = item.string();
                if (uri != null && !uri.isEmpty()) uris.add(uri);
            } else {
                item.skip();
            }
        }
    }

    public static List<String> parseAlbumTracks(byte[] body) throws IOException {
        List<String> uris = new ArrayList<>();
        SpotifyWire.Reader root = new SpotifyWire.Reader(body);
        while (root.next()) {
            if (root.field() == 1) {
                SpotifyWire.Reader item = root.message();
                while (item.next()) {
                    if (item.field() == 3) {
                        SpotifyWire.Reader album = item.message();
                        while (album.next()) {
                            if (album.field() == 11) {
                                SpotifyWire.Reader disc = album.message();
                                while (disc.next()) {
                                    if (disc.field() == 3) {
                                        SpotifyWire.Reader track = disc.message();
                                        while (track.next()) {
                                            if (track.field() == 1) {
                                                uris.add("spotify:track:" + gidToBase62(track.bytes()));
                                            } else {
                                                track.skip();
                                            }
                                        }
                                    } else {
                                        disc.skip();
                                    }
                                }
                            } else {
                                album.skip();
                            }
                        }
                    } else {
                        item.skip();
                    }
                }
            } else {
                root.skip();
            }
        }
        return uris;
    }

    public static List<String> parseYourLibraryPlaylistUris(byte[] body) throws IOException {
        List<String> uris = new ArrayList<>();
        SpotifyWire.Reader root = new SpotifyWire.Reader(body);
        while (root.next()) {
            if (root.field() == 2 || root.field() == 3) {
                SpotifyWire.Reader entity = root.message();
                while (entity.next()) {
                    if (entity.field() == 1) {
                        SpotifyWire.Reader info = entity.message();
                        while (info.next()) {
                            if (info.field() == 3) {
                                String uri = info.string();
                                if (uri != null && uri.startsWith("spotify:playlist:")) {
                                    uris.add(uri);
                                }
                            } else {
                                info.skip();
                            }
                        }
                    } else {
                        entity.skip();
                    }
                }
            } else {
                root.skip();
            }
        }
        return uris;
    }

    public static String gidToBase62(byte[] gid) {
        if (gid == null || gid.length == 0) return "";
        BigInteger value = new BigInteger(1, gid);
        BigInteger base = BigInteger.valueOf(62);
        StringBuilder sb = new StringBuilder(22);
        while (value.signum() > 0) {
            BigInteger[] qr = value.divideAndRemainder(base);
            sb.append(BASE62_ALPHABET.charAt(qr[1].intValue()));
            value = qr[0];
        }
        while (sb.length() < 22) {
            sb.append('0');
        }
        return sb.reverse().toString();
    }

    private static byte[] packedVarints(int... values) {
        SpotifyWire.Writer packed = new SpotifyWire.Writer();
        for (int v : values) packed.rawVarint(v);
        return packed.toByteArray();
    }
}
