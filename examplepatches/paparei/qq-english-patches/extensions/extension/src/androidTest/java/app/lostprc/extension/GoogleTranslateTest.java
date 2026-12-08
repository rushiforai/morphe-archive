package app.lostprc.extension;

import android.content.ContextWrapper;
import android.content.Intent;

import junit.framework.TestCase;

public final class GoogleTranslateTest extends TestCase {
    public void testOpenTargetsOnlyGoogleTranslateWithOriginalReadOnlyText() {
        String text = "  你好\nhttps://example.invalid/?a=b  ";
        class Receiver extends ContextWrapper {
            Intent launched;
            Receiver() { super(null); }
            @Override public void startActivity(Intent intent) {
                assertNull("Only one launch is allowed", launched);
                launched = intent;
            }
        }
        Receiver context = new Receiver();
        GoogleTranslate.open(context, text);
        Intent intent = context.launched;
        assertNotNull(intent);
        assertEquals("com.google.android.apps.translate", intent.getPackage());
        assertEquals(Intent.ACTION_PROCESS_TEXT, intent.getAction());
        assertEquals("text/plain", intent.getType());
        assertEquals(text, intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT));
        assertTrue(intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false));
        assertTrue((intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }
}
