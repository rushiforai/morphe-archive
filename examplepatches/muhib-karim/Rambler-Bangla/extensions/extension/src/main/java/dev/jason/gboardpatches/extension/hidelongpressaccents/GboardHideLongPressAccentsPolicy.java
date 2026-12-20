package dev.jason.gboardpatches.extension.hidelongpressaccents;

import java.text.Normalizer;
import java.util.*;

public final class GboardHideLongPressAccentsPolicy {
    public static final class LanguagePreset {
        public final String id, label, chars;
        public LanguagePreset(String id, String label, String chars) { this.id = id; this.label = label; this.chars = chars; }
    }

    public static final List<LanguagePreset> LANGUAGE_PRESETS = Collections.unmodifiableList(Arrays.asList(
            new LanguagePreset("fr", "Français (FR)", "àâæçéèêëîïôœùûüÿ"),
            new LanguagePreset("de", "Deutsch (DE)", "äöüß"),
            new LanguagePreset("es", "Español (ES)", "áéíñóúü"),
            new LanguagePreset("pt", "Português (PT)", "àáâãçéêíóôõú"),
            new LanguagePreset("it", "Italiano (IT)", "àèéìîòóù"),
            new LanguagePreset("tr", "Türkçe (TR)", "çğı\u0130öşü"),
            new LanguagePreset("pl", "Polski (PL)", "ąćęłńóśźż"),
            new LanguagePreset("nordic", "Nordic (SV / NO / DA / FI)", "åäæöø"),
            new LanguagePreset("cs_sk", "Čeština / Slovenčina (CS / SK)", "áäčďéěíĺľňóôŕřšťúůýž"),
            new LanguagePreset("vi", "Tiếng Việt (VI)", "àáảãạăằắẳẵặâầấẩẫậđèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵ")));

    private static final String TURKISH_CAPITAL_I_DOT = "\u0130", DECOMPOSED_I_DOT = "i\u0307";
    private GboardHideLongPressAccentsPolicy() {}

    public static boolean isLatinLetterKey(Object pressPayload) {
        if (!(pressPayload instanceof CharSequence text) || text.length() == 0) return false;
        int first = Character.codePointAt(text, 0); if (!isLatinLetterCodePoint(first)) return false;
        for (int i = Character.charCount(first); i < text.length(); ) {
            int cp = Character.codePointAt(text, i); if (!isCombiningMark(cp)) return false; i += Character.charCount(cp);
        }
        return true;
    }

    public static boolean isLatinAccentedVariant(Object payload) {
        if (!(payload instanceof CharSequence text) || text.length() == 0) return false;
        int first = Character.codePointAt(text, 0); if (!isLatinLetterCodePoint(first)) return false;
        int baseLetters = 1; boolean hasNonAscii = first > 0x7F;
        for (int i = Character.charCount(first); i < text.length(); ) {
            int cp = Character.codePointAt(text, i);
            if (isLatinLetterCodePoint(cp)) { if (++baseLetters > 2) return false; } else if (!isCombiningMark(cp)) return false;
            if (cp > 0x7F) hasNonAscii = true;
            i += Character.charCount(cp);
        }
        return hasNonAscii;
    }

    public static boolean shouldHideVariant(Object payload, Set<String> keptKeys) {
        return isLatinAccentedVariant(payload) && (keptKeys == null || keptKeys.isEmpty() || !keptKeys.contains(canonicalKey((CharSequence) payload)));
    }

    public static String normalizeKeptChars(String raw) { return String.join("", extractKeptKeysOrdered(raw)); }
    public static Set<String> parseKeptKeys(String raw) {
        Set<String> keys = extractKeptKeysOrdered(raw); return keys.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(keys);
    }
    public static String formatKeptCharsForDisplay(String raw) { return String.join(" ", extractKeptKeysOrdered(raw)); }

    public static boolean isPresetSelected(LanguagePreset preset, Set<String> keptKeys) {
        if (preset == null || keptKeys == null || keptKeys.isEmpty()) return false;
        Set<String> keys = parseKeptKeys(preset.chars); return !keys.isEmpty() && keptKeys.containsAll(keys);
    }

    public static String mergePresetIds(Collection<String> selectedIds) {
        if (selectedIds == null || selectedIds.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (LanguagePreset p : LANGUAGE_PRESETS) if (selectedIds.contains(p.id)) sb.append(p.chars);
        return normalizeKeptChars(sb.toString());
    }

    static String canonicalKey(CharSequence text) {
        String nfc = Normalizer.normalize(text, Normalizer.Form.NFC);
        if (TURKISH_CAPITAL_I_DOT.equals(nfc) || DECOMPOSED_I_DOT.equals(nfc)) return TURKISH_CAPITAL_I_DOT;
        String lower = nfc.toLowerCase(Locale.ROOT);
        return lower.length() > 1 ? Normalizer.normalize(lower, Normalizer.Form.NFC) : lower;
    }

    private static Set<String> extractKeptKeysOrdered(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptySet();
        String nfc = Normalizer.normalize(raw, Normalizer.Form.NFC);
        Set<String> result = new LinkedHashSet<>();
        for (int i = 0, len = nfc.length(); i < len; ) {
            int next = i + Character.charCount(Character.codePointAt(nfc, i));
            while (next < len) { int m = Character.codePointAt(nfc, next); if (!isCombiningMark(m)) break; next += Character.charCount(m); }
            String cluster = nfc.substring(i, next);
            if (isLatinAccentedVariant(cluster)) { String c = canonicalKey(cluster); if (isLatinAccentedVariant(c)) result.add(c); }
            i = next;
        }
        return result;
    }

    private static boolean isLatinLetterCodePoint(int cp) {
        return !(cp >= 0xFF00 && cp <= 0xFFEF) && Character.isLetter(cp) && Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN;
    }

    private static boolean isCombiningMark(int cp) {
        int t = Character.getType(cp); return t == Character.NON_SPACING_MARK || t == Character.COMBINING_SPACING_MARK || t == Character.ENCLOSING_MARK;
    }
}
