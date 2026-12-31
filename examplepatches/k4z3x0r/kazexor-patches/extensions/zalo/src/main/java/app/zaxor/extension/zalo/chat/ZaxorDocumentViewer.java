/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Routes supported document attachments (PDF, plain text, Markdown, JSON, XML, CSV, HTML)
 * from Zalo's {@code openFile()} into KazeXor's built-in {@link ZaxorDocumentViewerActivity}.
 * Always returns {@code false} on unsupported types, disabled state, or errors so Zalo
 * cleanly falls back to an external viewer.
 */
public final class ZaxorDocumentViewer {
    private static final String TAG = "ZaxorDocViewer";
    static final String EXTRA_URI = "zaxor_doc_uri";
    static final String EXTRA_MIME = "zaxor_doc_mime";
    static final String EXTRA_NAME = "zaxor_doc_name";

    private ZaxorDocumentViewer() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.OPEN_DOCUMENTS_IN_APP, true);
    }

    public static boolean tryOpenInApp(Context context, Intent intent) {
        if (context == null || intent == null || !isEnabled(context)) return false;
        Uri uri = intent.getData();
        if (uri == null) return false;

        String mime = resolveMime(context, uri, intent.getType());
        String name = resolveDisplayName(context, uri);
        if (!isSupportedDocument(mime, name)) return false;

        try {
            Intent viewer = new Intent(context, ZaxorDocumentViewerActivity.class);
            viewer.putExtra(EXTRA_URI, uri);
            viewer.putExtra(EXTRA_MIME, mime);
            viewer.putExtra(EXTRA_NAME, name);
            viewer.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!(context instanceof android.app.Activity)) {
                viewer.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(viewer);
            return true;
        } catch (Throwable err) {
            ZaxorLog.w(Patch.OPEN_DOCUMENTS_IN_APP, TAG, "In-app viewer failed; falling back to external app", err);
            return false;
        }
    }

    static boolean isSupportedDocument(String mime, String name) {
        String m = mime != null ? mime.toLowerCase(Locale.ROOT) : "";
        String n = name != null ? name.toLowerCase(Locale.ROOT) : "";
        if ("application/pdf".equals(m) || n.endsWith(".pdf")) return true;
        if ("text/html".equals(m) || n.endsWith(".html") || n.endsWith(".htm")) return true;
        return m.startsWith("text/")
            || "application/json".equals(m)
            || "application/xml".equals(m)
            || n.endsWith(".txt")
            || n.endsWith(".md")
            || n.endsWith(".json")
            || n.endsWith(".xml")
            || n.endsWith(".csv")
            || n.endsWith(".log");
    }

    private static String resolveMime(Context context, Uri uri, String fallbackMime) {
        try {
            ContentResolver cr = context.getContentResolver();
            String detected = cr != null ? cr.getType(uri) : null;
            if (detected != null && !detected.isEmpty()) return detected;
        } catch (Throwable ignored) { }
        return fallbackMime != null ? fallbackMime : "";
    }

    private static String resolveDisplayName(Context context, Uri uri) {
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            String last = uri.getLastPathSegment();
            if (last != null) return last;
        }
        try (Cursor c = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (Throwable ignored) { }
        String seg = uri.getLastPathSegment();
        return seg != null ? seg : "Document";
    }
}
