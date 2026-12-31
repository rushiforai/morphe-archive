package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class ReadOnlyChatTest {
    @Test
    public void theSwitchIsPerAccountAndChat() {
        assertEquals("read_only_chat:1:group_2", ReadOnlyChat.key("1", "group_2"));
        assertNotEquals(ReadOnlyChat.key("1", "2"), ReadOnlyChat.key("3", "2"));
        assertEquals("read_only_chat::2", ReadOnlyChat.key(null, "2"));
    }
}
