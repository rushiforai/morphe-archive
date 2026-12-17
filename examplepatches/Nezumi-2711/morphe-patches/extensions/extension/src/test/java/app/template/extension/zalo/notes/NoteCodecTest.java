package app.template.extension.zalo.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import app.template.extension.zalo.chat.richtext.RichTextConfig;
import app.template.extension.zalo.chat.richtext.RichTextParser;
import app.template.extension.zalo.chat.richtext.RichTextRun;
import app.template.extension.zalo.chat.richtext.RichTextRun.Kind;
import app.template.extension.zalo.chat.richtext.RichTextSerializer;

public class NoteCodecTest {
    @Test
    public void keyJoinsAccountAndUidAndSplitsBack() {
        assertEquals("123:456", NoteCodec.key("123", "456"));
        assertEquals("123:group_789", NoteCodec.key("123", "group_789"));
        assertEquals("123", NoteCodec.accountOf("123:group_789"));
        assertEquals("group_789", NoteCodec.uidOf("123:group_789"));
    }

    @Test
    public void keyNeedsBothIdsAndAColonFreeAccount() {
        assertNull(NoteCodec.key(null, "1"));
        assertNull(NoteCodec.key("", "1"));
        assertNull(NoteCodec.key("1", null));
        assertNull(NoteCodec.key("1", ""));
        assertNull(NoteCodec.key("1:2", "3"));
    }

    @Test
    public void malformedKeysHaveNoParts() {
        for (String key : new String[] { null, "", "abc", ":uid", "account:" }) {
            assertNull(key, NoteCodec.accountOf(key));
            assertNull(key, NoteCodec.uidOf(key));
        }
    }

    @Test
    public void plainNoteRoundTrips() {
        Note note = new Note("hello\nworld", null, 1_765_000_000_000L);
        assertEquals("{\"text\":\"hello\\nworld\",\"updatedAt\":1765000000000}", NoteCodec.encode(note));
        assertEquals(note, NoteCodec.decode(NoteCodec.encode(note)));
    }

    @Test
    public void awkwardCharactersRoundTrip() {
        String text = "quote \" backslash \\ tab \t cr \r nul \u0000 bell \u0007 ls   emoji 😀 vi ồ lone \uD83D end";
        Note note = new Note(text, "{\"styles\":[{\"start\":0,\"len\":4,\"st\":\"b\"}],\"ver\":0}", 42L);
        String stored = NoteCodec.encode(note);
        // Nothing the XML preferences file cannot hold: no control characters and no raw surrogates.
        for (char c : stored.toCharArray()) {
            assertTrue("raw char " + (int) c, c >= 0x20 && !(c >= 0xD800 && c <= 0xDFFF) && c != 0x2028);
        }
        assertEquals(note, NoteCodec.decode(stored));
    }

    @Test
    public void garbageDecodesToNull() {
        assertNull(NoteCodec.decode(null));
        assertNull(NoteCodec.decode(""));
        assertNull(NoteCodec.decode("not json"));
        assertNull(NoteCodec.decode("[]"));
        assertNull(NoteCodec.decode("{\"text\":1,\"updatedAt\":1}"));
        assertNull(NoteCodec.decode("{\"text\":\"x\"}"));
        assertNull(NoteCodec.decode("{\"text\":\"x\",\"updatedAt\":-1}"));
        assertNull(NoteCodec.decode("{\"text\":\"x\",\"styles\":5,\"updatedAt\":1}"));
    }

    @Test
    public void styledNoteSurvivesTheRichTextSerializerAndParser() {
        String text = "Title\nitem one\nitem two";
        List<RichTextRun> runs = new ArrayList<>(Arrays.asList(
            new RichTextRun(0, 5, Kind.BOLD),
            new RichTextRun(0, 5, Kind.SIZE, 20),
            new RichTextRun(6, 14, Kind.ITALIC),
            new RichTextRun(6, 22, Kind.LIST, RichTextRun.LIST_BULLET),
            new RichTextRun(15, 23, Kind.COLOR, 0xDB342E),
            new RichTextRun(15, 23, Kind.UNDERLINE)));
        String styles = RichTextSerializer.serialize(text, runs, RichTextConfig.DEFAULT);
        assertNotNull(styles);
        Note stored = NoteCodec.decode(NoteCodec.encode(new Note(text, styles, 7L)));
        assertNotNull(stored);
        assertEquals(text, stored.text);
        assertEquals(styles, stored.styles);
        // Parsing what was stored and serializing it again gives the same params: nothing is lost in the store.
        List<RichTextRun> parsed = RichTextParser.parse(stored.styles, stored.text);
        assertEquals(styles, RichTextSerializer.serialize(stored.text, parsed, RichTextConfig.DEFAULT));
    }
}
