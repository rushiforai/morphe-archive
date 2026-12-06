package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;
import kotlin.jvm.functions.Function1;

final class GlassPill {

    static final float NAV_PILL_INSET_DP = 6f;
    // Matches GlassNavPatch.RAIL_GAP_DP, the rail capsule's side gap.
    private static final float RAIL_SIDE_GAP_DP = 12f;
    static final float CAPSULE_CORNER_RADIUS_DP = 18f;
    private static final float ROUND_PILL_CORNER_DP = 100f;
    private static final float LIGHT_PILL_ALPHA = 0.07f;
    private static final float DARK_PILL_ALPHA = 0.14f;

    private static volatile Object navItemShape;

    private static final Function1<Object, Object> NAV_PILL_DRAW =
            new Function1<Object, Object>() {
                @Override
                public Object invoke(Object scope) {
                    try {
                        if (isPillShown() && !GlassSlidingPill.isReady()) {
                            drawNavPill(scope);
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            GlassNavPatch.drawContent(scope);
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                }
            };

    private GlassPill() {}

    static boolean isActive() {
        try {
            return BinocularsMods.isEnabled("glass_navigation")
                    && !GlassNavPatch.railInUse
                    && !GlassSearch.isTablet(GlassSearch.getActivity());
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isPillShown() {
        try {
            return BinocularsMods.isEnabled("glass_navigation");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean onRail() {
        return GlassNavPatch.railInUse || GlassSearch.isTablet(GlassSearch.getActivity());
    }

    static Object navItemModifier(boolean selected, Object modifier) {
        try {
            if (modifier == null || !isPillShown()) {
                return modifier;
            }
            Object result = selected ? GlassBlur.drawWithContent(modifier, NAV_PILL_DRAW) : modifier;
            Object shape = navItemShape;
            if (shape == null) {
                float cornerDp = BinocularsMods.isEnabled("glass_navigation_round")
                        ? ROUND_PILL_CORNER_DP
                        : CAPSULE_CORNER_RADIUS_DP - NAV_PILL_INSET_DP;
                shape = GlassTabLabel.roundedCornerShape(cornerDp);
                if (shape == null) {
                    return result;
                }
                navItemShape = shape;
            }
            return GlassSearch.graphicsLayer(
                    result, 0f, 0f, 0f, 0f, 0f, shape, true, 0, GlassTabLabel.GRAPHICS_LAYER_CLIP_MASK);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    private static void drawNavPill(Object scope) {
        long size = GlassNavPatch.drawScopeSize(scope);
        float scopeWidth = Float.intBitsToFloat((int) (size >>> 32));
        float scopeHeight = Float.intBitsToFloat((int) size);
        if (scopeWidth <= 0f || scopeHeight <= 0f) {
            return;
        }
        float density = GlassNavPatch.getDensity();
        float inset = NAV_PILL_INSET_DP * density;
        boolean rail = onRail();
        float pillWidth;
        float pillHeight;
        float left;
        float top;
        if (rail) {
            float sideInset = (RAIL_SIDE_GAP_DP + NAV_PILL_INSET_DP) * density;
            pillWidth = scopeWidth - (2f * sideInset);
            pillHeight = scopeHeight - (2f * inset);
            left = sideInset;
            top = inset;
        } else {
            pillWidth = scopeWidth - (2f * inset);
            pillHeight = GlassNavPatch.capsuleHeightPx() - (2f * inset);
            left = (scopeWidth - pillWidth) / 2f;
            top = (GlassNavPatch.barRowHeightPx() - pillHeight) / 2f;
        }
        if (pillWidth <= 0f || pillHeight <= 0f) {
            return;
        }
        float roundRadius = rail ? Math.min(pillWidth, pillHeight) / 2f : pillHeight / 2f;
        float radius = BinocularsMods.isEnabled("glass_navigation_round")
                ? roundRadius
                : (CAPSULE_CORNER_RADIUS_DP - NAV_PILL_INSET_DP) * density;
        drawPill(scope, left, top, pillWidth, pillHeight, radius);
    }

    static void drawPill(
            Object scope, float left, float top, float width, float height, float radius) {
        if (width <= 0f || height <= 0f) {
            return;
        }
        boolean dark = GlassNavPatch.glassIsDark();
        int alpha = Math.round(255f * (dark ? DARK_PILL_ALPHA : LIGHT_PILL_ALPHA));
        int argb = (alpha << 24) | (dark ? 0xFFFFFF : 0x000000);
        long color = ((long) argb & 0xFFFFFFFFL) << 32;

        GlassNavPatch.drawRoundRect(
                scope,
                color,
                GlassNavPatch.packFloats(left, top),
                GlassNavPatch.packFloats(width, height),
                GlassNavPatch.packFloats(radius, radius),
                null,
                1.0f,
                0xF0);
    }
}
