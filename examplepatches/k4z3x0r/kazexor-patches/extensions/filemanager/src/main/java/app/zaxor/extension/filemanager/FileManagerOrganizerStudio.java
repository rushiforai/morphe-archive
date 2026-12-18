/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerOrganizerStudio.java

package app.zaxor.extension.filemanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.aurora.AuroraI18n;

/**
 * Clean-room in-app Organizer Mode Studio for File Manager Plus (com.alphainventor.filemanager):
 * - Asymmetric 70% file thumbnail grid (left) + 30% slim scrollable pinned folder rail (right)
 * - Single-tap instant multi-select, double-tap fullscreen photo preview, drag-and-drop Move
 * - Permanent top-bar Undo & Redo buttons (never disappearing Snackbars)
 * - Scroll-position lock & silent conflict auto-rename (photo (1).jpg)
 */
public final class FileManagerOrganizerStudio {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newFixedThreadPool(2);
    private static final FileManagerMoveEngine.UndoRedoManager UNDO_REDO =
            new FileManagerMoveEngine.UndoRedoManager(100);
    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<String, Bitmap>(16 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };
    private static final Set<String> IMAGE_EXTS = new LinkedHashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif"
    ));

    private FileManagerOrganizerStudio() {}

    public static void open(final Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        FileManagerSettings.init(host);

        final File storageRoot = Environment.getExternalStorageDirectory();
        File startDir = new File(storageRoot, "DCIM/Camera");
        if (!startDir.isDirectory()) startDir = new File(storageRoot, "Download");
        if (!startDir.isDirectory()) startDir = storageRoot;

        final Dialog dialog = new Dialog(host, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen);
        final File[] currentDir = { startDir };
        final Set<String> selectedPaths = new LinkedHashSet<>();
        final String[] folderSearch = { "" };
        final String[] lastTapPath = { null };
        final long[] lastTapMs = { 0L };

        final LinearLayout root = new LinearLayout(host);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0F1A);

        // 1. Permanent Top Bar: Title + Permanent Undo / Redo + Close
        LinearLayout topBar = new LinearLayout(host);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(0xFF121829);
        topBar.setPadding(dp(host, 12), dp(host, 12), dp(host, 12), dp(host, 10));

        TextView titleTv = new TextView(host);
        titleTv.setText(AuroraI18n.localize("Organizer Mode", "Phân Loại Nhanh"));
        titleTv.setTextColor(0xFFF1F5F9);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView undoBtn = makePill(host, "↩ Undo", 0xFF1A2238, 0xFF94A3B8);
        final TextView redoBtn = makePill(host, "↪ Redo", 0xFF1A2238, 0xFF94A3B8);
        final TextView closeBtn = makePill(host, "✕", 0xFF334155, Color.WHITE);
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.setMarginEnd(dp(host, 6));
        topBar.addView(undoBtn, btnLp);
        topBar.addView(redoBtn, btnLp);
        topBar.addView(closeBtn);
        root.addView(topBar);

        // 2. Breadcrumb + Up Bar
        LinearLayout navBar = new LinearLayout(host);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setGravity(Gravity.CENTER_VERTICAL);
        navBar.setBackgroundColor(0xFF0E1424);
        navBar.setPadding(dp(host, 12), dp(host, 7), dp(host, 12), dp(host, 7));

        final TextView upBtn = new TextView(host);
        upBtn.setText("⬆ Up");
        upBtn.setTextColor(0xFF38BDF8);
        upBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        upBtn.setTypeface(Typeface.DEFAULT_BOLD);
        upBtn.setPadding(dp(host, 4), dp(host, 4), dp(host, 10), dp(host, 4));

        final TextView breadcrumbTv = new TextView(host);
        breadcrumbTv.setTextColor(0xFF94A3B8);
        breadcrumbTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        breadcrumbTv.setMaxLines(1);
        breadcrumbTv.setEllipsize(TextUtils.TruncateAt.START);

        navBar.addView(upBtn);
        navBar.addView(breadcrumbTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(navBar);

        // 3. Asymmetric 70% Left / 30% Right Body
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.HORIZONTAL);

        final ScrollView leftScroll = new ScrollView(host);
        final LinearLayout leftGrid = new LinearLayout(host);
        leftGrid.setOrientation(LinearLayout.VERTICAL);
        leftGrid.setPadding(dp(host, 6), dp(host, 6), dp(host, 6), dp(host, 48));
        leftScroll.addView(leftGrid);
        body.addView(leftScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 70f));

        View divider = new View(host);
        divider.setBackgroundColor(0xFF28334E);
        body.addView(divider, new LinearLayout.LayoutParams(dp(host, 1), ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout rightRail = new LinearLayout(host);
        rightRail.setOrientation(LinearLayout.VERTICAL);
        rightRail.setBackgroundColor(0xFF0F1525);
        rightRail.setPadding(dp(host, 6), dp(host, 6), dp(host, 6), dp(host, 6));

        EditText searchEt = new EditText(host);
        searchEt.setHint(AuroraI18n.localize("Search folders...", "Tìm thư mục..."));
        searchEt.setHintTextColor(0xFF94A3B8);
        searchEt.setTextColor(0xFFF1F5F9);
        searchEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        searchEt.setSingleLine(true);
        searchEt.setBackground(makeRounded(host, 0xFF1A2238, 0xFF28334E, 10, 1));
        searchEt.setPadding(dp(host, 8), dp(host, 6), dp(host, 8), dp(host, 6));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = dp(host, 6);
        rightRail.addView(searchEt, sLp);

        ScrollView railScroll = new ScrollView(host);
        final LinearLayout railList = new LinearLayout(host);
        railList.setOrientation(LinearLayout.VERTICAL);
        railScroll.addView(railList);
        rightRail.addView(railScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView addFolderBtn = makePill(host, AuroraI18n.localize("+ Add / Pin", "+ Ghim/Thêm"), 0xFF6366F1, Color.WHITE);
        addFolderBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addLp.topMargin = dp(host, 6);
        rightRail.addView(addFolderBtn, addLp);

        body.addView(rightRail, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 30f));
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 4. Bottom Selection Status Bar (never hides top Undo/Redo)
        final LinearLayout selBar = new LinearLayout(host);
        selBar.setOrientation(LinearLayout.HORIZONTAL);
        selBar.setGravity(Gravity.CENTER_VERTICAL);
        selBar.setBackgroundColor(0xFF1E293B);
        selBar.setPadding(dp(host, 12), dp(host, 8), dp(host, 12), dp(host, 8));
        selBar.setVisibility(View.GONE);

        final TextView selTv = new TextView(host);
        selTv.setTextColor(Color.WHITE);
        selTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        selTv.setTypeface(Typeface.DEFAULT_BOLD);
        TextView clearSelBtn = makePill(host, AuroraI18n.localize("Clear", "Bỏ chọn"), 0xFF334155, Color.WHITE);
        selBar.addView(selTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        selBar.addView(clearSelBtn);
        root.addView(selBar);

        final Runnable[] refreshAllRef = new Runnable[1];
        final Runnable updateTopAndSelection = () -> {
            boolean canU = UNDO_REDO.canUndo();
            boolean canR = UNDO_REDO.canRedo();
            undoBtn.setText(canU ? ("↩ Undo (" + UNDO_REDO.undoCount() + ")") : "↩ Undo");
            undoBtn.setAlpha(canU ? 1f : 0.42f);
            undoBtn.setEnabled(canU);
            undoBtn.setTextColor(canU ? Color.WHITE : 0xFF94A3B8);
            redoBtn.setText(canR ? ("↪ Redo (" + UNDO_REDO.redoCount() + ")") : "↪ Redo");
            redoBtn.setAlpha(canR ? 1f : 0.42f);
            redoBtn.setEnabled(canR);
            redoBtn.setTextColor(canR ? Color.WHITE : 0xFF94A3B8);
            if (selectedPaths.isEmpty()) {
                selBar.setVisibility(View.GONE);
            } else {
                selBar.setVisibility(View.VISIBLE);
                selTv.setText(AuroraI18n.localize(
                        selectedPaths.size() + " selected — tap folder on right to move",
                        "Đã chọn " + selectedPaths.size() + " — chạm thư mục bên phải để chuyển"));
            }
        };

        final Runnable[] moveFilesToRef = new Runnable[1];
        final java.util.function.BiConsumer<File, List<File>> performMove = (destDir, explicitFiles) -> {
            final List<File> targets = new ArrayList<>();
            if (explicitFiles != null) {
                targets.addAll(explicitFiles);
            } else {
                for (String p : selectedPaths) {
                    File f = new File(p);
                    if (f.exists()) targets.add(f);
                }
            }
            if (targets.isEmpty()) {
                Toast.makeText(host, AuroraI18n.localize(
                        "Tap one or more files on the left first",
                        "Hãy chạm chọn một hoặc nhiều tệp bên trái trước"), Toast.LENGTH_SHORT).show();
                return;
            }
            final boolean autoRename = FileManagerSettings.isFeatureActive(FileManagerPatchFeature.SILENT_CONFLICT_RENAME);
            final int savedScrollY = leftScroll.getScrollY();
            IO.execute(() -> {
                FileManagerMoveEngine.MoveBatch batch = FileManagerMoveEngine.moveBatch(targets, destDir, autoRename);
                if (!batch.records.isEmpty()) {
                    UNDO_REDO.record(batch);
                    List<String> scan = new ArrayList<>();
                    for (FileManagerMoveEngine.MoveRecord r : batch.records) {
                        scan.add(r.sourcePath);
                        scan.add(r.destPath);
                    }
                    MediaScannerConnection.scanFile(host.getApplicationContext(), scan.toArray(new String[0]), null, null);
                }
                MAIN.post(() -> {
                    if (explicitFiles == null) {
                        selectedPaths.clear();
                    } else {
                        for (File f : explicitFiles) selectedPaths.remove(f.getAbsolutePath());
                    }
                    if (refreshAllRef[0] != null) refreshAllRef[0].run();
                    leftScroll.post(() -> leftScroll.scrollTo(0, savedScrollY));
                });
            });
        };

        final Runnable rebuildRail = () -> {
            railList.removeAllViews();
            List<File> dests = buildDestinations(storageRoot, currentDir[0], folderSearch[0]);
            Set<String> pinned = new LinkedHashSet<>(FileManagerSettings.getPinnedFolders());
            for (final File dir : dests) {
                final boolean isPin = pinned.contains(dir.getAbsolutePath());
                LinearLayout tile = new LinearLayout(host);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(host, 8), dp(host, 8), dp(host, 8), dp(host, 8));
                tile.setBackground(makeRounded(host, 0xFF1A2238, isPin ? 0xFF6366F1 : 0xFF28334E, 10, 1));

                TextView name = new TextView(host);
                name.setText((isPin ? "★ " : "📁 ") + dir.getName());
                name.setTextColor(0xFFF1F5F9);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setMaxLines(2);
                name.setEllipsize(TextUtils.TruncateAt.END);
                tile.addView(name);

                tile.setOnClickListener(v -> performMove.accept(dir, null));
                tile.setOnLongClickListener(v -> {
                    String[] opts = {
                            isPin ? AuroraI18n.localize("Unpin folder", "Bỏ ghim") : AuroraI18n.localize("Pin to top", "Ghim lên đầu"),
                            AuroraI18n.localize("Open folder", "Mở thư mục"),
                            AuroraI18n.localize("Remove", "Xóa khỏi danh sách")
                    };
                    new AlertDialog.Builder(host)
                            .setTitle(dir.getName())
                            .setItems(opts, (d, which) -> {
                                if (which == 0) {
                                    FileManagerSettings.togglePinnedFolder(dir.getAbsolutePath());
                                    if (refreshAllRef[0] != null) refreshAllRef[0].run();
                                } else if (which == 1) {
                                    currentDir[0] = dir;
                                    selectedPaths.clear();
                                    if (refreshAllRef[0] != null) refreshAllRef[0].run();
                                } else {
                                    FileManagerSettings.removeCustomFolder(dir.getAbsolutePath());
                                    if (refreshAllRef[0] != null) refreshAllRef[0].run();
                                }
                            }).show();
                    return true;
                });
                tile.setOnDragListener((v, event) -> {
                    switch (event.getAction()) {
                        case DragEvent.ACTION_DRAG_STARTED:
                            return true;
                        case DragEvent.ACTION_DRAG_ENTERED:
                            v.setBackground(makeRounded(host, 0xFF064E3B, 0xFF10B981, 10, 2));
                            return true;
                        case DragEvent.ACTION_DRAG_EXITED:
                        case DragEvent.ACTION_DRAG_ENDED:
                            v.setBackground(makeRounded(host, 0xFF1A2238, isPin ? 0xFF6366F1 : 0xFF28334E, 10, 1));
                            return true;
                        case DragEvent.ACTION_DROP:
                            CharSequence raw = event.getClipData() != null && event.getClipData().getItemCount() > 0
                                    ? event.getClipData().getItemAt(0).getText() : "";
                            List<File> dropped = new ArrayList<>();
                            if (raw != null) {
                                for (String line : raw.toString().split("\n")) {
                                    if (!line.trim().isEmpty()) dropped.add(new File(line.trim()));
                                }
                            }
                            if (!dropped.isEmpty()) performMove.accept(dir, dropped);
                            return true;
                        default:
                            return false;
                    }
                });

                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.bottomMargin = dp(host, 6);
                railList.addView(tile, tlp);
            }
        };

        refreshAllRef[0] = () -> {
            updateTopAndSelection.run();
            String rel = currentDir[0].getAbsolutePath().replace(storageRoot.getAbsolutePath(), "");
            if (rel.startsWith("/")) rel = rel.substring(1);
            breadcrumbTv.setText(rel.isEmpty() ? "Internal Storage" : "Internal Storage › " + rel.replace("/", " › "));
            rebuildRail.run();

            IO.execute(() -> {
                File[] arr = currentDir[0].listFiles();
                final List<File> files = new ArrayList<>();
                if (arr != null) {
                    for (File f : arr) {
                        if (!f.getName().startsWith(".")) files.add(f);
                    }
                }
                Collections.sort(files, (a, b) -> {
                    if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                    int cmp = Long.compare(b.lastModified(), a.lastModified());
                    return cmp != 0 ? cmp : a.getName().compareToIgnoreCase(b.getName());
                });
                MAIN.post(() -> {
                    leftGrid.removeAllViews();
                    if (files.isEmpty()) {
                        TextView empty = new TextView(host);
                        empty.setText(AuroraI18n.localize("Empty folder", "Thư mục trống"));
                        empty.setTextColor(0xFF94A3B8);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(0, dp(host, 40), 0, 0);
                        leftGrid.addView(empty);
                        return;
                    }
                    int cols = 2;
                    for (int i = 0; i < files.size(); i += cols) {
                        LinearLayout row = new LinearLayout(host);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setWeightSum(cols);
                        for (int c = 0; c < cols; c++) {
                            int idx = i + c;
                            if (idx >= files.size()) {
                                row.addView(new View(host), new LinearLayout.LayoutParams(0, dp(host, 120), 1f));
                                continue;
                            }
                            final File f = files.get(idx);
                            final String fPath = f.getAbsolutePath();
                            final boolean sel = selectedPaths.contains(fPath);

                            FrameLayout card = new FrameLayout(host);
                            card.setBackground(makeRounded(host, 0xFF1A2238, sel ? 0xFF10B981 : 0xFF28334E, 10, sel ? 2 : 1));
                            card.setClipToOutline(true);

                            final ImageView iv = new ImageView(host);
                            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            card.addView(iv, new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                            TextView iconTv = new TextView(host);
                            iconTv.setGravity(Gravity.CENTER);
                            iconTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
                            if (f.isDirectory()) {
                                iconTv.setText("📁");
                            } else if (isImageFile(f)) {
                                iconTv.setVisibility(View.GONE);
                                loadThumbAsync(f, dp(host, 150), bmp -> {
                                    if (bmp != null) iv.setImageBitmap(bmp);
                                });
                            } else {
                                iconTv.setText("📄");
                            }
                            card.addView(iconTv, new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                            TextView nameTv = new TextView(host);
                            nameTv.setText(f.getName());
                            nameTv.setBackgroundColor(0xBB0B0F1A);
                            nameTv.setTextColor(0xFFF1F5F9);
                            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                            nameTv.setMaxLines(1);
                            nameTv.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                            nameTv.setPadding(dp(host, 6), dp(host, 4), dp(host, 6), dp(host, 4));
                            card.addView(nameTv, new FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

                            if (sel) {
                                TextView chk = new TextView(host);
                                chk.setText("✓");
                                chk.setGravity(Gravity.CENTER);
                                chk.setTextColor(Color.WHITE);
                                chk.setTypeface(Typeface.DEFAULT_BOLD);
                                chk.setBackground(makeRounded(host, 0xFF10B981, Color.WHITE, 12, 1));
                                FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(dp(host, 22), dp(host, 22), Gravity.TOP | Gravity.END);
                                clp.setMargins(0, dp(host, 6), dp(host, 6), 0);
                                card.addView(chk, clp);
                            }

                            card.setOnClickListener(v -> {
                                if (f.isDirectory()) {
                                    currentDir[0] = f;
                                    selectedPaths.clear();
                                    refreshAllRef[0].run();
                                    return;
                                }
                                long now = SystemClock.uptimeMillis();
                                if (fPath.equals(lastTapPath[0]) && (now - lastTapMs[0]) <= 320L) {
                                    lastTapPath[0] = null;
                                    if (isImageFile(f)) showFullscreenPhotoPreview(host, f);
                                } else {
                                    lastTapPath[0] = fPath;
                                    lastTapMs[0] = now;
                                    if (selectedPaths.contains(fPath)) selectedPaths.remove(fPath);
                                    else selectedPaths.add(fPath);
                                    int sy = leftScroll.getScrollY();
                                    refreshAllRef[0].run();
                                    leftScroll.post(() -> leftScroll.scrollTo(0, sy));
                                }
                            });
                            card.setOnLongClickListener(v -> {
                                if (f.isDirectory()) return false;
                                List<String> drag = selectedPaths.contains(fPath)
                                        ? new ArrayList<>(selectedPaths)
                                        : Collections.singletonList(fPath);
                                StringBuilder sb = new StringBuilder();
                                for (int k = 0; k < drag.size(); k++) {
                                    if (k > 0) sb.append('\n');
                                    sb.append(drag.get(k));
                                }
                                v.startDragAndDrop(ClipData.newPlainText("fm_move", sb.toString()),
                                        new View.DragShadowBuilder(v), drag, 0);
                                return true;
                            });

                            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, dp(host, 120), 1f);
                            int m = dp(host, 3);
                            cardLp.setMargins(m, m, m, m);
                            row.addView(card, cardLp);
                        }
                        leftGrid.addView(row);
                    }
                });
            });
        };

        upBtn.setOnClickListener(v -> {
            File p = currentDir[0].getParentFile();
            if (p != null && !currentDir[0].getAbsolutePath().equals(storageRoot.getAbsolutePath())) {
                currentDir[0] = p;
                selectedPaths.clear();
                refreshAllRef[0].run();
            }
        });
        clearSelBtn.setOnClickListener(v -> {
            selectedPaths.clear();
            int sy = leftScroll.getScrollY();
            refreshAllRef[0].run();
            leftScroll.post(() -> leftScroll.scrollTo(0, sy));
        });
        undoBtn.setOnClickListener(v -> {
            if (!UNDO_REDO.canUndo()) return;
            int sy = leftScroll.getScrollY();
            IO.execute(() -> {
                UNDO_REDO.undo();
                MAIN.post(() -> {
                    refreshAllRef[0].run();
                    leftScroll.post(() -> leftScroll.scrollTo(0, sy));
                });
            });
        });
        redoBtn.setOnClickListener(v -> {
            if (!UNDO_REDO.canRedo()) return;
            int sy = leftScroll.getScrollY();
            IO.execute(() -> {
                UNDO_REDO.redo();
                MAIN.post(() -> {
                    refreshAllRef[0].run();
                    leftScroll.post(() -> leftScroll.scrollTo(0, sy));
                });
            });
        });
        addFolderBtn.setOnClickListener(v -> {
            String[] opts = {
                    AuroraI18n.localize("Pin current folder (" + currentDir[0].getName() + ")",
                            "Ghim thư mục hiện tại (" + currentDir[0].getName() + ")"),
                    AuroraI18n.localize("Create & pin subfolder here", "Tạo & ghim thư mục con mới")
            };
            new AlertDialog.Builder(host)
                    .setTitle(AuroraI18n.localize("Destination Folder", "Thư Mục Đích"))
                    .setItems(opts, (d, which) -> {
                        if (which == 0) {
                            FileManagerSettings.addCustomFolder(currentDir[0].getAbsolutePath(), true);
                            refreshAllRef[0].run();
                        } else {
                            EditText et = new EditText(host);
                            et.setHint("Receipts, Work...");
                            new AlertDialog.Builder(host)
                                    .setTitle(AuroraI18n.localize("New Subfolder", "Tạo Thư Mục Mới"))
                                    .setView(et)
                                    .setPositiveButton("OK", (d2, w2) -> {
                                        String n = et.getText() != null ? et.getText().toString().trim() : "";
                                        if (!n.isEmpty() && !n.contains("/")) {
                                            File sub = new File(currentDir[0], n);
                                            if (sub.exists() || sub.mkdirs()) {
                                                FileManagerSettings.addCustomFolder(sub.getAbsolutePath(), true);
                                                refreshAllRef[0].run();
                                            }
                                        }
                                    })
                                    .setNegativeButton(android.R.string.cancel, null)
                                    .show();
                        }
                    }).show();
        });
        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                folderSearch[0] = s != null ? s.toString() : "";
                rebuildRail.run();
            }
        });

        dialog.setContentView(root);
        dialog.show();
        refreshAllRef[0].run();
    }

    private static List<File> buildDestinations(File root, File currentDir, String query) {
        Set<String> seen = new LinkedHashSet<>();
        List<File> out = new ArrayList<>();
        List<File> candidates = new ArrayList<>();
        for (String p : FileManagerSettings.getPinnedFolders()) candidates.add(new File(p));
        for (String p : FileManagerSettings.getCustomFolders()) candidates.add(new File(p));
        candidates.add(new File(root, "Pictures"));
        candidates.add(new File(root, "Pictures/Screenshots"));
        candidates.add(new File(root, "DCIM/Camera"));
        candidates.add(new File(root, "Download"));
        candidates.add(new File(root, "Documents"));
        candidates.add(new File(root, "Movies"));
        File[] subs = currentDir != null ? currentDir.listFiles() : null;
        if (subs != null) {
            Arrays.sort(subs, Comparator.comparing(f -> f.getName().toLowerCase(Locale.ROOT)));
            for (File s : subs) {
                if (s.isDirectory() && !s.getName().startsWith(".")) candidates.add(s);
            }
        }
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        for (File c : candidates) {
            if (!c.isDirectory()) continue;
            if (!q.isEmpty() && !c.getName().toLowerCase(Locale.ROOT).contains(q)) continue;
            if (seen.add(c.getAbsolutePath())) out.add(c);
        }
        return out;
    }

    private static boolean isImageFile(File f) {
        String name = f.getName();
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot >= name.length() - 1) return false;
        return IMAGE_EXTS.contains(name.substring(dot + 1).toLowerCase(Locale.ROOT));
    }

    private static void loadThumbAsync(final File file, final int reqPx, final java.util.function.Consumer<Bitmap> cb) {
        final String key = file.getAbsolutePath() + ":" + file.lastModified();
        Bitmap cached = THUMB_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            cb.accept(cached);
            return;
        }
        IO.execute(() -> {
            Bitmap bmp = null;
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getAbsolutePath(), o);
                int sample = 1;
                while (o.outWidth / (sample * 2) >= reqPx && o.outHeight / (sample * 2) >= reqPx) {
                    sample *= 2;
                }
                BitmapFactory.Options d = new BitmapFactory.Options();
                d.inSampleSize = sample;
                d.inPreferredConfig = Bitmap.Config.RGB_565;
                bmp = BitmapFactory.decodeFile(file.getAbsolutePath(), d);
                if (bmp != null) THUMB_CACHE.put(key, bmp);
            } catch (Throwable ignored) {}
            final Bitmap finalBmp = bmp;
            MAIN.post(() -> cb.accept(finalBmp));
        });
    }

    private static void showFullscreenPhotoPreview(Activity host, File file) {
        Dialog dlg = new Dialog(host, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen);
        FrameLayout box = new FrameLayout(host);
        box.setBackgroundColor(Color.BLACK);
        ImageView iv = new ImageView(host);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setOnClickListener(v -> dlg.dismiss());
        box.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        loadThumbAsync(file, 1600, bmp -> {
            if (bmp != null) iv.setImageBitmap(bmp);
        });
        dlg.setContentView(box);
        dlg.show();
    }

    private static TextView makePill(Activity ctx, String label, int bg, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(fg);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setBackground(makeRounded(ctx, bg, 0, 16, 0));
        tv.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        return tv;
    }

    private static GradientDrawable makeRounded(Activity ctx, int fill, int stroke, int radDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(ctx, radDp));
        if (stroke != 0 && strokeDp > 0) gd.setStroke(dp(ctx, strokeDp), stroke);
        return gd;
    }

    private static int dp(Activity ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
