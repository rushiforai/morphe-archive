package app.jumpjump.extension;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class ResponseRewriter {

    private static final String TAG = "JJ_VIP";
    public static volatile boolean hideVipServers = false;

    private static final Pattern PROXY_RUN_TIME_PATTERN = Pattern.compile("\\\\\"proxyRunTime\\\\\":\\d+");
    private static final Pattern AD_WAIT_TIME_PATTERN = Pattern.compile("\\\\\"adWaitTime\\\\\":\\d+");

    private static final String[][] REPLACEMENTS = {
            {"\\\"adConfig\\\"", "\\\"adConfigX\\\""},
            {"\\\"appVersionNew\\\"", "\\\"appVersionNewX\\\""},
            {"\\\"announcement\\\"", "\\\"announcementX\\\""},
            {"\\\"announcements\\\"", "\\\"announcementsX\\\""},
            {"\\\"subscibe\\\":{\\\"visible\\\":true", "\\\"subscibe\\\":{\\\"visible\\\":false"},
            {"\\\"invite\\\":{\\\"visible\\\":true", "\\\"invite\\\":{\\\"visible\\\":false"},
            {"\\\"memberLevel\\\":0,\\\"showServiceExpireTime\\\"", "\\\"memberLevel\\\":2,\\\"showServiceExpireTime\\\""},
            {"\\\"split\\\":{\\\"visible\\\":true,\\\"available\\\":false", "\\\"split\\\":{\\\"visible\\\":true,\\\"available\\\":true"},
            {"\\\"checkAppToken\\\":true", "\\\"checkAppToken\\\":false"},
            {"\\\"trafficConfig\\\":{\\\"enable\\\":true", "\\\"trafficConfig\\\":{\\\"enable\\\":false"},
    };

    private ResponseRewriter() {
    }

    public static String rewrite(String raw) {
        if (raw == null) {
            return null;
        }
        String out = raw;
        for (String[] pair : REPLACEMENTS) {
            out = out.replace(pair[0], pair[1]);
        }
        if (out.contains("proxyRunTime")) {
            out = PROXY_RUN_TIME_PATTERN.matcher(out).replaceAll("\\\\\"proxyRunTime\\\\\":8640000");
        }
        if (out.contains("adWaitTime")) {
            out = AD_WAIT_TIME_PATTERN.matcher(out).replaceAll("\\\\\"adWaitTime\\\\\":0");
        }
        if (hideVipServers && out.contains("groups") && out.contains("memberLevel")) {
            out = filterOutVipServers(out);
        }
        return out;
    }

    private static String filterOutVipServers(String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            int removed = unwrapAndFilter(root, 0);
            if (removed > 0) {
                Log.i(TAG, "Filtered " + removed + " VIP server entries");
                return root.toString();
            }
            return jsonStr;
        } catch (Exception ignored) {
            return jsonStr;
        }
    }

    private static int unwrapAndFilter(JSONObject obj, int depth) {
        if (depth > 4) {
            return 0;
        }
        int removed = 0;

        Object groupsObj = obj.opt("groups");
        if (groupsObj instanceof JSONObject) {
            removed += filterGroupObject((JSONObject) groupsObj);
        } else if (groupsObj instanceof JSONArray) {
            JSONArray arr = (JSONArray) groupsObj;
            JSONArray kept = filterFreeArray(arr);
            int delta = arr.length() - kept.length();
            if (delta > 0) {
                try {
                    obj.put("groups", kept);
                    removed += delta;
                } catch (Exception ignored) {
                }
            }
        }

        // Unwrap nested envelope keys ("data", "bodyContent", "body", "response", "result") whether object or JSON string.
        for (String key : new String[]{"data", "bodyContent", "body", "response", "result"}) {
            if (!obj.has(key)) {
                continue;
            }
            Object child = obj.opt(key);
            if (child instanceof JSONObject) {
                removed += unwrapAndFilter((JSONObject) child, depth + 1);
            } else if (child instanceof String) {
                String s = ((String) child).trim();
                if (s.startsWith("{") && s.contains("groups")) {
                    try {
                        JSONObject parsed = new JSONObject(s);
                        int sub = unwrapAndFilter(parsed, depth + 1);
                        if (sub > 0) {
                            obj.put(key, parsed.toString());
                            removed += sub;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return removed;
    }

    private static int filterGroupObject(JSONObject groups) {
        int removed = 0;
        JSONArray names = groups.names();
        if (names == null) {
            return 0;
        }
        for (int i = 0; i < names.length(); i++) {
            String key = names.optString(i);
            JSONObject bucket = groups.optJSONObject(key);
            if (bucket == null) {
                continue;
            }
            JSONArray list = bucket.optJSONArray("list");
            if (list == null) {
                continue;
            }
            JSONArray kept = filterFreeArray(list);
            int delta = list.length() - kept.length();
            if (delta > 0) {
                try {
                    bucket.put("list", kept);
                    removed += delta;
                } catch (Exception ignored) {
                }
            }
        }
        return removed;
    }

    private static JSONArray filterFreeArray(JSONArray arr) {
        JSONArray kept = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) {
                kept.put(arr.opt(i));
                continue;
            }
            if ("autonewir".equals(item.optString("code")) || item.optInt("memberLevel", 0) == 0) {
                kept.put(item);
            }
        }
        return kept;
    }
}
