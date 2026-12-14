package app.whm.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * Écrit les drapeaux d'onboarding avant que Flutter ne démarre.
 *
 * L'app stocke ses préférences via `shared_preferences`, préfixées `flutter.`, dans le fichier
 * `FlutterSharedPreferences`. Comme les clés sont lues au démarrage (le bloc navigateur
 * `_handlePostLoginRedirect` lit `hasCompletedSafetyIntroduction` et la liste
 * `isOnboardingShown`), écrire ce fichier depuis `Application.onCreate` suffit à sauter
 * l'introduction sécurité, les demandes Health Connect et les notifications.
 *
 * Le questionnaire « What brings you here? » est côté serveur (`isSegmentFilled`), il est
 * traité par le patch bytecode qui force la redirection post-login vers `/home`.
 */
public final class WhmExtension {

    private static final String TAG = "WhmExt";
    private static final String PREFS_NAME = "FlutterSharedPreferences";

    private WhmExtension() {
    }

    public static void onAppCreate(Context context) {
        try {
            SharedPreferences prefs =
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            boolean changed = prefs.edit()
                    .putBoolean("flutter.isFirstRun", false)
                    .putBoolean("flutter.isOnboardingComplete", true)
                    .putBoolean("flutter.hasCompletedSafetyIntroduction", true)
                    .putBoolean("flutter.hasRequestedNotificationPermission", true)
                    .putBoolean("flutter.isHealthShown", true)
                    .putBoolean("flutter.isAndroidHealthShown", true)
                    .putBoolean("flutter.isAppleHealthShown", true)
                    .putBoolean("flutter.isHealthConnectionRequestHappens", true)
                    .commit();
            Log.i(TAG, "onboarding flags written: " + changed);
        } catch (Throwable t) {
            Log.e(TAG, "failed to write onboarding flags", t);
        }
    }
}
