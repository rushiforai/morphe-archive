package app.mcpengu.extension.sbraccount;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * In-process AIDL Binder bridge for Samsung IntelliVoice / SCS AI services
 * ({@code ISummarizationService}, {@code IConfigurationService}, {@code ITranslationService},
 * and {@code INeuralTranslationService}).
 *
 * <p>When internal {@code signature|privileged} permissions are absent (non-root re-signed builds),
 * {@code ConnectionManager.connect(...)} attaches local in-process {@link Binder} implementations
 * backed by {@link SamsungScsGrpcClient} and {@link SamsungAccountBridge}. When internal permissions
 * are granted, stock SIVS binding runs untouched.
 */
public final class SamsungAiBinderBridge {
    private static final String TAG = "app.mcpengu.sbr.AiBinder";

    private static final String PKG_SIVS = "com.samsung.android.intellivoiceservice";
    private static final String PERM_SUMMARIZATION =
            "com.samsung.android.intellivoiceservice.permission.BIND_SUMMARIZATION_SERVICE";
    private static final String PERM_TRANSLATION =
            "com.samsung.android.intellivoiceservice.aitranslator.permission.BIND_TRANSLATION";

    private static final String ACTION_SUMMARIZE = "android.intellivoiceservice.SummarizationService";
    private static final String ACTION_SUMMARIZE_EXT = "android.intellivoiceservice.SummarizationServiceForExternal";
    private static final String ACTION_CONFIG = "android.intellivoiceservice.ConfigurationService";
    private static final String ACTION_LLM_TRANS = "android.intellivoiceservice.TranslationService";
    private static final String ACTION_LLM_TRANS_EXT = "android.intellivoiceservice.TranslationServiceForExternal";
    private static final String ACTION_NEURAL_TRANS = "intellivoiceservice.intent.action.BIND_TRANSLATION";
    private static final String ACTION_NEURAL_TRANS_EXT = "intellivoiceservice.intent.action.BIND_TRANSLATION_FOR_EXTERNAL";

    private static final String DESC_SUMMARIZATION =
            "com.samsung.android.sivs.ai.sdkcommon.language.ISummarizationService";
    private static final String DESC_CONFIG =
            "com.samsung.android.sivs.ai.sdkcommon.language.IConfigurationService";
    private static final String DESC_LLM_TRANS =
            "com.samsung.android.sivs.ai.sdkcommon.language.ITranslationService";
    private static final String DESC_NEURAL_TRANS =
            "com.samsung.android.sivs.ai.sdkcommon.translation.INeuralTranslationService";
    private static final String DESC_OBSERVER =
            "com.samsung.android.sivs.ai.sdkcommon.language.ILlmServiceObserver";
    private static final String DESC_OBSERVER2 =
            "com.samsung.android.sivs.ai.sdkcommon.language.ILlmServiceObserver2";
    private static final String DESC_NEURAL_CB =
            "com.samsung.android.sivs.ai.sdkcommon.translation.INeuralTranslationCallback";

    private static final String[] SUPPORTED_LANGS = {
            "en", "ko", "ja", "zh", "zhtw", "zhhk", "es", "esmx", "esus",
            "fr", "frca", "de", "it", "pt", "ptbr", "ru", "ar", "hi", "vi",
            "th", "id", "pl", "tr", "nl", "sv", "ro", "da", "fi", "no",
            "cs", "hu", "he", "bg", "bn", "fil", "gu", "hr", "mr", "sr", "ta", "te"
    };

    private static final String[] PACK_KNOWN_CODES_LONGEST_FIRST = {
            "esmx", "esus", "frca", "ptbr", "zhtw", "zhhk", "zhcn", "fil",
            "ar", "bg", "bn", "cs", "da", "de", "el", "en", "es", "fi", "fr",
            "gu", "he", "hi", "hr", "hu", "id", "it", "ja", "ko", "mr", "ms",
            "nl", "no", "pl", "pt", "ro", "ru", "sk", "sr", "sv", "ta", "te",
            "th", "tl", "tr", "uk", "ur", "vi", "zh"
    };

    private static final String[] PACK_PREFIXES = {
            "com.samsung.android.nmt.apps.t2t.languagepack.",
            "com.samsung.sr.nmt.apps.t2t.languagepack."
    };

    private static final long INSTALLED_LANGS_CACHE_TTL_MS = 30_000L;
    private static final Object PACKS_LOCK = new Object();
    private static volatile List<String> sCachedInstalledLangs;
    private static volatile long sCachedInstalledLangsTime;
    private static volatile boolean sCachedInstalledLangsOnline;
    private static volatile InstalledLangPacks sCachedLangPacks;
    private static volatile long sCachedLangPacksTime;
    private static volatile Constructor<?> sLangDirCtor;
    private static volatile Class<?> sChunkPairClass;
    private static volatile List<Field> sChunkPairFields;

    private static final ExecutorService sPool = new ThreadPoolExecutor(
            2, 8, 30L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(64),
            r -> {
                Thread t = new Thread(r, "sbx-ai-bridge");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy());
    private static final Map<Object, Boolean> sLocalConnections =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private static volatile boolean sCmResolved;
    private static Method sNotifyServiceConnection;
    private static Method sSetConnectionStatusListener;
    private static Method sIsServiceConnected;
    private static Field sFieldIsConnected;

    private SamsungAiBinderBridge() {
    }

    private static synchronized void ensureConnectionManagerResolved(Class<?> cmClass) {
        if (sCmResolved) return;
        try {
            Class<?> listenerClass = Class.forName(
                    "com.samsung.android.sdk.scs.base.connection.InternalServiceConnectionListener",
                    false,
                    cmClass.getClassLoader());
            sSetConnectionStatusListener =
                    cmClass.getDeclaredMethod("setConnectionStatusListener", listenerClass);
            sSetConnectionStatusListener.setAccessible(true);
            sNotifyServiceConnection = cmClass.getDeclaredMethod(
                    "notifyServiceConnection", int.class, ComponentName.class, IBinder.class);
            sNotifyServiceConnection.setAccessible(true);
            sIsServiceConnected = cmClass.getDeclaredMethod("isServiceConnected");
            sIsServiceConnected.setAccessible(true);
            sFieldIsConnected = cmClass.getDeclaredField("mIsConnected");
            sFieldIsConnected.setAccessible(true);
            sCmResolved = true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resolve ConnectionManager members", t);
        }
    }

    /**
     * Hook for {@code ConnectionManager.connect(Context, Intent, InternalServiceConnectionListener)}.
     * Returns {@code true} if handled locally via our in-process SCS gRPC Binder.
     */
    public static boolean tryConnectLocal(
            Object connectionManager, Context context, Intent intent, Object listener) {
        if (connectionManager == null || context == null || intent == null) {
            return false;
        }
        String action = intent.getAction();
        if (TextUtils.isEmpty(action)) {
            return false;
        }

        IBinder localBinder = resolveLocalBinder(context, action);
        if (localBinder == null) {
            return false;
        }

        ensureConnectionManagerResolved(connectionManager.getClass());
        if (sNotifyServiceConnection == null || sSetConnectionStatusListener == null) {
            return false;
        }

        try {
            sSetConnectionStatusListener.invoke(connectionManager, listener);
            boolean already = sIsServiceConnected != null
                    && Boolean.TRUE.equals(sIsServiceConnected.invoke(connectionManager));
            if (already) {
                return true;
            }
            sLocalConnections.put(connectionManager, Boolean.TRUE);
            ComponentName cn = new ComponentName(PKG_SIVS, action);
            Log.i(TAG, "Attaching local AI binder for action=" + action);
            sNotifyServiceConnection.invoke(connectionManager, 1, cn, localBinder);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "tryConnectLocal failed for action=" + action, t);
            sLocalConnections.remove(connectionManager);
            return false;
        }
    }

    /**
     * Hook for {@code ConnectionManager.disconnect()}.
     * Returns {@code true} if this ConnectionManager was bound locally (avoids {@code unbindService}
     * crash on an unbound connection).
     */
    public static boolean tryDisconnectLocal(Object connectionManager) {
        if (connectionManager == null || !sLocalConnections.containsKey(connectionManager)) {
            return false;
        }
        sLocalConnections.remove(connectionManager);
        ensureConnectionManagerResolved(connectionManager.getClass());
        try {
            boolean connected = sIsServiceConnected != null
                    && Boolean.TRUE.equals(sIsServiceConnected.invoke(connectionManager));
            if (connected) {
                if (sFieldIsConnected != null) {
                    sFieldIsConnected.setBoolean(connectionManager, false);
                }
                if (sNotifyServiceConnection != null) {
                    sNotifyServiceConnection.invoke(connectionManager, 2, null, null);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "tryDisconnectLocal cleanup error", t);
        }
        return true;
    }

    private static IBinder resolveLocalBinder(Context ctx, String action) {
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        boolean nativeCapable = isNativeDeviceAiCapable();
        if (ACTION_SUMMARIZE.equals(action) || ACTION_SUMMARIZE_EXT.equals(action)) {
            if (hasPermission(appCtx, PERM_SUMMARIZATION) && nativeCapable) return null;
            return new LocalSummarizationBinder(appCtx);
        }
        if (ACTION_CONFIG.equals(action)) {
            if (hasPermission(appCtx, PERM_SUMMARIZATION) && nativeCapable) return null;
            return new LocalConfigurationBinder(appCtx);
        }
        if (ACTION_LLM_TRANS.equals(action) || ACTION_LLM_TRANS_EXT.equals(action)) {
            if (hasPermission(appCtx, PERM_SUMMARIZATION) && nativeCapable) return null;
            return new LocalLlmTranslationBinder(appCtx);
        }
        if (ACTION_NEURAL_TRANS.equals(action) || ACTION_NEURAL_TRANS_EXT.equals(action)) {
            if (hasPermission(appCtx, PERM_TRANSLATION) && nativeCapable) return null;
            return new LocalNeuralTranslationBinder(appCtx);
        }
        return null;
    }

    private static volatile int sNativeDeviceAiCapable = -1;
    private static volatile int sAwesomeIntelligenceCapable = -1;

    private static int readFloatingFeatureInt(Class<?> ffClass, Object ff, String key) {
        try {
            Object val = ffClass.getMethod("getInt", String.class).invoke(ff, key);
            if (val instanceof Integer && (Integer) val > 0) {
                return (Integer) val;
            }
        } catch (Throwable ignored) {
        }
        try {
            Object s = ffClass.getMethod("getString", String.class).invoke(ff, key);
            if (s instanceof String && !TextUtils.isEmpty((String) s)) {
                return Integer.parseInt(((String) s).trim());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    static int readOneUiVersion() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Object v = sp.getMethod("getInt", String.class, int.class)
                    .invoke(null, "ro.build.version.oneui", 0);
            if (v instanceof Integer && (Integer) v > 0) {
                return (Integer) v;
            }
        } catch (Throwable ignored) {
        }
        try {
            int semPlatformInt = Build.VERSION.class.getField("SEM_PLATFORM_INT").getInt(null);
            if (semPlatformInt > 90000) {
                return semPlatformInt - 90000;
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    static boolean isNativeDeviceAiCapable() {
        int cached = sNativeDeviceAiCapable;
        if (cached != -1) {
            return cached == 1;
        }
        boolean capable = false;
        try {
            Class<?> ffClass = Class.forName("com.samsung.android.feature.SemFloatingFeature");
            Object ff = ffClass.getMethod("getInstance").invoke(null);
            boolean disabled = Boolean.TRUE.equals(
                    ffClass.getMethod("getBoolean", String.class)
                            .invoke(ff, "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI"));
            if (!disabled) {
                int aiVer = readFloatingFeatureInt(
                        ffClass, ff, "SEC_FLOATING_FEATURE_COMMON_CONFIG_AI_VERSION");
                capable = aiVer > 0 ? aiVer >= 20241 : readOneUiVersion() >= 60100;
            }
        } catch (Throwable ignored) {
            capable = false;
        }
        sNativeDeviceAiCapable = capable ? 1 : 0;
        return capable;
    }

    static boolean isAwesomeIntelligenceCapable() {
        int cached = sAwesomeIntelligenceCapable;
        if (cached != -1) {
            return cached == 1;
        }
        boolean capable = false;
        try {
            Class<?> ffClass = Class.forName("com.samsung.android.feature.SemFloatingFeature");
            Object ff = ffClass.getMethod("getInstance").invoke(null);
            int ver = readFloatingFeatureInt(
                    ffClass, ff, "SEC_FLOATING_FEATURE_COMMON_CONFIG_AWESOME_INTELLIGENCE");
            capable = ver >= 202501;
        } catch (Throwable ignored) {
            capable = false;
        }
        sAwesomeIntelligenceCapable = capable ? 1 : 0;
        return capable;
    }

    /**
     * Matches Samsung's official Galaxy AI / Awesome Intelligence compatibility list (ANS10001639):
     * S21+ (incl. FE), Z Fold3+ / Z Flip3+ / Z TriFold, Tab S8+ (incl. FE/Lite),
     * A16/A17/A26/A27/A36/A37/A56/A57 5G, and Tab A11+.
     */
    static boolean isAns10001639GalaxyAiModel(String model) {
        if (TextUtils.isEmpty(model)) {
            return false;
        }
        String m = model.trim().toUpperCase(Locale.US);
        if (!m.startsWith("SM-") || m.length() < 6) {
            return false;
        }
        // S21 series (S21 FE, S21, S21+, S21 Ultra)
        if (m.startsWith("SM-G990") || m.startsWith("SM-G991")
                || m.startsWith("SM-G996") || m.startsWith("SM-G998")) {
            return true;
        }
        // S22+ and S23 FE+ (SM-S9xx, SM-S71x..SM-S79x)
        if (m.startsWith("SM-S9") && Character.isDigit(m.charAt(5))) {
            return true;
        }
        if (m.startsWith("SM-S7") && m.charAt(5) >= '1' && m.charAt(5) <= '9') {
            return true;
        }
        // Z Fold3+ / Z TriFold (SM-F92x..SM-F99x) and Z Flip3+ / Flip FE (SM-F71x..SM-F79x)
        if (m.startsWith("SM-F9") && m.charAt(5) >= '2' && m.charAt(5) <= '9') {
            return true;
        }
        if (m.startsWith("SM-F7") && m.charAt(5) >= '1' && m.charAt(5) <= '9') {
            return true;
        }
        // Tab S8+ (SM-X7xx/X8xx/X9xx), Tab S9/S10 FE/FE+ (SM-X51x..X59x/X61x..X69x),
        // Tab S10 Lite (SM-X40x..X49x), Tab A11+ (SM-X23x)
        if (m.startsWith("SM-X")) {
            char c4 = m.charAt(4);
            char c5 = m.charAt(5);
            if ((c4 == '7' || c4 == '8' || c4 == '9' || c4 == '4') && Character.isDigit(c5)) {
                return true;
            }
            if ((c4 == '5' || c4 == '6') && c5 >= '1' && c5 <= '9') {
                return true;
            }
            if (c4 == '2' && c5 == '3') {
                return true;
            }
        }
        // Listed Galaxy A 5G models (A16/A17/A26/A27/A36/A37/A56/A57 5G)
        return m.startsWith("SM-A166") || m.startsWith("SM-A176")
                || m.startsWith("SM-A266") || m.startsWith("SM-A276")
                || m.startsWith("SM-A366") || m.startsWith("SM-A376")
                || m.startsWith("SM-A566") || m.startsWith("SM-A576");
    }

    static boolean isNativeLangPackSettingsCapable() {
        return isNativeLangPackSettingsCapable(Build.VERSION.SDK_INT, Build.MODEL);
    }

    static boolean isNativeLangPackSettingsCapable(int sdkInt, String model) {
        if (isNativeDeviceAiCapable() || isAwesomeIntelligenceCapable()) {
            return true;
        }
        return sdkInt >= 35 && isAns10001639GalaxyAiModel(model);
    }

    static boolean shouldUseLocalAiBridge(Context ctx) {
        if (ctx == null) return true;
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        return !(hasPermission(appCtx, PERM_TRANSLATION) && isNativeDeviceAiCapable());
    }

    static List<String> getSupportedLangCodes() {
        return Arrays.asList(SUPPORTED_LANGS);
    }

    private static boolean hasPermission(Context ctx, String perm) {
        try {
            return ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Local Binders (do NOT call attachInterface -> SBrowser's AIDL proxy
    // dispatches exact wire transaction codes to onTransact)
    // -------------------------------------------------------------------------

    private static final class LocalSummarizationBinder extends Binder {
        private final Context ctx;

        LocalSummarizationBinder(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (Binder.getCallingUid() != Process.myUid()) return false;
            if (code == INTERFACE_TRANSACTION) {
                reply.writeString(DESC_SUMMARIZATION);
                return true;
            }
            if (code == 4 || code == 6 || code == 7) {
                data.enforceInterface(DESC_SUMMARIZATION);
                final Map<String, String> headers = readStringMap(data);
                final String input = data.readString();
                if (code == 4) {
                    data.readString(); // unused prefix
                    data.readString(); // unused suffix
                }
                final String level = data.readString();
                final String subTask = (code == 6) ? "ARTICLE" : data.readString();
                final IBinder observer = data.readStrongBinder();
                final Map<String, String> extraPrompt =
                        (code == 6) ? Collections.<String, String>emptyMap() : readStringMap(data);
                reply.writeNoException();

                sPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!OfflineAiEngine.isNetworkAvailable(ctx)) {
                                deliverObserver2Error(observer, 2000, "No internet connection");
                                return;
                            }
                            if (!SamsungAiExternalBridge.hasSignedInAccount()) {
                                deliverObserver2Error(observer, 2201, "Sign in to your Samsung account");
                                return;
                            }
                            List<SamsungScsGrpcClient.ScsResultItem> items =
                                    SamsungScsGrpcClient.summarize(
                                            ctx, headers, input, level, subTask, extraPrompt);
                            ArrayList<Bundle> bundles = new ArrayList<>();
                            for (SamsungScsGrpcClient.ScsResultItem item : items) {
                                Bundle b = new Bundle();
                                b.putString("content", item.content);
                                b.putString("safety", item.safety);
                                b.putString("model_alias", item.modelAlias);
                                bundles.add(b);
                            }
                            deliverObserver2Next(observer, bundles);
                            deliverObserver2Complete(observer);
                        } catch (Throwable t) {
                            Log.e(TAG, "Local summarize failed", t);
                            int errCode = (t instanceof SamsungScsGrpcClient.GrpcException)
                                    ? ((SamsungScsGrpcClient.GrpcException) t).errorCode
                                    : 2000;
                            deliverObserver2Error(observer, errCode, t.getMessage());
                        }
                    }
                });
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }

    private static final class LocalConfigurationBinder extends Binder {
        private final Context ctx;

        LocalConfigurationBinder(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (Binder.getCallingUid() != Process.myUid()) return false;
            if (code == INTERFACE_TRANSACTION) {
                reply.writeString(DESC_CONFIG);
                return true;
            }
            if (code == 1 || code == 2 || code == 3) {
                data.enforceInterface(DESC_CONFIG);
                final Map<String, String> headers = readStringMap(data);
                final IBinder observer = data.readStrongBinder();
                final int txCode = code;
                reply.writeNoException();

                sPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            String json;
                            if (txCode == 1) {
                                json = injectInstalledLangPacksIntoSupportJson(
                                        ctx, SamsungScsGrpcClient.getTranslateSupportLanguage(ctx, headers));
                            } else if (txCode == 2) {
                                json = SamsungScsGrpcClient.getConfig(ctx, headers);
                            } else {
                                json = SamsungScsGrpcClient.getLlmSupportLanguage(ctx, headers);
                            }
                            Log.i(TAG, "LocalConfigurationBinder code=" + txCode
                                    + " len=" + (json != null ? json.length() : 0));
                            deliverObserverNext(observer, json);
                            deliverObserverComplete(observer);
                        } catch (Throwable t) {
                            Log.e(TAG, "Local configuration failed code=" + txCode, t);
                            deliverObserverError(observer, 2000, t.getMessage());
                        }
                    }
                });
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }

    private static final class LocalLlmTranslationBinder extends Binder {
        private final Context ctx;

        LocalLlmTranslationBinder(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (Binder.getCallingUid() != Process.myUid()) return false;
            if (code == INTERFACE_TRANSACTION) {
                reply.writeString(DESC_LLM_TRANS);
                return true;
            }
            if (code == 2) {
                data.enforceInterface(DESC_LLM_TRANS);
                final Map<String, String> headers = readStringMap(data);
                final String text = data.readString();
                final String from = data.readString();
                final String to = data.readString();
                final IBinder observer = data.readStrongBinder();
                reply.writeNoException();

                sPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!SamsungAiExternalBridge.canUseCloudAi(ctx)) {
                                String offlineOut = OfflineAiEngine.translateOffline(ctx, text, from, to);
                                if (offlineOut != null) {
                                    deliverObserverNext(observer, offlineOut);
                                    deliverObserverComplete(observer);
                                } else {
                                    deliverObserverError(observer, 2000, "Offline translation unavailable");
                                }
                                return;
                            }
                            String out = SamsungScsGrpcClient.translateSingle(
                                    ctx, headers, text, from, to);
                            deliverObserverNext(observer, out);
                            deliverObserverComplete(observer);
                        } catch (Throwable t) {
                            String offlineOut = OfflineAiEngine.translateOffline(ctx, text, from, to);
                            if (offlineOut != null) {
                                deliverObserverNext(observer, offlineOut);
                                deliverObserverComplete(observer);
                                return;
                            }
                            Log.e(TAG, "Local LLM translate failed", t);
                            deliverObserverError(observer, 2000, t.getMessage());
                        }
                    }
                });
                return true;
            }
            if (code == 3) {
                data.enforceInterface(DESC_LLM_TRANS);
                final Map<String, String> headers = readStringMap(data);
                final List<String> texts = data.createStringArrayList();
                final String from = data.readString();
                final String to = data.readString();
                final IBinder observer2 = data.readStrongBinder();
                final Map<String, String> extraPrompt = readStringMap(data);
                reply.writeNoException();

                sPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!SamsungAiExternalBridge.canUseCloudAi(ctx)) {
                                ArrayList<Bundle> offlineBundles =
                                        translateListOffline(ctx, texts, from, to);
                                if (offlineBundles != null) {
                                    deliverObserver2Next(observer2, offlineBundles);
                                    deliverObserver2Complete(observer2);
                                } else {
                                    deliverObserver2Error(observer2, 2000, "Offline translation unavailable");
                                }
                                return;
                            }
                            List<SamsungScsGrpcClient.ScsResultItem> items =
                                    SamsungScsGrpcClient.translateList(
                                            ctx, headers, texts, from, to, extraPrompt);
                            ArrayList<Bundle> bundles = new ArrayList<>();
                            for (SamsungScsGrpcClient.ScsResultItem item : items) {
                                Bundle b = new Bundle();
                                b.putString("content", item.content);
                                b.putString("safety", item.safety);
                                b.putString("model_alias", item.modelAlias);
                                bundles.add(b);
                            }
                            deliverObserver2Next(observer2, bundles);
                            deliverObserver2Complete(observer2);
                        } catch (Throwable t) {
                            ArrayList<Bundle> offlineBundles =
                                    translateListOffline(ctx, texts, from, to);
                            if (offlineBundles != null) {
                                deliverObserver2Next(observer2, offlineBundles);
                                deliverObserver2Complete(observer2);
                                return;
                            }
                            Log.e(TAG, "Local LLM list translate failed", t);
                            deliverObserver2Error(observer2, 2000, t.getMessage());
                        }
                    }
                });
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    }

    private static final class LocalNeuralTranslationBinder extends Binder {
        private final Context ctx;

        LocalNeuralTranslationBinder(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (Binder.getCallingUid() != Process.myUid()) return false;
            if (code == INTERFACE_TRANSACTION) {
                reply.writeString(DESC_NEURAL_TRANS);
                return true;
            }
            switch (code) {
                case 1: { // refresh()
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    invalidateInstalledLangsCache();
                    reply.writeNoException();
                    return true;
                }
                case 2: { // translate(Bundle, INeuralTranslationCallback)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    final Bundle req = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data) : new Bundle();
                    final IBinder cb = data.readStrongBinder();
                    reply.writeNoException();

                    sPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            handleNeuralTranslate(ctx, req, cb);
                        }
                    });
                    return true;
                }
                case 3: { // clear()
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    reply.writeNoException();
                    return true;
                }
                case 4: { // dispose()
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    reply.writeNoException();
                    return true;
                }
                case 5: { // getSourceLanguageList()
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    List<String> installed = getInstalledLanguages(ctx, false);
                    reply.writeNoException();
                    reply.writeStringList(installed);
                    return true;
                }
                case 6: { // getTargetLanguageList(String)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    String src = data.readString();
                    List<String> installed = getInstalledLanguages(ctx, false);
                    List<String> targets = new ArrayList<>();
                    boolean online = SamsungAiExternalBridge.canUseCloudAi(ctx);
                    InstalledLangPacks packs = online ? null : detectInstalledLangPacks(ctx, false);
                    if (!TextUtils.isEmpty(src) && containsIgnoreCase(installed, src)) {
                        for (String lang : installed) {
                            if (lang.equalsIgnoreCase(src)) {
                                continue;
                            }
                            if (online || isOfflineDirectionAvailable(ctx, packs.directPairToPkg, src, lang)) {
                                targets.add(lang);
                            }
                        }
                    }
                    reply.writeNoException();
                    reply.writeStringList(targets);
                    return true;
                }
                case 7: { // isAvailableDirection(LanguageDirection)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    boolean avail = false;
                    if (data.readInt() != 0) {
                        String src = data.readString();
                        String dst = data.readString();
                        if (!TextUtils.isEmpty(src) && !TextUtils.isEmpty(dst)
                                && !src.equalsIgnoreCase(dst)) {
                            if (SamsungAiExternalBridge.canUseCloudAi(ctx)) {
                                List<String> installed = getInstalledLanguages(ctx, false);
                                avail = containsIgnoreCase(installed, src)
                                        && containsIgnoreCase(installed, dst);
                            } else {
                                InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
                                avail = isOfflineDirectionAvailable(ctx, packs.directPairToPkg, src, dst);
                            }
                        }
                    }
                    reply.writeNoException();
                    reply.writeInt(avail ? 1 : 0);
                    return true;
                }
                case 8: { // identifyLanguage(Bundle)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    Bundle b = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data) : new Bundle();
                    String lang = calibrateToOndeviceLangCode(
                            ctx, detectLanguage(b.getString("text"), b.getString("fallbackLanguage")));
                    reply.writeNoException();
                    reply.writeString(lang);
                    return true;
                }
                case 9: { // getLanguageDirectionStateMap()
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    Map<?, Integer> map = buildLanguageDirectionMap(ctx);
                    reply.writeNoException();
                    reply.writeMap(map);
                    return true;
                }
                case 10: { // getResourcePackPackageName(String, String)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    String src = data.readString();
                    String dst = data.readString();
                    String pkg = findInstalledLangPackPackage(ctx, src, dst);
                    reply.writeNoException();
                    reply.writeString(pkg != null ? pkg : PKG_SIVS);
                    return true;
                }
                case 11: { // identifyLanguageWithList(Bundle)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    Bundle b = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data) : new Bundle();
                    ArrayList<String> texts = b.getStringArrayList("textList");
                    String fallback = b.getString("fallbackLanguage");
                    ArrayList<String> out = new ArrayList<>();
                    if (texts != null) {
                        for (String t : texts) {
                            out.add(calibrateToOndeviceLangCode(ctx, detectLanguage(t, fallback)));
                        }
                    }
                    reply.writeNoException();
                    reply.writeStringList(out);
                    return true;
                }
                case 12: { // identifyLanguageAndGetCandidate(Bundle)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    Bundle b = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data) : new Bundle();
                    String lang = calibrateToOndeviceLangCode(
                            ctx, detectLanguage(b.getString("text"), b.getString("fallbackLanguage")));
                    reply.writeNoException();
                    writeDetectionCandidatesParcel(reply, lang);
                    return true;
                }
                case 13: { // identifyLanguagePackCode(Bundle)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    Bundle b = data.readInt() != 0
                            ? Bundle.CREATOR.createFromParcel(data) : new Bundle();
                    String raw = detectLanguage(b.getString("text"), b.getString("fallbackLanguage"));
                    String calibrated = calibrateToOndeviceLangCode(ctx, raw);
                    Log.i(TAG, "identifyLanguagePackCode -> " + calibrated);
                    reply.writeNoException();
                    reply.writeString(calibrated);
                    return true;
                }
                case 14: { // chunkText(String, String, int)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    String text = data.readString();
                    data.readString(); // lang
                    int maxLen = data.readInt();
                    List<Parcelable> chunks = buildChunks(ctx.getClassLoader(), text, maxLen);
                    reply.writeNoException();
                    reply.writeTypedList(chunks);
                    return true;
                }
                case 15: { // clearWithSourceId(String)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    data.readString();
                    reply.writeNoException();
                    return true;
                }
                case 16: { // isTaggedTranslationSupported(String, String)
                    data.enforceInterface(DESC_NEURAL_TRANS);
                    data.readString();
                    data.readString();
                    reply.writeNoException();
                    reply.writeInt(0);
                    return true;
                }
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }
    }

    private static void handleNeuralTranslate(Context ctx, Bundle req, IBinder cb) {
        String srcLang = req.getString("sourceLanguage");
        String dstLang = req.getString("targetLanguage");
        String srcText = req.getString("sourceText", "");
        String id = req.getString("id", "");

        if (TextUtils.isEmpty(srcLang) || "und".equalsIgnoreCase(srcLang) || ":auto".equalsIgnoreCase(srcLang)) {
            srcLang = calibrateToOndeviceLangCode(
                    ctx, detectLanguage(srcText, req.getString("fallbackLanguage")));
        }
        if (TextUtils.isEmpty(dstLang)) {
            Log.w(TAG, "Neural translate missing targetLanguage");
            deliverNeuralFailure(cb, -1);
            return;
        }
        Log.i(TAG, "Neural translate " + srcLang + " -> " + dstLang + " len=" + srcText.length());

        try {
            String translated;
            if (!SamsungAiExternalBridge.canUseCloudAi(ctx)) {
                translated = OfflineAiEngine.translateOffline(ctx, srcText, srcLang, dstLang);
                if (translated == null) {
                    Log.w(TAG, "Offline neural translate unavailable (no cache or on-device model)");
                    deliverNeuralFailure(cb, -1);
                    return;
                }
            } else {
                Map<String, String> callerHeaders = new HashMap<>();
                String[] headerKeys = {
                        "api-key", "package-signing-key", "ssp-app-id", "ssp-access-token",
                        "ssp-user-id", "ssp-server-url", "ssp-account-type"
                };
                for (String k : headerKeys) {
                    String v = req.getString(k);
                    if (!TextUtils.isEmpty(v)) {
                        callerHeaders.put(k, v);
                    }
                }
                try {
                    translated = SamsungScsGrpcClient.translateSingle(
                            ctx, callerHeaders, srcText, srcLang, dstLang);
                } catch (Throwable netErr) {
                    translated = OfflineAiEngine.translateOffline(ctx, srcText, srcLang, dstLang);
                    if (translated == null) {
                        throw netErr;
                    }
                }
            }

            Bundle out = new Bundle();
            out.putString("sourceLanguage", srcLang);
            out.putString("targetLanguage", dstLang);
            out.putString("sourceText", srcText);
            out.putString("targetText", translated);
            out.putString("id", id);
            out.putBoolean("verbose", req.getBoolean("verbose", false));
            out.putBoolean("appendMeta", req.getBoolean("appendMeta", false));
            out.putBoolean("formality", req.getBoolean("formality", false));
            out.putBoolean("forcePivot", req.getBoolean("forcePivot", false));
            out.putString("interimResult", "");
            deliverNeuralSuccess(cb, out);
        } catch (Throwable t) {
            Log.e(TAG, "Local neural translate failed", t);
            deliverNeuralFailure(cb, -1);
        }
    }

    // -------------------------------------------------------------------------
    // Parcelable / Observer Helpers
    // -------------------------------------------------------------------------

    private static ArrayList<Bundle> translateListOffline(
            Context ctx, List<String> texts, String from, String to) {
        if (texts == null) {
            return null;
        }
        ArrayList<Bundle> bundles = new ArrayList<>(texts.size());
        for (String item : texts) {
            if (TextUtils.isEmpty(item) || TextUtils.isEmpty(item.trim())) {
                Bundle b = new Bundle();
                b.putString("content", item != null ? item : "");
                b.putString("safety", "");
                b.putString("model_alias", "offline");
                bundles.add(b);
                continue;
            }
            String out = OfflineAiEngine.translateOffline(ctx, item, from, to);
            if (out == null) {
                return null;
            }
            Bundle b = new Bundle();
            b.putString("content", out);
            b.putString("safety", "");
            b.putString("model_alias", "offline");
            bundles.add(b);
        }
        return bundles;
    }

    private static Map<String, String> readStringMap(Parcel data) {
        int size = data.readInt();
        if (size <= 0 || size > 1024) return Collections.emptyMap();
        Map<String, String> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            String k = data.readString();
            String v = data.readString();
            if (k != null) {
                map.put(k, v);
            }
        }
        return map;
    }

    private static void deliverObserverNext(IBinder observer, String text) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER);
            p.writeString(text);
            observer.transact(1, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserverNext failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverObserverError(IBinder observer, int code, String msg) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER);
            Bundle b = new Bundle();
            b.putInt("error_code", code);
            b.putString("error_message", msg != null ? msg : "error");
            p.writeInt(1);
            b.writeToParcel(p, 0);
            observer.transact(2, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserverError failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverObserverComplete(IBinder observer) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER);
            observer.transact(3, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserverComplete failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverObserver2Next(IBinder observer, List<Bundle> bundles) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER2);
            p.writeTypedList(bundles);
            observer.transact(1, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserver2Next failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverObserver2Error(IBinder observer, int code, String msg) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER2);
            Bundle b = new Bundle();
            b.putInt("error_code", code);
            b.putString("error_message", msg != null ? msg : "error");
            p.writeInt(1);
            b.writeToParcel(p, 0);
            observer.transact(2, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserver2Error failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverObserver2Complete(IBinder observer) {
        if (observer == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_OBSERVER2);
            observer.transact(3, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverObserver2Complete failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverNeuralSuccess(IBinder cb, Bundle result) {
        if (cb == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_NEURAL_CB);
            p.writeInt(1);
            result.writeToParcel(p, 0);
            cb.transact(1, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverNeuralSuccess failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static void deliverNeuralFailure(IBinder cb, int errorCode) {
        if (cb == null) return;
        Parcel p = Parcel.obtain();
        Parcel r = Parcel.obtain();
        try {
            p.writeInterfaceToken(DESC_NEURAL_CB);
            p.writeInt(errorCode);
            cb.transact(2, p, r, 0);
            r.readException();
        } catch (Throwable t) {
            Log.w(TAG, "deliverNeuralFailure failed", t);
        } finally {
            r.recycle();
            p.recycle();
        }
    }

    private static Map<Object, Integer> buildLanguageDirectionMap(Context ctx) {
        Map<Object, Integer> map = new HashMap<>();
        try {
            boolean online = SamsungAiExternalBridge.canUseCloudAi(ctx);
            List<String> installed = getInstalledLanguages(ctx, false);
            InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
            LinkedHashSet<String> allLangs = new LinkedHashSet<>(Arrays.asList(SUPPORTED_LANGS));
            allLangs.addAll(installed);
            Constructor<?> ctor = sLangDirCtor;
            if (ctor == null) {
                Class<?> ldClass = Class.forName(
                        "com.samsung.android.sivs.ai.sdkcommon.translation.LanguageDirection",
                        false, ctx.getClassLoader());
                ctor = ldClass.getConstructor(String.class, String.class);
                sLangDirCtor = ctor;
            }
            Set<String> installedLower = null;
            Map<String, List<String>> offlineAdj = null;
            if (online) {
                installedLower = new HashSet<>(installed.size() * 2);
                for (String s : installed) {
                    if (s != null) installedLower.add(s.toLowerCase(Locale.US));
                }
            } else {
                offlineAdj = buildOfflineAdjacency(packs.directPairToPkg);
            }
            for (String src : allLangs) {
                boolean srcInstalled = online && installedLower.contains(src.toLowerCase(Locale.US));
                Set<String> reachable = null;
                if (!online && offlineAdj != null && !offlineAdj.isEmpty()) {
                    String sNorm = resolvePackAlias(packs.directPairToPkg, normalizePackCode(src));
                    reachable = computeReachable3Hops(offlineAdj, sNorm);
                }
                for (String dst : allLangs) {
                    if (!src.equals(dst)) {
                        boolean available;
                        if (online) {
                            available = srcInstalled && installedLower.contains(dst.toLowerCase(Locale.US));
                        } else if (reachable == null) {
                            available = false;
                        } else {
                            String dNorm = resolvePackAlias(packs.directPairToPkg, normalizePackCode(dst));
                            available = !dNorm.isEmpty() && reachable.contains(dNorm);
                        }
                        map.put(ctor.newInstance(src, dst), available ? 0 : 2); // AVAILABLE vs DOWNLOADABLE
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "buildLanguageDirectionMap failed", t);
        }
        return map;
    }

    private static Set<String> computeReachable3Hops(Map<String, List<String>> adj, String src) {
        if (src == null || src.isEmpty() || !adj.containsKey(src)) return Collections.emptySet();
        Set<String> visited = new HashSet<>();
        Queue<String> q = new ArrayDeque<>();
        Queue<Integer> depth = new ArrayDeque<>();
        visited.add(src);
        q.add(src);
        depth.add(0);
        while (!q.isEmpty()) {
            String cur = q.poll();
            int d = depth.poll();
            if (d >= 3) continue;
            List<String> neighbors = adj.get(cur);
            if (neighbors == null) continue;
            for (String next : neighbors) {
                if (visited.add(next) && d + 1 < 3) {
                    q.add(next);
                    depth.add(d + 1);
                }
            }
        }
        return visited;
    }

    private static void writeDetectionCandidatesParcel(Parcel reply, String lang) {
        reply.writeInt(1); // list size = 1
        reply.writeInt(1); // non-null Parcelable marker
        reply.writeString(lang);
        reply.writeFloat(0.95f);
    }

    private static List<Parcelable> buildChunks(ClassLoader cl, String text, int maxLen) {
        List<Parcelable> list = new ArrayList<>();
        if (text == null) return list;
        int limit = maxLen > 0 ? maxLen : 500;
        try {
            Class<?> cpClass = sChunkPairClass;
            List<Field> strFields = sChunkPairFields;
            if (cpClass == null || strFields == null) {
                cpClass = Class.forName(
                        "com.samsung.android.sivs.ai.sdkcommon.translation.ChunkPair",
                        false, cl);
                List<Field> fields = new ArrayList<>();
                for (Field f : cpClass.getDeclaredFields()) {
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        fields.add(f);
                    }
                }
                Collections.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
                sChunkPairFields = fields;
                sChunkPairClass = cpClass;
                strFields = fields;
            }
            Constructor<?> ctor = cpClass.getDeclaredConstructor();
            List<String> parts = splitText(text, limit);
            for (String part : parts) {
                Object cp = ctor.newInstance();
                if (!strFields.isEmpty()) strFields.get(0).set(cp, part);
                if (strFields.size() > 1) strFields.get(1).set(cp, "");
                list.add((Parcelable) cp);
            }
        } catch (Throwable t) {
            Log.w(TAG, "buildChunks failed", t);
        }
        return list;
    }

    private static List<String> splitText(String text, int maxLen) {
        List<String> out = new ArrayList<>();
        int n = text.length();
        int i = 0;
        while (i < n) {
            int end = Math.min(i + maxLen, n);
            if (end < n) {
                int split = text.lastIndexOf(' ', end);
                if (split > i + maxLen / 2) {
                    end = split + 1;
                }
            }
            out.add(text.substring(i, end));
            i = end;
        }
        if (out.isEmpty()) out.add("");
        return out;
    }

    static void invalidateInstalledLangsCache() {
        sCachedInstalledLangs = null;
        sCachedInstalledLangsTime = 0L;
        sCachedLangPacks = null;
        sCachedLangPacksTime = 0L;
        SamsungLangPackNmtEngine.clearDiscoveryCache();
        OfflineAiEngine.invalidateSystemTranslationCache();
    }

    private static boolean containsIgnoreCase(List<String> list, String target) {
        if (list == null || TextUtils.isEmpty(target)) return false;
        for (String item : list) {
            if (target.equalsIgnoreCase(item)) return true;
        }
        return false;
    }

    static final class InstalledLangPacks {
        final Map<String, String> directPairToPkg;
        final Set<String> languages;
        final List<String> packageNames;

        InstalledLangPacks(
                Map<String, String> directPairToPkg,
                Set<String> languages,
                List<String> packageNames) {
            this.directPairToPkg = directPairToPkg;
            this.languages = languages;
            this.packageNames = packageNames;
        }
    }

    /**
     * Parses a Samsung NMT language pack package name (e.g.
     * {@code com.samsung.android.nmt.apps.t2t.languagepack.ende} or
     * {@code com.samsung.sr.nmt.apps.t2t.languagepack.enptbr}) into {@code [langA, langB]}.
     */
    static String[] parseLangPackPackageSuffix(String packageName) {
        if (packageName == null) return null;
        String suffix = null;
        for (String prefix : PACK_PREFIXES) {
            if (packageName.startsWith(prefix)) {
                suffix = packageName.substring(prefix.length()).toLowerCase(Locale.US);
                break;
            }
        }
        if (suffix == null || suffix.length() < 4) return null;

        for (String first : PACK_KNOWN_CODES_LONGEST_FIRST) {
            if (!suffix.startsWith(first)) continue;
            String rest = suffix.substring(first.length());
            if (rest.isEmpty()) continue;
            for (String second : PACK_KNOWN_CODES_LONGEST_FIRST) {
                if (rest.equals(second)) {
                    String a = normalizePackCode(first);
                    String b = normalizePackCode(second);
                    if (!a.equals(b)) {
                        return new String[]{a, b};
                    }
                    return null;
                }
            }
        }
        return null;
    }

    static String normalizePackCode(String code) {
        if (code == null) return "";
        String c = code.trim().toLowerCase(Locale.US);
        if ("zhcn".equals(c) || "zh-cn".equals(c) || "zh_cn".equals(c) || "zh-hans".equals(c)) {
            return "zh";
        }
        if ("zhtw".equals(c) || "zh-tw".equals(c) || "zh_tw".equals(c) || "zh-hant".equals(c)) {
            return "zhtw";
        }
        if ("zhhk".equals(c) || "zh-hk".equals(c) || "zh_hk".equals(c)) {
            return "zhhk";
        }
        if ("ptbr".equals(c) || "pt-br".equals(c) || "pt_br".equals(c)) {
            return "ptbr";
        }
        if ("esmx".equals(c) || "es-mx".equals(c) || "es_mx".equals(c)) {
            return "esmx";
        }
        if ("esus".equals(c) || "es-us".equals(c) || "es_us".equals(c)) {
            return "esus";
        }
        if ("frca".equals(c) || "fr-ca".equals(c) || "fr_ca".equals(c)) {
            return "frca";
        }
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("jp".equals(c)) return "ja";
        if ("nb".equals(c) || "nn".equals(c)) return "no";
        if ("tl".equals(c)) return "fil";
        return c;
    }

    private static final Pattern PACK_SUFFIX_PATTERN = Pattern.compile("^[a-z0-9]{2,12}$");
    private static final String PREF_TRUSTED_PACK_SIGNERS = "ss_trusted_langpack_signers";

    static void recordTrustedPackSigner(Context ctx, String sha256) {
        if (ctx == null || sha256 == null || sha256.isEmpty()) return;
        try {
            android.content.SharedPreferences sp = ctx.getApplicationContext()
                    .getSharedPreferences(PREF_TRUSTED_PACK_SIGNERS, Context.MODE_PRIVATE);
            Set<String> set = new HashSet<>(sp.getStringSet("digests", Collections.emptySet()));
            if (set.add(sha256)) {
                sp.edit().putStringSet("digests", set).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    static boolean hasValidPackPackageName(String pkg) {
        if (pkg == null) return false;
        for (String prefix : PACK_PREFIXES) {
            if (pkg.startsWith(prefix)) {
                String suffix = pkg.substring(prefix.length());
                return PACK_SUFFIX_PATTERN.matcher(suffix).matches();
            }
        }
        return false;
    }

    static boolean isTrustedLanguagePack(Context ctx, String pkg) {
        if (ctx == null || !hasValidPackPackageName(pkg)) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            int flags = Build.VERSION.SDK_INT >= 28
                    ? PackageManager.GET_SIGNING_CERTIFICATES
                    : PackageManager.GET_SIGNATURES;
            PackageInfo pi = pm.getPackageInfo(pkg, flags);
            return isTrustedSamsungPackageInfo(ctx, pi);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    static boolean isTrustedSamsungPackageInfo(Context ctx, PackageInfo pi) {
        if (pi == null) return false;
        Signature[] sigs = null;
        if (Build.VERSION.SDK_INT >= 28 && pi.signingInfo != null) {
            sigs = pi.signingInfo.hasMultipleSigners()
                    ? pi.signingInfo.getApkContentsSigners()
                    : pi.signingInfo.getSigningCertificateHistory();
        }
        if ((sigs == null || sigs.length == 0) && pi.signatures != null) {
            sigs = pi.signatures;
        }
        if (sigs == null || sigs.length == 0) return false;
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            Set<String> saved = ctx != null
                    ? ctx.getApplicationContext()
                            .getSharedPreferences(PREF_TRUSTED_PACK_SIGNERS, Context.MODE_PRIVATE)
                            .getStringSet("digests", Collections.emptySet())
                    : Collections.emptySet();
            for (Signature s : sigs) {
                if (s == null) continue;
                byte[] raw = s.toByteArray();
                X509Certificate cert = (X509Certificate)
                        cf.generateCertificate(new ByteArrayInputStream(raw));
                String dn = cert.getSubjectX500Principal().getName();
                if (dn != null && dn.contains("Android Debug")) return false;
                byte[] digest = md.digest(raw);
                StringBuilder hex = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                    hex.append(Character.forDigit(b & 0xF, 16));
                }
                String sha = hex.toString();
                if (saved != null && saved.contains(sha)) return true;
                String issuer = cert.getIssuerX500Principal().getName();
                if ((dn != null && dn.toLowerCase(Locale.US).contains("samsung"))
                        || (issuer != null && issuer.toLowerCase(Locale.US).contains("samsung"))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static InstalledLangPacks detectInstalledLangPacks(Context ctx, boolean forceRefresh) {
        long now = System.currentTimeMillis();
        InstalledLangPacks cached = sCachedLangPacks;
        if (!forceRefresh && cached != null && (now - sCachedLangPacksTime) < INSTALLED_LANGS_CACHE_TTL_MS) {
            return cached;
        }
        synchronized (PACKS_LOCK) {
            now = System.currentTimeMillis();
            cached = sCachedLangPacks;
            if (!forceRefresh && cached != null && (now - sCachedLangPacksTime) < INSTALLED_LANGS_CACHE_TTL_MS) {
                return cached;
            }
            Map<String, String> pairMap = new HashMap<>();
            Set<String> langs = new LinkedHashSet<>();
            List<String> pkgNames = new ArrayList<>();
            if (ctx != null) {
                Set<String> foundPkgs = new LinkedHashSet<>();
                try {
                    List<ResolveInfo> receivers = ctx.getPackageManager().queryBroadcastReceivers(
                            new Intent("androidx.profileinstaller.action.INSTALL_PROFILE"), 0);
                    if (receivers != null) {
                        for (ResolveInfo ri : receivers) {
                            if (ri != null && ri.activityInfo != null
                                    && hasValidPackPackageName(ri.activityInfo.packageName)) {
                                foundPkgs.add(ri.activityInfo.packageName);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                try {
                    List<ApplicationInfo> apps = ctx.getPackageManager().getInstalledApplications(0);
                    if (apps != null) {
                        for (ApplicationInfo ai : apps) {
                            if (ai != null && hasValidPackPackageName(ai.packageName)) {
                                foundPkgs.add(ai.packageName);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                for (String pkg : foundPkgs) {
                    if (!isTrustedLanguagePack(ctx, pkg)) {
                        Log.w(TAG, "Skipping untrusted language pack: " + pkg);
                        continue;
                    }
                    List<String[]> dirs = SamsungLangPackNmtEngine.discoverSupportedDirections(ctx, pkg);
                    if (!dirs.isEmpty()) {
                        pkgNames.add(pkg);
                        for (String[] dir : dirs) {
                            String a = normalizePackCode(dir[0]);
                            String b = normalizePackCode(dir[1]);
                            if (a.isEmpty() || b.isEmpty() || a.equals(b)) continue;
                            langs.add(a);
                            langs.add(b);
                            String key = a + "|" + b;
                            if (!pairMap.containsKey(key)) pairMap.put(key, pkg);
                        }
                        continue;
                    }
                    String[] pair = parseLangPackPackageSuffix(pkg);
                    if (pair == null) continue;
                    pkgNames.add(pkg);
                    langs.add(pair[0]);
                    langs.add(pair[1]);
                    String fwd = pair[0] + "|" + pair[1];
                    String rev = pair[1] + "|" + pair[0];
                    if (!pairMap.containsKey(fwd)) pairMap.put(fwd, pkg);
                    if (!pairMap.containsKey(rev)) pairMap.put(rev, pkg);
                }
            }
            InstalledLangPacks result = new InstalledLangPacks(
                    Collections.unmodifiableMap(pairMap),
                    Collections.unmodifiableSet(langs),
                    Collections.unmodifiableList(pkgNames));
            sCachedLangPacks = result;
            sCachedLangPacksTime = System.currentTimeMillis();
            if (!pkgNames.isEmpty()) {
                Log.i(TAG, "Detected " + pkgNames.size() + " installed NMT language pack(s): " + pkgNames);
            }
            return result;
        }
    }

    /**
     * Resolves an offline translation route using installed language packs via BFS shortest path
     * (up to 3 hops): returns {@code [src, dst]} for a direct pack, {@code [src, p1, dst]} or
     * {@code [src, p1, p2, dst]} for multi-hop pivot routes, or {@code null} if unreachable.
     */
    private static final Comparator<String> PIVOT_ORDER = (a, b) -> {
        int pa = "en".equals(a) ? 0 : ("ko".equals(a) ? 1 : 2);
        int pb = "en".equals(b) ? 0 : ("ko".equals(b) ? 1 : 2);
        if (pa != pb) return Integer.compare(pa, pb);
        return a.compareTo(b);
    };

    private static Map<String, List<String>> buildOfflineAdjacency(Map<String, String> directPairToPkg) {
        Map<String, List<String>> adj = new HashMap<>();
        for (String edge : directPairToPkg.keySet()) {
            int sep = edge.indexOf('|');
            if (sep <= 0 || sep + 1 >= edge.length()) continue;
            String from = edge.substring(0, sep);
            String to = edge.substring(sep + 1);
            List<String> neighbors = adj.get(from);
            if (neighbors == null) {
                neighbors = new ArrayList<>();
                adj.put(from, neighbors);
            }
            if (!neighbors.contains(to)) {
                neighbors.add(to);
            }
        }
        for (List<String> neighbors : adj.values()) {
            Collections.sort(neighbors, PIVOT_ORDER);
        }
        return adj;
    }

    static List<String> resolveOfflineLangPackRoute(
            Map<String, String> directPairToPkg, String src, String dst) {
        if (directPairToPkg == null || directPairToPkg.isEmpty() || src == null || dst == null) {
            return null;
        }
        String s = resolvePackAlias(directPairToPkg, normalizePackCode(src));
        String d = resolvePackAlias(directPairToPkg, normalizePackCode(dst));
        if (s.isEmpty() || d.isEmpty() || s.equals(d)) {
            return null;
        }
        if (directPairToPkg.containsKey(s + "|" + d)) {
            return Arrays.asList(s, d);
        }

        Map<String, List<String>> adj = buildOfflineAdjacency(directPairToPkg);

        final int maxHops = 3;
        Queue<List<String>> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        queue.add(Collections.singletonList(s));
        visited.add(s);

        while (!queue.isEmpty()) {
            List<String> path = queue.poll();
            if (path.size() - 1 >= maxHops) continue;
            String tail = path.get(path.size() - 1);
            List<String> neighbors = adj.get(tail);
            if (neighbors == null) continue;
            for (String next : neighbors) {
                if (next.equals(d)) {
                    List<String> found = new ArrayList<>(path.size() + 1);
                    found.addAll(path);
                    found.add(next);
                    return found;
                }
                if (!visited.contains(next) && path.size() < maxHops) {
                    visited.add(next);
                    List<String> nextPath = new ArrayList<>(path.size() + 1);
                    nextPath.addAll(path);
                    nextPath.add(next);
                    queue.add(nextPath);
                }
            }
        }
        return null;
    }

    private static String resolvePackAlias(Map<String, String> pairMap, String code) {
        if (hasAnyPackForLang(pairMap, code)) return code;
        if ("ptbr".equals(code) && hasAnyPackForLang(pairMap, "pt")) return "pt";
        if ("pt".equals(code) && hasAnyPackForLang(pairMap, "ptbr")) return "ptbr";
        if (("esmx".equals(code) || "esus".equals(code)) && hasAnyPackForLang(pairMap, "es")) return "es";
        if ("es".equals(code) && hasAnyPackForLang(pairMap, "esmx")) return "esmx";
        if ("es".equals(code) && hasAnyPackForLang(pairMap, "esus")) return "esus";
        if ("frca".equals(code) && hasAnyPackForLang(pairMap, "fr")) return "fr";
        if ("fr".equals(code) && hasAnyPackForLang(pairMap, "frca")) return "frca";
        return code;
    }

    private static boolean hasAnyPackForLang(Map<String, String> pairMap, String code) {
        String prefix = code + "|";
        for (String key : pairMap.keySet()) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }

    static List<String> resolveOfflineLangPackRoute(Context ctx, String src, String dst) {
        InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
        return resolveOfflineLangPackRoute(packs.directPairToPkg, src, dst);
    }

    private static String buildCanonicalLangPackKey(String src, String dst) {
        String s = src.toLowerCase(Locale.US);
        String d = dst.toLowerCase(Locale.US);
        if ("en".equals(s)) return s + d;
        if ("en".equals(d)) return d + s;
        if ("ko".equals(s)) return s + d;
        if ("ko".equals(d)) return d + s;
        return s.compareTo(d) <= 0 ? (s + d) : (d + s);
    }

    static boolean isOfflineDirectionAvailable(
            Context ctx, Map<String, String> directPairToPkg, String src, String dst) {
        return resolveOfflineLangPackRoute(directPairToPkg, src, dst) != null
                || OfflineAiEngine.hasCachedTranslationPair(ctx, src, dst)
                || OfflineAiEngine.hasSystemOnDevicePair(ctx, src, dst);
    }

    public static boolean hasAnyOfflineTranslationAvailable(Context ctx) {
        if (ctx == null) return false;
        InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
        if (!packs.packageNames.isEmpty()) return true;
        if (!OfflineAiEngine.getCachedTranslationLanguages(ctx).isEmpty()) return true;
        return !OfflineAiEngine.getSystemOnDeviceTranslationPairs(ctx).isEmpty();
    }

    private static List<String> getInstalledLanguages(Context ctx, boolean forceRefresh) {
        long now = System.currentTimeMillis();
        boolean online = SamsungAiExternalBridge.canUseCloudAi(ctx);
        List<String> cached = sCachedInstalledLangs;
        if (!forceRefresh && cached != null && online == sCachedInstalledLangsOnline
                && (now - sCachedInstalledLangsTime) < INSTALLED_LANGS_CACHE_TTL_MS) {
            return cached;
        }
        InstalledLangPacks packs = detectInstalledLangPacks(ctx, forceRefresh);
        LinkedHashSet<String> merged = new LinkedHashSet<>();
        if (online) {
            merged.addAll(Arrays.asList(SUPPORTED_LANGS));
            merged.addAll(packs.languages);
        } else {
            merged.addAll(packs.languages);
            merged.addAll(OfflineAiEngine.getCachedTranslationLanguages(ctx));
            merged.addAll(OfflineAiEngine.getSystemOnDeviceLanguages(ctx));
        }
        List<String> result = Collections.unmodifiableList(new ArrayList<>(merged));
        sCachedInstalledLangs = result;
        sCachedInstalledLangsTime = now;
        sCachedInstalledLangsOnline = online;
        Log.i(TAG, "Supported languages (" + result.size()
                + ", online=" + online
                + ", packs=" + packs.packageNames.size() + "): " + result);
        return result;
    }

    static boolean isPackageInstalled(Context ctx, String pkgName) {
        if (ctx == null || TextUtils.isEmpty(pkgName)) return false;
        try {
            ctx.getPackageManager().getApplicationInfo(pkgName, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String injectInstalledLangPacksIntoSupportJson(Context ctx, String json) {
        if (ctx == null || TextUtils.isEmpty(json)) {
            return json;
        }
        try {
            InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
            if (packs.languages.isEmpty()) {
                return json;
            }
            JSONObject root = new JSONObject(json);
            JSONObject info = root.optJSONObject("translateSupportLanguageInfo");
            if (info == null) return json;
            JSONArray defArr = info.optJSONArray("default");
            if (defArr == null) return json;

            Set<String> present = new HashSet<>();
            for (int i = 0; i < defArr.length(); i++) {
                JSONObject item = defArr.optJSONObject(i);
                if (item == null) continue;
                String code = item.optString("ondeviceLangCode", "");
                if (!code.isEmpty()) present.add(code.toLowerCase(Locale.US));
            }
            boolean changed = false;
            for (String lang : packs.languages) {
                if (TextUtils.isEmpty(lang) || present.contains(lang.toLowerCase(Locale.US))) {
                    continue;
                }
                JSONObject entry = new JSONObject();
                entry.put("ondeviceLangCode", lang);
                entry.put("displayLangCode", lang);
                entry.put("langpackCode", lang);
                entry.put("supportOndevice", true);
                entry.put("supportServer", false);
                defArr.put(entry);
                present.add(lang.toLowerCase(Locale.US));
                changed = true;
            }
            return changed ? root.toString() : json;
        } catch (Throwable t) {
            Log.w(TAG, "injectInstalledLangPacksIntoSupportJson failed", t);
            return json;
        }
    }

    static String findInstalledLangPackPackage(Context ctx, String src, String dst) {
        if (ctx == null || TextUtils.isEmpty(src) || TextUtils.isEmpty(dst)) return null;
        InstalledLangPacks packs = detectInstalledLangPacks(ctx, false);
        List<String> route = resolveOfflineLangPackRoute(packs.directPairToPkg, src, dst);
        if (route != null && route.size() >= 2) {
            return packs.directPairToPkg.get(route.get(0) + "|" + route.get(1));
        }
        return null;
    }

    /**
     * Maps raw detected/BCP-47 language tags to Samsung SIVS {@code ondeviceLangCode}
     * (matching {@code LanguageIdCalibratorImpl}).
     */
    private static String calibrateToOndeviceLangCode(Context ctx, String rawCode) {
        if (TextUtils.isEmpty(rawCode)) return "en";
        String c = rawCode.trim().toLowerCase(Locale.US);
        if ("zh-tw".equals(c) || "zh_tw".equals(c) || "zh-hant".equals(c)
                || "tc".equals(c) || "zhtw".equals(c)) {
            return "zhtw";
        }
        if ("zh-hk".equals(c) || "zh_hk".equals(c) || "zhhk".equals(c)) {
            return "zhhk";
        }
        if ("zh-cn".equals(c) || "zh_cn".equals(c) || "zh-hans".equals(c) || "zh".equals(c)) {
            return "zh";
        }
        if ("pt-br".equals(c) || "pt_br".equals(c) || "ptbr".equals(c)) {
            return "ptbr";
        }
        if ("pt".equals(c)) {
            if (ctx != null) {
                List<String> pkgs = detectInstalledLangPacks(ctx, false).packageNames;
                if (pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enpt")
                        && !pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enptbr")) {
                    return "pt";
                }
            }
            return "ptbr";
        }
        if ("es-mx".equals(c) || "es_mx".equals(c) || "esmx".equals(c)) {
            return "esmx";
        }
        if ("es-us".equals(c) || "es_us".equals(c) || "esus".equals(c)) {
            return "esus";
        }
        if ("es".equals(c)) {
            if (ctx != null) {
                List<String> pkgs = detectInstalledLangPacks(ctx, false).packageNames;
                if (!pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enes")) {
                    if (pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enesmx")) {
                        return "esmx";
                    }
                    if (pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enesus")) {
                        return "esus";
                    }
                }
            }
            return "es";
        }
        if ("fr-ca".equals(c) || "fr_ca".equals(c) || "frca".equals(c)) {
            return "frca";
        }
        if ("fr".equals(c)) {
            if (ctx != null) {
                List<String> pkgs = detectInstalledLangPacks(ctx, false).packageNames;
                if (!pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enfr")
                        && pkgs.contains("com.samsung.android.nmt.apps.t2t.languagepack.enfrca")) {
                    return "frca";
                }
            }
            return "fr";
        }
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("jp".equals(c)) return "ja";
        if ("nb".equals(c) || "nn".equals(c)) return "no";

        int dash = c.indexOf('-');
        if (dash > 0) c = c.substring(0, dash);
        int under = c.indexOf('_');
        if (under > 0) c = c.substring(0, under);
        if ("iw".equals(c)) return "he";
        if ("in".equals(c)) return "id";
        if ("nb".equals(c) || "nn".equals(c)) return "no";
        if ("pt".equals(c)) return "ptbr";
        return c;
    }

    /**
     * Lightweight script + diacritic + stopword language identifier for {@code identifyLanguage*}.
     */
    private static final String[] KW_ES = {" el ", " la ", " los ", " las ", " que ", " para ", " por ", " con "};
    private static final String[] KW_FR = {" le ", " les ", " des ", " une ", " est ", " pour ", " dans ", " avec "};
    private static final String[] KW_DE = {" der ", " die ", " das ", " und ", " ist ", " mit ", " für ", " nicht "};
    private static final String[] KW_IT = {" che ", " gli ", " della ", " sono ", " per ", " con ", " non "};
    private static final String[] KW_PTBR = {" não ", " para ", " com ", " uma ", " dos ", " das ", " são "};
    private static final String[] KW_VI = {" của ", " và ", " trong ", " là ", " cho ", " không ", " với "};
    private static final String[] KW_ID = {" yang ", " dan ", " untuk ", " dengan ", " tidak ", " ini "};
    private static final String[] KW_NL = {" het ", " een ", " van ", " voor ", " met ", " niet ", " zijn "};
    private static final String[] KW_SV = {" och ", " att ", " för ", " med ", " inte ", " som ", " det "};
    private static final String[] KW_DA = {" og ", " ikke ", " med ", " til ", " som ", " det ", " er "};
    private static final String[] KW_FI = {" ja ", " että ", " mutta ", " kun ", " kuin ", " oli ", " tämä "};

    private static String detectLanguage(String text, String fallback) {
        String fb = TextUtils.isEmpty(fallback) ? "en" : calibrateToOndeviceLangCode(null, fallback);
        if (TextUtils.isEmpty(text)) return fb;

        int hangul = 0, hiraganaKatakana = 0, cjk = 0, arabic = 0, cyrillic = 0,
                devanagari = 0, thai = 0, hebrew = 0, latin = 0;
        int viChars = 0, trChars = 0, plChars = 0, roChars = 0, csChars = 0, huChars = 0;
        int scanLen = Math.min(text.length(), 2048);
        for (int i = 0; i < scanLen; i++) {
            char ch = text.charAt(i);
            if ((ch >= 0xAC00 && ch <= 0xD7AF) || (ch >= 0x1100 && ch <= 0x11FF) || (ch >= 0x3130 && ch <= 0x318F)) {
                hangul++;
            } else if ((ch >= 0x3040 && ch <= 0x30FF)) {
                hiraganaKatakana++;
            } else if ((ch >= 0x4E00 && ch <= 0x9FFF)) {
                cjk++;
            } else if ((ch >= 0x0600 && ch <= 0x06FF)) {
                arabic++;
            } else if ((ch >= 0x0400 && ch <= 0x04FF)) {
                cyrillic++;
            } else if ((ch >= 0x0900 && ch <= 0x097F)) {
                devanagari++;
            } else if ((ch >= 0x0E00 && ch <= 0x0E7F)) {
                thai++;
            } else if ((ch >= 0x0590 && ch <= 0x05FF)) {
                hebrew++;
            } else if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= 0x00C0 && ch <= 0x024F)
                    || (ch >= 0x1EA0 && ch <= 0x1EF9)) {
                latin++;
                if ((ch >= 0x1EA0 && ch <= 0x1EF9) || ch == 0x0110 || ch == 0x0111
                        || ch == 0x0102 || ch == 0x0103 || ch == 0x01A0 || ch == 0x01A1
                        || ch == 0x01AF || ch == 0x01B0) {
                    viChars++;
                } else if (ch == 0x011E || ch == 0x011F || ch == 0x015E || ch == 0x015F
                        || ch == 0x0130 || ch == 0x0131) {
                    trChars++;
                } else if (ch == 0x0141 || ch == 0x0142 || ch == 0x0104 || ch == 0x0105
                        || ch == 0x0118 || ch == 0x0119 || ch == 0x015A || ch == 0x015B
                        || ch == 0x0179 || ch == 0x017A || ch == 0x017B || ch == 0x017C
                        || ch == 0x0143 || ch == 0x0144 || ch == 0x0106 || ch == 0x0107) {
                    plChars++;
                } else if (ch == 0x0218 || ch == 0x0219 || ch == 0x021A || ch == 0x021B) {
                    roChars++;
                } else if (ch == 0x0158 || ch == 0x0159 || ch == 0x011A || ch == 0x011B
                        || ch == 0x016E || ch == 0x016F) {
                    csChars++;
                } else if (ch == 0x0150 || ch == 0x0151 || ch == 0x0170 || ch == 0x0171) {
                    huChars++;
                }
            }
        }

        if (hangul > 0 && hangul >= cjk) return "ko";
        if (hiraganaKatakana > 0) return "ja";
        if (cjk > 0) return "zh";
        if (arabic > 0) return "ar";
        if (cyrillic > 0) return "ru";
        if (devanagari > 0) return "hi";
        if (thai > 0) return "th";
        if (hebrew > 0) return "he";
        if (latin == 0) return fb;

        if (viChars > 0) return "vi";
        if (trChars > 0) return "tr";
        if (plChars > 0) return "pl";
        if (roChars > 0) return "ro";
        if (csChars > 0) return "cs";
        if (huChars > 0) return "hu";

        String sample = text.length() > 2048 ? text.substring(0, 2048) : text;
        String lower = " " + sample.toLowerCase(Locale.US) + " ";
        if (containsAny(lower, KW_ES)) return "es";
        if (containsAny(lower, KW_FR)) return "fr";
        if (containsAny(lower, KW_DE)) return "de";
        if (containsAny(lower, KW_IT)) return "it";
        if (containsAny(lower, KW_PTBR)) return "ptbr";
        if (containsAny(lower, KW_VI)) return "vi";
        if (containsAny(lower, KW_ID)) return "id";
        if (containsAny(lower, KW_NL)) return "nl";
        if (containsAny(lower, KW_SV)) return "sv";
        if (containsAny(lower, KW_DA)) return "da";
        if (containsAny(lower, KW_FI)) return "fi";
        return "en";
    }

    private static boolean containsAny(String haystack, String[] needles) {
        int hits = 0;
        for (String n : needles) {
            if (haystack.contains(n)) {
                hits++;
                if (hits >= 2) return true;
            }
        }
        return false;
    }
}
