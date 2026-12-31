package io.github.jibrilfr.truequeue.extension.queue;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.util.List;

import io.github.jibrilfr.truequeue.extension.app.AppContext;
import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.settings.Feature;

/** Makes sure that the queue is the same when the app opens again. */
@SuppressWarnings("unused")
public final class QueueSaving {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable SAVE = QueueSaving::saveQueueOfApp;
    /** Several changes in a row are saved once. */
    private static final long DELAY_MILLISECONDS = 1000;

    @Nullable
    private static QueueSaver saver;

    private QueueSaving() {
    }

    /** Hook: the app created what saves its queue. */
    public static void saverCreated(QueueSaver created) {
        saver = created;
    }

    /**
     * Hook: the app opens, and chooses between the queue it saved on this device and the one saved by its server.
     * The server does not know the order of the user's songs, so the queue of this device is used if it has some.
     *
     * @param savedAt When the queue of this device was saved. The most recent queue is used.
     */
    public static long savedQueueTime(long savedAt) {
        try {
            if (Feature.PERSONAL_QUEUE.isOn() && SavedQueue.exists(AppContext.get())) return Long.MAX_VALUE;
        } catch (Exception ex) {
            Log.error("savedQueueTime failed", ex);
        }
        return savedAt;
    }

    /**
     * Saves the songs of the user if they changed, and the queue of the app with them. The app often saves its queue only
     * once the next song starts, so the last changes would be lost when it closes.
     */
    static void save(List<String> songs) {
        if (!SavedQueue.save(AppContext.get(), songs)) return;
        MAIN.removeCallbacks(SAVE);
        MAIN.postDelayed(SAVE, DELAY_MILLISECONDS);
    }

    private static void saveQueueOfApp() {
        try {
            if (saver != null) saver.truequeue_save();
        } catch (Exception ex) {
            Log.error("save failed", ex);
        }
    }
}
