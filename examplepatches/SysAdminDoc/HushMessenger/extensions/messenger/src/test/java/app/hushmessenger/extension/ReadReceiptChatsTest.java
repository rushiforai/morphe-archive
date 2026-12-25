package app.hushmessenger.extension;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/** Hide read receipts in chosen chats: every chat, every chat but the picked ones, or only the picked ones. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class ReadReceiptChatsTest {
    private static final String KEY = "hide_read_receipts";
    /** The S22's test chat, the way Messenger writes a one-to-one chat's key. */
    private static final String TEST_CHAT = "ONE_TO_ONE:61577214883363:61594291470579";
    private static final String GROUP = "GROUP:5150";
    private final Object session = new Object();
    private final List<String> sent = new ArrayList<>();
    private Context context;

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        Settings.lastReply = null;
        synchronized (MarkReadButton.held) { MarkReadButton.held.clear(); }
        ReadReceiptChats.resetForTests();
        ChatHiding.resetForTests();
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        assertTrue(new File(folder, "msys_database_61594291470579").createNewFile());
    }

    /** Messenger's thread key: compared by value, and written out as its type and ids. */
    private static final class ThreadKey {
        private final String text;

        ThreadKey(String text) { this.text = text; }

        @Override public boolean equals(Object other) { return other instanceof ThreadKey && text.equals(((ThreadKey) other).text); }

        @Override public int hashCode() { return text.hashCode(); }

        @Override public String toString() { return text; }
    }

    private static void prefs(String scope, String... picked) {
        android.content.SharedPreferences.Editor edit = Settings.preferences.edit().putBoolean(KEY, true);
        if (scope != null) edit.putString(ReadReceiptChats.SCOPE, scope);
        for (String chat : picked) edit.putBoolean(ReadReceiptChats.CHAT_PREFIX + chat, true);
        edit.commit();
    }

    /** Opening [chat] as the patched read handler does: Hide read receipts asks first, then Messenger's job sends Seen. */
    private void open(String chat, String messageId) {
        if (!Settings.hideChatSeen(session, new ThreadKey(chat), new Object(), messageId)) sent.add(messageId);
    }

    private static boolean held(String chat) {
        synchronized (MarkReadButton.held) { return MarkReadButton.held.containsKey(new ThreadKey(chat)); }
    }

    @Test public void everyChatIsWhatAnUpgradeKeeps() {
        prefs(null);
        assertEquals(ReadReceiptChats.ALL, ReadReceiptChats.scope());
        open(TEST_CHAT, "m1");
        open(GROUP, "m2");
        assertEquals("both chats stay unseen", Collections.emptyList(), sent);
        assertTrue(held(TEST_CHAT));
        // A chat picked under another scope changes nothing while Every chat is the one picked.
        prefs(ReadReceiptChats.ALL, TEST_CHAT);
        open(TEST_CHAT, "m3");
        assertEquals(Collections.emptyList(), sent);
        // A scope this build doesn't know reads as every chat.
        prefs("most");
        assertEquals(ReadReceiptChats.ALL, ReadReceiptChats.scope());
        open(GROUP, "m4");
        assertEquals(Collections.emptyList(), sent);
    }

    @Test public void everyChatExceptThePickedOnesSendsSeenInAPickedChat() {
        prefs(ReadReceiptChats.EXCEPT, TEST_CHAT);
        open(TEST_CHAT, "m1");
        assertEquals("the picked chat sends Seen as Messenger does", Arrays.asList("m1"), sent);
        assertFalse("and nothing is kept for its Mark as read", held(TEST_CHAT));
        open(GROUP, "m2");
        assertEquals("every other chat stays unseen", Arrays.asList("m1"), sent);
        assertTrue(held(GROUP));
    }

    @Test public void onlyThePickedChatsHoldTheirSeen() {
        prefs(ReadReceiptChats.ONLY, TEST_CHAT);
        open(TEST_CHAT, "m1");
        assertEquals(Collections.emptyList(), sent);
        assertTrue(held(TEST_CHAT));
        open(GROUP, "m2");
        assertEquals("a chat that isn't picked sends Seen", Arrays.asList("m2"), sent);
        assertFalse(held(GROUP));
        // Turned off again, the chat goes back to sending Seen.
        Settings.preferences.edit().putBoolean(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT, false).commit();
        open(TEST_CHAT, "m3");
        assertEquals(Arrays.asList("m2", "m3"), sent);
        // Hide read receipts off sends Seen in a picked chat too.
        prefs(ReadReceiptChats.ONLY, GROUP);
        Settings.preferences.edit().putBoolean(KEY, false).commit();
        open(GROUP, "m4");
        assertEquals(Arrays.asList("m2", "m3", "m4"), sent);
    }

    @Test public void aSeenWithNoChatKeyKeepsEveryChatsRule() {
        for (String scope : ReadReceiptChats.SCOPES) {
            prefs(scope, TEST_CHAT);
            assertTrue(scope, Settings.hideChatSeen(session, null));
            assertTrue(scope, Settings.hideChatSeen(null, null));
        }
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertFalse(Settings.hideChatSeen(session, null));
    }

    /** Messenger's typing call and the Delivered batch name no chat, so neither follows the scope. */
    @Test public void typingAndDeliveredStayInEveryChatWhateverTheScope() {
        Settings.preferences.edit().putBoolean("typing", true).putBoolean(Settings.HIDE_DELIVERED, true).commit();
        for (String scope : ReadReceiptChats.SCOPES) {
            prefs(scope);
            assertFalse(scope, Settings.outgoingTyping(true));
            assertTrue(scope, Settings.hideDeliveryReceipts());
        }
    }

    @Test public void theMarkAsReadButtonOnlyShowsWhereSeenIsHeld() {
        prefs(ReadReceiptChats.ONLY, TEST_CHAT);
        Settings.preferences.edit().putBoolean(MarkReadButton.KEY, true).commit();
        assertTrue(MarkReadButton.shownIn(new ThreadKey(TEST_CHAT)));
        assertFalse("a chat that sends Seen has nothing to mark", MarkReadButton.shownIn(new ThreadKey(GROUP)));
        prefs(ReadReceiptChats.ALL);
        assertTrue(MarkReadButton.shownIn(new ThreadKey(GROUP)));
        Settings.preferences.edit().putBoolean(MarkReadButton.KEY, false).commit();
        assertFalse(MarkReadButton.shownIn(new ThreadKey(GROUP)));
    }

    private static void route() throws Exception {
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
    }

    private static ChatHidingTest.Summary chat(String key, String own, String... people) {
        ChatHidingTest.Summary chat = new ChatHidingTest.Summary(key);
        chat.name = own;
        chat.people.add(new ChatHidingTest.Participant("61594291470579", "Me"));
        for (int i = 0; i < people.length; i++) chat.people.add(new ChatHidingTest.Participant(String.valueOf(1000 + i), people[i]));
        return chat;
    }

    private static List<String> listed() {
        List<String> chats = new ArrayList<>();
        for (String[] chat : ReadReceiptChats.recent()) chats.add(chat[0] + "=" + chat[1]);
        return chats;
    }

    private static void later() {
        ShadowSystemClock.advanceBy(Duration.ofMillis(ReadReceiptChats.LOOK_MILLIS));
    }

    @Test public void theChatListFeedsTheChatsToPickNewestFirst() throws Exception {
        route();
        prefs(null);
        ChatHidingTest.Supplier list = new ChatHidingTest.Supplier();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat(TEST_CHAT, null, "Test Friend"), chat(GROUP, "Climbing", "Ana", "Bo")));
        assertEquals(Arrays.asList(TEST_CHAT + "=Test Friend", GROUP + "=Climbing"), listed());
        // Another read straight after is left alone; a later one puts its chats on top, and the older ones stay under.
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat("ONE_TO_ONE:7:61594291470579", null, "Too Soon")));
        assertEquals(2, listed().size());
        later();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat("ONE_TO_ONE:8:61594291470579", null, "Cy"), chat(TEST_CHAT, null, "Test Friend")));
        assertEquals(Arrays.asList("ONE_TO_ONE:8:61594291470579=Cy", TEST_CHAT + "=Test Friend", GROUP + "=Climbing"), listed());
        // A picked chat stays listed after newer chats push the others off.
        Settings.preferences.edit().putBoolean(ReadReceiptChats.CHAT_PREFIX + GROUP, true).commit();
        Object[] newer = new Object[ReadReceiptChats.RECENT_LIMIT + 3];
        for (int i = 0; i < newer.length; i++) newer[i] = chat("ONE_TO_ONE:" + (100 + i) + ":61594291470579", null, "Person " + i);
        later();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(newer));
        List<String> now = listed();
        assertEquals(ReadReceiptChats.RECENT_LIMIT + 1, now.size());
        assertEquals("ONE_TO_ONE:100:61594291470579=Person 0", now.get(0));
        assertEquals(GROUP + "=Climbing", now.get(now.size() - 1));
        assertFalse(now.contains(TEST_CHAT + "=Test Friend"));
    }

    @Test public void nothingIsListedWhileHideReadReceiptsIsOffPausedOrTheAccountIsUnknown() throws Exception {
        route();
        ChatHidingTest.Supplier list = new ChatHidingTest.Supplier();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat(TEST_CHAT, null, "Test Friend")));
        assertEquals(Collections.emptyList(), listed());
        prefs(null);
        Settings.preferences.edit().putBoolean("paused", true).commit();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat(TEST_CHAT, null, "Test Friend")));
        assertEquals(Collections.emptyList(), listed());
        // Without the account the list can't leave your own name out of a chat's.
        Settings.preferences.edit().putBoolean("paused", false).commit();
        for (File old : context.getDatabasePath(ChatHiding.KEY).getParentFile().listFiles()) old.delete();
        ChatHiding.resetForTests();
        route();
        ChatHiding.inboxRows(list, ChatHidingTest.Rows.of(chat(TEST_CHAT, null, "Test Friend")));
        assertEquals(Collections.emptyList(), listed());
        assertTrue(Settings.lastHookErrors().isEmpty());
    }

    @Test public void aBackupCarriesTheScopeAndThePickedChatsButNotTheirNames() {
        prefs(ReadReceiptChats.ONLY, TEST_CHAT);
        ReadReceiptChats.remember(Collections.singletonList(new String[] {TEST_CHAT, "Test Friend"}));
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(KEY));
        Map<String, Object> parsed = ChoiceCodec.parse(backup);
        assertEquals(ReadReceiptChats.ONLY, parsed.get(ReadReceiptChats.SCOPE));
        assertEquals(true, parsed.get(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT));
        assertFalse("names stay on this phone", backup.contains("Test Friend"));
        String other = ChoiceCodec.encode(Settings.preferences, Set.of("stories"));
        assertFalse(other.contains(ReadReceiptChats.SCOPE));
        assertFalse(other.contains(ReadReceiptChats.CHAT_PREFIX));
        ChoiceCodec.Value scope = ChoiceCodec.value(ReadReceiptChats.SCOPE);
        assertNotNull(scope);
        assertEquals(ReadReceiptChats.EXCEPT, ChoiceCodec.clean(scope, ReadReceiptChats.EXCEPT));
        assertNull("a scope this build doesn't offer", ChoiceCodec.clean(scope, "most"));
    }

    @Config(sdk = 36)
    @Test public void anImportedBackupPutsTheScopeAndThePickedChatsBack() {
        prefs(ReadReceiptChats.EXCEPT, TEST_CHAT);
        String backup = ChoiceCodec.encode(Settings.preferences, Settings.installed);
        Settings.preferences.edit().clear().commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            context.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("choices", backup));
            screen.get().getWindow().getDecorView().findViewWithTag("import_choices").performClick();
            assertTrue(Settings.preferences.getBoolean(KEY, false));
            assertEquals(ReadReceiptChats.EXCEPT, ReadReceiptChats.scope());
            assertTrue(Settings.preferences.getBoolean(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT, false));
        }
        open(TEST_CHAT, "m1");
        assertEquals(Arrays.asList("m1"), sent);
    }

    @Config(sdk = 36)
    @Test public void theScopeSitsUnderHideReadReceiptsAndOnlyAPickingScopeListsTheChats() throws Exception {
        route();
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            RadioGroup group = root.findViewWithTag("hide_read_receipts_scope_choices");
            assertNotNull(group);
            View react = root.findViewWithTag(Settings.KEEP_SEEN_REACT);
            assertSame("in the switch's block, under its other rows", ((View) react.getParent()).getParent(), group.getParent());
            assertEquals(ReadReceiptChats.SCOPES.size(), group.getChildCount());
            RadioButton all = root.findViewWithTag(ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.ALL);
            assertTrue("Every chat shows until another is picked", all.isChecked());
            assertEquals("Every chat", all.getText().toString());
            TextView help = root.findViewWithTag("hide_read_receipts_scope_help");
            assertTrue(help.getText().toString(), help.getText().toString().contains("Hide typing indicator and Hide Delivered still cover every chat"));
            LinearLayout chats = root.findViewWithTag("hide_read_receipts_chats_list");
            assertEquals("no chats to pick for every chat", View.GONE, chats.getVisibility());

            RadioButton only = root.findViewWithTag(ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.ONLY);
            assertEquals("Only the chats picked below", only.getText().toString());
            only.performClick();
            assertEquals(ReadReceiptChats.ONLY, Settings.preferences.getString(ReadReceiptChats.SCOPE, null));
            assertEquals("Chats to keep unseen: Only the chats picked below", ShadowToast.getTextOfLatestToast());
            assertEquals(View.VISIBLE, chats.getVisibility());
            assertNotNull("no chat yet says where they'll show", root.findViewWithTag("hide_read_receipts_chats_empty"));

            // The chat list shows a chat while settings sit behind Messenger, then Back returns here.
            page.pause().stop();
            ReadReceiptChats.remember(Collections.singletonList(new String[] {TEST_CHAT, "Test Friend"}));
            page.restart().resume();
            assertNull(root.findViewWithTag("hide_read_receipts_chats_empty"));
            Switch friend = root.findViewWithTag(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT);
            assertNotNull(friend);
            assertFalse(friend.isChecked());
            friend.performClick();
            assertTrue(Settings.preferences.getBoolean(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT, false));
            assertFalse("Turning a chat on leaves the main switch alone", Settings.preferences.getBoolean(KEY, false));

            root.findViewWithTag(ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.ALL).performClick();
            assertEquals(View.GONE, chats.getVisibility());
            assertTrue("the picks are kept for later", Settings.preferences.getBoolean(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT, false));
        }
    }

    @Config(sdk = 36)
    @Test public void aBuildThatCantReadTheChatListSaysSo() {
        Settings.preferences.edit().putString(ReadReceiptChats.SCOPE, ReadReceiptChats.EXCEPT).commit();
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            assertNull(root.findViewWithTag("hide_read_receipts_chats_empty"));
            TextView unlisted = root.findViewWithTag("hide_read_receipts_chats_unlisted");
            assertNotNull(unlisted);
            assertTrue(unlisted.isShown() || unlisted.getVisibility() == View.VISIBLE);
        }
    }

    @Test public void aChatsSwitchSitsWithHideReadReceiptsAndNeverGetsTheNewDot() {
        assertFalse(NewRowDots.counts(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT));
        assertEquals(SettingsActivity.sectionOf(KEY), SettingsActivity.sectionOf(ReadReceiptChats.CHAT_PREFIX + TEST_CHAT));
    }
}
