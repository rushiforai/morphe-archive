package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.Context;
import android.graphics.drawable.Icon;
import java.lang.reflect.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Draggable Access Point in Gboard's primary toolbar that instantly toggles the Second Toolbar Row. */
public final class GboardSecondToolbarToggleAccessPointContribution {
    public static final String TOKEN = GboardSecondToolbarConfig.TOOLBAR_TOGGLE_TOKEN;
    static final String ENGLISH_LABEL = "Second Toolbar";
    public static final GboardSecondToolbarToggleAccessPointContribution INSTANCE = new GboardSecondToolbarToggleAccessPointContribution();
    private static volatile Handles handles;

    private GboardSecondToolbarToggleAccessPointContribution() {}

    public Object extendOrderCatalog(Context context, Object original) {
        try {
            if (!(original instanceof Collection<?> stock) || !GboardSecondToolbarLifecycleRuntime.isToolbarToggleEnabled(context)) return original;
            prepare(context.getClassLoader());
            Class<?> catalog = GboardReflect.classOrNull("wpa", original.getClass().getClassLoader());
            Method copy = catalog == null ? null : GboardReflect.findMethod(catalog, "n", Collection.class);
            return copy == null ? original : copy.invoke(null, appendToken(stock));
        } catch (Throwable ignored) { return original; }
    }

    public static synchronized void prepare(ClassLoader loader) throws ReflectiveOperationException {
        if (handles == null || handles.loader != loader) handles = new Handles(loader);
    }

    public void register(Object controller, Context context) throws Throwable {
        if (controller == null || context == null || !GboardSecondToolbarLifecycleRuntime.isToolbarToggleEnabled(context)) return;
        prepare(controller.getClass().getClassLoader());
        Icon icon = GboardSecondToolbarToggleIcon.createIcon(context); if (icon == null) return;
        String label = GboardSettingsText.packagedOrDefault(context, R.string.gboard_patches_second_toolbar_toggle_ap_label, ENGLISH_LABEL);
        handles.register(controller, TOKEN, icon, label, () -> {
            try { GboardSecondToolbarLifecycleRuntime.ensureToolbarHostInstalled(); GboardSecondToolbarRuntime.toggleLive(); } catch (Throwable ignored) {}
        });
    }

    static List<String> appendToken(Collection<?> stock) {
        List<String> result = new ArrayList<>();
        if (stock != null) for (Object v : stock) if (v instanceof String s && !result.contains(s)) result.add(s);
        if (!result.contains(TOKEN)) result.add(TOKEN);
        return result;
    }

    static final class Handles {
        final ClassLoader loader;
        final Method factory, token, icon, runnable, build, register;
        final Field iconObject, title;

        Handles(ClassLoader loader) throws ReflectiveOperationException {
            this.loader = loader;
            Class<?> descriptor = reqClass(loader, "mtr"), builder = reqClass(loader, "mtm"), controller = reqClass(loader, "mwv");
            factory = method(descriptor, "c", builder, true); token = method(builder, "l", void.class, false, String.class);
            icon = method(builder, "i", void.class, false, int.class); runnable = method(builder, "q", void.class, false, Runnable.class);
            build = method(builder, "a", descriptor, false); register = method(controller, "g", void.class, false, descriptor, boolean.class);
            iconObject = field(builder, "c", Icon.class); title = field(builder, "d", String.class);
        }

        void register(Object controller, String tokenValue, Icon image, String text, Runnable callback) throws ReflectiveOperationException {
            Object builder = factory.invoke(null);
            token.invoke(builder, tokenValue); icon.invoke(builder, 0); iconObject.set(builder, image);
            title.set(builder, text); runnable.invoke(builder, callback); register.invoke(controller, build.invoke(builder), false);
        }

        private static Class<?> reqClass(ClassLoader loader, String name) throws ClassNotFoundException {
            Class<?> c = GboardReflect.classOrNull(name, loader); if (c == null) throw new ClassNotFoundException(name); return c;
        }
        private static Field field(Class<?> owner, String name, Class<?> type) throws NoSuchFieldException {
            Field f = GboardReflect.findField(owner, name); if (f == null || f.getType() != type || Modifier.isStatic(f.getModifiers())) throw new NoSuchFieldException(name); return f;
        }
        private static Method method(Class<?> owner, String name, Class<?> result, boolean isStatic, Class<?>... args) throws NoSuchMethodException {
            Method m = GboardReflect.findMethod(owner, name, args); if (m == null || m.getReturnType() != result || Modifier.isStatic(m.getModifiers()) != isStatic) throw new NoSuchMethodException(name); return m;
        }
    }
}
