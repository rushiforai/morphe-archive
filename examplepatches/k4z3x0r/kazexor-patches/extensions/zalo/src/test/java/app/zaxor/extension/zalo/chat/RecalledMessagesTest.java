package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.ui.ChatAvatarComet;

public class RecalledMessagesTest {

    @Test
    public void formatFooterStringIncludesBadgeAndPadding() {
        assertEquals("02:11  ·  Đã thu hồi ", RecalledMessages.formatFooterString("02:11", "Đã thu hồi"));
        assertEquals("02:11  ·  Recalled ", RecalledMessages.formatFooterString("02:11", "Recalled"));
        assertEquals(" Đã thu hồi ", RecalledMessages.formatFooterString("", "Đã thu hồi"));
        assertEquals(" Recalled ", RecalledMessages.formatFooterString(null, "Recalled"));
    }

    @Test
    public void splitFooterHandlesStandardLegacyAndEmptyPrefix() {
        assertArrayEquals(
            new String[] { "02:11", "Đã thu hồi" },
            RecalledMessages.splitFooter("02:11  ·  Đã thu hồi ", "Đã thu hồi")
        );
        assertArrayEquals(
            new String[] { "14:05", "Recalled" },
            RecalledMessages.splitFooter("14:05 - Recalled", "Recalled")
        );
        assertArrayEquals(
            new String[] { "", "Đã thu hồi" },
            RecalledMessages.splitFooter(" Đã thu hồi ", "Đã thu hồi")
        );
        assertNull(RecalledMessages.splitFooter("02:11", "Đã thu hồi"));
        assertNull(RecalledMessages.splitFooter(null, "Đã thu hồi"));
    }

    @Test
    public void avatarCometColorClampAndLabels() {
        assertEquals(5, ChatAvatarComet.colorCount());
        assertEquals(0, ChatAvatarComet.clampColor(-1));
        assertEquals(0, ChatAvatarComet.clampColor(99));
        assertEquals(4, ChatAvatarComet.clampColor(4));
        assertEquals("Xanh băng", ChatAvatarComet.colorName(0, true));
        assertEquals("Crimson Fire", ChatAvatarComet.colorName(4, false));
        assertTrue(ReadOnlyChats.MENU_ITEM_ID != 0);
    }

    @Test
    public void interceptsOnlyIncomingDeferredDeleteBatchesWhenEnabled() {
        assertTrue(RecalledMessages.shouldInterceptDeferredBatch(true, true, "200", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(false, true, "200", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, false, "200", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, "100", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, "0", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, "", "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, null, "100"));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, "200", ""));
        assertFalse(RecalledMessages.shouldInterceptDeferredBatch(true, true, "200", null));
    }
}
