package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import java.lang.reflect.*;
import java.util.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;

/** Target read/dispatch boundary for inspecting registered Gboard Access Points on {@code mwv.h} and triggering via {@code phr#aw(ohe)}. */
public final class GboardAccessPointCatalogBinding {
    private final Class<?> controllerClass, mapClass, descriptorClass, serviceClass;
    private final Field controllerDescriptorMap, descriptorToken, descriptorIconResId, descriptorIconObject, descriptorLabelResId, actionEntries;
    private final Method mapSize, mapValueAt, mapGet, descriptorLabel, descriptorAction, descriptorDisabled, eventFactory, serviceDispatchEvent;
    private final Object pressActionType;

    private GboardAccessPointCatalogBinding(ClassLoader loader) throws ReflectiveOperationException {
        controllerClass = reqClass(loader, "mwv"); mapClass = reqClass(loader, "aze"); descriptorClass = reqClass(loader, "mtr");
        Class<?> actionTypeClass = reqClass(loader, "qae");
        Class<?> actionDefClass = reqClass(loader, "com.google.android.libraries.inputmethod.metadata.ActionDef");
        Class<?> actionEntryClass = reqClass(loader, "qbc"), immutableListClass = reqClass(loader, "wns"), eventClass = reqClass(loader, "ohe");
        serviceClass = reqClass(loader, "phr");
        if (!InputMethodService.class.isAssignableFrom(serviceClass)) throw new NoSuchMethodException("phr must extend InputMethodService");
        controllerDescriptorMap = field(controllerClass, "h", mapClass);
        mapSize = method(mapClass, "size", int.class, false);
        mapValueAt = method(mapClass, "g", Object.class, false, int.class);
        mapGet = method(mapClass, "get", Object.class, false, Object.class);
        descriptorToken = field(descriptorClass, "b", String.class);
        descriptorIconResId = field(descriptorClass, "c", int.class);
        descriptorIconObject = field(descriptorClass, "d", Icon.class);
        descriptorLabelResId = field(descriptorClass, "e", int.class);
        descriptorLabel = method(descriptorClass, "h", String.class, false, Context.class);
        descriptorAction = method(descriptorClass, "e", actionDefClass, false, actionTypeClass);
        descriptorDisabled = method(descriptorClass, "p", boolean.class, false);
        actionEntries = field(actionDefClass, "f", immutableListClass);
        eventFactory = method(eventClass, "d", eventClass, true, actionEntryClass);
        serviceDispatchEvent = method(serviceClass, "aw", boolean.class, false, eventClass);
        @SuppressWarnings({"rawtypes", "unchecked"}) Object press = Enum.valueOf((Class<? extends Enum>) actionTypeClass.asSubclass(Enum.class), "PRESS");
        pressActionType = press;
    }

    public static GboardAccessPointCatalogBinding resolve(ClassLoader loader) throws ReflectiveOperationException {
        if (loader == null) throw new IllegalArgumentException("Target classloader required");
        return new GboardAccessPointCatalogBinding(loader);
    }

    private Object mapFor(Object controller) throws IllegalAccessException {
        Object map = (controller != null && controllerClass.isInstance(controller)) ? controllerDescriptorMap.get(controller) : null;
        return (map != null && mapClass.isInstance(map)) ? map : null;
    }

    public List<DiscoveredAccessPoint> snapshotCatalog(Object controller, Context context) {
        List<DiscoveredAccessPoint> result = new ArrayList<>();
        try {
            Object map = mapFor(controller); if (map == null) return result;
            int size = (Integer) mapSize.invoke(map);
            for (int i = 0; i < size; i++) {
                DiscoveredAccessPoint item = readDescriptor(mapValueAt.invoke(map, i), context, false);
                if (item != null) result.add(item);
            }
        } catch (Throwable ignored) {}
        return result;
    }

    DiscoveredAccessPoint findAccessPoint(Object controller, Context context, String token) {
        if (token == null || token.trim().isEmpty()) return null;
        try { Object map = mapFor(controller); return map == null ? null : readDescriptor(mapGet.invoke(map, token), context, true); }
        catch (Throwable ignored) { return null; }
    }

    boolean hasCatalogEntries(Object controller) {
        try { Object map = mapFor(controller); return map != null && ((Integer) mapSize.invoke(map)) > 0; }
        catch (Throwable ignored) { return false; }
    }

    String catalogTokenFingerprint(Object controller) {
        try {
            Object map = mapFor(controller); if (map == null) return "";
            int size = (Integer) mapSize.invoke(map); if (size <= 0) return "";
            StringBuilder sb = new StringBuilder(size * 16).append("v2:").append(size).append(':');
            for (int i = 0; i < size; i++) {
                Object d = mapValueAt.invoke(map, i);
                if (d == null || !descriptorClass.isInstance(d)) continue;
                String t = (String) descriptorToken.get(d); if (t != null && !t.isEmpty()) sb.append(t).append('|');
            }
            return sb.toString();
        } catch (Throwable ignored) { return ""; }
    }

    boolean triggerAccessPoint(Object controller, InputMethodService service, String token) {
        if (service == null || token == null || token.trim().isEmpty() || !serviceClass.isInstance(service)) return false;
        try {
            Object map = mapFor(controller);
            Object d = map == null ? null : mapGet.invoke(map, token);
            Object pa = (d == null || !descriptorClass.isInstance(d)) ? null : descriptorAction.invoke(d, pressActionType);
            if (pa == null || !(actionEntries.get(pa) instanceof List<?> entries) || entries.isEmpty() || entries.get(0) == null) return false;
            Object ev = eventFactory.invoke(null, entries.get(0));
            return ev != null && Boolean.TRUE.equals(serviceDispatchEvent.invoke(service, ev));
        } catch (Throwable ignored) { return false; }
    }

    private DiscoveredAccessPoint readDescriptor(Object d, Context context, boolean loadDrawable) {
        if (d == null || !descriptorClass.isInstance(d)) return null;
        try {
            String token = (String) descriptorToken.get(d);
            if (token == null || token.trim().isEmpty()) return null;
            Object pa = descriptorAction.invoke(d, pressActionType);
            if (pa == null || !(actionEntries.get(pa) instanceof List<?> entries) || entries.isEmpty()) return null;
            int iconResId = descriptorIconResId.getInt(d), labelResId = descriptorLabelResId.getInt(d);
            Icon iconObj = (Icon) descriptorIconObject.get(d);
            String label = context != null ? (String) descriptorLabel.invoke(d, context) : null;
            if (label == null || label.trim().isEmpty()) label = token;
            String iconResName = "";
            if (!loadDrawable && iconResId != 0 && context != null) try { iconResName = context.getResources().getResourceEntryName(iconResId); } catch (Resources.NotFoundException ignored) {}
            boolean disabled = Boolean.TRUE.equals(descriptorDisabled.invoke(d));
            Drawable drawable = (loadDrawable && context != null) ? resolveDrawable(context, iconObj, iconResId) : null;
            return new DiscoveredAccessPoint(token.trim(), label.trim(), iconResId, iconResName != null ? iconResName : "", labelResId, drawable, disabled);
        } catch (Throwable ignored) { return null; }
    }

    private static Drawable resolveDrawable(Context ctx, Icon iconObj, int iconResId) {
        try { if (iconObj != null) { Drawable l = iconObj.loadDrawable(ctx); if (l != null) return l.mutate(); } } catch (Throwable ignored) {}
        try { if (iconResId != 0) { Drawable l = ctx.getDrawable(iconResId); if (l != null) return l.mutate(); } } catch (Throwable ignored) {}
        return null;
    }

    private static Class<?> reqClass(ClassLoader loader, String name) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(name, loader);
        if (c == null) throw new ClassNotFoundException(name);
        return c;
    }

    private static Method method(Class<?> owner, String name, Class<?> result, boolean isStatic, Class<?>... params) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(owner, name, params);
        if (m == null || m.getReturnType() != result || Modifier.isStatic(m.getModifiers()) != isStatic) throw new NoSuchMethodException("AP catalog method mismatch: " + name);
        return m;
    }

    private static Field field(Class<?> owner, String name, Class<?> type) throws NoSuchFieldException {
        Field f = GboardReflect.findField(owner, name);
        if (f == null || f.getType() != type || Modifier.isStatic(f.getModifiers())) throw new NoSuchFieldException("AP catalog field mismatch: " + name);
        return f;
    }

    public static final class DiscoveredAccessPoint {
        public final String token, label, iconResName; public final int iconResId, labelResId; public final Drawable drawable; public final boolean disabled;
        DiscoveredAccessPoint(String t, String l, int ir, String irn, int lr, Drawable d, boolean dis) {
            token = t; label = l; iconResId = ir; iconResName = irn; labelResId = lr; drawable = d; disabled = dis;
        }
    }
}
