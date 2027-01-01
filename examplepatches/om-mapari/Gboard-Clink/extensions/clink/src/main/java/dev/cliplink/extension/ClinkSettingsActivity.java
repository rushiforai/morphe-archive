package dev.cliplink.extension;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.cliplink.extension.android.ClinkPairActivity;
import dev.cliplink.extension.android.ClinkPrefs;
import dev.cliplink.extension.android.ClinkQrScanActivity;
import dev.cliplink.extension.android.ClinkService;
import dev.cliplink.extension.android.ClinkStorage;
import dev.cliplink.extension.android.LocalNetworkPermission;
import dev.cliplink.extension.core.PairedDesktop;
import dev.cliplink.extension.core.QrLink;
import dev.cliplink.extension.core.TlsSupport;
import dev.cliplink.extension.ui.ClinkDialogs;
import dev.cliplink.extension.ui.ClinkPalette;
import dev.cliplink.extension.ui.ClinkSettingsViews;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Single-page settings screen of the Clipboard Link patch.
 *
 * <p>This screen has no resource files. It builds its views in code so it remains free of
 * resource name clashes with other patches in the same APK.
 */
public final class ClinkSettingsActivity extends Activity {
    /** Intent action that Gboard settings use to open this screen. */
    public static final String ACTION_OPEN_SETTINGS = "dev.cliplink.action.SETTINGS";

    private static final String SETTINGS_TITLE = "Gboard Clink Patches";
    private static final String PATCH_VERSION = "0.1.5"; // Keep in sync with gradle.properties.
    private static final String PROJECT_REPOSITORY = "https://github.com/om-mapari/Gboard-Clink";
    private static final String DESKTOP_DOWNLOADS = PROJECT_REPOSITORY + "/releases/latest";

    private static final int REQUEST_PERMISSIONS = 70;
    private static final int REQUEST_CAMERA = 72;
    private static final int REQUEST_SCAN_QR = 73;

    private static final float DISABLED_SECTION_ALPHA = 0.38f;

    private ClinkPalette palette;
    private ClinkSettingsViews.Toggle masterSwitch;
    private ClinkSettingsViews.Status statusCard;
    private TextView syncOptionsTitle;
    private ClinkSettingsViews.Toggle imagesRow;
    private TextView pairTitle;
    private View scanRow;
    private View pairRow;
    private TextView pairedTitle;
    private LinearLayout pairedList;
    private final List<View> pairedRows = new ArrayList<>();
    private AlertDialog activeDialog;
    private String lastPairedSignature;
    private boolean updating;
    private final Runnable refresh = this::refresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        palette = ClinkPalette.from(this);
        ClinkSettingsViews.configureWindow(this, palette);
        super.onCreate(savedInstanceState);
        setTitle(SETTINGS_TITLE);

        ClinkSettingsViews.Page page = ClinkSettingsViews.page(
                this,
                palette,
                SETTINGS_TITLE,
                "Sync your phone clipboard with paired computers on the same network.");
        LinearLayout column = page.content;

        masterSwitch = ClinkSettingsViews.primaryToggle(
                this,
                palette,
                "Use Clink",
                "Keep text and images synced across devices");
        masterSwitch.control.setOnCheckedChangeListener(this::onEnabledChanged);
        column.addView(masterSwitch.root);

        statusCard = ClinkSettingsViews.status(this, palette);
        column.addView(statusCard.root);

        syncOptionsTitle = ClinkSettingsViews.section(this, palette, "Sync options");
        column.addView(syncOptionsTitle);
        imagesRow = ClinkSettingsViews.toggle(this, palette, android.R.drawable.ic_menu_gallery, "Sync Screenshots",
                "Syncs copied images and recent Gboard screenshots.");
        imagesRow.control.setOnCheckedChangeListener((button, checked) -> {
            if (!updating) {
                ClinkPrefs.setSyncImages(this, checked);
                ClinkService.setSyncImages(this, checked);
            }
        });
        column.addView(imagesRow.root);

        pairTitle = ClinkSettingsViews.section(this, palette, "Pair a computer");
        column.addView(pairTitle);
        scanRow = ClinkSettingsViews.action(this, palette, android.R.drawable.ic_menu_camera,
                "Scan QR code", "Point your camera at the QR code shown on your computer.", null);
        scanRow.setOnClickListener(view -> onScanQrClicked());

        pairRow = ClinkSettingsViews.action(this, palette, android.R.drawable.ic_menu_edit,
                "Pair with pairing link", "Paste the pairing link from your computer.", null);
        pairRow.setOnClickListener(view -> showPairingLinkDialog());
        column.addView(ClinkSettingsViews.preferenceGroup(this, palette, scanRow, pairRow));

        pairedTitle = ClinkSettingsViews.section(this, palette, "Paired computers");
        column.addView(pairedTitle);
        pairedList = new LinearLayout(this);
        pairedList.setOrientation(LinearLayout.VERTICAL);
        column.addView(pairedList);

        column.addView(ClinkSettingsViews.section(this, palette, "About"));
        View downloads = ClinkSettingsViews.externalLink(this, palette, android.R.drawable.stat_sys_download,
                "Get Gboard Clink", "Windows and macOS downloads", view -> openWebLink(DESKTOP_DOWNLOADS));
        View version = ClinkSettingsViews.externalLink(this, palette, android.R.drawable.ic_menu_info_details,
                "Patch version", PATCH_VERSION, view -> openWebLink(PROJECT_REPOSITORY));
        column.addView(ClinkSettingsViews.preferenceGroup(this, palette, downloads, version));

        setContentView(page.root);
    }

    private void openWebLink(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addCategory(Intent.CATEGORY_BROWSABLE);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(this, "No app can open the GitHub link.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Android needs the decor created by setContentView before styling the system bars.
        ClinkSettingsViews.configureSystemBars(this, palette);
        ClinkService.addListener(refresh);
        if (ClinkPrefs.isEnabled(this)
                && !ClinkService.isActive()
                && ClinkService.snapshot().error == null
                && TlsSupport.isAvailable()
                && LocalNetworkPermission.isGranted(this)) {
            ClinkService.start(this);
        }
        refresh();
    }

    @Override
    protected void onStop() {
        ClinkService.removeListener(refresh);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        dismissActiveDialog();
        super.onDestroy();
    }

    private void dismissActiveDialog() {
        if (activeDialog != null) {
            activeDialog.dismiss();
            activeDialog = null;
        }
    }

    private void onScanQrClicked() {
        if (!ClinkQrScanActivity.hasAvailableCamera(this)) {
            showCameraFallbackDialog(
                    "Camera unavailable",
                    "This device does not have a usable camera. You can still pair using the pairing link.",
                    false);
            return;
        }
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchQrScanner();
        } else {
            requestPermissions(new String[] {Manifest.permission.CAMERA}, REQUEST_CAMERA);
        }
    }

    private void launchQrScanner() {
        startActivityForResult(new Intent(this, ClinkQrScanActivity.class), REQUEST_SCAN_QR);
    }

    private void showCameraFallbackDialog(String title, String message, boolean offerAppSettings) {
        dismissActiveDialog();
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Pair with pairing link", (ignored, which) -> showPairingLinkDialog())
                .setNegativeButton("Cancel", null);
        if (offerAppSettings) {
            builder.setNeutralButton("App settings", (ignored, which) -> openAppSettings());
        }
        AlertDialog dialog = builder.create();
        activeDialog = dialog;
        dialog.show();
        ClinkDialogs.tintButtons(dialog, palette);
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", getPackageName(), null));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ignored) {
            showPairingLinkDialog();
        }
    }

    private void showPairingLinkDialog() {
        dismissActiveDialog();
        activeDialog = ClinkDialogs.pairWithLink(this, palette,
                raw -> {
                    String text = raw == null ? "" : raw.trim();
                    if (!text.startsWith(QrLink.PREFIX)) {
                        return "Paste a pairing link from your computer.";
                    }
                    Intent intent = new Intent(this, ClinkPairActivity.class)
                            .setAction(Intent.ACTION_VIEW)
                            .setData(Uri.parse(text));
                    startActivity(intent);
                    return null;
                });
    }

    private void onEnabledChanged(CompoundButton button, boolean checked) {
        if (updating) {
            return;
        }
        ClinkPrefs.setEnabled(this, checked);
        if (!checked) {
            ClinkService.stop(this);
            refresh();
            return;
        }
        List<String> missing = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            missing.add("android.permission.POST_NOTIFICATIONS");
        }
        if (!LocalNetworkPermission.isGranted(this)) {
            missing.add(LocalNetworkPermission.NAME);
        }
        if (missing.isEmpty()) {
            ClinkService.start(this);
        } else {
            requestPermissions(missing.toArray(new String[0]), REQUEST_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS && ClinkPrefs.isEnabled(this)) {
            // The service shows its own message when the local network permission is missing.
            ClinkService.start(this);
            return;
        }
        if (requestCode == REQUEST_CAMERA) {
            boolean granted = (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                    || checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                launchQrScanner();
            } else {
                boolean permanentlyDenied = !shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
                showCameraFallbackDialog(
                        "Camera permission needed",
                        "Allow camera access to scan the QR code on your computer, or pair with the pairing link instead.",
                        permanentlyDenied);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SCAN_QR && resultCode == ClinkQrScanActivity.RESULT_USE_MANUAL_LINK) {
            showPairingLinkDialog();
        }
    }

    private void refresh() {
        boolean enabled = ClinkPrefs.isEnabled(this);
        updating = true;
        try {
            masterSwitch.control.setChecked(enabled);
            imagesRow.control.setChecked(ClinkPrefs.isSyncImages(this));
        } finally {
            updating = false;
        }
        List<PairedDesktop> desktops = null;
        boolean loadError = false;
        try {
            desktops = ClinkStorage.pairedStore(this).list();
        } catch (IOException unreadable) {
            loadError = true;
        }
        renderStatus(ClinkService.snapshot(), enabled, desktops);
        fillPairedList(desktops, loadError);
        applyOptionsEnabled(enabled);
    }

    private void applyOptionsEnabled(boolean enabled) {
        float sectionAlpha = enabled ? 1f : DISABLED_SECTION_ALPHA;
        statusCard.setActionEnabled(enabled);
        syncOptionsTitle.setAlpha(sectionAlpha);
        imagesRow.setEnabled(enabled);
        pairTitle.setAlpha(sectionAlpha);
        ClinkSettingsViews.setEnabled(scanRow, enabled);
        ClinkSettingsViews.setEnabled(pairRow, enabled);
        pairedTitle.setAlpha(sectionAlpha);
        for (View row : pairedRows) {
            ClinkSettingsViews.setEnabled(row, enabled);
        }
    }

    private void renderStatus(ClinkService.Snapshot state, boolean enabled,
            List<PairedDesktop> desktops) {
        PairedDesktop singleDesktop = (desktops != null && desktops.size() == 1)
                ? desktops.get(0)
                : null;
        String removeLabel = singleDesktop != null ? "Remove" : null;
        View.OnClickListener removeListener = singleDesktop != null
                ? view -> confirmRemoveDesktop(singleDesktop)
                : null;

        if (!TlsSupport.isAvailable()) {
            statusCard.update(
                    "Clink is unavailable",
                    "Requires Android 10 or newer.",
                    ClinkPalette.StatusTone.WARNING);
        } else if (!enabled) {
            String summary = singleDesktop != null
                    ? "Paired with " + singleDesktop.name + ". Turn on Use Clink to sync."
                    : "Turn on Use Clink to sync your clipboard on the same network.";
            statusCard.update(
                    "Sync is off",
                    summary,
                    ClinkPalette.StatusTone.NEUTRAL,
                    removeLabel,
                    removeListener);
        } else if (state.error != null) {
            statusCard.update(
                    "Connection issue",
                    state.error,
                    ClinkPalette.StatusTone.WARNING,
                    removeLabel,
                    removeListener);
        } else if (!state.running) {
            statusCard.update(
                    "Starting Clink",
                    singleDesktop != null
                            ? "Getting ready to connect to " + singleDesktop.name + "."
                            : "Getting ready to connect.",
                    ClinkPalette.StatusTone.NEUTRAL,
                    removeLabel,
                    removeListener);
        } else if (state.pairingWindowOpen) {
            statusCard.update(
                    "Ready to pair",
                    "Start pairing on your computer.",
                    ClinkPalette.StatusTone.INFO,
                    removeLabel,
                    removeListener);
        } else if (state.sessions > 0) {
            String connectedName = (state.connectedDesktopName != null && !state.connectedDesktopName.isEmpty())
                    ? state.connectedDesktopName
                    : (singleDesktop != null ? singleDesktop.name : null);
            String title = connectedName != null
                    ? "Connected to " + connectedName
                    : "Connected";
            statusCard.update(
                    title,
                    "Copy on either device and paste on the other.",
                    ClinkPalette.StatusTone.INFO,
                    removeLabel,
                    removeListener);
        } else if (desktops != null && desktops.isEmpty()) {
            statusCard.update(
                    "No computer paired",
                    "Scan the QR code on your computer or use Pair with pairing link below.",
                    ClinkPalette.StatusTone.NEUTRAL);
        } else {
            String title = singleDesktop != null
                    ? "Waiting for " + singleDesktop.name
                    : "Waiting for a computer";
            statusCard.update(
                    title,
                    state.advertised
                            ? "Open Gboard Clink on your computer on the same network."
                            : "Check that this phone and your computer are on the same network.",
                    ClinkPalette.StatusTone.NEUTRAL,
                    removeLabel,
                    removeListener);
        }
    }

    private void fillPairedList(List<PairedDesktop> desktops, boolean loadError) {
        if (loadError || desktops == null) {
            lastPairedSignature = null;
            pairedRows.clear();
            pairedList.removeAllViews();
            pairedTitle.setVisibility(View.VISIBLE);
            pairedList.setVisibility(View.VISIBLE);
            pairedList.addView(ClinkSettingsViews.detail(this, palette, 0,
                    "Paired computers unavailable", "The list of paired computers cannot be read."));
            return;
        }
        // When 0 or 1 computer is paired, the status card already owns the state and Remove pill,
        // avoiding a duplicate computer card on screen.
        if (desktops.size() <= 1) {
            lastPairedSignature = null;
            pairedRows.clear();
            pairedList.removeAllViews();
            pairedTitle.setVisibility(View.GONE);
            pairedList.setVisibility(View.GONE);
            return;
        }
        pairedTitle.setVisibility(View.VISIBLE);
        pairedList.setVisibility(View.VISIBLE);
        String signature = buildPairedSignature(desktops);
        if (signature.equals(lastPairedSignature)) {
            return;
        }
        lastPairedSignature = signature;
        pairedRows.clear();
        pairedList.removeAllViews();
        for (PairedDesktop desktop : desktops) {
            String shortId = desktop.fingerprint.length() >= 8
                    ? desktop.fingerprint.substring(0, 8)
                    : desktop.fingerprint;
            View row = ClinkSettingsViews.action(this, palette, 0, desktop.name,
                    "ID " + shortId, "Remove");
            row.setContentDescription("Remove " + desktop.name);
            row.setOnClickListener(view -> confirmRemoveDesktop(desktop));
            pairedRows.add(row);
            pairedList.addView(row);
        }
    }

    private void confirmRemoveDesktop(PairedDesktop desktop) {
        dismissActiveDialog();
        activeDialog = ClinkDialogs.confirmRemoval(this, palette, desktop.name,
                () -> {
                    ClinkService.revoke(this, desktop.desktopId);
                    lastPairedSignature = null;
                    refresh();
                });
    }

    private static String buildPairedSignature(List<PairedDesktop> desktops) {
        StringBuilder sb = new StringBuilder();
        for (PairedDesktop desktop : desktops) {
            sb.append(desktop.desktopId)
                    .append('|')
                    .append(desktop.name)
                    .append('|')
                    .append(desktop.fingerprint)
                    .append(';');
        }
        return sb.toString();
    }
}
