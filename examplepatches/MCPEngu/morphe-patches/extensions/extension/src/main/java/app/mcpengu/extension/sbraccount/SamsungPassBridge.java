package app.mcpengu.extension.sbraccount;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.util.SparseArray;
import android.view.ViewStructure;
import android.view.autofill.AutofillManager;
import android.view.autofill.AutofillValue;

import app.mcpengu.extension.sbrpasskey.PasskeyAuthenticator;
import app.mcpengu.extension.sbrpasskey.PasskeyCryptoStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Dual-mode Samsung Pass bridge:
 * <ul>
 *   <li>When signed with Samsung's privileged permissions ({@code EASYSIGNIN} + {@code autofillform}),
 *       passes through to stock Samsung Pass behavior.</li>
 *   <li>When re-signed, unblocks Android's {@code AutofillManager} / {@code SamsungPassAutofill}
 *       ({@code com.samsung.android.samsungpassautofill}) and Credential Manager in
 *       {@code Terrace} / {@code TinContentViewWithAutofill} / {@code AutofillManagerWrapper},
 *       and guards private-provider calls in {@code SamsungPassPasswordStore} and
 *       {@code SamsungPassWebData} against {@link SecurityException}.</li>
 * </ul>
 */
public final class SamsungPassBridge {
    private static final String TAG = "app.mcpengu.sbr.Pass";

    private static final String PERM_EASYSIGNIN = "com.samsung.android.samsungpass.permission.EASYSIGNIN";
    private static final String PERM_AUTOFILLFORM = "com.samsung.android.samsungpass.permission.autofillform";
    private static final String SPASS_PKG = "com.samsung.android.samsungpass";
    private static final String SPASS_AUTOFILL_PKG = "com.samsung.android.samsungpassautofill";
    private static final String GMS_PKG = "com.google.android.gms";
    private static final String CREDMAN_ACTION = "android.service.credentials.CredentialProviderService";
    private static final String PREFS_NAME = "mcpengu_pass_prefs";
    private static final String PASSKEY_PREFS_NAME = "mcpengu_passkey_prefs";
    private static final String KEY_USER_CHOSE_LOCAL = "user_chose_local_storage";
    private static final String KEY_REJECTED_CREDMAN_SIG = "rejected_credman_sig";
    private static final String KEY_REJECTED_CREDMAN_REASON = "rejected_credman_reason";
    private static final long CREDMAN_CACHE_TTL_MS = 5000L;
    private static final long CREDMAN_TRUST_TTL_MS = 30_000L;
    private static final long AUTOFILL_ACTIVE_TTL_MS = 5000L;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final String[] BITWARDEN_ALLOWLIST_ASSETS = new String[] {
            "assets/fido2_privileged_google.json",
            "assets/fido2_privileged_community.json"
    };

    private static volatile long sThirdPartyCredManCheckedAtMs;
    private static volatile boolean sHasThirdPartyCredMan;
    private static volatile long sActiveCredManPkgsAtMs;
    private static volatile List<String> sActiveCredManPkgs;
    private static volatile long sTrustCheckedAtMs;
    private static volatile String sCachedTrustFingerprint;
    private static volatile Boolean sCachedTrustResult;
    private static volatile Boolean sHasPrivatePassPerms;
    private static volatile long sAutofillActiveAtMs;
    private static volatile boolean sAutofillActive;
    private static volatile java.lang.reflect.Method sSpassGetInstance;
    private static volatile java.lang.reflect.Method sSpassIsSyncSet;
    private static volatile Field sTinTerraceField;
    private static volatile Method sTerraceProvideAutofill;
    private static volatile Method sTerraceAutofill;
    private static volatile Integer sSemPlatformInt;
    private static volatile Method sProviderForceNotify;
    private static volatile Method sProviderGetWrapper;
    private static volatile Method sWrapperCommit;
    private static volatile Field sProviderRequestField;
    private static volatile Field sProviderUmaField;
    private static volatile Method sUmaOnFormSubmitted;
    private static volatile Object sEmptyPasswordForms;
    private static volatile Object sEmptyProfiles;
    private static volatile Object sEmptyCreditCards;
    private static volatile Object sEmptyOtpForms;
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Method> sBoolCallMethods =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Method> sArrayCallMethods =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Method> sAddLoginImplMethods =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Field sAuthSelectionField;
    private static volatile java.lang.reflect.Constructor<?> sAuthSelectionCtor;
    private static volatile Field sAuthSelectionRkField;

    private SamsungPassBridge() {
    }

    private static boolean isPackageInstalled(Context ctx, String pkg) {
        if (ctx == null || pkg == null) return false;
        try {
            ctx.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isPersonalDataSyncSetSafe() {
        try {
            java.lang.reflect.Method getInst = sSpassGetInstance;
            java.lang.reflect.Method isSync = sSpassIsSyncSet;
            if (getInst == null || isSync == null) {
                ClassLoader cl = SamsungPassBridge.class.getClassLoader();
                Class<?> spassCls = Class.forName(
                        "com.sec.android.app.sbrowser.samsungpass.SamsungPass", false, cl);
                getInst = spassCls.getMethod("getInstance");
                isSync = spassCls.getMethod("isPersonalDataSyncSet");
                sSpassGetInstance = getInst;
                sSpassIsSyncSet = isSync;
            }
            Object spass = getInst.invoke(null);
            Object res = isSync.invoke(spass);
            return res instanceof Boolean && (Boolean) res;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isUserChoseLocalStorage(Context ctx) {
        if (ctx == null) return false;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            return sp.getBoolean(KEY_USER_CHOSE_LOCAL, false);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void setUserChoseLocalStorage(Context ctx, boolean choseLocal) {
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_USER_CHOSE_LOCAL, choseLocal)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void onUserChoseLocalStorage() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return;
        setUserChoseLocalStorage(ctx, true);
    }

    public static void onNativeInitSuccess() {
        final Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return;
        if (isUserChoseLocalStorage(ctx) || !isFrameworkAutofillActive(ctx)) {
            return;
        }
        Runnable task = new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = SamsungPassBridge.class.getClassLoader();
                    Class<?> syncMgrCls = Class.forName(
                            "com.sec.android.app.sbrowser.settings.autofill.AutofillSyncManager", false, cl);
                    Object syncMgr = syncMgrCls.getDeclaredMethod("getInstance").invoke(null);
                    syncMgrCls.getDeclaredMethod("setSync", boolean.class).invoke(syncMgr, true);

                    Class<?> storageFragCls = Class.forName(
                            "com.sec.android.app.sbrowser.settings.autofill.AutofillFormsStorageFragment",
                            false, cl);
                    storageFragCls.getMethod("refreshTabs", boolean.class, boolean.class)
                            .invoke(null, true, false);
                    Log.i(TAG, "Auto-enabled framework autofill sync (personal_data_sync_set=true)");
                } catch (Throwable t) {
                    Log.w(TAG, "onNativeInitSuccess failed", t);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }

    public static boolean hasPrivatePassPermissions(Context ctx) {
        Boolean cached = sHasPrivatePassPerms;
        if (cached != null) return cached;
        if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return false;
        try {
            boolean has = ctx.checkSelfPermission(PERM_EASYSIGNIN) == PackageManager.PERMISSION_GRANTED
                    && ctx.checkSelfPermission(PERM_AUTOFILLFORM) == PackageManager.PERMISSION_GRANTED;
            sHasPrivatePassPerms = has;
            return has;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean shouldSkipPrivatePassStore() {
        return !hasPrivatePassPermissions(SamsungAccountBridge.getApplicationContextSafe());
    }

    public static boolean isFrameworkAutofillActive(Context ctx) {
        if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return false;
        long now = SystemClock.uptimeMillis();
        if (now - sAutofillActiveAtMs < AUTOFILL_ACTIVE_TTL_MS && sAutofillActiveAtMs != 0L) {
            return sAutofillActive;
        }
        try {
            AutofillManager am = ctx.getSystemService(AutofillManager.class);
            boolean active = am != null && am.isEnabled();
            sAutofillActive = active;
            sAutofillActiveAtMs = now;
            return active;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isSamsungPassAutofillSelected(Context ctx) {
        if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return false;
        try {
            AutofillManager am = ctx.getSystemService(AutofillManager.class);
            if (am == null || !am.isEnabled()) return false;
            ComponentName cn = am.getAutofillServiceComponentName();
            return cn != null && SPASS_AUTOFILL_PKG.equals(cn.getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    // --- AutofillManagerWrapper / Terrace / TinContentViewWithAutofill hooks ---

    public static boolean isPersonalDataSyncAvailableOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return false;
        return isFrameworkAutofillActive(ctx)
                || isPackageInstalled(ctx, SPASS_PKG)
                || isPackageInstalled(ctx, SPASS_AUTOFILL_PKG);
    }

    public static int isDeviceVirtualViewSupportedOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return -1;
        return (isFrameworkAutofillActive(ctx) && isPersonalDataSyncSetSafe()) ? 1 : 0;
    }

    private static Method getBoolCallMethod(Class<?> cls) throws NoSuchMethodException {
        Method m = sBoolCallMethods.get(cls);
        if (m == null) {
            m = cls.getMethod("call", boolean.class);
            sBoolCallMethods.putIfAbsent(cls, m);
        }
        return m;
    }

    private static Method getArrayCallMethod(Class<?> cls, Class<?> arrCls) throws NoSuchMethodException {
        Method m = sArrayCallMethods.get(cls);
        if (m == null) {
            m = cls.getMethod("call", arrCls);
            sArrayCallMethods.putIfAbsent(cls, m);
        }
        return m;
    }

    public static boolean handleSamsungPassServiceIsActivated(Object callback) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return false;
        if (callback != null) {
            boolean active = isFrameworkAutofillActive(ctx) && isPersonalDataSyncSetSafe();
            try {
                getBoolCallMethod(callback.getClass()).invoke(callback, active);
            } catch (Throwable t) {
                Log.w(TAG, "handleSamsungPassServiceIsActivated callback failed", t);
            }
        }
        return true;
    }

    public static boolean isFrameworkAutofillOverride(Object autofillManagerWrapper) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return false;
        return isFrameworkAutofillActive(ctx);
    }

    public static boolean resolveImportantForAutofill(Object terrace, boolean originalFlag) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return originalFlag;
        return isFrameworkAutofillActive(ctx) && isPersonalDataSyncSetSafe();
    }

    public static boolean handleOnProvideAutofillVirtualStructure(
            Object tinContentViewWithAutofill, ViewStructure structure, int flags) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx) || !isFrameworkAutofillActive(ctx) || !isPersonalDataSyncSetSafe()) {
            return false;
        }
        try {
            Field f = sTinTerraceField;
            if (f == null || f.getDeclaringClass() != tinContentViewWithAutofill.getClass()) {
                f = tinContentViewWithAutofill.getClass().getDeclaredField("mTerrace");
                f.setAccessible(true);
                sTinTerraceField = f;
            }
            Object terrace = f.get(tinContentViewWithAutofill);
            if (terrace != null) {
                Method m = sTerraceProvideAutofill;
                if (m == null || m.getDeclaringClass() != terrace.getClass()) {
                    m = terrace.getClass().getMethod(
                            "onProvideAutoFillVirtualStructure", ViewStructure.class, int.class);
                    sTerraceProvideAutofill = m;
                }
                m.invoke(terrace, structure, flags);
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "handleOnProvideAutofillVirtualStructure failed", t);
        }
        return false;
    }

    public static boolean handleAutofill(Object tinContentViewWithAutofill, SparseArray<AutofillValue> values) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx) || !isFrameworkAutofillActive(ctx) || !isPersonalDataSyncSetSafe()) {
            return false;
        }
        try {
            Field f = sTinTerraceField;
            if (f == null || f.getDeclaringClass() != tinContentViewWithAutofill.getClass()) {
                f = tinContentViewWithAutofill.getClass().getDeclaredField("mTerrace");
                f.setAccessible(true);
                sTinTerraceField = f;
            }
            Object terrace = f.get(tinContentViewWithAutofill);
            if (terrace != null) {
                Method m = sTerraceAutofill;
                if (m == null || m.getDeclaringClass() != terrace.getClass()) {
                    m = terrace.getClass().getMethod("autofill", SparseArray.class);
                    sTerraceAutofill = m;
                }
                m.invoke(terrace, values);
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "handleAutofill failed", t);
        }
        return false;
    }

    public static boolean handleOnFormSubmitted(Object autofillProvider, int submissionSource) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx) || !isFrameworkAutofillActive(ctx) || !isPersonalDataSyncSetSafe()) {
            return false;
        }
        Integer semInt = sSemPlatformInt;
        if (semInt == null) {
            try {
                semInt = Build.VERSION.class.getDeclaredField("SEM_PLATFORM_INT").getInt(null);
            } catch (Throwable ignored) {
                semInt = 0;
            }
            sSemPlatformInt = semInt;
        }
        if (semInt - 90000 >= 60101) {
            return false;
        }
        if (autofillProvider == null) return false;
        try {
            Class<?> cls = autofillProvider.getClass();
            Method forceNotify = sProviderForceNotify;
            if (forceNotify == null || forceNotify.getDeclaringClass() != cls) {
                forceNotify = cls.getDeclaredMethod("forceNotifyFormValues");
                forceNotify.setAccessible(true);
                sProviderForceNotify = forceNotify;
            }
            forceNotify.invoke(autofillProvider);

            Method getWrapper = sProviderGetWrapper;
            if (getWrapper == null || getWrapper.getDeclaringClass() != cls) {
                getWrapper = cls.getMethod("getAutofillManagerWrapper");
                sProviderGetWrapper = getWrapper;
            }
            Object wrapper = getWrapper.invoke(autofillProvider);
            if (wrapper != null) {
                Method commit = sWrapperCommit;
                if (commit == null || commit.getDeclaringClass() != wrapper.getClass()) {
                    commit = wrapper.getClass().getMethod("commit", int.class);
                    sWrapperCommit = commit;
                }
                commit.invoke(wrapper, submissionSource);
            }

            Field reqField = sProviderRequestField;
            if (reqField == null || reqField.getDeclaringClass() != cls) {
                reqField = cls.getDeclaredField("mRequest");
                reqField.setAccessible(true);
                sProviderRequestField = reqField;
            }
            reqField.set(autofillProvider, null);

            Field umaField = sProviderUmaField;
            if (umaField == null || umaField.getDeclaringClass() != cls) {
                umaField = cls.getDeclaredField("mAutofillUMA");
                umaField.setAccessible(true);
                sProviderUmaField = umaField;
            }
            Object uma = umaField.get(autofillProvider);
            if (uma != null) {
                Method onSubmitted = sUmaOnFormSubmitted;
                if (onSubmitted == null || onSubmitted.getDeclaringClass() != uma.getClass()) {
                    onSubmitted = uma.getClass().getMethod("onFormSubmitted", int.class);
                    sUmaOnFormSubmitted = onSubmitted;
                }
                onSubmitted.invoke(uma, submissionSource);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleOnFormSubmitted failed", t);
            return false;
        }
    }

    // --- Private Store Guards (SamsungPassPasswordStore & SamsungPassWebData) ---

    public static boolean handleSkipFillMatchingLogins(Object response) {
        if (!shouldSkipPrivatePassStore()) return false;
        if (response != null) {
            try {
                Object emptyArr = sEmptyPasswordForms;
                if (emptyArr == null) {
                    Class<?> formCls = Class.forName(
                            "com.sec.terrace.services.autofill.password.mojom.TerracePasswordForm",
                            false, SamsungPassBridge.class.getClassLoader());
                    emptyArr = Array.newInstance(formCls, 0);
                    sEmptyPasswordForms = emptyArr;
                }
                getArrayCallMethod(response.getClass(), emptyArr.getClass()).invoke(response, emptyArr);
            } catch (Throwable t) {
                Log.w(TAG, "handleSkipFillMatchingLogins callback failed", t);
            }
        }
        return true;
    }

    public static void handleAddOrUpdateLogin(Object store, Object form, Object response) {
        boolean ok = false;
        if (!shouldSkipPrivatePassStore() && store != null && form != null) {
            try {
                Class<?> storeCls = store.getClass();
                Method m = sAddLoginImplMethods.get(storeCls);
                if (m == null) {
                    m = storeCls.getDeclaredMethod("addLoginImpl", form.getClass());
                    m.setAccessible(true);
                    sAddLoginImplMethods.putIfAbsent(storeCls, m);
                }
                Boolean res = (Boolean) m.invoke(store, form);
                ok = res != null && res;
            } catch (Throwable t) {
                Log.w(TAG, "addLoginImpl failed", t);
            }
        }
        if (response != null) {
            try {
                getBoolCallMethod(response.getClass()).invoke(response, ok);
            } catch (Throwable t) {
                Log.w(TAG, "handleAddOrUpdateLogin callback failed", t);
            }
        }
    }

    public static boolean handleSkipBooleanMojoCallback(Object response) {
        if (!shouldSkipPrivatePassStore()) return false;
        if (response != null) {
            try {
                getBoolCallMethod(response.getClass()).invoke(response, false);
            } catch (Throwable t) {
                Log.w(TAG, "handleSkipBooleanMojoCallback failed", t);
            }
        }
        return true;
    }

    public static boolean handleSkipGetProfiles(Object response) {
        if (!shouldSkipPrivatePassStore()) return false;
        if (response != null) {
            try {
                Object emptyArr = sEmptyProfiles;
                if (emptyArr == null) {
                    Class<?> profileCls = Class.forName(
                            "com.sec.terrace.services.autofill.mojom.TerraceAutofillProfile",
                            false, SamsungPassBridge.class.getClassLoader());
                    emptyArr = Array.newInstance(profileCls, 0);
                    sEmptyProfiles = emptyArr;
                }
                getArrayCallMethod(response.getClass(), emptyArr.getClass()).invoke(response, emptyArr);
            } catch (Throwable t) {
                Log.w(TAG, "handleSkipGetProfiles callback failed", t);
            }
        }
        return true;
    }

    public static boolean handleSkipGetCreditCards(Object response) {
        if (!shouldSkipPrivatePassStore()) return false;
        if (response != null) {
            try {
                Object emptyArr = sEmptyCreditCards;
                if (emptyArr == null) {
                    Class<?> cardCls = Class.forName(
                            "com.sec.terrace.services.autofill.mojom.TerraceCreditCard",
                            false, SamsungPassBridge.class.getClassLoader());
                    emptyArr = Array.newInstance(cardCls, 0);
                    sEmptyCreditCards = emptyArr;
                }
                getArrayCallMethod(response.getClass(), emptyArr.getClass()).invoke(response, emptyArr);
            } catch (Throwable t) {
                Log.w(TAG, "handleSkipGetCreditCards callback failed", t);
            }
        }
        return true;
    }

    public static boolean handleSkipFillOtpMatchingLogins(Object response) {
        if (!shouldSkipPrivatePassStore()) return false;
        if (response != null) {
            try {
                Object emptyArr = sEmptyOtpForms;
                if (emptyArr == null) {
                    Class<?> otpCls = Class.forName(
                            "com.sec.terrace.services.autofill.otp.mojom.TerraceOtpForm",
                            false, SamsungPassBridge.class.getClassLoader());
                    emptyArr = Array.newInstance(otpCls, 0);
                    sEmptyOtpForms = emptyArr;
                }
                getArrayCallMethod(response.getClass(), emptyArr.getClass()).invoke(response, emptyArr);
            } catch (Throwable t) {
                Log.w(TAG, "handleSkipFillOtpMatchingLogins callback failed", t);
            }
        }
        return true;
    }

    // --- Settings UI & Launch Bridge ---

    public static void handleTurnOnSamsungPassFull(
            Object fragment, Object dataMigrationService, Object nameAndPasswordMigration) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) {
            try {
                if (dataMigrationService != null && fragment != null) {
                    Class<?> cbCls = Class.forName(
                            "com.sec.android.app.sbrowser.autofill.personal_data.DataMigrationService$DataMigrationListener",
                            false, SamsungPassBridge.class.getClassLoader());
                    Object cb = java.lang.reflect.Proxy.newProxyInstance(
                            cbCls.getClassLoader(),
                            new Class<?>[]{cbCls},
                            new java.lang.reflect.InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    handleTurnOnSamsungPass(fragment);
                                    return null;
                                }
                            });
                    dataMigrationService.getClass().getMethod("migrateFromLocalToSamsungPass", cbCls)
                            .invoke(dataMigrationService, cb);
                }
                if (nameAndPasswordMigration != null && fragment != null) {
                    Activity act = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
                    for (Method m : nameAndPasswordMigration.getClass().getMethods()) {
                        if ("migrateAllData".equals(m.getName()) && m.getParameterTypes().length == 2) {
                            m.invoke(nameAndPasswordMigration, act, fragment);
                            break;
                        }
                    }
                }
                if (fragment != null) {
                    fragment.getClass().getMethod("refreshTabs", boolean.class, boolean.class)
                            .invoke(null, true, true);
                }
            } catch (Throwable t) {
                Log.w(TAG, "Stock handleTurnOnSamsungPassFull failed", t);
            }
            return;
        }
        handleTurnOnSamsungPass(fragment);
    }

    public static boolean handleTurnOnSamsungPass(Object fragment) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return false;
        try {
            setUserChoseLocalStorage(ctx, false);
            ClassLoader cl = SamsungPassBridge.class.getClassLoader();
            Class<?> syncMgrCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.autofill.AutofillSyncManager", false, cl);
            Object syncMgr = syncMgrCls.getDeclaredMethod("getInstance").invoke(null);
            syncMgrCls.getDeclaredMethod("setSync", boolean.class).invoke(syncMgr, true);

            Class<?> pdmCls = Class.forName(
                    "com.sec.terrace.browser.autofill.TerracePersonalDataManager", false, cl);
            Object pdm = pdmCls.getMethod("getInstance").invoke(null);
            pdmCls.getMethod("forceReloadData").invoke(pdm);

            if (fragment != null) {
                Method update = fragment.getClass().getDeclaredMethod("updateCheckStatus");
                update.setAccessible(true);
                update.invoke(fragment);

                Method refreshTabs = fragment.getClass().getMethod("refreshTabs", boolean.class, boolean.class);
                refreshTabs.invoke(null, true, true);

                Activity act = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
                if (act != null && !isFrameworkAutofillActive(act) && isPackageInstalled(act, SPASS_AUTOFILL_PKG)) {
                    try {
                        Intent intent = new Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE);
                        intent.setData(Uri.parse("package:" + SPASS_AUTOFILL_PKG));
                        act.startActivity(intent);
                    } catch (Throwable ignored) {
                    }
                }
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleTurnOnSamsungPass failed", t);
            return false;
        }
    }

    public static boolean handleTurnOnSamsungPassFromPrefFragment(Object fragment) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return false;
        try {
            setUserChoseLocalStorage(ctx, false);
            ClassLoader cl = SamsungPassBridge.class.getClassLoader();
            Class<?> syncMgrCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.autofill.AutofillSyncManager", false, cl);
            Object syncMgr = syncMgrCls.getDeclaredMethod("getInstance").invoke(null);
            syncMgrCls.getDeclaredMethod("setSync", boolean.class).invoke(syncMgr, true);

            if (fragment != null) {
                Class<?> fragCls = fragment.getClass();
                try {
                    Field storagePrefField = fragCls.getDeclaredField("mAutofillFormsStoragePreference");
                    storagePrefField.setAccessible(true);
                    Object storagePref = storagePrefField.get(fragment);
                    if (storagePref != null) {
                        storagePref.getClass().getMethod("setVisible", boolean.class).invoke(storagePref, true);
                    }
                } catch (Throwable ignored) {
                }

                try {
                    Field anyPwField = fragCls.getDeclaredField("mIsAnyPasswordInNative");
                    anyPwField.setAccessible(true);
                    anyPwField.setBoolean(fragment, false);
                } catch (Throwable ignored) {
                }

                try {
                    Method updateUi = fragCls.getDeclaredMethod("lambda$createPreferences$4");
                    updateUi.setAccessible(true);
                    updateUi.invoke(fragment);
                } catch (Throwable ignored) {
                }
            }

            Class<?> pdmCls = Class.forName(
                    "com.sec.terrace.browser.autofill.TerracePersonalDataManager", false, cl);
            Object pdm = pdmCls.getMethod("getInstance").invoke(null);
            pdmCls.getMethod("forceReloadData").invoke(pdm);

            Class<?> storageFragCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.autofill.AutofillFormsStorageFragment",
                    false, cl);
            storageFragCls.getMethod("refreshTabs", boolean.class, boolean.class)
                    .invoke(null, true, true);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleTurnOnSamsungPassFromPrefFragment failed", t);
            return false;
        }
    }

    // --- WebAuthn / Passkey Non-Root Handling ---

    private static boolean isSystemOrAllowlistedCredManPackage(String pkg) {
        return pkg == null
                || pkg.isEmpty()
                || SPASS_AUTOFILL_PKG.equals(pkg)
                || GMS_PKG.equals(pkg)
                || "android".equals(pkg)
                || "com.android.credentialmanager".equals(pkg);
    }

    private static boolean containsThirdPartyProviderComponentList(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String[] entries = raw.split(":");
        for (String entry : entries) {
            if (entry == null) continue;
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) continue;
            int slash = trimmed.indexOf('/');
            String pkg = slash > 0 ? trimmed.substring(0, slash) : trimmed;
            if (!isSystemOrAllowlistedCredManPackage(pkg)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasThirdPartyCredManProvider(Context ctx) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) return false;
        long now = android.os.SystemClock.elapsedRealtime();
        if (sThirdPartyCredManCheckedAtMs != 0L && (now - sThirdPartyCredManCheckedAtMs) < CREDMAN_CACHE_TTL_MS) {
            return sHasThirdPartyCredMan;
        }

        boolean found = false;
        boolean readSettings = false;
        try {
            String primary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service_primary");
            String secondary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service");
            if ((primary != null && !primary.isEmpty()) || (secondary != null && !secondary.isEmpty())) {
                readSettings = true;
                found = containsThirdPartyProviderComponentList(primary)
                        || containsThirdPartyProviderComponentList(secondary);
            }
        } catch (Throwable ignored) {
        }

        if (!readSettings) {
            try {
                List<ResolveInfo> services = ctx.getPackageManager().queryIntentServices(
                        new Intent(CREDMAN_ACTION), 0);
                if (services != null) {
                    for (ResolveInfo ri : services) {
                        if (ri != null && ri.serviceInfo != null
                                && !isSystemOrAllowlistedCredManPackage(ri.serviceInfo.packageName)) {
                            found = true;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        sHasThirdPartyCredMan = found;
        sThirdPartyCredManCheckedAtMs = now;
        return found;
    }

    public static boolean hasThirdPartyCredManProviderPublic(Context ctx) {
        return hasThirdPartyCredManProvider(ctx);
    }

    private static boolean isBitwardenPackage(String pkg) {
        return "com.x8bit.bitwarden".equals(pkg) || "com.x8bit.bitwarden.beta".equals(pkg);
    }

    private static void collectThirdPartyPackages(Set<String> out, String raw) {
        if (raw == null || raw.isEmpty()) return;
        for (String entry : raw.split(":")) {
            if (entry == null) continue;
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) continue;
            int slash = trimmed.indexOf('/');
            String pkg = slash > 0 ? trimmed.substring(0, slash) : trimmed;
            if (!isSystemOrAllowlistedCredManPackage(pkg)) {
                out.add(pkg);
            }
        }
    }

    private static List<String> getActiveThirdPartyCredManPackages(Context ctx) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) return Collections.emptyList();
        long now = SystemClock.uptimeMillis();
        List<String> cached = sActiveCredManPkgs;
        if (cached != null && now - sActiveCredManPkgsAtMs < CREDMAN_TRUST_TTL_MS) {
            return cached;
        }
        Set<String> out = new LinkedHashSet<>();
        boolean readSettings = false;
        try {
            String primary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service_primary");
            String secondary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service");
            if ((primary != null && !primary.isEmpty()) || (secondary != null && !secondary.isEmpty())) {
                readSettings = true;
                collectThirdPartyPackages(out, primary);
                collectThirdPartyPackages(out, secondary);
            }
        } catch (Throwable ignored) {
        }
        if (!readSettings) {
            try {
                List<ResolveInfo> services = ctx.getPackageManager().queryIntentServices(
                        new Intent(CREDMAN_ACTION), 0);
                if (services != null) {
                    for (ResolveInfo ri : services) {
                        if (ri != null && ri.serviceInfo != null
                                && !isSystemOrAllowlistedCredManPackage(ri.serviceInfo.packageName)) {
                            out.add(ri.serviceInfo.packageName);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        List<String> result = out.isEmpty()
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(out));
        sActiveCredManPkgs = result;
        sActiveCredManPkgsAtMs = now;
        return result;
    }

    private static String buildActiveCredManFingerprint(Context ctx, List<String> pkgs) {
        String myPkg = ctx != null ? ctx.getPackageName() : "";
        String mySha = PasskeyCryptoStore.getRuntimeSigningCertSha256(ctx);
        List<String> sorted = new ArrayList<>(pkgs);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        sb.append(myPkg).append('|').append(mySha);
        PackageManager pm = ctx != null ? ctx.getPackageManager() : null;
        for (String pkg : sorted) {
            long updateTime = 0L;
            if (pm != null) {
                try {
                    PackageInfo pi = pm.getPackageInfo(pkg, 0);
                    updateTime = pi.lastUpdateTime;
                } catch (Throwable ignored) {
                }
            }
            sb.append('|').append(pkg).append('@').append(updateTime);
        }
        return sb.toString();
    }

    private static String normalizeFingerprintHex(String raw) {
        if (raw == null) return "";
        return raw.trim().replace(":", "").toUpperCase(java.util.Locale.US);
    }

    /**
     * Checks an Android {@code {"apps": [...]}} privileged browser allowlist JSON for an entry
     * matching both {@code targetPkg} and {@code targetCertSha256}.
     *
     * @return {@code Boolean.TRUE} if found, {@code Boolean.FALSE} if parsed cleanly and absent,
     *         or {@code null} if {@code jsonText} is malformed.
     */
    public static Boolean isCallerInPrivilegedAppsJson(
            String jsonText, String targetPkg, String targetCertSha256) {
        if (jsonText == null || targetPkg == null || targetPkg.isEmpty()
                || targetCertSha256 == null || targetCertSha256.isEmpty()) {
            return null;
        }
        String normTargetSha = normalizeFingerprintHex(targetCertSha256);
        if (normTargetSha.length() != 64) return null;
        try {
            JSONObject root = new JSONObject(jsonText);
            JSONArray apps = root.optJSONArray("apps");
            if (apps == null) return null;
            for (int i = 0; i < apps.length(); i++) {
                JSONObject app = apps.optJSONObject(i);
                if (app == null) continue;
                JSONObject info = app.optJSONObject("info");
                if (info == null) continue;
                String pkgName = info.optString("package_name", "");
                if (!targetPkg.equals(pkgName)) continue;
                JSONArray sigs = info.optJSONArray("signatures");
                if (sigs == null) continue;
                for (int j = 0; j < sigs.length(); j++) {
                    JSONObject sigObj = sigs.optJSONObject(j);
                    if (sigObj == null) continue;
                    String sha = normalizeFingerprintHex(sigObj.optString("cert_fingerprint_sha256", ""));
                    if (normTargetSha.equals(sha)) {
                        return Boolean.TRUE;
                    }
                }
            }
            return Boolean.FALSE;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Boolean checkApkPrivilegedAllowlist(
            Context ctx, String providerPkg, String[] assetPaths) {
        if (ctx == null || providerPkg == null || assetPaths == null) return null;
        String myPkg = ctx.getPackageName();
        String mySha = PasskeyCryptoStore.getRuntimeSigningCertSha256(ctx);
        if (myPkg == null || myPkg.isEmpty() || mySha == null || mySha.isEmpty()) return null;

        try {
            ApplicationInfo ai = ctx.getPackageManager().getApplicationInfo(providerPkg, 0);
            if (ai == null || ai.publicSourceDir == null) return null;
            boolean parsedAny = false;
            try (ZipFile zf = new ZipFile(ai.publicSourceDir)) {
                for (String assetPath : assetPaths) {
                    ZipEntry entry = zf.getEntry(assetPath);
                    if (entry == null) continue;
                    try (InputStream is = zf.getInputStream(entry)) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int total = 0;
                        int r;
                        while ((r = is.read(buf)) >= 0) {
                            total += r;
                            if (total > 2 * 1024 * 1024) {
                                throw new IllegalStateException("allowlist asset exceeds 2 MB");
                            }
                            baos.write(buf, 0, r);
                        }
                        String json = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                        Boolean match = isCallerInPrivilegedAppsJson(json, myPkg, mySha);
                        if (match != null) {
                            parsedAny = true;
                            if (Boolean.TRUE.equals(match)) {
                                return Boolean.TRUE;
                            }
                        }
                    }
                }
            }
            return parsedAny ? Boolean.FALSE : null;
        } catch (Throwable t) {
            Log.w(TAG, "checkApkPrivilegedAllowlist failed for " + providerPkg, t);
            return null;
        }
    }

    public static boolean hasTrustedThirdPartyCredManProvider(Context ctx) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) return false;
        long now = SystemClock.uptimeMillis();
        Boolean cachedResult = sCachedTrustResult;
        if (cachedResult != null && now - sTrustCheckedAtMs < CREDMAN_TRUST_TTL_MS) {
            return cachedResult.booleanValue();
        }
        List<String> pkgs = getActiveThirdPartyCredManPackages(ctx);
        if (pkgs.isEmpty()) return false;

        String fp = buildActiveCredManFingerprint(ctx, pkgs);
        try {
            SharedPreferences sp = ctx.getApplicationContext()
                    .getSharedPreferences(PASSKEY_PREFS_NAME, Context.MODE_PRIVATE);
            if (fp.equals(sp.getString(KEY_REJECTED_CREDMAN_SIG, ""))) {
                sCachedTrustFingerprint = fp;
                sCachedTrustResult = Boolean.FALSE;
                sTrustCheckedAtMs = now;
                return false;
            }
        } catch (Throwable ignored) {
        }

        if (fp.equals(sCachedTrustFingerprint) && sCachedTrustResult != null) {
            sTrustCheckedAtMs = now;
            return sCachedTrustResult.booleanValue();
        }

        boolean hasPotentiallyTrusted = false;
        for (String pkg : pkgs) {
            if (isBitwardenPackage(pkg)) {
                Boolean allowed = checkApkPrivilegedAllowlist(ctx, pkg, BITWARDEN_ALLOWLIST_ASSETS);
                if (Boolean.TRUE.equals(allowed)) {
                    hasPotentiallyTrusted = true;
                    break;
                }
            } else {
                hasPotentiallyTrusted = true;
                break;
            }
        }

        sCachedTrustFingerprint = fp;
        sCachedTrustResult = Boolean.valueOf(hasPotentiallyTrusted);
        sTrustCheckedAtMs = now;
        return hasPotentiallyTrusted;
    }

    public static void markActiveCredManRejected(Context ctx, String reason) {
        if (ctx == null) return;
        sActiveCredManPkgsAtMs = 0L;
        List<String> pkgs = getActiveThirdPartyCredManPackages(ctx);
        if (pkgs.isEmpty()) return;
        String fp = buildActiveCredManFingerprint(ctx, pkgs);
        try {
            ctx.getApplicationContext()
                    .getSharedPreferences(PASSKEY_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_REJECTED_CREDMAN_SIG, fp)
                    .putString(KEY_REJECTED_CREDMAN_REASON, reason != null ? reason : "")
                    .apply();
        } catch (Throwable ignored) {
        }
        sCachedTrustFingerprint = fp;
        sCachedTrustResult = Boolean.FALSE;
        sTrustCheckedAtMs = SystemClock.uptimeMillis();
        Log.i(TAG, "Marked CredMan provider untrusted for this signature: " + reason);
    }

    public static void clearCredManRejectionCache(Context ctx) {
        if (ctx != null) {
            try {
                ctx.getApplicationContext()
                        .getSharedPreferences(PASSKEY_PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .remove(KEY_REJECTED_CREDMAN_SIG)
                        .remove(KEY_REJECTED_CREDMAN_REASON)
                        .apply();
            } catch (Throwable ignored) {
            }
        }
        sCachedTrustFingerprint = null;
        sCachedTrustResult = null;
        sTrustCheckedAtMs = 0L;
        sActiveCredManPkgs = null;
        sActiveCredManPkgsAtMs = 0L;
        sThirdPartyCredManCheckedAtMs = 0L;
    }

    public static String getCredManTrustDiagnosis(Context ctx) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) return "Unavailable (Android < 14)";
        List<String> pkgs = getActiveThirdPartyCredManPackages(ctx);
        if (pkgs.isEmpty()) {
            if (isSamsungPassAutofillSelected(ctx) || isPackageInstalled(ctx, SPASS_AUTOFILL_PKG)) {
                return "Samsung Pass / System (requires Samsung signature — using built-in vault)";
            }
            return "None (using built-in vault)";
        }

        PackageManager pm = ctx.getPackageManager();
        StringBuilder labels = new StringBuilder();
        for (String pkg : pkgs) {
            String label = pkg;
            try {
                CharSequence cs = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
                if (cs != null && cs.length() > 0) label = cs.toString();
            } catch (Throwable ignored) {
            }
            if (labels.length() > 0) labels.append(", ");
            labels.append(label);
        }

        String fp = buildActiveCredManFingerprint(ctx, pkgs);
        try {
            SharedPreferences sp = ctx.getApplicationContext()
                    .getSharedPreferences(PASSKEY_PREFS_NAME, Context.MODE_PRIVATE);
            if (fp.equals(sp.getString(KEY_REJECTED_CREDMAN_SIG, ""))) {
                return labels + " (rejected browser signature — using built-in vault; tap to retry)";
            }
        } catch (Throwable ignored) {
        }

        if (!hasTrustedThirdPartyCredManProvider(ctx)) {
            return labels + " (signature not in allowlist — using built-in vault)";
        }
        return labels + " (trusted)";
    }

    public static String getActiveCredManProvidersSummary(Context ctx) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) return "Unavailable (Android < 14)";
        StringBuilder sb = new StringBuilder();
        try {
            String primary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service_primary");
            String secondary = Settings.Secure.getString(ctx.getContentResolver(), "credential_service");
            appendProviderPackages(sb, ctx, primary);
            appendProviderPackages(sb, ctx, secondary);
        } catch (Throwable ignored) {
        }
        return sb.length() > 0 ? sb.toString() : "None (built-in fallback active)";
    }

    private static void appendProviderPackages(StringBuilder sb, Context ctx, String raw) {
        if (raw == null || raw.isEmpty()) return;
        PackageManager pm = ctx.getPackageManager();
        for (String entry : raw.split(":")) {
            if (entry == null) continue;
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) continue;
            int slash = trimmed.indexOf('/');
            String pkg = slash > 0 ? trimmed.substring(0, slash) : trimmed;
            if (isSystemOrAllowlistedCredManPackage(pkg)) continue;
            String label = pkg;
            try {
                CharSequence cs = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
                if (cs != null && cs.length() > 0) label = cs.toString();
            } catch (Throwable ignored) {
            }
            if (sb.length() > 0) sb.append(", ");
            sb.append(label);
        }
    }

    public static String getActiveAutofillServiceLabel(Context ctx) {
        if (ctx == null) return "None";
        try {
            AutofillManager am = ctx.getSystemService(AutofillManager.class);
            if (am == null || !am.isEnabled()) return "Disabled";
            ComponentName cn = am.getAutofillServiceComponentName();
            if (cn == null) return "None";
            PackageManager pm = ctx.getPackageManager();
            try {
                CharSequence cs = pm.getApplicationLabel(pm.getApplicationInfo(cn.getPackageName(), 0));
                if (cs != null && cs.length() > 0) {
                    return cs + " (" + cn.getPackageName() + ")";
                }
            } catch (Throwable ignored) {
            }
            return cn.getPackageName();
        } catch (Throwable t) {
            return "Unknown";
        }
    }

    public static int isWebAuthnSupportedOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return -1;
        return PasskeyAuthenticator.isWebAuthnEnabled(ctx) ? 1 : 0;
    }

    public static int getCredManSupportOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return 0;
        return PasskeyAuthenticator.isWebAuthnEnabled(ctx) ? 1 : -1;
    }

    public static int isWebAuthnPasskeyEnabledOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return -1;
        return PasskeyAuthenticator.isWebAuthnEnabled(ctx) ? 1 : 0;
    }

    public static int getBarrierModeOverride() {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx)) return -1;
        return PasskeyAuthenticator.isWebAuthnEnabled(ctx) ? 1 : 0;
    }

    public static void normalizeMakeCredentialOptions(Object creationOptions) {
        if (creationOptions == null) return;
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (hasPrivatePassPermissions(ctx) || !PasskeyAuthenticator.isWebAuthnEnabled(ctx)) return;
        try {
            Field selField = sAuthSelectionField;
            if (selField == null || selField.getDeclaringClass() != creationOptions.getClass()) {
                selField = creationOptions.getClass().getField("authenticatorSelection");
                sAuthSelectionField = selField;
            }
            Object selection = selField.get(creationOptions);
            if (selection == null) {
                java.lang.reflect.Constructor<?> ctor = sAuthSelectionCtor;
                if (ctor == null) {
                    Class<?> selCls = Class.forName(
                            "org.chromium.blink.mojom.AuthenticatorSelectionCriteria",
                            false, SamsungPassBridge.class.getClassLoader());
                    ctor = selCls.getDeclaredConstructor();
                    sAuthSelectionCtor = ctor;
                }
                selection = ctor.newInstance();
                selField.set(creationOptions, selection);
            }
            Field rkField = sAuthSelectionRkField;
            if (rkField == null || rkField.getDeclaringClass() != selection.getClass()) {
                rkField = selection.getClass().getField("residentKey");
                sAuthSelectionRkField = rkField;
            }
            if (rkField.getInt(selection) == 0) {
                rkField.setInt(selection, 1);
            }
        } catch (Throwable t) {
            Log.w(TAG, "normalizeMakeCredentialOptions failed", t);
        }
    }

    public static boolean handleLaunchSamsungPass(Activity activity, Object launchMode) {
        if (activity == null || hasPrivatePassPermissions(activity)) return false;
        try {
            PackageManager pm = activity.getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(SPASS_PKG);
            if (launch == null) return false;
            try {
                Intent rich = new Intent(launch);
                rich.setAction("com.samsung.android.authfw.samsungpass.SHOW_ADDRESS_CARD_LIST");
                if (launchMode != null) {
                    rich.putExtra("launchMode", launchMode.toString());
                }
                rich.putExtra("pass_entry_point", "Internet_Autofill");
                rich.addCategory(Intent.CATEGORY_DEFAULT);
                rich.removeCategory(Intent.CATEGORY_INFO);
                activity.startActivity(rich);
                return true;
            } catch (SecurityException | ActivityNotFoundException e) {
                activity.startActivity(launch);
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "handleLaunchSamsungPass failed", t);
            return false;
        }
    }
}
