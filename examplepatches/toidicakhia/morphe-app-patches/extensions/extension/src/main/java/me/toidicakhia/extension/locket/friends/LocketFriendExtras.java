package me.toidicakhia.extension.locket.friends;

import android.content.Context;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Manages custom friend nicknames, last-locket-sent timestamps,
 * and custom friend widget filtering.
 */
@SuppressWarnings("unused")
public final class LocketFriendExtras {
    private LocketFriendExtras() {
    }

    public static String resolveDisplayName(String friendKey, String originalName) {
        if (!LocketSettings.isFriendNicknameActive()) {
            return originalName;
        }
        try {
            JSONObject map = new JSONObject(LocketSettings.getFriendNicknamesJson());
            if (friendKey != null && map.has(friendKey)) {
                String nick = map.optString(friendKey, "").trim();
                if (!nick.isEmpty()) return nick;
            }
            if (originalName != null && map.has(originalName)) {
                String nick = map.optString(originalName, "").trim();
                if (!nick.isEmpty()) return nick;
            }
        } catch (Throwable ignored) {
        }
        return originalName;
    }

    public static void setNickname(Context context, String friendKey, String nickname) {
        if (friendKey == null || friendKey.trim().isEmpty()) return;
        try {
            JSONObject map = new JSONObject(LocketSettings.getFriendNicknamesJson());
            if (nickname == null || nickname.trim().isEmpty()) {
                map.remove(friendKey.trim());
            } else {
                map.put(friendKey.trim(), nickname.trim());
            }
            LocketSettings.setFriendNicknamesJson(context, map.toString());
        } catch (Throwable ignored) {
        }
    }

    public static void recordFriendMoment(Context context, String friendKey, String friendName, long timestampMs) {
        if (friendKey == null || friendKey.trim().isEmpty() || timestampMs <= 0L) return;
        try {
            JSONObject map = new JSONObject(LocketSettings.getFriendLastSendJson());
            JSONObject prev = map.optJSONObject(friendKey);
            if (prev != null && prev.optLong("ts", 0L) >= timestampMs) {
                return;
            }
            JSONObject entry = new JSONObject()
                    .put("name", friendName == null ? friendKey : friendName)
                    .put("ts", timestampMs);
            map.put(friendKey, entry);
            LocketSettings.setFriendLastSendJson(context, map.toString());
        } catch (Throwable ignored) {
        }
    }

    public static String formatLastSend(long timestampMs) {
        if (timestampMs <= 0L) return "Unknown";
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
            JSONObject map = new JSONObject(LocketSettings.getFriendLastSendJson());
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
        } catch (Throwable ignored) {
        }
        return lines;
    }

    public static boolean matchesWidgetFriendFilter(String uid, String username, String name) {
        if (!LocketSettings.isCustomFriendWidgetActive()) {
            return true;
        }
        String filter = LocketSettings.getWidgetFriendFilter();
        if (filter == null || filter.trim().isEmpty()) {
            return true;
        }
        String[] targets = filter.split(",");
        for (String raw : targets) {
            String t = raw.trim().toLowerCase(Locale.ROOT);
            if (t.isEmpty()) continue;
            if (uid != null && uid.toLowerCase(Locale.ROOT).equals(t)) return true;
            if (username != null && username.toLowerCase(Locale.ROOT).contains(t)) return true;
            if (name != null && name.toLowerCase(Locale.ROOT).contains(t)) return true;
        }
        return false;
    }
}
