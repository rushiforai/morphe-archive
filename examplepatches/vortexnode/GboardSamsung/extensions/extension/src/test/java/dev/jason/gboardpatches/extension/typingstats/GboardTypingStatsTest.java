package dev.jason.gboardpatches.extension.typingstats;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public final class GboardTypingStatsTest {

    @Test
    public void tracksWpmWordsAccuracyAndTypoPairsWithoutLoggingText() {
        GboardTypingStatsRuntime.SessionTracker tracker = new GboardTypingStatsRuntime.SessionTracker();
        long t = 1_000L;
        // Type "h", "e", typo "l" -> backspace -> "o", space (1 word)
        tracker.onLetter('h', t);
        tracker.onLetter('e', t += 200);
        tracker.onLetter('s', t += 200);
        tracker.onBackspace(t += 200);
        tracker.onLetter('l', t += 200);
        tracker.onLetter('l', t += 200);
        tracker.onLetter('o', t += 200);
        tracker.onWordBreak(t += 200);

        assertEquals(7, tracker.pendingKeystrokes);
        assertEquals(1, tracker.pendingBackspaces);
        assertEquals(1, tracker.pendingWords);
        assertEquals(Integer.valueOf(1), tracker.pendingTypos.get("s>l"));
        assertTrue(tracker.pendingActiveMs > 0L);

        // Multi-backspace correction: mistyped 'м' followed by 'в', deleted both, then typed 'и' -> records м>и
        tracker.onLetter('п', t += 200);
        tracker.onLetter('р', t += 200);
        tracker.onLetter('м', t += 200);
        tracker.onLetter('в', t += 200);
        tracker.onBackspace(t += 200);
        tracker.onBackspace(t += 200);
        tracker.onLetter('и', t += 200);
        assertEquals(Integer.valueOf(1), tracker.pendingTypos.get("м>и"));

        // WPM and accuracy calculations
        assertEquals(60, GboardTypingStatsSettings.computeWpm(300, 60_000L));
        assertEquals(90, GboardTypingStatsSettings.computeAccuracyPercent(100, 10));
        assertEquals(100, GboardTypingStatsSettings.computeAccuracyPercent(0, 0));
    }

    @Test
    public void pausesAutomaticallyForPasswordsAndNoPersonalizedLearning() {
        EditorInfo normal = new EditorInfo();
        normal.inputType = InputType.TYPE_CLASS_TEXT;
        assertFalse(GboardTypingStatsRuntime.isSensitiveEditor(normal));

        EditorInfo pwd = new EditorInfo();
        pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue(GboardTypingStatsRuntime.isSensitiveEditor(pwd));

        EditorInfo pin = new EditorInfo();
        pin.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        assertTrue(GboardTypingStatsRuntime.isSensitiveEditor(pin));

        EditorInfo incognito = new EditorInfo();
        incognito.inputType = InputType.TYPE_CLASS_TEXT;
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(GboardTypingStatsRuntime.isSensitiveEditor(incognito));
    }

    @Test
    public void rollingSevenDayPruningKeepsNewestSevenDays() {
        List<GboardTypingStatsSettings.DayBucket> buckets = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            String day = String.format("2026-12-%02d", i);
            GboardTypingStatsSettings.DayBucket b = new GboardTypingStatsSettings.DayBucket(day);
            b.words = i;
            buckets.add(b);
        }
        GboardTypingStatsSettings.pruneBuckets(buckets);
        assertEquals(7, buckets.size());
        assertEquals("2026-12-04", buckets.get(0).dayKey);
        assertEquals("2026-12-10", buckets.get(6).dayKey);

        GboardTypingStatsSettings.Snapshot today =
                GboardTypingStatsSettings.aggregateBuckets(buckets, "2026-12-10", false);
        assertEquals(10, today.words);

        GboardTypingStatsSettings.Snapshot week =
                GboardTypingStatsSettings.aggregateBuckets(buckets, "2026-12-10", true);
        assertEquals(4 + 5 + 6 + 7 + 8 + 9 + 10, week.words);
    }
}
