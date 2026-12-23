package app.morphe.extension.pinedrama.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Locale;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

/** What Show exact counts hands PineDrama's count formatters, which take a non-null answer as the text. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "en")
public class ExactCountsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Locale locale;

    @Before public void setUp() {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @After public void tearDown() {
        Settings.SHOW_EXACT_COUNTS.resetToDefault();
        Locale.setDefault(locale);
    }

    @Test public void theSwitchStartsOffAndLeavesEveryCountToPineDrama() {
        assertFalse(Settings.SHOW_EXACT_COUNTS.get());
        assertNull(ExactCounts.format(1_234_567L));
        assertNull(ExactCounts.format(12_300L));
    }

    @Test public void withTheSwitchOnACountComesBackWholeWithThePhonesGrouping() {
        Settings.SHOW_EXACT_COUNTS.save(true);
        assertEquals("1,234,567", ExactCounts.format(1_234_567L));
        assertEquals("10,000", ExactCounts.format(10_000L));
        assertEquals("2,147,483,648", ExactCounts.format(2_147_483_648L));
        assertEquals("0", ExactCounts.format(0L));

        Locale.setDefault(Locale.GERMANY);
        assertEquals("1.234.567", ExactCounts.format(1_234_567L));
    }

    @Test public void aNegativeCountStaysPineDramasToTurnIntoZero() {
        Settings.SHOW_EXACT_COUNTS.save(true);
        assertNull(ExactCounts.format(-1L));
        assertNull(ExactCounts.format(-1));
        assertNull(ExactCounts.format(Integer.valueOf(-1)));
    }

    @Test public void aProfilesFollowersAndLikesComeBackWholeToo() {
        assertNull(ExactCounts.format(Integer.valueOf(796_412)));
        Settings.SHOW_EXACT_COUNTS.save(true);
        assertEquals("796,412", ExactCounts.format(Integer.valueOf(796_412)));
        assertEquals("23,045,678", ExactCounts.format(Long.valueOf(23_045_678L)));
        assertEquals("72,600", ExactCounts.format(72_600));
    }

    @Test public void aMissingNumberAndAFractionStayPineDramas() {
        Settings.SHOW_EXACT_COUNTS.save(true);
        assertNull(ExactCounts.format((Number) null));
        assertNull(ExactCounts.format((Number) 1.5d));
    }
}
