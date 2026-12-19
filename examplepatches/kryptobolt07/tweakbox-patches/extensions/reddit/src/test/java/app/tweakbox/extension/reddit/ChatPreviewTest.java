package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatPreviewTest {
    @Test public void showsOneLine() {
        assertEquals("first second third", ChatPreview.line("  first\n\nsecond \t third\n"));
        assertEquals("", ChatPreview.line(" \n "));
    }

    @Test public void cutsLongTextWithoutBreakingACharacter() {
        StringBuilder body = new StringBuilder("a");
        for (int i = 0; i < 400; i++) body.append("😀");
        String line = ChatPreview.line(body.toString());
        assertTrue(line.length() <= 160);
        assertFalse(Character.isHighSurrogate(line.charAt(line.length() - 1)));
    }
}
