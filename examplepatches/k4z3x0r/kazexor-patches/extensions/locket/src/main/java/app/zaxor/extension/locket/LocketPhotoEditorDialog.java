/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPhotoEditorDialog.java
// Java / Android API 26+ / Interactive Touch Photo Editor: Freehand Doodle, Privacy Mosaic Blur & Text Stamps

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Interactive touch photo editor (100% non-root) offering:
 * <ol>
 *   <li>8-color freehand doodle brush with 3 stroke widths</li>
 *   <li>Real block-average Privacy Mosaic Blur brush to redact faces or license plates</li>
 *   <li>Custom rounded pill text/emoji stamp overlays</li>
 *   <li>Undo stack, Android 15-safe SAF gallery staging, and direct {@code DCIM/Locket} export</li>
 * </ol>
 */
final class LocketPhotoEditorDialog extends Dialog {

    static final int TOOL_DRAW = 0;
    static final int TOOL_MOSAIC = 1;

    private static final int[] PALETTE = {
            0xFFFFB800, // Locket Gold
            0xFFFFFFFF, // White
            0xFFFF3B30, // Red
            0xFF00E5FF, // Cyan
            0xFFFF4DA6, // Pink
            0xFF34C759, // Green
            0xFFAF52DE, // Purple
            0xFF141416, // Black
    };

    private static final class DrawStroke {
        final Path path;
        final int color;
        final float strokeWidthPx;

        DrawStroke(Path path, int color, float strokeWidthPx) {
            this.path = path;
            this.color = color;
            this.strokeWidthPx = strokeWidthPx;
        }
    }

    private static final class MosaicRect {
        final RectF normRect; // normalized [0..1]
        final int blockPx;

        MosaicRect(RectF normRect, int blockPx) {
            this.normRect = normRect;
            this.blockPx = blockPx;
        }
    }

    private static final float[] BRUSH_WIDTH_FACTORS = {0.008f, 0.014f, 0.026f};
    private static final String[] BRUSH_WIDTH_LABELS = {"S", "M", "L"};

    private static final class TextStamp {
        final String text;
        float normX;
        float normY;
        final int accentColor;

        TextStamp(String text, float normX, float normY, int accentColor) {
            this.text = text;
            this.normX = normX;
            this.normY = normY;
            this.accentColor = accentColor;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private File initialFile;
    private File stagedFile;

    private Bitmap sourceBitmap;
    private Bitmap workingBitmap;
    private EditorCanvasView canvasView;
    private TextView drawToolChip;
    private TextView mosaicToolChip;
    private final List<View> colorSwatches = new ArrayList<>();
    private final List<TextView> widthChips = new ArrayList<>();

    private int activeTool = TOOL_DRAW;
    private int activeColor = PALETTE[0];
    private float brushWidthFactor = BRUSH_WIDTH_FACTORS[1]; // normalized to canvas width

    private final List<Object> undoHistory = new ArrayList<>(); // DrawStroke | MosaicRect | TextStamp | StickerItem
    private final java.util.concurrent.ExecutorService stickerWorker =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "LocketEditorSticker");
                t.setDaemon(true);
                return t;
            });
    private volatile boolean dismissed;

    LocketPhotoEditorDialog(Activity activity, LocketTheme theme, File initialFile) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.initialFile = initialFile;
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    public void dismiss() {
        dismissed = true;
        stickerWorker.shutdown();
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        for (Object op : undoHistory) {
            recycleStickerIfNeeded(op);
        }
        undoHistory.clear();
        workingBitmap = null;
        sourceBitmap = null;
        if (stagedFile != null && stagedFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            stagedFile.delete();
        }
    }

    private static void recycleStickerIfNeeded(Object op) {
        if (op instanceof LocketStickerEngine.StickerItem) {
            Bitmap png = ((LocketStickerEngine.StickerItem) op).customPng;
            if (png != null && !png.isRecycled()) {
                png.recycle();
            }
        }
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setOnClickListener(v -> {});
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(6);
        sheet.addView(handle, hlp);

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(18), theme.dp(4), theme.dp(14), theme.dp(8));
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🎨 Xưởng Vẽ Tay & Làm Mờ Riêng Tư", "🎨 Doodle & Privacy Blur Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(10), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(28));
        scroll.addView(content);

        // Touch Canvas square
        int canvasSide = Math.min(theme.dp(275), hostActivity.getResources().getDisplayMetrics().widthPixels - theme.dp(40));
        canvasView = new EditorCanvasView(hostActivity);
        canvasView.setContentDescription("zaxor_editor_canvas");
        GradientDrawable cvBg = new GradientDrawable();
        cvBg.setColor(0xFF101014);
        cvBg.setCornerRadius(theme.dp(16));
        canvasView.setBackground(cvBg);
        canvasView.setClipToOutline(true);
        LinearLayout.LayoutParams cvLp = new LinearLayout.LayoutParams(canvasSide, canvasSide);
        cvLp.gravity = Gravity.CENTER_HORIZONTAL;
        cvLp.bottomMargin = theme.dp(12);
        content.addView(canvasView, cvLp);

        // Tool bar row: Draw | Privacy Blur | Add Stamp | Undo | Clear
        LinearLayout toolRow = new LinearLayout(hostActivity);
        toolRow.setOrientation(LinearLayout.HORIZONTAL);
        drawToolChip = buildToolChip(LocketI18n.tr("✏️ Vẽ tay", "✏️ Draw"));
        drawToolChip.setOnClickListener(v -> {
            activeTool = TOOL_DRAW;
            updateToolStyles();
        });
        mosaicToolChip = buildToolChip(LocketI18n.tr("🟦 Làm mờ", "🟦 Blur"));
        mosaicToolChip.setOnClickListener(v -> {
            activeTool = TOOL_MOSAIC;
            updateToolStyles();
        });
        TextView stampChip = buildToolChip(LocketI18n.tr("🏷 Chữ", "🏷 Text"));
        styleToolChip(stampChip, false);
        stampChip.setOnClickListener(v -> promptAddStamp());

        TextView undoChip = buildToolChip(LocketI18n.tr("↩ Lùi", "↩ Undo"));
        styleToolChip(undoChip, false);
        undoChip.setOnClickListener(v -> {
            if (!undoHistory.isEmpty()) {
                Object removed = undoHistory.remove(undoHistory.size() - 1);
                recycleStickerIfNeeded(removed);
                rebuildWorkingBitmap();
            }
        });

        TextView clearChip = buildToolChip(LocketI18n.tr("🗑 Xóa", "🗑 Clear"));
        styleToolChip(clearChip, false);
        clearChip.setOnClickListener(v -> {
            for (Object op : undoHistory) {
                recycleStickerIfNeeded(op);
            }
            undoHistory.clear();
            rebuildWorkingBitmap();
        });

        View[] tools = {drawToolChip, mosaicToolChip, stampChip, undoChip, clearChip};
        for (int i = 0; i < tools.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = theme.dp(5);
            toolRow.addView(tools[i], lp);
        }
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = theme.dp(10);
        content.addView(toolRow, trLp);

        // Color swatches + S/M/L stroke width chips row
        LinearLayout swatchRow = new LinearLayout(hostActivity);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        swatchRow.setGravity(Gravity.CENTER);
        for (int i = 0; i < PALETTE.length; i++) {
            final int col = PALETTE[i];
            View sw = new View(hostActivity);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(theme.dp(26), theme.dp(26));
            if (i > 0) slp.leftMargin = theme.dp(6);
            sw.setOnClickListener(v -> {
                activeColor = col;
                activeTool = TOOL_DRAW;
                updateToolStyles();
            });
            swatchRow.addView(sw, slp);
            colorSwatches.add(sw);
        }
        for (int i = 0; i < BRUSH_WIDTH_FACTORS.length; i++) {
            final float factor = BRUSH_WIDTH_FACTORS[i];
            TextView wChip = new TextView(hostActivity);
            wChip.setText(BRUSH_WIDTH_LABELS[i]);
            wChip.setGravity(Gravity.CENTER);
            wChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            wChip.setTypeface(Typeface.DEFAULT_BOLD);
            wChip.setOnClickListener(v -> {
                brushWidthFactor = factor;
                activeTool = TOOL_DRAW;
                updateToolStyles();
            });
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(theme.dp(28), theme.dp(28));
            wlp.leftMargin = i == 0 ? theme.dp(10) : theme.dp(4);
            swatchRow.addView(wChip, wlp);
            widthChips.add(wChip);
        }
        LinearLayout.LayoutParams swRowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swRowLp.bottomMargin = theme.dp(10);
        content.addView(swatchRow, swRowLp);

        // Wave 13: Interactive Film/VN Sticker Pack & Transparent PNG Cutout Importer strip
        if (LocketStickerEngine.isFeatureActive()) {
            android.widget.HorizontalScrollView stScroll = new android.widget.HorizontalScrollView(hostActivity);
            stScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout stRow = new LinearLayout(hostActivity);
            stRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView pngBtn = buildToolChip(LocketI18n.tr("🖼️ +PNG", "🖼️ +PNG"));
            styleToolChip(pngBtn, true);
            pngBtn.setOnClickListener(v -> launchStickerPngPicker());
            LinearLayout.LayoutParams pngLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pngLp.rightMargin = theme.dp(6);
            stRow.addView(pngBtn, pngLp);

            for (int i = 0; i < LocketStickerEngine.BUILTIN_STICKERS.length; i++) {
                final int idx = i;
                TextView stChip = buildToolChip(LocketStickerEngine.BUILTIN_STICKERS[i][1]);
                styleToolChip(stChip, false);
                stChip.setOnClickListener(v -> {
                    LocketStickerEngine.StickerItem item = LocketStickerEngine.createBuiltinSticker(idx);
                    undoHistory.add(item);
                    rebuildWorkingBitmap();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.rightMargin = theme.dp(5);
                stRow.addView(stChip, clp);
            }
            stScroll.addView(stRow);
            LinearLayout.LayoutParams sslp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sslp.bottomMargin = theme.dp(10);
            content.addView(stScroll, sslp);
        }

        // Bottom buttons: Pick Photo | Export to DCIM/Locket
        LinearLayout bottomRow = new LinearLayout(hostActivity);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView pickBtn = buildButton(LocketI18n.tr("📂 Chọn ảnh", "📂 Pick Photo"), 0xFF28262E, LocketTheme.COLOR_WHITE);
        pickBtn.setOnClickListener(v -> launchPhotoPicker());
        bottomRow.addView(pickBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView saveBtn = buildButton(LocketI18n.tr("💾 Lưu DCIM/Locket", "💾 Save to Gallery"), LocketTheme.COLOR_GOLD, 0xFF14120B);
        saveBtn.setOnClickListener(v -> exportEditedPhoto());
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        sLp.leftMargin = theme.dp(8);
        bottomRow.addView(saveBtn, sLp);
        content.addView(bottomRow);

        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            content.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), Math.max(theme.dp(28), bottom + theme.dp(16)));
            return insets;
        });

        loadInitialBitmap();
        updateToolStyles();
    }

    private void loadInitialBitmap() {
        Bitmap loaded = null;
        if (initialFile != null && initialFile.isFile()) {
            loaded = decodeSquare(initialFile, 1200);
        }
        if (loaded == null) {
            loaded = LocketLutEngine.createPreviewSampleCard(1080, 1080);
        }
        replaceSourceBitmap(loaded);
    }

    private void replaceSourceBitmap(Bitmap bmp) {
        sourceBitmap = bmp;
        undoHistory.clear();
        rebuildWorkingBitmap();
    }

    private void launchPhotoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            // Stage immediately inside callback so Android 15 transient SAF permission never breaks decoding!
            File staged = stageUriToCache(data.getData());
            if (staged != null) {
                if (stagedFile != null && stagedFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    stagedFile.delete();
                }
                stagedFile = staged;
                Bitmap decoded = decodeSquare(staged, 1200);
                if (decoded != null) {
                    replaceSourceBitmap(decoded);
                    Toast.makeText(hostActivity, LocketI18n.tr("Đã tải ảnh vào Xưởng sửa!", "Photo loaded into editor!"), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private File stageUriToCache(Uri uri) {
        try {
            File dir = new File(hostActivity.getCacheDir(), "zaxor_editor");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            File dst = new File(dir, "edit_" + System.currentTimeMillis() + ".img");
            try (InputStream is = hostActivity.getContentResolver().openInputStream(uri);
                 FileOutputStream fos = new FileOutputStream(dst)) {
                if (is == null) return null;
                byte[] buf = new byte[16384];
                long total = 0L;
                int r;
                while ((r = is.read(buf)) != -1) {
                    total += r;
                    if (total > 24L * 1024L * 1024L) {
                        throw new IOException("Image exceeds 24 MB safety limit");
                    }
                    fos.write(buf, 0, r);
                }
                fos.flush();
            } catch (Throwable t) {
                //noinspection ResultOfMethodCallIgnored
                dst.delete();
                throw t;
            }
            return dst.length() > 64L ? dst : null;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoEditor", "Stage failed: " + t.getMessage());
            return null;
        }
    }

    private void promptAddStamp() {
        EditText input = new EditText(hostActivity);
        input.setHint(LocketI18n.tr("Nhập chữ / emoji đóng lên ảnh...", "Type text or emoji stamp..."));
        input.setSingleLine(true);
        new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(LocketI18n.tr("🏷 Thêm Nhãn Chữ", "🏷 Add Text Stamp"))
                .setView(input)
                .setPositiveButton(LocketI18n.tr("Thêm", "Add"), (d, w) -> {
                    String txt = input.getText().toString().trim();
                    if (!txt.isEmpty()) {
                        float ny = Math.min(0.84f, 0.22f + (undoHistory.size() % 5) * 0.14f);
                        undoHistory.add(new TextStamp(txt, 0.5f, ny, activeColor));
                        rebuildWorkingBitmap();
                    }
                })
                .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                .show();
    }

    private void rebuildWorkingBitmapExcluding(Object excludedOp) {
        if (sourceBitmap == null || sourceBitmap.isRecycled()) {
            return;
        }
        if (excludedOp == null) {
            workingBitmap = renderComposition(sourceBitmap, undoHistory);
        } else {
            List<Object> filtered = new ArrayList<>(undoHistory.size());
            for (Object op : undoHistory) {
                if (op != excludedOp) filtered.add(op);
            }
            workingBitmap = renderComposition(sourceBitmap, filtered);
        }
        if (canvasView != null) {
            canvasView.invalidate();
        }
    }

    /** Applies all Mosaic blur blocks, freehand strokes, and text stamps onto a clean copy of sourceBitmap. */
    private void rebuildWorkingBitmap() {
        rebuildWorkingBitmapExcluding(null);
    }

    /** Pure composition helper rendering mosaic regions, doodle paths & stamps cleanly at any resolution. */
    static Bitmap renderComposition(Bitmap base, List<Object> ops) {
        Bitmap out = base.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth();
        int h = out.getHeight();
        Canvas c = new Canvas(out);

        for (Object op : ops) {
            if (op instanceof MosaicRect) {
                MosaicRect mr = (MosaicRect) op;
                applyMosaicToRegion(out, mr.normRect, mr.blockPx);
            } else if (op instanceof DrawStroke) {
                DrawStroke ds = (DrawStroke) op;
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setColor(ds.color);
                // Path stored in normalized [0..1] space -> scale onto bitmap canvas
                c.save();
                c.scale(w, h);
                p.setStrokeWidth(Math.max(0.004f, ds.strokeWidthPx));
                c.drawPath(ds.path, p);
                c.restore();
            } else if (op instanceof TextStamp) {
                TextStamp st = (TextStamp) op;
                TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                tp.setTextSize(Math.max(24f, w * 0.044f));
                tp.setTypeface(Typeface.DEFAULT_BOLD);
                tp.setColor(Color.WHITE);
                int maxTextW = Math.max(80, Math.round(w * 0.80f));
                StaticLayout layout = StaticLayout.Builder.obtain(st.text, 0, st.text.length(), tp, maxTextW)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setMaxLines(3)
                        .setEllipsize(TextUtils.TruncateAt.END)
                        .build();
                float maxLineW = 0f;
                for (int li = 0; li < layout.getLineCount(); li++) {
                    maxLineW = Math.max(maxLineW, layout.getLineWidth(li));
                }
                float textBlockW = Math.max(24f, Math.min(maxTextW, maxLineW));
                float textBlockH = layout.getHeight();
                float padH = w * 0.036f;
                float padV = h * 0.018f;
                float pillW = textBlockW + padH * 2f;
                float pillH = textBlockH + padV * 2f;
                float cx = Math.max(pillW * 0.5f + w * 0.03f, Math.min(w - pillW * 0.5f - w * 0.03f, w * st.normX));
                float cy = Math.max(pillH * 0.5f + h * 0.03f, Math.min(h - pillH * 0.5f - h * 0.03f, h * st.normY));
                RectF pill = new RectF(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f);
                float radius = Math.min(pillH * 0.5f, w * 0.055f);
                Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
                bg.setColor(0xC8141418);
                c.drawRoundRect(pill, radius, radius, bg);
                Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(Math.max(2f, w * 0.0035f));
                border.setColor((st.accentColor & 0x00FFFFFF) | 0xDD000000);
                c.drawRoundRect(pill, radius, radius, border);
                c.save();
                c.translate(cx - maxTextW * 0.5f, cy - textBlockH * 0.5f);
                layout.draw(c);
                c.restore();
            } else if (op instanceof LocketStickerEngine.StickerItem) {
                LocketStickerEngine.drawSticker(c, (LocketStickerEngine.StickerItem) op, w, h, false);
            }
        }
        return out;
    }

    private void launchStickerPngPicker() {
        if (dismissed || stickerWorker.isShutdown()) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("image/*");
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (dismissed || stickerWorker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            final InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(data.getData());
            } catch (Throwable ignored) {
                return;
            }
            if (openedIn == null) return;
            stickerWorker.execute(() -> {
                Bitmap png = null;
                try (InputStream in = openedIn) {
                    png = LocketStickerEngine.decodeStickerStream(in, 512);
                } catch (Throwable ignored) {
                }
                final Bitmap decoded = png;
                if (decoded == null) return;
                hostActivity.runOnUiThread(() -> {
                    if (dismissed || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        if (!decoded.isRecycled()) decoded.recycle();
                        return;
                    }
                    LocketStickerEngine.StickerItem item = new LocketStickerEngine.StickerItem(
                            "png_" + System.currentTimeMillis(), "PNG", 0, 0, decoded, 0.5f, 0.45f, 1.0f, 0f);
                    undoHistory.add(item);
                    rebuildWorkingBitmap();
                });
            });
        });
    }

    /** Real block-average pixelation on [bmp] within normalized rectangle [normRect] for privacy redaction. */
    static void applyMosaicToRegion(Bitmap bmp, RectF normRect, int blockPx) {
        if (bmp == null || normRect == null) return;
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int step = Math.max(8, Math.min(64, blockPx));
        int x0 = Math.max(0, ((int) (normRect.left * w) / step) * step);
        int y0 = Math.max(0, ((int) (normRect.top * h) / step) * step);
        int x1 = Math.min(w, (int) Math.ceil(normRect.right * w));
        int y1 = Math.min(h, (int) Math.ceil(normRect.bottom * h));
        if (x1 <= x0 || y1 <= y0) return;

        int rw = x1 - x0;
        int rh = y1 - y0;
        int[] pixels = new int[rw * rh];
        bmp.getPixels(pixels, 0, rw, x0, y0, rw, rh);
        for (int by = 0; by < rh; by += step) {
            int bh = Math.min(step, rh - by);
            for (int bx = 0; bx < rw; bx += step) {
                int bw = Math.min(step, rw - bx);
                long sr = 0, sg = 0, sb = 0;
                int count = 0;
                for (int dy = 0; dy < bh; dy++) {
                    int row = (by + dy) * rw + bx;
                    for (int dx = 0; dx < bw; dx++) {
                        int p = pixels[row + dx];
                        sr += (p >>> 16) & 0xFF;
                        sg += (p >>> 8) & 0xFF;
                        sb += p & 0xFF;
                        count++;
                    }
                }
                if (count == 0) continue;
                int avg = 0xFF000000 | ((int) (sr / count) << 16) | ((int) (sg / count) << 8) | (int) (sb / count);
                for (int dy = 0; dy < bh; dy++) {
                    int row = (by + dy) * rw + bx;
                    for (int dx = 0; dx < bw; dx++) {
                        pixels[row + dx] = avg;
                    }
                }
            }
        }
        bmp.setPixels(pixels, 0, rw, x0, y0, rw, rh);
    }

    private void exportEditedPhoto() {
        if (workingBitmap == null || workingBitmap.isRecycled()) {
            return;
        }
        try {
            String path = saveJpegToGallery(hostActivity, workingBitmap);
            LocketPatchesLogger.info("PhotoEditor", "Exported edited photo -> " + path + " (" + workingBitmap.getWidth() + "x" + workingBitmap.getHeight() + ")");
            Toast.makeText(hostActivity, LocketI18n.tr("Đã lưu ảnh sửa: " + path, "Saved edited photo: " + path), Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Toast.makeText(hostActivity, LocketI18n.tr("Xuất ảnh thất bại: ", "Export failed: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static String saveJpegToGallery(Context ctx, Bitmap bmp) throws IOException {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String name = "Locket_Edited_" + stamp + ".jpg";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            cv.put("relative_path", Environment.DIRECTORY_DCIM + "/Locket");
            cv.put("is_pending", 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            String relLabel = "DCIM/Locket/";
            if (uri == null) {
                cv.put("relative_path", Environment.DIRECTORY_PICTURES + "/Locket");
                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                relLabel = "Pictures/Locket/";
            }
            if (uri == null) throw new IOException("MediaStore insert null");
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) throw new IOException("openOutputStream null");
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, os);
                os.flush();
            } catch (IOException ex) {
                cr.delete(uri, null, null);
                throw ex;
            }
            ContentValues fin = new ContentValues();
            fin.put("is_pending", 0);
            cr.update(uri, fin, null, null);
            return relLabel + name;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create DCIM/Locket");
        File dst = new File(dir, name);
        try (FileOutputStream fos = new FileOutputStream(dst)) {
            bmp.compress(Bitmap.CompressFormat.JPEG, 95, fos);
            fos.flush();
        }
        MediaScannerConnection.scanFile(ctx.getApplicationContext(), new String[]{dst.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
        return "DCIM/Locket/" + name;
    }

    private void updateToolStyles() {
        styleToolChip(drawToolChip, activeTool == TOOL_DRAW);
        styleToolChip(mosaicToolChip, activeTool == TOOL_MOSAIC);
        for (int i = 0; i < colorSwatches.size(); i++) {
            boolean sel = activeTool == TOOL_DRAW && PALETTE[i] == activeColor;
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(PALETTE[i]);
            gd.setStroke(theme.dp(sel ? 3 : 1), sel ? LocketTheme.COLOR_GOLD : 0x55FFFFFF);
            colorSwatches.get(i).setBackground(gd);
        }
        for (int i = 0; i < widthChips.size() && i < BRUSH_WIDTH_FACTORS.length; i++) {
            boolean sel = Math.abs(brushWidthFactor - BRUSH_WIDTH_FACTORS[i]) < 0.001f;
            styleToolChip(widthChips.get(i), sel);
        }
    }

    private TextView buildToolChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(4), theme.dp(9), theme.dp(4), theme.dp(9));
        tv.setSingleLine(true);
        return tv;
    }

    private void styleToolChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(11));
        bg.setColor(active ? 0x33FFB800 : 0xFF1F1E24);
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : 0x26FFFFFF);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
    }

    private TextView buildButton(String text, int bgColor, int fgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        return btn;
    }

    private static Bitmap decodeSquare(File f, int maxSide) {
        try {
            Bitmap raw = LocketBitmapLoader.decodeOriented(f, maxSide * 2);
            if (raw == null) return null;
            int sq = Math.min(raw.getWidth(), raw.getHeight());
            int lx = (raw.getWidth() - sq) / 2;
            int ty = (raw.getHeight() - sq) / 2;
            int target = Math.min(maxSide, sq);
            Bitmap out = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            c.drawBitmap(raw, new Rect(lx, ty, lx + sq, ty + sq), new Rect(0, 0, target, target),
                    new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
            raw.recycle();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Interactive touch canvas capturing freehand paths & privacy mosaic drag regions in normalized coordinates. */
    private final class EditorCanvasView extends View {
        private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint liveStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mosaicPreviewPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Path activeNormPath;
        private float startNx, startNy, curNx, curNy;
        private boolean draggingMosaic;
        private TextStamp draggingStamp;
        private float stampOrigNx, stampOrigNy;
        private LocketStickerEngine.StickerItem activeSticker;
        private float stickerLastX, stickerLastY;
        private float pinchLastDist;
        private float pinchLastAngle;

        private LocketStickerEngine.StickerItem hitTestSticker(float nx, float ny) {
            for (int i = undoHistory.size() - 1; i >= 0; i--) {
                Object op = undoHistory.get(i);
                if (op instanceof LocketStickerEngine.StickerItem) {
                    LocketStickerEngine.StickerItem st = (LocketStickerEngine.StickerItem) op;
                    if (LocketStickerEngine.hitTest(st, nx, ny)) {
                        return st;
                    }
                }
            }
            return null;
        }

        private TextStamp hitTestStamp(float nx, float ny) {
            for (int i = undoHistory.size() - 1; i >= 0; i--) {
                Object op = undoHistory.get(i);
                if (op instanceof TextStamp) {
                    TextStamp st = (TextStamp) op;
                    if (Math.abs(nx - st.normX) <= 0.30f && Math.abs(ny - st.normY) <= 0.085f) {
                        return st;
                    }
                }
            }
            return null;
        }

        EditorCanvasView(Context ctx) {
            super(ctx);
            liveStrokePaint.setStyle(Paint.Style.STROKE);
            liveStrokePaint.setStrokeCap(Paint.Cap.ROUND);
            liveStrokePaint.setStrokeJoin(Paint.Join.ROUND);
            mosaicPreviewPaint.setStyle(Paint.Style.STROKE);
            mosaicPreviewPaint.setStrokeWidth(4f);
            mosaicPreviewPaint.setColor(0xFFFFB800);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int vw = getWidth();
            int vh = getHeight();
            if (vw <= 0 || vh <= 0) return;
            if (workingBitmap != null && !workingBitmap.isRecycled()) {
                canvas.drawBitmap(workingBitmap, null, new Rect(0, 0, vw, vh), bmpPaint);
            }
            if (activeSticker != null) {
                LocketStickerEngine.drawSticker(canvas, activeSticker, vw, vh, true);
            }
            if (draggingStamp != null) {
                TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                tp.setTextSize(Math.max(18f, vw * 0.044f));
                tp.setTypeface(Typeface.DEFAULT_BOLD);
                tp.setColor(Color.WHITE);
                float tw = Math.min(vw * 0.78f, tp.measureText(draggingStamp.text));
                float pillW = tw + vw * 0.072f;
                float pillH = tp.getTextSize() + vh * 0.036f;
                float cx = Math.max(pillW * 0.5f + vw * 0.03f, Math.min(vw - pillW * 0.5f - vw * 0.03f, vw * draggingStamp.normX));
                float cy = Math.max(pillH * 0.5f + vh * 0.03f, Math.min(vh - pillH * 0.5f - vh * 0.03f, vh * draggingStamp.normY));
                RectF pill = new RectF(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f);
                Paint pBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                pBg.setColor(0xC8141418);
                canvas.drawRoundRect(pill, pillH * 0.5f, pillH * 0.5f, pBg);
                Paint pBd = new Paint(Paint.ANTI_ALIAS_FLAG);
                pBd.setStyle(Paint.Style.STROKE);
                pBd.setStrokeWidth(Math.max(2f, vw * 0.004f));
                pBd.setColor((draggingStamp.accentColor & 0x00FFFFFF) | 0xDD000000);
                canvas.drawRoundRect(pill, pillH * 0.5f, pillH * 0.5f, pBd);
                tp.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(draggingStamp.text, cx, cy + tp.getTextSize() * 0.35f, tp);
            }
            if (activeNormPath != null) {
                canvas.save();
                canvas.scale(vw, vh);
                liveStrokePaint.setColor(activeColor);
                liveStrokePaint.setStrokeWidth(brushWidthFactor);
                canvas.drawPath(activeNormPath, liveStrokePaint);
                canvas.restore();
            }
            if (draggingMosaic) {
                float l = Math.min(startNx, curNx) * vw;
                float t = Math.min(startNy, curNy) * vh;
                float r = Math.max(startNx, curNx) * vw;
                float b = Math.max(startNy, curNy) * vh;
                canvas.drawRect(l, t, r, b, mosaicPreviewPaint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int vw = getWidth();
            int vh = getHeight();
            if (vw <= 0 || vh <= 0) return false;
            getParent().requestDisallowInterceptTouchEvent(true);
            float nx = Math.max(0f, Math.min(1f, event.getX() / (float) vw));
            float ny = Math.max(0f, Math.min(1f, event.getY() / (float) vh));

            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                LocketStickerEngine.StickerItem hitSticker = hitTestSticker(nx, ny);
                if (hitSticker != null) {
                    activeSticker = hitSticker;
                    stickerLastX = nx;
                    stickerLastY = ny;
                    pinchLastDist = 0f;
                    // Bake background once excluding activeSticker so 60-120Hz drags only invalidate()!
                    rebuildWorkingBitmapExcluding(activeSticker);
                    return true;
                }
                TextStamp hit = hitTestStamp(nx, ny);
                if (hit != null) {
                    draggingStamp = hit;
                    stampOrigNx = hit.normX;
                    stampOrigNy = hit.normY;
                    rebuildWorkingBitmapExcluding(draggingStamp);
                    return true;
                }
            }
            if (activeSticker != null) {
                int act = event.getActionMasked();
                if (act == MotionEvent.ACTION_POINTER_DOWN && event.getPointerCount() >= 2) {
                    float dx = event.getX(1) - event.getX(0);
                    float dy = event.getY(1) - event.getY(0);
                    pinchLastDist = (float) Math.hypot(dx, dy);
                    pinchLastAngle = (float) Math.toDegrees(Math.atan2(dy, dx));
                    return true;
                }
                if (act == MotionEvent.ACTION_POINTER_UP) {
                    pinchLastDist = 0f;
                    int liftedIdx = event.getActionIndex();
                    int remIdx = (liftedIdx == 0 && event.getPointerCount() > 1) ? 1 : 0;
                    stickerLastX = Math.max(0f, Math.min(1f, event.getX(remIdx) / (float) vw));
                    stickerLastY = Math.max(0f, Math.min(1f, event.getY(remIdx) / (float) vh));
                    return true;
                }
                if (act == MotionEvent.ACTION_MOVE) {
                    if (event.getPointerCount() >= 2) {
                        float dx = event.getX(1) - event.getX(0);
                        float dy = event.getY(1) - event.getY(0);
                        float dist = (float) Math.hypot(dx, dy);
                        float ang = (float) Math.toDegrees(Math.atan2(dy, dx));
                        float scaleF = (pinchLastDist > 12f && dist > 12f) ? (dist / pinchLastDist) : 1f;
                        float dRot = pinchLastDist > 12f ? (ang - pinchLastAngle) : 0f;
                        activeSticker.applyTransformDelta(0f, 0f, scaleF, dRot);
                        pinchLastDist = dist;
                        pinchLastAngle = ang;
                    } else {
                        activeSticker.applyTransformDelta(nx - stickerLastX, ny - stickerLastY, 1f, 0f);
                        stickerLastX = nx;
                        stickerLastY = ny;
                    }
                    invalidate();
                    return true;
                }
                if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                    activeSticker = null;
                    pinchLastDist = 0f;
                    rebuildWorkingBitmap();
                    return true;
                }
                return true;
            }
            if (draggingStamp != null) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_MOVE:
                        draggingStamp.normX = Math.max(0.08f, Math.min(0.92f, nx));
                        draggingStamp.normY = Math.max(0.08f, Math.min(0.92f, ny));
                        invalidate();
                        return true;
                    case MotionEvent.ACTION_UP:
                        draggingStamp = null;
                        rebuildWorkingBitmap();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        draggingStamp.normX = stampOrigNx;
                        draggingStamp.normY = stampOrigNy;
                        draggingStamp = null;
                        rebuildWorkingBitmap();
                        return true;
                }
                return true;
            }

            if (activeTool == TOOL_DRAW) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        activeNormPath = new Path();
                        activeNormPath.moveTo(nx, ny);
                        invalidate();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (activeNormPath != null) {
                            activeNormPath.lineTo(nx, ny);
                            invalidate();
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (activeNormPath != null) {
                            activeNormPath.lineTo(nx, ny);
                            undoHistory.add(new DrawStroke(activeNormPath, activeColor, brushWidthFactor));
                            activeNormPath = null;
                            rebuildWorkingBitmap();
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        activeNormPath = null;
                        invalidate();
                        return true;
                }
            } else {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startNx = curNx = nx;
                        startNy = curNy = ny;
                        draggingMosaic = true;
                        invalidate();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        curNx = nx;
                        curNy = ny;
                        invalidate();
                        return true;
                    case MotionEvent.ACTION_UP:
                        draggingMosaic = false;
                        float l = Math.min(startNx, nx);
                        float t = Math.min(startNy, ny);
                        float r = Math.max(startNx, nx);
                        float b = Math.max(startNy, ny);
                        if (r - l < 0.04f) {
                            l = Math.max(0f, nx - 0.06f);
                            r = Math.min(1f, nx + 0.06f);
                        }
                        if (b - t < 0.04f) {
                            t = Math.max(0f, ny - 0.06f);
                            b = Math.min(1f, ny + 0.06f);
                        }
                        int blk = LocketPatchesSettings.getOptionInt(LocketPatchOption.EDITOR_MOSAIC_BLOCK_PX);
                        undoHistory.add(new MosaicRect(new RectF(l, t, r, b), blk));
                        rebuildWorkingBitmap();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        draggingMosaic = false;
                        invalidate();
                        return true;
                }
            }
            return super.onTouchEvent(event);
        }
    }
}
