package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ChatOptionsTest {
    @Test
    public void autoCollapseLabels() {
        int[] choices = ChatOptions.HEADER_AUTO_COLLAPSE_CHOICES;
        assertEquals(ChatOptions.HEADER_NEVER_COLLAPSE, choices[choices.length - 1]);
        assertEquals("Không thu gọn", ChatOptions.headerAutoCollapseLabel(ChatOptions.HEADER_NEVER_COLLAPSE, true));
        assertEquals("Never collapse", ChatOptions.headerAutoCollapseLabel(ChatOptions.HEADER_NEVER_COLLAPSE, false));
        assertEquals("Sau 5 giây", ChatOptions.headerAutoCollapseLabel(5000, true));
    }
}
