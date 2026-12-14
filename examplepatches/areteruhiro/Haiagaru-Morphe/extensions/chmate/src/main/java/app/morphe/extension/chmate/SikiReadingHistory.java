package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.util.JsonReader;
import android.util.JsonToken;
import android.widget.Toast;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

final class SikiReadingHistory {
    private static final int MAX_BYTES = 8 * 1024 * 1024;
    static final class Entry {
        final String url, title;
        final long updated;
        Entry(String url, String title, long updated) {
            this.url = url;
            this.title = title;
            this.updated = updated;
        }
    }

    static List<Entry> read(InputStream input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = input.read(buffer)) != -1) {
            if (n > MAX_BYTES - bytes.size()) throw invalid();
            bytes.write(buffer, 0, n);
        }
        List<Entry> entries = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        try (JsonReader reader = new JsonReader(new InputStreamReader(
                new ByteArrayInputStream(bytes.toByteArray()), StandardCharsets.UTF_8.newDecoder()))) {
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                if (!keys.add(key)) throw invalid();
                switch (key) {
                    case "format":
                        if (!"siki-haiagaru-reading-history".equals(reader.nextString())) throw invalid();
                        break;
                    case "version":
                        if (reader.peek() != JsonToken.NUMBER || reader.nextInt() != 1) throw invalid();
                        break;
                    case "entries":
                        reader.beginArray();
                        while (reader.hasNext()) {
                            if (entries.size() >= 10000) throw invalid();
                            entries.add(entry(reader));
                        }
                        reader.endArray();
                        break;
                    default: throw invalid();
                }
            }
            reader.endObject();
            if (keys.size() != 3 || reader.peek() != JsonToken.END_DOCUMENT) throw invalid();
        } catch (IllegalArgumentException | IllegalStateException error) {
            throw invalid();
        }
        Collections.sort(entries, (a,b) -> Long.compare(b.updated, a.updated));
        return entries;
    }

    private static Entry entry(JsonReader reader) throws IOException {
        String url = null, title = null;
        long updated = -1;
        reader.beginObject();
        while (reader.hasNext()) {
            switch (reader.nextName()) {
                case "url":
                    if (url != null || reader.peek() != JsonToken.STRING) throw invalid();
                    url = reader.nextString();
                    if (url.length() > 2048) throw invalid();
                    if (!publicUrl(url)) throw invalid();
                    break;
                case "title":
                    if (title != null || reader.peek() != JsonToken.STRING) throw invalid();
                    title = reader.nextString();
                    if (title.codePointCount(0, title.length()) > 512) throw invalid();
                    break;
                case "updatedAtMs":
                    if (updated != -1 || reader.peek() != JsonToken.NUMBER) throw invalid();
                    updated = reader.nextLong();
                    if (updated < 0 || updated > 253402300799999L) throw invalid();
                    break;
                default: throw invalid();
            }
        }
        reader.endObject();
        if (url == null || title == null || updated < 0) throw invalid();
        return new Entry(url, title, updated);
    }

    private static boolean publicUrl(String url) {
        if (url == null || url.length() > 2048) return false;
        URI uri;
        try { uri = URI.create(url); } catch (IllegalArgumentException invalid) { return false; }
        String host = uri.getHost();
        return ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                && host != null && host.length() <= 253 && host.matches("(?i)(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?[.])+[a-z](?:[a-z0-9-]{0,61}[a-z0-9])")
                && !host.matches("(?i).*[.](localhost|local|internal)")
                && uri.getRawUserInfo() == null && uri.getPort() == -1
                && uri.getRawQuery() == null && uri.getRawFragment() == null
                && uri.getRawPath().length() >= 2;
    }

    static void export(Activity activity, Uri destination) throws Exception {
        if (!"content".equals(destination.getScheme())) throw new IOException("保存先を選択してください");
        byte[] data = snapshot(activity);
        try (OutputStream out = activity.getContentResolver().openOutputStream(destination, "wt")) {
            if (out == null) throw new IOException("保存先を開けません");
            out.write(data);
        }
    }

    static byte[] snapshot(android.content.Context activity) throws Exception {
        String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Set<String> seen = new HashSet<>();
        try (android.database.sqlite.SQLiteDatabase db = android.database.sqlite.SQLiteDatabase.openDatabase(
                     activity.getDatabasePath("roidon.sqlite").getPath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
             android.database.Cursor rows = db.rawQuery("SELECT t.name,t.created,substr(t.title,1,512),t.access,b.server "
                     + "FROM bookmarks t LEFT JOIN boards b ON b.name=t.name WHERE t.access>0 AND t.created>0 "
                     + "ORDER BY t.access DESC LIMIT 10000", null);
             android.util.JsonWriter writer = new android.util.JsonWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8))) {
            writer.beginObject().name("format").value("siki-haiagaru-reading-history")
                    .name("version").value(1).name("entries").beginArray();
            while (rows.moveToNext()) {
                String url = RefreshTargetHistory.url(activity, version, rows.getString(0), rows.getLong(1), rows.getString(4));
                if (url != null && url.contains("127.0.0.1")) url = SiteBoardGateway.get(activity).originalUrl(url);
                if (!publicUrl(url) || !seen.add(url)) continue;
                long access = rows.getLong(3);
                if (access < 10000000000L) access *= 1000;
                writer.beginObject().name("url").value(url).name("title").value(rows.isNull(2) ? "" : rows.getString(2))
                        .name("updatedAtMs").value(access).endObject();
                if (bytes.size() > MAX_BYTES) throw new IOException("閲覧履歴が8 MiBを超えました");
            }
            writer.endArray().endObject();
        }
        if (bytes.size() > MAX_BYTES) throw new IOException("閲覧履歴が8 MiBを超えました");
        return bytes.toByteArray();
    }

    static String digest(byte[] data) throws Exception {
        byte[] value = MessageDigest.getInstance("SHA-256").digest(data);
        StringBuilder hex = new StringBuilder(value.length * 2);
        for (byte b : value) hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        return hex.toString();
    }

    private static IOException invalid() {
        return new IOException("対応するSiki閲覧履歴の交換ファイルを選択してください。");
    }

    static void show(Activity activity, List<Entry> entries) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        String[] labels = new String[entries.size()];
        for (int i = 0; i < labels.length; i++) {
            Entry e = entries.get(i);
            labels[i] = e.title.isEmpty() ? e.url : e.title + "\n" + Uri.parse(e.url).getHost();
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity).setTitle("Sikiの閲覧履歴（試験中）");
        if (entries.isEmpty()) dialog.setMessage("閲覧履歴はありません。");
        else dialog.setItems(labels, (d,i) -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(entries.get(i).url))
                        .setPackage(activity.getPackageName()));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(activity, "このURLをChMateで開けませんでした", Toast.LENGTH_LONG).show();
            }
            activity.finish();
        });
        dialog.setNegativeButton("閉じる", (d,i) -> activity.finish())
                .setOnCancelListener(d -> activity.finish()).show();
    }
}
