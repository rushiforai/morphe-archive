package dev.cliplink.extension.core;

/**
 * Events from {@link ClinkServer}. The server calls these methods on its own threads
 * (one thread for each connection). An implementation must return quickly, must be thread safe,
 * and must not call {@link ClinkServer#stop()} from inside a callback.
 */
public interface ServerListener {
    /** A paired desktop is connected and the HELLO exchange is done. */
    void onSessionOpened(PairedDesktop desktop);

    /** A session that was opened has ended. */
    void onSessionClosed(PairedDesktop desktop);

    /** Pairing worked. The desktop is saved in the store already. */
    void onPaired(PairedDesktop desktop);

    /**
     * The pairing window closed. The reason is one of "success", "expired", "too_many_attempts",
     * "cancelled", or "stopped".
     */
    void onPairingWindowClosed(String reason);

    /** The desktop sent REVOKE. The store entry is already removed. */
    void onRevoked(String desktopId);

    /**
     * A text clip arrived. The core checked the hash against the text and checked the id was new.
     * The server sends ACK after this method returns.
     */
    void onClipText(PairedDesktop from, String id, String origin, String hash, long ts, String text);

    /**
     * An image clip arrived. The core checked the size, the chunk order, and the SHA-256 hash.
     * The core did NOT decode the image. The implementation must read the real width and height
     * from the image header, and must refuse the image if they differ from the declared values
     * or break the limits, before it decodes any pixels (spec section 7.2).
     * The server sends ACK after this method returns.
     */
    void onClipImage(PairedDesktop from, String id, String origin, String hash, long ts, String mime,
            int width, int height, byte[] bytes);

    /** The desktop acknowledged a clip that this phone sent. */
    default void onAck(PairedDesktop from, String id) {
    }

    /** The desktop sent an ERROR message. */
    default void onPeerError(PairedDesktop from, String code, String message) {
    }

    /**
     * A capable desktop requested changing the shared image-sync setting.
     * Returns the confirmed state to persist and broadcast to all capable peers.
     */
    default boolean onSetImageSync(PairedDesktop from, boolean enabled) {
        return enabled;
    }
}
