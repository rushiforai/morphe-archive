// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookTrustedSelf.java
// Java / Android API 26+ / Own-UID TrustedApp family check helper for re-signed builds
// GPL-3.0 upstream credit: Just-a-lurker/facebook-morphe-patches@603ab8d5

package app.zaxor.extension.facebook;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lets Meta-family {@code TrustedApp} checks accept this re-signed Facebook build itself
 * (already verified to match {@code Process.myUid()} in bytecode) without weakening checks
 * against third-party apps. Fails closed ({@code false}).
 */
@SuppressWarnings("unused")
public final class FacebookTrustedSelf {

    private FacebookTrustedSelf() {
    }

    public static boolean isTrustedSelf(
            Set<?> allPackageCerts,
            Map<?, ?> perPackageCerts,
            List<?> packageNames,
            Set<?> familyCerts
    ) {
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.FIX_INTERNAL_LINKS)) {
            return false;
        }
        try {
            if (familyCerts == null || familyCerts.isEmpty()) {
                return false;
            }
            if (allPackageCerts != null && !allPackageCerts.isEmpty()) {
                for (Object cert : allPackageCerts) {
                    if (cert != null && familyCerts.contains(cert)) {
                        FacebookLogger.recordHit("fix_internal_links");
                        return true;
                    }
                }
            }
            if (perPackageCerts != null && !perPackageCerts.isEmpty()
                    && packageNames != null && !packageNames.isEmpty()) {
                for (Map.Entry<?, ?> entry : perPackageCerts.entrySet()) {
                    Object certKey = entry.getKey();
                    if (certKey == null || !familyCerts.contains(certKey)) {
                        continue;
                    }
                    Object allowed = entry.getValue();
                    if (!(allowed instanceof Set)) {
                        continue;
                    }
                    Set<?> allowedPackages = (Set<?>) allowed;
                    for (Object pkg : packageNames) {
                        if (pkg != null && allowedPackages.contains(pkg)) {
                            FacebookLogger.recordHit("fix_internal_links");
                            return true;
                        }
                    }
                }
            }
            return false;
        } catch (Throwable failure) {
            FacebookLogger.e("FacebookTrustedSelf.isTrustedSelf failed", failure);
            return false;
        }
    }
}
