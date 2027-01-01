package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import app.voidhack.extension.applemusic.shared.DownloadStatePolicy.Batch;

import java.io.IOException;
import java.util.List;

final class LibraryDownloads {
    private LibraryDownloads() {}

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
                tools.setProgress("download_progress", batch.requested, batch.size());
                if (more) main.post(this::next);
                else tools.finishDownloads(batch.requested);
            } catch (ReflectiveOperationException | IOException | RuntimeException exception) {
                tools.failDownloads(batch.requested, exception);
            }
        }
    }
}
