package io.github.jibrilfr.truequeue.extension.queue;

/**
 * An entry of the queue that exists both as a song and as a music video. The patch adds this interface to its class.
 */
public interface VersionedItem {

    /** Uses the song or the video, depending on what the player plays now. */
    void truequeue_followPlayer();
}
