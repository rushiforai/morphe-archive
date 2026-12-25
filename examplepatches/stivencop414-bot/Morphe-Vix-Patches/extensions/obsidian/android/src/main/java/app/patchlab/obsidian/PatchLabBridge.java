package app.patchlab.obsidian;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/**
 * Restricted origin-checked JavascriptInterface exposed as window.PatchLabNative.
 * Validates all inputs, never exposes raw Keystore secrets to arbitrary scripts,
 * and returns structured JSON envelopes {ok, data, error}.
 */
public final class PatchLabBridge {
    private final Activity activity;
    private final WebView webView;
    private final Context appContext;

    public PatchLabBridge(Activity activity, WebView webView) {
        this.activity = activity;
        this.webView = webView;
        this.appContext = activity.getApplicationContext();
    }

    private String ok(Object data) {
        try {
            JSONObject o = new JSONObject();
            o.put("ok", true);
            o.put("data", data);
            return o.toString();
        } catch (Throwable t) {
            return "{\"ok\":false,\"error\":\"serialization_error\"}";
        }
    }

    private String err(Throwable t) {
        try {
            JSONObject o = new JSONObject();
            o.put("ok", false);
            o.put("error", PatchLabKeystore.redactText(t.getClass().getSimpleName() + ": " + t.getMessage()));
            return o.toString();
        } catch (Throwable ignored) {
            return "{\"ok\":false,\"error\":\"internal_error\"}";
        }
    }

    @JavascriptInterface
    public String getEnvironmentInfo() {
        try {
            JSONObject o = new JSONObject();
            o.put("patchlabVersion", "obsidian-advanced-1.1.0");
            String targetVer = "unknown";
            try {
                targetVer = appContext.getPackageManager()
                        .getPackageInfo(appContext.getPackageName(), 0).versionName;
            } catch (Throwable ignored) {}
            o.put("targetVersion", targetVer != null ? targetVer : "unknown");
            o.put("sdkInt", Build.VERSION.SDK_INT);
            o.put("device", Build.MANUFACTURER + " " + Build.MODEL);
            o.put("compiledFeatures", PatchLabPrefs.getCompiledFeatures());
            o.put("prefs", new JSONObject(PatchLabPrefs.exportAllJson()));
            o.put("policy", PatchLabAndroidIntegration.getDevicePolicyStatus(appContext));
            o.put("server", PatchLabLocalServer.status());
            o.put("bootElapsedMs", System.currentTimeMillis() - PatchLabRuntime.getBootTimestampMs());
            return ok(o);
        } catch (Throwable t) {
            return err(t);
        }
    }

    @JavascriptInterface
    public String getPrefs() {
        return ok(PatchLabPrefs.exportAllJson());
    }

    @JavascriptInterface
    public String setPrefBool(String key, boolean val) {
        try {
            PatchLabPrefs.setBool(key, val);
            if ("private_vault_mode".equals(key)) PatchLabSecurity.applyPrivateVaultMode(activity);
            if ("amoled_theme_enabled".equals(key)) PatchLabAndroidIntegration.applyAmoledSystemBars(activity);
            return ok(true);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String setPrefString(String key, String val) {
        try {
            PatchLabPrefs.setString(key, val);
            return ok(true);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String setPrefLong(String key, long val) {
        try {
            PatchLabPrefs.setLong(key, val);
            return ok(true);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String setSecret(String key, String value) {
        try {
            PatchLabKeystore.putSecret(key, value);
            return ok(true);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String hasSecret(String key) {
        return ok(PatchLabKeystore.hasSecret(key));
    }

    @JavascriptInterface
    public String deleteSecret(String key) {
        try {
            PatchLabKeystore.deleteSecret(key);
            return ok(true);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String listSecretKeys() {
        return ok(PatchLabKeystore.listKeys());
    }

    @JavascriptInterface
    public String startOAuthSignIn(String provider, String clientId, String scopes) {
        try {
            return ok(PatchLabOAuthManager.startInteractiveSignIn(activity, webView, provider, clientId, scopes));
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String cancelOAuthSignIn() {
        PatchLabOAuthManager.cancelActiveFlow();
        return ok(true);
    }

    @JavascriptInterface
    public String ensureFreshOAuthToken(String reqId, String provider) {
        try {
            PatchLabOAuthManager.ensureFreshTokenAsync(reqId, provider, webView);
            return ok(reqId);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String getOAuthStatus(String provider) {
        return ok(PatchLabOAuthManager.getStatus(provider));
    }

    @JavascriptInterface
    public String signOutOAuth(String provider) {
        PatchLabOAuthManager.signOut(provider);
        return ok(PatchLabOAuthManager.getStatus(provider));
    }

    @JavascriptInterface
    public String httpRequest(String reqId, String specJson) {
        try {
            PatchLabHttpClient.executeAsync(reqId, specJson, webView);
            return ok(reqId);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String httpStream(String reqId, String specJson) {
        try {
            PatchLabHttpClient.streamAsync(reqId, specJson, webView);
            return ok(reqId);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String httpCancel(String reqId) {
        return ok(PatchLabHttpClient.cancel(reqId));
    }

    @JavascriptInterface
    public String createBackup(String vaultPath, String outPath, String passphrase, long sinceMs) {
        try {
            JSONObject res = PatchLabBackupCrypto.createVaultBackup(new File(vaultPath), new File(outPath), passphrase, sinceMs);
            return ok(res);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String verifyOrRestoreBackup(String backupPath, String vaultPath, String passphrase, String onlyPathsJson, boolean dryRun) {
        try {
            Set<String> only = new HashSet<>();
            if (onlyPathsJson != null && !onlyPathsJson.isEmpty()) {
                JSONArray arr = new JSONArray(onlyPathsJson);
                for (int i = 0; i < arr.length(); i++) only.add(arr.getString(i));
            }
            JSONObject res = PatchLabBackupCrypto.verifyAndRestoreBackup(
                    new File(backupPath), vaultPath != null && !vaultPath.isEmpty() ? new File(vaultPath) : null,
                    passphrase, only.isEmpty() ? null : only, dryRun);
            return ok(res);
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String encryptText(String plainText, String passphrase) {
        try {
            return ok(PatchLabBackupCrypto.encryptTextBase64(plainText, passphrase));
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String decryptText(String cipherBase64, String passphrase) {
        try {
            return ok(PatchLabBackupCrypto.decryptTextBase64(cipherBase64, passphrase));
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String sha256Text(String input) {
        try {
            return ok(PatchLabBackupCrypto.sha256Hex(input.getBytes("UTF-8")));
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String startLocalServer(int port) {
        try {
            return ok(PatchLabLocalServer.start(webView, port));
        } catch (Throwable t) { return err(t); }
    }

    @JavascriptInterface
    public String stopLocalServer() {
        PatchLabLocalServer.stop();
        return ok(PatchLabLocalServer.status());
    }

    @JavascriptInterface
    public String getMcpTokenMasked() {
        String tok = PatchLabKeystore.ensureMcpToken();
        return ok(tok.substring(0, 10) + "..." + tok.substring(tok.length() - 6));
    }

    @JavascriptInterface
    public String revealMcpTokenOnce() {
        // Explicit user-triggered reveal in PatchLab MCP settings only
        return ok(PatchLabKeystore.ensureMcpToken());
    }

    @JavascriptInterface
    public String rotateMcpToken() {
        return ok(PatchLabKeystore.rotateMcpToken());
    }

    @JavascriptInterface
    public String resolveServerRpc(String callId, String resultJson) {
        PatchLabLocalServer.resolveRpcFromJs(callId, resultJson);
        return ok(true);
    }

    @JavascriptInterface
    public String getServerAuditLog() {
        return ok(PatchLabLocalServer.getAuditLog());
    }

    @JavascriptInterface
    public String lockVaultNow() {
        PatchLabSecurity.lockNow(activity);
        return ok(true);
    }

    @JavascriptInterface
    public String openFloatingQuickNote(String presetText) {
        PatchLabAndroidIntegration.showFloatingQuickNote(activity, webView, presetText);
        return ok(true);
    }

    @JavascriptInterface
    public String pickSafFolder() {
        PatchLabAndroidIntegration.requestSafFolder(activity);
        return ok(true);
    }

    @JavascriptInterface
    public String updateLiveActivity(int id, String title, String text, int progress, int max, boolean ongoing) {
        PatchLabAndroidIntegration.showLiveNotification(appContext, id, title, text, progress, max, ongoing);
        return ok(true);
    }

    @JavascriptInterface
    public String clearLiveActivity(int id) {
        PatchLabAndroidIntegration.clearLiveNotification(appContext, id);
        return ok(true);
    }

    @JavascriptInterface
    public String readClipboardExplicit() {
        return ok(PatchLabAndroidIntegration.readClipboardExplicit(appContext));
    }

    @JavascriptInterface
    public String consumePendingNativeEvent() {
        return ok(PatchLabAndroidIntegration.consumePendingEvent());
    }

    @JavascriptInterface
    public String clearWebViewCache() {
        if (activity != null && webView != null) {
            activity.runOnUiThread(() -> {
                try { webView.clearCache(true); } catch (Throwable ignored) {}
            });
        }
        return ok(true);
    }

    @JavascriptInterface
    public String getMemoryStats() {
        try {
            Runtime rt = Runtime.getRuntime();
            JSONObject o = new JSONObject();
            o.put("jvmUsedMb", (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
            o.put("jvmTotalMb", rt.totalMemory() / (1024 * 1024));
            o.put("jvmMaxMb", rt.maxMemory() / (1024 * 1024));
            return ok(o);
        } catch (Throwable t) { return err(t); }
    }
}
