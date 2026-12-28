/*
 * Ported from Noam's Morphe Patches (GPL-3.0) with Chess Studio UiKit dialog & i18n.
 * https://github.com/ImNoammm/Noams-Morphe-Patches
 */

package app.showshin.extension.chesscom.signin;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.util.Base64;
import android.widget.TextView;

import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;

/** Google sign-in goes through Morphe MicroG-RE, as Google itself refuses apps that were changed. */
public final class GoogleSignIn {
    private static final String GOOGLE = "com.google.android.gms";
    private static final String MICROG = "app.morphe.android.gms";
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

    /** What the sign-in client binds to: the same service of Morphe MicroG-RE. */
    public static String service(String google) {
        return originalSignature() ? google : google.replace(GOOGLE, MICROG);
    }

    /** Whether Morphe MicroG-RE is installed; if not, shows a Chess Studio dialog explaining how to get it. */
    public static boolean ready(Activity activity) {
        if (originalSignature()) return true;
        if (activity == null) return false;
        try {
            activity.getPackageManager().getPackageInfo(MICROG, 0);
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            TextView body = UiKit.text(activity, Strings.t(
                "Google doesn't sign in to patched apps. MicroG-RE, a free app, does it instead: "
                    + "install it, add your Google account in it, then tap the Google button again."),
                13.5f, UiKit.MUTED);
            body.setLineSpacing(UiKit.dp(activity, 2), 1f);
            UiKit.showDialog(
                activity,
                Strings.t("Google sign-in needs MicroG-RE"),
                null,
                body,
                Strings.t("Get MicroG-RE"),
                () -> open(activity),
                Strings.t("Cancel"),
                null,
                Accent.color()
            );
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
