package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;

import org.junit.Test;

public class DateSelectionTest {
    private static final LocalDate A = LocalDate.of(2026, 3, 10), B = LocalDate.of(2026, 3, 20),
            C = LocalDate.of(2026, 3, 15);

    @Test public void daysToggleOnAndPrimaryIsTheEarliest() {
        DateSelection sel = new DateSelection(null);
        sel.tap(B);
        sel.tap(A);
        assertEquals(A, sel.primary);
        sel.tap(A);
        assertEquals(B, sel.primary);
        sel.tap(B);
        assertNull(sel.primary);
        assertNull(sel.choice());
    }

    @Test public void rangeGrowsThenRestarts() {
        DateSelection sel = new DateSelection(null);
        sel.switchTo(DateSheet.Mode.BETWEEN);
        sel.tap(B);
        sel.tap(A);
        assertEquals(A, sel.primary);
        assertEquals(B, sel.secondary);
        assertTrue(sel.inRange(C, false));
        assertFalse(sel.inRange(A, false));
        sel.tap(C);
        assertEquals(C, sel.primary);
        assertNull(sel.secondary);
    }

    @Test public void leavingBetweenDropsTheEndAndGoingBackToOnKeepsTheDay() {
        DateSelection sel = new DateSelection(DateSheet.Choice.between(A, B));
        sel.switchTo(DateSheet.Mode.BEFORE);
        assertNull(sel.secondary);
        assertTrue(sel.inRange(LocalDate.of(2026, 3, 1), false));
        assertFalse(sel.inRange(LocalDate.of(2026, 3, 1), true));
        sel.switchTo(DateSheet.Mode.ON);
        assertEquals(A, sel.primary);
        assertTrue(sel.endpoint(A));
        assertEquals(DateSheet.Choice.on(java.util.Collections.singleton(A)).days, sel.choice().days);
    }

    @Test public void applyMakesTheChoiceOfTheMode() {
        DateSelection sel = new DateSelection(null);
        sel.switchTo(DateSheet.Mode.AFTER);
        sel.tap(A);
        assertEquals(DateSheet.Mode.AFTER, sel.choice().mode);
        sel.switchTo(DateSheet.Mode.BETWEEN);
        assertEquals(DateSheet.Mode.ON, sel.choice().mode);
        sel.tap(B);
        assertEquals(DateSheet.Mode.BETWEEN, sel.choice().mode);
    }
}
