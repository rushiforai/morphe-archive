package dev.cliplink.extension.android;

import dev.cliplink.extension.core.QrLink;
import dev.cliplink.extension.core.QrLinkException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Throttling, duplicate-detection suppression, and {@link QrLink} validation state for one
 * QR scan session. Pure Java so unit tests can exercise all edge cases without Android.
 */
final class ClinkQrScanSession {
    static final long DEFAULT_MIN_DECODE_INTERVAL_MS = 200L;
    static final long DEFAULT_ERROR_COOLDOWN_MS = 2500L;

    static final class ScanOutcome {
        enum Kind {
            NONE,
            IGNORED,
            ACCEPTED,
            REJECTED
        }

        final Kind kind;
        final String uriText;
        final String desktopName;
        final String errorCode;
        final String message;

        private ScanOutcome(Kind kind, String uriText, String desktopName,
                String errorCode, String message) {
            this.kind = kind;
            this.uriText = uriText;
            this.desktopName = desktopName;
            this.errorCode = errorCode;
            this.message = message;
        }

        static ScanOutcome none() {
            return new ScanOutcome(Kind.NONE, null, null, null, null);
        }

        static ScanOutcome ignored() {
            return new ScanOutcome(Kind.IGNORED, null, null, null, null);
        }

        static ScanOutcome accepted(String uriText, String desktopName) {
            return new ScanOutcome(Kind.ACCEPTED, uriText, desktopName, null, null);
        }

        static ScanOutcome rejected(String errorCode, String message) {
            return new ScanOutcome(Kind.REJECTED, null, null, errorCode, message);
        }
    }

    private final long minDecodeIntervalMs;
    private final long errorCooldownMs;
    private boolean accepted;
    private long lastAttemptElapsedMs = Long.MIN_VALUE;
    private byte[] lastRejectedHash;
    private long lastRejectedElapsedMs = Long.MIN_VALUE;
    private int attemptCount;

    ClinkQrScanSession() {
        this(DEFAULT_MIN_DECODE_INTERVAL_MS, DEFAULT_ERROR_COOLDOWN_MS);
    }

    ClinkQrScanSession(long minDecodeIntervalMs, long errorCooldownMs) {
        this.minDecodeIntervalMs = Math.max(0L, minDecodeIntervalMs);
        this.errorCooldownMs = Math.max(0L, errorCooldownMs);
    }

    synchronized boolean isAccepted() {
        return accepted;
    }

    /** Returns true when another frame should be decoded at {@code elapsedMs}. */
    synchronized boolean shouldAttemptDecode(long elapsedMs) {
        if (accepted) {
            return false;
        }
        if (lastAttemptElapsedMs != Long.MIN_VALUE
                && (elapsedMs - lastAttemptElapsedMs) < minDecodeIntervalMs) {
            return false;
        }
        lastAttemptElapsedMs = elapsedMs;
        return true;
    }

    /** Alternates inverted fallback across throttled decode attempts. */
    synchronized boolean nextTryInverted() {
        int current = attemptCount++;
        return (current & 1) == 1;
    }

    /**
     * Validates decoded QR text against {@link QrLink#parse(String, long)} while suppressing
     * duplicate detections and never retaining raw rejected payloads.
     */
    synchronized ScanOutcome onDecodedText(String rawText, long elapsedMs, long nowUnixSeconds) {
        if (accepted) {
            return ScanOutcome.ignored();
        }
        if (rawText == null) {
            return ScanOutcome.none();
        }
        String trimmed = rawText.trim();
        if (trimmed.isEmpty()) {
            return ScanOutcome.none();
        }
        try {
            QrLink parsed = QrLink.parse(trimmed, nowUnixSeconds);
            String desktopName = parsed.name();
            parsed.wipe();
            accepted = true;
            lastRejectedHash = null;
            return ScanOutcome.accepted(trimmed, desktopName);
        } catch (QrLinkException invalid) {
            byte[] digest = sha256(trimmed);
            if (lastRejectedHash != null
                    && Arrays.equals(lastRejectedHash, digest)
                    && lastRejectedElapsedMs != Long.MIN_VALUE
                    && (elapsedMs - lastRejectedElapsedMs) < errorCooldownMs) {
                return ScanOutcome.ignored();
            }
            lastRejectedHash = digest;
            lastRejectedElapsedMs = elapsedMs;
            return ScanOutcome.rejected(invalid.code(), userMessageFor(invalid.code()));
        }
    }

    static String userMessageFor(String code) {
        if (QrLinkException.EXPIRED.equals(code)) {
            return "This QR code has expired. Show a new QR code on your computer.";
        }
        if (QrLinkException.VERSION.equals(code)) {
            return "This link needs a newer version of the app.";
        }
        if (QrLinkException.NOT_A_LINK.equals(code)) {
            return "Not a Clink QR code. Point at the QR code on your computer.";
        }
        return "This QR code is not a valid pairing link.";
    }

    private static byte[] sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException impossible) {
            return new byte[] {(byte) text.length()};
        }
    }
}
