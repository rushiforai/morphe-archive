package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.MotionEvent;

import org.junit.Test;

public class ChatOptionsTest {
    @Test
    public void hidesTextAndVoiceRecordingIndependently() {
        // Both off -> nothing blocked.
        assertFalse(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_TEXT, false, false));
        assertFalse(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_VOICE, false, false));

        // Text only -> blocks 0, allows 2.
        assertTrue(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_TEXT, true, false));
        assertFalse(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_VOICE, true, false));

        // Voice only -> allows 0, blocks 2.
        assertFalse(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_TEXT, false, true));
        assertTrue(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_VOICE, false, true));

        // Both on -> blocks 0 and 2, leaves unknown types untouched.
        assertTrue(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_TEXT, true, true));
        assertTrue(ChatOptions.shouldHideTypingEvent(ChatOptions.TYPING_EVENT_VOICE, true, true));
        assertFalse(ChatOptions.shouldHideTypingEvent(1, true, true));
        assertFalse(ChatOptions.shouldHideTypingEvent(99, true, true));
    }

    @Test
    public void autoHideKeyboardTriggersOnlyOnMeaningfulVerticalDrag() {
        assertFalse(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_DOWN, 200f, 500f, 200f, 500f, 24));
        assertFalse(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_MOVE, 200f, Float.NaN, 200f, 550f, 24));
        // Below touchSlop (24px) does not trigger.
        assertFalse(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_MOVE, 200f, 500f, 200f, 520f, 24));
        // Horizontal swipe-to-reply (|dx| >= |dy| / 1.5) must NOT hide keyboard!
        assertFalse(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_MOVE, 200f, 500f, 260f, 530f, 24));
        // Vertical scroll >= touchSlop (smooth 60-120Hz scroll) triggers cleanly.
        assertTrue(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_MOVE, 200f, 500f, 205f, 528f, 24));
        assertTrue(ChatOptions.shouldHideKeyboardForDrag(MotionEvent.ACTION_MOVE, 200f, 500f, 195f, 460f, 24));
    }

    @Test
    public void prefersOriginalPhotoFlagWhenEnabled() {
        assertFalse(ChatOptions.preferOriginalPhotoFlag(false, false));
        assertTrue(ChatOptions.preferOriginalPhotoFlag(true, false));
        assertTrue(ChatOptions.preferOriginalPhotoFlag(false, true));
        assertTrue(ChatOptions.preferOriginalPhotoFlag(true, true));
    }

    @Test
    public void forcesOriginalQualityForInAppCameraAndClipboardPaste() {
        assertTrue(ChatOptions.shouldForceOriginalCameraPhoto("chat_send", true));
        assertFalse(ChatOptions.shouldForceOriginalCameraPhoto("story_send", true));
        assertFalse(ChatOptions.shouldForceOriginalCameraPhoto(null, true));
        assertFalse(ChatOptions.shouldForceOriginalCameraPhoto("chat_send", false));

        assertTrue(ChatOptions.shouldForceOriginalClipboardPhoto(50, true));
        assertFalse(ChatOptions.shouldForceOriginalClipboardPhoto(49, true));
        assertFalse(ChatOptions.shouldForceOriginalClipboardPhoto(50, false));
    }
}
