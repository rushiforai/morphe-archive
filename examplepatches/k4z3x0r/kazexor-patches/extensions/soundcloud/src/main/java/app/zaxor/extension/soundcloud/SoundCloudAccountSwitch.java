// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudAccountSwitch.java
// Java / Android API 26+ / Multi-account switcher & Android hidden-account sign-in recovery
// Inspired by Allvoid/arsound AccountSwitchPatch & SignInAccountPatch (GPL-3.0).

package app.zaxor.extension.soundcloud;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class SoundCloudAccountSwitch {

    private static final String PREF_ACCOUNTS = "zaxor_sc_accounts_vault";
    private static final String KEY_ACCOUNTS_JSON = "saved_accounts_v1";
    private static final String ACCOUNT_TYPE = "com.soundcloud.android.account";
    private static final String AUTH_TOKEN_TYPE = "com.soundcloud.android.account.auth_token";

    private static volatile Runnable pendingAfterPurge;

    private SoundCloudAccountSwitch() {
    }

    /**
     * Hook replacing {@code AccountManager.addAccountExplicitly(Account, String, Bundle)} in
     * {@code AccountOperations.e}: recovers from Android's hidden-account name collision by trying
     * suffixed account names cleanly, and snapshots the added account for quick switching.
     */
    public static Account addAccountExplicitly(AccountManager manager, Account account, String password, Bundle extras) {
        if (manager == null || account == null) return null;
        if (!SoundCloudSettings.isActive("multi_account_switcher")) {
            return manager.addAccountExplicitly(account, password, extras) ? account : null;
        }
        try {
            if (manager.addAccountExplicitly(account, password, extras)) {
                snapshotAccount(account.name, account.type, password, extras);
                return account;
            }
            for (int n = 2; n <= 6; n++) {
                Account alt = new Account(account.name + " (" + n + ")", account.type);
                if (manager.addAccountExplicitly(alt, password, extras)) {
                    SoundCloudLogger.info("Recovered sign-in using alternate account slot: " + alt.name);
                    snapshotAccount(alt.name, alt.type, password, extras);
                    return alt;
                }
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("AccountSwitch.addAccountExplicitly failed", t);
        }
        return null;
    }

    public static boolean wasAdded(Object account) {
        return account != null;
    }

    /**
     * Hook replacing {@code Completable.subscribe()} inside
     * {@code AuthenticatorService$SoundCloudAuthenticator.getAccountRemovalAllowed}.
     * Runs any pending account-switch callback right after {@code UserDataPurger} finishes.
     */
    public static void subscribePurge(Object completable) {
        if (completable == null) return;
        Runnable next = pendingAfterPurge;
        pendingAfterPurge = null;
        if (next == null) {
            try {
                Method sub = completable.getClass().getMethod("subscribe");
                sub.setAccessible(true);
                sub.invoke(completable);
            } catch (Throwable ignored) {
            }
            return;
        }
        try {
            ClassLoader cl = completable.getClass().getClassLoader();
            Class<?> actionCls = Class.forName("io.reactivex.rxjava3.functions.Action", false, cl);
            Class<?> consumerCls = Class.forName("io.reactivex.rxjava3.functions.Consumer", false, cl);
            Object onComplete = Proxy.newProxyInstance(cl, new Class<?>[]{actionCls}, (p, m, args) -> {
                if ("run".equals(m.getName())) {
                    new Handler(Looper.getMainLooper()).post(next);
                }
                return null;
            });
            Object onError = Proxy.newProxyInstance(cl, new Class<?>[]{consumerCls}, (p, m, args) -> {
                if ("accept".equals(m.getName())) {
                    new Handler(Looper.getMainLooper()).post(next);
                }
                return null;
            });
            Method sub = completable.getClass().getMethod("subscribe", actionCls, consumerCls);
            sub.setAccessible(true);
            sub.invoke(completable, onComplete, onError);
        } catch (Throwable t) {
            try {
                Method sub = completable.getClass().getMethod("subscribe");
                sub.setAccessible(true);
                sub.invoke(completable);
            } catch (Throwable ignored) {
            }
            new Handler(Looper.getMainLooper()).postDelayed(next, 900L);
        }
    }

    public static String getAccountSummary() {
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return SoundCloudI18n.t("Ready", "Sẵn sàng");
        Account active = findActiveAccount(ctx);
        int saved = loadSavedAccounts(ctx).size();
        if (active != null && active.name != null && !active.name.isEmpty()) {
            return active.name + (saved > 1 ? " (" + saved + ")" : "");
        }
        return saved > 0 ? (saved + " " + SoundCloudI18n.t("saved", "đã lưu"))
                : SoundCloudI18n.t("Manage", "Quản lý");
    }

    public static void showAccountSwitcherDialog(Activity host) {
        if (host == null || host.isFinishing()) return;
        captureActiveAccount(host);
        List<SavedAccount> accounts = loadSavedAccounts(host);
        Account active = findActiveAccount(host);
        String activeName = active != null ? active.name : "";

        if (accounts.isEmpty()) {
            new AlertDialog.Builder(host)
                    .setTitle(SoundCloudI18n.t("Account Switcher", "Chuyển đổi tài khoản"))
                    .setMessage(SoundCloudI18n.t(
                            "No SoundCloud accounts saved yet. Sign in once and your account will be remembered here for instant switching.",
                            "Chưa có tài khoản SoundCloud nào được lưu. Đăng nhập một lần để lưu nhanh vào bộ chuyển đổi."))
                    .setPositiveButton(SoundCloudI18n.t("OK", "Đóng"), null)
                    .show();
            return;
        }

        String[] labels = new String[accounts.size()];
        for (int i = 0; i < accounts.size(); i++) {
            SavedAccount sa = accounts.get(i);
            labels[i] = sa.name + (sa.name.equals(activeName) ? SoundCloudI18n.t(" (Active)", " (Đang dùng)") : "");
        }

        new AlertDialog.Builder(host)
                .setTitle(SoundCloudI18n.t("Switch SoundCloud Account", "Chuyển tài khoản SoundCloud"))
                .setItems(labels, (dlg, which) -> {
                    SavedAccount chosen = accounts.get(which);
                    if (chosen.name.equals(activeName)) {
                        Toast.makeText(host, SoundCloudI18n.t("Already active", "Đang dùng tài khoản này"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    switchToAccount(host, chosen);
                })
                .setNeutralButton(SoundCloudI18n.t("Add another", "Thêm tài khoản"), (dlg, w) -> {
                    captureActiveAccount(host);
                    removeActiveAndRestart(host, null);
                })
                .setNegativeButton(SoundCloudI18n.t("Close", "Đóng"), null)
                .show();
    }

    public static boolean captureActiveAccount(Context ctx) {
        if (ctx == null) return false;
        try {
            AccountManager am = AccountManager.get(ctx);
            Account active = findActiveAccount(ctx);
            if (active == null) return false;
            String token = am.peekAuthToken(active, authTokenType(active.type));
            String pw = null;
            try {
                pw = am.getPassword(active);
            } catch (Throwable ignored) {
            }
            String userId = null;
            try {
                userId = am.getUserData(active, "user_id");
            } catch (Throwable ignored) {
            }
            saveAccountEntry(ctx, new SavedAccount(active.name, active.type, pw, token, userId));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void switchToAccount(Activity host, SavedAccount target) {
        captureActiveAccount(host);
        removeActiveAndRestart(host, target);
    }

    private static void removeActiveAndRestart(Activity host, SavedAccount restoreTarget) {
        Context appCtx = host.getApplicationContext();
        AccountManager am = AccountManager.get(appCtx);
        Account active = findActiveAccount(appCtx);
        Runnable finish = () -> {
            if (restoreTarget != null) {
                try {
                    Account acc = new Account(restoreTarget.name, restoreTarget.type);
                    Bundle extras = new Bundle();
                    if (restoreTarget.userId != null && !restoreTarget.userId.isEmpty()) {
                        extras.putString("user_id", restoreTarget.userId);
                    }
                    am.addAccountExplicitly(acc, restoreTarget.password, extras);
                    if (restoreTarget.authToken != null && !restoreTarget.authToken.isEmpty()) {
                        am.setAuthToken(acc, authTokenType(restoreTarget.type), restoreTarget.authToken);
                    }
                } catch (Throwable t) {
                    SoundCloudLogger.warn("AccountSwitch restore failed", t);
                }
            }
            Intent launch = appCtx.getPackageManager().getLaunchIntentForPackage(appCtx.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                appCtx.startActivity(launch);
            }
            System.exit(0);
        };

        if (active == null) {
            finish.run();
            return;
        }
        pendingAfterPurge = finish;
        try {
            am.removeAccountExplicitly(active);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Runnable r = pendingAfterPurge;
                if (r != null) {
                    pendingAfterPurge = null;
                    r.run();
                }
            }, 1400L);
        } catch (Throwable t) {
            pendingAfterPurge = null;
            finish.run();
        }
    }

    private static String authTokenType(String accountType) {
        if (accountType != null && !accountType.isEmpty() && !ACCOUNT_TYPE.equals(accountType)) {
            return accountType + ".auth_token";
        }
        return AUTH_TOKEN_TYPE;
    }

    private static Account findActiveAccount(Context ctx) {
        try {
            AccountManager am = AccountManager.get(ctx);
            Account[] arr = am.getAccountsByType(ACCOUNT_TYPE);
            if (arr != null && arr.length > 0) return arr[0];
            String pkgType = ctx.getPackageName() + ".account";
            arr = am.getAccountsByType(pkgType);
            if (arr != null && arr.length > 0) return arr[0];
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void snapshotAccount(String name, String type, String password, Bundle extras) {
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null || name == null || name.isEmpty()) return;
        String userId = extras != null ? extras.getString("user_id") : null;
        saveAccountEntry(ctx, new SavedAccount(name, type != null ? type : ACCOUNT_TYPE, password, null, userId));
    }

    static List<SavedAccount> parseSavedJson(String raw) {
        List<SavedAccount> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String name = o.optString("name", "");
                if (name.isEmpty()) continue;
                out.add(new SavedAccount(
                        name,
                        o.optString("type", ACCOUNT_TYPE),
                        o.optString("pw", ""),
                        o.optString("tok", ""),
                        o.optString("uid", "")));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String serializeSavedJson(List<SavedAccount> list) {
        JSONArray arr = new JSONArray();
        for (SavedAccount sa : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("name", sa.name);
                o.put("type", sa.type);
                o.put("pw", sa.password != null ? sa.password : "");
                o.put("tok", sa.authToken != null ? sa.authToken : "");
                o.put("uid", sa.userId != null ? sa.userId : "");
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        return arr.toString();
    }

    private static final String KEYSTORE_ALIAS = "zaxor_sc_acct_vault_v1";
    private static final String ENC_PREFIX = "enc:v1:";

    private static javax.crypto.SecretKey getOrCreateVaultKey() throws Exception {
        java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEYSTORE_ALIAS)) {
            java.security.Key existing = ks.getKey(KEYSTORE_ALIAS, null);
            if (existing instanceof javax.crypto.SecretKey) {
                return (javax.crypto.SecretKey) existing;
            }
        }
        javax.crypto.KeyGenerator kg = javax.crypto.KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new android.security.keystore.KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT
                        | android.security.keystore.KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return kg.generateKey();
    }

    private static String encryptVaultPayload(String plaintext) {
        try {
            javax.crypto.SecretKey key = getOrCreateVaultKey();
            javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return ENC_PREFIX
                    + android.util.Base64.encodeToString(iv, android.util.Base64.NO_WRAP)
                    + ":"
                    + android.util.Base64.encodeToString(ct, android.util.Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String decryptVaultPayload(String stored) {
        if (stored == null || stored.isEmpty()) return "[]";
        if (!stored.startsWith(ENC_PREFIX)) {
            // Legacy plaintext migration path: parse existing entries and re-encrypt on next save.
            return stored;
        }
        try {
            String rest = stored.substring(ENC_PREFIX.length());
            int sep = rest.indexOf(':');
            if (sep <= 0) return "[]";
            byte[] iv = android.util.Base64.decode(rest.substring(0, sep), android.util.Base64.NO_WRAP);
            byte[] ct = android.util.Base64.decode(rest.substring(sep + 1), android.util.Base64.NO_WRAP);
            javax.crypto.SecretKey key = getOrCreateVaultKey();
            javax.crypto.Cipher cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, key, new javax.crypto.spec.GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ct), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "[]";
        }
    }

    private static List<SavedAccount> loadSavedAccounts(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF_ACCOUNTS, Context.MODE_PRIVATE);
        return parseSavedJson(decryptVaultPayload(sp.getString(KEY_ACCOUNTS_JSON, "[]")));
    }

    private static void saveAccountEntry(Context ctx, SavedAccount entry) {
        List<SavedAccount> list = loadSavedAccounts(ctx);
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            SavedAccount cur = list.get(i);
            if (cur.name.equals(entry.name)) {
                String tok = (entry.authToken != null && !entry.authToken.isEmpty()) ? entry.authToken : cur.authToken;
                String pw = (entry.password != null && !entry.password.isEmpty()) ? entry.password : cur.password;
                String uid = (entry.userId != null && !entry.userId.isEmpty()) ? entry.userId : cur.userId;
                list.set(i, new SavedAccount(entry.name, entry.type, pw, tok, uid));
                replaced = true;
                break;
            }
        }
        if (!replaced) list.add(entry);
        String encrypted = encryptVaultPayload(serializeSavedJson(list));
        if (encrypted == null) {
            // Fail closed: never persist raw SoundCloud credentials in plaintext if AndroidKeyStore is unavailable.
            return;
        }
        ctx.getSharedPreferences(PREF_ACCOUNTS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ACCOUNTS_JSON, encrypted)
                .commit();
    }

    public static final class SavedAccount {
        public final String name;
        public final String type;
        public final String password;
        public final String authToken;
        public final String userId;

        public SavedAccount(String name, String type, String password, String authToken, String userId) {
            this.name = name;
            this.type = type;
            this.password = password;
            this.authToken = authToken;
            this.userId = userId;
        }
    }
}
