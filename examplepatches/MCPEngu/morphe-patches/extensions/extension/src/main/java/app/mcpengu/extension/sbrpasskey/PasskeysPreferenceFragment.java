package app.mcpengu.extension.sbrpasskey;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.format.DateFormat;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.sec.android.app.sbrowser.common.settings.PreferenceFragmentCustom;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import app.mcpengu.extension.sbraccount.SamsungPassBridge;

/**
 * One UI settings sub-screen for managing built-in non-root passkeys, provider routing mode,
 * encrypted backup export/import, and third-party password manager allowlist metadata.
 */
public class PasskeysPreferenceFragment extends PreferenceFragmentCustom {
    private static final String TAG = "app.mcpengu.sbr.Passkey";
    private static final int REQ_CREATE_AUTOBACKUP_FILE = 9411;
    private static final int REQ_RESTORE_BACKUP_FILE = 9412;

    private Object mRadioAuto;
    private Object mRadioBuiltin;
    private Object mRadioCredMan;
    private Object mRadioOff;
    private Object mHardwareKeyPref;
    private Object mHardwareAuthGatePref;
    private Object mAutoBackupPref;
    private Object mProviderStatusPref;
    private Object mPkgSigPref;
    private String mPendingBackupPassphrase;
    private final List<Object> mDynamicSavedPrefs = new ArrayList<>();
    private Object mSavedCategory;
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());
    private boolean mFirstResume = true;
    private volatile boolean mDestroyed = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mDestroyed = false;
        Activity activity = PasskeysPreferenceRow.activityOf(this);
        if (activity == null) return;

        int emptyXml = PasskeysPreferenceRow.resolveResId(activity, "empty_preference_screen", "xml");
        if (emptyXml != 0) {
            PasskeysPreferenceRow.invoke(this, "addPreferencesFromResource", emptyXml);
        }

        Object screen = PasskeysPreferenceRow.invoke(this, "getPreferenceScreen");
        if (screen == null) return;

        buildPreferences(activity, screen);
        refreshUi(activity, screen);
        loadAsyncAndRefresh(activity, screen);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    }

    @Override
    public void onStart() {
        super.onStart();
        Activity activity = PasskeysPreferenceRow.activityOf(this);
        if (activity != null) activity.setTitle("Passkeys");
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity activity = PasskeysPreferenceRow.activityOf(this);
        if (activity != null) activity.setTitle("Passkeys");
        if (mFirstResume) {
            mFirstResume = false;
            return;
        }
        Object screen = PasskeysPreferenceRow.invoke(this, "getPreferenceScreen");
        if (activity != null && screen != null) {
            refreshUi(activity, screen);
            loadAsyncAndRefresh(activity, screen);
        }
    }

    @Override
    public void onDestroy() {
        mDestroyed = true;
        mPendingBackupPassphrase = null;
        super.onDestroy();
    }

    @Override
    public String getScreenID() {
        return "581";
    }

    @Override
    public String getNavigateUpID() {
        return "";
    }

    private void buildPreferences(final Activity activity, final Object screen) {
        Context prefCtx = PasskeysPreferenceRow.contextFromScreen(screen, activity);
        String basePkg = PasskeysPreferenceRow.sbrowserBasePackage();

        // 1. Description
        try {
            Object desc = Class.forName(basePkg + ".common.settings.DescriptionPreference")
                    .getConstructor(Context.class)
                    .newInstance(prefCtx);
            PasskeysPreferenceRow.invoke(desc, "setTitle",
                    (Object) "Manage passkey routing for non-root Samsung Browser. Unpatched Android Credential Manager providers (such as Samsung Pass or Bitwarden) reject re-signed browser signatures, so Auto automatically uses the built-in Knox Vault passkey authenticator. Bitwarden users can also install the official Bitwarden Chrome Extension from the Chrome Web Store to use Bitwarden passkeys directly.");
            PasskeysPreferenceRow.invoke(screen, "addPreference", desc);
        } catch (Throwable t) {
            Log.w(TAG, "DescriptionPreference init failed", t);
        }

        // 2. Provider mode category
        addCategory(prefCtx, screen, "Passkey provider");
        mRadioAuto = addRadio(activity, prefCtx, screen, "passkey_mode_auto",
                "Auto (Recommended)",
                "Use third-party CredMan if trusted, otherwise built-in vault",
                () -> onSelectMode(activity, screen, PasskeyAuthenticator.MODE_AUTO));
        mRadioBuiltin = addRadio(activity, prefCtx, screen, "passkey_mode_builtin",
                "Built-in vault only",
                "Always save and sign passkeys in Samsung Browser's encrypted vault",
                () -> onSelectMode(activity, screen, PasskeyAuthenticator.MODE_BUILTIN));
        mRadioCredMan = addRadio(activity, prefCtx, screen, "passkey_mode_credman",
                "Third-party CredMan only",
                "Delegate all passkeys to Android Credential Manager",
                () -> onSelectMode(activity, screen, PasskeyAuthenticator.MODE_CREDMAN_ONLY));
        mRadioOff = addRadio(activity, prefCtx, screen, "passkey_mode_off",
                "Off",
                "Disable WebAuthn / passkeys in this browser",
                () -> onSelectMode(activity, screen, PasskeyAuthenticator.MODE_DISABLED));

        // 3. Key storage security category
        addCategory(prefCtx, screen, "Key storage");
        mHardwareKeyPref = addPref(prefCtx, screen, "passkey_hardware_backed",
                "Key storage mode",
                getHardwareKeySummary(activity),
                () -> toggleStorageMode(activity, screen));
        mHardwareAuthGatePref = addPref(prefCtx, screen, "passkey_hardware_auth_gate",
                "Hardware authentication gate",
                getHardwareAuthGateSummary(activity),
                () -> {
                    boolean next = !PasskeyCryptoStore.isHardwareAuthGateEnabled(activity);
                    PasskeyCryptoStore.setHardwareAuthGateEnabled(activity, next);
                    refreshUi(activity, screen);
                });

        // 4. Saved built-in passkeys category (hidden until at least one passkey exists)
        mSavedCategory = addCategory(prefCtx, screen, "Saved built-in passkeys");
        setCategoryVisible(mSavedCategory, false);

        // 5. Backup & recovery category
        addCategory(prefCtx, screen, "Backup & recovery");
        mAutoBackupPref = addPref(prefCtx, screen, "passkey_auto_backup",
                "Automatic backup file",
                getAutoBackupSummary(activity),
                () -> onAutoBackupClicked(activity, screen));
        addPref(prefCtx, screen, "passkey_restore_file",
                "Restore from backup file",
                "Import passkeys from a backup file after Clear Data or reinstall",
                () -> launchRestoreFilePicker(activity));
        addPref(prefCtx, screen, "passkey_export_backup",
                "Export encrypted backup (clipboard)",
                "Encrypt saved passkeys with a passphrase and copy to clipboard",
                () -> showExportDialog(activity));
        addPref(prefCtx, screen, "passkey_import_backup",
                "Import encrypted backup (clipboard)",
                "Restore passkeys from an encrypted JSON backup",
                () -> showImportDialog(activity, screen));

        // 6. Third-party password manager diagnostics (populated asynchronously)
        addCategory(prefCtx, screen, "Third-party password managers");
        mProviderStatusPref = addPref(prefCtx, screen, "passkey_provider_status",
                "Active system providers",
                "Loading…",
                () -> {
                    SamsungPassBridge.clearCredManRejectionCache(activity);
                    Toast.makeText(activity, "CredMan provider trust cache reset", Toast.LENGTH_SHORT).show();
                    loadAsyncAndRefresh(activity, screen);
                });
        mPkgSigPref = addPref(prefCtx, screen, "passkey_pkg_sig",
                "Browser package & signing SHA-256",
                activity.getPackageName(),
                () -> PasskeyCryptoStore.runOnVaultExecutor(() -> {
                    final String sha = PasskeyCryptoStore.getRuntimeSigningCertSha256(activity);
                    mMainHandler.post(() -> {
                        if (!mDestroyed && !activity.isFinishing()) {
                            copyToClipboard(activity, "SHA-256 fingerprint", sha);
                        }
                    });
                }));
        addPref(prefCtx, screen, "passkey_copy_json",
                "Copy privileged_apps JSON",
                "For custom privileged apps or Bitwarden patch options",
                () -> PasskeyCryptoStore.runOnVaultExecutor(() -> {
                    final String json = PasskeyCryptoStore.buildPrivilegedAppJson(activity);
                    mMainHandler.post(() -> {
                        if (!mDestroyed && !activity.isFinishing()) {
                            copyToClipboard(activity, "privileged_apps JSON", json);
                        }
                    });
                }));
        addPref(prefCtx, screen, "passkey_system_settings",
                "Open Android autofill & passkey settings",
                "Choose your system Autofill and Credential Manager service",
                () -> openSystemAutofillSettings(activity));
    }

    private void loadAsyncAndRefresh(final Activity activity, final Object screen) {
        final Context appCtx = activity.getApplicationContext();
        PasskeyCryptoStore.runOnVaultExecutor(() -> {
            final List<PasskeyCryptoStore.PasskeyRecord> records = PasskeyCryptoStore.listAll(appCtx);
            PasskeyCryptoStore.getVaultKeySecurityLevel(appCtx);
            PasskeyCryptoStore.getAutoBackupStatus(appCtx);
            final String autofillLabel = SamsungPassBridge.getActiveAutofillServiceLabel(appCtx);
            final String credManLabel = SamsungPassBridge.getCredManTrustDiagnosis(appCtx);
            final String sha = PasskeyCryptoStore.getRuntimeSigningCertSha256(appCtx);

            mMainHandler.post(() -> {
                if (mDestroyed || activity.isFinishing()) return;
                if (mProviderStatusPref != null) {
                    PasskeysPreferenceRow.invoke(mProviderStatusPref, "setSummary",
                            (Object) ("Autofill: " + autofillLabel + "\nCredMan: " + credManLabel));
                }
                if (mPkgSigPref != null) {
                    PasskeysPreferenceRow.invoke(mPkgSigPref, "setSummary",
                            (Object) (activity.getPackageName() + "\n" + sha));
                }
                refreshUiWithRecords(activity, screen, records);
            });
        });
    }

    private void onSelectMode(Activity activity, Object screen, int mode) {
        PasskeyAuthenticator.setPasskeyMode(activity, mode);
        refreshUi(activity, screen);
    }

    private void refreshUi(Activity activity, Object screen) {
        refreshUiWithRecords(activity, screen, PasskeyCryptoStore.getCachedListIfWarm());
    }

    private void refreshUiWithRecords(
            Activity activity, Object screen, List<PasskeyCryptoStore.PasskeyRecord> cachedRecords) {
        int mode = PasskeyAuthenticator.getPasskeyMode(activity);
        setChecked(mRadioAuto, mode == PasskeyAuthenticator.MODE_AUTO);
        setChecked(mRadioBuiltin, mode == PasskeyAuthenticator.MODE_BUILTIN);
        setChecked(mRadioCredMan, mode == PasskeyAuthenticator.MODE_CREDMAN_ONLY);
        setChecked(mRadioOff, mode == PasskeyAuthenticator.MODE_DISABLED);

        if (mHardwareKeyPref != null) {
            PasskeysPreferenceRow.invoke(mHardwareKeyPref, "setSummary", (Object) getHardwareKeySummary(activity));
        }
        if (mHardwareAuthGatePref != null) {
            PasskeysPreferenceRow.invoke(
                    mHardwareAuthGatePref, "setSummary", (Object) getHardwareAuthGateSummary(activity));
        }
        if (mAutoBackupPref != null) {
            PasskeysPreferenceRow.invoke(
                    mAutoBackupPref, "setSummary", (Object) getAutoBackupSummary(activity));
        }

        Context prefCtx = PasskeysPreferenceRow.contextFromScreen(screen, activity);
        rebuildSavedPasskeys(activity, prefCtx, screen, cachedRecords);
    }

    private void toggleStorageMode(final Activity activity, final Object screen) {
        boolean isDeviceBound = PasskeyCryptoStore.STORAGE_MODE_DEVICE_BOUND.equals(
                PasskeyCryptoStore.getStorageMode(activity));
        if (isDeviceBound) {
            PasskeyCryptoStore.setStorageMode(activity, PasskeyCryptoStore.STORAGE_MODE_RECOVERABLE);
            refreshUi(activity, screen);
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle("Switch to device-bound only?")
                .setMessage("New passkeys will be locked inside the Knox Vault chip and cannot be backed up or recovered if you clear app data or uninstall the browser.")
                .setPositiveButton("Use device-bound", (d, w) -> {
                    PasskeyCryptoStore.setStorageMode(activity, PasskeyCryptoStore.STORAGE_MODE_DEVICE_BOUND);
                    refreshUi(activity, screen);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String getHardwareKeySummary(Context ctx) {
        String vaultLvl = PasskeyCryptoStore.getCachedVaultKeySecurityLevel(ctx);
        String vaultLabel = "strongbox".equals(vaultLvl)
                ? "StrongBox (Knox Vault)"
                : ("tee".equals(vaultLvl) ? "Hardware TEE" : "Software fallback");
        if (PasskeyCryptoStore.STORAGE_MODE_DEVICE_BOUND.equals(PasskeyCryptoStore.getStorageMode(ctx))) {
            return "Device-bound only • Non-exportable Knox Vault keys (lost on Clear Data / Uninstall)\nVault key: "
                    + vaultLabel;
        }
        return "Recoverable • Knox Vault encrypted + auto-backup\nVault key: " + vaultLabel;
    }

    private static String getHardwareAuthGateSummary(Context ctx) {
        if (!PasskeyCryptoStore.isHardwareAuthGateEnabled(ctx)) {
            return "Disabled • App-level verification prompt only";
        }
        if (!PasskeyCryptoStore.isDeviceSecure(ctx)) {
            return "Waiting for screen lock • Set a PIN or fingerprint in Android Settings";
        }
        if (PasskeyCryptoStore.canAuthenticateStrongBiometric(ctx)) {
            return PasskeyCryptoStore.STORAGE_MODE_DEVICE_BOUND.equals(PasskeyCryptoStore.getStorageMode(ctx))
                    ? "Enabled • Per-signature BiometricPrompt CryptoObject (Knox Vault)"
                    : "Enabled • Strong biometric / PIN required (no weak face unlock)";
        }
        return "Enabled • Hardware AuthToken (Strong biometric / PIN)";
    }

    private static String getAutoBackupSummary(Context ctx) {
        PasskeyCryptoStore.AutoBackupStatus st = PasskeyCryptoStore.getCachedAutoBackupStatus(ctx);
        if (st == null) {
            return "Active • Loading status…";
        }
        if (!st.configured) {
            return "Not configured • Set up to survive Clear Data & Reinstall";
        }
        String name = st.displayName.isEmpty() ? "sbrowser-passkeys-backup.enc" : st.displayName;
        if (!st.lastError.isEmpty()) {
            return "Sync error • " + name + "\n" + st.lastError;
        }
        String timeStr = st.lastSyncedAtMs > 0
                ? DateFormat.getMediumDateFormat(ctx).format(new Date(st.lastSyncedAtMs))
                        + " " + DateFormat.getTimeFormat(ctx).format(new Date(st.lastSyncedAtMs))
                : "Pending";
        return "Active • " + name + "\nLast synced: " + timeStr + " • " + st.lastSyncedCount + " passkey(s)";
    }

    private void onAutoBackupClicked(final Activity activity, final Object screen) {
        PasskeyCryptoStore.AutoBackupStatus cached = PasskeyCryptoStore.getCachedAutoBackupStatus(activity);
        if (cached != null) {
            showAutoBackupDialog(activity, screen, cached);
            return;
        }
        PasskeyCryptoStore.runOnVaultExecutor(() -> {
            final PasskeyCryptoStore.AutoBackupStatus st = PasskeyCryptoStore.getAutoBackupStatus(activity);
            mMainHandler.post(() -> {
                if (!mDestroyed && !activity.isFinishing()) {
                    showAutoBackupDialog(activity, screen, st);
                }
            });
        });
    }

    private void showAutoBackupDialog(
            final Activity activity, final Object screen, PasskeyCryptoStore.AutoBackupStatus st) {
        if (!st.configured) {
            showSetupAutoBackupDialog(activity);
            return;
        }
        String name = st.displayName.isEmpty() ? "sbrowser-passkeys-backup.enc" : st.displayName;
        new AlertDialog.Builder(activity)
                .setTitle("Automatic backup file")
                .setMessage("File: " + name + "\nSynced passkeys: " + st.lastSyncedCount
                        + (st.lastError.isEmpty() ? "" : "\nLast error: " + st.lastError))
                .setPositiveButton("Back up now", (d, w) -> {
                    Toast.makeText(activity, "Backing up…", Toast.LENGTH_SHORT).show();
                    PasskeyCryptoStore.runOnVaultExecutor(() -> {
                        final PasskeyCryptoStore.AutoBackupStatus updated =
                                PasskeyCryptoStore.syncAutoBackupNow(activity);
                        mMainHandler.post(() -> {
                            if (mDestroyed || activity.isFinishing()) return;
                            if (updated.lastError.isEmpty()) {
                                Toast.makeText(activity,
                                        "Backed up " + updated.lastSyncedCount + " passkey(s)",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(activity,
                                        "Backup failed: " + updated.lastError,
                                        Toast.LENGTH_LONG).show();
                            }
                            refreshUi(activity, screen);
                        });
                    });
                })
                .setNeutralButton("Change file", (d, w) -> showSetupAutoBackupDialog(activity))
                .setNegativeButton("Disable", (d, w) -> PasskeyCryptoStore.runOnVaultExecutor(() -> {
                    PasskeyCryptoStore.disableAutoBackup(activity);
                    mMainHandler.post(() -> {
                        if (mDestroyed || activity.isFinishing()) return;
                        Toast.makeText(activity, "Automatic backup disabled", Toast.LENGTH_SHORT).show();
                        refreshUi(activity, screen);
                    });
                }))
                .show();
    }

    private void showSetupAutoBackupDialog(final Activity activity) {
        final EditText passInput = new EditText(activity);
        passInput.setHint("Recovery passphrase (min 6 chars)");
        passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final EditText confirmInput = new EditText(activity);
        confirmInput.setHint("Confirm passphrase");
        confirmInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        box.setPadding(pad, dp(activity, 8), pad, 0);
        box.addView(passInput);
        box.addView(confirmInput);

        new AlertDialog.Builder(activity)
                .setTitle("Set up automatic backup")
                .setMessage("Choose a recovery passphrase, then pick where to save the encrypted backup file (Documents, SD card, or cloud drive).")
                .setView(box)
                .setPositiveButton("Choose file", (d, w) -> {
                    String p1 = passInput.getText().toString();
                    String p2 = confirmInput.getText().toString();
                    if (p1.length() < 6) {
                        Toast.makeText(activity, "Passphrase must be at least 6 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!p1.equals(p2)) {
                        Toast.makeText(activity, "Passphrases do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    mPendingBackupPassphrase = p1;
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/octet-stream");
                    intent.putExtra(Intent.EXTRA_TITLE, "sbrowser-passkeys-backup.enc");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                    try {
                        startActivityForResult(intent, REQ_CREATE_AUTOBACKUP_FILE);
                    } catch (Throwable t) {
                        mPendingBackupPassphrase = null;
                        Toast.makeText(activity, "No file picker available", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void launchRestoreFilePicker(final Activity activity) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQ_RESTORE_BACKUP_FILE);
        } catch (Throwable t) {
            Toast.makeText(activity, "No file picker available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        final Activity activity = PasskeysPreferenceRow.activityOf(this);
        if (activity == null) {
            mPendingBackupPassphrase = null;
            return;
        }
        if (requestCode == REQ_CREATE_AUTOBACKUP_FILE) {
            String pass = mPendingBackupPassphrase;
            mPendingBackupPassphrase = null;
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || pass == null) {
                return;
            }
            Uri uri = data.getData();
            try {
                activity.getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Throwable ignored) {
            }
            Toast.makeText(activity, "Setting up auto-backup…", Toast.LENGTH_SHORT).show();
            final Uri targetUri = uri;
            final String targetPass = pass;
            PasskeyCryptoStore.runOnVaultExecutor(() -> {
                try {
                    final PasskeyCryptoStore.AutoBackupStatus st =
                            PasskeyCryptoStore.configureAutoBackup(activity, targetUri, targetPass);
                    mMainHandler.post(() -> {
                        if (mDestroyed || activity.isFinishing()) return;
                        if (st.lastError.isEmpty()) {
                            Toast.makeText(activity,
                                    "Auto-backup enabled (" + st.lastSyncedCount + " passkey(s))",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(activity,
                                    "Auto-backup error: " + st.lastError,
                                    Toast.LENGTH_LONG).show();
                        }
                        Object screen = PasskeysPreferenceRow.invoke(PasskeysPreferenceFragment.this, "getPreferenceScreen");
                        if (screen != null) refreshUi(activity, screen);
                    });
                } catch (final Throwable t) {
                    mMainHandler.post(() -> {
                        if (mDestroyed || activity.isFinishing()) return;
                        Toast.makeText(activity, "Setup failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            });
        } else if (requestCode == REQ_RESTORE_BACKUP_FILE) {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            Uri uri = data.getData();
            try {
                activity.getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Throwable ignored) {
            }
            showRestorePassphraseDialog(activity, uri);
        }
    }

    private void showRestorePassphraseDialog(final Activity activity, final Uri uri) {
        final EditText passInput = new EditText(activity);
        passInput.setHint("Recovery passphrase");
        passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final CheckBox linkAutoBackup = new CheckBox(activity);
        linkAutoBackup.setText("Also use this file for automatic backups");
        linkAutoBackup.setChecked(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        box.setPadding(pad, dp(activity, 8), pad, 0);
        box.addView(passInput);
        box.addView(linkAutoBackup);

        new AlertDialog.Builder(activity)
                .setTitle("Restore from backup file")
                .setView(box)
                .setPositiveButton("Restore", (d, w) -> {
                    final String pass = passInput.getText().toString();
                    final boolean link = linkAutoBackup.isChecked();
                    Toast.makeText(activity, "Restoring…", Toast.LENGTH_SHORT).show();
                    PasskeyCryptoStore.runOnVaultExecutor(() -> {
                        try {
                            final int count = PasskeyCryptoStore.restoreFromBackupFile(
                                    activity, uri, pass, link);
                            mMainHandler.post(() -> {
                                if (mDestroyed || activity.isFinishing()) return;
                                Toast.makeText(activity,
                                        "Restored " + count + " passkey(s)",
                                        Toast.LENGTH_SHORT).show();
                                Object screen = PasskeysPreferenceRow.invoke(
                                        PasskeysPreferenceFragment.this, "getPreferenceScreen");
                                if (screen != null) refreshUi(activity, screen);
                            });
                        } catch (final Throwable t) {
                            mMainHandler.post(() -> {
                                if (mDestroyed || activity.isFinishing()) return;
                                Toast.makeText(activity,
                                        "Restore failed: " + t.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void rebuildSavedPasskeys(
            final Activity activity,
            Context prefCtx,
            final Object screen,
            List<PasskeyCryptoStore.PasskeyRecord> records) {
        for (Object p : mDynamicSavedPrefs) {
            if (mSavedCategory != null) {
                PasskeysPreferenceRow.invoke(mSavedCategory, "removePreference", p);
            }
            PasskeysPreferenceRow.invoke(screen, "removePreference", p);
        }
        mDynamicSavedPrefs.clear();

        if (records == null || records.isEmpty()) {
            // Nothing saved yet: keep the whole "Saved built-in passkeys" section out of the
            // screen instead of showing a section header plus an empty placeholder card.
            setCategoryVisible(mSavedCategory, false);
            return;
        }
        setCategoryVisible(mSavedCategory, true);

        java.text.DateFormat dateFormat = DateFormat.getMediumDateFormat(activity);
        for (final PasskeyCryptoStore.PasskeyRecord rec : records) {
            String acct = (rec.userName != null && !rec.userName.isEmpty())
                    ? rec.userName
                    : (rec.userDisplayName != null && !rec.userDisplayName.isEmpty() ? rec.userDisplayName : "Passkey");
            String date = rec.createdAtMs > 0
                    ? dateFormat.format(new Date(rec.createdAtMs))
                    : "";
            String summary = acct + " • " + rec.getFullSecuritySummary() + " • uses: " + rec.signCount
                    + (date.isEmpty() ? "" : " • " + date);
            Object p = createPref(prefCtx, "pk_" + rec.credentialIdB64, rec.rpId, summary,
                    () -> showPasskeyDetailsDialog(activity, screen, rec));
            if (p != null) {
                addPreferenceAfterCategory(screen, mSavedCategory, p);
                mDynamicSavedPrefs.add(p);
            }
        }
    }

    private static void setCategoryVisible(Object category, boolean visible) {
        if (category == null) return;
        PasskeysPreferenceRow.invoke(category, "setVisible", Boolean.valueOf(visible));
    }

    private void addPreferenceAfterCategory(Object screen, Object category, Object pref) {
        // Adding to screen places it cleanly; PreferenceGroup preserves insertion order if added at build,
        // or we remove and re-add trailing categories? Even simpler: add directly to PreferenceCategory!
        if (category != null) {
            Object added = PasskeysPreferenceRow.invoke(category, "addPreference", pref);
            if (Boolean.TRUE.equals(added)) return;
        }
        PasskeysPreferenceRow.invoke(screen, "addPreference", pref);
    }

    private void showPasskeyDetailsDialog(
            final Activity activity, final Object screen, final PasskeyCryptoStore.PasskeyRecord rec) {
        String created = rec.createdAtMs > 0
                ? DateFormat.getMediumDateFormat(activity).format(new Date(rec.createdAtMs))
                : "Unknown";
        String msg = "Site (RP ID): " + rec.rpId
                + "\nAccount: " + rec.userName
                + "\nDisplay name: " + rec.userDisplayName
                + "\nStorage: " + rec.getSecurityLabel()
                + "\nHardware auth gate: " + rec.getAuthBindingLabel()
                + "\nSign count: " + rec.signCount
                + "\nCreated: " + created
                + "\nCredential ID: " + rec.credentialIdB64;

        new AlertDialog.Builder(activity)
                .setTitle("Passkey details")
                .setMessage(msg)
                .setPositiveButton("Delete", (d, w) -> PasskeyCryptoStore.runOnVaultExecutor(() -> {
                    PasskeyCryptoStore.deleteById(activity, rec.credentialIdB64);
                    mMainHandler.post(() -> {
                        if (mDestroyed || activity.isFinishing()) return;
                        Toast.makeText(activity, "Passkey deleted", Toast.LENGTH_SHORT).show();
                        refreshUi(activity, screen);
                    });
                }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showExportDialog(final Activity activity) {
        final EditText passInput = new EditText(activity);
        passInput.setHint("Backup passphrase (min 8 characters)");
        passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        final EditText confirmInput = new EditText(activity);
        confirmInput.setHint("Confirm passphrase");
        confirmInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        box.setPadding(pad, dp(activity, 8), pad, 0);
        box.addView(passInput);
        box.addView(confirmInput);

        new AlertDialog.Builder(activity)
                .setTitle("Export encrypted backup")
                .setMessage("Enter a passphrase (at least 8 characters) to encrypt your saved passkey private keys.")
                .setView(box)
                .setPositiveButton("Export & Copy", (d, w) -> {
                    final String pass = passInput.getText().toString();
                    final String confirm = confirmInput.getText().toString();
                    if (pass.length() < 8) {
                        Toast.makeText(activity, "Passphrase must be at least 8 characters", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (!pass.equals(confirm)) {
                        Toast.makeText(activity, "Passphrases do not match", Toast.LENGTH_LONG).show();
                        return;
                    }
                    PasskeyCryptoStore.runOnVaultExecutor(() -> {
                        try {
                            final String json = PasskeyCryptoStore.exportEncryptedBackup(activity, pass);
                            mMainHandler.post(() -> {
                                if (!mDestroyed && !activity.isFinishing()) {
                                    copyToClipboard(activity, "Passkey backup", json);
                                }
                            });
                        } catch (final Throwable t) {
                            mMainHandler.post(() -> {
                                if (!mDestroyed && !activity.isFinishing()) {
                                    Toast.makeText(activity,
                                            "Export failed: " + t.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showImportDialog(final Activity activity, final Object screen) {
        final EditText jsonInput = new EditText(activity);
        jsonInput.setHint("Paste encrypted backup JSON");
        jsonInput.setMinLines(3);
        jsonInput.setMaxLines(6);

        final EditText passInput = new EditText(activity);
        passInput.setHint("Backup passphrase");
        passInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        box.setPadding(pad, dp(activity, 8), pad, 0);
        box.addView(jsonInput);
        box.addView(passInput);

        new AlertDialog.Builder(activity)
                .setTitle("Import encrypted backup")
                .setView(box)
                .setPositiveButton("Import", (d, w) -> {
                    final String json = jsonInput.getText().toString();
                    final String pass = passInput.getText().toString();
                    PasskeyCryptoStore.runOnVaultExecutor(() -> {
                        try {
                            final int count = PasskeyCryptoStore.importEncryptedBackup(activity, json, pass);
                            mMainHandler.post(() -> {
                                if (mDestroyed || activity.isFinishing()) return;
                                Toast.makeText(activity,
                                        "Imported " + count + " passkey(s)",
                                        Toast.LENGTH_SHORT).show();
                                refreshUi(activity, screen);
                            });
                        } catch (final Throwable t) {
                            mMainHandler.post(() -> {
                                if (mDestroyed || activity.isFinishing()) return;
                                Toast.makeText(activity,
                                        "Import failed: " + t.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void copyToClipboard(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (Build.VERSION.SDK_INT >= 33) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
                Toast.makeText(ctx, label + " copied", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            Toast.makeText(ctx, "Copy failed", Toast.LENGTH_SHORT).show();
        }
    }

    private static void openSystemAutofillSettings(Activity activity) {
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
        } catch (Throwable t) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Throwable ignored) {
            }
        }
    }

    private Object addCategory(Context prefCtx, Object screen, String title) {
        try {
            Object cat = Class.forName("androidx.preference.PreferenceCategory")
                    .getConstructor(Context.class)
                    .newInstance(prefCtx);
            PasskeysPreferenceRow.invoke(cat, "setTitle", (Object) title);
            PasskeysPreferenceRow.invoke(screen, "addPreference", cat);
            return cat;
        } catch (Throwable t) {
            Log.w(TAG, "addCategory failed", t);
            return null;
        }
    }

    private Object addRadio(
            Activity activity, Context prefCtx, Object screen, String key,
            String title, String summary, Runnable onClick) {
        try {
            String basePkg = PasskeysPreferenceRow.sbrowserBasePackage();
            Object radio = Class.forName(basePkg + ".settings.CheckBoxPreferenceRadio")
                    .getConstructor(Context.class, String.class, String.class, Class.class)
                    .newInstance(prefCtx, title, key, PasskeysPreferenceFragment.class);
            PasskeysPreferenceRow.invoke(radio, "setPreferenceSummary", (Object) summary);
            PasskeysPreferenceRow.setClickListener(radio, onClick);
            PasskeysPreferenceRow.invoke(screen, "addPreference", radio);
            return radio;
        } catch (Throwable t) {
            Log.w(TAG, "CheckBoxPreferenceRadio fallback to Preference", t);
            return addPref(prefCtx, screen, key, title, summary, onClick);
        }
    }

    private Object addPref(
            Context prefCtx, Object screen, String key, String title, String summary, Runnable onClick) {
        Object p = createPref(prefCtx, key, title, summary, onClick);
        if (p != null) {
            PasskeysPreferenceRow.invoke(screen, "addPreference", p);
        }
        return p;
    }

    private Object createPref(
            Context prefCtx, String key, String title, String summary, Runnable onClick) {
        try {
            Object p = Class.forName("androidx.preference.Preference")
                    .getConstructor(Context.class)
                    .newInstance(prefCtx);
            PasskeysPreferenceRow.invoke(p, "setKey", (Object) key);
            PasskeysPreferenceRow.invoke(p, "setPersistent", Boolean.FALSE);
            PasskeysPreferenceRow.invoke(p, "setTitle", (Object) title);
            if (summary != null) {
                PasskeysPreferenceRow.invoke(p, "setSummary", (Object) summary);
            }
            if (onClick != null) {
                PasskeysPreferenceRow.setClickListener(p, onClick);
            }
            return p;
        } catch (Throwable t) {
            Log.w(TAG, "createPref failed", t);
            return null;
        }
    }

    private static void setChecked(Object radio, boolean checked) {
        if (radio != null) {
            PasskeysPreferenceRow.invoke(radio, "setChecked", checked);
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
