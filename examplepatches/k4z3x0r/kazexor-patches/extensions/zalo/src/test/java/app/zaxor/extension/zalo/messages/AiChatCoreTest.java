/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class AiChatCoreTest {
    @Test
    public void mentionNeedsAStandaloneTag() {
        for (String yes : new String[] { "@ai hi", "hỏi @AI cái", "Nam: @ai, giúp", "(@ai)" }) {
            assertTrue(yes, AiChatCore.mentionsAi(yes));
        }
        for (String no : new String[] { null, "", "ai do", "@aii", "mail@ai.vn", "x@ai", "@@ai" }) {
            assertFalse(String.valueOf(no), AiChatCore.mentionsAi(no));
        }
    }

    @Test
    public void modeDecidesTrigger() {
        assertFalse(AiChatCore.triggers(AiChatCore.MODE_OFF, "@ai hi"));
        assertTrue(AiChatCore.triggers(AiChatCore.MODE_MENTION, "@ai hi"));
        assertFalse(AiChatCore.triggers(AiChatCore.MODE_MENTION, "hi"));
        assertTrue(AiChatCore.triggers(AiChatCore.MODE_ALWAYS, "hi"));
        assertFalse(AiChatCore.triggers(AiChatCore.MODE_ALWAYS, "  "));
    }

    @Test
    public void limiterBlocksBurstsRepeatsAndEchoes() {
        AiChatCore.Limiter limiter = new AiChatCore.Limiter();
        assertTrue(limiter.acquire("a", "one", 100_000));
        assertFalse("still in flight", limiter.acquire("a", "two", 200_000));
        limiter.release("a", "reply one");
        assertFalse("same notification again", limiter.acquire("a", "one", 200_000));
        assertFalse("our own reply", limiter.acquire("a", "reply one", 200_000));
        assertFalse("our own reply, prefixed", limiter.acquire("a", "Bạn: reply one", 200_000));
        assertFalse("too soon", limiter.acquire("a", "two", 101_000));
        assertTrue(limiter.acquire("a", "two", 200_000));
        assertTrue("other chat is independent", limiter.acquire("b", "one", 200_000));
    }

    @Test
    public void limiterCapsRepliesPerHour() {
        AiChatCore.Limiter limiter = new AiChatCore.Limiter();
        for (int i = 0; i < AiChatCore.MAX_PER_HOUR; i++) {
            assertTrue(limiter.acquire("a", "m" + i, i * 10_000L));
            limiter.release("a", "r" + i);
        }
        assertFalse(limiter.acquire("a", "over", AiChatCore.MAX_PER_HOUR * 10_000L));
        assertTrue(limiter.acquire("a", "later", 4_000_000L));
    }

    @Test
    public void onlyHttpsOrLoopbackHttp() {
        assertEquals("https://x.test/v1/chat/completions", AiChatCore.endpoint(" https://x.test/v1/ "));
        assertEquals("http://localhost:8080/v1/chat/completions", AiChatCore.endpoint("http://localhost:8080/v1"));
        assertEquals("http://127.0.0.1:1/chat/completions", AiChatCore.endpoint("http://127.0.0.1:1"));
        assertNull(AiChatCore.endpoint("http://x.test/v1"));
        assertNull(AiChatCore.endpoint("http://localhost.evil.test/v1"));
        assertNull(AiChatCore.endpoint("ftp://x.test"));
        assertNull(AiChatCore.endpoint(""));
        assertNull(AiChatCore.endpoint(null));
    }

    @Test
    public void requestCarriesPersonaHistoryAndQuotedText() {
        String body = AiChatCore.requestBody("m1", "xưng mình", Arrays.asList(
            new String[] { "user", "trước" }, new String[] { "assistant", "đáp" }), "nói \"a\"\nb");
        assertTrue(body, body.contains("\"model\":\"m1\""));
        assertTrue(body, body.contains("xưng mình"));
        assertTrue(body, body.indexOf("trước") < body.indexOf("đáp"));
        assertTrue(body, body.contains("nói \\\"a\\\"\\nb"));
    }

    @Test
    public void replyParsing() {
        assertEquals("Bằng 5.", AiChatCore.parseReply(
            "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\" Bằng 5. \"}}]}"));
        assertNull(AiChatCore.parseReply("{\"choices\":[]}"));
        assertNull(AiChatCore.parseReply("[{\"error\":{}}]"));
        assertNull(AiChatCore.parseReply("not json"));
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 3000; i++) longText.append('a');
        assertEquals(AiChatCore.MAX_REPLY_CHARS, AiChatCore.parseReply(
            "{\"choices\":[{\"message\":{\"content\":\"" + longText + "\"}}]}").length());
    }

    @Test
    public void errorMessageFromObjectOrArray() {
        assertEquals("billing", AiChatCore.errorMessage("[{\"error\":{\"message\":\"billing\"}}]"));
        assertEquals("nope", AiChatCore.errorMessage("{\"error\":{\"message\":\"nope\"}}"));
        assertEquals("", AiChatCore.errorMessage("<html>"));
    }
}
