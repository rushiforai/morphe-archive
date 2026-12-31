package app.geniusboard.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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
    private static final int MAX_RAW_CHARS = 2000;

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

    /** The readable lines from top to bottom, with secrets hidden. */
    static List<String> clean(List<Line> lines, String packageName, int screenLeft, int screenRight, boolean rtl) {
        List<Line> sorted = new ArrayList<>(lines);
        Collections.sort(sorted, (a, b) -> Integer.compare(a.top, b.top));
        boolean labelSides = isTwoSidedChat(packageName);

        List<String> out = new ArrayList<>();
        String previous = "";
        for (Line line : sorted) {
            String raw = line.text.length() > MAX_RAW_CHARS ? line.text.substring(0, MAX_RAW_CHARS) : line.text;
            String text = raw.replaceAll("[\\s\\u200e\\u200f]+", " ").trim();
            if (!hasLetter(text) || text.equals(previous)) continue;
            previous = text;
            text = SecretFilter.clean(text);
            if (text.length() > MAX_LINE_CHARS) text = text.substring(0, MAX_LINE_CHARS) + "…";
            out.add(labelSides ? side(line, screenLeft, screenRight, rtl) + text : text);
        }
        return out;
    }

    /** The first line is usually the page title or the name of the person being messaged. */
    static String title(List<String> lines) {
        String first = lines.isEmpty() ? "" : lines.get(0);
        return first.length() > 60 || first.startsWith("Me: ") || first.startsWith("Them: ") ? "" : first;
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
