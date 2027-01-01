package dev.cliplink.extension.core;

/** The pairing link is not valid. {@link #code()} is a short machine-readable reason. */
public final class QrLinkException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Reasons. */
    public static final String NOT_A_LINK = "not_a_link";
    public static final String EXPIRED = "expired";
    public static final String VERSION = "version";
    public static final String MISSING_FIELD = "missing_field";
    public static final String DUPLICATE_FIELD = "duplicate_field";
    public static final String BAD_SECRET = "bad_secret";
    public static final String BAD_DESKTOP_ID = "bad_desktop_id";
    public static final String BAD_NAME = "bad_name";
    public static final String BAD_EXPIRY = "bad_expiry";
    public static final String BAD_QUERY = "bad_query";

    private final String code;

    public QrLinkException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
