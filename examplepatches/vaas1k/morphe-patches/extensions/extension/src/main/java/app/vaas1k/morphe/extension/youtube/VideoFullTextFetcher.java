package app.vaas1k.morphe.extension.youtube;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fetches and caches full video titles and descriptions from YouTube when feed/card payloads
 * only deliver server-truncated strings.
 */
final class VideoFullTextFetcher {
    private static final int MAX_CACHE_ENTRIES = 512;
    private static final long VALID_TTL_MS = 10 * 60 * 1000L;
    private static final long FAILURE_TTL_MS = 60 * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 2500;
    private static final int READ_TIMEOUT_MS = 2500;
    private static final long BLOCKING_WAIT_MS = 2200L;
    private static final String WEB_CLIENT_VERSION = "2.20260401.00.00";
    private static final String NEXT_FIELDS_QUERY =
            "prettyPrint=false&fields=engagementPanels.engagementPanelSectionListRenderer("
                    + "panelIdentifier,content.structuredDescriptionContentRenderer.items("
                    + "videoDescriptionHeaderRenderer.title,"
                    + "expandableVideoDescriptionBodyRenderer.attributedDescriptionBodyText.content,"
                    + "expandableVideoDescriptionBodyRenderer.description.runs))";

    static final class VideoText {
        final String title;
        final String description;
        final long fetchedAtMs;
        final boolean failed;

        VideoText(String title, String description, long fetchedAtMs, boolean failed) {
            this.title = title;
            this.description = description;
            this.fetchedAtMs = fetchedAtMs;
            this.failed = failed;
        }
    }

    private static final Map<String, VideoText> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, VideoText>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, VideoText> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            }
    );

    private static final ConcurrentHashMap<String, CompletableFuture<VideoText>> IN_FLIGHT =
            new ConcurrentHashMap<>();

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, new ThreadFactory() {
        private final AtomicInteger counter = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "MorpheExpandText-" + counter.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    });

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile Method relayoutMethod;
    private static volatile boolean relayoutLookupAttempted;

    private VideoFullTextFetcher() {
    }

    static boolean isValidVideoId(String videoId) {
        if (videoId == null || videoId.length() != 11) {
            return false;
        }
        for (int i = 0; i < 11; i++) {
            char c = videoId.charAt(i);
            if (!((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_')) {
                return false;
            }
        }
        return true;
    }

    static void prefetch(String videoId) {
        try {
            if (isValidVideoId(videoId)) {
                getOrFetch(videoId, false);
            }
        } catch (Throwable ignored) {
        }
    }

    static VideoText getOrFetch(String videoId, boolean allowBlocking) {
        try {
            if (!isValidVideoId(videoId)) {
                return null;
            }

            long now = System.currentTimeMillis();
            VideoText cached = CACHE.get(videoId);
            if (cached != null) {
                long ttl = cached.failed ? FAILURE_TTL_MS : VALID_TTL_MS;
                if (now - cached.fetchedAtMs < ttl) {
                    return cached.failed ? null : cached;
                }
            }

            boolean isMainThread = Looper.myLooper() == Looper.getMainLooper();
            CompletableFuture<VideoText> future = IN_FLIGHT.computeIfAbsent(videoId, id -> {
                CompletableFuture<VideoText> created = CompletableFuture.supplyAsync(
                        () -> fetchSync(id), EXECUTOR);
                created.whenComplete((res, err) -> {
                    try {
                        IN_FLIGHT.remove(id);
                        if (res != null) {
                            CACHE.put(id, res);
                            if (!res.failed && (res.title != null || res.description != null)) {
                                triggerLithoRelayout();
                            }
                        } else {
                            CACHE.put(id, new VideoText(null, null, System.currentTimeMillis(), true));
                        }
                    } catch (Throwable ignored) {
                    }
                });
                return created;
            });

            if (!allowBlocking || isMainThread) {
                if (future.isDone()) {
                    VideoText res = future.getNow(null);
                    return (res != null && !res.failed) ? res : null;
                }
                return null;
            }

            VideoText res = future.get(BLOCKING_WAIT_MS, TimeUnit.MILLISECONDS);
            return (res != null && !res.failed) ? res : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void triggerLithoRelayout() {
        try {
            if (!relayoutLookupAttempted) {
                relayoutLookupAttempted = true;
                try {
                    Class<?> cls = Class.forName("app.morphe.extension.shared.patches.LithoRelayoutPatch");
                    relayoutMethod = cls.getMethod("relayoutOutdatedTexts");
                } catch (Throwable ignored) {
                }
            }
            Method method = relayoutMethod;
            if (method == null) {
                return;
            }
            MAIN_HANDLER.post(() -> {
                try {
                    method.invoke(null);
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static VideoText fetchSync(String videoId) {
        String title = null;
        String description = null;

        try {
            String[] parsed = fetchNextMetadata(videoId);
            if (parsed != null) {
                title = parsed[0];
                description = parsed[1];
            }
        } catch (Throwable ignored) {
        }

        if (title == null) {
            try {
                String oembedTitle = fetchOembedTitle(videoId);
                if (oembedTitle != null && !oembedTitle.isEmpty()) {
                    title = oembedTitle;
                }
            } catch (Throwable ignored) {
            }
        }

        boolean failed = (title == null && description == null);
        return new VideoText(title, description, System.currentTimeMillis(), failed);
    }

    private static String[] fetchNextMetadata(String videoId) {
        Locale locale = Locale.getDefault();
        String hl = (locale != null && !locale.getLanguage().isEmpty()) ? locale.getLanguage() : "en";
        String gl = (locale != null && !locale.getCountry().isEmpty()) ? locale.getCountry() : "US";

        byte[] payload;
        try {
            JSONObject client = new JSONObject();
            client.put("clientName", "WEB");
            client.put("clientVersion", WEB_CLIENT_VERSION);
            client.put("hl", hl);
            client.put("gl", gl);

            JSONObject context = new JSONObject();
            context.put("client", client);

            JSONObject body = new JSONObject();
            body.put("context", context);
            body.put("videoId", videoId);

            payload = body.toString().getBytes(StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }

        String[] endpoints = {
                "https://www.youtube.com/youtubei/v1/next?" + NEXT_FIELDS_QUERY,
                "https://youtubei.googleapis.com/youtubei/v1/next?" + NEXT_FIELDS_QUERY
        };

        for (String endpoint : endpoints) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(endpoint).openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setDoOutput(true);
                conn.setFixedLengthStreamingMode(payload.length);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("X-YouTube-Client-Name", "1");
                conn.setRequestProperty("X-YouTube-Client-Version", WEB_CLIENT_VERSION);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }

                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    continue;
                }
                String json = readStreamUtf8(conn.getInputStream());
                String[] result = parseStructuredDescription(new JSONObject(json));
                if (result[0] != null || result[1] != null) {
                    return result;
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        return null;
    }

    private static String[] parseStructuredDescription(JSONObject root) {
        String title = null;
        String description = null;
        JSONArray panels = root.optJSONArray("engagementPanels");
        if (panels == null) {
            return new String[]{null, null};
        }
        for (int i = 0; i < panels.length(); i++) {
            JSONObject entry = panels.optJSONObject(i);
            if (entry == null) {
                continue;
            }
            JSONObject panel = entry.optJSONObject("engagementPanelSectionListRenderer");
            if (panel == null) {
                continue;
            }
            if (!"engagement-panel-structured-description".equals(panel.optString("panelIdentifier"))) {
                continue;
            }
            JSONObject content = panel.optJSONObject("content");
            if (content == null) {
                continue;
            }
            JSONObject sd = content.optJSONObject("structuredDescriptionContentRenderer");
            if (sd == null) {
                continue;
            }
            JSONArray items = sd.optJSONArray("items");
            if (items == null) {
                continue;
            }
            for (int j = 0; j < items.length(); j++) {
                JSONObject item = items.optJSONObject(j);
                if (item == null) {
                    continue;
                }
                if (title == null) {
                    JSONObject hdr = item.optJSONObject("videoDescriptionHeaderRenderer");
                    if (hdr != null) {
                        title = extractFormattedText(hdr.optJSONObject("title"));
                    }
                }
                if (description == null) {
                    JSONObject body = item.optJSONObject("expandableVideoDescriptionBodyRenderer");
                    if (body != null) {
                        JSONObject attr = body.optJSONObject("attributedDescriptionBodyText");
                        if (attr != null) {
                            String c = attr.optString("content", "");
                            if (!c.isEmpty()) {
                                description = c;
                            }
                        }
                        if (description == null) {
                            description = extractFormattedText(body.optJSONObject("description"));
                        }
                    }
                }
            }
        }
        return new String[]{title, description};
    }

    private static String extractFormattedText(JSONObject formatted) {
        if (formatted == null) {
            return null;
        }
        JSONArray runs = formatted.optJSONArray("runs");
        if (runs != null && runs.length() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < runs.length(); i++) {
                JSONObject run = runs.optJSONObject(i);
                if (run != null) {
                    sb.append(run.optString("text", ""));
                }
            }
            String s = sb.toString();
            if (!s.isEmpty()) {
                return s;
            }
        }
        String simple = formatted.optString("simpleText", "");
        return simple.isEmpty() ? null : simple;
    }

    private static String fetchOembedTitle(String videoId) throws Exception {
        String watchUrl = URLEncoder.encode("https://www.youtube.com/watch?v=" + videoId, "UTF-8");
        HttpURLConnection conn = (HttpURLConnection) new URL(
                "https://www.youtube.com/oembed?url=" + watchUrl + "&format=json").openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }
            String json = readStreamUtf8(conn.getInputStream());
            JSONObject obj = new JSONObject(json);
            String t = obj.optString("title", "");
            return t.isEmpty() ? null : t;
        } finally {
            conn.disconnect();
        }
    }

    private static String readStreamUtf8(InputStream is) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        return out.toString("UTF-8");
    }
}
