package app.southstar21.extension.instagram.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;

import app.southstar21.extension.instagram.Health;

public class StoppedNoteTest {
    @Test
    public void statusWord() {
        assertEquals("All working", Health.status(0));
        assertEquals("1 stopped", Health.status(1));
        assertEquals("4 stopped", Health.status(4));
        assertEquals("1 known issue", Health.status(0, 1));
        assertEquals("3 known issues", Health.status(0, 3));
        assertEquals("2 stopped, 1 known issue", Health.status(2, 1));
        assertEquals("All working", Health.status(0, 0));
    }

    @Test
    public void whenWords() {
        Calendar now = Calendar.getInstance();
        now.set(2026, Calendar.DECEMBER, 11, 15, 0, 0);
        Calendar at = (Calendar) now.clone();
        at.set(Calendar.HOUR_OF_DAY, 9);
        at.set(Calendar.MINUTE, 30);
        assertEquals("today, 09:30", StoppedNote.when(at.getTimeInMillis(), now.getTimeInMillis(), true));
        assertEquals("today, 9:30 AM", StoppedNote.when(at.getTimeInMillis(), now.getTimeInMillis(), false)
                .replace("am", "AM"));
        at.add(Calendar.DAY_OF_YEAR, -1);
        assertEquals("yesterday, 09:30", StoppedNote.when(at.getTimeInMillis(), now.getTimeInMillis(), true));
        at.add(Calendar.DAY_OF_YEAR, -4);
        assertEquals("6 Dec, 09:30", StoppedNote.when(at.getTimeInMillis(), now.getTimeInMillis(), true));
        at.set(2025, Calendar.NOVEMBER, 2);
        assertEquals("2 Nov 2025, 09:30", StoppedNote.when(at.getTimeInMillis(), now.getTimeInMillis(), true));
        assertEquals("unknown", StoppedNote.when(0, now.getTimeInMillis(), true));
    }
}
