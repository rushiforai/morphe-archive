import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingsBackup;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramStrings;
import java.lang.ref.WeakReference;
import org.telegram.ui.ActionBar.e;

/**
 * Coordinates JSON settings export, sharing, and import dialogs outside
 * VibeGramSettingsGroupScreen, keeping fragment references weak to avoid leaks.
 */
final class VibeGramBackupCoordinator implements VibeGramSettingsRegistry.BackupActionHandler {
    static final int REQ_EXPORT_JSON = 916001;
    static final int REQ_IMPORT_JSON = 916002;

    private final WeakReference<e> fragmentRef;
    private final Runnable refreshCallback;

    VibeGramBackupCoordinator(e fragment, Runnable refreshCallback) {
        this.fragmentRef = new WeakReference<e>(fragment);
        this.refreshCallback = refreshCallback;
    }

    @Override
    public void onExportRequested(final Context context, final Runnable refreshList) {
        e fragment = fragmentRef.get();
        Activity activity = fragment != null ? fragment.getParentActivity() : null;
        if (activity == null) {
            performSaveToFolder(context, refreshList);
            return;
        }
        CharSequence[] options = new CharSequence[] {
                VibeGramStrings.pick(
                        "Сохранить в Download/Telegram/VibeGram/config",
                        "Save to Download/Telegram/VibeGram/config"
                ),
                VibeGramStrings.pick("Поделиться файлом", "Share file")
        };
        VibeGramDialogs.showChoiceList(
                activity,
                VibeGramStrings.pick("Экспорт настроек (JSON)", "Export settings (JSON)"),
                options,
                new VibeGramDialogs.ChoiceCallback() {
                    @Override
                    public void onSelected(int index) {
                        if (index == 0) {
                            performSaveToFolder(context, refreshList);
                        } else if (index == 1) {
                            onShareRequested(context, refreshList);
                        }
                    }
                }
        );
    }

    @Override
    public void onShareRequested(Context context, Runnable refreshList) {
        Context target = resolveContext(context);
        if (target == null) {
            return;
        }
        String fileName = VibeGramSettingsBackup.buildSuggestedFileName();
        Uri tempUri = VibeGramSettingsBackup.createShareableTempUri(target, fileName);
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            if (tempUri != null) {
                send.setType("application/json");
                send.putExtra(Intent.EXTRA_STREAM, tempUri);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                String json = VibeGramSettingsBackup.exportToJson(target);
                if (json == null) {
                    showToast(target, VibeGramStrings.pick(
                            "Ошибка экспорта настроек",
                            "Failed to export settings"
                    ));
                    return;
                }
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, json);
            }
            send.putExtra(Intent.EXTRA_SUBJECT, fileName);
            Intent chooser = Intent.createChooser(
                    send,
                    VibeGramStrings.pick("Поделиться настройками", "Share settings")
            );
            e fragment = fragmentRef.get();
            Activity activity = fragment != null ? fragment.getParentActivity() : null;
            if (activity != null) {
                activity.startActivity(chooser);
            } else {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                target.startActivity(chooser);
            }
            if (refreshList != null) {
                refreshList.run();
            }
        } catch (Throwable t) {
            VibeGramLog.warn("backup.share", t);
            showToast(target, VibeGramStrings.pick(
                    "Не удалось поделиться файлом",
                    "Failed to share settings"
            ));
        }
    }

    @Override
    public void onImportRequested(Context context, Runnable refreshList) {
        e fragment = fragmentRef.get();
        if (fragment == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] { "application/json", "text/plain" });
            fragment.startActivityForResult(intent, REQ_IMPORT_JSON);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.launchImport", t);
            showToast(resolveContext(context), VibeGramStrings.pick(
                    "Не удалось открыть выбор файла",
                    "Failed to open file picker"
            ));
        }
    }

    void handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final Context context = resolveContext(null);
        Uri uri = data.getData();
        if (context == null || uri == null) {
            return;
        }
        if (requestCode == REQ_EXPORT_JSON) {
            boolean ok = VibeGramSettingsBackup.writeToUri(context, uri);
            if (ok && refreshCallback != null) {
                refreshCallback.run();
            }
            showToast(context, ok
                    ? VibeGramStrings.pick("Настройки экспортированы", "Settings exported")
                    : VibeGramStrings.pick("Ошибка экспорта настроек", "Failed to export settings"));
            return;
        }
        if (requestCode == REQ_IMPORT_JSON) {
            final VibeGramSettingsBackup.ParsedBackup parsed =
                    VibeGramSettingsBackup.readFromUri(context, uri);
            if (!parsed.isOk()) {
                showToast(context, formatParseError(parsed.error));
                return;
            }
            final Runnable applyAction = new Runnable() {
                @Override
                public void run() {
                    VibeGramSettingsBackup.applyBackup(context, parsed);
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                    showToast(context, VibeGramStrings.pick(
                            "Настройки импортированы",
                            "Settings imported"
                    ));
                }
            };
            e fragment = fragmentRef.get();
            Activity activity = fragment != null ? fragment.getParentActivity() : null;
            if (activity != null) {
                int count = parsed.settings.size();
                String message = VibeGramStrings.pick(
                        "Импортировать параметров: " + count + "?",
                        "Import " + count + " settings?"
                );
                if (parsed.skippedCount > 0) {
                    message += "\n" + VibeGramStrings.pick(
                            "Пропущено неизвестных/некорректных полей: " + parsed.skippedCount,
                            "Skipped unknown/invalid entries: " + parsed.skippedCount
                    );
                }
                VibeGramDialogs.showConfirm(
                        activity,
                        VibeGramStrings.pick("Импорт настроек", "Import settings"),
                        message,
                        VibeGramStrings.pick("Импортировать", "Import"),
                        VibeGramStrings.pick("Отмена", "Cancel"),
                        applyAction
                );
            } else {
                applyAction.run();
            }
        }
    }

    private void performSaveToFolder(Context context, Runnable refreshList) {
        Context target = resolveContext(context);
        if (target == null) {
            return;
        }
        String fileName = VibeGramSettingsBackup.buildSuggestedFileName();
        Uri saved = VibeGramSettingsBackup.saveToPublicConfigFolder(target, fileName);
        if (saved != null) {
            if (refreshList != null) {
                refreshList.run();
            }
            String fullPath = VibeGramSettingsBackup.CONFIG_RELATIVE_DIR + "/" + fileName;
            e fragment = fragmentRef.get();
            Activity activity = fragment != null ? fragment.getParentActivity() : null;
            if (activity != null) {
                VibeGramDialogs.showConfirm(
                        activity,
                        VibeGramStrings.pick("Настройки сохранены", "Settings saved"),
                        fullPath,
                        "OK",
                        VibeGramStrings.pick("Закрыть", "Close"),
                        null
                );
            } else {
                showToast(target, fullPath);
            }
            return;
        }
        e fragment = fragmentRef.get();
        if (fragment == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            fragment.startActivityForResult(intent, REQ_EXPORT_JSON);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.launchExport", t);
            showToast(target, VibeGramStrings.pick(
                    "Не удалось открыть выбор файла",
                    "Failed to open file picker"
            ));
        }
    }

    private static String formatParseError(VibeGramSettingsBackup.ParseError error) {
        if (error == VibeGramSettingsBackup.ParseError.UNSUPPORTED_VERSION) {
            return VibeGramStrings.pick(
                    "Файл от более новой версии VibeGram",
                    "File is from a newer VibeGram version"
            );
        }
        if (error == VibeGramSettingsBackup.ParseError.TOO_LARGE) {
            return VibeGramStrings.pick(
                    "Файл слишком большой (макс. 256 КБ)",
                    "File is too large (max 256 KB)"
            );
        }
        if (error == VibeGramSettingsBackup.ParseError.NO_VALID_SETTINGS) {
            return VibeGramStrings.pick(
                    "В файле нет подходящих настроек VibeGram",
                    "No valid VibeGram settings found in file"
            );
        }
        return VibeGramStrings.pick(
                "Неподдерживаемый или повреждённый файл",
                "Unsupported or corrupted file"
        );
    }

    private Context resolveContext(Context fallback) {
        e fragment = fragmentRef.get();
        if (fragment != null) {
            Context ctx = fragment.getContext();
            if (ctx != null) {
                return ctx;
            }
            Activity act = fragment.getParentActivity();
            if (act != null) {
                return act;
            }
        }
        return fallback;
    }

    private static void showToast(Context ctx, String message) {
        if (ctx != null && message != null) {
            try {
                Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
            } catch (Throwable t) {
                VibeGramLog.warn("backup.toast", t);
            }
        }
    }
}
