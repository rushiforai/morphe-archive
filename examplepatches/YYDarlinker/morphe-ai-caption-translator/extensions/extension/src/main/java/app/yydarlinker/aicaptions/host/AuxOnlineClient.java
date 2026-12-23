package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionTranslationText;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import okhttp3.CookieJar;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

/** One worker owns the provider state. No host request headers or persistent storage. */
final class AuxOnlineClient {
    record Task(String unitId, String sourceLanguage, String targetLanguage, String inputText) {}
    record Response(int status, String body, int retrySeconds) {}
    interface Transport {
        Response send(String url, String body, int timeout, Call call) throws Exception;
    }

    record Event(String stage, String reason, int status, long ms) {}

    // Lazy: initialize TLS on the auxiliary worker only. Never consult the host CookieHandler.
    private static final class Http {
        static final OkHttpClient CLIENT = new OkHttpClient.Builder()
                .cookieJar(CookieJar.NO_COOKIES)
                .followRedirects(false).followSslRedirects(false)
                .retryOnConnectionFailure(false).build();
    }

    static final class Call {
        private final Consumer<Event> events;
        private volatile boolean cancelled;
        private volatile okhttp3.Call active;

        Call() { this(event -> {}); }
        Call(Consumer<Event> events) { this.events = events; }

        void cancel() {
            cancelled = true;
            var request = active;
            if (request != null) request.cancel();
        }

        boolean stopped() { return cancelled || Thread.currentThread().isInterrupted(); }
    }

    // Delta seconds only. Invalid values use normal backoff, huge values saturate at five minutes.
    private static final int MAX_RETRY_SECONDS = 300;

    static int retrySeconds(String value) {
        int seconds = 0;
        for (int i = 0; i < value.length(); i++) {
            char digit = value.charAt(i);
            if (digit < '0' || digit > '9') return 0;
            seconds = Math.min(MAX_RETRY_SECONDS, seconds * 10 + digit - '0');
        }
        return seconds;
    }

    private static final class Provider {
        long until;
        int failures;

        void fail(long now, int status, int retrySeconds) {
            long base = status == 429 || status == 403 || status / 100 == 3 ? 60000 : 5000;
            long delay = Math.min(MAX_RETRY_SECONDS * 1000L, base << Math.min(6, failures++));
            until = now + Math.max(delay, Math.min(MAX_RETRY_SECONDS, retrySeconds) * 1000L);
        }
    }

    private final Provider google = new Provider(), edge = new Provider();
    private final LongSupplier clock;
    private final Transport transport;

    AuxOnlineClient() {
        this(() -> System.nanoTime() / 1000000, AuxOnlineClient::send);
    }

    AuxOnlineClient(LongSupplier clock, Transport transport) {
        this.clock = clock;
        this.transport = transport;
    }

    static String code(String tag, boolean microsoft) {
        Locale locale = Locale.forLanguageTag(tag.replace('_', '-'));
        String language = locale.getLanguage();
        String region = locale.getCountry();
        String script = locale.getScript();
        return switch (language) {
            case "zh" -> {
                boolean traditional = "Hant".equals(script) || script.isEmpty()
                        && ("TW".equals(region) || "HK".equals(region) || "MO".equals(region));
                yield microsoft ? (traditional ? "zh-Hant" : "zh-Hans")
                        : (traditional ? "zh-TW" : "zh-CN");
            }
            case "pt" -> microsoft && "PT".equals(region) ? "pt-PT" : "pt";
            case "he", "iw" -> microsoft ? "he" : "iw";
            case "in" -> "id";
            case "no", "nb" -> microsoft ? "nb" : "no";
            case "sr" -> microsoft ? ("Latn".equals(script) ? "sr-Latn" : "sr-Cyrl") : "sr";
            default -> language;
        };
    }

    String translate(Task task, Call call) {
        if (task.inputText().isBlank() || task.inputText().length() > 2000) {
            call.events.accept(new Event("input", "invalid_length", 0, 0));
            return "";
        }
        long now = clock.getAsLong();
        String result = attempt(task, call, google, now + 1600);
        return result.isEmpty() ? attempt(task, call, edge, now + 4000) : result;
    }

    private String attempt(Task task, Call call, Provider provider, long deadline) {
        long now = clock.getAsLong();
        boolean ms = provider == edge;
        String stage = ms ? "edge" : "google";
        if (call.stopped() || now >= deadline) return "";
        if (now < provider.until) {
            call.events.accept(new Event(stage, "cooldown", 0, provider.until - now));
            return "";
        }
        String from = code(task.sourceLanguage(), ms), to = code(task.targetLanguage(), ms);
        if (from.isEmpty() || to.isEmpty() || from.equals(to)) {
            call.events.accept(new Event(stage, "language", 0, 0));
            return "";
        }
        Response response = null;
        try {
            String url, body = null;
            if (ms) {
                url = "https://edge.microsoft.com/translate/translatetext?from=" + from
                        + "&to=" + to + "&isEnterpriseClient=false";
                // This endpoint consumes HTML. Escape only the wire representation.
                String escaped = task.inputText().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                body = new JSONArray().put(escaped).toString();
            } else {
                url = "https://translate.googleapis.com/translate_a/single?client=gtx&dt=t"
                        + "&sl=" + from + "&tl=" + to + "&q=" + URLEncoder.encode(task.inputText(), "UTF-8");
            }
            int remaining = (int) (deadline - clock.getAsLong());
            if (call.stopped() || remaining <= 0) return "";
            response = transport.send(url, body, remaining, call);
            if (response.status != 200) throw new IOException();
            JSONArray data = new JSONArray(response.body);
            StringBuilder text = new StringBuilder();
            if (ms) {
                var translations = data.getJSONObject(0).getJSONArray("translations");
                if (data.length() != 1 || translations.length() != 1) throw new IOException();
                var translation = translations.getJSONObject(0);
                if (!to.equalsIgnoreCase(translation.getString("to"))) throw new IOException();
                append(text, translation.get("text"));
            } else {
                var segments = data.getJSONArray(0);
                for (int i = 0; i < segments.length(); i++) append(text, segments.getJSONArray(i).get(0));
            }
            String result = CaptionTranslationText.normalize(task.inputText(), text.toString(),
                    CaptionTranslationText.Origin.AUX_ONLINE).strip();
            if (result.isEmpty() || clock.getAsLong() >= deadline) throw new IOException();
            provider.failures = 0;
            if (call.stopped()) return "";
            call.events.accept(new Event(stage, "ok", 200, clock.getAsLong() - now));
            return result;
        } catch (Exception | LinkageError unavailable) {
            if (!call.stopped()) {
                long end = clock.getAsLong();
                int status = response == null ? 0 : response.status;
                String reason = unavailable instanceof InterruptedIOException || end >= deadline ? "timeout"
                        : status == 200 ? "parse" : status != 0 ? "http"
                        : unavailable instanceof LinkageError ? "linkage" : "io";
                provider.fail(end, status, response == null ? 0 : response.retrySeconds);
                call.events.accept(new Event(stage, reason, status, end - now));
            }
            return "";
        }
    }

    private static void append(StringBuilder text, Object value) throws IOException {
        if (!(value instanceof String part)) throw new IOException();
        text.append(part);
    }

    static Response send(String url, String body, int timeout, Call call) throws IOException {
        var builder = new Request.Builder().url(url).header("Accept", "application/json")
                .header("User-Agent", "Mozilla/5.0");
        if (body != null) builder.post(RequestBody.create(body, MediaType.get("application/json; charset=UTF-8")));
        var request = Http.CLIENT.newCall(builder.build());
        request.timeout().timeout(timeout, MILLISECONDS);
        call.active = request;
        try {
            if (call.stopped()) throw new IOException();
            try (var response = request.execute()) {
                if (response.code() != 200) {
                    int retry = retrySeconds(response.header("Retry-After", "0"));
                    return new Response(response.code(), "", retry);
                }
                var input = response.body().byteStream();
                var bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = input.read(buffer)) != -1;) {
                    if (call.stopped() || bytes.size() + n > 65536) throw new IOException();
                    bytes.write(buffer, 0, n);
                }
                return new Response(200, bytes.toString(UTF_8.name()), 0);
            }
        } finally {
            call.active = null;
        }
    }
}
