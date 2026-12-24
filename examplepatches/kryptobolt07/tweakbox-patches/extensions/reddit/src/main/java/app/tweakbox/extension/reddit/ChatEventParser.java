package app.tweakbox.extension.reddit;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static app.tweakbox.extension.reddit.ChatCache.eventKey;

final class ChatEventParser {
    private ChatEventParser() {}

    static ChatSearchIndex.Message parseEvent(String roomId, String roomName, String eventId, long timestamp,
                                              String senderId, String senderName, String senderAvatar,
                                              String eventType, String rawContent, boolean pinned) {
        if (rawContent == null || rawContent.isEmpty()) return null;
        try {
            JSONObject content = new JSONObject(rawContent);
            if (content.has("m.new_content")) {
                JSONObject replacement = content.optJSONObject("m.new_content");
                if (replacement != null) content = replacement;
            }
            if (content.optBoolean("removed") || content.optBoolean("redacted")
                    || content.has("moderation_status")) {
                return null;
            }
            String body = content.optString("body", "");
            if (isDeletedPlaceholder(body)) return null;

            String msgType = content.optString("msgtype", "");
            String media = "";
            String mediaUrl = "";
            int mediaWidth = 0;
            int mediaHeight = 0;
            if ("m.sticker".equals(eventType)) {
                media = "sticker";
                mediaUrl = extractMediaUrl(content);
                JSONObject info = content.optJSONObject("info");
                if (info != null) {
                    mediaWidth = info.optInt("w", 0);
                    mediaHeight = info.optInt("h", 0);
                }
            } else if ("m.image".equals(msgType)) {
                JSONObject info = content.optJSONObject("info");
                media = info != null && "image/gif".equals(info.optString("mimetype")) ? "gif" : "image";
                mediaUrl = extractMediaUrl(content);
                if (info != null) {
                    mediaWidth = info.optInt("w", 0);
                    mediaHeight = info.optInt("h", 0);
                    if (mediaWidth <= 0 || mediaHeight <= 0) {
                        JSONObject thumbInfo = info.optJSONObject("thumbnail_info");
                        if (thumbInfo != null) {
                            mediaWidth = thumbInfo.optInt("w", 0);
                            mediaHeight = thumbInfo.optInt("h", 0);
                        }
                    }
                }
            } else if ("m.text".equals(msgType) || "m.emote".equals(msgType) || "m.notice".equals(msgType)) {
                if (body.isEmpty()) return null;
            } else {
                return null;
            }
            if (body.isEmpty() && media.isEmpty()) return null;
            if (!media.isEmpty()) {
                JSONObject info = content.optJSONObject("info");
                String filename = content.isNull("filename") ? "" : content.optString("filename").trim();
                if (filename.isEmpty() && info != null && !info.isNull("filename")) {
                    filename = info.optString("filename").trim();
                }
                final JSONObject file = content.optJSONObject("file");
                if (filename.isEmpty() && file != null && !file.isNull("filename")) {
                    filename = file.optString("filename").trim();
                }
                body = ChatMediaRows.withFilename(body, filename);
            }

            String displaySender = (senderName != null && !senderName.isEmpty())
                    ? senderName : fallbackSenderName(senderId);
            return new ChatSearchIndex.Message(
                    eventId, senderId, displaySender, timestamp, body,
                    senderAvatar, roomId, roomName, media, mediaUrl, mediaWidth, mediaHeight, pinned);
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static String extractMediaUrl(JSONObject content) {
        if (content.optBoolean("com.reddit.nsfw_image")) {
            String blurred = content.optString("com.reddit.blurred_url", "");
            if (!blurred.isEmpty()) return blurred;
        }
        String url = content.optString("url", "");
        if (!url.isEmpty()) return url;
        JSONObject info = content.optJSONObject("info");
        return info != null ? info.optString("thumbnail_url", "") : "";
    }

    /** Returns how many of the two JSON parts could not be read, so the caller can log one line per scan. */
    static int parsePinnedState(String roomId, String contentJson, String unsignedJson,
                                         Set<String> pinnedKeys, Map<String, JSONObject> embedded) {
        int unreadable = 0;
        if (unsignedJson != null && !unsignedJson.isEmpty()) {
            try {
                JSONObject unsigned = new JSONObject(unsignedJson);
                JSONObject relations = unsigned.optJSONObject("m.relations");
                JSONObject map = relations != null ? relations.optJSONObject("m.room.pinned_events") : null;
                if (map != null) {
                    Iterator<String> keys = map.keys();
                    while (keys.hasNext()) {
                        String eventId = keys.next();
                        if (eventId == null || eventId.isEmpty()) continue;
                        String key = eventKey(roomId, eventId);
                        pinnedKeys.add(key);
                        JSONObject ev = map.optJSONObject(eventId);
                        if (ev != null) embedded.putIfAbsent(key, ev);
                    }
                }
            } catch (JSONException invalidPart) {
                unreadable++;
            }
        }
        if (contentJson != null && !contentJson.isEmpty()) {
            try {
                JSONObject content = new JSONObject(contentJson);
                JSONArray array = content.optJSONArray("pinned");
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        String eventId = array.optString(i, "");
                        if (!eventId.isEmpty()) pinnedKeys.add(eventKey(roomId, eventId));
                    }
                }
            } catch (JSONException invalidPart) {
                unreadable++;
            }
        }
        return unreadable;
    }

    static boolean hasReplies(JSONObject unsigned) {
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject thread = relations == null ? null : relations.optJSONObject("m.thread");
        return thread != null && thread.optInt("count", 0) > 0;
    }

    static void collectThreadParent(Set<String> roots, String room, JSONObject content) {
        JSONObject relation = content.optJSONObject("m.relates_to");
        if (relation == null || !"m.thread".equals(relation.optString("rel_type"))) return;
        String parent = relation.optString("event_id", "");
        if (!parent.isEmpty()) roots.add(eventKey(room, parent));
    }

    static boolean isRedactedUnsigned(String unsignedJson) {
        if (unsignedJson == null || unsignedJson.isEmpty() || !unsignedJson.contains("redacted_because")) {
            return false;
        }
        try {
            return new JSONObject(unsignedJson).has("redacted_because");
        } catch (JSONException ignored) {
            return true;
        }
    }

    static boolean isDeletedPlaceholder(String body) {
        return "[removed]".equals(body) || "[deleted]".equals(body);
    }

    private static String fallbackSenderName(String senderId) {
        if (senderId == null || senderId.isEmpty()) return "";
        int colon = senderId.indexOf(':');
        return colon > 1 ? senderId.substring(1, colon) : senderId;
    }
}
