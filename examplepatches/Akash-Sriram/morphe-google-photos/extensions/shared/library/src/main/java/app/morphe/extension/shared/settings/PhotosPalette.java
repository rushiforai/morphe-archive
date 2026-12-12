package app.morphe.extension.shared.settings;

import android.content.Context;
import android.content.res.Resources;
import android.util.TypedValue;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Resolves Google Photos' Material 3 theme color attributes at runtime so Morphe screens can match
 * Photos' dark/light palette and Material You dynamic colors (with all-or-nothing fallback).
 */
public final class PhotosPalette {

    public enum PaletteRole {
        BACKGROUND("colorSurface"),
        SURFACE("colorSurface"),
        SURFACE_CONTAINER("colorSurfaceContainer"),
        HEADER_CARD("colorSurfaceContainerHigh"),
        CARD("colorSurfaceContainerLow"),
        CARD_ACTIVE("colorSecondaryContainer"),
        CARD_BORDER("colorOutlineVariant"),
        CARD_BORDER_ACTIVE("colorPrimary"),
        PRIMARY("colorPrimary"),
        PRIMARY_CONTAINER("colorPrimaryContainer"),
        ON_PRIMARY("colorOnPrimary"),
        ON_PRIMARY_CONTAINER("colorOnPrimaryContainer"),
        TEXT_PRIMARY("colorOnSurface"),
        TEXT_SECONDARY("colorOnSurfaceVariant"),
        TEXT_TERTIARY("colorOutline"),
        OUTLINE("colorOutlineVariant"),
        SEARCH_INPUT("colorSurfaceContainerHighest"),
        DISABLE_ALL_TEXT("colorOnSurfaceVariant"),
        DISABLE_ALL_BACKGROUND("colorSurfaceContainerHigh"),
        ENABLE_ALL_TEXT("colorOnSecondaryContainer"),
        ENABLE_ALL_BACKGROUND("colorSecondaryContainer");

        public final String attr;

        PaletteRole(String attr) {
            this.attr = attr;
        }
    }

    private PhotosPalette() {}

    /**
     * Resolves every {@link PaletteRole} via {@code lookup}. Returns {@code null} if any attribute
     * resolves to {@code null} so Morphe never mixes half of Photos' palette with its own.
     */
    public static Map<PaletteRole, Integer> resolve(Function<String, Integer> lookup) {
        if (lookup == null) return null;
        Map<String, Integer> byAttr = new HashMap<>();
        for (PaletteRole role : PaletteRole.values()) {
            if (!byAttr.containsKey(role.attr)) {
                Integer color = lookup.apply(role.attr);
                if (color == null) {
                    return null;
                }
                byAttr.put(role.attr, color);
            }
        }
        EnumMap<PaletteRole, Integer> resolved = new EnumMap<>(PaletteRole.class);
        for (PaletteRole role : PaletteRole.values()) {
            resolved.put(role, byAttr.get(role.attr));
        }
        return resolved;
    }

    public static Map<PaletteRole, Integer> resolveFromContext(Context context) {
        if (context == null) return null;
        Resources res = context.getResources();
        Resources.Theme theme = context.getTheme();
        String pkg = context.getPackageName();
        if (res == null || theme == null || pkg == null) return null;

        return resolve(attrName -> {
            int attrId = res.getIdentifier(attrName, "attr", pkg);
            if (attrId == 0) return null;
            TypedValue tv = new TypedValue();
            if (!theme.resolveAttribute(attrId, tv, true)) return null;
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
            if (tv.resourceId != 0) {
                try {
                    return res.getColor(tv.resourceId, theme);
                } catch (Throwable ignored) {}
            }
            return null;
        });
    }
}
