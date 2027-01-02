package app.lowmist.extension.telegramx.restrictions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.TdApi;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class MessageCopierTest {

    private final List<TdApi.File> copied = new ArrayList<>();

    private MessageCopier copier(boolean removeCaption) {
        return new MessageCopier((file, name) -> {
            copied.add(file);
            return new TdApi.InputFileLocal("copy/" + name);
        }, removeCaption);
    }

    private static TdApi.FormattedText text(String text) {
        return new TdApi.FormattedText(text, new TdApi.TextEntity[0]);
    }

    private static TdApi.PhotoSize size(TdApi.File file, int width, int height) {
        TdApi.PhotoSize size = new TdApi.PhotoSize();
        size.photo = file;
        size.width = width;
        size.height = height;
        return size;
    }

    private static TdApi.MessagePhoto photo(TdApi.PhotoSize... sizes) {
        TdApi.MessagePhoto message = new TdApi.MessagePhoto();
        message.photo = new TdApi.Photo();
        message.photo.sizes = sizes;
        message.caption = text("Caption");
        message.hasSpoiler = true;
        return message;
    }

    @Test
    public void photoUsesTheLargestSize() throws Exception {
        TdApi.File small = new TdApi.File();
        TdApi.File large = new TdApi.File();
        TdApi.MessagePhoto message = photo(size(small, 90, 90), size(large, 1280, 720), size(small, 320, 180));

        TdApi.InputMessagePhoto copy = (TdApi.InputMessagePhoto) copier(false).copy(message);

        assertEquals(1, copied.size());
        assertSame(large, copied.get(0));
        assertEquals(1280, copy.photo.width);
        assertEquals("Caption", copy.caption.text);
        assertTrue(copy.hasSpoiler);
    }

    @Test
    public void captionIsRemovedIfAsked() throws Exception {
        TdApi.MessagePhoto message = photo(size(new TdApi.File(), 1, 1));
        assertEquals("", ((TdApi.InputMessagePhoto) copier(true).copy(message)).caption.text);
    }

    @Test
    public void textIsNotACaption() throws Exception {
        TdApi.MessageText message = new TdApi.MessageText(text("Hello"), null, null);
        assertEquals("Hello", ((TdApi.InputMessageText) copier(true).copy(message)).text.text);
    }

    @Test
    public void otherMessagesAreNotCopied() throws Exception {
        TdApi.MessageContent paid = new TdApi.MessagePaidMedia();
        assertFalse(MessageCopier.canCopy(paid));
        assertNull(copier(false).copy(paid));
    }
}
