/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.telegram.misc.SearchQuery.Kind;

/** What goes into Telegram's own search request, and what's read out of the messages it brings. */
public class SearchHostTest {
    private static final long SELF = 5;

    /** What Telegram's controllers extend, with the account as the app has it: no other class may read it. */
    public static class Base {
        protected final int currentAccount;

        protected Base(int account) {
            currentAccount = account;
        }
    }

    public static class Connection extends Base {
        Connection(int account) {
            super(account);
        }
    }

    /** Telegram's connection, which answers every request with [answer] right away. */
    public static class Manager {
        final List<TLObject> sent = new ArrayList<>();
        final List<Integer> flags = new ArrayList<>();
        TLObject answer;

        public int sendRequest(TLObject request, RequestDelegate delegate, int flags) {
            sent.add(request);
            this.flags.add(flags);
            delegate.run(answer, answer == null ? new TLRPC.TL_error(420, "FLOOD_WAIT_9") : null);
            return 1;
        }
    }

    /** The chats and people Telegram has at hand. */
    public static class Controller {
        final Map<Long, TLRPC.User> users = new LinkedHashMap<>();
        final Map<Long, TLRPC.Chat> chats = new LinkedHashMap<>();

        public TLRPC.User getUser(Long id) {
            return users.get(id);
        }

        public TLRPC.Chat getChat(Long id) {
            return chats.get(id);
        }

        public Object getUserOrChat(String name) {
            for (TLRPC.User each : users.values()) if (name.equals(each.username)) return each;
            return null;
        }

        public static TLRPC.InputPeer getInputPeer(TLObject of) {
            TLRPC.InputPeer peer = new TLRPC.TL_inputPeerUser();
            if (of instanceof TLRPC.User) peer.user_id = ((TLRPC.User) of).id;
            else peer.channel_id = ((TLRPC.Chat) of).id;
            return peer;
        }

        public TLRPC.InputPeer getInputPeer(long id) {
            TLRPC.InputPeer peer = new TLRPC.TL_inputPeerUser();
            peer.user_id = id;
            return peer;
        }
    }

    /** Telegram's own copy: its thread, its database and the two ways it reads people and chats out of it. */
    public static class Storage {
        final Queue queue = new Queue();
        final Database database = new Database();
        final Map<Long, TLRPC.User> users = new LinkedHashMap<>();
        final Map<Long, TLRPC.Chat> chats = new LinkedHashMap<>();

        public Queue getStorageQueue() {
            return queue;
        }

        public Database getDatabase() {
            return database;
        }

        public TLRPC.User getUser(long id) {
            return users.get(id);
        }

        public TLRPC.Chat getChat(long id) {
            return chats.get(id);
        }

        public void getUsersInternal(ArrayList<Long> ids, ArrayList<TLRPC.User> into) {
            for (long id : ids) into.add(users.get(id));
        }

        public void getChatsInternal(String ids, ArrayList<TLRPC.Chat> into) {
            for (String id : ids.split(",")) into.add(chats.get(Long.parseLong(id)));
        }
    }

    public static class Queue {
        int posted;

        public boolean postRunnable(Runnable work) {
            posted++;
            work.run();
            return true;
        }
    }

    /** Answers a query from the first of [rows] whose key it starts with. */
    public static class Database {
        final Map<String, Object[][]> rows = new LinkedHashMap<>();
        final List<String> asked = new ArrayList<>();
        int open;

        public Cursor queryFinalized(String sql, Object... values) {
            asked.add(sql + Arrays.toString(values));
            open++;
            for (Map.Entry<String, Object[][]> each : rows.entrySet()) if (sql.startsWith(each.getKey())) return new Cursor(this, each.getValue());
            return new Cursor(this, new Object[0][]);
        }
    }

    public static class Cursor {
        final Database database;
        final Object[][] rows;
        int at = -1;

        Cursor(Database database, Object[][] rows) {
            this.database = database;
            this.rows = rows;
        }

        public boolean next() {
            return ++at < rows.length;
        }

        public long longValue(int column) {
            return ((Number) rows[at][column]).longValue();
        }

        public void dispose() {
            database.open--;
        }
    }

    private final Manager manager = new Manager();
    private final Controller controller = new Controller();
    private final Storage storage = new Storage();

    private static TLRPC.TL_messages_search inGroup(String text) {
        TLRPC.TL_messages_search request = new TLRPC.TL_messages_search();
        request.peer = new TLRPC.TL_inputPeerChannel();
        request.peer.channel_id = 900;
        request.q = text;
        request.limit = 21;
        request.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        request.top_msg_id = 12;
        return request;
    }

    private SearchHost host(TLObject request) {
        return new SearchHost(manager, request, controller, storage, SELF);
    }

    private static SearchQuery query(String typed) {
        return SearchQuery.parse(typed, false, false);
    }

    private static SearchSession.Who anna() {
        SearchSession.Who who = new SearchSession.Who();
        who.name = "anna";
        who.ids.add(77L);
        TLRPC.InputPeer peer = new TLRPC.TL_inputPeerUser();
        peer.user_id = 77;
        who.peer = peer;
        return who;
    }

    @Test public void aSenderAndAKindGoInOneRequestInsideAGroup() throws Exception {
        TLRPC.TL_messages_search request = inGroup("from:anna type:photo trip after:2026-01-31 before:2026-02-28");
        SearchHost host = host(request);
        SearchQuery query = query(request.q);
        assertTrue("the server answers this alone", host.answers(query, anna()));
        host.pass(query, anna(), (RequestDelegate) (response, error) -> { });
        TLRPC.TL_messages_search sent = (TLRPC.TL_messages_search) manager.sent.get(0);
        assertNotSame("Telegram keeps its own request as it was", request, sent);
        assertEquals("trip", sent.q);
        assertEquals(77, sent.from_id.user_id);
        assertEquals("the flag that says a sender is there", 1, sent.flags & 1);
        assertEquals(TLRPC.TL_inputMessagesFilterPhotos.class, sent.filter.getClass());
        // The server leaves out the second its dates name.
        assertEquals(query.after - 1, sent.min_date);
        assertEquals(query.before, sent.max_date);
        assertSame(request.peer, sent.peer);
        assertEquals(21, sent.limit);
        assertEquals("the topic stays", 12, sent.top_msg_id);
        assertEquals("from:anna type:photo trip after:2026-01-31 before:2026-02-28", request.q);
        assertNull(request.from_id);
        assertTrue("and it goes past the hook when it comes round", SearchHost.ours(sent));
        assertFalse("once", SearchHost.ours(sent));
    }

    @Test public void telegramsOwnSenderAndMediaPageStay() throws Exception {
        TLRPC.TL_messages_search request = inGroup("type:photo from:anna trip");
        request.from_id = new TLRPC.TL_inputPeerUser();
        request.from_id.user_id = 88;
        request.flags = 1;
        request.filter = new TLRPC.TL_inputMessagesFilterUrl();
        request.max_date = 100;
        SearchHost host = host(request);
        SearchQuery query = query(request.q);
        assertFalse("a second sender and a second kind are looked for on the phone", host.answers(query, anna()));
        assertFalse(host.names(anna()));
        TLRPC.TL_messages_search sent = (TLRPC.TL_messages_search) host.fill(query, anna());
        assertEquals(88, sent.from_id.user_id);
        assertEquals(TLRPC.TL_inputMessagesFilterUrl.class, sent.filter.getClass());
        assertEquals("a day Telegram's own calendar picked stays when it's the earlier one", 100,
                ((TLRPC.TL_messages_search) host.fill(query("trip before:2026-02-28"), new SearchSession.Who())).max_date);
    }

    @Test public void theServerIsntAskedForNothing() throws Exception {
        SearchSession.Who nobody = new SearchSession.Who();
        SearchHost host = host(inGroup(""));
        assertFalse(host.canAsk(query("type:sticker"), nobody));
        assertFalse(host.canAsk(query("after:2026-01-31"), nobody));
        assertFalse(host.canAsk(SearchQuery.parse("\\d+", true, false), nobody));
        assertTrue(host.canAsk(query("type:photo"), nobody));
        assertTrue(host.canAsk(query("from:anna"), anna()));
        assertTrue(host.canAsk(query("trip -work"), nobody));
        TLRPC.TL_messages_searchGlobal everywhere = new TLRPC.TL_messages_searchGlobal();
        everywhere.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        assertFalse("the main search takes no sender", host(everywhere).canAsk(query("from:anna"), anna()));
        assertFalse(host(everywhere).answers(query("from:anna trip"), anna()));
        assertTrue(host(everywhere).answers(query("type:link trip"), nobody));
    }

    @Test public void theNextPageStartsAtTheLastMessageOfTheOneBefore() throws Exception {
        TLRPC.TL_messages_searchGlobal request = new TLRPC.TL_messages_searchGlobal();
        request.q = "cat -dog";
        request.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        request.offset_peer = new TLRPC.TL_inputPeerEmpty();
        request.limit = 20;
        TLRPC.TL_messages_messagesSlice answer = new TLRPC.TL_messages_messagesSlice();
        answer.next_rate = 444;
        for (int id : new int[]{9, 3}) {
            TLRPC.Message message = new TLRPC.Message();
            message.id = id;
            message.date = 1000 + id;
            message.message = "cat";
            message.peer_id = new TLRPC.TL_peerUser();
            message.peer_id.user_id = 77;
            answer.messages.add(message);
        }
        TLRPC.Message joined = new TLRPC.Message();
        joined.id = 2;
        joined.action = new TLRPC.MessageAction();
        joined.peer_id = answer.messages.get(0).peer_id;
        answer.messages.add(joined);
        manager.answer = answer;
        SearchHost host = host(request);
        SearchQuery query = query(request.q);
        SearchSession.Page page = host.page(query, new SearchSession.Who(), null, 3);
        assertEquals("a line about the chat isn't a result", 2, page.items.size());
        assertEquals(77, page.items.get(0).chat);
        assertEquals("their message in a private chat", 77, page.items.get(0).sender);
        assertEquals(1009, page.items.get(0).facts.date);
        assertTrue(page.more);
        host.page(query, new SearchSession.Who(), page, 3);
        TLRPC.TL_messages_searchGlobal next = (TLRPC.TL_messages_searchGlobal) manager.sent.get(1);
        assertEquals("cat", next.q);
        assertEquals(3, next.limit);
        assertEquals(2, next.offset_id);
        assertEquals(444, next.offset_rate);
        assertEquals(77, next.offset_peer.user_id);
        assertEquals("a refused search has its error handed back", Arrays.asList(2, 2), manager.flags);

        manager.answer = null;
        SearchSession.Page refused = host.page(query, new SearchSession.Who(), page, 3);
        assertTrue(refused.items.isEmpty());
        assertFalse(refused.more);
    }

    @Test public void theAccountIsReadWhereOnlyTelegramMayLook() throws Exception {
        assertEquals(3, SearchHost.account(new Connection(3)));
        try {
            SearchHost.account(new Object());
            fail("a sender without an account has nobody to search as");
        } catch (NoSuchFieldException gone) {
            assertEquals("currentAccount", gone.getMessage());
        }
    }

    @Test public void theCallbackGetsAnAnswerLikeTheServers() throws Exception {
        TLRPC.Message message = new TLRPC.Message();
        TLRPC.User user = new TLRPC.TL_user();
        Object[] got = new Object[2];
        host(inGroup("x")).answer((RequestDelegate) (response, error) -> {
            got[0] = response;
            got[1] = error;
        }, Collections.singletonList(message), Collections.singletonMap(77L, user), Collections.emptyMap(), 9);
        TLRPC.TL_messages_messagesSlice slice = (TLRPC.TL_messages_messagesSlice) got[0];
        assertNull(got[1]);
        assertSame(message, slice.messages.get(0));
        assertSame(user, slice.users.get(0));
        assertEquals(9, slice.count);
    }

    @Test public void aSearchIsToldFromAnotherByEverythingButItsPage() throws Exception {
        String key = host(inGroup("cat -dog")).key();
        TLRPC.TL_messages_search next = inGroup("cat -dog");
        next.offset_id = 50;
        next.limit = 100;
        assertEquals(key, host(next).key());
        TLRPC.TL_messages_search other = inGroup("cat -dog");
        other.peer.channel_id = 901;
        assertFalse(key.equals(host(other).key()));
        TLRPC.TL_messages_search topic = inGroup("cat -dog");
        topic.top_msg_id = 13;
        assertFalse(key.equals(host(topic).key()));
        TLRPC.TL_messages_search links = inGroup("cat -dog");
        links.filter = new TLRPC.TL_inputMessagesFilterUrl();
        assertFalse(key.equals(host(links).key()));
        assertTrue(host(inGroup("cat")).asksOneMore());
        assertFalse(host(links).asksOneMore());
        links.min_id = 4;
        assertFalse("a page around a place in the chat is Telegram's own", host(links).plain());
    }

    private static TLRPC.Message with(TLRPC.MessageMedia media) {
        TLRPC.Message message = new TLRPC.Message();
        message.media = media;
        return message;
    }

    private static TLRPC.Message document(TLRPC.DocumentAttribute... attributes) {
        TLRPC.MessageMedia media = new TLRPC.TL_messageMediaDocument();
        media.document = new TLRPC.TL_document();
        media.document.attributes.addAll(Arrays.asList(attributes));
        return with(media);
    }

    @Test public void aMessageIsReadForItsKindFileNameAndEveryLink() throws Exception {
        assertEquals(EnumSet.of(Kind.PHOTO), SearchHost.facts(with(new TLRPC.TL_messageMediaPhoto())).kinds);
        TLRPC.DocumentAttribute name = new TLRPC.TL_documentAttributeFilename();
        name.file_name = "Invoice.PDF";
        SearchQuery.Facts file = SearchHost.facts(document(name));
        assertEquals("Invoice.PDF", file.file);
        assertEquals(EnumSet.of(Kind.FILE), file.kinds);
        TLRPC.DocumentAttribute video = new TLRPC.TL_documentAttributeVideo();
        assertEquals(EnumSet.of(Kind.VIDEO), SearchHost.facts(document(name, video)).kinds);
        assertEquals("a GIF is a silent video", EnumSet.of(Kind.GIF),
                SearchHost.facts(document(video, new TLRPC.TL_documentAttributeAnimated())).kinds);
        assertEquals("a video sticker too", EnumSet.of(Kind.STICKER),
                SearchHost.facts(document(video, new TLRPC.TL_documentAttributeSticker())).kinds);
        TLRPC.DocumentAttribute round = new TLRPC.TL_documentAttributeVideo();
        round.round_message = true;
        assertEquals(EnumSet.of(Kind.ROUND), SearchHost.facts(document(round)).kinds);
        TLRPC.DocumentAttribute audio = new TLRPC.TL_documentAttributeAudio();
        assertEquals(EnumSet.of(Kind.MUSIC), SearchHost.facts(document(audio)).kinds);
        audio.voice = true;
        assertEquals(EnumSet.of(Kind.VOICE), SearchHost.facts(document(audio)).kinds);

        TLRPC.Message text = new TLRPC.Message();
        text.message = "see example.org or here";
        TLRPC.MessageEntity shown = new TLRPC.TL_messageEntityUrl();
        shown.offset = 4;
        shown.length = 11;
        TLRPC.MessageEntity hidden = new TLRPC.TL_messageEntityTextUrl();
        hidden.offset = 19;
        hidden.length = 4;
        hidden.url = "https://hidden.example/page";
        TLRPC.MessageEntity past = new TLRPC.TL_messageEntityUrl();
        past.offset = 20;
        past.length = 90;
        text.entities.addAll(Arrays.asList(shown, hidden, past, new TLRPC.TL_messageEntityItalic()));
        text.media = new TLRPC.TL_messageMediaWebPage();
        text.media.webpage = new TLRPC.WebPage();
        text.media.webpage.url = "https://preview.example";
        text.fwd_from = new TLRPC.MessageFwdHeader();
        SearchQuery.Facts links = SearchHost.facts(text);
        assertEquals(Arrays.asList("example.org", "https://hidden.example/page", "https://preview.example"), links.links);
        assertEquals(EnumSet.of(Kind.LINK, Kind.FORWARDED), links.kinds);
    }

    @Test public void aNameIsAUsernameInFullOrPartOfAName() throws Exception {
        TLRPC.User user = new TLRPC.TL_user();
        user.first_name = "Anna";
        user.last_name = "Lee";
        user.username = "AnnaL";
        TLRPC.TL_username second = new TLRPC.TL_username();
        second.username = "a_lee";
        user.usernames.add(second);
        TLRPC.Chat chat = new TLRPC.TL_channel();
        chat.title = "Anna's news";
        SearchSession.Who who = new SearchSession.Who();
        for (String[] each : new String[][]{{"anna", "1", "1"}, {"na le", "1", "0"}, {"annal", "0", "0"}, {"news", "0", "1"}}) {
            who.name = each[0];
            assertEquals(each[0], each[1].equals("1"), SearchHost.isCalled(user, who));
            assertEquals(each[0], each[2].equals("1"), SearchHost.isCalled(chat, who));
        }
        who.username = true;
        for (String[] each : new String[][]{{"annal", "1"}, {"a_lee", "1"}, {"anna", "0"}, {"lee", "0"}}) {
            who.name = each[0];
            assertEquals("@" + each[0], each[1].equals("1"), SearchHost.isCalled(user, who));
        }
    }

    private static TLRPC.User user(long id, String first, String username) {
        TLRPC.User user = new TLRPC.TL_user();
        user.id = id;
        user.first_name = first;
        user.username = username;
        return user;
    }

    @Test public void meAndANumberAreKnownWithoutANameLookup() throws Exception {
        SearchHost host = host(inGroup(""));
        controller.users.put(SELF, user(SELF, "Me", null));
        SearchSession.Who me = host.who(query("from:me hi"));
        assertEquals(Collections.singleton(SELF), me.ids);
        assertEquals(SELF, ((TLRPC.InputPeer) me.peer).user_id);
        TLRPC.Chat channel = new TLRPC.TL_channel();
        channel.id = 900;
        storage.chats.put(900L, channel);
        SearchSession.Who number = host.who(query("from:-900 hi"));
        assertEquals(Collections.singleton(-900L), number.ids);
        assertEquals("a channel only the database has", 900, ((TLRPC.InputPeer) number.peer).channel_id);
        SearchSession.Who stranger = host.who(query("from:123 hi"));
        assertEquals("still looked for on the phone", Collections.singleton(123L), stranger.ids);
        assertNull("but there's nothing to name to the server", stranger.peer);
        assertNull("nobody asked for", host.who(query("hi there")).name);
        assertTrue("no name was looked up", storage.database.asked.isEmpty());
    }

    @Test public void aNameIsLookedUpAmongThePeopleThisPhoneHasMet() throws Exception {
        storage.users.put(77L, user(77, "Anna", "annal"));
        storage.users.put(78L, user(78, "Bob", "anna_bob"));
        storage.database.rows.put("SELECT uid FROM users", new Object[][]{{77L}, {78L}});
        controller.users.putAll(storage.users);
        SearchSession.Who who = host(inGroup("")).who(query("from:@AnnaL hi"));
        assertEquals("the database only narrows it down", Collections.singleton(77L), who.ids);
        assertEquals(77, ((TLRPC.InputPeer) who.peer).user_id);
        assertEquals("the name is a value, never part of the query", "SELECT uid FROM users WHERE name LIKE ? LIMIT 50[%;;;%annal%]",
                storage.database.asked.get(0));
        assertEquals("every query is closed", 0, storage.database.open);

        storage.users.put(78L, user(78, "Annabel", null));
        SearchSession.Who two = host(inGroup("")).who(query("from:anna hi"));
        assertEquals(Arrays.asList(77L, 78L), new ArrayList<>(two.ids));
        assertNull("the server takes one sender", two.peer);
    }

    @Test public void theMainSearchLooksThroughTheChatsItsOwnTabWould() throws Exception {
        TLRPC.TL_messages_searchGlobal request = new TLRPC.TL_messages_searchGlobal();
        request.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        storage.database.rows.put("SELECT did FROM dialogs", new Object[][]{{77L}, {-900L}, {-901L}, {0x4000000000000001L}, {0L}});
        TLRPC.Chat channel = new TLRPC.TL_channel();
        channel.broadcast = true;
        controller.chats.put(900L, channel);
        controller.chats.put(901L, new TLRPC.TL_channel());
        assertEquals("secret chats stay out", Arrays.asList(77L, -900L, -901L), host(request).storedChats());
        request.users_only = true;
        assertEquals(Collections.singletonList(77L), host(request).storedChats());
        request.users_only = false;
        request.groups_only = true;
        assertEquals(Collections.singletonList(-901L), host(request).storedChats());
        request.groups_only = false;
        request.broadcasts_only = true;
        assertEquals(Collections.singletonList(-900L), host(request).storedChats());
        request.flags = 1;
        request.folder_id = 1;
        host(request).storedChats();
        assertEquals("SELECT did FROM dialogs WHERE folder_id = 1 ORDER BY date DESC[]",
                storage.database.asked.get(storage.database.asked.size() - 1));
        assertEquals("a chat's own search stays in it", Collections.singletonList(-900L), host(inGroup("x")).storedChats());
    }
}
