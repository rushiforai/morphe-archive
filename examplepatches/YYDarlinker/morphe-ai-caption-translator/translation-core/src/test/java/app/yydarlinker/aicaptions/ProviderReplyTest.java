package app.yydarlinker.aicaptions;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class ProviderReplyTest {
    private static final String CONTENT = "{\"block\":\"b\",\"events\":[{\"text\":\"literal <think>\"}]}";

    @Test public void leadingTagsAreRemovedAcrossFragmentsBeforeBothStreamingParsers() throws Exception {
        List<JSONArray> prefixes = new ArrayList<>();
        var reader = new RebuildStream.Reader(prefixes::add);
        for (String chunk : new String[]{" \n<th", "ink>", CONTENT, "</th", "ink>\n<",
                "thought", ">", CONTENT, "</though", "t>\n", CONTENT}) {
            feed(reader, event(new JSONObject().put("content", chunk)) + "\n");
            if (!chunk.equals(CONTENT) || reader.content().isBlank()) assertTrue(prefixes.isEmpty());
        }
        assertEquals(1, prefixes.size());
        assertEquals("literal <think>", prefixes.get(0).getJSONObject(0).getString("text"));
        assertEquals("\n" + CONTENT, reader.response().getJSONArray("choices")
                .getJSONObject(0).getJSONObject("message").getString("content"));
        assertTrue(reader.reply().reasoning());
        assertFalse(reader.reply().unclosed());
    }

    @Test public void mismatchedOpeningTagsRestoreTheOriginalCharacters() throws Exception {
        var reader = new RebuildStream.Reader(null);
        feed(reader, event(new JSONObject().put("content", "  <th")) + "\n");
        feed(reader, event(new JSONObject().put("content", "e next <think>")) + "\n");
        assertEquals("  <the next <think>", reader.reply().content());
        assertFalse(reader.reply().reasoning());
    }

    @Test public void unclosedThoughtCanNeverBeOfferedAsSubtitleJson() throws Exception {
        List<JSONArray> prefixes = new ArrayList<>();
        var reader = new RebuildStream.Reader(prefixes::add);
        feed(reader, event(new JSONObject().put("content", "<thought>" + CONTENT)) + "\n");
        assertTrue(prefixes.isEmpty());
        assertTrue(reader.reply().reasoning());
        assertTrue(reader.reply().unclosed());
        assertEquals("", reader.reply().content());
    }

    @Test public void contentPartsAndIndependentReasoningAreSeparated() throws Exception {
        for (Object empty : List.of(JSONObject.NULL, "", new JSONArray())) {
            var reply = new ProviderReply();
            reply.accept(new JSONObject().put("content", CONTENT).put("reasoning_content", empty)
                    .put("reasoning", empty));
            assertEquals(CONTENT, reply.content());
            assertFalse(reply.reasoning());
        }
        var arrayReply = new ProviderReply();
        arrayReply.accept(new JSONObject().put("content", new JSONArray()
                .put(new JSONObject().put("type", "thinking").put("text", "hidden"))
                .put(new JSONObject().put("type", "text").put("text", "<think>hidden"))
                .put(new JSONObject().put("type", "text").put("text", "</think>" + CONTENT))));
        assertTrue(arrayReply.reasoning());
        assertEquals(CONTENT, arrayReply.content());

        var stream = new RebuildStream.Reader(null);
        feed(stream, event(new JSONObject().put("content", new JSONArray()
                .put(new JSONObject().put("type", "reasoning").put("text", "hidden"))
                .put(new JSONObject().put("type", "text").put("text", CONTENT)))) + "\n");
        assertTrue(stream.reply().reasoning());
        assertEquals(CONTENT, stream.reply().content());

        var independent = new ProviderReply();
        independent.accept(new JSONObject().put("reasoning", new JSONArray().put("hidden")));
        assertTrue(independent.reasoning());
        assertEquals("", independent.content());
    }

    @Test public void usageOnlyEventAtEofUpdatesReasoning() throws Exception {
        var reader = new RebuildStream.Reader(null);
        feed(reader, event(new JSONObject().put("content", CONTENT)) + "\n");
        assertFalse(reader.reply().reasoning());
        feed(reader, "data: " + new JSONObject().put("choices", new JSONArray()).put("usage",
                new JSONObject().put("completion_tokens_details", new JSONObject().put("reasoning_tokens", 5))));
        assertTrue(reader.reply().reasoning());
        assertEquals(CONTENT, reader.reply().content());
    }

    private static String event(JSONObject delta) throws Exception {
        return "data: " + new JSONObject().put("choices", new JSONArray().put(new JSONObject().put("delta", delta)));
    }

    private static void feed(RebuildStream.Reader reader, String chunk) {
        byte[] bytes = chunk.getBytes(StandardCharsets.UTF_8);
        reader.feed(bytes, 0, bytes.length);
    }
}
