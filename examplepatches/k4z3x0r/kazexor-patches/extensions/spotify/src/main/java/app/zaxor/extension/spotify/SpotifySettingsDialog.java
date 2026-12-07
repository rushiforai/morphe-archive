// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsDialog.java
// Java / Android API 26+ / Bilingual Obsidian-Emerald Control Hub for all 40 Spotify X0R features

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.spotify.playback.SpotifyAudioStudio;
import app.zaxor.extension.spotify.playback.SpotifyEsperanto;
import app.zaxor.extension.spotify.playback.SpotifyPlaybackExtras;
import app.zaxor.extension.spotify.playback.SpotifyPlayerBridge;
import app.zaxor.extension.spotify.playback.SpotifyShufflePlus;
import app.zaxor.extension.spotify.playback.SpotifySleepTimer;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;
import app.zaxor.extension.spotify.ui.SpotifyFontManager;
import app.zaxor.extension.spotify.ui.SpotifyPlayerTheme;
import app.zaxor.extension.spotify.ui.SpotifyUrlCleaner;

public final class SpotifySettingsDialog extends Dialog {

    private static final int BG_OBSIDIAN = 0xFF0C100E;
    private static final int CARD_SURFACE = 0xFF151C18;
    private static final int CARD_BORDER = 0xFF223029;
    private static final int CHIP_SURFACE = 0xFF1E2823;
    private static final int TEXT_PRIMARY = 0xFFF2F7F4;
    private static final int TEXT_SECONDARY = 0xFF9CB0A5;
    private static final int ACCENT_GREEN = 0xFF1ED760;

    private final Activity host;
    private final float density;

    private LinearLayout listContainer;
    private TextView counterPill;
    private String searchQuery = "";
    private SpotifyPatchFeature.Section activeFilter = null; // null = All

    public SpotifySettingsDialog(Activity activity) {
        super(activity);
        this.host = activity;
        this.density = activity.getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        rebuildUi();
        Window w = getWindow();
        if (w != null) {
            DisplayMetrics dm = host.getResources().getDisplayMetrics();
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(Math.min(dp(450), dm.widthPixels - dp(18)), Math.min(dp(780), (int) (dm.heightPixels * 0.91f)));
        }
        SpotifyAppLock.secureDialog(this);
    }

    public void rebuildUi() {
        LinearLayout root = new LinearLayout(host);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(roundedWithBorder(BG_OBSIDIAN, CARD_BORDER, 24));
        root.setPadding(dp(16), dp(14), dp(16), dp(14));

        // ---- Header ----
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(host);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = label("Spotify X0R", 19.5f, TEXT_PRIMARY, true);
        TextView subtitle = label(
                SpotifyI18n.t("v" + BuildConfig.BUNDLE_VERSION + " · Studio, Themes & Privacy Hub",
                        "v" + BuildConfig.BUNDLE_VERSION + " · Phòng thu, Chủ đề & Riêng tư"),
                11.2f, TEXT_SECONDARY, false);
        titleCol.addView(title);
        titleCol.addView(subtitle);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView langBtn = pillButton(langBadge(), CHIP_SURFACE, TEXT_PRIMARY, v -> {
            cycleLanguage();
            SpotifyRuntime.registerDynamicShortcut(host);
            rebuildUi();
        });
        langBtn.setContentDescription(SpotifyI18n.t("Switch language", "Đổi ngôn ngữ"));
        langBtn.setMinHeight(dp(40));
        langBtn.setGravity(Gravity.CENTER);
        header.addView(langBtn);

        TextView closeBtn = pillButton("✕", CHIP_SURFACE, TEXT_PRIMARY, v -> dismiss());
        closeBtn.setContentDescription(SpotifyI18n.t("Close Spotify X0R", "Đóng Spotify X0R"));
        closeBtn.setMinWidth(dp(40));
        closeBtn.setMinHeight(dp(40));
        closeBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLp.leftMargin = dp(8);
        header.addView(closeBtn, closeLp);
        root.addView(header);

        // ---- Live Counter Pill + Quick Presets ----
        LinearLayout statusRow = new LinearLayout(host);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(10);
        counterPill = pillButton(counterText(), 0xFF143122, ACCENT_GREEN, null);
        statusRow.addView(counterPill);

        HorizontalScrollView presetScroll = new HorizontalScrollView(host);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setHorizontalFadingEdgeEnabled(true);
        presetScroll.setFadingEdgeLength(dp(24));
        LinearLayout presetRow = new LinearLayout(host);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetRow.addView(marginLeft(pillButton(SpotifyI18n.t("⚡ Smooth 120Hz", "⚡ Siêu mượt 120Hz"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> applyPreset("smooth")), 6));
        presetRow.addView(marginLeft(pillButton(SpotifyI18n.t("🎧 Audiophile", "🎧 Phòng thu"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> applyPreset("audio")), 6));
        presetRow.addView(marginLeft(pillButton(SpotifyI18n.t("🌙 AMOLED Night", "🌙 Đêm AMOLED"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> applyPreset("night")), 6));
        presetRow.addView(marginLeft(pillButton(SpotifyI18n.t("🛡 Privacy", "🛡 Riêng tư"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> applyPreset("privacy")), 6));
        presetScroll.addView(presetRow);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        psLp.leftMargin = dp(6);
        statusRow.addView(presetScroll, psLp);
        root.addView(statusRow, statusLp);

        // ---- Search Bar with 1-tap Clear ----
        LinearLayout searchWrap = new LinearLayout(host);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setBackground(roundedWithBorder(CARD_SURFACE, CARD_BORDER, 14));
        searchWrap.setPadding(dp(12), dp(2), dp(8), dp(2));

        EditText search = new EditText(host);
        int visibleTotal = visibleFeatureTotal();
        search.setHint(SpotifyI18n.t(
                "Search all " + visibleTotal + " features…",
                "Tìm nhanh " + visibleTotal + " tính năng (không dấu)…"));
        search.setHintTextColor(TEXT_SECONDARY);
        search.setTextColor(TEXT_PRIMARY);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        search.setSingleLine(true);
        search.setBackground(null);
        search.setPadding(0, dp(8), 0, dp(8));
        search.setText(searchQuery);
        search.setSelection(searchQuery.length());

        TextView clearBtn = pillButton("✕", CHIP_SURFACE, TEXT_SECONDARY, v -> {
            searchQuery = "";
            search.setText("");
        });
        clearBtn.setContentDescription(SpotifyI18n.t("Clear search", "Xóa tìm kiếm"));
        clearBtn.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                clearBtn.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                populateList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        searchWrap.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchWrap.addView(clearBtn);

        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = dp(10);
        root.addView(searchWrap, searchLp);

        // ---- Category Filter Chips ----
        HorizontalScrollView chipScroll = new HorizontalScrollView(host);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setHorizontalFadingEdgeEnabled(true);
        chipScroll.setFadingEdgeLength(dp(24));
        LinearLayout chipRow = new LinearLayout(host);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.addView(filterChip(null, SpotifyI18n.t("All", "Tất cả")));
        chipRow.addView(marginLeft(filterChip(SpotifyPatchFeature.Section.PLAYBACK_AUDIO,
                SpotifyI18n.t("Playback & Audio", "Phát nhạc & Âm thanh")), 6));
        chipRow.addView(marginLeft(filterChip(SpotifyPatchFeature.Section.INTERFACE_THEMES,
                SpotifyI18n.t("Interface & Themes", "Giao diện & Chủ đề")), 6));
        chipRow.addView(marginLeft(filterChip(SpotifyPatchFeature.Section.PRIVACY_NAV,
                SpotifyI18n.t("Privacy & Input", "Riêng tư & Cử chỉ")), 6));
        chipRow.addView(marginLeft(filterChip(SpotifyPatchFeature.Section.CAR_SYSTEM,
                SpotifyI18n.t("Car & System", "Xe hơi & Hệ thống")), 6));
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.topMargin = dp(8);
        chipLp.bottomMargin = dp(8);
        root.addView(chipScroll, chipLp);

        // ---- Scrollable Body ----
        ScrollView scroll = new ScrollView(host);
        scroll.setVerticalScrollBarEnabled(false);
        listContainer = new LinearLayout(host);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        populateList();
        setContentView(root);
    }

    private void populateList() {
        listContainer.removeAllViews();
        if (counterPill != null) counterPill.setText(counterText());
        String folded = SpotifyI18n.foldForSearch(searchQuery.trim());

        if (SpotifySettings.isSafeModeActive()) {
            addSafeModeBanner();
        }
        if (folded.isEmpty() && activeFilter == null) {
            addMasterPauseCard();
            addQuickToolsCard();
        }

        int shown = 0;
        for (SpotifyPatchFeature.Section section : SpotifyPatchFeature.Section.values()) {
            if (activeFilter != null && activeFilter != section) continue;
            List<SpotifyPatchFeature> matched = new ArrayList<>();
            for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                if (f.section != section) continue;
                if (matchesSearch(f, folded)) matched.add(f);
            }
            if (matched.isEmpty()) continue;
            shown += matched.size();

            TextView secHeader = label(
                    SpotifyI18n.t(section.titleEn, section.titleVi).toUpperCase(Locale.ROOT),
                    11.2f, ACCENT_GREEN, true);
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            secLp.topMargin = dp(12);
            secLp.bottomMargin = dp(6);
            listContainer.addView(secHeader, secLp);

            LinearLayout card = new LinearLayout(host);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(roundedWithBorder(CARD_SURFACE, CARD_BORDER, 16));
            card.setPadding(dp(12), dp(4), dp(12), dp(4));

            for (int i = 0; i < matched.size(); i++) {
                if (i > 0) card.addView(divider());
                card.addView(buildFeatureRow(matched.get(i)));
            }
            listContainer.addView(card);
        }

        if (shown == 0) {
            TextView empty = label(SpotifyI18n.t("No matching features found", "Không tìm thấy tính năng phù hợp"),
                    13.5f, TEXT_SECONDARY, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(24), dp(12), dp(24));
            listContainer.addView(empty);
        }
    }

    private void addSafeModeBanner() {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedWithBorder(0xFF3A1E1E, 0xFF753535, 14));
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView txt = label(SpotifyI18n.t("CrashGuard Safe Mode active — hooks paused",
                "Chế độ An toàn CrashGuard đang bật — tạm dừng mọi hook"), 12.2f, 0xFFFFC4C4, true);
        card.addView(txt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(pillButton(SpotifyI18n.t("Resume", "Bật lại"), 0xFF753535, Color.WHITE, v -> {
            SpotifySettings.setSafeModeActive(false);
            SpotifyRuntime.refreshCurrentActivity();
            populateList();
        }));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        listContainer.addView(card, lp);
    }

    private void addMasterPauseCard() {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedWithBorder(CARD_SURFACE, CARD_BORDER, 16));
        card.setPadding(dp(14), dp(10), dp(14), dp(10));

        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(label(SpotifyI18n.t("Master Pause", "Tạm dừng tổng (Khôi phục mặc định)"), 14.5f, TEXT_PRIMARY, true));
        col.addView(label(SpotifyI18n.t("Temporarily restores 100% stock Spotify behavior without repatching",
                "Tạm tắt toàn bộ tính năng trực tiếp để dùng như ứng dụng gốc mà không cần vá lại"), 11.5f, TEXT_SECONDARY, false));
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = buildAccessibleSwitch(
                SpotifyI18n.t("Master Pause", "Tạm dừng tổng"),
                SpotifySettings.isMasterPaused());
        final boolean[] programmatic = {false};
        sw.setOnCheckedChangeListener((b, checked) -> {
            if (programmatic[0]) return;
            if (checked && SpotifyAppLock.isLockEnabled()) {
                programmatic[0] = true;
                sw.setChecked(false);
                programmatic[0] = false;
                SpotifyAppLock.requireAuthForSecurityChange(host, () -> {
                    programmatic[0] = true;
                    sw.setChecked(true);
                    programmatic[0] = false;
                    SpotifySettings.setMasterPaused(true);
                    SpotifyRuntime.refreshCurrentActivity();
                    if (counterPill != null) counterPill.setText(counterText());
                });
                return;
            }
            SpotifySettings.setMasterPaused(checked);
            SpotifyRuntime.refreshCurrentActivity();
            if (counterPill != null) counterPill.setText(counterText());
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(marginLeft(sw, 10));
        listContainer.addView(card);
    }

    private void addQuickToolsCard() {
        TextView hdr = label(SpotifyI18n.t("STUDIO & QUICK TOOLS", "PHÒNG THU & CÔNG CỤ NHANH"), 11.2f, ACCENT_GREEN, true);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(10);
        hlp.bottomMargin = dp(6);
        listContainer.addView(hdr, hlp);

        LinearLayout wrap = new LinearLayout(host);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackground(roundedWithBorder(CARD_SURFACE, CARD_BORDER, 16));
        wrap.setPadding(dp(10), dp(10), dp(10), dp(10));

        wrap.addView(toolRow(
                pillButton(SpotifyI18n.t("🎛 Audio EQ", "🎛 Phòng thu EQ"), CHIP_SURFACE, TEXT_PRIMARY, v -> showAudioStudioModal()),
                pillButton(SpotifyI18n.t("⏰ Sleep Timer", "⏰ Hẹn giờ ngủ"), CHIP_SURFACE, TEXT_PRIMARY, v -> SpotifySleepTimer.showDialog(host)),
                pillButton(SpotifyI18n.t("🔁 A-B Loop", "🔁 Lặp A-B"), CHIP_SURFACE, TEXT_PRIMARY, v -> showAbLoopModal())
        ));
        wrap.addView(marginTop(toolRow(
                pillButton(SpotifyI18n.t("🎲 Random Song", "🎲 Ngẫu nhiên"), CHIP_SURFACE, TEXT_PRIMARY, v -> SpotifyPlaybackExtras.playRandomSong(host)),
                pillButton(SpotifyI18n.t("🗑 Trash Bin", "🗑 Thùng rác"), CHIP_SURFACE, TEXT_PRIMARY, v -> showTrashBinModal()),
                pillButton(SpotifyI18n.t("🎨 Theme & Font", "🎨 Màu & Phông"), CHIP_SURFACE, TEXT_PRIMARY, v -> showAppearanceModal())
        ), 8));
        wrap.addView(marginTop(toolRow(
                pillButton(SpotifyI18n.t("📊 Stats", "📊 Thống kê"), CHIP_SURFACE, TEXT_PRIMARY, v -> showStatsModal()),
                pillButton(SpotifyI18n.t("💾 Backup JSON", "💾 Sao lưu JSON"), CHIP_SURFACE, TEXT_PRIMARY, v -> showBackupModal()),
                pillButton(SpotifyI18n.t("🩺 Diagnostics", "🩺 Chẩn đoán"), CHIP_SURFACE, TEXT_PRIMARY, v -> showDiagnosticsModal())
        ), 8));
        wrap.addView(marginTop(toolRow(
                pillButton(SpotifyI18n.t("🛠️ Shuffle & Comfort", "🛠️ Xáo trộn & Dịu mắt"), CHIP_SURFACE, TEXT_PRIMARY, v -> showComfortShuffleModal()),
                pillButton(SpotifyI18n.t("🔒 App Lock PIN", "🔒 Khóa ứng dụng"), CHIP_SURFACE, TEXT_PRIMARY, v -> showAppLockModal()),
                pillButton(SpotifyI18n.t("🔄 Reset", "🔄 Đặt lại"), 0xFF331C1C, 0xFFFF9E9E, v -> showResetConfirmModal())
        ), 8));

        listContainer.addView(wrap);
    }

    private LinearLayout toolRow(View a, View b, View c) {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp2.leftMargin = dp(6);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp3.leftMargin = dp(6);
        for (View v : new View[]{a, b, c}) {
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                tv.setGravity(Gravity.CENTER);
                tv.setMinHeight(dp(50));
                tv.setMaxLines(2);
            }
        }
        row.addView(a, lp1);
        row.addView(b, lp2);
        row.addView(c, lp3);
        return row;
    }

    private Switch buildAccessibleSwitch(String desc, boolean checked) {
        Switch sw = new Switch(host);
        sw.setContentDescription(desc);
        sw.setShowText(false);
        sw.setTextOn("");
        sw.setTextOff("");
        sw.setText("");
        sw.setThumbTextPadding(0);
        sw.setThumbTintList(null);
        sw.setTrackTintList(null);
        sw.setTrackDrawable(buildSwitchTrack());
        sw.setThumbDrawable(buildSwitchThumb());
        sw.setSwitchMinWidth(dp(56));
        sw.setMinWidth(dp(56));
        sw.setMinHeight(dp(48));
        sw.setGravity(Gravity.CENTER_VERTICAL);
        sw.setChecked(checked);
        return sw;
    }

    private StateListDrawable buildSwitchTrack() {
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{-android.R.attr.state_enabled}, makeTrackPill(0xFF202824, 0xFF2D3832));
        track.addState(new int[]{android.R.attr.state_checked}, makeTrackPill(ACCENT_GREEN, ACCENT_GREEN));
        track.addState(new int[]{}, makeTrackPill(0xFF34443C, 0xFF566B60));
        return track;
    }

    private GradientDrawable makeTrackPill(int fill, int border) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(14));
        d.setSize(dp(56), dp(28));
        d.setStroke(Math.max(1, dp(1)), border);
        return d;
    }

    private StateListDrawable buildSwitchThumb() {
        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{-android.R.attr.state_enabled}, makeThumbCircle(0xFF6A7870));
        thumb.addState(new int[]{android.R.attr.state_checked}, makeThumbCircle(Color.WHITE));
        thumb.addState(new int[]{}, makeThumbCircle(0xFFD5E0DA));
        return thumb;
    }

    private LayerDrawable makeThumbCircle(int fill) {
        GradientDrawable boundsSpacer = new GradientDrawable();
        boundsSpacer.setShape(GradientDrawable.RECTANGLE);
        boundsSpacer.setColor(Color.TRANSPARENT);
        boundsSpacer.setSize(dp(28), dp(28));

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(fill);
        circle.setSize(dp(22), dp(22));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{boundsSpacer, circle});
        int inset = dp(3);
        ld.setLayerInset(1, inset, inset, inset, inset);
        return ld;
    }

    private View buildFeatureRow(SpotifyPatchFeature f) {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(9), dp(2), dp(9));

        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);

        String modeTag = "";
        if (f.toggleMode == SpotifyPatchFeature.ToggleMode.RESTART) {
            modeTag = SpotifyI18n.t(" · Restart", " · Khởi động lại");
        } else if (f.toggleMode == SpotifyPatchFeature.ToggleMode.PATCH_TIME) {
            modeTag = SpotifyI18n.t(" · Patch-time", " · Khi vá");
        }
        boolean applied = SpotifySettings.getAppliedFeatureCount() == 0 || SpotifySettings.isApplied(f);
        String titleTxt = SpotifyI18n.t(f.titleEn, f.titleVi) + modeTag;
        col.addView(label(titleTxt, 13.6f, applied ? TEXT_PRIMARY : TEXT_SECONDARY, true));
        col.addView(label(SpotifyI18n.t(f.descEn, f.descVi), 11.4f, TEXT_SECONDARY, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (f.toggleMode == SpotifyPatchFeature.ToggleMode.PATCH_TIME) {
            TextView badge = pillButton(
                    applied ? SpotifyI18n.t("Applied", "Đã vá") : SpotifyI18n.t("Not patched", "Chưa vá"),
                    applied ? 0xFF143122 : CHIP_SURFACE, applied ? ACCENT_GREEN : TEXT_SECONDARY, null);
            row.addView(marginLeft(badge, 8));
        } else {
            Switch sw = buildAccessibleSwitch(titleTxt, SpotifySettings.isFeatureEnabled(f));
            sw.setEnabled(applied);
            final boolean[] programmatic = {false};
            sw.setOnCheckedChangeListener((b, checked) -> {
                if (programmatic[0]) return;
                if (f == SpotifyPatchFeature.BIOMETRIC_APP_LOCK && checked) {
                    if (!SpotifyAppLock.canAuthenticate(host)) {
                        programmatic[0] = true;
                        sw.setChecked(false);
                        programmatic[0] = false;
                        toast(SpotifyI18n.t("Set a backup PIN or device screen lock first",
                                "Hãy thiết lập mã PIN dự phòng hoặc khóa màn hình thiết bị trước"));
                        showAppLockModal();
                        return;
                    }
                    SpotifyAppLock.markSessionUnlocked();
                } else if (f == SpotifyPatchFeature.BIOMETRIC_APP_LOCK && !checked && SpotifyAppLock.isLockEnabled()) {
                    programmatic[0] = true;
                    sw.setChecked(true);
                    programmatic[0] = false;
                    SpotifyAppLock.requireAuthForSecurityChange(host, () -> {
                        programmatic[0] = true;
                        sw.setChecked(false);
                        programmatic[0] = false;
                        SpotifySettings.setFeatureEnabled(f, false);
                        SpotifyRuntime.refreshCurrentActivity();
                        if (counterPill != null) counterPill.setText(counterText());
                    });
                    return;
                }
                SpotifySettings.setFeatureEnabled(f, checked);
                SpotifyRuntime.refreshCurrentActivity();
                if (counterPill != null) counterPill.setText(counterText());
            });
            if (applied) {
                row.setOnClickListener(v -> sw.toggle());
            }
            row.addView(marginLeft(sw, 10));
        }
        return row;
    }

    // ---- Dedicated Interactive Sub-Modals ----

    private void showAudioStudioModal() {
        LinearLayout body = modalContainer();
        int sid = SpotifyAudioStudio.getCurrentSessionId();
        body.addView(label(SpotifyI18n.t("Audio Session: " + (sid > 0 ? "#" + sid : "Waiting for playback"),
                "Phiên âm thanh: " + (sid > 0 ? "#" + sid : "Đang chờ phát nhạc")), 12f, ACCENT_GREEN, true));

        String[] names = SpotifyI18n.isVietnamese() ? SpotifyAudioStudio.PRESET_NAMES_VI : SpotifyAudioStudio.PRESET_NAMES_EN;
        TextView presetBtn = pillButton(SpotifyI18n.t("EQ Preset: ", "Cấu hình EQ: ") + names[SpotifySettings.getEqPreset()],
                CHIP_SURFACE, TEXT_PRIMARY, null);
        presetBtn.setOnClickListener(v -> darkDialog()
                .setTitle(SpotifyI18n.t("Select EQ Preset", "Chọn cấu hình EQ"))
                .setItems(names, (d, which) -> {
                    SpotifySettings.setEqPreset(which);
                    SpotifyAudioStudio.refresh();
                    presetBtn.setText(SpotifyI18n.t("EQ Preset: ", "Cấu hình EQ: ") + names[which]);
                }).show());
        body.addView(marginTop(presetBtn, 10));

        addSlider(body, SpotifyI18n.t("Bass Boost", "Tăng âm trầm (Bass)"), 1000, SpotifySettings.getBassStrength(),
                v -> (v / 10) + "%", val -> { SpotifySettings.setBassStrength(val); SpotifyAudioStudio.refresh(); });
        addSlider(body, SpotifyI18n.t("Loudness Enhancer", "Khuếch đại âm lượng"), 1500, SpotifySettings.getLoudnessMb(),
                v -> String.format(Locale.US, "+%.1f dB", v / 100f), val -> { SpotifySettings.setLoudnessMb(val); SpotifyAudioStudio.refresh(); });
        addSlider(body, SpotifyI18n.t("Safe Volume Ceiling", "Giới hạn âm lượng bảo vệ tai"), 50, SpotifySettings.getSafeCeilingPct() - 50,
                v -> (v + 50) + "%", val -> { SpotifySettings.setSafeCeilingPct(val + 50); SpotifyAudioStudio.refresh(); });

        darkDialog()
                .setTitle(SpotifyI18n.t("Audio Studio DSP", "Phòng thu âm thanh DSP"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void showAbLoopModal() {
        LinearLayout body = modalContainer();
        TextView status = label(abStatusText(), 13f, ACCENT_GREEN, true);
        body.addView(status);

        LinearLayout row = toolRow(
                pillButton(SpotifyI18n.t("Mark A", "Đặt mốc A"), CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    SpotifyPlaybackExtras.markCurrentAsA();
                    status.setText(abStatusText());
                }),
                pillButton(SpotifyI18n.t("Mark B & Loop", "Đặt B & Lặp"), 0xFF143122, ACCENT_GREEN, v -> {
                    SpotifyPlaybackExtras.markCurrentAsB();
                    status.setText(abStatusText());
                }),
                pillButton(SpotifyI18n.t("Clear", "Xóa vòng lặp"), 0xFF331C1C, 0xFFFF9E9E, v -> {
                    SpotifyPlaybackExtras.clearAbLoop();
                    status.setText(abStatusText());
                })
        );
        body.addView(marginTop(row, 12));
        darkDialog()
                .setTitle(SpotifyI18n.t("A-B Section Loop", "Lặp đoạn A-B"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private String abStatusText() {
        long a = SpotifyPlaybackExtras.getLoopStartMs();
        long b = SpotifyPlaybackExtras.getLoopEndMs();
        if (SpotifyPlaybackExtras.isAbLoopActive()) {
            return SpotifyI18n.t("Active: " + fmtMs(a) + " → " + fmtMs(b), "Đang lặp: " + fmtMs(a) + " → " + fmtMs(b));
        }
        if (a >= 0) {
            return SpotifyI18n.t("Point A set at " + fmtMs(a) + " — set Point B next", "Đã đặt mốc A tại " + fmtMs(a) + " — hãy chọn mốc B");
        }
        return SpotifyI18n.t("No A-B loop active", "Chưa đặt vòng lặp A-B");
    }

    private void showTrashBinModal() {
        LinearLayout body = modalContainer();
        TextView count = label(trashCountText(), 13f, ACCENT_GREEN, true);
        body.addView(count);

        body.addView(marginTop(pillButton(SpotifyI18n.t("Throw away current song", "Đưa bài đang phát vào Thùng rác"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    boolean ok = SpotifyPlaybackExtras.trashCurrentTrack(host);
                    count.setText(trashCountText());
                    toast(ok ? SpotifyI18n.t("Song trashed & skipped", "Đã bỏ bài vào Thùng rác và chuyển bài")
                            : SpotifyI18n.t("No active track playing", "Chưa có bài hát đang phát"));
                }), 10));
        body.addView(marginTop(pillButton(SpotifyI18n.t("Throw away current artist", "Đưa nghệ sĩ đang phát vào Thùng rác"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    boolean ok = SpotifyPlaybackExtras.trashCurrentArtist(host);
                    count.setText(trashCountText());
                    toast(ok ? SpotifyI18n.t("Artist trashed & skipped", "Đã bỏ nghệ sĩ vào Thùng rác và chuyển bài")
                            : SpotifyI18n.t("No active artist playing", "Chưa có nghệ sĩ đang phát"));
                }), 8));

        LinearLayout io = toolRow(
                pillButton(SpotifyI18n.t("Copy JSON", "Chép JSON"), CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    if (copyToClipboard("spotify_trash_bin", SpotifyPlaybackExtras.exportTrashJson(host))) {
                        toast(SpotifyI18n.t("Copied Trash Bin JSON", "Đã chép JSON Thùng rác"));
                    }
                }),
                pillButton(SpotifyI18n.t("Paste JSON", "Dán JSON"), CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    String clip = readFromClipboard();
                    int n = SpotifyPlaybackExtras.importTrashJson(host, clip);
                    count.setText(trashCountText());
                    toast(n >= 0 ? SpotifyI18n.t("Imported " + n + " items", "Đã nhập " + n + " mục")
                            : SpotifyI18n.t("Invalid Trash Bin JSON", "JSON Thùng rác không hợp lệ"));
                }),
                pillButton(SpotifyI18n.t("Clear all", "Xóa sạch"), 0xFF331C1C, 0xFFFF9E9E, v -> {
                    SpotifyPlaybackExtras.clearTrash(host);
                    count.setText(trashCountText());
                })
        );
        body.addView(marginTop(io, 10));
        darkDialog()
                .setTitle(SpotifyI18n.t("Trash Bin (Spicetify JSON)", "Thùng rác (Tương thích Spicetify JSON)"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private String trashCountText() {
        int s = SpotifyPlaybackExtras.getTrashedSongCount(host);
        int a = SpotifyPlaybackExtras.getTrashedArtistCount(host);
        return SpotifyI18n.t("Blocked: " + s + " songs · " + a + " artists", "Đang chặn: " + s + " bài hát · " + a + " nghệ sĩ");
    }

    private void showAppearanceModal() {
        LinearLayout body = modalContainer();
        String[] palettes = SpotifyI18n.isVietnamese() ? SpotifyPlayerTheme.PALETTE_NAMES_VI : SpotifyPlayerTheme.PALETTE_NAMES_EN;
        TextView palBtn = pillButton(SpotifyI18n.t("Player palette: ", "Bảng màu trình phát: ") + palettes[SpotifySettings.getPlayerPaletteIndex()],
                CHIP_SURFACE, TEXT_PRIMARY, null);
        palBtn.setOnClickListener(v -> darkDialog()
                .setTitle(SpotifyI18n.t("Select Player Palette", "Chọn bảng màu trình phát"))
                .setItems(palettes, (d, which) -> {
                    SpotifySettings.setPlayerPaletteIndex(which);
                    palBtn.setText(SpotifyI18n.t("Player palette: ", "Bảng màu trình phát: ") + palettes[which]);
                }).show());
        body.addView(palBtn);

        String[] fonts = SpotifyI18n.isVietnamese() ? SpotifyFontManager.STYLE_NAMES_VI : SpotifyFontManager.STYLE_NAMES_EN;
        TextView fontBtn = pillButton(SpotifyI18n.t("Font style: ", "Phông chữ: ") + fonts[SpotifySettings.getFontStyleIndex()],
                CHIP_SURFACE, TEXT_PRIMARY, null);
        fontBtn.setOnClickListener(v -> darkDialog()
                .setTitle(SpotifyI18n.t("Select App Font", "Chọn phông chữ ứng dụng"))
                .setItems(fonts, (d, which) -> {
                    if (which == 6) {
                        if (host instanceof SpotifySettingsActivity) {
                            ((SpotifySettingsActivity) host).launchSafImportFont();
                        } else if (SpotifyFontManager.hasImportedCustomFont(host)) {
                            SpotifySettings.setFontStyleIndex(6);
                            fontBtn.setText(SpotifyI18n.t("Font style: ", "Phông chữ: ") + fonts[6]);
                            SpotifyRuntime.refreshCurrentActivity();
                        } else {
                            toast(SpotifyI18n.t("Open Spotify X0R Settings via pill or shortcut to import a custom font file",
                                    "Hãy mở Cài đặt Spotify X0R từ nút X0R hoặc lối tắt để nạp tệp phông chữ riêng"));
                        }
                    } else {
                        SpotifySettings.setFontStyleIndex(which);
                        fontBtn.setText(SpotifyI18n.t("Font style: ", "Phông chữ: ") + fonts[which]);
                        SpotifyRuntime.refreshCurrentActivity();
                    }
                }).show());
        body.addView(marginTop(fontBtn, 8));

        addSlider(body, SpotifyI18n.t("UI Font Scale", "Tỉ lệ cỡ chữ giao diện"), 50, SpotifySettings.getFontScalePercent() - 85,
                v -> (v + 85) + "%", val -> { SpotifySettings.setFontScalePercent(val + 85); SpotifyRuntime.refreshCurrentActivity(); });

        darkDialog()
                .setTitle(SpotifyI18n.t("Theme & Typography Studio", "Xưởng Màu sắc & Phông chữ"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void showComfortShuffleModal() {
        LinearLayout body = modalContainer();
        addSwitchRow(body, SpotifyI18n.t("Single-tap Shuffle+ button", "Chạm 1 lần để chạy Shuffle+"),
                SpotifySettings.isShuffleTapEnabled(), SpotifySettings::setShuffleTapEnabled);
        addSlider(body, SpotifyI18n.t("Shuffle+ cooldown (hours)", "Đẩy bài vừa nghe xuống cuối (giờ)"), 168,
                SpotifySettings.getShuffleCooldownHours(), v -> v + "h", SpotifySettings::setShuffleCooldownHours);
        addSwitchRow(body, SpotifyI18n.t("Keep screen awake in app", "Giữ màn hình luôn sáng"),
                SpotifySettings.isKeepScreenOnEnabled(), v -> { SpotifySettings.setKeepScreenOnEnabled(v); SpotifyRuntime.refreshCurrentActivity(); });
        addSlider(body, SpotifyI18n.t("OLED Night Dimmer", "Lọc dịu sáng đêm AMOLED"), 60,
                SpotifySettings.getNightDimmerPercent(), v -> v == 0 ? SpotifyI18n.t("Off", "Tắt") : v + "%",
                v -> { SpotifySettings.setNightDimmerPercent(v); SpotifyRuntime.refreshCurrentActivity(); });
        addSwitchRow(body, SpotifyI18n.t("Warm night tint filter", "Lớp phủ ánh sáng ấm ban đêm"),
                SpotifySettings.isWarmTintEnabled(), v -> { SpotifySettings.setWarmTintEnabled(v); SpotifyRuntime.refreshCurrentActivity(); });

        String[] orients = SpotifyI18n.isVietnamese()
                ? new String[]{"Tự động (Mặc định)", "Khóa dọc", "Khóa ngang (Xe hơi)", "Xoay 4 chiều cảm biến"}
                : new String[]{"Auto (Stock)", "Portrait lock", "Landscape (Car/Tablet)", "Full sensor"};
        TextView oriBtn = pillButton(SpotifyI18n.t("Orientation: ", "Hướng màn hình: ") + orients[SpotifySettings.getOrientationMode()],
                CHIP_SURFACE, TEXT_PRIMARY, null);
        oriBtn.setOnClickListener(v -> darkDialog()
                .setItems(orients, (d, which) -> {
                    SpotifySettings.setOrientationMode(which);
                    oriBtn.setText(SpotifyI18n.t("Orientation: ", "Hướng màn hình: ") + orients[which]);
                    SpotifyRuntime.refreshCurrentActivity();
                }).show());
        body.addView(marginTop(oriBtn, 8));

        darkDialog()
                .setTitle(SpotifyI18n.t("Shuffle+, Comfort & Orientation", "Shuffle+, Bảo vệ mắt & Hướng xoay"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void showAppLockModal() {
        LinearLayout body = modalContainer();
        addSwitchRow(body, SpotifyI18n.t("Recents & screenshot shield (FLAG_SECURE)", "Khiên che Đa nhiệm & chống chụp màn hình"),
                SpotifySettings.isRecentsShieldEnabled(), v -> { SpotifySettings.setRecentsShieldEnabled(v); SpotifyRuntime.refreshCurrentActivity(); });
        EditText pinInput = new EditText(host);
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setHint(SpotifyI18n.t("Optional backup PIN (leave blank to clear)", "Mã PIN dự phòng (để trống để xóa)"));
        pinInput.setTextColor(TEXT_PRIMARY);
        pinInput.setHintTextColor(TEXT_SECONDARY);
        body.addView(marginTop(pinInput, 8));

        AlertDialog dialog = darkDialog()
                .setTitle(SpotifyI18n.t("App Lock & Privacy Shield", "Khóa ứng dụng & Khiên riêng tư"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Save PIN", "Lưu mã PIN"), (d, w) -> {
                    final String candidatePin = pinInput.getText().toString();
                    if (candidatePin.trim().isEmpty()
                            && SpotifyAppLock.isLockEnabled()
                            && !SpotifyAppLock.hasDeviceLockAuth(host)) {
                        toast(SpotifyI18n.t("Disable App Lock before clearing your only backup PIN",
                                "Hãy tắt Khóa ứng dụng trước khi xóa mã PIN dự phòng duy nhất"));
                        return;
                    }
                    SpotifyAppLock.requireAuthForSecurityChange(host, () -> {
                        SpotifyAppLock.setPin(candidatePin);
                        toast(SpotifyAppLock.hasPinConfigured()
                                ? SpotifyI18n.t("Backup PIN saved", "Đã lưu mã PIN dự phòng")
                                : SpotifyI18n.t("Backup PIN cleared", "Đã xóa mã PIN dự phòng"));
                    });
                })
                .setNegativeButton(SpotifyI18n.t("Close", "Đóng"), null)
                .create();
        SpotifyAppLock.secureSensitiveDialog(dialog);
        dialog.show();
    }

    private void showStatsModal() {
        String text = SpotifyPlaybackExtras.buildStatsSummary(host);
        if (text.isEmpty()) {
            text = SpotifyI18n.t("No local plays recorded yet.", "Chưa có dữ liệu nghe nhạc cục bộ nào.");
        }
        darkDialog()
                .setTitle(SpotifyI18n.t("Offline Listening Statistics", "Thống kê nghe nhạc ngoại tuyến"))
                .setMessage(text)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .setNeutralButton(SpotifyI18n.t("Copy Clean Track Link", "Chép link bài sạch"), (d, w) -> {
                    SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
                    String cleanUrl = st != null ? SpotifyUrlCleaner.buildCanonicalSpotifyUrl(st.trackUri) : null;
                    if (cleanUrl != null) {
                        copyToClipboard("spotify_clean_link", cleanUrl);
                        toast(SpotifyI18n.t("Copied clean link (zero tracking): " + cleanUrl,
                                "Đã chép link sạch (0 mã theo dõi): " + cleanUrl));
                    } else {
                        toast(SpotifyI18n.t("No active track playing", "Chưa có bài hát đang phát"));
                    }
                })
                .setNegativeButton(SpotifyI18n.t("Clear", "Xóa thống kê"), (d, w) -> {
                    SpotifyPlaybackExtras.clearStats(host);
                    toast(SpotifyI18n.t("Listening stats cleared", "Đã xóa dữ liệu thống kê"));
                })
                .show();
    }

    private void showBackupModal() {
        LinearLayout body = modalContainer();
        body.addView(label(SpotifyI18n.t("Portable allowlisted JSON backup (PIN & internal state automatically excluded).",
                "Sao lưu JSON an toàn theo danh sách cho phép (tự động loại bỏ mã PIN và dữ liệu nhạy cảm)."), 12f, TEXT_SECONDARY, false));
        body.addView(marginTop(pillButton(SpotifyI18n.t("Copy JSON to Clipboard", "Sao chép JSON vào bộ nhớ tạm"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    if (copyToClipboard("spotify_x0r_backup", SpotifySettings.exportJson())) {
                        toast(SpotifyI18n.t("Copied settings JSON", "Đã sao chép cài đặt JSON"));
                    }
                }), 10));
        body.addView(marginTop(pillButton(SpotifyI18n.t("Restore JSON from Clipboard", "Khôi phục JSON từ bộ nhớ tạm"),
                CHIP_SURFACE, TEXT_PRIMARY, v -> {
                    int n = SpotifySettings.importJson(readFromClipboard());
                    if (n >= 0) {
                        toast(SpotifyI18n.t("Restored " + n + " settings", "Đã khôi phục " + n + " cài đặt"));
                        rebuildUi();
                        SpotifyRuntime.refreshCurrentActivity();
                    } else {
                        toast(SpotifyI18n.t("Invalid JSON in clipboard", "Dữ liệu JSON trong bộ nhớ tạm không hợp lệ"));
                    }
                }), 8));
        if (host instanceof SpotifySettingsActivity) {
            body.addView(marginTop(pillButton(SpotifyI18n.t("Export .json File (SAF)", "Xuất tệp .json (Không cần quyền bộ nhớ)"),
                    0xFF143122, ACCENT_GREEN, v -> ((SpotifySettingsActivity) host).launchSafExportJson()), 8));
            body.addView(marginTop(pillButton(SpotifyI18n.t("Import .json File (SAF)", "Nhập tệp .json (Không cần quyền bộ nhớ)"),
                    CHIP_SURFACE, TEXT_PRIMARY, v -> ((SpotifySettingsActivity) host).launchSafImportJson()), 8));
        }
        darkDialog()
                .setTitle(SpotifyI18n.t("Backup & Restore", "Sao lưu & Khôi phục"))
                .setView(body)
                .setPositiveButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void showDiagnosticsModal() {
        StringBuilder sb = new StringBuilder();
        sb.append(SpotifyI18n.t("Applied patches: ", "Số bản vá đã áp dụng: "))
                .append(SpotifySettings.getAppliedFeatureCount()).append(" / ").append(SpotifyPatchFeature.values().length).append('\n');
        sb.append(SpotifyI18n.t("Cosmos bridge: ", "Cầu nối Cosmos: "))
                .append(SpotifyPlayerBridge.getDiagnosticSummary()).append('\n');
        sb.append(SpotifyI18n.t("Audio session: ", "Phiên âm thanh: "))
                .append(SpotifyAudioStudio.getCurrentSessionId()).append("\n\n");
        String dump = SpotifyLogger.dumpText();
        sb.append(dump.isEmpty()
                ? SpotifyI18n.t("Empty — no diagnostic logs yet", "Trống — chưa có nhật ký chẩn đoán")
                : dump);
        darkDialog()
                .setTitle(SpotifyI18n.t("Spotify X0R Diagnostics", "Chẩn đoán Spotify X0R"))
                .setMessage(sb.toString())
                .setPositiveButton(SpotifyI18n.t("Copy", "Sao chép"), (d, w) -> {
                    if (copyToClipboard("spotify_x0r_diag", sb.toString())) {
                        toast(SpotifyI18n.t("Diagnostics copied", "Đã sao chép nhật ký chẩn đoán"));
                    }
                })
                .setNegativeButton(SpotifyI18n.t("Clear", "Xóa nhật ký"), (d, w) -> SpotifyLogger.clear())
                .setNeutralButton(SpotifyI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void showResetConfirmModal() {
        darkDialog()
                .setTitle(SpotifyI18n.t("Reset Spotify X0R settings?", "Đặt lại cài đặt Spotify X0R?"))
                .setMessage(SpotifyI18n.t("All live switches and tuners will return to safe recommended defaults.",
                        "Toàn bộ công tắc và cấu hình sẽ quay về giá trị mặc định an toàn."))
                .setPositiveButton(SpotifyI18n.t("Reset", "Đặt lại"), (d, w) ->
                        SpotifyAppLock.requireAuthForSecurityChange(host, () -> {
                            SpotifySettings.resetAll();
                            SpotifyRuntime.refreshCurrentActivity();
                            rebuildUi();
                            toast(SpotifyI18n.t("Settings reset to defaults", "Đã đặt lại về mặc định"));
                        }))
                .setNegativeButton(SpotifyI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    // ---- Presets & Helpers ----

    private void applyPreset(String preset) {
        if ("smooth".equals(preset)) {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIGH_REFRESH_RATE, true);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.RESTORE_HOME_SCROLL, true);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HOME_PULL_TO_REFRESH, true);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.NOW_PLAYING_SCROLL_LOCK, true);
            toast(SpotifyI18n.t("Applied Smooth 120Hz preset", "Đã bật cấu hình Siêu mượt 120Hz"));
        } else if ("audio".equals(preset)) {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.AUDIO_STUDIO_DSP, true);
            SpotifySettings.setEqPreset(1);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SHUFFLE_PLUS, true);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.AUTO_PAUSE_NOISY, true);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SLEEP_TIMER_STUDIO, true);
            toast(SpotifyI18n.t("Applied Audiophile Studio preset", "Đã bật cấu hình Phòng thu Audiophile"));
        } else if ("night".equals(preset)) {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.DARK_AMOLED_PLAYER, true);
            SpotifySettings.setPlayerPaletteIndex(0);
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SCREEN_COMFORT_DIMMER, true);
            SpotifySettings.setNightDimmerPercent(35);
            SpotifySettings.setWarmTintEnabled(true);
            toast(SpotifyI18n.t("Applied AMOLED Night preset", "Đã bật cấu hình Đêm AMOLED"));
        } else if ("privacy".equals(preset)) {
            SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SANITIZE_SHARING_LINKS, true);
            SpotifySettings.setRecentsShieldEnabled(true);
            if (SpotifyAppLock.canAuthenticate(host)) {
                SpotifyAppLock.markSessionUnlocked();
                SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, true);
                toast(SpotifyI18n.t("Applied Maximum Privacy preset", "Đã bật cấu hình Riêng tư tối đa"));
            } else {
                toast(SpotifyI18n.t("Privacy shields enabled — set a backup PIN to enable App Lock",
                        "Đã bật khiên riêng tư — hãy đặt mã PIN dự phòng để bật Khóa ứng dụng"));
                showAppLockModal();
            }
        }
        SpotifyRuntime.refreshCurrentActivity();
        populateList();
    }

    private boolean matchesSearch(SpotifyPatchFeature f, String folded) {
        if (folded.isEmpty()) return true;
        return SpotifyI18n.foldForSearch(f.titleEn).contains(folded)
                || SpotifyI18n.foldForSearch(f.titleVi).contains(folded)
                || SpotifyI18n.foldForSearch(f.descEn).contains(folded)
                || SpotifyI18n.foldForSearch(f.descVi).contains(folded)
                || SpotifyI18n.foldForSearch(f.id).contains(folded);
    }

    private int visibleFeatureTotal() {
        int applied = SpotifySettings.getAppliedFeatureCount();
        return applied > 0 ? applied : SpotifyPatchFeature.values().length;
    }

    private AlertDialog.Builder darkDialog() {
        return new AlertDialog.Builder(host, android.R.style.Theme_Material_Dialog_Alert) {
            @Override
            public AlertDialog show() {
                AlertDialog d = create();
                SpotifyAppLock.secureDialog(d);
                d.show();
                return d;
            }
        };
    }

    private String counterText() {
        int total = SpotifySettings.getAppliedFeatureCount();
        int enabled;
        if (total == 0) {
            total = SpotifyPatchFeature.values().length;
            enabled = 0;
            if (!SpotifySettings.isMasterPaused() && !SpotifySettings.isSafeModeActive()) {
                for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                    if (SpotifySettings.isFeatureEnabled(f)) enabled++;
                }
            }
        } else {
            enabled = SpotifySettings.getEnabledAppliedFeatureCount();
        }
        return SpotifyI18n.t(enabled + " / " + total + " active", enabled + " / " + total + " đang bật");
    }

    private String langBadge() {
        String lang = SpotifySettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang)) return "Tiếng Việt";
        if ("en".equalsIgnoreCase(lang)) return "English";
        return SpotifyI18n.t("Auto", "Tự động");
    }

    private void cycleLanguage() {
        String cur = SpotifySettings.getLanguage();
        if ("auto".equalsIgnoreCase(cur)) SpotifySettings.setLanguage("vi");
        else if ("vi".equalsIgnoreCase(cur)) SpotifySettings.setLanguage("en");
        else SpotifySettings.setLanguage("auto");
    }

    private TextView filterChip(SpotifyPatchFeature.Section sec, String text) {
        boolean sel = (sec == activeFilter);
        return pillButton(text, sel ? ACCENT_GREEN : CHIP_SURFACE, sel ? 0xFF0A120D : TEXT_PRIMARY, v -> {
            activeFilter = sec;
            rebuildUi();
        });
    }

    private LinearLayout modalContainer() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(10));
        return box;
    }

    private void addSwitchRow(LinearLayout parent, String title, boolean checked, java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        row.addView(label(title, 13f, TEXT_PRIMARY, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = buildAccessibleSwitch(title, checked);
        sw.setOnCheckedChangeListener((b, c) -> onChange.accept(c));
        row.setOnClickListener(v -> sw.toggle());
        row.addView(marginLeft(sw, 10));
        parent.addView(row);
    }

    private void addSlider(LinearLayout parent, String title, int max, int cur,
                           java.util.function.IntFunction<String> formatter, java.util.function.IntConsumer onChange) {
        TextView lbl = label(title + ": " + formatter.apply(cur), 12.5f, TEXT_PRIMARY, false);
        parent.addView(marginTop(lbl, 8));
        SeekBar bar = new SeekBar(host);
        bar.setMax(max);
        bar.setProgress(Math.max(0, Math.min(max, cur)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                lbl.setText(title + ": " + formatter.apply(p));
                if (fromUser) onChange.accept(p);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(bar);
    }

    private boolean copyToClipboard(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private String readFromClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(host);
                return cs == null ? "" : cs.toString();
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private void toast(String msg) {
        Toast.makeText(host, msg, Toast.LENGTH_SHORT).show();
    }

    private static String fmtMs(long ms) {
        long s = Math.max(0L, ms) / 1000L;
        return String.format(Locale.US, "%d:%02d", s / 60L, s % 60L);
    }

    private TextView label(String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(host);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView pillButton(String text, int bg, int fg, View.OnClickListener onClick) {
        TextView tv = label(text, 12f, fg, true);
        tv.setPadding(dp(11), dp(6), dp(11), dp(6));
        tv.setBackground(rounded(bg, 14));
        if (onClick != null) tv.setOnClickListener(onClick);
        return tv;
    }

    private View divider() {
        View v = new View(host);
        v.setBackgroundColor(CARD_BORDER);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        return v;
    }

    private View marginLeft(View v, int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(dpVal);
        v.setLayoutParams(lp);
        return v;
    }

    private View marginTop(View v, int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        v.setLayoutParams(lp);
        return v;
    }

    private GradientDrawable rounded(int fill, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable roundedWithBorder(int fill, int border, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        d.setStroke(Math.max(1, dp(1)), border);
        return d;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
