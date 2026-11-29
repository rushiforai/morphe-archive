package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.icu.text.NumberFormat;

import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** G10: counts in full while on, Twitch's short form while off. */
public class ExactCountsTest {
    private Locale before;

    @Before
    public void english() {
        before = Locale.getDefault();
        Locale.setDefault(Locale.US);
        Switches.reset();
        Switches.set(Features.INTERFACE_EXACT_COUNTS, true);
    }

    @After
    public void back() {
        Locale.setDefault(before);
        Switches.reset();
    }

    @Test
    public void countsComeOutInFull() {
        NumberFormat compact = mock(NumberFormat.class);
        assertEquals("12,834", ExactCounts.compact(compact, 12834));
        assertEquals("12,800", ExactCounts.german("%.1f Tsd.", new Object[] {12.8}));
        assertEquals("1,234,567", ExactCounts.exact(1234567));
    }

    @Test
    public void offOrNotTheCountTwitchKeepsItsForm() {
        NumberFormat compact = mock(NumberFormat.class);
        when(compact.format(anyLong())).thenReturn("12.8K");
        // Not the count in thousands: formatted as Twitch asked.
        assertEquals("12,8 Tsd.", ExactCounts.german("%s Tsd.", new Object[] {"12,8"}));
        Switches.set(Features.INTERFACE_EXACT_COUNTS, false);
        assertEquals("12.8K", ExactCounts.compact(compact, 12834));
        assertEquals("12.8 Tsd.", ExactCounts.german("%.1f Tsd.", new Object[] {12.8}));
    }

    @Test
    public void aFailureLeavesTwitchsForm() {
        NumberFormat compact = mock(NumberFormat.class);
        when(compact.format(anyLong())).thenReturn("12.8K");
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_EXACT_COUNTS)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertEquals("12.8K", ExactCounts.compact(compact, 12834));
            assertEquals("12.8 Tsd.", ExactCounts.german("%.1f Tsd.", new Object[] {12.8}));
        }
        assertTrue(Guard.failed(Features.INTERFACE_EXACT_COUNTS));
    }
}
