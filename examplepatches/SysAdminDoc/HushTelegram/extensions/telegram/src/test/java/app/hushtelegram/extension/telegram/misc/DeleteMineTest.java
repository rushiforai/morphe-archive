/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;

import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

/** Delete my messages here: only this account's own messages in the group it was asked in, never without a yes, and an end at the first flood wait. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {DeleteMineTest.Menu.class, DeleteMineTest.Screens.class})
public class DeleteMineTest {
    private static final int ACCOUNT = 2;
    private static final long SELF = 777L, OTHER = 42L, GROUP = -100123L, ELSEWHERE = -55L;
    private static final int NOW = 1_800_000_000, DAY = 86_400;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Server server = new Server();

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.inBuild(PatchFamily.MY_MESSAGES);
        PatchFamilyForTests.installed(PatchFamily.Capability.DELETE_MINE);
        DeleteMine.telegram = server;
        BulkJob.pauseMs = 0;
    }

    @After public void restore() {
        if (BulkJob.current() != null) BulkJob.current().stop();
        until("the job ends", () -> BulkJob.current() == null);
        BulkJob.pauseMs = 1_000L;
        ServerCall.answerMs = 30_000L;
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        Settings.DELETE_MY_MESSAGES.resetToDefault();
        DeleteMine.resetForTests();
        MyMessages.resetForTests();
        HookStatus.clear();
        ShadowToast.reset();
        ShadowAlertDialog.reset();
    }

    /** Runs what's waiting for the main thread until [done] says so. The jobs have threads of their own. */
    private static void until(String what, BooleanSupplier done) {
        long end = System.nanoTime() + 20_000_000_000L;
        while (true) {
            ShadowLooper.idleMainLooper();
            if (done.getAsBoolean()) return;
            if (System.nanoTime() > end) throw new AssertionError(what + " never happened");
            Thread.yield();
        }
    }

    private static Chat chat(long dialog) {
        Chat chat = new Chat();
        chat.dialog = dialog;
        chat.activity = Robolectric.buildActivity(Activity.class).setup().get();
        return chat;
    }

    private static AlertDialog dialog() {
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static String text(AlertDialog dialog) {
        return String.valueOf(shadowOf(dialog).getMessage());
    }

    /** Picks the item, and waits for the question. */
    private AlertDialog choose(Chat chat) {
        assertTrue("the item is ours, so Telegram never gets its number", MyMessages.headerClick(chat, DeleteMine.ITEM));
        until("an answer to the count", () -> dialog() != null || ShadowToast.getLatestToast() != null);
        return dialog();
    }

    /** Says yes, and waits for the job to end. */
    private AlertDialog agree(AlertDialog question) {
        question.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        until("the job ends", () -> BulkJob.current() == null);
        ShadowLooper.idleMainLooper();
        return dialog();
    }

    @Test public void offByDefaultAddsNothing() {
        assertFalse(Settings.DELETE_MY_MESSAGES.get());
        Chat group = chat(GROUP);
        MyMessages.headerMenu(group);
        assertTrue(group.items.isEmpty());
        assertTrue("its number stays ours", MyMessages.headerClick(group, DeleteMine.ITEM));
        ShadowLooper.idleMainLooper();
        assertNull(dialog());
        assertTrue(server.asked.isEmpty());
    }

    @Test public void aGroupGetsTheItemOnceAndNothingElseDoes() {
        Settings.DELETE_MY_MESSAGES.save(true);
        assertFalse(Settings.MY_MESSAGES.get());
        Chat group = chat(GROUP);
        MyMessages.headerMenu(group);
        MyMessages.headerMenu(group);
        assertEquals(Collections.singletonList(DeleteMine.ITEM + " Delete my messages here"), group.items);

        Chat person = chat(OTHER);
        person.group = false;
        MyMessages.headerMenu(person);
        assertTrue("a private chat", person.items.isEmpty());
        server.kind = DeleteForThem.NONE;
        Chat channel = chat(GROUP);
        MyMessages.headerMenu(channel);
        assertTrue("a chat this has no place in", channel.items.isEmpty());
        MyMessages.headerMenu(null);
    }

    @Test public void itAsksFirstWithTheGroupAndTheCount() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(250);
        AlertDialog question = choose(chat(GROUP));
        assertEquals("Delete my messages here", String.valueOf(shadowOf(question).getTitle()));
        assertTrue(text(question), text(question).contains("Book club") && text(question).contains(": 250."));
        assertEquals("the count alone was asked for", Collections.singletonList("find 0 1"), server.asked);
        question.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        ShadowLooper.idleMainLooper();
        assertNull("saying no starts nothing", BulkJob.current());
        assertEquals(1, server.asked.size());
        assertTrue(server.deleted.isEmpty());
    }

    @Test public void onlyYourOwnMessagesInThatGroupAreEverNamed() {
        Settings.DELETE_MY_MESSAGES.save(true);
        TreeSet<Integer> own = server.mine(250);
        // A server that hands back more than it was asked for: other people, another chat, lines about the group, no number.
        server.add(new DeleteMine.Message(5_001, OTHER, GROUP, NOW, false));
        server.add(new DeleteMine.Message(5_002, SELF, ELSEWHERE, NOW, false));
        server.add(new DeleteMine.Message(5_003, SELF, GROUP, NOW, true));
        server.add(new DeleteMine.Message(5_004, GROUP, GROUP, NOW, false));
        server.add(new DeleteMine.Message(5_005, 0, GROUP, NOW, false));
        server.add(new DeleteMine.Message(-7, SELF, GROUP, NOW, false));
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals("every own message, and no other", own, new TreeSet<>(server.deleted));
        assertEquals("each one once", own.size(), server.deleted.size());
        assertEquals(Collections.singleton(GROUP + " " + ACCOUNT), server.places);
        for (int size : server.sizes) assertTrue("at most a hundred at once: " + server.sizes, size > 0 && size <= 100);
        assertTrue(text(end), text(end).startsWith("Deleted 250 of 256."));
        assertEquals("nothing went out side by side", 1, server.most);
    }

    @Test public void whatCountsAsYours() {
        assertTrue(DeleteMine.mine(new DeleteMine.Message(1, SELF, GROUP, NOW, false), SELF, GROUP));
        assertFalse("nobody signed in", DeleteMine.mine(new DeleteMine.Message(1, 0, GROUP, NOW, false), 0, GROUP));
        assertFalse("a private chat", DeleteMine.mine(new DeleteMine.Message(1, SELF, OTHER, NOW, false), SELF, OTHER));
        assertFalse("another group", DeleteMine.mine(new DeleteMine.Message(1, SELF, ELSEWHERE, NOW, false), SELF, GROUP));
        assertFalse("somebody else", DeleteMine.mine(new DeleteMine.Message(1, OTHER, GROUP, NOW, false), SELF, GROUP));
        assertFalse("not sent yet", DeleteMine.mine(new DeleteMine.Message(-1, SELF, GROUP, NOW, false), SELF, GROUP));
    }

    @Test public void theFirstFloodWaitEndsItAndSaysHowFarItGot() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(250);
        server.refuseAt = 4;
        server.refusal = new ServerCall.Refused(420, "FLOOD_WAIT_30");
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals("Deleted 100 of 250.\n\nTelegram asked to wait. Try again later.", text(end));
        assertEquals("count, page, deletion, page, and nothing after the wait: " + server.asked, 4, server.asked.size() - 1);
        assertEquals(100, server.deleted.size());
    }

    @Test public void aRefusalEndsItToo() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(3);
        server.refuseAt = 2;
        server.refusal = new ServerCall.Refused(403, "MESSAGE_DELETE_FORBIDDEN");
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals("Deleted 0 of 3.\n\nTelegram refused, so it stopped there.", text(end));
        assertTrue(server.deleted.isEmpty());
    }

    @Test public void anotherAccountInItsPlaceStopsItBeforeTheNextRequest() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(250);
        server.after = () -> {
            if (server.deleted.size() == 100) server.self = OTHER;
        };
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals("Deleted 100 of 250.\n\nThe account changed, so it stopped there.", text(end));
        assertEquals(100, server.deleted.size());
    }

    @Test public void stopEndsItAfterTheRequestThatIsOut() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(250);
        server.after = () -> {
            if (server.deleted.size() == 100) BulkJob.current().stop();
        };
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals("Deleted 100 of 250.", text(end));
        assertEquals(100, server.deleted.size());
    }

    @Test public void aSecondPickShowsTheJobInsteadOfStartingAnother() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.mine(250);
        BulkJob.pauseMs = 60_000L;
        choose(chat(GROUP)).getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();
        BulkJob first = BulkJob.current();
        assertNotNull(first);
        until("the first page", () -> server.asked.size() == 2);
        assertEquals("Book club", String.valueOf(shadowOf(dialog()).getTitle()));
        MyMessages.headerClick(chat(GROUP), DeleteMine.ITEM);
        ShadowLooper.idleMainLooper();
        assertSame(first, BulkJob.current());
        assertEquals("no second count", 2, server.asked.size());
        dialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        until("Stop ends it within the pause", () -> BulkJob.current() == null);
        assertTrue(server.deleted.isEmpty());
        ShadowLooper.idleMainLooper();
        assertEquals("the window is gone, so a toast says it", "Deleted 0 of 250.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void messagesTooOldToDeleteForEveryoneStay() {
        Settings.DELETE_MY_MESSAGES.save(true);
        server.limit = 2 * DAY;
        server.add(new DeleteMine.Message(10, SELF, GROUP, NOW - DAY, false));
        server.add(new DeleteMine.Message(9, SELF, GROUP, NOW - 3 * DAY, false));
        AlertDialog end = agree(choose(chat(GROUP)));
        assertEquals(Collections.singletonList(10), server.deleted);
        assertEquals("Deleted 1 of 2.\n\nThe rest can't be deleted for everyone.", text(end));
    }

    @Test public void nothingSentOrNoAnswerSaysSo() {
        Settings.DELETE_MY_MESSAGES.save(true);
        assertNull(choose(chat(GROUP)));
        assertEquals("You have no messages here.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        server.refuseAt = 1;
        server.refusal = new ServerCall.Refused(420, "FLOOD_WAIT_3");
        assertNull(choose(chat(GROUP)));
        assertEquals("Telegram asked to wait. Try again later.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        server.refusal = new ServerCall.Refused(400, "CHANNEL_INVALID");
        assertNull(choose(chat(GROUP)));
        assertEquals("Couldn't count your messages. Try again.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        Chat person = chat(OTHER);
        assertNull(choose(person));
        assertEquals("a chat that isn't a group", "Couldn't count your messages. Try again.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void pausedOrNotInTheBuildLeavesTelegramAlone() {
        Settings.DELETE_MY_MESSAGES.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        Chat group = chat(GROUP);
        MyMessages.headerMenu(group);
        assertTrue(group.items.isEmpty());
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.inBuild(PatchFamily.MY_MESSAGES);
        PatchFamilyForTests.installed();
        MyMessages.headerMenu(group);
        assertTrue("a build this didn't fit", group.items.isEmpty());
    }

    // What goes to Telegram itself.

    /** Telegram's connection manager for one account. */
    public static final class Manager {
        final List<TLObject> sent = new ArrayList<>();
        final List<Integer> flags = new ArrayList<>();
        final List<Object> cancelled = new ArrayList<>();
        TLObject answer;
        boolean silent;

        public int sendRequest(TLObject request, RequestDelegate delegate, int flags) {
            sent.add(request);
            this.flags.add(flags);
            if (!silent) delegate.run(answer, answer == null ? new TLRPC.TL_error(420, "FLOOD_WAIT_9") : null);
            return 31;
        }

        public void cancelRequest(int token, boolean notifyServer) {
            cancelled.add(token);
        }
    }

    /** Telegram's message controller. */
    public static final class Controller {
        final Map<Long, TLRPC.InputPeer> peers = new LinkedHashMap<>();
        final List<String> removed = new ArrayList<>();

        public TLRPC.InputPeer getInputPeer(long dialog) { return peers.get(dialog); }

        public TLRPC.InputChannel getInputChannel(long id) {
            TLRPC.TL_inputChannel channel = new TLRPC.TL_inputChannel();
            channel.channel_id = id;
            return channel;
        }

        public void deleteMessages(ArrayList<Integer> ids, ArrayList<Long> randoms, TLRPC.EncryptedChat secret, long dialog, boolean everyone,
                int mode, boolean cacheOnly, long task, TLObject request, int topic) {
            removed.add(ids + " " + dialog + " everyone=" + everyone + " mode=" + mode + " cacheOnly=" + cacheOnly + " " + task + " " + randoms
                    + " " + secret + " " + request + " " + topic);
        }

        public void processNewChannelDifferenceParams(int pts, int count, long channel) {
            removed.add("pts " + pts + " " + count + " " + channel);
        }
    }

    private static DeleteMine.Bridge bridge(Manager manager, Controller controller) {
        return new DeleteMine.Bridge() {
            @Override Object controller(int account) {
                assertEquals(ACCOUNT, account);
                return controller;
            }

            @Override Object connections(int account) {
                assertEquals(ACCOUNT, account);
                return manager;
            }
        };
    }

    private static TLRPC.Message message(int id, long from, long channel, boolean notice) {
        TLRPC.Message message = new TLRPC.Message();
        message.id = id;
        message.date = NOW;
        message.from_id = new TLRPC.TL_peerUser();
        message.from_id.user_id = from;
        message.peer_id = new TLRPC.TL_peerChannel();
        message.peer_id.channel_id = channel;
        if (notice) message.action = new TLRPC.MessageAction();
        return message;
    }

    @Test public void theSearchNamesTheAccountItselfAndThatOneChat() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        TLRPC.TL_inputPeerChannel peer = new TLRPC.TL_inputPeerChannel();
        peer.channel_id = -GROUP;
        controller.peers.put(GROUP, peer);
        TLRPC.TL_messages_messagesSlice slice = new TLRPC.TL_messages_messagesSlice();
        slice.messages.add(message(9, SELF, -GROUP, false));
        slice.messages.add(message(8, OTHER, -GROUP, true));
        slice.count = 40;
        manager.answer = slice;
        DeleteMine.Page page = bridge(manager, controller).find(ACCOUNT, GROUP, 12, 100);
        TLRPC.TL_messages_search request = (TLRPC.TL_messages_search) manager.sent.get(0);
        assertSame(peer, request.peer);
        assertSame("the account itself, which can't be anyone else", TLRPC.TL_inputPeerSelf.class, request.from_id.getClass());
        assertEquals("the sender is in the request", 1, request.flags & 1);
        assertEquals("", request.q);
        assertSame(TLRPC.TL_inputMessagesFilterEmpty.class, request.filter.getClass());
        assertEquals(12, request.offset_id);
        assertEquals(100, request.limit);
        assertEquals("the server's flood waits come back instead of being waited out", Collections.singletonList(2), manager.flags);
        assertEquals(40, page.count);
        assertEquals(2, page.messages.size());
        DeleteMine.Message own = page.messages.get(0);
        assertEquals(9, own.id);
        assertEquals(SELF, own.from);
        assertEquals(GROUP, own.dialog);
        assertFalse(own.notice);
        assertTrue(page.messages.get(1).notice);

        // A chat Telegram names as another one is never searched.
        TLRPC.TL_inputPeerChannel wrong = new TLRPC.TL_inputPeerChannel();
        wrong.channel_id = 999;
        controller.peers.put(GROUP, wrong);
        assertThrows(IllegalStateException.class, () -> bridge(manager, controller).find(ACCOUNT, GROUP, 0, 1));
        assertEquals(1, manager.sent.size());
    }

    @Test public void aSupergroupsDeletionNamesItAndTelegramTakesThemOffThePhone() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        TLRPC.TL_messages_affectedMessages answer = new TLRPC.TL_messages_affectedMessages();
        answer.pts = 71;
        answer.pts_count = 2;
        manager.answer = answer;
        bridge(manager, controller).delete(ACCOUNT, GROUP, DeleteForThem.SUPERGROUP, new ArrayList<>(Arrays.asList(4, 3)));
        ShadowLooper.idleMainLooper();
        TLRPC.TL_channels_deleteMessages request = (TLRPC.TL_channels_deleteMessages) manager.sent.get(0);
        assertEquals(-GROUP, request.channel.channel_id);
        assertEquals(Arrays.asList(4, 3), request.id);
        assertEquals(1, manager.sent.size());
        assertEquals(Arrays.asList("[4, 3] " + GROUP + " everyone=true mode=0 cacheOnly=true 0 null null null 0", "pts 71 2 " + -GROUP), controller.removed);
    }

    @Test public void aBasicGroupsDeletionIsForEveryone() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        manager.answer = new TLRPC.TL_messages_affectedMessages();
        bridge(manager, controller).delete(ACCOUNT, ELSEWHERE, DeleteForThem.GROUP, new ArrayList<>(Collections.singletonList(4)));
        ShadowLooper.idleMainLooper();
        TLRPC.TL_messages_deleteMessages request = (TLRPC.TL_messages_deleteMessages) manager.sent.get(0);
        assertTrue(request.revoke);
        assertEquals(Collections.singletonList(4), request.id);
        assertEquals("Telegram catches up on the account's own count", 1, controller.removed.size());
    }

    @Test public void aDeletionThatWasRefusedLeavesThePhonesCopyAlone() {
        Manager manager = new Manager();
        Controller controller = new Controller();
        ServerCall.Refused refused = assertThrows(ServerCall.Refused.class, () -> bridge(manager, controller)
                .delete(ACCOUNT, GROUP, DeleteForThem.SUPERGROUP, new ArrayList<>(Collections.singletonList(4))));
        assertTrue(refused.asksToWait());
        ShadowLooper.idleMainLooper();
        assertTrue(controller.removed.isEmpty());
    }

    @Test public void aRequestNobodyAnsweredIsCalledOff() {
        Manager manager = new Manager();
        manager.silent = true;
        ServerCall.answerMs = 20;
        assertThrows(ServerCall.Silent.class, () -> bridge(manager, new Controller())
                .delete(ACCOUNT, GROUP, DeleteForThem.SUPERGROUP, new ArrayList<>(Collections.singletonList(4))));
        assertEquals(Collections.singletonList(31), manager.cancelled);
    }

    @Test public void theToastsFitTwoLinesInEveryLanguage() {
        for (String toast : new String[]{"Couldn't count your messages. Try again.", "Telegram asked to wait. Try again later.",
                "You have no messages here.", "Deleted %1$d of %2$d.", "The rest can't be deleted for everyone.",
                "Telegram refused, so it stopped there.", "Telegram didn't answer, so it stopped there.",
                "The account changed, so it stopped there.", "Something went wrong, so it stopped there.",
                "Nobody is blocked.", "Unblocked %1$d of %2$d.", "Telegram doesn't know the rest.", "Couldn't read the list."}) {
            assertFitsATwoLineToast("en", toast);
            for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
                String row = L10nTablesForTests.of(language).get(toast);
                assertNotNull(language + ": " + toast, row);
                assertFitsATwoLineToast(language, row);
            }
        }
    }

    /**
     * A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters.
     * Chinese breaks between letters, each about as wide as two Latin ones.
     */
    private static void assertFitsATwoLineToast(String language, String row) {
        String text = row.replace("%1$d", "12345").replace("%2$d", "12345");
        if (language.equals("zh-hans")) {
            int width = 0;
            for (int i = 0; i < text.length(); i++) width += text.charAt(i) >= 0x2E80 ? 2 : 1;
            assertTrue(language + ": " + text, width <= 56);
            return;
        }
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }

    /** Telegram's server and phone in one: it holds messages, hands them out newest first, and notes what's asked of it. */
    private static final class Server implements DeleteMine.Telegram {
        final List<DeleteMine.Message> held = Collections.synchronizedList(new ArrayList<>());
        final List<String> asked = Collections.synchronizedList(new ArrayList<>());
        final List<Integer> deleted = Collections.synchronizedList(new ArrayList<>());
        final List<Integer> sizes = Collections.synchronizedList(new ArrayList<>());
        final TreeSet<String> places = new TreeSet<>();
        volatile long self = SELF;
        volatile int kind = DeleteForThem.SUPERGROUP;
        volatile int limit = Integer.MAX_VALUE;
        /** The request that's refused, counting from the first after the last reset, and every one after it. */
        volatile int refuseAt;
        volatile ServerCall.Refused refusal;
        volatile Runnable after = () -> { };
        private int out;
        volatile int most;

        TreeSet<Integer> mine(int count) {
            TreeSet<Integer> ids = new TreeSet<>();
            for (int i = 1; i <= count; i++) {
                add(new DeleteMine.Message(i * 3, SELF, GROUP, NOW - i, false));
                ids.add(i * 3);
            }
            return ids;
        }

        void add(DeleteMine.Message message) {
            held.add(message);
            held.sort((a, b) -> b.id - a.id);
        }

        private void request(String what) throws ServerCall.Refused {
            synchronized (this) {
                out++;
                most = Math.max(most, out);
            }
            asked.add(what);
            Thread.yield();
            synchronized (this) {
                out--;
            }
            // The count comes before the job, and a job's own requests are numbered from one.
            if (refuseAt > 0 && asked.size() > refuseAt - (refuseAt == 1 ? 1 : 0)) throw refusal;
        }

        @Override public long self(int account) { return account == ACCOUNT ? self : 0; }

        @Override public int kind(int account, long dialog) { return dialog < 0 ? kind : DeleteForThem.NONE; }

        @Override public int limit(int account, int kind) { return limit; }

        @Override public int now(int account) { return NOW; }

        @Override public String title(int account, long dialog) { return "Book club"; }

        @Override public DeleteMine.Page find(int account, long dialog, int before, int limit) throws Exception {
            request("find " + before + " " + limit);
            DeleteMine.Page page = new DeleteMine.Page();
            page.count = held.size();
            for (DeleteMine.Message each : new ArrayList<>(held)) {
                if (page.messages.size() < limit && (before == 0 || each.id < before)) page.messages.add(each);
            }
            after.run();
            return page;
        }

        @Override public void delete(int account, long dialog, int kind, ArrayList<Integer> ids) throws Exception {
            request("delete " + ids.size());
            deleted.addAll(ids);
            sizes.add(ids.size());
            places.add(dialog + " " + account);
            held.removeIf(each -> ids.contains(each.id));
            after.run();
        }
    }

    /** A chat screen as the stubs see it. */
    static final class Chat {
        long dialog;
        boolean group = true;
        Activity activity;
        final List<String> items = new ArrayList<>();
    }

    @Implements(value = MyMessages.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static boolean hasHeader(Object chat) { return true; }
        @Implementation protected static boolean group(Object chat) { return ((Chat) chat).group; }
        @Implementation protected static long dialog(Object chat) { return ((Chat) chat).dialog; }
        @Implementation protected static Object chatOf(Object delegate) { return delegate; }
        @Implementation protected static Object addHeaderItem(Object chat, int id, int icon, String text) {
            ((Chat) chat).items.add(id + " " + text);
            return text;
        }
    }

    @Implements(value = DeleteMine.class, isInAndroidSdk = false)
    public static class Screens {
        @Implementation protected static int account(Object chat) { return ACCOUNT; }
        @Implementation protected static Activity activity(Object chat) { return ((Chat) chat).activity; }
    }
}
