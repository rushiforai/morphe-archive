package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.Test;

public class KeepDeletedMessagesPatchTest {

    @Test
    public void markMovesTheFormatting() {
        TdApi.FormattedText text = new TdApi.FormattedText("Hello world", new TdApi.TextEntity[]{
                new TdApi.TextEntity(6, 5, new TdApi.TextEntityTypeBold())
        });
        TdApi.MessageText original = new TdApi.MessageText(text, null, null);

        TdApi.FormattedText marked = ((TdApi.MessageText) KeepDeletedMessagesPatch.markAsDeleted(original)).text;

        assertTrue(marked.text.endsWith("Hello world"));
        TdApi.TextEntity bold = marked.entities[0];
        assertEquals("world", marked.text.substring(bold.offset, bold.offset + bold.length));

        // The app still uses the original.
        assertEquals("Hello world", original.text.text);
        assertEquals(6, original.text.entities[0].offset);
    }

    @Test
    public void contentWithoutTextIsNotKept() {
        assertNull(KeepDeletedMessagesPatch.markAsDeleted(new TdApi.MessageSticker()));
    }
}
