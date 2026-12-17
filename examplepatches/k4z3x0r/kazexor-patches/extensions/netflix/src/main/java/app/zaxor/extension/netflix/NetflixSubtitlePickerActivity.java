/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitlePickerActivity.java
// Java / Android API 26+ / Scoped-storage SAF Document Picker bridge for external .srt/.vtt subtitles

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Translucent, non-exported Storage Access Framework (SAF) picker Activity that loads a local
 * {@code .srt} or {@code .vtt} subtitle file into {@link NetflixExternalSubtitles} without
 * requiring any runtime storage permissions (Android 9–16 Scoped Storage compliant).
 */
@SuppressWarnings("unused")
public final class NetflixSubtitlePickerActivity extends Activity {

    private static final int REQ_PICK_SUBTITLE = 9182;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NetflixSettings.init(this);
        if (NetflixAppLock.isLocked() || !NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            finish();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "application/x-subrip",
                    "text/vtt",
                    "text/plain",
                    "application/octet-stream",
            });
            startActivityForResult(intent, REQ_PICK_SUBTITLE);
        } catch (Throwable t) {
            NetflixLogger.error("SAF subtitle picker launch failed", t);
            Toast.makeText(this,
                    NetflixI18n.t("Không mở được trình chọn file hệ thống.", "Could not open system file picker."),
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_SUBTITLE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            new Thread(() -> {
                if (!app.zaxor.aurora.ExternalDocument.accepts(this, uri)) {
                    runOnUiThread(this::finish);
                    return;
                }
                String label = resolveDisplayName(uri);
                String raw = readBoundedSubtitleText(uri);
                java.util.List<NetflixExternalSubtitles.Cue> cues = null;
                try {
                    if (raw != null) cues = NetflixExternalSubtitles.parse(raw);
                } catch (RuntimeException malformed) {
                    // Không đưa tên hoặc nội dung tài liệu vào nhật ký.
                }
                final java.util.List<NetflixExternalSubtitles.Cue> parsed = cues;
                runOnUiThread(() -> completeLoad(label, parsed));
            }, "Subtitle-import").start();
            return;
        }
        finish();
    }

    private void completeLoad(String label, java.util.List<NetflixExternalSubtitles.Cue> parsed) {
        if (isFinishing() || isDestroyed()) return;
        if (!NetflixAppLock.isLocked() && NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            String message;
            if (parsed == null) {
                message = NetflixI18n.t("Không đọc được phụ đề hoặc tệp vượt 2 MiB.", "Cannot read subtitles or file exceeds 2 MiB.");
            } else if (parsed.isEmpty()) {
                message = NetflixI18n.t("Không có phụ đề SRT/VTT hợp lệ.", "No valid SRT/VTT cues.");
            } else {
                int loaded = NetflixExternalSubtitles.installParsed(label, parsed);
                message = NetflixI18n.t("Đã nạp " + loaded + " dòng phụ đề.", "Loaded " + loaded + " cues.");
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String resolveDisplayName(Uri uri) {
        if (uri == null) return "external.srt";
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.trim().isEmpty()) {
                    return name.trim();
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                try { c.close(); } catch (Throwable ignored) {}
            }
        }
        String last = uri.getLastPathSegment();
        return (last != null && !last.trim().isEmpty()) ? last.trim() : "external.srt";
    }

    private String readBoundedSubtitleText(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            return readSubtitle(is);
        } catch (java.io.IOException | RuntimeException unavailable) {
            return null;
        }
    }

    static String readSubtitle(InputStream input) throws java.io.IOException {
        if (input == null) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) != -1) {
            if (read == 0 || read > NetflixExternalSubtitles.MAX_INPUT_BYTES - out.size()) return null;
            out.write(buffer, 0, read);
        }
        return decodeSubtitleBytes(out.toByteArray());
    }

    public static String decodeSubtitleBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return "";
        if (bytes.length >= 2) {
            int b0 = bytes[0] & 0xFF;
            int b1 = bytes[1] & 0xFF;
            if (b0 == 0xFF && b1 == 0xFE) {
                return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16LE);
            }
            if (b0 == 0xFE && b1 == 0xFF) {
                return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16BE);
            }
        }
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF) {
            return new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        }
        Charset utf8 = StandardCharsets.UTF_8;
        return new String(bytes, utf8);
    }
}
