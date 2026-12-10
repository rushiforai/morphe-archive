/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMusicSpooferDialog.java
// Java / Android API 26+ / Interactive Now Playing Music Caption Spoofer Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Interactive Studio for configuring spoofed "Now Playing" Music Captions: live glass pill preview,
 * 8 one-tap VI/EN hit presets, editable Song Title / Artist / Cover URL fields, and Spotify /
 * Apple Music / YouTube Music provider badge selector.
 */
final class LocketMusicSpooferDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private FrameLayout rootBackdrop;
    private LinearLayout liveCard;
    private TextView liveTitle;
    private TextView liveStatus;
    private TextView permBtn;
    private TextView useLiveBtn;
    private int activeAccent;
    private String selectedProvider;
    private EditText titleInput;
    private EditText artistInput;
    private EditText coverInput;
    private TextView previewTitle;
    private TextView previewArtist;
    private TextView previewProviderTag;
    private final TextView[] providerBtns = new TextView[3];

    private static final String[] PROVIDERS = {
            LocketMusicSpoofer.PROVIDER_SPOTIFY,
            LocketMusicSpoofer.PROVIDER_APPLE_MUSIC,
            LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC,
    };

    LocketMusicSpooferDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedProvider = LocketMusicSpoofer.getProvider();
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        refreshPreview();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
        if (rootBackdrop != null) {
            rootBackdrop.requestApplyInsets();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshLiveStatusCard();
        }
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        this.activeAccent = accent;

        FrameLayout backdrop = new FrameLayout(hostActivity);
        this.rootBackdrop = backdrop;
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

        // Handle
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
        title.setText(LocketI18n.tr("🎵 Studio Nhạc Đang Phát (Live & Fake)", "🎵 Now Playing Music Studio (Live & Custom)"));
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
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        LocketSheetComponents.applyBottomInsets(
                backdrop, body, theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad, true);

        // 0. Live Auto-Detect Status & 1-Tap Notification Access Card (YouTube Music / Universal)
        liveCard = new LinearLayout(hostActivity);
        liveCard.setOrientation(LinearLayout.VERTICAL);
        liveCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        liveTitle = new TextView(hostActivity);
        liveTitle.setTextColor(Color.WHITE);
        liveTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        liveTitle.setTypeface(Typeface.DEFAULT_BOLD);
        liveCard.addView(liveTitle);

        liveStatus = new TextView(hostActivity);
        liveStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams lslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lslp.topMargin = theme.dp(4);
        liveCard.addView(liveStatus, lslp);

        LinearLayout liveActions = new LinearLayout(hostActivity);
        liveActions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lalp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lalp.topMargin = theme.dp(10);

        permBtn = buildChip("", false, accent);
        permBtn.setOnClickListener(v -> LocketLiveMusicReader.openNotificationListenerSettings(hostActivity));
        liveActions.addView(permBtn, new LinearLayout.LayoutParams(0, theme.dp(36), 1f));

        useLiveBtn = buildChip(
                LocketI18n.tr("🎧 Dùng nhạc thật (Live)", "🎧 Use Live Music"),
                false,
                0xFF4ADE80
        );
        useLiveBtn.setOnClickListener(v -> {
            LocketMusicSpoofer.setCustomOverrideEnabled(hostActivity, false);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, true);
            Toast.makeText(
                    hostActivity.getApplicationContext() != null ? hostActivity.getApplicationContext() : hostActivity,
                    LocketI18n.tr("🎧 Đã bật chế độ đọc nhạc thật (YouTube Music / Spotify / Universal) — áp dụng ngay!",
                            "🎧 Switched to Live Auto-Detect (YouTube Music / Spotify / Universal) — live now!"),
                    Toast.LENGTH_SHORT
            ).show();
            if (onChanged != null) {
                onChanged.run();
            }
            dismiss();
        });
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(0, theme.dp(36), 1f);
        ulp.leftMargin = theme.dp(8);
        liveActions.addView(useLiveBtn, ulp);
        liveCard.addView(liveActions, lalp);
        refreshLiveStatusCard();

        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lclp.bottomMargin = theme.dp(14);
        body.addView(liveCard, lclp);

        // 1. Live Locket MusicInfo Pill Preview Card
        LinearLayout previewCard = new LinearLayout(hostActivity);
        previewCard.setOrientation(LinearLayout.HORIZONTAL);
        previewCard.setGravity(Gravity.CENTER_VERTICAL);
        previewCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xFF23232A);
        cardBg.setCornerRadius(theme.dp(18));
        cardBg.setStroke(theme.dp(1), (accent & 0x00FFFFFF) | 0x66000000);
        previewCard.setBackground(cardBg);

        TextView discIcon = new TextView(hostActivity);
        discIcon.setText("💿");
        discIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        discIcon.setGravity(Gravity.CENTER);
        GradientDrawable discBg = new GradientDrawable();
        discBg.setColor(0xFF141418);
        discBg.setCornerRadius(theme.dp(12));
        discIcon.setBackground(discBg);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(theme.dp(48), theme.dp(48));
        dlp.rightMargin = theme.dp(12);
        previewCard.addView(discIcon, dlp);

        LinearLayout metaCol = new LinearLayout(hostActivity);
        metaCol.setOrientation(LinearLayout.VERTICAL);

        previewTitle = new TextView(hostActivity);
        previewTitle.setTextColor(Color.WHITE);
        previewTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        previewTitle.setTypeface(Typeface.DEFAULT_BOLD);
        previewTitle.setMaxLines(1);
        metaCol.addView(previewTitle);

        previewArtist = new TextView(hostActivity);
        previewArtist.setTextColor(LocketTheme.COLOR_WHITE_60);
        previewArtist.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        previewArtist.setMaxLines(1);
        metaCol.addView(previewArtist);

        previewCard.addView(metaCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        previewProviderTag = new TextView(hostActivity);
        previewProviderTag.setTextColor(Color.BLACK);
        previewProviderTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        previewProviderTag.setTypeface(Typeface.DEFAULT_BOLD);
        previewProviderTag.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        GradientDrawable tagBg = new GradientDrawable();
        tagBg.setColor(accent);
        tagBg.setCornerRadius(theme.dp(12));
        previewProviderTag.setBackground(tagBg);
        previewCard.addView(previewProviderTag);

        LinearLayout.LayoutParams pclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pclp.bottomMargin = theme.dp(14);
        body.addView(previewCard, pclp);

        // 2. Quick 1-Tap Hit Presets Carousel
        body.addView(buildSectionLabel(LocketI18n.tr("CHỌN NHANH BÀI HIT PHỔ BIẾN", "QUICK HIT PRESETS")));
        HorizontalScrollView presetScroll = new HorizontalScrollView(hostActivity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setClipToPadding(false);
        LinearLayout presetRow = new LinearLayout(hostActivity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < LocketMusicSpoofer.PRESETS.length; i++) {
            final String[] p = LocketMusicSpoofer.PRESETS[i];
            TextView chip = new TextView(hostActivity);
            chip.setText("♪ " + p[0] + " — " + p[1]);
            chip.setTextColor(Color.WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
            GradientDrawable cBg = new GradientDrawable();
            cBg.setColor(0xFF282830);
            cBg.setCornerRadius(theme.dp(16));
            cBg.setStroke(1, 0x33FFFFFF);
            chip.setBackground(cBg);
            chip.setOnClickListener(v -> {
                titleInput.setText(p[0]);
                artistInput.setText(p[1]);
                coverInput.setText(p[2]);
                refreshPreview();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(8);
            presetRow.addView(chip, clp);
        }
        presetScroll.addView(presetRow);
        LinearLayout.LayoutParams pslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pslp.bottomMargin = theme.dp(14);
        body.addView(presetScroll, pslp);

        // 3. Music Provider Selector
        body.addView(buildSectionLabel(LocketI18n.tr("NỀN TẢNG PHÁT NHẠC", "MUSIC PLATFORM")));
        LinearLayout provRow = new LinearLayout(hostActivity);
        provRow.setOrientation(LinearLayout.HORIZONTAL);
        provRow.setBaselineAligned(false);
        provRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] provLabels = {
                "Spotify",
                "Apple Music",
                "YT Music",
        };
        for (int i = 0; i < PROVIDERS.length; i++) {
            final String prov = PROVIDERS[i];
            TextView btn = buildChip(provLabels[i], prov.equals(selectedProvider), accent);
            btn.setSingleLine(true);
            btn.setEllipsize(android.text.TextUtils.TruncateAt.END);
            providerBtns[i] = btn;
            btn.setOnClickListener(v -> {
                selectedProvider = prov;
                refreshProviderChips(accent);
                refreshPreview();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
            if (i > 0) blp.leftMargin = theme.dp(6);
            provRow.addView(btn, blp);
        }
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.bottomMargin = theme.dp(14);
        body.addView(provRow, prlp);

        // 4. Editable Fields
        TextWatcher liveWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { refreshPreview(); }
        };

        body.addView(buildSectionLabel(LocketI18n.tr("TÊN BÀI HÁT", "SONG TITLE")));
        titleInput = buildInput(LocketMusicSpoofer.getTitle(),
                LocketI18n.tr("Nhập tên bài hát...", "Enter song title..."));
        titleInput.addTextChangedListener(liveWatcher);
        body.addView(titleInput, inputLayoutParams());

        body.addView(buildSectionLabel(LocketI18n.tr("CA SĨ / NGHỆ SĨ", "ARTIST NAME")));
        artistInput = buildInput(LocketMusicSpoofer.getArtist(),
                LocketI18n.tr("Nhập tên ca sĩ...", "Enter artist name..."));
        artistInput.addTextChangedListener(liveWatcher);
        body.addView(artistInput, inputLayoutParams());

        body.addView(buildSectionLabel(LocketI18n.tr("LINK ẢNH BÌA ALBUM (HTTPS)", "ALBUM COVER URL (HTTPS)")));
        coverInput = buildInput(LocketMusicSpoofer.getCoverUrl(), "https://...");
        body.addView(coverInput, inputLayoutParams());

        // Hint
        TextView note = new TextView(hostActivity);
        note.setText(LocketI18n.tr(
                "⚡ Áp dụng trực tiếp (không cần khởi động lại): Bấm nút 'Đang phát' trong Chú thích để chèn ngay bài đang nghe trên YouTube Music/Spotify hoặc bài Fake bạn vừa lưu.",
                "⚡ Instant live apply (no restart needed): Tap 'Now Playing' in Captions to insert your live YouTube Music/Spotify track or the custom song saved below."));
        note.setTextColor(LocketTheme.COLOR_WHITE_60);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = theme.dp(2);
        nlp.bottomMargin = theme.dp(14);
        body.addView(note, nlp);

        // Save Button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("💾 Lưu bài Fake & Áp dụng ngay", "💾 Save Custom Song & Apply Live"));
        saveBtn.setTextColor(Color.BLACK);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setGravity(Gravity.CENTER);
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(accent);
        sBg.setCornerRadius(theme.dp(16));
        saveBtn.setBackground(sBg);
        saveBtn.setOnClickListener(v -> {
            String t = titleInput.getText() != null ? titleInput.getText().toString() : "";
            String a = artistInput.getText() != null ? artistInput.getText().toString() : "";
            String c = coverInput.getText() != null ? coverInput.getText().toString() : "";
            LocketMusicSpoofer.saveTrack(hostActivity, t, a, c, selectedProvider);
            LocketMusicSpoofer.setCustomOverrideEnabled(hostActivity, true);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.MUSIC_CAPTION_SPOOFER, true);
            Toast.makeText(
                    hostActivity.getApplicationContext() != null ? hostActivity.getApplicationContext() : hostActivity,
                    LocketI18n.tr("🎵 Đã áp dụng ngay: " + LocketMusicSpoofer.getTitle() + " — " + LocketMusicSpoofer.getArtist(),
                            "🎵 Applied live: " + LocketMusicSpoofer.getTitle() + " — " + LocketMusicSpoofer.getArtist()),
                    Toast.LENGTH_SHORT).show();
            if (onChanged != null) {
                onChanged.run();
            }
            dismiss();
        });
        body.addView(saveBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(46)));

        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);
    }

    private void refreshLiveStatusCard() {
        if (liveCard == null || liveTitle == null || liveStatus == null || permBtn == null || useLiveBtn == null) {
            return;
        }
        boolean hasNotifAccess = LocketMediaListenerService.isPermissionGranted(hostActivity);
        boolean isCustomMode = LocketMusicSpoofer.isCustomOverrideEnabled();
        LocketLiveMusicReader.LiveTrack liveNow = LocketLiveMusicReader.peekLocalLiveTrack(hostActivity);

        GradientDrawable liveBg = new GradientDrawable();
        liveBg.setColor(0xFF1D232A);
        liveBg.setCornerRadius(theme.dp(16));
        liveBg.setStroke(theme.dp(1), hasNotifAccess ? 0x664ADE80 : 0x66FFB800);
        liveCard.setBackground(liveBg);

        liveTitle.setText(isCustomMode
                ? LocketI18n.tr("🎛️ Chế độ hiện tại: Fake bài hát thủ công (Live)", "🎛️ Active Mode: Custom Fake Song (Live)")
                : LocketI18n.tr("🎧 Chế độ hiện tại: Tự động đọc nhạc thật (YouTube Music / Spotify / SoundCloud...)", "🎧 Active Mode: Live Auto-Detect (YouTube Music / Spotify / SoundCloud...)"));

        liveStatus.setTextColor(hasNotifAccess ? 0xFF4ADE80 : 0xFFFFD166);
        if (liveNow != null) {
            liveStatus.setText(LocketI18n.tr(
                    "▶ Đang phát: " + liveNow.title + " — " + liveNow.artist,
                    "▶ Playing now: " + liveNow.title + " — " + liveNow.artist));
        } else if (hasNotifAccess) {
            liveStatus.setText(LocketI18n.tr(
                    "✅ Đã cấp quyền đọc nhạc trực tiếp — chỉ cần bật nhạc rồi chạm 'Đang phát'",
                    "✅ Live Music Access granted — play any song and tap 'Now Playing'"));
        } else {
            liveStatus.setText(LocketI18n.tr(
                    "⚠️ Chưa cấp quyền đọc nhạc — bấm nút bên dưới để bật cho YouTube Music / Zing MP3",
                    "⚠️ Live Music Access not granted — tap below to enable YouTube Music / Universal detection"));
        }

        permBtn.setText(hasNotifAccess
                ? LocketI18n.tr("⚙️ Quyền đọc nhạc", "⚙️ Music Access")
                : LocketI18n.tr("🔓 Bật quyền đọc nhạc", "🔓 Enable Music Access"));
        styleChip(permBtn, !hasNotifAccess, activeAccent);
        styleChip(useLiveBtn, !isCustomMode, 0xFF4ADE80);
    }

    private void refreshPreview() {
        String t = titleInput != null && titleInput.getText() != null ? titleInput.getText().toString().trim() : "";
        String a = artistInput != null && artistInput.getText() != null ? artistInput.getText().toString().trim() : "";
        if (previewTitle != null) {
            previewTitle.setText(t.isEmpty() ? LocketMusicSpoofer.DEFAULT_TITLE : t);
        }
        if (previewArtist != null) {
            previewArtist.setText(a.isEmpty() ? LocketMusicSpoofer.DEFAULT_ARTIST : a);
        }
        if (previewProviderTag != null) {
            if (LocketMusicSpoofer.PROVIDER_APPLE_MUSIC.equals(selectedProvider)) {
                previewProviderTag.setText("Apple");
            } else if (LocketMusicSpoofer.PROVIDER_YOUTUBE_MUSIC.equals(selectedProvider)) {
                previewProviderTag.setText("YT Music");
            } else {
                previewProviderTag.setText("Spotify");
            }
        }
    }

    private void refreshProviderChips(int accent) {
        for (int i = 0; i < PROVIDERS.length; i++) {
            styleChip(providerBtns[i], PROVIDERS[i].equals(selectedProvider), accent);
        }
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setSingleLine(true);
        et.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF23232A);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(1, 0x33FFFFFF);
        et.setBackground(bg);
        return et;
    }

    private LinearLayout.LayoutParams inputLayoutParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(12);
        return lp;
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
