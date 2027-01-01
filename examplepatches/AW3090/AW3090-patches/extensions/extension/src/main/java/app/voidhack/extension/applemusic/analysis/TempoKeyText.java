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

    private static final String[] NOTES =
            {"C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B"};
    private static final java.util.regex.Pattern BPM = java.util.regex.Pattern.compile("^(\\d+) BPM");
    private static final java.util.regex.Pattern KEY =
            java.util.regex.Pattern.compile("([A-G])([♯♭]?) (major|minor)$");

    /** Dòng chữ theo tốc độ đang nghe: BPM nhân theo tốc độ, tông dịch theo số nửa cung gần nhất. */
    static String atSpeed(String text, float speed) {
        if (text.isEmpty() || speed <= 0 || Math.abs(speed - 1f) < 0.001f) return text;
        java.util.regex.Matcher bpm = BPM.matcher(text);
        if (bpm.find()) {
            text = Math.round(Integer.parseInt(bpm.group(1)) * speed) + " BPM" + text.substring(bpm.end());
        }
        int shift = (int) Math.round(12 * Math.log(speed) / Math.log(2));
        java.util.regex.Matcher key = KEY.matcher(text);
        if (Math.floorMod(shift, 12) == 0 || !key.find()) return text;
        int note = "C D EF G A B".indexOf(key.group(1));
        note += key.group(2).equals("♯") ? 1 : key.group(2).equals("♭") ? -1 : 0;
        return text.substring(0, key.start()) + NOTES[Math.floorMod(note + shift, 12)] + " " + key.group(3);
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
