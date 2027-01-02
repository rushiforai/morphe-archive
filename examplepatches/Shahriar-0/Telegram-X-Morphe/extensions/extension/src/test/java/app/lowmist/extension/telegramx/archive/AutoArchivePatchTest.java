package app.lowmist.extension.telegramx.archive;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.archive.ArchiveChoices.Choice;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;
import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * Sends updates and requests through {@link TdlibHook}, and checks what the app and TDLib get.
 */
public class AutoArchivePatchTest {

    // Not used by other tests, as the store of the users is the same for all.
    private static final long CONTACT = 9010;
    private static final long STRANGER = 9020;
    private static final long BOT = 9030;
    private static final long GROUP = -1001234567890L;
    private static final long CHANNEL = -1001234567891L;

    private static final TdApi.ChatList MAIN = new TdApi.ChatListMain();
    private static final TdApi.ChatList ARCHIVE = new TdApi.ChatListArchive();

    private static final AtomicInteger lastClient = new AtomicInteger(500);

    /**
     * Each test is another account.
     */
    private final int client = lastClient.incrementAndGet();
    private final long me = 1000 + client;
    private long lastRequest = 1;

    // In the order of the chats in eachRuleHasItsOwnChats().
    private BooleanSetting[] rules;

    /**
     * What the app got for updates.
     */
    private final List<TdApi.Object> updates = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        TestContext.install();
        Client.reset();
        rules = new BooleanSetting[]{
                Settings.ARCHIVE_CONTACTS, Settings.ARCHIVE_NON_CONTACTS, Settings.ARCHIVE_BOTS,
                Settings.ARCHIVE_GROUPS, Settings.ARCHIVE_CHANNELS
        };
        tearDown();

        Field field = TdlibHook.class.getDeclaredField("interceptors");
        field.setAccessible(true);
        TdlibInterceptor[] interceptors = (TdlibInterceptor[]) field.get(null);
        TdlibInterceptor store = new ChatStore();
        TdlibInterceptor patch = new AutoArchivePatch();
        interceptors[0] = new TdlibInterceptor() {
            @Override
            public void onRequest(TdlibRequest request) {
                patch.onRequest(request);
            }

            @Override
            public boolean onUpdate(int clientId, TdApi.Object update) {
                store.onUpdate(clientId, update);
                return patch.onUpdate(clientId, update);
            }

            @Override
            public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
                patch.onResult(clientId, request, result);
            }
        };

        update(new TdApi.UpdateOption("my_id", new TdApi.OptionValueInteger(me)));
        update(new TdApi.UpdateUser(user(CONTACT, true, false)));
        update(new TdApi.UpdateUser(user(STRANGER, false, false)));
        update(new TdApi.UpdateUser(user(BOT, false, true)));
        update(new TdApi.UpdateNewChat(chat(GROUP, false)));
        update(new TdApi.UpdateNewChat(chat(CHANNEL, true)));
        updates.clear();
    }

    @After
    public void tearDown() {
        Settings.KEEP_ARCHIVED.save(false);
        for (BooleanSetting rule : rules) rule.save(false);
    }

    private static TdApi.User user(long id, boolean isContact, boolean isBot) {
        TdApi.User user = new TdApi.User();
        user.id = id;
        user.firstName = "User " + id;
        user.lastName = "";
        user.isContact = isContact;
        if (isBot) user.type = new TdApi.UserTypeBot();
        return user;
    }

    private static TdApi.Chat chat(long id, boolean isChannel) {
        TdApi.Chat chat = new TdApi.Chat();
        chat.id = id;
        chat.title = "Chat";
        chat.type = new TdApi.ChatTypeSupergroup(1, isChannel);
        chat.positions = new TdApi.ChatPosition[0];
        return chat;
    }

    private static TdApi.ChatPosition position(TdApi.ChatList list, long order) {
        return new TdApi.ChatPosition(list, order, false, null);
    }

    private void receiveAll() {
        int[] clients = new int[10];
        long[] ids = new long[10];
        TdApi.Object[] events = new TdApi.Object[10];
        int count;
        while ((count = TdlibHook.receive(clients, ids, events, 0)) > 0) {
            for (int i = 0; i < count; i++) {
                if (ids[i] == 0) updates.add(events[i]);
            }
        }
    }

    private void update(TdApi.Object... newUpdates) {
        for (TdApi.Object update : newUpdates) Client.events.add(new Client.Event(client, 0, update));
        receiveAll();
    }

    /**
     * The user moves a chat in the app.
     */
    private void move(long chatId, TdApi.ChatList list) {
        TdlibHook.send(client, ++lastRequest, new TdApi.AddChatToList(chatId, list));
        receiveAll();
        Client.sent.clear();
    }

    /**
     * What TDLib sends for a new message in a chat that is in the chat list, or appears there.
     */
    private void receiveMessage(long chatId, boolean isOutgoing) {
        updates.clear();
        Client.sent.clear();
        TdApi.Message message = new TdApi.Message();
        message.id = 1;
        message.chatId = chatId;
        message.isOutgoing = isOutgoing;
        update(
                new TdApi.UpdateNewMessage(message),
                new TdApi.UpdateChatLastMessage(chatId, message, new TdApi.ChatPosition[]{position(MAIN, 5)})
        );
    }

    private int countArchiveRequests() {
        int count = 0;
        for (TdApi.Function<?> function : Client.sent) {
            if (function instanceof TdApi.AddChatToList move && move.chatList instanceof TdApi.ChatListArchive) count++;
        }
        return count;
    }

    private boolean wasShownInChatList() {
        for (TdApi.Object update : updates) {
            if (update instanceof TdApi.UpdateChatPosition changed && changed.position.order != 0) return true;
            if (update instanceof TdApi.UpdateChatLastMessage changed && changed.positions.length > 0) return true;
        }
        return false;
    }

    private void assertArchived(long chatId) {
        receiveMessage(chatId, false);
        assertEquals(1, countArchiveRequests());
        assertFalse(wasShownInChatList());
    }

    private void assertNotArchived(long chatId) {
        receiveMessage(chatId, false);
        assertEquals(0, countArchiveRequests());
        assertTrue(wasShownInChatList());
    }

    @Test
    public void everythingIsOffByDefault() {
        move(CONTACT, ARCHIVE);
        assertNotArchived(CONTACT);
        assertTrue(ArchiveChoices.getAll(client).isEmpty());
    }

    @Test
    public void archivedChatReturnsAfterItWasRemoved() {
        Settings.KEEP_ARCHIVED.save(true);
        move(CONTACT, ARCHIVE);
        update(new TdApi.UpdateChatPosition(CONTACT, position(ARCHIVE, 5)));
        update(new TdApi.UpdateChatPosition(CONTACT, position(ARCHIVE, 0)));

        assertArchived(CONTACT);
        assertNotArchived(STRANGER);
    }

    @Test
    public void chatsThatAreAlreadyArchivedAreRemembered() {
        Settings.KEEP_ARCHIVED.save(true);
        TdApi.Chat chat = chat(GROUP, false);
        chat.positions = new TdApi.ChatPosition[]{position(ARCHIVE, 5)};
        update(new TdApi.UpdateNewChat(chat));

        assertArchived(GROUP);
        assertTrue(Settings.ARCHIVE_CHOICES.get().contains(String.valueOf(GROUP)));
    }

    @Test
    public void unarchivingForgetsTheChat() {
        Settings.KEEP_ARCHIVED.save(true);
        move(CONTACT, ARCHIVE);
        move(CONTACT, MAIN);

        assertNotArchived(CONTACT);
        assertNull(ArchiveChoices.get(client, CONTACT));
    }

    @Test
    public void oldPositionWhileUnarchivingIsIgnored() {
        Settings.KEEP_ARCHIVED.save(true);
        move(CONTACT, ARCHIVE);

        // TDLib sent the first update before it got the request.
        Client.events.add(new Client.Event(
                client, 0, new TdApi.UpdateChatPosition(CONTACT, position(ARCHIVE, 5))));
        Client.events.add(new Client.Event(
                client, 0, new TdApi.UpdateChatPosition(CONTACT, position(MAIN, 5))));
        move(CONTACT, MAIN);

        assertNotArchived(CONTACT);
    }

    @Test
    public void otherAccountsAreNotAffected() {
        Settings.KEEP_ARCHIVED.save(true);
        move(GROUP, ARCHIVE);

        int otherClient = lastClient.incrementAndGet();
        Client.events.add(new Client.Event(
                otherClient, 0, new TdApi.UpdateOption("my_id", new TdApi.OptionValueInteger(1))));
        Client.events.add(new Client.Event(
                otherClient, 0, new TdApi.UpdateChatPosition(GROUP, position(MAIN, 5))));
        receiveAll();
        assertEquals(0, countArchiveRequests());
    }

    @Test
    public void eachRuleHasItsOwnChats() {
        long[] chats = {CONTACT, STRANGER, BOT, GROUP, CHANNEL};
        for (int rule = 0; rule < rules.length; rule++) {
            for (BooleanSetting other : rules) other.save(other == rules[rule]);
            for (int i = 0; i < chats.length; i++) {
                if (i == rule) {
                    assertArchived(chats[i]);
                } else {
                    assertNotArchived(chats[i]);
                }
            }
        }
    }

    @Test
    public void ruleNeedsNewMessage() {
        Settings.ARCHIVE_GROUPS.save(true);
        update(new TdApi.UpdateChatPosition(GROUP, position(MAIN, 5)));
        assertTrue(wasShownInChatList());

        receiveMessage(GROUP, true);
        assertEquals(0, countArchiveRequests());
    }

    @Test
    public void unarchivingMakesAnExceptionToTheRule() {
        Settings.ARCHIVE_GROUPS.save(true);
        assertArchived(GROUP);

        move(GROUP, MAIN);
        assertNotArchived(GROUP);
        assertFalse(ArchiveChoices.get(client, GROUP).isArchived);

        move(GROUP, ARCHIVE);
        assertNull(ArchiveChoices.get(client, GROUP));
        assertArchived(GROUP);
    }

    @Test
    public void chatsOfTheUserAndTelegramStay() {
        Settings.ARCHIVE_NON_CONTACTS.save(true);
        update(new TdApi.UpdateUser(user(me, false, false)));
        update(new TdApi.UpdateUser(user(777000, false, false)));
        assertNotArchived(me);
        assertNotArchived(777000);
    }

    @Test
    public void chatIsOnlyMovedOnceAtATime() {
        Settings.ARCHIVE_GROUPS.save(true);
        TdApi.Message message = new TdApi.Message();
        message.chatId = GROUP;
        Client.sent.clear();
        update(
                new TdApi.UpdateNewMessage(message),
                new TdApi.UpdateChatLastMessage(GROUP, message, new TdApi.ChatPosition[]{position(MAIN, 5)}),
                new TdApi.UpdateChatPosition(GROUP, position(MAIN, 6))
        );
        assertEquals(1, countArchiveRequests());
        assertFalse(wasShownInChatList());
    }

    @Test
    public void chatIsShownIfItCannotBeMoved() {
        Settings.ARCHIVE_GROUPS.save(true);
        Client.answers = function -> new TdApi.Error(400, "Chat can't be archived");
        receiveMessage(GROUP, false);
        assertTrue(wasShownInChatList());
    }

    @Test
    public void choicesAreSavedAsText() {
        Map<Long, Map<Long, Choice>> parsed = ArchiveChoices.parse(
                "{\"1\":{\"10\":{\"archived\":true,\"name\":\"A \\\"B\\\"\"},\"-5\":{\"archived\":false,\"name\":\"C\"}}}");
        parsed = ArchiveChoices.parse(ArchiveChoices.toJson(parsed));
        assertTrue(parsed.get(1L).get(10L).isArchived);
        assertEquals("A \"B\"", parsed.get(1L).get(10L).name);
        assertFalse(parsed.get(1L).get(-5L).isArchived);
        assertTrue(ArchiveChoices.parse("no JSON").isEmpty());
        assertEquals("", ArchiveChoices.toJson(ArchiveChoices.parse("")));
    }
}
