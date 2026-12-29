package app.template.extension.shared.updates;

import android.content.pm.PackageInfo;
import android.os.Build;

/**
 * Runtime half of the universal "Block Play Store updates" patch.
 *
 * The manifest {@code android:versionCode} is raised to {@link Integer#MAX_VALUE} so the
 * Play Store treats the installed build as newer than any store release and stops offering
 * updates. In-app version checks read the manifest value through {@link PackageInfo}; these
 * entry points swap the original version code back in so update/version dialogs and feature
 * gates keep working.
 *
 * {@link #originalVersionCode()} is a patch-time placeholder: the bytecode patch rewrites its
 * body to return the version code that was in the manifest before it was raised.
 */
@SuppressWarnings("unused")
public final class PlayStoreUpdatesPatch {

    private static final long LOWER_32_BITS = 0x00000000FFFFFFFFL;

    private PlayStoreUpdatesPatch() {
    }

    private static int originalVersionCode() {
        return 0; // Replaced at patch time with the original manifest version code.
    }

    /** Injection point for {@code PackageInfo.versionCode} field reads. */
    public static int getVersionCode(PackageInfo info) {
        return resolveVersionCode(info.versionCode, originalVersionCode());
    }

    /** Injection point for {@code PackageInfo.getLongVersionCode()} calls (API 28+). */
    public static long getVersionCodeLong(PackageInfo info) {
        if (Build.VERSION.SDK_INT >= 28) {
            return resolveVersionCodeLong(info.getLongVersionCode(), originalVersionCode());
        }
        return resolveVersionCode(info.versionCode, originalVersionCode());
    }

    /** Maps the raised manifest version code back to the original for int reads. */
    static int resolveVersionCode(int manifestVersionCode, int originalVersionCode) {
        if (manifestVersionCode == Integer.MAX_VALUE) {
            return originalVersionCode;
        }
        return manifestVersionCode;
    }

    /**
     * Maps the raised manifest version code back to the original for long reads. Only the
     * lower 32 bits are replaced; {@code versionCodeMajor} in the upper 32 bits is preserved.
     */
    static long resolveVersionCodeLong(long manifestVersionCode, int originalVersionCode) {
        if ((manifestVersionCode & LOWER_32_BITS) == Integer.MAX_VALUE) {
            return (manifestVersionCode & 0xFFFFFFFF00000000L)
                    | (originalVersionCode & LOWER_32_BITS);
        }
        return manifestVersionCode;
    }
}
