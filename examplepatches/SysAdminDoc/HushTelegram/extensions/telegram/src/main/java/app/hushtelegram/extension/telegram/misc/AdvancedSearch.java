/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Operators, patterns and exact words in Telegram's message search (#139): {@code from:@name},
 * {@code type:photo}, {@code ext:pdf}, {@code after:2026-01-31}, {@code before:2026-02-28},
 * {@code -word} and {@code "exact phrase"}, with a Regex and a Match case button in the search bar
 * of a chat and of the chat list.
 *
 * <p>Telegram builds its own request for whatever is in the bar, and that request is where this
 * comes in, on its way out. What the server can look for goes in the request: the words, one
 * sender inside a chat together with one kind of media, and the dates. When that's all there is,
 * Telegram's paging runs on it unchanged. The rest is picked on the phone, by
 * {@link SearchSession}, out of the server's answers and the messages stored here. A search
 * without any of this never comes near it, and one that fails goes out as Telegram made it.
 */
public final class AdvancedSearch {
    private static final String FAMILY = FamilyNames.DISABLE_DRAFT_PREVIEWS;
    static final String REWRITTEN = "search sent with its operators as filters";
    static final String PICKED = "search page picked on the phone";
    static final String REFUSED = "search pattern turned down";
    /** Searches that can still be scrolled further: a chat's, the group it grew from and the chat list's. */
    private static final int SESSIONS = 4;

    /** One thread, so a search's pages come one after another. It ends when there's nothing to look for. */
    static volatile Executor worker = worker();
    /** The newest search of each kind. */
    private static final ConcurrentHashMap<String, Object> TURNS = new ConcurrentHashMap<>();
    /** Only used by the worker. */
    private static final Map<String, SearchSession> KEPT = new LinkedHashMap<String, SearchSession>(8, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, SearchSession> eldest) {
            return size() > SESSIONS;
        }
    };

    private AdvancedSearch() {}

    private static Executor worker() {
        ThreadPoolExecutor one = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), task -> {
            Thread thread = new Thread(task, "HushTelegram search");
            thread.setDaemon(true);
            return thread;
        });
        one.allowCoreThreadTimeOut(true);
        return one;
    }

    /**
     * In front of every request Telegram sends. True takes this one: its search is worked out here
     * and its callback gets the answer.
     *
     * @param manager  Telegram's connection for one account
     * @param delegate the request's callback
     */
    public static boolean takes(Object manager, Object request, Object delegate) {
        try {
            if (request == null || delegate == null || !SearchHost.searches(request)) return false;
            if (SearchHost.ours(request) || !on()) return false;
            SearchBar.Typed typed = SearchBar.typed(SearchHost.text(request));
            SearchQuery query = SearchQuery.parse(typed.text, typed.regex, typed.cased);
            if (!query.active()) return false;
            SearchHost host = SearchHost.of(manager, request);
            if (!host.plain()) return false;
            String kind = host.kind();
            Object turn = new Object();
            TURNS.put(kind, turn);
            worker.execute(() -> run(host, query, delegate, () -> TURNS.get(kind) != turn));
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "search request", failure);
            return false;
        }
    }

    static void run(SearchSession.Host host, SearchQuery query, Object delegate, SearchSession.Stopped stopped) {
        try {
            if (query.fault != SearchQuery.Fault.NONE) {
                HookStatus.counted(FAMILY, REFUSED);
                SearchBar.refused(query);
                nothing(host, delegate);
                return;
            }
            if (stopped.stopped()) {
                // The bar has moved on, and Telegram drops an answer to what it no longer shows.
                nothing(host, delegate);
                return;
            }
            SearchSession.Who who = host.who(query);
            if (host.answers(query, who)) {
                host.pass(query, who, delegate);
                HookStatus.counted(FAMILY, REWRITTEN);
                return;
            }
            String key = host.key() + '|' + query.regex + query.cased;
            SearchSession session = host.offset() == 0 ? null : KEPT.get(key);
            if (session == null) KEPT.put(key, session = new SearchSession(key, query, who, host.global()));
            session.serve(host, delegate, stopped);
            HookStatus.counted(FAMILY, PICKED);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "search", failure);
            try {
                host.pass(null, null, delegate);
            } catch (Throwable again) {
                HookStatus.threw(FAMILY, "search sent as it was", again);
            }
        }
    }

    private static void nothing(SearchSession.Host host, Object delegate) throws Exception {
        host.answer(delegate, Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap(), 0);
    }

    /**
     * In a chat's {@code createView}, right after Telegram gives its search bar a hint.
     *
     * @param item the top bar button the search field belongs to
     */
    public static void inChat(Object item) {
        try {
            if (on()) SearchBar.inChat(item);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "search buttons in a chat", failure);
        }
    }

    /** With the chat list's top bar, once it's made. The search bar is a neighbor of it and comes later. */
    public static void onChatList(View bar) {
        try {
            if (bar != null) SearchBar.onChatList(bar);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "search buttons on the chat list", failure);
        }
    }

    static boolean on() {
        HookStatus.invoked(FAMILY);
        try {
            return Utils.settingsReady() && Settings.ADVANCED_SEARCH.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "advanced search switch read", failure);
            return false;
        }
    }

    /** For tests. */
    static void forget() {
        KEPT.clear();
        TURNS.clear();
    }
}
