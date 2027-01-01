package dev.cliplink.extension.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import dev.cliplink.extension.core.QrLink;
import dev.cliplink.extension.core.QrLinkException;
import dev.cliplink.extension.core.TlsSupport;

/**
 * Opens from a {@code clink://pair} link (from the QR code of the computer).
 *
 * <p>Any app or web page can start this screen with a link. So the screen never pairs without the
 * user. It shows the computer name and asks. The user must pair only when the same name shows on
 * the screen of the user's own computer.
 */
public final class ClinkPairActivity extends Activity {
    private static final int REQUEST_LOCAL_NETWORK = 71;
    private static final String STATE_PAIRING_STARTED = "pairing_started";
    private static final String STATE_DESKTOP_NAME = "desktop_name";
    private static final String STATE_FINISHED = "finished";

    private QrLink link;
    private AlertDialog dialog;
    private boolean pairingStarted;
    private String desktopName;
    private boolean finished;
    private boolean stateSaved;
    private String pendingDialogTitle;
    private String pendingDialogMessage;
    private final Runnable refresh = this::refreshWaiting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            finished = savedInstanceState.getBoolean(STATE_FINISHED, false);
            pairingStarted = savedInstanceState.getBoolean(STATE_PAIRING_STARTED, false);
            desktopName = savedInstanceState.getString(STATE_DESKTOP_NAME);
        }
        if (finished) {
            finish();
            return;
        }
        if (pairingStarted && desktopName != null) {
            ClinkService.addListener(refresh);
            showWaitingDialog(desktopName);
            refreshWaiting();
            return;
        }
        Uri data = getIntent() == null ? null : getIntent().getData();
        if (data == null || !"clink".equals(data.getScheme())) {
            finish();
            return;
        }
        try {
            link = QrLink.parse(data.toString(), System.currentTimeMillis() / 1000L);
        } catch (QrLinkException invalid) {
            showMessage("Cannot pair", messageFor(invalid.code()));
            return;
        }
        if (!TlsSupport.isAvailable()) {
            showMessage("Cannot pair", "Clink needs Android 10 or newer.");
            return;
        }
        showConfirm();
    }

    @Override
    protected void onResume() {
        super.onResume();
        stateSaved = false;
        if (pendingDialogTitle != null) {
            String title = pendingDialogTitle;
            String message = pendingDialogMessage;
            pendingDialogTitle = null;
            pendingDialogMessage = null;
            showMessage(title, message);
            return;
        }
        if (pairingStarted && !finished) {
            if (dialog == null && desktopName != null) {
                showWaitingDialog(desktopName);
            }
            refreshWaiting();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        stateSaved = true;
        outState.putBoolean(STATE_PAIRING_STARTED, pairingStarted);
        outState.putString(STATE_DESKTOP_NAME, desktopName);
        outState.putBoolean(STATE_FINISHED, finished);
    }

    private static String messageFor(String code) {
        if ("expired".equals(code)) {
            return "This link has expired. Show a new QR code on your computer.";
        }
        if ("version".equals(code)) {
            return "This link needs a newer version of the app.";
        }
        return "This link is not valid.";
    }

    private boolean isNightMode() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private AlertDialog.Builder dialogBuilder() {
        return new AlertDialog.Builder(this, isNightMode()
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    private AlertDialog showDialog(AlertDialog.Builder builder) {
        if (isFinishing() || isDestroyed() || stateSaved) {
            return null;
        }
        AlertDialog shown = builder.show();
        int accent = isNightMode() ? 0xFFA8C7FA : 0xFF0B57D0;
        for (int which : new int[] {DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEGATIVE}) {
            Button button = shown.getButton(which);
            if (button != null) {
                button.setTextColor(accent);
            }
        }
        return shown;
    }

    private void showConfirm() {
        dialog = showDialog(dialogBuilder()
                .setTitle("Pair with this computer?")
                .setMessage("Computer name: " + link.name() + "\n\n"
                        + "Pair only if the same name shows on your own computer, "
                        + "and you started pairing there. If someone else sent you this link, "
                        + "tap Cancel.")
                .setCancelable(false)
                .setPositiveButton("Pair", (d, which) -> onConfirmed())
                .setNegativeButton("Cancel", (d, which) -> closeNow()));
    }

    private void onConfirmed() {
        if (!LocalNetworkPermission.isGranted(this)) {
            requestPermissions(new String[] {LocalNetworkPermission.NAME}, REQUEST_LOCAL_NETWORK);
            return;
        }
        beginPairing();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_LOCAL_NETWORK) {
            return;
        }
        boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            beginPairing();
        } else {
            showMessage("Cannot pair", "Clink needs the local network permission.");
        }
    }

    private void beginPairing() {
        ClinkPrefs.setEnabled(this, true);
        pairingStarted = true;
        desktopName = link.name();
        ClinkService.requestPairing(this, link.secret(), link.expiresAtSeconds());
        link.wipe();
        ClinkService.addListener(refresh);
        showWaitingDialog(desktopName);
    }

    private void showWaitingDialog(String name) {
        dismiss();
        dialog = showDialog(dialogBuilder()
                .setTitle("Waiting for " + name)
                .setMessage("The pairing window is open. On your computer, start pairing now. "
                        + "The window closes in 2 minutes.")
                .setCancelable(false)
                .setNegativeButton("Cancel", (d, which) -> {
                    ClinkService.cancelPairing();
                    closeNow();
                }));
    }

    private void refreshWaiting() {
        if (finished || isFinishing() || isDestroyed() || stateSaved) {
            return;
        }
        ClinkService.Snapshot state = ClinkService.snapshot();
        if (state.error != null) {
            showMessage("Cannot pair", state.error);
        } else if (state.lastPairingResult != null) {
            String result = state.lastPairingResult;
            if ("success".equals(result)) {
                showMessage("Paired", "Paired with " + state.lastPairedName + ".");
            } else if ("expired".equals(result)) {
                showMessage("Pairing failed", "The time ran out. Show a new QR code and try again.");
            } else if ("too_many_attempts".equals(result)) {
                showMessage("Pairing failed", "The computer sent wrong proofs 3 times. Try again.");
            } else {
                showMessage("Pairing stopped", "The pairing window is closed.");
            }
        }
    }

    private void showMessage(String title, String message) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (stateSaved) {
            finished = true;
            ClinkService.removeListener(refresh);
            pendingDialogTitle = title;
            pendingDialogMessage = message;
            return;
        }
        dismiss();
        finished = true;
        ClinkService.removeListener(refresh);
        dialog = showDialog(dialogBuilder()
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", (DialogInterface d, int which) -> closeNow()));
    }

    private void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }

    private void closeNow() {
        finished = true;
        ClinkService.removeListener(refresh);
        dismiss();
        finish();
    }

    @Override
    protected void onDestroy() {
        ClinkService.removeListener(refresh);
        if (link != null) {
            link.wipe();
        }
        dismiss();
        super.onDestroy();
    }
}
