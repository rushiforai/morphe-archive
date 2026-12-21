package app.tweakbox.extension.reddit;

import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ChatReceiptsTest {
    private final Map<String, ChatReceipts.Readers> results = new HashMap<>();

    private void position(String stream, String parent, String sender, String reader, long time) {
        ChatReceipts.accept(results, "me", "room", stream, parent, "event", sender, reader, 100, time);
    }

    @Test public void ownSyncAndInferredSenderPositionsDoNotProveSeen() {
        position("room", null, "peer", "me", 110);
        position("room", null, "peer", "peer", 100);
        position("room", null, "me", "me", 120);
        position("room", null, "me", "peer", 90);
        position("room", null, "me", "peer", 100);
        position("other", null, "me", "peer", 150);
        assertTrue(results.isEmpty());
    }

    @Test public void duplicateAndOlderPositionsDoNotInflateTheGroup() {
        position("room", null, "me", "peer", 200);
        position("room", null, "me", "peer", 140);
        assertEquals(1, results.get("event").people.size());
        assertEquals(200, results.get("event").time);
        position("room|main", null, "me", "second", 215);
        assertEquals(2, results.get("event").people.size());
        assertEquals(215, results.get("event").time);
    }

    @Test public void threadsRequireTheRightRoot() {
        position("room|other", "root", "me", "peer", 150);
        position("room|root", null, "me", "peer", 150);
        assertTrue(results.isEmpty());
        position("room|root", "root", "me", "peer", 150);
        assertEquals(1, results.size());
    }
}
