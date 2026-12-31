package io.github.jibrilfr.truequeue.extension.swipe;

/** Runs the commands of the app. The patch adds this interface to the class of the app that does it. */
public interface CommandRouter {

    /** @param command A command in the protobuf format. */
    void truequeue_run(byte[] command);
}
