package app.morphe.extension.newx.updates;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.widget.Toast;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.StringRef;

/** Receives {@link PackageInstaller} session callbacks and launches user confirmation prompts. */
public final class AppUpdateInstallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        String message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirmIntent = extractConfirmIntent(intent);
            if (confirmIntent == null) {
                AppUpdateManager.getInstance().onInstallResult(
                        false,
                        strOrFallback("piko_newx_app_updates_install_failed", "Could not open system installer")
                );
                return;
            }
            confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                context.startActivity(confirmIntent);
            } catch (Throwable t) {
                NewXLogger.printException(() -> "Failed to launch PackageInstaller confirmation", t);
                AppUpdateManager.getInstance().onInstallResult(
                        false,
                        strOrFallback("piko_newx_app_updates_install_failed", "Could not open system installer")
                );
            }
            return;
        }

        AppUpdateManager.getInstance().cleanupPendingFile(context);
        if (status == PackageInstaller.STATUS_SUCCESS) {
            String successMsg = strOrFallback("piko_newx_app_updates_install_success", "X Enhanced updated");
            AppUpdateManager.getInstance().onInstallResult(true, null);
            Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show();
            return;
        }

        if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
            AppUpdateManager.getInstance().onInstallResult(
                    false,
                    strOrFallback("piko_newx_app_updates_install_cancelled", "Update cancelled")
            );
            return;
        }

        if (status == PackageInstaller.STATUS_FAILURE_CONFLICT
                || status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE) {
            AppUpdateManager.getInstance().onInstallResult(
                    false,
                    strOrFallback(
                            "piko_newx_app_updates_install_conflict",
                            "Signature conflict: back up settings and uninstall your previous build once to switch to auto-updating X Enhanced."
                    )
            );
            return;
        }

        String fallback = strOrFallback("piko_newx_app_updates_install_failed", "Install failed");
        String detail = (message != null && !message.trim().isEmpty())
                ? fallback + ": " + message.trim()
                : fallback;
        AppUpdateManager.getInstance().onInstallResult(false, detail);
    }

    @SuppressWarnings("deprecation")
    private static Intent extractConfirmIntent(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
        }
        return intent.getParcelableExtra(Intent.EXTRA_INTENT);
    }

    private static String strOrFallback(String key, String fallback) {
        try {
            String value = StringRef.str(key);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
