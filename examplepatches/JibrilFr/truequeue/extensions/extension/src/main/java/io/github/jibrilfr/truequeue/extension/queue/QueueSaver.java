package io.github.jibrilfr.truequeue.extension.queue;

/** Saves the queue of the app. The patch adds this interface to the class of the app that does it. */
public interface QueueSaver {

    /** Saves the queue now. Call on the main thread. */
    void truequeue_save();
}
