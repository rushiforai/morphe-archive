// Adapted from gusruben/swiftkey-mods, GPL-3.0. See THIRD_PARTY_NOTICES.md.
package app.morphe.extension.swiftkey.mods.settings;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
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
import app.morphe.extension.swiftkey.mods.editor.TextEditOverlay;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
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
    private static final int REQUEST_IMPORT_LAYOUT = 0x534B;
    private static final int REQUEST_EXPORT_LAYOUT = 0x534C;

    private static WeakReference<ModsSettingsScreen> activeScreen = new WeakReference<>(null);

    private final Activity activity;
    private SharedPreferences preferences;
    private LinearLayout list;
    private LinearLayout importedLayoutsContainer;
    private String pendingExportEntryName;

    private ModsSettingsScreen(Activity activity) {
        this.activity = activity;
    }

    /** Opens the Mods screen. Explicit, so it follows the package name of "Install alongside original". */
    public static Intent intent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_MODS_SETTINGS, true);
    }

    private static boolean isModsScreen(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_MODS_SETTINGS, false);
    }

    /** Called first in the host's onCreate, before super.onCreate. */
    public static void beforeCreate(Activity activity) {
        if (!isModsScreen(activity)) return;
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
        if (!isModsScreen(activity)) return false;
        ModsSettingsScreen screen = new ModsSettingsScreen(activity);
        activeScreen = new WeakReference<>(screen);
        screen.build();
        return true;
    }

    /** Called from the host activity's onActivityResult. */
    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (!isModsScreen(activity)) return;
        ModsSettingsScreen screen = activeScreen.get();
        if (screen != null && screen.activity == activity) {
            screen.handleActivityResult(requestCode, resultCode, data);
        }
    }

    private void build() {
        activity.setTitle(I18n.tr("Настройки мода", "Mod settings", "Ajustes del mod"));

        preferences = ModSettings.preferences(activity);

        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(8), 0, dp(24));

        header(I18n.tr("Визуальные эффекты", "Visual effects", "Efectos visuales"));
        toggle(I18n.tr("Радужный след свайпа", "Rainbow swipe trail", "Rastro arcoíris al deslizar"),
                I18n.tr("След свайпа переливается всеми цветами радуги.", "The swipe trail cycles through every colour of the rainbow.", "El rastro al deslizar pasa por todos los colores del arcoíris."),
                ModSettings.RAINBOW_TRAIL, ModSettings.RAINBOW_TRAIL_DEFAULT);
        View rippleOpacity = slider(I18n.tr("Прозрачность ряби под клавишами", "Key ripple opacity", "Opacidad de la onda de las teclas"), ModSettings.RIPPLE_OVER_KEYS_OPACITY,
                0, 100, 5, ModSettings.RIPPLE_OVER_KEYS_OPACITY_DEFAULT, "%d%%", 1f);
        toggle(I18n.tr("Рябь при нажатии клавиш", "Ripple on key press", "Onda al pulsar las teclas"), null,
                ModSettings.KEY_RIPPLE, ModSettings.KEY_RIPPLE_DEFAULT, rippleOpacity);
        list.addView(rippleOpacity);

        View hintOpacity = slider(I18n.tr("Прозрачность подсказок", "Hint opacity", "Opacidad de las marcas"), ModSettings.WATERMARK_OPACITY,
                1, 40, 1, ModSettings.WATERMARK_OPACITY_DEFAULT, "%d%%", 1f);
        View hintSize = slider(I18n.tr("Размер подсказок", "Hint size", "Tamaño de las marcas"), ModSettings.WATERMARK_SIZE,
                100, 800, 10, ModSettings.WATERMARK_SIZE_DEFAULT, "%.1f×", 100f);
        View hintOffsetX = slider(I18n.tr("Смещение подсказок от правого края", "Hint offset from the right edge", "Distancia de las marcas al borde derecho"), ModSettings.WATERMARK_OFFSET_X,
                -50, 80, 1, ModSettings.WATERMARK_OFFSET_X_DEFAULT, "%d%%", 1f);
        View hintOffsetY = slider(I18n.tr("Смещение подсказок от верхнего края", "Hint offset from the top edge", "Distancia de las marcas al borde superior"), ModSettings.WATERMARK_OFFSET_Y,
                -50, 80, 1, ModSettings.WATERMARK_OFFSET_Y_DEFAULT, "%d%%", 1f);
        toggle(I18n.tr("Водяные знаки подсказок", "Key hint watermarks", "Marcas de agua en las teclas"), null,
                ModSettings.WATERMARK_HINTS, ModSettings.WATERMARK_HINTS_DEFAULT,
                hintOpacity, hintSize, hintOffsetX, hintOffsetY);
        list.addView(hintOpacity);
        list.addView(hintSize);
        list.addView(hintOffsetX);
        list.addView(hintOffsetY);

        header(I18n.tr("Ввод", "Typing", "Escritura"));
        toggle(I18n.tr("Автоматическая заглавная I", "Automatic capital I", "I mayúscula automática"), null,
                ModSettings.CAPITALIZE_I, ModSettings.CAPITALIZE_I_DEFAULT);
        toggle(I18n.tr("Режим ввода двумя пальцами", "Two-thumb typing mode", "Modo de escritura con dos pulgares"), null,
                ModSettings.TWO_THUMB_MODE, ModSettings.TWO_THUMB_MODE_DEFAULT);
        if (TextEditOverlay.isPatchEnabled()) {
            toggle(I18n.tr("Панель редактирования текста", "Text editing panel", "Panel de edición de texto"),
                    I18n.tr("Свайп вниз по пробелу открывает панель курсора, выделения и буфера обмена.",
                            "Swipe down on the spacebar to open the cursor, selection, and clipboard panel.",
                            "Desliza hacia abajo en la barra espaciadora para abrir el panel de cursor, selección y portapapeles."),
                    ModSettings.TEXT_EDIT_PANEL, ModSettings.TEXT_EDIT_PANEL_DEFAULT);
        }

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
        importLayoutButton.setOnClickListener(v -> startLayoutImport());
        LinearLayout.LayoutParams importParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        importParams.setMargins(dp(16), dp(4), dp(16), dp(4));
        list.addView(importLayoutButton, importParams);

        Button exportLayoutButton = new Button(activity);
        exportLayoutButton.setText(I18n.tr("Экспортировать раскладку (.json)", "Export layout (.json)", "Exportar distribución (.json)"));
        exportLayoutButton.setOnClickListener(v -> startLayoutExport());
        LinearLayout.LayoutParams exportLayoutParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exportLayoutParams.setMargins(dp(16), dp(4), dp(16), dp(8));
        list.addView(exportLayoutButton, exportLayoutParams);

        importedLayoutsContainer = new LinearLayout(activity);
        importedLayoutsContainer.setOrientation(LinearLayout.VERTICAL);
        list.addView(importedLayoutsContainer);
        refreshImportedLayoutsList();

        header(I18n.tr("Отладка", "Debugging", "Depuración"));
        toggle(I18n.tr("Журнал отладки", "Debug log", "Registro de depuración"), null,
                ModSettings.DEBUG_LOGGING, ModSettings.DEBUG_LOGGING_DEFAULT);

        Button exportLogsButton = new Button(activity);
        exportLogsButton.setText(I18n.tr("Экспорт логов", "Export logs", "Exportar registros"));
        exportLogsButton.setOnClickListener(v -> exportLogs());
        LinearLayout.LayoutParams exportParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int exportMargin = dp(16);
        exportParams.setMargins(exportMargin, dp(8), exportMargin, dp(16));
        list.addView(exportLogsButton, exportParams);

        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        scroll.addView(list);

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
            bar.setTitle(I18n.tr("Настройки мода", "Mod settings", "Ajustes del mod"));
            bar.setDisplayHomeAsUpEnabled(true);
        }
        // The host has no up handling of its own. Set after setActionBar, which sets its own listener.
        toolbar.setNavigationOnClickListener(v -> activity.finish());
        root.requestApplyInsets();
    }

    private void header(String title) {
        TextView view = new TextView(activity);
        view.setText(title);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTextColor(themeColor(android.R.attr.colorAccent));
        view.setPadding(dp(16), dp(20), dp(16), dp(4));
        list.addView(view);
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
            row.addView(resetBtn);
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

    private void exportLogs() {
        Toast.makeText(activity, I18n.tr("Сбор логов…", "Collecting logs…", "Recopilando registros…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                File dir = activity.getExternalFilesDir(null);
                if (dir == null) dir = activity.getCacheDir();
                File logs = new File(dir, "swiftkey-logs");
                logs.mkdirs();
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                File out = new File(logs, "swiftkey-log-" + stamp + ".txt");
                Process process = new ProcessBuilder("logcat", "-d", "-t", "3000", "-v", "threadtime").start();
                try (BufferedReader input = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                     BufferedWriter writer = new BufferedWriter(new FileWriter(out))) {
                    String line;
                    while ((line = input.readLine()) != null) writer.write(line + '\n');
                }
                process.waitFor();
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

    private static void setEnabled(boolean enabled, View... views) {
        for (View view : views) setEnabledDeep(view, enabled);
    }

    private static void setEnabledDeep(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.4f);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).setEnabled(enabled);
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
