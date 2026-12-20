package dev.jason.gboardpatches.extension.webclipboard;
import org.junit.*;
import static org.junit.Assert.*;
public final class ClipboardSyncLoopbackAuthTest {
    private static final String TOKEN = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String OTHER_TOKEN = "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789";
    @Test public void tokenMatchingRequiresFullUsablePerInstallSecret() {
        assertTrue(ClipboardSyncLoopbackAuth.tokenMatches(TOKEN, TOKEN)); assertFalse(ClipboardSyncLoopbackAuth.tokenMatches(TOKEN, OTHER_TOKEN));
        assertFalse(ClipboardSyncLoopbackAuth.tokenMatches(TOKEN, "short-token"));
        assertFalse(ClipboardSyncLoopbackAuth.tokenMatches(TOKEN, TOKEN + "\n"));
    }
    @Test public void proofRequiresUsableTokenAndChallenge() {
        String challenge = "00112233445566778899aabbccddeeff"; String proof = ClipboardSyncLoopbackAuth.proof(TOKEN, challenge);
        assertFalse(proof.isEmpty()); assertTrue(ClipboardSyncLoopbackAuth.proofMatches(TOKEN, challenge, proof));
        assertFalse(ClipboardSyncLoopbackAuth.proofMatches(OTHER_TOKEN, challenge, proof));
        assertEquals("", ClipboardSyncLoopbackAuth.proof("short-token", challenge));
        assertEquals("", ClipboardSyncLoopbackAuth.proof(TOKEN, "bad challenge"));
    }
}
