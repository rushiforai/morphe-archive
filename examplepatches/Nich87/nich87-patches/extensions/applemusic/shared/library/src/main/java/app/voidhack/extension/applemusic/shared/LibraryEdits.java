package app.voidhack.extension.applemusic.shared;

import java.io.IOException;
import java.util.List;

/** Local library operations used to apply and verify track replacements. */
public interface LibraryEdits {
    List<Object> songs() throws ReflectiveOperationException;
    List<Object> playlistSongs(long playlistId) throws ReflectiveOperationException;
    void addLibraryTracks(List<?> tracks) throws ReflectiveOperationException, IOException;
    void setTrackLikeState(long pid, Object item, int state) throws ReflectiveOperationException, IOException;
    void replacePlaylistTracks(long playlistId, List<Object> tracks) throws ReflectiveOperationException, IOException;
    void deleteTrack(long pid) throws ReflectiveOperationException, IOException;
}
