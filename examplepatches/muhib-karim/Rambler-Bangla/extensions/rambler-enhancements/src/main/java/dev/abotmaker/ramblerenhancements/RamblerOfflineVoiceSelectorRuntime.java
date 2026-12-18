/*
 * Gboard 3-Way Voice Typing Selector Runtime (Rambler+ · Standard · Offline) & Offline Key Intercept.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.AbsListView;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Coordinates the 3-way selector inside Gboard's {@code Settings -> Voice typing} screen
 * ({@code dictation_type_jetson} = Rambler+, {@code dictation_type_traditional} = Standard,
 * {@code dictation_type_offline} = Offline), attaches the gear icon on Offline to launch
 * {@link RamblerEnhancementsActivity#SECTION_OFFLINE_VOICE}, and routes {@code -10042}/{@code -10217}
 * voice triggers to {@link RamblerOfflineVoiceController} when Offline mode is active.
 */
public final class RamblerOfflineVoiceSelectorRuntime {
    private static final String TAG = "RamblerOfflineVoiceSel";

    public static final String KEY_JETSON = "dictation_type_jetson";
    public static final String KEY_TRADITIONAL = "dictation_type_traditional";
    public static final String KEY_OFFLINE = "dictation_type_offline";
    public static final int VOICE_KEYCODE_START = -10042;
    public static final int VOICE_KEYCODE_AGENTIC = -10217;
    public static final int VOICE_KEYCODE_DOWN = -10224;
    public static final int VOICE_KEYCODE_UP = -10225;

    private static final WeakHashMap<Object, Boolean> WRAPPED_DELEGATES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> POLISHED_ROOTS = new WeakHashMap<>();
    private static final WeakHashMap<View, SecretTapHostState> SECRET_TAP_STATES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> ATTACHED_SECRET_TAP_HOSTS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> BASE_CONTENT_DESCS = new WeakHashMap<>();
    private static final WeakHashMap<Object, RewrittenDefEntry> REWRITTEN_VOICE_DEFS = new WeakHashMap<>();
    private static final AtomicBoolean REFRESH_MIC_POSTED = new AtomicBoolean(false);
    private static volatile WeakReference<Object> voiceIconModuleRef = new WeakReference<>(null);
    private static volatile Class<?> cachedEventClass;
    private static volatile Field cachedKeyDataArrayField;
    private static volatile Class<?> cachedKeyDataClass;
    private static volatile Field cachedKeyCodeField;

    private static final class RewrittenDefEntry {
        final int iconResId;
        final Object rewrittenDef;

        RewrittenDefEntry(int iconResId, Object rewrittenDef) {
            this.iconResId = iconResId;
            this.rewrittenDef = rewrittenDef;
        }
    }

    private static final class SecretTapHostState {
        volatile Context ctx;
        volatile WeakReference<Object> fragmentRef;
        volatile View.OnTouchListener listener;
        float downX;
        float downY;
        boolean tracking;
        long downTimeMs = Long.MIN_VALUE;
        long lastDispatchedDownTimeMs = Long.MIN_VALUE;

        SecretTapHostState(Context ctx, WeakReference<Object> fragmentRef) {
            this.ctx = ctx;
            this.fragmentRef = fragmentRef;
        }
    }

    private RamblerOfflineVoiceSelectorRuntime() {}

    /**
     * Hooked at entry of {@code VoiceIconAccessPointProviderModule.b(int)} to retain a weak handle
     * for live icon refreshes when switching modes.
     */
    public static void captureVoiceIconModule(Object module) {
        if (module != null) {
            voiceIconModuleRef = new WeakReference<>(module);
        }
    }

    /**
     * Hooked immediately after the non-null {@code AccessPointDef} guard inside
     * {@code VoiceIconAccessPointProviderModule.b(int)}.
     *
     * <p>When Offline mode is active and the mic is in an active enabled state ({@code stateMask & 0x01}),
     * returns a cloned descriptor with the crisp Hex mic drawable and {@code -10042} trigger.
     * Stock {@code SparseArray} entries remain untouched so switching back to Rambler+ or Standard
     * reverts immediately and losslessly.</p>
     */
    public static Object maybeRewriteVoiceAccessPoint(Object module, Object stockDef) {
        if (module != null) {
            voiceIconModuleRef = new WeakReference<>(module);
        }
        if (module == null || stockDef == null) {
            return stockDef;
        }
        try {
            Context ctx = extractVoiceIconContext(module);
            int stateMask = extractVoiceIconState(module);
            if (ctx == null || (stateMask & 0x01) == 0 || (stateMask & 0x1E) != 0) {
                return stockDef;
            }
            if (!RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                return stockDef;
            }
            int iconId = resolveOfflineVoiceIconResId(ctx);
            if (iconId == 0) {
                return stockDef;
            }
            synchronized (REWRITTEN_VOICE_DEFS) {
                RewrittenDefEntry cached = REWRITTEN_VOICE_DEFS.get(stockDef);
                if (cached != null && cached.iconResId == iconId && cached.rewrittenDef != null) {
                    return cached.rewrittenDef;
                }
            }
            Object rewritten = buildRewrittenVoiceAccessPoint(stockDef, iconId);
            if (rewritten != null) {
                synchronized (REWRITTEN_VOICE_DEFS) {
                    REWRITTEN_VOICE_DEFS.put(stockDef, new RewrittenDefEntry(iconId, rewritten));
                }
                return rewritten;
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed to rewrite voice icon access point", err);
        }
        return stockDef;
    }

    /**
     * Posts a live refresh on the main looper to re-publish Gboard's keyboard microphone icon
     * whenever the user switches between Rambler+, Standard, and Offline modes.
     */
    public static void refreshVoiceMicIcon() {
        Object module = voiceIconModuleRef.get();
        if (module == null) return;
        if (!REFRESH_MIC_POSTED.compareAndSet(false, true)) return;
        Runnable task = () -> {
            REFRESH_MIC_POSTED.set(false);
            Object current = voiceIconModuleRef.get();
            if (current == null) return;
            try {
                Method refresh = findMethod(current.getClass(), RamblerDynamicConfig.VOICE_ICON_REFRESH_METHOD);
                if (refresh != null && !Modifier.isStatic(refresh.getModifiers())
                        && refresh.getReturnType() == void.class) {
                    refresh.invoke(current);
                }
            } catch (Throwable err) {
                Log.w(TAG, "Failed to refresh voice mic icon", err);
            }
        };
        try {
            new Handler(Looper.getMainLooper()).post(task);
        } catch (Throwable err) {
            task.run();
        }
    }

    static int getRewrittenVoiceDefCacheSizeForTesting() {
        synchronized (REWRITTEN_VOICE_DEFS) {
            return REWRITTEN_VOICE_DEFS.size();
        }
    }

    static void resetVoiceIconStateForTesting() {
        REFRESH_MIC_POSTED.set(false);
        voiceIconModuleRef = new WeakReference<>(null);
        synchronized (REWRITTEN_VOICE_DEFS) {
            REWRITTEN_VOICE_DEFS.clear();
        }
    }

    private static Context extractVoiceIconContext(Object module) {
        if (module == null) return null;
        try {
            Field configured = findField(module.getClass(), RamblerDynamicConfig.VOICE_ICON_CONTEXT_FIELD);
            if (configured != null && !Modifier.isStatic(configured.getModifiers())
                    && Context.class.isAssignableFrom(configured.getType())) {
                Object val = configured.get(module);
                return val instanceof Context c ? c : null;
            }
            Field singleCtxField = null;
            for (Class<?> c = module.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && Context.class.isAssignableFrom(f.getType())) {
                        if (singleCtxField != null) {
                            return null;
                        }
                        singleCtxField = f;
                    }
                }
            }
            if (singleCtxField != null) {
                singleCtxField.setAccessible(true);
                Object val = singleCtxField.get(module);
                return val instanceof Context c ? c : null;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static int extractVoiceIconState(Object module) {
        if (module == null) return 0;
        try {
            Field configured = findField(module.getClass(), RamblerDynamicConfig.VOICE_ICON_STATE_FIELD);
            if (configured != null && !Modifier.isStatic(configured.getModifiers())
                    && configured.getType() == int.class) {
                return configured.getInt(module);
            }
            Field singleIntField = null;
            for (Class<?> c = module.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                        if (singleIntField != null) {
                            return 0;
                        }
                        singleIntField = f;
                    }
                }
            }
            if (singleIntField != null) {
                singleIntField.setAccessible(true);
                return singleIntField.getInt(module);
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static int resolveOfflineVoiceIconResId(Context ctx) {
        if (ctx == null) return 0;
        try {
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            if (res == null || pkg == null) return 0;
            int id = res.getIdentifier("ic_voice_offline_hex_key", "drawable", pkg);
            if (id == 0) {
                id = res.getIdentifier("ic_voice_offline_hex", "drawable", pkg);
            }
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static Object buildRewrittenVoiceAccessPoint(Object stockDef, int iconId) throws Throwable {
        Method toBuilder = findMethod(stockDef.getClass(), RamblerDynamicConfig.AP_TO_BUILDER_METHOD);
        if (toBuilder == null || Modifier.isStatic(toBuilder.getModifiers())
                || toBuilder.getReturnType() == void.class || toBuilder.getReturnType().isPrimitive()) {
            return null;
        }
        Object builder = toBuilder.invoke(stockDef);
        if (builder == null) return null;

        Method setIcon = findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_ICON_RES_METHOD, int.class);
        if (setIcon == null || Modifier.isStatic(setIcon.getModifiers())) {
            return null;
        }
        setIcon.invoke(builder, iconId);
        clearIconFieldIfPresent(builder);
        clearDownAndUpActions(builder);

        Method setPressKey = findMethod(
                builder.getClass(), RamblerDynamicConfig.AP_BUILDER_PRESS_KEY_METHOD, int.class, Object.class);
        if (setPressKey == null || Modifier.isStatic(setPressKey.getModifiers())) {
            return null;
        }
        setPressKey.invoke(builder, VOICE_KEYCODE_START, null);

        Method build = findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
        if (build == null || Modifier.isStatic(build.getModifiers())
                || build.getReturnType() == void.class || build.getReturnType().isPrimitive()) {
            return null;
        }
        return build.invoke(builder);
    }

    private static void clearIconFieldIfPresent(Object builder) {
        try {
            for (Class<?> c = builder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && Icon.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        f.set(builder, null);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void clearDownAndUpActions(Object builder) {
        if (builder == null) return;
        try {
            Field actionsField = findField(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_ACTIONS_FIELD);
            if (actionsField == null || Modifier.isStatic(actionsField.getModifiers())) {
                return;
            }
            actionsField.setAccessible(true);
            Object actionsObj = actionsField.get(builder);
            if (actionsObj == null) return;

            if (actionsObj instanceof Map<?, ?> map) {
                Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<?, ?> e = it.next();
                    if (isDownOrUpActionEntry(e.getKey(), e.getValue())) {
                        it.remove();
                    }
                }
                return;
            }

            // Guava ImmutableMap$Builder (Lwnv): Object[] entries (2 * size) + int size.
            Field entriesField = null;
            Field sizeField = null;
            Field entriesUsedField = null;
            Field duplicateField = null;
            for (Class<?> c = actionsObj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> t = f.getType();
                    if (t == Object[].class && entriesField == null) {
                        entriesField = f;
                    } else if (t == int.class && sizeField == null) {
                        sizeField = f;
                    } else if (t == boolean.class && entriesUsedField == null) {
                        entriesUsedField = f;
                    } else if (!t.isPrimitive() && !Comparator.class.isAssignableFrom(t)
                            && t != Object[].class && duplicateField == null) {
                        duplicateField = f;
                    }
                }
            }
            if (entriesField == null || sizeField == null) return;
            entriesField.setAccessible(true);
            sizeField.setAccessible(true);
            Object raw = entriesField.get(actionsObj);
            if (!(raw instanceof Object[] entries)) return;
            int size = sizeField.getInt(actionsObj);
            if (size <= 0 || entries.length < size * 2) return;

            int kept = 0;
            for (int i = 0; i < size; i++) {
                Object key = entries[2 * i];
                Object val = entries[2 * i + 1];
                if (!isDownOrUpActionEntry(key, val)) {
                    if (kept != i) {
                        entries[2 * kept] = key;
                        entries[2 * kept + 1] = val;
                    }
                    kept++;
                }
            }
            if (kept == size) return;
            for (int i = kept; i < size; i++) {
                entries[2 * i] = null;
                entries[2 * i + 1] = null;
            }
            sizeField.setInt(actionsObj, kept);
            if (entriesUsedField != null) {
                entriesUsedField.setAccessible(true);
                entriesUsedField.setBoolean(actionsObj, false);
            }
            if (duplicateField != null) {
                duplicateField.setAccessible(true);
                duplicateField.set(actionsObj, null);
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed to clear DOWN/UP actions on cloned access point builder", err);
        }
    }

    private static boolean isDownOrUpActionEntry(Object key, Object value) {
        if (key instanceof Enum<?> en) {
            String name = en.name();
            if ("DOWN".equals(name) || "UP".equals(name)) {
                return true;
            }
        } else if (key instanceof String s) {
            if ("DOWN".equals(s) || "UP".equals(s)) {
                return true;
            }
        }
        if (value instanceof Integer code) {
            int k = code;
            return k == VOICE_KEYCODE_DOWN || k == VOICE_KEYCODE_UP;
        }
        return false;
    }

    private static Context resolveRuntimeContext() {
        Context ctx = RamblerFlagRuntime.resolveContext();
        if (ctx != null) return ctx;
        ctx = extractVoiceIconContext(voiceIconModuleRef.get());
        if (ctx != null) return ctx;
        ctx = RamblerOfflineVoiceController.getActiveContext();
        if (ctx != null) return ctx;
        Context liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (liveIms == null) return null;
        Context app = liveIms.getApplicationContext();
        return app != null ? app : liveIms;
    }

    /**
     * Hooked at {@code return-void} of {@code VoiceSettingsFragment.aJ()}.
     */
    public static void afterInitializePreferences(Object fragment) {
        syncThreeWaySelectors(fragment, true);
    }

    /**
     * @deprecated {@code VoiceSettingsFragment.g()} is {@code Fragment.onDestroyView()};
     *             retained only for backward compatibility.
     */
    @Deprecated
    public static void afterSyncRadioWidgets(Object fragment) {
        syncThreeWaySelectors(fragment, false);
    }

    /**
     * Intercepts Gboard's {@code Lohe} voice event in Offline mode before Jetson/Traditional launches.
     *
     * @return {@code true} if Offline voice handled the event and stock handlers must return early.
     */
    public static boolean maybeInterceptVoiceEvent(Object event) {
        if (event == null) return false;
        try {
            Context ctx = resolveRuntimeContext();
            if (ctx == null || !RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                return false;
            }
            int keyCode = extractFirstKeyCode(event);
            return maybeInterceptVoiceKeyCodeWithContext(ctx, keyCode);
        } catch (Throwable err) {
            Log.w(TAG, "Offline voice event intercept failed", err);
            return false;
        }
    }

    private static int extractFirstKeyCode(Object event) throws Throwable {
        Class<?> evCls = event.getClass();
        Field arrField = cachedEventClass == evCls ? cachedKeyDataArrayField : null;
        if (arrField == null) {
            arrField = evCls.getField(RamblerDynamicConfig.OFFLINE_EVENT_KEYDATA_FIELD);
            cachedEventClass = evCls;
            cachedKeyDataArrayField = arrField;
        }
        Object keyDataArray = arrField.get(event);
        if (keyDataArray == null || !keyDataArray.getClass().isArray() || Array.getLength(keyDataArray) == 0) {
            return 0;
        }
        Object first = Array.get(keyDataArray, 0);
        if (first == null) return 0;
        Class<?> kdCls = first.getClass();
        Field codeField = cachedKeyDataClass == kdCls ? cachedKeyCodeField : null;
        if (codeField == null) {
            codeField = kdCls.getField(RamblerDynamicConfig.OFFLINE_KEYDATA_CODE_FIELD);
            cachedKeyDataClass = kdCls;
            cachedKeyCodeField = codeField;
        }
        return codeField.getInt(first);
    }

    /**
     * Intercepts Gboard's voice keycodes (-10042 / -10217 / -10224 / -10225) when Offline mode is selected.
     *
     * <p>Privacy fail-closed: once Offline mode is active for these keycodes, always returns
     * {@code true} even if {@link RamblerOfflineVoiceController#toggleOrStartFromMic(Context)}
     * rejects the field (e.g., password/incognito) or throws, preventing cloud fallback.
     * Release keycode {@code -10225} (UP) is consumed as {@code true} without starting a duplicate session.</p>
     *
     * @return {@code true} if Offline voice handled/blocked the trigger and stock voice IME must abort.
     */
    public static boolean maybeInterceptVoiceKeyCode(int keyCode) {
        if (!isInterceptedVoiceKeyCode(keyCode)) {
            return false;
        }
        return maybeInterceptVoiceKeyCodeWithContext(resolveRuntimeContext(), keyCode);
    }

    private static boolean isInterceptedVoiceKeyCode(int keyCode) {
        return keyCode == VOICE_KEYCODE_START
                || keyCode == VOICE_KEYCODE_AGENTIC
                || keyCode == VOICE_KEYCODE_DOWN
                || keyCode == VOICE_KEYCODE_UP;
    }

    private static boolean maybeInterceptVoiceKeyCodeWithContext(Context ctx, int keyCode) {
        if (!isInterceptedVoiceKeyCode(keyCode)) {
            return false;
        }
        boolean offlineActive = false;
        try {
            if (ctx == null || !RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                return false;
            }
            offlineActive = true;
            if (keyCode == VOICE_KEYCODE_UP) {
                return true;
            }
            RamblerOfflineVoiceController.toggleOrStartFromMic(ctx);
            return true;
        } catch (Throwable err) {
            Log.w(TAG, "Offline voice keycode intercept failed", err);
            return offlineActive;
        }
    }

    /**
     * Extracts finalized dictation text from Gboard's {@code Laaru} recognition payload.
     *
     * <p>In real Gboard {@code 18.5.4}, each {@code Laary} token carries {@code d:Z} ({@code finalized})
     * and {@code e:Z} ({@code voiceEdit} result flag, {@code false} for normal streaming dictation).
     * For test compatibility, legacy tokens without a finalized boolean field fall back to treating
     * {@link RamblerDynamicConfig#LATIN_IME_TOKEN_PARTIAL_FIELD} ({@code e}) as interim-when-true.</p>
     */
    public static String extractFinalVoiceTextFromLaaru(Object laaru) {
        if (laaru == null) return null;
        try {
            Field listField = findField(laaru.getClass(), RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD);
            if (listField == null) return null;
            Object rawList = listField.get(laaru);
            if (!(rawList instanceof List<?> tokens) || tokens.isEmpty()) return null;

            StringBuilder sb = new StringBuilder();
            for (Object tok : tokens) {
                if (tok == null) continue;
                Class<?> tokCls = tok.getClass();
                Field finalField = findField(tokCls, RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD);
                if (finalField != null && finalField.getType() == boolean.class) {
                    if (!finalField.getBoolean(tok)) {
                        return null;
                    }
                } else {
                    Field partialField = findField(tokCls, RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD);
                    if (partialField != null && partialField.getType() == boolean.class
                            && partialField.getBoolean(tok)) {
                        return null;
                    }
                }
                Field textField = findField(tokCls, RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD);
                if (textField == null) continue;
                Object text = textField.get(tok);
                if (text != null) {
                    sb.append(text);
                }
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable err) {
            Log.w(TAG, "Failed to extract final voice text from Laaru", err);
            return null;
        }
    }

    public static void syncThreeWaySelectors(Object fragment, boolean wrapListeners) {
        if (fragment == null) return;
        try {
            Context fragCtx = extractFragmentContext(fragment);

            Object jetson = findPreferenceByKeyOrRes(fragment, fragCtx, KEY_JETSON);
            Object traditional = findPreferenceByKeyOrRes(fragment, fragCtx, KEY_TRADITIONAL);
            Object offline = findPreferenceByKeyOrRes(fragment, fragCtx, KEY_OFFLINE);
            if (offline == null) return;

            Context prefCtx = extractPreferenceContext(offline, jetson, traditional);
            final Context ctx = fragCtx != null ? fragCtx : prefCtx;
            if (ctx == null) return;
            final Context uiCtx = prefCtx != null ? prefCtx : ctx;

            // Keep all 3 rows consistent: tapping the row selects in-place without pushing a sub-fragment;
            // each row's gear icon opens its settings screen.
            clearPreferenceFragment(jetson);
            clearPreferenceFragment(traditional);

            if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
                String rawMode = RamblerEnhancementsSettings.readRawVoiceTypingModeOrNull(ctx);
                if (rawMode != null) {
                    String trimmedRaw = rawMode.trim().toLowerCase(java.util.Locale.US);
                    if (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(trimmedRaw)
                            || "hex".equals(trimmedRaw)) {
                        RamblerEnhancementsSettings.writeVoiceTypingMode(
                                ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
                    }
                }
                if (RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx)) {
                    applyExclusiveCheckedState(jetson, traditional, offline,
                            RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
                } else {
                    setTwoStateChecked(offline, false);
                }
                disableOfflinePreferenceComingSoon(offline);
            } else {
                setPreferenceEnabled(offline, true);
                if (RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                    applyExclusiveCheckedState(jetson, traditional, offline,
                            RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
                } else if (RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx)) {
                    applyExclusiveCheckedState(jetson, traditional, offline,
                            RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
                } else {
                    // Fresh install: preserve stock VoiceSettingsFragment.aJ() state on Rambler+ / Standard.
                    setTwoStateChecked(offline, false);
                }
                updateOfflineSummary(ctx, offline);
            }

            if (wrapListeners) {
                wrapSelectorListener(jetson, () -> onModeSelected(
                        fragment, uiCtx, ctx, jetson, traditional, offline,
                        RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
                wrapSelectorListener(traditional, () -> onModeSelected(
                        fragment, uiCtx, ctx, jetson, traditional, offline,
                        RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
                wrapGearClickListener(fragment, uiCtx, ctx, jetson, jetson, traditional, offline,
                        RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
                wrapGearClickListener(fragment, uiCtx, ctx, traditional, jetson, traditional, offline,
                        RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
                if (RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
                    installOfflineSelectorAndGear(fragment, uiCtx, ctx, jetson, traditional, offline);
                }
            }

            scheduleVoiceSettingsA11yPolish(fragment, uiCtx);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to sync 3-way voice selectors", err);
        }
    }

    private static void onModeSelected(
            Object fragment, Context uiCtx, Context ctx,
            Object jetson, Object traditional, Object offline, String newMode) {
        RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, newMode);
        applyExclusiveCheckedState(jetson, traditional, offline, newMode);
        updateOfflineSummary(ctx, offline);
        refreshVoiceMicIcon();
        RamblerVoiceTranslateRuntime.notifySettingsChanged();
        scheduleVoiceSettingsA11yPolish(fragment, uiCtx);
    }

    static void applyExclusiveCheckedState(Object jetson, Object traditional, Object offline, String mode) {
        if (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(mode)) {
            setTwoStateChecked(jetson, false);
            setTwoStateChecked(traditional, false);
            setTwoStateChecked(offline, true);
        } else if (RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(mode)) {
            setTwoStateChecked(jetson, false);
            setTwoStateChecked(traditional, true);
            setTwoStateChecked(offline, false);
        } else {
            setTwoStateChecked(jetson, true);
            setTwoStateChecked(traditional, false);
            setTwoStateChecked(offline, false);
        }
    }

    private static void updateOfflineSummary(Context ctx, Object offlinePref) {
        if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            setPreferenceSummary(offlinePref, "Coming soon \u2014 on-device voice typing");
            return;
        }
        try {
            HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(ctx);
            String tStatus = RamblerVoiceTranslateSettings.snapshot(ctx).enabled
                    ? (" \u00B7 " + RamblerVoiceTranslateSettings.formatCompactBadge(ctx))
                    : "";
            String summary = "On-device Hex \u00D7 Humming \u00D7 Shobdo \u00B7 "
                    + HexOfflineSettings.displayStyleName(hex.style) + tStatus;
            setPreferenceSummary(offlinePref, summary);
        } catch (Throwable ignored) {}
    }

    private static void setPreferenceSummary(Object pref, CharSequence summary) {
        if (pref == null) return;
        try {
            Method setSummary = findMethod(
                    pref.getClass(), RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, CharSequence.class);
            if (setSummary == null) {
                setSummary = findMethod(pref.getClass(), "setSummary", CharSequence.class);
            }
            if (setSummary != null) {
                setSummary.invoke(pref, summary);
            }
        } catch (Throwable ignored) {}
    }

    private static void setPreferenceEnabled(Object pref, boolean enabled) {
        if (pref == null) return;
        try {
            Method setEn = findMethod(
                    pref.getClass(), RamblerDynamicConfig.PREF_SET_ENABLED_METHOD, boolean.class);
            if (setEn == null) {
                setEn = findMethod(pref.getClass(), "setEnabled", boolean.class);
            }
            if (setEn != null) {
                setEn.invoke(pref, enabled);
            }
        } catch (Throwable ignored) {}
    }

    private static void disableOfflinePreferenceComingSoon(Object offline) {
        if (offline == null) return;
        setTwoStateChecked(offline, false);
        try {
            Field listenerField = findSingleAbstractVoidField(offline);
            if (listenerField != null) {
                listenerField.setAccessible(true);
                listenerField.set(offline, null);
            }
        } catch (Throwable ignored) {}
        try {
            Method setClick = findMethodByParamCountAndInterface(offline.getClass(), "setOnPreferenceClickListener");
            if (setClick != null) {
                setClick.invoke(offline, (Object) null);
            }
        } catch (Throwable ignored) {}
        try {
            Method an = findMethod(
                    offline.getClass(), RamblerDynamicConfig.SELECTOR_EXTRA_CLICK_METHOD, View.OnClickListener.class);
            if (an == null) {
                an = findMethod(offline.getClass(), "setExtraWidgetOnClickListener", View.OnClickListener.class);
            }
            if (an != null) {
                an.invoke(offline, (Object) null);
            } else {
                Field gearField = findGearClickListenerField(offline);
                if (gearField != null) gearField.set(offline, null);
            }
        } catch (Throwable ignored) {}
        setPreferenceSummary(offline, "Coming soon \u2014 on-device voice typing");
        setPreferenceEnabled(offline, false);
    }

    private static void installOfflineSelectorAndGear(
            Object fragment, Context uiCtx, Context ctx,
            Object jetson, Object traditional, Object offline) {
        // Wire click selection callback on Offline's SelectorWithWidgetPreference SAM listener field
        Field listenerField = findSingleAbstractVoidField(offline);
        if (listenerField != null) {
            try {
                listenerField.setAccessible(true);
                Object current = listenerField.get(offline);
                boolean alreadyInstalled;
                synchronized (WRAPPED_DELEGATES) {
                    alreadyInstalled = current != null && WRAPPED_DELEGATES.containsKey(current);
                }
                if (!alreadyInstalled) {
                    Class<?> iface = listenerField.getType();
                    Object proxy = Proxy.newProxyInstance(
                            iface.getClassLoader(),
                            new Class<?>[]{iface},
                            (p, m, args) -> {
                                if (m.getDeclaringClass() == Object.class) {
                                    return handleProxyObjectMethod(p, m, args);
                                }
                                onModeSelected(fragment, uiCtx, ctx, jetson, traditional, offline,
                                        RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
                                return null;
                            });
                    synchronized (WRAPPED_DELEGATES) {
                        WRAPPED_DELEGATES.put(proxy, Boolean.TRUE);
                    }
                    listenerField.set(offline, proxy);
                }
            } catch (Throwable err) {
                Log.w(TAG, "Failed to install Offline selector listener", err);
            }
        }

        // Attach AndroidX Preference click fallback as defense-in-depth
        try {
            Method setClick = findMethodByParamCountAndInterface(offline.getClass(), "setOnPreferenceClickListener");
            if (setClick != null) {
                Class<?> clickIface = setClick.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        clickIface.getClassLoader(),
                        new Class<?>[]{clickIface},
                        (p, m, args) -> {
                            if (m.getDeclaringClass() == Object.class) {
                                return handleProxyObjectMethod(p, m, args);
                            }
                            onModeSelected(fragment, uiCtx, ctx, jetson, traditional, offline,
                                    RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
                            return Boolean.TRUE;
                        });
                setClick.invoke(offline, proxy);
            }
        } catch (Throwable ignored) {}

        // Wire gear icon (CustomSelectorWithWidgetPreference.an(View.OnClickListener)) to launch Offline Studio
        try {
            Field gearField = findGearClickListenerField(offline);
            Object currentGear = gearField != null ? gearField.get(offline) : null;
            boolean gearAlreadyInstalled;
            synchronized (WRAPPED_DELEGATES) {
                gearAlreadyInstalled = currentGear != null && WRAPPED_DELEGATES.containsKey(currentGear);
            }
            if (!gearAlreadyInstalled) {
                Context launchCtx = uiCtx != null ? uiCtx : ctx;
                View.OnClickListener gearClick = v -> {
                    Intent intent = new Intent(launchCtx, RamblerEnhancementsActivity.class)
                            .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                                    RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    try { launchCtx.startActivity(intent); } catch (Throwable ignored) {}
                };
                synchronized (WRAPPED_DELEGATES) {
                    WRAPPED_DELEGATES.put(gearClick, Boolean.TRUE);
                }
                Method an = findMethod(
                        offline.getClass(), RamblerDynamicConfig.SELECTOR_EXTRA_CLICK_METHOD, View.OnClickListener.class);
                if (an == null) {
                    an = findMethod(offline.getClass(), "setExtraWidgetOnClickListener", View.OnClickListener.class);
                }
                if (an != null) {
                    an.invoke(offline, gearClick);
                } else if (gearField != null) {
                    gearField.set(offline, gearClick);
                }
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed to wire Offline gear icon", err);
        }
    }

    private static void wrapSelectorListener(Object pref, Runnable afterStockClick) {
        if (pref == null) return;
        Field listenerField = findSingleAbstractVoidField(pref);
        if (listenerField == null) return;
        try {
            listenerField.setAccessible(true);
            Object current = listenerField.get(pref);
            synchronized (WRAPPED_DELEGATES) {
                if (current != null && WRAPPED_DELEGATES.containsKey(current)) {
                    return; // Already wrapped
                }
            }
            Class<?> iface = listenerField.getType();
            Object original = current;
            Object proxy = Proxy.newProxyInstance(
                    iface.getClassLoader(),
                    new Class<?>[]{iface},
                    (p, m, args) -> {
                        if (m.getDeclaringClass() == Object.class) {
                            return handleProxyObjectMethod(p, m, args);
                        }
                        if (original != null) {
                            m.invoke(original, args);
                        }
                        afterStockClick.run();
                        return null;
                    });
            synchronized (WRAPPED_DELEGATES) {
                WRAPPED_DELEGATES.put(proxy, Boolean.TRUE);
            }
            listenerField.set(pref, proxy);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to wrap stock selector listener", err);
        }
    }

    private static void wrapGearClickListener(
            Object fragment, Context uiCtx, Context ctx, Object pref,
            Object jetson, Object traditional, Object offline, String targetMode) {
        if (pref == null) return;
        Field gearField = findGearClickListenerField(pref);
        if (gearField == null) return;
        try {
            gearField.setAccessible(true);
            Object current = gearField.get(pref);
            if (!(current instanceof View.OnClickListener existing)) return;
            synchronized (WRAPPED_DELEGATES) {
                if (WRAPPED_DELEGATES.containsKey(existing)) {
                    return;
                }
            }
            View.OnClickListener wrapper = v -> {
                onModeSelected(fragment, uiCtx, ctx, jetson, traditional, offline, targetMode);
                existing.onClick(v);
            };
            synchronized (WRAPPED_DELEGATES) {
                WRAPPED_DELEGATES.put(wrapper, Boolean.TRUE);
            }
            gearField.set(pref, wrapper);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to wrap stock gear click listener", err);
        }
    }

    private static Object handleProxyObjectMethod(Object proxy, Method method, Object[] args) {
        String name = method.getName();
        if ("hashCode".equals(name) && method.getParameterCount() == 0) {
            return System.identityHashCode(proxy);
        }
        if ("equals".equals(name) && method.getParameterCount() == 1) {
            return args != null && args.length == 1 && proxy == args[0];
        }
        if ("toString".equals(name) && method.getParameterCount() == 0) {
            return proxy.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(proxy));
        }
        return null;
    }

    private static Field findSingleAbstractVoidField(Object target) {
        if (target == null) return null;
        Field preferred = findField(target.getClass(), RamblerDynamicConfig.SELECTOR_LISTENER_FIELD);
        if (preferred != null && !Modifier.isStatic(preferred.getModifiers())
                && isZeroArgVoidSelectorInterface(preferred.getType())) {
            preferred.setAccessible(true);
            return preferred;
        }
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && isZeroArgVoidSelectorInterface(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    private static boolean isZeroArgVoidSelectorInterface(Class<?> ft) {
        if (ft == null || !ft.isInterface() || View.OnClickListener.class.isAssignableFrom(ft)) {
            return false;
        }
        Method[] methods = ft.getDeclaredMethods();
        return methods.length == 1
                && methods[0].getReturnType() == void.class
                && methods[0].getParameterCount() == 0;
    }

    private static Field findGearClickListenerField(Object target) {
        if (target == null) return null;
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            if ("androidx.preference.Preference".equals(c.getName())) {
                break;
            }
            for (Field f : c.getDeclaredFields()) {
                int mods = f.getModifiers();
                if (!Modifier.isStatic(mods) && !Modifier.isFinal(mods)
                        && View.OnClickListener.class.equals(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    private static void clearPreferenceFragment(Object pref) {
        if (pref == null) return;
        try {
            Field f = findStringField(pref.getClass(), RamblerDynamicConfig.PREF_FRAGMENT_FIELD);
            if (f == null) f = findStringField(pref.getClass(), "mFragment");
            if (f != null) f.set(pref, null);
        } catch (Throwable ignored) {}
    }

    private static Field findStringField(Class<?> owner, String name) {
        Field f = findField(owner, name);
        if (f != null && !Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) {
            f.setAccessible(true);
            return f;
        }
        return null;
    }

    private static Field findField(Class<?> owner, String name) {
        if (owner == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static void setTwoStateChecked(Object pref, boolean checked) {
        if (pref == null) return;
        try {
            Method m = findMethod(
                    pref.getClass(), RamblerDynamicConfig.TWO_STATE_SET_CHECKED_METHOD, boolean.class);
            if (m == null) m = findMethod(pref.getClass(), "setChecked", boolean.class);
            if (m != null) m.invoke(pref, checked);
        } catch (Throwable ignored) {}
    }

    private static Object findPreferenceByKeyOrRes(Object fragment, Context ctx, String key) {
        try {
            int resId = 0;
            try {
                resId = ctx != null ? ctx.getResources().getIdentifier(key, "string", ctx.getPackageName()) : 0;
            } catch (Throwable ignored) {}
            String resolvedKey = resId != 0 ? ctx.getString(resId) : null;

            Method dynFind = findMethod(
                    fragment.getClass(), RamblerDynamicConfig.PREF_FRAG_FIND_PREFERENCE_METHOD, CharSequence.class);
            if (dynFind != null && dynFind.getReturnType() != void.class && !dynFind.getReturnType().isPrimitive()) {
                Object found = dynFind.invoke(fragment, key);
                if (found != null) return found;
                if (resolvedKey != null && !resolvedKey.equals(key)) {
                    found = dynFind.invoke(fragment, resolvedKey);
                    if (found != null) return found;
                }
            }

            // Try CommonPreferenceFragment.aW(int resId) when string key exists in Gboard resources
            if (resId != 0) {
                Method aW = findMethod(fragment.getClass(), "aW", int.class);
                if (aW != null && aW.getReturnType() != void.class && !aW.getReturnType().isPrimitive()) {
                    Object found = aW.invoke(fragment, resId);
                    if (found != null) return found;
                }
            }

            Method findPref = findMethod(fragment.getClass(), "findPreference", CharSequence.class);
            if (findPref != null && findPref.getReturnType() != void.class && !findPref.getReturnType().isPrimitive()) {
                Object found = findPref.invoke(fragment, key);
                if (found != null) return found;
                if (resolvedKey != null && !resolvedKey.equals(key)) {
                    found = findPref.invoke(fragment, resolvedKey);
                    if (found != null) return found;
                }
            }

            Method getScreen = findMethod(fragment.getClass(), "getPreferenceScreen");
            if (getScreen != null) {
                Object screen = getScreen.invoke(fragment);
                String lookupB = resolvedKey != null ? resolvedKey : key;
                Object found = findInPreferenceGroup(screen, lookupB, key);
                if (found != null) return found;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object findInPreferenceGroup(Object group, String keyA, String keyB) {
        if (group == null) return null;
        try {
            Method getKey = findMethod(group.getClass(), "getKey");
            if (getKey != null) {
                Object k = getKey.invoke(group);
                if (keyA.equals(k) || keyB.equals(k)) return group;
            }
            Method countM = findMethod(group.getClass(), "getPreferenceCount");
            Method getM = findMethod(group.getClass(), "getPreference", int.class);
            if (countM == null || getM == null) return null;
            int n = (int) countM.invoke(group);
            for (int i = 0; i < n; i++) {
                Object child = getM.invoke(group, i);
                Object hit = findInPreferenceGroup(child, keyA, keyB);
                if (hit != null) return hit;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Context extractFragmentContext(Object fragment) {
        if (fragment != null) {
            try {
                Method getContext = findMethod(fragment.getClass(), "getContext");
                if (getContext != null) {
                    Object ctx = getContext.invoke(fragment);
                    if (ctx instanceof Context c) return c;
                }
                Method requireContext = findMethod(fragment.getClass(), "requireContext");
                if (requireContext != null) {
                    Object ctx = requireContext.invoke(fragment);
                    if (ctx instanceof Context c) return c;
                }
                // R8 obfuscates androidx.fragment.app.Fragment.getContext()/requireContext() (e.g. w()/x()).
                for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if (!Modifier.isStatic(m.getModifiers())
                                && m.getParameterCount() == 0
                                && m.getReturnType() == Context.class) {
                            try {
                                m.setAccessible(true);
                                Object ctx = m.invoke(fragment);
                                if (ctx instanceof Context ctxObj) return ctxObj;
                            } catch (Throwable ignored) {}
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return RamblerFlagRuntime.resolveContext();
    }

    private static Context extractPreferenceContext(Object... prefs) {
        for (Object pref : prefs) {
            if (pref == null) continue;
            Field ctxField = findField(pref.getClass(), RamblerDynamicConfig.PREF_CONTEXT_FIELD);
            if (ctxField != null && !Modifier.isStatic(ctxField.getModifiers())
                    && Context.class.isAssignableFrom(ctxField.getType())) {
                try {
                    Object val = ctxField.get(pref);
                    if (val instanceof Context c) return c;
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    static void scheduleVoiceSettingsA11yPolish(Object fragment, Context ctx) {
        try {
            View rootView = resolveFragmentRootView(fragment, ctx);
            if (rootView == null) return;
            Context effectiveCtx = ctx != null ? ctx : rootView.getContext();
            WeakReference<Object> fragRef = new WeakReference<>(fragment);
            attachSecretTapListenersIfLocked(rootView, effectiveCtx, fragRef);
            rootView.post(() -> polishVoiceSettingsViewTree(rootView, effectiveCtx, fragRef));

            boolean attachListener;
            synchronized (POLISHED_ROOTS) {
                attachListener = !POLISHED_ROOTS.containsKey(rootView);
                if (attachListener) {
                    POLISHED_ROOTS.put(rootView, Boolean.TRUE);
                }
            }
            if (attachListener) {
                ViewTreeObserver vto = rootView.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(
                            () -> polishVoiceSettingsViewTree(rootView, effectiveCtx, fragRef));
                }
            }
        } catch (Throwable ignored) {}
    }

    static void polishVoiceSettingsViewTree(View root, Context ctx) {
        polishVoiceSettingsViewTree(root, ctx, null);
    }

    private static void polishVoiceSettingsViewTree(
            View root, Context ctx, WeakReference<Object> fragRef) {
        if (root == null) return;
        try {
            Context effectiveCtx = ctx != null ? ctx : root.getContext();
            polishSubtree(root, effectiveCtx);
            attachSecretTapListenersIfLocked(root, effectiveCtx, fragRef);
        } catch (Throwable ignored) {}
    }

    private static void attachSecretTapListenersIfLocked(
            View rootView, Context ctx, WeakReference<Object> fragRef) {
        if (rootView == null || ctx == null
                || RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            return;
        }
        SecretTapHostState state;
        synchronized (SECRET_TAP_STATES) {
            state = SECRET_TAP_STATES.get(rootView);
            if (state == null) {
                state = new SecretTapHostState(ctx, fragRef);
                SECRET_TAP_STATES.put(rootView, state);
            } else {
                state.ctx = ctx;
                if (fragRef != null && fragRef.get() != null) {
                    state.fragmentRef = fragRef;
                }
            }
            if (state.listener == null) {
                state.listener = createSecretTapTouchListener(rootView, state);
            }
        }

        if (rootView instanceof ViewGroup) {
            attachSecretTapHostListenerOnce(rootView, state.listener);
        }
        View disabledRow = findDisabledOfflineRow(rootView);
        if (disabledRow != null && disabledRow.getParent() instanceof View parentView
                && parentView != rootView) {
            attachSecretTapHostListenerOnce(parentView, state.listener);
        }
    }

    private static void attachSecretTapHostListenerOnce(View host, View.OnTouchListener listener) {
        if (host == null || listener == null) return;
        synchronized (ATTACHED_SECRET_TAP_HOSTS) {
            if (ATTACHED_SECRET_TAP_HOSTS.containsKey(host)) {
                return;
            }
            ATTACHED_SECRET_TAP_HOSTS.put(host, Boolean.TRUE);
        }
        host.setOnTouchListener(listener);
    }

    private static View.OnTouchListener createSecretTapTouchListener(
            View rootView, SecretTapHostState state) {
        return (v, ev) -> {
            Context effectiveCtx = state.ctx != null ? state.ctx : v.getContext();
            if (ev == null
                    || RamblerEnhancementsSettings.isOfflineVoiceAvailable(effectiveCtx)
                    || !RamblerEnhancementsSettings.isAndroidDeveloperOptionsEnabled(effectiveCtx)) {
                state.tracking = false;
                return false;
            }
            View disabledRow = findDisabledOfflineRow(rootView);
            if (disabledRow == null) {
                state.tracking = false;
                return false;
            }
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (state.lastDispatchedDownTimeMs == ev.getDownTime()) {
                    return false;
                }
                Rect bounds = new Rect();
                disabledRow.getDrawingRect(bounds);
                if (v instanceof ViewGroup vg) {
                    try {
                        vg.offsetDescendantRectToMyCoords(disabledRow, bounds);
                    } catch (IllegalArgumentException notDescendant) {
                        state.tracking = false;
                        return false;
                    }
                }
                int x = Math.round(ev.getX());
                int y = Math.round(ev.getY());
                if (!bounds.contains(x, y)) {
                    state.tracking = false;
                    return false;
                }
                state.downX = ev.getX();
                state.downY = ev.getY();
                state.downTimeMs = ev.getDownTime();
                state.lastDispatchedDownTimeMs = ev.getDownTime();
                state.tracking = true;
                return !isScrollableHost(v);
            }
            if (!state.tracking || ev.getDownTime() != state.downTimeMs) {
                return false;
            }
            int touchSlop = ViewConfiguration.get(effectiveCtx).getScaledTouchSlop();
            if (action == MotionEvent.ACTION_MOVE) {
                if (Math.abs(ev.getX() - state.downX) > touchSlop
                        || Math.abs(ev.getY() - state.downY) > touchSlop) {
                    state.tracking = false;
                }
                return !isScrollableHost(v) && state.tracking;
            }
            if (action == MotionEvent.ACTION_UP) {
                boolean isTap = Math.abs(ev.getX() - state.downX) <= touchSlop
                        && Math.abs(ev.getY() - state.downY) <= touchSlop;
                state.tracking = false;
                if (isTap) {
                    WeakReference<Object> currentFragRef = state.fragmentRef;
                    RamblerOfflineDevUnlockHelper.handleSecretTap(effectiveCtx, () -> {
                        Object frag = currentFragRef != null ? currentFragRef.get() : null;
                        if (frag != null) {
                            syncThreeWaySelectors(frag, true);
                        }
                    });
                }
                return false;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                state.tracking = false;
            }
            return false;
        };
    }

    private static boolean isScrollableHost(View view) {
        if (view == null) return false;
        if (view instanceof ScrollView || view instanceof AbsListView) {
            return true;
        }
        String name = view.getClass().getName();
        return name.contains("RecyclerView")
                || name.contains("NestedScrollView")
                || view.canScrollVertically(1)
                || view.canScrollVertically(-1);
    }

    static View findDisabledOfflineRow(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View hit = findDisabledOfflineRow(vg.getChildAt(i));
                if (hit != null) return hit;
            }
            return isDisabledOfflinePreferenceRow(vg) ? vg : null;
        }
        return null;
    }

    private static boolean isDisabledOfflinePreferenceRow(ViewGroup row) {
        View titleById = row.findViewById(android.R.id.title);
        boolean hasOfflineTitle = false;
        if (titleById instanceof TextView tv && tv.getVisibility() == View.VISIBLE
                && !TextUtils.isEmpty(tv.getText())
                && "offline".equalsIgnoreCase(tv.getText().toString().trim())) {
            hasOfflineTitle = true;
        } else {
            hasOfflineTitle = hasExactVisibleText(row, "Offline");
        }
        if (!hasOfflineTitle) return false;
        if (hasExactVisibleText(row, "Rambler+") || hasExactVisibleText(row, "Standard")) {
            return false;
        }
        return !row.isEnabled() || hasDisabledDescendant(row) || containsTextFragment(row, "Coming soon");
    }

    private static boolean hasExactVisibleText(View view, String expected) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof TextView tv && !TextUtils.isEmpty(tv.getText())
                && expected.equalsIgnoreCase(tv.getText().toString().trim())) {
            return true;
        }
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (hasExactVisibleText(vg.getChildAt(i), expected)) return true;
            }
        }
        return false;
    }

    private static boolean hasDisabledDescendant(View view) {
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = vg.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (!child.isEnabled() || hasDisabledDescendant(child)) return true;
            }
        }
        return false;
    }

    private static boolean containsTextFragment(View view, String needle) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof TextView tv && !TextUtils.isEmpty(tv.getText())
                && tv.getText().toString().contains(needle)) {
            return true;
        }
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (containsTextFragment(vg.getChildAt(i), needle)) return true;
            }
        }
        return false;
    }

    private static void polishSubtree(View view, Context ctx) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (isSwitchControl(view)) {
            polishSwitchControl(view);
        } else if (view instanceof RadioButton rb) {
            polishRadioRow(rb, ctx);
        }
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                polishSubtree(vg.getChildAt(i), ctx);
            }
        }
    }

    private static boolean isSwitchControl(View view) {
        return view instanceof Switch
                || (view.getId() == android.R.id.switch_widget && view instanceof CompoundButton);
    }

    private static String getOrRecordBaseContentDescription(View view) {
        if (view == null) return "";
        synchronized (BASE_CONTENT_DESCS) {
            if (!BASE_CONTENT_DESCS.containsKey(view)) {
                CharSequence desc = view.getContentDescription();
                String base = desc == null ? "" : desc.toString().trim();
                BASE_CONTENT_DESCS.put(view, base);
                return base;
            }
            String existing = BASE_CONTENT_DESCS.get(view);
            return existing != null ? existing : "";
        }
    }

    private static void polishSwitchControl(View sw) {
        String baseDesc = getOrRecordBaseContentDescription(sw);
        CharSequence text = (sw instanceof TextView tv) ? tv.getText() : null;
        if (!TextUtils.isEmpty(baseDesc) || !TextUtils.isEmpty(text)) return;

        boolean hasClickableParent = false;
        ViewParent p = sw.getParent();
        for (int depth = 0; depth < 2 && p instanceof ViewGroup vg; depth++, p = p.getParent()) {
            if (vg.isClickable()) {
                hasClickableParent = true;
                break;
            }
        }

        String siblingText = findSiblingTextInAncestors(sw);
        if (!TextUtils.isEmpty(siblingText) && !TextUtils.equals(sw.getContentDescription(), siblingText)) {
            sw.setContentDescription(siblingText);
        }
        if (hasClickableParent) {
            if (sw.isClickable()) sw.setClickable(false);
            if (sw.isFocusable()) sw.setFocusable(false);
            if (sw.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) {
                sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
        }
    }

    private static String findSiblingTextInAncestors(View target) {
        ViewParent p = target.getParent();
        for (int depth = 0; depth < 2 && p instanceof ViewGroup vg; depth++, p = p.getParent()) {
            String found = findFirstVisibleText(vg, target);
            if (!TextUtils.isEmpty(found)) return found;
        }
        return null;
    }

    private static String findFirstVisibleText(View view, View exclude) {
        if (view == null || view == exclude || view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView tv && !(view instanceof CompoundButton)) {
            CharSequence t = tv.getText();
            if (!TextUtils.isEmpty(t)) {
                String trimmed = t.toString().trim();
                if (!trimmed.isEmpty()) return trimmed;
            }
        }
        if (view instanceof ViewGroup vg) {
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                String hit = findFirstVisibleText(vg.getChildAt(i), exclude);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static void polishRadioRow(RadioButton rb, Context ctx) {
        ViewGroup rowRoot = null;
        String titleText = null;
        ViewParent p = rb.getParent();
        for (int depth = 0; depth < 4 && p instanceof ViewGroup vg; depth++, p = p.getParent()) {
            if (vg.isClickable()) {
                View titleView = vg.findViewById(android.R.id.title);
                if (titleView instanceof TextView tv && !TextUtils.isEmpty(tv.getText())) {
                    rowRoot = vg;
                    titleText = tv.getText().toString().trim();
                    break;
                }
            }
        }
        if (rowRoot == null || TextUtils.isEmpty(titleText)) return;

        if (!rb.isEnabled()) {
            if (rb.isClickable()) rb.setClickable(false);
            if (rb.isFocusable()) rb.setFocusable(false);
            if (rb.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) {
                rb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            return;
        }

        if (!TextUtils.equals(rowRoot.getContentDescription(), titleText)) {
            rowRoot.setContentDescription(titleText);
        }

        if (rb.isClickable()) rb.setClickable(false);
        if (rb.isFocusable()) rb.setFocusable(false);
        if (rb.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) {
            rb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        int minW = dpToPx(ctx, 48);
        polishGearButtonsInRow(rowRoot, titleText, minW);
    }

    private static void polishGearButtonsInRow(ViewGroup container, String titleText, int minW) {
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = container.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child.isClickable() && !(child instanceof RadioButton)) {
                String baseDesc = getOrRecordBaseContentDescription(child);
                if (!TextUtils.isEmpty(baseDesc)) {
                    if (child.getMinimumWidth() < minW) {
                        child.setMinimumWidth(minW);
                    }
                    String combined = baseDesc.contains(titleText) ? baseDesc : (titleText + " " + baseDesc);
                    if (!TextUtils.equals(child.getContentDescription(), combined)) {
                        child.setContentDescription(combined);
                    }
                }
            }
            if (child instanceof ViewGroup childGroup) {
                polishGearButtonsInRow(childGroup, titleText, minW);
            }
        }
    }

    private static View resolveFragmentRootView(Object fragment, Context ctx) {
        if (fragment != null) {
            try {
                Method getView = findMethod(fragment.getClass(), "getView");
                if (getView != null) {
                    Object v = getView.invoke(fragment);
                    if (v instanceof View view) return view;
                }
            } catch (Throwable ignored) {}

            // R8 obfuscates Fragment.mView (ad.Q) and PreferenceFragmentCompat.mList (chz.c).
            View listFallback = null;
            for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft == View.class) {
                        try {
                            f.setAccessible(true);
                            Object v = f.get(fragment);
                            if (v instanceof View view) return view;
                        } catch (Throwable ignored) {}
                    } else if (listFallback == null && View.class.isAssignableFrom(ft) && ft != ViewGroup.class) {
                        try {
                            f.setAccessible(true);
                            Object v = f.get(fragment);
                            if (v instanceof View view) listFallback = view;
                        } catch (Throwable ignored) {}
                    }
                }
            }
            if (listFallback != null) return listFallback;
        }

        Activity activity = unwrapActivity(ctx);
        if (activity != null) {
            Window window = activity.getWindow();
            if (window != null) {
                return window.getDecorView();
            }
        }
        return null;
    }

    private static Activity unwrapActivity(Context ctx) {
        Context cur = ctx;
        for (int i = 0; i < 8 && cur != null; i++) {
            if (cur instanceof Activity a) return a;
            if (cur instanceof ContextWrapper cw) {
                cur = cw.getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static int dpToPx(Context ctx, int dp) {
        float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f;
        return Math.round(dp * density);
    }

    private static Method findMethod(Class<?> owner, String name, Class<?>... params) {
        if (owner == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    private static Method findMethodByParamCountAndInterface(Class<?> owner, String name) {
        if (owner == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (name.equals(m.getName()) && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }
}
