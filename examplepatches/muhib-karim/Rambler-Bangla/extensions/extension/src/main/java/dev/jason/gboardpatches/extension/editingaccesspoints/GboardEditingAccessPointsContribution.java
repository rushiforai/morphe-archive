package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.content.Context;
import android.graphics.drawable.Icon;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Predicate;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Draggable editing & cursor APs, sharing the existing catalog/controller hook pair. */
public final class GboardEditingAccessPointsContribution {
    public static final GboardEditingAccessPointsContribution INSTANCE = new GboardEditingAccessPointsContribution();
    private static volatile Handles handles;

    private GboardEditingAccessPointsContribution() {}

    public Object extendOrderCatalog(Context context, Object original) {
        try {
            if (!(original instanceof Collection<?> stock)) return original;
            prepare(context.getClassLoader());
            List<String> result = extend(stock, a -> GboardEditingAccessPointsRuntime.enabled(context, a));
            Method copy = GboardReflect.findMethod(GboardReflect.classOrNull("wpa", original.getClass().getClassLoader()), "n", Collection.class);
            return copy == null ? original : copy.invoke(null, result);
        } catch (Throwable ignored) { return original; }
    }

    static List<String> extend(Collection<?> stock, Predicate<EditorAction> enabled) {
        List<String> result = new ArrayList<>();
        if (stock != null) for (Object v : stock) if (v instanceof String s && !result.contains(s)) result.add(s);
        for (EditorAction a : EditorAction.values()) if (enabled.test(a) && !result.contains(a.token)) result.add(a.token);
        return result;
    }

    public static synchronized void prepare(ClassLoader loader) throws ReflectiveOperationException {
        if (handles == null || handles.loader != loader) handles = new Handles(loader);
    }

    public void register(Object controller, Context context) throws Throwable {
        if (controller == null || context == null) return;
        prepare(controller.getClass().getClassLoader()); Handles b = handles;
        for (EditorAction a : EditorAction.values()) {
            if (!GboardEditingAccessPointsRuntime.enabled(context, a)) continue;
            Icon icon = GboardEditingAccessPointIcons.createIcon(context, a.token);
            if (icon != null) b.register(controller, a, icon, label(context, a), () -> GboardEditingAccessPointsRuntime.click(a));
        }
    }

    static String label(Context ctx, EditorAction a) { return GboardSettingsText.packagedOrDefault(ctx, labelRes(a), label(a)); }
    static int labelRes(EditorAction a) { return a.apLabelRes; }
    static String label(EditorAction a) { return a.defaultLabel; }

    static final class Handles {
        final ClassLoader loader; final Method factory, token, icon, runnable, build, register; final Field iconObject, title;

        Handles(ClassLoader loader) throws ReflectiveOperationException {
            this.loader = loader; Class<?> desc = reqC(loader, "mtr"), bld = reqC(loader, "mtm"), ctrl = reqC(loader, "mwv");
            factory = reqM(desc, "c", bld, true); token = reqM(bld, "l", void.class, false, String.class);
            icon = reqM(bld, "i", void.class, false, int.class); runnable = reqM(bld, "q", void.class, false, Runnable.class);
            build = reqM(bld, "a", desc, false); register = reqM(ctrl, "g", void.class, false, desc, boolean.class);
            iconObject = reqF(bld, "c", Icon.class); title = reqF(bld, "d", String.class);
        }

        void register(Object ctrl, EditorAction a, Icon img, String text, Runnable cb) throws ReflectiveOperationException {
            Object b = factory.invoke(null);
            token.invoke(b, a.token); icon.invoke(b, 0); iconObject.set(b, img); title.set(b, text); runnable.invoke(b, cb);
            register.invoke(ctrl, build.invoke(b), false);
        }

        private static Class<?> reqC(ClassLoader cl, String n) throws ClassNotFoundException {
            Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
        }
        private static Field reqF(Class<?> o, String n, Class<?> t) throws NoSuchFieldException {
            Field f = GboardReflect.findField(o, n);
            if (f == null || f.getType() != t || Modifier.isStatic(f.getModifiers())) throw new NoSuchFieldException(n);
            return f;
        }
        private static Method reqM(Class<?> o, String n, Class<?> r, boolean st, Class<?>... p) throws NoSuchMethodException {
            Method m = GboardReflect.findMethod(o, n, p);
            if (m == null || m.getReturnType() != r || Modifier.isStatic(m.getModifiers()) != st) throw new NoSuchMethodException(n);
            return m;
        }
    }
}
