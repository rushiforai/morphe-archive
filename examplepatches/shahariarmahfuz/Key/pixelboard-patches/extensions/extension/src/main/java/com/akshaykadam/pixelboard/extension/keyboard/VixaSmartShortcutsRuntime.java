package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;

import com.akshaykadam.pixelboard.extension.settings.GboardPatchesSettings;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Lightweight offline Smart Shortcuts engine for Vixa Keyboard.
 *
 * <p>O(1) fast early-exit on normal keystrokes:
 * <ul>
 *   <li>Inline math calculator: {@code =<expr>=} (pure recursive-descent parser).</li>
 *   <li>Dynamic date/time tokens: {@code ;date}, {@code ;bdate}, {@code ;time}.</li>
 *   <li>On-device personal snippets stored in local {@link SharedPreferences}.</li>
 * </ul>
 * Automatically disabled on all password/OTP input variations.
 */
public final class VixaSmartShortcutsRuntime {

    public static final String PREF_KEY_ENABLED = "pref_vixa_smart_shortcuts";
    public static final String PREF_KEY_CUSTOM_SNIPPETS = "pref_vixa_custom_snippets";
    public static final boolean DEFAULT_ENABLED = true;

    private static final int MAX_EXPR_LENGTH = 64;
    private static final char[] BANGLA_DIGITS = {
            '\u09E6', '\u09E7', '\u09E8', '\u09E9', '\u09EA',
            '\u09EB', '\u09EC', '\u09ED', '\u09EE', '\u09EF'
    };
    private static final String[] BANGLA_MONTHS = {
            "\u099C\u09BE\u09A8\u09C1\u09AF\u09BC\u09BE\u09B0\u09BF",
            "\u09AB\u09C7\u09AC\u09CD\u09B0\u09C1\u09AF\u09BC\u09BE\u09B0\u09BF",
            "\u09AE\u09BE\u09B0\u09CD\u099A",
            "\u098F\u09AA\u09CD\u09B0\u09BF\u09B2",
            "\u09AE\u09C7",
            "\u099C\u09C1\u09A8",
            "\u099C\u09C1\u09B2\u09BE\u0987",
            "\u0986\u0997\u09B8\u09CD\u099F",
            "\u09B8\u09C7\u09AA\u09CD\u099F\u09C7\u09AE\u09CD\u09AC\u09B0",
            "\u0985\u0995\u09CD\u099F\u09CB\u09AC\u09B0",
            "\u09A8\u09AD\u09C7\u09AE\u09CD\u09AC\u09B0",
            "\u09A1\u09BF\u09B8\u09C7\u09AE\u09CD\u09AC\u09B0"
    };

    private static volatile String cachedSnippetsRaw;
    private static volatile Map<String, String> cachedSnippetsMap =
            java.util.Collections.emptyMap();

    /** Represents a replacement span immediately before the cursor. */
    public static final class ShortcutMatch {
        public final int deleteBeforeCount;
        public final String replacement;
        public final boolean consumeTriggerKey;

        public ShortcutMatch(int deleteBeforeCount, String replacement, boolean consumeTriggerKey) {
            this.deleteBeforeCount = deleteBeforeCount;
            this.replacement = replacement;
            this.consumeTriggerKey = consumeTriggerKey;
        }
    }

    private VixaSmartShortcutsRuntime() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return DEFAULT_ENABLED;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferences(context);
            return prefs == null || prefs.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (Throwable ignored) {
            return DEFAULT_ENABLED;
        }
    }

    public static boolean writeEnabled(Context context, boolean enabled) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferences(context);
            return prefs != null && prefs.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String readCustomSnippetsRaw(Context context) {
        if (context == null) {
            return "";
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferences(context);
            if (prefs == null) {
                return "";
            }
            String value = prefs.getString(PREF_KEY_CUSTOM_SNIPPETS, "");
            return value == null ? "" : value;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean writeCustomSnippetsRaw(Context context, String raw) {
        if (context == null) {
            return false;
        }
        String sanitized = raw == null ? "" : raw;
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferences(context);
            if (prefs == null) {
                return false;
            }
            boolean ok = prefs.edit().putString(PREF_KEY_CUSTOM_SNIPPETS, sanitized).commit();
            if (ok) {
                cachedSnippetsRaw = sanitized;
                cachedSnippetsMap = parseSnippets(sanitized);
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Returns true for all password / OTP / PIN input types where shortcuts must stay off. */
    public static boolean isPasswordInputType(int inputType) {
        int klass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (klass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (klass == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    private static final int ANDROID_KEYCODE_SPACE = 62;
    private static final int ANDROID_KEYCODE_ENTER = 66;

    /**
     * O(1) key filter before any surrounding-text IPC call.
     * Matches '=' (61), ';' (59), Space (62 or ASCII 32), and Enter (66).
     */
    public static boolean isTriggerKey(int keyCode, Object data) {
        if (keyCode == '=' || keyCode == ';' || keyCode == ANDROID_KEYCODE_SPACE
                || keyCode == ' ' || keyCode == ANDROID_KEYCODE_ENTER) {
            return true;
        }
        if (data instanceof CharSequence) {
            CharSequence seq = (CharSequence) data;
            if (seq.length() == 1) {
                char ch = seq.charAt(0);
                return ch == '=' || ch == ';' || ch == ' ';
            }
        }
        return false;
    }

    public static boolean isEqualsTrigger(int keyCode, Object data) {
        if (keyCode == '=') {
            return true;
        }
        if (data instanceof CharSequence) {
            CharSequence seq = (CharSequence) data;
            return seq.length() == 1 && seq.charAt(0) == '=';
        }
        return false;
    }

    public static boolean isSemicolonTrigger(int keyCode, Object data) {
        if (keyCode == ';') {
            return true;
        }
        if (data instanceof CharSequence) {
            CharSequence seq = (CharSequence) data;
            return seq.length() == 1 && seq.charAt(0) == ';';
        }
        return false;
    }

    /**
     * Evaluates the text immediately before the cursor when a trigger key is pressed.
     * Zero allocations and O(1) bailout when no '=' or ';' token is present.
     */
    public static ShortcutMatch evaluate(
            CharSequence beforeCursor,
            boolean isEqualsKey,
            int inputType,
            Map<String, String> customSnippets,
            Date now) {
        return evaluate(beforeCursor, isEqualsKey, false, inputType, customSnippets, now);
    }

    public static ShortcutMatch evaluate(
            CharSequence beforeCursor,
            boolean isEqualsKey,
            boolean isSemicolonKey,
            int inputType,
            Map<String, String> customSnippets,
            Date now) {
        if (beforeCursor == null || isPasswordInputType(inputType)) {
            return null;
        }
        int len = beforeCursor.length();
        if (len < 2) {
            return null;
        }
        if (isEqualsKey) {
            // Find opening '=' within the last MAX_EXPR_LENGTH chars.
            int limit = Math.max(0, len - MAX_EXPR_LENGTH - 1);
            int openIdx = -1;
            for (int i = len - 1; i >= limit; i--) {
                char c = beforeCursor.charAt(i);
                if (c == '=') {
                    openIdx = i;
                    break;
                }
                if (c == '\n' || c == '\r') {
                    return null;
                }
            }
            if (openIdx < 0 || openIdx == len - 1) {
                return null;
            }
            String expr = beforeCursor.subSequence(openIdx + 1, len).toString();
            String result = calculate(expr);
            if (result == null) {
                return null;
            }
            return new ShortcutMatch(len - openIdx, result, true);
        }

        // Semicolon, Space, or Enter boundary: scan back to whitespace or start.
        int start = len;
        int semiIdx = -1;
        int scanLimit = Math.max(0, len - 32);
        while (start > scanLimit) {
            char c = beforeCursor.charAt(start - 1);
            if (Character.isWhitespace(c)) {
                break;
            }
            if (c == ';') {
                semiIdx = start - 1;
            }
            start--;
        }
        if (semiIdx < 0 || semiIdx >= len - 1) {
            return null;
        }
        String token = beforeCursor.subSequence(semiIdx, len).toString();
        String expanded = expandToken(token, customSnippets, now);
        if (expanded == null && isSemicolonKey) {
            expanded = expandToken(token + ";", customSnippets, now);
        }
        if (expanded == null) {
            return null;
        }
        return new ShortcutMatch(len - semiIdx, expanded, isSemicolonKey);
    }

    static String expandToken(String token, Map<String, String> customSnippets, Date now) {
        Date effectiveNow = now != null ? now : new Date();
        if (";date".equals(token)) {
            return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(effectiveNow);
        }
        if (";bdate".equals(token)) {
            return formatBanglaDate(effectiveNow);
        }
        if (";time".equals(token)) {
            return new SimpleDateFormat("h:mm a", Locale.US).format(effectiveNow);
        }
        if (customSnippets != null && !customSnippets.isEmpty()) {
            return customSnippets.get(token);
        }
        return null;
    }

    static String formatBanglaDate(Date date) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        int day = cal.get(java.util.Calendar.DAY_OF_MONTH);
        int month = cal.get(java.util.Calendar.MONTH);
        int year = cal.get(java.util.Calendar.YEAR);
        String monthName = (month >= 0 && month < BANGLA_MONTHS.length)
                ? BANGLA_MONTHS[month]
                : "";
        return toBanglaDigits(day) + " " + monthName + " " + toBanglaDigits(year);
    }

    static String toBanglaDigits(int number) {
        String s = Integer.toString(number);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(BANGLA_DIGITS[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static Map<String, String> parseSnippets(String raw) {
        if (raw == null || raw.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        Map<String, String> map = new HashMap<String, String>();
        int start = 0;
        int len = raw.length();
        while (start < len) {
            int end = raw.indexOf('\n', start);
            if (end < 0) {
                end = len;
            }
            String line = raw.substring(start, end).trim();
            start = end + 1;
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0 || eq >= line.length() - 1) {
                continue;
            }
            String trigger = line.substring(0, eq).trim();
            String expansion = line.substring(eq + 1);
            if (!trigger.isEmpty() && trigger.indexOf(';') >= 0 && !expansion.isEmpty()) {
                map.put(trigger, expansion);
            }
        }
        return map;
    }

    static Map<String, String> loadCustomSnippets(Context context) {
        String raw = readCustomSnippetsRaw(context);
        if (raw.equals(cachedSnippetsRaw)) {
            return cachedSnippetsMap;
        }
        Map<String, String> parsed = parseSnippets(raw);
        cachedSnippetsRaw = raw;
        cachedSnippetsMap = parsed;
        return parsed;
    }

    /**
     * Pure recursive-descent arithmetic parser supporting +, -, *, /, parentheses,
     * unary +/-, and decimals. Returns null for invalid syntax or division by zero.
     */
    public static String calculate(String expression) {
        if (expression == null) {
            return null;
        }
        String trimmed = expression.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_EXPR_LENGTH) {
            return null;
        }
        // Require at least one operator so plain "=123=" or "=foo=" is untouched.
        boolean hasDigit = false;
        boolean hasOp = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c >= '0' && c <= '9') {
                hasDigit = true;
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                hasOp = true;
            } else if (c != '.' && c != '(' && c != ')' && c != ' ') {
                return null;
            }
        }
        if (!hasDigit || !hasOp) {
            return null;
        }
        ExprParser parser = new ExprParser(trimmed);
        double value = parser.parseExpression();
        parser.skipSpaces();
        if (parser.error || parser.pos != trimmed.length()
                || Double.isNaN(value) || Double.isInfinite(value)) {
            return null;
        }
        return formatResult(value);
    }

    private static String formatResult(double value) {
        if (value == 0.0) {
            return "0";
        }
        double rounded = Math.rint(value);
        if (Math.abs(value - rounded) < 1e-9 && Math.abs(rounded) < 9e15) {
            return Long.toString((long) rounded);
        }
        String formatted = String.format(Locale.US, "%.6f", value);
        int end = formatted.length();
        while (end > 0 && formatted.charAt(end - 1) == '0') {
            end--;
        }
        if (end > 0 && formatted.charAt(end - 1) == '.') {
            end--;
        }
        return formatted.substring(0, end);
    }

    private static final class ExprParser {
        final String s;
        final int len;
        int pos;
        boolean error;

        ExprParser(String s) {
            this.s = s;
            this.len = s.length();
        }

        void skipSpaces() {
            while (pos < len && s.charAt(pos) == ' ') {
                pos++;
            }
        }

        double parseExpression() {
            double left = parseTerm();
            while (!error) {
                skipSpaces();
                if (pos >= len) {
                    break;
                }
                char c = s.charAt(pos);
                if (c == '+' || c == '-') {
                    pos++;
                    double right = parseTerm();
                    left = (c == '+') ? left + right : left - right;
                } else {
                    break;
                }
            }
            return left;
        }

        double parseTerm() {
            double left = parseFactor();
            while (!error) {
                skipSpaces();
                if (pos >= len) {
                    break;
                }
                char c = s.charAt(pos);
                if (c == '*' || c == '/') {
                    pos++;
                    double right = parseFactor();
                    if (c == '*') {
                        left *= right;
                    } else {
                        if (right == 0.0) {
                            error = true;
                            return 0.0;
                        }
                        left /= right;
                    }
                } else {
                    break;
                }
            }
            return left;
        }

        double parseFactor() {
            skipSpaces();
            if (pos >= len) {
                error = true;
                return 0.0;
            }
            char c = s.charAt(pos);
            if (c == '+') {
                pos++;
                return parseFactor();
            }
            if (c == '-') {
                pos++;
                return -parseFactor();
            }
            if (c == '(') {
                pos++;
                double val = parseExpression();
                skipSpaces();
                if (pos >= len || s.charAt(pos) != ')') {
                    error = true;
                    return 0.0;
                }
                pos++;
                return val;
            }
            return parseNumber();
        }

        double parseNumber() {
            int start = pos;
            boolean sawDot = false;
            boolean sawDigit = false;
            while (pos < len) {
                char c = s.charAt(pos);
                if (c >= '0' && c <= '9') {
                    sawDigit = true;
                    pos++;
                } else if (c == '.' && !sawDot) {
                    sawDot = true;
                    pos++;
                } else {
                    break;
                }
            }
            if (!sawDigit) {
                error = true;
                return 0.0;
            }
            try {
                return Double.parseDouble(s.substring(start, pos));
            } catch (NumberFormatException ex) {
                error = true;
                return 0.0;
            }
        }
    }

    /**
     * Fast entry point invoked by the Gboard 18.8.3 LatinIme.p helper.
     *
     * @return {@code true} if the trigger key itself should be consumed (closing {@code =}).
     */
    public static boolean handleKeyEvent(
            Context context,
            int keyCode,
            Object keyAction,
            Object keyData,
            int inputType,
            Object imeDelegate) {
        if (imeDelegate == null || isPasswordInputType(inputType)) {
            return false;
        }
        if (!isTriggerKey(keyCode, keyData)) {
            return false;
        }
        // Only act on PRESS actions (avoid double-firing on UP / LONG_PRESS / DOWN).
        if (keyAction instanceof Enum && !"PRESS".equals(((Enum<?>) keyAction).name())) {
            return false;
        }
        if (!isEnabled(context)) {
            return false;
        }
        try {
            boolean isEq = isEqualsTrigger(keyCode, keyData);
            boolean isSemi = !isEq && isSemicolonTrigger(keyCode, keyData);
            CharSequence before = VixaImeDelegateBridge.getTextBeforeCursor(imeDelegate, MAX_EXPR_LENGTH + 4);
            if (before == null || before.length() < 2) {
                return false;
            }
            Map<String, String> snippets = isEq ? null : loadCustomSnippets(context);
            ShortcutMatch match = evaluate(before, isEq, isSemi, inputType, snippets, null);
            if (match == null) {
                return false;
            }
            return VixaImeDelegateBridge.replaceBeforeCursor(
                    imeDelegate, match.deleteBeforeCount, match.replacement)
                    && match.consumeTriggerKey;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Test helper to clear cached snippets map. */
    static void resetCacheForTests() {
        cachedSnippetsRaw = null;
        cachedSnippetsMap = java.util.Collections.emptyMap();
    }
}
