package app.agcclean.extension;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.Utils.Pref;
import com.agc.pref.ConfigLoader;
import com.agc.util.SpUtils;
import java.io.File;

/**
 * Imports Natural.agc when the camera opens and the file has changed. The app restarts itself afterwards.
 * AGC can overwrite a fresh import with its old settings before it restarts. The attempt count is kept in those settings, so an
 * import removes it. If it is still there at the next launch, the import was lost and is repeated.
 */
public final class NaturalProfile {
    private static final String FILE = "/storage/emulated/0/Download/AGC.9.6/configs/Natural.agc";
    private static final String IMPORTED = "natural_config_modified";
    private static final String ATTEMPTS = "natural_import_attempts";
    private static final int MOST_ATTEMPTS = 3;

    public static void onCameraOpened(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> importIfChanged(activity));
    }

    private static void importIfChanged(Context context) {
        File file = new File(FILE);
        if (!file.canRead()) return;
        String modified = String.valueOf(file.lastModified());
        SpUtils imports = SpUtils.getInstace(context);
        var settings = Pref.getAppSharedPreferences();
        int attempts = 0;
        if (modified.equals(imports.getString(IMPORTED, ""))) {
            attempts = settings.getInt(ATTEMPTS, 0);
            if (attempts == 0 || attempts >= MOST_ATTEMPTS) return;
        }
        imports.save(IMPORTED, modified);
        settings.edit().putInt(ATTEMPTS, attempts + 1).commit();
        ConfigLoader.importConfig(context, FILE);
    }
}
