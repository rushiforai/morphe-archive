package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.DownloadStatePolicy;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.shared.DownloadStatePolicy.State;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.create;

/** One in-memory response for Apple's normal playlist data source. No library writes or catalog query. */
final class SmartPlaylistMedia {
    private static final String MODELS = "com.apple.android.music.mediaapi.models.";
    private static final String REPOSITORY = "com.apple.android.music.mediaapi.repository.";
    private final Object response, command;
    final Object playlist;
    final DownloadStatePolicy downloads = new DownloadStatePolicy();

    SmartPlaylistMedia(SmartPlaylist rule, List<SmartPlaylistLibrary.Track> tracks, AtomicBoolean stop,
                       String cover, String portrait, String accent)
            throws ReflectiveOperationException {
        Class<?> entity = Class.forName(MODELS + "MediaEntity");
        Class<?> song = Class.forName("com.apple.android.music.model.Song");
        Constructor<?> convertSong = Class.forName(MODELS + "Song").getConstructor(song);
        Constructor<?> convertVideo = Class.forName(MODELS + "MusicVideo")
                .getConstructor(Class.forName("com.apple.android.music.model.MusicVideo"));
        Method setId = entity.getMethod("setId", String.class);
        Method attributes = entity.getMethod("getLibraryAttributes");
        Method position = Class.forName(MODELS + "internals.ItemLibraryAttributes")
                .getMethod("setPositionInPlaylist", int.class);
        Object[] songs = (Object[]) Array.newInstance(entity, tracks.size());
        Map<String, Set<Integer>> indices = new HashMap<>();
        boolean explicitAllowed = DownloadStatePolicy.explicitAllowed();
        for (int i = 0; i < tracks.size(); i++) {
            if (stop.get()) throw new CancellationException();
            SmartPlaylistLibrary.Track track = tracks.get(i);
            if (track.playable) DownloadStatePolicy.include(downloads, track.song, explicitAllowed);
            Object item = (song.isInstance(track.song) ? convertSong : convertVideo).newInstance(track.song);
            setId.invoke(item, track.key);
            position.invoke(attributes.invoke(item), i);
            songs[i] = item;
            indices.put(track.key, Collections.singleton(i));
        }
        Object relationship = create(MODELS + "internals.Relationship");
        call(relationship, "setEntities", (Object) songs);
        call(relationship, "setIdsToIndex", indices);

        Object source = create("com.apple.android.music.model.Playlist");
        call(source, "setSmart", false);
        call(source, "setEditable", false);
        call(source, "setShareable", false);
        call(source, "setOwner", false);
        if (cover != null) call(source, "setImageUrl", cover);
        if (accent != null) {
            try {
                call(source, "setArtworkBGColor", accent);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // Check the converted artwork below.
            }
        }
        call(source, "setInLibrary", true);
        call(source, "setLibraryTrackCount", songs.length);
        playlist = create(MODELS + "Playlist", source);
        // The native toolbar offers sharing for a nonempty catalog ID.
        call(playlist, "setId", "");
        // Set the literal name after conversion. The legacy Playlist.getTitle() parses HTML.
        Object details = call(playlist, "getAttributes");
        call(details, "setName", rule.name);
        if (accent != null) applyArtwork(details, cover, portrait, accent);
        call(call(playlist, "getLibraryAttributes"), "setItemCount", songs.length);
        setDownloadState(downloads.state(false));
        call(playlist, "setRelationships", Collections.singletonMap("tracks", relationship));
        Object[] data = (Object[]) Array.newInstance(entity, 1);
        data[0] = playlist;
        response = create(REPOSITORY + "MediaApiResponse");
        call(response, "setData", (Object) data);
        call(response, "setSources", Collections.singleton(2)); // Media library
        call(response, "setRelationshipName", "tracks");
        Object builder = create(REPOSITORY + "cmd.MediaApiQueryCmd$Builder");
        call(builder, "forEntity", playlist);
        call(builder, "withSources", Collections.singleton(2));
        command = call(builder, "build");
    }

    private static Object artwork(int width, int height, String url, String accent) throws ReflectiveOperationException {
        return create(MODELS + "internals.Artwork", width, height, url, accent,
                null, null, null, null, null, null, null, null, null, null, null);
    }

    @SuppressWarnings("unchecked")
    private static void applyArtwork(Object details, String cover, String portrait, String accent) {
        try {
            Object square = call(details, "getArtwork");
            if (square == null || !accent.equals(call(square, "getBgColor"))) {
                call(details, "setArtwork", artwork(1024, 1024, cover, accent));
            }
            if (portrait == null) return;
            Object tall = artwork(1080, 1440, portrait, accent);
            Map<String, Object> existing = (Map<String, Object>) call(details, "getEditorialArtwork");
            if (existing != null) {
                try {
                    existing.put("staticDetailTall", tall);
                    return;
                } catch (UnsupportedOperationException ignored) {
                    // Preserve other flavors when the host provides an immutable map.
                }
            }
            Map<String, Object> flavors = existing == null ? new HashMap<>() : new HashMap<>(existing);
            flavors.put("staticDetailTall", tall);
            Field field = details.getClass().getDeclaredField("editorialArtwork");
            field.setAccessible(true);
            field.set(details, flavors);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Optional host metadata. The original square artwork remains usable.
        }
    }

    void setDownloadState(State state) throws ReflectiveOperationException {
        Object attributes = call(playlist, "getLibraryAttributes");
        call(attributes, "setInMyLibrary", true);
        call(attributes, "setDownloaded", state == State.DOWNLOADED);
        call(attributes, "setActionButtonState", state == State.DOWNLOADING ? 2 : state == State.DOWNLOADED ? 3 : 1);
    }

    void submit(Object model) throws ReflectiveOperationException {
        Method submit = model.getClass().getDeclaredMethod("submitPlaylistResponse",
                response.getClass(), command.getClass());
        submit.setAccessible(true);
        submit.invoke(model, response, command);
    }

    Object response() { return response; }
}
