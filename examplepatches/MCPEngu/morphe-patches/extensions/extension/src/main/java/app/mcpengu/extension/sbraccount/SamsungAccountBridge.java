package app.mcpengu.extension.sbraccount;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bridges Samsung Internet's Samsung Account, Samsung Cloud Sync, and Galaxy AI (Browsing Assist /
 * Ask AI) flows to Samsung Internet's built-in {@code com.internet.app.signin} OAuth2 PKCE +
 * {@code AccountDataHelper} stack when the APK is re-signed with a non-Samsung certificate.
 */
public final class SamsungAccountBridge {
    private static final String TAG = "app.mcpengu.sbr.Account";

    private static final String ACTION_SIGNIN_COMPLETED =
            "com.samsung.android.intent.action.INTERNET_ACCOUNT_SIGNIN_COMPLETED";
    private static final String ACTION_SIGNOUT_COMPLETED =
            "com.samsung.android.intent.action.INTERNET_ACCOUNT_SIGNOUT_COMPLETED";
    private static final String ACTION_REMOVE_COMPLETED =
            "com.samsung.android.intent.action.INTERNET_ACCOUNT_REMOVE_COMPLETED";
    private static final String ACTION_SIGNIN_SDK =
            "com.sec.android.app.sbrowser.SIGN_IN_SAMSUNG_ACCOUNT_SDK";
    private static final String DEFAULT_API_SERVER_URL = "us-auth2.samsungosp.com";

    private static final long ACCOUNT_CACHE_TTL_MS = 30_000L;
    private static final long ACCOUNT_NULL_CACHE_TTL_MS = 3_000L;
    private static final long SIGNIN_STATE_CACHE_TTL_MS = 5_000L;

    private static final String PREF_STATE_NAME = "ss_sa_state";
    private static final String KEY_ACCOUNT_HYDRATED = "account_hydrated";

    private static volatile int sHasPrivilegedAccountsPerm = -1;
    private static volatile int sHasManageActivityTasksPerm = -1;
    private static volatile Boolean sLastNotifiedSignInStatus = null;
    private static final AtomicBoolean sRestoringFromCache = new AtomicBoolean(false);
    private static final AtomicBoolean sPostRestoreHydrated = new AtomicBoolean(false);
    private static final AtomicBoolean sAccountManagerMigrated = new AtomicBoolean(false);

    private static final Object sAccountCacheLock = new Object();
    private static final Object sTokenRefreshLock = new Object();
    private static Object sCachedInternetAccount;
    private static boolean sHasCachedInternetAccount;
    private static long sCachedInternetAccountAtMs;
    private static Boolean sCachedSignedIn;
    private static long sCachedSignedInAtMs;
    private static String sCachedAccountId;
    private static boolean sHasCachedAccountId;
    private static long sCachedAccountIdAtMs;

    private static final ExecutorService sTokenExecutor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "sbr-sa-token");
                    t.setDaemon(true);
                    return t;
                }
            });

    private static volatile boolean sResolved;
    private static Method sGetApplicationContext;
    private static Method sGetInternetAccount;
    private static Method sInsertInternetAccount;
    private static Method sCreateInternetAccountFromCache;
    private static Method sSetInternetAccountToCache;
    private static Method sSetCurrentAccount;
    private static Method sGetStringValuePrivate;
    private static Method sUpdateStringValuePrivate;
    private static Method sUpdateSignInStatus;
    private static Method sUpdateSamsungToken;
    private static Method sGetCountry3DigitsIso;
    private static Method sShowSyncSetting;
    private static Class<?> sListenerInterface;

    private static Field sFieldId;
    private static Field sFieldUserId;
    private static Field sFieldAuthToken;
    private static Field sFieldAuthTokenExpiredTime;
    private static Field sFieldRefreshToken;
    private static Field sFieldLastUpdateTime;

    public static final class AccountAuthInfo {
        public final String userId;
        public final String accessToken;
        public final String loginId;

        public AccountAuthInfo(String userId, String accessToken, String loginId) {
            this.userId = userId;
            this.accessToken = accessToken;
            this.loginId = loginId;
        }
    }

    private SamsungAccountBridge() {
    }

    private static void ensureResolved() {
        if (sResolved) return;
        synchronized (SamsungAccountBridge.class) {
            if (sResolved) return;
            ensureResolvedLocked();
        }
    }

    private static void ensureResolvedLocked() {
        ClassLoader cl = SamsungAccountBridge.class.getClassLoader();
        try {
            Class<?> appStatus = Class.forName(
                    "com.sec.android.app.sbrowser.common.application.ApplicationStatus", false, cl);
            sGetApplicationContext = appStatus.getDeclaredMethod("getApplicationContext");
            sGetApplicationContext.setAccessible(true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve ApplicationStatus", t);
        }

        try {
            Class<?> helper = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.AccountDataHelper", false, cl);
            sGetInternetAccount = helper.getDeclaredMethod("getInternetAccount");
            sGetInternetAccount.setAccessible(true);

            Class<?> acctUtils = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.SamsungAccountUtils", false, cl);
            sCreateInternetAccountFromCache = acctUtils.getDeclaredMethod(
                    "createInternetAccountFromCache", Context.class);
            sCreateInternetAccountFromCache.setAccessible(true);

            Class<?> acctClass = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.InternetAccount", false, cl);
            sInsertInternetAccount = helper.getDeclaredMethod("insertInternetAccount", acctClass);
            sInsertInternetAccount.setAccessible(true);
            sSetInternetAccountToCache = acctUtils.getDeclaredMethod(
                    "setInternetAccountToCache", AccountManager.class, Account.class, acctClass);
            sSetInternetAccountToCache.setAccessible(true);
            sFieldId = acctClass.getDeclaredField("id");
            sFieldId.setAccessible(true);
            sFieldUserId = acctClass.getDeclaredField("userId");
            sFieldUserId.setAccessible(true);
            sFieldAuthToken = acctClass.getDeclaredField("authToken");
            sFieldAuthToken.setAccessible(true);
            sFieldAuthTokenExpiredTime = acctClass.getDeclaredField("authTokenExpiredTime");
            sFieldAuthTokenExpiredTime.setAccessible(true);
            sFieldRefreshToken = acctClass.getDeclaredField("refreshToken");
            sFieldRefreshToken.setAccessible(true);
            sFieldLastUpdateTime = acctClass.getDeclaredField("lastUpdateTime");
            sFieldLastUpdateTime.setAccessible(true);

            Class<?> scloudAcctMgr = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.InternetAccountManager", false, cl);
            sSetCurrentAccount = scloudAcctMgr.getDeclaredMethod(
                    "setCurrentAccount", Context.class, String.class);
            sSetCurrentAccount.setAccessible(true);

            Class<?> acctPrefsCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.account.AccountPreferences", false, cl);
            sGetStringValuePrivate = acctPrefsCls.getDeclaredMethod(
                    "getStringValuePrivate", Context.class, String.class);
            sGetStringValuePrivate.setAccessible(true);
            sUpdateStringValuePrivate = acctPrefsCls.getDeclaredMethod(
                    "updateStringValuePrivate", Context.class, String.class, String.class);
            sUpdateStringValuePrivate.setAccessible(true);

            Class<?> reqHelper = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.AccountRequestHelper", false, cl);
            sListenerInterface = Class.forName(
                    "com.sec.android.app.sbrowser.scloud.account.ISamsungUserTokenListener",
                    false, cl);
            sUpdateSamsungToken = reqHelper.getDeclaredMethod(
                    "updateSamsungToken", Context.class, acctClass, sListenerInterface);
            sUpdateSamsungToken.setAccessible(true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve AccountDataHelper/InternetAccount/AccountRequestHelper", t);
        }

        try {
            Class<?> saUtil = Class.forName(
                    "com.sec.android.app.sbrowser.common.account.SamsungAccountUtil", false, cl);
            sUpdateSignInStatus = saUtil.getDeclaredMethod(
                    "updateSamsungAccountSignInStatus", boolean.class);
            sUpdateSignInStatus.setAccessible(true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve SamsungAccountUtil", t);
        }

        try {
            Class<?> countryUtil = Class.forName(
                    "com.sec.android.app.sbrowser.common.device.CountryUtil", false, cl);
            sGetCountry3DigitsIso = countryUtil.getDeclaredMethod("getCountry3DigitsIso");
            sGetCountry3DigitsIso.setAccessible(true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve CountryUtil", t);
        }

        try {
            Class<?> syncUiUtil = Class.forName(
                    "com.sec.android.app.sbrowser.common.sync.SyncSettingUIUtil", false, cl);
            sShowSyncSetting = syncUiUtil.getDeclaredMethod("showSetting", Activity.class);
            sShowSyncSetting.setAccessible(true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve SyncSettingUIUtil", t);
        }

        sResolved = true;
    }

    public static Context getApplicationContextSafe() {
        return getAppContext();
    }

    private static Context getAppContext() {
        ensureResolved();
        if (sGetApplicationContext != null) {
            try {
                return (Context) sGetApplicationContext.invoke(null);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static void invalidateAccountCache() {
        synchronized (sAccountCacheLock) {
            sCachedInternetAccount = null;
            sHasCachedInternetAccount = false;
            sCachedInternetAccountAtMs = 0L;
            sCachedSignedIn = null;
            sCachedSignedInAtMs = 0L;
            sCachedAccountId = null;
            sHasCachedAccountId = false;
            sCachedAccountIdAtMs = 0L;
        }
    }

    /**
     * Checks whether this process holds {@code android.permission.MANAGE_ACTIVITY_TASKS}
     * (cached once per process). Used to skip failing {@code getCutoutPolicy()} Binder IPCs
     * on non-systemized re-signed APKs.
     */
    public static boolean canQueryCutoutPolicy(Context context) {
        int cached = sHasManageActivityTasksPerm;
        if (cached != -1) {
            return cached == 1;
        }
        Context ctx = context != null ? context : getAppContext();
        if (ctx == null) {
            return false;
        }
        try {
            boolean granted = ctx.checkSelfPermission("android.permission.MANAGE_ACTIVITY_TASKS")
                    == PackageManager.PERMISSION_GRANTED;
            sHasManageActivityTasksPerm = granted ? 1 : 0;
            return granted;
        } catch (Throwable t) {
            sHasManageActivityTasksPerm = 0;
            return false;
        }
    }

    /**
     * Checks whether the process can directly read system {@code com.osp.app.signin} accounts
     * (i.e. privileged/systemized install with {@code GET_ACCOUNTS_PRIVILEGED}).
     */
    public static boolean hasSystemAccountAccess() {
        if (sHasPrivilegedAccountsPerm == 0) {
            return false;
        }
        Context ctx = getAppContext();
        if (ctx == null) return false;
        try {
            if (sHasPrivilegedAccountsPerm == -1) {
                boolean granted = ctx.checkSelfPermission("android.permission.GET_ACCOUNTS_PRIVILEGED")
                        == PackageManager.PERMISSION_GRANTED;
                sHasPrivilegedAccountsPerm = granted ? 1 : 0;
                if (!granted) {
                    return false;
                }
            }
            AccountManager am = AccountManager.get(ctx);
            if (am == null) return false;
            Account[] accts = am.getAccountsByType("com.osp.app.signin");
            return accts != null && accts.length > 0;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean shouldUseInternalAccount() {
        return !hasSystemAccountAccess();
    }

    private static final byte[] ORIGINAL_SBROWSER_PKG_BYTES = {
        'c', 'o', 'm', '.', 's', 'e', 'c', '.', 'a', 'n', 'd', 'r', 'o', 'i', 'd', '.',
        'a', 'p', 'p', '.', 's', 'b', 'r', 'o', 'w', 's', 'e', 'r'
    };

    private static volatile String sOriginalSbrowserPkg;

    public static String getOriginalSbrowserPackageName() {
        String s = sOriginalSbrowserPkg;
        if (s == null) {
            s = new String(ORIGINAL_SBROWSER_PKG_BYTES, java.nio.charset.StandardCharsets.US_ASCII);
            sOriginalSbrowserPkg = s;
        }
        return s;
    }

    public static String normalizeBrowserPackageForAuth(String browserPkg) {
        Context ctx = getAppContext();
        String selfPkg = ctx != null ? ctx.getPackageName() : null;
        String originalPkg = getOriginalSbrowserPackageName();
        if (TextUtils.isEmpty(browserPkg)
                || (selfPkg != null && selfPkg.equals(browserPkg))
                || (browserPkg.startsWith(originalPkg + ".")
                    && !browserPkg.equals(originalPkg + ".beta"))) {
            return originalPkg;
        }
        return browserPkg;
    }

    public static void scopeSaSdkCallbackIntent(Intent intent) {
        if (intent == null) return;
        String data = intent.getDataString();
        if (data != null && (data.startsWith("sasdk://account.samsunginternet/signin")
                || data.startsWith("sasdk://account.samsunginternet/confirmpassword"))) {
            Context ctx = getAppContext();
            if (ctx != null) {
                intent.setPackage(ctx.getPackageName());
            }
        }
    }

    private static String getSystemAccountName() {
        Context ctx = getAppContext();
        if (ctx == null || !hasSystemAccountAccess()) return null;
        try {
            AccountManager am = AccountManager.get(ctx);
            Account[] accts = am != null ? am.getAccountsByType("com.osp.app.signin") : null;
            if (accts != null && accts.length > 0) {
                return accts[0].name;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static boolean isMainProcess(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return true;
        if (Build.VERSION.SDK_INT >= 28) {
            String proc = Application.getProcessName();
            String pkg = ctx.getPackageName();
            if (!TextUtils.isEmpty(proc) && !TextUtils.isEmpty(pkg)) {
                return pkg.equals(proc);
            }
        }
        return true;
    }

    public static String getInternalAccountType() {
        return getInternalAccountType(getAppContext());
    }

    public static String getInternalAccountType(Context context) {
        Context ctx = context != null ? context : getAppContext();
        String pkg = ctx != null ? ctx.getPackageName() : getOriginalSbrowserPackageName();
        if (getOriginalSbrowserPackageName().equals(pkg)) {
            return pkg + ".signin.ss";
        }
        return pkg + ".signin";
    }

    private static boolean hasDirectInternetAccountInAccountManager() {
        Context ctx = getAppContext();
        if (ctx == null) return false;
        try {
            AccountManager am = AccountManager.get(ctx);
            if (am == null) return false;
            Account[] accts = am.getAccountsByType(getInternalAccountType(ctx));
            return accts != null && accts.length > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String getDirectInternetAccountNameFromAccountManager() {
        Context ctx = getAppContext();
        if (ctx == null) return null;
        try {
            AccountManager am = AccountManager.get(ctx);
            if (am == null) return null;
            Account[] accts = am.getAccountsByType(getInternalAccountType(ctx));
            if (accts != null && accts.length > 0 && accts[0] != null
                    && !TextUtils.isEmpty(accts[0].name)) {
                return accts[0].name;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isAccountHydrated(Context ctx) {
        if (ctx == null) return false;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_STATE_NAME, Context.MODE_PRIVATE);
            return prefs.getBoolean(KEY_ACCOUNT_HYDRATED, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void setAccountHydrated(Context ctx, boolean value) {
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREF_STATE_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_ACCOUNT_HYDRATED, value)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void ensureInternetAccountIdPref(Context ctx, String accountId) {
        if (ctx == null || TextUtils.isEmpty(accountId)) return;
        if (sGetStringValuePrivate == null || sUpdateStringValuePrivate == null) return;
        try {
            String existing = (String) sGetStringValuePrivate.invoke(null, ctx, "internet_account_id");
            if (TextUtils.isEmpty(existing)) {
                sUpdateStringValuePrivate.invoke(null, ctx, "internet_account_id", accountId);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed ensuring internet_account_id preference", t);
        }
    }

    private static boolean persistRestoredAccount(Context ctx, Object acct) {
        if (ctx == null || acct == null || sInsertInternetAccount == null) {
            return false;
        }
        if (!sRestoringFromCache.compareAndSet(false, true)) {
            return false;
        }
        try {
            boolean inserted = Boolean.TRUE.equals(sInsertInternetAccount.invoke(null, acct));
            String accountId = getAccountLoginId(acct);
            if (TextUtils.isEmpty(accountId)) {
                accountId = getAccountUserId(acct);
            }
            if (!TextUtils.isEmpty(accountId)) {
                if (sSetCurrentAccount != null) {
                    try {
                        sSetCurrentAccount.invoke(null, ctx, accountId);
                    } catch (Throwable t) {
                        Log.w(TAG, "InternetAccountManager.setCurrentAccount failed", t);
                    }
                }
                ensureInternetAccountIdPref(ctx, accountId);
            }
            Log.i(TAG, "Restored InternetAccount into AccountDataHelper from AccountManager cache (inserted="
                    + inserted + ")");
            return inserted;
        } catch (Throwable t) {
            Log.w(TAG, "Failed persisting restored InternetAccount", t);
            return false;
        } finally {
            sRestoringFromCache.set(false);
        }
    }

    private static void migrateExistingAccountToAccountManager(Context ctx, Object acct) {
        if (ctx == null || acct == null || sAccountManagerMigrated.get()) {
            return;
        }
        String loginId = getAccountLoginId(acct);
        if (TextUtils.isEmpty(loginId)) {
            loginId = getAccountUserId(acct);
        }
        if (TextUtils.isEmpty(loginId)) {
            return;
        }
        String internalType = getInternalAccountType(ctx);
        try {
            AccountManager am = AccountManager.get(ctx);
            if (am == null) return;
            Account account = new Account(loginId, internalType);
            am.addAccountExplicitly(account, null, null);
            if (!hasDirectInternetAccountInAccountManager()) {
                return;
            }
            String authToken = sFieldAuthToken != null ? (String) sFieldAuthToken.get(acct) : null;
            if (!TextUtils.isEmpty(authToken)) {
                am.setAuthToken(account, internalType, authToken);
            }
            if (sSetInternetAccountToCache != null) {
                sSetInternetAccountToCache.invoke(null, am, account, acct);
            }
            am.setUserData(account, "type", internalType);
            sAccountManagerMigrated.set(true);
            if (isMainProcess(ctx)) {
                setAccountHydrated(ctx, true);
            }
            ensureInternetAccountIdPref(ctx, loginId);
            Log.i(TAG, "Migrated existing InternetAccount to AccountManager type=" + internalType);
        } catch (Throwable t) {
            Log.w(TAG, "Failed migrating existing InternetAccount to AccountManager", t);
        }
    }

    private static Object peekFreshCachedInternetAccount() {
        synchronized (sAccountCacheLock) {
            if (sHasCachedInternetAccount
                    && sCachedInternetAccount != null
                    && (SystemClock.uptimeMillis() - sCachedInternetAccountAtMs) < ACCOUNT_CACHE_TTL_MS) {
                return sCachedInternetAccount;
            }
            return null;
        }
    }

    private static Object getInternetAccountObj() {
        return getInternetAccountObj(false);
    }

    private static Object getInternetAccountObj(boolean forceReload) {
        if (!forceReload) {
            synchronized (sAccountCacheLock) {
                if (sHasCachedInternetAccount) {
                    long ttl = sCachedInternetAccount != null
                            ? ACCOUNT_CACHE_TTL_MS
                            : ACCOUNT_NULL_CACHE_TTL_MS;
                    if ((SystemClock.uptimeMillis() - sCachedInternetAccountAtMs) < ttl) {
                        return sCachedInternetAccount;
                    }
                }
            }
        }
        ensureResolved();
        Object acct = null;
        if (sGetInternetAccount != null) {
            try {
                acct = sGetInternetAccount.invoke(null);
            } catch (Throwable t) {
                Log.w(TAG, "getInternetAccount failed", t);
            }
        }
        final Context ctx = getAppContext();
        boolean hasAmAccount = hasDirectInternetAccountInAccountManager();
        boolean restoredInserted = false;
        if (acct == null && hasAmAccount && ctx != null && sCreateInternetAccountFromCache != null) {
            try {
                acct = sCreateInternetAccountFromCache.invoke(null, ctx);
                if (acct != null) {
                    restoredInserted = persistRestoredAccount(ctx, acct);
                }
            } catch (Throwable t) {
                Log.w(TAG, "createInternetAccountFromCache failed", t);
            }
        } else if (acct != null && !hasAmAccount && ctx != null) {
            migrateExistingAccountToAccountManager(ctx, acct);
        }
        synchronized (sAccountCacheLock) {
            sCachedInternetAccount = acct;
            sHasCachedInternetAccount = true;
            sCachedInternetAccountAtMs = SystemClock.uptimeMillis();
        }
        if (acct != null && ctx != null && isMainProcess(ctx)) {
            boolean shouldHydrate = restoredInserted || (hasAmAccount && !isAccountHydrated(ctx));
            if (shouldHydrate && sPostRestoreHydrated.compareAndSet(false, true)) {
                setAccountHydrated(ctx, true);
                final Context appCtx = ctx.getApplicationContext();
                sTokenExecutor.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            notifySignInStatus(true, true);
                            SamsungAccountProfileBridge.onAccountSignedIn(appCtx);
                            SamsungCloudRpcBridge.onAccountSignedIn(appCtx);
                            Log.i(TAG, "Post-clear-data account hydration dispatched");
                        } catch (Throwable t) {
                            Log.w(TAG, "Post-clear-data hydration failed", t);
                        }
                    }
                });
            }
        }
        return acct;
    }

    private static String getAccountLoginId(Object acct) {
        if (acct == null) return null;
        try {
            String id = sFieldId != null ? (String) sFieldId.get(acct) : null;
            if (!TextUtils.isEmpty(id)) return id;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String getAccountUserId(Object acct) {
        if (acct == null) return null;
        try {
            String uid = sFieldUserId != null ? (String) sFieldUserId.get(acct) : null;
            if (!TextUtils.isEmpty(uid)) return uid;
            String id = sFieldId != null ? (String) sFieldId.get(acct) : null;
            if (!TextUtils.isEmpty(id)) return id;
        } catch (Throwable ignored) {
        }
        return null;
    }

    static String getCurrentUserIdFast() {
        ensureResolved();
        Object acct = getInternetAccountObj(false);
        if (acct == null || sFieldUserId == null) return null;
        try {
            String uid = (String) sFieldUserId.get(acct);
            return TextUtils.isEmpty(uid) ? null : uid;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void notifySignInStatus(boolean signedIn) {
        notifySignInStatus(signedIn, false);
    }

    private static void notifySignInStatus(boolean signedIn, boolean force) {
        if (!isMainProcess(getAppContext())) {
            return;
        }
        Boolean prev = sLastNotifiedSignInStatus;
        if (!force && prev != null && prev.booleanValue() == signedIn) {
            return;
        }
        sLastNotifiedSignInStatus = Boolean.valueOf(signedIn);
        ensureResolved();
        if (sUpdateSignInStatus != null) {
            try {
                sUpdateSignInStatus.invoke(null, signedIn);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Replacement for {@code SamsungAccountUtil.hasAccount()}.
     */
    public static boolean hasAccount() {
        if (hasSystemAccountAccess()) {
            notifySignInStatus(true, false);
            return true;
        }
        synchronized (sAccountCacheLock) {
            if (sCachedSignedIn != null
                    && (SystemClock.uptimeMillis() - sCachedSignedInAtMs) < SIGNIN_STATE_CACHE_TTL_MS) {
                boolean cached = sCachedSignedIn;
                notifySignInStatus(cached, false);
                return cached;
            }
        }
        boolean signedIn = (getInternetAccountObj(false) != null) || hasDirectInternetAccountInAccountManager();
        synchronized (sAccountCacheLock) {
            sCachedSignedIn = signedIn;
            sCachedSignedInAtMs = SystemClock.uptimeMillis();
        }
        notifySignInStatus(signedIn, false);
        return signedIn;
    }

    /**
     * Replacement for {@code SamsungAccountUtil.getSamsungAccountId()}.
     */
    public static String getSamsungAccountId() {
        String sysName = getSystemAccountName();
        if (!TextUtils.isEmpty(sysName)) return sysName;

        synchronized (sAccountCacheLock) {
            if (sHasCachedAccountId
                    && (SystemClock.uptimeMillis() - sCachedAccountIdAtMs) < SIGNIN_STATE_CACHE_TTL_MS) {
                return sCachedAccountId;
            }
        }

        Object cachedAcct = peekFreshCachedInternetAccount();
        if (cachedAcct != null) {
            String cachedLoginId = getAccountLoginId(cachedAcct);
            if (!TextUtils.isEmpty(cachedLoginId)) {
                cacheAccountId(cachedLoginId);
                return cachedLoginId;
            }
        }

        String name = getDirectInternetAccountNameFromAccountManager();
        if (!TextUtils.isEmpty(name)) {
            cacheAccountId(name);
            return name;
        }

        Object acct = getInternetAccountObj(false);
        String loginId = getAccountLoginId(acct);
        if (!TextUtils.isEmpty(loginId)) {
            cacheAccountId(loginId);
            return loginId;
        }

        String uid = getAccountUserId(acct);
        if (!TextUtils.isEmpty(uid)) {
            cacheAccountId(uid);
            return uid;
        }

        cacheAccountId(null);
        return null;
    }

    private static void cacheAccountId(String id) {
        synchronized (sAccountCacheLock) {
            sCachedAccountId = id;
            sHasCachedAccountId = true;
            sCachedAccountIdAtMs = SystemClock.uptimeMillis();
        }
    }

    /**
     * Replacement for {@code SamsungAccountUtils.getSamsungAccountId()} (non-null for Kotlin callers).
     */
    public static String getSamsungAccountIdOrEmpty() {
        String id = getSamsungAccountId();
        return id != null ? id : "";
    }

    /**
     * Fallback for {@code SyncAccountUtil.getInternetAccount()} and
     * {@code InternetAccountManager.getSamsungAccount()} when another installed SBrowser variant
     * already owns the {@code com.internet.app.signin} AccountAuthenticator on the device
     * (causing {@code AccountManager.addAccountExplicitly} to fail with {@code SecurityException}
     * and {@code AccountManager.getAccountsByType("com.internet.app.signin")} to return empty).
     */
    public static Account getInternetAccountOrFallback() {
        Context ctx = getAppContext();
        String acctType = getInternalAccountType(ctx);
        if (ctx != null) {
            try {
                AccountManager am = AccountManager.get(ctx);
                if (am != null) {
                    Account[] accts = am.getAccountsByType(acctType);
                    if (accts != null && accts.length > 0 && accts[0] != null) {
                        return accts[0];
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String id = getSamsungAccountId();
        if (!TextUtils.isEmpty(id)) {
            return new Account(id, acctType);
        }
        return null;
    }

    /**
     * Fallback for {@code SyncAccountUtil.isSignedInInternetAccount()}.
     */
    public static boolean isSignedInInternetAccountOrFallback() {
        return hasAccount();
    }

    /**
     * Invoked at the end of {@code SamsungAccountServerAPI.setAccountInfo()} so that even when
     * {@code AccountManager.addAccountExplicitly} throws {@code SecurityException} (caught inside
     * {@code setAccountInfo()} before {@code INTERNET_ACCOUNT_SIGNIN_COMPLETED} is broadcast),
     * the account cache is refreshed, {@code AccountPreferences} stores {@code internet_account_id},
     * SBrowser's sign-in receivers run, and Cloud Sync is initialized.
     */
    public static void onSetAccountInfoCompleted() {
        invalidateAccountCache();
        Context ctx = getAppContext();
        if (ctx == null) return;
        sPostRestoreHydrated.set(true);
        setAccountHydrated(ctx, true);
        Object acct = getInternetAccountObj(true);
        if (acct == null) return;
        String loginId = getAccountLoginId(acct);
        if (TextUtils.isEmpty(loginId)) {
            loginId = getAccountUserId(acct);
        }
        try {
            ClassLoader cl = SamsungAccountBridge.class.getClassLoader();
            Class<?> acctPrefsCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.account.AccountPreferences", false, cl);
            String existing = (String) acctPrefsCls
                    .getDeclaredMethod("getStringValuePrivate", Context.class, String.class)
                    .invoke(null, ctx, "internet_account_id");
            if (TextUtils.isEmpty(existing) && !TextUtils.isEmpty(loginId)) {
                acctPrefsCls
                        .getDeclaredMethod("updateStringValuePrivate", Context.class, String.class, String.class)
                        .invoke(null, ctx, "internet_account_id", loginId);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed updating internet_account_id preference", t);
        }
        boolean hasSystemEntry = hasDirectInternetAccountInAccountManager();
        Intent signInIntent = new Intent(ACTION_SIGNIN_COMPLETED);
        signInIntent.setPackage(ctx.getPackageName());
        if (!hasSystemEntry) {
            try {
                ClassLoader cl = SamsungAccountBridge.class.getClassLoader();
                Class<?> rcvCls = Class.forName(
                        "com.sec.android.app.sbrowser.sync.SamsungAccountChangedReceiver", false, cl);
                Object rcv = rcvCls.getDeclaredConstructor().newInstance();
                Method doSignIn = rcvCls.getDeclaredMethod("doSignInProcess", Context.class);
                doSignIn.setAccessible(true);
                doSignIn.invoke(rcv, ctx);
            } catch (Throwable t) {
                Log.w(TAG, "doSignInProcess fallback failed", t);
            }
            try {
                ctx.sendBroadcast(signInIntent);
            } catch (Throwable t) {
                Log.w(TAG, "Broadcast INTERNET_ACCOUNT_SIGNIN_COMPLETED fallback failed", t);
            }
        }
        onAccountBroadcast(ctx, signInIntent);
    }

    /**
     * Launches SBrowser's built-in {@code SamsungAccountSDKActivity} OAuth2 PKCE flow.
     */
    public static void signInSamsungAccount(Context context) {
        Context ctx = context != null ? context : getAppContext();
        if (ctx == null) return;
        try {
            Intent intent = new Intent(ACTION_SIGNIN_SDK);
            intent.setPackage(ctx.getPackageName());
            intent.putExtra("com.sec.intent.extra.REQUIRE_FULL_FLIP_UNFOLD", true);
            int flags = 603979776; // FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP | 0x24000000
            if (!(ctx instanceof Activity)) {
                flags |= Intent.FLAG_ACTIVITY_NEW_TASK;
            }
            intent.setFlags(flags);
            ctx.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to start SamsungAccountSDKActivity", t);
        }
    }

    /**
     * Handles Quick Access profile icon clicks ({@code QuickAccessPageViewModelImpl} /
     * {@code QuickAccessPageSecretViewModelImpl}).
     */
    public static void onClickAccountProfile(Context context) {
        if (!hasAccount()) {
            signInSamsungAccount(context);
            return;
        }
        ensureResolved();
        if (context instanceof Activity && sShowSyncSetting != null) {
            try {
                sShowSyncSetting.invoke(null, (Activity) context);
                return;
            } catch (Throwable t) {
                Log.w(TAG, "SyncSettingUIUtil.showSetting failed", t);
            }
        }
        Context ctx = context != null ? context : getAppContext();
        if (ctx == null) return;
        try {
            Intent intent = new Intent("com.sec.android.app.sbrowser.ACTION_SHOW_SYNC_SETTING");
            intent.setPackage(ctx.getPackageName());
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to launch sync settings", t);
        }
    }

    /**
     * Synchronizes {@code SamsungAccountDataStore} sign-in state and triggers full Cloud Sync
     * when {@code INTERNET_ACCOUNT_SIGNIN_COMPLETED}, {@code INTERNET_ACCOUNT_SIGNOUT_COMPLETED},
     * or {@code INTERNET_ACCOUNT_REMOVE_COMPLETED} arrives.
     */
    public static void onAccountBroadcast(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (TextUtils.isEmpty(action)) return;
        Context targetCtx = context != null ? context : getAppContext();
        if (ACTION_SIGNIN_COMPLETED.equals(action)) {
            invalidateAccountCache();
            if (!isMainProcess(targetCtx)) return;
            sPostRestoreHydrated.set(true);
            setAccountHydrated(targetCtx, true);
            notifySignInStatus(true, true);
            SamsungAccountProfileBridge.onAccountSignedIn(targetCtx);
            SamsungCloudRpcBridge.onAccountSignedIn(targetCtx);
        } else if (ACTION_SIGNOUT_COMPLETED.equals(action)
                || ACTION_REMOVE_COMPLETED.equals(action)) {
            invalidateAccountCache();
            if (!isMainProcess(targetCtx)) return;
            OfflineAiEngine.clearAllCaches(targetCtx);
            sPostRestoreHydrated.set(false);
            sAccountManagerMigrated.set(false);
            setAccountHydrated(targetCtx, false);
            notifySignInStatus(false, true);
            SamsungAccountProfileBridge.onAccountSignedOut(targetCtx);
            SamsungCloudRpcBridge.onAccountSignedOut(targetCtx);
        }
    }

    /**
     * Synchronously returns valid {@link AccountAuthInfo} from {@code AccountDataHelper},
     * refreshing via {@code AccountRequestHelper.updateSamsungToken} if expired or forced.
     */
    public static AccountAuthInfo getValidAccountAuthBlocking(Context context, boolean forceRefresh) {
        ensureResolved();
        final Context ctx = context != null ? context : getAppContext();
        final Object acct = getInternetAccountObj(false);
        if (acct == null) return null;

        String authToken = null;
        long lastUpdateTime = 0L;
        long authTokenExpiredTime = 0L;
        try {
            authToken = sFieldAuthToken != null ? (String) sFieldAuthToken.get(acct) : null;
            lastUpdateTime = sFieldLastUpdateTime != null ? sFieldLastUpdateTime.getLong(acct) : 0L;
            authTokenExpiredTime =
                    sFieldAuthTokenExpiredTime != null ? sFieldAuthTokenExpiredTime.getLong(acct) : 0L;
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading InternetAccount fields in blocking auth", t);
        }

        final String loginId = nonNull(getAccountLoginId(acct));
        final String fallbackUserId = nonNull(getAccountUserId(acct));
        long now = System.currentTimeMillis();
        Log.i(TAG, "auth shape: tokenLen=" + (authToken != null ? authToken.length() : -1)
                + " expField=" + authTokenExpiredTime + " lastUpdate=" + lastUpdateTime
                + " now=" + now + " forceRefresh=" + forceRefresh);
        boolean tokenExpired = forceRefresh
                || TextUtils.isEmpty(authToken)
                || (authTokenExpiredTime > 0L
                        && lastUpdateTime > 0L
                        && now > lastUpdateTime + Math.max(0L, authTokenExpiredTime - 60L) * 1000L);

        if (!tokenExpired) {
            return new AccountAuthInfo(fallbackUserId, authToken, loginId);
        }

        final String staleAuthToken = authToken;
        synchronized (sTokenRefreshLock) {
            final Object freshAcct = getInternetAccountObj(true);
            if (freshAcct == null) return null;

            String freshAuthToken = null;
            String refreshToken = null;
            long freshLastUpdateTime = 0L;
            long freshExpiredTime = 0L;
            try {
                freshAuthToken = sFieldAuthToken != null ? (String) sFieldAuthToken.get(freshAcct) : null;
                refreshToken = sFieldRefreshToken != null ? (String) sFieldRefreshToken.get(freshAcct) : null;
                freshLastUpdateTime = sFieldLastUpdateTime != null ? sFieldLastUpdateTime.getLong(freshAcct) : 0L;
                freshExpiredTime =
                        sFieldAuthTokenExpiredTime != null ? sFieldAuthTokenExpiredTime.getLong(freshAcct) : 0L;
            } catch (Throwable t) {
                Log.w(TAG, "Failed reading fresh InternetAccount fields in blocking auth", t);
            }

            final String freshLoginId = nonNull(getAccountLoginId(freshAcct));
            final String freshFallbackUserId = nonNull(getAccountUserId(freshAcct));
            long freshNow = System.currentTimeMillis();
            boolean freshExpired = TextUtils.isEmpty(freshAuthToken)
                    || (freshExpiredTime > 0L
                            && freshLastUpdateTime > 0L
                            && freshNow > freshLastUpdateTime + Math.max(0L, freshExpiredTime - 60L) * 1000L);

            if (!freshExpired && (!forceRefresh || !freshAuthToken.equals(staleAuthToken))) {
                return new AccountAuthInfo(freshFallbackUserId, freshAuthToken, freshLoginId);
            }

            if (ctx == null || TextUtils.isEmpty(refreshToken)
                    || sUpdateSamsungToken == null || sListenerInterface == null) {
                return !TextUtils.isEmpty(freshAuthToken)
                        ? new AccountAuthInfo(freshFallbackUserId, freshAuthToken, freshLoginId)
                        : null;
            }

            for (int attempt = 1; attempt <= 2; attempt++) {
                final CountDownLatch latch = new CountDownLatch(1);
                final AccountAuthInfo[] holder = new AccountAuthInfo[1];
                final java.util.concurrent.atomic.AtomicBoolean callbackFired =
                        new java.util.concurrent.atomic.AtomicBoolean(false);
                final boolean[] networkFailure = new boolean[1];
                final String[] failureInfo = new String[1];
                try {
                    Object listenerProxy = Proxy.newProxyInstance(
                            sListenerInterface.getClassLoader(),
                            new Class<?>[]{sListenerInterface},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    String name = method.getName();
                                    if ("onReceived".equals(name)) {
                                        callbackFired.set(true);
                                        String newToken = args != null && args.length > 0 && args[0] != null
                                                ? (String) args[0] : "";
                                        String newUserId = args != null && args.length > 1 && args[1] != null
                                                ? (String) args[1] : freshFallbackUserId;
                                        if (!TextUtils.isEmpty(newToken)) {
                                            invalidateAccountCache();
                                            holder[0] = new AccountAuthInfo(newUserId, newToken, freshLoginId);
                                        }
                                        latch.countDown();
                                    } else if ("setFailureMessage".equals(name)) {
                                        callbackFired.set(true);
                                        String errCode = args != null && args.length > 0 && args[0] != null
                                                ? String.valueOf(args[0]) : "";
                                        String errMsg = args != null && args.length > 1 && args[1] != null
                                                ? String.valueOf(args[1]) : "";
                                        failureInfo[0] = errCode + ": " + errMsg;
                                        latch.countDown();
                                    } else if ("setNetworkFailure".equals(name)) {
                                        callbackFired.set(true);
                                        networkFailure[0] = true;
                                        latch.countDown();
                                    }
                                    return null;
                                }
                            });
                    sUpdateSamsungToken.invoke(null, ctx, freshAcct, listenerProxy);
                    if (!callbackFired.get()) {
                        latch.await(2, TimeUnit.SECONDS);
                    }
                    if (holder[0] != null) {
                        return holder[0];
                    }
                    Log.w(TAG, "Blocking updateSamsungToken attempt " + attempt
                            + " failed (networkFailure=" + networkFailure[0]
                            + ", callbackFired=" + callbackFired.get()
                            + (failureInfo[0] != null ? ", err=" + failureInfo[0] : "") + ")");
                    if (attempt < 2 && (networkFailure[0] || !callbackFired.get())) {
                        try {
                            Thread.sleep(600L);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    } else {
                        break;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Blocking updateSamsungToken attempt " + attempt + " threw", t);
                    if (attempt >= 2) {
                        break;
                    }
                }
            }
            return null;
        }
    }

    /**
     * Replacement for {@code SamsungAccountService.getAccessToken(SAAccessTokenCallback, boolean, String)}.
     */
    public static void getAccessToken(
            final Object callback, final boolean isReqConsent, final String expiredToken) {
        if (callback == null) return;
        ensureResolved();
        if (TextUtils.isEmpty(expiredToken)) {
            Object cachedAcct = peekFreshCachedInternetAccount();
            if (cachedAcct != null) {
                String authToken = null;
                long lastUpdateTime = 0L;
                long authTokenExpiredTime = 0L;
                try {
                    authToken = sFieldAuthToken != null ? (String) sFieldAuthToken.get(cachedAcct) : null;
                    lastUpdateTime = sFieldLastUpdateTime != null
                            ? sFieldLastUpdateTime.getLong(cachedAcct) : 0L;
                    authTokenExpiredTime = sFieldAuthTokenExpiredTime != null
                            ? sFieldAuthTokenExpiredTime.getLong(cachedAcct) : 0L;
                } catch (Throwable ignored) {
                }
                long now = System.currentTimeMillis();
                boolean stillValid = !TextUtils.isEmpty(authToken)
                        && !(authTokenExpiredTime > 0L
                                && lastUpdateTime > 0L
                                && now > lastUpdateTime + Math.max(0L, authTokenExpiredTime - 60L) * 1000L);
                if (stillValid) {
                    deliverToken(authToken, nonNull(getAccountUserId(cachedAcct)), callback, isReqConsent);
                    return;
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            sTokenExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    fetchAndDeliverAccessToken(callback, isReqConsent, expiredToken);
                }
            });
        } else {
            fetchAndDeliverAccessToken(callback, isReqConsent, expiredToken);
        }
    }

    private static void fetchAndDeliverAccessToken(
            final Object callback, final boolean isReqConsent, final String expiredToken) {
        final Object acct = getInternetAccountObj(!TextUtils.isEmpty(expiredToken));
        if (acct == null) {
            invokeNoAccountError(callback);
            return;
        }

        String authToken = null;
        String refreshToken = null;
        long lastUpdateTime = 0L;
        long authTokenExpiredTime = 0L;
        try {
            authToken = sFieldAuthToken != null ? (String) sFieldAuthToken.get(acct) : null;
            refreshToken = sFieldRefreshToken != null ? (String) sFieldRefreshToken.get(acct) : null;
            lastUpdateTime = sFieldLastUpdateTime != null ? sFieldLastUpdateTime.getLong(acct) : 0L;
            authTokenExpiredTime =
                    sFieldAuthTokenExpiredTime != null ? sFieldAuthTokenExpiredTime.getLong(acct) : 0L;
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading InternetAccount fields", t);
        }

        final String fallbackUserId = nonNull(getAccountUserId(acct));
        long now = System.currentTimeMillis();
        boolean tokenExpired = !TextUtils.isEmpty(expiredToken)
                || TextUtils.isEmpty(authToken)
                || (authTokenExpiredTime > 0L
                        && lastUpdateTime > 0L
                        && now > lastUpdateTime + Math.max(0L, authTokenExpiredTime - 60L) * 1000L);

        if (!tokenExpired) {
            deliverToken(authToken, fallbackUserId, callback, isReqConsent);
            return;
        }

        if (TextUtils.isEmpty(refreshToken) || sUpdateSamsungToken == null || sListenerInterface == null) {
            if (!TextUtils.isEmpty(authToken) && TextUtils.isEmpty(expiredToken)) {
                deliverToken(authToken, fallbackUserId, callback, isReqConsent);
            } else {
                invokeAuthTokenExpiredError(callback);
            }
            return;
        }

        final Context ctx = getAppContext();
        try {
            Object listenerProxy = Proxy.newProxyInstance(
                    sListenerInterface.getClassLoader(),
                    new Class<?>[]{sListenerInterface},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("onReceived".equals(name)) {
                                String newToken = args != null && args.length > 0 && args[0] != null
                                        ? (String) args[0]
                                        : "";
                                String newUserId = args != null && args.length > 1 && args[1] != null
                                        ? (String) args[1]
                                        : fallbackUserId;
                                invalidateAccountCache();
                                deliverToken(newToken, newUserId, callback, isReqConsent);
                            } else if ("setFailureMessage".equals(name)) {
                                invokeAuthTokenExpiredError(callback);
                            } else if ("setNetworkFailure".equals(name)) {
                                invokeError(callback, "network_failure");
                            }
                            return null;
                        }
                    });
            sUpdateSamsungToken.invoke(null, ctx, acct, listenerProxy);
        } catch (Throwable t) {
            Log.w(TAG, "updateSamsungToken failed", t);
            invokeAuthTokenExpiredError(callback);
        }
    }

    private static void deliverToken(
            String authToken, String userId, Object callback, boolean isReqConsent) {
        try {
            String safeToken = nonNull(authToken);
            String safeUserId = nonNull(userId);
            String cc = getCountryCode3();
            if (isReqConsent) {
                Method m = callback.getClass().getMethod(
                        "onConsentListReceived",
                        boolean.class,
                        Bundle.class,
                        String.class,
                        String.class);
                m.setAccessible(true);
                m.invoke(callback, true, new Bundle(), safeToken, cc);
            } else {
                Method m = callback.getClass().getMethod(
                        "onAccessTokenAcquired",
                        String.class,
                        String.class,
                        String.class,
                        String.class);
                m.setAccessible(true);
                m.invoke(callback, cc, safeToken, DEFAULT_API_SERVER_URL, safeUserId);
            }
        } catch (Throwable t) {
            Log.w(TAG, "deliverToken failed", t);
        }
    }

    private static void invokeNoAccountError(Object callback) {
        try {
            Method m = callback.getClass().getMethod("onNoAccountError");
            m.setAccessible(true);
            m.invoke(callback);
        } catch (Throwable t) {
            Log.w(TAG, "onNoAccountError failed", t);
        }
    }

    private static void invokeAuthTokenExpiredError(Object callback) {
        try {
            Method m = callback.getClass().getMethod("onAuthTokenExpiredError");
            m.setAccessible(true);
            m.invoke(callback);
        } catch (Throwable t) {
            Log.w(TAG, "onAuthTokenExpiredError failed", t);
        }
    }

    private static void invokeError(Object callback, String errorCode) {
        try {
            Method m = callback.getClass().getMethod("onError", String.class);
            m.setAccessible(true);
            m.invoke(callback, nonNull(errorCode));
        } catch (Throwable t) {
            Log.w(TAG, "onError failed", t);
        }
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }

    private static String getCountryCode3() {
        ensureResolved();
        if (sGetCountry3DigitsIso != null) {
            try {
                String iso3 = (String) sGetCountry3DigitsIso.invoke(null);
                if (!TextUtils.isEmpty(iso3)) return iso3;
            } catch (Throwable ignored) {
            }
        }
        try {
            String iso3 = Locale.getDefault().getISO3Country();
            if (!TextUtils.isEmpty(iso3)) return iso3;
        } catch (Throwable ignored) {
        }
        return "USA";
    }
}
