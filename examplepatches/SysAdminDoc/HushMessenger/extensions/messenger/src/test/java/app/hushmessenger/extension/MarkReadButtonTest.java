package app.hushmessenger.extension;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class MarkReadButtonTest {
    private final Object session = new Object();
    private final ThreadKey thread = new ThreadKey("chat");

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        Settings.lastReply = null;
        Settings.hookErrors.clear();
        synchronized (MarkReadButton.held) { MarkReadButton.held.clear(); }
        SeenHandler.sent.clear();
    }

    private void on(boolean hide, boolean button) {
        Settings.preferences.edit().putBoolean("hide_read_receipts", hide).putBoolean(MarkReadButton.KEY, button).commit();
    }

    private static String lastToast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void aTapSendsTheHeldSeenOnceThroughMessengersOwnHandler() {
        on(true, true);
        SeenHandler handler = new SeenHandler(thread);
        SeenHandler.open(session, handler, "message-1");
        SeenHandler.open(session, handler, "message-2");
        assertTrue("opening the chat sends nothing", SeenHandler.sent.isEmpty());

        // A reopened chat has a new key object that compares equal, as Messenger's ThreadKey does.
        Object tag = MarkReadButton.tag(session, new ThreadKey("chat"));
        assertTrue(MarkReadButton.clicked(tag, null));
        assertEquals(Arrays.asList("message-2"), SeenHandler.sent);
        assertEquals("Marked as read", lastToast());

        assertTrue(MarkReadButton.clicked(tag, null));
        assertEquals("a second tap has nothing left to send", Arrays.asList("message-2"), SeenHandler.sent);
        assertEquals("Nothing new to mark as read", lastToast());

        // The replay ends with the tap, so the next Seen is held back again.
        SeenHandler.open(session, handler, "message-3");
        assertEquals(Arrays.asList("message-2"), SeenHandler.sent);
    }

    @Test public void withTheButtonOffTheSeenIsOnlyKeptForAReactionAndPausedNothingIsHeld() {
        on(true, false);
        SeenHandler handler = new SeenHandler(thread);
        SeenHandler.open(session, handler, "message-1");
        assertTrue(SeenHandler.sent.isEmpty());
        assertEquals("kept for a reaction in the chat", 1, MarkReadButton.held.size());
        assertFalse(MarkReadButton.shown());
        synchronized (MarkReadButton.held) { MarkReadButton.held.clear(); }

        on(true, true);
        Settings.preferences.edit().putBoolean("paused", true).commit();
        SeenHandler.open(session, handler, "message-2");
        assertEquals("paused, Messenger sends Seen itself", Arrays.asList("message-2"), SeenHandler.sent);
        assertTrue(MarkReadButton.held.isEmpty());
        assertFalse(MarkReadButton.shown());
    }

    /**
     * #223: a reaction shows you read the chat, as a reply does, so the Seen held back for that chat goes out. Other
     * chats keep theirs, and the button isn't needed for it.
     */
    @Test public void aReactionSendsTheSeenHeldForItsOwnChatOnly() {
        on(true, false);
        SeenHandler.open(session, new SeenHandler(thread), "message-1");
        SeenHandler.open(session, new SeenHandler(new ThreadKey("another-chat")), "message-9");

        Settings.reactionSent(new ThreadKey("chat"));
        ShadowLooper.idleMainLooper();
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
        assertNull("not toasted", ShadowToast.getTextOfLatestToast());

        Settings.reactionSent(new ThreadKey("chat"));
        Settings.reactionSent(new ThreadKey("a-chat-with-nothing-held"));
        Settings.reactionSent(null);
        ShadowLooper.idleMainLooper();
        assertEquals("a second reaction has nothing left to send", Arrays.asList("message-1"), SeenHandler.sent);

        // The next Seen in that chat is held back again.
        SeenHandler.open(session, new SeenHandler(thread), "message-2");
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
        assertFalse(Settings.hookErrors.containsKey("hide_read_receipts"));
    }

    /** #365: Stay unseen when I react keeps the held Seen through a reaction from either sender, for the button. */
    @Test public void stayUnseenWhenIReactKeepsTheHeldSeen() {
        on(true, false);
        Settings.preferences.edit().putBoolean(Settings.KEEP_SEEN_REACT, true).commit();
        com.facebook.messaging.model.threadkey.ThreadKey chat = new com.facebook.messaging.model.threadkey.ThreadKey(null, 1);
        SeenHandler.open(session, new SeenHandler(chat), "message-1");
        Settings.reactionSent(chat);
        Settings.reactionSentBy(new ReactionSender(new ThreadHolder(chat)));
        ShadowLooper.idleMainLooper();
        assertTrue(SeenHandler.sent.isEmpty());
        assertFalse(MarkReadButton.held.isEmpty());
        // Off again, the next reaction lets it out.
        Settings.preferences.edit().putBoolean(Settings.KEEP_SEEN_REACT, false).commit();
        Settings.reactionSent(chat);
        ShadowLooper.idleMainLooper();
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
    }

    /**
     * #287: most reactions leave through the Mailbox SDK, past the mutation sender reactionSent sits in. The chat's
     * reaction bar sender keeps the chat in a holder of its own, as 588's 6FY keeps 5tN, and that chat's Seen goes out.
     */
    @Test public void aReactionFromTheChatsReactionBarSendsThatChatsSeen() {
        on(true, false);
        com.facebook.messaging.model.threadkey.ThreadKey chat = new com.facebook.messaging.model.threadkey.ThreadKey(null, 1);
        com.facebook.messaging.model.threadkey.ThreadKey other = new com.facebook.messaging.model.threadkey.ThreadKey(null, 2);
        SeenHandler.open(session, new SeenHandler(chat), "message-1");
        SeenHandler.open(session, new SeenHandler(other), "message-9");

        Settings.reactionSentBy(new ReactionSender(new ThreadHolder(chat)));
        ShadowLooper.idleMainLooper();
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
        assertNull("not toasted", ShadowToast.getTextOfLatestToast());

        // Messenger's mutation sender may see the same reaction next; nothing is left to send.
        Settings.reactionSent(chat);
        Settings.reactionSentBy(null);
        ShadowLooper.idleMainLooper();
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
        assertFalse(Settings.hookErrors.containsKey("hide_read_receipts"));

        // A sender that no longer holds a chat is reported, not guessed at.
        Settings.reactionSentBy(new ReactionSender(null));
        ShadowLooper.idleMainLooper();
        assertEquals(Arrays.asList("message-1"), SeenHandler.sent);
        assertTrue(Settings.hookErrors.containsKey("hide_read_receipts"));
    }

    @Test public void aReactionBarReactionWithHideReadReceiptsOffOrPausedSendsNothing() {
        com.facebook.messaging.model.threadkey.ThreadKey chat = new com.facebook.messaging.model.threadkey.ThreadKey(null, 1);
        on(true, false);
        SeenHandler.open(session, new SeenHandler(chat), "message-1");
        on(false, false);
        Settings.reactionSentBy(new ReactionSender(new ThreadHolder(chat)));
        on(true, false);
        Settings.preferences.edit().putBoolean("paused", true).commit();
        Settings.reactionSentBy(new ReactionSender(new ThreadHolder(chat)));
        ShadowLooper.idleMainLooper();
        assertTrue(SeenHandler.sent.isEmpty());
        assertFalse(Settings.hookErrors.containsKey("hide_read_receipts"));
    }

    /** With Hide read receipts off or paused, Messenger sent its own Seen, and a reaction sends nothing more. */
    @Test public void aReactionWithHideReadReceiptsOffOrPausedSendsNothing() {
        on(true, false);
        SeenHandler.open(session, new SeenHandler(thread), "message-1");
        on(false, false);
        Settings.reactionSent(thread);
        on(true, false);
        Settings.preferences.edit().putBoolean("paused", true).commit();
        Settings.reactionSent(thread);
        ShadowLooper.idleMainLooper();
        assertTrue(SeenHandler.sent.isEmpty());
    }

    @Test public void anotherAccountsTagOrAnotherChatSendsNothing() {
        on(true, true);
        SeenHandler.open(session, new SeenHandler(thread), "message-1");
        assertTrue(MarkReadButton.clicked(MarkReadButton.tag(new Object(), thread), null));
        assertTrue(MarkReadButton.clicked(MarkReadButton.tag(session, new ThreadKey("another-chat")), null));
        assertTrue(SeenHandler.sent.isEmpty());
        assertEquals("Nothing new to mark as read", lastToast());
    }

    @Test public void theButtonIsBuiltOnlyInChatsHideReadReceiptsKeepsUnseen() {
        // Both top bars' generated button() asks tag() first and builds nothing for null. The older bar's add() gets
        // only the plugin socket, so this is where Chats to keep unseen reaches its button too (#365).
        on(true, true);
        ThreadKey picked = new ThreadKey("picked");
        Settings.preferences.edit().putString(ReadReceiptChats.SCOPE, ReadReceiptChats.ONLY)
            .putBoolean(ReadReceiptChats.CHAT_PREFIX + picked, true).commit();
        assertNotNull(MarkReadButton.tag(session, picked));
        assertNull(MarkReadButton.tag(session, thread));
        Settings.preferences.edit().putString(ReadReceiptChats.SCOPE, ReadReceiptChats.EXCEPT).commit();
        assertNull(MarkReadButton.tag(session, picked));
        assertNotNull(MarkReadButton.tag(session, thread));
        Settings.preferences.edit().putString(ReadReceiptChats.SCOPE, ReadReceiptChats.ALL).commit();
        assertNotNull(MarkReadButton.tag(session, picked));
        assertNotNull(MarkReadButton.tag(session, thread));
    }

    @Test public void messengersOwnButtonsGoOnAsBefore() {
        assertFalse(MarkReadButton.clicked(null, null));
        assertFalse(MarkReadButton.clicked(new Object(), null));
        assertFalse(MarkReadButton.clicked("thread_view_title_bar_qr_scanner_button", null));
        assertNull(MarkReadButton.tag(null, thread));
        assertNull(MarkReadButton.tag(session, null));
    }

    @Test public void theButtonTakesTheDetailsButtonsPlaceInAFullBar() throws Exception {
        Object voice = new Button("audio_call_button"), video = new Button("video_call_button");
        Object details = new DetailsButton();
        Object ours = new Object();
        List<Object> full = new ArrayList<>(Arrays.asList(voice, video, details, null));
        assertTrue(MarkReadButton.place(full, ours));
        assertEquals(Arrays.asList(voice, video, ours, null), full);

        // The newer bar's list has no padding.
        List<Object> unpadded = new ArrayList<>(Arrays.asList(voice, video, details));
        assertTrue(MarkReadButton.place(unpadded, ours));
        assertEquals(Arrays.asList(voice, video, ours), unpadded);

        List<Object> roomy = new ArrayList<>(Arrays.asList(voice, details, null));
        assertTrue(MarkReadButton.place(roomy, ours));
        assertEquals("with room, it goes in ahead of details", Arrays.asList(voice, ours, details, null), roomy);
    }

    @Test public void onlyTheSettingsTagMarksTheDetailsButton() throws Exception {
        assertTrue(MarkReadButton.isDetails(new DetailsButton()));
        assertFalse(MarkReadButton.isDetails(new Button("circles_settings_button")));
        assertFalse(MarkReadButton.isDetails(new Button(null)));
        assertFalse(MarkReadButton.isDetails(new Object()));
    }

    /** #122: the chats with no button. Their bars were full with no details button, or had details past the three it shows. */
    @Test public void aFullBarWithoutADetailsButtonGivesUpItsLastButtonThatIsntForCalls() throws Exception {
        Object voice = new Button("audio_call_button"), video = new Button("video_call_button");
        Object friend = new Button("friendship_status_button"), details = new DetailsButton();
        Object ours = new Button("hush_mark_read_button");

        List<Object> noDetails = new ArrayList<>(Arrays.asList(friend, voice, video, null));
        assertTrue(MarkReadButton.place(noDetails, ours));
        assertEquals(Arrays.asList(ours, voice, video, null), noDetails);

        List<Object> detailsCutOff = new ArrayList<>(Arrays.asList(friend, voice, video, details));
        assertTrue(MarkReadButton.place(detailsCutOff, ours));
        assertEquals("it shows, among the first three", Arrays.asList(ours, voice, video, details), detailsCutOff);

        // Messenger's chat Label button (its TAG icon) is the bar's own button class and sets no test tag at all.
        Object label = new Button(null);
        List<Object> labeled = new ArrayList<>(Arrays.asList(label, voice, video, details));
        assertTrue(MarkReadButton.place(labeled, ours));
        assertEquals(Arrays.asList(ours, voice, video, details), labeled);

        Object share = new Button("broadcast_channel_share_button"), bell = new Button("notification_button");
        Object invite = new Button("thread_view_title_bar_channel_invite_button");
        List<Object> channel = new ArrayList<>(Arrays.asList(share, invite, bell));
        assertTrue(MarkReadButton.place(channel, ours));
        assertEquals(Arrays.asList(share, invite, ours), channel);
    }

    @Test public void noCallButtonIsEverGivenUp() throws Exception {
        Object ours = new Button("hush_mark_read_button");
        for (String tag : MarkReadButton.CALL_TAGS) assertTrue(tag, MarkReadButton.isCall(new Button(tag)));
        assertFalse(MarkReadButton.isCall(new Button("friendship_status_button")));
        assertFalse(MarkReadButton.isCall(new Object()));

        Object voice = new Button("audio_call_button"), dot = new Button("audio_call_button_green_dot"), video = new Button("video_call_button");
        List<Object> calls = new ArrayList<>(Arrays.asList(voice, dot, video, new Button("friendship_status_button")));
        List<Object> same = new ArrayList<>(calls);
        assertFalse(MarkReadButton.place(calls, ours));
        assertEquals(same, calls);

        // Messenger's join a call button is another class with no tag to read.
        Object join = new Object(), friend = new Button("friendship_status_button");
        List<Object> joining = new ArrayList<>(Arrays.asList(friend, voice, join));
        assertTrue(MarkReadButton.place(joining, ours));
        assertEquals(Arrays.asList(ours, voice, join), joining);
    }

    /**
     * #122: a chat with call buttons and no Mark as read. Messenger's Meta AI chat button and a group's home button are
     * classes of their own ahead of the call buttons, and the bar drops details to keep three, so nothing could give way.
     */
    @Test public void theMetaAiOrGroupHomeButtonGivesWayAheadOfTheCallButtons() throws Exception {
        Object voice = new Button("audio_call_button"), video = new Button("video_call_button");
        Object ours = new Button("hush_mark_read_button");
        Object metaAi = new MetaAiButton(), groupHome = new GroupHomeButton();
        assertTrue(MarkReadButton.givesWay(metaAi));
        assertTrue(MarkReadButton.givesWay(groupHome));

        List<Object> chat = new ArrayList<>(Arrays.asList(metaAi, voice, video));
        assertTrue(MarkReadButton.place(chat, ours));
        assertEquals(Arrays.asList(ours, voice, video), chat);

        List<Object> group = new ArrayList<>(Arrays.asList(groupHome, voice, video));
        assertTrue(MarkReadButton.place(group, ours));
        assertEquals(Arrays.asList(ours, voice, video), group);

        // The join a call button, or any other class nobody named, still stays.
        Object join = new Object(), unknown = new Other();
        assertFalse(MarkReadButton.givesWay(join));
        assertFalse(MarkReadButton.givesWay(unknown));
        List<Object> joining = new ArrayList<>(Arrays.asList(metaAi, join, unknown));
        assertTrue(MarkReadButton.place(joining, ours));
        assertEquals(Arrays.asList(ours, join, unknown), joining);
        List<Object> neither = new ArrayList<>(Arrays.asList(unknown, voice, video));
        assertFalse(MarkReadButton.place(neither, ours));
        assertEquals(Arrays.asList(unknown, voice, video), neither);
    }

    @Test public void withRoomItsAddedAndNothingIsGivenUp() throws Exception {
        Object a = new Button("a");
        Object ours = new Button("hush_mark_read_button");
        List<Object> roomy = new ArrayList<>(Arrays.asList(a, null, null));
        assertTrue(MarkReadButton.place(roomy, ours));
        assertEquals(Arrays.asList(a, null, null, ours), roomy);

        List<Object> untouched = new ArrayList<>(Arrays.asList(a, null));
        assertFalse(MarkReadButton.place(untouched, null));
        assertEquals(Arrays.asList(a, null), untouched);
    }

    @Test public void theBarIsLeftAloneWhenTheButtonIsOff() {
        on(true, false);
        List<Object> buttons = new ArrayList<>(Arrays.asList(new DetailsButton()));
        MarkReadButton.add(buttons, new Object());
        assertEquals(1, buttons.size());
        MarkReadButton.add(null, new Object());
    }

    @Test public void theNewerBarGetsItsOwnListBackWhenNothingIsAdded() {
        List<Object> buttons = Collections.unmodifiableList(Arrays.asList(new Button("audio_call_button"), new DetailsButton()));
        on(true, false);
        assertSame(buttons, MarkReadButton.addTo(buttons, session, thread, new Object()));
        // Unpatched, the extension has no button to build, so the list stays Messenger's own.
        on(true, true);
        assertSame(buttons, MarkReadButton.addTo(buttons, session, thread, new Object()));
        assertNull(MarkReadButton.addTo(null, session, thread, new Object()));
    }

    @Test public void theNewerBarsListComesBackWithOrWithoutTheChatHandedOver() {
        List<Object> buttons = Collections.unmodifiableList(Arrays.asList(new Button("audio_call_button"), new DetailsButton()));
        on(true, true);
        MarkReadButton.enter(session, thread, new Object());
        assertSame(buttons, MarkReadButton.addTo(buttons));
        // The handover is used once; a list that comes back without one still goes through untouched.
        assertSame(buttons, MarkReadButton.addTo(buttons));
        assertNull(MarkReadButton.addTo(null));
    }

    /** Messenger's read handler as the patch leaves it: Hide read receipts asks first, then the stock job runs. */
    static final class SeenHandler {
        static final List<String> sent = new ArrayList<>();
        final Object thread;

        SeenHandler(Object thread) { this.thread = thread; }

        static void open(Object session, SeenHandler handler, String messageId) {
            if (Settings.hideChatSeen(session, handler.thread, handler, messageId)) return;
            sent.add(messageId);
        }
    }

    /** A top bar button shaped like Messenger's: a listener and the test tag, kept in more than one String field. */
    static class Button {
        final Object listener = new Object();
        final String label = "Thread details";
        final String tag;

        Button(String tag) { this.tag = tag; }
    }

    /** The details button, whose tag sits in its superclass's field. */
    static final class DetailsButton extends Button {
        DetailsButton() { super("settings_button"); }
    }

    /** 586's top bar buttons share an abstract base class. */
    abstract static class Base { }

    /** A 586 button itself, the class the details button and the wrapped call buttons are: its test tag and a listener. */
    static final class Inner extends Base {
        final Object listener = new Object();
        final String testKey;

        Inner(String testKey) { this.testKey = testKey; }
    }

    /** The impression logger 586's call button wrapper holds, an interface with more than one method. */
    interface Logger {
        void seen(Object view, String tag, int index);

        void gone();
    }

    /** How 586 hands over its audio and video call buttons: the button inside, typed as the base, and a logger. */
    static final class Wrapper extends Base {
        final Logger logger = null;
        final Base inner;

        Wrapper(Base inner) { this.inner = inner; }
    }

    /** Messenger's Meta AI chat button: its own class, with a label, the tag and its tap handlers. */
    static final class MetaAiButton {
        final int icon = 1;
        final String label = "Meta AI";
        final String tag = "thread_view_meta_ai_button";
        final Object onTap = new Object();
    }

    /** A group's home button: its own class holding the group's home repository, the chat and two inner buttons. */
    static final class GroupHomeButton {
        final HomebaseRepository repository = new HomebaseRepository();
        final Object thread = new Object();
        final Object first = new Button(null), second = new Button(null);
    }

    static final class HomebaseRepository { }

    static final class Other {
        final String label = "Something new";
    }

    /** The chat's reaction bar sender as 588's 6FY is: the account, a Context, a lazy and the chat's holder. */
    static final class ReactionSender {
        final Object session = new Object();
        final Context context = RuntimeEnvironment.getApplication();
        final Object lazy = new Object();
        final ThreadHolder thread;

        ReactionSender(ThreadHolder thread) { this.thread = thread; }
    }

    /** 588's 5tN: the chat's key in a field of its own. */
    static final class ThreadHolder {
        final com.facebook.messaging.model.threadkey.ThreadKey key;

        ThreadHolder(com.facebook.messaging.model.threadkey.ThreadKey key) { this.key = key; }
    }

    private static final class ThreadKey {
        private final String id;

        ThreadKey(String id) { this.id = id; }

        @Override public boolean equals(Object other) {
            return other instanceof ThreadKey && id.equals(((ThreadKey) other).id);
        }

        @Override public int hashCode() { return id.hashCode(); }

        /** The chat's key as Hide read receipts' per-chat switches spell it, like Messenger's own ThreadKey. */
        @Override public String toString() { return id; }
    }
}
