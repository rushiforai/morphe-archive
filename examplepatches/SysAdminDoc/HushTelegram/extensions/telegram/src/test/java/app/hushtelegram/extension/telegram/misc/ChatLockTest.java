/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Lock picked chats' decisions: which chats ask before they open, what an answer does, how long an
 * unlock lasts, and the long press items that lock and unlock them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ChatLockTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long USER = 1000;

    /** The chat screens Telegram made, each with the arguments it was opened with. */
    private static final class FakeTelegram implements ChatLock.Telegram {
        final Map<Object, Bundle> screens = new HashMap<>();
        final List<Object> shown = new ArrayList<>();
        final List<Object> closed = new ArrayList<>();
        /** Topic lists the chat list opened in its side panel. */
        final Set<Object> sliding = new HashSet<>();
        /** Each full screen topic list made for one from the side panel, by the one it stands in for. */
        final Map<Object, Object> fresh = new HashMap<>();
        boolean fingerprint;

        @Override public Bundle arguments(Object chat) { return screens.get(chat); }
        @Override public int account(Object chat) { return 0; }
        @Override public boolean present(Object chat) {
            shown.add(chat);
            return true;
        }
        @Override public void close(Object chat) { closed.add(chat); }
        @Override public boolean fingerprintOn() { return fingerprint; }
        @Override public boolean slidingTopics(Object topics) { return sliding.contains(topics); }
        @Override public Object freshTopics(Object topics) {
            Object made = new Object();
            screens.put(made, screens.get(topics));
            fresh.put(topics, made);
            return made;
        }

        /** The chat each message search found is in. */
        final Map<Object, Long> found = new HashMap<>();

        @Override public long foundChat(Object message) {
            Long dialog = found.get(message);
            return dialog == null ? 0 : dialog;
        }
        @Override public int foundAccount(Object message) { return 0; }

        /** The message each attach menu music entry holds. */
        final Map<Object, Object> entries = new HashMap<>();

        @Override public Object foundEntry(Object entry) { return entries.get(entry); }

        /** How many messages the server has for the search each page answers. */
        final Map<Object, Integer> counts = new HashMap<>();

        @Override public int pageCount(Object page) {
            Integer count = counts.get(page);
            return count == null ? 0 : count;
        }

        @Override public List<?> pageMessages(Object page) { return ((FakePage) page).messages; }
        @Override public int pageNextRate(Object page) { return ((FakePage) page).nextRate; }
        @Override public long rawChat(Object message) { return ((FakeRaw) message).chat; }
        @Override public int rawId(Object message) { return ((FakeRaw) message).id; }
        @Override public int requestLimit(Object request) { return request instanceof FakeRequest ? ((FakeRequest) request).limit : 0; }
        @Override public ChatLock.Offsets offsets(Object request) { return ((FakeRequest) request).offsets; }
        @Override public void setOffsets(Object request, ChatLock.Offsets offsets) { ((FakeRequest) request).offsets = offsets; }
        @Override public Object inputPeer(int account, long dialog) { return "peer " + dialog; }
        @Override public int connectionsAccount(Object connections) { return 0; }
        @Override public Class<?> callbackType() { return Callback.class; }

        /** The offsets each request sent again asked from, in order. */
        final List<ChatLock.Offsets> resent = new ArrayList<>();

        @Override public void resend(Object connections, Object request, Object callback) {
            resent.add(((FakeRequest) request).offsets);
        }

        @Override public void setPageCount(Object page, int count) { counts.put(page, count); }
        @Override public boolean wholeAnswer(Object page) { return ((FakePage) page).whole; }
        @Override public String searchKey(Object request) { return ((FakeRequest) request).query; }
    }

    /** Telegram's request callback, as the test's own type. */
    public interface Callback {
        void run(Object response, Object error);
    }

    /** A paged search request: how many it asks for, where from and what for. */
    private static final class FakeRequest {
        final int limit;
        ChatLock.Offsets offsets = new ChatLock.Offsets(0, 0, null);
        String query = "cats";

        FakeRequest(int limit) { this.limit = limit; }
    }

    /** A message as the server sent it. */
    private static final class FakeRaw {
        final int id;
        final long chat;

        FakeRaw(int id, long chat) {
            this.id = id;
            this.chat = chat;
        }
    }

    /** A page of search results. */
    private static final class FakePage {
        final ArrayList<Object> messages = new ArrayList<>();
        final int nextRate;
        /** Every result in one page, with no count (messages.messages). */
        boolean whole;

        /** [chats] in order, the first with ID [firstId] and each after it one lower. */
        FakePage(int nextRate, int firstId, long... chats) {
            this.nextRate = nextRate;
            for (int i = 0; i < chats.length; i++) messages.add(new FakeRaw(firstId - i, chats[i]));
        }
    }

    private static long[] chats(long chat, int count) {
        long[] all = new long[count];
        Arrays.fill(all, chat);
        return all;
    }

    /** Each question put, answered by the test. */
    private static final class FakePrompt implements ChatLock.Prompt {
        final List<Boolean> biometric = new ArrayList<>();
        Runnable granted;
        Runnable ended;

        @Override public void ask(Activity activity, boolean biometric, Runnable granted, Runnable ended) {
            this.biometric.add(biometric);
            this.granted = granted;
            this.ended = ended;
        }

        void right() {
            ended.run();
            granted.run();
        }
    }

    private final FakeTelegram telegram = new FakeTelegram();
    private final FakePrompt prompt = new FakePrompt();
    private ChatLock.Telegram savedTelegram;
    private ChatLock.Prompt savedPrompt;
    private HiddenChatsForTests.Fake hidden;
    private ActivityController<Activity> controller;
    private final ChatLock.Screens screens = new ChatLock.Screens();

    @Before public void setUp() {
        ChatLock.forget();
        HookStatus.clear();
        hidden = HiddenChatsForTests.use(new HiddenChatsForTests.Fake());
        hidden.users.put(0, USER);
        AppPasscodeForTests.use("2468");
        savedTelegram = ChatLock.telegram;
        savedPrompt = ChatLock.prompt;
        ChatLock.telegram = telegram;
        ChatLock.prompt = prompt;
        controller = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void tearDown() {
        controller.close();
        ChatLock.telegram = savedTelegram;
        ChatLock.prompt = savedPrompt;
        ChatLock.lockChats(USER, Collections.emptySet());
        ChatLock.forget();
        AppPasscodeForTests.restore();
        HiddenChatsForTests.restore();
        PatchFamilyForTests.resetCapabilities();
        PauseForTests.resume();
        Settings.CHAT_LOCK.resetToDefault();
        HookStatus.clear();
    }

    private Object chat(String key, long id) {
        Bundle arguments = new Bundle();
        if (key.equals("enc_id")) arguments.putInt(key, (int) id);
        else arguments.putLong(key, id);
        Object chat = new Object();
        telegram.screens.put(chat, arguments);
        return chat;
    }

    /** A screen opened with [arguments], which a test fills in. */
    private Object screen(Bundle arguments) {
        Object screen = new Object();
        telegram.screens.put(screen, arguments);
        return screen;
    }

    private static Bundle longs(Object... pairs) {
        Bundle arguments = new Bundle();
        for (int i = 0; i < pairs.length; i += 2) {
            Object value = pairs[i + 1];
            if (value instanceof Boolean) arguments.putBoolean((String) pairs[i], (Boolean) value);
            else arguments.putLong((String) pairs[i], ((Number) value).longValue());
        }
        return arguments;
    }

    private Activity resumed() {
        Activity activity = controller.get();
        screens.onActivityResumed(activity);
        return activity;
    }

    private static Set<Long> ids(Long... ids) {
        return new LinkedHashSet<>(Arrays.asList(ids));
    }

    @Test public void aLockedChatAsksFirstAndOnlyTheRightAnswerShowsIt() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = chat("user_id", 7);

        // Opened from a notification, before Telegram's screen is back in front: closed, and asked once it is.
        assertFalse(ChatLock.opens(locked));
        assertTrue("nothing to ask over yet", prompt.biometric.isEmpty());
        resumed();
        assertEquals("asked once Telegram is in front, with the passcode", Collections.singletonList(false), prompt.biometric);

        // Cancel, or a wrong passcode that's given up on: the chat stays closed, and the next try asks again.
        prompt.ended.run();
        assertTrue(telegram.shown.isEmpty());
        assertFalse(ChatLock.opens(locked));
        assertEquals(2, prompt.biometric.size());

        // The right answer shows that same chat screen, and Telegram creating it again lets it through.
        prompt.right();
        assertEquals(Collections.singletonList(locked), telegram.shown);
        assertTrue(ChatLock.opens(locked));
        // A chat that isn't locked never asks.
        assertTrue(ChatLock.opens(chat("user_id", 8)));
        assertEquals(2, prompt.biometric.size());
    }

    @Test public void offPausedOrWithoutAPasscodeEveryChatOpensAsStock() {
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = chat("user_id", 7);
        resumed();
        assertTrue("off", ChatLock.opens(locked));

        Settings.CHAT_LOCK.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertTrue("paused", ChatLock.opens(locked));
        PauseForTests.resume();

        AppPasscodeForTests.use("");
        assertTrue("no Telegram passcode to ask for", ChatLock.opens(locked));
        assertTrue(prompt.biometric.isEmpty());

        AppPasscodeForTests.use("2468");
        assertFalse(ChatLock.opens(locked));
    }

    /**
     * A locked chat's profile and shared media ask the same question as the chat, and one unlock opens
     * all three until Telegram goes to the background. A profile counts every chat it shows: the person
     * or group, a secret chat with them, and Saved Messages for a saved chat's profile.
     */
    @Test public void aLockedChatsProfileAndMediaAskTheSameQuestionAndShareItsUnlock() {
        Settings.CHAT_LOCK.save(true);
        long secret = 0x4000000000000003L;
        assertTrue(ChatLock.lockChats(USER, ids(7L, -55L, secret)));
        resumed();

        Object profile = screen(longs("user_id", 7));
        assertFalse(ChatLock.profileOpens(profile));
        assertEquals(1, prompt.biometric.size());
        prompt.right();
        assertEquals("the right answer shows that same profile", Collections.singletonList(profile), telegram.shown);
        assertTrue(ChatLock.profileOpens(profile));
        assertTrue("the chat's media shares the unlock", ChatLock.mediaOpens(screen(longs("dialog_id", 7))));
        assertTrue("and so does the chat", ChatLock.opens(chat("user_id", 7)));
        assertEquals(1, prompt.biometric.size());

        Object group = screen(longs("chat_id", 55));
        assertFalse("a locked group's profile", ChatLock.profileOpens(group));
        prompt.ended.run();
        assertFalse("a locked group's media", ChatLock.mediaOpens(screen(longs("dialog_id", -55))));
        prompt.ended.run();
        assertFalse("a secret chat's profile", ChatLock.profileOpens(screen(longs("user_id", 9, "dialog_id", secret))));
        prompt.ended.run();
        assertEquals(4, prompt.biometric.size());
        assertTrue("someone whose chat isn't locked", ChatLock.profileOpens(screen(longs("user_id", 9))));
        assertTrue(ChatLock.mediaOpens(screen(longs("dialog_id", 9))));

        // Saved Messages locked: a saved chat's profile shows what's in it, and your own profile tab isn't a screen to stop.
        assertTrue(ChatLock.lockChats(USER, ids(7L, USER)));
        assertFalse(ChatLock.profileOpens(screen(longs("user_id", 9, "saved", true))));
        prompt.ended.run();
        assertTrue(ChatLock.profileOpens(screen(longs("user_id", USER, "my_profile", true, "hasMainTabs", true))));
        assertEquals(5, prompt.biometric.size());

        // Leaving Telegram closes the unlocked profile and asks again next time.
        ChatLock.wentBack();
        assertTrue(telegram.closed.contains(profile));
        assertFalse(ChatLock.profileOpens(profile));
    }

    /**
     * A locked forum's topic list asks like its chat. The chat list opens a forum in a side panel and
     * doesn't heed a no, so a locked forum opens full screen instead, where leaving Telegram can close it.
     */
    @Test public void aLockedForumsTopicsAskAndTheSidePanelOpensThemFullScreen() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(-55L)));
        resumed();

        Object topics = screen(longs("chat_id", 55));
        assertFalse(ChatLock.topicsOpens(topics));
        prompt.right();
        assertEquals(Collections.singletonList(topics), telegram.shown);
        assertTrue(ChatLock.topicsOpens(topics));

        // Unlocked, the side panel still says no and the forum opens full screen right after.
        Object panel = screen(longs("chat_id", 55));
        telegram.sliding.add(panel);
        assertFalse(ChatLock.topicsOpens(panel));
        ShadowLooper.idleMainLooper();
        Object full = telegram.fresh.get(panel);
        assertEquals(Arrays.asList(topics, full), telegram.shown);
        assertTrue(ChatLock.topicsOpens(full));
        assertEquals(1, prompt.biometric.size());

        // Locked again, the side panel asks, and the right answer opens it full screen too.
        ChatLock.wentBack();
        assertTrue(telegram.closed.containsAll(Arrays.asList(topics, full)));
        Object again = screen(longs("chat_id", 55));
        telegram.sliding.add(again);
        assertFalse(ChatLock.topicsOpens(again));
        prompt.right();
        assertEquals(telegram.fresh.get(again), telegram.shown.get(telegram.shown.size() - 1));

        Object open = screen(longs("chat_id", 56));
        telegram.sliding.add(open);
        assertTrue("a forum that isn't locked stays in the side panel", ChatLock.topicsOpens(open));
        assertEquals(2, prompt.biometric.size());
    }

    /**
     * The marker file and crash-loop safe mode pause HushTelegram without anyone giving the passcode,
     * so locked chats still ask through them. Pausing from the switch took the passcode already.
     */
    @Test public void aPauseNobodyGaveThePasscodeForKeepsLockedChatsClosed() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = chat("user_id", 7);
        resumed();
        for (HushTelegramPause.Reason why : new HushTelegramPause.Reason[] {
                HushTelegramPause.Reason.MARKER_FILE, HushTelegramPause.Reason.CRASH_LOOP}) {
            PauseForTests.pause(why);
            assertFalse(why + ": the chat still asks", ChatLock.opens(locked));
            prompt.ended.run();
        }
        assertEquals("asked each time", 2, prompt.biometric.size());

        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertTrue("the switch's pause took the passcode", ChatLock.opens(locked));
        PauseForTests.pause(HushTelegramPause.Reason.MARKER_FILE);
        AppPasscodeForTests.use("");
        assertTrue("no Telegram passcode, nothing to hold it to", ChatLock.opens(locked));
        assertEquals(2, prompt.biometric.size());
    }

    /**
     * When the question itself is what crashed, or a start that held the lock through a pause crashed
     * young, a locked chat stays closed without asking, so the lock can't keep a crash loop going.
     */
    @Test public void aQuestionThatCrashedIsntAskedAgainAndTheChatStaysClosed() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = chat("user_id", 7);
        resumed();
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        PauseForTests.crashedIn("PasscodePrompt");
        assertFalse(ChatLock.opens(locked));
        assertTrue("nothing asked", prompt.biometric.isEmpty());
        ShadowLooper.idleMainLooper();
        assertEquals("Locked with your Telegram passcode.", String.valueOf(ShadowToast.getTextOfLatestToast()));

        PauseForTests.resume();
        PauseForTests.pause(HushTelegramPause.Reason.MARKER_FILE);
        PauseForTests.locksCrashed();
        assertFalse(ChatLock.opens(locked));
        assertTrue(prompt.biometric.isEmpty());

        // A crash somewhere else still lets it ask.
        PauseForTests.resume();
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        PauseForTests.crashedIn("Ads");
        assertFalse(ChatLock.opens(locked));
        assertEquals(1, prompt.biometric.size());
    }

    /**
     * Passcode for hidden chats and the hidden accounts' lock guard turning their hiding off, so the
     * same two pauses leave hidden chats and accounts hidden, unless their own code is what crashed.
     */
    @Test public void hiddenChatsAndAccountsStayHiddenThroughTheSamePauses() {
        Settings.HIDDEN_CHATS.save(true);
        Settings.HIDDEN_CHATS_PASSCODE.save(true);
        Settings.HIDE_ACCOUNTS.save(true);
        Settings.HIDDEN_ACCOUNTS_LOCK.save(true);
        try {
            for (HushTelegramPause.Reason why : new HushTelegramPause.Reason[] {
                    HushTelegramPause.Reason.MARKER_FILE, HushTelegramPause.Reason.CRASH_LOOP}) {
                PauseForTests.pause(why);
                assertTrue(why + ": chats", Settings.HIDDEN_CHATS.get());
                assertTrue(why + ": accounts", Settings.HIDE_ACCOUNTS.get());
            }
            PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
            assertFalse(Settings.HIDDEN_CHATS.get());
            assertFalse(Settings.HIDE_ACCOUNTS.get());

            // Their own code on the last crash: they can't hide without running, so the pause takes them out.
            PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
            PauseForTests.crashedIn("HiddenChats");
            assertFalse(Settings.HIDDEN_CHATS.get());
            assertTrue(Settings.HIDE_ACCOUNTS.get());
            // A young crash anywhere else, one the shell can cause with am crash, leaves them hidden.
            PauseForTests.resume();
            PauseForTests.pause(HushTelegramPause.Reason.MARKER_FILE);
            PauseForTests.locksCrashed();
            assertTrue(Settings.HIDDEN_CHATS.get());
            assertTrue(Settings.HIDE_ACCOUNTS.get());

            // Nothing guards them without their passcode switch, or without a Telegram passcode.
            PauseForTests.resume();
            PauseForTests.pause(HushTelegramPause.Reason.MARKER_FILE);
            Settings.HIDDEN_CHATS_PASSCODE.save(false);
            assertFalse(Settings.HIDDEN_CHATS.get());
            assertTrue(Settings.HIDE_ACCOUNTS.get());
            AppPasscodeForTests.use("");
            assertFalse(Settings.HIDE_ACCOUNTS.get());
        } finally {
            Settings.HIDDEN_CHATS.resetToDefault();
            Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
            Settings.HIDE_ACCOUNTS.resetToDefault();
            Settings.HIDDEN_ACCOUNTS_LOCK.resetToDefault();
        }
    }

    @Test public void leavingTelegramLocksAgainAndClosesTheLockedChatsStillOpen() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = chat("user_id", 7);
        Activity activity = resumed();
        screens.onActivityStarted(activity);
        assertFalse(ChatLock.opens(locked));
        prompt.right();
        assertTrue(ChatLock.opens(locked));
        assertTrue(telegram.closed.isEmpty());

        screens.onActivityPaused(activity);
        screens.onActivityStopped(activity);
        assertEquals("the open locked chat goes", Collections.singletonList(locked), telegram.closed);
        assertFalse("and the unlock is forgotten", ChatLock.opens(locked));
    }

    /** A message search found in [dialog]. */
    private Object message(long dialog) {
        Object message = new Object();
        telegram.found.put(message, dialog);
        return message;
    }

    /**
     * Search's lists of messages found in every chat leave a locked chat's out, and take them once the
     * chat is unlocked, until Telegram goes to the background.
     */
    @Test public void searchLeavesALockedChatsMessagesOutUntilItsUnlocked() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = message(7);
        Object other = message(8);
        ArrayList<Object> results = new ArrayList<>();
        assertFalse(ChatLock.keepFound(results, locked));
        assertTrue(ChatLock.keepFound(results, other));
        assertEquals(Collections.singletonList(other), results);

        Activity activity = resumed();
        screens.onActivityStarted(activity);
        assertFalse(ChatLock.opens(chat("user_id", 7)));
        prompt.right();
        assertTrue("unlocked", ChatLock.keepFound(results, locked));
        assertEquals(Arrays.asList(other, locked), results);

        screens.onActivityPaused(activity);
        screens.onActivityStopped(activity);
        ArrayList<Object> later = new ArrayList<>();
        assertFalse("locked again", ChatLock.keepFound(later, locked));
        assertTrue(later.isEmpty());
    }

    /**
     * The attach menu's music search lists entries holding a message, and the music player puts each
     * track of a search playlist's next page at a place: both leave a locked chat's out the same way.
     */
    @Test public void musicEntriesAndThePlayersNextPageLeaveALockedChatsTracksOut() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object lockedEntry = new Object();
        Object otherEntry = new Object();
        telegram.entries.put(lockedEntry, message(7));
        telegram.entries.put(otherEntry, message(8));
        ArrayList<Object> entries = new ArrayList<>();
        assertFalse(ChatLock.keepFoundEntry(entries, lockedEntry));
        assertTrue(ChatLock.keepFoundEntry(entries, otherEntry));
        // An entry whose message can't be read goes in.
        Object unread = new Object();
        assertTrue(ChatLock.keepFoundEntry(entries, unread));
        assertEquals(Arrays.asList(otherEntry, unread), entries);

        Object first = message(8);
        ArrayList<Object> playlist = new ArrayList<>(Collections.singletonList(first));
        Object locked = message(7);
        Object other = message(9);
        ChatLock.keepFoundAt(playlist, 0, locked);
        ChatLock.keepFoundAt(playlist, 0, other);
        assertEquals(Arrays.asList(other, first), playlist);

        Activity activity = resumed();
        screens.onActivityStarted(activity);
        assertFalse(ChatLock.opens(chat("user_id", 7)));
        prompt.right();
        ChatLock.keepFoundAt(playlist, 0, locked);
        assertTrue("unlocked", ChatLock.keepFoundEntry(entries, lockedEntry));
        assertEquals(Arrays.asList(locked, other, first), playlist);
        assertEquals(Arrays.asList(otherEntry, unread, lockedEntry), entries);
    }

    /**
     * The media tabs end their list by the server's count, which a list the lock left messages out of
     * never reaches: a page that added nothing ends it while the lock is on, and stock counts go on.
     */
    @Test public void aSearchPageThatAddsNothingEndsTheListWhileTheLockIsOn() {
        Object page = new Object();
        telegram.counts.put(page, 40);
        ArrayList<Object> added = new ArrayList<>();
        assertEquals("off", 40, ChatLock.foundCount(page, added));

        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        assertEquals("nothing added", 0, ChatLock.foundCount(page, added));
        added.add(message(8));
        assertEquals("one added", 40, ChatLock.foundCount(page, added));
        assertEquals("no list to read", 40, ChatLock.foundCount(page, null));

        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals("paused", 40, ChatLock.foundCount(page, new ArrayList<>()));
        PauseForTests.resume();
        AppPasscodeForTests.use("");
        assertEquals("no Telegram passcode", 40, ChatLock.foundCount(page, new ArrayList<>()));
    }

    @Test public void aPageOfOnlyLockedChatsAsksForTheNextPageRightAway() {
        List<Object> heard = new ArrayList<>();
        Callback callback = (response, error) -> heard.add(response);
        FakeRequest request = new FakeRequest(20);
        assertTrue("off", ChatLock.foundSend("connections", request, callback, 11) == callback);

        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        assertTrue("not a paged search", ChatLock.foundSend("connections", new Object(), callback, 11) == callback);
        Callback pages = (Callback) ChatLock.foundSend("connections", request, callback, 11);
        assertFalse(pages == callback);

        pages.run(new FakePage(5, 100, chats(7L, 20)), null);
        assertTrue("an all locked page never reaches the list", heard.isEmpty());
        assertEquals(1, telegram.resent.size());
        ChatLock.Offsets next = telegram.resent.get(0);
        assertEquals("after the page's last message", 81, next.id);
        assertEquals(5, next.rate);
        assertEquals("peer 7", next.peer);

        FakePage mixed = new FakePage(6, 80, 7L, 8L);
        pages.run(mixed, null);
        assertEquals(Collections.singletonList(mixed), heard);
        assertEquals("the list reads the offsets it asked with", 0, request.offsets.id);

        // A short page of locked chats only is the server's last: the list gets it as it is.
        heard.clear();
        Callback last = (Callback) ChatLock.foundSend("connections", new FakeRequest(20), callback, 12);
        FakePage end = new FakePage(0, 40, 7L, 7L);
        last.run(end, null);
        assertEquals(Collections.singletonList(end), heard);
        assertEquals(1, telegram.resent.size());

        // A search the app cancels while the lock goes past a page never hears back.
        Callback cancelled = (Callback) ChatLock.foundSend("connections", new FakeRequest(20), callback, 13);
        cancelled.run(new FakePage(5, 100, chats(7L, 20)), null);
        ChatLock.foundCancel(13);
        cancelled.run(mixed, null);
        assertEquals(1, heard.size());
    }

    @Test public void aSearchGoesPastFiveLockedPagesThenEndsTheList() {
        List<Object> heard = new ArrayList<>();
        Callback callback = (response, error) -> heard.add(response);
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Callback pages = (Callback) ChatLock.foundSend("connections", new FakeRequest(20), callback, 21);
        for (int page = 0; page < ChatLock.SKIPPED_PAGES; page++) pages.run(new FakePage(5, 100 - 20 * page, chats(7L, 20)), null);
        assertTrue(heard.isEmpty());
        assertEquals(ChatLock.SKIPPED_PAGES, telegram.resent.size());
        FakePage sixth = new FakePage(5, 0, chats(7L, 20));
        pages.run(sixth, null);
        assertEquals("the sixth reaches the list empty, which ends it", Collections.singletonList(sixth), heard);
        assertTrue(sixth.messages.isEmpty());

        // The music player's playlist ends on a page with nothing to add, as the media tabs do.
        assertEquals("only locked tracks", 3, ChatLock.foundTotal(new FakePage(0, 9, 7L), 0, 3, 40));
        assertEquals("empty", 3, ChatLock.foundTotal(new FakePage(0, 9), 0, 3, 40));
        assertEquals("a track to add", 40, ChatLock.foundTotal(new FakePage(0, 9, 7L, 8L), 0, 3, 40));
        Settings.CHAT_LOCK.save(false);
        assertEquals("off", 40, ChatLock.foundTotal(new FakePage(0, 9, 7L), 0, 3, 40));
    }

    @Test public void aSearchsCountsLeaveOutWhatTheLockLeftOut() {
        List<Object> heard = new ArrayList<>();
        Callback callback = (response, error) -> heard.add(response);
        FakePage stock = new FakePage(5, 100, 7L, 8L, 7L);
        telegram.counts.put(stock, 10);
        Callback off = (Callback) ChatLock.foundSend("connections", new FakeRequest(3), callback, 31);
        off.run(stock, null);
        assertEquals("off", 10, telegram.pageCount(stock));

        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        // The first page has two locked chats' messages; the count the list reads leaves them out.
        Callback pages = (Callback) ChatLock.foundSend("connections", new FakeRequest(3), callback, 32);
        FakePage first = new FakePage(5, 100, 7L, 8L, 7L);
        telegram.counts.put(first, 10);
        pages.run(first, null);
        assertEquals(8, telegram.pageCount(first));
        assertEquals("the list still gets every message to leave out itself", 3, first.messages.size());

        // The next page of the same search leaves out those two and its own one.
        FakeRequest next = new FakeRequest(3);
        next.offsets = new ChatLock.Offsets(99, 5, "peer 8");
        pages = (Callback) ChatLock.foundSend("connections", next, callback, 33);
        FakePage second = new FakePage(6, 98, 8L, 7L, 8L);
        telegram.counts.put(second, 10);
        pages.run(second, null);
        assertEquals(7, telegram.pageCount(second));

        // A page the lock went past counts too.
        FakeRequest third = new FakeRequest(3);
        third.offsets = new ChatLock.Offsets(96, 6, "peer 8");
        pages = (Callback) ChatLock.foundSend("connections", third, callback, 34);
        pages.run(new FakePage(7, 95, 7L, 7L, 7L), null);
        FakePage fourth = new FakePage(0, 92, 8L);
        telegram.counts.put(fourth, 10);
        pages.run(fourth, null);
        assertEquals(4, telegram.pageCount(fourth));

        // Another search starts from nothing.
        FakeRequest other = new FakeRequest(3);
        other.query = "dogs";
        other.offsets = new ChatLock.Offsets(50, 0, "peer 8");
        pages = (Callback) ChatLock.foundSend("connections", other, callback, 35);
        FakePage dogs = new FakePage(0, 49, 8L, 7L);
        telegram.counts.put(dogs, 6);
        pages.run(dogs, null);
        assertEquals(5, telegram.pageCount(dogs));
        pages = (Callback) ChatLock.foundSend("connections", new FakeRequest(3), callback, 36);
        FakePage again = new FakePage(5, 100, 8L, 8L, 7L);
        telegram.counts.put(again, 10);
        pages.run(again, null);
        assertEquals("asked from the start again", 9, telegram.pageCount(again));

        // A page with every result and no count loses its locked chats' messages, since lists count it by size.
        pages = (Callback) ChatLock.foundSend("connections", new FakeRequest(3), callback, 37);
        FakePage whole = new FakePage(0, 20, 7L, 8L);
        whole.whole = true;
        pages.run(whole, null);
        assertEquals(1, whole.messages.size());
        assertEquals("every page reached its list", 7, heard.size());

        // A chat's hashtag search counts by the larger of the count and the page's size.
        assertEquals(7, ChatLock.foundMax(7, 21));
        assertEquals("a page with every result counts by its size", 3, ChatLock.foundMax(0, 3));
        Settings.CHAT_LOCK.save(false);
        assertEquals("off", 21, ChatLock.foundMax(7, 21));
    }

    @Test public void offPausedOrWithoutAPasscodeSearchFindsEveryChatAsStock() {
        assertTrue(ChatLock.lockChats(USER, ids(7L)));
        Object locked = message(7);
        ArrayList<Object> results = new ArrayList<>();
        assertTrue("off", ChatLock.keepFound(results, locked));

        Settings.CHAT_LOCK.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertTrue("paused", ChatLock.keepFound(results, locked));
        PauseForTests.resume();

        AppPasscodeForTests.use("");
        assertTrue("no Telegram passcode", ChatLock.keepFound(results, locked));
        AppPasscodeForTests.use("2468");
        assertFalse(ChatLock.keepFound(results, locked));
        // A message whose chat can't be read goes in.
        assertTrue(ChatLock.keepFound(results, new Object()));
        assertEquals(4, results.size());
    }

    @Test public void theFingerprintGoesFirstOnlyWhenTelegramUnlocksWithIt() {
        Settings.CHAT_LOCK.save(true);
        assertTrue(ChatLock.lockChats(USER, ids(-42L)));
        telegram.fingerprint = true;
        resumed();
        assertFalse(ChatLock.opens(chat("chat_id", 42)));
        assertEquals(Collections.singletonList(true), prompt.biometric);
    }

    @Test public void aListThatCantBeReadAsksRatherThanOpens() {
        Settings.CHAT_LOCK.save(true);
        java.util.function.Function<android.content.Context, android.content.SharedPreferences> saved = ChatLock.store;
        ChatLock.store = context -> {
            throw new IllegalStateException("storage gone");
        };
        try {
            resumed();
            assertFalse(ChatLock.opens(chat("user_id", 9)));
            assertEquals(1, prompt.biometric.size());
        } finally {
            ChatLock.store = saved;
        }
    }

    @Test public void theDialogIsTheOneTheChatScreenOpens() {
        Bundle group = new Bundle();
        group.putLong("chat_id", 5);
        assertEquals(-5, ChatLock.dialogOf(group));
        Bundle user = new Bundle();
        user.putLong("user_id", 7);
        assertEquals(7, ChatLock.dialogOf(user));
        Bundle secret = new Bundle();
        secret.putInt("enc_id", 3);
        // DialogObject.makeEncryptedDialogId(3).
        assertEquals(0x4000000000000003L, ChatLock.dialogOf(secret));
        assertEquals(0, ChatLock.dialogOf(new Bundle()));
        assertEquals(0, ChatLock.dialogOf(null));
    }

    @Test public void theLongPressItemsLockAtOnceAndUnlockOnlyAfterTheQuestion() throws Exception {
        PatchFamilyForTests.installed(PatchFamily.Capability.CHAT_LOCK);
        Object list = new Object();
        HiddenChats.menuItem(list, new Object());
        View lock = hidden.items.get(ChatLock.LOCK_ID);
        View unlock = hidden.items.get(ChatLock.UNLOCK_ID);
        assertEquals("off, neither shows", View.GONE, lock.getVisibility());
        assertEquals(View.GONE, unlock.getVisibility());

        Settings.CHAT_LOCK.save(true);
        hidden.picked.add(7L);
        HiddenChats.menuShown(list);
        assertEquals(View.VISIBLE, lock.getVisibility());
        assertEquals(View.GONE, unlock.getVisibility());

        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), ChatLock.LOCK_ID));
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(ids(7L), ChatLock.lockedChats(USER));
        assertEquals("Locked with your Telegram passcode.", String.valueOf(ShadowToast.getTextOfLatestToast()));
        HiddenChats.menuShown(list);
        assertEquals(View.GONE, lock.getVisibility());
        assertEquals("every picked chat is locked", View.VISIBLE, unlock.getVisibility());

        // Unlock asks the question a locked chat does, and a cancel changes nothing.
        resumed();
        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), ChatLock.UNLOCK_ID));
        assertEquals(1, prompt.biometric.size());
        prompt.ended.run();
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(ids(7L), ChatLock.lockedChats(USER));
        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), ChatLock.UNLOCK_ID));
        prompt.right();
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(Collections.emptySet(), ChatLock.lockedChats(USER));
        assertEquals("Unlocked.", String.valueOf(ShadowToast.getTextOfLatestToast()));
    }
}
