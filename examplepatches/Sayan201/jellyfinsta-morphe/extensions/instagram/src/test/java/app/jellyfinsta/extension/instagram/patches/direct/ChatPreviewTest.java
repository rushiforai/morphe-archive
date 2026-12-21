package app.jellyfinsta.extension.instagram.patches.direct;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.jellyfinsta.extension.instagram.settings.preference.Helper;
import app.jellyfinsta.extension.instagram.settings.preference.ScreenBuilder;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.SwitchPref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class ChatPreviewTest {
    private enum MenuRow {
        THREAD_LEVEL_DEBUG,
        MARK_AS_UNREAD,
        DELETE
    }

    private static final class FakeMessage {
        final String id;
        final String sender;
        final String text;
        final String time;
        final String kind;
        final boolean mine;

        FakeMessage(String id, String sender, String text, String time, String kind, boolean mine) {
            this.id = id;
            this.sender = sender;
            this.text = text;
            this.time = time;
            this.kind = kind;
            this.mine = mine;
        }
    }

    private enum MenuRowWithUnusedCall {
        AUDIO_CALL,
        THREAD_LEVEL_DEBUG,
        MARK_AS_UNREAD
    }

    private ChatPreview.Access originalAccess;
    private boolean originalPreviewChatsStatus;

    @Before
    public void setUp() {
        originalAccess = ChatPreview.access;
        originalPreviewChatsStatus = SettingsStatus.previewChats;

        Context context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_REPLY.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_MARK_READ.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_TIMESTAMPS.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_MENU_PLACEMENT.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_HIDE_UPSELL.key, true);
        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_GHOST_OPEN.key, true);
        ChatPreview.endGhostSession();
    }

    @After
    public void tearDown() {
        ChatPreview.endGhostSession();
        ChatPreview.access = originalAccess;
        SettingsStatus.previewChats = originalPreviewChatsStatus;
    }

    @Test
    public void offerAndLabelInsertPreviewAtTopWhenEnabled() {
        List<Object> rows = new ArrayList<>(Arrays.asList(MenuRow.MARK_AS_UNREAD, MenuRow.DELETE));
        ChatPreview.offer(rows, MenuRow.class, () -> true);
        assertEquals(Arrays.asList(MenuRow.THREAD_LEVEL_DEBUG, MenuRow.MARK_AS_UNREAD, MenuRow.DELETE), rows);

        // Offering again does not duplicate
        ChatPreview.offer(rows, MenuRow.class, () -> true);
        assertEquals(3, rows.size());

        String[] labels = new String[]{"debug", "Mark as unread", "Delete"};
        ChatPreview.label(rows, labels, () -> true);
        assertArrayEquals(new String[]{"Preview", "Mark as unread", "Delete"}, labels);

        List<Object> disabledRows = new ArrayList<>(Arrays.asList(MenuRow.MARK_AS_UNREAD));
        ChatPreview.offer(disabledRows, MenuRow.class, () -> false);
        assertEquals(1, disabledRows.size());

        List<Object> nonColliding = new ArrayList<>(Arrays.asList(MenuRowWithUnusedCall.MARK_AS_UNREAD));
        ChatPreview.offer(nonColliding, MenuRowWithUnusedCall.class, () -> true);
        assertEquals(Arrays.asList(MenuRowWithUnusedCall.AUDIO_CALL, MenuRowWithUnusedCall.MARK_AS_UNREAD), nonColliding);
        assertTrue(ChatPreview.isRow(MenuRowWithUnusedCall.AUDIO_CALL));
        assertFalse(ChatPreview.isRow(MenuRowWithUnusedCall.THREAD_LEVEL_DEBUG));
    }

    @Test
    public void readSortsCapsAt30AndRespectsActionLogSubSetting() {
        List<Object> stored = new ArrayList<>();
        stored.add(new FakeMessage("m2", "200", "newer", "2000000", "TEXT", false));
        stored.add(new FakeMessage("m1", "100", "older", "1000000", "TEXT", true));
        stored.add(new FakeMessage("sys", "200", "reacted", "1500000", "ACTION_LOG", false));
        for (int i = 0; i < 35; i++) {
            stored.add(new FakeMessage("bulk" + i, "200", "msg " + i, String.valueOf((3 + i) * 1_000_000L), "TEXT", false));
        }

        ChatPreview.Access fake = new ChatPreview.Access() {
            @Override public List<Object> messages(Object s, Object k) { return stored; }
            @Override public void send(Object s, Object k, String t) {}
            @Override public boolean isMessage(Object m) { return m instanceof FakeMessage; }
            @Override public String text(Object m) { return ((FakeMessage) m).text; }
            @Override public String time(Object m) { return ((FakeMessage) m).time; }
            @Override public String kind(Object m) { return ((FakeMessage) m).kind; }
            @Override public boolean mine(Object m) { return ((FakeMessage) m).mine; }
            @Override public String id(Object m) { return ((FakeMessage) m).id; }
            @Override public String sender(Object m) { return ((FakeMessage) m).sender; }
            @Override public String account(Object s) { return "100"; }
            @Override public String threadId(Object k) { return "thread_1"; }
            @Override public boolean hasMarkReadHooks() { return false; }
            @Override public void sendSeen(Object s, String t, String msg, String snd) {}
            @Override public void markUnread(Object s, Object k, boolean u) {}
        };

        List<ChatPreview.Line> hiddenLogs = ChatPreview.read(new Object(), new Object(), fake, true);
        assertNotNull(hiddenLogs);
        assertEquals(ChatPreview.SHOWN, hiddenLogs.size());
        assertEquals("msg 34", hiddenLogs.get(hiddenLogs.size() - 1).text);

        List<ChatPreview.Line> smallWithLogs = ChatPreview.read(
                new Object(),
                new Object(),
                new ChatPreview.Access() {
                    @Override public List<Object> messages(Object s, Object k) { return stored.subList(0, 3); }
                    @Override public void send(Object s, Object k, String t) {}
                    @Override public boolean isMessage(Object m) { return m instanceof FakeMessage; }
                    @Override public String text(Object m) { return ((FakeMessage) m).text; }
                    @Override public String time(Object m) { return ((FakeMessage) m).time; }
                    @Override public String kind(Object m) { return ((FakeMessage) m).kind; }
                    @Override public boolean mine(Object m) { return ((FakeMessage) m).mine; }
                    @Override public String id(Object m) { return ((FakeMessage) m).id; }
                    @Override public String sender(Object m) { return ((FakeMessage) m).sender; }
                    @Override public String account(Object s) { return "100"; }
                    @Override public String threadId(Object k) { return "thread_1"; }
                    @Override public boolean hasMarkReadHooks() { return false; }
                    @Override public void sendSeen(Object s, String t, String msg, String snd) {}
                    @Override public void markUnread(Object s, Object k, boolean u) {}
                },
                false
        );
        assertNotNull(smallWithLogs);
        assertEquals(3, smallWithLogs.size());
        assertEquals("older", smallWithLogs.get(0).text);
        assertTrue(smallWithLogs.get(0).mine);
        assertEquals("reacted", smallWithLogs.get(1).text);
        assertEquals("newer", smallWithLogs.get(2).text);
    }

    @Test
    public void timestampsSubSettingControlsGroupedTimestampHeaders() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout list = new LinearLayout(context);
        TextView status = new TextView(context);
        long t0 = 1_700_000_000_000_000L;
        long t1 = t0 + 60_000_000L;         // 1 min later -> same cluster
        long t2 = t0 + 20L * 60_000_000L;   // 20 min later -> new timestamp header
        List<ChatPreview.Line> lines = Arrays.asList(
                new ChatPreview.Line("hi", t0, false, new Object()),
                new ChatPreview.Line("how are you?", t1, false, new Object()),
                new ChatPreview.Line("still there?", t2, false, new Object())
        );

        ChatPreview.fill(list, status, lines, true);
        // 3 message rows + 2 grouped timestamp headers = 5 children
        assertEquals(5, list.getChildCount());
        assertTrue(list.getChildAt(0) instanceof TextView);
        assertTrue(list.getChildAt(3) instanceof TextView);

        ChatPreview.fill(list, status, lines, false);
        assertEquals(3, list.getChildCount());
    }

    @Test
    public void mediaCardsClassifyAndInvokeGhostOpenOnTap() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout list = new LinearLayout(context);
        TextView status = new TextView(context);
        List<ChatPreview.Line> lines = Arrays.asList(
                new ChatPreview.Line("Reel", 1_700_000_000_000_000L, false, new Object(), "msg_reel_1", ChatPreview.MediaType.REEL),
                new ChatPreview.Line("hello", 1_700_000_010_000_000L, true, new Object(), "msg_txt_2", ChatPreview.MediaType.NONE)
        );
        String[] clickedId = {null};
        ChatPreview.fill(list, status, lines, false, true, line -> clickedId[0] = line.messageId);
        assertEquals(2, list.getChildCount());

        LinearLayout reelRow = (LinearLayout) list.getChildAt(0);
        View reelCard = reelRow.getChildAt(0);
        assertTrue(reelCard.isClickable());
        reelCard.performClick();
        assertEquals("msg_reel_1", clickedId[0]);

        assertEquals(ChatPreview.MediaType.REEL, ChatPreview.classifyMedia(null, "CLIP"));
        assertEquals(ChatPreview.MediaType.POST, ChatPreview.classifyMedia("", "XMA_SHARE"));
        assertEquals(ChatPreview.MediaType.NONE, ChatPreview.classifyMedia("hi", "TEXT"));
    }

    @Test
    public void ghostSessionSuppressesSeenUntilClearedOrExplicitlyMarkedRead() {
        SettingsStatus.previewChats();
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        String[] openedTarget = {null};
        boolean[] seenCalled = {false};
        boolean[] unreadCleared = {false};
        FakeMessage newest = new FakeMessage("item_42", "sender_7", "Reel", "1000", "CLIP", false);

        ChatPreview.Access fake = new ChatPreview.Access() {
            @Override public List<Object> messages(Object s, Object k) { return Arrays.asList(newest); }
            @Override public void send(Object s, Object k, String t) {}
            @Override public boolean isMessage(Object m) { return true; }
            @Override public String text(Object m) { return null; }
            @Override public String time(Object m) { return ((FakeMessage) m).time; }
            @Override public String kind(Object m) { return ((FakeMessage) m).kind; }
            @Override public boolean mine(Object m) { return false; }
            @Override public String id(Object m) { return ((FakeMessage) m).id; }
            @Override public String sender(Object m) { return ((FakeMessage) m).sender; }
            @Override public String account(Object s) { return "self"; }
            @Override public String threadId(Object k) { return String.valueOf(k); }
            @Override public boolean hasMarkReadHooks() { return true; }
            @Override public void sendSeen(Object s, String tid, String mid, String sid) {
                assertFalse(ChatPreview.shouldSuppressSeen(tid));
                seenCalled[0] = true;
            }
            @Override public void markUnread(Object s, Object k, boolean u) { unreadCleared[0] = true; }
            @Override public boolean canOpenThread() { return true; }
            @Override public boolean openThread(Activity a, Object am, Object s, Object k) {
                openedTarget[0] = String.valueOf(k);
                return true;
            }
        };
        ChatPreview.access = fake;

        assertFalse(ChatPreview.shouldSuppressSeen("thread_99"));
        assertTrue(ChatPreview.openInGhostMode(activity, new Object(), "thread_99", new Object(), "item_42"));
        assertEquals("thread_99", openedTarget[0]);
        assertTrue(ChatPreview.isGhostSessionActive());
        assertTrue(ChatPreview.shouldSuppressSeen("thread_99"));
        assertFalse(ChatPreview.shouldSuppressSeen("other_thread"));

        android.os.Bundle bundle = new android.os.Bundle();
        ChatPreview.applyPendingScrollTarget(bundle);
        assertEquals("item_42", bundle.getString("DirectFragment.DIRECT_FRAGMENT_ARGUMENT_SCROLL_TO_MESSAGE_ID"));

        // Fragment attachment and destruction end ghost mode automatically and notify user
        Object frag = new Object();
        ChatPreview.onThreadFragmentCreated(frag);
        assertTrue(ChatPreview.shouldSuppressSeen("thread_99"));
        ChatPreview.onThreadFragmentDestroyed(frag);
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertFalse(ChatPreview.isGhostSessionActive());
        assertFalse(ChatPreview.shouldSuppressSeen("thread_99"));
        assertEquals(
                "Exited Ghost preview • Read receipts resumed",
                org.robolectric.shadows.ShadowToast.getTextOfLatestToast()
        );

        // Normal inbox open also clears any active ghost session
        assertTrue(ChatPreview.openInGhostMode(activity, new Object(), "thread_99", new Object(), null));
        assertTrue(ChatPreview.shouldSuppressSeen("thread_99"));
        ChatPreview.onNativeThreadLaunch();
        assertFalse(ChatPreview.shouldSuppressSeen("thread_99"));

        // Explicit Mark as read succeeds even if ghost session was active, and clears ghost session
        ChatPreview.beginGhostSession("thread_99");
        List<ChatPreview.Line> lines = Arrays.asList(new ChatPreview.Line("Reel", 1000L, false, newest));
        assertTrue(ChatPreview.markRead(new Object(), "thread_99", lines, fake));
        assertTrue(seenCalled[0]);
        assertTrue(unreadCleared[0]);
        assertFalse(ChatPreview.isGhostSessionActive());
    }

    @Test
    public void markReadSendsSeenAndClearsUnread() {
        boolean[] seenCalled = {false};
        boolean[] unreadCleared = {false};
        FakeMessage newest = new FakeMessage("item_99", "sender_42", "hello", "1000", "TEXT", false);

        ChatPreview.Access fake = new ChatPreview.Access() {
            @Override public List<Object> messages(Object s, Object k) { return null; }
            @Override public void send(Object s, Object k, String t) {}
            @Override public boolean isMessage(Object m) { return true; }
            @Override public String text(Object m) { return ((FakeMessage) m).text; }
            @Override public String time(Object m) { return ((FakeMessage) m).time; }
            @Override public String kind(Object m) { return ((FakeMessage) m).kind; }
            @Override public boolean mine(Object m) { return false; }
            @Override public String id(Object m) { return ((FakeMessage) m).id; }
            @Override public String sender(Object m) { return ((FakeMessage) m).sender; }
            @Override public String account(Object s) { return "self"; }
            @Override public String threadId(Object k) { return "thread_7"; }
            @Override public boolean hasMarkReadHooks() { return true; }
            @Override public void sendSeen(Object s, String threadId, String messageId, String senderId) {
                assertEquals("thread_7", threadId);
                assertEquals("item_99", messageId);
                assertEquals("sender_42", senderId);
                seenCalled[0] = true;
            }
            @Override public void markUnread(Object s, Object k, boolean unread) {
                assertFalse(unread);
                unreadCleared[0] = true;
            }
        };

        List<ChatPreview.Line> lines = Arrays.asList(new ChatPreview.Line("hello", 1000L, false, newest));
        assertTrue(ChatPreview.markRead(new Object(), new Object(), lines, fake));
        assertTrue(seenCalled[0]);
        assertTrue(unreadCleared[0]);
    }

    @Test
    public void dialogHidesReplyBoxWhenReplySubSettingDisabled() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        ChatPreview.access = new ChatPreview.Access() {
            @Override public List<Object> messages(Object s, Object k) { return new ArrayList<>(); }
            @Override public void send(Object s, Object k, String t) {}
            @Override public boolean isMessage(Object m) { return false; }
            @Override public String text(Object m) { return null; }
            @Override public String time(Object m) { return null; }
            @Override public String kind(Object m) { return null; }
            @Override public boolean mine(Object m) { return false; }
            @Override public String id(Object m) { return null; }
            @Override public String sender(Object m) { return null; }
            @Override public String account(Object s) { return null; }
            @Override public String threadId(Object k) { return null; }
            @Override public boolean hasMarkReadHooks() { return true; }
            @Override public void sendSeen(Object s, String t, String m, String sender) {}
            @Override public void markUnread(Object s, Object k, boolean u) {}
        };

        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_REPLY.key, false);
        AlertDialog readOnly = ChatPreview.show(activity, new Object(), new Object(), null, false);
        assertNull(findFirstEditText(readOnly.getWindow().getDecorView()));
        assertNull(findTextViewByText(readOnly.getWindow().getDecorView(), "Mark as read"));
        readOnly.dismiss();

        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS_REPLY.key, true);
        AlertDialog withReply = ChatPreview.show(activity, new Object(), new Object(), new Object(), true);
        assertNotNull(findFirstEditText(withReply.getWindow().getDecorView()));
        assertNotNull(findTextViewByText(withReply.getWindow().getDecorView(), "Mark as read"));
        withReply.dismiss();
    }

    @Test
    public void menuPlacementMovesMenuAboveChatWhenBottomClips() {
        assertNull(ChatMenuPlacement.place(200, 300, 380, 50, 1000, 380));
        int[] movedAbove = ChatMenuPlacement.place(200, 820, 880, 50, 900, 880);
        assertArrayEquals(new int[]{620, 0}, movedAbove);

        MotionEvent stale = MotionEvent.obtain(100, 100, MotionEvent.ACTION_DOWN, 50f, 300f, 0);
        assertEquals(-1, ChatMenuPlacement.fingerY(stale, 100 + ChatMenuPlacement.PRESS_MAX_AGE_MS + 10));
        stale.recycle();
    }

    public static class TestPreferenceFragment extends android.preference.PreferenceFragment {}

    @Test
    public void jellyfinstaSettingsExposesPreviewChatsAndSubSettings() {
        SettingsStatus.previewChats();
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        TestPreferenceFragment fragment = new TestPreferenceFragment();
        activity.getFragmentManager().beginTransaction().add(android.R.id.content, fragment).commitNow();
        PreferenceManager pm = fragment.getPreferenceManager();
        pm.setSharedPreferencesName(Constants.SHARED_PREF_NAME);
        PreferenceScreen screen = pm.createPreferenceScreen(activity);
        Helper helper = new Helper(activity);

        SharedPref.setBooleanPref(Settings.PREVIEW_CHATS.key, false);
        new ScreenBuilder(activity, screen, helper).buildFragment(Constants.FRAGMENT_SETTINGS);
        helper.updateDependencies(screen);

        // Root screen now exposes Messages as a sub-settings entry
        assertNotNull(screen.findPreference(Constants.FRAGMENT_MESSAGES));

        // Open the Messages sub-settings screen and verify all Preview Chats toggles
        PreferenceScreen messagesScreen = pm.createPreferenceScreen(activity);
        new ScreenBuilder(activity, messagesScreen, helper).buildFragment(Constants.FRAGMENT_MESSAGES);
        helper.updateDependencies(messagesScreen);

        SwitchPref master = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS.key);
        SwitchPref reply = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_REPLY.key);
        SwitchPref markRead = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_MARK_READ.key);
        SwitchPref timestamps = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_TIMESTAMPS.key);
        SwitchPref hideLogs = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS.key);
        SwitchPref placement = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_MENU_PLACEMENT.key);
        SwitchPref hideUpsell = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_HIDE_UPSELL.key);
        SwitchPref ghostOpen = (SwitchPref) messagesScreen.findPreference(Settings.PREVIEW_CHATS_GHOST_OPEN.key);

        assertNotNull(master);
        assertNotNull(reply);
        assertNotNull(markRead);
        assertNotNull(timestamps);
        assertNotNull(hideLogs);
        assertNotNull(placement);
        assertNotNull(hideUpsell);
        assertNotNull(ghostOpen);
        assertTrue(ChatPreview.hidePlusUpsell() == false);
    }

    private static TextView findTextViewByText(View root, String text) {
        if (root instanceof TextView && text.equals(((TextView) root).getText().toString())) {
            return (TextView) root;
        }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findTextViewByText(vg.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static EditText findFirstEditText(View root) {
        if (root instanceof EditText) return (EditText) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                EditText found = findFirstEditText(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
