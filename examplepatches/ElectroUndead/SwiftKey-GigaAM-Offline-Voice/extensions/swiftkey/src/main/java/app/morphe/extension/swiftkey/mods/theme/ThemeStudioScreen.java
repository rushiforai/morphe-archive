package app.morphe.extension.swiftkey.mods.theme;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiStyle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Built-in Theme Studio ("Студия тем") hosted inside {@code NoInstaller} alongside
 * {@code ModsSettingsScreen}. Lets users customize {@code style.json} on the fly
 * (font size & weight, key spacing, palette colors, secondary character alignment/visibility)
 * and import/export {@code style.json} / {@code .zip} themes with a live preview.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class ThemeStudioScreen {
    private static final String HOST_ACTIVITY = "com.touchtype.installer.none.NoInstaller";
    public static final String EXTRA_THEME_STUDIO = "app.morphe.swiftkey.THEME_STUDIO";

    private static final int REQUEST_IMPORT_THEME = 0x5453;
    private static final int REQUEST_EXPORT_THEME = 0x5454;
    private static final int REQUEST_PICK_LANG_ICON = 0x5455;

    private static final int TAB_FONT = 0;
    private static final int TAB_SPACING = 1;
    private static final int TAB_COLORS = 2;
    private static final int TAB_SECONDARY = 3;
    private static final int TAB_FILES = 4;

    private static final int[] COLOR_PRESETS = new int[]{
            0xFF000000, 0xFF121212, 0xFF1E1E24, 0xFF2B2D35,
            0xFF3E424D, 0xFF9AA0AC, 0xFFFFFFFF, 0xFFF2F3F5,
            0xFF1A73E8, 0xFF00BFA5, 0xFFFF6D00, 0xFFE91E63
    };

    private static WeakReference<ThemeStudioScreen> activeScreen = new WeakReference<>(null);

    private final Activity activity;
    private ThemeStudioEngine.ThemeConfig config;
    private int currentTab = TAB_FONT;
    private boolean darkPreview = true;
    private boolean simulatePressed = false;
    private boolean dirty = false;
    private String pendingIconRuleLabel = "En / Ru";

    private LinearLayout previewHost;
    private EditText testInput;
    private LinearLayout tabsRow;
    private LinearLayout controlsHost;
    private TextView activeThemeTv;
    private TextView statusBadge;
    private Switch enabledSwitch;
    private Button saveBtn;

    private ThemeStudioScreen(Activity activity) {
        this.activity = activity;
    }

    public static Intent intent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_THEME_STUDIO, true);
    }

    public static boolean isThemeStudioIntent(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_THEME_STUDIO, false);
    }

    public static void beforeCreate(Activity activity) {
        if (!isThemeStudioIntent(activity)) return;
        activity.setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    public static boolean onCreate(Activity activity) {
        if (!isThemeStudioIntent(activity)) return false;
        ThemeStudioScreen screen = new ThemeStudioScreen(activity);
        activeScreen = new WeakReference<>(screen);
        screen.build();
        return true;
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (!isThemeStudioIntent(activity)) return;
        ThemeStudioScreen screen = activeScreen.get();
        if (screen != null && screen.activity == activity) {
            screen.handleActivityResult(requestCode, resultCode, data);
        }
    }

    private void build() {
        activity.setTitle(I18n.tr("Студия тем", "Theme Studio", "Estudio de temas"));
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        config = ThemeStudioRuntime.loadConfig(activity);

        int nightMask = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        darkPreview = (nightMask == Configuration.UI_MODE_NIGHT_YES);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        // Top toolbar
        Toolbar toolbar = new Toolbar(activity);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Status + master toggle strip
        LinearLayout topStrip = new LinearLayout(activity);
        topStrip.setOrientation(LinearLayout.HORIZONTAL);
        topStrip.setGravity(Gravity.CENTER_VERTICAL);
        topStrip.setPadding(dp(12), dp(6), dp(12), dp(6));

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        activeThemeTv = label(currentThemeLabel(), 13, android.R.attr.textColorPrimary);
        activeThemeTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(activeThemeTv);
        statusBadge = label("", 11, android.R.attr.textColorSecondary);
        titleCol.addView(statusBadge);
        topStrip.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chooseThemeBtn = new TextView(activity);
        chooseThemeBtn.setText(I18n.tr("Выбрать", "Choose", "Elegir"));
        chooseThemeBtn.setSingleLine(true);
        chooseThemeBtn.setGravity(Gravity.CENTER);
        chooseThemeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chooseThemeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        chooseThemeBtn.setTextColor(themeColor(android.R.attr.textColorPrimary));
        chooseThemeBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        chooseThemeBtn.setBackground(roundRect(
                isSystemDark() ? 0xFF262832 : 0xFFEAECEF,
                dp(10), dp(1), isSystemDark() ? 0xFF3A3D4A : 0xFFD0D7DE));
        chooseThemeBtn.setOnClickListener(v -> showThemePickerDialog());
        LinearLayout.LayoutParams cbp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbp.setMargins(dp(6), 0, dp(8), 0);
        topStrip.addView(chooseThemeBtn, cbp);

        enabledSwitch = new Switch(activity);
        enabledSwitch.setChecked(config.enabled);
        enabledSwitch.setOnCheckedChangeListener((btn, checked) -> {
            config.enabled = checked;
            markDirty();
            renderPreview();
        });
        topStrip.addView(enabledSwitch);
        root.addView(topStrip);

        // Pinned live keyboard preview
        previewHost = new LinearLayout(activity);
        previewHost.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.setMargins(dp(10), dp(2), dp(10), dp(6));
        root.addView(previewHost, previewLp);

        // Live test input bar to pop up the real SwiftKey keyboard right inside Theme Studio
        LinearLayout testRow = new LinearLayout(activity);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        testRow.setGravity(Gravity.CENTER_VERTICAL);
        testRow.setPadding(dp(10), dp(4), dp(6), dp(4));
        testRow.setBackground(roundRect(
                isSystemDark() ? 0xFF1C1D22 : 0xFFFFFFFF,
                dp(12), dp(1), isSystemDark() ? 0xFF2B2D36 : 0xFFDCE1E8));
        testInput = new EditText(activity);
        testInput.setSingleLine(true);
        testInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        testInput.setBackground(null);
        testInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        testInput.setTextColor(themeColor(android.R.attr.textColorPrimary));
        testInput.setHintTextColor(themeColor(android.R.attr.textColorSecondary));
        testInput.setHint(I18n.tr(
                "Поле для теста клавиатуры и иконок…",
                "Test field for keyboard & icons…",
                "Campo de prueba del teclado…"));
        testInput.setPadding(dp(4), dp(6), dp(4), dp(6));
        testRow.addView(testInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView clearTestBtn = new TextView(activity);
        clearTestBtn.setText("×");
        clearTestBtn.setGravity(Gravity.CENTER);
        clearTestBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        clearTestBtn.setTextColor(themeColor(android.R.attr.textColorSecondary));
        clearTestBtn.setOnClickListener(v -> testInput.setText(""));
        testRow.addView(clearTestBtn, new LinearLayout.LayoutParams(dp(32), dp(32)));

        TextView openKbBtn = new TextView(activity);
        openKbBtn.setText("⌨");
        openKbBtn.setGravity(Gravity.CENTER);
        openKbBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        openKbBtn.setTextColor(themeColor(android.R.attr.colorAccent));
        openKbBtn.setBackground(roundRect(
                isSystemDark() ? 0xFF262832 : 0xFFEDF2F7,
                dp(8), 0, 0));
        openKbBtn.setOnClickListener(v -> openTestKeyboard());
        LinearLayout.LayoutParams kbLp = new LinearLayout.LayoutParams(dp(36), dp(32));
        kbLp.setMargins(dp(2), 0, 0, 0);
        testRow.addView(openKbBtn, kbLp);

        LinearLayout.LayoutParams testRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        testRowLp.setMargins(dp(10), 0, dp(10), dp(8));
        root.addView(testRow, testRowLp);

        // Category tabs (sized so all 5 tabs fit cleanly on a 1080p screen without scrolling)
        HorizontalScrollView tabsScroll = new HorizontalScrollView(activity);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        tabsScroll.setFillViewport(true);
        tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_VERTICAL);
        tabsRow.setPadding(dp(10), dp(0), dp(10), dp(6));
        tabsScroll.addView(tabsRow);
        root.addView(tabsScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Scrollable controls container
        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        controlsHost = new LinearLayout(activity);
        controlsHost.setOrientation(LinearLayout.VERTICAL);
        controlsHost.setPadding(dp(12), dp(4), dp(12), dp(16));
        scroll.addView(controlsHost);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Sticky bottom action bar
        LinearLayout bottomBar = new LinearLayout(activity);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setPadding(dp(12), dp(8), dp(12), dp(10));
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);

        Button resetBtn = pillButton(I18n.tr("Сбросить", "Reset", "Restablecer"));
        resetBtn.setOnClickListener(v -> confirmReset());
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        resetLp.setMargins(0, 0, dp(8), 0);
        bottomBar.addView(resetBtn, resetLp);

        saveBtn = pillButton(I18n.tr("Сохранить и применить", "Save & Apply", "Guardar y aplicar"));
        ModUiStyle.stylePrimaryButton(saveBtn, activity, 12);
        saveBtn.setOnClickListener(v -> saveAndApply());
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, dp(42), 1.6f);
        bottomBar.addView(saveBtn, saveLp);

        root.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Insets handling (Android 15+ edge-to-edge)
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                DisplayCutout cutout = insets.getDisplayCutout();
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            view.setPadding(left, top, right, 0);
            bottomBar.setPadding(dp(12), dp(8), dp(12), dp(10) + bottom);
            return insets;
        });

        activity.setContentView(root);
        activity.setActionBar(toolbar);
        ActionBar bar = activity.getActionBar();
        if (bar != null) {
            bar.setTitle(I18n.tr("Студия тем", "Theme Studio", "Estudio de temas"));
            bar.setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> activity.finish());
        root.requestApplyInsets();

        updateStatusBadge();
        renderTabs();
        renderPreview();
        renderCurrentTab();
    }

    private String currentThemeLabel() {
        String selId = ThemeStudioRuntime.getSelectedThemeId(activity);
        if (!ThemeStudioRuntime.GLOBAL_THEME_ID.equals(selId)) {
            for (ThemeStudioRuntime.ThemeSlot slot : ThemeStudioRuntime.listThemes(activity)) {
                if (selId.equals(slot.id)) {
                    return I18n.tr("Тема: ", "Theme: ", "Tema: ") + slot.displayName;
                }
            }
        }
        if (ThemeStudioRuntime.hasCustomStyle(activity)) {
            return I18n.tr("Импортированная: ", "Imported: ", "Importado: ")
                    + ThemeStudioRuntime.getCustomStyleName(activity);
        }
        String last = ThemeStudioRuntime.getLastThemeName();
        if (last != null && !last.isEmpty()) {
            return I18n.tr("Все темы (сейчас: ", "All themes (now: ", "Todos los temas (actual: ") + last + ")";
        }
        return I18n.tr("Все темы (общий профиль)", "All themes (global)", "Todos los temas (global)");
    }

    private void showThemePickerDialog() {
        java.util.List<ThemeStudioRuntime.ThemeSlot> slots = ThemeStudioRuntime.listThemes(activity);
        String currentId = ThemeStudioRuntime.getSelectedThemeId(activity);
        CharSequence[] items = new CharSequence[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            ThemeStudioRuntime.ThemeSlot s = slots.get(i);
            String name = s.isGlobal
                    ? I18n.tr("Все темы (общий профиль)", "All themes (global)", "Todos los temas (global)")
                    : s.displayName;
            if (s.hasOverride && !s.isGlobal) name += "  •";
            if (s.id.equals(currentId)) name = "✓  " + name;
            items[i] = name;
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Выберите тему для настройки", "Choose theme to edit", "Elige el tema"))
                .setItems(items, (d, which) -> {
                    ThemeStudioRuntime.ThemeSlot chosen = slots.get(which);
                    ThemeStudioRuntime.selectTheme(activity, chosen.id);
                    config = ThemeStudioRuntime.loadConfig(activity);
                    dirty = false;
                    if (enabledSwitch != null) enabledSwitch.setChecked(config.enabled);
                    updateStatusBadge();
                    renderPreview();
                    renderCurrentTab();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void updateStatusBadge() {
        if (activeThemeTv != null) {
            activeThemeTv.setText(currentThemeLabel());
        }
        String state = config.enabled
                ? I18n.tr("Включено", "Enabled", "Activado")
                : I18n.tr("Выключено", "Disabled", "Desactivado");
        String dirtyStr = dirty
                ? I18n.tr(" · есть несохранённые правки", " · unsaved changes", " · cambios sin guardar")
                : "";
        statusBadge.setText(state + dirtyStr);
    }

    private void markDirty() {
        dirty = true;
        updateStatusBadge();
    }

    private void renderTabs() {
        tabsRow.removeAllViews();
        String[] titles = new String[]{
                I18n.tr("Шрифт", "Font", "Fuente"),
                I18n.tr("Отступы", "Spacing", "Espaciado"),
                I18n.tr("Цвета", "Colors", "Colores"),
                I18n.tr("Символы", "Hints", "Símbolos"),
                I18n.tr("Файлы", "Files", "Archivos")
        };
        int accent = themeColor(android.R.attr.colorAccent);
        for (int i = 0; i < titles.length; i++) {
            final int tabIdx = i;
            boolean active = (i == currentTab);
            TextView tab = new TextView(activity);
            tab.setText(titles[i]);
            tab.setSingleLine(true);
            tab.setGravity(Gravity.CENTER);
            tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tab.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setTextColor(active ? Color.WHITE : themeColor(android.R.attr.textColorPrimary));
            tab.setPadding(dp(8), dp(7), dp(8), dp(7));
            tab.setBackground(roundRect(
                    active ? accent : (isSystemDark() ? 0xFF2B2D35 : 0xFFE9ECEF),
                    dp(14), 0, 0));
            tab.setOnClickListener(v -> {
                currentTab = tabIdx;
                renderTabs();
                renderCurrentTab();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            tabsRow.addView(tab, lp);
        }
    }

    private Integer basePalColor(org.json.JSONObject pal, String... keys) {
        if (pal == null) return null;
        for (String k : keys) {
            if (!pal.has(k) || pal.isNull(k)) continue;
            Object v = pal.opt(k);
            if (v instanceof Number) return ((Number) v).intValue();
        }
        return null;
    }

    private org.json.JSONObject readActiveBasePalette() {
        try {
            String raw = ThemeStudioRuntime.readBaseStyleJson(activity);
            if (raw == null || raw.isEmpty()) return null;
            org.json.JSONObject obj = new org.json.JSONObject(raw);
            return obj.optJSONObject("palette");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void renderPreview() {
        previewHost.removeAllViews();

        org.json.JSONObject basePal = readActiveBasePalette();
        Integer baseBg = basePalColor(basePal, "background_color", "dark_background_color", "light_background_color");
        Integer baseKeyBg = basePalColor(basePal, "light_primary_key_background", "dark_primary_key_background", "Key Background");
        Integer baseFuncBg = basePalColor(basePal, "light_secondary_key_background", "dark_secondary_key_background", "Function Keypress Colour");
        Integer basePressedBg = basePalColor(basePal, "light_primary_keypress", "dark_primary_keypress", "Keypress Colour");
        Integer baseText = basePalColor(basePal, "main_text", "dark_main_text", "light_main_text");
        Integer baseSec = basePalColor(basePal, "Secondary Characters", "light_secondary_characters", "dark_secondary_characters");
        Integer baseAccent = basePalColor(basePal, "accent_color", "dark_accent_color");
        Integer baseToolbar = basePalColor(basePal, "light_toolbar_background", "dark_toolbar_background", "Composing buffer BG");
        Integer baseBrand = basePalColor(basePal, "Spacebar Branding");

        int bg = config.backgroundColor != null ? config.backgroundColor
                : (baseBg != null ? baseBg : (darkPreview ? 0xFF121316 : 0xFFE6E8EC));
        int keyBg = config.keyBgColor != null ? config.keyBgColor
                : (baseKeyBg != null ? baseKeyBg : (darkPreview ? 0xFF2B2D34 : 0xFFFFFFFF));
        int funcBg = config.funcKeyBgColor != null ? config.funcKeyBgColor
                : (baseFuncBg != null ? baseFuncBg : (darkPreview ? 0xFF1E2026 : 0xFFD5D9E0));
        int pressedBg = config.keyPressedColor != null ? config.keyPressedColor
                : (basePressedBg != null ? basePressedBg : (darkPreview ? 0xFF454954 : 0xFFBDC3CD));
        int textColor = config.textColor != null ? config.textColor
                : (baseText != null ? baseText : (darkPreview ? 0xFFFFFFFF : 0xFF111111));
        int secColor = config.secondaryTextColor != null ? config.secondaryTextColor
                : (baseSec != null ? baseSec : (darkPreview ? 0xFFB0B6C2 : 0xFF5D6470));
        secColor = applyOpacity(secColor, config.hideSecondary ? 0 : config.secondaryOpacityPercent);
        int accent = config.accentColor != null ? config.accentColor
                : (baseAccent != null ? baseAccent : 0xFF1A73E8);
        int toolbarBg = config.toolbarBgColor != null ? config.toolbarBgColor
                : (baseToolbar != null ? baseToolbar : (darkPreview ? 0xFF18191E : 0xFFECEEF2));
        int brandColor = config.spacebarBrandColor != null ? config.spacebarBrandColor
                : (baseBrand != null ? baseBrand : (darkPreview ? 0xFF8C93A0 : 0xFF6B7280));

        float padH = config.paddingOverride ? config.padH : 3.5f;
        float padV = config.paddingOverride ? config.padV : 4.5f;
        boolean seamless = (config.seamless == ThemeStudioEngine.ON);
        float radius = seamless ? 0f : dp(6);
        int gapH = seamless ? 0 : dpFloat(padH);
        int gapV = seamless ? 0 : dpFloat(padV);

        int tfStyle = Typeface.NORMAL;
        boolean useBold = (config.bold == ThemeStudioEngine.ON);
        boolean useItalic = (config.italic == ThemeStudioEngine.ON);
        if (useBold && useItalic) tfStyle = Typeface.BOLD_ITALIC;
        else if (useBold) tfStyle = Typeface.BOLD;
        else if (useItalic) tfStyle = Typeface.ITALIC;
        Typeface tf = Typeface.create(config.light == ThemeStudioEngine.ON ? "sans-serif-light" : "sans-serif", tfStyle);

        float scale = config.fontScalePercent / 100f;
        float secScale = config.secondaryFontScalePercent / 100f;
        float mainSp = Math.max(11f, Math.min(24f, 16f * scale));
        float hintSp = Math.max(6f, Math.min(16f, 9f * secScale));

        LinearLayout frame = new LinearLayout(activity);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackground(roundRect(bg, dp(14), dp(1), darkPreview ? 0xFF2D3038 : 0xFFCFD4DC));
        frame.setClipToOutline(true);
        frame.setOnClickListener(v -> {
            simulatePressed = !simulatePressed;
            renderPreview();
        });

        // Mini toolbar bar
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(toolbarBg);
        bar.setPadding(dp(12), dp(6), dp(12), dp(6));
        TextView hintLeft = new TextView(activity);
        hintLeft.setText("⋯   Привет   мир   ⌨");
        hintLeft.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hintLeft.setTextColor(textColor);
        bar.addView(hintLeft, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tapHint = new TextView(activity);
        tapHint.setText(simulatePressed
                ? I18n.tr("нажато", "pressed", "pulsado")
                : I18n.tr("тап: нажатие", "tap: press", "toque: pulsar"));
        tapHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tapHint.setTextColor(accent);
        bar.addView(tapHint);
        frame.addView(bar);

        LinearLayout keysWrap = new LinearLayout(activity);
        keysWrap.setOrientation(LinearLayout.VERTICAL);
        keysWrap.setPadding(dp(4), dp(4), dp(4), dp(6));

        String[][] row1 = {{"й", "1"}, {"ц", "2"}, {"у", "3"}, {"к", "4"}, {"е", "5"}, {"н", "6"}, {"г", "7"}};
        String[][] row2 = {{"ф", "!"}, {"ы", "@"}, {"в", "#"}, {"а", "$"}, {"п", "%"}, {"р", "^"}, {"о", "&"}};

        keysWrap.addView(buildPreviewRow(row1, keyBg, pressedBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius, true));
        keysWrap.addView(buildPreviewRow(row2, keyBg, pressedBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius, false));

        // Bottom row: 123 | En/Ru | Space | Enter
        LinearLayout bottomRow = new LinearLayout(activity);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        bottomRow.addView(buildPreviewKey("123", null, 1.3f, funcBg, textColor, secColor, tf, mainSp * 0.78f, hintSp, gapH, gapV, radius));
        bottomRow.addView(buildPreviewKey("En/Ru", null, 1.15f, funcBg, textColor, secColor, tf, mainSp * 0.68f, hintSp, gapH, gapV, radius));
        String spaceLabel = (config.showSpacebarBrand == ThemeStudioEngine.OFF) ? "" : "SwiftKey";
        bottomRow.addView(buildPreviewKey(spaceLabel, null, 3.25f, simulatePressed ? pressedBg : keyBg, brandColor, secColor, tf, 11f, hintSp, gapH, gapV, radius));
        bottomRow.addView(buildPreviewKey("↵", null, 1.3f, accent, Color.WHITE, secColor, tf, mainSp * 0.9f, hintSp, gapH, gapV, radius));

        keysWrap.addView(bottomRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        frame.addView(keysWrap);
        previewHost.addView(frame);
    }

    private View buildPreviewRow(String[][] pairs, int keyBg, int pressedBg, int textColor, int secColor,
                                 Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius,
                                 boolean highlightMiddle) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < pairs.length; i++) {
            int bg = (highlightMiddle && simulatePressed && i == 3) ? pressedBg : keyBg;
            row.addView(buildPreviewKey(pairs[i][0], pairs[i][1], 1f, bg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius));
        }
        return row;
    }

    private View buildPreviewKey(String main, String hint, float weight, int bg, int textColor, int secColor,
                                 Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius) {
        FrameLayout cell = new FrameLayout(activity);
        cell.setBackground(roundRect(bg, radius, 0, 0));

        boolean showHint = hint != null && !hint.isEmpty() && !config.hideSecondary && config.secondaryOpacityPercent > 0;
        boolean centeredHint = showHint && "CENTER".equals(config.secondaryAlign);

        Bitmap customIcon = (config.enabled && main != null && !main.isEmpty())
                ? ThemeStudioRuntime.findKeyIconForLabel(main)
                : null;
        if (customIcon != null && !customIcon.isRecycled()) {
            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(customIcon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (ThemeStudioRuntime.tintLangKeyIcon()) {
                iv.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
            }
            int iconSize = Math.max(dp(12), Math.round(dp(34) * ThemeStudioRuntime.keyIconScale()));
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
            iv.setTranslationX(dp(Math.round(config.mainOffsetX / 3f)));
            iv.setTranslationY(dp(Math.round(config.mainOffsetY / 3f)));
            cell.addView(iv, ilp);
        } else {
            TextView mainTv = new TextView(activity);
            mainTv.setText(main);
            mainTv.setTypeface(tf);
            mainTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, mainSp);
            mainTv.setTextColor(textColor);
            mainTv.setGravity(Gravity.CENTER);
            mainTv.setTranslationX(dp(Math.round(config.mainOffsetX / 3f)));
            mainTv.setTranslationY(dp(Math.round(config.mainOffsetY / 3f)));
            if (centeredHint) {
                mainTv.setPadding(0, dp(8), 0, 0);
            }
            cell.addView(mainTv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        if (showHint) {
            TextView hintTv = new TextView(activity);
            hintTv.setText(hint);
            hintTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, hintSp);
            hintTv.setTextColor(secColor);
            int align = centeredHint ? (Gravity.TOP | Gravity.CENTER_HORIZONTAL) : (Gravity.TOP | Gravity.END);
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, align);
            hlp.setMargins(dp(2), dp(1), dp(3), 0);
            hintTv.setTranslationX(dp(Math.round(config.secondaryOffsetX / 4f)));
            hintTv.setTranslationY(dp(Math.round(config.secondaryOffsetY / 5f)));
            cell.addView(hintTv, hlp);
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), weight);
        lp.setMargins(gapH / 2, gapV / 2, gapH / 2, gapV / 2);
        return wrapWithMargins(cell, lp);
    }

    private View wrapWithMargins(View child, LinearLayout.LayoutParams lp) {
        child.setLayoutParams(lp);
        return child;
    }

    private void renderCurrentTab() {
        controlsHost.removeAllViews();
        switch (currentTab) {
            case TAB_FONT:
                renderFontTab();
                break;
            case TAB_SPACING:
                renderSpacingTab();
                break;
            case TAB_COLORS:
                renderColorsTab();
                break;
            case TAB_SECONDARY:
                renderSecondaryTab();
                break;
            case TAB_FILES:
                renderFilesTab();
                break;
        }
    }

    private void renderFontTab() {
        controlsHost.addView(sectionCard(
                I18n.tr("Размер и начертание шрифта", "Font size & weight", "Tamaño y grosor de fuente"),
                card -> {
                    card.addView(intSlider(
                            I18n.tr("Размер основных символов", "Main label size", "Tamaño de etiquetas"),
                            70, 140, 2, config.fontScalePercent, "%d%%",
                            val -> {
                                config.fontScalePercent = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("Сдвиг основных X (влево/вправо)", "Main label offset X", "Desplazamiento X principal"),
                            -30, 30, 1, config.mainOffsetX, "%d%%",
                            val -> {
                                config.mainOffsetX = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("Сдвиг основных Y (вверх/вниз)", "Main label offset Y", "Desplazamiento Y principal"),
                            -30, 30, 1, config.mainOffsetY, "%d%%",
                            val -> {
                                config.mainOffsetY = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(triStateSelector(
                            I18n.tr("Жирный (bold)", "Bold", "Negrita"),
                            config.bold,
                            val -> {
                                config.bold = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(triStateSelector(
                            I18n.tr("Курсив (italic)", "Italic", "Cursiva"),
                            config.italic,
                            val -> {
                                config.italic = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(triStateSelector(
                            I18n.tr("Тонкий (light)", "Light", "Fina"),
                            config.light,
                            val -> {
                                config.light = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    TextView note = label(
                            I18n.tr("Размер надписей меняется мгновенно. Жирность, курсив и тонкий шрифт записываются в style.json и применяются при перезагрузке темы.",
                                    "Label size updates instantly. Bold, italic and light are written into style.json and apply on theme reload.",
                                    "El tamaño se actualiza al instante. Negrita, cursiva y fina se escriben en style.json."),
                            12, android.R.attr.textColorSecondary);
                    note.setPadding(0, dp(8), 0, 0);
                    card.addView(note);
                }));
    }

    private void renderSpacingTab() {
        controlsHost.addView(sectionCard(
                I18n.tr("Интервалы между клавишами", "Key spacing", "Espaciado entre teclas"),
                card -> {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0, 0, 0, dp(8));
                    row.addView(label(I18n.tr("Переопределять отступы (padding)", "Override key padding", "Sobrescribir padding"),
                            14, android.R.attr.textColorPrimary),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Switch sw = new Switch(activity);
                    sw.setChecked(config.paddingOverride);
                    sw.setOnCheckedChangeListener((b, checked) -> {
                        config.paddingOverride = checked;
                        if (checked) {
                            config.enabled = true;
                            enabledSwitch.setChecked(true);
                        }
                        markDirty();
                        renderPreview();
                        renderCurrentTab();
                    });
                    row.addView(sw);
                    card.addView(row);

                    View hSlider = intSlider(
                            I18n.tr("По горизонтали (left/right)", "Horizontal (left/right)", "Horizontal (izq/der)"),
                            0, 32, 1, Math.round(config.padH * 2f), "%.1f dp", 2f,
                            val -> {
                                config.padH = val / 2f;
                                config.paddingOverride = true;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            });
                    View vSlider = intSlider(
                            I18n.tr("По вертикали (top/bottom)", "Vertical (top/bottom)", "Vertical (arr/aba)"),
                            0, 32, 1, Math.round(config.padV * 2f), "%.1f dp", 2f,
                            val -> {
                                config.padV = val / 2f;
                                config.paddingOverride = true;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            });
                    hSlider.setAlpha(config.paddingOverride ? 1f : 0.45f);
                    vSlider.setAlpha(config.paddingOverride ? 1f : 0.45f);
                    card.addView(hSlider);
                    card.addView(vSlider);

                    card.addView(triStateSelector(
                            I18n.tr("Бесшовные клавиши (seamless)", "Seamless keys", "Teclas sin bordes"),
                            config.seamless,
                            val -> {
                                config.seamless = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                }));
    }

    private void renderColorsTab() {
        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioRuntime.inspectSelectedTheme(activity);
        controlsHost.addView(sectionCard(
                I18n.tr("Совместимость темы", "Theme compatibility", "Compatibilidad del tema"),
                card -> {
                    String badge;
                    if (caps.hasNinePatchBackgrounds()) {
                        badge = I18n.tr(
                                "Обнаружено .9.png-фонов: " + caps.ninePatchAssetCount
                                        + " (можно перевести в плоский цвет: " + caps.flattenableAssetCount + ").",
                                "Detected " + caps.ninePatchAssetCount
                                        + " .9.png texture background(s) (" + caps.flattenableAssetCount + " flattenable).",
                                "Detectados " + caps.ninePatchAssetCount + " fondos .9.png.");
                    } else if (caps.isDynamicAdaptive) {
                        badge = I18n.tr(
                                "Динамическая тема (Adaptive): без явного выбора часть цветов берётся из системы.",
                                "Dynamic theme (Adaptive): unset colors follow system palette.",
                                "Tema dinámico (Adaptive): sigue los colores del sistema.");
                    } else {
                        badge = I18n.tr(
                                "Плоская тема: все цвета из палитры редактируются напрямую.",
                                "Flat color theme: palette colors apply directly.",
                                "Tema plano: los colores se aplican directamente.");
                    }
                    TextView badgeTv = label(badge, 12, android.R.attr.textColorSecondary);
                    badgeTv.setPadding(0, 0, 0, dp(caps.hasNinePatchBackgrounds() ? 8 : 2));
                    card.addView(badgeTv);

                    if (caps.hasNinePatchBackgrounds()) {
                        if (caps.isDynamicAdaptive) {
                            TextView dynNote = label(
                                    I18n.tr("Также использует динамические цвета Android — заданный цвет перекроет системный.",
                                            "Also uses dynamic Android colors — explicit colors override system values.",
                                            "También usa colores dinámicos de Android."),
                                    11, android.R.attr.textColorSecondary);
                            dynNote.setPadding(0, 0, 0, dp(8));
                            card.addView(dynNote);
                        }
                        LinearLayout flatRow = new LinearLayout(activity);
                        flatRow.setOrientation(LinearLayout.HORIZONTAL);
                        flatRow.setGravity(Gravity.CENTER_VERTICAL);
                        flatRow.addView(label(
                                I18n.tr("Переключить на плоский цвет", "Switch to flat colors", "Usar colores planos"),
                                13, android.R.attr.textColorPrimary),
                                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        Switch flatSw = new Switch(activity);
                        flatSw.setChecked(config.forceFlatColors);
                        flatSw.setOnCheckedChangeListener((btn, checked) -> {
                            config.forceFlatColors = checked;
                            markDirty();
                            renderPreview();
                        });
                        flatRow.addView(flatSw);
                        card.addView(flatRow);
                    }
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Палитра темы (palette)", "Theme palette", "Paleta del tema"),
                card -> {
                    card.addView(colorRow(I18n.tr("Фон клавиатуры", "Keyboard background", "Fondo del teclado"),
                            config.backgroundColor, c -> {
                                config.backgroundColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Фон клавиш", "Key background", "Fondo de teclas"),
                            config.keyBgColor, c -> {
                                config.keyBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Функциональные клавиши", "Function keys", "Teclas de función"),
                            config.funcKeyBgColor, c -> {
                                config.funcKeyBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Цвет при нажатии", "Key pressed", "Tecla pulsada"),
                            config.keyPressedColor, c -> {
                                config.keyPressedColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Основной текст", "Main text", "Texto principal"),
                            config.textColor, c -> {
                                config.textColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Допсимволы", "Secondary hints", "Símbolos secundarios"),
                            config.secondaryTextColor, c -> {
                                config.secondaryTextColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Акцент", "Accent", "Acento"),
                            config.accentColor, c -> {
                                config.accentColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Панель инструментов", "Toolbar background", "Fondo de barra"),
                            config.toolbarBgColor, c -> {
                                config.toolbarBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow(I18n.tr("Подпись на пробеле", "Spacebar branding", "Texto de barra espaciadora"),
                            config.spacebarBrandColor, c -> {
                                config.spacebarBrandColor = c;
                                onColorEdited();
                            }));
                    card.addView(triStateSelector(
                            I18n.tr("Показывать надпись на пробеле", "Show spacebar brand", "Mostrar marca en espacio"),
                            config.showSpacebarBrand,
                            val -> {
                                config.showSpacebarBrand = val;
                                onColorEdited();
                            }));
                }));
    }

    private void onColorEdited() {
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        renderPreview();
        renderCurrentTab();
    }

    private void renderSecondaryTab() {
        controlsHost.addView(sectionCard(
                I18n.tr("Дополнительные символы", "Secondary characters", "Símbolos secundarios"),
                card -> {
                    LinearLayout hideRow = new LinearLayout(activity);
                    hideRow.setOrientation(LinearLayout.HORIZONTAL);
                    hideRow.setGravity(Gravity.CENTER_VERTICAL);
                    hideRow.setPadding(0, 0, 0, dp(8));
                    hideRow.addView(label(I18n.tr("Скрыть допсимволы", "Hide secondary symbols", "Ocultar símbolos secundarios"),
                            14, android.R.attr.textColorPrimary),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Switch hideSw = new Switch(activity);
                    hideSw.setChecked(config.hideSecondary);
                    hideSw.setOnCheckedChangeListener((b, checked) -> {
                        config.hideSecondary = checked;
                        config.enabled = true;
                        enabledSwitch.setChecked(true);
                        markDirty();
                        renderPreview();
                        renderCurrentTab();
                    });
                    hideRow.addView(hideSw);
                    card.addView(hideRow);

                    card.addView(alignSelector());

                    card.addView(intSlider(
                            I18n.tr("Размер допсимволов", "Secondary hint size", "Tamaño de símbolos"),
                            50, 200, 5, config.secondaryFontScalePercent, "%d%%",
                            val -> {
                                config.secondaryFontScalePercent = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("Прозрачность допсимволов", "Hint opacity", "Opacidad de símbolos"),
                            0, 100, 5, config.secondaryOpacityPercent, "%d%%",
                            val -> {
                                config.secondaryOpacityPercent = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("Сдвиг допсимволов X (влево/вправо)", "Hint offset X", "Desplazamiento X"),
                            -30, 50, 1, config.secondaryOffsetX, "%d%%",
                            val -> {
                                config.secondaryOffsetX = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("Сдвиг допсимволов Y (вверх/вниз)", "Hint offset Y", "Desplazamiento Y"),
                            -30, 50, 1, config.secondaryOffsetY, "%d%%",
                            val -> {
                                config.secondaryOffsetY = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                }));
    }

    private void renderFilesTab() {
        controlsHost.addView(sectionCard(
                I18n.tr("Быстрые пресеты", "Quick presets", "Ajustes rápidos"),
                card -> {
                    LinearLayout row1 = new LinearLayout(activity);
                    row1.setOrientation(LinearLayout.HORIZONTAL);
                    row1.addView(presetBtn("AMOLED", () -> {
                        config.enabled = true;
                        config.backgroundColor = 0xFF000000;
                        config.keyBgColor = 0xFF141414;
                        config.funcKeyBgColor = 0xFF0B0B0B;
                        config.keyPressedColor = 0xFF2B2B2B;
                        config.textColor = 0xFFFFFFFF;
                        config.secondaryTextColor = 0xFF8C8C8C;
                        config.toolbarBgColor = 0xFF000000;
                        config.accentColor = 0xFF1A73E8;
                        onPresetApplied();
                    }), equalLp(dp(6)));
                    row1.addView(presetBtn(I18n.tr("Компактная", "Compact", "Compacto"), () -> {
                        config.enabled = true;
                        config.paddingOverride = true;
                        config.padH = 2.0f;
                        config.padV = 2.0f;
                        config.seamless = ThemeStudioEngine.OFF;
                        onPresetApplied();
                    }), equalLp(0));
                    card.addView(row1);

                    LinearLayout row2 = new LinearLayout(activity);
                    row2.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    r2lp.setMargins(0, dp(6), 0, 0);
                    row2.addView(presetBtn(I18n.tr("Крупный жирный", "Big & bold", "Grande negrita"), () -> {
                        config.enabled = true;
                        config.fontScalePercent = 120;
                        config.bold = ThemeStudioEngine.ON;
                        onPresetApplied();
                    }), equalLp(dp(6)));
                    row2.addView(presetBtn(I18n.tr("Без подсказок", "Clean keys", "Sin símbolos"), () -> {
                        config.enabled = true;
                        config.hideSecondary = true;
                        config.showSpacebarBrand = ThemeStudioEngine.OFF;
                        onPresetApplied();
                    }), equalLp(0));
                    card.addView(row2, r2lp);
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Свои иконки (PNG)", "Custom icons (PNG)", "Iconos personalizados (PNG)"),
                card -> {
                    java.util.List<ThemeStudioRuntime.KeyIconRule> rules = ThemeStudioRuntime.listKeyIconRules(activity);

                    TextView info = label(
                            I18n.tr("Заменяет надпись любой клавиши (En/Ru, 123, ABC и др.) на свой PNG поверх темы.",
                                    "Replaces any key text label (En/Ru, 123, ABC, etc.) with a custom PNG on top of any theme.",
                                    "Reemplaza la etiqueta de cualquier tecla por un PNG."),
                            12, android.R.attr.textColorSecondary);
                    info.setPadding(0, 0, 0, dp(8));
                    card.addView(info);

                    // Active rules list
                    for (ThemeStudioRuntime.KeyIconRule rule : rules) {
                        LinearLayout row = new LinearLayout(activity);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        row.setPadding(dp(8), dp(6), dp(8), dp(6));
                        row.setBackground(roundRect(
                                isSystemDark() ? 0xFF23252D : 0xFFF4F6F9,
                                dp(10), dp(1), isSystemDark() ? 0xFF343742 : 0xFFDCE1E8));
                        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        rlp.setMargins(0, 0, 0, dp(6));

                        ImageView preview = new ImageView(activity);
                        preview.setImageBitmap(rule.bitmap);
                        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        preview.setPadding(dp(4), dp(4), dp(4), dp(4));
                        preview.setBackground(roundRect(
                                isSystemDark() ? 0xFF2B2D36 : 0xFFFFFFFF,
                                dp(8), dp(1), isSystemDark() ? 0xFF3E424D : 0xFFCFD4DC));
                        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(38), dp(38));
                        ilp.setMargins(0, 0, dp(10), 0);
                        row.addView(preview, ilp);

                        LinearLayout txtCol = new LinearLayout(activity);
                        txtCol.setOrientation(LinearLayout.VERTICAL);
                        TextView lblTv = label(rule.label, 14, android.R.attr.textColorPrimary);
                        lblTv.setTypeface(Typeface.DEFAULT_BOLD);
                        txtCol.addView(lblTv);
                        txtCol.addView(label(
                                rule.matchLangFamily
                                        ? I18n.tr("Клавиша языка (En / Ru)", "Language key (En / Ru)", "Tecla de idioma")
                                        : I18n.tr("Подпись клавиши → PNG", "Key label → PNG", "Etiqueta → PNG"),
                                11, android.R.attr.textColorSecondary));
                        row.addView(txtCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        Button delBtn = pillButton("×");
                        delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        delBtn.setTextColor(0xFFE53935);
                        delBtn.setPadding(0, 0, 0, 0);
                        delBtn.setBackground(roundRect(
                                isSystemDark() ? 0xFF2A1C1E : 0xFFFFEBEE,
                                dp(8), dp(1), 0x80E53935));
                        final String ruleId = rule.id;
                        final String ruleLabel = rule.label;
                        delBtn.setOnClickListener(v -> {
                            ThemeStudioRuntime.removeKeyIconRule(activity, ruleId);
                            Toast.makeText(activity,
                                    I18n.tr("Удалено правило: " + ruleLabel,
                                            "Removed rule: " + ruleLabel,
                                            "Regla eliminada: " + ruleLabel),
                                    Toast.LENGTH_SHORT).show();
                            renderPreview();
                            renderCurrentTab();
                        });
                        row.addView(delBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));
                        card.addView(row, rlp);
                    }

                    Button addBtn = fullWidthButton(I18n.tr(
                            "+ Добавить правило (подпись → PNG)",
                            "+ Add rule (label → PNG)",
                            "+ Añadir regla (etiqueta → PNG)"));
                    addBtn.setOnClickListener(v -> showAddIconRuleDialog());
                    card.addView(addBtn);

                    card.addView(intSlider(
                            I18n.tr("Размер иконок", "Icon size", "Tamaño de iconos"),
                            40, 100, 2, ThemeStudioRuntime.keyIconScalePercent(), "%d%%",
                            val -> {
                                ThemeStudioRuntime.setKeyIconScalePercent(activity, val);
                                renderPreview();
                            }));

                    LinearLayout tintRow = new LinearLayout(activity);
                    tintRow.setOrientation(LinearLayout.HORIZONTAL);
                    tintRow.setGravity(Gravity.CENTER_VERTICAL);
                    tintRow.setPadding(0, dp(2), 0, dp(8));
                    tintRow.addView(label(
                            I18n.tr("Подкрашивать в цвет текста темы",
                                    "Tint icons to match theme text",
                                    "Teñir según el color del tema"),
                            13, android.R.attr.textColorPrimary),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Switch tintSw = new Switch(activity);
                    tintSw.setChecked(ThemeStudioRuntime.tintLangKeyIcon());
                    tintSw.setOnCheckedChangeListener((btn, checked) -> {
                        ThemeStudioRuntime.setTintLangKeyIcon(activity, checked);
                        renderPreview();
                    });
                    tintRow.addView(tintSw);
                    card.addView(tintRow);

                    Button testKbBtn = fullWidthButton(I18n.tr(
                            "Проверить на реальной клавиатуре",
                            "Test on live keyboard",
                            "Probar en el teclado real"));
                    testKbBtn.setOnClickListener(v -> openTestKeyboard());
                    card.addView(testKbBtn);
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Импорт и экспорт тем (style.json / .zip)", "Import & export (style.json / .zip)", "Importar y exportar"),
                card -> {
                    TextView info = label(currentThemeLabel(), 13, android.R.attr.textColorSecondary);
                    info.setPadding(0, 0, 0, dp(10));
                    card.addView(info);

                    Button importBtn = fullWidthButton(I18n.tr("Импортировать тему (.json / .zip)", "Import theme (.json / .zip)", "Importar tema (.json / .zip)"));
                    importBtn.setOnClickListener(v -> startImport());
                    card.addView(importBtn);

                    Button exportBtn = fullWidthButton(I18n.tr("Экспортировать текущую тему (style.json)", "Export current theme (style.json)", "Exportar tema actual (style.json)"));
                    exportBtn.setOnClickListener(v -> startExport());
                    card.addView(exportBtn);

                    if (ThemeStudioRuntime.hasCustomStyle(activity)) {
                        Button clearBtn = fullWidthButton(I18n.tr("Удалить импортированную тему", "Remove imported theme", "Eliminar tema importado"));
                        clearBtn.setOnClickListener(v -> {
                            ThemeStudioRuntime.clearCustomStyle(activity);
                            Toast.makeText(activity,
                                    I18n.tr("Импортированная тема удалена", "Imported theme removed", "Tema importado eliminado"),
                                    Toast.LENGTH_SHORT).show();
                            renderCurrentTab();
                        });
                        card.addView(clearBtn);
                    }
                }));
    }

    private void onPresetApplied() {
        enabledSwitch.setChecked(config.enabled);
        markDirty();
        renderPreview();
        renderCurrentTab();
        Toast.makeText(activity,
                I18n.tr("Пресет применён к черновику. Нажмите «Сохранить и применить».",
                        "Preset applied to draft. Tap Save & Apply.",
                        "Ajuste aplicado al borrador."),
                Toast.LENGTH_SHORT).show();
    }

    private void saveAndApply() {
        boolean ok = ThemeStudioRuntime.saveConfig(activity, config);
        if (ok) {
            dirty = false;
            updateStatusBadge();
            Toast.makeText(activity,
                    I18n.tr("Сохранено! Переоткройте клавиатуру или переключите тему для применения style.json.",
                            "Saved! Reopen the keyboard or switch theme to apply style.json.",
                            "¡Guardado! Vuelve a abrir el teclado."),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(activity,
                    I18n.tr("Ошибка сохранения настроек темы", "Failed to save theme config", "Error al guardar"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmReset() {
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Сбросить настройки?", "Reset tweaks?", "¿Restablecer ajustes?"))
                .setItems(new CharSequence[]{
                        I18n.tr("Сбросить текущую вкладку", "Reset current tab", "Restablecer pestaña actual"),
                        I18n.tr("Сбросить все правки Theme Studio", "Reset all Theme Studio tweaks", "Restablecer todo")
                }, (d, which) -> {
                    if (which == 0) {
                        switch (currentTab) {
                            case TAB_FONT:
                                config.resetTypography();
                                break;
                            case TAB_SPACING:
                                config.resetSpacing();
                                break;
                            case TAB_COLORS:
                                config.resetColors();
                                break;
                            case TAB_SECONDARY:
                                config.resetSecondary();
                                break;
                            default:
                                config.resetAll();
                                break;
                        }
                    } else {
                        config.resetAll();
                        ThemeStudioRuntime.clearCustomStyle(activity);
                    }
                    enabledSwitch.setChecked(config.enabled);
                    markDirty();
                    renderPreview();
                    renderCurrentTab();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void openTestKeyboard() {
        if (testInput == null) return;
        testInput.requestFocus();
        testInput.post(() -> {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(testInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void showAddIconRuleDialog() {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(10), dp(14), dp(6));

        TextView hint = label(
                I18n.tr("Нажмите на нужную клавишу прямо на схеме — затем выберите PNG. Для языковой кнопки иконка применится ко всем раскладкам (En / Ru / РУС / АНГ).",
                        "Tap any key on the preview to pick its PNG. Language key icons apply across all layouts (En / Ru / ENG / RUS).",
                        "Toca cualquier tecla en la vista previa para elegir su PNG."),
                12, android.R.attr.textColorSecondary);
        hint.setPadding(0, 0, 0, dp(8));
        body.addView(hint);

        LinearLayout modeRow = new LinearLayout(activity);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView lettersTab = new TextView(activity);
        TextView digitsTab = new TextView(activity);
        lettersTab.setText(I18n.tr("Буквы", "Letters", "Letras"));
        digitsTab.setText(I18n.tr("Цифры (123)", "Digits (123)", "Números (123)"));
        lettersTab.setGravity(Gravity.CENTER);
        digitsTab.setGravity(Gravity.CENTER);
        lettersTab.setPadding(dp(8), dp(7), dp(8), dp(7));
        digitsTab.setPadding(dp(8), dp(7), dp(8), dp(7));
        lettersTab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        digitsTab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams tlp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp2.setMargins(dp(6), 0, 0, 0);
        modeRow.addView(lettersTab, tlp1);
        modeRow.addView(digitsTab, tlp2);
        body.addView(modeRow);

        LinearLayout board = new LinearLayout(activity);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(6), dp(8), dp(6), dp(8));
        board.setBackground(roundRect(isSystemDark() ? 0xFF141519 : 0xFFECEFF3, dp(10), 0, 0));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(0, dp(8), 0, dp(4));
        body.addView(board, blp);

        final AlertDialog[] dialogRef = new AlertDialog[1];
        final Runnable[] renderBoard = new Runnable[1];
        final boolean[] digitsMode = new boolean[]{false};

        int accent = themeColor(android.R.attr.colorAccent);
        int keyBg = isSystemDark() ? 0xFF2B2D36 : 0xFFFFFFFF;
        int funcBg = isSystemDark() ? 0xFF1F2128 : 0xFFD9DEE5;
        int keyFg = themeColor(android.R.attr.textColorPrimary);

        renderBoard[0] = () -> {
            lettersTab.setBackground(roundRect(!digitsMode[0] ? accent : funcBg, dp(8), 0, 0));
            lettersTab.setTextColor(!digitsMode[0] ? Color.WHITE : keyFg);
            digitsTab.setBackground(roundRect(digitsMode[0] ? accent : funcBg, dp(8), 0, 0));
            digitsTab.setTextColor(digitsMode[0] ? Color.WHITE : keyFg);

            board.removeAllViews();
            String[][] rows = digitsMode[0]
                    ? new String[][]{
                            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
                            {"@", "#", "$", "%", "&", "-", "+", "(", ")"},
                            {"ABC", "En / Ru", "␣", "↵"}
                    }
                    : new String[][]{
                            {"й", "ц", "у", "к", "е", "н", "г"},
                            {"ф", "ы", "в", "а", "п", "р", "о"},
                            {"123", "En / Ru", "␣", "↵"}
                    };
            for (int r = 0; r < rows.length; r++) {
                LinearLayout rowView = new LinearLayout(activity);
                rowView.setOrientation(LinearLayout.HORIZONTAL);
                String[] keys = rows[r];
                for (int k = 0; k < keys.length; k++) {
                    final String keyLabel = keys[k];
                    boolean isBottom = (r == rows.length - 1);
                    float weight = isBottom && "␣".equals(keyLabel) ? 2.4f
                            : isBottom && ("123".equals(keyLabel) || "ABC".equals(keyLabel) || "En / Ru".equals(keyLabel)) ? 1.3f
                            : 1f;
                    TextView kv = new TextView(activity);
                    kv.setText(keyLabel);
                    kv.setGravity(Gravity.CENTER);
                    kv.setSingleLine(true);
                    kv.setTextSize(TypedValue.COMPLEX_UNIT_SP, isBottom ? 11 : 13);
                    kv.setTypeface(Typeface.DEFAULT_BOLD);
                    kv.setTextColor("↵".equals(keyLabel) ? Color.WHITE : keyFg);
                    int bg = "↵".equals(keyLabel) ? accent : (isBottom && !"␣".equals(keyLabel) ? funcBg : keyBg);
                    kv.setBackground(roundRect(bg, dp(6), dp(1), isSystemDark() ? 0xFF3A3D4A : 0xFFCFD6DF));
                    kv.setOnClickListener(v -> {
                        pendingIconRuleLabel = "␣".equals(keyLabel) ? "SwiftKey" : keyLabel;
                        if (dialogRef[0] != null) dialogRef[0].dismiss();
                        startPickLangIcon();
                    });
                    LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(0, dp(38), weight);
                    klp.setMargins(dp(2), dp(2), dp(2), dp(2));
                    rowView.addView(kv, klp);
                }
                board.addView(rowView);
            }
        };
        lettersTab.setOnClickListener(v -> {
            digitsMode[0] = false;
            renderBoard[0].run();
        });
        digitsTab.setOnClickListener(v -> {
            digitsMode[0] = true;
            renderBoard[0].run();
        });
        renderBoard[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Выберите клавишу для иконки", "Pick a key for the PNG icon", "Elige una tecla"))
                .setView(body)
                .setNeutralButton(I18n.tr("Ввести вручную…", "Type label…", "Escribir…"), (d, w) -> showManualIconRuleDialog())
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .create();
        dialogRef[0] = dialog;
        dialog.show();
    }

    private void showManualIconRuleDialog() {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(12), dp(18), dp(6));

        EditText et = new EditText(activity);
        et.setSingleLine(true);
        et.setHint("En / Ru");
        et.setText("En / Ru");
        body.addView(et);

        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Правило вручную (подпись → PNG)", "Manual rule (label → PNG)", "Regla manual"))
                .setView(body)
                .setPositiveButton(I18n.tr("Выбрать PNG", "Pick PNG", "Elegir PNG"), (d, w) -> {
                    String val = et.getText().toString().trim();
                    if (val.isEmpty()) val = "En / Ru";
                    pendingIconRuleLabel = val;
                    startPickLangIcon();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void startPickLangIcon() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            activity.startActivityForResult(intent, REQUEST_PICK_LANG_ICON);
        } catch (Throwable t) {
            Toast.makeText(activity, I18n.tr("Не удалось открыть выбор картинки: ", "Image picker error: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startImport() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            activity.startActivityForResult(intent, REQUEST_IMPORT_THEME);
        } catch (Throwable t) {
            Toast.makeText(activity, I18n.tr("Не удалось открыть выбор файла: ", "File picker error: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startExport() {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "style.json");
            activity.startActivityForResult(intent, REQUEST_EXPORT_THEME);
        } catch (Throwable t) {
            Toast.makeText(activity, I18n.tr("Не удалось открыть сохранение: ", "Save dialog error: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQUEST_IMPORT_THEME) {
            new Thread(() -> {
                byte[] bytes = readUriBytes(uri);
                ImportedThemePayload payload = extractThemePayload(bytes);
                if (payload == null || payload.styleJson == null || !ThemeStudioEngine.isValidStyleJson(payload.styleJson)) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Неверный файл темы: нужен style.json или .zip с style.json",
                                    "Invalid theme file: expected style.json or a .zip containing style.json",
                                    "Archivo inválido"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                ThemeStudioRuntime.clearCustomAssets(activity);
                boolean ok = ThemeStudioRuntime.saveCustomStyle(activity, payload.styleJson);
                int assetCount = 0;
                if (ok && !payload.assets.isEmpty()) {
                    for (Map.Entry<String, byte[]> e : payload.assets.entrySet()) {
                        if (ThemeStudioRuntime.saveCustomThemeAsset(activity, e.getKey(), e.getValue())) {
                            assetCount++;
                        }
                    }
                }
                final int savedAssets = assetCount;
                activity.runOnUiThread(() -> {
                    if (ok) {
                        config.enabled = true;
                        enabledSwitch.setChecked(true);
                        ThemeStudioRuntime.saveConfig(activity, config);
                        dirty = false;
                        updateStatusBadge();
                        renderCurrentTab();
                        String name = ThemeStudioEngine.extractThemeName(payload.styleJson, "Custom");
                        String msg = savedAssets > 0
                                ? I18n.tr("Импортирована тема: " + name + " (текстур: " + savedAssets + "). Перезапустите клавиатуру.",
                                "Imported theme: " + name + " (assets: " + savedAssets + "). Reopen keyboard.",
                                "Tema importado: " + name)
                                : I18n.tr("Импортирована тема: " + name + ". Переоткройте клавиатуру.",
                                "Imported theme: " + name + ". Reopen keyboard.",
                                "Tema importado: " + name);
                        Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                    }
                });
            }).start();
        } else if (requestCode == REQUEST_PICK_LANG_ICON) {
            final String targetLabel = pendingIconRuleLabel != null ? pendingIconRuleLabel : "En / Ru";
            new Thread(() -> {
                byte[] bytes = readUriBytes(uri);
                boolean ok = ThemeStudioRuntime.addKeyIconRule(activity, targetLabel, bytes);
                activity.runOnUiThread(() -> {
                    if (ok) {
                        config.enabled = true;
                        enabledSwitch.setChecked(true);
                        ThemeStudioRuntime.saveConfig(activity, config);
                        dirty = false;
                        updateStatusBadge();
                        renderPreview();
                        renderCurrentTab();
                        Toast.makeText(activity,
                                I18n.tr("Иконка сохранена для «" + targetLabel + "». Переоткройте клавиатуру.",
                                        "Icon saved for \"" + targetLabel + "\". Reopen the keyboard.",
                                        "Icono guardado."),
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(activity,
                                I18n.tr("Не удалось прочитать картинку (нужен PNG/WebP/JPG до 4 МБ)",
                                        "Could not decode image (expected PNG/WebP/JPG up to 4 MB)",
                                        "Imagen inválida"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }).start();
        } else if (requestCode == REQUEST_EXPORT_THEME) {
            new Thread(() -> {
                String json = ThemeStudioRuntime.buildExportStyleJson(activity, config);
                try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IllegalStateException("OutputStream is null");
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Тема экспортирована (style.json)", "Theme exported (style.json)", "Tema exportado"),
                            Toast.LENGTH_LONG).show());
                } catch (Throwable t) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Ошибка экспорта: ", "Export error: ", "Error: ") + t.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }).start();
        }
    }

    private static final class ImportedThemePayload {
        final String styleJson;
        final Map<String, byte[]> assets;

        ImportedThemePayload(String styleJson, Map<String, byte[]> assets) {
            this.styleJson = styleJson;
            this.assets = assets;
        }
    }

    private static ImportedThemePayload extractThemePayload(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return null;
        if (bytes.length >= 4 && bytes[0] == 0x50 && bytes[1] == 0x4B && bytes[2] == 0x03 && bytes[3] == 0x04) {
            String styleJson = null;
            String stylePrefix = "";
            Map<String, byte[]> rawEntries = new LinkedHashMap<>();
            try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                ZipEntry e;
                while ((e = zis.getNextEntry()) != null) {
                    String name = e.getName();
                    if (!e.isDirectory() && name != null && !name.contains("__MACOSX")) {
                        String norm = name.replace('\\', '/');
                        String lower = norm.toLowerCase(Locale.US);
                        if (lower.endsWith("style.json") && styleJson == null) {
                            byte[] payload = readStream(zis, 2 * 1024 * 1024);
                            if (payload != null) {
                                styleJson = new String(payload, StandardCharsets.UTF_8);
                                int slash = norm.lastIndexOf('/');
                                stylePrefix = slash >= 0 ? norm.substring(0, slash + 1) : "";
                            }
                        } else if (lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".jpg")) {
                            byte[] payload = readStream(zis, 4 * 1024 * 1024);
                            if (payload != null) {
                                rawEntries.put(norm, payload);
                            }
                        }
                    }
                    zis.closeEntry();
                }
            } catch (Throwable ignored) {
                return null;
            }
            if (styleJson == null) return null;
            Map<String, byte[]> relativeAssets = new LinkedHashMap<>();
            for (Map.Entry<String, byte[]> entry : rawEntries.entrySet()) {
                String k = entry.getKey();
                if (!stylePrefix.isEmpty() && k.startsWith(stylePrefix)) {
                    k = k.substring(stylePrefix.length());
                }
                relativeAssets.put(k, entry.getValue());
            }
            return new ImportedThemePayload(styleJson, relativeAssets);
        }
        return new ImportedThemePayload(new String(bytes, StandardCharsets.UTF_8), new LinkedHashMap<>());
    }

    private byte[] readUriBytes(Uri uri) {
        try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            return readStream(in, 4 * 1024 * 1024);
        } catch (Throwable t) {
            return null;
        }
    }

    private static byte[] readStream(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0, n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    // ---- UI helpers ----

    private interface IntConsumer {
        void accept(int value);
    }

    private interface ColorConsumer {
        void accept(Integer argbOrNull);
    }

    private interface CardBuilder {
        void build(LinearLayout card);
    }

    private View sectionCard(String title, CardBuilder builder) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(roundRect(
                isSystemDark() ? 0xFF1C1D22 : 0xFFFFFFFF,
                dp(14), dp(1), isSystemDark() ? 0xFF2B2D36 : 0xFFE2E6EC));
        TextView hdr = label(title, 14, android.R.attr.colorAccent);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setPadding(0, 0, 0, dp(10));
        card.addView(hdr);
        builder.build(card);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(lp);
        return card;
    }

    private View intSlider(String title, int min, int max, int step, int current, String fmt, IntConsumer onChange) {
        return intSlider(title, min, max, step, current, fmt, 1f, onChange);
    }

    private View intSlider(String title, int min, int max, int step, int current, String fmt, float divisor, IntConsumer onChange) {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, dp(4), 0, dp(8));

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.addView(label(title, 13, android.R.attr.textColorPrimary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valTv = label(formatSlider(fmt, current, divisor), 13, android.R.attr.textColorSecondary);
        top.addView(valTv);
        wrap.addView(top);

        SeekBar sb = new SeekBar(activity);
        sb.setMax((max - min) / step);
        sb.setProgress(Math.max(0, Math.min(sb.getMax(), (current - min) / step)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress * step;
                valTv.setText(formatSlider(fmt, v, divisor));
                if (fromUser) onChange.accept(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        wrap.addView(sb);
        return wrap;
    }

    private static String formatSlider(String fmt, int v, float divisor) {
        return divisor == 1f
                ? String.format(Locale.US, fmt, v)
                : String.format(Locale.US, fmt, v / divisor);
    }

    private View triStateSelector(String title, int current, IntConsumer onSelect) {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, dp(6), 0, dp(4));
        wrap.addView(label(title, 13, android.R.attr.textColorPrimary));

        LinearLayout seg = new LinearLayout(activity);
        seg.setOrientation(LinearLayout.HORIZONTAL);
        seg.setPadding(0, dp(6), 0, 0);

        int[] vals = {ThemeStudioEngine.DEFAULT_MODE, ThemeStudioEngine.OFF, ThemeStudioEngine.ON};
        String[] labels = {
                I18n.tr("По теме", "Default", "Tema"),
                I18n.tr("Выкл", "Off", "No"),
                I18n.tr("Вкл", "On", "Sí")
        };
        int accent = themeColor(android.R.attr.colorAccent);
        for (int i = 0; i < 3; i++) {
            final int v = vals[i];
            boolean sel = (current == v);
            TextView chip = new TextView(activity);
            chip.setText(labels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? Color.WHITE : themeColor(android.R.attr.textColorPrimary));
            chip.setPadding(dp(8), dp(7), dp(8), dp(7));
            chip.setBackground(roundRect(sel ? accent : (isSystemDark() ? 0xFF2B2D36 : 0xFFEAECEF), dp(10), 0, 0));
            chip.setOnClickListener(view -> {
                onSelect.accept(v);
                renderCurrentTab();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            seg.addView(chip, lp);
        }
        wrap.addView(seg);
        return wrap;
    }

    private View alignSelector() {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, dp(4), 0, dp(8));
        wrap.addView(label(I18n.tr("Выравнивание допсимволов", "Hint alignment", "Alineación"), 13, android.R.attr.textColorPrimary));

        LinearLayout seg = new LinearLayout(activity);
        seg.setOrientation(LinearLayout.HORIZONTAL);
        seg.setPadding(0, dp(6), 0, 0);

        String[] vals = {"", "RIGHT", "CENTER"};
        String[] labels = {
                I18n.tr("По теме", "Default", "Tema"),
                I18n.tr("Справа", "Right", "Derecha"),
                I18n.tr("По центру", "Center", "Centro")
        };
        int accent = themeColor(android.R.attr.colorAccent);
        for (int i = 0; i < 3; i++) {
            final String v = vals[i];
            boolean sel = v.equals(config.secondaryAlign != null ? config.secondaryAlign : "");
            TextView chip = new TextView(activity);
            chip.setText(labels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? Color.WHITE : themeColor(android.R.attr.textColorPrimary));
            chip.setPadding(dp(8), dp(7), dp(8), dp(7));
            chip.setBackground(roundRect(sel ? accent : (isSystemDark() ? 0xFF2B2D36 : 0xFFEAECEF), dp(10), 0, 0));
            chip.setOnClickListener(view -> {
                config.secondaryAlign = v;
                config.enabled = true;
                enabledSwitch.setChecked(true);
                markDirty();
                renderPreview();
                renderCurrentTab();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(i == 0 ? 0 : dp(4), 0, 0, 0);
            seg.addView(chip, lp);
        }
        wrap.addView(seg);
        return wrap;
    }

    private View colorRow(String title, Integer current, ColorConsumer onChange) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        View swatch = new View(activity);
        swatch.setBackground(roundRect(
                current != null ? current : (isSystemDark() ? 0xFF333640 : 0xFFDDDDDD),
                dp(8), dp(1), isSystemDark() ? 0xFF555966 : 0xFF999999));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(28), dp(28));
        slp.setMargins(0, 0, dp(12), 0);
        row.addView(swatch, slp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.addView(label(title, 14, android.R.attr.textColorPrimary));
        textCol.addView(label(
                current != null ? ThemeStudioEngine.formatHex(current) : I18n.tr("По теме", "Theme default", "Por defecto"),
                12, android.R.attr.textColorSecondary));
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView editHint = label(I18n.tr("Изменить", "Edit", "Editar"), 12, android.R.attr.colorAccent);
        row.addView(editHint);
        row.setOnClickListener(v -> showColorDialog(title, current, onChange));
        return row;
    }

    private void showColorDialog(String title, Integer current, ColorConsumer onChange) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(12), dp(18), dp(6));

        View liveBar = new View(activity);
        liveBar.setBackground(roundRect(current != null ? current : 0xFF1A73E8, dp(8), dp(1), 0xFF888888));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32));
        barLp.setMargins(0, 0, 0, dp(12));
        body.addView(liveBar, barLp);

        EditText hexEt = new EditText(activity);
        hexEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexEt.setHint("#RRGGBB / #AARRGGBB");
        hexEt.setText(current != null ? ThemeStudioEngine.formatHex(current) : "");
        hexEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Integer parsed = ThemeStudioEngine.parseHexColor(s.toString());
                if (parsed != null) {
                    liveBar.setBackground(roundRect(parsed, dp(8), dp(1), 0xFF888888));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        body.addView(hexEt);

        // 2 rows of 6 preset swatches
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, dp(10), 0, 0);
            for (int c = 0; c < 6; c++) {
                final int preset = COLOR_PRESETS[r * 6 + c];
                View chip = new View(activity);
                chip.setBackground(roundRect(preset, dp(8), dp(1), 0xFF777777));
                chip.setOnClickListener(v -> hexEt.setText(ThemeStudioEngine.formatHex(preset)));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(32), 1f);
                clp.setMargins(c == 0 ? 0 : dp(6), 0, 0, 0);
                row.addView(chip, clp);
            }
            body.addView(row, rlp);
        }

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(body)
                .setPositiveButton(I18n.tr("Готово", "Apply", "Aplicar"), (d, w) -> {
                    String txt = hexEt.getText().toString().trim();
                    if (txt.isEmpty()) {
                        onChange.accept(null);
                    } else {
                        Integer parsed = ThemeStudioEngine.parseHexColor(txt);
                        if (parsed != null) {
                            onChange.accept(parsed);
                        } else {
                            Toast.makeText(activity,
                                    I18n.tr("Неверный HEX-цвет", "Invalid HEX color", "Color inválido"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNeutralButton(I18n.tr("По теме", "Default", "Por defecto"), (d, w) -> onChange.accept(null))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private Button presetBtn(String text, Runnable action) {
        Button b = pillButton(text);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private Button fullWidthButton(String text) {
        Button b = pillButton(text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        lp.setMargins(0, 0, 0, dp(8));
        b.setLayoutParams(lp);
        return b;
    }

    private Button pillButton(String text) {
        Button b = new Button(activity);
        b.setText(text);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ModUiStyle.styleSecondaryButton(b, activity, 12);
        b.setPadding(dp(12), dp(6), dp(12), dp(6));
        return b;
    }

    private LinearLayout.LayoutParams equalLp(int marginRight) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        lp.setMargins(0, 0, marginRight, 0);
        return lp;
    }

    private GradientDrawable roundRect(int fill, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) d.setStroke(strokeWidthPx, strokeColor);
        return d;
    }

    private TextView label(String text, int sp, int colorAttr) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(themeColor(colorAttr));
        return view;
    }

    private int themeColor(int attr) {
        TypedValue value = new TypedValue();
        activity.getTheme().resolveAttribute(attr, value, true);
        if (value.resourceId != 0) {
            return activity.getResources().getColor(value.resourceId, activity.getTheme());
        }
        return value.data;
    }

    private boolean isSystemDark() {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int applyOpacity(int argb, int opacityPercent) {
        int clamped = Math.max(0, Math.min(100, opacityPercent));
        int alpha = Math.round(((argb >>> 24) & 0xFF) * (clamped / 100f));
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private int dpFloat(float value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
