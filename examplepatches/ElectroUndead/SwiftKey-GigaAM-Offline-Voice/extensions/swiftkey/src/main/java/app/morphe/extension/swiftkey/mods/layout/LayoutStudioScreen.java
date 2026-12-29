package app.morphe.extension.swiftkey.mods.layout;

import app.morphe.extension.swiftkey.mods.settings.ModJournal;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiIcons;
import app.morphe.extension.swiftkey.ModUiStyle;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Built-in visual keyboard layout editor ("Layout Studio") hosted inside the existing
 * {@code com.touchtype.installer.none.NoInstaller} activity alongside {@code ModsSettingsScreen}.
 * <p>
 * Keeps the full keyboard preview visible at all times with an inline key editor panel
 * right underneath so moving keys ({@code ←} / {@code →}) and editing labels, popups, hints,
 * or widths updates the live keyboard immediately.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class LayoutStudioScreen {
    private static final String HOST_ACTIVITY = "com.touchtype.installer.none.NoInstaller";
    public static final String EXTRA_LAYOUT_STUDIO = "app.morphe.swiftkey.LAYOUT_STUDIO";
    public static final String EXTRA_ENTRY_NAME = "app.morphe.swiftkey.LAYOUT_ENTRY_NAME";

    /** Replaced with {@code return true;} by the Layout Studio Morphe patch. */
    public static boolean isPatchEnabled() {
        return false;
    }

    private static final int MAX_HISTORY = 40;
    private static final int REQUEST_STUDIO_IMPORT = 0x534D;
    private static final int REQUEST_STUDIO_EXPORT = 0x534E;
    private static final int REQUEST_STUDIO_EXPORT_ZIP = 0x534F;
    private static WeakReference<LayoutStudioScreen> activeScreen = new WeakReference<>(null);

    private static final class HistoryEntry {
        final SwiftKeyLayoutCodec.Layout layout;
        final int rowIndex;
        final int keyIndex;
        final boolean dirty;

        HistoryEntry(SwiftKeyLayoutCodec.Layout layout, int rowIndex, int keyIndex, boolean dirty) {
            this.layout = layout;
            this.rowIndex = rowIndex;
            this.keyIndex = keyIndex;
            this.dirty = dirty;
        }
    }

    private final Activity activity;
    private String currentEntryName;
    private SwiftKeyLayoutCodec.Layout currentLayout;
    private SwiftKeyLayoutCodec.Layout baseLayout;
    private int selectedRowIndex = 1;
    private int selectedKeyIndex = -1;
    private boolean dirty = false;
    private boolean darkMode = false;
    private ThemeStudioRuntime.PreviewPalette activeThemePalette = null;
    private ThemeStudioRuntime.ThemePreviewAssets activeThemeAssets = null;
    private int minPreviewHeightPx = 0;
    private boolean animateNextPreviewSwap = false;
    private boolean suppressFieldWatcher = false;
    private boolean typingBatchActive = false;
    private boolean selectKeyOnTestPress = false;
    private boolean showRawPopupText = false;
    private String lastLetterEntryName = "keyboard_layout_custom_ru_kirhe_arr";
    private final ArrayDeque<HistoryEntry> undoStack = new ArrayDeque<>();
    private final ArrayDeque<HistoryEntry> redoStack = new ArrayDeque<>();

    private Toolbar toolbar;
    private TextView slotTitleView;
    private TextView slotSubtitleView;
    private Button undoBtn;
    private Button redoBtn;
    private LinearLayout rowTabsContainer;
    private LinearLayout layerBarContainer;
    private LinearLayout previewContainer;
    private TextView rowInfoView;
    private LinearLayout inlineEditorCard;
    private LinearLayout rowSectionContainer;
    private LinearLayout conflictBannerHost;
    private Button saveButton;
    private Button resetButton;
    private EditText testKeyboardEt;
    private Button clearTestBtn;
    private TextView pickOnPressToggle;
    private TextView testTargetHintView;
    private int highlightedRowIndex = -1;
    private int highlightedKeyIndex = -1;
    private final Runnable clearHighlightRunnable = () -> {
        highlightedRowIndex = -1;
        highlightedKeyIndex = -1;
        renderKeyboardPreview();
    };

    // Inline editor widgets (kept alive so typing never steals focus)
    private TextView editorTitleView;
    private ImageView keyActionIconView;
    private TextView keyActionValueView;
    private EditText labelEt;
    private EditText longPressEt;
    private TextView rawPopupToggle;
    private LinearLayout popupChipsContainer;
    private EditText hintEt;
    private Button syncHintBtn;
    private EditText altEt;
    private EditText widthEt;
    private TextView editorWidthSumView;
    private Button editorNormalizeBtn;
    private Button moveLeftBtn;
    private Button moveRightBtn;
    private Button moveUpBtn;
    private Button moveDownBtn;
    private Button resetKeyBtn;
    private Button deleteKeyBtn;
    private boolean themeAssetsLoaded = false;
    private app.morphe.extension.swiftkey.mods.settings.SwiftKeyConflictDetector.NativeState cachedNativeState;

    private LayoutStudioScreen(Activity activity, String entryName) {
        this.activity = activity;
        this.currentEntryName = entryName;
    }

    public static Intent intent(Context context, String entryName) {
        Intent i = new Intent().setClassName(context, HOST_ACTIVITY)
                .putExtra(EXTRA_LAYOUT_STUDIO, true);
        if (entryName != null && !entryName.isEmpty()) {
            i.putExtra(EXTRA_ENTRY_NAME, entryName);
        }
        return i;
    }

    public static boolean isLayoutStudioIntent(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_LAYOUT_STUDIO, false);
    }

    public static void beforeCreate(Activity activity) {
        activity.setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    public static boolean onCreate(Activity activity) {
        if (!isLayoutStudioIntent(activity)) return false;
        String entryName = activity.getIntent().getStringExtra(EXTRA_ENTRY_NAME);
        if (entryName == null || entryName.isEmpty()) {
            int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            ThemeStudioRuntime.resolvePreviewPalette(activity, night == Configuration.UI_MODE_NIGHT_YES);
            String active = CustomLayoutsRuntime.getActiveLetterLayoutEntry(activity);
            if (active != null && !active.isEmpty()
                    && CustomLayoutsRuntime.readBuiltInLayoutBytes(activity, active) != null) {
                entryName = active;
            }
            if (entryName == null || entryName.isEmpty()) {
                List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
                entryName = slots.isEmpty() ? "keyboard_layout_custom_ru_kirhe_arr" : slots.get(0).entryName;
            }
        }
        LayoutStudioScreen screen = new LayoutStudioScreen(activity, entryName);
        activeScreen = new WeakReference<>(screen);
        screen.build();
        return true;
    }

    public static boolean onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (!isLayoutStudioIntent(activity)) return false;
        LayoutStudioScreen screen = activeScreen.get();
        if (screen != null && screen.activity == activity) {
            screen.handleActivityResult(requestCode, resultCode, data);
            return true;
        }
        return false;
    }

    private void build() {
        int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        darkMode = (night == Configuration.UI_MODE_NIGHT_YES);
        activeThemePalette = ThemeStudioRuntime.resolvePreviewPalette(activity, darkMode);

        toolbar = new Toolbar(activity);
        if (activity.getWindow() != null) {
            activity.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                            | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(6), dp(12), dp(16));

        // 1. Slot selector card (compact)
        LinearLayout slotCard = new LinearLayout(activity);
        slotCard.setOrientation(LinearLayout.HORIZONTAL);
        slotCard.setGravity(Gravity.CENTER_VERTICAL);
        slotCard.setPadding(dp(12), dp(8), dp(8), dp(8));
        slotCard.setBackground(roundedRect(cardColor(), strokeColor(), dp(12), dp(1)));

        LinearLayout slotTextCol = new LinearLayout(activity);
        slotTextCol.setOrientation(LinearLayout.VERTICAL);
        slotTitleView = makeText("", 15, primaryTextColor(), true);
        slotSubtitleView = makeText("", 11, secondaryTextColor(), false);
        slotTextCol.addView(slotTitleView);
        slotTextCol.addView(slotSubtitleView);
        slotCard.addView(slotTextCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button helpBtn = new Button(activity);
        helpBtn.setText("?");
        helpBtn.setContentDescription(I18n.tr("Справка", "Help", "Ayuda"));
        helpBtn.setAllCaps(false);
        helpBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        helpBtn.setGravity(Gravity.CENTER);
        helpBtn.setPadding(0, 0, 0, 0);
        helpBtn.setMinWidth(0);
        helpBtn.setMinimumWidth(0);
        helpBtn.setMinHeight(0);
        helpBtn.setMinimumHeight(0);
        stylePillButton(helpBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        helpBtn.setOnClickListener(v -> showHelpDialog());
        LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        helpLp.rightMargin = dp(4);
        slotCard.addView(helpBtn, helpLp);

        undoBtn = new Button(activity);
        undoBtn.setText("↩");
        undoBtn.setContentDescription(I18n.tr("Отменить", "Undo", "Deshacer"));
        undoBtn.setAllCaps(false);
        undoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        undoBtn.setGravity(Gravity.CENTER);
        undoBtn.setPadding(0, 0, 0, 0);
        undoBtn.setMinWidth(0);
        undoBtn.setMinimumWidth(0);
        undoBtn.setMinHeight(0);
        undoBtn.setMinimumHeight(0);
        stylePillButton(undoBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        undoBtn.setEnabled(false);
        undoBtn.setAlpha(0.35f);
        undoBtn.setOnClickListener(v -> undo());
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        undoLp.rightMargin = dp(4);
        slotCard.addView(undoBtn, undoLp);

        redoBtn = new Button(activity);
        redoBtn.setText("↪");
        redoBtn.setContentDescription(I18n.tr("Повторить", "Redo", "Rehacer"));
        redoBtn.setAllCaps(false);
        redoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        redoBtn.setGravity(Gravity.CENTER);
        redoBtn.setPadding(0, 0, 0, 0);
        redoBtn.setMinWidth(0);
        redoBtn.setMinimumWidth(0);
        redoBtn.setMinHeight(0);
        redoBtn.setMinimumHeight(0);
        stylePillButton(redoBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        redoBtn.setEnabled(false);
        redoBtn.setAlpha(0.35f);
        redoBtn.setOnClickListener(v -> redo());
        LinearLayout.LayoutParams redoLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        redoLp.rightMargin = dp(4);
        slotCard.addView(redoBtn, redoLp);

        Button pickSlotBtn = new Button(activity);
        pickSlotBtn.setText(I18n.tr("Выбрать", "Choose", "Elegir"));
        pickSlotBtn.setAllCaps(false);
        pickSlotBtn.setSingleLine(true);
        pickSlotBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        pickSlotBtn.setGravity(Gravity.CENTER);
        pickSlotBtn.setPadding(dp(12), 0, dp(12), 0);
        pickSlotBtn.setMinWidth(0);
        pickSlotBtn.setMinimumWidth(0);
        pickSlotBtn.setMinHeight(0);
        pickSlotBtn.setMinimumHeight(0);
        stylePillButton(pickSlotBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        pickSlotBtn.setOnClickListener(v -> showSlotPicker());
        slotCard.addView(pickSlotBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(6);
        content.addView(slotCard, cardLp);

        // 1a. Compact Presets / Import / Export bar directly inside Layout Studio
        LinearLayout ioBar = new LinearLayout(activity);
        ioBar.setOrientation(LinearLayout.HORIZONTAL);
        ioBar.setGravity(Gravity.CENTER_VERTICAL);

        Button presetsBtn = new Button(activity);
        presetsBtn.setText(I18n.tr("Пресеты", "Presets", "Ajustes"));
        presetsBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        presetsBtn.setMinHeight(dp(40));
        presetsBtn.setMinimumHeight(dp(40));
        presetsBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(presetsBtn, activity, 10);
        presetsBtn.setMaxLines(2);
        presetsBtn.setOnClickListener(v -> showPresetsDialog());
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        prLp.rightMargin = dp(6);
        ioBar.addView(presetsBtn, prLp);

        Button importBtn = new Button(activity);
        importBtn.setText(I18n.tr("Импорт", "Import", "Importar"));
        importBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        importBtn.setMinHeight(dp(40));
        importBtn.setMinimumHeight(dp(40));
        importBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(importBtn, activity, 10);
        importBtn.setMaxLines(2);
        importBtn.setOnClickListener(v -> startStudioImport());
        LinearLayout.LayoutParams impLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        impLp.rightMargin = dp(6);
        ioBar.addView(importBtn, impLp);

        Button exportBtn = new Button(activity);
        exportBtn.setText(I18n.tr("Экспорт", "Export", "Exportar"));
        exportBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        exportBtn.setMinHeight(dp(40));
        exportBtn.setMinimumHeight(dp(40));
        exportBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(exportBtn, activity, 10);
        exportBtn.setMaxLines(2);
        exportBtn.setOnClickListener(v -> startStudioExport());
        ioBar.addView(exportBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        LinearLayout.LayoutParams ioLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ioLp.bottomMargin = dp(8);
        content.addView(ioBar, ioLp);

        // 1a. Quick internal layer switcher (Letters | 123 | {&= | Phone)
        layerBarContainer = new LinearLayout(activity);
        layerBarContainer.setOrientation(LinearLayout.HORIZONTAL);
        layerBarContainer.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams layerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        layerLp.bottomMargin = dp(6);
        content.addView(layerBarContainer, layerLp);

        // 1b. Built-in live keyboard test widget (always above the soft keyboard)
        LinearLayout testCard = buildKeyboardTestCard();
        LinearLayout.LayoutParams testLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        testLp.bottomMargin = dp(8);
        content.addView(testCard, testLp);

        // 2. Interactive FULL keyboard preview (always visible!)
        previewContainer = new LinearLayout(activity);
        previewContainer.setOrientation(LinearLayout.VERTICAL);
        previewContainer.setPadding(dp(4), dp(6), dp(4), dp(6));
        previewContainer.setBackground(roundedRect(keyboardBgColor(), strokeColor(), dp(12), dp(1)));
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.bottomMargin = dp(8);
        content.addView(previewContainer, previewLp);

        // 3. Inline real-time Key Editor panel (shown below the keyboard when a key is selected)
        inlineEditorCard = buildInlineEditorCard();
        inlineEditorCard.setVisibility(View.GONE);
        LinearLayout.LayoutParams edLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        edLp.bottomMargin = dp(8);
        content.addView(inlineEditorCard, edLp);

        // 4. Row selector + row actions section
        rowSectionContainer = new LinearLayout(activity);
        rowSectionContainer.setOrientation(LinearLayout.VERTICAL);

        TextView tapHint = makeText(
                I18n.tr("Нажмите на любую клавишу на схеме, чтобы редактировать её прямо здесь.",
                        "Tap any key in the preview to edit it right below the keyboard.",
                        "Toca cualquier tecla para editarla justo debajo del teclado."),
                12, secondaryTextColor(), false);
        tapHint.setPadding(dp(2), 0, dp(2), dp(6));
        rowSectionContainer.addView(tapHint);

        conflictBannerHost = new LinearLayout(activity);
        conflictBannerHost.setOrientation(LinearLayout.VERTICAL);
        conflictBannerHost.setVisibility(View.GONE);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbLp.bottomMargin = dp(8);
        rowSectionContainer.addView(conflictBannerHost, cbLp);

        LinearLayout rowsHeader = new LinearLayout(activity);
        rowsHeader.setOrientation(LinearLayout.HORIZONTAL);
        rowsHeader.setGravity(Gravity.CENTER_VERTICAL);
        rowsHeader.setPadding(dp(2), dp(2), dp(2), dp(6));

        TextView rowsLabel = makeText(
                I18n.tr("Ряды раскладки", "Layout rows", "Filas de la distribución"),
                13, accentColor(), true);
        rowsHeader.addView(rowsLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        rowSectionContainer.addView(rowsHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView rowScroll = new HorizontalScrollView(activity);
        rowScroll.setHorizontalScrollBarEnabled(false);
        rowTabsContainer = new LinearLayout(activity);
        rowTabsContainer.setOrientation(LinearLayout.HORIZONTAL);
        rowTabsContainer.setPadding(0, 0, 0, dp(4));
        rowScroll.addView(rowTabsContainer);
        rowSectionContainer.addView(rowScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        rowInfoView = makeText("", 12, secondaryTextColor(), false);
        rowInfoView.setPadding(dp(2), dp(6), dp(2), dp(6));
        rowSectionContainer.addView(rowInfoView);

        LinearLayout rowActions = new LinearLayout(activity);
        rowActions.setOrientation(LinearLayout.HORIZONTAL);

        Button addKeyBtn = new Button(activity);
        addKeyBtn.setText(I18n.tr("+ Клавиша", "+ Key", "+ Tecla"));
        addKeyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        addKeyBtn.setMinHeight(dp(42));
        addKeyBtn.setMinimumHeight(dp(42));
        addKeyBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(addKeyBtn, activity, 12);
        ModUiIcons.attachCompactButtonIcon(addKeyBtn, activity, ModUiIcons.Icon.ADD, 15, primaryTextColor());
        addKeyBtn.setMaxLines(2);
        addKeyBtn.setOnClickListener(v -> addKeyToSelectedRow());
        LinearLayout.LayoutParams addKeyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        addKeyLp.rightMargin = dp(6);
        rowActions.addView(addKeyBtn, addKeyLp);

        Button rowHeightBtn = new Button(activity);
        rowHeightBtn.setText(I18n.tr("Высота ряда", "Row height", "Altura fila"));
        rowHeightBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        rowHeightBtn.setMinHeight(dp(42));
        rowHeightBtn.setMinimumHeight(dp(42));
        rowHeightBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(rowHeightBtn, activity, 12);
        rowHeightBtn.setMaxLines(2);
        rowHeightBtn.setOnClickListener(v -> showRowHeightDialog());
        LinearLayout.LayoutParams rowHeightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        rowHeightLp.rightMargin = dp(6);
        rowActions.addView(rowHeightBtn, rowHeightLp);

        Button normalizeBtn = new Button(activity);
        normalizeBtn.setText(I18n.tr("Выровнять", "Normalize", "Normalizar"));
        normalizeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        normalizeBtn.setMinHeight(dp(42));
        normalizeBtn.setMinimumHeight(dp(42));
        normalizeBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        ModUiStyle.styleSecondaryButton(normalizeBtn, activity, 12);
        normalizeBtn.setMaxLines(2);
        normalizeBtn.setOnClickListener(v -> normalizeSelectedRow());
        rowActions.addView(normalizeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        rowSectionContainer.addView(rowActions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(rowSectionContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // 5. Sticky bottom Save / Reset bar
        LinearLayout bottomBar = new LinearLayout(activity);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setPadding(dp(12), dp(8), dp(12), dp(10));
        bottomBar.setBackgroundColor(cardColor());

        resetButton = new Button(activity);
        resetButton.setText(I18n.tr("Сбросить", "Reset", "Restablecer"));
        resetButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ModUiStyle.styleSecondaryButton(resetButton, activity, 12);
        resetButton.setOnClickListener(v -> confirmReset());
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        resetLp.rightMargin = dp(8);
        bottomBar.addView(resetButton, resetLp);

        saveButton = new Button(activity);
        saveButton.setText(I18n.tr("Применить сейчас", "Apply now", "Aplicar ahora"));
        saveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ModUiStyle.stylePrimaryButton(saveButton, activity, 12);
        saveButton.setOnClickListener(v -> saveLayout());
        bottomBar.addView(saveButton, new LinearLayout.LayoutParams(0, dp(44), 1.6f));

        root.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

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
            bar.setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> handleClose());
        root.requestApplyInsets();

        root.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                loadLayout(currentEntryName);
            }
        });
    }

    private LinearLayout buildInlineEditorCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(roundedRect(cardColor(), accentSoftStrokeColor(), dp(12), dp(1)));

        // Header row: selected key title + Reset key (when modified) + Done button
        LinearLayout hdr = new LinearLayout(activity);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        editorTitleView = makeText("", 15, primaryTextColor(), true);
        hdr.addView(editorTitleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        resetKeyBtn = new Button(activity);
        resetKeyBtn.setText(I18n.tr("Сброс кл.", "Reset key", "Rest. tecla"));
        resetKeyBtn.setContentDescription(I18n.tr(
                "Сбросить эту клавишу к встроенному виду",
                "Reset this key to built-in default",
                "Restablecer esta tecla"));
        resetKeyBtn.setAllCaps(false);
        resetKeyBtn.setSingleLine(true);
        resetKeyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        resetKeyBtn.setGravity(Gravity.CENTER);
        resetKeyBtn.setPadding(dp(10), 0, dp(10), 0);
        resetKeyBtn.setMinWidth(0);
        resetKeyBtn.setMinimumWidth(0);
        resetKeyBtn.setMinHeight(0);
        resetKeyBtn.setMinimumHeight(0);
        stylePillButton(resetKeyBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        ModUiIcons.attachCompactButtonIcon(resetKeyBtn, activity, ModUiIcons.Icon.RESET, 14, primaryTextColor());
        resetKeyBtn.setVisibility(View.GONE);
        resetKeyBtn.setOnClickListener(v -> resetSelectedKey());
        LinearLayout.LayoutParams rkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        rkLp.rightMargin = dp(6);
        hdr.addView(resetKeyBtn, rkLp);

        Button doneBtn = new Button(activity);
        doneBtn.setText(I18n.tr("Готово", "Done", "Listo"));
        doneBtn.setAllCaps(false);
        doneBtn.setSingleLine(true);
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        doneBtn.setGravity(Gravity.CENTER);
        doneBtn.setPadding(dp(12), 0, dp(12), 0);
        doneBtn.setMinWidth(0);
        doneBtn.setMinimumWidth(0);
        doneBtn.setMinHeight(0);
        doneBtn.setMinimumHeight(0);
        stylePillButton(doneBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        doneBtn.setOnClickListener(v -> {
            selectedKeyIndex = -1;
            typingBatchActive = false;
            renderAll();
        });
        hdr.addView(doneBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        card.addView(hdr);

        // Move / Row jump / Clone / Delete toolbar
        TextView moveCaption = makeText(
                I18n.tr("Позиция в ряду, между рядами и действия:",
                        "Move in row, across rows & actions:",
                        "Posición, entre filas y acciones:"),
                11, secondaryTextColor(), false);
        moveCaption.setPadding(0, dp(4), 0, dp(4));
        card.addView(moveCaption);

        LinearLayout tools = new LinearLayout(activity);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.setGravity(Gravity.CENTER_VERTICAL);

        moveLeftBtn = makeToolIconButton("◀", I18n.tr("Сдвинуть влево", "Move left", "Mover izq."));
        moveLeftBtn.setOnClickListener(v -> moveSelectedKey(-1));
        LinearLayout.LayoutParams t1 = new LinearLayout.LayoutParams(0, dp(36), 0.75f);
        t1.rightMargin = dp(4);
        tools.addView(moveLeftBtn, t1);

        moveRightBtn = makeToolIconButton("▶", I18n.tr("Сдвинуть вправо", "Move right", "Mover der."));
        moveRightBtn.setOnClickListener(v -> moveSelectedKey(1));
        LinearLayout.LayoutParams t2 = new LinearLayout.LayoutParams(0, dp(36), 0.75f);
        t2.rightMargin = dp(4);
        tools.addView(moveRightBtn, t2);

        moveUpBtn = makeToolIconButton("▲", I18n.tr("Перенести на ряд выше", "Move to row above", "Mover fila arriba"));
        moveUpBtn.setOnClickListener(v -> moveSelectedKeyToRow(-1));
        LinearLayout.LayoutParams t3 = new LinearLayout.LayoutParams(0, dp(36), 0.75f);
        t3.rightMargin = dp(4);
        tools.addView(moveUpBtn, t3);

        moveDownBtn = makeToolIconButton("▼", I18n.tr("Перенести на ряд ниже", "Move to row below", "Mover fila abajo"));
        moveDownBtn.setOnClickListener(v -> moveSelectedKeyToRow(1));
        LinearLayout.LayoutParams t4 = new LinearLayout.LayoutParams(0, dp(36), 0.75f);
        t4.rightMargin = dp(4);
        tools.addView(moveDownBtn, t4);

        Button dupBtn = new Button(activity);
        dupBtn.setText(I18n.tr("Дубль", "Clone", "Clonar"));
        dupBtn.setAllCaps(false);
        dupBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        dupBtn.setGravity(Gravity.CENTER);
        dupBtn.setPadding(dp(3), 0, dp(3), 0);
        dupBtn.setMinWidth(0);
        dupBtn.setMinimumWidth(0);
        dupBtn.setMinHeight(0);
        dupBtn.setMinimumHeight(0);
        stylePillButton(dupBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        ModUiIcons.attachCompactButtonIcon(dupBtn, activity, ModUiIcons.Icon.COPY, 13, primaryTextColor());
        dupBtn.setSingleLine(true);
        dupBtn.setMaxLines(1);
        dupBtn.setEllipsize(TextUtils.TruncateAt.END);
        dupBtn.setOnClickListener(v -> cloneSelectedKey());
        LinearLayout.LayoutParams t5 = new LinearLayout.LayoutParams(0, dp(36), 1.5f);
        t5.rightMargin = dp(4);
        tools.addView(dupBtn, t5);

        deleteKeyBtn = new Button(activity);
        deleteKeyBtn.setText(I18n.tr("Удалить", "Delete", "Borrar"));
        deleteKeyBtn.setAllCaps(false);
        deleteKeyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        deleteKeyBtn.setGravity(Gravity.CENTER);
        deleteKeyBtn.setPadding(dp(3), 0, dp(3), 0);
        deleteKeyBtn.setMinWidth(0);
        deleteKeyBtn.setMinimumWidth(0);
        deleteKeyBtn.setMinHeight(0);
        deleteKeyBtn.setMinimumHeight(0);
        stylePillButton(
                deleteKeyBtn,
                darkMode ? Color.parseColor("#3B1D26") : Color.parseColor("#FEE2E2"),
                darkMode ? Color.parseColor("#991B1B") : Color.parseColor("#FCA5A5"),
                darkMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"),
                8);
        ModUiIcons.attachCompactButtonIcon(deleteKeyBtn, activity, ModUiIcons.Icon.DELETE, 13,
                darkMode ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C"));
        deleteKeyBtn.setSingleLine(true);
        deleteKeyBtn.setMaxLines(1);
        deleteKeyBtn.setEllipsize(TextUtils.TruncateAt.END);
        deleteKeyBtn.setOnClickListener(v -> deleteSelectedKey());
        tools.addView(deleteKeyBtn, new LinearLayout.LayoutParams(0, dp(36), 1.85f));

        card.addView(tools, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Key action row (native SwiftKey action or custom mod action)
        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);
        actionRow.setPadding(dp(10), dp(6), dp(8), dp(6));
        actionRow.setBackground(roundedRect(keyBgColor(), strokeColor(), dp(8), dp(1)));
        LinearLayout.LayoutParams actionRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionRowLp.topMargin = dp(8);
        actionRowLp.bottomMargin = dp(4);

        keyActionIconView = new ImageView(activity);
        keyActionIconView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams kaiLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        kaiLp.setMarginEnd(dp(10));
        actionRow.addView(keyActionIconView, kaiLp);

        LinearLayout actionTextCol = new LinearLayout(activity);
        actionTextCol.setOrientation(LinearLayout.VERTICAL);
        TextView actionCaption = makeText(
                I18n.tr("Действие клавиши", "Key action", "Acción de tecla"),
                11, secondaryTextColor(), false);
        actionTextCol.addView(actionCaption);
        keyActionValueView = makeText("", 13, primaryTextColor(), true);
        keyActionValueView.setSingleLine(true);
        actionTextCol.addView(keyActionValueView);
        actionRow.addView(actionTextCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button pickActionBtn = new Button(activity);
        pickActionBtn.setText(I18n.tr("Изменить ▾", "Change ▾", "Cambiar ▾"));
        pickActionBtn.setAllCaps(false);
        pickActionBtn.setSingleLine(true);
        pickActionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pickActionBtn.setPadding(dp(10), 0, dp(10), 0);
        pickActionBtn.setMinWidth(0);
        pickActionBtn.setMinimumWidth(0);
        pickActionBtn.setMinHeight(0);
        pickActionBtn.setMinimumHeight(0);
        stylePillButton(pickActionBtn, cardColor(), accentSoftStrokeColor(), primaryTextColor(), 8);
        pickActionBtn.setOnClickListener(v -> showKeyActionPicker(false));
        actionRow.addView(pickActionBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        actionRow.setOnClickListener(v -> showKeyActionPicker(false));
        card.addView(actionRow, actionRowLp);

        // Compact 2-column row: Main label | Corner hint (+ quick sync from 1st popup)
        LinearLayout pair1 = new LinearLayout(activity);
        pair1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout col1 = new LinearLayout(activity);
        col1.setOrientation(LinearLayout.VERTICAL);
        labelEt = addCompactField(col1, I18n.tr("Символ клавиши", "Key symbol", "Símbolo de tecla"), InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams p1a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p1a.rightMargin = dp(8);
        pair1.addView(col1, p1a);

        LinearLayout col2 = new LinearLayout(activity);
        col2.setOrientation(LinearLayout.VERTICAL);
        TextView hintCaption = makeText(
                I18n.tr("Подсказка на клавише (визуально)", "Key hint (visual only)", "Marca en tecla (visual)"),
                11, secondaryTextColor(), false);
        hintCaption.setPadding(0, dp(6), 0, 0);
        col2.addView(hintCaption);
        LinearLayout hintRow = new LinearLayout(activity);
        hintRow.setOrientation(LinearLayout.HORIZONTAL);
        hintRow.setGravity(Gravity.CENTER_VERTICAL);
        hintEt = new EditText(activity);
        hintEt.setInputType(InputType.TYPE_CLASS_TEXT);
        hintEt.setSingleLine(true);
        hintEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hintRow.addView(hintEt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        syncHintBtn = new Button(activity);
        syncHintBtn.setText(I18n.tr("= 1-й", "= 1st", "= 1.º"));
        syncHintBtn.setContentDescription(I18n.tr(
                "Скопировать первый символ попапа в подсказку",
                "Copy first popup symbol to corner hint",
                "Copiar primer símbolo del popup a la marca"));
        syncHintBtn.setAllCaps(false);
        syncHintBtn.setSingleLine(true);
        syncHintBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        syncHintBtn.setGravity(Gravity.CENTER);
        syncHintBtn.setPadding(dp(10), 0, dp(10), 0);
        syncHintBtn.setMinWidth(0);
        syncHintBtn.setMinimumWidth(0);
        syncHintBtn.setMinHeight(0);
        syncHintBtn.setMinimumHeight(0);
        stylePillButton(syncHintBtn, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        syncHintBtn.setOnClickListener(v -> syncHintFromFirstPopup());
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        shLp.leftMargin = dp(6);
        hintRow.addView(syncHintBtn, shLp);
        col2.addView(hintRow);
        pair1.addView(col2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.35f));
        card.addView(pair1);

        // Full-width: Interactive popup chip editor (1st = focus, 2nd = left, 3rd = right) + optional raw text toggle
        LinearLayout popupHdr = new LinearLayout(activity);
        popupHdr.setOrientation(LinearLayout.HORIZONTAL);
        popupHdr.setGravity(Gravity.CENTER_VERTICAL);
        popupHdr.setPadding(0, dp(6), 0, dp(2));

        TextView popupCaption = makeText(
                I18n.tr("Попап: 1-й = сразу, 2-й = влево, 3-й = вправо",
                        "Popup: 1st = default, 2nd = left, 3rd = right",
                        "Popup: 1.º = por def., 2.º = izq., 3.º = der."),
                11, Color.parseColor(darkMode ? "#F59E0B" : "#B45309"), true);
        popupHdr.addView(popupCaption, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        rawPopupToggle = new TextView(activity);
        rawPopupToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        rawPopupToggle.setPadding(dp(7), dp(2), dp(7), dp(2));
        rawPopupToggle.setOnClickListener(v -> {
            showRawPopupText = !showRawPopupText;
            updateRawPopupToggle();
        });
        popupHdr.addView(rawPopupToggle);
        card.addView(popupHdr);

        HorizontalScrollView chipsScroll = new HorizontalScrollView(activity);
        chipsScroll.setHorizontalScrollBarEnabled(false);
        popupChipsContainer = new LinearLayout(activity);
        popupChipsContainer.setOrientation(LinearLayout.HORIZONTAL);
        popupChipsContainer.setGravity(Gravity.CENTER_VERTICAL);
        popupChipsContainer.setPadding(0, dp(2), 0, dp(4));
        chipsScroll.addView(popupChipsContainer);
        card.addView(chipsScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        longPressEt = new EditText(activity);
        longPressEt.setInputType(InputType.TYPE_CLASS_TEXT);
        longPressEt.setSingleLine(true);
        longPressEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        longPressEt.setHint(I18n.tr("Через пробел, например: Q X Y", "Space-separated, e.g. Q X Y", "Separados por espacio"));
        card.addView(longPressEt);
        updateRawPopupToggle();

        // Compact 2-column row: Alt label | Width (%) with -0.5 / +0.5 steppers
        LinearLayout pair2 = new LinearLayout(activity);
        pair2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout col3 = new LinearLayout(activity);
        col3.setOrientation(LinearLayout.VERTICAL);
        altEt = addCompactField(col3, I18n.tr("Альт. подпись (необяз.)", "Alt label (optional)", "Alt (opcional)"), InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams p2a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f);
        p2a.rightMargin = dp(8);
        pair2.addView(col3, p2a);

        LinearLayout col4 = new LinearLayout(activity);
        col4.setOrientation(LinearLayout.VERTICAL);
        TextView widthCaption = makeText(
                I18n.tr("Ширина, % ряда", "Width, % of row", "Ancho, % fila"),
                11, secondaryTextColor(), false);
        widthCaption.setPadding(0, dp(6), 0, 0);
        col4.addView(widthCaption);
        LinearLayout widthRow = new LinearLayout(activity);
        widthRow.setOrientation(LinearLayout.HORIZONTAL);
        widthRow.setGravity(Gravity.CENTER_VERTICAL);

        Button decWBtn = makeStepButton("−", -0.5);
        widthRow.addView(decWBtn, new LinearLayout.LayoutParams(dp(32), dp(34)));

        widthEt = new EditText(activity);
        widthEt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        widthEt.setSingleLine(true);
        widthEt.setGravity(Gravity.CENTER_HORIZONTAL);
        widthEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        widthRow.addView(widthEt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button incWBtn = makeStepButton("+", 0.5);
        widthRow.addView(incWBtn, new LinearLayout.LayoutParams(dp(32), dp(34)));
        col4.addView(widthRow);
        pair2.addView(col4, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        card.addView(pair2);

        // Live row width sum indicator + quick normalize button inside the inline editor
        LinearLayout widthSumBar = new LinearLayout(activity);
        widthSumBar.setOrientation(LinearLayout.HORIZONTAL);
        widthSumBar.setGravity(Gravity.CENTER_VERTICAL);
        widthSumBar.setPadding(dp(2), dp(4), 0, 0);
        editorWidthSumView = makeText("", 11, secondaryTextColor(), true);
        widthSumBar.addView(editorWidthSumView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        editorNormalizeBtn = new Button(activity);
        editorNormalizeBtn.setText(I18n.tr("Выровнять 100%", "Normalize 100%", "Ajustar 100%"));
        editorNormalizeBtn.setSingleLine(true);
        editorNormalizeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        editorNormalizeBtn.setPadding(dp(10), 0, dp(10), 0);
        editorNormalizeBtn.setMinWidth(0);
        editorNormalizeBtn.setMinimumWidth(0);
        editorNormalizeBtn.setMinHeight(0);
        editorNormalizeBtn.setMinimumHeight(0);
        ModUiStyle.styleSecondaryButton(editorNormalizeBtn, activity, 8);
        editorNormalizeBtn.setOnClickListener(v -> normalizeSelectedRow());
        widthSumBar.addView(editorNormalizeBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));
        card.addView(widthSumBar);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!suppressFieldWatcher) {
                    applyInlineFieldsToSelectedKey();
                }
            }
        };
        labelEt.addTextChangedListener(watcher);
        longPressEt.addTextChangedListener(watcher);
        hintEt.addTextChangedListener(watcher);
        altEt.addTextChangedListener(watcher);
        widthEt.addTextChangedListener(watcher);

        return card;
    }

    private LinearLayout buildKeyboardTestCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(4), dp(6), dp(6));
        card.setBackground(roundedRect(cardColor(), strokeColor(), dp(12), dp(1)));

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        testKeyboardEt = new EditText(activity);
        testKeyboardEt.setHint(I18n.tr(
                "Нажмите клавишу для проверки",
                "Press a key to test",
                "Pulsa una tecla para probar"));
        testKeyboardEt.setHintTextColor(secondaryTextColor());
        testKeyboardEt.setTextColor(primaryTextColor());
        testKeyboardEt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        testKeyboardEt.setSingleLine(true);
        testKeyboardEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        testKeyboardEt.setBackgroundColor(Color.TRANSPARENT);
        testKeyboardEt.setPadding(dp(2), dp(6), dp(4), dp(6));
        testKeyboardEt.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                bindTestPreview();
            } else {
                CustomLayoutsRuntime.clearTestPreview();
            }
        });
        testKeyboardEt.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                CustomLayoutsRuntime.clearTestPreview();
            }
        });
        testKeyboardEt.addTextChangedListener(new TextWatcher() {
            private String lastInserted = null;
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (count > 0 && s != null && start + count <= s.length()) {
                    lastInserted = s.subSequence(start, start + count).toString();
                } else {
                    lastInserted = null;
                }
            }
            @Override public void afterTextChanged(Editable s) {
                if (clearTestBtn != null) {
                    clearTestBtn.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                }
                if (lastInserted != null && !lastInserted.isEmpty()) {
                    highlightMatchingKey(lastInserted);
                }
            }
        });
        topRow.addView(testKeyboardEt, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        clearTestBtn = new Button(activity);
        clearTestBtn.setText("×");
        clearTestBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        clearTestBtn.setTextColor(secondaryTextColor());
        clearTestBtn.setBackgroundColor(Color.TRANSPARENT);
        clearTestBtn.setAllCaps(false);
        clearTestBtn.setVisibility(View.GONE);
        clearTestBtn.setPadding(0, 0, 0, 0);
        clearTestBtn.setMinWidth(0);
        clearTestBtn.setMinimumWidth(0);
        clearTestBtn.setOnClickListener(v -> testKeyboardEt.setText(""));
        topRow.addView(clearTestBtn, new LinearLayout.LayoutParams(dp(32), dp(34)));

        Button openKbBtn = new Button(activity);
        openKbBtn.setText(I18n.tr("Тест", "Test", "Probar"));
        openKbBtn.setSingleLine(true);
        openKbBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        ModUiStyle.stylePrimaryButton(openKbBtn, activity, 10);
        openKbBtn.setPadding(dp(12), 0, dp(12), 0);
        openKbBtn.setOnClickListener(v -> openLiveKeyboardTest());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        btnLp.leftMargin = dp(4);
        topRow.addView(openKbBtn, btnLp);
        card.addView(topRow);

        LinearLayout toggleRow = new LinearLayout(activity);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setPadding(dp(2), dp(2), dp(2), 0);

        pickOnPressToggle = new TextView(activity);
        pickOnPressToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        pickOnPressToggle.setPadding(dp(8), dp(3), dp(8), dp(3));
        pickOnPressToggle.setOnClickListener(v -> {
            selectKeyOnTestPress = !selectKeyOnTestPress;
            updatePickOnPressChip();
        });
        updatePickOnPressChip();
        toggleRow.addView(pickOnPressToggle);

        testTargetHintView = makeText("", 11, secondaryTextColor(), false);
        testTargetHintView.setSingleLine(true);
        testTargetHintView.setEllipsize(TextUtils.TruncateAt.END);
        testTargetHintView.setGravity(Gravity.END);
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        thLp.leftMargin = dp(8);
        toggleRow.addView(testTargetHintView, thLp);
        card.addView(toggleRow);

        return card;
    }

    private void highlightMatchingKey(String inserted) {
        if (currentLayout == null || inserted == null || inserted.isEmpty()) return;
        String needle = inserted.length() > 1
                ? inserted.substring(inserted.length() - 1)
                : inserted;
        String needleLower = needle.toLowerCase(Locale.ROOT);
        int foundRow = -1;
        int foundKey = -1;

        // Pass 1: exact match on main label or altLabel
        outer1:
        for (int r = 0; r < currentLayout.rows.size(); r++) {
            SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(r);
            for (int k = 0; k < row.keys.size(); k++) {
                SwiftKeyLayoutCodec.Key key = row.keys.get(k);
                String lbl = key.label != null ? key.label.toLowerCase(Locale.ROOT) : "";
                String alt = key.altLabel != null ? key.altLabel.toLowerCase(Locale.ROOT) : "";
                if (needleLower.equals(lbl) || needleLower.equals(alt)
                        || (" ".equals(needle) && key.isSpacebar())) {
                    foundRow = r;
                    foundKey = k;
                    break outer1;
                }
            }
        }

        // Pass 2: match inside long-press popups or corner hint
        if (foundRow < 0) {
            outer2:
            for (int r = 0; r < currentLayout.rows.size(); r++) {
                SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(r);
                for (int k = 0; k < row.keys.size(); k++) {
                    SwiftKeyLayoutCodec.Key key = row.keys.get(k);
                    if (key.longPress != null && !key.longPress.isEmpty()) {
                        String[] popups = key.longPress.trim().split("\\s+");
                        for (String p : popups) {
                            if (needleLower.equals(p.toLowerCase(Locale.ROOT))) {
                                foundRow = r;
                                foundKey = k;
                                break outer2;
                            }
                        }
                    }
                    if (key.hint != null && !key.hint.isEmpty()
                            && needleLower.equals(key.hint.trim().toLowerCase(Locale.ROOT))) {
                        foundRow = r;
                        foundKey = k;
                        break outer2;
                    }
                }
            }
        }

        if (foundRow >= 0 && foundKey >= 0) {
            highlightedRowIndex = foundRow;
            highlightedKeyIndex = foundKey;
            if (selectKeyOnTestPress) {
                selectedRowIndex = foundRow;
                selectedKeyIndex = foundKey;
                typingBatchActive = false;
                renderAll();
            } else {
                renderKeyboardPreview();
            }
            if (testKeyboardEt != null) {
                testKeyboardEt.removeCallbacks(clearHighlightRunnable);
                testKeyboardEt.postDelayed(clearHighlightRunnable, 1400);
            }
        }
    }

    private void updatePickOnPressChip() {
        if (pickOnPressToggle == null) return;
        String label = selectKeyOnTestPress
                ? I18n.tr("✓ Выбор нажатием", "✓ Pick on press", "✓ Elegir al pulsar")
                : I18n.tr("Выбор нажатием", "Pick on press", "Elegir al pulsar");
        pickOnPressToggle.setText(label);
        pickOnPressToggle.setTextColor(selectKeyOnTestPress ? onAccentTextColor() : secondaryTextColor());
        pickOnPressToggle.setTypeface(null, selectKeyOnTestPress ? Typeface.BOLD : Typeface.NORMAL);
        pickOnPressToggle.setBackground(roundedRect(
                selectKeyOnTestPress ? accentColor() : keyboardBgColor(),
                selectKeyOnTestPress ? accentColor() : strokeColor(),
                dp(12), dp(1)));
    }

    private Button makeToolIconButton(String symbol, String desc) {
        Button b = new Button(activity);
        b.setText(symbol);
        b.setContentDescription(desc);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        stylePillButton(b, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        return b;
    }

    private void stylePillButton(Button b, int fill, int stroke, int textColor, int radiusDp) {
        ModUiStyle.stylePillButton(b, fill, stroke, textColor, dp(radiusDp), dp(1));
    }

    private Button makeStepButton(String text, double delta) {
        Button b = new Button(activity);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        stylePillButton(b, keyBgColor(), strokeColor(), primaryTextColor(), 8);
        b.setOnClickListener(v -> adjustSelectedKeyWidth(delta));
        return b;
    }

    private void adjustSelectedKeyWidth(double delta) {
        SwiftKeyLayoutCodec.Key key = getSelectedKey();
        if (key == null) return;
        double next = Math.max(1.0, Math.min(100.0, Math.round((key.width + delta) * 100.0) / 100.0));
        if (Math.abs(next - key.width) < 0.001) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        key.width = next;
        markDirty();
        suppressFieldWatcher = true;
        try {
            setTextIfDifferent(widthEt, String.format(Locale.US, "%.2f", key.width));
        } finally {
            suppressFieldWatcher = false;
        }
        renderKeyboardPreview();
        renderRowInfo();
        renderEditorWidthSum();
    }

    private void syncHintFromFirstPopup() {
        SwiftKeyLayoutCodec.Key key = getSelectedKey();
        if (key == null || key.longPress == null) return;
        String trimmed = key.longPress.trim();
        if (trimmed.isEmpty()) return;
        String first = trimmed.split("\\s+")[0];
        if (first.equals(key.hint)) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        key.hint = first;
        markDirty();
        suppressFieldWatcher = true;
        try {
            setTextIfDifferent(hintEt, first);
        } finally {
            suppressFieldWatcher = false;
        }
        renderKeyboardPreview();
        updateEditorTitleAndPopups(key);
    }

    private void pushUndoSnapshot() {
        if (currentLayout == null) return;
        undoStack.push(new HistoryEntry(currentLayout.copy(), selectedRowIndex, selectedKeyIndex, dirty));
        while (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }
        redoStack.clear();
        updateHistoryButtons();
    }

    private void undo() {
        if (undoStack.isEmpty() || currentLayout == null) return;
        redoStack.push(new HistoryEntry(currentLayout.copy(), selectedRowIndex, selectedKeyIndex, dirty));
        restoreHistoryEntry(undoStack.pop());
    }

    private void redo() {
        if (redoStack.isEmpty() || currentLayout == null) return;
        undoStack.push(new HistoryEntry(currentLayout.copy(), selectedRowIndex, selectedKeyIndex, dirty));
        restoreHistoryEntry(redoStack.pop());
    }

    private void restoreHistoryEntry(HistoryEntry entry) {
        currentLayout = entry.layout;
        selectedRowIndex = Math.max(0, Math.min(entry.rowIndex, currentLayout.rows.size() - 1));
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.isEmpty() ? null : currentLayout.rows.get(selectedRowIndex);
        if (row != null && entry.keyIndex >= 0 && entry.keyIndex < row.keys.size()) {
            selectedKeyIndex = entry.keyIndex;
        } else {
            selectedKeyIndex = -1;
        }
        dirty = entry.dirty;
        typingBatchActive = false;
        updateTitle();
        renderAll();
    }

    private void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        typingBatchActive = false;
        updateHistoryButtons();
    }

    private void showHelpDialog() {
        String title = I18n.tr("Памятка по редактору", "Editor guide", "Guía del editor");
        String body = I18n.tr(
                "• Попап (долгое нажатие):\n"
                        + "  1-й «сразу» — уже выделен, вставится, если просто подержать и отпустить.\n"
                        + "  2-й «влево» — сдвинуть палец влево.\n"
                        + "  3-й «вправо» — сдвинуть палец вправо.\n"
                        + "  Остальные — дальше по порядку.\n\n"
                        + "• Кнопка «= 1-й» — копирует первый символ попапа в угловую подсказку клавиши.\n\n"
                        + "• Ширина ряда:\n"
                        + "  Кнопки − / + меняют ширину на 0.5%. Сумма должна быть около 100% — если ушла, нажмите «Выровнять 100%».\n\n"
                        + "• «Выбор нажатием» — нажмите любую клавишу на реальной клавиатуре в поле теста, и она сразу откроется в редакторе.\n\n"
                        + "• Перемещение и сброс:\n"
                        + "  ◀ / ▶ — сдвиг в ряду, ▲ / ▼ — на ряд выше или ниже.\n"
                        + "  Янтарная точка на клавише — она изменена относительно встроенной раскладки; «Сброс кл.» вернёт только её.\n\n"
                        + "• ↩ / ↪ — отмена и повтор последних правок.\n"
                        + "• Импорт / Экспорт .json — загрузка и сохранение бэкапа прямо отсюда.",
                "• Popup (long-press):\n"
                        + "  1st «default» — pre-selected, inserted on hold & release.\n"
                        + "  2nd «left» — slide finger left.\n"
                        + "  3rd «right» — slide finger right.\n"
                        + "  Others follow in order.\n\n"
                        + "• «= 1st» button — copies the first popup symbol into the corner hint.\n\n"
                        + "• Row width:\n"
                        + "  − / + change width by 0.5%. Keep total near 100%; tap «Normalize 100%» if needed.\n\n"
                        + "• «Pick pressed» — tap any key on the live keyboard in the test box to select it here.\n\n"
                        + "• Move & reset:\n"
                        + "  ◀ / ▶ move inside the row, ▲ / ▼ move to row above/below.\n"
                        + "  Amber dot marks modified keys; «Reset key» restores just that key.\n\n"
                        + "• ↩ / ↪ — undo and redo recent edits.\n"
                        + "• Import / Export .json — load or back up the layout right here.",
                "• Popup (pulsación larga):\n"
                        + "  1.º «por def.» — preseleccionado al mantener y soltar.\n"
                        + "  2.º «izq.» — deslizar a la izquierda.\n"
                        + "  3.º «der.» — deslizar a la derecha.\n\n"
                        + "• «= 1.º» copia el primer símbolo del popup a la sugerencia.\n"
                        + "• − / + ajustan el ancho un 0.5%; «Ajustar 100%» normaliza la fila.\n"
                        + "• «Elegir pulsada» selecciona en el editor la tecla que pulses en la prueba.\n"
                        + "• ◀ / ▶ y ▲ / ▼ mueven la tecla; ↩ / ↪ deshacen y rehacen.\n"
                        + "• Punto ámbar = tecla modificada; «Restablecer tecla» la devuelve.\n"
                        + "• Importar / Exportar .json guardan o cargan la distribución.");
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(body)
                .setPositiveButton(I18n.tr("Понятно", "Got it", "Entendido"), null)
                .show();
    }

    private void updateHistoryButtons() {
        if (undoBtn != null) {
            boolean canUndo = !undoStack.isEmpty();
            undoBtn.setEnabled(canUndo);
            undoBtn.setAlpha(canUndo ? 1f : 0.35f);
        }
        if (redoBtn != null) {
            boolean canRedo = !redoStack.isEmpty();
            redoBtn.setEnabled(canRedo);
            redoBtn.setAlpha(canRedo ? 1f : 0.35f);
        }
    }

    private void bindTestPreview() {
        if (currentLayout == null) {
            CustomLayoutsRuntime.clearTestPreview();
            return;
        }
        try {
            byte[] encoded = SwiftKeyLayoutCodec.serializeZlib(currentLayout);
            CustomLayoutsRuntime.setTestPreview(currentEntryName, encoded);
        } catch (Throwable t) {
            CustomLayoutsRuntime.clearTestPreview();
        }
    }

    private void openLiveKeyboardTest() {
        bindTestPreview();
        String hint = currentTestLayoutHint();
        if (!hint.isEmpty()) {
            Toast.makeText(activity, hint, Toast.LENGTH_SHORT).show();
        }
        if (testKeyboardEt == null) return;
        testKeyboardEt.requestFocus();
        testKeyboardEt.postDelayed(() -> {
            CustomLayoutsRuntime.clearLayoutCachesAndReload();
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.restartInput(testKeyboardEt);
                imm.showSoftInput(testKeyboardEt, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 80);
    }

    private EditText addCompactField(LinearLayout parent, String caption, int inputType) {
        TextView tv = makeText(caption, 11, secondaryTextColor(), false);
        tv.setPadding(0, dp(6), 0, 0);
        parent.addView(tv);
        EditText et = new EditText(activity);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        parent.addView(et);
        return et;
    }

    private SwiftKeyLayoutCodec.Key getSelectedKey() {
        if (currentLayout == null) return null;
        if (selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) return null;
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        if (selectedKeyIndex < 0 || selectedKeyIndex >= row.keys.size()) return null;
        return row.keys.get(selectedKeyIndex);
    }

    private void applyInlineFieldsToSelectedKey() {
        SwiftKeyLayoutCodec.Key key = getSelectedKey();
        if (key == null) return;
        if (!typingBatchActive) {
            pushUndoSnapshot();
            typingBatchActive = true;
        }
        key.label = labelEt.getText().toString();
        key.longPress = longPressEt.getText().toString();
        String h = hintEt.getText().toString();
        key.hint = h.isEmpty() ? null : h;
        key.altLabel = altEt.getText().toString();
        try {
            double parsedW = Double.parseDouble(widthEt.getText().toString().trim().replace(',', '.'));
            if (parsedW >= 1.0 && parsedW <= 100.0) {
                key.width = parsedW;
            }
        } catch (NumberFormatException ignored) {
        }
        markDirty();
        updateEditorTitleAndPopups(key);
        renderKeyboardPreview();
        renderRowInfo();
        renderEditorWidthSum();
    }

    private void moveSelectedKey(int delta) {
        if (currentLayout == null) return;
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        int next = selectedKeyIndex + delta;
        if (selectedKeyIndex < 0 || next < 0 || next >= row.keys.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        SwiftKeyLayoutCodec.Key cur = row.keys.get(selectedKeyIndex);
        row.keys.set(selectedKeyIndex, row.keys.get(next));
        row.keys.set(next, cur);
        selectedKeyIndex = next;
        markDirty();
        renderAll();
    }

    private void cloneSelectedKey() {
        if (currentLayout == null) return;
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        if (selectedKeyIndex < 0 || selectedKeyIndex >= row.keys.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        row.keys.add(selectedKeyIndex + 1, row.keys.get(selectedKeyIndex).copy());
        selectedKeyIndex = selectedKeyIndex + 1;
        markDirty();
        renderAll();
    }

    private void deleteSelectedKey() {
        if (currentLayout == null) return;
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        if (row.keys.size() <= 1 || selectedKeyIndex < 0 || selectedKeyIndex >= row.keys.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        SwiftKeyLayoutCodec.Key removed = row.keys.remove(selectedKeyIndex);
        if (row.flags != 0 && !row.keys.isEmpty()) {
            row.normalizeWidths();
        }
        if (selectedKeyIndex >= row.keys.size()) {
            selectedKeyIndex = row.keys.size() - 1;
        }
        markDirty();
        renderAll();

        String lbl = removed.label != null ? removed.label : "";
        boolean isArrowInBottom = row.flags != 0 && row.flags != 0x1
                && ("icon_leftArrow".equals(lbl) || "icon_rightArrow".equals(lbl));
        if (isArrowInBottom) {
            int otherMatches = 0;
            for (int r = 0; r < currentLayout.rows.size(); r++) {
                if (r == selectedRowIndex) continue;
                SwiftKeyLayoutCodec.Row other = currentLayout.rows.get(r);
                if (other.flags == 0 || other.flags == 0x1) continue;
                for (SwiftKeyLayoutCodec.Key k : other.keys) {
                    if (lbl.equals(k.label)) {
                        otherMatches++;
                        break;
                    }
                }
            }
            if (otherMatches > 0) {
                String sym = "icon_leftArrow".equals(lbl) ? "‹" : "›";
                final int countToClean = otherMatches;
                new AlertDialog.Builder(activity)
                        .setTitle(I18n.tr(
                                "Убрать «" + sym + "» из всех нижних рядов?",
                                "Remove «" + sym + "» from all bottom rows?",
                                "¿Quitar «" + sym + "» de todas las filas inferiores?"))
                        .setMessage(I18n.tr(
                                "Найдено ещё в " + countToClean + " вариантах (с ☺, 🌐, .com, @). Ширина каждого ряда выровняется до 100%.",
                                "Also found in " + countToClean + " other variants (with ☺, 🌐, .com, @). Each row will normalize to 100%.",
                                "También está en otras " + countToClean + " variantes. Cada fila se ajustará al 100%."))
                        .setPositiveButton(I18n.tr("Во всех вариантах", "All variants", "Todas"), (d, w) -> {
                            int cleaned = 0;
                            for (int r = 0; r < currentLayout.rows.size(); r++) {
                                SwiftKeyLayoutCodec.Row other = currentLayout.rows.get(r);
                                if (other.flags == 0 || other.flags == 0x1) continue;
                                boolean changed = false;
                                for (int k = other.keys.size() - 1; k >= 0; k--) {
                                    if (lbl.equals(other.keys.get(k).label) && other.keys.size() > 1) {
                                        other.keys.remove(k);
                                        changed = true;
                                    }
                                }
                                if (changed) {
                                    other.normalizeWidths();
                                    cleaned++;
                                }
                            }
                            if (cleaned > 0) {
                                markDirty();
                                renderAll();
                                Toast.makeText(activity,
                                        I18n.tr("Убрано ещё в " + cleaned + " вариантах",
                                                "Removed from " + cleaned + " more variants",
                                                "Quitado de " + cleaned + " variantes más"),
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton(I18n.tr("Только этот ряд", "Only this row", "Solo esta fila"), null)
                        .show();
            }
        }
    }

    private static boolean isInternalLayer(String entryName) {
        return "keyboard_layout_symbols_top_row".equals(entryName)
                || "keyboard_layout_symbols".equals(entryName)
                || "keyboard_layout_symbols_alt".equals(entryName)
                || "keyboard_layout_phone".equals(entryName);
    }

    private void loadLayout(String entryName) {
        currentEntryName = entryName;
        animateNextPreviewSwap = true;
        if (entryName != null && !isInternalLayer(entryName)) {
            lastLetterEntryName = entryName;
        }
        selectedKeyIndex = -1;
        dirty = false;
        clearHistory();
        updateTitle();

        byte[] baseBytes = CustomLayoutsRuntime.readBuiltInLayoutBytes(activity, entryName);
        if (baseBytes != null && baseBytes.length > 0) {
            try {
                baseLayout = SwiftKeyLayoutCodec.parseZlib(baseBytes);
            } catch (Throwable ignored) {
                baseLayout = null;
            }
        } else {
            baseLayout = null;
        }

        byte[] bytes = CustomLayoutsRuntime.readLayoutBytes(activity, entryName);
        if (bytes == null || bytes.length == 0) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось прочитать раскладку: ", "Failed to read layout: ", "No se pudo leer la distribución: ") + entryName,
                    Toast.LENGTH_LONG).show();
            currentLayout = null;
            renderAll();
            return;
        }
        try {
            currentLayout = SwiftKeyLayoutCodec.parseZlib(bytes);
            if (selectedRowIndex >= currentLayout.rows.size()) {
                selectedRowIndex = Math.max(0, currentLayout.rows.size() - 1);
            }
        } catch (Throwable t) {
            currentLayout = null;
            Toast.makeText(activity,
                    I18n.tr("Ошибка разбора раскладки: ", "Failed to parse layout: ", "Error al analizar la distribución: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
        renderAll();
        if (testKeyboardEt != null && testKeyboardEt.hasFocus()) {
            bindTestPreview();
            CustomLayoutsRuntime.clearLayoutCachesAndReload();
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.restartInput(testKeyboardEt);
            }
        }
    }

    private void renderAll() {
        String title = CustomLayoutsRuntime.displayNameForEntry(currentEntryName);
        boolean overridden = CustomLayoutsRuntime.hasOverride(activity, currentEntryName);
        String modifiedBadge = overridden ? I18n.tr(" · изменена", " · modified", " · modificada") : "";
        slotTitleView.setText(title + modifiedBadge);
        slotSubtitleView.setText(currentEntryName + ".json");
        resetButton.setEnabled(overridden || dirty);
        resetButton.setAlpha((overridden || dirty) ? 1f : 0.45f);
        saveButton.setEnabled(currentLayout != null);
        saveButton.setAlpha(currentLayout != null ? 1f : 0.45f);

        renderLayerBar();
        renderConflictBanner();
        updateTestTargetHint();
        renderRowTabs();
        renderKeyboardPreview();
        renderRowInfo();
        renderInlineEditor();
        updateHistoryButtons();
    }

    private void renderConflictBanner() {
        if (conflictBannerHost == null) return;
        conflictBannerHost.removeAllViews();
        int rows = currentLayout != null ? currentLayout.rows.size() : 0;
        boolean hasArrows = currentEntryName != null && currentEntryName.contains("_arr");
        if (cachedNativeState == null) {
            cachedNativeState = app.morphe.extension.swiftkey.mods.settings.SwiftKeyConflictDetector.readNativeState(activity);
        }
        java.util.List<String> warnings =
                app.morphe.extension.swiftkey.mods.settings.SwiftKeyConflictDetector.detectLayoutStudioConflicts(
                        cachedNativeState, rows, hasArrows);
        if (warnings.isEmpty()) {
            conflictBannerHost.setVisibility(View.GONE);
            return;
        }
        conflictBannerHost.addView(ModUiStyle.warningBanner(activity, warnings));
        conflictBannerHost.setVisibility(View.VISIBLE);
    }

    private String currentTestLayoutHint() {
        if ("keyboard_layout_symbols".equals(currentEntryName)) {
            return I18n.tr("Включите цифровой блок на странице 123", "Use the pad on page 123", "Usa el bloque en 123");
        }
        if ("keyboard_layout_symbols_top_row".equals(currentEntryName)) {
            return I18n.tr("В клавиатуре нажмите 123", "Switch keyboard to 123", "Cambia el teclado a 123");
        }
        if ("keyboard_layout_symbols_alt".equals(currentEntryName)) {
            return I18n.tr("В клавиатуре откройте {&=", "Switch keyboard to {&=", "Cambia el teclado a {&=");
        }
        if ("keyboard_layout_phone".equals(currentEntryName)) {
            return I18n.tr("Нужно поле номера телефона", "Needs a phone number field", "Requiere campo de teléfono");
        }
        String name = CustomLayoutsRuntime.displayNameForEntry(currentEntryName);
        return I18n.tr("Превью: ", "Preview: ", "Vista previa: ") + name;
    }

    private void updateTestTargetHint() {
        if (testTargetHintView == null) return;
        testTargetHintView.setText(currentTestLayoutHint());
    }

    private void renderLayerBar() {
        if (layerBarContainer == null) return;
        layerBarContainer.removeAllViews();
        String[][] layers = new String[][]{
                {lastLetterEntryName, I18n.tr("Буквы", "Letters", "Letras")},
                {"keyboard_layout_symbols_top_row", "123"},
                {"keyboard_layout_symbols", I18n.tr("Блок", "Pad", "Bloque")},
                {"keyboard_layout_symbols_alt", "{&="},
                {"keyboard_layout_phone", I18n.tr("Телефон", "Phone", "Teléfono")}
        };
        float[] weights = new float[]{1.1f, 0.72f, 0.94f, 0.78f, 1.42f};
        for (int i = 0; i < layers.length; i++) {
            final String target = layers[i][0];
            final String label = layers[i][1];
            boolean active = target != null && target.equals(currentEntryName);
            TextView chip = makeText(label, 12, active ? onAccentTextColor() : primaryTextColor(), active);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(dp(6), dp(6), dp(6), dp(6));
            chip.setBackground(roundedRect(
                    active ? accentColor() : keyBgColor(),
                    active ? accentColor() : strokeColor(),
                    dp(9), dp(1)));
            chip.setOnClickListener(v -> {
                if (!target.equals(currentEntryName)) {
                    loadLayout(target);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weights[i]);
            if (i < layers.length - 1) lp.rightMargin = dp(5);
            layerBarContainer.addView(chip, lp);
        }
    }

    private void renderEditorWidthSum() {
        if (editorWidthSumView == null || currentLayout == null
                || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) {
            return;
        }
        double sum = currentLayout.rows.get(selectedRowIndex).totalWidth();
        double diff = Math.abs(sum - 100.0);
        int color;
        if (diff <= 0.25) {
            color = Color.parseColor(darkMode ? "#34D399" : "#059669");
        } else if (diff <= 2.0) {
            color = Color.parseColor(darkMode ? "#F59E0B" : "#B45309");
        } else {
            color = Color.parseColor(darkMode ? "#F87171" : "#DC2626");
        }
        editorWidthSumView.setText(String.format(Locale.US,
                I18n.tr("Сумма ряда: %.1f%%", "Row sum: %.1f%%", "Suma de fila: %.1f%%"), sum));
        editorWidthSumView.setTextColor(color);
        if (editorNormalizeBtn != null) {
            boolean needNorm = diff > 0.25;
            editorNormalizeBtn.setVisibility(needNorm ? View.VISIBLE : View.GONE);
        }
    }

    private void renderInlineEditor() {
        SwiftKeyLayoutCodec.Key key = getSelectedKey();
        if (key == null) {
            inlineEditorCard.setVisibility(View.GONE);
            rowSectionContainer.setVisibility(View.VISIBLE);
            return;
        }
        inlineEditorCard.setVisibility(View.VISIBLE);
        rowSectionContainer.setVisibility(View.GONE);

        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        moveLeftBtn.setEnabled(selectedKeyIndex > 0);
        moveLeftBtn.setAlpha(selectedKeyIndex > 0 ? 1f : 0.4f);
        moveRightBtn.setEnabled(selectedKeyIndex < row.keys.size() - 1);
        moveRightBtn.setAlpha(selectedKeyIndex < row.keys.size() - 1 ? 1f : 0.4f);
        boolean canMoveUp = selectedRowIndex > 0;
        boolean canMoveDown = selectedRowIndex < currentLayout.rows.size() - 1;
        moveUpBtn.setEnabled(canMoveUp);
        moveUpBtn.setAlpha(canMoveUp ? 1f : 0.4f);
        moveDownBtn.setEnabled(canMoveDown);
        moveDownBtn.setAlpha(canMoveDown ? 1f : 0.4f);
        deleteKeyBtn.setEnabled(row.keys.size() > 1);
        deleteKeyBtn.setAlpha(row.keys.size() > 1 ? 1f : 0.4f);
        if (resetKeyBtn != null) {
            boolean modified = isKeyModified(selectedRowIndex, selectedKeyIndex);
            resetKeyBtn.setVisibility(modified ? View.VISIBLE : View.GONE);
        }

        updateEditorTitleAndPopups(key);
        renderEditorWidthSum();

        suppressFieldWatcher = true;
        try {
            setTextIfDifferent(labelEt, key.label);
            setTextIfDifferent(longPressEt, key.longPress);
            setTextIfDifferent(hintEt, key.hint != null ? key.hint : "");
            setTextIfDifferent(altEt, key.altLabel);
            setTextIfDifferent(widthEt, String.format(Locale.US, "%.2f", key.width));
        } finally {
            suppressFieldWatcher = false;
        }
    }

    private void updateEditorTitleAndPopups(SwiftKeyLayoutCodec.Key key) {
        editorTitleView.setText(I18n.tr("Клавиша: ", "Key: ", "Tecla: ")
                + SwiftKeyLayoutCodec.keyDisplayText(key)
                + " (" + (selectedRowIndex + 1) + ":" + (selectedKeyIndex + 1) + ")");
        if (keyActionValueView != null) {
            keyActionValueView.setText(CustomKeyActions.describeKey(key));
        }
        if (keyActionIconView != null) {
            keyActionIconView.setImageDrawable(ModUiIcons.drawable(
                    activity, CustomKeyActions.iconForKey(key), 20, accentColor()));
        }

        boolean hasPopup = key.longPress != null && !key.longPress.trim().isEmpty();
        if (syncHintBtn != null) {
            syncHintBtn.setEnabled(hasPopup);
            syncHintBtn.setAlpha(hasPopup ? 1f : 0.4f);
        }
        if (resetKeyBtn != null) {
            boolean modified = isKeyModified(selectedRowIndex, selectedKeyIndex);
            resetKeyBtn.setVisibility(modified ? View.VISIBLE : View.GONE);
        }

        renderPopupChips(key);
    }

    private List<String> getPopupTokens(SwiftKeyLayoutCodec.Key key) {
        List<String> list = new ArrayList<>();
        if (key == null || key.longPress == null) return list;
        String trimmed = key.longPress.trim();
        if (trimmed.isEmpty()) return list;
        list.addAll(Arrays.asList(trimmed.split("\\s+")));
        return list;
    }

    private void setPopupTokens(SwiftKeyLayoutCodec.Key key, List<String> tokens) {
        if (key == null) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tokens.size(); i++) {
            String t = tokens.get(i).trim();
            if (t.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(t);
        }
        key.longPress = sb.toString();
        markDirty();
        suppressFieldWatcher = true;
        try {
            setTextIfDifferent(longPressEt, key.longPress);
        } finally {
            suppressFieldWatcher = false;
        }
        updateEditorTitleAndPopups(key);
        renderKeyboardPreview();
    }

    private void renderPopupChips(SwiftKeyLayoutCodec.Key key) {
        if (popupChipsContainer == null) return;
        popupChipsContainer.removeAllViews();
        List<String> tokens = getPopupTokens(key);
        for (int i = 0; i < tokens.size(); i++) {
            final int idx = i;
            String sym = tokens.get(i);
            String role;
            if (i == 0) {
                role = I18n.tr("сразу", "default", "por def.");
            } else if (i == 1) {
                role = I18n.tr("влево", "left", "izq.");
            } else if (i == 2) {
                role = I18n.tr("вправо", "right", "der.");
            } else {
                role = "#" + (i + 1);
            }
            boolean primary = (i == 0);
            LinearLayout chip = new LinearLayout(activity);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(dp(6), dp(3), dp(3), dp(3));
            int bg = primary ? Color.parseColor(darkMode ? "#B45309" : "#D97706") : keyboardBgColor();
            int border = primary ? Color.parseColor("#F59E0B") : strokeColor();
            chip.setBackground(roundedRect(bg, border, dp(8), dp(1)));

            TextView lbl = makeText(sym + " · " + role, 11, primary ? Color.WHITE : primaryTextColor(), primary);
            chip.addView(lbl);

            if (idx > 0) {
                TextView left = makeChipAction("◀", primary ? Color.WHITE : secondaryTextColor());
                left.setOnClickListener(v -> {
                    List<String> cur = getPopupTokens(key);
                    if (idx < cur.size()) {
                        String tmp = cur.get(idx - 1);
                        cur.set(idx - 1, cur.get(idx));
                        cur.set(idx, tmp);
                        setPopupTokens(key, cur);
                    }
                });
                chip.addView(left);
            }
            if (idx < tokens.size() - 1) {
                TextView right = makeChipAction("▶", primary ? Color.WHITE : secondaryTextColor());
                right.setOnClickListener(v -> {
                    List<String> cur = getPopupTokens(key);
                    if (idx + 1 < cur.size()) {
                        String tmp = cur.get(idx + 1);
                        cur.set(idx + 1, cur.get(idx));
                        cur.set(idx, tmp);
                        setPopupTokens(key, cur);
                    }
                });
                chip.addView(right);
            }
            TextView del = makeChipAction("×", primary ? Color.WHITE : Color.parseColor("#DC2626"));
            del.setOnClickListener(v -> {
                List<String> cur = getPopupTokens(key);
                if (idx < cur.size()) {
                    cur.remove(idx);
                    setPopupTokens(key, cur);
                }
            });
            chip.addView(del);

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(5);
            popupChipsContainer.addView(chip, clp);
        }

        // Add popup symbol button
        TextView addChip = makeText(I18n.tr("+ Символ", "+ Symbol", "+ Símbolo"), 11, accentColor(), true);
        addChip.setPadding(dp(9), dp(5), dp(9), dp(5));
        addChip.setBackground(roundedRect(keyboardBgColor(), accentSoftStrokeColor(), dp(8), dp(1)));
        addChip.setOnClickListener(v -> showAddPopupSymbolDialog(key));
        popupChipsContainer.addView(addChip);
    }

    private TextView makeChipAction(String text, int color) {
        TextView tv = makeText(text, 12, color, true);
        tv.setPadding(dp(5), dp(1), dp(4), dp(1));
        return tv;
    }

    private void showAddPopupSymbolDialog(final SwiftKeyLayoutCodec.Key key) {
        final EditText et = new EditText(activity);
        et.setSingleLine(true);
        et.setHint(I18n.tr("Например: @ или «", "e.g. @ or «", "p. ej. @"));
        LinearLayout box = new LinearLayout(activity);
        box.setPadding(dp(20), dp(12), dp(20), dp(4));
        box.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Добавить символ в попап", "Add popup symbol", "Añadir símbolo al popup"))
                .setView(box)
                .setPositiveButton(I18n.tr("Добавить", "Add", "Añadir"), (d, w) -> {
                    String val = et.getText().toString().trim();
                    if (val.isEmpty()) return;
                    List<String> cur = getPopupTokens(key);
                    for (String tok : val.split("\\s+")) {
                        if (!tok.isEmpty()) cur.add(tok);
                    }
                    setPopupTokens(key, cur);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void updateRawPopupToggle() {
        if (rawPopupToggle == null || longPressEt == null) return;
        rawPopupToggle.setText(showRawPopupText
                ? I18n.tr("Скрыть текст", "Hide text", "Ocultar texto")
                : I18n.tr("Текст", "Text", "Texto"));
        rawPopupToggle.setTextColor(showRawPopupText ? onAccentTextColor() : secondaryTextColor());
        rawPopupToggle.setBackground(roundedRect(
                showRawPopupText ? accentColor() : keyboardBgColor(),
                showRawPopupText ? accentColor() : strokeColor(),
                dp(10), dp(1)));
        longPressEt.setVisibility(showRawPopupText ? View.VISIBLE : View.GONE);
    }



    private boolean isKeyModified(int rowIdx, int keyIdx) {
        if (baseLayout == null || currentLayout == null) return false;
        if (rowIdx < 0 || rowIdx >= currentLayout.rows.size() || rowIdx >= baseLayout.rows.size()) {
            return true;
        }
        SwiftKeyLayoutCodec.Row curRow = currentLayout.rows.get(rowIdx);
        SwiftKeyLayoutCodec.Row baseRow = baseLayout.rows.get(rowIdx);
        if (keyIdx < 0 || keyIdx >= curRow.keys.size() || keyIdx >= baseRow.keys.size()) {
            return true;
        }
        SwiftKeyLayoutCodec.Key a = curRow.keys.get(keyIdx);
        SwiftKeyLayoutCodec.Key b = baseRow.keys.get(keyIdx);
        return !eq(a.label, b.label)
                || !eq(a.longPress, b.longPress)
                || !eq(a.hint, b.hint)
                || !eq(a.altLabel, b.altLabel)
                || Math.abs(a.width - b.width) > 0.01;
    }

    private static boolean eq(String a, String b) {
        return (a == null ? "" : a).equals(b == null ? "" : b);
    }

    private void resetSelectedKey() {
        if (baseLayout == null || currentLayout == null) return;
        if (selectedRowIndex < 0 || selectedRowIndex >= baseLayout.rows.size()) return;
        SwiftKeyLayoutCodec.Row baseRow = baseLayout.rows.get(selectedRowIndex);
        if (selectedKeyIndex < 0 || selectedKeyIndex >= baseRow.keys.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        currentLayout.rows.get(selectedRowIndex).keys.set(
                selectedKeyIndex, baseRow.keys.get(selectedKeyIndex).copy());
        markDirty();
        renderAll();
        Toast.makeText(activity,
                I18n.tr("Клавиша сброшена", "Key reset to built-in", "Tecla restablecida"),
                Toast.LENGTH_SHORT).show();
    }

    private void moveSelectedKeyToRow(int rowDelta) {
        if (currentLayout == null) return;
        int targetRowIdx = selectedRowIndex + rowDelta;
        if (selectedRowIndex < 0 || targetRowIdx < 0 || targetRowIdx >= currentLayout.rows.size()) return;
        SwiftKeyLayoutCodec.Row src = currentLayout.rows.get(selectedRowIndex);
        if (src.keys.size() <= 1 || selectedKeyIndex < 0 || selectedKeyIndex >= src.keys.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        SwiftKeyLayoutCodec.Key moved = src.keys.remove(selectedKeyIndex);
        SwiftKeyLayoutCodec.Row dst = currentLayout.rows.get(targetRowIdx);
        int insertAt = Math.min(selectedKeyIndex, dst.keys.size());
        dst.keys.add(insertAt, moved);
        if (!src.keys.isEmpty()) {
            src.normalizeWidths();
        }
        dst.normalizeWidths();
        selectedRowIndex = targetRowIdx;
        selectedKeyIndex = insertAt;
        markDirty();
        renderAll();
        Toast.makeText(activity,
                I18n.tr("Клавиша перенесена, ширина рядов выровнена до 100%",
                        "Key moved, row widths normalized to 100%",
                        "Tecla movida, anchos ajustados al 100%"),
                Toast.LENGTH_SHORT).show();
    }

    private void startStudioImport() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            activity.startActivityForResult(intent, REQUEST_STUDIO_IMPORT);
        } catch (Throwable t) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось открыть выбор файла: ", "Could not open file picker: ", "Error al abrir selector: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startStudioExport() {
        if (currentLayout == null) return;
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Экспорт раскладок", "Export layouts", "Exportar distribuciones"))
                .setMessage(I18n.tr("ZIP сохраняет все изменённые раскладки и открытую раскладку с текущими правками. JSON сохраняет только открытую раскладку.",
                        "ZIP saves all customized layouts and includes current edits to the open layout. JSON saves only the open layout.",
                        "ZIP guarda todas las distribuciones personalizadas y los cambios de la actual. JSON solo guarda la distribución abierta."))
                .setPositiveButton(I18n.tr("Сохранить ZIP", "Save ZIP", "Guardar ZIP"), (d, w) -> openExportPicker(true))
                .setNeutralButton(I18n.tr("Только JSON", "JSON only", "Solo JSON"), (d, w) -> openExportPicker(false))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void openExportPicker(boolean zip) {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(zip ? "application/zip" : "application/json");
            intent.putExtra(Intent.EXTRA_TITLE, zip ? "swiftkey-layouts.zip" : currentEntryName + ".json");
            activity.startActivityForResult(intent, zip ? REQUEST_STUDIO_EXPORT_ZIP : REQUEST_STUDIO_EXPORT);
        } catch (Throwable t) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось открыть сохранение файла: ", "Could not open save dialog: ", "Error al guardar: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQUEST_STUDIO_EXPORT || requestCode == REQUEST_STUDIO_EXPORT_ZIP) {
            exportCurrentLayoutToUri(uri, requestCode == REQUEST_STUDIO_EXPORT_ZIP);
        } else if (requestCode == REQUEST_STUDIO_IMPORT) {
            importLayoutFromUri(uri);
        }
    }

    private void exportCurrentLayoutToUri(Uri uri, boolean zip) {
        if (currentLayout == null) return;
        SwiftKeyLayoutCodec.Layout layout = currentLayout.copy();
        String entryName = currentEntryName;
        new Thread(() -> {
            try {
                byte[] encoded = SwiftKeyLayoutCodec.serializeZlib(layout);
                if (zip) {
                    Map<String, byte[]> layouts = CustomLayoutsRuntime.readOverrides(activity);
                    layouts.put(entryName, encoded);
                    encoded = LayoutStudioArchive.encode(layouts);
                }
                try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IllegalStateException("openOutputStream returned null");
                    out.write(encoded);
                    out.flush();
                }
                int size = encoded.length;
                ModJournal.record(ModJournal.Event.LAYOUT_EXPORT);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Экспортировано (" + size + " байт)",
                                "Exported (" + size + " bytes)",
                                "Exportado (" + size + " bytes)"),
                        Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Ошибка экспорта: ", "Export error: ", "Error al exportar: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void showPresetsDialog() {
        if (currentLayout == null) return;
        String[] items = {
                I18n.tr("Стрелки справа от цифр (сверху)", "Arrows right of digits (top)", "Flechas arriba junto a números"),
                I18n.tr("Компактная 3-рядная (ё/ъ в попапах)", "Compact 3-row (ё/ъ in popups)", "Compacta 3 filas"),
                I18n.tr("Компактный верх (цифры 78%, буквы 100%)", "Compact top row (digits 78%, letters 100%)", "Fila superior compacta (78%)"),
                I18n.tr("Терминал / Код (~ ` | \\ / { } [ ])", "Terminal / Code (~ ` | \\ / { } [ ])", "Terminal / Código"),
                I18n.tr("Текст / Типографика («» — … № ₽ €)", "Typography («» — … № ₽ €)", "Tipografía («» — …)"),
                I18n.tr("Пароли RU→EN (латинские подсказки)", "Passwords RU→EN (Latin hints)", "Contraseñas RU→EN")
        };
        LayoutPresets.Preset[] presets = {
                LayoutPresets.Preset.ARROWS_TOP_RIGHT,
                LayoutPresets.Preset.COMPACT_CLASSIC_RU,
                LayoutPresets.Preset.LANDSCAPE_COMPACT,
                LayoutPresets.Preset.TERMINAL_CODE,
                LayoutPresets.Preset.TYPOGRAPHY_TEXT,
                LayoutPresets.Preset.PASSWORD_RU_EN
        };
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Пресеты раскладки (4PDA)", "Layout presets (4PDA)", "Ajustes predefinidos"))
                .setItems(items, (d, which) -> {
                    SwiftKeyLayoutCodec.Layout before = currentLayout.copy();
                    pushUndoSnapshot();
                    typingBatchActive = false;
                    LayoutPresets.ApplyResult res = LayoutPresets.apply(currentLayout, presets[which]);
                    selectedKeyIndex = -1;
                    markDirty();
                    renderAll();
                    showChangeSummaryDialog(items[which], before, currentLayout, res.modifiedKeys);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showJbak2ZipPicker(List<LayoutPresets.ZipXmlEntry> entries) {
        String[] names = new String[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            names[i] = entries.get(i).name;
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Выберите XML из архива JBak2", "Pick XML from JBak2 ZIP", "Elige XML del ZIP"))
                .setItems(names, (d, which) -> {
                    LayoutPresets.ZipXmlEntry chosen = entries.get(which);
                    new Thread(() -> {
                        try {
                            applyJbak2BytesAndShowSummary(chosen.bytes, chosen.name);
                        } catch (Throwable t) {
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    I18n.tr("Ошибка импорта: ", "Import error: ", "Error al importar: ") + t.getMessage(),
                                    Toast.LENGTH_LONG).show());
                        }
                    }).start();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void applyJbak2BytesAndShowSummary(byte[] xmlOrZipBytes, String sourceName) {
        SwiftKeyLayoutCodec.Layout before = currentLayout.copy();
        SwiftKeyLayoutCodec.Layout target = currentLayout.copy();
        LayoutPresets.ApplyResult res = LayoutPresets.importJbak2IntoLayout(target, xmlOrZipBytes, sourceName);
        String title = res.sourceName != null && !res.sourceName.isEmpty()
                ? I18n.tr("JBak2: ", "JBak2: ", "JBak2: ") + res.sourceName
                : I18n.tr("Импорт JBak2", "JBak2 import", "Importar JBak2");
        activity.runOnUiThread(() -> {
            pushUndoSnapshot();
            typingBatchActive = false;
            currentLayout = target;
            selectedKeyIndex = -1;
            markDirty();
            renderAll();
            showChangeSummaryDialog(title, before, target, res.modifiedKeys, res.parsedKeys, res.skippedKeys);
        });
    }

    private void showChangeSummaryDialog(
            String title,
            SwiftKeyLayoutCodec.Layout before,
            SwiftKeyLayoutCodec.Layout after,
            int modifiedKeys
    ) {
        showChangeSummaryDialog(title, before, after, modifiedKeys, 0, 0);
    }

    private void showChangeSummaryDialog(
            String title,
            SwiftKeyLayoutCodec.Layout before,
            SwiftKeyLayoutCodec.Layout after,
            int modifiedKeys,
            int parsedKeys,
            int skippedKeys
    ) {
        boolean ru = isRussian();
        List<String> lines = LayoutPresets.buildDiffLines(before, after, ru);
        String body;
        if (lines.isEmpty()) {
            body = I18n.tr(
                    "Изменений нет — в этой раскладке уже всё настроено так же.",
                    "No changes — this layout already matches.",
                    "Sin cambios.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(I18n.tr("Обновлено клавиш: ", "Updated keys: ", "Teclas actualizadas: "))
                    .append(modifiedKeys);
            if (parsedKeys > 0) {
                sb.append("\n")
                        .append(I18n.tr("Прочитано <Key>: ", "Parsed <Key>: ", "<Key> leídas: "))
                        .append(parsedKeys)
                        .append(I18n.tr(" (пропущено служебных: ", " (skipped special: ", " (omitidas: "))
                        .append(skippedKeys).append(")");
            }
            sb.append("\n\n");
            int limit = Math.min(lines.size(), 12);
            for (int i = 0; i < limit; i++) {
                sb.append(lines.get(i)).append("\n\n");
            }
            if (lines.size() > limit) {
                sb.append(I18n.tr("…и ещё рядов: ", "…and more rows: ", "…y más filas: "))
                        .append(lines.size() - limit);
            }
            body = sb.toString().trim();
        }
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(body)
                .setPositiveButton(I18n.tr("Применить", "Apply", "Aplicar"), (d, w) -> saveLayout())
                .setNegativeButton(I18n.tr("Откатить", "Undo", "Deshacer"), (d, w) -> undo())
                .show();
    }

    private String resolveDisplayName(Uri uri) {
        if (uri == null) return "";
        try (Cursor cursor = activity.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String name = cursor.getString(idx);
                    if (name != null && !name.trim().isEmpty()) return name.trim();
                }
            }
        } catch (Throwable ignored) {
        }
        String seg = uri.getLastPathSegment();
        if (seg == null) return "";
        int slash = Math.max(seg.lastIndexOf('/'), seg.lastIndexOf(':'));
        return slash >= 0 ? seg.substring(slash + 1) : seg;
    }

    private void importLayoutFromUri(Uri uri) {
        String fileName = resolveDisplayName(uri);
        new Thread(() -> {
            try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IllegalStateException("openInputStream returned null");
                byte[] raw = LayoutStudioArchive.readBounded(in, LayoutStudioArchive.MAX_ARCHIVE_BYTES);
                Map<String, byte[]> layouts = LayoutStudioArchive.read(raw);
                if (layouts != null) {
                    activity.runOnUiThread(() -> confirmStudioImport(layouts, true));
                    return;
                }
                if (LayoutPresets.isZip(raw)) {
                    Map<String, byte[]> matched = new LinkedHashMap<>();
                    List<byte[]> unmatched = new ArrayList<>();
                    List<String> unmatchedNames = new ArrayList<>();
                    try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(raw))) {
                        ZipEntry entry;
                        while ((entry = zis.getNextEntry()) != null) {
                            String name = entry.getName();
                            if (!entry.isDirectory() && name != null && !name.contains("__MACOSX")
                                    && name.toLowerCase(Locale.US).endsWith(".json")) {
                                byte[] payload = readZipEntryBounded(zis, 2 * 1024 * 1024);
                                if (payload != null && CustomLayoutsRuntime.validateLayoutBytes(payload)) {
                                    String inferred = CustomLayoutsRuntime.inferEntryNameFromFileName(name);
                                    if (inferred != null) {
                                        matched.put(inferred, payload);
                                    } else {
                                        unmatched.add(payload);
                                        unmatchedNames.add(name);
                                    }
                                }
                            }
                            zis.closeEntry();
                        }
                    }
                    if (!matched.isEmpty()) {
                        activity.runOnUiThread(() -> confirmStudioImport(matched, false));
                        return;
                    }
                    if (unmatched.size() == 1) {
                        byte[] singlePayload = unmatched.get(0);
                        String singleName = unmatchedNames.get(0);
                        activity.runOnUiThread(() -> showStudioImportSlotPicker(singlePayload, singleName));
                        return;
                    }
                }
                if (raw.length > 2 * 1024 * 1024) throw new IllegalArgumentException("File too large");
                if (LayoutPresets.looksLikeJbak2OrZip(raw) && currentLayout != null) {
                    if (LayoutPresets.isZip(raw)) {
                        List<LayoutPresets.ZipXmlEntry> xmlEntries = LayoutPresets.listZipXmlEntries(raw);
                        if (xmlEntries.size() > 1) {
                            activity.runOnUiThread(() -> showJbak2ZipPicker(xmlEntries));
                            return;
                        }
                    }
                    applyJbak2BytesAndShowSummary(raw, null);
                    return;
                }
                // Validate SwiftKey zlib layout before prompting for target slot.
                SwiftKeyLayoutCodec.parseZlib(raw);
                String inferred = CustomLayoutsRuntime.inferEntryNameFromFileName(fileName);
                activity.runOnUiThread(() -> {
                    if (inferred != null) {
                        confirmSingleSlotImport(inferred, raw, fileName);
                    } else {
                        showStudioImportSlotPicker(raw, fileName);
                    }
                });
            } catch (Throwable t) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Ошибка импорта: ", "Import error: ", "Error al importar: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private static byte[] readZipEntryBounded(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) >= 0) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private void confirmSingleSlotImport(String entryName, byte[] raw, String fileName) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        String title = CustomLayoutsRuntime.displayNameForEntry(entryName);
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Импорт раскладки", "Import layout", "Importar distribución"))
                .setMessage(I18n.tr("Импортировать в «" + title + "» (" + entryName + ".json)?",
                        "Import into \"" + title + "\" (" + entryName + ".json)?",
                        "¿Importar en «" + title + "» (" + entryName + ".json)?"))
                .setPositiveButton(I18n.tr("Импортировать", "Import", "Importar"),
                        (d, w) -> applyImportedLayoutToSlot(entryName, raw))
                .setNeutralButton(I18n.tr("Выбрать слот", "Choose slot", "Elegir espacio"),
                        (d, w) -> showStudioImportSlotPicker(raw, fileName))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showStudioImportSlotPicker(byte[] raw, String sourceName) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
        CharSequence[] labels = new CharSequence[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            CustomLayoutsRuntime.LayoutSlot slot = slots.get(i);
            String label = slot.displayName;
            if (slot.entryName.equals(currentEntryName)) {
                label = label + " •";
            }
            labels[i] = label;
        }
        String dialogTitle = sourceName != null && !sourceName.isEmpty()
                ? I18n.tr("Куда импортировать (" + sourceName + ")",
                        "Import target (" + sourceName + ")",
                        "Importar en (" + sourceName + ")")
                : I18n.tr("Выберите слот для раскладки",
                        "Choose target layout slot",
                        "Elige el espacio de destino");
        new AlertDialog.Builder(activity)
                .setTitle(dialogTitle)
                .setItems(labels, (d, which) -> applyImportedLayoutToSlot(slots.get(which).entryName, raw))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void applyImportedLayoutToSlot(String targetEntry, byte[] raw) {
        boolean ok = CustomLayoutsRuntime.saveOverride(activity, targetEntry, raw);
        if (!ok) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось сохранить импортированную раскладку",
                            "Failed to save imported layout",
                            "No se pudo guardar la distribución importada"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        ModJournal.record(ModJournal.Event.LAYOUT_IMPORT);
        CustomLayoutsRuntime.clearLayoutCachesAndReload();
        loadLayout(targetEntry);
        String title = CustomLayoutsRuntime.displayNameForEntry(targetEntry);
        Toast.makeText(activity,
                I18n.tr("Импортировано в «" + title + "» и сохранено",
                        "Imported into \"" + title + "\" and saved",
                        "Importado en «" + title + "» y guardado"),
                Toast.LENGTH_LONG).show();
    }

    private void confirmStudioImport(Map<String, byte[]> layouts, boolean isBackupArchive) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        int count = layouts.size();
        String msg = isBackupArchive
                ? I18n.tr("В архиве " + count + " раскл. «Добавить» сохранит остальные ваши раскладки, «Заменить все» очистит старые и восстановит только архив.",
                        "Archive contains " + count + " layout(s). \"Add\" keeps your other saved layouts; \"Replace all\" clears them first.",
                        "El archivo contiene " + count + " distribución(es). «Añadir» conserva las demás; «Reemplazar todo» borra las anteriores.")
                : I18n.tr("Найдено раскладок в ZIP: " + count + ". Добавить их к вашим раскладкам без удаления остальных?",
                        "Found " + count + " layout(s) in ZIP. Add them without removing your other saved layouts?",
                        "Se encontraron " + count + " distribución(es) en el ZIP. ¿Añadirlas sin borrar las demás?");
        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Импорт раскладок из ZIP", "Import layouts from ZIP", "Importar distribuciones del ZIP"))
                .setMessage(msg)
                .setPositiveButton(I18n.tr("Добавить", "Add", "Añadir"), (d, w) -> restoreStudioLayouts(layouts, false))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null);
        if (isBackupArchive) {
            b.setNeutralButton(I18n.tr("Заменить все", "Replace all", "Reemplazar todo"),
                    (d, w) -> restoreStudioLayouts(layouts, true));
        }
        b.show();
    }

    private void restoreStudioLayouts(Map<String, byte[]> layouts, boolean replaceAll) {
        // Keep the editor stable until the new set is published and loaded.
        AlertDialog progress = new AlertDialog.Builder(activity)
                .setMessage(I18n.tr("Импортируем раскладки…", "Importing layouts…", "Importando distribuciones…"))
                .setCancelable(false).show();
        new Thread(() -> {
            Exception failure = null;
            String firstImported = null;
            try {
                if (replaceAll) {
                    CustomLayoutsRuntime.replaceOverrides(activity, layouts);
                } else {
                    for (Map.Entry<String, byte[]> e : layouts.entrySet()) {
                        if (!CustomLayoutsRuntime.saveOverride(activity, e.getKey(), e.getValue())) {
                            throw new IllegalStateException("saveOverride failed for " + e.getKey());
                        }
                    }
                }
                if (!layouts.isEmpty()) {
                    firstImported = layouts.keySet().iterator().next();
                }
                ModJournal.record(ModJournal.Event.LAYOUT_IMPORT);
            } catch (Exception e) {
                ModJournal.record(ModJournal.Event.LAYOUT_ERROR);
                failure = e;
            }
            Exception result = failure;
            String targetEntry = firstImported != null && !layouts.containsKey(currentEntryName)
                    ? firstImported : currentEntryName;
            int importedCount = layouts.size();
            activity.runOnUiThread(() -> {
                progress.dismiss();
                if (result != null) {
                    Toast.makeText(activity, I18n.tr("Ошибка импорта: ", "Import error: ", "Error al importar: ")
                            + result.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
                CustomLayoutsRuntime.clearLayoutCachesAndReload();
                if (activity.isFinishing() || activity.isDestroyed()) return;
                loadLayout(targetEntry);
                Toast.makeText(activity,
                        I18n.tr("Импортировано раскладок: " + importedCount,
                                "Imported " + importedCount + " layout(s)",
                                "Distribuciones importadas: " + importedCount),
                        Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private static void setTextIfDifferent(EditText et, String value) {
        String target = value != null ? value : "";
        if (!target.equals(et.getText().toString())) {
            et.setText(target);
            et.setSelection(target.length());
        }
    }

    private void renderRowTabs() {
        rowTabsContainer.removeAllViews();
        if (currentLayout == null) return;
        boolean ru = isRussian();
        int visibleRows = Math.min(5, currentLayout.rows.size());
        if (selectedRowIndex >= visibleRows) {
            selectedRowIndex = Math.max(0, visibleRows - 1);
        }
        for (int i = 0; i < visibleRows; i++) {
            final int rowIdx = i;
            SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(i);
            TextView chip = new TextView(activity);
            chip.setText(SwiftKeyLayoutCodec.rowSummary(row, i, ru));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            boolean active = (i == selectedRowIndex);
            chip.setTextColor(active ? onAccentTextColor() : primaryTextColor());
            chip.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            chip.setPadding(dp(12), dp(7), dp(12), dp(7));
            chip.setBackground(roundedRect(active ? accentColor() : cardColor(), active ? accentColor() : strokeColor(), dp(16), dp(1)));
            chip.setOnClickListener(v -> {
                selectedRowIndex = rowIdx;
                selectedKeyIndex = -1;
                typingBatchActive = false;
                renderAll();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(6);
            rowTabsContainer.addView(chip, lp);
        }
    }

    private void renderKeyboardPreview() {
        previewContainer.removeAllViews();
        previewContainer.setMinimumHeight(minPreviewHeightPx > 0 ? minPreviewHeightPx : dp(244));
        previewContainer.post(() -> {
            int h = previewContainer.getHeight();
            if (h > minPreviewHeightPx) minPreviewHeightPx = h;
        });
        if (animateNextPreviewSwap) {
            animateNextPreviewSwap = false;
            previewContainer.setAlpha(0.4f);
            previewContainer.animate().alpha(1f).setDuration(100L).start();
        }
        if (!themeAssetsLoaded) {
            activeThemePalette = ThemeStudioRuntime.resolvePreviewPalette(activity, darkMode);
            activeThemeAssets = ThemeStudioRuntime.resolvePreviewAssets(activity, darkMode);
            themeAssetsLoaded = true;
        }
        Drawable fallbackBg = roundedRect(previewBgColor(), strokeColor(), dp(12), dp(1));
        Drawable themedBg = activeThemeAssets != null ? activeThemeAssets.backgroundDrawable(null) : null;
        if (themedBg != null) {
            previewContainer.setBackground(themedBg);
            previewContainer.setClipToOutline(true);
        } else {
            previewContainer.setBackground(fallbackBg);
            previewContainer.setClipToOutline(false);
        }
        if (currentLayout == null || currentLayout.rows.isEmpty()) {
            TextView empty = makeText(
                    I18n.tr("Раскладка не загружена", "No layout loaded", "Sin distribución cargada"),
                    14, secondaryTextColor(), false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(24), dp(16), dp(24));
            previewContainer.addView(empty);
            return;
        }

        int maxMain = Math.min(4, currentLayout.rows.size());
        for (int r = 0; r < maxMain; r++) {
            previewContainer.addView(buildPreviewRow(r, currentLayout.rows.get(r)));
        }
        if (currentLayout.rows.size() > maxMain) {
            previewContainer.addView(buildPreviewRow(maxMain, currentLayout.rows.get(maxMain)));
        }
    }

    private View buildPreviewRow(final int rowIdx, SwiftKeyLayoutCodec.Row row) {
        LinearLayout rowView = new LinearLayout(activity);
        rowView.setOrientation(LinearLayout.HORIZONTAL);
        rowView.setGravity(Gravity.CENTER_VERTICAL);
        boolean isSelectedRow = (rowIdx == selectedRowIndex);

        boolean seamless = activeThemePalette != null && activeThemePalette.seamless;
        boolean liquidGlass = activeThemePalette != null && activeThemePalette.liquidGlass;
        float gapH = activeThemePalette != null ? activeThemePalette.keyGapH : 0f;
        float gapV = activeThemePalette != null ? activeThemePalette.keyGapV : 0f;
        int fontScale = activeThemePalette != null ? activeThemePalette.fontScalePercent : 100;
        int hintScale = activeThemePalette != null ? activeThemePalette.secondaryFontScalePercent : 100;

        int heightPx = Math.max(dp(36), Math.min(dp(68), Math.round(dp(48) * (float) Math.max(0.5, row.height))));
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
        int rowVertMargin = seamless ? 0 : Math.max(0, Math.round(dp(2) + dp(1) * gapV * 0.5f));
        rowLp.topMargin = rowVertMargin;
        rowLp.bottomMargin = rowVertMargin;
        rowView.setLayoutParams(rowLp);

        if (isSelectedRow) {
            rowView.setBackground(roundedRect(previewSelectedRowBgColor(), accentSoftStrokeColor(),
                    seamless ? 0 : dp(8), dp(1)));
            rowView.setPadding(seamless ? 0 : dp(2), seamless ? 0 : dp(2), seamless ? 0 : dp(2), seamless ? 0 : dp(2));
        } else {
            rowView.setPadding(seamless ? 0 : dp(2), 0, seamless ? 0 : dp(2), 0);
        }

        int tileCorner = seamless ? 0 : (liquidGlass ? dp(9) : dp(6));
        int tileMarginH = seamless ? 0 : Math.max(0, Math.round(dp(1) + dp(1) * gapH * 0.5f));
        int tileMarginV = seamless ? 0 : dp(1);

        for (int k = 0; k < row.keys.size(); k++) {
            final int keyIdx = k;
            final SwiftKeyLayoutCodec.Key key = row.keys.get(k);
            boolean isSelectedKey = isSelectedRow && (keyIdx == selectedKeyIndex);
            boolean isHighlightedKey = (rowIdx == highlightedRowIndex) && (keyIdx == highlightedKeyIndex);
            final boolean isFunc = isFuncPreviewKey(key);
            float weight = (float) Math.max(2.0, key.width);

            FrameLayout tile = new FrameLayout(activity);
            int fillColor;
            int borderColor;
            int borderWidth;
            if (isHighlightedKey) {
                fillColor = Color.parseColor("#10B981");
                borderColor = Color.parseColor("#ECFDF5");
                borderWidth = dp(2);
            } else if (isSelectedKey) {
                fillColor = accentColor();
                borderColor = Color.WHITE;
                borderWidth = dp(2);
            } else {
                fillColor = isFunc
                        ? previewFuncKeyBgColor()
                        : (isSelectedRow ? previewKeyBgSelectedColor() : previewKeyBgColor());
                if (seamless) {
                    if (activeThemePalette != null && activeThemePalette.seamlessBorderColor != null
                            && activeThemePalette.seamlessBorderWidthDp > 0f) {
                        int raw = activeThemePalette.seamlessBorderColor;
                        int alpha = Math.max(0, Math.min(255,
                                Math.round(Color.alpha(raw) * (activeThemePalette.seamlessBorderOpacityPercent / 100f))));
                        borderColor = (alpha << 24) | (raw & 0x00FFFFFF);
                        borderWidth = Math.max(1, Math.round(dp(1) * activeThemePalette.seamlessBorderWidthDp));
                    } else if (liquidGlass) {
                        borderColor = previewIsDark() ? Color.argb(72, 255, 255, 255) : Color.argb(96, 0, 0, 0);
                        borderWidth = dp(1);
                    } else {
                        borderColor = Color.TRANSPARENT;
                        borderWidth = 0;
                    }
                } else if (liquidGlass) {
                    borderColor = previewIsDark() ? Color.argb(90, 255, 255, 255) : Color.argb(110, 255, 255, 255);
                    borderWidth = dp(1);
                } else {
                    borderColor = isSelectedRow ? accentSoftStrokeColor() : previewKeyStrokeColor();
                    borderWidth = dp(1);
                }
            }
            tile.setBackground(roundedRect(fillColor, borderColor, tileCorner, borderWidth));
            String keyType = themeKeyType(key);
            if (!isSelectedKey && !isHighlightedKey && activeThemeAssets != null) {
                Drawable themedKey = activeThemeAssets.keyDrawable(keyType, seamless, null);
                if (themedKey != null) {
                    boolean addOverlayBorder = borderWidth > 0 && borderColor != Color.TRANSPARENT
                            && ((seamless && activeThemePalette != null && activeThemePalette.seamlessBorderColor != null)
                            || liquidGlass);
                    if (addOverlayBorder) {
                        tile.setBackground(new LayerDrawable(new Drawable[]{
                                themedKey,
                                roundedRect(Color.TRANSPARENT, borderColor, tileCorner, borderWidth)
                        }));
                    } else {
                        tile.setBackground(themedKey);
                    }
                    tile.setPadding(0, 0, 0, 0);
                }
            }

            // Secondary hint preview (aligned to active theme / Theme Studio setting)
            boolean hideHint = activeThemePalette != null && activeThemePalette.hideSecondary;
            String hintAlign = activeThemePalette != null ? activeThemePalette.secondaryAlign : "";
            String hint = hideHint ? "" : SwiftKeyLayoutCodec.hintPreviewText(key);
            if (!hint.isEmpty()) {
                TextView hintTv = new TextView(activity);
                hintTv.setText(hint);
                hintTv.setIncludeFontPadding(false);
                float hintSp = Math.max(5f, Math.min(12.5f, 9.5f * (hintScale / 100f)));
                hintTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, hintSp);
                Typeface hintTf = ThemeStudioRuntime.liveHintTypeface();
                if (hintTf != null) hintTv.setTypeface(hintTf);
                Integer themeHintInk = (!isSelectedKey && !isHighlightedKey && activeThemeAssets != null)
                        ? activeThemeAssets.keyHintColor(keyType) : null;
                int baseHintInk = themeHintInk != null ? themeHintInk : previewHintColor();
                int hintInk = (isSelectedKey || isHighlightedKey)
                        ? ensureReadableInk(Color.parseColor("#E2E8F0"), fillColor, true)
                        : ensureReadableInk(baseHintInk, liquidGlass ? previewBgColor() : fillColor, true);
                hintTv.setTextColor(hintInk);
                hintTv.setSingleLine(true);
                hintTv.setEllipsize(TextUtils.TruncateAt.END);
                int hintGravity;
                if ("CENTER".equals(hintAlign)) {
                    hintGravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                } else if ("LEFT".equals(hintAlign)) {
                    hintGravity = Gravity.TOP | Gravity.START;
                } else {
                    hintGravity = Gravity.TOP | Gravity.END;
                }
                FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        hintGravity);
                hlp.topMargin = dp(2);
                if ("LEFT".equals(hintAlign)) {
                    hlp.leftMargin = dp(3);
                } else if ("RIGHT".equals(hintAlign) || hintAlign.isEmpty()) {
                    hlp.rightMargin = dp(3);
                }
                tile.addView(hintTv, hlp);
            }

            // Main label (real theme icon if available, otherwise scaled text label)
            String display = SwiftKeyLayoutCodec.keyDisplayText(key);
            Drawable themeIcon = activeThemeAssets != null ? activeThemeAssets.iconDrawable(display) : null;
            if (themeIcon != null) {
                Drawable iconCopy = themeIcon.getConstantState() != null
                        ? themeIcon.getConstantState().newDrawable(activity.getResources()).mutate()
                        : themeIcon.mutate();
                ImageView iv = new ImageView(activity);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                if (isSelectedKey || isHighlightedKey) {
                    iv.setColorFilter(ensureReadableInk(Color.WHITE, fillColor, false), PorterDuff.Mode.SRC_IN);
                }
                iv.setImageDrawable(iconCopy);
                int iconPx = Math.max(dp(14), Math.min(dp(26), Math.round(dp(20) * (fontScale / 100f))));
                tile.addView(iv, new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
            } else {
                TextView mainTv = new TextView(activity);
                mainTv.setText(display);
                mainTv.setIncludeFontPadding(false);
                float baseMainSp = display.length() > 2 ? 12f : 18f;
                float mainSp = Math.max(8f, Math.min(26f, baseMainSp * (fontScale / 100f)));
                mainTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, mainSp);
                Integer themeMainInk = (!isSelectedKey && !isHighlightedKey && activeThemeAssets != null)
                        ? activeThemeAssets.keyTextColor(keyType) : null;
                int baseMainInk = themeMainInk != null
                        ? themeMainInk
                        : ((isFunc && activeThemePalette != null && activeThemePalette.accentColor != null)
                        ? activeThemePalette.accentColor
                        : previewTextColor());
                int mainInk = (isSelectedKey || isHighlightedKey)
                        ? ensureReadableInk(Color.WHITE, fillColor, false)
                        : ensureReadableInk(baseMainInk, liquidGlass ? previewBgColor() : fillColor, false);
                mainTv.setTextColor(mainInk);
                mainTv.setSingleLine(true);
                Typeface mainTf = ThemeStudioRuntime.liveMainTypeface();
                mainTv.setTypeface(mainTf, (isSelectedKey || isHighlightedKey) ? Typeface.BOLD : Typeface.NORMAL);
                FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER);
                if (!hint.isEmpty()) {
                    mainTv.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    mlp.bottomMargin = dp(3);
                } else {
                    mainTv.setGravity(Gravity.CENTER);
                }
                tile.addView(mainTv, mlp);
            }

            // Subtle dot indicator if long-press popups exist
            if (key.longPress != null && !key.longPress.isEmpty()) {
                View dot = new View(activity);
                int dotColor = (isSelectedKey || isHighlightedKey)
                        ? ensureReadableInk(Color.WHITE, fillColor, false) : accentColor();
                dot.setBackground(roundedRect(dotColor, dotColor, dp(2), 0));
                FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(dp(4), dp(4),
                        Gravity.BOTTOM | Gravity.START);
                dlp.leftMargin = dp(3);
                dlp.bottomMargin = dp(2);
                tile.addView(dot, dlp);
            }

            // Amber diff dot (top-left) when key differs from built-in APK layout
            if (isKeyModified(rowIdx, keyIdx)) {
                View diffDot = new View(activity);
                int diffColor = Color.parseColor(darkMode ? "#F59E0B" : "#D97706");
                diffDot.setBackground(roundedRect(diffColor, diffColor, dp(3), 0));
                FrameLayout.LayoutParams ddlp = new FrameLayout.LayoutParams(dp(5), dp(5),
                        Gravity.TOP | Gravity.START);
                ddlp.topMargin = dp(2);
                ddlp.leftMargin = dp(2);
                tile.addView(diffDot, ddlp);
            }

            tile.setOnClickListener(v -> {
                if (selectedRowIndex == rowIdx && selectedKeyIndex == keyIdx) return;
                boolean rowChanged = (selectedRowIndex != rowIdx);
                selectedRowIndex = rowIdx;
                selectedKeyIndex = keyIdx;
                typingBatchActive = false;
                if (rowChanged) renderRowTabs();
                renderKeyboardPreview();
                renderRowInfo();
                renderInlineEditor();
            });

            LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
            tileLp.leftMargin = tileMarginH;
            tileLp.rightMargin = tileMarginH;
            tileLp.topMargin = tileMarginV;
            tileLp.bottomMargin = tileMarginV;
            rowView.addView(tile, tileLp);
        }
        return rowView;
    }

    private void renderRowInfo() {
        if (currentLayout == null || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) {
            rowInfoView.setText("");
            return;
        }
        SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        rowInfoView.setText(String.format(Locale.US,
                I18n.tr("Ряд %d · %d кл. · сумма ширины: %.1f%% · высота: %.2f×",
                        "Row %d · %d keys · width sum: %.1f%% · height: %.2f×",
                        "Fila %d · %d teclas · ancho: %.1f%% · altura: %.2f×"),
                selectedRowIndex + 1, row.keys.size(), row.totalWidth(), row.height));
    }

    private void addKeyToSelectedRow() {
        if (currentLayout == null || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) return;
        showKeyActionPicker(true);
    }

    private boolean isCurrentLayoutRussian() {
        String name = currentEntryName != null ? currentEntryName.toLowerCase(Locale.ROOT) : "";
        return name.contains("_ru_") || name.contains("russian");
    }

    private void showKeyActionPicker(boolean addNew) {
        if (currentLayout == null || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) return;
        final SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        if (!addNew && (selectedKeyIndex < 0 || selectedKeyIndex >= row.keys.size())) return;

        final List<CustomKeyActions.ActionSpec> specs = CustomKeyActions.allSpecs();
        String title = addNew
                ? I18n.tr("Новая клавиша — выберите действие", "New key — choose action", "Nueva tecla — elige acción")
                : I18n.tr("Действие клавиши", "Key action", "Acción de tecla");

        ArrayAdapter<CustomKeyActions.ActionSpec> adapter = new ArrayAdapter<>(activity, 0, specs) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                CustomKeyActions.ActionSpec s = specs.get(position);
                LinearLayout rowView = new LinearLayout(activity);
                rowView.setOrientation(LinearLayout.HORIZONTAL);
                rowView.setGravity(Gravity.CENTER_VERTICAL);
                rowView.setPadding(dp(18), dp(10), dp(18), dp(10));

                View badge = ModUiIcons.badge(activity, CustomKeyActions.iconForSpec(s), accentColor());
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(36), dp(36));
                blp.setMarginEnd(dp(12));
                rowView.addView(badge, blp);

                LinearLayout col = new LinearLayout(activity);
                col.setOrientation(LinearLayout.VERTICAL);
                TextView titleTv = makeText(s.title(), 14, primaryTextColor(), true);
                col.addView(titleTv);
                TextView catTv = makeText(s.categoryLabel(), 12, secondaryTextColor(), false);
                col.addView(catTv);
                rowView.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                return rowView;
            }
        };

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setAdapter(adapter, (d, which) -> {
                    CustomKeyActions.ActionSpec spec = specs.get(which);
                    boolean isRu = isCurrentLayoutRussian();
                    pushUndoSnapshot();
                    typingBatchActive = false;
                    if (addNew) {
                        SwiftKeyLayoutCodec.Key created = new SwiftKeyLayoutCodec.Key(
                                null, "", null, "", "?", "", spec.defaultWidth, (byte) 1, null, null);
                        CustomKeyActions.applyAction(created, spec, isRu);
                        created.width = spec.defaultWidth;
                        row.keys.add(created);
                        selectedKeyIndex = row.keys.size() - 1;
                    } else {
                        SwiftKeyLayoutCodec.Key target = row.keys.get(selectedKeyIndex);
                        CustomKeyActions.applyAction(target, spec, isRu);
                    }
                    markDirty();
                    renderAll();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showRowHeightDialog() {
        if (currentLayout == null || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) return;
        final SwiftKeyLayoutCodec.Row row = currentLayout.rows.get(selectedRowIndex);
        final int rowCount = currentLayout.rows.size();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(16), dp(22), dp(8));

        final TextView valueLabel = makeText(String.format(Locale.US, "%.2f×", row.height), 16, primaryTextColor(), true);
        valueLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(valueLabel);

        final SeekBar bar = new SeekBar(activity);
        bar.setMax(22);
        int cur = (int) Math.round((row.height - 0.50) / 0.05);
        bar.setProgress(Math.max(0, Math.min(22, cur)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                double h = 0.50 + progress * 0.05;
                valueLabel.setText(String.format(Locale.US, "%.2f×", h));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(bar);

        LinearLayout presetsRow = new LinearLayout(activity);
        presetsRow.setOrientation(LinearLayout.HORIZONTAL);
        presetsRow.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams presetsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        presetsLp.topMargin = dp(10);
        final double[] presets = {0.85, 1.00, 1.15, 1.25};
        for (int i = 0; i < presets.length; i++) {
            final double presetVal = presets[i];
            Button chip = new Button(activity);
            chip.setText(String.format(Locale.US, "%.2f×", presetVal));
            chip.setAllCaps(false);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setMinWidth(0);
            chip.setMinimumWidth(0);
            chip.setMinHeight(dp(34));
            chip.setMinimumHeight(dp(34));
            chip.setPadding(dp(8), dp(4), dp(8), dp(4));
            ModUiStyle.styleSecondaryButton(chip, activity, 10);
            chip.setOnClickListener(v -> {
                int p = (int) Math.round((presetVal - 0.50) / 0.05);
                bar.setProgress(Math.max(0, Math.min(22, p)));
            });
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < presets.length - 1) chipLp.rightMargin = dp(6);
            presetsRow.addView(chip, chipLp);
        }
        box.addView(presetsRow, presetsLp);

        final CheckBox applyAllCheck = new CheckBox(activity);
        applyAllCheck.setText(I18n.tr(
                "Применить ко всем рядам (" + rowCount + ")",
                "Apply to all rows (" + rowCount + ")",
                "Aplicar a todas las filas (" + rowCount + ")"));
        applyAllCheck.setTextColor(primaryTextColor());
        applyAllCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.topMargin = dp(12);
        box.addView(applyAllCheck, checkLp);

        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Высота ряда " + (selectedRowIndex + 1),
                        "Row " + (selectedRowIndex + 1) + " height",
                        "Altura de fila " + (selectedRowIndex + 1)))
                .setView(box)
                .setPositiveButton(I18n.tr("OK", "OK", "OK"), (d, which) -> {
                    pushUndoSnapshot();
                    typingBatchActive = false;
                    double targetHeight = 0.50 + bar.getProgress() * 0.05;
                    if (applyAllCheck.isChecked()) {
                        int count = currentLayout.setAllRowHeights(targetHeight);
                        Toast.makeText(activity,
                                String.format(Locale.US,
                                        I18n.tr("Высота %.2f× применена ко всем рядам (%d)",
                                                "Height %.2f× applied to all rows (%d)",
                                                "Altura %.2f× aplicada a todas las filas (%d)"),
                                        targetHeight, count),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        row.height = targetHeight;
                    }
                    markDirty();
                    renderAll();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void normalizeSelectedRow() {
        if (currentLayout == null || selectedRowIndex < 0 || selectedRowIndex >= currentLayout.rows.size()) return;
        pushUndoSnapshot();
        typingBatchActive = false;
        currentLayout.rows.get(selectedRowIndex).normalizeWidths();
        markDirty();
        renderAll();
        Toast.makeText(activity,
                I18n.tr("Ширина клавиш выровнена до 100%", "Key widths normalized to 100%", "Anchos normalizados al 100%"),
                Toast.LENGTH_SHORT).show();
    }

    private void showSlotPicker() {
        final List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
        CharSequence[] labels = new CharSequence[slots.size()];
        String modifiedTag = I18n.tr(" (изменена)", " (modified)", " (modificada)");
        int subColor = ModUiStyle.secondaryTextColor(activity);
        for (int i = 0; i < slots.size(); i++) {
            CustomLayoutsRuntime.LayoutSlot s = slots.get(i);
            String title = CustomLayoutsRuntime.hasOverride(activity, s.entryName)
                    ? s.displayName + modifiedTag : s.displayName;
            String desc = CustomLayoutsRuntime.hasOverride(activity, s.entryName)
                    ? I18n.tr("Пользовательская раскладка", "Custom layout", "Distribución personalizada")
                    : CustomLayoutsRuntime.describeLayout(s.entryName);
            if (desc != null && !desc.isEmpty()) {
                android.text.SpannableString sp = new android.text.SpannableString(title + "\n" + desc);
                int start = title.length() + 1;
                sp.setSpan(new android.text.style.RelativeSizeSpan(0.82f), start, sp.length(), 0);
                sp.setSpan(new android.text.style.ForegroundColorSpan(subColor), start, sp.length(), 0);
                labels[i] = sp;
            } else {
                labels[i] = title;
            }
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Выбор раскладки", "Choose layout", "Elegir distribución"))
                .setItems(labels, (d, which) -> {
                    String next = slots.get(which).entryName;
                    if (dirty) {
                        new AlertDialog.Builder(activity)
                                .setMessage(I18n.tr("Несохранённые изменения будут потеряны. Продолжить?",
                                        "Unsaved changes will be lost. Continue?",
                                        "Los cambios no guardados se perderán. ¿Continuar?"))
                                .setPositiveButton(I18n.tr("Да", "Yes", "Sí"), (d2, w2) -> loadLayout(next))
                                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                                .show();
                    } else {
                        loadLayout(next);
                    }
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void saveLayout() {
        saveLayout(true);
    }

    private void saveLayout(boolean showToast) {
        if (currentLayout == null) return;
        try {
            byte[] encoded = SwiftKeyLayoutCodec.serializeZlib(currentLayout);
            boolean ok = CustomLayoutsRuntime.saveOverride(activity, currentEntryName, encoded);
            if (ok) {
                dirty = false;
                typingBatchActive = false;
                boolean testing = (testKeyboardEt != null && testKeyboardEt.hasFocus());
                if (testing) {
                    CustomLayoutsRuntime.setTestPreview(currentEntryName, encoded);
                } else {
                    CustomLayoutsRuntime.clearTestPreview();
                }
                CustomLayoutsRuntime.clearLayoutCachesAndReload();
                if (testing) {
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.restartInput(testKeyboardEt);
                    }
                }
                updateTitle();
                renderAll();
                if (showToast) {
                    Toast.makeText(activity,
                            I18n.tr("Сохранено и применено!",
                                    "Saved and applied!",
                                    "¡Guardado y aplicado!"),
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(activity,
                        I18n.tr("Не удалось сохранить раскладку", "Failed to save layout", "No se pudo guardar la distribución"),
                        Toast.LENGTH_LONG).show();
            }
        } catch (Throwable t) {
            Toast.makeText(activity,
                    I18n.tr("Ошибка сохранения: ", "Save error: ", "Error al guardar: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmReset() {
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Сбросить раскладку?", "Reset layout?", "¿Restablecer distribución?"))
                .setMessage(I18n.tr("Вернётся встроенная версия из APK.",
                        "This restores the built-in layout from the APK.",
                        "Se restaurará la distribución integrada del APK."))
                .setPositiveButton(I18n.tr("Сбросить", "Reset", "Restablecer"), (d, which) -> {
                    CustomLayoutsRuntime.deleteOverride(activity, currentEntryName);
                    loadLayout(currentEntryName);
                    if (testKeyboardEt != null) {
                        testKeyboardEt.postDelayed(() -> {
                            if (testKeyboardEt.hasFocus() && currentLayout != null) {
                                bindTestPreview();
                            } else {
                                CustomLayoutsRuntime.clearTestPreview();
                            }
                            CustomLayoutsRuntime.clearLayoutCachesAndReload();
                            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                            if (imm != null) {
                                imm.restartInput(testKeyboardEt);
                            }
                        }, 120);
                    }
                    Toast.makeText(activity,
                            I18n.tr("Сброшено на встроенную версию", "Reset to built-in layout", "Restablecida a la integrada"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void handleClose() {
        CustomLayoutsRuntime.clearTestPreview();
        if (!dirty) {
            activity.finish();
            return;
        }
        new AlertDialog.Builder(activity)
                .setMessage(I18n.tr("Сохранить изменения перед выходом?",
                        "Save changes before closing?",
                        "¿Guardar cambios antes de salir?"))
                .setPositiveButton(I18n.tr("Сохранить", "Save", "Guardar"), (d, w) -> {
                    saveLayout();
                    if (!dirty) activity.finish();
                })
                .setNeutralButton(I18n.tr("Выйти", "Discard", "Descartar"), (d, w) -> activity.finish())
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void markDirty() {
        dirty = true;
        updateTitle();
        resetButton.setEnabled(true);
        resetButton.setAlpha(1f);
    }

    private void updateTitle() {
        String t = "Layout Studio" + (dirty ? " *" : "");
        activity.setTitle(t);
        ActionBar bar = activity.getActionBar();
        if (bar != null) bar.setTitle(t);
    }

    private boolean isRussian() {
        String lang = Locale.getDefault().getLanguage();
        return "ru".equalsIgnoreCase(lang);
    }

    private int accentColor() {
        TypedValue tv = new TypedValue();
        activity.getTheme().resolveAttribute(android.R.attr.colorAccent, tv, true);
        return tv.resourceId != 0
                ? activity.getResources().getColor(tv.resourceId, activity.getTheme())
                : (tv.data != 0 ? tv.data : Color.parseColor("#2563EB"));
    }

    private int onAccentTextColor() {
        return ensureReadableInk(Color.WHITE, accentColor(), false);
    }

    private int primaryTextColor() {
        return darkMode ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A");
    }

    private int secondaryTextColor() {
        return darkMode ? Color.parseColor("#94A3B8") : Color.parseColor("#475569");
    }

    private int cardColor() {
        return darkMode ? Color.parseColor("#1E293B") : Color.parseColor("#F8FAFC");
    }

    private int keyboardBgColor() {
        return darkMode ? Color.parseColor("#0F172A") : Color.parseColor("#E2E8F0");
    }

    private int keyBgColor() {
        return darkMode ? Color.parseColor("#334155") : Color.parseColor("#FFFFFF");
    }

    private int keyBgSelectedColor() {
        return darkMode ? Color.parseColor("#3B4D6B") : Color.parseColor("#FFFFFF");
    }

    private int selectedRowBgColor() {
        return darkMode ? Color.parseColor("#1E3A5F") : Color.parseColor("#DBEAFE");
    }

    private String themeKeyType(SwiftKeyLayoutCodec.Key key) {
        if (key == null) return "base";
        if (key.isSpacebar()) return "spacebar";
        String lbl = key.label != null ? key.label : "";
        if ("icon_ShiftKey".equals(lbl)) return "shift";
        if ("icon_DeleteKey".equals(lbl)) return "backspace";
        if ("icon_IMEGoKey".equals(lbl) || "icon_ReturnKey".equals(lbl)) return "go";
        if ("123".equals(lbl) || "label_ABC".equals(lbl)) return "123";
        if ("icon_leftArrow".equals(lbl) || "icon_rightArrow".equals(lbl)
                || "icon_upArrow".equals(lbl) || "icon_downArrow".equals(lbl)) {
            return "arrow";
        }
        return isFuncPreviewKey(key) ? "function" : "base";
    }

    private boolean isFuncPreviewKey(SwiftKeyLayoutCodec.Key key) {
        if (key == null) return false;
        if (key.isIconKey() || key.keyType() == 0x00090000 || CustomKeyActions.isModAction(key)) return true;
        String lbl = key.label != null ? key.label : "";
        return "123".equals(lbl) || "label_ABC".equals(lbl) || "ABC".equals(lbl)
                || "{&=".equals(lbl) || "{&=".equals(lbl) || "En".equals(lbl) || "Ru".equals(lbl);
    }

    private static int colorLuma(int color) {
        return (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114) / 1000;
    }

    private boolean previewIsDark() {
        return colorLuma(previewBgColor()) < 140;
    }

    private int previewBgColor() {
        return (activeThemePalette != null && activeThemePalette.backgroundColor != null)
                ? activeThemePalette.backgroundColor : keyboardBgColor();
    }

    private int previewKeyBgColor() {
        if (activeThemePalette != null && activeThemePalette.keyBgColor != null) {
            return activeThemePalette.keyBgColor;
        }
        return previewIsDark() ? Color.parseColor("#2B2D34") : Color.parseColor("#FFFFFF");
    }

    private int previewFuncKeyBgColor() {
        if (activeThemePalette != null && activeThemePalette.funcKeyBgColor != null) {
            return activeThemePalette.funcKeyBgColor;
        }
        return previewIsDark() ? Color.parseColor("#1E2026") : Color.parseColor("#D5D9E0");
    }

    private int previewKeyBgSelectedColor() {
        return previewKeyBgColor();
    }

    private int previewSelectedRowBgColor() {
        return previewIsDark() ? Color.argb(56, 59, 130, 246) : Color.argb(42, 37, 99, 235);
    }

    private int previewKeyStrokeColor() {
        return previewIsDark() ? Color.argb(38, 255, 255, 255) : Color.argb(42, 0, 0, 0);
    }

    private int previewTextColor() {
        if (activeThemePalette != null && activeThemePalette.textColor != null) {
            return activeThemePalette.textColor;
        }
        return previewIsDark() ? Color.parseColor("#F8FAFC") : Color.parseColor("#111827");
    }

    private int previewHintColor() {
        if (activeThemePalette != null && activeThemePalette.hintColor != null) {
            return activeThemePalette.hintColor;
        }
        return previewIsDark() ? Color.parseColor("#B0B6C2") : Color.parseColor("#5D6470");
    }

    private int ensureReadableInk(int candidate, int bg, boolean isHint) {
        int bgLum = colorLuma(bg);
        int fgLum = colorLuma(candidate);
        int minDiff = isHint ? 65 : 95;
        if (Math.abs(fgLum - bgLum) >= minDiff) {
            return candidate;
        }
        if (bgLum >= 140) {
            return isHint ? Color.parseColor("#475569") : Color.parseColor("#111827");
        }
        return isHint ? Color.parseColor("#CBD5E1") : Color.parseColor("#F8FAFC");
    }

    private int strokeColor() {
        return darkMode ? Color.parseColor("#475569") : Color.parseColor("#CBD5E1");
    }

    private int accentSoftStrokeColor() {
        int c = accentColor();
        return Color.argb(140, Color.red(c), Color.green(c), Color.blue(c));
    }

    private GradientDrawable roundedRect(int fill, int stroke, int radiusPx, int strokeWidthPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radiusPx);
        d.setColor(fill);
        if (strokeWidthPx > 0) d.setStroke(strokeWidthPx, stroke);
        return d;
    }

    private TextView makeText(String text, int sp, int color, boolean bold) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
