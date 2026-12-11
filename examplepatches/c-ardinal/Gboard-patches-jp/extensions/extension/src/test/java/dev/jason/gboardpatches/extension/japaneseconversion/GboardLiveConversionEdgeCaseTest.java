package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Looper;

import java.time.Duration;
import java.util.ArrayList;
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

/** Live conversion across the edits, re-renders and odd candidate rows a real session produces. */
@RunWith(RobolectricTestRunner.class)
public final class GboardLiveConversionEdgeCaseTest {
    private static final int ENTER = GboardJapaneseImeAccess.KEYCODE_ENTER;
    private static final int BACKSPACE = 67;
    private static final int LETTER_A = 29;
    private static final int DELAY = 300;

    private final Context context = RuntimeEnvironment.getApplication();
    private final GboardLiveConversion live = GboardLiveConversion.instance();
    private FakeJapaneseIme ime;

    @Before
    public void setUp() {
        ime = new FakeJapaneseIme(context);
        configure(true);
    }

    @After
    public void tearDown() {
        live.onKey(ime, new FakeJapaneseIme.KeyEvent(LETTER_A));
        // A render with live conversion off clears whatever the test left shown.
        configure(false);
        live.onCandidates(new CandidateRender(ime, new Object(), new ArrayList<Object>(), null, false),
                new ArrayList<Object>());
        GboardJapaneseConversionSettings.invalidate();
    }

    @Test
    public void backspaceAfterAShownConversionConvertsTheShorterReading() {
        showKyou();

        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(BACKSPACE)));
        // Mozc deletes a kana and renders the shorter reading.
        ime.setComposing("きょ");
        FakeJapaneseIme.Candidate huge = FakeJapaneseIme.mozc("巨", "きょ");
        render(huge, FakeJapaneseIme.mozc("虚", "きょ"));
        assertEquals("今日", GboardLiveConversion.readingOf("今日"));

        idle(DELAY);
        assertEquals("巨", ime.composing());
        assertTrue(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertSame(huge, ime.committed.get(0));
    }

    @Test
    public void typingMoreKanaAfterAShownConversionStartsOver() {
        showKyou();

        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(LETTER_A)));
        ime.setComposing("きょうは");
        render(FakeJapaneseIme.mozc("今日は", "きょうは"));
        idle(DELAY - 1);
        assertEquals("きょうは", ime.composing());
        assertEquals("きょうは", GboardLiveConversion.readingOf("きょうは"));
        idle(1);
        assertEquals("今日は", ime.composing());
    }

    @Test
    public void aZenzReorderWhileShownReplacesTheShownConversion() {
        FakeJapaneseIme.Candidate today = FakeJapaneseIme.mozc("今日", "きょう");
        FakeJapaneseIme.Candidate capital = FakeJapaneseIme.mozc("京", "きょう");
        ime.setComposing("きょう");
        render(today, capital);
        idle(DELAY);
        assertEquals("今日", ime.composing());

        // The row comes back with zenz's choice first while 今日 is on screen.
        render(capital, today);
        assertEquals("京", ime.composing());
        assertEquals("きょう", GboardLiveConversion.readingOf("京"));
        assertTrue(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertSame(capital, ime.committed.get(0));
    }

    @Test
    public void aZenzReorderPuttingTheReadingFirstShowsTheReadingAgain() {
        showKyou();

        // Zenz moved the unconverted reading to the front while 今日 is on screen.
        render(FakeJapaneseIme.mozc("きょう", "きょう"), FakeJapaneseIme.mozc("今日", "きょう"));
        assertEquals("きょう", ime.composing());
        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertTrue(ime.committed.isEmpty());
    }

    @Test
    public void aReRenderWithTheSameFirstCandidateKeepsItAndCommitsTheNewObject() {
        showKyou();

        FakeJapaneseIme.Candidate again = FakeJapaneseIme.mozc("今日", "きょう");
        render(again, FakeJapaneseIme.mozc("京", "きょう"));
        assertEquals("今日", ime.composing());
        assertTrue(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertSame(again, ime.committed.get(0));
    }

    @Test
    public void turningLiveConversionOffWhileShownLetsEnterThrough() {
        showKyou();

        configure(false);
        render(FakeJapaneseIme.mozc("今日", "きょう"));
        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertTrue(ime.committed.isEmpty());
        assertEquals("今日", GboardLiveConversion.readingOf("今日"));
    }

    @Test
    public void aCompositionChangedBeforeThePauseEndsIsNotOverwritten() {
        ime.setComposing("きょう");
        render(FakeJapaneseIme.mozc("今日", "きょう"));

        // The text changed without a new row (another app edited it, say).
        ime.setComposing("きょうと");
        idle(DELAY);
        assertEquals("きょうと", ime.composing());
    }

    @Test
    public void enterFromAnotherImeInstanceIsNotConsumed() {
        showKyou();

        FakeJapaneseIme other = new FakeJapaneseIme(context);
        other.setComposing("今日");
        assertFalse(live.onKey(other, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertTrue(other.committed.isEmpty());
        assertTrue(ime.committed.isEmpty());
    }

    @Test
    public void enterAfterTheShownTextWasReplacedIsNotConsumed() {
        showKyou();

        ime.setComposing("きょうは");
        assertFalse(live.onKey(ime, new FakeJapaneseIme.KeyEvent(ENTER)));
        assertTrue(ime.committed.isEmpty());
    }

    @Test
    public void aRowOfPredictionsOnlyIsLeftAlone() {
        ime.setComposing("きょう");
        render(FakeJapaneseIme.mozc("今日は", "きょうは"), FakeJapaneseIme.mozc("今日も", "きょうも"));
        idle(1_000);
        assertEquals("きょう", ime.composing());
    }

    @Test
    public void aConversionBehindMoreThanEightPredictionsIsIgnored() {
        List<Object> row = new ArrayList<Object>();
        for (int i = 0; i < 8; i++) {
            row.add(FakeJapaneseIme.mozc("今日" + i, "きょう" + i));
        }
        row.add(FakeJapaneseIme.mozc("今日", "きょう"));
        ime.setComposing("きょう");
        live.onCandidates(new CandidateRender(ime, new Object(), row, null, false), row);
        idle(1_000);
        assertEquals("きょう", ime.composing());
    }

    @Test
    public void romajiGlideReadingsAreSkipped() {
        FakeJapaneseIme.Candidate conversion = FakeJapaneseIme.mozc("今日", "きょう");
        ime.setComposing("きょう");
        render(new FakeJapaneseIme.Candidate("きよう", new PatchReading()), conversion);
        idle(DELAY);
        assertEquals("今日", ime.composing());
    }

    @Test
    public void nonKanaCompositionsAreNeverConverted() {
        for (String composing : Arrays.asList("キョウ", "kyou", "ｋｙｏｕ", "きょう1", "今日")) {
            ime.setComposing(composing);
            render(FakeJapaneseIme.mozc("京", ""));
            idle(1_000);
            assertEquals(composing, ime.composing());
        }
    }

    @Test
    public void unusableFirstCandidatesAreNotShown() {
        for (String text : Arrays.asList("きょう", "", "今日\n明日")) {
            ime.setComposing("きょう");
            render(FakeJapaneseIme.mozc(text, "きょう"));
            idle(1_000);
            assertEquals(text, "きょう", ime.composing());
        }
    }

    @Test
    public void aLongVowelMarkCountsAsKana() {
        ime.setComposing("らーめん");
        render(FakeJapaneseIme.mozc("ラーメン", "らーめん"));
        idle(DELAY);
        assertEquals("ラーメン", ime.composing());
    }

    private void showKyou() {
        ime.setComposing("きょう");
        render(FakeJapaneseIme.mozc("今日", "きょう"), FakeJapaneseIme.mozc("京", "きょう"));
        idle(DELAY);
        assertEquals("今日", ime.composing());
    }

    private void render(Object... candidates) {
        List<Object> row = Arrays.asList(candidates);
        live.onCandidates(new CandidateRender(ime, new Object(), row, null, false), row);
    }

    private void configure(boolean enabled) {
        GboardPatchesSettings.preferencesOrNull(context).edit()
                .putBoolean(GboardJapaneseConversionSettings.LIVE_CONVERSION_ENABLED, enabled)
                .putInt(GboardJapaneseConversionSettings.LIVE_CONVERSION_DELAY_MS, DELAY)
                .commit();
        GboardJapaneseConversionSettings.invalidate();
    }

    private static void idle(long millis) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    /** Stands in for a romaji glide reading: data from this patch's own package. */
    private static final class PatchReading {
    }
}
