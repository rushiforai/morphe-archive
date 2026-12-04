package app.morphe.extension.instagram.patches.savedtab;

import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Cached reflection inspector for HushGram's {@code GlassTabBar} geometry & live colors.
 */
final class InstagramGlassGeometry {

    // Matches HushGram GlassTabBar.SEARCH_GAP_DP = 8.
    private static final float GLASS_SEARCH_GAP_DP = 8f;

    private static volatile Class<?> cachedPillDrawableClass;
    @Nullable
    private static volatile Field cachedPillOuterField;
    @Nullable
    private static volatile Field cachedPillGlassDrawnField;
    @Nullable
    private static volatile Field cachedPillRectField;
    @Nullable
    private static volatile Field cachedBarHolderField;
    @Nullable
    private static volatile Field cachedBarCircleField;
    @Nullable
    private static volatile Field cachedBarCompactField;
    @Nullable
    private static volatile Field cachedBarBaseField;
    @Nullable
    private static volatile Field cachedBarLiquidField;
    @Nullable
    private static volatile Field cachedBarSearchInPillField;
    @Nullable
    private static volatile Method cachedBarLiquidNowMethod;
    @Nullable
    private static volatile Method cachedBarIconColorNowMethod;

    private InstagramGlassGeometry() {
    }

    static final class GlassGeometry {
        boolean isGlassBar;
        boolean isLiquid;
        boolean searchInPill;
        boolean hasSplitSearch;
        float compact;
        int iconColor;
        boolean hasGlassDrawn;
        int glassDrawn;
        boolean hasBaseColor;
        int baseColor;
        final RectF pillRect = new RectF();
        final RectF holder = new RectF();
        final RectF circle = new RectF();
    }

    static void readGlassGeometry(@NonNull ViewGroup tabBar, @NonNull GlassGeometry out) {
        out.isGlassBar = false;
        out.isLiquid = false;
        out.searchInPill = false;
        out.hasSplitSearch = false;
        out.compact = 0f;
        out.iconColor = 0;
        out.hasGlassDrawn = false;
        out.glassDrawn = 0;
        out.hasBaseColor = false;
        out.baseColor = 0;
        out.pillRect.setEmpty();
        out.holder.setEmpty();
        out.circle.setEmpty();

        try {
            Drawable bg = tabBar.getBackground();
            if (bg == null) return;
            Class<?> bgCls = bg.getClass();
            String bgName = bgCls.getName();
            if (!bgName.contains("GlassTabBar")) return;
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

            Field pillRectField = cachedPillRectField;
            if (pillRectField != null) {
                Object r = pillRectField.get(bg);
                if (r instanceof RectF) {
                    out.pillRect.set((RectF) r);
                }
            }

            Field outerField = cachedPillOuterField;
            if (outerField == null) return;
            Object barObj = outerField.get(bg);
            if (barObj == null) return;

            Method liquidMethod = cachedBarLiquidNowMethod;
            if (liquidMethod != null) {
                Object res = liquidMethod.invoke(barObj);
                out.isLiquid = Boolean.TRUE.equals(res);
            } else if (cachedBarLiquidField != null) {
                out.isLiquid = cachedBarLiquidField.getBoolean(barObj);
            }

            Field searchInPillField = cachedBarSearchInPillField;
            if (searchInPillField != null) {
                out.searchInPill = searchInPillField.getBoolean(barObj);
            }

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

            Field holderField = cachedBarHolderField;
            if (holderField != null) {
                Object h = holderField.get(barObj);
                if (h instanceof RectF) {
                    out.holder.set((RectF) h);
                }
            }

            Field circleField = cachedBarCircleField;
            if (circleField != null) {
                Object c = circleField.get(barObj);
                if (c instanceof RectF) {
                    out.circle.set((RectF) c);
                }
            }

            Field compactField = cachedBarCompactField;
            if (compactField != null) {
                out.compact = compactField.getFloat(barObj);
            }

            // Fallback: only on a very early frame where GlassTabBar hasn't run arrangeTabs() yet
            // (BOTH holder and circle are still empty) AND search_tab is visible, mirror
            // GlassTabBar.splitOffSearch() directly. If GlassTabBar already populated holder with
            // an empty circle (e.g. Search hidden or kept in pill), trust GlassTabBar verbatim.
            if (out.isLiquid && !out.searchInPill && out.holder.isEmpty() && out.circle.isEmpty()
                    && !out.pillRect.isEmpty()) {
                int searchId = InstagramSavedTabFilter.resolveId(tabBar.getContext(), InstagramSavedTabFilter.ID_SEARCH_TAB);
                boolean hasVisibleSearch = false;
                if (searchId != 0) {
                    for (int i = 0; i < tabBar.getChildCount(); i++) {
                        View c = tabBar.getChildAt(i);
                        if (c.getId() == searchId && c.getVisibility() == View.VISIBLE) {
                            hasVisibleSearch = true;
                            break;
                        }
                    }
                }
                if (hasVisibleSearch) {
                    float density = tabBar.getResources().getDisplayMetrics().density;
                    float size = out.pillRect.height();
                    float gap = GLASS_SEARCH_GAP_DP * density;
                    if (size > 0f && out.pillRect.width() - size - gap >= 2f * size) {
                        boolean rtl = tabBar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                        if (rtl) {
                            out.circle.set(out.pillRect.left, out.pillRect.top,
                                    out.pillRect.left + size, out.pillRect.bottom);
                            out.holder.set(out.circle.right + gap, out.pillRect.top,
                                    out.pillRect.right, out.pillRect.bottom);
                        } else {
                            out.circle.set(out.pillRect.right - size, out.pillRect.top,
                                    out.pillRect.right, out.pillRect.bottom);
                            out.holder.set(out.pillRect.left, out.pillRect.top,
                                    out.circle.left - gap, out.pillRect.bottom);
                        }
                    }
                }
            }

            out.hasSplitSearch = out.isLiquid && !out.circle.isEmpty() && !out.holder.isEmpty();
        } catch (Throwable ignored) {
        }
    }

    private static void resolveGlassReflection(@NonNull Class<?> pillCls) {
        cachedPillDrawableClass = pillCls;
        cachedPillOuterField = null;
        cachedPillGlassDrawnField = null;
        cachedPillRectField = null;
        cachedBarHolderField = null;
        cachedBarCircleField = null;
        cachedBarCompactField = null;
        cachedBarBaseField = null;
        cachedBarLiquidField = null;
        cachedBarSearchInPillField = null;
        cachedBarLiquidNowMethod = null;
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
                } else if ("rect".equals(fname) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedPillRectField = f;
                }
            }
            if (outer == null) return;
            cachedPillOuterField = outer;

            Class<?> barCls = outer.getType();
            for (Field f : barCls.getDeclaredFields()) {
                String name = f.getName();
                if ("holder".equals(name) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedBarHolderField = f;
                } else if ("circle".equals(name) && f.getType() == RectF.class) {
                    f.setAccessible(true);
                    cachedBarCircleField = f;
                } else if ("compact".equals(name) && f.getType() == float.class) {
                    f.setAccessible(true);
                    cachedBarCompactField = f;
                } else if ("base".equals(name) && f.getType() == int.class) {
                    f.setAccessible(true);
                    cachedBarBaseField = f;
                } else if ("liquid".equals(name) && f.getType() == boolean.class) {
                    f.setAccessible(true);
                    cachedBarLiquidField = f;
                } else if ("searchInPill".equals(name) && f.getType() == boolean.class) {
                    f.setAccessible(true);
                    cachedBarSearchInPillField = f;
                }
            }
            try {
                Method m = barCls.getDeclaredMethod("liquidNow");
                m.setAccessible(true);
                cachedBarLiquidNowMethod = m;
            } catch (Throwable ignored) {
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
