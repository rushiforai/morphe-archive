package app.aapam.extension.cred;

import android.util.Log;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * Strips CRED Protect nudge templates and card-nudge payloads from Portal JSON responses
 * (both live HTTP responses and Portal cache reads) before Flutter parses them.
 */
public final class CredProtectFilterHelper {
    private static final String TAG = "CRED_CP_FILTER";
    private static final String KEY_CP_NUDGE_DATA = "cp_nudge_data";
    private static final String TEMPLATE_CARD_CP_NUDGE = "cred_protect_nudge_item";
    private static final String TEMPLATE_BANK_CP_NUDGE = "bank_cred_protect_nudge";

    private CredProtectFilterHelper() {
    }

    public static String filterJson(String body) {
        if (body == null || body.isEmpty()) {
            return body;
        }
        if (!containsCpNudgeMarker(body)) {
            return body;
        }
        try {
            Object root = new JSONTokener(body).nextValue();
            boolean[] modified = new boolean[]{false};
            pruneValue(root, modified);
            if (!modified[0]) {
                return body;
            }
            String filtered = root.toString();
            Log.d(TAG, "Pruned CRED Protect nudge payload from JSON response (len " + body.length() + " -> " + filtered.length() + ")");
            return filtered;
        } catch (Throwable ignored) {
            return body;
        }
    }

    public static byte[] filterBytes(byte[] raw) {
        if (raw == null || raw.length < 16) {
            return raw;
        }
        try {
            boolean gzipped = (raw[0] & 0xff) == 0x1f && (raw[1] & 0xff) == 0x8b;
            byte[] plainBytes = gzipped ? gunzip(raw) : raw;
            if (!looksLikeJson(plainBytes)) {
                return raw;
            }
            String json = new String(plainBytes, StandardCharsets.UTF_8);
            String filtered = filterJson(json);
            if (filtered.equals(json)) {
                return raw;
            }
            byte[] outPlain = filtered.getBytes(StandardCharsets.UTF_8);
            return gzipped ? gzip(outPlain) : outPlain;
        } catch (Throwable ignored) {
            return raw;
        }
    }

    private static boolean containsCpNudgeMarker(String body) {
        if (body.contains(TEMPLATE_CARD_CP_NUDGE)
                || body.contains(TEMPLATE_BANK_CP_NUDGE)
                || body.contains(KEY_CP_NUDGE_DATA)
                || body.contains("target=cred_protect")
                || body.contains("cp_inactive")
                || body.contains("enable_cp")) {
            return true;
        }
        String lower = body.toLowerCase();
        return lower.contains("cred protect")
                || lower.contains("cred_protect")
                || lower.contains("hidden charges");
    }

    private static boolean looksLikeJson(byte[] data) {
        for (int i = 0; i < data.length && i < 64; i++) {
            byte b = data[i];
            if (b == ' ' || b == '\t' || b == '\r' || b == '\n') {
                continue;
            }
            return b == '{' || b == '[';
        }
        return false;
    }

    private static void pruneValue(Object value, boolean[] modified) {
        if (value instanceof JSONObject) {
            pruneObject((JSONObject) value, modified);
        } else if (value instanceof JSONArray) {
            pruneArray((JSONArray) value, modified);
        }
    }

    private static void pruneArray(JSONArray arr, boolean[] modified) {
        for (int i = arr.length() - 1; i >= 0; i--) {
            Object elem = arr.opt(i);
            if (elem instanceof JSONObject) {
                JSONObject obj = (JSONObject) elem;
                if (isCpNudgeObject(obj)) {
                    arr.remove(i);
                    modified[0] = true;
                } else {
                    pruneObject(obj, modified);
                }
            } else if (elem instanceof JSONArray) {
                pruneArray((JSONArray) elem, modified);
            }
        }
    }

    private static void pruneObject(JSONObject obj, boolean[] modified) {
        if (obj.has(KEY_CP_NUDGE_DATA)) {
            obj.remove(KEY_CP_NUDGE_DATA);
            modified[0] = true;
        }

        List<String> keysToRemove = null;
        Iterator<String> it = obj.keys();
        while (it.hasNext()) {
            String key = it.next();
            Object child = obj.opt(key);
            if (child instanceof JSONObject) {
                JSONObject childObj = (JSONObject) child;
                if (isCpNudgeObject(childObj)) {
                    if (keysToRemove == null) {
                        keysToRemove = new ArrayList<>();
                    }
                    keysToRemove.add(key);
                } else {
                    pruneObject(childObj, modified);
                }
            } else if (child instanceof JSONArray) {
                pruneArray((JSONArray) child, modified);
            }
        }

        if (keysToRemove != null) {
            for (String k : keysToRemove) {
                obj.remove(k);
                modified[0] = true;
            }
        }
    }

    private static boolean isCpNudgeObject(JSONObject obj) {
        Iterator<String> it = obj.keys();
        while (it.hasNext()) {
            String key = it.next();
            Object val = obj.opt(key);
            if (val instanceof String) {
                String s = (String) val;
                if (TEMPLATE_CARD_CP_NUDGE.equalsIgnoreCase(s)
                        || TEMPLATE_BANK_CP_NUDGE.equalsIgnoreCase(s)) {
                    return true;
                }
            }
        }

        JSONObject analytics = obj.optJSONObject("analytics");
        if (analytics != null && "enable_cp".equalsIgnoreCase(analytics.optString("template_variant"))) {
            return true;
        }

        JSONObject metadata = obj.optJSONObject("metadata");
        if (metadata != null) {
            String entityName = metadata.optString("entity_name", "").toLowerCase();
            if (entityName.contains("cp_inactive")) {
                return true;
            }
        }

        JSONObject tp = obj.optJSONObject("template_properties");
        JSONObject body = tp != null ? tp.optJSONObject("body") : null;
        if (body != null) {
            if (hasCredProtectDeeplink(body.optJSONObject("cta_1"))
                    || hasCredProtectDeeplink(body.optJSONObject("cta"))) {
                return true;
            }
            String templateName = obj.optString("template_name", "");
            String templateType = body.optString("template_type", "");
            if ("cm_bigger_nudge_card".equalsIgnoreCase(templateName)
                    || "cm_bigger_nudge_card".equalsIgnoreCase(templateType)
                    || templateName.toLowerCase().contains("nudge")
                    || templateType.toLowerCase().contains("nudge")) {
                String text1 = body.optString("text_1", "").trim().toLowerCase();
                if (text1.equals("cred protect") || text1.equals("activate cred protect")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasCredProtectDeeplink(JSONObject cta) {
        if (cta == null) {
            return false;
        }
        JSONObject deeplink = cta.optJSONObject("deeplink");
        if (deeplink != null) {
            String url = deeplink.optString("url", "");
            if (url.contains("target=cred_protect")) {
                return true;
            }
        }
        JSONObject action = cta.optJSONObject("action");
        if (action != null) {
            String id = action.optString("id", "");
            if (id.contains("target=cred_protect")) {
                return true;
            }
        }
        return false;
    }

    private static byte[] gunzip(byte[] compressed) throws Exception {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = gis.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static byte[] gzip(byte[] plain) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(out)) {
            gos.write(plain);
        }
        return out.toByteArray();
    }
}
