package app.geniusboard.extension;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Replaces passwords, keys, codes and similar private strings with a placeholder. Everything that leaves the phone,
 * and everything kept as context, goes through {@link #clean}. No Android dependencies.
 */
final class SecretFilter {
    static final String HIDDEN = "[hidden]";
    static final String NUMBER = "[number]";
    static final String EMAIL = "[email]";

    private static final Pattern PRIVATE_KEY = Pattern.compile(
            "-----BEGIN [A-Z ]*PRIVATE KEY(?: BLOCK)?-----[\\s\\S]*?(?:-----END [A-Z ]*PRIVATE KEY(?: BLOCK)?-----|$)");
    private static final Pattern URL_LOGIN = Pattern.compile("(?i)\\b([a-z][a-z0-9+.-]{1,15}://)[^\\s/@]+@");
    private static final Pattern URL_QUERY = Pattern.compile("(?i)(\\b[a-z][a-z0-9+.-]{1,15}://[^\\s?#]+)[?#]\\S*");
    /** Tokens that announce themselves: OpenAI, Anthropic, Stripe, GitHub, GitLab, Slack, AWS, Google, JWT and so on. */
    private static final Pattern KNOWN_TOKEN = Pattern.compile("(?<![A-Za-z0-9])(?:"
            + "(?:sk|pk|rk|key|gsk|xai|r8|hf|npm|dop_v1|doo_v1|whsec|shp(?:at|ca|pa|ss)|lin_api|ntn|secret|tok)[-_][A-Za-z0-9_\\-]{10,}"
            + "|(?:sk|pk|rk)_(?:live|test)_[A-Za-z0-9]{6,}"
            + "|gh[pousr]_[A-Za-z0-9]{8,}|github_pat_[A-Za-z0-9_]{8,}|glpat-[A-Za-z0-9_\\-]{8,}|pypi-[A-Za-z0-9_\\-]{8,}"
            + "|xox[a-z]-[A-Za-z0-9\\-]{8,}|xapp-[A-Za-z0-9\\-]{8,}"
            + "|(?:AKIA|ASIA|AROA|AIDA)[A-Z0-9]{8,}|AIza[A-Za-z0-9_\\-]{10,}|ya29\\.[A-Za-z0-9_.\\-]{8,}"
            + "|1//0[A-Za-z0-9_\\-]{10,}|GOCSPX-[A-Za-z0-9_\\-]{8,}|SG\\.[A-Za-z0-9_\\-]{8,}[A-Za-z0-9_.\\-]*"
            + "|eyJ[A-Za-z0-9_\\-]{6,}(?:\\.[A-Za-z0-9_\\-]*){0,2}"
            + "|\\d{8,10}:[A-Za-z0-9_\\-]{20,}"
            + ")");
    private static final Pattern AUTH_HEADER = Pattern.compile(
            "(?i)\\b(bearer(?=\\s)|basic(?=\\s+[^\\s]*[0-9=+/]))\\s+[A-Za-z0-9._~+/=\\-]{8,}");

    private static final String STRONG_WORDS =
            "pass(?:word|wd|code|phrase)s?|pwd|secret(?:[ _-]?key)?|api[ _-]?key|access[ _-]?(?:key|token)|auth[ _-]?token"
                    + "|private[ _-]?key|recovery[ _-]?(?:key|code)|seed[ _-]?phrase"
                    + "|(?:\u05D4)?\u05E1\u05D9\u05E1\u05DE(?:\u05D4|\u05EA|\u05D0)";
    private static final String WEAK_WORDS =
            "token|key|pin|otp|cvv|cvc|code|user(?:name)?|login"
                    + "|(?:\u05D4)?\u05E7\u05D5\u05D3(?: \u05D4?\u05D0\u05D9\u05DE\u05D5\u05EA)?";
    private static final String IS = "(?:is|are|was|\u05D4\u05D9\u05D0|\u05D4\u05D5\u05D0|\u05D6\u05D4|\u05D6\u05D0)";
    /** "password: x" and "token=x". Whatever follows is the value. */
    private static final Pattern ASSIGNED = Pattern.compile(
            "(?i)(?<![\\p{L}\\p{N}])((?:" + STRONG_WORDS + "|" + WEAK_WORDS + ")[\"']?\\s*[:=]\\s*)([\"']?[^\\s\"']+)");
    /** "my password is x". Ordinary words after it, as in "the password is wrong", are left alone. */
    private static final Pattern STATED = Pattern.compile(
            "(?i)(?<![\\p{L}\\p{N}])((?:" + STRONG_WORDS + ")(?:\\s+[\\p{L}]+){0,3}?\\s+" + IS + "\\s+)([^\\s]+)");
    private static final Pattern STATED_WEAK = Pattern.compile(
            "(?i)(?<![\\p{L}\\p{N}])((?:" + WEAK_WORDS + ")\\s+(?:" + IS + "\\s+)?)([^\\s]*\\d[^\\s]*)");
    private static final Pattern ORDINARY_AFTER_IS = Pattern.compile("(?i)(?:"
            + "a|an|the|not|no|now|on|in|at|to|too|so|still|also|always|never|only|just|very|really|wrong|right|correct"
            + "|incorrect|invalid|valid|old|new|same|different|expired|required|needed|missing|empty|weak|strong|short"
            + "|long|bad|good|ok|okay|fine|working|broken|changed|saved|written|under|my|your|his|her|our|their|that|this"
            + "|what|where|why|how|easy|hard|simple|complicated|secret|private|safe|unsafe|been|being|gone|lost|stuck"
            + "|\u05DC\u05D0|\u05E9\u05D2\u05D5\u05D9\u05D4|\u05E0\u05DB\u05D5\u05E0\u05D4|\u05D7\u05D3\u05E9\u05D4"
            + "|\u05D9\u05E9\u05E0\u05D4|\u05E9\u05DC\u05D9|\u05E9\u05DC\u05DA|\u05E9\u05DC\u05D5|\u05E9\u05DC\u05D4"
            + "|\u05D0\u05D5\u05EA\u05D4|\u05DB\u05D1\u05E8|\u05E2\u05D3\u05D9\u05D9\u05DF|\u05DE\u05D4|\u05D0\u05D9\u05E4\u05D4"
            + ")[.,!?;:]*");

    private static final Pattern EMAIL_ADDRESS = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9\\-]+(?:\\.[A-Za-z0-9\\-]+)+");
    /** Five or more digits, allowing common separators: cards, phone numbers, IDs, most one-time codes. */
    private static final Pattern LONG_NUMBER = Pattern.compile("\\+?\\d(?:[ \\-.()]{0,2}\\d){4,}");
    private static final Pattern DATE = Pattern.compile("(?:\\d{1,2}[./\\-]\\d{1,2}[./\\-](?:\\d{2}|\\d{4})|(?:19|20)\\d\\d-\\d\\d-\\d\\d)");
    private static final Pattern SHORT_CODE = Pattern.compile("(?<!\\d)\\d{3,4}(?!\\d)");
    private static final Pattern CODE_WORD = Pattern.compile(
            "(?i)\\b(code|otp|pin|cvv|cvc|verification|passcode)\\b|\u05E7\u05D5\u05D3|\u05E1\u05D9\u05E1\u05DE");
    private static final Pattern SEGMENT = Pattern.compile("[A-Za-z0-9_+=@#\\$%\\^\\&\\*\\!~\\-]{8,}");
    private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/]{32,}={0,2}");
    private static final Pattern SECRET_HINT = Pattern.compile(
            "(?i)pass(?:word|code|phrase)|\\b(?:otp|cvv|cvc|pin|2fa)\\b|one[- ]time|verification|security code|api key|secret"
                    + "|card number|\u05E1\u05D9\u05E1\u05DE|\u05E7\u05D5\u05D3 (?:\u05D0\u05D9\u05DE\u05D5\u05EA|\u05D7\u05D3)");

    private SecretFilter() {}

    static String clean(String text) {
        if (text == null || text.isEmpty()) return "";
        String out = PRIVATE_KEY.matcher(text).replaceAll(HIDDEN);
        out = URL_LOGIN.matcher(out).replaceAll("$1" + HIDDEN + "@");
        out = URL_QUERY.matcher(out).replaceAll("$1");
        out = AUTH_HEADER.matcher(out).replaceAll("$1 " + HIDDEN);
        out = KNOWN_TOKEN.matcher(out).replaceAll(HIDDEN);
        out = ASSIGNED.matcher(out).replaceAll("$1" + HIDDEN);
        out = hideStated(out);
        out = STATED_WEAK.matcher(out).replaceAll("$1" + HIDDEN);
        out = EMAIL_ADDRESS.matcher(out).replaceAll(EMAIL);
        out = hideRandomWords(BASE64, out);
        out = hideRandomWords(SEGMENT, out);
        out = hideNumbers(out);
        if (CODE_WORD.matcher(out).find()) out = SHORT_CODE.matcher(out).replaceAll(NUMBER);
        return out;
    }

    /**
     * True while the last word is, or may be growing into, something to hide. Half a password is too short to
     * recognise, so nothing is asked in the middle of a word that mixes letters and digits.
     */
    static boolean endsInSecret(String cleaned) {
        String end = cleaned.endsWith("\"") || cleaned.endsWith("'") ? cleaned.substring(0, cleaned.length() - 1) : cleaned;
        if (end.endsWith(HIDDEN) || end.endsWith(NUMBER) || end.endsWith(EMAIL)) return true;
        boolean letter = false;
        boolean digit = false;
        for (int i = cleaned.length() - 1; i >= 0 && !Character.isWhitespace(cleaned.charAt(i)); i--) {
            letter |= Character.isLetter(cleaned.charAt(i));
            digit |= Character.isDigit(cleaned.charAt(i));
        }
        return letter && digit;
    }

    /** A field whose label asks for a password or code, whatever its input type says. */
    static boolean isSecretHint(CharSequence hint) {
        return hint != null && SECRET_HINT.matcher(hint).find();
    }

    private static String hideStated(String text) {
        Matcher m = STATED.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String value = m.group(2);
            boolean ordinary = value.startsWith("[") || ORDINARY_AFTER_IS.matcher(value).matches();
            m.appendReplacement(sb, Matcher.quoteReplacement(ordinary ? m.group() : m.group(1) + HIDDEN));
        }
        return m.appendTail(sb).toString();
    }

    private static String hideNumbers(String text) {
        Matcher m = LONG_NUMBER.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            boolean date = DATE.matcher(m.group()).matches();
            m.appendReplacement(sb, Matcher.quoteReplacement(date ? m.group() : NUMBER));
        }
        return m.appendTail(sb).toString();
    }

    private static String hideRandomWords(Pattern words, String text) {
        Matcher m = words.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(looksRandom(m.group()) ? HIDDEN : m.group()));
        }
        return m.appendTail(sb).toString();
    }

    /** Generated keys and typical passwords mix letters, digits and symbols in ways written words do not. */
    static boolean looksRandom(String s) {
        int from = 0;
        while (from < s.length() && (s.charAt(from) == '#' || s.charAt(from) == '@')) from++;
        boolean lower = false;
        boolean upper = false;
        boolean digit = false;
        boolean symbol = false;
        int kindChanges = 0;
        int humps = 0;
        int previous = 0;
        boolean previousLower = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            int kind;
            if (c >= '0' && c <= '9') {
                digit = true;
                kind = 1;
            } else if (Character.isLetter(c)) {
                if (Character.isUpperCase(c)) {
                    upper = true;
                    if (previousLower) humps++;
                } else {
                    lower = true;
                }
                kind = 2;
            } else {
                if (c != '-' && c != '_' && c != '=' && c != '+' && c != '~') symbol = true;
                kind = 0;
            }
            if (kind != 0) {
                if (previous != 0 && previous != kind) kindChanges++;
                previous = kind;
            }
            previousLower = Character.isLowerCase(c);
        }
        int length = s.length() - from;
        boolean letters = lower || upper;
        if (letters && digit && kindChanges >= 3 && length >= 10 && s.indexOf('/') < 0) return true;
        if (letters && digit && symbol && length >= 8) return true;
        if (lower && upper && digit && length >= 16 && s.indexOf('/') < 0) return true;
        return length >= 20 && humps >= (digit ? 4 : 5);
    }
}
