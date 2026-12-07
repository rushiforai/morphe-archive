package dev.srwi.gintype.extension.multiglide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import dev.srwi.gintype.extension.multiglide.MultiGlideGeometry.KeySpec;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class SmartContinuationSplitTest {

    private MultiGlideGeometry geometry;

    @Before
    public void setUp() {
        geometry = MultiGlideGeometry.createStandardLayout(1080f, 680f, true);
    }

    @Test
    public void judgeSplitsRealLogMirPlusNichtAndDirPlusHeute() {
        assertTrue(SmartContinuationSplitJudge.shouldSplit(
                "mir",
                0.45f,
                Collections.singletonList(new WordCandidate("Kirchhof", 0.0294f, 0.25f, -1f, 0f)),
                Collections.singletonList(new WordCandidate("nicht", 0.42f, 0.08f, -1f, 0.1f))));

        assertTrue(SmartContinuationSplitJudge.shouldSplit(
                "dir",
                0.40f,
                Collections.singletonList(new WordCandidate("Friseur", 0.1031f, 0.20f, -1f, 0f)),
                Collections.singletonList(new WordCandidate("heute", 0.38f, 0.09f, -1f, 0.1f))));
    }

    @Test
    public void judgeSplitsWhenCombinedHasZeroCandidatesAndBothWordsStrong() {
        assertTrue(SmartContinuationSplitJudge.shouldSplit(
                "mir",
                0.35f,
                Collections.emptyList(),
                Collections.singletonList(new WordCandidate("nicht", 0.30f, 0.10f, -1f, 0f))));
    }

    @Test
    public void judgeDoesNotSplitWeakPrefixOrStrongCombinedWord() {
        // Weak previous word (e.g. partial "funktio")
        assertFalse(SmartContinuationSplitJudge.shouldSplit(
                "funktio",
                0.08f,
                Collections.singletonList(new WordCandidate("funktioniert", 0.55f, 0.06f, -1f, 0f)),
                Collections.singletonList(new WordCandidate("niert", 0.30f, 0.10f, -1f, 0f))));

        // Weak new stroke
        assertFalse(SmartContinuationSplitJudge.shouldSplit(
                "mir",
                0.45f,
                Collections.singletonList(new WordCandidate("morgen", 0.12f, 0.18f, -1f, 0f)),
                Collections.singletonList(new WordCandidate("xy", 0.05f, 0.25f, -1f, 0f))));

        // Strong combined compound ("Seiten" + "leiste" -> "Seitenleiste")
        assertFalse(SmartContinuationSplitJudge.shouldSplit(
                "Seiten",
                0.35f,
                Collections.singletonList(new WordCandidate("Seitenleiste", 0.34f, 0.09f, -1f, 0f)),
                Collections.singletonList(new WordCandidate("leiste", 0.35f, 0.10f, -1f, 0f))));
    }

    @Test
    public void sessionSplitsFastConsecutiveWordsInsideAutospaceDelay() {
        MultiGlideWordSession session = new MultiGlideWordSession();
        session.setGeometry(geometry);
        FakeEditor editor = new FakeEditor("ich kann es ");
        List<String> committed = new ArrayList<>();
        MultiGlideWordSession.LifecycleCallbacks callbacks = new MultiGlideWordSession.LifecycleCallbacks() {
            @Override public void onPointerFinished(int pointerId, boolean isSwipe, boolean keepTrail) {}
            @Override public void onTrailAccentChanged(boolean active) {}
            @Override public void onTakeoverActivatedOnFinish() {}
            @Override public void onClearTrailManagerActive() {}
            @Override public void onScheduleAutospaceTimer(long delayMs) {}
            @Override public void onCancelAutospaceTimer() {}
            @Override public void onWordDecoded(
                    String word, List<String> alternatives, List<MultiGlideInputToken> tokens,
                    boolean capitalizeFirst, String prevWord, String baseline,
                    int promotedPassiveCount, int rollbackDeleted, int restingDropped,
                    List<WordCandidate> candidates) {}
            @Override public void onWordCommitted(
                    String word, boolean autospaceInserted, String prevWord, List<String> alternatives) {
                committed.add(word);
            }
            @Override public void onSkippedGesture(
                    String reason, boolean hasSwipe, boolean strokeHadMultiTouch,
                    int passiveBufferSize, int restingDropped, String baseline,
                    List<MultiGlideInputToken> completedTokens) {}
        };
        MultiGlideWordSession.DecodePort decoder = (tokens, prevWord) -> {
            if (tokens.size() == 2) {
                return Collections.singletonList(new WordCandidate("mir", 0.45f, 0.07f, -1f, 0.1f));
            }
            if (tokens.size() == 4) {
                return Collections.singletonList(new WordCandidate("Kirchhof", 0.0294f, 0.25f, -1f, 0f));
            }
            if (tokens.size() == 2 || "mir".equals(prevWord)) {
                return Collections.singletonList(new WordCandidate("nicht", 0.42f, 0.08f, -1f, 0.1f));
            }
            return Collections.emptyList();
        };
        // Distinguish stroke 1 vs stroke 2 by token count / prevWord cleanly:
        MultiGlideWordSession.DecodePort splitDecoder = (tokens, prevWord) -> {
            if (tokens.size() == 4) {
                return Collections.singletonList(new WordCandidate("Kirchhof", 0.0294f, 0.25f, -1f, 0f));
            }
            if ("mir".equalsIgnoreCase(prevWord)) {
                return Collections.singletonList(new WordCandidate("nicht", 0.42f, 0.08f, -1f, 0.1f));
            }
            return Collections.singletonList(new WordCandidate("mir", 0.45f, 0.07f, -1f, 0.1f));
        };

        MultiGlideWordSession.SettingsSnapshot settings = new MultiGlideWordSession.SettingsSnapshot(
                true, true, 300, 150, true, true, 150,
                GboardMultiGlideSettings.DEFAULT_BACKSPACE_MODE, true, true);

        // Stroke 1: two-finger "mir" (t=100..275)
        performTwoFingerSwipe(session, settings, editor, splitDecoder, callbacks, 'm', 'i', 'r', 100L);
        assertEquals("ich kann es mir", editor.text.toString());

        // Stroke 2: 160ms later (inside 300ms autoSpaceDelayMs), two-finger "nicht" (t=435..780)
        performTwoFingerSwipe(session, settings, editor, splitDecoder, callbacks, 'n', 'c', 't', 435L);

        assertEquals(Collections.singletonList("mir"), committed);
        assertEquals("ich kann es mir nicht", editor.text.toString());
        assertEquals("nicht", session.currentComposingWord);
        assertEquals(2, session.wordTokens.size());
    }

    @Test
    public void sessionKeepsCombinedWhenToggleDisabledOrAutoSpaceOff() {
        for (boolean autoSpace : new boolean[] {true, false}) {
            boolean smartSplit = !autoSpace; // off when autoSpace=true, on when autoSpace=false
            MultiGlideWordSession session = new MultiGlideWordSession();
            session.setGeometry(geometry);
            FakeEditor editor = new FakeEditor("ich kann es ");
            MultiGlideWordSession.LifecycleCallbacks callbacks = new NoOpCallbacks();
            MultiGlideWordSession.DecodePort decoder = (tokens, prevWord) -> {
                if (tokens.size() == 4) {
                    return Collections.singletonList(new WordCandidate("Kirchhof", 0.0294f, 0.25f, -1f, 0f));
                }
                if ("mir".equalsIgnoreCase(prevWord)) {
                    return Collections.singletonList(new WordCandidate("nicht", 0.42f, 0.08f, -1f, 0.1f));
                }
                return Collections.singletonList(new WordCandidate("mir", 0.45f, 0.07f, -1f, 0.1f));
            };
            MultiGlideWordSession.SettingsSnapshot settings = new MultiGlideWordSession.SettingsSnapshot(
                    true, autoSpace, 300, 150, true, true, 150,
                    GboardMultiGlideSettings.DEFAULT_BACKSPACE_MODE, true, smartSplit);

            performTwoFingerSwipe(session, settings, editor, decoder, callbacks, 'm', 'i', 'r', 100L);
            performTwoFingerSwipe(session, settings, editor, decoder, callbacks, 'n', 'c', 't', 435L);

            assertEquals("ich kann es Kirchhof", editor.text.toString());
            assertEquals(4, session.wordTokens.size());
        }
    }

    private void performTwoFingerSwipe(
            MultiGlideWordSession session,
            MultiGlideWordSession.SettingsSnapshot settings,
            FakeEditor editor,
            MultiGlideWordSession.DecodePort decoder,
            MultiGlideWordSession.LifecycleCallbacks callbacks,
            char c0a,
            char c0b,
            char c1,
            long t0
    ) {
        KeySpec k0a = geometry.keySpec(c0a);
        KeySpec k0b = geometry.keySpec(c0b);
        KeySpec k1 = geometry.keySpec(c1);
        assertNotNull(k0a);
        assertNotNull(k0b);
        assertNotNull(k1);

        session.onActionDown(0, k0a.centerX, k0a.centerY, t0, settings, editor, callbacks, MultiGlideWordSession.CapsMode.NONE);
        session.onPointerDown(1, k1.centerX, k1.centerY, t0 + 20L);
        session.activePointers.get(0).addPoint(k0b.centerX, k0b.centerY, t0 + 100L, geometry);
        session.onPointerUp(1, k1.centerX, k1.centerY, t0 + 120L, true, callbacks);
        session.activePointers.get(0).addPoint(k0b.centerX, k0b.centerY, t0 + 175L, geometry);
        session.onActionUp(t0 + 175L, settings, editor, decoder, callbacks);
    }

    private static final class FakeEditor implements MultiGlideWordSession.EditorAdapter {
        final StringBuilder text = new StringBuilder();
        int composingStart = -1;

        FakeEditor(String initial) {
            text.append(initial);
        }

        @Override public String readTextBeforeCursorSnapshot() { return text.toString(); }
        @Override public String readCharBeforeCursor() {
            return text.length() == 0 ? "" : text.substring(text.length() - 1);
        }
        @Override public void deleteCharsBeforeCursor(int count) {
            int start = Math.max(0, text.length() - count);
            text.delete(start, text.length());
            composingStart = -1;
        }
        @Override public int previewWord(String word, String baselineBeforeText, boolean prependLeadingSpace) {
            if (composingStart >= 0) {
                text.delete(composingStart, text.length());
            } else if (prependLeadingSpace && text.length() > 0 && text.charAt(text.length() - 1) != ' ') {
                text.append(' ');
            }
            composingStart = text.length();
            text.append(word);
            return 0;
        }
        @Override public void commitFinishedWord(String word, boolean appendSpace) {
            composingStart = -1;
            if (appendSpace) text.append(' ');
        }
        @Override public void commitText(String value) {
            composingStart = -1;
            text.append(value);
        }
    }

    private static class NoOpCallbacks implements MultiGlideWordSession.LifecycleCallbacks {
        @Override public void onPointerFinished(int pointerId, boolean isSwipe, boolean keepTrail) {}
        @Override public void onTrailAccentChanged(boolean active) {}
        @Override public void onTakeoverActivatedOnFinish() {}
        @Override public void onClearTrailManagerActive() {}
        @Override public void onScheduleAutospaceTimer(long delayMs) {}
        @Override public void onCancelAutospaceTimer() {}
        @Override public void onWordDecoded(
                String word, List<String> alternatives, List<MultiGlideInputToken> tokens,
                boolean capitalizeFirst, String prevWord, String baseline,
                int promotedPassiveCount, int rollbackDeleted, int restingDropped,
                List<WordCandidate> candidates) {}
        @Override public void onWordCommitted(
                String word, boolean autospaceInserted, String prevWord, List<String> alternatives) {}
        @Override public void onSkippedGesture(
                String reason, boolean hasSwipe, boolean strokeHadMultiTouch,
                int passiveBufferSize, int restingDropped, String baseline,
                List<MultiGlideInputToken> completedTokens) {}
    }
}
