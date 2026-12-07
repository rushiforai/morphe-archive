package app.zaxor.extension.zalo.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class ChatTextColorTest {
    @Test
    public void parsesAndFormatsHexColorsCleanly() {
        assertEquals(0xFFFF5500, ChatTextColor.parseHexColor("#ff5500"));
        assertEquals(0xFF00BFA5, ChatTextColor.parseHexColor("00BFA5"));
        assertEquals(0xFF112233, ChatTextColor.parseHexColor("  #112233 "));
        assertEquals(0, ChatTextColor.parseHexColor(""));
        assertEquals(0, ChatTextColor.parseHexColor(null));
        assertEquals(0, ChatTextColor.parseHexColor("#FFF"));
        assertEquals(0, ChatTextColor.parseHexColor("#GGGGGG"));
        assertEquals(0, ChatTextColor.parseHexColor("#1234567"));

        assertEquals("#FF5500", ChatTextColor.formatHex(0xFFFF5500));
        assertEquals("#000001", ChatTextColor.formatHex(0x00000001));
        assertEquals("", ChatTextColor.formatHex(0));
    }

    @Test
    public void resolvesOutgoingIncomingAndLinkColorsWhileRespectingDimmedState() {
        assertEquals(0, ChatTextColor.resolveBubbleTextColor(false, false, true, 0xFFFF0000, 0xFF00FF00));
        assertEquals(0, ChatTextColor.resolveBubbleTextColor(true, true, true, 0xFFFF0000, 0xFF00FF00));
        assertEquals(0, ChatTextColor.resolveBubbleTextColor(true, true, false, 0xFFFF0000, 0xFF00FF00));
        assertEquals(0xFFFF0000, ChatTextColor.resolveBubbleTextColor(true, false, true, 0x00FF0000, 0x0000FF00));
        assertEquals(0xFF00FF00, ChatTextColor.resolveBubbleTextColor(true, false, false, 0x00FF0000, 0x0000FF00));
        assertEquals(0, ChatTextColor.resolveBubbleTextColor(true, false, true, 0, 0xFF00FF00));
        assertEquals(0, ChatTextColor.resolveBubbleTextColor(true, false, false, 0xFFFF0000, 0));

        assertEquals(0, ChatTextColor.resolveBubbleLinkColor(false, false, 0xFF00B0FF));
        assertEquals(0, ChatTextColor.resolveBubbleLinkColor(true, true, 0xFF00B0FF));
        assertEquals(0xFF00B0FF, ChatTextColor.resolveBubbleLinkColor(true, false, 0x0000B0FF));
        assertEquals(0, ChatTextColor.resolveBubbleLinkColor(true, false, 0));

        assertEquals(0, ChatTextColor.resolveBubbleBgColor(false, true, 0xFF1A3A5C, 0xFF22262C));
        assertEquals(0, ChatTextColor.resolveBubbleBgColor(false, false, 0xFF1A3A5C, 0xFF22262C));
        assertEquals(0xFF1A3A5C, ChatTextColor.resolveBubbleBgColor(true, true, 0x001A3A5C, 0x0022262C));
        assertEquals(0xFF22262C, ChatTextColor.resolveBubbleBgColor(true, false, 0x001A3A5C, 0x0022262C));
        assertEquals(0, ChatTextColor.resolveBubbleBgColor(true, true, 0, 0xFF22262C));
        assertEquals(0, ChatTextColor.resolveBubbleBgColor(true, false, 0xFF1A3A5C, 0));

        assertEquals(0, ChatTextColor.ensureOpaque(0));
        assertEquals(0xFF123456, ChatTextColor.ensureOpaque(0x00123456));
        assertEquals(0xFF123456, ChatTextColor.ensureOpaque(0x80123456));
        assertTrue(ChatTextColor.isTransparentFill(0));
        assertTrue(ChatTextColor.isTransparentFill(0x00FFFFFF));
        assertFalse(ChatTextColor.isTransparentFill(0x01000000));
        assertFalse(ChatTextColor.isTransparentFill(0xFF000000));
    }

    @Test
    public void presetPaletteHas12UniqueOpaqueNamedColors() {
        assertEquals(12, ChatTextColor.PRESET_COLORS.length);
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < ChatTextColor.PRESET_COLORS.length; i++) {
            int color = ChatTextColor.PRESET_COLORS[i];
            assertEquals("preset must be opaque", 0xFF000000, color & 0xFF000000);
            assertTrue("duplicate preset color", seen.add(color));
            assertFalse(ChatTextColor.presetName(i, true).isEmpty());
            assertFalse(ChatTextColor.presetName(i, false).isEmpty());
        }
    }
}
