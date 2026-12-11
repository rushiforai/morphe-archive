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
import android.net.Uri;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 100% offline GPX Waypoint Importer & Quick geo: Launcher.
 * Uses a strict O(N) linear scanner (zero XML/XXE risk, zero polynomial ReDoS risk, zero network calls).
 */
public final class MapsGpxImporter {
    private static final int MAX_WAYPOINTS = 100;
    private static final int MAX_INPUT_CHARS = 512_000;
    private static final int MAX_TAG_HEADER_CHARS = 512;
    private static final int MAX_BODY_SCAN_CHARS = 4_096;

    public static final class Waypoint {
        public final String name;
        public final double lat;
        public final double lng;

        public Waypoint(String name, double lat, double lng) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
        }
    }

    private static volatile java.lang.ref.WeakReference<AlertDialog> activeDialog;

    private MapsGpxImporter() {}

    public static void dismissDialog() {
        java.lang.ref.WeakReference<AlertDialog> ref = activeDialog;
        activeDialog = null;
        AlertDialog d = ref != null ? ref.get() : null;
        if (d != null) {
            try { if (d.isShowing()) d.dismiss(); } catch (Throwable ignored) {}
        }
    }

    private static String sanitizeName(String raw, String fallback) {
        if (raw == null) return fallback;
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), 64));
        for (int i = 0; i < raw.length() && sb.length() < 64; i++) {
            char c = raw.charAt(i);
            if (c == '(' || c == ')' || Character.isISOControl(c) || Character.isSurrogate(c)
                    || Character.getType(c) == Character.FORMAT) {
                continue;
            }
            sb.append(c);
        }
        String clean = sb.toString().trim().replaceAll("\\s+", " ");
        return clean.isEmpty() ? fallback : clean;
    }

    /** Strict O(N) pure-JVM GPX waypoint parser (XXE-free, ReDoS-free, handles lat/lon in any order). */
    public static List<Waypoint> parseWaypoints(String rawXml) {
        return parseWaypoints(rawXml, MAX_WAYPOINTS);
    }

    static List<Waypoint> parseWaypoints(String rawXml, int maxWaypoints) {
        List<Waypoint> out = new ArrayList<>();
        if (rawXml == null || rawXml.isEmpty() || maxWaypoints <= 0) return out;
        String safe = rawXml.length() > MAX_INPUT_CHARS ? rawXml.substring(0, MAX_INPUT_CHARS) : rawXml;
        String lower = safe.toLowerCase(Locale.ROOT);
        int len = safe.length();
        int pos = 0;
        int idx = 0;

        while (pos < len && out.size() < maxWaypoints) {
            int start = lower.indexOf('<', pos);
            if (start < 0) break;
            String tagName;
            if (lower.startsWith("<wpt", start)) {
                tagName = "wpt";
            } else if (lower.startsWith("<trkpt", start)) {
                tagName = "trkpt";
            } else if (lower.startsWith("<rtept", start)) {
                tagName = "rtept";
            } else {
                pos = start + 1;
                continue;
            }

            int afterTag = start + 1 + tagName.length();
            if (afterTag >= len || !isTagDelimiter(safe.charAt(afterTag))) {
                pos = afterTag;
                continue;
            }

            int tagEnd = lower.indexOf('>', afterTag);
            if (tagEnd < 0) break;
            if (tagEnd - start > MAX_TAG_HEADER_CHARS) {
                pos = tagEnd + 1;
                continue;
            }

            boolean selfClosing = tagEnd > afterTag && safe.charAt(tagEnd - 1) == '/';
            String attrs = safe.substring(afterTag, selfClosing ? tagEnd - 1 : tagEnd);
            String attrsLower = lower.substring(afterTag, selfClosing ? tagEnd - 1 : tagEnd);
            String latStr = extractAttr(attrs, attrsLower, "lat");
            String lonStr = extractAttr(attrs, attrsLower, "lon");

            int nextPos = tagEnd + 1;
            if (latStr == null || lonStr == null) {
                pos = nextPos;
                continue;
            }
            String body = null;
            if (!selfClosing) {
                String closeTag = "</" + tagName + ">";
                int closeSearchEnd = Math.min(len, nextPos + MAX_BODY_SCAN_CHARS + closeTag.length());
                int relClose = lower.substring(nextPos, closeSearchEnd).indexOf(closeTag);
                if (relClose >= 0) {
                    int closeIdx = nextPos + relClose;
                    body = safe.substring(nextPos, closeIdx);
                    nextPos = closeIdx + closeTag.length();
                }
            }
            pos = nextPos;
            try {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lonStr);
                if (!Double.isFinite(lat) || !Double.isFinite(lng)) continue;
                if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) continue;
                idx++;
                String name = "WP " + idx;
                if (body != null && !body.isEmpty()) {
                    String extracted = extractNameTag(body);
                    if (extracted != null) {
                        name = sanitizeName(extracted, name);
                    }
                }
                out.add(new Waypoint(name, lat, lng));
            } catch (NumberFormatException ignored) {}
        }
        return out;
    }

    private static boolean isTagDelimiter(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '>' || c == '/';
    }

    private static String extractAttr(String attrs, String attrsLower, String key) {
        int search = 0;
        int kLen = key.length();
        while (search < attrsLower.length()) {
            int i = attrsLower.indexOf(key, search);
            if (i < 0) return null;
            if (i > 0 && !Character.isWhitespace(attrsLower.charAt(i - 1))) {
                search = i + kLen;
                continue;
            }
            int p = i + kLen;
            while (p < attrs.length() && Character.isWhitespace(attrs.charAt(p))) p++;
            if (p >= attrs.length() || attrs.charAt(p) != '=') {
                search = p;
                continue;
            }
            p++;
            while (p < attrs.length() && Character.isWhitespace(attrs.charAt(p))) p++;
            if (p >= attrs.length()) return null;
            char q = attrs.charAt(p);
            if (q != '"' && q != '\'') {
                search = p;
                continue;
            }
            int end = attrs.indexOf(q, p + 1);
            if (end < 0) return null;
            return attrs.substring(p + 1, end).trim();
        }
        return null;
    }

    private static String extractNameTag(String body) {
        String lower = body.toLowerCase(Locale.ROOT);
        int open = lower.indexOf("<name>");
        if (open < 0) return null;
        int contentStart = open + 6;
        int close = lower.indexOf("</name>", contentStart);
        if (close < 0) return null;
        String raw = body.substring(contentStart, close).trim();
        if (raw.startsWith("<![CDATA[") && raw.endsWith("]]>")) {
            raw = raw.substring(9, raw.length() - 3);
        }
        return raw;
    }

    public static void showImportDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        dismissDialog();
        EditText input = new EditText(activity);
        input.setHint(MapsI18n.t(activity, "Dán nội dung file .GPX (<wpt lat=\"...\" lon=\"...\">)...",
                "Paste .GPX content (<wpt lat=\"...\" lon=\"...\">)..."));
        input.setMinLines(4);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_INPUT_CHARS)});
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData clip = cm.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
                    String clipText = clip.getItemAt(0).getText().toString();
                    if (clipText.length() > MAX_INPUT_CHARS) {
                        clipText = clipText.substring(0, MAX_INPUT_CHARS);
                    }
                    String clipLower = clipText.toLowerCase(Locale.ROOT);
                    if (clipLower.contains("<wpt") || clipLower.contains("<trkpt") || clipLower.contains("<rtept")) {
                        input.setText(clipText);
                    }
                }
            }
        } catch (Throwable ignored) {}

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Nhập điểm tọa độ GPX ngoại tuyến", "Offline GPX Waypoint Importer"))
                .setView(input)
                .setPositiveButton(MapsI18n.t(activity, "Đọc điểm GPX", "Parse Waypoints"), (d, w) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    String raw = input.getText().toString();
                    List<Waypoint> probed = parseWaypoints(raw, MAX_WAYPOINTS + 1);
                    boolean truncatedByCount = probed.size() > MAX_WAYPOINTS;
                    List<Waypoint> wps = truncatedByCount ? probed.subList(0, MAX_WAYPOINTS) : probed;
                    if (wps.isEmpty()) {
                        Toast.makeText(activity,
                                MapsI18n.t(activity, "Không tìm thấy thẻ <wpt> / <trkpt> / <rtept> hợp lệ", "No valid <wpt>/<trkpt>/<rtept> waypoints found"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (raw.length() >= MAX_INPUT_CHARS || truncatedByCount) {
                        Toast.makeText(activity,
                                MapsI18n.t(activity, "Đã giới hạn ở " + wps.size() + " điểm tọa độ đầu tiên", "Showing first " + wps.size() + " waypoints (limit reached)"),
                                Toast.LENGTH_SHORT).show();
                    }
                    showWaypointPicker(activity, wps);
                })
                .setNegativeButton(MapsI18n.t(activity, "Hủy", "Cancel"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dialog);
        activeDialog = new java.lang.ref.WeakReference<>(dialog);
        dialog.show();
    }

    private static void showWaypointPicker(final Activity activity, final List<Waypoint> wps) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        dismissDialog();
        String[] labels = new String[wps.size()];
        for (int i = 0; i < wps.size(); i++) {
            Waypoint wp = wps.get(i);
            labels[i] = String.format(Locale.US, "%s (%.5f, %.5f)", wp.name, wp.lat, wp.lng);
        }
        AlertDialog picker = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Chọn điểm mở trên bản đồ (" + wps.size() + ")", "Open Waypoint on Map (" + wps.size() + ")"))
                .setItems(labels, (d, which) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    Waypoint wp = wps.get(which);
                    String uri = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                            wp.lat, wp.lng, wp.lat, wp.lng, Uri.encode(wp.name));
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    intent.setPackage(activity.getPackageName());
                    try {
                        activity.startActivity(intent);
                        ZaxorMapsPrefs.recordHit("gpx_importer.opened");
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, picker);
        activeDialog = new java.lang.ref.WeakReference<>(picker);
        picker.show();
    }
}
