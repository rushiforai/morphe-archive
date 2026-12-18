package app.spicetify.extension.spotify.extensions;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The esperanto messages the extensions send and receive over {@code sp://esperanto/<service>/
 * <method>}: request builders, response parsers and the player state value. The field numbers
 * were read from Spotify 9.1.80.2221's protobuf classes and are the same in 9.2.4.2644, and the
 * extensions patch checks them again against the APK it patches.
 */
final class Esperanto {
    static final String CONTEXT_PLAYER = "spotify.player.esperanto.proto.ContextPlayer";
    static final String PLAYLIST = "spotify.playlist_esperanto.proto.PlaylistDataService";
    static final String METADATA = "spotify.metadata_esperanto.proto.ClassicMetadataService";
    /** With an underscore in {@code your_library_esperanto}; the dotted name has no route. */
    static final String YOUR_LIBRARY = "spotify.your_library_esperanto.proto.YourLibraryService";
    static final String LIKED_SONGS = "spotify:playlist:37i9dQZF1F5p3rmiWPIYgZ";
    /** {@link #parseResult}'s answer when the player takes a command. */
    static final int OK = 0;
    /** {@link #parseResult}'s answer when the player refuses a command. */
    static final int FORBIDDEN = 1;

    private static final String BASE62_ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int FILTER_ALBUM = 0;
    private static final int FILTER_PLAYLIST = 2;
    private static final int ENTITY_ALBUM = 2;
    private static final int ENTITY_PLAYLIST = 4;
    private static final int LINK_TYPE_TRACK = 4;

    private Esperanto() {}

    /** A parsed {@code ContextPlayerState}: the fields the extensions read. */
    static final class PlayerState {
        /** The playlist, album or other list that's playing, or null when nothing is loaded. */
        String contextUri;
        String trackUri;
        String trackUid;
        List<String> artistUris = new ArrayList<>();
        boolean advertisement;
        boolean episode;
        /** The playing item's title, or null when the core gives none. */
        String title;
        /** The item's length in ms, or 0 when the core gives none. */
        long duration;
        /** Where the item was, in ms, at {@link #timestamp}; {@link #positionAt} says where it is now. */
        long positionAsOfTimestamp;
        /** When that was, in ms on {@link System#currentTimeMillis}' clock. */
        long timestamp;
        /** 1 at normal speed, more for a sped-up episode. */
        double playbackSpeed;
        /** True while an item is loaded to play, paused or not. */
        boolean playing;
        boolean paused;
        /** The playback session's id, which a context update names, or null when nothing is loaded. */
        String sessionId;
        /** The album's uri, or null when the core gives none. */
        String albumUri;
        boolean explicit;
        /** In Liked Songs, as the app reads it from the track. */
        boolean liked;
        /** The names of the first artist, the album and the list playing, or null when the core gives none. */
        String artistName;
        String albumName;
        String contextName;
        /** This playback's id, which a seek names so it can't move a later one, or null. */
        byte[] playbackId;
        /** The player's reasons against seeking, playing next and showing the queue; empty when it allows it. */
        final Set<String> noSeeking = new LinkedHashSet<>();
        final Set<String> noPlayNext = new LinkedHashSet<>();
        final Set<String> noQueueView = new LinkedHashSet<>();
        /** The songs after this one, only as far as {@link #getState(int)} asked. */
        final List<QueuedTrack> next = new ArrayList<>();

        /** Where the item is at {@code now}, on {@link System#currentTimeMillis}' clock, as Spotify works it out. */
        long positionAt(long now) {
            return paused ? positionAsOfTimestamp : positionAsOfTimestamp + (long) ((now - timestamp) * playbackSpeed);
        }
    }

    /** A song after the playing one: its uri, and its length in ms or 0 when the state gives none. */
    static final class QueuedTrack {
        String uri;
        long duration;
    }

    /**
     * {@code ContextPlayerState{1 timestamp, 2 context_uri, 4 context_restrictions, 7 track:
     * ProvidedTrack{1 context_track}, 8 playback_id, 10 playback_speed: OptionalDouble, 11
     * position_as_of_timestamp: OptionalInt64, 12 duration: OptionalInt64, 13 is_playing, 14 is_paused,
     * 18 restrictions, 21 next_tracks, 22 context_metadata: map<string, string>, 24 session_id}};
     * everything else is skipped.
     */
    static PlayerState parseState(byte[] contextPlayerState) throws IOException {
        PlayerState state = new PlayerState();
        Map<String, String> contextMetadata = new TreeMap<>();
        Wire.Reader reader = new Wire.Reader(contextPlayerState);
        while (reader.next()) {
            switch (reader.field()) {
                case 1:
                    state.timestamp = reader.varint();
                    break;
                case 2:
                    state.contextUri = reader.string();
                    break;
                case 4:
                case 18:
                    readRestrictions(reader.message(), state);
                    break;
                case 7:
                    readProvidedTrack(reader.message(), state);
                    break;
                case 8:
                    state.playbackId = reader.bytes();
                    break;
                case 10:
                    state.playbackSpeed = readOptionalDouble(reader.message());
                    break;
                case 11:
                    state.positionAsOfTimestamp = readOptionalInt64(reader.message());
                    break;
                case 12:
                    state.duration = readOptionalInt64(reader.message());
                    break;
                case 13:
                    state.playing = reader.varint() != 0;
                    break;
                case 14:
                    state.paused = reader.varint() != 0;
                    break;
                case 21:
                    state.next.add(readQueuedTrack(reader.message()));
                    break;
                case 22:
                    readMetadataEntry(reader.message(), contextMetadata);
                    break;
                case 24:
                    state.sessionId = reader.string();
                    break;
                default:
                    reader.skip();
            }
        }
        state.contextName = contextMetadata.get("context_description");
        return state;
    }

    /**
     * {@code Restrictions}: each {@code disallow_*_reasons} is a list of strings, with none when it's allowed.
     * The player's own restrictions and its context's both count, so either one refuses.
     */
    private static void readRestrictions(Wire.Reader restrictions, PlayerState state) throws IOException {
        while (restrictions.next()) {
            switch (restrictions.field()) {
                case 3: // seeking
                    state.noSeeking.add(restrictions.string());
                    break;
                case 15: // inserting_into_next_tracks
                case 22: // add_to_queue
                case 27: // play_as_next_in_queue
                case 31: // add_to_queue_track
                    state.noPlayNext.add(restrictions.string());
                    break;
                case 37: // viewing_queue
                    state.noQueueView.add(restrictions.string());
                    break;
                default:
                    restrictions.skip();
            }
        }
    }

    /** {@code ProvidedTrack{1 context_track}}, with the song's length under its metadata's {@code duration}. */
    private static QueuedTrack readQueuedTrack(Wire.Reader providedTrack) throws IOException {
        QueuedTrack queued = new QueuedTrack();
        while (providedTrack.next()) {
            if (providedTrack.field() != 1) {
                providedTrack.skip();
                continue;
            }
            Wire.Reader track = providedTrack.message();
            Map<String, String> metadata = new TreeMap<>();
            while (track.next()) {
                if (track.field() == 1) queued.uri = track.string();
                else if (track.field() == 3) readMetadataEntry(track.message(), metadata);
                else track.skip();
            }
            String duration = metadata.get("duration");
            if (duration != null && duration.matches("\\d{1,12}")) queued.duration = Long.parseLong(duration);
        }
        return queued;
    }

    /** {@code OptionalInt64{1 value}}; protobuf leaves out a value of 0. */
    private static long readOptionalInt64(Wire.Reader optional) throws IOException {
        long value = 0;
        while (optional.next()) {
            if (optional.field() == 1) {
                value = optional.varint();
            } else {
                optional.skip();
            }
        }
        return value;
    }

    /** {@code OptionalDouble{1 value}}, as {@link #readOptionalInt64}. */
    private static double readOptionalDouble(Wire.Reader optional) throws IOException {
        double value = 0;
        while (optional.next()) {
            if (optional.field() == 1) {
                value = optional.float64();
            } else {
                optional.skip();
            }
        }
        return value;
    }

    private static void readProvidedTrack(Wire.Reader providedTrack, PlayerState state) throws IOException {
        while (providedTrack.next()) {
            if (providedTrack.field() == 1) {
                readContextTrack(providedTrack.message(), state);
            } else {
                providedTrack.skip();
            }
        }
    }

    /** {@code ContextTrack{1 uri, 2 uid, 3 metadata: map<string, string>}}. */
    private static void readContextTrack(Wire.Reader contextTrack, PlayerState state) throws IOException {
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
        // artist_uri, artist_uri:1, artist_uri:2 and so on, in that order.
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (entry.getKey().startsWith("artist_uri") && !entry.getValue().isEmpty()) {
                state.artistUris.add(entry.getValue());
            }
        }
        state.title = metadata.get("title");
        state.albumUri = metadata.get("album_uri");
        state.artistName = metadata.get("artist_name");
        state.albumName = metadata.get("album_title");
        state.explicit = "true".equals(metadata.get("is_explicit"));
        state.liked = "true".equals(metadata.get("collection.in_collection"));
        state.advertisement = "true".equals(metadata.get("is_advertisement"));
        state.episode = isEpisodeUri(state.trackUri);
    }

    private static void readMetadataEntry(Wire.Reader entry, Map<String, String> metadata) throws IOException {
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
        return uri != null
                && (uri.startsWith("spotify:episode:")
                        || uri.startsWith("spotify:podcast-chapter:")
                        || uri.startsWith("spotify:clip:"));
    }

    // ---- Request builders ----

    /** {@code SkipNextRequest} with no fields: skip to whatever plays next. */
    static byte[] skipNext() {
        return new byte[0];
    }

    /**
     * {@code GetStateRequest{1 prev_tracks_cap{1 0}, 2 next_tracks_cap{1 0}}}, each cap an
     * {@code OptionalInt64}. The stream reads only the current track, so a state leaves out the
     * tracks before and after it and stays small on a big playlist.
     */
    static byte[] getState() {
        return getState(0);
    }

    /** As {@link #getState()}, with up to {@code next} of the songs after the current one. */
    static byte[] getState(int next) {
        Wire.Writer none = new Wire.Writer();
        none.varint(1, 0);
        Wire.Writer after = new Wire.Writer();
        after.varint(1, next);
        Wire.Writer request = new Wire.Writer();
        request.message(1, none);
        request.message(2, after);
        return request.toByteArray();
    }

    /**
     * {@code SeekToRequest{1 options{4 only_for_playback_id}, 3 position}}: moves to {@code millis} from the
     * start, only while {@code playbackId} is still the playing one. It never sets {@code
     * override_restrictions}.
     */
    static byte[] seekTo(long millis, byte[] playbackId) {
        Wire.Writer request = new Wire.Writer();
        if (playbackId != null && playbackId.length > 0) {
            Wire.Writer options = new Wire.Writer();
            options.bytes(4, playbackId);
            request.message(1, options);
        }
        request.varint(3, millis);
        return request.toByteArray();
    }

    /** {@code PlayAsNextInQueueRequest{1 tracks*{1 uri}}}: {@code uris} go first in the queue. */
    static byte[] playNext(List<String> uris) {
        Wire.Writer request = new Wire.Writer();
        for (String uri : uris) {
            Wire.Writer track = new Wire.Writer();
            track.string(1, uri);
            request.message(1, track);
        }
        return request.toByteArray();
    }

    /**
     * {@code PlayRequest{1 prepare_play_request{1 context{3 uri, 4 url}, 2 options{3 skip_to{4
     * track_uri}}}}}: plays {@code contextUri}, from {@code skipToTrackUri} when it isn't null.
     */
    static byte[] playContext(String contextUri, String skipToTrackUri) {
        Wire.Writer prepare = new Wire.Writer();
        prepare.message(1, context(contextUri));
        if (skipToTrackUri != null) {
            Wire.Writer skipTo = new Wire.Writer();
            skipTo.string(4, skipToTrackUri);
            Wire.Writer options = new Wire.Writer();
            options.message(3, skipTo);
            prepare.message(2, options);
        }
        Wire.Writer request = new Wire.Writer();
        request.message(1, prepare);
        return request.toByteArray();
    }

    /** {@code Context{3 uri, 4 url}}: the list {@code contextUri}, which the core loads by its url. */
    private static Wire.Writer context(String contextUri) {
        Wire.Writer context = new Wire.Writer();
        context.string(3, contextUri);
        context.string(4, "context://" + contextUri);
        return context;
    }

    /**
     * {@code UpdateContextRequest{1 session_id, 2 context}}: the playing item stays, and what comes
     * after it comes from {@code contextUri}. The app has no class for this message, so its numbers
     * were read from the descriptor in 9.2.4.2644's native library.
     */
    static byte[] updateContext(String sessionId, String contextUri) {
        Wire.Writer request = new Wire.Writer();
        request.string(1, sessionId);
        request.message(2, context(contextUri));
        return request.toByteArray();
    }

    /**
     * {@code ResumeRequest{1 options{2 only_for_local_device true}}}: resumes on this device, never on
     * one that Spotify Connect plays to.
     */
    static byte[] resumeHere() {
        Wire.Writer options = new Wire.Writer();
        options.bool(2, true);
        Wire.Writer request = new Wire.Writer();
        request.message(1, options);
        return request.toByteArray();
    }

    /**
     * {@code PlayRequest{1 prepare_play_request{1 context{1 pages{1 tracks*{1 uri}}, 3 uri}, 2 options{3
     * skip_to{5 track_index{1 0}}, 7 player_options_override{1 shuffling_context{1 false}}}}}}: plays
     * {@code trackUris} in exactly that order, as one explicit page of {@code contextUri}, from the
     * first, with Spotify's own shuffle off.
     */
    static byte[] playOrder(String contextUri, List<String> trackUris) {
        Wire.Writer page = new Wire.Writer();
        for (String trackUri : trackUris) {
            Wire.Writer track = new Wire.Writer();
            track.string(1, trackUri);
            page.message(1, track);
        }
        // No url: with one, the core could load the context again and drop this page.
        Wire.Writer context = new Wire.Writer();
        context.message(1, page);
        context.string(3, contextUri);

        Wire.Writer trackIndex = new Wire.Writer();
        trackIndex.varint(1, 0);
        Wire.Writer skipTo = new Wire.Writer();
        skipTo.message(5, trackIndex);
        Wire.Writer shufflingContext = new Wire.Writer();
        shufflingContext.bool(1, false);
        Wire.Writer overrides = new Wire.Writer();
        overrides.message(1, shufflingContext);
        Wire.Writer options = new Wire.Writer();
        options.message(3, skipTo);
        options.message(7, overrides);

        Wire.Writer prepare = new Wire.Writer();
        prepare.message(1, context);
        prepare.message(2, options);
        Wire.Writer request = new Wire.Writer();
        request.message(1, prepare);
        return request.toByteArray();
    }

    /**
     * {@code PlaylistGetRequest{1 uri, 2 query, 3 policy}}: {@code length} songs of {@code uri} from
     * {@code start}, and the list's length. The query leaves out banned songs, songs by banned artists,
     * recommendations, episodes and songs that can't play ({@code show_unavailable} false), and so does
     * that length.
     */
    static byte[] playlistGet(String uri, int start, int length) {
        Wire.Writer playlist = new Wire.Writer();
        playlist.bool(49, true);
        Wire.Writer item = new Wire.Writer();
        item.bool(1, true);
        // NOT_BANNED, ARTIST_NOT_BANNED, NOT_RECOMMENDATION, NOT_EPISODE
        return playlistRequest(uri, start, length, packedVarints(4, 3, 7, 6), false, playlist, item);
    }

    /**
     * As {@link #playlistGet}, for who added each song: with the list's name and each item's adder,
     * and with hidden and unavailable songs, which are in the list too.
     */
    static byte[] playlistAdders(String uri, int start, int length) {
        Wire.Writer playlist = new Wire.Writer();
        playlist.bool(49, true);
        playlist.bool(3, true); // name
        Wire.Writer user = new Wire.Writer();
        user.bool(1, true); // username
        user.bool(2, true); // link
        user.bool(3, true); // name, which the response calls display_name
        Wire.Writer item = new Wire.Writer();
        item.bool(1, true);
        item.message(11, user);
        return playlistRequest(uri, start, length, packedVarints(7), true, playlist, item); // NOT_RECOMMENDATION
    }

    /**
     * As {@link #playlistGet}, for listing what a list holds, not what to play: hidden and unplayable
     * songs stay in, each item says when it was added, and the list its name and whether the user can
     * add to it ({@code owned_by_self}, {@code allows.insert}).
     */
    static byte[] playlistContents(String uri, int start, int length) {
        Wire.Writer allows = new Wire.Writer();
        allows.bool(1, true);
        Wire.Writer playlist = new Wire.Writer();
        playlist.bool(3, true);
        playlist.bool(19, true);
        playlist.message(35, allows);
        playlist.bool(49, true);
        Wire.Writer item = new Wire.Writer();
        item.bool(1, true);
        item.bool(10, true);
        return playlistRequest(uri, start, length, packedVarints(7, 6), true, playlist, item); // NOT_RECOMMENDATION, NOT_EPISODE
    }

    private static byte[] playlistRequest(String uri, int start, int length, byte[] predicates, boolean showUnavailable,
            Wire.Writer playlist, Wire.Writer item) {
        Wire.Writer range = new Wire.Writer();
        range.varint(1, start);
        range.varint(2, length);
        Wire.Writer query = new Wire.Writer();
        query.bytes(1, predicates);
        query.bool(8, showUnavailable);
        query.message(4, range);

        Wire.Writer policy = new Wire.Writer();
        policy.message(1, playlist);
        policy.message(4, item);

        Wire.Writer request = new Wire.Writer();
        request.string(1, uri);
        request.message(2, query);
        request.message(3, policy);
        return request.toByteArray();
    }

    private static byte[] packedVarints(int... values) {
        Wire.Writer packed = new Wire.Writer();
        for (int value : values) {
            packed.rawVarint(value);
        }
        return packed.toByteArray();
    }

    /** {@code GetEntityRequest{1 uri}}, for an album's track list. */
    static byte[] getEntity(String uri) {
        Wire.Writer request = new Wire.Writer();
        request.string(1, uri);
        return request.toByteArray();
    }

    // YourLibraryService (sp://esperanto/spotify.your_library_esperanto.proto.YourLibraryService/All), 9.1.80.2221
    // Request   1 header, 4 predefined_playlist_configs, 5 update_throttling
    // Header    11 skip, 12 length (0 = empty page), 14 filters{1 packed enum}, 16 folder_id (int64),
    //           17 all_playlists, 18 total_count, 22 separate_pinned_items, 25 num_link_types_in_playlists,
    //           26 ignore_pinning
    // Filter    0 ALBUM, 1 ARTIST, 2 PLAYLIST, 3 SHOW, 4 BOOK, 100 DOWNLOADED, 101 WRITABLE, 102 BY_YOU
    // Response  1 header{9 remaining_entities, 12 is_loading, 17 total_count}, 2 entity*, 3 pinned_entity*,
    //           98 status_code (200 = OK), 99 error
    // Entity    1 entity_info{2 name, 3 uri}; case 2 album, 3 artist, 4 playlist (Liked Songs too), 6 folder
    // Playlist  12 number_of_items_per_link_type*{1 link_type (4 TRACK, 63 EPISODE), 2 num_items}
    // Folder    2 number_of_playlists, 3 number_of_folders; folder uri spotify:user:<u>:folder:<16 hex> = folder_id

    /**
     * Every playlist, with folders flattened, and every saved album, in one page: {@code header{12
     * length 0x7fffffff, 14 filters[PLAYLIST, ALBUM], 17 all_playlists, 25 num_link_types_in_playlists,
     * 26 ignore_pinning}}. A length of 0 would be an empty page. It asks for no predefined playlists,
     * so the Library's own Liked Songs row stays out.
     */
    static byte[] yourLibraryAll() {
        Wire.Writer filters = new Wire.Writer();
        filters.bytes(1, packedVarints(FILTER_PLAYLIST, FILTER_ALBUM));
        Wire.Writer header = new Wire.Writer();
        header.varint(12, Integer.MAX_VALUE);
        header.message(14, filters);
        header.bool(17, true);
        header.bool(25, true);
        header.bool(26, true);
        Wire.Writer request = new Wire.Writer();
        request.message(1, header);
        return request.toByteArray();
    }

    /** The four uris the app treats as Liked Songs ({@code Lp/p8e0;->a} in 9.2.4.2644). */
    static boolean isLikedSongs(String uri) {
        return LIKED_SONGS.equals(uri)
                || "spotify:collection:tracks".equals(uri)
                || "spotify:internal:collection:tracks".equals(uri)
                || uri.startsWith("spotify:user:") && uri.endsWith(":collection");
    }

    // ---- Response parsers ----

    /** The error code of a command's {@code ResponseWithReasons{1 error}}: 0 when it worked. */
    static int parseResult(byte[] responseWithReasons) throws IOException {
        Wire.Reader reader = new Wire.Reader(responseWithReasons);
        int error = 0;
        while (reader.next()) {
            if (reader.field() == 1) {
                error = (int) reader.varint();
            } else {
                reader.skip();
            }
        }
        return error;
    }

    /**
     * A page of a playlist or Liked Songs: its playable {@code length}, the uris read, and whether the
     * core is still loading the list, which makes the page incomplete.
     */
    static final class PlaylistPage {
        int length;
        List<String> uris = new ArrayList<>();
        /** When each of {@link #uris} was added, in seconds since 1970, or 0 when the answer doesn't say. */
        List<Integer> addedAt = new ArrayList<>();
        /** Who added each of {@link #uris}, null where the answer doesn't say. */
        List<User> addedBy = new ArrayList<>();
        boolean loading;
        /** The list's name, when {@link #playlistAdders} or {@link #playlistContents} asked. */
        String name;
        /** Whether the user can add to it, or null without a name. Only {@link #playlistContents} asks. */
        Boolean editable;
    }

    /** A playlist's {@code User}: their spotify: address, username and display name, each possibly null. */
    static final class User {
        String link;
        String username;
        String name;
    }

    /**
     * Reads a {@code PlaylistGetResponse{1 status{1 status_code}, 2 data{1 item*{2 add_time, 3
     * added_by{1 link, 2 username, 3 display_name}, 18 uri}, 2 playlist{1 playlist_metadata{2 name, 4
     * owned_by_self, 18 allows{1 can_insert}}}, 4 unranged_length, 6 loading_contents}}}. A list that's
     * forbidden, gone or blocked in the user's country (403, 404, 451) reads as an empty page; any other
     * status outside 2xx throws.
     */
    static PlaylistPage parsePlaylistGet(byte[] playlistGetResponse) throws IOException {
        PlaylistPage page = new PlaylistPage();
        Wire.Reader response = new Wire.Reader(playlistGetResponse);
        int statusCode = 0;
        Wire.Reader data = null;
        while (response.next()) {
            switch (response.field()) {
                case 1:
                    statusCode = readStatusCode(response.message());
                    break;
                case 2:
                    data = response.message();
                    break;
                default:
                    response.skip();
            }
        }
        if (statusCode == 403 || statusCode == 404 || statusCode == 451) {
            return page;
        }
        if (statusCode < 200 || statusCode > 299) {
            throw new IOException("status " + statusCode);
        }
        if (data != null) {
            readPlaylistData(data, page);
        }
        return page;
    }

    private static int readStatusCode(Wire.Reader status) throws IOException {
        int statusCode = 0;
        while (status.next()) {
            if (status.field() == 1) {
                statusCode = (int) status.varint();
            } else {
                status.skip();
            }
        }
        return statusCode;
    }

    private static void readPlaylistData(Wire.Reader data, PlaylistPage page) throws IOException {
        while (data.next()) {
            switch (data.field()) {
                case 1:
                    readPlaylistItem(data.message(), page);
                    break;
                case 2:
                    readPlaylistHeader(data.message(), page);
                    break;
                case 4:
                    page.length = (int) data.varint();
                    break;
                case 6:
                    page.loading = data.varint() != 0;
                    break;
                default:
                    data.skip();
            }
        }
    }

    private static void readPlaylistItem(Wire.Reader item, PlaylistPage page) throws IOException {
        String uri = null;
        int added = 0;
        User addedBy = null;
        while (item.next()) {
            switch (item.field()) {
                case 2:
                    added = (int) item.varint();
                    break;
                case 3:
                    addedBy = readUser(item.message());
                    break;
                case 18:
                    uri = item.string();
                    break;
                default:
                    item.skip();
            }
        }
        if (uri != null) {
            page.uris.add(uri);
            page.addedAt.add(added);
            page.addedBy.add(addedBy);
        }
    }

    private static User readUser(Wire.Reader user) throws IOException {
        User read = new User();
        while (user.next()) {
            switch (user.field()) {
                case 1:
                    read.link = user.string();
                    break;
                case 2:
                    read.username = user.string();
                    break;
                case 3:
                    read.name = user.string();
                    break;
                default:
                    user.skip();
            }
        }
        return read;
    }

    /** A name means the core described the list, so a flag it leaves out is false. */
    private static void readPlaylistHeader(Wire.Reader playlist, PlaylistPage page) throws IOException {
        while (playlist.next()) {
            if (playlist.field() != 1) {
                playlist.skip();
                continue;
            }
            Wire.Reader metadata = playlist.message();
            String name = null;
            boolean own = false;
            boolean insert = false;
            while (metadata.next()) {
                switch (metadata.field()) {
                    case 2:
                        name = metadata.string();
                        break;
                    case 4:
                        own = metadata.varint() != 0;
                        break;
                    case 18:
                        Wire.Reader allows = metadata.message();
                        while (allows.next()) {
                            if (allows.field() == 1) insert = allows.varint() != 0;
                            else allows.skip();
                        }
                        break;
                    default:
                        metadata.skip();
                }
            }
            if (name != null) {
                page.name = name;
                page.editable = own || insert;
            }
        }
    }

    /** Where a random song from the library can come from: Liked Songs, a playlist or a saved album. */
    static final class LibrarySource {
        String uri;
        /** Its name and cover in Your Library, for the Home pins picker, or null without one. */
        String name;
        String image;
        boolean album;
        /** A playlist's song count from Your Library, or -1 without one, as for albums and Liked Songs. */
        int trackCount = -1;
    }

    /** A {@code YourLibraryResponse}: whether it's still loading, and Liked Songs, then each playlist and album once. */
    static final class Library {
        boolean loading;
        List<LibrarySource> sources = new ArrayList<>();
    }

    /**
     * Reads a {@link #yourLibraryAll()} answer. {@code entity} and {@code pinned_entity} merge by uri,
     * first one wins, keeping albums and playlists; folders are dropped, since {@code all_playlists}
     * lists their playlists. Liked Songs comes first, once, under {@link #LIKED_SONGS}. A status other
     * than 200 throws with the core's error.
     */
    static Library parseYourLibrary(byte[] yourLibraryResponse) throws IOException {
        Library library = new Library();
        Map<String, LibrarySource> found = new LinkedHashMap<>();
        int statusCode = 0;
        String error = "";
        Wire.Reader response = new Wire.Reader(yourLibraryResponse);
        while (response.next()) {
            switch (response.field()) {
                case 1:
                    library.loading = readIsLoading(response.message());
                    break;
                case 2:
                case 3:
                    readLibraryEntity(response.message(), found);
                    break;
                case 98:
                    statusCode = (int) response.varint();
                    break;
                case 99:
                    error = response.string();
                    break;
                default:
                    response.skip();
            }
        }
        if (statusCode != 200) throw new IOException("status " + statusCode + (error.isEmpty() ? "" : ": " + error));
        LibrarySource likedSongs = new LibrarySource();
        likedSongs.uri = LIKED_SONGS;
        library.sources.add(likedSongs);
        library.sources.addAll(found.values());
        return library;
    }

    private static boolean readIsLoading(Wire.Reader header) throws IOException {
        boolean loading = false;
        while (header.next()) {
            if (header.field() == 12) {
                loading = header.varint() != 0;
            } else {
                header.skip();
            }
        }
        return loading;
    }

    /** The case comes from the tag, never the content: a member can be an empty message. */
    private static void readLibraryEntity(Wire.Reader entity, Map<String, LibrarySource> found) throws IOException {
        LibrarySource source = new LibrarySource();
        int kind = 0;
        while (entity.next()) {
            switch (entity.field()) {
                case 1:
                    readEntityInfo(entity.message(), source);
                    break;
                case ENTITY_ALBUM:
                    kind = ENTITY_ALBUM;
                    entity.skip();
                    break;
                case ENTITY_PLAYLIST:
                    kind = ENTITY_PLAYLIST;
                    source.trackCount = readTrackCount(entity.message());
                    break;
                default:
                    entity.skip();
            }
        }
        if (kind == 0 || source.uri == null || source.uri.isEmpty() || isLikedSongs(source.uri)) return;
        source.album = kind == ENTITY_ALBUM;
        found.putIfAbsent(source.uri, source);
    }

    /**
     * {@code entity_info{2 name, 3 uri, 6 image_uri}}. The cover is as the core gives it, such as
     * {@code spotify:image:<id>}.
     */
    private static void readEntityInfo(Wire.Reader entityInfo, LibrarySource source) throws IOException {
        while (entityInfo.next()) {
            switch (entityInfo.field()) {
                case 2:
                    source.name = entityInfo.string();
                    break;
                case 3:
                    source.uri = entityInfo.string();
                    break;
                case 6:
                    source.image = entityInfo.string();
                    break;
                default:
                    entityInfo.skip();
            }
        }
    }

    /** The TRACK entry of {@code number_of_items_per_link_type}, or -1 when there's none. */
    private static int readTrackCount(Wire.Reader playlist) throws IOException {
        int tracks = -1;
        while (playlist.next()) {
            if (playlist.field() != 12) {
                playlist.skip();
                continue;
            }
            Wire.Reader count = playlist.message();
            long linkType = 0;
            long items = 0;
            while (count.next()) {
                if (count.field() == 1) {
                    linkType = count.varint();
                } else if (count.field() == 2) {
                    items = count.varint();
                } else {
                    count.skip();
                }
            }
            if (linkType == LINK_TYPE_TRACK) tracks = (int) items;
        }
        return tracks;
    }

    /**
     * An album's tracks from a {@code GetEntityResponse{1 item{3 album{11 disc*{3 track*{1 gid}}}}}},
     * as {@code spotify:track:} uris in disc order.
     */
    static List<String> parseAlbumTracks(byte[] getEntityResponse) throws IOException {
        List<String> uris = new ArrayList<>();
        Wire.Reader response = new Wire.Reader(getEntityResponse);
        while (response.next()) {
            if (response.field() == 1) {
                readMetadataItem(response.message(), uris);
            } else {
                response.skip();
            }
        }
        return uris;
    }

    /** An album's label and copyright lines from {@code GetEntity}: {@code Album{5 label, 13 copyright{2 text}}}. */
    static List<String> parseAlbumCredits(byte[] getEntityResponse) throws IOException {
        List<String> credits = new ArrayList<>();
        Wire.Reader response = new Wire.Reader(getEntityResponse);
        while (response.next()) {
            if (response.field() != 1) {
                response.skip();
                continue;
            }
            Wire.Reader item = response.message();
            while (item.next()) {
                if (item.field() != 3) { // oneof case 3: the album
                    item.skip();
                    continue;
                }
                Wire.Reader album = item.message();
                while (album.next()) {
                    if (album.field() == 5) {
                        credits.add(album.string());
                    } else if (album.field() == 13) {
                        Wire.Reader copyright = album.message();
                        while (copyright.next()) {
                            if (copyright.field() == 2) credits.add(copyright.string());
                            else copyright.skip();
                        }
                    } else {
                        album.skip();
                    }
                }
            }
        }
        return credits;
    }

    private static void readMetadataItem(Wire.Reader item, List<String> uris) throws IOException {
        while (item.next()) {
            if (item.field() == 3) { // oneof case 3: the album
                readAlbum(item.message(), uris);
            } else {
                item.skip();
            }
        }
    }

    private static void readAlbum(Wire.Reader album, List<String> uris) throws IOException {
        while (album.next()) {
            if (album.field() == 11) {
                readDisc(album.message(), uris);
            } else {
                album.skip();
            }
        }
    }

    static void readDisc(Wire.Reader disc, List<String> uris) throws IOException {
        while (disc.next()) {
            if (disc.field() == 3) {
                readTrack(disc.message(), uris);
            } else {
                disc.skip();
            }
        }
    }

    private static void readTrack(Wire.Reader track, List<String> uris) throws IOException {
        while (track.next()) {
            if (track.field() == 1) {
                uris.add("spotify:track:" + base62(track.bytes()));
            } else {
                track.skip();
            }
        }
    }

    /** Encodes a 16 byte gid as 22 zero padded base62 characters, big endian. */
    static String base62(byte[] gid) {
        BigInteger value = new BigInteger(1, gid);
        BigInteger base = BigInteger.valueOf(62);
        StringBuilder encoded = new StringBuilder();
        while (value.signum() > 0) {
            BigInteger[] divRem = value.divideAndRemainder(base);
            encoded.append(BASE62_ALPHABET.charAt(divRem[1].intValue()));
            value = divRem[0];
        }
        while (encoded.length() < 22) {
            encoded.append('0');
        }
        return encoded.reverse().toString();
    }
}
