package dev.jason.gboardpatches.extension.accesspoint;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Registers the "GigaAM" quick-access tile in Gboard's Access Points menu/toolbar.
 * Tapping the tile opens GigaAM voice settings directly.
 */
public final class GboardGigaAmAccessPointContribution {
    public static final GboardGigaAmAccessPointContribution INSTANCE =
            new GboardGigaAmAccessPointContribution();
    public static final String TOKEN = "gigaam_settings";
    private static final String VOICE_SETTINGS_ACTIVITY =
            "dev.electroundead.gboardvoice.VoiceSettingsActivity";

    private static volatile Handles handles;

    private GboardGigaAmAccessPointContribution() {
    }

    private static boolean isVoiceAvailable(Context context) {
        if (context == null) return false;
        try {
            Class.forName(VOICE_SETTINGS_ACTIVITY, false, context.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public Object extendOrderCatalog(Context context, Object original) {
        if (!isVoiceAvailable(context)) {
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
            if (values.size() != collection.size() || values.contains(TOKEN)) {
                return original;
            }
            values.add(TOKEN);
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
            if (controller == null || context == null || !isVoiceAvailable(context)) {
                return;
            }
            Context application = context.getApplicationContext();
            Context safeContext = application != null ? application : context;
            Handles active = handles(controller.getClass().getClassLoader());
            if (!active.controllerClass.isInstance(controller)) {
                return;
            }
            ensureTokenInCatalog(active, controller);
            Object builder = active.descriptorBuilderFactory.invoke(null);
            active.builderTokenMethod.invoke(builder, TOKEN);
            active.builderIconField.set(builder, createMicIcon(safeContext));
            active.builderLabelTextField.set(builder, "GigaAM");
            active.builderRunnableMethod.invoke(builder, new OpenAction(safeContext));
            Object descriptor = active.builderBuildMethod.invoke(builder);
            active.controllerRegisterMethod.invoke(controller, descriptor, false);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureTokenInCatalog(Handles active, Object controller) {
        try {
            Object orderHelper = active.controllerOrderHelperField.get(controller);
            if (orderHelper == null) return;
            Object original = active.orderMasterCatalogField.get(orderHelper);
            if (!(original instanceof Collection<?> collection) || collection.contains(TOKEN)) {
                return;
            }
            List<String> updated = copyStrings(collection);
            updated.add(TOKEN);
            Object replacement = active.immutableCollectionCopyMethod.invoke(null, updated);
            active.orderMasterCatalogField.set(orderHelper, replacement);
        } catch (Throwable ignored) {
        }
    }

    private static Icon createMicIcon(Context context) {
        int sizePx = Math.max(24, Math.round(24f * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(Paint.Style.FILL);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.WHITE);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(2f, sizePx * 0.085f));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        float s = sizePx;
        // Mic capsule
        canvas.drawRoundRect(new RectF(s * 0.37f, s * 0.14f, s * 0.63f, s * 0.56f), s * 0.13f, s * 0.13f, fill);
        // Mic cradle arc
        canvas.drawArc(new RectF(s * 0.24f, s * 0.28f, s * 0.76f, s * 0.68f), 0f, 180f, false, stroke);
        // Stem and base
        canvas.drawLine(s * 0.50f, s * 0.68f, s * 0.50f, s * 0.84f, stroke);
        canvas.drawLine(s * 0.34f, s * 0.84f, s * 0.66f, s * 0.84f, stroke);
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
        synchronized (GboardGigaAmAccessPointContribution.class) {
            current = handles;
            if (current == null || current.classLoader != classLoader) {
                current = Handles.resolve(classLoader);
                handles = current;
            }
            return current;
        }
    }

    private static final class OpenAction implements Runnable {
        private final WeakReference<Context> contextRef;
        OpenAction(Context context) { this.contextRef = new WeakReference<>(context); }
        @Override
        public void run() {
            Context ctx = contextRef.get();
            if (ctx == null) return;
            try {
                Intent intent = new Intent();
                intent.setClassName(ctx.getPackageName(), VOICE_SETTINGS_ACTIVITY);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(intent);
            } catch (Throwable ignored) {
            }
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