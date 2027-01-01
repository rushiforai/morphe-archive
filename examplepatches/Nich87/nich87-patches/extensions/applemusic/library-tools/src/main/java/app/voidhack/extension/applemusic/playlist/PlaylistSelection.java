package app.voidhack.extension.applemusic.playlist;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** The ordered selection doubles as the remaining native save queue. */
final class PlaylistSelection {
    private final LinkedHashMap<Long, Object> selected = new LinkedHashMap<>();
    private final Set<Long> added = new LinkedHashSet<>();
    private boolean processing;

    boolean contains(long pid) {
        return selected.containsKey(pid);
    }

    boolean wasAdded(long pid) {
        return added.contains(pid);
    }

    void toggle(long pid, Object playlist) {
        if (!processing && selected.remove(pid) == null) selected.put(pid, playlist);
    }

    boolean canConfirm() {
        return !selected.isEmpty() && !processing;
    }

    boolean processing() {
        return processing;
    }

    void begin() {
        if (canConfirm()) processing = true;
    }

    Object current() {
        return selected.values().iterator().next();
    }

    /** Only the final success lets Apple's coroutine dismiss the picker. */
    boolean complete(boolean success) {
        if (!processing) return false;
        if (success) {
            Long pid = selected.keySet().iterator().next();
            selected.remove(pid);
            added.add(pid);
        }
        processing = success && !selected.isEmpty();
        return success && !processing;
    }

    void cancel() {
        selected.clear();
        processing = false;
    }

    /** A folder opens another dialog host. Returning restores the previous host. */
    static final class Dialogs {
        private final Map<Object, PlaylistSelection> sessions = new WeakHashMap<>();
        private PlaylistSelection pendingFolder;

        void enterFolder(PlaylistSelection selection) {
            pendingFolder = selection;
        }

        void clearPendingFolder(PlaylistSelection selection) {
            if (pendingFolder == selection) pendingFolder = null;
        }

        PlaylistSelection open(Object host, boolean folder) {
            PlaylistSelection selection = folder ? pendingFolder : null;
            pendingFolder = null;
            if (selection == null) selection = sessions.get(host);
            if (selection == null) selection = new PlaylistSelection();
            sessions.put(host, selection);
            return selection;
        }
    }
}
