package io.github.jibrilfr.truequeue.extension.queue;

import java.util.List;

/**
 * The queue of the app. The patch adds this interface to the class of the app that edits the queue.
 *
 * <p>The app has two lists: the queue itself, and the songs that autoplay suggests after it.
 */
public interface QueueAccess {

    /** The list of the queue, which holds the playing song. */
    int QUEUE = 0;
    /** The list of the songs that autoplay suggests. */
    int SUGGESTIONS = 1;

    Object[] truequeue_items(int list);

    /** The index of the playing entry in the queue, or -1. */
    int truequeue_current();

    /** If the music plays on this device, and not on a speaker or a television. */
    boolean truequeue_isLocal();

    /** The id of an entry. It is unique until the app closes. */
    long truequeue_id(Object item);

    /** The ids of the song of an entry: one, or two if it exists both as a song and as a music video. */
    List<?> truequeue_videoIds(Object item);

    /** If an entry is a file of this device. The app never mixes them with the songs of YouTube Music. */
    boolean truequeue_isDeviceFile(Object item);

    /** Moves an entry of the queue. */
    void truequeue_move(int from, int to);

    /** Inserts entries in the queue. */
    void truequeue_insert(int index, List<Object> items);

    void truequeue_remove(int list, int index);

    /** Runs a command that adds a song. The song arrives later. */
    void truequeue_enqueue(byte[] command);

    /** Starts to call the listeners. They implement the interfaces of the app once patched. */
    void truequeue_listen(Object queueListener, Object playingListener);
}
