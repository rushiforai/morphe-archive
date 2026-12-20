package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.inputmethodservice.InputMethodService;
import android.util.DisplayMetrics;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/** Registers draggable Access Points inside Gboard's 4-dots toolbar drawer. */
public final class RamblerToolbarAccessPoint {
    private static final String TAG = "RamblerEnhancements";
    public static final String TOKEN = "rambler_enhancements", LABEL = "Rambler", VOICE_ORB_TOKEN = "rambler_voice_orb", VOICE_ORB_LABEL = "Voice Toolbar",
            VOICE_TRANSLATE_TOKEN = "rambler_voice_translate", VOICE_TRANSLATE_LABEL = "Voice Translate", BANGLA_AI_TOKEN = "rambler_bangla_ai", BANGLA_AI_LABEL = "Bangla AI";
    private static final String[] MANAGED_TOKENS = {TOKEN, VOICE_ORB_TOKEN, VOICE_TRANSLATE_TOKEN, BANGLA_AI_TOKEN};
    private static final String[] MANAGED_LABELS = {LABEL, VOICE_ORB_LABEL, VOICE_TRANSLATE_LABEL, BANGLA_AI_LABEL};
    private static final String[] MANAGED_ERRORS = {"Failed to launch Rambler Enhancements from toolbar", "Failed to toggle Floating Voice Toolbar from access point",
            "Failed to toggle Voice Translate sheet from access point", "Failed to toggle Bangla AI sheet from access point"};
    private static final float[] WAVE_XS = {4.3f, 7.75f, 11.2f, 14.65f, 18.1f}, WAVE_HEIGHTS = {5.2f, 10.6f, 14.6f, 8.6f, 4.8f};

    private static final Map<Object, WeakReference<Context>> CONTROLLERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile Handles cachedHandles;
    private static volatile ClassLoader cachedCopyLoader;
    private static volatile Method cachedCopyMethod;

    private RamblerToolbarAccessPoint() {}
    static void clearCacheForTesting() { cachedHandles = null; cachedCopyLoader = null; cachedCopyMethod = null; CONTROLLERS.clear(); }

    static boolean shouldIncludeRambler(Context ctx) { return (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS || !RamblerDynamicConfig.FEATURE_VOICE_ORB) && RamblerEnhancementsSettings.readToolbarButtonEnabled(ctx); }
    static boolean shouldIncludeVoiceOrb(Context ctx) { return RamblerDynamicConfig.FEATURE_VOICE_ORB && RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(ctx); }
    static boolean shouldIncludeVoiceTranslate(Context ctx) { return ctx != null && RamblerVoiceTranslateSettings.snapshot(ctx).showButtonUnderStrip; }
    static boolean shouldIncludeBanglaAi(Context ctx) { if (ctx == null) return false; RamblerBanglaAiSettings.Snapshot s = RamblerBanglaAiSettings.snapshot(ctx); return s.showToolbarButton && (s.rewriteEnabled || s.smartRepliesEnabled); }

    private static int inclusionMask(Context ctx) {
        return (shouldIncludeRambler(ctx) ? 1 : 0) | (shouldIncludeVoiceOrb(ctx) ? 2 : 0) | (shouldIncludeVoiceTranslate(ctx) ? 4 : 0) | (shouldIncludeBanglaAi(ctx) ? 8 : 0);
    }

    public static Object includeOrderCatalog(Context ctx, Object original) {
        try {
            if (ctx == null || !(original instanceof Collection<?> col)) return original;
            int mask = inclusionMask(ctx); if (mask == 0) return original;
            List<String> values = updateCatalogTokens(col, (mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0, (mask & 8) != 0, false);
            if (values.size() == col.size()) return original;
            ClassLoader ld = original.getClass().getClassLoader();
            Method copy = resolveCatalogCopyMethod(ld != null ? ld : ctx.getClassLoader());
            Object expanded = copy != null ? copy.invoke(null, values) : null;
            return expanded != null ? expanded : original;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to include Rambler toolbar access point in catalog", err); return original; }
    }

    public static void afterControllerCreated(Object controller, Context ctx) {
        if (controller == null || ctx == null) return;
        try { Context app = ctx.getApplicationContext(), sc = app != null ? app : ctx; CONTROLLERS.put(controller, new WeakReference<>(sc)); applyToController(controller, sc); }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to register Rambler toolbar access point", err); }
    }

    public static void refreshRegisteredControllers(Context fbCtx) {
        List<Map.Entry<Object, WeakReference<Context>>> snap; synchronized (CONTROLLERS) { snap = new ArrayList<>(CONTROLLERS.entrySet()); }
        for (Map.Entry<Object, WeakReference<Context>> e : snap) {
            Object ctrl = e.getKey(); Context c = e.getValue() == null ? null : e.getValue().get(); if (c == null) c = fbCtx;
            if (ctrl != null && c != null) try { applyToController(ctrl, c); } catch (Throwable ignored) {}
        }
    }

    private static void applyToController(Object ctrl, Context ctx) throws Throwable {
        ClassLoader ld = ctrl.getClass().getClassLoader(); Handles h = resolveHandles(ld != null ? ld : ctx.getClassLoader());
        if (h == null || !h.controllerClass.isInstance(ctrl)) return;
        int mask = inclusionMask(ctx); Object oh = h.controllerOrderHelperField.get(ctrl);
        if (oh != null && h.orderHelperCatalogField.get(oh) instanceof Collection<?> col) {
            boolean ok = true; for (int i = 0; i < MANAGED_TOKENS.length; i++) if (col.contains(MANAGED_TOKENS[i]) != ((mask & (1 << i)) != 0)) { ok = false; break; }
            if (!ok) { Object rep = h.immutableSetCopyMethod.invoke(null, updateCatalogTokens(col, (mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0, (mask & 8) != 0, true)); if (rep instanceof Set<?>) h.orderHelperCatalogField.set(oh, rep); }
        }
        for (int i = 0; i < MANAGED_TOKENS.length; i++) {
            if ((mask & (1 << i)) == 0) continue; final int sl = i; Icon icon = renderIconBySlot(ctx, sl);
            Object b = h.descriptorBuilderFactory.invoke(null); h.builderTokenMethod.invoke(b, MANAGED_TOKENS[sl]);
            if (icon != null) h.builderIconField.set(b, icon); h.builderLabelField.set(b, MANAGED_LABELS[sl]);
            h.builderRunnableMethod.invoke(b, safeAction(ctx, MANAGED_ERRORS[sl], c -> onAccessPointClicked(sl, c)));
            h.controllerRegisterMethod.invoke(ctrl, h.builderBuildMethod.invoke(b), Boolean.FALSE);
        }
    }

    private static void onAccessPointClicked(int slot, Context c) {
        if (slot == 0) { if (c != null) c.startActivity(buildLaunchIntent(c)); return; }
        if (slot == 1) { RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(c); return; }
        InputMethodService ims = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (slot == 2) { if (ims != null) RamblerVoiceTranslateSheet.toggleFromSecondToolbar(ims); return; }
        if (ims == null) ims = RamblerAtMentionStripRuntime.getActiveService(); if (ims != null) RamblerBanglaAiSheet.toggleFromSecondToolbar(ims);
    }

    static List<String> updateCatalogTokens(Collection<?> orig, boolean r, boolean v, boolean rm) { return updateCatalogTokens(orig, r, v, false, false, rm); }
    static List<String> updateCatalogTokens(Collection<?> orig, boolean r, boolean v, boolean t, boolean rm) { return updateCatalogTokens(orig, r, v, t, false, rm); }
    static List<String> updateCatalogTokens(Collection<?> orig, boolean r, boolean v, boolean t, boolean b, boolean removeDisabled) {
        int mask = (r ? 1 : 0) | (v ? 2 : 0) | (t ? 4 : 0) | (b ? 8 : 0); List<String> res = new ArrayList<>();
        if (orig != null) for (Object val : orig) {
            if (!(val instanceof String str) || res.contains(str)) continue; boolean drop = false;
            if (removeDisabled) for (int i = 0; i < MANAGED_TOKENS.length; i++) if ((mask & (1 << i)) == 0 && MANAGED_TOKENS[i].equals(str)) { drop = true; break; }
            if (!drop) res.add(str);
        }
        for (int i = 0; i < MANAGED_TOKENS.length; i++) if ((mask & (1 << i)) != 0 && !res.contains(MANAGED_TOKENS[i])) res.add(MANAGED_TOKENS[i]);
        return res;
    }

    static List<String> appendToken(Collection<?> orig) { return updateCatalogTokens(orig, true, false, false); }
    static List<String> removeToken(Collection<?> orig) { List<String> r = new ArrayList<>(); if (orig != null) for (Object v : orig) if (v instanceof String s && !TOKEN.equals(s) && !r.contains(s)) r.add(s); return r; }

    private static Icon renderIconBySlot(Context ctx, int slot) {
        try {
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics(); int sz = Math.max(24, Math.round(24f * (dm.density > 0f ? dm.density : 2f)));
            Bitmap bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888); bmp.setDensity(dm.densityDpi); Canvas c = new Canvas(bmp);
            float s = sz / 24f; Paint fill = RamblerWaveformPrimitives.newFillPaint(), stroke = RamblerWaveformPrimitives.newRoundStrokePaint();
            fill.setColor(Color.WHITE); stroke.setColor(Color.WHITE); RectF r = new RectF(); Path p = new Path();
            switch (slot) {
                case 0 -> { float rad = 1.025f * s, cy = 13f * s; for (int i = 0; i < WAVE_XS.length; i++) { float cx = WAVE_XS[i] * s, hh = WAVE_HEIGHTS[i] * 0.5f * s; r.set(cx - rad, cy - hh, cx + rad, cy + hh); c.drawRoundRect(r, rad, rad, fill); } drawSparkle(c, p, 18.4f * s, 5.4f * s, 3.3f * s, 1.05f * s, fill); }
                case 1 -> {
                    stroke.setStrokeWidth(1.75f * s); r.set(2.1f * s, 4.4f * s, 21.9f * s, 19.6f * s); c.drawRoundRect(r, 7.6f * s, 7.6f * s, stroke);
                    float mx = 9.4f * s; r.set(mx - 1.75f * s, 7.4f * s, mx + 1.75f * s, 12.7f * s); c.drawRoundRect(r, 1.75f * s, 1.75f * s, fill);
                    stroke.setStrokeWidth(1.45f * s); r.set(mx - 3.25f * s, 8.5f * s, mx + 3.25f * s, 14.3f * s); c.drawArc(r, 12f, 156f, false, stroke);
                    c.drawLine(mx, 14.3f * s, mx, 16.5f * s, stroke); c.drawLine(mx - 1.7f * s, 16.5f * s, mx + 1.7f * s, 16.5f * s, stroke);
                    drawSparkle(c, p, 16.5f * s, 10.6f * s, 3.1f * s, 0.95f * s, fill); c.drawCircle(16.5f * s, 15.6f * s, 0.95f * s, fill);
                }
                case 2 -> {
                    stroke.setStrokeWidth(1.6f * s); c.drawCircle(9f * s, 9.2f * s, 5.2f * s, stroke); r.set(6.8f * s, 4f * s, 11.2f * s, 14.4f * s); c.drawOval(r, stroke);
                    c.drawLine(3.8f * s, 9.2f * s, 14.2f * s, 9.2f * s, stroke); c.drawLine(12.2f * s, 15.6f * s, 20f * s, 15.6f * s, stroke);
                    c.drawLine(17.8f * s, 13.4f * s, 20f * s, 15.6f * s, stroke); c.drawLine(17.8f * s, 17.8f * s, 20f * s, 15.6f * s, stroke);
                    c.drawLine(12.2f * s, 19.2f * s, 17.8f * s, 19.2f * s, stroke); c.drawLine(14.4f * s, 17f * s, 12.2f * s, 19.2f * s, stroke); c.drawLine(14.4f * s, 21.4f * s, 12.2f * s, 19.2f * s, stroke);
                }
                default -> {
                    stroke.setStrokeWidth(1.65f * s); r.set(2.8f * s, 4f * s, 21.2f * s, 20f * s); c.drawRoundRect(r, 5.2f * s, 5.2f * s, stroke);
                    drawSparkle(c, p, 9.5f * s, 11.4f * s, 4.1f * s, 1.3f * s, fill); drawSparkle(c, p, 16.6f * s, 7.8f * s, 2.1f * s, 0.7f * s, fill);
                    stroke.setStrokeWidth(1.5f * s); c.drawLine(13.6f * s, 15.6f * s, 18.2f * s, 15.6f * s, stroke); c.drawLine(14.8f * s, 12.8f * s, 18.2f * s, 12.8f * s, stroke);
                }
            }
            return Icon.createWithBitmap(bmp);
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to render access point icon " + slot, err); return null; }
    }

    private static void drawSparkle(Canvas c, Path p, float sx, float sy, float oR, float iR, Paint paint) {
        p.rewind(); p.moveTo(sx, sy - oR); p.lineTo(sx + iR, sy - iR); p.lineTo(sx + oR, sy); p.lineTo(sx + iR, sy + iR);
        p.lineTo(sx, sy + oR); p.lineTo(sx - iR, sy + iR); p.lineTo(sx - oR, sy); p.lineTo(sx - iR, sy - iR); p.close(); c.drawPath(p, paint);
    }

    static Icon createRamblerToolbarIcon(Context c) { return renderIconBySlot(c, 0); }
    static Icon createVoiceToolbarIcon(Context c) { return renderIconBySlot(c, 1); }
    public static Icon createVoiceTranslateIcon(Context c) { return renderIconBySlot(c, 2); }
    public static Icon createBanglaAiIcon(Context c) { return renderIconBySlot(c, 3); }
    static Intent buildLaunchIntent(Context c) { return new Intent(c, RamblerEnhancementsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP); }
    private static Runnable safeAction(Context c, String err, Consumer<Context> act) { WeakReference<Context> r = new WeakReference<>(c); return () -> { try { act.accept(r.get()); } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, err, t); } }; }

    private static Method resolveCatalogCopyMethod(ClassLoader ld) {
        if (ld == null) return null; if (cachedCopyMethod != null && cachedCopyLoader == ld) return cachedCopyMethod;
        synchronized (RamblerToolbarAccessPoint.class) {
            if (cachedCopyMethod != null && cachedCopyLoader == ld) return cachedCopyMethod;
            try {
                Class<?> sc = RamblerReflect.classOrNull(RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, ld);
                Method copy = RamblerReflect.findMethod(sc, RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
                if (copy == null || !Modifier.isStatic(copy.getModifiers()) || copy.getReturnType() != sc) return null;
                cachedCopyLoader = ld; return cachedCopyMethod = copy;
            } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to resolve ImmutableSet copy method", err); return null; }
        }
    }

    private static Handles resolveHandles(ClassLoader ld) {
        if (ld == null) return null; if (cachedHandles != null && cachedHandles.loader == ld) return cachedHandles;
        synchronized (RamblerToolbarAccessPoint.class) {
            if (cachedHandles != null && cachedHandles.loader == ld) return cachedHandles;
            try { return cachedHandles = new Handles(ld); } catch (Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to resolve Gboard Access Point handles", e); return null; }
        }
    }

    private static final class Handles {
        final ClassLoader loader; final Class<?> controllerClass;
        final Field controllerOrderHelperField, orderHelperCatalogField, builderIconField, builderLabelField;
        final Method immutableSetCopyMethod, descriptorBuilderFactory, builderTokenMethod, builderRunnableMethod, builderBuildMethod, controllerRegisterMethod;

        Handles(ClassLoader ld) throws Throwable {
            loader = ld; controllerClass = Class.forName(RamblerDynamicConfig.AP_CONTROLLER_CLASS, false, ld);
            Class<?> oh = Class.forName(RamblerDynamicConfig.AP_ORDER_HELPER_CLASS, false, ld), is = Class.forName(RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, false, ld),
                    dc = Class.forName(RamblerDynamicConfig.AP_DESCRIPTOR_CLASS, false, ld), bb = Class.forName(RamblerDynamicConfig.AP_BUILDER_BASE_CLASS, false, ld), bc = Class.forName(RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS, false, ld);
            controllerOrderHelperField = reqField(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD);
            orderHelperCatalogField = reqField(oh, RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD);
            immutableSetCopyMethod = reqMethod(is, null, RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
            descriptorBuilderFactory = reqMethod(dc, null, RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD);
            builderTokenMethod = reqMethod(bc, bb, RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD, String.class);
            builderRunnableMethod = reqMethod(bb, bc, RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD, Runnable.class);
            builderBuildMethod = reqMethod(bb, bc, RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
            builderIconField = reqField(bc, RamblerDynamicConfig.AP_BUILDER_ICON_FIELD); builderLabelField = reqField(bc, RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD);
            controllerRegisterMethod = reqMethod(controllerClass, null, RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD, dc, boolean.class);
        }
        private static Field reqField(Class<?> cls, String name) throws NoSuchFieldException { Field f = RamblerReflect.findField(cls, name); if (f == null) throw new NoSuchFieldException(cls.getName() + "." + name); return f; }
        private static Method reqMethod(Class<?> pri, Class<?> sec, String name, Class<?>... params) throws NoSuchMethodException {
            Method m = RamblerReflect.findMethod(pri, name, params); if (m != null && !Modifier.isAbstract(m.getModifiers())) return m;
            if (sec != null) { m = RamblerReflect.findMethod(sec, name, params); if (m != null && !Modifier.isAbstract(m.getModifiers())) return m; }
            throw new NoSuchMethodException(pri.getName() + "." + name);
        }
    }
}
