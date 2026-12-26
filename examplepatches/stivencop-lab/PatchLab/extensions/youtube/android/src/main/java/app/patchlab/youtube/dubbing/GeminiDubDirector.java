package app.patchlab.youtube.dubbing;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Uses Google Gemini API (BYOK) for two jobs:
 * 1. Voice Casting Director: analyzes video title, channel, description, and opening transcript
 *    to recommend the most natural Deepgram Aura-2 Spanish voice (prioritizing EN/ES code-switching
 *    voices for technical videos), ideal speaking speed, and original-audio ducking level.
 * 2. Literal Timed Translator: translates batches of timestamped sentence blocks faithfully into
 *    natural Spanish while preserving technical terms and fitting each video time slot.
 */
public final class GeminiDubDirector {
    public static final String DEFAULT_MODEL = "gemini-2.5-flash";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 25_000;

    public static final class VoiceCastResult {
        public final String voiceId;
        public final String displayName;
        public final String reason;
        public final float speed;
        public final float duckLevel;

        public VoiceCastResult(String voiceId, String displayName, String reason, float speed, float duckLevel) {
            this.voiceId = voiceId;
            this.displayName = displayName;
            this.reason = reason;
            this.speed = speed;
            this.duckLevel = duckLevel;
        }
    }

    private GeminiDubDirector() {}

    public static VoiceCastResult castVoice(
            String apiKey,
            String model,
            TranscriptExtractor.VideoTranscript transcript,
            String accentPref
    ) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Missing Gemini API key");
        }
        String catalog = DeepgramVoiceCatalog.buildCatalogForPrompt(accentPref);
        String title = DubbingSecurity.sanitizeForPrompt(transcript.title, 140);
        String author = DubbingSecurity.sanitizeForPrompt(transcript.author, 80);
        String desc = DubbingSecurity.sanitizeForPrompt(transcript.description, 320);
        String sample = DubbingSecurity.sanitizeForPrompt(transcript.buildOpeningSample(65_000L), 1100);

        String prompt = "Actúa como director de casting de doblaje profesional para YouTube.\n"
                + "Elige LA MEJOR voz de Deepgram Aura-2 en español para doblar este video y que suene natural.\n"
                + "Reglas:\n"
                + "- Si el contenido es técnico/programación/ciencia o mezcla muchos términos en inglés (LLM, API, Python, tokens, etc.), prioriza voces con codeSwitch=true.\n"
                + "- Ajusta energía, registro y género aproximado según el canal y tono del guión.\n"
                + "- Devuelve SOLO JSON válido con esta forma exacta:\n"
                + "{\"voice\":\"<modelId del catálogo>\",\"reason\":\"<explicación breve en español, max 140 chars>\",\"speed\":1.05,\"duckLevel\":0.12}\n"
                + "- speed debe estar entre 0.90 y 1.20. duckLevel entre 0.0 y 0.30.\n\n"
                + "Catálogo disponible:\n" + catalog + "\n"
                + "Datos del video:\n"
                + "Título: " + title + "\n"
                + "Canal: " + author + "\n"
                + "Descripción: " + desc + "\n"
                + "Muestra inicial del guión (" + transcript.sourceLang + "): " + sample;

        String raw = callGeminiJson(apiKey, model, prompt, 260, 0.2);
        JSONObject obj = new JSONObject(extractJsonObject(raw));
        String chosenId = obj.optString("voice", DeepgramVoiceCatalog.DEFAULT_VOICE_ID);
        DeepgramVoiceCatalog.VoiceProfile vp = DeepgramVoiceCatalog.resolveOrDefault(chosenId);
        String reason = obj.optString("reason", vp.style).trim();
        if (reason.length() > 160) reason = reason.substring(0, 160);
        float speed = clamp((float) obj.optDouble("speed", 1.05), 0.90f, 1.20f);
        float duck = clamp((float) obj.optDouble("duckLevel", 0.12), 0.0f, 0.30f);
        return new VoiceCastResult(vp.modelId, vp.displayName, reason, speed, duck);
    }

    /**
     * Translates a batch of timestamped caption segments literally and faithfully to Spanish.
     * Preserves index alignment strictly; skips entries that Gemini omits.
     */
    public static Map<Integer, String> translateBatch(
            String apiKey,
            String model,
            List<TranscriptExtractor.CaptionSegment> allSegments,
            int fromIndex,
            int toIndexExclusive,
            String sourceLang,
            boolean codeSwitchVoice
    ) throws Exception {
        Map<Integer, String> out = new HashMap<Integer, String>();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Missing Gemini API key");
        }
        int end = Math.min(allSegments.size(), toIndexExclusive);
        if (fromIndex >= end) return out;

        JSONArray inputArr = new JSONArray();
        for (int i = fromIndex; i < end; i++) {
            TranscriptExtractor.CaptionSegment seg = allSegments.get(i);
            long slotSec = Math.max(1L, Math.round(seg.durationMs() / 1000.0));
            int maxChars = (int) Math.max(22, Math.min(220, slotSec * 15));
            inputArr.put(new JSONObject()
                    .put("i", i)
                    .put("maxChars", maxChars)
                    .put("text", seg.text));
        }

        String termRule = codeSwitchVoice
                ? "Conserva acrónimos y términos técnicos universales en inglés (LLM, Python, C++, Java, API, tokens, framework, learning rate) cuando suenen más naturales para programadores."
                : "Usa español natural y claro, manteniendo nombres propios y acrónimos técnicos conocidos (LLM, Python, C++, API).";

        String prompt = "Traduce literalmente y con máxima fidelidad al español natural los siguientes segmentos de subtítulos ("
                + sourceLang + " -> es) para doblaje de voz sincronizado.\n"
                + "Reglas estrictas:\n"
                + "- Traduce TODO el contenido fielmente (NO resumas, NO omitas frases, NO añadas comentarios ni saludos).\n"
                + "- Intenta mantener cada traducción concisa cerca de maxChars para caber en el tiempo del video sin sonar acelerado.\n"
                + "- " + termRule + "\n"
                + "- Devuelve SOLO un arreglo JSON válido: [{\"i\":0,\"es\":\"...\"},...]\n\n"
                + "Segmentos:\n" + inputArr.toString();

        String raw = callGeminiJson(apiKey, model, prompt, 1800, 0.15);
        JSONArray arr = new JSONArray(extractJsonArray(raw));
        for (int k = 0; k < arr.length(); k++) {
            JSONObject item = arr.optJSONObject(k);
            if (item == null) continue;
            int idx = item.optInt("i", -1);
            String es = item.optString("es", "").trim();
            if (idx >= fromIndex && idx < end && !es.isEmpty()) {
                out.put(Integer.valueOf(idx), es);
            }
        }
        return out;
    }

    /**
     * Heuristic Voice Casting used when no Gemini API key is configured (Deepgram-only mode).
     * Picks the best natural Aura-2 Spanish voice honoring the user's accent preference and
     * prioritizing EN/ES code-switching voices for technical/programming/AI content.
     */
    public static VoiceCastResult heuristicCastVoice(
            TranscriptExtractor.VideoTranscript transcript,
            String accentPref
    ) {
        String corpus = ((transcript.title != null ? transcript.title : "") + " "
                + (transcript.author != null ? transcript.author : "") + " "
                + (transcript.description != null ? transcript.description : "") + " "
                + transcript.buildOpeningSample(65_000L)).toLowerCase(Locale.ROOT);

        int techScore = countMatches(corpus, new String[]{
                "llm", "code", "coding", "python", "java", "c++", "javascript", "typescript",
                "rust", "api", "ai", "gpu", "cpu", "neural", "model", "algorithm", "software",
                "linux", "android", "programming", "developer", "framework", "token", "tokens",
                "database", "docker", "react", "debug", "github", "open source", "machine learning",
                "deep learning", "trained", "compiler", "benchmark", "terminal", "server"
        });
        int hypeScore = countMatches(corpus, new String[]{
                "24 hours", "challenge", "insane", "crazy", "impossible", "experiment",
                "built", "survived", "versus", "hack", "epic", "amazing", "million", "win"
        });
        int calmScore = countMatches(corpus, new String[]{
                "documentary", "history", "lecture", "course", "explained", "calm",
                "philosophy", "economics", "finance", "meditation", "sleep", "analysis",
                "essay", "guide", "tutorial", "deep dive", "slow"
        });

        List<DeepgramVoiceCatalog.VoiceProfile> pool = DeepgramVoiceCatalog.filterByAccent(accentPref);
        String preferredId;
        String reason;
        if (techScore >= 2) {
            if (hypeScore >= 2) {
                preferredId = pickFromPool(pool, new String[]{
                        "aura-2-aquila-es", "aura-2-javier-es", "aura-2-diana-es", "aura-2-selena-es", "aura-2-carina-es"
                });
                reason = "Modo sin Gemini: técnico/dinámico EN/ES";
            } else {
                preferredId = pickFromPool(pool, new String[]{
                        "aura-2-javier-es", "aura-2-aquila-es", "aura-2-carina-es", "aura-2-selena-es", "aura-2-diana-es"
                });
                reason = "Modo sin Gemini: técnico EN/ES";
            }
        } else if (calmScore >= 2) {
            preferredId = pickFromPool(pool, new String[]{
                    "aura-2-sirio-es", "aura-2-alvaro-es", "aura-2-nestor-es", "aura-2-estrella-es"
            });
            reason = "Modo sin Gemini: tono calmado/explicativo";
        } else if (hypeScore >= 2) {
            preferredId = pickFromPool(pool, new String[]{
                    "aura-2-aquila-es", "aura-2-luciano-es", "aura-2-celeste-es", "aura-2-diana-es"
            });
            reason = "Modo sin Gemini: tono expresivo/dinámico";
        } else {
            preferredId = pickFromPool(pool, new String[]{
                    "aura-2-javier-es", "aura-2-aquila-es", "aura-2-carina-es", "aura-2-silvia-es"
            });
            reason = "Modo sin Gemini: voz natural equilibrada";
        }
        DeepgramVoiceCatalog.VoiceProfile vp = DeepgramVoiceCatalog.resolveOrDefault(preferredId);
        return new VoiceCastResult(vp.modelId, vp.displayName, reason, 1.04f, 0.12f);
    }

    /**
     * Free EN->ES (or src->ES) batch translation fallback using MyMemory official REST API
     * when no Gemini API key is configured or Gemini temporarily fails.
     */
    public static Map<Integer, String> translateBatchFree(
            List<TranscriptExtractor.CaptionSegment> allSegments,
            int fromIndex,
            int toIndexExclusive,
            String sourceLang
    ) {
        Map<Integer, String> out = new HashMap<Integer, String>();
        int end = Math.min(allSegments.size(), toIndexExclusive);
        String src = normalizeLangCode(sourceLang);
        if ("es".equals(src)) return out;

        for (int i = fromIndex; i < end; i++) {
            String srcText = allSegments.get(i).text;
            if (srcText == null || srcText.trim().isEmpty()) continue;
            if (srcText.length() > 450) srcText = srcText.substring(0, 450);
            String translated = callMyMemory(srcText, src, "es");
            if (translated != null && !translated.isEmpty()) {
                out.put(Integer.valueOf(i), translated);
            }
        }
        return out;
    }

    private static String callMyMemory(String text, String fromLang, String toLang) {
        String pair = fromLang + "|" + toLang;
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection conn = null;
            try {
                String url = "https://api.mymemory.translated.net/get?q="
                        + URLEncoder.encode(text, "UTF-8")
                        + "&langpair=" + URLEncoder.encode(pair, "UTF-8");
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6_000);
                conn.setReadTimeout(10_000);
                conn.setRequestProperty("Accept", "application/json");
                int code = conn.getResponseCode();
                if (code == 200) {
                    byte[] resp = readStream(conn.getInputStream(), 256 * 1024);
                    JSONObject root = new JSONObject(new String(resp, StandardCharsets.UTF_8));
                    int status = root.optInt("responseStatus", 200);
                    if (status != 200) return null;
                    JSONObject rd = root.optJSONObject("responseData");
                    if (rd == null) return null;
                    String tx = rd.optString("translatedText", "")
                            .replace('\u00a0', ' ')
                            .replace("&amp;", "&")
                            .replace("&#39;", "'")
                            .replace("&quot;", "\"")
                            .replace("&lt;", "<")
                            .replace("&gt;", ">")
                            .trim();
                    if (tx.isEmpty()) return null;
                    String up = tx.toUpperCase(Locale.ROOT);
                    if (up.contains("MYMEMORY WARNING") || up.contains("INVALID LANGUAGE PAIR")
                            || up.contains("QUERY LENGTH LIMIT")) {
                        return null;
                    }
                    return tx;
                }
                if (code == 429 && attempt == 0) {
                    Thread.sleep(450L);
                    continue;
                }
                return null;
            } catch (Throwable ignored) {
                if (attempt == 0) {
                    try { Thread.sleep(250L); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        return null;
    }

    private static String normalizeLangCode(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "en";
        String clean = lang.trim().toLowerCase(Locale.ROOT);
        int dash = clean.indexOf('-');
        if (dash > 0) clean = clean.substring(0, dash);
        int us = clean.indexOf('_');
        if (us > 0) clean = clean.substring(0, us);
        if (!clean.matches("[a-z]{2,3}")) return "en";
        return clean;
    }

    private static int countMatches(String corpus, String[] keywords) {
        int score = 0;
        for (String kw : keywords) {
            if (corpus.contains(kw)) score++;
        }
        return score;
    }

    private static String pickFromPool(List<DeepgramVoiceCatalog.VoiceProfile> pool, String[] preference) {
        for (String id : preference) {
            for (DeepgramVoiceCatalog.VoiceProfile vp : pool) {
                if (vp.modelId.equals(id)) return id;
            }
        }
        return pool.isEmpty() ? DeepgramVoiceCatalog.DEFAULT_VOICE_ID : pool.get(0).modelId;
    }

    private static String callGeminiJson(
            String apiKey, String model, String prompt, int maxTokens, double temp
    ) throws Exception {
        String effModel = (model == null || model.trim().isEmpty()) ? DEFAULT_MODEL : model.trim();
        if (!effModel.matches("[a-zA-Z0-9._\\-]{4,64}")) effModel = DEFAULT_MODEL;
        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + effModel + ":generateContent";

        JSONObject payload = new JSONObject()
                .put("contents", new JSONArray().put(
                        new JSONObject().put("parts", new JSONArray().put(
                                new JSONObject().put("text", prompt)))))
                .put("generationConfig", new JSONObject()
                        .put("temperature", temp)
                        .put("maxOutputTokens", maxTokens)
                        .put("responseMimeType", "application/json"));

        Exception lastErr = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setRequestProperty("x-goog-api-key", apiKey.trim());
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
                }
                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    byte[] respBytes = readStream(conn.getInputStream(), 2 * 1024 * 1024);
                    JSONObject root = new JSONObject(new String(respBytes, StandardCharsets.UTF_8));
                    JSONArray candidates = root.optJSONArray("candidates");
                    if (candidates == null || candidates.length() == 0) {
                        throw new IllegalStateException("Gemini returned empty candidates");
                    }
                    JSONObject content = candidates.getJSONObject(0).optJSONObject("content");
                    JSONArray parts = content != null ? content.optJSONArray("parts") : null;
                    if (parts == null || parts.length() == 0) {
                        throw new IllegalStateException("Gemini returned empty parts");
                    }
                    String text = parts.getJSONObject(0).optString("text", "").trim();
                    if (text.isEmpty()) throw new IllegalStateException("Gemini returned blank text");
                    return text;
                }
                if ((code == 429 || code >= 500) && attempt == 0) {
                    Thread.sleep(600L);
                    continue;
                }
                if (code == 401 || code == 403) {
                    throw new IllegalStateException("Gemini API key invalid (HTTP " + code + ")");
                }
                throw new IllegalStateException("Gemini HTTP " + code);
            } catch (Exception e) {
                lastErr = e;
                if (attempt == 0 && !(e.getMessage() != null && e.getMessage().contains("invalid"))) {
                    try { Thread.sleep(500L); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw ie;
                    }
                } else {
                    throw e;
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        throw lastErr != null ? lastErr : new IllegalStateException("Gemini failed");
    }

    private static String extractJsonObject(String raw) {
        int s = raw.indexOf('{');
        int e = raw.lastIndexOf('}');
        if (s >= 0 && e > s) return raw.substring(s, e + 1);
        return raw;
    }

    private static String extractJsonArray(String raw) {
        int s = raw.indexOf('[');
        int e = raw.lastIndexOf(']');
        if (s >= 0 && e > s) return raw.substring(s, e + 1);
        return raw;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static byte[] readStream(InputStream is, int maxBytes) throws Exception {
        if (is == null) return new byte[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int r;
        try (InputStream in = is) {
            while ((r = in.read(buf)) != -1) {
                total += r;
                if (total > maxBytes) throw new java.io.IOException("Response too large");
                out.write(buf, 0, r);
            }
        }
        return out.toByteArray();
    }
}