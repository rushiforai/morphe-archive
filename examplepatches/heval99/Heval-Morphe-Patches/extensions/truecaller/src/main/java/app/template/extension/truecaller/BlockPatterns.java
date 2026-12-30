package app.template.extension.truecaller;

import android.content.Context;
import android.os.Build;
import android.telephony.PhoneNumberUtils;
import android.telephony.TelephonyManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Block number patterns" (#259): the user's own patterns for numbers to block, asked right after Truecaller's own number
 * series rules found nothing. Truecaller has then already let its allow list, exact rules and the phone's contacts win.
 * The patterns stay in Patch settings and are never written to Truecaller's block list, which syncs to its server.
 *
 * <p>In a pattern {@code #} is one digit and {@code *} any number of digits. A pattern that starts with {@code +} (or 00) is
 * compared with the number in international form. One without is compared with the number as it arrived when that has no
 * country code, and, for numbers of the phone's own country, with the national number with and without its trunk digit
 * ("0140*" matches +33140123456 on a French SIM). Spaces, dashes, dots, slashes and round brackets are ignored. An entry with other
 * characters, or with fewer than {@value #MIN_DIGITS} fixed digits, is skipped, so "*" alone never blocks everyone.
 * Emergency numbers are never blocked.
 */
@SuppressWarnings("unused")
public final class BlockPatterns {
    static final String FEATURE = "truecaller.block_patterns";
    static final int MAX_PATTERNS = 50, MAX_PATTERN = 40, MAX_NUMBER = 32, MIN_DIGITS = 3;
    /** Service and emergency numbers have no country code, so they are only compared as they arrived. */
    private static final int MAX_SHORT_NUMBER = 6;

    /** The patterns compiled from {@link #words}. HevalSettings replaces the set on every change, so identity is enough. */
    private static final class Compiled {
        final Set<String> words;
        final List<String> patterns;

        Compiled(Set<String> words) {
            this.words = words;
            this.patterns = compile(words);
        }
    }

    private static volatile Compiled compiled;

    private BlockPatterns() {
    }

    /**
     * Whether one of the user's patterns matches the caller. {@code number} is the number as Truecaller got it and
     * {@code other} the second form it carries (often empty); {@code phoneNumberUtil} is the app's libphonenumber. Answers
     * false, which is stock, with no patterns and on any error.
     */
    public static boolean blocks(Object phoneNumberUtil, String number, String other) {
        try {
            Set<String> words = HevalSettings.getHidden(FEATURE);
            if (words.isEmpty()) return false;
            Compiled current = compiled;
            if (current == null || current.words != words) compiled = current = new Compiled(words);
            if (current.patterns.isEmpty()) return false;
            String region = region();
            int code = region.isEmpty() || phoneNumberUtil == null ? 0 : (int) phoneNumberUtil.getClass()
                    .getMethod("getCountryCodeForRegion", String.class).invoke(phoneNumberUtil, region);
            String trunk = code <= 0 ? null : (String) phoneNumberUtil.getClass()
                    .getMethod("getNddPrefixForRegion", String.class, boolean.class).invoke(phoneNumberUtil, region, true);
            return (matches(current.patterns, number, code, trunk) || matches(current.patterns, other, code, trunk))
                    && !isEmergency(number) && !isEmergency(other);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean isEmergency(String number) {
        if (number == null || number.isEmpty()) return false;
        if (Build.VERSION.SDK_INT < 29) return PhoneNumberUtils.isEmergencyNumber(number);
        Context context = AppContext.currentApplication();
        TelephonyManager telephony = context == null ? null : context.getSystemService(TelephonyManager.class);
        return telephony != null && telephony.isEmergencyNumber(number);
    }

    /** The phone's own country as an upper-case ISO code: the SIM's, else the network's, else empty. Needs no permission. */
    private static String region() {
        Context context = AppContext.currentApplication();
        Object service = context == null ? null : context.getSystemService(Context.TELEPHONY_SERVICE);
        if (!(service instanceof TelephonyManager)) return "";
        TelephonyManager telephony = (TelephonyManager) service;
        String region = telephony.getSimCountryIso();
        if (region == null || region.isEmpty()) region = telephony.getNetworkCountryIso();
        return region == null ? "" : region.toUpperCase(Locale.ROOT);
    }

    /** The usable entries of {@code words} in compared form, at most {@value #MAX_PATTERNS}. */
    static List<String> compile(Collection<String> words) {
        Set<String> patterns = new LinkedHashSet<>();
        for (String word : words) {
            if (patterns.size() == MAX_PATTERNS) break;
            String pattern = clean(word, true);
            if (pattern == null || pattern.length() > MAX_PATTERN) continue;
            int digits = 0;
            for (int i = 0; i < pattern.length(); i++) if (isDigit(pattern.charAt(i))) digits++;
            if (digits >= MIN_DIGITS) patterns.add(pattern);
        }
        return new ArrayList<>(patterns);
    }

    /**
     * Whether one of the compiled {@code patterns} matches {@code raw}. {@code code} is the calling code of the phone's own
     * country (0 when unknown) and {@code trunk} the digits dialled before a national number there, or null.
     */
    static boolean matches(List<String> patterns, String raw, int code, String trunk) {
        String number = clean(raw, false);
        if (number == null || number.length() > MAX_NUMBER) return false;
        String prefix = trunk == null ? "" : trunk;
        String home = "+" + code;

        String international = null; // with the country code
        String subscriber = null; // national, without the trunk digits; only for the phone's own country
        Set<String> national = new LinkedHashSet<>();
        if (number.startsWith("+")) {
            international = number;
            if (code > 0 && number.startsWith(home)) subscriber = number.substring(home.length());
        } else {
            national.add(number);
            if (code > 0 && number.length() > MAX_SHORT_NUMBER) {
                subscriber = !prefix.isEmpty() && number.startsWith(prefix) ? number.substring(prefix.length()) : number;
                international = home + subscriber;
            }
        }
        if (subscriber != null) {
            national.add(subscriber);
            national.add(prefix + subscriber);
        }

        for (String pattern : patterns) {
            Collection<String> forms = !pattern.startsWith("+") ? national
                    : international == null ? Collections.<String>emptySet() : Collections.singleton(international);
            for (String form : forms) if (glob(pattern, form)) return true;
        }
        return false;
    }

    /**
     * {@code text} without separators, a leading 00 as +, and every script's digits as 0-9; null when nothing is left or it
     * holds anything else. {@code wildcards} also accepts # and *.
     */
    static String clean(String text, boolean wildcards) {
        if (text == null) return null;
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int digit = Character.digit(c, 10);
            if (digit >= 0) out.append((char) ('0' + digit));
            else if (c == '+' && out.length() == 0 || wildcards && (c == '#' || c == '*')) out.append(c);
            else if (!isSeparator(c)) return null;
        }
        if (out.length() >= 2 && out.charAt(0) == '0' && out.charAt(1) == '0') out.replace(0, 2, "+");
        return out.length() == 0 ? null : out.toString();
    }

    private static boolean isSeparator(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || "-()./".indexOf(c) >= 0
                || c >= '\u2010' && c <= '\u2015' || Character.getType(c) == Character.FORMAT; // dashes, direction marks
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /** Whether the whole {@code text} matches; a mismatch only ever moves the last star on, so there is no backtracking blow-up. */
    static boolean glob(String pattern, String text) {
        int p = 0, t = 0, star = -1, from = 0;
        while (t < text.length()) {
            char want = p < pattern.length() ? pattern.charAt(p) : 0;
            char have = text.charAt(t);
            if (want == '*') {
                star = p++;
                from = t;
            } else if (want == have || want == '#' && isDigit(have)) {
                p++;
                t++;
            } else if (star >= 0) {
                p = star + 1;
                t = ++from;
            } else {
                return false;
            }
        }
        while (p < pattern.length() && pattern.charAt(p) == '*') p++;
        return p == pattern.length();
    }
}
