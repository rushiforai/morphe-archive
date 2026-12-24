/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SaveStartTimePatchTest {
    @Test
    public void typingGroupsSecondsAndMinutesFromTheRight() {
        assertEquals("", SaveStartTimePatch.formatTyped(":"));
        assertEquals("90", SaveStartTimePatch.formatTyped("90"));
        assertEquals("1:23", SaveStartTimePatch.formatTyped("123"));
        assertEquals("1:23:45", SaveStartTimePatch.formatTyped("12:345"));
        assertEquals("12:34:56", SaveStartTimePatch.formatTyped("1234567"));
        assertNull(SaveStartTimePatch.parseTimestamp(SaveStartTimePatch.formatTyped("161")));
    }


    @Test
    public void secondsMinutesAndHoursAreRead() {
        assertEquals(Long.valueOf(90_000), SaveStartTimePatch.parseTimestamp("90"));
        assertEquals(Long.valueOf(83_000), SaveStartTimePatch.parseTimestamp("1:23"));
        assertEquals(Long.valueOf(83_000), SaveStartTimePatch.parseTimestamp(" 1:23 "));
        assertEquals(Long.valueOf(3_723_000), SaveStartTimePatch.parseTimestamp("1:02:03"));
        assertEquals(Long.valueOf(65_000), SaveStartTimePatch.parseTimestamp("1:5"));
    }

    @Test
    public void onlyTheFirstPartCanBeSixtyOrMore() {
        assertEquals(Long.valueOf(75 * 60_000 + 10_000), SaveStartTimePatch.parseTimestamp("75:10"));
        assertNull(SaveStartTimePatch.parseTimestamp("1:60"));
        assertNull(SaveStartTimePatch.parseTimestamp("1:75:00"));
    }

    @Test
    public void textThatIsNoTimestampIsRefused() {
        assertNull(SaveStartTimePatch.parseTimestamp(""));
        assertNull(SaveStartTimePatch.parseTimestamp(":30"));
        assertNull(SaveStartTimePatch.parseTimestamp("1:"));
        assertNull(SaveStartTimePatch.parseTimestamp("1::2"));
        assertNull(SaveStartTimePatch.parseTimestamp("1:2:3:4"));
    }

    @Test
    public void savedTimeShowsAsItWasTyped() {
        assertEquals("1:23", SaveStartTimePatch.formatTimestamp(83_000));
        assertEquals("0:07", SaveStartTimePatch.formatTimestamp(7_000));
        assertEquals("1:02:03", SaveStartTimePatch.formatTimestamp(3_723_000));
        assertEquals(Long.valueOf(3_723_000),
                SaveStartTimePatch.parseTimestamp(SaveStartTimePatch.formatTimestamp(3_723_000)));
    }
}
