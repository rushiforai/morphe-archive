package io.github.jibrilfr.truequeue.extension.queue;

/** The scrolling list of the app. The patch adds this interface to its class. */
public interface ListAccess {

    /** @param decoration A {@link SectionDecoration}, which has the class the app expects once patched. */
    void truequeue_addDecoration(Object decoration);

    /** Measures and draws the decorations again. */
    void truequeue_refreshDecorations();
}
