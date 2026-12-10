/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDynamicBadgeDialog.java
// Java / Android API 26+ / Interactive Studio for Live Photo Badges (Battery %, Love Counter & Mini Music)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Studio for Live Dynamic Photo Badges: real-time preview of glassmorphic Battery %,
 * Love/Anniversary Day Counter, and Mini Music pills burned directly into captured Moment photos.
 */
final class LocketDynamicBadgeDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private boolean showBattery;
    private boolean showLove;
    private boolean showMusic;
    private String corner;

    private Bitmap baseSample;
    private Bitmap renderedPreview;
    private ImageView previewView;
    private EditText dateInput;
    private EditText labelInput;
    private final TextView[] cornerBtns = new TextView[4];

    private static final String[] CORNERS = {
            LocketDynamicBadgeEngine.POS_TOP_LEFT,
            LocketDynamicBadgeEngine.POS_TOP_RIGHT,
            LocketDynamicBadgeEngine.POS_BOTTOM_LEFT,
            LocketDynamicBadgeEngine.POS_BOTTOM_RIGHT,
    };

    LocketDynamicBadgeDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.showBattery = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_BATTERY);
        this.showLove = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_LOVE_DAYS);
        this.showMusic = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.BADGE_SHOW_MINI_MUSIC);
        this.corner = LocketDynamicBadgeEngine.normalizePosition(
                LocketPatchesSettings.getOptionString(LocketPatchOption.BADGE_POSITION));
        this.baseSample = createSampleBackdrop(512);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        renderPreview();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
        if (previewView != null) {
            previewView.setImageDrawable(null);
        }
        if (renderedPreview != null && renderedPreview != baseSample && !renderedPreview.isRecycled()) {
            renderedPreview.recycle();
        }
        renderedPreview = null;
        if (baseSample != null && !baseSample.isRecycled()) {
            baseSample.recycle();
        }
        baseSample = null;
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

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🔋 Studio Nhãn Động (Pin & Đếm Ngày)", "🔋 Live Photo Badges Studio"));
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
        final int baseBottomPad = theme.dp(36);
        body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        // 1. Live Rendered Photo Badge Preview
        previewView = new ImageView(hostActivity);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewView.setAdjustViewBounds(true);
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(theme.dp(200), theme.dp(200));
        pvp.gravity = Gravity.CENTER_HORIZONTAL;
        pvp.bottomMargin = theme.dp(14);
        body.addView(previewView, pvp);

        // 2. Toggle rows
        body.addView(buildToggleRow(
                LocketI18n.tr("🔋 Nhãn % Pin điện thoại thực tế", "🔋 Live Phone Battery % Pill"),
                showBattery,
                checked -> {
                    showBattery = checked;
                    LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.BADGE_SHOW_BATTERY, checked);
                    renderPreview();
                    notifyChanged();
                }
        ));
        body.addView(buildToggleRow(
                LocketI18n.tr("❤️ Nhãn Đếm Ngày Yêu / Kỷ Niệm (D+)", "❤️ Love / Anniversary Day Counter (D+)"),
                showLove,
                checked -> {
                    showLove = checked;
                    LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.BADGE_SHOW_LOVE_DAYS, checked);
                    renderPreview();
                    notifyChanged();
                }
        ));
        body.addView(buildToggleRow(
                LocketI18n.tr("🎵 Nhãn Nhạc Mini (từ Studio Nhạc)", "🎵 Mini Music Pill (from Music Studio)"),
                showMusic,
                checked -> {
                    showMusic = checked;
                    LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.BADGE_SHOW_MINI_MUSIC, checked);
                    renderPreview();
                    notifyChanged();
                }
        ));

        // 3. Corner placement
        body.addView(buildSectionLabel(LocketI18n.tr("GÓC HIỂN THỊ NHÃN TRÊN ẢNH", "BADGE CORNER PLACEMENT")));
        LinearLayout cornerRow = new LinearLayout(hostActivity);
        cornerRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] cornerLabels = {
                LocketI18n.tr("Trên trái", "Top-L"),
                LocketI18n.tr("Trên phải", "Top-R"),
                LocketI18n.tr("Dưới trái", "Bot-L"),
                LocketI18n.tr("Dưới phải", "Bot-R"),
        };
        for (int i = 0; i < CORNERS.length; i++) {
            final String cVal = CORNERS[i];
            TextView chip = buildChip(cornerLabels[i], cVal.equals(corner), accent);
            cornerBtns[i] = chip;
            chip.setOnClickListener(v -> {
                corner = cVal;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BADGE_POSITION, cVal);
                refreshCorners(accent);
                renderPreview();
                notifyChanged();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, theme.dp(36), 1f);
            if (i > 0) clp.leftMargin = theme.dp(6);
            cornerRow.addView(chip, clp);
        }
        LinearLayout.LayoutParams crlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crlp.bottomMargin = theme.dp(14);
        body.addView(cornerRow, crlp);

        // 4. Love Counter Date & Label
        TextWatcher liveWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderPreview(); }
        };

        LinearLayout loveRow = new LinearLayout(hostActivity);
        loveRow.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout dateCol = new LinearLayout(hostActivity);
        dateCol.setOrientation(LinearLayout.VERTICAL);
        dateCol.addView(buildSectionLabel(LocketI18n.tr("NGÀY BẮT ĐẦU (YYYY-MM-DD)", "START DATE (YYYY-MM-DD)")));
        dateInput = buildInput(LocketDynamicBadgeEngine.getLoveStartDate(), "2025-01-01");
        dateInput.addTextChangedListener(liveWatcher);
        dateCol.addView(dateInput);
        LinearLayout.LayoutParams dclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dclp.rightMargin = theme.dp(6);
        loveRow.addView(dateCol, dclp);

        LinearLayout lblCol = new LinearLayout(hostActivity);
        lblCol.setOrientation(LinearLayout.VERTICAL);
        lblCol.addView(buildSectionLabel(LocketI18n.tr("DÒNG CHỮ KỶ NIỆM", "COUNTER LABEL")));
        labelInput = buildInput(LocketDynamicBadgeEngine.getLoveLabel(), "bên nhau");
        labelInput.addTextChangedListener(liveWatcher);
        lblCol.addView(labelInput);
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lclp.leftMargin = theme.dp(6);
        loveRow.addView(lblCol, lclp);

        LinearLayout.LayoutParams lrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrlp.bottomMargin = theme.dp(14);
        body.addView(loveRow, lrlp);

        // Save button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("✓ Lưu cấu hình Nhãn Động", "✓ Save Live Badge Setup"));
        saveBtn.setTextColor(Color.BLACK);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setGravity(Gravity.CENTER);
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(accent);
        sBg.setCornerRadius(theme.dp(16));
        saveBtn.setBackground(sBg);
        saveBtn.setOnClickListener(v -> {
            String d = dateInput.getText() != null ? dateInput.getText().toString().trim() : "";
            String l = labelInput.getText() != null ? labelInput.getText().toString().trim() : "";
            if (!LocketDynamicBadgeEngine.isValidIsoDate(d)) {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Định dạng ngày phải là YYYY-MM-DD (vd: 2025-01-01)",
                                "Date must be YYYY-MM-DD (e.g. 2025-01-01)"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            LocketDynamicBadgeEngine.saveLoveCounter(hostActivity, d, l);
            Toast.makeText(hostActivity,
                    LocketI18n.tr("✅ Đã lưu Nhãn Động — sẽ tự in lên ảnh khi chụp!",
                            "✅ Saved Live Badges — applied automatically on capture!"),
                    Toast.LENGTH_SHORT).show();
            notifyChanged();
            dismiss();
        });
        body.addView(saveBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(46)));

        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);
    }

    private LinearLayout buildToggleRow(String label, boolean initial, LocketToggleView.OnToggleListener listener) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF222229);
        bg.setCornerRadius(theme.dp(14));
        row.setBackground(bg);

        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LocketToggleView toggle = new LocketToggleView(hostActivity, initial, true);
        toggle.setOnToggleListener(listener);
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.performClick());

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = theme.dp(8);
        row.setLayoutParams(rlp);
        return row;
    }

    private void renderPreview() {
        if (previewView == null || baseSample == null || baseSample.isRecycled()) {
            return;
        }
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        List<LocketDynamicBadgeEngine.BadgeSpec> badges = new ArrayList<>();
        if (showBattery) {
            int[] batt = LocketDynamicBadgeEngine.readBatteryStatus(hostActivity);
            int pct = batt[0] >= 0 ? batt[0] : 85;
            boolean charging = batt[1] == 1;
            int color = pct <= 20 ? 0xFFFF453A : (charging ? 0xFF4ADE80 : accent);
            badges.add(new LocketDynamicBadgeEngine.BadgeSpec(
                    LocketDynamicBadgeEngine.formatBatteryBadge(pct, charging), color));
        }
        if (showLove) {
            String dateStr = dateInput != null && dateInput.getText() != null
                    ? dateInput.getText().toString().trim()
                    : LocketDynamicBadgeEngine.getLoveStartDate();
            String lbl = labelInput != null && labelInput.getText() != null
                    ? labelInput.getText().toString().trim()
                    : LocketDynamicBadgeEngine.getLoveLabel();
            if (!LocketDynamicBadgeEngine.isValidIsoDate(dateStr)) {
                dateStr = LocketDynamicBadgeEngine.DEFAULT_LOVE_DATE;
            }
            long days = LocketDynamicBadgeEngine.computeDaysDeltaFromIso(dateStr, System.currentTimeMillis());
            badges.add(new LocketDynamicBadgeEngine.BadgeSpec(
                    LocketDynamicBadgeEngine.formatLoveCounterBadge(days, lbl), 0xFFFF4D8D));
        }
        if (showMusic) {
            String t = LocketMusicSpoofer.getTitle();
            String a = LocketMusicSpoofer.getArtist();
            String combined = "\uD83C\uDFB5 " + t + " \u2022 " + a;
            if (combined.length() > 34) {
                combined = combined.substring(0, 33) + "\u2026";
            }
            badges.add(new LocketDynamicBadgeEngine.BadgeSpec(combined, 0xFF1DB954));
        }
        Bitmap freshBase = baseSample.copy(Bitmap.Config.ARGB_8888, true);
        if (freshBase == null) {
            return;
        }
        Bitmap next;
        if (badges.isEmpty()) {
            next = freshBase;
        } else {
            next = LocketDynamicBadgeEngine.renderBadgesOnBitmap(freshBase, badges, corner);
            if (next != freshBase && !freshBase.isRecycled()) {
                freshBase.recycle();
            }
        }
        Bitmap prev = renderedPreview;
        previewView.setImageBitmap(next);
        renderedPreview = next;
        if (prev != null && prev != next && prev != baseSample && !prev.isRecycled()) {
            prev.recycle();
        }
    }

    private void refreshCorners(int accent) {
        for (int i = 0; i < CORNERS.length; i++) {
            styleChip(cornerBtns[i], CORNERS[i].equals(corner), accent);
        }
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private static Bitmap createSampleBackdrop(int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0f, 0f, size, size,
                new int[]{0xFF1F2937, 0xFF374151, 0xFF7C2D12},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, size, size, p);
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(0x44FFFFFF);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(size * 0.06f);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("LOCKET PHOTO PREVIEW", size / 2f, size / 2f, txt);
        return bmp;
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(4);
        lp.bottomMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private EditText buildInput(String value, String hint) {
        EditText et = new EditText(hostActivity);
        et.setText(value);
        et.setHint(hint);
        et.setTextColor(Color.WHITE);
        et.setHintTextColor(0x66FFFFFF);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        et.setSingleLine(true);
        et.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF23232A);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(1, 0x33FFFFFF);
        et.setBackground(bg);
        return et;
    }

    private TextView buildChip(String text, boolean selected, int accent) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(tv, selected, accent);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        if (selected) {
            bg.setColor(accent);
            tv.setTextColor(Color.BLACK);
        } else {
            bg.setColor(0xFF26262E);
            bg.setStroke(1, 0x33FFFFFF);
            tv.setTextColor(Color.WHITE);
        }
        tv.setBackground(bg);
    }
}
