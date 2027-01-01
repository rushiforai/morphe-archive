package app.voidhack.extension.discord.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class TranslationClient {
    static final String AUTO = "auto";
    static final List<String> LANGUAGES = Collections.unmodifiableList(Arrays.asList(
            "ar", "bg", "cs", "da", "de", "el", "en", "es", "et", "fi", "fr", "hu", "id",
            "it", "ja", "ko", "lt", "lv", "nb", "nl", "pl", "pt", "ro", "ru", "sk", "sl",
            "sv", "tr", "uk", "vi", "zh-Hans", "zh-Hant"));
    private static final int MAX_RESPONSE_BYTES = 128 * 1024;

    enum Provider {
        DEEPL("DeepL"), GOOGLE("Google Cloud Translation"), LIBRE("LibreTranslate");

        final String name;

        Provider(String name) {
            this.name = name;
        }

        String languageCode(String tag, boolean source) {
            switch (this) {
                case DEEPL:
                    if (tag.equals("zh-Hans")) return source ? "ZH" : "ZH-HANS";
                    if (tag.equals("zh-Hant")) return source ? "ZH" : "ZH-HANT";
                    if (tag.equals("en") && !source) return "EN-US";
                    if (tag.equals("pt") && !source) return "PT-BR";
                    return tag.toUpperCase(Locale.ROOT);
                case GOOGLE:
                    if (tag.equals("zh-Hans")) return "zh-CN";
                    if (tag.equals("zh-Hant")) return "zh-TW";
                    return tag.equals("nb") ? "no" : tag;
                case LIBRE:
                    if (tag.equals("zh-Hans")) return "zh";
                    if (tag.equals("zh-Hant")) return "zt";
                    return tag;
            }
            throw new AssertionError(this);
        }
    }

    enum Problem {
        KEY_REQUIRED, SERVER_REQUIRED, BAD_SERVER, INVALID_CREDENTIALS, QUOTA, REQUEST_REJECTED,
        SERVER_ERROR, NETWORK, INVALID_RESPONSE, STORAGE, NO_TEXT
    }

    static final class Failure extends Exception {
        final Problem problem;

        Failure(Problem problem) {
            this.problem = problem;
        }
    }

    static final class Request {
        final Provider provider;
        final String source;
        final String target;
        final String key;
        final String server;
        final boolean deepLPro;

        Request(Provider provider, String source, String target, String key, String server, boolean deepLPro) {
            this.provider = provider;
            this.source = source;
            this.target = target;
            this.key = key;
            this.server = server;
            this.deepLPro = deepLPro;
        }

        void checkConfiguration() throws Failure {
            if (provider == Provider.LIBRE) {
                libreEndpoint(server);
            } else if (key.isEmpty()) {
                throw new Failure(Problem.KEY_REQUIRED);
            }
        }
    }

    static URI libreEndpoint(String value) throws Failure {
        if (value.isEmpty()) throw new Failure(Problem.SERVER_REQUIRED);
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
                throw new Failure(Problem.BAD_SERVER);
            }
            String base = value.replaceFirst("/+$", "");
            return new URI(uri.getRawPath().matches(".*/translate/*") ? base : base + "/translate");
        } catch (URISyntaxException exception) {
            throw new Failure(Problem.BAD_SERVER);
        }
    }

    static String translate(Request request, String text) throws Failure {
        request.checkConfiguration();
        if (text.trim().isEmpty()) throw new Failure(Problem.NO_TEXT);
        HttpURLConnection connection = null;
        try {
            URL url;
            switch (request.provider) {
                case DEEPL:
                    url = new URL(request.deepLPro
                            ? "https://api.deepl.com/v2/translate" : "https://api-free.deepl.com/v2/translate");
                    break;
                case GOOGLE:
                    url = new URL("https://translation.googleapis.com/language/translate/v2");
                    break;
                case LIBRE:
                    url = libreEndpoint(request.server).toURL();
                    break;
                default:
                    throw new AssertionError(request.provider);
            }
            byte[] body = payload(request, text).toString().getBytes(StandardCharsets.UTF_8);
            connection = (HttpURLConnection) url.openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(20_000);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            if (request.provider == Provider.DEEPL) {
                connection.setRequestProperty("Authorization", "DeepL-Auth-Key " + request.key);
            } else if (request.provider == Provider.GOOGLE) {
                connection.setRequestProperty("X-Goog-Api-Key", request.key);
            }
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new Failure(httpProblem(status));
            try (InputStream input = connection.getInputStream()) {
                return parse(request.provider, readResponse(input));
            }
        } catch (IOException exception) {
            throw new Failure(Problem.NETWORK);
        } catch (JSONException exception) {
            throw new Failure(Problem.INVALID_RESPONSE);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static JSONObject payload(Request request, String text) throws JSONException {
        Provider provider = request.provider;
        String source = AUTO.equals(request.source) ? AUTO : provider.languageCode(request.source, true);
        String target = provider.languageCode(request.target, false);
        JSONObject body = new JSONObject();
        switch (provider) {
            case DEEPL:
                body.put("text", new JSONArray().put(text)).put("target_lang", target);
                if (!AUTO.equals(source)) body.put("source_lang", source);
                break;
            case GOOGLE:
                body.put("q", text).put("target", target).put("format", "text");
                if (!AUTO.equals(source)) body.put("source", source);
                break;
            case LIBRE:
                body.put("q", text).put("source", source).put("target", target).put("format", "text");
                if (!request.key.isEmpty()) body.put("api_key", request.key);
                break;
        }
        return body;
    }

    static String parse(Provider provider, String response) throws JSONException, Failure {
        JSONObject json = new JSONObject(response);
        String result;
        switch (provider) {
            case DEEPL:
                result = json.getJSONArray("translations").getJSONObject(0).getString("text");
                break;
            case GOOGLE:
                result = json.getJSONObject("data").getJSONArray("translations").getJSONObject(0)
                        .getString("translatedText");
                break;
            case LIBRE:
                result = json.getString("translatedText");
                break;
            default:
                throw new AssertionError(provider);
        }
        if (result.trim().isEmpty()) throw new Failure(Problem.INVALID_RESPONSE);
        return result;
    }

    private static String readResponse(InputStream input) throws IOException, Failure {
        ByteArrayOutputStream response = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (response.size() + count > MAX_RESPONSE_BYTES) throw new Failure(Problem.INVALID_RESPONSE);
            response.write(buffer, 0, count);
        }
        return new String(response.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Problem httpProblem(int status) {
        if (status == 401 || status == 403) return Problem.INVALID_CREDENTIALS;
        if (status == 429 || status == 456) return Problem.QUOTA;
        if (status >= 500) return Problem.SERVER_ERROR;
        return Problem.REQUEST_REJECTED;
    }

    private TranslationClient() {}
}
