package app.morphe.extension.mfp.signin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import app.morphe.extension.mfp.patches.GmsCoreSupportPatch;
import app.morphe.extension.shared.Logger;

/**
 * A see-through screen that shows why a sign-in option is unavailable, opened by the
 * dimmed sign-in buttons. Declared in the manifest by the sign-in options patch.
 */
@SuppressWarnings("deprecation")
public class SignInNoticeActivity extends Activity {
    public static final String EXTRA_TYPE = "morphe_sign_in_notice";
    public static final int TYPE_FACEBOOK = 0;
    public static final int TYPE_GOOGLE_NEEDS_GMS_CORE = 1;
    public static final int TYPE_GOOGLE_UNSUPPORTED = 2;
    public static final int TYPE_GOOGLE_GMS_CORE_OUTDATED = 3;

    private static final String FORGOT_PASSWORD_ACTIVITY =
            "com.myfitnesspal.feature.registration.ui.activity.ForgotPasswordActivity";

    private static final String USE_PASSWORD = "Sign in with your email and password instead. "
            + "If you have only signed in with %s before, tap Reset password and enter "
            + "your %s account's email to set a password.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int type = getIntent().getIntExtra(EXTRA_TYPE, TYPE_FACEBOOK);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String name = type == TYPE_FACEBOOK ? "Facebook" : "Google";
        if (type == TYPE_GOOGLE_GMS_CORE_OUTDATED) {
            builder.setTitle("Update microG")
                    .setMessage("Update microG to sign in with Google, or sign in with your email and password.")
                    .setPositiveButton("Update microG",
                            (d, w) -> open(new Intent(Intent.ACTION_VIEW, Uri.parse(GmsCoreSupportPatch.GMS_CORE_DOWNLOAD))));
        } else if (type == TYPE_GOOGLE_NEEDS_GMS_CORE) {
            builder.setTitle("microG required")
                    .setMessage("Install microG to sign in with Google, or sign in with your email and password.")
                    .setPositiveButton("Install microG",
                            (d, w) -> open(new Intent(Intent.ACTION_VIEW, Uri.parse(GmsCoreSupportPatch.GMS_CORE_DOWNLOAD))));
        } else {
            builder.setTitle(name + " sign-in unavailable")
                    .setMessage(name + " sign-in does not work in MFP Morphe.\n\n"
                            + String.format(USE_PASSWORD, name, name))
                    .setPositiveButton("Reset password", (d, w) -> openResetPassword());
        }
        builder.setNegativeButton(android.R.string.ok, null)
                .setOnDismissListener(d -> finish())
                .show();
    }

    private void openResetPassword() {
        Intent intent = new Intent();
        intent.setClassName(this, FORGOT_PASSWORD_ACTIVITY);
        open(intent);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "SignInNoticeActivity open failure", ex);
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
