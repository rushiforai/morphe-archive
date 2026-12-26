package app.noam.extension.chesscom.signin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;

import app.noam.extension.chesscom.Utils;

/** Google sign-in goes through MicroG-RE, as Google itself refuses apps that were changed. */
public final class GoogleSignIn {
    private static final String GOOGLE = "com.google.android.gms";
    private static final String MICROG = "app.revanced.android.gms";
    private static final String DOWNLOAD = "https://morphe.software/microg";
    /** SHA-256 of chess.com's own certificate. */
    private static final String CERTIFICATE = "qoyf+T773EImoRPkn8lkWywCCSoxQwXaLXa+bN+Kv8M=";

    private GoogleSignIn() {}

    /** Mounted over the real app (root), the app keeps chess.com's signature, and Google signs in as ever. */
    public static boolean originalSignature() {
        Context context = Utils.context();
        return context != null && Build.VERSION.SDK_INT >= 28 && context.getPackageManager().hasSigningCertificate(
            context.getPackageName(), Base64.decode(CERTIFICATE, Base64.DEFAULT), PackageManager.CERT_INPUT_SHA256);
    }

    /** What the sign-in client binds to: the same service of MicroG-RE. */
    public static String service(String google) {
        return originalSignature() ? google : google.replace(GOOGLE, MICROG);
    }

    /** Whether MicroG-RE is there to sign in; if not, it says so. */
    public static boolean ready(Activity activity) {
        if (originalSignature()) return true;
        try {
            activity.getPackageManager().getPackageInfo(MICROG, 0);
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Google sign-in needs MicroG-RE")
                .setMessage("Google doesn't sign in to patched apps. MicroG-RE, a free app, does it instead: "
                    + "install it, add your Google account in it, then tap the Google button again.")
                .setPositiveButton("Get MicroG-RE", (dialog, which) -> open(activity))
                .setNegativeButton("Cancel", null)
                .show();
            return false;
        }
    }

    private static void open(Activity activity) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD)));
        } catch (Throwable throwable) {
            Utils.logError("No browser for MicroG-RE", throwable);
            Utils.toast(DOWNLOAD);
        }
    }
}
