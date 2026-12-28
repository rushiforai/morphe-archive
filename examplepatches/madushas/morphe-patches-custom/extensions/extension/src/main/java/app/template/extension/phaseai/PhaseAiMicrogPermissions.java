package app.template.extension.phaseai;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import app.template.extension.extension.GmsCoreSupportPatch;

import java.util.ArrayList;

/** Explains and requests MicroG account access without requiring an ADB helper. */
public final class PhaseAiMicrogPermissions {
    private static final String PREFS = "morphe_microg_permissions";
    private static final String DECIDED = "explanation_decided_v1";
    private static final String TAG = "morphe.microg.account.permissions";

    private PhaseAiMicrogPermissions() {
    }

    private static String[] missingPermissions(Activity activity) {
        String provider = GmsCoreSupportPatch.getGmsCorePackageName();
        String extended = GmsCoreSupportPatch.getExtendedAccessPermission();
        if (provider == null || provider.isEmpty() || extended == null || extended.isEmpty()) {
            return new String[0];
        }
        try {
            if (!activity.getPackageManager().getApplicationInfo(provider, 0).enabled) {
                return new String[0];
            }
            PermissionInfo permission = activity.getPackageManager().getPermissionInfo(extended, 0);
            if (!provider.equals(permission.packageName)
                    || (permission.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE)
                    != PermissionInfo.PROTECTION_DANGEROUS) {
                return new String[0];
            }
        } catch (PackageManager.NameNotFoundException unavailable) {
            return new String[0];
        }
        ArrayList<String> missing = new ArrayList<>();
        for (String permission : new String[]{Manifest.permission.GET_ACCOUNTS, extended}) {
            if (activity.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission);
            }
        }
        return missing.toArray(new String[0]);
    }

    /** Safe at Activity.onCreate entry: defers the Fragment transaction until after startup. */
    public static void onCreate(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> maybeShow(activity));
    }

    /**
     * Called from the shared activity lifecycle callback on resume. Covers hosts whose
     * launcher activity hands off to another first activity (e.g. a separate sign-in task)
     * before the one-time prompt can be shown.
     */
    public static void onResumed(Activity activity) {
        if (activity == null) return;
        try {
            activity.getWindow().getDecorView().post(() -> maybeShow(activity));
        } catch (Throwable ignored) {
            maybeShow(activity);
        }
    }

    private static void maybeShow(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()
                || missingPermissions(activity).length == 0
                || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(DECIDED, false)) {
            return;
        }
        FragmentManager manager = activity.getFragmentManager();
        if (!manager.isDestroyed() && !manager.isStateSaved() && manager.findFragmentByTag(TAG) == null) {
            new PermissionDialog().show(manager, TAG);
        }
    }

    public static final class PermissionDialog extends DialogFragment
            implements DialogInterface.OnClickListener {
        public PermissionDialog() {
        }

        @Override public void onStart() {
            super.onStart();
            Activity activity = getActivity();
            if (activity == null || missingPermissions(activity).length == 0
                    || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(DECIDED, false)) {
                dismissAllowingStateLoss();
            }
        }

        @Override public Dialog onCreateDialog(Bundle savedInstanceState) {
            return new AlertDialog.Builder(getActivity())
                    .setTitle("Google account access")
                    .setMessage("The next screens ask for access to your Google account through " +
                            "MicroG. Android may call these permissions Contacts and an unknown " +
                            "action. You can choose Not now and change them later in App info.")
                    .setPositiveButton("Continue", this)
                    .setNegativeButton("Not now", this)
                    .create();
        }

        private void rememberDecision() {
            Activity activity = getActivity();
            if (activity != null) {
                activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putBoolean(DECIDED, true).apply();
            }
        }

        @Override public void onClick(DialogInterface dialog, int which) {
            rememberDecision();
            Activity activity = getActivity();
            if (which == DialogInterface.BUTTON_POSITIVE && activity != null
                    && !activity.isFinishing() && !activity.isDestroyed()) {
                String[] missing = missingPermissions(activity);
                if (missing.length != 0) activity.requestPermissions(missing, 0x6d47);
            }
        }

        @Override public void onCancel(DialogInterface dialog) {
            rememberDecision();
            super.onCancel(dialog);
        }
    }
}
