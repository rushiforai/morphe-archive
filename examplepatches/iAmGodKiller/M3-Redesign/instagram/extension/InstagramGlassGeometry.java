package app.morphe.extension.instagram.patches.layout;

import android.graphics.drawable.Drawable;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Cached reflection inspector for HushGram's {@code GlassTabBar} live icon colors & glass surface tint.
 */
final class InstagramGlassGeometry {

    private static volatile Class<?> cachedPillDrawableClass;
    @Nullable
    private static volatile Field cachedPillOuterField;
    @Nullable
    private static volatile Field cachedPillGlassDrawnField;
    @Nullable
    private static volatile Field cachedBarBaseField;
    @Nullable
    private static volatile Method cachedBarIconColorNowMethod;

    private InstagramGlassGeometry() {
    }

    static final class GlassTintInfo {
        boolean isGlassBar;
        int iconColor;
        boolean hasGlassDrawn;
        int glassDrawn;
        boolean hasBaseColor;
        int baseColor;
    }

    static void readGlassTint(@NonNull ViewGroup tabBar, @NonNull GlassTintInfo out) {
        out.isGlassBar = false;
        out.iconColor = 0;
        out.hasGlassDrawn = false;
        out.glassDrawn = 0;
        out.hasBaseColor = false;
        out.baseColor = 0;

        try {
            Drawable bg = tabBar.getBackground();
            if (bg == null) return;
            Class<?> bgCls = bg.getClass();
            if (!bgCls.getName().contains("GlassTabBar")) return;
            out.isGlassBar = true;

            if (cachedPillDrawableClass != bgCls) {
                resolveGlassReflection(bgCls);
            }

            Field glassDrawnField = cachedPillGlassDrawnField;
            if (glassDrawnField != null) {
                int gd = glassDrawnField.getInt(bg);
                if (gd != 0) {
                    out.hasGlassDrawn = true;
                    out.glassDrawn = gd;
                }
            }

            Field outerField = cachedPillOuterField;
            if (outerField == null) return;
            Object barObj = outerField.get(bg);
            if (barObj == null) return;

            Method iconColorMethod = cachedBarIconColorNowMethod;
            if (iconColorMethod != null) {
                Object res = iconColorMethod.invoke(barObj);
                if (res instanceof Integer) {
                    out.iconColor = (Integer) res;
                }
            }

            Field baseField = cachedBarBaseField;
            if (baseField != null) {
                int b = baseField.getInt(barObj);
                if (b != 0) {
                    out.hasBaseColor = true;
                    out.baseColor = b;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void resolveGlassReflection(@NonNull Class<?> pillCls) {
        cachedPillDrawableClass = pillCls;
        cachedPillOuterField = null;
        cachedPillGlassDrawnField = null;
        cachedBarBaseField = null;
        cachedBarIconColorNowMethod = null;

        try {
            Field outer = null;
            for (Field f : pillCls.getDeclaredFields()) {
                String fname = f.getName();
                if ("this$0".equals(fname)) {
                    f.setAccessible(true);
                    outer = f;
                } else if (outer == null && f.getType().getName().contains("GlassTabBar")) {
                    f.setAccessible(true);
                    outer = f;
                } else if ("glassDrawn".equals(fname) && f.getType() == int.class) {
                    f.setAccessible(true);
                    cachedPillGlassDrawnField = f;
                }
            }
            if (outer == null) return;
            cachedPillOuterField = outer;

            Class<?> barCls = outer.getType();
            for (Field f : barCls.getDeclaredFields()) {
                if ("base".equals(f.getName()) && f.getType() == int.class) {
                    f.setAccessible(true);
                    cachedBarBaseField = f;
                }
            }
            try {
                Method m = barCls.getDeclaredMethod("iconColorNow");
                m.setAccessible(true);
                cachedBarIconColorNowMethod = m;
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }
}
