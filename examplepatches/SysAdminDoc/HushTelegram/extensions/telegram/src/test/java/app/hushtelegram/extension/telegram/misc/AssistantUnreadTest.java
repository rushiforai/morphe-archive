/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Function;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

/** Ask assistant about a chat's unread part (#133): which chats have the item, which messages go, and what's asked of Telegram. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {AssistantUnreadTest.Menu.class, AssistantUnreadTest.Row.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class AssistantUnreadTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int ACCOUNT = 0;
    private static final long SELF = 1L, ANN = 2L, BOB = 3L, GROUP = -500L, SECRET = 0x4000000000000005L, FOLDER = 0x2000000000000001L;

    /** Only secret chats are told apart by a stub here, and the unpatched one says yes to all. */
    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static boolean secret(long dialog) { return dialog == SECRET; }
    }

    @Implements(value = Assistant.class, isInAndroidSdk = false)
    public static class Row {
        @Implementation protected static int icon() { return 0x7f010019; }
    }

    /** What one chat holds on the server, and what the phone knows about it. */
    private static final class Chat implements AssistantUnread.Telegram {
        final List<AssistantUnread.Line> messages = new ArrayList<>();
        final Set<Long> blocked = new HashSet<>();
        final List<String> asked = new ArrayList<>();
        AssistantUnread.Unread unread = new AssistantUnread.Unread(2, 10);
        boolean topics, restricted, surelyRestricted;
        Exception failure;

        AssistantUnread.Line add(int id, long sender, String name, String text) {
            AssistantUnread.Line line = new AssistantUnread.Line(id);
            line.sender = sender;
            line.name = name;
            line.text = text;
            line.mine = sender == SELF;
            line.open = true;
            messages.add(line);
            return line;
        }

        @Override public AssistantUnread.Unread unread(int account, long dialog) { return unread; }
        @Override public boolean topics(int account, long dialog) { return topics; }
        @Override public boolean restricted(int account, long dialog) { return restricted; }
        @Override public boolean blocked(int account, long user) { return blocked.contains(user); }
        @Override public boolean surelyRestricted(int account, long dialog) { return surelyRestricted; }

        @Override public List<AssistantUnread.Line> page(int account, long dialog, int before, int after) throws Exception {
            asked.add(before + " " + after);
            if (failure != null) throw failure;
            List<AssistantUnread.Line> page = new ArrayList<>(messages);
            page.removeIf(line -> before != 0 && line.id >= before || line.id <= after);
            page.sort((one, other) -> Integer.compare(other.id, one.id));
            return page.size() > AssistantUnread.PAGE ? page.subList(0, AssistantUnread.PAGE) : page;
        }
    }

    private final Object list = new Object();
    private HiddenChatsForTests.Fake chats;
    private Chat chat;
    private ActivityController<Activity> controller;
    private LocalServiceForTests service;
    private Executor work;

    @Before public void setUp() {
        work = Assistant.work;
        reset();
        PatchFamilyForTests.installed(PatchFamily.Capability.ASSISTANT, PatchFamily.Capability.ASSISTANT_UNREAD);
        Settings.MESSAGE_MENU_ASSISTANT_UNREAD.save(true);
        chats = HiddenChatsForTests.use(new HiddenChatsForTests.Fake());
        chat = new Chat();
        AssistantUnread.telegram = chat;
        controller = Robolectric.buildActivity(Activity.class).setup();
        new SettingsEntry.OpenWhenResumed().onActivityResumed(controller.get());
    }

    @After public void tearDown() throws Exception {
        if (service != null) service.close();
        AssistantTest.settle();
        if (controller != null) {
            new SettingsEntry.OpenWhenResumed().onActivityPaused(controller.get());
            controller.pause().stop().destroy();
        }
        HiddenChatsForTests.restore();
        reset();
    }

    private void reset() {
        Assistant.work = work;
        PauseForTests.resume();
        for (app.hushtelegram.extension.shared.settings.Setting<?> setting : new app.hushtelegram.extension.shared.settings.Setting<?>[]{
                Settings.MESSAGE_MENU_ASSISTANT, Settings.MESSAGE_MENU_ASSISTANT_UNREAD, Settings.HIDE_BLOCKED_IN_GROUPS, Settings.IGNORE_LIST,
                Settings.IGNORED_USERS, Settings.HIDE_BY_KEYWORD, Settings.MESSAGE_FILTERS_GROUPS}) setting.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        AssistantUnread.resetForTests();
        new File(RuntimeEnvironment.getApplication().getNoBackupFilesDir(), AssistantStore.FILE).delete();
        AssistantStore.forgetForTests();
        HookStatus.clear();
        ShadowToast.reset();
        ShadowDialog.reset();
    }

    private int visibility(Object... picked) {
        chats.picked.clear();
        chats.picked.addAll(Arrays.asList(picked));
        HiddenChats.menuShown(list);
        return chats.items.get(AssistantUnread.MENU_ID).getVisibility();
    }

    private AssistantUnread.Read read(long dialog) throws Exception {
        return AssistantUnread.read(ACCOUNT, dialog, chat.unread, new AssistantClient.Call());
    }

    private void serviceSaying(String words) throws Exception {
        service = new LocalServiceForTests((request, out) -> {
            out.write(LocalServiceForTests.streaming());
            out.write(LocalServiceForTests.piece(words));
            out.write(LocalServiceForTests.end());
        });
        assertTrue(AssistantStore.saveService(-1, new AssistantStore.Service("Home box", service.address(), "model-1", "sk-77")));
        Assistant.work = Runnable::run;
    }

    /** Taps the item with [dialog] selected, then [prompt] in the list. */
    private Dialog ask(long dialog, String prompt) throws Exception {
        chats.picked.clear();
        chats.picked.add(dialog);
        assertEquals("the selection closes", HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), AssistantUnread.MENU_ID));
        AssistantTest.settle();
        return AssistantTest.pick(prompt);
    }

    private String sent(int request) throws Exception {
        JSONArray messages = new JSONObject(service.seen.get(request).body).getJSONArray("messages");
        return messages.getJSONObject(messages.length() - 1).getString("content");
    }

    @Test public void theItemIsThereForOneUnreadChatThatMayBeSharedAndNoOther() {
        HiddenChats.menuItem(list, new Object());
        assertTrue(chats.menu.toString(), chats.menu.contains("48544808 Ask assistant"));
        assertEquals(View.VISIBLE, visibility(ANN));
        assertEquals("a group", View.VISIBLE, visibility(GROUP));
        assertEquals("two chats", View.GONE, visibility(ANN, GROUP));
        assertEquals("none", View.GONE, visibility());
        assertEquals("a secret chat", View.GONE, visibility(SECRET));
        assertEquals("a folder's row", View.GONE, visibility(FOLDER));

        chat.unread = new AssistantUnread.Unread(0, 10);
        assertEquals("nothing unread", View.GONE, visibility(ANN));
        chat.unread = null;
        assertEquals("not in the list", View.GONE, visibility(ANN));
        chat.unread = new AssistantUnread.Unread(2, 10);
        chat.topics = true;
        assertEquals("topics", View.GONE, visibility(GROUP));
        chat.topics = false;
        chat.restricted = true;
        assertEquals("no saving", View.GONE, visibility(GROUP));
        chat.restricted = false;
        assertEquals(View.VISIBLE, visibility(GROUP));

        Settings.MESSAGE_MENU_ASSISTANT_UNREAD.save(false);
        assertEquals("off", View.GONE, visibility(ANN));
        Settings.MESSAGE_MENU_ASSISTANT_UNREAD.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        assertEquals("paused", View.GONE, visibility(ANN));
        PauseForTests.resume();
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.installed(PatchFamily.Capability.ASSISTANT);
        assertEquals("a build without what it asks with", View.GONE, visibility(ANN));
        assertFalse(AssistantTest.report(), AssistantTest.report().contains("threw"));
        assertTrue("only looked at", chat.asked.isEmpty());
    }

    @Test public void itStartsOffAndDoesntNeedTheMessageMenusOwnItem() {
        assertFalse(Settings.MESSAGE_MENU_ASSISTANT_UNREAD.defaultValue);
        assertFalse(Settings.MESSAGE_MENU_ASSISTANT.get());
        assertTrue(AssistantUnread.on());
    }

    @Test public void withoutAServiceTheTapSaysWhereToAddOne() throws Exception {
        chats.picked.add(ANN);
        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), AssistantUnread.MENU_ID));
        AssistantTest.settle();
        assertEquals("Add an assistant service in settings first", ShadowToast.getTextOfLatestToast());
        assertNull(ShadowDialog.getLatestDialog());
        assertTrue(chat.asked.isEmpty());
    }

    @Test(timeout = 60_000) public void theFirstTimeItSaysWhoseNamesGoAndAsksTelegramNothingBeforeSend() throws Exception {
        serviceSaying("They'll meet at five.");
        // Agreed to one message at a time, which says nothing about a whole chat.
        AssistantStore.markTold(AssistantStore.service(), true);
        chat.add(9, ANN, "Ann Lee", "Already read");
        chat.add(12, ANN, "Ann Lee", " At five? ");
        chat.add(11, SELF, "", "When?");
        chat.add(13, BOB, "Bob", "Fine");
        Dialog sheet = ask(GROUP, "Summarize");
        String notice = AssistantTest.part(sheet, "text").getText().toString();
        assertTrue(notice, notice.contains("This chat's unread messages") && notice.contains("their senders' names") && notice.contains("127.0.0.1"));
        AssistantTest.assertActions(sheet, "send");
        assertTrue("nothing was asked for yet", chat.asked.isEmpty() && service.seen.isEmpty());

        AssistantTest.part(sheet, "send").performClick();
        AssistantTest.settle();
        assertEquals("oldest first, from the one after the last read", "Me: When?\n\nAnn Lee: At five?\n\nBob: Fine", sent(0));
        assertEquals("They'll meet at five.", AssistantTest.part(sheet, "text").getText().toString());
        AssistantTest.assertActions(sheet, "copy");
        assertFalse("all of it went", AssistantTest.shows(sheet, "status"));
        sheet.dismiss();

        ask(GROUP, "Explain");
        assertEquals("told once per address", 2, service.seen.size());
        assertTrue(AssistantTest.report(), AssistantTest.report().contains("assistant asked about unread"));
        assertFalse(AssistantTest.report(), AssistantTest.report().contains("Ann") || AssistantTest.report().contains("five"));
    }

    @Test(timeout = 60_000) public void aPartThatDoesntFitSaysHowManyWent() throws Exception {
        serviceSaying("A lot was said.");
        AssistantStore.markToldOfUnread(AssistantStore.service());
        chat.add(11, ANN, "", "a".repeat(30_000));
        chat.add(12, ANN, "", "b".repeat(30_000));
        chat.add(13, ANN, "", "c".repeat(20_000));
        Dialog sheet = ask(ANN, "Summarize");
        assertEquals("the newest that fit, whole", "b".repeat(30_000) + "\n\n" + "c".repeat(20_000), sent(0));
        assertTrue(AssistantTest.shows(sheet, "status"));
        assertEquals("Only the newest 2 unread messages fit.", AssistantTest.part(sheet, "status").getText().toString());
    }

    @Test(timeout = 60_000) public void whyThereIsNothingToSendIsSaidAndNothingGoes() throws Exception {
        serviceSaying("No.");
        AssistantStore.markToldOfUnread(AssistantStore.service());
        Object[][] cases = {
                {new ServerCall.Refused(420, "FLOOD_WAIT_9"), "Telegram asked to wait. Try again later."},
                {new ServerCall.Silent(), "Telegram didn't answer. Try again."},
                {new ServerCall.Refused(400, "CHANNEL_PRIVATE"), "Couldn't complete that action. Try again."},
                {null, "There's no text in that"},
        };
        for (Object[] each : cases) {
            chat.failure = (Exception) each[0];
            Dialog sheet = ask(ANN, "Summarize");
            assertEquals(each[1], AssistantTest.part(sheet, "status").getText().toString());
            AssistantTest.assertActions(sheet, "retry");
            sheet.dismiss();
        }
        chat.surelyRestricted = true;
        Dialog sheet = ask(ANN, "Summarize");
        assertEquals("the profile says so once it's loaded", "This chat doesn't allow saving", AssistantTest.part(sheet, "status").getText().toString());
        assertEquals("and its messages weren't asked for", cases.length, chat.asked.size());
        assertTrue(service.seen.isEmpty());
    }

    @Test(timeout = 60_000) public void anotherTryAtTheServiceDoesntAskTelegramAgain() throws Exception {
        boolean[] works = {false};
        service = new LocalServiceForTests((request, out) -> out.write(works[0]
                ? LocalServiceForTests.answer("200 OK", "application/json", "{\"choices\":[{\"message\":{\"content\":\"Now it works\"},\"finish_reason\":\"stop\"}]}")
                : LocalServiceForTests.answer("401 Unauthorized", "application/json", "{}")));
        assertTrue(AssistantStore.saveService(-1, new AssistantStore.Service("", service.address(), "m", "k")));
        Assistant.work = Runnable::run;
        AssistantStore.markToldOfUnread(AssistantStore.service());
        chat.add(12, ANN, "Ann", "Hello");
        Dialog sheet = ask(ANN, "Summarize");
        AssistantTest.assertActions(sheet, "retry");
        int asked = chat.asked.size();
        works[0] = true;
        AssistantTest.part(sheet, "retry").performClick();
        AssistantTest.settle();
        assertEquals("Now it works", AssistantTest.part(sheet, "text").getText().toString());
        assertEquals(asked, chat.asked.size());
        assertEquals(sent(0), sent(1));
    }

    @Test public void itGoesBackPageByPageToTheLastOneRead() throws Exception {
        for (int id = 5; id <= 260; id++) chat.add(id, ANN, "", "m" + id);
        chat.unread = new AssistantUnread.Unread(250, 10);
        AssistantUnread.Read read = read(ANN);
        assertEquals(250, read.count);
        assertFalse(read.cut);
        assertTrue(read.text, read.text.startsWith("m11\n\nm12\n\n") && read.text.endsWith("\n\nm260"));
        assertEquals(Arrays.asList("0 10", "161 10", "61 10", "11 10"), chat.asked);
    }

    @Test public void aServerThatRepeatsItselfDoesntDoubleAMessageOrGoOnForever() throws Exception {
        List<AssistantUnread.Line> same = Arrays.asList(chat.add(12, ANN, "", "two"), chat.add(11, ANN, "", "one"), chat.add(9, ANN, "", "read"));
        AssistantUnread.telegram = new ForwardingChat(chat) {
            @Override public List<AssistantUnread.Line> page(int account, long dialog, int before, int after) {
                return same;
            }
        };
        assertEquals("one\n\ntwo", read(ANN).text);
    }

    @Test public void aChatWithMoreThanItReadsEndsWithANote() throws Exception {
        int most = AssistantUnread.MAX_PAGES * AssistantUnread.PAGE;
        for (int id = 11; id < 11 + most + 1; id++) chat.add(id, ANN, "", "m");
        AssistantUnread.Read read = read(ANN);
        assertEquals(most, read.count);
        assertTrue(read.cut);
        chat.messages.remove(0);
        chat.asked.clear();
        assertFalse("exactly that many is all of it", read(ANN).cut);
    }

    /** A chat that was never opened has no last read message, so its count says how far back unread goes. */
    @Test public void aNeverOpenedChatStopsAtItsUnreadCount() throws Exception {
        chat.unread = new AssistantUnread.Unread(2, 0);
        chat.add(3, ANN, "Ann", "older");
        chat.add(4, ANN, "Ann", "first");
        chat.add(5, SELF, "", "mine");
        chat.add(6, ANN, "Ann", "second");
        AssistantUnread.Read read = read(ANN);
        assertEquals("Ann: first\n\nMe: mine\n\nAnn: second", read.text);
        assertFalse(read.cut);
    }

    @Test public void whatTheChatWontShowOrLetGoStaysOut() throws Exception {
        chat.add(11, ANN, "Ann", "timed or protected").open = false;
        chat.add(12, BOB, "Bob", "from someone blocked");
        chat.add(13, 7L, "Eve", "from someone ignored");
        chat.add(14, ANN, "Ann", "free crypto");
        chat.add(15, GROUP, "The group", "as the group");
        AssistantUnread.Line post = chat.add(16, GROUP, "The channel", "a post");
        post.post = true;
        chat.add(17, ANN, "Ann", "  ");
        chat.add(18, ANN, null, "no name");
        chat.blocked.add(BOB);
        assertEquals("the switches are off, so only the protected one stays",
                "Bob: from someone blocked\n\nEve: from someone ignored\n\nAnn: free crypto\n\nThe group: as the group\n\na post\n\nno name", read(GROUP).text);
        Settings.HIDE_BLOCKED_IN_GROUPS.save(true);
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save("7");
        Settings.HIDE_BY_KEYWORD.save(true);
        Settings.MESSAGE_FILTERS_GROUPS.save("free crypto");
        assertEquals("The group: as the group\n\na post\n\nno name", read(GROUP).text);
        assertEquals("a private chat hides none of them", 6, read(ANN).count);
    }

    @Test public void closingTheSheetStopsTheReading() {
        AssistantClient.Call call = new AssistantClient.Call();
        call.cancel();
        chat.add(12, ANN, "Ann", "Hello");
        AssistantClient.Failed failed = assertThrows(AssistantClient.Failed.class,
                () -> AssistantUnread.read(ACCOUNT, ANN, chat.unread, call));
        assertEquals(AssistantClient.Why.CANCELLED, failed.why);
        assertTrue(chat.asked.isEmpty());
    }

    // What goes to Telegram itself.

    private static class ForwardingChat implements AssistantUnread.Telegram {
        private final Chat chat;

        ForwardingChat(Chat chat) {
            this.chat = chat;
        }

        @Override public AssistantUnread.Unread unread(int account, long dialog) { return chat.unread(account, dialog); }
        @Override public boolean topics(int account, long dialog) { return chat.topics(account, dialog); }
        @Override public boolean restricted(int account, long dialog) { return chat.restricted(account, dialog); }
        @Override public boolean blocked(int account, long user) { return chat.blocked(account, user); }
        @Override public boolean surelyRestricted(int account, long dialog) { return chat.surelyRestricted(account, dialog); }
        @Override public List<AssistantUnread.Line> page(int account, long dialog, int before, int after) throws Exception {
            return chat.page(account, dialog, before, after);
        }
    }

    /** Telegram's connection manager for one account. */
    public static final class Manager {
        final List<TLObject> sent = new ArrayList<>();
        Function<TLObject, TLObject> answers = request -> null;

        public int sendRequest(TLObject request, RequestDelegate delegate, int flags) {
            sent.add(request);
            TLObject answer = answers.apply(request);
            delegate.run(answer, answer == null ? new TLRPC.TL_error(420, "FLOOD_WAIT_9") : null);
            return 31;
        }

        public void cancelRequest(int token, boolean notifyServer) { }
    }

    /** Telegram's own list of numbers it keeps the blocked people in. */
    public static final class Numbers {
        final List<Long> held = new ArrayList<>();
        public int indexOfKey(long key) { return held.indexOf(key); }
    }

    /** Telegram's message controller. */
    public static final class Controller {
        public final Numbers blockePeers = new Numbers();
        final Map<Long, TLRPC.InputPeer> peers = new HashMap<>();
        final Map<Long, TLRPC.User> users = new HashMap<>();
        final Map<Long, TLRPC.Chat> groups = new HashMap<>();
        final Map<Long, TLRPC.UserFull> profiles = new HashMap<>();

        public TLRPC.InputPeer getInputPeer(long dialog) { return peers.get(dialog); }
        public TLRPC.User getUser(Long id) { return users.get(id); }
        public TLRPC.Chat getChat(Long id) { return groups.get(id); }
        public TLRPC.UserFull getUserFull(long id) { return profiles.get(id); }

        public TLRPC.InputUser getInputUser(long id) {
            TLRPC.TL_inputUser user = new TLRPC.TL_inputUser();
            user.user_id = id;
            return user;
        }
    }

    private static AssistantUnread.Bridge bridge(Manager manager, Controller controller) {
        return new AssistantUnread.Bridge() {
            @Override Object controller(int account) {
                assertEquals(ACCOUNT, account);
                return controller;
            }

            @Override Object connections(int account) {
                assertEquals(ACCOUNT, account);
                return manager;
            }

            @Override long self(int account) {
                return SELF;
            }
        };
    }

    private static TLRPC.Message message(int id, TLRPC.Peer from, String text) {
        TLRPC.Message message = new TLRPC.Message();
        message.id = id;
        message.message = text;
        message.from_id = from;
        message.peer_id = new TLRPC.TL_peerChannel();
        message.peer_id.channel_id = -GROUP;
        return message;
    }

    private static TLRPC.Peer person(long id) {
        TLRPC.TL_peerUser peer = new TLRPC.TL_peerUser();
        peer.user_id = id;
        return peer;
    }

    @Test public void aPageIsTheRequestAChatLoadsWithAndNamesEverySender() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        TLRPC.TL_inputPeerChannel peer = new TLRPC.TL_inputPeerChannel();
        peer.channel_id = -GROUP;
        controller.peers.put(GROUP, peer);
        TLRPC.TL_messages_messagesSlice slice = new TLRPC.TL_messages_messagesSlice();
        TLRPC.TL_user ann = new TLRPC.TL_user();
        ann.id = ANN;
        ann.first_name = "Ann";
        ann.last_name = "Lee";
        TLRPC.TL_channel group = new TLRPC.TL_channel();
        group.id = -GROUP;
        group.title = "The group";
        slice.users.add(ann);
        slice.chats.add(group);
        slice.messages.add(message(20, person(ANN), "words"));
        slice.messages.add(message(19, null, "as the group"));
        TLRPC.Message mine = message(18, person(SELF), "mine");
        mine.out = true;
        TLRPC.Message post = message(17, null, "a post");
        post.post = true;
        TLRPC.Message picture = message(16, person(ANN), "a caption");
        picture.media = new TLRPC.TL_messageMediaPhoto();
        TLRPC.Message once = message(15, person(ANN), "seen once");
        once.media = new TLRPC.TL_messageMediaPhoto();
        once.media.ttl_seconds = 0x7fffffff;
        TLRPC.Message closed = message(14, person(ANN), "no copying");
        closed.noforwards = true;
        TLRPC.Message notice = message(13, person(ANN), null);
        notice.action = new TLRPC.MessageAction();
        Collections.addAll(slice.messages, mine, post, picture, once, closed, notice);
        manager.answers = request -> slice;

        List<AssistantUnread.Line> lines = bridge(manager, controller).page(ACCOUNT, GROUP, 21, 12);
        assertEquals("one request, and none that marks anything read", 1, manager.sent.size());
        TLRPC.TL_messages_getHistory request = (TLRPC.TL_messages_getHistory) manager.sent.get(0);
        assertSame(peer, request.peer);
        assertEquals(21, request.offset_id);
        assertEquals(12, request.min_id);
        assertEquals(AssistantUnread.PAGE, request.limit);
        List<String> read = new ArrayList<>();
        for (AssistantUnread.Line line : lines) {
            read.add(line.id + " " + line.sender + " [" + line.name + "] " + line.text + (line.mine ? " mine" : "") + (line.post ? " post" : "") + (line.open ? "" : " closed"));
        }
        assertEquals(Arrays.asList("20 2 [Ann Lee] words", "19 -500 [The group] as the group", "18 1 [] mine mine", "17 -500 [The group] a post post",
                "16 2 [Ann Lee] a caption", "15 2 [Ann Lee] seen once closed", "14 2 [Ann Lee] no copying closed", "13 2 [Ann Lee]  closed"), read);

        // A chat Telegram names as another one is never asked for.
        TLRPC.TL_inputPeerChannel wrong = new TLRPC.TL_inputPeerChannel();
        wrong.channel_id = 999;
        controller.peers.put(GROUP, wrong);
        assertThrows(IllegalStateException.class, () -> bridge(manager, controller).page(ACCOUNT, GROUP, 0, 12));
        assertEquals(1, manager.sent.size());
    }

    @Test public void aChatsOwnMarksSayWhetherItMayBeAskedAbout() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        AssistantUnread.Bridge bridge = bridge(manager, controller);
        TLRPC.TL_channel group = new TLRPC.TL_channel();
        controller.groups.put(-GROUP, group);
        assertFalse(bridge.restricted(ACCOUNT, GROUP) || bridge.topics(ACCOUNT, GROUP) || bridge.surelyRestricted(ACCOUNT, GROUP));
        group.noforwards = true;
        assertTrue(bridge.restricted(ACCOUNT, GROUP) && bridge.surelyRestricted(ACCOUNT, GROUP));
        group.forum = true;
        assertTrue(bridge.topics(ACCOUNT, GROUP));
        group.forum = false;
        group.monoforum = true;
        assertTrue("a channel's direct messages", bridge.topics(ACCOUNT, GROUP));

        TLRPC.TL_user ann = new TLRPC.TL_user();
        controller.users.put(ANN, ann);
        assertFalse(bridge.topics(ACCOUNT, ANN));
        ann.bot_forum_view = true;
        assertTrue(bridge.topics(ACCOUNT, ANN));
        controller.blockePeers.held.add(BOB);
        assertTrue(bridge.blocked(ACCOUNT, BOB));
        assertFalse(bridge.blocked(ACCOUNT, ANN));
        assertTrue("the phone knew all of it", manager.sent.isEmpty());
    }

    @Test public void aPersonsProfileIsAskedForWhenThePhoneHasntLoadedIt() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        AssistantUnread.Bridge bridge = bridge(manager, controller);
        TLRPC.TL_users_userFull answer = new TLRPC.TL_users_userFull();
        answer.full_user = new TLRPC.TL_userFull();
        manager.answers = request -> answer;
        assertFalse("not known yet", bridge.restricted(ACCOUNT, ANN));
        assertFalse(bridge.surelyRestricted(ACCOUNT, ANN));
        assertEquals(ANN, ((TLRPC.TL_users_getFullUser) manager.sent.get(0)).id.user_id);
        answer.full_user.noforwards_peer_enabled = true;
        assertTrue(bridge.surelyRestricted(ACCOUNT, ANN));
        answer.full_user.noforwards_peer_enabled = false;
        answer.full_user.noforwards_my_enabled = true;
        assertTrue("turned off from this side", bridge.surelyRestricted(ACCOUNT, ANN));
        answer.full_user = null;
        assertThrows("an answer without it is no yes", IllegalStateException.class, () -> bridge.surelyRestricted(ACCOUNT, ANN));

        int asked = manager.sent.size();
        TLRPC.TL_userFull known = new TLRPC.TL_userFull();
        controller.profiles.put(ANN, known);
        assertFalse(bridge.surelyRestricted(ACCOUNT, ANN));
        known.noforwards_my_enabled = true;
        assertTrue(bridge.restricted(ACCOUNT, ANN) && bridge.surelyRestricted(ACCOUNT, ANN));
        assertEquals("nothing more was asked", asked, manager.sent.size());
    }

    @Test public void theUnreadPlaceComesFromTheChatListOrTheArchive() throws Exception {
        TLRPC.TL_dialog here = new TLRPC.TL_dialog(), away = new TLRPC.TL_dialog();
        here.id = ANN;
        here.unread_count = 4;
        here.read_inbox_max_id = 90;
        away.id = GROUP;
        away.unread_count = 1;
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public long dialogId(Object dialog) { return ((TLRPC.Dialog) dialog).id; }
            @Override public List<?> dialogs(int account, int folder) { return Collections.singletonList(folder == 0 ? here : away); }
        });
        Controller controller = new Controller();
        TLRPC.TL_user self = new TLRPC.TL_user();
        controller.users.put(SELF, self);
        AssistantUnread.Bridge bridge = bridge(new Manager(), controller);
        AssistantUnread.Unread unread = bridge.unread(ACCOUNT, ANN);
        assertEquals(4, unread.count);
        assertEquals(90, unread.readTo);
        assertEquals("the archive", 1, bridge.unread(ACCOUNT, GROUP).count);
        assertNull(bridge.unread(ACCOUNT, BOB));
        self.bot = true;
        assertNull("a bot gets no history from Telegram", bridge.unread(ACCOUNT, ANN));
    }
}
