package app.hushmessenger.extension;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/**
 * #256: Messenger's own App lock page, the one its Privacy and safety row opens. Messenger hides that row when the
 * account loses the App lock feature or the phone reports no fingerprint or face hardware, while a lock already turned
 * on keeps locking, so settings opens the page itself. The page reads nothing from the intent, and turning the lock
 * on or off stays Messenger's own switch there; nothing here reads or writes the lock.
 */
final class AppLock {
    private AppLock() { }

    /** AuthAppLockPreferenceActivity, declared in every 588 build's manifest and started by Messenger's row with no extras. */
    static final String PAGE = "com.facebook.messaging.authapplock.setting.AuthAppLockPreferenceActivity";

    /** Whether this install declares Messenger's App lock page. */
    static boolean available(Context context) {
        try {
            context.getPackageManager().getActivityInfo(new ComponentName(context.getPackageName(), PAGE), 0);
            return true;
        } catch (PackageManager.NameNotFoundException | RuntimeException missing) {
            return false;
        }
    }

    /** The intent Messenger's own row sends, under the package name this install runs as. */
    static Intent page(Context context) {
        return new Intent().setClassName(context.getPackageName(), PAGE);
    }
}
