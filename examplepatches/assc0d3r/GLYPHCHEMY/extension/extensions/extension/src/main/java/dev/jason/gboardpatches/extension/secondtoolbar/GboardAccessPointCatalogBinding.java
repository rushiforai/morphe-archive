package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.inputmethodservice.InputMethodService;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Target read/dispatch boundary for inspecting registered Gboard Access Points on
 * {@code mwv.h} and triggering any Access Point's PRESS action through {@code phr#aw(ohe)}.
 */
final class GboardAccessPointCatalogBinding {
    private final Class<?> controllerClass;
    private final Class<?> mapClass;
    private final Class<?> descriptorClass;
    private final Class<?> serviceClass;
    private final Field controllerDescriptorMap;
    private final Method mapSize;
    private final Method mapValueAt;
    private final Method mapGet;
    private final Field descriptorToken;
    private final Field descriptorIconResId;
    private final Field descriptorIconObject;
    private final Field descriptorLabelResId;
    private final Method descriptorLabel;
    private final Method descriptorAction;
    private final Method descriptorDisabled;
    private final Field actionEntries;
    private final Object pressActionType;
    private final Class<?> mvgClass;
    private final Object pressMvg;
    private final Field descriptorRegisteredView;
    private final Method descriptorTrigger;

    private GboardAccessPointCatalogBinding(ClassLoader loader)
            throws ReflectiveOperationException {
        controllerClass = Class.forName("myf", false, loader);
        mapClass = Class.forName("bar", false, loader);
        descriptorClass = Class.forName("mvd", false, loader);
        Class<?> actionTypeClass = Class.forName("qdz", false, loader);
        Class<?> actionDefClass = Class.forName(
                "com.google.android.libraries.inputmethod.metadata.ActionDef", false, loader);
        Class<?> immutableListClass = Class.forName("wyx", false, loader);
        serviceClass = Class.forName("pki", false, loader);
        if (!InputMethodService.class.isAssignableFrom(serviceClass)) {
            throw new NoSuchMethodException("pki must extend InputMethodService");
        }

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

        actionEntries = field(actionDefClass, "d", immutableListClass);
        pressActionType = enumValue(actionTypeClass, "PRESS");
        Class<?> mvgClassLocal = Class.forName("mvg", false, loader);
        mvgClass = mvgClassLocal;
        pressMvg = enumValue(mvgClassLocal, "BAR");
        descriptorRegisteredView = field(descriptorClass, "a", android.view.View.class);
        descriptorTrigger = method(descriptorClass, "m", void.class, false, mvgClassLocal, android.view.View.class);
    }

    static GboardAccessPointCatalogBinding resolve(ClassLoader loader)
            throws ReflectiveOperationException {
        if (loader == null) {
            throw new IllegalArgumentException("Target classloader required");
        }
        return new GboardAccessPointCatalogBinding(loader);
    }

    List<DiscoveredAccessPoint> snapshotCatalog(Object controller, Context context) {
        List<DiscoveredAccessPoint> result = new ArrayList<>();
        if (controller == null || !controllerClass.isInstance(controller)) {
            return result;
        }
        try {
            Object map = controllerDescriptorMap.get(controller);
            if (map == null || !mapClass.isInstance(map)) {
                return result;
            }
            int size = ((Integer) mapSize.invoke(map)).intValue();
            for (int index = 0; index < size; index++) {
                Object descriptor = mapValueAt.invoke(map, Integer.valueOf(index));
                DiscoveredAccessPoint item = readDescriptor(descriptor, context, false);
                if (item != null) {
                    result.add(item);
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    DiscoveredAccessPoint findAccessPoint(Object controller, Context context, String token) {
        if (controller == null || token == null || token.isBlank()
                || !controllerClass.isInstance(controller)) {
            return null;
        }
        try {
            Object map = controllerDescriptorMap.get(controller);
            if (map == null || !mapClass.isInstance(map)) {
                return null;
            }
            Object descriptor = mapGet.invoke(map, token);
            return readDescriptor(descriptor, context, true);
        } catch (Throwable ignored) {
            return null;
        }
    }

    boolean hasCatalogEntries(Object controller) {
        if (controller == null || !controllerClass.isInstance(controller)) {
            return false;
        }
        try {
            Object map = controllerDescriptorMap.get(controller);
            if (map == null || !mapClass.isInstance(map)) {
                return false;
            }
            int size = (Integer) mapSize.invoke(map);
            return size > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    String catalogTokenFingerprint(Object controller) {
        if (controller == null || !controllerClass.isInstance(controller)) {
            return "";
        }
        try {
            Object map = controllerDescriptorMap.get(controller);
            if (map == null || !mapClass.isInstance(map)) {
                return "";
            }
            int size = (Integer) mapSize.invoke(map);
            if (size <= 0) {
                return "";
            }
            StringBuilder sb = new StringBuilder(size * 16);
            sb.append("v2:").append(size).append(':');
            for (int index = 0; index < size; index++) {
                Object descriptor = mapValueAt.invoke(map, index);
                if (descriptor == null || !descriptorClass.isInstance(descriptor)) {
                    continue;
                }
                String token = (String) descriptorToken.get(descriptor);
                if (token != null && !token.isEmpty()) {
                    sb.append(token).append('|');
                }
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    boolean triggerAccessPoint(
            Object controller,
            InputMethodService service,
            String token) {
        if (controller == null || service == null || token == null || token.isBlank()
                || !controllerClass.isInstance(controller)
                || !serviceClass.isInstance(service)) {
            return false;
        }
        try {
            Object map = controllerDescriptorMap.get(controller);
            if (map == null || !mapClass.isInstance(map)) {
                return false;
            }
            Object descriptor = mapGet.invoke(map, token);
            if (descriptor == null || !descriptorClass.isInstance(descriptor)) {
                return false;
            }
            Object view = descriptorRegisteredView.get(descriptor);
            if (view == null) {
                return false;
            }
            descriptorTrigger.invoke(descriptor, pressMvg, view);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private DiscoveredAccessPoint readDescriptor(
            Object descriptor,
            Context context,
            boolean loadDrawable) {
        if (descriptor == null || !descriptorClass.isInstance(descriptor)) {
            return null;
        }
        try {
            String token = (String) descriptorToken.get(descriptor);
            if (token == null || token.trim().isEmpty()) {
                return null;
            }
            Object pressAction = descriptorAction.invoke(descriptor, pressActionType);
            if (pressAction == null) {
                return null;
            }
            Object entriesObj = actionEntries.get(pressAction);
            if (!(entriesObj instanceof List<?> entries) || entries.isEmpty()) {
                return null;
            }
            int iconResId = descriptorIconResId.getInt(descriptor);
            Icon iconObj = (Icon) descriptorIconObject.get(descriptor);
            int labelResId = descriptorLabelResId.getInt(descriptor);
            String label = context != null
                    ? (String) descriptorLabel.invoke(descriptor, context) : null;
            if (label == null || label.trim().isEmpty()) {
                label = token;
            }
            String iconResName = "";
            if (!loadDrawable && iconResId != 0 && context != null) {
                try {
                    iconResName = context.getResources().getResourceEntryName(iconResId);
                } catch (Resources.NotFoundException ignored) {
                    iconResName = "";
                }
            }
            boolean disabled = Boolean.TRUE.equals(descriptorDisabled.invoke(descriptor));
            Drawable drawable = null;
            if (loadDrawable && context != null) {
                drawable = resolveDrawable(context, iconObj, iconResId);
            }
            return new DiscoveredAccessPoint(
                    token.trim(),
                    label.trim(),
                    iconResId,
                    iconResName != null ? iconResName : "",
                    labelResId,
                    drawable,
                    disabled);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Drawable resolveDrawable(Context context, Icon iconObj, int iconResId) {
        if (iconObj != null) {
            try {
                Drawable loaded = iconObj.loadDrawable(context);
                if (loaded != null) {
                    return loaded.mutate();
                }
            } catch (Throwable ignored) {
            }
        }
        if (iconResId != 0) {
            try {
                Drawable loaded = context.getDrawable(iconResId);
                if (loaded != null) {
                    return loaded.mutate();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method method(Class<?> owner, String name, Class<?> result,
            boolean isStatic, Class<?>... parameters) throws NoSuchMethodException {
        Method method = owner.getDeclaredMethod(name, parameters);
        if (method.getReturnType() != result
                || Modifier.isStatic(method.getModifiers()) != isStatic) {
            throw new NoSuchMethodException("AP catalog method mismatch: " + name);
        }
        method.setAccessible(true);
        return method;
    }

    private static Field field(Class<?> owner, String name, Class<?> type)
            throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        if (field.getType() != type || Modifier.isStatic(field.getModifiers())) {
            throw new NoSuchFieldException("AP catalog field mismatch: " + name);
        }
        field.setAccessible(true);
        return field;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumValue(Class<?> enumClass, String name) {
        return Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
    }

    static final class DiscoveredAccessPoint {
        final String token;
        final String label;
        final int iconResId;
        final String iconResName;
        final int labelResId;
        final Drawable drawable;
        final boolean disabled;

        DiscoveredAccessPoint(
                String token,
                String label,
                int iconResId,
                String iconResName,
                int labelResId,
                Drawable drawable,
                boolean disabled) {
            this.token = token;
            this.label = label;
            this.iconResId = iconResId;
            this.iconResName = iconResName;
            this.labelResId = labelResId;
            this.drawable = drawable;
            this.disabled = disabled;
        }
    }
}
