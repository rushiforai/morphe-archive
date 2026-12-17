package dev.jason.gboardpatches.extension.swiftkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardSwiftKeyTypingStatsTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        GboardSwiftKeyTypingStats.reset(context);
    }

    @After
    public void tearDown() {
        GboardSwiftKeyTypingStats.reset(context);
    }

    @Test
    public void suggestionAcceptedFlushesImmediatelyAndCombinesWithBatchedStats() {
        GboardSwiftKeyTypingStats.onKeystroke(context);
        GboardSwiftKeyTypingStats.onKeystroke(context);
        GboardSwiftKeyTypingStats.onWordTyped(context);
        GboardSwiftKeyTypingStats.onAutocorrection(context);
        GboardSwiftKeyTypingStats.onSuggestionAccepted(context);

        GboardSwiftKeyTypingStats.Snapshot snap = GboardSwiftKeyTypingStats.read(context);
        assertEquals(2, snap.keystrokes);
        assertEquals(1, snap.words);
        assertEquals(1, snap.autocorrects);
        assertEquals(1, snap.suggestions);
        assertTrue(snap.efficiencyPercent() > 0);
    }

    @Test
    public void typingStatsSaturatesAtMaxIntInsteadOfResettingToZero() {
        GboardSwiftKeyTypingStats.preferencesCredentialOnlyOrNull(context)
                .edit()
                .putInt(GboardSwiftKeyTypingStats.KEY_KEYSTROKES, Integer.MAX_VALUE)
                .commit();
        GboardSwiftKeyTypingStats.onKeystroke(context);
        GboardSwiftKeyTypingStats.flushPending();
        assertEquals(Integer.MAX_VALUE, GboardSwiftKeyTypingStats.read(context).keystrokes);
    }
}
