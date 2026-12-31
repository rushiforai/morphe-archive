package io.github.jibrilfr.truequeue.extension.queue;

/**
 * Told by the app when another entry of the queue plays. The patch makes it implement the interface of the app, whose
 * methods all call {@link QueueKeeper#changed()}.
 */
final class PlayingListener {
}
