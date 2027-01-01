package dev.cliplink.extension.core;

import java.util.Arrays;

/**
 * The pairing link that the desktop shows as a QR code:
 * {@code clink://pair?v=1&s=<B64U secret>&d=<desktop id>&n=<percent-encoded name>&t=<expiry>}.
 * Rules are in section 6.1 of the protocol spec. The parser mirrors the Rust reference.
 */
public final class QrLink {
    public static final String PREFIX = "clink://pair?";

    private final byte[] secret;
    private final String desktopId;
    private final String name;
    private final long expiresAtSeconds;

    private QrLink(byte[] secret, String desktopId, String name, long expiresAtSeconds) {
        this.secret = secret;
        this.desktopId = desktopId;
        this.name = name;
        this.expiresAtSeconds = expiresAtSeconds;
    }

    /** A copy of the 16 secret bytes. The caller must wipe the copy when it is done. */
    public byte[] secret() {
        return secret.clone();
    }

    public String desktopId() {
        return desktopId;
    }

    /** The desktop name that the user must see before the user confirms. */
    public String name() {
        return name;
    }

    /** Expiry time in Unix seconds. */
    public long expiresAtSeconds() {
        return expiresAtSeconds;
    }

    /** Overwrites the secret in this object with zeros. */
    public void wipe() {
        Arrays.fill(secret, (byte) 0);
    }

    /** The secret must never appear in logs. */
    @Override
    public String toString() {
        return "QrLink(" + desktopId + ")";
    }

    /** Builds a link. This is used by tests and by tools. */
    public static String build(byte[] secret, String desktopId, String name, long expiresAtSeconds) {
        return PREFIX + "v=1&s=" + B64U.encode(secret) + "&d=" + desktopId + "&n="
                + PercentCodec.encode(name) + "&t=" + expiresAtSeconds;
    }

    /**
     * Reads a link. Unknown keys are ignored. Surrounding white space is removed.
     *
     * @param nowSeconds the current Unix time in seconds
     * @throws QrLinkException when the link is not valid or is expired
     */
    public static QrLink parse(String link, long nowSeconds) throws QrLinkException {
        if (link == null) {
            throw new QrLinkException(QrLinkException.NOT_A_LINK, "no link");
        }
        String trimmed = link.trim();
        if (!trimmed.startsWith(PREFIX)) {
            throw new QrLinkException(QrLinkException.NOT_A_LINK, "not a clink pair link");
        }
        String query = trimmed.substring(PREFIX.length());
        String v = null;
        String s = null;
        String d = null;
        String n = null;
        String t = null;
        int start = 0;
        while (start <= query.length()) {
            int end = query.indexOf('&', start);
            if (end < 0) {
                end = query.length();
            }
            String pair = query.substring(start, end);
            int eq = pair.indexOf('=');
            if (eq < 0) {
                throw new QrLinkException(QrLinkException.BAD_QUERY, "bad query");
            }
            String key = pair.substring(0, eq);
            String value = pair.substring(eq + 1);
            if ("v".equals(key)) {
                v = once(v, key, value);
            } else if ("s".equals(key)) {
                s = once(s, key, value);
            } else if ("d".equals(key)) {
                d = once(d, key, value);
            } else if ("n".equals(key)) {
                n = once(n, key, value);
            } else if ("t".equals(key)) {
                t = once(t, key, value);
            }
            start = end + 1;
        }
        if (v == null) {
            throw missing("v");
        }
        if (!"1".equals(v)) {
            throw new QrLinkException(QrLinkException.VERSION, "unsupported version");
        }
        if (s == null) {
            throw missing("s");
        }
        byte[] secret = B64U.decodeOrNull(s);
        if (secret == null || secret.length != Limits.SECRET_BYTES) {
            if (secret != null) {
                Arrays.fill(secret, (byte) 0);
            }
            throw new QrLinkException(QrLinkException.BAD_SECRET, "secret must be 16 bytes");
        }
        try {
            if (n == null) {
                throw missing("n");
            }
            String name;
            try {
                name = PercentCodec.decode(n);
            } catch (IllegalArgumentException e) {
                throw new QrLinkException(QrLinkException.BAD_NAME, "bad desktop name");
            }
            if (t == null) {
                throw missing("t");
            }
            long expiry = parseExpiry(t);
            if (d == null) {
                throw missing("d");
            }
            if (!DeviceIds.isValid(d)) {
                throw new QrLinkException(QrLinkException.BAD_DESKTOP_ID, "bad desktop ID");
            }
            if (name.trim().isEmpty() || Message.utf8Length(name) > Limits.MAX_NAME_BYTES) {
                throw new QrLinkException(QrLinkException.BAD_NAME, "bad desktop name");
            }
            if (nowSeconds > expiry) {
                throw new QrLinkException(QrLinkException.EXPIRED, "link has expired");
            }
            QrLink result = new QrLink(secret, d, name, expiry);
            secret = null;
            return result;
        } finally {
            if (secret != null) {
                Arrays.fill(secret, (byte) 0);
            }
        }
    }

    private static String once(String current, String key, String value) throws QrLinkException {
        if (current != null) {
            throw new QrLinkException(QrLinkException.DUPLICATE_FIELD, "repeated field " + key);
        }
        return value;
    }

    private static QrLinkException missing(String field) {
        return new QrLinkException(QrLinkException.MISSING_FIELD, "missing field " + field);
    }

    private static long parseExpiry(String text) throws QrLinkException {
        if (text.isEmpty() || text.length() > 18) {
            throw new QrLinkException(QrLinkException.BAD_EXPIRY, "bad expiry");
        }
        long value = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                throw new QrLinkException(QrLinkException.BAD_EXPIRY, "bad expiry");
            }
            value = value * 10 + (c - '0');
        }
        return value;
    }
}
