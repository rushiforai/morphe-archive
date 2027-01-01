package dev.cliplink.extension.core;

import java.security.SecureRandom;
import java.util.Arrays;

/**
 * The pairing window of the phone (section 6.3 of the protocol spec).
 *
 * <p>The window holds the secret S and its expiry time. It closes on success (single use),
 * on expiry, after three failed attempts, on cancel, or when the service stops.
 * After it closes, the secret is zeroed. All methods are thread safe, and
 * {@link #handle} runs one request at a time.
 */
public final class PairingWindow {
    /** Reasons for {@link #closeReason()}. */
    public static final String SUCCESS = "success";
    public static final String EXPIRED = "expired";
    public static final String TOO_MANY_ATTEMPTS = "too_many_attempts";
    public static final String CANCELLED = "cancelled";
    public static final String STOPPED = "stopped";

    /** Codes of PAIR_ERROR. */
    public static final String NO_WINDOW_CODE = "no_window";
    public static final String BAD_PROOF_CODE = "bad_proof";
    public static final String EXPIRED_CODE = "expired";
    public static final String TOO_MANY_CODE = "too_many_attempts";
    public static final String BAD_REQUEST_CODE = "bad_request";
    public static final String VERSION_CODE = "version";

    /** The result of one request. The connection must close after it. */
    public static final class Outcome {
        /** PAIR_OK or PAIR_ERROR. */
        public final Message reply;
        /** The desktop to save. Not null only when pairing worked. */
        public final PairedDesktop desktop;

        Outcome(Message reply, PairedDesktop desktop) {
            this.reply = reply;
            this.desktop = desktop;
        }

        public boolean isSuccess() {
            return desktop != null;
        }
    }

    private final Clock clock;
    private final long expiresAtSeconds;
    private byte[] secret;
    private int failedAttempts;
    private String closeReason;

    public PairingWindow(byte[] secret16, long expiresAtSeconds, Clock clock) {
        if (secret16 == null || secret16.length != Limits.SECRET_BYTES) {
            throw new IllegalArgumentException("secret must be 16 bytes");
        }
        this.secret = secret16.clone();
        this.expiresAtSeconds = expiresAtSeconds;
        this.clock = clock;
    }

    /** True while the window is open. A window past its expiry time closes here. */
    public synchronized boolean isOpen() {
        if (secret != null && nowSeconds() > expiresAtSeconds) {
            closeLocked(EXPIRED);
        }
        return secret != null;
    }

    /** The reason of the close, or null while the window is open. */
    public synchronized String closeReason() {
        return closeReason;
    }

    public synchronized int failedAttempts() {
        return failedAttempts;
    }

    /** Closes the window. The first reason stays. A second call does nothing. */
    public synchronized void close(String reason) {
        closeLocked(reason);
    }

    private void closeLocked(String reason) {
        if (secret != null) {
            Arrays.fill(secret, (byte) 0);
            secret = null;
            closeReason = reason;
        }
    }

    private long nowSeconds() {
        return clock.nowMs() / 1000L;
    }

    /**
     * Handles one PAIR_REQUEST. The request must come from {@link Message#parseUnvalidated} so this
     * method can tell a wrong version from a bad format.
     *
     * @param request the first frame of the connection
     * @param fpPhone fingerprint of the phone certificate (64 hex characters)
     * @param fpDesktop fingerprint of the certificate that the desktop used in the handshake
     */
    public synchronized Outcome handle(Message request, String fpPhone, String fpDesktop, String phoneId,
            String phoneName, SecureRandom random) {
        if (secret == null) {
            return error(NO_WINDOW_CODE);
        }
        if (nowSeconds() > expiresAtSeconds) {
            closeLocked(EXPIRED);
            return error(EXPIRED_CODE);
        }
        if (request.type != Message.Type.PAIR_REQUEST) {
            return fail(BAD_REQUEST_CODE);
        }
        if (request.v != Limits.PROTOCOL_VERSION) {
            return fail(VERSION_CODE);
        }
        byte[] nonceD = B64U.decodeOrNull(request.nonceD);
        byte[] proofD = B64U.decodeOrNull(request.proofD);
        boolean formatOk = DeviceIds.isValid(request.desktopId)
                && Message.utf8Length(request.desktopName) <= Limits.MAX_NAME_BYTES
                && nonceD != null && nonceD.length == Limits.NONCE_BYTES
                && proofD != null && proofD.length == Limits.PROOF_BYTES
                && Hex.isValid256(fpPhone) && Hex.isValid256(fpDesktop);
        if (!formatOk) {
            return fail(BAD_REQUEST_CODE);
        }
        String expected = PairingProof.proofDesktop(secret, fpPhone, fpDesktop, request.nonceD);
        if (!PairingProof.equal(expected, request.proofD)) {
            return fail(BAD_PROOF_CODE);
        }
        byte[] nonceBytes = new byte[Limits.NONCE_BYTES];
        random.nextBytes(nonceBytes);
        String nonceP = B64U.encode(nonceBytes);
        String proofP = PairingProof.proofPhone(secret, fpPhone, fpDesktop, request.nonceD, nonceP);
        PairedDesktop desktop = new PairedDesktop(request.desktopId, request.desktopName, fpDesktop,
                clock.nowMs());
        closeLocked(SUCCESS);
        return new Outcome(Message.pairOk(phoneId, phoneName, nonceP, proofP), desktop);
    }

    private Outcome fail(String code) {
        failedAttempts++;
        if (failedAttempts >= Limits.MAX_FAILED_PAIR_ATTEMPTS) {
            closeLocked(TOO_MANY_ATTEMPTS);
            return error(TOO_MANY_CODE);
        }
        return error(code);
    }

    private static Outcome error(String code) {
        return new Outcome(Message.pairError(code, null), null);
    }
}
