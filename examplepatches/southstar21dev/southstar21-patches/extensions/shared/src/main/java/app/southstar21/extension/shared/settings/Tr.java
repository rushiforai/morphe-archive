package app.southstar21.extension.shared.settings;

import android.content.Context;
import android.content.res.Resources;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The menu's language. Text is written in English in the code, and that English is the key: {@link #t}
 * gives the translation for the language in use, or the English when there isn't one. The tables come
 * from i18n/&lt;code&gt;.json, built into {@link TrData}.
 *
 * <p>The language is the phone's own by default, or Instagram's, or one picked in the menu; it only
 * changes the menu's text, never the app's. {@link #use} picks it, each time the menu opens.
 */
public final class Tr {
    /** Follow the phone's language. */
    public static final String SYSTEM = "system";
    /** Follow the app's language (its own language picker, when it has one). */
    public static final String APP = "app";

    private static final char SEP = '\u0001';

    private static volatile Map<String, String> table;
    private static volatile String code = "en";
    private static volatile Locale locale = Locale.ENGLISH;
    private static volatile String applied = "";

    private Tr() {
    }

    /**
     * Uses the language {@code choice} names: {@link #SYSTEM}, {@link #APP} or a language's code.
     * Falls back to English when there's no translation for it.
     */
    public static void use(Context context, String choice) {
        Locale wanted = wanted(context, choice);
        String found = TrData.CODES.length == 0 ? null : codeFor(wanted);
        String next = found != null ? found : "en";
        if (next.equals(applied)) return;
        applied = next;
        if (found == null) {
            table = null;
            code = "en";
            locale = Locale.ENGLISH;
            return;
        }
        table = parse(TrData.chunks(found));
        code = found;
        locale = Locale.forLanguageTag(found);
    }

    /** The language {@code choice} asks for, before checking there's a translation. */
    public static Locale wanted(Context context, String choice) {
        if (choice == null || choice.isEmpty() || SYSTEM.equals(choice)) {
            return first(Resources.getSystem());
        }
        if (APP.equals(choice)) return context != null ? first(context.getResources()) : Locale.ENGLISH;
        return Locale.forLanguageTag(choice);
    }

    private static Locale first(Resources resources) {
        try {
            Locale l = resources.getConfiguration().getLocales().get(0);
            return l != null ? l : Locale.ENGLISH;
        } catch (Throwable t) {
            return Locale.ENGLISH;
        }
    }

    /** The translation for {@code l}, by code: its exact tag first (pt-BR), then the language alone (pt); null for none. */
    public static String codeFor(Locale l) {
        if (l == null) return null;
        String tag = l.toLanguageTag();
        String lang = l.getLanguage();
        for (String c : TrData.CODES) if (c.equalsIgnoreCase(tag)) return c;
        for (String c : TrData.CODES) if (c.equalsIgnoreCase(lang)) return c;
        return null;
    }

    static Map<String, String> parse(String[] chunks) {
        StringBuilder all = new StringBuilder();
        for (String c : chunks) all.append(c);
        Map<String, String> out = new HashMap<>(all.length() / 60);
        int i = 0, n = all.length();
        while (i < n) {
            int k = all.indexOf(String.valueOf(SEP), i);
            if (k < 0) break;
            int v = all.indexOf(String.valueOf(SEP), k + 1);
            if (v < 0) v = n;
            out.put(all.substring(i, k), all.substring(k + 1, v));
            i = v + 1;
        }
        return out;
    }

    /** The language in use: "en" or a translation's code. */
    public static String code() {
        return code;
    }

    /** The language in use, for formatting numbers and dates. */
    public static Locale locale() {
        return locale;
    }

    /** Whether the menu's language is written right to left (Arabic, Persian). */
    public static boolean rtl() {
        return android.text.TextUtils.getLayoutDirectionFromLocale(locale) == android.view.View.LAYOUT_DIRECTION_RTL;
    }

    /** Whether the menu is in a language other than English. */
    public static boolean translated() {
        return table != null;
    }

    /** The translation of {@code english}, or itself. */
    public static String t(String english) {
        Map<String, String> m = table;
        if (m == null || english == null) return english;
        String s = m.get(english);
        return s != null ? s : english;
    }

    /** As {@link #t(String)}; text with styling (not a plain String) is left as it is. */
    public static CharSequence t(CharSequence text) {
        return text instanceof String ? t((String) text) : text;
    }

    /**
     * {@code english} translated, then formatted with {@code args} ({@code %s}, {@code %1$s}...): for
     * text with a number or a name in it, so a translation can put them where its grammar wants.
     */
    public static String f(String english, Object... args) {
        try {
            return String.format(locale, t(english), args);
        } catch (Throwable e) {
            // A translation with a broken placeholder: the English still works.
            try {
                return String.format(Locale.ENGLISH, english, args);
            } catch (Throwable again) {
                return english;
            }
        }
    }

    /** {@code one} when {@code count} is 1, else {@code other}, translated and formatted with the count. */
    public static String n(long count, String one, String other) {
        return f(count == 1 ? one : other, count);
    }

    /** A place in the menu, "Look > Font": translated whole when it can be, else step by step. */
    public static String path(String path) {
        if (path == null || table == null) return path;
        String whole = table.get(path);
        if (whole != null) return whole;
        String[] steps = path.split(" > ", -1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < steps.length; i++) {
            if (i > 0) out.append(" > ");
            out.append(t(steps[i]));
        }
        return out.toString();
    }

    /** "a", "a and b", "a, b and c": a list in a sentence, the "and" translated. */
    public static String list(java.util.List<String> items) {
        int n = items.size();
        if (n == 0) return "";
        if (n == 1) return items.get(0);
        String head = items.get(0);
        for (int i = 1; i < n - 1; i++) head = f("%1$s, %2$s", head, items.get(i));
        return f("%1$s and %2$s", head, items.get(n - 1));
    }

    /**
     * {@code text} with each of {@code parts} in bold where it appears: a translated sentence with names
     * in it, where the names can be anywhere.
     */
    public static CharSequence bold(String text, java.util.List<String> parts) {
        android.text.SpannableString s = new android.text.SpannableString(text);
        int from = 0;
        for (String part : parts) {
            if (part == null || part.isEmpty()) continue;
            int at = text.indexOf(part, from);
            if (at < 0) at = text.indexOf(part);
            if (at < 0) continue;
            s.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), at, at + part.length(), 0);
            from = at + part.length();
        }
        return s;
    }

    /** The languages there are translations for, by code. */
    public static String[] codes() {
        return TrData.CODES.clone();
    }

    /** The country whose flag stands for a language with no region in its code. */
    private static final String[][] FLAGS = {
            {"en", "GB"}, {"tr", "TR"}, {"az", "AZ"}, {"ar", "SA"}, {"fa", "IR"}, {"uk", "UA"}, {"ja", "JP"},
            {"ko", "KR"}, {"zh", "CN"}, {"pt", "BR"}, {"hi", "IN"}, {"vi", "VN"}, {"el", "GR"}, {"he", "IL"},
            {"hy", "AM"}, {"ga", "IE"},
            {"cs", "CZ"}, {"da", "DK"}, {"sv", "SE"}, {"nb", "NO"}, {"ka", "GE"}, {"kk", "KZ"}, {"uz", "UZ"},
            {"ur", "PK"}, {"bn", "BD"}, {"ms", "MY"}, {"sr", "RS"}, {"sl", "SI"}, {"et", "EE"}, {"ca", "ES"}};

    /**
     * The flag emoji for language {@code code}: its region's when the code has one (pt-BR), else the
     * country it's most spoken in, else the code itself read as a country (de, fr, it). "" when none fits.
     */
    public static String flag(String code) {
        Locale l = Locale.forLanguageTag(code);
        String region = l.getCountry();
        if (region.isEmpty()) {
            for (String[] f : FLAGS) if (f[0].equals(l.getLanguage())) region = f[1];
        }
        if (region.isEmpty() && l.getLanguage().length() == 2) region = l.getLanguage().toUpperCase(Locale.ROOT);
        if (region.length() != 2 || !Character.isLetter(region.charAt(0)) || !Character.isLetter(region.charAt(1))) return "";
        // Two regional indicator letters make the flag.
        return new String(Character.toChars(0x1F1E6 + region.charAt(0) - 'A'))
                + new String(Character.toChars(0x1F1E6 + region.charAt(1) - 'A'));
    }

    /** {@code code}'s name in English ("Turkish", "Portuguese (Brazil)"), the same in every menu language. */
    public static String englishName(String code) {
        // "pt" is the Brazilian translation; "pt-PT" names its region itself.
        if ("pt".equals(code)) return "Portuguese (Brazil)"; // i18n: skip
        String name = Locale.forLanguageTag(code).getDisplayName(Locale.ENGLISH);
        return name.isEmpty() ? code : name;
    }

    /** "Turkish, Türkçe": the English name, then the language's own name when it differs. */
    public static String fullName(String code) {
        String english = englishName(code), own = name(code);
        return own.equals(english) ? english : english + ", " + own;
    }

    /** English and every translation, for a language picker, in alphabetical order of their English names. */
    public static java.util.List<String> pickerOrder() {
        java.util.List<String> all = new java.util.ArrayList<>();
        all.add("en");
        java.util.Collections.addAll(all, TrData.CODES);
        java.text.Collator collator = java.text.Collator.getInstance(Locale.ENGLISH);
        all.sort((a, b) -> collator.compare(englishName(a), englishName(b)));
        return all;
    }

    /** {@code code}'s name in its own language ("Türkçe"). */
    public static String name(String code) {
        for (int i = 0; i < TrData.CODES.length; i++) if (TrData.CODES[i].equals(code)) return TrData.NAMES[i];
        Locale l = Locale.forLanguageTag(code);
        String own = l.getDisplayLanguage(l);
        return own.isEmpty() ? code : Character.toUpperCase(own.charAt(0)) + own.substring(1);
    }

    /** {@code l}'s language in its own words, capitalized ("Deutsch"), for "System language (Deutsch)". */
    public static String nameOf(Locale l) {
        String own = l.getDisplayLanguage(l);
        return own.isEmpty() ? l.toLanguageTag() : own.substring(0, 1).toUpperCase(l) + own.substring(1);
    }
}
