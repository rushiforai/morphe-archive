package app.hushmessenger.extension;

import java.io.File;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Log messages you send (#441), from the binder send MailboxSendBinder hands over to the log's sealed file. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class MessageLogSentTest {
    /** The SDK binders' interface, as 348119500 names it: the name getter, the "takes it" check and the send. */
    interface BRV {
        String CWD();
        boolean ENs(SYp message);
        void GEp(Object session, Object thread, Object entry, SYp message, String attribution, String other, boolean retry);
    }

    /** The text binder's own interface, which adds nothing to BRV's. */
    interface BXi extends BRV {}

    interface SYp {}

    static class PkJ {}

    /** The text message (5m5 on 348119500): its words in A02, and the String copy of them in A03. */
    static final class TextMessage extends PkJ implements SYp {
        CharSequence A02;
        String A03;

        TextMessage(CharSequence words) {
            A02 = words;
            A03 = words.toString();
        }
    }

    /** A photo's message, which holds no words. */
    static final class ImageMessage extends PkJ implements SYp {
        String A00 = "content://media/1";
    }

    static final class Binder implements BXi {
        private final String name;
        Binder(String name) { this.name = name; }
        @Override public String CWD() { return name; }
        @Override public boolean ENs(SYp message) { return true; }
        @Override public void GEp(Object session, Object thread, Object entry, SYp message, String attribution, String other, boolean retry) {}
    }

    static final class ThreadKey {
        @Override public String toString() { return "ONE_TO_ONE:100:200"; }
    }

    private static final Binder TEXT = new Binder("SdkTextMessageSendBinder");
    private static final Binder IMAGE = new Binder("SdkImageMessageSendBinder");

    private java.util.function.LongConsumer retryLater;
    private Runnable drainSoon;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        MessageLogSent.resetForTests();
        retryLater = MessageLog.retryLater;
        MessageLog.retryLater = at -> { };
        drainSoon = MessageLog.drainSoon;
        MessageLog.drainSoon = () -> { };
        MessageLog.retry();
        MessageLog.forgetCaptures();
        Settings.hookErrors.clear();
        MessageLog.vault = new MessageLogTest.SoftwareVault();
        logFile().delete();
        Settings.preferences.edit().putBoolean(MessageLog.KEY, true).commit();
    }

    @After public void tidy() {
        MessageLog.retryLater = retryLater;
        MessageLog.drainSoon = drainSoon;
        logFile().delete();
        MessageLog.vault = null;
    }

    private File logFile() {
        return new File(Settings.appContext.getFilesDir(), MessageLog.FILE);
    }

    private static void send(Binder binder, SYp message, int retry) {
        MessageLogSent.sending(binder, new Object(), new ThreadKey(), new Object(), message, "composer", null, retry);
        MessageLog.drain();
    }

    @Test public void aSentMessageIsLoggedAsYoursInItsChat() {
        Settings.preferences.edit().putBoolean(MessageLogSent.KEY, true).commit();
        send(TEXT, new TextMessage("see you at 7"), 0);
        send(IMAGE, new ImageMessage(), 0);
        // A retry of a message that failed was logged the first time.
        send(TEXT, new TextMessage("see you at 7"), 1);

        // Read back from the sealed file, newest first.
        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(2, entries.size());
        MessageLog.Entry text = entries.get(1);
        assertTrue(text.mine);
        assertEquals("ONE_TO_ONE:100:200", text.thread);
        assertEquals("see you at 7", text.text);
        assertEquals("", text.sender);
        assertFalse(text.attachment);
        MessageLog.Entry photo = entries.get(0);
        assertTrue(photo.mine);
        assertTrue(photo.attachment);
        assertEquals("Photo", photo.text);
        assertEquals("ONE_TO_ONE:100:200", photo.thread);
        assertTrue(Settings.hookErrors.isEmpty());

        String saved = MessageLogExport.text(entries, new MessageLogExport.Labels("Unknown chat", "Unsent", "No text", "Attachment", "You"));
        assertTrue(saved, saved.contains("  You\nsee you at 7\n"));
    }

    // D29 on the S22: a chat holding only your messages read as "Unknown chat", since names came only from messages in.
    @Test public void aMessageYouSendIsNamedTheWayTheChatListNamesItsChat() {
        Settings.preferences.edit().putBoolean(MessageLogSent.KEY, true).commit();
        MessageLogSent.remember("ONE_TO_ONE:100:200", "Sam Rivers");
        send(TEXT, new TextMessage("on my way"), 0);

        List<MessageLog.Entry> entries = MessageLog.entries();
        assertEquals(1, entries.size());
        assertEquals("Sam Rivers", entries.get(0).chat);
        assertEquals("Sam Rivers", MessageLogSearch.chats(entries).get(0).name);
        String saved = MessageLogExport.text(entries, new MessageLogExport.Labels("Unknown chat", "Unsent", "No text", "Attachment", "You"));
        assertTrue(saved, saved.startsWith("== Sam Rivers ==\n"));
    }

    @Test public void offLogsNothing() {
        send(TEXT, new TextMessage("not kept"), 0);
        assertTrue(MessageLog.entries().isEmpty());

        // On, but the log itself off.
        Settings.preferences.edit().putBoolean(MessageLogSent.KEY, true).putBoolean(MessageLog.KEY, false).commit();
        send(TEXT, new TextMessage("not kept either"), 0);
        Settings.preferences.edit().putBoolean(MessageLog.KEY, true).commit();
        assertTrue(MessageLog.entries().isEmpty());
    }
}
