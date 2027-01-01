package app.template.extension.zalo.translate;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class ChatLanguageTest {
    @Test
    public void onlyAnOfferedLanguageReplacesTheUsualOne() {
        assertEquals("ja", TranslateSettings.firstOffered("ja", "vi"));
        assertEquals("vi", TranslateSettings.firstOffered(null, "vi"));
        assertEquals("vi", TranslateSettings.firstOffered("xx", "vi"));
    }

    /** Switching chats within the gathering time must not translate one chat into the other's language. */
    @Test
    public void waitingMessagesKeepTheirChatAndLanguage() {
        MessageTranslator.Item first = item("a", "ja");
        MessageTranslator.Item other = item("group_b", "de");
        MessageTranslator.Item second = item("a", "ja");
        MessageTranslator.Item changed = item("a", "en");
        List<List<MessageTranslator.Item>> groups = MessageTranslator.byChatAndTarget(Arrays.asList(first, other, second, changed));
        assertEquals(Arrays.asList(Arrays.asList(first, second), Arrays.asList(other), Arrays.asList(changed)), groups);
    }

    private static MessageTranslator.Item item(String chatId, String target) {
        return new MessageTranslator.Item(null, null, chatId, "text", target);
    }
}
