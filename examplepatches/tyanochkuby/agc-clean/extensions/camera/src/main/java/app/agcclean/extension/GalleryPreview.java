package app.agcclean.extension;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;

/** Tells the gallery which app to ask for the preview of a photo that is still being processed. */
public final class GalleryPreview {
    /** The authority of this app's preview provider. It starts with the package name, like the provider in the manifest. */
    public static String authority() {
        return Application.getProcessName().split(":")[0] + ".specialtypes.SpecialTypesProvider";
    }

    /** Called while another app asks for a preview. Apps with this permission can also read the finished photo. */
    public static boolean callerMayReadPhotos(Context context) {
        return context.checkCallingPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
    }
}
