/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * One search whose results are picked on this phone (#139). Telegram asks for it a page at a time
 * and names the last message it has, the way it asks its server. A page of what passes the search
 * is put together here from the server's answers and, when the server can't look for it, from the
 * messages stored on this phone. Each result is handed out once, newest first.
 *
 * <p>Runs on one background thread. How many pages of the server's one request may take is held
 * down, since a server that's asked too often makes everything else wait too.
 */
final class SearchSession {
    /** Messages asked of the server at a time, the most it gives. */
    static final int SERVER_PAGE = 100;
    /** Pages asked for one page of results, and for the first result. */
    static final int PAGES = 5;
    static final int PAGES_FOR_ONE = 10;
    /** The most this phone's own copy is read for one search. */
    static final int STORED_ROWS = 20_000;
    static final long STORED_MS = 3_000;
    /** What was found stays with the search up to this many. */
    private static final int KEPT = 5_000;

    /** What a search needs of Telegram. */
    interface Host {
        boolean global();
        int limit() throws Exception;
        int offset() throws Exception;
        long offsetChat() throws Exception;
        boolean asksOneMore() throws Exception;
        void setLimit(int limit) throws Exception;
        boolean plain() throws Exception;
        String key() throws Exception;
        /** The request can name [who] as the sender, so the server answers with nothing else. */
        boolean names(Who who) throws Exception;
        /** The request alone answers this search, page after page, with nothing left to pick here. */
        boolean answers(SearchQuery query, Who who) throws Exception;
        boolean canAsk(SearchQuery query, Who who) throws Exception;
        boolean canScan() throws Exception;
        /** Sends the search on as Telegram's own, changed to [query] or, without one, as it is. */
        void pass(@Nullable SearchQuery query, @Nullable Who who, Object delegate) throws Exception;
        Page page(SearchQuery query, Who who, @Nullable Page last, int limit) throws Exception;
        Who who(SearchQuery query) throws Exception;
        void learn(Who who, List<Object> users, List<Object> chats) throws Exception;
        List<Long> storedChats() throws Exception;
        Page stored(long chat, int below, SearchQuery query) throws Exception;
        void name(List<Item> items, Map<Long, Object> users, Map<Long, Object> chats) throws Exception;
        void answer(Object delegate, List<Object> messages, Map<Long, Object> users, Map<Long, Object> chats, int count) throws Exception;
    }

    /** Who {@code from:} means: one sender the request can name, or the ones to look for in what comes back. */
    static final class Who {
        /** What was typed, in lowercase, or null when nobody was asked for. */
        @Nullable String name;
        boolean username;
        final Set<Long> ids = new HashSet<>();
        @Nullable Object peer;
    }

    static final class Item {
        Object message;
        int id;
        long chat;
        long sender;
        SearchQuery.Facts facts;
        /** From this phone's own copy, so the people and chats it names still have to be found. */
        boolean stored;

        String mark() {
            return chat + ":" + id;
        }
    }

    static final class Page {
        final List<Item> items = new ArrayList<>();
        final List<Object> users = new ArrayList<>();
        final List<Object> chats = new ArrayList<>();
        /** Where the next page starts. */
        int rate;
        int lastId;
        @Nullable Object lastPeer;
        boolean more;
    }

    /** Whether a newer search has taken this one's place. */
    interface Stopped {
        boolean stopped();
    }

    final String key;
    private final SearchQuery query;
    private final boolean global;
    private final Who who;
    /** The server only answers with the sender asked for. */
    private boolean named;
    /** Found and handed out already, in the order Telegram got them. */
    private final List<Item> out = new ArrayList<>();
    /** Found and waiting, newest first. */
    private final TreeSet<Item> found;
    private final Set<String> marks = new HashSet<>();
    private final Map<Long, Object> users = new LinkedHashMap<>();
    private final Map<Long, Object> chats = new LinkedHashMap<>();
    @Nullable private Page last;
    /** The oldest thing the server has got to: anything newer can't come from it anymore. */
    private long reached = Long.MAX_VALUE;
    private boolean started;
    private boolean serverDone;

    SearchSession(String key, SearchQuery query, Who who, boolean global) {
        this.key = key;
        this.query = query;
        this.who = who;
        this.global = global;
        found = new TreeSet<>((a, b) -> {
            int newest = Long.compare(place(b), place(a));
            if (newest != 0) return newest;
            int chat = Long.compare(b.chat, a.chat);
            return chat != 0 ? chat : Integer.compare(b.id, a.id);
        });
    }

    /** What the results are sorted by: one chat's messages by number, those of many chats by date. */
    private long place(Item item) {
        return global ? item.facts.date : item.id;
    }

    /** Answers one request of Telegram's. */
    void serve(Host host, Object delegate, Stopped stopped) throws Exception {
        int limit = host.limit();
        int offset = host.offset();
        if (!started) start(host, offset, stopped);
        int from = offset == 0 ? 0 : after(offset, host.offsetChat());
        // A page that starts past everything here is a page of another search.
        if (from < 0) from = out.size();
        int wanted = from + limit;
        ready(wanted);
        for (int asked = 0; out.size() < wanted && !serverDone && !stopped.stopped(); asked++) {
            if (asked >= PAGES_FOR_ONE || asked >= PAGES && out.size() > from) break;
            ask(host);
            ready(wanted);
        }
        List<Item> page = new ArrayList<>(out.subList(from, Math.min(out.size(), wanted)));
        boolean ended = serverDone && found.isEmpty();
        if (!ended && host.asksOneMore() && !page.isEmpty() && page.size() < limit) {
            // Telegram shows one less than it asked for and takes a short answer for the last one, so
            // this asks for what's here and one more, which it only counts.
            host.setLimit(page.size() + 1);
            page.add(page.get(page.size() - 1));
        }
        host.name(page, users, chats);
        List<Object> messages = new ArrayList<>();
        for (Item item : page) messages.add(item.message);
        // One more than there is keeps Telegram asking. Without anything to show it's the end.
        host.answer(delegate, messages, users, chats, out.size() + found.size() + (ended || page.isEmpty() ? 0 : 1));
    }

    private void start(Host host, int offset, Stopped stopped) throws Exception {
        started = true;
        named = host.names(who);
        serverDone = !host.canAsk(query, who);
        if (offset != 0) {
            // The start of this search is gone, so it goes on from the message Telegram has.
            last = new Page();
            last.lastId = offset;
            if (global) serverDone = true;
        }
        boolean lookHere = query.regex || serverDone || global && query.from != null;
        if (lookHere && host.canScan() && !(global && offset != 0)) scan(host, offset, stopped);
    }

    /** This phone's own copy, read newest first until there's nothing left or it has taken long enough. */
    private void scan(Host host, int offset, Stopped stopped) throws Exception {
        long until = System.nanoTime() + STORED_MS * 1_000_000;
        int rows = 0;
        for (long chat : host.storedChats()) {
            int below = offset;
            while (true) {
                if (rows >= STORED_ROWS || System.nanoTime() > until || stopped.stopped()) return;
                Page page = host.stored(chat, below, query);
                rows += SearchHost.ROWS;
                take(page.items, false);
                if (!page.more || page.lastId == below) break;
                below = page.lastId;
            }
        }
    }

    private void ask(Host host) throws Exception {
        Page page = host.page(query, who, last, SERVER_PAGE);
        host.learn(who, page.users, page.chats);
        for (Object user : page.users) if (user != null) users.put(idOf(user), user);
        for (Object chat : page.chats) if (chat != null) chats.put(idOf(chat), chat);
        take(page.items, !query.serverText().isEmpty());
        for (Item item : page.items) reached = Math.min(reached, place(item));
        serverDone = !page.more || marks.size() >= KEPT;
        last = page;
    }

    private static long idOf(Object userOrChat) throws ReflectiveOperationException {
        return userOrChat.getClass().getField("id").getLong(userOrChat);
    }

    /** Keeps the messages this search is for, each once. */
    private void take(List<Item> items, boolean asked) {
        for (Item item : items) {
            if (marks.size() >= KEPT) return;
            boolean sender = query.from == null || who.ids.contains(item.sender) || !item.stored && named;
            if (query.matches(item.facts, asked, sender) && marks.add(item.mark())) found.add(item);
        }
    }

    /** Hands out what's waiting, up to [wanted], once the server can't bring anything newer. */
    private void ready(int wanted) {
        while (out.size() < wanted && !found.isEmpty()) {
            Item next = found.first();
            if (!serverDone && place(next) < reached) return;
            found.pollFirst();
            out.add(next);
        }
    }

    /** Where the results after the message Telegram has start, or -1 when it isn't one of these. */
    private int after(int id, long chat) {
        for (int i = out.size() - 1; i >= 0; i--) {
            Item item = out.get(i);
            if (item.id == id && (!global || item.chat == chat)) return i + 1;
        }
        return -1;
    }

    /** For tests: how many results are waiting. */
    int waiting() {
        return found.size();
    }
}
