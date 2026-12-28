package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import app.aqua.extension.locket.settings.LocketSettings;
import app.aqua.extension.locket.shared.LocketMenuEntry;

/**
 * Conflict-free live preview filter renderer.
 * Never hijacks CameraX SurfaceProvider (preventing CameraX CXCP stalls/freezes).
 * On API 33+, switches PreviewView to COMPATIBLE (TextureView) mode before CameraX creates
 * the preview surface so the AGSL RuntimeShader renders full live film filters directly on
 * the viewfinder (never onto a ViewGroup hosting a SurfaceView, which would turn black).
 */
@SuppressWarnings("unused")
public final class LocketPreviewWarp {

    private static final int LAYOUT_LISTENER_TAG = 0x51A07E03;
    private static final int RETRY_TAG_KEY = 0x51A07E02;
    private static final int TEXTURE_MODE_TAG_KEY = 0x51A07E04;
    private static volatile WeakReference<ViewGroup> lastPreviewView = new WeakReference<>(null);

    private static final String AGSL_FILM_SHADER =
        "uniform shader inputShader;\n" +
        "uniform float2 uSize;\n" +
        "uniform float uBypass;\n" +
        "uniform float uFisheyeK;\n" +
        "uniform float uCA;\n" +
        "uniform float uSaturation;\n" +
        "uniform float uContrast;\n" +
        "uniform float uBrightness;\n" +
        "uniform float uWarmth;\n" +
        "uniform float uFade;\n" +
        "uniform float uExposure;\n" +
        "uniform float uVignette;\n" +
        "uniform float uHalation;\n" +
        "uniform float uBloom;\n" +
        "half4 main(float2 fragCoord) {\n" +
        "  if (uBypass > 0.5) {\n" +
        "    return inputShader.eval(fragCoord);\n" +
        "  }\n" +
        "  float2 halfSize = 0.5 * uSize;\n" +
        "  float2 delta = fragCoord - halfSize;\n" +
        "  float minDim = max(1.0, min(uSize.x, uSize.y));\n" +
        "  float2 centered = delta / minDim;\n" +
        "  float r2 = 4.0 * dot(centered, centered);\n" +
        "  float scale = 1.0;\n" +
        "  if (abs(uFisheyeK) > 0.001) {\n" +
        "    float k = max(uFisheyeK, -0.45);\n" +
        "    scale = (1.0 + k * r2) / (1.0 + 2.0 * k);\n" +
        "  }\n" +
        "  float2 samplePos = clamp(halfSize + delta * scale, float2(0.0), uSize - float2(1.0));\n" +
        "  float2 shift = uCA * delta;\n" +
        "  half4 baseSample = inputShader.eval(samplePos);\n" +
        "  float alpha = float(baseSample.a);\n" +
        "  if (alpha <= 0.001) {\n" +
        "    return baseSample;\n" +
        "  }\n" +
        "  float r = float(inputShader.eval(clamp(samplePos + shift, float2(0.0), uSize - float2(1.0))).r);\n" +
        "  float g = float(baseSample.g);\n" +
        "  float b = float(inputShader.eval(clamp(samplePos - shift, float2(0.0), uSize - float2(1.0))).b);\n" +
        "  float3 col = float3(r, g, b) / alpha;\n" +
        "  col.r *= (1.0 + 0.14 * uWarmth);\n" +
        "  col.g *= (1.0 + 0.02 * uWarmth);\n" +
        "  col.b *= (1.0 - 0.16 * uWarmth);\n" +
        "  col = clamp(col * uExposure, 0.0, 1.0);\n" +
        "  float y = dot(col, float3(0.2126, 0.7152, 0.0722));\n" +
        "  col = mix(float3(y), col, uSaturation);\n" +
        "  col = (col - 0.5) * uContrast + 0.5 + uBrightness + uFade;\n" +
        "  if (uHalation > 0.001 || uBloom > 0.001) {\n" +
        "    float hl = smoothstep(0.68, 1.0, y);\n" +
        "    col += float3(uHalation * 0.14 + uBloom * 0.10, uBloom * 0.09, uBloom * 0.07) * hl;\n" +
        "  }\n" +
        "  if (uVignette > 0.001) {\n" +
        "    float radius = length(centered);\n" +
        "    col *= (1.0 - uVignette * smoothstep(0.20, 0.72, radius));\n" +
        "  }\n" +
        "  return half4(half3(clamp(col, 0.0, 1.0) * alpha), half(alpha));\n" +
        "}\n";

    private LocketPreviewWarp() { }

    public static ViewGroup getActivePreviewView() {
        ViewGroup v = lastPreviewView.get();
        return (v != null && v.isAttachedToWindow() && v.getVisibility() == View.VISIBLE && v.getWidth() > 0)
            ? v : null;
    }

    public static boolean isOverlayActive() {
        ViewGroup pv = getActivePreviewView();
        return Build.VERSION.SDK_INT >= 33
            && pv != null
            && findTextureView(pv) != null
            && !LocketFilmStyle.ORIGINAL_ID.equals(LocketFilmStyle.presetFor(LocketSettings.getFilmStyleId()).id);
    }

    /**
     * Records the PreviewView reference, requests TextureView (COMPATIBLE) mode on API 33+
     * before CameraX creates the surface, and refreshes the HUD + live RenderEffect, while
     * returning the stock SurfaceProvider completely untouched.
     */
    public static Object wrapPreviewSurfaceProvider(Object previewView, Object provider) {
        if (previewView instanceof ViewGroup) {
            ViewGroup pv = (ViewGroup) previewView;
            lastPreviewView = new WeakReference<>(pv);
            tryEnableTextureViewMode(pv);
            ensureLayoutListener(pv);
            pv.post(() -> {
                applyLiveEffect(pv);
                Activity activity = resolveActivity(pv.getContext());
                if (activity != null) {
                    LocketCameraHud.refreshHud(activity);
                }
            });
        }
        return provider;
    }

    /**
     * Safely switches CameraX PreviewView from default SurfaceView (PERFORMANCE) to TextureView
     * (COMPATIBLE) on API 33+ before any child surface is created, enabling GPU AGSL live filters.
     */
    private static void tryEnableTextureViewMode(ViewGroup pv) {
        if (Build.VERSION.SDK_INT < 33 || pv == null) return;
        if (findTextureView(pv) != null) {
            pv.setTag(TEXTURE_MODE_TAG_KEY, Boolean.TRUE);
            return;
        }
        // Only change implementation mode before CameraX attaches its surface child view.
        if (hasSurfaceChild(pv)) return;
        try {
            Class<?> cls = pv.getClass();
            // 1. Direct lookup if PreviewView.setImplementationMode was not renamed by R8.
            for (Method m : cls.getMethods()) {
                if (!"setImplementationMode".equals(m.getName())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 1 && params[0].isEnum()) {
                    Object[] constants = params[0].getEnumConstants();
                    if (constants != null && constants.length == 2) {
                        m.setAccessible(true);
                        m.invoke(pv, constants[1]); // COMPATIBLE
                        pv.setTag(TEXTURE_MODE_TAG_KEY, Boolean.TRUE);
                        return;
                    }
                }
            }
            // 2. R8-obfuscated fallback: locate the unique 2-constant enum field + 1-arg setter
            // on PreviewView (ImplementationMode has 2 constants; ScaleType has 6; StreamState
            // is wrapped in LiveData and has no direct field/setter on PreviewView).
            for (Class<?> c = cls; c != null && c != ViewGroup.class && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> fType = f.getType();
                    if (!fType.isEnum()) continue;
                    Object[] constants = fType.getEnumConstants();
                    if (constants == null || constants.length != 2) continue;
                    for (Method m : c.getDeclaredMethods()) {
                        if (Modifier.isStatic(m.getModifiers())) continue;
                        if (m.getReturnType() != Void.TYPE) continue;
                        Class<?>[] params = m.getParameterTypes();
                        if (params.length == 1 && params[0] == fType) {
                            m.setAccessible(true);
                            m.invoke(pv, constants[1]); // COMPATIBLE
                            pv.setTag(TEXTURE_MODE_TAG_KEY, Boolean.TRUE);
                            return;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureLayoutListener(ViewGroup pv) {
        if (pv.getTag(LAYOUT_LISTENER_TAG) != null) return;
        pv.setTag(LAYOUT_LISTENER_TAG, Boolean.TRUE);
        pv.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left <= 0 || bottom - top <= 0) return;
            applyLiveEffect(pv);
            Activity activity = resolveActivity(pv.getContext());
            if (activity != null) {
                LocketCameraHud.refreshHud(activity);
            }
        });
    }

    private static Activity resolveActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return LocketMenuEntry.currentActivity();
    }

    public static void applyLiveEffect(ViewGroup previewView) {
        if (previewView == null || !previewView.isAttachedToWindow()) return;
        String activeId = LocketFilmStyle.presetFor(LocketSettings.getFilmStyleId()).id;
        boolean enabled = LocketSettings.cameraPatchRegistered()
            && !LocketFilmStyle.ORIGINAL_ID.equals(activeId);
        boolean rendered = applyShader(previewView, activeId, !enabled);
        LocketCameraHud.updatePreviewTint(previewView, activeId, enabled, rendered);
    }

    private static boolean applyShader(ViewGroup previewView, String activeId, boolean bypass) {
        if (Build.VERSION.SDK_INT >= 31) {
            // Never set RenderEffect on PreviewView itself: if it hosts a SurfaceView,
            // an opaque shader covers the SurfaceView punch-hole in solid black.
            previewView.setRenderEffect(null);
        }

        TextureView tv = findTextureView(previewView);
        if (tv == null) {
            if (!bypass && Build.VERSION.SDK_INT >= 33
                    && Boolean.TRUE.equals(previewView.getTag(TEXTURE_MODE_TAG_KEY))) {
                scheduleViewRetry(previewView);
            }
            return false;
        }

        if (Build.VERSION.SDK_INT >= 33) {
            try {
                if (bypass) {
                    previewView.setTag(RETRY_TAG_KEY, null);
                    tv.setTag(RETRY_TAG_KEY, null);
                    tv.setRenderEffect(null);
                    return false;
                }
                if (!tv.isAvailable() || tv.getWidth() <= 0 || tv.getHeight() <= 0) {
                    tv.setRenderEffect(null);
                    scheduleEffectRetry(previewView, tv);
                    return false;
                }
                previewView.setTag(RETRY_TAG_KEY, null);
                tv.setTag(RETRY_TAG_KEY, null);
                LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor(activeId);
                RuntimeShader shader = new RuntimeShader(AGSL_FILM_SHADER);
                shader.setFloatUniform("uSize", (float) tv.getWidth(), (float) tv.getHeight());
                shader.setFloatUniform("uBypass", 0f);
                shader.setFloatUniform("uFisheyeK", (float) preset.fisheyeK);
                shader.setFloatUniform("uCA", preset.previewChromaticAberration ? (float) preset.ca : 0f);
                shader.setFloatUniform("uSaturation", (float) preset.saturation);
                shader.setFloatUniform("uContrast", (float) preset.contrast);
                shader.setFloatUniform("uBrightness", (float) (preset.brightness / 255.0));
                shader.setFloatUniform("uWarmth", (float) preset.warmth);
                shader.setFloatUniform("uFade", (float) (preset.fade * 42.0 / 255.0));
                shader.setFloatUniform("uExposure", (float) Math.pow(2.0, preset.exposureEv + preset.postExposure));
                shader.setFloatUniform("uVignette", (float) preset.vignette);
                shader.setFloatUniform("uHalation", (float) preset.halation);
                shader.setFloatUniform("uBloom", (float) preset.bloom);
                tv.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "inputShader"));
                return true;
            } catch (Throwable t) {
                tv.setRenderEffect(null);
            }
        }
        return false;
    }

    private static void scheduleViewRetry(ViewGroup previewView) {
        Object tag = previewView.getTag(RETRY_TAG_KEY);
        int attempt = (tag instanceof Integer) ? ((Integer) tag) : 0;
        if (attempt >= 6) return;
        previewView.setTag(RETRY_TAG_KEY, attempt + 1);
        previewView.postDelayed(() -> {
            if (previewView == getActivePreviewView() && previewView.getTag(RETRY_TAG_KEY) != null) {
                applyLiveEffect(previewView);
            }
        }, 150L);
    }

    private static void scheduleEffectRetry(ViewGroup previewView, TextureView tv) {
        Object tag = tv.getTag(RETRY_TAG_KEY);
        int attempt = (tag instanceof Integer) ? ((Integer) tag) : 0;
        if (attempt >= 6) return;
        tv.setTag(RETRY_TAG_KEY, attempt + 1);
        tv.postDelayed(() -> {
            if (previewView == getActivePreviewView() && tv.getTag(RETRY_TAG_KEY) != null) {
                applyLiveEffect(previewView);
            }
        }, 120L);
    }

    static TextureView findTextureView(ViewGroup root) {
        TextureView fallback = null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextureView && child.getVisibility() == View.VISIBLE) {
                TextureView tv = (TextureView) child;
                if (tv.isAvailable()) return tv;
                fallback = tv;
            }
            if (child instanceof ViewGroup) {
                TextureView nested = findTextureView((ViewGroup) child);
                if (nested != null) {
                    if (nested.isAvailable()) return nested;
                    if (fallback == null) fallback = nested;
                }
            }
        }
        return fallback;
    }

    private static boolean hasSurfaceChild(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof android.view.SurfaceView || child instanceof TextureView) {
                return true;
            }
            if (child instanceof ViewGroup && hasSurfaceChild((ViewGroup) child)) {
                return true;
            }
        }
        return false;
    }
}
