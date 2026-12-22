/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class SaveToPlaylistFilterTest {

    private static final String ROW_ELEMENT = "toggleable_list_item.list_item";
    private static final String PAGE = "add_to_playlist";

    /**
     * A row as the menu has it: the element, a few field bytes, the name as a string field, then the label.
     */
    private static byte[] row(String element, String page, String name, String label) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        writeText(buffer, element);
        buffer.write(0x12);
        buffer.write(0x0A);

        final int length = name.getBytes(StandardCharsets.UTF_8).length;
        if (length > 0x7F) {
            buffer.write((length & 0x7F) | 0x80);
            buffer.write(length >> 7);
        } else {
            buffer.write(length);
        }
        writeText(buffer, name);

        writeText(buffer, page);
        writeText(buffer, label);
        return buffer.toByteArray();
    }

    private static void writeText(ByteArrayOutputStream buffer, String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        buffer.write(bytes, 0, bytes.length);
    }

    private static String nameOf(String name) {
        return SaveToPlaylistFilter.getPlaylistRowName(
                row(ROW_ELEMENT, PAGE, name, name + ", Private, Not selected"));
    }

    @Test
    public void readsTheNameOfAPlaylistRow() {
        assertEquals("Watch later", nameOf("Watch later"));
        assertEquals("Rock, Pop, and more", nameOf("Rock, Pop, and more"));
        assertEquals("Música 日本語 🎵", nameOf("Música 日本語 🎵"));
    }

    @Test
    public void readsANameLongerThanOneLengthByte() {
        String name = "名".repeat(50); // 150 bytes.

        assertEquals(name, nameOf(name));
    }

    @Test
    public void ignoresOtherToggleableRows() {
        assertNull(SaveToPlaylistFilter.getPlaylistRowName(
                row(ROW_ELEMENT, "captions_menu", "English", "English, Not selected")));
        assertNull(SaveToPlaylistFilter.getPlaylistRowName(
                row("another_item.list_item", PAGE, "English", "English, Not selected")));
        assertNull(SaveToPlaylistFilter.getPlaylistRowName(new byte[0]));
    }
}
