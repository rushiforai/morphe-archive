package tw.maps;

import android.content.Context;
import android.util.Log;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tw.maps.SpeedCameraData.Camera;

/**
 * Where one road runs above another the same way, and on which of the two a point is. Without a route nobody knows on which
 * of them one drives, so there the alert says it. Made by tools/road_levels, which says where it is from.
 */
final class RoadLevels {
    private static final String TAG = "PamogugCameras", FILE = "tw_road_levels/levels.json";
    private static final RoadLevels NONE = new RoadLevels(Collections.emptySet(), Collections.emptySet());
    private static volatile RoadLevels held;

    private final Set<String> up, down;

    private RoadLevels(Set<String> up, Set<String> down) { this.up = up; this.down = down; }

    /** With nothing in it if it is missing: then nothing more is said. */
    static synchronized RoadLevels get(Context app) {
        if (held != null) return held;
        held = NONE;
        try (InputStream in = app.getAssets().open(FILE)) {
            held = read(new String(Points.bytes(in, 200_000), StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.w(TAG, "no road levels", e);
        }
        return held;
    }

    static RoadLevels read(String text) throws JSONException {
        JSONObject all = new JSONObject(text);
        if (!"tw-road-levels".equals(all.optString("format"))) throw new JSONException("format");
        return new RoadLevels(ids(all.getJSONArray("up")), ids(all.getJSONArray("down")));
    }

    private static Set<String> ids(JSONArray from) throws JSONException {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < from.length(); i++) ids.add(from.getString(i));
        return ids;
    }

    /** Whether one of the two is up on a road and the other on the street beneath, as far as the list is read and knows. */
    static boolean apart(Camera a, Camera b) {
        RoadLevels levels = held;
        return levels != null && levels.differ(a.id, b.id);
    }

    /** Whether this camera is on the street beneath another road, as far as the list is read and knows. */
    static boolean beneath(String camera) {
        RoadLevels levels = held;
        return levels != null && levels.down.contains(camera.split("/", 2)[0]);
    }

    static boolean beneath(CameraPlace place) {
        for (String id : place.ids()) if (!beneath(id)) return false;
        return !place.cameras.isEmpty();
    }

    boolean differ(String a, String b) {
        String one = a.split("/", 2)[0], other = b.split("/", 2)[0];
        return up.contains(one) && down.contains(other) || down.contains(one) && up.contains(other);
    }

    /** What to say of a place, or "" where there is only one road or its cameras are not all on the same. */
    String words(CameraPlace place, boolean chinese) {
        boolean above = false, below = false;
        for (String id : place.ids()) {
            String point = id.split("/", 2)[0];
            above |= up.contains(point);
            below |= down.contains(point);
        }
        if (above == below) return "";
        return above ? chinese ? "高架道路上" : "on the elevated road" : chinese ? "平面道路上" : "at street level";
    }
}
