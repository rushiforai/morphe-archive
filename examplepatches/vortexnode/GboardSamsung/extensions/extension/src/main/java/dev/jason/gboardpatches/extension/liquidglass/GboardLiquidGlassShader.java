package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.RequiresApi;

import java.util.WeakHashMap;

/**
 * AGSL shaders and optional gravity-sensor light direction for Liquid Glass keys (Android 13+).
 * Shader math adapted from QWEA0/Liquid-Glass-Android (MIT) and iyinchao/liquid-glass-studio (MIT).
 */
final class GboardLiquidGlassShader {
    private static final float DEFAULT_LIGHT_X = 0.35f;
    private static final float DEFAULT_LIGHT_Y = 0.94f;
    private static final int TAG_LENS_ACTIVE = 0x6c670040;
    private static final int TAG_LENS_STATE = 0x6c670041;

    static volatile boolean shaderBroken;
    static volatile boolean lensBroken;
    static int consecutiveFailures;

    static volatile float lightX = DEFAULT_LIGHT_X;
    static volatile float lightY = DEFAULT_LIGHT_Y;

    private static SensorManager sensorManager;
    private static boolean listening;
    private static long lastInvalidateMs;
    private static final WeakHashMap<View, Boolean> trackedKeys = new WeakHashMap<>();

    static final String CAP_AGSL = ""
            + "uniform float2 size;\n"
            + "uniform float radius;\n"
            + "uniform float dark;\n"
            + "uniform float2 light;\n"
            + "uniform float press;\n"
            + "uniform float dp;\n"
            + "uniform float merge;\n"
            + "uniform float4 rectB;\n"
            + "uniform float radiusB;\n"
            + "uniform float k;\n"
            + "uniform float tintK;\n"
            + "uniform float edgeK;\n"
            + "uniform float dispK;\n"
            + "uniform float density;\n"
            + "uniform float thicknessK;\n"
            + "uniform float depthK;\n"
            + "float sdRound(float2 p, float2 b, float r) {\n"
            + "  float2 q = abs(p) - b + r;\n"
            + "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
            + "}\n"
            + "float sminf(float a, float b, float kk) {\n"
            + "  if (kk <= 0.0001) return min(a, b);\n"
            + "  float h = clamp(0.5 + 0.5 * (b - a) / kk, 0.0, 1.0);\n"
            + "  return mix(b, a, h) - kk * h * (1.0 - h);\n"
            + "}\n"
            + "float field(float2 xy) {\n"
            + "  float dA = sdRound(xy - size * 0.5, size * 0.5, radius);\n"
            + "  if (merge < 0.5) return dA;\n"
            + "  float2 cb = (rectB.xy + rectB.zw) * 0.5;\n"
            + "  float dB = sdRound(xy - cb, (rectB.zw - rectB.xy) * 0.5, radiusB);\n"
            + "  return sminf(dA, dB, k);\n"
            + "}\n"
            + "half4 main(float2 xy) {\n"
            + "  float d = field(xy);\n"
            + "  float aa = 1.0 - smoothstep(-0.75, 0.75, d);\n"
            + "  if (aa <= 0.0) return half4(0);\n"
            + "  float e = 0.5;\n"
            + "  float2 g = float2(\n"
            + "    field(xy + float2(e, 0.0)) - field(xy - float2(e, 0.0)),\n"
            + "    field(xy + float2(0.0, e)) - field(xy - float2(0.0, e)));\n"
            + "  float2 n = normalize(g + 1e-5);\n"
            + "  float2 c = size * 0.5;\n"
            + "  float2 p = xy - c;\n"
            + "  float v = clamp(xy.y / max(1.0, size.y), 0.0, 1.0);\n"
            + "  float depth = max(-d, 0.0);\n"
            + "  float body = (mix(0.08, 0.03, v) + 0.10 * press) * density * tintK;\n"
            + "  if (dark < 0.5) body = min(0.90, (mix(0.50, 0.40, v) + 0.10 * press) * mix(1.0, density, 0.5) * tintK);\n"
            + "  float2 ld = -normalize(light + 1e-5);\n"
            + "  float cs = dot(n, ld);\n"
            + "  float facing = max(cs, 0.0);\n"
            + "  float tk = max(0.25, thicknessK);\n"
            + "  float fres = pow(1.0 - clamp(depth / (1.3 * dp * tk), 0.0, 1.0), 3.0);\n"
            + "  float rimLit = fres * (0.22 + 0.48 * facing) * edgeK;\n"
            + "  float lobe = pow(cs * cs, 1.4);\n"
            + "  float side = mix(0.30, 1.0, smoothstep(-0.15, 0.15, cs));\n"
            + "  float glareGeo = pow(1.0 - clamp(depth / (3.2 * dp * tk), 0.0, 1.0), 2.2);\n"
            + "  float glare = lobe * side * glareGeo * (0.76 - 0.14 * dark) * (1.0 - 0.30 * press) * edgeK;\n"
            + "  float bevel = smoothstep(0.0, 1.0, 1.0 - clamp(depth / (6.0 * dp * tk), 0.0, 1.0)) * facing * 0.13 * edgeK;\n"
            + "  float ang = atan(n.y, n.x);\n"
            + "  float3 spectrum = 0.5 + 0.5 * cos(ang * 2.0 + float3(0.0, 2.094, 4.188));\n"
            + "  float fringe = fres * facing * 0.15 * dispK;\n"
            + "  float pool = press * exp(-dot(p / max(c, float2(1.0)), p / max(c, float2(1.0))) * 1.45) * 0.26;\n"
            + "  float glow = clamp(body + rimLit + glare + bevel + pool, 0.0, 1.0);\n"
            + "  float bandIn = smoothstep(0.6 * dp, 1.4 * dp, depth);\n"
            + "  float bandOut = 1.0 - smoothstep(2.2 * dp, 4.2 * dp, depth);\n"
            + "  float band = bandIn * bandOut * (0.09 + 0.08 * dark) * (1.0 - 0.6 * facing) * max(0.0, depthK);\n"
            + "  float3 col = float3(1.0) * glow + (spectrum - 0.5) * fringe;\n"
            + "  float a = clamp(glow + fringe * 0.5 + band * (1.0 - glow), 0.0, 1.0);\n"
            + "  col = clamp(col, float3(0.0), float3(a));\n"
            + "  return half4(half3(col) * half(aa), half(a * aa));\n"
            + "}\n";

    static final String LENS_AGSL = ""
            + "uniform shader content;\n"
            + "uniform float2 size;\n"
            + "uniform float2 at;\n"
            + "uniform float k;\n"
            + "uniform float dispersion;\n"
            + "half4 main(float2 xy) {\n"
            + "  float2 d = xy - at;\n"
            + "  float r = length(d) / max(1.0, min(size.x, size.y) * 0.62);\n"
            + "  float bulge = k * 0.44 * exp(-r * r * 1.35);\n"
            + "  float2 base = at + d * (1.0 - bulge);\n"
            + "  float2 disp = d * k * 0.026 * dispersion * smoothstep(0.14, 0.9, r);\n"
            + "  half4 m = content.eval(base);\n"
            + "  half4 sr = content.eval(base + disp);\n"
            + "  half4 sb = content.eval(base - disp);\n"
            + "  half a = m.a;\n"
            + "  return half4(min(half3(sr.r, m.g, sb.b), half3(a)), a);\n"
            + "}\n";

    private GboardLiquidGlassShader() {
    }

    static boolean isShaderAvailable() {
        return Build.VERSION.SDK_INT >= 33 && !shaderBroken;
    }

    @RequiresApi(33)
    private static final class LensState {
        final RuntimeShader shader = new RuntimeShader(LENS_AGSL);
        float strength = Float.NaN;
        float x = Float.NaN;
        float y = Float.NaN;
        float dispersion = Float.NaN;
        int width;
        int height;
    }

    static void applyPressLens(View key, float strength, float fx, float fy, float dispersion) {
        if (key == null) return;
        if (Build.VERSION.SDK_INT < 33 || strength < 0.02f || !isShaderAvailable() || lensBroken) {
            clearPressLens(key);
            return;
        }
        applyPressLensApi33(key, strength, fx, fy, dispersion);
    }

    static void clearPressLens(View key) {
        if (key == null || Build.VERSION.SDK_INT < 31) return;
        if (key.getTag(TAG_LENS_ACTIVE) != null) {
            key.setTag(TAG_LENS_ACTIVE, null);
            try {
                key.setRenderEffect(null);
            } catch (Throwable ignored) {
            }
        }
    }

    @RequiresApi(33)
    private static void applyPressLensApi33(
            View key,
            float strength,
            float fx,
            float fy,
            float dispersion) {
        try {
            float k = Math.min(1.35f, strength);
            int width = Math.max(1, key.getWidth());
            int height = Math.max(1, key.getHeight());
            LensState state = (LensState) key.getTag(TAG_LENS_STATE);
            if (state == null) {
                state = new LensState();
                key.setTag(TAG_LENS_STATE, state);
            }
            boolean sameSize = state.width == width && state.height == height;
            if (key.getTag(TAG_LENS_ACTIVE) != null && sameSize
                    && state.dispersion == dispersion
                    && Math.abs(state.x - fx) < 1f
                    && Math.abs(state.y - fy) < 1f
                    && Math.abs(state.strength - k) < 0.02f) {
                return;
            }
            if (!sameSize) state.shader.setFloatUniform("size", width, height);
            if (state.x != fx || state.y != fy) state.shader.setFloatUniform("at", fx, fy);
            if (state.strength != k) state.shader.setFloatUniform("k", k);
            if (state.dispersion != dispersion) state.shader.setFloatUniform("dispersion", dispersion);
            key.setRenderEffect(RenderEffect.createRuntimeShaderEffect(state.shader, "content"));
            state.width = width;
            state.height = height;
            state.x = fx;
            state.y = fy;
            state.strength = k;
            state.dispersion = dispersion;
            key.setTag(TAG_LENS_ACTIVE, Boolean.TRUE);
        } catch (Throwable ignored) {
            lensBroken = true;
            clearPressLens(key);
        }
    }

    static void trackKey(View keyHost) {
        if (keyHost == null) return;
        trackedKeys.put(keyHost, Boolean.TRUE);
    }

    static void stopAllTiltLight(Context context) {
        synchronized (ACTIVE_TILT_ROOTS) {
            ACTIVE_TILT_ROOTS.clear();
        }
        try {
            if (sensorManager == null && context != null) {
                sensorManager = (SensorManager) context.getApplicationContext()
                        .getSystemService(Context.SENSOR_SERVICE);
            }
            if (sensorManager != null && listening) {
                sensorManager.unregisterListener(GRAVITY_LISTENER);
                listening = false;
                lightX = DEFAULT_LIGHT_X;
                lightY = DEFAULT_LIGHT_Y;
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Sensor", "gravity tilt light OFF (window hidden)");
            }
        } catch (Throwable ignored) {
        }
    }

    private static final WeakHashMap<View, Boolean> ACTIVE_TILT_ROOTS =
            new WeakHashMap<>();

    static void setTiltLightActive(Context context, boolean active) {
        setTiltLightActive(null, context, active);
    }

    static void setTiltLightActive(View owner, Context context, boolean active) {
        if (context == null || !isShaderAvailable()) {
            active = false;
        }
        boolean shouldListen;
        synchronized (ACTIVE_TILT_ROOTS) {
            if (owner != null) {
                if (active && owner.isAttachedToWindow() && owner.isShown()
                        && owner.getWindowVisibility() == View.VISIBLE) {
                    ACTIVE_TILT_ROOTS.put(owner, Boolean.TRUE);
                } else {
                    ACTIVE_TILT_ROOTS.remove(owner);
                }
            } else if (!active) {
                ACTIVE_TILT_ROOTS.clear();
            }
            ACTIVE_TILT_ROOTS.keySet().removeIf(
                    v -> v == null || !v.isAttachedToWindow() || !v.isShown()
                            || v.getWindowVisibility() != View.VISIBLE);
            shouldListen = !ACTIVE_TILT_ROOTS.isEmpty() || (owner == null && active);
        }
        try {
            if (sensorManager == null && context != null) {
                sensorManager = (SensorManager) context.getApplicationContext()
                        .getSystemService(Context.SENSOR_SERVICE);
            }
            if (sensorManager == null) return;
            if (shouldListen && !listening) {
                Sensor gravity = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
                if (gravity != null) {
                    listening = sensorManager.registerListener(
                            GRAVITY_LISTENER, gravity, SensorManager.SENSOR_DELAY_NORMAL);
                    if (listening) {
                        dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                                "Sensor", "gravity tilt light ON (SENSOR_DELAY_NORMAL)");
                    }
                }
            } else if (!shouldListen && listening) {
                sensorManager.unregisterListener(GRAVITY_LISTENER);
                listening = false;
                lightX = DEFAULT_LIGHT_X;
                lightY = DEFAULT_LIGHT_Y;
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "Sensor", "gravity tilt light OFF");
            }
        } catch (Throwable ignored) {
        }
    }

    private static final SensorEventListener GRAVITY_LISTENER = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (!listening) return;
            boolean anyRootVisible = false;
            synchronized (ACTIVE_TILT_ROOTS) {
                ACTIVE_TILT_ROOTS.keySet().removeIf(
                        v -> v == null || !v.isAttachedToWindow() || !v.isShown()
                                || v.getWindowVisibility() != View.VISIBLE);
                anyRootVisible = !ACTIVE_TILT_ROOTS.isEmpty();
            }
            if (!anyRootVisible) {
                stopAllTiltLight(null);
                return;
            }
            float gx = -event.values[0] / 9.81f;
            float gy = event.values[1] / 9.81f;
            float nx = 0.78f * lightX + 0.22f * Math.max(-1f, Math.min(1f, gx * 1.5f + 0.2f));
            float ny = 0.78f * lightY + 0.22f * (0.72f + 0.28f * Math.max(-1f, Math.min(1f, gy)));
            float moved = Math.abs(nx - lightX) + Math.abs(ny - lightY);
            lightX = nx;
            lightY = ny;
            long now = SystemClock.uptimeMillis();
            if (moved > 0.045f && now - lastInvalidateMs > 80L) {
                lastInvalidateMs = now;
                for (View view : trackedKeys.keySet()) {
                    if (view != null
                            && view.isAttachedToWindow()
                            && view.isShown()
                            && view.getWindowVisibility() == View.VISIBLE
                            && view.getBackground() instanceof GboardLiquidGlassKeyDrawable) {
                        view.getBackground().invalidateSelf();
                    }
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
}
