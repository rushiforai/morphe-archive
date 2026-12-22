package app.frostedglass.extension;

import android.graphics.BitmapShader;
import android.graphics.Color;
import android.graphics.RuntimeShader;
import android.os.Build;

/**
 * Hardware-accelerated AGSL (Android 13+ / API 33+) optical shaders for true iOS 26 Liquid Glass:
 * - G2-continuous squircle Signed Distance Field (SDF) geometry with smooth anti-aliasing
 * - Physical Snell-style curved edge refraction & center droplet lensing
 * - Prismatic RGB chromatic dispersion along curved glass bevels
 * - Physical Schlick's Fresnel reflection with dual-sided tilt-reactive specular rims
 * - Enhanced Rec. 709 color vibrancy boost, convex top meniscus sheen, and touch liquid bloom
 */
final class LiquidGlassShader {

    /**
     * NaN-safe G2-continuous squircle SDF (L4 superellipse corner blend).
     * Avoids pow(0.0, 0.25) inside the flat interior box on mobile GPUs.
     */
    private static final String SQUIRCLE_SDF =
            "float sdSquircle(float2 p, float2 b, float r) {\n"
            + "    float2 d = abs(p) - (b - float2(r));\n"
            + "    float2 q = max(d, float2(0.0));\n"
            + "    float2 q2 = q * q;\n"
            + "    float v = dot(q2, q2);\n"
            + "    float outer = v > 0.0 ? pow(v, 0.25) : 0.0;\n"
            + "    return outer + min(max(d.x, d.y), 0.0) - r;\n"
            + "}\n";

    /**
     * Full refracting Liquid Glass shader sampling the screen-aligned wallpaper refraction map.
     * Supports translucent glassOpacity so floating chrome/dialogs still let scrolling content
     * softly show through while refracting light cleanly at curved edges.
     */
    static final String REFRACT_GLASS_AGSL =
            "uniform shader backdrop;\n"
            + "uniform float2 size;\n"
            + "uniform float2 viewOrigin;\n"
            + "uniform float cornerRadius;\n"
            + "uniform float density;\n"
            + "uniform float refraction;\n"
            + "uniform float dispersion;\n"
            + "uniform float specular;\n"
            + "uniform float glassOpacity;\n"
            + "uniform float4 tintColor;\n"
            + "uniform float2 tilt;\n"
            + "uniform float2 touchPos;\n"
            + "uniform float touchIntensity;\n"
            + "uniform float isDark;\n"
            + "\n"
            + SQUIRCLE_SDF
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 halfSize = max(size * 0.5, float2(1.0));\n"
            + "    float r = clamp(cornerRadius, 0.0, min(halfSize.x, halfSize.y));\n"
            + "    float2 p = fragCoord - halfSize;\n"
            + "    float d = sdSquircle(p, halfSize, r);\n"
            + "    float mask = 1.0 - smoothstep(-0.75, 0.75, d);\n"
            + "    if (mask <= 0.001) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "\n"
            + "    float edgeDist = max(0.0, -d);\n"
            + "    float minDim = min(size.x, size.y);\n"
            + "    float bevelW = clamp(minDim * 0.34, 8.0 * density, 24.0 * density);\n"
            + "    float t = clamp(edgeDist / max(bevelW, 1.0), 0.0, 1.0);\n"
            + "    float invT = max(1.0 - t, 0.0);\n"
            + "    float rimCurve = invT > 0.0 ? pow(invT, 2.2) : 0.0;\n"
            + "\n"
            + "    float2 eps = float2(1.0, 0.0);\n"
            + "    float2 grad = float2(\n"
            + "        sdSquircle(p + eps.xy, halfSize, r) - sdSquircle(p - eps.xy, halfSize, r),\n"
            + "        sdSquircle(p + eps.yx, halfSize, r) - sdSquircle(p - eps.yx, halfSize, r)\n"
            + "    );\n"
            + "    float2 n = grad / max(length(grad), 0.0001);\n"
            + "\n"
            + "    float refractPx = refraction * (17.0 * density);\n"
            + "    float2 normP = p / halfSize;\n"
            + "    float2 bend = n * (rimCurve * refractPx) + normP * (refractPx * 0.10);\n"
            + "    float2 sampleCoord = fragCoord + viewOrigin - bend;\n"
            + "\n"
            + "    float dispPx = dispersion * refraction * (3.8 * density);\n"
            + "    float2 dispOff = n * (rimCurve * dispPx);\n"
            + "    half4 sR = backdrop.eval(sampleCoord + dispOff);\n"
            + "    half4 sG = backdrop.eval(sampleCoord);\n"
            + "    half4 sB = backdrop.eval(sampleCoord - dispOff);\n"
            + "    float3 refracted = float3(sR.r, sG.g, sB.b);\n"
            + "\n"
            + "    // Enhanced iOS-style Rec. 709 vibrancy boost.\n"
            + "    float luma = dot(refracted, float3(0.2126, 0.7152, 0.0722));\n"
            + "    refracted = clamp(mix(float3(luma), refracted, 1.40) + float3(0.03 * (1.0 - isDark)), 0.0, 1.0);\n"
            + "\n"
            + "    // Blend adaptive / material glass body tint.\n"
            + "    float3 glassRgb = mix(refracted, tintColor.rgb, clamp(tintColor.a, 0.0, 0.92));\n"
            + "\n"
            + "    // Convex top meniscus sheen + subtle bottom bounce + inner depth shading.\n"
            + "    float vPos = clamp(fragCoord.y / max(size.y, 1.0), 0.0, 1.0);\n"
            + "    float topMeniscus = pow(max(1.0 - vPos, 0.0), 3.0) * 0.16 * specular;\n"
            + "    float bottomBounce = pow(max(vPos, 0.0), 3.5) * 0.055 * specular;\n"
            + "    float innerDepth = rimCurve * 0.06 * (0.5 + 0.5 * isDark);\n"
            + "    glassRgb = clamp(glassRgb + float3(topMeniscus + bottomBounce) - float3(innerDepth * 0.35), 0.0, 1.0);\n"
            + "\n"
            + "    // Physical Schlick's Fresnel reflection from the 3D curved bevel normal.\n"
            + "    float3 normal3D = normalize(float3(n * rimCurve, max(1.0 - rimCurve * 0.88, 0.12)));\n"
            + "    float NdotV = clamp(normal3D.z, 0.0, 1.0);\n"
            + "    float om = clamp(1.0 - NdotV, 0.0, 1.0);\n"
            + "    float om2 = om * om;\n"
            + "    float fresnel = 0.04 + 0.96 * (om2 * om2 * om);\n"
            + "\n"
            + "    // Dual-sided tilt-reactive Fresnel specular rim.\n"
            + "    float2 rawLight = float2(-0.58 + tilt.x * 0.55, -0.81 + tilt.y * 0.55);\n"
            + "    float2 lightDir = rawLight / max(length(rawLight), 0.0001);\n"
            + "    float primaryDir = pow(max(0.0, dot(n, lightDir)), 1.65);\n"
            + "    float secondaryDir = pow(max(0.0, dot(n, -lightDir)), 2.2) * 0.48;\n"
            + "\n"
            + "    float rimLine = 1.0 - smoothstep(0.0, max(1.45 * density, 1.0), edgeDist);\n"
            + "    float innerRim = pow(max(1.0 - clamp(edgeDist / max(bevelW * 0.52, 1.0), 0.0, 1.0), 0.0), 3.0);\n"
            + "    float fresnelRim = fresnel * (0.22 + 0.65 * primaryDir + 0.30 * secondaryDir);\n"
            + "    float specularRim = (rimLine * (0.16 + 0.72 * primaryDir + 0.38 * secondaryDir)\n"
            + "            + innerRim * (0.04 + 0.22 * primaryDir + 0.10 * secondaryDir)\n"
            + "            + fresnelRim * 0.42) * specular;\n"
            + "\n"
            + "    // Subtle prismatic iridescence along brightest rim edges.\n"
            + "    float3 rimTint = float3(1.0);\n"
            + "    if (dispersion > 0.01) {\n"
            + "        float prism = (rimLine + fresnel * 0.35) * (primaryDir + secondaryDir) * dispersion;\n"
            + "        rimTint = mix(float3(1.0), float3(0.92 + 0.12 * n.x, 0.97, 0.94 - 0.12 * n.y), clamp(prism, 0.0, 0.55));\n"
            + "    }\n"
            + "    glassRgb = clamp(glassRgb + rimTint * specularRim * (0.78 + 0.22 * (1.0 - isDark)), 0.0, 1.0);\n"
            + "\n"
            + "    // Interactive touch liquid bloom.\n"
            + "    float touchGlow = 0.0;\n"
            + "    if (touchIntensity > 0.005) {\n"
            + "        float tDist = length(fragCoord - touchPos);\n"
            + "        float tRadius = max(minDim * 0.65, 30.0 * density);\n"
            + "        touchGlow = exp(-tDist / tRadius) * touchIntensity;\n"
            + "        glassRgb = clamp(glassRgb + float3(0.24 * touchGlow + 0.30 * touchGlow * rimLine), 0.0, 1.0);\n"
            + "    }\n"
            + "\n"
            + "    // Subtle crisp outer hairline so light glass stays defined over bright wallpapers.\n"
            + "    float outerEdge = (1.0 - smoothstep(0.0, max(0.9 * density, 0.75), edgeDist)) * (1.0 - primaryDir) * 0.08 * (1.0 - isDark);\n"
            + "    glassRgb = clamp(glassRgb - float3(outerEdge), 0.0, 1.0);\n"
            + "\n"
            + "    float outAlpha = mask * clamp(glassOpacity + specularRim * 0.72 + touchGlow * 0.25, 0.0, 1.0);\n"
            + "    return half4(glassRgb * outAlpha, outAlpha);\n"
            + "}\n";

    /**
     * Pure translucent Liquid Glass lens shader (no wallpaper sampler).
     * Ideal for Live Compositor Blur mode (Android 12+ SurfaceFlinger blur) and
     * overlay chrome/menus floating over live scrolling content.
     */
    static final String CHROME_GLASS_AGSL =
            "uniform float2 size;\n"
            + "uniform float cornerRadius;\n"
            + "uniform float density;\n"
            + "uniform float dispersion;\n"
            + "uniform float specular;\n"
            + "uniform float4 tintColor;\n"
            + "uniform float2 tilt;\n"
            + "uniform float2 touchPos;\n"
            + "uniform float touchIntensity;\n"
            + "uniform float isDark;\n"
            + "\n"
            + SQUIRCLE_SDF
            + "\n"
            + "half4 main(float2 fragCoord) {\n"
            + "    float2 halfSize = max(size * 0.5, float2(1.0));\n"
            + "    float r = clamp(cornerRadius, 0.0, min(halfSize.x, halfSize.y));\n"
            + "    float2 p = fragCoord - halfSize;\n"
            + "    float d = sdSquircle(p, halfSize, r);\n"
            + "    float mask = 1.0 - smoothstep(-0.75, 0.75, d);\n"
            + "    if (mask <= 0.001) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "\n"
            + "    float edgeDist = max(0.0, -d);\n"
            + "    float minDim = min(size.x, size.y);\n"
            + "    float bevelW = clamp(minDim * 0.32, 8.0 * density, 22.0 * density);\n"
            + "    float t = clamp(edgeDist / max(bevelW, 1.0), 0.0, 1.0);\n"
            + "    float invT = max(1.0 - t, 0.0);\n"
            + "    float rimCurve = invT > 0.0 ? pow(invT, 2.2) : 0.0;\n"
            + "\n"
            + "    float2 eps = float2(1.0, 0.0);\n"
            + "    float2 grad = float2(\n"
            + "        sdSquircle(p + eps.xy, halfSize, r) - sdSquircle(p - eps.xy, halfSize, r),\n"
            + "        sdSquircle(p + eps.yx, halfSize, r) - sdSquircle(p - eps.yx, halfSize, r)\n"
            + "    );\n"
            + "    float2 n = grad / max(length(grad), 0.0001);\n"
            + "\n"
            + "    float vPos = clamp(fragCoord.y / max(size.y, 1.0), 0.0, 1.0);\n"
            + "    float topMeniscus = pow(max(1.0 - vPos, 0.0), 2.8) * 0.20 * specular;\n"
            + "    float bottomBounce = pow(max(vPos, 0.0), 3.4) * 0.07 * specular;\n"
            + "\n"
            + "    // Physical Schlick's Fresnel reflection from the 3D curved bevel normal.\n"
            + "    float3 normal3D = normalize(float3(n * rimCurve, max(1.0 - rimCurve * 0.88, 0.12)));\n"
            + "    float NdotV = clamp(normal3D.z, 0.0, 1.0);\n"
            + "    float om = clamp(1.0 - NdotV, 0.0, 1.0);\n"
            + "    float om2 = om * om;\n"
            + "    float fresnel = 0.04 + 0.96 * (om2 * om2 * om);\n"
            + "\n"
            + "    float2 rawLight = float2(-0.58 + tilt.x * 0.55, -0.81 + tilt.y * 0.55);\n"
            + "    float2 lightDir = rawLight / max(length(rawLight), 0.0001);\n"
            + "    float primaryDir = pow(max(0.0, dot(n, lightDir)), 1.6);\n"
            + "    float secondaryDir = pow(max(0.0, dot(n, -lightDir)), 2.2) * 0.50;\n"
            + "\n"
            + "    float rimLine = 1.0 - smoothstep(0.0, max(1.5 * density, 1.0), edgeDist);\n"
            + "    float innerRim = pow(max(1.0 - clamp(edgeDist / max(bevelW * 0.52, 1.0), 0.0, 1.0), 0.0), 3.0);\n"
            + "    float fresnelRim = fresnel * (0.22 + 0.65 * primaryDir + 0.30 * secondaryDir);\n"
            + "    float lightScale = 0.82 + 0.18 * (1.0 - isDark);\n"
            + "    float specularRim = (rimLine * (0.18 + 0.74 * primaryDir + 0.38 * secondaryDir)\n"
            + "            + innerRim * (0.04 + 0.20 * primaryDir + 0.10 * secondaryDir)\n"
            + "            + fresnelRim * 0.44) * specular * lightScale;\n"
            + "\n"
            + "    float3 rimColor = float3(1.0);\n"
            + "    if (dispersion > 0.01) {\n"
            + "        float prism = (rimLine + fresnel * 0.35) * (primaryDir + secondaryDir) * dispersion;\n"
            + "        rimColor = mix(float3(1.0), float3(0.88 + 0.14 * n.x, 0.96, 0.94 - 0.14 * n.y), clamp(prism, 0.0, 0.6));\n"
            + "    }\n"
            + "\n"
            + "    float touchGlow = 0.0;\n"
            + "    if (touchIntensity > 0.005) {\n"
            + "        float tDist = length(fragCoord - touchPos);\n"
            + "        float tRadius = max(minDim * 0.65, 30.0 * density);\n"
            + "        touchGlow = exp(-tDist / tRadius) * touchIntensity;\n"
            + "    }\n"
            + "\n"
            + "    float bodyA = clamp(tintColor.a, 0.0, 0.85);\n"
            + "    float sheenA = clamp(topMeniscus + bottomBounce + touchGlow * 0.28, 0.0, 0.65);\n"
            + "    float rimA = clamp(specularRim * (0.85 + 0.25 * touchGlow), 0.0, 0.95);\n"
            + "    float outA = mask * clamp(bodyA + sheenA * (1.0 - bodyA * 0.4) + rimA * (1.0 - bodyA * 0.3), 0.0, 0.98);\n"
            + "    if (outA <= 0.001) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "\n"
            + "    float3 premul = tintColor.rgb * bodyA\n"
            + "            + float3(1.0) * sheenA\n"
            + "            + rimColor * rimA;\n"
            + "    float3 finalRgb = clamp(premul / max(outA, 0.001), 0.0, 1.0);\n"
            + "    return half4(finalRgb * outA, outA);\n"
            + "}\n";

    private static volatile int supportState = 0; // 0 = unknown, 1 = supported, -1 = unsupported

    private LiquidGlassShader() {
    }

    static boolean isSupported() {
        if (Build.VERSION.SDK_INT < 33) {
            return false;
        }
        int state = supportState;
        if (state != 0) {
            return state == 1;
        }
        synchronized (LiquidGlassShader.class) {
            if (supportState != 0) {
                return supportState == 1;
            }
            try {
                // Probe compilation of both shaders once on API 33+.
                new RuntimeShader(REFRACT_GLASS_AGSL);
                new RuntimeShader(CHROME_GLASS_AGSL);
                supportState = 1;
            } catch (Throwable ignored) {
                supportState = -1;
            }
            return supportState == 1;
        }
    }

    static Object createRefractShader() {
        if (Build.VERSION.SDK_INT < 33 || !isSupported()) {
            return null;
        }
        try {
            return new RuntimeShader(REFRACT_GLASS_AGSL);
        } catch (Throwable ignored) {
            supportState = -1;
            return null;
        }
    }

    static Object createChromeShader() {
        if (Build.VERSION.SDK_INT < 33 || !isSupported()) {
            return null;
        }
        try {
            return new RuntimeShader(CHROME_GLASS_AGSL);
        } catch (Throwable ignored) {
            supportState = -1;
            return null;
        }
    }

    static boolean bindRefractUniforms(
            Object shaderObj,
            BitmapShader backdropShader,
            float width,
            float height,
            float viewOriginX,
            float viewOriginY,
            float cornerRadius,
            float density,
            float refraction,
            float dispersion,
            float specular,
            float glassOpacity,
            int tintArgb,
            float tiltX,
            float tiltY,
            float touchX,
            float touchY,
            float touchIntensity,
            boolean isDark
    ) {
        if (Build.VERSION.SDK_INT < 33 || !(shaderObj instanceof RuntimeShader) || backdropShader == null) {
            return false;
        }
        try {
            RuntimeShader rs = (RuntimeShader) shaderObj;
            rs.setInputShader("backdrop", backdropShader);
            rs.setFloatUniform("size", width, height);
            rs.setFloatUniform("viewOrigin", viewOriginX, viewOriginY);
            rs.setFloatUniform("cornerRadius", cornerRadius);
            rs.setFloatUniform("density", density);
            rs.setFloatUniform("refraction", refraction);
            rs.setFloatUniform("dispersion", dispersion);
            rs.setFloatUniform("specular", specular);
            rs.setFloatUniform("glassOpacity", glassOpacity);
            rs.setFloatUniform(
                    "tintColor",
                    Color.red(tintArgb) / 255f,
                    Color.green(tintArgb) / 255f,
                    Color.blue(tintArgb) / 255f,
                    Color.alpha(tintArgb) / 255f
            );
            rs.setFloatUniform("tilt", tiltX, tiltY);
            rs.setFloatUniform("touchPos", touchX, touchY);
            rs.setFloatUniform("touchIntensity", touchIntensity);
            rs.setFloatUniform("isDark", isDark ? 1f : 0f);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean bindChromeUniforms(
            Object shaderObj,
            float width,
            float height,
            float cornerRadius,
            float density,
            float dispersion,
            float specular,
            int tintArgb,
            float tiltX,
            float tiltY,
            float touchX,
            float touchY,
            float touchIntensity,
            boolean isDark
    ) {
        if (Build.VERSION.SDK_INT < 33 || !(shaderObj instanceof RuntimeShader)) {
            return false;
        }
        try {
            RuntimeShader rs = (RuntimeShader) shaderObj;
            rs.setFloatUniform("size", width, height);
            rs.setFloatUniform("cornerRadius", cornerRadius);
            rs.setFloatUniform("density", density);
            rs.setFloatUniform("dispersion", dispersion);
            rs.setFloatUniform("specular", specular);
            rs.setFloatUniform(
                    "tintColor",
                    Color.red(tintArgb) / 255f,
                    Color.green(tintArgb) / 255f,
                    Color.blue(tintArgb) / 255f,
                    Color.alpha(tintArgb) / 255f
            );
            rs.setFloatUniform("tilt", tiltX, tiltY);
            rs.setFloatUniform("touchPos", touchX, touchY);
            rs.setFloatUniform("touchIntensity", touchIntensity);
            rs.setFloatUniform("isDark", isDark ? 1f : 0f);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
