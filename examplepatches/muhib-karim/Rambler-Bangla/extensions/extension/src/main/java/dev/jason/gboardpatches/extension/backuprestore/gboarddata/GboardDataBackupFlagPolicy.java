package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import java.util.*;

/** Forces Gboard backup provider flags on so every provider is included in backup/restore. */
public final class GboardDataBackupFlagPolicy {
    public static final String DELIGHT5_BACKUP_FLAG = "enable_backup_delight5_personalized_data";
    public static final String HMM_BACKUP_FLAG = "enable_hmm_user_history_backup";
    public static final String IMAGE_FILE_BACKUP_FLAG = "enable_image_file_database_backup";
    private static final Set<String> FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            DELIGHT5_BACKUP_FLAG, HMM_BACKUP_FLAG, IMAGE_FILE_BACKUP_FLAG)));

    private GboardDataBackupFlagPolicy() { }
    public static boolean isTargetFlagName(String flagName) { return flagName != null && FLAGS.contains(flagName); }
    public static Object apply(String flagName, Object currentResult) {
        return isTargetFlagName(flagName) && currentResult instanceof Boolean ? Boolean.TRUE : currentResult;
    }
}
