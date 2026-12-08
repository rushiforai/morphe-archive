package app.fdroidbackends.extension.shizuku;

import android.os.ParcelFileDescriptor;

interface IShizukuInstallService {
    String installFromDescriptor(in ParcelFileDescriptor pfd, long size, String installerPackage);
    void destroy();
}
