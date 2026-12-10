package dev.jason.gboardpatches.extension.autofill;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Icon;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Registers the "Autofill" quick-access tile in Gboard's Access Points menu/toolbar.
 */
public final class GboardAutofillAccessPointContribution {
    public static final GboardAutofillAccessPointContribution INSTANCE =
            new GboardAutofillAccessPointContribution();
    public static final String TOKEN = "autofill_toolbar";

    private static volatile Handles handles;

    private GboardAutofillAccessPointContribution() {
    }

    public Object extendOrderCatalog(Context context, Object original) {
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
            if (controller == null || context == null) {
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
            active.builderIconField.set(builder, createKeyIcon(safeContext));
            active.builderLabelTextField.set(
                    builder, dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime.resolveKeyboardTileLabel(safeContext, R.string.gboard_patches_autofill_tile_label));
            active.builderRunnableMethod.invoke(builder, new TriggerAction(safeContext));
            Object descriptor = active.builderBuildMethod.invoke(builder);
            active.controllerRegisterMethod.invoke(controller, descriptor, false);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureTokenInCatalog(Handles active, Object controller) {
        try {
            Object orderHelper = active.controllerOrderHelperField.get(controller);
            if (orderHelper == null) {
                return;
            }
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

    private static Icon createKeyIcon(Context context) {
        int sizePx = Math.max(24, Math.round(24f * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.WHITE);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(2f, sizePx * 0.095f));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        float s = sizePx;
        float bowCx = s * 0.31f;
        float bowCy = s * 0.50f;
        float bowR = s * 0.17f;
        canvas.drawCircle(bowCx, bowCy, bowR, stroke);

        float shaftStartX = bowCx + bowR;
        float shaftEndX = s * 0.86f;
        canvas.drawLine(shaftStartX, bowCy, shaftEndX, bowCy, stroke);
        // Two teeth on the right side of the key
        canvas.drawLine(s * 0.68f, bowCy, s * 0.68f, s * 0.66f, stroke);
        canvas.drawLine(s * 0.83f, bowCy, s * 0.83f, s * 0.68f, stroke);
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
        synchronized (GboardAutofillAccessPointContribution.class) {
            current = handles;
            if (current == null || current.classLoader != classLoader) {
                current = Handles.resolve(classLoader);
                handles = current;
            }
            return current;
        }
    }

    private static final class TriggerAction implements Runnable {
        private final WeakReference<Context> contextRef;

        TriggerAction(Context context) {
            this.contextRef = new WeakReference<>(context);
        }

        @Override
        public void run() {
            GboardAutofillRuntime.triggerAutofill(contextRef.get());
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
                    masterCatalogField, copyMethod, builderFactory, tokenMethod, iconField,
                    labelTextField, runnableMethod, buildMethod);
        }
    }
}
