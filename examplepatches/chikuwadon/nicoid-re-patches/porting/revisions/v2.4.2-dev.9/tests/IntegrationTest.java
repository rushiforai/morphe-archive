package e.e.a;

import com.sauzask.nicoid.NicoidChormecastSenderService;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public final class IntegrationTest {
    public static void main(String[] args) throws Exception {
        Map<String, String> types = new HashMap<>();
        types.put("quality_mode", "string");
        types.put("mobile_quality_mode", "string");
        types.put("cast_fixed_quality", "string");
        types.put("floating_player_inertia", "boolean");
        types.put("flags", "set");
        types.put("gain", "float");
        Map<String, Object> legacy = new HashMap<>();
        legacy.put("quality_mode", 6);
        legacy.put("mobile_quality_mode", -1);
        legacy.put("cast_fixed_quality", "bad");
        legacy.put("floating_player_inertia", "false");
        legacy.put("flags", new HashSet<>(Arrays.asList("valid", 4)));
        legacy.put("gain", Float.NaN);
        legacy.put("unregistered", "ignored");
        Map<String, Object> normalized = PlaybackPreferences.normalizeExport(legacy, types);
        require(normalized.size() == 3);
        require("6".equals(normalized.get("quality_mode")));
        require("-1".equals(normalized.get("mobile_quality_mode")));
        require(Boolean.FALSE.equals(normalized.get("floating_player_inertia")));

        JSONObject backup = new JSONObject("{\"settings\":{"
                + "\"cast_fixed_quality\":{\"type\":\"int\",\"value\":720},"
                + "\"mobile_quality_mode\":{\"type\":\"int\",\"value\":99}}}");
        PlaybackPreferences.normalizeLegacyValues(backup, types);
        JSONObject entries = backup.getJSONObject("settings");
        require("720".equals(entries.getJSONObject("cast_fixed_quality").getString("value")));
        require("string".equals(entries.getJSONObject("cast_fixed_quality").getString("type")));
        require("int".equals(entries.getJSONObject("mobile_quality_mode").getString("type")));

        NicoidChormecastSenderService sender = new NicoidChormecastSenderService();
        require(PlaybackHandoffOptions.castQuality(sender, 0) == 0);
        sender.set("sm1", "sm1", 6, 0);
        require(PlaybackHandoffOptions.castQuality(sender, 4) == 6);
        require(PlaybackHandoffOptions.castCommentsHidden(sender, false));
        sender.set("sm2", "sm1", 6, 0);
        require(PlaybackHandoffOptions.castQuality(sender, 4) == 4);
        require(!PlaybackHandoffOptions.castCommentsHidden(sender, false));
        sender.set("sm2", "sm2", 99, 1);
        require(PlaybackHandoffOptions.castQuality(sender, 4) == 4);
        require(!PlaybackHandoffOptions.castCommentsHidden(sender, true));
        System.out.println("PASS legacy settings, canonical backup types and video-scoped Cast choices");
    }

    private static void require(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
