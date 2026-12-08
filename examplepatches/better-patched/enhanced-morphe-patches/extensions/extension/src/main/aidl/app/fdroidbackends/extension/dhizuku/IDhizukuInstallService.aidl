package app.fdroidbackends.extension.dhizuku;

import android.content.IntentSender;
import android.os.ParcelFileDescriptor;

interface IDhizukuInstallService {
    String installApk(in ParcelFileDescriptor apkFd, long size, String ownerPackage, in IntentSender statusSender);
}
