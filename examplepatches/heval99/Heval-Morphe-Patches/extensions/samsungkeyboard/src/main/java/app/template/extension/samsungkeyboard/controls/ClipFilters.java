package app.template.extension.samsungkeyboard.controls;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Clipboard filters": the row of chips over the clipboard that Samsung only shows on phones sold in China. There its
 * "AI writer" sorts the clips; here the text of a clip is sorted by the rules below, on the phone and without asking
 * anything else. Hooks: samsungkeyboard/features/ClipFiltersPatch.kt.
 */
@SuppressWarnings("unused")
public final class ClipFilters {
    static final String FEATURE = "samsungkeyboard.clip_filters";

    /** The kinds of a clip, one bit each, as the keyboard keeps them. (2 is a street address, 32 a picture.) */
    static final int TEXT = 1, PHONE = 4, WEBSITE = 8, EMAIL = 16;

    /** The chips Samsung has: All, Addresses, Phone numbers, Websites, Emails, Images. */
    private static final int STOCK_CHIPS = 6;
    private static final int ADDRESSES = 1;

    /** Only the start of a long text is looked at. */
    private static final int MOST = 2000;

    /** Every repeat is limited or cannot start twice at the same place, so a long text cannot make these slow. */
    private static final Pattern EMAIL_ADDRESS = Pattern.compile(
            "(?<![\\w.+%-])[\\w.+%-]{1,64}@(?:[\\p{L}\\p{N}-]{1,63}\\.){1,5}\\p{L}{2,24}(?![\\p{L}\\p{N}])");
    private static final Pattern WEB_ADDRESS = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(?:(?:https?|ftp)://[^\\s/]|www\\.[\\p{L}\\p{N}-]{1,63}\\.\\p{L}"
                    + "|(?:[\\p{L}\\p{N}](?:[\\p{L}\\p{N}-]{0,61})\\.){1,4}(?:com|org|net|edu|gov|info|io|app|dev|eu|dk|se|fi|de|ch|fr|nl|lu"
                    + "|es|pt|gr|ie|uk|ca|mx|br|au|nz|pl|cz|sk|hu|ro|bg|ua|tr|ru|cn|jp|kr|tv|co|ai|gl|fo"
                    // Also words: "Thank you.It was" is no website.
                    + "|(?-i:no|is|at|be|it|us|in|me))(?![\\p{L}\\p{N}-]|\\.\\p{L}))\\S{0,2000}",
            Pattern.CASE_INSENSITIVE);
    /** Digits in groups. What else it has to be is decided in {@link #isPhone}. */
    private static final Pattern NUMBER = Pattern.compile(
            "(?<![\\p{L}\\p{N}_#/-]|\\d[.,:])[+(]{0,2}\\d(?:[ \\u00a0().\\-/]{0,3}\\d){6,24}(?![\\p{L}\\p{N}_]|[.,:/-]\\d)");
    private static final Pattern DATE = Pattern.compile("(?:\\d{4}[-./ ]\\d{1,2}[-./ ]\\d{1,2}|\\d{1,2}[-./]\\d{1,2}[-./]\\d{4})(?:[ .-].*)?");
    private static final Pattern IP_ADDRESS = Pattern.compile("\\d{1,3}(?:\\.\\d{1,3}){3}");
    private static final Pattern DECIMAL = Pattern.compile("\\d+\\.\\d+");
    private static final Pattern THOUSANDS = Pattern.compile("\\d{1,3}(?:\\.\\d{3}){2,}|[1-9]\\d{0,2}(?:[ \\u00a0]\\d{3})+[ \\u00a0]000");
    private static final Pattern SINGLE_DIGITS = Pattern.compile("\\d(?:\\D+\\d)*");

    /** Whether our filters are used in this process: the switch is on and the keyboard has none of its own. */
    private static Boolean active;

    /** Where the keyboard asks whether it has the filters: [stock] is its own answer. Read once, as the chips are made once. */
    public static boolean on(boolean stock) {
        if (active == null) {
            try {
                // Asking also starts the settings where nothing else did.
                boolean on = HevalSettings.isEnabled(FEATURE);
                // Before the first unlock they can't be read: Samsung's answer for now, ours is asked for again later.
                if (!HevalSettings.isReady()) return stock;
                active = !stock && on;
            } catch (Throwable failure) {
                HevalSettings.reportFailure(FEATURE, failure);
                active = false;
            }
        }
        return stock || active;
    }

    /** Where a clip is sorted: its kinds, or -1 to leave that to the keyboard. */
    public static int sort(String text) {
        if (active == null || !active) return -1;
        try {
            return kinds(text);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return TEXT;
        }
    }

    /** The keyboard's list of chips (or of their names in its log) without the addresses, which our rules do not find. */
    public static List<?> chips(List<?> stock) {
        if (active == null || !active) return stock;
        if (stock.size() != STOCK_CHIPS) Log.w("Morphe-SamsungKeyboard", "Clipboard filters: another number of chips");
        return withoutAddresses(stock);
    }

    static List<?> withoutAddresses(List<?> stock) {
        if (stock.size() != STOCK_CHIPS) return stock;
        List<Object> chips = new ArrayList<>(stock);
        chips.remove(ADDRESSES);
        return chips;
    }

    /** What [text] has in it. */
    static int kinds(String text) {
        if (text == null) return TEXT;
        String rest = text.length() > MOST ? text.substring(0, MOST) : text;
        int kinds = TEXT;
        // Each kind is taken out, so the numbers and dots in it do not count for the next one.
        String withoutEmail = EMAIL_ADDRESS.matcher(rest).replaceAll(" ; ");
        if (!withoutEmail.equals(rest)) kinds |= EMAIL;
        String withoutWeb = WEB_ADDRESS.matcher(withoutEmail).replaceAll(" ; ");
        if (!withoutWeb.equals(withoutEmail)) kinds |= WEBSITE;
        Matcher number = NUMBER.matcher(withoutWeb);
        while (number.find()) {
            if (isPhone(number.group())) return kinds | PHONE;
        }
        return kinds;
    }

    /** 7 to 15 digits that are not a date, an address on a network, an amount or a list of digits. */
    static boolean isPhone(String number) {
        int digits = 0;
        for (int i = 0; i < number.length(); i++) if (Character.isDigit(number.charAt(i))) digits++;
        if (digits < 7 || digits > 15) return false;
        if (number.startsWith("+")) return true;
        if (number.startsWith("(")) number = number.substring(1);
        for (Pattern other : new Pattern[] {DATE, IP_ADDRESS, DECIMAL, THOUSANDS, SINGLE_DIGITS}) {
            if (other.matcher(number).matches()) return false;
        }
        return true;
    }

    private ClipFilters() { }
}
