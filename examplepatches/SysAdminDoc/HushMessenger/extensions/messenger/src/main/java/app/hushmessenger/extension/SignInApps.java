package app.hushmessenger.extension;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;

/**
 * Helper for the sign-in part of "Restore screens on re-signed builds".
 *
 * <p>Messenger looks for a Facebook app it can borrow a sign-in from, Facebook Lite included, by asking that app's
 * sign-in provider. An app signed with another key than Messenger's only answers Meta's own apps, so a Messenger you
 * signed yourself is always refused. Asking still starts that app, and Facebook Lite crashes on the way ("Lite keeps
 * stopping") each time a facebook.com link is sent or tapped. An app signed differently now reads as not installed,
 * which Messenger already handles, so it isn't started. A Facebook patched with the same key as Messenger is asked as
 * before.
 */
public final class SignInApps {
    private static final Set<String> logged = new HashSet<>();

    private SignInApps() {}

    /**
     * Right after Messenger finds [app], the app it's about to ask for a sign-in. Null when that app is signed with
     * another key than Messenger's. Never throws: anything unreadable keeps Messenger's answer.
     */
    public static ApplicationInfo askable(Context context, ApplicationInfo app) {
        if (context == null || app == null) return app;
        try {
            PackageManager packages = context.getPackageManager();
            if (packages.checkSignatures(context.getApplicationInfo().uid, app.uid) == PackageManager.SIGNATURE_MATCH) return app;
            synchronized (logged) {
                if (logged.add(String.valueOf(app.packageName))) {
                    Log.i("HushMessenger", "sign-in: " + app.packageName + " is signed with another key, so Messenger doesn't ask it");
                }
            }
            return null;
        } catch (Throwable error) {
            return app;
        }
    }
}
