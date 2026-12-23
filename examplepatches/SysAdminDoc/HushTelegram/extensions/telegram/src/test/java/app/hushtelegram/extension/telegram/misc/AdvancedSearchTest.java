/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Which of Telegram's searches are taken, and that one which fails goes out as Telegram made it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AdvancedSearchTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final RequestDelegate UNUSED = (response, error) -> {
        throw new AssertionError("answered");
    };
    private Executor worker;

    @Before public void setUp() {
        worker = AdvancedSearch.worker;
        AdvancedSearch.worker = Runnable::run;
        AdvancedSearch.forget();
        SearchBar.forget();
        Settings.ADVANCED_SEARCH.save(true);
        HookStatus.clear();
    }

    @After public void tearDown() {
        AdvancedSearch.worker = worker;
        PauseForTests.resume();
        Settings.ADVANCED_SEARCH.resetToDefault();
        AdvancedSearch.forget();
        SearchBar.forget();
        HookStatus.clear();
    }

    private static TLRPC.TL_messages_search search(String text) {
        TLRPC.TL_messages_search request = new TLRPC.TL_messages_search();
        request.peer = new TLRPC.TL_inputPeerChannel();
        request.q = text;
        request.limit = 21;
        return request;
    }

    /** What a search went on to do, one line per step. */
    private static final class Steps implements SearchSession.Host {
        final List<String> steps = new ArrayList<>();
        boolean serverAnswers;
        boolean broken;
        int offset;

        @Override public boolean global() { return false; }
        @Override public int limit() { return 21; }
        @Override public int offset() { return offset; }
        @Override public long offsetChat() { return -900; }
        @Override public boolean asksOneMore() { return true; }
        @Override public void setLimit(int limit) { }
        @Override public boolean plain() { return true; }
        @Override public String key() { return "key"; }
        @Override public boolean names(SearchSession.Who who) { return false; }
        @Override public boolean answers(SearchQuery query, SearchSession.Who who) { return serverAnswers; }
        @Override public boolean canAsk(SearchQuery query, SearchSession.Who who) { return true; }
        @Override public boolean canScan() { return false; }
        @Override public void pass(SearchQuery query, SearchSession.Who who, Object delegate) {
            steps.add(query == null ? "sent as it was" : "sent with its filters");
        }
        @Override public SearchSession.Page page(SearchQuery query, SearchSession.Who who, SearchSession.Page last, int limit) {
            steps.add("asked for a page");
            return new SearchSession.Page();
        }
        @Override public SearchSession.Who who(SearchQuery query) {
            if (broken) throw new IllegalStateException("no storage");
            return new SearchSession.Who();
        }
        @Override public void learn(SearchSession.Who who, List<Object> users, List<Object> chats) { }
        @Override public List<Long> storedChats() { return Collections.emptyList(); }
        @Override public SearchSession.Page stored(long chat, int below, SearchQuery query) { throw new AssertionError(); }
        @Override public void name(List<SearchSession.Item> items, Map<Long, Object> users, Map<Long, Object> chats) { }
        @Override public void answer(Object delegate, List<Object> messages, Map<Long, Object> users, Map<Long, Object> chats, int count) {
            steps.add("answered with " + messages.size());
        }
    }

    private static List<String> run(Steps host, SearchQuery query, boolean stopped) {
        host.steps.clear();
        AdvancedSearch.run(host, query, UNUSED, () -> stopped);
        return new ArrayList<>(host.steps);
    }

    @Test public void offEverySearchIsTelegramsOwn() {
        Settings.ADVANCED_SEARCH.save(false);
        Object unread = new Object();
        assertFalse(AdvancedSearch.takes(unread, search("from:me type:photo"), UNUSED));
        AdvancedSearch.inChat(unread);
        assertEquals(Collections.singletonList("Disable draft link previews: invoked 2, 0 found, 0 missing"), HookStatus.report());
    }

    @Test public void pausedEverySearchIsTelegramsOwn() {
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(AdvancedSearch.takes(new Object(), search("from:me type:photo"), UNUSED));
    }

    @Test public void anOrdinarySearchAndAnyOtherRequestGoRightBy() {
        Object unread = new Object();
        assertFalse(AdvancedSearch.takes(unread, search("trip photos"), UNUSED));
        assertFalse(AdvancedSearch.takes(unread, search("12:30 at the bar"), UNUSED));
        assertFalse(AdvancedSearch.takes(unread, search(""), UNUSED));
        assertFalse(AdvancedSearch.takes(unread, new TLRPC.TL_inputPeerSelf(), UNUSED));
        assertFalse(AdvancedSearch.takes(unread, null, UNUSED));
        assertFalse("nobody is waiting for it", AdvancedSearch.takes(unread, search("type:photo"), null));
    }

    @Test public void aSearchThatCantBeSetUpIsTelegramsOwnAndReported() {
        assertFalse("this connection has no account", AdvancedSearch.takes(new Object(), search("type:photo trip"), UNUSED));
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains("search request"));
        assertFalse("what was typed stays out of the report: " + report, report.contains("trip"));
    }

    @Test public void whatTheServerCanAnswerIsSentWithItsFilters() {
        Steps host = new Steps();
        host.serverAnswers = true;
        assertEquals(Collections.singletonList("sent with its filters"), run(host, SearchQuery.parse("type:photo trip", false, false), false));
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains(AdvancedSearch.REWRITTEN + " 1"));
    }

    @Test public void theRestIsPickedOnThePhone() {
        Steps host = new Steps();
        SearchQuery query = SearchQuery.parse("trip -work", false, false);
        assertEquals(Arrays.asList("asked for a page", "answered with 0"), run(host, query, false));
        host.offset = 40;
        assertEquals("the next page goes on with the same search, which had reached its end", Collections.singletonList("answered with 0"),
                run(host, query, false));
        host.offset = 0;
        assertEquals("a search from the start is a new one", Arrays.asList("asked for a page", "answered with 0"), run(host, query, false));
    }

    @Test public void aBadPatternFindsNothingAndAsksNobody() {
        for (String bad : new String[]{"(cat", "(a+)+$"}) {
            assertEquals(bad, Collections.singletonList("answered with 0"), run(new Steps(), SearchQuery.parse(bad, true, false), false));
        }
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains(AdvancedSearch.REFUSED + " 2"));
    }

    @Test public void aSearchTheBarHasMovedOnFromEndsAtOnce() {
        assertEquals(Collections.singletonList("answered with 0"), run(new Steps(), SearchQuery.parse("trip -work", false, false), true));
    }

    @Test public void aSearchThatFailsGoesOutAsTelegramMadeIt() {
        Steps host = new Steps();
        host.broken = true;
        assertEquals(Collections.singletonList("sent as it was"), run(host, SearchQuery.parse("from:@anna hi", false, false), false));
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains("IllegalStateException"));
        assertFalse(report, report.contains("anna"));
    }

    @Test public void anEmptyBarHasNoButtonsOn() {
        SearchBar.Typed typed = SearchBar.typed("cat");
        assertFalse(typed.regex || typed.cased);
        assertNull(SearchQuery.parse("", false, false).from);
    }
}
