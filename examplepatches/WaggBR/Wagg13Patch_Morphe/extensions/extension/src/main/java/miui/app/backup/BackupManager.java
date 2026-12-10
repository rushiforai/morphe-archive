package miui.app.backup;

import android.content.Context;

public class BackupManager {
    private static final BackupManager INSTANCE = new BackupManager();

    public static BackupManager getBackupManager(Context context) {
        return INSTANCE;
    }

    public void setIsNeedBeKilled(boolean needBeKilled) {}
}
