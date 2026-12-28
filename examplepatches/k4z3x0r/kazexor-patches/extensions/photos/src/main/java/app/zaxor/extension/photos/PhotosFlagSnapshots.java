/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Saves the flag values seen in Photos, compares two moments, and restores only the user's own overrides.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.util.AtomicFile;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import app.zaxor.aurora.AuroraFlagLabStore;

final class PhotosFlagSnapshots {

    static final int MAX_SNAPSHOTS = 10;
    private static final int LINES_SHOWN = 60;

    /** Everything needed to compare, plus the overrides needed to restore. */
    static final class Snapshot {
        final TreeMap<String, String> values = new TreeMap<>();
        final TreeMap<String, String[]> overrides = new TreeMap<>(); // key -> value, source, kind
    }

    private PhotosFlagSnapshots() {
    }

    static Snapshot of(List<AuroraFlagLabStore.FlagEntry> flags) {
        Snapshot s = new Snapshot();
        for (AuroraFlagLabStore.FlagEntry f : flags) {
            s.values.put(f.key, f.effectiveValue);
            if (f.modified) s.overrides.put(f.key, new String[]{f.overrideValue, f.source, f.kind.name()});
        }
        return s;
    }

    static String toJson(Snapshot s) throws JSONException {
        JSONObject overrides = new JSONObject();
        for (Map.Entry<String, String[]> e : s.overrides.entrySet()) {
            overrides.put(e.getKey(), new JSONObject().put("value", e.getValue()[0])
                    .put("source", e.getValue()[1]).put("kind", e.getValue()[2]));
        }
        return new JSONObject().put("version", 1).put("values", new JSONObject(s.values))
                .put("overrides", overrides).toString();
    }

    static Snapshot fromJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        if (root.getInt("version") != 1) throw new JSONException("Unknown snapshot version");
        Snapshot s = new Snapshot();
        JSONObject values = root.getJSONObject("values");
        for (Iterator<String> it = values.keys(); it.hasNext(); ) {
            String key = it.next();
            s.values.put(key, values.getString(key));
        }
        JSONObject overrides = root.getJSONObject("overrides");
        for (Iterator<String> it = overrides.keys(); it.hasNext(); ) {
            String key = it.next();
            JSONObject o = overrides.getJSONObject(key);
            AuroraFlagLabStore.ValueKind.valueOf(o.getString("kind"));
            s.overrides.put(key, new String[]{o.getString("value"), o.getString("source"), o.getString("kind")});
        }
        return s;
    }

    /**
     * "~" changed, "-" is gone, "+" appeared, in that order. Photos registers flags only when it first reads them,
     * so dozens of "+" lines are normal and must not bury a value that really changed.
     */
    static List<String> diff(Map<String, String> before, Map<String, String> after) {
        List<String> lines = new ArrayList<>();
        List<String> gone = new ArrayList<>();
        List<String> added = new ArrayList<>();
        TreeMap<String, String> all = new TreeMap<>(before);
        all.putAll(after);
        for (String key : all.keySet()) {
            String a = before.get(key);
            String b = after.get(key);
            if (a == null) added.add("+ " + key + " = " + b);
            else if (b == null) gone.add("- " + key + " = " + a);
            else if (!a.equals(b)) lines.add("~ " + key + ": " + a + " \u2192 " + b);
        }
        lines.addAll(gone);
        lines.addAll(added);
        return lines;
    }

    private static File directory(Context ctx) throws IOException {
        File dir = new File(ctx.getNoBackupFilesDir(), "kx-flag-snapshots");
        if (!dir.isDirectory() && !dir.mkdir() && !dir.isDirectory()) throw new IOException("No snapshot directory");
        return dir;
    }

    /** Newest first; the file name is the time it was saved. */
    static List<File> list(File dir) {
        File[] files = dir.listFiles((d, name) -> name.matches("\\d{13}\\.json"));
        List<File> found = files == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(files));
        Collections.sort(found, (a, b) -> b.getName().compareTo(a.getName()));
        return found;
    }

    private static Snapshot current(Activity activity) {
        AuroraFlagLabStore.scanHostSharedPrefs(activity, PhotosPhenotypeLab.APP_ID);
        return of(AuroraFlagLabStore.listFlags(activity, PhotosPhenotypeLab.APP_ID, null));
    }

    private static void save(File dir, Snapshot s) throws IOException, JSONException {
        AtomicFile file = new AtomicFile(new File(dir, System.currentTimeMillis() + ".json"));
        FileOutputStream out = file.startWrite();
        try {
            out.write(toJson(s).getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
        } catch (IOException | JSONException | RuntimeException e) {
            file.failWrite(out);
            throw e;
        }
        List<File> all = list(dir);
        for (int i = MAX_SNAPSHOTS; i < all.size(); i++) all.get(i).delete();
    }

    private static Snapshot read(File file) throws IOException, JSONException {
        return fromJson(new String(new AtomicFile(file).readFully(), StandardCharsets.UTF_8));
    }

    private interface Work {
        Runnable run() throws Exception;
    }

    /** Files and preferences are read off the main thread; the returned step then updates the screen. */
    private static void async(Activity activity, Work work) {
        new Thread(() -> {
            Runnable next;
            try {
                next = work.run();
            } catch (Exception e) {
                PhotosLogger.warn("Flag snapshot failed", e);
                next = () -> toast(activity, PhotosI18n.t("Could not use this snapshot", "Không dùng được bản lưu này"));
            }
            final Runnable ui = next;
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) ui.run();
            });
        }).start();
    }

    private static void toast(Activity activity, String text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }

    static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        async(activity, () -> {
            List<File> files = list(directory(activity));
            return () -> showList(activity, files);
        });
    }

    private static void showList(Activity activity, List<File> files) {
        SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String[] labels = new String[files.size() + 1];
        labels[0] = PhotosI18n.t("Save current flags", "Lưu trạng thái cờ hiện tại");
        for (int i = 0; i < files.size(); i++) {
            labels[i + 1] = date.format(new Date(Long.parseLong(files.get(i).getName().substring(0, 13))));
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Flag snapshots", "Bản lưu trạng thái cờ"),
                PhotosI18n.t("Keeps the latest 10 on this phone", "Giữ 10 bản mới nhất trên máy"),
                labels, which -> {
                    if (which > 0) {
                        compare(activity, files.get(which - 1), labels[which]);
                        return;
                    }
                    async(activity, () -> {
                        Snapshot now = current(activity);
                        save(directory(activity), now);
                        return () -> toast(activity, now.values.size()
                                + PhotosI18n.t(" flags saved", " cờ đã lưu"));
                    });
                });
    }

    private static void compare(Activity activity, File file, String when) {
        async(activity, () -> {
            Snapshot saved = read(file);
            List<String> lines = diff(saved.values, current(activity).values);
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < Math.min(LINES_SHOWN, lines.size()); i++) text.append(lines.get(i)).append('\n');
            if (lines.size() > LINES_SHOWN) {
                text.append('+').append(lines.size() - LINES_SHOWN).append(PhotosI18n.t(" more", " mục nữa"));
            }
            if (lines.isEmpty()) text.append(PhotosI18n.t("Nothing changed", "Không có gì thay đổi"));
            return () -> PhotosAuroraModal.showMessage(activity, when,
                    lines.size() + PhotosI18n.t(" changes since this snapshot", " thay đổi từ lúc lưu"),
                    text.toString(), true,
                    PhotosI18n.t("Restore my overrides", "Khôi phục cờ tôi đã sửa") + " (" + saved.overrides.size() + ")",
                    () -> restore(activity, saved),
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
        });
    }

    /** Server values stay untouched: writing back old ones would undo updates Google has sent since. */
    private static void restore(Activity activity, Snapshot saved) {
        async(activity, () -> {
            save(directory(activity), current(activity));
            AuroraFlagLabStore.clearAllOverrides(activity, PhotosPhenotypeLab.APP_ID);
            for (Map.Entry<String, String[]> e : saved.overrides.entrySet()) {
                String[] o = e.getValue();
                AuroraFlagLabStore.setOverride(activity, PhotosPhenotypeLab.APP_ID, e.getKey(), o[0], o[1],
                        AuroraFlagLabStore.ValueKind.valueOf(o[2]));
            }
            PhotosHooks.recordHit("flag_snapshot_restore");
            return () -> toast(activity, PhotosI18n.t("Restored. Close and reopen Photos to apply.",
                    "Đã khôi phục. Đóng rồi mở lại Photos để áp dụng."));
        });
    }
}
