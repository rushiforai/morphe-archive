package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import org.junit.Test;

/** Test vectors from section 10 of the protocol spec, QR link rules, and the pairing window. */
public class PairingTest {
    static final byte[] SECRET = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);
    static final String FP_P = repeat('a');
    static final String FP_D = repeat('b');
    static final String NONCE_D = "AAECAwQFBgcICQoLDA0ODw";
    static final String NONCE_P = "EBESExQVFhcYGRobHB0eHw";
    static final String PROOF_D = "zQuYHpJfFEnDYbM6exRx-TSCIrvsJZYBEyZN0C_5rCo";
    static final String PROOF_P = "FgmOtrKcFVnIm3oYUyBwEIDqI7oKpCMTXDZw6G_Qg20";
    static final String DESKTOP_ID = "mfrggzdfmztwq2lknnwg23tpoa";
    static final String PHONE_ID = "gezdgnbvgy3tqojqgezdgnbvgy";
    static final String LINK =
            "clink://pair?v=1&s=MDEyMzQ1Njc4OWFiY2RlZg&d=mfrggzdfmztwq2lknnwg23tpoa&n=My%20PC&t=1767000120";

    private static String repeat(char c) {
        char[] chars = new char[64];
        Arrays.fill(chars, c);
        return new String(chars);
    }

    // -------------------------------------------------------------------------------------
    // Proofs
    // -------------------------------------------------------------------------------------

    @Test
    public void proofDesktopMatchesTheSpecVector() {
        assertEquals(PROOF_D, PairingProof.proofDesktop(SECRET, FP_P, FP_D, NONCE_D));
    }

    @Test
    public void proofPhoneMatchesTheSpecVector() {
        assertEquals(PROOF_P, PairingProof.proofPhone(SECRET, FP_P, FP_D, NONCE_D, NONCE_P));
    }

    @Test
    public void proofsDependOnEveryInput() {
        String base = PairingProof.proofDesktop(SECRET, FP_P, FP_D, NONCE_D);
        byte[] other = SECRET.clone();
        other[0] ^= 1;
        assertFalse(base.equals(PairingProof.proofDesktop(other, FP_P, FP_D, NONCE_D)));
        assertFalse(base.equals(PairingProof.proofDesktop(SECRET, repeat('c'), FP_D, NONCE_D)));
        assertFalse(base.equals(PairingProof.proofDesktop(SECRET, FP_P, repeat('c'), NONCE_D)));
        assertFalse(base.equals(PairingProof.proofDesktop(SECRET, FP_P, FP_D, NONCE_P)));
        assertFalse(base.equals(PairingProof.proofPhone(SECRET, FP_P, FP_D, NONCE_D, NONCE_P)));
    }

    @Test
    public void proofCompareIsExact() {
        assertTrue(PairingProof.equal(PROOF_D, PROOF_D));
        assertFalse(PairingProof.equal(PROOF_D, PROOF_P));
        assertFalse(PairingProof.equal(PROOF_D, PROOF_D.substring(1)));
        assertFalse(PairingProof.equal(PROOF_D, ""));
    }

    // -------------------------------------------------------------------------------------
    // QR link
    // -------------------------------------------------------------------------------------

    @Test
    public void qrLinkBuildMatchesTheSpecVector() {
        assertEquals(LINK, QrLink.build(SECRET, DESKTOP_ID, "My PC", 1767000120L));
    }

    @Test
    public void qrLinkParsesTheSpecVector() throws Exception {
        QrLink link = QrLink.parse(LINK, 1767000000L);
        assertTrue(Arrays.equals(SECRET, link.secret()));
        assertEquals(DESKTOP_ID, link.desktopId());
        assertEquals("My PC", link.name());
        assertEquals(1767000120L, link.expiresAtSeconds());
    }

    @Test
    public void qrLinkDecodesPercentEscapes() throws Exception {
        String text = "Dhiraj\u2019s PC \uD83D\uDE42 & co";
        QrLink link = QrLink.parse(QrLink.build(SECRET, DESKTOP_ID, text, 100), 50);
        assertEquals(text, link.name());
    }

    @Test
    public void qrLinkAcceptsTheExpiryTimeItself() throws Exception {
        QrLink.parse(LINK, 1767000120L); // now == t is allowed
    }

    @Test
    public void qrLinkRefusesAnExpiredLink() {
        expect(QrLinkException.EXPIRED, LINK, 1767000121L);
    }

    @Test
    public void qrLinkRefusesWrongVersions() {
        expect(QrLinkException.VERSION, LINK.replace("v=1", "v=2"), 0);
        expect(QrLinkException.VERSION, LINK.replace("v=1", "v=01"), 0);
        expect(QrLinkException.VERSION, LINK.replace("v=1", "v="), 0);
    }

    @Test
    public void qrLinkRefusesMissingFields() {
        expect(QrLinkException.MISSING_FIELD, LINK.replace("v=1&", ""), 0);
        expect(QrLinkException.MISSING_FIELD, LINK.replace("&s=MDEyMzQ1Njc4OWFiY2RlZg", ""), 0);
        expect(QrLinkException.MISSING_FIELD, LINK.replace("&d=mfrggzdfmztwq2lknnwg23tpoa", ""), 0);
        expect(QrLinkException.MISSING_FIELD, LINK.replace("&n=My%20PC", ""), 0);
        expect(QrLinkException.MISSING_FIELD, LINK.replace("&t=1767000120", ""), 0);
    }

    @Test
    public void qrLinkRefusesRepeatedFields() {
        expect(QrLinkException.DUPLICATE_FIELD, LINK + "&t=1767000120", 0);
        expect(QrLinkException.DUPLICATE_FIELD, LINK + "&s=MDEyMzQ1Njc4OWFiY2RlZg", 0);
    }

    @Test
    public void qrLinkRefusesABadSecret() {
        expect(QrLinkException.BAD_SECRET, LINK.replace("MDEyMzQ1Njc4OWFiY2RlZg", "MDEyMzQ1Njc4OWFiY2Rl"), 0);
        expect(QrLinkException.BAD_SECRET, LINK.replace("MDEyMzQ1Njc4OWFiY2RlZg", "MDEyMzQ1Njc4OWFiY2RlZgAA"), 0);
        expect(QrLinkException.BAD_SECRET, LINK.replace("MDEyMzQ1Njc4OWFiY2RlZg", "MDEyMzQ1Njc4OWFiY2RlZg=="), 0);
        expect(QrLinkException.BAD_SECRET, LINK.replace("MDEyMzQ1Njc4OWFiY2RlZg", "MDEyMzQ1Njc4OWFi+2RlZg"), 0);
        expect(QrLinkException.BAD_SECRET, LINK.replace("MDEyMzQ1Njc4OWFiY2RlZg", ""), 0);
    }

    @Test
    public void qrLinkRefusesABadDesktopId() {
        expect(QrLinkException.BAD_DESKTOP_ID, LINK.replace("mfrggzdfmztwq2lknnwg23tpoa", "short"), 0);
        expect(QrLinkException.BAD_DESKTOP_ID, LINK.replace("mfrggzdfmztwq2lknnwg23tpoa", "MFRGGZDFMZTWQ2LKNNWG23TPOA"), 0);
    }

    @Test
    public void qrLinkRefusesBadNames() {
        expect(QrLinkException.BAD_NAME, LINK.replace("My%20PC", "My%2"), 0);
        expect(QrLinkException.BAD_NAME, LINK.replace("My%20PC", "%FF"), 0);
        expect(QrLinkException.BAD_NAME, LINK.replace("My%20PC", "caf\u00e9"), 0);
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 65; i++) {
            longName.append('a');
        }
        expect(QrLinkException.BAD_NAME, LINK.replace("My%20PC", longName.toString()), 0);
    }

    @Test
    public void qrLinkAcceptsANameOfExactly64Bytes() throws Exception {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 64; i++) {
            name.append('a');
        }
        assertEquals(64, QrLink.parse(LINK.replace("My%20PC", name.toString()), 0).name().length());
    }

    @Test
    public void qrLinkRefusesBadExpiry() {
        expect(QrLinkException.BAD_EXPIRY, LINK.replace("t=1767000120", "t=abc"), 0);
        expect(QrLinkException.BAD_EXPIRY, LINK.replace("t=1767000120", "t="), 0);
        expect(QrLinkException.BAD_EXPIRY, LINK.replace("t=1767000120", "t=-5"), 0);
        expect(QrLinkException.BAD_EXPIRY, LINK.replace("t=1767000120", "t=+5"), 0);
        expect(QrLinkException.BAD_EXPIRY, LINK.replace("t=1767000120", "t=99999999999999999999"), 0);
    }

    @Test
    public void qrLinkRefusesOtherSchemesAndBadQueries() {
        expect(QrLinkException.NOT_A_LINK, "https://example.com/?v=1", 0);
        expect(QrLinkException.NOT_A_LINK, "clink://other?v=1", 0);
        expect(QrLinkException.NOT_A_LINK, "", 0);
        expect(QrLinkException.BAD_QUERY, LINK + "&junk", 0);
        expect(QrLinkException.BAD_QUERY, LINK + "&", 0);
        expect(QrLinkException.BAD_QUERY, "clink://pair?", 0);
    }

    @Test
    public void qrLinkIgnoresUnknownKeysAndWhiteSpace() throws Exception {
        QrLink link = QrLink.parse("  " + LINK + "&x=1\n", 0);
        assertEquals("My PC", link.name());
    }

    @Test
    public void qrLinkNullIsNotALink() {
        try {
            QrLink.parse(null, 0);
            fail();
        } catch (QrLinkException e) {
            assertEquals(QrLinkException.NOT_A_LINK, e.code());
        }
    }

    @Test
    public void qrLinkWipeZerosTheSecretAndToStringHidesIt() throws Exception {
        QrLink link = QrLink.parse(LINK, 0);
        assertFalse(link.toString().contains("MDEy"));
        link.wipe();
        assertTrue(Arrays.equals(new byte[16], link.secret()));
    }

    private static void expect(String code, String link, long now) {
        try {
            QrLink.parse(link, now);
            fail("accepted: " + link);
        } catch (QrLinkException e) {
            assertEquals(link, code, e.code());
        }
    }

    // -------------------------------------------------------------------------------------
    // Pairing window
    // -------------------------------------------------------------------------------------

    private static final class TestClock implements Clock {
        long now = 1_767_000_000_000L;

        @Override
        public long nowMs() {
            return now;
        }
    }

    private final TestClock clock = new TestClock();
    private final SecureRandom random = new SecureRandom();

    private PairingWindow window() {
        return new PairingWindow(SECRET, 1_767_000_120L, clock);
    }

    private static Message request(String proof) {
        return Message.pairRequest(DESKTOP_ID, "My PC", NONCE_D, proof);
    }

    private PairingWindow.Outcome handle(PairingWindow w, Message m) {
        return w.handle(m, FP_P, FP_D, PHONE_ID, "Pixel", random);
    }

    private static void assertError(String code, PairingWindow.Outcome o) {
        assertFalse(o.isSuccess());
        assertEquals(Message.Type.PAIR_ERROR, o.reply.type);
        assertEquals(code, o.reply.code);
        assertNull(o.reply.message);
    }

    @Test
    public void windowAcceptsTheRightProof() throws Exception {
        PairingWindow w = window();
        assertTrue(w.isOpen());
        PairingWindow.Outcome o = handle(w, request(PROOF_D));
        assertTrue(o.isSuccess());
        assertEquals(Message.Type.PAIR_OK, o.reply.type);
        o.reply.validate();
        assertEquals(PHONE_ID, o.reply.phoneId);
        assertEquals("Pixel", o.reply.phoneName);
        assertEquals(PairingProof.proofPhone(SECRET, FP_P, FP_D, NONCE_D, o.reply.nonceP), o.reply.proofP);
        assertEquals(16, B64U.decode(o.reply.nonceP).length);
        assertEquals(DESKTOP_ID, o.desktop.desktopId);
        assertEquals("My PC", o.desktop.name);
        assertEquals(FP_D, o.desktop.fingerprint);
        assertEquals(clock.now, o.desktop.pairedAtMs);
        assertFalse(w.isOpen());
        assertEquals(PairingWindow.SUCCESS, w.closeReason());
    }

    @Test
    public void windowIsSingleUse() {
        PairingWindow w = window();
        assertTrue(handle(w, request(PROOF_D)).isSuccess());
        assertError("no_window", handle(w, request(PROOF_D)));
    }

    @Test
    public void wrongProofIsBadProofAndTheWindowStaysOpen() {
        PairingWindow w = window();
        assertError("bad_proof", handle(w, request(PROOF_P)));
        assertTrue(w.isOpen());
        assertEquals(1, w.failedAttempts());
        assertTrue(handle(w, request(PROOF_D)).isSuccess());
    }

    @Test
    public void thirdFailedAttemptReturnsTooManyAttemptsAndClosesTheWindow() {
        PairingWindow w = window();
        assertError("bad_proof", handle(w, request(PROOF_P)));
        assertError("bad_proof", handle(w, request(PROOF_P)));
        assertError("too_many_attempts", handle(w, request(PROOF_P)));
        assertFalse(w.isOpen());
        assertEquals(PairingWindow.TOO_MANY_ATTEMPTS, w.closeReason());
        // The right proof comes too late.
        assertError("no_window", handle(w, request(PROOF_D)));
    }

    @Test
    public void mixedFailuresAlsoCount() {
        PairingWindow w = window();
        Message badVersion = request(PROOF_D);
        badVersion.v = 2;
        assertError("version", handle(w, badVersion));
        assertError("bad_request", handle(w, Message.pairRequest("bad", "My PC", NONCE_D, PROOF_D)));
        assertError("too_many_attempts", handle(w, request(PROOF_P)));
    }

    @Test
    public void expiredWindowRefusesAndCloses() {
        PairingWindow w = window();
        clock.now = 1_767_000_120_000L; // now == t is still fine
        assertTrue(w.isOpen());
        clock.now = 1_767_000_121_000L;
        assertError("expired", handle(w, request(PROOF_D)));
        assertFalse(w.isOpen());
        assertEquals(PairingWindow.EXPIRED, w.closeReason());
        assertError("no_window", handle(w, request(PROOF_D)));
    }

    @Test
    public void isOpenNoticesTheExpiryWithoutARequest() {
        PairingWindow w = window();
        clock.now = 1_767_000_121_000L;
        assertFalse(w.isOpen());
        assertEquals(PairingWindow.EXPIRED, w.closeReason());
    }

    @Test
    public void formatErrorsAreBadRequest() {
        PairingWindow w = window();
        assertError("bad_request", handle(w, Message.pairRequest(DESKTOP_ID, "My PC", "AAAA", PROOF_D)));
        assertError("bad_request", handle(w, Message.pairRequest(DESKTOP_ID, "My PC", NONCE_D, "AAAA")));
        assertTrue(w.isOpen());
    }

    @Test
    public void tooLongNameIsBadRequest() {
        PairingWindow w = window();
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 65; i++) {
            name.append('a');
        }
        assertError("bad_request", handle(w, Message.pairRequest(DESKTOP_ID, name.toString(), NONCE_D, PROOF_D)));
    }

    @Test
    public void otherMessageTypesAreBadRequest() {
        PairingWindow w = window();
        assertError("bad_request", handle(w, Message.ping(1)));
    }

    @Test
    public void badFingerprintsAreBadRequest() {
        PairingWindow w = window();
        PairingWindow.Outcome o = w.handle(request(PROOF_D), "xyz", FP_D, PHONE_ID, "Pixel", random);
        assertError("bad_request", o);
    }

    @Test
    public void cancelClosesTheWindowAndTheFirstReasonStays() {
        PairingWindow w = window();
        w.close(PairingWindow.CANCELLED);
        w.close(PairingWindow.STOPPED);
        assertEquals(PairingWindow.CANCELLED, w.closeReason());
        assertFalse(w.isOpen());
        assertError("no_window", handle(w, request(PROOF_D)));
    }

    @Test
    public void windowCopiesTheSecretAndWipesItsCopy() {
        byte[] secret = SECRET.clone();
        PairingWindow w = new PairingWindow(secret, 1_767_000_120L, clock);
        Arrays.fill(secret, (byte) 0); // the caller wipes its own copy
        assertTrue(handle(w, request(PROOF_D)).isSuccess());
    }

    @Test
    public void windowRejectsASecretOfTheWrongLength() {
        try {
            new PairingWindow(new byte[15], 1, clock);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void closeReasonIsNullWhileOpen() {
        assertNull(window().closeReason());
        assertNotNull(PairingWindow.SUCCESS);
    }
}
