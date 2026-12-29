// Adapted from gusruben/swiftkey-mods, GPL-3.0. See THIRD_PARTY_NOTICES.md.
package app.morphe.extension.swiftkey.mods.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.widget.Toolbar;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiIcons;
import app.morphe.extension.swiftkey.ModUiStyle;
import app.morphe.extension.swiftkey.mods.editor.TextEditOverlay;
import app.morphe.extension.swiftkey.mods.visual.KeysCafeEffects;
import app.morphe.extension.swiftkey.mods.layout.LayoutStudioScreen;
import app.morphe.extension.swiftkey.mods.theme.ThemeCatalogScreen;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioScreen;
import app.morphe.extension.swiftkey.mods.twothumb.TwoThumbSwipe;
import app.morphe.extension.swiftkey.mods.typing.CapitalIPatch;
import app.morphe.extension.swiftkey.mods.visual.KeyHintWatermark;
import app.morphe.extension.swiftkey.mods.visual.KeyPressRipple;
import app.morphe.extension.swiftkey.mods.visual.RainbowTrailPatch;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceConfig;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * The "Mods" settings screen, opened from SwiftKey's home settings. Built in code with
 * platform widgets so it doesn't depend on SwiftKey's (obfuscated) settings framework.
 * <p>
 * It has no activity of its own (that would need a manifest entry): it takes over one SwiftKey
 * already declares, {@link #HOST_ACTIVITY}, when started with {@link #intent}. The patch calls
 * {@link #beforeCreate} and {@link #onCreate} from the host's onCreate.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class ModsSettingsScreen {
    // A plain Activity (not AppCompat, so the platform theme works) whose own onCreate runs some
    // setup and finishes at once. The Mods screen skips that onCreate after super.onCreate.
    private static final String HOST_ACTIVITY = "com.touchtype.installer.none.NoInstaller";
    private static final String EXTRA_MODS_SETTINGS = "app.morphe.swiftkey.MODS_SETTINGS";
    private static final String EXTRA_APPEARANCE_SCREEN = "app.morphe.swiftkey.APPEARANCE_SETTINGS";
    private static final String EXTRA_TYPING_SCREEN = "app.morphe.swiftkey.TYPING_SETTINGS";
    private static final String EXTRA_BACKUP_SCREEN = "app.morphe.swiftkey.BACKUP_SETTINGS";
    private static final String EXTRA_ABOUT_SCREEN = "app.morphe.swiftkey.ABOUT_MOD";
    private static final String EXTRA_HIGHLIGHT_TARGET = "app.morphe.swiftkey.HIGHLIGHT_TARGET";
    private static final String URL_GITHUB_REPO = "https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice";
    private static final String URL_GITHUB_RELEASES_API = "https://api.github.com/repos/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases?per_page=10";
    private static final String URL_TELEGRAM = "https://t.me/swiftkey_reborn";
    private static final String URL_BOOSTY = "https://boosty.to/electroundead";
    private static final String URL_4PDA_PROFILE = "https://4pda.to/forum/index.php?showuser=1951052";
    private static final String WALLET_USDT_TON = "UQDvOdTPAoCqlkgJ_7uvL2NOTT27IyiGstilNO92L3RYH7fd";
    private static final String WALLET_USDT_TRC20 = "THdVnJNCgf41F8cgRy8LcVrJN7LiuRBZaC";
    private static final String WALLET_USDT_EVM = "0x953254AF89D7E3bbD9B3a713f44A1148B61fb5f0";
    private static final String WALLET_USDT_SOL = "AQXhSWY4brvFqY4Hv2xwLdGdkWAJBD8f1J6XiPLfyafH";
    private static final String URL_MORPHE_MAIN = "https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json";
    private static final String URL_MORPHE_BETA = "https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/beta/patches-bundle.json";
    private static final String GIGAAM_SETTINGS_ACTIVITY = "hooman.morphe.extension.swiftkey.gigaam.GigaAmSettingsActivity";
    private static final String TOOLBAR_SETTINGS_ACTIVITY = "app.morphe.extension.swiftkey.ToolbarSettingsActivity";
    private static final String MAC_CLIPBOARD_ACTIVITY = "app.morphe.extension.swiftkey.MacClipboardSettingsActivity";
    private static final int REQUEST_IMPORT_LAYOUT = 0x534B;
    private static final int REQUEST_EXPORT_LAYOUT = 0x534C;
    private static final int REQUEST_EXPORT_BACKUP = 0x5360;
    private static final int REQUEST_IMPORT_BACKUP = 0x534E;

    private static final java.util.WeakHashMap<Activity, ModsSettingsScreen> activeScreens = new java.util.WeakHashMap<>();

    private final Activity activity;
    private SharedPreferences preferences;
    private ScrollView contentScroll;
    private final java.util.Map<String, View> anchorViews = new java.util.HashMap<>();
    private String pendingHighlightTarget;
    private boolean lastAppearanceStockHints;
    private boolean lastAppearanceCustomStyle;
    private LinearLayout list;
    private LinearLayout importedLayoutsContainer;
    private LinearLayout quickStartSlot;
    private TextView badgeGigaAm;
    private TextView badgeTyping;
    private TextView badgeAppearance;
    private TextView badgeThemeStudio;
    private TextView badgeLayoutStudio;
    private String pendingExportEntryName;

    private ModsSettingsScreen(Activity activity) {
        this.activity = activity;
    }

    /** Opens the Mods screen. Explicit, so it follows the package name of "Install alongside original". */
    public static Intent intent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_MODS_SETTINGS, true);
    }

    /** Opens the Appearance sub-screen with all key & visual effects. */
    public static Intent appearanceIntent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_APPEARANCE_SCREEN, true);
    }

    /** Opens the Typing sub-screen with Flow sensitivity and typing mods. */
    public static Intent typingIntent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_TYPING_SCREEN, true);
    }

    /** Opens the Backup & reset sub-screen. */
    public static Intent backupIntent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_BACKUP_SCREEN, true);
    }

    /** Opens the About SwiftKey Reborn sub-screen. */
    public static Intent aboutIntent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_ABOUT_SCREEN, true);
    }

    private static Intent withHighlight(Intent intent, String targetId) {
        if (targetId != null && !targetId.isEmpty()) {
            intent.putExtra(EXTRA_HIGHLIGHT_TARGET, targetId);
        }
        return intent;
    }

    private static boolean isModsScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_MODS_SETTINGS, false);
    }

    private static boolean isAppearanceScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_APPEARANCE_SCREEN, false);
    }

    private static boolean isTypingScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_TYPING_SCREEN, false);
    }

    private static boolean isBackupScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_BACKUP_SCREEN, false);
    }

    private static boolean isAboutScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_ABOUT_SCREEN, false);
    }

    /** Called first in the host's onCreate, before super.onCreate. */
    public static void beforeCreate(Activity activity) {
        if (ThemeCatalogScreen.isThemeCatalogIntent(activity)) {
            ThemeCatalogScreen.beforeCreate(activity);
            return;
        }
        if (ThemeStudioScreen.isThemeStudioIntent(activity)) {
            ThemeStudioScreen.beforeCreate(activity);
            return;
        }
        if (LayoutStudioScreen.isPatchEnabled() && LayoutStudioScreen.isLayoutStudioIntent(activity)) {
            LayoutStudioScreen.beforeCreate(activity);
            return;
        }
        if (!isModsScreen(activity) && !isAppearanceScreen(activity)
                && !isTypingScreen(activity) && !isBackupScreen(activity)
                && !isAboutScreen(activity)) return;
        // DayNight follows the system dark mode; it needs API 29.
        activity.setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        // Our own Toolbar instead of the window's action bar: on Android 15 the window is edge to
        // edge, so the window's bar overlapped the first rows. The root takes the system bar insets.
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    /**
     * Called right after the host's super.onCreate.
     *
     * @return Whether this built the Mods screen, in which case the host's own onCreate must stop.
     */
    public static boolean onCreate(Activity activity) {
        if (ThemeCatalogScreen.onCreate(activity)) return true;
        if (ThemeStudioScreen.onCreate(activity)) return true;
        if (LayoutStudioScreen.isPatchEnabled() && LayoutStudioScreen.onCreate(activity)) return true;
        if (isAppearanceScreen(activity)) {
            ModsSettingsScreen screen = new ModsSettingsScreen(activity);
            activeScreens.put(activity, screen);
            screen.buildAppearance();
            return true;
        }
        if (isTypingScreen(activity)) {
            ModsSettingsScreen screen = new ModsSettingsScreen(activity);
            activeScreens.put(activity, screen);
            screen.buildTyping();
            return true;
        }
        if (isBackupScreen(activity)) {
            ModsSettingsScreen screen = new ModsSettingsScreen(activity);
            activeScreens.put(activity, screen);
            screen.buildBackup();
            return true;
        }
        if (isAboutScreen(activity)) {
            ModsSettingsScreen screen = new ModsSettingsScreen(activity);
            activeScreens.put(activity, screen);
            screen.buildAbout();
            return true;
        }
        if (!isModsScreen(activity)) return false;
        ModsSettingsScreen screen = new ModsSettingsScreen(activity);
        activeScreens.put(activity, screen);
        screen.build();
        return true;
    }

    /** Called from the host activity's onActivityResult. */
    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (ThemeStudioScreen.isThemeStudioIntent(activity)) {
            ThemeStudioScreen.onActivityResult(activity, requestCode, resultCode, data);
            return;
        }
        if (LayoutStudioScreen.isPatchEnabled() && LayoutStudioScreen.isLayoutStudioIntent(activity)) {
            LayoutStudioScreen.onActivityResult(activity, requestCode, resultCode, data);
            return;
        }
        if (!isModsScreen(activity) && !isBackupScreen(activity)) return;
        ModsSettingsScreen screen = activeScreens.get(activity);
        if (screen != null && screen.activity == activity) {
            screen.handleActivityResult(requestCode, resultCode, data);
        }
    }

    private void build() {
        activity.setTitle(I18n.tr("Настройки мода", "Mod settings", "Ajustes del mod"));
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        preferences = ModSettings.preferences(activity);

        LinearLayout outerList = new LinearLayout(activity);
        outerList.setOrientation(LinearLayout.VERTICAL);
        outerList.setPadding(0, dp(8), 0, dp(24));

        // Bilingual (RU + EN) search bar across all mod features
        LinearLayout searchRow = new LinearLayout(activity);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(12), dp(2), dp(6), dp(2));
        boolean darkSearch = (activity.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        searchRow.setBackground(ModUiStyle.roundedRect(
                darkSearch ? 0xFF1C1F26 : 0xFFFFFFFF,
                dp(12), dp(1), ModUiStyle.strokeColor(activity)));
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.setMargins(dp(12), dp(4), dp(12), dp(8));

        ImageView searchIcon = new ImageView(activity);
        searchIcon.setImageDrawable(ModUiIcons.drawable(
                activity, ModUiIcons.Icon.SEARCH, 18, ModUiStyle.secondaryTextColor(activity)));
        searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        siLp.setMarginEnd(dp(8));
        searchRow.addView(searchIcon, siLp);

        EditText searchInput = new EditText(activity);
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTextColor(themeColor(android.R.attr.textColorPrimary));
        searchInput.setHintTextColor(themeColor(android.R.attr.textColorSecondary));
        searchInput.setHint(I18n.tr(
                "Поиск по настройкам мода (RU / EN)…",
                "Search mod settings (EN / RU)…",
                "Buscar en ajustes del mod (ES / EN / RU)…"));
        searchInput.setPadding(dp(2), dp(8), dp(2), dp(8));
        if (Build.VERSION.SDK_INT >= 26) {
            searchInput.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView clearBtn = new TextView(activity);
        clearBtn.setText("×");
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        clearBtn.setTextColor(themeColor(android.R.attr.textColorSecondary));
        clearBtn.setVisibility(View.GONE);
        clearBtn.setOnClickListener(v -> searchInput.setText(""));
        searchRow.addView(clearBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));
        outerList.addView(searchRow, srLp);

        LinearLayout searchResultsContainer = new LinearLayout(activity);
        searchResultsContainer.setOrientation(LinearLayout.VERTICAL);
        searchResultsContainer.setVisibility(View.GONE);
        outerList.addView(searchResultsContainer);

        LinearLayout hubContentContainer = new LinearLayout(activity);
        hubContentContainer.setOrientation(LinearLayout.VERTICAL);
        outerList.addView(hubContentContainer);

        list = hubContentContainer;

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String q = s != null ? s.toString().trim() : "";
                clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                if (q.isEmpty()) {
                    searchResultsContainer.removeAllViews();
                    searchResultsContainer.setVisibility(View.GONE);
                    hubContentContainer.setVisibility(View.VISIBLE);
                    return;
                }
                hubContentContainer.setVisibility(View.GONE);
                searchResultsContainer.setVisibility(View.VISIBLE);
                searchResultsContainer.removeAllViews();
                java.util.List<ModSearchIndex.Entry> hits = ModSearchIndex.search(q);
                if (hits.isEmpty()) {
                    TextView empty = label(
                            I18n.tr("Ничего не найдено", "Nothing found", "No se encontró nada"),
                            14, android.R.attr.textColorSecondary);
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(dp(16), dp(24), dp(16), dp(24));
                    searchResultsContainer.addView(empty);
                    return;
                }
                for (ModSearchIndex.Entry entry : hits) {
                    Runnable openAction = resolveSearchAction(entry);
                    if (openAction == null) continue;
                    searchResultsContainer.addView(ModUiStyle.navCard(
                            activity,
                            searchSectionIcon(entry),
                            I18n.tr(entry.titleRu, entry.titleEn, entry.titleEs),
                            I18n.tr(entry.subtitleRu, entry.subtitleEn, entry.subtitleEs),
                            searchSectionBadge(entry.section), ModUiStyle.BADGE_NEUTRAL, null,
                            openAction));
                }
            }
        });

        // Collapsible Quick Start onboarding & one-tap presets slot
        quickStartSlot = new LinearLayout(activity);
        quickStartSlot.setOrientation(LinearLayout.VERTICAL);
        list.addView(quickStartSlot);
        renderQuickStartSlot();

        header(I18n.tr("Главное", "Main", "Principal"));

        if (canOpenActivity(GIGAAM_SETTINGS_ACTIVITY)) {
            TextView[] ref = new TextView[1];
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.MIC,
                    I18n.tr("Голосовой ввод GigaAM (ONNX / GGUF)", "GigaAM voice input (ONNX / GGUF)", "Dictado por voz GigaAM (ONNX / GGUF)"),
                    I18n.tr("Офлайн-диктовка, модели и режим работы.", "Offline dictation, models and engine mode.", "Dictado sin conexión, modelos y modo."),
                    "", ModUiStyle.BADGE_NEUTRAL, ref,
                    () -> activity.startActivity(activityIntent(GIGAAM_SETTINGS_ACTIVITY))));
            badgeGigaAm = ref[0];
        }

        {
            TextView[] ref = new TextView[1];
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.KEYBOARD,
                    I18n.tr("Ввод", "Typing", "Escritura"),
                    I18n.tr("Чувствительность Flow, заглавная I, ввод двумя пальцами и панель редактирования.",
                            "Flow sensitivity, capital I, two-thumb mode, and text editing panel.",
                            "Sensibilidad de Flow, I mayúscula, dos pulgares y panel de edición."),
                    "", ModUiStyle.BADGE_NEUTRAL, ref,
                    () -> activity.startActivity(typingIntent(activity))));
            badgeTyping = ref[0];
        }

        header(I18n.tr("Дизайн и раскладки", "Design & layouts", "Diseño y teclados"));

        {
            TextView[] ref = new TextView[1];
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.SPARKLES,
                    I18n.tr("Внешний вид", "Appearance", "Apariencia"),
                    I18n.tr("Эффекты клавиш: Liquid Glass, Keys Cafe, рябь, водяные знаки и радужный след.",
                            "Key effects: Liquid Glass, Keys Cafe, ripple, hint watermarks, and rainbow trail.",
                            "Efectos de teclas: Liquid Glass, Keys Cafe, onda, marcas de agua y rastro arcoíris."),
                    "", ModUiStyle.BADGE_NEUTRAL, ref,
                    () -> activity.startActivity(appearanceIntent(activity))));
            badgeAppearance = ref[0];
        }

        if (ThemeStudioRuntime.isPatchEnabled()) {
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.GRID,
                    I18n.tr("Галерея тем и раскладок", "Theme & layout catalog", "Catálogo de temas y teclados"),
                    I18n.tr("Поиск, сетка/список, живые превью, «Мои темы» и импорт My Keyboard.",
                            "Search, grid/list view, live previews, My themes, and My Keyboard import.",
                            "Búsqueda, vista cuadrícula/lista, vistas previas y My Keyboard."),
                    "NEW", ModUiStyle.BADGE_OK, null,
                    () -> activity.startActivity(ThemeCatalogScreen.intent(activity))));

            TextView[] ref = new TextView[1];
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.PALETTE,
                    I18n.tr("Студия тем (Theme Studio)", "Theme Studio", "Estudio de temas"),
                    I18n.tr("Шрифт, отступы, цвета, иконки клавиш и импорт/экспорт тем.",
                            "Font, spacing, colors, key icons, and theme import/export.",
                            "Fuente, espaciado, colores, iconos e importar/exportar temas."),
                    "", ModUiStyle.BADGE_NEUTRAL, ref,
                    () -> activity.startActivity(ThemeStudioScreen.intent(activity))));
            badgeThemeStudio = ref[0];
        }

        if (CustomLayoutsRuntime.isPatchEnabled() && LayoutStudioScreen.isPatchEnabled()) {
            TextView[] ref = new TextView[1];
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.LAYOUT,
                    I18n.tr("Редактор раскладок (Layout Studio)", "Layout Studio", "Layout Studio"),
                    I18n.tr("Визуальный редактор клавиш, рядов и импорт раскладок.",
                            "Visual key and row editor, plus layout import/export.",
                            "Editor visual de teclas, filas e importación de distribuciones."),
                    "", ModUiStyle.BADGE_NEUTRAL, ref,
                    () -> activity.startActivity(LayoutStudioScreen.intent(activity, null))));
            badgeLayoutStudio = ref[0];
        }

        header(I18n.tr("Инструменты", "Tools", "Herramientas"));

        if (canOpenActivity(TOOLBAR_SETTINGS_ACTIVITY)) {
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.SLIDERS,
                    I18n.tr("Панель инструментов", "Toolbar settings", "Barra de herramientas"),
                    I18n.tr("Элементы и порядок тулбара, высота, размер иконок и полоса подсказок.",
                            "Toolbar items and order, bar height, icon size, and candidate strip.",
                            "Elementos y orden de la barra, altura, tamaño de iconos y sugerencias."),
                    () -> activity.startActivity(activityIntent(TOOLBAR_SETTINGS_ACTIVITY))));
        }

        if (canOpenActivity(MAC_CLIPBOARD_ACTIVITY)) {
            list.addView(ModUiStyle.navCard(activity,
                    ModUiIcons.Icon.LAPTOP,
                    I18n.tr("Буфер обмена с Mac", "Mac clipboard sync", "Portapapeles con el Mac"),
                    I18n.tr("Синхронизация буфера обмена между телефоном и Mac.",
                            "Sync clipboard text between phone and Mac.",
                            "Sincroniza el portapapeles entre el teléfono y el Mac."),
                    () -> activity.startActivity(activityIntent(MAC_CLIPBOARD_ACTIVITY))));
        }

        list.addView(ModUiStyle.navCard(activity,
                ModUiIcons.Icon.ARCHIVE,
                I18n.tr("Бэкап и сброс", "Backup & reset", "Copia y restablecer"),
                I18n.tr("Сохранение и восстановление настроек, тем и раскладок в ZIP, полный сброс мода.",
                        "Export or restore settings, themes, and layouts as ZIP, or reset all mod settings.",
                        "Exporta o restaura ajustes, temas y distribuciones en ZIP, o restablece el mod."),
                "ZIP", ModUiStyle.BADGE_NEUTRAL, null,
                () -> activity.startActivity(backupIntent(activity))));

        addKeyboardTestWidget();

        if (CustomLayoutsRuntime.isPatchEnabled()) {
            header(I18n.tr("Пользовательские раскладки", "Custom layouts", "Distribuciones personalizadas"));
            TextView layoutHint = label(
                    I18n.tr("Импортируйте (.json / .zip) или экспортируйте (.json) раскладку SwiftKey для редактирования без пересборки APK.",
                            "Import (.json / .zip) or export (.json) a SwiftKey layout to edit and replace it without rebuilding the APK.",
                            "Importa (.json / .zip) o exporta (.json) una distribución de SwiftKey para editarla y sustituirla sin recompilar el APK."),
                    13, android.R.attr.textColorSecondary);
            layoutHint.setPadding(dp(16), dp(2), dp(16), dp(8));
            list.addView(layoutHint);

            Button importLayoutButton = new Button(activity);
            importLayoutButton.setText(I18n.tr("Импортировать раскладку (.json / .zip)", "Import layout (.json / .zip)", "Importar distribución (.json / .zip)"));
            ModUiStyle.styleSecondaryButton(importLayoutButton, activity, 12);
            importLayoutButton.setOnClickListener(v -> startLayoutImport());
            list.addView(importLayoutButton, ModUiStyle.fullWidthButtonParams(activity, 4, 6));

            Button exportLayoutButton = new Button(activity);
            exportLayoutButton.setText(I18n.tr("Экспортировать раскладку (.json)", "Export layout (.json)", "Exportar distribución (.json)"));
            ModUiStyle.styleSecondaryButton(exportLayoutButton, activity, 12);
            exportLayoutButton.setOnClickListener(v -> startLayoutExport());
            list.addView(exportLayoutButton, ModUiStyle.fullWidthButtonParams(activity, 4, 8));

            header(I18n.tr("Импортированные раскладки", "Imported layouts", "Distribuciones importadas"));

            importedLayoutsContainer = new LinearLayout(activity);
            importedLayoutsContainer.setOrientation(LinearLayout.VERTICAL);
            list.addView(importedLayoutsContainer);
            refreshImportedLayoutsList();
        }

        header(I18n.tr("Отладка", "Debugging", "Depuración"));
        toggle(I18n.tr("Журнал отладки", "Debug log", "Registro de depuración"), null,
                ModSettings.DEBUG_LOGGING, ModSettings.DEBUG_LOGGING_DEFAULT);

        Button exportLogsButton = new Button(activity);
        exportLogsButton.setText(I18n.tr("Посмотреть журнал", "View debug log", "Ver registro"));
        ModUiStyle.styleSecondaryButton(exportLogsButton, activity, 12, ModUiIcons.Icon.LOG);
        exportLogsButton.setOnClickListener(v -> showLogPreview());
        list.addView(exportLogsButton, ModUiStyle.fullWidthButtonParams(activity, 8, 12));

        header(I18n.tr("О моде и поддержка", "About & support", "Acerca de y apoyo"));

        list.addView(ModUiStyle.navCard(activity,
                ModUiIcons.Icon.INFO,
                I18n.tr("О SwiftKey Reborn", "About SwiftKey Reborn", "Acerca de SwiftKey Reborn"),
                I18n.tr("Автор, проверка обновлений, GitHub, Telegram и источник Morphe.",
                        "Author, updates, GitHub, Telegram and Morphe patches source.",
                        "Autor, actualizaciones, GitHub, Telegram y fuente Morphe."),
                "v" + ModBuildVersion.VALUE, ModUiStyle.BADGE_NEUTRAL, null,
                () -> activity.startActivity(aboutIntent(activity))));

        list.addView(createSupportCard());

        addVersionFooter();

        refreshMainBadges();
        outerList.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (hasFocus) {
                refreshMainBadges();
                renderQuickStartSlot();
                if (importedLayoutsContainer != null) refreshImportedLayoutsList();
            }
        });

        list = outerList;
        attachScrollRoot(I18n.tr("Настройки мода", "Mod settings", "Ajustes del mod"));
    }

    private ModUiIcons.Icon searchSectionIcon(ModSearchIndex.Entry entry) {
        if (entry == null) return ModUiIcons.Icon.INFO;
        switch (entry.section) {
            case ModSearchIndex.SECTION_GESTURE_ZONES:
                return ModUiIcons.Icon.GESTURE;
            case ModSearchIndex.SECTION_TYPING:
                return ModUiIcons.Icon.KEYBOARD;
            case ModSearchIndex.SECTION_APPEARANCE:
                return ModUiIcons.Icon.SPARKLES;
            case ModSearchIndex.SECTION_THEME_STUDIO:
                return ModUiIcons.Icon.PALETTE;
            case ModSearchIndex.SECTION_THEME_CATALOG:
                return ModUiIcons.Icon.GRID;
            case ModSearchIndex.SECTION_LAYOUT_STUDIO:
                return ModUiIcons.Icon.LAYOUT;
            case ModSearchIndex.SECTION_TOOLBAR:
                return ModUiIcons.Icon.SLIDERS;
            case ModSearchIndex.SECTION_GIGAAM:
                return ModUiIcons.Icon.MIC;
            case ModSearchIndex.SECTION_MAC_CLIPBOARD:
                return ModUiIcons.Icon.LAPTOP;
            case ModSearchIndex.SECTION_BACKUP:
                return ModUiIcons.Icon.ARCHIVE;
            default:
                return ModUiIcons.Icon.INFO;
        }
    }

    private String searchSectionBadge(String section) {
        switch (section) {
            case ModSearchIndex.SECTION_GESTURE_ZONES:
            case ModSearchIndex.SECTION_TYPING:
                return I18n.tr("Ввод", "Typing", "Escritura");
            case ModSearchIndex.SECTION_APPEARANCE:
                return I18n.tr("Вид", "Look", "Estilo");
            case ModSearchIndex.SECTION_THEME_STUDIO:
                return I18n.tr("Темы", "Studio", "Estudio");
            case ModSearchIndex.SECTION_THEME_CATALOG:
                return I18n.tr("Каталог", "Catalog", "Catálogo");
            case ModSearchIndex.SECTION_LAYOUT_STUDIO:
                return I18n.tr("Раскладки", "Layouts", "Teclados");
            case ModSearchIndex.SECTION_TOOLBAR:
                return I18n.tr("Панель", "Toolbar", "Barra");
            case ModSearchIndex.SECTION_GIGAAM:
                return "GigaAM";
            case ModSearchIndex.SECTION_BACKUP:
                return "ZIP";
            default:
                return "";
        }
    }

    private static boolean isSearchEntryAvailable(String id) {
        if (id == null) return true;
        switch (id) {
            case "keys_cafe":
                return KeysCafeEffects.isPatchEnabled();
            case "rainbow_trail":
                return RainbowTrailPatch.isPatchEnabled();
            case "watermark_hints":
                return KeyHintWatermark.isPatchEnabled();
            case "key_press_ripple":
                return KeyPressRipple.isPatchEnabled();
            case "capital_i":
                return CapitalIPatch.isPatchEnabled();
            case "two_thumb":
                return TwoThumbSwipe.isPatchEnabled();
            case "text_edit_panel":
                return TextEditOverlay.isPatchEnabled();
            default:
                return true;
        }
    }

    private Runnable resolveSearchAction(ModSearchIndex.Entry entry) {
        if (entry == null || !isSearchEntryAvailable(entry.id)) return null;
        switch (entry.section) {
            case ModSearchIndex.SECTION_GESTURE_ZONES:
                return () -> app.morphe.extension.swiftkey.mods.gestures.GestureZonesScreen.open(activity);
            case ModSearchIndex.SECTION_APPEARANCE:
                return () -> activity.startActivity(withHighlight(appearanceIntent(activity), entry.id));
            case ModSearchIndex.SECTION_TYPING:
                return () -> activity.startActivity(withHighlight(typingIntent(activity), entry.id));
            case ModSearchIndex.SECTION_THEME_STUDIO: {
                if (!ThemeStudioRuntime.isPatchEnabled()) return null;
                int tab = 0;
                if ("seamless_borders".equals(entry.id)) tab = 1;
                else if ("secondary_hints".equals(entry.id)) tab = 3;
                final int targetTab = tab;
                return () -> activity.startActivity(ThemeStudioScreen.intent(activity, targetTab));
            }
            case ModSearchIndex.SECTION_THEME_CATALOG:
                return ThemeStudioRuntime.isPatchEnabled()
                        ? () -> activity.startActivity(ThemeCatalogScreen.intent(activity)) : null;
            case ModSearchIndex.SECTION_LAYOUT_STUDIO:
                return (CustomLayoutsRuntime.isPatchEnabled() && LayoutStudioScreen.isPatchEnabled())
                        ? () -> activity.startActivity(LayoutStudioScreen.intent(activity, null)) : null;
            case ModSearchIndex.SECTION_GIGAAM:
                return canOpenActivity(GIGAAM_SETTINGS_ACTIVITY)
                        ? () -> activity.startActivity(activityIntent(GIGAAM_SETTINGS_ACTIVITY)) : null;
            case ModSearchIndex.SECTION_TOOLBAR:
                return canOpenActivity(TOOLBAR_SETTINGS_ACTIVITY)
                        ? () -> activity.startActivity(withHighlight(activityIntent(TOOLBAR_SETTINGS_ACTIVITY), entry.id)) : null;
            case ModSearchIndex.SECTION_MAC_CLIPBOARD:
                return canOpenActivity(MAC_CLIPBOARD_ACTIVITY)
                        ? () -> activity.startActivity(activityIntent(MAC_CLIPBOARD_ACTIVITY)) : null;
            case ModSearchIndex.SECTION_BACKUP:
                return () -> activity.startActivity(withHighlight(backupIntent(activity), entry.id));
            case ModSearchIndex.SECTION_ABOUT:
                return () -> activity.startActivity(withHighlight(aboutIntent(activity), entry.id));
            default:
                return null;
        }
    }

    private void renderQuickStartSlot() {
        if (quickStartSlot == null) return;
        quickStartSlot.removeAllViews();
        boolean hidden = preferences != null && preferences.getBoolean(ModSettings.QUICK_START_HIDDEN, false);
        if (hidden) {
            LinearLayout collapsed = new LinearLayout(activity);
            collapsed.setOrientation(LinearLayout.HORIZONTAL);
            collapsed.setGravity(Gravity.CENTER_VERTICAL);
            collapsed.setPadding(dp(16), dp(6), dp(16), dp(2));
            TextView showBtn = new TextView(activity);
            showBtn.setText(I18n.tr("▸ Показать «Быстрый старт» и готовые наборы",
                    "▸ Show Quick Start & presets",
                    "▸ Mostrar Inicio rápido y ajustes"));
            showBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            showBtn.setTextColor(ModUiStyle.accentColor(activity));
            showBtn.setPadding(dp(4), dp(4), dp(4), dp(4));
            showBtn.setOnClickListener(v -> {
                preferences.edit().putBoolean(ModSettings.QUICK_START_HIDDEN, false).apply();
                renderQuickStartSlot();
            });
            collapsed.addView(showBtn);
            quickStartSlot.addView(collapsed);
            return;
        }

        boolean dark = ModUiStyle.isDark(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF1D2430 : 0xFFEFF5FF,
                dp(14), dp(1), dark ? 0xFF2F3E57 : 0xFFC5D9F7));

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(activity);
        titleTv.setText(I18n.tr("Быстрый старт", "Quick start", "Inicio rápido"));
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(ModUiStyle.primaryTextColor(activity));
        topRow.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView hideBtn = new TextView(activity);
        hideBtn.setText(I18n.tr("Скрыть", "Hide", "Ocultar"));
        hideBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hideBtn.setTextColor(ModUiStyle.secondaryTextColor(activity));
        hideBtn.setPadding(dp(8), dp(4), dp(4), dp(4));
        hideBtn.setOnClickListener(v -> {
            preferences.edit().putBoolean(ModSettings.QUICK_START_HIDDEN, true).apply();
            renderQuickStartSlot();
        });
        topRow.addView(hideBtn);
        card.addView(topRow);

        // Voice model readiness line
        if (canOpenActivity(GIGAAM_SETTINGS_ACTIVITY)) {
            boolean voiceReady = GigaAmVoiceConfig.isSelectedModelReady(activity);
            boolean customVoice = GigaAmVoiceConfig.isCustomEngineSelected(activity);
            LinearLayout voiceRow = new LinearLayout(activity);
            voiceRow.setOrientation(LinearLayout.HORIZONTAL);
            voiceRow.setGravity(Gravity.CENTER_VERTICAL);
            voiceRow.setPadding(0, dp(8), 0, dp(6));

            TextView voiceTv = new TextView(activity);
            voiceTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            if (!customVoice) {
                voiceTv.setText(I18n.tr("• Голосовой ввод: системный", "Voice input: system", "Voz: del sistema"));
                voiceTv.setTextColor(ModUiStyle.secondaryTextColor(activity));
            } else if (voiceReady) {
                voiceTv.setText(I18n.tr("✓ Голос GigaAM готов к офлайн-диктовке",
                        "✓ GigaAM voice model is ready",
                        "✓ Modelo de voz GigaAM listo"));
                voiceTv.setTextColor(dark ? 0xFF6EE7B7 : 0xFF166534);
            } else {
                voiceTv.setText(I18n.tr("⚠ Голос GigaAM: скачайте модель для диктовки",
                        "⚠ GigaAM voice: download model first",
                        "⚠ Voz GigaAM: descarga el modelo"));
                voiceTv.setTextColor(dark ? 0xFFFDE68A : 0xFF92400E);
            }
            voiceRow.addView(voiceTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (customVoice && !voiceReady) {
                Button dlBtn = new Button(activity);
                dlBtn.setText(I18n.tr("Скачать", "Download", "Descargar"));
                ModUiStyle.stylePrimaryButton(dlBtn, activity, 8);
                dlBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                dlBtn.setMinHeight(0);
                dlBtn.setMinimumHeight(0);
                dlBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
                dlBtn.setOnClickListener(v -> activity.startActivity(activityIntent(GIGAAM_SETTINGS_ACTIVITY)));
                voiceRow.addView(dlBtn, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
            }
            card.addView(voiceRow);
        }

        TextView presetHint = new TextView(activity);
        presetHint.setText(I18n.tr("Готовые наборы в 1 тап:", "One-tap presets:", "Ajustes en 1 toque:"));
        presetHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        presetHint.setTextColor(ModUiStyle.secondaryTextColor(activity));
        presetHint.setPadding(0, dp(2), 0, dp(6));
        card.addView(presetHint);

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(quickPresetChip(
                I18n.tr("Tufi 4PDA", "Tufi 4PDA", "Tufi 4PDA"),
                () -> applyQuickPreset("tufi")), quickChipLp(dp(6)));
        row1.addView(quickPresetChip(
                I18n.tr("Liquid Glass", "Liquid Glass", "Liquid Glass"),
                () -> applyQuickPreset("glass")), quickChipLp(0));
        card.addView(row1);

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = dp(6);
        row2.addView(quickPresetChip(
                I18n.tr("Полный фарш", "Full FX", "Efectos Full"),
                () -> applyQuickPreset("full_fx")), quickChipLp(dp(6)));
        row2.addView(quickPresetChip(
                I18n.tr("Минимализм", "Minimal", "Minimal"),
                () -> applyQuickPreset("clean")), quickChipLp(0));
        card.addView(row2, r2Lp);

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMargins(dp(16), dp(4), dp(16), dp(6));
        quickStartSlot.addView(card, clp);
    }

    private Button quickPresetChip(String text, Runnable action) {
        Button b = new Button(activity);
        b.setText(text);
        b.setSingleLine(false);
        b.setMaxLines(2);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        ModUiStyle.styleSecondaryButton(b, activity, 10);
        b.setMinHeight(dp(38));
        b.setMinimumHeight(dp(38));
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout.LayoutParams quickChipLp(int endMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd(endMarginPx);
        return lp;
    }

    private void applyQuickPreset(String preset) {
        SharedPreferences.Editor ed = preferences.edit();
        if ("clean".equals(preset)) {
            ed.putBoolean(ModSettings.TEXT_EDIT_PANEL, true)
                    .putBoolean(ModSettings.KEY_RIPPLE, false)
                    .putBoolean(ModSettings.LIQUID_GLASS_ENABLED, false)
                    .putBoolean(ModSettings.KEYS_CAFE_ENABLED, false)
                    .putBoolean(ModSettings.RAINBOW_TRAIL, false)
                    .apply();
            if (ThemeStudioRuntime.isPatchEnabled()) {
                ThemeStudioRuntime.applyQuickStartPreset(activity, null, "stock", true);
            }
            Toast.makeText(activity, I18n.tr(
                    "Включён «Комфортный старт»: панель редактирования, автоконтраст и чистый ввод",
                    "Applied Clean start: text edit panel, auto-contrast and clean keys",
                    "Aplicado Inicio limpio"), Toast.LENGTH_LONG).show();
        } else if ("tufi".equals(preset)) {
            ed.putBoolean(ModSettings.TEXT_EDIT_PANEL, true)
                    .putBoolean(ModSettings.LIQUID_GLASS_ENABLED, false)
                    .putBoolean(ModSettings.KEYS_CAFE_ENABLED, false)
                    .apply();
            if (ThemeStudioRuntime.isPatchEnabled()) {
                ThemeStudioRuntime.applyQuickStartPreset(activity, "tufi_grey_fioled", "kirhe_tufi_arr", false, 100);
            }
            Toast.makeText(activity, I18n.tr(
                    "Применён набор «Tufi 4PDA»: тема Tufi Custom(4pda), раскладка Kirhe Tufi и шрифт 100%",
                    "Applied Tufi 4PDA: Tufi Custom theme, Kirhe Tufi layout & 100% font",
                    "Aplicado Tufi 4PDA"), Toast.LENGTH_LONG).show();
        } else if ("glass".equals(preset)) {
            ed.putBoolean(ModSettings.LIQUID_GLASS_ENABLED, true)
                    .putBoolean(ModSettings.KEY_RIPPLE, true)
                    .putBoolean(ModSettings.KEYS_CAFE_ENABLED, false)
                    .putBoolean(ModSettings.TEXT_EDIT_PANEL, true)
                    .apply();
            if (ThemeStudioRuntime.isPatchEnabled()) {
                ThemeStudioRuntime.applyQuickStartPreset(activity, null, "stock", true);
            }
            Toast.makeText(activity, I18n.tr(
                    "Включён набор «Liquid Glass»: стеклянные клавиши + рябь + автоконтраст",
                    "Applied Liquid Glass: glass keys + ripple + auto-contrast",
                    "Aplicado Liquid Glass"), Toast.LENGTH_LONG).show();
        } else if ("full_fx".equals(preset)) {
            ed.putBoolean(ModSettings.LIQUID_GLASS_ENABLED, true)
                    .putBoolean(ModSettings.KEYS_CAFE_ENABLED, true)
                    .putBoolean(ModSettings.RAINBOW_TRAIL, true)
                    .putBoolean(ModSettings.KEY_RIPPLE, true)
                    .putBoolean(ModSettings.TEXT_EDIT_PANEL, true)
                    .apply();
            if (ThemeStudioRuntime.isPatchEnabled()) {
                ThemeStudioRuntime.applyQuickStartPreset(activity, null, "stock", true);
            }
            Toast.makeText(activity, I18n.tr(
                    "Включён «Полный фарш»: Liquid Glass + Keys Cafe + радужный свайп + рябь",
                    "Applied Full FX: Liquid Glass + Keys Cafe + rainbow swipe + ripple",
                    "Aplicado Efectos Full"), Toast.LENGTH_LONG).show();
        }
        refreshMainBadges();
        renderQuickStartSlot();
    }

    private void setBadge(TextView tv, String text, int tone) {
        if (tv == null) return;
        if (text == null || text.isEmpty()) {
            tv.setVisibility(View.GONE);
            return;
        }
        tv.setText(text);
        ModUiStyle.styleBadge(tv, activity, tone);
        tv.setVisibility(View.VISIBLE);
    }

    private void refreshMainBadges() {
        if (badgeGigaAm != null) {
            String eng = GigaAmVoiceConfig.getEngine(activity);
            if (!GigaAmVoiceConfig.isCustomEngineSelected(activity)) {
                setBadge(badgeGigaAm, I18n.tr("Системный", "System", "Sistema"), ModUiStyle.BADGE_NEUTRAL);
            } else if (GigaAmVoiceConfig.isSelectedModelReady(activity)) {
                String tag;
                if (GigaAmVoiceConfig.ENGINE_GGUF.equals(eng)) tag = "GGUF";
                else if (GigaAmVoiceConfig.ENGINE_MULTILINGUAL.equals(eng)) {
                    String mv = GigaAmVoiceConfig.resolveActiveMultilingualVariant(activity);
                    tag = mv != null ? ("Multi v2 " + GigaAmVoiceConfig.getMultilingualVariantShortLabel(mv)) : "Multi v2";
                }
                else if (GigaAmVoiceConfig.ENGINE_TINYASR.equals(eng)) tag = "TinyASR";
                else if (GigaAmVoiceConfig.ENGINE_UKRAINIAN.equals(eng)) tag = "UA";
                else if (GigaAmVoiceConfig.isCloudEngine(eng)) tag = "Cloud";
                else tag = "ONNX";
                setBadge(badgeGigaAm, tag + " · " + I18n.tr("готова", "ready", "listo"), ModUiStyle.BADGE_OK);
            } else {
                setBadge(badgeGigaAm, I18n.tr("Не скачана", "Download", "Descargar"), ModUiStyle.BADGE_WARN);
            }
        }
        if (badgeTyping != null && preferences != null) {
            int count = 0;
            if (preferences.getBoolean(ModSettings.FLOW_HIGH_SENSITIVITY, false)) count++;
            if (preferences.getBoolean(ModSettings.CAPITALIZE_I, ModSettings.CAPITALIZE_I_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.TWO_THUMB_MODE, ModSettings.TWO_THUMB_MODE_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.TEXT_EDIT_PANEL, ModSettings.TEXT_EDIT_PANEL_DEFAULT)) count++;
            if (count > 0) {
                setBadge(badgeTyping, I18n.tr("Вкл: " + count, "On: " + count, "Act: " + count), ModUiStyle.BADGE_OK);
            } else {
                setBadge(badgeTyping, I18n.tr("Стандарт", "Default", "Normal"), ModUiStyle.BADGE_NEUTRAL);
            }
        }
        if (badgeAppearance != null && preferences != null) {
            int count = 0;
            if (preferences.getBoolean(ModSettings.LIQUID_GLASS_ENABLED, ModSettings.LIQUID_GLASS_ENABLED_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.KEYS_CAFE_ENABLED, ModSettings.KEYS_CAFE_ENABLED_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.KEY_RIPPLE, ModSettings.KEY_RIPPLE_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.WATERMARK_HINTS, ModSettings.WATERMARK_HINTS_DEFAULT)) count++;
            if (preferences.getBoolean(ModSettings.RAINBOW_TRAIL, ModSettings.RAINBOW_TRAIL_DEFAULT)) count++;
            if (ModSettings.hasTopBarScaling()) count++;
            if (count > 0) {
                setBadge(badgeAppearance, I18n.tr("Вкл: " + count, "On: " + count, "Act: " + count), ModUiStyle.BADGE_OK);
            } else {
                setBadge(badgeAppearance, I18n.tr("Выкл", "Off", "No"), ModUiStyle.BADGE_NEUTRAL);
            }
        }
        if (badgeThemeStudio != null && ThemeStudioRuntime.isPatchEnabled()) {
            app.morphe.extension.swiftkey.mods.theme.ThemeStudioEngine.ThemeConfig cfg =
                    ThemeStudioRuntime.loadConfig(activity);
            if (cfg != null && cfg.enabled) {
                String selId = ThemeStudioRuntime.getSelectedThemeId(activity);
                String shortName = I18n.tr("Правки вкл", "Edits on", "Activo");
                if (selId != null && selId.toLowerCase(Locale.ROOT).contains("tufi")) {
                    shortName = "Tufi";
                }
                setBadge(badgeThemeStudio, shortName, ModUiStyle.BADGE_OK);
            } else {
                setBadge(badgeThemeStudio, I18n.tr("Выкл", "Off", "No"), ModUiStyle.BADGE_NEUTRAL);
            }
        }
        if (badgeLayoutStudio != null && CustomLayoutsRuntime.isPatchEnabled()) {
            int overrides = CustomLayoutsRuntime.listOverrides(activity).size();
            if (overrides > 0) {
                setBadge(badgeLayoutStudio, I18n.tr("Правок: " + overrides, "Edited: " + overrides, "Edit: " + overrides), ModUiStyle.BADGE_OK);
            } else {
                setBadge(badgeLayoutStudio, I18n.tr("31 пресет", "31 presets", "31 diseños"), ModUiStyle.BADGE_NEUTRAL);
            }
        }
    }

    private void addVersionFooter() {
        String swiftKeyVersion = "";
        long swiftKeyBuild = -1L;
        try {
            android.content.pm.PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            if (info.versionName != null) {
                swiftKeyVersion = info.versionName;
            }
            swiftKeyBuild = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (Throwable ignored) {
        }

        StringBuilder footerText = new StringBuilder();
        footerText.append(I18n.tr("Версия мода: ", "Mod version: ", "Versión del mod: "))
                .append(ModBuildVersion.VALUE);
        if (!swiftKeyVersion.isEmpty() || swiftKeyBuild >= 0) {
            footerText.append("\nSwiftKey: ");
            if (!swiftKeyVersion.isEmpty()) {
                footerText.append(swiftKeyVersion);
            }
            if (swiftKeyBuild >= 0) {
                if (!swiftKeyVersion.isEmpty()) footerText.append(" (");
                footerText.append(swiftKeyBuild);
                if (!swiftKeyVersion.isEmpty()) footerText.append(')');
            }
        }

        TextView footer = label(footerText.toString(), 12, android.R.attr.textColorSecondary);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        footer.setPadding(dp(16), dp(14), dp(16), dp(8));
        footer.setAlpha(0.8f);
        list.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private LinearLayout createSupportCard() {
        boolean dark = ModUiStyle.isDark(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(16), dp(14));
        card.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF1A2029 : 0xFFF3F5F8,
                dp(22), dp(1), dark ? 0xFF2B3442 : 0xFFD9E1EC));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> showSupportDialog());

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(14), dp(8), dp(14), dp(6));
        card.setLayoutParams(cardLp);

        TextView heartBadge = new TextView(activity);
        heartBadge.setText("\u2665");
        heartBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heartBadge.setTextColor(dark ? 0xFFF8BBD0 : 0xFFD81B60);
        heartBadge.setGravity(Gravity.CENTER);
        heartBadge.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF471F31 : 0xFFFCE4EC, dp(22), 0, 0));
        LinearLayout.LayoutParams heartLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        heartLp.rightMargin = dp(14);
        card.addView(heartBadge, heartLp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(I18n.tr("Поддержать автора", "Support the author", "Apoyar al autor"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(dark ? 0xFFF2F5FA : 0xFF141820);
        textCol.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(I18n.tr("Угостить чашечкой кофе \u2615\u2764\uFE0F",
                "Buy me a coffee \u2615\u2764\uFE0F",
                "Inv\u00edtame a un caf\u00e9 \u2615\u2764\uFE0F"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setTextColor(dark ? 0xFF9AA7B8 : 0xFF5A6678);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        textCol.addView(sub, subLp);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private void showSupportDialog() {
        boolean dark = ModUiStyle.isDark(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF141922 : 0xFFFFFFFF,
                dp(22), dp(1), dark ? 0xFF2B3442 : 0xFFD9E1EC));

        TextView title = new TextView(activity);
        title.setText(I18n.tr("Поддержать автора \u2615", "Support the author \u2615", "Apoyar al autor \u2615"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(dark ? 0xFFF2F5FA : 0xFF141820);
        root.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(I18n.tr("Угостить чашечкой кофе", "Buy me a coffee", "Inv\u00edtame a un caf\u00e9"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sub.setTextColor(dark ? 0xFF9AA7B8 : 0xFF5A6678);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        subLp.bottomMargin = dp(16);
        root.addView(sub, subLp);

        LinearLayout boostyBtn = new LinearLayout(activity);
        boostyBtn.setOrientation(LinearLayout.HORIZONTAL);
        boostyBtn.setGravity(Gravity.CENTER_VERTICAL);
        boostyBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        boostyBtn.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF28180F : 0xFFFFF3E8,
                dp(16), dp(1), 0xFFE87B24));
        boostyBtn.setClickable(true);
        boostyBtn.setFocusable(true);

        LinearLayout btnText = new LinearLayout(activity);
        btnText.setOrientation(LinearLayout.VERTICAL);

        TextView bTitle = new TextView(activity);
        bTitle.setText("Boosty (Visa / Mastercard)");
        bTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        bTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        bTitle.setTextColor(0xFFF58B33);
        btnText.addView(bTitle);

        TextView bSub = new TextView(activity);
        bSub.setText(I18n.tr("Visa / Mastercard / СБП \u00b7 Разовый донат",
                "Visa / Mastercard \u00b7 One-time donation",
                "Visa / Mastercard \u00b7 Donaci\u00f3n puntual"));
        bSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        bSub.setTextColor(dark ? 0xFFD4C5B9 : 0xFF6B5A4E);
        LinearLayout.LayoutParams bSubLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bSubLp.topMargin = dp(3);
        btnText.addView(bSub, bSubLp);

        boostyBtn.addView(btnText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(activity);
        arrow.setText("\u2192");
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        arrow.setTextColor(0xFFF58B33);
        boostyBtn.addView(arrow);

        root.addView(boostyBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout pdaBtn = new LinearLayout(activity);
        pdaBtn.setOrientation(LinearLayout.HORIZONTAL);
        pdaBtn.setGravity(Gravity.CENTER_VERTICAL);
        pdaBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        pdaBtn.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF122134 : 0xFFEBF4FF,
                dp(16), dp(1), 0xFF3B82F6));
        pdaBtn.setClickable(true);
        pdaBtn.setFocusable(true);

        LinearLayout pdaText = new LinearLayout(activity);
        pdaText.setOrientation(LinearLayout.VERTICAL);

        TextView pTitle = new TextView(activity);
        pTitle.setText(I18n.tr("4PDA (+ в репутацию)", "4PDA (+ reputation)", "4PDA (+ reputaci\u00f3n)"));
        pTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        pTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pTitle.setTextColor(dark ? 0xFF60A5FA : 0xFF1D4ED8);
        pdaText.addView(pTitle);

        TextView pSub = new TextView(activity);
        pSub.setText(I18n.tr("Отблагодарить плюсом в репутацию на 4PDA",
                "Thank with a +1 reputation on 4PDA",
                "Agradecer con +1 de reputaci\u00f3n en 4PDA"));
        pSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pSub.setTextColor(dark ? 0xFFBFD4EE : 0xFF475569);
        LinearLayout.LayoutParams pSubLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pSubLp.topMargin = dp(3);
        pdaText.addView(pSub, pSubLp);

        pdaBtn.addView(pdaText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView pArrow = new TextView(activity);
        pArrow.setText("\u2192");
        pArrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        pArrow.setTextColor(dark ? 0xFF60A5FA : 0xFF1D4ED8);
        pdaBtn.addView(pArrow);

        LinearLayout.LayoutParams pdaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pdaLp.topMargin = dp(10);
        root.addView(pdaBtn, pdaLp);

        TextView cryptoHeader = new TextView(activity);
        cryptoHeader.setText(I18n.tr(
                "USDT (нажми на сеть, чтобы скопировать адрес)",
                "USDT (tap network to copy address)",
                "USDT (toca la red para copiar la direcci\u00f3n)"));
        cryptoHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        cryptoHeader.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        cryptoHeader.setTextColor(dark ? 0xFF9AA7B8 : 0xFF5A6678);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.topMargin = dp(14);
        chLp.bottomMargin = dp(6);
        root.addView(cryptoHeader, chLp);

        String[][] wallets = new String[][] {
                {"USDT \u00b7 TON", WALLET_USDT_TON},
                {"USDT \u00b7 Tron (TRC20)", WALLET_USDT_TRC20},
                {"USDT \u00b7 ERC20 / BEP20 (BNB)", WALLET_USDT_EVM},
                {"USDT \u00b7 Solana (SOL)", WALLET_USDT_SOL}
        };
        for (int i = 0; i < wallets.length; i++) {
            final String netName = wallets[i][0];
            final String addr = wallets[i][1];
            LinearLayout wRow = new LinearLayout(activity);
            wRow.setOrientation(LinearLayout.HORIZONTAL);
            wRow.setGravity(Gravity.CENTER_VERTICAL);
            wRow.setPadding(dp(14), dp(10), dp(14), dp(10));
            wRow.setBackground(ModUiStyle.roundedRect(
                    dark ? 0xFF0F2420 : 0xFFECFDF5,
                    dp(14), dp(1), 0xFF26A17B));
            wRow.setClickable(true);
            wRow.setFocusable(true);

            LinearLayout wText = new LinearLayout(activity);
            wText.setOrientation(LinearLayout.VERTICAL);

            TextView wTitle = new TextView(activity);
            wTitle.setText(netName);
            wTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            wTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            wTitle.setTextColor(dark ? 0xFF4ADEB0 : 0xFF0F766E);
            wText.addView(wTitle);

            TextView wAddr = new TextView(activity);
            wAddr.setText(addr);
            wAddr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            wAddr.setTypeface(android.graphics.Typeface.MONOSPACE);
            wAddr.setSingleLine(true);
            wAddr.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            wAddr.setTextColor(dark ? 0xFFC5DDD6 : 0xFF334155);
            LinearLayout.LayoutParams waLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            waLp.topMargin = dp(2);
            wText.addView(wAddr, waLp);

            wRow.addView(wText, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView copyIcon = new TextView(activity);
            copyIcon.setText(I18n.tr("Копия", "Copy", "Copiar"));
            copyIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            copyIcon.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            copyIcon.setTextColor(dark ? 0xFF4ADEB0 : 0xFF0F766E);
            copyIcon.setPadding(dp(10), 0, 0, 0);
            wRow.addView(copyIcon);

            wRow.setOnClickListener(v -> {
                android.content.ClipboardManager cm =
                        (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(android.content.ClipData.newPlainText(netName, addr));
                    Toast.makeText(activity, I18n.tr(
                            "Скопировано: " + netName,
                            "Copied: " + netName,
                            "Copiado: " + netName), Toast.LENGTH_SHORT).show();
                }
            });

            LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) wLp.topMargin = dp(7);
            root.addView(wRow, wLp);
        }

        ScrollView dlgScroll = new ScrollView(activity);
        dlgScroll.addView(root);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dlgScroll)
                .create();
        boostyBtn.setOnClickListener(v -> {
            dialog.dismiss();
            openUrl(URL_BOOSTY);
        });
        pdaBtn.setOnClickListener(v -> {
            dialog.dismiss();
            openUrl(URL_4PDA_PROFILE);
        });
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }
    }

    private void buildAbout() {
        String screenTitle = I18n.tr("О SwiftKey Reborn", "About SwiftKey Reborn", "Acerca de SwiftKey Reborn");
        activity.setTitle(screenTitle);
        boolean dark = ModUiStyle.isDark(activity);

        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(20), 0, dp(28));

        String pkgName = activity.getPackageName();
        boolean isBeta = pkgName != null && pkgName.endsWith(".beta");
        String swiftKeyVersion = "";
        try {
            android.content.pm.PackageInfo info = activity.getPackageManager().getPackageInfo(pkgName, 0);
            if (info.versionName != null) swiftKeyVersion = info.versionName;
        } catch (Throwable ignored) {
        }

        TextView brand = new TextView(activity);
        brand.setText(isBeta ? "SwiftKey Reborn Beta" : "SwiftKey Reborn");
        brand.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        brand.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        brand.setTextColor(dark ? 0xFF8AB4F8 : 0xFF1A64D6);
        brand.setGravity(Gravity.CENTER_HORIZONTAL);
        list.addView(brand, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView ver = new TextView(activity);
        ver.setText(I18n.tr("Версия v", "Version v", "Versi\u00f3n v") + ModBuildVersion.VALUE);
        ver.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ver.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        ver.setTextColor(dark ? 0xFFE8EEF8 : 0xFF1C2330);
        ver.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams verLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        verLp.topMargin = dp(6);
        list.addView(ver, verLp);

        TextView updateStatus = new TextView(activity);
        updateStatus.setText(I18n.tr("Проверка обновлений\u2026", "Checking for updates\u2026", "Comprobando actualizaciones\u2026"));
        updateStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        updateStatus.setTextColor(dark ? 0xFF8AB4F8 : 0xFF1A64D6);
        updateStatus.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams updLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        updLp.topMargin = dp(6);
        updLp.bottomMargin = dp(18);
        list.addView(updateStatus, updLp);

        LinearLayout infoCard = new LinearLayout(activity);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        infoCard.setBackground(ModUiStyle.roundedRect(
                dark ? 0xFF141922 : 0xFFF3F5F8,
                dp(18), dp(1), dark ? 0xFF2B3442 : 0xFFD9E1EC));
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        icLp.setMargins(dp(16), 0, dp(16), dp(14));
        infoCard.addView(aboutInfoRow(
                I18n.tr("База SwiftKey", "SwiftKey base", "Base de SwiftKey"),
                swiftKeyVersion.isEmpty() ? "\u2014" : swiftKeyVersion, dark));

        View divider = new View(activity);
        divider.setBackgroundColor(dark ? 0xFF263040 : 0xFFD9E1EC);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divLp.topMargin = dp(10);
        divLp.bottomMargin = dp(10);
        infoCard.addView(divider, divLp);

        infoCard.addView(aboutInfoRow(
                I18n.tr("Пакет", "Package", "Paquete"),
                pkgName != null ? pkgName : "\u2014", dark));
        list.addView(infoCard, icLp);

        TextView credits = new TextView(activity);
        credits.setText(I18n.tr("ElectroUndead \u2022 На базе M1zir, gusruben, Tanh, 4PDA",
                "ElectroUndead \u2022 Based on M1zir, gusruben, Tanh, 4PDA",
                "ElectroUndead \u2022 Basado en M1zir, gusruben, Tanh, 4PDA"));
        credits.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        credits.setTextColor(dark ? 0xFF8C98A8 : 0xFF5A6678);
        credits.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.setMargins(dp(16), 0, dp(16), dp(24));
        list.addView(credits, crLp);

        final String[] latestUrlHolder = new String[] { URL_GITHUB_REPO + "/releases" };
        Runnable checkUpdatesTask = () -> checkLatestReleaseAsync(isBeta, updateStatus, latestUrlHolder);

        list.addView(aboutPillButton(
                I18n.tr("Проверить обновления", "Check for updates", "Buscar actualizaciones"),
                dark ? 0xFF223656 : 0xFFDCE8FA,
                dark ? 0xFF355485 : 0xFF93B8F2,
                dark ? 0xFF8AB4F8 : 0xFF1557B8,
                checkUpdatesTask));

        list.addView(aboutPillButton(
                "GitHub (ElectroUndead/SwiftKey Reborn)",
                dark ? 0xFF1D1631 : 0xFFF3EEFF,
                dark ? 0xFF7E57C2 : 0xFF9575CD,
                dark ? 0xFFCEB3FA : 0xFF5E35B1,
                () -> openUrl(URL_GITHUB_REPO)));

        list.addView(aboutPillButton(
                "Telegram (@swiftkey_reborn)",
                dark ? 0xFF102433 : 0xFFE6F4FB,
                dark ? 0xFF39A2DB : 0xFF29B6F6,
                dark ? 0xFF7DD3FC : 0xFF0277BD,
                () -> openUrl(URL_TELEGRAM)));

        String morpheUrl = isBeta ? URL_MORPHE_BETA : URL_MORPHE_MAIN;
        list.addView(aboutPillButton(
                I18n.tr("Источник патчей для Morphe", "Morphe patches source", "Fuente de parches Morphe"),
                dark ? 0xFF0E2620 : 0xFFE5F6F1,
                dark ? 0xFF26A69A : 0xFF4DB6AC,
                dark ? 0xFF6EE7B7 : 0xFF00796B,
                () -> copyToClipboard(morpheUrl,
                        I18n.tr("Ссылка источника Morphe скопирована",
                                "Morphe source URL copied",
                                "URL de fuente Morphe copiada"))));

        View spacer = new View(activity);
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10)));
        list.addView(createSupportCard());

        updateStatus.setOnClickListener(v -> openUrl(latestUrlHolder[0]));
        checkUpdatesTask.run();

        attachScrollRoot(screenTitle);
    }

    private LinearLayout aboutInfoRow(String key, String value, boolean dark) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView k = new TextView(activity);
        k.setText(key);
        k.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        k.setTextColor(dark ? 0xFF9AA7B8 : 0xFF5A6678);
        row.addView(k, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView v = new TextView(activity);
        v.setText(value);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        v.setTextColor(dark ? 0xFFEAF0F8 : 0xFF141820);
        v.setGravity(Gravity.END);
        v.setSingleLine(true);
        v.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        vLp.leftMargin = dp(12);
        row.addView(v, vLp);
        return row;
    }

    private TextView aboutPillButton(String text, int fillColor, int strokeColor, int textColor, Runnable onClick) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(false);
        btn.setMaxLines(2);
        btn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        btn.setPadding(dp(18), dp(14), dp(18), dp(14));
        btn.setBackground(ModUiStyle.roundedRect(fillColor, dp(26), dp(1), strokeColor));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(16), dp(6), dp(16), dp(6));
        btn.setLayoutParams(lp);
        return btn;
    }

    private void checkLatestReleaseAsync(boolean isBeta, TextView statusView, String[] latestUrlHolder) {
        statusView.setText(I18n.tr("Проверка обновлений\u2026", "Checking for updates\u2026", "Comprobando actualizaciones\u2026"));
        new Thread(() -> {
            String foundTag = null;
            String foundUrl = null;
            try {
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                        new java.net.URL(URL_GITHUB_RELEASES_API).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "SwiftKeyReborn/" + ModBuildVersion.VALUE);
                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    org.json.JSONArray arr = new org.json.JSONArray(sb.toString());
                    for (int i = 0; i < arr.length(); i++) {
                        org.json.JSONObject rel = arr.getJSONObject(i);
                        boolean pre = rel.optBoolean("prerelease", false);
                        if (isBeta == pre) {
                            foundTag = rel.optString("tag_name", "");
                            foundUrl = rel.optString("html_url", "");
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            final String tag = foundTag;
            final String url = foundUrl;
            activity.runOnUiThread(() -> {
                if (tag == null || tag.isEmpty()) {
                    statusView.setText(I18n.tr("Не удалось проверить обновления",
                            "Could not check for updates",
                            "No se pudo comprobar actualizaciones"));
                    return;
                }
                if (url != null && !url.isEmpty()) latestUrlHolder[0] = url;
                String normTag = tag.startsWith("v") ? tag.substring(1) : tag;
                String cur = ModBuildVersion.VALUE;
                if (!isRemoteNewer(normTag, cur)) {
                    statusView.setText(I18n.tr("Установлена актуальная версия",
                            "Up to date",
                            "Est\u00e1s al d\u00eda"));
                } else {
                    statusView.setText(I18n.tr("Доступно обновление: ", "Update available: ", "Actualizaci\u00f3n disponible: ") + tag);
                }
            });
        }).start();
    }

    private static boolean isRemoteNewer(String remote, String current) {
        if (remote == null || current == null) return false;
        int[] r = parseVersionParts(remote);
        int[] c = parseVersionParts(current);
        int len = Math.max(r.length, c.length);
        for (int i = 0; i < len; i++) {
            int rv = i < r.length ? r[i] : 0;
            int cv = i < c.length ? c[i] : 0;
            if (rv != cv) return rv > cv;
        }
        return false;
    }

    private static int[] parseVersionParts(String ver) {
        String[] tokens = ver.split("[^0-9]+");
        java.util.ArrayList<Integer> nums = new java.util.ArrayList<>();
        for (String t : tokens) {
            if (!t.isEmpty()) {
                try {
                    nums.add(Integer.parseInt(t));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        int[] out = new int[nums.size()];
        for (int i = 0; i < nums.size(); i++) out[i] = nums.get(i);
        return out;
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable e) {
            Toast.makeText(activity, url, Toast.LENGTH_LONG).show();
        }
    }

    private void copyToClipboard(String text, String toastMsg) {
        try {
            android.content.ClipboardManager cm =
                    (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(android.content.ClipData.newPlainText("Morphe source", text));
            }
            Toast.makeText(activity, toastMsg, Toast.LENGTH_SHORT).show();
        } catch (Throwable e) {
            Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
        }
    }

    private void buildTyping() {
        String title = I18n.tr("Ввод", "Typing", "Escritura");
        activity.setTitle(title);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        preferences = ModSettings.preferences(activity);
        pendingHighlightTarget = activity.getIntent() != null
                ? activity.getIntent().getStringExtra(EXTRA_HIGHLIGHT_TARGET) : null;
        anchorViews.clear();

        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(24));

        addKeyboardTestWidget();

        header(title);
        int flowIdx = list.getChildCount();
        addFlowSensitivitySetting();
        registerAnchor("flow_sensitivity", flowIdx);
        if (CapitalIPatch.isPatchEnabled()) {
            int capIdx = list.getChildCount();
            toggle(I18n.tr("Автоматическая заглавная I", "Automatic capital I", "I mayúscula automática"), null,
                    ModSettings.CAPITALIZE_I, ModSettings.CAPITALIZE_I_DEFAULT);
            registerAnchor("capital_i", capIdx);
        }
        if (TwoThumbSwipe.isPatchEnabled()) {
            int twoIdx = list.getChildCount();
            toggle(I18n.tr("Режим ввода двумя пальцами", "Two-thumb typing mode", "Modo de escritura con dos pulgares"), null,
                    ModSettings.TWO_THUMB_MODE, ModSettings.TWO_THUMB_MODE_DEFAULT);
            registerAnchor("two_thumb", twoIdx);
        }
        if (TextEditOverlay.isPatchEnabled()) {
            int teIdx = list.getChildCount();
            toggle(I18n.tr("Панель редактирования текста", "Text editing panel", "Panel de edición de texto"),
                    I18n.tr("Свайп вниз по пробелу открывает панель курсора, выделения и буфера обмена.",
                            "Swipe down on the spacebar to open the cursor, selection, and clipboard panel.",
                            "Desliza hacia abajo en la barra espaciadora para abrir el panel de cursor, selección y portapapeles."),
                    ModSettings.TEXT_EDIT_PANEL, ModSettings.TEXT_EDIT_PANEL_DEFAULT);
            registerAnchor("text_edit_panel", teIdx);
        }

        int spaceIdx = list.getChildCount();
        header(I18n.tr("Свайп по пробелу", "Spacebar swipe", "Deslizar en la barra espaciadora"));
        registerAnchor("spacebar_swipe", spaceIdx);
        list.addView(slider(
                I18n.tr("Порог горизонтального свайпа", "Horizontal swipe threshold", "Umbral de deslizamiento horizontal"),
                ModSettings.SPACE_SWIPE_THRESHOLD, 10, 60, 5,
                ModSettings.SPACE_SWIPE_THRESHOLD_DEFAULT, "%d%%", 1f));
        toggle(I18n.tr("Ограничить угол свайпа по пробелу до ±45°",
                        "Lock spacebar swipe angle to ±45°",
                        "Limitar ángulo de deslizamiento a ±45°"),
                I18n.tr("Игнорирует диагональные свайпы вверх, чтобы случайно не переключать язык.",
                        "Suppresses diagonal upward swipes to avoid accidental language switches.",
                        "Ignora deslizamientos diagonales hacia arriba para evitar cambios accidentales de idioma."),
                ModSettings.SPACE_SWIPE_ANGLE_LOCK, ModSettings.SPACE_SWIPE_ANGLE_LOCK_DEFAULT);

        int gzIdx = list.getChildCount();
        header(I18n.tr("Зоны жестов", "Gesture zones", "Zonas de gestos"));
        registerAnchor("gesture_zones", gzIdx);
        Button gestureZonesBtn = new Button(activity);
        gestureZonesBtn.setText(I18n.tr("Настроить зоны жестов", "Configure gesture zones", "Configurar zonas de gestos"));
        ModUiStyle.styleSecondaryButton(gestureZonesBtn, activity, 12, ModUiIcons.Icon.GESTURE);
        gestureZonesBtn.setOnClickListener(v ->
                app.morphe.extension.swiftkey.mods.gestures.GestureZonesScreen.open(activity));
        LinearLayout.LayoutParams gzLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gzLp.topMargin = dp(8);
        list.addView(gestureZonesBtn, gzLp);

        attachScrollRoot(title);
    }

    private void buildBackup() {
        String title = I18n.tr("Бэкап и сброс", "Backup & reset", "Copia y restablecer");
        activity.setTitle(title);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        preferences = ModSettings.preferences(activity);
        pendingHighlightTarget = activity.getIntent() != null
                ? activity.getIntent().getStringExtra(EXTRA_HIGHLIGHT_TARGET) : null;
        anchorViews.clear();

        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(24));

        int backupIdx = list.getChildCount();
        header(I18n.tr("Бэкап мода", "Mod backup", "Copia del mod"));
        registerAnchor("backup_reset", backupIdx);
        TextView backupHint = label(
                I18n.tr("Выберите, что сохранить в ZIP: темы, раскладки, буфер обмена или другие настройки мода.",
                        "Choose what to save in the ZIP: themes, layouts, clipboard, or other mod settings.",
                        "Elige qué guardar en el ZIP: temas, distribuciones, portapapeles u otros ajustes del mod."),
                13, android.R.attr.textColorSecondary);
        backupHint.setPadding(dp(16), dp(2), dp(16), dp(8));
        list.addView(backupHint);

        Button exportBackupButton = new Button(activity);
        exportBackupButton.setText(I18n.tr("Сохранить бэкап (.zip)", "Export backup (.zip)", "Exportar copia (.zip)"));
        ModUiStyle.stylePrimaryButton(exportBackupButton, activity, 12, ModUiIcons.Icon.EXPORT);
        exportBackupButton.setOnClickListener(v -> startBackupExport());
        list.addView(exportBackupButton, ModUiStyle.fullWidthButtonParams(activity, 4, 6));

        Button importBackupButton = new Button(activity);
        importBackupButton.setText(I18n.tr("Восстановить из бэкапа (.zip)", "Restore backup (.zip)", "Restaurar copia (.zip)"));
        ModUiStyle.styleSecondaryButton(importBackupButton, activity, 12, ModUiIcons.Icon.IMPORT);
        importBackupButton.setOnClickListener(v -> startBackupImport());
        list.addView(importBackupButton, ModUiStyle.fullWidthButtonParams(activity, 4, 6));

        header(I18n.tr("Сброс", "Reset", "Restablecer"));
        Button resetAllModsButton = new Button(activity);
        resetAllModsButton.setText(I18n.tr("Сбросить все настройки мода", "Reset all mod settings", "Restablecer todo el mod"));
        ModUiStyle.styleDangerButton(resetAllModsButton, activity, 12, ModUiIcons.Icon.RESET);
        resetAllModsButton.setOnClickListener(v -> confirmResetAllModSettings());
        list.addView(resetAllModsButton, ModUiStyle.fullWidthButtonParams(activity, 4, 8));

        attachScrollRoot(title);
    }

    private void confirmResetAllModSettings() {
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Сбросить все настройки мода?", "Reset all mod settings?", "¿Restablecer todo el mod?"))
                .setMessage(I18n.tr(
                        "Будут сброшены правки Студии тем и PNG-иконки, эффекты внешнего вида, пользовательские раскладки и панель инструментов.",
                        "This resets Theme Studio tweaks and PNG icons, appearance effects, custom layouts, and toolbar settings.",
                        "Se restablecerán los ajustes de Theme Studio e iconos PNG, efectos, distribuciones y barra."))
                .setPositiveButton(I18n.tr("Сбросить всё", "Reset all", "Restablecer todo"), (d, which) -> {
                    preferences.edit().clear().apply();
                    if (ThemeStudioRuntime.isPatchEnabled()) {
                        ThemeStudioRuntime.resetAllThemes(activity, true);
                    }
                    if (CustomLayoutsRuntime.isPatchEnabled()) {
                        for (String entry : CustomLayoutsRuntime.listOverrides(activity)) {
                            CustomLayoutsRuntime.deleteOverride(activity, entry);
                        }
                    }
                    try {
                        app.morphe.extension.swiftkey.ToolbarHooks.resetToStock(activity);
                    } catch (Throwable ignored) {
                    }
                    Toast.makeText(activity,
                            I18n.tr("Все настройки мода сброшены к заводским", "All mod settings reset to defaults", "Todos los ajustes restablecidos"),
                            Toast.LENGTH_LONG).show();
                    list.removeAllViews();
                    if (isBackupScreen(activity)) {
                        buildBackup();
                    } else {
                        build();
                    }
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void buildAppearance() {
        String title = I18n.tr("Внешний вид", "Appearance", "Apariencia");
        activity.setTitle(title);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        preferences = ModSettings.preferences(activity);
        pendingHighlightTarget = activity.getIntent() != null
                ? activity.getIntent().getStringExtra(EXTRA_HIGHLIGHT_TARGET) : null;

        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(24));

        populateAppearanceList();
        list.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (hasFocus && isAppearanceScreen(activity)) {
                boolean stockNow = ModSettings.stockTopTextEnabled();
                boolean customNow = ThemeStudioRuntime.isPatchEnabled() && ThemeStudioRuntime.hasActiveCustomStyle();
                if (stockNow != lastAppearanceStockHints || customNow != lastAppearanceCustomStyle) {
                    rebuildAppearanceContent();
                }
            }
        });
        attachScrollRoot(title);
    }

    private void populateAppearanceList() {
        anchorViews.clear();
        lastAppearanceStockHints = ModSettings.stockTopTextEnabled();
        lastAppearanceCustomStyle = ThemeStudioRuntime.isPatchEnabled() && ThemeStudioRuntime.hasActiveCustomStyle();
        addKeyboardTestWidget();

        java.util.List<String> appearanceWarnings = SwiftKeyConflictDetector.forAppearance(activity);
        if (!appearanceWarnings.isEmpty()) {
            LinearLayout banner = ModUiStyle.warningBanner(activity, appearanceWarnings);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMargins(dp(16), dp(8), dp(16), dp(4));
            list.addView(banner, blp);
        }

        header(I18n.tr("Эффекты клавиш", "Key effects", "Efectos de teclas"));
        int glassIdx = list.getChildCount();
        addLiquidGlassSettings();
        registerAnchor("liquid_glass", glassIdx);
        int cafeIdx = list.getChildCount();
        addKeysCafeSettings();
        registerAnchor("keys_cafe", cafeIdx);

        boolean hasRainbowTrail = RainbowTrailPatch.isPatchEnabled();
        boolean hasKeyRipple = KeyPressRipple.isPatchEnabled();
        boolean hasWatermarks = KeyHintWatermark.isPatchEnabled();
        if (hasRainbowTrail || hasKeyRipple || hasWatermarks) {
            header(I18n.tr("Визуальные эффекты", "Visual effects", "Efectos visuales"));
            if (hasRainbowTrail) {
                int rtIdx = list.getChildCount();
                toggle(I18n.tr("Радужный след свайпа", "Rainbow swipe trail", "Rastro arcoíris al deslizar"),
                        I18n.tr("След свайпа переливается цветами радуги. Требует включённый Flow в SwiftKey и выключенный режим двух пальцев.",
                                "Swipe trail cycles through rainbow colours. Requires native SwiftKey Flow enabled and Two-Thumb Mode disabled.",
                                "El rastro al deslizar cambia de color. Requiere Flow de SwiftKey activado y el modo de dos pulgares desactivado."),
                        ModSettings.RAINBOW_TRAIL, ModSettings.RAINBOW_TRAIL_DEFAULT);
                registerAnchor("rainbow_trail", rtIdx);
            }
            if (hasKeyRipple) {
                int krIdx = list.getChildCount();
                View rippleOpacity = slider(
                        I18n.tr("Прозрачность ряби под клавишами", "Key ripple opacity", "Opacidad de la onda de las teclas"),
                        I18n.tr("Применяется, когда Liquid Glass выключен.",
                                "Applies when Liquid Glass is OFF.",
                                "Se aplica cuando Liquid Glass está desactivado."),
                        ModSettings.RIPPLE_OVER_KEYS_OPACITY,
                        0, 100, 5, ModSettings.RIPPLE_OVER_KEYS_OPACITY_DEFAULT, "%d%%", 1f);
                toggleCollapsible(
                        I18n.tr("Рябь при нажатии клавиш", "Ripple on key press", "Onda al pulsar las teclas"),
                        I18n.tr("При активном Keys Cafe или Liquid Glass автоматически ограничивается до 4 колец для плавных 60 FPS.",
                                "Automatically capped to 4 rings with Keys Cafe or Liquid Glass for smooth 60 FPS.",
                                "Se limita automáticamente a 4 ondas con Keys Cafe o Liquid Glass para mantener 60 FPS."),
                        ModSettings.KEY_RIPPLE, ModSettings.KEY_RIPPLE_DEFAULT, rippleOpacity);
                registerAnchor("key_press_ripple", krIdx);
                list.addView(rippleOpacity);
            }
            if (hasWatermarks) {
                int wmIdx = list.getChildCount();
                boolean stockHintsOn = ModSettings.stockTopTextEnabled();
                View hintOpacity = slider(I18n.tr("Прозрачность подсказок", "Hint opacity", "Opacidad de las marcas"), ModSettings.WATERMARK_OPACITY,
                        1, 40, 1, ModSettings.WATERMARK_OPACITY_DEFAULT, "%d%%", 1f);
                View hintSize = slider(I18n.tr("Размер подсказок", "Hint size", "Tamaño de las marcas"), ModSettings.WATERMARK_SIZE,
                        100, 800, 10, ModSettings.WATERMARK_SIZE_DEFAULT, "%.1f×", 100f);
                View hintOffsetX = slider(I18n.tr("Смещение подсказок от правого края", "Hint offset from the right edge", "Distancia de las marcas al borde derecho"), ModSettings.WATERMARK_OFFSET_X,
                        -50, 80, 1, ModSettings.WATERMARK_OFFSET_X_DEFAULT, "%d%%", 1f);
                View hintOffsetY = slider(I18n.tr("Смещение подсказок от верхнего края", "Hint offset from the top edge", "Distancia de las marcas al borde superior"), ModSettings.WATERMARK_OFFSET_Y,
                        -50, 80, 1, ModSettings.WATERMARK_OFFSET_Y_DEFAULT, "%d%%", 1f);
                String wmSummary = stockHintsOn
                        ? I18n.tr("Работает при включённой настройке SwiftKey «Символы при долгом нажатии».",
                                "Requires SwiftKey's native \"Long-press symbols\" to be enabled.",
                                "Requiere activar «Símbolos de pulsación larga» en SwiftKey.")
                        : I18n.tr("Выкл. в SwiftKey — включите «Раскладка и клавиши → Символы при долгом нажатии».",
                                "Off in SwiftKey — enable Layout & keys → Long-press symbols.",
                                "Desactivado en SwiftKey: activa «Diseño y teclas → Símbolos de pulsación larga».");
                toggleCollapsible(I18n.tr("Водяные знаки подсказок", "Key hint watermarks", "Marcas de agua en las teclas"),
                        wmSummary,
                        ModSettings.WATERMARK_HINTS, ModSettings.WATERMARK_HINTS_DEFAULT,
                        hintOpacity, hintSize, hintOffsetX, hintOffsetY);
                registerAnchor("watermark_hints", wmIdx);
                if (!stockHintsOn) {
                    setEnabledDeep(hintOpacity, false);
                    setEnabledDeep(hintSize, false);
                    setEnabledDeep(hintOffsetX, false);
                    setEnabledDeep(hintOffsetY, false);
                }
                list.addView(hintOpacity);
                list.addView(hintSize);
                list.addView(hintOffsetX);
                list.addView(hintOffsetY);
            }
        }
    }

    private void addKeysCafeSettings() {
        if (!KeysCafeEffects.isPatchEnabled()) return;

        LinearLayout cafeGroup = new LinearLayout(activity);
        cafeGroup.setOrientation(LinearLayout.VERTICAL);

        Button effectPicker = new Button(activity);
        String[] labels = {
                I18n.tr("Неоновое свечение (под клавишами)", "Neon glow (under keys)", "Brillo neón (bajo teclas)"),
                I18n.tr("Акварельная волна (под клавишами)", "Watercolor wave (under keys)", "Onda acuarela (bajo teclas)"),
                I18n.tr("Волна по ряду (под клавишами)", "Color sweep (under keys)", "Barrido de color (bajo teclas)"),
                I18n.tr("Искры", "Sparks", "Chispas"),
                I18n.tr("Волна (рябь)", "Ripple", "Onda"),
                I18n.tr("Пузырьки", "Bubbles", "Burbujas"),
                I18n.tr("Комета (шлейф)", "Comet trail", "Cometa")
        };
        String[] values = {
                KeysCafeEffects.EFFECT_NEON_GLOW,
                KeysCafeEffects.EFFECT_WATERCOLOR_WAVE,
                KeysCafeEffects.EFFECT_COLOR_SWEEP,
                KeysCafeEffects.EFFECT_SPARKS,
                KeysCafeEffects.EFFECT_RIPPLE,
                KeysCafeEffects.EFFECT_BUBBLES,
                KeysCafeEffects.EFFECT_COMET
        };
        String cur = ModSettings.keysCafeEffect();
        String curLabel = labels[0];
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(cur)) curLabel = labels[i];
        }
        effectPicker.setText(I18n.tr("Эффект: ", "Effect: ", "Efecto: ") + curLabel);
        ModUiStyle.styleSecondaryButton(effectPicker, activity, 12);
        effectPicker.setSingleLine(false);
        effectPicker.setMaxLines(3);
        effectPicker.setMinHeight(dp(48));
        effectPicker.setMinimumHeight(dp(48));
        effectPicker.setPadding(dp(14), dp(10), dp(14), dp(10));
        effectPicker.setOnClickListener(v -> new android.app.AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Стиль эффекта Keys Cafe", "Keys Cafe effect style", "Estilo Keys Cafe"))
                .setItems(labels, (d, which) -> {
                    ModSettings.preferences(activity).edit()
                            .putString(ModSettings.KEYS_CAFE_EFFECT, values[which])
                            .apply();
                    effectPicker.setText(I18n.tr("Эффект: ", "Effect: ", "Efecto: ") + labels[which]);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show());
        LinearLayout.LayoutParams effectLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        effectLp.setMargins(dp(16), dp(4), dp(16), dp(6));
        cafeGroup.addView(effectPicker, effectLp);

        Button palettePicker = new Button(activity);
        String[] palLabels = {
                I18n.tr("Неон (радуга)", "Neon", "Neón"),
                I18n.tr("Пастель", "Pastel", "Pastel"),
                I18n.tr("Tufi Фиолетовый", "Tufi Violet", "Violeta Tufi"),
                I18n.tr("Монохром (белый)", "Monochrome", "Monocromo"),
                I18n.tr("Системный (Material You)", "System (Material You)", "Sistema (Material You)")
        };
        String[] palValues = {
                KeysCafeEffects.PALETTE_NEON,
                KeysCafeEffects.PALETTE_PASTEL,
                KeysCafeEffects.PALETTE_TUFI,
                KeysCafeEffects.PALETTE_MONOCHROME,
                KeysCafeEffects.PALETTE_MATERIAL
        };
        String curPal = ModSettings.keysCafePalette();
        String curPalLabel = palLabels[0];
        for (int i = 0; i < palValues.length; i++) {
            if (palValues[i].equals(curPal)) curPalLabel = palLabels[i];
        }
        palettePicker.setText(I18n.tr("Палитра: ", "Palette: ", "Paleta: ") + curPalLabel);
        ModUiStyle.styleSecondaryButton(palettePicker, activity, 12);
        palettePicker.setSingleLine(false);
        palettePicker.setMaxLines(3);
        palettePicker.setMinHeight(dp(48));
        palettePicker.setMinimumHeight(dp(48));
        palettePicker.setPadding(dp(14), dp(10), dp(14), dp(10));
        palettePicker.setOnClickListener(v -> new android.app.AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Палитра свечения Keys Cafe", "Keys Cafe glow palette", "Paleta Keys Cafe"))
                .setItems(palLabels, (d, which) -> {
                    ModSettings.preferences(activity).edit()
                            .putString(ModSettings.KEYS_CAFE_PALETTE, palValues[which])
                            .apply();
                    palettePicker.setText(I18n.tr("Палитра: ", "Palette: ", "Paleta: ") + palLabels[which]);
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show());
        LinearLayout.LayoutParams palLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        palLp.setMargins(dp(16), dp(2), dp(16), dp(6));
        cafeGroup.addView(palettePicker, palLp);

        cafeGroup.addView(slider(
                I18n.tr("Интенсивность свечения", "Glow intensity", "Intensidad del brillo"),
                ModSettings.KEYS_CAFE_INTENSITY, 30, 150, 5, ModSettings.KEYS_CAFE_INTENSITY_DEFAULT, "%d%%", 1f));

        toggleCollapsible("Keys Cafe",
                I18n.tr("Анимация касаний и свечение под клавишами", "Under-key glow and touch effects", "Brillo bajo teclas y efectos"),
                ModSettings.KEYS_CAFE_ENABLED, ModSettings.KEYS_CAFE_ENABLED_DEFAULT, cafeGroup);
        list.addView(cafeGroup);
    }

    private void attachScrollRoot(String title) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        scroll.addView(list);
        this.contentScroll = scroll;

        Toolbar toolbar = new Toolbar(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // Insets reach the content only when the window draws behind the system bars (edge to
        // edge, forced on Android 15); otherwise the window has already fitted them and they are 0.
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
        activity.setActionBar(toolbar);
        ActionBar bar = activity.getActionBar();
        if (bar != null) {
            bar.setTitle(title);
            bar.setDisplayHomeAsUpEnabled(true);
        }
        // The host has no up handling of its own. Set after setActionBar, which sets its own listener.
        toolbar.setNavigationOnClickListener(v -> activity.finish());
        root.requestApplyInsets();
        scheduleHighlightIfNeeded();
    }

    private void registerAnchor(String id, int startChildIndex) {
        if (list != null && startChildIndex >= 0 && startChildIndex < list.getChildCount()) {
            anchorViews.put(id, list.getChildAt(startChildIndex));
        }
    }

    private void scheduleHighlightIfNeeded() {
        if (pendingHighlightTarget == null || contentScroll == null) return;
        final String targetId = pendingHighlightTarget;
        pendingHighlightTarget = null;
        contentScroll.post(() -> {
            View target = anchorViews.get(targetId);
            if (target == null || contentScroll == null || list == null) return;
            View v = target;
            int y = 0;
            while (v != null && v != list) {
                y += v.getTop();
                ViewParent p = v.getParent();
                v = (p instanceof View) ? (View) p : null;
            }
            contentScroll.smoothScrollTo(0, Math.max(0, y - dp(24)));

            final Drawable originalBg = target.getBackground();
            final int accent = ModUiStyle.accentColor(activity);
            final int strokePx = Math.max(1, Math.round(1.5f * activity.getResources().getDisplayMetrics().density));
            final GradientDrawable highlight = new GradientDrawable();
            highlight.setCornerRadius(dp(12));
            target.setBackground(highlight);

            ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(1500L);
            anim.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                float intensity;
                if (t < 0.15f) {
                    intensity = t / 0.15f;
                } else if (t < 0.55f) {
                    intensity = 1f;
                } else {
                    intensity = Math.max(0f, (1f - t) / 0.45f);
                }
                int fillAlpha = Math.round(0x44 * intensity);
                int strokeAlpha = Math.round(0xCC * intensity);
                int rgb = accent & 0x00FFFFFF;
                highlight.setColor((fillAlpha << 24) | rgb);
                highlight.setStroke(strokePx, (strokeAlpha << 24) | rgb);
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    target.setBackground(originalBg);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    target.setBackground(originalBg);
                }
            });
            anim.start();
        });
    }

    private Intent activityIntent(String className) {
        return new Intent().setClassName(activity, className);
    }

    private boolean canOpenActivity(String className) {
        return activity.getPackageManager().resolveActivity(activityIntent(className), 0) != null;
    }

    private void addNavSection(String title, String summary, String buttonText, Runnable onClick) {
        header(title);
        if (summary != null) {
            TextView hint = label(summary, 13, android.R.attr.textColorSecondary);
            hint.setPadding(dp(16), dp(2), dp(16), dp(8));
            list.addView(hint);
        }
        Button btn = new Button(activity);
        btn.setText(buttonText);
        ModUiStyle.stylePrimaryButton(btn, activity, 12);
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        lp.setMargins(dp(16), dp(4), dp(16), dp(8));
        list.addView(btn, lp);
    }

    private void header(String title) {
        TextView view = new TextView(activity);
        view.setText(title);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTextColor(themeColor(android.R.attr.colorAccent));
        view.setPadding(dp(16), dp(20), dp(16), dp(4));
        list.addView(view);
    }

    private void addLiquidGlassSettings() {
        LinearLayout group = new LinearLayout(activity);
        group.setOrientation(LinearLayout.VERTICAL);

        TextView note = label(I18n.tr(
                "Работает на любых темах, включая темы из Theme Studio. Лучше всего сочетается "
                        + "с Keys Cafe → Неоновое свечение (под клавишами). Для скруглённых стеклянных капсул выключите «Бесшовные клавиши».",
                "Works on any theme, including Theme Studio themes. Pairs best with Keys Cafe → Neon glow "
                        + "(under-key backlight). Turn off Seamless keys for rounded glass capsules.",
                "Funciona en cualquier tema, incluidos los de Theme Studio. Combina mejor con Keys Cafe → Brillo neón "
                        + "(bajo las teclas). Desactiva Teclas sin bordes para cápsulas redondeadas."),
                13, android.R.attr.textColorSecondary);
        note.setPadding(dp(16), dp(2), dp(16), dp(8));
        group.addView(note);

        group.addView(toggleRow(I18n.tr("Стеклянные пилюли подсказок и тулбара", "Glass candidate & toolbar pills", "Cápsulas de cristal en barra"),
                I18n.tr("Рисует полупрозрачные капсулы под словами-подсказками и иконками",
                        "Draws translucent glass pills behind word suggestions and toolbar items",
                        "Dibuja cápsulas translúcidas tras las sugerencias y la barra"),
                ModSettings.GLASS_STRIP_PILLS, ModSettings.GLASS_STRIP_PILLS_DEFAULT));

        group.addView(toggleRow(I18n.tr("Линза нажатой клавиши", "Pressed key lens", "Lente de tecla pulsada"),
                I18n.tr("Увеличение и преломление символа под пальцем",
                        "Magnifies and refracts the symbol under your finger",
                        "Amplía y refracta el símbolo bajo el dedo"),
                ModSettings.GLASS_LENS, ModSettings.GLASS_LENS_DEFAULT));
        group.addView(toggleRow(I18n.tr("Пружинный отклик капли", "Springy drop response", "Respuesta elástica"),
                I18n.tr("Упругий отскок клавиши при нажатии и отпускании",
                        "Elastic bounce when a key is pressed and released",
                        "Rebote elástico al pulsar y soltar"),
                ModSettings.GLASS_JELLY, ModSettings.GLASS_JELLY_DEFAULT));
        group.addView(toggleRow(I18n.tr("Блики от наклона телефона", "Tilt highlights", "Brillos por inclinación"),
                I18n.tr("Блик на стекле следует за наклоном (датчик гравитации)",
                        "The glare follows how you tilt the phone (gravity sensor)",
                        "El brillo sigue la inclinación del teléfono"),
                ModSettings.GLASS_TILT_LIGHT, ModSettings.GLASS_TILT_LIGHT_DEFAULT));

        group.addView(slider(I18n.tr("Плотность подложки", "Backdrop density", "Densidad del fondo"),
                ModSettings.GLASS_BACKDROP, 0, 100, 5, ModSettings.GLASS_BACKDROP_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Толщина стекла", "Glass thickness", "Grosor del cristal"),
                ModSettings.GLASS_THICKNESS, 0, 100, 5, ModSettings.GLASS_THICKNESS_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Глубина", "Depth", "Profundidad"),
                ModSettings.GLASS_DEPTH, 0, 100, 5, ModSettings.GLASS_DEPTH_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Преломление", "Refraction", "Refracción"),
                ModSettings.GLASS_REFRACTION, 0, 100, 5, ModSettings.GLASS_REFRACTION_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Упругость нажатия", "Press elasticity", "Elasticidad"),
                ModSettings.GLASS_PRESS_SQUISH, 0, 100, 5, ModSettings.GLASS_PRESS_SQUISH_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Яркость бликов и кромки", "Highlight and edge brightness", "Brillo de bordes"),
                ModSettings.GLASS_EDGE, 20, 100, 2, ModSettings.GLASS_EDGE_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Плотность оттенка стекла", "Glass tint density", "Densidad del tinte"),
                ModSettings.GLASS_TINT, 20, 100, 2, ModSettings.GLASS_TINT_DEFAULT, "%d%%", 1f));
        group.addView(slider(I18n.tr("Хроматическая дисперсия", "Chromatic dispersion", "Dispersión cromática"),
                ModSettings.GLASS_DISPERSION, 0, 100, 2, ModSettings.GLASS_DISPERSION_DEFAULT, "%d%%", 1f));

        Button reset = new Button(activity);
        reset.setText(I18n.tr("Сбросить все значения по умолчанию", "Reset all to defaults",
                "Restablecer valores"));
        ModUiStyle.styleSecondaryButton(reset, activity, 12);
        reset.setOnClickListener(v -> {
            ModSettings.resetLiquidGlass(preferences);
            rebuildAppearanceContent();
        });
        group.addView(reset, ModUiStyle.fullWidthButtonParams(activity, 4, 10));

        boolean blockedByCustomStyle = ThemeStudioRuntime.isPatchEnabled() && ThemeStudioRuntime.hasActiveCustomStyle();
        String glassSummary = blockedByCustomStyle
                ? I18n.tr("Перекрыто своим стилем из Студии тем — переключитесь на общий профиль или сбросьте стиль",
                        "Overridden by a Theme Studio custom style — switch to Global profile or clear custom style",
                        "Anulado por un estilo personalizado de Theme Studio")
                : I18n.tr("Стеклянное оформление клавиш", "Glass key styling", "Teclas de cristal");
        toggleCollapsible("Liquid Glass",
                glassSummary,
                ModSettings.LIQUID_GLASS_ENABLED, ModSettings.LIQUID_GLASS_ENABLED_DEFAULT, group);
        if (blockedByCustomStyle) {
            setEnabledDeep(group, false);
        }
        list.addView(group);
    }

    private void rebuildAppearanceContent() {
        final int savedY = contentScroll != null ? contentScroll.getScrollY() : 0;
        list.removeAllViews();
        populateAppearanceList();
        if (contentScroll != null && savedY > 0) {
            contentScroll.post(() -> contentScroll.scrollTo(0, savedY));
        }
    }

    /** Adds a switch row whose dependents collapse (GONE) while the switch is off. */
    private void toggleCollapsible(String title, String summary, String key, boolean fallback, View... dependents) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(label(title, 16, android.R.attr.textColorPrimary));
        if (summary != null) text.addView(label(summary, 14, android.R.attr.textColorSecondary));
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(activity);
        boolean on = preferences.getBoolean(key, fallback);
        toggle.setChecked(on);
        setCollapsed(on, dependents);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            preferences.edit().putBoolean(key, checked).apply();
            setCollapsed(checked, dependents);
        });
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        list.addView(row);
    }

    private static void setCollapsed(boolean visible, View... views) {
        for (View view : views) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
            setEnabledDeep(view, visible);
        }
    }

    /**
     * Adds a switch row. Dependents are enabled only while the switch is on.
     */
    private void toggle(String title, String summary, String key, boolean fallback, View... dependents) {
        list.addView(toggleRow(title, summary, key, fallback, dependents));
    }

    /** A switch row, not yet added. Dependents are enabled only while the switch is on. */
    private View toggleRow(String title, String summary, String key, boolean fallback, View... dependents) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(label(title, 16, android.R.attr.textColorPrimary));
        if (summary != null) text.addView(label(summary, 14, android.R.attr.textColorSecondary));
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(activity);
        boolean on = preferences.getBoolean(key, fallback);
        toggle.setChecked(on);
        setEnabled(on, dependents);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            preferences.edit().putBoolean(key, checked).apply();
            setEnabled(checked, dependents);
        });
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    /**
     * Builds (but doesn't add) a slider row. Stored as an int; shown as value / divisor.
     */
    private View slider(String title, String key, int min, int max, int step, int fallback,
                        String format, float divisor) {
        return slider(title, null, key, min, max, step, fallback, format, divisor);
    }

    private View slider(String title, String summary, String key, int min, int max, int step, int fallback,
                        String format, float divisor) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(12));

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView name = label(title, 15, android.R.attr.textColorPrimary);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = label("", 15, android.R.attr.textColorSecondary);
        top.addView(value);
        row.addView(top);

        if (summary != null && !summary.isEmpty()) {
            TextView sub = label(summary, 12, android.R.attr.textColorSecondary);
            sub.setPadding(0, dp(2), 0, dp(4));
            row.addView(sub);
        }

        SeekBar bar = new SeekBar(activity);
        bar.setMax((max - min) / step);
        int current = Math.max(min, Math.min(max, preferences.getInt(key, fallback)));
        bar.setProgress((current - min) / step);
        value.setText(formatValue(format, current, divisor));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int stored = min + progress * step;
                value.setText(formatValue(format, stored, divisor));
                if (fromUser) preferences.edit().putInt(key, stored).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        row.addView(bar);
        return row;
    }

    private void addKeyboardTestWidget() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(ModUiStyle.isDark(activity) ? 0xFF1F222A : 0xFFF1F3F6);
        bg.setStroke(dp(1), ModUiStyle.isDark(activity) ? 0xFF323746 : 0xFFD8DEE9);
        card.setBackground(bg);

        TextView title = label(
                I18n.tr("Тест клавиатуры", "Keyboard test", "Prueba de teclado"),
                14, android.R.attr.colorAccent);
        title.setPadding(0, 0, 0, dp(6));
        card.addView(title);

        EditText field = new EditText(activity);
        field.setPrivateImeOptions("morphe_keyboard_test");
        field.setHint(I18n.tr("Нажмите, чтобы проверить эффекты и раскладку…",
                "Tap to test effects and layout…",
                "Toca para probar efectos y diseño…"));
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        field.setSingleLine(false);
        field.setMaxLines(2);
        field.setMinHeight(dp(42));
        field.setPadding(dp(10), dp(8), dp(10), dp(8));
        android.graphics.drawable.GradientDrawable fieldBg = new android.graphics.drawable.GradientDrawable();
        fieldBg.setCornerRadius(dp(10));
        fieldBg.setColor(ModUiStyle.isDark(activity) ? 0xFF15171D : 0xFFFFFFFF);
        fieldBg.setStroke(dp(1), ModUiStyle.isDark(activity) ? 0xFF383E4F : 0xFFCFD6E2);
        field.setBackground(fieldBg);
        card.addView(field, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dp(8);

        Button openBtn = new Button(activity);
        openBtn.setText(I18n.tr("Открыть клавиатуру", "Open keyboard", "Abrir teclado"));
        ModUiStyle.stylePrimaryButton(openBtn, activity, 10);
        openBtn.setMinHeight(0);
        openBtn.setMinimumHeight(0);
        openBtn.setOnClickListener(v -> {
            field.requestFocus();
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
            }
        });
        LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        openLp.setMarginEnd(dp(8));
        actions.addView(openBtn, openLp);

        Button clearBtn = new Button(activity);
        clearBtn.setText(I18n.tr("Очистить", "Clear", "Borrar"));
        ModUiStyle.styleSecondaryButton(clearBtn, activity, 10);
        clearBtn.setMinHeight(0);
        clearBtn.setMinimumHeight(0);
        clearBtn.setOnClickListener(v -> field.setText(""));
        actions.addView(clearBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));

        card.addView(actions, actionsLp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(16), dp(8), dp(16), dp(4));
        list.addView(card, cardLp);
    }

    private void startBackupExport() {
        List<String> labels = new ArrayList<>();
        List<Integer> sections = new ArrayList<>();
        if (ThemeStudioRuntime.isPatchEnabled()) {
            labels.add(I18n.tr("Темы, текстуры и иконки", "Themes, textures and icons", "Temas, texturas e iconos"));
            sections.add(ModBackup.THEME);
        }
        if (CustomLayoutsRuntime.isPatchEnabled()) {
            labels.add(I18n.tr("Раскладки", "Layouts", "Distribuciones"));
            sections.add(ModBackup.LAYOUTS);
        }
        labels.add(I18n.tr("Буфер обмена (история и закреплённые)", "Clipboard (history & pinned)", "Portapapeles (historial y fijados)"));
        sections.add(ModBackup.CLIPBOARD);
        labels.add(I18n.tr("Другие настройки мода", "Other mod settings", "Otros ajustes del mod"));
        sections.add(ModBackup.SETTINGS);
        boolean[] checked = new boolean[sections.size()];
        java.util.Arrays.fill(checked, true);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Что сохранить в ZIP?", "What should the ZIP include?", "¿Qué guardar en el ZIP?"))
                .setMultiChoiceItems(labels.toArray(new String[0]), checked, (d, which, selected) -> {
                    checked[which] = selected;
                    ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE)
                            .setEnabled(selectedBackupSections(sections, checked) != 0);
                })
                .setPositiveButton(I18n.tr("Сохранить ZIP", "Save ZIP", "Guardar ZIP"),
                        (d, which) -> openBackupExportPicker(selectedBackupSections(sections, checked)))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .create();
        dialog.show();
    }

    private static int selectedBackupSections(List<Integer> sections, boolean[] checked) {
        int selected = 0;
        for (int index = 0; index < checked.length; index++) {
            if (checked[index]) selected |= sections.get(index);
        }
        return selected;
    }

    private void openBackupExportPicker(int sections) {
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        String fileName = "swiftkey-mod-backup-" + stamp + ".zip";
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/zip");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            activity.startActivityForResult(intent, REQUEST_EXPORT_BACKUP | sections);
        } catch (Throwable t) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось открыть сохранение файла: ", "Could not open save dialog: ", "No se pudo abrir el diálogo para guardar: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startBackupImport() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            activity.startActivityForResult(intent, REQUEST_IMPORT_BACKUP);
        } catch (Throwable t) {
            Toast.makeText(activity,
                    I18n.tr("Не удалось открыть выбор файла: ", "Could not open file picker: ", "No se pudo abrir el selector de archivos: ") + t.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void exportBackupToUri(Uri uri, int sections) {
        new Thread(() -> {
            String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
            String fileName = "swiftkey-mod-backup-" + stamp + ".zip";
            try {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                ModBackup.Summary summary = ModBackup.exportBackup(activity, buffer, sections);
                byte[] bytes = buffer.toByteArray();
                try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IllegalStateException("Output stream unavailable");
                    out.write(bytes);
                    out.flush();
                } catch (SecurityException sec) {
                    String fallback = writeLayoutFallback(fileName, bytes);
                    if (fallback == null) throw sec;
                }
                ModJournal.record(ModJournal.Event.BACKUP_SAVED);
                activity.runOnUiThread(() -> {
                    String clipSuffixRu = summary.clipboard > 0 || summary.clipboardImages > 0
                            ? (", буфер: " + summary.clipboard + (summary.clipboardImages > 0 ? " (фото: " + summary.clipboardImages + ")" : "")) : "";
                    String clipSuffixEn = summary.clipboard > 0 || summary.clipboardImages > 0
                            ? (", clipboard: " + summary.clipboard + (summary.clipboardImages > 0 ? " (images: " + summary.clipboardImages + ")" : "")) : "";
                    String clipSuffixEs = summary.clipboard > 0 || summary.clipboardImages > 0
                            ? (", portapapeles: " + summary.clipboard + (summary.clipboardImages > 0 ? " (imágenes: " + summary.clipboardImages + ")" : "")) : "";
                    Toast.makeText(activity,
                            I18n.tr("Бэкап сохранён (настроек: " + summary.prefs + ", раскладок: " + summary.layouts + ", тем: " + summary.themeFiles + clipSuffixRu + ")",
                                    "Backup saved (prefs: " + summary.prefs + ", layouts: " + summary.layouts + ", theme files: " + summary.themeFiles + clipSuffixEn + ")",
                                    "Copia guardada (ajustes: " + summary.prefs + ", diseños: " + summary.layouts + ", temas: " + summary.themeFiles + clipSuffixEs + ")"),
                            Toast.LENGTH_LONG).show();
                });
            } catch (Throwable t) {
                ModJournal.record(ModJournal.Event.BACKUP_ERROR);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Ошибка бэкапа: ", "Backup failed: ", "Error de copia: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void importBackupFromUri(Uri uri) {
        new Thread(() -> {
            try {
                byte[] bytes;
                try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                    if (in == null) throw new IllegalStateException("Input stream unavailable");
                    bytes = readStreamBytes(in, ModBackup.MAX_BACKUP_BYTES);
                }
                if (bytes == null || !isZipArchive(bytes)) {
                    ModJournal.record(ModJournal.Event.BACKUP_ERROR);
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Выберите корректный архив бэкапа (.zip)",
                                    "Select a valid backup archive (.zip)",
                                    "Selecciona un archivo de copia válido (.zip)"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                ModBackup.Summary summary = ModBackup.restoreBackup(activity, bytes);
                ModJournal.record(ModJournal.Event.BACKUP_RESTORED);
                activity.runOnUiThread(() -> {
                    if (isBackupScreen(activity)) {
                        buildBackup();
                    } else {
                        build();
                    }
                    boolean hasClip = summary.clipboard > 0 || summary.clipboardImages > 0;
                    String clipSuffixRu = hasClip
                            ? (", буфер: " + summary.clipboard + (summary.clipboardImages > 0 ? " (фото: " + summary.clipboardImages + ")" : "")) : "";
                    String clipSuffixEn = hasClip
                            ? (", clipboard: " + summary.clipboard + (summary.clipboardImages > 0 ? " (images: " + summary.clipboardImages + ")" : "")) : "";
                    String clipSuffixEs = hasClip
                            ? (", portapapeles: " + summary.clipboard + (summary.clipboardImages > 0 ? " (imágenes: " + summary.clipboardImages + ")" : "")) : "";
                    String tailRu = hasClip ? "). Перезапуск клавиатуры для применения буфера..." : "). Переоткройте клавиатуру.";
                    String tailEn = hasClip ? "). Restarting keyboard to apply clipboard..." : "). Reopen keyboard.";
                    String tailEs = hasClip ? "). Reiniciando teclado para aplicar el portapapeles..." : "). Reabre el teclado.";
                    Toast.makeText(activity,
                            I18n.tr("Восстановлено (настроек: " + summary.prefs + ", раскладок: " + summary.layouts + ", тем: " + summary.themeFiles + clipSuffixRu + tailRu,
                                    "Restored (prefs: " + summary.prefs + ", layouts: " + summary.layouts + ", theme files: " + summary.themeFiles + clipSuffixEn + tailEn,
                                    "Restaurado (ajustes: " + summary.prefs + ", diseños: " + summary.layouts + ", temas: " + summary.themeFiles + clipSuffixEs + tailEs),
                            Toast.LENGTH_LONG).show();
                    if (hasClip) {
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                                () -> android.os.Process.killProcess(android.os.Process.myPid()), 1500);
                    }
                });
            } catch (Throwable t) {
                ModJournal.record(ModJournal.Event.BACKUP_ERROR);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Ошибка восстановления: ", "Restore failed: ", "Error al restaurar: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void startLayoutImport() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            activity.startActivityForResult(intent, REQUEST_IMPORT_LAYOUT);
        } catch (Throwable t) {
            Toast.makeText(activity, I18n.tr("Не удалось открыть выбор файла: ", "Could not open file picker: ", "No se pudo abrir el selector de archivos: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startLayoutExport() {
        List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
        CharSequence[] labels = new CharSequence[slots.size()];
        String modifiedTag = I18n.tr(" (изменена)", " (modified)", " (modificada)");
        for (int i = 0; i < slots.size(); i++) {
            CustomLayoutsRuntime.LayoutSlot slot = slots.get(i);
            labels[i] = CustomLayoutsRuntime.hasOverride(activity, slot.entryName)
                    ? slot.displayName + modifiedTag
                    : slot.displayName;
        }
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Экспорт раскладки", "Export layout", "Exportar distribución"))
                .setItems(labels, (d, which) -> {
                    CustomLayoutsRuntime.LayoutSlot slot = slots.get(which);
                    pendingExportEntryName = slot.entryName;
                    try {
                        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_TITLE, slot.entryName + ".json");
                        activity.startActivityForResult(intent, REQUEST_EXPORT_LAYOUT);
                    } catch (Throwable t) {
                        pendingExportEntryName = null;
                        Toast.makeText(activity,
                                I18n.tr("Не удалось открыть сохранение файла: ", "Could not open save dialog: ", "No se pudo abrir el diálogo para guardar: ") + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            if (requestCode == REQUEST_EXPORT_LAYOUT) pendingExportEntryName = null;
            return;
        }
        Uri uri = data.getData();
        if (uri == null) return;
        if (requestCode > REQUEST_EXPORT_BACKUP && requestCode <= (REQUEST_EXPORT_BACKUP | ModBackup.ALL)) {
            exportBackupToUri(uri, requestCode & ModBackup.ALL);
            return;
        }
        if (requestCode == REQUEST_IMPORT_BACKUP) {
            importBackupFromUri(uri);
            return;
        }
        if (requestCode == REQUEST_EXPORT_LAYOUT) {
            String entryName = pendingExportEntryName;
            pendingExportEntryName = null;
            if (entryName != null) {
                exportLayoutToUri(entryName, uri);
            }
            return;
        }
        if (requestCode != REQUEST_IMPORT_LAYOUT) {
            return;
        }
        String fileName = resolveDisplayName(uri);
        new Thread(() -> {
            byte[] bytes = readUriBytes(uri);
            if (bytes == null || bytes.length == 0) {
                activity.runOnUiThread(() ->
                        Toast.makeText(activity, I18n.tr("Не удалось прочитать выбранный файл", "Failed to read selected file", "No se pudo leer el archivo seleccionado"), Toast.LENGTH_LONG).show());
                return;
            }
            if (isZipArchive(bytes)) {
                handleZipImport(bytes);
            } else if (CustomLayoutsRuntime.validateLayoutBytes(bytes)) {
                String inferred = CustomLayoutsRuntime.inferEntryNameFromFileName(fileName);
                activity.runOnUiThread(() -> {
                    if (inferred != null) {
                        confirmOrPickSlot(inferred, bytes);
                    } else {
                        showSlotPicker(bytes, fileName);
                    }
                });
            } else {
                activity.runOnUiThread(() -> Toast.makeText(
                        activity,
                        I18n.tr("Неподдерживаемый файл: нужен файл раскладки SwiftKey (.json) или архив .zip",
                                "Unsupported file: expected a SwiftKey zlib layout (.json) or .zip archive",
                                "Archivo no compatible: se esperaba una distribución de SwiftKey (.json) o un archivo .zip"),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void exportLayoutToUri(String entryName, Uri uri) {
        new Thread(() -> {
            byte[] bytes = CustomLayoutsRuntime.readLayoutBytes(activity, entryName);
            if (bytes == null || bytes.length == 0) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Не удалось прочитать раскладку: ", "Failed to read layout: ", "No se pudo leer la distribución: ") + entryName,
                        Toast.LENGTH_LONG).show());
                return;
            }
            String fileName = entryName + ".json";
            String title = CustomLayoutsRuntime.displayNameForEntry(entryName);
            try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IllegalStateException("Output stream unavailable");
                out.write(bytes);
                out.flush();
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Экспортировано: " + title + " (" + fileName + ")",
                                "Exported: " + title + " (" + fileName + ")",
                                "Exportado: " + title + " (" + fileName + ")"),
                        Toast.LENGTH_LONG).show());
            } catch (SecurityException sec) {
                String fallbackLocation = writeLayoutFallback(fileName, bytes);
                if (fallbackLocation != null) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Экспортировано: " + title + " (" + fallbackLocation + ")",
                                    "Exported: " + title + " (" + fallbackLocation + ")",
                                    "Exportado: " + title + " (" + fallbackLocation + ")"),
                            Toast.LENGTH_LONG).show());
                } else {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            I18n.tr("Ошибка экспорта: ", "Export failed: ", "Error al exportar: ") + sec.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            } catch (Throwable t) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Ошибка экспорта: ", "Export failed: ", "Error al exportar: ") + t.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private String writeLayoutFallback(String fileName, byte[] bytes) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri inserted = activity.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (inserted != null) {
                    try (OutputStream out = activity.getContentResolver().openOutputStream(inserted)) {
                        if (out != null) {
                            out.write(bytes);
                            out.flush();
                            String savedName = resolveDisplayName(inserted);
                            return "Download/" + (savedName.isEmpty() ? fileName : savedName);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) dir = activity.getCacheDir();
            dir.mkdirs();
            File outFile = new File(dir, fileName);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(bytes);
                out.flush();
            }
            return outFile.getAbsolutePath();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void handleZipImport(byte[] zipBytes) {
        Map<String, byte[]> matched = new LinkedHashMap<>();
        List<byte[]> unmatched = new ArrayList<>();
        List<String> unmatchedNames = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                if (!entry.isDirectory() && name != null && !name.contains("__MACOSX")
                        && name.toLowerCase(Locale.US).endsWith(".json")) {
                    byte[] payload = readStreamBytes(zis, 2 * 1024 * 1024);
                    if (CustomLayoutsRuntime.validateLayoutBytes(payload)) {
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
        } catch (Throwable t) {
            activity.runOnUiThread(() ->
                    Toast.makeText(activity, I18n.tr("Не удалось прочитать архив: ", "Failed to read zip: ", "No se pudo leer el archivo zip: ") + t.getMessage(), Toast.LENGTH_LONG).show());
            return;
        }

        if (!matched.isEmpty()) {
            List<String> savedTitles = new ArrayList<>();
            for (Map.Entry<String, byte[]> e : matched.entrySet()) {
                if (CustomLayoutsRuntime.saveOverride(activity, e.getKey(), e.getValue())) {
                    savedTitles.add(CustomLayoutsRuntime.displayNameForEntry(e.getKey()));
                }
            }
            activity.runOnUiThread(() -> {
                refreshImportedLayoutsList();
                refreshMainBadges();
                if (!savedTitles.isEmpty()) {
                    String joined = String.join(", ", savedTitles);
                    Toast.makeText(activity,
                            I18n.tr("Импортировано (" + savedTitles.size() + "): " + joined + ". Переоткройте клавиатуру.",
                                    "Imported " + savedTitles.size() + " layout(s): " + joined + ". Reopen keyboard to apply.",
                                    "Importadas " + savedTitles.size() + " distribuciones: " + joined + ". Vuelve a abrir el teclado."),
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(activity, I18n.tr("Не удалось сохранить раскладки из архива", "Failed to save layouts from zip", "No se pudieron guardar las distribuciones del archivo zip"), Toast.LENGTH_LONG).show();
                }
            });
            return;
        }

        if (unmatched.size() == 1) {
            activity.runOnUiThread(() -> showSlotPicker(unmatched.get(0), unmatchedNames.get(0)));
            return;
        }

        activity.runOnUiThread(() -> Toast.makeText(
                activity,
                I18n.tr("В архиве не найдено подходящих файлов раскладки SwiftKey (.json)",
                        "No valid SwiftKey layout .json files found in archive",
                        "No se encontraron archivos .json válidos de distribución de SwiftKey en el archivo"),
                Toast.LENGTH_LONG).show());
    }

    private void confirmOrPickSlot(String entryName, byte[] bytes) {
        String title = CustomLayoutsRuntime.displayNameForEntry(entryName);
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Импорт раскладки", "Import layout", "Importar distribución"))
                .setMessage(I18n.tr("Заменить «" + title + "» (" + entryName + ".json)?",
                        "Replace \"" + title + "\" (" + entryName + ".json)?",
                        "¿Sustituir «" + title + "» (" + entryName + ".json)?"))
                .setPositiveButton(I18n.tr("Импортировать", "Import", "Importar"), (d, which) -> applyImportedLayout(entryName, bytes))
                .setNeutralButton(I18n.tr("Выбрать слот", "Choose slot", "Elegir espacio"), (d, which) -> showSlotPicker(bytes, entryName + ".json"))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void showSlotPicker(byte[] bytes, String sourceName) {
        List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
        CharSequence[] labels = new CharSequence[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            labels[i] = slots.get(i).displayName;
        }
        String dialogTitle = sourceName != null && !sourceName.isEmpty()
                ? I18n.tr("Заменить раскладку (" + sourceName + ")", "Replace layout (" + sourceName + ")", "Sustituir distribución (" + sourceName + ")")
                : I18n.tr("Выберите раскладку для замены", "Choose layout to replace", "Elige la distribución a sustituir");
        new AlertDialog.Builder(activity)
                .setTitle(dialogTitle)
                .setItems(labels, (d, which) -> applyImportedLayout(slots.get(which).entryName, bytes))
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    private void applyImportedLayout(String entryName, byte[] bytes) {
        boolean ok = CustomLayoutsRuntime.saveOverride(activity, entryName, bytes);
        refreshImportedLayoutsList();
        refreshMainBadges();
        if (ok) {
            String title = CustomLayoutsRuntime.displayNameForEntry(entryName);
            Toast.makeText(activity,
                    I18n.tr("Импортировано для «" + title + "». Переоткройте клавиатуру.",
                            "Imported for " + title + ". Reopen keyboard to apply.",
                            "Importado para «" + title + "». Vuelve a abrir el teclado."),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(activity, I18n.tr("Не удалось сохранить импортированную раскладку", "Failed to save imported layout", "No se pudo guardar la distribución importada"), Toast.LENGTH_LONG).show();
        }
    }

    private void refreshImportedLayoutsList() {
        if (importedLayoutsContainer == null) return;
        importedLayoutsContainer.removeAllViews();
        List<String> overrides = CustomLayoutsRuntime.listOverrides(activity);
        if (overrides.isEmpty()) {
            TextView empty = label(I18n.tr("Импортированных раскладок нет", "No imported layouts", "No hay distribuciones importadas"), 13, android.R.attr.textColorSecondary);
            empty.setPadding(dp(16), dp(2), dp(16), dp(8));
            importedLayoutsContainer.addView(empty);
            return;
        }
        for (String entryName : overrides) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(6), dp(16), dp(6));

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.addView(label(CustomLayoutsRuntime.displayNameForEntry(entryName),
                    15, android.R.attr.textColorPrimary));
            textCol.addView(label(entryName + ".json", 12, android.R.attr.textColorSecondary));
            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button resetBtn = new Button(activity);
            resetBtn.setText(I18n.tr("Сбросить", "Reset", "Restablecer"));
            ModUiStyle.styleSecondaryButton(resetBtn, activity, 10);
            resetBtn.setPadding(dp(14), 0, dp(14), 0);
            resetBtn.setMinHeight(0);
            resetBtn.setMinimumHeight(0);
            resetBtn.setOnClickListener(v -> {
                CustomLayoutsRuntime.deleteOverride(activity, entryName);
                refreshImportedLayoutsList();
                String title = CustomLayoutsRuntime.displayNameForEntry(entryName);
                Toast.makeText(activity,
                        I18n.tr("Сброшено на встроенную: " + title,
                                "Reset " + title + " to built-in",
                                "Restablecido a la integrada: " + title),
                        Toast.LENGTH_SHORT).show();
            });
            row.addView(resetBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
            importedLayoutsContainer.addView(row);
        }
    }

    private String resolveDisplayName(Uri uri) {
        try (Cursor c = activity.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.isEmpty()) return n;
            }
        } catch (Throwable ignored) {
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : "";
    }

    private byte[] readUriBytes(Uri uri) {
        try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            return readStreamBytes(in, 4 * 1024 * 1024);
        } catch (Throwable t) {
            return null;
        }
    }

    private static byte[] readStreamBytes(InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static boolean isZipArchive(byte[] data) {
        return data != null && data.length >= 4
                && data[0] == 0x50 && data[1] == 0x4B
                && data[2] == 0x03 && data[3] == 0x04;
    }

    private void showLogPreview() {
        String report = ModJournal.report(activity, I18n.tr("Записей пока нет. Включите журнал отладки и повторите действие.",
                "No events yet. Turn on debug logging and repeat the action.",
                "Aún no hay eventos. Activa el registro y repite la acción."));
        TextView text = new TextView(activity);
        text.setText(report);
        text.setTextIsSelectable(true);
        text.setTextSize(13);
        text.setTypeface(android.graphics.Typeface.MONOSPACE);
        text.setPadding(dp(20), dp(12), dp(20), dp(12));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(text);
        LinearLayout body = new LinearLayout(activity);
        body.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(dp(280), activity.getResources().getDisplayMetrics().heightPixels / 3)));
        new AlertDialog.Builder(activity)
                .setTitle(I18n.tr("Журнал отладки", "Debug log", "Registro de depuración"))
                .setView(body)
                .setPositiveButton(I18n.tr("Сохранить TXT", "Save TXT", "Guardar TXT"), (dialog, which) -> exportLogs(report))
                .setNegativeButton(I18n.tr("Закрыть", "Close", "Cerrar"), null)
                .show();
    }

    private void exportLogs(String report) {
        new Thread(() -> {
            try {
                File dir = activity.getExternalFilesDir(null);
                if (dir == null) dir = activity.getCacheDir();
                File logs = new File(dir, "swiftkey-logs");
                logs.mkdirs();
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                File out = new File(logs, "swiftkey-log-" + stamp + ".txt");
                try (FileOutputStream writer = new FileOutputStream(out)) {
                    writer.write(report.getBytes(StandardCharsets.UTF_8));
                }
                String message = I18n.tr("Лог сохранён: ", "Log saved: ", "Registro guardado: ") + out.getAbsolutePath();
                activity.runOnUiThread(() -> Toast.makeText(activity, message, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        I18n.tr("Не удалось собрать лог: ", "Could not collect the log: ", "No se pudo recopilar el registro: ") + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private static String formatValue(String format, int stored, float divisor) {
        return divisor == 1f
                ? String.format(Locale.US, format, stored)
                : String.format(Locale.US, format, stored / divisor);
    }

    private void addFlowSensitivitySetting() {
        String title = I18n.tr("Чувствительность Flow", "Flow sensitivity", "Sensibilidad de Flow");
        String[] modes = {
                I18n.tr("Стандартная", "Standard", "Estándar"),
                I18n.tr("Повышенная", "Higher", "Alta")
        };
        Button picker = new Button(activity);
        ModUiStyle.styleSecondaryButton(picker, activity, 12);
        picker.setText(title + ": " + modes[preferences.getBoolean(ModSettings.FLOW_HIGH_SENSITIVITY, false) ? 1 : 0]);
        picker.setOnClickListener(v -> new android.app.AlertDialog.Builder(activity)
                .setTitle(title)
                .setSingleChoiceItems(modes, preferences.getBoolean(ModSettings.FLOW_HIGH_SENSITIVITY, false) ? 1 : 0,
                        (dialog, which) -> {
                            preferences.edit().putBoolean(ModSettings.FLOW_HIGH_SENSITIVITY, which == 1).apply();
                            picker.setText(title + ": " + modes[which]);
                            dialog.dismiss();
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        list.addView(picker, ModUiStyle.fullWidthButtonParams(activity, 4, 2));
        TextView flowHint = label(
                I18n.tr("Требует включённый Flow в SwiftKey и выключенный режим двух пальцев.",
                        "Requires native SwiftKey Flow enabled and Two-Thumb Mode disabled.",
                        "Requiere Flow de SwiftKey activado y el modo de dos pulgares desactivado."),
                12, android.R.attr.textColorSecondary);
        flowHint.setPadding(dp(16), dp(2), dp(16), dp(8));
        list.addView(flowHint);
    }

    private static void setEnabled(boolean enabled, View... views) {
        for (View view : views) setEnabledDeep(view, enabled);
    }

    private static void setEnabledDeep(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.4f);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) setEnabledDeep(group.getChildAt(i), enabled);
        }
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
        if (value.resourceId != 0) return activity.getResources().getColor(value.resourceId, activity.getTheme());
        return value.data;
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
