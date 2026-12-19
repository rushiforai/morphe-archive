package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

public class EstimatedDateFieldPatchTest {
    private static Date day(int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(2026, month, day);
        return calendar.getTime();
    }

    @Test
    public void storesTheEndOfThePickedDay() {
        // So that tomorrow is 1 day away in the list, not 0.
        assertEquals("2026-12-19 23:59:59", EstimatedDateFieldPatch.value(day(Calendar.DECEMBER, 19)));
    }

    @Test
    public void emptyFieldStoresNothing() {
        assertNull(EstimatedDateFieldPatch.value(null));
    }

    @Test
    public void sameDayKeepsTheStoredTime() {
        assertFalse(EstimatedDateFieldPatch.changed("2026-12-19 23:59:59", "2026-12-19 14:00:00"));
        assertFalse(EstimatedDateFieldPatch.changed(null, null));
        assertFalse(EstimatedDateFieldPatch.changed(null, ""));
    }

    @Test
    public void otherDayOrClearedIsAChange() {
        assertTrue(EstimatedDateFieldPatch.changed("2026-12-20 23:59:59", "2026-12-19 14:00:00"));
        assertTrue(EstimatedDateFieldPatch.changed("2026-12-20 23:59:59", null));
        assertTrue(EstimatedDateFieldPatch.changed(null, "2026-12-19 14:00:00"));
    }
}
