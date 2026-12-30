package app.morphe.extension.newx.featureswitches;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.crimera.settings.SettingsActionHandler;

public final class FeatureSwitchImportExport {
    private static final int IMPORT_REQUEST_CODE = 0x5046;
    private static final int EXPORT_REQUEST_CODE = 0x5056;
    private static final int MAX_IMPORT_BYTES = 1024 * 1024;
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "NewXFeatureSwitchIo");
        thread.setDaemon(true);
        return thread;
    });
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private FeatureSwitchImportExport() {
    }

    public static final class ImportAction implements SettingsActionHandler {
        @Override
        public void run(Activity activity) {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            try {
                activity.startActivityForResult(intent, IMPORT_REQUEST_CODE);
            } catch (ActivityNotFoundException exception) {
                NewXLogger.printException(() -> "No document picker available for feature switch import", exception);
                Utils.showToastShort(str("piko_newx_feature_switch_file_picker_unavailable"));
            }
        }
    }

    public static final class ExportAction implements SettingsActionHandler {
        @Override
        public void run(Activity activity) {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, exportFileName());
            try {
                activity.startActivityForResult(intent, EXPORT_REQUEST_CODE);
            } catch (ActivityNotFoundException exception) {
                NewXLogger.printException(() -> "No document picker available for feature switch export", exception);
                Utils.showToastShort(str("piko_newx_feature_switch_file_picker_unavailable"));
            }
        }
    }

    public static boolean handleActivityResult(
            Activity activity,
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        if (requestCode != IMPORT_REQUEST_CODE && requestCode != EXPORT_REQUEST_CODE) return false;
        if (resultCode != Activity.RESULT_OK) return true;

        Uri uri = data == null ? null : data.getData();
        if (uri == null) {
            Utils.showToastShort(str("piko_newx_feature_switch_file_not_selected"));
            return true;
        }

        if (requestCode == IMPORT_REQUEST_CODE) {
            importOverrides(activity, uri);
            return true;
        }

        exportOverrides(activity, uri);
        return true;
    }

    private static void importOverrides(Activity activity, Uri uri) {
        ContentResolver resolver = activity.getApplicationContext().getContentResolver();
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        IO_EXECUTOR.execute(() -> {
            try (InputStream input = resolver.openInputStream(uri)) {
                if (input == null) throw new IOException("Could not open feature switch import");
                FeatureSwitchStore.shared().importOverrides(readUtf8(input));
                MAIN_HANDLER.post(() -> {
                    Utils.showToastShort(str("piko_newx_feature_switch_import_success"));
                    Activity current = activityRef.get();
                    if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                        showRestartPrompt(current);
                    }
                });
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to import NewX feature switches", exception);
                MAIN_HANDLER.post(() -> Utils.showToastShort(str("piko_newx_feature_switch_import_failed")));
            }
        });
    }

    private static void exportOverrides(Activity activity, Uri uri) {
        ContentResolver resolver = activity.getApplicationContext().getContentResolver();
        IO_EXECUTOR.execute(() -> {
            try (OutputStream output = resolver.openOutputStream(uri, "wt")) {
                if (output == null) throw new IOException("Could not open feature switch export");
                String serialized = new JSONObject(
                        FeatureSwitchStore.shared().exportOverrides()
                ).toString(2);
                output.write(serialized.getBytes(StandardCharsets.UTF_8));
                output.flush();
                MAIN_HANDLER.post(() -> Utils.showToastShort(str("piko_newx_feature_switch_export_success")));
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to export NewX feature switches", exception);
                MAIN_HANDLER.post(() -> Utils.showToastShort(str("piko_newx_feature_switch_export_failed")));
            }
        });
    }

    private static void showRestartPrompt(Activity activity) {
        try {
            DialogView dialog = new DialogView(activity)
                    .setTitle(str("piko_newx_restart_title"))
                    .setSubtitle(str("piko_newx_restart_summary"));
            dialog.getDialog().setCanceledOnTouchOutside(true);

            ButtonView cancel = new ButtonView(
                    activity,
                    ButtonView.ButtonStyle.TEXT,
                    str("piko_newx_settings_cancel")
            );
            cancel.setOnClickListener(ignored -> dialog.dismiss());

            ButtonView restart = new ButtonView(
                    activity,
                    ButtonView.ButtonStyle.TEXT,
                    str("piko_newx_restart_now")
            );
            restart.setOnClickListener(ignored -> {
                dialog.dismiss();
                Utils.restartApp(activity);
            });

            dialog.addButton(cancel).addButton(restart).show();
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to show restart dialog after feature switch import", exception);
        }
    }

    private static String readUtf8(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int totalBytes = 0;
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            totalBytes += bytesRead;
            if (totalBytes > MAX_IMPORT_BYTES) {
                throw new IOException("Feature switch import is too large");
            }
            output.write(buffer, 0, bytesRead);
        }
        return output.toString(StandardCharsets.UTF_8.name());
    }

    private static String exportFileName() {
        String timestamp = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.US).format(new Date());
        return "piko_newx_feature_switches_" + timestamp + ".json";
    }
}
