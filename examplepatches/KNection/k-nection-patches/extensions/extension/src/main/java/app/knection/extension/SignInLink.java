package app.knection.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.verify.domain.DomainVerificationManager;
import android.content.pm.verify.domain.DomainVerificationUserState;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Yahoo's sign-in page opens in the browser, and comes back to the app through a web link.
 *
 * Since Android 12, an app only gets its web links if its signature matches the one the website lists, or if the
 * user allows it in the settings. A patched app has another signature, so sign-in gets stuck in the browser.
 * An app cannot allow this for itself. This class waits with the sign-in, explains it, opens the right settings
 * screen, and continues with the sign-in when the user comes back with the link allowed.
 */
@SuppressWarnings("unused") // Called by code that the patch adds.
public final class SignInLink {
    private static final String TAG = "KNectionSignInLink";
    private static final String HOST = "api.login.yahoo.com";
    private static final String STATE_WAITING = "app.knection.signin.WAITING";
    private static final String EXTRA_SKIP = "app.knection.signin.SKIP";

    /** Sign-in screens that wait for the user, and have not run Yahoo's own code. */
    private static final Set<Activity> waiting = Collections.newSetFromMap(new WeakHashMap<>());

    private SignInLink() {
    }

    /**
     * Called first in onCreate of the sign-in screen.
     *
     * @return true if the sign-in has to wait. The caller then calls super.onCreate and {@link #show}, and returns.
     */
    public static boolean shouldWait(Activity activity, Bundle state) {
        // Android 11 and older ask the user which app to open the link with.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;

        boolean wasWaiting = state != null && state.getBoolean(STATE_WAITING);
        if (!wasWaiting) {
            // Any other saved state is from a sign-in that is already in the browser.
            if (state != null) return false;
            if (activity.getIntent().getBooleanExtra(EXTRA_SKIP, false)) return false;
            if (!isLinkBlocked(activity)) return false;
        }

        waiting.add(activity);
        return true;
    }

    /**
     * Called first in onSaveInstanceState of the sign-in screen.
     *
     * @return true if the screen is waiting. Yahoo's own code would crash then, so the caller only calls super.
     */
    public static boolean saveState(Activity activity, Bundle state) {
        if (!waiting.contains(activity)) return false;
        state.putBoolean(STATE_WAITING, true);
        return true;
    }

    /** Called after super.onCreate, if {@link #shouldWait} returned true. */
    public static void show(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        activity.registerActivityLifecycleCallbacks(new WaitingScreen());
    }

    /** False if the answer is not known, so that this never blocks a sign-in that could work. */
    private static boolean isLinkBlocked(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        try {
            DomainVerificationUserState links = activity.getSystemService(DomainVerificationManager.class)
                    .getDomainVerificationUserState(activity.getPackageName());
            if (links == null) return false;

            Integer hostState = links.getHostToStateMap().get(HOST);
            if (hostState == null) return false;

            return !links.isLinkHandlingAllowed()
                    || hostState == DomainVerificationUserState.DOMAIN_STATE_NONE;
        } catch (Exception ex) {
            Log.w(TAG, "Could not read the link settings", ex);
            return false;
        }
    }

    /** Starts the same sign-in again. Its result goes to the screen that asked for this one. */
    private static void continueSignIn(Activity activity, boolean skipCheck) {
        Intent intent = new Intent(activity.getIntent());
        intent.addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT);
        intent.putExtra(EXTRA_SKIP, skipCheck);
        activity.startActivity(intent);
        activity.finish();
    }

    private static void openLinkSettings(Activity activity) {
        Uri app = Uri.fromParts("package", activity.getPackageName(), null);
        try {
            activity.startActivity(new Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, app));
        } catch (ActivityNotFoundException | SecurityException ex) {
            // Some phones do not have that screen. It can also be reached from the app's own settings screen.
            Log.w(TAG, "Could not open the link settings", ex);
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app));
        }
    }

    private static final class WaitingScreen implements Application.ActivityLifecycleCallbacks {
        private AlertDialog dialog;

        @Override
        public void onActivityResumed(Activity activity) {
            if (activity.isFinishing()) return;

            if (!isLinkBlocked(activity)) {
                continueSignIn(activity, false);
                return;
            }

            if (dialog != null && dialog.isShowing()) return;
            dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                    .setTitle("One step before you sign in")
                    .setMessage("Android needs your permission to bring you back to this app after you sign in. "
                            + "Without it, sign-in gets stuck in the browser.\n\n"
                            + "1. Tap Open settings.\n"
                            + "2. Turn on \"Open supported links\" if it is off.\n"
                            + "3. Tap \"Supported web addresses\" or \"Add link\", and turn on " + HOST + ".\n"
                            + "4. Come back here. Sign-in then continues by itself.")
                    .setPositiveButton("Open settings", (d, which) -> openLinkSettings(activity))
                    .setNeutralButton("Skip", (d, which) -> continueSignIn(activity, true))
                    .setNegativeButton("Cancel", (d, which) -> activity.finish())
                    .setOnCancelListener(d -> activity.finish())
                    .create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (dialog != null) dialog.dismiss();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }
    }
}
