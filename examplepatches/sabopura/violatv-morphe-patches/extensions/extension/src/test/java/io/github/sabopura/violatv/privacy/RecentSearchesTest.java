package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The recent searches read with the switch off (the default), on, and after a failure. */
public class RecentSearchesTest {
    private final ArrayList<String> stored = new ArrayList<>(Arrays.asList("speedrun", "asmr"));

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void turnOn() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_RECENT_SEARCHES] = true;
        switches(values);
    }

    @Test
    public void offByDefaultTwitchKeepsItsList() {
        assertSame(stored, RecentSearches.read(new Object(), stored));
        assertFalse(RecentSearches.dontKeep());
    }

    @Test
    public void onTheListReadsEmpty() throws ReflectiveOperationException {
        turnOn();
        ArrayList<?> read = RecentSearches.read(new Object(), stored);
        assertNotSame(stored, read);
        assertEquals(0, read.size());
        assertTrue(RecentSearches.dontKeep());
    }

    @Test
    public void aFailureKeepsTwitchsList() throws ReflectiveOperationException {
        assertTrue(Features.CORE_SELF_REPAIR < Features.PRIVACY_RECENT_SEARCHES);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_RECENT_SEARCHES));
        assertSame(stored, RecentSearches.read(new Object(), stored));
        assertFalse(RecentSearches.dontKeep());
        turnOn();
        assertTrue(Guard.failed(Features.PRIVACY_RECENT_SEARCHES));
        assertSame(stored, RecentSearches.read(new Object(), stored));
    }
}
