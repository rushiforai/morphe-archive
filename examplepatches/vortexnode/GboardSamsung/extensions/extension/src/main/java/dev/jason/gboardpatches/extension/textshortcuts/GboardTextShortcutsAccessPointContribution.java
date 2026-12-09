package dev.jason.gboardpatches.extension.textshortcuts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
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
 * Registers the "Text shortcuts" tile in Gboard's Access Points menu/toolbar
 * using the verified 18.5.4 obfuscated handles (matching GboardManualIncognitoAccessPointSupport).
 */
public final class GboardTextShortcutsAccessPointContribution {
    public static final GboardTextShortcutsAccessPointContribution INSTANCE =
            new GboardTextShortcutsAccessPointContribution();
    public static final String TOKEN = "text_shortcuts";

    private static volatile Handles handles;

    private GboardTextShortcutsAccessPointContribution() {
    }

    public Object extendOrderCatalog(Context context, Object original) {
        try {
            if (!(original instanceof Set<?> collection)) {
                return original;
            }
            Class<?> immutableCollection = Class.forName(
                    "wpa", false, original.getClass().getClassLoader());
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
            active.builderIconField.set(builder, createShortcutIcon(safeContext));
            active.builderLabelTextField.set(
                    builder, dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime.resolveKeyboardTileLabel(safeContext, R.string.gboard_text_shortcuts_title));
            active.builderRunnableMethod.invoke(builder, new OpenAction(safeContext));
            Object descriptor = active.builderBuildMethod.invoke(builder);
            active.controllerRegisterMethod.invoke(controller, descriptor, false);
        } catch (Throwable ignored) {
            // Fail closed on synthetic Access Point registration.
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

    private static Icon createShortcutIcon(Context context) {
        int sizePx = Math.max(24, Math.round(24f * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.8f, sizePx * 0.085f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        Path path = new Path();
        float s = sizePx;
        path.moveTo(s * 0.22f, s * 0.22f);
        path.lineTo(s * 0.50f, s * 0.22f);
        path.lineTo(s * 0.80f, s * 0.52f);
        path.lineTo(s * 0.52f, s * 0.80f);
        path.lineTo(s * 0.22f, s * 0.50f);
        path.close();
        canvas.drawPath(path, paint);

        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(Color.WHITE);
        dot.setStyle(Paint.Style.FILL);
        canvas.drawCircle(s * 0.37f, s * 0.37f, Math.max(1.5f, s * 0.065f), dot);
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
        synchronized (GboardTextShortcutsAccessPointContribution.class) {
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

        OpenAction(Context context) {
            this.contextRef = new WeakReference<>(context);
        }

        @Override
        public void run() {
            GboardTextShortcutsRuntime.showQuickOverlayDialog(contextRef.get());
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

        private Handles(
                ClassLoader classLoader,
                Class<?> controllerClass,
                Method controllerRegisterMethod,
                Field controllerOrderHelperField,
                Field orderMasterCatalogField,
                Method immutableCollectionCopyMethod,
                Method descriptorBuilderFactory,
                Method builderTokenMethod,
                Field builderIconField,
                Field builderLabelTextField,
                Method builderRunnableMethod,
                Method builderBuildMethod) {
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

        static Handles resolve(ClassLoader classLoader) throws Throwable {
            Class<?> controllerClass = Class.forName("mwv", false, classLoader);
            Class<?> descriptorClass = Class.forName("mtr", false, classLoader);
            Class<?> builderClass = Class.forName("mtm", false, classLoader);
            Class<?> orderHelperClass = Class.forName("mwg", false, classLoader);
            Class<?> immutableCollectionClass = Class.forName("wpa", false, classLoader);

            Method controllerRegisterMethod =
                    controllerClass.getDeclaredMethod("g", descriptorClass, boolean.class);
            controllerRegisterMethod.setAccessible(true);

            Field controllerOrderHelperField = controllerClass.getDeclaredField("g");
            controllerOrderHelperField.setAccessible(true);

            Field orderMasterCatalogField = orderHelperClass.getDeclaredField("c");
            orderMasterCatalogField.setAccessible(true);

            Method immutableCollectionCopyMethod =
                    immutableCollectionClass.getDeclaredMethod("n", Collection.class);
            immutableCollectionCopyMethod.setAccessible(true);

            Method descriptorBuilderFactory = descriptorClass.getDeclaredMethod("c");
            descriptorBuilderFactory.setAccessible(true);

            Method builderTokenMethod = builderClass.getDeclaredMethod("l", String.class);
            builderTokenMethod.setAccessible(true);

            Field builderIconField = builderClass.getDeclaredField("c");
            builderIconField.setAccessible(true);

            Field builderLabelTextField = builderClass.getDeclaredField("d");
            builderLabelTextField.setAccessible(true);

            Method builderRunnableMethod = builderClass.getDeclaredMethod("q", Runnable.class);
            builderRunnableMethod.setAccessible(true);

            Method builderBuildMethod = builderClass.getDeclaredMethod("a");
            builderBuildMethod.setAccessible(true);

            return new Handles(
                    classLoader,
                    controllerClass,
                    controllerRegisterMethod,
                    controllerOrderHelperField,
                    orderMasterCatalogField,
                    immutableCollectionCopyMethod,
                    descriptorBuilderFactory,
                    builderTokenMethod,
                    builderIconField,
                    builderLabelTextField,
                    builderRunnableMethod,
                    builderBuildMethod);
        }
    }
}
