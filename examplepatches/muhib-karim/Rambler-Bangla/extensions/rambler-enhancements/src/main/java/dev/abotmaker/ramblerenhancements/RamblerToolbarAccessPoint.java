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
import android.util.DisplayMetrics;
import android.util.Log;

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

/**
 * Registers draggable "Rambler" and "Voice Toolbar" Access Points inside Gboard's 4-dots toolbar
 * drawer so users can pin them onto the top suggestion strip.
 */
public final class RamblerToolbarAccessPoint {
    private static final String TAG = "RamblerEnhancements";
    public static final String TOKEN = "rambler_enhancements";
    public static final String LABEL = "Rambler";
    public static final String VOICE_ORB_TOKEN = "rambler_voice_orb";
    public static final String VOICE_ORB_LABEL = "Voice Toolbar";
    public static final String VOICE_TRANSLATE_TOKEN = "rambler_voice_translate";
    public static final String VOICE_TRANSLATE_LABEL = "Voice Translate";
    public static final String BANGLA_AI_TOKEN = "rambler_bangla_ai";
    public static final String BANGLA_AI_LABEL = "Bangla AI";

    private static final Map<Object, WeakReference<Context>> CONTROLLERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile Handles cachedHandles;
    private static volatile ClassLoader cachedCopyLoader;
    private static volatile Method cachedCopyMethod;

    private RamblerToolbarAccessPoint() {}

    static void clearCacheForTesting() {
        cachedHandles = null;
        cachedCopyLoader = null;
        cachedCopyMethod = null;
        CONTROLLERS.clear();
    }

    static boolean shouldIncludeRambler(Context context) {
        return (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS || !RamblerDynamicConfig.FEATURE_VOICE_ORB)
                && RamblerEnhancementsSettings.readToolbarButtonEnabled(context);
    }

    static boolean shouldIncludeVoiceOrb(Context context) {
        return RamblerDynamicConfig.FEATURE_VOICE_ORB
                && RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(context);
    }

    static boolean shouldIncludeVoiceTranslate(Context context) {
        return context != null
                && RamblerVoiceTranslateSettings.snapshot(context).showButtonUnderStrip;
    }

    static boolean shouldIncludeBanglaAi(Context context) {
        if (context == null) return false;
        RamblerBanglaAiSettings.Snapshot snap = RamblerBanglaAiSettings.snapshot(context);
        return snap.showToolbarButton && (snap.rewriteEnabled || snap.smartRepliesEnabled);
    }

    public static Object includeOrderCatalog(Context context, Object original) {
        try {
            if (context == null || !(original instanceof Collection<?> collection)) return original;
            boolean includeRambler = shouldIncludeRambler(context);
            boolean includeVoiceOrb = shouldIncludeVoiceOrb(context);
            boolean includeTranslate = shouldIncludeVoiceTranslate(context);
            boolean includeBanglaAi = shouldIncludeBanglaAi(context);
            if (!includeRambler && !includeVoiceOrb && !includeTranslate && !includeBanglaAi) return original;
            List<String> values = updateCatalogTokens(
                    collection, includeRambler, includeVoiceOrb, includeTranslate, includeBanglaAi, false);
            if (values.size() == collection.size()) return original;
            ClassLoader loader = original.getClass().getClassLoader();
            if (loader == null) loader = context.getClassLoader();
            Method copyMethod = resolveCatalogCopyMethod(loader);
            if (copyMethod == null) return original;
            Object expanded = copyMethod.invoke(null, values);
            return expanded != null ? expanded : original;
        } catch (Throwable err) {
            logWarningSafely("Failed to include Rambler toolbar access point in catalog", err);
            return original;
        }
    }

    public static void afterControllerCreated(Object controller, Context context) {
        if (controller == null || context == null) return;
        try {
            Context app = context.getApplicationContext();
            Context safeContext = app != null ? app : context;
            CONTROLLERS.put(controller, new WeakReference<>(safeContext));
            applyToController(controller, safeContext);
        } catch (Throwable err) {
            logWarningSafely("Failed to register Rambler toolbar access point", err);
        }
    }

    public static void refreshRegisteredControllers(Context fallbackContext) {
        List<Map.Entry<Object, WeakReference<Context>>> snapshot;
        synchronized (CONTROLLERS) { snapshot = new ArrayList<>(CONTROLLERS.entrySet()); }
        for (Map.Entry<Object, WeakReference<Context>> entry : snapshot) {
            Object controller = entry.getKey();
            Context ctx = entry.getValue() == null ? null : entry.getValue().get();
            if (ctx == null) ctx = fallbackContext;
            if (controller == null || ctx == null) continue;
            try { applyToController(controller, ctx); } catch (Throwable ignored) {}
        }
    }

    private static void applyToController(Object controller, Context context) throws Throwable {
        ClassLoader loader = controller.getClass().getClassLoader();
        if (loader == null) loader = context.getClassLoader();
        Handles handles = resolveHandles(loader);
        if (handles == null || !handles.controllerClass.isInstance(controller)) return;

        boolean includeRambler = shouldIncludeRambler(context);
        boolean includeVoiceOrb = shouldIncludeVoiceOrb(context);
        boolean includeTranslate = shouldIncludeVoiceTranslate(context);
        boolean includeBanglaAi = shouldIncludeBanglaAi(context);
        Object orderHelper = handles.controllerOrderHelperField.get(controller);
        if (orderHelper != null) {
            syncOrderHelperCatalog(
                    handles, orderHelper, includeRambler, includeVoiceOrb, includeTranslate, includeBanglaAi);
        }
        if (includeRambler) {
            registerAccessPoint(handles, controller, TOKEN, createRamblerToolbarIcon(context), LABEL,
                    safeAction(context, "Failed to launch Rambler Enhancements from toolbar", c -> {
                        if (c != null) c.startActivity(buildLaunchIntent(c));
                    }));
        }
        if (includeVoiceOrb) {
            registerAccessPoint(handles, controller, VOICE_ORB_TOKEN, createVoiceToolbarIcon(context),
                    VOICE_ORB_LABEL, safeAction(context,
                            "Failed to toggle Floating Voice Toolbar from access point",
                            RamblerVoiceOrbRuntime::toggleVoiceToolbarMode));
        }
        if (includeTranslate) {
            registerAccessPoint(handles, controller, VOICE_TRANSLATE_TOKEN, createVoiceTranslateIcon(context),
                    VOICE_TRANSLATE_LABEL, safeAction(context,
                            "Failed to toggle Voice Translate sheet from access point",
                            c -> {
                                android.inputmethodservice.InputMethodService ims =
                                        RamblerVoiceOrbRuntime.getActiveInputMethodService();
                                if (ims != null) {
                                    RamblerVoiceTranslateSheet.toggleFromSecondToolbar(ims);
                                }
                            }));
        }
        if (includeBanglaAi) {
            registerAccessPoint(handles, controller, BANGLA_AI_TOKEN, createBanglaAiIcon(context),
                    BANGLA_AI_LABEL, safeAction(context,
                            "Failed to toggle Bangla AI sheet from access point",
                            c -> {
                                android.inputmethodservice.InputMethodService ims =
                                        RamblerVoiceOrbRuntime.getActiveInputMethodService();
                                if (ims == null) {
                                    ims = RamblerAtMentionStripRuntime.getActiveService();
                                }
                                if (ims != null) {
                                    RamblerBanglaAiSheet.toggleFromSecondToolbar(ims);
                                }
                            }));
        }
    }

    private static void registerAccessPoint(Handles handles, Object controller, String token,
            Icon icon, String label, Runnable action) throws Throwable {
        Object builder = handles.descriptorBuilderFactory.invoke(null);
        handles.builderTokenMethod.invoke(builder, token);
        if (icon != null) handles.builderIconField.set(builder, icon);
        handles.builderLabelField.set(builder, label);
        handles.builderRunnableMethod.invoke(builder, action);
        Object descriptor = handles.builderBuildMethod.invoke(builder);
        handles.controllerRegisterMethod.invoke(controller, descriptor, Boolean.FALSE);
    }

    private static void syncOrderHelperCatalog(Handles handles, Object orderHelper,
            boolean includeRambler, boolean includeVoiceOrb, boolean includeVoiceTranslate,
            boolean includeBanglaAi) throws Throwable {
        if (!(handles.orderHelperCatalogField.get(orderHelper) instanceof Collection<?> collection)) return;
        if (collection.contains(TOKEN) == includeRambler
                && collection.contains(VOICE_ORB_TOKEN) == includeVoiceOrb
                && collection.contains(VOICE_TRANSLATE_TOKEN) == includeVoiceTranslate
                && collection.contains(BANGLA_AI_TOKEN) == includeBanglaAi) {
            return;
        }
        List<String> updated = updateCatalogTokens(
                collection, includeRambler, includeVoiceOrb, includeVoiceTranslate,
                includeBanglaAi, true);
        Object replacement = handles.immutableSetCopyMethod.invoke(null, updated);
        if (replacement instanceof Set<?>) handles.orderHelperCatalogField.set(orderHelper, replacement);
    }

    static List<String> updateCatalogTokens(Collection<?> original, boolean includeRambler,
            boolean includeVoiceOrb, boolean removeDisabled) {
        return updateCatalogTokens(original, includeRambler, includeVoiceOrb, false, false, removeDisabled);
    }

    static List<String> updateCatalogTokens(Collection<?> original, boolean includeRambler,
            boolean includeVoiceOrb, boolean includeVoiceTranslate, boolean removeDisabled) {
        return updateCatalogTokens(
                original, includeRambler, includeVoiceOrb, includeVoiceTranslate, false, removeDisabled);
    }

    static List<String> updateCatalogTokens(Collection<?> original, boolean includeRambler,
            boolean includeVoiceOrb, boolean includeVoiceTranslate, boolean includeBanglaAi,
            boolean removeDisabled) {
        List<String> result = new ArrayList<>();
        if (original != null) {
            for (Object value : original) {
                if (!(value instanceof String str) || result.contains(str)) continue;
                if (removeDisabled && !includeRambler && TOKEN.equals(str)) continue;
                if (removeDisabled && !includeVoiceOrb && VOICE_ORB_TOKEN.equals(str)) continue;
                if (removeDisabled && !includeVoiceTranslate && VOICE_TRANSLATE_TOKEN.equals(str)) continue;
                if (removeDisabled && !includeBanglaAi && BANGLA_AI_TOKEN.equals(str)) continue;
                result.add(str);
            }
        }
        if (includeRambler && !result.contains(TOKEN)) result.add(TOKEN);
        if (includeVoiceOrb && !result.contains(VOICE_ORB_TOKEN)) result.add(VOICE_ORB_TOKEN);
        if (includeVoiceTranslate && !result.contains(VOICE_TRANSLATE_TOKEN)) result.add(VOICE_TRANSLATE_TOKEN);
        if (includeBanglaAi && !result.contains(BANGLA_AI_TOKEN)) result.add(BANGLA_AI_TOKEN);
        return result;
    }

    static List<String> appendToken(Collection<?> original) {
        return updateCatalogTokens(original, true, false, false);
    }

    static List<String> removeToken(Collection<?> original) {
        List<String> result = new ArrayList<>();
        if (original != null) {
            for (Object value : original) {
                if (value instanceof String str && !TOKEN.equals(str) && !result.contains(str)) {
                    result.add(str);
                }
            }
        }
        return result;
    }

    @FunctionalInterface
    private interface IconPainter {
        void draw(Canvas canvas, float scale, Paint fill);
    }

    private static Icon renderIcon(Context context, String errMsg, IconPainter painter) {
        try {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            float density = dm.density > 0f ? dm.density : 2.0f;
            int sizePx = Math.max(24, Math.round(24f * density));
            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            bitmap.setDensity(dm.densityDpi);
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(Color.WHITE);
            fill.setStyle(Paint.Style.FILL);
            painter.draw(new Canvas(bitmap), sizePx / 24.0f, fill);
            return Icon.createWithBitmap(bitmap);
        } catch (Throwable err) {
            logWarningSafely(errMsg, err);
            return null;
        }
    }

    private static void drawSparkle(Canvas canvas, float sx, float sy, float outerR, float innerR, Paint paint) {
        Path star = new Path();
        star.moveTo(sx, sy - outerR);
        star.lineTo(sx + innerR, sy - innerR);
        star.lineTo(sx + outerR, sy);
        star.lineTo(sx + innerR, sy + innerR);
        star.lineTo(sx, sy + outerR);
        star.lineTo(sx - innerR, sy + innerR);
        star.lineTo(sx - outerR, sy);
        star.lineTo(sx - innerR, sy - innerR);
        star.close();
        canvas.drawPath(star, paint);
    }

    /** Draws a 24dp monochrome waveform + Rambler sparkle icon tinted by Gboard's toolbar. */
    static Icon createRamblerToolbarIcon(Context context) {
        return renderIcon(context, "Failed to render Rambler toolbar icon", (canvas, scale, fill) -> {
            float radius = 1.025f * scale;
            float centerY = 13.0f * scale;
            float[] xs = {4.3f, 7.75f, 11.2f, 14.65f, 18.1f};
            float[] heights = {5.2f, 10.6f, 14.6f, 8.6f, 4.8f};
            RectF rect = new RectF();
            for (int i = 0; i < xs.length; i++) {
                float cx = xs[i] * scale, halfH = heights[i] * 0.5f * scale;
                rect.set(cx - radius, centerY - halfH, cx + radius, centerY + halfH);
                canvas.drawRoundRect(rect, radius, radius, fill);
            }
            drawSparkle(canvas, 18.4f * scale, 5.4f * scale, 3.3f * scale, 1.05f * scale, fill);
        });
    }

    private static Paint createStrokePaint() {
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.WHITE);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        return stroke;
    }

    /** Draws a 24dp monochrome floating-toolbar pill + Rambler+ mic-sparkle icon. */
    static Icon createVoiceToolbarIcon(Context context) {
        return renderIcon(context, "Failed to render Voice Toolbar icon", (canvas, scale, fill) -> {
            Paint stroke = createStrokePaint();

            stroke.setStrokeWidth(1.75f * scale);
            canvas.drawRoundRect(
                    new RectF(2.1f * scale, 4.4f * scale, 21.9f * scale, 19.6f * scale),
                    7.6f * scale, 7.6f * scale, stroke);

            float micCx = 9.4f * scale;
            canvas.drawRoundRect(
                    new RectF(micCx - 1.75f * scale, 7.4f * scale, micCx + 1.75f * scale, 12.7f * scale),
                    1.75f * scale, 1.75f * scale, fill);

            stroke.setStrokeWidth(1.45f * scale);
            canvas.drawArc(
                    new RectF(micCx - 3.25f * scale, 8.5f * scale, micCx + 3.25f * scale, 14.3f * scale),
                    12f, 156f, false, stroke);
            canvas.drawLine(micCx, 14.3f * scale, micCx, 16.5f * scale, stroke);
            canvas.drawLine(micCx - 1.7f * scale, 16.5f * scale, micCx + 1.7f * scale, 16.5f * scale, stroke);

            drawSparkle(canvas, 16.5f * scale, 10.6f * scale, 3.1f * scale, 0.95f * scale, fill);
            canvas.drawCircle(16.5f * scale, 15.6f * scale, 0.95f * scale, fill);
        });
    }

    /** Draws a 24dp monochrome globe + speech-translation arrow icon tinted by the toolbar. */
    public static Icon createVoiceTranslateIcon(Context context) {
        return renderIcon(context, "Failed to render Voice Translate icon", (canvas, scale, fill) -> {
            Paint stroke = createStrokePaint();
            stroke.setStrokeWidth(1.6f * scale);
            canvas.drawCircle(9.0f * scale, 9.2f * scale, 5.2f * scale, stroke);
            canvas.drawOval(new RectF(6.8f * scale, 4.0f * scale, 11.2f * scale, 14.4f * scale), stroke);
            canvas.drawLine(3.8f * scale, 9.2f * scale, 14.2f * scale, 9.2f * scale, stroke);

            // Bidirectional speech-translate arrows bottom right
            canvas.drawLine(12.2f * scale, 15.6f * scale, 20.0f * scale, 15.6f * scale, stroke);
            canvas.drawLine(17.8f * scale, 13.4f * scale, 20.0f * scale, 15.6f * scale, stroke);
            canvas.drawLine(17.8f * scale, 17.8f * scale, 20.0f * scale, 15.6f * scale, stroke);
            canvas.drawLine(12.2f * scale, 19.2f * scale, 17.8f * scale, 19.2f * scale, stroke);
            canvas.drawLine(14.4f * scale, 17.0f * scale, 12.2f * scale, 19.2f * scale, stroke);
            canvas.drawLine(14.4f * scale, 21.4f * scale, 12.2f * scale, 19.2f * scale, stroke);
        });
    }

    /** Draws a 24dp monochrome AI sparkle + rewrite badge icon tinted by the toolbar. */
    public static Icon createBanglaAiIcon(Context context) {
        return renderIcon(context, "Failed to render Bangla AI icon", (canvas, scale, fill) -> {
            Paint stroke = createStrokePaint();
            stroke.setStrokeWidth(1.65f * scale);
            canvas.drawRoundRect(
                    new RectF(2.8f * scale, 4.0f * scale, 21.2f * scale, 20.0f * scale),
                    5.2f * scale, 5.2f * scale, stroke);
            // Primary AI sparkle + secondary micro-sparkle + rewrite line accents
            drawSparkle(canvas, 9.5f * scale, 11.4f * scale, 4.1f * scale, 1.3f * scale, fill);
            drawSparkle(canvas, 16.6f * scale, 7.8f * scale, 2.1f * scale, 0.7f * scale, fill);
            stroke.setStrokeWidth(1.5f * scale);
            canvas.drawLine(13.6f * scale, 15.6f * scale, 18.2f * scale, 15.6f * scale, stroke);
            canvas.drawLine(14.8f * scale, 12.8f * scale, 18.2f * scale, 12.8f * scale, stroke);
        });
    }

    static Intent buildLaunchIntent(Context context) {
        return new Intent(context, RamblerEnhancementsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    private static Runnable safeAction(Context context, String errMsg, Consumer<Context> action) {
        WeakReference<Context> ref = new WeakReference<>(context);
        return () -> {
            try { action.accept(ref.get()); } catch (Throwable err) { logWarningSafely(errMsg, err); }
        };
    }

    private static Method resolveCatalogCopyMethod(ClassLoader loader) {
        if (loader == null) return null;
        Method current = cachedCopyMethod;
        if (current != null && cachedCopyLoader == loader) return current;
        synchronized (RamblerToolbarAccessPoint.class) {
            current = cachedCopyMethod;
            if (current != null && cachedCopyLoader == loader) return current;
            try {
                Class<?> setClass = Class.forName(RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, false, loader);
                Method copy = setClass.getDeclaredMethod(
                        RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
                if (!Modifier.isStatic(copy.getModifiers()) || copy.getReturnType() != setClass) return null;
                copy.setAccessible(true);
                cachedCopyLoader = loader;
                cachedCopyMethod = copy;
                return copy;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve ImmutableSet copy method", err);
                return null;
            }
        }
    }

    private static Handles resolveHandles(ClassLoader loader) {
        if (loader == null) return null;
        Handles current = cachedHandles;
        if (current != null && current.loader == loader) return current;
        synchronized (RamblerToolbarAccessPoint.class) {
            current = cachedHandles;
            if (current != null && current.loader == loader) return current;
            try {
                Handles resolved = new Handles(loader);
                cachedHandles = resolved;
                return resolved;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve Gboard Access Point handles", err);
                return null;
            }
        }
    }

    private static final class Handles {
        final ClassLoader loader;
        final Class<?> controllerClass;
        final Field controllerOrderHelperField, orderHelperCatalogField, builderIconField, builderLabelField;
        final Method immutableSetCopyMethod, descriptorBuilderFactory, builderTokenMethod,
                builderRunnableMethod, builderBuildMethod, controllerRegisterMethod;

        Handles(ClassLoader loader) throws Throwable {
            this.loader = loader;
            this.controllerClass = Class.forName(RamblerDynamicConfig.AP_CONTROLLER_CLASS, false, loader);
            Class<?> orderHelperClass = Class.forName(RamblerDynamicConfig.AP_ORDER_HELPER_CLASS, false, loader);
            Class<?> immutableSetClass = Class.forName(RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, false, loader);
            Class<?> descriptorClass = Class.forName(RamblerDynamicConfig.AP_DESCRIPTOR_CLASS, false, loader);
            Class<?> builderBase = Class.forName(RamblerDynamicConfig.AP_BUILDER_BASE_CLASS, false, loader);
            Class<?> builderConcrete = Class.forName(RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS, false, loader);

            this.controllerOrderHelperField = findField(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD);
            this.orderHelperCatalogField = findField(orderHelperClass, RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD);
            this.immutableSetCopyMethod = declaredMethod(
                    immutableSetClass, RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
            this.descriptorBuilderFactory = declaredMethod(
                    descriptorClass, RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD);
            this.builderTokenMethod = findMethod(
                    builderConcrete, builderBase, RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD, String.class);
            this.builderRunnableMethod = findMethod(
                    builderBase, builderConcrete, RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD, Runnable.class);
            this.builderBuildMethod = findMethod(
                    builderBase, builderConcrete, RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
            this.builderIconField = findField(builderConcrete, RamblerDynamicConfig.AP_BUILDER_ICON_FIELD);
            this.builderLabelField = findField(builderConcrete, RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD);
            this.controllerRegisterMethod = declaredMethod(
                    controllerClass, RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD,
                    descriptorClass, boolean.class);
        }

        private static Method declaredMethod(Class<?> cls, String name, Class<?>... params)
                throws NoSuchMethodException {
            Method m = cls.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        }

        private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {}
            }
            throw new NoSuchFieldException(cls.getName() + "." + name);
        }

        private static Method findMethod(Class<?> primary, Class<?> secondary, String name, Class<?>... params)
                throws NoSuchMethodException {
            for (Class<?> owner : new Class<?>[]{primary, secondary}) {
                for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        Method m = c.getDeclaredMethod(name, params);
                        if (!Modifier.isAbstract(m.getModifiers())) {
                            m.setAccessible(true);
                            return m;
                        }
                    } catch (NoSuchMethodException ignored) {}
                }
            }
            throw new NoSuchMethodException(primary.getName() + "." + name);
        }
    }

    private static void logWarningSafely(String message, Throwable err) {
        try { Log.w(TAG, message, err); } catch (Throwable ignored) {}
    }
}
