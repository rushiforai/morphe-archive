package app.template.extension.extension;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Remembered search filters for Meesho.
 *
 * <p>Captured on device (v30.2, {@code ZA222LFHLJ}): every search listing call is a
 * {@code POST {host}/api/3.0/catalogs} whose JSON body is built by the app itself
 * (a {@code String.toRequestBody} body, never a Retrofit converter) and carries
 * {@code {"filter":{"type":"text_search",...,"selected_filters":[...],
 * "selectedFilterIds":[...],"isClearFilterClicked":bool,"query":"kurta",...},
 * "search_session_id":...,"cursor":...,"offset":N,"limit":20,...}}.
 * Each {@code selected_filters} entry is base64 of
 * {@code {"field":"labels.<labelId>","op":"in","value":"<valueId>"}}.
 * Applying filters in the sheet re-POSTs with the chosen payloads (a preview
 * POST fires on every toggle); tapping Clear in the sheet POSTs with
 * {@code isClearFilterClicked=true} and empty selections. Sort-sheet applies
 * POST the same body with {@code filter.sort_option} set.
 *
 * <p>Hooking {@code OkHttpClient.newCall} (see the patch) puts us at the one
 * point every such POST passes through, whichever code built the body. The
 * request object, its body and OkHttp's types are unrenamed; Okio is renamed,
 * so the body text is recovered by walking fields for the JSON byte array.
 */
final class MeeshoFilters {

    private MeeshoFilters() {}

    private static final String CATALOGS_PATH = "/3.0/catalogs";
    private static final String SORT_FILTER_PATH = "/catalogs/sort-filter";
    private static final String FILTERS_PATH = "/catalogs/filters";

    /** One selected filter value decoded from its base64 payload. */
    static final class Payload {
        final String raw;       // the base64 payload as sent in selected_filters
        final String labelId;   // e.g. "1"
        final String valueId;   // e.g. "306"

        Payload(String raw, String labelId, String valueId) {
            this.raw = raw;
            this.labelId = labelId;
            this.valueId = valueId;
        }
    }

    /**
     * OkHttpClient.newCall hook: returns the request to actually send — the
     * original, or a rebuilt one carrying remembered filters.
     */
    static Object onHttpRequest(Object request) {
        if (request == null) return null;
        try {
            Object url = invoke(request, "url");
            Object method = invoke(request, "method");
            String u = url != null ? String.valueOf(url) : "";
            if (!"POST".equals(method) || !isTargetUrl(u)) return request;

            Object body = invoke(request, "body");
            String json = readBodyText(body);
            if (json == null) return request;
            String transformed = transformBodyJson(json);
            if (transformed == null || transformed.equals(json)) return request;
            Object rebuilt = withBody(request, body, transformed);
            return rebuilt != null ? rebuilt : request;
        } catch (Throwable t) {
            SortByRatingsHelper.log("meesho filter memory failed: " + t);
            return request;
        }
    }

    static boolean isTargetUrl(String url) {
        return isCatalogsUrl(url) || isSortFilterUrl(url);
    }

    static boolean isCatalogsUrl(String url) {
        if (url == null) return false;
        return url.contains(CATALOGS_PATH)
            && !url.contains("sort-filter")
            && !url.contains("/filters");
    }

    static boolean isSortFilterUrl(String url) {
        if (url == null) return false;
        return url.contains(SORT_FILTER_PATH) || url.contains(FILTERS_PATH);
    }

    /**
     * Pure JSON transform (unit-testable): captures non-empty selections on
     * non-paginated catalog requests, honours {@code isClearFilterClicked},
     * and injects the remembered selection into empty catalog or sort-filter
     * requests. Returns the new body text, or null when unchanged.
     */
    static String transformBodyJson(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(json);
            JSONObject filter = root.optJSONObject("filter");
            boolean allowCapture;
            if (filter != null) {
                boolean isPagination = root.optInt("offset", 0) > 0
                    || (root.has("cursor") && !root.isNull("cursor")
                        && !root.optString("cursor", "").isEmpty());
                allowCapture = !isPagination;
            } else if (root.has("selected_filters") && root.has("query")) {
                // SortFilterRequestBody$TextSearch sent directly to /catalogs/sort-filter or /filters.
                filter = root;
                allowCapture = false;
            } else {
                return null;
            }
            String query = filter.optString("query", "");
            if (query.trim().isEmpty()) return null;
            String key = normalizeKey(query);
            String baseUrl = searchUrl(query);
            JSONArray selected = filter.optJSONArray("selected_filters");
            int selCount = selected != null ? selected.length() : 0;

            if (selCount > 0) {
                if (allowCapture) {
                    String raw = encodeRaw(selected);
                    if (raw != null) {
                        FilterMemory.put("meesho", key, raw);
                        FilterMemory.setActive("meesho", key, raw, baseUrl);
                    }
                }
                return null;
            }

            if (filter.optBoolean("isClearFilterClicked", false)) {
                FilterMemory.remove("meesho", key);
                FilterMemory.setActive("meesho", key, null, baseUrl);
                return null;
            }

            String saved = FilterMemory.get("meesho", key);
            if (saved == null || saved.isEmpty()) {
                FilterMemory.setActive("meesho", key, null, baseUrl);
                return null;
            }
            List<Payload> payloads = decodeRaw(saved);
            if (payloads.isEmpty()) {
                FilterMemory.setActive("meesho", key, null, baseUrl);
                return null;
            }
            JSONArray arr = new JSONArray();
            JSONArray ids = new JSONArray();
            for (Payload p : payloads) {
                arr.put(p.raw);
                try {
                    ids.put(Integer.parseInt(p.valueId));
                } catch (NumberFormatException ignored) {}
            }
            filter.put("selected_filters", arr);
            filter.put("selectedFilterIds", ids);
            FilterMemory.setActive("meesho", key, saved, baseUrl);
            SortByRatingsHelper.log("meesho auto-applied filter for " + key + ": " + saved);
            return root.toString();
        } catch (Throwable t) {
            SortByRatingsHelper.log("meesho filter transform failed: " + t);
            return null;
        }
    }

    static String normalizeKey(String query) {
        if (query == null) return "";
        return query.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    static String searchUrl(String query) {
        try {
            return "https://www.meesho.com/search?q="
                + URLEncoder.encode(query.trim(), "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return "https://www.meesho.com/search?q=" + query.trim();
        }
    }

    /** selected_filters payloads (base64 strings) joined, comma-safe. */
    static String encodeRaw(JSONArray selected) {
        if (selected == null || selected.length() == 0) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selected.length(); i++) {
            String p = selected.optString(i, "");
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(p);
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    static List<Payload> decodeRaw(String raw) {
        List<Payload> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String token : raw.split(",")) {
            String t = token.trim();
            if (t.isEmpty()) continue;
            Payload p = decodePayload(t);
            if (p != null) out.add(p);
        }
        return out;
    }

    /** Decodes one {@code {"field":"labels.N","op":"in","value":"V"}} payload. */
    static Payload decodePayload(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            byte[] decoded;
            try {
                decoded = java.util.Base64.getMimeDecoder().decode(raw);
            } catch (Throwable t) {
                decoded = android.util.Base64.decode(raw, android.util.Base64.DEFAULT);
            }
            JSONObject obj = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            String field = obj.optString("field", "");
            String prefix = "labels.";
            String labelId = field.startsWith(prefix) ? field.substring(prefix.length()) : field;
            String valueId = obj.optString("value", "");
            if (labelId.isEmpty() && valueId.isEmpty()) return null;
            return new Payload(raw, labelId, valueId);
        } catch (Throwable t) {
            return new Payload(raw, "", "");
        }
    }

    /**
     * Learns label/value display names from a sort-filter response
     * ({@code all_filters:[{label_id,label,values:[{label_value_id,display_name,payload}]}]}).
     */
    static void noteLabelsFromResponse(String json) {
        if (json == null || json.indexOf("\"all_filters\"") < 0) return;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray all = root.optJSONArray("all_filters");
            if (all == null) return;
            Map<String, String> labelNames = new LinkedHashMap<>();
            Map<String, String> valueNames = new LinkedHashMap<>();
            for (int i = 0; i < all.length(); i++) {
                JSONObject label = all.optJSONObject(i);
                if (label == null) continue;
                String labelId = label.optString("label_id", "");
                String labelName = label.optString("label", "");
                if (!labelId.isEmpty() && !labelName.isEmpty()) {
                    labelNames.put(labelId, labelName);
                }
                JSONArray values = label.optJSONArray("values");
                if (values == null) continue;
                for (int j = 0; j < values.length(); j++) {
                    JSONObject v = values.optJSONObject(j);
                    if (v == null) continue;
                    String vid = v.optString("label_value_id", "");
                    String name = v.optString("display_name", "");
                    if (!vid.isEmpty() && !name.isEmpty()) valueNames.put(vid, name);
                }
            }
            if (!labelNames.isEmpty() || !valueNames.isEmpty()) {
                FilterMemory.noteMeeshoLabels(labelNames, valueNames);
            }
        } catch (Throwable ignored) {}
    }

    // ------------------------------------------------------------------
    // Reflective OkHttp plumbing (Request/RequestBody/MediaType are
    // unrenamed; Okio's ByteString/Buffer are not, hence the field walk).
    // ------------------------------------------------------------------

    private static Object invoke(Object target, String name, Object... args) {
        try {
            Class<?>[] types = new Class<?>[args.length];
            for (int i = 0; i < args.length; i++) {
                types[i] = args[i] != null ? args[i].getClass() : Object.class;
            }
            Method m = findMethod(target.getClass(), name, types);
            if (m == null) return null;
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>[] types) {
        try {
            return cls.getMethod(name, types);
        } catch (NoSuchMethodException ignored) {
        }
        for (Method m : cls.getDeclaredMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != types.length) continue;
            boolean ok = true;
            for (int i = 0; i < types.length; i++) {
                Class<?> p = m.getParameterTypes()[i];
                if (!p.isAssignableFrom(types[i])) {
                    ok = false;
                    break;
                }
            }
            if (ok) return m;
        }
        return null;
    }

    /** The JSON text of a request body, recovered from its captured bytes. */
    static String readBodyText(Object body) {
        if (body == null) return null;
        return findJson(body, 0);
    }

    private static String findJson(Object obj, int depth) {
        if (obj == null || depth > 5) return null;
        Class<?> c = obj.getClass();
        if (c.isPrimitive() || c.isEnum() || c.getName().startsWith("java.lang.")) return null;
        if (obj instanceof byte[]) {
            String s = new String((byte[]) obj, StandardCharsets.UTF_8);
            return s.trim().startsWith("{") ? s : null;
        }
        if (obj instanceof String) {
            String s = (String) obj;
            return s.trim().startsWith("{") ? s : null;
        }
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                Object v;
                try {
                    f.setAccessible(true);
                    v = f.get(obj);
                } catch (Throwable ignored) {
                    continue;
                }
                if (v == null || f.getType().isPrimitive()) continue;
                if (v.getClass().isArray() && !(v instanceof byte[])) {
                    int len = Array.getLength(v);
                    for (int i = 0; i < Math.min(len, 64); i++) {
                        String s = findJson(Array.get(v, i), depth + 1);
                        if (s != null) return s;
                    }
                    continue;
                }
                String s = findJson(v, depth + 1);
                if (s != null) return s;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    /** Rebuilds {@code request} with a new body built from {@code json}. */
    private static Object withBody(Object request, Object oldBody, String json) {
        try {
            Object mediaType = invoke(oldBody, "contentType");
            Object newBody = createBody(json, mediaType);
            if (newBody == null) return null;
            Object builder = invoke(request, "newBuilder");
            if (builder == null) return null;
            if (invoke(builder, "post", newBody) == null) return null;
            return invoke(builder, "build");
        } catch (Throwable t) {
            SortByRatingsHelper.log("meesho request rebuild failed: " + t);
            return null;
        }
    }

    private static Object createBody(String json, Object mediaType) {
        // Preferred: RequestBody.Companion.create(String, MediaType).
        try {
            Class<?> rbCls = Class.forName("okhttp3.RequestBody");
            Object companion = null;
            for (Field f : rbCls.getDeclaredFields()) {
                if (f.getName().equals("Companion")) {
                    f.setAccessible(true);
                    companion = f.get(null);
                    break;
                }
            }
            Class<?> mtCls = mediaType != null ? mediaType.getClass() : null;
            if (companion != null && mtCls != null) {
                Method m = findMethod(companion.getClass(), "create",
                    new Class<?>[]{String.class, mtCls});
                if (m != null) {
                    m.setAccessible(true);
                    Object body = m.invoke(companion, json, mediaType);
                    if (body != null) return body;
                }
            }
            // Fallback: static RequestBody.create(byte[]) on the Companion.
            if (companion != null) {
                Method m = findMethod(companion.getClass(), "create",
                    new Class<?>[]{byte[].class});
                if (m != null) {
                    m.setAccessible(true);
                    Object body = m.invoke(companion, json.getBytes(StandardCharsets.UTF_8));
                    if (body != null) return body;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }
}
