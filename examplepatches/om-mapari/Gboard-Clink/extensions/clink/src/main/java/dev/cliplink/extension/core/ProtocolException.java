package dev.cliplink.extension.core;

/** A frame or message breaks the protocol rules. The peer connection must close. */
public final class ProtocolException extends Exception {
    private static final long serialVersionUID = 1L;

    public ProtocolException(String message) {
        super(message);
    }
}
