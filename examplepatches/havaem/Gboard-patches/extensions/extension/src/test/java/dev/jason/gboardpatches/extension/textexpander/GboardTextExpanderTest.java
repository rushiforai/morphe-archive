package dev.jason.gboardpatches.extension.textexpander;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public final class GboardTextExpanderTest {
    private static final GboardTextExpander.Variables VARIABLES = new GboardTextExpander.Variables() {
        @Override public Calendar now() {
            Calendar now = Calendar.getInstance();
            now.clear();
            now.set(2026, Calendar.NOVEMBER, 27, 9, 30);
            return now;
        }
        @Override public String date(Date when) { return new SimpleDateFormat("dd/MM/yyyy").format(when); }
        @Override public String time(Date when) { return new SimpleDateFormat("HH:mm").format(when); }
        @Override public String clipboard() { return "copied"; }
    };

    @Test
    public void trailingTokenIsTheWordBeforeTheCursor() {
        assertEquals(";addr", GboardTextExpander.trailingToken("Ship to ;addr"));
        assertEquals("brb", GboardTextExpander.trailingToken("brb"));
        assertNull(GboardTextExpander.trailingToken("ends with space "));
        assertNull(GboardTextExpander.trailingToken(""));
        assertNull(GboardTextExpander.trailingToken(null));
    }

    @Test
    public void renamedShortcutKeepsItsPlaceAndNewOnesGoLast() {
        Map<String, String> shortcuts = new LinkedHashMap<>();
        shortcuts.put("a", "1");
        shortcuts.put("b", "2");
        shortcuts.put("c", "3");
        assertEquals(java.util.List.of("a", "bb", "c"), new java.util.ArrayList<>(
                GboardTextExpanderEditDialog.withShortcut(shortcuts, "b", "bb", "22").keySet()));
        assertEquals("22",
                GboardTextExpanderEditDialog.withShortcut(shortcuts, "b", "bb", "22").get("bb"));
        assertEquals(java.util.List.of("a", "b", "c", "d"), new java.util.ArrayList<>(
                GboardTextExpanderEditDialog.withShortcut(shortcuts, null, "d", "4").keySet()));
        assertEquals("9",
                GboardTextExpanderEditDialog.withShortcut(shortcuts, "a", "a", "9").get("a"));
    }

    @Test
    public void matchingShortcutsArePrefixMatchesIgnoringCase() {
        Map<String, String> shortcuts = new LinkedHashMap<>();
        shortcuts.put("addr", "1 Main St");
        shortcuts.put("Admin", "admin@example.com");
        shortcuts.put("brb", "be right back");
        shortcuts.put(";sig", "Regards");
        assertEquals(java.util.List.of("addr", "Admin"),
                GboardTextExpander.matchingShortcuts(shortcuts, "AD", 3));
        assertEquals(java.util.List.of("addr"),
                GboardTextExpander.matchingShortcuts(shortcuts, "ad", 1));
        assertEquals(java.util.List.of(";sig"),
                GboardTextExpander.matchingShortcuts(shortcuts, ";", 3));
        assertTrue(GboardTextExpander.matchingShortcuts(shortcuts, "a", 3).isEmpty());
        assertTrue(GboardTextExpander.matchingShortcuts(shortcuts, "addrx", 3).isEmpty());
        assertTrue(GboardTextExpander.matchingShortcuts(shortcuts, null, 3).isEmpty());
    }

    @Test
    public void expandReplacesVariablesAndFindsTheCursor() {
        GboardTextExpander.Expansion plain =
                GboardTextExpander.expand("Today {date} {time}: {clipboard}", VARIABLES);
        assertEquals("Today 27/11/2026 09:30: copied", plain.text);
        assertEquals(-1, plain.cursor);

        GboardTextExpander.Expansion cursor = GboardTextExpander.expand("<b>{cursor}</b>", VARIABLES);
        assertEquals("<b></b>", cursor.text);
        assertEquals(3, cursor.cursor);
    }

    @Test
    public void dateAndTimeTakeAShiftAndAFormat() {
        assertEquals("04/12/2026", GboardTextExpander.expand("{date+7d}", VARIABLES).text);
        assertEquals("2026-10", GboardTextExpander.expand("{date-1m:yyyy-MM}", VARIABLES).text);
        assertEquals("11/12/2026", GboardTextExpander.expand("{date+2w}", VARIABLES).text);
        assertEquals("27/11/2027", GboardTextExpander.expand("{date+1y}", VARIABLES).text);
        assertEquals("11:30", GboardTextExpander.expand("{time+2h}", VARIABLES).text);
        assertEquals("10:00", GboardTextExpander.expand("{time+30min:HH:mm}", VARIABLES).text);
        assertEquals("27/11 09:30", GboardTextExpander.expand("{date:dd/MM} {time}", VARIABLES).text);
        // A pattern SimpleDateFormat rejects, or an unknown unit, stays as typed.
        assertEquals("{date:QQ}", GboardTextExpander.expand("{date:QQ}", VARIABLES).text);
        assertEquals("{date+3x}", GboardTextExpander.expand("{date+3x}", VARIABLES).text);
    }

    @Test
    public void appShortcutsWinInTheirAppsOnly() {
        Map<String, String> stored = new LinkedHashMap<>();
        stored.put(";hi", "Hello");
        stored.put(GboardTextExpander.key(";hi", List.of("com.mail", "com.work")), "Dear team");
        stored.put(GboardTextExpander.key(";sig", List.of("com.mail")), "Regards");
        assertEquals(Map.of(";hi", "Hello"), GboardTextExpander.forApp(stored, "com.chat"));
        assertEquals(Map.of(";hi", "Hello"), GboardTextExpander.forApp(stored, null));
        Map<String, String> mail = GboardTextExpander.forApp(stored, "com.mail");
        assertEquals("Dear team", mail.get(";hi"));
        assertEquals("Regards", mail.get(";sig"));
        assertEquals(List.of(";hi", ";sig"), List.copyOf(mail.keySet()));

        String key = GboardTextExpander.key(";hi", List.of("com.mail", "com.work"));
        assertEquals(";hi", GboardTextExpander.name(key));
        assertEquals(Set.of("com.mail", "com.work"), GboardTextExpander.apps(key));
        assertEquals(";hi", GboardTextExpander.key(";hi", List.of()));
        assertTrue(GboardTextExpander.apps(";hi").isEmpty());
        assertEquals(stored, GboardTextExpander.decode(GboardTextExpander.encode(stored)));
    }

    @Test
    public void stripAccentsKeepsPlainLetters() {
        assertEquals("Nguyen Van A", GboardTextExpander.stripAccents("Nguyễn Văn Á"));
        assertEquals("Duong di Da Lat", GboardTextExpander.stripAccents("Đường đi Đà Lạt"));
        assertEquals("Hoa thuy, uy - 123!", GboardTextExpander.stripAccents("Hòa thủy, uỷ - 123!"));
        assertEquals("cafe", GboardTextExpander.stripAccents("café"));
    }

    @Test
    public void unusedVariablesAreNeverRead() {
        GboardTextExpander.Variables failing = new GboardTextExpander.Variables() {
            @Override public Calendar now() { throw new AssertionError(); }
            @Override public String date(Date when) { throw new AssertionError(); }
            @Override public String time(Date when) { throw new AssertionError(); }
            @Override public String clipboard() { throw new AssertionError(); }
        };
        assertEquals("plain", GboardTextExpander.expand("plain", failing).text);
    }

    @Test
    public void shortcutsRoundTripWithEscapedCharacters() {
        Map<String, String> shortcuts = new LinkedHashMap<>();
        shortcuts.put(";addr", "12 Main St\tUnit 3\nCity \\ State");
        shortcuts.put("brb", "be right back");
        Map<String, String> decoded = GboardTextExpander.decode(GboardTextExpander.encode(shortcuts));
        assertEquals(shortcuts, decoded);
        assertEquals(";addr", decoded.keySet().iterator().next());
    }

    @Test
    public void decodeSkipsMalformedLinesAndInvalidShortcuts() {
        Map<String, String> decoded = GboardTextExpander.decode("no tab\n\tempty key\nok\tfine\n");
        assertEquals(1, decoded.size());
        assertEquals("fine", decoded.get("ok"));
    }

    @Test
    public void decodeAcceptsWindowsLineEndings() {
        Map<String, String> decoded = GboardTextExpander.decode("a\tone\r\nb\ttwo\r\n");
        assertEquals("one", decoded.get("a"));
        assertEquals("two", decoded.get("b"));
    }

    @Test
    public void shortcutMustBeOneShortWord() {
        assertTrue(GboardTextExpander.validShortcut(";addr"));
        assertFalse(GboardTextExpander.validShortcut("two words"));
        assertFalse(GboardTextExpander.validShortcut(""));
        assertFalse(GboardTextExpander.validShortcut("x".repeat(33)));
    }

    @Test
    public void wrapCloseMatchesOpeningMarksOnly() {
        assertEquals(")", GboardTextExpander.wrapClose("("));
        assertEquals("\"", GboardTextExpander.wrapClose("\""));
        assertEquals("*", GboardTextExpander.wrapClose("*"));
        assertEquals("”", GboardTextExpander.wrapClose("“"));
        assertNull(GboardTextExpander.wrapClose("a"));
        assertNull(GboardTextExpander.wrapClose(")"));
        assertNull(GboardTextExpander.wrapClose("(("));
        assertNull(GboardTextExpander.wrapClose(null));
    }
}
