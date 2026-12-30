package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CallBubbleTest {
    private static final long START = 1_000_000;

    private static CallRecording recording(String uri, String uid, int callId, boolean outgoing, long start, long end) {
        return new CallRecording(uri, "An.m4a", "7", uid, callId, false, outgoing, start, end, end - start);
    }

    private static List<String> uris(List<CallRecording> found) {
        List<String> uris = new ArrayList<>();
        for (CallRecording one : found) uris.add(one.uri);
        return uris;
    }

    @Test
    public void callsMatchById() {
        List<CallRecording> chat = Arrays.asList(
            recording("this", "42", 99, true, START, START + 5000),
            recording("other", "42", 98, true, START, START + 5000));
        assertEquals(Arrays.asList("this"), uris(CallBubble.ofCall(chat, true, START, 60, 99)));
        List<CallRecording> group = Arrays.asList(
            recording("this", "group_8", 99, false, START, START + 5000),
            recording("unknown", "group_8", 0, true, START, START + 5000));
        assertEquals(Arrays.asList("this"), uris(CallBubble.ofCall(group, true, START, 60, 99)));
        assertEquals(0, CallBubble.ofCall(group, true, START, 60, 0).size());
    }

    @Test
    public void withoutAnIdOneToOneCallsMatchByDirectionAndTime() {
        List<CallRecording> chat = Arrays.asList(
            recording("whole", "42", 0, true, START - 700, START + 60_500),
            recording("part", "42", 0, true, START + 30_000, START + 40_000),
            recording("incoming", "42", 0, false, START, START + 60_000),
            recording("callBefore", "42", 0, true, START - 80_000, START - 10_000),
            recording("callAfter", "42", 0, true, START + 70_000, START + 90_000));
        assertEquals(Arrays.asList("whole", "part"), uris(CallBubble.ofCall(chat, true, START, 60, 99)));
        assertEquals(Arrays.asList("incoming"), uris(CallBubble.ofCall(chat, false, START, 60, 99)));
        // Missed or refused: no length.
        assertEquals(0, CallBubble.ofCall(chat, true, START, -1, 99).size());
    }

    @Test
    public void labelSaysWhatTheButtonDoes() {
        CallRecording voice = recording("a", "42", 1, true, START, START + 5000);
        assertEquals("Nghe bản ghi", CallBubble.label(Arrays.asList(voice), true));
        assertEquals("Play recording (2)", CallBubble.label(Arrays.asList(voice, voice), false));
    }
}
