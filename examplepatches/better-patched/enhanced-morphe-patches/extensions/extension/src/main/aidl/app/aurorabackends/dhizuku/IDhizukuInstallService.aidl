package app.aurorabackends.dhizuku;

import android.content.IntentSender;
import android.os.ParcelFileDescriptor;

interface IDhizukuInstallService {
    String createSession(long totalSize, String appPackageName, String ownerPackage, out int[] sessionIdOut);
    String writeApk(int sessionId, in ParcelFileDescriptor pfd, String splitName, long sizeBytes, String ownerPackage);
    String commitSession(int sessionId, String ownerPackage, in IntentSender statusSender);
    void abandonSession(int sessionId, String ownerPackage);
}
