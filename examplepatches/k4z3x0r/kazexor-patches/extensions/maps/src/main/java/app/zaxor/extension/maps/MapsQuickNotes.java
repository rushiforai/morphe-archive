/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.InputFilter;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 100% offline Quick Waypoint & Place Notes Vault (zero Google account needed).
 * Stores up to 100 tagged GPS pins in a dedicated device-private SharedPreferences file
 * ("zaxor_maps_quick_notes", strictly isolated from portable JSON settings backups).
 * Protected against MapsAppLock / MapsPrivacyShield bypass via FLAG_SECURE & automatic dismissal.
 */
public final class MapsQuickNotes {
    public static final String KEY_QUICK_NOTES_JSON = "quick_notes_vault_json";
    private static final String PREFS_NAME = "zaxor_maps_quick_notes";
    public static final int MAX_NOTES = 100;
    public static final int MAX_VAULT_JSON_CHARS = 131_072; // 128 KB JSON parse ceiling
    public static final int MAX_TITLE_LEN = 64;
    public static final int MAX_BODY_LEN = 240;

    public static final String[] TAGS = {"Pin", "Fuel", "Parking", "Hazard", "Favorite"};

    private static final Object VAULT_LOCK = new Object();
    private static WeakReference<AlertDialog> activeDialog = new WeakReference<>(null);

    public static final class Note {
        public final long id;
        public final String tag;
        public final String title;
        public final String body;
        public final double lat;
        public final double lng;

        public Note(long id, String tag, String title, String body, double lat, double lng) {
            this.id = id;
            this.tag = normalizeTag(tag);
            this.title = sanitize(title, MAX_TITLE_LEN);
            this.body = sanitize(body, MAX_BODY_LEN);
            this.lat = lat;
            this.lng = lng;
        }
    }

    private MapsQuickNotes() {}

    public static boolean isEnabled() {
        return ZaxorMapsPrefs.quickNotesPatched() && !ZaxorMapsPrefs.isMasterPaused();
    }

    public static void dismissDialogs() {
        AlertDialog dlg = activeDialog.get();
        activeDialog = new WeakReference<>(null);
        if (dlg != null) {
            try {
                if (dlg.isShowing()) dlg.dismiss();
            } catch (Throwable ignored) {}
        }
    }

    private static void showTracked(Activity activity, AlertDialog dlg) {
        dismissDialogs();
        MapsWindowSecurity.secureDialog(activity, dlg);
        activeDialog = new WeakReference<>(dlg);
        dlg.show();
    }

    private static SharedPreferences vaultPrefs(Context ctx) {
        Context appCtx = ctx.getApplicationContext();
        return (appCtx != null ? appCtx : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String normalizeTag(String raw) {
        if (raw != null) {
            for (String t : TAGS) {
                if (t.equalsIgnoreCase(raw.trim())) return t;
            }
        }
        return "Pin";
    }

    /**
     * Strips ISO control chars, Unicode FORMAT / Bidi / line-separator spoofing chars,
     * parentheses (geo URI safety), and dangling high UTF-16 surrogates.
     */
    public static String sanitize(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(Math.min(trimmed.length(), maxLen));
        for (int i = 0; i < trimmed.length() && sb.length() < maxLen; i++) {
            char c = trimmed.charAt(i);
            if (Character.isISOControl(c)
                    || Character.getType(c) == Character.FORMAT
                    || c == '\u2028' || c == '\u2029'
                    || c == '(' || c == ')') {
                continue;
            }
            sb.append(c);
        }
        if (sb.length() > 0 && Character.isHighSurrogate(sb.charAt(sb.length() - 1))) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString().trim();
    }

    public static String serialize(List<Note> notes) {
        JSONArray arr = new JSONArray();
        if (notes != null) {
            int limit = Math.min(notes.size(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                Note n = notes.get(i);
                if (n == null || !MapsParkingSpot.isValidLatLng(n.lat, n.lng)) continue;
                String cleanTitle = sanitize(n.title, MAX_TITLE_LEN);
                if (cleanTitle.isEmpty()) continue;
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", n.id);
                    o.put("tag", normalizeTag(n.tag));
                    o.put("title", cleanTitle);
                    o.put("body", sanitize(n.body, MAX_BODY_LEN));
                    o.put("lat", n.lat);
                    o.put("lng", n.lng);
                    arr.put(o);
                } catch (Throwable ignored) {}
            }
        }
        return arr.toString();
    }

    public static List<Note> parse(String raw) {
        if (raw == null || raw.length() > MAX_VAULT_JSON_CHARS || raw.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<Note> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                long id = o.optLong("id", i + 1L);
                String tag = o.optString("tag", "Pin");
                String cleanTitle = sanitize(o.optString("title", ""), MAX_TITLE_LEN);
                if (cleanTitle.isEmpty()) continue;
                String body = o.optString("body", "");
                out.add(new Note(id, tag, cleanTitle, body, lat, lng));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static List<Note> loadAll(Context ctx) {
        if (ctx == null) return Collections.emptyList();
        synchronized (VAULT_LOCK) {
            String raw = vaultPrefs(ctx).getString(KEY_QUICK_NOTES_JSON, "");
            if (raw == null || raw.isEmpty()) {
                // One-time transparent read from legacy shared prefs if upgraded in-place.
                String legacy = ZaxorMapsPrefs.prefs(ctx).getString(KEY_QUICK_NOTES_JSON, "");
                if (legacy != null && !legacy.isEmpty()) {
                    vaultPrefs(ctx).edit().putString(KEY_QUICK_NOTES_JSON, legacy).commit();
                    ZaxorMapsPrefs.prefs(ctx).edit().remove(KEY_QUICK_NOTES_JSON).commit();
                    raw = legacy;
                }
            }
            return parse(raw);
        }
    }

    public static int count(Context ctx) {
        return loadAll(ctx).size();
    }

    public static boolean addNote(Context ctx, String tag, String title, String body, double lat, double lng) {
        if (ctx == null || !MapsParkingSpot.isValidLatLng(lat, lng)) return false;
        String cleanTitle = sanitize(title, MAX_TITLE_LEN);
        if (cleanTitle.isEmpty()) return false;
        synchronized (VAULT_LOCK) {
            List<Note> list = new ArrayList<>(loadAll(ctx));
            long nextId = System.currentTimeMillis();
            for (Note existing : list) {
                if (existing.id >= nextId) nextId = existing.id + 1L;
            }
            list.add(0, new Note(nextId, tag, cleanTitle, body, lat, lng));
            while (list.size() > MAX_NOTES) list.remove(list.size() - 1);
            vaultPrefs(ctx).edit().putString(KEY_QUICK_NOTES_JSON, serialize(list)).commit();
            ZaxorMapsPrefs.recordHit("quick_notes.saved");
            return true;
        }
    }

    public static void deleteNote(Context ctx, long id) {
        if (ctx == null) return;
        synchronized (VAULT_LOCK) {
            List<Note> list = new ArrayList<>(loadAll(ctx));
            for (int i = list.size() - 1; i >= 0; i--) {
                if (list.get(i).id == id) list.remove(i);
            }
            vaultPrefs(ctx).edit().putString(KEY_QUICK_NOTES_JSON, serialize(list)).commit();
        }
    }

    public static void clearAll(Context ctx) {
        if (ctx == null) return;
        synchronized (VAULT_LOCK) {
            vaultPrefs(ctx).edit().remove(KEY_QUICK_NOTES_JSON).commit();
            ZaxorMapsPrefs.prefs(ctx).edit().remove(KEY_QUICK_NOTES_JSON).commit();
        }
    }

    public static void showAddDialog(final Activity activity, final double lat, final double lng, final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity) || !isEnabled()) {
            return;
        }
        if (!MapsParkingSpot.isValidLatLng(lat, lng)) return;
        boolean vi = MapsI18n.isVietnamese(activity);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, pad / 2);

        final Spinner tagSpinner = new Spinner(activity);
        String[] displayTags = vi
                ? new String[] {"Ghim (Pin)", "Trạm xăng (Fuel)", "Bãi đỗ xe (Parking)", "Cảnh báo (Hazard)", "Yêu thích (Favorite)"}
                : TAGS;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, displayTags);
        tagSpinner.setAdapter(adapter);
        box.addView(tagSpinner);

        final EditText titleInput = new EditText(activity);
        titleInput.setHint(vi ? "Tên địa điểm (VD: Trạm xăng, Quán ngon...)" : "Waypoint title (e.g. Fuel stop, Checkpoint...)");
        titleInput.setSingleLine(true);
        titleInput.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_TITLE_LEN)});
        box.addView(titleInput);

        final EditText bodyInput = new EditText(activity);
        bodyInput.setHint(vi ? "Ghi chú riêng tư (tùy chọn)..." : "Private note (optional)...");
        bodyInput.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_BODY_LEN)});
        box.addView(bodyInput);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Lưu điểm đánh dấu ngoại tuyến" : "Save offline waypoint note")
                .setMessage(String.format(Locale.US, "%.6f, %.6f", lat, lng))
                .setView(box)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    int selIdx = tagSpinner.getSelectedItemPosition();
                    String chosenTag = (selIdx >= 0 && selIdx < TAGS.length) ? TAGS[selIdx] : "Pin";
                    String cleanTitle = sanitize(titleInput.getText().toString(), MAX_TITLE_LEN);
                    if (cleanTitle.isEmpty()) {
                        cleanTitle = String.format(Locale.US, "Pin %.4f, %.4f", lat, lng);
                    }
                    if (addNote(activity, chosenTag, cleanTitle, bodyInput.getText().toString(), lat, lng)) {
                        Toast.makeText(activity, vi ? "Đã lưu điểm ngoại tuyến!" : "Waypoint saved offline!", Toast.LENGTH_SHORT).show();
                        if (onSaved != null) onSaved.run();
                    }
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .create();
        showTracked(activity, dlg);
    }

    public static void showVaultDialog(final Activity activity, final double[] currentCoords, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity) || !isEnabled()) {
            return;
        }
        boolean vi = MapsI18n.isVietnamese(activity);
        final List<Note> notes = loadAll(activity);
        List<String> labels = new ArrayList<>();
        final boolean hasAddRow = currentCoords != null && currentCoords.length == 2
                && MapsParkingSpot.isValidLatLng(currentCoords[0], currentCoords[1]);
        if (hasAddRow) {
            labels.add(vi ? "+ Lưu vị trí hiện tại làm điểm đánh dấu" : "+ Save current location as waypoint");
        }
        for (Note n : notes) {
            String coords = String.format(Locale.US, "%.5f, %.5f", n.lat, n.lng);
            labels.add("[" + n.tag + "] " + n.title + (n.body.isEmpty() ? "" : (" — " + n.body)) + " (" + coords + ")");
        }
        final int clearRowIdx;
        if (!notes.isEmpty()) {
            clearRowIdx = labels.size();
            labels.add(vi ? "Xóa toàn bộ điểm đánh dấu…" : "Clear all saved waypoints…");
        } else {
            clearRowIdx = -1;
        }
        if (labels.isEmpty()) {
            Toast.makeText(activity,
                    vi ? "Chưa có điểm nào — hãy bật GPS hoặc lưu từ HUD" : "No saved waypoints yet — acquire GPS to save",
                    Toast.LENGTH_LONG).show();
            return;
        }
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Sổ điểm đánh dấu ngoại tuyến (" + notes.size() + ")" : "Offline Waypoint Notes (" + notes.size() + ")")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    if (hasAddRow && which == 0) {
                        showAddDialog(activity, currentCoords[0], currentCoords[1], onChanged);
                        return;
                    }
                    if (clearRowIdx >= 0 && which == clearRowIdx) {
                        confirmClearAll(activity, onChanged);
                        return;
                    }
                    int idx = hasAddRow ? (which - 1) : which;
                    if (idx >= 0 && idx < notes.size()) {
                        showNoteActions(activity, notes.get(idx), onChanged);
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        showTracked(activity, dlg);
    }

    private static void confirmClearAll(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity)) {
            return;
        }
        boolean vi = MapsI18n.isVietnamese(activity);
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Xóa toàn bộ điểm đánh dấu?" : "Clear all waypoints?")
                .setMessage(vi
                        ? "Tất cả điểm đánh dấu & ghi chú ngoại tuyến trên máy sẽ bị xóa vĩnh viễn."
                        : "All offline waypoints and private notes on this device will be permanently deleted.")
                .setPositiveButton(vi ? "Xóa hết" : "Clear all", (d, w) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    clearAll(activity);
                    Toast.makeText(activity, vi ? "Đã xóa toàn bộ điểm đánh dấu" : "All waypoints cleared", Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .create();
        showTracked(activity, dlg);
    }

    private static void showNoteActions(final Activity activity, final Note note, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity) || !isEnabled() || note == null) {
            return;
        }
        boolean vi = MapsI18n.isVietnamese(activity);
        String[] actions = {
                vi ? "Mở & dẫn đường trên Maps" : "Open & navigate on Maps",
                vi ? "Sao chép tọa độ" : "Copy coordinates",
                vi ? "Xóa điểm đánh dấu này" : "Delete waypoint"
        };
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(note.title)
                .setItems(actions, (d, which) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    if (which == 0) {
                        String q = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                                note.lat, note.lng, note.lat, note.lng, Uri.encode(note.title));
                        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(q));
                        i.setPackage(activity.getPackageName());
                        try { activity.startActivity(i); } catch (Throwable ignored) {}
                    } else if (which == 1) {
                        try {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                String coords = String.format(Locale.US, "%.6f, %.6f", note.lat, note.lng);
                                ClipData clip = ClipData.newPlainText("Zaxor Waypoint", note.title + ": " + coords);
                                if (Build.VERSION.SDK_INT >= 24) {
                                    PersistableBundle extras = new PersistableBundle();
                                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                    clip.getDescription().setExtras(extras);
                                }
                                cm.setPrimaryClip(clip);
                                Toast.makeText(activity, vi ? "Đã sao chép tọa độ" : "Coordinates copied", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) {}
                    } else if (which == 2) {
                        deleteNote(activity, note.id);
                        if (onChanged != null) onChanged.run();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        showTracked(activity, dlg);
    }
}
