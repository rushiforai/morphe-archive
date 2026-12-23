/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

/**
 * Telegram's side of a search with operators or a pattern (#139): its two message search requests,
 * its connection, and its own copy of the messages, all by the names it keeps. Reads of that copy
 * run on Telegram's storage thread, a few rows at a time, so nothing else waiting there is held up.
 * Everything here may throw, and the search it was for then runs as Telegram's own.
 */
final class SearchHost implements SearchSession.Host {
    private static final String TLRPC = "org.telegram.tgnet.TLRPC$";
    static final String CHAT_SEARCH = TLRPC + "TL_messages_search";
    static final String GLOBAL_SEARCH = TLRPC + "TL_messages_searchGlobal";
    private static final String NO_FILTER = "TL_inputMessagesFilterEmpty";
    /** Telegram's own flag for a request that fails on a server error instead of being sent again. */
    private static final int FAIL_ON_ERROR = 2;
    private static final int ANSWER_SECONDS = 20;
    private static final int STORAGE_SECONDS = 10;
    /** How many rows are read before Telegram's storage thread gets on with its own work. */
    static final int ROWS = 200;
    /** The most users and chats a name in {@code from:} is looked up as. */
    private static final int NAMES = 50;

    private static final ConcurrentHashMap<String, Method> METHODS = new ConcurrentHashMap<>();
    /** The requests sent from here, so the hook on Telegram's way out lets them by. */
    private static final Set<Object> OURS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private final Object manager;
    private final Object request;
    private final ClassLoader loader;
    private final Object controller;
    private final Object storage;
    private final long self;
    private final boolean global;

    SearchHost(Object manager, Object request, Object controller, Object storage, long self) {
        this.manager = manager;
        this.request = request;
        this.controller = controller;
        this.storage = storage;
        this.self = self;
        loader = request.getClass().getClassLoader();
        global = request.getClass().getName().equals(GLOBAL_SEARCH);
    }

    static SearchHost of(Object manager, Object request) throws Exception {
        ClassLoader loader = request.getClass().getClassLoader();
        int account = account(manager);
        return new SearchHost(manager, request, instance(loader, "org.telegram.messenger.MessagesController", account),
                instance(loader, "org.telegram.messenger.MessagesStorage", account),
                ((Number) call(instance(loader, "org.telegram.messenger.UserConfig", account), "getClientUserId")).longValue());
    }

    /** The account [manager] sends for. Its number is a protected field of the class every controller extends. */
    static int account(Object manager) throws NoSuchFieldException {
        int account = Accounts.indexOf(manager);
        if (account < 0) throw new NoSuchFieldException("currentAccount");
        return account;
    }

    private static Object instance(ClassLoader loader, String type, int account) throws Exception {
        return method(Class.forName(type, true, loader), "getInstance", int.class).invoke(null, account);
    }

    /** One of Telegram's two message searches. */
    static boolean searches(Object request) {
        String type = request.getClass().getName();
        return type.equals(CHAT_SEARCH) || type.equals(GLOBAL_SEARCH);
    }

    /** Whether [request] went out from here, asked once per request. */
    static boolean ours(Object request) {
        return OURS.remove(request);
    }

    static String text(Object request) throws ReflectiveOperationException {
        Object text = get(request, "q");
        return text == null ? "" : text.toString();
    }

    @Override public boolean global() {
        return global;
    }

    @Override public int limit() throws Exception {
        return getInt(request, "limit");
    }

    @Override public int offset() throws Exception {
        return getInt(request, "offset_id");
    }

    @Override public long offsetChat() throws Exception {
        return global ? inputPeerId(get(request, "offset_peer")) : chat();
    }

    /**
     * The search inside a chat, which asks for one message more than it shows and takes a shorter
     * answer for the end, as against the shared media pages, which name a filter.
     */
    @Override public boolean asksOneMore() throws Exception {
        return !global && limit() > 1 && noFilter(get(request, "filter"));
    }

    @Override public void setLimit(int limit) throws Exception {
        field(request, "limit").setInt(request, limit);
    }

    /** Whether the search starts here, not at some place Telegram has scrolled to. */
    @Override public boolean plain() throws Exception {
        return global || getInt(request, "add_offset") == 0 && getInt(request, "min_id") == 0;
    }

    /** Which of Telegram's searches this is, so a newer one of the same kind takes its place. */
    String kind() throws Exception {
        Object filter = get(request, "filter");
        return request.getClass().getName() + '|' + limit() + '|' + (filter == null ? "" : filter.getClass().getName());
    }

    /** What tells this search from another: everything in the request but where its page starts. */
    @Override public String key() throws Exception {
        StringBuilder key = new StringBuilder(request.getClass().getName());
        for (Field each : request.getClass().getFields()) {
            String name = each.getName();
            if (Modifier.isStatic(each.getModifiers()) || name.startsWith("offset") || name.equals("limit") || name.equals("flags")
                    || name.equals("hash") || name.equals("networkType") || name.equals("disableFree")) continue;
            Object value = each.get(request);
            if (value == null) continue;
            key.append('|').append(name).append('=');
            String type = value.getClass().getName();
            if (!type.startsWith(TLRPC)) key.append(value instanceof List ? String.valueOf(((List<?>) value).size()) : value);
            else key.append(type).append(inputPeer(value) ? String.valueOf(inputPeerId(value)) : "");
        }
        return key.toString();
    }

    private boolean inputPeer(Object value) throws ClassNotFoundException {
        return Class.forName(TLRPC + "InputPeer", true, loader).isInstance(value);
    }

    private long chat() throws Exception {
        return inputPeerId(get(request, "peer"));
    }

    private long inputPeerId(@Nullable Object peer) throws Exception {
        if (peer == null) return 0;
        if (peer.getClass().getName().equals(TLRPC + "TL_inputPeerSelf")) return self;
        return peerId(peer);
    }

    /** A chat's id the way Telegram counts it: a person's own number, or a group's or channel's below zero. */
    private static long peerId(@Nullable Object peer) throws Exception {
        if (peer == null) return 0;
        long user = getLong(peer, "user_id");
        if (user != 0) return user;
        long channel = getLong(peer, "channel_id");
        return channel != 0 ? -channel : -getLong(peer, "chat_id");
    }

    private static boolean noFilter(@Nullable Object filter) {
        return filter == null || filter.getClass().getName().equals(TLRPC + NO_FILTER);
    }

    // ---- What goes to the server ---------------------------------------------------------------

    /** Telegram's own sender filter is on. It stays, and a sender typed as well is looked for in what comes back. */
    private boolean hasSender() throws Exception {
        return !global && get(request, "from_id") != null;
    }

    @Override public boolean names(SearchSession.Who who) throws Exception {
        return !global && who.peer != null && !hasSender();
    }

    @Override public boolean answers(SearchQuery query, SearchSession.Who who) throws Exception {
        return query.onServer(query.from == null || names(who)) && (query.kinds.isEmpty() || noFilter(get(request, "filter")));
    }

    /** Whether the server can be asked. It takes no search with neither a text, a filter nor a sender. */
    @Override public boolean canAsk(SearchQuery query, SearchSession.Who who) throws Exception {
        return !query.serverText().isEmpty() || query.serverFilter() != null || !noFilter(get(request, "filter"))
                || names(who) || hasSender();
    }

    /** Telegram's request with this search's text, sender, filter and dates in it. Telegram's own stays as it was. */
    Object fill(SearchQuery query, SearchSession.Who who) throws Exception {
        Object copy = request.getClass().getConstructor().newInstance();
        for (Field each : request.getClass().getFields()) {
            if (!Modifier.isStatic(each.getModifiers()) && !Modifier.isFinal(each.getModifiers())) each.set(copy, each.get(request));
        }
        set(copy, "q", query.serverText());
        String filter = query.serverFilter();
        // A media page's own filter stays; the kind asked for is then looked for in what it holds.
        if (filter != null && noFilter(get(request, "filter"))) set(copy, "filter", make(filter));
        if (names(who)) {
            set(copy, "from_id", who.peer);
            field(copy, "flags").setInt(copy, getInt(copy, "flags") | 1);
        }
        int after = query.after == 0 ? 0 : query.after - 1;
        int before = getInt(request, "max_date");
        field(copy, "min_date").setInt(copy, Math.max(getInt(request, "min_date"), after));
        if (query.before != 0) field(copy, "max_date").setInt(copy, before == 0 ? query.before : Math.min(before, query.before));
        return copy;
    }

    private Object make(String type) throws Exception {
        return Class.forName(TLRPC + type, true, loader).getConstructor().newInstance();
    }

    @Override public void pass(@Nullable SearchQuery query, @Nullable SearchSession.Who who, Object delegate) throws Exception {
        send(query == null ? request : fill(query, who), delegate);
    }

    private void send(Object request, Object delegate) throws Exception {
        OURS.add(request);
        manager.getClass().getMethod("sendRequest", type("TLObject"), type("RequestDelegate"), int.class)
                .invoke(manager, request, delegate, FAIL_ON_ERROR);
    }

    private Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName("org.telegram.tgnet." + name, true, loader);
    }

    @Override public SearchSession.Page page(SearchQuery query, SearchSession.Who who, @Nullable SearchSession.Page last, int limit) throws Exception {
        Object ask = fill(query, who);
        field(ask, "limit").setInt(ask, limit);
        if (last != null) {
            field(ask, "offset_id").setInt(ask, last.lastId);
            if (global) {
                field(ask, "offset_rate").setInt(ask, last.rate);
                set(ask, "offset_peer", last.lastPeer);
            }
        } else {
            field(ask, "offset_id").setInt(ask, 0);
            if (global) {
                field(ask, "offset_rate").setInt(ask, 0);
                set(ask, "offset_peer", make("TL_inputPeerEmpty"));
            }
        }
        Object[] answer = new Object[1];
        CountDownLatch done = new CountDownLatch(1);
        Class<?> delegate = type("RequestDelegate");
        send(ask, Proxy.newProxyInstance(delegate.getClassLoader(), new Class<?>[]{delegate}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "HushTelegram search page";
                }
            }
            if (args != null && args.length > 1 && args[1] == null) answer[0] = args[0];
            done.countDown();
            return null;
        }));
        SearchSession.Page page = new SearchSession.Page();
        // The server turned the search down, or never answered: what's here is all there is.
        if (!done.await(ANSWER_SECONDS, TimeUnit.SECONDS) || answer[0] == null) return page;
        List<?> messages = (List<?>) get(answer[0], "messages");
        page.users.addAll((List<?>) get(answer[0], "users"));
        page.chats.addAll((List<?>) get(answer[0], "chats"));
        page.rate = getInt(answer[0], "next_rate");
        for (Object message : messages) {
            if (message == null) continue;
            page.lastId = getInt(message, "id");
            page.lastPeer = inputPeer(get(message, "peer_id"), page);
            SearchSession.Item item = item(message);
            if (item != null) page.items.add(item);
        }
        page.more = messages.size() >= limit && page.lastId != 0 && (!global || page.lastPeer != null);
        return page;
    }

    /** The chat of the last message on a page, from the page's own list, since Telegram may not know it yet. */
    @Nullable
    private Object inputPeer(Object peer, SearchSession.Page page) throws Exception {
        long id = peerId(peer);
        for (Object each : id > 0 ? page.users : page.chats) {
            if (each != null && getLong(each, "id") == Math.abs(id)) return peerFor(each);
        }
        return method(controller.getClass(), "getInputPeer", long.class).invoke(controller, id);
    }

    @Nullable
    private Object peerFor(Object userOrChat) throws Exception {
        return method(controller.getClass(), "getInputPeer", type("TLObject")).invoke(controller, userOrChat);
    }

    // ---- What a message holds --------------------------------------------------------------------

    /** A message to search, or null for a line about the chat itself. */
    @Nullable
    private SearchSession.Item item(Object message) throws Exception {
        if (get(message, "action") != null) return null;
        SearchSession.Item item = new SearchSession.Item();
        item.message = message;
        item.id = getInt(message, "id");
        item.chat = peerId(get(message, "peer_id"));
        if (item.chat == 0 || item.id == 0) return null;
        Object from = get(message, "from_id");
        boolean out = field(message, "out").getBoolean(message);
        item.sender = from != null ? peerId(from) : out && item.chat > 0 ? self : item.chat;
        item.facts = facts(message);
        return item;
    }

    static SearchQuery.Facts facts(Object message) throws Exception {
        SearchQuery.Facts facts = new SearchQuery.Facts();
        facts.date = getInt(message, "date");
        Object text = get(message, "message");
        facts.text = text == null ? "" : text.toString();
        if (get(message, "fwd_from") != null) facts.kinds.add(SearchQuery.Kind.FORWARDED);
        Object entities = get(message, "entities");
        if (entities instanceof List) for (Object entity : (List<?>) entities) if (entity != null) link(facts, entity);
        Object media = get(message, "media");
        if (media != null) media(facts, media);
        if (!facts.links.isEmpty()) facts.kinds.add(SearchQuery.Kind.LINK);
        return facts;
    }

    private static void link(SearchQuery.Facts facts, Object entity) throws Exception {
        String type = entity.getClass().getName();
        if (type.equals(TLRPC + "TL_messageEntityTextUrl")) {
            Object url = get(entity, "url");
            if (url != null) facts.links.add(url.toString());
        } else if (type.equals(TLRPC + "TL_messageEntityUrl")) {
            int from = getInt(entity, "offset");
            int to = from + getInt(entity, "length");
            if (from >= 0 && to > from && to <= facts.text.length()) facts.links.add(facts.text.substring(from, to));
        }
    }

    private static void media(SearchQuery.Facts facts, Object media) throws Exception {
        String type = media.getClass().getName();
        // An older layer's copy of a class ends in that layer's number.
        if (type.startsWith(TLRPC + "TL_messageMediaPhoto")) {
            facts.kinds.add(SearchQuery.Kind.PHOTO);
        } else if (type.startsWith(TLRPC + "TL_messageMediaWebPage")) {
            Object page = get(media, "webpage");
            Object url = page == null ? null : get(page, "url");
            if (url != null && !facts.links.contains(url.toString())) facts.links.add(url.toString());
        } else if (type.startsWith(TLRPC + "TL_messageMediaDocument")) {
            Object document = get(media, "document");
            if (document != null) document(facts, document);
        }
    }

    private static void document(SearchQuery.Facts facts, Object document) throws Exception {
        boolean video = false, round = false, voice = false, audio = false, animated = false, sticker = false;
        Object attributes = get(document, "attributes");
        if (attributes instanceof List) for (Object attribute : (List<?>) attributes) {
            if (attribute == null) continue;
            String type = attribute.getClass().getName().substring(TLRPC.length());
            if (type.startsWith("TL_documentAttributeVideo")) {
                video = true;
                round = field(attribute, "round_message").getBoolean(attribute);
            } else if (type.startsWith("TL_documentAttributeAudio")) {
                audio = true;
                voice = field(attribute, "voice").getBoolean(attribute);
            } else if (type.startsWith("TL_documentAttributeAnimated")) {
                animated = true;
            } else if (type.startsWith("TL_documentAttributeSticker")) {
                sticker = true;
            } else if (type.startsWith("TL_documentAttributeFilename")) {
                Object name = get(attribute, "file_name");
                if (name != null) facts.file = name.toString();
            }
        }
        facts.kinds.add(sticker ? SearchQuery.Kind.STICKER : round ? SearchQuery.Kind.ROUND : voice ? SearchQuery.Kind.VOICE
                : animated ? SearchQuery.Kind.GIF : video ? SearchQuery.Kind.VIDEO : audio ? SearchQuery.Kind.MUSIC : SearchQuery.Kind.FILE);
    }

    // ---- Who sent it ----------------------------------------------------------------------------

    /**
     * The people and channels {@code from:} may mean, from the ones this phone has met. Nothing is
     * looked up on the server.
     */
    @Override public SearchSession.Who who(SearchQuery query) throws Exception {
        SearchSession.Who who = new SearchSession.Who();
        String name = query.from;
        if (name == null) return who;
        who.name = name.toLowerCase(Locale.ROOT);
        who.username = query.username;
        if (who.name.equals("me")) {
            who.ids.add(self);
        } else if (!query.username && number(name)) {
            who.ids.add(Long.parseLong(name));
        } else {
            List<Object> met = onStorage(() -> {
                // Telegram keeps a lowercase "first last;;;username" in this column. A wildcard typed
                // in the name only widens the list, which is read again below.
                String like = (query.username ? "%;;;%" : "%") + who.name + "%";
                List<Object> found = new ArrayList<>();
                for (String table : new String[]{"users", "chats"}) {
                    StringBuilder ids = new StringBuilder();
                    ArrayList<Long> list = new ArrayList<>();
                    rows("SELECT uid FROM " + table + " WHERE name LIKE ? LIMIT " + NAMES, new Object[]{like}, cursor -> {
                        long id = longValue(cursor, 0);
                        list.add(id);
                        ids.append(ids.length() == 0 ? "" : ",").append(id);
                    });
                    if (list.isEmpty()) continue;
                    ArrayList<Object> into = new ArrayList<>();
                    if (table.equals("users")) method(storage.getClass(), "getUsersInternal", ArrayList.class, ArrayList.class).invoke(storage, list, into);
                    else method(storage.getClass(), "getChatsInternal", String.class, ArrayList.class).invoke(storage, ids.toString(), into);
                    found.addAll(into);
                }
                return found;
            });
            for (Object each : met) if (each != null && isCalled(each, who)) who.ids.add(idOf(each));
            if (who.ids.isEmpty() && query.username) {
                Object known = method(controller.getClass(), "getUserOrChat", String.class).invoke(controller, name);
                if (known != null) who.ids.add(idOf(known));
            }
        }
        // The request names one sender, so only a name that fits one can go in it.
        if (who.ids.size() == 1) who.peer = senderPeer(who.ids.iterator().next());
        return who;
    }

    @Nullable
    private Object senderPeer(long id) throws Exception {
        Object known = id > 0 ? method(controller.getClass(), "getUser", Long.class).invoke(controller, id)
                : method(controller.getClass(), "getChat", Long.class).invoke(controller, -id);
        if (known == null) {
            known = onStorage(() -> id > 0 ? method(storage.getClass(), "getUser", long.class).invoke(storage, id)
                    : method(storage.getClass(), "getChat", long.class).invoke(storage, -id));
        }
        return known == null ? null : peerFor(known);
    }

    private static boolean number(String text) {
        int from = text.startsWith("-") ? 1 : 0;
        if (text.length() == from || text.length() > 18) return false;
        for (int i = from; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return true;
    }

    private static long idOf(Object userOrChat) throws Exception {
        long id = getLong(userOrChat, "id");
        return user(userOrChat) ? id : -id;
    }

    private static boolean user(Object userOrChat) {
        for (Class<?> type = userOrChat.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(TLRPC + "User")) return true;
        }
        return false;
    }

    /** Whether a user or a chat goes by the name asked for: its username in full, or a part of its name. */
    static boolean isCalled(Object userOrChat, SearchSession.Who who) throws Exception {
        if (who.username) {
            if (who.name.equals(low(get(userOrChat, "username")))) return true;
            Object more = get(userOrChat, "usernames");
            if (more instanceof List) for (Object each : (List<?>) more) {
                if (each != null && who.name.equals(low(get(each, "username")))) return true;
            }
            return false;
        }
        String name = user(userOrChat) ? low(get(userOrChat, "first_name")) + " " + low(get(userOrChat, "last_name")) : low(get(userOrChat, "title"));
        return name.trim().contains(who.name);
    }

    private static String low(@Nullable Object text) {
        return text == null ? "" : text.toString().toLowerCase(Locale.ROOT);
    }

    @Override public void learn(SearchSession.Who who, List<Object> users, List<Object> chats) throws Exception {
        // A name that fits one person already isn't widened by what comes back.
        if (who.name == null || who.peer != null) return;
        for (Object each : users) if (each != null && isCalled(each, who)) who.ids.add(idOf(each));
        for (Object each : chats) if (each != null && isCalled(each, who)) who.ids.add(idOf(each));
    }

    // ---- This phone's own copy --------------------------------------------------------------------

    /** The chats to look through, one for a search inside a chat, newest first for one in all of them. */
    @Override public List<Long> storedChats() throws Exception {
        if (!global) return Collections.singletonList(chat());
        if (get(request, "community") != null) return Collections.emptyList();
        boolean users = field(request, "users_only").getBoolean(request);
        boolean groups = field(request, "groups_only").getBoolean(request);
        boolean channels = field(request, "broadcasts_only").getBoolean(request);
        String folder = (getInt(request, "flags") & 1) != 0 ? " WHERE folder_id = " + getInt(request, "folder_id") : "";
        List<Long> chats = new ArrayList<>();
        onStorage(() -> {
            rows("SELECT did FROM dialogs" + folder + " ORDER BY date DESC", new Object[0], cursor -> chats.add(longValue(cursor, 0)));
            return null;
        });
        Set<Long> hidden = HiddenChats.hidden(self);
        List<Long> kept = new ArrayList<>();
        for (long chat : chats) {
            // A secret chat's id is past what a person's or a group's can be. A hidden chat stays hidden.
            if (chat == 0 || Math.abs(chat) > 0xffffffffffffL || hidden.contains(chat)) continue;
            if (users && chat < 0) continue;
            if (groups || channels) {
                if (chat > 0 || broadcast(chat) != channels) continue;
            }
            kept.add(chat);
        }
        return kept;
    }

    private boolean broadcast(long chat) throws Exception {
        Object known = method(controller.getClass(), "getChat", Long.class).invoke(controller, -chat);
        return known != null && field(known, "broadcast").getBoolean(known);
    }

    /** Whether this phone's own copy can be read for this search: a reaction's messages have no place of their own in it. */
    @Override public boolean canScan() throws Exception {
        if (global) return true;
        Object reactions = get(request, "saved_reaction");
        return !(reactions instanceof List) || ((List<?>) reactions).isEmpty();
    }

    @Override public SearchSession.Page stored(long chat, int below, SearchQuery query) throws Exception {
        long topic = global ? 0 : getInt(request, "top_msg_id");
        Object saved = global ? null : get(request, "saved_peer_id");
        if (saved != null) topic = inputPeerId(saved);
        StringBuilder sql = new StringBuilder("SELECT data, mid, date FROM ").append(topic == 0 ? "messages_v2" : "messages_topics")
                .append(" WHERE uid = ").append(chat);
        if (topic != 0) sql.append(" AND topic_id = ").append(topic);
        if (below != 0) sql.append(" AND mid < ").append(below);
        int after = Math.max(query.after, getInt(request, "min_date"));
        int before = getInt(request, "max_date");
        if (query.before != 0) before = before == 0 ? query.before : Math.min(before, query.before);
        if (after != 0) sql.append(" AND date >= ").append(after);
        if (before != 0) sql.append(" AND date < ").append(before);
        sql.append(" ORDER BY mid DESC LIMIT ").append(ROWS);
        List<Object> read = new ArrayList<>();
        SearchSession.Page page = new SearchSession.Page();
        int[] rows = new int[1];
        onStorage(() -> {
            rows(sql.toString(), new Object[0], cursor -> {
                rows[0]++;
                page.lastId = intValue(cursor, 1);
                Object message = KeepDeletedBridge.readMessage(cursor, 0);
                if (message == null) return;
                field(message, "id").setInt(message, page.lastId);
                field(message, "date").setInt(message, intValue(cursor, 2));
                field(message, "dialog_id").setLong(message, chat);
                read.add(message);
            });
            return null;
        });
        for (Object message : read) {
            SearchSession.Item item = item(message);
            if (item == null) continue;
            item.chat = chat;
            item.stored = true;
            page.items.add(item);
        }
        page.more = rows[0] == ROWS;
        return page;
    }

    /** The people and chats that stored messages name, which a server's answer brings with it and these don't. */
    @Override public void name(List<SearchSession.Item> items, Map<Long, Object> users, Map<Long, Object> chats) throws Exception {
        ArrayList<Long> people = new ArrayList<>();
        StringBuilder groups = new StringBuilder();
        Set<Long> asked = Collections.newSetFromMap(new HashMap<>());
        for (SearchSession.Item item : items) {
            if (!item.stored) continue;
            for (long id : new long[]{item.chat, item.sender}) {
                if (id == 0 || users.containsKey(id) || chats.containsKey(-id) || !asked.add(id)) continue;
                if (id > 0) people.add(id);
                else groups.append(groups.length() == 0 ? "" : ",").append(-id);
            }
        }
        if (people.isEmpty() && groups.length() == 0) return;
        ArrayList<Object> found = new ArrayList<>();
        onStorage(() -> {
            if (!people.isEmpty()) method(storage.getClass(), "getUsersInternal", ArrayList.class, ArrayList.class).invoke(storage, people, found);
            if (groups.length() > 0) method(storage.getClass(), "getChatsInternal", String.class, ArrayList.class).invoke(storage, groups.toString(), found);
            return null;
        });
        for (Object each : found) if (each != null) (user(each) ? users : chats).put(getLong(each, "id"), each);
    }

    // ---- The answer -------------------------------------------------------------------------------

    @Override public void answer(Object delegate, List<Object> messages, Map<Long, Object> users, Map<Long, Object> chats, int count) throws Exception {
        Object answer = make("TL_messages_messagesSlice");
        set(answer, "messages", new ArrayList<>(messages));
        set(answer, "users", new ArrayList<>(users.values()));
        set(answer, "chats", new ArrayList<>(chats.values()));
        field(answer, "count").setInt(answer, count);
        // Telegram sends this back with the next page's request, which is answered from here too.
        field(answer, "next_rate").setInt(answer, 1);
        field(answer, "flags").setInt(answer, 1);
        try {
            for (Method run : type("RequestDelegate").getMethods()) {
                if (run.getName().equals("run")) run.invoke(delegate, answer, null);
            }
        } catch (InvocationTargetException failure) {
            // Telegram's own side of it. It has had its answer, so it can't be asked again.
            HookStatus.threw(FamilyNames.DISABLE_DRAFT_PREVIEWS, "search answer", failure.getCause());
        }
    }

    // ---- By name ---------------------------------------------------------------------------------

    private interface Row {
        void read(Object cursor) throws Exception;
    }

    /** Every row of [sql], on the storage thread. */
    private void rows(String sql, Object[] values, Row row) throws Exception {
        Object database = HostNames.getterOrField(storage, "getDatabase", "database");
        Object cursor = method(database.getClass(), "queryFinalized", String.class, Object[].class).invoke(database, sql, values);
        try {
            Method next = method(cursor.getClass(), "next");
            while (Boolean.TRUE.equals(next.invoke(cursor))) row.read(cursor);
        } finally {
            method(cursor.getClass(), "dispose").invoke(cursor);
        }
    }

    private static int intValue(Object cursor, int column) throws Exception {
        return (Integer) method(cursor.getClass(), "intValue", int.class).invoke(cursor, column);
    }

    private static long longValue(Object cursor, int column) throws Exception {
        return (Long) method(cursor.getClass(), "longValue", int.class).invoke(cursor, column);
    }

    /** Runs [work] on Telegram's storage thread and waits for it. */
    private <T> T onStorage(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        Object queue = HostNames.getterOrField(storage, "getStorageQueue", "storageQueue");
        method(queue.getClass(), "postRunnable", Runnable.class).invoke(queue, task);
        return task.get(STORAGE_SECONDS, TimeUnit.SECONDS);
    }

    private static Object call(Object target, String name) throws Exception {
        return method(target.getClass(), name).invoke(target);
    }

    private static Method method(Class<?> owner, String name, Class<?>... parameters) throws Exception {
        StringBuilder key = new StringBuilder(owner.getName()).append('#').append(name);
        for (Class<?> parameter : parameters) key.append(',').append(parameter.getName());
        Method found = METHODS.get(key.toString());
        if (found == null) METHODS.put(key.toString(), found = HostNames.method(owner, name, parameters));
        return found;
    }

    private static Field field(Object owner, String name) throws NoSuchFieldException {
        return owner.getClass().getField(name);
    }

    @Nullable
    private static Object get(Object owner, String name) throws ReflectiveOperationException {
        return field(owner, name).get(owner);
    }

    private static int getInt(Object owner, String name) throws ReflectiveOperationException {
        return field(owner, name).getInt(owner);
    }

    private static long getLong(Object owner, String name) throws ReflectiveOperationException {
        return field(owner, name).getLong(owner);
    }

    private static void set(Object owner, String name, @Nullable Object value) throws ReflectiveOperationException {
        field(owner, name).set(owner, value);
    }
}
