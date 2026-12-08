package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import app.zaxor.extension.chess.BuildConfig;
import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.logs.LogsActivity;
import app.zaxor.extension.chess.x0r.TelemetryBlocker;

/**
 * Renders the dedicated Studio Appearance & Personalization engine page (PAGE_STUDIO_THEME)
 * and the Patch Management Dashboard & About screen (PAGE_ABOUT).
 */
final class StudioAppearancePage {
    private static final String GITHUB_REPO = "https://github.com/K4Z3X0R/kazexor-patches";

    private StudioAppearancePage() {}

    // =========================================================================
    // 1. STUDIO APPEARANCE & THEME ENGINE (PAGE_STUDIO_THEME)
    // =========================================================================

    static void renderThemeCustomizer(ChessX0RStudioPages.Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout list = h.list();
        boolean wide = act.getResources().getConfiguration().screenWidthDp >= 640;

        // Live Interactive Preview Card
        list.addView(buildLivePreviewCard(act, t), StudioComponents.cardParams(act, t, 8));

        // 1. Theme Mode (System / Dark / AMOLED / Light)
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Chế độ nền giao diện", "Appearance Mode"),
            t.accent, t.accentSecondary, null));
        String curMode = StudioThemeEngine.themeMode();
        String[] modeIds = {
            StudioThemeEngine.MODE_SYSTEM,
            StudioThemeEngine.MODE_DARK,
            StudioThemeEngine.MODE_AMOLED,
            StudioThemeEngine.MODE_LIGHT
        };
        String[] modeLabels = {
            ChessI18n.t("Hệ thống", "System"),
            ChessI18n.t("Tối", "Dark"),
            "AMOLED",
            ChessI18n.t("Sáng", "Light")
        };
        int modeIdx = 1;
        for (int i = 0; i < modeIds.length; i++) if (modeIds[i].equals(curMode)) modeIdx = i;
        list.addView(StudioComponents.segmentedControl(act, t, modeLabels, modeIdx, idx -> {
            StudioThemeEngine.setThemeMode(modeIds[idx]);
            h.refresh();
        }), StudioComponents.cardParams(act, t, 2));

        // 2. 10 Curated Gradient / Material You / Pastel / Vibrant / Minimalist Theme Presets
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("10 Bộ chủ đề Studio cao cấp", "10 Studio Color & Gradient Themes"),
            t.accent, t.accentSecondary,
            Build.VERSION.SDK_INT >= 31 ? ChessI18n.t("Hỗ trợ A12+", "A12+ Ready") : "10"));
        LinearLayout presetGrid = new LinearLayout(act);
        presetGrid.setOrientation(LinearLayout.VERTICAL);
        String activePreset = StudioThemeEngine.presetId();
        int cols = wide ? 3 : 2;
        int gap = StudioComponents.dp(act, 10);
        int mh = StudioComponents.dp(act, t.cardMarginH());
        for (int i = 0; i < StudioThemeEngine.PRESETS.length; i += cols) {
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                if (c > 0) row.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
                int idx = i + c;
                if (idx < StudioThemeEngine.PRESETS.length) {
                    row.addView(buildPresetTile(act, t, StudioThemeEngine.PRESETS[idx], activePreset, h),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                } else {
                    row.addView(new View(act), new LinearLayout.LayoutParams(0, 1, 1f));
                }
            }
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.setMargins(mh, i == 0 ? StudioComponents.dp(act, 2) : gap, mh, 0);
            presetGrid.addView(row, rLp);
        }
        list.addView(presetGrid);

        // 3. Custom Accent Override
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Màu nhấn tùy chỉnh", "Custom Accent Override"),
            t.accent, t.accentSecondary, null));
        LinearLayout accentCard = StudioComponents.card(act, t);
        list.addView(accentCard, StudioComponents.cardParams(act, t, 2));
        boolean customOn = StudioThemeEngine.useCustomAccent();
        accentCard.addView(buildSwitchItem(act, t,
            ChessI18n.t("Dùng màu nhấn riêng cho Studio", "Use Custom Studio Accent"),
            ChessI18n.t("Ghi đè màu nhấn chủ đề bằng màu bạn tự pha (tự tạo cặp màu gradient hài hòa).",
                "Override the preset accent with any custom color (auto-generates a harmonic gradient pair)."),
            customOn, on -> {
                StudioThemeEngine.setUseCustomAccent(on);
                h.refresh();
            }));
        accentCard.addView(StudioComponents.divider(act, t, 16));
        LinearLayout pickRow = new LinearLayout(act);
        pickRow.setOrientation(LinearLayout.HORIZONTAL);
        pickRow.setGravity(Gravity.CENTER_VERTICAL);
        pickRow.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, t.rowPadV()),
            StudioComponents.dp(act, 16), StudioComponents.dp(act, t.rowPadV()));
        pickRow.setBackground(StudioComponents.rowRipple(t));
        if (!customOn) pickRow.setAlpha(0.75f);
        View swatch = new View(act);
        swatch.setBackground(StudioComponents.gradientRect(
            t.accent, t.accentSecondary, StudioComponents.dp(act, 10),
            Math.max(1, StudioComponents.dp(act, 1)), t.border));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 38), StudioComponents.dp(act, 26));
        swLp.setMarginEnd(StudioComponents.dp(act, 12));
        pickRow.addView(swatch, swLp);
        LinearLayout pTxt = new LinearLayout(act);
        pTxt.setOrientation(LinearLayout.VERTICAL);
        pTxt.addView(StudioComponents.text(act, ChessI18n.t("Chọn màu nhấn Studio (HSV)", "Pick Studio Accent Color (HSV)"), 14.5f, t.textPrimary, true));
        pTxt.addView(StudioComponents.text(act, String.format(Locale.ROOT, "#%06X → #%06X", t.accent & 0xFFFFFF, t.accentSecondary & 0xFFFFFF), 12f, t.textSecondary, false));
        pickRow.addView(pTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView pickChev = new ImageView(act);
        pickChev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.textMuted));
        pickRow.addView(pickChev, new LinearLayout.LayoutParams(StudioComponents.dp(act, 18), StudioComponents.dp(act, 18)));
        pickRow.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            ColorPicker.show(act, ChessI18n.t("Màu nhấn Chess X0R Studio", "Chess X0R Studio Accent"),
                StudioThemeEngine.customAccentColor(), picked -> {
                    StudioThemeEngine.setCustomAccentColor(picked);
                    h.refresh();
                });
        });
        accentCard.addView(pickRow);

        // 4. Layout, Geometry, Icon Styles & Surface Effects (Harmonized to theme accent)
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Hình khối, Bố cục & Bề mặt", "Geometry, Density & Surface Effects"),
            t.accent, t.accentSecondary, null));
        LinearLayout layoutCard = StudioComponents.card(act, t);
        list.addView(layoutCard, StudioComponents.cardParams(act, t, 2));

        layoutCard.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Độ bo góc thẻ (Corner Radius)", "Card Corner Radius"),
            8, 26, StudioThemeEngine.cornerDp(), "dp",
            StudioThemeEngine::setCornerDp, h::refresh));
        layoutCard.addView(StudioComponents.divider(act, t, 16));
        layoutCard.addView(buildSwitchItem(act, t,
            ChessI18n.t("Khung đầu trang Gradient & Bàn cờ mờ", "Gradient Hero Header & Watermark"),
            ChessI18n.t("Bật nền chuyển sắc sang trọng với hoa văn bàn cờ tinh tế ở thẻ đầu trang.",
                "Enable rich diagonal gradient hero banner with subtle geometric chessboard watermark."),
            StudioThemeEngine.headerGradientEnabled(), on -> {
                StudioThemeEngine.setHeaderGradientEnabled(on);
                h.refresh();
            }));

        list.addView(StudioComponents.caption(act, t, ChessI18n.t("Mật độ hiển thị (Interface Density)", "Interface Density")));
        String[] densIds = {StudioThemeEngine.DENSITY_COMPACT, StudioThemeEngine.DENSITY_COMFORTABLE, StudioThemeEngine.DENSITY_SPACIOUS};
        String[] densLabels = {ChessI18n.t("Gọn gàng", "Compact"), ChessI18n.t("Cân đối", "Balanced"), ChessI18n.t("Thoáng rộng", "Spacious")};
        int densIdx = 1;
        for (int i = 0; i < densIds.length; i++) if (densIds[i].equals(StudioThemeEngine.density())) densIdx = i;
        list.addView(StudioComponents.segmentedControl(act, t, densLabels, densIdx, idx -> {
            StudioThemeEngine.setDensity(densIds[idx]);
            h.refresh();
        }), StudioComponents.cardParams(act, t, 4));

        list.addView(StudioComponents.caption(act, t, ChessI18n.t("Kiểu khung biểu tượng (Icon Container Style)", "Icon Container Style")));
        String[] icIds = {StudioThemeEngine.ICON_SQUIRCLE, StudioThemeEngine.ICON_GRADIENT, StudioThemeEngine.ICON_CIRCLE, StudioThemeEngine.ICON_OUTLINED};
        String[] icLabels = {"Squircle", "Gradient", ChessI18n.t("Tròn", "Circle"), ChessI18n.t("Viền", "Outline")};
        int icIdx = 0;
        for (int i = 0; i < icIds.length; i++) if (icIds[i].equals(StudioThemeEngine.iconStyle())) icIdx = i;
        list.addView(StudioComponents.segmentedControl(act, t, icLabels, icIdx, idx -> {
            StudioThemeEngine.setIconStyle(icIds[idx]);
            h.refresh();
        }), StudioComponents.cardParams(act, t, 4));

        list.addView(StudioComponents.caption(act, t, ChessI18n.t("Chất liệu mặt thẻ (Surface Treatment)", "Card Surface Style")));
        String[] sfIds = {StudioThemeEngine.SURFACE_ELEVATED, StudioThemeEngine.SURFACE_GLASS, StudioThemeEngine.SURFACE_FLAT};
        String[] sfLabels = {ChessI18n.t("Nổi chiều sâu", "Elevated"), ChessI18n.t("Kính mờ", "Frosted Glass"), ChessI18n.t("Phẳng tối giản", "Flat Tonal")};
        int sfIdx = 0;
        for (int i = 0; i < sfIds.length; i++) if (sfIds[i].equals(StudioThemeEngine.surfaceStyle())) sfIdx = i;
        list.addView(StudioComponents.segmentedControl(act, t, sfLabels, sfIdx, idx -> {
            StudioThemeEngine.setSurfaceStyle(sfIds[idx]);
            h.refresh();
        }), StudioComponents.cardParams(act, t, 4));

        // 5. Motion & Haptics
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Hoạt ảnh & Phản hồi xúc giác", "Motion Design & Haptics"),
            t.accent, t.accentSecondary, null));
        String[] anIds = {StudioThemeEngine.ANIM_SMOOTH, StudioThemeEngine.ANIM_SNAPPY, StudioThemeEngine.ANIM_REDUCED};
        String[] anLabels = {ChessI18n.t("Mượt mà", "Smooth"), ChessI18n.t("Nhanh gọn", "Snappy"), ChessI18n.t("Giảm hiệu ứng", "Reduced")};
        int anIdx = 0;
        for (int i = 0; i < anIds.length; i++) if (anIds[i].equals(StudioThemeEngine.animationMode())) anIdx = i;
        list.addView(StudioComponents.segmentedControl(act, t, anLabels, anIdx, idx -> {
            StudioThemeEngine.setAnimationMode(anIds[idx]);
            h.refresh();
        }), StudioComponents.cardParams(act, t, 2));

        LinearLayout hapCard = StudioComponents.card(act, t);
        list.addView(hapCard, StudioComponents.cardParams(act, t, 10));
        hapCard.addView(buildSwitchItem(act, t,
            ChessI18n.t("Rung phản hồi nhẹ khi chạm (Haptics)", "Tactile Haptic Feedback"),
            ChessI18n.t("Phản hồi rung tinh tế khi bật công tắc, kéo thanh trượt và chọn thẻ.",
                "Subtle tactile ticks when toggling switches, sliding bars, and selecting chips."),
            StudioThemeEngine.hapticsEnabled(), on -> {
                StudioThemeEngine.setHapticsEnabled(on);
                h.refresh();
            }));

        // 6. Reset to Default Appearance
        TextView resetBtn = StudioComponents.secondaryButton(act, t,
            ChessI18n.t("Đặt lại giao diện Studio mặc định", "Reset Studio Appearance to Default"),
            v -> {
                StudioThemeEngine.resetAppearance();
                Utils.toast(ChessI18n.t("Đã khôi phục giao diện Studio mặc định!", "Studio appearance reset to default!"));
                h.refresh();
            });
        LinearLayout.LayoutParams rBtnLp = StudioComponents.cardParams(act, t, 14);
        rBtnLp.bottomMargin = StudioComponents.dp(act, 8);
        list.addView(resetBtn, rBtnLp);

        list.addView(StudioComponents.caption(act, t, ChessI18n.t(
            "Mọi thay đổi giao diện Studio áp dụng tức thì không cần khởi động lại và tự động lưu bền vững qua các lần cập nhật.",
            "All Studio appearance changes apply immediately with zero restart and persist cleanly across app restarts.")));
    }

    private static View buildLivePreviewCard(Activity act, StudioThemeEngine.Tokens t) {
        LinearLayout wrap = StudioComponents.heroCard(act, t);
        wrap.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, 14),
            StudioComponents.dp(act, 16), StudioComponents.dp(act, 14));

        int onHeroTitle = t.headerGradient ? Color.WHITE : t.textPrimary;
        int onHeroSub = t.headerGradient ? 0xDDFFFFFF : t.textSecondary;

        LinearLayout headerRow = new LinearLayout(act);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.addView(StudioComponents.text(act, ChessI18n.t("Xem trước trực tiếp", "Live Theme Preview"), 14.5f, onHeroTitle, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        StudioThemeEngine.Preset activeP = StudioThemeEngine.findPreset(t.presetId);
        String badgeLabel = (activeP != null ? activeP.name() : "Studio") + " · " + t.cornerDp + "dp";
        headerRow.addView(StudioComponents.badgePill(act, badgeLabel,
            t.headerGradient ? 0x36000000 : t.accentContainer,
            t.headerGradient ? Color.WHITE : t.accent));
        wrap.addView(headerRow);

        // Mini embedded interactive Studio card preview using ACTIVE theme accent
        LinearLayout mini = StudioComponents.card(act, t);
        mini.setPadding(StudioComponents.dp(act, 12), StudioComponents.dp(act, 8),
            StudioComponents.dp(act, 12), StudioComponents.dp(act, 8));
        LinearLayout miniRow = new LinearLayout(act);
        miniRow.setOrientation(LinearLayout.HORIZONTAL);
        miniRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconBox = StudioComponents.iconBadge(act, t,
            StudioIcons.create(StudioIcons.IC_SPARKLES, Color.WHITE), t.accent, t.accentSecondary, 36);
        LinearLayout.LayoutParams ibLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 36), StudioComponents.dp(act, 36));
        ibLp.setMarginEnd(StudioComponents.dp(act, 10));
        miniRow.addView(iconBox, ibLp);

        LinearLayout mTxt = new LinearLayout(act);
        mTxt.setOrientation(LinearLayout.VERTICAL);
        mTxt.addView(StudioComponents.text(act, "Stockfish 19 · Royal Atelier", 13.5f, t.textPrimary, true));
        mTxt.addView(StudioComponents.text(act,
            ChessI18n.t("Thử bấm công tắc để cảm nhận hoạt ảnh!", "Tap the switch to test live spring motion!"),
            11.5f, t.textSecondary, false));
        miniRow.addView(mTxt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioSwitch sampleSw = new StudioComponents.StudioSwitch(act, t, true, checked -> {});
        sampleSw.setContentDescription(ChessI18n.t("Công tắc xem trước", "Preview switch"));
        miniRow.addView(sampleSw);
        mini.addView(miniRow);

        LinearLayout.LayoutParams miniLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        miniLp.topMargin = StudioComponents.dp(act, 10);
        wrap.addView(mini, miniLp);

        // Localized human-readable mode summary (zero raw internal keys!)
        String summary = StudioThemeEngine.densityLabel(t.density)
            + " · " + StudioThemeEngine.surfaceLabel(t.surfaceStyle)
            + " · " + StudioThemeEngine.animLabel(t.animMode);
        TextView note = StudioComponents.text(act, summary, 11.5f, onHeroSub, false);
        note.setPadding(0, StudioComponents.dp(act, 8), 0, 0);
        wrap.addView(note);
        return wrap;
    }

    private static View buildPresetTile(
        Activity act, StudioThemeEngine.Tokens t,
        StudioThemeEngine.Preset preset, String activePresetId,
        ChessX0RStudioPages.Host h
    ) {
        boolean selected = preset.id.equals(activePresetId);
        LinearLayout tile = new LinearLayout(act);
        tile.setOrientation(LinearLayout.VERTICAL);
        float r = StudioComponents.dp(act, Math.min(18, t.cornerDp));
        int strokeW = selected ? StudioComponents.dp(act, 2) : Math.max(1, StudioComponents.dp(act, 1));
        int strokeC = selected ? t.accent : t.border;
        tile.setBackground(StudioComponents.ripple(t, StudioComponents.roundedRect(t.card, r, strokeW, strokeC), r));
        tile.setPadding(StudioComponents.dp(act, 11), StudioComponents.dp(act, 10),
            StudioComponents.dp(act, 11), StudioComponents.dp(act, 10));
        tile.setClipToOutline(true);

        // Gradient bar + clean circular selection radio/check indicator (no confusing square checkbox!)
        LinearLayout strip = new LinearLayout(act);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);

        View gradBar = new View(act);
        gradBar.setBackground(StudioComponents.gradientRect(
            preset.accentPrimary, preset.accentSecondary, StudioComponents.dp(act, 9), 0, 0));
        strip.addView(gradBar, new LinearLayout.LayoutParams(0, StudioComponents.dp(act, 24), 1f));

        FrameLayout radio = new FrameLayout(act);
        int radioSz = StudioComponents.dp(act, 22);
        if (selected) {
            radio.setBackground(StudioComponents.roundedRect(t.accent, radioSz / 2f, 0, 0));
            ImageView chk = new ImageView(act);
            chk.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHECK, t.onAccent));
            radio.addView(chk, new FrameLayout.LayoutParams(StudioComponents.dp(act, 13), StudioComponents.dp(act, 13), Gravity.CENTER));
        } else {
            radio.setBackground(StudioComponents.roundedRect(Color.TRANSPARENT, radioSz / 2f,
                Math.max(1, StudioComponents.dp(act, 1.5f)), StudioThemeEngine.withAlpha(t.textMuted, 0x55)));
        }
        LinearLayout.LayoutParams rdLp = new LinearLayout.LayoutParams(radioSz, radioSz);
        rdLp.setMarginStart(StudioComponents.dp(act, 8));
        strip.addView(radio, rdLp);
        tile.addView(strip);

        TextView tvName = StudioComponents.text(act, preset.name(), 13f, selected ? t.accent : t.textPrimary, true);
        tvName.setMaxLines(1);
        tvName.setPadding(0, StudioComponents.dp(act, 8), 0, 0);
        tile.addView(tvName);

        TextView tag = StudioComponents.text(act, preset.tag(), 11f, t.textSecondary, false);
        tag.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
        tile.addView(tag);

        StudioComponents.attachPressSpring(tile, t);
        tile.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            StudioThemeEngine.setPresetId(preset.id);
            StudioThemeEngine.setUseCustomAccent(false);
            h.refresh();
        });
        return tile;
    }

    // =========================================================================
    // 2. PATCH MANAGEMENT DASHBOARD & ABOUT SCREEN (PAGE_ABOUT)
    // =========================================================================

    static void renderAboutDashboard(ChessX0RStudioPages.Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout list = h.list();
        boolean wide = act.getResources().getConfiguration().screenWidthDp >= 600;

        String hostVer = "4.10.33";
        long hostCode = 0;
        try {
            PackageInfo pi = act.getPackageManager().getPackageInfo(act.getPackageName(), 0);
            if (pi.versionName != null) hostVer = pi.versionName;
            hostCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable ignored) {}

        // 1. Gradient Brand Identity Banner with glass-framed app emblem & scrollable status chips
        LinearLayout banner = StudioComponents.heroCard(act, t);
        banner.setPadding(StudioComponents.dp(act, 18), StudioComponents.dp(act, 16),
            StudioComponents.dp(act, 18), StudioComponents.dp(act, 16));
        int onHero = t.headerGradient ? Color.WHITE : t.textPrimary;
        int onHeroSub = t.headerGradient ? 0xDDFFFFFF : t.textSecondary;

        LinearLayout topRow = new LinearLayout(act);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        try {
            Drawable appIcon = act.getPackageManager().getApplicationIcon(act.getApplicationInfo());
            FrameLayout iconFrame = new FrameLayout(act);
            iconFrame.setBackground(StudioComponents.roundedRect(
                0x24FFFFFF, StudioComponents.dp(act, 15), Math.max(1, StudioComponents.dp(act, 1)), 0x48FFFFFF));
            iconFrame.setPadding(StudioComponents.dp(act, 4), StudioComponents.dp(act, 4),
                StudioComponents.dp(act, 4), StudioComponents.dp(act, 4));
            iconFrame.setClipToOutline(true);
            ImageView iv = new ImageView(act);
            iv.setImageDrawable(appIcon);
            iconFrame.addView(iv, new FrameLayout.LayoutParams(StudioComponents.dp(act, 48), StudioComponents.dp(act, 48)));
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 56), StudioComponents.dp(act, 56));
            iLp.setMarginEnd(StudioComponents.dp(act, 14));
            topRow.addView(iconFrame, iLp);
        } catch (Throwable ignored) {}

        LinearLayout titleCol = new LinearLayout(act);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.addView(StudioComponents.text(act, "Chess X0R Studio", 20f, onHero, true));
        titleCol.addView(StudioComponents.text(act,
            "KazeXor Patches v" + BuildConfig.BUNDLE_VERSION, 13f, onHeroSub, true));
        titleCol.addView(StudioComponents.text(act,
            "Chess.com " + hostVer + (hostCode > 0 ? " (" + hostCode + ")" : ""), 12f, onHeroSub, false));
        topRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(topRow);

        HorizontalScrollView chipScroll = new HorizontalScrollView(act);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(act);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, StudioComponents.dp(act, 12), 0, 0);
        chips.addView(StudioComponents.badgePill(act, "100% Non-Root",
            t.headerGradient ? 0x2EFFFFFF : t.accentContainer,
            t.headerGradient ? Color.WHITE : t.accent));
        chips.addView(new View(act), new LinearLayout.LayoutParams(StudioComponents.dp(act, 8), 1));
        chips.addView(StudioComponents.badgePill(act, "Fair-Play Verified",
            t.headerGradient ? 0x2EFFFFFF : StudioThemeEngine.withAlpha(t.statusGood, 0x24),
            t.headerGradient ? Color.WHITE : t.statusGood));
        chips.addView(new View(act), new LinearLayout.LayoutParams(StudioComponents.dp(act, 8), 1));
        chips.addView(StudioComponents.badgePill(act, "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
            t.headerGradient ? 0x24FFFFFF : t.cardElevated,
            t.headerGradient ? Color.WHITE : t.textPrimary));
        chipScroll.addView(chips);
        banner.addView(chipScroll);
        list.addView(banner, StudioComponents.cardParams(act, t, 8));

        // 2. Live Telemetry KPI Grid (4 columns on wide screens, 2x2 on narrow phones)
        int patched = Features.patchedCount();
        int enabled = Features.enabledCount();
        int disabled = Math.max(0, patched - enabled);
        int blocked = TelemetryBlocker.blockedCount();

        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Tổng quan trạng thái bản vá", "Live Patch Telemetry"),
            t.accent, t.accentSecondary, null));

        int gap = StudioComponents.dp(act, 10);
        int mh = StudioComponents.dp(act, t.cardMarginH());
        View t1 = statTile(act, t, String.valueOf(enabled), ChessI18n.t("Đang bật", "Active"), StudioIcons.IC_CHECK, 0xFF10B981, 0xFF06B6D4);
        View t2 = statTile(act, t, String.valueOf(disabled), ChessI18n.t("Đang tắt", "Disabled"), StudioIcons.IC_PAUSE, 0xFF64748B, 0xFF94A3B8);
        View t3 = statTile(act, t, String.valueOf(patched), ChessI18n.t("Mô-đun", "Modules"), StudioIcons.IC_GRID, 0xFF3B82F6, 0xFF8B5CF6);
        View t4 = statTile(act, t, String.valueOf(blocked), ChessI18n.t("Đã chặn", "Blocked"), StudioIcons.IC_SHIELD, 0xFFEC4899, 0xFFF43F5E);

        if (wide) {
            LinearLayout rowAll = new LinearLayout(act);
            rowAll.setOrientation(LinearLayout.HORIZONTAL);
            rowAll.addView(t1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            rowAll.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
            rowAll.addView(t2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            rowAll.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
            rowAll.addView(t3, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            rowAll.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
            rowAll.addView(t4, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(mh, StudioComponents.dp(act, 2), mh, 0);
            list.addView(rowAll, lp);
        } else {
            LinearLayout row1 = new LinearLayout(act);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.addView(t1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row1.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
            row1.addView(t2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r1Lp.setMargins(mh, StudioComponents.dp(act, 2), mh, 0);
            list.addView(row1, r1Lp);

            LinearLayout row2 = new LinearLayout(act);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            row2.addView(t3, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row2.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
            row2.addView(t4, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r2Lp.setMargins(mh, gap, mh, 0);
            list.addView(row2, r2Lp);
        }

        // 3. Category Breakdown Bars
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Phân bố theo nhóm tính năng", "Feature Category Breakdown"),
            t.accent, t.accentSecondary, null));
        LinearLayout catCard = StudioComponents.card(act, t);
        catCard.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, 12),
            StudioComponents.dp(act, 16), StudioComponents.dp(act, 12));
        List<Features.Feature> allPatched = Features.patched();
        for (int s = 0; s < Features.SECTIONS.length; s++) {
            String sec = Features.SECTIONS[s];
            int secTotal = 0, secOn = 0;
            for (Features.Feature f : allPatched) {
                if (sec.equals(f.section)) {
                    secTotal++;
                    if (Features.isEnabled(f.id)) secOn++;
                }
            }
            if (secTotal == 0) continue;
            int[] cols = t.categoryColors(sec);
            catCard.addView(categoryBarRow(act, t, Features.sectionTitle(sec), secOn, secTotal, cols[0], cols[1], s > 0));
        }
        list.addView(catCard, StudioComponents.cardParams(act, t, 2));

        // 4. Expandable Changelog Card
        LinearLayout clBody = new LinearLayout(act);
        clBody.setOrientation(LinearLayout.VERTICAL);
        clBody.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, 10),
            StudioComponents.dp(act, 16), StudioComponents.dp(act, 14));
        String[] entries = {
            ChessI18n.t("• Studio v2 Royal Atelier: 4 chế độ nền (System/Dark/AMOLED/Light), 10 chủ đề màu & Material You, chỉnh bo góc/mật độ/icon/kính mờ, nút gạt hoạt ảnh mượt, lọc Yêu thích/Mới/Gần đây & Bottom Sheet.",
                "• Studio v2 Royal Atelier: System/Dark/AMOLED/Light modes, 10 gradient/pastel/Material You themes, corner/density/icon/glass controls, animated switches, Favorites/New/Recent filters & Bottom Sheets."),
            ChessI18n.t("• Wave 3: Nhận diện 70+ khai cuộc ECO ngoại tuyến + Lichess Masters Explorer, 6 bộ âm thanh quân cờ đổi nóng, biên bản SAN PGN + Thẻ ảnh thế cờ HD, Zen ẩn đồng hồ & danh tính, Nghỉ hạ hỏa Tilt Cooldown.",
                "• Wave 3: 70+ offline ECO opening ID + Lichess Masters Explorer, 6 live-switchable sound packs, real SAN PGN + HD Board Card PNG, Zen Hide Clocks/Identity, and Voluntary Tilt Cooldown."),
            ChessI18n.t("• Wave 2 & F: Hook đọc thế cờ nhẹ độc lập không cần Stockfish, chống SSRF mạng LAN, App Lock chống chụp màn hình FLAG_SECURE & tương thích Android 12–16.",
                "• Wave 2 & F: Lightweight standalone board-position hook, LAN SSRF hardening, FLAG_SECURE Biometric/PIN App Lock, and Android 12–16 compatibility.")
        };
        for (int i = 0; i < entries.length; i++) {
            TextView tv = StudioComponents.text(act, entries[i], 13f, t.textSecondary, false);
            tv.setLineSpacing(StudioComponents.dp(act, 2), 1f);
            if (i > 0) tv.setPadding(0, StudioComponents.dp(act, 8), 0, 0);
            clBody.addView(tv);
        }
        list.addView(StudioComponents.expandableCard(act, t,
            ChessI18n.t("Nhật ký nâng cấp gần đây", "Recent Changelog & Highlights"),
            ChessI18n.t("Studio v2 · Wave 3 · Wave 2 & F", "Studio v2 · Wave 3 · Wave 2 & F"),
            StudioIcons.IC_SPARKLES, 0xFFF59E0B, 0xFFEC4899, true, clBody),
            StudioComponents.cardParams(act, t, 12));

        // 5. Open-Source Attribution & Links
        list.addView(StudioComponents.sectionHeader(act, t,
            ChessI18n.t("Dự án, Mã nguồn mở & Fair-Play", "Project, Attribution & Fair-Play"),
            t.accent, t.accentSecondary, null));
        LinearLayout infoCard = StudioComponents.card(act, t);
        list.addView(infoCard, StudioComponents.cardParams(act, t, 2));

        addLinkRow(act, t, infoCard,
            ChessI18n.t("Kho mã nguồn GitHub (kazexor-patches)", "GitHub Repository (kazexor-patches)"),
            GITHUB_REPO, StudioIcons.IC_GLOBE, 0xFF3B82F6, 0xFF06B6D4, () -> {
                if (LichessSecurity.isSafeExternalBrowserUrl(GITHUB_REPO)) {
                    try {
                        Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO));
                        viewIntent.addCategory(Intent.CATEGORY_BROWSABLE);
                        act.startActivity(viewIntent);
                    } catch (Throwable ignored) {}
                }
            });
        infoCard.addView(StudioComponents.divider(act, t, 64));
        addLinkRow(act, t, infoCard,
            ChessI18n.t("Tùy chỉnh Giao diện Studio", "Customize Studio Appearance"),
            ChessI18n.t("Đổi 10 bộ chủ đề, Light/AMOLED, bo góc & hoạt ảnh", "Switch 10 themes, Light/AMOLED, radius & motion"),
            StudioIcons.IC_PALETTE, 0xFF8B5CF6, 0xFFEC4899, () ->
                act.startActivity(new Intent(act, ChessX0RSettingsActivity.class)
                    .putExtra(ChessX0RSettingsActivity.EXTRA_PAGE, Features.PAGE_STUDIO_THEME)));
        if (Features.logsPatched()) {
            infoCard.addView(StudioComponents.divider(act, t, 64));
            addLinkRow(act, t, infoCard,
                ChessI18n.t("Nhật ký chẩn đoán cục bộ", "Open Diagnostic App Logs"),
                ChessI18n.t("Xem, sao chép & chia sẻ log đã lọc sạch bí mật", "Inspect, copy & share secret-redacted logs"),
                StudioIcons.IC_INFO, 0xFF10B981, 0xFF059669, () ->
                    act.startActivity(new Intent(act, LogsActivity.class)));
        }

        list.addView(StudioComponents.caption(act, t, ChessI18n.t(
            "Ghi công mã nguồn mở (GPL-3.0 & CC0): KazeXor Chess X0R kế thừa và mở rộng từ các dự án cộng đồng hyzor, ImNoammm, PrathxmOp, quwi26, động cơ Stockfish 19 (GPL-3.0) và kho bài tập Lichess (CC0). Cam kết 0% vượt tường phí (Zero Paywall Bypass) & 100% Fair-Play.",
            "Open-source attribution (GPL-3.0 & CC0): Built upon community patch engineering from hyzor, ImNoammm, PrathxmOp, quwi26, Stockfish 19 (GPL-3.0), and Lichess Puzzles (CC0). Zero paywall bypasses and 100% Fair-Play compliant.")));
    }

    private static View statTile(Activity act, StudioThemeEngine.Tokens t, String num, String label, int iconId, int c1, int c2) {
        int readable = t.isLight ? StudioThemeEngine.ensureLightBgContrast(c1) : c1;
        LinearLayout tile = StudioComponents.card(act, t);
        tile.setPadding(StudioComponents.dp(act, 13), StudioComponents.dp(act, 11),
            StudioComponents.dp(act, 13), StudioComponents.dp(act, 11));

        LinearLayout top = new LinearLayout(act);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(StudioComponents.text(act, num, 22f, readable, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout ic = StudioComponents.iconBadge(act, t, StudioIcons.create(iconId, Color.WHITE), c1, c2, 30);
        top.addView(ic);
        tile.addView(top);

        TextView tvLbl = StudioComponents.text(act, label, 12f, t.textSecondary, false);
        tvLbl.setPadding(0, StudioComponents.dp(act, 4), 0, 0);
        tile.addView(tvLbl);
        return tile;
    }

    private static View categoryBarRow(
        Activity act, StudioThemeEngine.Tokens t,
        String label, int on, int total, int c1, int c2, boolean topGap
    ) {
        LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        if (topGap) col.setPadding(0, StudioComponents.dp(act, 10), 0, 0);

        LinearLayout top = new LinearLayout(act);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.addView(StudioComponents.text(act, label, 13f, t.textPrimary, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(StudioComponents.text(act, on + " / " + total, 12.5f, c1, true));
        col.addView(top);

        FrameLayout barTrack = new FrameLayout(act);
        int barH = StudioComponents.dp(act, 7);
        barTrack.setBackground(StudioComponents.roundedRect(
            StudioThemeEngine.withAlpha(c1, t.isLight ? 0x1E : 0x26), barH / 2f, 0, 0));
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barH);
        trLp.topMargin = StudioComponents.dp(act, 5);

        LinearLayout fillWrap = new LinearLayout(act);
        fillWrap.setOrientation(LinearLayout.HORIZONTAL);
        float pct = total > 0 ? Math.max(0f, Math.min(1f, (float) on / total)) : 0f;
        View fill = new View(act);
        fill.setBackground(StudioComponents.gradientRect(c1, c2, barH / 2f, 0, 0));
        fillWrap.addView(fill, new LinearLayout.LayoutParams(0, barH, Math.max(0.001f, pct)));
        if (pct < 1f) {
            fillWrap.addView(new View(act), new LinearLayout.LayoutParams(0, barH, Math.max(0.001f, 1f - pct)));
        }
        barTrack.addView(fillWrap, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barH));
        col.addView(barTrack, trLp);
        return col;
    }

    private static void addLinkRow(
        Activity act, StudioThemeEngine.Tokens t, LinearLayout card,
        String title, String sub, int iconId, int c1, int c2, Runnable onClick
    ) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(StudioComponents.dp(act, 14), StudioComponents.dp(act, t.rowPadV()),
            StudioComponents.dp(act, 14), StudioComponents.dp(act, t.rowPadV()));
        row.setBackground(StudioComponents.rowRipple(t));

        FrameLayout badge = StudioComponents.iconBadge(act, t, StudioIcons.create(iconId, Color.WHITE), c1, c2, 36);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 36), StudioComponents.dp(act, 36));
        bLp.setMarginEnd(StudioComponents.dp(act, 12));
        row.addView(badge, bLp);

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(act, title, 14.5f, t.textPrimary, true));
        TextView tvSub = StudioComponents.text(act, sub, 12f, t.textSecondary, false);
        tvSub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
        texts.addView(tvSub);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(act);
        chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.textMuted));
        row.addView(chev, new LinearLayout.LayoutParams(StudioComponents.dp(act, 18), StudioComponents.dp(act, 18)));
        row.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            onClick.run();
        });
        card.addView(row);
    }

    private static View buildSwitchItem(
        Activity act, StudioThemeEngine.Tokens t,
        String title, String sub, boolean initial, StudioComponents.OnToggle onToggle
    ) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, t.rowPadV()),
            StudioComponents.dp(act, 14), StudioComponents.dp(act, t.rowPadV()));
        row.setBackground(StudioComponents.rowRipple(t));

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(act, title, 14.5f, t.textPrimary, true));
        if (sub != null && !sub.isEmpty()) {
            TextView tvSub = StudioComponents.text(act, sub, 12.5f, t.textSecondary, false);
            tvSub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
            texts.addView(tvSub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioSwitch sw = new StudioComponents.StudioSwitch(act, t, initial, onToggle);
        sw.setContentDescription(title);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.setMarginStart(StudioComponents.dp(act, 12));
        row.addView(sw, sLp);
        row.setOnClickListener(v -> sw.toggle());
        return row;
    }
}
