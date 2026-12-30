package app.template.extension.hevalcontrols;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.text.format.DateUtils;
import android.widget.Toast;

/**
 * "Copy match details" of the sports apps (2026-12-24): one plain text for every app.
 * <pre>
 * Arsenal 2-1 Chelsea
 * Premier League
 * Sat, 27 Dec 2026, 20:45
 * Emirates Stadium
 * https://...
 * </pre>
 * A line without a value is left out. The caller leaves the score out while the app hides it.
 */
@SuppressWarnings("unused")
public final class MatchText {
    private MatchText() { }

    /**
     * Copies the match and says so. {@code startMillis} 0 or less is an unknown start. False when nothing could be
     * copied (no team names, or no clipboard). Never throws.
     */
    public static boolean copy(Context context, String home, String away, String score, String competition,
                               long startMillis, String venue, String url) {
        try {
            String text = of(home, away, score, competition, startMillis <= 0 ? null : DateUtils.formatDateTime(context, startMillis,
                    DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                            | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_ALL), venue, url);
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (text == null || clipboard == null) return false;
            clipboard.setPrimaryClip(ClipData.newPlainText("Match", text));
            // Android 13 and later show their own note.
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    /** The text, or null without two team names. */
    static String of(String home, String away, String score, String competition, String start, String venue, String url) {
        if (blank(home) || blank(away)) return null;
        StringBuilder text = new StringBuilder(home.trim()).append(blank(score) ? " vs " : " " + score.trim() + " ").append(away.trim());
        for (String line : new String[] {competition, start, venue, url}) if (!blank(line)) text.append('\n').append(line.trim());
        return text.toString();
    }

    private static boolean blank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
