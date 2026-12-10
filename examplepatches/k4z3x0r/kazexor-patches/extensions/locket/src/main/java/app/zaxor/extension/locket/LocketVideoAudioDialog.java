/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVideoAudioDialog.java
// Java / Android API 26+ / Studio #27: Live Media3 Voice FX Pitch Studio & Custom MP3/M4A BGM Video Mixer

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive Studio #27 controlling live Media3 Voice FX pitch modulation ({@code Chipmunk},
 * {@code Deep Bass}, {@code Helium}, {@code Nightcore}) and local MP3/M4A/AAC Custom BGM video muxing.
 */
final class LocketVideoAudioDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private String selectedVoiceFx;
    private Uri pickedVideoUri;
    private Uri pickedAudioUri;
    private int bgmOffsetSec;
    private TextView videoPickedLabel;
    private TextView audioPickedLabel;
    private TextView statusLabel;
    private boolean busy;

    LocketVideoAudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedVoiceFx = LocketVideoAudioMixer.normalizeVoiceFx(
                LocketPatchesSettings.getOptionString(LocketPatchOption.VIDEO_VOICE_FX_PRESET));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        stopped = true;
        worker.shutdown();
        if (!busy) {
            cleanupStagedFiles();
        }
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
        title.setText(LocketI18n.tr("🎙️ Studio Đổi Giọng & Ghép Nhạc Video", "🎙️ Video Voice FX & BGM Mixer"));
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

        // Section 1: Live Media3 Voice FX
        LinearLayout fxCard = buildCard();
        fxCard.addView(buildCardTitle(LocketI18n.tr("1. ĐỔI GIỌNG NÓI TRỰC TIẾP KHI QUAY VIDEO", "1. LIVE VIDEO VOICE PITCH FX (MEDIA3)")));
        final TextView[] fxBtns = new TextView[LocketVideoAudioMixer.VOICE_FX_MODES.length];
        for (int i = 0; i < LocketVideoAudioMixer.VOICE_FX_MODES.length; i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (i + c) < LocketVideoAudioMixer.VOICE_FX_MODES.length; c++) {
                final int idx = i + c;
                final String mode = LocketVideoAudioMixer.VOICE_FX_MODES[idx];
                TextView btn = new TextView(hostActivity);
                btn.setText(labelForVoiceFx(mode));
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setGravity(Gravity.CENTER);
                btn.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
                fxBtns[idx] = btn;
                btn.setOnClickListener(v -> {
                    selectedVoiceFx = mode;
                    LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.VIDEO_VOICE_FX_PRESET, mode);
                    if (!LocketVideoAudioMixer.VOICE_FX_OFF.equals(mode)) {
                        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.VIDEO_BGM_VOICE_FX, true);
                    }
                    updateFxBtns(fxBtns, accent);
                    if (onChanged != null) onChanged.run();
                });
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0 && (i + 1) < LocketVideoAudioMixer.VOICE_FX_MODES.length) blp.rightMargin = theme.dp(6);
                blp.bottomMargin = theme.dp(6);
                row.addView(btn, blp);
            }
            fxCard.addView(row);
        }
        updateFxBtns(fxBtns, accent);
        LinearLayout.LayoutParams fclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fclp.bottomMargin = theme.dp(12);
        body.addView(fxCard, fclp);

        // Section 2: Custom MP3/M4A BGM Track Mixer
        LinearLayout bgmCard = buildCard();
        bgmCard.addView(buildCardTitle(LocketI18n.tr("2. GHÉP NHẠC NỀN MP3/M4A VÀO VIDEO", "2. CUSTOM MP3 / M4A BGM VIDEO MIXER")));

        videoPickedLabel = new TextView(hostActivity);
        videoPickedLabel.setText(LocketI18n.tr("Video: Chưa chọn", "Video: None selected"));
        videoPickedLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        videoPickedLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        bgmCard.addView(videoPickedLabel);

        audioPickedLabel = new TextView(hostActivity);
        audioPickedLabel.setText(LocketI18n.tr("Nhạc nền: Chưa chọn (MP3/M4A/AAC)", "BGM Audio: None selected (MP3/M4A/AAC)"));
        audioPickedLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        audioPickedLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.bottomMargin = theme.dp(8);
        bgmCard.addView(audioPickedLabel, alp);

        LinearLayout pickRow = new LinearLayout(hostActivity);
        pickRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView pickVid = buildBtn(LocketI18n.tr("Chọn Video", "Pick Video"), 0xFF2D2D38, Color.WHITE);
        pickVid.setOnClickListener(v -> pickFile("video/*", true));
        LinearLayout.LayoutParams pvlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pvlp.rightMargin = theme.dp(8);
        pickRow.addView(pickVid, pvlp);

        TextView pickAud = buildBtn(LocketI18n.tr("Chọn Nhạc MP3/M4A", "Pick Audio"), 0xFF2D2D38, Color.WHITE);
        pickAud.setOnClickListener(v -> pickFile("audio/*", false));
        pickRow.addView(pickAud, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.bottomMargin = theme.dp(10);
        bgmCard.addView(pickRow, prlp);

        final TextView offLbl = new TextView(hostActivity);
        offLbl.setText(LocketI18n.tr("Cắt đoạn nhạc bắt đầu từ: 0 giây", "Trim BGM start offset: 0s"));
        offLbl.setTextColor(Color.WHITE);
        offLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        bgmCard.addView(offLbl);

        SeekBar sb = new SeekBar(hostActivity);
        sb.setMax(120);
        sb.setProgress(0);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                bgmOffsetSec = progress;
                offLbl.setText(LocketI18n.tr(
                        "Cắt đoạn nhạc bắt đầu từ: " + progress + " giây",
                        "Trim BGM start offset: " + progress + "s"));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        bgmCard.addView(sb);

        statusLabel = new TextView(hostActivity);
        statusLabel.setTextColor(accent);
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        bgmCard.addView(statusLabel);

        TextView muxBtn = buildBtn(
                LocketI18n.tr("🎵 Ghép Nhạc & Xuất Video MP4", "🎵 Mux BGM & Export MP4"),
                accent, Color.BLACK);
        muxBtn.setOnClickListener(v -> muxBgmAsync());
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = theme.dp(8);
        bgmCard.addView(muxBtn, mlp);
        body.addView(bgmCard);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF212129);
        bg.setCornerRadius(theme.dp(16));
        card.setBackground(bg);
        return card;
    }

    private TextView buildCardTitle(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(8);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView buildBtn(String text, int bgColor, int txtColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setTextColor(txtColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(10), theme.dp(10), theme.dp(10), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        return btn;
    }

    private void updateFxBtns(TextView[] btns, int accent) {
        for (int i = 0; i < btns.length; i++) {
            boolean sel = LocketVideoAudioMixer.VOICE_FX_MODES[i].equals(selectedVoiceFx);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF2C2C36);
            bg.setCornerRadius(theme.dp(10));
            bg.setStroke(theme.dp(sel ? 2 : 1), sel ? accent : 0x26FFFFFF);
            btns[i].setBackground(bg);
            btns[i].setTextColor(sel ? accent : Color.WHITE);
        }
    }

    private static String labelForVoiceFx(String mode) {
        switch (mode) {
            case LocketVideoAudioMixer.VOICE_FX_CHIPMUNK: return LocketI18n.tr("🐿️ Sóc chuột (1.45×)", "🐿️ Chipmunk (1.45×)");
            case LocketVideoAudioMixer.VOICE_FX_DEEP_BASS: return LocketI18n.tr("🦁 Giọng trầm (0.70×)", "🦁 Deep Bass (0.70×)");
            case LocketVideoAudioMixer.VOICE_FX_HELIUM: return LocketI18n.tr("🎈 Khí Heli (1.72×)", "🎈 Helium (1.72×)");
            case LocketVideoAudioMixer.VOICE_FX_NIGHTCORE: return LocketI18n.tr("⚡ Nightcore (1.24×)", "⚡ Nightcore (1.24×)");
            default: return LocketI18n.tr("Giọng gốc (Tắt)", "Original Voice (Off)");
        }
    }

    private volatile boolean stopped;
    private java.io.File stagedVideoFile;
    private java.io.File stagedAudioFile;

    private void pickFile(String mime, boolean isVideo) {
        if (busy || stopped || worker.isShutdown()) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType(mime);
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (stopped || worker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            Uri uri = data.getData();
            final String seg = uri.getLastPathSegment() != null ? uri.getLastPathSegment() : "selected";
            // Open SAF InputStream synchronously before LocketResultActivity finishes (Android 15 safe).
            final java.io.InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(uri);
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    if (!stopped && isShowing()) {
                        statusLabel.setText(LocketI18n.tr("Không mở được tệp: " + t.getMessage(), "Cannot open file: " + t.getMessage()));
                    }
                });
                return;
            }
            if (openedIn == null) return;
            final long maxBytes = isVideo ? (48L * 1024L * 1024L) : (24L * 1024L * 1024L);
            final String tmpName = (isVideo ? "bgm_vid_" : "bgm_aud_") + System.nanoTime() + ".tmp";
            worker.execute(() -> {
                java.io.File staged = new java.io.File(hostActivity.getCacheDir(), tmpName);
                try (java.io.InputStream in = openedIn; java.io.FileOutputStream out = new java.io.FileOutputStream(staged)) {
                    byte[] buf = new byte[16384];
                    long total = 0L;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > maxBytes) throw new java.io.IOException("File exceeds safety limit");
                        out.write(buf, 0, n);
                    }
                    out.flush();
                } catch (Throwable t) {
                    //noinspection ResultOfMethodCallIgnored
                    staged.delete();
                    hostActivity.runOnUiThread(() -> {
                        if (!stopped && isShowing()) {
                            statusLabel.setText(LocketI18n.tr("Lỗi nạp tệp: " + t.getMessage(), "File error: " + t.getMessage()));
                        }
                    });
                    return;
                }
                hostActivity.runOnUiThread(() -> {
                    if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        //noinspection ResultOfMethodCallIgnored
                        staged.delete();
                        return;
                    }
                    if (isVideo) {
                        if (stagedVideoFile != null) {
                            //noinspection ResultOfMethodCallIgnored
                            stagedVideoFile.delete();
                        }
                        stagedVideoFile = staged;
                        pickedVideoUri = Uri.fromFile(staged);
                        videoPickedLabel.setText(LocketI18n.tr("Video: " + seg, "Video: " + seg));
                    } else {
                        if (stagedAudioFile != null) {
                            //noinspection ResultOfMethodCallIgnored
                            stagedAudioFile.delete();
                        }
                        stagedAudioFile = staged;
                        pickedAudioUri = Uri.fromFile(staged);
                        audioPickedLabel.setText(LocketI18n.tr("Nhạc nền: " + seg, "BGM Audio: " + seg));
                    }
                });
            });
        });
    }

    private void muxBgmAsync() {
        if (busy || stopped || worker.isShutdown()) return;
        if (pickedVideoUri == null || pickedAudioUri == null) {
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Hãy chọn đủ cả Video và file Nhạc nền!", "Please pick both a Video and an Audio track!"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        busy = true;
        statusLabel.setText(LocketI18n.tr("Đang ghép nhạc vào video...", "Muxing audio track into video..."));
        final Uri vUri = pickedVideoUri;
        final Uri aUri = pickedAudioUri;
        final int offset = bgmOffsetSec;
        worker.execute(() -> {
            try {
                String out = LocketVideoAudioMixer.muxVideoWithCustomBgm(hostActivity, vUri, aUri, offset);
                hostActivity.runOnUiThread(() -> {
                    busy = false;
                    if (stopped) {
                        cleanupStagedFiles();
                        return;
                    }
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã xuất video kèm nhạc: " + out, "Saved BGM video: " + out), Toast.LENGTH_LONG).show();
                        if (isShowing()) dismiss();
                    }
                });
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    busy = false;
                    if (stopped) {
                        cleanupStagedFiles();
                        return;
                    }
                    if (isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        statusLabel.setText(LocketI18n.tr("Lỗi ghép nhạc: " + t.getMessage(), "Mux error: " + t.getMessage()));
                    }
                });
            }
        });
    }

    private void cleanupStagedFiles() {
        if (stagedVideoFile != null) {
            //noinspection ResultOfMethodCallIgnored
            stagedVideoFile.delete();
            stagedVideoFile = null;
        }
        if (stagedAudioFile != null) {
            //noinspection ResultOfMethodCallIgnored
            stagedAudioFile.delete();
            stagedAudioFile = null;
        }
    }
}
