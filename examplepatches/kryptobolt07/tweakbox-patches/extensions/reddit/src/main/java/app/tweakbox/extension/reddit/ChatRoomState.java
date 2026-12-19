package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** What one server response says about one room. Absent fields stay empty and never imply an answer. */
final class ChatRoomState {
    final Map<String, String> names = new HashMap<>();
    final Map<String, String> portraits = new HashMap<>();
    /** When each name above was recorded. */
    final Map<String, Long> named = new HashMap<>();
    /** People whose own record shows the deleted placeholder. */
    final Set<String> gone = new HashSet<>();
    final Set<String> others = new LinkedHashSet<>();
    String id = "", kind = "", name = "", avatar, partner, community = "";
    ChatRooms.Status status = ChatRooms.Status.UNKNOWN;
    int visibility;
    long active;
    JSONObject pins;
    /** Set after merging, for history projection only. */
    ChatPeople.Member room;

    static JSONArray events(JSONObject object, String key) {
        JSONArray array = object.optJSONArray(key);
        if (array != null) return array;
        JSONObject nested = object.optJSONObject(key);
        return nested == null ? null : nested.optJSONArray("events");
    }

    static JSONArray timeline(JSONObject raw) {
        JSONArray events = events(raw, "chunk");
        if (events == null) events = events(raw, "timeline");
        return events == null ? raw.optJSONArray("events") : events;
    }

    /** Android org.json turns JSON null into "null" in optString; guard against it. */
    static String text(JSONObject object, String key) {
        if (object == null || object.isNull(key)) return "";
        String value = object.optString(key, "");
        return "null".equals(value) ? "" : value;
    }

    static String image(String url) {
        if (url == null || url.isEmpty()) return null;
        if (url.startsWith("mxc://") || url.startsWith("https://i.redd.it/")
                || url.startsWith("https://preview.redd.it/")
                || url.startsWith("https://styles.redditmedia.com/")
                || url.startsWith("https://www.redditstatic.com/")
                || (url.startsWith("https://") && (url.contains(".redditmedia.com/")
                || url.contains(".redditstatic.com/")))) {
            return url.replace("&amp;", "&");
        }
        return null;
    }

    /** History needs a projected room even when this session has not listed it yet. */
    static ChatRoomState of(ChatRooms.Room room) {
        ChatRoomState state = new ChatRoomState();
        state.id = room.id;
        state.room = room.member();
        if (room.type() == ChatRooms.Type.DIRECT && !room.partner.isEmpty()) {
            if (!room.unnamed()) state.names.put(room.partner, room.name);
            if (!ChatRooms.weakAvatar(room.avatar)) state.portraits.put(room.partner, room.avatar);
        }
        return state;
    }

    /** The members answer has the same events in another place. It says nothing about the room itself. */
    static JSONObject members(String id, JSONObject raw) throws JSONException {
        JSONArray chunk = raw.optJSONArray("chunk");
        return new JSONObject().put("room_id", id).put("state", chunk == null ? new JSONArray() : chunk);
    }

    static ChatRoomState read(JSONObject raw, String me) {
        ChatRoomState result = new ChatRoomState();
        result.id = text(raw, "room_id");
        ChatRooms.Status listed = ChatRooms.Status.of(text(raw, "membership"));
        ChatRooms.Status own = ChatRooms.Status.UNKNOWN;
        if (raw.has("hidden")) result.visibility = raw.optBoolean("hidden") ? 2 : 1;
        // Invites carry stripped state. Full state, when present, is read last and wins.
        for (String key : new String[]{"invite_state", "state", "account_data"}) {
            JSONArray batch = events(raw, key);
            for (int i = 0; batch != null && i < batch.length(); i++) {
                JSONObject event = batch.optJSONObject(i);
                JSONObject content = event == null ? null : event.optJSONObject("content");
                if (content == null) continue;
                switch (text(event, "type")) {
                    case "com.reddit.chat.type":
                        result.kind = text(content, "type");
                        JSONArray participants = content.optJSONArray("participants");
                        for (int p = 0; participants != null && p < participants.length(); p++) {
                            String uid = participants.isNull(p) ? "" : participants.optString(p, "");
                            if (!uid.isEmpty() && !uid.equals(me)) result.others.add(uid);
                        }
                        break;
                    case "com.reddit.hidden_chat":
                        if (content.has("hidden")) result.visibility = content.optBoolean("hidden") ? 2 : 1;
                        break;
                    case "com.reddit.subreddit":
                        result.community = text(content, "name");
                        if (result.avatar == null) result.avatar = image(text(content, "avatar_url"));
                        break;
                    case "m.room.name": result.name = text(content, "name"); break;
                    case "m.room.avatar": result.avatar = image(text(content, "url")); break;
                    case "m.room.pinned_events": result.pins = event; break;
                    case "m.room.member":
                        String user = text(event, "state_key");
                        String membership = text(content, "membership");
                        if (user.isEmpty()) break;
                        if (user.equals(me)) own = ChatRooms.Status.of(membership);
                        else {
                            result.others.add(user);
                            if ("join".equals(membership)) result.partner = user;
                        }
                        String sender = text(event, "sender");
                        JSONObject unsigned = event.optJSONObject("unsigned");
                        String display = ChatNames.retained(user, sender, content, unsigned);
                        if (ChatNames.placeholder(text(content, "displayname"))) result.gone.add(user);
                        if (!display.isEmpty()) {
                            result.names.put(user, display);
                            result.named.put(user, event.optLong("origin_server_ts"));
                        }
                        String url = ChatNames.portrait(user, sender, content, unsigned);
                        if (url != null) result.portraits.put(user, url);
                        break;
                }
            }
        }
        JSONObject summary = raw.optJSONObject("summary");
        JSONArray heroes = summary == null ? null : summary.optJSONArray("m.heroes");
        for (int i = 0; heroes != null && i < heroes.length(); i++) {
            String user = heroes.optString(i, "");
            if (!user.isEmpty() && !user.equals(me)) result.others.add(user);
        }
        // When both exist and disagree, keep the one that grants less.
        result.status = listed == ChatRooms.Status.UNKNOWN || (listed == ChatRooms.Status.JOINED
                && own != ChatRooms.Status.UNKNOWN) ? own : listed;
        boolean direct = "direct".equals(result.kind) || "reddit_titled_direct".equals(result.kind);
        // A departed partner still names a direct chat. Several people in an untyped room name nobody.
        if (direct ? result.partner == null && !result.others.isEmpty() : result.others.size() == 1) {
            result.partner = result.others.iterator().next();
        } else if (!direct) result.partner = null;
        if (result.partner != null && ChatNames.placeholder(result.name)) result.gone.add(result.partner);
        JSONArray events = timeline(raw);
        for (int i = 0; events != null && i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event != null) result.active = Math.max(result.active, event.optLong("origin_server_ts"));
        }
        return result;
    }

    /** Native builds an unnamed group's title from its members. Keep it short. */
    String everyone() {
        StringBuilder members = new StringBuilder();
        for (String user : others) {
            String name = names.get(user);
            if (name == null) continue;
            if (members.length() > 0) members.append(", ");
            members.append(name);
            if (members.length() >= 64) break;
        }
        return members.toString();
    }
}
