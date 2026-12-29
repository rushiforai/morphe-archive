package app.sjshb57.extension.tieba;

import org.json.JSONArray;
import org.json.JSONObject;

public final class SidebarFilter {
    private SidebarFilter() {}

    public static void filter(JSONObject payload) {
        JSONObject data = payload == null ? null : payload.optJSONObject("sidebarData");
        if (data == null) return;

        data.remove("task_list");
        data.remove("checkin_module");
        data.remove("aiapps");
        data.remove("game_center");
        JSONObject game = data.optJSONObject("game_card");
        if (game != null) game.remove("mini_game");

        JSONObject tools = data.optJSONObject("tools");
        if (tools == null) return;
        filterTools(tools.optJSONArray("common_tools_list"));
        filterTools(tools.optJSONArray("all_tools_list"));
        filterTools(tools.optJSONArray("yunying_tools_list"));

        JSONArray groups = tools.optJSONArray("show_tools_list");
        if (groups == null) return;
        for (int i = groups.length() - 1; i >= 0; i--) {
            JSONObject group = groups.optJSONObject(i);
            if (group == null) continue;
            JSONArray entries = group.optJSONArray("tools_list");
            if (entries == null || entries.length() == 0) continue;
            filterTools(entries);
            if (entries.length() == 0) groups.remove(i);
        }
    }

    private static void filterTools(JSONArray entries) {
        if (entries == null) return;
        for (int i = entries.length() - 1; i >= 0; i--) {
            JSONObject entry = entries.optJSONObject(i);
            if (entry == null) continue;
            String title = entry.optString("title");
            if ("小卖部步行街".equals(title) || "度小满钱包".equals(title)) entries.remove(i);
        }
    }
}
