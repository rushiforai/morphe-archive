package dev.jason.gboardpatches.extension.accesspoint;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Icon;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Registers two draggable TTS quick-access tiles in Gboard's Access Points menu/toolbar:
 * <ul>
 *     <li>{@link #TOKEN_READ_ALOUD}: taps to speak/stop selection, field text, or clipboard
 *         ({@code TtsBridge.speakOrStopFromAccessPoint}); long-press opens the inline Material 3
 *         TTS quick menu directly over the keyboard.</li>
 *     <li>{@link #TOKEN_TTS_STUDIO}: opens {@code TtsSettingsActivity} (TTS Studio) directly.</li>
 * </ul>
 */
public final class GboardTtsAccessPointContribution {
    public static final GboardTtsAccessPointContribution INSTANCE =
            new GboardTtsAccessPointContribution();
    public static final String TOKEN_READ_ALOUD = "gboard_asr_tts_speak";
    public static final String TOKEN_TTS_STUDIO = "gboard_asr_tts_settings";

    private static final String TTS_BRIDGE_CLASS =
            "dev.electroundead.gboardvoice.tts.TtsBridge";
    private static final String TTS_SETTINGS_ACTIVITY =
            "dev.electroundead.gboardvoice.tts.TtsSettingsActivity";

    private static volatile Handles handles;

    private GboardTtsAccessPointContribution() {
    }

    private static boolean isTtsAvailable(Context context) {
        if (context == null) return false;
        try {
            Class.forName(TTS_BRIDGE_CLASS, false, context.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRussian() {
        try {
            Locale loc = Locale.getDefault();
            return loc != null && "ru".equalsIgnoreCase(loc.getLanguage());
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void speakOrStop(Context context) {
        if (context == null) return;
        try {
            Class<?> bridge = Class.forName(TTS_BRIDGE_CLASS, false, context.getClassLoader());
            Method m = bridge.getMethod("speakOrStopFromAccessPoint", Context.class);
            m.invoke(null, context);
        } catch (Throwable ignored) {
        }
    }

    public static void openQuickMenu(Context context) {
        if (context == null) return;
        try {
            Class<?> bridge = Class.forName(TTS_BRIDGE_CLASS, false, context.getClassLoader());
            Method m = bridge.getMethod("showQuickMenuFromAccessPoint", Context.class);
            m.invoke(null, context);
        } catch (Throwable ignored) {
            openTtsStudio(context);
        }
    }

    public static void openTtsStudio(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent();
            intent.setClassName(context.getPackageName(), TTS_SETTINGS_ACTIVITY);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    public Object extendOrderCatalog(Context context, Object original) {
        if (!isTtsAvailable(context)) {
            return original;
        }
        try {
            if (!(original instanceof Set<?> collection)) {
                return original;
            }
            Class<?> immutableCollection = Class.forName(
                    "xaf", false, original.getClass().getClassLoader());
            if (!immutableCollection.isInstance(original)) {
                return original;
            }
            List<String> values = copyStrings(collection);
            if (values.size() != collection.size()) {
                return original;
            }
            boolean changed = false;
            if (!values.contains(TOKEN_READ_ALOUD)) {
                values.add(TOKEN_READ_ALOUD);
                changed = true;
            }
            if (!values.contains(TOKEN_TTS_STUDIO)) {
                values.add(TOKEN_TTS_STUDIO);
                changed = true;
            }
            if (!changed) {
                return original;
            }
            Method copy = immutableCollection.getDeclaredMethod("n", Collection.class);
            if (copy.getReturnType() != immutableCollection
                    || !Modifier.isStatic(copy.getModifiers())) {
                return original;
            }
            copy.setAccessible(true);
            return copy.invoke(null, values);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public void register(Object controller, Context context) {
        try {
            if (controller == null || context == null || !isTtsAvailable(context)) {
                return;
            }
            Context application = context.getApplicationContext();
            Context safeContext = application != null ? application : context;
            Handles active = handles(controller.getClass().getClassLoader());
            if (!active.controllerClass.isInstance(controller)) {
                return;
            }
            ensureTokensInCatalog(active, controller);
            boolean ru = isRussian();

            registerOne(active, controller,
                    TOKEN_READ_ALOUD,
                    ru ? "\u041e\u0437\u0432\u0443\u0447\u043a\u0430" : "Read aloud",
                    createSpeakerIcon(safeContext),
                    new SpeakAction(safeContext));

            registerOne(active, controller,
                    TOKEN_TTS_STUDIO,
                    ru ? "\u0421\u0442\u0443\u0434\u0438\u044f TTS" : "TTS Studio",
                    createWaveStudioIcon(safeContext),
                    new OpenStudioAction(safeContext));
        } catch (Throwable ignored) {
        }
    }

    private static void registerOne(
            Handles active, Object controller, String token, String label, Icon icon, Runnable action)
            throws Throwable {
        Object builder = active.descriptorBuilderFactory.invoke(null);
        active.builderTokenMethod.invoke(builder, token);
        active.builderIconField.set(builder, icon);
        active.builderLabelTextField.set(builder, label);
        active.builderRunnableMethod.invoke(builder, action);
        Object descriptor = active.builderBuildMethod.invoke(builder);
        active.controllerRegisterMethod.invoke(controller, descriptor, false);
    }

    private static void ensureTokensInCatalog(Handles active, Object controller) {
        try {
            Object orderHelper = active.controllerOrderHelperField.get(controller);
            if (orderHelper == null) return;
            Object original = active.orderMasterCatalogField.get(orderHelper);
            if (!(original instanceof Collection<?> collection)) {
                return;
            }
            List<String> updated = copyStrings(collection);
            boolean changed = false;
            if (!updated.contains(TOKEN_READ_ALOUD)) {
                updated.add(TOKEN_READ_ALOUD);
                changed = true;
            }
            if (!updated.contains(TOKEN_TTS_STUDIO)) {
                updated.add(TOKEN_TTS_STUDIO);
                changed = true;
            }
            if (!changed) return;
            Object replacement = active.immutableCollectionCopyMethod.invoke(null, updated);
            active.orderMasterCatalogField.set(orderHelper, replacement);
        } catch (Throwable ignored) {
        }
    }

    private static Icon createSpeakerIcon(Context context) {
        int sizePx = Math.max(24, Math.round(24f * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        float s = sizePx;

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(Paint.Style.FILL);

        // Speaker body + flared cone
        Path cone = new Path();
        cone.moveTo(s * 0.14f, s * 0.38f);
        cone.lineTo(s * 0.31f, s * 0.38f);
        cone.lineTo(s * 0.52f, s * 0.20f);
        cone.lineTo(s * 0.52f, s * 0.80f);
        cone.lineTo(s * 0.31f, s * 0.62f);
        cone.lineTo(s * 0.14f, s * 0.62f);
        cone.close();
        canvas.drawPath(cone, fill);

        // Two sound wave arcs
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.WHITE);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(2f, s * 0.08f));
        stroke.setStrokeCap(Paint.Cap.ROUND);

        canvas.drawArc(new RectF(s * 0.44f, s * 0.32f, s * 0.72f, s * 0.68f), -42f, 84f, false, stroke);
        canvas.drawArc(new RectF(s * 0.46f, s * 0.18f, s * 0.88f, s * 0.82f), -44f, 88f, false, stroke);
        return Icon.createWithBitmap(bitmap);
    }

    private static Icon createWaveStudioIcon(Context context) {
        int sizePx = Math.max(24, Math.round(24f * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        float s = sizePx;

        Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        bar.setColor(Color.WHITE);
        bar.setStyle(Paint.Style.FILL);
        float w = s * 0.11f;
        float r = w * 0.5f;

        // 4-bar equalizer / voice waveform glyph
        float[][] bars = {
                {0.17f, 0.36f, 0.64f},
                {0.36f, 0.18f, 0.82f},
                {0.55f, 0.27f, 0.73f},
                {0.74f, 0.40f, 0.60f}
        };
        for (float[] b : bars) {
            canvas.drawRoundRect(new RectF(s * b[0], s * b[1], s * b[0] + w, s * b[2]), r, r, bar);
        }
        return Icon.createWithBitmap(bitmap);
    }

    private static List<String> copyStrings(Collection<?> values) {
        List<String> result = new ArrayList<>();
        if (values != null) {
            for (Object value : values) {
                if (value instanceof String stringValue && !result.contains(stringValue)) {
                    result.add(stringValue);
                }
            }
        }
        return result;
    }

    private static Handles handles(ClassLoader classLoader) throws Throwable {
        Handles current = handles;
        if (current != null && current.classLoader == classLoader) {
            return current;
        }
        synchronized (GboardTtsAccessPointContribution.class) {
            current = handles;
            if (current == null || current.classLoader != classLoader) {
                current = Handles.resolve(classLoader);
                handles = current;
            }
            return current;
        }
    }

    private static final class SpeakAction implements Runnable {
        private final WeakReference<Context> contextRef;
        SpeakAction(Context context) { this.contextRef = new WeakReference<>(context); }
        @Override
        public void run() {
            speakOrStop(contextRef.get());
        }
    }

    private static final class OpenStudioAction implements Runnable {
        private final WeakReference<Context> contextRef;
        OpenStudioAction(Context context) { this.contextRef = new WeakReference<>(context); }
        @Override
        public void run() {
            openTtsStudio(contextRef.get());
        }
    }

    private static final class Handles {
        final ClassLoader classLoader;
        final Class<?> controllerClass;
        final Method controllerRegisterMethod;
        final Field controllerOrderHelperField;
        final Field orderMasterCatalogField;
        final Method immutableCollectionCopyMethod;
        final Method descriptorBuilderFactory;
        final Method builderTokenMethod;
        final Field builderIconField;
        final Field builderLabelTextField;
        final Method builderRunnableMethod;
        final Method builderBuildMethod;

        private Handles(ClassLoader classLoader, Class<?> controllerClass, Method controllerRegisterMethod,
                Field controllerOrderHelperField, Field orderMasterCatalogField,
                Method immutableCollectionCopyMethod, Method descriptorBuilderFactory,
                Method builderTokenMethod, Field builderIconField, Field builderLabelTextField,
                Method builderRunnableMethod, Method builderBuildMethod) {
            this.classLoader = classLoader;
            this.controllerClass = controllerClass;
            this.controllerRegisterMethod = controllerRegisterMethod;
            this.controllerOrderHelperField = controllerOrderHelperField;
            this.orderMasterCatalogField = orderMasterCatalogField;
            this.immutableCollectionCopyMethod = immutableCollectionCopyMethod;
            this.descriptorBuilderFactory = descriptorBuilderFactory;
            this.builderTokenMethod = builderTokenMethod;
            this.builderIconField = builderIconField;
            this.builderLabelTextField = builderLabelTextField;
            this.builderRunnableMethod = builderRunnableMethod;
            this.builderBuildMethod = builderBuildMethod;
        }

        static Handles resolve(ClassLoader loader) throws Throwable {
            Class<?> controllerClass = Class.forName("myf", false, loader);
            Class<?> orderHelperClass = Class.forName("mxq", false, loader);
            Class<?> immutableCollectionClass = Class.forName("xaf", false, loader);
            Class<?> descriptorClass = Class.forName("mvd", false, loader);
            Class<?> builderClass = Class.forName("muy", false, loader);

            Method registerMethod = controllerClass.getDeclaredMethod("g", descriptorClass, boolean.class);
            registerMethod.setAccessible(true);
            Field orderHelperField = controllerClass.getDeclaredField("g");
            orderHelperField.setAccessible(true);
            Field masterCatalogField = orderHelperClass.getDeclaredField("b");
            masterCatalogField.setAccessible(true);
            Method copyMethod = immutableCollectionClass.getDeclaredMethod("n", Collection.class);
            copyMethod.setAccessible(true);
            Method builderFactory = descriptorClass.getDeclaredMethod("c");
            builderFactory.setAccessible(true);
            Method tokenMethod = builderClass.getDeclaredMethod("l", String.class);
            tokenMethod.setAccessible(true);
            Field iconField = builderClass.getDeclaredField("c");
            iconField.setAccessible(true);
            Field labelTextField = builderClass.getDeclaredField("d");
            labelTextField.setAccessible(true);
            Method runnableMethod = builderClass.getDeclaredMethod("q", Runnable.class);
            runnableMethod.setAccessible(true);
            Method buildMethod = builderClass.getDeclaredMethod("a");
            buildMethod.setAccessible(true);

            return new Handles(loader, controllerClass, registerMethod, orderHelperField,
                    masterCatalogField, copyMethod, builderFactory, tokenMethod,
                    iconField, labelTextField, runnableMethod, buildMethod);
        }
    }
}
