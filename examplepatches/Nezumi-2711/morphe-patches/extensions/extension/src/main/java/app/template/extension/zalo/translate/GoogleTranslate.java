package app.template.extension.zalo.translate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;

/** Google's free translation endpoint (unofficial, no key), and which texts are worth sending to it. */
final class GoogleTranslate {
    private GoogleTranslate() { }

    static final int MAX_BATCH = 10;
    /** Characters per request; a longer text goes alone. */
    static final int MAX_BATCH_CHARS = 5000;
    private static final int MAX_RESPONSE_BYTES = 1 << 20;
    private static final String ENDPOINT = "https://translate.googleapis.com/translate_a/t?client=gtx&sl=auto&tl=";
    private static final Pattern LINK = Pattern.compile("(?i)\\b(?:https?://|www\\.)\\S+");

    /** Google refuses requests from this network for now. */
    static final class BlockedException extends IOException {
        BlockedException(int code) {
            super("HTTP " + code);
        }
    }

    static final class Result {
        final String text;
        /** Detected source language as Zalo names it. */
        final String source;

        Result(String text, String source) {
            this.text = text;
            this.source = source;
        }
    }

    /** False for a text that is only links, emoji, digits or punctuation, or has at most 2 letters. */
    static boolean worthTranslating(String text) {
        if (text == null) return false;
        String rest = LINK.matcher(text).replaceAll(" ");
        return rest.codePoints().filter(Character::isLetter).limit(3).count() > 2;
    }

    /** Consecutive index ranges {from, to} of {@code texts}, each one request. */
    static List<int[]> batches(List<String> texts) {
        List<int[]> batches = new ArrayList<>();
        int from = 0;
        int chars = 0;
        for (int index = 0; index < texts.size(); index++) {
            int length = texts.get(index).length();
            if (index > from && (index - from == MAX_BATCH || chars + length > MAX_BATCH_CHARS)) {
                batches.add(new int[] { from, index });
                from = index;
                chars = 0;
            }
            chars += length;
        }
        if (from < texts.size()) batches.add(new int[] { from, texts.size() });
        return batches;
    }

    /** Google's code of a language as Zalo names it. */
    static String toGoogle(String language) {
        return language.equals("zh-Hans") ? "zh-CN" : language.equals("zh-Hant") ? "zh-TW" : language;
    }

    static String fromGoogle(String language) {
        return language.equals("zh-CN") ? "zh-Hans" : language.equals("zh-TW") ? "zh-Hant" : language;
    }

    /** One result per text, in order. Off the main thread. */
    static List<Result> translate(List<String> texts, String target) throws IOException, JSONException {
        StringBuilder form = new StringBuilder();
        for (String text : texts) {
            if (form.length() > 0) form.append('&');
            form.append("q=").append(URLEncoder.encode(text, "UTF-8"));
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT + toGoogle(target)).openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setUseCaches(false);
            // A block may also be a redirect to a captcha page.
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);
            // Google answers Android's default "Dalvik/..." name with a captcha page.
            connection.setRequestProperty("User-Agent", "Translate/1.0");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
            connection.getOutputStream().write(form.toString().getBytes("UTF-8"));
            int code = connection.getResponseCode();
            if (code == 429 || code == HttpURLConnection.HTTP_FORBIDDEN || code / 100 == 3) throw new BlockedException(code);
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            JSONArray body;
            try (InputStream in = connection.getInputStream()) {
                body = new JSONArray(read(in));
            }
            if (body.length() != texts.size()) throw new IOException(body.length() + " results for " + texts.size());
            List<Result> results = new ArrayList<>();
            for (int index = 0; index < body.length(); index++) {
                JSONArray item = body.getJSONArray(index);
                results.add(new Result(item.getString(0), fromGoogle(item.getString(1))));
            }
            return results;
        } finally {
            connection.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) > 0) {
            out.write(buffer, 0, count);
            if (out.size() > MAX_RESPONSE_BYTES) throw new IOException("response too large");
        }
        return out.toString("UTF-8");
    }
}
