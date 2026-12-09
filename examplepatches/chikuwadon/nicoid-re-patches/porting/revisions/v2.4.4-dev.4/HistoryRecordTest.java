package e.e.a;

import org.json.JSONArray;
import org.json.JSONObject;

final class HistoryRecordTest {
    private static JSONObject video(int number) throws Exception {
        return new JSONObject().put("videourl", "sm" + number);
    }

    private static JSONArray history(int count) throws Exception {
        JSONArray rows = new JSONArray();
        for (int index = 1; index <= count; index++) {
            rows.put(video(index).put("viewCount", 3));
        }
        return rows;
    }

    private static void check(boolean condition, String scenario) {
        if (!condition) {
            throw new AssertionError(scenario);
        }
    }

    private static void bounds(JSONArray rows, int count, int oldest, int newest) throws Exception {
        check(rows.length() == count, "row count " + count);
        check(rows.getJSONObject(0).getString("videourl").equals("sm" + oldest), "oldest retained");
        check(rows.getJSONObject(count - 1).getString("videourl").equals("sm" + newest), "newest retained");
    }

    public static void main(String[] args) throws Exception {
        bounds(HistoryRecord.merge(new JSONArray(), video(1), 3000), 1, 1, 1);
        bounds(HistoryRecord.merge(history(100), video(101), 3000), 101, 1, 101);
        bounds(HistoryRecord.merge(history(2999), video(3000), 3000), 3000, 1, 3000);
        bounds(HistoryRecord.merge(history(3000), video(3001), 3000), 3000, 2, 3001);

        JSONArray replayed = HistoryRecord.merge(history(3000), video(1), 3000);
        bounds(replayed, 3000, 2, 1);
        check(replayed.getJSONObject(2999).getInt("viewCount") == 4, "existing view count incremented");
        for (int index = 0; index < 2999; index++) {
            check(replayed.getJSONObject(index).getString("videourl").equals("sm" + (index + 2)),
                  "newest-last order without duplicate");
        }

        bounds(HistoryRecord.merge(history(3000), video(3001), 100), 100, 2902, 3001);
        bounds(HistoryRecord.merge(history(5000), video(5001), 0), 5001, 1, 5001);
        bounds(HistoryRecord.merge(history(3000), video(3001), -1), 101, 2901, 3001);
        System.out.println("PASS: local history growth, exact retention, replay, unlimited and stock fallback");
    }
}
