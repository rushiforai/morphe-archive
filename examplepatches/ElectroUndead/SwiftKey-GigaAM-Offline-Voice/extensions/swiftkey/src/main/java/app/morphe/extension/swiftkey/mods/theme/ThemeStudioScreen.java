package app.morphe.extension.swiftkey.mods.theme;

import app.morphe.extension.swiftkey.mods.settings.ModJournal;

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
    public static final String EXTRA_INITIAL_TAB = "app.morphe.swiftkey.THEME_STUDIO_TAB";

    private static final int REQUEST_IMPORT_THEME = 0x5453;
    private static final int REQUEST_EXPORT_THEME = 0x5454;
    private static final int REQUEST_EXPORT_THEME_ZIP = 0x5456;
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

    public static void notifyActiveLayoutChanged() {
        ThemeStudioScreen s = activeScreen.get();
        if (s != null && s.activity != null && !s.activity.isFinishing()) {
            Runnable task = () -> {
                if (!s.renderingPreview && s.previewPage == 0 && !s.liveKeyboardMode) s.renderPreview();
            };
            if (s.previewHost != null) s.previewHost.post(task);
            else s.activity.runOnUiThread(task);
        }
    }

    private final Activity activity;
    private ThemeStudioEngine.ThemeConfig config;
    private ThemeStudioEngine.ThemeConfig previewConfig;
    private int currentTab = TAB_FONT;
    private boolean darkPreview = true;
    private boolean simulatePressed = false;
    private static final int NUMBER_PAD_PAGE = 3;
    private int previewPage;
    private boolean multiSelectMode = false;
    private boolean liveKeyboardMode = false;
    private boolean previewCollapsed = false;
    private boolean fontAdvancedExpanded = false;
    private Boolean filesIconsExpanded = null;
    private boolean renderingPreview = false;
    private TextView modePreviewBtn;
    private TextView modeLiveBtn;
    private TextView collapsePreviewBtn;
    private LinearLayout testRow;
    private MirrorKeyboardView activeMirrorView;
    private int activeMirrorPage = -1;
    private final Runnable mirrorRefreshRunnable = this::refreshLiveMirror;
    private final java.util.LinkedHashSet<String> selectedKeys = new java.util.LinkedHashSet<>();
    private TextView multiEditChip;
    private TextView multiImageChip;
    private boolean dirty = false;
    private String pendingIconRuleLabel = "En / Ru";
    private java.util.List<String> pendingIconRuleTargets = null;
    private Boolean pendingIconAsBackground = null;
    private boolean replacingIcon;

    private LinearLayout previewHost;
    private EditText testInput;
    private LinearLayout tabsRow;
    private LinearLayout controlsHost;
    private TextView activeThemeTv;
    private TextView statusBadge;
    private TextView themeLimitsBanner;
    private TextView toggleLabelTv;
    private Switch enabledSwitch;
    private Button saveBtn;

    private ThemeStudioScreen(Activity activity) {
        this.activity = activity;
    }

    public static Intent intent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_THEME_STUDIO, true);
    }

    public static Intent intent(Context context, int initialTab) {
        return intent(context).putExtra(EXTRA_INITIAL_TAB, initialTab);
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
        ThemeStudioRuntime.selectActiveThemeOnOpen(activity);
        config = ThemeStudioRuntime.loadConfig(activity);
        int requestedTab = activity.getIntent() != null
                ? activity.getIntent().getIntExtra(EXTRA_INITIAL_TAB, -1) : -1;
        if (requestedTab >= 0 && requestedTab <= 4) {
            currentTab = requestedTab;
        }
        resetHistory();

        int nightMask = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        darkPreview = (nightMask == Configuration.UI_MODE_NIGHT_YES);
        boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        // Unified compact top bar: ← | Theme Name ▾ / status | ⚠ | Switch | ↺ | ✓
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(6), dp(4), dp(8), dp(4));

        TextView backBtn = new TextView(activity);
        backBtn.setText("←");
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        backBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backBtn.setTextColor(themeColor(android.R.attr.textColorPrimary));
        backBtn.setContentDescription(I18n.tr("Назад", "Back", "Atrás"));
        backBtn.setOnClickListener(v -> activity.finish());
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setPadding(dp(4), dp(2), dp(6), dp(2));
        titleCol.setOnClickListener(v -> showThemePickerDialog());
        activeThemeTv = label(currentThemeLabel(), 13, android.R.attr.textColorPrimary);
        activeThemeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        activeThemeTv.setTypeface(Typeface.DEFAULT_BOLD);
        activeThemeTv.setSingleLine(true);
        activeThemeTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleCol.addView(activeThemeTv);
        statusBadge = label("", 10, android.R.attr.textColorSecondary);
        statusBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        statusBadge.setSingleLine(true);
        statusBadge.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleCol.addView(statusBadge);
        topBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        themeLimitsBanner = new TextView(activity);
        themeLimitsBanner.setText("⚠");
        themeLimitsBanner.setContentDescription(I18n.tr("Проверка темы", "Theme check", "Comprobación del tema"));
        themeLimitsBanner.setGravity(Gravity.CENTER);
        themeLimitsBanner.setIncludeFontPadding(false);
        themeLimitsBanner.setPadding(0, 0, 0, 0);
        themeLimitsBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        themeLimitsBanner.setBackground(roundRect(
                isSystemDark() ? 0xFF3A2D16 : 0xFFFFF3CD,
                dp(10), dp(1), isSystemDark() ? 0xFF7D5D26 : 0xFFE5BA5D));
        themeLimitsBanner.setTextColor(isSystemDark() ? 0xFFFFDF9E : 0xFF7A5200);
        themeLimitsBanner.setOnClickListener(v -> showThemeLimitsDialog());
        themeLimitsBanner.setVisibility(View.GONE);
        LinearLayout.LayoutParams tlbLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        tlbLp.setMargins(0, 0, dp(4), 0);
        topBar.addView(themeLimitsBanner, tlbLp);

        toggleLabelTv = null;
        enabledSwitch = new Switch(activity);
        enabledSwitch.setChecked(config.enabled);
        enabledSwitch.setOnCheckedChangeListener((btn, checked) -> {
            config.enabled = checked;
            selectedPalette = null;
            markDirty();
            ThemeStudioRuntime.applyLivePreview(config, true);
            renderPreview();
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins(0, 0, dp(4), 0);
        topBar.addView(enabledSwitch, swLp);

        TextView resetBtn = new TextView(activity);
        resetBtn.setText("↺");
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setIncludeFontPadding(false);
        resetBtn.setPadding(0, 0, 0, 0);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setTextColor(themeColor(android.R.attr.textColorPrimary));
        resetBtn.setContentDescription(I18n.tr("Сбросить", "Reset", "Restablecer"));
        resetBtn.setBackground(roundRect(
                isSystemDark() ? 0xFF262832 : 0xFFEAECEF,
                dp(10), dp(1), isSystemDark() ? 0xFF3A3D4A : 0xFFD0D7DE));
        resetBtn.setOnClickListener(v -> confirmReset());
        LinearLayout.LayoutParams rstLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        rstLp.setMargins(0, 0, dp(4), 0);
        topBar.addView(resetBtn, rstLp);

        saveBtn = pillButton("✓");
        saveBtn.setContentDescription(I18n.tr("Сохранить и применить", "Save & Apply", "Guardar y aplicar"));
        ModUiStyle.stylePrimaryButton(saveBtn, activity, 10);
        saveBtn.setIncludeFontPadding(false);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        saveBtn.setMinWidth(0);
        saveBtn.setMinimumWidth(0);
        saveBtn.setMinHeight(0);
        saveBtn.setMinimumHeight(0);
        saveBtn.setPadding(0, 0, 0, 0);
        saveBtn.setOnClickListener(v -> saveAndApply());
        topBar.addView(saveBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Mode toggle: Preview (for key tap & multi-select) vs Live keyboard (100% native SwiftKey render) + collapse toggle
        LinearLayout modeRow = new LinearLayout(activity);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        modeRow.setPadding(dp(10), dp(1), dp(10), dp(2));
        modePreviewBtn = new TextView(activity);
        modePreviewBtn.setText(I18n.tr("Превью", "Preview", "Vista previa"));
        modePreviewBtn.setSingleLine(true);
        modePreviewBtn.setGravity(Gravity.CENTER);
        modePreviewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        modePreviewBtn.setPadding(dp(8), dp(4), dp(8), dp(4));
        modePreviewBtn.setOnClickListener(v -> setLiveKeyboardMode(false));

        modeLiveBtn = new TextView(activity);
        modeLiveBtn.setText(I18n.tr("Живая клавиатура", "Live keyboard", "Teclado real"));
        modeLiveBtn.setSingleLine(true);
        modeLiveBtn.setGravity(Gravity.CENTER);
        modeLiveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        modeLiveBtn.setPadding(dp(8), dp(4), dp(8), dp(4));
        modeLiveBtn.setOnClickListener(v -> setLiveKeyboardMode(true));

        collapsePreviewBtn = new TextView(activity);
        collapsePreviewBtn.setSingleLine(true);
        collapsePreviewBtn.setGravity(Gravity.CENTER);
        collapsePreviewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        collapsePreviewBtn.setTypeface(Typeface.DEFAULT_BOLD);
        collapsePreviewBtn.setPadding(dp(10), dp(4), dp(10), dp(4));
        collapsePreviewBtn.setOnClickListener(v -> togglePreviewCollapsed());

        LinearLayout.LayoutParams mpLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mpLp.setMargins(0, 0, dp(4), 0);
        LinearLayout.LayoutParams mlLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mlLp.setMargins(dp(4), 0, dp(4), 0);
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        modeRow.addView(modePreviewBtn, mpLp);
        modeRow.addView(modeLiveBtn, mlLp);
        modeRow.addView(collapsePreviewBtn, cpLp);
        updateModeToggleUi();

        // Pinned live keyboard preview
        previewHost = new LinearLayout(activity);
        previewHost.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.setMargins(dp(10), dp(2), dp(10), dp(4));

        // Live test input bar (visible only in Live keyboard mode so Preview leaves more room for controls)
        testRow = new LinearLayout(activity);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        testRow.setGravity(Gravity.CENTER_VERTICAL);
        testRow.setPadding(dp(10), dp(4), dp(6), dp(4));
        testRow.setBackground(roundRect(
                isSystemDark() ? 0xFF1C1D22 : 0xFFFFFFFF,
                dp(12), dp(1), isSystemDark() ? 0xFF2B2D36 : 0xFFDCE1E8));
        testInput = new EditText(activity);
        if (Build.VERSION.SDK_INT >= 26) {
            testInput.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }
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
        testRowLp.setMargins(dp(10), 0, dp(10), dp(6));
        testRow.setVisibility(liveKeyboardMode ? View.VISIBLE : View.GONE);

        // Category tabs (sized so all 5 tabs fit cleanly on a 1080p screen without scrolling)
        HorizontalScrollView tabsScroll = new HorizontalScrollView(activity);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        tabsScroll.setFillViewport(true);
        tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_VERTICAL);
        tabsRow.setPadding(dp(10), dp(0), dp(10), dp(4));
        tabsScroll.addView(tabsRow);

        // Scrollable controls container
        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        controlsHost = new LinearLayout(activity);
        controlsHost.setOrientation(LinearLayout.VERTICAL);
        controlsHost.setPadding(dp(12), dp(4), dp(12), dp(16));
        scroll.addView(controlsHost);

        if (isLandscape) {
            LinearLayout split = new LinearLayout(activity);
            split.setOrientation(LinearLayout.HORIZONTAL);

            ScrollView leftScroll = new ScrollView(activity);
            leftScroll.setFillViewport(true);
            LinearLayout leftCol = new LinearLayout(activity);
            leftCol.setOrientation(LinearLayout.VERTICAL);
            leftCol.addView(modeRow);
            leftCol.addView(previewHost, previewLp);
            leftCol.addView(testRow, testRowLp);
            leftScroll.addView(leftCol);
            split.addView(leftScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.48f));

            LinearLayout rightCol = new LinearLayout(activity);
            rightCol.setOrientation(LinearLayout.VERTICAL);
            rightCol.addView(tabsScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            rightCol.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            split.addView(rightCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.52f));

            root.addView(split, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            root.addView(modeRow);
            root.addView(previewHost, previewLp);
            root.addView(testRow, testRowLp);
            root.addView(tabsScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        // Insets handling (Android 15+ edge-to-edge) — no sticky bottom bar for maximum workspace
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
            scroll.setPadding(0, 0, 0, bottom);
            return insets;
        });

        activity.setContentView(root);
        ThemeStudioRuntime.setMirrorListener(this::scheduleMirrorRefresh);
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                ThemeStudioRuntime.setMirrorListener(ThemeStudioScreen.this::scheduleMirrorRefresh);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ThemeStudioRuntime.setMirrorListener(null);
                if (previewHost != null) previewHost.removeCallbacks(mirrorRefreshRunnable);
                if (previewPage != 0 && ThemeStudioRuntime.canSwitchKeyboardPage()) {
                    ThemeStudioRuntime.previewKeyboardPage(0);
                }
                ThemeStudioRuntime.endThemePreview();
            }
        });
        root.requestApplyInsets();

        updateStatusBadge();
        renderTabs();
        root.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                renderPreview();
                renderCurrentTab();
            }
        });
    }

    private String currentThemeLabel() {
        if (ThemeStudioRuntime.hasCustomStyle(activity) && (config == null || config.enabled)) {
            return I18n.tr("Импортированная: ", "Imported: ", "Importado: ")
                    + ThemeStudioRuntime.getCustomStyleName(activity);
        }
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
                    ThemeStudioRuntime.tryOnTheme(chosen);
                    config = ThemeStudioRuntime.loadConfig(activity);
                    resetHistory();
                    saved = snapshot = state();
                    dirty = false;
                    selectedPalette = null;
                    selectedPaletteThemeId = null;
                    sourceStyle = null;
                    previewStyle = null;
                    drawables = null;
                    activeMirrorView = null;
                    activeMirrorPage = -1;
                    restoring = true;
                    enabledSwitch.setChecked(config.enabled);
                    restoring = false;
                    updateStatusBadge();
                    renderPreview();
                    renderCurrentTab();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void updateStatusBadge() {
        if (activeThemeTv != null) {
            String rawName = currentThemeLabel();
            if (rawName != null) {
                rawName = rawName.replaceFirst("^(Тема: |Theme: |Tema: |Импортированная: |Imported: |Importado: )", "");
            }
            activeThemeTv.setText((rawName != null ? rawName : "") + " ▾");
        }
        if (toggleLabelTv != null) {
            boolean isGlobal = ThemeStudioRuntime.GLOBAL_THEME_ID.equals(
                    ThemeStudioRuntime.getSelectedThemeId(activity));
            toggleLabelTv.setText(isGlobal
                    ? I18n.tr("Применять правки ко всем темам", "Apply edits to all themes", "Aplicar cambios a todos los temas")
                    : I18n.tr("Применять правки к этой теме", "Apply edits to this theme", "Aplicar cambios a este tema"));
        }
        String state = config.enabled
                ? I18n.tr("Правки вкл", "Edits on", "Activado")
                : I18n.tr("Правки выкл", "Edits off", "Desactivado");
        String dirtyStr = dirty
                ? I18n.tr(" · не сохр.", " · unsaved", " · sin guardar")
                : "";
        statusBadge.setText(state + dirtyStr);
        updateThemeLimitsBanner();
    }

    private String shortActiveThemeName(ThemeStudioEngine.ThemeCapabilities caps) {
        if (ThemeStudioRuntime.hasCustomStyle(activity) && (config == null || config.enabled)) {
            String customName = ThemeStudioRuntime.getCustomStyleName(activity);
            if (customName != null && !customName.trim().isEmpty()) return customName.trim();
        }
        String selId = ThemeStudioRuntime.getSelectedThemeId(activity);
        if (!ThemeStudioRuntime.GLOBAL_THEME_ID.equals(selId)) {
            for (ThemeStudioRuntime.ThemeSlot slot : ThemeStudioRuntime.listThemes(activity)) {
                if (selId.equals(slot.id) && slot.displayName != null && !slot.displayName.isEmpty()) {
                    return slot.displayName;
                }
            }
        }
        if (caps != null && caps.themeName != null && !caps.themeName.isEmpty()) return caps.themeName;
        String last = ThemeStudioRuntime.getLastThemeName();
        if (last != null && !last.trim().isEmpty()) return last.trim();
        return I18n.tr("текущая тема", "current theme", "tema actual");
    }

    private static String joinHumanList(java.util.List<String> items) {
        if (items == null || items.isEmpty()) return "";
        if (items.size() == 1) return items.get(0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(i == items.size() - 1
                        ? I18n.tr(" и ", " and ", " y ")
                        : ", ");
            }
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static java.util.List<String> lockedSurfaceNames(ThemeStudioEngine.ThemeCapabilities caps,
                                                             boolean includeImages, boolean includeGradients,
                                                             boolean compact) {
        java.util.List<String> out = new java.util.ArrayList<>();
        boolean bg = (includeImages && caps.bgImage) || (includeGradients && caps.bgGradient);
        boolean key = (includeImages && caps.keyBgImage) || (includeGradients && caps.keyBgGradient);
        boolean func = (includeImages && caps.funcKeyBgImage) || (includeGradients && caps.funcKeyBgGradient);
        boolean prs = (includeImages && caps.pressedImage) || (includeGradients && caps.pressedGradient);
        boolean tb = (includeImages && caps.toolbarImage) || (includeGradients && caps.toolbarGradient);
        if (bg) out.add(compact
                ? I18n.tr("фон клавиатуры", "background", "el fondo")
                : I18n.tr("фон клавиатуры", "keyboard background", "fondo del teclado"));
        if (compact && key && func) {
            out.add(I18n.tr("клавиши", "keys", "las teclas"));
        } else {
            if (key) out.add(compact
                    ? I18n.tr("обычные клавиши", "letter keys", "teclas normales")
                    : I18n.tr("цвет клавиш", "key background", "fondo de teclas"));
            if (func) out.add(compact
                    ? I18n.tr("функц. клавиши", "function keys", "teclas de función")
                    : I18n.tr("функциональные клавиши", "function keys", "teclas de función"));
        }
        if (prs) out.add(I18n.tr("цвет при нажатии", "pressed key color", "color al pulsar"));
        if (tb) out.add(I18n.tr("панель инструментов", "toolbar", "barra de herramientas"));
        return out;
    }

    private static String ruAssignedPhrase(java.util.List<String> items, boolean isGradient) {
        String joined = joinHumanList(items);
        if (items.size() == 1) {
            String only = items.get(0);
            if ("панель инструментов".equals(only)) {
                return joined + (isGradient ? " задана градиентом" : " задана картинкой");
            }
            if ("фон клавиатуры".equals(only) || "цвет при нажатии".equals(only) || "цвет клавиш".equals(only)) {
                return joined + (isGradient ? " задан градиентом" : " задан картинкой");
            }
        }
        return joined + (isGradient ? " заданы градиентом" : " заданы картинками");
    }

    private static java.util.List<String> missingColorNames(ThemeStudioEngine.ThemeCapabilities caps) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (!caps.supportsBackground) out.add(I18n.tr("фон клавиатуры", "keyboard background", "fondo del teclado"));
        if (!caps.supportsKeyBg) out.add(I18n.tr("цвет клавиш", "key background", "fondo de teclas"));
        if (!caps.supportsFuncKeyBg) out.add(I18n.tr("функциональные клавиши", "function keys", "teclas de función"));
        if (!caps.supportsPressed) out.add(I18n.tr("цвет при нажатии", "pressed color", "color al pulsar"));
        if (!caps.supportsToolbar) out.add(I18n.tr("панель инструментов", "toolbar background", "fondo de barra"));
        if (!caps.supportsText) out.add(I18n.tr("основной текст", "main text", "texto principal"));
        if (!caps.supportsSecondaryText) out.add(I18n.tr("цвет допсимволов", "secondary hints color", "color de pistas"));
        if (!caps.supportsAccent) out.add(I18n.tr("акцент", "accent", "acento"));
        if (!caps.supportsSpacebarBrand) out.add(I18n.tr("подпись на пробеле", "spacebar branding", "marca en espacio"));
        return out;
    }

    private static java.util.List<String> unlockedColorNames(ThemeStudioEngine.ThemeCapabilities caps, boolean flatOn) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (caps.supportsBackground && (flatOn || !caps.bgLocked())) {
            out.add(I18n.tr("фон клавиатуры", "background", "fondo"));
        }
        if (caps.supportsKeyBg && (flatOn || !caps.keyBgLocked())) {
            out.add(I18n.tr("клавиши", "keys", "teclas"));
        }
        if (caps.supportsFuncKeyBg && (flatOn || !caps.funcKeyBgLocked())) {
            out.add(I18n.tr("функц. клавиши", "function keys", "teclas de función"));
        }
        if (caps.supportsPressed && (flatOn || !caps.pressedLocked())) {
            out.add(I18n.tr("нажатие", "pressed state", "pulsación"));
        }
        if (caps.supportsToolbar && (flatOn || !caps.toolbarLocked())) {
            out.add(I18n.tr("панель инструментов", "toolbar", "barra"));
        }
        if (caps.supportsText) out.add(I18n.tr("основной текст", "main text", "texto principal"));
        if (caps.supportsSecondaryText) out.add(I18n.tr("допсимволы", "hints", "pistas"));
        if (caps.supportsAccent) out.add(I18n.tr("акцент", "accent", "acento"));
        if (caps.supportsSpacebarBrand) out.add(I18n.tr("подпись на пробеле", "spacebar brand", "marca en espacio"));
        return out;
    }

    private void updateThemeLimitsBanner() {
        if (themeLimitsBanner == null) return;
        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioRuntime.inspectSelectedTheme(activity);
        boolean flatOn = config != null && config.forceFlatColors;
        if (caps == null || !caps.hasLimitations(flatOn)) {
            themeLimitsBanner.setVisibility(View.GONE);
            return;
        }
        themeLimitsBanner.setText("⚠");
        themeLimitsBanner.setVisibility(View.VISIBLE);
    }

    private void showThemeLimitsDialog() {
        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioRuntime.inspectSelectedTheme(activity);
        boolean flatOn = config != null && config.forceFlatColors;
        String name = shortActiveThemeName(caps);

        StringBuilder sb = new StringBuilder();
        sb.append(I18n.tr("Тема: «" + name + "».\n\n",
                "Theme: “" + name + "”.\n\n",
                "Tema: «" + name + "».\n\n"));

        if (caps == null || !caps.styleLoaded) {
            sb.append(I18n.tr("Файл стиля ещё не считан.\n"
                            + "Откройте клавиатуру один раз с этой темой — Студия проверит её элементы и покажет точный список доступных настроек.\n",
                    "The theme style file has not been read yet.\n"
                            + "Open the keyboard once with this theme so Studio can inspect its elements and list exact capabilities.\n",
                    "El archivo de estilo aún no se ha leído.\n"
                            + "Abre el teclado una vez con este tema para comprobar sus elementos.\n"));
        } else {
            java.util.List<String> imgList = lockedSurfaceNames(caps, true, false, false);
            java.util.List<String> gradList = lockedSurfaceNames(caps, false, true, false);
            java.util.List<String> missingList = missingColorNames(caps);

            StringBuilder lockedSb = new StringBuilder();
            if (!caps.hasPrimaryLayout) {
                lockedSb.append(I18n.tr("• Внутренние отступы (padding) и «Бесшовные клавиши»: в файле стиля нет секции клавиш.\n",
                        "• Inner padding and Seamless keys: keyboard_keys section is missing from style.json.\n",
                        "• Padding interior y Teclas sin bordes: falta la sección de teclas en style.json.\n"));
            }
            if (!caps.hasPalette) {
                lockedSb.append(I18n.tr("• Цвета палитры: в файле стиля нет таблицы цветов.\n",
                        "• Palette colors: color palette table is missing from style.json.\n",
                        "• Colores de paleta: falta la tabla de colores en style.json.\n"));
            }
            if (caps.isDynamicAdaptive) {
                lockedSb.append(I18n.tr("• Динамические цвета Android (Material You): система сама подбирает палитру под обои.\n",
                        "• Android dynamic colors (Material You): the system picks palette colors from your wallpaper.\n",
                        "• Colores dinámicos de Android (Material You): el sistema toma la paleta del fondo de pantalla.\n"));
            }
            if (!flatOn && !imgList.isEmpty()) {
                lockedSb.append(I18n.tr("• Заданы картинками: " + joinHumanList(imgList) + ". Включите «Однотонную заливку», чтобы менять их цвета.\n",
                        "• Drawn with images: " + joinHumanList(imgList) + ". Enable Solid fills to recolor them.\n",
                        "• Definidos con imágenes: " + joinHumanList(imgList) + ". Activa Relleno sólido para cambiar sus colores.\n"));
            }
            if (!flatOn && !gradList.isEmpty()) {
                lockedSb.append(I18n.tr("• Заданы градиентом: " + joinHumanList(gradList) + ". Включите «Однотонную заливку», чтобы менять их цвета.\n",
                        "• Drawn with gradients: " + joinHumanList(gradList) + ". Enable Solid fills to recolor them.\n",
                        "• Definidos con degradados: " + joinHumanList(gradList) + ". Activa Relleno sólido para cambiar sus colores.\n"));
            }
            if (!flatOn && caps.keyBgImage) {
                lockedSb.append(I18n.tr("• Внутренний отступ (padding) сдвигает только буквы внутри клавиши и не меняет рамку картинки. Для расстояния между клавишами используйте «Зазор между клавишами».\n",
                        "• Inner padding only shifts labels inside the key and does not change the image frame. Use Key gap to adjust spacing between keys.\n",
                        "• El padding interior solo mueve el texto dentro de la tecla. Usa Espacio entre teclas para el hueco entre teclas.\n"));
            }
            if (!missingList.isEmpty() && caps.hasPrimaryLayout) {
                lockedSb.append(I18n.tr("• Нет в файле этой темы: " + joinHumanList(missingList) + ".\n",
                        "• Not defined in this theme: " + joinHumanList(missingList) + ".\n",
                        "• No definidos en este tema: " + joinHumanList(missingList) + ".\n"));
            }

            if (lockedSb.length() > 0) {
                sb.append(I18n.tr("Недоступно сейчас:\n", "Unavailable right now:\n", "No disponible ahora:\n"));
                sb.append(lockedSb);
                sb.append("\n");
            }
        }

        sb.append(I18n.tr("Работает прямо сейчас:\n", "Works right now:\n", "Funciona ahora mismo:\n"));
        if (caps != null && caps.styleLoaded && caps.hasPalette) {
            java.util.List<String> workingColors = unlockedColorNames(caps, flatOn);
            if (!workingColors.isEmpty()) {
                sb.append(I18n.tr("• Цвета: " + joinHumanList(workingColors) + "\n",
                        "• Colors: " + joinHumanList(workingColors) + "\n",
                        "• Colores: " + joinHumanList(workingColors) + "\n"));
            }
        }
        if (caps != null && caps.styleLoaded && caps.hasPrimaryLayout) {
            if (!flatOn && caps.keyBgImage) {
                sb.append(I18n.tr("• «Бесшовные клавиши» (сохраняют текстуру и цвета клавиш)\n",
                        "• Seamless keys (preserves key textures and colors)\n",
                        "• Teclas sin bordes (conserva las texturas y colores de teclas)\n"));
            } else {
                sb.append(I18n.tr("• Внутренние отступы (padding) и «Бесшовные клавиши»\n",
                        "• Inner padding and Seamless keys\n",
                        "• Padding interior y Teclas sin bordes\n"));
            }
        }
        sb.append(I18n.tr("• Живой зазор между клавишами (вкладка «Отступы»)\n"
                        + "• Размер, жирность и сдвиг шрифта (общий и по отдельным клавишам)\n"
                        + "• Свои картинки на клавиши, режим «Фон + текст» и автоконтраст\n"
                        + "• Масштаб, сдвиг, прозрачность и скрытие подсказок",
                "• Live Key gap between keys (Spacing tab)\n"
                        + "• Font size, weight & offsets (global and per-key)\n"
                        + "• Custom key images, Bg + text mode & auto-contrast\n"
                        + "• Hint scale, offset, opacity & visibility",
                "• Espacio entre teclas en vivo (pestaña Espaciado)\n"
                        + "• Tamaño, grosor y desplazamiento de fuente\n"
                        + "• Imágenes propias en teclas y modo Fondo + texto\n"
                        + "• Escala, opacidad y visibilidad de pistas"));

        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Проверка темы", "Theme check", "Revisión del tema"))
                .setMessage(sb.toString())
                .setPositiveButton(I18n.tr("Понятно", "Got it", "Entendido"), null);
        if (caps != null && caps.styleLoaded && caps.hasLockedSurfaces() && !flatOn) {
            b.setNeutralButton(
                    I18n.tr("Включить однотонную заливку", "Enable solid fills", "Activar relleno sólido"),
                    (d, w) -> {
                        config.forceFlatColors = true;
                        onColorEdited();
                    });
        }
        b.show();
    }

    private final java.util.ArrayDeque<String> undo = new java.util.ArrayDeque<>();
    private final java.util.ArrayDeque<String> redo = new java.util.ArrayDeque<>();
    private String snapshot, saved;
    private boolean dragging, restoring;
    private boolean previewRenderScheduled;
    private long lastDragPreviewMs;
    private final Runnable deferredPreviewRunnable = () -> {
        previewRenderScheduled = false;
        lastDragPreviewMs = android.os.SystemClock.uptimeMillis();
        renderPreviewImmediate();
    };
    private TextView back, forward;

    private String state() {
        return ThemeStudioEngine.configToJson(config);
    }

    private void resetHistory() {
        undo.clear();
        redo.clear();
        saved = snapshot = state();
    }

    private void recordChange() {
        String next = state();
        if (next.equals(snapshot)) return;
        if (undo.size() >= 60) undo.removeFirst();
        undo.addLast(snapshot);
        snapshot = next;
        redo.clear();
        updateArrows();
    }

    private void updateArrows() {
        if (back == null) return;
        back.setEnabled(!undo.isEmpty());
        forward.setEnabled(!redo.isEmpty());
        back.setAlpha(back.isEnabled() ? 1f : .38f);
        forward.setAlpha(forward.isEnabled() ? 1f : .38f);
    }

    private void travel(boolean reverse) {
        java.util.ArrayDeque<String> source = reverse ? undo : redo;
        if (source.isEmpty()) return;
        (reverse ? redo : undo).addLast(snapshot);
        snapshot = source.removeLast();
        config = ThemeStudioEngine.configFromJson(snapshot);
        restoring = true;
        enabledSwitch.setChecked(config.enabled);
        restoring = false;
        dirty = !saved.equals(snapshot);
        updateStatusBadge();
        renderPreview();
        renderCurrentTab();
    }

    private TextView arrow(boolean reverse, int color) {
        TextView button = label(reverse ? "↶" : "↷", 23, android.R.attr.textColorPrimary);
        button.setTextColor(color);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(reverse ? I18n.tr("Отменить", "Undo", "Deshacer") : I18n.tr("Повторить", "Redo", "Rehacer"));
        button.setOnClickListener(v -> travel(reverse));
        return button;
    }

    private void editSpace() {
        new AlertDialog.Builder(activity).setTitle(spaceIconStatus())
                .setItems(new String[]{I18n.tr("Как в теме", "Theme default", "Según el tema"),
                        I18n.tr("Скрыть логотип", "Hide logo", "Ocultar logo"),
                        I18n.tr("Выбрать изображение", "Choose image", "Elegir imagen"),
                        I18n.tr("Размер надписи", "Label size", "Tamaño del texto")}, (dialog, item) -> {
                    if (item == 3) { editKey("SwiftKey", "SwiftKey"); return; }
                    if (item == 2) { showIconChoices("SwiftKey"); return; }
                    config.spaceImage = false;
                    config.showSpacebarBrand = item == 1 ? ThemeStudioEngine.OFF : ThemeStudioEngine.DEFAULT_MODE;
                    onColorEdited();
                 }).show();
    }

    private String spaceIconStatus() {
        if (config.enabled && config.spaceImage && ThemeStudioRuntime.findSavedKeyIcon("SwiftKey") != null) {
            return I18n.tr("Пробел: свой PNG", "Spacebar: custom PNG", "Espacio: PNG personalizado");
        }
        if (config.enabled && config.showSpacebarBrand == ThemeStudioEngine.OFF) {
            return I18n.tr("Пробел: логотип скрыт", "Spacebar: logo hidden", "Espacio: logo oculto");
        }
        return I18n.tr("Пробел: как в теме", "Spacebar: theme default", "Espacio: según el tema");
    }

    private void editKey(String text, String target) {
        editKey(text, target, null);
    }

    private void editKey(String text, String target, String hintText) {
        String key = ThemeStudioEngine.ThemeConfig.labelKey(target);
        boolean group = ThemeStudioEngine.NUMBER_PAD_GROUP.equals(target);
        boolean canEditHint = !group && !"SwiftKey".equals(text);
        String displayHint = (hintText != null && !hintText.isEmpty()) ? hintText : "!";
        int[] size = {Math.round(100 * config.labelScale(target))};
        int[] offsetX = {config.labelOffsetX(target)};
        int[] offsetY = {config.labelOffsetY(target)};
        int[] hSize = {Math.round(100 * config.hintScale(target))};
        int[] hOffsetX = {config.hintOffsetX(target)};
        int[] hOffsetY = {config.hintOffsetY(target)};
        final int origSize = size[0];
        final int origOffsetX = offsetX[0];
        final int origOffsetY = offsetY[0];
        final int origHSize = hSize[0];
        final int origHOffsetX = hOffsetX[0];
        final int origHOffsetY = hOffsetY[0];
        final boolean origEnabled = config.enabled;
        final boolean[] committed = {false};
        final float baseMainSp = Math.max(10f, Math.min(44f, 22.0f * (config.fontScalePercent / 100f)));
        final float baseHintSp = Math.max(5f, Math.min(22f, 10.5f * (config.secondaryFontScalePercent / 100f)));
        Runnable syncLiveSample = () -> {
            if (offsetX[0] == 0) config.labelOffsetsX.remove(key);
            else config.labelOffsetsX.put(key, offsetX[0]);
            if (offsetY[0] == 0) config.labelOffsetsY.remove(key);
            else config.labelOffsetsY.put(key, offsetY[0]);
            if (size[0] == 100) config.labelSizes.remove(key);
            else config.labelSizes.put(key, size[0]);
            if (hOffsetX[0] == 0) config.hintOffsetsX.remove(key);
            else config.hintOffsetsX.put(key, hOffsetX[0]);
            if (hOffsetY[0] == 0) config.hintOffsetsY.remove(key);
            else config.hintOffsetsY.put(key, hOffsetY[0]);
            if (hSize[0] == 100) config.hintSizes.remove(key);
            else config.hintSizes.put(key, hSize[0]);
            config.enabled = true;
            ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
            ThemeStudioRuntime.invalidateLiveKeyboardView();
        };
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), 0);

        FrameLayout sampleCell = new FrameLayout(activity);
        sampleCell.setBackground(roundRect(0x22FFFFFF, dp(8), dp(1), 0x44FFFFFF));
        TextView sample = label(text, 20, android.R.attr.textColorPrimary);
        sample.setGravity(Gravity.CENTER);
        sample.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseMainSp * (size[0] / 100f));
        sample.setTranslationX(dp(58) * offsetX[0] / 100f);
        sample.setTranslationY(dp(58) * offsetY[0] / 100f);
        sampleCell.addView(sample, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView hintSample = label(displayHint, 11, android.R.attr.textColorSecondary);
        if (canEditHint) {
            hintSample.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseHintSp * (hSize[0] / 100f));
            hintSample.setTranslationX(dp(58) * hOffsetX[0] / 100f);
            hintSample.setTranslationY(dp(58) * hOffsetY[0] / 100f);
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            hlp.setMargins(dp(4), dp(2), dp(6), 0);
            sampleCell.addView(hintSample, hlp);
        }
        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(dp(92), dp(58));
        cellLp.gravity = Gravity.CENTER_HORIZONTAL;
        cellLp.bottomMargin = dp(8);
        box.addView(sampleCell, cellLp);

        LinearLayout mainGroup = new LinearLayout(activity);
        mainGroup.setOrientation(LinearLayout.VERTICAL);
        if (!group) mainGroup.addView(intSlider(I18n.tr("Размер надписи", "Label size", "Tamaño del texto"),
                50, 180, 2, size[0], "%d%%", value -> {
                    size[0] = value;
                    sample.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseMainSp * (value / 100f));
                    syncLiveSample.run();
                }));
        mainGroup.addView(intSlider(I18n.tr("Сдвиг по горизонтали", "Horizontal offset", "Desplazamiento horizontal"),
                -30, 30, 1, offsetX[0], "%d%%", value -> {
                    offsetX[0] = value;
                    sample.setTranslationX(dp(58) * value / 100f);
                    syncLiveSample.run();
                }));
        mainGroup.addView(intSlider(I18n.tr("Сдвиг по вертикали", "Vertical offset", "Desplazamiento vertical"),
                -30, 30, 1, offsetY[0], "%d%%", value -> {
                    offsetY[0] = value;
                    sample.setTranslationY(dp(58) * value / 100f);
                    syncLiveSample.run();
                }));

        LinearLayout hintGroup = new LinearLayout(activity);
        hintGroup.setOrientation(LinearLayout.VERTICAL);
        hintGroup.setVisibility(View.GONE);
        if (canEditHint) {
            hintGroup.addView(intSlider(I18n.tr("Размер допсимвола", "Secondary hint size", "Tamaño del símbolo"),
                    50, 200, 5, hSize[0], "%d%%", value -> {
                        hSize[0] = value;
                        hintSample.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseHintSp * (value / 100f));
                        syncLiveSample.run();
                    }));
            hintGroup.addView(intSlider(I18n.tr("Сдвиг допсимвола X", "Hint offset X", "Desplazamiento X"),
                    -30, 50, 1, hOffsetX[0], "%d%%", value -> {
                        hOffsetX[0] = value;
                        hintSample.setTranslationX(dp(58) * value / 100f);
                        syncLiveSample.run();
                    }));
            hintGroup.addView(intSlider(I18n.tr("Сдвиг допсимвола Y", "Hint offset Y", "Desplazamiento Y"),
                    -30, 50, 1, hOffsetY[0], "%d%%", value -> {
                        hOffsetY[0] = value;
                        hintSample.setTranslationY(dp(58) * value / 100f);
                        syncLiveSample.run();
                    }));

            LinearLayout switchRow = new LinearLayout(activity);
            switchRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.bottomMargin = dp(8);
            Button mainTabBtn = new Button(activity);
            mainTabBtn.setText(I18n.tr("Основной", "Main", "Principal"));
            mainTabBtn.setAllCaps(false);
            Button hintTabBtn = new Button(activity);
            hintTabBtn.setText(I18n.tr("Доп. символ", "Secondary hint", "Secundario"));
            hintTabBtn.setAllCaps(false);
            Runnable refreshTabs = () -> {
                boolean onHint = hintGroup.getVisibility() == View.VISIBLE;
                if (onHint) {
                    ModUiStyle.styleSecondaryButton(mainTabBtn, activity, 10);
                    ModUiStyle.stylePrimaryButton(hintTabBtn, activity, 10);
                } else {
                    ModUiStyle.stylePrimaryButton(mainTabBtn, activity, 10);
                    ModUiStyle.styleSecondaryButton(hintTabBtn, activity, 10);
                }
            };
            mainTabBtn.setOnClickListener(v -> {
                mainGroup.setVisibility(View.VISIBLE);
                hintGroup.setVisibility(View.GONE);
                refreshTabs.run();
            });
            hintTabBtn.setOnClickListener(v -> {
                mainGroup.setVisibility(View.GONE);
                hintGroup.setVisibility(View.VISIBLE);
                refreshTabs.run();
            });
            LinearLayout.LayoutParams tlp1 = new LinearLayout.LayoutParams(0, dp(36), 1f);
            tlp1.rightMargin = dp(4);
            LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, dp(36), 1f);
            tlp2.leftMargin = dp(4);
            switchRow.addView(mainTabBtn, tlp1);
            switchRow.addView(hintTabBtn, tlp2);
            refreshTabs.run();
            box.addView(switchRow, swLp);
        }

        box.addView(mainGroup);
        if (canEditHint) box.addView(hintGroup);

        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(text).setView(box)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(I18n.tr("Сбросить", "Reset", "Restablecer"),
                        (d, w) -> {
                            committed[0] = true;
                            applyLabelAndHint(key, 100, 0, 0, 100, 0, 0);
                        })
                .setPositiveButton(android.R.string.ok,
                        (d, w) -> {
                            committed[0] = true;
                            applyLabelAndHint(key, size[0], offsetX[0], offsetY[0],
                                    hSize[0], hOffsetX[0], hOffsetY[0]);
                        })
                .create();
        dialog.setOnDismissListener(d -> {
            if (!committed[0]) {
                if (origOffsetX == 0) config.labelOffsetsX.remove(key);
                else config.labelOffsetsX.put(key, origOffsetX);
                if (origOffsetY == 0) config.labelOffsetsY.remove(key);
                else config.labelOffsetsY.put(key, origOffsetY);
                if (origSize == 100) config.labelSizes.remove(key);
                else config.labelSizes.put(key, origSize);
                if (origHOffsetX == 0) config.hintOffsetsX.remove(key);
                else config.hintOffsetsX.put(key, origHOffsetX);
                if (origHOffsetY == 0) config.hintOffsetsY.remove(key);
                else config.hintOffsetsY.put(key, origHOffsetY);
                if (origHSize == 100) config.hintSizes.remove(key);
                else config.hintSizes.put(key, origHSize);
                config.enabled = origEnabled;
                ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
                ThemeStudioRuntime.invalidateLiveKeyboardView();
            }
        });
        if (canEditHint) {
            Button icon = fullWidthButton(I18n.tr("Выбрать картинку / иконку", "Choose image / icon", "Elegir imagen / icono"));
            mainGroup.addView(icon, 0);
            icon.setOnClickListener(v -> {
                dialog.dismiss();
                showIconChoices(target);
            });
            ThemeStudioRuntime.KeyIconRule existingRule = ThemeStudioRuntime.findSavedKeyIconRule(target);
            if (existingRule != null) {
                final String existingId = existingRule.id;
                final int[] curMode = {existingRule.displayMode()};
                final Integer[] curTint = {existingRule.tintColor};
                Button modeBtn = fullWidthButton(
                        I18n.tr("Режим: ", "Mode: ", "Modo: ") + iconModeTitle(curMode[0]));
                mainGroup.addView(modeBtn, 1);
                Button tintBtn = fullWidthButton(formatIconTintLabel(curTint[0]));
                tintBtn.setVisibility(curMode[0] == ThemeStudioRuntime.ICON_MODE_ICON ? View.VISIBLE : View.GONE);
                mainGroup.addView(tintBtn, 2);
                tintBtn.setOnClickListener(v -> showColorDialog(
                        I18n.tr("Цвет иконки", "Icon color", "Color del icono"),
                        curTint[0],
                        chosen -> {
                            curTint[0] = chosen;
                            ThemeStudioRuntime.setKeyIconTintColor(activity, existingId, chosen);
                            tintBtn.setText(formatIconTintLabel(chosen));
                            renderPreview();
                            renderCurrentTab();
                        }));
                modeBtn.setOnClickListener(v -> {
                    curMode[0] = nextIconMode(curMode[0]);
                    ThemeStudioRuntime.setKeyIconMode(activity, existingId, curMode[0]);
                    modeBtn.setText(I18n.tr("Режим: ", "Mode: ", "Modo: ") + iconModeTitle(curMode[0]));
                    tintBtn.setVisibility(curMode[0] == ThemeStudioRuntime.ICON_MODE_ICON ? View.VISIBLE : View.GONE);
                    renderPreview();
                    renderCurrentTab();
                });
            }
        }
        if (!group) {
            LinearLayout syncRow = new LinearLayout(activity);
            syncRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            srLp.topMargin = dp(8);

            Button matchMainBtn = new Button(activity);
            matchMainBtn.setText(I18n.tr("Как у основных", "Match main", "Igual al principal"));
            matchMainBtn.setAllCaps(false);
            matchMainBtn.setSingleLine(false);
            matchMainBtn.setMaxLines(2);
            matchMainBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            matchMainBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            matchMainBtn.setMinHeight(dp(42));
            matchMainBtn.setMinimumHeight(dp(42));
            ModUiStyle.styleSecondaryButton(matchMainBtn, activity, 10);
            matchMainBtn.setOnClickListener(v -> {
                committed[0] = true;
                applyLabelAndHint(key, 100, 0, 0, hSize[0], hOffsetX[0], hOffsetY[0]);
                dialog.dismiss();
            });
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mLp.rightMargin = dp(4);
            syncRow.addView(matchMainBtn, mLp);

            Button copyFromBtn = new Button(activity);
            copyFromBtn.setText(I18n.tr("Взять с клавиши", "Copy from key", "Copiar tecla"));
            copyFromBtn.setAllCaps(false);
            copyFromBtn.setSingleLine(false);
            copyFromBtn.setMaxLines(2);
            copyFromBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            copyFromBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            copyFromBtn.setMinHeight(dp(42));
            copyFromBtn.setMinimumHeight(dp(42));
            ModUiStyle.styleSecondaryButton(copyFromBtn, activity, 10);
            copyFromBtn.setOnClickListener(v -> {
                java.util.LinkedHashSet<String> sources = new java.util.LinkedHashSet<>();
                sources.addAll(config.labelSizes.keySet());
                sources.addAll(config.labelOffsetsX.keySet());
                sources.addAll(config.labelOffsetsY.keySet());
                sources.remove(key);
                if (sources.isEmpty()) {
                    Toast.makeText(activity,
                            I18n.tr("Нет других настроенных клавиш", "No other customized keys", "No hay otras teclas"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                final String[] items = sources.toArray(new String[0]);
                new AlertDialog.Builder(activity)
                        .setTitle(I18n.tr("Скопировать размер и сдвиг с клавиши", "Copy size & offset from key", "Copiar de tecla"))
                        .setItems(items, (d2, which) -> {
                            String src = items[which];
                            int srcSize = Math.round(100 * config.labelScale(src));
                            int srcOx = config.labelOffsetX(src);
                            int srcOy = config.labelOffsetY(src);
                            committed[0] = true;
                            applyLabelAndHint(key, srcSize, srcOx, srcOy, hSize[0], hOffsetX[0], hOffsetY[0]);
                            dialog.dismiss();
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            cLp.leftMargin = dp(4);
            syncRow.addView(copyFromBtn, cLp);
            mainGroup.addView(syncRow, srLp);
        }
        dialog.show();
    }

    private static int nextIconMode(int mode) {
        if (mode == ThemeStudioRuntime.ICON_MODE_ICON) return ThemeStudioRuntime.ICON_MODE_FILL;
        if (mode == ThemeStudioRuntime.ICON_MODE_FILL) return ThemeStudioRuntime.ICON_MODE_BG_TEXT;
        return ThemeStudioRuntime.ICON_MODE_ICON;
    }

    private static String iconModeTitle(int mode) {
        if (mode == ThemeStudioRuntime.ICON_MODE_BG_TEXT) {
            return I18n.tr("Фон + текст", "Bg + text", "Fondo + texto");
        }
        if (mode == ThemeStudioRuntime.ICON_MODE_FILL) {
            return I18n.tr("Заполнить", "Fill key", "Rellenar");
        }
        return I18n.tr("Иконка", "Icon", "Icono");
    }

    private static int nextLabelColorMode(int mode) {
        if (mode == ThemeStudioRuntime.LABEL_COLOR_AUTO) return ThemeStudioRuntime.LABEL_COLOR_WHITE;
        if (mode == ThemeStudioRuntime.LABEL_COLOR_WHITE) return ThemeStudioRuntime.LABEL_COLOR_BLACK;
        if (mode == ThemeStudioRuntime.LABEL_COLOR_BLACK) return ThemeStudioRuntime.LABEL_COLOR_THEME;
        return ThemeStudioRuntime.LABEL_COLOR_AUTO;
    }

    private static String labelColorModeTitle(ThemeStudioRuntime.KeyIconRule rule) {
        switch (rule.labelColorMode) {
            case ThemeStudioRuntime.LABEL_COLOR_WHITE:
                return I18n.tr("Белый", "White", "Blanco");
            case ThemeStudioRuntime.LABEL_COLOR_BLACK:
                return I18n.tr("Чёрный", "Black", "Negro");
            case ThemeStudioRuntime.LABEL_COLOR_THEME:
                return I18n.tr("Из темы", "Theme", "Tema");
            case ThemeStudioRuntime.LABEL_COLOR_AUTO:
            default:
                return rule.darkImage
                        ? I18n.tr("Авто (белый)", "Auto (white)", "Auto (blanco)")
                        : I18n.tr("Авто (чёрный)", "Auto (black)", "Auto (negro)");
        }
    }

    private void applyLabelAndHint(String key, int size, int offsetX, int offsetY,
                                   int hintSize, int hintOffsetX, int hintOffsetY) {
        if (offsetX == 0) config.labelOffsetsX.remove(key);
        else config.labelOffsetsX.put(key, offsetX);
        if (offsetY == 0) config.labelOffsetsY.remove(key);
        else config.labelOffsetsY.put(key, offsetY);
        if (size == 100) config.labelSizes.remove(key);
        else config.labelSizes.put(key, size);
        if (hintOffsetX == 0) config.hintOffsetsX.remove(key);
        else config.hintOffsetsX.put(key, hintOffsetX);
        if (hintOffsetY == 0) config.hintOffsetsY.remove(key);
        else config.hintOffsetsY.put(key, hintOffsetY);
        if (hintSize == 100) config.hintSizes.remove(key);
        else config.hintSizes.put(key, hintSize);
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
        ThemeStudioRuntime.invalidateLiveKeyboardView();
        renderPreview();
    }

    private void applyLabels(java.util.Collection<String> targets, int size, int offsetX, int offsetY) {
        if (targets == null || targets.isEmpty()) return;
        for (String target : targets) {
            String key = ThemeStudioEngine.ThemeConfig.labelKey(target);
            if (offsetX == 0) config.labelOffsetsX.remove(key);
            else config.labelOffsetsX.put(key, offsetX);
            if (offsetY == 0) config.labelOffsetsY.remove(key);
            else config.labelOffsetsY.put(key, offsetY);
            if (size == 100) config.labelSizes.remove(key);
            else config.labelSizes.put(key, size);
        }
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
        ThemeStudioRuntime.invalidateLiveKeyboardView();
        renderPreview();
    }

    private void applyHints(java.util.Collection<String> targets, int hintSize, int hintOffsetX, int hintOffsetY) {
        if (targets == null || targets.isEmpty()) return;
        for (String target : targets) {
            String key = ThemeStudioEngine.ThemeConfig.labelKey(target);
            if (hintOffsetX == 0) config.hintOffsetsX.remove(key);
            else config.hintOffsetsX.put(key, hintOffsetX);
            if (hintOffsetY == 0) config.hintOffsetsY.remove(key);
            else config.hintOffsetsY.put(key, hintOffsetY);
            if (hintSize == 100) config.hintSizes.remove(key);
            else config.hintSizes.put(key, hintSize);
        }
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
        ThemeStudioRuntime.invalidateLiveKeyboardView();
        renderPreview();
    }

    private void applyLabelsAndHints(java.util.Collection<String> targets, int size, int offsetX, int offsetY,
                                     int hintSize, int hintOffsetX, int hintOffsetY) {
        if (targets == null || targets.isEmpty()) return;
        for (String target : targets) {
            String key = ThemeStudioEngine.ThemeConfig.labelKey(target);
            if (offsetX == 0) config.labelOffsetsX.remove(key);
            else config.labelOffsetsX.put(key, offsetX);
            if (offsetY == 0) config.labelOffsetsY.remove(key);
            else config.labelOffsetsY.put(key, offsetY);
            if (size == 100) config.labelSizes.remove(key);
            else config.labelSizes.put(key, size);
            if (hintOffsetX == 0) config.hintOffsetsX.remove(key);
            else config.hintOffsetsX.put(key, hintOffsetX);
            if (hintOffsetY == 0) config.hintOffsetsY.remove(key);
            else config.hintOffsetsY.put(key, hintOffsetY);
            if (hintSize == 100) config.hintSizes.remove(key);
            else config.hintSizes.put(key, hintSize);
        }
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
        ThemeStudioRuntime.invalidateLiveKeyboardView();
        renderPreview();
    }

    private void editSelectedKeys() {
        if (selectedKeys.isEmpty()) return;
        String first = selectedKeys.iterator().next();
        int[] size = {Math.round(100 * config.labelScale(first))};
        int[] offsetX = {config.labelOffsetX(first)};
        int[] offsetY = {config.labelOffsetY(first)};
        int[] hSize = {Math.round(100 * config.hintScale(first))};
        int[] hOffsetX = {config.hintOffsetX(first)};
        int[] hOffsetY = {config.hintOffsetY(first)};
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), 0);

        FrameLayout sampleCell = new FrameLayout(activity);
        sampleCell.setBackground(roundRect(0x22FFFFFF, dp(8), dp(1), 0x44FFFFFF));
        TextView sample = label("1 2 3", 20, android.R.attr.textColorPrimary);
        sample.setGravity(Gravity.CENTER);
        sample.setTextSize(20f * size[0] / 100);
        sample.setTranslationX(dp(58) * offsetX[0] / 100f);
        sample.setTranslationY(dp(58) * offsetY[0] / 100f);
        sampleCell.addView(sample, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView hintSample = label("! @ #", 11, android.R.attr.textColorSecondary);
        hintSample.setTextSize(11f * hSize[0] / 100f);
        hintSample.setTranslationX(dp(58) * hOffsetX[0] / 100f);
        hintSample.setTranslationY(dp(58) * hOffsetY[0] / 100f);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        hlp.setMargins(dp(4), dp(2), dp(6), 0);
        sampleCell.addView(hintSample, hlp);
        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(dp(120), dp(54));
        cellLp.gravity = Gravity.CENTER_HORIZONTAL;
        cellLp.bottomMargin = dp(8);
        box.addView(sampleCell, cellLp);

        LinearLayout mainGroup = new LinearLayout(activity);
        mainGroup.setOrientation(LinearLayout.VERTICAL);
        mainGroup.addView(intSlider(I18n.tr("Размер надписи", "Label size", "Tamaño del texto"),
                50, 180, 2, size[0], "%d%%", value -> {
                    size[0] = value;
                    sample.setTextSize(20f * value / 100);
                }));
        mainGroup.addView(intSlider(I18n.tr("Сдвиг по горизонтали", "Horizontal offset", "Desplazamiento horizontal"),
                -30, 30, 1, offsetX[0], "%d%%", value -> {
                    offsetX[0] = value;
                    sample.setTranslationX(dp(58) * value / 100f);
                }));
        mainGroup.addView(intSlider(I18n.tr("Сдвиг по вертикали", "Vertical offset", "Desplazamiento vertical"),
                -30, 30, 1, offsetY[0], "%d%%", value -> {
                    offsetY[0] = value;
                    sample.setTranslationY(dp(58) * value / 100f);
                }));

        LinearLayout hintGroup = new LinearLayout(activity);
        hintGroup.setOrientation(LinearLayout.VERTICAL);
        hintGroup.setVisibility(View.GONE);
        hintGroup.addView(intSlider(I18n.tr("Размер допсимволов", "Secondary hint size", "Tamaño de símbolos"),
                50, 200, 5, hSize[0], "%d%%", value -> {
                    hSize[0] = value;
                    hintSample.setTextSize(11f * value / 100f);
                }));
        hintGroup.addView(intSlider(I18n.tr("Сдвиг допсимволов X", "Hint offset X", "Desplazamiento X"),
                -30, 50, 1, hOffsetX[0], "%d%%", value -> {
                    hOffsetX[0] = value;
                    hintSample.setTranslationX(dp(58) * value / 100f);
                }));
        hintGroup.addView(intSlider(I18n.tr("Сдвиг допсимволов Y", "Hint offset Y", "Desplazamiento Y"),
                -30, 50, 1, hOffsetY[0], "%d%%", value -> {
                    hOffsetY[0] = value;
                    hintSample.setTranslationY(dp(58) * value / 100f);
                }));

        LinearLayout switchRow = new LinearLayout(activity);
        switchRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.bottomMargin = dp(8);
        Button mainTabBtn = new Button(activity);
        mainTabBtn.setText(I18n.tr("Основной", "Main", "Principal"));
        mainTabBtn.setAllCaps(false);
        Button hintTabBtn = new Button(activity);
        hintTabBtn.setText(I18n.tr("Доп. символ", "Secondary hint", "Secundario"));
        hintTabBtn.setAllCaps(false);
        Runnable refreshTabs = () -> {
            boolean onHint = hintGroup.getVisibility() == View.VISIBLE;
            if (onHint) {
                ModUiStyle.styleSecondaryButton(mainTabBtn, activity, 10);
                ModUiStyle.stylePrimaryButton(hintTabBtn, activity, 10);
            } else {
                ModUiStyle.stylePrimaryButton(mainTabBtn, activity, 10);
                ModUiStyle.styleSecondaryButton(hintTabBtn, activity, 10);
            }
        };
        mainTabBtn.setOnClickListener(v -> {
            mainGroup.setVisibility(View.VISIBLE);
            hintGroup.setVisibility(View.GONE);
            refreshTabs.run();
        });
        hintTabBtn.setOnClickListener(v -> {
            mainGroup.setVisibility(View.GONE);
            hintGroup.setVisibility(View.VISIBLE);
            refreshTabs.run();
        });
        LinearLayout.LayoutParams tlp1 = new LinearLayout.LayoutParams(0, dp(36), 1f);
        tlp1.rightMargin = dp(4);
        LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, dp(36), 1f);
        tlp2.leftMargin = dp(4);
        switchRow.addView(mainTabBtn, tlp1);
        switchRow.addView(hintTabBtn, tlp2);
        refreshTabs.run();
        box.addView(switchRow, swLp);
        box.addView(mainGroup);
        box.addView(hintGroup);

        String title = I18n.tr("Выбранные клавиши (" + selectedKeys.size() + ")",
                "Selected keys (" + selectedKeys.size() + ")",
                "Teclas seleccionadas (" + selectedKeys.size() + ")");
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(title).setView(box)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(I18n.tr("Сбросить", "Reset", "Restablecer"),
                        (d, w) -> applyLabelsAndHints(new java.util.ArrayList<>(selectedKeys), 100, 0, 0, 100, 0, 0))
                .setPositiveButton(android.R.string.ok,
                        (d, w) -> applyLabelsAndHints(new java.util.ArrayList<>(selectedKeys),
                                size[0], offsetX[0], offsetY[0], hSize[0], hOffsetX[0], hOffsetY[0]))
                .create();
        Button imgBtn = fullWidthButton(I18n.tr(
                "Картинка для выбранных (" + selectedKeys.size() + ")",
                "Image for selected (" + selectedKeys.size() + ")",
                "Imagen para seleccionadas (" + selectedKeys.size() + ")"));
        mainGroup.addView(imgBtn, 0);
        imgBtn.setOnClickListener(v -> {
            dialog.dismiss();
            showIconChoicesForTargets(new java.util.ArrayList<>(selectedKeys));
        });
        dialog.show();
    }

    private java.util.List<String> pageDigitTargets(int pageIndex) {
        java.util.List<String> out = new java.util.ArrayList<>(10);
        String digits = "1234567890";
        for (int i = 0; i < digits.length(); i++) {
            String d = digits.substring(i, i + 1);
            if (pageIndex == 1 || pageIndex == 2) out.add(ThemeStudioEngine.ThemeConfig.symbolsDigitLabel(d));
            else if (pageIndex == NUMBER_PAD_PAGE) out.add(ThemeStudioEngine.numberPadLabel(d));
            else out.add(d);
        }
        return out;
    }

    private java.util.List<String> pageAllTargets(int pageIndex) {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        if (pageIndex != 0) {
            byte[] bytes = app.morphe.extension.swiftkey.CustomLayoutsRuntime.readLayoutBytes(activity, symbolEntry(pageIndex));
            if (bytes != null) try {
                var layout = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.parseZlib(bytes);
                for (var row : layout.rows.subList(0, Math.min(4, layout.rows.size()))) for (var key : row.keys) {
                    String label = key.isSpacebar() ? "SwiftKey" : app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.keyDisplayText(key);
                    boolean pad = pageIndex == NUMBER_PAD_PAGE && ThemeStudioEngine.isPadPreviewKey(label, key.width);
                    out.add(ThemeStudioEngine.pageTarget(label, pageIndex, pad));
                }
                if (!out.isEmpty()) return new java.util.ArrayList<>(out);
            } catch (java.io.IOException ignored) { /* fallback below */ }
            if (pageIndex == NUMBER_PAD_PAGE) return pageDigitTargets(pageIndex);
        }
        boolean showNumberRow = readSwiftKeyBoolPref("pref_keyboard_show_number_row", false);
        boolean showEmojiKey = readSwiftKeyBoolPref("pref_dedicated_emoji_key", true);
        boolean showArrows = readSwiftKeyBoolPref("pref_arrows_key", false);
        if (pageIndex == 0) {
            String entry = app.morphe.extension.swiftkey.CustomLayoutsRuntime.previewLetterEntry(activity, ThemeStudioRuntime.previewConfigFor(config).boundLayoutPreset);
            byte[] bytes = app.morphe.extension.swiftkey.CustomLayoutsRuntime.readLayoutBytes(activity, entry);
            if (bytes != null && bytes.length > 0) {
                try {
                    var layout = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.parseZlib(bytes);
                    if (entry != null && entry.contains("_kirhe")) app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.optionalizeNumberRow(layout);
                    if (layout != null && !layout.rows.isEmpty()) {
                        for (var row : selectVisibleLetterRows(layout, showNumberRow, showEmojiKey, showArrows)) {
                            for (var key : row.keys) {
                                if (key.isSpacebar()) continue;
                                String lbl = previewKeyDisplayText(key);
                                if (lbl != null && !lbl.isEmpty()) out.add(lbl);
                            }
                        }
                        if (!out.isEmpty()) return new java.util.ArrayList<>(out);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        String[] rows = I18n.tr("ru", "en", "es").equals("ru")
                ? new String[]{"1234567890", "йцукенгшщзхъ", "фывапролджэ", "⇧ячсмитьбю⌫"}
                : new String[]{"1234567890", "qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫"};
        if (pageIndex == 1) rows = new String[]{"1234567890", "@#₽&_-()=%", "{\"*':/!?+⌫"};
        if (pageIndex == 2) rows = new String[]{"$€¥¢©®™~¿", "⇥[]{}<>^¡", "1`;÷\\|¦¬⌫"};
        for (int r = 0; r < rows.length; r++) {
            for (int i = 0; i < rows[r].length(); i++) {
                String lbl = rows[r].substring(i, i + 1);
                if (pageIndex != 0 && r == 2 && i == 0) lbl = pageIndex == 1 ? "{&=" : "123";
                if (pageIndex == 1 && ThemeStudioEngine.ThemeConfig.isSingleDigit(lbl)) {
                    out.add(ThemeStudioEngine.ThemeConfig.symbolsDigitLabel(lbl));
                } else {
                    out.add(lbl);
                }
            }
        }
        out.add(pageIndex == 0 ? "123" : "abc");
        if (pageIndex == 0) out.add("En/Ru");
        if (pageIndex != 2) out.add(",");
        for (String key : pageIndex == 2 ? new String[]{"×", "§", "¶", "°"} : new String[]{"."}) out.add(key);
        out.add("↵");
        return new java.util.ArrayList<>(out);
    }

    private TextView multiChip(String text, int bgColor, int fgColor, View.OnClickListener onClick) {
        TextView chip = new TextView(activity);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        chip.setTextColor(fgColor);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(8), dp(4), dp(8), dp(4));
        chip.setBackground(roundRect(bgColor, dp(8), 0, 0));
        chip.setOnClickListener(onClick);
        return chip;
    }

    private void togglePreviewCollapsed() {
        if (liveKeyboardMode) {
            liveKeyboardMode = false;
            hideTestKeyboard();
            previewCollapsed = false;
        } else {
            previewCollapsed = !previewCollapsed;
        }
        updateModeToggleUi();
        if (previewHost != null) {
            previewHost.setVisibility((liveKeyboardMode || previewCollapsed) ? View.GONE : View.VISIBLE);
        }
        if (testRow != null) {
            testRow.setVisibility(liveKeyboardMode ? View.VISIBLE : View.GONE);
        }
        if (!liveKeyboardMode && !previewCollapsed) {
            renderPreview();
        }
    }

    private void setLiveKeyboardMode(boolean live) {
        if (liveKeyboardMode == live) {
            if (live) {
                ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
                ThemeStudioRuntime.invalidateLiveKeyboardView();
                openTestKeyboard();
            } else if (previewCollapsed) {
                previewCollapsed = false;
                updateModeToggleUi();
                if (previewHost != null) previewHost.setVisibility(View.VISIBLE);
                renderPreview();
            }
            return;
        }
        liveKeyboardMode = live;
        if (!live) previewCollapsed = false;
        updateModeToggleUi();
        if (previewHost != null) {
            previewHost.setVisibility((live || previewCollapsed) ? View.GONE : View.VISIBLE);
        }
        if (testRow != null) {
            testRow.setVisibility(live ? View.VISIBLE : View.GONE);
        }
        if (live) {
            ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
            ThemeStudioRuntime.invalidateLiveKeyboardView();
            openTestKeyboard();
        } else {
            hideTestKeyboard();
            renderPreview();
        }
    }

    private static int contrastOnColor(int bg) {
        int lum = ((bg >> 16) & 0xFF) * 299 + ((bg >> 8) & 0xFF) * 587 + (bg & 0xFF) * 114;
        return lum < 140000 ? Color.WHITE : 0xFF0B1220;
    }

    private void updateModeToggleUi() {
        if (modePreviewBtn == null || modeLiveBtn == null) return;
        int accent = themeColor(android.R.attr.colorAccent);
        int idleBg = isSystemDark() ? 0xFF262832 : 0xFFE9ECEF;
        int idleFg = themeColor(android.R.attr.textColorPrimary);
        int activeFg = contrastOnColor(accent);
        boolean previewActive = !liveKeyboardMode && !previewCollapsed;
        modePreviewBtn.setTextColor(previewActive ? activeFg : idleFg);
        modePreviewBtn.setTypeface(previewActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        modePreviewBtn.setBackground(roundRect(previewActive ? accent : idleBg, dp(10), 0, 0));
        modeLiveBtn.setTextColor(liveKeyboardMode ? activeFg : idleFg);
        modeLiveBtn.setTypeface(liveKeyboardMode ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        modeLiveBtn.setBackground(roundRect(liveKeyboardMode ? accent : idleBg, dp(10), 0, 0));
        if (collapsePreviewBtn != null) {
            collapsePreviewBtn.setText(previewCollapsed ? "▾" : "▴");
            collapsePreviewBtn.setContentDescription(previewCollapsed
                    ? I18n.tr("Показать превью", "Show preview", "Mostrar vista previa")
                    : I18n.tr("Свернуть превью", "Collapse preview", "Ocultar vista previa"));
            collapsePreviewBtn.setTextColor(previewCollapsed ? activeFg : idleFg);
            collapsePreviewBtn.setBackground(roundRect(previewCollapsed ? accent : idleBg, dp(10), 0, 0));
        }
    }

    private void hideTestKeyboard() {
        if (testInput == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(testInput.getWindowToken(), 0);
        testInput.clearFocus();
    }

    private void markDirty() {
        if (restoring) return;
        if (!dragging) recordChange();
        dirty = true;
        updateStatusBadge();
        ThemeStudioRuntime.applyLivePreview(config, !dragging && config.hasStyleJsonOverrides());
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
        int accentFg = contrastOnColor(accent);
        for (int i = 0; i < titles.length; i++) {
            final int tabIdx = i;
            boolean active = (i == currentTab);
            TextView tab = new TextView(activity);
            tab.setText(titles[i]);
            tab.setSingleLine(true);
            tab.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tab.setGravity(Gravity.CENTER);
            tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tab.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setTextColor(active ? accentFg : themeColor(android.R.attr.textColorPrimary));
            tab.setPadding(dp(4), dp(7), dp(4), dp(7));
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

    private org.json.JSONObject selectedPalette;
    private boolean paletteDark;

    private Integer basePalColor(org.json.JSONObject pal, String... keys) {
        if (pal == null) return null;
        if (paletteDark) {
            for (String key : keys) {
                if (!key.startsWith("dark_")) continue;
                Integer color = ThemeStudioRuntime.firstPaletteColor(pal, key);
                if (color != null) return color;
            }
        }
        return ThemeStudioRuntime.firstPaletteColor(pal, keys);
    }

    private StudioStyle sourceStyle, previewStyle;
    private StudioDrawable drawables;
    private String selectedPaletteThemeId;
    private boolean pressedCell;
    private int minPreviewKeysHeightPx = 0;
    private String cachedTweakedStyleKey = null;
    private StudioStyle cachedTweakedStyle = null;
    private final java.util.Map<String, app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Layout> parsedLayoutCache = new java.util.HashMap<>();
    private boolean animateNextPreviewSwap = false;

    private org.json.JSONObject readActiveBasePalette() {
        try {
            String selId = ThemeStudioRuntime.getSelectedThemeId(activity);
            boolean global = ThemeStudioRuntime.GLOBAL_THEME_ID.equals(selId);
            boolean customActive = ThemeStudioRuntime.hasCustomStyle(activity) && (config == null || config.enabled);
            if (selectedPalette != null && !global && !customActive && selId.equals(selectedPaletteThemeId)) {
                return selectedPalette;
            }
            sourceStyle = null;
            cachedTweakedStyleKey = null;
            cachedTweakedStyle = null;
            drawables = null;
            selectedPaletteThemeId = null;
            paletteDark = darkPreview;
            String raw = ThemeStudioRuntime.readSelectedStyle(activity);
            if (raw == null || raw.isEmpty()) return null;
            org.json.JSONObject obj = new org.json.JSONObject(raw);
            if (!obj.optBoolean("light_dark_theme", true)) {
                paletteDark = "DARK".equalsIgnoreCase(obj.optString("shade"));
            }
            sourceStyle = new StudioStyle(obj);
            ThemeStudioRuntime.ThemeSlot slot = ThemeStudioRuntime.matchStyle(activity,raw);
            drawables = new StudioDrawable(activity,slot == null ? "" : slot.assetDir);
            selectedPalette = sourceStyle.palette;
            selectedPaletteThemeId = selId;
            return selectedPalette;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void renderPreview() {
        if (dragging && previewHost != null && previewHost.isAttachedToWindow()) {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastDragPreviewMs < 32L) {
                if (!previewRenderScheduled) {
                    previewRenderScheduled = true;
                    previewHost.postDelayed(deferredPreviewRunnable, 32L - (now - lastDragPreviewMs));
                }
                return;
            }
            lastDragPreviewMs = now;
        } else if (previewRenderScheduled && previewHost != null) {
            previewHost.removeCallbacks(deferredPreviewRunnable);
            previewRenderScheduled = false;
        }
        renderPreviewImmediate();
    }

    private void renderPreviewImmediate() {
        if (dragging && activeMirrorView != null && activeMirrorView.isAttachedToWindow()
                && activeMirrorPage == previewPage && !liveKeyboardMode && iconPicker == null
                && ThemeStudioRuntime.currentKeyboardPage() == previewPage
                && ThemeStudioRuntime.canUseLiveMirrorForSelectedTheme()) {
            android.view.View liveFrame = ThemeStudioRuntime.findLiveKeyboardFrame();
            if (liveFrame != null) {
                app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snap =
                        app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.captureLiveKeyboard(liveFrame, previewPage);
                if (snap != null) {
                    activeMirrorView.updateSnapshot(snap, resolveMirrorTargets(snap, previewPage));
                    return;
                }
            }
        }
        renderPreview(previewHost, previewPage);
    }

    private void renderPreview(LinearLayout host, int pageIndex) {
        if (host == previewHost && renderingPreview) return;
        boolean picking = host == iconPreview;
        if (host == previewHost) renderingPreview = true;
        try {
            renderPreviewBody(host, pageIndex, picking);
        } finally {
            if (host == previewHost) renderingPreview = false;
        }
    }

    private void renderPreviewBody(LinearLayout host, int pageIndex, boolean picking) {
        host.removeAllViews();

        org.json.JSONObject basePal = readActiveBasePalette();
        ThemeStudioEngine.ThemeConfig eff = ThemeStudioRuntime.previewConfigFor(config);
        previewConfig = eff;
        previewStyle = sourceStyle;
        if (sourceStyle != null && eff.enabled && eff.hasStyleJsonOverrides()) {
            String styleKey = System.identityHashCode(sourceStyle) + ":" + ThemeStudioEngine.configToJson(eff);
            if (styleKey.equals(cachedTweakedStyleKey) && cachedTweakedStyle != null) {
                previewStyle = cachedTweakedStyle;
            } else {
                try {
                    previewStyle = new StudioStyle(new org.json.JSONObject(ThemeStudioEngine.applyTweaks(sourceStyle.root.toString(), eff)));
                    cachedTweakedStyleKey = styleKey;
                    cachedTweakedStyle = previewStyle;
                } catch (Exception ignored) { }
            }
        }
        Integer baseBg = basePalColor(basePal, "background_color", "dark_background_color", "light_background_color");
        Integer baseKeyBg = basePalColor(basePal, "light_primary_key_background", "dark_primary_key_background", "Key Background");
        Integer baseFuncBg = basePalColor(basePal, "light_secondary_key_background", "dark_secondary_key_background", "Function Keypress Colour");
        Integer basePressedBg = basePalColor(basePal, "light_primary_keypress", "dark_primary_keypress", "Keypress Colour");
        Integer baseText = basePalColor(basePal, "main_text", "dark_main_text", "light_main_text");
        Integer baseSec = basePalColor(basePal, "Secondary Characters", "light_secondary_characters", "dark_secondary_characters");
        Integer baseAccent = basePalColor(basePal, "accent_color", "dark_accent_color");
        Integer baseToolbar = basePalColor(basePal, "light_toolbar_background", "dark_toolbar_background", "Composing buffer BG");
        Integer baseBrand = basePalColor(basePal, "Spacebar Branding");

        Integer surfaceBg = previewStyle != null ? previewStyle.color(previewStyle.surface("backgroundColor"), paletteDark) : null;
        Integer surfaceKey = previewStyle != null ? previewStyle.color(previewStyle.surface("keyBgColor"), paletteDark) : null;
        Integer surfaceFunc = previewStyle != null ? previewStyle.color(previewStyle.surface("funcKeyBgColor"), paletteDark) : null;
        Integer surfacePressed = previewStyle != null ? previewStyle.color(previewStyle.surface("keyPressedColor"), paletteDark) : null;
        Integer surfaceToolbar = previewStyle != null ? previewStyle.color(previewStyle.surface("toolbarBgColor"), paletteDark) : null;
        Integer inkMain = previewStyle != null ? previewStyle.color(previewStyle.text("base", "text_style"), paletteDark) : null;
        Integer inkSec = previewStyle != null ? previewStyle.color(previewStyle.text("base", "top_text_style"), paletteDark) : null;
        Integer inkBrand = previewStyle != null ? previewStyle.color(previewStyle.text("spacebar", "text_style"), paletteDark) : null;
        if (inkBrand == null && previewStyle != null) {
            inkBrand = previewStyle.color(previewStyle.text("lssb", "text_style"), paletteDark);
        }

        int bg = surfaceBg != null ? surfaceBg : (baseBg != null ? baseBg : (darkPreview ? 0xFF121316 : 0xFFE6E8EC));
        int keyBg = surfaceKey != null ? surfaceKey : (baseKeyBg != null ? baseKeyBg : (darkPreview ? 0xFF2B2D34 : 0xFFFFFFFF));
        int funcBg = surfaceFunc != null ? surfaceFunc : (baseFuncBg != null ? baseFuncBg : (darkPreview ? 0xFF1E2026 : 0xFFD5D9E0));
        int pressedBg = surfacePressed != null ? surfacePressed : (basePressedBg != null ? basePressedBg : (darkPreview ? 0xFF454954 : 0xFFBDC3CD));
        int textColor = inkMain != null ? inkMain : (baseText != null ? baseText : (darkPreview ? 0xFFFFFFFF : 0xFF111111));
        int secColor = inkSec != null ? inkSec : (baseSec != null ? baseSec : (darkPreview ? 0xFFB0B6C2 : 0xFF5D6470));
        secColor = applyOpacity(secColor, eff.hideSecondary ? 0 : eff.secondaryOpacityPercent);
        int accent = eff.accentColor != null ? eff.accentColor
                : (baseAccent != null ? baseAccent : 0xFF1A73E8);
        int toolbarBg = surfaceToolbar != null ? surfaceToolbar
                : (baseToolbar != null ? baseToolbar : (darkPreview ? 0xFF18191E : 0xFFECEEF2));
        int brandColor = inkBrand != null ? inkBrand : (baseBrand != null ? baseBrand : (darkPreview ? 0xFF8C93A0 : 0xFF6B7280));

        float radius = eff.seamless == ThemeStudioEngine.ON ? 0f : dp(4);
        int gapH = 0;
        int gapV = 0;

        Typeface tf = resolvePreviewTypeface(previewStyle, "base", "text_style", eff);
        Typeface secTf = resolvePreviewTypeface(previewStyle, "base", "top_text_style", eff);

        float scale = eff.fontScalePercent / 100f;
        float secScale = eff.secondaryFontScalePercent / 100f;
        float mainSp = Math.max(10f, Math.min(44f, 22.0f * scale));
        float hintSp = Math.max(5f, Math.min(22f, 10.5f * secScale));

        LinearLayout frame = new LinearLayout(activity);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackground(roundRect(bg, dp(14), dp(1), darkPreview ? 0xFF2D3038 : 0xFFCFD4DC));
        frame.setClipToOutline(true);

        // Compact mini toolbar bar: Multi-select toggle + layout pages + undo/redo in a single row
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(toolbarBg);
        bar.setPadding(dp(6), dp(2), dp(4), dp(2));
        if (!picking) {
            TextView selectToggle = multiChip(
                    I18n.tr("Выбор", "Select", "Elegir"),
                    multiSelectMode ? 0xff3759c8 : 0xff2b3040,
                    multiSelectMode ? Color.WHITE : 0xfff5f6fa,
                    v -> {
                        multiSelectMode = !multiSelectMode;
                        if (!multiSelectMode) selectedKeys.clear();
                        renderPreview(host, pageIndex);
                        renderCurrentTab();
                    });
            LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            stLp.setMargins(0, 0, dp(4), 0);
            bar.addView(selectToggle, stLp);
        }
        String[] pages = {"АБВ", "123", "{&=", I18n.tr("Блок", "Pad", "Bloque")};
        for (int i = 0; i < pages.length; i++) {
            int page = i;
            TextView tab = new TextView(activity);
            tab.setText(pages[i]);
            tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tab.setGravity(Gravity.CENTER);
            tab.setSelected(page == pageIndex);
            tab.setTextColor(tab.isSelected() ? Color.WHITE : 0xfff5f6fa);
            if (tab.isSelected()) tab.setBackground(roundRect(0xff3759c8, dp(8), 0, 0));
            tab.setOnClickListener(v -> {
                if (picking) {
                    if (iconPage == page) return;
                    iconPage = page;
                } else {
                    if (previewPage == page) return;
                    boolean hadSelection = !selectedKeys.isEmpty();
                    if (hadSelection) selectedKeys.clear();
                    previewPage = page;
                    animateNextPreviewSwap = true;
                    if (liveKeyboardMode) syncKeyboardPage();
                    if (hadSelection) renderCurrentTab();
                }
                renderPreview(host, page);
            });
            bar.addView(tab, dp(page == NUMBER_PAD_PAGE ? 48 : 38), dp(32));
        }
        View spacer = new View(activity);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        if (!picking) {
            bar.addView(back = arrow(true, 0xfff5f6fa), dp(36), dp(34));
            bar.addView(forward = arrow(false, 0xfff5f6fa), dp(36), dp(34));
            updateArrows();
        }
        frame.addView(bar);

        if (!picking && multiSelectMode) {
            multiEditChip = null;
            multiImageChip = null;
            LinearLayout multiBar = new LinearLayout(activity);
            multiBar.setOrientation(LinearLayout.HORIZONTAL);
            multiBar.setGravity(Gravity.CENTER_VERTICAL);
            multiBar.setBackgroundColor(toolbarBg);
            multiBar.setPadding(dp(8), dp(2), dp(8), dp(4));
            LinearLayout.LayoutParams gapLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gapLp.setMargins(0, 0, dp(6), 0);
            if (false) {
                multiBar.addView(multiChip(
                        I18n.tr("Выбор клавиш", "Multi-select", "Selección múltiple"),
                        0xff2b3040, 0xfff5f6fa, v -> {
                            multiSelectMode = true;
                            selectedKeys.clear();
                            renderPreview(host, pageIndex);
                            renderCurrentTab();
                        }), gapLp);
            } else {
                if (pageIndex != 2) multiBar.addView(multiChip(
                        I18n.tr("Цифры", "Digits", "Dígitos"),
                        0xff2b3040, 0xfff5f6fa, v -> {
                            addTargetsToSelection(pageDigitTargets(pageIndex));
                            onMultiSelectionChanged(host, pageIndex);
                        }), gapLp);
                multiBar.addView(multiChip(
                        I18n.tr("Все", "All", "Todo"),
                        0xff2b3040, 0xfff5f6fa, v -> {
                            addTargetsToSelection(pageAllTargets(pageIndex));
                            onMultiSelectionChanged(host, pageIndex);
                        }), gapLp);
                multiBar.addView(multiChip(
                        I18n.tr("Снять", "Clear", "Limpiar"),
                        0xff2b3040, 0xfff5f6fa, v -> {
                            selectedKeys.clear();
                            onMultiSelectionChanged(host, pageIndex);
                        }), gapLp);
                int selCount = selectedKeys.size();
                multiImageChip = multiChip(
                        I18n.tr("Картинка (" + selCount + ")", "Image (" + selCount + ")", "Imagen (" + selCount + ")"),
                        selCount > 0 ? 0xff2e7d32 : 0xff2b3040,
                        selCount > 0 ? Color.WHITE : 0xff8a90a2, v -> {
                            if (!selectedKeys.isEmpty()) {
                                showIconChoicesForTargets(new java.util.ArrayList<>(selectedKeys));
                            }
                        });
                multiBar.addView(multiImageChip, gapLp);
                multiEditChip = multiChip(
                        I18n.tr("Изменить (" + selCount + ")", "Edit (" + selCount + ")", "Editar (" + selCount + ")"),
                        selCount > 0 ? 0xff3759c8 : 0xff2b3040,
                        selCount > 0 ? Color.WHITE : 0xff8a90a2, v -> {
                            if (!selectedKeys.isEmpty()) editSelectedKeys();
                        });
                multiBar.addView(multiEditChip, gapLp);
                multiBar.addView(multiChip("✕", 0xff2b3040, 0xfff5f6fa, v -> {
                    multiSelectMode = false;
                    selectedKeys.clear();
                    renderPreview(host, pageIndex);
                    renderCurrentTab();
                }));
            }
            android.widget.HorizontalScrollView multiScroll = new android.widget.HorizontalScrollView(activity);
            multiScroll.setHorizontalScrollBarEnabled(false);
            multiScroll.setBackgroundColor(toolbarBg);
            multiScroll.addView(multiBar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            frame.addView(multiScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        LinearLayout keysWrap = new LinearLayout(activity);
        keysWrap.setOrientation(LinearLayout.VERTICAL);
        keysWrap.setGravity(Gravity.CENTER_VERTICAL);
        if (previewStyle != null) keysWrap.setBackground(drawables.render(previewStyle,previewStyle.surface("backgroundColor"),paletteDark,new android.graphics.drawable.ColorDrawable(bg)));
        keysWrap.setPadding(dp(4), dp(4), dp(4), dp(6));
        if (!picking) {
            keysWrap.setMinimumHeight(minPreviewKeysHeightPx > 0 ? minPreviewKeysHeightPx : dp(198));
            keysWrap.post(() -> {
                int h = keysWrap.getHeight();
                if (h > minPreviewKeysHeightPx) minPreviewKeysHeightPx = h;
            });
            if (animateNextPreviewSwap && host == previewHost) {
                animateNextPreviewSwap = false;
                keysWrap.setAlpha(0.35f);
                keysWrap.animate().alpha(1f).setDuration(100L).start();
            }
        }
        LinearLayout.LayoutParams fixedKeysLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        if (pageIndex == NUMBER_PAD_PAGE) {
            if (tryAttachLiveMirror(frame, pageIndex, picking)) {
                if (!picking) {
                    String groupTitle = I18n.tr("Сдвиг всего блока", "Move all pad labels", "Mover todo el bloque");
                    Button movePad = fullWidthButton(groupTitle);
                    movePad.setOnClickListener(v -> editKey(groupTitle, ThemeStudioEngine.NUMBER_PAD_GROUP));
                    frame.addView(movePad);
                }
                host.addView(frame);
                return;
            }
            addSymbolRows(keysWrap, pageIndex, keyBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius);
            if (!picking) {
                String groupTitle = I18n.tr("Сдвиг всего блока", "Move all pad labels", "Mover todo el bloque");
                Button movePad = fullWidthButton(groupTitle);
                movePad.setOnClickListener(v -> editKey(groupTitle, ThemeStudioEngine.NUMBER_PAD_GROUP));
                keysWrap.addView(movePad);
            }
            frame.addView(keysWrap, fixedKeysLp);
            host.addView(frame);
            return;
        }

        if (tryAttachLiveMirror(frame, pageIndex, picking)) {
            host.addView(frame);
            return;
        }

        if ((pageIndex == 1 || pageIndex == 2) && addSymbolRows(keysWrap, pageIndex, keyBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius)) {
            frame.addView(keysWrap, fixedKeysLp);
            host.addView(frame);
            return;
        }

        if (pageIndex == 0 && addRealLetterRows(keysWrap, keyBg, funcBg, accent, textColor, brandColor, secColor, tf, secTf, mainSp, hintSp, gapH, gapV, radius, eff)) {
            frame.addView(keysWrap, fixedKeysLp);
            host.addView(frame);
            return;
        }

        String[] rows = I18n.tr("ru", "en", "es").equals("ru")
                ? new String[]{"1234567890", "йцукенгшщзхъ", "фывапролджэ", "⇧ячсмитьбю⌫"}
                : new String[]{"1234567890", "qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫"};
        if (pageIndex == 1) rows = new String[]{"1234567890", "@#₽&_-()=%", "{\"*':/!?+⌫"};
        if (pageIndex == 2) rows = new String[]{"$€¥¢©®™~¿", "⇥[]{}<>^¡", "1`;÷\\|¦¬⌫"};
        for (int r = 0; r < rows.length; r++) {
            String[][] pairs = new String[rows[r].length()][2];
            for (int i = 0; i < pairs.length; i++) {
                pairs[i][0] = rows[r].substring(i, i + 1);
                if (pageIndex != 0) {
                    if (r == 2 && i == 0) pairs[i][0] = pageIndex == 1 ? "{&=" : "123";
                    continue;
                }
                if (r == 1 && i < 10) pairs[i][1] = String.valueOf((i + 1) % 10);
                if (r == 2) pairs[i][1] = "!@#$%^&*()_".substring(i, i + 1);
            }
            keysWrap.addView(buildPreviewRow(pairs, keyBg, pressedBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius, r == 0));
        }

        LinearLayout bottomRow = new LinearLayout(activity);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        bottomRow.addView(buildPreviewKey(pageIndex == 0 ? "123" : "abc", null, 1.35f, funcBg, textColor, secColor, tf, mainSp * 0.68f, hintSp, gapH, gapV, radius));
        if (pageIndex == 0) bottomRow.addView(buildPreviewKey("En/Ru", null, 1.35f, funcBg, textColor, secColor, tf, mainSp * 0.56f, hintSp, gapH, gapV, radius));
        if (pageIndex != 2) bottomRow.addView(buildPreviewKey(",", null, .7f, keyBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius));
        String spaceLabel = (eff.showSpacebarBrand == ThemeStudioEngine.OFF) ? "" : "SwiftKey";
        bottomRow.addView(buildPreviewKey(spaceLabel, null, 2.95f, simulatePressed ? pressedBg : keyBg, brandColor, secColor, tf, 10.5f * scale, hintSp, gapH, gapV, radius));
        for (String key : pageIndex == 2 ? new String[]{"×", "§", "¶", "°"} : new String[]{"."}) {
            bottomRow.addView(buildPreviewKey(key, null, .85f, keyBg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius));
        }
        bottomRow.addView(buildPreviewKey("↵", null, 1.35f, accent, Color.WHITE, secColor, tf, mainSp * 0.85f, hintSp, gapH, gapV, radius));

        keysWrap.addView(bottomRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        frame.addView(keysWrap);
        host.addView(frame);
    }

    private boolean readSwiftKeyBoolPref(String key, boolean defaultValue) {
        try {
            android.content.SharedPreferences prefs = android.preference.PreferenceManager.getDefaultSharedPreferences(activity);
            if (prefs != null && prefs.contains(key)) {
                return prefs.getBoolean(key, defaultValue);
            }
            Context de = activity.createDeviceProtectedStorageContext();
            android.content.SharedPreferences dePrefs = android.preference.PreferenceManager.getDefaultSharedPreferences(de);
            if (dePrefs != null && dePrefs.contains(key)) {
                return dePrefs.getBoolean(key, defaultValue);
            }
        } catch (Throwable ignored) {
        }
        return defaultValue;
    }

    private Typeface resolvePreviewTypeface(StudioStyle style, String keyType, String field,
                                            ThemeStudioEngine.ThemeConfig eff) {
        org.json.JSONObject ts = style != null ? style.textStyleObj(keyType, field) : null;
        boolean baseBold = ts != null && ts.optBoolean("bold", false);
        boolean baseItalic = ts != null && ts.optBoolean("italic", false);
        boolean baseLight = ts != null && ts.optBoolean("light", false);
        boolean useBold = eff.bold == ThemeStudioEngine.DEFAULT_MODE ? baseBold : (eff.bold == ThemeStudioEngine.ON);
        boolean useItalic = eff.italic == ThemeStudioEngine.DEFAULT_MODE ? baseItalic : (eff.italic == ThemeStudioEngine.ON);
        boolean useLight = eff.light == ThemeStudioEngine.DEFAULT_MODE ? baseLight : (eff.light == ThemeStudioEngine.ON);
        int tfStyle = Typeface.NORMAL;
        if (useBold && useItalic) tfStyle = Typeface.BOLD_ITALIC;
        else if (useBold) tfStyle = Typeface.BOLD;
        else if (useItalic) tfStyle = Typeface.ITALIC;
        Typeface liveTf = "top_text_style".equals(field)
                ? ThemeStudioRuntime.liveHintTypeface()
                : ThemeStudioRuntime.liveMainTypeface();
        if (liveTf != null) {
            return (eff.bold == ThemeStudioEngine.DEFAULT_MODE
                    && eff.italic == ThemeStudioEngine.DEFAULT_MODE
                    && eff.light == ThemeStudioEngine.DEFAULT_MODE)
                    ? liveTf
                    : Typeface.create(liveTf, tfStyle);
        }
        return useLight ? Typeface.create("sans-serif-light", tfStyle) : Typeface.defaultFromStyle(tfStyle);
    }

    private java.util.List<app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row> selectVisibleLetterRows(
            app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Layout layout,
            boolean showNumberRow, boolean showEmojiKey, boolean showArrows) {
        java.util.List<app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row> mainRows = new java.util.ArrayList<>();
        java.util.List<app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row> spaceRows = new java.util.ArrayList<>();
        app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row arrowRow = null;
        for (var row : layout.rows) {
            if (row.keys.isEmpty()) continue;
            if (row.flags == 0x3) {
                if (showNumberRow) mainRows.add(row);
                continue;
            }
            if (row.flags == 0x1) {
                if (arrowRow == null) arrowRow = row;
                continue;
            }
            boolean hasSpace = false;
            for (var k : row.keys) {
                if (k.isSpacebar()) {
                    hasSpace = true;
                    break;
                }
            }
            if (hasSpace) {
                spaceRows.add(row);
            } else if (spaceRows.isEmpty()) {
                mainRows.add(row);
            }
        }
        app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row chosenSpace = null;
        for (var sr : spaceRows) {
            boolean hasSmiley = false, hasGlobe = false, hasSpecial = false;
            for (var k : sr.keys) {
                String lbl = k.label != null ? k.label : "";
                if ("icon_smiley".equals(lbl)) hasSmiley = true;
                else if ("icon_LayoutSwitchingKey".equals(lbl)) hasGlobe = true;
                else if (".com".equals(lbl) || "@".equals(lbl) || "/".equals(lbl)) hasSpecial = true;
            }
            if (!hasSpecial && !hasGlobe && hasSmiley == showEmojiKey) {
                chosenSpace = sr;
                break;
            }
        }
        if (chosenSpace == null && !spaceRows.isEmpty()) chosenSpace = spaceRows.get(0);
        if (chosenSpace != null) mainRows.add(chosenSpace);
        if (showArrows && arrowRow != null) mainRows.add(arrowRow);
        return mainRows;
    }

    private Typeface currentSecTypeface = Typeface.DEFAULT;
    private int currentRowHeightDp = 38;

    private boolean addRealLetterRows(LinearLayout host, int keyBg, int funcBg, int accent,
                                      int textColor, int brandColor, int secColor,
                                      Typeface tf, Typeface secTf, float mainSp, float hintSp,
                                      int gapH, int gapV, float radius,
                                      ThemeStudioEngine.ThemeConfig eff) {
        String entry = app.morphe.extension.swiftkey.CustomLayoutsRuntime.previewLetterEntry(activity, ThemeStudioRuntime.previewConfigFor(config).boundLayoutPreset);
        byte[] bytes = app.morphe.extension.swiftkey.CustomLayoutsRuntime.readLayoutBytes(activity, entry);
        if (bytes == null || bytes.length == 0) return false;
        try {
            String layoutCacheKey = entry + ":" + bytes.length + ":" + java.util.Arrays.hashCode(bytes);
            var layout = parsedLayoutCache.get(layoutCacheKey);
            if (layout == null) {
                layout = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.parseZlib(bytes);
                if (entry != null && entry.contains("_kirhe")) {
                    app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.optionalizeNumberRow(layout);
                }
                parsedLayoutCache.put(layoutCacheKey, layout);
            }
            if (layout == null || layout.rows.isEmpty()) return false;
            boolean showNumberRow = readSwiftKeyBoolPref("pref_keyboard_show_number_row", false);
            boolean showEmojiKey = readSwiftKeyBoolPref("pref_dedicated_emoji_key", true);
            boolean showArrows = readSwiftKeyBoolPref("pref_arrows_key", false);
            boolean showVoiceKey = readSwiftKeyBoolPref("pref_voice_enabled", true);
            var visibleRows = selectVisibleLetterRows(layout, showNumberRow, showEmojiKey, showArrows);
            if (visibleRows.isEmpty()) return false;

            int baseRowDp = visibleRows.size() <= 4 ? 44 : 38;
            float rowScaleSp = visibleRows.size() <= 4 ? mainSp : Math.max(13f, mainSp * 0.92f);
            float liveMainRatio = ThemeStudioRuntime.liveMainTextSizeRatio();
            float liveHintRatio = ThemeStudioRuntime.liveHintTextSizeRatio();
            float scaledSpDensity = activity.getResources().getDisplayMetrics().scaledDensity;
            if (liveMainRatio > 0f && scaledSpDensity > 0f) {
                float capped = Math.min(0.54f, liveMainRatio);
                rowScaleSp = (dp(baseRowDp) * capped * (eff.fontScalePercent / 100f)) / scaledSpDensity;
            }
            float effHintSp = hintSp;
            if (liveHintRatio > 0f && scaledSpDensity > 0f) {
                float cappedH = Math.min(0.25f, liveHintRatio);
                effHintSp = (dp(baseRowDp) * cappedH * (eff.secondaryFontScalePercent / 100f)) / scaledSpDensity;
            }
            currentSecTypeface = secTf;
            for (var source : visibleRows) {
                boolean isNumberRow = source.flags == 0x3;
                double hFactor = (source.height > 0.4 && source.height <= 1.3) ? source.height : 1.0;
                if (isNumberRow) {
                    currentRowHeightDp = Math.max(36, (int) Math.round(baseRowDp * Math.max(hFactor, 0.96)));
                } else {
                    currentRowHeightDp = Math.max(34, (int) Math.round(baseRowDp * hFactor));
                }
                float rowKeySp = (float) (rowScaleSp * (isNumberRow ? 0.88 : Math.min(1.0, hFactor / 0.95)));
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (var key : source.keys) {
                    boolean space = key.isSpacebar();
                    String label = space
                            ? ((eff.showSpacebarBrand == ThemeStudioEngine.OFF) ? "" : "SwiftKey")
                            : previewKeyDisplayText(key);
                    String hint = space ? "" : previewKeyHintText(key, showEmojiKey, showVoiceKey);
                    float w = (float) (key.width > 0.05 ? key.width : 10.0);
                    boolean isEnter = "↵".equals(label) || "⏎".equals(label);
                    boolean isFunc = "123".equals(label) || "abc".equals(label) || "En/Ru".equals(label)
                            || "⇧".equals(label) || "⌫".equals(label) || "{&=".equals(label)
                            || "☺".equals(label) || "🌐".equals(label)
                            || ",".equals(label) || ".".equals(label)
                            || "<".equals(label) || ">".equals(label) || "‹".equals(label) || "›".equals(label)
                            || "↑".equals(label) || "↓".equals(label) || "◀".equals(label) || "▶".equals(label)
                            || ThemeStudioRuntime.isLanguageLabel(label);
                    int bg = isEnter ? accent : (isFunc ? funcBg : keyBg);
                    int fg = isEnter ? Color.WHITE : (space ? brandColor : textColor);
                    float keySp = space ? (13.0f * (eff.fontScalePercent / 100f))
                            : (label.length() >= 3 ? rowKeySp * 0.64f : (label.length() == 2 ? rowKeySp * 0.78f : rowKeySp));
                    row.addView(buildPreviewKey(label, hint.isEmpty() ? null : hint, w, bg, fg, secColor,
                            tf, keySp, effHintSp, gapH, gapV, radius, false));
                }
                host.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            currentRowHeightDp = 38;
            boolean hasOptionalNumberRow = false;
            for (var r : layout.rows) {
                if (r.flags == 0x3) {
                    hasOptionalNumberRow = true;
                    break;
                }
            }
            if (hasOptionalNumberRow && !showNumberRow) {
                TextView note = new TextView(activity);
                note.setText(I18n.tr(
                        "Ряд цифр скрыт (выключен в настройках SwiftKey → Раскладка и клавиши)",
                        "Number row hidden (off in SwiftKey Settings → Layout & keys)",
                        "Fila numérica oculta (desactivada en ajustes de SwiftKey)"));
                note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                note.setTextColor(secColor);
                note.setGravity(Gravity.CENTER);
                note.setPadding(dp(4), dp(3), dp(4), 0);
                host.addView(note, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            return true;
        } catch (Throwable ignored) {
            currentRowHeightDp = 38;
            return false;
        }
    }

    private static String symbolEntry(int page) {
        return page == 1 ? "keyboard_layout_symbols_top_row" : page == 2 ? "keyboard_layout_symbols_alt" : "keyboard_layout_symbols";
    }

    private boolean addSymbolRows(LinearLayout host, int pageIndex, int keyBg, int textColor, int secColor,
                                  Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius) {
        byte[] bytes = app.morphe.extension.swiftkey.CustomLayoutsRuntime.readLayoutBytes(
                activity, symbolEntry(pageIndex));
        if (bytes == null) return false;
        try {
            var layout = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.parseZlib(bytes);
            for (var source : layout.rows.subList(0, Math.min(4, layout.rows.size()))) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (var key : source.keys) {
                    String label = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.keyDisplayText(key);
                    String hint = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.hintPreviewText(key);
                    boolean pad = pageIndex == NUMBER_PAD_PAGE && ThemeStudioEngine.isPadPreviewKey(label, key.width);
                    float keySp = key.isSpacebar() ? (mainSp * 0.48f)
                            : (label.length() >= 3 ? mainSp * 0.58f : (label.length() == 2 ? mainSp * 0.72f : mainSp));
                    row.addView(buildPreviewKey(key.isSpacebar() ? "SwiftKey" : label,
                            hint.isEmpty() ? null : hint, (float) key.width, keyBg, textColor, secColor,
                            tf, keySp, hintSp, gapH, gapV, radius, pad));
                }
                host.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            return !layout.rows.isEmpty();
        } catch (java.io.IOException ignored) {
            return false;
        }
    }

    private View buildPreviewRow(String[][] pairs, int keyBg, int pressedBg, int textColor, int secColor,
                                 Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius,
                                 boolean highlightMiddle) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < pairs.length; i++) {
            int bg = (highlightMiddle && simulatePressed && i == 3) ? pressedBg : keyBg;
            String glyph = pairs[i][0];
            boolean multi = glyph.length() > 1;
            boolean action = "⇧".equals(glyph) || "⌫".equals(glyph);
            float w = (multi || action) ? 1.35f : 1f;
            float sp = multi ? mainSp * 0.62f : (action ? mainSp * 0.85f : mainSp);
            pressedCell = highlightMiddle && simulatePressed && i == 3;
            row.addView(buildPreviewKey(glyph, pairs[i][1], w, bg, textColor, secColor, tf, sp, hintSp, gapH, gapV, radius));
            pressedCell = false;
        }
        return row;
    }

    private View buildPreviewKey(String main, String hint, float weight, int bg, int textColor, int secColor,
                                 Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius) {
        return buildPreviewKey(main, hint, weight, bg, textColor, secColor, tf, mainSp, hintSp, gapH, gapV, radius, false);
    }

    private static String previewKeyDisplayText(app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Key key) {
        if (key == null) return "";
        if (key.isSpacebar()) return "␣";
        String lbl = key.label != null ? key.label : "";
        if (!lbl.isEmpty() && !lbl.startsWith("icon_") && !lbl.startsWith("label_")) {
            return lbl;
        }
        return app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.keyDisplayText(key);
    }

    private static String previewKeyHintText(app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Key key,
                                             boolean showEmojiKey, boolean showVoiceKey) {
        if (key == null || key.hint == null || key.hint.isEmpty()) return "";
        if ("icon_CommaKey".equals(key.hint) || "icon_VoiceKey".equals(key.hint) || "icon_MicrophoneKey".equals(key.hint)) {
            return showVoiceKey ? "🎤" : "";
        }
        if ("icon_IMEGoKeyTop".equals(key.hint)) {
            return showEmojiKey ? "" : "☺";
        }
        return app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.hintPreviewText(key);
    }

    private static String themeIconName(String label) {
        if (label == null) return null;
        switch (label) {
            case "⇧": return "lowercase";
            case "⌫": return "backspace";
            case "↵":
            case "⏎": return "enter";
            case "☺": return "smiley";
            case "🎤": return "microphone";
            case "‹":
            case "<": return "arrow_left";
            case "›":
            case ">": return "arrow_right";
            case "↑": return "arrow_up";
            case "↓": return "arrow_down";
            case "⇥": return "tab";
            case "⚙": return "settings";
            default: return null;
        }
    }

    private android.graphics.drawable.Drawable resolveThemeIcon(String label) {
        if (previewStyle == null || drawables == null) return null;
        String iconKey = themeIconName(label);
        if (iconKey == null) return null;
        org.json.JSONObject ref = previewStyle.icon(iconKey);
        if (ref == null && "enter".equals(iconKey)) ref = previewStyle.icon("go");
        if (ref == null) return null;
        return drawables.render(previewStyle, ref, paletteDark, null);
    }

    private View buildPreviewKey(String main, String hint, float weight, int bg, int textColor, int secColor,
                                 Typeface tf, float mainSp, float hintSp, int gapH, int gapV, float radius,
                                 boolean numberPad) {
        FrameLayout cell = new FrameLayout(activity);
        ThemeStudioEngine.ThemeConfig eff = previewConfig != null ? previewConfig : config;
        String label = main.isEmpty() ? "SwiftKey" : main;
        String target = ThemeStudioEngine.pageTarget(label, iconPicker != null ? iconPage : previewPage, numberPad);
        int offsetX = eff.mainOffsetX + eff.effectiveLabelOffsetX(target);
        int offsetY = eff.mainOffsetY + eff.effectiveLabelOffsetY(target);
        String type;
        switch (target) {
            case "SwiftKey": type="spacebar"; break;
            case "↵": case "⏎": type="go"; break;
            case "⇧": type="shift"; break;
            case "⌫": type="backspace"; break;
            case "123": case "abc": type="123"; break;
            case "‹": case "›": case "<": case ">": case "↑": case "↓": type="arrow"; break;
            case ",": case ".": case "En/Ru": case "{&=": case "☺": case "🌐": type="function"; break;
            default: type="base";
        }
        android.graphics.drawable.Drawable surface = roundRect(bg,radius,0,0);
        if (previewStyle != null) {
            boolean pressed=pressedCell || (simulatePressed && type.equals("spacebar"));
            surface=drawables.render(previewStyle,previewStyle.background(type,pressed),paletteDark,surface);
            Integer ink=previewStyle.color(previewStyle.text(type,"text_style"),paletteDark);
            Integer hintInk=previewStyle.color(previewStyle.text(type,"top_text_style"),paletteDark);
            if (ink!=null && !type.equals("spacebar")) textColor=ink;
            if (hintInk!=null && eff.secondaryTextColor==null) secColor=applyOpacity(hintInk,eff.hideSecondary ? 0 : eff.secondaryOpacityPercent);
        }
        if (eff.seamless == ThemeStudioEngine.ON && surface != null
                && !(surface instanceof android.graphics.drawable.GradientDrawable)
                && !(surface instanceof android.graphics.drawable.ColorDrawable)) {
            final android.graphics.drawable.Drawable inner = surface;
            final int minOverscan = dp(8);
            surface = new android.graphics.drawable.DrawableWrapper(inner) {
                @Override
                public void draw(android.graphics.Canvas canvas) {
                    android.graphics.Rect orig = getBounds();
                    if (orig == null || orig.isEmpty()) return;
                    android.graphics.Rect pad = new android.graphics.Rect();
                    inner.getPadding(pad);
                    int ex = Math.max(minOverscan, Math.max(Math.round(orig.width() * 0.24f), Math.max(pad.left, pad.right) + dp(4)));
                    int ey = Math.max(minOverscan, Math.max(Math.round(orig.height() * 0.26f), Math.max(pad.top, pad.bottom) + dp(4)));
                    int save = canvas.save();
                    canvas.clipRect(orig);
                    inner.setBounds(orig.left - ex, orig.top - ey, orig.right + ex, orig.bottom + ey);
                    try {
                        inner.draw(canvas);
                    } finally {
                        inner.setBounds(orig);
                        canvas.restoreToCount(save);
                    }
                }
            };
        }
        cell.setBackground(surface);
        android.graphics.Rect bgPad = new android.graphics.Rect();
        if (surface != null) surface.getPadding(bgPad);
        cell.setPadding(bgPad.left, Math.min(bgPad.top, dp(2)), bgPad.right, Math.min(bgPad.bottom, dp(1)));
        cell.setContentDescription(label);
        if (multiSelectMode && iconPicker == null && isTargetSelected(target)) {
            cell.setForeground(roundRect(0x333759c8, radius, dp(2), 0xff4f86ff));
        } else if (eff.seamless == ThemeStudioEngine.ON && eff.seamlessBorderColor != null) {
            int bc = applyOpacity(eff.seamlessBorderColor, eff.seamlessBorderOpacityPercent);
            int bw = Math.max(1, Math.round(dpFloat(eff.seamlessBorderWidthDp)));
            cell.setForeground(roundRect(0x00000000, 0f, bw, bc));
        }
        cell.setOnClickListener(v -> {
            if (iconPicker == null) {
                if (multiSelectMode) {
                    if ("SwiftKey".equals(target)) return;
                    toggleTargetSelection(target);
                    renderPreview();
                    renderCurrentTab();
                    return;
                }
                if ("SwiftKey".equals(target)) editSpace(); else editKey(label, target, hint);
                return;
            }
            String sourceId = iconPickerSource;
            iconPicker.dismiss();
            if (sourceId == null) showIconChoices(target);
            else applySavedIcon(target, sourceId);
        });

        boolean showHint = hint != null && !hint.isEmpty()
                && readSwiftKeyBoolPref("pref_should_always_show_top_text", false)
                && !eff.hideSecondary && eff.secondaryOpacityPercent > 0;
        String effectiveAlign = (eff.secondaryAlign != null && !eff.secondaryAlign.isEmpty())
                ? eff.secondaryAlign
                : (previewStyle != null ? previewStyle.topContentAlignment(type) : "CENTER");
        boolean centeredHint = showHint && "CENTER".equals(effectiveAlign);

        boolean space = "SwiftKey".equals(target);
        ThemeStudioRuntime.KeyIconRule customRule = (eff.enabled && (!space || eff.spaceImage))
                ? ThemeStudioRuntime.findSavedKeyIconRule(target)
                : null;
        Bitmap customIcon = customRule != null ? customRule.bitmap : null;
        android.graphics.drawable.Drawable themeIcon = (customIcon == null && !space)
                ? resolveThemeIcon(label)
                : null;
        boolean drawCustomBgWithLabel = customIcon != null && !customIcon.isRecycled()
                && customRule.fillKey && customRule.keepLabel;
        Integer customLabelContrast = (customRule != null && customRule.fillKey)
                ? ThemeStudioRuntime.resolveRuleLabelColor(customRule) : null;
        if (customIcon != null && !customIcon.isRecycled()) {
            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(customIcon);
            if (customRule.fillKey) {
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override public void getOutline(View view, android.graphics.Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                    }
                });
                iv.setClipToOutline(true);
                cell.addView(iv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                Integer iconTint = space
                        ? customRule.tintColor
                        : ThemeStudioRuntime.resolveIconTintColor(customRule, textColor);
                if (iconTint != null) {
                    iv.setColorFilter(iconTint, PorterDuff.Mode.SRC_IN);
                }
                int iconSize = Math.max(dp(12), Math.round(dp(34) * ThemeStudioRuntime.keyIconScale()));
                FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
                if (space) ilp.width = FrameLayout.LayoutParams.MATCH_PARENT;
                cell.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    iv.setTranslationX((right - left) * offsetX / 100f);
                    iv.setTranslationY((bottom - top) * offsetY / 100f);
                });
                cell.addView(iv, ilp);
            }
        }
        if (drawCustomBgWithLabel || (customIcon == null && themeIcon == null)) {
            TextView mainTv = new TextView(activity);
            mainTv.setText(main);
            mainTv.setSingleLine(true);
            mainTv.setMaxLines(1);
            mainTv.setEllipsize(null);
            mainTv.setIncludeFontPadding(false);
            mainTv.setTypeface(tf);
            mainTv.setTextScaleX(ThemeStudioRuntime.liveMainTextScaleX());
            mainTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, mainSp * eff.labelScale(target));
            int effectiveTextColor = (drawCustomBgWithLabel && customLabelContrast != null)
                    ? customLabelContrast : textColor;
            mainTv.setTextColor(effectiveTextColor);
            if (drawCustomBgWithLabel && customLabelContrast != null) {
                int lum = ((effectiveTextColor >> 16) & 0xFF) * 299
                        + ((effectiveTextColor >> 8) & 0xFF) * 587
                        + (effectiveTextColor & 0xFF) * 114;
                mainTv.setShadowLayer(dp(2), 0, dp(1), lum > 140000 ? 0xB0000000 : 0x99FFFFFF);
            }
            mainTv.setGravity(showHint ? (Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL) : Gravity.CENTER);
            boolean isTallDigit = showHint && main != null && main.length() == 1 && Character.isDigit(main.charAt(0));
            final float baseShiftY = isTallDigit ? (mainTv.getPaint().descent() * 0.80f) : 0f;
            cell.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                mainTv.setTranslationX((right - left) * offsetX / 100f);
                mainTv.setTranslationY((bottom - top) * offsetY / 100f + baseShiftY);
            });
            if (showHint) {
                mainTv.setPadding(0, dp(centeredHint ? 12 : (isTallDigit ? 10 : 8)), 0, isTallDigit ? 0 : dp(2));
            }
            cell.addView(mainTv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else if (customIcon == null && themeIcon != null) {
            ImageView iv = new ImageView(activity);
            iv.setImageDrawable(themeIcon.mutate());
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Integer iconTint = previewStyle != null ? previewStyle.iconColor(type, paletteDark) : null;
            if (iconTint != null) {
                iv.setColorFilter(iconTint, PorterDuff.Mode.SRC_IN);
            }
            int iconSize = Math.max(dp(12), Math.round(dp(showHint ? 18 : 22) * (eff.fontScalePercent / 100f) * eff.labelScale(target)));
            int iconGravity = showHint ? (Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL) : Gravity.CENTER;
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(iconSize, iconSize, iconGravity);
            if (showHint) ilp.bottomMargin = dp(4);
            cell.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                iv.setTranslationX((right - left) * offsetX / 100f);
                iv.setTranslationY((bottom - top) * offsetY / 100f);
            });
            cell.addView(iv, ilp);
        }

        if (showHint) {
            float keyHintScale = eff.hintScale(target);
            int keyHintOffX = eff.secondaryOffsetX + eff.hintOffsetX(target);
            int keyHintOffY = eff.secondaryOffsetY + eff.hintOffsetY(target);
            android.graphics.drawable.Drawable hintIcon = resolveThemeIcon(hint);
            if (hintIcon != null) {
                ImageView hiv = new ImageView(activity);
                hiv.setImageDrawable(hintIcon.mutate());
                hiv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int hintTint = "☺".equals(hint)
                        ? (previewStyle != null && previewStyle.iconColor("shift", paletteDark) != null
                                ? previewStyle.iconColor("shift", paletteDark) : textColor)
                        : secColor;
                hiv.setColorFilter(hintTint, PorterDuff.Mode.SRC_IN);
                int hSize = Math.max(dp(10), Math.round(dp(13) * (eff.secondaryFontScalePercent / 100f) * keyHintScale));
                int align = centeredHint ? (Gravity.TOP | Gravity.CENTER_HORIZONTAL) : (Gravity.TOP | Gravity.END);
                FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(hSize, hSize, align);
                hlp.setMargins(dp(2), dp(2), dp(3), 0);
                cell.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    hiv.setTranslationX((right - left) * keyHintOffX / 100f);
                    hiv.setTranslationY((bottom - top) * keyHintOffY / 100f);
                });
                cell.addView(hiv, hlp);
            } else {
                TextView hintTv = new TextView(activity);
                hintTv.setText(hint);
                hintTv.setSingleLine(true);
                hintTv.setIncludeFontPadding(false);
                hintTv.setTypeface(currentSecTypeface);
                hintTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, hintSp * keyHintScale);
                hintTv.setTextColor(customLabelContrast != null
                        ? ((customLabelContrast & 0x00FFFFFF) | 0xD8000000) : secColor);
                boolean dualHint = hint.indexOf(' ') >= 0 || hint.length() >= 3;
                int align = (centeredHint || dualHint)
                        ? (Gravity.TOP | Gravity.CENTER_HORIZONTAL)
                        : (Gravity.TOP | Gravity.END);
                FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, align);
                hlp.setMargins(dp(1), dp(1), dp(2), 0);
                cell.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    hintTv.setTranslationX((right - left) * keyHintOffX / 100f);
                    hintTv.setTranslationY((bottom - top) * keyHintOffY / 100f);
                });
                cell.addView(hintTv, hlp);
            }
        }

        int ml = 0, mt = 0, mr = 0, mb = 0;
        boolean typeSeamless = (previewStyle != null && previewStyle.isSeamless("base"))
                || eff.seamless == ThemeStudioEngine.ON;
        if (previewStyle == null || surface instanceof android.graphics.drawable.ColorDrawable) {
            ml = typeSeamless ? 0 : dp(1);
            mr = typeSeamless ? 0 : dp(1);
            mt = dp(1);
            mb = dp(1);
        }
        if (eff.keyGapH != 0f || eff.keyGapV != 0f) {
            int gh = Math.max(0, Math.round(dpFloat(eff.keyGapH * 0.5f)));
            int gv = Math.max(0, Math.round(dpFloat(eff.keyGapV * 0.5f)));
            ml = Math.max(0, ml + gh);
            mr = Math.max(0, mr + gh);
            mt = Math.max(0, mt + gv);
            mb = Math.max(0, mb + gv);
        }
        FrameLayout slot = new FrameLayout(activity);
        FrameLayout.LayoutParams cellLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        cellLp.setMargins(ml, mt, mr, mb);
        slot.addView(cell, cellLp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(currentRowHeightDp), weight);
        return wrapWithMargins(slot, lp);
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

    private void addSelectedKeysCard(boolean startOnHint) {
        if (!multiSelectMode || selectedKeys.isEmpty()) return;
        String first = selectedKeys.iterator().next();
        int initSize = Math.round(100 * config.labelScale(first));
        int initOffX = config.labelOffsetX(first);
        int initOffY = config.labelOffsetY(first);
        int initHintSize = Math.round(100 * config.hintScale(first));
        int initHintOffX = config.hintOffsetX(first);
        int initHintOffY = config.hintOffsetY(first);
        controlsHost.addView(sectionCard(
                I18n.tr("Выбранные клавиши (" + selectedKeys.size() + ")",
                        "Selected keys (" + selectedKeys.size() + ")",
                        "Teclas seleccionadas (" + selectedKeys.size() + ")"),
                card -> {
                    LinearLayout mainGroup = new LinearLayout(activity);
                    mainGroup.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout hintGroup = new LinearLayout(activity);
                    hintGroup.setOrientation(LinearLayout.VERTICAL);

                    LinearLayout switchRow = new LinearLayout(activity);
                    switchRow.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    swLp.bottomMargin = dp(8);
                    Button mainTabBtn = new Button(activity);
                    mainTabBtn.setText(I18n.tr("Основной", "Main", "Principal"));
                    mainTabBtn.setAllCaps(false);
                    Button hintTabBtn = new Button(activity);
                    hintTabBtn.setText(I18n.tr("Доп. символ", "Secondary hint", "Secundario"));
                    hintTabBtn.setAllCaps(false);
                    Runnable refreshTabs = () -> {
                        boolean onHint = hintGroup.getVisibility() == View.VISIBLE;
                        if (onHint) {
                            ModUiStyle.styleSecondaryButton(mainTabBtn, activity, 10);
                            ModUiStyle.stylePrimaryButton(hintTabBtn, activity, 10);
                        } else {
                            ModUiStyle.stylePrimaryButton(mainTabBtn, activity, 10);
                            ModUiStyle.styleSecondaryButton(hintTabBtn, activity, 10);
                        }
                    };
                    mainTabBtn.setOnClickListener(v -> {
                        mainGroup.setVisibility(View.VISIBLE);
                        hintGroup.setVisibility(View.GONE);
                        refreshTabs.run();
                    });
                    hintTabBtn.setOnClickListener(v -> {
                        mainGroup.setVisibility(View.GONE);
                        hintGroup.setVisibility(View.VISIBLE);
                        refreshTabs.run();
                    });
                    LinearLayout.LayoutParams tlp1 = new LinearLayout.LayoutParams(0, dp(36), 1f);
                    tlp1.rightMargin = dp(4);
                    LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, dp(36), 1f);
                    tlp2.leftMargin = dp(4);
                    switchRow.addView(mainTabBtn, tlp1);
                    switchRow.addView(hintTabBtn, tlp2);
                    mainGroup.setVisibility(startOnHint ? View.GONE : View.VISIBLE);
                    hintGroup.setVisibility(startOnHint ? View.VISIBLE : View.GONE);
                    refreshTabs.run();
                    card.addView(switchRow, swLp);

                    mainGroup.addView(intSlider(
                            I18n.tr("Размер выбранных клавиш", "Selected keys size", "Tamaño de teclas seleccionadas"),
                            50, 180, 2, initSize, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 100) config.labelSizes.remove(k);
                                    else config.labelSizes.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    mainGroup.addView(intSlider(
                            I18n.tr("Сдвиг X выбранных (влево/вправо)", "Selected offset X", "Desplazamiento X seleccionado"),
                            -30, 30, 1, initOffX, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 0) config.labelOffsetsX.remove(k);
                                    else config.labelOffsetsX.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    mainGroup.addView(intSlider(
                            I18n.tr("Сдвиг Y выбранных (вверх/вниз)", "Selected offset Y", "Desplazamiento Y seleccionado"),
                            -30, 30, 1, initOffY, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 0) config.labelOffsetsY.remove(k);
                                    else config.labelOffsetsY.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    Button imgSel = fullWidthButton(I18n.tr(
                            "Картинка для выбранных (" + selectedKeys.size() + ")",
                            "Image for selected (" + selectedKeys.size() + ")",
                            "Imagen para seleccionadas (" + selectedKeys.size() + ")"));
                    imgSel.setOnClickListener(v -> showIconChoicesForTargets(new java.util.ArrayList<>(selectedKeys)));
                    mainGroup.addView(imgSel);
                    Button resetSel = fullWidthButton(I18n.tr("Сбросить выбранные", "Reset selected", "Restablecer selección"));
                    resetSel.setOnClickListener(v -> {
                        applyLabels(new java.util.ArrayList<>(selectedKeys), 100, 0, 0);
                        renderCurrentTab();
                    });
                    mainGroup.addView(resetSel);

                    hintGroup.addView(intSlider(
                            I18n.tr("Размер допсимволов выбранных", "Selected hint size", "Tamaño de símbolos"),
                            50, 200, 5, initHintSize, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 100) config.hintSizes.remove(k);
                                    else config.hintSizes.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    hintGroup.addView(intSlider(
                            I18n.tr("Сдвиг допсимволов X выбранных", "Selected hint offset X", "Desplazamiento X"),
                            -30, 50, 1, initHintOffX, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 0) config.hintOffsetsX.remove(k);
                                    else config.hintOffsetsX.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    hintGroup.addView(intSlider(
                            I18n.tr("Сдвиг допсимволов Y выбранных", "Selected hint offset Y", "Desplazamiento Y"),
                            -30, 50, 1, initHintOffY, "%d%%",
                            val -> {
                                for (String t : selectedKeys) {
                                    String k = ThemeStudioEngine.ThemeConfig.labelKey(t);
                                    if (val == 0) config.hintOffsetsY.remove(k);
                                    else config.hintOffsetsY.put(k, val);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    Button resetHintsSel = fullWidthButton(I18n.tr(
                            "Сбросить допсимволы выбранных", "Reset selected hints", "Restablecer símbolos"));
                    resetHintsSel.setOnClickListener(v -> {
                        applyHints(new java.util.ArrayList<>(selectedKeys), 100, 0, 0);
                        renderCurrentTab();
                    });
                    hintGroup.addView(resetHintsSel);

                    card.addView(mainGroup);
                    card.addView(hintGroup);
                }));
    }

    private void renderFontTab() {
        addSelectedKeysCard(false);
        controlsHost.addView(sectionCard(
                I18n.tr("Размер и начертание шрифта", "Font size & weight", "Tamaño y grosor de fuente"),
                card -> {
                    card.addView(intSlider(
                            I18n.tr("Размер основных символов", "Main label size", "Tamaño de etiquetas"),
                            70, 180, 2, config.fontScalePercent, "%d%%",
                            val -> {
                                config.fontScalePercent = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    Button alignAllBtn = fullWidthButton(I18n.tr(
                            "Выровнять все клавиши по основному шрифту",
                            "Match all keys to main font",
                            "Igualar todas las teclas al tamaño principal"));
                    alignAllBtn.setOnClickListener(v -> {
                        config.labelSizes.clear();
                        config.labelOffsetsX.clear();
                        config.labelOffsetsY.clear();
                        markDirty();
                        ThemeStudioRuntime.applyLivePreview(config, true);
                        renderPreview();
                        renderCurrentTab();
                        Toast.makeText(activity,
                                I18n.tr("Все клавиши выровнены по основному шрифту",
                                        "All keys matched to main font",
                                        "Todas las teclas igualadas"),
                                Toast.LENGTH_SHORT).show();
                    });
                    card.addView(alignAllBtn);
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

                    TextView advToggle = new TextView(activity);
                    advToggle.setText((fontAdvancedExpanded ? "▾ " : "▸ ") + I18n.tr(
                            "Расширенные настройки (сдвиги X/Y, курсив, тонкий)",
                            "Advanced settings (X/Y offsets, italic, light)",
                            "Ajustes avanzados (X/Y, cursiva, fina)"));
                    advToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    advToggle.setTypeface(Typeface.DEFAULT_BOLD);
                    advToggle.setTextColor(themeColor(android.R.attr.colorAccent));
                    advToggle.setPadding(dp(2), dp(10), dp(2), dp(4));
                    advToggle.setOnClickListener(v -> {
                        fontAdvancedExpanded = !fontAdvancedExpanded;
                        renderCurrentTab();
                    });
                    card.addView(advToggle);

                    if (fontAdvancedExpanded) {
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
                    }
                }));
    }

    private void renderSpacingTab() {
        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioRuntime.inspectSelectedTheme(activity);
        if (caps != null && (!caps.styleLoaded || !caps.hasPrimaryLayout)) {
            String name = shortActiveThemeName(caps);
            String warnText;
            if (!caps.styleLoaded) {
                warnText = I18n.tr(
                        "⚠ Стиль темы «" + name + "» ещё не считан. Откройте клавиатуру один раз, чтобы проверить её настройки; «Зазор между клавишами» работает уже сейчас.",
                        "⚠ Style for “" + name + "” is not loaded yet. Open the keyboard once to inspect it; Key gap works right away.",
                        "⚠ El estilo de «" + name + "» aún no se ha leído. Abre el teclado una vez; Espacio entre teclas ya funciona.");
            } else {
                warnText = I18n.tr(
                        "⚠ В файле стиля темы «" + name + "» нет секции клавиш: «Бесшовные клавиши» и внутренний отступ (padding) отключены. «Зазор между клавишами» ниже работает сразу.",
                        "⚠ “" + name + "” has no keyboard_keys section in style.json: Seamless keys and inner padding are off. Key gap below works right away.",
                        "⚠ «" + name + "» no tiene sección de teclas en style.json: Teclas sin bordes y padding están desactivados. Espacio entre teclas funciona siempre.");
            }
            TextView warn = label(warnText, 12, android.R.attr.textColorPrimary);
            warn.setPadding(dp(10), dp(8), dp(10), dp(8));
            warn.setBackground(roundRect(
                    isSystemDark() ? 0xFF2D2414 : 0xFFFFF6E0,
                    dp(10), dp(1), isSystemDark() ? 0xFF6B5022 : 0xFFE5BA5D));
            warn.setTextColor(isSystemDark() ? 0xFFFFDF9E : 0xFF5C3D00);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.setMargins(0, 0, 0, dp(10));
            controlsHost.addView(warn, wlp);
        }
        controlsHost.addView(sectionCard(
                I18n.tr("Зазор между клавишами", "Key gap", "Espacio entre teclas"),
                card -> {
                    card.addView(intSlider(
                            I18n.tr("По горизонтали", "Horizontal", "Horizontal"),
                            -8, 24, 1, Math.round(config.keyGapH * 2f), "%+.1f dp", 2f,
                            val -> {
                                config.keyGapH = val / 2f;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    card.addView(intSlider(
                            I18n.tr("По вертикали", "Vertical", "Vertical"),
                            -8, 24, 1, Math.round(config.keyGapV * 2f), "%+.1f dp", 2f,
                            val -> {
                                config.keyGapV = val / 2f;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            }));
                    TextView gapNote = label(
                            I18n.tr("Меняет расстояние между самими клавишами в реальном времени на любой теме (минус — ближе, плюс — больше зазор).",
                                    "Adjusts the gap between keys live on any theme (negative = tighter, positive = wider gap).",
                                    "Ajusta el espacio entre teclas en tiempo real en cualquier tema (negativo = más juntas, positivo = mayor espacio)."),
                            12, android.R.attr.textColorSecondary);
                    gapNote.setPadding(0, dp(2), 0, dp(8));
                    card.addView(gapNote);

                    card.addView(triStateSelector(
                            I18n.tr("Бесшовные клавиши (seamless)", "Seamless keys", "Teclas sin bordes"),
                            config.seamless,
                            val -> {
                                config.seamless = val;
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                                renderCurrentTab();
                            }));
                    if (config.seamless == ThemeStudioEngine.ON) {
                        card.addView(colorRow("seamlessBorderColor",
                                I18n.tr("Цвет границ (seamless)", "Seamless border color", "Color de bordes (seamless)"),
                                config.seamlessBorderColor, c -> {
                                    config.seamlessBorderColor = c;
                                    config.enabled = true;
                                    enabledSwitch.setChecked(true);
                                    markDirty();
                                    renderPreview();
                                    renderCurrentTab();
                                }));
                        if (config.seamlessBorderColor != null) {
                            card.addView(intSlider(
                                    I18n.tr("Толщина границ", "Border thickness", "Grosor de bordes"),
                                    1, 6, 1, Math.round(config.seamlessBorderWidthDp * 2f), "%.1f dp", 2f,
                                    val -> {
                                        config.seamlessBorderWidthDp = val / 2f;
                                        config.enabled = true;
                                        enabledSwitch.setChecked(true);
                                        markDirty();
                                        renderPreview();
                                    }));
                            card.addView(intSlider(
                                    I18n.tr("Прозрачность границ", "Border opacity", "Opacidad de bordes"),
                                    10, 100, 5, config.seamlessBorderOpacityPercent, "%d%%",
                                    val -> {
                                        config.seamlessBorderOpacityPercent = val;
                                        config.enabled = true;
                                        enabledSwitch.setChecked(true);
                                        markDirty();
                                        renderPreview();
                                    }));
                        }
                    }
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Внутренний отступ содержимого (padding)", "Inner key padding", "Margen interior (padding)"),
                card -> {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0, 0, 0, dp(8));
                    row.addView(label(I18n.tr("Переопределять внутренний отступ", "Override inner padding", "Sobrescribir padding interior"),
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

                    final View[] slidersRef = new View[2];
                    View hSlider = intSlider(
                            I18n.tr("По горизонтали (left/right)", "Horizontal (left/right)", "Horizontal (izq/der)"),
                            0, 32, 1, Math.round(config.padH * 2f), "%.1f dp", 2f,
                            val -> {
                                config.padH = val / 2f;
                                if (!config.paddingOverride) {
                                    config.paddingOverride = true;
                                    sw.setChecked(true);
                                    if (slidersRef[0] != null) slidersRef[0].setAlpha(1f);
                                    if (slidersRef[1] != null) slidersRef[1].setAlpha(1f);
                                }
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
                                if (!config.paddingOverride) {
                                    config.paddingOverride = true;
                                    sw.setChecked(true);
                                    if (slidersRef[0] != null) slidersRef[0].setAlpha(1f);
                                    if (slidersRef[1] != null) slidersRef[1].setAlpha(1f);
                                }
                                config.enabled = true;
                                enabledSwitch.setChecked(true);
                                markDirty();
                                renderPreview();
                            });
                    slidersRef[0] = hSlider;
                    slidersRef[1] = vSlider;
                    hSlider.setAlpha(config.paddingOverride ? 1f : 0.45f);
                    vSlider.setAlpha(config.paddingOverride ? 1f : 0.45f);
                    card.addView(hSlider);
                    card.addView(vSlider);

                    TextView padNote = label(
                            I18n.tr("Задаёт отступ от краёв клавиши до букв и иконок внутри (пишется в style.json).",
                                    "Sets inner padding from key edges to letters and icons inside (written to style.json).",
                                    "Define el margen interior desde los bordes de la tecla hasta las letras e iconos (se guarda en style.json)."),
                            12, android.R.attr.textColorSecondary);
                    padNote.setPadding(0, dp(2), 0, 0);
                    card.addView(padNote);
                }));
    }

    private void renderColorsTab() {
        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioRuntime.inspectSelectedTheme(activity);
        boolean textures = (sourceStyle != null && sourceStyle.hasTextures())
                || (caps != null && caps.hasLockedSurfaces());
        boolean adaptive = caps != null && caps.isDynamicAdaptive;
        boolean styleLoaded = caps != null && caps.styleLoaded;
        controlsHost.addView(sectionCard(
                I18n.tr("Совместимость темы", "Theme compatibility", "Compatibilidad del tema"),
                card -> {
            String name = shortActiveThemeName(caps);
            String badge;
            if (!styleLoaded) {
                badge = I18n.tr("Стиль темы «" + name + "» ещё не считан. Откройте клавиатуру один раз, чтобы проверить доступные цвета.",
                        "Style for “" + name + "” is not loaded yet. Open the keyboard once to inspect available colors.",
                        "El estilo de «" + name + "» aún no se ha leído. Abre el teclado una vez para comprobar los colores.");
            } else if (adaptive && textures) {
                java.util.List<String> locked = lockedSurfaceNames(caps, true, true, true);
                String itemsStr = locked.isEmpty() ? I18n.tr("клавиши", "keys", "teclas") : joinHumanList(locked);
                badge = I18n.tr("В теме «" + name + "» включены динамические цвета Android, а " + itemsStr + " заданы картинками. «Однотонная заливка» откроет перекраску этих элементов.",
                        "“" + name + "” uses Android dynamic colors, and " + itemsStr + " are drawn with images. Solid fills unlock recoloring those elements.",
                        "«" + name + "» usa colores dinámicos de Android y " + itemsStr + " usan imágenes. Relleno sólido desbloquea sus colores.");
            } else if (adaptive) {
                badge = I18n.tr("В теме «" + name + "» включены динамические цвета Android (Material You) — система подбирает палитру под обои.",
                        "“" + name + "” uses Android dynamic colors (Material You) — the system picks the palette from your wallpaper.",
                        "«" + name + "» usa colores dinámicos de Android (Material You) según el fondo de pantalla.");
            } else if (textures && config.forceFlatColors) {
                badge = I18n.tr("В теме «" + name + "» включена «Однотонная заливка»: перекраска всех поверхностей открыта, иконки сохранены.",
                        "Solid fills are enabled on “" + name + "”: all surface colors are unlocked while keeping icons.",
                        "Relleno sólido activado en «" + name + "»: todos los colores de superficie están desbloqueados.");
            } else if (textures) {
                java.util.List<String> imgList = lockedSurfaceNames(caps, true, false, true);
                java.util.List<String> gradList = lockedSurfaceNames(caps, false, true, true);
                String detail;
                if (!imgList.isEmpty() && !gradList.isEmpty()) {
                    detail = I18n.tr(
                            joinHumanList(lockedSurfaceNames(caps, true, true, true)) + " заданы картинками и градиентом",
                            joinHumanList(lockedSurfaceNames(caps, true, true, true)) + " are drawn with images and gradients",
                            joinHumanList(lockedSurfaceNames(caps, true, true, true)) + " usan imágenes y degradados");
                } else if (!imgList.isEmpty()) {
                    detail = I18n.tr(
                            ruAssignedPhrase(imgList, false),
                            joinHumanList(imgList) + " are drawn with images",
                            joinHumanList(imgList) + " usan imágenes");
                } else if (!gradList.isEmpty()) {
                    detail = I18n.tr(
                            ruAssignedPhrase(gradList, true),
                            joinHumanList(gradList) + " use gradients",
                            joinHumanList(gradList) + " usan degradados");
                } else {
                    detail = I18n.tr("часть поверхностей задана картинками", "some surfaces use images", "algunas superficies usan imágenes");
                }
                badge = I18n.tr("В теме «" + name + "» " + detail + ". Включите «Однотонную заливку», чтобы менять их цвета (иконки сохранятся).",
                        "In “" + name + "”, " + detail + ". Enable Solid fills to recolor them (icons stay intact).",
                        "En «" + name + "», " + detail + ". Activa Relleno sólido para cambiar sus colores (se conservan los iconos).");
            } else {
                badge = I18n.tr("В теме «" + name + "» все доступные поверхности векторные — цвета меняются без «Однотонной заливки».",
                        "All available surfaces in “" + name + "” are vector — colors can be changed without Solid fills.",
                        "Todas las superficies disponibles en «" + name + "» son vectoriales: puedes cambiar colores directamente.");
            }
            TextView badgeTv = label(badge, 12, android.R.attr.textColorSecondary);
                    badgeTv.setPadding(0, 0, 0, dp(textures ? 8 : 2));
                    card.addView(badgeTv);

            if (textures || config.forceFlatColors) {
                        LinearLayout flatRow = new LinearLayout(activity);
                        flatRow.setOrientation(LinearLayout.HORIZONTAL);
                        flatRow.setGravity(Gravity.CENTER_VERTICAL);
                        flatRow.addView(label(
                                I18n.tr("Однотонная заливка", "Switch to flat colors", "Usar colores planos"),
                                13, android.R.attr.textColorPrimary),
                                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        Switch flatSw = new Switch(activity);
                        flatSw.setChecked(config.forceFlatColors);
                        flatSw.setOnCheckedChangeListener((btn, checked) -> {
                            config.forceFlatColors = checked;
                    onColorEdited();
                        });
                        flatRow.addView(flatSw);
                        card.addView(flatRow);
                    }
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Палитра темы (palette)", "Theme palette", "Paleta del tema"),
                card -> {
                    card.addView(colorRow("backgroundColor", I18n.tr("Фон клавиатуры", "Keyboard background", "Fondo del teclado"),
                            config.backgroundColor, c -> {
                                config.backgroundColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("keyBgColor", I18n.tr("Фон клавиш", "Key background", "Fondo de teclas"),
                            config.keyBgColor, c -> {
                                config.keyBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("funcKeyBgColor", I18n.tr("Функциональные клавиши", "Function keys", "Teclas de función"),
                            config.funcKeyBgColor, c -> {
                                config.funcKeyBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("keyPressedColor", I18n.tr("Цвет при нажатии", "Key pressed", "Tecla pulsada"),
                            config.keyPressedColor, c -> {
                                config.keyPressedColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("textColor", I18n.tr("Основной текст", "Main text", "Texto principal"),
                            config.textColor, c -> {
                                config.textColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("secondaryTextColor", I18n.tr("Допсимволы", "Secondary hints", "Símbolos secundarios"),
                            config.secondaryTextColor, c -> {
                                config.secondaryTextColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("accentColor", I18n.tr("Акцент", "Accent", "Acento"),
                            config.accentColor, c -> {
                                config.accentColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("toolbarBgColor", I18n.tr("Панель инструментов", "Toolbar background", "Fondo de barra"),
                            config.toolbarBgColor, c -> {
                                config.toolbarBgColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("candidateTextColor", I18n.tr("Текст подсказок и буфера", "Candidate & clipboard text", "Texto de sugerencias"),
                            config.candidateTextColor, c -> {
                                config.candidateTextColor = c;
                                onColorEdited();
                            }));
                    card.addView(colorRow("spacebarBrandColor", I18n.tr("Подпись на пробеле", "Spacebar branding", "Texto de barra espaciadora"),
                            config.spacebarBrandColor, c -> {
                                config.spacebarBrandColor = c;
                                onColorEdited();
                            }));
                    LinearLayout autoContrastRow = new LinearLayout(activity);
                    autoContrastRow.setOrientation(LinearLayout.HORIZONTAL);
                    autoContrastRow.setGravity(Gravity.CENTER_VERTICAL);
                    autoContrastRow.setPadding(0, dp(6), 0, dp(4));
                    LinearLayout autoContrastText = new LinearLayout(activity);
                    autoContrastText.setOrientation(LinearLayout.VERTICAL);
                    autoContrastText.addView(label(
                            I18n.tr("Автоконтраст пробела и подсказок", "Auto-contrast spacebar & suggestions", "Contraste automático"),
                            14, android.R.attr.textColorPrimary));
                    autoContrastText.addView(label(
                            I18n.tr("Подтягивает цвет надписи на пробеле и верхней панели, если они сливаются с фоном.",
                                    "Adjusts spacebar and top bar text when contrast against background is too low.",
                                    "Ajusta el texto de espacio y sugerencias si el contraste es bajo."),
                            11, android.R.attr.textColorSecondary));
                    autoContrastRow.addView(autoContrastText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    Switch autoContrastSw = new Switch(activity);
                    autoContrastSw.setChecked(config.autoContrastTopAndSpace);
                    autoContrastSw.setOnCheckedChangeListener((btn, checked) -> {
                        config.autoContrastTopAndSpace = checked;
                        onColorEdited();
                    });
                    autoContrastRow.addView(autoContrastSw);
                    card.addView(autoContrastRow);
                    card.addView(triStateSelector(
                            I18n.tr("Показывать надпись на пробеле", "Show spacebar brand", "Mostrar marca en espacio"),
                            config.showSpacebarBrand,
                            val -> {
                                config.showSpacebarBrand = val;
                                config.spaceImage = false;
                                onColorEdited();
                            }));
                }));
    }

    private void onColorEdited() {
        config.enabled = true;
        enabledSwitch.setChecked(true);
        markDirty();
        updateThemeLimitsBanner();
        renderPreview();
        renderCurrentTab();
    }

    private void renderSecondaryTab() {
        addSelectedKeysCard(true);
        controlsHost.addView(sectionCard(
                I18n.tr("Дополнительные символы", "Secondary characters", "Símbolos secundarios"),
                card -> {
                    card.addView(label(I18n.tr(
                            "Видимостью подсказок управляет переключатель SwiftKey «Символы долгого нажатия»: «Раскладка и клавиши → Символы долгого нажатия». Здесь можно только настроить их вид.",
                            "Hint visibility is controlled by SwiftKey's own \"Long-press symbols\" switch (Layout & keys → Long-press symbols). Here you can only tune how they look.",
                            "La visibilidad la controla el interruptor «Símbolos de pulsación larga» de SwiftKey; aquí solo se ajusta su aspecto."),
                            13, android.R.attr.textColorSecondary));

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

    private String boundLayoutDisplayName(String code) {
        if (code == null || code.isEmpty()) {
            return I18n.tr("По умолчанию (как в SwiftKey)", "Default (SwiftKey)", "Predeterminado");
        }
        switch (code) {
            case "none": return I18n.tr("Отключено (не менять раскладку)", "Disabled (keep layout)", "Desactivado");
            case "stock": return I18n.tr("Стандартная RU + EN (4 ряда)", "Standard RU + EN (4 rows)", "Estándar RU + EN");
            case "kirhe_tufi_arr": return I18n.tr("Кирхе кастом Tufi (стрелки)", "Kirhe Custom Tufi (arrows)", "Kirhe Custom Tufi");
            case "kirhe_arr": return I18n.tr("Kirhe (стрелки)", "Kirhe (arrows)", "Kirhe (flechas)");
            case "kirhe_ruen_arr": return I18n.tr("Kirhe RU+EN (стрелки)", "Kirhe RU+EN (arrows)", "Kirhe RU+EN");
            case "win_arr": return I18n.tr("Стандартная (стрелки)", "Standard (arrows)", "Estándar (flechas)");
            default: return code;
        }
    }

    private void showBoundLayoutPicker() {
        final String[] codes = {"", "kirhe_tufi_arr", "kirhe_arr", "kirhe_ruen_arr", "win_arr", "none"};
        final String[] titles = {
                I18n.tr("По умолчанию", "Default", "Predeterminado"),
                I18n.tr("Кирхе кастом Tufi (стрелки)", "Kirhe Custom Tufi (arrows)", "Kirhe Custom Tufi"),
                I18n.tr("Kirhe (стрелки)", "Kirhe (arrows)", "Kirhe"),
                I18n.tr("Kirhe RU+EN (стрелки)", "Kirhe RU+EN (arrows)", "Kirhe RU+EN"),
                I18n.tr("Стандартная (стрелки)", "Standard (arrows)", "Estándar"),
                I18n.tr("Отключено", "Disabled", "Desactivado")
        };
        final String[] descs = {
                I18n.tr("Без привязки — используется ваша раскладка SwiftKey",
                        "Unbound — uses your current SwiftKey layout",
                        "Sin vincular — usa tu distribución actual"),
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.describeLayout("kirhe_tufi_arr"),
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.describeLayout("kirhe_arr"),
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.describeLayout("kirhe_ruen_arr"),
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.describeLayout("win_arr"),
                I18n.tr("Не переключать раскладку при смене темы",
                        "Keep your current layout when switching themes",
                        "No cambiar la distribución con el tema")
        };
        int subColor = ModUiStyle.secondaryTextColor(activity);
        CharSequence[] items = new CharSequence[codes.length];
        for (int i = 0; i < codes.length; i++) {
            String entry = app.morphe.extension.swiftkey.CustomLayoutsRuntime.previewLetterEntry(activity, codes[i]);
            boolean custom = app.morphe.extension.swiftkey.CustomLayoutsRuntime.hasOverride(activity, entry);
            boolean preset = !codes[i].isEmpty() && !"none".equals(codes[i]);
            String language = entry.contains("_en_") || entry.contains("qwerty") || entry.contains("english") ? "EN"
                    : entry.contains("_ru_") || entry.contains("russian") ? "RU" : "";
            String prefix = preset && !language.isEmpty() ? language + " · " : "";
            String full = titles[i] + "\n" + prefix + (custom && preset ? I18n.tr("Изменённая раскладка", "Modified layout", "Distribución modificada") : descs[i]);
            android.text.SpannableString sp = new android.text.SpannableString(full);
            int start = titles[i].length() + 1;
            sp.setSpan(new android.text.style.RelativeSizeSpan(0.82f), start, sp.length(), 0);
            sp.setSpan(new android.text.style.ForegroundColorSpan(subColor), start, sp.length(), 0);
            items[i] = sp;
        }
        int checked = 0;
        String cur = config.boundLayoutPreset != null ? config.boundLayoutPreset : "";
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(cur)) {
                checked = i;
                break;
            }
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Раскладка для этой темы", "Layout bound to this theme", "Diseño para este tema"))
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    app.morphe.extension.swiftkey.CustomLayoutsRuntime.resetManualCards();
                    config.boundLayoutPreset = codes[which];
                    previewPage = 0;
                    config.enabled = true;
                    enabledSwitch.setChecked(true);
                    markDirty();
                    dialog.dismiss();
                    renderPreview();
                    renderCurrentTab();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void renderFilesTab() {
        controlsHost.addView(sectionCard(
                I18n.tr("Привязка раскладки к теме", "Bind layout to theme", "Vincular diseño al tema"),
                card -> {
                    card.addView(label(
                            I18n.tr("Автоматически включает выбранную раскладку (RU и EN) при выборе этой темы.",
                                    "Automatically switches to the chosen layout (RU & EN) whenever this theme is active.",
                                    "Cambia automáticamente al diseño elegido cuando este tema está activo."),
                            12, android.R.attr.textColorSecondary));
                    TextView curLbl = label(
                            I18n.tr("Сейчас: ", "Current: ", "Actual: ") + boundLayoutDisplayName(config.boundLayoutPreset),
                            13, android.R.attr.textColorPrimary);
                    curLbl.setPadding(0, dp(6), 0, dp(8));
                    card.addView(curLbl);
                    Button pickLayoutBtn = fullWidthButton(
                            I18n.tr("Выбрать раскладку для этой темы", "Choose layout for this theme", "Elegir diseño"));
                    pickLayoutBtn.setOnClickListener(v -> showBoundLayoutPicker());
                    card.addView(pickLayoutBtn);
                }));

        controlsHost.addView(sectionCard(
                I18n.tr("Быстрые пресеты", "Quick presets", "Ajustes rápidos"),
                card -> {
                    LinearLayout row1 = new LinearLayout(activity);
                    row1.setOrientation(LinearLayout.HORIZONTAL);
                    row1.addView(presetBtn("AMOLED", () -> {
                        config.enabled = true;
                        if (sourceStyle != null && sourceStyle.hasTextures()) {
                            config.forceFlatColors = true;
                        }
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
                    row2.addView(presetBtn(I18n.tr("Чистый пробел", "Clean spacebar", "Barra limpia"), () -> {
                        config.enabled = true;
                        config.hideSecondary = false;
                        config.showSpacebarBrand = ThemeStudioEngine.OFF;
                        config.spaceImage = false;
                        onPresetApplied();
                    }), equalLp(0));
                    card.addView(row2, r2lp);
                }));

        java.util.List<ThemeStudioRuntime.KeyIconRule> existingIconRules = ThemeStudioRuntime.listKeyIconRules(activity);
        boolean iconsOpen = filesIconsExpanded != null ? filesIconsExpanded : !existingIconRules.isEmpty();
        TextView iconsSpoiler = new TextView(activity);
        String countSuffix = existingIconRules.isEmpty() ? "" : (" (" + existingIconRules.size() + ")");
        iconsSpoiler.setText((iconsOpen ? "▾ " : "▸ ") + I18n.tr(
                "Расширенные: свои иконки и картинки (PNG / JPG)" + countSuffix,
                "Advanced: custom icons & images (PNG / JPG)" + countSuffix,
                "Avanzado: iconos e imágenes (PNG / JPG)" + countSuffix));
        iconsSpoiler.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        iconsSpoiler.setTypeface(Typeface.DEFAULT_BOLD);
        iconsSpoiler.setTextColor(themeColor(android.R.attr.colorAccent));
        iconsSpoiler.setPadding(dp(12), dp(10), dp(12), dp(10));
        iconsSpoiler.setBackground(roundRect(
                isSystemDark() ? 0xFF1D2028 : 0xFFF2F4F8,
                dp(12), dp(1), isSystemDark() ? 0xFF2D313D : 0xFFDCE1E8));
        iconsSpoiler.setOnClickListener(v -> {
            filesIconsExpanded = !iconsOpen;
            renderCurrentTab();
        });
        LinearLayout.LayoutParams isLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        isLp.setMargins(0, 0, 0, dp(8));
        controlsHost.addView(iconsSpoiler, isLp);

        if (iconsOpen) controlsHost.addView(sectionCard(
                I18n.tr("Свои иконки и картинки (PNG / JPG)", "Custom icons & images (PNG / JPG)", "Iconos e imágenes (PNG / JPG)"),
                card -> {
                    java.util.List<ThemeStudioRuntime.KeyIconRule> rules = existingIconRules;

                    TextView info = label(
                            I18n.tr("Заменяет надпись или фон любой клавиши (Й, En/Ru, 123, пробел и др.) на свою картинку.",
                                    "Replaces any key label or keycap (En/Ru, 123, spacebar, letters) with a custom image.",
                                    "Reemplaza la etiqueta o fondo de cualquier tecla por tu imagen."),
                            12, android.R.attr.textColorSecondary);
                    info.setPadding(0, 0, 0, dp(6));
                    card.addView(info);

                    TextView sizeBanner = label(
                            I18n.tr("Рекомендуемый размер: обычная клавиша — 128×128 или 256×256 px (1:1), пробел — 512×128 px (4:1). Режимы: «Иконка» (вместо буквы), «Заполнить» (картинка без буквы) и «Фон + текст» (картинка на клавише, буква и подсказка поверх с автоконтрастом).",
                                    "Recommended size: regular key 128×128 or 256×256 px (1:1), spacebar 512×128 px (4:1). Modes: Icon (replaces letter), Fill key (image only), and Bg + text (image under the letter with auto-contrast).",
                                    "Tamaño recomendado: tecla 128×128 o 256×256 px (1:1), espacio 512×128 px (4:1). Modos: Icono, Rellenar y Fondo + texto con autocontraste."),
                            11, android.R.attr.textColorPrimary);
                    sizeBanner.setPadding(dp(10), dp(8), dp(10), dp(8));
                    sizeBanner.setBackground(roundRect(
                            isSystemDark() ? 0xFF1F2736 : 0xFFEFF5FF,
                            dp(10), dp(1), isSystemDark() ? 0xFF334766 : 0xFFC5D9F7));
                    LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    sblp.setMargins(0, 0, 0, dp(8));
                    card.addView(sizeBanner, sblp);

                    TextView spaceStatus = label(spaceIconStatus(), 14, android.R.attr.textColorPrimary);
                    spaceStatus.setPadding(0, dp(4), 0, dp(8));
                    card.addView(spaceStatus);

                    // Active rules list
                    int accent = themeColor(android.R.attr.colorAccent);
                    int accentLum = ((accent >> 16) & 0xFF) * 299 + ((accent >> 8) & 0xFF) * 587 + (accent & 0xFF) * 114;
                    int activeChipFg = accentLum < 140000 ? Color.WHITE : 0xFF0B1220;
                    for (ThemeStudioRuntime.KeyIconRule rule : rules) {
                        LinearLayout ruleBox = new LinearLayout(activity);
                        ruleBox.setOrientation(LinearLayout.VERTICAL);
                        ruleBox.setPadding(dp(8), dp(6), dp(8), dp(6));
                        ruleBox.setBackground(roundRect(
                                isSystemDark() ? 0xFF23252D : 0xFFF4F6F9,
                                dp(10), dp(1), isSystemDark() ? 0xFF343742 : 0xFFDCE1E8));
                        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        rlp.setMargins(0, 0, 0, dp(6));

                        LinearLayout row = new LinearLayout(activity);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);

                        ImageView preview = new ImageView(activity);
                        preview.setImageBitmap(rule.bitmap);
                        if (!rule.fillKey && rule.tintColor != null) {
                            preview.setColorFilter(rule.tintColor, PorterDuff.Mode.SRC_IN);
                        }
                        preview.setScaleType(rule.fillKey ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
                        preview.setPadding(rule.fillKey ? 0 : dp(4), rule.fillKey ? 0 : dp(4),
                                rule.fillKey ? 0 : dp(4), rule.fillKey ? 0 : dp(4));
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
                        lblTv.setMaxLines(2);
                        lblTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        txtCol.addView(lblTv);
                        String countPrefix = rule.matchKeys.length > 1
                                ? I18n.tr(rule.matchKeys.length + " кл. · ", rule.matchKeys.length + " keys · ", rule.matchKeys.length + " teclas · ")
                                : "";
                        String dimInfo = countPrefix
                                + (rule.bitmap != null ? (rule.bitmap.getWidth() + "×" + rule.bitmap.getHeight() + " px") : "")
                                + (rule.hasAlpha
                                ? I18n.tr(" · PNG", " · PNG", " · PNG")
                                : I18n.tr(" · без прозрачности", " · opaque", " · opaca"));
                        txtCol.addView(label(dimInfo, 11, android.R.attr.textColorSecondary));
                        row.addView(txtCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        final String ruleId = rule.id;
                        final String ruleLabel = rule.label;
                        final String[] ruleKeys = rule.matchKeys;
                        final int curMode = rule.displayMode();

                        TextView modeChip = new TextView(activity);
                        modeChip.setText(iconModeTitle(curMode));
                        modeChip.setSingleLine(true);
                        modeChip.setGravity(Gravity.CENTER);
                        modeChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                        modeChip.setTypeface(Typeface.DEFAULT_BOLD);
                        boolean activeFill = curMode != ThemeStudioRuntime.ICON_MODE_ICON;
                        modeChip.setTextColor(activeFill ? activeChipFg : themeColor(android.R.attr.textColorPrimary));
                        modeChip.setPadding(dp(8), dp(5), dp(8), dp(5));
                        modeChip.setBackground(roundRect(
                                activeFill ? accent : (isSystemDark() ? 0xFF2D303A : 0xFFE4E7EC),
                                dp(8), 0, 0));
                        modeChip.setOnClickListener(v -> {
                            ThemeStudioRuntime.setKeyIconMode(activity, ruleId, nextIconMode(curMode));
                            renderPreview();
                            renderCurrentTab();
                        });
                        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        mlp.setMargins(dp(4), 0, dp(6), 0);
                        row.addView(modeChip, mlp);

                        Button delBtn = pillButton("×");
                        delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        delBtn.setTextColor(0xFFE53935);
                        delBtn.setPadding(0, 0, 0, 0);
                        delBtn.setBackground(roundRect(
                                isSystemDark() ? 0xFF2A1C1E : 0xFFFFEBEE,
                                dp(8), dp(1), 0x80E53935));
                        preview.setContentDescription(I18n.tr("Назначить на клавишу", "Assign to key", "Asignar a una tecla"));
                        preview.setOnClickListener(v -> showAddIconRuleDialog(ruleId));
                        row.setOnClickListener(v -> {
                            pendingIconRuleLabel = ruleLabel;
                            pendingIconRuleTargets = ruleKeys != null && ruleKeys.length > 1
                                    ? new java.util.ArrayList<>(java.util.Arrays.asList(ruleKeys))
                                    : null;
                            startPickLangIcon(true);
                        });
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
                        ruleBox.addView(row, new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                        if (rule.fillKey) {
                            LinearLayout contrastRow = new LinearLayout(activity);
                            contrastRow.setOrientation(LinearLayout.HORIZONTAL);
                            contrastRow.setGravity(Gravity.CENTER_VERTICAL);
                            contrastRow.setPadding(dp(48), dp(5), 0, 0);

                            TextView cLbl = label(
                                    rule.keepLabel
                                            ? I18n.tr("Цвет текста поверх:", "Text color on top:", "Color del texto:")
                                            : I18n.tr("Цвет подсказки:", "Hint color:", "Color de pista:"),
                                    11, android.R.attr.textColorSecondary);
                            contrastRow.addView(cLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                            final int curColorMode = rule.labelColorMode;
                            TextView colorChip = new TextView(activity);
                            colorChip.setText(labelColorModeTitle(rule));
                            colorChip.setSingleLine(true);
                            colorChip.setGravity(Gravity.CENTER);
                            colorChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                            colorChip.setTypeface(Typeface.DEFAULT_BOLD);
                            Integer resolved = ThemeStudioRuntime.resolveRuleLabelColor(rule);
                            if (resolved != null && resolved == 0xFFFFFFFF) {
                                colorChip.setTextColor(Color.WHITE);
                                colorChip.setBackground(roundRect(0xFF2B2F3A, dp(7), dp(1), 0xFF565E70));
                            } else if (resolved != null) {
                                colorChip.setTextColor(0xFF141414);
                                colorChip.setBackground(roundRect(0xFFF0F2F5, dp(7), dp(1), 0xFFB8C0CC));
                            } else {
                                colorChip.setTextColor(themeColor(android.R.attr.textColorPrimary));
                                colorChip.setBackground(roundRect(
                                        isSystemDark() ? 0xFF2D303A : 0xFFE4E7EC, dp(7), 0, 0));
                            }
                            colorChip.setPadding(dp(8), dp(4), dp(8), dp(4));
                            colorChip.setOnClickListener(v -> {
                                ThemeStudioRuntime.setKeyIconLabelColorMode(activity, ruleId, nextLabelColorMode(curColorMode));
                                renderPreview();
                                renderCurrentTab();
                            });
                            contrastRow.addView(colorChip, new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                            ruleBox.addView(contrastRow, new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        } else {
                            LinearLayout tintRow = new LinearLayout(activity);
                            tintRow.setOrientation(LinearLayout.HORIZONTAL);
                            tintRow.setGravity(Gravity.CENTER_VERTICAL);
                            tintRow.setPadding(dp(48), dp(5), 0, 0);

                            final Integer curRuleTint = rule.tintColor;
                            TextView tLbl = label(formatIconTintLabel(curRuleTint), 11, android.R.attr.textColorSecondary);
                            tintRow.addView(tLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                            View swatch = new View(activity);
                            int swatchFill = curRuleTint != null ? curRuleTint : (isSystemDark() ? 0xFF4A4E5A : 0xFFC5CBD4);
                            swatch.setBackground(roundRect(swatchFill, dp(9), dp(1), 0x66888888));
                            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(18), dp(18));
                            swLp.setMargins(dp(8), 0, 0, 0);
                            tintRow.addView(swatch, swLp);

                            tintRow.setOnClickListener(v -> showColorDialog(
                                    I18n.tr("Цвет иконки", "Icon color", "Color del icono"),
                                    curRuleTint,
                                    chosen -> {
                                        ThemeStudioRuntime.setKeyIconTintColor(activity, ruleId, chosen);
                                        renderPreview();
                                        renderCurrentTab();
                                    }));
                            ruleBox.addView(tintRow, new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        }

                        card.addView(ruleBox, rlp);
                    }

                    Button addBtn = fullWidthButton(I18n.tr(
                            "+ Добавить правило (клавиша → картинка)",
                            "+ Add rule (key → image)",
                            "+ Añadir regla (tecla → imagen)"));
                    addBtn.setOnClickListener(v -> showAddIconRuleDialog());
                    card.addView(addBtn);

                    card.addView(intSlider(
                            I18n.tr("Размер иконок (в режиме «Иконка»)", "Icon size (Icon mode)", "Tamaño (modo Icono)"),
                            40, 100, 2, ThemeStudioRuntime.keyIconScalePercent(), "%d%%",
                            val -> {
                                ThemeStudioRuntime.setKeyIconScalePercent(activity, val);
                                renderPreview();
                            }));

                    LinearLayout tintRow = new LinearLayout(activity);
                    tintRow.setOrientation(LinearLayout.HORIZONTAL);
                    tintRow.setGravity(Gravity.CENTER_VERTICAL);
                    tintRow.setPadding(0, dp(2), 0, dp(2));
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

                    TextView tintNote = label(
                            I18n.tr("Работает только для PNG с прозрачным фоном в режиме «Иконка»; фото и режим «Заполнить» всегда остаются цветными.",
                                    "Applies only to transparent PNGs in Icon mode; photos and Fill-key images always stay full-color.",
                                    "Solo se aplica a PNG transparentes en modo Icono; las fotos siempre conservan su color."),
                            11, android.R.attr.textColorSecondary);
                    tintNote.setPadding(0, 0, 0, dp(8));
                    card.addView(tintNote);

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

                    Button exportBtn = fullWidthButton(I18n.tr("Экспортировать текущую тему", "Export current theme", "Exportar tema actual"));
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
        ThemeStudioRuntime.commitThemePreview();
        boolean ok = ThemeStudioRuntime.saveConfig(activity, config);
        if (ok) {
            saved = snapshot = state();
            dirty = false;
            updateStatusBadge();
            renderPreview();
            Toast.makeText(activity,
                    I18n.tr("Сохранено и применено к открытой клавиатуре",
                            "Saved and applied to the open keyboard",
                            "Guardado y aplicado al teclado abierto"),
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(activity,
                    I18n.tr("Ошибка сохранения настроек темы", "Failed to save theme config", "Error al guardar"),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmReset() {
        CharSequence[] options = new CharSequence[]{
                I18n.tr("Сбросить текущую вкладку", "Reset current tab", "Restablecer pestaña actual"),
                I18n.tr("Сбросить правки этой темы", "Reset this theme's overrides", "Restablecer ajustes de este tema"),
                I18n.tr("Сбросить все правки (сохранить галерею)", "Reset all tweaks (keep gallery)", "Restablecer todo (mantener galería)")
        };

        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Сбросить настройки?", "Reset tweaks?", "¿Restablecer ajustes?"))
                .setItems(options, (d, which) -> {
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
                        if (!config.hasAnyEffect()) config.enabled = false;
                        ThemeStudioRuntime.saveConfig(activity, config);
                        Toast.makeText(activity,
                                I18n.tr("Вкладка сброшена и применена", "Tab reset and applied", "Pestaña restablecida"),
                                Toast.LENGTH_SHORT).show();
                    } else if (which == 1) {
                        ThemeStudioRuntime.resetSelectedTheme(activity);
                        config = ThemeStudioRuntime.loadConfig(activity);
                        selectedPalette = null;
                        Toast.makeText(activity,
                                I18n.tr("Правки темы сброшены к дефолту", "Theme overrides reset to default", "Ajustes del tema restablecidos"),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        ThemeStudioRuntime.resetAllOverrides(activity);
                        config = ThemeStudioRuntime.loadConfig(activity);
                        selectedPalette = null;
                        Toast.makeText(activity,
                                I18n.tr("Все правки сброшены (галерея сохранена)", "All tweaks reset (gallery kept)", "Todos los ajustes restablecidos"),
                                Toast.LENGTH_SHORT).show();
                    }
                    restoring = true;
                    enabledSwitch.setChecked(config.enabled);
                    restoring = false;
                    resetHistory();
                    dirty = false;
                    updateStatusBadge();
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
                testInput.postDelayed(() -> {
                    if (!testInput.isAttachedToWindow() || !testInput.hasFocus()) return;
                    // A hidden keyboard may keep the old letter bitmap until the next Shift.
                    if (previewPage == 0 && dirty && ThemeStudioRuntime.canSwitchKeyboardPage()) {
                        ThemeStudioRuntime.previewKeyboardPage(1);
                    }
                    syncKeyboardPage();
                }, 250);
            }
        });
    }

    private void syncKeyboardPage() {
        if (ThemeStudioRuntime.canSwitchKeyboardPage()) {
            ThemeStudioRuntime.previewKeyboardPage(previewPage);
            scheduleMirrorRefresh();
        }
    }

    private void scheduleMirrorRefresh() {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            if (previewHost == null || liveKeyboardMode) return;
            previewHost.removeCallbacks(mirrorRefreshRunnable);
            previewHost.postDelayed(mirrorRefreshRunnable, 90L);
            previewHost.postDelayed(() -> {
                if (!liveKeyboardMode && previewHost != null && previewHost.isAttachedToWindow()) {
                    refreshLiveMirror();
                }
            }, 300L);
        });
    }

    private void refreshLiveMirror() {
        if (liveKeyboardMode || previewHost == null || !previewHost.isAttachedToWindow()) return;
        if (!ThemeStudioRuntime.canUseLiveMirrorForSelectedTheme()) {
            if (activeMirrorView != null) {
                activeMirrorView = null;
                activeMirrorPage = -1;
                renderPreview();
            }
            return;
        }
        android.view.View liveFrame = ThemeStudioRuntime.findLiveKeyboardFrame();
        if (liveFrame == null) return;
        if (activeMirrorView != null && activeMirrorView.isAttachedToWindow()
                && activeMirrorPage == previewPage
                && ThemeStudioRuntime.currentKeyboardPage() == previewPage) {
            app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snap =
                    app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.captureLiveKeyboard(liveFrame, previewPage);
            if (snap != null) {
                activeMirrorView.updateSnapshot(snap, resolveMirrorTargets(snap, previewPage));
                return;
            }
        }
        renderPreview();
    }

    private boolean tryAttachLiveMirror(LinearLayout frame, int pageIndex, boolean picking) {
        if (!ThemeStudioRuntime.canUseLiveMirrorForSelectedTheme()) {
            android.util.Log.i("ThemeStudio", "mirror skip: live keyboard theme differs from selected theme");
            if (!picking) activeMirrorView = null;
            return false;
        }
        int curPage = ThemeStudioRuntime.currentKeyboardPage();
        if (curPage != pageIndex) {
            android.util.Log.i("ThemeStudio", "mirror skip: page mismatch cur=" + curPage + " want=" + pageIndex);
            if (!picking) activeMirrorView = null;
            return false;
        }
        android.view.View liveFrame = ThemeStudioRuntime.findLiveKeyboardFrame();
        if (liveFrame == null) {
            android.util.Log.i("ThemeStudio", "mirror skip: liveFrame=null");
            if (!picking) activeMirrorView = null;
            return false;
        }
        app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snap =
                app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.captureLiveKeyboard(liveFrame, pageIndex);
        if (snap == null) {
            android.util.Log.i("ThemeStudio", "mirror skip: snap=null frame=" + liveFrame.getClass().getSimpleName()
                    + " " + liveFrame.getWidth() + "x" + liveFrame.getHeight());
            if (!picking) activeMirrorView = null;
            return false;
        }
        java.util.List<String> targets = resolveMirrorTargets(snap, pageIndex);
        MirrorKeyboardView mv = new MirrorKeyboardView(activity, snap, targets);
        frame.addView(mv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (!picking) {
            activeMirrorView = mv;
            activeMirrorPage = pageIndex;
        }
        return true;
    }

    private java.util.List<String> resolveMirrorTargets(
            app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snap, int pageIndex) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>(snap.keys.size());
        java.util.List<app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row> layoutRows = null;
        if (pageIndex == 0) {
            try {
                String entry = app.morphe.extension.swiftkey.CustomLayoutsRuntime.previewLetterEntry(activity, ThemeStudioRuntime.previewConfigFor(config).boundLayoutPreset);
                byte[] bytes = app.morphe.extension.swiftkey.CustomLayoutsRuntime.readLayoutBytes(activity, entry);
                if (bytes != null) {
                    var layout = app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.parseZlib(bytes);
                    if (entry != null && entry.contains("_kirhe")) app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.optionalizeNumberRow(layout);
                    if (layout != null && !layout.rows.isEmpty()) {
                        layoutRows = selectVisibleLetterRows(layout,
                                readSwiftKeyBoolPref("pref_keyboard_show_number_row", false),
                                readSwiftKeyBoolPref("pref_dedicated_emoji_key", true),
                                readSwiftKeyBoolPref("pref_arrows_key", false));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        float bw = Math.max(1f, snap.bitmap.getWidth());
        float bh = Math.max(1f, snap.bitmap.getHeight());
        for (var ck : snap.keys) {
            if (ck.target != null && !ck.target.isEmpty()) {
                out.add(ck.target);
                continue;
            }
            float nx = ck.bounds.centerX() / bw;
            float ny = ck.bounds.centerY() / bh;
            String matched = matchIconKeyFromLayout(layoutRows, nx, ny);
            if (matched == null) {
                if (ny > 0.78f) {
                    matched = nx > 0.82f ? "↵" : (nx < 0.20f ? "123" : "☺");
                } else if (ny > 0.54f) {
                    matched = nx < 0.20f ? "⇧" : (nx > 0.80f ? "⌫" : null);
                }
            }
            out.add(matched);
        }
        return out;
    }

    private static String matchIconKeyFromLayout(
            java.util.List<app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row> rows,
            float nx, float ny) {
        if (rows == null || rows.isEmpty()) return null;
        double totalH = 0.0;
        for (var r : rows) totalH += (r.height > 0.4 && r.height <= 1.3) ? r.height : 1.0;
        if (totalH <= 0.0) return null;
        double yAcc = 0.0;
        app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Row bestRow = null;
        double bestDy = 999.0;
        for (var r : rows) {
            double rh = (r.height > 0.4 && r.height <= 1.3) ? r.height : 1.0;
            double cy = (yAcc + rh * 0.5) / totalH;
            double dy = Math.abs(cy - ny);
            if (dy < bestDy) {
                bestDy = dy;
                bestRow = r;
            }
            yAcc += rh;
        }
        if (bestRow == null || bestRow.keys.isEmpty()) return null;
        double totalW = 0.0;
        for (var k : bestRow.keys) totalW += k.width > 0.05 ? k.width : 10.0;
        if (totalW <= 0.0) return null;
        double xAcc = 0.0;
        app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec.Key bestKey = null;
        double bestDx = 999.0;
        for (var k : bestRow.keys) {
            double kw = k.width > 0.05 ? k.width : 10.0;
            double cx = (xAcc + kw * 0.5) / totalW;
            double dx = Math.abs(cx - nx);
            if (dx < bestDx) {
                bestDx = dx;
                bestKey = k;
            }
            xAcc += kw;
        }
        if (bestKey == null) return null;
        return bestKey.isSpacebar() ? "SwiftKey" : previewKeyDisplayText(bestKey);
    }

    private final class MirrorKeyboardView extends View {
        private app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snapshot;
        private java.util.List<String> targets;
        private final android.graphics.Paint bmpPaint = new android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);
        private final android.graphics.Paint selFill = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Paint selStroke = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Rect dst = new android.graphics.Rect();
        private final android.graphics.RectF tmpRect = new android.graphics.RectF();
        private float downX, downY;

        MirrorKeyboardView(Context ctx,
                           app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snapshot,
                           java.util.List<String> targets) {
            super(ctx);
            this.snapshot = snapshot;
            this.targets = targets;
            selFill.setStyle(android.graphics.Paint.Style.FILL);
            selFill.setColor(0x383759C8);
            selStroke.setStyle(android.graphics.Paint.Style.STROKE);
            selStroke.setStrokeWidth(dp(2));
            selStroke.setColor(0xFF4F86FF);
        }

        void updateSnapshot(app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.MirrorSnapshot snap,
                            java.util.List<String> newTargets) {
            boolean sizeChanged = snap.bitmap.getWidth() != snapshot.bitmap.getWidth()
                    || snap.bitmap.getHeight() != snapshot.bitmap.getHeight();
            this.snapshot = snap;
            this.targets = newTargets;
            if (sizeChanged) requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int bw = snapshot != null && !snapshot.bitmap.isRecycled() ? snapshot.bitmap.getWidth() : 1080;
            int bh = snapshot != null && !snapshot.bitmap.isRecycled() ? snapshot.bitmap.getHeight() : 700;
            int h = bw > 0 ? Math.max(dp(120), Math.min(dp(242), Math.round(w * (bh / (float) bw)))) : dp(220);
            setMeasuredDimension(w, h);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            if (snapshot == null || snapshot.bitmap == null || snapshot.bitmap.isRecycled()) return;
            int vw = getWidth();
            int vh = getHeight();
            if (vw <= 0 || vh <= 0) return;
            dst.set(0, 0, vw, vh);
            canvas.drawBitmap(snapshot.bitmap, null, dst, bmpPaint);
            if (multiSelectMode && iconPicker == null && !selectedKeys.isEmpty()) {
                float sx = vw / (float) snapshot.bitmap.getWidth();
                float sy = vh / (float) snapshot.bitmap.getHeight();
                float r = dp(4);
                int n = Math.min(snapshot.keys.size(), targets.size());
                for (int i = 0; i < n; i++) {
                    String t = targets.get(i);
                    if (t != null && isTargetSelected(t)) {
                        android.graphics.RectF kb = snapshot.keys.get(i).bounds;
                        tmpRect.set(kb.left * sx, kb.top * sy, kb.right * sx, kb.bottom * sy);
                        canvas.drawRoundRect(tmpRect, r, r, selFill);
                        canvas.drawRoundRect(tmpRect, r, r, selStroke);
                    }
                }
            }
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent ev) {
            if (snapshot == null || snapshot.bitmap == null || snapshot.bitmap.isRecycled()) return false;
            int action = ev.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                downX = ev.getX();
                downY = ev.getY();
                android.view.ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(true);
                return true;
            }
            if (action == android.view.MotionEvent.ACTION_CANCEL) {
                android.view.ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(false);
                return true;
            }
            if (action == android.view.MotionEvent.ACTION_UP) {
                android.view.ViewParent p = getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(false);
                if (Math.hypot(ev.getX() - downX, ev.getY() - downY) > dp(24)) return true;
                int vw = getWidth();
                int vh = getHeight();
                if (vw <= 0 || vh <= 0) return true;
                float bx = ev.getX() * (snapshot.bitmap.getWidth() / (float) vw);
                float by = ev.getY() * (snapshot.bitmap.getHeight() / (float) vh);
                int hit = -1;
                float bestDist = Float.MAX_VALUE;
                int n = Math.min(snapshot.keys.size(), targets.size());
                for (int i = 0; i < n; i++) {
                    android.graphics.RectF kb = snapshot.keys.get(i).bounds;
                    if (kb.contains(bx, by)) {
                        hit = i;
                        bestDist = 0f;
                        break;
                    }
                    float dx = bx < kb.left ? (kb.left - bx) : (bx > kb.right ? (bx - kb.right) : 0f);
                    float dy = by < kb.top ? (kb.top - by) : (by > kb.bottom ? (by - kb.bottom) : 0f);
                    float d = dx * dx + dy * dy;
                    if (d < bestDist) {
                        bestDist = d;
                        hit = i;
                    }
                }
                if (hit < 0 || bestDist > dp(20) * dp(20)) return true;
                String target = targets.get(hit);
                if (target == null || target.isEmpty()) return true;
                String disp = snapshot.keys.get(hit).label;
                if (disp == null || disp.isEmpty()) disp = target;
                handleMirrorKeyTap(disp, target);
                return true;
            }
            return true;
        }
    }

    private void updateMultiBarButtons() {
        int selCount = selectedKeys.size();
        if (multiImageChip != null) {
            multiImageChip.setText(I18n.tr("Картинка (" + selCount + ")", "Image (" + selCount + ")", "Imagen (" + selCount + ")"));
            multiImageChip.setTextColor(selCount > 0 ? Color.WHITE : 0xff8a90a2);
            multiImageChip.setBackground(roundRect(selCount > 0 ? 0xff2e7d32 : 0xff2b3040, dp(8), 0, 0));
        }
        if (multiEditChip != null) {
            multiEditChip.setText(I18n.tr("Изменить (" + selCount + ")", "Edit (" + selCount + ")", "Editar (" + selCount + ")"));
            multiEditChip.setTextColor(selCount > 0 ? Color.WHITE : 0xff8a90a2);
            multiEditChip.setBackground(roundRect(selCount > 0 ? 0xff3759c8 : 0xff2b3040, dp(8), 0, 0));
        }
    }

    private void onMultiSelectionChanged(LinearLayout host, int pageIndex) {
        if (activeMirrorView != null && activeMirrorView.isAttachedToWindow()) {
            activeMirrorView.invalidate();
            updateMultiBarButtons();
            if (currentTab == TAB_FONT) renderCurrentTab();
        } else {
            renderPreview(host, pageIndex);
            renderCurrentTab();
        }
    }

    private static String selectionKey(String target) {
        if (target == null) return "";
        String t = target.trim();
        if (t.length() == 1) return t.toLowerCase(Locale.ROOT);
        return t;
    }

    private boolean isTargetSelected(String target) {
        if (target == null || selectedKeys.isEmpty()) return false;
        if (selectedKeys.contains(target)) return true;
        String norm = selectionKey(target);
        for (String existing : selectedKeys) {
            if (selectionKey(existing).equals(norm)) return true;
        }
        return false;
    }

    private void toggleTargetSelection(String target) {
        if (target == null || target.isEmpty()) return;
        String norm = selectionKey(target);
        java.util.Iterator<String> it = selectedKeys.iterator();
        boolean removed = false;
        while (it.hasNext()) {
            if (selectionKey(it.next()).equals(norm)) {
                it.remove();
                removed = true;
            }
        }
        if (!removed) selectedKeys.add(target);
    }

    private void addTargetsToSelection(java.util.Collection<String> targets) {
        if (targets == null) return;
        for (String t : targets) {
            if (t != null && !t.isEmpty() && !isTargetSelected(t)) {
                selectedKeys.add(t);
            }
        }
    }

    private void handleMirrorKeyTap(String label, String target) {
        if (iconPicker == null) {
            if (multiSelectMode) {
                toggleTargetSelection(target);
                onMultiSelectionChanged(previewHost, previewPage);
                return;
            }
            if ("SwiftKey".equals(target)) editSpace(); else editKey(label, target);
            return;
        }
        String sourceId = iconPickerSource;
        iconPicker.dismiss();
        if (sourceId == null) showIconChoices(target);
        else applySavedIcon(target, sourceId);
    }

    private AlertDialog iconPicker;
    private LinearLayout iconPreview;
    private int iconPage;

    private void showAddIconRuleDialog() {
        showAddIconRuleDialog(null);
    }

    private String iconPickerSource;

    private void showAddIconRuleDialog(String sourceId) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(body);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Выберите клавишу для иконки", "Pick a key for the PNG icon", "Elige una tecla"))
                .setView(scroll)
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .create();
        if (sourceId == null) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, I18n.tr("Ввести вручную…", "Type label…", "Escribir…"),
                    (d, w) -> showManualIconRuleDialog());
        }
        iconPicker = dialog;
        iconPickerSource = sourceId;
        iconPreview = body;
        iconPage = previewPage;
        dialog.setOnDismissListener(d -> {
            iconPicker = null;
            iconPickerSource = null;
            iconPreview = null;
        });
        renderPreview(body, iconPage);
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
                    showIconChoices(val);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private static String recommendedIconSizeHint(String target) {
        if ("SwiftKey".equals(target)) {
            return I18n.tr(
                    "Рекомендуемый размер для пробела: 512×128 px (формат 4:1).",
                    "Recommended size for spacebar: 512×128 px (4:1 aspect).",
                    "Tamaño recomendado para el espacio: 512×128 px (4:1).");
        }
        String up = target != null ? target.trim().toUpperCase(Locale.ROOT) : "";
        if (up.equals("123") || up.equals("?123") || up.equals("ABC") || up.equals("АБВ")
                || up.contains("EN") || up.contains("RU") || up.equals("↵") || up.equals("⇧") || up.equals("⌫")) {
            return I18n.tr(
                    "Рекомендуемый размер: 192×128 или 256×256 px (PNG с прозрачностью для значка, или любое фото для заполнения клавиши).",
                    "Recommended size: 192×128 or 256×256 px (transparent PNG for icon, or any photo to fill the key).",
                    "Tamaño recomendado: 192×128 o 256×256 px (PNG transparente para icono o foto para rellenar la tecla).");
        }
        return I18n.tr(
                "Рекомендуемый размер для клавиши: 128×128 или 256×256 px (1:1). PNG с прозрачностью — иконка, фото без прозрачности — заполнит всю клавишу.",
                "Recommended key size: 128×128 or 256×256 px (1:1). Transparent PNG shows as an icon; opaque photos fill the keycap.",
                "Tamaño recomendado: 128×128 o 256×256 px (1:1). PNG transparente como icono; fotos opacas rellenan la tecla.");
    }

    private void showIconChoices(String target) {
        showIconChoicesForTargets(java.util.Collections.singletonList(target));
    }

    private void showIconChoicesForTargets(java.util.List<String> targets) {
        if (targets == null || targets.isEmpty()) return;
        final boolean batch = targets.size() > 1;
        final String singleTarget = targets.get(0);
        LinearLayout choices = new LinearLayout(activity);
        choices.setOrientation(LinearLayout.VERTICAL);
        choices.setPadding(dp(16), dp(8), dp(16), dp(8));

        String hintText = batch
                ? I18n.tr(
                        "Картинка применится сразу ко всем выбранным клавишам (" + targets.size() + "). Рекомендуемый размер: 128×128 или 256×256 px (1:1). Выберите ниже, ложить её фоном под буквы или вместо текста.",
                        "Image will apply to all " + targets.size() + " selected keys at once. Recommended size: 128×128 or 256×256 px (1:1). Choose below whether to place it behind letters or replace text.",
                        "La imagen se aplicará a las " + targets.size() + " teclas seleccionadas. Elige abajo si usarla como fondo bajo las letras o en lugar del texto.")
                : recommendedIconSizeHint(singleTarget);
        TextView sizeHint = label(hintText, 12, android.R.attr.textColorPrimary);
        sizeHint.setPadding(dp(10), dp(8), dp(10), dp(8));
        sizeHint.setBackground(roundRect(
                isSystemDark() ? 0xFF1F2736 : 0xFFEFF5FF,
                dp(8), dp(1), isSystemDark() ? 0xFF334766 : 0xFFC5D9F7));
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shLp.setMargins(0, 0, 0, dp(10));
        choices.addView(sizeHint, shLp);

        boolean defaultAsBg = batch || (!"SwiftKey".equalsIgnoreCase(singleTarget)
                && !"⇧".equals(singleTarget) && !"⌫".equals(singleTarget)
                && !"↵".equals(singleTarget) && !"⏎".equals(singleTarget)
                && !"☺".equals(singleTarget) && !"🌐".equals(singleTarget));
        final boolean[] asBackground = {defaultAsBg};
        LinearLayout modeToggleRow = new LinearLayout(activity);
        modeToggleRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView bgModeBtn = new TextView(activity);
        TextView iconModeBtn = new TextView(activity);
        bgModeBtn.setText(I18n.tr("Фоном под текстом", "Under text (keycap)", "Fondo bajo texto"));
        iconModeBtn.setText(I18n.tr("Вместо текста", "Replace text", "Reemplazar texto"));
        for (TextView b : new TextView[]{bgModeBtn, iconModeBtn}) {
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(8), dp(8), dp(8), dp(8));
            b.setSingleLine(true);
            b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
        Runnable syncModeBtns = () -> {
            boolean bgOn = asBackground[0];
            bgModeBtn.setTextColor(bgOn ? Color.WHITE : themeColor(android.R.attr.textColorPrimary));
            bgModeBtn.setBackground(roundRect(bgOn ? 0xFF3759C8 : (isSystemDark() ? 0xFF262A36 : 0xFFE8ECF2), dp(8), 0, 0));
            iconModeBtn.setTextColor(!bgOn ? Color.WHITE : themeColor(android.R.attr.textColorPrimary));
            iconModeBtn.setBackground(roundRect(!bgOn ? 0xFF3759C8 : (isSystemDark() ? 0xFF262A36 : 0xFFE8ECF2), dp(8), 0, 0));
        };
        bgModeBtn.setOnClickListener(v -> { asBackground[0] = true; syncModeBtns.run(); });
        iconModeBtn.setOnClickListener(v -> { asBackground[0] = false; syncModeBtns.run(); });
        syncModeBtns.run();
        LinearLayout.LayoutParams m1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        m1.setMarginEnd(dp(6));
        modeToggleRow.addView(bgModeBtn, m1);
        modeToggleRow.addView(iconModeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams mtLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mtLp.setMargins(0, 0, 0, dp(10));
        choices.addView(modeToggleRow, mtLp);

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(choices);
        String dialogTitle = batch
                ? I18n.tr("Картинка для " + targets.size() + " клавиш",
                        "Image for " + targets.size() + " keys",
                        "Imagen para " + targets.size() + " teclas")
                : I18n.tr("Картинка для «" + singleTarget + "»",
                        "Image for “" + singleTarget + "”",
                        "Imagen para «" + singleTarget + "»");
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(dialogTitle)
                .setView(scroll)
                .setPositiveButton(I18n.tr("Загрузить картинку", "Upload image", "Cargar imagen"), (d, w) -> {
                    pendingIconRuleLabel = singleTarget;
                    pendingIconRuleTargets = batch ? new java.util.ArrayList<>(targets) : null;
                    pendingIconAsBackground = asBackground[0];
                    startPickLangIcon(false);
                })
                .setNegativeButton(android.R.string.cancel, null);
        if (ThemeStudioRuntime.hasAnyKeyIconRule(targets)) {
            builder.setNeutralButton(
                    batch
                            ? I18n.tr("Убрать картинки", "Clear images", "Quitar imágenes")
                            : I18n.tr("Убрать картинку", "Clear image", "Quitar imagen"),
                    (d, w) -> {
                        if (ThemeStudioRuntime.removeKeyIconRulesForTargets(activity, targets)) {
                            renderPreview();
                            renderCurrentTab();
                            Toast.makeText(activity,
                                    I18n.tr("Картинки убраны", "Images removed", "Imágenes quitadas"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
        AlertDialog picker = builder.create();
        java.util.List<ThemeStudioRuntime.KeyIconRule> rules = ThemeStudioRuntime.listPickerIcons(activity);
        if (rules.isEmpty()) {
            choices.addView(label(I18n.tr("Загруженных картинок пока нет", "No uploaded images yet", "Todavía no hay imágenes"),
                    13, android.R.attr.textColorSecondary));
        }
        for (ThemeStudioRuntime.KeyIconRule rule : rules) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            ImageView thumbnail = new ImageView(activity);
            thumbnail.setImageBitmap(rule.bitmap);
            thumbnail.setScaleType(rule.fillKey ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
            row.addView(thumbnail, dp(36), dp(36));
            String meta = rule.bitmap != null ? ("  (" + rule.bitmap.getWidth() + "×" + rule.bitmap.getHeight() + ")") : "";
            TextView name = label(rule.label + meta, 14, android.R.attr.textColorPrimary);
            name.setMaxLines(1);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setPadding(dp(12), 0, 0, 0);
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> {
                picker.dismiss();
                if (batch) applySavedIconForTargets(targets, rule.id, asBackground[0]);
                else applySavedIcon(singleTarget, rule.id, asBackground[0]);
            });
            choices.addView(row, -1, -2);
        }
        picker.show();
    }

    private void applySavedIconForTargets(java.util.List<String> targets, String sourceId, Boolean asBackground) {
        if (ThemeStudioRuntime.reuseKeyIconRuleForTargets(activity, targets, sourceId, asBackground)) {
            applySelectedIcons(targets);
            Toast.makeText(activity,
                    I18n.tr("Картинка применена к " + targets.size() + " клавишам",
                            "Image applied to " + targets.size() + " keys",
                            "Imagen aplicada a " + targets.size() + " teclas"),
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(activity, I18n.tr("Не удалось применить иконку", "Could not apply icon", "No se pudo aplicar el icono"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void applySelectedIcons(java.util.Collection<String> targets) {
        if (targets != null) {
            for (String t : targets) {
                if ("SwiftKey".equals(t)) {
                    config.spaceImage = true;
                    config.showSpacebarBrand = ThemeStudioEngine.DEFAULT_MODE;
                    break;
                }
            }
        }
        config.enabled = true;
        enabledSwitch.setChecked(true);
        ThemeStudioRuntime.saveConfig(activity, config);
        saved = snapshot = state();
        dirty = false;
        updateStatusBadge();
        renderPreview();
        renderCurrentTab();
    }

    private void applySavedIcon(String target, String sourceId) {
        applySavedIcon(target, sourceId, null);
    }

    private void applySavedIcon(String target, String sourceId, Boolean asBackground) {
        if (ThemeStudioRuntime.reuseKeyIconRule(activity, target, sourceId, asBackground)) {
            applySelectedIcon(target);
        } else {
            Toast.makeText(activity, I18n.tr("Не удалось применить иконку", "Could not apply icon", "No se pudo aplicar el icono"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void applySelectedIcon(String target) {
        if ("SwiftKey".equals(target)) {
            config.spaceImage = true;
            config.showSpacebarBrand = ThemeStudioEngine.DEFAULT_MODE;
        }
        config.enabled = true;
        enabledSwitch.setChecked(true);
        ThemeStudioRuntime.saveConfig(activity, config);
        saved = snapshot = state();
        dirty = false;
        updateStatusBadge();
        renderPreview();
        renderCurrentTab();
    }

    private void startPickLangIcon(boolean replacing) {
        replacingIcon = replacing;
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
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Экспорт темы", "Export theme", "Exportar tema"))
                .setMessage(I18n.tr("ZIP сохраняет оформление, текстуры и ваши иконки с назначениями. JSON сохраняет только оформление.",
                        "ZIP includes styling, textures, and your icons with their assignments. JSON includes styling only.",
                        "ZIP incluye el estilo, las texturas y los iconos asignados. JSON solo incluye el estilo."))
                .setPositiveButton(I18n.tr("Сохранить ZIP", "Save ZIP", "Guardar ZIP"), (d, w) -> pickExportFile(true))
                .setNegativeButton(I18n.tr("Только JSON", "JSON only", "Solo JSON"), (d, w) -> pickExportFile(false))
                .setNeutralButton(android.R.string.cancel, null)
                .show();
    }

    private void pickExportFile(boolean zip) {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(zip ? "application/zip" : "application/json");
            intent.putExtra(Intent.EXTRA_TITLE, zip ? "swiftkey-theme.zip" : "style.json");
            activity.startActivityForResult(intent, zip ? REQUEST_EXPORT_THEME_ZIP : REQUEST_EXPORT_THEME);
        } catch (Throwable t) {
            Toast.makeText(activity, I18n.tr("Не удалось открыть сохранение: ", "Save dialog error: ", "Error: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQUEST_IMPORT_THEME) {
            new Thread(() -> {
                byte[] bytes = readUriBytes(uri, ThemeStudioArchive.FILE_LIMIT);
                try {
                    ThemeStudioArchive.Snapshot portable = ThemeStudioArchive.read(bytes);
                    if (portable != null) {
                        activity.runOnUiThread(() -> confirmPortableImport(portable));
                        return;
                    }
                } catch (Exception e) {
                    activity.runOnUiThread(this::showPortableImportError);
                    return;
                }
                ImportedThemePayload payload = bytes != null && bytes.length <= ThemeStudioArchive.FILE_LIMIT
                        ? extractThemePayload(bytes) : null;
                if (payload == null || payload.styleJson == null) {
                    activity.runOnUiThread(() -> showImportLogDialog(
                            I18n.tr("Не удалось импортировать тему", "Could not import theme", "No se pudo importar el tema"),
                            I18n.tr("Не найден style.json. Выберите файл style.json или .zip с папкой темы.",
                                    "style.json not found. Pick a style.json or a .zip containing a theme folder.",
                                    "No se encontró style.json.")));
                    return;
                }
                ThemeJsonSanitizer.SanitizeResult sanitized = ThemeJsonSanitizer.sanitizeJson(payload.styleJson);
                if (!sanitized.isOk() || !ThemeStudioEngine.isValidStyleJson(sanitized.cleanedJson)) {
                    ModJournal.record(ModJournal.Event.THEME_ERROR);
                    String errDetail = sanitized.errorMessage != null
                            ? sanitized.errorMessage
                            : I18n.tr("JSON разобран, но не похож на тему SwiftKey (нет primary_layout / palette / assets).",
                                    "JSON parsed, but does not look like a SwiftKey theme (missing primary_layout / palette / assets).",
                                    "El JSON no parece un tema de SwiftKey.");
                    final String logText = ThemeJsonSanitizer.formatErrorLog(sanitized.fixes, errDetail);
                    activity.runOnUiThread(() -> showImportLogDialog(
                            I18n.tr("Лог импорта темы (ошибка)", "Theme import log (error)", "Registro de importación (error)"),
                            logText));
                    return;
                }
                ThemeJsonSanitizer.AssetReconcileResult reconciled =
                        ThemeJsonSanitizer.reconcileAssets(sanitized.parsed, payload.assets);
                final java.util.List<String> allFixes = new java.util.ArrayList<>(sanitized.fixes);
                allFixes.addAll(reconciled.fixes);
                final java.util.List<String> allWarnings = new java.util.ArrayList<>(sanitized.warnings);
                allWarnings.addAll(reconciled.warnings);

                final String importedName = ThemeStudioRuntime.importGalleryTheme(
                        activity, null, sanitized.cleanedJson, reconciled.assets);
                final boolean ok = importedName != null;
                ModJournal.record(ok ? ModJournal.Event.THEME_IMPORT : ModJournal.Event.THEME_ERROR);
                final int savedAssets = ok ? reconciled.assets.size() : 0;
                activity.runOnUiThread(() -> {
                    if (ok) {
                        config = ThemeStudioRuntime.loadConfig(activity);
                        restoring = true;
                        enabledSwitch.setChecked(config.enabled);
                        restoring = false;
                        saved = snapshot = state();
                        dirty = false;
                        selectedPalette = null;
                        updateStatusBadge();
                        renderPreview();
                        renderCurrentTab();
                        if (!allFixes.isEmpty() || !allWarnings.isEmpty()) {
                            showImportLogDialog(
                                    I18n.tr("Лог импорта темы", "Theme import log", "Registro de importación"),
                                    ThemeJsonSanitizer.formatLog(importedName, allFixes, allWarnings));
                        } else {
                            String msg = savedAssets > 0
                                    ? I18n.tr("Импортирована тема: " + importedName + " (текстур: " + savedAssets + "). Перезапустите клавиатуру.",
                                    "Imported theme: " + importedName + " (assets: " + savedAssets + "). Reopen keyboard.",
                                    "Tema importado: " + importedName)
                                    : I18n.tr("Импортирована тема: " + importedName + ". Переоткройте клавиатуру.",
                                    "Imported theme: " + importedName + ". Reopen keyboard.",
                                    "Tema importado: " + importedName);
                            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }).start();
        } else if (requestCode == REQUEST_PICK_LANG_ICON) {
            final String targetLabel = pendingIconRuleLabel != null ? pendingIconRuleLabel : "En / Ru";
            final java.util.List<String> batchTargets = pendingIconRuleTargets != null
                    ? new java.util.ArrayList<>(pendingIconRuleTargets) : null;
            final Boolean asBg = pendingIconAsBackground;
            pendingIconRuleTargets = null;
            pendingIconAsBackground = null;
            final boolean replace = replacingIcon;
            new Thread(() -> {
                byte[] bytes = readUriBytes(uri);
                boolean ok = (batchTargets != null && !batchTargets.isEmpty())
                        ? ThemeStudioRuntime.addKeyIconRuleForTargets(activity, batchTargets, bytes, asBg)
                        : ThemeStudioRuntime.addKeyIconRule(activity, targetLabel, bytes, asBg);
                activity.runOnUiThread(() -> {
                    if (ok) {
                        if (!replace) {
                            if (batchTargets != null && !batchTargets.isEmpty()) applySelectedIcons(batchTargets);
                            else applySelectedIcon(targetLabel);
                        } else {
                            renderPreview();
                            renderCurrentTab();
                        }
                        String toastMsg = (batchTargets != null && batchTargets.size() > 1)
                                ? I18n.tr("Картинка сохранена для " + batchTargets.size() + " клавиш.",
                                        "Image saved for " + batchTargets.size() + " keys.",
                                        "Imagen guardada para " + batchTargets.size() + " teclas.")
                                : I18n.tr("Иконка сохранена для «" + targetLabel + "».",
                                        "Icon saved for \"" + targetLabel + "\".",
                                        "Icono guardado.");
                        Toast.makeText(activity, toastMsg, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(activity,
                                I18n.tr("Не удалось прочитать картинку (нужен PNG/WebP/JPG до 4 МБ)",
                                        "Could not decode image (expected PNG/WebP/JPG up to 4 MB)",
                                        "Imagen inválida"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }).start();
        } else if (requestCode == REQUEST_EXPORT_THEME || requestCode == REQUEST_EXPORT_THEME_ZIP) {
            boolean zip = requestCode == REQUEST_EXPORT_THEME_ZIP;
            ThemeStudioEngine.ThemeConfig exportConfig = config.copy();
            new Thread(() -> {
                try {
                    byte[] contents = zip
                            ? ThemeStudioArchive.encode(ThemeStudioRuntime.snapshotPortableTheme(activity, exportConfig))
                            : ThemeStudioRuntime.buildExportStyleJson(activity, exportConfig).getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new IllegalStateException("OutputStream is null");
                    out.write(contents);
                }
                ModJournal.record(ModJournal.Event.THEME_EXPORT);
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Тема сохранена", "Theme saved", "Tema guardado"),
                            Toast.LENGTH_LONG).show());
                } catch (Throwable t) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Ошибка экспорта: ", "Export error: ", "Error: ") + t.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }).start();
        }
    }

    private void confirmPortableImport(ThemeStudioArchive.Snapshot portable) {
        if (!ThemeStudioRuntime.hasPortableImportConflict(activity) && !dirty) {
            importPortableTheme(portable);
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Заменить настройки темы?", "Replace theme settings?", "¿Reemplazar los ajustes del tema?"))
                .setMessage(I18n.tr("Архив заменит текущее оформление, текстуры и иконки Студии тем.",
                        "The archive will replace the current styling, textures, and icons in Theme Studio.",
                        "El archivo reemplazará el estilo, las texturas y los iconos de Theme Studio."))
                .setPositiveButton(I18n.tr("Заменить", "Replace", "Reemplazar"), (d, w) -> importPortableTheme(portable))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void importPortableTheme(ThemeStudioArchive.Snapshot portable) {
        new Thread(() -> {
            try {
                ThemeStudioRuntime.applyPortableTheme(activity, portable);
                ModJournal.record(ModJournal.Event.THEME_IMPORT);
                activity.runOnUiThread(() -> {
                    config = ThemeStudioRuntime.loadConfig(activity);
                    selectedPalette = null;
                    enabledSwitch.setChecked(config.enabled);
                    saved = snapshot = state();
                    dirty = false;
                    updateStatusBadge();
                    renderPreview();
                    renderCurrentTab();
                    Toast.makeText(activity, I18n.tr("Тема из ZIP импортирована", "ZIP theme imported", "Tema ZIP importado"),
                            Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                activity.runOnUiThread(this::showPortableImportError);
            }
        }).start();
    }

    private void showImportLogDialog(String title, String logText) {
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(logText)
                .setPositiveButton(android.R.string.ok, null)
                .setNeutralButton(I18n.tr("Копировать лог", "Copy log", "Copiar registro"), (d, w) -> {
                    try {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager)
                                activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(android.content.ClipData.newPlainText("Theme Import Log", logText));
                            Toast.makeText(activity,
                                    I18n.tr("Лог скопирован", "Log copied", "Registro copiado"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                    }
                })
                .show();
    }

    private void showPortableImportError() {
        ModJournal.record(ModJournal.Event.THEME_ERROR);
        Toast.makeText(activity, I18n.tr("Не удалось импортировать ZIP. Проверьте файл темы.",
                "Could not import ZIP. Check the theme file.", "No se pudo importar el ZIP."), Toast.LENGTH_LONG).show();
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
            String skinXml = null;
            String skinPrefix = "";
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
                        } else if (lower.endsWith("skin.xml") && skinXml == null) {
                            byte[] payload = readStream(zis, 1024 * 1024);
                            if (payload != null) {
                                skinXml = new String(payload, StandardCharsets.UTF_8);
                                int slash = norm.lastIndexOf('/');
                                skinPrefix = slash >= 0 ? norm.substring(0, slash + 1) : "";
                            }
                        } else if (lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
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
            if (styleJson == null && skinXml != null) {
                Map<String, byte[]> skinAssets = new LinkedHashMap<>();
                for (Map.Entry<String, byte[]> entry : rawEntries.entrySet()) {
                    String k = entry.getKey();
                    if (!skinPrefix.isEmpty() && k.startsWith(skinPrefix)) {
                        k = k.substring(skinPrefix.length());
                    }
                    skinAssets.put(k, entry.getValue());
                }
                MyKeyboardSkinConverter.ConversionResult converted = MyKeyboardSkinConverter.convert(
                        skinXml, skinAssets, MyKeyboardSkinConverter.ImageProcessor.ANDROID);
                if (converted != null && converted.styleJson != null) {
                    return new ImportedThemePayload(converted.styleJson, converted.assets);
                }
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
        return readUriBytes(uri, 4 * 1024 * 1024);
    }

    private byte[] readUriBytes(Uri uri, int limit) {
        try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            return readStream(in, limit);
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
                dragging = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                dragging = false;
                recordChange();
                ThemeStudioRuntime.applyLivePreview(config, config.hasStyleJsonOverrides());
                ThemeStudioRuntime.invalidateLiveKeyboardView();
                renderPreview();
            }
        });
        wrap.addView(sb);
        return wrap;
    }

    private static String formatSlider(String fmt, int v, float divisor) {
        if (v == 0 && fmt != null && fmt.startsWith("%+")) {
            fmt = "%" + fmt.substring(2);
        }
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
        int accentFg = contrastOnColor(accent);
        for (int i = 0; i < 3; i++) {
            final int v = vals[i];
            boolean sel = (current == v);
            TextView chip = new TextView(activity);
            chip.setText(labels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? accentFg : themeColor(android.R.attr.textColorPrimary));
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
        int accentFg = contrastOnColor(accent);
        for (int i = 0; i < 3; i++) {
            final String v = vals[i];
            boolean sel = v.equals(config.secondaryAlign != null ? config.secondaryAlign : "");
            TextView chip = new TextView(activity);
            chip.setText(labels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? accentFg : themeColor(android.R.attr.textColorPrimary));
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

    private View colorRow(String role, String title, Integer current, ColorConsumer onChange) {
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

        org.json.JSONObject ref=sourceStyle==null?null:sourceStyle.surface(role);
        boolean locked=ref!=null && !config.forceFlatColors && sourceStyle.textured(ref);
        if (locked || sourceStyle==null || !sourceStyle.supports(role)) {
            textCol.removeViewAt(1);
            textCol.addView(label(locked ? I18n.tr("Включите однотонную заливку", "Enable solid fills", "Activa el relleno sólido")
                : I18n.tr("В теме нет этого параметра", "Missing from this theme", "No disponible en este tema"),12,android.R.attr.textColorSecondary));
            row.setEnabled(false);
            row.setAlpha(.72f);
            return row;
        }
        TextView editHint = label(I18n.tr("Изменить", "Edit", "Editar"), 12, android.R.attr.colorAccent);
        row.addView(editHint);
        row.setOnClickListener(v -> showColorDialog(title, current, onChange));
        return row;
    }

    private String formatIconTintLabel(Integer tintColor) {
        String value = tintColor == null
                ? I18n.tr("По теме", "Theme default", "Según el tema")
                : ThemeStudioEngine.formatHex(tintColor);
        return I18n.tr("Цвет иконки: ", "Icon color: ", "Color del icono: ") + value;
    }

    private void showColorDialog(String title, Integer current, ColorConsumer onChange) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(12), dp(18), dp(6));

        int initColor = current != null ? current : 0xFF1A73E8;
        final float[] hsv = new float[3];
        Color.colorToHSV(initColor, hsv);
        final int[] alphaRef = {(initColor >>> 24) & 0xFF};
        final boolean[] updating = {false};

        View liveBar = new View(activity);
        liveBar.setBackground(roundRect(initColor, dp(8), dp(1), 0xFF888888));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(32));
        barLp.setMargins(0, 0, 0, dp(10));
        body.addView(liveBar, barLp);

        SeekBar hueBar = new SeekBar(activity);
        hueBar.setMax(360);
        hueBar.setProgress(Math.round(hsv[0]));
        android.graphics.drawable.GradientDrawable hueGrad = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000});
        hueGrad.setCornerRadius(dp(6));
        hueBar.setProgressDrawable(hueGrad);
        hueBar.setPadding(dp(8), dp(4), dp(8), dp(4));

        SeekBar satBar = new SeekBar(activity);
        satBar.setMax(100);
        satBar.setProgress(Math.round(hsv[1] * 100f));

        SeekBar valBar = new SeekBar(activity);
        valBar.setMax(100);
        valBar.setProgress(Math.round(hsv[2] * 100f));

        EditText hexEt = new EditText(activity);
        hexEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexEt.setHint("#RRGGBB / #AARRGGBB");
        hexEt.setText(current != null ? ThemeStudioEngine.formatHex(current) : "");

        Runnable syncFromHsv = () -> {
            if (updating[0]) return;
            updating[0] = true;
            int col = Color.HSVToColor(alphaRef[0], hsv);
            liveBar.setBackground(roundRect(col, dp(8), dp(1), 0xFF888888));
            hexEt.setText(ThemeStudioEngine.formatHex(col));
            updating[0] = false;
        };

        SeekBar.OnSeekBarChangeListener hsvListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                if (seekBar == hueBar) hsv[0] = progress;
                else if (seekBar == satBar) hsv[1] = progress / 100f;
                else if (seekBar == valBar) hsv[2] = progress / 100f;
                syncFromHsv.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };
        hueBar.setOnSeekBarChangeListener(hsvListener);
        satBar.setOnSeekBarChangeListener(hsvListener);
        valBar.setOnSeekBarChangeListener(hsvListener);

        hexEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updating[0]) return;
                Integer parsed = ThemeStudioEngine.parseHexColor(s.toString());
                if (parsed != null) {
                    updating[0] = true;
                    alphaRef[0] = (parsed >>> 24) & 0xFF;
                    Color.colorToHSV(parsed, hsv);
                    hueBar.setProgress(Math.round(hsv[0]));
                    satBar.setProgress(Math.round(hsv[1] * 100f));
                    valBar.setProgress(Math.round(hsv[2] * 100f));
                    liveBar.setBackground(roundRect(parsed, dp(8), dp(1), 0xFF888888));
                    updating[0] = false;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        body.addView(label(I18n.tr("Оттенок", "Hue", "Tono"), 12, android.R.attr.textColorSecondary));
        body.addView(hueBar);
        body.addView(label(I18n.tr("Насыщенность", "Saturation", "Saturación"), 12, android.R.attr.textColorSecondary));
        body.addView(satBar);
        body.addView(label(I18n.tr("Яркость", "Brightness", "Brillo"), 12, android.R.attr.textColorSecondary));
        body.addView(valBar);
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
        b.setPadding(dp(8), 0, dp(4), 0);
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
