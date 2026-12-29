package app.voidhack.extension.applemusic.analysis;

import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;

/** Đổi phân tích của Apple thành dòng chữ, ví dụ "128 BPM · A♭ minor". */
final class TempoKeyText {
    private TempoKeyText() {}

    /** Chuỗi rỗng khi không có cả tempo lẫn tông. */
    static String format(JSONObject analysis) {
        if (analysis == null) return "";
        int bpm = tempo(analysis);
        String key = key(analysis.optJSONObject("key"));
        String tempo = bpm > 0 ? bpm + " BPM" : "";
        if (tempo.isEmpty()) return key;
        return key.isEmpty() ? tempo : tempo + " · " + key;
    }

    // Một số bài Apple không cho bpm; khi đó tính từ khoảng cách trung vị giữa các nhịp.
    private static int tempo(JSONObject analysis) {
        JSONObject bpm = analysis.optJSONObject("bpm");
        double main = bpm == null ? 0 : bpm.optDouble("main", 0);
        if (main > 0) return (int) Math.round(main);
        JSONObject grid = analysis.optJSONObject("beats");
        JSONArray beats = grid == null ? null : grid.optJSONArray("beatsInMilliseconds");
        if (beats == null || beats.length() < 8) return 0;
        double[] gaps = new double[beats.length() - 1];
        for (int i = 0; i < gaps.length; i++) gaps[i] = beats.optDouble(i + 1) - beats.optDouble(i);
        Arrays.sort(gaps);
        double median = gaps[gaps.length / 2];
        return median > 0 ? (int) Math.round(60000 / median) : 0;
    }

    private static String key(JSONObject key) {
        JSONObject main = key == null ? null : key.optJSONObject("main");
        if (main == null) return "";
        String tonic = main.optString("tonic"), mode = main.optString("mode");
        if (!tonic.matches("[A-G][#b♯♭]?") || !(mode.equals("major") || mode.equals("minor"))) return "";
        return tonic.replace('#', '♯').replace('b', '♭') + " " + mode;
    }
}
