package app.fbpatches.extension.facebook.coexist;

import android.util.Log;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lets Meta-family trust checks accept this re-signed Facebook build itself without weakening
 * checks against third-party apps.
 */
@SuppressWarnings("unused")
public final class TrustedAppSelf {
    private static final String TAG = "FbPatches";

    private TrustedAppSelf() {
    }

    /**
     * Returns true when this TrustedApp configuration already trusts Meta's family certificates
     * (either for all packages or for one of {@code packageNames}), so the caller (already checked
     * to match {@code Process.myUid()}) should be trusted despite re-signing. Fails open (false).
     */
    public static boolean isTrustedSelf(
            Set<?> allPackageCerts,
            Map<?, ?> perPackageCerts,
            List<?> packageNames,
            Set<?> familyCerts
    ) {
        try {
            if (familyCerts == null || familyCerts.isEmpty()) return false;
            if (allPackageCerts != null && !allPackageCerts.isEmpty()) {
                for (Object cert : allPackageCerts) {
                    if (familyCerts.contains(cert)) return true;
                }
            }
            if (perPackageCerts != null && !perPackageCerts.isEmpty()
                    && packageNames != null && !packageNames.isEmpty()) {
                for (Map.Entry<?, ?> entry : perPackageCerts.entrySet()) {
                    if (!familyCerts.contains(entry.getKey())) continue;
                    Object allowed = entry.getValue();
                    if (!(allowed instanceof Set)) continue;
                    Set<?> allowedPackages = (Set<?>) allowed;
                    for (Object pkg : packageNames) {
                        if (allowedPackages.contains(pkg)) return true;
                    }
                }
            }
            return false;
        } catch (Throwable failure) {
            Log.w(TAG, "TrustedAppSelf.isTrustedSelf failed", failure);
            return false;
        }
    }
}
