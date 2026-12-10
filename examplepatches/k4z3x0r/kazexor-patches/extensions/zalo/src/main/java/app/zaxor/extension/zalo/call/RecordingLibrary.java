/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * In-app Call Recording Library browser, player, sharer, and deleter for recordings saved in
 * {@code Music/ZaloRecordings}, {@code Movies/ZaloRecordings}, app-private legacy dirs (API 26-28),
 * or a user-selected SAF folder.
 */
public final class RecordingLibrary {
    private static final String TAG = "RecordingLibrary";
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern RECORDING_NAME_PATTERN = Pattern.compile(
        ".*_(in|out)_\\d{8}_\\d{6}\\.(m4a|ogg|mp4|wav)$", Pattern.CASE_INSENSITIVE);
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-recording-library");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private RecordingLibrary() { }

    public static final class Item {
        public final Uri uri;
        public final File file;
        public final String displayName;
        public final long dateAddedMs;
        public final long durationMs;
        public final long sizeBytes;
        public final boolean video;

        public Item(Uri uri, File file, String displayName, long dateAddedMs, long durationMs, long sizeBytes, boolean video) {
            this.uri = uri;
            this.file = file;
            this.displayName = displayName == null ? "" : displayName;
            this.dateAddedMs = dateAddedMs;
            this.durationMs = Math.max(0L, durationMs);
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.video = video;
        }

        public String uniqueKey() {
            if (uri != null) return uri.toString();
            if (file != null) return file.getAbsolutePath();
            return displayName + ":" + dateAddedMs + ":" + sizeBytes;
        }
    }

    /** Pure query matcher (Vietnamese diacritic-insensitive) for unit tests and search bar. */
    public static boolean matchesQuery(String displayName, String query) {
        if (query == null || query.trim().isEmpty()) return true;
        if (displayName == null || displayName.isEmpty()) return false;
        return normalize(displayName).contains(normalize(query));
    }

    public static String normalize(String raw) {
        if (raw == null) return "";
        return COMBINING_MARKS.matcher(Normalizer.normalize(raw, Normalizer.Form.NFD))
            .replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd')
            .trim();
    }

    public static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%d:%02d", min, sec);
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    /** Opens the full-screen Call Recording Library dialog inside Zaxor Settings. */
    public static void show(Context context, boolean darkMode, boolean vietnamese) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        Dialog page = ZaloUi.page(context, vietnamese ? "Thư viện ghi âm" : "Recording library", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        final MediaPlayer[] activePlayer = { null };
        final String[] playingKey = { null };
        final int[] playToken = { 0 };
        page.setOnDismissListener(d -> {
            playToken[0]++;
            playingKey[0] = null;
            releasePlayer(activePlayer);
        });

        EditText search = new EditText(context);
        search.setHint(vietnamese ? "Tìm theo tên người gọi hoặc tệp..." : "Search by caller or filename...");
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTextColor(ZaloUi.primaryText(context, darkMode));
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setCornerRadius(ZaloUi.px(context, 12));
        searchBg.setColor(darkMode ? 0xFF1F232B : 0xFFF1F3F7);
        search.setBackground(searchBg);
        search.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10), ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 10), ZaloUi.px(context, 16), ZaloUi.px(context, 10));
        list.addView(search, searchLp);

        TextView status = ZaloUi.text(context, vietnamese ? "Đang quét bản ghi..." : "Scanning recordings...", darkMode);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        status.setTextColor(ZaloUi.secondaryText(darkMode));
        status.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 4), ZaloUi.px(context, 16), ZaloUi.px(context, 8));
        list.addView(status);

        LinearLayout itemsBox = new LinearLayout(context);
        itemsBox.setOrientation(LinearLayout.VERTICAL);
        list.addView(itemsBox, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final List<Item> allItems = new ArrayList<>();
        final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US);

        Runnable render = new Runnable() {
            @Override
            public void run() {
                if (!page.isShowing()) return;
                itemsBox.removeAllViews();
                String q = search.getText() == null ? "" : search.getText().toString();
                int shown = 0;
                for (Item item : allItems) {
                    if (!matchesQuery(item.displayName, q)) continue;
                    shown++;
                    itemsBox.addView(buildItemRow(context, appCtx, page, item, dateFmt, darkMode, vietnamese,
                        activePlayer, playingKey, playToken, this, () -> {
                            allItems.remove(item);
                            this.run();
                        }));
                }
                if (allItems.isEmpty()) {
                    status.setText(vietnamese
                        ? "Chưa có bản ghi nào trong Music/ZaloRecordings hoặc Movies/ZaloRecordings."
                        : "No recordings found in Music/ZaloRecordings or Movies/ZaloRecordings.");
                } else {
                    status.setText(vietnamese
                        ? ("Hiển thị " + shown + " / " + allItems.size() + " bản ghi")
                        : ("Showing " + shown + " / " + allItems.size() + " recordings"));
                }
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { render.run(); }
        });

        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        IO.execute(() -> {
            List<Item> scanned = scanRecordings(appCtx, false);
            MAIN.post(() -> {
                if (!page.isShowing()) return;
                allItems.clear();
                allItems.addAll(scanned);
                render.run();
            });
        });
    }

    private static View buildItemRow(
            Context context, Context appCtx, Dialog page, Item item, SimpleDateFormat dateFmt,
            boolean darkMode, boolean vietnamese, MediaPlayer[] activePlayer, String[] playingKey,
            int[] playToken, Runnable refresh, Runnable onDeleted) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 12));
        bg.setColor(darkMode ? 0xFF1A1E26 : 0xFFFFFFFF);
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2B313D : 0xFFE5E9F0);
        card.setBackground(bg);
        int pad = ZaloUi.px(context, 12);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 4), ZaloUi.px(context, 16), ZaloUi.px(context, 6));
        card.setLayoutParams(lp);

        TextView title = new TextView(context);
        title.setText((item.video ? "[VIDEO] " : "[AUDIO] ") + item.displayName);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(ZaloUi.primaryText(context, darkMode));
        card.addView(title);

        String meta = dateFmt.format(new Date(item.dateAddedMs))
            + " · " + formatDuration(item.durationMs)
            + " · " + formatSize(item.sizeBytes);
        TextView sub = new TextView(context);
        sub.setText(meta);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(ZaloUi.secondaryText(darkMode));
        sub.setPadding(0, ZaloUi.px(context, 3), 0, ZaloUi.px(context, 8));
        card.addView(sub);

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        final String itemKey = item.uniqueKey();
        boolean isPlaying = itemKey.equals(playingKey[0]) && activePlayer[0] != null;
        TextView playBtn = pillButton(context,
            isPlaying ? (vietnamese ? "Dừng" : "Stop") : (vietnamese ? "Phát" : "Play"),
            0xFF0068FF, 0xFFFFFFFF);
        playBtn.setOnClickListener(v -> {
            if (item.video) {
                openVideoExternal(context, item, vietnamese);
                return;
            }
            if (itemKey.equals(playingKey[0]) && activePlayer[0] != null) {
                playToken[0]++;
                releasePlayer(activePlayer);
                playingKey[0] = null;
                refresh.run();
                return;
            }
            playToken[0]++;
            final int myToken = playToken[0];
            releasePlayer(activePlayer);
            playingKey[0] = null;
            MediaPlayer mp = null;
            try {
                mp = new MediaPlayer();
                if (item.uri != null) {
                    mp.setDataSource(appCtx, item.uri);
                } else if (item.file != null) {
                    mp.setDataSource(item.file.getAbsolutePath());
                } else {
                    safeRelease(mp);
                    return;
                }
                final MediaPlayer created = mp;
                mp.setOnPreparedListener(p -> {
                    if (myToken != playToken[0] || !page.isShowing()) {
                        safeRelease(p);
                        return;
                    }
                    try {
                        p.start();
                    } catch (RuntimeException failure) {
                        ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback start failed", failure);
                        releasePlayer(activePlayer);
                        playingKey[0] = null;
                        refresh.run();
                    }
                });
                mp.setOnCompletionListener(p -> {
                    if (myToken != playToken[0]) return;
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                    refresh.run();
                });
                mp.setOnErrorListener((p, what, extra) -> {
                    if (myToken != playToken[0]) {
                        safeRelease(p);
                        return true;
                    }
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                    refresh.run();
                    Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                        Toast.LENGTH_SHORT).show();
                    return true;
                });
                activePlayer[0] = created;
                playingKey[0] = itemKey;
                refresh.run();
                created.prepareAsync();
            } catch (Exception failure) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback failed", failure);
                if (mp != null && activePlayer[0] != mp) safeRelease(mp);
                releasePlayer(activePlayer);
                playingKey[0] = null;
                refresh.run();
                Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                    Toast.LENGTH_SHORT).show();
            }
        });
        actions.addView(playBtn);

        TextView shareBtn = pillButton(context, vietnamese ? "Chia sẻ" : "Share",
            darkMode ? 0xFF2B3240 : 0xFFE9EEF7, ZaloUi.primaryText(context, darkMode));
        shareBtn.setOnClickListener(v -> shareItem(context, item, vietnamese));
        actions.addView(shareBtn);

        TextView delBtn = pillButton(context, vietnamese ? "Xóa" : "Delete",
            darkMode ? 0xFF3A1E24 : 0xFFFDECEC, darkMode ? 0xFFFF7B8B : 0xFFC81E32);
        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        delBtn.setOnClickListener(v -> new AlertDialog.Builder(context, dialogTheme)
            .setTitle(vietnamese ? "Xóa bản ghi?" : "Delete recording?")
            .setMessage(item.displayName)
            .setPositiveButton(vietnamese ? "Xóa" : "Delete", (dlg, which) -> {
                if (itemKey.equals(playingKey[0])) {
                    playToken[0]++;
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                }
                IO.execute(() -> {
                    boolean ok = deleteItem(appCtx, item);
                    MAIN.post(() -> {
                        if (!page.isShowing()) return;
                        if (ok) {
                            onDeleted.run();
                        } else {
                            Toast.makeText(appCtx, vietnamese ? "Không xóa được tệp" : "Failed to delete file",
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            })
            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
            .show());
        actions.addView(delBtn);

        card.addView(actions);
        return card;
    }

    private static TextView pillButton(Context context, String label, int bgColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(bgColor);
        btn.setBackground(bg);
        btn.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 8));
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void openVideoExternal(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context, vietnamese ? "Không thể mở video này" : "Cannot open this video",
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(item.uri, "video/mp4");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (RuntimeException failure) {
            Toast.makeText(context, vietnamese ? "Không tìm thấy trình phát video" : "No video player found",
                Toast.LENGTH_SHORT).show();
        }
    }

    private static void shareItem(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context, vietnamese ? "Không thể chia sẻ tệp này" : "Cannot share this file",
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(item.video ? "video/mp4" : "audio/*");
            intent.putExtra(Intent.EXTRA_STREAM, item.uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(intent, item.displayName);
            if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (RuntimeException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "share failed", failure);
        }
    }

    /** Confined package-private delete: strictly restricted to MediaStore, chosen SAF tree, or app recording dirs. */
    static boolean deleteItem(Context context, Item item) {
        if (context == null || item == null) return false;
        try {
            if (item.uri != null) {
                if (DocumentsContract.isDocumentUri(context, item.uri)) {
                    Uri tree = RecordingFolder.tree(context);
                    if (tree == null || !isSameSafTree(tree, item.uri)) return false;
                    return DocumentsContract.deleteDocument(context.getContentResolver(), item.uri);
                }
                if (isAllowedMediaStoreUri(item.uri)) {
                    return context.getContentResolver().delete(item.uri, null, null) > 0;
                }
                return false;
            }
            if (item.file != null) {
                if (!isConfinedRecordingFile(context, item.file)) return false;
                return item.file.delete() || !item.file.exists();
            }
        } catch (RuntimeException | IOException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "delete failed", failure);
        }
        return false;
    }

    private static boolean isSameSafTree(Uri tree, Uri docUri) {
        String treeAuth = tree.getAuthority();
        String docAuth = docUri.getAuthority();
        if (treeAuth == null || !treeAuth.equals(docAuth)) return false;
        try {
            String expectedTreeId = DocumentsContract.getTreeDocumentId(tree);
            String actualTreeId = DocumentsContract.getTreeDocumentId(docUri);
            return expectedTreeId != null && expectedTreeId.equals(actualTreeId);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static boolean isAllowedMediaStoreUri(Uri uri) {
        if (!MediaStore.AUTHORITY.equals(uri.getAuthority())) return false;
        String path = uri.getPath();
        if (path == null) return false;
        return path.startsWith("/external/audio/media/") || path.startsWith("/external/video/media/");
    }

    private static boolean isConfinedRecordingFile(Context context, File file) throws IOException {
        File musicDir = recordingDir(context, Environment.DIRECTORY_MUSIC);
        File movieDir = recordingDir(context, Environment.DIRECTORY_MOVIES);
        return isDirectNonSymlinkChild(file, musicDir) || isDirectNonSymlinkChild(file, movieDir);
    }

    private static boolean isDirectNonSymlinkChild(File candidate, File allowedDir) throws IOException {
        if (candidate == null || allowedDir == null || !allowedDir.isDirectory()) return false;
        File canonDir = allowedDir.getCanonicalFile();
        File canonFile = candidate.getCanonicalFile();
        File canonParent = canonFile.getParentFile();
        if (canonParent == null || !canonParent.equals(canonDir)) return false;
        // Reject symlinks: a file whose logical path in canonDir resolves to a different canonical path.
        File expectedLogical = new File(canonDir, candidate.getName());
        return expectedLogical.getCanonicalFile().equals(expectedLogical)
            && canonFile.getName().equals(candidate.getName());
    }

    private static File recordingDir(Context context, String type) {
        File base = context.getExternalFilesDir(type);
        return base == null ? null : new File(base, RecordingSaver.FOLDER);
    }

    private static void releasePlayer(MediaPlayer[] holder) {
        MediaPlayer mp = holder[0];
        holder[0] = null;
        safeRelease(mp);
    }

    private static void safeRelease(MediaPlayer mp) {
        if (mp != null) {
            try { mp.stop(); } catch (RuntimeException ignored) { }
            try { mp.release(); } catch (RuntimeException ignored) { }
        }
    }

    /** Scans MediaStore (API 29+), app-private dirs (API 26-28), and any configured SAF folder. */
    public static List<Item> scanRecordings(Context context) {
        return scanRecordings(context, false);
    }

    static List<Item> scanRecordings(Context context, boolean ownedOnly) {
        List<Item> out = new ArrayList<>();
        if (context == null) return out;
        if (Build.VERSION.SDK_INT >= 29) {
            queryMediaStore(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.RELATIVE_PATH, false, ownedOnly, out);
            queryMediaStore(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.VIDEO_RELATIVE_PATH, true, ownedOnly, out);
        } else {
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MUSIC), false, out);
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MOVIES), true, out);
        }
        Uri safTree = RecordingFolder.tree(context);
        if (safTree != null) {
            scanSafTree(context, safTree, ownedOnly, out);
        }
        Collections.sort(out, (a, b) -> Long.compare(b.dateAddedMs, a.dateAddedMs));
        return out;
    }

    private static void queryMediaStore(Context context, Uri collection, String relativePath,
            boolean video, boolean ownedOnly, List<Item> out) {
        String[] proj = {
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.SIZE
        };
        String sel;
        String[] selArgs;
        if (ownedOnly) {
            // MediaStore.MediaColumns.OWNER_PACKAGE_NAME (API 29+)
            sel = "(" + MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?) AND owner_package_name = ?";
            selArgs = new String[] { relativePath, relativePath + "/", context.getPackageName() };
        } else {
            sel = MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?";
            selArgs = new String[] { relativePath, relativePath + "/" };
        }
        try (Cursor c = context.getContentResolver().query(
                collection, proj, sel, selArgs, MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
            if (c == null) return;
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String name = c.getString(1);
                long dateSec = c.getLong(2);
                long duration = c.getLong(3);
                long size = c.getLong(4);
                Uri uri = ContentUris.withAppendedId(collection, id);
                out.add(new Item(uri, null, name, dateSec * 1000L, duration, size, video));
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "MediaStore scan failed", failure);
        }
    }

    private static void scanSafTree(Context context, Uri tree, boolean ownedOnly, List<Item> out) {
        try {
            String treeDocId = DocumentsContract.getTreeDocumentId(tree);
            Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, treeDocId);
            String[] proj = {
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            };
            try (Cursor c = context.getContentResolver().query(childrenUri, proj, null, null, null)) {
                if (c == null) return;
                while (c.moveToNext()) {
                    String docId = c.getString(0);
                    String name = c.getString(1);
                    long modifiedMs = c.getLong(2);
                    long size = c.getLong(3);
                    String mime = c.getString(4);
                    if (docId == null || name == null) continue;
                    if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) continue;
                    if (!isRecordingFilename(name, ownedOnly)) continue;
                    boolean video = (mime != null && mime.startsWith("video/"))
                        || name.toLowerCase(Locale.ROOT).endsWith(".mp4");
                    Uri docUri = DocumentsContract.buildDocumentUriUsingTree(tree, docId);
                    out.add(new Item(docUri, null, name, modifiedMs, 0L, size, video));
                }
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "SAF folder scan failed", failure);
        }
    }

    static boolean isRecordingFilename(String name, boolean strictOwnedPattern) {
        if (name == null || name.isEmpty()) return false;
        if (strictOwnedPattern) {
            return RECORDING_NAME_PATTERN.matcher(name).matches();
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".m4a") || lower.endsWith(".ogg")
            || lower.endsWith(".mp4") || lower.endsWith(".wav");
    }

    private static void scanDirectory(File dir, boolean video, List<Item> out) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (!f.isFile() || !isRecordingFilename(f.getName(), false)) continue;
            out.add(new Item(null, f, f.getName(), f.lastModified(), 0L, f.length(), video));
        }
    }
}
