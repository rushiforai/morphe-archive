package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Puts the romaji glide readings ranked 2..N (and mixed English words) into the kana keyboard's
 * candidate row, right after Mozc's first candidate, and swaps the composition when one is tapped.
 *
 * <p>The row is shown only while the composing text is exactly {@code prefix + one of the readings},
 * so typing, deleting or committing hides it without extra bookkeeping. Obfuscated names are those of
 * Gboard 18.8.3: candidate ozm (a = text, m = IME data), builder ozj.</p>
 */
public final class GboardRomajiCandidateRow {
    static final int MAX_ALTERNATIVES = 4;
    /** Shown before a glide alternative so it stands apart from Mozc's own candidates. */
    static final String MARKER = "\u25b7";
    /**
     * Kana readings scoring this far below the best kana reading (Sumire's CTC + LM log score) are
     * dropped; English words carry synthetic scores and are kept.
     */
    static final double MAX_SCORE_GAP = 6.0;
    /** A reading cannot start with a small kana or the long vowel mark. */
    private static final String INVALID_FIRST = "\u3041\u3043\u3045\u3047\u3049\u3063\u3083\u3085\u3087\u308e\u3095\u3096\u30fc";
    private static final String TAG = "GboardJaRomajiGlide";

    /** Replaces the composition with {@code prefix + reading}; implemented by the runtime. */
    interface Delivery {
        void replace(Object ime, Object context, String prefix, GboardRomajiReading reading) throws Exception;
    }

    /** The ozm.m value of a candidate inserted by this class. */
    static final class Alternative {
        final GboardRomajiReading reading;

        Alternative(GboardRomajiReading reading) {
            this.reading = reading;
        }

        @Override
        public String toString() {
            return "romaji-glide:" + reading.text;
        }
    }

    private static final class State {
        final String prefix;
        final List<GboardRomajiReading> readings;
        final WeakReference<Object> context;
        final Delivery delivery;

        State(String prefix, List<GboardRomajiReading> readings, Object context, Delivery delivery) {
            this.prefix = prefix;
            this.readings = readings;
            this.context = new WeakReference<Object>(context);
            this.delivery = delivery;
        }
    }

    private static volatile State state;

    private GboardRomajiCandidateRow() {
    }

    /** Remembers the readings of the latest glide; {@code prefix} is the composition before it. */
    static void remember(String prefix, List<GboardRomajiReading> readings, Object context, Delivery delivery) {
        if (readings == null || readings.size() < 2 || delivery == null) {
            state = null;
            return;
        }
        state = new State(prefix == null ? "" : prefix,
                Collections.unmodifiableList(new ArrayList<GboardRomajiReading>(readings)), context, delivery);
    }

    static void clear() {
        state = null;
    }

    /**
     * The readings to offer while {@code composing} is {@code prefix + reading}: every other distinct
     * reading, in rank order, at most {@link #MAX_ALTERNATIVES}. Empty when the composition differs.
     */
    static List<GboardRomajiReading> alternatives(String prefix, List<GboardRomajiReading> readings,
            String composing) {
        if (composing == null || readings == null || !composing.startsWith(prefix)) {
            return Collections.emptyList();
        }
        String current = composing.substring(prefix.length());
        boolean matches = false;
        for (GboardRomajiReading reading : readings) {
            if (reading != null && current.equals(reading.text)) {
                matches = true;
                break;
            }
        }
        if (!matches) {
            return Collections.emptyList();
        }
        double bestKana = Double.NEGATIVE_INFINITY;
        for (GboardRomajiReading reading : readings) {
            if (reading != null && reading.text != null && !GboardMozcComposition.isLatin(reading.text)) {
                bestKana = Math.max(bestKana, reading.score);
            }
        }
        Set<String> seen = new HashSet<String>();
        seen.add(current);
        List<GboardRomajiReading> result = new ArrayList<GboardRomajiReading>();
        for (GboardRomajiReading reading : readings) {
            if (reading == null || reading.text == null || reading.text.isEmpty() || !isPlausible(reading, bestKana)
                    || !seen.add(reading.text)) {
                continue;
            }
            result.add(reading);
            if (result.size() == MAX_ALTERNATIVES) {
                break;
            }
        }
        return result;
    }

    /** English words always; kana readings when well-formed and close enough to the best one. */
    static boolean isPlausible(GboardRomajiReading reading, double bestKana) {
        if (GboardMozcComposition.isLatin(reading.text)) {
            return true;
        }
        if (INVALID_FIRST.indexOf(reading.text.charAt(0)) >= 0) {
            return false;
        }
        return Double.isNaN(reading.score) || Double.isInfinite(bestKana)
                || reading.score >= bestKana - MAX_SCORE_GAP;
    }

    /**
     * JapanesePrimeKeyboard.c(List, ozm, Z) entry hook: returns the candidate list to render, with the
     * glide alternatives inserted after the first candidate when they apply.
     */
    public static Object augmentCandidates(Object keyboard, Object candidates) {
        try {
            State current = state;
            if (current == null || keyboard == null || !(candidates instanceof List)
                    || ((List<?>) candidates).isEmpty() || GboardJapaneseRomajiGlide.isGliding()) {
                return candidates;
            }
            List<?> list = (List<?>) candidates;
            String composing = GboardMozcComposition.composing(GboardJapaneseRomajiGlide.japaneseIme());
            List<GboardRomajiReading> alternatives = alternatives(current.prefix, current.readings, composing);
            if (alternatives.isEmpty()) {
                return candidates;
            }
            Set<String> shown = new HashSet<String>();
            for (Object candidate : list) {
                if (candidate == null || field(candidate, "m") instanceof Alternative) {
                    return candidates;
                }
                Object text = field(candidate, "a");
                if (text != null) {
                    shown.add(text.toString());
                }
            }
            ClassLoader loader = keyboard.getClass().getClassLoader();
            Class<?> builderType = Class.forName("ozj", false, loader);
            List<Object> augmented = new ArrayList<Object>(list);
            int index = 1;
            for (GboardRomajiReading reading : alternatives) {
                String text = current.prefix + reading.text;
                if (!shown.add(text)) {
                    continue;
                }
                Object builder = builderType.getConstructor().newInstance();
                builderType.getField("a").set(builder, MARKER + text);
                builderType.getField("m").set(builder, new Alternative(reading));
                augmented.add(index++, builderType.getMethod("a").invoke(builder));
            }
            return augmented;
        } catch (Throwable failure) {
            Log.w(TAG, "romaji glide: candidate row failed", failure);
            return candidates;
        }
    }

    /**
     * SimpleJapaneseIme.t(ozm, Z) entry hook: true when the candidate is a glide alternative, which
     * this method then applies; false lets the stock Mozc selection run.
     */
    public static boolean selectCandidate(Object ime, Object candidate, boolean commit) {
        Object data;
        try {
            data = candidate == null ? null : field(candidate, "m");
        } catch (Throwable failure) {
            return false;
        }
        if (!(data instanceof Alternative)) {
            return false;
        }
        if (!commit) {
            return true;
        }
        State current = state;
        if (current == null) {
            return true;
        }
        GboardRomajiReading reading = ((Alternative) data).reading;
        try {
            current.delivery.replace(ime, current.context.get(), current.prefix, reading);
            GboardJapaneseRomajiGlide.log("romaji glide: picked " + reading.text + " from the candidate row");
        } catch (Throwable failure) {
            Log.w(TAG, "romaji glide: candidate row selection failed", failure);
        }
        return true;
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Continue with the superclass.
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + "." + name);
    }
}
