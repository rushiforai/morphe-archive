package app.voidhack.extension.applemusic.analysis;

import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;

/** Formats Apple audio analysis as a label such as "128 BPM · A♭ minor". */
final class TempoKeyText {
    private TempoKeyText() {}

    /** Returns an empty string if both tempo and key are missing. */
    static String format(JSONObject analysis) {
        if (analysis == null) return "";
        int bpm = tempo(analysis);
        String key = key(analysis.optJSONObject("key"));
        String tempo = bpm > 0 ? bpm + " BPM" : "";
        if (tempo.isEmpty()) return key;
        return key.isEmpty() ? tempo : tempo + " · " + key;
    }

    // If Apple omits BPM, estimate it from the median interval between beats.
    private static int tempo(JSONObject analysis) {
        JSONObject bpm = analysis.optJSONObject("bpm");
        double main = bpm == null ? 0 : bpm.optDouble("main", 0);
        if (main > 0 && Double.isFinite(main)) return (int) Math.round(main);
        JSONObject grid = analysis.optJSONObject("beats");
        JSONArray beats = grid == null ? null : grid.optJSONArray("beatsInMilliseconds");
        if (beats == null || beats.length() < 9) return 0;
        double[] times = new double[beats.length()];
        int count = 0;
        for (int i = 0; i < beats.length(); i++) {
            double time = beats.optDouble(i);
            // Zero is a valid beat at the very start of the recording.
            if (time >= 0 && Double.isFinite(time)) times[count++] = time;
        }
        if (count < 9) return 0;
        Arrays.sort(times, 0, count);
        double[] gaps = new double[count - 1];
        int n = 0;
        for (int i = 1; i < count; i++) {
            double gap = times[i] - times[i - 1];
            if (gap > 0) gaps[n++] = gap;
        }
        if (n < 8) return 0;
        Arrays.sort(gaps, 0, n);
        double median = (gaps[(n - 1) / 2] + gaps[n / 2]) / 2;
        return (int) Math.round(60000 / median);
    }

    private static String key(JSONObject key) {
        JSONObject main = key == null ? null : key.optJSONObject("main");
        if (main == null) return "";
        String tonic = main.optString("tonic"), mode = main.optString("mode");
        if (!tonic.matches("[A-G][#b♯♭]?") || !(mode.equals("major") || mode.equals("minor"))) return "";
        return tonic.replace('#', '♯').replace('b', '♭') + " " + mode;
    }
}
