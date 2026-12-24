package fr.josselinonduty.snapchat.tools;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BC22 translate outgoing drafts: masks URLs and @handles before any external request, restores them
 * strictly (rejecting a translation that drops a token), and requires explicit consent before the
 * external MyMemory endpoint is called. Nothing here sends or modifies a draft unless the UI's
 * Replace button is pressed.
 */
public final class DraftTranslator {
    private DraftTranslator() {}

    public static final String[] LANGS = {"es", "fr", "de", "pt", "it", "en"};
    public static final String[] LANG_LABELS = {"Spanish", "French", "German", "Portuguese", "Italian", "English"};
    private static final Pattern TOKEN = Pattern.compile("https?://[^\\s]+|@[A-Za-z0-9._]+");

    public static final class Masked {
        public String masked = "";
        public final List<String> tokens = new ArrayList<>();
    }

    public static Masked mask(String input) {
        Masked out = new Masked();
        String src = input == null ? "" : input;
        Matcher m = TOKEN.matcher(src);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (m.find()) {
            sb.append(src, last, m.start());
            int idx = out.tokens.size();
            out.tokens.add(m.group());
            sb.append("[[").append(idx).append("]]");
            last = m.end();
        }
        sb.append(src, last, src.length());
        out.masked = sb.toString();
        return out;
    }

    /** Returns translated text with original URLs/handles restored, or null if any token was lost. */
    public static String restoreTokens(String translated, List<String> tokens) {
        if (translated == null || tokens == null) return null;
        String out = translated;
        for (int i = 0; i < tokens.size(); i++) {
            String token = "[[" + i + "]]";
            if (!out.contains(token)) return null;
            out = out.replace(token, tokens.get(i));
        }
        return out;
    }

    public static boolean canTranslate(boolean consented) {
        return consented;
    }

    public static String normalizeLang(String code) {
        if (code != null) {
            for (String l : LANGS) if (l.equals(code)) return l;
        }
        return "es";
    }

    public static String labelFor(String code) {
        String c = normalizeLang(code);
        for (int i = 0; i < LANGS.length; i++) if (LANGS[i].equals(c)) return LANG_LABELS[i];
        return "Spanish";
    }

    /** External request; only called after explicit consent. Returns null on any failure. */
    public static String translateRemote(String maskedText, String sourceLang, String targetLang) {
        HttpURLConnection conn = null;
        try {
            String q = URLEncoder.encode(maskedText == null ? "" : maskedText, "UTF-8");
            String pair = URLEncoder.encode(normalizeLang(sourceLang) + "|" + normalizeLang(targetLang), "UTF-8");
            URL url = new URL("https://api.mymemory.translated.net/get?q=" + q + "&langpair=" + pair);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "ChapChap/3.36");
            int code = conn.getResponseCode();
            InputStream in = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (in == null) return null;
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            String body = bos.toString("UTF-8");
            JSONObject root = new JSONObject(body);
            String status = root.optString("responseStatus", "200");
            if (!"200".equals(status)) return null;
            JSONObject data = root.optJSONObject("responseData");
            if (data == null) return null;
            String translated = data.optString("translatedText", "");
            if (translated == null || translated.trim().isEmpty()) return null;
            return translated.trim();
        } catch (Throwable ignored) {
            return null;
        } finally {
            try { if (conn != null) conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            Masked m = mask("Hi @alice check https://example.com/x and @bob");
            boolean maskOk = m.tokens.size() == 3
                    && "Hi [[0]] check [[1]] and [[2]]".equals(m.masked)
                    && !m.masked.contains("@alice") && !m.masked.contains("https://");
            sb.append((maskOk ? "PASS " : "FAIL ") + "translate_masks_handles_and_urls\n");
            if (maskOk) pass++; else fail++;

            String restored = restoreTokens("Hola [[0]] mira [[1]] y [[2]]", m.tokens);
            boolean restoreOk = "Hola @alice mira https://example.com/x y @bob".equals(restored);
            sb.append((restoreOk ? "PASS " : "FAIL ") + "translate_restores_handles_and_urls\n");
            if (restoreOk) pass++; else fail++;

            boolean lossyRejected = restoreTokens("Hola [[0]]", m.tokens) == null
                    && restoreTokens("", m.tokens) == null;
            sb.append((lossyRejected ? "PASS " : "FAIL ") + "translate_rejects_dropped_handle_or_url\n");
            if (lossyRejected) pass++; else fail++;

            boolean gate = !canTranslate(false) && canTranslate(true)
                    && "es".equals(normalizeLang("xx")) && "fr".equals(normalizeLang("fr"))
                    && "French".equals(labelFor("fr")) && LANGS.length == LANG_LABELS.length;
            sb.append((gate ? "PASS " : "FAIL ") + "translate_consent_lang_validation\n");
            if (gate) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL translate_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
