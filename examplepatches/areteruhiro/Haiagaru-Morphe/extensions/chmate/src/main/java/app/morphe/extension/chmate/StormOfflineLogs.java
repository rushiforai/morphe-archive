package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.text.Html;
import android.util.AtomicFile;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Keeps the original bytes independently of the native parser for other boards. */
final class StormOfflineLogs {
    private static final Executor IO = Executors.newSingleThreadExecutor();
    private static final Charset EUC_JP = Charset.forName("EUC-JP");
    private static final Charset MS932 = Charset.forName("MS932");
    private static final int PAGE_SIZE = 40;

    private StormOfflineLogs() {}

    static File directory(Context context) {
        return new File(context.getFilesDir(), "haiagaru-storm-logs");
    }

    static File save(Context context, String key, String url, String title, int state,
                     long opened, int star, int read, int count, int cached, boolean numbered,
                     Set<Integer> aa, Set<Integer> plain, Set<Integer> writing, Set<Integer> localNg,
                     Map<Integer, JSONArray> marks) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(
                (key + "\n" + (url == null ? "" : url)).getBytes(StandardCharsets.UTF_8));
        StringBuilder stem = new StringBuilder();
        for (byte value : digest) {
            stem.append(Character.forDigit((value >>> 4) & 15, 16));
            stem.append(Character.forDigit(value & 15, 16));
        }
        File root = directory(context);
        if (!root.isDirectory() && !root.mkdirs()) throw new IOException("Stormログの保存先を作成できません");
        File dat = new File(root, stem + ".dat");
        File metadata = new File(root, stem + ".json");
        JSONObject existing = metadata.isFile() ? read(metadata) : null;
        JSONObject info = existing == null ? new JSONObject() : existing;
        info.put("source", key).put("url", url).put("title", title).put("state", state)
                .put("opened", Math.max(opened, info.optLong("opened")))
                .put("star", Math.max(star, info.optInt("star")))
                .put("read", Math.max(read, info.optInt("read")))
                .put("count", Math.max(count, info.optInt("count")));
        if (cached >= info.optInt("cached")) info.put("cached", cached).put("numbered", numbered);
        mergeNumbers(info, "aa", aa);
        mergeNumbers(info, "plain", plain);
        mergeNumbers(info, "writing", writing);
        mergeNumbers(info, "localNg", localNg);
        JSONObject responseMarks = info.optJSONObject("marks");
        if (responseMarks == null) responseMarks = new JSONObject();
        for (Map.Entry<Integer, JSONArray> mark : marks.entrySet())
            responseMarks.put(String.valueOf(mark.getKey()), mark.getValue());
        info.put("marks", responseMarks);
        AtomicFile file = new AtomicFile(metadata);
        FileOutputStream output = file.startWrite();
        try {
            output.write(info.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (Exception failure) {
            file.failWrite(output);
            throw failure;
        }
        return dat;
    }

    private static void mergeNumbers(JSONObject row, String name, Set<Integer> incoming) throws Exception {
        if (incoming.isEmpty()) return;
        java.util.TreeSet<Integer> numbers = new java.util.TreeSet<>(incoming);
        JSONArray old = row.optJSONArray(name);
        if (old != null) for (int i = 0; i < old.length(); i++) numbers.add(old.getInt(i));
        row.put(name, new JSONArray(numbers));
    }

    static BufferedReader reader(InputStream raw, Charset fallback) throws IOException {
        BufferedInputStream input = new BufferedInputStream(raw);
        try {
            byte[] prefix = new byte[8192];
            input.mark(prefix.length + 1);
            int length = 0;
            while (length < prefix.length) {
                int count = input.read(prefix, length, prefix.length - length);
                if (count < 0) break;
                length += count;
            }
            input.reset();
            boolean utf8 = !StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(prefix, 0, length),
                    CharBuffer.allocate(length), length < prefix.length).isError();
            return new BufferedReader(new InputStreamReader(input, utf8 ? StandardCharsets.UTF_8 : fallback));
        } catch (IOException failed) {
            input.close();
            throw failed;
        }
    }

    static void addSettings(LinearLayout parent, Activity activity) {
        Button button = new Button(activity);
        button.setText("Stormから復元したスレログ");
        button.setOnClickListener(view -> show(activity, 0));
        parent.addView(button);
    }

    private static JSONObject read(File metadata) throws Exception {
        if (metadata.length() > 8 * 1024 * 1024) throw new IOException("Stormログ情報が大きすぎます");
        return new JSONObject(new String(new AtomicFile(metadata).readFully(), StandardCharsets.UTF_8));
    }

    private static void show(Activity activity, int offset) {
        IO.execute(() -> {
            try {
                File[] files = directory(activity).listFiles((dir, name) -> name.matches("[0-9a-f]{64}[.]json"));
                List<File> ordered = new ArrayList<>();
                if (files != null) Collections.addAll(ordered, files);
                Collections.sort(ordered, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                int end = Math.min(ordered.size(), offset + PAGE_SIZE);
                List<File> page = ordered.subList(Math.min(offset, end), end);
                List<JSONObject> entries = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                for (File item : page) {
                    JSONObject row = read(item);
                    entries.add(row);
                    String title = row.optString("title");
                    String source = row.optString("source");
                    labels.add((title.isEmpty() ? source : plain(title)) + "\n"
                            + source + "  " + stateLabel(row.optInt("state")));
                }
                if (end < ordered.size()) labels.add("次の" + PAGE_SIZE + "件");
                activity.runOnUiThread(() -> {
                    if (!alive(activity)) return;
                    HaiagaruDialog.Builder dialog = new HaiagaruDialog.Builder(activity).setTitle("Stormから復元したスレログ")
                            .setNegativeButton(offset == 0 ? "閉じる" : "先頭へ", offset == 0 ? null : (d, w) -> show(activity, 0));
                    if (labels.isEmpty()) dialog.setMessage("保存ログはありません。");
                    else dialog.setItems(labels.toArray(new String[0]), (d, i) -> {
                        if (i == page.size()) show(activity, end);
                        else showThread(activity, page.get(i), entries.get(i), 0, offset);
                    });
                    dialog.show();
                });
            } catch (Exception failure) { toast(activity, "Stormの保存ログを読み込めませんでした"); }
        });
    }

    private static void showThread(Activity activity, File metadata, JSONObject info, int offset, int listOffset) {
        IO.execute(() -> {
            try {
                File file = new File(metadata.getParentFile(), metadata.getName().replaceFirst("[.]json$", ".dat"));
                boolean numbered = info.optBoolean("numbered");
                int count = 0;
                List<String> posts = new ArrayList<>();
                if (file.isFile() && file.length() <= StormBackup.MAX_DAT_BYTES) {
                    String source = info.optString("source");
                    try (BufferedReader reader = reader(new FileInputStream(file),
                            source.startsWith("shitaraba/") ? EUC_JP : MS932)) {
                        String line;
                        while ((line = reader.readLine()) != null && count < offset + PAGE_SIZE + 1) {
                            int pos = count++;
                            if (pos < offset || posts.size() >= PAGE_SIZE) continue;
                            String[] fields = line.split("<>", -1);
                            int start = numbered ? 1 : 0;
                            if (fields.length < start + 4) continue;
                            String number = numbered ? fields[0] : Integer.toString(pos + 1);
                            posts.add(number + "  " + plain(fields[start]) + "\n" + plain(fields[start + 2])
                                    + "\n" + plain(fields[start + 3]));
                        }
                    }
                }
                boolean more = count > offset + PAGE_SIZE;
                activity.runOnUiThread(() -> {
                    if (!alive(activity)) return;
                    ScrollView scroll = new ScrollView(activity);
                    LinearLayout body = new LinearLayout(activity);
                    body.setOrientation(LinearLayout.VERTICAL);
                    scroll.addView(body);
                    addText(body, stateLabel(info.optInt("state")) + "  既読 " + info.optInt("read")
                            + "／" + info.optInt("count") + "レス"
                            + (posts.isEmpty() ? "\nバックアップに本文がありません。" : ""));
                    for (String post : posts) addText(body, post);
                    HaiagaruDialog.Builder dialog = new HaiagaruDialog.Builder(activity)
                            .setTitle(info.optString("title", info.optString("source"))).setView(scroll)
                            .setNegativeButton("一覧", (d, w) -> show(activity, listOffset));
                    if (offset > 0) dialog.setNeutralButton("前へ", (d, w) -> showThread(activity, metadata, info, offset - PAGE_SIZE, listOffset));
                    if (more) dialog.setPositiveButton("次へ", (d, w) -> showThread(activity, metadata, info, offset + PAGE_SIZE, listOffset));
                    dialog.show();
                });
            } catch (Exception failure) { toast(activity, "Stormのスレ本文を読み込めませんでした"); }
        });
    }

    private static String stateLabel(int state) {
        if (state == 1) return "DAT落ち";
        if (state == 2) return "削除済み";
        return state == 0 ? "" : "状態 " + state;
    }

    private static String plain(String text) { return Html.fromHtml(text).toString(); }

    private static void addText(LinearLayout body, String text) {
        TextView line = new TextView(body.getContext());
        int padding = (int) (12 * body.getResources().getDisplayMetrics().density);
        line.setPadding(padding, padding / 2, padding, padding / 2);
        line.setTextIsSelectable(true);
        line.setText(text);
        body.addView(line);
    }

    private static boolean alive(Activity activity) { return !activity.isFinishing() && !activity.isDestroyed(); }

    private static void toast(Activity activity, String message) {
        activity.runOnUiThread(() -> { if (alive(activity)) Toast.makeText(activity, message, Toast.LENGTH_LONG).show(); });
    }
}
