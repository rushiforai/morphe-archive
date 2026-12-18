package app.laftel.extension.player;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import app.laftel.extension.bundle.RuntimeBundle;
import app.laftel.extension.settings.PatchSettings;

/**
 * Playback speed list of the video player's speed drawer (Playback speeds patch).
 *
 * The list is a Hermes literal array ({@code NewArrayWithBuffer}) read once by the player drawer
 * module. The patch registers two runtime bundle edits in group {@link #GROUP}:
 * <ul>
 *   <li>{@code insn:<a>,<b>}: the instruction window; bytes a..a+1 and b..b+1 are the array's
 *   preallocated size and literal count (uint16 LE).</li>
 *   <li>{@code buffer:<head>,<tail>}: the literal buffer. The first {@code head} bytes and the last
 *   {@code tail} bytes are shared with other literals (Hermes deduplicates buffers) and are never
 *   changed. The head is the tag of a run of two numbers plus the first bytes of the first
 *   double; the tail is a run of one integer, 2.</li>
 * </ul>
 * Speeds are stored as quarter steps (0.25x units), so they compare exactly.
 */
public final class PlaybackSpeeds {

    /** Runtime bundle group and settings key of the Playback speeds patch. */
    public static final String GROUP = "playback_speeds";

    private static final String PREF_ENABLED = "playback_speeds.enabled";
    private static final String PREF_LIST = "playback_speeds.list";

    /** Slowest and fastest speed in quarter steps: 0.25x to 3x. */
    public static final int MIN_QUARTERS = 1;
    public static final int MAX_QUARTERS = 12;
    /** 1x. Always in the list: the app's default rate. */
    public static final int NORMAL_QUARTERS = 4;

    /** The app's own list: 0.5, 0.75, 1, 1.25, 1.5, 1.75, 2. */
    public static final List<Integer> ORIGINAL = Collections.unmodifiableList(
            Arrays.asList(2, 3, 4, 5, 6, 7, 8));

    // Hermes serialized literal tags: high nibble type, low nibble count (1..15).
    private static final int TAG_NUMBER = 0x30; // IEEE double, 8 bytes
    private static final int TAG_INTEGER = 0x70; // int32, 4 bytes
    private static final int MAX_RUN = 15;

    /** List the running JS bundle uses; set when a patched bundle with the edit is prepared. */
    private static volatile List<Integer> activeList = ORIGINAL;

    private PlaybackSpeeds() {
    }

    // ---- settings ----

    /** The switch. On by default: applying the patch means wanting the custom list. */
    public static boolean isSwitchOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_ENABLED, true);
    }

    /** @return whether the value was saved. */
    public static boolean setSwitchOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        // commit, not apply: the user may restart the process right after this.
        return prefs != null && prefs.edit().putBoolean(PREF_ENABLED, on).commit();
    }

    /** Saved list, or {@link #ORIGINAL} if none or invalid. */
    public static List<Integer> getList() {
        SharedPreferences prefs = PatchSettings.prefs();
        List<Integer> parsed = parse(prefs == null ? null : prefs.getString(PREF_LIST, null));
        return parsed != null ? parsed : ORIGINAL;
    }

    /** @return whether the list was saved. */
    public static boolean setList(List<Integer> quarters) {
        List<Integer> list = normalize(quarters);
        if (list == null || !fits(list)) throw new IllegalArgumentException("Bad speed list " + quarters);
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && prefs.edit().putString(PREF_LIST, format(list)).commit();
    }

    /** The list the next start will use. */
    public static List<Integer> getEffectiveList() {
        return isSwitchOn() ? getList() : ORIGINAL;
    }

    /** True if the edit is needed: the switch is on and the saved list is not the app's own. */
    public static boolean isEnabled() {
        return !getEffectiveList().equals(ORIGINAL);
    }

    public static List<Integer> getActiveList() {
        return activeList;
    }

    /** Settings variant for the runtime bundle cache key. */
    public static String variantKey() {
        return format(getEffectiveList());
    }

    /** Called by RuntimeBundle once a patched bundle with this list is going to load. */
    public static void markActive(String variant) {
        List<Integer> list = parse(variant);
        if (list != null) activeList = list;
    }

    // ---- bundle edits ----

    /** Returns {@code edit} rewritten for the list {@code variant}. Called by RuntimeBundle. */
    public static RuntimeBundle.Edit apply(RuntimeBundle.Edit edit, String variant) {
        List<Integer> list = parse(variant);
        if (list == null) throw new IllegalArgumentException("Bad speed list " + variant);
        String params = edit.params == null ? "" : edit.params;
        if (params.startsWith("insn:")) {
            int[] slots = parseInts(params.substring(5), 2);
            byte[] replacement = edit.original.clone();
            for (int slot : slots) {
                if (slot < 0 || slot + 1 >= replacement.length) {
                    throw new IllegalArgumentException("Speed list slot out of range: " + params);
                }
                replacement[slot] = (byte) list.size();
                replacement[slot + 1] = 0;
            }
            return edit.withReplacement(replacement);
        }
        if (params.startsWith("buffer:")) {
            int[] keep = parseInts(params.substring(7), 2);
            byte[] replacement = encode(list, edit.original, keep[0], keep[1]);
            if (replacement == null) throw new IllegalArgumentException("Speed list does not fit: " + variant);
            return edit.withReplacement(replacement);
        }
        throw new IllegalArgumentException("Unknown speed list edit params " + params);
    }

    /**
     * Whether {@code quarters} (a normalized list) fits the app's literal buffer, as the patch found
     * it in this APK. False if the patch was not applied.
     */
    public static boolean fits(List<Integer> quarters) {
        RuntimeBundle.Edit buffer = bufferEdit();
        if (buffer == null) return false;
        try {
            int[] keep = parseInts(buffer.params.substring(7), 2);
            return encode(quarters, buffer.original, keep[0], keep[1]) != null;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static volatile RuntimeBundle.Edit cachedBufferEdit;

    /** The literal buffer edit of this group from the patch spec, or null. */
    private static RuntimeBundle.Edit bufferEdit() {
        RuntimeBundle.Edit cached = cachedBufferEdit;
        if (cached != null) return cached;
        for (RuntimeBundle.Edit edit : RuntimeBundle.parseSpec()) {
            if (GROUP.equals(edit.group) && edit.params != null && edit.params.startsWith("buffer:")) {
                cachedBufferEdit = edit;
                return edit;
            }
        }
        return null;
    }

    /**
     * Encodes the list into a buffer of {@code original.length} bytes that keeps the first
     * {@code head} and the last {@code tail} bytes of {@code original}.
     *
     * <p>The first run must be the original one: two numbers (doubles), whose first bytes are
     * shared. The rest either ends before the tail (unused bytes become 0), or, when the last speed
     * is 2x, ends exactly at the tail so the shared tail (integer 2) is the last element.
     *
     * @return the new buffer, or null if the list does not fit.
     */
    static byte[] encode(List<Integer> quarters, byte[] original, int head, int tail) {
        if (quarters == null || quarters.size() < 2 || head < 1 || tail < 0) return null;
        int length = original.length;
        if (head + tail > length) return null;
        if ((original[0] & 0xFF) != (TAG_NUMBER | 2)) return null;

        byte[] out = new byte[length];
        out[0] = (byte) (TAG_NUMBER | 2);
        putDouble(out, 1, quarters.get(0) / 4.0);
        putDouble(out, 9, quarters.get(1) / 4.0);
        // The shared head must come out byte for byte the same.
        for (int i = 0; i < head; i++) {
            if (out[i] != original[i]) return null;
        }
        int pos = 17;
        int freeEnd = length - tail;
        List<Integer> rest = quarters.subList(2, quarters.size());

        // Case 1: everything before the tail.
        byte[] restBytes = encodeRest(rest, freeEnd - pos, false);
        if (restBytes == null && !rest.isEmpty() && quarters.get(quarters.size() - 1) == 8
                && isTailInteger2(original, freeEnd, tail)) {
            // Case 2: the shared tail is the last element (2x); the rest must end exactly at it.
            restBytes = encodeRest(rest.subList(0, rest.size() - 1), freeEnd - pos, true);
        }
        if (restBytes == null) return null;
        System.arraycopy(restBytes, 0, out, pos, restBytes.length);
        System.arraycopy(original, freeEnd, out, freeEnd, tail);
        return out;
    }

    private static boolean isTailInteger2(byte[] original, int at, int tail) {
        return tail == 5 && (original[at] & 0xFF) == (TAG_INTEGER | 1)
                && original[at + 1] == 2 && original[at + 2] == 0 && original[at + 3] == 0 && original[at + 4] == 0;
    }

    /**
     * Encodes {@code values} in at most {@code budget} bytes, or exactly {@code budget} bytes if
     * {@code exact}. Whole speeds can be integers (4 bytes) or doubles (8 bytes); runs of the same
     * type can be split, which costs one tag byte each. Returns null if impossible.
     */
    private static byte[] encodeRest(List<Integer> values, int budget, boolean exact) {
        int n = values.size();
        if (n == 0) return exact && budget != 0 ? null : new byte[0];
        if (budget < 0) return null;
        // Smallest encoding: integers where possible, maximal runs.
        boolean[] asInt = new boolean[n];
        boolean[] split = new boolean[n]; // split[i]: element i starts a new run
        for (int i = 0; i < n; i++) asInt[i] = values.get(i) % 4 == 0;
        if (!exact) {
            fillSplits(asInt, split);
            return size(values, asInt, split) <= budget ? write(values, asInt, split) : null;
        }
        // Exact size: search the type and split choices (n is small; budget is a few dozen bytes).
        int ints = 0;
        for (int i = 0; i < n; i++) if (asInt[i]) ints++;
        int[] intIndex = new int[ints];
        for (int i = 0, k = 0; i < n; i++) if (asInt[i]) intIndex[k++] = i;
        if (n > 12) return null;
        for (int typeMask = 0; typeMask < (1 << ints); typeMask++) {
            boolean[] types = new boolean[n];
            for (int k = 0; k < ints; k++) types[intIndex[k]] = (typeMask & (1 << k)) == 0;
            for (int splitMask = 0; splitMask < (1 << Math.max(0, n - 1)); splitMask++) {
                boolean[] splits = new boolean[n];
                splits[0] = true;
                for (int i = 1; i < n; i++) {
                    splits[i] = types[i] != types[i - 1] || (splitMask & (1 << (i - 1))) != 0;
                }
                if (!runsValid(splits)) continue;
                if (size(values, types, splits) == budget) return write(values, types, splits);
            }
        }
        return null;
    }

    private static void fillSplits(boolean[] asInt, boolean[] split) {
        int run = 0;
        for (int i = 0; i < asInt.length; i++) {
            split[i] = i == 0 || asInt[i] != asInt[i - 1] || run == MAX_RUN;
            run = split[i] ? 1 : run + 1;
        }
    }

    private static boolean runsValid(boolean[] splits) {
        int run = 0;
        for (boolean s : splits) {
            run = s ? 1 : run + 1;
            if (run > MAX_RUN) return false;
        }
        return true;
    }

    private static int size(List<Integer> values, boolean[] asInt, boolean[] split) {
        int size = 0;
        for (int i = 0; i < values.size(); i++) {
            if (split[i]) size++;
            size += asInt[i] ? 4 : 8;
        }
        return size;
    }

    private static byte[] write(List<Integer> values, boolean[] asInt, boolean[] split) {
        byte[] out = new byte[size(values, asInt, split)];
        int pos = 0;
        for (int i = 0; i < values.size(); i++) {
            if (split[i]) {
                int count = 1;
                while (i + count < values.size() && !split[i + count]) count++;
                out[pos++] = (byte) ((asInt[i] ? TAG_INTEGER : TAG_NUMBER) | count);
            }
            if (asInt[i]) {
                int v = values.get(i) / 4;
                out[pos] = (byte) v;
                out[pos + 1] = (byte) (v >> 8);
                out[pos + 2] = (byte) (v >> 16);
                out[pos + 3] = (byte) (v >> 24);
                pos += 4;
            } else {
                putDouble(out, pos, values.get(i) / 4.0);
                pos += 8;
            }
        }
        return out;
    }

    private static void putDouble(byte[] out, int pos, double value) {
        long bits = Double.doubleToLongBits(value);
        for (int i = 0; i < 8; i++) out[pos + i] = (byte) (bits >> (8 * i));
    }

    // ---- format ----

    /** Sorted, distinct, within 0.25x..3x and containing 1x; null otherwise. */
    public static List<Integer> normalize(List<Integer> quarters) {
        if (quarters == null) return null;
        TreeSet<Integer> set = new TreeSet<>(quarters);
        if (set.isEmpty() || set.first() < MIN_QUARTERS || set.last() > MAX_QUARTERS) return null;
        if (!set.contains(NORMAL_QUARTERS) || set.size() < 2) return null;
        return Collections.unmodifiableList(new ArrayList<>(set));
    }

    /** "0.5,1,1.5" */
    public static String format(List<Integer> quarters) {
        StringBuilder sb = new StringBuilder();
        for (int q : quarters) {
            if (sb.length() > 0) sb.append(',');
            sb.append(label(q));
        }
        return sb.toString();
    }

    /** 6 -> "1.5", 4 -> "1", 1 -> "0.25". */
    public static String label(int quarters) {
        int whole = quarters / 4;
        switch (quarters % 4) {
            case 1:
                return whole + ".25";
            case 2:
                return whole + ".5";
            case 3:
                return whole + ".75";
            default:
                return String.valueOf(whole);
        }
    }

    /** Parses "0.5,1,1.5"; null unless it is a valid list that fits. */
    static List<Integer> parse(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        List<Integer> quarters = new ArrayList<>();
        for (String part : raw.split(",")) {
            Integer q = parseQuarters(part.trim());
            if (q == null) return null;
            quarters.add(q);
        }
        List<Integer> list = normalize(quarters);
        return list != null && list.equals(quarters) && fits(list) ? list : null;
    }

    /** "1.25" -> 5; null unless a multiple of 0.25. */
    public static Integer parseQuarters(String text) {
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value)) return null;
            double quarters = value * 4;
            if (quarters < MIN_QUARTERS || quarters > MAX_QUARTERS) return null;
            long rounded = Math.round(quarters);
            if (Math.abs(quarters - rounded) > 1e-9) return null;
            return (int) rounded;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static int[] parseInts(String raw, int count) {
        String[] parts = raw.split(",");
        if (parts.length != count) throw new IllegalArgumentException("Bad params " + raw);
        int[] values = new int[count];
        for (int i = 0; i < count; i++) values[i] = Integer.parseInt(parts[i].trim());
        return values;
    }
}
