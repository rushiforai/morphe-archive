package app.x70ny0.extension.publico;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

/** Local subscriber configuration, session and tracker blocking for Público. */
@SuppressWarnings("unused")
public final class SubscriberBridge {
    private static Context appContext;
    private static String configJson;
    private static volatile String sessionToken;
    private static volatile String currentReaderUrl;

    private SubscriberBridge() {}

    public static void init(Context context) {
        if (context == null) return;
        appContext = context.getApplicationContext();
        try {
            getConfig();
            SharedPreferences p = appContext.getSharedPreferences("publico_mod", Context.MODE_PRIVATE);
            String saved = p.getString("token", null);
            if (isTokenUsable(saved)) sessionToken = saved;
        } catch (Throwable ignored) {}
    }

    public static String authToken() {
        try { return ensureToken(); } catch (Throwable t) { return ""; }
    }

    public static OkHttpClient wrap(OkHttpClient client) {
        try {
            return client.newBuilder().addInterceptor(new ModInterceptor()).build();
        } catch (Throwable t) {
            Log.e("x70ny0", "wrap failed", t);
            return client;
        }
    }

    public static String fetchArticleBody(String id) {
        HttpURLConnection conn = null;
        try {
            if (id == null || id.isEmpty()) return null;
            String token = ensureToken();
            if (token == null || token.isEmpty()) return null;
            String url = "https://apps.publico.pt/api/content/news/" + id;
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(9000);
            conn.setReadTimeout(9000);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != 200) return null;
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            String raw = new String(out.toByteArray(), StandardCharsets.UTF_8);
            JSONObject root = new JSONObject(raw);
            JSONObject result = root.optJSONObject("result");
            if (result == null) return null;
            StringBuilder sb = new StringBuilder();
            JSONArray blocks = result.optJSONArray("body");
            if (blocks != null) {
                for (int i = 0; i < blocks.length(); i++) {
                    JSONObject block = blocks.optJSONObject(i);
                    if (block == null) continue;
                    String key = block.optString("key", "");
                    JSONObject val = block.optJSONObject("value");
                    if (val == null) continue;
                    if ("TEXT".equals(key)) {
                        String text = val.optString("text", "");
                        if (!text.isEmpty()) sb.append(text);
                    } else if ("HTML".equals(key)) {
                        String html = val.optString("html", "");
                        if (!html.isEmpty()) sb.append(stripScripts(html));
                    } else if ("ARTICLE".equals(key)) {
                        String title = val.optString("title", "");
                        String text = val.optString("text", "");
                        if (!text.isEmpty()) {
                            sb.append("<div class=\"story__callout\">");
                            if (!title.isEmpty()) sb.append("<h3>").append(title).append("</h3>");
                            sb.append(text).append("</div>");
                        }
                    } else if ("CITATION".equals(key)) {
                        String text = val.optString("text", "");
                        if (!text.isEmpty()) {
                            sb.append("<blockquote class=\"story__callout\"><p>").append(text).append("</p>");
                            JSONArray authors = val.optJSONArray("authors");
                            if (authors != null) {
                                for (int a = 0; a < authors.length(); a++) {
                                    JSONObject au = authors.optJSONObject(a);
                                    if (au != null) {
                                        String name = au.optString("name", "");
                                        if (!name.isEmpty()) sb.append("<cite>").append(escapeHtml(name)).append("</cite>");
                                    }
                                }
                            }
                            sb.append("</blockquote>");
                        }
                    } else if ("IMAGE".equals(key)) {
                        JSONArray media = val.optJSONArray("media");
                        if (media != null) {
                            for (int im = 0; im < media.length(); im++) {
                                JSONObject m = media.optJSONObject(im);
                                if (m == null) continue;
                                String imgUrl = m.optString("url", "");
                                String desc = m.optString("description", "");
                                if (imgUrl.isEmpty()) continue;
                                sb.append("<figure class=\"story__media\"><img src=\"")
                                    .append(escapeAttr(imgUrl)).append("\" alt=\"")
                                    .append(escapeAttr(desc)).append("\" loading=\"lazy\">");
                                if (!desc.isEmpty()) sb.append("<figcaption>").append(escapeHtml(desc)).append("</figcaption>");
                                sb.append("</figure>");
                            }
                        }
                    } else if ("RELATED".equals(key)) {
                        continue;
                    } else {
                        String text = val.optString("text", "");
                        String html = val.optString("html", "");
                        if (!text.isEmpty()) sb.append(text);
                        else if (!html.isEmpty()) sb.append(stripScripts(html));
                    }
                }
            }
            if (sb.length() == 0) {
                String html = result.optString("html", "");
                if (!html.isEmpty()) sb.append(stripScripts(html));
            }
            return sb.length() > 0 ? sb.toString() : null;
        } catch (Throwable t) {
            Log.e("x70ny0", "article fetch failed", t);
            return null;
        } finally {
            if (conn != null) try { conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static String stripScripts(String html) {
        if (html == null) return "";
        return html.replaceAll("(?is)<script[^>]*>.*?</script>", "")
            .replaceAll("(?is)<script[^>]*/>", "");
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String escapeAttr(String text) {
        return escapeHtml(text).replace("\"", "&quot;");
    }

    public static void registerPdfPath(String pdfPath) {
        try {
            if (pdfPath == null) { currentReaderUrl = null; return; }
            File sidecar = new File(pdfPath + ".url");
            if (!sidecar.exists()) { currentReaderUrl = null; return; }
            FileInputStream in = new FileInputStream(sidecar);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[512];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            currentReaderUrl = new String(out.toByteArray(), StandardCharsets.UTF_8).trim();
        } catch (Throwable t) {
            currentReaderUrl = null;
        }
    }

    public static boolean openCurrentReader() {
        try {
            String url = currentReaderUrl;
            if (url == null || url.isEmpty() || appContext == null) return false;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            appContext.startActivity(i);
            return true;
        } catch (Throwable t) {
            Log.e("x70ny0", "reader open failed", t);
            return false;
        }
    }

    private static String addPremiumLinks(String body) {
        try {
            if (body == null) return null;
            JSONObject root = new JSONObject(body);
            JSONArray groups = root.optJSONArray("result");
            if (groups == null) return null;
            boolean changed = false;
            for (int i = 0; i < groups.length(); i++) {
                JSONObject group = groups.optJSONObject(i);
                if (group == null) continue;
                JSONArray items = group.optJSONArray("results");
                if (items == null) continue;
                for (int j = 0; j < items.length(); j++) {
                    JSONObject item = items.optJSONObject(j);
                    if (item == null) continue;
                    if (item.optJSONObject("link") != null) continue;
                    JSONArray actions = item.optJSONArray("actions");
                    if (actions == null) continue;
                    for (int k = 0; k < actions.length(); k++) {
                        JSONObject action = actions.optJSONObject(k);
                        if (action == null) continue;
                        if (!"SAVE".equals(action.optString("type", ""))) continue;
                        String data = action.optString("data", "");
                        if (data.isEmpty()) continue;
                        try {
                            JSONObject d = new JSONObject(data);
                            String id = d.optString("Id", "");
                            if (!id.isEmpty()) {
                                String uniqueId = id;
                                Matcher dm = Pattern.compile("/(\\d{4})/(\\d{2})/(\\d{2})/").matcher(id);
                                if (dm.find() && id.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                                    String ymd = dm.group(1) + dm.group(2) + dm.group(3);
                                    uniqueId = id.substring(0, id.length() - 4) + "_" + ymd + ".pdf";
                                }
                                JSONObject link = new JSONObject();
                                link.put("rel", "PDF");
                                link.put("href", uniqueId);
                                item.put("link", link);
                                changed = true;
                            }
                        } catch (Throwable ignored) {}
                        break;
                    }
                }
            }
            return changed ? root.toString() : null;
        } catch (Throwable t) {
            Log.e("x70ny0", "premium link rewrite failed", t);
            return null;
        }
    }

    private static String editionSlug(String edition) {
        if (edition == null) return null;
        String e = edition.trim().toLowerCase(Locale.ROOT);
        if (e.equals("p1") || e.equals("publico")) return "publico-edicao-lisboa";
        if (e.equals("p1 porto")) return "publico-edicao-porto";
        if (e.equals("p2") || e.equals("p2 lisboa")) return "publico-lisboa-p2";
        if (e.equals("p2 porto")) return "publico-porto-p2";
        return null;
    }

    private static boolean buildPlaceholderEditionPdf(String path, File dest, String readerUrl) {
        PdfDocument doc = null;
        FileOutputStream out = null;
        try {
            File parent = dest.getParentFile();
            if (parent != null) parent.mkdirs();
            doc = new PdfDocument();
            PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = doc.startPage(info);
            Canvas canvas = page.getCanvas();
            canvas.drawColor(Color.WHITE);
            Bitmap bmp = null;
            HttpURLConnection conn = null;
            try {
                String imgPath = path.replaceAll("(?i)\\.pdf$", ".jpg");
                imgPath = imgPath.replaceAll("(?i)_\\d{8}\\.jpg$", ".jpg");
                imgPath = imgPath.replace(" ", "%20");
                String imgUrl = "https://imagens.publicocdn.com/imagens.aspx" + imgPath + "?tp=ARQUIVO";
                conn = (HttpURLConnection) new URL(imgUrl).openConnection();
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(7000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                if (conn.getResponseCode() == 200) bmp = BitmapFactory.decodeStream(conn.getInputStream());
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) try { conn.disconnect(); } catch (Throwable ignored) {}
            }
            if (bmp != null) {
                float ratio = Math.min(595f / bmp.getWidth(), 842f / bmp.getHeight());
                float w = bmp.getWidth() * ratio;
                float h = bmp.getHeight() * ratio;
                float left = (595f - w) / 2f;
                float top = (842f - h) / 2f;
                canvas.drawBitmap(bmp, null, new RectF(left, top, left + w, top + h), new Paint(Paint.FILTER_BITMAP_FLAG));
            } else {
                Paint paint = new Paint();
                paint.setColor(Color.BLACK);
                paint.setTextSize(22f);
                paint.setAntiAlias(true);
                canvas.drawText("Público - Edição impressa", 40f, 120f, paint);
                paint.setTextSize(13f);
                canvas.drawText(readerUrl, 40f, 160f, paint);
            }
            Paint footerPaint = new Paint();
            footerPaint.setColor(Color.argb(235, 255, 255, 255));
            canvas.drawRect(0f, 742f, 595f, 842f, footerPaint);
            Paint fp = new Paint();
            fp.setColor(Color.BLACK);
            fp.setAntiAlias(true);
            fp.setTextSize(15f);
            canvas.drawText("Toque para abrir a edição completa no e-reader", 28f, 778f, fp);
            fp.setTextSize(10f);
            fp.setColor(Color.rgb(60, 60, 60));
            canvas.drawText(readerUrl, 28f, 802f, fp);
            doc.finishPage(page);
            out = new FileOutputStream(dest);
            doc.writeTo(out);
            out.flush();
            return dest.exists() && dest.length() > 0;
        } catch (Throwable t) {
            Log.e("x70ny0", "placeholder pdf failed", t);
            return false;
        } finally {
            if (out != null) try { out.close(); } catch (Throwable ignored) {}
            if (doc != null) try { doc.close(); } catch (Throwable ignored) {}
        }
    }

    public static boolean handleEditionDownload(String url, java.util.Map headers, File dest) {
        try {
            if (url == null || dest == null) return false;
            if (!url.contains("apps.publico.pt/api/") || !url.contains(".pdf")) return false;
            String clean = url;
            int q = clean.indexOf('?');
            if (q >= 0) clean = clean.substring(0, q);
            int api = clean.indexOf("/api/");
            if (api < 0) return false;
            String path = clean.substring(api + 4);
            try { path = Uri.decode(path); } catch (Throwable ignored) {}
            Matcher m = Pattern.compile("/?(\\d{4})/(\\d{2})/(\\d{2})/([^/]+)/[^/]+\\.pdf$").matcher(path);
            String edition = null;
            String date = null;
            if (m.find()) {
                date = m.group(1) + m.group(2) + m.group(3);
                edition = m.group(4);
            }
            String slug = editionSlug(edition);
            String readerUrl = (slug != null && date != null)
                ? "https://ereader.publico.pt/" + slug + "/" + date
                : "https://www.publico.pt/jornal";
            try {
                File sidecar = new File(dest.getAbsolutePath() + ".url");
                FileOutputStream so = new FileOutputStream(sidecar);
                so.write(readerUrl.getBytes(StandardCharsets.UTF_8));
                so.close();
            } catch (Throwable t) {
                Log.e("x70ny0", "sidecar write failed", t);
            }
            String pdfPath = path.startsWith("/") ? path : "/" + path;
            boolean ok = buildPlaceholderEditionPdf(pdfPath, dest, readerUrl);
            if (ok) registerPdfPath(dest.getAbsolutePath());
            return ok;
        } catch (Throwable t) {
            Log.e("x70ny0", "edition handle failed", t);
            return false;
        }
    }

    private static synchronized String getConfig() {
        if (configJson != null) return configJson;
        configJson = Resources.config();
        return configJson;
    }

    private static String getTokenFrom(String json) {
        if (json == null) return "";
        String key = "\"accessToken\":\"";
        int i = json.indexOf(key);
        if (i < 0) return "";
        i += key.length();
        int j = json.indexOf('"', i);
        return j > i ? json.substring(i, j) : "";
    }

    private static boolean isTokenUsable(String token) {
        if (token == null || token.isEmpty()) return false;
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) return true;
            byte[] dec = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            String payload = new String(dec, StandardCharsets.UTF_8);
            int i = payload.indexOf("\"exp\":");
            if (i < 0) return true;
            int s = i + 6;
            int e = s;
            while (e < payload.length() && (payload.charAt(e) == '-' || Character.isDigit(payload.charAt(e)))) e++;
            long exp = Long.parseLong(payload.substring(s, e));
            return exp > (System.currentTimeMillis() / 1000L) + 120L;
        } catch (Throwable t) {
            return true;
        }
    }

    /** The installed app's own version, so the request matches what the app itself would send. */
    @SuppressWarnings("deprecation")
    private static String appVersionQuery() {
        String name = "3.5.0";
        int build = 191;
        try {
            android.content.pm.PackageInfo info =
                appContext.getPackageManager().getPackageInfo(appContext.getPackageName(), 0);
            if (info.versionName != null && info.versionName.matches("[0-9.]+")) name = info.versionName;
            if (info.versionCode > 0) build = info.versionCode;
        } catch (Throwable ignored) {}
        return "&appVersion=" + name + "&appBuild=" + build;
    }

    private static String fetchAnonymousToken() {
        HttpURLConnection conn = null;
        try {
            String deviceId = String.format(Locale.ROOT, "%016x", new java.util.Random().nextLong());
            String url = "https://apps.publico.pt/api/v3/configuration"
                + "?apiKey=D0F32FA5-3E05-4164-AFDB-5AE20E6EE7EA"
                + "&deviceId=" + deviceId
                + "&platform=android&platformType=Smartphone" + appVersionQuery()
                + "&appTrackingTransparencyPermission=false";
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) return null;
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            String body = new String(out.toByteArray(), StandardCharsets.UTF_8);
            String token = getTokenFrom(body);
            if (token != null && !token.isEmpty()) saveToken(token);
            return token;
        } catch (Throwable t) {
            Log.e("x70ny0", "token fetch failed", t);
            return null;
        } finally {
            if (conn != null) try { conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static void saveToken(String token) {
        try {
            if (appContext == null) return;
            SharedPreferences p = appContext.getSharedPreferences("publico_mod", Context.MODE_PRIVATE);
            p.edit().putString("token", token).apply();
        } catch (Throwable ignored) {}
    }

    private static synchronized String ensureToken() {
        if (isTokenUsable(sessionToken)) return sessionToken;
        String fresh = fetchAnonymousToken();
        if (fresh != null && !fresh.isEmpty()) {
            sessionToken = fresh;
            return fresh;
        }
        if (sessionToken != null && !sessionToken.isEmpty()) return sessionToken;
        return getTokenFrom(getConfig());
    }

    private static boolean isTracking(String url) {
        String u = url.toLowerCase(Locale.ROOT);
        String[] needles = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "googletagservices.com", "googletagmanager.com", "google-analytics.com",
            "app-measurement.com", "firebaseinstallations.googleapis.com",
            "firebaselogging-pa.googleapis.com", "crashlytics.com",
            "crashlyticsreports", "firebase-settings.crashlytics.com",
            "appcenter.ms", "mobile.events.data.microsoft.com", "onesignal.com",
            "gemius.com", "gemius.pl", "hit.gemius.pl", "adocean.pl",
            "didomi.io", "privacy-center.org", "id5-sync.com",
            "connect.facebook.net", "graph.facebook.com", "an.facebook.com",
            "analytics.impresa.pt", "publico.pt/matomo", "/matomo.js",
            "hotjar.com", "marfeel", "mrf.io", "tagbundle.com",
            "news.google.com/swg", "fundingchoicesmessages.google.com",
            "accounts.google.com/gsi", "static.hotjar.com",
            "comunique.publico.pt/pub/ads", "npttech.com/advertising",
            "creativecdn.com", "googletagmanager", "doubleclick",
            "scorecardresearch", "gemius", "comscore", "outbrain",
            "taboola", "ads_publico", "advertising.js", "matomo", "npttech.com",
            "decider-sdk", "web-vitals", "scorecardresearch", "comscore",
            "criteo", "adnxs", "adsrvr", "pubmatic", "rubiconproject",
            "smartadserver", "sascdn", "adform", "doubleverify", "quantserve",
            "clarity.ms", "piwik", "segment.io", "mixpanel.com", "amplitude.com",
            "publico.pt/api/proxy/tagmanager", "libs-register-login-flow",
            "amazon-adsystem", "outbrain", "accounts.google.com/gsi",
            "news.google.com/swg"
        };
        for (String n : needles) {
            if (u.contains(n)) return true;
        }
        return false;
    }

    private static Response json(Response.Builder b, Request request, int code, String message, String body) {
        return b.request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .header("Content-Type", "application/json")
            .body(ResponseBody.create(body, MediaType.parse("application/json")))
            .build();
    }

    private static final class ModInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            String url = String.valueOf(request.url());
            String base = url;
            int q = base.indexOf('?');
            if (q >= 0) base = base.substring(0, q);
            boolean api = base.contains("apps.publico.pt/api/");
            try {
                Log.d("x70ny0", "REQ " + base);
                if (base.endsWith("/api/v3/configuration")) {
                    String cfg = getConfig();
                    if (cfg != null) return json(new Response.Builder(), request, 200, "OK", cfg);
                }
                if (base.endsWith("/api/accounts/refreshToken")) {
                    String token = getTokenFrom(getConfig());
                    if (token == null || token.isEmpty()) token = ensureToken();
                    String body = "{\"code\":null,\"error\":null,\"success\":true,\"result\":\"" + token + "\"}";
                    return json(new Response.Builder(), request, 200, "OK", body);
                }
                if (base.endsWith("/api/notification/subscribe")) {
                    return json(new Response.Builder(), request, 200, "OK", "{\"success\":true,\"result\":true}");
                }
                if (base.endsWith("/api/account/message") || base.contains("/api/account/message/read/")) {
                    return json(new Response.Builder(), request, 200, "OK", "{\"code\":null,\"error\":null,\"success\":true,\"result\":null}");
                }
                if (isTracking(url)) {
                    return json(new Response.Builder(), request, 204, "No Content", "");
                }
                Request effective = request;
                String usedToken = null;
                if (api) {
                    usedToken = ensureToken();
                    if (usedToken != null && !usedToken.isEmpty()) {
                        try {
                            effective = request.newBuilder()
                                .header("Authorization", "Bearer " + usedToken)
                                .build();
                        } catch (Throwable ignored) {}
                    }
                }
                Response resp = chain.proceed(effective);
                Log.d("x70ny0", "RESP " + resp.code() + " " + base);
                if (resp.code() == 200 && base.endsWith("/api/content/premium")) {
                    try {
                        ResponseBody rb = resp.body();
                        if (rb != null) {
                            String orig = rb.string();
                            String modified = addPremiumLinks(orig);
                            String outBody = modified != null ? modified : orig;
                            return resp.newBuilder()
                                .removeHeader("Content-Length")
                                .header("Content-Type", "application/json")
                                .body(ResponseBody.create(outBody, MediaType.parse("application/json")))
                                .build();
                        }
                    } catch (Throwable t) {
                        Log.e("x70ny0", "premium body rewrite failed", t);
                    }
                }
                if (api && (resp.code() == 301 || resp.code() == 401)
                        && !base.endsWith("/accounts/login")
                        && !base.contains("/accounts/refreshToken")) {
                    String old = usedToken;
                    synchronized (SubscriberBridge.class) {
                        if (old == null || old.equals(sessionToken)) sessionToken = null;
                    }
                    String fresh = ensureToken();
                    if (fresh != null && !fresh.isEmpty() && !fresh.equals(old)) {
                        try { resp.close(); } catch (Throwable ignored) {}
                        Request retry = effective.newBuilder()
                            .header("Authorization", "Bearer " + fresh)
                            .build();
                        return chain.proceed(retry);
                    }
                }
                return resp;
            } catch (IOException io) {
                // Network failures belong to OkHttp's onFailure path, not a crash.
                throw io;
            } catch (Throwable t) {
                Log.e("x70ny0", "intercept failed " + base, t);
                if (t instanceof RuntimeException) throw (RuntimeException) t;
                throw new RuntimeException(t);
            }
        }
    }
}
