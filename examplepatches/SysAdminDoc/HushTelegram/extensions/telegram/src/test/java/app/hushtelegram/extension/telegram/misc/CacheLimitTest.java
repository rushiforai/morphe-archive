/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CacheLimitTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int NO_LIMIT = Integer.MAX_VALUE;
    /** Telegram's 300 MB in bytes, which its cleanup loads for code 1. */
    private static final long STOCK_300_MB = 314_572_800L;
    /** The names Telegram gives a phone with plenty of room its stops, no limit in the phone's language. */
    private static final String TELEGRAMS_NO_LIMIT = "Telegram's own no limit";

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingsLockForTests.forget();
        SettingReadsForTests.mend(Settings.CACHE_SIZE_LIMIT);
        Settings.CACHE_SIZE_LIMIT.resetToDefault();
        HookStatus.clear();
    }

    /** Storage Usage's list on a phone with room to spare: 5 GB, 16 GB, 32 GB and no limit. */
    private static ArrayList<Object> telegramStops() {
        return new ArrayList<>(Arrays.asList(5, 16, 32, NO_LIMIT));
    }

    private static String[] telegramNames() {
        return new String[] {"5 GB", "16 GB", "32 GB", TELEGRAMS_NO_LIMIT};
    }

    @Test public void sizesCountTheWayTelegramDoes() {
        assertEquals(STOCK_300_MB, CacheLimit.bytes(300));
        assertEquals(STOCK_300_MB, CacheLimit.TELEGRAM_300_MB_BYTES);
        assertEquals(500L * 1024 * 1024, CacheLimit.bytes(500));
        // Telegram's gigabyte is a thousand of its megabytes: (n << 20) * 1000.
        assertEquals((1L << 20) * 1000, CacheLimit.bytes(1000));
        assertEquals((3L << 20) * 1000, CacheLimit.bytes(3000));
        assertEquals((20L << 20) * 1000, CacheLimit.bytes(20000));
        assertTrue("no overflow at the top size", CacheLimit.bytes(20000) > Integer.MAX_VALUE);
    }

    @Test public void everySizeMapsToTelegramsCodeWhereItHasOne() {
        assertEquals(1, CacheLimit.telegramCode(300));
        assertEquals(-1, CacheLimit.telegramCode(500));
        assertEquals("Telegram reads 1 as 300 MB, so 1 GB has no code", -1, CacheLimit.telegramCode(1000));
        assertEquals(2, CacheLimit.telegramCode(2000));
        assertEquals(3, CacheLimit.telegramCode(3000));
        assertEquals(5, CacheLimit.telegramCode(5000));
        assertEquals(10, CacheLimit.telegramCode(10000));
        assertEquals(20, CacheLimit.telegramCode(20000));
        assertEquals(NO_LIMIT, CacheLimit.telegramCode(NO_LIMIT));
        assertEquals(-1, CacheLimit.telegramCode(CacheLimit.TELEGRAM));
        assertEquals(-1, CacheLimit.telegramCode(2500));

        assertEquals(300, CacheLimit.megabytes(1));
        assertEquals(2000, CacheLimit.megabytes(2));
        assertEquals(16000, CacheLimit.megabytes(16));
        assertEquals(32000, CacheLimit.megabytes(32));
        assertEquals(NO_LIMIT, CacheLimit.megabytes(NO_LIMIT));
        assertEquals(-1, CacheLimit.megabytes(0));
        assertEquals(-1, CacheLimit.megabytes(-5));
        assertEquals(-1, CacheLimit.megabytes(3_000_000));

        // Each size with a code comes back from it, and its bytes are the ones Telegram's cleanup works out.
        for (int choice : CacheLimit.CHOICES) {
            int code = CacheLimit.telegramCode(choice);
            if (code < 0 || code == NO_LIMIT) continue;
            assertEquals(choice, CacheLimit.megabytes(code));
            long telegrams = code == 1 ? STOCK_300_MB : ((long) code << 20) * 1000;
            assertEquals(choice + " MB", telegrams, CacheLimit.bytes(choice));
        }
    }

    @Test public void onlyTheOfferedSizesAreKept() {
        for (int choice : CacheLimit.CHOICES) assertEquals(choice, CacheLimit.choice(choice));
        assertEquals(CacheLimit.TELEGRAM, CacheLimit.choice(1));
        assertEquals(CacheLimit.TELEGRAM, CacheLimit.choice(1234));
        assertEquals(CacheLimit.TELEGRAM, CacheLimit.choice(-1));
        assertEquals(CacheLimit.TELEGRAM, (int) Settings.CACHE_SIZE_LIMIT.defaultValue);
    }

    @Test public void namesReadLikeTelegramsSlider() {
        assertEquals("Telegram's size", CacheLimit.label(CacheLimit.TELEGRAM));
        assertEquals("Telegram's size", CacheLimit.label(1234));
        assertEquals("300 MB", CacheLimit.label(300));
        assertEquals("500 MB", CacheLimit.label(500));
        assertEquals("1 GB", CacheLimit.label(1000));
        assertEquals("3 GB", CacheLimit.label(3000));
        assertEquals("20 GB", CacheLimit.label(20000));
        assertEquals("No limit", CacheLimit.label(NO_LIMIT));
    }

    @Test public void withTelegramsSizeTheCleanupKeepsTelegramsCode() {
        assertEquals(5, CacheLimit.cleanupCode(5));
        assertEquals(NO_LIMIT, CacheLimit.cleanupCode(NO_LIMIT));
        assertEquals(1, CacheLimit.cleanupCode(1));
        assertEquals(STOCK_300_MB, CacheLimit.cleanupBytes(STOCK_300_MB));
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.CHANGE_STICKER_SIZE));
    }

    @Test public void aPickedSizeIsWhatTheCleanupHoldsTheCacheTo() {
        for (int choice : CacheLimit.CHOICES) {
            if (choice == CacheLimit.TELEGRAM || choice == NO_LIMIT) continue;
            Settings.CACHE_SIZE_LIMIT.save(choice);
            // Telegram's default, no limit, and a code of its own both give way to the pick.
            assertEquals(choice + " MB", 1, CacheLimit.cleanupCode(NO_LIMIT));
            assertEquals(choice + " MB", CacheLimit.bytes(choice), CacheLimit.cleanupBytes(STOCK_300_MB));
            assertEquals(choice + " MB", 1, CacheLimit.cleanupCode(16));
            assertEquals(choice + " MB", CacheLimit.bytes(choice), CacheLimit.cleanupBytes(STOCK_300_MB));
            // The bytes go with the code read just before them, once.
            assertEquals(STOCK_300_MB, CacheLimit.cleanupBytes(STOCK_300_MB));
        }
    }

    @Test public void noLimitSkipsTheCleanupsSizeCheck() {
        Settings.CACHE_SIZE_LIMIT.save(NO_LIMIT);
        assertEquals(NO_LIMIT, CacheLimit.cleanupCode(2));
        assertEquals(STOCK_300_MB, CacheLimit.cleanupBytes(STOCK_300_MB));
    }

    @Test public void aCleanupThatReadsTelegramsSizeLeavesNoPickForTheNext() {
        Settings.CACHE_SIZE_LIMIT.save(1000);
        assertEquals(1, CacheLimit.cleanupCode(NO_LIMIT));
        Settings.CACHE_SIZE_LIMIT.save(CacheLimit.TELEGRAM);
        // A cleanup on Telegram's own 300 MB, right after the pick went back to Telegram's size.
        assertEquals(1, CacheLimit.cleanupCode(1));
        assertEquals(STOCK_300_MB, CacheLimit.cleanupBytes(STOCK_300_MB));
    }

    @Test public void pausedTheCleanupAndTheSliderAreTelegrams() {
        Settings.CACHE_SIZE_LIMIT.save(500);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(16, CacheLimit.cleanupCode(16));
        assertEquals(STOCK_300_MB, CacheLimit.cleanupBytes(STOCK_300_MB));
        ArrayList<Object> stops = telegramStops();
        String[] names = telegramNames();
        assertSame(names, CacheLimit.sliderLabels(stops, names));
        assertEquals(telegramStops(), stops);
        assertEquals(1, CacheLimit.sliderIndex(stops, 1));
        assertFalse(CacheLimit.sliderPicked(stops, 2));
        assertEquals(500, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
    }

    @Test public void withTelegramsSizeTheSliderIsTelegrams() {
        ArrayList<Object> stops = telegramStops();
        String[] names = telegramNames();
        assertSame(names, CacheLimit.sliderLabels(stops, names));
        assertEquals(telegramStops(), stops);
        assertEquals(2, CacheLimit.sliderIndex(stops, 2));
        assertFalse("Telegram saves its own pick", CacheLimit.sliderPicked(stops, 2));
        assertEquals(CacheLimit.TELEGRAM, (int) Settings.CACHE_SIZE_LIMIT.get());
    }

    @Test public void withASizePickedTheSliderOffersTheseSizesAndShowsThePick() {
        Settings.CACHE_SIZE_LIMIT.save(3000);
        ArrayList<Object> stops = telegramStops();
        String[] names = CacheLimit.sliderLabels(stops, telegramNames());
        List<Object> mine = Arrays.asList(300, 500, 1000, 2000, 3000, 5000, 10000, 20000, NO_LIMIT);
        assertEquals("the callback reads the same list", mine, stops);
        assertArrayEquals(new String[] {"300 MB", "500 MB", "1 GB", "2 GB", "3 GB", "5 GB", "10 GB", "20 GB", TELEGRAMS_NO_LIMIT}, names);
        // Telegram looked its own code up and found none of these; the slider shows 3 GB.
        assertEquals(4, CacheLimit.sliderIndex(stops, 3));
        assertTrue(String.join("\n", HookStatus.report()).contains(CacheLimit.OFFERED));
    }

    @Test public void noLimitKeepsItsOwnNameWhenTelegramsListHasNone() {
        Settings.CACHE_SIZE_LIMIT.save(NO_LIMIT);
        ArrayList<Object> stops = new ArrayList<>(Arrays.asList(2, 5));
        String[] names = CacheLimit.sliderLabels(stops, new String[] {"2 GB", "5 GB"});
        assertEquals("No limit", names[names.length - 1]);
        assertEquals(names.length - 1, CacheLimit.sliderIndex(stops, 0));
    }

    @Test public void aPickInTheSliderIsSavedHereAndTelegramsCodeStays() {
        Settings.CACHE_SIZE_LIMIT.save(3000);
        ArrayList<Object> stops = telegramStops();
        CacheLimit.sliderLabels(stops, telegramNames());
        assertTrue("Telegram's own save is skipped", CacheLimit.sliderPicked(stops, 1));
        assertEquals(500, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
        assertTrue(CacheLimit.sliderPicked(stops, stops.size() - 1));
        assertEquals(NO_LIMIT, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
        // The same stop again changes nothing and still keeps Telegram's code as it was.
        assertTrue(CacheLimit.sliderPicked(stops, stops.size() - 1));
        assertEquals(NO_LIMIT, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
        assertTrue(String.join("\n", HookStatus.report()).contains(CacheLimit.SAVED));
    }

    @Test public void aPickInTelegramsOwnStopsHandsTheSizeBack() {
        Settings.CACHE_SIZE_LIMIT.save(2000);
        // A slider made before the size was picked here still holds Telegram's codes.
        ArrayList<Object> stops = telegramStops();
        assertFalse("Telegram saves its own code", CacheLimit.sliderPicked(stops, 1));
        assertEquals(CacheLimit.TELEGRAM, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
    }

    @Test public void aStaleSliderOfTheseSizesIsSavedHereEvenAfterTelegramsSizeCameBack() {
        Settings.CACHE_SIZE_LIMIT.save(2000);
        ArrayList<Object> stops = telegramStops();
        CacheLimit.sliderLabels(stops, telegramNames());
        Settings.CACHE_SIZE_LIMIT.save(CacheLimit.TELEGRAM);
        // Telegram would save 1000 as 1000 of its gigabytes: the stop goes here instead.
        assertTrue(CacheLimit.sliderPicked(stops, 2));
        assertEquals(1000, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
    }

    @Test public void lockedSettingsKeepTheSizeAndSaySo() {
        Settings.CACHE_SIZE_LIMIT.save(2000);
        ArrayList<Object> stops = telegramStops();
        CacheLimit.sliderLabels(stops, telegramNames());
        assertTrue(SettingsLockForTests.lock());
        assertTrue("nothing is saved, Telegram's code included", CacheLimit.sliderPicked(stops, 0));
        assertEquals(2000, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
        ShadowLooper.idleMainLooper();
        assertNotNull("a locked change says so", ShadowToast.getTextOfLatestToast());
        // The same with Telegram's own stops: neither size changes.
        assertTrue(CacheLimit.sliderPicked(telegramStops(), 1));
        assertEquals(2000, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
    }

    @Test public void aSliderThatIsntAListIsLeftToTelegram() {
        Settings.CACHE_SIZE_LIMIT.save(2000);
        String[] names = telegramNames();
        assertSame(names, CacheLimit.sliderLabels("not a list", names));
        assertEquals(3, CacheLimit.sliderIndex("not a list", 3));
        assertFalse(CacheLimit.sliderPicked("not a list", 0));
        assertFalse(CacheLimit.sliderPicked(telegramStops(), 9));
        assertEquals(2000, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
    }
}
