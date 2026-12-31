package e.e.a;

/** Main-looper retry for lost decoder resources. Keep media identity, player and play intent. */
final class DecoderRetry270 implements Runnable {
    interface Target { void retryReclaimed270(DecoderRetry270 pending, Object source, Object failure); }
    private final Target target;
    private final Object source, failure;
    DecoderRetry270(Target target, Object source, Object failure) {
        this.target=target; this.source=source; this.failure=failure;
    }
    public void run() { target.retryReclaimed270(this, source, failure); }
}
