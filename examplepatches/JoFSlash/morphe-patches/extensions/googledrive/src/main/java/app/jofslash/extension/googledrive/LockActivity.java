package app.jofslash.extension.googledrive;

import android.app.Activity;
import android.graphics.Color;
import android.hardware.biometrics.BiometricManager.Authenticators;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;

/** The screen that covers the app while it is locked. See {@link AppLock}. */
public final class LockActivity extends Activity {
    private CancellationSignal prompt;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        Button button = new Button(this);
        button.setText("Unlock");
        button.setOnClickListener(v -> ask());
        root.addView(button, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // A second lock screen under the one that was just unlocked.
        if (!AppLock.isLocked()) close();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Ask once by itself each time the screen comes up; after that there is the button.
        if (hasFocus && !asked) ask();
    }

    private boolean asked;

    @Override
    protected void onStop() {
        super.onStop();
        asked = false;
        if (prompt != null) prompt.cancel();
        prompt = null;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // Not to the locked screen below.
        moveTaskToBack(true);
    }

    private void close() {
        finish();
        overridePendingTransition(0, 0);
    }

    private void ask() {
        if (prompt != null || !AppLock.isLocked()) return;
        asked = true;
        final CancellationSignal signal = prompt = new CancellationSignal();
        new BiometricPrompt.Builder(this)
                .setTitle("Unlock Drive")
                .setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK | Authenticators.DEVICE_CREDENTIAL)
                .build()
                .authenticate(signal, getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        AppLock.unlock();
                        close();
                    }

                    @Override
                    public void onAuthenticationError(int code, CharSequence message) {
                        if (prompt == signal) prompt = null;
                    }
                });
    }
}
