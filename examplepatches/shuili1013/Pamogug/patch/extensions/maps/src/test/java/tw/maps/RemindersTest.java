package tw.maps;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RemindersTest {
    private final Reminders reminders = new Reminders(3000, 7000);
    private long spoken = Long.MIN_VALUE / 2;

    /** The seconds from [from] to [to] at which it is said, each taking 3 s. */
    private List<Integer> said(boolean tooFast, int times, int from, int to) {
        List<Integer> out = new ArrayList<>();
        for (int s = from; s < to; s++) {
            if (!reminders.due(tooFast, times, spoken, s * 1000L)) continue;
            out.add(s);
            spoken = s * 1000L + 3000;
        }
        return out;
    }

    @Test public void asOftenAsSet() {
        assertEquals(Arrays.asList(0), said(true, 1, 0, 100));
        said(false, 1, 100, 101);
        assertEquals("anew, and with pauses", Arrays.asList(101, 111), said(true, 2, 101, 200));
        said(false, 1, 200, 201);
        assertEquals(Arrays.asList(201, 211, 221), said(true, 3, 201, 300));
        said(false, 1, 300, 301);
        assertEquals(Arrays.asList(), said(true, 0, 301, 400));
    }

    @Test public void notRightAfterAnythingElse() {
        spoken = 5000;
        assertEquals(Arrays.asList(8), said(true, 1, 0, 100));
    }

    @Test public void endsOnceSlower() {
        assertEquals(Arrays.asList(0), said(true, 3, 0, 8));
        assertEquals(Arrays.asList(), said(false, 3, 8, 60));
    }
}
