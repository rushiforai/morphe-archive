package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.template.extension.zalo.call.CallLiveUpdate.Kind;

public class CallLiveUpdateTest {
    @Test
    public void onlyZaloCallsArePromoted() {
        for (String type : new String[]{"incall", "miss_call_zalo", "miss_call_stranger_zalo"}) {
            assertTrue(type, CallLiveUpdate.isCall(type));
        }
        for (String type : new String[]{"miss_call_native", "miss_call_stranger_native", "chat_1_1", "hidden", null}) {
            assertFalse(String.valueOf(type), CallLiveUpdate.isCall(type));
        }
    }

    @Test
    public void callStateComesFromZaloNotification() {
        assertEquals(Kind.INCOMING, CallLiveUpdate.kindOf("incall", false, "ic_call_incoming_blue"));
        assertEquals(Kind.INCOMING, CallLiveUpdate.kindOf("incall", false, "ic_video_call_incoming_blue"));
        assertEquals(Kind.OUTGOING, CallLiveUpdate.kindOf("incall", false, "ic_call_outgoing_white"));
        assertEquals(Kind.OUTGOING, CallLiveUpdate.kindOf("incall", false, "ic_video_call_outgoing_white"));
        assertEquals(Kind.MISSED, CallLiveUpdate.kindOf("miss_call_zalo", true, "ic_miss_call_audio"));
    }

    @Test
    public void onlyOngoingVoiceCallShowsTheAvatar() {
        assertEquals(Kind.ONGOING_VOICE, CallLiveUpdate.kindOf("incall", true, "ic_call_incoming_white"));
        assertEquals(Kind.ONGOING_VOICE, CallLiveUpdate.kindOf("incall", true, "ic_call_outgoing_white"));
        assertEquals(Kind.ONGOING, CallLiveUpdate.kindOf("incall", true, "ic_video_call_incoming_white"));
    }

    @Test
    public void missedCallNamesTheCaller() {
        assertEquals("Nhỡ: Lan", CallLiveUpdate.missedText(true, "Lan"));
        assertEquals("Missed: Lan", CallLiveUpdate.missedText(false, " Lan "));
        assertEquals("Nhỡ: Lan", CallLiveUpdate.missedText(true, "Người lạ: Lan"));
        assertEquals("Missed: Lan", CallLiveUpdate.missedText(false, "Stranger: Lan"));
        assertEquals("Gọi nhỡ", CallLiveUpdate.missedText(true, null));
        assertEquals("Missed", CallLiveUpdate.missedText(false, " "));
    }

    @Test
    public void longCallerNameIsCutWithoutSplittingAnEmoji() {
        assertEquals("Nhỡ: 1234567890123456", CallLiveUpdate.missedText(true, "1234567890123456"));
        assertEquals("Nhỡ: 123456789012345…", CallLiveUpdate.missedText(true, "12345678901234567"));
        assertEquals("Nhỡ: 12345678901234😀…", CallLiveUpdate.missedText(true, "12345678901234😀567"));
    }
}
