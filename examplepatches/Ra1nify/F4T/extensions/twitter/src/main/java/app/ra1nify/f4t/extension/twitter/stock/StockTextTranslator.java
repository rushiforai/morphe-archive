package app.ra1nify.f4t.extension.twitter.stock;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Text translation providers running off the UI thread. */
final class StockTextTranslator {

    private static final String EDGE_AUTH_URL = "https://edge.microsoft.com/translate/auth";
    private static final String EDGE_TRANSLATE_BASE =
            "https://api-edge.cognitive.microsofttranslator.com/translate";
    private static final long EDGE_JWT_TTL_MS = 480000L;

    private static final String[] LINGVA_MIRRORS = {
            "https://lingva.ml",
            "https://lingva.lunar.icu",
            "https://translate.plausibility.cloud"
    };

    private static final Object TOKEN_LOCK = new Object();
    private static String cachedEdgeJwt = "";
    private static long cachedEdgeJwtAtMs;

    private StockTextTranslator() {
    }

    static BackendTypes.TranslationResult translate(String provider, String text,
                                                    String targetLang) {
        if (text == null || text.trim().isEmpty()) return null;
        if ("microsoft".equals(provider)) {
            return translateViaMicrosoft(text, targetLang);
        }
        if ("lingva".equals(provider)) {
            return translateViaLingva(text, targetLang);
        }
        return translateViaGoogle(text, targetLang);
    }

    private static BackendTypes.TranslationResult translateViaGoogle(String text,
                                                                     String targetLang) {
        try {
            String tl = normalizeGoogleTargetLang(targetLang);
            String urlStr = "https://translate.googleapis.com/translate_a/single"
                    + "?client=gtx&sl=auto&tl=" + URLEncoder.encode(tl, "UTF-8")
                    + "&dt=t&ie=UTF-8&oe=UTF-8&q=" + URLEncoder.encode(text, "UTF-8");
            byte[] bytes = StockHttpJsonEngine.fetchUnsignedBytes(urlStr);
            if (bytes == null) return null;
            JSONArray root = new JSONArray(new String(bytes, StandardCharsets.UTF_8));
            JSONArray segments = root.optJSONArray(0);
            if (segments == null || segments.length() == 0) return null;
            StringBuilder translated = new StringBuilder();
            for (int i = 0; i < segments.length(); i++) {
                JSONArray seg = segments.optJSONArray(i);
                if (seg != null) {
                    String piece = seg.optString(0, "");
                    if (!piece.isEmpty() && !"null".equals(piece)) translated.append(piece);
                }
            }
            String finalText = translated.toString().trim();
            if (finalText.isEmpty()) return null;
            String src = root.optString(2, "");
            return new BackendTypes.TranslationResult(
                    finalText, "null".equals(src) ? "" : src);
        } catch (Throwable t) {
            return null;
        }
    }

    private static BackendTypes.TranslationResult translateViaMicrosoft(String text,
                                                                        String targetLang) {
        try {
            String jwt = fetchEdgeJwt(false);
            if (jwt == null || jwt.isEmpty()) return null;
            String to = normalizeMicrosoftTargetLang(targetLang);
            String url = EDGE_TRANSLATE_BASE
                    + "?from=&to=" + URLEncoder.encode(to, "UTF-8")
                    + "&api-version=3.0&includeSentenceLength=false";
            JSONArray bodyArr = new JSONArray();
            JSONObject item = new JSONObject();
            item.put("Text", text);
            bodyArr.put(item);
            String payload = bodyArr.toString();

            StockHttpJsonEngine.UnsignedHttpResult res =
                    postMicrosoftTranslate(url, payload, jwt);
            if (res.code == 401 || res.code == 403) {
                jwt = fetchEdgeJwt(true);
                if (jwt == null || jwt.isEmpty()) return null;
                res = postMicrosoftTranslate(url, payload, jwt);
            }
            if (res.code < 200 || res.code >= 300 || res.body == null || res.body.isEmpty()) {
                return null;
            }
            JSONArray root = new JSONArray(res.body);
            if (root.length() == 0) return null;
            JSONObject first = root.optJSONObject(0);
            if (first == null) return null;
            JSONArray translations = first.optJSONArray("translations");
            if (translations == null || translations.length() == 0) return null;
            JSONObject tr = translations.optJSONObject(0);
            if (tr == null) return null;
            String finalText = tr.optString("text", "").trim();
            if (finalText.isEmpty()) return null;
            String src = "";
            JSONObject detected = first.optJSONObject("detectedLanguage");
            if (detected != null) {
                src = detected.optString("language", "");
            }
            return new BackendTypes.TranslationResult(finalText, "null".equals(src) ? "" : src);
        } catch (Throwable t) {
            return null;
        }
    }

    private static StockHttpJsonEngine.UnsignedHttpResult postMicrosoftTranslate(
            String url, String payload, String jwt) {
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("Authorization", "Bearer " + jwt);
        headers.put("Content-Type", "application/json; charset=utf-8");
        headers.put("Accept", "application/json");
        return StockHttpJsonEngine.executeUnsignedRequest(url, "POST", payload, headers);
    }

    private static String fetchEdgeJwt(boolean forceRefresh) {
        long now = System.currentTimeMillis();
        synchronized (TOKEN_LOCK) {
            if (!forceRefresh && !cachedEdgeJwt.isEmpty()
                    && (now - cachedEdgeJwtAtMs) < EDGE_JWT_TTL_MS) {
                return cachedEdgeJwt;
            }
        }
        StockHttpJsonEngine.UnsignedHttpResult res =
                StockHttpJsonEngine.executeUnsignedRequest(EDGE_AUTH_URL, "GET", null, null);
        if (res.code < 200 || res.code >= 300 || res.body == null) return null;
        String token = res.body.trim();
        if (token.isEmpty()) return null;
        synchronized (TOKEN_LOCK) {
            cachedEdgeJwt = token;
            cachedEdgeJwtAtMs = System.currentTimeMillis();
        }
        return token;
    }

    private static BackendTypes.TranslationResult translateViaLingva(String text,
                                                                     String targetLang) {
        String tl = normalizeLingvaTargetLang(targetLang);
        String encoded;
        try {
            encoded = URLEncoder.encode(text, "UTF-8")
                    .replace("+", "%20")
                    .replace("%2F", "%252F");
        } catch (Throwable t) {
            return null;
        }
        for (int i = 0; i < LINGVA_MIRRORS.length; i++) {
            try {
                String url = LINGVA_MIRRORS[i] + "/api/v1/auto/" + tl + "/" + encoded;
                StockHttpJsonEngine.UnsignedHttpResult res =
                        StockHttpJsonEngine.executeUnsignedRequest(url, "GET", null, null);
                if (res.code < 200 || res.code >= 300 || res.body == null || res.body.isEmpty()) {
                    continue;
                }
                JSONObject root = new JSONObject(res.body);
                String finalText = root.optString("translation", "").trim();
                if (finalText.isEmpty() || "null".equals(finalText)) continue;
                String src = "";
                JSONObject info = root.optJSONObject("info");
                if (info != null) {
                    src = info.optString("detectedSource", "");
                }
                return new BackendTypes.TranslationResult(
                        finalText, "null".equals(src) ? "" : src);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String normalizeGoogleTargetLang(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "en";
        String l = lang.trim().replace('_', '-');
        String lower = l.toLowerCase(Locale.ROOT);
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk")
                || lower.startsWith("zh-mo") || lower.contains("hant")) {
            return "zh-TW";
        }
        if (lower.startsWith("zh")) return "zh-CN";
        int dash = l.indexOf('-');
        return dash > 0 ? l.substring(0, dash) : l;
    }

    private static String normalizeMicrosoftTargetLang(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "en";
        String l = lang.trim().replace('_', '-');
        String lower = l.toLowerCase(Locale.ROOT);
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk")
                || lower.startsWith("zh-mo") || lower.contains("hant")) {
            return "zh-Hant";
        }
        if (lower.startsWith("zh")) return "zh-Hans";
        if ("iw".equals(lower)) return "he";
        if ("jw".equals(lower)) return "jv";
        if ("tl".equals(lower)) return "fil";
        if (lower.startsWith("pt-") || lower.startsWith("sr-") || "fr-ca".equals(lower)) {
            return l;
        }
        int dash = l.indexOf('-');
        return dash > 0 ? l.substring(0, dash) : l;
    }

    private static String normalizeLingvaTargetLang(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "en";
        String l = lang.trim().replace('_', '-');
        String lower = l.toLowerCase(Locale.ROOT);
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk")
                || lower.startsWith("zh-mo") || lower.contains("hant")) {
            return "zh_HANT";
        }
        if (lower.startsWith("zh")) return "zh";
        int dash = l.indexOf('-');
        return dash > 0 ? l.substring(0, dash) : l;
    }
}
