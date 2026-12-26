/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import app.zaxor.extension.zalo.shared.ZaloReflectCache;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * 100% offline chat history exporter reading directly from Zalo's local message store ({@code Lxng})
 * and saving clean HTML (with styled chat bubbles + search bar + full XSS escaping) or plain TXT
 * into {@code Downloads/ZaloExports/}.
 */
public final class ChatExporter {
    private static final String TAG = "ChatExporter";
    public static final int MENU_ITEM_ID = 0x5A584558; // "ZXEX"
    public static final int CHAT_INFO_ROW_ID = 0x4e7f;
    public static final int MAX_EXPORT_LIMIT = 5000;
    public static final long MAX_ZIP_TOTAL_BYTES = 100L * 1024L * 1024L; // 100 MB safety cap
    public static final int MAX_ZIP_MEDIA_FILES = 300;
    public static final int MAX_BULK_MEDIA_FILES = 500;
    private static final long MAX_SINGLE_BULK_FILE_BYTES = 100L * 1024L * 1024L;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-chat-export");
        t.setDaemon(true);
        return t;
    });

    private ChatExporter() { }

    public static String bakedStoreGetterClass() { return "png"; }
    public static String bakedStoreGetterMethod() { return "a"; }
    public static String bakedListMessagesMethod() { return "s"; }
    public static String bakedCalendarIdField() { return ""; }
    public static String bakedCalendarRoute() { return ""; }
    public static String bakedMessageTextField() { return "f"; }

    public static final class Record {
        public final String sender;
        public final boolean outgoing;
        public final long timestamp;
        public final String body;
        public final String localPhotoPath;

        public Record(String sender, boolean outgoing, long timestamp, String body) {
            this(sender, outgoing, timestamp, body, null);
        }

        public Record(String sender, boolean outgoing, long timestamp, String body, String localPhotoPath) {
            this.sender = sender == null ? "" : sender;
            this.outgoing = outgoing;
            this.timestamp = timestamp;
            this.body = body == null ? "" : body;
            this.localPhotoPath = (localPhotoPath == null || localPhotoPath.trim().isEmpty()) ? null : localPhotoPath.trim();
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.OFFLINE_CHAT_EXPORTER, false);
    }

    /** Strict HTML entity escaper preventing any XSS in exported offline HTML transcripts. */
    public static String escapeHtml(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(raw.length() + 16);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Sanitizes conversation name for safe cross-filesystem filenames (preserving ASCII transliteration). */
    public static String sanitizeFilename(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "chat";
        String folded = raw.trim().replace('đ', 'd').replace('Đ', 'D');
        folded = Normalizer.normalize(folded, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String safe = folded.replaceAll("[^a-zA-Z0-9._-]", "_").replaceAll("_+", "_");
        safe = safe.replaceAll("^[._-]+|[._-]+$", "");
        if (safe.length() > 40) safe = safe.substring(0, 40).replaceAll("[._-]+$", "");
        return safe.isEmpty() ? "chat" : safe;
    }

    public static String renderPlainText(String title, List<Record> records) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        StringBuilder sb = new StringBuilder(Math.max(256, records.size() * 64));
        sb.append("=== Zalo Aurora Offline Chat Export ===\n");
        sb.append("Conversation: ").append(title == null ? "" : title).append('\n');
        sb.append("Exported: ").append(fmt.format(new Date())).append('\n');
        sb.append("Messages: ").append(records.size()).append("\n\n");
        for (Record r : records) {
            sb.append('[').append(r.timestamp > 0L ? fmt.format(new Date(r.timestamp)) : "unknown").append("] ");
            sb.append(r.sender.isEmpty() ? (r.outgoing ? "Me" : "Contact") : r.sender).append(": ");
            sb.append(r.body).append('\n');
        }
        return sb.toString();
    }

    public static String renderHtml(String title, List<Record> records) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String safeTitle = escapeHtml(title == null ? "Zalo Chat" : title);
        StringBuilder sb = new StringBuilder(Math.max(1024, records.size() * 140));
        sb.append("<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"UTF-8\">")
            .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
            .append("<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; img-src 'self' data:; style-src 'unsafe-inline'; script-src 'unsafe-inline';\">")
            .append("<title>").append(safeTitle).append(" - Zalo Aurora Export</title>")
            .append("<style>body{margin:0;font-family:system-ui,-apple-system,sans-serif;background:#0f1115;color:#e8ecf1;}")
            .append(".hdr{position:sticky;top:0;background:#161a22;padding:14px 16px;border-bottom:1px solid #262c38;z-index:2;}")
            .append(".hdr h1{margin:0 0 6px;font-size:16px;}#q{width:100%;box-sizing:border-box;padding:8px 12px;border-radius:10px;border:1px solid #303846;background:#0f1115;color:#fff;}")
            .append(".wrap{max-width:760px;margin:0 auto;padding:12px;display:flex;flex-direction:column;gap:8px;}")
            .append(".m{max-width:82%;padding:10px 13px;border-radius:14px;line-height:1.45;word-break:break-word;}")
            .append(".in{align-self:flex-start;background:#1d2330;}.out{align-self:flex-end;background:#0052cc;}")
            .append(".meta{font-size:11px;opacity:.75;margin-bottom:4px;}.txt{white-space:pre-wrap;font-size:14px;}")
            .append(".ph{display:block;max-width:100%;max-height:360px;border-radius:10px;margin-top:6px;}</style></head><body>")
            .append("<div class=\"hdr\"><h1>").append(safeTitle).append(" (").append(records.size()).append(")</h1>")
            .append("<input id=\"q\" placeholder=\"Search messages...\" oninput=\"filter()\"/></div><div class=\"wrap\" id=\"list\">");
        for (Record r : records) {
            String cls = r.outgoing ? "m out" : "m in";
            String who = escapeHtml(r.sender.isEmpty() ? (r.outgoing ? "Me" : "Contact") : r.sender);
            String ts = r.timestamp > 0L ? fmt.format(new Date(r.timestamp)) : "";
            sb.append("<div class=\"").append(cls).append("\"><div class=\"meta\">")
                .append(who).append(" · ").append(escapeHtml(ts)).append("</div><div class=\"txt\">")
                .append(escapeHtml(r.body)).append("</div>");
            if (r.localPhotoPath != null && r.localPhotoPath.startsWith("media/")) {
                String safeRel = escapeHtml(r.localPhotoPath);
                sb.append("<img class=\"ph\" loading=\"lazy\" src=\"").append(safeRel).append("\" alt=\"photo\"/>");
            }
            sb.append("</div>");
        }
        sb.append("</div><script>function filter(){var v=document.getElementById('q').value.toLowerCase();")
            .append("var els=document.querySelectorAll('.m');for(var i=0;i<els.length;i++){")
            .append("els[i].style.display=els[i].textContent.toLowerCase().indexOf(v)>=0?'':'none';}}</script></body></html>");
        return sb.toString();
    }

    /** Pure-JVM ZIP bundler: packs {@code index.html} + referenced local photos under {@code media/img_XXXX.<ext>}. */
    public static byte[] buildZipArchive(String title, List<Record> records, long maxTotalBytes) throws Exception {
        long byteCap = maxTotalBytes <= 0L ? MAX_ZIP_TOTAL_BYTES : maxTotalBytes;
        List<Record> rewritten = new ArrayList<>(records == null ? 0 : records.size());
        List<String> zipNames = new ArrayList<>();
        List<File> zipFiles = new ArrayList<>();
        long accumulated = 0L;
        int mediaIdx = 0;

        if (records != null) {
            for (Record r : records) {
                if (r == null) continue;
                String relMedia = null;
                if (r.localPhotoPath != null && mediaIdx < MAX_ZIP_MEDIA_FILES) {
                    File f = resolveSafeExportPhoto(r.localPhotoPath);
                    if (f != null && accumulated + f.length() <= byteCap) {
                        String ext = detectImageExtension(f.getName());
                        mediaIdx++;
                        relMedia = String.format(Locale.US, "media/img_%04d.%s", mediaIdx, ext);
                        zipNames.add(relMedia);
                        zipFiles.add(f);
                        accumulated += f.length();
                    }
                }
                rewritten.add(new Record(r.sender, r.outgoing, r.timestamp, r.body, relMedia));
            }
        }

        String html = renderHtml(title, rewritten);
        ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.max(4096, html.length() * 2));
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.putNextEntry(new ZipEntry("index.html"));
            zos.write(html.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            byte[] buf = new byte[16384];
            for (int i = 0; i < zipNames.size(); i++) {
                File f = zipFiles.get(i);
                zos.putNextEntry(new ZipEntry(zipNames.get(i)));
                try (FileInputStream in = new FileInputStream(f)) {
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }

    private static File resolveSafeExportPhoto(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return null;
        try {
            String lower = rawPath.toLowerCase(Locale.ROOT);
            if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp"))) {
                return null;
            }
            if (rawPath.contains("..")) return null;
            File f = new File(rawPath).getCanonicalFile();
            if (!f.isFile() || f.length() <= 0L || f.length() > 25L * 1024L * 1024L) return null;
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String detectImageExtension(String fileName) {
        String lower = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) return "png";
        if (lower.endsWith(".webp")) return "webp";
        return "jpg";
    }

    /**
     * Pure-JVM validator for Bulk Chat Media Downloader: returns the normalized safe file
     * extension (lowercase, no leading dot) for supported photo/video/audio/document types,
     * or {@code null} for unsafe/traversal/unsupported paths.
     */
    public static String resolveSafeBulkMediaExtension(String rawPath) {
        if (rawPath == null || rawPath.isEmpty() || rawPath.contains("..")) return null;
        int slash = Math.max(rawPath.lastIndexOf('/'), rawPath.lastIndexOf('\\'));
        String name = slash >= 0 ? rawPath.substring(slash + 1) : rawPath;
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot >= name.length() - 1) return null;
        String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        switch (ext) {
            case "jpg": case "jpeg": case "png": case "webp": case "gif":
            case "mp4": case "mov": case "webm":
            case "m4a": case "aac": case "mp3": case "ogg": case "opus": case "wav":
            case "pdf": case "doc": case "docx": case "xls": case "xlsx": case "ppt": case "pptx":
            case "txt": case "csv": case "zip": case "rar": case "7z":
                return ext;
            default:
                return null;
        }
    }

    /** Maps a validated bulk-media extension to a clean MIME type for MediaStore indexing. */
    public static String mimeForBulkExtension(String ext) {
        if (ext == null) return "application/octet-stream";
        switch (ext.toLowerCase(Locale.ROOT)) {
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "webp": return "image/webp";
            case "gif": return "image/gif";
            case "mp4": return "video/mp4";
            case "mov": return "video/quicktime";
            case "webm": return "video/webm";
            case "m4a": case "aac": return "audio/mp4";
            case "mp3": return "audio/mpeg";
            case "ogg": case "opus": return "audio/ogg";
            case "wav": return "audio/wav";
            case "pdf": return "application/pdf";
            case "txt": return "text/plain";
            case "csv": return "text/csv";
            case "zip": return "application/zip";
            default: return "application/octet-stream";
        }
    }

    /** Returns the canonical Downloads relative subfolder for bulk-saved conversation media. */
    public static String bulkFolderRelativePath(String chatLabel) {
        return Environment.DIRECTORY_DOWNLOADS + "/ZaloX0R/" + sanitizeFilename(chatLabel);
    }

    private static File resolveSafeBulkMediaFile(String rawPath) {
        if (resolveSafeBulkMediaExtension(rawPath) == null) return null;
        try {
            File f = new File(rawPath).getCanonicalFile();
            if (!f.isFile() || f.length() <= 0L || f.length() > MAX_SINGLE_BULK_FILE_BYTES) return null;
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Public package-shared read-only local message reader used by {@link ChatPeekPreview} (zero read receipts). */
    public static List<Record> loadRecentRecordsForPeek(Context context, String convId, int limit, boolean vi) throws Exception {
        int clamped = Math.max(1, Math.min(limit, 30));
        return loadRecordsFromZaloStore(context, convId, clamped, vi);
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, context);
                    Drawable icon = ZaloUi.zdsIcon(context, "my_documents", ZaloUi.isDarkMode(context, null));
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon,
                        vi ? "Xuất lịch sử chat (HTML/TXT)" : "Export chat history (HTML/TXT)"));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.OFFLINE_CHAT_EXPORTER, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                showExportDialog(context, convId, title);
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.OFFLINE_CHAT_EXPORTER; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.OFFLINE_CHAT_EXPORTER);
                if (!isEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, context);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_my_documents_line_24", "zds_ic_download_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Xuất lịch sử chat (Aurora)" : "Export chat history (Aurora)",
                    vi ? "Lưu ngoại tuyến ra HTML / TXT trong Downloads/ZaloExports"
                        : "Offline HTML or TXT transcript to Downloads/ZaloExports", null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                showExportDialog(null, chat.uid, chat.name());
                return false;
            }
        });
    }

    public static void showExportDialog(Context context, String convId, String chatName) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || convId == null || convId.isEmpty()) return;
        ChatReadScope scope = ChatReadScope.capture(Patch.OFFLINE_CHAT_EXPORTER, convId);
        if (scope == null) return;
        if (BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, activity);
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để xuất lịch sử hội thoại đã khóa" : "Authenticate to export locked chat",
                () -> showExportDialogAuthorized(activity, convId, chatName, scope, true));
            return;
        }
        showExportDialogAuthorized(activity, convId, chatName, scope, false);
    }

    private static void showExportDialogAuthorized(Activity activity, String convId, String chatName,
            ChatReadScope scope, boolean alreadyAuthorized) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !scope.canRead(activity, alreadyAuthorized)) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, activity);
        String label = (chatName != null && !chatName.trim().isEmpty()) ? chatName.trim() : convId;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity, vi ? "Xuất lịch sử chat" : "Export chat history", darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView sub = ZaloUi.text(activity,
            (vi ? "Hội thoại: " : "Conversation: ") + label, darkMode);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(ZaloUi.secondaryText(darkMode));
        sub.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 14));
        box.addView(sub);

        addOption(activity, box, darkMode,
            vi ? "HTML đẹp — 500 tin gần nhất" : "Styled HTML — last 500 messages",
            () -> { dialog.dismiss(); exportAsync(activity.getApplicationContext(), convId, label, 500, 1, scope, alreadyAuthorized); });
        addOption(activity, box, darkMode,
            vi ? "HTML đẹp — 3000 tin gần nhất" : "Styled HTML — last 3000 messages",
            () -> { dialog.dismiss(); exportAsync(activity.getApplicationContext(), convId, label, 3000, 1, scope, alreadyAuthorized); });
        addOption(activity, box, darkMode,
            vi ? "Gói ZIP kèm ảnh cục bộ (.zip) — 1000 tin" : "Portable ZIP + Local Photos (.zip) — 1000 msgs",
            () -> { dialog.dismiss(); exportAsync(activity.getApplicationContext(), convId, label, 1000, 2, scope, alreadyAuthorized); });
        addOption(activity, box, darkMode,
            vi ? "Tải hàng loạt Ảnh / Video / File vào thư mục riêng (Downloads/ZaloAurora)"
                : "Bulk save Photos / Videos / Files to folder (Downloads/ZaloAurora)",
            () -> { dialog.dismiss(); bulkSaveMediaAsync(activity.getApplicationContext(), convId, label, 2000, scope, alreadyAuthorized); });
        addOption(activity, box, darkMode,
            vi ? "Văn bản thuần (.txt) — 1000 tin gần nhất" : "Plain text (.txt) — last 1000 messages",
            () -> { dialog.dismiss(); exportAsync(activity.getApplicationContext(), convId, label, 1000, 0, scope, alreadyAuthorized); });
        addOption(activity, box, darkMode,
            vi ? "Văn bản thuần (.txt) — 5000 tin gần nhất" : "Plain text (.txt) — last 5000 messages",
            () -> { dialog.dismiss(); exportAsync(activity.getApplicationContext(), convId, label, 5000, 0, scope, alreadyAuthorized); });

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void addOption(Activity activity, LinearLayout parent, boolean darkMode, String label, Runnable action) {
        TextView btn = ZaloUi.text(activity, label, darkMode);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF2F4F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, 8);
        btn.setOnClickListener(v -> action.run());
        parent.addView(btn, lp);
    }

    /** mode: 0 = TXT, 1 = HTML, 2 = ZIP (index.html + local cached photos). */
    private static void exportAsync(Context appContext, String convId, String label, int limit, int mode,
            ChatReadScope scope, boolean alreadyAuthorized) {
        if (!scope.canRead(appContext, alreadyAuthorized)) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, appContext);
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> Toast.makeText(appContext,
            vi ? "Đang xuất lịch sử chat..." : "Exporting chat history...", Toast.LENGTH_SHORT).show());
        IO_EXECUTOR.execute(() -> {
            try {
                if (!scope.canRead(appContext, alreadyAuthorized)) return;
                int clamped = Math.max(1, Math.min(limit, MAX_EXPORT_LIMIT));
                List<Record> records = loadRecordsFromZaloStore(appContext, convId, clamped, vi);
                if (!scope.canRead(appContext, alreadyAuthorized)) return;
                if (records.isEmpty()) {
                    main.post(() -> Toast.makeText(appContext,
                        vi ? "Không tìm thấy tin nhắn cục bộ nào trong hội thoại này"
                            : "No local messages found for this conversation", Toast.LENGTH_LONG).show());
                    return;
                }
                byte[] payload;
                String ext;
                String mime;
                if (mode == 2) {
                    payload = buildZipArchive(label, records, MAX_ZIP_TOTAL_BYTES);
                    ext = "zip";
                    mime = "application/zip";
                } else if (mode == 1) {
                    payload = renderHtml(label, records).getBytes(StandardCharsets.UTF_8);
                    ext = "html";
                    mime = "text/html";
                } else {
                    payload = renderPlainText(label, records).getBytes(StandardCharsets.UTF_8);
                    ext = "txt";
                    mime = "text/plain";
                }
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
                String fileName = "ZaloChat_" + sanitizeFilename(label) + "_" + stamp + "." + ext;
                if (!scope.canRead(appContext, alreadyAuthorized)) return;
                boolean saved = writeToDownloads(appContext, payload, fileName, mime);
                if (saved) Hits.offlineChatExporter();
                main.post(() -> Toast.makeText(appContext,
                    saved
                        ? (vi ? "Đã xuất " + records.size() + " tin → Downloads/ZaloExports/" + fileName
                            : "Exported " + records.size() + " msgs → Downloads/ZaloExports/" + fileName)
                        : (vi ? "Không thể ghi file xuất lịch sử chat" : "Failed to save chat export"),
                    Toast.LENGTH_LONG).show());
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.OFFLINE_CHAT_EXPORTER, TAG, "chat export failed", failure);
                main.post(() -> Toast.makeText(appContext,
                    vi ? "Xuất chat thất bại: " + failure.getClass().getSimpleName()
                        : "Chat export failed: " + failure.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show());
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static List<Record> loadRecordsFromZaloStore(Context context, String convId, int limit, boolean vi) throws Exception {
        return loadRecordsFromZaloStore(context, convId, limit, vi, null);
    }

    /** Keep opaque native targets only for the requesting calendar, never in exported records. */
    public static List<Record> loadForTools(Context context, String convId, boolean vi,
            java.util.function.BiConsumer<Record, Object> targets) throws Exception {
        return loadRecordsFromZaloStore(context, convId, 500, vi, targets);
    }

    private static List<Record> loadRecordsFromZaloStore(Context context, String convId, int limit, boolean vi,
            java.util.function.BiConsumer<Record, Object> targets) throws Exception {
        Class<?> getterCls = Class.forName(bakedStoreGetterClass());
        Method getter = getterCls.getDeclaredMethod(bakedStoreGetterMethod());
        getter.setAccessible(true);
        Object store = getter.invoke(null);
        if (store == null) return Collections.emptyList();

        Method listMethod = findMethodSafe(store.getClass(), bakedListMessagesMethod(), int.class, String.class);
        if (listMethod == null) return Collections.emptyList();
        Object rawList = listMethod.invoke(store, limit, convId);
        if (!(rawList instanceof List)) return Collections.emptyList();

        String ownUid = ZaloEnv.currentAccount(Patch.OFFLINE_CHAT_EXPORTER);
        List<?> msgs = (List<?>) rawList;
        List<Record> out = new ArrayList<>(msgs.size());
        Field textF = null, senderUidF = null, senderNameF = null, tsF = null;
        for (Object m : msgs) {
            if (m == null) continue;
            if (textF == null) {
                textF = findFieldSafe(m.getClass(), bakedMessageTextField());
                senderUidF = findFieldSafe(m.getClass(), "c");
                senderNameF = findFieldSafe(m.getClass(), "o");
                tsF = findFieldSafe(m.getClass(), "k");
            }
            String text = readString(textF, m);
            String uid = readString(senderUidF, m);
            String name = readString(senderNameF, m);
            long ts = readLong(tsF, m);
            boolean outgoing = ownUid != null && !ownUid.isEmpty() && ownUid.equals(uid);
            String sender = outgoing
                ? (vi ? "Tôi" : "Me")
                : (!name.isEmpty() ? name : uid);
            int msgType = MessageMenuRegistry.extractMessageType(m);
            String body = (text != null && !text.trim().isEmpty())
                ? text.trim()
                : describeNonTextType(msgType, vi);
            String localPhoto = (msgType == 3 || msgType == 4 || msgType == 6 || msgType == 19 || msgType == 22)
                ? MessageMenuRegistry.extractLocalMediaPath(m) : null;
            Record record = new Record(sender, outgoing, ts, body, localPhoto);
            out.add(record);
            if (targets != null && !bakedCalendarIdField().isEmpty()) {
                targets.accept(record, ZaloReflectCache.readField(m, bakedCalendarIdField()));
            }
        }
        Collections.sort(out, (a, b) -> Long.compare(a.timestamp, b.timestamp));
        return out;
    }

    private static String describeNonTextType(int type, boolean vi) {
        switch (type) {
            case 3:
            case 4: return vi ? "[Hình ảnh]" : "[Photo]";
            case 5: return vi ? "[Sticker]" : "[Sticker]";
            case 6: return vi ? "[Tin nhắn thoại]" : "[Voice message]";
            case 19: return vi ? "[Video]" : "[Video]";
            case 22: return vi ? "[Tệp đính kèm]" : "[File attachment]";
            default: return vi ? "[Đa phương tiện / Hệ thống]" : "[Media / System message]";
        }
    }

    /**
     * Bulk Chat Media Downloader: scans local cached media from the conversation store and copies
     * individual ready-to-view photos, videos, voice notes, and documents into
     * {@code Downloads/ZaloX0R/<SanitizedContactName>/}.
     */
    private static void bulkSaveMediaAsync(Context appContext, String convId, String label, int limit,
            ChatReadScope scope, boolean alreadyAuthorized) {
        if (!scope.canRead(appContext, alreadyAuthorized)) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.OFFLINE_CHAT_EXPORTER, appContext);
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> Toast.makeText(appContext,
            vi ? "Đang quét & lưu toàn bộ ảnh/video/file cục bộ..." : "Scanning & saving cached chat media...",
            Toast.LENGTH_SHORT).show());
        IO_EXECUTOR.execute(() -> {
            try {
                if (!scope.canRead(appContext, alreadyAuthorized)) return;
                int clamped = Math.max(1, Math.min(limit, MAX_EXPORT_LIMIT));
                List<Record> records = loadRecordsFromZaloStore(appContext, convId, clamped, vi);
                if (!scope.canRead(appContext, alreadyAuthorized)) return;
                String folderName = sanitizeFilename(label);
                String relDir = Environment.DIRECTORY_DOWNLOADS + "/ZaloX0R/" + folderName;
                Set<String> seenCanonical = new HashSet<>();
                int savedCount = 0;
                int index = 0;
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                for (Record r : records) {
                    if (r == null || r.localPhotoPath == null || r.localPhotoPath.isEmpty()) continue;
                    String ext = resolveSafeBulkMediaExtension(r.localPhotoPath);
                    if (ext == null) continue;
                    File src = resolveSafeBulkMediaFile(r.localPhotoPath);
                    if (src == null) continue;
                    String canon = src.getAbsolutePath();
                    if (!seenCanonical.add(canon)) continue;
                    index++;
                    String outName = String.format(Locale.US, "Zalo_%s_%04d.%s", stamp, index, ext);
                    if (!scope.canRead(appContext, alreadyAuthorized)) return;
                    if (copyFileToDownloadsSubfolder(appContext, src, relDir, outName, mimeForBulkExtension(ext))) {
                        savedCount++;
                    }
                    if (savedCount >= MAX_BULK_MEDIA_FILES) break;
                }
                final int totalSaved = savedCount;
                if (totalSaved > 0) Hits.offlineChatExporter();
                main.post(() -> Toast.makeText(appContext,
                    totalSaved > 0
                        ? (vi ? "Đã lưu " + totalSaved + " tệp → Downloads/ZaloX0R/" + folderName
                            : "Saved " + totalSaved + " files → Downloads/ZaloX0R/" + folderName)
                        : (vi ? "Không tìm thấy ảnh/video/file đã tải cục bộ trong hội thoại này"
                            : "No locally cached photos/videos/files found in this chat"),
                    Toast.LENGTH_LONG).show());
            } catch (Throwable failure) {
                ZaxorLog.e(Patch.OFFLINE_CHAT_EXPORTER, TAG, "bulk media save failed", failure);
                main.post(() -> Toast.makeText(appContext,
                    vi ? "Tải hàng loạt thất bại: " + failure.getClass().getSimpleName()
                        : "Bulk media save failed: " + failure.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show());
            }
        });
    }

    private static boolean copyFileToDownloadsSubfolder(Context context, File src, String relDir, String fileName, String mime) {
        try {
            byte[] buf = new byte[16384];
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, relDir);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean ok = false;
                try (FileInputStream in = new FileInputStream(src); OutputStream out = cr.openOutputStream(uri)) {
                    if (out != null) {
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                        }
                        ok = true;
                    }
                } finally {
                    if (ok) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, done, null, null);
                    } else {
                        cr.delete(uri, null, null);
                    }
                }
                return ok;
            }
            String sub = relDir.startsWith(Environment.DIRECTORY_DOWNLOADS + "/")
                ? relDir.substring((Environment.DIRECTORY_DOWNLOADS + "/").length())
                : "ZaloX0R";
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), sub);
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File outFile = new File(dir, fileName);
            try (FileInputStream in = new FileInputStream(src); FileOutputStream out = new FileOutputStream(outFile)) {
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            }
            return outFile.isFile() && outFile.length() > 0L;
        } catch (Exception failure) {
            ZaxorLog.swallowedOnce(Patch.OFFLINE_CHAT_EXPORTER, TAG, "bulk media file copy failed", failure);
            return false;
        }
    }

    private static boolean writeToDownloads(Context context, byte[] data, String fileName, String mime) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZaloExports");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean ok = false;
                try (OutputStream out = cr.openOutputStream(uri)) {
                    if (out != null) {
                        out.write(data);
                        ok = true;
                    }
                } finally {
                    if (ok) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, done, null, null);
                    } else {
                        cr.delete(uri, null, null);
                    }
                }
                return ok;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ZaloExports");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File out = new File(dir, fileName);
            try (FileOutputStream os = new FileOutputStream(out)) {
                os.write(data);
            }
            return out.isFile() && out.length() > 0L;
        } catch (Exception failure) {
            ZaxorLog.e(Patch.OFFLINE_CHAT_EXPORTER, TAG, "write export file failed", failure);
            return false;
        }
    }

    private static Method findMethodSafe(Class<?> cls, String name, Class<?>... params) {
        return ZaloReflectCache.findMethod(cls, name, params);
    }

    private static Field findFieldSafe(Class<?> cls, String name) {
        return ZaloReflectCache.findField(cls, name);
    }

    private static String readString(Field f, Object target) {
        if (f == null || target == null) return "";
        try {
            Object v = f.get(target);
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static long readLong(Field f, Object target) {
        if (f == null || target == null) return 0L;
        try {
            Object v = f.get(target);
            return v instanceof Long ? (Long) v : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }
}
