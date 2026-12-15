.class public final Lwln;
.super Landroid/graphics/RuntimeShader;
.source "PG"


# static fields
.field public static final a:Ljava/lang/String; = "\n            uniform half2 inResolution;\n\n            uniform float inDotsAlpha;\n            uniform float inDotsMaxRadius;\n            uniform float inDotsMinRadius;\n            uniform float inDotsBlurRadius;\n            layout(color) uniform vec4 inDotsColor;\n            uniform float inDotsGridSize;\n            uniform float inDotsMoveStrength;\n            uniform float inDotsAntiAliasSafeBlurRadius;\n            uniform float inDotsHdrBoost; // copybara: internal\n\n            uniform float inDotsYGradientWeight;\n            uniform float inDotsMaskInnerStrokeWidth;\n            uniform float inDotsMaskOuterStrokeWidth;\n            uniform float inDotsWaveFrequency;\n            uniform float inDotsWaveAmplitude;\n            uniform float inDotsWaveSpeed;\n\n\n            uniform vec2 inDotsMotionNoiseScale;\n            uniform vec3 inDotsMotionNoiseSpeed;\n            uniform vec2 inDotsSizeNoiseScale;\n            uniform float inDotsThresholdMin;\n            uniform float inDotsThresholdMax;\n\n\n            uniform float inDotsNoiseRotationSpeed;\n            uniform float inDotsNoiseSpatialScale;\n            uniform float inDotsNoiseManhattanLimit;\n\n            uniform shader inCachedNoiseTexture;\n            "

.field public static final b:Ljava/lang/String; = "\n            half4 textureColorAtCoordinate(float2 fragCoord) {\n                return inGoogleColorsGradient.eval(fragCoord);\n            }\n\n            float googleColorsEdgeFade(float2 gradientCoord) {\n                float minEdge = min(0.0, inGoogleColorsGradientEdgeFadeDistance);\n                float maxEdge = max(0.0, inGoogleColorsGradientEdgeFadeDistance);\n\n                float alphaStart = smoothstep(\n                    minEdge,\n                    maxEdge,\n                    gradientCoord.x + inGoogleColorsGradientEdgeFadeDistance);\n                float alphaEnd = smoothstep(\n                    maxEdge,\n                    minEdge,\n                    gradientCoord.x - googleColorsGradientSize);\n                return alphaStart * alphaEnd;\n            }\n\n            float googleColorsLoopOffset() {\n                return 0.0;\n            }\n        "

.field public static final c:Ljava/lang/String; = "\n            half4 textureColorAtCoordinate(float2 fragCoord) {\n                return inGoogleColorsGradient.eval(mod(fragCoord, googleColorsGradientSize));\n            }\n\n            float googleColorsEdgeFade(float2 fragCoord) {\n                return 1.0;\n            }\n\n            float googleColorsLoopOffset() {\n                return inTime * inGoogleColorsLoopSpeed * googleColorsGradientSize;\n            }\n        "

.field public static final d:Ljava/lang/String; = "const float gaussianBlurWeightCenter = 0.4;\nconst float gaussianBlurWeightInner = 0.25;\nconst float gaussianBlurWeightOuter = 0.05;\n\nhalf4 googleColorSampleBlurHorizontal(float2 fragCoord, float blurRadius) {\n    half4 color = half4(0.0);\n    color += textureColorAtCoordinate(float2(fragCoord.x - (blurRadius * 0.5), 0)) *\n        gaussianBlurWeightOuter;\n    color += textureColorAtCoordinate(float2(fragCoord.x - (blurRadius * 0.25), 0)) *\n        gaussianBlurWeightInner;\n    color += textureColorAtCoordinate(float2(fragCoord.x, 0)) *\n        gaussianBlurWeightCenter;\n    color += textureColorAtCoordinate(float2(fragCoord.x + (blurRadius * 0.25), 0)) *\n        gaussianBlurWeightInner;\n    color += textureColorAtCoordinate(float2(fragCoord.x + (blurRadius * 0.5), 0)) *\n        gaussianBlurWeightOuter;\n    return color;\n}\n\nfloat googleColorsBlurRadius(float2 fragCoord, vec2 halfSize, vec2 center) {\n    float yFract =\n        smoothstep(center.y - halfSize.y, center.y + halfSize.y, fragCoord.y);\n    return mix(inGoogleColorsBlurRadiusTop, inGoogleColorsBlurRadiusBottom, yFract);\n}\n\n// TODO(b/578075028): replace with library side checks.\nfloat makePercentSafe(float p) {\n    // Keeps percent in 0.0 -> 0.9999 range.\n    return fract(min(p, abs(p - EPS)));\n}"

.field public static final e:Ljava/lang/String; = "\n            float googleColorsBorderStrokeMask(\n                float2 fragCoord,\n                vec2 size,\n                vec2 center,\n                float mainSdf,\n                float blurredSdfMask\n            ) {\n                return 0.0;\n            }\n        "

.field public static final f:Ljava/lang/String; = "half4 calculateDots(half4 inColor, float mainSdf, vec2 fragCoord, vec2 center, float\n    yFract, vec2 pMain, float blurredSdfMask, vec4 dotsColor) {\n\n    // An array of offsets to sample around a tile for the dot generation\n    half2 offsets[5];\n    offsets[0] = half2(0, 0);\n    offsets[1] = half2(1, 0);\n    offsets[2] = half2(- 1, 0);\n    offsets[3] = half2(0, 1);\n    offsets[4] = half2(0, - 1);\n    half4 coloredDots = half4(0);\n\n    float dotAreaMask = calculateDotsMask(fragCoord, yFract, mainSdf, blurredSdfMask,\n        pMain);\n\n    if(dotAreaMask > 0.0) {\n        half2 uv = fragCoord - 0.5 * inResolution.xy;\n        uv = 0.70710678118 * half2(uv.x - uv.y, uv.x + uv.y);\n        half2 p = uv / inDotsGridSize;\n        half2 i = floor(p);\n        half2 f = fract(p);\n\n        half mask = 0.0;\n        half3 finalColor = half3(0.0);\n\n        // We will visit a total of 5 tiles to generate a single dot. This replaces the\n        // nested loops that visited 9 tiles per dot. From a geometric perspective, this\n        // sampling skips the corners of the 3x3 grid that surrounds a tile.\n        for(int k = 0; k < 5; k ++) {\n\n            half2 neighborDir = offsets[k];\n            half2 neighborID = i + neighborDir;\n            half2 cellCenterUV = (vec2(neighborID) + 0.5) * inDotsGridSize;\n\n            vec2 drift = inTime * vec2(inDotsMotionNoiseSpeed.xy);\n\n            vec2 basePos = vec2(cellCenterUV) * inDotsNoiseSpatialScale;\n            vec2 transformedID = rotate2d(PI * sin(inTime * inDotsNoiseRotationSpeed)) *\n                basePos + drift;\n\n            half3 n = value_gradient_noise(transformedID);\n            half noiseVal = n.x;\n            half2 noiseGrad = n.yz;\n\n            half theta = TWO_PI * (noiseVal + inTime * 0.2) * inDotsMotionNoiseSpeed.z;\n            half2 displacement = rotate2d(theta) * (noiseGrad *\n                inDotsMotionNoiseScale);\n\n            half manhattanDist = abs(displacement.x) + abs(displacement.y);\n            displacement = displacement / (1.0 + manhattanDist /\n                inDotsNoiseManhattanLimit);\n\n            half2 circleCenter = neighborDir + displacement * inDotsMoveStrength;\n            half2 relPos = f - (0.5 + circleCenter);\n            half blur = inDotsBlurRadius * noiseVal;\n            float radius = mix(inDotsMinRadius, inDotsMaxRadius, noiseVal);\n            half circle = dots(relPos, radius, blur);\n            if(circle > 0.0) {\n                mask = max(mask, circle);\n            }\n        }\n        half4 coloredDots = mixDotsColor(\n            fragCoord,\n            center,\n            mask,\n            dotAreaMask,\n            inDotsHdrBoost, // copybara: internal\n            dotsColor);\n        return normalBlendPreMulti(inColor, coloredDots * inDotsAlpha);\n    }\n    return inColor;\n}"

.field public static final g:Ljava/lang/String; = "\n            half4 calculateDots(half4 inColor, float mainSdf, vec2 fragCoord, vec2 center, float\n                yFract, vec2 pMain, float blurredSdfMask, vec4 dotsColor) {\n                return inColor;\n            }\n            "


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic constructor <init>(Lwjn;)V
    .locals 31

    move-object/from16 v1, p1

    .line 1
    const-string v2, "config"

    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 2
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v3, "<this>"

    .line 3
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v3, v1, Lwjn;->b:Lwjy;

    const/high16 v5, 0x3f800000    # 1.0f

    if-eqz v3, :cond_0

    iget v7, v3, Lwjy;->e:F

    const/4 v8, 0x0

    goto :goto_0

    :cond_0
    move v7, v5

    const/4 v8, 0x1

    :goto_0
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->d:Lwka;

    if-eqz v7, :cond_1

    iget v7, v7, Lwka;->d:F

    goto :goto_1

    :cond_1
    move v7, v5

    :goto_1
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->e:Lwkd;

    if-eqz v7, :cond_2

    iget v7, v7, Lwkd;->d:F

    goto :goto_2

    :cond_2
    move v7, v5

    :goto_2
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->f:Lwjj;

    if-eqz v7, :cond_3

    iget v7, v7, Lwjj;->l:F

    goto :goto_3

    :cond_3
    move v7, v5

    :goto_3
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->g:Lwjj;

    if-eqz v7, :cond_4

    iget v7, v7, Lwjj;->l:F

    goto :goto_4

    :cond_4
    move v7, v5

    :goto_4
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->h:Lwkb;

    if-eqz v7, :cond_5

    iget v7, v7, Lwkb;->h:F

    goto :goto_5

    :cond_5
    move v7, v5

    :goto_5
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->i:Lwjp;

    if-eqz v7, :cond_6

    iget v7, v7, Lwjp;->c:F

    goto :goto_6

    :cond_6
    move v7, v5

    :goto_6
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    iget-object v7, v1, Lwjn;->j:Lwjl;

    if-eqz v7, :cond_7

    iget v7, v7, Lwjl;->n:F

    goto :goto_7

    :cond_7
    move v7, v5

    :goto_7
    cmpl-float v7, v7, v5

    if-gtz v7, :cond_8

    const/4 v7, 0x0

    goto :goto_8

    :cond_8
    const/4 v7, 0x1

    :goto_8
    iget-object v9, v1, Lwjn;->d:Lwka;

    if-eqz v9, :cond_9

    iget-object v10, v1, Lwjn;->c:Lwjz;

    if-eqz v10, :cond_9

    const/4 v10, 0x1

    goto :goto_9

    :cond_9
    const/4 v10, 0x0

    :goto_9
    iget-object v11, v1, Lwjn;->e:Lwkd;

    if-eqz v11, :cond_a

    iget-object v12, v1, Lwjn;->c:Lwjz;

    if-eqz v12, :cond_a

    const/4 v12, 0x1

    goto :goto_a

    :cond_a
    const/4 v12, 0x0

    .line 4
    :goto_a
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v2, Lwmb;

    const/4 v13, 0x0

    .line 5
    invoke-direct {v2, v13}, Lwmb;-><init>([B)V

    new-instance v14, Ljava/lang/StringBuilder;

    const-string v15, "\n            uniform float inTime;\n            uniform float inCenterX;\n            uniform float inCenterY;\n            uniform float inHeight;\n            uniform float inWidth;\n            uniform vec4 inCornerRadii;\n            uniform float inSpread;\n            uniform float inScrimAlpha;\n            layout(color) uniform vec4 inScrimColor;\n            uniform float inOutlineAlpha;\n            layout(color) uniform vec4 inOutlineColor;\n            uniform float inOutlineStrokeWidth;\n            "

    .line 6
    invoke-direct {v14, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    if-eqz v3, :cond_b

    .line 7
    const-string v15, "\n            uniform float inPanelAlpha;\n            uniform float inPanelTopBlurRadius;\n            uniform float inPanelBottomBlurRadius;\n            uniform float inPanelHdrBoost; // copybara: internal\n            layout(color) uniform vec4 inPanelColor;\n            "

    .line 8
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_b
    iget-object v15, v1, Lwjn;->c:Lwjz;

    if-nez v15, :cond_c

    if-nez v9, :cond_c

    if-nez v11, :cond_c

    move-object v11, v13

    goto :goto_b

    :cond_c
    const-string v13, "\n            uniform int inRadialGradientDirection;\n            uniform float inRadialGradientRatio;\n            uniform float inRadialGradientRadius;\n            layout(color) uniform vec4 inRadialGradientInnerColor;\n            layout(color) uniform vec4 inRadialGradientOuterColor;\n            "

    .line 9
    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :goto_b
    if-eqz v9, :cond_d

    const-string v13, "\n            uniform float inRimLightAlpha;\n            uniform float inRimLightStartBlurRadius;\n            uniform float inRimLightEndBlurRadius;\n            uniform float inRimLightDistortionAmplitude;\n            uniform float inRimLightDistortionFrequency;\n            uniform float inRimLightDistortionSpeed;\n            uniform float inRimLightWidth;\n            uniform float inRimLightHdrBoost; // copybara: internal\n            "

    .line 10
    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_d
    if-eqz v11, :cond_e

    const-string v13, "\n            uniform float inSpotLightAlpha;\n            uniform float inSpotLightTopBlurRadius;\n            uniform float inSpotLightBottomBlurRadius;\n            uniform float inSpotLightHdrBoost; // copybara: internal\n            "

    .line 11
    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_e
    iget-object v13, v1, Lwjn;->f:Lwjj;

    if-eqz v13, :cond_f

    iget-object v5, v13, Lwjj;->a:Ljava/lang/String;

    .line 12
    invoke-static {v5}, Lswn;->n(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v14, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_f
    iget-object v5, v1, Lwjn;->g:Lwjj;

    if-eqz v5, :cond_10

    iget-object v6, v5, Lwjj;->a:Ljava/lang/String;

    .line 13
    invoke-static {v6}, Lswn;->n(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v14, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_10
    iget-object v6, v1, Lwjn;->h:Lwkb;

    if-eqz v6, :cond_11

    const-string v4, "\n            uniform float inRippleLightAlpha;\n            uniform float inRippleLightExpansionSpeed;\n            uniform float inRippleLightFrequency;\n            uniform float inRippleOscillationDistance;\n            uniform float inRippleOscillationSpeed;\n            uniform float inRippleBlurRadius;\n            uniform float inRippleLightHdrBoost; // copybara: internal\n            layout(color) uniform vec4 inRippleColor;\n            "

    .line 14
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v4, 0x0

    goto :goto_c

    :cond_11
    const/4 v4, 0x1

    :goto_c
    move-object/from16 v18, v3

    iget-object v3, v1, Lwjn;->i:Lwjp;

    move/from16 v19, v4

    if-eqz v3, :cond_12

    const-string v4, "\n            uniform shader inGoogleColorsGradient;\n            uniform int inGoogleColorsShowTop;\n            uniform int inGoogleColorsShowBottom;\n            uniform float inGoogleColorsAlphaTop;\n            uniform float inGoogleColorsAlphaBottom;\n            uniform float inGoogleColorsHdrBoost; // copybara: internal\n            uniform float inGoogleColorsGradientEdgeFadeDistance;\n            uniform float inGoogleColorsLoopSpeed;\n            uniform float inGoogleColorsScale;\n            uniform float inGoogleColorsOffsetX;\n            uniform float inGoogleColorsInnerDistanceLeftBottom;\n            uniform float inGoogleColorsInnerDistanceRightBottom;\n            uniform float inGoogleColorsInnerDistanceLeftTop;\n            uniform float inGoogleColorsInnerDistanceRightTop;\n            uniform float inGoogleColorsCurveWidthLeftTop;\n            uniform float inGoogleColorsCurveHeightLeftTop;\n            uniform float inGoogleColorsCurveWidthRightTop;\n            uniform float inGoogleColorsCurveHeightRightTop;\n            uniform float inGoogleColorsCurveWidthLeftBottom;\n            uniform float inGoogleColorsCurveHeightLeftBottom;\n            uniform float inGoogleColorsCurveWidthRightBottom;\n            uniform float inGoogleColorsCurveHeightRightBottom;\n            uniform float inGoogleColorsStrokeWidthLeft;\n            uniform float inGoogleColorsStrokeWidthRight;\n            uniform float inGoogleColorsStrokeYMaxInternalDist;\n            uniform float inGoogleColorsChaserStrokeWidth;\n            uniform float inGoogleColorsChaserOccupancy;\n            uniform float inGoogleColorsChaserStrokeOffset;\n            uniform float inGoogleColorsChaserFeather;\n            uniform float inGoogleColorsChaserStrokeRotationSpeed;\n            uniform float inGoogleColorsOuterDistance;\n            uniform float inGoogleColorsInnerDistance;\n            uniform float inGoogleColorsEdgeCling;\n            uniform float inGoogleColorsBlurRadiusTop;\n            uniform float inGoogleColorsBlurRadiusBottom;\n            uniform float inGoogleColorDisplacementAmount;\n            uniform float inGoogleColorWarpFrequency;\n            uniform float inGoogleColorWarpAmplitude;\n            uniform float inGoogleColorWarpSpeed;\n            uniform float inGoogleColorWaveFrequency;\n            uniform float inGoogleColorWaveAmplitude;\n            uniform float inGoogleColorWaveSpeed;\n\n            const float googleColorsGradientSize = 1000.0;\n            "

    .line 15
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_12
    iget-object v4, v1, Lwjn;->j:Lwjl;

    move-object/from16 v20, v6

    if-eqz v4, :cond_13

    sget-object v6, Lwln;->a:Ljava/lang/String;

    .line 16
    invoke-virtual {v14, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v21, 0x0

    goto :goto_d

    :cond_13
    const/16 v21, 0x1

    :goto_d
    iget-object v6, v1, Lwjn;->k:Lwjx;

    move/from16 v22, v8

    if-eqz v6, :cond_14

    const-string v8, "\n            uniform float inLoaderBackgroundBlurAmount;\n            uniform float inLoaderBackgroundBlurAlpha;\n            uniform float inLoaderPulse;\n            uniform float inLoaderRotation;\n            uniform float inLoaderRotationEnergy;\n            uniform float inLoaderYFloatCubicBezier;\n            uniform float inLoaderYFloatAmount;\n            uniform float inLoaderMorphAmount;\n            uniform float inLoaderExitAnimation;\n            uniform float inLoaderFinalWidth;\n            uniform float inLoaderFinalHeight;\n            "

    .line 17
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_14
    const-string v8, "\n            const float PI = 3.14159265359;\n            const float TWO_PI = 6.28318530718;\n\n            const float EPS = 0.0001;\n\n            // copybara: internal start\n            vec3 applyHdrBoost(vec3 color, float hdrBoost) {\n                return color * hdrBoost;\n            }\n            // copybara: internal end\n\n            vec4 normalBlendPreMulti(vec4 back, vec4 front) {\n                return front + back * (1.0 - front.a);\n            }\n\n            float remap(float value, float inMin, float inMax, float outMin, float outMax) {\n                return outMin + (value - inMin) * (outMax - outMin) / (inMax - inMin);\n            }\n\n            vec3 remapToVec3(float value, float inMin, float inMax, vec3 outMin, vec3 outMax) {\n                return outMin + (value - inMin) * (outMax - outMin) / (inMax - inMin);\n            }\n\n            // Modified blurredPanel to not depend on inPanel* uniforms directly\n            float calculateBlur(float yFract, float topBlur, float bottomBlur) {\n                return mix(topBlur, bottomBlur, yFract);\n            }\n\n            float smoothpeak(float v0, float peak, float v1, float v) {\n                float safe_v0 = min(v0, peak - EPS);\n                float safe_v1 = max(v1, peak + EPS);\n                float rising = smoothstep(safe_v0, peak, v);\n                float falling = 1.0 - smoothstep(peak, safe_v1, v);\n                return mix(rising, falling, step(peak, v));\n            }\n\n            float smoothplateau(float minOuter, float minInner, float maxInner, float maxOuter, float v) {\n                // Replace EPS (0.0001) with 1.0 to guarantee exactly 1px of anti-aliasing\n                // when the inner or outer blur is set to 0.0.\n                const float ANTIALIAS_EPS = 1.0;\n                float safeMinOuter = min(minOuter, minInner - ANTIALIAS_EPS);\n                float safeMaxOuter = max(maxOuter, maxInner + ANTIALIAS_EPS);\n\n                // Fade in from the inner glow boundary to the inner solid boundary\n                float rising = smoothstep(safeMinOuter, minInner, v);\n                // Fade out from the outer solid boundary to the outer glow boundary\n                float falling = 1.0 - smoothstep(maxInner, safeMaxOuter, v);\n\n                return rising * falling;\n            }\n\n            float sdCircle(in vec2 p, in float r) {\n                return length(p) - r;\n            }\n\n            mat2 rotate2d(float angle) {\n                float s = sin(angle);\n                float c = cos(angle);\n                return mat2(c, - s, s, c);\n            }\n\n            float sdBox(in vec2 p, in vec2 b) {\n                vec2 d = abs(p) - b;\n                return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0);\n            }\n\n            float sinWaves(float x) {\n                return sin(x * 2.0) + sin((x + 0.2) * 12.0) * 0.12 + sin((x + 13.0) * 2.555) * 0.28;\n            }\n\n            float rotatingDistortionMask(vec2 p, vec2 center, float amp, float freq, float speed) {\n                float rotationAngle = - inTime * speed;\n                mat2 rotationMatrix = rotate2d(rotationAngle);\n                vec2 rotatedUv = rotationMatrix * p + center;\n\n                float sinX = sinWaves(rotatedUv.x * freq);\n                float sinY = sinWaves(rotatedUv.y * freq);\n\n                float combined = length(vec2(sinX, sinY));\n                float remapped = combined / 1.41421356237;  // sqrt(2.0)\n                return amp * remapped;\n            }\n\n            float yFract(float pY, float sizeY) {\n                return saturate(remap(pY, - sizeY / 2.0, sizeY / 2.0, 0.0, 1.0));\n            }\n            "

    .line 18
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v7, :cond_15

    const-string v8, "\n            vec3 linearToOutputSrgb(vec3 linearPreMultiRGB, float alpha) {\n                if(alpha <= 0.0) return vec3(0.0);\n                vec3 unpremultiplied = linearPreMultiRGB / alpha;\n                vec3 srgb = fromLinearSrgb(unpremultiplied);\n                return srgb * alpha;\n            }\n            "

    .line 19
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_15
    if-eqz v6, :cond_22

    if-eqz v18, :cond_16

    const-string v23, "\n            half4 calculateBackgroundBlur(half4 inColor, float yFract, float mainSdf, vec4\n                panelColor) {\n                float backgroundBlurMask = smoothstep(1 + calculateBlur(yFract,\n                    inLoaderBackgroundBlurAmount, 0), 0, mainSdf) * 0.5;\n                vec3 panelRgb = panelColor.rgb;\n                panelRgb = applyHdrBoost(panelRgb, inPanelHdrBoost); // copybara: internal\n                vec4 coloredPanel = vec4(panelRgb * backgroundBlurMask *\n                    inLoaderBackgroundBlurAlpha, backgroundBlurMask * inLoaderBackgroundBlurAlpha);\n                return normalBlendPreMulti(inColor, coloredPanel * 0.75);\n            }\n            "

    goto :goto_e

    .line 20
    :cond_16
    const-string v23, "\n            half4 calculateBackgroundBlur(half4 inColor, float yFract, float mainSdf, vec4\n                panelColor) {\n                return inColor;\n            }\n            "

    :goto_e
    move-object/from16 v8, v23

    .line 21
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v8, "\n            vec2 calculateRotation(vec2 p) {\n                return inLoaderRotation == 0 ? p : rotate2d(inLoaderRotation) * p;\n            }\n            \n            vec2 calculateRotationEnergy(vec2 p) {\n                return inLoaderRotationEnergy == 0 ? p : rotate2d(inLoaderRotationEnergy) * p;\n            }\n            "

    .line 22
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    new-instance v8, Ljava/lang/StringBuilder;

    .line 23
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    move-object/from16 v23, v9

    iget-object v9, v6, Lwjx;->a:Ljava/util/List;

    .line 24
    invoke-interface {v9}, Ljava/util/Collection;->isEmpty()Z

    move-result v24

    if-nez v24, :cond_20

    move-object/from16 v24, v6

    new-instance v6, Ljava/util/ArrayList;

    move-object/from16 v25, v11

    move-object/from16 v26, v15

    const/16 v11, 0xa

    .line 25
    invoke-static {v9, v11}, Lzws;->aw(Ljava/lang/Iterable;I)I

    move-result v15

    invoke-direct {v6, v15}, Ljava/util/ArrayList;-><init>(I)V

    .line 26
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_f
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_17

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    .line 27
    check-cast v15, Lwkc;

    iget-object v15, v15, Lwkc;->f:Ljava/lang/String;

    .line 28
    invoke-static {v15}, Lswn;->j(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    move-object/from16 v27, v9

    new-instance v9, Lwkc;

    invoke-direct {v9, v15}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 29
    invoke-interface {v6, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    move-object/from16 v9, v27

    goto :goto_f

    :cond_17
    move-object/from16 v27, v9

    .line 30
    sget-object v9, Lwkc;->a:Ljava/lang/String;

    new-instance v11, Lwkc;

    invoke-direct {v11, v9}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 31
    invoke-static {v6, v11}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    move-result-object v9

    .line 32
    invoke-virtual {v2}, Lwmb;->a()Z

    move-result v11

    if-eqz v11, :cond_18

    sget-object v11, Lwkc;->b:Ljava/lang/String;

    new-instance v15, Lwkc;

    invoke-direct {v15, v11}, Lwkc;-><init>(Ljava/lang/String;)V

    invoke-static {v15}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v11

    goto :goto_10

    .line 33
    :cond_18
    sget-object v11, Lacuo;->a:Lacuo;

    .line 34
    :goto_10
    invoke-static {v9, v11}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v9

    new-instance v11, Ljava/util/HashSet;

    .line 35
    invoke-direct {v11}, Ljava/util/HashSet;-><init>()V

    new-instance v15, Ljava/util/ArrayList;

    .line 36
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 37
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :goto_11
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v28

    if-eqz v28, :cond_1a

    move-object/from16 v28, v9

    invoke-interface/range {v28 .. v28}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    .line 38
    move-object v0, v9

    check-cast v0, Lwkc;

    iget-object v0, v0, Lwkc;->f:Ljava/lang/String;

    .line 39
    invoke-static {v0}, Lwkc;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 40
    invoke-virtual {v11, v0}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_19

    .line 41
    invoke-virtual {v15, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_19
    move-object/from16 v9, v28

    goto :goto_11

    .line 42
    :cond_1a
    invoke-interface {v15}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_12
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_1b

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lwkc;

    iget-object v9, v9, Lwkc;->f:Ljava/lang/String;

    .line 43
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_12

    :cond_1b
    const-string v0, "float calculateShape(vec2 p, vec2 size, vec4 cornerRadius) {\n"

    .line 44
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->size()I

    move-result v0

    const/4 v9, 0x2

    if-lt v0, v9, :cond_1f

    const-string v0, "vec2 pRotated = calculateRotation(p);\nfloat mainSdf;\nvec2 finalSize = size;\n"

    .line 46
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    new-instance v0, Ljava/lang/StringBuilder;

    .line 47
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 48
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v9

    const/4 v11, 0x0

    :goto_13
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_1e

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    move-object/from16 v27, v9

    add-int/lit8 v9, v11, 0x1

    if-gez v11, :cond_1c

    invoke-static {}, Lzws;->as()V

    :cond_1c
    check-cast v15, Lwkc;

    iget-object v15, v15, Lwkc;->f:Ljava/lang/String;

    .line 49
    invoke-interface {v6}, Ljava/util/List;->size()I

    move-result v28

    move-object/from16 v29, v15

    rem-int v15, v9, v28

    invoke-interface {v6, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v15

    check-cast v15, Lwkc;

    iget-object v15, v15, Lwkc;->f:Ljava/lang/String;

    move-object/from16 v28, v15

    .line 50
    invoke-static/range {v29 .. v29}, Lwkc;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    move-object/from16 v29, v5

    .line 51
    invoke-static/range {v28 .. v28}, Lwkc;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    move-object/from16 v28, v13

    const-string v13, "(pRotated, size / 2, cornerRadius)"

    invoke-virtual {v5, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    new-instance v13, Ljava/lang/StringBuilder;

    move-object/from16 v30, v4

    const-string v4, "\n                    "

    invoke-direct {v13, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    if-eqz v11, :cond_1d

    const-string v4, "else if"

    goto :goto_14

    .line 52
    :cond_1d
    const-string v4, "if"

    .line 53
    :goto_14
    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "(inLoaderMorphAmount <= "

    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v4, ") {\n                        float t = inLoaderMorphAmount - "

    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v4, ";\n                        float a = "

    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "(pRotated, size / 2, cornerRadius);\n                        // mix() but with 3 shapes; intermediate rounded shape used to make morphing\n                        // smoother\n                        float b = sdRoundedBox(p, finalSize / 2, vec4(finalSize.y / 3));\n                        float c = "

    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, ";\n                        mainSdf = (a * (1 - t) * (1 - t) + b * 2 * (1 - t) * t + c * t * t);\n                    }\n                    "

    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 54
    invoke-static {v4}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v11, 0xa

    invoke-virtual {v0, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move v11, v9

    move-object/from16 v9, v27

    move-object/from16 v13, v28

    move-object/from16 v5, v29

    move-object/from16 v4, v30

    goto/16 :goto_13

    :cond_1e
    move-object/from16 v30, v4

    move-object/from16 v29, v5

    move-object/from16 v28, v13

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 55
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\nreturn mainSdf;\n}\n"

    .line 56
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v0, 0x0

    goto :goto_15

    :cond_1f
    move-object/from16 v30, v4

    move-object/from16 v29, v5

    move-object/from16 v28, v13

    const/4 v0, 0x0

    .line 57
    invoke-interface {v6, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lwkc;

    iget-object v4, v4, Lwkc;->f:Ljava/lang/String;

    invoke-static {v4}, Lwkc;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "return "

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "(calculateRotation(p), size / 2.0, cornerRadius);\n}"

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v11, 0xa

    invoke-virtual {v8, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    :goto_15
    invoke-virtual {v2}, Lwmb;->a()Z

    move-result v4

    if-eqz v4, :cond_21

    sget-object v4, Lwkc;->b:Ljava/lang/String;

    .line 59
    invoke-static {v4}, Lwkc;->a(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "\n                        float calculateSmoothShape(vec2 p, vec2 size, vec4 cornerRadius) {\n                            return "

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "(calculateRotation(p), size / 2.0, cornerRadius);\n                        }\n                        "

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 60
    invoke-static {v4}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v11, 0xa

    invoke-virtual {v8, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_16

    :cond_20
    move-object/from16 v30, v4

    move-object/from16 v29, v5

    move-object/from16 v24, v6

    move-object/from16 v25, v11

    move-object/from16 v28, v13

    move-object/from16 v26, v15

    const/4 v0, 0x0

    .line 61
    iget-object v4, v1, Lwjn;->a:Lwjw;

    iget-object v4, v4, Lwjw;->k:Ljava/lang/String;

    .line 62
    invoke-static {v4, v2}, Lswn;->m(Ljava/lang/String;Lwmb;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    :cond_21
    :goto_16
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 64
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n            half4 calculateReveal(half4 finalColor, vec2 fragCoord) {\n                return finalColor;\n            }\n            \n            float calculatePulse() {\n                return inLoaderPulse;\n            }\n            \n            float calculateYFloat() {\n                return inLoaderExitAnimation > 0 ? 0 : inLoaderYFloatCubicBezier *\n                    inLoaderYFloatAmount;\n            }\n            \n            float calculateYFractEnergy(vec2 p, float sizeY) {\n                vec2 pEnergyRotated = calculateRotationEnergy(p);\n                return yFract(pEnergyRotated.y, sizeY);\n            }\n            "

    .line 65
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_17

    :cond_22
    move-object/from16 v30, v4

    move-object/from16 v29, v5

    move-object/from16 v24, v6

    move-object/from16 v23, v9

    move-object/from16 v25, v11

    move-object/from16 v28, v13

    move-object/from16 v26, v15

    const/4 v0, 0x0

    .line 66
    const-string v4, "\n            vec2 calculateRotation(vec2 p) {\n                return p;\n            }\n            \n            vec2 calculateRotationEnergy(vec2 p) {\n                return p;\n            }\n            "

    .line 67
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object v4, v1, Lwjn;->a:Lwjw;

    iget-object v4, v4, Lwjw;->k:Ljava/lang/String;

    .line 68
    invoke-static {v4, v2}, Lswn;->m(Ljava/lang/String;Lwmb;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n            float calculateYFloat() {\n                return 0;\n            }\n            \n            float calculatePulse() {\n                return 1;\n            }\n            \n            half4 calculateBackgroundBlur(half4 inColor, float yFract, float mainSdf, vec4\n                panelColor) {\n                return inColor;\n            }\n            \n            half4 calculateReveal(half4 finalColor, vec2 fragCoord) {\n                return finalColor;\n            }\n            \n            float calculateYFractEnergy(vec2 p, float sizeY) {\n                return yFract(p.y, sizeY);\n            }\n            "

    .line 69
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :goto_17
    if-eqz v18, :cond_23

    .line 70
    const-string v4, "\n            half4 calculatePanel(half4 inColor, float blurredSdfMask, float yFract, float mainSdf,\n                vec4 panelColor) {\n                // background blur depends on panel\n                float panelMask = blurredSdfMask * inPanelAlpha;\n                half4 colorWithBackgroundBlur = calculateBackgroundBlur(inColor, yFract, mainSdf,\n                    panelColor) *\n                    inPanelAlpha;\n                vec3 panelRgb = panelColor.rgb;\n                panelRgb = applyHdrBoost(panelRgb, inPanelHdrBoost); // copybara: internal\n                vec4 coloredPanel = vec4(panelRgb * blurredSdfMask, blurredSdfMask);\n                return normalBlendPreMulti(colorWithBackgroundBlur, coloredPanel * inPanelAlpha);\n            }\n            \n            half calculatePanelBlurRadius(float yFract) {\n                return calculateBlur(yFract, inPanelTopBlurRadius * calculatePulse(),\n                    inPanelBottomBlurRadius);\n            }\n            "

    goto :goto_18

    .line 71
    :cond_23
    const-string v4, "\n            half4 calculatePanel(half4 inColor, float blurredSdfMask, float yFract, float mainSdf,\n                vec4 panelColor) {\n                return inColor;\n            }\n            \n            half calculatePanelBlurRadius(float yFract) {\n                return 0;\n            }\n            "

    .line 72
    :goto_18
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-nez v23, :cond_24

    if-nez v25, :cond_24

    .line 73
    const-string v4, "\n            vec4 calculateGradientColor(vec2 size, vec2 center, vec2 fragCoord, float yFract, vec4\n                innerColor, vec4 outerColor) {\n                return vec4(1);\n            }\n\n            "

    goto :goto_19

    .line 74
    :cond_24
    const-string v4, "\n            vec4 calculateGradientColor(vec2 size, vec2 center, vec2 fragCoord, float yFract, vec4\n                innerColor, vec4 outerColor) {\n                float radialGradientDirection = float(inRadialGradientDirection);\n                vec2 radialGradientCenter = center + vec2(0.0, radialGradientDirection * size.y /\n                    2.0);\n                float radialGradientMask;\n                if(radialGradientDirection != 0) {\n                    float radialGradientCircle = sdCircle(((fragCoord - radialGradientCenter) *\n                        vec2(inRadialGradientRatio, 1.0)), inRadialGradientRadius);\n                    radialGradientMask = saturate(smoothstep(1.0, - inRadialGradientRadius,\n                        radialGradientCircle));\n                } else {\n                    // rotating radial gradient\n                    radialGradientMask = 1 - smoothstep(0, inRadialGradientRadius, yFract * size.y);\n                }\n                return vec4(remapToVec3(radialGradientMask, 1.0, 0.0,\n                    innerColor.rgb,\n                    outerColor.rgb), 1.0) *\n                    radialGradientMask;\n            }\n\n            "

    .line 75
    :goto_19
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v20, :cond_25

    const-string v4, "\n            half4 calculateRippleLight(half4 inColor, float ripple, float blurredSdfMask, vec4\n                rippleColor) {\n                float rippleMask = ripple * blurredSdfMask * inRippleLightAlpha;\n                vec3 rippleRgb = rippleColor.rgb;\n                rippleRgb = applyHdrBoost(rippleRgb, inRippleLightHdrBoost); // copybara: internal\n                vec4 rippleLight = vec4(rippleRgb, rippleColor.a) * ripple * blurredSdfMask;\n                return normalBlendPreMulti(inColor, rippleLight * inRippleLightAlpha);\n            }\n            \n            half calculaterRippleBlurRadius(vec2 center, vec2 fragCoord, out float ripple) {\n                vec2 rippleCenter = center + vec2(sin(inTime * inRippleOscillationSpeed), 0.0) *\n                    inRippleOscillationDistance;\n                float rippleDistance = length(fragCoord - rippleCenter);\n                ripple = sin(rippleDistance * inRippleLightFrequency - inTime *\n                    inRippleLightExpansionSpeed);\n                ripple = remap(ripple, - 1.0, 1.0, 0.0, 1.0);\n                return ripple * inRippleBlurRadius;\n            }\n            "

    goto :goto_1a

    .line 76
    :cond_25
    const-string v4, "\n            half4 calculateRippleLight(half4 inColor, float ripple, float blurredSdfMask, vec4\n                rippleColor) {\n                return inColor;\n            }\n            \n            half calculaterRippleBlurRadius(vec2 center, vec2 fragCoord, out float ripple) {\n                ripple = 1;\n                return 0;\n            }\n            "

    .line 77
    :goto_1a
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/4 v4, 0x1

    if-eq v4, v10, :cond_26

    const-string v5, "\n            half4 calculateRimLight(half4 inColor, float mainSdf, vec2 fragCoord, vec2 center, vec2\n                size, vec4 cornerRadius, vec2 p, vec4 radialGradientColor, float blurredSdfMask) {\n                return inColor;\n            }\n            "

    goto :goto_1b

    .line 78
    :cond_26
    const-string v5, "\n            half4 calculateRimLight(half4 inColor, float mainSdf, vec2 fragCoord, vec2 center, vec2\n                size, vec4 cornerRadius, vec2 p, vec4 radialGradientColor, float blurredSdfMask) {\n                float radialGradientDirection = float(inRadialGradientDirection);\n                vec4 rimLight = half4(0);\n                float distortionMask = rotatingDistortionMask(p, center,\n                    inRimLightDistortionAmplitude,\n                    inRimLightDistortionFrequency, inRimLightDistortionSpeed);\n                vec2 rimInnerPanelSize = size + vec2(- inRimLightWidth, inRimLightWidth);\n\n                vec2 rimInnerPanelCenter = center + vec2(0.0, - radialGradientDirection *\n                    inRimLightWidth *\n                    3.0 / 4.0);\n                vec2 rimInnerPanelP = fragCoord - rimInnerPanelCenter;\n                float rimInnerPanel = calculateShape(rimInnerPanelP, rimInnerPanelSize,\n                    cornerRadius);\n                vec2 rimOuterPanelCenter = center + vec2(0.0, radialGradientDirection *\n                    inRimLightWidth /\n                    4.0);\n                vec2 rimOuterPanelP = fragCoord - rimOuterPanelCenter;\n                float rimOuterPanel = calculateShape(rimOuterPanelP, size, cornerRadius);\n                float rimYFract = saturate(remap(p.y, - size.y / 2.0 * radialGradientDirection,\n                    size.y / 2.0\n                    * radialGradientDirection, 0.0, 1.0));\n                float rimPanelBlur = calculateBlur(rimYFract, inRimLightStartBlurRadius,\n                    inRimLightEndBlurRadius);\n                float blurredRimInnerPanel = smoothstep(1.0 + rimPanelBlur, - 1.0 - rimPanelBlur,\n                    rimInnerPanel + distortionMask);\n                float blurredRimOuterPanel = smoothstep(1.0 + rimPanelBlur, - 1.0 - rimPanelBlur,\n                    rimOuterPanel);\n                float rimLightMask = blurredRimOuterPanel - blurredRimInnerPanel;\n                vec3 rimRgb = radialGradientColor.rgb;\n                rimRgb = applyHdrBoost(rimRgb, inRimLightHdrBoost); // copybara: internal\n                rimLight = vec4(rimRgb, radialGradientColor.a) *\n                    rimLightMask * blurredSdfMask;\n                return normalBlendPreMulti(inColor, rimLight * inRimLightAlpha);\n            }\n            "

    .line 79
    :goto_1b
    invoke-virtual {v14, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eq v4, v12, :cond_27

    const-string v4, "\n            half4 calculateSpotLight(half4 inColor, float mainSdf, float yFract, vec4\n                radialGradientColor, float blurredSdfMask) {\n                return inColor;\n            }\n            "

    goto :goto_1c

    .line 80
    :cond_27
    const-string v4, "\n            half4 calculateSpotLight(half4 inColor, float mainSdf, float yFract, vec4\n                radialGradientColor, float blurredSdfMask) {\n                vec4 spotLight = half4(0);\n                float spotBlur = calculateBlur(yFract, inSpotLightTopBlurRadius,\n                    inSpotLightBottomBlurRadius);\n                float spotLightMask = smoothstep(1.0 + spotBlur, - 1.0 - spotBlur, mainSdf);\n                vec3 spotRgb = radialGradientColor.rgb;\n                spotRgb = applyHdrBoost(spotRgb, inSpotLightHdrBoost); // copybara: internal\n                spotLight = vec4(spotRgb, radialGradientColor.a) *\n                    spotLightMask * blurredSdfMask * calculatePulse();\n                return normalBlendPreMulti(inColor, spotLight * inSpotLightAlpha);\n            }\n            "

    .line 81
    :goto_1c
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-nez v28, :cond_28

    if-eqz v29, :cond_29

    :cond_28
    const-string v4, "\n            \n            float borderLightMask(\n                float mainSdf,\n                vec2 center,\n                float yFract,\n                vec2 p,\n                float borderBlur,\n                float topIntensity,\n                float bottomIntensity,\n                float strokeWidth,\n                float speed,\n                float freq,\n                float amp\n            ) {\n                float distortionOffset = rotatingDistortionMask(p, center, amp, freq, speed);\n                float borderIntensity = calculateBlur(yFract, topIntensity, bottomIntensity);\n                float internalDistance = borderBlur + strokeWidth / 2.0 + distortionOffset;\n                float centerDistance = 0.0;\n                float externalDistance = borderBlur + strokeWidth / 2.0;\n                float borderSdf = smoothpeak(- internalDistance, centerDistance, externalDistance,\n                    mainSdf);\n                return borderSdf * borderIntensity;\n            }\n            \n\n            half4 calculateBorderLight(\n                half4 inColor,\n                float mainSdf,\n                vec2 center,\n                float yFract,\n                vec2 p,\n                float blurredSdfMask,\n                float alpha,\n                float topBlur,\n                float bottomBlur,\n                float topIntensity,\n                float bottomIntensity,\n                float strokeWidth,\n                float speed,\n                float freq,\n                float amp,\n                vec4 color\n                ,float hdrBoost // copybara: internal\n                ) {\n                vec4 borderLight = half4(0);\n                float borderBlur = calculateBlur(yFract, topBlur, bottomBlur);\n                float borderMask = borderLightMask(mainSdf, center, yFract, p, borderBlur,\n                    topIntensity, bottomIntensity, strokeWidth, speed, freq, amp);\n                float totalBorderMask = borderMask * blurredSdfMask * alpha;\n                vec3 borderRgb = color.rgb;\n                borderRgb = applyHdrBoost(borderRgb, hdrBoost); // copybara: internal\n                borderLight = vec4(borderRgb, color.a) * borderMask * blurredSdfMask;\n                return normalBlendPreMulti(inColor, borderLight * alpha);\n            }\n            "

    .line 82
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_29
    if-eqz v3, :cond_2e

    const/4 v4, 0x1

    if-eqz v24, :cond_2b

    if-eq v4, v7, :cond_2a

    const-string v4, "colorSample.rgb"

    goto :goto_1d

    .line 83
    :cond_2a
    const-string v4, "toLinearSrgb(colorSample.rgb)"

    .line 84
    :goto_1d
    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "\n            half4 calculateGoogleColors(\n                half4 inColor,\n                float mainSdf,\n                vec2 pRotatedEnergy,\n                float2 fragCoord,\n                vec2 center,\n                vec2 size,\n                vec4 cornerRadii,\n                float yFractEnergy,\n                float blurredSdfMask\n                ) {\n                float2 halfSize = size * 0.5;\n                float2 ovalDist = distance(fragCoord, center) - (halfSize);\n                float clingSdf = mix(min(ovalDist.x, ovalDist.y), mainSdf, inGoogleColorsEdgeCling);\n                float limitedInnerDistance = min(\n                    inGoogleColorsInnerDistance, max(halfSize.x, halfSize.y));\n                float googleColorsMask =\n                    smoothstep(inGoogleColorsOuterDistance, 0.0, mainSdf) *\n                    smoothstep(-limitedInnerDistance, 0.0, clingSdf);\n                if(googleColorsMask > 0.0) {\n                    float2 uv = (pRotatedEnergy + halfSize) / size;\n                    float t = (uv.x + uv.y) * 0.5;\n\n                    // Zero-centered domain warping: symmetric around origin with zero DC bias\n                    // across left/right\n                    float2 pNorm = pRotatedEnergy / size;\n                    float warp = inGoogleColorWarpAmplitude * sin(pNorm.y *\n                        inGoogleColorWarpFrequency - inTime * inGoogleColorWarpSpeed);\n                    float turbulenceNoise = inGoogleColorWaveAmplitude * sin(pNorm.x *\n                        inGoogleColorWaveFrequency + warp + inTime * inGoogleColorWaveSpeed);\n                    float turbulence = turbulenceNoise * inGoogleColorDisplacementAmount;\n\n                    // Perimeter length and X offset fraction\n                    float perimeter = PI * (halfSize.x + halfSize.y);\n                    float offsetPercent = inGoogleColorsOffsetX / perimeter;\n                    float tOscillation = ((t - 0.5) * size.x) / perimeter;\n\n                    // Compute angle from pRotatedEnergy so it spins smoothly with the loader\n                    float angle = atan(pRotatedEnergy.x, -pRotatedEnergy.y);\n                    float basePercent = fract(\n                        (angle + PI) / TWO_PI + tOscillation + turbulence + offsetPercent);\n\n                    vec2 scale = (googleColorsGradientSize / size) / inGoogleColorsScale;\n                    float p = basePercent * scale.x;\n                    float2 offsetCoord = float2(1000.0, 0.0) * p + googleColorsLoopOffset();\n\n                    float distFract = smoothstep(-limitedInnerDistance,\n                        inGoogleColorsOuterDistance,\n                        clingSdf);\n\n                    // Sample the Google color colors with blur\n                    float blurRadius = mix(inGoogleColorsBlurRadiusBottom,\n                        inGoogleColorsBlurRadiusTop, distFract);\n                    half4 colorSample = googleColorSampleBlurHorizontal(offsetCoord,\n                        blurRadius);\n\n                    float occupancy = makePercentSafe(inGoogleColorsChaserOccupancy);\n                    float shiftedP = 1.0 - basePercent;\n                    float feather = max(min(inGoogleColorsChaserFeather, occupancy * 0.5), EPS);\n                    float occupancyMask =\n                        smoothstep(0.0, feather, shiftedP) *\n                        (1.0 - smoothstep(occupancy - feather, occupancy, shiftedP));\n\n                    half3 googleColorsRgb = "

    .line 85
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, ";\n                    // copybara: internal start\n                    googleColorsRgb = applyHdrBoost(googleColorsRgb, inGoogleColorsHdrBoost);\n                    // copybara: internal end\n\n                    float finalAlpha =\n                        mix(inGoogleColorsAlphaBottom, inGoogleColorsAlphaTop, distFract) *\n                        colorSample.a *\n                        occupancyMask *\n                        googleColorsMask;\n                    half4 gradientColor = half4(googleColorsRgb * finalAlpha, finalAlpha);\n\n                    return normalBlendPreMulti(inColor, gradientColor);\n                }\n                return inColor;\n            }\n            "

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    goto :goto_1f

    :cond_2b
    if-eq v4, v7, :cond_2c

    .line 86
    const-string v4, "sampleColor.rgb"

    goto :goto_1e

    .line 87
    :cond_2c
    const-string v4, "toLinearSrgb(sampleColor.rgb)"

    .line 88
    :goto_1e
    sget-object v5, Lwln;->e:Ljava/lang/String;

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v8, "\n            "

    .line 89
    invoke-direct {v6, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v5, "\n\n            float googleColorsWedgeSdf(\n                float2 fragCoord,\n                vec2 size,\n                vec2 center,\n                float mainSdf,\n                float innerLeftDist,\n                float innerRightDist,\n                float curveWidthLeft,\n                float curveHeightLeft,\n                float curveWidthRight,\n                float curveHeightRight\n            ) {\n                float2 halfSize = size * 0.5;\n                float shapeLeft = center.x - halfSize.x;\n                float shapeRight = center.x + halfSize.x;\n                float shapeBottom = center.y + halfSize.y;\n\n                float slope = (innerLeftDist - innerRightDist) / size.x;\n                float yOffset = shapeBottom - innerLeftDist;\n                float wedgeBottom = shapeBottom + inGoogleColorsOuterDistance;\n\n                float curveLeft = clamp(1.0 - ((fragCoord.x - shapeLeft) / max(curveWidthLeft, EPS)), 0.0, 1.0);\n                float curveLeftOffset = curveHeightLeft * curveLeft * curveLeft;\n                float curveRight = clamp(1.0 + ((fragCoord.x - shapeRight) / max(curveWidthRight, EPS)), 0.0, 1.0);\n                float curveRightOffset = curveHeightRight * curveRight * curveRight;\n                float wedgeTop = min(((fragCoord.x - shapeLeft) * slope) + yOffset - curveLeftOffset - curveRightOffset, wedgeBottom);\n\n                float distVertical = max(wedgeTop - fragCoord.y, fragCoord.y - wedgeBottom);\n                float distHorizontal = mainSdf - inGoogleColorsOuterDistance;\n                return max(distVertical, distHorizontal);\n            }\n\n            float googleColorsWedgesMask(\n                float2 fragCoord,\n                vec2 size,\n                vec2 center,\n                float mainSdf,\n                float blurredSdfMask,\n                float blurRadius\n            ) {\n                float2 halfSize = size * 0.5;\n                float alphaFractBottom =\n                    smoothstep(center.y - halfSize.y, center.y + halfSize.y, fragCoord.y);\n                float alphaFractTop =\n                    smoothstep(center.y + halfSize.y, center.y - halfSize.y, fragCoord.y);\n\n                float wedgeBottomSdf =\n                    googleColorsWedgeSdf(\n                        fragCoord,\n                        size,\n                        center,\n                        mainSdf,\n                        inGoogleColorsInnerDistanceLeftBottom,\n                        inGoogleColorsInnerDistanceRightBottom,\n                        inGoogleColorsCurveWidthLeftBottom,\n                        inGoogleColorsCurveHeightLeftBottom,\n                        inGoogleColorsCurveWidthRightBottom,\n                        inGoogleColorsCurveHeightRightBottom\n                    );\n                float wedgeBottomMask =\n                    smoothstep(blurRadius + 1.0, - blurRadius - 1.0, wedgeBottomSdf) *\n                    alphaFractBottom *\n                    inGoogleColorsAlphaBottom *\n                    blurredSdfMask *\n                    float(inGoogleColorsShowBottom);\n\n                float2 flippedCoord = vec2(fragCoord.x, 2.0 * center.y - fragCoord.y);\n                float wedgeTopSdf =\n                    googleColorsWedgeSdf(\n                        flippedCoord,\n                        size,\n                        center,\n                        mainSdf,\n                        inGoogleColorsInnerDistanceLeftTop,\n                        inGoogleColorsInnerDistanceRightTop,\n                        inGoogleColorsCurveWidthLeftTop,\n                        inGoogleColorsCurveHeightLeftTop,\n                        inGoogleColorsCurveWidthRightTop,\n                        inGoogleColorsCurveHeightRightTop\n                    );\n                float wedgeTopMask =\n                    smoothstep(blurRadius + 1.0, - blurRadius - 1.0, wedgeTopSdf) *\n                    alphaFractTop *\n                    inGoogleColorsAlphaTop *\n                    blurredSdfMask *\n                    float(inGoogleColorsShowTop);\n\n                return min(1.0, wedgeBottomMask + wedgeTopMask);\n            }\n\n            half4 calculateGoogleColors(\n                half4 inColor,\n                float mainSdf,\n                vec2 pRotatedEnergy,\n                float2 fragCoord,\n                vec2 center,\n                vec2 size,\n                vec4 cornerRadii,\n                float yFractEnergy,\n                float blurredSdfMask\n            ) {\n                vec2 scale = (googleColorsGradientSize / size) / inGoogleColorsScale;\n                float2 halfSize = size * 0.5;\n                vec2 offsetCoord = (fragCoord - (center - halfSize) - float2(inGoogleColorsOffsetX,\n                    0.0)) * scale + googleColorsLoopOffset();\n\n                float blurRadius = googleColorsBlurRadius(fragCoord, halfSize, center);\n                vec4 sampleColor =\n                    googleColorSampleBlurHorizontal(offsetCoord, blurRadius);\n                float edgeFade = googleColorsEdgeFade(offsetCoord);\n                vec3 googleColorsRgb = "

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, ";\n                // copybara: internal start\n                googleColorsRgb = applyHdrBoost(googleColorsRgb, inGoogleColorsHdrBoost);\n                // copybara: internal end\n                vec4 gradientColor = vec4(googleColorsRgb, sampleColor.a) * edgeFade;\n\n                float wedgesMask =\n                    googleColorsWedgesMask(\n                        fragCoord,\n                        size,\n                        center,\n                        mainSdf,\n                        blurredSdfMask,\n                        blurRadius\n                    );\n                float borderStrokeMask =\n                    googleColorsBorderStrokeMask(\n                        fragCoord,\n                        size,\n                        center,\n                        mainSdf,\n                        blurredSdfMask\n                    );\n\n                half4 finalGoogleColors = inColor;\n                finalGoogleColors = normalBlendPreMulti(finalGoogleColors,\n                    gradientColor * borderStrokeMask);\n                finalGoogleColors = normalBlendPreMulti(finalGoogleColors,\n                    gradientColor * wedgesMask);\n                return finalGoogleColors;\n            }\n            "

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 90
    invoke-static {v4}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 91
    :goto_1f
    iget-boolean v5, v3, Lwjp;->e:Z

    if-eqz v5, :cond_2d

    sget-object v5, Lwln;->c:Ljava/lang/String;

    goto :goto_20

    .line 92
    :cond_2d
    sget-object v5, Lwln;->b:Ljava/lang/String;

    .line 93
    :goto_20
    sget-object v6, Lwln;->d:Ljava/lang/String;

    new-instance v8, Ljava/lang/StringBuilder;

    .line 94
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    goto :goto_21

    .line 95
    :cond_2e
    const-string v4, "\n            half4 calculateGoogleColors(\n                half4 inColor,\n                float mainSdf,\n                vec2 pRotatedEnergy,\n                float2 fragCoord,\n                vec2 center,\n                vec2 size,\n                vec4 cornerRadii,\n                float yFractEnergy,\n                float blurredSdfMask\n                ) {\n                return inColor;\n            }\n            "

    .line 96
    :goto_21
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v30, :cond_30

    move-object/from16 v4, v30

    iget-object v4, v4, Lwjl;->b:Ljava/lang/String;

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "\n            float dotsMask(float blurredSdfMask, vec2 p) {\n                "

    .line 97
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n            }\n        "

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 98
    invoke-static {v4}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 99
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n            float calculateDotsMask(vec2 fragCoord, float yFract, float mainSdf, float\n                blurredSdfMask, vec2 pMain) {\n                float sinX = inDotsWaveAmplitude * sinWaves((fragCoord.x + inTime * inDotsWaveSpeed)\n                    *\n                    inDotsWaveFrequency);\n                float dotsMask =\n                    dotsMask(blurredSdfMask, pMain);\n                // TODO(b/481599215): Refine dotAreaMask\n                return clamp(1.0 - max(0.0, inDotsYGradientWeight) +\n                    inDotsYGradientWeight * yFract, 0.0, 1.0) *\n                    smoothpeak(- inDotsMaskInnerStrokeWidth - sinX, 0.0,\n                    inDotsMaskOuterStrokeWidth, mainSdf) * dotsMask;\n            }\n            \n            float dots(vec2 p, float r, float blur) {\n                float dot = sdBox(p, vec2(r));\n                float safeBlur = max(blur, EPS);\n                return 1.0 - smoothstep(- safeBlur, safeBlur, dot);\n            }\n            "

    .line 100
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v20, :cond_2f

    const-string v4, "\n            half4 mixDotsColor(\n                vec2 fragCoord,\n                vec2 center,\n                float mask,\n                float dotAreaMask,\n                float layerHdr, // copybara: internal\n                vec4 dotsColor\n            ) {\n                float rippleMix = remap(sin(length(fragCoord - (center + vec2(sin(inTime *\n                    inRippleOscillationSpeed), 0.0) * inRippleOscillationDistance)) *\n                    inRippleLightFrequency\n                    - inTime * inRippleLightExpansionSpeed), - 1.0, 1.0, 0.0, 1.0);\n                vec3 dotsRgb = dotsColor.rgb;\n                dotsRgb = applyHdrBoost(dotsRgb, layerHdr); // copybara: internal\n                return mask * dotAreaMask * half4(dotsRgb, dotsColor.a) * mix(1.0, rippleMix,\n                    inRippleLightAlpha);\n            }\n\n            "

    goto :goto_22

    .line 101
    :cond_2f
    const-string v4, "\n            half4 mixDotsColor(\n                vec2 fragCoord,\n                vec2 center,\n                float mask,\n                float dotAreaMask,\n                float layerHdr, // copybara: internal\n                vec4 dotsColor\n            ) {\n                vec3 dotsRgb = dotsColor.rgb;\n                dotsRgb = applyHdrBoost(dotsRgb, layerHdr); // copybara: internal\n                return mask * dotAreaMask * half4(dotsRgb, dotsColor.a);\n            }\n            "

    .line 102
    :goto_22
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    sget v4, Lwju;->a:I

    const-string v4, "\n            const vec3 hash_multiplier = vec3(0.0113, 0.00991, 769.9829189);\n            const vec3 trig_hash_multiplier = vec3(12.9898, 78.233, 43758.5453);\n            float simple_value_hash(vec2 uv) {\n                return fract(hash_multiplier.z * fract(dot(uv, hash_multiplier.yx)));\n            }\n\n            float trig_value_hash(vec2 uv) {\n                return fract(sin(dot(uv, trig_hash_multiplier.xy)) * trig_hash_multiplier.z);\n            }\n\n            // value noise with gradients: returns vec3(value, d/dx, d/dy)\n            half3 value_gradient_noise(in vec2 p) {\n                vec2 i = floor(p);\n                vec2 f = fract(p);\n\n                // Cubic Hermite spline and its derivative\n                vec2 u = f * f * (3.0 - 2.0 * f);\n                vec2 du = 6.0 * f * (1.0 - f);\n\n                // Four corner hashes\n                float a = trig_value_hash(i + vec2(0, 0));\n                float b = trig_value_hash(i + vec2(1, 0));\n                float c = trig_value_hash(i + vec2(0, 1));\n                float d = trig_value_hash(i + vec2(1, 1));\n\n                // polinomial constants:\n                float k0 = a;\n                float k1 = b - a;\n                float k2 = c - a;\n                float k3 = a - b - c + d;\n\n                // The noise value\n                float value = k0 + k1 * u.x + k2 * u.y + k3 * u.x * u.y;\n\n                // The analytical gradient\n                vec2 gradient = du * vec2(k1 + k3 * u.y, k2 + k3 * u.x);\n\n                return half3(value, gradient);\n            }\n\n            "

    .line 104
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    sget-object v4, Lwln;->f:Ljava/lang/String;

    .line 105
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    goto :goto_23

    .line 106
    :cond_30
    sget-object v4, Lwln;->g:Ljava/lang/String;

    .line 107
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    :goto_23
    new-instance v4, Lacvd;

    const/16 v11, 0xa

    .line 109
    invoke-direct {v4, v11}, Lacvd;-><init>(I)V

    const/16 v16, 0x1

    xor-int/lit8 v8, v22, 0x1

    const-string v5, "panelColor"

    const-string v6, "inPanelColor"

    .line 110
    invoke-static {v7, v4, v5, v6, v8}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    if-nez v26, :cond_31

    if-nez v23, :cond_31

    if-nez v25, :cond_31

    move v5, v0

    goto :goto_24

    :cond_31
    const/4 v5, 0x1

    :goto_24
    const-string v6, "radialGradientInnerColor"

    const-string v8, "inRadialGradientInnerColor"

    .line 111
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    const-string v6, "radialGradientOuterColor"

    const-string v8, "inRadialGradientOuterColor"

    .line 112
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    const/16 v16, 0x1

    xor-int/lit8 v5, v19, 0x1

    const-string v6, "rippleColor"

    const-string v8, "inRippleColor"

    .line 113
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    const-string v6, " = "

    const-string v8, "    vec4 borderLightColor"

    const-string v9, ".a)"

    const-string v10, ".rgb), inBorderLightColor"

    const-string v11, "vec4(toLinearSrgb(inBorderLightColor"

    const-string v12, "inBorderLightColor"

    move-object/from16 v13, v28

    if-eqz v28, :cond_33

    if-eqz v7, :cond_32

    iget-object v15, v13, Lwjj;->a:Ljava/lang/String;

    new-instance v0, Ljava/lang/StringBuilder;

    .line 114
    invoke-direct {v0, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_25

    .line 115
    :cond_32
    iget-object v0, v13, Lwjj;->a:Ljava/lang/String;

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v12, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 116
    :goto_25
    iget-object v15, v13, Lwjj;->a:Ljava/lang/String;

    new-instance v5, Ljava/lang/StringBuilder;

    .line 117
    invoke-direct {v5, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v0, 0x3b

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_33
    move-object/from16 v0, v29

    if-eqz v29, :cond_35

    if-eqz v7, :cond_34

    iget-object v5, v0, Lwjj;->a:Ljava/lang/String;

    new-instance v12, Ljava/lang/StringBuilder;

    .line 118
    invoke-direct {v12, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v12, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    goto :goto_26

    .line 119
    :cond_34
    iget-object v5, v0, Lwjj;->a:Ljava/lang/String;

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v12, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    .line 120
    :goto_26
    iget-object v9, v0, Lwjj;->a:Ljava/lang/String;

    new-instance v10, Ljava/lang/StringBuilder;

    .line 121
    invoke-direct {v10, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v10, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v5, 0x3b

    invoke-virtual {v10, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_35
    const/16 v16, 0x1

    xor-int/lit8 v5, v21, 0x1

    const-string v6, "dotsColor"

    const-string v8, "inDotsColor"

    .line 122
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    iget-object v5, v1, Lwjn;->l:Lwjt;

    if-eqz v5, :cond_36

    const/4 v5, 0x1

    goto :goto_27

    :cond_36
    const/4 v5, 0x0

    :goto_27
    const-string v6, "scrimColor"

    const-string v8, "inScrimColor"

    .line 123
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    const-string v6, "outlineColor"

    const-string v8, "inOutlineColor"

    .line 124
    invoke-static {v7, v4, v6, v8, v5}, Lswn;->l(ZLjava/util/List;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 125
    invoke-virtual {v4}, Lacvd;->f()Ljava/util/List;

    move-result-object v17

    const/16 v21, 0x0

    const/16 v22, 0x3e

    .line 126
    const-string v18, "\n"

    const/16 v19, 0x0

    const/16 v20, 0x0

    invoke-static/range {v17 .. v22}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    .line 127
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    const-string v6, "pRotatedEnergy"

    const-string v8, "pRotated"

    if-eqz v3, :cond_37

    move-object v9, v6

    goto :goto_28

    :cond_37
    move-object v9, v8

    :goto_28
    if-eqz v13, :cond_38

    iget-object v10, v13, Lwjj;->a:Ljava/lang/String;

    .line 128
    invoke-static {v5, v10, v9}, Lswn;->o(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;)V

    :cond_38
    if-eqz v0, :cond_39

    iget-object v0, v0, Lwjj;->a:Ljava/lang/String;

    .line 129
    invoke-static {v5, v0, v9}, Lswn;->o(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;)V

    :cond_39
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/4 v5, 0x1

    if-eq v5, v7, :cond_3a

    const-string v7, "return finalColor;"

    goto :goto_29

    .line 130
    :cond_3a
    const-string v7, "return vec4(linearToOutputSrgb(finalColor.rgb, finalColor.a), finalColor.a);"

    .line 131
    :goto_29
    invoke-virtual {v2}, Lwmb;->a()Z

    move-result v2

    if-eq v5, v2, :cond_3b

    const-string v2, ""

    goto :goto_2a

    .line 132
    :cond_3b
    const-string v2, "float smoothSdf = calculateSmoothShape(p, size, cornerRadius);"

    .line 133
    :goto_2a
    new-instance v5, Ljava/lang/StringBuilder;

    const-string v9, "\n            half4 main(vec2 fragCoord) {\n                "

    .line 134
    invoke-direct {v5, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "\n                    vec2 center = vec2(inCenterX, inCenterY + calculateYFloat());\n                vec2 size = vec2(inWidth, inHeight);\n                vec4 cornerRadius = vec4(inCornerRadii);\n                vec2 p = fragCoord - center;\n                vec2 pRotated = calculateRotation(p);\n                vec2 pRotatedEnergy = calculateRotationEnergy(p);\n                float mainSdf = calculateShape(p, size, cornerRadius);\n                "

    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v2, "\n                float yFract = yFract(pRotated.y, size.y);\n                float yFractEnergy = calculateYFractEnergy(p, size.y);\n                float panelBlurRadius = calculatePanelBlurRadius(yFract);\n                float ripple;\n                float rippleBlurRadius = calculaterRippleBlurRadius(center, fragCoord, ripple);\n                half4 finalColor = half4(0.0);\n                half4 gradientColor = calculateGradientColor(size, center, fragCoord, yFractEnergy,\n                    radialGradientInnerColor, radialGradientOuterColor);\n\n                float blurRadius = panelBlurRadius + rippleBlurRadius;\n                float blurredSdfMask = smoothstep(blurRadius + 1, - blurRadius - 1, mainSdf);\n                finalColor = calculatePanel(finalColor, blurredSdfMask, yFractEnergy, mainSdf,\n                    panelColor);\n                finalColor = calculateRippleLight(finalColor, ripple, blurredSdfMask, rippleColor);\n                finalColor = calculateRimLight(finalColor, mainSdf, fragCoord, center, size,\n                    cornerRadius, pRotated, gradientColor, blurredSdfMask);\n                finalColor = calculateSpotLight(finalColor, mainSdf,\n                    yFractEnergy, gradientColor, blurredSdfMask);\n                "

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\n                finalColor = calculateGoogleColors(\n                    finalColor, mainSdf, pRotatedEnergy, fragCoord, center, size, cornerRadius, yFractEnergy,\n                    blurredSdfMask);\n                finalColor = calculateDots(finalColor, mainSdf, fragCoord, center, "

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-eqz v3, :cond_3c

    const-string v0, "yFractEnergy"

    goto :goto_2b

    .line 135
    :cond_3c
    const-string v0, "yFract"

    .line 136
    :goto_2b
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ",\n                    "

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    if-nez v3, :cond_3d

    move-object v6, v8

    :cond_3d
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, ",\n                    blurredSdfMask,\n                    dotsColor);\n                finalColor = normalBlendPreMulti(finalColor, scrimColor * (inScrimAlpha *\n                    blurredSdfMask));\n\n                float smoothness = 0.01;\n                float outlineUpperBound = 1.0 - smoothstep(- smoothness - 1, smoothness + 1, mainSdf);\n                float outlineLowerBound = smoothstep(- inOutlineStrokeWidth - smoothness - 1, -\n                    inOutlineStrokeWidth + smoothness + 1, mainSdf);\n                float outlineMask = outlineUpperBound * outlineLowerBound;\n                finalColor = normalBlendPreMulti(finalColor, outlineColor * (inOutlineAlpha *\n                    outlineMask));\n                finalColor *= smoothstep(1.0 + inSpread, 0.0, mainSdf);\n                finalColor = calculateReveal(finalColor, fragCoord);\n                "

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v0, "\n                }\n            "

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    .line 137
    invoke-static {v0}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    .line 138
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    move-object/from16 v2, p0

    .line 139
    invoke-direct {v2, v0}, Landroid/graphics/RuntimeShader;-><init>(Ljava/lang/String;)V

    const/high16 v0, 0x3f800000    # 1.0f

    .line 140
    invoke-static {v2, v1, v0}, Lswn;->k(Lwln;Lwjn;F)V

    iget-object v0, v1, Lwjn;->i:Lwjp;

    if-eqz v0, :cond_3e

    .line 141
    sget-object v0, Lwjs;->a:[I

    sget-object v0, Lwjs;->c:Lacth;

    .line 142
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/graphics/BitmapShader;

    const-string v1, "inGoogleColorsGradient"

    .line 143
    invoke-static {v2, v1, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lwln;Ljava/lang/String;Landroid/graphics/Shader;)V

    :cond_3e
    return-void
.end method
