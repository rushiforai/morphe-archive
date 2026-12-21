package app.morphe.extension.swiftbackup;

import android.util.Log;

import java.lang.reflect.Method;

/**
 * Swift Backup finds the Wi-Fi backup through cloud metadata (users/uid/cloud_v1/dir/wifi). When that entry is
 * missing or has no file id, as after a reinstall or with metadata kept locally, it reports "No backup in cloud"
 * although wifi_networks.wfi exists in the connected cloud. The patch passes every result of the native lookup
 * through here; a result without a file id is replaced with the file found in the cloud, and that is cached.
 */
public final class WifiFallback {
    private static final String TAG = "MorpheWifiFallback";
    private static final String DETAILS = "org.swiftapps.swiftbackup.model.firebase.WifiCloudDetails";

    private WifiFallback() {}

    public static Object resolve(Object details) {
        try {
            if (hasFileId(details)) return details;
            Object[] file = AppBridge.cloudWifiFile();
            if (file == null || !(file[0] instanceof String) || ((String) file[0]).isEmpty()) return details;
            Long size = file[1] instanceof Long ? (Long) file[1] : null;
            Object found = Class.forName(DETAILS)
                    .getConstructor(String.class, Long.class, Integer.class)
                    .newInstance(file[0], size, null);
            // Cache so later lookups are immediate; the lookup result itself does not depend on this write.
            try {
                AppBridge.cacheWifiDetails(found);
            } catch (Throwable t) {
                Log.w(TAG, "Could not cache Wi-Fi backup details", t);
            }
            return found;
        } catch (Throwable t) {
            Log.w(TAG, "Cloud Wi-Fi backup discovery failed", t);
            return details;
        }
    }

    private static boolean hasFileId(Object details) throws Exception {
        if (details == null) return false;
        Method getter = details.getClass().getMethod("getDriveId");
        Object id = getter.invoke(details);
        return id instanceof String && !((String) id).isEmpty();
    }
}
