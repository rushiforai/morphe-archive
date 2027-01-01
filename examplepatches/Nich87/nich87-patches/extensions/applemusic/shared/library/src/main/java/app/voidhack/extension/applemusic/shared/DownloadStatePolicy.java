package app.voidhack.extension.applemusic.shared;

import android.app.Activity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.invoke;

/** One entry per eligible library item, in playlist order. */
public final class DownloadStatePolicy {
    public enum State { HIDDEN, DOWNLOAD, DOWNLOADING, DOWNLOADED }

    private static final String CONTROLLER = "com.apple.android.music.download.controller.a";
    private static final String SUBSCRIPTION = MusicReflection.binding("Pb.a", "Qb.a", "cmk", "rnk");
    private static final String CONNECTIVITY = MusicReflection.binding("fc.d", "gc.d", "ir0", "lr0");
    private static final String EXPLICIT_CONTENT = MusicReflection.binding("ja.U", "ja.U", "dm7", "vm7");
    private static final String PREFERENCES = MusicReflection.binding("ja.u0", "ja.u0", "fsf", "tsf");

    public static List<Object> pending(AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
        if (!(Boolean) invoke(SUBSCRIPTION, "j")) throw new LibraryFailure("subscription_required");
        if (!(Boolean) invoke(CONTROLLER, "k")) {
            throw new LibraryFailure("download_connection");
        }
        DownloadStatePolicy policy = new DownloadStatePolicy();
        boolean explicitAllowed = explicitAllowed();
        MusicLibrary music = new MusicLibrary(cancelled);
        for (Object song : music.songs()) {
            music.checkCancelled();
            include(policy, song, explicitAllowed);
        }
        return policy.pending();
    }

    public static boolean explicitAllowed() throws ReflectiveOperationException {
        return (Boolean) invoke(EXPLICIT_CONTENT, "c");
    }

    public static void include(DownloadStatePolicy policy, Object song, boolean explicitAllowed)
            throws ReflectiveOperationException {
        Class<?> type = song.getClass();
        policy.add((Long) type.getMethod("getPersistentId").invoke(song), song,
                (Boolean) type.getMethod("isAvailable").invoke(song),
                explicitAllowed || !(Boolean) type.getMethod("isExplicit").invoke(song),
                (Boolean) type.getMethod("isDownloaded").invoke(song),
                (Boolean) type.getMethod("isDownloading").invoke(song));
    }

    public static boolean ready() throws ReflectiveOperationException {
        Object library = MusicLibrary.sharedLibrary();
        return library != null && (Boolean) call(library, "isReady");
    }

    public static void checkPolicy(Activity activity) throws ReflectiveOperationException, IOException {
        if (!(Boolean) invoke(SUBSCRIPTION, "j")) throw new LibraryFailure("subscription_required");
        if (!ready()) throw new LibraryFailure("sync_required");
        String transfer = "com.apple.android.music.settings.services.MediaTransferService";
        if (Class.forName(transfer).getField("f").get(null) == Class.forName(transfer + "$b").getField("ONGOING").get(null)) {
            throw new LibraryFailure("download_moving");
        }
        if (!(Boolean) invoke(CONTROLLER, "k") || !(Boolean) invoke(CONNECTIVITY, "f", activity)) {
            throw new LibraryFailure("download_connection");
        }
        if (!(Boolean) invoke(CONNECTIVITY, "g") && (Boolean) call(invoke(PREFERENCES, "j"), "d",
                Class.forName(PREFERENCES).getField("o").get(null), false)) {
            throw new LibraryFailure("download_data_saver");
        }
    }

    public static final class Batch {
        private final List<Object> songs;
        private int position;
        public int requested;

        public Batch(List<Object> songs) { this.songs = songs; }

        public int size() { return songs.size(); }

        public boolean step(Activity activity, AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
            checkPolicy(activity);
            boolean explicitAllowed = explicitAllowed();
            for (int end = Math.min(position + 16, songs.size()); position < end; position++) {
                if (cancelled.get()) return false;
                Object song = songs.get(position);
                if (!explicitAllowed && (Boolean) call(song, "isExplicit")) continue;
                if ((Boolean) invoke(CONTROLLER, "n", song)) continue;
                invoke(CONTROLLER, "c", activity, song, false, false, false);
                requested++;
            }
            return !cancelled.get() && position < songs.size();
        }
    }

    private static final class Item {
        final Object song;
        boolean downloaded, downloading;

        Item(Object song) { this.song = song; }
    }

    private final Map<Long, Item> items = new LinkedHashMap<>();
    private int downloaded, downloading;

    public void add(long pid, Object song, boolean available, boolean allowed, boolean complete, boolean active) {
        if (!available || !allowed || items.containsKey(pid)) return;
        items.put(pid, new Item(song));
        update(pid, complete, active);
    }

    public void update(long pid, boolean complete, boolean active) {
        Item item = items.get(pid);
        if (item == null) return;
        if (item.downloaded) downloaded--;
        if (item.downloading) downloading--;
        item.downloaded = complete;
        item.downloading = !complete && active;
        if (item.downloaded) downloaded++;
        if (item.downloading) downloading++;
    }

    public State state(boolean enqueueing) {
        if (items.isEmpty()) return State.HIDDEN;
        if (downloaded == items.size()) return State.DOWNLOADED;
        return enqueueing || downloading > 0 ? State.DOWNLOADING : State.DOWNLOAD;
    }

    public List<Object> pending() {
        List<Object> pending = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.downloaded && !item.downloading) pending.add(item.song);
        }
        return pending;
    }
}
