package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.AtomicFile;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;

import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Keeps local advances separate from the merged history used by older sync clients. */
final class SikiSyncOrigins {
    static final String SENT = "origin-sent.v1.json";
    static final String RECEIVED = "origin-received.v1.json";
    private static final String STATE = "origin-state.v1.json";
    private static final java.util.concurrent.Executor HISTORY_READER =
            java.util.concurrent.Executors.newSingleThreadExecutor(runnable -> {
                Thread worker = new Thread(runnable, "Haiagaru-Siki-History");
                worker.setDaemon(true);
                return worker;
            });

    private SikiSyncOrigins() {}

    static final class Local {
        final String device;
        final byte[] data;
        Local(String device, byte[] data) { this.device = device; this.data = data; }
    }

    private static File file(Context context, String name) {
        return new File(new File(context.getNoBackupFilesDir(), "siki-mega-sync"), name);
    }

    private static Map<String, SikiSyncSnapshot.Entry> readRows(byte[] data) throws IOException {
        Map<String, SikiSyncSnapshot.Entry> rows = new HashMap<>();
        SikiSyncSnapshot.collect(rows, SikiSyncSnapshot.read(new ByteArrayInputStream(data)));
        return rows;
    }

    private static byte[] jsonBytes(JSONObject document) {
        return document.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static SikiSyncSnapshot.Entry highWater(SikiSyncSnapshot.Entry old, SikiSyncSnapshot.Entry row) {
        if (old == null) return row;
        return new SikiSyncSnapshot.Entry(row.url, row.title.isEmpty() ? old.title : row.title,
                Math.max(row.lastOpenedAtMs, old.lastOpenedAtMs), Math.max(row.bookmarkStar, old.bookmarkStar),
                Math.max(row.readCount, old.readCount), Math.max(row.positionUpdatedAtMs, old.positionUpdatedAtMs));
    }

    private static void accumulate(Map<String, SikiSyncSnapshot.Entry> target,
                                   Collection<SikiSyncSnapshot.Entry> rows) {
        for (SikiSyncSnapshot.Entry row : rows) {
            String key = SikiSyncSnapshot.identity(row.url);
            if (key != null) target.put(key, highWater(target.get(key), row));
        }
    }

    static Local beforeImport(Context context, byte[] localBytes,
                              Collection<SikiSyncSnapshot.Entry> incoming, long lastLegacySync) throws Exception {
        return beforeImport(context, localBytes, incoming, java.util.Collections.emptyList(), lastLegacySync);
    }

    static Local beforeImport(Context context, byte[] localBytes,
                              Collection<SikiSyncSnapshot.Entry> incoming,
                              Collection<SikiSyncSnapshot.Entry> previousPhoneUploads,
                              long lastLegacySync) throws Exception {
        AtomicFile atomic = new AtomicFile(file(context, STATE));
        Map<String, SikiSyncSnapshot.Entry> baseline = new HashMap<>();
        Map<String, SikiSyncSnapshot.Entry> own = new HashMap<>();
        boolean initialized = atomic.getBaseFile().isFile() || new File(atomic.getBaseFile().getPath() + ".bak").isFile();
        int stateVersion = 1;
        String device;
        if (initialized) {
            if (atomic.getBaseFile().length() > SikiSyncSnapshot.MAX_BYTES * 2L + 4096)
                throw new IOException("同期元記録が上限を超えています");
            JSONObject state = new JSONObject(new String(atomic.readFully(), StandardCharsets.UTF_8));
            stateVersion = state.optInt("version", 1);
            if (stateVersion < 1 || stateVersion > 2) throw new IOException("同期元記録のバージョンが不正です");
            device = state.getString("device");
            if (!device.matches("[a-f0-9]{32}")) throw new IOException("同期端末識別子が不正です");
            baseline = readRows(jsonBytes(state.getJSONObject("baseline")));
            own = readRows(jsonBytes(state.getJSONObject("own")));
        } else {
            device = UUID.randomUUID().toString().replace("-", "");
        }
        // Older ChMate releases uploaded a merged snapshot whose four-hex suffix
        // identifies the phone uploader. Recover that already-sent history once
        // when upgrading to explicit per-device origin files.
        if (stateVersion < 2) accumulate(own, previousPhoneUploads);
        Map<String, SikiSyncSnapshot.Entry> local = readRows(localBytes);
        Map<String, SikiSyncSnapshot.Entry> known = new HashMap<>(baseline);
        accumulate(known, incoming);
        // Compare each native row to the shared high-water mark. This records phone
        // advances without echoing imported values, including on a first sync with
        // no remote file yet.
        for (Map.Entry<String, SikiSyncSnapshot.Entry> item : local.entrySet()) {
            SikiSyncSnapshot.Entry row = item.getValue(), before = known.get(item.getKey());
            // A legacy sync timestamp is a fallback baseline only when no matching
            // shared row exists. It must not hide new phone-side stars/read counts
            // when a thread's last-open time itself did not change.
            if (!initialized && lastLegacySync > 0 && before == null
                    && row.lastOpenedAtMs <= lastLegacySync) continue;
            long knownOpened = before == null ? 0 : before.lastOpenedAtMs;
            long opened = row.lastOpenedAtMs > knownOpened
                    && (lastLegacySync <= 0 || row.lastOpenedAtMs > lastLegacySync)
                    ? row.lastOpenedAtMs : 0;
            int star = row.bookmarkStar > (before == null ? 0 : before.bookmarkStar) ? row.bookmarkStar : 0;
            int read = row.readCount > (before == null ? -1 : before.readCount) ? row.readCount : -1;
            if (opened == 0 && star == 0 && read < 0) continue;
            SikiSyncSnapshot.Entry delta = new SikiSyncSnapshot.Entry(row.url, row.title, opened, star,
                    read, read >= 0 ? row.positionUpdatedAtMs : 0);
            own.put(item.getKey(), highWater(own.get(item.getKey()), delta));
        }
        // Commit the prospective baseline before changing ChMate's native DB.
        // A retry after a partially applied download cannot classify that data as phone-originated.
        accumulate(baseline, local.values());
        accumulate(baseline, incoming);
        byte[] ownData = SikiSyncSnapshot.encode(new ArrayList<>(own.values()));
        byte[] baselineData = SikiSyncSnapshot.encode(new ArrayList<>(baseline.values()));
        JSONObject state = new JSONObject().put("version", 2).put("device", device)
                .put("baseline", new JSONObject(new String(baselineData, StandardCharsets.UTF_8)))
                .put("own", new JSONObject(new String(ownData, StandardCharsets.UTF_8)));
        byte[] data = jsonBytes(state);
        if (data.length > SikiSyncSnapshot.MAX_BYTES * 2L + 4096) throw new IOException("同期元記録が上限を超えています");
        save(context, STATE, data);
        return new Local(device, ownData);
    }

    static void save(Context context, String name, byte[] data) throws IOException {
        File destination = file(context, name);
        File parent = destination.getParentFile();
        if (parent == null || (!parent.isDirectory() && !parent.mkdirs()))
            throw new IOException("同期元記録を保存できません");
        AtomicFile atomic = new AtomicFile(destination);
        FileOutputStream stream = atomic.startWrite();
        try { stream.write(data); atomic.finishWrite(stream); }
        catch (IOException | RuntimeException error) { atomic.failWrite(stream); throw error; }
    }

    static byte[] combine(Collection<SikiSyncSnapshot.Entry> entries) throws IOException {
        Map<String, SikiSyncSnapshot.Entry> rows = new HashMap<>();
        accumulate(rows, entries);
        return SikiSyncSnapshot.encode(new ArrayList<>(rows.values()));
    }

    static void show(Activity activity, String name, String heading) {
        Context context = activity.getApplicationContext();
        HISTORY_READER.execute(() -> {
            try {
                File source = file(context, name);
                List<SikiSyncSnapshot.Entry> rows = loadHistory(source);
                long updatedAt = source.lastModified();
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed())
                        showHistory(activity, heading, rows, updatedAt);
                });
            } catch (Exception error) {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed())
                        Toast.makeText(activity, "同期元の記録を読み込めませんでした", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private static List<SikiSyncSnapshot.Entry> loadHistory(File source) throws IOException {
        final List<SikiSyncSnapshot.Entry> entries;
        if (source.isFile() || new File(source.getPath() + ".bak").isFile()) {
            if (source.length() > SikiSyncSnapshot.MAX_BYTES) throw new IOException();
            entries = SikiSyncSnapshot.read(new ByteArrayInputStream(new AtomicFile(source).readFully()));
        } else entries = new ArrayList<>();
        entries.sort(RECENT_FIRST);
        return entries;
    }

    private static final Comparator<SikiSyncSnapshot.Entry> RECENT_FIRST =
            Comparator.comparingLong((SikiSyncSnapshot.Entry entry) ->
                    Math.max(entry.lastOpenedAtMs, entry.positionUpdatedAtMs)).reversed();

    private static void showHistory(Activity activity, String heading, List<SikiSyncSnapshot.Entry> entries,
                                    long updatedAt) {
        Comparator<SikiSyncSnapshot.Entry> nameOrder = Comparator.comparing(
                (SikiSyncSnapshot.Entry e) -> e.title.isEmpty() ? e.url : e.title,
                java.text.Collator.getInstance());
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad, pad, 0);
        TextView summary = new TextView(activity);
        summary.setText(updatedAt > 0 ? "記録更新 " + java.text.DateFormat.getDateTimeInstance()
                .format(new java.util.Date(updatedAt)) : "更新後の同期記録はまだありません");
        content.addView(summary);
        EditText search = new EditText(activity);
        search.setHint("スレ名・板URLを検索");
        search.setSingleLine(true);
        content.addView(search);
        Button mode = new Button(activity);
        mode.setText("板で表示");
        content.addView(mode);
        Button order = new Button(activity);
        order.setText("新しい順");
        content.addView(order);
        TextView count = new TextView(activity);
        content.addView(count);
        ListView list = new ListView(activity);
        content.addView(list, new LinearLayout.LayoutParams(-1, pad * 20));
        List<String> targets = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, labels);
        list.setAdapter(adapter);
        boolean[] boards = {false};
        Runnable refresh = () -> {
            String query = search.getText().toString().toLowerCase(Locale.ROOT);
            targets.clear();
            labels.clear();
            java.util.LinkedHashSet<String> unique = new java.util.LinkedHashSet<>();
            for (SikiSyncSnapshot.Entry row : entries) {
                String board = boardUrl(row.url);
                String title = row.title.isEmpty() ? row.url : row.title;
                if (!(title + " " + row.url + " " + board).toLowerCase(Locale.ROOT).contains(query)) continue;
                if (boards[0]) {
                    if (board.isEmpty() || !unique.add(board)) continue;
                    labels.add(board);
                    targets.add(board);
                } else {
                    String details = (row.bookmarkStar > 0 ? "  ★" + row.bookmarkStar : "")
                            + (row.readCount >= 0 ? "  既読 " + row.readCount : "");
                    labels.add(title + details + "\n" + row.url);
                    targets.add(row.url);
                }
            }
            count.setText(labels.size() + (boards[0] ? "板" : "スレ"));
            adapter.notifyDataSetChanged();
        };
        boolean[] byName = {false};
        order.setOnClickListener(v -> {
            byName[0] = !byName[0];
            order.setText(byName[0] ? "名前順" : "新しい順");
            entries.sort(byName[0] ? nameOrder : RECENT_FIRST);
            refresh.run();
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { refresh.run(); }
            public void afterTextChanged(Editable s) {}
        });
        mode.setOnClickListener(v -> {
            boards[0] = !boards[0];
            mode.setText(boards[0] ? "スレで表示" : "板で表示");
            refresh.run();
        });
        list.setOnItemClickListener((parent, view, position, id) -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(targets.get(position)))
                        .setPackage(activity.getPackageName()));
            } catch (RuntimeException unavailable) {
                Toast.makeText(activity, "ChMateで開けませんでした", Toast.LENGTH_SHORT).show();
            }
        });
        refresh.run();
        new AlertDialog.Builder(activity).setTitle(heading + "（" + entries.size() + "スレ）")
                .setView(content).setNegativeButton("閉じる", null).show();
    }

    private static String boardUrl(String url) {
        try {
            java.net.URI uri = java.net.URI.create(url);
            String[] parts = uri.getPath().split("/");
            int boardParts = parts[1].equals("bbs") ? 2 : 1;
            StringBuilder result = new StringBuilder(uri.getScheme()).append("://").append(uri.getHost()).append("/");
            for (int i = 3; i < 3 + boardParts; i++) result.append(parts[i]).append("/");
            return result.toString();
        } catch (RuntimeException invalid) { return ""; }
    }
}
