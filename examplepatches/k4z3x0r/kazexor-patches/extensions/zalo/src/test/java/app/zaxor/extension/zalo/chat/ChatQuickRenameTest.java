package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ChatQuickRenameTest {
    @Test
    public void sanitizesControlCharsTrimsAndCapsNicknameLength() {
        assertEquals("", ChatQuickRename.sanitizeNickname(null));
        assertEquals("", ChatQuickRename.sanitizeNickname("   "));
        assertEquals("Anh Minh", ChatQuickRename.sanitizeNickname("  Anh\nMinh\t  "));
        assertEquals("Boss", ChatQuickRename.sanitizeNickname("Bo\u0000ss\u0007\u0085\u202E"));
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 80; i++) longName.append('A');
        assertEquals(ChatQuickRename.MAX_NICKNAME_LENGTH, ChatQuickRename.sanitizeNickname(longName.toString()).length());
        // 63 'A' + 1 emoji (2 UTF-16 code units = 65 total) must drop trailing high surrogate cleanly -> length 63!
        StringBuilder emojiEdge = new StringBuilder();
        for (int i = 0; i < 63; i++) emojiEdge.append('A');
        emojiEdge.append("\uD83D\uDE00");
        assertEquals(63, ChatQuickRename.sanitizeNickname(emojiEdge.toString()).length());
    }
}
