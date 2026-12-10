/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosToolkit.java
// Java / Android API 26+ / Native Media Toolkit, Local WebView Toolkit Bridge & Resumable Batch Export Queue

package app.zaxor.extension.photos;

import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
public final class PhotosToolkit {

    public static final String KEY_EXPORT_QUEUE_JSON = "photos_toolkit_export_queue_json";
    public static final String KEY_QUEUE_PAUSED = "photos_toolkit_queue_paused";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_PAUSED = "PAUSED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    public static final class ExportItem {
        public final String id;
        public final String uri;
        public final String displayName;
        public String status;
        public long bytesTotal;
        public long bytesDone;
        public String error;

        public ExportItem(String id, String uri, String displayName, String status,
                          long bytesTotal, long bytesDone, String error) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName;
            this.status = status;
            this.bytesTotal = bytesTotal;
            this.bytesDone = bytesDone;
            this.error = error;
        }
    }

    private static final List<ExportItem> QUEUE = new ArrayList<>();
    private static boolean loaded = false;

    private PhotosToolkit() {
    }

    public static synchronized void ensureLoaded() {
        if (loaded) return;
        QUEUE.clear();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            String raw = sp.getString(KEY_EXPORT_QUEUE_JSON, "");
            if (raw != null && !raw.isEmpty()) {
                try {
                    JSONArray arr = new JSONArray(raw);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o == null) continue;
                        String id = o.optString("id", "");
                        String uri = o.optString("uri", "");
                        String name = o.optString("name", "media");
                        String st = o.optString("status", STATUS_PENDING);
                        long total = o.optLong("bytesTotal", 0L);
                        long done = o.optLong("bytesDone", 0L);
                        String err = o.optString("error", "");
                        if (!id.isEmpty() && !uri.isEmpty()) {
                            if (STATUS_RUNNING.equals(st)) st = STATUS_PAUSED;
                            QUEUE.add(new ExportItem(id, uri, name, st, total, done, err));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        loaded = true;
    }

    public static synchronized void resetForTesting() {
        QUEUE.clear();
        loaded = false;
    }

    public static boolean isQueuePaused() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        return sp != null && sp.getBoolean(KEY_QUEUE_PAUSED, false);
    }

    public static synchronized ExportItem enqueueExport(String uri, String displayName, long bytesTotal) {
        if (uri == null || uri.trim().isEmpty()) return null;
        ensureLoaded();
        String id = UUID.randomUUID().toString().substring(0, 8);
        String name = (displayName == null || displayName.trim().isEmpty()) ? "export_" + id : displayName.trim();
        ExportItem item = new ExportItem(id, uri.trim(), name,
                isQueuePaused() ? STATUS_PAUSED : STATUS_PENDING, Math.max(0L, bytesTotal), 0L, "");
        QUEUE.add(item);
        persistQueue();
        return item;
    }

    public static synchronized void pauseQueue() {
        ensureLoaded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_QUEUE_PAUSED, true).apply();
        for (ExportItem item : QUEUE) {
            if (STATUS_PENDING.equals(item.status) || STATUS_RUNNING.equals(item.status)) {
                item.status = STATUS_PAUSED;
            }
        }
        persistQueue();
    }

    public static synchronized void resumeQueue() {
        ensureLoaded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_QUEUE_PAUSED, false).apply();
        for (ExportItem item : QUEUE) {
            if (STATUS_PAUSED.equals(item.status)) {
                item.status = STATUS_PENDING;
            }
        }
        persistQueue();
    }

    public static synchronized int retryFailed() {
        ensureLoaded();
        int retried = 0;
        for (ExportItem item : QUEUE) {
            if (STATUS_FAILED.equals(item.status)) {
                item.status = isQueuePaused() ? STATUS_PAUSED : STATUS_PENDING;
                item.error = "";
                retried++;
            }
        }
        if (retried > 0) persistQueue();
        return retried;
    }

    public static synchronized int clearCompleted() {
        ensureLoaded();
        int before = QUEUE.size();
        QUEUE.removeIf(item -> STATUS_COMPLETED.equals(item.status));
        int removed = before - QUEUE.size();
        if (removed > 0) persistQueue();
        return removed;
    }

    public static synchronized void clearAll() {
        QUEUE.clear();
        loaded = true;
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(KEY_EXPORT_QUEUE_JSON).putBoolean(KEY_QUEUE_PAUSED, false).apply();
        }
    }

    public static synchronized List<ExportItem> getQueueSnapshot() {
        ensureLoaded();
        List<ExportItem> copy = new ArrayList<>(QUEUE.size());
        for (ExportItem item : QUEUE) {
            copy.add(new ExportItem(item.id, item.uri, item.displayName, item.status,
                    item.bytesTotal, item.bytesDone, item.error));
        }
        return Collections.unmodifiableList(copy);
    }

    public static synchronized boolean markItemProgress(String id, long bytesDone, String newStatus, String error) {
        ensureLoaded();
        for (ExportItem item : QUEUE) {
            if (item.id.equals(id)) {
                item.bytesDone = Math.max(0L, bytesDone);
                if (newStatus != null) item.status = newStatus;
                if (error != null) item.error = error;
                persistQueue();
                return true;
            }
        }
        return false;
    }

    public static synchronized int countByStatus(String status) {
        ensureLoaded();
        int count = 0;
        for (ExportItem item : QUEUE) {
            if (status.equals(item.status)) count++;
        }
        return count;
    }

    public static synchronized String exportQueueJson() {
        ensureLoaded();
        JSONArray arr = new JSONArray();
        try {
            for (ExportItem item : QUEUE) {
                JSONObject o = new JSONObject();
                o.put("id", item.id);
                o.put("uri", item.uri);
                o.put("name", item.displayName);
                o.put("status", item.status);
                o.put("bytesTotal", item.bytesTotal);
                o.put("bytesDone", item.bytesDone);
                o.put("error", item.error != null ? item.error : "");
                arr.put(o);
            }
        } catch (Throwable ignored) {
        }
        return arr.toString();
    }

    private static void persistQueue() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().putString(KEY_EXPORT_QUEUE_JSON, exportQueueJson()).apply();
        }
    }

    public static String buildLocalToolkitHtml(boolean isVi) {
        String title = isVi ? "Bộ công cụ Photos X0R" : "Photos X0R Media Toolkit";
        String sub = isVi ? "Hàng đợi xuất hàng loạt có thể tạm dừng & khôi phục" : "Resumable Batch Export Queue & Native Bridge";
        return "<!doctype html><html lang='" + (isVi ? "vi" : "en") + "' dir='auto'><head><meta charset='utf-8'/>"
                + "<title>" + title + "</title>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'/>"
                + "<style>body{margin:0;padding:16px;background:#0b0e14;color:#eef2ff;font-family:sans-serif;}"
                + ".card{background:#141a24;border:1px solid #263145;border-radius:14px;padding:14px;margin-bottom:12px;}"
                + "h2{margin:0 0 6px;font-size:18px;}p{margin:0;color:#9aa7bd;font-size:13px;}"
                + "button{background:#1d4ed8;color:#fff;border:0;border-radius:10px;padding:10px 14px;min-height:48px;margin:6px 6px 0 0;font-weight:600;}"
                + "pre{white-space:pre-wrap;font-size:12px;color:#b8d4ff;}</style></head><body>"
                + "<div class='card'><h2>" + title + "</h2><p>" + sub + "</p>"
                + "<div><button onclick='refresh()'>Refresh</button>"
                + "<button onclick='PhotosToolkitBridge.pauseQueue();refresh()'>Pause</button>"
                + "<button onclick='PhotosToolkitBridge.resumeQueue();refresh()'>Resume</button>"
                + "<button onclick='PhotosToolkitBridge.clearCompleted();refresh()'>Clear Done</button></div></div>"
                + "<div class='card'><pre id='out' aria-live='polite'>Loading...</pre></div>"
                + "<script>function refresh(){if(window.PhotosToolkitBridge){"
                + "document.getElementById('out').textContent=PhotosToolkitBridge.getStatusJson()+'\\n\\n'+PhotosToolkitBridge.getQueueJson();"
                + "}}refresh();</script></body></html>";
    }

    /** Safe local-only @JavascriptInterface bridge for the WebView Toolkit. */
    public static final class WebBridge {
        @JavascriptInterface
        public String getStatusJson() {
            try {
                JSONObject o = new JSONObject();
                o.put("active", PhotosSettings.isFeatureActive(PhotosPatchFeature.PHOTOS_TOOLKIT));
                o.put("paused", isQueuePaused());
                o.put("pending", countByStatus(STATUS_PENDING));
                o.put("completed", countByStatus(STATUS_COMPLETED));
                o.put("failed", countByStatus(STATUS_FAILED));
                return o.toString();
            } catch (Throwable e) {
                return "{}";
            }
        }

        @JavascriptInterface
        public String getQueueJson() {
            return exportQueueJson();
        }

        @JavascriptInterface
        public void pauseQueue() {
            PhotosToolkit.pauseQueue();
        }

        @JavascriptInterface
        public void resumeQueue() {
            PhotosToolkit.resumeQueue();
        }

        @JavascriptInterface
        public int retryFailed() {
            return PhotosToolkit.retryFailed();
        }

        @JavascriptInterface
        public int clearCompleted() {
            return PhotosToolkit.clearCompleted();
        }
    }
}
