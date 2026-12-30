package app.southstar21.extension.shared.bar;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A look of the bar as a short code, like SS21-RG1-Q900-1PMQ-0NM5-Q8Q: what a garage shares, loads and
 * saves looks as. After SS21 come the app's letter ({@link #APPS}, {@link BarApp#codeLetter}), G for the
 * glass bar or E for the Expressive ones, and the format's number. A garage only takes its own.
 *
 * <p>The code lists only the settings that differ from {@link #FIELDS}' base values, each in as
 * few bits as its range needs, then a 16-bit checksum, in Crockford base32 (no I, L, O or U, so it
 * survives being read out or typed). The fields, their order, ranges and base values are fixed
 * for format 1: a setting added later goes in a format 2, which older patches turn down
 * instead of loading half of it. Plain Java, so it can be tested off the phone.
 */
public final class LookCode {
    /**
     * The apps with codes, by letter. Never change or reuse one: shared codes depend on them.
     * Instagram's came first and has none.
     */
    static final String APPS = "RXYPM";
    private static final String[] APP_NAMES = {"Reddit", "X", "YouTube", "Pinterest", "YouTube Music"}; // i18n: skip
    private static final String FIRST_APP = "Instagram";
    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
    /** The Tint option that uses the custom color. */
    static final int CUSTOM_TINT = 8;
    static final String TINT_KEY = "liquid_glass_tint";
    static final String CUSTOM_COLOR_KEY = "liquid_glass_tint_custom";

    /** A setting in the code: its key, range and the value it has when the code leaves it out. */
    public static final class Field {
        final String key;
        final int min, max, base;
        final int bits;

        public Field(String key, int min, int max, int base) {
            this.key = key;
            this.min = min;
            this.max = max;
            this.base = base;
            int span = max - min, b = 0;
            while ((1L << b) <= span) b++;
            this.bits = Math.max(1, b);
        }
    }

    private static Field f(String key, int min, int max, int base) {
        return new Field("liquid_glass_" + key, min, max, base);
    }

    /**
     * Format 1. Never change, reorder or remove these: shared codes depend on them. A base value isn't
     * the setting's default: one that differs (southstar21_style) is written into the code.
     */
    static final Field[] FIELDS = {
            f("southstar21_style", 0, 1, 0),
            f("blur_radius", 0, 40, 4),
            f("refraction", 0, 100, 60),
            f("opacity", 0, 100, 86),
            f("vibrancy", 50, 200, 125),
            f("edge_clarity", 0, 100, 55),
            f("rim", 0, 200, 100),
            f("glare", 0, 100, 30),
            f("shadow", 0, 100, 50),
            // Room for 16 tints, so new swatches fit format 1.
            f("tint", 0, 15, 0),
            f("tilt_light", 0, 1, 0),
            f("height", 48, 84, 64),
            f("side_margin", 0, 60, 22),
            f("bottom_gap", 0, 40, 8),
            f("roundness", 10, 100, 100),
            f("tab_inset", 0, 40, 10),
            f("selection_shade", 0, 300, 100),
            f("selection_width", 0, 30, 10),
            f("selection_inset", 0, 14, 4),
            f("glassy_pill", 0, 1, 0),
            f("glass_while_dragging", 0, 1, 0),
            f("edge_colors", 0, 100, 50),
            f("drop_size", 100, 170, 130),
            // The custom tint's color (RGB), only there when the tint is Custom.
            new Field(CUSTOM_COLOR_KEY, 0, 0xFFFFFF, 0x5E5CE6),
    };

    private static Field e(String key, int min, int max, int base) {
        return new Field("expressive_" + key, min, max, base);
    }

    /** The Expressive bars' format 1. The same goes for these: never change, reorder or remove them. */
    static final Field[] EXPRESSIVE_FIELDS = {
            // Room for more bars, colors, fills and shapes.
            e("bar", 0, 15, 0),
            e("bar_colors", 0, 31, 0),
            e("bar_names", 0, 1, 1),
            e("fill", 0, 7, 0),
            e("shape", 0, 31, 0),
            e("spin", 0, 1, 1),
            e("corners", 0, 100, 100),
            e("size", 80, 115, 100),
            e("spread", 80, 125, 100),
            e("icons", 80, 125, 100),
            e("gap", 0, 40, 8),
            e("shadow", 0, 100, 50),
            e("bounce", 0, 100, 50),
            e("speed", 60, 160, 100),
            e("glow", 0, 100, 100),
            e("glow_edges", 0, 1, 1),
            new Field("expressive_bar_colors_custom", 0, 0xFFFFFF, 0x5E5CE6),
    };
    /** The Colors option that uses the custom color. */
    static final int CUSTOM_COLORS = 10;

    /**
     * Added to format 1 later, for both kinds: after everything else, and only in codes where one of them
     * isn't at its base value, so the codes from before stay as they are. Like the others, never change,
     * reorder or remove them; one more needs a list of its own.
     */
    static final Field[] LATER = {
            f("frosted_edges", 0, 1, 1),
            new Field("glass_look_edge_only", 0, 1, 0),
    };

    /**
     * In the checksum of a code that has those. A checksum of a few bits more can be the shorter one's moved
     * along by just as many: without this, one such code in eight would read as if it had none of them.
     */
    private static final int LATER_MARK = 0xA5A5;

    /** This app's codes for the glass bar, and for the Expressive ones. */
    static LookCode glass() {
        return new LookCode(BarKit.app().codeLetter(), false);
    }

    static LookCode expressive() {
        return new LookCode(BarKit.app().codeLetter(), true);
    }

    /** Why a code didn't load, worded for the person who pasted it. */
    static final class BadCode extends Exception {
        BadCode(String message) {
            super(message);
        }
    }

    private final boolean isExpressive;
    /** What follows SS21: the app's letter and the bar's. */
    private final String tag;
    final String prefix;
    private final Field[] fields, later;
    /** The setting with the Custom option, that option, and where its color is. */
    private final String colorKey, customKey;
    private final int custom;

    /** Where Load a code is, for {@link #shareText}, or null for where the kit's own garages are. */
    private final String where;

    LookCode(char app, boolean expressive) {
        this(app, expressive, expressive ? EXPRESSIVE_FIELDS : FIELDS, LATER,
                expressive ? "expressive_bar_colors" : TINT_KEY, expressive ? CUSTOM_COLORS : CUSTOM_TINT, null);
    }

    private LookCode(char app, boolean expressive, Field[] fields, Field[] later, String colorKey, int custom, String where) {
        if (APPS.indexOf(app) < 0) throw new IllegalArgumentException("No app has the letter " + app);
        isExpressive = expressive;
        tag = "" + app + (expressive ? 'E' : 'G');
        prefix = "SS21-" + tag + "1-";
        this.fields = fields;
        this.later = later;
        this.colorKey = colorKey;
        customKey = colorKey != null ? colorKey + "_custom" : null;
        this.custom = custom;
        this.where = where;
    }

    /**
     * Codes for this app's own glass garage ({@link GarageSource#codes}), under its letter. They hold
     * {@code fields} and nothing else, in this order: from the first shared code on never change,
     * reorder or remove one, and leave room in the ranges of choices.
     *
     * @param where how to get to Load a code in the app's menu, in English with "&gt;" between: "Glass garage &gt; Looks &gt; Load a code"
     */
    public static LookCode own(String where, Field... fields) {
        return new LookCode(BarKit.app().codeLetter(), false, fields.clone(), new Field[0], null, 0, where);
    }

    private String notACode() {
        return Tr.f("That isn't a code. They start with %s.", prefix.substring(0, prefix.length() - 1));
    }

    /** Whose code {@code text} is, when it isn't one of these: another app's, or the other bar's. */
    private String belongsElsewhere(String text) {
        for (int app = 0; app < APPS.length(); app++) {
            for (char bar : new char[]{'G', 'E'}) {
                String other = "" + APPS.charAt(app) + bar;
                if (other.equals(tag) || find(text, other) == null) continue;
                if (other.charAt(0) != tag.charAt(0)) return forApp(APP_NAMES[app]);
                return isExpressive ? "That code is for the glass bar: load it in the Glass garage."
                        : "That code is for the Expressive bars: load it in the Expressive garage.";
            }
        }
        return find(text, "G") != null || find(text, "E") != null ? forApp(FIRST_APP) : null;
    }

    private static String forApp(String name) {
        return Tr.f("That code is for %1$s: it only loads there, not in %2$s.", name, BarKit.app().name());
    }

    /** {@code values}: by setting key, booleans as 0 or 1, as the garage's draft holds them. */
    String write(Map<String, Integer> values) {
        Integer color = colorKey != null ? values.get(colorKey) : null;
        boolean custom = color != null && color == this.custom;
        Bits bits = new Bits();
        add(bits, fields, values, custom);
        int mark = 0;
        for (Field field : later) {
            Integer v = values.get(field.key);
            if (v == null || v == field.base) continue;
            add(bits, later, values, custom);
            mark = LATER_MARK;
            break;
        }
        bits.add(crc16(bits, bits.size()) ^ mark, 16);
        String body = bits.toBase32();
        StringBuilder out = new StringBuilder(prefix);
        for (int i = 0; i < body.length(); i++) {
            if (i > 0 && i % 4 == 0) out.append('-');
            out.append(body.charAt(i));
        }
        return out.toString();
    }

    /** Which of {@code fields} differ from their base values, and then what those are. */
    private void add(Bits bits, Field[] fields, Map<String, Integer> values, boolean custom) {
        int[] value = new int[fields.length];
        boolean[] present = new boolean[fields.length];
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            Integer v = values.get(field.key);
            if (v == null) continue;
            int x = field.key.equals(customKey) ? v & 0xFFFFFF : v;
            if (field.key.equals(customKey) && !custom) continue;
            x = Math.max(field.min, Math.min(field.max, x));
            if (x == field.base) continue;
            value[i] = x;
            present[i] = true;
        }
        for (boolean p : present) bits.add(p ? 1 : 0, 1);
        for (int i = 0; i < fields.length; i++) {
            if (present[i]) bits.add(value[i] - fields[i].min, fields[i].bits);
        }
    }

    /**
     * The build in {@code text}: a code alone, or somewhere in a message (as shared). Every look
     * setting gets a value (the base value where the code leaves it out), the custom color only
     * with the Custom tint.
     */
    Map<String, Integer> read(String text) throws BadCode {
        String found = findIn(text);
        if (found == null) {
            String elsewhere = belongsElsewhere(text);
            throw new BadCode(elsewhere != null ? elsewhere : notACode());
        }
        try {
            return decodeFound(found);
        } catch (BadCode bad) {
            // Typed with spaces between its groups ("SS21 RG1 Q900 ..."): the whole of it, then less
            // and less of it, so words after the code don't count as part of it.
            String spaced = findSpaced(text);
            if (spaced != null) {
                for (int end = spaced.length(); end > found.length(); end = spaced.lastIndexOf(' ', end - 1)) {
                    try {
                        return decodeFound(spaced.substring(0, end));
                    } catch (BadCode ignored) {
                        // Shorter, then.
                    }
                }
            }
            // Followed by "-" and a word: the code without it.
            for (int end = found.lastIndexOf('-'); end > prefix.length(); end = found.lastIndexOf('-', end - 1)) {
                try {
                    return decodeFound(found.substring(0, end));
                } catch (BadCode ignored) {
                    // Shorter, then.
                }
            }
            throw bad;
        }
    }

    private Map<String, Integer> decodeFound(String found) throws BadCode {
        String clean = found.toUpperCase(Locale.ROOT).replaceAll("[\\s-]", "");
        int at = 4 + tag.length();
        if (!clean.startsWith("SS21" + tag)) throw new BadCode(notACode());
        if (clean.length() == at) throw new BadCode("This code is cut short: copy the whole of it.");
        // The format: one character after the letters, so a code typed without its dashes still reads.
        char version = clean.charAt(at);
        if (version == 'I' || version == 'L') version = '1';
        if (version != '1') {
            if (ALPHABET.indexOf(version) > 1) {
                throw new BadCode("This build is from a newer version of the patches. Update to load it.");
            }
            throw new BadCode(notACode());
        }
        Bits bits = Bits.fromBase32(clean.substring(at + 1));
        if (bits == null) throw new BadCode("This code has a typo in it: check it against the original.");
        Map<String, Integer> values = new HashMap<>();
        try {
            take(bits, fields, values);
            int end = bits.position();
            boolean whole = endsAt(bits, end, 0);
            for (Field field : later) values.put(field.key, field.base);
            if (!whole && later.length > 0) {
                bits.goTo(end);
                try {
                    take(bits, later, values);
                    whole = endsAt(bits, bits.position(), LATER_MARK);
                } catch (IndexOutOfBoundsException e) {
                    // It doesn't have those, then: the checksum is wrong.
                }
            }
            if (!whole) throw new BadCode("This code has a typo in it: check it against the original.");
        } catch (IndexOutOfBoundsException e) {
            throw new BadCode("This code is cut short: copy the whole of it.");
        }
        if (customKey == null) return values;
        Integer color = values.get(customKey);
        // The Custom tint with no color in the code: the color was the base one, left out like any other.
        if (color == null && values.get(colorKey) == custom) color = fields[fields.length - 1].base;
        if (color != null) values.put(customKey, color | 0xFF000000);
        return values;
    }

    private void take(Bits bits, Field[] fields, Map<String, Integer> values) throws BadCode {
        boolean[] present = new boolean[fields.length];
        for (int i = 0; i < fields.length; i++) present[i] = bits.read(1) == 1;
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            if (present[i]) {
                int v = bits.read(field.bits) + field.min;
                if (v > field.max) throw new BadCode("This code has a typo in it: check it against the original.");
                values.put(field.key, v);
            } else if (!field.key.equals(customKey)) {
                values.put(field.key, field.base);
            }
        }
    }

    /** Whether the checksum of the first {@code payload} bits is next, and nothing after it. */
    private static boolean endsAt(Bits bits, int payload, int mark) {
        return bits.read(16) == (crc16(bits, payload) ^ mark) && bits.restIsPadding();
    }

    /**
     * {@code text} in capitals, letter by letter, so each stays where it was: as a whole, "\u00DF"
     * becomes "SS" and everything after it moves along.
     */
    private static String upperInPlace(String text) {
        char[] letters = text.toCharArray();
        for (int i = 0; i < letters.length; i++) letters[i] = Character.toUpperCase(letters[i]);
        return new String(letters);
    }

    /** The first thing in {@code text} that looks like one of these codes, or null. */
    String findIn(String text) {
        return find(text, tag);
    }

    private static String find(String text, String tag) {
        if (text == null) return null;
        String upper = upperInPlace(text);
        for (int start = upper.indexOf("SS21"); start >= 0; start = upper.indexOf("SS21", start + 1)) {
            int at = start + 4;
            while (at < upper.length() && (upper.charAt(at) == '-' || upper.charAt(at) == ' ')) at++;
            // Then the letters and the format's digit ("SS21 Gold" in a name isn't one).
            if (!upper.startsWith(tag, at)) continue;
            int format = at + tag.length();
            // "SS21-RG" and nothing after it: a code cut short.
            if (format == upper.length()) return text.substring(start);
            char digit = upper.charAt(format);
            if (!Character.isDigit(digit) && digit != 'I' && digit != 'L') continue;
            // Before it, a letter or digit would make it part of a word.
            if (start > 0 && Character.isLetterOrDigit(upper.charAt(start - 1))) continue;
            int end = at;
            while (end < upper.length()) {
                char c = upper.charAt(end);
                if (Character.isLetterOrDigit(c) || c == '-') end++;
                else break;
            }
            return text.substring(start, end);
        }
        return null;
    }

    /**
     * {@link #findIn}'s code, run on over spaces between its groups of letters, as when it's read
     * out or typed with spaces; or null if there is no code. It may run into words after the code.
     */
    private String findSpaced(String text) {
        String found = findIn(text);
        if (found == null) return null;
        int start = text.indexOf(found), end = start + found.length();
        while (end < text.length() && text.charAt(end) == ' ') {
            int next = end;
            while (next < text.length() && text.charAt(next) == ' ') next++;
            int word = next;
            while (word < text.length() && (Character.isLetterOrDigit(text.charAt(word)) || text.charAt(word) == '-')) word++;
            if (word == next) break;
            end = word;
        }
        return text.substring(start, end).replaceAll(" +", " ");
    }

    /** What Share sends: the build's name and code, and where to paste it. */
    String shareText(String name, String code) {
        // The name stays in curly quotes in every language: nameFrom finds it by them.
        String app = BarKit.app().name();
        if (where != null) {
            return Tr.f("My glass bar build \u201C%1$s\u201D for southstar21 Patches: %2$s", name, code)
                    + "\n" + Tr.f("To try it in %1$s: %2$s.", app, Tr.t(where));
        }
        return isExpressive
                ? Tr.f("My Expressive bar build \u201C%1$s\u201D for southstar21 Patches: %2$s", name, code)
                + "\n" + Tr.f("To try it in %s: Navigation bar > Expressive garage > Looks > Load a code.", app)
                : Tr.f("My glass bar build \u201C%1$s\u201D for southstar21 Patches: %2$s", name, code)
                + "\n" + Tr.f("To try it in %s: Navigation bar > Glass garage > Looks > Load a code.", app);
    }

    /** The build's name in a shared message: the first quoted words before the code, or null. */
    String nameFrom(String text) {
        if (text == null) return null;
        String code = findIn(text);
        int end = code != null ? text.indexOf(code) : text.length();
        String before = text.substring(0, Math.max(0, end));
        // In curly quotes, as Share writes it, a name may hold straight ones: My "neon" look.
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\u201C([^\u201C\u201D\n]{1,40})\u201D")
                .matcher(before);
        if (!m.find()) {
            m = java.util.regex.Pattern.compile("[\u201C\"]([^\u201C\u201D\"\n]{1,40})[\u201D\"]").matcher(before);
            if (!m.find()) return null;
        }
        String name = m.group(1).trim();
        return name.isEmpty() ? null : name;
    }

    /**
     * CRC-16 (CCITT, polynomial 0x1021, starting at 0xFFFF) over the first {@code count} bits, a
     * bit at a time: it catches any one mistyped letter, and a letter that shifts the fields
     * after it gets past 1 time in 65,536.
     */
    private static int crc16(Bits bits, int count) {
        int crc = 0xFFFF;
        for (int i = 0; i < count; i++) {
            int top = ((crc >> 15) & 1) ^ bits.get(i);
            crc = (crc << 1) & 0xFFFF;
            if (top != 0) crc ^= 0x1021;
        }
        return crc;
    }

    /** A growable list of bits, written and read most significant first. */
    private static final class Bits {
        private byte[] data = new byte[64];
        private int size, cursor;

        void add(int value, int count) {
            for (int i = count - 1; i >= 0; i--) {
                if (size == data.length) data = java.util.Arrays.copyOf(data, size * 2);
                data[size++] = (byte) ((value >>> i) & 1);
            }
        }

        int get(int i) {
            if (i >= size) throw new IndexOutOfBoundsException();
            return data[i];
        }

        int size() {
            return size;
        }

        int read(int count) {
            int v = 0;
            for (int i = 0; i < count; i++) v = (v << 1) | get(cursor++);
            return v;
        }

        void goTo(int position) {
            cursor = position;
        }

        int position() {
            return cursor;
        }

        /** What's left after the checksum: fewer than five bits, all zero, from rounding up to a letter. */
        boolean restIsPadding() {
            if (size - cursor >= 5) return false;
            for (int i = cursor; i < size; i++) if (data[i] != 0) return false;
            return true;
        }

        String toBase32() {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < size; i += 5) {
                int v = 0;
                for (int k = 0; k < 5; k++) v = (v << 1) | (i + k < size ? data[i + k] : 0);
                s.append(ALPHABET.charAt(v));
            }
            return s.toString();
        }

        static Bits fromBase32(String s) {
            Bits b = new Bits();
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                // Crockford's look-alikes.
                if (c == 'O') c = '0';
                else if (c == 'I' || c == 'L') c = '1';
                int v = ALPHABET.indexOf(c);
                if (v < 0) return null;
                b.add(v, 5);
            }
            return b;
        }
    }
}
