package app.mcpengu.extension.sbraccount;

import android.accounts.Account;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * In-process Samsung Cloud RPC bridge for Samsung Internet:
 * <ul>
 *   <li>Manages master auto-sync state and per-category sync toggles for all supported data types
 *       (Open tabs, Bookmarks, and Quick access in standalone mode; also Saved pages and History
 *       when system Samsung Cloud / Data API v3 is available).</li>
 *   <li>Dispatches {@code SyncSettingUIUtil.requestLocalSync}, {@code requestSync},
 *       {@code CloudSyncController.requestSyncWithTrigger}, {@code TabSyncPhoneView.manualRefresh},
 *       and {@code QuickAccessSyncFragment} sync requests through {@link SamsungCloudRecordSyncEngine}.</li>
 *   <li>Adds localized One UI switches for supported categories (Quick access in standalone mode)
 *       to {@code CloudSyncPreferenceFragment}.</li>
 * </ul>
 */
public final class SamsungCloudRpcBridge {
    private static final String TAG = "app.mcpengu.sbr.CloudSync";

    public static final String CID_BOOKMARKS = SamsungCloudRecordSyncEngine.CID_BOOKMARKS;
    public static final String CID_OPEN_TABS = SamsungCloudRecordSyncEngine.CID_OPEN_TABS;
    public static final String CID_SAVED_PAGES = SamsungCloudRecordSyncEngine.CID_SAVED_PAGES;
    public static final String CID_SAVED_PAGES_V1 = SamsungCloudRecordSyncEngine.CID_SAVED_PAGES_V1;
    public static final String CID_QUICK_ACCESS = SamsungCloudRecordSyncEngine.CID_QUICK_ACCESS;
    public static final String CID_QUICK_ACCESS_V1 = SamsungCloudRecordSyncEngine.CID_QUICK_ACCESS_V1;
    public static final String CID_HISTORY = SamsungCloudRecordSyncEngine.CID_HISTORY;

    public static final String KEY_AUTO_SYNC = "ss_cloud_auto_sync";
    public static final String KEY_OPEN_TABS = "sync_open_tabs_switch";
    public static final String KEY_BOOKMARKS = "sync_bookmarks_switch";
    public static final String KEY_SAVED_PAGES = "sync_saved_pages_switch";
    public static final String KEY_QUICK_ACCESS = "sync_quick_access_switch";
    public static final String KEY_HISTORY = "sync_history_switch";

    private static final List<String> ALL_CIDS = Arrays.asList(
            CID_OPEN_TABS, CID_BOOKMARKS, CID_SAVED_PAGES, CID_QUICK_ACCESS, CID_HISTORY);

    private static List<String> activeCids() {
        return ALL_CIDS;
    }

    private static final long LOCAL_SYNC_DEBOUNCE_MS = 3000L;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Set<String> PENDING_LOCAL_CIDS = new LinkedHashSet<>();
    private static final ExecutorService SYNC_EXECUTOR = Executors.newSingleThreadExecutor();
    private static volatile WeakReference<Object> sActiveFragment;
    // Number of sync runs (manual, background dispatch, SyncManager proxy) currently executing.
    // A counter, not a boolean: concurrent runs must not let one run's finish clear the
    // "Syncing..." state while another run is still going.
    private static final java.util.concurrent.atomic.AtomicInteger sActiveSyncCount =
            new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.atomic.AtomicBoolean sProxySyncInFlight =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean sManualSyncInFlight =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicInteger sPendingSyncTasks =
            new java.util.concurrent.atomic.AtomicInteger(0);
    private static final java.util.concurrent.ConcurrentHashMap<String, Method> sMethodCache =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> sLabelResIds =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Method sUpdateBoolPref;
    private static volatile Method sUpdateLongPref;
    private static volatile Method sCloudSyncCtrlSetAuto;
    private static volatile Class<?> sSwitchPrefCls;
    private static volatile java.lang.reflect.Constructor<?> sSwitchPrefCtor;
    private static volatile Method sSwitchSetChangeListener;
    private static volatile Class<?> sAndroidxPrefCls;

    private static Method cachedMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        StringBuilder sb = new StringBuilder(cls.getName()).append('#').append(name);
        for (Class<?> p : params) {
            sb.append(':').append(p.getName());
        }
        String key = sb.toString();
        Method m = sMethodCache.get(key);
        if (m == null) {
            m = cls.getMethod(name, params);
            sMethodCache.putIfAbsent(key, m);
        }
        return m;
    }

    private static final Runnable DEBOUNCED_LOCAL_SYNC = new Runnable() {
        @Override
        public void run() {
            List<String> batch;
            synchronized (PENDING_LOCAL_CIDS) {
                batch = new ArrayList<>(PENDING_LOCAL_CIDS);
                PENDING_LOCAL_CIDS.clear();
            }
            if (!batch.isEmpty()) {
                dispatchSync(batch, false);
            }
        }
    };

    private SamsungCloudRpcBridge() {
    }

    private static SharedPreferences getDefaultPrefs(Context ctx) {
        return ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private static String prefKeyForCid(String cid) {
        if (CID_BOOKMARKS.equals(cid)) return KEY_BOOKMARKS;
        if (CID_OPEN_TABS.equals(cid)) return KEY_OPEN_TABS;
        if (CID_SAVED_PAGES.equals(cid) || CID_SAVED_PAGES_V1.equals(cid)) return KEY_SAVED_PAGES;
        if (CID_QUICK_ACCESS.equals(cid) || CID_QUICK_ACCESS_V1.equals(cid)) return KEY_QUICK_ACCESS;
        if (CID_HISTORY.equals(cid)) return KEY_HISTORY;
        return null;
    }

    private static boolean isCategoryEnabled(Context ctx, String cid) {
        if (ctx == null || !SamsungCloudRecordSyncEngine.isSupportedInCurrentMode(cid)) return false;
        String key = prefKeyForCid(cid);
        if (key == null) return false;
        return getDefaultPrefs(ctx).getBoolean(key, true);
    }

    private static boolean isAutoSyncEnabled() {
        return isSyncAutomaticallyEnabled();
    }

    /**
     * Hooked from {@code CloudSyncController.isSyncAutomaticallyEnabled()} when internal account
     * mode is active. Persists master sync state in {@link #KEY_AUTO_SYNC} so sync works even if
     * Android's {@code SyncManager} rejects the authority or {@code AccountManager} account
     * creation was blocked by another installed SBrowser variant.
     */
    public static boolean isSyncAutomaticallyEnabled() {
        if (!ContentResolver.getMasterSyncAutomatically()) {
            return false;
        }
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null || !SamsungAccountBridge.hasAccount()) {
            return false;
        }
        SharedPreferences prefs = getDefaultPrefs(ctx);
        if (prefs.contains(KEY_AUTO_SYNC)) {
            return prefs.getBoolean(KEY_AUTO_SYNC, true);
        }
        try {
            Account acct = getSamsungAccount();
            if (acct != null && ContentResolver.getSyncAutomatically(acct, ctx.getPackageName())) {
                prefs.edit().putBoolean(KEY_AUTO_SYNC, true).apply();
                return true;
            }
        } catch (Throwable ignored) {
        }
        prefs.edit().putBoolean(KEY_AUTO_SYNC, true).apply();
        return true;
    }

    /**
     * Hooked from {@code CloudSyncController.isSyncable()} when internal account mode is active.
     */
    public static boolean isSyncable() {
        return SamsungAccountBridge.hasAccount();
    }

    /**
     * Hooked from {@code SyncSettingUIUtil.showSetting(Activity)} when internal account mode is
     * active. Opens the browser's own cloud-sync settings screen instead of delegating to the
     * system Samsung Cloud app, which looks the authority up in a hardcoded stock-package map
     * and throws a NullPointerException for the cloned package (AuthorityUtil.getAuthority).
     */
    public static void showSetting(Activity activity) {
        if (activity == null) return;
        try {
            android.content.Intent intent = new android.content.Intent(
                    "com.sec.android.app.sbrowser.ACTION_SHOW_SYNC_SETTING");
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to open internal sync settings", t);
        }
    }

    /**
     * Hooked from {@code NoneRPCSettingUIManager.switchOnOff(boolean)} when internal account mode
     * is active (called by {@code CloudSyncController.setSyncAutomaticallyEnabled(boolean)} and
     * all "Turn on Sync" buttons in Quick Access, "From other devices", and TabSync).
     */
    public static boolean switchOnOff(boolean enabled) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return false;
        try {
            SharedPreferences prefs = getDefaultPrefs(ctx);
            SharedPreferences.Editor ed = prefs.edit();
            ed.putBoolean(KEY_AUTO_SYNC, enabled);
            if (enabled) {
                List<String> cids = activeCids();
                boolean anyCategoryOn = false;
                for (String cid : cids) {
                    String key = prefKeyForCid(cid);
                    if (key != null && prefs.getBoolean(key, true)) {
                        anyCategoryOn = true;
                        break;
                    }
                }
                if (!anyCategoryOn) {
                    for (String cid : cids) {
                        String key = prefKeyForCid(cid);
                        if (key != null) {
                            ed.putBoolean(key, true);
                        }
                    }
                }
            }
            ed.apply();
        } catch (Throwable t) {
            Log.w(TAG, "Failed saving KEY_AUTO_SYNC", t);
        }
        try {
            Account acct = getSamsungAccount();
            if (acct != null) {
                String authority = ctx.getPackageName();
                ContentResolver.setIsSyncable(acct, authority, 1);
                ContentResolver.setSyncAutomatically(acct, authority, enabled);
            }
        } catch (Throwable ignored) {
        }
        SamsungCloudRecordSyncEngine.sendSyncStateMessage(18, Boolean.valueOf(enabled));
        SamsungCloudRecordSyncEngine.sendSyncStateMessage(23, Boolean.valueOf(enabled));
        SamsungCloudRecordSyncEngine.sendSyncStateMessage(24, Boolean.valueOf(enabled));
        SamsungCloudRecordSyncEngine.sendSyncStateMessage(2, null);
        if (enabled) {
            dispatchSync(activeCids(), false);
        }
        return enabled;
    }

    /**
     * Hooked from {@code CloudSyncController.requestSyncWithTrigger(String)} when internal
     * account mode is active.
     */
    public static void requestSyncWithTrigger(String trigger) {
        boolean force = "manual".equalsIgnoreCase(trigger);
        runSystemSaAidlProbe();
        dispatchSync(activeCids(), force);
    }

    /** One-shot diagnostic: asks the SYSTEM Samsung Account app for a real SA access token. */
    public static void runSystemSaAidlProbe() {
        final Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return;
        SYNC_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                SaAidlProbe.probe(ctx, new SaAidlProbe.Result() {
                    @Override
                    public void onResult(String summary) {
                        Log.i(TAG, summary);
                    }
                });
            }
        });
    }

    /**
     * Hooked from {@code QuickAccessSyncUtils.shouldShowSyncFromOtherDevices(Activity)} so that
     * "From other devices" and "Add shortcuts from other devices" are never hidden on non-Samsung
     * (GED) phones.
     */
    public static boolean shouldShowSyncFromOtherDevices(Activity activity) {
        if (activity == null) return true;
        try {
            ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
            Class<?> smmCls = Class.forName(
                    "com.sec.android.app.sbrowser.secret_mode.SecretModeManager", false, cl);
            Boolean isSecret = (Boolean) smmCls.getDeclaredMethod("isSecretModeEnabled", Activity.class)
                    .invoke(null, activity);
            return isSecret == null || !isSecret;
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Hooked from {@code TabSyncPhoneView.manualRefresh()} ("Refresh" in Tabs → Synced tabs).
     */
    public static void onTabSyncManualRefresh() {
        dispatchSync(Arrays.asList(CID_OPEN_TABS), true);
    }

    /**
     * Hooked from {@code TabSyncPhoneView.initializeUI(...)} when opening Tabs → Synced tabs.
     */
    public static void onTabSyncViewInitialized() {
        dispatchSync(Arrays.asList(CID_OPEN_TABS), false);
    }

    /**
     * Hooked from {@code QuickAccessSyncFragment.onViewCreated(...)} when opening
     * Start page → Add shortcut (+) → From other devices.
     */
    public static void onQuickAccessSyncViewCreated() {
        dispatchSync(Arrays.asList(CID_QUICK_ACCESS), false);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setFragmentSyncStatus(Object fragment, String enumName) {
        if (fragment == null || TextUtils.isEmpty(enumName)) return;
        try {
            Field statusField = fragment.getClass().getDeclaredField("mSyncStatus");
            statusField.setAccessible(true);
            Class<?> enumCls = statusField.getType();
            if (enumCls.isEnum()) {
                statusField.set(fragment, Enum.valueOf((Class<Enum>) enumCls, enumName));
            }
        } catch (Throwable t) {
            Log.w(TAG, "setFragmentSyncStatus(" + enumName + ") failed", t);
        }
    }

    private static boolean sendProgressHandlerMessage(Object fragment, int what) {
        if (fragment == null) return false;
        try {
            Field handlerField = fragment.getClass().getDeclaredField("mProgressHandler");
            handlerField.setAccessible(true);
            Handler h = (Handler) handlerField.get(fragment);
            if (h != null) {
                h.sendEmptyMessage(what);
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "sendProgressHandlerMessage(" + what + ") failed", t);
        }
        return false;
    }

    private static void setSyncNowProgressBar(Object fragment, boolean show) {
        if (fragment == null) return;
        try {
            Field syncNowField = fragment.getClass().getDeclaredField("mSyncNow");
            syncNowField.setAccessible(true);
            Object syncNowPref = syncNowField.get(fragment);
            if (syncNowPref != null) {
                Method showBar = syncNowPref.getClass().getMethod("showProgressBar", boolean.class);
                showBar.setAccessible(true);
                showBar.invoke(syncNowPref, show);
            }
        } catch (Throwable t) {
            Log.w(TAG, "setSyncNowProgressBar(" + show + ") failed", t);
        }
    }

    /**
     * Hooked after {@code PlatformInfo.isInGroup(1000014)} in {@code CloudSyncPreferenceFragment.setSyncNowSummary}
     * and {@code SyncUtil.getSyncSuccessTime} so internal-account mode uses {@code AccountPreferences}
     * instead of Android {@code SyncManager}'s stale {@code SemSyncStatusInfo.lastFailureTime}.
     */
    public static boolean shouldUseSepSyncStatus(boolean sepSupported) {
        if (SamsungAccountBridge.shouldUseInternalAccount()) {
            return false;
        }
        return sepSupported;
    }

    /**
     * Hooked at the start of {@code CloudSyncPreferenceFragment.onSyncStatusChanged(int)} so
     * unrelated Android {@code SyncManager} callbacks cannot reset in-process "Sync now" UI state.
     */
    public static boolean shouldIgnoreSyncManagerStatusChange(int which) {
        return which != 1 && SamsungAccountBridge.shouldUseInternalAccount();
    }

    /**
     * Hooked at the start of {@code CloudSyncPreferenceFragment.setSyncNowSummary(Boolean)} so
     * re-entering Samsung Cloud while an in-process sync is running shows the spinner/"Syncing..."
     * immediately, and otherwise ensures {@code mSyncStatus} is {@code STOP}.
     */
    public static void onBeforeSetSyncNowSummary(Object fragment) {
        if (fragment == null || !SamsungAccountBridge.shouldUseInternalAccount()) return;
        sActiveFragment = new WeakReference<>(fragment);
        boolean inFlight = sActiveSyncCount.get() > 0;
        Log.i(TAG, "setSyncNowSummary state: inFlight=" + inFlight
                + " activeSyncs=" + sActiveSyncCount.get()
                + " pending=" + sPendingSyncTasks.get()
                + " manual=" + sManualSyncInFlight.get());
        setFragmentSyncStatus(fragment, inFlight ? "ACTIVE" : "STOP");
        setSyncNowProgressBar(fragment, inFlight);
        if (!inFlight) updatePermissionSummaries(fragment);
        if (!inFlight) {
            try {
                Context ctx = (Context) cachedMethod(fragment.getClass(), "getContext").invoke(fragment);
                if (ctx != null) {
                    Class<?> acctPrefs = Class.forName(
                            "com.sec.android.app.sbrowser.common.account.AccountPreferences",
                            false, SamsungCloudRpcBridge.class.getClassLoader());
                    long t = (Long) acctPrefs.getDeclaredMethod(
                            "getLongValuePrivate", Context.class, String.class)
                            .invoke(null, ctx, "sync_success_time");
                    boolean ok = (Boolean) acctPrefs.getDeclaredMethod(
                            "getBooleanValuePrivate", Context.class, String.class, boolean.class)
                            .invoke(null, ctx, "sync_success", false);
                    Log.i(TAG, "setSyncNowSummary prefs: sync_success=" + ok + " time=" + t);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void updatePermissionSummaries(Object fragment) {
        try {
            Context ctx = (Context) cachedMethod(fragment.getClass(), "getContext").invoke(fragment);
            if (ctx == null) return;
            String message = resolveLabel(ctx, "sync_failed", "Sync failed.") + " (Permission denied)";
            Method find = cachedMethod(fragment.getClass(), "findPreference", CharSequence.class);
            for (String cid : activeCids()) {
                Object pref = find.invoke(fragment, prefKeyForCid(cid));
                if (pref == null) continue;
                String summary = SamsungCloudRecordSyncEngine.isPermissionDenied(cid) ? message : null;
                cachedMethod(pref.getClass(), "setSummaryOn", CharSequence.class).invoke(pref, summary);
            }
        } catch (ReflectiveOperationException e) {
            Log.w(TAG, "Cannot refresh sync permissions", e);
        }
    }

    private static void notifyFragmentsSyncStopped(final Object originalFragment) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                Object active = sActiveFragment != null ? sActiveFragment.get() : null;
                if (originalFragment != null) {
                    setFragmentSyncStatus(originalFragment, "STOP");
                    if (!sendProgressHandlerMessage(originalFragment, 101)) {
                        setSyncNowProgressBar(originalFragment, false);
                    }
                }
                if (active != null && active != originalFragment) {
                    setFragmentSyncStatus(active, "STOP");
                    if (!sendProgressHandlerMessage(active, 101)) {
                        setSyncNowProgressBar(active, false);
                    }
                }
            }
        });
    }

    /**
     * Hooked from {@code CloudSyncPreferenceFragment.lambda$onCreate$1(Preference)} when clicking
     * "Sync now" in Samsung Cloud settings.
     */
    public static boolean onSyncNowClicked(final Object fragment) {
        if (fragment == null || !SamsungAccountBridge.shouldUseInternalAccount()) return false;
        sActiveFragment = new WeakReference<>(fragment);
        final Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null || !SamsungAccountBridge.hasAccount()) return false;

        if (!isNetworkAvailable(ctx) || isWifiOnlyViolation(ctx)) {
            Log.i(TAG, "onSyncNowClicked deferred: network unavailable or Wi-Fi only setting active");
            setFragmentSyncStatus(fragment, "STOP");
            sendProgressHandlerMessage(fragment, 101);
            return true;
        }

        if (!sManualSyncInFlight.compareAndSet(false, true)) {
            Log.i(TAG, "onSyncNowClicked: manual sync already in flight");
            setFragmentSyncStatus(fragment, "ACTIVE");
            if (!sendProgressHandlerMessage(fragment, 100)) {
                setSyncNowProgressBar(fragment, true);
            }
            return true;
        }

        sActiveSyncCount.incrementAndGet();
        setFragmentSyncStatus(fragment, "ACTIVE");
        if (!sendProgressHandlerMessage(fragment, 100)) {
            setSyncNowProgressBar(fragment, true);
        }

        final List<String> enabledCids = new ArrayList<>();
        for (String cid : activeCids()) {
            if (isCategoryEnabled(ctx, cid)) {
                enabledCids.add(cid);
            }
        }
        final WeakReference<Object> fragRef = new WeakReference<>(fragment);
        sPendingSyncTasks.incrementAndGet();
        try {
            SYNC_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = true;
                    try {
                        runSystemSaAidlProbe();
                        if (!enabledCids.isEmpty()) {
                            ok = SamsungCloudRecordSyncEngine.syncContentIds(ctx, enabledCids, true);
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "onSyncNowClicked failed", t);
                        ok = false;
                    } finally {
                        sPendingSyncTasks.decrementAndGet();
                        sManualSyncInFlight.set(false);
                        sActiveSyncCount.decrementAndGet();
                        updateSyncStatusPrefs(ctx, ok, true);
                        notifyFragmentsSyncStopped(fragRef.get());
                    }
                }
            });
        } catch (Throwable t) {
            sPendingSyncTasks.decrementAndGet();
            Log.e(TAG, "onSyncNowClicked failed to enqueue", t);
            sManualSyncInFlight.set(false);
            sActiveSyncCount.decrementAndGet();
            updateSyncStatusPrefs(ctx, false, true);
            notifyFragmentsSyncStopped(fragRef.get());
        }
        return true;
    }

    private static boolean isNetworkAvailable(Context ctx) {
        if (ctx == null) return true;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network net = cm.getActiveNetwork();
            if (net == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            if (caps != null) {
                return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            }
            @SuppressWarnings("deprecation")
            android.net.NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        } catch (Throwable t) {
            return true;
        }
    }

    private static Account getSamsungAccount() {
        try {
            ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
            Class<?> cls = Class.forName("com.sec.android.app.sbrowser.common.sync.SyncAccountUtil", false, cl);
            Account acct = (Account) cls.getDeclaredMethod("getSamsungAccount").invoke(null);
            if (acct != null) return acct;
        } catch (Throwable ignored) {
        }
        return SamsungAccountBridge.getInternetAccountOrFallback();
    }

    private static boolean isWifiOnlyViolation(Context ctx) {
        try {
            ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
            Class<?> prefCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.device.setting_preference.SettingPreference", false, cl);
            Object pref = prefCls.getDeclaredMethod("getInstance").invoke(null);
            Boolean wifiOnly = (Boolean) prefCls.getDeclaredMethod("isWifiSyncOnlySetting").invoke(pref);
            if (wifiOnly == null || !wifiOnly) return false;

            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network net = cm.getActiveNetwork();
            if (net == null) return true;
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            return caps == null || !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } catch (Throwable t) {
            return false;
        }
    }

    // --- Hooked from SyncSettingUIUtil ---

    public static boolean getContentSync(String cid) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null || !isAutoSyncEnabled()) return false;
        return isCategoryEnabled(ctx, cid);
    }

    public static void requestLocalSync(String cid) {
        if (TextUtils.isEmpty(cid)) return;
        ArrayList<String> list = new ArrayList<>(1);
        list.add(cid);
        requestLocalSync(list);
    }

    public static void requestLocalSync(ArrayList<String> cids) {
        if (cids == null || cids.isEmpty()) return;
        synchronized (PENDING_LOCAL_CIDS) {
            PENDING_LOCAL_CIDS.addAll(cids);
        }
        MAIN_HANDLER.removeCallbacks(DEBOUNCED_LOCAL_SYNC);
        MAIN_HANDLER.postDelayed(DEBOUNCED_LOCAL_SYNC, LOCAL_SYNC_DEBOUNCE_MS);
    }

    public static void requestLocalSync(Uri uri, ArrayList<String> cids) {
        requestLocalSync(cids);
    }

    public static void requestSync(ArrayList<String> cids) {
        if (cids == null || cids.isEmpty()) return;
        dispatchSync(cids, true);
    }

    // --- Hooked from SamsungAccountBridge on sign-in / sign-out ---

    public static void onAccountSignedIn(final Context ctx) {
        if (ctx == null || !SamsungAccountBridge.isMainProcess(ctx)) return;
        final Context appCtx = ctx.getApplicationContext();
        try {
            SharedPreferences prefs = getDefaultPrefs(appCtx);
            SharedPreferences.Editor ed = prefs.edit();
            boolean dirty = false;
            if (!prefs.contains(KEY_AUTO_SYNC)) {
                ed.putBoolean(KEY_AUTO_SYNC, true);
                dirty = true;
            }
            for (String cid : activeCids()) {
                String key = prefKeyForCid(cid);
                if (key != null && !prefs.contains(key)) {
                    ed.putBoolean(key, true);
                    dirty = true;
                }
            }
            if (dirty) ed.apply();
        } catch (Throwable ignored) {
        }
        try {
            Account acct = getSamsungAccount();
            if (acct != null) {
                String authority = appCtx.getPackageName();
                ContentResolver.setIsSyncable(acct, authority, 1);
                ContentResolver.setSyncAutomatically(acct, authority, true);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed enabling auto-sync on sign-in", t);
        }
        SYNC_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    runSystemSaAidlProbe();
                    String loginId = SamsungAccountBridge.getSamsungAccountId();
                    SamsungCloudRecordSyncEngine.ensureLocalSignInDbInitialized(appCtx, loginId);
                } catch (Throwable t) {
                    Log.w(TAG, "ensureLocalSignInDbInitialized failed", t);
                }
                try {
                    ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
                    Class<?> handlerCls = Class.forName(
                            "com.sec.android.app.sbrowser.sites.history.controller.HistorySyncHandler",
                            false, cl);
                    Object handler = handlerCls.getDeclaredMethod("getInstance").invoke(null);
                    if (handler != null) {
                        handlerCls.getDeclaredMethod("updateHistoryOnSignIn").invoke(handler);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "updateHistoryOnSignIn failed", t);
                }
            }
        });
        dispatchSync(activeCids(), false);
    }

    public static void onAccountSignedOut(Context ctx) {
        if (!SamsungAccountBridge.isMainProcess(ctx)) return;
        SamsungCloudDataClient.clearCachedIdentity(ctx);
    }

    // --- Hooked from SBrowserSyncAdapterProxy.onPerformSync ---

    public static boolean onPerformSyncFromProxy(Object proxyInstance, Object account, Bundle extras) {
        if (!SamsungAccountBridge.shouldUseInternalAccount()) return false;
        if (sPendingSyncTasks.get() > 0
                || sActiveSyncCount.get() > 0
                || !sProxySyncInFlight.compareAndSet(false, true)) {
            Log.i(TAG, "Proxy record sync skipped: in-process sync already active");
            return true;
        }
        sActiveSyncCount.incrementAndGet();
        try {
            Context ctx = null;
            if (proxyInstance != null) {
                try {
                    Method m = cachedMethod(proxyInstance.getClass(), "getContext");
                    ctx = (Context) m.invoke(proxyInstance);
                } catch (Throwable ignored) {
                }
            }
            if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
            if (ctx == null || !SamsungAccountBridge.hasAccount()) return true;
            if (!isNetworkAvailable(ctx) || isWifiOnlyViolation(ctx)) {
                Log.i(TAG, "Proxy record sync deferred: network unavailable or Wi-Fi only setting active");
                return true;
            }

            List<String> recordCids = new ArrayList<>();
            for (String cid : activeCids()) {
                if (isCategoryEnabled(ctx, cid)) {
                    recordCids.add(cid);
                }
            }
            if (recordCids.isEmpty()) return true;

            boolean force = extras != null && extras.getBoolean("force", false);
            boolean ok = true;
            try {
                ok = SamsungCloudRecordSyncEngine.syncContentIds(ctx, recordCids, force);
            } catch (Throwable t) {
                Log.e(TAG, "Proxy record sync failed", t);
                ok = false;
            }
            updateSyncStatusPrefs(ctx, ok, false);
            return true;
        } finally {
            // Decrement BEFORE notifying: the notification posts a summary refresh whose hook
            // reads the count, and the old ordering (notify, then clear) let the UI latch onto
            // "Syncing..." when the main thread ran the refresh before the flag was cleared.
            sActiveSyncCount.decrementAndGet();
            sProxySyncInFlight.set(false);
            notifyFragmentsSyncStopped(null);
        }
    }

    private static void dispatchSync(List<String> requestedCids, final boolean isManual) {
        final Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null || !SamsungAccountBridge.hasAccount()) return;
        if (!isManual && !isAutoSyncEnabled()) return;
        if (!isNetworkAvailable(ctx)) {
            Log.i(TAG, "Sync deferred: network unavailable");
            return;
        }
        if (isWifiOnlyViolation(ctx)) {
            Log.i(TAG, "Sync deferred: Wi-Fi only setting active");
            return;
        }

        final List<String> recordCids = new ArrayList<>();
        for (String cid : requestedCids) {
            if (!SamsungCloudRecordSyncEngine.isSupportedInCurrentMode(cid)) continue;
            if (!isManual && !isCategoryEnabled(ctx, cid)) continue;
            if (SamsungCloudRecordSyncEngine.isRecordContentId(cid)) {
                recordCids.add(cid);
            }
        }

        if (!recordCids.isEmpty()) {
            sPendingSyncTasks.incrementAndGet();
            try {
                SYNC_EXECUTOR.execute(new Runnable() {
                    @Override
                    public void run() {
                        sActiveSyncCount.incrementAndGet();
                        boolean ok = true;
                        try {
                            ok = SamsungCloudRecordSyncEngine.syncContentIds(ctx, recordCids, isManual);
                        } catch (Throwable t) {
                            Log.e(TAG, "dispatchSync failed", t);
                            ok = false;
                        } finally {
                            sPendingSyncTasks.decrementAndGet();
                            sActiveSyncCount.decrementAndGet();
                            updateSyncStatusPrefs(ctx, ok, isManual);
                            notifyFragmentsSyncStopped(null);
                        }
                    }
                });
            } catch (Throwable t) {
                sPendingSyncTasks.decrementAndGet();
                Log.e(TAG, "dispatchSync failed to enqueue", t);
            }
        }
    }

    private static void updateSyncStatusPrefs(Context ctx, boolean ok, boolean isManual) {
        try {
            Method boolMethod = sUpdateBoolPref;
            Method longMethod = sUpdateLongPref;
            if (boolMethod == null || longMethod == null) {
                ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
                Class<?> acctPrefs = Class.forName(
                        "com.sec.android.app.sbrowser.common.account.AccountPreferences", false, cl);
                boolMethod = acctPrefs.getDeclaredMethod(
                        "updateBooleanValuePrivate", Context.class, String.class, boolean.class);
                longMethod = acctPrefs.getDeclaredMethod(
                        "updateLongValuePrivate", Context.class, String.class, long.class);
                sUpdateBoolPref = boolMethod;
                sUpdateLongPref = longMethod;
            }
            // A one-category refresh must not hide another enabled category's denial.
            boolean denied = false;
            for (String cid : activeCids()) {
                if (SamsungCloudRecordSyncEngine.isPermissionDenied(cid) && isCategoryEnabled(ctx, cid)) {
                    denied = true;
                    break;
                }
            }
            if (ok && !denied) {
                long now = System.currentTimeMillis();
                boolMethod.invoke(null, ctx, "sync_success", true);
                longMethod.invoke(null, ctx, "sync_success_time", now);
                Log.i(TAG, "sync status prefs: success=true time=" + now);
            } else if (isManual || denied) {
                boolMethod.invoke(null, ctx, "sync_success", false);
                Log.i(TAG, "sync status prefs: success=false ok=" + ok + " denied=" + denied + " manual=" + isManual);
            }
        } catch (Throwable t) {
            Log.w(TAG, "sync status prefs write failed", t);
        }
    }

    // --- CloudSyncPreferenceFragment UI Hooks ---

    public static void onCloudSyncFragmentResume(Object fragment) {
        if (fragment == null) return;
        configureCloudSyncAppBar(fragment);
        try {
            View postTarget = null;
            try {
                Object viewObj = fragment.getClass().getMethod("getView").invoke(fragment);
                if (viewObj instanceof View) {
                    postTarget = (View) viewObj;
                }
            } catch (Throwable ignored) {
            }
            if (postTarget == null) {
                Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                if (actObj instanceof Activity) {
                    postTarget = ((Activity) actObj).getWindow().getDecorView();
                }
            }
            if (postTarget != null) {
                final WeakReference<Object> ref = new WeakReference<>(fragment);
                postTarget.post(new Runnable() {
                    @Override
                    public void run() {
                        Object f = ref.get();
                        if (f != null) {
                            configureCloudSyncAppBar(f);
                        }
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void configureCloudSyncAppBar(Object fragment) {
        if (fragment == null) return;
        try {
            Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (!(actObj instanceof Activity)) return;
            Activity activity = (Activity) actObj;
            if (activity.isFinishing() || activity.isDestroyed()) return;

            View appBar = findSettingsAppBar(activity);
            if (appBar == null) return;

            try {
                appBar.getClass().getMethod("seslSetAllowStateToHide", boolean.class)
                        .invoke(appBar, false);
            } catch (Throwable t) {
                Log.w(TAG, "seslSetAllowStateToHide unavailable", t);
            }

            boolean hidden = false;
            try {
                Object isHided = appBar.getClass().getMethod("seslIsHided").invoke(appBar);
                if (Boolean.TRUE.equals(isHided)) {
                    hidden = true;
                }
            } catch (Throwable ignored) {
            }
            if (!hidden) {
                try {
                    Object collapsed = appBar.getClass().getMethod("seslGetCollapsedHeight").invoke(appBar);
                    if (collapsed instanceof Number && appBar.getHeight() > 0
                            && appBar.getBottom() < Math.round(((Number) collapsed).floatValue())) {
                        hidden = true;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (hidden) {
                try {
                    appBar.getClass().getMethod("setExpanded", boolean.class, boolean.class)
                            .invoke(appBar, false, false);
                } catch (Throwable ignored) {
                }
                restoreToolbarTitleVisibility(activity);
            }
        } catch (Throwable t) {
            Log.w(TAG, "configureCloudSyncAppBar failed", t);
        }
    }

    private static View findSettingsAppBar(Activity activity) {
        try {
            ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
            Class<?> utilCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.settings.SettingsAppBarUtil", false, cl);
            Object bar = utilCls.getDeclaredMethod("getAppBarLayout", Activity.class)
                    .invoke(null, activity);
            if (bar instanceof View) {
                return (View) bar;
            }
        } catch (Throwable ignored) {
        }
        try {
            int id = activity.getResources().getIdentifier(
                    "settings_app_bar", "id", activity.getPackageName());
            if (id != 0) {
                return activity.findViewById(id);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void restoreToolbarTitleVisibility(Activity activity) {
        ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
        try {
            Class<?> utilCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.settings.SettingsAppBarUtil", false, cl);
            Object titleObj = utilCls.getDeclaredMethod("getToolbarTitle", Activity.class)
                    .invoke(null, activity);
            if (titleObj instanceof View) {
                ((View) titleObj).setVisibility(View.VISIBLE);
            }
        } catch (Throwable ignored) {
            try {
                int id = activity.getResources().getIdentifier(
                        "toolbar_title", "id", activity.getPackageName());
                if (id != 0) {
                    View titleView = activity.findViewById(id);
                    if (titleView != null) {
                        titleView.setVisibility(View.VISIBLE);
                    }
                }
            } catch (Throwable ignored2) {
            }
        }
        try {
            Class<?> settingsActCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.SettingsActivity", false, cl);
            if (settingsActCls.isInstance(activity)) {
                Class<?> helperCls = Class.forName(
                        "com.sec.android.app.sbrowser.settings.SettingsActivityHelper", false, cl);
                helperCls.getDeclaredMethod(
                                "updateFloatingToolbarTitleVisibility",
                                settingsActCls, boolean.class, boolean.class)
                        .invoke(null, activity, true, false);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onCreateSyncItemSwitches(Object fragment) {
        configureCloudSyncAppBar(fragment);
        if (fragment == null || !SamsungAccountBridge.shouldUseInternalAccount()) return;
        sActiveFragment = new WeakReference<>(fragment);
        try {
            Class<?> fragCls = fragment.getClass();
            Object screen = fragCls.getMethod("getPreferenceScreen").invoke(fragment);
            Object openTabsPref = fragCls.getMethod("findPreference", CharSequence.class)
                    .invoke(fragment, KEY_OPEN_TABS);
            Object bookmarksPref = fragCls.getMethod("findPreference", CharSequence.class)
                    .invoke(fragment, KEY_BOOKMARKS);
            Context ctx = (Context) fragCls.getMethod("requireContext").invoke(fragment);
            if (screen == null || ctx == null || (openTabsPref == null && bookmarksPref == null)) return;

            // Skip if already added
            if (fragCls.getMethod("findPreference", CharSequence.class).invoke(fragment, KEY_QUICK_ACCESS) != null) {
                updatePermissionSummaries(fragment);
                ensureFillerAtBottom(fragment);
                return;
            }

            int insertOrder;
            if (openTabsPref != null) {
                insertOrder = (Integer) openTabsPref.getClass().getMethod("getOrder").invoke(openTabsPref);
            } else {
                insertOrder = ((Integer) bookmarksPref.getClass().getMethod("getOrder").invoke(bookmarksPref)) + 1;
            }
            shiftOrdersFrom(screen, insertOrder, 1);
            try {
                screen.getClass().getMethod("sortPreferences").invoke(screen);
            } catch (Throwable ignored) {
            }

            boolean autoEnabled = isAutoSyncEnabled();
            addSwitchPreference(fragment, screen, ctx, KEY_QUICK_ACCESS,
                    resolveLabel(ctx, "quickaccess_title", "Quick access"), insertOrder, autoEnabled);
            addSwitchPreference(fragment, screen, ctx, KEY_SAVED_PAGES,
                    resolveLabel(ctx, "settings_saved_pages_title", "Saved pages"), insertOrder + 1, autoEnabled);
            addSwitchPreference(fragment, screen, ctx, KEY_HISTORY,
                    resolveLabel(ctx, "settings_history_title", "History"), insertOrder + 2, autoEnabled);
            updatePermissionSummaries(fragment);
            ensureFillerAtBottom(fragment);
        } catch (Throwable t) {
            Log.e(TAG, "onCreateSyncItemSwitches failed", t);
        }
    }

    private static void ensureFillerAtBottom(Object fragment) {
        if (fragment == null) return;
        try {
            Object screen = cachedMethod(fragment.getClass(), "getPreferenceScreen").invoke(fragment);
            if (screen == null) return;
            boolean changed = false;
            Method getCount = cachedMethod(screen.getClass(), "getPreferenceCount");
            Method getPref = cachedMethod(screen.getClass(), "getPreference", int.class);
            int count = (Integer) getCount.invoke(screen);
            for (int i = 0; i < count; i++) {
                Object p = getPref.invoke(screen, i);
                if (p == null) continue;
                String key = null;
                try {
                    key = (String) cachedMethod(p.getClass(), "getKey").invoke(p);
                } catch (Throwable ignored) {
                }
                if ("settings_filler_category".equals(key)
                        || p.getClass().getName().endsWith("FillerPreferenceCategory")) {
                    int order = (Integer) cachedMethod(p.getClass(), "getOrder").invoke(p);
                    if (order < 9999) {
                        cachedMethod(p.getClass(), "setOrder", int.class).invoke(p, 9999);
                        changed = true;
                    }
                }
            }
            if (changed) {
                try {
                    cachedMethod(screen.getClass(), "sortPreferences").invoke(screen);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void shiftOrdersFrom(Object screen, int minOrder, int delta) throws Exception {
        Method getCount = cachedMethod(screen.getClass(), "getPreferenceCount");
        Method getPref = cachedMethod(screen.getClass(), "getPreference", int.class);
        int count = (Integer) getCount.invoke(screen);
        for (int i = 0; i < count; i++) {
            Object p = getPref.invoke(screen, i);
            int order = (Integer) cachedMethod(p.getClass(), "getOrder").invoke(p);
            if (order >= minOrder) {
                cachedMethod(p.getClass(), "setOrder", int.class).invoke(p, order + delta);
            }
        }
    }

    private static void addSwitchPreference(
            Object fragment,
            Object screen,
            Context ctx,
            String key,
            String title,
            int order,
            boolean enabled) throws Exception {
        SharedPreferences prefs = getDefaultPrefs(ctx);
        if (!prefs.contains(key)) {
            prefs.edit().putBoolean(key, true).apply();
        }
        boolean checked = prefs.getBoolean(key, true);

        ClassLoader cl = SamsungCloudRpcBridge.class.getClassLoader();
        Class<?> switchCls = sSwitchPrefCls;
        java.lang.reflect.Constructor<?> ctor = sSwitchPrefCtor;
        if (switchCls == null || ctor == null) {
            switchCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.settings.SwitchPreferenceCustom", false, cl);
            ctor = switchCls.getConstructor(Context.class);
            sSwitchPrefCls = switchCls;
            sSwitchPrefCtor = ctor;
        }
        Object sw = ctor.newInstance(ctx);
        cachedMethod(switchCls, "setKey", String.class).invoke(sw, key);
        cachedMethod(switchCls, "setTitle", CharSequence.class).invoke(sw, title);
        cachedMethod(switchCls, "setPersistent", boolean.class).invoke(sw, true);
        cachedMethod(switchCls, "setEnabled", boolean.class).invoke(sw, enabled);

        // setOnPreferenceChangeListener takes obfuscated interface (e.g. a2.l / R1.l); find by name
        Method listenerMethod = sSwitchSetChangeListener;
        if (listenerMethod == null) {
            for (Method m : switchCls.getMethods()) {
                if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    listenerMethod = m;
                    sSwitchSetChangeListener = m;
                    break;
                }
            }
        }
        if (listenerMethod != null) {
            listenerMethod.invoke(sw, fragment);
        }
        Class<?> prefCls = sAndroidxPrefCls;
        if (prefCls == null) {
            prefCls = Class.forName("androidx.preference.Preference", false, cl);
            sAndroidxPrefCls = prefCls;
        }
        cachedMethod(screen.getClass(), "addPreference", prefCls).invoke(screen, sw);
        cachedMethod(switchCls, "setOrder", int.class).invoke(sw, order);
        cachedMethod(switchCls, "setChecked", boolean.class).invoke(sw, checked);
    }

    private static String resolveLabel(Context ctx, String resName, String fallback) {
        try {
            Resources res = ctx.getResources();
            Integer cachedId = sLabelResIds.get(resName);
            int id;
            if (cachedId == null) {
                id = res.getIdentifier(resName, "string", ctx.getPackageName());
                sLabelResIds.putIfAbsent(resName, id);
            } else {
                id = cachedId;
            }
            if (id != 0) return res.getString(id);
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    public static void onSetEnableSyncItemSwitches(Object fragment, boolean enabled) {
        setSwitchState(fragment, enabled, false);
        ensureFillerAtBottom(fragment);
    }

    public static void onSetCheckedSyncItemSwitches(Object fragment, boolean checked) {
        setSwitchState(fragment, checked, true);
    }

    private static void setSwitchState(Object fragment, boolean value, boolean isChecked) {
        if (fragment == null) return;
        if (isChecked) {
            try {
                Context ctx = (Context) fragment.getClass().getMethod("requireContext").invoke(fragment);
                if (ctx != null) {
                    SharedPreferences.Editor ed = getDefaultPrefs(ctx).edit();
                    for (String cid : activeCids()) {
                        String key = prefKeyForCid(cid);
                        if (key != null) {
                            ed.putBoolean(key, value);
                        }
                    }
                    ed.apply();
                }
            } catch (Throwable ignored) {
            }
        }
        String methodName = isChecked ? "setChecked" : "setEnabled";
        String[] uiKeys = new String[]{KEY_SAVED_PAGES, KEY_QUICK_ACCESS, KEY_HISTORY};
        for (String key : uiKeys) {
            try {
                Object pref = fragment.getClass().getMethod("findPreference", CharSequence.class).invoke(fragment, key);
                if (pref != null) {
                    pref.getClass().getMethod(methodName, boolean.class).invoke(pref, value);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onRemoveSyncItemSwitches(Object fragment) {
        if (fragment == null) return;
        try {
            Object screen = fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
            if (screen == null) return;
            Class<?> prefCls = Class.forName("androidx.preference.Preference", false,
                    SamsungCloudRpcBridge.class.getClassLoader());
            Method removePref = screen.getClass().getMethod("removePreference", prefCls);
            for (String key : new String[]{KEY_SAVED_PAGES, KEY_QUICK_ACCESS, KEY_HISTORY}) {
                Object pref = fragment.getClass().getMethod("findPreference", CharSequence.class).invoke(fragment, key);
                if (pref != null) removePref.invoke(screen, pref);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isAllSyncSettingsOff(Object fragment) {
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return true;
        for (String cid : activeCids()) {
            if (isCategoryEnabled(ctx, cid)) {
                return false;
            }
        }
        return true;
    }

    public static boolean onPreferenceChange(Object fragment, Object preference, Object newValue) {
        if (fragment == null || preference == null || !(newValue instanceof Boolean)) return false;
        try {
            String key = (String) preference.getClass().getMethod("getKey").invoke(preference);
            String matchedCid = null;
            for (String cid : activeCids()) {
                if (key.equals(prefKeyForCid(cid))) {
                    matchedCid = cid;
                    break;
                }
            }
            if (matchedCid == null) {
                return false;
            }
            boolean checked = (Boolean) newValue;
            preference.getClass().getMethod("setChecked", boolean.class).invoke(preference, checked);

            Context ctx = (Context) fragment.getClass().getMethod("requireContext").invoke(fragment);
            getDefaultPrefs(ctx).edit().putBoolean(key, checked).apply();

            if (KEY_OPEN_TABS.equals(key)) {
                SamsungCloudRecordSyncEngine.sendSyncStateMessage(24, Boolean.valueOf(checked));
            } else if (KEY_QUICK_ACCESS.equals(key)) {
                SamsungCloudRecordSyncEngine.sendSyncStateMessage(23, Boolean.valueOf(checked));
            }

            if (checked) {
                requestLocalSync(matchedCid);
            } else if (isAllSyncSettingsOff(fragment)) {
                Method setAuto = sCloudSyncCtrlSetAuto;
                if (setAuto == null) {
                    Class<?> ctrl = Class.forName("com.sec.android.app.sbrowser.common.sync.CloudSyncController",
                            false, SamsungCloudRpcBridge.class.getClassLoader());
                    setAuto = ctrl.getDeclaredMethod("setSyncAutomaticallyEnabled", boolean.class);
                    sCloudSyncCtrlSetAuto = setAuto;
                }
                setAuto.invoke(null, false);
                Method updateStatus = fragment.getClass().getDeclaredMethod("updateSyncStatus");
                updateStatus.setAccessible(true);
                updateStatus.invoke(fragment);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "onPreferenceChange failed", t);
            return false;
        }
    }
}
