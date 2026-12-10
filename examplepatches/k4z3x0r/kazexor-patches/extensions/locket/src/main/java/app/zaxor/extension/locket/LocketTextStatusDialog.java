/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketTextStatusDialog.java
// Java / Android API 26+ / Studio #24: Text-Only Aesthetic Locket / Quote Status Composer (1080x1080 + Next-Snap Staging)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive Studio #24 for composing Text-Only Aesthetic Lockets without covering the camera lens.
 * Supports 8 curated themes, emoji header presets, font size & alignment chips, live clock stamp,
 * instant {@code 1080x1080} export to {@code DCIM/Locket}, and 1-shot camera staging.
 */
final class LocketTextStatusDialog extends Dialog {

    private static final String[] EMOJI_PRESETS = {"✨", "🌙", "☕", "🧋", "❤️", "🎧", "🌧️", "🔥", "🫠", ""};
    private static final String[] SIZES = {"s", "m", "l", "xl"};

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private String selectedTheme;
    private String selectedEmoji;
    private String selectedSize;
    private String selectedAlign;
    private boolean showClock;
    private EditText bodyInput;
    private ImageView previewView;

    LocketTextStatusDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedTheme = LocketTextStatusRenderer.normalizeTheme(
                LocketPatchesSettings.getOptionString(LocketPatchOption.TEXT_STATUS_THEME));
        this.selectedEmoji = LocketPatchesSettings.getExtraString(LocketTextStatusRenderer.PREF_TEXT_EMOJI, "✨");
        this.selectedSize = LocketPatchesSettings.getExtraString(LocketTextStatusRenderer.PREF_TEXT_SIZE, "m");
        this.selectedAlign = LocketPatchesSettings.getExtraString(LocketTextStatusRenderer.PREF_TEXT_ALIGN, "center");
        this.showClock = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TEXT_STATUS_STAMP_CLOCK);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        refreshPreview();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    private volatile boolean stopped;
    private Bitmap lastPreviewBitmap;
    private final Runnable debouncedPreview = this::refreshPreview;

    @Override
    protected void onStop() {
        stopped = true;
        if (previewView != null) {
            previewView.removeCallbacks(debouncedPreview);
            previewView.setImageDrawable(null);
        }
        if (lastPreviewBitmap != null && !lastPreviewBitmap.isRecycled()) {
            lastPreviewBitmap.recycle();
            lastPreviewBitmap = null;
        }
        worker.shutdown();
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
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
        hlp.bottomMargin = theme.dp(8);
        sheet.addView(handle, hlp);

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("✍️ Studio Locket Chữ & Tâm Trạng", "✍️ Text-Only Locket Status Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        final int baseBottomPad = theme.dp(34);
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        // Square preview
        previewView = new ImageView(hostActivity);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams pvlp = new LinearLayout.LayoutParams(theme.dp(188), theme.dp(188));
        pvlp.gravity = Gravity.CENTER_HORIZONTAL;
        pvlp.bottomMargin = theme.dp(12);
        body.addView(previewView, pvlp);

        // Text input
        bodyInput = new EditText(hostActivity);
        bodyInput.setHint(LocketI18n.tr(
                "Nhập tâm trạng, trích dẫn hoặc rủ bạn đi chơi...",
                "Type your mood quote, status note, or shoutout..."));
        bodyInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        bodyInput.setTextColor(Color.WHITE);
        bodyInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        bodyInput.setMinLines(2);
        bodyInput.setMaxLines(4);
        bodyInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF23232A);
        inBg.setCornerRadius(theme.dp(14));
        bodyInput.setBackground(inBg);
        bodyInput.setText(LocketPatchesSettings.getExtraString(
                LocketTextStatusRenderer.PREF_TEXT_BODY,
                LocketI18n.tr("Ai đi trà sữa không? 🧋✨", "Anyone up for coffee? ☕✨")));
        bodyInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (previewView != null) {
                    previewView.removeCallbacks(debouncedPreview);
                    previewView.postDelayed(debouncedPreview, 120L);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.bottomMargin = theme.dp(10);
        body.addView(bodyInput, ilp);

        // Theme swatches
        HorizontalScrollView themeScroll = new HorizontalScrollView(hostActivity);
        themeScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout themeRow = new LinearLayout(hostActivity);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        for (final String tid : LocketTextStatusRenderer.THEME_IDS) {
            int[] pal = LocketTextStatusRenderer.resolveThemeColors(tid);
            TextView chip = new TextView(hostActivity);
            chip.setText(formatThemeShort(tid));
            chip.setTextColor(pal[3]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(theme.dp(11), theme.dp(7), theme.dp(11), theme.dp(7));
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{pal[0], pal[1]});
            bg.setCornerRadius(theme.dp(14));
            bg.setStroke(theme.dp(tid.equals(selectedTheme) ? 2 : 1),
                    tid.equals(selectedTheme) ? accent : 0x44FFFFFF);
            chip.setBackground(bg);
            chip.setOnClickListener(v -> {
                selectedTheme = tid;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.TEXT_STATUS_THEME, tid);
                refreshPreview();
                if (onChanged != null) onChanged.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(6);
            themeRow.addView(chip, clp);
        }
        themeScroll.addView(themeRow);
        LinearLayout.LayoutParams tslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tslp.bottomMargin = theme.dp(8);
        body.addView(themeScroll, tslp);

        // Emoji quick strip
        HorizontalScrollView emojiScroll = new HorizontalScrollView(hostActivity);
        emojiScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout emojiRow = new LinearLayout(hostActivity);
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        for (final String em : EMOJI_PRESETS) {
            TextView chip = new TextView(hostActivity);
            chip.setText(em.isEmpty() ? LocketI18n.tr("Ẩn", "None") : em);
            chip.setTextColor(Color.WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, em.isEmpty() ? 12f : 16f);
            chip.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF282832);
            bg.setCornerRadius(theme.dp(12));
            chip.setBackground(bg);
            chip.setOnClickListener(v -> {
                selectedEmoji = em;
                refreshPreview();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(6);
            emojiRow.addView(chip, clp);
        }
        emojiScroll.addView(emojiRow);
        LinearLayout.LayoutParams eslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eslp.bottomMargin = theme.dp(8);
        body.addView(emojiScroll, eslp);

        // Size & Align & Clock controls row
        LinearLayout optRow = new LinearLayout(hostActivity);
        optRow.setOrientation(LinearLayout.HORIZONTAL);
        optRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView[] sizeChips = new TextView[SIZES.length];
        for (int i = 0; i < SIZES.length; i++) {
            final String sz = SIZES[i];
            TextView b = buildMiniChip(sz.toUpperCase(java.util.Locale.ROOT));
            sizeChips[i] = b;
            b.setOnClickListener(v -> {
                selectedSize = sz;
                for (int j = 0; j < SIZES.length; j++) {
                    boolean active = SIZES[j].equals(selectedSize);
                    GradientDrawable sbg = new GradientDrawable();
                    sbg.setColor(active ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF282832);
                    sbg.setCornerRadius(theme.dp(10));
                    sbg.setStroke(theme.dp(active ? 2 : 1), active ? accent : 0x26FFFFFF);
                    sizeChips[j].setBackground(sbg);
                    sizeChips[j].setTextColor(active ? accent : Color.WHITE);
                }
                refreshPreview();
            });
            boolean active = sz.equals(selectedSize);
            GradientDrawable sbg = new GradientDrawable();
            sbg.setColor(active ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF282832);
            sbg.setCornerRadius(theme.dp(10));
            sbg.setStroke(theme.dp(active ? 2 : 1), active ? accent : 0x26FFFFFF);
            b.setBackground(sbg);
            b.setTextColor(active ? accent : Color.WHITE);
            optRow.addView(b);
        }
        TextView alignBtn = buildMiniChip(LocketI18n.tr("Căn lề", "Align"));
        alignBtn.setOnClickListener(v -> {
            selectedAlign = "center".equals(selectedAlign) ? "left" : "center";
            refreshPreview();
        });
        optRow.addView(alignBtn);

        TextView clockBtn = buildMiniChip(LocketI18n.tr("Giờ", "Clock"));
        clockBtn.setOnClickListener(v -> {
            showClock = !showClock;
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.TEXT_STATUS_STAMP_CLOCK, showClock);
            refreshPreview();
        });
        optRow.addView(clockBtn);
        LinearLayout.LayoutParams orlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        orlp.bottomMargin = theme.dp(12);
        body.addView(optRow, orlp);

        // Export + Stage as Next Capture buttons
        LinearLayout ctaRow = new LinearLayout(hostActivity);
        ctaRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("Lưu 1080px", "Save 1080px"));
        saveBtn.setTextColor(Color.WHITE);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(0xFF2B2B35);
        sbBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(sbBg);
        saveBtn.setOnClickListener(v -> exportStatusAsync(false));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sblp.rightMargin = theme.dp(8);
        ctaRow.addView(saveBtn, sblp);

        TextView stageBtn = new TextView(hostActivity);
        stageBtn.setText(LocketI18n.tr("Nạp vào Camera ngay", "Stage Next Snap"));
        stageBtn.setTextColor(Color.BLACK);
        stageBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        stageBtn.setTypeface(Typeface.DEFAULT_BOLD);
        stageBtn.setGravity(Gravity.CENTER);
        stageBtn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        GradientDrawable stBg = new GradientDrawable();
        stBg.setColor(accent);
        stBg.setCornerRadius(theme.dp(14));
        stageBtn.setBackground(stBg);
        stageBtn.setOnClickListener(v -> exportStatusAsync(true));
        ctaRow.addView(stageBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
        body.addView(ctaRow);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private TextView buildMiniChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF292934);
        bg.setCornerRadius(theme.dp(10));
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static String formatThemeShort(String id) {
        switch (id) {
            case LocketTextStatusRenderer.THEME_IOS_NOTE: return "iOS Note";
            case LocketTextStatusRenderer.THEME_AURORA: return "Aurora";
            case LocketTextStatusRenderer.THEME_FROSTED_OBSIDIAN: return "Obsidian";
            case LocketTextStatusRenderer.THEME_SUNSET_PEACH: return "Sunset";
            case LocketTextStatusRenderer.THEME_MATCHA_CREAM: return "Matcha";
            case LocketTextStatusRenderer.THEME_CYBER_NEON: return "Neon";
            case LocketTextStatusRenderer.THEME_MINIMAL_SNOW: return "Snow";
            default: return "Gold";
        }
    }

    private void refreshPreview() {
        if (stopped || previewView == null) return;
        String text = bodyInput != null ? bodyInput.getText().toString() : "";
        Bitmap bmp = LocketTextStatusRenderer.renderStatusCard(
                text, selectedEmoji, selectedTheme, selectedSize, selectedAlign, showClock, 420);
        Bitmap prev = lastPreviewBitmap;
        lastPreviewBitmap = bmp;
        previewView.setImageBitmap(bmp);
        if (prev != null && prev != bmp && !prev.isRecycled()) {
            prev.recycle();
        }
    }

    private void exportStatusAsync(final boolean stageForCamera) {
        if (stopped || worker.isShutdown()) return;
        final String text = bodyInput != null ? bodyInput.getText().toString() : "";
        LocketPatchesSettings.setExtraString(hostActivity, LocketTextStatusRenderer.PREF_TEXT_BODY, text);
        LocketPatchesSettings.setExtraString(hostActivity, LocketTextStatusRenderer.PREF_TEXT_EMOJI, selectedEmoji);
        LocketPatchesSettings.setExtraString(hostActivity, LocketTextStatusRenderer.PREF_TEXT_SIZE, selectedSize);
        LocketPatchesSettings.setExtraString(hostActivity, LocketTextStatusRenderer.PREF_TEXT_ALIGN, selectedAlign);
        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.TEXT_STATUS_STUDIO, true);
        if (onChanged != null) onChanged.run();

        worker.execute(() -> {
            if (stopped) return;
            Bitmap full = LocketTextStatusRenderer.renderStatusCard(
                    text, selectedEmoji, selectedTheme, selectedSize, selectedAlign, showClock, 1080);
            try {
                if (stageForCamera) {
                    LocketTextStatusRenderer.stageNextCameraReview(full);
                }
                String path = LocketTextStatusRenderer.exportToGallery(hostActivity, full);
                hostActivity.runOnUiThread(() -> {
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) return;
                    Toast.makeText(
                            hostActivity,
                            stageForCamera
                                    ? LocketI18n.tr("Đã nạp ảnh chữ! Bấm nút chụp để gửi thẳng lên Locket (cũng đã lưu thư viện).",
                                            "Staged! Tap shutter to send straight to Locket (also saved to gallery).")
                                    : LocketI18n.tr("Đã lưu ảnh chữ 1080px: " + path, "Saved 1080px status card: " + path),
                            Toast.LENGTH_LONG
                    ).show();
                    if (isShowing()) dismiss();
                });
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) return;
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr("Lỗi xuất ảnh: " + t.getMessage(), "Export failed: " + t.getMessage()),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            } finally {
                if (!full.isRecycled()) {
                    full.recycle();
                }
            }
        });
    }
}
