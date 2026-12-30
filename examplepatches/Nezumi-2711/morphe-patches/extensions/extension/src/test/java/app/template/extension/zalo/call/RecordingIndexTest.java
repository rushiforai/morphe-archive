package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecordingIndexTest {
    private static CallRecording recording(String uri, String account, String uid, long startedAt) {
        return new CallRecording(uri, "An_out.m4a", account, uid, 0, false, true, startedAt, startedAt + 5000, 4000);
    }

    @Test
    public void encodingKeepsEveryField() {
        CallRecording saved = new CallRecording("content://a/1", "Nhóm_group_in\n(1).mp4", "7", "group_42", 99, true, false, 10, 20, -1);
        CallRecording read = CallRecording.decode(saved.uri, saved.encode());
        assertEquals("content://a/1", read.uri);
        assertEquals("Nhóm_group_in\n(1).mp4", read.name);
        assertEquals("7", read.account);
        assertEquals("group_42", read.uid);
        assertEquals(99, read.callId);
        assertTrue(read.video);
        assertFalse(read.outgoing);
        assertEquals(10, read.startedAt);
        assertEquals(20, read.endedAt);
        assertEquals(-1, read.durationMs);
    }

    @Test
    public void damagedEntriesAreNull() {
        assertNull(CallRecording.decode("u", null));
        assertNull(CallRecording.decode("u", 5));
        assertNull(CallRecording.decode("u", "7\n8"));
        assertNull(CallRecording.decode("u", "7\n8\ntrue\ntrue\nx\n1\n1\nname"));
        assertNull(CallRecording.decode("u", "7\ngroup_8/x\ntrue\ntrue\n1\n1\n1\nname"));
    }

    @Test
    public void selectsOneChatOfOneAccountNewestFirst() {
        Map<String, Object> stored = new HashMap<>();
        for (CallRecording one : new CallRecording[] { recording("old", "7", "42", 100), recording("new", "7", "42", 300),
            recording("mid", "7", "42", 200), recording("otherChat", "7", "43", 400), recording("group", "7", "group_42", 500),
            recording("otherAccount", "8", "42", 600) }) {
            stored.put(one.uri, one.encode());
        }
        stored.put("damaged", "?");
        List<CallRecording> found = RecordingIndex.select(stored, "7", "42");
        assertEquals(3, found.size());
        assertEquals("new", found.get(0).uri);
        assertEquals("mid", found.get(1).uri);
        assertEquals("old", found.get(2).uri);
        assertTrue(RecordingIndex.select(stored, null, "42").isEmpty());
    }

    @Test
    public void mimeFollowsTheExtension() {
        assertEquals("video/mp4", RecordingSaver.mimeOfName("a.b_out.mp4"));
        assertEquals("audio/ogg", RecordingSaver.mimeOfName("a.ogg"));
        assertEquals("audio/x-wav", RecordingSaver.mimeOfName("noextension"));
    }
}
