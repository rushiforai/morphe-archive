/*
 * Gboard 3-Way Voice Typing Selector Runtime (Rambler+ · Standard · Offline) & Offline Key Intercept.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.*;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.os.*;
import android.text.TextUtils;
import android.util.Log;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Coordinates the 3-way selector in Settings -> Voice typing and intercepts Offline voice keys. */
public final class RamblerOfflineVoiceSelectorRuntime {
    private static final String TAG = "RamblerOfflineVoiceSel";
    public static final String KEY_JETSON = "dictation_type_jetson",
            KEY_TRADITIONAL = "dictation_type_traditional", KEY_OFFLINE = "dictation_type_offline";
    public static final int VOICE_KEYCODE_START = -10042, VOICE_KEYCODE_AGENTIC = -10217,
            VOICE_KEYCODE_DOWN = -10224, VOICE_KEYCODE_UP = -10225;
    static final String RAMBLER_MIC_PRESS_MARKER = "rambler_mic_press";

    private static final WeakHashMap<Object, Boolean> WRAPPED_DELEGATES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> POLISHED_ROOTS = new WeakHashMap<>(),
            ATTACHED_SECRET_TAP_HOSTS = new WeakHashMap<>();
    private static final WeakHashMap<View, SecretTapHostState> SECRET_TAP_STATES = new WeakHashMap<>();
    private static final WeakHashMap<View, String> BASE_CONTENT_DESCS = new WeakHashMap<>();
    private static final WeakHashMap<Object, RewrittenDefEntry> REWRITTEN_VOICE_DEFS = new WeakHashMap<>();
    private static final AtomicBoolean REFRESH_MIC_POSTED = new AtomicBoolean(false);
    static final long VOICE_KEY_DEBOUNCE_MS = 180L;
    private static final Object VOICE_KEY_LOCK = new Object();
    private static boolean hasLastVoiceToggle;
    private static long lastVoiceToggleUptimeMs;
    private static volatile java.util.function.LongSupplier uptimeClockForTesting;
    private static volatile WeakReference<Object> voiceIconModuleRef = new WeakReference<>(null);
    private static volatile Class<?> cachedEventClass, cachedKeyDataClass;
    private static volatile Field cachedKeyDataArrayField, cachedKeyCodeField, cachedKeyDataDataField;

    private static final class RewrittenDefEntry {
        final int iconResId; final Object rewrittenDef;
        RewrittenDefEntry(int id, Object def) { iconResId = id; rewrittenDef = def; }
    }

    private static final class SecretTapHostState {
        volatile Context ctx; volatile WeakReference<Object> fragmentRef; volatile View.OnTouchListener listener;
        float downX, downY; boolean tracking;
        long downTimeMs = Long.MIN_VALUE, lastDispatchedDownTimeMs = Long.MIN_VALUE;
        SecretTapHostState(Context c, WeakReference<Object> f) { ctx = c; fragmentRef = f; }
    }

    private RamblerOfflineVoiceSelectorRuntime() {}

    public static void captureVoiceIconModule(Object module) { if (module != null) voiceIconModuleRef = new WeakReference<>(module); }

    public static Object maybeRewriteVoiceAccessPoint(Object module, Object stockDef) {
        if (module != null) voiceIconModuleRef = new WeakReference<>(module);
        if (module == null || stockDef == null) return stockDef;
        try {
            Context ctx = findTypedFieldVal(module, RamblerDynamicConfig.VOICE_ICON_CONTEXT_FIELD, Context.class, true) instanceof Context c ? c : null;
            int mask = findTypedFieldVal(module, RamblerDynamicConfig.VOICE_ICON_STATE_FIELD, int.class, false) instanceof Integer m ? m : 0;
            if (ctx == null || (mask & 0x01) == 0 || (mask & 0x1E) != 0) return stockDef;
            boolean offline = RamblerEnhancementsSettings.isOfflineVoiceMode(ctx);
            boolean ramblerPlus = !offline && RamblerEnhancementsSettings.isRamblerPlusVoiceMode(ctx);
            int cacheIconId = offline ? resolveOfflineVoiceIconResId(ctx) : (ramblerPlus ? -1 : 0);
            if (offline && cacheIconId == 0) return stockDef;
            synchronized (REWRITTEN_VOICE_DEFS) {
                RewrittenDefEntry cached = REWRITTEN_VOICE_DEFS.get(stockDef);
                if (cached != null && cached.iconResId == cacheIconId && cached.rewrittenDef != null) return cached.rewrittenDef;
            }
            Object rewritten = offline
                    ? buildRewrittenVoiceAccessPoint(stockDef, cacheIconId)
                    : buildClearedDownUpAccessPoint(stockDef, ramblerPlus);
            if (rewritten != null) { synchronized (REWRITTEN_VOICE_DEFS) { REWRITTEN_VOICE_DEFS.put(stockDef, new RewrittenDefEntry(cacheIconId, rewritten)); } return rewritten; }
        } catch (Throwable err) { Log.w(TAG, "Failed to rewrite voice icon access point", err); }
        return stockDef;
    }

    public static void refreshVoiceMicIcon() {
        if (voiceIconModuleRef.get() == null || !REFRESH_MIC_POSTED.compareAndSet(false, true)) return;
        Runnable task = () -> {
            REFRESH_MIC_POSTED.set(false); Object cur = voiceIconModuleRef.get(); if (cur == null) return;
            try {
                Method m = RamblerReflect.findMethod(cur.getClass(), RamblerDynamicConfig.VOICE_ICON_REFRESH_METHOD);
                if (m != null && !Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class) m.invoke(cur);
            } catch (Throwable err) { Log.w(TAG, "Failed to refresh voice mic icon", err); }
        };
        try { new Handler(Looper.getMainLooper()).post(task); } catch (Throwable err) { task.run(); }
    }

    static int getRewrittenVoiceDefCacheSizeForTesting() { synchronized (REWRITTEN_VOICE_DEFS) { return REWRITTEN_VOICE_DEFS.size(); } }
    static void resetVoiceInterceptStateForTesting() {
        synchronized (VOICE_KEY_LOCK) { hasLastVoiceToggle = false; lastVoiceToggleUptimeMs = 0L; }
        uptimeClockForTesting = null;
    }
    static void setUptimeClockForTesting(java.util.function.LongSupplier clock) { uptimeClockForTesting = clock; }
    static void resetVoiceIconStateForTesting() {
        REFRESH_MIC_POSTED.set(false); voiceIconModuleRef = new WeakReference<>(null);
        resetVoiceInterceptStateForTesting();
        synchronized (REWRITTEN_VOICE_DEFS) { REWRITTEN_VOICE_DEFS.clear(); }
    }

    private static Field findHierarchyField(Class<?> cls, String stopAtClass, java.util.function.Predicate<Field> pred) {
        for (Class<?> c = cls; c != null && c != Object.class && (stopAtClass == null || !stopAtClass.equals(c.getName())); c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers()) && pred.test(f)) { f.setAccessible(true); return f; }
        }
        return null;
    }

    private static Object findTypedFieldVal(Object target, String name, Class<?> type, boolean assignable) {
        if (target == null) return null;
        try {
            Field f = RamblerReflect.findField(target.getClass(), name);
            if (f == null || Modifier.isStatic(f.getModifiers()) || !(assignable ? type.isAssignableFrom(f.getType()) : f.getType() == type)) {
                Field[] match = new Field[2];
                findHierarchyField(target.getClass(), null, df -> {
                    if (!(assignable ? type.isAssignableFrom(df.getType()) : df.getType() == type)) return false;
                    if (match[0] != null) { match[1] = df; return true; }
                    match[0] = df; return false;
                });
                f = match[1] == null ? match[0] : null;
            }
            if (f != null) { f.setAccessible(true); return f.get(target); }
        } catch (Throwable ignored) {}
        return null;
    }

    private static int resolveOfflineVoiceIconResId(Context ctx) {
        try {
            Resources r = ctx != null ? ctx.getResources() : null; String pkg = ctx != null ? ctx.getPackageName() : null;
            if (r == null || pkg == null) return 0;
            int id = r.getIdentifier("ic_voice_offline_hex_key", "drawable", pkg);
            return id != 0 ? id : r.getIdentifier("ic_voice_offline_hex", "drawable", pkg);
        } catch (Throwable ignored) { return 0; }
    }

    private static Object buildRewrittenVoiceAccessPoint(Object stockDef, int iconId) throws Throwable {
        Method toBuilder = RamblerReflect.findMethod(stockDef.getClass(), RamblerDynamicConfig.AP_TO_BUILDER_METHOD);
        if (toBuilder == null || Modifier.isStatic(toBuilder.getModifiers()) || toBuilder.getReturnType() == void.class || toBuilder.getReturnType().isPrimitive()) return null;
        Object builder = toBuilder.invoke(stockDef); if (builder == null) return null;
        Method setIcon = RamblerReflect.findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_ICON_RES_METHOD, int.class),
                setPress = RamblerReflect.findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_PRESS_KEY_METHOD, int.class, Object.class),
                build = RamblerReflect.findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
        if (setIcon == null || Modifier.isStatic(setIcon.getModifiers()) || setPress == null || Modifier.isStatic(setPress.getModifiers())
                || build == null || Modifier.isStatic(build.getModifiers()) || build.getReturnType() == void.class || build.getReturnType().isPrimitive()) return null;
        setIcon.invoke(builder, iconId);
        findHierarchyField(builder.getClass(), null, f -> {
            if (Icon.class.isAssignableFrom(f.getType())) try { f.setAccessible(true); f.set(builder, null); } catch (Throwable ignored) {}
            return false;
        });
        clearDownAndUpActions(builder); setPress.invoke(builder, VOICE_KEYCODE_START, null);
        return build.invoke(builder);
    }

    private static Object buildClearedDownUpAccessPoint(Object stockDef, boolean tagRamblerMicPress) throws Throwable {
        Method toBuilder = RamblerReflect.findMethod(stockDef.getClass(), RamblerDynamicConfig.AP_TO_BUILDER_METHOD);
        if (toBuilder == null || Modifier.isStatic(toBuilder.getModifiers()) || toBuilder.getReturnType() == void.class || toBuilder.getReturnType().isPrimitive()) return null;
        Object builder = toBuilder.invoke(stockDef); if (builder == null) return null;
        Method build = RamblerReflect.findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
        if (build == null || Modifier.isStatic(build.getModifiers()) || build.getReturnType() == void.class || build.getReturnType().isPrimitive()) return null;
        if (!clearDownAndUpActions(builder)) return null;
        if (tagRamblerMicPress) {
            Method setPress = RamblerReflect.findMethod(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_PRESS_KEY_METHOD, int.class, Object.class);
            if (setPress != null && !Modifier.isStatic(setPress.getModifiers())) {
                setPress.invoke(builder, VOICE_KEYCODE_AGENTIC, RAMBLER_MIC_PRESS_MARKER);
            }
        }
        return build.invoke(builder);
    }

    private static boolean clearDownAndUpActions(Object builder) {
        try {
            Field af = RamblerReflect.findField(builder.getClass(), RamblerDynamicConfig.AP_BUILDER_ACTIONS_FIELD);
            Object actions = (af != null && !Modifier.isStatic(af.getModifiers())) ? af.get(builder) : null;
            if (actions == null) return false;
            if (actions instanceof Map<?, ?> map) {
                boolean removed = false;
                for (Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator(); it.hasNext(); ) {
                    Map.Entry<?, ?> e = it.next(); if (isDownOrUp(e.getKey(), e.getValue())) { it.remove(); removed = true; }
                }
                return removed;
            }
            Field[] s = new Field[4];
            findHierarchyField(actions.getClass(), null, f -> {
                Class<?> t = f.getType();
                if (t == Object[].class && s[0] == null) s[0] = f;
                else if (t == int.class && s[1] == null) s[1] = f;
                else if (t == boolean.class && s[2] == null) s[2] = f;
                else if (!t.isPrimitive() && !Comparator.class.isAssignableFrom(t) && t != Object[].class && s[3] == null) s[3] = f;
                return false;
            });
            for (Field f : s) if (f != null) f.setAccessible(true);
            if (s[0] == null || s[1] == null || !(s[0].get(actions) instanceof Object[] entries)) return false;
            int size = s[1].getInt(actions), kept = 0; if (size <= 0 || entries.length < size * 2) return false;
            for (int i = 0; i < size; i++) if (!isDownOrUp(entries[2 * i], entries[2 * i + 1])) {
                if (kept != i) { entries[2 * kept] = entries[2 * i]; entries[2 * kept + 1] = entries[2 * i + 1]; } kept++;
            }
            if (kept == size) return false;
            Arrays.fill(entries, kept * 2, size * 2, null);
            s[1].setInt(actions, kept);
            if (s[2] != null) s[2].setBoolean(actions, false);
            if (s[3] != null) s[3].set(actions, null);
            return true;
        } catch (Throwable err) { Log.w(TAG, "Failed to clear DOWN/UP actions on access point builder", err); return false; }
    }

    private static boolean isDownOrUp(Object k, Object v) {
        String s = k instanceof Enum<?> en ? en.name() : (k instanceof String str ? str : null);
        return "DOWN".equals(s) || "UP".equals(s) || (v instanceof Integer c && (c == VOICE_KEYCODE_DOWN || c == VOICE_KEYCODE_UP));
    }

    private static Context resolveRuntimeContext() {
        Context ctx = RamblerFlagRuntime.resolveContext(); if (ctx != null) return ctx;
        if (findTypedFieldVal(voiceIconModuleRef.get(), RamblerDynamicConfig.VOICE_ICON_CONTEXT_FIELD, Context.class, true) instanceof Context c) return c;
        if ((ctx = RamblerOfflineVoiceController.getActiveContext()) != null) return ctx;
        Context live = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (live == null) return null;
        Context app = live.getApplicationContext(); return app != null ? app : live;
    }

    public static void afterInitializePreferences(Object fragment) { syncThreeWaySelectors(fragment, true); }
    @Deprecated public static void afterSyncRadioWidgets(Object fragment) { syncThreeWaySelectors(fragment, false); }

    public static boolean maybeInterceptVoiceEvent(Object event) {
        if (event == null) return false;
        try {
            Context ctx = resolveRuntimeContext();
            Object firstKeyData = extractFirstKeyData(event);
            int keyCode = readKeyCode(firstKeyData);
            if (ctx != null && RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                return maybeInterceptVoiceKeyCodeWithContext(ctx, keyCode);
            }
            if (keyCode == VOICE_KEYCODE_AGENTIC
                    && RAMBLER_MIC_PRESS_MARKER.equals(readKeyDataPayload(firstKeyData))
                    && (ctx == null || RamblerEnhancementsSettings.isRamblerPlusVoiceMode(ctx))) {
                RamblerVoiceToolbarRuntime.stampAccessPointSourceForMic(event);
            }
            return false;
        } catch (Throwable err) { Log.w(TAG, "Offline voice event intercept failed", err); return false; }
    }

    private static Object extractFirstKeyData(Object event) throws Throwable {
        Class<?> evCls = event.getClass(); Field arrF = cachedEventClass == evCls ? cachedKeyDataArrayField : null;
        if (arrF == null) {
            arrF = RamblerReflect.findField(evCls, RamblerDynamicConfig.OFFLINE_EVENT_KEYDATA_FIELD);
            if (arrF == null) return null;
            cachedKeyDataArrayField = arrF; cachedEventClass = evCls;
        }
        Object arr = arrF.get(event); if (arr == null || !arr.getClass().isArray() || Array.getLength(arr) == 0) return null;
        return Array.get(arr, 0);
    }

    private static void ensureKeyDataFields(Object first) {
        Class<?> kdCls = first.getClass();
        if (cachedKeyDataClass != kdCls) {
            cachedKeyCodeField = RamblerReflect.findField(kdCls, RamblerDynamicConfig.OFFLINE_KEYDATA_CODE_FIELD);
            cachedKeyDataDataField = RamblerReflect.findField(kdCls, RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD);
            cachedKeyDataClass = kdCls;
        }
    }

    private static int readKeyCode(Object first) throws Throwable {
        if (first == null) return 0;
        ensureKeyDataFields(first);
        return cachedKeyCodeField != null ? cachedKeyCodeField.getInt(first) : 0;
    }

    private static Object readKeyDataPayload(Object first) throws Throwable {
        if (first == null) return null;
        ensureKeyDataFields(first);
        return cachedKeyDataDataField != null ? cachedKeyDataDataField.get(first) : null;
    }

    private static long currentUptimeMs() {
        java.util.function.LongSupplier clock = uptimeClockForTesting;
        return clock != null ? clock.getAsLong() : SystemClock.uptimeMillis();
    }

    public static boolean maybeInterceptVoiceKeyCode(int keyCode) {
        return isInterceptedVoiceKeyCode(keyCode) && maybeInterceptVoiceKeyCodeWithContext(resolveRuntimeContext(), keyCode);
    }
    private static boolean isInterceptedVoiceKeyCode(int k) {
        return k == VOICE_KEYCODE_START || k == VOICE_KEYCODE_AGENTIC || k == VOICE_KEYCODE_DOWN || k == VOICE_KEYCODE_UP;
    }
    private static boolean maybeInterceptVoiceKeyCodeWithContext(Context ctx, int keyCode) {
        if (!isInterceptedVoiceKeyCode(keyCode)) return false; boolean off = false;
        try {
            if (ctx == null || !RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) return false;
            off = true;
            if (keyCode == VOICE_KEYCODE_START || keyCode == VOICE_KEYCODE_AGENTIC) {
                long nowMs = currentUptimeMs();
                synchronized (VOICE_KEY_LOCK) {
                    if (hasLastVoiceToggle && nowMs >= lastVoiceToggleUptimeMs && (nowMs - lastVoiceToggleUptimeMs) < VOICE_KEY_DEBOUNCE_MS) return true;
                    hasLastVoiceToggle = true; lastVoiceToggleUptimeMs = nowMs;
                }
                RamblerOfflineVoiceController.toggleOrStartFromMic(ctx);
            }
            return true;
        } catch (Throwable err) { Log.w(TAG, "Offline voice keycode intercept failed", err); return off; }
    }

    public static String extractFinalVoiceTextFromLaaru(Object laaru) {
        if (laaru == null) return null;
        try {
            if (!(RamblerReflect.getField(laaru, RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD) instanceof List<?> tokens) || tokens.isEmpty()) return null;
            StringBuilder sb = new StringBuilder();
            for (Object tok : tokens) {
                if (tok == null) continue;
                Field ff = RamblerReflect.findField(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD);
                if (ff != null && ff.getType() == boolean.class) { if (!ff.getBoolean(tok)) return null; }
                else {
                    Field pf = RamblerReflect.findField(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD);
                    if (pf != null && pf.getType() == boolean.class && pf.getBoolean(tok)) return null;
                }
                Object txt = RamblerReflect.getField(tok, RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD);
                if (txt != null) sb.append(txt);
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable err) { Log.w(TAG, "Failed to extract final voice text from Laaru", err); return null; }
    }

    public static void syncThreeWaySelectors(Object fragment, boolean wrapListeners) {
        if (fragment == null) return;
        try {
            Context fragCtx = extractFragmentContext(fragment);
            Object jetson = findPref(fragment, fragCtx, KEY_JETSON), traditional = findPref(fragment, fragCtx, KEY_TRADITIONAL),
                    offline = findPref(fragment, fragCtx, KEY_OFFLINE);
            if (offline == null) return;
            Context prefCtx = extractPreferenceContext(offline, jetson, traditional);
            Context ctx = fragCtx != null ? fragCtx : prefCtx, uiCtx = prefCtx != null ? prefCtx : ctx;
            if (ctx == null) return;
            clearPrefFrag(jetson); clearPrefFrag(traditional);
            boolean avail = RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx);
            if (!avail) {
                String raw = RamblerEnhancementsSettings.readRawVoiceTypingModeOrNull(ctx);
                if (raw != null && (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equalsIgnoreCase(raw.trim()) || "hex".equalsIgnoreCase(raw.trim()))) {
                    RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
                }
                if (RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx)) applyExclusiveCheckedState(jetson, traditional, offline, RamblerEnhancementsSettings.readVoiceTypingMode(ctx));
                else setTwoStateChecked(offline, false);
                setTwoStateChecked(offline, false);
                try { Field lf = findSamField(offline); if (lf != null) lf.set(offline, null); } catch (Throwable ignored) {}
                try { Method sc = findMethodByParamCountAndInterface(offline.getClass(), "setOnPreferenceClickListener"); if (sc != null) sc.invoke(offline, (Object) null); } catch (Throwable ignored) {}
                setExtraWidgetClick(offline, null);
                invokeAny(offline, CharSequence.class, "Coming soon \u2014 on-device voice typing", RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, "setSummary");
                invokeAny(offline, boolean.class, false, RamblerDynamicConfig.PREF_SET_ENABLED_METHOD, "setEnabled");
            } else {
                invokeAny(offline, boolean.class, true, RamblerDynamicConfig.PREF_SET_ENABLED_METHOD, "setEnabled");
                String chk = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(RamblerEnhancementsSettings.readVoiceTypingMode(ctx)) ? RamblerEnhancementsSettings.VOICE_MODE_OFFLINE
                        : (RamblerEnhancementsSettings.hasExplicitVoiceTypingMode(ctx) ? RamblerEnhancementsSettings.readVoiceTypingMode(ctx) : null);
                if (chk != null) applyExclusiveCheckedState(jetson, traditional, offline, chk); else setTwoStateChecked(offline, false);
                updateOfflineSummary(ctx, offline);
            }
            if (wrapListeners) {
                Object[] prefs = {jetson, traditional}; String[] modes = {RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.VOICE_MODE_STANDARD};
                for (int i = 0; i < 2; i++) {
                    String m = modes[i];
                    installOrWrapSamProxy(prefs[i], true, () -> onModeSelected(fragment, uiCtx, ctx, jetson, traditional, offline, m));
                    wrapGearClick(fragment, uiCtx, ctx, prefs[i], jetson, traditional, offline, m);
                }
                if (avail) installOfflineSelectorAndGear(fragment, uiCtx, ctx, jetson, traditional, offline);
            }
            scheduleVoiceSettingsA11yPolish(fragment, uiCtx);
        } catch (Throwable err) { Log.w(TAG, "Failed to sync 3-way voice selectors", err); }
    }

    private static void onModeSelected(Object frag, Context uiCtx, Context ctx, Object jetson, Object trad, Object off, String mode) {
        RamblerEnhancementsSettings.writeVoiceTypingMode(ctx, mode); applyExclusiveCheckedState(jetson, trad, off, mode);
        updateOfflineSummary(ctx, off); refreshVoiceMicIcon(); RamblerVoiceTranslateRuntime.notifySettingsChanged(); scheduleVoiceSettingsA11yPolish(frag, uiCtx);
        if (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(mode) && !hasAnyInstalledOfflineAsrPack(ctx)) {
            showFirstTimeOfflineDownloadDialog(uiCtx != null ? uiCtx : ctx, ctx, off);
        }
    }

    static boolean hasAnyInstalledOfflineAsrPack(Context ctx) {
        if (ctx == null) return false;
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getOfflineVoicePacks()) {
            if (!RamblerOfflineModelCatalog.isAutoManagedPack(p.id) && RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) return true;
        }
        return false;
    }

    private static void showFirstTimeOfflineDownloadDialog(Context uiCtx, Context appCtx, Object offlinePref) {
        if (!(uiCtx instanceof Activity act) || act.isFinishing() || act.isDestroyed()) return;
        RamblerDirectAsrModelManager.ModelPackDescriptor rec = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN);
        if (rec == null || RamblerDirectAsrModelManager.isDownloadInProgress()) return;
        try {
            android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(act)
                    .setTitle("Download TinyASR Bangla?")
                    .setMessage("Offline mode runs 100% on your phone and needs a one-time download:\n\n"
                            + "\u2022 TinyASR Bangla (34.2 MB + 1.9 MB VAD) \u2014 Bangla dictation.\n"
                            + "\u2022 Parakeet English (99.5 MB + 0.2 MB VAD) \u2014 add via Open Studio for English & accurate Latin-script Mix.\n"
                            + "\u2022 Whisper Small (181.3 MB) \u2014 optional, for 99+ other languages.")
                    .setNegativeButton("Later", null)
                    .setNeutralButton("Open Studio", (d, w) -> HexInlineMenuView.openOfflineStudio(act));
            b.setPositiveButton("Download (34.2 MB)", (d, w) -> startDialogDownloadWithProgress(act, appCtx, rec, offlinePref));
            b.show();
        } catch (Throwable err) { Log.w(TAG, "Failed to show offline download prompt", err); }
    }

    private static void startDialogDownloadWithProgress(Activity act, Context appCtx,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, Object offlinePref) {
        LinearLayout box = new LinearLayout(act); box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * act.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, pad / 2);
        TextView msg = new TextView(act); msg.setText("Starting download..."); box.addView(msg);
        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setPadding(0, pad / 2, 0, 0); box.addView(bar);
        android.app.AlertDialog[] dlgRef = new android.app.AlertDialog[1];
        RamblerDirectAsrModelManager.ProgressListener[] listenerRef = new RamblerDirectAsrModelManager.ProgressListener[1];
        Handler main = new Handler(Looper.getMainLooper());
        android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(act)
                .setTitle("Downloading " + pack.displayName)
                .setView(box)
                .setCancelable(true)
                .setNegativeButton("Run in background", (d, w) -> {})
                .setNeutralButton("Cancel", (d, w) -> RamblerDirectAsrModelManager.cancelDownload())
                .create();
        dlgRef[0] = dlg;
        listenerRef[0] = s -> main.post(() -> {
            if (s == null || !pack.id.equals(s.packId)) return;
            updateOfflineSummary(appCtx, offlinePref);
            if (!act.isFinishing() && !act.isDestroyed() && dlgRef[0] != null && dlgRef[0].isShowing()) {
                msg.setText(RamblerDirectAsrModelManager.formatProgressSummary(s));
                boolean ind = s.verifying && s.percent <= 0;
                bar.setIndeterminate(ind);
                if (!ind) bar.setProgress(s.percent);
                if (!s.inProgress) {
                    RamblerDirectAsrModelManager.removeProgressListener(listenerRef[0]);
                    try { dlgRef[0].dismiss(); } catch (Throwable ignored) {}
                    if (s.completed) Toast.makeText(act, pack.displayName + " ready for offline dictation!", Toast.LENGTH_SHORT).show();
                    else if (s.errorMessage != null && !s.errorMessage.isEmpty() && !"Download cancelled.".equals(s.statusMessage)) {
                        Toast.makeText(act, "Download failed: " + s.errorMessage, Toast.LENGTH_LONG).show();
                    }
                }
            }
        });
        dlg.setOnDismissListener(d -> { if (listenerRef[0] != null) RamblerDirectAsrModelManager.removeProgressListener(listenerRef[0]); });
        RamblerDirectAsrModelManager.addProgressListener(listenerRef[0]);
        dlg.show();
        RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new RamblerDirectAsrModelManager.DownloadCallback() {
            @Override public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {}
            @Override public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, java.io.File dir, String sha) { updateOfflineSummary(appCtx, offlinePref); }
            @Override public void onError(String id, String err) { updateOfflineSummary(appCtx, offlinePref); }
        });
    }

    static void applyExclusiveCheckedState(Object jetson, Object trad, Object off, String mode) {
        boolean isOff = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(mode), isStd = RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(mode);
        setTwoStateChecked(jetson, !isOff && !isStd); setTwoStateChecked(trad, isStd); setTwoStateChecked(off, isOff);
    }

    private static void updateOfflineSummary(Context ctx, Object pref) {
        if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
            invokeAny(pref, CharSequence.class, "Coming soon \u2014 on-device voice typing", RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, "setSummary"); return;
        }
        try {
            RamblerDirectAsrModelManager.DownloadProgressSnapshot dl = RamblerDirectAsrModelManager.getProgressSnapshot();
            if (dl != null && dl.inProgress) {
                RamblerDirectAsrModelManager.ModelPackDescriptor dp = RamblerDirectAsrModelManager.findPackById(dl.packId);
                String name = dp != null ? dp.displayName : "model";
                invokeAny(pref, CharSequence.class, "Downloading " + name + "\u2026 " + RamblerDirectAsrModelManager.formatProgressSummary(dl),
                        RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, "setSummary");
                return;
            }
            int installed = 0; String firstName = null;
            for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getOfflineVoicePacks()) {
                if (!RamblerOfflineModelCatalog.isAutoManagedPack(p.id) && RamblerDirectAsrModelManager.isPackInstalled(ctx, p)) {
                    installed++;
                    if (firstName == null) firstName = p.displayName;
                }
            }
            if (installed == 0) {
                invokeAny(pref, CharSequence.class, "Setup needed \u00B7 Tap gear to download TinyASR Bangla (34.2 MB)",
                        RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, "setSummary");
                return;
            }
            HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(ctx);
            String tStatus = RamblerVoiceTranslateSettings.snapshot(ctx).enabled ? (" \u00B7 " + RamblerVoiceTranslateSettings.formatCompactBadge(ctx)) : "";
            String readyLabel = installed == 1 ? firstName : (installed + " models");
            invokeAny(pref, CharSequence.class, "Ready \u00B7 " + readyLabel + " \u00B7 " + HexOfflineSettings.displayStyleName(hex.style) + tStatus,
                    RamblerDynamicConfig.PREF_SET_SUMMARY_METHOD, "setSummary");
        } catch (Throwable ignored) {}
    }

    private static void invokeAny(Object target, Class<?> pt, Object arg, String m1, String m2) {
        if (target == null) return;
        try { Method m = RamblerReflect.findMethod(target.getClass(), m1, pt); if (m == null) m = RamblerReflect.findMethod(target.getClass(), m2, pt); if (m != null) m.invoke(target, arg); }
        catch (Throwable ignored) {}
    }

    private static void setExtraWidgetClick(Object pref, View.OnClickListener click) {
        try {
            Method an = RamblerReflect.findMethod(pref.getClass(), RamblerDynamicConfig.SELECTOR_EXTRA_CLICK_METHOD, View.OnClickListener.class);
            if (an == null) an = RamblerReflect.findMethod(pref.getClass(), "setExtraWidgetOnClickListener", View.OnClickListener.class);
            if (an != null) { an.invoke(pref, (Object) click); return; }
            Field gf = findGearClickField(pref); if (gf != null) gf.set(pref, click);
        } catch (Throwable ignored) {}
    }

    private static void installOfflineSelectorAndGear(Object frag, Context uiCtx, Context ctx, Object jetson, Object trad, Object off) {
        Runnable selOff = () -> onModeSelected(frag, uiCtx, ctx, jetson, trad, off, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        installOrWrapSamProxy(off, false, selOff);
        try {
            Method sc = findMethodByParamCountAndInterface(off.getClass(), "setOnPreferenceClickListener");
            if (sc != null) {
                Class<?> iface = sc.getParameterTypes()[0];
                sc.invoke(off, Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[] {iface}, (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) return handleProxyObj(p, m, a);
                    selOff.run(); return Boolean.TRUE;
                }));
            }
        } catch (Throwable ignored) {}
        try {
            Field gf = findGearClickField(off);
            if (gf == null || !isWrapped(gf.get(off))) {
                Context lCtx = uiCtx != null ? uiCtx : ctx;
                View.OnClickListener gc = v -> HexInlineMenuView.openOfflineStudio(lCtx);
                markWrapped(gc); setExtraWidgetClick(off, gc);
            }
        } catch (Throwable err) { Log.w(TAG, "Failed to wire Offline gear icon", err); }
    }

    private static void installOrWrapSamProxy(Object pref, boolean invokeOrig, Runnable afterClick) {
        Field lf = findSamField(pref); if (lf == null) return;
        try {
            Object cur = lf.get(pref); if (isWrapped(cur)) return;
            Class<?> iface = lf.getType(); Object orig = invokeOrig ? cur : null;
            Object proxy = Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[] {iface}, (p, m, a) -> {
                if (m.getDeclaringClass() == Object.class) return handleProxyObj(p, m, a);
                if (orig != null) m.invoke(orig, a); afterClick.run(); return null;
            });
            markWrapped(proxy); lf.set(pref, proxy);
        } catch (Throwable err) { Log.w(TAG, "Failed to wire selector listener", err); }
    }

    private static boolean isWrapped(Object o) { synchronized (WRAPPED_DELEGATES) { return o != null && WRAPPED_DELEGATES.containsKey(o); } }
    private static void markWrapped(Object o) { synchronized (WRAPPED_DELEGATES) { WRAPPED_DELEGATES.put(o, Boolean.TRUE); } }

    private static void wrapGearClick(Object frag, Context uiCtx, Context ctx, Object pref, Object j, Object t, Object o, String mode) {
        Field gf = findGearClickField(pref); if (gf == null) return;
        try {
            if (!(gf.get(pref) instanceof View.OnClickListener ex) || isWrapped(ex)) return;
            View.OnClickListener w = v -> { onModeSelected(frag, uiCtx, ctx, j, t, o, mode); ex.onClick(v); };
            markWrapped(w); gf.set(pref, w);
        } catch (Throwable err) { Log.w(TAG, "Failed to wrap stock gear click listener", err); }
    }

    private static Object handleProxyObj(Object proxy, Method m, Object[] a) {
        return switch (m.getName()) {
            case "hashCode" -> m.getParameterCount() == 0 ? System.identityHashCode(proxy) : null;
            case "equals" -> m.getParameterCount() == 1 && a != null && a.length == 1 && proxy == a[0];
            case "toString" -> m.getParameterCount() == 0 ? proxy.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(proxy)) : null;
            default -> null;
        };
    }

    private static Field findSamField(Object target) {
        if (target == null) return null;
        Field f = RamblerReflect.findField(target.getClass(), RamblerDynamicConfig.SELECTOR_LISTENER_FIELD);
        if (f != null && !Modifier.isStatic(f.getModifiers()) && isZeroArgVoidSam(f.getType())) return f;
        return findHierarchyField(target.getClass(), null, df -> isZeroArgVoidSam(df.getType()));
    }
    private static boolean isZeroArgVoidSam(Class<?> ft) {
        if (ft == null || !ft.isInterface() || View.OnClickListener.class.isAssignableFrom(ft)) return false;
        Method[] ms = ft.getDeclaredMethods(); return ms.length == 1 && ms[0].getReturnType() == void.class && ms[0].getParameterCount() == 0;
    }
    private static Field findGearClickField(Object t) {
        return t == null ? null : findHierarchyField(t.getClass(), "androidx.preference.Preference",
                f -> !Modifier.isFinal(f.getModifiers()) && View.OnClickListener.class.equals(f.getType()));
    }
    private static void clearPrefFrag(Object pref) {
        if (pref == null) return;
        Field f = RamblerReflect.findField(pref.getClass(), RamblerDynamicConfig.PREF_FRAGMENT_FIELD);
        if (f == null || Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) f = RamblerReflect.findField(pref.getClass(), "mFragment");
        if (f != null && !Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) try { f.set(pref, null); } catch (Throwable ignored) {}
    }
    private static void setTwoStateChecked(Object p, boolean chk) { invokeAny(p, boolean.class, chk, RamblerDynamicConfig.TWO_STATE_SET_CHECKED_METHOD, "setChecked"); }

    private static Object findPref(Object frag, Context ctx, String key) {
        try {
            int resId = 0; try { resId = ctx != null ? ctx.getResources().getIdentifier(key, "string", ctx.getPackageName()) : 0; } catch (Throwable ignored) {}
            String rKey = resId != 0 ? ctx.getString(resId) : null;
            for (String fn : new String[] {RamblerDynamicConfig.PREF_FRAG_FIND_PREFERENCE_METHOD, "findPreference"}) {
                Method m = RamblerReflect.findMethod(frag.getClass(), fn, CharSequence.class);
                if (m != null && m.getReturnType() != void.class && !m.getReturnType().isPrimitive()) {
                    Object f = m.invoke(frag, key); if (f != null) return f;
                    if (rKey != null && !rKey.equals(key) && (f = m.invoke(frag, rKey)) != null) return f;
                }
            }
            if (resId != 0) {
                Method aW = RamblerReflect.findMethod(frag.getClass(), "aW", int.class);
                if (aW != null && aW.getReturnType() != void.class && !aW.getReturnType().isPrimitive()) { Object f = aW.invoke(frag, resId); if (f != null) return f; }
            }
            Method gs = RamblerReflect.findMethod(frag.getClass(), "getPreferenceScreen");
            if (gs != null) return findInPrefGroup(gs.invoke(frag), rKey != null ? rKey : key, key);
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object findInPrefGroup(Object grp, String kA, String kB) {
        if (grp == null) return null;
        try {
            Object k = RamblerReflect.invoke(grp, "getKey"); if (kA.equals(k) || kB.equals(k)) return grp;
            Method cm = RamblerReflect.findMethod(grp.getClass(), "getPreferenceCount"), gm = RamblerReflect.findMethod(grp.getClass(), "getPreference", int.class);
            if (cm != null && gm != null) for (int i = 0, n = (int) cm.invoke(grp); i < n; i++) {
                Object h = findInPrefGroup(gm.invoke(grp, i), kA, kB); if (h != null) return h;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Context extractFragmentContext(Object frag) {
        if (frag != null) try {
            for (String mn : new String[] {"getContext", "requireContext"}) if (RamblerReflect.invoke(frag, mn) instanceof Context c) return c;
            for (Class<?> c = frag.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) if (!Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0 && m.getReturnType() == Context.class) {
                    try { m.setAccessible(true); if (m.invoke(frag) instanceof Context ctx) return ctx; } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return RamblerFlagRuntime.resolveContext();
    }

    private static Context extractPreferenceContext(Object... prefs) {
        for (Object p : prefs) if (p != null) {
            Field f = RamblerReflect.findField(p.getClass(), RamblerDynamicConfig.PREF_CONTEXT_FIELD);
            if (f != null && !Modifier.isStatic(f.getModifiers()) && Context.class.isAssignableFrom(f.getType())) {
                try { if (f.get(p) instanceof Context c) return c; } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    static void scheduleVoiceSettingsA11yPolish(Object fragment, Context ctx) {
        try {
            View root = resolveFragmentRootView(fragment, ctx); if (root == null) return;
            Context eff = ctx != null ? ctx : root.getContext(); WeakReference<Object> fRef = new WeakReference<>(fragment);
            attachSecretTapListenersIfLocked(root, eff, fRef);
            root.post(() -> polishTree(root, eff, fRef));
            boolean attach; synchronized (POLISHED_ROOTS) { attach = !POLISHED_ROOTS.containsKey(root); if (attach) POLISHED_ROOTS.put(root, Boolean.TRUE); }
            if (attach) { ViewTreeObserver vto = root.getViewTreeObserver(); if (vto != null && vto.isAlive()) vto.addOnGlobalLayoutListener(() -> polishTree(root, eff, fRef)); }
        } catch (Throwable ignored) {}
    }

    static void polishVoiceSettingsViewTree(View root, Context ctx) { polishTree(root, ctx, null); }
    private static void polishTree(View root, Context ctx, WeakReference<Object> fRef) {
        if (root == null) return;
        try { Context eff = ctx != null ? ctx : root.getContext(); polishSubtree(root, eff); attachSecretTapListenersIfLocked(root, eff, fRef); } catch (Throwable ignored) {}
    }

    private static void attachSecretTapListenersIfLocked(View root, Context ctx, WeakReference<Object> fRef) {
        if (root == null || ctx == null || RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) return;
        SecretTapHostState st;
        synchronized (SECRET_TAP_STATES) {
            st = SECRET_TAP_STATES.get(root);
            if (st == null) SECRET_TAP_STATES.put(root, st = new SecretTapHostState(ctx, fRef));
            else { st.ctx = ctx; if (fRef != null && fRef.get() != null) st.fragmentRef = fRef; }
            if (st.listener == null) st.listener = createSecretTapTouchListener(root, st);
        }
        if (root instanceof ViewGroup) attachHostTouchOnce(root, st.listener);
        View row = findDisabledOfflineRow(root); if (row != null && row.getParent() instanceof View pv && pv != root) attachHostTouchOnce(pv, st.listener);
    }

    private static void attachHostTouchOnce(View host, View.OnTouchListener l) {
        synchronized (ATTACHED_SECRET_TAP_HOSTS) { if (ATTACHED_SECRET_TAP_HOSTS.containsKey(host)) return; ATTACHED_SECRET_TAP_HOSTS.put(host, Boolean.TRUE); }
        host.setOnTouchListener(l);
    }

    private static View.OnTouchListener createSecretTapTouchListener(View root, SecretTapHostState st) {
        return (v, ev) -> {
            Context eff = st.ctx != null ? st.ctx : v.getContext(); View row;
            if (ev == null || RamblerEnhancementsSettings.isOfflineVoiceAvailable(eff) || !RamblerEnhancementsSettings.isAndroidDeveloperOptionsEnabled(eff)
                    || (row = findDisabledOfflineRow(root)) == null) { st.tracking = false; return false; }
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                if (st.lastDispatchedDownTimeMs == ev.getDownTime()) return false;
                Rect r = new Rect(); row.getDrawingRect(r);
                if (v instanceof ViewGroup vg) try { vg.offsetDescendantRectToMyCoords(row, r); } catch (IllegalArgumentException e) { st.tracking = false; return false; }
                if (!r.contains(Math.round(ev.getX()), Math.round(ev.getY()))) { st.tracking = false; return false; }
                st.downX = ev.getX(); st.downY = ev.getY(); st.downTimeMs = ev.getDownTime(); st.lastDispatchedDownTimeMs = ev.getDownTime(); st.tracking = true;
                return !isScrollableHost(v);
            }
            if (!st.tracking || ev.getDownTime() != st.downTimeMs) return false;
            int slop = ViewConfiguration.get(eff).getScaledTouchSlop();
            if (act == MotionEvent.ACTION_MOVE) {
                if (Math.abs(ev.getX() - st.downX) > slop || Math.abs(ev.getY() - st.downY) > slop) st.tracking = false;
                return !isScrollableHost(v) && st.tracking;
            }
            if (act == MotionEvent.ACTION_UP) {
                boolean tap = Math.abs(ev.getX() - st.downX) <= slop && Math.abs(ev.getY() - st.downY) <= slop; st.tracking = false;
                if (tap) { WeakReference<Object> fr = st.fragmentRef; RamblerOfflineDevUnlockHelper.handleSecretTap(eff, () -> { Object f = fr != null ? fr.get() : null; if (f != null) syncThreeWaySelectors(f, true); }); }
            } else if (act == MotionEvent.ACTION_CANCEL) st.tracking = false;
            return false;
        };
    }

    private static boolean isScrollableHost(View view) {
        String n = view.getClass().getName();
        return view instanceof ScrollView || view instanceof AbsListView || n.contains("RecyclerView") || n.contains("NestedScrollView")
                || view.canScrollVertically(1) || view.canScrollVertically(-1);
    }

    static View findDisabledOfflineRow(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE || !(view instanceof ViewGroup vg)) return null;
        for (int i = 0; i < vg.getChildCount(); i++) { View hit = findDisabledOfflineRow(vg.getChildAt(i)); if (hit != null) return hit; }
        View title = vg.findViewById(android.R.id.title);
        boolean hasOff = (title instanceof TextView tv && tv.getVisibility() == View.VISIBLE && isOfflineLabel(tv.getText()))
                || hasVisibleOfflineLabel(vg);
        if (!hasOff || hasVisibleText(vg, "Rambler+", true) || hasVisibleText(vg, "Standard", true)) return null;
        return (!vg.isEnabled() || hasDisabledDescendant(vg) || hasVisibleText(vg, "Coming soon", false)) ? vg : null;
    }

    private static boolean isOfflineLabel(CharSequence text) {
        if (TextUtils.isEmpty(text)) return false;
        String low = text.toString().trim().toLowerCase(Locale.ROOT);
        return "offline".equals(low) || low.startsWith("offline (");
    }

    private static boolean hasVisibleOfflineLabel(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof TextView tv && isOfflineLabel(tv.getText())) return true;
        if (view instanceof ViewGroup vg) for (int i = 0; i < vg.getChildCount(); i++) if (hasVisibleOfflineLabel(vg.getChildAt(i))) return true;
        return false;
    }

    private static boolean hasVisibleText(View view, String needle, boolean exactIgnoreCase) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof TextView tv && !TextUtils.isEmpty(tv.getText())) {
            String s = tv.getText().toString(); if (exactIgnoreCase ? needle.equalsIgnoreCase(s.trim()) : s.contains(needle)) return true;
        }
        if (view instanceof ViewGroup vg) for (int i = 0; i < vg.getChildCount(); i++) if (hasVisibleText(vg.getChildAt(i), needle, exactIgnoreCase)) return true;
        return false;
    }

    private static boolean hasDisabledDescendant(View v) {
        if (!(v instanceof ViewGroup vg)) return false;
        for (int i = 0; i < vg.getChildCount(); i++) { View c = vg.getChildAt(i); if (c != null && c.getVisibility() == View.VISIBLE && (!c.isEnabled() || hasDisabledDescendant(c))) return true; }
        return false;
    }

    private static void polishSubtree(View view, Context ctx) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof Switch || (view.getId() == android.R.id.switch_widget && view instanceof CompoundButton)) polishSwitchControl(view);
        else if (view instanceof RadioButton rb) polishRadioRow(rb, ctx);
        if (view instanceof ViewGroup vg) for (int i = 0; i < vg.getChildCount(); i++) polishSubtree(vg.getChildAt(i), ctx);
    }

    private static String recordBaseDesc(View view) {
        synchronized (BASE_CONTENT_DESCS) {
            if (!BASE_CONTENT_DESCS.containsKey(view)) {
                CharSequence d = view.getContentDescription(); String base = d == null ? "" : d.toString().trim(); BASE_CONTENT_DESCS.put(view, base); return base;
            }
            String ex = BASE_CONTENT_DESCS.get(view); return ex != null ? ex : "";
        }
    }

    private static void polishSwitchControl(View sw) {
        if (!TextUtils.isEmpty(recordBaseDesc(sw)) || (sw instanceof TextView tv && !TextUtils.isEmpty(tv.getText()))) return;
        boolean hasClickableParent = false; String sibling = null; ViewParent p = sw.getParent();
        for (int d = 0; d < 2 && p instanceof ViewGroup vg; d++, p = p.getParent()) {
            if (vg.isClickable()) hasClickableParent = true;
            if (TextUtils.isEmpty(sibling)) sibling = findFirstVisibleText(vg, sw);
        }
        if (!TextUtils.isEmpty(sibling) && !TextUtils.equals(sw.getContentDescription(), sibling)) sw.setContentDescription(sibling);
        if (hasClickableParent) makeChildNonFocusableA11y(sw);
    }

    private static String findFirstVisibleText(View v, View ex) {
        if (v == null || v == ex || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof TextView tv && !(v instanceof CompoundButton) && !TextUtils.isEmpty(tv.getText())) { String t = tv.getText().toString().trim(); if (!t.isEmpty()) return t; }
        if (v instanceof ViewGroup vg) for (int i = 0; i < vg.getChildCount(); i++) { String h = findFirstVisibleText(vg.getChildAt(i), ex); if (h != null) return h; }
        return null;
    }

    private static void polishRadioRow(RadioButton rb, Context ctx) {
        ViewGroup rowRoot = null; String titleText = null; ViewParent p = rb.getParent();
        for (int d = 0; d < 4 && p instanceof ViewGroup vg; d++, p = p.getParent()) {
            if (vg.isClickable() && vg.findViewById(android.R.id.title) instanceof TextView tv && !TextUtils.isEmpty(tv.getText())) { rowRoot = vg; titleText = tv.getText().toString().trim(); break; }
        }
        if (rowRoot == null || TextUtils.isEmpty(titleText)) return;
        makeChildNonFocusableA11y(rb); if (!rb.isEnabled()) return;
        if (!TextUtils.equals(rowRoot.getContentDescription(), titleText)) rowRoot.setContentDescription(titleText);
        polishGearButtonsInRow(rowRoot, titleText, Math.round(48 * (ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f)));
    }

    private static void makeChildNonFocusableA11y(View v) {
        if (v.isClickable()) v.setClickable(false); if (v.isFocusable()) v.setFocusable(false);
        if (v.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO) v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private static void polishGearButtonsInRow(ViewGroup container, String titleText, int minW) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View c = container.getChildAt(i); if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (c.isClickable() && !(c instanceof RadioButton)) {
                String base = recordBaseDesc(c);
                if (!TextUtils.isEmpty(base)) {
                    if (c.getMinimumWidth() < minW) c.setMinimumWidth(minW);
                    String comb = base.contains(titleText) ? base : (titleText + " " + base);
                    if (!TextUtils.equals(c.getContentDescription(), comb)) c.setContentDescription(comb);
                }
            }
            if (c instanceof ViewGroup cg) polishGearButtonsInRow(cg, titleText, minW);
        }
    }

    private static View resolveFragmentRootView(Object frag, Context ctx) {
        if (frag != null) {
            if (RamblerReflect.invoke(frag, "getView") instanceof View view) return view;
            View[] fb = new View[2];
            findHierarchyField(frag.getClass(), null, f -> {
                Class<?> ft = f.getType();
                if (ft == View.class || (fb[1] == null && View.class.isAssignableFrom(ft) && ft != ViewGroup.class)) {
                    try { f.setAccessible(true); if (f.get(frag) instanceof View v) { if (ft == View.class) { fb[0] = v; return true; } fb[1] = v; } } catch (Throwable ignored) {}
                }
                return false;
            });
            if (fb[0] != null || fb[1] != null) return fb[0] != null ? fb[0] : fb[1];
        }
        for (Context cur = ctx; cur != null; cur = ((ContextWrapper) cur).getBaseContext()) {
            if (cur instanceof Activity a) { Window w = a.getWindow(); return w == null ? null : w.getDecorView(); }
            if (!(cur instanceof ContextWrapper)) break;
        }
        return null;
    }

    private static Method findMethodByParamCountAndInterface(Class<?> owner, String name) {
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) if (name.equals(m.getName()) && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInterface()) {
                m.setAccessible(true); return m;
            }
        }
        return null;
    }
}
