package app.lowmist.extension.telegramx.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.Test;

public class RevealSpoilersPatchTest {

    @Test
    public void onlySpoilersAreRemoved() {
        TdApi.MessagePhoto message = new TdApi.MessagePhoto();
        message.hasSpoiler = true;
        message.caption = new TdApi.FormattedText("Hello world", new TdApi.TextEntity[]{
                new TdApi.TextEntity(0, 5, new TdApi.TextEntityTypeBold()),
                new TdApi.TextEntity(6, 5, new TdApi.TextEntityTypeSpoiler())
        });

        RevealSpoilersPatch.reveal(message);

        assertFalse(message.hasSpoiler);
        assertEquals(1, message.caption.entities.length);
        assertTrue(message.caption.entities[0].type instanceof TdApi.TextEntityTypeBold);
    }
}
