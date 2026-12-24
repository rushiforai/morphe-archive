package app.geniusboard.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns raw on-screen text into a short, redacted transcript for the model. No Android dependencies. */
final class ScreenText {
    static final class Line {
        final String text;
        final int left;
        final int top;
        final int right;

        Line(String text, int left, int top, int right) {
            this.text = text;
            this.left = left;
            this.top = top;
            this.right = right;
        }
    }

    private static final int MAX_LINE_CHARS = 280;

    /** Chat apps that place my messages on one side and theirs on the other. */
    private static final String[] TWO_SIDED_CHATS = {
            "com.whatsapp", "org.telegram.", "org.thoughtcrime.securesms", "com.google.android.apps.messaging",
            "com.samsung.android.messaging", "com.facebook.orca", "com.instagram.android", "com.viber.voip"
    };

    private static final String[] PRIVATE_APPS = {
            "bank", "wallet", "paypal", "payment", "revolut", "venmo", "coinbase", "binance", "crypto", "isracard",
            "leumi", "bnhp", "hapoalim", "mizrahi", "password", "bitwarden", "lastpass", "keepass", "dashlane",
            "protonpass", "authenticator", "authy", ".otp"
    };

    private static final Pattern URL_QUERY = Pattern.compile("(https?://[^\\s?#]+)[?#]\\S*");
    /** Five or more digits, allowing common separators: cards, phone numbers, IDs, most one-time codes. */
    private static final Pattern LONG_NUMBER = Pattern.compile("\\+?\\d(?:[ \\-.()]{0,2}\\d){4,}");
    private static final Pattern SHORT_CODE = Pattern.compile("(?<!\\d)\\d{4}(?!\\d)");
    private static final Pattern CODE_WORD = Pattern.compile(
            "(?i)\\b(code|otp|pin|cvv|cvc|verification|passcode)\\b|\u05E7\u05D5\u05D3|\u05E1\u05D9\u05E1\u05DE");

    private ScreenText() {}

    static boolean isPrivateApp(String packageName, String appLabel, String userBlockList) {
        String pkg = packageName == null ? "" : packageName.toLowerCase(Locale.ROOT);
        String label = appLabel == null ? "" : appLabel.toLowerCase(Locale.ROOT);
        for (String word : PRIVATE_APPS) {
            if (pkg.contains(word) || label.contains(word)) return true;
        }
        if (userBlockList != null) {
            for (String entry : userBlockList.toLowerCase(Locale.ROOT).split("[,\\n]")) {
                String word = entry.trim();
                if (!word.isEmpty() && (pkg.contains(word) || label.contains(word))) return true;
            }
        }
        return false;
    }

    static String redact(String text) {
        String out = URL_QUERY.matcher(text).replaceAll("$1");
        out = LONG_NUMBER.matcher(out).replaceAll("[number]");
        if (CODE_WORD.matcher(out).find()) {
            Matcher m = SHORT_CODE.matcher(out);
            out = m.replaceAll("[number]");
        }
        return out;
    }

    /** Keeps the text nearest the bottom of the screen, where the newest messages and the text box are. */
    static String format(List<Line> lines, String packageName, int screenLeft, int screenRight, boolean rtl, int maxChars) {
        List<Line> sorted = new ArrayList<>(lines);
        Collections.sort(sorted, (a, b) -> Integer.compare(a.top, b.top));
        boolean labelSides = isTwoSidedChat(packageName);

        List<String> out = new ArrayList<>();
        String previous = "";
        for (Line line : sorted) {
            String text = line.text.replaceAll("[\\s\\u200e\\u200f]+", " ").trim();
            if (!hasLetter(text) || text.equals(previous)) continue;
            previous = text;
            text = redact(text);
            if (text.length() > MAX_LINE_CHARS) text = text.substring(0, MAX_LINE_CHARS) + "…";
            out.add(labelSides ? side(line, screenLeft, screenRight, rtl) + text : text);
        }

        int used = 0;
        int from = out.size();
        while (from > 0 && used + out.get(from - 1).length() + 1 <= maxChars) {
            from--;
            used += out.get(from).length() + 1;
        }
        StringBuilder sb = new StringBuilder();
        // The first line is usually the page title or the name of the person being messaged.
        if (from > 0 && out.get(0).length() <= 60) sb.append(out.get(0)).append("\n…\n");
        for (int i = from; i < out.size(); i++) {
            if (i > from) sb.append('\n');
            sb.append(out.get(i));
        }
        return sb.toString();
    }

    private static boolean isTwoSidedChat(String packageName) {
        if (packageName == null) return false;
        for (String prefix : TWO_SIDED_CHATS) {
            if (packageName.startsWith(prefix)) return true;
        }
        return false;
    }

    private static String side(Line line, int screenLeft, int screenRight, boolean rtl) {
        int width = Math.max(1, screenRight - screenLeft);
        int difference = (line.left - screenLeft) - (screenRight - line.right);
        if (Math.abs(difference) < width * 0.08f) return "";
        boolean onRight = difference > 0;
        return onRight != rtl ? "Me: " : "Them: ";
    }

    private static boolean hasLetter(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.isLetter(cp)) {
                return text.length() > 1;
            }
            i += Character.charCount(cp);
        }
        return false;
    }
}
