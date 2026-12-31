package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The recent searches read with the switch off (the default), on, and after a failure. */
public class RecentSearchesTest extends Switches.TestCase {
    private final ArrayList<String> stored = new ArrayList<>(Arrays.asList("speedrun", "asmr"));

    private static void turnOn() {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_RECENT_SEARCHES] = true;
        Switches.replace(values);
    }

    @Test
    public void offByDefaultTwitchKeepsItsList() {
        assertSame(stored, RecentSearches.read(new Object(), stored));
        assertFalse(RecentSearches.dontKeep());
    }

    @Test
    public void onTheListReadsEmpty() {
        turnOn();
        ArrayList<?> read = RecentSearches.read(new Object(), stored);
        assertNotSame(stored, read);
        assertEquals(0, read.size());
        assertTrue(RecentSearches.dontKeep());
    }

    @Test
    public void aFailureKeepsTwitchsList() {
        assertTrue(Features.CORE_SELF_REPAIR < Features.PRIVACY_RECENT_SEARCHES);
        Switches.truncateAt(Features.PRIVACY_RECENT_SEARCHES);
        assertSame(stored, RecentSearches.read(new Object(), stored));
        assertFalse(RecentSearches.dontKeep());
        turnOn();
        assertTrue(Guard.failed(Features.PRIVACY_RECENT_SEARCHES));
        assertSame(stored, RecentSearches.read(new Object(), stored));
    }
}
