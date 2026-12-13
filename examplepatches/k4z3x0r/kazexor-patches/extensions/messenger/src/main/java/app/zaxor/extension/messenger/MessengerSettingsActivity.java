/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Full-screen edge-to-edge native Activity hosting the Messenger X0R Studio v5 Control Hub.
 * Supports smooth Category Drill-Down back-stack navigation and 100% Non-Root SAF file imports
 * (custom fonts, custom tab PNG icons, and custom chat sounds) without storage permissions.
 */
public final class MessengerSettingsActivity extends Activity {
    private static final int REQ_SAF_IMPORT = 0x5A77;
    private static final int REQ_VAULT_KEYGUARD = 0x5A78;
    private static final String STATE_PENDING_SAF_DEST = "zaxor_state_saf_dest";

    private static final long MAX_FONT_BYTES = 20L * 1024 * 1024;
    private static final long MAX_TAB_ICON_BYTES = 512L * 1024;
    private static final long MAX_SOUND_BYTES = 2L * 1024 * 1024;

    private static final Map<String, Long> ALLOWED_SAF_FILES;
    static {
        Map<String, Long> m = new HashMap<>();
        m.put("zaxor-custom-font.ttf", MAX_FONT_BYTES);
        m.put("zaxor-custom-font.otf", MAX_FONT_BYTES);
        m.put("zaxor-tab-chats.png", MAX_TAB_ICON_BYTES);
        m.put("zaxor-tab-stories.png", MAX_TAB_ICON_BYTES);
        m.put("zaxor-tab-people.png", MAX_TAB_ICON_BYTES);
        m.put("zaxor-tab-menu.png", MAX_TAB_ICON_BYTES);
        m.put("zaxor-tab-settings.png", MAX_TAB_ICON_BYTES);
        m.put("zaxor-sound-send", MAX_SOUND_BYTES);
        m.put("zaxor-sound-sent", MAX_SOUND_BYTES);
        m.put("zaxor-sound-in_app_message", MAX_SOUND_BYTES);
        m.put("zaxor-sound-new_message", MAX_SOUND_BYTES);
        ALLOWED_SAF_FILES = Collections.unmodifiableMap(m);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService SAF_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-saf-import");
        t.setDaemon(true);
        return t;
    });

    private static final class PendingSafRequest {
        final String mimeType;
        final String destFileName;
        final long maxBytes;
        final Runnable onImported;

        PendingSafRequest(String mimeType, String destFileName, long maxBytes, Runnable onImported) {
            this.mimeType = mimeType;
            this.destFileName = destFileName;
            this.maxBytes = maxBytes;
            this.onImported = onImported;
        }
    }

    private boolean mounted;
    private String pendingVaultDeepLinkThread;
    private Runnable pendingVaultKeyguardCallback;
    private String pendingDestFile;
    private long pendingMaxBytes;
    private volatile Uri deferredSafUri;
    private volatile String deferredSafDest;
    private volatile long deferredSafMax;
    private volatile Runnable deferredSafCallback;
    private static volatile Runnable pendingCallback;
    private static volatile PendingSafRequest inProcessSafRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        MessengerSettings.init(this);
        boolean light = MessengerSettings.resolveUiLight(this);
        setTheme(light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(savedInstanceState);
        MessengerAppLock.applyPreMountSecurity(this);
        if (savedInstanceState != null) {
            String restored = savedInstanceState.getString(STATE_PENDING_SAF_DEST);
            if (isSafeDestFileName(restored)) {
                pendingDestFile = restored;
                pendingMaxBytes = maxBytesForFile(restored);
            }
        }
        captureDeepLinkIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        captureDeepLinkIntent(intent);
        if (mounted && pendingVaultDeepLinkThread != null && !MessengerAppLock.isLockedOrTimedOut()) {
            openPendingVaultDeepLink();
        }
    }

    private void captureDeepLinkIntent(Intent intent) {
        if (intent == null) return;
        Uri data = intent.getData();
        if (data != null && "zaxor-messenger".equalsIgnoreCase(data.getScheme())
                && "recalled-vault".equalsIgnoreCase(data.getHost())) {
            String t = data.getQueryParameter("thread");
            pendingVaultDeepLinkThread = t != null ? t.trim() : "";
        }
    }

    private void openPendingVaultDeepLink() {
        String threadFilter = pendingVaultDeepLinkThread;
        if (threadFilter == null) return;
        pendingVaultDeepLinkThread = null;
        final MessengerSettingsUi ui = new MessengerSettingsUi(this, MessengerSettings.resolveUiLight(this));
        MAIN.post(() -> {
            if (!isFinishing() && !isDestroyed()) {
                MessengerRecalledVaultStudio.show(this, ui, null, threadFilter);
            }
        });
    }

    @SuppressWarnings("deprecation")
    void requestLegacyVaultKeyguard(Runnable onUnlocked) {
        try {
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km == null || !km.isDeviceSecure()) {
                if (onUnlocked != null) onUnlocked.run();
                return;
            }
            Intent confirm = km.createConfirmDeviceCredentialIntent(
                    MessengerI18n.t("Mở khóa Kho tin nhắn thu hồi", "Unlock Recalled Message Vault"),
                    MessengerI18n.t("Nhập mã PIN hoặc mẫu hình của thiết bị", "Enter your device PIN or pattern"));
            if (confirm == null) {
                if (onUnlocked != null) onUnlocked.run();
                return;
            }
            pendingVaultKeyguardCallback = onUnlocked;
            startActivityForResult(confirm, REQ_VAULT_KEYGUARD);
        } catch (Throwable t) {
            pendingVaultKeyguardCallback = null;
            MessengerLogger.w("requestLegacyVaultKeyguard failed: " + t.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!MessengerAppLock.isLockedOrTimedOut()) {
            ensureMounted();
            processDeferredSafIfUnlocked();
        }
    }

    /** Resets mounted state if MessengerAppLock dismissed the hub while locked so unlock re-mounts cleanly. */
    void onDismissedWhileLocked() {
        mounted = false;
    }

    /** Mounts the Settings Hub only once App Lock is verified unlocked (never exposes UI behind lock). */
    void ensureMounted() {
        if (mounted || isFinishing() || isDestroyed() || MessengerAppLock.isLockedOrTimedOut()) return;
        mounted = true;
        MessengerSettingsDialog.mountOnActivity(this);

        PendingSafRequest req = inProcessSafRequest;
        inProcessSafRequest = null;
        if (req != null && !MessengerAppLock.isLockedOrTimedOut() && isSafeDestFileName(req.destFileName)) {
            pendingCallback = req.onImported;
            launchDocumentPicker(req.mimeType, req.destFileName, req.maxBytes);
        }
        if (pendingVaultDeepLinkThread != null && !MessengerAppLock.isLockedOrTimedOut()) {
            openPendingVaultDeepLink();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (isSafeDestFileName(pendingDestFile)) {
            outState.putString(STATE_PENDING_SAF_DEST, pendingDestFile);
        }
    }

    /** Validates a destination filename strictly against the explicit non-root SAF allowlist. */
    static boolean isSafeDestFileName(String name) {
        return name != null && ALLOWED_SAF_FILES.containsKey(name);
    }

    static long maxBytesForFile(String name) {
        Long cap = name != null ? ALLOWED_SAF_FILES.get(name) : null;
        return cap != null ? cap : MAX_SOUND_BYTES;
    }

    /** Launches Android's non-root SAF document picker to import a file into app-private filesDir. */
    public static void requestSafImport(
            Activity host,
            String mimeType,
            String destFileName,
            long maxBytes,
            Runnable onImported
    ) {
        if (host == null || !isSafeDestFileName(destFileName) || MessengerAppLock.isLockedOrTimedOut()) return;
        long cap = maxBytesForFile(destFileName);
        long safeMax = Math.min(Math.max(1024L, maxBytes), cap);
        String safeMime = (mimeType != null && !mimeType.isEmpty()) ? mimeType : "*/*";
        if (host instanceof MessengerSettingsActivity) {
            pendingCallback = onImported;
            ((MessengerSettingsActivity) host).launchDocumentPicker(safeMime, destFileName, safeMax);
            return;
        }
        try {
            inProcessSafRequest = new PendingSafRequest(safeMime, destFileName, safeMax, onImported);
            Intent i = new Intent(host, MessengerSettingsActivity.class);
            host.startActivity(i);
        } catch (Throwable t) {
            inProcessSafRequest = null;
            pendingCallback = null;
            MessengerLogger.w("requestSafImport fallback failed: " + t.getMessage());
        }
    }

    public static boolean hasCustomFile(Context ctx, String destFileName) {
        if (ctx == null || !isSafeDestFileName(destFileName)) return false;
        File f = new File(ctx.getFilesDir(), destFileName);
        return f.isFile() && f.length() > 0;
    }

    public static boolean deleteCustomFile(Context ctx, String destFileName) {
        if (ctx == null || !isSafeDestFileName(destFileName)) return false;
        File f = new File(ctx.getFilesDir(), destFileName);
        return !f.exists() || f.delete();
    }

    @SuppressWarnings("deprecation")
    private void launchDocumentPicker(String mimeType, String destFileName, long maxBytes) {
        if (!isSafeDestFileName(destFileName) || MessengerAppLock.isLockedOrTimedOut()) {
            pendingCallback = null;
            return;
        }
        pendingDestFile = destFileName;
        pendingMaxBytes = Math.min(Math.max(1024L, maxBytes), maxBytesForFile(destFileName));
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(mimeType != null && !mimeType.isEmpty() ? mimeType : "*/*");
            startActivityForResult(intent, REQ_SAF_IMPORT);
        } catch (Throwable t) {
            pendingDestFile = null;
            pendingCallback = null;
            Toast.makeText(this, MessengerI18n.t(
                    "Không tìm thấy trình chọn tệp trên máy.",
                    "No document picker available on device."), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            processDeferredSafIfUnlocked();
        }
    }

    static void onAppLockUnlocked(Activity activity) {
        if (activity instanceof MessengerSettingsActivity) {
            final MessengerSettingsActivity act = (MessengerSettingsActivity) activity;
            MAIN.post(act::processDeferredSafIfUnlocked);
        }
    }

    private void processDeferredSafIfUnlocked() {
        if (MessengerAppLock.isLockedOrTimedOut()) return;
        Uri uri = deferredSafUri;
        String dest = deferredSafDest;
        long max = deferredSafMax;
        Runnable cb = deferredSafCallback;
        if (uri == null || !isSafeDestFileName(dest)) return;
        deferredSafUri = null;
        deferredSafDest = null;
        deferredSafMax = 0L;
        deferredSafCallback = null;
        executeSafImport(uri, dest, max, cb);
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_VAULT_KEYGUARD) {
            Runnable cb = pendingVaultKeyguardCallback;
            pendingVaultKeyguardCallback = null;
            if (resultCode == RESULT_OK && cb != null && !isFinishing() && !isDestroyed()) {
                cb.run();
            }
            return;
        }
        if (requestCode != REQ_SAF_IMPORT) return;
        final String dest = pendingDestFile;
        final long max = pendingMaxBytes > 0L ? Math.min(pendingMaxBytes, maxBytesForFile(dest)) : maxBytesForFile(dest);
        final Runnable cb = pendingCallback;
        pendingDestFile = null;
        pendingCallback = null;
        if (resultCode != RESULT_OK || data == null || data.getData() == null
                || !isSafeDestFileName(dest)) {
            return;
        }
        final Uri uri = data.getData();
        if (MessengerAppLock.isLockedOrTimedOut()) {
            // Defer SAF import until the user unlocks App Lock instead of silently dropping the picked file.
            deferredSafUri = uri;
            deferredSafDest = dest;
            deferredSafMax = max;
            deferredSafCallback = cb;
            Toast.makeText(getApplicationContext(), MessengerI18n.t(
                    "Mở khóa ứng dụng để hoàn tất nhập tệp.",
                    "Unlock the app to finish importing the selected file."), Toast.LENGTH_SHORT).show();
            return;
        }
        executeSafImport(uri, dest, max, cb);
    }

    private void executeSafImport(final Uri uri, final String dest, final long max, final Runnable cb) {
        final Context appCtx = getApplicationContext();
        SAF_IO_EXECUTOR.execute(() -> {
            final boolean ok = importSafUriToFilesDir(appCtx, uri, dest, max);
            MAIN.post(() -> {
                if (ok) {
                    if (cb != null && !isFinishing() && !isDestroyed()) {
                        try { cb.run(); } catch (Throwable ignored) {}
                    }
                    Toast.makeText(appCtx, MessengerI18n.t(
                            "Đã nhập tệp thành công (" + dest + ")!",
                            "Imported file successfully (" + dest + ")!"), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(appCtx, MessengerI18n.t(
                            "Tệp quá lớn hoặc không đọc được.",
                            "File is too large or could not be read."), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    static boolean importSafUriToFilesDir(Context ctx, Uri uri, String destFileName, long maxBytes) {
        if (ctx == null || uri == null || !isSafeDestFileName(destFileName)) return false;
        long effectiveMax = Math.min(Math.max(1024L, maxBytes), maxBytesForFile(destFileName));
        File dir = ctx.getFilesDir();
        if (dir == null) return false;
        File tmp = new File(dir, destFileName + ".tmp");
        File target = new File(dir, destFileName);
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            if (is == null) return false;
            long total = 0L;
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) != -1) {
                    if (n == 0) continue;
                    total += n;
                    if (total > effectiveMax) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                        return false;
                    }
                    fos.write(buf, 0, n);
                }
                fos.flush();
            }
            if (total <= 0L) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            if (tmp.renameTo(target)) {
                return true;
            }
            if (target.exists() && !target.delete()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            return tmp.renameTo(target);
        } catch (Throwable t) {
            MessengerLogger.w("importSafUriToFilesDir failed: " + t.getMessage());
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return false;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (MessengerSettingsDialog.handleBackPress(this)) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            pendingCallback = null;
            inProcessSafRequest = null;
        }
        MessengerSettingsDialog.dismissForActivity(this);
        MessengerSettingsDialog.refreshHostPolicies();
        super.onDestroy();
    }
}
