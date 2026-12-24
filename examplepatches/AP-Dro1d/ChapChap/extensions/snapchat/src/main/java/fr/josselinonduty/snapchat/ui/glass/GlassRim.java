package fr.josselinonduty.snapchat.ui.glass;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.util.TypedValue;

/** Refractive rim shader ported from hxreborn/morphe-patches (GPL-3.0). */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
public final class GlassRim {
    private static final float BLOOM_DP = 2f;

    private static final String PROGRAM = GlassShaders.ROUNDED_RECT_FUNCTIONS +
            "uniform float2 size;\n" +
            "uniform float radius;\n" +
            "uniform float width;\n" +
            "uniform float bloom;\n" +
            "uniform float2 light;\n" +
            "uniform float strength;\n" +
            "uniform float shade;\n" +
            "uniform float shadeRadius;\n" +
            "layout(color) uniform half4 stroke;\n" +
            "layout(color) uniform half4 glint;\n" +
            "half4 main(float2 coord) {\n" +
            "    float2 halfSize = size * 0.5;\n" +
            "    float2 point = coord - halfSize;\n" +
            "    float signedDistance = sdRoundedRect(point, halfSize, radius);\n" +
            "    float coverage = clamp(0.5 - signedDistance, 0.0, 1.0);\n" +
            "    float line = smoothstep(-width - 0.5, -width + 0.5, signedDistance);\n" +
            "    float halo = smoothstep(-bloom, 0.0, signedDistance);\n" +
            "    float2 normal = gradRoundedRect(point, halfSize, radius);\n" +
            "    float facing = dot(normal, light);\n" +
            "    float lit = facing * facing;\n" +
            "    float band = max(line, 0.35 * halo * halo);\n" +
            "    half4 edge = half4(stroke.rgb * stroke.a, stroke.a) * half(line);\n" +
            "    edge += half4(glint.rgb * glint.a, glint.a) * half(lit * band);\n" +
            "    edge = clamp(edge * half(strength * coverage), half4(0.0), half4(1.0));\n" +
            "    float lowered = sdRoundedRect(point - float2(0.0, shadeRadius), halfSize, radius);\n" +
            "    float shadow = smoothstep(-shadeRadius, 0.0, lowered) * shade * coverage;\n" +
            "    return half4(edge.rgb, edge.a + half(shadow) * (1.0 - edge.a));\n" +
            "}\n";

    private final RuntimeShader shader;
    private final Paint paint = new Paint();
    private float boundsWidth;
    private float boundsHeight;
    private float radius;
    private float strength;

    private GlassRim(RuntimeShader shader) {
        this.shader = shader;
        this.paint.setShader(shader);
    }

    public static GlassRim create(Context context, float width, int stroke, int glint, float lightX, float lightY) {
        if (!GlassShaders.isSupported()) return null;
        RuntimeShader shader = GlassShaders.compile(PROGRAM);
        if (shader == null) return null;
        shader.setFloatUniform("width", width);
        shader.setFloatUniform("bloom", dpF(context, BLOOM_DP));
        shader.setColorUniform("stroke", stroke);
        shader.setColorUniform("glint", glint);
        shader.setFloatUniform("shade", 0f);
        shader.setFloatUniform("shadeRadius", 1f);
        float length = (float) Math.hypot(lightX, lightY);
        shader.setFloatUniform("light", lightX / length, lightY / length);
        return new GlassRim(shader);
    }

    public void setInnerShadow(float opacity, float radius) {
        this.shader.setFloatUniform("shade", opacity);
        this.shader.setFloatUniform("shadeRadius", Math.max(1f, radius));
    }

    public void draw(Canvas canvas, RectF bounds, float radius, float strength) {
        if (bounds == null || strength <= 0f) return;
        if (bounds.width() != boundsWidth || bounds.height() != boundsHeight) {
            boundsWidth = bounds.width();
            boundsHeight = bounds.height();
            shader.setFloatUniform("size", boundsWidth, boundsHeight);
        }
        if (radius != this.radius) {
            this.radius = radius;
            shader.setFloatUniform("radius", radius);
        }
        if (strength != this.strength) {
            this.strength = strength;
            shader.setFloatUniform("strength", strength);
        }
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.drawRect(0f, 0f, bounds.width(), bounds.height(), paint);
        canvas.restoreToCount(save);
    }

    private static float dpF(Context context, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, context.getResources().getDisplayMetrics());
    }
}
