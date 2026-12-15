package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import app.morphe.extension.shared.Logger;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Starts and withdraws uploads using Photos' own "Back up now" scheduler (StartBackgroundUpload /
 * CancelBackgroundUpload) with {@code MANUAL_BACKUP} priority. This works even when account
 * auto-backup is off and without adding the export folder to auto-backup.
 * <p>
 * Active request batches are capped via {@link #MAX_ACTIVE_WINDOW} (200) to avoid saturating
 * Photos' database connection pool during multi-thousand-item Safe Offload runs.
 */
public final class ManualBackupScheduler {

    public static final int MAX_ACTIVE_WINDOW = 200;
    private static final int BATCH_SIZE = 100;
    private static final int UNSET_OPTION_BITS = (~(1 | 2)) & 0x3F;

    private ManualBackupScheduler() {}

    public static boolean isAvailable() {
        return !ToolkitBindings.getUploadSchedulerClass().isEmpty()
                && !ToolkitBindings.getUploadScheduleMethod().isEmpty()
                && !ToolkitBindings.getUploadOptionsClass().isEmpty()
                && !ToolkitBindings.getUploadAttributionClass().isEmpty()
                && !ToolkitBindings.getDedupKeyClass().isEmpty()
                && !ToolkitBindings.getDedupKeyFactoryMethod().isEmpty();
    }

    /**
     * Enqueues at most {@code remainingWindowCapacity} unique dedup keys for manual backup.
     * Returns the subset of keys actually submitted.
     */
    public static List<String> startWindowed(Context context, int accountId,
                                             Collection<String> dedupKeys, int alreadyActiveCount) {
        if (context == null || accountId < 0 || dedupKeys == null || dedupKeys.isEmpty() || !isAvailable()) {
            return Collections.emptyList();
        }
        int budget = Math.max(0, MAX_ACTIVE_WINDOW - Math.max(0, alreadyActiveCount));
        if (budget == 0) {
            return Collections.emptyList();
        }
        List<String> toSend = new ArrayList<>(Math.min(budget, dedupKeys.size()));
        for (String dk : dedupKeys) {
            if (dk != null && !dk.isEmpty()) {
                toSend.add(dk);
                if (toSend.size() >= budget) break;
            }
        }
        if (toSend.isEmpty()) return Collections.emptyList();
        return start(context, accountId, toSend) ? toSend : Collections.emptyList();
    }

    public static boolean start(Context context, int accountId, Collection<String> dedupKeys) {
        if (context == null || accountId < 0 || dedupKeys == null || dedupKeys.isEmpty() || !isAvailable()) {
            return false;
        }
        try {
            Class<?> schedulerClass = Class.forName(ToolkitBindings.getUploadSchedulerClass());
            Object scheduler = StorageScanner.getServiceLocator(context, schedulerClass);
            if (scheduler == null) {
                Logger.printInfo(() -> "ManualBackupScheduler: upload scheduler service not found");
                return false;
            }
            Class<?> optionsClass = Class.forName(ToolkitBindings.getUploadOptionsClass());
            Method scheduleMethod = schedulerClass.getMethod(
                    ToolkitBindings.getUploadScheduleMethod(),
                    int.class, Collection.class, optionsClass);
            Object options = buildManualOptions(optionsClass);
            Method toDedupKey = Class.forName(ToolkitBindings.getDedupKeyClass())
                    .getDeclaredMethod(ToolkitBindings.getDedupKeyFactoryMethod(), String.class);
            toDedupKey.setAccessible(true);

            List<String> all = new ArrayList<>(dedupKeys);
            for (int i = 0; i < all.size(); i += BATCH_SIZE) {
                List<String> chunk = all.subList(i, Math.min(i + BATCH_SIZE, all.size()));
                List<Object> wrappedKeys = new ArrayList<>(chunk.size());
                for (String dk : chunk) {
                    if (dk != null && !dk.isEmpty()) {
                        wrappedKeys.add(toDedupKey.invoke(null, dk));
                    }
                }
                if (!wrappedKeys.isEmpty()) {
                    scheduleMethod.invoke(scheduler, accountId, wrappedKeys, options);
                }
            }
            Logger.printInfo(() -> "ManualBackupScheduler: started manual backup for " + all.size() + " items");
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "ManualBackupScheduler: failed to start manual backup", t);
            return false;
        }
    }

    public static boolean cancel(Context context, int accountId, Collection<String> dedupKeys) {
        if (context == null || accountId < 0 || dedupKeys == null || dedupKeys.isEmpty()
                || ToolkitBindings.getUploadSchedulerClass().isEmpty()
                || ToolkitBindings.getUploadCancelMethod().isEmpty()
                || ToolkitBindings.getUploadCancellationClass().isEmpty()) {
            return false;
        }
        try {
            Class<?> schedulerClass = Class.forName(ToolkitBindings.getUploadSchedulerClass());
            Object scheduler = StorageScanner.getServiceLocator(context, schedulerClass);
            if (scheduler == null) return false;
            Class<?> cancelClass = Class.forName(ToolkitBindings.getUploadCancellationClass());
            Object cancelledByUser = enumConstant(cancelClass, "CANCELLED_BY_USER");
            Method cancelMethod = schedulerClass.getMethod(
                    ToolkitBindings.getUploadCancelMethod(),
                    int.class, Collection.class, boolean.class, cancelClass);
            List<String> all = new ArrayList<>(dedupKeys);
            for (int i = 0; i < all.size(); i += BATCH_SIZE) {
                List<String> chunk = all.subList(i, Math.min(i + BATCH_SIZE, all.size()));
                cancelMethod.invoke(scheduler, accountId, new ArrayList<>(chunk), false, cancelledByUser);
            }
            Logger.printInfo(() -> "ManualBackupScheduler: withdrew " + all.size() + " upload requests");
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "ManualBackupScheduler: failed to withdraw upload requests", t);
            return false;
        }
    }

    private static Object buildManualOptions(Class<?> optionsClass) throws Exception {
        Class<?> attrClass = Class.forName(ToolkitBindings.getUploadAttributionClass());
        Constructor<?> ctor = optionsClass.getDeclaredConstructor(
                attrClass, boolean.class, boolean.class, int.class, boolean.class, boolean.class, int.class);
        ctor.setAccessible(true);
        Object manualBackup = enumConstant(attrClass, "MANUAL_BACKUP");
        return ctor.newInstance(manualBackup, false, false, 0, false, false, UNSET_OPTION_BITS);
    }

    private static Object enumConstant(Class<?> enumClass, String name) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants != null) {
            for (Object c : constants) {
                if (c instanceof Enum<?> && name.equals(((Enum<?>) c).name())) {
                    return c;
                }
            }
        }
        throw new IllegalStateException("Enum constant not found: " + enumClass.getName() + "." + name);
    }
}
