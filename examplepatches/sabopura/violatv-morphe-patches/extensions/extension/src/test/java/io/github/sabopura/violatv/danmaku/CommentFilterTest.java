package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Unit tests for danmaku comment filtering (all, text-only, and emotes/emojis-only). */
public class CommentFilterTest {
    private static Line textLine(String text) {
        Line line = new Line(false);
        line.piece(text, null);
        return line;
    }

    private static Line emoteOnlyLine() {
        Line line = new Line(true);
        line.piece("Kappa", "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0");
        line.piece(" ", null);
        line.piece("Pog", "https://cdn.betterttv.net/emote/1/2x");
        return line;
    }

    private static Line mixedLine() {
        Line line = new Line(true);
        line.piece("nice ", null);
        line.piece("Pog", "https://cdn.betterttv.net/emote/1/2x");
        line.piece(" play 🔥", null);
        return line;
    }

    @Test
    public void allAndUnknownModesReturnOriginal() {
        Line line = mixedLine();
        assertNull(CommentFilter.apply(null, CommentFilter.ALL));
        assertSame(line, CommentFilter.apply(line, null));
        assertSame(line, CommentFilter.apply(line, CommentFilter.ALL));
        assertSame(line, CommentFilter.apply(line, "unknown"));
        assertNull(CommentFilter.preview(null, CommentFilter.ALL));
        assertEquals("hi 🔥", CommentFilter.preview("hi 🔥", null));
        assertEquals("hi 🔥", CommentFilter.preview("hi 🔥", CommentFilter.ALL));
        assertEquals("hi 🔥", CommentFilter.preview("hi 🔥", "unknown"));
    }

    @Test
    public void textOnlyStripsCustomAndUnicodeEmojisAndDropsEmpty() {
        Line stripped = CommentFilter.apply(mixedLine(), CommentFilter.TEXT_ONLY);
        assertEquals("nice play", stripped.plain());
        assertEquals(1, stripped.texts.size());
        assertNull(stripped.urls.get(0));

        assertNull(CommentFilter.apply(emoteOnlyLine(), CommentFilter.TEXT_ONLY));
        assertNull(CommentFilter.apply(textLine("😂🔥👍🏽"), CommentFilter.TEXT_ONLY));
        assertNull(CommentFilter.apply(textLine("1️⃣2️⃣#️⃣*️⃣"), CommentFilter.TEXT_ONLY));
        assertEquals("12345", CommentFilter.apply(textLine("12345"), CommentFilter.TEXT_ONLY).plain());
        assertEquals("hello world", CommentFilter.apply(textLine("hello 😂 world"), CommentFilter.TEXT_ONLY).plain());

        assertEquals("nice play", CommentFilter.preview("nice play 🔥", CommentFilter.TEXT_ONLY));
        assertNull(CommentFilter.preview("🔥🎉", CommentFilter.TEXT_ONLY));
    }

    @Test
    public void emojiOnlyKeepsOnlyCustomOrUnicodeEmojiLines() {
        Line emotes = emoteOnlyLine();
        assertSame(emotes, CommentFilter.apply(emotes, CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.apply(mixedLine(), CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.apply(textLine("hello"), CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.apply(textLine("123"), CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.apply(textLine("   "), CommentFilter.EMOJI_ONLY));

        assertTrue(CommentFilter.isEmojiOnly(textLine("😂🔥👍🏽")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("👨‍👩‍👧‍👦")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("🇯🇵")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("1️⃣2️⃣")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("1\u20E3")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("❤️✨")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("\u00A9\uFE0F\u00AE\uFE0F\u2122\uFE0F\u2139\uFE0F\u2194\uFE0F\u21A9\uFE0F\u21AA\uFE0F\u24C2\uFE0F")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("\u231A\u2328\u23CF\u23E9\u23F8\u25AA\u25B6\u25C0\u25FB\u2934\u2B05\u2B1B\u2B50\u2B55\u203C\u2049\u3030\u303D\u3297\u3299\uE000")));
        assertTrue(CommentFilter.isEmojiOnly(textLine("\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC7F")));
        assertFalse(CommentFilter.isEmojiOnly(textLine("\uFE0F")));
        assertFalse(CommentFilter.isEmojiOnly(textLine("草")));
        assertFalse(CommentFilter.isEmojiOnly(textLine("1\uFE0F")));
        assertFalse(CommentFilter.isEmojiOnly(textLine("a\uFE0F")));

        assertEquals("🔥🎉", CommentFilter.preview("🔥🎉", CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.preview("nice play 🔥", CommentFilter.EMOJI_ONLY));
        assertNull(CommentFilter.preview("   ", CommentFilter.EMOJI_ONLY));
    }
}
