package app.hushmessenger.extension;

import android.content.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;

/** #395: the "n new messages" line of a chat read on this phone counted every message Messenger still had unread. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class UnreadLineTest {
    private static final String READ_HERE = "read_chats_locally";
    private static final String MARK_HERE = "mark_read_locally";
    private static final int READ = 0;
    private static final int UNREAD = 1;
    private final ThreadKey chat = new ThreadKey("ONE_TO_ONE:100012345:678");
    private final ThreadKey other = new ThreadKey("GROUP:999:1");

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.localReadChats = null;
        Settings.resetLocalMarksForTests();
        UnreadLine.resetForTests();
    }

    @After public void restore() {
        UnreadLine.resetForTests();
    }

    private void turn(String key, boolean on) {
        Settings.preferences.edit().putBoolean(key, on).commit();
    }

    @Test public void theLineCountsOnlyWhatCameInAfterTheReadHere() {
        turn(READ_HERE, true);
        Settings.markChatReadLocally(chat);
        // The row answers read here while Messenger still counts five unread.
        UnreadLine.asked(chat, 5, READ);
        assertEquals("one new message shows as itself", 1, UnreadLine.count(chat, 6));
        assertEquals(2, UnreadLine.count(chat, 7));
        assertEquals("a chat this phone never read keeps Messenger's count", 4, UnreadLine.count(other, 4));
        UnreadLine.asked(other, 3, READ);
        assertEquals("a read answer from Messenger itself changes nothing", 4, UnreadLine.count(other, 4));
        UnreadLine.asked(chat, 9, UNREAD);
        assertEquals("an unread answer doesn't move what was read here", 4, UnreadLine.count(chat, 9));
        turn(READ_HERE, false);
        assertEquals("with the switch off the line is Messenger's", 9, UnreadLine.count(chat, 9));
        assertEquals(9, UnreadLine.count(null, 9));
    }

    @Test public void messengersCountComesBackOnceTheChatIsReadForRealOrMarkedUnread() {
        turn(READ_HERE, true);
        Settings.markChatReadLocally(chat);
        UnreadLine.asked(chat, 5, READ);
        assertEquals("Messenger's count went down, so it was read somewhere", 2, UnreadLine.count(chat, 2));
        assertEquals(6, UnreadLine.count(chat, 6));

        turn(READ_HERE, false);
        turn(MARK_HERE, true);
        assertTrue(Settings.markedReadHere(other));
        UnreadLine.asked(other, 4, READ);
        assertEquals(1, UnreadLine.count(other, 5));
        Settings.markedUnreadHere(other);
        assertEquals("marked unread, the chat counts as Messenger has it", 5, UnreadLine.count(other, 5));
    }

    private static final class ThreadKey {
        private final String id;

        ThreadKey(String id) { this.id = id; }

        @Override public String toString() { return id; }
    }
}
