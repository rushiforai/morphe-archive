package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CallConfirmationTest {
    @Test
    public void classifiesCallHeaderActionsOnly() {
        assertEquals(CallConfirmation.CallKind.VOICE, CallConfirmation.classifyAction("BTN_VOICE_CALL"));
        assertEquals(CallConfirmation.CallKind.VIDEO, CallConfirmation.classifyAction("BTN_VIDEO_CALL"));
        assertEquals(CallConfirmation.CallKind.GROUP, CallConfirmation.classifyAction("BTN_GROUP_CALL"));
        assertEquals(CallConfirmation.CallKind.NONE, CallConfirmation.classifyAction("BTN_SEARCH"));
        assertEquals(CallConfirmation.CallKind.NONE, CallConfirmation.classifyAction(null));
    }

    @Test
    public void buildsVietnameseAndEnglishConfirmationCopy() {
        String[] viVoice = CallConfirmation.buildDialogTexts(CallConfirmation.CallKind.VOICE, "Anh T\u00fa", true);
        assertEquals("X\u00e1c nh\u1eadn g\u1ecdi tho\u1ea1i", viVoice[0]);
        assertTrue(viVoice[1].contains("Anh T\u00fa"));
        assertEquals("H\u1ee7y", viVoice[2]);
        assertEquals("G\u1ecdi ngay", viVoice[3]);

        String[] enVideo = CallConfirmation.buildDialogTexts(CallConfirmation.CallKind.VIDEO, "Alex", false);
        assertEquals("Confirm video call", enVideo[0]);
        assertTrue(enVideo[1].contains("Alex"));

        String[] fallback = CallConfirmation.buildDialogTexts(CallConfirmation.CallKind.GROUP, "", true);
        assertEquals("X\u00e1c nh\u1eadn g\u1ecdi nh\u00f3m", fallback[0]);
        assertTrue(fallback[1].contains("g\u1ecdi nh\u00f3m"));
    }
}
