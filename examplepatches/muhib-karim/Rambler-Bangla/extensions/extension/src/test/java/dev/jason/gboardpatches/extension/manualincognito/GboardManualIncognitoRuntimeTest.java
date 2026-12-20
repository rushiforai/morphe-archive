package dev.jason.gboardpatches.extension.manualincognito;
import org.junit.*;
import java.util.Arrays;
import static org.junit.Assert.*;
public final class GboardManualIncognitoRuntimeTest {
    @After public void resetSession() { GboardManualIncognitoRuntime.setSessionForTests(null); }
    @Test public void manualSessionPromotesIncognitoWithoutCancellingStockPrivacy() {
        GboardManualIncognitoRuntime.setSessionForTests(session(true, false, false, false));
        assertTrue(GboardManualIncognitoRuntime.applyIncognitoPredicate(false)); assertTrue(GboardManualIncognitoRuntime.applyIncognitoPredicate(true));
        assertTrue(GboardManualIncognitoRuntime.applyClipboardIncognitoPolicy(false));
        assertTrue(GboardManualIncognitoRuntime.applyVoiceIncognitoPolicy(false));
    }
    @Test public void clipboardAndVoiceAllowancesOnlyOpenTheirOwnIncognitoGates() {
        GboardManualIncognitoRuntime.setSessionForTests(session(true, true, true, false));
        assertFalse(GboardManualIncognitoRuntime.applyClipboardIncognitoPolicy(false));
        assertFalse(GboardManualIncognitoRuntime.applyVoiceIncognitoPolicy(false));
        assertFalse(GboardManualIncognitoRuntime.applyDictationIncognitoFlag(true));
    }
    @Test public void dictationFlagIsUnchangedOutsideAllowedIncognitoSession() {
        GboardManualIncognitoRuntime.setSessionForTests(session(false, false, true, false));
        assertTrue(GboardManualIncognitoRuntime.applyDictationIncognitoFlag(true));
        GboardManualIncognitoRuntime.setSessionForTests(session(false, false, true, true));
        assertFalse(GboardManualIncognitoRuntime.applyDictationIncognitoFlag(true));
    }
    @Test public void accessPointTokenHelpersAreIdempotentAndPreserveOrder() {
        assertEquals(Arrays.asList("translate", "manual_incognito", "clipboard"), GboardManualIncognitoAccessPointSupport.appendToken(Arrays.asList("translate", "manual_incognito", "clipboard", "translate")));
        assertEquals(Arrays.asList("translate", "clipboard"), GboardManualIncognitoAccessPointSupport.removeToken(Arrays.asList("translate", "manual_incognito", "clipboard")));
    }
    private static GboardManualIncognitoSessionPolicy session(boolean manual, boolean clipboard, boolean voice, boolean stock) {
        return new GboardManualIncognitoSessionPolicy(manual, clipboard, voice, stock, 1L);
    }
}
