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

/** Google sign-in goes through Morphe's MicroG, as Google itself refuses apps that were changed. */
public final class GoogleSignIn {
    private static final String GOOGLE = "com.google.android.gms";
    /** Since version 8 it has the first name, older ones have the second. */
    private static final String[] MICROG = {"app.morphe.android.gms", "app.revanced.android.gms"};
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

    /** The name of the MicroG that is installed, the newer one if both are, or null. */
    private static String microG() {
        for (String name : MICROG) {
            try {
                Utils.context().getPackageManager().getPackageInfo(name, 0);
                return name;
            } catch (PackageManager.NameNotFoundException missing) {
                // Maybe the other one.
            }
        }
        return null;
    }

    /** What the sign-in client binds to: the same service of MicroG. */
    public static String service(String google) {
        String microG = originalSignature() ? null : microG();
        return microG == null ? google : google.replace(GOOGLE, microG);
    }

    /** Whether MicroG is there to sign in; if not, it says so. */
    public static boolean ready(Activity activity) {
        if (originalSignature() || microG() != null) return true;
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
            .setTitle("Google sign-in needs MicroG")
            .setMessage("Google doesn't sign in to patched apps. MicroG, a free app from Morphe, does it instead: "
                + "install it, add your Google account in it, then tap the Google button again.")
            .setPositiveButton("Get MicroG", (dialog, which) -> open(activity))
            .setNegativeButton("Cancel", null)
            .show();
        return false;
    }

    private static void open(Activity activity) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD)));
        } catch (Throwable throwable) {
            Utils.logError("No browser for MicroG", throwable);
            Utils.toast(DOWNLOAD);
        }
    }
}
