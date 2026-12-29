package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.voidhack.extension.applemusic.library.MusicReflection.call;
import static app.voidhack.extension.applemusic.library.MusicReflection.invoke;

final class LibraryDownloads {
    private static final String CONTROLLER = "com.apple.android.music.download.controller.a";
    private static final String SUBSCRIPTION = MusicReflection.binding("Pb.a", "Qb.a", "cmk", "rnk");
    private static final String CONNECTIVITY = MusicReflection.binding("fc.d", "gc.d", "ir0", "lr0");
    private static final String EXPLICIT_CONTENT = MusicReflection.binding("ja.U", "ja.U", "dm7", "vm7");
    private static final String PREFERENCES = MusicReflection.binding("ja.u0", "ja.u0", "fsf", "tsf");

    static List<Object> pending(AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
        if (!(Boolean) invoke(SUBSCRIPTION, "j")) throw new LibraryFailure("subscription_required");
        if (!(Boolean) invoke(CONTROLLER, "k")) {
            throw new LibraryFailure("download_connection");
        }
        SmartPlaylistDownloadPolicy policy = new SmartPlaylistDownloadPolicy();
        boolean explicitAllowed = explicitAllowed();
        MusicLibrary music = new MusicLibrary(cancelled);
        for (Object song : music.songs()) {
            music.checkCancelled();
            include(policy, song, explicitAllowed);
        }
        return policy.pending();
    }

    static boolean explicitAllowed() throws ReflectiveOperationException {
        return (Boolean) invoke(EXPLICIT_CONTENT, "c");
    }

    static void include(SmartPlaylistDownloadPolicy policy, Object song, boolean explicitAllowed)
            throws ReflectiveOperationException {
        Class<?> type = song.getClass();
        policy.add((Long) type.getMethod("getPersistentId").invoke(song), song,
                (Boolean) type.getMethod("isAvailable").invoke(song),
                explicitAllowed || !(Boolean) type.getMethod("isExplicit").invoke(song),
                (Boolean) type.getMethod("isDownloaded").invoke(song),
                (Boolean) type.getMethod("isDownloading").invoke(song));
    }

    static boolean ready() throws ReflectiveOperationException {
        Object library = MusicLibrary.sharedLibrary();
        return library != null && (Boolean) call(library, "isReady");
    }

    private LibraryDownloads() {}

    static void checkPolicy(Activity activity) throws ReflectiveOperationException, IOException {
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

    static final class Batch {
        private final List<Object> songs;
        private int position;
        int requested;

        Batch(List<Object> songs) { this.songs = songs; }

        boolean step(Activity activity, AtomicBoolean cancelled) throws ReflectiveOperationException, IOException {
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

    static final class Queue {
        private final LibraryTools tools;
        private final Batch batch;
        private final Handler main = new Handler(Looper.getMainLooper());

        Queue(LibraryTools tools, List<Object> songs) { this.tools = tools; batch = new Batch(songs); }

        void next() {
            Activity activity = tools.getActivity();
            if (activity == null || !tools.isResumed()) { tools.resumeDownloads = this; return; }
            try {
                boolean more = batch.step(activity, tools.cancelled);
                tools.setProgress("download_progress", batch.requested, batch.songs.size());
                if (more) main.post(this::next);
                else tools.finishDownloads(batch.requested);
            } catch (ReflectiveOperationException | IOException | RuntimeException exception) {
                tools.failDownloads(batch.requested, exception);
            }
        }
    }
}
