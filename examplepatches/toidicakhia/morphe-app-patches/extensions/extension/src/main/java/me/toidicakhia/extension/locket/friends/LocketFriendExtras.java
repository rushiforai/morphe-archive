package me.toidicakhia.extension.locket.friends;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import org.json.JSONObject;

/**
 * Manages custom friend nicknames and last-locket-sent timestamps.
 */
@SuppressWarnings("unused")
public final class LocketFriendExtras {

    private static final String TAG = "LocketFriendExtras";
    private static final Object NICKNAMES_LOCK = new Object();
    private static final Object LAST_SEND_LOCK = new Object();
    private static volatile NicknamesCache nicknamesCache = new NicknamesCache("", Collections.emptyMap());

    private static final class NicknamesCache {
        final String rawJson;
        final Map<String, String> map;

        NicknamesCache(String rawJson, Map<String, String> map) {
            this.rawJson = rawJson;
            this.map = map;
        }
    }

    private LocketFriendExtras() {}

    private static Map<String, String> getNicknamesMap() {
        String raw = LocketSettings.getFriendNicknamesJson();
        if (raw == null) {
            raw = "";
        }
        NicknamesCache cached = nicknamesCache;
        if (cached != null && raw.equals(cached.rawJson)) {
            return cached.map;
        }
        Map<String, String> parsed = parseNicknames(raw);
        nicknamesCache = new NicknamesCache(raw, parsed);
        return parsed;
    }

    private static Map<String, String> parseNicknames(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || "{}".equals(trimmed)) {
            return Collections.emptyMap();
        }
        try {
            JSONObject obj = new JSONObject(trimmed);
            Map<String, String> map = new HashMap<>();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                String nick = obj.optString(key, "").trim();
                if (!nick.isEmpty()) {
                    map.put(key, nick);
                }
            }
            return map.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(map);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Failed to parse friend nicknames JSON", error);
            return Collections.emptyMap();
        }
    }

    public static String resolveDisplayName(String friendKey, String originalName) {
        if (!LocketSettings.isFriendNicknameActive()) {
            return originalName;
        }
        Map<String, String> map = getNicknamesMap();
        if (map.isEmpty()) {
            return originalName;
        }
        if (friendKey != null) {
            String nick = map.get(friendKey);
            if (nick != null && !nick.isEmpty()) {
                return nick;
            }
        }
        if (originalName != null) {
            String nick = map.get(originalName);
            if (nick != null && !nick.isEmpty()) {
                return nick;
            }
        }
        return originalName;
    }

    public static void setNickname(Context context, String friendKey, String nickname) {
        if (friendKey == null || friendKey.trim().isEmpty()) {
            return;
        }
        String trimmedKey = friendKey.trim();
        synchronized (NICKNAMES_LOCK) {
            try {
                String raw = LocketSettings.getFriendNicknamesJson();
                JSONObject map;
                if (raw == null || raw.trim().isEmpty()) {
                    map = new JSONObject();
                } else {
                    try {
                        map = new JSONObject(raw);
                    } catch (Throwable parseError) {
                        LocketLogger.w(TAG, "Failed to parse friend nicknames JSON", parseError);
                        map = new JSONObject();
                    }
                }
                if (nickname == null || nickname.trim().isEmpty()) {
                    map.remove(trimmedKey);
                } else {
                    map.put(trimmedKey, nickname.trim());
                }
                String serialized = map.toString();
                LocketSettings.setFriendNicknamesJson(context, serialized);
                nicknamesCache = new NicknamesCache(serialized, parseNicknames(serialized));
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Failed to update friend nickname", error);
            }
        }
    }

    public static final class FriendMomentEntry {
        public final String friendKey;
        public final String friendName;
        public final long timestampMs;

        public FriendMomentEntry(String friendKey, String friendName, long timestampMs) {
            this.friendKey = friendKey;
            this.friendName = friendName;
            this.timestampMs = timestampMs;
        }
    }

    public static void recordFriendMoment(Context context, String friendKey, String friendName, long timestampMs) {
        if (friendKey == null || friendKey.trim().isEmpty() || timestampMs <= 0L) {
            return;
        }
        recordFriendMoments(context,
                Collections.singletonList(new FriendMomentEntry(friendKey, friendName, timestampMs)));
    }

    public static void recordFriendMoments(Context context, List<FriendMomentEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return;
        }
        synchronized (LAST_SEND_LOCK) {
            try {
                String raw = LocketSettings.getFriendLastSendJson();
                JSONObject map;
                if (raw == null || raw.trim().isEmpty()) {
                    map = new JSONObject();
                } else {
                    try {
                        map = new JSONObject(raw);
                    } catch (Throwable parseError) {
                        LocketLogger.w(TAG, "Failed to parse friend last-send JSON", parseError);
                        map = new JSONObject();
                    }
                }
                boolean changed = false;
                for (FriendMomentEntry entry : entries) {
                    if (entry == null
                            || entry.friendKey == null
                            || entry.friendKey.trim().isEmpty()
                            || entry.timestampMs <= 0L) {
                        continue;
                    }
                    String key = entry.friendKey;
                    JSONObject prev = map.optJSONObject(key);
                    if (prev != null && prev.optLong("ts", 0L) >= entry.timestampMs) {
                        continue;
                    }
                    JSONObject jsonEntry = new JSONObject()
                            .put("name", entry.friendName == null ? key : entry.friendName)
                            .put("ts", entry.timestampMs);
                    map.put(key, jsonEntry);
                    changed = true;
                }
                if (changed) {
                    LocketSettings.setFriendLastSendJson(context, map.toString());
                }
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Failed to record friend moment timestamp", error);
            }
        }
    }

    public static String formatLastSend(long timestampMs) {
        if (timestampMs <= 0L) {
            return "Unknown";
        }
        long now = System.currentTimeMillis();
        long diffSec = Math.max(0L, (now - timestampMs) / 1000L);
        String ago;
        if (diffSec < 60) {
            ago = diffSec + "s ago";
        } else if (diffSec < 3600) {
            ago = (diffSec / 60) + "m ago";
        } else if (diffSec < 86400) {
            ago = (diffSec / 3600) + "h ago";
        } else {
            ago = (diffSec / 86400) + "d ago";
        }
        String dateStr = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(new Date(timestampMs));
        return ago + " · " + dateStr;
    }

    public static List<String> getFormattedLastSends() {
        List<String> lines = new ArrayList<>();
        try {
            String raw = LocketSettings.getFriendLastSendJson();
            if (raw == null || raw.trim().isEmpty()) {
                return lines;
            }
            JSONObject map = new JSONObject(raw);
            Iterator<String> keys = map.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                JSONObject obj = map.optJSONObject(k);
                if (obj != null) {
                    String name = resolveDisplayName(k, obj.optString("name", k));
                    long ts = obj.optLong("ts", 0L);
                    lines.add(name + ": " + formatLastSend(ts));
                }
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Failed to parse friend last-send JSON", error);
        }
        return lines;
    }
}
