package dev.coloros17.gboard.extension.shader;

import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;

import androidx.annotation.RequiresApi;

/**
 * Port of COUI-Kit's CouiSpotlight AGSL fingertip radial spotlight glow.
 * Lazily compiled on first key press and drawn ONLY on active/fading keys (zero idle cost).
 */
public final class CouiSpotlightShader {
    private static final Object LOCK = new Object();
    private static final Paint AGSL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static volatile boolean initAttempted;
    private static volatile Object compiledShader; // RuntimeShader on API 33+

    private static final String SPOTLIGHT_AGSL = ""
            + "uniform float4 uLightPosRadiusInt;\n"
            + "uniform float4 uLightColorAndAmbient;\n"
            + "uniform float2 uDiffuseAndHeight;\n"
            + "float randNoise(float2 p) {\n"
            + "    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);\n"
            + "}\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 lightP = uLightPosRadiusInt.xy;\n"
            + "    float radius = max(uLightPosRadiusInt.z, 1.0);\n"
            + "    float intensity = uLightPosRadiusInt.w;\n"
            + "    float2 delta = fragCoord - lightP;\n"
            + "    float3 L = float3(delta, uDiffuseAndHeight.y);\n"
            + "    float dist = length(L);\n"
            + "    if (dist >= radius) return half4(0.0);\n"
            + "    float diff = max(uDiffuseAndHeight.y / max(dist, 1.0), 0.0);\n"
            + "    float att = 1.0 - smoothstep(0.0, 1.0, dist / radius);\n"
            + "    float3 lit = (uLightColorAndAmbient.w + uDiffuseAndHeight.x * diff) * uLightColorAndAmbient.rgb;\n"
            + "    lit *= att * 1.45 * intensity;\n"
            + "    float n = (randNoise(fragCoord * 0.0025) - 0.5) * 0.03;\n"
            + "    float a = clamp(dot(lit, float3(0.299, 0.587, 0.114)) + n * att * intensity, 0.0, 1.0);\n"
            + "    return half4(clamp(lit, 0.0, 1.0), a);\n"
            + "}\n";

    private CouiSpotlightShader() {
    }

    public static void drawSpotlight(
            Canvas canvas,
            Path clipPath,
            int width,
            int height,
            float hotspotX,
            float hotspotY,
            float progress,
            float radiusPx,
            boolean dark,
            int tintColor) {
        if (progress <= 0.004f || width <= 0 || height <= 0 || radiusPx <= 1f) {
            return;
        }
        int saved = canvas.save();
        try {
            if (clipPath != null) {
                canvas.clipPath(clipPath);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && canvas.isHardwareAccelerated()
                    && drawAgsl(canvas, width, height, hotspotX, hotspotY, progress, radiusPx, dark, tintColor)) {
                return;
            }
            // Software / pre-API 33 fallback radial spotlight
            float alpha = Math.min(1f, progress * (dark ? 0.34f : 0.22f));
            int centerColor = Color.argb(Math.round(alpha * 255f),
                    Color.red(tintColor), Color.green(tintColor), Color.blue(tintColor));
            Paint fallback = new Paint(Paint.ANTI_ALIAS_FLAG);
            fallback.setShader(new RadialGradient(
                    hotspotX, hotspotY, radiusPx,
                    centerColor, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, width, height, fallback);
        } catch (Throwable ignored) {
            // Never crash draw traversal
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static boolean drawAgsl(
            Canvas canvas,
            int width,
            int height,
            float hotspotX,
            float hotspotY,
            float progress,
            float radiusPx,
            boolean dark,
            int tintColor) {
        RuntimeShader shader = obtainShader();
        if (shader == null) return false;
        synchronized (LOCK) {
            float intensity = progress * (dark ? 0.42f : 0.28f);
            shader.setFloatUniform("uLightPosRadiusInt", hotspotX, hotspotY, radiusPx, intensity);
            shader.setFloatUniform("uLightColorAndAmbient",
                    Color.red(tintColor) / 255f,
                    Color.green(tintColor) / 255f,
                    Color.blue(tintColor) / 255f,
                    0.38f);
            shader.setFloatUniform("uDiffuseAndHeight", 0.55f, 160f);
            AGSL_PAINT.setShader(shader);
            AGSL_PAINT.setBlendMode(dark ? BlendMode.PLUS : BlendMode.SRC_OVER);
            canvas.drawRect(0f, 0f, width, height, AGSL_PAINT);
            return true;
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static RuntimeShader obtainShader() {
        if (initAttempted) {
            return (RuntimeShader) compiledShader;
        }
        synchronized (LOCK) {
            if (!initAttempted) {
                try {
                    compiledShader = new RuntimeShader(SPOTLIGHT_AGSL);
                } catch (Throwable ignored) {
                    compiledShader = null;
                } finally {
                    initAttempted = true;
                }
            }
            return (RuntimeShader) compiledShader;
        }
    }
}
