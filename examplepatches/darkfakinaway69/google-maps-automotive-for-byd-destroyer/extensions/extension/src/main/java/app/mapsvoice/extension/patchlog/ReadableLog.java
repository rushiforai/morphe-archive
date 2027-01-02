package app.mapsvoice.extension.patchlog;

import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The log as View log shows it: the time and who wrote it, then what it says, in light colours on black. Without
 * [all], only what the patches wrote, the app's starts and its crashes: Android's own lines hide those.
 */
final class ReadableLog {
    static final int BACKGROUND = 0xFF0B0E11;
    static final int TEXT = 0xFFF2F4F7;
    private static final int TIME = 0xFF9FB3C8, NAME = 0xFF7CC7FF, WARNING = 0xFFFFC857, ERROR = 0xFFFF8A80;

    /** The names the patches log under. */
    private static final Set<String> OURS = new HashSet<>(Arrays.asList("BydGps", "BydSettings", "BydVoice", "DisplaySize",
            "FasterMaps", "MapsAssistantButton", "MapsCar", "MapsCarInfo", "MapsCompat", "MapsEnergyFeed", "MapsHybridBattery",
            "MapsMicroG", "MapsNowPlaying", "MapsSettings", "MapsVoiceEngine", "PatchLog", "SavedPlaces", "AndroidRuntime"));

    private ReadableLog() {
    }

    static CharSequence of(String log, boolean all) {
        SpannableStringBuilder shown = new SpannableStringBuilder();
        boolean crash = false;
        for (String line : log.split("\n")) {
            if (line.isEmpty()) continue;
            // "01-01 14:54:23.661 14361 14361 D Name: text", as logcat writes it; our own lines have only the time.
            boolean timed = line.length() > 18 && line.charAt(2) == '-' && line.charAt(8) == ':' && line.charAt(14) == '.';
            if (!timed) {
                // The rest of a crash.
                if (all || crash) add(shown, line + "\n", crash ? ERROR : TEXT, false);
                continue;
            }
            String time = line.substring(6, 14), rest = line.substring(18).trim();
            crash = false;
            if (rest.startsWith("-----")) {
                crash = rest.startsWith("----- CRASH");
                add(shown, "\n" + time + "  ", TIME, false);
                add(shown, rest.replace("-----", "").trim() + "\n", crash ? ERROR : NAME, true);
                continue;
            }
            String[] parts = rest.split("\\s+", 4);
            int colon = parts.length == 4 ? parts[3].indexOf(':') : -1;
            if (colon < 0) {
                if (all) add(shown, line + "\n", TEXT, false);
                continue;
            }
            String name = parts[3].substring(0, colon).trim();
            if (!all && !OURS.contains(name)) continue;
            char level = parts[2].charAt(0);
            add(shown, time + "  ", TIME, false);
            add(shown, name + "  ", NAME, true);
            add(shown, parts[3].substring(colon + 1).trim() + "\n", level == 'E' || level == 'F' ? ERROR : level == 'W' ? WARNING : TEXT, false);
        }
        return shown;
    }

    private static void add(SpannableStringBuilder to, String text, int color, boolean bold) {
        int from = to.length();
        to.append(text);
        to.setSpan(new ForegroundColorSpan(color), from, to.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (bold) to.setSpan(new StyleSpan(Typeface.BOLD), from, to.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}
