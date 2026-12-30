package app.template.extension.hevalcontrols;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * "Copy match statistics" of the sports apps (2026-12-26): a match's statistics as plain text for a chat.
 * <pre>
 * Arsenal 2-1 Chelsea
 * 1st half
 *
 * Shots
 *            14 | 6             | Total shots
 * 412/480 (86%) | 198/251 (79%) | Accurate passes
 *             - | 1             | Big chances
 * </pre>
 * The names stand last, so their length never moves a column. A chat font is not monospaced, but its digits share one
 * width: the values are padded with figure spaces, which are as wide as a digit.
 */
public final class StatsText {
    private static final char DIGIT_WIDE_SPACE = '\u2007';
    /** Left-to-right mark: keeps the home side on the left in a line with Arabic or Hebrew text. */
    private static final char LEFT_TO_RIGHT = '\u200e';
    private static final String MISSING = "-";

    private final String home, away, score, period;
    private final List<Group> groups = new ArrayList<>();

    private static final class Group {
        final String title;
        final List<String[]> rows = new ArrayList<>();

        Group(String title) {
            this.title = title;
        }
    }

    /** {@code score} null leaves the score out, {@code period} null its line. */
    public StatsText(String home, String away, String score, String period) {
        this.home = clean(home);
        this.away = clean(away);
        this.score = clean(score);
        this.period = clean(period);
    }

    /** Starts a block of rows; without a title it is only set apart. A block without rows is left out. */
    public void group(String title) {
        groups.add(new Group(clean(title)));
    }

    /** One statistic with its values as the app shows them. One missing value is a dash, a row without both is left out. */
    public void row(String name, String homeValue, String awayValue) {
        String[] row = {clean(homeValue), clean(awayValue), clean(name)};
        if (row[2].isEmpty() || row[0].isEmpty() && row[1].isEmpty()) return;
        if (groups.isEmpty()) group(null);
        groups.get(groups.size() - 1).rows.add(row);
    }

    /** The text, or null without two team names or without a row. */
    public String text() {
        if (home.isEmpty() || away.isEmpty()) return null;
        StringBuilder text = new StringBuilder();
        boolean mark = rightToLeft(home + away + score);
        line(text, mark, home, score.isEmpty() ? " vs " : " " + score + " ", away);
        if (!period.isEmpty()) line(text.append('\n'), rightToLeft(period), period);
        boolean any = false;
        for (Group group : groups) {
            if (group.rows.isEmpty()) continue;
            any = true;
            text.append('\n');
            if (!group.title.isEmpty()) line(text.append('\n'), rightToLeft(group.title), group.title);
            int homeWidth = 1, awayWidth = 1;
            for (String[] row : group.rows) {
                homeWidth = Math.max(homeWidth, width(row[0]));
                awayWidth = Math.max(awayWidth, width(row[1]));
            }
            for (String[] row : group.rows) {
                String left = row[0].isEmpty() ? MISSING : row[0], right = row[1].isEmpty() ? MISSING : row[1];
                line(text.append('\n'), rightToLeft(left + right + row[2]),
                        spaces(homeWidth - width(left)), left, " | ", right, spaces(awayWidth - width(right)), " | ", row[2]);
            }
        }
        return any ? text.toString() : null;
    }

    /** Copies {@link #text()} and says so. False when there is nothing to copy or no clipboard. Never throws. */
    public boolean copy(Context context) {
        try {
            String text = text();
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (text == null || clipboard == null) return false;
            clipboard.setPrimaryClip(ClipData.newPlainText("Match statistics", text));
            // Android 13 and later show their own note.
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Appends {@code parts}, with {@code marked} each behind a left-to-right mark, so they keep their order. */
    private static void line(StringBuilder text, boolean marked, String... parts) {
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (marked) text.append(LEFT_TO_RIGHT);
            text.append(part);
        }
    }

    private static boolean rightToLeft(String text) {
        for (int i = 0; i < text.length(); i++) {
            byte direction = Character.getDirectionality(text.charAt(i));
            if (direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                    || direction == Character.DIRECTIONALITY_ARABIC_NUMBER) return true;
        }
        return false;
    }

    private static int width(String value) {
        return value.codePointCount(0, value.length());
    }

    private static String spaces(int count) {
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < count; i++) spaces.append(DIGIT_WIDE_SPACE);
        return spaces.toString();
    }

    /** One line without surrounding space; "" for null. */
    private static String clean(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }
}
