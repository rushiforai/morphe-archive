/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringWriter;
import java.time.Instant;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class LocketChatExportTest {
    @Test
    void jsonPreservesUnabridgedTextAndOrdersDeduplicatedMessages() throws Exception {
        String text = "  Tiếng Việt \"🎞\"\nhttps://example.test/\n" + "x".repeat(600);
        DirectMessage direct = new DirectMessage();
        direct.c = text;
        var older = LocketChatExportSource.directMessage(direct);
        var newer = new LocketChatTranscript.Message("new", "friend", Instant.ofEpochSecond(12),
                "newer", "text", null, null, List.of());
        var transcript = new LocketChatTranscript("direct-id", "direct", "", List.of(newer, older, older));
        StringWriter output = new StringWriter();
        transcript.write(output, LocketChatTranscript.Format.JSON);

        JSONObject json = new JSONObject(output.toString());
        assertEquals("direct-id", json.getString("conversationId"));
        assertEquals("direct", json.getString("type"));
        JSONArray messages = json.getJSONArray("messages");
        assertEquals(2, messages.length());
        JSONObject first = messages.getJSONObject(0);
        assertEquals("old", first.getString("id"));
        assertEquals("sender", first.getString("senderId"));
        assertEquals(text, first.getString("text"));
        assertEquals("1970-01-01T00:00:10.000000123Z", first.getString("sentAt"));
        assertEquals("🔥", first.getJSONArray("reactions").getJSONObject(0).getString("emoji"));
        assertEquals("new", messages.getJSONObject(1).getString("id"));
    }

    @Test
    void duplicateMessageIdUsesTheLatestPayloadBeforeSorting() {
        var first = new LocketChatTranscript.Message(
                "same", "sender", Instant.ofEpochSecond(10), "stale", "text", null, null,
                List.of());
        var replacement = new LocketChatTranscript.Message(
                "same", "sender", Instant.ofEpochSecond(20), "edited", "text", null, null,
                List.of());

        var transcript = new LocketChatTranscript("id", "direct", "", List.of(replacement, first));

        assertEquals(1, transcript.messages.size());
        assertEquals("edited", transcript.messages.get(0).text());
        assertEquals(Instant.ofEpochSecond(20), transcript.messages.get(0).sentAt());
    }

    @Test
    void textIncludesGroupMomentReferenceAndReaction() throws Exception {
        var message = LocketChatExportSource.groupMessage(new GroupMessage());
        var transcript = new LocketChatTranscript("group-id", "group", "Bạn bè", List.of(message));
        StringWriter output = new StringWriter();
        transcript.write(output, LocketChatTranscript.Format.TXT);
        String text = output.toString();

        assertTrue(text.contains("Locket Chat · Bạn bè"));
        assertTrue(text.contains("[1970-01-01T00:00:15.250Z] sender: [moment moment-id] Ngày mưa"));
        assertTrue(text.contains("Reaction: 💛 · friend · 1970-01-01T00:00:16Z"));
    }

    @Test
    void paginationWaitsForEveryCursorAndStopsOnlyAtConfirmedEnd() {
        var pagination = new LocketChatExport.Pagination(0);
        assertEquals(LocketChatExport.Pagination.Step.WAIT, pagination.next(page(null, true, false, false, false), 10));
        assertEquals(LocketChatExport.Pagination.Step.MORE, pagination.next(page("page-1", false, true, false, false), 20));
        assertEquals(LocketChatExport.Pagination.Step.WAIT, pagination.next(page("page-1", false, true, false, false), 30));
        assertEquals(LocketChatExport.Pagination.Step.MORE, pagination.next(page("page-2", false, true, false, false), 40));
        assertEquals(LocketChatExport.Pagination.Step.COMPLETE, pagination.next(page("page-2", false, false, true, false), 50));
    }

    @Test
    void paginationRejectsStallsAndUnconfirmedExhaustion() {
        var stalled = new LocketChatExport.Pagination(0);
        stalled.next(page("same", false, true, false, false), 10);
        assertEquals(LocketChatExport.Pagination.Step.FAILED, stalled.next(page("same", false, true, false, false), 30_010));

        var cached = new LocketChatExport.Pagination(0);
        assertEquals(LocketChatExport.Pagination.Step.WAIT, cached.next(page(null, false, false, false, false), 10));
        assertEquals(LocketChatExport.Pagination.Step.FAILED, cached.next(page(null, false, false, false, false), 30_000));

        var failed = new LocketChatExport.Pagination(0);
        assertEquals(LocketChatExport.Pagination.Step.FAILED, failed.next(page(null, false, false, true, true), 10));
    }

    private static LocketChatExportSource.Page page(String cursor, boolean loading, boolean more,
            boolean complete, boolean failed) {
        return new LocketChatExportSource.Page("id", "", List.of(), cursor, loading, more, complete, failed);
    }

    public static final class DirectMessage {
        public String a = "old";
        public String b = "sender";
        public String c;
        public Timestamp d = new Timestamp();
        public String f;
        public String g;
        public List<DirectReaction> h = List.of(new DirectReaction());
        public Object i;
        public boolean j;
    }

    public static final class Timestamp {
        public long a = 10;
        public int b = 123;
    }

    public static final class DirectReaction {
        public String a = "reactor";
        public String b = "🔥";
        public Timestamp c = new Timestamp();
    }

    public static final class GroupMessage {
        public String a = "message";
        public String b = "sender";
        public String c = "Ngày mưa";
        public long d = 15_250;
        public boolean f;
        public String g = "moment-id";
        public List<GroupReaction> i = List.of(new GroupReaction());
    }

    public static final class GroupReaction {
        public String a = "friend";
        public String b = "💛";
        public long c = 16_000;
    }
}
