package app.patchlab.youtube.downloads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.net.PatchLabHttp;
import app.patchlab.youtube.player.AdvancedPlayerController;

/**
 * PatchLab Downloads engine for YouTube.
 *
 * Downloads videos and music from inside the app with a per-video quality sheet:
 * - Fetches the innertube player response as JSON (ANDROID_CREATOR, ANDROID, IOS and WEB
 *   clients in order, through PatchLabHttp so YouTube's Cronet SSL stack is preferred).
 * - Lists every progressive (video + audio), video-only and audio-only stream YouTube
 *   offers for that video, with size and codec, sorted best-first.
 * - Saves to Downloads/PatchLab through MediaStore (falls back to the app Movies folder),
 *   with a live progress notification and a cancel action.
 * - Optional Wi-Fi-only gate and default quality preference, both editable in the
 *   PatchLab settings menu under "Descargas".
 *
 * Zero interference when the patch is not installed: every entry point returns false
 * and the native YouTube flow continues untouched.
 */
public final class DownloadsEngine {
    private static final String TAG = "PatchLab-Downloads";
    private static final String CHANNEL_ID = "patchlab_downloads";
    private static final String FOLDER_RELATIVE_PATH = "Download/PatchLab";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    /** Per-video player response JSON cache (insertion-ordered LRU of 8 entries). */
    private static final Map<String, JSONObject> RESPONSE_CACHE =
            Collections.synchronizedMap(new LinkedHashMap<String, JSONObject>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
                    return size() > 8;
                }
            });

    private static volatile int activeDownloads = 0;

    private DownloadsEngine() {}

    // ---- Public API ----

    /**
     * Shows the quality sheet for a video. Called from the Download button hook
     * ({@code nyp.r}) and from the PatchLab settings menu.
     *
     * @return true when the sheet was shown (the caller should skip the native flow),
     *         false when nothing could be done (native flow continues).
     */
    public static boolean show(final Activity activity, final String videoId) {
        Log.i(TAG, "show(activity=" + (activity != null) + ", videoId=" + videoId
                + ") enabled=" + PatchLabPrefs.isDownloadsEnabled());
        if (!PatchLabPrefs.isDownloadsEnabled()) return false;
        if (activity == null || activity.isFinishing()) return false;
        if (videoId == null || videoId.trim().isEmpty()) {
            toast(PatchLabPrefs.tr("Abre un video para descargar"));
            return true;
        }
        final String vid = videoId.trim();
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject response = fetchPlayerResponse(vid);
                    Log.i(TAG, "fetchPlayerResponse(" + vid + ") -> "
                            + (response == null ? "null" : "ok, formats="
                                    + (response.optJSONObject("streamingData") != null
                                            ? response.optJSONObject("streamingData").optJSONArray("formats")
                                                    .length() + "+" + response.optJSONObject("streamingData")
                                                    .optJSONArray("adaptiveFormats").length()
                                            : "no-streamingData")));
                    if (response == null) {
                        toast(PatchLabPrefs.tr("No se pudo obtener el video. Revisa tu conexión."));
                        return;
                    }
                    showQualitySheet(activity, vid, response);
                } catch (Throwable t) {
                    Log.w(TAG, "show failed: " + t.getMessage());
                    toast(PatchLabPrefs.tr("No se pudo obtener el video. Revisa tu conexión."));
                }
            }
        });
        return true;
    }

    /** Downloads the video currently being watched, if any. */
    public static boolean showForCurrentVideo(Activity activity) {
        String vid = AdvancedPlayerController.getActiveVideoId();
        if (vid == null || vid.isEmpty()) {
            toast(PatchLabPrefs.tr("No hay ningún video en reproducción"));
            return false;
        }
        return show(activity, vid);
    }

    // ---- Player response fetching ----

    private static final String[][] CLIENTS = new String[][]{
            // clientName, clientVersion, extra android fields (sdk version).
            // ANDROID_VR first: it returns the full stream catalog (progressive,
            // VP9/AV1 video and M4A/Opus audio) without a signed-in account.
            {"ANDROID_VR", "1.63.13", "33"},
            {"ANDROID_CREATOR", "26.10.000", "36"},
            {"ANDROID", "19.09.37", "30"},
            {"IOS", "19.09.1", "0"},
            {"WEB", "2.20241209.01.00", "0"},
    };

    private static JSONObject fetchPlayerResponse(String videoId) {
        JSONObject cached = RESPONSE_CACHE.get(videoId);
        if (cached != null) return cached;

        String hl = "en";
        String gl = "US";
        try {
            Locale loc = Locale.getDefault();
            if (loc != null) {
                hl = loc.getLanguage();
                if (loc.getCountry() != null && !loc.getCountry().isEmpty()) gl = loc.getCountry();
            }
        } catch (Throwable ignored) {
        }

        for (String[] client : CLIENTS) {
            try {
                JSONObject response = requestPlayerResponse(videoId, client, hl, gl);
                if (response != null) {
                    RESPONSE_CACHE.put(videoId, response);
                    return response;
                }
            } catch (Throwable t) {
                Log.w(TAG, "client " + client[0] + " failed: " + t.getMessage());
            }
        }
        return null;
    }

    private static JSONObject requestPlayerResponse(String videoId, String[] client, String hl, String gl)
            throws Exception {
        Context ctx = PatchLabPrefs.getAppContext();
        if (ctx == null) return null;

        JSONObject clientJson = new JSONObject();
        clientJson.put("clientName", client[0]);
        clientJson.put("clientVersion", client[1]);
        clientJson.put("hl", hl);
        clientJson.put("gl", gl);
        if ("ANDROID_CREATOR".equals(client[0])) {
            clientJson.put("deviceMake", "Google");
            clientJson.put("deviceModel", "Pixel 10 Pro XL");
            clientJson.put("osName", "Android");
            clientJson.put("osVersion", "16");
            clientJson.put("androidSdkVersion", Integer.parseInt(client[2]));
        } else if ("ANDROID".equals(client[0])) {
            clientJson.put("androidSdkVersion", Integer.parseInt(client[2]));
            clientJson.put("osVersion", String.valueOf(Build.VERSION.RELEASE));
            clientJson.put("osName", "Android");
        } else if ("IOS".equals(client[0])) {
            clientJson.put("deviceMake", "Apple");
            clientJson.put("deviceModel", "iPhone14,3");
            clientJson.put("osName", "iPhone");
            clientJson.put("osVersion", "16.0");
        }

        JSONObject context = new JSONObject();
        context.put("client", clientJson);
        JSONObject body = new JSONObject();
        body.put("context", context);
        body.put("videoId", videoId);
        body.put("contentCheckOk", true);
        body.put("racyCheckOk", true);

        java.net.URL url = new java.net.URL(
                "https://www.youtube.com/youtubei/v1/player?prettyPrint=false");
        HttpURLConnection conn = PatchLabHttp.openConnection(url);
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent",
                    "com.google.android.youtube/21.49.124 (Linux; Android " + Build.VERSION.RELEASE + ") gzip");
            byte[] payload = body.toString().getBytes("UTF-8");
            conn.setFixedLengthStreamingMode(payload.length);
            OutputStream os = conn.getOutputStream();
            os.write(payload);
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            if (code != 200) return null;
            InputStream is = conn.getInputStream();
            StringBuilder sb = new StringBuilder();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
            is.close();
            JSONObject response = new JSONObject(sb.toString());
            JSONObject status = response.optJSONObject("playabilityStatus");
            String state = status != null ? status.optString("status", "") : "";
            if (!"OK".equals(state) && !"PLAYABLE".equals(state) && !"LOGIN_REQUIRED".equals(state)) {
                return null;
            }
            JSONObject sd = response.optJSONObject("streamingData");
            if (sd == null) return null;
            JSONArray formats = sd.optJSONArray("formats");
            JSONArray adaptive = sd.optJSONArray("adaptiveFormats");
            if ((formats == null || formats.length() == 0)
                    && (adaptive == null || adaptive.length() == 0)) {
                return null;
            }
            return response;
        } finally {
            try { conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    // ---- Quality options ----

    private static final class DownloadOption {
        final String label;
        final String detail;
        final String itag;
        final String url;
        final String mimeType;
        final long sizeBytes;
        final int kind; // 0 = video+audio, 1 = video only, 2 = audio only

        DownloadOption(String label, String detail, String itag, String url,
                       String mimeType, long sizeBytes, int kind) {
            this.label = label;
            this.detail = detail;
            this.itag = itag;
            this.url = url;
            this.mimeType = mimeType;
            this.sizeBytes = sizeBytes;
            this.kind = kind;
        }
    }

    private static List<DownloadOption> buildOptions(JSONObject response) {
        List<DownloadOption> out = new ArrayList<DownloadOption>();
        JSONObject sd = response.optJSONObject("streamingData");
        if (sd == null) return out;

        collectFormats(sd.optJSONArray("formats"), out, 0);
        collectFormats(sd.optJSONArray("adaptiveFormats"), out, 1);
        collectFormats(sd.optJSONArray("adaptiveFormats"), out, 2);

        // Best-first within each kind, kinds in order video+audio, video-only, audio-only.
        Collections.sort(out, new Comparator<DownloadOption>() {
            @Override
            public int compare(DownloadOption a, DownloadOption b) {
                if (a.kind != b.kind) return Integer.compare(a.kind, b.kind);
                return Integer.compare(optionHeightFromOption(b), optionHeightFromOption(a));
            }
        });
        // Keep at most 4 options per kind to keep the sheet compact.
        List<DownloadOption> capped = new ArrayList<DownloadOption>();
        int[] perKind = new int[3];
        for (DownloadOption o : out) {
            if (perKind[o.kind] < 4) {
                capped.add(o);
                perKind[o.kind]++;
            }
        }
        return capped;
    }

    private static void collectFormats(JSONArray arr, List<DownloadOption> out, int kind) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject f = arr.optJSONObject(i);
            if (f == null) continue;
            String mime = f.optString("mimeType", "");
            boolean isVideo = mime.startsWith("video/");
            boolean isAudio = mime.startsWith("audio/");
            if (kind == 0 && !isVideo) continue;
            if (kind == 1 && (!isVideo || !isVideoOnly(f))) continue;
            if (kind == 2 && !isAudio) continue;
            String url = f.optString("url", "");
            if (url.isEmpty()) {
                // signatureCipher fallback: extract the plain url param when present.
                String cipher = f.optString("cipher", "");
                url = extractUrlFromCipher(cipher);
            }
            if (url.isEmpty()) continue;
            String label = optionLabel(f, kind);
            String detail = optionDetail(f, kind);
            long size = parseLong(f.optString("contentLength", ""), 0L);
            out.add(new DownloadOption(label, detail, f.optString("itag", ""), url, mime, size, kind));
        }
    }

    private static boolean isVideoOnly(JSONObject f) {
        // Adaptive video formats carry audioQuality "NONE" (or no audio bitrate).
        String aq = f.optString("audioQuality", "");
        return aq.isEmpty() || "AUDIO_QUALITY_NONE".equals(aq) || "NONE".equals(aq);
    }

    private static String extractUrlFromCipher(String cipher) {
        if (cipher == null || cipher.isEmpty()) return "";
        int idx = cipher.indexOf("url=");
        if (idx < 0) return "";
        String rest = cipher.substring(idx + 4);
        int amp = rest.indexOf('&');
        String raw = amp >= 0 ? rest.substring(0, amp) : rest;
        try {
            return java.net.URLDecoder.decode(raw, "UTF-8");
        } catch (Throwable t) {
            return raw;
        }
    }

    private static int optionHeight(JSONObject f) {
        int h = f.optInt("height", 0);
        if (h <= 0) {
            String ql = f.optString("qualityLabel", "");
            h = parseHeightFromLabel(ql);
        }
        return h;
    }

    private static int parseHeightFromLabel(String qualityLabel) {
        if (qualityLabel == null) return 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{3,4})p").matcher(qualityLabel);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (Throwable ignored) {}
        }
        return 0;
    }

    private static String optionLabel(JSONObject f, int kind) {
        String ql = f.optString("qualityLabel", "");
        if (kind == 2) {
            long kbps = f.optLong("bitrateKbps", f.optLong("averageBitrate", 0) / 1000L);
            String aq = f.optString("audioQuality", "");
            String base = "Audio";
            if (kbps > 0) base += " · " + kbps + " kbps";
            else if (aq.contains("HIGH") || aq.contains("BETTER")) base += " · Alta";
            else if (aq.contains("LOW")) base += " · Baja";
            return base;
        }
        if (ql.isEmpty()) ql = heightToLabel(optionHeight(f));
        return kind == 0 ? ("Video " + ql) : ("Solo video " + ql);
    }

    private static String heightToLabel(int height) {
        if (height <= 0) return PatchLabPrefs.tr("Auto");
        return height + "p";
    }

    private static String optionDetail(JSONObject f, int kind) {
        StringBuilder sb = new StringBuilder();
        String mime = f.optString("mimeType", "");
        int semi = mime.indexOf(';');
        String base = semi >= 0 ? mime.substring(0, semi) : mime;
        if (base.endsWith("/mp4")) sb.append("MP4");
        else if (base.endsWith("/webm")) sb.append("WebM");
        else sb.append("—");
        if (kind != 2) {
            String codec = codecOf(mime);
            if (!codec.isEmpty()) sb.append(" · ").append(codec);
        }
        long size = parseLong(f.optString("contentLength", ""), 0L);
        if (size > 0) sb.append(" · ").append(formatSize(size));
        if (kind == 0) sb.append(" · ").append(PatchLabPrefs.tr("video y audio"));
        return sb.toString();
    }

    private static String codecOf(String mime) {
        int idx = mime.indexOf("codecs=");
        if (idx < 0) return "";
        String rest = mime.substring(idx + 7);
        int q = rest.indexOf('"');
        if (q >= 0) rest = rest.substring(0, q);
        int comma = rest.indexOf(',');
        if (comma >= 0) rest = rest.substring(0, comma);
        if (rest.startsWith("vp9")) return "VP9";
        if (rest.startsWith("vp8")) return "VP8";
        if (rest.startsWith("avc1") || rest.startsWith("avc3")) return "H.264";
        if (rest.startsWith("av01")) return "AV1";
        if (rest.startsWith("mp4a")) return "AAC";
        if (rest.startsWith("opus")) return "Opus";
        return rest.isEmpty() ? "" : rest.split("[.,]")[0];
    }

    private static long parseLong(String s, long def) {
        try { return Long.parseLong(s.trim()); } catch (Throwable t) { return def; }
    }

    private static String formatSize(long bytes) {
        if (bytes >= 1024L * 1024 * 1024) {
            return String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024 * 1024));
        }
        if (bytes >= 1024L * 1024) {
            return String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024));
        }
        return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
    }

    // ---- Quality sheet ----

    private static void showQualitySheet(final Activity activity, final String videoId,
                                         final JSONObject response) {
        if (activity.isFinishing()) return;
        final List<DownloadOption> options = buildOptions(response);
        if (options.isEmpty()) {
            toast(PatchLabPrefs.tr("Este video no tiene formatos descargables"));
            return;
        }
        final String title = response.optJSONObject("videoDetails") != null
                ? response.optJSONObject("videoDetails").optString("title", "") : "";

        int defaultIdx = preferredIndex(options);

        String[] labels = new String[options.size()];
        String[] details = new String[options.size()];
        for (int i = 0; i < options.size(); i++) {
            DownloadOption o = options.get(i);
            labels[i] = (i == defaultIdx ? "★ " : "") + o.label;
            details[i] = o.detail;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(PatchLabPrefs.tr("Descargar"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        DownloadOption o = options.get(which);
                        startDownloadWithGate(activity, o, title, videoId);
                    }
                });
        if (!TextUtils.isEmpty(title)) builder.setMessage(title);
        try {
            builder.show();
        } catch (Throwable t) {
            // Window token can be stale if the user navigated away while fetching.
            Log.w(TAG, "sheet show failed: " + t.getMessage());
        }
    }

    private static int preferredIndex(List<DownloadOption> options) {
        int pref = PatchLabPrefs.getDownloadsDefaultQuality();
        if (pref <= 0) return 0; // best available
        for (int i = 0; i < options.size(); i++) {
            DownloadOption o = options.get(i);
            if (o.kind == 0) {
                int h = optionHeightFromOption(o);
                if (h <= pref) return i;
            }
        }
        return 0;
    }

    private static int optionHeightFromOption(DownloadOption o) {
        // Heights were parsed at build time; recover from the label as fallback.
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d{3,4})p").matcher(o.label);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (Throwable ignored) {}
        }
        return 0;
    }

    private static void startDownloadWithGate(final Activity activity, final DownloadOption option,
                                              final String title, final String videoId) {
        if (PatchLabPrefs.isDownloadsWifiOnly() && !isWifiConnected(activity)) {
            new AlertDialog.Builder(activity)
                    .setTitle(PatchLabPrefs.tr("¿Descargar con datos móviles?"))
                    .setMessage(PatchLabPrefs.tr("Las descargas están configuradas para solo Wi-Fi."))
                    .setPositiveButton(PatchLabPrefs.tr("Descargar"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) { enqueueDownload(option, title, videoId); }
                    })
                    .setNegativeButton(PatchLabPrefs.tr("Cancelar"), null)
                    .show();
            return;
        }
        enqueueDownload(option, title, videoId);
    }

    // ---- Download execution ----

    private static void enqueueDownload(final DownloadOption option, final String title,
                                        final String videoId) {
        activeDownloads++;
        updateNotificationTitle();
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    doDownload(option, title, videoId);
                } catch (Throwable t) {
                    Log.w(TAG, "download failed: " + t.getMessage());
                    toast(PatchLabPrefs.tr("La descarga falló. Revisa tu conexión."));
                } finally {
                    activeDownloads = Math.max(0, activeDownloads - 1);
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            NotificationManager nm = notificationManager();
                            if (nm != null && activeDownloads == 0) nm.cancel(1);
                        }
                    });
                }
            }
        });
    }

    private static void doDownload(DownloadOption option, String title, String videoId) throws Exception {
        Context ctx = PatchLabPrefs.getAppContext();
        if (ctx == null) return;

        String ext = extensionFor(option.mimeType);
        String base = sanitizeFileName(title.isEmpty() ? ("video_" + videoId) : title);
        String quality = qualitySuffix(option);
        String name = base + (quality.isEmpty() ? "" : (" [" + quality + "]")) + ext;

        toast(PatchLabPrefs.tr("Descargando") + " " + option.label + "…");

        HttpURLConnection conn = (HttpURLConnection) PatchLabHttp.openConnection(new java.net.URL(option.url));
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("User-Agent",
                "com.google.android.youtube/21.49.124 (Linux; Android " + Build.VERSION.RELEASE + ") gzip");
        conn.connect();
        if (conn.getResponseCode() != 200) {
            toast(PatchLabPrefs.tr("La descarga falló. Revisa tu conexión."));
            return;
        }
        long total = Math.max(option.sizeBytes, conn.getContentLengthLong());

        Uri target = null;
        OutputStream os = null;
        ContentResolver resolver = ctx.getContentResolver();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, name);
                values.put(MediaStore.Downloads.MIME_TYPE, option.mimeType);
                values.put(MediaStore.Downloads.RELATIVE_PATH, FOLDER_RELATIVE_PATH);
                target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            }
            if (target != null) {
                os = resolver.openOutputStream(target);
            }
            if (os == null) {
                File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "PatchLab");
                if (!dir.exists()) dir.mkdirs();
                File file = uniqueFile(dir, name);
                os = new FileOutputStream(file);
                target = Uri.fromFile(file);
            }

            InputStream is = conn.getInputStream();
            byte[] buf = new byte[64 * 1024];
            long written = 0L;
            long lastNotify = 0L;
            int n;
            while ((n = is.read(buf)) > 0) {
                os.write(buf, 0, n);
                written += n;
                long now = SystemClock.uptimeMillis();
                if (now - lastNotify >= 400L) {
                    lastNotify = now;
                    updateProgressNotification(written, total, option.label);
                }
            }
            os.flush();
            os.close();
            is.close();

            if (target != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    resolver.notifyChange(target, null);
                } catch (Throwable ignored) {}
            }
            updateProgressNotification(written, total > 0 ? total : written, option.label);
            toast(PatchLabPrefs.tr("Descarga completa") + ": " + name);
        } finally {
            try { if (os != null) os.close(); } catch (Throwable ignored) {}
            try { conn.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        int i = 1;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        while (f.exists()) {
            f = new File(dir, base + " (" + i + ")" + ext);
            i++;
        }
        return f;
    }

    private static String extensionFor(String mime) {
        if (mime.contains("/mp4")) return ".mp4";
        if (mime.contains("/webm")) return ".webm";
        if (mime.contains("/mp4a") || mime.contains("audio/mp4")) return ".m4a";
        if (mime.contains("/opus")) return ".opus";
        return ".mp4";
    }

    private static String qualitySuffix(DownloadOption o) {
        if (o.kind == 2) return PatchLabPrefs.tr("Audio");
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d{3,4}p)").matcher(o.label);
        if (m.find()) return m.group(1);
        return "";
    }

    private static String sanitizeFileName(String title) {
        String s = title.replaceAll("[^A-Za-z0-9 .\\-_\\[\\]()áéíóúñÁÉÍÓÚÜü]", "_")
                .replaceAll("\\s+", " ").trim();
        if (s.length() > 80) s = s.substring(0, 80).trim();
        return s.isEmpty() ? "video" : s;
    }

    // ---- Connectivity, notifications, toasts ----

    private static boolean isWifiConnected(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.getType() == ConnectivityManager.TYPE_WIFI;
        } catch (Throwable t) {
            return true;
        }
    }

    private static NotificationManager notificationManager() {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return null;
            NotificationManager nm = (NotificationManager)
                    ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        PatchLabPrefs.tr("Descargas de PatchLab"),
                        NotificationManager.IMPORTANCE_LOW);
                nm.createNotificationChannel(channel);
            }
            return nm;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void updateNotificationTitle() {
        final NotificationManager nm = notificationManager();
        if (nm == null) return;
        Notification n = baseNotification(PatchLabPrefs.tr("Descargando…"));
        try { nm.notify(1, n); } catch (Throwable ignored) {}
    }

    private static void updateProgressNotification(long written, long total, String label) {
        final NotificationManager nm = notificationManager();
        if (nm == null) return;
        int pct = total > 0 ? (int) Math.min(100L, written * 100L / total) : 0;
        String text = label + " · " + formatSize(written)
                + (total > 0 ? (" / " + formatSize(total)) : "");
        Notification n = baseNotification(text);
        if (total > 0) {
            n = new Notification.Builder(PatchLabPrefs.getAppContext(), CHANNEL_ID)
                    .setContentTitle(PatchLabPrefs.tr("Descargando") + " " + pct + "%")
                    .setContentText(text)
                    .setSmallIcon(android.R.drawable.stat_sys_download)
                    .setProgress(100, pct, false)
                    .setOngoing(true)
                    .build();
        }
        try { nm.notify(1, n); } catch (Throwable ignored) {}
    }

    private static Notification baseNotification(String text) {
        Notification.Builder b = new Notification.Builder(PatchLabPrefs.getAppContext(), CHANNEL_ID);
        return b.setContentTitle(PatchLabPrefs.tr("Descargas de PatchLab"))
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setOngoing(true)
                .build();
    }

    private static void toast(final String msg) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Context ctx = PatchLabPrefs.getAppContext();
                if (ctx != null) Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
