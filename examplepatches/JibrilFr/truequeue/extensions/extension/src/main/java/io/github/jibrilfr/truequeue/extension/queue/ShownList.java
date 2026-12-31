package io.github.jibrilfr.truequeue.extension.queue;

/**
 * The queue as the user sees it, which changes while an entry is dragged. The patch adds this interface to its class.
 */
public interface ShownList {

    int truequeue_size();

    /** @return A reference to the entry. */
    Object truequeue_get(int index);
}
