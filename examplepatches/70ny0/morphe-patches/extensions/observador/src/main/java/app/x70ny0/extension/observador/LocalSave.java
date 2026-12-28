package app.x70ny0.extension.observador;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONObject;

/**
 * Keeps saved articles on the device. The save backend is answered locally: the saved list is
 * served from stored article responses and save, unsave and status requests update that local
 * set. Article guards and the offline article cache then work without an account.
 */
@SuppressWarnings("unused")
public final class LocalSave {
    private static final String PREFS = "observador_local_save";
    private static final String KEY_IDS = "saved_ids";
    private static final String LEGACY_PREFIX = "article_";
    private static final String DIR = "observador_saved";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final Set<String> saved = new LinkedHashSet<>();
    private static final java.util.Map<String, String> articles = new java.util.HashMap<>();
    private static SharedPreferences prefs;
    private static File dir;
    private static String lastArticleId;

    private LocalSave() {}

    private static void writeArticle(String id, String body) {
        if (dir == null || id == null || body == null) return;
        try {
            if (!dir.exists() && !dir.mkdirs()) return;
            File file = new File(dir, id + ".json");
            File tmp = new File(dir, id + ".json.tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(file)) {
                tmp.delete();
            }
        } catch (Throwable t) {
            Log.e("x70ny0", "save article failed", t);
        }
    }

    private static String readArticle(String id) {
        String cached = articles.get(id);
        if (cached != null) return cached;
        if (dir == null || id == null) return null;
        try {
            File file = new File(dir, id + ".json");
            if (!file.isFile()) return null;
            String body = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            articles.put(id, body);
            return body;
        } catch (Throwable t) {
            return null;
        }
    }

    public static synchronized void init(Context context) {
        try {
            prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            dir = new File(context.getFilesDir(), DIR);
            saved.clear();
            articles.clear();
            lastArticleId = null;
            String ids = prefs.getString(KEY_IDS, "");
            if (ids != null && !ids.isEmpty()) {
                Collections.addAll(saved, ids.split(","));
            }
            // Move articles saved by the earlier preferences-backed build into files.
            for (String id : saved) {
                String legacy = prefs.getString(LEGACY_PREFIX + id, null);
                if (legacy != null) {
                    writeArticle(id, legacy);
                    prefs.edit().remove(LEGACY_PREFIX + id).apply();
                }
            }
        } catch (Throwable t) {
            Log.e("x70ny0", "save init failed", t);
        }
    }

    public static synchronized void rememberArticle(String id, String body) {
        if (id == null || id.isEmpty() || body == null) return;
        lastArticleId = id;
        articles.put(id, body);
        if (saved.contains(id)) writeArticle(id, body);
    }

    private static String idsCsv() {
        return String.join(",", saved);
    }

    private static String savedListJson() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String id : saved) {
            String article = readArticle(id);
            if (article == null) continue;
            if (!first) sb.append(',');
            first = false;
            sb.append(article);
        }
        sb.append(']');
        return sb.toString();
    }

    private static Response json(Request request, String body) {
        return new Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .header("Content-Type", "application/json; charset=utf-8")
            .body(ResponseBody.create(body, JSON))
            .build();
    }

    private static String postIdFromRequest(Request request) {
        try {
            Object body = request.getClass().getMethod("body").invoke(request);
            if (body == null) return null;
            Class<?> bufferClass = Class.forName("okio.Buffer");
            Object buffer = bufferClass.getDeclaredConstructor().newInstance();
            Class<?> sinkClass = Class.forName("okio.BufferedSink");
            body.getClass().getMethod("writeTo", sinkClass).invoke(body, buffer);
            String text = (String) bufferClass.getMethod("readUtf8").invoke(buffer);
            JSONObject json = new JSONObject(text);
            Object id = json.opt("postId");
            if (id != null) return String.valueOf(id);
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Returns a local response for save.observador.pt calls, or null for anything else. */
    public static Response intercept(Interceptor.Chain chain) throws java.io.IOException {
        Request request = chain.request();
        String host = request.url() == null ? null : request.url().host();
        if (host == null || !"save.observador.pt".equalsIgnoreCase(host)) return null;
        String url = String.valueOf(request.url());
        String path;
        try {
            path = new URI(url).getPath();
        } catch (Throwable t) {
            path = url;
        }
        if (path == null) path = "";
        if (path.endsWith("/status")) {
            String id = postIdFromStatus(path);
            synchronized (LocalSave.class) {
                boolean isSaved = id != null && saved.contains(id);
                return json(request, "{\"saved\":" + isSaved + "}");
            }
        }
        if (path.contains("/v2/save/")) {
            String query = "";
            try {
                query = new URI(url).getQuery();
            } catch (Throwable ignored) {
            }
            String page = "1";
            if (query != null) {
                for (String part : query.split("&")) {
                    if (part.startsWith("page=")) page = part.substring(5);
                }
            }
            if (!"1".equals(page)) return json(request, "[]");
            synchronized (LocalSave.class) {
                return json(request, savedListJson());
            }
        }
        if (path.endsWith("/save") || path.contains("/unsave")) {
            boolean remove = path.contains("/unsave");
            synchronized (LocalSave.class) {
                String id = postIdFromRequest(request);
                if (id == null || id.isEmpty()) id = lastArticleId;
                if (id != null) {
                    if (remove) {
                        saved.remove(id);
                        if (prefs != null) {
                            prefs.edit().putString(KEY_IDS, idsCsv()).apply();
                        }
                        if (dir != null) {
                            File file = new File(dir, id + ".json");
                            //noinspection ResultOfMethodCallIgnored
                            file.delete();
                        }
                    } else {
                        saved.add(id);
                        String article = readArticle(id);
                        if (prefs != null) {
                            prefs.edit().putString(KEY_IDS, idsCsv()).apply();
                        }
                        if (article != null) writeArticle(id, article);
                    }
                }
                boolean isSaved = id != null && saved.contains(id);
                return json(request, "{\"saved\":" + isSaved + "}");
            }
        }
        return json(request, "{}");
    }

    private static String postIdFromStatus(String path) {
        String[] parts = path.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if ("status".equals(parts[i]) && i >= 1) return parts[i - 1];
        }
        return null;
    }
}
