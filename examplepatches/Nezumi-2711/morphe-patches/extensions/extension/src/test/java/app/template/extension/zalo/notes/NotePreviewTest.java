package app.template.extension.zalo.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NotePreviewTest {
    @Test
    public void blankTextHasNoPreview() {
        assertEquals("", NotePreview.oneLine(null));
        assertEquals("", NotePreview.oneLine(""));
        assertEquals("", NotePreview.oneLine(" \n\t  \n"));
    }

    @Test
    public void lineBreaksAndRunsOfSpacesBecomeOneSpace() {
        assertEquals("buy milk then call mom", NotePreview.oneLine("  buy   milk\n\nthen\tcall  mom \n"));
    }

    @Test
    public void shortTextIsKeptAsIs() {
        String text = "x".repeat(NotePreview.MAX);
        assertEquals(text, NotePreview.oneLine(text));
    }

    @Test
    public void longTextIsCutWithAnEllipsis() {
        String preview = NotePreview.oneLine("a".repeat(100));
        assertEquals("a".repeat(NotePreview.MAX) + "…", preview);
        assertEquals("hello…", NotePreview.oneLine("hello world", 6));
        assertEquals("hello…", NotePreview.oneLine("hello world", 5));
    }

    @Test
    public void aSurrogatePairIsNeverSplit() {
        String preview = NotePreview.oneLine("ab😀cd", 3);
        assertEquals("ab…", preview);
        assertTrue(Character.isSurrogate("😀".charAt(0)));
    }
}
