package app.voidhack.extension.applemusic.shared;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.voidhack.extension.applemusic.shared.MusicReflection.binding;
import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.create;
import static app.voidhack.extension.applemusic.shared.MusicReflection.invoke;

public final class MusicLibrary implements LibraryEdits {
    private static final String NATIVE = "com.apple.android.medialibrary.javanative.medialibrary.";
    public static final String ENTITY_CONVERTER = binding("C6.a", "C6.a", "u7i", "p9i");
    public final Object library;
    final Object pointer;
    public final Object nativeLibrary;
    final AtomicBoolean cancelled;
    private final ItemVisitor itemVisitor;

    // The entity is borrowed for this call only. Its native handle closes after conversion.
    public interface ItemVisitor {
        void accept(Object song, Object entity) throws ReflectiveOperationException;
    }

    public static Object sharedLibrary() throws ReflectiveOperationException {
        return invoke("com.apple.android.medialibrary.library.a", binding("d0", "h0"));
    }

    public MusicLibrary(AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
        this(cancelled, null);
    }

    public MusicLibrary(AtomicBoolean cancelled, ItemVisitor itemVisitor) throws ReflectiveOperationException, IOException {
        this.cancelled = cancelled;
        this.itemVisitor = itemVisitor;
        library = sharedLibrary();
        if (library == null || !(Boolean) call(library, "isReady")) {
            throw new LibraryFailure("sync_required");
        }
        pointer = call(library, binding("n", "m"));
        nativeLibrary = call(pointer, "get");
    }

    public void checkCancelled() {
        if (cancelled.get()) throw new CancellationException();
    }

    public static List<Object> readSongs(AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
        return new MusicLibrary(cancelled).songs();
    }

    public List<Object> songs() throws ReflectiveOperationException {
        return query("queryItemsFromLibrary", null, false);
    }

    public interface HistoryVisitor {
        void accept(Object song) throws ReflectiveOperationException;
    }

    public void forEachHistorySong(HistoryVisitor visitor) throws ReflectiveOperationException {
        checkCancelled();
        try (MusicReflection.Handle results = new MusicReflection.Handle(
                call(nativeLibrary, "queryItemsFromHistoryPlaylist"))) {
            Object result = results.get();
            int count = (Integer) call(result, "numOfItems");
            for (int i = 0; i < count; i++) {
                checkCancelled();
                try (MusicReflection.Handle entity = new MusicReflection.Handle(call(result, "getItemAtIdx", i))) {
                    try {
                        Object song = invoke(ENTITY_CONVERTER, "g", entity.value);
                        if (song != null && "com.apple.android.music.model.Song".equals(song.getClass().getName())) {
                            visitor.accept(song);
                        }
                    } catch (InvocationTargetException ignored) {
                        // Apple's converter rejects invalid and unsupported media entities.
                    }
                }
            }
        }
    }

    public List<Object> playlists() throws ReflectiveOperationException {
        return query("queryPlaylistsFromLibrary", null, true);
    }

    public List<Object> playlistSongs(Object playlist) throws ReflectiveOperationException {
        long id = (Long) call(playlist, "getPersistentId");
        return playlistSongs(id);
    }

    public List<Object> playlistSongs(long id) throws ReflectiveOperationException {
        try (MusicReflection.Handle item = itemInfo(1, 1, id)) {
            return query("queryItemsFromPlaylist", item.value, false);
        }
    }

    private List<Object> query(String method, Object item, boolean playlists) throws ReflectiveOperationException {
        checkCancelled();
        Object builder = create(playlists
                ? binding("N6.i$a", "N6.i$a", "ocg$a", "vcg$a")
                : binding("N6.f$a", "N6.f$a", "z0a$a", "d2a$a"));
        Object params = call(builder, "a");
        if (item != null) {
            String sortType = binding("N6.l", "N6.l", "b5k", "k6k");
            Object sort = invoke(sortType, "a", Class.forName(sortType + "$a").getField("NONE").get(null));
            call(params, binding("d", "f"), sort);
        }
        try (MusicReflection.Handle nativeParams = new MusicReflection.Handle(call(params, "i"))) {
            Object raw = item == null ? call(nativeLibrary, method, nativeParams.value)
                    : call(nativeLibrary, method, item, nativeParams.value);
            try (MusicReflection.Handle results = new MusicReflection.Handle(raw)) {
                Object result = results.get();
                int count = (Integer) call(result, "numOfItems");
                List<Object> items = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    checkCancelled();
                    try (MusicReflection.Handle entity = new MusicReflection.Handle(call(result, "getItemAtIdx", i))) {
                        Object model = invoke(ENTITY_CONVERTER, playlists ? "i" : "g", entity.value);
                        if (!playlists && itemVisitor != null && model != null) itemVisitor.accept(model, entity.get());
                        items.add(model);
                    }
                }
                return items;
            }
        }
    }

    public static MusicReflection.Handle itemInfo(int type, int idType, long id) throws ReflectiveOperationException {
        return new MusicReflection.Handle(invoke(NATIVE + "query.SVItemInfo$SVItemInfoNative", "create", type, idType, id));
    }

    public void refreshCatalogItem(String catalogId) throws ReflectiveOperationException, IOException {
        try (MusicReflection.Handle item = itemInfo(0, 3, Long.parseLong(catalogId));
             MusicReflection.Handle vector = new MusicReflection.Handle(create(NATIVE + "query.ItemInfoVector$ItemInfoVectorNative"))) {
            call(vector.value, "pushBack", item.value);
            // The native metadata-refresh path explicitly disables cloud-library addition.
            try (MusicReflection.Handle result = new MusicReflection.Handle(call(nativeLibrary, "addStoreItemToLibrary", vector.value, false))) {
                checkError(result.value);
            }
        }
    }

    public void addLibraryTracks(List<?> tracks) throws ReflectiveOperationException, IOException {
        for (int start = 0; start < tracks.size(); start += 100) {
            checkCancelled();
            List<MusicReflection.Handle> handles = new ArrayList<>();
            try (MusicReflection.Handle vector = new MusicReflection.Handle(create(NATIVE + "query.ItemInfoVector$ItemInfoVectorNative"))) {
                try {
                    for (Object track : tracks.subList(start, Math.min(start + 100, tracks.size()))) {
                        MusicReflection.Handle item = itemInfo(0, 3, Long.parseLong(stringField(track, "catalogId")));
                        handles.add(item);
                        call(vector.value, "pushBack", item.value);
                    }
                    try (MusicReflection.Handle error = new MusicReflection.Handle(call(nativeLibrary, "addStoreItemToLibrary", vector.value, true))) {
                        checkError(error.value);
                    }
                } finally {
                    for (MusicReflection.Handle handle : handles) handle.close();
                }
            }
        }
    }

    public long createPlaylist(Object playlist, List<Object> tracks) throws ReflectiveOperationException, IOException {
        checkCancelled();
        String type = NATIVE + "playlist.SVPlaylistSessionNative$SVPlaylistCreateSession";
        try (MusicReflection.Handle session = new MusicReflection.Handle(invoke(type, "create", pointer, -1L, false))) {
            Object editor = session.get();
            call(editor, "init");
            boolean saved = false;
            try {
                setProperty(editor, 0, stringField(playlist, "name"));
                setProperty(editor, 1, stringField(playlist, "description"));
                if (!tracks.isEmpty()) setPlaylistTracks(editor, tracks);
                checkCancelled();
                try (MusicReflection.Handle result = new MusicReflection.Handle(call(editor, "save"))) {
                    checkError(call(result.value, "getMediaError"));
                }
                saved = true;
                return (Long) call(editor, "persistentID");
            } finally {
                if (!saved) call(editor, "cancel");
            }
        }
    }

    public void replacePlaylistTracks(long playlistPersistentId, List<Object> orderedTracks) throws ReflectiveOperationException, IOException {
        checkCancelled();
        String editType = NATIVE + "playlist.SVPlaylistSessionNative$SVPlaylistEditSession";
        String lookupVectorType = NATIVE + "ssnetwork.LookupItem$LookupItemPtrVector";
        String int64VectorType = "com.apple.android.mediaservices.javanative.common.Int64Vector$Int64VectorNative";
        try (MusicReflection.Handle session = new MusicReflection.Handle(invoke(editType, "create", pointer, playlistPersistentId))) {
            Object editor = session.get();
            call(editor, "init");
            boolean saved = false;
            try {
                List<Long> pids = new ArrayList<>(orderedTracks.size());
                try (MusicReflection.Handle missing = new MusicReflection.Handle(create(lookupVectorType))) {
                    long unresolved = 0;
                    for (Object track : orderedTracks) {
                        checkCancelled();
                        long pid = (Long) call(track, "getPersistentId");
                        pids.add(pid);
                        if (pid == 0L) {
                            try (MusicReflection.Handle lookup = new MusicReflection.Handle(invoke(NATIVE + "ssnetwork.a", "a", track))) {
                                call(missing.value, "resize", unresolved + 1);
                                call(missing.value, "put", unresolved++, lookup.value);
                            }
                        }
                    }
                    if (unresolved > 0) {
                        try (MusicReflection.Handle imported = new MusicReflection.Handle(call(editor, "importItems", missing.value))) {
                            for (int i = 0; i < orderedTracks.size(); i++) {
                                if (pids.get(i) != 0L) continue;
                                checkCancelled();
                                long importedPid = (Long) call(imported.get(), "at", MusicReflection.text(orderedTracks.get(i), "getId"));
                                if (importedPid == 0L) throw new LibraryFailure("playlist_unresolved");
                                pids.set(i, importedPid);
                            }
                        }
                    }
                }
                try (MusicReflection.Handle pidVector = new MusicReflection.Handle(create(int64VectorType, pids))) {
                    call(editor, "setIdsToAdd", pidVector.value, true);
                }
                checkCancelled();
                try (MusicReflection.Handle result = new MusicReflection.Handle(call(editor, "save"))) {
                    checkError(call(result.value, "getMediaError"));
                }
                saved = true;
            } finally {
                if (!saved) call(editor, "cancel");
            }
        }
    }

    public void deleteTrack(long persistentId) throws ReflectiveOperationException, IOException {
        checkCancelled();
        try (MusicReflection.Handle item = itemInfo(0, 1, persistentId);
             MusicReflection.Handle result = new MusicReflection.Handle(call(nativeLibrary, "deleteFromLibrary", item.value, false))) {
            checkError(call(result.value, "getMediaError"));
        }
    }

    public Map<Long, String> queryArtworkUrls(List<Long> persistentIds) {
        Map<Long, String> urls = new LinkedHashMap<>();
        if (persistentIds == null || persistentIds.isEmpty()) return urls;
        List<MusicReflection.Handle> itemHandles = new ArrayList<>();
        try (MusicReflection.Handle vector = new MusicReflection.Handle(create(NATIVE + "query.ItemInfoVector$ItemInfoVectorNative"))) {
            try {
                for (Long pid : persistentIds) {
                    if (pid == null || pid == 0L) continue;
                    MusicReflection.Handle item = itemInfo(0, 1, pid);
                    itemHandles.add(item);
                    call(vector.value, "pushBack", item.value);
                }
                if (itemHandles.isEmpty()) return urls;
                try (MusicReflection.Handle results = new MusicReflection.Handle(
                        call(nativeLibrary, "queryArtworkTokens", vector.value, 1, false))) {
                    Object resObj = results.get();
                    if (resObj == null) return urls;
                    for (Long pid : persistentIds) {
                        if (pid == null || pid == 0L) continue;
                        try (MusicReflection.Handle infoVec = new MusicReflection.Handle(
                                call(resObj, "getArtworkInfoForPersistentID", pid))) {
                            Object vecObj = infoVec.get();
                            if (vecObj == null) continue;
                            long size = (Long) call(vecObj, "size");
                            for (long i = 0L; i < size; i++) {
                                Object ptr = call(vecObj, "get", i);
                                Object info = ptr == null ? null : call(ptr, "get");
                                if (info == null) continue;
                                Object raw = call(info, "_artworkURL");
                                if (raw instanceof String && !((String) raw).trim().isEmpty()) {
                                    urls.put(pid, ((String) raw).trim());
                                    break;
                                }
                            }
                        } catch (ReflectiveOperationException | RuntimeException ignored) {}
                    }
                }
            } finally {
                for (MusicReflection.Handle handle : itemHandles) handle.close();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
        return urls;
    }

    public void setTrackLikeState(long persistentId, Object trackItem, int likeState) throws ReflectiveOperationException, IOException {
        checkCancelled();
        String lookupVectorType = NATIVE + "ssnetwork.LookupItem$LookupItemPtrVector";
        try (MusicReflection.Handle item = itemInfo(0, 1, persistentId);
             MusicReflection.Handle itemVector = new MusicReflection.Handle(create(NATIVE + "query.ItemInfoVector$ItemInfoVectorNative"));
             MusicReflection.Handle lookupVector = new MusicReflection.Handle(create(lookupVectorType));
             MusicReflection.Handle lookup = new MusicReflection.Handle(invoke(NATIVE + "ssnetwork.a", "a", trackItem))) {
            call(item.get(), "setLikeState", likeState);
            call(itemVector.value, "pushBack", item.value);
            call(lookupVector.value, "resize", 1L);
            call(lookupVector.value, "put", 0L, lookup.value);
            try (MusicReflection.Handle result = new MusicReflection.Handle(call(nativeLibrary, "setEntitiesLikeState",
                    itemVector.value, lookupVector.value, true))) {
                checkError(call(result.value, "getMediaError"));
            }
        }
    }

    public static boolean isEditableUserPlaylist(Object playlist) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(call(playlist, "isEditable"))
                && !Boolean.TRUE.equals(call(playlist, "isSmart"))
                && !Boolean.TRUE.equals(call(playlist, "isFolder"))
                && !Boolean.TRUE.equals(call(playlist, "isFavoritesPlaylist"))
                && !Boolean.TRUE.equals(call(playlist, "isSubscribed"))
                && !Boolean.TRUE.equals(call(playlist, "isCollaborative"));
    }

    private void setPlaylistTracks(Object editor, List<Object> tracks) throws ReflectiveOperationException, IOException {
        String vectorType = NATIVE + "ssnetwork.LookupItem$LookupItemPtrVector";
        try (MusicReflection.Handle vector = new MusicReflection.Handle(create(vectorType, (long) tracks.size()));
             MusicReflection.Handle missing = new MusicReflection.Handle(create(vectorType))) {
            long unresolved = 0;
            for (int i = 0; i < tracks.size(); i++) {
                checkCancelled();
                try (MusicReflection.Handle lookup = new MusicReflection.Handle(invoke(NATIVE + "ssnetwork.a", "a", tracks.get(i)))) {
                    call(vector.value, "put", (long) i, lookup.value);
                    if ((Long) call(tracks.get(i), "getPersistentId") == 0) {
                        call(missing.value, "resize", unresolved + 1);
                        call(missing.value, "put", unresolved++, lookup.value);
                    }
                }
            }
            if (unresolved > 0) {
                try (MusicReflection.Handle imported = new MusicReflection.Handle(call(editor, "importItems", missing.value))) {
                    for (int i = 0; i < tracks.size(); i++) {
                        if ((Long) call(tracks.get(i), "getPersistentId") != 0) continue;
                        checkCancelled();
                        long id = (Long) call(imported.get(), "at", MusicReflection.text(tracks.get(i), "getId"));
                        if (id == 0) throw new LibraryFailure("playlist_unresolved");
                        try (MusicReflection.Handle lookup = new MusicReflection.Handle(call(vector.value, "get", (long) i))) {
                            call(lookup.get(), "setValueForKeyLongLong", "persistentId", id);
                        }
                    }
                }
            }
            call(editor, "setItemsToSave", vector.value);
        }
    }

    public static Object catalogSong(Object track) throws ReflectiveOperationException {
        return catalogSong(stringField(track, "catalogId"), stringField(track, "title"), stringField(track, "artist"), stringField(track, "album"), booleanField(track, "musicVideo"));
    }

    public static Object catalogSong(String catalogId, String title, String artist, String album, boolean musicVideo) throws ReflectiveOperationException {
        Object song = create("com.apple.android.music.model." + (musicVideo ? "MusicVideo" : "Song"));
        call(song, "setId", catalogId);
        call(song, "setSubscriptionStoreId", catalogId);
        call(song, "setTitle", title == null ? "" : title);
        call(song, "setArtistName", artist == null ? "" : artist);
        call(song, "setCollectionName", album == null ? "" : album);
        return song;
    }

    private static String stringField(Object value, String name) throws ReflectiveOperationException {
        java.lang.reflect.Field field = value.getClass().getDeclaredField(name);
        field.setAccessible(true);
        Object result = field.get(value);
        return result == null ? "" : String.valueOf(result);
    }

    private static boolean booleanField(Object value, String name) throws ReflectiveOperationException {
        java.lang.reflect.Field field = value.getClass().getDeclaredField(name);
        field.setAccessible(true);
        Object result = field.get(value);
        return result instanceof Boolean && (Boolean) result;
    }

    private static void setProperty(Object session, int property, String value) throws ReflectiveOperationException, IOException {
        byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try (MusicReflection.Handle data = new MusicReflection.Handle(invoke(
                "com.apple.android.mediaservices.javanative.common.Data$DataPtr", "create", bytes, bytes.length, true))) {
            try (MusicReflection.Handle error = new MusicReflection.Handle(call(session, "setPlaylistProperty", property, data.value))) {
                checkError(error.value);
            }
        }
    }

    private static void checkError(Object error) throws ReflectiveOperationException, IOException {
        int code = (Integer) call(error, "errorCode");
        if (code != 0) throw new LibraryFailure("native_error", code);
    }
}
