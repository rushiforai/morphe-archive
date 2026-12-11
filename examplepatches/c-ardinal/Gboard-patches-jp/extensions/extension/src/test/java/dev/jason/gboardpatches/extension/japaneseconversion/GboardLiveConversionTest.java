package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import fake.gboard.FakeJapaneseIme;

@RunWith(RobolectricTestRunner.class)
public final class GboardLiveConversionTest {
    private static final int ENTER = GboardJapaneseImeAccess.KEYCODE_ENTER;
    private static final int LETTER_A = 29;

    private final Context context = RuntimeEnvironment.getApplication();
    private final GboardLiveConversion live = GboardLiveConversion.instance();
    private FakeJapaneseIme ime;

    @Before
    public void setUp() {
        ime = new FakeJapaneseIme(context);
        configure(true, 300);
    }

    @After
    public void tearDown() {
        // Any key event resets a shown conversion for the next test.
        live.onKey(new FakeJapaneseIme(context), new FakeJapaneseIme.KeyEvent(LETTER_A));
        GboardJapaneseConversionSettings.invalidate();
    }

    @Test
    public void showsTheFirstConversionAfterThePauseAndEnterCommitsIt() {
        FakeJapaneseIme.Candidate conversion = FakeJapaneseIme.mozc("今日", "");
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(conversion, FakeJapaneseIme.mozc("京", "")));

        idle(299);
        assertEquals("きょう", ime.composing());
        idle(1);
        assertEquals("今日", ime.composing());
        assertEquals("きょう", GboardLiveConversion.readingOf("今日"));

        assertTrue(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertEquals(1, ime.committed.size());
        assertSame(conversion, ime.committed.get(0));
    }

    @Test
    public void skipsPredictionsForALongerReading() {
        FakeJapaneseIme.Candidate prediction = FakeJapaneseIme.mozc("今日は", "きょうは");
        FakeJapaneseIme.Candidate conversion = FakeJapaneseIme.mozc("今日", "きょう");
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(prediction, conversion));

        idle(300);
        assertEquals("今日", ime.composing());
    }

    @Test
    public void aKeyBeforeThePauseCancelsTheConversion() {
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(FakeJapaneseIme.mozc("今日", "")));

        idle(100);
        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(LETTER_A)));
        idle(1_000);
        assertEquals("きょう", ime.composing());
    }

    @Test
    public void enterWithoutAShownConversionGoesToGboard() {
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(FakeJapaneseIme.mozc("今日", "")));

        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertTrue(ime.committed.isEmpty());
    }

    @Test
    public void leavesSingleKanaAndDisabledSettingsAlone() {
        ime.setComposing("は");
        render(Arrays.<Object>asList(FakeJapaneseIme.mozc("葉", "")));
        idle(1_000);
        assertEquals("は", ime.composing());

        configure(false, 300);
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(FakeJapaneseIme.mozc("今日", "")));
        idle(1_000);
        assertEquals("きょう", ime.composing());
    }

    @Test
    public void followsTheConfiguredDelay() {
        configure(true, 800);
        ime.setComposing("きょう");
        render(Arrays.<Object>asList(FakeJapaneseIme.mozc("今日", "")));

        idle(700);
        assertEquals("きょう", ime.composing());
        idle(100);
        assertEquals("今日", ime.composing());
    }

    private void render(List<Object> candidates) {
        live.onCandidates(new CandidateRender(ime, new Object(), candidates, null, false), candidates);
    }

    private void configure(boolean enabled, int delayMs) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        preferences.edit()
                .putBoolean(GboardJapaneseConversionSettings.LIVE_CONVERSION_ENABLED, enabled)
                .putInt(GboardJapaneseConversionSettings.LIVE_CONVERSION_DELAY_MS, delayMs)
                .commit();
        GboardJapaneseConversionSettings.invalidate();
    }

    private static void idle(long millis) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }
}
