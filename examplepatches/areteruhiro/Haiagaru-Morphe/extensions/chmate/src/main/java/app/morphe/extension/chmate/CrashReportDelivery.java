package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/** Saves pending opt-in diagnostics privately. Uploads never run in the crash handler. */
final class CrashReportDelivery {
    private static final String ENDPOINT = "https://script.google.com/macros/s/AKfycbxiqsLXRiUTM10nGRghX8Rzb7G487B2Y1sm6GFzAbdxOQeK4PUR-qN0P0T3Ois6d_hLWQ/exec";
    private static final int REPORT_LIMIT = 24000;
    private static final int MAX_PENDING = 6;
    private static final AtomicBoolean SENDING = new AtomicBoolean();
    private static final String CHOICE = "consent_at";
    private static final String SENT = "sent_signatures";
    private static final int MAX_SENT = 128;
    private static final String EXPLANATION = "クラッシュ・ANRの発生時刻、アプリとOSのバージョン、機種、処理スレッド名、エラーとスタックトレース（ANR前後のメインスレッドの停止を検出した際の記録を含む）を、Haiagaruの管理者が管理するGoogleスプレッドシートに送信します。エラーやトレースに端末の状態や利用中の情報が含まれる場合があります。受理されたログの端末コピーは削除し、同じ内容を繰り返し送信しません。";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("haiagaru_crash_reporting", Context.MODE_PRIVATE);
    }

    static void firstSettings(Activity activity) {
        if (!prefs(activity).contains(CHOICE)) showConsent(activity, null);
    }

    static void bindSetting(Activity activity, Button button) {
        Runnable refresh = () -> button.setText("クラッシュ・ANRログを送信する（"
                + (prefs(activity).getLong(CHOICE, 0) > 0 ? "オン" : "オフ") + "）");
        refresh.run();
        button.setOnClickListener(v -> showConsent(activity, refresh));
    }

    private static void showConsent(Activity activity, Runnable refresh) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        new HaiagaruDialog.Builder(activity).setTitle("クラッシュ・ANRログの送信")
                .setMessage(EXPLANATION)
                .setPositiveButton("同意して送信を有効にする", (dialog, which) -> {
                    if (prefs(activity).getLong(CHOICE, 0) <= 0)
                        prefs(activity).edit().putLong(CHOICE, System.currentTimeMillis()).apply();
                    if (refresh != null) refresh.run();
                })
                .setNegativeButton("送信しない", (dialog, which) -> {
                    disable(activity);
                    if (refresh != null) refresh.run();
                }).show();
    }

    private static File outbox(Context c) { return new File(c.getFilesDir(), "haiagaru-report-outbox"); }

    private static synchronized void disable(Context c) {
        prefs(c).edit().putLong(CHOICE, 0).apply();
        File[] files = outbox(c).listFiles();
        if (files != null) for (File file : files) file.delete();
    }

    static synchronized void enqueue(Context c, String type, long time, String report, String fileName, Uri saved) {
        long consent = prefs(c).getLong(CHOICE, 0);
        if (consent <= 0 || time < consent) return;
        File dir = outbox(c);
        if (!dir.isDirectory() && !dir.mkdirs()) return;
        File[] pending = dir.listFiles(file -> file.getName().endsWith(".json"));
        if (pending != null && pending.length >= MAX_PENDING) {
            Arrays.sort(pending, Comparator.comparingLong(File::lastModified));
            if (!pending[0].delete()) return;
        }
        String id = UUID.randomUUID().toString();
        File temp = new File(dir, id + ".tmp");
        try {
            int end = Math.min(REPORT_LIMIT, report.length());
            if (end < report.length() && Character.isHighSurrogate(report.charAt(end-1))) end--;
            byte[] bytes = new JSONObject().put("id", id).put("type", type).put("time", time)
                    .put("report", report.substring(0, end)).put("localName", fileName)
                    .put("localUri", saved == null ? "" : saved.toString())
                    .toString().getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream output = new FileOutputStream(temp)) { output.write(bytes); }
            temp.renameTo(new File(dir, id + ".json"));
        } catch (Exception ignored) {
            // The original report remains saved locally.
        } finally { temp.delete(); }
    }

    static void flush(Context c) {
        if (prefs(c).getLong(CHOICE, 0) <= 0 || !SENDING.compareAndSet(false, true)) return;
        Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                File[] files = outbox(app).listFiles(file -> file.getName().endsWith(".json"));
                if (files == null) return;
                LinkedHashSet<String> sent = sentSignatures(app);
                Arrays.sort(files, Comparator.comparingLong(File::lastModified));
                for (File file : files) {
                    if (prefs(app).getLong(CHOICE, 0) <= 0) break;
                    if (!file.isFile()) continue;
                    byte[] contents;
                    try (FileInputStream input = new FileInputStream(file)) { contents = read(input, 128 * 1024); }
                    JSONObject item = new JSONObject(new String(contents, StandardCharsets.UTF_8));
                    String name = item.optString("localName");
                    String uri = item.optString("localUri");
                    item.remove("localName");
                    item.remove("localUri");
                    String signature = signature(item);
                    if (!sent.contains(signature)) {
                        if (!send(item.toString().getBytes(StandardCharsets.UTF_8))) break;
                        sent.add(signature);
                        while (sent.size() > MAX_SENT) sent.remove(sent.iterator().next());
                        if (!prefs(app).edit().putString(SENT, new JSONArray(sent).toString()).commit()) break;
                    }
                    if (deleteLocalCopy(app, name, uri)) file.delete();
                }
            } catch (Exception error) {
                // Keep pending files for the next start after a transient failure.
            } finally { SENDING.set(false); }
        }, "Haiagaru-report-delivery").start();
    }

    private static LinkedHashSet<String> sentSignatures(Context context) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        try {
            JSONArray array = new JSONArray(prefs(context).getString(SENT, "[]"));
            for (int i = 0; i < array.length(); i++) result.add(array.getString(i));
        } catch (Exception invalid) {
            android.util.Log.w("Haiagaru", "Unable to read sent diagnostics");
        }
        return result;
    }

    static String signature(JSONObject item) throws Exception {
        String report = item.getString("report");
        // Keep the version, error and stack. A later occurrence only changes the report timestamp.
        if ("Crash".equals(item.getString("type"))) {
            int end = report.indexOf('\n', "Haiagaru crash log\nTime: ".length());
            if (end >= 0 && report.startsWith("Haiagaru crash log\nTime: ")) {
                report = report.substring(end + 1);
            }
        }
        return android.util.Base64.encodeToString(MessageDigest.getInstance("SHA-256")
                .digest(report.getBytes(StandardCharsets.UTF_8)), android.util.Base64.NO_WRAP);
    }

    private static boolean deleteLocalCopy(Context context, String name, String address) {
        if (!name.matches("chmate-(?:crash|anr)-[0-9-]+[.]txt") || address.isEmpty()) return true;
        Uri uri = Uri.parse(address);
        try {
            if (Build.VERSION.SDK_INT >= 29 && "content".equals(uri.getScheme()) && "media".equals(uri.getAuthority())
                    && uri.getPath() != null && uri.getPath().matches("/external[^/]*/downloads/[0-9]+")) {
                String[] columns = {MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.RELATIVE_PATH};
                try (Cursor row = context.getContentResolver().query(uri, columns, null, null, null)) {
                    if (row == null) return false;
                    if (!row.moveToFirst()) return true;
                    String path = Environment.DIRECTORY_DOWNLOADS + "/Haiagaru";
                    if (!name.equals(row.getString(0))
                            || !(path.equals(row.getString(1)) || (path + "/").equals(row.getString(1)))) {
                        return true;
                    }
                }
                return context.getContentResolver().delete(uri, null, null) > 0;
            } else if ("file".equals(uri.getScheme())) {
                File logs = new File(android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS), "Haiagaru");
                File expected = new File(logs, name);
                if (expected.getAbsolutePath().equals(uri.getPath())) return !expected.exists() || expected.delete();
            }
            return true;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean send(byte[] contents) throws Exception {
        HttpURLConnection request = connect(new URL(ENDPOINT));
        try {
            request.setRequestMethod("POST");
            request.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            request.setDoOutput(true);
            request.setFixedLengthStreamingMode(contents.length);
            try (java.io.OutputStream stream = request.getOutputStream()) { stream.write(contents); }
            if (request.getResponseCode() == 302 || request.getResponseCode() == 303) {
                URL redirected = new URL(request.getHeaderField("Location"));
                if (!"https".equals(redirected.getProtocol()) || redirected.getUserInfo() != null
                        || redirected.getPort() != -1 || !"script.googleusercontent.com".equals(redirected.getHost()))
                    return false;
                HttpURLConnection result = connect(redirected);
                try { return accepted(result, contents); } finally { result.disconnect(); }
            }
            return accepted(request, contents);
        } finally { request.disconnect(); }
    }

    private static HttpURLConnection connect(URL url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(12000);
        connection.setInstanceFollowRedirects(false);
        return connection;
    }

    private static boolean accepted(HttpURLConnection response, byte[] sent) throws Exception {
        if (response.getResponseCode() != 200) return false;
        try (InputStream input = response.getInputStream()) {
            JSONObject result = new JSONObject(new String(read(input, 2048), StandardCharsets.UTF_8));
            return result.optBoolean("ok") && new JSONObject(new String(sent, StandardCharsets.UTF_8))
                    .getString("id").equals(result.optString("id"));
        }
    }

    private static byte[] read(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        for (int count; (count = input.read(buffer)) != -1;) {
            if (out.size() + count > limit) throw new IOException("Report exceeds size limit");
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private CrashReportDelivery() {}
}
