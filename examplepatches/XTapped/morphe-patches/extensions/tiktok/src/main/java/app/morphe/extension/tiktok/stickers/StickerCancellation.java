package app.morphe.extension.tiktok.stickers;

/** Cooperative cancellation for one preparation job. */
final class StickerCancellation {
    private volatile boolean cancelled;

    void cancel() {
        cancelled = true;
    }

    boolean isCancelled() {
        return cancelled || Thread.currentThread().isInterrupted();
    }

    void throwIfCancelled() throws StickerCancelledException {
        if (isCancelled()) throw new StickerCancelledException();
    }

    void sleep(long millis) throws StickerCancelledException, InterruptedException {
        long deadline = System.currentTimeMillis() + millis;
        while (System.currentTimeMillis() < deadline) {
            throwIfCancelled();
            Thread.sleep(Math.min(25, Math.max(1, deadline - System.currentTimeMillis())));
        }
        throwIfCancelled();
    }
}
