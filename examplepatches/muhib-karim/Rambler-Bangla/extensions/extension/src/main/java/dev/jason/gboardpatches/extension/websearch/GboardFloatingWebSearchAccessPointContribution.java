package dev.jason.gboardpatches.extension.websearch;

import android.content.Context;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardFloatingWebSearchAccessPointContribution {
    public static final GboardFloatingWebSearchAccessPointContribution INSTANCE = new GboardFloatingWebSearchAccessPointContribution();
    public static final String TOKEN = "web_search";
    static final int GOOGLE_G_DRAWABLE_ID = 0x7f080467;
    static final String ENGLISH_LABEL = "Web Search";
    private static volatile Handles handles;

    private GboardFloatingWebSearchAccessPointContribution() {}

    public Object extendOrderCatalog(Context context, Object original) {
        try {
            if (!GboardFloatingWebSearchRuntime.isEnabled(context) || !(original instanceof Set<?> col)) return original;
            Class<?> immu = GboardReflect.classOrNull("wpa", original.getClass().getClassLoader());
            if (immu == null || !immu.isInstance(original)) return original;
            List<String> values = copyStrings(col);
            if (values.size() != col.size() || values.contains(TOKEN)) return original;
            values.add(TOKEN);
            Method copy = GboardReflect.findMethod(immu, "n", Collection.class);
            return copy != null && copy.getReturnType() == immu && Modifier.isStatic(copy.getModifiers()) ? copy.invoke(null, values) : original;
        } catch (Throwable ignored) { return original; }
    }

    public void register(Object controller, Context context) {
        try {
            if (controller == null || context == null || !GboardFloatingWebSearchRuntime.isEnabled(context)
                    || !"drawable".equals(context.getResources().getResourceTypeName(GOOGLE_G_DRAWABLE_ID))) return;
            String iconName = context.getResources().getResourceEntryName(GOOGLE_G_DRAWABLE_ID);
            if (!"APKTOOL_RENAMED_0x7f080467".equals(iconName) && !"drawable_0x7f080467".equals(iconName)) return;
            Context app = context.getApplicationContext(), safeCtx = app != null ? app : context;
            Handles h = handles(controller.getClass().getClassLoader());
            if (!h.ctrl.isInstance(controller)) return;
            Object b = h.factory.invoke(null);
            h.tok.invoke(b, TOKEN); h.ico.invoke(b, GOOGLE_G_DRAWABLE_ID); h.lbl.set(b, label(safeCtx));
            h.run.invoke(b, (Runnable) new OpenAction(safeCtx));
            h.reg.invoke(controller, h.build.invoke(b), false);
        } catch (Throwable ignored) {}
    }

    static String label(Context ctx) { return GboardSettingsText.packagedOrDefault(ctx, R.string.gboard_patches_floating_web_search_ap_label, ENGLISH_LABEL); }

    static List<String> copyStrings(Collection<?> values) {
        List<String> out = new ArrayList<>();
        if (values != null) for (Object v : values) if (v instanceof String s && !out.contains(s)) out.add(s);
        return out;
    }

    private static Handles handles(ClassLoader cl) throws Throwable {
        Handles cur = handles; if (cur != null && cur.cl == cl) return cur;
        synchronized (GboardFloatingWebSearchAccessPointContribution.class) {
            return (cur = handles) != null && cur.cl == cl ? cur : (handles = new Handles(cl));
        }
    }

    private static final class OpenAction implements Runnable {
        private final WeakReference<Context> ref;
        OpenAction(Context ctx) { ref = new WeakReference<>(ctx); }
        @Override public void run() {
            Context ctx = null;
            try { GboardFloatingWebSearchRuntime.open(ctx = ref.get()); }
            catch (Throwable ignored) { GboardFloatingWebSearchRuntime.showUnavailable(ctx); }
        }
    }

    private static final class Handles {
        final ClassLoader cl; final Class<?> ctrl; final Method factory, tok, run, build, ico, reg; final Field lbl;
        Handles(ClassLoader cl) throws ReflectiveOperationException {
            this.cl = cl; Class<?> desc = reqC(cl, "mtr"), bld = reqC(cl, "mtm"); ctrl = reqC(cl, "mwv");
            Field f = GboardReflect.findField(bld, "d");
            if (f == null || f.getType() != String.class || Modifier.isStatic(f.getModifiers())) throw new NoSuchFieldException("mtm.d:String");
            lbl = f; factory = reqM(desc, "c", bld, true); tok = reqM(bld, "l", void.class, false, String.class);
            run = reqM(bld, "q", void.class, false, Runnable.class); build = reqM(bld, "a", desc, false);
            ico = reqM(bld, "i", void.class, false, int.class); reg = reqM(ctrl, "g", void.class, false, desc, boolean.class);
        }
        private static Class<?> reqC(ClassLoader cl, String n) throws ClassNotFoundException {
            Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
        }
        private static Method reqM(Class<?> o, String n, Class<?> r, boolean st, Class<?>... p) throws NoSuchMethodException {
            Method m = GboardReflect.findMethod(o, n, p);
            if (m == null || m.getReturnType() != r || Modifier.isStatic(m.getModifiers()) != st) throw new NoSuchMethodException(o.getName() + "." + n);
            return m;
        }
    }
}
