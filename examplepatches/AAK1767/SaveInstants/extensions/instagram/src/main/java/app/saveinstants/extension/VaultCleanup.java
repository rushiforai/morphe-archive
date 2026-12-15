package app.saveinstants.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.text.format.Formatter;

import java.util.concurrent.TimeUnit;
import java.util.function.ToIntFunction;

final class VaultCleanup {
    private static final String[] LIMITS = {"100", "250", "500", "1000", "2000"};

    private VaultCleanup() {}

    static void open(Context context, Runnable refresh) {
        Context application = context.getApplicationContext();
        if (!Utils.runOnBackgroundThread(() -> {
            try {
                long bytes = InstantsVault.Database.get(application).offlineBytes();
                Utils.runOnMainThread(() -> show(context, bytes, refresh));
            } catch (RuntimeException failure) {
                Logger.printException(() -> "Save Instants: could not read offline storage", failure);
                Utils.showToastShort(L10n.t("Couldn't read offline storage"));
            }
        })) Utils.showToastShort(L10n.t("Couldn't read offline storage"));
    }

    private static void show(Context context, long bytes, Runnable refresh) {
        String usage = String.format(L10n.t("%1$s used of %2$s"), Formatter.formatFileSize(context, bytes),
                Formatter.formatFileSize(context, VaultMedia.limitBytes()));
        String[] actions = {
                L10n.t("Change offline storage limit"),
                L10n.t("Trim unstarred offline copies to the limit"),
                L10n.t("Delete unstarred Instants older than 30 days"),
                L10n.t("Delete unstarred Instants older than 90 days"),
                L10n.t("Clear entire vault")
        };
        new AlertDialog.Builder(context)
                .setTitle(usage)
                .setItems(actions, (dialog, index) -> {
                    switch (index) {
                        case 0: chooseLimit(context, refresh); break;
                        case 1: confirmTrim(context, refresh); break;
                        case 2: confirmAge(context, 30, refresh); break;
                        case 3: confirmAge(context, 90, refresh); break;
                        case 4: confirmClear(context, refresh); break;
                        default: break;
                    }
                })
                .setNegativeButton(L10n.t("Close"), null)
                .show();
    }

    private static void chooseLimit(Context context, Runnable refresh) {
        String[] labels = new String[LIMITS.length];
        int selected = -1;
        String current = Settings.OFFLINE_LIMIT_MIB.get();
        for (int index = 0; index < LIMITS.length; index++) {
            labels[index] = Formatter.formatFileSize(context, Long.parseLong(LIMITS[index]) * VaultMedia.MIB);
            if (LIMITS[index].equals(current)) selected = index;
        }
        new AlertDialog.Builder(context)
                .setTitle(L10n.t("Offline storage limit"))
                .setSingleChoiceItems(labels, selected, (dialog, index) -> {
                    Settings.OFFLINE_LIMIT_MIB.save(LIMITS[index]);
                    dialog.dismiss();
                    open(context, refresh);
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
    }

    private static void confirmTrim(Context context, Runnable refresh) {
        InstantsVaultPage.confirm(context, L10n.t("Trim offline storage"),
                L10n.t("Remove the oldest unstarred offline copies until storage is within the limit. Their vault entries stay."),
                L10n.t("Trim"), () -> change(context, db -> db.trimOffline(VaultMedia.limitBytes()),
                        "%d offline copies removed", refresh));
    }

    private static void confirmAge(Context context, int days, Runnable refresh) {
        InstantsVaultPage.confirm(context, L10n.t("Delete older Instants"),
                String.format(L10n.t("Delete unstarred Instants captured more than %d days ago and their offline copies?"), days),
                L10n.t("Delete"), () -> change(context, db -> db.deleteOlderThan(
                        System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days)), "%d Instants deleted", refresh));
    }

    private static void confirmClear(Context context, Runnable refresh) {
        InstantsVaultPage.confirm(context, L10n.t("Clear entire vault"),
                L10n.t("Delete all vault entries and their offline copies, including favorites?"),
                L10n.t("Clear vault"), () -> change(context, InstantsVault.Database::clearAll,
                        "%d Instants deleted", refresh));
    }

    private static void change(Context context, ToIntFunction<InstantsVault.Database> operation,
            String summary, Runnable refresh) {
        Context application = context.getApplicationContext();
        if (!Utils.runOnBackgroundThread(() -> {
            try {
                int count = operation.applyAsInt(InstantsVault.Database.get(application));
                InstantsVaultPage.forgetPictures();
                Utils.showToastShort(String.format(L10n.t(summary), count));
                Utils.runOnMainThread(refresh);
            } catch (RuntimeException failure) {
                Logger.printException(() -> "Save Instants: could not clean up the vault", failure);
                Utils.showToastShort(L10n.t("Couldn't clean up the vault"));
            }
        })) Utils.showToastShort(L10n.t("Couldn't start vault cleanup"));
    }
}
