/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.shared.SimpleJson;

/** Trigger, rate-limit and OpenAI-compatible wire logic for {@link AiChat}. No Android types. */
final class AiChatCore {
    private AiChatCore() { }

    static final int MODE_OFF = 0;
    static final int MODE_MENTION = 1;
    static final int MODE_ALWAYS = 2;
    static final int MAX_REPLY_CHARS = 2000;
    static final int MAX_PER_HOUR = 30;
    private static final long MIN_GAP_MS = 5_000L;
    private static final long HOUR_MS = 3_600_000L;
    private static final int MAX_RESPONSE_BYTES = 1 << 20;
    private static final Pattern MENTION =
        Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_@.])@ai(?![\\p{L}\\p{N}_])");

    static boolean mentionsAi(String text) {
        return text != null && MENTION.matcher(text).find();
    }

    static boolean triggers(int mode, String text) {
        if (text == null || text.trim().isEmpty()) return false;
        return mode == MODE_ALWAYS || mode == MODE_MENTION && mentionsAi(text);
    }

    /** One reply in flight per chat, spaced and capped per hour, never answering itself. */
    static final class Limiter {
        private static final class State {
            final ArrayDeque<Long> sent = new ArrayDeque<>();
            String lastIncoming, lastReply;
            boolean busy;
        }

        // shortcut: one entry per AI-enabled chat for the process lifetime; chats are enabled by hand.
        private final Map<String, State> chats = new HashMap<>();

        synchronized boolean acquire(String chat, String incoming, long nowMs) {
            State state = chats.get(chat);
            if (state == null) chats.put(chat, state = new State());
            String text = incoming.trim();
            while (!state.sent.isEmpty() && nowMs - state.sent.peekFirst() >= HOUR_MS) state.sent.pollFirst();
            if (state.busy || text.equals(state.lastIncoming) || isEcho(text, state.lastReply)
                    || !state.sent.isEmpty() && nowMs - state.sent.peekLast() < MIN_GAP_MS
                    || state.sent.size() >= MAX_PER_HOUR) return false;
            state.busy = true;
            state.lastIncoming = text;
            state.sent.addLast(nowMs);
            return true;
        }

        /** {@code reply} is null when nothing was sent. */
        synchronized void release(String chat, String reply) {
            State state = chats.get(chat);
            if (state == null) return;
            state.busy = false;
            if (reply != null) state.lastReply = reply.trim();
        }

        synchronized void clear() {
            chats.clear();
        }

        // Zalo re-posts the notification with our reply, sometimes as "Name: reply" or truncated.
        private static boolean isEcho(String text, String reply) {
            if (reply == null) return false;
            return text.equals(reply) || text.endsWith(": " + reply)
                || text.length() >= 40 && reply.startsWith(text.substring(0, 40));
        }
    }

    /** Chat-completions URL, or null unless the base is https (or http on this device). */
    static String endpoint(String base) {
        if (base == null) return null;
        String trimmed = base.trim();
        while (trimmed.endsWith("/")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        try {
            URI uri = URI.create(trimmed);
            String host = uri.getHost();
            if (host == null) return null;
            boolean loopback = host.equals("localhost") || host.equals("127.0.0.1");
            if (!"https".equals(uri.getScheme()) && !("http".equals(uri.getScheme()) && loopback)) return null;
            return trimmed + "/chat/completions";
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    /** {@code history} items are {role, content}, oldest first. */
    static String requestBody(String model, String persona, List<String[]> history, String text) {
        List<Object> messages = new ArrayList<>();
        messages.add(message("system", persona));
        for (String[] turn : history) messages.add(message(turn[0], turn[1]));
        messages.add(message("user", text));
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("model", model);
        root.put("messages", messages);
        return SimpleJson.stringify(root);
    }

    private static Map<String, Object> message(String role, String content) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("role", role);
        map.put("content", content);
        return map;
    }

    static String parseReply(String json) {
        Object choices = field(parse(json), "choices");
        if (!(choices instanceof List) || ((List<?>) choices).isEmpty()) return null;
        Object content = field(field(((List<?>) choices).get(0), "message"), "content");
        if (!(content instanceof String)) return null;
        String reply = ((String) content).trim();
        if (reply.length() > MAX_REPLY_CHARS) reply = reply.substring(0, MAX_REPLY_CHARS);
        return reply.isEmpty() ? null : reply;
    }

    /** Provider error text, or "". Gemini wraps the object in an array. */
    static String errorMessage(String json) {
        Object root = parse(json);
        if (root instanceof List && !((List<?>) root).isEmpty()) root = ((List<?>) root).get(0);
        Object message = field(field(root, "error"), "message");
        return message instanceof String ? (String) message : "";
    }

    private static Object parse(String json) {
        try {
            return SimpleJson.parse(json);
        } catch (SimpleJson.ParseException invalid) {
            return null;
        }
    }

    private static Object field(Object map, String key) {
        return map instanceof Map ? ((Map<?, ?>) map).get(key) : null;
    }

    /** Blocking call; redirects are refused so the key never travels to another host. */
    static String complete(String url, String key, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(60_000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + key);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int status = connection.getResponseCode();
            boolean ok = status == 200;
            String response = read(ok ? connection.getInputStream() : connection.getErrorStream());
            String reply = ok ? parseReply(response) : null;
            if (reply == null) throw new IOException("HTTP " + status + " " + errorMessage(response));
            return reply;
        } finally {
            connection.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int n; (n = stream.read(chunk)) > 0; ) {
                if (out.size() + n > MAX_RESPONSE_BYTES) throw new IOException("response too large");
                out.write(chunk, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
