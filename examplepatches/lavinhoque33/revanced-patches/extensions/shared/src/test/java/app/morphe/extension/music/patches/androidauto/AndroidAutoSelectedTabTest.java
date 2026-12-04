/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.androidauto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.CodedOutputStream;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** A phone page can list several tabs; the selected tab holds the page that was requested. */
public class AndroidAutoSelectedTabTest {
    private static final int BROWSE_CONTENTS = 9;
    private static final int SINGLE_COLUMN_BROWSE = 58_173_949;
    private static final int BROWSE_TABS = 1;
    private static final int TAB = 58_174_010;
    private static final int TAB_CONTENTS = 4;
    private static final int TAB_SELECTED = 3;
    private static final int SECTION_LIST = 49_399_797;
    private static final int SECTION_TEXT = 1;

    private static byte[] join(byte[]... fields) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (byte[] field : fields) bytes.write(field, 0, field.length);
        return bytes.toByteArray();
    }

    private static byte[] msg(int field, byte[]... fields) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CodedOutputStream output = CodedOutputStream.newInstance(bytes);
            output.writeByteArray(field, join(fields));
            output.flush();
        } catch (IOException ex) {
            throw new AssertionError(ex);
        }
        return bytes.toByteArray();
    }

    private static byte[] text(int field, String value) {
        return msg(field, value.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] selected(int field) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CodedOutputStream output = CodedOutputStream.newInstance(bytes);
            output.writeBool(field, true);
            output.flush();
        } catch (IOException ex) {
            throw new AssertionError(ex);
        }
        return bytes.toByteArray();
    }

    private static byte[] tab(String sectionText, boolean isSelected) {
        byte[] contents = msg(TAB_CONTENTS, msg(SECTION_LIST, text(SECTION_TEXT, sectionText)));
        return msg(BROWSE_TABS, msg(TAB, isSelected ? join(contents, selected(TAB_SELECTED)) : contents));
    }

    private static byte[] tabWithoutSections() {
        return msg(BROWSE_TABS, msg(TAB, msg(TAB_CONTENTS, text(2, "not a section list"))));
    }

    private static byte[] page(byte[]... tabs) {
        return msg(BROWSE_CONTENTS, msg(SINGLE_COLUMN_BROWSE, join(tabs)));
    }

    private static String sectionText(byte[] response) {
        return AndroidAutoBrowseResponseParser.sectionList(response).stringField(SECTION_TEXT);
    }

    @Test public void selectedTabIsUsedInsteadOfTheFirstTab() {
        assertEquals("second", sectionText(page(tab("first", false), tab("second", true))));
    }

    @Test public void firstTabWithSectionsIsUsedWhenNoTabIsSelected() {
        assertEquals("first", sectionText(page(tabWithoutSections(), tab("first", false), tab("second", false))));
    }

    @Test public void firstOfSeveralSelectedTabsIsUsed() {
        assertEquals("first", sectionText(page(tab("first", true), tab("second", true))));
    }

    @Test public void selectedTabWithoutSectionsIsSkipped() {
        byte[] selectedWithoutSections = msg(BROWSE_TABS,
                msg(TAB, join(msg(TAB_CONTENTS, text(2, "other")), selected(TAB_SELECTED))));
        assertEquals("first", sectionText(page(tab("first", false), selectedWithoutSections)));
    }

    @Test public void pageWithoutSectionsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> sectionText(page(tabWithoutSections())));
    }
}
