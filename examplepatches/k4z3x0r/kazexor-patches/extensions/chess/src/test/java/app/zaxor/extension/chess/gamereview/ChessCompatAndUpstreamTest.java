package app.zaxor.extension.chess.gamereview;

import app.zaxor.extension.chess.stockfish.NetEngine;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.net.InetAddress;

import static org.junit.Assert.*;

/**
 * Verifies Chess.com 4.10.29+ Game Review serialization-twin filtering (upstream sync from
 * Noams-Morphe-Patches@5803bc4), Android 9-18 (API 28-38) BiometricAppLock lockout guards,
 * and Stockfish bridge LAN SSRF enforcement.
 */
public class ChessCompatAndUpstreamTest {

    public static final class FakeSerializationConstructorMarker {}

    public static final class SampleDataModel {
        public final String fen;
        public final double eval;
        public final boolean mate;

        // Real primary data-class constructor (3 args)
        public SampleDataModel(String fen, double eval, boolean mate) {
            this.fen = fen;
            this.eval = eval;
            this.mate = mate;
        }

        // kotlinx.serialization twin kept public in Chess.com 4.10.29+ (int seenMask, ...same params)
        public SampleDataModel(int seenMask, String fen, double eval, boolean mate) {
            this(fen, eval, mate);
        }

        // >32-property multi-mask serialization twin (int seen0, int seen1, ...same params)
        public SampleDataModel(int seen0, int seen1, String fen, double eval, boolean mate) {
            this(fen, eval, mate);
        }

        // Unstripped kotlinx.serialization marker constructor
        public SampleDataModel(int seenMask, String fen, double eval, boolean mate, FakeSerializationConstructorMarker marker) {
            this(fen, eval, mate);
        }
    }

    @Test
    public void primaryCtorSkipsKotlinxSerializationSeenMaskTwin() {
        Constructor<?> chosen = AppTypes.primaryCtor(SampleDataModel.class);
        assertNotNull("Expected primary constructor to resolve", chosen);
        assertEquals("Must pick 3-arg primary ctor instead of 4-arg (int seen, ...) twin",
            3, chosen.getParameterTypes().length);
        assertEquals(String.class, chosen.getParameterTypes()[0]);
        assertEquals(double.class, chosen.getParameterTypes()[1]);
        assertEquals(boolean.class, chosen.getParameterTypes()[2]);
    }

    @Test
    public void biometricAppLockApi28RequiresBackupPinWithoutEverFailingOpen() {
        // API 28 lacks BiometricPrompt.setDeviceCredentialAllowed -> requires backup PIN at enable time.
        assertTrue(BiometricAppLock.requiresBackupPinOnApi(28));
        assertTrue(BiometricAppLock.requiresBackupPinOnApi(26));
        assertTrue(BiometricAppLock.requiresBackupPinOnApi(24));

        // API 29-38 support device credential via BiometricPrompt -> no mandatory backup PIN required.
        assertFalse(BiometricAppLock.requiresBackupPinOnApi(29));
        assertFalse(BiometricAppLock.requiresBackupPinOnApi(30));
        assertFalse(BiometricAppLock.requiresBackupPinOnApi(35));
        assertFalse(BiometricAppLock.requiresBackupPinOnApi(37));
        assertFalse(BiometricAppLock.requiresBackupPinOnApi(38));
    }

    @Test
    public void stockfishBridgeEnforcesLanSsrfTokenAndGreetingGuards() throws Exception {
        assertTrue(NetEngine.isLanAddress(InetAddress.getByName("127.0.0.1")));
        assertTrue(NetEngine.isLanAddress(InetAddress.getByName("::1")));
        assertTrue(NetEngine.isLanAddress(InetAddress.getByName("192.168.1.42")));
        assertTrue(NetEngine.isLanAddress(InetAddress.getByName("10.0.0.5")));
        assertTrue(NetEngine.isLanAddress(InetAddress.getByName("172.16.0.9")));
        // Public IPs, wildcard, multicast, and cloud metadata 169.254.169.254 must be refused.
        assertFalse(NetEngine.isLanAddress(InetAddress.getByName("8.8.8.8")));
        assertFalse(NetEngine.isLanAddress(InetAddress.getByName("1.1.1.1")));
        assertFalse(NetEngine.isLanAddress(InetAddress.getByName("0.0.0.0")));
        assertFalse(NetEngine.isLanAddress(InetAddress.getByName("224.0.0.1")));
        assertFalse(NetEngine.isLanAddress(InetAddress.getByName("169.254.169.254")));
        assertFalse(NetEngine.isLanAddress(null));

        // Strict token validation (rejects empty, CR/LF, NUL, spaces, Unicode line separators).
        assertTrue(NetEngine.isValidToken("aB9_valid-token.123"));
        assertFalse(NetEngine.isValidToken(""));
        assertFalse(NetEngine.isValidToken(null));
        assertFalse(NetEngine.isValidToken("tok\nen"));
        assertFalse(NetEngine.isValidToken("tok\ren"));
        assertFalse(NetEngine.isValidToken("tok en"));
        assertFalse(NetEngine.isValidToken("tok\u0000en"));
        assertFalse(NetEngine.isValidToken("tok\u2028en"));

        // Must verify sf-bridge greeting before sending plaintext auth token.
        assertTrue(NetEngine.isBridgeGreeting("sf-bridge 1 cores 8"));
        assertFalse(NetEngine.isBridgeGreeting("SSH-2.0-OpenSSH_9.6"));
        assertFalse(NetEngine.isBridgeGreeting(null));
    }
}
