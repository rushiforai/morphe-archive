package dev.coloros17.gboard.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import dev.coloros17.gboard.extension.runtime.AquaClipboardRuntime;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import dev.coloros17.gboard.extension.drawable.CouiGlassKeyDrawable;
import dev.coloros17.gboard.extension.drawable.CouiVectorIcons;
import dev.coloros17.gboard.extension.motion.OplusHaptics;
import dev.coloros17.gboard.extension.theme.ColorOs17Palette;
import dev.coloros17.gboard.extension.theme.ColorOs17Prefs;
import dev.coloros17.gboard.extension.theme.CouiTypefaceLoader;
import dev.coloros17.gboard.extension.theme.HctColorUtil;

/**
 * Live customization screen for ColorOS 17 Gboard settings, styled with ColorOS 17 grouped cards,
 * floating glass header controls, Monet-tinted switches/sliders, and an inline keyboard test field.
 */
public final class ColorOs17SettingsActivity extends Activity {
    private static final int[] CUSTOM_SWATCHES = {
            0xFFFF2E93, // Rose Pink
            0xFF0080FF, // ColorOS Blue
            0xFF8B5CF6, // Electric Violet
            0xFF00C27A, // Emerald
            0xFFFF9800, // Warm Amber
            0xFFFF453A  // Crimson Coral
    };

    private float density;
    private boolean uiDark;
    private int accentColor;
    private Typeface fontRegular;
    private Typeface fontMedium;
    private Typeface fontSemiBold;

    private LinearLayout rootLayout;
    private LinearLayout contentColumn;
    private ScrollView options;
    private EditText testInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dev.coloros17.gboard.extension.runtime.AquaClipboardRuntime.setAppContext(this);
        density = getResources().getDisplayMetrics().density;
        fontRegular = CouiTypefaceLoader.getKeyTypeface();
        fontMedium = CouiTypefaceLoader.getUiMedium();
        fontSemiBold = CouiTypefaceLoader.getUiSemiBold();
        buildUi();
    }

    private void buildUi() {
        ColorOs17Prefs.Config cfg = ColorOs17Prefs.snapshot(this);
        ColorOs17Palette palette = ColorOs17Palette.resolve(this, cfg);
        uiDark = palette.dark;
        accentColor = palette.enterAccent;

        int pageBg = uiDark ? 0xFF000000 : 0xFFF0F1F2;
        int primaryText = uiDark ? 0xE6FFFFFF : 0xE6000000;

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(pageBg);
        rootLayout.setFitsSystemWindows(false);

        // Status bar spacer + ColorOS 17 top bar (floating circular back glass button + title + Reset pill)
        LinearLayout topBarWrap = new LinearLayout(this);
        topBarWrap.setOrientation(LinearLayout.VERTICAL);
        topBarWrap.setPadding(dp(16), getStatusBarHeight() + dp(10), dp(16), dp(8));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        // Floating circular glass back button
        FrameLayout backBtn = new FrameLayout(this);
        CouiGlassKeyDrawable backGlass = new CouiGlassKeyDrawable(
                null, CouiGlassKeyDrawable.ROLE_CIRCLE_PILL, density, null, null, false);
        backGlass.updateStyle(
                uiDark ? 0xFF202022 : 0xF0FFFFFF,
                uiDark ? 0xFF2D2D31 : 0xFFE6E8EC,
                999f,
                uiDark ? 0.115f : 0.62f,
                uiDark ? 0.055f : 0.11f,
                uiDark,
                uiDark ? 0x30000000 : 0x16000000,
                false,
                cfg.version);
        backBtn.setBackground(backGlass);
        ImageView backIcon = new ImageView(this);
        backIcon.setImageDrawable(CouiVectorIcons.create(CouiVectorIcons.ICON_BACK_ARROW, density, primaryText, 25.5f));
        backIcon.setScaleType(ImageView.ScaleType.CENTER);
        backBtn.addView(backIcon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backBtn.setOnClickListener(v -> finish());
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView title = new TextView(this);
        title.setText("Aqua Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTextColor(primaryText);
        title.setTypeface(fontMedium);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginStart(dp(14));
        topBar.addView(title, titleLp);

        TextView resetBtn = new TextView(this);
        resetBtn.setText("Đặt lại");
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        resetBtn.setTypeface(fontMedium);
        resetBtn.setTextColor(primaryText);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setMinWidth(dp(82));
        resetBtn.setPadding(dp(20), 0, dp(20), 0);
        // Full-capsule glass pill matching the 42dp back button height
        CouiGlassKeyDrawable resetGlass = new CouiGlassKeyDrawable(
                null, CouiGlassKeyDrawable.ROLE_CHIP, density, null, null, false);
        resetGlass.updateStyle(
                uiDark ? 0xFF202022 : 0xF0FFFFFF,
                uiDark ? 0xFF2D2D31 : 0xFFE6E8EC,
                dp(21),
                uiDark ? 0.115f : 0.58f,
                uiDark ? 0.055f : 0.10f,
                uiDark,
                uiDark ? 0x26000000 : 0x12000000,
                false,
                cfg.version);
        resetBtn.setBackground(resetGlass);
        resetBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Đặt lại Aqua Settings?")
                .setMessage("Các tùy chỉnh bàn phím sẽ trở về mặc định. Bảng nhớ tạm, nhãn dán và bản sao lưu vẫn được giữ.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đặt lại", (dialog, which) -> {
                    ColorOs17Prefs.resetDefaults(this);
                    Toast.makeText(this, "Đã khôi phục cài đặt mặc định", Toast.LENGTH_SHORT).show();
                    rebuildUi();
                })
                .show());
        topBar.addView(resetBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));
        topBarWrap.addView(topBar);
        rootLayout.addView(topBarWrap);

        // Pinned live keyboard test field so it stays visible while scrolling options below
        testInput = new EditText(this);
        testInput.setHint("Chạm để thử bàn phím…");
        testInput.setHintTextColor(uiDark ? 0x66FFFFFF : 0x66000000);
        testInput.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        testInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        testInput.setTypeface(fontRegular);
        testInput.setSingleLine(true);
        testInput.setInputType(InputType.TYPE_CLASS_TEXT);
        testInput.setPadding(dp(20), dp(13), dp(20), dp(13));
        testInput.setBackground(makeSquircle(uiDark ? 0xFF1A1A1A : 0xFFFFFFFF, dp(26)));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.leftMargin = dp(16);
        inputLp.rightMargin = dp(16);
        inputLp.topMargin = dp(4);
        inputLp.bottomMargin = dp(8);
        rootLayout.addView(testInput, inputLp);

        // Scrollable Settings list
        ScrollView scroll = new ScrollView(this);
        options = scroll;
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        contentColumn.setPadding(dp(16), dp(6), dp(16), dp(42));
        scroll.addView(contentColumn, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        rootLayout.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        populateSections(cfg);

        setContentView(rootLayout);
        configureSystemBars(pageBg, !uiDark);
    }

    private void rebuildUi() {
        int offset = options.getScrollY();
        CharSequence sample = testInput.getText().toString();
        int start = testInput.getSelectionStart();
        int end = testInput.getSelectionEnd();
        boolean editing = testInput.hasFocus();
        buildUi();
        testInput.setText(sample);
        if (start >= 0 && end >= 0) testInput.setSelection(start, end);
        if (editing) testInput.requestFocus();
        // Wait until the new content has a measured height so ScrollView can clamp the offset.
        options.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (bottom <= top) return;
                view.removeOnLayoutChangeListener(this);
                view.scrollTo(0, offset);
            }
        });
    }

    private void populateSections(ColorOs17Prefs.Config cfg) {
        contentColumn.removeAllViews();

        // 1. Appearance & Mode
        addSectionHeader("Giao diện");
        LinearLayout appCard = addGroupCard();
        addSwitchRow(appCard, "Bật giao diện kính mờ",
                "Nền kính mờ, viền sáng và hiệu ứng chuyển động 120 fps",
                cfg.enabled, v -> saveBool(ColorOs17Prefs.KEY_ENABLED, v, true));
        addDivider(appCard);
        addSegmentRow(appCard, "Mức hiệu ứng",
                new String[]{"Đầy đủ", "Cân bằng", "Nền đặc"},
                cfg.visualTier, idx -> saveInt(ColorOs17Prefs.KEY_VISUAL_TIER, idx, true));
        addDivider(appCard);
        addSegmentRow(appCard, "Chế độ màu",
                new String[]{"Tự động", "Tối", "Sáng"},
                cfg.themeMode, idx -> saveInt(ColorOs17Prefs.KEY_THEME_MODE, idx, true));

        // 2. ColorOS 17 Style & Layout
        addSectionHeader("Kiểu chữ và bố cục");
        LinearLayout styleCard = addGroupCard();
        addSwitchRow(styleCard, "Phông chữ OPPO Sans / One Sans",
                "Dùng phông chữ hệ thống ColorOS cho các phím",
                cfg.oppoFontEnabled, v -> saveBool(ColorOs17Prefs.KEY_OPPO_FONT, v, false));
        addDivider(styleCard);
        addSliderRow(styleCard, "Cỡ chữ trên phím", 80, 130, cfg.keyFontScalePct, "%",
                val -> saveInt(ColorOs17Prefs.KEY_FONT_SCALE_PCT, val, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Biểu tượng ColorOS 17",
                "Áp dụng cho hộp công cụ, micrô, Shift, tìm kiếm và Enter",
                cfg.oppoIconsEnabled, v -> saveBool(ColorOs17Prefs.KEY_OPPO_ICONS, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Biểu tượng công cụ viết chuyển màu",
                "Hiện bút chì và ngôi sao nhiều màu trên thanh công cụ và trong menu",
                cfg.writingToolsGradientEnabled, v -> saveBool(ColorOs17Prefs.KEY_WRITING_TOOLS_GRADIENT, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Biểu tượng sóng âm trên phím cách",
                "Hiện biểu tượng sóng âm 7 vạch của ColorOS",
                cfg.spacebarWaveformEnabled, v -> saveBool(ColorOs17Prefs.KEY_SPACEBAR_WAVEFORM, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Ẩn số nhỏ trên hàng phím trên cùng",
                "Vẫn có thể nhấn giữ để nhập số",
                cfg.hideSubLabels, v -> saveBool(ColorOs17Prefs.KEY_HIDE_SUB_LABELS, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Căn phải công cụ đã ghim",
                "Giữ hộp công cụ bên trái và xếp các công cụ đã ghim cạnh micrô",
                cfg.rightAlignToolbar, v -> saveBool(ColorOs17Prefs.KEY_RIGHT_ALIGN_TOOLBAR, v, false));
        addDivider(styleCard);
        addSliderRow(styleCard, "Lề hai bên", 0, 24, cfg.sidePaddingDp, "dp",
                val -> saveInt(ColorOs17Prefs.KEY_SIDE_PADDING_DP, val, false));

        // 3. Frosted Glass & Blur
        addSectionHeader("Kính mờ và độ nhòe");
        LinearLayout glassCard = addGroupCard();
        addSliderRow(glassCard, "Bán kính làm mờ nền", 0, 96, cfg.blurRadiusPx, "px",
                val -> saveInt(ColorOs17Prefs.KEY_BLUR_RADIUS, val, false));
        addDivider(glassCard);
        int panelOpDisplay = cfg.panelOpacity < 0 ? 85 : cfg.panelOpacity;
        addSliderRow(glassCard, "Độ đục của nền bàn phím", 15, 95, panelOpDisplay, "%",
                val -> saveInt(ColorOs17Prefs.KEY_PANEL_OPACITY, val, false));
        addDivider(glassCard);
        int keyOpDisplay = cfg.keyOpacity < 0 ? (uiDark ? 11 : 95) : cfg.keyOpacity;
        addSliderRow(glassCard, "Độ đục của mặt phím", 8, 95, keyOpDisplay, "%",
                val -> saveInt(ColorOs17Prefs.KEY_KEY_OPACITY, val, false));
        addDivider(glassCard);
        addSliderRow(glassCard, "Độ bo góc phím", 6, 16, cfg.keyCornerDp, "dp",
                val -> saveInt(ColorOs17Prefs.KEY_KEY_CORNER_DP, val, false));
        addDivider(glassCard);
        addSliderRow(glassCard, "Độ bo góc trên bàn phím", 0, 34, cfg.panelCornerDp, "dp",
                val -> saveInt(ColorOs17Prefs.KEY_PANEL_CORNER_DP, val, false));
        addDivider(glassCard);
        addSwitchRow(glassCard, "Thanh điều hướng liền mạch",
                "Mở rộng hiệu ứng kính mờ xuống dưới thanh cử chỉ",
                cfg.seamlessNavBar, v -> saveBool(ColorOs17Prefs.KEY_SEAMLESS_NAV, v, false));

        // 4. Luminous Contour Glow
        addSectionHeader("Hiệu ứng viền sáng");
        LinearLayout contourCard = addGroupCard();
        addSwitchRow(contourCard, "Viền sáng",
                "Tạo ánh sáng phản chiếu ở cạnh và bên trong mặt kính",
                cfg.contourEnabled, v -> saveBool(ColorOs17Prefs.KEY_CONTOUR_ENABLED, v, false));
        addDivider(contourCard);
        addSliderRow(contourCard, "Cường độ viền sáng", 0, 100, cfg.contourIntensity, "%",
                val -> saveInt(ColorOs17Prefs.KEY_CONTOUR_INTENSITY, val, false));
        addDivider(contourCard);
        addSwitchRow(contourCard, "Viền trên bàn phím",
                "Làm sáng đường cong ở mép trên bàn phím",
                cfg.panelTopGlowEnabled, v -> saveBool(ColorOs17Prefs.KEY_PANEL_TOP_GLOW, v, false));
        addDivider(contourCard);
        addSwitchRow(contourCard, "Viền phím và thanh công cụ",
                "Tạo viền sáng quanh các phím và nút tròn",
                cfg.keyContourEnabled, v -> saveBool(ColorOs17Prefs.KEY_KEY_CONTOUR, v, false));

        // 5. Enter / Search Button
        addSectionHeader("Phím Enter và tìm kiếm");
        LinearLayout enterCard = addGroupCard();
        boolean colorfulEnter = cfg.enterAccentMode != ColorOs17Prefs.ACCENT_MATCH_KEYS;
        addSwitchRow(enterCard, "Tô màu phím Enter và tìm kiếm",
                "Tắt để dùng hiệu ứng kính như các phím khác",
                colorfulEnter, v -> saveInt(ColorOs17Prefs.KEY_ENTER_ACCENT_MODE,
                        v ? ColorOs17Prefs.ACCENT_MONET : ColorOs17Prefs.ACCENT_MATCH_KEYS, true));
        addDivider(enterCard);
        addSegmentRow(enterCard, "Màu nhấn",
                new String[]{"Monet", "Chuẩn", "Lam", "Hồng", "Tự chọn"},
                mapAccentToSegment(cfg.enterAccentMode),
                idx -> {
                    int mode = mapSegmentToAccent(idx);
                    saveInt(ColorOs17Prefs.KEY_ENTER_ACCENT_MODE, mode, true);
                });
        addDivider(enterCard);
        addSwatchRow(enterCard, cfg.enterCustomColor);
        addDivider(enterCard);
        addSwitchRow(enterCard, "Tăng độ rực màu",
                "Làm đậm màu Monet lấy từ hình nền",
                cfg.enterMonetBoost, v -> saveBool(ColorOs17Prefs.KEY_ENTER_MONET_BOOST, v, true));

        // 6. Motion, Popups & Haptics
        addSectionHeader("Chuyển động, xem trước và rung");
        LinearLayout motionCard = addGroupCard();
        addSegmentRow(motionCard, "Xem trước khi nhấn phím",
                new String[]{"Đơn sắc", "Gboard gốc"},
                cfg.popupMode == ColorOs17Prefs.POPUP_STOCK ? 1 : 0,
                idx -> saveInt(ColorOs17Prefs.KEY_POPUP_MODE,
                        idx == 1 ? ColorOs17Prefs.POPUP_STOCK : ColorOs17Prefs.POPUP_GLASS, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Làm sáng phím lân cận",
                "Các phím xung quanh sáng lên về phía phím đang nhấn",
                cfg.neighborGlowEnabled, v -> saveBool(ColorOs17Prefs.KEY_NEIGHBOR_GLOW, v, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Hiệu ứng đàn hồi 120 fps",
                "Phím co nhẹ rồi bật lại khi chạm",
                cfg.springPressEnabled, v -> saveBool(ColorOs17Prefs.KEY_SPRING_PRESS, v, false));
        addDivider(motionCard);
        addSegmentRow(motionCard, "Độ nảy",
                new String[]{"Nhẹ", "Chuẩn", "Mạnh"},
                cfg.springStrength, idx -> saveInt(ColorOs17Prefs.KEY_SPRING_STRENGTH, idx, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Ánh sáng dưới đầu ngón tay",
                "Tỏa sáng quanh điểm chạm khi nhấn phím",
                cfg.spotlightEnabled, v -> saveBool(ColorOs17Prefs.KEY_SPOTLIGHT, v, false));
        addDivider(motionCard);
        boolean oplusSupported = OplusHaptics.isSupported(this);
        addSwitchRow(motionCard, "Rung OPPO O-Haptics (490)",
                oplusSupported
                        ? "Phản hồi rung ngắn và rõ khi gõ"
                        : "Không phát hiện mô-tơ rung tuyến tính OPlus",
                cfg.oplusHapticsEnabled, v -> saveBool(ColorOs17Prefs.KEY_OPLUS_HAPTICS, v, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Giảm chuyển động khi tiết kiệm pin",
                "Tự giảm hiệu ứng để tiết kiệm điện",
                cfg.respectPowerMode, v -> saveBool(ColorOs17Prefs.KEY_RESPECT_POWER_MODE, v, false));

        // 7. Aqua Features (Clipboard, Theme & Compatibility)
        addSectionHeader("Tính năng Aqua");
        LinearLayout aquaCard = addGroupCard();
        boolean retention = AquaClipboardRuntime.hasRetention();
        boolean preview = AquaClipboardRuntime.hasPreview();
        if (AquaClipboardRuntime.hasLength()) {
            addSwitchRow(aquaCard, "Tùy chỉnh giới hạn ký tự",
                    "Áp dụng cho từng mục văn bản. Cần bản vá Clipboard Custom Character Limit.",
                    cfg.clipboardLimitEnabled, v -> saveBool(ColorOs17Prefs.KEY_CLIPBOARD_LIMIT_ENABLED, v, true));
            if (cfg.clipboardLimitEnabled) {
                addDivider(aquaCard);
                int limitSeg = cfg.clipboardCharLimit <= 5000 ? 0
                        : (cfg.clipboardCharLimit <= 20000 ? 1
                        : (cfg.clipboardCharLimit <= 50000 ? 2 : 3));
                addSegmentRow(aquaCard, "Số ký tự tối đa mỗi mục",
                        new String[]{"5K", "20K", "50K", "100K"},
                        limitSeg, idx -> {
                            int[] values = {5000, 20000, 50000, 100000};
                            saveInt(ColorOs17Prefs.KEY_CLIPBOARD_CHAR_LIMIT, values[idx], false);
                        });
            }
            addDivider(aquaCard);
        }
        if (retention || preview) {
            addSwitchRow(aquaCard, "Bảng nhớ tạm nâng cao (thử nghiệm)",
                    AquaClipboardRuntime.hasHistory() ? "Lưu tối đa 500 mục. Mục cũ bị ẩn có thể hiện lại. Tắt để dùng cách dọn dẹp của Gboard."
                            : retention ? "Lưu lâu có thể giữ lại văn bản nhạy cảm. Vẫn áp dụng giới hạn số mục."
                            : "Chỉ tùy chỉnh được số dòng xem trước.",
                    cfg.clipboardEnhanceEnabled, v -> saveBool(ColorOs17Prefs.KEY_CLIPBOARD_ENHANCE_ENABLED, v, true));
        }
        if (cfg.clipboardEnhanceEnabled && preview) {
            addDivider(aquaCard);
            int lineSeg = cfg.clipboardPreviewLines <= 5 ? 0
                    : (cfg.clipboardPreviewLines <= 8 ? 1 : 2);
            addSegmentRow(aquaCard, "Số dòng xem trước mỗi mục",
                    new String[]{"5", "8", "12"},
                    lineSeg, idx -> {
                        int[] values = {5, 8, 12};
                        saveInt(ColorOs17Prefs.KEY_CLIPBOARD_PREVIEW_LINES, values[idx], false);
                    });
        }
        if (cfg.clipboardEnhanceEnabled && retention) {
            addDivider(aquaCard);
            int retSeg;
            if (cfg.clipboardRetentionHours == 0) {
                retSeg = 5;
            } else if (cfg.clipboardRetentionHours <= 24) {
                retSeg = 0;
            } else if (cfg.clipboardRetentionHours <= 168) {
                retSeg = 1;
            } else if (cfg.clipboardRetentionHours <= 720) {
                retSeg = 2;
            } else if (cfg.clipboardRetentionHours <= 2160) {
                retSeg = 3;
            } else {
                retSeg = 4;
            }
            addSegmentRow(aquaCard, "Thời gian lưu (∞ là không hết hạn)",
                    new String[]{"24 giờ", "7 ngày", "30 ngày", "90 ngày", "1 năm", "∞"},
                    retSeg, idx -> {
                        int[] values = {24, 168, 720, 2160, 8760, 0};
                        saveInt(ColorOs17Prefs.KEY_CLIPBOARD_RETENTION_HOURS, values[idx], false);
                    });
        }
        if (AquaClipboardRuntime.hasHistory()) {
            addDivider(aquaCard);

            LinearLayout actions = new LinearLayout(this);
            actions.setPadding(dp(12), dp(10), dp(12), dp(10));
            for (boolean save : new boolean[]{true, false}) {
                TextView button = new TextView(this);
                button.setText(save ? "Sao lưu văn bản" : "Khôi phục");

                button.setGravity(Gravity.CENTER);
                button.setPadding(dp(4), dp(12), dp(4), dp(12));
                styleSegmentButton(button, true);
                button.setOnClickListener(v -> ClipboardBackup.pick(this, save));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
                lp.setMargins(dp(4), 0, dp(4), 0);
                actions.addView(button, lp);
            }
            aquaCard.addView(actions);
            if (AquaClipboardRuntime.hasAutoBackup()) {
                TextView auto = new TextView(this);
                auto.setText("Tự động sao lưu");
                auto.setGravity(Gravity.CENTER);
                auto.setPadding(dp(12), dp(14), dp(12), dp(14));
                styleSegmentButton(auto, true);
                auto.setOnClickListener(v -> BackupUi.show(this));
                aquaCard.addView(auto);
            }
        }
        if (!retention || !preview || !AquaClipboardRuntime.hasLength()) {
            TextView note = new TextView(this);
            note.setText(!AquaClipboardRuntime.isInstalled()
                    ? "Bật Clipboard Custom Character Limit trong Morphe rồi vá lại Gboard."
                    : "Phiên bản Gboard này chưa hỗ trợ các mục sau."
                    + (!retention ? " Thời gian lưu." : "")
                    + (!preview ? " Số dòng xem trước." : "")
                    + (!AquaClipboardRuntime.hasLength() ? " Giới hạn ký tự." : "")
                    + " Hãy ghim các mục quan trọng trong Gboard.");
            note.setTextColor(uiDark ? 0xCCFFFFFF : 0xCC000000);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            note.setPadding(dp(20), dp(16), dp(20), dp(16));
            aquaCard.addView(note);
        }
        addDivider(aquaCard);
        addSwitchRow(aquaCard, "Chủ đề tùy chỉnh (thử nghiệm)",
                "Lưu lựa chọn chủ đề. Tính năng nhập ZIP yêu cầu Gboard 18.8.3.",
                cfg.customThemeEnabled, v -> saveBool(ColorOs17Prefs.KEY_CUSTOM_THEME_ENABLED, v, false));
    }

    private int mapAccentToSegment(int mode) {
        switch (mode) {
            case ColorOs17Prefs.ACCENT_MATCH_KEYS: return 1;
            case ColorOs17Prefs.ACCENT_COUI_BLUE: return 2;
            case ColorOs17Prefs.ACCENT_ROSE_PINK: return 3;
            case ColorOs17Prefs.ACCENT_EMERALD:
            case ColorOs17Prefs.ACCENT_AMBER:
            case ColorOs17Prefs.ACCENT_CUSTOM: return 4;
            case ColorOs17Prefs.ACCENT_MONET:
            default: return 0;
        }
    }

    private int mapSegmentToAccent(int seg) {
        switch (seg) {
            case 1: return ColorOs17Prefs.ACCENT_MATCH_KEYS;
            case 2: return ColorOs17Prefs.ACCENT_COUI_BLUE;
            case 3: return ColorOs17Prefs.ACCENT_ROSE_PINK;
            case 4: return ColorOs17Prefs.ACCENT_CUSTOM;
            case 0:
            default: return ColorOs17Prefs.ACCENT_MONET;
        }
    }

    private void addSectionHeader(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(fontMedium);
        tv.setTextColor(uiDark ? 0x8AFFFFFF : 0x8A000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(18);
        lp.bottomMargin = dp(8);
        lp.setMarginStart(dp(16));
        contentColumn.addView(tv, lp);
    }

    private LinearLayout addGroupCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        // Borderless rounded group card
        card.setBackground(makeSquircle(uiDark ? 0xFF1A1A1A : 0xFFFFFFFF, dp(26)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        contentColumn.addView(card, lp);
        return card;
    }

    private void addDivider(LinearLayout card) {
        View div = new View(this);
        div.setBackgroundColor(uiDark ? 0x1AFFFFFF : 0x12000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.6f)));
        lp.setMarginStart(dp(20));
        lp.setMarginEnd(dp(20));
        card.addView(div, lp);
    }

    private void addSwitchRow(LinearLayout card, String title, String subtitle, boolean checked, BoolCallback onChange) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(16), dp(20), dp(16));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        texts.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(this);
            s.setText(subtitle);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            s.setTypeface(fontRegular);
            s.setTextColor(uiDark ? 0x80FFFFFF : 0x80000000);
            s.setPadding(0, dp(3), 0, 0);
            texts.addView(s);
        }

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginEnd(dp(16));
        row.addView(texts, textLp);

        CouiSwitchView sw = new CouiSwitchView(this, checked, accentColor, uiDark);
        row.addView(sw, new LinearLayout.LayoutParams(dp(48), dp(28)));

        View.OnClickListener toggle = v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            onChange.onValue(next);
        };
        row.setOnClickListener(toggle);
        sw.setOnClickListener(toggle);

        card.addView(row);
    }

    private void addSegmentRow(
            LinearLayout card,
            String title,
            String[] labels,
            int selectedIndex,
            IntCallback onChange) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(15), dp(20), dp(16));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        wrap.addView(t);

        LinearLayout segBar = new LinearLayout(this);
        segBar.setOrientation(LinearLayout.HORIZONTAL);
        segBar.setBackground(makeSquircle(uiDark ? 0xFF28282C : 0xFFECEEF1, dp(26)));
        segBar.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = dp(11);

        final TextView[] buttons = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView btn = new TextView(this);
            btn.setText(labels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, labels.length > 4 ? 11.8f : 13f);
            btn.setPadding(dp(labels.length > 4 ? 3 : 6), dp(9), dp(labels.length > 4 ? 3 : 6), dp(9));
            styleSegmentButton(btn, i == selectedIndex);
            btn.setOnClickListener(v -> {
                for (int j = 0; j < buttons.length; j++) {
                    styleSegmentButton(buttons[j], j == idx);
                }
                onChange.onValue(idx);
            });
            buttons[i] = btn;
            segBar.addView(btn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        wrap.addView(segBar, barLp);
        card.addView(wrap);
    }

    private void styleSegmentButton(TextView btn, boolean active) {
        if (active) {
            btn.setBackground(makeSquircle(accentColor, dp(22)));
            btn.setTextColor(HctColorUtil.contrastForeground(accentColor));
            btn.setTypeface(fontSemiBold);
        } else {
            btn.setBackground(null);
            btn.setTextColor(uiDark ? 0xA8FFFFFF : 0xA8000000);
            btn.setTypeface(fontRegular);
        }
    }

    private void addSliderRow(
            LinearLayout card,
            String title,
            int min,
            int max,
            int current,
            String unit,
            IntCallback onChange) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(15), dp(20), dp(13));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        header.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueLabel = new TextView(this);
        valueLabel.setText(current + unit);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valueLabel.setTypeface(fontMedium);
        valueLabel.setTextColor(uiDark ? 0x99FFFFFF : 0x99000000);
        header.addView(valueLabel);
        wrap.addView(header);

        SeekBar sb = new SeekBar(this);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.setSplitTrack(false);
        sb.setPadding(dp(11), dp(4), dp(11), dp(4));

        // Rounded 6dp capsule track and 22dp circular thumb
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(dp(6));
        trackBg.setColor(uiDark ? 0x2EFFFFFF : 0x1F000000);
        trackBg.setSize(-1, dp(6));

        GradientDrawable trackFill = new GradientDrawable();
        trackFill.setShape(GradientDrawable.RECTANGLE);
        trackFill.setCornerRadius(dp(6));
        trackFill.setColor(accentColor);
        trackFill.setSize(-1, dp(6));

        ClipDrawable progressClip = new ClipDrawable(trackFill, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new android.graphics.drawable.Drawable[]{trackBg, progressClip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        layers.setLayerGravity(0, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerGravity(1, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerHeight(0, dp(6));
        layers.setLayerHeight(1, dp(6));
        sb.setProgressDrawable(layers);

        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(0xFFFFFFFF);
        thumb.setStroke(dp(1.5f), uiDark ? 0x26000000 : 0x1A000000);
        thumb.setSize(dp(22), dp(22));
        sb.setThumb(thumb);
        sb.setThumbOffset(dp(11));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                valueLabel.setText(val + unit);
                if (fromUser) {
                    onChange.onValue(val);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.topMargin = dp(8);
        wrap.addView(sb, sbLp);

        card.addView(wrap);
    }

    private void addSwatchRow(LinearLayout card, int selectedColor) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(14), dp(20), dp(16));

        TextView label = new TextView(this);
        label.setText("Bảng màu tùy chỉnh");
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        label.setTypeface(fontRegular);
        label.setTextColor(uiDark ? 0xA8FFFFFF : 0xA8000000);
        wrap.addView(label);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(12);

        for (int color : CUSTOM_SWATCHES) {
            View dot = new View(this);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            if ((color & 0xFFFFFF) == (selectedColor & 0xFFFFFF)) {
                gd.setStroke(dp(2.5f), uiDark ? 0xFFFFFFFF : 0xFF111111);
            }
            dot.setBackground(gd);
            dot.setOnClickListener(v -> {
                SharedPreferences sp = ColorOs17Prefs.prefs(this);
                if (sp != null) {
                    sp.edit()
                            .putInt(ColorOs17Prefs.KEY_ENTER_CUSTOM_COLOR, color)
                            .putInt(ColorOs17Prefs.KEY_ENTER_ACCENT_MODE, ColorOs17Prefs.ACCENT_CUSTOM)
                            .apply();
                    ColorOs17Prefs.notifyChanged();
                    rebuildUi();
                }
            });
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(34), dp(34));
            dlp.setMarginEnd(dp(12));
            row.addView(dot, dlp);
        }

        wrap.addView(row, rowLp);
        card.addView(wrap);
    }

    private void saveBool(String key, boolean value, boolean rebuild) {
        SharedPreferences sp = ColorOs17Prefs.prefs(this);
        if (sp == null) return;
        sp.edit().putBoolean(key, value).apply();
        ColorOs17Prefs.notifyChanged();
        if (rebuild) {
            rebuildUi();
        }
    }

    private void saveInt(String key, int value, boolean rebuild) {
        SharedPreferences sp = ColorOs17Prefs.prefs(this);
        if (sp == null) return;
        sp.edit().putInt(key, value).apply();
        ColorOs17Prefs.notifyChanged();
        if (rebuild) {
            rebuildUi();
        }
    }

    private GradientDrawable makeSquircle(int fillColor, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    private int getStatusBarHeight() {
        int resId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? getResources().getDimensionPixelSize(resId) : dp(34);
    }

    private void configureSystemBars(int bgColor, boolean lightIcons) {
        try {
            Window window = getWindow();
            if (window == null) return;
            window.setStatusBarColor(bgColor);
            window.setNavigationBarColor(bgColor);
            View decor = window.peekDecorView();
            if (decor == null) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController ctrl = decor.getWindowInsetsController();
                if (ctrl != null) {
                    int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(lightIcons ? flags : 0, flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Pill switch control (48x28dp capsule track with animated 22dp circular thumb).
     */
    private static final class CouiSwitchView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final int onTrackColor;
        private final int offTrackColor;

        private boolean checked;
        private float progress;

        CouiSwitchView(Activity ctx, boolean initialChecked, int accentColor, boolean dark) {
            super(ctx);
            this.checked = initialChecked;
            this.progress = initialChecked ? 1f : 0f;
            this.onTrackColor = accentColor;
            this.offTrackColor = dark ? 0x3DFFFFFF : 0x26000000;
            thumbPaint.setColor(0xFFFFFFFF);
            thumbPaint.setShadowLayer(4f, 0f, 1.5f, 0x28000000);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean value, boolean animate) {
            this.checked = value;
            float target = value ? 1f : 0f;
            if (!animate) {
                this.progress = target;
                invalidate();
                return;
            }
            android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(progress, target);
            anim.setDuration(180L);
            anim.setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
            anim.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float r = h * 0.5f;
            trackRect.set(0f, 0f, w, h);
            trackPaint.setColor(blendArgb(offTrackColor, onTrackColor, progress));
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            float pad = h * 0.12f;
            float thumbR = (h - pad * 2f) * 0.5f;
            float minCx = pad + thumbR;
            float maxCx = w - pad - thumbR;
            float cx = minCx + (maxCx - minCx) * progress;
            canvas.drawCircle(cx, h * 0.5f, thumbR, thumbPaint);
        }

        private static int blendArgb(int c0, int c1, float t) {
            int a = Math.round(Color.alpha(c0) + (Color.alpha(c1) - Color.alpha(c0)) * t);
            int r = Math.round(Color.red(c0) + (Color.red(c1) - Color.red(c0)) * t);
            int g = Math.round(Color.green(c0) + (Color.green(c1) - Color.green(c0)) * t);
            int b = Math.round(Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * t);
            return Color.argb(a, r, g, b);
        }
    }

    private interface BoolCallback {
        void onValue(boolean value);
    }

    private interface IntCallback {
        void onValue(int value);
    }

    @Override protected void onActivityResult(int request, int result, android.content.Intent data) {
        super.onActivityResult(request, result, data);
        BackupUi.result(this, request, result, data);
        ClipboardBackup.result(this, request, result, data);
    }
}
