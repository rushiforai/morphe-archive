package app.mcpengu.extension.sbraccount;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.RenderEffect;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Routes Samsung IntelliVoice / SCS AI service bindings from internal
 * {@code signature|privileged} actions to One UI's {@code *ForExternal} ({@code prot=normal})
 * service endpoints whenever the caller lacks the internal system permission, and provides
 * non-root feature-gate, Read Aloud TTS fallback, Ask AI (Web Agent), and consent-flow bridges.
 */
public final class SamsungAiExternalBridge {
    private static final String TAG = "app.mcpengu.sbr.AI";
    private static final String PKG_SIVS = "com.samsung.android.intellivoiceservice";
    private static final String PERM_SUMMARIZATION =
            "com.samsung.android.intellivoiceservice.permission.BIND_SUMMARIZATION_SERVICE";
    private static final String PERM_TRANSLATION =
            "com.samsung.android.intellivoiceservice.aitranslator.permission.BIND_TRANSLATION";

    private static final Set<String> BRIDGED_SCS_FEATURES = new HashSet<>();
    static {
        BRIDGED_SCS_FEATURES.add("FEATURE_AI_GEN_SUMMARY");
        BRIDGED_SCS_FEATURES.add("FEATURE_AI_GEN_TRANSLATION");
        BRIDGED_SCS_FEATURES.add("FEATURE_SIVS_CONFIGURATION");
        BRIDGED_SCS_FEATURES.add("FEATURE_NEURAL_TRANSLATION");
        BRIDGED_SCS_FEATURES.add("FEATURE_LANGUAGE_LIST_IDENTIFICATION");
        BRIDGED_SCS_FEATURES.add("FEATURE_LANGUAGE_IDENTIFICATION_AND_GET_CANDIDATE");
        BRIDGED_SCS_FEATURES.add("FEATURE_NEURAL_TRANSLATION_BY_CHUNK");
        BRIDGED_SCS_FEATURES.add("FEATURE_NEURAL_TRANSLATION_CLEAR_WITH_SOURCE_ID");
        BRIDGED_SCS_FEATURES.add("FEATURE_NEURAL_TRANSLATION_TAG_SUPPORTED");
    }

    private static final Map<Object, Boolean> sReadAloudFallbackUsed =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private static volatile boolean sResolved;
    private static Method sGetApplicationContext;
    private static volatile int sHasInternalAiPerm = -1;
    private static final ConcurrentHashMap<String, Boolean> sPermCache = new ConcurrentHashMap<>();
    private static Method sKnoxGetAiStatus;
    private static Object sB2bInstance;
    private static Method sB2bIsSecureBrowser;
    private static Method sPcShouldBlockAskAi;
    private static Method sAiUtilIsSupportByParentControl;
    private static Method sFeatureStatusCacheSetStatus;
    private static Method sSaUtilHasAccount;

    private static final long SKETCHBOOK_CHECK_TTL_MS = 30_000L;
    private static volatile Boolean sSketchbookInstalled;
    private static volatile long sSketchbookCheckedAtMs;

    private SamsungAiExternalBridge() {
    }

    private static void ensureResolved() {
        if (sResolved) return;
        synchronized (SamsungAiExternalBridge.class) {
            if (sResolved) return;
            ClassLoader cl = SamsungAiExternalBridge.class.getClassLoader();
            try {
                Class<?> appStatus = Class.forName(
                        "com.sec.android.app.sbrowser.common.application.ApplicationStatus",
                        false,
                        cl);
                sGetApplicationContext = appStatus.getDeclaredMethod("getApplicationContext");
                sGetApplicationContext.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed to resolve ApplicationStatus", t);
            }
            try {
                Class<?> knox = Class.forName(
                        "com.sec.android.app.sbrowser.common.knox.KnoxPolicy", false, cl);
                sKnoxGetAiStatus = knox.getDeclaredMethod("getAIStatusSetByEDM");
                sKnoxGetAiStatus.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> b2b = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.B2BUtil", false, cl);
                sB2bInstance = b2b.getField("INSTANCE").get(null);
                sB2bIsSecureBrowser = b2b.getDeclaredMethod("isSecureBrowser");
                sB2bIsSecureBrowser.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> pc = Class.forName(
                        "com.sec.android.app.sbrowser.common.parental_control.ParentalControlUtil",
                        false,
                        cl);
                sPcShouldBlockAskAi = pc.getDeclaredMethod("shouldBlockAskAi");
                sPcShouldBlockAskAi.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> aiUtil = Class.forName(
                        "com.sec.android.app.sbrowser.common.artificial_intelligence.AIUtil",
                        false,
                        cl);
                sAiUtilIsSupportByParentControl =
                        aiUtil.getDeclaredMethod("isSupportAIByParentControl");
                sAiUtilIsSupportByParentControl.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> cacheCls = Class.forName(
                        "com.samsung.android.sdk.scs.base.feature.FeatureStatusCache", false, cl);
                sFeatureStatusCacheSetStatus =
                        cacheCls.getDeclaredMethod("setStatus", String.class, int.class);
                sFeatureStatusCacheSetStatus.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                Class<?> saUtil = Class.forName(
                        "com.sec.android.app.sbrowser.common.account.SamsungAccountUtil", false, cl);
                sSaUtilHasAccount = saUtil.getDeclaredMethod("hasAccount");
                sSaUtilHasAccount.setAccessible(true);
            } catch (Throwable ignored) {
            }
            sResolved = true;
        }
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

    private static volatile int sNativeDeviceAiCapable = -1;
    private static volatile int sNativeFloatingAiVer = -1;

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

    private static int readOneUiVersion() {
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

    private static boolean isNativeDeviceAiCapable() {
        int cached = sNativeDeviceAiCapable;
        if (cached != -1) {
            return cached == 1;
        }
        boolean capable = false;
        int aiVer = 0;
        try {
            Class<?> ffClass = Class.forName("com.samsung.android.feature.SemFloatingFeature");
            Object ff = ffClass.getMethod("getInstance").invoke(null);
            boolean disabled = Boolean.TRUE.equals(
                    ffClass.getMethod("getBoolean", String.class)
                            .invoke(ff, "SEC_FLOATING_FEATURE_COMMON_DISABLE_NATIVE_AI"));
            aiVer = readFloatingFeatureInt(
                    ffClass, ff, "SEC_FLOATING_FEATURE_COMMON_CONFIG_AI_VERSION");
            capable = !disabled && (aiVer > 0 ? aiVer >= 20241 : readOneUiVersion() >= 60100);
        } catch (Throwable ignored) {
            capable = false;
        }
        sNativeFloatingAiVer = aiVer;
        sNativeDeviceAiCapable = capable ? 1 : 0;
        return capable;
    }

    private static boolean shouldUseLocalAiBridge(Context ctx) {
        return !hasInternalAiPermission(ctx) || !isNativeDeviceAiCapable();
    }

    private static Intent buildIntent(
            String internalPerm, String internalAction, String externalAction) {
        Boolean cachedPerm = sPermCache.get(internalPerm);
        boolean granted;
        if (cachedPerm != null) {
            granted = cachedPerm;
        } else {
            Context ctx = getAppContext();
            if (ctx != null) {
                granted = ctx.checkSelfPermission(internalPerm) == PackageManager.PERMISSION_GRANTED;
                sPermCache.put(internalPerm, granted);
            } else {
                granted = false;
            }
        }
        Context ctx = getAppContext();
        if (ctx != null && !OfflineAiEngine.isSystemApp(ctx, PKG_SIVS)) {
            Log.w(TAG, "Refusing non-system SIVS package");
            return new Intent(externalAction);
        }
        if (granted && isNativeDeviceAiCapable()) {
            return new Intent(internalAction).setPackage(PKG_SIVS);
        }
        Log.i(TAG, "Routing " + internalAction + " -> " + externalAction);
        return new Intent(externalAction).setPackage(PKG_SIVS);
    }

    public static Intent getTranslationServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.aitranslator.permission.BIND_TRANSLATION",
                "intellivoiceservice.intent.action.BIND_TRANSLATION",
                "intellivoiceservice.intent.action.BIND_TRANSLATION_FOR_EXTERNAL");
    }

    public static Intent getSummarizationServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.permission.BIND_SUMMARIZATION_SERVICE",
                "android.intellivoiceservice.SummarizationService",
                "android.intellivoiceservice.SummarizationServiceForExternal");
    }

    public static Intent getWritingComposerServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.permission.BIND_WRITING_COMPOSER_SERVICE",
                "android.intellivoiceservice.WritingComposerService",
                "android.intellivoiceservice.WritingComposerServiceForExternal");
    }

    public static Intent getCorrectionServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.permission.BIND_CORRECTION_SERVICE",
                "android.intellivoiceservice.CorrectionService",
                "android.intellivoiceservice.CorrectionServiceForExternal");
    }

    public static Intent getToneConvertServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.permission.BIND_TONECONVERT_SERVICE",
                "android.intellivoiceservice.ToneConvertService",
                "android.intellivoiceservice.ToneConvertServiceForExternal");
    }

    public static Intent getSmartReplyServiceIntent() {
        return buildIntent(
                "com.samsung.android.intellivoiceservice.permission.BIND_SMART_REPLY_SERVICE",
                "android.intellivoiceservice.SmartReplyService",
                "android.intellivoiceservice.SmartReplyServiceForExternal");
    }

    public static void logConnected(ComponentName componentName, IBinder binder) {
        try {
            String desc = binder != null ? binder.getInterfaceDescriptor() : "null";
            Log.i(TAG, "onConnected component=" + componentName + ", descriptor=" + desc);
        } catch (Throwable t) {
            Log.w(TAG, "logConnected failed for " + componentName, t);
        }
    }

    private static boolean hasInternalAiPermission(Context ctx) {
        int cached = sHasInternalAiPerm;
        if (cached != -1) {
            return cached == 1;
        }
        if (ctx == null) return false;
        try {
            boolean granted = ctx.checkSelfPermission(PERM_SUMMARIZATION) == PackageManager.PERMISSION_GRANTED
                    || ctx.checkSelfPermission(PERM_TRANSLATION) == PackageManager.PERMISSION_GRANTED;
            sHasInternalAiPerm = granted ? 1 : 0;
            return granted;
        } catch (Throwable t) {
            sHasInternalAiPerm = 0;
            return false;
        }
    }

    private static boolean isAiBlockedByEdm() {
        ensureResolved();
        if (sKnoxGetAiStatus == null) return false;
        try {
            Object res = sKnoxGetAiStatus.invoke(null);
            return res instanceof Integer && ((Integer) res) == 2;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isSecureBrowser() {
        ensureResolved();
        if (sB2bInstance == null || sB2bIsSecureBrowser == null) return false;
        try {
            return Boolean.TRUE.equals(sB2bIsSecureBrowser.invoke(sB2bInstance));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean shouldBlockAskAiByParentalControl() {
        ensureResolved();
        if (sPcShouldBlockAskAi == null) return false;
        try {
            return Boolean.TRUE.equals(sPcShouldBlockAskAi.invoke(null));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hook for {@code Feature.checkFeature(Context, String)}.
     * Returns {@code -999} to fall through to original implementation, or a {@code StatusCodes} value.
     */
    public static int checkFeatureOverride(Context ctx, String featureName) {
        if (ctx == null || featureName == null || !shouldUseLocalAiBridge(ctx)) {
            return -999;
        }
        if (!BRIDGED_SCS_FEATURES.contains(featureName)) {
            return -999;
        }
        ensureResolved();
        if (sFeatureStatusCacheSetStatus != null) {
            try {
                sFeatureStatusCacheSetStatus.invoke(null, featureName, 0);
            } catch (Throwable t) {
                Log.w(TAG, "FeatureStatusCache.setStatus failed for " + featureName, t);
            }
        }
        return 0;
    }

    public static boolean isTextTranslateSupportedOverride() {
        return true;
    }

    public static boolean isBrowsingAssistSupportedOverride() {
        return !isAiBlockedByEdm();
    }

    public static boolean isReadAloudFeatureSupportedOverride() {
        return !isAiBlockedByEdm();
    }

    public static boolean isNativeAiEnabledOverride() {
        return !isAiBlockedByEdm();
    }

    public static int getConfigAiVersionOverride() {
        isNativeDeviceAiCapable();
        int orig = sNativeFloatingAiVer;
        return orig >= 20261 ? orig : 20261;
    }

    public static boolean isVideoSummarizeSupportedOverride() {
        return !isAiBlockedByEdm();
    }

    public static boolean isTransImgSupportedOverride() {
        if (isAiBlockedByEdm()) {
            return false;
        }
        try {
            Context ctx = getAppContext();
            ClassLoader cl = ctx != null ? ctx.getClassLoader() : SamsungAiExternalBridge.class.getClassLoader();
            Class<?> helper = Class.forName(
                    "com.sec.android.app.sbrowser.extract_text.ExtractTextHelper", false, cl);
            Object res = helper.getMethod("isVisionTextSupported").invoke(null);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean shouldForceAllowOnlineProcessing() {
        return shouldUseLocalAiBridge(getAppContext());
    }

    public static boolean isRuntimeShaderSupported() {
        return Build.VERSION.SDK_INT >= 33;
    }

    public static boolean isOneUi7StyleOverride() {
        return Build.VERSION.SDK_INT >= 33 && isBrowsingAssistSupportedOverride();
    }

    public static boolean isSamsungDevice() {
        return "samsung".equalsIgnoreCase(Build.MANUFACTURER);
    }

    public static void safeSetRenderEffect(View view, RenderEffect effect) {
        if (Build.VERSION.SDK_INT >= 31 && view != null) {
            try {
                view.setRenderEffect(effect);
            } catch (Throwable ignored) {
            }
        }
    }

    public static RenderEffect safeCreateChainEffect(RenderEffect outer, RenderEffect inner) {
        if (Build.VERSION.SDK_INT < 31 || outer == null || inner == null) {
            return null;
        }
        try {
            return RenderEffect.createChainEffect(outer, inner);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final Handler sAiReopenHandler = new Handler(Looper.getMainLooper());

    public static Runnable queueAiReopenIfClosing(Activity activity, Object delegate, Runnable action) {
        return new Runnable() {
            private long expiresAt;
            private int tabId;

            @Override public void run() {
                long now = SystemClock.uptimeMillis();
                boolean pending = expiresAt != 0;
                if (!pending) {
                    sAiReopenHandler.removeCallbacksAndMessages(delegate);
                } else if (now >= expiresAt || activity.isFinishing() || activity.isDestroyed()
                        || !activity.hasWindowFocus()) {
                    return;
                }
                try {
                    if (!ready(now, pending)) return;
                } catch (ReflectiveOperationException | RuntimeException e) {
                    Log.w(TAG, "Unable to check Galaxy AI pane state", e);
                    if (pending) return;
                }
                action.run();
            }

            private boolean ready(long now, boolean pending) throws ReflectiveOperationException {
                Object controller = delegate.getClass().getMethod("getAISearchController").invoke(delegate);
                if (controller == null) return !pending;

                Class<?> type = controller.getClass();
                boolean closing = (Boolean) type.getMethod("isResultViewClosing").invoke(controller);
                // Samsung sets the keyboard deadline only when the close animation finishes.
                Field deadline = type.getDeclaredField("mAskEntryReopenAllowedUptimeMs");
                deadline.setAccessible(true);
                long readyAt = closing ? now + 100 : deadline.getLong(controller);
                if (!pending && readyAt <= now) return true;

                int current = (Integer) delegate.getClass().getMethod("getCurrentTabId").invoke(delegate);
                if (current < 0 || (pending && current != tabId)) return false;
                if (!pending) {
                    tabId = current;
                    expiresAt = now + 1500;
                }
                if (readyAt <= now) return !(Boolean) type.getMethod("isResultViewShowing").invoke(controller);
                if (readyAt < expiresAt) sAiReopenHandler.postAtTime(this, delegate, readyAt);
                return false;
            }
        };
    }

    private static volatile Field sInsetCoordContentViewField;

    public static boolean hasContentViewMarginLayoutParams(Object coordinator) {
        if (coordinator == null) {
            return false;
        }
        try {
            Field f = sInsetCoordContentViewField;
            if (f == null) {
                f = coordinator.getClass().getDeclaredField("contentView");
                f.setAccessible(true);
                sInsetCoordContentViewField = f;
            }
            Object cv = f.get(coordinator);
            return cv instanceof View
                    && ((View) cv).getLayoutParams() instanceof ViewGroup.MarginLayoutParams;
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean hasInsetMarginLayoutParams(Object coordinator, View v) {
        return v != null
                && (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                && hasContentViewMarginLayoutParams(coordinator);
    }

    public static boolean isSixEnabledOverride(Object sixStatus, Object enableType) {
        if (sixStatus == null || enableType == null || isAiBlockedByEdm()) {
            return false;
        }
        String typeName = enableType.toString();
        if ("DEFAULT_ONLY".equals(typeName) || "EITHER_ONE".equals(typeName)) {
            return true;
        }
        if ("PLUGIN_ONLY".equals(typeName)) {
            try {
                Method mSupported = sixStatus.getClass().getDeclaredMethod("isSupportedByConfig");
                mSupported.setAccessible(true);
                Method mPlugin = sixStatus.getClass().getDeclaredMethod("isPluginExtEnabled");
                mPlugin.setAccessible(true);
                return Boolean.TRUE.equals(mSupported.invoke(sixStatus))
                        && Boolean.TRUE.equals(mPlugin.invoke(sixStatus));
            } catch (Throwable t) {
                return false;
            }
        }
        return false;
    }

    private static volatile int sHasSamsungTts = -1;
    private static volatile boolean sTtsProbeStarted;
    private static volatile boolean sTtsLangLogged;
    private static volatile List<String> sSystemTtsLanguages;
    private static final String[] COMMON_TTS_LANG_CODES = {
        "en", "eng", "vi", "vie", "ko", "kor", "ja", "jpn", "zh", "zho",
        "es", "spa", "fr", "fra", "de", "deu", "it", "ita", "pt", "por",
        "ru", "rus", "ar", "ara", "hi", "hin", "id", "ind", "th", "tha",
        "tr", "tur", "pl", "pol", "nl", "nld", "sv", "swe", "uk", "ukr",
        "cs", "ces", "el", "ell", "ro", "ron", "hu", "hun", "da", "dan",
        "fi", "fin", "nb", "nob", "no", "nor", "he", "heb", "iw",
        "ms", "msa", "tl", "tgl", "bn", "ben", "ta", "tam", "sk", "slk",
        "bg", "bul", "hr", "hrv", "sr", "srp", "ca", "cat", "et", "est",
        "lv", "lav", "lt", "lit", "sl", "slv", "sw", "swa"
    };

    private static boolean hasSamsungTtsPackage(Context ctx) {
        int cached = sHasSamsungTts;
        if (cached != -1) {
            return cached == 1;
        }
        boolean installed = false;
        if (ctx != null) {
            try {
                ctx.getPackageManager().getPackageInfo("com.samsung.SMT", 0);
                installed = true;
            } catch (Throwable ignored) {
            }
        }
        sHasSamsungTts = installed ? 1 : 0;
        return installed;
    }

    private static void addLocaleLanguageCodes(Set<String> out, Locale locale) {
        if (locale == null) return;
        String lang = locale.getLanguage();
        if (!TextUtils.isEmpty(lang)) {
            out.add(lang.toLowerCase(Locale.ROOT));
        }
        try {
            String iso3 = locale.getISO3Language();
            if (!TextUtils.isEmpty(iso3)) {
                out.add(iso3.toLowerCase(Locale.ROOT));
            }
        } catch (MissingResourceException ignored) {
        }
    }

    private static void startSystemTtsLanguageProbe(final Context appCtx) {
        if (appCtx == null || sTtsProbeStarted) {
            return;
        }
        sTtsProbeStarted = true;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                final TextToSpeech[] holder = new TextToSpeech[1];
                try {
                    holder[0] = new TextToSpeech(appCtx, new TextToSpeech.OnInitListener() {
                        @Override
                        public void onInit(int status) {
                            TextToSpeech tts = holder[0];
                            if (tts == null) return;
                            try {
                                if (status == TextToSpeech.SUCCESS) {
                                    Set<String> langs = new LinkedHashSet<>();
                                    Set<Locale> available = tts.getAvailableLanguages();
                                    if (available != null) {
                                        for (Locale loc : available) {
                                            addLocaleLanguageCodes(langs, loc);
                                        }
                                    }
                                    Set<Voice> voices = tts.getVoices();
                                    if (voices != null) {
                                        for (Voice v : voices) {
                                            if (v != null) {
                                                addLocaleLanguageCodes(langs, v.getLocale());
                                            }
                                        }
                                    }
                                    if (!langs.isEmpty()) {
                                        sSystemTtsLanguages = new ArrayList<>(langs);
                                        Log.i(TAG, "System TTS probe found " + langs.size() + " language codes");
                                    }
                                }
                            } catch (Throwable t) {
                                Log.w(TAG, "System TTS language probe failed", t);
                            } finally {
                                try {
                                    tts.shutdown();
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    });
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to start system TTS probe", t);
                }
            }
        });
    }

    public static List<String> getTtsSupportedLanguageListOverride(Context ctx) {
        if (ctx == null || hasSamsungTtsPackage(ctx)) {
            return null;
        }
        startSystemTtsLanguageProbe(ctx.getApplicationContext());
        Set<String> result = new LinkedHashSet<>();
        List<String> probed = sSystemTtsLanguages;
        if (probed != null && !probed.isEmpty()) {
            result.addAll(probed);
        } else {
            Collections.addAll(result, COMMON_TTS_LANG_CODES);
        }
        addLocaleLanguageCodes(result, Locale.getDefault());
        List<String> out = new ArrayList<>(result);
        if (!sTtsLangLogged) {
            sTtsLangLogged = true;
            Log.i(TAG, "Using system TTS language list (" + out.size() + " codes, samsungTts=false)");
        }
        return out;
    }

    public static boolean hasSignedInAccount() {
        ensureResolved();
        if (sSaUtilHasAccount != null) {
            try {
                return Boolean.TRUE.equals(sSaUtilHasAccount.invoke(null));
            } catch (Throwable ignored) {
            }
        }
        return SamsungAccountBridge.hasAccount();
    }

    public static boolean canUseCloudAi(Context ctx) {
        return OfflineAiEngine.isNetworkAvailable(ctx) && hasSignedInAccount();
    }

    public static Object getPromptGenerationGroupOverride(Context ctx) {
        if (ctx == null || !hasSignedInAccount()) return null;
        try {
            ClassLoader cl = ctx.getClassLoader();
            Class<?> gcm = Class.forName(
                    "com.sec.android.app.sbrowser.common.model.global_config.GlobalConfigManager",
                    false, cl);
            Object inst = gcm.getMethod("getInstance").invoke(null);
            int val = (Integer) gcm.getMethod(
                    "getInt", String.class, Context.class, String.class, int.class)
                    .invoke(inst, "WebAgentFeature", ctx, "webAgentPromptGenerationPosition", 0);
            Class<?> wafu = Class.forName(
                    "com.sec.android.app.sbrowser.common.artificial_intelligence.WebAgentFeatureUtils",
                    false, cl);
            if (val == 2) {
                return wafu.getField("PROMPT_GENERATION_GROUP_CHIP_HANDOVER").get(null);
            }
            return wafu.getField("PROMPT_GENERATION_GROUP_OVER_BUTTONS").get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean handleStartGlobalSettingsActivity(Object fragment) {
        if (fragment == null) return false;
        try {
            Method getCtx = fragment.getClass().getMethod("getContext");
            Context ctx = (Context) getCtx.invoke(fragment);
            if (ctx == null) return true;
            Intent intent = new Intent("com.samsung.android.settings.action.INTELLIGENCE_SERVICE_GLOBAL_SETTINGS");
            intent.setPackage("com.android.settings");
            intent.addFlags(268468224);
            if (intent.resolveActivity(ctx.getPackageManager()) != null) {
                try {
                    fragment.getClass().getMethod("startActivity", Intent.class).invoke(fragment, intent);
                    return true;
                } catch (Throwable ignored) {
                }
            }
            Toast.makeText(ctx, "Galaxy AI system settings not available on this device", Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleStartGlobalSettingsActivity failed", t);
            return true;
        }
    }

    public static boolean isAiSearchSupportedOverride() {
        if (isSecureBrowser() || isAiBlockedByEdm() || shouldBlockAskAiByParentalControl()
                || !hasSignedInAccount()) {
            return false;
        }
        return true;
    }

    public static boolean isDrawingAssistSupportedOverride(Context ctx) {
        if (ctx == null || isAiBlockedByEdm()) {
            return false;
        }
        ensureResolved();
        if (sAiUtilIsSupportByParentControl != null) {
            try {
                if (Boolean.FALSE.equals(sAiUtilIsSupportByParentControl.invoke(null))) {
                    return false;
                }
            } catch (Throwable ignored) {
            }
        }
        long now = SystemClock.uptimeMillis();
        Boolean cached = sSketchbookInstalled;
        if (cached != null && (now - sSketchbookCheckedAtMs) < SKETCHBOOK_CHECK_TTL_MS) {
            return cached;
        }
        boolean installed;
        try {
            ctx.getPackageManager().getPackageInfo("com.samsung.android.app.sketchbook", 0);
            installed = true;
        } catch (Throwable t) {
            installed = false;
        }
        sSketchbookInstalled = installed;
        sSketchbookCheckedAtMs = now;
        return installed;
    }

    /**
     * Hook for {@code ReadAloud.onInit(int)}.
     * If {@code com.samsung.SMT} fails initialization, falls back to the default Android TTS engine.
     */
    public static boolean handleReadAloudOnInit(Object readAloud, int status) {
        if (readAloud == null || status == 0) {
            return false;
        }
        if (Boolean.TRUE.equals(sReadAloudFallbackUsed.get(readAloud))) {
            return false;
        }
        Context ctx = getAppContext();
        if (ctx == null) {
            return false;
        }
        sReadAloudFallbackUsed.put(readAloud, Boolean.TRUE);
        try {
            Class<?> cls = readAloud.getClass();
            Field fTts = cls.getDeclaredField("mTTS");
            fTts.setAccessible(true);
            TextToSpeech oldTts = (TextToSpeech) fTts.get(readAloud);
            if (oldTts != null) {
                try {
                    oldTts.setOnUtteranceProgressListener(null);
                    oldTts.shutdown();
                } catch (Throwable ignored) {
                }
            }
            TextToSpeech fallbackTts = new TextToSpeech(ctx, (TextToSpeech.OnInitListener) readAloud);
            fallbackTts.setOnUtteranceProgressListener((UtteranceProgressListener) readAloud);
            try {
                Method getRate = cls.getDeclaredMethod("getSpeechRate");
                getRate.setAccessible(true);
                float rate = (Float) getRate.invoke(readAloud);
                fallbackTts.setSpeechRate(rate);
            } catch (Throwable ignored) {
            }
            fTts.set(readAloud, fallbackTts);
            Log.i(TAG, "Samsung TTS unavailable (status=" + status + "), falling back to system TTS");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "ReadAloud fallback TTS init failed", t);
            return false;
        }
    }

    /**
     * Hook for {@code AISearchJavascriptDelegate.getDeviceInfo()}.
     * Ensures {@code package_name} always reports {@code com.sec.android.app.sbrowser} (even on
     * cloned builds) and {@code oneui_version} is {@code >= 8.5}.
     */
    public static boolean handleAiSearchGetDeviceInfo(Object delegate) {
        if (delegate == null) return false;
        try {
            ClassLoader cl = delegate.getClass().getClassLoader();
            Method isNotDomain = delegate.getClass().getDeclaredMethod("isNotAskAiDomain", String.class);
            isNotDomain.setAccessible(true);
            if (Boolean.TRUE.equals(isNotDomain.invoke(delegate, "getDeviceInfo"))) {
                return true;
            }
            Field fView = delegate.getClass().getDeclaredField("aiSearchViewInterface");
            fView.setAccessible(true);
            final Object viewIf = fView.get(delegate);
            if (viewIf == null) return false;

            Method mGetContext = viewIf.getClass().getMethod("getContext");
            Context ctx = (Context) mGetContext.invoke(viewIf);

            String country = "US";
            try {
                Class<?> cu = Class.forName("com.sec.android.app.sbrowser.common.device.CountryUtil", false, cl);
                String c = (String) cu.getMethod("getCountryIsoCode").invoke(null);
                if (c != null && !c.isEmpty()) country = c;
            } catch (Throwable ignored) {
            }

            String appVer = "31.0.2.63";
            try {
                Class<?> ds = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceSettings", false, cl);
                String v = (String) ds.getMethod("getVersionName", Context.class).invoke(null, ctx);
                if (v != null && !v.isEmpty()) appVer = v;
            } catch (Throwable ignored) {
            }

            String oneUiVer = "8.5";
            try {
                Class<?> pi = Class.forName("com.sec.sbrowser.spl.util.PlatformInfo", false, cl);
                int ver = pi.getField("ONEUI_VERSION").getInt(null);
                if (ver >= 80500) {
                    int maj = ver / 10000;
                    int min = (ver % 10000) / 100;
                    int pat = ver % 100;
                    oneUiVer = pat == 0 ? (maj + "." + min) : (maj + "." + min + "." + pat);
                }
            } catch (Throwable ignored) {
            }

            String mcc = "";
            try {
                Method mGetMcc = delegate.getClass().getDeclaredMethod("getMcc");
                mGetMcc.setAccessible(true);
                Object r = mGetMcc.invoke(delegate);
                if (r instanceof String) mcc = (String) r;
            } catch (Throwable ignored) {
            }

            String csc = "";
            try {
                Class<?> sp = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.SystemProperties", false, cl);
                Object r = sp.getMethod("getCscSalesCode").invoke(null);
                if (r instanceof String) csc = (String) r;
            } catch (Throwable ignored) {
            }

            boolean normalizeDevice = !isSamsungDevice() || Build.VERSION.SDK_INT < 34;
            final JSONObject json = new JSONObject();
            json.put("platform", "Android");
            json.put("country", country);
            json.put("app_version", appVer);
            json.put("manufacturer", normalizeDevice ? "samsung" : Build.MANUFACTURER);
            json.put("model_name", normalizeDevice ? "SM-S938B" : Build.MODEL);
            json.put("os_version", normalizeDevice ? "15" : Build.VERSION.RELEASE);
            json.put("oneui_version", oneUiVer);
            json.put("package_name", SamsungAccountBridge.getOriginalSbrowserPackageName());
            json.put("ai_version", String.valueOf(getConfigAiVersionOverride()));
            json.put("mcc", mcc);
            json.put("csc", (normalizeDevice && TextUtils.isEmpty(csc)) ? "XAA" : csc);

            final Method mLoadUrl = viewIf.getClass().getMethod("loadUrl", String.class, int.class);
            final String quotedJson = JSONObject.quote(json.toString())
                    .replace("\u2028", "\\u2028")
                    .replace("\u2029", "\\u2029");
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        mLoadUrl.invoke(
                                viewIf,
                                "javascript:FunctionInterface('handleDeviceInfoResult', " + quotedJson + ");",
                                0);
                    } catch (Throwable t) {
                        Log.w(TAG, "Failed to deliver getDeviceInfo result", t);
                    }
                }
            });
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleAiSearchGetDeviceInfo failed", t);
            return false;
        }
    }

    /**
     * Hook for {@code BrowsingAssistUtil.updateLanguagePackPreference(PreferenceScreen, Context)}.
     * Populates {@code read_articles_language_pack_title} summary when present (SBrowser 31.0.2.63
     * only populates {@code translator_language_pack_title} natively).
     */
    @SuppressWarnings("unchecked")
    public static void updateReadAloudLanguagePackPreference(Object preferenceScreen, Context context) {
        if (preferenceScreen == null || context == null) return;
        try {
            ClassLoader cl = preferenceScreen.getClass().getClassLoader();
            Method findPref = preferenceScreen.getClass().getMethod("findPreference", CharSequence.class);
            Object pref = findPref.invoke(preferenceScreen, "read_articles_language_pack_title");
            if (pref == null) return;
            Method isVisible = pref.getClass().getMethod("isVisible");
            if (Boolean.FALSE.equals(isVisible.invoke(pref))) return;

            Class<?> ttmCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.translate.TextTranslateManager",
                    false, cl);
            Object ttm = ttmCls.getMethod("getInstance").invoke(null);
            Object translator = ttmCls.getMethod("getTranslator").invoke(ttm);
            List<String> srcLangs = (List<String>) translator.getClass()
                    .getMethod("getSourceLanguageList").invoke(translator);
            if (srcLangs == null || srcLangs.isEmpty()) return;

            Class<?> lpuCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.utils.LangPackUtils",
                    false, cl);
            Object lpu = lpuCls.getMethod("getInstance").invoke(null);
            Method getDisplayName = lpuCls.getMethod("getDisplayName", String.class, boolean.class);

            List<String> names = new ArrayList<>();
            for (String code : srcLangs) {
                if (TextUtils.isEmpty(code)) continue;
                String name = (String) getDisplayName.invoke(lpu, code, true);
                if (!TextUtils.isEmpty(name)) {
                    names.add(name);
                }
            }
            if (names.isEmpty()) return;
            Collections.sort(names);

            String summaryText = TextUtils.join(", ", names);
            SpannableString spannable = new SpannableString(summaryText);
            int colorId = context.getResources().getIdentifier(
                    "color_palette_list_view_drop_down_list_text_color",
                    "color",
                    context.getPackageName());
            if (colorId != 0) {
                spannable.setSpan(
                        new ForegroundColorSpan(context.getColor(colorId)),
                        0,
                        spannable.length(),
                        0);
            }
            pref.getClass().getMethod("setSummary", CharSequence.class).invoke(pref, spannable);
        } catch (Throwable t) {
            Log.w(TAG, "updateReadAloudLanguagePackPreference failed", t);
        }
    }

    /**
     * Hook for {@code WebAssistUtil.startConsentActivity(Activity)}.
     * When using internal Samsung Account and not signed in, routes directly to OAuth2 PKCE sign-in
     * instead of Samsung System Settings.
     */
    public static boolean handleStartConsentActivity(Activity activity) {
        if (activity == null) return false;
        if (SamsungAccountBridge.shouldUseInternalAccount() && !SamsungAccountBridge.hasAccount()) {
            SamsungAccountBridge.signInSamsungAccount(activity);
            return true;
        }
        try {
            Intent intent = new Intent("com.samsung.android.settings.action.INTELLIGENCE_SERVICE_SETTINGS");
            if (intent.resolveActivity(activity.getPackageManager()) == null) {
                return true;
            }
        } catch (Throwable ignored) {
            return true;
        }
        return false;
    }

    /**
     * Hook for {@code AppInfoUtils.createAppInfo(RequestType, AppInfoCreateCallback)}.
     * When offline/logged out and creating an {@code ONDEVICE} {@code AppInfo} for translation,
     * creates a device-level {@code AppInfo} immediately without failing on Samsung Account refresh,
     * while leaving {@code CLOUD} requests (Summarize / Read Aloud) on SBrowser's normal account flow.
     */
    public static boolean tryCreateOfflineAppInfo(Object requestType, Object callback) {
        Context ctx = getAppContext();
        if (ctx == null || requestType == null || callback == null) {
            return false;
        }
        if (!"ONDEVICE".equals(String.valueOf(requestType))
                || !shouldUseLocalAiBridge(ctx) || canUseCloudAi(ctx)) {
            return false;
        }
        try {
            ClassLoader cl = SamsungAiExternalBridge.class.getClassLoader();
            Class<?> appInfoUtilsCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.common.AppInfoUtils",
                    false,
                    cl);
            Object instance = appInfoUtilsCls.getField("INSTANCE").get(null);
            Class<?> reqTypeCls = Class.forName(
                    "com.samsung.android.sdk.scs.ai.language.AppInfo$RequestType", false, cl);
            Class<?> cbCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.common.AppInfoUtils$AppInfoCreateCallback",
                    false,
                    cl);
            Method createDeviceLevel = appInfoUtilsCls.getDeclaredMethod(
                    "createDeviceLevelAppInfo", reqTypeCls, cbCls);
            createDeviceLevel.setAccessible(true);
            createDeviceLevel.invoke(instance, requestType, callback);
            Log.i(TAG, "Created offline/no-login device-level AppInfo");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "tryCreateOfflineAppInfo failed", t);
            return false;
        }
    }

    /**
     * Hook for {@code WebAssistUtil.promptUserConsentAndSamsungAccountLogin}.
     * When offline or not signed in and handled by our local AI bridge, skips Samsung Account
     * login/consent network checks and invokes {@code callback.onResult(true)} immediately.
     */
    public static boolean handleOfflineConsentBypass(
            Activity activity, boolean newValue, Object callback) {
        Context ctx = activity != null ? activity.getApplicationContext() : getAppContext();
        if (!newValue || ctx == null || !shouldUseLocalAiBridge(ctx)
                || canUseCloudAi(ctx) || isAiBlockedByEdm()) {
            return false;
        }
        ensureResolved();
        if (sAiUtilIsSupportByParentControl != null) {
            try {
                if (Boolean.FALSE.equals(sAiUtilIsSupportByParentControl.invoke(null))) {
                    return false;
                }
            } catch (Throwable ignored) {
            }
        }
        if (callback != null) {
            try {
                Method onResult = callback.getClass().getMethod("onResult", boolean.class);
                onResult.setAccessible(true);
                onResult.invoke(callback, true);
            } catch (Throwable t) {
                Log.w(TAG, "handleOfflineConsentBypass callback failed", t);
                return false;
            }
        }
        Log.i(TAG, "Offline/no-login mode: bypassing Samsung Account login/consent for Browsing Assist");
        return true;
    }

    /**
     * Hook for {@code AIUtil.isBrowsingAssistEnabledMode()}.
     * Ensures Browsing Assist remains enabled offline and without an active Samsung Account session.
     */
    public static boolean isOfflineBrowsingAssistEnabledOverride() {
        Context ctx = getAppContext();
        return ctx != null && !isAiBlockedByEdm() && shouldUseLocalAiBridge(ctx)
                && !canUseCloudAi(ctx);
    }

    /**
     * Hook for {@code WebAssistUtil.isSamsungAccountLogin()}.
     * Keeps built-in SIX Translator enabled even when no Samsung Account is signed in
     * (while {@link #hasSignedInAccount()} still checks the real account for Ask AI & Cloud SCS).
     */
    public static boolean isWebAssistAccountReadyOverride() {
        Context ctx = getAppContext();
        return ctx != null && !isAiBlockedByEdm() && shouldUseLocalAiBridge(ctx);
    }

    /**
     * Hook for {@code MainViewArtificialIntelligence.onTranslateWebpage(String)}.
     * When offline/logged out and zero offline translation sources exist (no language pack APKs,
     * no Android {@code TranslationManager} on-device pairs, and no cached translations), shows a
     * clear Toast instead of silently failing.
     */
    public static boolean handleTranslateBlockedOfflineOrLoggedOut(Object mainViewAi) {
        Context ctx = getAppContext();
        if (ctx == null || !shouldUseLocalAiBridge(ctx) || canUseCloudAi(ctx)) {
            return false;
        }
        if (SamsungAiBinderBridge.hasAnyOfflineTranslationAvailable(ctx)) {
            return false;
        }
        final boolean online = OfflineAiEngine.isNetworkAvailable(ctx);
        final String msg = online
                ? "Sign in to Samsung Account or install a language pack to translate"
                : "Offline translate requires an installed language pack or cached page";
        Log.i(TAG, "Translate unavailable (online=" + online
                + ", signedIn=" + hasSignedInAccount() + ", offlineSources=0)");
        final Context appCtx = ctx;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(appCtx, msg, Toast.LENGTH_LONG).show();
            }
        });
        return true;
    }

    /**
     * Hook for {@code SummarizeViewModel.getDefaultTargetLanguage(String)}.
     * Picks an actually available target language when {@code "en"} or {@code "es"} is unavailable
     * (e.g., offline/no-login mode with only {@code kovi} installed).
     */
    @SuppressWarnings("unchecked")
    public static String resolveSummaryDefaultTargetLanguage(Object viewModel, String sourceLanguage) {
        if (viewModel == null || TextUtils.isEmpty(sourceLanguage)
                || "Source Language".equals(sourceLanguage)) {
            return null;
        }
        try {
            List<String> targets = (List<String>) viewModel.getClass()
                    .getMethod("getTranslateTargetLanguageList", String.class)
                    .invoke(viewModel, sourceLanguage);
            List<String> available = filterAvailableTargets(targets, sourceLanguage);
            if (available.isEmpty()) {
                return null;
            }
            ClassLoader cl = viewModel.getClass().getClassLoader();
            String userPref = getSummaryUserLanguagePref(cl);
            String localeLang = getLocaleDefaultLanguageCode(cl);
            return pickBestAvailableTarget(sourceLanguage, userPref, localeLang, available);
        } catch (Throwable t) {
            Log.w(TAG, "resolveSummaryDefaultTargetLanguage failed", t);
            return null;
        }
    }

    /**
     * Hook for {@code ReadAloudTranslationHandler.getDefaultTargetLanguage(String)}.
     * Picks an actually available target language when {@code "en"} or {@code "es"} is unavailable.
     */
    @SuppressWarnings("unchecked")
    public static String resolveReadAloudDefaultTargetLanguage(Object handler, String userLang) {
        if (handler == null) {
            return null;
        }
        try {
            Class<?> cls = handler.getClass();
            Field fSrc = cls.getDeclaredField("mSourceLanguage");
            fSrc.setAccessible(true);
            String sourceLanguage = (String) fSrc.get(handler);
            if (TextUtils.isEmpty(sourceLanguage)) {
                return null;
            }
            Field fLangs = cls.getDeclaredField("mTranslationLanguages");
            fLangs.setAccessible(true);
            List<String> langs = (List<String>) fLangs.get(handler);
            List<String> available = filterAvailableTargets(langs, sourceLanguage);
            if (available.isEmpty()) {
                return null;
            }
            String localeLang = getLocaleDefaultLanguageCode(cls.getClassLoader());
            return pickBestAvailableTarget(sourceLanguage, userLang, localeLang, available);
        } catch (Throwable t) {
            Log.w(TAG, "resolveReadAloudDefaultTargetLanguage failed", t);
            return null;
        }
    }

    static List<String> filterAvailableTargets(List<String> targets, String sourceLanguage) {
        if (targets == null || targets.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<>();
        for (String t : targets) {
            if (t == null || t.trim().isEmpty()) continue;
            if (t.equals(sourceLanguage) || "Target Language".equals(t)) continue;
            if (!out.contains(t)) {
                out.add(t);
            }
        }
        return out;
    }

    static String pickBestAvailableTarget(
            String sourceLanguage, String userPref, String localeLang, List<String> available) {
        if (available == null || available.isEmpty()) {
            return null;
        }
        if (userPref != null && !userPref.isEmpty()
                && !userPref.equals(sourceLanguage) && available.contains(userPref)) {
            return userPref;
        }
        if (localeLang != null && !localeLang.isEmpty()
                && !localeLang.equals(sourceLanguage) && available.contains(localeLang)) {
            return localeLang;
        }
        if (!"en".equals(sourceLanguage) && available.contains("en")) {
            return "en";
        }
        if ("en".equals(sourceLanguage) && available.contains("es")) {
            return "es";
        }
        return available.get(0);
    }

    private static String getSummaryUserLanguagePref(ClassLoader cl) {
        try {
            Class<?> spCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.device.setting_preference.SettingPreference",
                    false, cl);
            Object sp = spCls.getMethod("getInstance").invoke(null);
            Object val = spCls.getMethod("getSummarizePopupUserLanguage").invoke(sp);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getLocaleDefaultLanguageCode(ClassLoader cl) {
        try {
            Class<?> lpuCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.utils.LangPackUtils",
                    false, cl);
            Object inst;
            try {
                Object companion = lpuCls.getField("INSTANCE").get(null);
                inst = companion.getClass().getMethod("getInstance").invoke(companion);
            } catch (Throwable ignored) {
                inst = lpuCls.getMethod("getInstance").invoke(null);
            }
            Object val = lpuCls.getMethod("getLocaleDefaultLanguageCode").invoke(inst);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // --- Optimized split-view close: reset only tabs that actually entered split view ---------

    private static final java.util.List<java.lang.ref.WeakReference<Object>> sSplitViewTabs =
            new java.util.ArrayList<>();

    /**
     * Hooked at {@code MainViewArtificialIntelligence.updateSplitSize}: records the current tab
     * that got a split-view size/offset so {@link #closeSplitView} can reset exactly those tabs.
     */
    public static void noteSplitViewTab(Object mainViewAi) {
        if (mainViewAi == null) return;
        try {
            Object tab = mainViewAi.getClass().getMethod("getCurrentTab").invoke(mainViewAi);
            if (tab == null) return;
            synchronized (sSplitViewTabs) {
                for (java.lang.ref.WeakReference<Object> ref : sSplitViewTabs) {
                    if (ref.get() == tab) return;
                }
                sSplitViewTabs.add(new java.lang.ref.WeakReference<>(tab));
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean containsIdentity(java.util.List<Object> list, Object o) {
        for (Object x : list) {
            if (x == o) return true;
        }
        return false;
    }

    /**
     * Replacement for {@code MainViewArtificialIntelligence.closeSplitView()}. The stock body
     * walks {@code getTabManager().getAllTabList()} and calls three methods on every tab, which
     * is a main-thread stall proportional to the tab count (seconds with 1000+ tabs). Only the
     * tabs that actually entered split view need resetting: the ones recorded by
     * {@link #noteSplitViewTab} plus the current tab.
     */
    public static void closeSplitView(Object mainViewAi) {
        if (mainViewAi == null) return;
        try {
            Class<?> cls = mainViewAi.getClass();
            if (cls.getMethod("getTabManager").invoke(mainViewAi) == null) return;

            java.util.List<Object> tabs = new java.util.ArrayList<>();
            synchronized (sSplitViewTabs) {
                for (java.lang.ref.WeakReference<Object> ref : sSplitViewTabs) {
                    Object t = ref.get();
                    if (t != null) tabs.add(t);
                }
                sSplitViewTabs.clear();
            }
            try {
                Object cur = cls.getMethod("getCurrentTab").invoke(mainViewAi);
                if (cur != null && !containsIdentity(tabs, cur)) tabs.add(cur);
            } catch (Throwable ignored) {
            }

            for (Object tab : tabs) {
                if (tab == null) continue;
                try {
                    tab.getClass().getMethod("setWebContentsXOffset", int.class).invoke(tab, 0);
                } catch (Throwable ignored) {
                }
                try {
                    Object t = tab.getClass().getMethod("getTab").invoke(tab);
                    if (t != null) {
                        t.getClass().getMethod("setSplitViewSize", int.class, int.class)
                                .invoke(t, 0, 0);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    Object reader = tab.getClass().getMethod("getReaderTabWhenSplitView").invoke(tab);
                    if (reader != null) {
                        reader.getClass().getMethod("setWebContentsXOffset", int.class)
                                .invoke(reader, 0);
                        reader.getClass().getMethod("setSplitViewSize", int.class, int.class)
                                .invoke(reader, 0, 0);
                        reader.getClass().getMethod("setVideoAssistantActivated", boolean.class)
                                .invoke(reader, true);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    tab.getClass().getMethod("setVideoAssistantActivated", boolean.class)
                            .invoke(tab, true);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "closeSplitView failed", t);
        }
    }
}
