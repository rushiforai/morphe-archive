package dev.jason.gboardpatches.extension.japaneseconversion;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.List;

/**
 * Delayed live conversion: when typing pauses, the composing reading is shown as the first
 * candidate of the row; Enter then commits that candidate through the stock candidate tap, so
 * Mozc learns it. Any other key goes to Mozc as usual, which renders the reading again.
 *
 * <p>Runs on the main thread only.</p>
 */
public final class GboardLiveConversion implements CandidateObserver {
    private static final GboardLiveConversion INSTANCE = new GboardLiveConversion();
    /** Candidates searched for a conversion of the whole reading; beyond this it is a guess. */
    private static final int SEARCH_LIMIT = 8;

    /** Created on first use, so callers of {@link #readingOf} never touch the main looper. */
    private Handler handler;
    /** Bumped on every change, so a delayed conversion that is no longer current does nothing. */
    private int generation;
    private Object ime;
    private String reading;
    private Object candidate;
    private String candidateText;
    /** The text shown in place of {@link #reading}, or null while the reading is shown. */
    private String shown;

    private GboardLiveConversion() {
    }

    static GboardLiveConversion instance() {
        return INSTANCE;
    }

    /**
     * The reading behind {@code composing}: the composing text itself unless live conversion is
     * showing a conversion of the reading in its place. For callers that need the kana.
     */
    public static String readingOf(String composing) {
        GboardLiveConversion live = INSTANCE;
        String shownText = live.shown;
        return shownText != null && shownText.equals(composing) && live.reading != null
                ? live.reading : composing;
    }

    @Override
    public void onCandidates(CandidateRender render, List<Object> candidates) {
        Object currentIme = render.ime;
        if (currentIme == null) {
            return;
        }
        GboardJapaneseConversionSettings.Values settings =
                GboardJapaneseConversionSettings.current(GboardJapaneseImeAccess.context(currentIme));
        if (!settings.liveConversion) {
            reset();
            return;
        }
        String composing;
        try {
            composing = GboardJapaneseImeAccess.composing(currentIme);
        } catch (ReflectiveOperationException failure) {
            reset();
            return;
        }
        String visibleReading = shown != null && shown.equals(composing) && currentIme == ime
                ? reading : composing;
        Object first = firstConversion(candidates, visibleReading);
        String firstText = GboardJapaneseImeAccess.candidateText(first);
        if (shown != null && shown.equals(composing) && currentIme == ime) {
            // The row was rendered again (zenz reordered it) while a conversion is shown.
            if (first != null && LiveConversionPolicy.shouldConvert(reading, firstText)
                    && !firstText.equals(shown)) {
                show(firstText, first);
            } else if (first != null && firstText != null && firstText.equals(shown)) {
                candidate = first;
            } else if (first != null && reading.equals(firstText)) {
                // Zenz put the reading itself first: show the reading again, so Enter goes to
                // Mozc and the superseded conversion is neither shown nor committed.
                restoreReading();
            }
            return;
        }
        generation++;
        shown = null;
        ime = currentIme;
        reading = composing;
        candidate = first;
        candidateText = firstText;
        if (!LiveConversionPolicy.shouldConvert(composing, firstText)) {
            return;
        }
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
        }
        handler.postDelayed(new Convert(generation), settings.delayMs);
    }

    /** SimpleJapaneseIme.p entry: Enter commits a shown conversion; other keys cancel a pending one. */
    boolean onKey(Object currentIme, Object event) {
        if (event == null) {
            return false;
        }
        generation++;
        if (shown == null || currentIme != ime || candidate == null) {
            return false;
        }
        int code = GboardJapaneseImeAccess.keyCode(event);
        try {
            if (!shown.equals(GboardJapaneseImeAccess.composing(currentIme))) {
                shown = null;
                return false;
            }
            if (code != GboardJapaneseImeAccess.KEYCODE_ENTER) {
                return false;
            }
            Object committing = candidate;
            reset();
            GboardJapaneseImeAccess.commitCandidate(currentIme, committing);
            return true;
        } catch (ReflectiveOperationException failure) {
            Log.w(GboardJapaneseCandidatePipeline.TAG, "live conversion: commit failed", failure);
            reset();
            return false;
        }
    }

    private void show(String text, Object source) {
        try {
            GboardJapaneseImeAccess.showComposing(ime, text);
            shown = text;
            candidate = source;
            candidateText = text;
        } catch (ReflectiveOperationException failure) {
            Log.w(GboardJapaneseCandidatePipeline.TAG, "live conversion: show failed", failure);
            reset();
        }
    }

    private void restoreReading() {
        Object currentIme = ime;
        String text = reading;
        reset();
        try {
            GboardJapaneseImeAccess.showComposing(currentIme, text);
        } catch (ReflectiveOperationException failure) {
            Log.w(GboardJapaneseCandidatePipeline.TAG, "live conversion: restore failed", failure);
        }
    }

    private void reset() {
        generation++;
        ime = null;
        reading = null;
        candidate = null;
        candidateText = null;
        shown = null;
    }

    /**
     * The first of the leading candidates that is Mozc's conversion of exactly {@code reading}:
     * predictions (longer readings) and romaji glide readings are skipped.
     */
    private static Object firstConversion(List<Object> candidates, String reading) {
        int limit = Math.min(candidates.size(), SEARCH_LIMIT);
        for (int i = 0; i < limit; i++) {
            Object candidate = candidates.get(i);
            if (GboardJapaneseImeAccess.convertsReading(candidate, reading)) {
                return candidate;
            }
        }
        return null;
    }

    private final class Convert implements Runnable {
        private final int expected;

        Convert(int expected) {
            this.expected = expected;
        }

        @Override
        public void run() {
            if (expected != generation || ime == null || candidateText == null) {
                return;
            }
            try {
                if (!reading.equals(GboardJapaneseImeAccess.composing(ime))) {
                    return;
                }
            } catch (ReflectiveOperationException failure) {
                return;
            }
            show(candidateText, candidate);
        }
    }
}
