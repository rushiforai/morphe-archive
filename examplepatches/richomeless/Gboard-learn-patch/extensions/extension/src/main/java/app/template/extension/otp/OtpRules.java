package app.template.extension.otp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the one-time code in a notification text. Pure Java (no Android classes) so it can be
 * tested on a computer.
 *
 * A number is only a code when ALL of this holds:
 *  - the text has a code keyword (otp, verification, code, \u0631\u0645\u0632, \u0643\u0648\u062F ...) and the number is at
 *    most {@link #MAX_GAP} characters away from one;
 *  - it is not glued to letters (ABCD1234 is a national address short code), not part of a date,
 *    decimal or phone number, and not a year that has birth / expiry words around it;
 *  - it is not directly labelled as something else (postal code, building number, order number,
 *    amount, "valid until ...") and not directly followed by a unit (minutes, SAR, %, street);
 *  - 7 and 8 digit numbers also need a strong keyword (otp, verification, \u0631\u0645\u0632 \u0627\u0644\u062A\u062D\u0642\u0642 ...), because
 *    a plain "code" next to a long number is usually an account or phone number.
 * Among the numbers left, the one closest to a keyword wins (earliest on a tie).
 */
public final class OtpRules {
    /** Farthest a code may be from its keyword, in characters. */
    static final int MAX_GAP = 24;

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

    private static final String NOT_LATIN_BEFORE = "(?<![A-Za-z])";
    private static final String ARABIC_LETTER = "\\u0621-\\u064A";

    /** Keywords that only ever mean a verification code. */
    private static final Pattern STRONG = Pattern.compile(
            NOT_LATIN_BEFORE + "(?:otp|one[\\s-]?time\\s*(?:pass(?:word|code)?|pin|code)"
                    + "|passcode|security\\s*code|verification(?:\\s*(?:code|number|pin))?"
                    + "|confirmation\\s*code|auth(?:entication)?\\s*code|log[\\s-]?in\\s*code"
                    + "|sign[\\s-]?in\\s*code|2fa|two[\\s-]?factor)(?![A-Za-z])"
                    + "|\u0631\u0645\u0632\\s*(?:\u0627\u0644)?(?:\u062A\u062D\u0642\u0642|\u062A\u0623\u0643\u064A\u062F|\u062A\u0627\u0643\u064A\u062F|\u062F\u062E\u0648\u0644|\u0623\u0645\u0627\u0646|\u0627\u0645\u0627\u0646|\u0645\u0631\u0648\u0631|\u0633\u0631\u064A)"
                    + "|(?:\u0627\u0644)?\u062A\u062D\u0642\u0642"
                    + "|\u0643\u0644\u0645\u0629\\s*(?:\u0627\u0644)?(?:\u0633\u0631|\u0645\u0631\u0648\u0631)|\u0643\u0644\u0645\u0647\\s*(?:\u0627\u0644)?(?:\u0633\u0631|\u0645\u0631\u0648\u0631)"
                    + "|\u0628\u0627\u0633?\u0643\u0648\u062F|(?:\u0631\u0642\u0645|\u0643\u0648\u062F)\\s*(?:\u0627\u0644)?(?:\u062A\u062D\u0642\u0642|\u062A\u0623\u0643\u064A\u062F|\u062A\u0627\u0643\u064A\u062F)", FLAGS);

    /** Keywords that often mean a verification code but can mean something else. */
    private static final Pattern WEAK = Pattern.compile(
            NOT_LATIN_BEFORE + "(?:(?<!promo\\s)(?<!coupon\\s)(?<!discount\\s)(?<!referral\\s)"
                    + "(?<!invite\\s)(?<!zip\\s)(?<!postal\\s)(?<!post\\s)(?<!area\\s)(?<!country\\s)"
                    + "(?<!dial\\s)(?<!qr\\s)(?<!bar\\s)(?<!source\\s)(?<!mail\\s)(?<!gift\\s)"
                    + "(?<!voucher\\s)(?<!tracking\\s)code|pin)(?![A-Za-z])|\u0631\u0645\u0632|\u0643\u0648\u062F", FLAGS);

    /** Marketing text: a plain "code" there is a promo code, not a verification code. */
    private static final Pattern PROMO = Pattern.compile(
            "(?<![A-Za-z])(?:promo(?:tion)?|coupon|discount|voucher|sale|offers?)(?![A-Za-z])"
                    + "|%\\s*off|\u062E\u0635\u0645|\u0643\u0648\u0628\u0648\u0646|\u0642\u0633\u064A\u0645\u0629|\u0639\u0631\u0636|\u0639\u0631\u0648\u0636", FLAGS);

    /** What a number right after this label is NOT a code: address parts and ids. */
    private static final Pattern LABEL_BEFORE = Pattern.compile(
            NOT_LATIN_BEFORE + "(?:postal\\s*code|post\\s*code|zip(?:\\s*code)?|p\\.?\\s?o\\.?\\s?box"
                    + "|box\\s*(?:no|number|#)|mailbox|flat|apartment|apt|suite|floor|building|bldg"
                    + "|street|road|avenue|national\\s*address|short\\s*address"
                    + "|additional\\s*(?:number|no)|unit"
                    + "|order|booking|reservation|tracking|invoice|reference|ref|ticket|account|iban"
                    + "|card|shipment|waybill|customer|amount|total|balance|sar|sr|usd|aed|kwd|egp|\\$|\u20AC|\u00A3|\u0631\u064A\u0627\u0644|\u0631\\.\\s?\u0633"
                    + "|\u0631\u0642\u0645\\s*(?:\u0627\u0644)?(?:\u0645\u0646\u0632\u0644|\u0639\u0645\u0627\u0631\u0629|\u0634\u0642\u0629|\u0645\u0628\u0646\u0649|\u0634\u0627\u0631\u0639|\u0635\u0646\u062F\u0648\u0642|\u0648\u062D\u062F\u0629|\u0625\u0636\u0627\u0641\u064A|\u0627\u0636\u0627\u0641\u064A)"
                    + "|(?:\u0627\u0644)?\u0631\u0642\u0645\\s*(?:\u0627\u0644)?(?:\u0625\u0636\u0627\u0641\u064A|\u0627\u0636\u0627\u0641\u064A|\u0645\u062E\u062A\u0635\u0631)"
                    + "|\u0635\u0646\u062F\u0648\u0642\\s*(?:\u0627\u0644)?\u0628\u0631\u064A\u062F|(?:\u0627\u0644)?\u0631\u0645\u0632\\s*(?:\u0627\u0644)?\u0628\u0631\u064A\u062F\u064A|(?:\u0627\u0644)?\u0639\u0646\u0648\u0627\u0646\\s*(?:\u0627\u0644)?\u0648\u0637\u0646\u064A"
                    + "|(?:\u0627\u0644)?\u0637\u0644\u0628|(?:\u0627\u0644)?\u062D\u062C\u0632|(?:\u0627\u0644)?\u062A\u062A\u0628\u0639|(?:\u0627\u0644)?\u0641\u0627\u062A\u0648\u0631\u0629|(?:\u0627\u0644)?\u0645\u0631\u062C\u0639|(?:\u0627\u0644)?\u062D\u0633\u0627\u0628"
                    + "|(?:\u0627\u0644)?\u0628\u0637\u0627\u0642\u0629|(?:\u0627\u0644)?\u062A\u0630\u0643\u0631\u0629|(?:\u0627\u0644)?\u0634\u062D\u0646\u0629|(?:\u0627\u0644)?\u0639\u0645\u064A\u0644|(?:\u0627\u0644)?\u0645\u0628\u0644\u063A|(?:\u0627\u0644)?\u0631\u0635\u064A\u062F)"
                    + "(?:\\s*(?:no\\.?|number|num|id|code|#|\u0631\u0642\u0645|\u0627\u0644\u0631\u0642\u0645|\u0643\u0648\u062F))?\\s*[:#\uFF1A\\-]?\\s*"
                    + "(?:(?:is|was|\u0647\u0648|\u0647\u064A)\\s*)?$", FLAGS);

    /** "valid until 1234", "expires 5678": the number is a time, not a code. */
    private static final Pattern EXPIRY_BEFORE = Pattern.compile(
            NOT_LATIN_BEFORE + "(?:until|till|before|due|expires?(?:\\s*(?:at|on|in))?"
                    + "|valid\\s*(?:until|till|for)|\u062D\u062A\u0649|\u0644\u063A\u0627\u064A\u0629|\u0642\u0628\u0644|\u064A\u0646\u062A\u0647\u064A(?:\\s*\u0641\u064A)?"
                    + "|\u0635\u0627\u0644\u062D\\s*(?:\u062D\u062A\u0649|\u0644\u0645\u062F\u0629))\\s*[:#\uFF1A\\-]?\\s*$", FLAGS);

    /** "... is 482913" / "... \u0647\u0648 4829" / "...: 4829": the number answers the sentence before it. */
    private static final Pattern LEADS_IN = Pattern.compile(
            "(?:(?<![A-Za-z])(?:is|was|are)|\u0647\u0648|\u0647\u064A|[:\uFF1A])\\s*$", FLAGS);

    /** A unit right after the number: 1500 SAR, 5000 minutes, 1234 Main street. */
    private static final Pattern UNIT_AFTER = Pattern.compile(
            "\\s*(?:%|\\$|\u20AC|\u00A3|\u0631\u064A\u0627\u0644|\u0631\\.\\s?\u0633|sar|sr|usd|aed|kwd|egp|\u062F\u0631\u0647\u0645|\u062F\u064A\u0646\u0627\u0631|\u062C\u0646\u064A\u0647"
                    + "|min(?:ute)?s?|mins?|hours?|hrs?|sec(?:ond)?s?|days?"
                    + "|\u062F\u0642\u064A\u0642\u0629|\u062F\u0642\u064A\u0642\u0647|\u062F\u0642\u0627\u0626\u0642|\u062F\u0642\u0627\u064A\u0642|\u0633\u0627\u0639\u0629|\u0633\u0627\u0639\u0647|\u0633\u0627\u0639\u0627\u062A|\u062B\u0627\u0646\u064A\u0629|\u062B\u0648\u0627\u0646\u064A|\u064A\u0648\u0645|\u0623\u064A\u0627\u0645|\u0627\u064A\u0627\u0645"
                    + "|street|st|road|rd|avenue|ave|\u0634\u0627\u0631\u0639|\u0637\u0631\u064A\u0642|\u062D\u064A)"
                    + "(?![A-Za-z" + ARABIC_LETTER + "])", FLAGS);

    /** Words around a 4 digit number that make it a year, not a code. */
    private static final Pattern YEAR_CONTEXT = Pattern.compile(
            "(?:year|years|until|valid|expir\\w*|since|deadline|copyright|\u00A9|edition"
                    + "|birth|born|dob|d\\.o\\.b|age"
                    + "|\u0633\u0646\u0629|\u0633\u0646\u0648\u0627\u062A|\u062D\u062A\u0649|\u0644\u063A\u0627\u064A\u0629|\u0635\u0627\u0644\u062D|\u0635\u0644\u0627\u062D\u064A\u0629|\u064A\u0646\u062A\u0647\u064A|\u0627\u0646\u062A\u0647\u0627\u0621|\u062D\u0642\u0648\u0642"
                    + "|\u0645\u064A\u0644\u0627\u062F|\u0645\u0648\u0627\u0644\u064A\u062F|\u062A\u0627\u0631\u064A\u062E|\u0639\u0645\u0631|\u0647\u062C\u0631\u064A)", FLAGS);

    private static final Pattern CONTIGUOUS = Pattern.compile(
            "(?<![0-9A-Za-z])([0-9]{4,8})(?![0-9A-Za-z])");
    /** 482 913, 482-913, 1234-5678 (two equal groups). */
    private static final Pattern GROUPED = Pattern.compile(
            "(?<![0-9A-Za-z]|[0-9][ \\-])([0-9]{3,4})[ \\-]([0-9]{3,4})(?![0-9A-Za-z]|[ \\-][0-9])");
    /** 4 8 2 9 1 3 */
    private static final Pattern SPACED = Pattern.compile(
            "(?<![0-9A-Za-z])([0-9])(?:\\s+[0-9]){3,7}(?![0-9A-Za-z])");

    private OtpRules() {
    }

    private static final class Candidate {
        final String value;
        final int start;
        final int dist;

        Candidate(String value, int start, int dist) {
            this.value = value;
            this.start = start;
            this.dist = dist;
        }
    }

    /** The code in the text, or null when there is none. */
    public static String extract(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String text = normalizeDigits(raw);

        List<int[]> strong = spans(STRONG, text);
        List<int[]> weak = spans(WEAK, text);
        if (strong.isEmpty() && weak.isEmpty()) {
            return null;
        }
        if (strong.isEmpty() && PROMO.matcher(text).find()) {
            return null;
        }

        List<Candidate> found = new ArrayList<>();
        List<int[]> taken = new ArrayList<>();

        Matcher grouped = GROUPED.matcher(text);
        while (grouped.find()) {
            String a = grouped.group(1);
            String b = grouped.group(2);
            if (a.length() != b.length()) {
                continue;
            }
            consider(text, grouped.start(), grouped.end(), a + b, false, strong, weak, found, taken);
        }

        Matcher spaced = SPACED.matcher(text);
        while (spaced.find()) {
            String digits = digitsOnly(spaced.group());
            if (digits.length() < 4 || digits.length() > 8) {
                continue;
            }
            consider(text, spaced.start(), spaced.end(), digits, false, strong, weak, found, taken);
        }

        Matcher plain = CONTIGUOUS.matcher(text);
        while (plain.find()) {
            consider(text, plain.start(), plain.end(), plain.group(1), true, strong, weak, found, taken);
        }

        if (found.isEmpty()) {
            return null;
        }
        Collections.sort(found, new Comparator<Candidate>() {
            @Override
            public int compare(Candidate a, Candidate b) {
                if (a.dist != b.dist) {
                    return a.dist < b.dist ? -1 : 1;
                }
                return a.start < b.start ? -1 : (a.start == b.start ? 0 : 1);
            }
        });
        return found.get(0).value;
    }

    private static void consider(String text, int start, int end, String value, boolean contiguous,
                                 List<int[]> strong, List<int[]> weak, List<Candidate> found,
                                 List<int[]> taken) {
        if (overlaps(taken, start, end)) {
            return;
        }
        taken.add(new int[]{start, end});

        String before = sentencePrefix(text, start);
        int strongDist = nearest(strong, start, end);
        int weakDist = nearest(weak, start, end);
        int dist = Math.min(strongDist, weakDist);
        // "Your OTP for the payment of SAR 150 at X is 482913": far from the keyword, but the
        // number is what the sentence that starts with the keyword says it is.
        boolean answers = LEADS_IN.matcher(before).find() && STRONG.matcher(before).find();
        if (dist > MAX_GAP) {
            if (!answers) {
                return;
            }
            dist = MAX_GAP;
        }
        if (value.length() >= 7 && strongDist > MAX_GAP && !answers) {
            return;
        }
        if (looksLikeDateOrDecimal(text, start, end)) {
            return;
        }
        if (contiguous && value.length() == 4 && isYear(value) && hasYearContext(text, start, end)) {
            return;
        }
        if (value.length() == 8 && looksLikeCompactDate(value)) {
            return;
        }
        if (looksLikePhone(text, start, end)) {
            return;
        }
        if (UNIT_AFTER.matcher(text).region(end, text.length()).lookingAt()) {
            return;
        }
        if (EXPIRY_BEFORE.matcher(before).find()) {
            return;
        }
        if (isLabelledAsSomethingElse(before)) {
            return;
        }
        found.add(new Candidate(value, start, dist));
    }

    /**
     * True when the words right before the number label it as an address part, id or amount.
     * "verification code for the national address is 4829" still counts as a code: a strong
     * keyword earlier in the sentence, with no digits between it and the label, wins.
     */
    private static boolean isLabelledAsSomethingElse(String before) {
        String tail = before.length() > 48 ? before.substring(before.length() - 48) : before;
        Matcher label = LABEL_BEFORE.matcher(tail);
        if (!label.find()) {
            return false;
        }
        String ahead = before.substring(0, before.length() - (tail.length() - label.start()));
        return !(STRONG.matcher(ahead).find() && !hasDigit(ahead));
    }

    /** The text of the sentence before the number (a dot, "!", "?" or a new line ends one). */
    private static String sentencePrefix(String text, int start) {
        int from = Math.max(0, start - 160);
        int begin = from;
        for (int i = start - 1; i >= from; i--) {
            char c = text.charAt(i);
            if (c == '.' || c == '!' || c == '?' || c == '\u061F' || c == '\n') {
                // A dot inside a number or an abbreviation (p.o.) does not end the sentence.
                if (c == '.' && i + 1 < text.length() && Character.isDigit(text.charAt(i + 1))) {
                    continue;
                }
                begin = i + 1;
                break;
            }
        }
        return text.substring(begin, start);
    }

    private static boolean looksLikeDateOrDecimal(String t, int s, int e) {
        if (s >= 2 && isDateSeparator(t.charAt(s - 1)) && Character.isDigit(t.charAt(s - 2))) {
            return true;
        }
        return e + 1 < t.length() && isDateSeparator(t.charAt(e)) && Character.isDigit(t.charAt(e + 1));
    }

    private static boolean isDateSeparator(char c) {
        return c == '/' || c == '.' || c == ':' || c == '-' || c == ',';
    }

    private static boolean looksLikeCompactDate(String v) {
        int year = Integer.parseInt(v.substring(0, 4));
        int month = Integer.parseInt(v.substring(4, 6));
        int day = Integer.parseInt(v.substring(6, 8));
        return year >= 1900 && year <= 2100 && month >= 1 && month <= 12 && day >= 1 && day <= 31;
    }

    private static boolean isYear(String v) {
        int n = Integer.parseInt(v);
        return n >= 1900 && n <= 2100;
    }

    private static boolean hasYearContext(String t, int s, int e) {
        int from = Math.max(0, s - 20);
        int to = Math.min(t.length(), e + 15);
        return YEAR_CONTEXT.matcher(t.substring(from, to)).find();
    }

    /** Digits (3 or more) right next to the number, across spaces and dashes: part of a phone. */
    private static boolean looksLikePhone(String t, int s, int e) {
        int i = s - 1;
        if (i >= 0 && (t.charAt(i) == ' ' || t.charAt(i) == '-' || t.charAt(i) == '(')) {
            while (i >= 0 && (t.charAt(i) == ' ' || t.charAt(i) == '-' || t.charAt(i) == '(')) {
                i--;
            }
            int run = 0;
            while (i >= 0 && Character.isDigit(t.charAt(i))) {
                run++;
                i--;
            }
            if (run >= 3) {
                return true;
            }
        }
        int j = e;
        if (j < t.length() && (t.charAt(j) == ' ' || t.charAt(j) == '-' || t.charAt(j) == ')')) {
            while (j < t.length() && (t.charAt(j) == ' ' || t.charAt(j) == '-' || t.charAt(j) == ')')) {
                j++;
            }
            int run = 0;
            while (j < t.length() && Character.isDigit(t.charAt(j))) {
                run++;
                j++;
            }
            return run >= 3;
        }
        return false;
    }

    private static List<int[]> spans(Pattern pattern, String text) {
        List<int[]> list = new ArrayList<>();
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            list.add(new int[]{m.start(), m.end()});
        }
        return list;
    }

    private static boolean overlaps(List<int[]> taken, int s, int e) {
        for (int[] span : taken) {
            if (s < span[1] && e > span[0]) {
                return true;
            }
        }
        return false;
    }

    /** Characters between the number and the closest keyword (0 when they touch). */
    private static int nearest(List<int[]> hints, int s, int e) {
        int best = Integer.MAX_VALUE;
        for (int[] h : hints) {
            int gap = Math.max(0, Math.max(h[0] - e, s - h[1]));
            if (gap < best) {
                best = gap;
            }
        }
        return best;
    }

    private static boolean hasDigit(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String digitsOnly(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                out.append(c);
            }
        }
        return out.toString();
    }

    /** Arabic-Indic (\u0660-\u0669) and Persian (\u06F0-\u06F9) digits become 0-9, one char for one char. */
    static String normalizeDigits(String s) {
        char[] chars = s.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (c >= '\u0660' && c <= '\u0669') {
                chars[i] = (char) ('0' + (c - '\u0660'));
            } else if (c >= '\u06F0' && c <= '\u06F9') {
                chars[i] = (char) ('0' + (c - '\u06F0'));
            }
        }
        return new String(chars);
    }
}
