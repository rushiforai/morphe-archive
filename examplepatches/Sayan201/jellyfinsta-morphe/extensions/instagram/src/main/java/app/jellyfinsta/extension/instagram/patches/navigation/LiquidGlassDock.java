/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.navigation;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

@SuppressWarnings("unused")
public final class LiquidGlassDock {
    private static final String GRADIENT_VIEW_ID_NAME = "floating_tab_bar_nav_bar_gradient";
    private static final String SHADOW_VIEW_ID_NAME = "tab_bar_shadow";
    private static final String TAB_BAR_ID_NAME = "tab_bar";
    private static final String CONTAINER_MAIN_ID_NAME = "layout_container_main";
    private static final String SWIPE_PAGER_ID_NAME = "swipeable_tab_view_pager";
    private static final String ROOT_CLIPS_LAYOUT_ID_NAME = "root_clips_layout";
    private static final String CLIPS_TAB_ID_NAME = "clips_tab";

    private static final long LITHO_DIMEN_MASK = 0x7ff8000000000000L;
    private static final long LITHO_DIMEN_PX_TAG = 0x7ff9000000000000L;

    private static final WeakHashMap<View, DockController> CONTROLLERS = new WeakHashMap<>();
    private static final WeakHashMap<Object, SettingsScreenEntry> ACTIVE_SETTINGS_SCREENS = new WeakHashMap<>();
    private static final WeakHashMap<Object, PushedReelEntry> ACTIVE_PUSHED_REELS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, WeakReference<Object>> ACTIVE_TAB_HOSTS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> SETTINGS_HIDDEN_BY_DOCK = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> DOCK_HIDDEN_BY_POLICY = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> DOCK_SHOWN_FOR_PUSHED_REEL = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> LAST_NATIVE_TAB_BAR_VISIBILITY = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> PRE_HIDE_TAB_BAR_VISIBILITY = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> PRE_PUSHED_REEL_TAB_BAR_VISIBILITY = new WeakHashMap<>();
    private static volatile int cachedFragmentContainerTagId = -1;
    private static volatile boolean resolvedGetParentFm;
    private static volatile Method getParentFmMethod;
    private static volatile boolean resolvedGetChildFm;
    private static volatile Method getChildFmMethod;
    private static volatile boolean resolvedIsInBackStack;
    private static volatile Method isInBackStackMethod;
    private static final Set<Class<?>> KNOWN_TAB_HOST_CLASSES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Class<?>> KNOWN_CLIPS_FRAGMENT_CLASSES =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final ThreadLocal<Boolean> SUPPRESS_NATIVE_VISIBILITY_CAPTURE = new ThreadLocal<>();
    private static final AtomicBoolean ACTIVITY_TRACKER_REGISTERED = new AtomicBoolean(false);
    private static volatile WeakReference<View> lastTabBarRef;
    private static volatile WeakReference<Activity> lastDockActivityRef;
    private static volatile WeakReference<Activity> resumedActivityRef;
    private static volatile int lastDockLiftFromBottomPx = 0;
    private static volatile float lastDensity = 3f;

    private static final class SettingsScreenEntry {
        final WeakReference<Activity> activityRef;
        final WeakReference<Object> tabHostRef;

        SettingsScreenEntry(@Nullable Activity activity, @Nullable Object tabHost) {
            this.activityRef = new WeakReference<>(activity);
            this.tabHostRef = new WeakReference<>(tabHost);
        }
    }

    private static final class PushedReelEntry {
        final WeakReference<Activity> activityRef;
        final WeakReference<Object> tabHostRef;
        boolean active;

        PushedReelEntry(@Nullable Activity activity, @Nullable Object tabHost, boolean active) {
            this.activityRef = new WeakReference<>(activity);
            this.tabHostRef = new WeakReference<>(tabHost);
            this.active = active;
        }
    }

    private static int cachedGradientId = -1;
    private static int cachedShadowId = -1;
    private static int cachedTabBarId = -1;
    private static int cachedContainerMainId = -1;
    private static int cachedSwipePagerId = -1;
    private static int cachedRootClipsLayoutId = -1;
    private static int cachedClipsTabId = -1;

    /**
     * Ported from NexText's PitchBlackChrome.kt (`LIQUID_GLASS_REFRACTION_AGSL`).
     */
    public static final String LIQUID_GLASS_REFRACTION_AGSL = ""
            + "uniform shader contents;\n"
            + "uniform float2 uSize;\n"
            + "uniform float uRadius;\n"
            + "uniform float4 uAccent;\n"
            + "uniform float uExpand;\n"
            + "uniform float uFrost;\n"
            + "uniform float uRim;\n"
            + "uniform float uFlat;\n"
            + "uniform float4 uInk;\n"
            + "\n"
            + "float sdRoundedBox(float2 p, float2 b, float r) {\n"
            + "    float2 q = abs(p) - b + float2(r);\n"
            + "    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;\n"
            + "}\n"
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 halfSize = uSize * 0.5;\n"
            + "    float2 p = fragCoord - halfSize;\n"
            + "    float r = min(uRadius, min(halfSize.x, halfSize.y));\n"
            + "    float d = sdRoundedBox(p, halfSize, r);\n"
            + "    if (d > 0.0) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "    float2 eps = float2(1.5, 0.0);\n"
            + "    float2 grad = float2(\n"
            + "        sdRoundedBox(p + eps.xy, halfSize, r) - sdRoundedBox(p - eps.xy, halfSize, r),\n"
            + "        sdRoundedBox(p + eps.yx, halfSize, r) - sdRoundedBox(p - eps.yx, halfSize, r)\n"
            + "    );\n"
            + "    float gradLen = length(grad);\n"
            + "    float2 n = gradLen > 1e-4 ? (grad / gradLen) : float2(0.0, -1.0);\n"
            + "    float distIn = -d;\n"
            + "    float frost = clamp(uFrost, 0.0, 1.0);\n"
            + "    float expandP = clamp(uExpand, 0.0, 1.0);\n"
            + "    float flatness = clamp(uFlat, 0.0, 1.0);\n"
            + "    float thickness = mix(28.0 + 8.0 * expandP, 22.0 + 8.0 * expandP, flatness);\n"
            + "    float edgeRatio = clamp(distIn / thickness, 0.0, 1.0);\n"
            + "    float bendFactor = pow(1.0 - edgeRatio, 2.2);\n"
            + "    float bendAmount = bendFactor * mix(26.0 + 20.0 * expandP, 20.0 + 16.0 * expandP, flatness);\n"
            + "    float2 lo = float2(1.0);\n"
            + "    float2 hi = max(uSize - float2(1.0), lo);\n"
            + "    float2 refractCoord = clamp(fragCoord - n * bendAmount, lo, hi);\n"
            + "    half4 cBase = (\n"
            + "        contents.eval(refractCoord) +\n"
            + "        contents.eval(clamp(refractCoord + float2(0.85, 0.85), lo, hi)) +\n"
            + "        contents.eval(clamp(refractCoord + float2(-0.85, 0.85), lo, hi)) +\n"
            + "        contents.eval(clamp(refractCoord + float2(0.0, -1.0), lo, hi))\n"
            + "    ) * 0.25;\n"
            + "    half4 acc = cBase;\n"
            + "    float taps = 1.0;\n"
            + "    if (frost > 0.02) {\n"
            + "        float radius = 1.5 + 10.0 * frost;\n"
            + "        for (int i = 0; i < 12; i++) {\n"
            + "            float fi = float(i);\n"
            + "            float ang = fi * 2.39996323;\n"
            + "            float rr = radius * sqrt((fi + 0.5) / 12.0);\n"
            + "            float2 off = float2(cos(ang), sin(ang)) * rr;\n"
            + "            acc += contents.eval(clamp(refractCoord + off, lo, hi));\n"
            + "            taps += 1.0;\n"
            + "        }\n"
            + "    }\n"
            + "    float3 rgb = (acc / taps).rgb;\n"
            + "    float rimBlur = 2.0 * (1.0 - edgeRatio) * (1.0 - 0.5 * frost);\n"
            + "    if (rimBlur > 0.35) {\n"
            + "        half4 c1 = contents.eval(clamp(refractCoord + float2(rimBlur, 0.0), lo, hi));\n"
            + "        half4 c2 = contents.eval(clamp(refractCoord - float2(rimBlur, 0.0), lo, hi));\n"
            + "        half4 c3 = contents.eval(clamp(refractCoord + float2(0.0, rimBlur), lo, hi));\n"
            + "        half4 c4 = contents.eval(clamp(refractCoord - float2(0.0, rimBlur), lo, hi));\n"
            + "        rgb = mix(rgb, (rgb + c1.rgb + c2.rgb + c3.rgb + c4.rgb) * 0.2, 0.55);\n"
            + "    }\n"
            + "    float luma = dot(rgb, float3(0.299, 0.587, 0.114));\n"
            + "    rgb = mix(float3(luma), rgb, mix(1.15, 1.08, flatness));\n"
            + "    float film = 0.36 * frost * (1.0 - 0.75 * flatness);\n"
            + "    rgb = mix(rgb, mix(rgb, float3(1.0), 0.45) + float3(0.02), film);\n"
            + "    rgb = mix(rgb, float3(1.0), 0.03 * flatness);\n"
            + "    float bodyShade = smoothstep(-0.1, 1.0, p.y / max(halfSize.y, 1.0)) * 0.10 * (1.0 - 0.5 * flatness);\n"
            + "    rgb *= (1.0 - bodyShade);\n"
            + "    float rimMult = uRim * (2.22 + 0.60 * expandP);\n"
            + "    float outerHairline = smoothstep(2.6, 0.0, distIn);\n"
            + "    float groove = smoothstep(1.5, 4.0, distIn) * (1.0 - smoothstep(4.0, 7.5, distIn));\n"
            + "    rgb *= (1.0 - 0.50 * groove * clamp(rimMult, 0.0, 1.3));\n"
            + "    float innerBevelBand = smoothstep(3.5, 8.5, distIn) * (1.0 - smoothstep(8.5, 20.0, distIn));\n"
            + "    float topLeftLight = clamp(dot(-n, normalize(float2(0.35, 0.94))), 0.0, 1.0);\n"
            + "    float bottomLight = clamp(n.y, 0.0, 1.0);\n"
            + "    float dirLight = pow(topLeftLight, 1.3) * 0.95 + pow(bottomLight, 1.6) * 0.55;\n"
            + "    float fresnelGlow = pow(1.0 - edgeRatio, 2.8) * (0.32 + 0.30 * expandP);\n"
            + "    float hairline = outerHairline * (0.45 + 0.35 * expandP + 0.25 * dirLight);\n"
            + "    float bead = innerBevelBand * dirLight * (0.28 + 0.62 * expandP) + fresnelGlow * 0.22;\n"
            + "    float spec = (hairline + bead) * rimMult;\n"
            + "    rgb += uInk.rgb * spec;\n"
            + "    return half4(clamp(rgb, 0.0, 1.0), 1.0);\n"
            + "}\n";

    /**
     * Premium Glass AGSL shader ported from YouPlay (`Shaders.kt` / `LiquidGlass.kt`):
     * 7-tap spectral chromatic aberration (rainbow prism edge dispersion), circular lens
     * refraction profile with depth effect, 1.55x vibrancy, lighter frost blur, and top
     * specular gloss sheen. Android 13+ (API 33+) only; opt-in (default off).
     */
    public static final String LIQUID_GLASS_PREMIUM_REFRACTION_AGSL = ""
            + "uniform shader contents;\n"
            + "uniform float2 uSize;\n"
            + "uniform float uRadius;\n"
            + "uniform float uExpand;\n"
            + "uniform float uFrost;\n"
            + "uniform float uRim;\n"
            + "uniform float uFlat;\n"
            + "uniform float4 uInk;\n"
            + "uniform float uLensHeight;\n"
            + "uniform float uLensAmount;\n"
            + "uniform float uDispersion;\n"
            + "\n"
            + "float sdRoundedBox(float2 p, float2 b, float r) {\n"
            + "    float2 q = abs(p) - b + float2(r);\n"
            + "    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;\n"
            + "}\n"
            + "\n"
            + "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {\n"
            + "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n"
            + "    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {\n"
            + "        float2 mc = max(cornerCoord, float2(0.0));\n"
            + "        float ml = length(mc);\n"
            + "        return sign(coord) * (ml > 1e-4 ? (mc / ml) : float2(0.0, 1.0));\n"
            + "    } else {\n"
            + "        float gradX = step(cornerCoord.y, cornerCoord.x);\n"
            + "        return sign(coord) * float2(gradX, 1.0 - gradX);\n"
            + "    }\n"
            + "}\n"
            + "\n"
            + "float circleMap(float x) {\n"
            + "    return 1.0 - sqrt(max(1.0 - x * x, 0.0));\n"
            + "}\n"
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 halfSize = uSize * 0.5;\n"
            + "    float2 p = fragCoord - halfSize;\n"
            + "    float r = min(uRadius, min(halfSize.x, halfSize.y));\n"
            + "    float sd = sdRoundedBox(p, halfSize, r);\n"
            + "    if (sd > 0.0) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "    float distIn = -sd;\n"
            + "    float frost = clamp(uFrost, 0.0, 1.0);\n"
            + "    float expandP = clamp(uExpand, 0.0, 1.0);\n"
            + "    float flatness = clamp(uFlat, 0.0, 1.0);\n"
            + "    float2 lo = float2(1.0);\n"
            + "    float2 hi = max(uSize - float2(1.0), lo);\n"
            + "    float lensH = max(uLensHeight, 1.0);\n"
            + "    float gradRadius = min(r * 1.5, min(halfSize.x, halfSize.y));\n"
            + "    float2 n = gradSdRoundedRect(p, halfSize, gradRadius);\n"
            + "    float2 refractedCoord = fragCoord;\n"
            + "    float2 dispersedCoord = float2(0.0);\n"
            + "    if (distIn < lensH) {\n"
            + "        float t = clamp(1.0 - distIn / lensH, 0.0, 1.0);\n"
            + "        float d = circleMap(t) * (-uLensAmount);\n"
            + "        float pLen = length(p);\n"
            + "        float2 depthDir = pLen > 1e-4 ? (p / pLen) : float2(0.0);\n"
            + "        float2 gradRaw = n + depthDir;\n"
            + "        float gLen = length(gradRaw);\n"
            + "        float2 grad = gLen > 1e-4 ? (gradRaw / gLen) : n;\n"
            + "        refractedCoord = clamp(fragCoord + d * grad, lo, hi);\n"
            + "        float dispIntensity = uDispersion * ((p.x * p.y) / max(halfSize.x * halfSize.y, 1.0));\n"
            + "        dispersedCoord = d * grad * dispIntensity;\n"
            + "    }\n"
            + "    half4 red = contents.eval(clamp(refractedCoord + dispersedCoord, lo, hi));\n"
            + "    half4 orange = contents.eval(clamp(refractedCoord + dispersedCoord * (2.0 / 3.0), lo, hi));\n"
            + "    half4 yellow = contents.eval(clamp(refractedCoord + dispersedCoord * (1.0 / 3.0), lo, hi));\n"
            + "    half4 green = contents.eval(refractedCoord);\n"
            + "    half4 cyan = contents.eval(clamp(refractedCoord - dispersedCoord * (1.0 / 3.0), lo, hi));\n"
            + "    half4 blue = contents.eval(clamp(refractedCoord - dispersedCoord * (2.0 / 3.0), lo, hi));\n"
            + "    half4 purple = contents.eval(clamp(refractedCoord - dispersedCoord, lo, hi));\n"
            + "    float3 rgb = float3(\n"
            + "        red.r / 3.5 + orange.r / 3.5 + yellow.r / 3.5 + purple.r / 7.0,\n"
            + "        orange.g / 7.0 + yellow.g / 3.5 + green.g / 3.5 + cyan.g / 3.5,\n"
            + "        cyan.b / 3.0 + blue.b / 3.0 + purple.b / 3.0\n"
            + "    );\n"
            + "    if (frost > 0.04) {\n"
            + "        float blurR = 1.0 + 7.5 * frost;\n"
            + "        float3 blurAcc = rgb;\n"
            + "        for (int i = 0; i < 8; i++) {\n"
            + "            float fi = float(i);\n"
            + "            float ang = fi * 2.39996323;\n"
            + "            float rr = blurR * sqrt((fi + 0.5) / 8.0);\n"
            + "            float2 off = float2(cos(ang), sin(ang)) * rr;\n"
            + "            blurAcc += contents.eval(clamp(refractedCoord + off, lo, hi)).rgb;\n"
            + "        }\n"
            + "        rgb = mix(rgb, blurAcc / 9.0, clamp(frost * 0.65, 0.0, 0.72));\n"
            + "    }\n"
            + "    float luma = dot(rgb, float3(0.299, 0.587, 0.114));\n"
            + "    rgb = mix(float3(luma), rgb, 1.55);\n"
            + "    float isLight = step(0.5, 1.0 - dot(uInk.rgb, float3(0.299, 0.587, 0.114)));\n"
            + "    float glossTop = mix(0.14, 0.22, isLight);\n"
            + "    float glossFade = 1.0 - smoothstep(0.0, 0.45, fragCoord.y / max(uSize.y, 1.0));\n"
            + "    rgb = mix(rgb, float3(1.0), glossTop * glossFade * (1.0 - 0.35 * flatness));\n"
            + "    float edgeRatio = clamp(distIn / lensH, 0.0, 1.0);\n"
            + "    float rimMult = uRim * (2.22 + 0.60 * expandP);\n"
            + "    float outerHairline = smoothstep(2.6, 0.0, distIn);\n"
            + "    float innerBevelBand = smoothstep(3.5, 8.5, distIn) * (1.0 - smoothstep(8.5, 20.0, distIn));\n"
            + "    float topLeftLight = clamp(dot(-n, normalize(float2(0.35, 0.94))), 0.0, 1.0);\n"
            + "    float bottomLight = clamp(n.y, 0.0, 1.0);\n"
            + "    float dirLight = pow(topLeftLight, 1.3) * 0.95 + pow(bottomLight, 1.6) * 0.55;\n"
            + "    float fresnelGlow = pow(1.0 - edgeRatio, 2.8) * (0.32 + 0.30 * expandP);\n"
            + "    float hairline = outerHairline * (0.45 + 0.35 * expandP + 0.25 * dirLight);\n"
            + "    float bead = innerBevelBand * dirLight * (0.28 + 0.62 * expandP) + fresnelGlow * 0.22;\n"
            + "    float spec = (hairline + bead) * rimMult;\n"
            + "    rgb += uInk.rgb * spec;\n"
            + "    return half4(clamp(rgb, 0.0, 1.0), 1.0);\n"
            + "}\n";

    static final class GlassConfig {
        final boolean capsuleShape;
        final int heightPercent;
        final int maxWidthPercent;
        final int buttonSpacingDp;
        final int frostPercent;
        final int rimPercent;
        final boolean premiumGlass;

        GlassConfig(
                boolean capsuleShape,
                int heightPercent,
                int maxWidthPercent,
                int buttonSpacingDp,
                int frostPercent,
                int rimPercent
        ) {
            this(capsuleShape, heightPercent, maxWidthPercent, buttonSpacingDp, frostPercent, rimPercent, false);
        }

        GlassConfig(
                boolean capsuleShape,
                int heightPercent,
                int maxWidthPercent,
                int buttonSpacingDp,
                int frostPercent,
                int rimPercent,
                boolean premiumGlass
        ) {
            this.capsuleShape = capsuleShape;
            this.heightPercent = clampInt(heightPercent, 80, 135);
            this.maxWidthPercent = clampInt(maxWidthPercent, 65, 100);
            this.buttonSpacingDp = clampInt(buttonSpacingDp, 0, 24);
            this.frostPercent = clampInt(frostPercent, 0, 100);
            this.rimPercent = clampInt(rimPercent, 0, 100);
            this.premiumGlass = premiumGlass;
        }

        float frost() {
            return frostPercent / 100f;
        }

        float rim() {
            return rimPercent / 100f;
        }

        int signature() {
            int h = capsuleShape ? 1 : 0;
            h = 31 * h + heightPercent;
            h = 31 * h + maxWidthPercent;
            h = 31 * h + buttonSpacingDp;
            h = 31 * h + frostPercent;
            h = 31 * h + rimPercent;
            h = 31 * h + (premiumGlass ? 1 : 0);
            return h;
        }
    }

    private LiquidGlassDock() {
    }

    public static void onFloatingTabBarStyled(@Nullable View tabBar) {
        onFloatingTabBarStyled(tabBar != null ? unwrapActivity(tabBar.getContext()) : null, tabBar);
    }

    public static void onFloatingTabBarStyled(@Nullable Activity activity, @Nullable View tabBar) {
        if (tabBar == null || !Pref.liquidGlassDock()) return;
        if (activity == null) {
            activity = unwrapActivity(tabBar.getContext());
        }
        try {
            DockController controller = getOrCreateController(tabBar);
            controller.captureBaselineIfNeeded(tabBar);
            controller.attach(activity, tabBar);
            if (isDockHiddenFor(activity)) {
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    if (!Boolean.TRUE.equals(DOCK_HIDDEN_BY_POLICY.get(activity))) {
                        PRE_HIDE_TAB_BAR_VISIBILITY.put(activity, tabBar.getVisibility());
                        DOCK_HIDDEN_BY_POLICY.put(activity, Boolean.TRUE);
                    }
                    if (isSettingsHiddenFor(activity)) {
                        SETTINGS_HIDDEN_BY_DOCK.put(activity, Boolean.TRUE);
                    }
                }
                if (tabBar.getVisibility() != View.GONE) {
                    tabBar.setVisibility(View.GONE);
                }
                hideShadowAndGradient(tabBar);
                return;
            }
            if (isPushedReelActiveFor(activity)) {
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    if (!Boolean.TRUE.equals(DOCK_SHOWN_FOR_PUSHED_REEL.get(activity))) {
                        PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.put(activity, tabBar.getVisibility());
                        DOCK_SHOWN_FOR_PUSHED_REEL.put(activity, Boolean.TRUE);
                    }
                }
                if (tabBar.getVisibility() != View.VISIBLE) {
                    tabBar.setVisibility(View.VISIBLE);
                }
            }
            controller.applyConfigAndLayout(tabBar, readConfig());
            ensureFullBleedContainers(activity, tabBar);
            stripExistingTabItemPills(tabBar, controller);
        } catch (Throwable t) {
            Logger.printException(() -> "LiquidGlassDock: onFloatingTabBarStyled failed", t);
        }
    }

    public static boolean onTabChildTouch(@Nullable View childView, @Nullable MotionEvent event) {
        if (childView == null || event == null || !Pref.liquidGlassDock()) return false;
        ViewParent parent = childView.getParent();
        if (!(parent instanceof ViewGroup)) return false;
        DockController controller = CONTROLLERS.get((View) parent);
        if (controller == null) return false;
        return controller.handleTouch(childView, event, false);
    }

    static float getAnimatedIndexForTest(@Nullable View tabBar) {
        DockController controller = tabBar != null ? CONTROLLERS.get(tabBar) : null;
        return controller != null ? controller.animatedIndex : -1f;
    }

    static float getPopProgressForTest(@Nullable View tabBar) {
        DockController controller = tabBar != null ? CONTROLLERS.get(tabBar) : null;
        return controller != null ? controller.popProgress : -1f;
    }

    static boolean isDraggingForTest(@Nullable View tabBar) {
        DockController controller = tabBar != null ? CONTROLLERS.get(tabBar) : null;
        return controller != null && controller.isDragging;
    }

    static void stepDockAnimForTest(@Nullable View tabBar, long frameTimeNanos) {
        DockController controller = tabBar != null ? CONTROLLERS.get(tabBar) : null;
        if (controller != null) {
            controller.doFrame(frameTimeNanos);
        }
    }

    public static int getGradientViewId() {
        return resolveGradientId();
    }

    public static int getShadowViewId() {
        return resolveShadowId();
    }

    public static int computeDockWashColor(boolean darkMode, float frost) {
        return computeDockWashColor(darkMode, frost, false);
    }

    public static int computeDockWashColor(boolean darkMode, float frost, boolean premiumGlass) {
        float clampedFrost = clamp(frost, 0f, 1f);
        float wash;
        if (premiumGlass) {
            wash = darkMode ? (0.04f + 0.12f * clampedFrost) : (0.06f + 0.14f * clampedFrost);
        } else {
            wash = darkMode ? (0.06f + 0.16f * clampedFrost) : (0.08f + 0.18f * clampedFrost);
        }
        int washAlpha = Math.round(clamp(wash, 0f, 0.85f) * 255f);
        return darkMode
                ? Color.argb(washAlpha, 16, 19, 24)
                : Color.argb(washAlpha, 244, 247, 252);
    }

    public static boolean isPremiumGlassEnabled() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && Pref.liquidGlassDockPremiumGlass();
    }

    public static boolean isTouchInDockTopGuard(@Nullable View childView, @Nullable MotionEvent event) {
        if (childView == null || event == null || !Pref.liquidGlassDock()) return false;
        ViewParent parent = childView.getParent();
        if (!(parent instanceof ViewGroup)) return false;
        View tabBar = (View) parent;
        DockController controller = CONTROLLERS.get(tabBar);
        if (controller == null) return false;
        return !controller.isTouchInsideDockSurface(tabBar, childView, event, false);
    }

    public static float getDockTopGuardPx(@Nullable Activity activity) {
        float density = activity != null
                ? activity.getResources().getDisplayMetrics().density
                : lastDensity;
        if (density <= 0f) density = 1f;
        return readConfig().capsuleShape ? (4f * density) : (2f * density);
    }

    public static boolean getDockBoundsOnScreen(@Nullable Activity activity, @NonNull Rect outBounds) {
        if (activity != null && isDockHiddenFor(activity)) {
            return false;
        }
        View tabBar = resolveActiveTabBar(activity);
        if (tabBar == null || tabBar.getVisibility() != View.VISIBLE
                || tabBar.getAlpha() <= 0.05f
                || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
            return false;
        }
        int[] loc = new int[2];
        tabBar.getLocationOnScreen(loc);
        DockController controller = CONTROLLERS.get(tabBar);
        if (controller != null && !controller.drawable.getBounds().isEmpty()) {
            Rect b = controller.drawable.getBounds();
            outBounds.set(loc[0] + b.left, loc[1] + b.top, loc[0] + b.right, loc[1] + b.bottom);
            return true;
        }
        outBounds.set(loc[0], loc[1], loc[0] + tabBar.getWidth(), loc[1] + tabBar.getHeight());
        return true;
    }

    public static boolean getDockBoundsInWindow(@Nullable Activity activity, @NonNull Rect outBounds) {
        View tabBar = resolveActiveTabBar(activity);
        if (tabBar == null || tabBar.getVisibility() != View.VISIBLE
                || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
            return false;
        }
        int[] loc = new int[2];
        tabBar.getLocationInWindow(loc);
        DockController controller = CONTROLLERS.get(tabBar);
        if (controller != null && !controller.drawable.getBounds().isEmpty()) {
            Rect b = controller.drawable.getBounds();
            outBounds.set(loc[0] + b.left, loc[1] + b.top, loc[0] + b.right, loc[1] + b.bottom);
            return true;
        }
        outBounds.set(loc[0], loc[1], loc[0] + tabBar.getWidth(), loc[1] + tabBar.getHeight());
        return true;
    }

    @Nullable
    private static View resolveActiveTabBar(@Nullable Activity activity) {
        View tabBar = lastTabBarRef != null ? lastTabBarRef.get() : null;
        if (tabBar != null && activity != null && unwrapActivity(tabBar.getContext()) != activity) {
            tabBar = null;
        }
        if ((tabBar == null || !tabBar.isAttachedToWindow()) && activity != null) {
            int tabBarId = resolveTabBarId();
            if (tabBarId != 0) {
                tabBar = activity.findViewById(tabBarId);
            }
        }
        return tabBar;
    }

    public static int getDockTopFromBottomPx(@Nullable Activity activity) {
        if (activity != null) {
            View content = activity.findViewById(android.R.id.content);
            Rect dockRect = new Rect();
            if (content != null && content.getHeight() > 0 && getDockBoundsInWindow(activity, dockRect)) {
                int[] contentLoc = new int[2];
                content.getLocationInWindow(contentLoc);
                int contentBottom = contentLoc[1] + content.getHeight();
                int lift = contentBottom - dockRect.top;
                if (lift > 0) {
                    return lift;
                }
            }
        }
        if (lastDockLiftFromBottomPx > 0) {
            return lastDockLiftFromBottomPx;
        }
        float density = activity != null
                ? activity.getResources().getDisplayMetrics().density
                : lastDensity;
        return Math.round(88f * Math.max(1f, density));
    }

    public static void setNativeTabBarVisibility(@Nullable Activity activity, int visibility) {
        if (activity == null) return;
        int tabBarId = resolveTabBarId();
        View tabBar = tabBarId != 0 ? activity.findViewById(tabBarId) : null;
        if (tabBar != null && tabBar.getVisibility() != visibility) {
            tabBar.setVisibility(visibility);
        }
    }

    private static void setNativeTabBarVisibilityInternal(@Nullable Activity activity, int visibility) {
        if (activity == null) return;
        SUPPRESS_NATIVE_VISIBILITY_CAPTURE.set(Boolean.TRUE);
        try {
            setNativeTabBarVisibility(activity, visibility);
        } finally {
            SUPPRESS_NATIVE_VISIBILITY_CAPTURE.remove();
        }
    }

    /**
     * Guards Instagram's native {@code MainTabUtil.setTabBarVisibility(Activity, int)} so that
     * Settings screens and Story-opened pushed Reels (where {@code tabBar} was {@code GONE}
     * before entering and an inline {@code "Add comment..."} bar occupies the bottom) keep the
     * dock hidden, while Home-feed pushed Reels (where {@code tabBar} was {@code VISIBLE})
     * keep the dock visible. Always records Instagram's own visibility preference.
     */
    public static int onNativeTabBarVisibilityRequested(@Nullable Activity activity, int requestedVisibility) {
        if (activity == null || !Pref.liquidGlassDock()) {
            return requestedVisibility;
        }
        if (!Boolean.TRUE.equals(SUPPRESS_NATIVE_VISIBILITY_CAPTURE.get())) {
            synchronized (ACTIVE_SETTINGS_SCREENS) {
                LAST_NATIVE_TAB_BAR_VISIBILITY.put(activity, requestedVisibility);
            }
        }
        if (isDockHiddenFor(activity)) {
            return View.GONE;
        }
        if (isPushedReelActiveFor(activity)) {
            return View.VISIBLE;
        }
        return requestedVisibility;
    }

    public static void onSettingsScreenOpened(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment) || !Pref.liquidGlassDock()) {
            return;
        }
        Fragment fragment = (Fragment) fragmentObj;
        onSettingsScreenOpened(fragment, fragment.getParentFragment(), fragment.getActivity());
    }

    static void onSettingsScreenOpened(
            @Nullable Object fragment,
            @Nullable Object parentFragment,
            @Nullable Activity activity
    ) {
        if (fragment == null || activity == null || !Pref.liquidGlassDock()) return;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (parentFragment != null) {
                ACTIVE_TAB_HOSTS.put(activity, new WeakReference<>(parentFragment));
            }
            ACTIVE_SETTINGS_SCREENS.put(fragment, new SettingsScreenEntry(activity, parentFragment));
        }
        syncDockVisibility(activity);
    }

    public static void onSettingsScreenDestroyed(@Nullable Object fragment) {
        if (fragment == null) return;
        Activity activity;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            SettingsScreenEntry removed = ACTIVE_SETTINGS_SCREENS.remove(fragment);
            if (removed == null) return;
            activity = removed.activityRef.get();
        }
        if (activity != null) {
            syncDockVisibility(activity);
        }
    }

    public static void onTabHostResumed(@Nullable Object tabHostObj) {
        if (!(tabHostObj instanceof Fragment) || !Pref.liquidGlassDock()) {
            return;
        }
        Fragment tabHost = (Fragment) tabHostObj;
        KNOWN_TAB_HOST_CLASSES.add(tabHost.getClass());
        onTabHostResumed(tabHost, tabHost.getActivity());
    }

    static void onTabHostResumed(@Nullable Object tabHost, @Nullable Activity activity) {
        if (tabHost == null || activity == null || !Pref.liquidGlassDock()) return;
        if (resumedActivityRef == null || resumedActivityRef.get() == null) {
            resumedActivityRef = new WeakReference<>(activity);
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            ACTIVE_TAB_HOSTS.put(activity, new WeakReference<>(tabHost));
            pruneStaleTabRootReelsLocked(activity);
        }
        syncDockVisibility(activity);
    }

    static void onPushedReelStateChanged(
            @Nullable Object fragment,
            @Nullable Object tabHost,
            @Nullable Activity activity,
            boolean active
    ) {
        if (fragment == null || activity == null || !Pref.liquidGlassDock()) return;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (active && !PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.containsKey(activity)) {
                int preVis;
                if (Boolean.TRUE.equals(DOCK_HIDDEN_BY_POLICY.get(activity))
                        && PRE_HIDE_TAB_BAR_VISIBILITY.containsKey(activity)) {
                    Integer saved = PRE_HIDE_TAB_BAR_VISIBILITY.get(activity);
                    preVis = saved != null ? saved : View.VISIBLE;
                } else {
                    preVis = resolvePreHideVisibility(activity);
                }
                PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.put(activity, preVis);
                DOCK_SHOWN_FOR_PUSHED_REEL.put(activity, preVis == View.VISIBLE);
            }
            if (tabHost != null) {
                ACTIVE_TAB_HOSTS.put(activity, new WeakReference<>(tabHost));
            }
            PushedReelEntry existing = ACTIVE_PUSHED_REELS.get(fragment);
            if (existing != null) {
                existing.active = active;
            } else {
                ACTIVE_PUSHED_REELS.put(fragment, new PushedReelEntry(activity, tabHost, active));
            }
        }
        syncDockVisibility(activity);
    }

    static void onPushedReelDestroyed(@Nullable Object fragment) {
        if (fragment == null) return;
        Activity activity;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            PushedReelEntry removed = ACTIVE_PUSHED_REELS.remove(fragment);
            if (removed == null) return;
            activity = removed.activityRef.get();
        }
        if (activity != null) {
            syncDockVisibility(activity);
        }
    }

    static boolean isSettingsHiddenFor(@Nullable Activity activity) {
        if (activity == null || !Pref.liquidGlassDock()) return false;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (ACTIVE_SETTINGS_SCREENS.isEmpty()) return false;
            WeakReference<Object> activeTabHostRef = ACTIVE_TAB_HOSTS.get(activity);
            Object activeTabHost = activeTabHostRef != null ? activeTabHostRef.get() : null;
            for (SettingsScreenEntry entry : ACTIVE_SETTINGS_SCREENS.values()) {
                if (entry == null || entry.activityRef.get() != activity) continue;
                Object entryTabHost = entry.tabHostRef.get();
                if (entryTabHost == null || activeTabHost == null || entryTabHost == activeTabHost) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isPushedReelActiveFor(@Nullable Activity activity) {
        if (activity == null || !Pref.liquidGlassDock()) return false;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (ACTIVE_PUSHED_REELS.isEmpty()) return false;
            WeakReference<Object> activeTabHostRef = ACTIVE_TAB_HOSTS.get(activity);
            Object activeTabHost = activeTabHostRef != null ? activeTabHostRef.get() : null;
            for (PushedReelEntry entry : ACTIVE_PUSHED_REELS.values()) {
                if (entry == null || !entry.active || entry.activityRef.get() != activity) continue;
                Object entryTabHost = entry.tabHostRef.get();
                if (entryTabHost == null || activeTabHost == null || entryTabHost == activeTabHost) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isPushedReelHiddenFor(@Nullable Activity activity) {
        if (activity == null || !Pref.liquidGlassDock() || !isPushedReelActiveFor(activity)) {
            return false;
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            Integer preVis = PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.get(activity);
            return preVis != null && preVis != View.VISIBLE;
        }
    }

    public static boolean isDockHiddenFor(@Nullable Activity activity) {
        return isSettingsHiddenFor(activity) || isPushedReelHiddenFor(activity);
    }

    static void setRootClipsLayoutIdForTest(int id) {
        cachedRootClipsLayoutId = id;
    }

    static void clearSettingsTrackingForTest() {
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            ACTIVE_SETTINGS_SCREENS.clear();
            ACTIVE_PUSHED_REELS.clear();
            ACTIVE_TAB_HOSTS.clear();
            SETTINGS_HIDDEN_BY_DOCK.clear();
            DOCK_HIDDEN_BY_POLICY.clear();
            DOCK_SHOWN_FOR_PUSHED_REEL.clear();
            LAST_NATIVE_TAB_BAR_VISIBILITY.clear();
            PRE_HIDE_TAB_BAR_VISIBILITY.clear();
            PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.clear();
        }
        KNOWN_TAB_HOST_CLASSES.clear();
        KNOWN_CLIPS_FRAGMENT_CLASSES.clear();
        cachedRootClipsLayoutId = -1;
        cachedClipsTabId = -1;
        cachedFragmentContainerTagId = -1;
        lastTabBarRef = null;
        lastDockActivityRef = null;
        resumedActivityRef = null;
        lastDockLiftFromBottomPx = 0;
    }

    private static int resolvePreHideVisibility(@Nullable Activity activity) {
        if (activity == null) return View.VISIBLE;
        View tabBar = findTrackedTabBarFor(activity);
        if (tabBar != null) {
            return tabBar.getVisibility();
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            Integer lastNative = LAST_NATIVE_TAB_BAR_VISIBILITY.get(activity);
            return lastNative != null ? lastNative : View.VISIBLE;
        }
    }

    private static void syncDockVisibility(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean settingsHidden = isSettingsHiddenFor(activity);
        boolean pushedReelActive = isPushedReelActiveFor(activity);
        boolean pushedReelHidden = pushedReelActive && isPushedReelHiddenFor(activity);
        try {
            if (settingsHidden || pushedReelHidden) {
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    if (!Boolean.TRUE.equals(DOCK_HIDDEN_BY_POLICY.get(activity))) {
                        PRE_HIDE_TAB_BAR_VISIBILITY.put(activity, resolvePreHideVisibility(activity));
                        DOCK_HIDDEN_BY_POLICY.put(activity, Boolean.TRUE);
                    }
                    if (settingsHidden) {
                        SETTINGS_HIDDEN_BY_DOCK.put(activity, Boolean.TRUE);
                    } else {
                        SETTINGS_HIDDEN_BY_DOCK.remove(activity);
                    }
                }
                setNativeTabBarVisibilityInternal(activity, View.GONE);
                View tabBar = findTrackedTabBarFor(activity);
                if (tabBar != null) {
                    if (tabBar.getVisibility() != View.GONE) {
                        tabBar.setVisibility(View.GONE);
                    }
                    hideShadowAndGradient(tabBar);
                }
            } else if (pushedReelActive) {
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    SETTINGS_HIDDEN_BY_DOCK.remove(activity);
                    DOCK_HIDDEN_BY_POLICY.remove(activity);
                    PRE_HIDE_TAB_BAR_VISIBILITY.remove(activity);
                    if (!Boolean.TRUE.equals(DOCK_SHOWN_FOR_PUSHED_REEL.get(activity))) {
                        PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.put(activity, resolvePreHideVisibility(activity));
                        DOCK_SHOWN_FOR_PUSHED_REEL.put(activity, Boolean.TRUE);
                    }
                }
                setNativeTabBarVisibilityInternal(activity, View.VISIBLE);
                View tabBar = findTrackedTabBarFor(activity);
                if (tabBar != null) {
                    if (tabBar.getVisibility() != View.VISIBLE) {
                        tabBar.setVisibility(View.VISIBLE);
                    }
                    DockController controller = CONTROLLERS.get(tabBar);
                    if (controller != null) {
                        controller.applyConfigAndLayout(tabBar, readConfig());
                    }
                    ensureFullBleedContainers(activity, tabBar);
                    tabBar.invalidate();
                }
            } else {
                Integer preHideVis;
                Integer prePushedReelVis;
                boolean wasHidden;
                boolean wasShownForPushedReel;
                boolean hadPushedReelPreVis;
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    SETTINGS_HIDDEN_BY_DOCK.remove(activity);
                    wasHidden = Boolean.TRUE.equals(DOCK_HIDDEN_BY_POLICY.remove(activity));
                    preHideVis = PRE_HIDE_TAB_BAR_VISIBILITY.remove(activity);
                    wasShownForPushedReel = Boolean.TRUE.equals(DOCK_SHOWN_FOR_PUSHED_REEL.remove(activity));
                    hadPushedReelPreVis = PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.containsKey(activity);
                    prePushedReelVis = PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.remove(activity);
                }
                if (wasHidden || wasShownForPushedReel || hadPushedReelPreVis) {
                    int restoreVis;
                    if (prePushedReelVis != null) {
                        restoreVis = prePushedReelVis;
                    } else if (preHideVis != null) {
                        restoreVis = preHideVis;
                    } else {
                        restoreVis = View.VISIBLE;
                    }
                    setNativeTabBarVisibilityInternal(activity, restoreVis);
                    View tabBar = findTrackedTabBarFor(activity);
                    if (tabBar != null) {
                        if (tabBar.getVisibility() != restoreVis) {
                            tabBar.setVisibility(restoreVis);
                        }
                        if (restoreVis == View.VISIBLE) {
                            DockController controller = CONTROLLERS.get(tabBar);
                            if (controller != null) {
                                controller.applyConfigAndLayout(tabBar, readConfig());
                            }
                            ensureFullBleedContainers(activity, tabBar);
                            tabBar.invalidate();
                        } else {
                            hideShadowAndGradient(tabBar);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "LiquidGlassDock: syncDockVisibility failed", t);
        }
    }

    @Nullable
    private static View findTrackedTabBarFor(@Nullable Activity activity) {
        for (Map.Entry<View, DockController> entry : CONTROLLERS.entrySet()) {
            DockController controller = entry.getValue();
            if (controller != null && controller.activityRef.get() == activity) {
                return entry.getKey();
            }
        }
        View lastTabBar = lastTabBarRef != null ? lastTabBarRef.get() : null;
        if (lastTabBar != null) {
            Activity dockActivity = lastDockActivityRef != null ? lastDockActivityRef.get() : null;
            if (dockActivity == activity || unwrapActivity(lastTabBar.getContext()) == activity) {
                return lastTabBar;
            }
        }
        int tabBarId = resolveTabBarId();
        return (activity != null && tabBarId != 0) ? activity.findViewById(tabBarId) : null;
    }

    public static void refreshAllControllers() {
        GlassConfig config = readConfig();
        for (View view : new ArrayList<>(CONTROLLERS.keySet())) {
            DockController controller = CONTROLLERS.get(view);
            if (view != null && controller != null) {
                view.post(() -> {
                    if (view.isAttachedToWindow()) {
                        controller.applyConfigAndLayout(view, config);
                        ensureFullBleedContainers(unwrapActivity(view.getContext()), view);
                        view.invalidate();
                    }
                });
            }
        }
    }

    public static boolean shouldForceFloatingTabBarStyle() {
        return Pref.liquidGlassDock();
    }

    /**
     * Keeps Feed/Reels/Story video playback on {@code TextureView} instead of {@code SurfaceView}
     * whenever the Liquid Glass dock is enabled so {@code RenderNode} backdrop recording captures
     * live video frames rather than an empty/black {@code SurfaceView} hole.
     */
    public static boolean shouldEnforceTextureView() {
        return Pref.liquidGlassDock();
    }

    public static int adjustFloatingContentInset(@Nullable Activity activity, int stockInsetPx) {
        if (!Pref.liquidGlassDock() || isDockHiddenFor(activity)) {
            return stockInsetPx;
        }
        GlassConfig config = readConfig();
        float density = activity != null
                ? activity.getResources().getDisplayMetrics().density
                : 3f;
        int approxBaseCapH = Math.round(56f * density);
        int scaleDeltaPx = Math.round(approxBaseCapH * ((config.heightPercent - 100) / 100f));
        // Match the 12dp bottom lift in capsule mode + 8dp clearance so Reels seekbar/UI sit above the capsule
        int capsuleExtraPx = config.capsuleShape
                ? Math.round(12f * density) + Math.round(8f * density)
                : 0;
        return Math.max(0, stockInsetPx + scaleDeltaPx + capsuleExtraPx);
    }

    public static long adjustReelsOverlayBottomDimen(long stockDimen) {
        return adjustReelsBottomDimen(stockDimen, 8, 8);
    }

    public static long adjustReelsScrubberBottomDimen(long stockDimen) {
        return adjustReelsBottomDimen(stockDimen, 1, 0);
    }

    private static long adjustReelsBottomDimen(long stockDimen, int capsuleGapDp, int edgeToEdgeGapDp) {
        if (!Pref.liquidGlassDock() || !Pref.liquidGlassDockReelsLift()) {
            return stockDimen;
        }
        Activity dockActivity = lastDockActivityRef != null ? lastDockActivityRef.get() : null;
        Activity resumed = resumedActivityRef != null ? resumedActivityRef.get() : null;
        if (resumed != null && dockActivity != null && resumed != dockActivity) {
            return stockDimen;
        }
        Activity targetActivity = resumed != null ? resumed : dockActivity;
        if (isDockHiddenFor(targetActivity)) {
            return stockDimen;
        }
        boolean pushedReelActive = isPushedReelActiveFor(targetActivity);
        View tabBar = lastTabBarRef != null ? lastTabBarRef.get() : null;
        if (tabBar == null || (!tabBar.isAttachedToWindow() && tabBar.getParent() == null)) {
            return stockDimen;
        }
        if (!pushedReelActive && (tabBar.getVisibility() != View.VISIBLE || tabBar.getAlpha() <= 0.05f)) {
            return stockDimen;
        }
        float density = lastDensity > 0f ? lastDensity : tabBar.getResources().getDisplayMetrics().density;
        int dockTopPx = lastDockLiftFromBottomPx;
        if (dockTopPx <= 0) {
            int barH = tabBar.getHeight();
            if (barH <= 0) {
                ViewGroup.LayoutParams lp = tabBar.getLayoutParams();
                barH = lp != null ? lp.height : 0;
            }
            if (barH <= 0) {
                return stockDimen;
            }
            dockTopPx = barH;
        }
        int gapDp = readConfig().capsuleShape ? capsuleGapDp : edgeToEdgeGapDp;
        int gapPx = Math.round(gapDp * density);
        int existingPadB = resolveRootClipsPaddingBottom(dockActivity);
        int extraPx = Math.max(0, dockTopPx + gapPx - existingPadB);
        if (extraPx == 0) {
            return stockDimen;
        }
        return addPxToLithoDimen(stockDimen, extraPx, density);
    }

    private static long addPxToLithoDimen(long stockDimen, int extraPx, float density) {
        if ((stockDimen & LITHO_DIMEN_MASK) != LITHO_DIMEN_MASK) {
            double baseDp = Double.longBitsToDouble(stockDimen);
            double addedDp = extraPx / (double) Math.max(1f, density);
            return Double.doubleToRawLongBits(baseDp + addedDp);
        }
        if ((stockDimen & LITHO_DIMEN_PX_TAG) == LITHO_DIMEN_PX_TAG) {
            int basePx = (int) (stockDimen & 0xFFFFFFFFL);
            int newPx = Math.max(0, basePx + extraPx);
            return LITHO_DIMEN_PX_TAG | (newPx & 0xFFFFFFFFL);
        }
        return LITHO_DIMEN_PX_TAG | (extraPx & 0xFFFFFFFFL);
    }

    public static boolean shouldSuppressFloatingGradient() {
        return Pref.liquidGlassDock();
    }

    public static boolean onTabBarColorUpdated(@Nullable View view, int color) {
        if (view == null || !Pref.liquidGlassDock()) return false;
        try {
            if (!isLiquidGlassBackground(view)) return false;
            DockController controller = CONTROLLERS.get(view);
            if (controller != null) {
                controller.setBarColor(color);
            }
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "LiquidGlassDock: onTabBarColorUpdated failed", t);
            return false;
        }
    }

    public static void onFloatingGradientUpdated(@Nullable Activity activity, @Nullable View tabBar) {
        if (tabBar == null || !Pref.liquidGlassDock()) return;
        try {
            hideShadowAndGradient(tabBar);
        } catch (Throwable t) {
            Logger.printException(() -> "LiquidGlassDock: onFloatingGradientUpdated failed", t);
        }
    }

    @Nullable
    public static Drawable filterTabItemBackground(@Nullable View tabItemView, @Nullable Drawable original) {
        if (tabItemView == null || !Pref.liquidGlassDock()) return original;
        try {
            ViewParent parent = tabItemView.getParent();
            if (parent instanceof View) {
                View parentView = (View) parent;
                DockController controller = CONTROLLERS.get(parentView);
                if (controller != null) {
                    return controller.getOrCreateItemTracker(tabItemView);
                }
                int tabBarId = resolveTabBarId();
                if ((tabBarId != 0 && parentView.getId() == tabBarId) || isLiquidGlassBackground(parentView)) {
                    DockController created = getOrCreateController(parentView);
                    return created.getOrCreateItemTracker(tabItemView);
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "LiquidGlassDock: filterTabItemBackground failed", t);
        }
        return original;
    }

    static GlassConfig readConfig() {
        return new GlassConfig(
                Pref.liquidGlassDockCapsule(),
                Pref.liquidGlassDockHeightPercent(),
                Pref.liquidGlassDockMaxWidthPercent(),
                Pref.liquidGlassDockButtonSpacingDp(),
                Pref.liquidGlassDockFrostPercent(),
                Pref.liquidGlassDockRimPercent(),
                Pref.liquidGlassDockPremiumGlass()
        );
    }

    static float computeRelativeLuminance(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        return 0.299f * r + 0.587f * g + 0.114f * b;
    }

    static boolean isDarkColor(int color) {
        return computeRelativeLuminance(color) < 0.45f;
    }

    static float[] computeJellyDeltas(float animatedIndex, float targetIndex, float velocity) {
        float speed = Math.abs(velocity);
        boolean approaching = (targetIndex - animatedIndex) * velocity > 0f;
        float jelly = clamp(speed / 7.5f, 0f, 1f);
        float widthDelta = approaching ? jelly * 0.19f : -jelly * 0.13f;
        float heightDelta = approaching ? -jelly * 0.10f : jelly * 0.11f;
        return new float[]{widthDelta, heightDelta};
    }

    static float mapXToIndex(float localX, List<View> children) {
        int count = children.size();
        if (count <= 1) return 0f;
        float[] centers = new float[count];
        for (int i = 0; i < count; i++) {
            View child = children.get(i);
            centers[i] = child.getLeft() + child.getWidth() * 0.5f;
        }
        return mapXToIndex(localX, centers);
    }

    static float mapXToIndex(float localX, float[] centers) {
        int count = centers.length;
        if (count <= 1) return 0f;
        boolean rtl = centers[count - 1] < centers[0];
        if (!rtl) {
            if (localX <= centers[0]) return 0f;
            if (localX >= centers[count - 1]) return (float) (count - 1);
            for (int i = 0; i < count - 1; i++) {
                float c0 = centers[i];
                float c1 = centers[i + 1];
                if (c1 > c0 && localX <= c1) {
                    return i + (localX - c0) / (c1 - c0);
                }
            }
            return (float) (count - 1);
        } else {
            if (localX >= centers[0]) return 0f;
            if (localX <= centers[count - 1]) return (float) (count - 1);
            for (int i = 0; i < count - 1; i++) {
                float c0 = centers[i];
                float c1 = centers[i + 1];
                if (c1 < c0 && localX >= c1) {
                    return i + (c0 - localX) / (c0 - c1);
                }
            }
            return (float) (count - 1);
        }
    }

    static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Nullable
    private static Activity unwrapActivity(@Nullable Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static boolean isLiquidGlassBackground(View view) {
        Drawable bg = view.getBackground();
        if (bg instanceof LiquidGlassCapsuleDrawable) return true;
        if (bg instanceof InsetDrawable) {
            return ((InsetDrawable) bg).getDrawable() instanceof LiquidGlassCapsuleDrawable;
        }
        return false;
    }

    private static Rect extractInsets(@Nullable Drawable background) {
        Rect out = new Rect();
        if (background instanceof InsetDrawable) {
            background.getPadding(out);
        }
        return out;
    }

    private static void hideShadowAndGradient(View tabBar) {
        ViewParent parent = tabBar.getParent();
        if (!(parent instanceof ViewGroup)) return;
        ViewGroup parentGroup = (ViewGroup) parent;
        int gradientId = resolveGradientId();
        if (gradientId != 0) {
            View gradientView = parentGroup.findViewById(gradientId);
            if (gradientView != null && gradientView.getVisibility() != View.GONE) {
                gradientView.setVisibility(View.GONE);
            }
        }
        int shadowId = resolveShadowId();
        if (shadowId != 0) {
            View shadowView = parentGroup.findViewById(shadowId);
            if (shadowView != null && shadowView.getVisibility() != View.GONE) {
                shadowView.setVisibility(View.GONE);
            }
        }
    }

    private static void stripExistingTabItemPills(View tabBar, DockController controller) {
        if (!(tabBar instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) tabBar;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            Drawable bg = child.getBackground();
            if (!(bg instanceof TabItemTrackerDrawable)) {
                if (bg == null || bg instanceof StateListDrawable || bg instanceof LayerDrawable) {
                    child.setBackground(controller.getOrCreateItemTracker(child));
                }
            }
        }
        controller.syncSelectionImmediate(group);
    }

    private static DockController getOrCreateController(View tabBar) {
        DockController existing = CONTROLLERS.get(tabBar);
        if (existing != null) return existing;
        DockController created = new DockController(tabBar.getContext());
        CONTROLLERS.put(tabBar, created);
        return created;
    }

    private static int resolveGradientId() {
        if (cachedGradientId == -1) {
            cachedGradientId = ResourceUtils.getIdentifier(ResourceType.ID, GRADIENT_VIEW_ID_NAME);
        }
        return cachedGradientId;
    }

    private static int resolveShadowId() {
        if (cachedShadowId == -1) {
            cachedShadowId = ResourceUtils.getIdentifier(ResourceType.ID, SHADOW_VIEW_ID_NAME);
        }
        return cachedShadowId;
    }

    private static int resolveTabBarId() {
        if (cachedTabBarId == -1) {
            cachedTabBarId = ResourceUtils.getIdentifier(ResourceType.ID, TAB_BAR_ID_NAME);
        }
        return cachedTabBarId;
    }

    private static int resolveContainerMainId() {
        if (cachedContainerMainId == -1) {
            cachedContainerMainId = ResourceUtils.getIdentifier(ResourceType.ID, CONTAINER_MAIN_ID_NAME);
        }
        return cachedContainerMainId;
    }

    private static int resolveSwipePagerId() {
        if (cachedSwipePagerId == -1) {
            cachedSwipePagerId = ResourceUtils.getIdentifier(ResourceType.ID, SWIPE_PAGER_ID_NAME);
        }
        return cachedSwipePagerId;
    }

    private static int resolveRootClipsLayoutId() {
        if (cachedRootClipsLayoutId == -1) {
            cachedRootClipsLayoutId = ResourceUtils.getIdentifier(ResourceType.ID, ROOT_CLIPS_LAYOUT_ID_NAME);
        }
        return cachedRootClipsLayoutId;
    }

    private static int resolveClipsTabId() {
        if (cachedClipsTabId == -1) {
            cachedClipsTabId = ResourceUtils.getIdentifier(ResourceType.ID, CLIPS_TAB_ID_NAME);
        }
        return cachedClipsTabId;
    }

    private static boolean isKnownTabHost(@Nullable Fragment fragment) {
        return fragment != null && KNOWN_TAB_HOST_CLASSES.contains(fragment.getClass());
    }

    @Nullable
    private static Fragment findEnclosingTabHost(@NonNull Fragment fragment) {
        Fragment cursor = fragment.getParentFragment();
        while (cursor != null) {
            if (isKnownTabHost(cursor)) {
                return cursor;
            }
            cursor = cursor.getParentFragment();
        }
        return null;
    }

    private static boolean isDescendantOfViewId(@NonNull View view, int ancestorId) {
        if (ancestorId == 0) return false;
        ViewParent cursor = view.getParent();
        while (cursor instanceof View) {
            if (((View) cursor).getId() == ancestorId) {
                return true;
            }
            cursor = cursor.getParent();
        }
        return false;
    }

    private static boolean hasAnySelectedTab(@NonNull ViewGroup tabBar) {
        int count = tabBar.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = tabBar.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && child.isSelected()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNonReelsTabSelected(@Nullable Activity activity) {
        if (activity == null) return false;
        int clipsTabId = resolveClipsTabId();
        if (clipsTabId == 0) return false;
        View tabBar = findTrackedTabBarFor(activity);
        if (!(tabBar instanceof ViewGroup)) return false;
        View clipsTab = tabBar.findViewById(clipsTabId);
        return clipsTab != null && !clipsTab.isSelected() && hasAnySelectedTab((ViewGroup) tabBar);
    }

    private static int resolveFragmentContainerTagId(@Nullable View view) {
        int cached = cachedFragmentContainerTagId;
        if (cached != -1) return cached;
        int id = 0;
        if (view != null && view.getContext() != null) {
            id = view.getResources().getIdentifier(
                    "fragment_container_view_tag",
                    "id",
                    view.getContext().getPackageName()
            );
        }
        if (id == 0) {
            id = ResourceUtils.getIdentifier(ResourceType.ID, "fragment_container_view_tag");
        }
        cachedFragmentContainerTagId = id;
        return id;
    }

    static void setFragmentContainerTagIdForTest(int id) {
        cachedFragmentContainerTagId = id;
    }

    @Nullable
    private static Fragment findFragmentForView(@Nullable View view) {
        int tagId = resolveFragmentContainerTagId(view);
        if (tagId == 0) return null;
        View cur = view;
        while (cur != null) {
            Object tag = cur.getTag(tagId);
            if (tag instanceof Fragment) {
                return (Fragment) tag;
            }
            ViewParent parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    @Nullable
    private static Object getParentFragmentManagerRef(@NonNull Fragment f) {
        try {
            if (!resolvedGetParentFm) {
                getParentFmMethod = Fragment.class.getMethod("getParentFragmentManager");
                resolvedGetParentFm = true;
            }
            Method m = getParentFmMethod;
            return m != null ? m.invoke(f) : null;
        } catch (Throwable ignored) {
            resolvedGetParentFm = true;
            return null;
        }
    }

    @Nullable
    private static Object getChildFragmentManagerRef(@NonNull Fragment f) {
        try {
            if (!resolvedGetChildFm) {
                getChildFmMethod = Fragment.class.getMethod("getChildFragmentManager");
                resolvedGetChildFm = true;
            }
            Method m = getChildFmMethod;
            return m != null ? m.invoke(f) : null;
        } catch (Throwable ignored) {
            resolvedGetChildFm = true;
            return null;
        }
    }

    private static int getBackStackEntryCountRef(@Nullable Object fm) {
        if (fm == null) return -1;
        try {
            Method m = fm.getClass().getMethod("getBackStackEntryCount");
            Object result = m.invoke(fm);
            return result instanceof Integer ? (Integer) result : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    @Nullable
    private static List<?> getFragmentsRef(@Nullable Object fm) {
        if (fm == null) return null;
        try {
            Method m = fm.getClass().getMethod("getFragments");
            Object result = m.invoke(fm);
            return result instanceof List ? (List<?>) result : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isFragmentManagerDestroyedRef(@Nullable Object fm) {
        if (fm == null) return true;
        try {
            Method m = fm.getClass().getMethod("isDestroyed");
            Object result = m.invoke(fm);
            return Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isFragmentInBackStack(@NonNull Fragment f) {
        try {
            if (!resolvedIsInBackStack) {
                Method m = Fragment.class.getDeclaredMethod("isInBackStack");
                m.setAccessible(true);
                isInBackStackMethod = m;
                resolvedIsInBackStack = true;
            }
            Method m = isInBackStackMethod;
            return m != null && Boolean.TRUE.equals(m.invoke(f));
        } catch (Throwable ignored) {
            resolvedIsInBackStack = true;
            return false;
        }
    }

    private static boolean isDialogLikeFragment(@NonNull Fragment f, @Nullable Activity activity) {
        View view = f.getView();
        if (view != null && activity != null && activity.getWindow() != null) {
            View root = view.getRootView();
            View decor = activity.getWindow().getDecorView();
            if (root != null && decor != null && root != decor) {
                return true;
            }
        }
        return f.getClass().getName().contains("DialogFragment");
    }

    private static boolean isClipsViewerFragment(@NonNull Fragment f, @Nullable View view, @Nullable Activity activity) {
        if (isKnownTabHost(f) || isDialogLikeFragment(f, activity)) {
            return false;
        }
        int rootClipsId = resolveRootClipsLayoutId();
        if (view != null && rootClipsId != 0) {
            View rootClips = view.getId() == rootClipsId ? view : view.findViewById(rootClipsId);
            if (rootClips != null) {
                Fragment owner = findFragmentForView(rootClips);
                if (owner != null) {
                    if (owner == f) {
                        KNOWN_CLIPS_FRAGMENT_CLASSES.add(f.getClass());
                        return true;
                    }
                    return false;
                }
                List<?> children = getFragmentsRef(getChildFragmentManagerRef(f));
                if (view.getId() == rootClipsId || (children != null && children.isEmpty())) {
                    KNOWN_CLIPS_FRAGMENT_CLASSES.add(f.getClass());
                    return true;
                }
                return false;
            }
        }
        return KNOWN_CLIPS_FRAGMENT_CLASSES.contains(f.getClass());
    }

    private static boolean isPushedClipsContext(
            @Nullable Object fm,
            @NonNull Fragment f,
            @Nullable Activity activity,
            @Nullable View view
    ) {
        boolean inBackStack = isFragmentInBackStack(f);
        int backStackCount = getBackStackEntryCountRef(fm);
        if (view != null && isDescendantOfViewId(view, resolveSwipePagerId())
                && !inBackStack && backStackCount <= 0) {
            return false;
        }
        if (inBackStack || backStackCount > 0) {
            return true;
        }
        if (f.getParentFragment() == null) {
            List<?> siblings = getFragmentsRef(fm);
            if (!KNOWN_TAB_HOST_CLASSES.isEmpty() || (siblings != null && siblings.size() > 1)) {
                return true;
            }
        }
        return isNonReelsTabSelected(activity);
    }

    private static void pruneStaleTabRootReelsLocked(@Nullable Activity activity) {
        if (activity == null || ACTIVE_PUSHED_REELS.isEmpty()) return;
        Iterator<Map.Entry<Object, PushedReelEntry>> it = ACTIVE_PUSHED_REELS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Object, PushedReelEntry> entry = it.next();
            Object fragObj = entry.getKey();
            PushedReelEntry reel = entry.getValue();
            if (reel == null || reel.activityRef.get() != activity) continue;
            if (fragObj instanceof Fragment) {
                Fragment f = (Fragment) fragObj;
                if (!f.isAdded() || f.isRemoving()) {
                    it.remove();
                    continue;
                }
                int backStackCount = getBackStackEntryCountRef(getParentFragmentManagerRef(f));
                if (!isFragmentInBackStack(f)
                        && backStackCount <= 0
                        && f.getParentFragment() != null
                        && !isNonReelsTabSelected(activity)) {
                    it.remove();
                }
            }
        }
    }

    /**
     * Patch hook invoked from {@code androidx.fragment.app.Fragment.performCreate}.
     * Uses only unobfuscated AndroidX Fragment types so R8-obfuscated FragmentManager /
     * FragmentLifecycleCallbacks / DialogFragment classes are never referenced.
     */
    public static void onFragmentCreated(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment) || !Pref.liquidGlassDock()) return;
        try {
            Fragment f = (Fragment) fragmentObj;
            if (KNOWN_CLIPS_FRAGMENT_CLASSES.contains(f.getClass())) {
                Activity activity = f.getActivity();
                Object fm = getParentFragmentManagerRef(f);
                if (activity != null && isPushedClipsContext(fm, f, activity, null)) {
                    onPushedReelStateChanged(f, findEnclosingTabHost(f), activity, true);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onFragmentViewCreated(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment) || !Pref.liquidGlassDock()) return;
        try {
            Fragment f = (Fragment) fragmentObj;
            handleFragmentForeground(getParentFragmentManagerRef(f), f, f.getView(), false);
        } catch (Throwable ignored) {
        }
    }

    public static void onFragmentStarted(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment) || !Pref.liquidGlassDock()) return;
        try {
            Fragment f = (Fragment) fragmentObj;
            handleFragmentForeground(getParentFragmentManagerRef(f), f, f.getView(), false);
        } catch (Throwable ignored) {
        }
    }

    public static void onFragmentResumed(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment) || !Pref.liquidGlassDock()) return;
        try {
            Fragment f = (Fragment) fragmentObj;
            handleFragmentForeground(getParentFragmentManagerRef(f), f, f.getView(), true);
        } catch (Throwable ignored) {
        }
    }

    public static void onFragmentStopped(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment)) return;
        Activity activity;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            PushedReelEntry entry = ACTIVE_PUSHED_REELS.get(fragmentObj);
            if (entry == null) return;
            entry.active = false;
            activity = entry.activityRef.get();
        }
        if (activity != null) {
            syncDockVisibility(activity);
        }
    }

    public static void onFragmentViewDestroyed(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment)) return;
        onPushedReelDestroyed(fragmentObj);
    }

    public static void onFragmentDestroyed(@Nullable Object fragmentObj) {
        if (!(fragmentObj instanceof Fragment)) return;
        onPushedReelDestroyed(fragmentObj);
        onSettingsScreenDestroyed(fragmentObj);
    }

    private static void handleFragmentForeground(
            @Nullable Object fm,
            @NonNull Fragment f,
            @Nullable View view,
            boolean isResumedEvent
    ) {
        if (!Pref.liquidGlassDock()) return;
        Activity activity = f.getActivity();
        if (activity == null) return;
        if (isClipsViewerFragment(f, view, activity)) {
            if (isPushedClipsContext(fm, f, activity, view)) {
                onPushedReelStateChanged(f, findEnclosingTabHost(f), activity, true);
            } else {
                onPushedReelDestroyed(f);
            }
            return;
        }
        if (!isResumedEvent || isDialogLikeFragment(f, activity) || isKnownTabHost(f)) {
            return;
        }
        boolean changed = false;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (ACTIVE_SETTINGS_SCREENS.containsKey(f)) {
                return;
            }
            for (Map.Entry<Object, PushedReelEntry> mapEntry : ACTIVE_PUSHED_REELS.entrySet()) {
                Object trackedObj = mapEntry.getKey();
                PushedReelEntry reel = mapEntry.getValue();
                if (reel == null || !reel.active || reel.activityRef.get() != activity) {
                    continue;
                }
                if (trackedObj instanceof Fragment) {
                    Fragment tracked = (Fragment) trackedObj;
                    if (tracked != f && tracked.isAdded()
                            && (fm == null || getParentFragmentManagerRef(tracked) == fm)
                            && !tracked.isResumed()) {
                        reel.active = false;
                        changed = true;
                    }
                }
            }
        }
        if (changed) {
            syncDockVisibility(activity);
        }
    }

    public static void onFragmentManagerBackStackChanged(@Nullable Object fm) {
        if (fm == null || isFragmentManagerDestroyedRef(fm) || !Pref.liquidGlassDock()) return;
        List<?> fragments = getFragmentsRef(fm);
        if (fragments == null) return;
        Fragment topVisible = null;
        for (int i = fragments.size() - 1; i >= 0; i--) {
            Object obj = fragments.get(i);
            if (!(obj instanceof Fragment)) continue;
            Fragment frag = (Fragment) obj;
            Activity act = frag.getActivity();
            if (frag.isAdded() && !frag.isRemoving() && !frag.isHidden()
                    && !isDialogLikeFragment(frag, act) && frag.getView() != null) {
                topVisible = frag;
                break;
            }
        }
        if (topVisible != null) {
            Activity activity = topVisible.getActivity();
            if (isClipsViewerFragment(topVisible, topVisible.getView(), activity)
                    && activity != null
                    && isPushedClipsContext(fm, topVisible, activity, topVisible.getView())) {
                onPushedReelStateChanged(topVisible, findEnclosingTabHost(topVisible), activity, true);
            }
        }
    }

    @Nullable
    private static Fragment findActivePushedReelFragmentFor(@Nullable Activity activity) {
        if (activity == null) return null;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (ACTIVE_PUSHED_REELS.isEmpty()) return null;
            WeakReference<Object> activeTabHostRef = ACTIVE_TAB_HOSTS.get(activity);
            Object activeTabHost = activeTabHostRef != null ? activeTabHostRef.get() : null;
            Fragment candidate = null;
            for (Map.Entry<Object, PushedReelEntry> mapEntry : ACTIVE_PUSHED_REELS.entrySet()) {
                PushedReelEntry entry = mapEntry.getValue();
                if (entry == null || !entry.active || entry.activityRef.get() != activity) continue;
                Object entryTabHost = entry.tabHostRef.get();
                if (entryTabHost == null || activeTabHost == null || entryTabHost == activeTabHost) {
                    if (mapEntry.getKey() instanceof Fragment) {
                        Fragment f = (Fragment) mapEntry.getKey();
                        if (candidate == null || f.isResumed()) {
                            candidate = f;
                        }
                    }
                }
            }
            return candidate;
        }
    }

    private static int resolveRootClipsPaddingBottom(@Nullable Activity activity) {
        if (activity == null) return 0;
        int rootClipsId = resolveRootClipsLayoutId();
        if (rootClipsId == 0) return 0;
        View rootClips;
        if (isPushedReelActiveFor(activity)) {
            Fragment pushed = findActivePushedReelFragmentFor(activity);
            View pushedView = pushed != null ? pushed.getView() : null;
            if (pushedView == null) {
                return 0;
            }
            rootClips = pushedView.getId() == rootClipsId ? pushedView : pushedView.findViewById(rootClipsId);
        } else {
            rootClips = activity.findViewById(rootClipsId);
        }
        if (rootClips == null || !rootClips.isShown() || rootClips.getWidth() <= 0) {
            return 0;
        }
        Rect rect = new Rect();
        if (!rootClips.getGlobalVisibleRect(rect) || rect.height() <= 0) {
            return 0;
        }
        return Math.max(0, rootClips.getPaddingBottom());
    }

    private static void ensureActivityTracker(@Nullable Context context) {
        if (context == null || ACTIVITY_TRACKER_REGISTERED.get()) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) return;
        if (!ACTIVITY_TRACKER_REGISTERED.compareAndSet(false, true)) return;
        ((Application) appContext).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                resumedActivityRef = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                synchronized (ACTIVE_SETTINGS_SCREENS) {
                    ACTIVE_TAB_HOSTS.remove(activity);
                    SETTINGS_HIDDEN_BY_DOCK.remove(activity);
                    DOCK_HIDDEN_BY_POLICY.remove(activity);
                    DOCK_SHOWN_FOR_PUSHED_REEL.remove(activity);
                    LAST_NATIVE_TAB_BAR_VISIBILITY.remove(activity);
                    PRE_HIDE_TAB_BAR_VISIBILITY.remove(activity);
                    PRE_PUSHED_REEL_TAB_BAR_VISIBILITY.remove(activity);
                    Iterator<Map.Entry<Object, PushedReelEntry>> it = ACTIVE_PUSHED_REELS.entrySet().iterator();
                    while (it.hasNext()) {
                        PushedReelEntry entry = it.next().getValue();
                        if (entry == null || entry.activityRef.get() == activity) {
                            it.remove();
                        }
                    }
                }
            }
        });
    }

    private static void updateReelsDockMetrics(
            @Nullable View tabBar,
            @Nullable Activity activity,
            int dockLiftFromBottomPx,
            float density
    ) {
        if (tabBar != null) {
            lastTabBarRef = new WeakReference<>(tabBar);
        }
        if (activity != null) {
            lastDockActivityRef = new WeakReference<>(activity);
        }
        if (dockLiftFromBottomPx > 0) {
            lastDockLiftFromBottomPx = dockLiftFromBottomPx;
        }
        if (density > 0f) {
            lastDensity = density;
        }
    }

    private static void ensureFullBleedContainers(@Nullable Activity activity, View tabBar) {
        if (tabBar.isClickable()) {
            tabBar.setClickable(false);
        }
        if (activity == null) return;
        if (activity.getResources().getConfiguration().screenWidthDp >= 600) {
            return;
        }
        clearBottomMargin(activity.findViewById(resolveContainerMainId()));
        clearBottomMargin(activity.findViewById(resolveSwipePagerId()));
        int shadowId = resolveShadowId();
        if (shadowId != 0) {
            View shadow = activity.findViewById(shadowId);
            if (shadow != null && shadow.getVisibility() != View.GONE) {
                shadow.setVisibility(View.GONE);
            }
        }
    }

    private static void clearBottomMargin(@Nullable View view) {
        if (view == null) return;
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.bottomMargin != 0) {
                mlp.bottomMargin = 0;
                view.setLayoutParams(mlp);
            }
        }
    }

    private static boolean isNightMode(Context context) {
        int mask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    @SuppressWarnings("deprecation")
    private static int resolveBottomSystemInset(View tabBar, int fallbackPadB) {
        WindowInsets insets = tabBar.getRootWindowInsets();
        if (insets != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int navBottom = Api30InsetsBridge.getNavBarBottom(insets);
                if (navBottom > 0) return navBottom;
            }
            int sysBottom = insets.getSystemWindowInsetBottom();
            if (sysBottom > 0) return sysBottom;
        }
        return Math.max(0, fallbackPadB);
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsBridge {
        static int getNavBarBottom(WindowInsets insets) {
            return insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom;
        }
    }

    /**
     * Zero-draw stateful tracker assigned to each tab child so press-down and selection
     * transitions immediately wake up the spring animator without conflicting with click/long-press.
     */
    private static final class TabItemTrackerDrawable extends Drawable {
        private final WeakReference<DockController> controllerRef;
        private final WeakReference<View> itemViewRef;
        private boolean wasPressed;
        private boolean wasSelected;

        TabItemTrackerDrawable(DockController controller, View itemView) {
            this.controllerRef = new WeakReference<>(controller);
            this.itemViewRef = new WeakReference<>(itemView);
            this.wasPressed = itemView.isPressed();
            this.wasSelected = itemView.isSelected();
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(@NonNull int[] state) {
            boolean pressed = false;
            boolean selected = false;
            for (int attr : state) {
                if (attr == android.R.attr.state_pressed) pressed = true;
                else if (attr == android.R.attr.state_selected) selected = true;
            }
            DockController controller = controllerRef.get();
            View itemView = itemViewRef.get();
            if (controller != null && itemView != null) {
                if (pressed && !wasPressed) {
                    controller.onTabPressed();
                }
                if (selected && !wasSelected) {
                    controller.onTabSelected(itemView);
                }
            }
            wasPressed = pressed;
            wasSelected = selected;
            return false;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSPARENT;
        }
    }

    private static final class DockController implements
            ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener,
            Choreographer.FrameCallback,
            View.OnTouchListener {

        private final float density;
        private final int touchSlopPx;
        private final LiquidGlassCapsuleDrawable drawable;
        private final DropletOverlayDrawable overlayDrawable;
        private final int[] tabBarScreenLoc = new int[2];

        private WeakReference<Activity> activityRef = new WeakReference<>(null);
        private WeakReference<View> tabBarRef = new WeakReference<>(null);
        private WeakReference<ViewGroup> overlayHostRef = new WeakReference<>(null);
        private ViewTreeObserver observedTree;
        private boolean attached;
        private boolean animScheduled;
        private boolean isRecording;

        private boolean hasBaseline;
        private boolean hasFloatingInsets;
        private final Rect floatingInsets = new Rect();
        private int baseBottomSystemInset;
        private int basePadL;
        private int basePadT;
        private int basePadR;
        private int basePadB;
        private int baseCapH;
        private int lastAppliedConfigSig = Integer.MIN_VALUE;
        private int lastAppliedParentWidth = -1;
        private int lastSpacingChildCount = -1;
        private int lastAppliedBarHeight = -1;
        private int lastAppliedPadBottom = -1;

        private final List<View> visibleChildren = new ArrayList<>(6);
        private int selectedIndex = 0;
        private float animatedIndex = 0f;
        private float indexVelocity = 0f;
        private float smoothVelocity = 0f;

        private float popProgress = 0f;
        private float popVelocity = 0f;
        private float expandProgress = 0f;
        private float expandVelocity = 0f;

        private float dragIndex = 0f;
        private boolean isDragging = false;
        private boolean touchActive = false;
        private boolean touchVerticalCancelled = false;
        private boolean dispatchingCancel = false;
        private float touchDownRawX = 0f;
        private float touchDownRawY = 0f;
        private int lastHapticTabIndex = -1;

        private long pressLatchUntilMs = 0L;
        private long lastFrameNanos = 0L;
        private boolean initialized = false;

        DockController(Context context) {
            this.density = context.getResources().getDisplayMetrics().density;
            int scaledSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            this.touchSlopPx = Math.max(
                    Math.round(6f * density),
                    Math.min(scaledSlop, Math.round(10f * density))
            );
            this.drawable = new LiquidGlassCapsuleDrawable(context, isNightMode(context));
            this.overlayDrawable = new DropletOverlayDrawable(this);
        }

        Drawable getOrCreateItemTracker(View itemView) {
            Drawable existing = itemView.getBackground();
            if (existing instanceof TabItemTrackerDrawable) {
                return existing;
            }
            return new TabItemTrackerDrawable(this, itemView);
        }

        void captureBaselineIfNeeded(View tabBar) {
            Drawable bg = tabBar.getBackground();
            boolean cameFromFloating = bg instanceof InsetDrawable;
            if (hasBaseline && (isLiquidGlassBackground(tabBar) || (hasFloatingInsets && !cameFromFloating))) {
                return;
            }
            Rect ext = extractInsets(bg);

            basePadL = tabBar.getPaddingLeft();
            basePadT = tabBar.getPaddingTop();
            basePadR = tabBar.getPaddingRight();
            basePadB = tabBar.getPaddingBottom();

            ViewGroup.LayoutParams lp = tabBar.getLayoutParams();
            int origHeight = lp != null && lp.height > 0 ? lp.height : tabBar.getHeight();

            if (cameFromFloating) {
                floatingInsets.set(ext);
                hasFloatingInsets = true;
                baseBottomSystemInset = ext.bottom;
                if (origHeight <= 0) {
                    origHeight = Math.round(60f * density) + ext.top + ext.bottom;
                }
                baseCapH = Math.max(Math.round(40f * density), origHeight - ext.top - ext.bottom);
            } else {
                baseBottomSystemInset = resolveBottomSystemInset(tabBar, Math.max(0, basePadB - Math.round(6f * density)));
                if (!hasFloatingInsets) {
                    int defaultMarginX = Math.round(16f * density);
                    int defaultTop = Math.round(8f * density);
                    floatingInsets.set(defaultMarginX, defaultTop, defaultMarginX, baseBottomSystemInset);
                }
                if (origHeight <= 0) {
                    origHeight = Math.round(60f * density) + baseBottomSystemInset;
                }
                baseCapH = Math.max(Math.round(40f * density), origHeight - baseBottomSystemInset);
            }

            hasBaseline = true;
            lastAppliedConfigSig = Integer.MIN_VALUE;
        }

        void attach(@Nullable Activity activity, View tabBar) {
            ensureActivityTracker(tabBar.getContext());
            if (activity != null) {
                activityRef = new WeakReference<>(activity);
                lastDockActivityRef = new WeakReference<>(activity);
                if (resumedActivityRef == null || resumedActivityRef.get() == null) {
                    resumedActivityRef = new WeakReference<>(activity);
                }
            }
            lastTabBarRef = new WeakReference<>(tabBar);
            lastDensity = density;
            disableClippingForPop(tabBar);
            attachOverlayHost(tabBar);
            tabBar.setOnTouchListener(this);
            View previous = tabBarRef.get();
            if (previous != tabBar) {
                detachTreeListeners(previous);
                tabBarRef = new WeakReference<>(tabBar);
                tabBar.addOnAttachStateChangeListener(this);
                attached = tabBar.isAttachedToWindow();
                if (attached) {
                    registerPreDraw(tabBar);
                }
            } else if (tabBar.isAttachedToWindow() && observedTree == null) {
                registerPreDraw(tabBar);
            }
        }

        private void attachOverlayHost(View tabBar) {
            ViewGroup newHost = findOverlayHost(tabBar);
            ViewGroup oldHost = overlayHostRef.get();
            if (oldHost != newHost) {
                if (oldHost != null) {
                    oldHost.getOverlay().remove(overlayDrawable);
                }
                overlayHostRef = new WeakReference<>(newHost);
                if (newHost != null) {
                    syncOverlayBounds(newHost);
                    newHost.getOverlay().add(overlayDrawable);
                }
            } else if (newHost != null) {
                syncOverlayBounds(newHost);
            }
        }

        @Nullable
        private ViewGroup findOverlayHost(View tabBar) {
            int minExtra = Math.round(32f * density);
            int barH = tabBar.getHeight();
            ViewParent cursor = tabBar.getParent();
            ViewGroup firstGroup = cursor instanceof ViewGroup ? (ViewGroup) cursor : null;
            while (cursor instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) cursor;
                if (vg.getHeight() == 0 || barH == 0 || vg.getHeight() >= barH + minExtra) {
                    return vg;
                }
                if (vg.getId() == android.R.id.content) {
                    return vg;
                }
                cursor = vg.getParent();
            }
            return firstGroup;
        }

        private void syncOverlayBounds(ViewGroup host) {
            int w = host.getWidth();
            int h = host.getHeight();
            if (w > 0 && h > 0) {
                overlayDrawable.setBounds(0, 0, w, h);
            }
        }

        private static void disableClippingForPop(View tabBar) {
            tabBar.setElevation(0f);
            tabBar.setClipToOutline(false);
            tabBar.setOutlineProvider(null);
            if (tabBar instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) tabBar;
                group.setClipChildren(false);
                group.setClipToPadding(false);
            }
            ViewParent cursor = tabBar.getParent();
            for (int depth = 0; depth < 3 && cursor instanceof ViewGroup; depth++) {
                ViewGroup vg = (ViewGroup) cursor;
                vg.setClipChildren(false);
                vg.setClipToPadding(false);
                vg.setClipToOutline(false);
                cursor = vg.getParent();
            }
        }

        void applyConfigAndLayout(View tabBar, GlassConfig config) {
            if (!hasBaseline) {
                captureBaselineIfNeeded(tabBar);
            }
            disableClippingForPop(tabBar);
            attachOverlayHost(tabBar);
            hideShadowAndGradient(tabBar);
            drawable.setConfig(config);

            int parentWidth = resolveContainerWidth(tabBar);
            int childCount = tabBar instanceof ViewGroup ? ((ViewGroup) tabBar).getChildCount() : 0;
            int sig = config.signature();
            ViewGroup.LayoutParams currentLp = tabBar.getLayoutParams();
            int currentBarH = currentLp != null ? currentLp.height : -1;
            if (isLiquidGlassBackground(tabBar)
                    && sig == lastAppliedConfigSig
                    && parentWidth == lastAppliedParentWidth
                    && childCount == lastSpacingChildCount
                    && currentBarH == lastAppliedBarHeight
                    && tabBar.getPaddingBottom() == lastAppliedPadBottom) {
                return;
            }
            lastAppliedConfigSig = sig;
            lastAppliedParentWidth = parentWidth;
            lastSpacingChildCount = childCount;

            int scaledCapH = Math.max(
                    Math.round(40f * density),
                    Math.round(baseCapH * (config.heightPercent / 100f))
            );
            int deltaH = scaledCapH - baseCapH;
            int baseDockPadB = Math.max(baseBottomSystemInset, basePadB + Math.round(deltaH * 0.5f));

            int spacingDeltaDp = config.buttonSpacingDp - 5;
            int tightenPadX = spacingDeltaDp < 0
                    ? Math.round((-spacingDeltaDp) * density * 1.4f)
                    : 0;
            int halfGapPx = spacingDeltaDp > 0
                    ? Math.round(spacingDeltaDp * 0.5f * density)
                    : 0;

            int targetCapW;
            int newBarH;
            int newPadL;
            int newPadR;
            int newPadB;

            if (config.capsuleShape) {
                int floatLiftPx = Math.round(12f * density);
                int capsuleBottomInset = floatingInsets.bottom + floatLiftPx;
                int baseCapW = Math.max(1, parentWidth - floatingInsets.left - floatingInsets.right);
                targetCapW = Math.round(baseCapW * (config.maxWidthPercent / 100f));
                int extraMarginX = Math.max(0, (baseCapW - targetCapW) / 2);
                newBarH = scaledCapH + floatingInsets.top + capsuleBottomInset;

                InsetDrawable wrapped = new InsetDrawable(
                        drawable,
                        floatingInsets.left + extraMarginX,
                        floatingInsets.top,
                        floatingInsets.right + extraMarginX,
                        capsuleBottomInset
                );
                tabBar.setBackground(wrapped);
                newPadL = basePadL + extraMarginX + tightenPadX;
                newPadR = basePadR + extraMarginX + tightenPadX;
                newPadB = baseDockPadB + floatLiftPx;
            } else {
                targetCapW = parentWidth;
                newBarH = scaledCapH + baseBottomSystemInset;
                tabBar.setBackground(drawable);
                newPadL = basePadL + tightenPadX;
                newPadR = basePadR + tightenPadX;
                newPadB = baseDockPadB;
            }

            // setBackground resets View padding to the Drawable's padding, so restore Instagram's
            // icon centering padding immediately afterward.
            tabBar.setPadding(newPadL, basePadT, newPadR, newPadB);
            drawable.setContentAreaMetrics(scaledCapH, baseBottomSystemInset);

            ViewGroup.LayoutParams lp = tabBar.getLayoutParams();
            if (lp != null && lp.height != newBarH) {
                lp.height = newBarH;
                tabBar.setLayoutParams(lp);
            }
            lastAppliedBarHeight = newBarH;
            lastAppliedPadBottom = newPadB;
            int dockLiftFromBottomPx = config.capsuleShape
                    ? scaledCapH + floatingInsets.bottom + Math.round(12f * density)
                    : newBarH;
            updateReelsDockMetrics(tabBar, activityRef.get(), dockLiftFromBottomPx, density);

            if (tabBar instanceof ViewGroup) {
                applyChildSpacing((ViewGroup) tabBar, halfGapPx, targetCapW);
                stripExistingTabItemPills(tabBar, this);
            }
        }

        private static int resolveContainerWidth(View tabBar) {
            ViewParent p = tabBar.getParent();
            if (p instanceof View && ((View) p).getWidth() > 0) {
                return ((View) p).getWidth();
            }
            return tabBar.getResources().getDisplayMetrics().widthPixels;
        }

        private void applyChildSpacing(ViewGroup group, int halfGapPx, int targetCapW) {
            int count = group.getChildCount();
            if (count <= 1) return;
            int maxSafeHalfGap = Math.max(0, (targetCapW / Math.max(1, count) - Math.round(32f * density)) / 2);
            int appliedHalfGap = Math.min(halfGapPx, maxSafeHalfGap);
            for (int i = 0; i < count; i++) {
                View child = group.getChildAt(i);
                if (child == null) continue;
                ViewGroup.LayoutParams clp = child.getLayoutParams();
                if (clp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) clp;
                    int leftM = (i == 0) ? 0 : appliedHalfGap;
                    int rightM = (i == count - 1) ? 0 : appliedHalfGap;
                    if (mlp.leftMargin != leftM || mlp.rightMargin != rightM) {
                        mlp.leftMargin = leftM;
                        mlp.rightMargin = rightM;
                        child.setLayoutParams(mlp);
                    }
                }
            }
        }

        void setBarColor(int color) {
            drawable.setDarkMode(isDarkColor(color));
        }

        void onTabPressed() {
            pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 180L);
            scheduleAnim();
            invalidateVisuals();
        }

        void onTabSelected(View selectedChild) {
            if (isDragging) return;
            View tabBar = tabBarRef.get();
            if (tabBar instanceof ViewGroup) {
                collectVisibleChildren((ViewGroup) tabBar);
                int idx = visibleChildren.indexOf(selectedChild);
                if (idx < 0) idx = findSelectedVisibleIndex();
                if (idx >= 0) {
                    selectedIndex = idx;
                    if (!initialized) {
                        animatedIndex = idx;
                        initialized = true;
                    } else {
                        pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 180L);
                    }
                    updateSlotGeometry();
                }
            }
            scheduleAnim();
            invalidateVisuals();
        }

        void syncSelectionImmediate(ViewGroup group) {
            if (isDragging) return;
            collectVisibleChildren(group);
            int idx = findSelectedVisibleIndex();
            if (idx >= 0) {
                selectedIndex = idx;
                if (!initialized) {
                    animatedIndex = idx;
                    initialized = true;
                }
                updateSlotGeometry();
                scheduleAnim();
            }
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (!Pref.liquidGlassDock()) return false;
            return handleTouch(v, event, true);
        }

        boolean handleTouch(View targetView, MotionEvent event, boolean fromBar) {
            if (dispatchingCancel) return false;
            View tabBar = tabBarRef.get();
            if (!(tabBar instanceof ViewGroup)) return false;
            collectVisibleChildren((ViewGroup) tabBar);
            if (visibleChildren.isEmpty()) {
                resetTouchState(tabBar);
                return false;
            }

            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    if (!isTouchInsideDockSurface(tabBar, targetView, event, fromBar)) {
                        resetTouchState(tabBar);
                        return false;
                    }
                    isDragging = false;
                    touchVerticalCancelled = false;
                    touchActive = true;
                    touchDownRawX = event.getRawX();
                    touchDownRawY = event.getRawY();
                    dragIndex = mapXToIndex(
                            resolveLocalX(tabBar, targetView, event, fromBar),
                            visibleChildren
                    );
                    lastHapticTabIndex = clampInt(Math.round(dragIndex), 0, visibleChildren.size() - 1);
                    setParentDisallowIntercept(tabBar, true);
                    pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 180L);
                    scheduleAnim();
                    invalidateVisuals();
                    return fromBar;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (!touchActive || touchVerticalCancelled) return false;
                    float rawX = event.getRawX();
                    float rawY = event.getRawY();
                    float dx = rawX - touchDownRawX;
                    float dy = rawY - touchDownRawY;
                    if (!isDragging) {
                        if (!fromBar
                                && Math.abs(dy) > touchSlopPx * 1.4f
                                && Math.abs(dy) > Math.abs(dx) * 1.35f) {
                            touchVerticalCancelled = true;
                            touchActive = false;
                            setParentDisallowIntercept(tabBar, false);
                            scheduleAnim();
                            return false;
                        }
                        if (Math.abs(dx) >= touchSlopPx && Math.abs(dx) >= Math.abs(dy) * 0.7f) {
                            isDragging = true;
                            if (!fromBar) {
                                cancelChildTouch(targetView, event);
                            }
                            dragIndex = mapXToIndex(
                                    resolveLocalX(tabBar, targetView, event, fromBar),
                                    visibleChildren
                            );
                            lastHapticTabIndex = clampInt(
                                    Math.round(dragIndex),
                                    0,
                                    visibleChildren.size() - 1
                            );
                            pressLatchUntilMs = Math.max(
                                    pressLatchUntilMs,
                                    SystemClock.uptimeMillis() + 120L
                            );
                            scheduleAnim();
                            invalidateVisuals();
                            return true;
                        }
                        scheduleAnim();
                        return fromBar;
                    }
                    dragIndex = mapXToIndex(
                            resolveLocalX(tabBar, targetView, event, fromBar),
                            visibleChildren
                    );
                    int snapped = clampInt(Math.round(dragIndex), 0, visibleChildren.size() - 1);
                    if (snapped != lastHapticTabIndex) {
                        lastHapticTabIndex = snapped;
                        tabBar.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 120L);
                    scheduleAnim();
                    invalidateVisuals();
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    boolean wasDragging = isDragging;
                    boolean shouldCommit = wasDragging || fromBar;
                    resetTouchState(tabBar);
                    if (shouldCommit) {
                        dragIndex = mapXToIndex(
                                resolveLocalX(tabBar, targetView, event, fromBar),
                                visibleChildren
                        );
                        int targetIdx = clampInt(Math.round(dragIndex), 0, visibleChildren.size() - 1);
                        selectedIndex = targetIdx;
                        pressLatchUntilMs = Math.max(
                                pressLatchUntilMs,
                                SystemClock.uptimeMillis() + 140L
                        );
                        scheduleAnim();
                        invalidateVisuals();
                        int currentSelected = findSelectedVisibleIndex();
                        if (targetIdx != currentSelected) {
                            visibleChildren.get(targetIdx).performClick();
                        }
                        return true;
                    }
                    pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 140L);
                    scheduleAnim();
                    invalidateVisuals();
                    return false;
                }
                case MotionEvent.ACTION_CANCEL: {
                    boolean wasDragging = isDragging;
                    resetTouchState(tabBar);
                    int currentSelected = findSelectedVisibleIndex();
                    if (currentSelected >= 0) {
                        selectedIndex = currentSelected;
                    }
                    scheduleAnim();
                    invalidateVisuals();
                    return wasDragging || fromBar;
                }
                default:
                    return fromBar && touchActive;
            }
        }

        private void resetTouchState(View tabBar) {
            isDragging = false;
            touchActive = false;
            touchVerticalCancelled = false;
            lastHapticTabIndex = -1;
            setParentDisallowIntercept(tabBar, false);
        }

        private boolean isTouchInsideDockSurface(
                View tabBar,
                View targetView,
                MotionEvent event,
                boolean fromBar
        ) {
            Rect barBounds = drawable.getBounds();
            int left;
            int top;
            int right;
            int bottom;
            if (!barBounds.isEmpty()) {
                left = barBounds.left;
                top = barBounds.top;
                right = barBounds.right;
                bottom = barBounds.bottom;
            } else if (tabBar.getWidth() > 0 && tabBar.getHeight() > 0) {
                Rect bgPad = new Rect();
                Drawable bg = tabBar.getBackground();
                if (bg != null) {
                    bg.getPadding(bgPad);
                } else if (readConfig().capsuleShape) {
                    bgPad.set(floatingInsets);
                }
                left = bgPad.left;
                top = bgPad.top;
                right = Math.max(left, tabBar.getWidth() - bgPad.right);
                bottom = Math.max(top, tabBar.getHeight() - bgPad.bottom);
            } else {
                return !fromBar;
            }
            float localX = fromBar ? event.getX() : targetView.getLeft() + event.getX();
            float localY = fromBar ? event.getY() : targetView.getTop() + event.getY();
            // Keep a small top pass-through margin along the capsule top border so seeking the
            // Reels scrubber right above the capsule never triggers the dock capsule slider.
            float topGuardPx = readConfig().capsuleShape ? (4f * density) : (2f * density);
            if (localY < top + topGuardPx) {
                return false;
            }
            if (fromBar) {
                return localX >= left
                        && localX <= right
                        && localY <= bottom;
            }
            return true;
        }

        private float resolveLocalX(View tabBar, View targetView, MotionEvent event, boolean fromBar) {
            if (tabBar.isAttachedToWindow()) {
                tabBar.getLocationOnScreen(tabBarScreenLoc);
                return event.getRawX() - tabBarScreenLoc[0];
            }
            return fromBar ? event.getX() : targetView.getLeft() + event.getX();
        }

        private void cancelChildTouch(View child, MotionEvent sourceEvent) {
            dispatchingCancel = true;
            try {
                MotionEvent cancelEvent = MotionEvent.obtain(sourceEvent);
                cancelEvent.setAction(MotionEvent.ACTION_CANCEL);
                try {
                    child.onTouchEvent(cancelEvent);
                } finally {
                    cancelEvent.recycle();
                }
                child.setPressed(false);
                child.cancelPendingInputEvents();
            } finally {
                dispatchingCancel = false;
            }
        }

        private static void setParentDisallowIntercept(View tabBar, boolean disallow) {
            ViewParent parent = tabBar.getParent();
            if (parent != null) {
                parent.requestDisallowInterceptTouchEvent(disallow);
            }
        }

        private void invalidateVisuals() {
            drawable.invalidateSelf();
            View tabBar = tabBarRef.get();
            if (tabBar != null) {
                tabBar.invalidate();
            }
            overlayDrawable.invalidateSelf();
            ViewGroup host = overlayHostRef.get();
            if (host != null) {
                host.invalidate();
            }
        }

        @Override
        public void onViewAttachedToWindow(@NonNull View v) {
            attached = true;
            disableClippingForPop(v);
            attachOverlayHost(v);
            registerPreDraw(v);
            scheduleAnim();
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View v) {
            attached = false;
            detachPreDraw();
            cancelAnim();
            ViewGroup oldHost = overlayHostRef.get();
            if (oldHost != null) {
                oldHost.getOverlay().remove(overlayDrawable);
            }
        }

        @Override
        public boolean onPreDraw() {
            View tabBar = tabBarRef.get();
            if (tabBar == null || isRecording) return true;
            Activity preDrawActivity = activityRef.get();
            if (preDrawActivity == null) {
                preDrawActivity = unwrapActivity(tabBar.getContext());
            }
            if (isDockHiddenFor(preDrawActivity)) {
                if (tabBar.getVisibility() != View.GONE) {
                    tabBar.setVisibility(View.GONE);
                }
                hideShadowAndGradient(tabBar);
                return true;
            }
            if (tabBar.getVisibility() != View.VISIBLE || tabBar.getAlpha() <= 0.01f) {
                return true;
            }
            applyConfigAndLayout(tabBar, readConfig());

            if (tabBar instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) tabBar;
                collectVisibleChildren(group);
                int newSelected = findSelectedVisibleIndex();
                if (!isDragging && newSelected >= 0 && newSelected != selectedIndex) {
                    selectedIndex = newSelected;
                    if (!initialized) {
                        animatedIndex = newSelected;
                        initialized = true;
                    } else {
                        pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 180L);
                    }
                    scheduleAnim();
                } else if (isDragging || touchActive || anyChildPressed()) {
                    pressLatchUntilMs = Math.max(pressLatchUntilMs, SystemClock.uptimeMillis() + 180L);
                    scheduleAnim();
                }
                updateSlotGeometry();
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                isRecording = true;
                try {
                    drawable.prepareFrameNodes(activityRef.get(), tabBar, popProgress);
                } finally {
                    isRecording = false;
                }
            }
            return true;
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            animScheduled = false;
            View tabBar = tabBarRef.get();
            if (tabBar == null || !tabBar.isAttachedToWindow()) {
                lastFrameNanos = 0L;
                return;
            }
            float dt = lastFrameNanos == 0L
                    ? (1f / 60f)
                    : clamp((frameTimeNanos - lastFrameNanos) / 1_000_000_000f, 0.001f, 0.05f);
            lastFrameNanos = frameTimeNanos;

            if (!isDragging && tabBar instanceof ViewGroup) {
                collectVisibleChildren((ViewGroup) tabBar);
                int idx = findSelectedVisibleIndex();
                if (idx >= 0) selectedIndex = idx;
            }

            // Compose spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow = 400f)
            float targetIdx = isDragging ? dragIndex : selectedIndex;
            float idxStiffness = 400f;
            float idxDamping = 31.2f; // 2 * 0.78 * sqrt(400)
            float prevIndex = animatedIndex;
            float idxAccel = idxStiffness * (targetIdx - animatedIndex) - idxDamping * indexVelocity;
            indexVelocity += idxAccel * dt;
            animatedIndex += indexVelocity * dt;

            float instantaneous = (animatedIndex - prevIndex) / dt;
            float nextSmooth = smoothVelocity * 0.55f + instantaneous * 0.45f;
            smoothVelocity = Math.abs(nextSmooth) < 0.06f ? 0f : nextSmooth;

            boolean switching = isDragging
                    || touchActive
                    || anyChildPressed()
                    || SystemClock.uptimeMillis() < pressLatchUntilMs
                    || Math.abs(targetIdx - animatedIndex) > 0.03f;

            float targetPop = switching ? 1f : 0f;
            float popStiffness = 400f;
            float popDamping = 31.2f; // 2 * 0.78 * sqrt(400)

            float popAccel = popStiffness * (targetPop - popProgress) - popDamping * popVelocity;
            popVelocity += popAccel * dt;
            popProgress += popVelocity * dt;

            float expAccel = popStiffness * (targetPop - expandProgress) - popDamping * expandVelocity;
            expandVelocity += expAccel * dt;
            expandProgress += expandVelocity * dt;

            boolean settled = !isDragging
                    && !touchActive
                    && !anyChildPressed()
                    && SystemClock.uptimeMillis() >= pressLatchUntilMs
                    && Math.abs(targetIdx - animatedIndex) < 0.002f
                    && Math.abs(indexVelocity) < 0.01f
                    && Math.abs(targetPop - popProgress) < 0.003f
                    && Math.abs(popVelocity) < 0.01f
                    && Math.abs(targetPop - expandProgress) < 0.003f
                    && Math.abs(expandVelocity) < 0.01f;
            if (settled) {
                animatedIndex = targetIdx;
                indexVelocity = 0f;
                smoothVelocity = 0f;
                popProgress = targetPop;
                popVelocity = 0f;
                expandProgress = targetPop;
                expandVelocity = 0f;
                lastFrameNanos = 0L;
            } else {
                scheduleAnim();
            }

            updateSlotGeometry();
            invalidateVisuals();
        }

        void drawOverlayDroplet(@NonNull Canvas canvas) {
            if (popProgress <= 0.015f) return;
            View tabBar = tabBarRef.get();
            ViewGroup host = overlayHostRef.get();
            if (tabBar == null || host == null || tabBar.getVisibility() != View.VISIBLE || tabBar.getAlpha() <= 0.01f) {
                return;
            }
            float dx = 0f;
            float dy = 0f;
            View cursor = tabBar;
            while (cursor != null && cursor != host) {
                dx += cursor.getLeft() + cursor.getTranslationX();
                dy += cursor.getTop() + cursor.getTranslationY();
                ViewParent p = cursor.getParent();
                if (p instanceof ViewGroup) {
                    dx -= ((ViewGroup) p).getScrollX();
                    dy -= ((ViewGroup) p).getScrollY();
                    cursor = (ViewGroup) p;
                } else {
                    cursor = null;
                }
            }
            int save = canvas.save();
            canvas.translate(dx, dy);
            drawable.drawSelectionDroplet(canvas);
            canvas.restoreToCount(save);
        }

        private void registerPreDraw(View view) {
            detachPreDraw();
            ViewTreeObserver vto = view.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(this);
                observedTree = vto;
            }
        }

        private void detachPreDraw() {
            if (observedTree != null && observedTree.isAlive()) {
                observedTree.removeOnPreDrawListener(this);
            }
            observedTree = null;
        }

        private void detachTreeListeners(@Nullable View previous) {
            detachPreDraw();
            if (previous != null) {
                previous.removeOnAttachStateChangeListener(this);
            }
            cancelAnim();
        }

        private void scheduleAnim() {
            if (!animScheduled && attached) {
                animScheduled = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
        }

        private void cancelAnim() {
            if (animScheduled) {
                animScheduled = false;
                Choreographer.getInstance().removeFrameCallback(this);
            }
            lastFrameNanos = 0L;
        }

        private void collectVisibleChildren(ViewGroup group) {
            visibleChildren.clear();
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = group.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE && child.getWidth() > 0) {
                    visibleChildren.add(child);
                }
            }
        }

        private int findSelectedVisibleIndex() {
            for (int i = 0; i < visibleChildren.size(); i++) {
                if (visibleChildren.get(i).isSelected()) return i;
            }
            return -1;
        }

        private boolean anyChildPressed() {
            for (int i = 0; i < visibleChildren.size(); i++) {
                if (visibleChildren.get(i).isPressed()) return true;
            }
            return false;
        }

        private void updateSlotGeometry() {
            if (visibleChildren.isEmpty()) {
                drawable.setSelectionState(false, 0f, -1f, 0f, 0f, 0f, 0f, 0f);
                return;
            }
            int maxIdx = visibleChildren.size() - 1;
            float clampedIdx = clamp(animatedIndex, 0f, (float) maxIdx);
            int low = (int) Math.floor(clampedIdx);
            int high = Math.min(maxIdx, low + 1);
            float frac = clampedIdx - low;

            View leftChild = visibleChildren.get(low);
            View rightChild = visibleChildren.get(high);
            float centerX = lerp(
                    leftChild.getLeft() + leftChild.getWidth() * 0.5f,
                    rightChild.getLeft() + rightChild.getWidth() * 0.5f,
                    frac
            );
            float centerY = lerp(
                    leftChild.getTop() + leftChild.getHeight() * 0.5f,
                    rightChild.getTop() + rightChild.getHeight() * 0.5f,
                    frac
            );
            float slotWidth = lerp(leftChild.getWidth(), rightChild.getWidth(), frac);
            float jellyTarget = isDragging ? dragIndex : selectedIndex;
            float[] jelly = computeJellyDeltas(animatedIndex, jellyTarget, smoothVelocity);

            float clampedExpand = clamp(expandProgress, 0f, 1.15f);
            for (int i = 0; i < visibleChildren.size(); i++) {
                View child = visibleChildren.get(i);
                float dist = Math.abs(animatedIndex - i);
                float inLens = clamp(1f - dist / 0.65f, 0f, 1f);
                float itemScale = 1f + 0.10f * clampedExpand * inLens;
                if (Math.abs(child.getScaleX() - itemScale) > 0.001f) {
                    child.setScaleX(itemScale);
                    child.setScaleY(itemScale);
                }
            }

            drawable.setSelectionState(
                    true,
                    centerX,
                    centerY > 1f ? centerY : -1f,
                    slotWidth,
                    popProgress,
                    expandProgress,
                    jelly[0],
                    jelly[1]
            );
        }

        private static float lerp(float a, float b, float t) {
            return a + (b - a) * t;
        }
    }

    private static final class DropletOverlayDrawable extends Drawable {
        private final DockController controller;

        DropletOverlayDrawable(DockController controller) {
            this.controller = controller;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            controller.drawOverlayDroplet(canvas);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static final class LiquidGlassCapsuleDrawable extends Drawable {
        private final float density;
        private boolean darkMode;
        private GlassConfig config = new GlassConfig(true, 100, 100, 20, 20, 0);

        private int contentAreaHeightPx;
        private int bottomSystemInsetPx;

        private boolean hasSelection;
        private float selectionCenterX;
        private float selectionCenterY = -1f;
        private float selectionSlotWidth;
        private float popProgress;
        private float expandProgress;
        private float jellyWidthDelta;
        private float jellyHeightDelta;

        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF dockRect = new RectF();
        private final RectF restingPillRect = new RectF();
        private final RectF dropletRect = new RectF();
        private final Path dockPath = new Path();

        private int cachedRimWidth = -1;
        private int cachedRimHeight = -1;
        private boolean cachedRimDark;
        private int cachedRimSig = Integer.MIN_VALUE;

        @Nullable
        private final Object renderBridge;

        LiquidGlassCapsuleDrawable(Context context, boolean initialDarkMode) {
            this.density = context.getResources().getDisplayMetrics().density;
            this.darkMode = initialDarkMode;
            this.rimStrokePaint.setStyle(Paint.Style.STROKE);
            this.renderBridge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ? new Api29RenderBridge(density)
                    : null;
            updateStaticPaints();
        }

        @Override
        public boolean getPadding(@NonNull Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }

        void setDarkMode(boolean darkMode) {
            if (this.darkMode != darkMode) {
                this.darkMode = darkMode;
                cachedRimWidth = -1;
                updateStaticPaints();
                invalidateSelf();
            }
        }

        void setConfig(GlassConfig config) {
            if (this.config.signature() != config.signature()) {
                this.config = config;
                cachedRimWidth = -1;
                updateStaticPaints();
                invalidateSelf();
            }
        }

        void setContentAreaMetrics(int contentHeightPx, int bottomInsetPx) {
            this.contentAreaHeightPx = Math.max(Math.round(36f * density), contentHeightPx);
            this.bottomSystemInsetPx = Math.max(0, bottomInsetPx);
        }

        void setSelectionState(
                boolean hasSelection,
                float centerX,
                float centerY,
                float slotWidth,
                float popProgress,
                float expandProgress,
                float jellyWidthDelta,
                float jellyHeightDelta
        ) {
            this.hasSelection = hasSelection;
            this.selectionCenterX = centerX;
            this.selectionCenterY = centerY;
            this.selectionSlotWidth = slotWidth;
            this.popProgress = popProgress;
            this.expandProgress = expandProgress;
            this.jellyWidthDelta = jellyWidthDelta;
            this.jellyHeightDelta = jellyHeightDelta;
        }

        @RequiresApi(Build.VERSION_CODES.Q)
        void prepareFrameNodes(@Nullable Activity activity, View tabBar, float pop) {
            if (!(renderBridge instanceof Api29RenderBridge)) return;
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            Api29RenderBridge bridge = (Api29RenderBridge) renderBridge;
            if (!bridge.recordBackdrop(activity, tabBar, bounds)) return;

            boolean capsule = config.capsuleShape;
            float radius = capsule ? bounds.height() * 0.5f : 0f;
            boolean premium = config.premiumGlass;
            bridge.recordDockGlass(bounds, radius, config.frost(), config.rim(), darkMode, premium);

            if (pop > 0.015f) {
                computeRestingPillRect(bounds);
                ensureDynamicGradients(bounds);
                int washColor = computeWashColor();
                bridge.recordUnderlay(
                        tabBar,
                        bounds,
                        radius,
                        capsule,
                        washColor,
                        hasSelection && selectionSlotWidth > 1f ? restingPillRect : null,
                        pillFillPaint.getColor(),
                        config.rim() > 0.005f ? rimStrokePaint : null
                );
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            boolean capsule = config.capsuleShape;
            float radius = capsule ? bounds.height() * 0.5f : 0f;
            float capsuleScale = capsule
                    ? (1f + 0.03f * clamp(expandProgress, 0f, 1.15f))
                    : 1f;
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();

            dockRect.set(bounds);
            dockPath.reset();
            if (radius > 0.5f) {
                dockPath.addRoundRect(dockRect, radius, radius, Path.Direction.CW);
            } else {
                dockPath.addRect(dockRect, Path.Direction.CW);
            }

            ensureDynamicGradients(bounds);

            int popSave = canvas.save();
            if (Math.abs(capsuleScale - 1f) > 0.0005f) {
                canvas.scale(capsuleScale, capsuleScale, cx, cy);
            }

            // 1. Soft ambient shadow behind floating capsule only
            if (capsule) {
                shadowPaint.setShadowLayer(10f * density, 0f, 3f * density,
                        darkMode ? 0x55000000 : 0x22000000);
                canvas.drawRoundRect(dockRect, radius, radius, shadowPaint);
            }

            // 2. Refracted / blurred dock backdrop ONLY (never blur the resting pill inside the shader!)
            boolean drewHardwareGlass = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && canvas.isHardwareAccelerated()
                    && renderBridge instanceof Api29RenderBridge) {
                drewHardwareGlass = ((Api29RenderBridge) renderBridge).drawDockGlass(canvas, bounds);
            }

            int clipSave = canvas.save();
            canvas.clipPath(dockPath);
            if (!drewHardwareGlass) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    bodyFillPaint.setShader(null);
                    int alpha = Math.round((0.52f + 0.34f * config.frost()) * 215f);
                    bodyFillPaint.setColor(darkMode
                            ? Color.argb(alpha, 18, 21, 26)
                            : Color.argb(alpha, 244, 247, 251));
                }
                canvas.drawRect(dockRect, bodyFillPaint);
            } else {
                // Consistent translucent dark/light glass wash across ALL tabs (including Reels)
                bodyFillPaint.setShader(null);
                bodyFillPaint.setColor(computeWashColor());
                canvas.drawRect(dockRect, bodyFillPaint);
            }

            // 3. Crisp resting selection pill drawn ON TOP of the blurred dock glass
            if (hasSelection && selectionSlotWidth > 1f) {
                computeRestingPillRect(bounds);
                float restRadius = Math.min(restingPillRect.height() * 0.5f,
                        radius > 0.5f ? radius : restingPillRect.height() * 0.5f);
                canvas.drawRoundRect(restingPillRect, restRadius, restRadius, pillFillPaint);
            }
            canvas.restoreToCount(clipSave);

            // 4. Specular outer rim ONLY when rimBrightness > 0 (default is 0)
            if (config.rim() > 0.005f) {
                if (capsule) {
                    canvas.drawRoundRect(dockRect, radius, radius, rimStrokePaint);
                } else {
                    float y = dockRect.top + rimStrokePaint.getStrokeWidth() * 0.5f;
                    canvas.drawLine(dockRect.left, y, dockRect.right, y, rimStrokePaint);
                }
            }

            canvas.restoreToCount(popSave);
        }

        void drawSelectionDroplet(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || !hasSelection || selectionSlotWidth <= 1f) return;
            float pop = clamp(popProgress, 0f, 1.5f);
            if (pop <= 0.015f) return;

            float areaH = resolveContentAreaHeight(bounds);
            float dropletW = selectionSlotWidth * (0.96f + Math.min(jellyWidthDelta, 0.12f) + 0.04f * pop);
            float dropletH = areaH * (0.94f + 0.30f * pop) * Math.max(0.95f, 1f + jellyHeightDelta * 0.25f);
            float dropletCornerDp = clamp((dropletH / density) * 0.38f, 22f, 28f);
            float dropletRadius = dropletCornerDp * density;

            float minCenter = bounds.left + dropletW * 0.5f + 2f * density;
            float maxCenter = bounds.right - dropletW * 0.5f - 2f * density;
            float cx = minCenter <= maxCenter
                    ? clamp(selectionCenterX, minCenter, maxCenter)
                    : bounds.exactCenterX();
            float cy = resolveIconCenterY(bounds, areaH);

            dropletRect.set(
                    cx - dropletW * 0.5f,
                    cy - dropletH * 0.5f,
                    cx + dropletW * 0.5f,
                    cy + dropletH * 0.5f
            );

            float slabAlpha = clamp(pop * 1.15f, 0f, 1f);
            boolean drewDroplet = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && canvas.isHardwareAccelerated()
                    && renderBridge instanceof Api29RenderBridge) {
                drewDroplet = ((Api29RenderBridge) renderBridge).drawDropletGlass(
                        canvas,
                        dropletRect,
                        dropletRadius,
                        pop,
                        slabAlpha,
                        config.frost(),
                        darkMode,
                        config.premiumGlass
                );
            }
            if (!drewDroplet) {
                int fillAlpha = Math.round(slabAlpha * (darkMode ? 48f : 60f));
                pillFillPaint.setColor(Color.argb(fillAlpha, 255, 255, 255));
                canvas.drawRoundRect(dropletRect, dropletRadius, dropletRadius, pillFillPaint);
                updateRestingPillColor();
            }
        }

        private float resolveContentAreaHeight(Rect bounds) {
            if (config.capsuleShape) {
                return Math.max(36f * density, bounds.height());
            }
            if (contentAreaHeightPx > 0) {
                return Math.min(bounds.height(), contentAreaHeightPx);
            }
            return Math.max(36f * density, bounds.height() - bottomSystemInsetPx);
        }

        private float resolveIconCenterY(Rect bounds, float areaH) {
            if (selectionCenterY > 1f) {
                return selectionCenterY;
            }
            return bounds.top + areaH * 0.5f;
        }

        private void computeRestingPillRect(Rect bounds) {
            float areaH = resolveContentAreaHeight(bounds);
            float padY = 4f * density;
            float w = Math.max(selectionSlotWidth - 6f * density, 28f * density);
            float h = Math.max(areaH - padY * 2f, 20f * density);
            float minCenter = bounds.left + w * 0.5f + 2f * density;
            float maxCenter = bounds.right - w * 0.5f - 2f * density;
            float cx = minCenter <= maxCenter
                    ? clamp(selectionCenterX, minCenter, maxCenter)
                    : bounds.exactCenterX();
            float cy = resolveIconCenterY(bounds, areaH);
            restingPillRect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f);
        }

        private int computeWashColor() {
            boolean usePremium = config.premiumGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
            return computeDockWashColor(darkMode, config.frost(), usePremium);
        }

        private void updateStaticPaints() {
            shadowPaint.setColor(Color.TRANSPARENT);
            rimStrokePaint.setStrokeWidth(1f * density);
            updateRestingPillColor();
        }

        private void updateRestingPillColor() {
            pillFillPaint.setColor(darkMode ? 0x22FFFFFF : 0x160F172A);
        }

        private void ensureDynamicGradients(Rect bounds) {
            int w = bounds.width();
            int h = bounds.height();
            int sig = config.signature();
            if (w == cachedRimWidth && h == cachedRimHeight
                    && darkMode == cachedRimDark && sig == cachedRimSig) {
                return;
            }
            cachedRimWidth = w;
            cachedRimHeight = h;
            cachedRimDark = darkMode;
            cachedRimSig = sig;

            float top = bounds.top;
            float bottom = bounds.bottom;

            float rim = config.rim();
            int topRim = Color.argb(Math.round(rim * 255f), 255, 255, 255);
            int midRim = Color.argb(Math.round(rim * 0.28f * 255f), 255, 255, 255);
            int botRim = Color.argb(Math.round(rim * 0.62f * 255f), 255, 255, 255);

            rimStrokePaint.setShader(new LinearGradient(
                    0f, top, 0f, bottom,
                    new int[]{topRim, midRim, botRim},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP
            ));

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                float frost = config.frost();
                int fillTop = darkMode
                        ? Color.argb(Math.round((0.55f + 0.30f * frost) * 200f), 22, 25, 30)
                        : Color.argb(Math.round((0.55f + 0.30f * frost) * 215f), 248, 250, 252);
                int fillBot = darkMode
                        ? Color.argb(Math.round((0.68f + 0.25f * frost) * 210f), 12, 14, 18)
                        : Color.argb(Math.round((0.68f + 0.25f * frost) * 225f), 236, 240, 245);
                bodyFillPaint.setShader(new LinearGradient(
                        0f, top, 0f, bottom,
                        fillTop, fillBot, Shader.TileMode.CLAMP
                ));
            }
        }

        @Override
        public void getOutline(@NonNull Outline outline) {
            Rect bounds = getBounds();
            if (!bounds.isEmpty()) {
                float r = config.capsuleShape ? bounds.height() * 0.5f : 0f;
                outline.setRoundRect(bounds, r);
                outline.setAlpha(0f);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            bodyFillPaint.setAlpha(alpha);
            rimStrokePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            bodyFillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static final class Api29RenderBridge {
        private final float density;
        private final RenderNode backdropNode = new RenderNode("PikoLiquidGlassBackdrop");
        private final RenderNode glassNode = new RenderNode("PikoLiquidGlassDock");
        private final RenderNode underlayNode = new RenderNode("PikoLiquidGlassUnderlay");
        private final RenderNode dropletInputNode = new RenderNode("PikoLiquidGlassDropletIn");
        private final RenderNode dropletNode = new RenderNode("PikoLiquidGlassDroplet");

        private final int[] tabBarWindowLoc = new int[2];
        private final int[] parentWindowLoc = new int[2];
        private final List<View> ancestorChain = new ArrayList<>(12);
        private final Matrix matrixCache = new Matrix();
        private final Paint underlayWashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint underlayPillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path underlayClipPath = new Path();

        private boolean hasBackdrop;
        private boolean hasGlass;
        private boolean hasUnderlay;
        private int backdropOriginX;
        private int backdropOriginY;
        private int backdropW;
        private int backdropH;
        private int dockW;
        private int dockH;

        @Nullable
        private final Object shaderBridge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? new Api33ShaderBridge()
                : null;

        Api29RenderBridge(float density) {
            this.density = density;
        }

        boolean recordBackdrop(@Nullable Activity activity, View tabBar, Rect dockBounds) {
            int dw = dockBounds.width();
            int dh = dockBounds.height();
            if (dw <= 1 || dh <= 1) {
                hasBackdrop = false;
                return false;
            }

            ViewGroup contentRoot = findRootContainer(activity, tabBar);
            if (contentRoot == null) {
                hasBackdrop = false;
                return false;
            }

            ancestorChain.clear();
            View cursor = tabBar;
            while (cursor != null) {
                ancestorChain.add(cursor);
                if (cursor == contentRoot) break;
                ViewParent p = cursor.getParent();
                cursor = p instanceof View ? (View) p : null;
            }
            if (ancestorChain.isEmpty() || ancestorChain.get(ancestorChain.size() - 1) != contentRoot) {
                hasBackdrop = false;
                return false;
            }

            int padX = Math.round(8f * density);
            int padTop = Math.round(24f * density);
            int padBot = Math.round(12f * density);

            backdropOriginX = dockBounds.left - padX;
            backdropOriginY = dockBounds.top - padTop;
            backdropW = dw + padX * 2;
            backdropH = dh + padTop + padBot;
            dockW = dw;
            dockH = dh;

            tabBar.getLocationInWindow(tabBarWindowLoc);
            int capWinX = tabBarWindowLoc[0] + backdropOriginX;
            int capWinY = tabBarWindowLoc[1] + backdropOriginY;

            backdropNode.setPosition(0, 0, backdropW, backdropH);
            Canvas rc = backdropNode.beginRecording(backdropW, backdropH);
            try {
                int gradientId = resolveGradientId();
                int shadowId = resolveShadowId();

                for (int k = ancestorChain.size() - 1; k >= 1; k--) {
                    View rootView = ancestorChain.get(k);
                    if (!(rootView instanceof ViewGroup)) continue;
                    ViewGroup parent = (ViewGroup) rootView;
                    View branch = ancestorChain.get(k - 1);

                    parent.getLocationInWindow(parentWindowLoc);
                    int baseDx = parentWindowLoc[0] - capWinX;
                    int baseDy = parentWindowLoc[1] - capWinY;

                    if (parent.getBackground() != null) {
                        rc.save();
                        rc.translate(baseDx, baseDy);
                        parent.getBackground().draw(rc);
                        rc.restore();
                    }

                    int childCount = parent.getChildCount();
                    for (int i = 0; i < childCount; i++) {
                        View sibling = parent.getChildAt(i);
                        if (sibling == branch) break;
                        if (sibling == null || sibling.getVisibility() != View.VISIBLE) continue;
                        if (sibling.getAlpha() <= 0.01f) continue;
                        int sid = sibling.getId();
                        if ((gradientId != 0 && sid == gradientId)
                                || (shadowId != 0 && sid == shadowId)) {
                            continue;
                        }

                        rc.save();
                        rc.translate(
                                baseDx + sibling.getLeft() - parent.getScrollX(),
                                baseDy + sibling.getTop() - parent.getScrollY()
                        );
                        Matrix m = sibling.getMatrix();
                        if (!m.isIdentity()) {
                            matrixCache.set(m);
                            rc.concat(matrixCache);
                        }
                        rc.clipRect(0, 0, sibling.getWidth(), sibling.getHeight());
                        sibling.draw(rc);
                        rc.restore();
                    }
                }
                hasBackdrop = true;
            } catch (Throwable ignored) {
                hasBackdrop = false;
            } finally {
                backdropNode.endRecording();
            }
            return hasBackdrop;
        }

        void recordDockGlass(
                Rect dockBounds,
                float radiusPx,
                float frost,
                float rim,
                boolean darkMode,
                boolean premiumGlass
        ) {
            if (!hasBackdrop) {
                hasGlass = false;
                return;
            }
            int w = dockBounds.width();
            int h = dockBounds.height();
            glassNode.setPosition(0, 0, w, h);
            Canvas gc = glassNode.beginRecording(w, h);
            try {
                gc.translate(backdropOriginX - dockBounds.left, backdropOriginY - dockBounds.top);
                gc.drawRenderNode(backdropNode);
            } finally {
                glassNode.endRecording();
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderBridge instanceof Api33ShaderBridge) {
                RenderEffect effect = ((Api33ShaderBridge) shaderBridge).createCapsuleEffect(
                        w, h, radiusPx, frost, rim, darkMode, premiumGlass, density
                );
                if (effect != null) {
                    glassNode.setRenderEffect(effect);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                float blurPx = 4f + 22f * frost;
                glassNode.setRenderEffect(Api31BlurBridge.createBlur(blurPx));
            }
            hasGlass = true;
        }

        void recordUnderlay(
                View tabBar,
                Rect dockBounds,
                float radiusPx,
                boolean capsule,
                int washColor,
                @Nullable RectF restingPillRect,
                int restingPillColor,
                @Nullable Paint rimPaint
        ) {
            if (!hasGlass) {
                hasUnderlay = false;
                return;
            }
            underlayNode.setPosition(0, 0, backdropW, backdropH);
            Canvas uc = underlayNode.beginRecording(backdropW, backdropH);
            try {
                float dockOffX = dockBounds.left - backdropOriginX;
                float dockOffY = dockBounds.top - backdropOriginY;

                int dockSave = uc.save();
                uc.translate(dockOffX, dockOffY);
                uc.drawRenderNode(glassNode);

                underlayClipPath.reset();
                if (radiusPx > 0.5f) {
                    underlayClipPath.addRoundRect(0f, 0f, dockW, dockH, radiusPx, radiusPx, Path.Direction.CW);
                } else {
                    underlayClipPath.addRect(0f, 0f, dockW, dockH, Path.Direction.CW);
                }
                int clipSave = uc.save();
                uc.clipPath(underlayClipPath);
                underlayWashPaint.setColor(washColor);
                uc.drawRect(0f, 0f, dockW, dockH, underlayWashPaint);

                if (restingPillRect != null && !restingPillRect.isEmpty()) {
                    underlayPillPaint.setColor(restingPillColor);
                    float pl = restingPillRect.left - dockBounds.left;
                    float pt = restingPillRect.top - dockBounds.top;
                    float pr = restingPillRect.right - dockBounds.left;
                    float pb = restingPillRect.bottom - dockBounds.top;
                    float r = restingPillRect.height() * 0.5f;
                    uc.drawRoundRect(pl, pt, pr, pb, r, r, underlayPillPaint);
                }
                uc.restoreToCount(clipSave);

                if (rimPaint != null) {
                    if (capsule) {
                        uc.drawRoundRect(0f, 0f, dockW, dockH, radiusPx, radiusPx, rimPaint);
                    } else {
                        float y = rimPaint.getStrokeWidth() * 0.5f;
                        uc.drawLine(0f, y, dockW, y, rimPaint);
                    }
                }
                uc.restoreToCount(dockSave);

                // Record visible tab icons/children into underlayNode so the foreground droplet
                // bends and magnifies them as it slides across the dock.
                if (tabBar instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) tabBar;
                    int count = group.getChildCount();
                    for (int i = 0; i < count; i++) {
                        View child = group.getChildAt(i);
                        if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0.01f) {
                            continue;
                        }
                        int childSave = uc.save();
                        uc.translate(child.getLeft() - backdropOriginX, child.getTop() - backdropOriginY);
                        Matrix m = child.getMatrix();
                        if (!m.isIdentity()) {
                            matrixCache.set(m);
                            uc.concat(matrixCache);
                        }
                        child.draw(uc);
                        uc.restoreToCount(childSave);
                    }
                }
                hasUnderlay = true;
            } catch (Throwable ignored) {
                hasUnderlay = false;
            } finally {
                underlayNode.endRecording();
            }
        }

        boolean drawDockGlass(Canvas canvas, Rect bounds) {
            if (!hasGlass || dockW != bounds.width() || dockH != bounds.height()) {
                return false;
            }
            int save = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.drawRenderNode(glassNode);
            canvas.restoreToCount(save);
            return true;
        }

        boolean drawDropletGlass(
                Canvas canvas,
                RectF pillRect,
                float pillRadius,
                float popProgress,
                float slabAlpha,
                float frost,
                boolean darkMode,
                boolean premiumGlass
        ) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                    || !(shaderBridge instanceof Api33ShaderBridge)
                    || !hasBackdrop
                    || !hasUnderlay) {
                return false;
            }
            int dw = Math.max(2, Math.round(pillRect.width()));
            int dh = Math.max(2, Math.round(pillRect.height()));
            float expandP = clamp(0.35f + 0.65f * popProgress, 0f, 1f);
            float offsetX = backdropOriginX - pillRect.left;
            float offsetY = backdropOriginY - pillRect.top;

            dropletInputNode.setPosition(0, 0, dw, dh);
            Canvas dc = dropletInputNode.beginRecording(dw, dh);
            try {
                dc.save();
                dc.translate(offsetX, offsetY);
                dc.drawRenderNode(backdropNode);
                // Demagnify the dock glass + resting pill + icons behind the popped 3D switch slab
                float scaleY = 1f - 0.22f * expandP;
                dc.scale(1f, scaleY, dw * 0.5f - offsetX, dh * 0.5f - offsetY);
                dc.drawRenderNode(underlayNode);
                dc.restore();
            } finally {
                dropletInputNode.endRecording();
            }

            dropletNode.setPosition(0, 0, dw, dh);
            dropletNode.setAlpha(clamp(slabAlpha, 0f, 1f));
            Canvas out = dropletNode.beginRecording(dw, dh);
            try {
                out.drawRenderNode(dropletInputNode);
            } finally {
                dropletNode.endRecording();
            }

            // Switch glass slab explicitly passes uRim = 0f (no rim brightness)
            RenderEffect effect = ((Api33ShaderBridge) shaderBridge).createDropletEffect(
                    dw, dh, pillRadius, expandP, frost * 0.14f, 0f, darkMode, premiumGlass, density
            );
            if (effect == null) return false;
            dropletNode.setRenderEffect(effect);

            int save = canvas.save();
            canvas.translate(pillRect.left, pillRect.top);
            canvas.drawRenderNode(dropletNode);
            canvas.restoreToCount(save);
            return true;
        }

        @Nullable
        private static ViewGroup findRootContainer(@Nullable Activity activity, View tabBar) {
            if (activity != null) {
                View content = activity.findViewById(android.R.id.content);
                if (content instanceof ViewGroup) return (ViewGroup) content;
            }
            View root = tabBar.getRootView();
            if (root != null) {
                View content = root.findViewById(android.R.id.content);
                if (content instanceof ViewGroup) return (ViewGroup) content;
                if (root instanceof ViewGroup) return (ViewGroup) root;
            }
            return null;
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static final class Api31BlurBridge {
        static RenderEffect createBlur(float radiusPx) {
            return RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP);
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33ShaderBridge {
        @Nullable
        private final RuntimeShader capsuleShader = compileShader(LIQUID_GLASS_REFRACTION_AGSL);
        @Nullable
        private final RuntimeShader dropletShader = compileShader(LIQUID_GLASS_REFRACTION_AGSL);
        @Nullable
        private RuntimeShader premiumCapsuleShader;
        @Nullable
        private RuntimeShader premiumDropletShader;

        @Nullable
        private static RuntimeShader compileShader(String source) {
            try {
                return new RuntimeShader(source);
            } catch (Throwable t) {
                Logger.printException(() -> "LiquidGlassDock: failed compiling AGSL shader", t);
                return null;
            }
        }

        @Nullable
        private RuntimeShader getPremiumCapsuleShader() {
            if (premiumCapsuleShader == null) {
                premiumCapsuleShader = compileShader(LIQUID_GLASS_PREMIUM_REFRACTION_AGSL);
            }
            return premiumCapsuleShader;
        }

        @Nullable
        private RuntimeShader getPremiumDropletShader() {
            if (premiumDropletShader == null) {
                premiumDropletShader = compileShader(LIQUID_GLASS_PREMIUM_REFRACTION_AGSL);
            }
            return premiumDropletShader;
        }

        @Nullable
        RenderEffect createCapsuleEffect(
                int width,
                int height,
                float radiusPx,
                float frost,
                float rim,
                boolean darkMode,
                boolean premiumGlass,
                float density
        ) {
            if (premiumGlass) {
                RuntimeShader premium = getPremiumCapsuleShader();
                if (premium != null) {
                    float d = Math.max(1f, density);
                    float lensH = (11f + 9f * clamp(frost, 0f, 1f)) * d;
                    float lensA = (22f + 14f * clamp(frost, 0f, 1f)) * d;
                    applyPremiumUniforms(premium, width, height, radiusPx, 0f, frost, rim, 0f, darkMode, lensH, lensA, 1.65f);
                    return RenderEffect.createRuntimeShaderEffect(premium, "contents");
                }
            }
            if (capsuleShader == null) return null;
            applyUniforms(capsuleShader, width, height, radiusPx, 0f, frost, rim, 0f, darkMode);
            return RenderEffect.createRuntimeShaderEffect(capsuleShader, "contents");
        }

        @Nullable
        RenderEffect createDropletEffect(
                int width,
                int height,
                float radiusPx,
                float expandProgress,
                float frost,
                float rim,
                boolean darkMode,
                boolean premiumGlass,
                float density
        ) {
            if (premiumGlass) {
                RuntimeShader premium = getPremiumDropletShader();
                if (premium != null) {
                    float d = Math.max(1f, density);
                    float expandScale = 0.7f + 0.3f * clamp(expandProgress, 0f, 1f);
                    float lensH = (13f + 7f * clamp(frost, 0f, 1f)) * d * expandScale;
                    float lensA = (26f + 12f * clamp(frost, 0f, 1f)) * d * expandScale;
                    applyPremiumUniforms(premium, width, height, radiusPx, expandProgress, frost, rim, 0.25f, darkMode, lensH, lensA, 1.65f);
                    return RenderEffect.createRuntimeShaderEffect(premium, "contents");
                }
            }
            if (dropletShader == null) return null;
            applyUniforms(dropletShader, width, height, radiusPx, expandProgress, frost, rim, 0.25f, darkMode);
            return RenderEffect.createRuntimeShaderEffect(dropletShader, "contents");
        }

        private static void applyUniforms(
                RuntimeShader shader,
                int width,
                int height,
                float radiusPx,
                float expandProgress,
                float frost,
                float rim,
                float flat,
                boolean darkMode
        ) {
            shader.setFloatUniform("uSize", (float) width, (float) height);
            shader.setFloatUniform("uRadius", radiusPx);
            shader.setFloatUniform("uAccent", 1f, 1f, 1f, 1f);
            shader.setFloatUniform("uExpand", expandProgress);
            shader.setFloatUniform("uFrost", clamp(frost, 0f, 1f));
            shader.setFloatUniform("uRim", clamp(rim, 0f, 1f));
            shader.setFloatUniform("uFlat", clamp(flat, 0f, 1f));
            if (darkMode) {
                shader.setFloatUniform("uInk", 1f, 1f, 1f, 1f);
            } else {
                shader.setFloatUniform("uInk", 0.12f, 0.15f, 0.21f, 1f);
            }
        }

        private static void applyPremiumUniforms(
                RuntimeShader shader,
                int width,
                int height,
                float radiusPx,
                float expandProgress,
                float frost,
                float rim,
                float flat,
                boolean darkMode,
                float lensHeightPx,
                float lensAmountPx,
                float dispersion
        ) {
            shader.setFloatUniform("uSize", (float) width, (float) height);
            shader.setFloatUniform("uRadius", radiusPx);
            shader.setFloatUniform("uExpand", clamp(expandProgress, 0f, 1f));
            shader.setFloatUniform("uFrost", clamp(frost, 0f, 1f));
            shader.setFloatUniform("uRim", clamp(rim, 0f, 1f));
            shader.setFloatUniform("uFlat", clamp(flat, 0f, 1f));
            shader.setFloatUniform("uLensHeight", lensHeightPx);
            shader.setFloatUniform("uLensAmount", lensAmountPx);
            shader.setFloatUniform("uDispersion", dispersion);
            if (darkMode) {
                shader.setFloatUniform("uInk", 1f, 1f, 1f, 1f);
            } else {
                shader.setFloatUniform("uInk", 0.12f, 0.15f, 0.21f, 1f);
            }
        }
    }
}
