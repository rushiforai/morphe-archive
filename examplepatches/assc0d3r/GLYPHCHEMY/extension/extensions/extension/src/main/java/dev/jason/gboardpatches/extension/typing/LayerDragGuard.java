package dev.jason.gboardpatches.extension.typing;

import android.content.Context;

import java.lang.reflect.Field;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Drops ?123 / ABC layer drag-peek while keeping LONG_PRESS number-pad behaviour. */
public final class LayerDragGuard {
    public static final String PREF_DISABLE_LAYER_DRAG = "pref_disable_layer_drag";
    private static volatile boolean enabled;

    private LayerDragGuard() {}

    public static void configure(Context context) {
        boolean value = false;
        try {
            value = GboardPatchesSettings.readRuntimeSetting(context,
                    preferences -> preferences.getBoolean(PREF_DISABLE_LAYER_DRAG, false), false);
        } catch (Throwable ignored) {
            value = false;
        }
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean shouldDropLayerDrag(boolean disableLayerDrag, String actionTypeName,
            int selectedCode, String payload) {
        if (!disableLayerDrag || actionTypeName == null) {
            return false;
        }
        if ("PRESS".equals(actionTypeName) || "LONG_PRESS".equals(actionTypeName)) {
            return false;
        }
        if (selectedCode == -10002 || selectedCode == -10003) {
            return true;
        }
        if (payload == null) {
            return false;
        }
        String token = payload.trim();
        return "?123".equals(token) || "ABC".equalsIgnoreCase(token)
                || "switch_to_symbol".equalsIgnoreCase(token)
                || "switch_to_alphabet".equalsIgnoreCase(token);
    }

    public static boolean shouldDropLayerDrag(Object actionType, int selectedCode, Object entry) {
        String name = actionType instanceof Enum<?> e ? e.name() : String.valueOf(actionType);
        return shouldDropLayerDrag(enabled, name, selectedCode, extractPayload(entry));
    }

    public static String extractPayload(Object entry) {
        if (entry == null) {
            return null;
        }
        try {
            Field field = entry.getClass().getDeclaredField("e");
            field.setAccessible(true);
            Object value = field.get(entry);
            if (value instanceof String text) {
                return text;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
