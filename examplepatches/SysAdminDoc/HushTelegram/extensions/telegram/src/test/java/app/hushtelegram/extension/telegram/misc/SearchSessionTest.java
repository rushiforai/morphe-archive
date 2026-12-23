/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pages of a search picked on the phone, against a stand-in server that holds a list of messages. */
public class SearchSessionTest {
    public static final class Person {
        public long id;

        Person(long id) {
            this.id = id;
        }
    }

    private static SearchSession.Item message(long chat, int id, int date, String text) {
        SearchSession.Item item = new SearchSession.Item();
        item.chat = chat;
        item.id = id;
        item.sender = 7;
        item.message = chat + ":" + id;
        item.facts = new SearchQuery.Facts();
        item.facts.date = date;
        item.facts.text = text;
        return item;
    }

    /** Telegram's side: the request it has out, a server with newest-first messages, and what's stored. */
    private static final class Fake implements SearchSession.Host {
        boolean global;
        boolean oneMore;
        boolean canAsk = true;
        int limit = 20;
        int offset;
        long offsetChat = -100;
        final List<SearchSession.Item> server = new ArrayList<>();
        final Map<Long, List<SearchSession.Item>> stored = new HashMap<>();
        final List<String> asked = new ArrayList<>();
        final List<String> scanned = new ArrayList<>();
        List<Object> messages;
        Map<Long, Object> users;
        int count;

        @Override public boolean global() { return global; }
        @Override public int limit() { return limit; }
        @Override public int offset() { return offset; }
        @Override public long offsetChat() { return offsetChat; }
        @Override public boolean asksOneMore() { return oneMore; }
        @Override public void setLimit(int limit) { this.limit = limit; }
        @Override public boolean plain() { return true; }
        @Override public String key() { return "key"; }
        @Override public boolean names(SearchSession.Who who) { return who.peer != null; }
        @Override public boolean answers(SearchQuery query, SearchSession.Who who) { return false; }
        @Override public boolean canAsk(SearchQuery query, SearchSession.Who who) { return canAsk; }
        @Override public boolean canScan() { return true; }
        @Override public void pass(SearchQuery query, SearchSession.Who who, Object delegate) { throw new AssertionError("passed on"); }

        @Override public SearchSession.Page page(SearchQuery query, SearchSession.Who who, SearchSession.Page last, int limit) {
            asked.add(last == null ? "start" : "after " + last.lastId);
            int from = 0;
            if (last != null) while (from < server.size() && server.get(from++).id != last.lastId) { }
            SearchSession.Page page = new SearchSession.Page();
            for (int i = from; i < Math.min(server.size(), from + limit); i++) {
                page.items.add(server.get(i));
                page.lastId = server.get(i).id;
            }
            page.users.add(new Person(7));
            page.more = page.items.size() >= limit;
            return page;
        }

        @Override public SearchSession.Who who(SearchQuery query) { return new SearchSession.Who(); }
        @Override public void learn(SearchSession.Who who, List<Object> users, List<Object> chats) { }
        @Override public List<Long> storedChats() { return new ArrayList<>(stored.keySet()); }

        @Override public SearchSession.Page stored(long chat, int below, SearchQuery query) {
            scanned.add(chat + " below " + below);
            SearchSession.Page page = new SearchSession.Page();
            for (SearchSession.Item item : stored.get(chat)) {
                if (below != 0 && item.id >= below) continue;
                if (page.items.size() == SearchHost.ROWS) {
                    page.more = true;
                    break;
                }
                item.stored = true;
                page.items.add(item);
                page.lastId = item.id;
            }
            return page;
        }

        @Override public void name(List<SearchSession.Item> items, Map<Long, Object> users, Map<Long, Object> chats) { }

        @Override public void answer(Object delegate, List<Object> messages, Map<Long, Object> users, Map<Long, Object> chats, int count) {
            this.messages = messages;
            this.users = users;
            this.count = count;
        }

        /** What a chat's search does with an answer: shows one less than it asked for, and ends on a short one. */
        List<Object> shown() {
            return messages.subList(0, Math.min(messages.size(), limit - 1));
        }

        boolean over() {
            return messages.size() < limit;
        }
    }

    private static final SearchSession.Stopped NEVER = () -> false;

    private static SearchQuery query(String typed) {
        return SearchQuery.parse(typed, false, false);
    }

    private static SearchSession session(Fake host, String typed) {
        return new SearchSession("key", query(typed), new SearchSession.Who(), host.global);
    }

    /** [count] messages from number [count] down, every [each]th saying "cat". */
    private static void fill(List<SearchSession.Item> into, int count, int each) {
        for (int id = count; id > 0; id--) into.add(message(-100, id, id, id % each == 0 ? "red cat" : "red dog"));
    }

    @Test public void aPageOfWhatPassesIsPutTogetherFromAsManyServerPagesAsItTakes() throws Exception {
        Fake host = new Fake();
        fill(host.server, 350, 10);
        SearchSession session = session(host, "red -dog");
        session.serve(host, null, NEVER);
        List<Object> first = new ArrayList<>();
        for (int id = 350; id > 150; id -= 10) first.add("-100:" + id);
        assertEquals(first, host.messages);
        assertEquals(Arrays.asList("start", "after 251"), host.asked);
        assertTrue("the people a page names come along", host.users.containsKey(7L));
        assertTrue("there may be more", host.count > host.messages.size());

        host.offset = 160;
        session.serve(host, null, NEVER);
        assertEquals("-100:150", host.messages.get(0));
        assertEquals("the rest", 15, host.messages.size());
        assertEquals("and that's all of them", 35, host.count);
        assertEquals(Arrays.asList("start", "after 251", "after 151", "after 51"), host.asked);
        assertEquals(0, session.waiting());
    }

    @Test public void aChatsSearchKeepsGoingOnAShortPageAndEndsWhenNothingIsLeft() throws Exception {
        Fake host = new Fake();
        host.oneMore = true;
        host.limit = 21;
        // One in 60 passes, so five server pages bring eight.
        fill(host.server, 1200, 60);
        SearchSession session = session(host, "red -dog");
        List<Object> shown = new ArrayList<>();
        int asks = 0;
        do {
            host.limit = 21;
            session.serve(host, null, NEVER);
            shown.addAll(host.shown());
            String last = String.valueOf(shown.get(shown.size() - 1));
            host.offset = Integer.parseInt(last.substring(last.indexOf(':') + 1));
            assertTrue("it ends", ++asks < 10);
        } while (!host.over());
        List<Object> all = new ArrayList<>();
        for (int id = 1200; id > 0; id -= 60) all.add("-100:" + id);
        assertEquals("each result once, newest first", all, shown);
        assertTrue("in more than one page", asks > 1);
    }

    @Test public void aRareSearchStopsAskingTheServerAndSaysItsOver() throws Exception {
        Fake host = new Fake();
        fill(host.server, 5000, 6000);
        session(host, "red -dog").serve(host, null, NEVER);
        assertEquals(SearchSession.PAGES_FOR_ONE, host.asked.size());
        assertEquals(Collections.emptyList(), host.messages);
        assertEquals(0, host.count);
    }

    @Test public void aPageWithResultsStopsSooner() throws Exception {
        Fake host = new Fake();
        fill(host.server, 5000, 4990);
        session(host, "red -dog").serve(host, null, NEVER);
        assertEquals(SearchSession.PAGES, host.asked.size());
        assertEquals(Collections.singletonList("-100:4990"), host.messages);
        assertTrue(host.count > 1);
    }

    @Test public void aPatternAlsoFindsWhatOnlyThisPhoneHasInTheRightPlace() throws Exception {
        Fake host = new Fake();
        host.server.addAll(Arrays.asList(message(-100, 90, 90, "order 1"), message(-100, 50, 50, "order 2")));
        host.stored.put(-100L, Arrays.asList(message(-100, 95, 95, "order x"), message(-100, 90, 90, "order 1"), message(-100, 70, 70, "reorder 3")));
        SearchSession session = new SearchSession("key", SearchQuery.parse("order \\d", true, false), new SearchSession.Who(), false);
        session.serve(host, null, NEVER);
        assertEquals("the server only finds whole words, and nothing shows twice", Arrays.asList("-100:90", "-100:70", "-100:50"), host.messages);
        assertEquals(3, host.count);
    }

    @Test public void aSearchTheServerCantTakeReadsThisPhoneOnly() throws Exception {
        Fake host = new Fake();
        host.canAsk = false;
        List<SearchSession.Item> many = new ArrayList<>();
        for (int id = 450; id > 0; id--) many.add(message(-100, id, id, "message " + id));
        host.stored.put(-100L, many);
        SearchSession session = session(host, "after:1970-01-02 -message");
        session.serve(host, null, NEVER);
        assertEquals(Collections.emptyList(), host.asked);
        assertEquals("a chat is read a piece at a time", Arrays.asList("-100 below 0", "-100 below 251", "-100 below 51"), host.scanned);
        assertEquals(0, host.count);
    }

    @Test public void resultsOfManyChatsAreInDateOrder() throws Exception {
        Fake host = new Fake();
        host.global = true;
        host.canAsk = false;
        host.stored.put(-100L, Arrays.asList(message(-100, 9, 300, "a"), message(-100, 8, 100, "b")));
        host.stored.put(-200L, Arrays.asList(message(-200, 4, 400, "c"), message(-200, 3, 200, "d")));
        SearchSession session = session(host, "before:2026-01-01 -none");
        host.limit = 3;
        session.serve(host, null, NEVER);
        assertEquals(Arrays.asList("-200:4", "-100:9", "-200:3"), host.messages);
        host.offset = 3;
        host.offsetChat = -200;
        session.serve(host, null, NEVER);
        assertEquals(Collections.singletonList("-100:8"), host.messages);
    }

    @Test public void aNewerSearchStopsThisOne() throws Exception {
        Fake host = new Fake();
        fill(host.server, 5000, 6000);
        int[] looks = new int[1];
        session(host, "red -dog").serve(host, null, () -> ++looks[0] > 2);
        assertEquals(2, host.asked.size());
        assertEquals("Telegram still gets an answer", Collections.emptyList(), host.messages);
    }

    @Test public void onlyTheSenderAskedForIsKept() throws Exception {
        Fake host = new Fake();
        SearchSession.Item other = message(-100, 3, 3, "red cat");
        other.sender = 8;
        host.server.addAll(Arrays.asList(message(-100, 4, 4, "red cat"), other));
        SearchSession.Who anna = new SearchSession.Who();
        anna.name = "anna";
        anna.ids.add(7L);
        new SearchSession("key", query("from:anna red"), anna, false).serve(host, null, NEVER);
        assertEquals(Collections.singletonList("-100:4"), host.messages);
    }
}
