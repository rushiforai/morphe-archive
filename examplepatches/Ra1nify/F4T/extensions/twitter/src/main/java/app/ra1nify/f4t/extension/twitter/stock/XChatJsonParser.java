package app.ra1nify.f4t.extension.twitter.stock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Parsers for XChat and DM GraphQL responses. */
final class XChatJsonParser {

    private XChatJsonParser() {
    }

    /** Parses GraphQL GetMessageReadTimestampsQuery response. */
    static List<BackendTypes.DmReadReceipt> parseDmReadReceipts(JSONObject root) {
        List<BackendTypes.DmReadReceipt> out = new ArrayList<BackendTypes.DmReadReceipt>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject holder = data != null ? data.optJSONObject("get_message_read_timestamps")
                : root.optJSONObject("get_message_read_timestamps");
        if (holder == null) return out;
        JSONArray arr = holder.optJSONArray("message_read_timestamps");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) continue;
            JSONObject userRes = item.optJSONObject("viewing_user_results");
            String uid = optStringSafe(userRes, "rest_id");
            if (uid.isEmpty()) continue;
            long seenMs = parseLongOrDefault(optStringSafe(item, "seen_at_timestamp_msec"), 0L);
            out.add(new BackendTypes.DmReadReceipt(uid, seenMs));
        }
        return out;
    }

    /** Parses GraphQL GetChatThemesQuery response. */
    static List<BackendTypes.ChatThemeItem> parseChatThemes(JSONObject root) {
        List<BackendTypes.ChatThemeItem> out = new ArrayList<BackendTypes.ChatThemeItem>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject holder = data != null ? data.optJSONObject("get_chat_themes")
                : root.optJSONObject("get_chat_themes");
        if (holder == null) return out;
        JSONArray arr = holder.optJSONArray("themes");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) continue;
            String id = optStringSafe(item, "id");
            if (id.isEmpty()) continue;
            BackendTypes.ChatThemeItem theme = new BackendTypes.ChatThemeItem();
            theme.id = id;
            theme.name = firstNonEmpty(optStringSafe(item, "name"), id);
            theme.selectable = item.optBoolean("is_selectable", true);
            JSONObject dark = item.optJSONObject("dark");
            JSONObject light = item.optJSONObject("light");
            JSONObject variant = dark != null ? dark : light;
            if (variant != null) {
                theme.sentBubbleColor = optStringSafe(variant, "sent_bubble_color");
                theme.receivedBubbleColor = optStringSafe(variant, "received_bubble_color");
                theme.tintColor = optStringSafe(variant, "tint_color");
            }
            out.add(theme);
        }
        return out;
    }

    /** Returns whether the mutation response has no error_code. */
    static boolean isXChatMutationOk(JSONObject root, String fieldName) {
        if (root == null) return false;
        JSONObject data = root.optJSONObject("data");
        JSONObject res = data != null ? data.optJSONObject(fieldName) : root.optJSONObject(fieldName);
        if (res == null) return true;
        String errCode = optStringSafe(res, "error_code");
        return errCode.isEmpty();
    }

    /** Parses CreateXChatInviteLinkMutation url field. */
    static String parseXChatInviteUrl(JSONObject root) {
        if (root == null) return "";
        JSONObject data = root.optJSONObject("data");
        JSONObject res = data != null ? data.optJSONObject("xchat_create_invite_link")
                : root.optJSONObject("xchat_create_invite_link");
        return optStringSafe(res, "url");
    }

    /** Parses Get/Update/Rotate XChat Number GraphQL response object. */
    static BackendTypes.XChatNumberInfo parseXChatNumber(JSONObject root, String fieldName) {
        if (root == null || fieldName == null || fieldName.isEmpty()) return null;
        JSONObject data = root.optJSONObject("data");
        JSONObject res = data != null ? data.optJSONObject(fieldName) : root.optJSONObject(fieldName);
        if (res == null) return null;
        BackendTypes.XChatNumberInfo info = new BackendTypes.XChatNumberInfo();
        info.number = optStringSafe(res, "number");
        info.enabled = res.optBoolean("enabled", false);
        info.privilege = optStringSafe(res, "privilege");
        info.visibility = optStringSafe(res, "visibility");
        return info;
    }

    private static String optStringSafe(JSONObject obj, String key) {
        if (obj == null || key == null || obj.isNull(key)) return "";
        Object val = obj.opt(key);
        if (val == null) return "";
        String s = String.valueOf(val).trim();
        return "null".equals(s) ? "" : s;
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.isEmpty()) return a;
        return b != null ? b : "";
    }

    private static long parseLongOrDefault(String raw, long fallback) {
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
