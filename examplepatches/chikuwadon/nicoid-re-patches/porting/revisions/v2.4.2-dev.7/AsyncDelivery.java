package e.e.a;

/** Match the object that owns a queued delivery, even when the inputs are otherwise equal. */
final class AsyncDelivery {
    private AsyncDelivery() {}

    static boolean ownedBy(Object current, Object submitted) {
        return submitted != null && current == submitted;
    }
}
