/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import okhttp3.Request;
import okhttp3.Response;

/** App replies the web session can answer instead. */
enum WebFallbackRule {
    /** Reddit's "blocked by network security" page for a legacy endpoint. */
    BLOCKED {
        @Override
        boolean matches(Request request, Response response) {
            if (response.code() != 403) return false;
            String type = response.header("Content-Type");
            return (type == null || type.startsWith("text/html")) && peek(response).contains(BLOCKED_MARKER);
        }

        @Override
        boolean canRace(Request request) { return false; }
    },
    /**
     * Reddit's API can fail with 500 on a message list holding a chat message while its website lists
     * it.
     */
    MESSAGE_LIST {
        @Override
        boolean matches(Request request, Response response) {
            return response.code() == 500 && isChatSection(request);
        }

        @Override
        boolean canRace(Request request) {
            return isChatSection(request) && Collections.disjoint(request.url().queryParameterNames(), NON_INTERACTIVE);
        }
    };

    private static final String BLOCKED_MARKER = "blocked by network security";
    private static final long PEEK_BYTES = 512 * 1024;
    private static final Pattern INBOX_PATH = Pattern.compile("/message/(inbox|unread|messages|sent)(\\.json)?/?");
    private static final Pattern SENT_PATH = Pattern.compile("/message/sent(\\.json)?/?");
    private static final List<String> NON_INTERACTIVE = Arrays.asList("mark", "after", "before", "mid", "count");

    abstract boolean matches(Request request, Response response);

    abstract boolean canRace(Request request);

    static WebFallbackRule raceRule(Request request) {
        if (!RedditWeb.OAUTH_HOST.equals(request.url().host())) return null;
        for (WebFallbackRule rule : values()) {
            if (rule.canRace(request)) return rule;
        }
        return null;
    }

    static boolean isInboxListing(Request request) {
        return RedditWeb.OAUTH_HOST.equals(request.url().host()) && "GET".equals(request.method())
                && INBOX_PATH.matcher(request.url().encodedPath()).matches();
    }

    static boolean isChatSection(Request request) {
        return isInboxListing(request) && !SENT_PATH.matcher(request.url().encodedPath()).matches();
    }

    /** The rule [response] falls under, or null when it is the app's to keep. */
    static WebFallbackRule of(Request request, Response response) {
        if (!RedditWeb.OAUTH_HOST.equals(request.url().host())) return null;
        for (WebFallbackRule rule : values()) {
            if (rule.matches(request, response)) return rule;
        }
        return null;
    }

    private static String peek(Response response) {
        if (response.body() == null) return "";
        try {
            return response.peekBody(PEEK_BYTES).string();
        } catch (IOException error) {
            return "";
        }
    }
}
