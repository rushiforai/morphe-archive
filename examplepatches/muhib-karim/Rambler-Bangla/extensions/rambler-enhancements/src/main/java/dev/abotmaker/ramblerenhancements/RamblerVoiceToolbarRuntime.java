package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/** Keeps Google's native floating Voice Toolbar in parity with the keyboard's active voice mode. */
public final class RamblerVoiceToolbarRuntime {
    private static final String TAG = "RamblerVoiceToolbar";
    private static final String OFFICIAL_SELECTION_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.rambler.GboardRamblerOfficialSelectionRuntime";
    public static final int KEYCODE_LAUNCH_VOICE_IME = -10042, KEYCODE_LAUNCH_RAMBLER = -10217;

    private static final ThreadLocal<Boolean> PENDING_RAMBLER_LAUNCH_EVENT = new ThreadLocal<>(),
            PRE_IDLE_WIDGET_ACTIVE = new ThreadLocal<>();
    private static volatile Boolean ramblerSelectedOverrideForTesting;
    private static volatile ClassLoader cachedSelLoader, cachedEventLoader, cachedModeLoader;
    private static volatile Class<?> cachedEventClass;
    private static volatile String cachedSelKey, cachedEventKey, cachedModeKey;
    private static volatile Method cachedSelMethod, cachedOfficialSelectionMethod;
    private static volatile Field cachedEventSourceField;
    private static volatile Object cachedMarkerValue;
    private static volatile ModeHandles cachedModeHandles;
    private static volatile boolean officialSelectionProbed;

    private RamblerVoiceToolbarRuntime() {}

    public static int resolveLaunchVoiceKeyCode(int stockKeyCode) {
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (stockKeyCode != KEYCODE_LAUNCH_VOICE_IME) return stockKeyCode;
        try {
            Context appCtx = RamblerFlagRuntime.resolveContext();
            if (RamblerEnhancementsSettings.isOfflineVoiceMode(appCtx)
                    || RamblerEnhancementsSettings.isStandardVoiceMode(appCtx)) return stockKeyCode;
            if (isRamblerSelectedForVoiceToolbar()) { PENDING_RAMBLER_LAUNCH_EVENT.set(Boolean.TRUE); return KEYCODE_LAUNCH_RAMBLER; }
        } catch (Throwable failure) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to resolve voice toolbar launch keycode", failure); }
        return stockKeyCode;
    }

    public static void prepareLaunchEventForRamblerIfNeeded(Object event) {
        Boolean pending = PENDING_RAMBLER_LAUNCH_EVENT.get();
        PENDING_RAMBLER_LAUNCH_EVENT.remove();
        if (!Boolean.TRUE.equals(pending) || event == null) return;
        stampAccessPointSourceForMic(event);
    }

    static boolean stampAccessPointSourceForMic(Object event) {
        if (event == null) return false;
        try { return stampAccessPointSource(event); }
        catch (Throwable f) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to stamp Rambler access-point source onto launch event", f); return false; }
    }

    public static void capturePreIdleWidgetState(Object preIdleState) {
        if (preIdleState != null && !"IDLING".equals(preIdleState.toString())) PRE_IDLE_WIDGET_ACTIVE.set(Boolean.TRUE);
        else PRE_IDLE_WIDGET_ACTIVE.remove();
    }

    public static void restoreVoiceToolbarAfterRamblerIdle() {
        Boolean wasActive = PRE_IDLE_WIDGET_ACTIVE.get();
        PRE_IDLE_WIDGET_ACTIVE.remove();
        if (!Boolean.TRUE.equals(wasActive)) return;
        try {
            ModeHandles h = resolveModeHandles();
            if (h == null || !Boolean.TRUE.equals(h.isRambler.invoke(null))) return;
            Object notif = h.getNotif.invoke(null);
            Collection<?> modes = notif != null && h.modesListField.get(notif) instanceof Collection<?> col ? col : null;
            if (modes != null && !modes.contains(h.voiceEnum) && modes.size() == 1 && h.openVoice != null) h.openVoice.invoke(null);
            h.endRambler.invoke(null);
        } catch (Throwable f) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to restore native Voice Toolbar after Rambler idle", f); }
    }

    static boolean isRamblerSelectedForVoiceToolbar() {
        Boolean testOverride = ramblerSelectedOverrideForTesting;
        if (testOverride != null) return testOverride;
        Boolean canonical = invokeCanonicalRamblerSelector(RamblerFlagRuntime.resolveContext());
        if (canonical != null) return canonical;
        try {
            Method m = cachedOfficialSelectionMethod;
            if (m == null && !officialSelectionProbed) {
                try { m = cachedOfficialSelectionMethod = Class.forName(OFFICIAL_SELECTION_RUNTIME_CLASS, false, RamblerVoiceToolbarRuntime.class.getClassLoader()).getMethod("shouldEnableAgenticDictation"); }
                finally { officialSelectionProbed = true; }
            }
            return m != null && Boolean.TRUE.equals(m.invoke(null));
        } catch (Throwable ignored) { return false; }
    }

    private static Boolean invokeCanonicalRamblerSelector(Context ctx) {
        String cn = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS, mn = RamblerDynamicConfig.VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD;
        if (ctx == null || isEmpty(cn) || isEmpty(mn)) return null;
        try {
            ClassLoader loader = resolveClassLoader(ctx);
            String key = cn + '\0' + mn;
            Method m = (cachedSelLoader == loader && key.equals(cachedSelKey)) ? cachedSelMethod : null;
            if (m == null) {
                m = RamblerReflect.findMethod(Class.forName(cn, false, loader), mn, Context.class);
                if (m == null) return null;
                cachedSelLoader = loader; cachedSelKey = key; cachedSelMethod = m;
            }
            return m.invoke(null, ctx) instanceof Boolean b ? b : null;
        } catch (Throwable ignored) { return null; }
    }

    private static boolean stampAccessPointSource(Object event) throws Exception {
        String ef = RamblerDynamicConfig.VOICE_TOOLBAR_EVENT_SOURCE_FIELD, sc = RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS, sf = RamblerDynamicConfig.VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD;
        if (isEmpty(ef) || isEmpty(sc) || isEmpty(sf)) return false;
        Class<?> ec = event.getClass();
        ClassLoader loader = ec.getClassLoader() != null ? ec.getClassLoader() : RamblerVoiceToolbarRuntime.class.getClassLoader();
        String key = ef + '\0' + sc + '\0' + sf;
        if (cachedEventLoader != loader || cachedEventClass != ec || !key.equals(cachedEventKey) || cachedEventSourceField == null) {
            Field esf = RamblerReflect.findField(ec, ef);
            Field mf = esf != null ? RamblerReflect.findField(Class.forName(sc, true, loader), sf) : null;
            Object mv = mf != null ? mf.get(null) : null;
            if (esf == null || mv == null) return false;
            cachedEventLoader = loader; cachedEventClass = ec; cachedEventKey = key; cachedEventSourceField = esf; cachedMarkerValue = mv;
        }
        cachedEventSourceField.set(event, cachedMarkerValue);
        return true;
    }

    private static ModeHandles resolveModeHandles() {
        String nc = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS, gm = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD,
                lf = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD, ir = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD,
                er = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD, ov = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD,
                mc = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_CLASS, vf = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD;
        if (isEmpty(nc) || isEmpty(gm) || isEmpty(lf) || isEmpty(ir) || isEmpty(er) || isEmpty(mc) || isEmpty(vf)) return null;
        try {
            ClassLoader loader = resolveClassLoader(RamblerFlagRuntime.resolveContext());
            String key = nc + '\0' + gm + '\0' + lf + '\0' + ir + '\0' + er + '\0' + ov + '\0' + mc + '\0' + vf;
            if (cachedModeHandles != null && cachedModeLoader == loader && key.equals(cachedModeKey)) return cachedModeHandles;
            Class<?> notifClass = Class.forName(nc, false, loader);
            Method g = RamblerReflect.findMethod(notifClass, gm), r = RamblerReflect.findMethod(notifClass, ir),
                    e = RamblerReflect.findMethod(notifClass, er), o = isEmpty(ov) ? null : RamblerReflect.findMethod(notifClass, ov);
            Field listF = RamblerReflect.findField(notifClass, lf), voiceF = RamblerReflect.findField(Class.forName(mc, true, loader), vf);
            Object ve = voiceF != null ? voiceF.get(null) : null;
            if (g == null || listF == null || r == null || e == null || ve == null) return null;
            cachedModeLoader = loader; cachedModeKey = key;
            return cachedModeHandles = new ModeHandles(g, listF, r, e, o, ve);
        } catch (Throwable ignored) { return null; }
    }

    private static ClassLoader resolveClassLoader(Context ctx) {
        return (ctx != null && ctx.getClassLoader() != null) ? ctx.getClassLoader() : RamblerVoiceToolbarRuntime.class.getClassLoader();
    }
    private static boolean isEmpty(String v) { return v == null || v.isEmpty(); }
    static void setRamblerSelectedOverrideForTesting(Boolean selected) { ramblerSelectedOverrideForTesting = selected; }

    static void resetForTesting() {
        PENDING_RAMBLER_LAUNCH_EVENT.remove(); PRE_IDLE_WIDGET_ACTIVE.remove();
        ramblerSelectedOverrideForTesting = null;
        cachedSelLoader = cachedEventLoader = cachedModeLoader = null;
        cachedSelKey = cachedEventKey = cachedModeKey = null;
        cachedSelMethod = null; cachedEventClass = null; cachedEventSourceField = null; cachedMarkerValue = null; cachedModeHandles = null;
    }

    private static final class ModeHandles {
        final Method getNotif, isRambler, endRambler, openVoice;
        final Field modesListField;
        final Object voiceEnum;
        ModeHandles(Method g, Field lf, Method r, Method e, Method o, Object ve) {
            this.getNotif = g; this.modesListField = lf; this.isRambler = r; this.endRambler = e; this.openVoice = o; this.voiceEnum = ve;
        }
    }
}
