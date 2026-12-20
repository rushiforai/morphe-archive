package dev.jason.gboardpatches.extension.manualincognito;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

final class GboardManualIncognitoAccessPointSupport {
    static final String TOKEN = "manual_incognito", ENGLISH_LABEL = "Incognito";
    private static final int ICON_RES = 0x7f0806c3;
    private static final String DESC_CLS = "mtr", BLD_CLS = "mtm", ORDER_CLS = "mwg", IMM_CLS = "wpa";
    private static final Map<Object, WeakReference<Context>> CONTROLLERS = Collections.synchronizedMap(new WeakHashMap<>());
    private GboardManualIncognitoAccessPointSupport() {}

    static Object includeToken(Object orig) throws Throwable {
        if (!(orig instanceof Collection<?> c)) return orig;
        return reqMethod(reqClass(orig.getClass().getClassLoader(), IMM_CLS), "n", Collection.class).invoke(null, appendToken(c));
    }

    static void register(Object ctrl, Context ctx, GboardManualIncognitoSettings.RequestedPolicy req) throws Throwable {
        if (ctrl == null || ctx == null) return;
        Context app = ctx.getApplicationContext(), safe = app != null ? app : ctx;
        CONTROLLERS.put(ctrl, new WeakReference<>(safe));
        ClassLoader cl = ctrl.getClass().getClassLoader();
        setTokenPresence(cl, reqField(ctrl.getClass(), "g").get(ctrl), req.featureEnabled);
        if (!req.featureEnabled) return;
        Class<?> descCls = reqClass(cl, DESC_CLS), bldCls = reqClass(cl, BLD_CLS);
        Object bld = reqMethod(descCls, "c").invoke(null);
        reqMethod(bldCls, "l", String.class).invoke(bld, TOKEN);
        Icon icon = scaledIcon(safe);
        if (icon != null) reqField(bldCls, "c").set(bld, icon); else reqMethod(bldCls, "i", int.class).invoke(bld, ICON_RES);
        reqField(bldCls, "d").set(bld, label(safe));
        reqMethod(bldCls, "q", Runnable.class).invoke(bld, new ToggleAction(ctrl, safe));
        reqMethod(ctrl.getClass(), "g", descCls, boolean.class).invoke(ctrl, reqMethod(bldCls, "a").invoke(bld), false);
    }

    static void refreshRegisteredControllers(GboardManualIncognitoSettings.RequestedPolicy req) {
        List<Map.Entry<Object, WeakReference<Context>>> snap;
        synchronized (CONTROLLERS) { snap = new ArrayList<>(CONTROLLERS.entrySet()); }
        for (var e : snap) {
            Context c = e.getValue() == null ? null : e.getValue().get();
            if (e.getKey() != null && c != null) try { register(e.getKey(), c, req); } catch (Throwable ignored) {}
        }
    }

    static String label(Context ctx) { return GboardSettingsText.packagedOrDefault(ctx, R.string.gboard_patches_manual_incognito_ap_label, ENGLISH_LABEL); }
    static List<String> appendToken(Collection<?> orig) { return filterTokens(orig, true); }
    static List<String> removeToken(Collection<?> orig) { return filterTokens(orig, false); }

    private static List<String> filterTokens(Collection<?> orig, boolean include) {
        List<String> r = new ArrayList<>();
        if (orig != null) for (Object v : orig) if (v instanceof String s && (include || !TOKEN.equals(s)) && !r.contains(s)) r.add(s);
        if (include && !r.contains(TOKEN)) r.add(TOKEN);
        return r;
    }

    private static void setTokenPresence(ClassLoader cl, Object helper, boolean present) throws Throwable {
        Field mf = reqField(reqClass(cl, ORDER_CLS), "c");
        if (!(mf.get(helper) instanceof Collection<?> c) || c.contains(TOKEN) == present) return;
        mf.set(helper, reqMethod(reqClass(cl, IMM_CLS), "n", Collection.class).invoke(null, present ? appendToken(c) : removeToken(c)));
    }

    private static Icon scaledIcon(Context ctx) {
        Drawable d = ctx.getDrawable(ICON_RES);
        if (d == null) return null;
        int sz = Math.max(1, Math.max(d.getIntrinsicWidth(), d.getIntrinsicHeight())), sc = Math.round(sz * 1.2f), in = (sz - sc) / 2;
        Bitmap bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
        bmp.setDensity(ctx.getResources().getDisplayMetrics().densityDpi);
        d.setBounds(in, in, in + sc, in + sc); d.draw(new Canvas(bmp));
        return Icon.createWithBitmap(bmp);
    }

    private static Class<?> reqClass(ClassLoader cl, String n) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
    }
    private static Method reqMethod(Class<?> c, String n, Class<?>... p) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(c, n, p); if (m == null) throw new NoSuchMethodException(c.getName() + "#" + n); return m;
    }
    private static Field reqField(Class<?> c, String n) throws NoSuchFieldException {
        Field f = GboardReflect.findField(c, n); if (f == null) throw new NoSuchFieldException(c.getName() + "#" + n); return f;
    }

    private static final class ToggleAction implements Runnable {
        private final WeakReference<Object> ctrlRef;
        private final WeakReference<Context> ctxRef;
        ToggleAction(Object ctrl, Context ctx) { ctrlRef = new WeakReference<>(ctrl); ctxRef = new WeakReference<>(ctx); }
        @Override public void run() {
            Object ctrl = ctrlRef.get(); Context ctx = ctxRef.get();
            if (ctrl != null && ctx != null) GboardManualIncognitoRuntime.toggleManualRequested(ctx, ctrl);
        }
    }
}
