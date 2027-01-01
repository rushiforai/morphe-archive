package app.voidhack.extension.applemusic.glass;

/**
 * AGSL optical passes ported from QuartzCore Liquid Glass shaders
 * (sdf.glsl, blur-pyramid.glsl, glass-background.glsl, glass-foreground.glsl, tab-lens.wgsl).
 */
final class GlassShaders {
    private GlassShaders() {}

    static final String DOWNSAMPLE = """
            uniform shader scene;
            uniform float4 tile;
            uniform float2 crop;
            half4 main(float2 px) {
                float2 local = px - tile.xy;
                if (local.x < 0.0 || local.y < 0.0 || local.x >= tile.z || local.y >= tile.w) return half4(0.0);
                float2 p = floor(local) * 2.0 + 1.0;
                p.x = clamp(p.x - crop.x, 1.0, 2.0 * (tile.z - crop.x) - 1.0);
                p.y = min(p.y, crop.y - 1.0);
                return (scene.eval(p + float2(-0.5, -0.5)) + scene.eval(p + float2(0.5, -0.5))
                      + scene.eval(p + float2(-0.5, 0.5)) + scene.eval(p + float2(0.5, 0.5))) * 0.25;
            }
            """;

    // QuartzCore 13-tap backdrop mip downsample (blur-pyramid.glsl).
    static final String MIP = """
            uniform shader scene;
            uniform float4 inputTile;
            uniform float2 outputOrigin;

            float4 sampleClamped(float2 p) {
                return float4(scene.eval(inputTile.xy + clamp(p, float2(0.5), inputTile.zw - 0.5)));
            }

            half4 main(float2 px) {
                float2 local = px - outputOrigin;
                if (local.x < 0.0 || local.y < 0.0 || local.x >= inputTile.z * 0.5 || local.y >= inputTile.w * 0.5) {
                    return scene.eval(px);
                }
                float2 p = floor(local) * 2.0 + 1.0;
                const float INNER_OFFSET = 1.96008503;
                const float OUTER_OFFSET = 3.92067599;
                const float CENTER_WEIGHT = 0.10549700;
                const float AXIAL_WEIGHT = 0.09018600;
                const float DIAGONAL_WEIGHT = 0.07709800;
                const float OUTER_WEIGHT = 0.05634100;

                float4 center = sampleClamped(p);
                float4 axial = sampleClamped(p + float2(-INNER_OFFSET, 0.0))
                             + sampleClamped(p + float2(INNER_OFFSET, 0.0))
                             + sampleClamped(p + float2(0.0, -INNER_OFFSET))
                             + sampleClamped(p + float2(0.0, INNER_OFFSET));
                float4 diagonal = sampleClamped(p + float2(-INNER_OFFSET, -INNER_OFFSET))
                                + sampleClamped(p + float2(INNER_OFFSET, -INNER_OFFSET))
                                + sampleClamped(p + float2(-INNER_OFFSET, INNER_OFFSET))
                                + sampleClamped(p + float2(INNER_OFFSET, INNER_OFFSET));
                float4 outerAxial = sampleClamped(p + float2(-OUTER_OFFSET, 0.0))
                                  + sampleClamped(p + float2(OUTER_OFFSET, 0.0))
                                  + sampleClamped(p + float2(0.0, -OUTER_OFFSET))
                                  + sampleClamped(p + float2(0.0, OUTER_OFFSET));

                return half4(center * CENTER_WEIGHT + axial * AXIAL_WEIGHT
                           + diagonal * DIAGONAL_WEIGHT + outerAxial * OUTER_WEIGHT);
            }
            """;

    // QuartzCore supercircle SDF and shared optical profiles in dp (CSS pixels).
    private static final String COMMON = """
            const float LG_CONTINUOUS_RADIUS_SCALE = 1.52866495;
            const float LG_CONTINUOUS_INV_RADIUS_SCALE = 0.654165566;
            const float LG_CONTINUOUS_DISTANCE_OFFSET = 0.345834434;
            const float LG_CORNER_BLEND_BIAS = 2.89155704;
            const float LG_CORNER_BLEND_SCALE = 1.44577852;
            const float LG_CIRCULAR_CORNER_INSET = 0.52866501;

            const float LG_SUPERCIRCLE_COEFF_4 = -0.92605400;
            const float LG_SUPERCIRCLE_COEFF_3 = 3.15600991;
            const float LG_SUPERCIRCLE_COEFF_2 = -3.64122009;
            const float LG_SUPERCIRCLE_COEFF_1 = 1.26803005;
            const float LG_SUPERCIRCLE_COEFF_0 = 0.26853100;

            float lgSaturate(float v) {
                return clamp(v, 0.0, 1.0);
            }

            float2 lgSaturate2(float2 v) {
                return clamp(v, 0.0, 1.0);
            }

            float4 lgOver(float4 layer, float4 backdrop) {
                return layer + backdrop * (1.0 - layer.a);
            }

            float3 lgUnpremultiply(float4 c) {
                float3 rgb = c.rgb / max(c.a, 1e-6);
                return float3(
                    abs(rgb.r) < 1e-6 ? 0.0 : rgb.r,
                    abs(rgb.g) < 1e-6 ? 0.0 : rgb.g,
                    abs(rgb.b) < 1e-6 ? 0.0 : rgb.b
                );
            }

            float2 lgCornerControls(float2 size, float radius) {
                float scaledRadius = max(radius * LG_CONTINUOUS_RADIUS_SCALE, 1e-5);
                return lgSaturate2(float2(LG_CORNER_BLEND_BIAS) - LG_CORNER_BLEND_SCALE * size / scaledRadius);
            }

            float3 lgSupercircleDistance(float2 absPosition, float2 halfSize, float radius, float2 corners) {
                float absRadius = abs(radius);
                float continuousRadius = absRadius * LG_CONTINUOUS_RADIUS_SCALE;
                float blendedRadius = mix(continuousRadius, absRadius, max(corners.x, corners.y));

                float2 cornerPosition = absPosition - halfSize + float2(blendedRadius);
                float insideDistance = min(max(cornerPosition.x, cornerPosition.y), 0.0);

                float2 normalizedCorner = max(float2(0.0),
                    (absPosition - halfSize + float2(continuousRadius)) / max(continuousRadius, 1e-5));
                float cornerLength = length(normalizedCorner);
                float majorAxis = max(normalizedCorner.x, normalizedCorner.y);
                float minorAxis = min(normalizedCorner.x, normalizedCorner.y);
                float axisRatio = majorAxis > 0.0 ? lgSaturate(minorAxis / majorAxis) : 0.0;

                float polynomial = (((LG_SUPERCIRCLE_COEFF_4 * axisRatio + LG_SUPERCIRCLE_COEFF_3)
                    * axisRatio + LG_SUPERCIRCLE_COEFF_2)
                    * axisRatio + LG_SUPERCIRCLE_COEFF_1)
                    * axisRatio + LG_SUPERCIRCLE_COEFF_0;
                float denominator = max(1.0 - axisRatio * axisRatio * lgSaturate(cornerLength) * polynomial, 1e-5);
                float supercircleDistance = (cornerLength + 1.0) - 1.0 / denominator;

                float circularDistance = length(max(float2(0.0),
                    normalizedCorner * LG_CONTINUOUS_RADIUS_SCALE - LG_CIRCULAR_CORNER_INSET))
                    * LG_CONTINUOUS_INV_RADIUS_SCALE + LG_CONTINUOUS_DISTANCE_OFFSET;

                float distanceX = mix(supercircleDistance, circularDistance, corners.x);
                float distanceY = mix(supercircleDistance, circularDistance, corners.y);
                float axisSign = normalizedCorner.y > normalizedCorner.x ? 1.0 : -1.0;
                float axisBlend = lgSaturate((0.5 - axisSign) + axisSign * axisRatio);
                float outsideDistance = continuousRadius * (mix(distanceX, distanceY, axisBlend) - 1.0);

                float2 positiveCorner = max(float2(0.0), cornerPosition);
                float2 normal = positiveCorner.x + positiveCorner.y > 0.0
                    ? normalize(positiveCorner)
                    : (cornerPosition.x > cornerPosition.y ? float2(1.0, 0.0) : float2(0.0, 1.0));

                return float3(outsideDistance + insideDistance, normal);
            }

            // Returns signed distance in dp and outward unit normal in yz.
            float3 lgRoundedBoxField(float2 centered, float2 halfSize, float radius, float ovalization) {
                float cornerRadius = min(max(radius, 1e-4), min(halfSize.x, halfSize.y));
                float2 corners = lgCornerControls(halfSize * 2.0, cornerRadius);
                float3 cornerSample = lgSupercircleDistance(abs(centered), halfSize, cornerRadius, corners);
                float2 quadrantSigns = float2(centered.x >= 0.0 ? 1.0 : -1.0, centered.y >= 0.0 ? 1.0 : -1.0);
                float2 boxNormal = cornerSample.yz * quadrantSigns;

                if (ovalization > 0.0) {
                    float2 oval = float2(centered.x, centered.y * (halfSize.x / max(halfSize.y, 1e-5)));
                    float ovalLenSq = dot(oval, oval);
                    float2 ovalNormal = ovalLenSq > 1e-10 ? oval * inversesqrt(ovalLenSq) : float2(0.0, 1.0);
                    float2 blended = mix(boxNormal, ovalNormal, ovalization);
                    float blendLenSq = dot(blended, blended);
                    boxNormal = blendLenSq > 1e-10 ? blended * inversesqrt(blendLenSq) : boxNormal;
                }
                return float3(cornerSample.x, boxNormal);
            }

            float3 lgCapsuleField(float2 centered, float2 halfSize, float ovalization) {
                return lgRoundedBoxField(centered, halfSize, min(halfSize.x, halfSize.y), ovalization);
            }

            float lgCircularProfile(float inwardDistance, float amount, float invHeight) {
                float depth = lgSaturate(inwardDistance * invHeight);
                return amount * (1.0 - lgSaturate(sqrt(max(0.0, depth * (2.0 - depth)))));
            }

            // QuartzCore clamped Gaussian CDF polynomial: 0.5 * erfc(x / sqrt(2)).
            float lgGaussianCdf(float value) {
                float scaled = lgSaturate(0.25 * value + 0.5) * 4.0 - 2.0;
                float squared = scaled * scaled;
                float poly = 0.0029544830322265625 * squared - 0.034454345703125;
                poly = poly * squared + 0.168212890625;
                poly = poly * squared - 0.560546875;
                return lgSaturate(poly * scaled + 0.5);
            }

            float lgBlurInterval(float distance, float start, float end) {
                float span = end - start;
                if (abs(span) < 1e-6) {
                    return start < 0.0 && distance > 0.0 ? 1.0 : 0.0;
                }
                return lgSaturate((distance - start) / span);
            }

            float lgBlurLod(float radius) {
                float mipRadius = radius < 2.0 ? (radius * 0.5 + 1.0) : radius;
                return max(0.0, log2(max(mipRadius, 1e-6)));
            }

            float lgLuminance(float3 rgb) {
                return dot(rgb, float3(0.2126, 0.7152, 0.0722));
            }

            float3 lgCompressLuma(float3 rgb, float maxLumaComplement) {
                if (maxLumaComplement <= 0.0) return rgb;
                float luma = lgLuminance(rgb);
                float scale = lgSaturate(1.0 - luma * maxLumaComplement);
                float saturationBoost = 1.0 + (1.0 - scale) * 0.3;
                return mix(float3(scale * luma), scale * rgb, saturationBoost);
            }

            float3 applyFaceYcc(float3 rgb, float whitePt, float blackPt, float sat, float fillAlpha, float fillVal) {
                float y = lgLuminance(rgb);
                float3 treated = sat * (rgb - y) + (whitePt - blackPt) * y + blackPt;
                return treated * (1.0 - fillAlpha) + float3(fillVal * fillAlpha);
            }

            float3 lgClampPreserveHue(float3 rgb, float limit) {
                float peak = max(rgb.r, max(rgb.g, rgb.b));
                if (peak > limit) {
                    rgb *= limit / peak;
                }
                return max(rgb, float3(0.0));
            }
            """;

    // Full QuartzCore glass_background_all_lpf + sdf_diffuse_kf_highlight_lph + resting selection capsule.
    private static final String SURFACE = COMMON + """
            uniform float2 captureSize;
            uniform float2 extent;
            uniform float cornerRadius;
            uniform float2 center;
            uniform float2 light;
            uniform float density;
            uniform float dark;
            uniform float blurScale;
            uniform float tint;
            uniform float interaction;
            uniform float parallax;
            uniform float4 selectionBox;   // (centerX, centerY, width, height) in surface-centered dp
            uniform float selectionAlpha;  // 0 when absent or fully lifted
            """;

    private static final String PYRAMID_SAMPLER = """
            uniform shader atlas;
            uniform float4 levels[6];
            uniform float lastLevel;
            uniform float4 buttons;       // left/right center x, center y, diameter relative to the player
            uniform float4 buttonMotion;  // fade, player translation x, player scale x/y
            uniform float3 compactRow;

            float rowValue(float column) {
                float rowY = captureSize.y * 0.5 + 0.5;
                float lo = floor(float(atlas.eval(float2(column + 0.5, rowY)).a) * 255.0 + 0.5);
                float hi = floor(float(atlas.eval(float2(column + 1.5, rowY)).a) * 255.0 + 0.5);
                return hi * 256.0 + lo;
            }

            float4 levelAt(float2 p, int i) {
                float4 level = levels[0];
                if (i == 1) level = levels[1];
                else if (i == 2) level = levels[2];
                else if (i == 3) level = levels[3];
                else if (i == 4) level = levels[4];
                else if (i == 5) level = levels[5];
                float2 texel = clamp(p * level.zw / captureSize, float2(0.5), max(level.zw - 0.5, float2(0.5)));
                return float4(atlas.eval(level.xy + texel));
            }

            float4 backdrop4(float2 p, float lod) {
                float level = clamp(lod, 0.0, lastLevel);
                int lower = int(floor(level));
                if (level <= float(lower) + 1e-4 || lower >= 5) return levelAt(p, lower);
                return mix(levelAt(p, lower), levelAt(p, lower + 1), fract(level));
            }
            """;

    private static final String HAZE_SAMPLER = """
            uniform shader scene;
            const float4 buttons = float4(0.0);
            const float4 buttonMotion = float4(0.0);
            const float3 compactRow = float3(0.0);
            float rowValue(float column) { return 0.0; }

            float4 backdrop4(float2 p, float lod) {
                return float4(scene.eval(clamp(p, float2(0.5), captureSize - 0.5)));
            }
            """;

    private static final String OPTICS = """
            float4 sampleBoxLod(float2 p, float lod) {
                float shift = lod * 0.5;
                return (backdrop4(p + float2(-shift, -shift), lod)
                      + backdrop4(p + float2(shift, -shift), lod)
                      + backdrop4(p + float2(-shift, shift), lod)
                      + backdrop4(p + float2(shift, shift), lod)) * 0.25;
            }

            // 7-tap oblique spectral dispersion matching glass-background.glsl lgSampleAberrated.
            float3 sampleAberrated(float2 p, float2 dispersionPx, float lod) {
                float4 spectrum = float4(0.0);
                for (int tap = 0; tap < 3; tap++) {
                    float weight = 1.0 - float(tap) / 3.0;
                    float4 s = backdrop4(p + dispersionPx * weight, lod);
                    float2 rg = s.rg / max(s.a, 1e-6);
                    spectrum.r += rg.r * weight;
                    spectrum.g += rg.g * (1.0 - weight);
                    spectrum.a += s.a;
                }
                for (int tap = 0; tap < 4; tap++) {
                    float weight = float(tap) / 3.0;
                    float4 s = backdrop4(p - dispersionPx * weight, lod);
                    float2 gb = s.gb / max(s.a, 1e-6);
                    spectrum.g += gb.x * (1.0 - weight);
                    spectrum.b += gb.y * weight;
                    spectrum.a += s.a;
                }
                return spectrum.rgb * float3(0.5, 1.0 / 3.0, 0.5);
            }

            // Inline key/fill highlight weight (glass-background.glsl lgInlineKeyFillWeight).
            float inlineKeyFillWeight(float distance, float aaWidth, float2 normal, float2 dir,
                                      float height, float spread, float amount) {
                float inward = -distance;
                float halfAA = aaWidth * 0.5;
                if (distance >= halfAA || (height + halfAA) <= inward) return 0.0;
                float invAA = 1.0 / aaWidth;
                float depth = lgSaturate(inward / height);
                float rem = 1.0 - depth;
                float profile = mix(rem > 0.0 ? 1.0 : 0.0, rem, 0.75);
                float innerEdge = lgSaturate((distance + height) * invAA + 0.5);
                float outerEdge = lgSaturate(inward * invAA + 0.5);
                float edgeMask = profile * innerEdge * outerEdge;
                float invSpan = 1.0 / max(1.0 - spread, 1e-6);
                float alignment = dot(dir, normal);
                float2 lobes = lgSaturate2((float2(alignment, -alignment) - float2(spread)) * invSpan) * edgeMask;
                float2 weighted = lobes / max(float2(1.0) + amount * (float2(1.0) - lobes), float2(1e-6));
                return weighted.x + weighted.y;
            }

            // Dual-lobe CASDFKeyFillHighlightEffect rim (glass-background.glsl lgEvaluateSdfRim).
            float evaluateSdfRimWeight(float distance, float aaWidth, float2 normal, float2 dir,
                                       float keyHeight, float diffuseHeight) {
                float inward = -distance;
                if (inward < -2.0) return 0.0;
                float alignment = dot(dir, normal);
                float2 keyFill = float2(alignment, -alignment);

                float specDepth = lgSaturate(inward / max(keyHeight, 1e-4));
                float specProfile = mix(specDepth < 1.0 ? 1.0 : 0.0, 1.0 - specDepth, 0.75);
                float specEdge = lgSaturate(0.5 + inward / aaWidth) * lgSaturate(0.5 + (keyHeight - inward) / aaWidth);
                float2 specAngle = lgSaturate2((keyFill - 0.173648) / (1.0 - 0.173648));
                float2 spec = specProfile * specEdge * specAngle;
                float2 specW = spec / max(float2(1e-4), float2(1.0) + 0.5 * (float2(1.0) - spec));

                float diffDepth = lgSaturate(inward / max(diffuseHeight, 1e-4));
                float diffEdge = lgSaturate(0.5 + inward / aaWidth) * lgSaturate(0.5 + (diffuseHeight - inward) / aaWidth);
                float2 diffAngle = lgSaturate2((keyFill - 0.615661) / (1.0 - 0.615661));
                float2 diff = (1.0 - diffDepth) * diffEdge * diffAngle;
                float2 diffW = diff / max(float2(1e-4), float2(1.0) + 0.15 * (float2(1.0) - diff));

                return (specW.x + specW.y) + 0.32 * (diffW.x + diffW.y);
            }

            half4 main(float2 px) {
                float2 pPx = px - center;
                float2 shape = extent;
                float4 circles = buttons;
                float fade = buttonMotion.x;
                if (compactRow.x > 0.0) {
                    float left = rowValue(0.0);
                    float right = rowValue(2.0);
                    float offset = (left - right) * 0.5;
                    shape.x -= left + right;
                    pPx.x -= offset;
                    fade = rowValue(6.0) / 65535.0;
                    if (fade > 0.0) {
                        float side = (extent.x - compactRow.x) * 0.5 - compactRow.y;
                        circles = float4(-side - offset, compactRow.z > 0.0 ? side - offset : 0.0,
                                rowValue(4.0) - 32768.0 + (compactRow.x - extent.y) * 0.5,
                                compactRow.x * (0.7 + 0.3 * fade));
                    }
                }
                bool button = false;
                if (circles.w > 0.0) {
                    // Shade the nearest shape once. Undo the player's press transform
                    // for the two circles, which stay aligned with their own icons.
                    float x = pPx.x < 0.0 ? circles.x : circles.y;
                    float2 local = pPx * buttonMotion.zw + float2(buttonMotion.y - x, -circles.z);
                    float2 cap = float2(max(abs(pPx.x) - (shape.x - shape.y) * 0.5, 0.0), pPx.y);
                    if (x != 0.0 && length(local) - circles.w * 0.5 < length(cap) - shape.y * 0.5) {
                        pPx = local;
                        shape = float2(circles.w);
                        button = true;
                    }
                }
                if (abs(pPx.x) > shape.x * 0.5 + 48.0 * density
                        || abs(pPx.y) > shape.y * 0.5 + 56.0 * density) {
                    return half4(0.0);
                }

                float2 pos = pPx / density;
                float2 halfSize = (shape * 0.5) / density;
                float minHalf = max(min(halfSize.x, halfSize.y), 1e-4);
                float radius = min(cornerRadius / density, minHalf);
                float oval = 0.5 * lgSaturate(radius / minHalf);
                float3 field = lgRoundedBoxField(pos, halfSize, radius, oval);
                float distance = field.x;
                float2 normal = field.yz;

                float aaWidth = 1.0 / max(density, 1e-4);
                float coverage = lgSaturate(0.5 - distance / aaWidth);
                float size = minHalf * 2.0;
                float t = lgSaturate((size - 48.0) / 112.0);
                float texelScale = density * 0.5 * blurScale;
                float2 sampleAt = px - float2(button ? 0.0 : parallax, 0.0);
                float2 normalPx = normal * density;
                float2 lightDir = normalize(button ? float2(-0.35, -0.85) : light);

                // 1. Ring shadow around the outer perimeter (lgEvaluateRingShadow).
                float ringShadowAlpha = 0.0;
                if (coverage < 1.0) {
                    const float RING_CDF_SCALE = 0.7071000;
                    float ringD = lgRoundedBoxField(pos - float2(0.0, 2.0), halfSize, radius, oval).x;
                    float ringInvR = 1.0 / 2.2;
                    float outerR = ringD * ringInvR;
                    float innerR = outerR + 2.4 * ringInvR;
                    float ring = lgSaturate(lgGaussianCdf(outerR * RING_CDF_SCALE) - lgGaussianCdf(innerR * RING_CDF_SCALE));
                    ringShadowAlpha = mix(0.075, 0.14, dark) * ring * (1.0 - coverage);
                }

                // 2. Backdrop-tinted drop shadow (lgEvaluateDropShadow).
                float4 shadowColor = float4(0.0);
                if (coverage < 1.0) {
                    float shadowD = lgRoundedBoxField(pos - float2(0.0, 8.0), halfSize, radius, oval).x;
                    float shadowOpacity = mix(mix(0.45, 0.38, dark), 0.24, t);
                    float shadowAlpha = shadowOpacity * lgGaussianCdf(shadowD / 24.0);
                    float shadowFaceOpacity = mix(0.12, 0.0, dark);
                    float3 shTint = float3(0.0);
                    if (t > 0.001 && shadowAlpha > 1e-5) {
                        float shOff = lgCircularProfile(-distance, min(0.625 * size, 75.0), 1.0 / max(0.4 * size, 1e-4));
                        float3 srgb = lgUnpremultiply(backdrop4(sampleAt + normalPx * shOff, lgBlurLod(4.0 * density)));
                        float3 shLight = applyFaceYcc(srgb, 1.0, 0.0, 1.8, 0.12, 0.0);
                        float3 shDark = applyFaceYcc(srgb, 0.5, 0.0, 1.0, 0.0, 0.0);
                        shTint = mix(shLight, shDark, dark) * t;
                    }
                    float baseShA = mix(shadowFaceOpacity, 1.0, t) * shadowAlpha;
                    float floatA = lgGaussianCdf(shadowD / 30.0) * 0.095 * (1.0 - dark);
                    float outShA = baseShA + floatA * (1.0 - baseShA);
                    shadowColor = float4(clamp(shTint * shadowAlpha, 0.0, outShA), lgSaturate(outShA));
                }

                if (coverage == 0.0 && shadowColor.a < 1e-5 && ringShadowAlpha < 1e-5) {
                    return half4(0.0);
                }

                float4 body = float4(0.0);
                if (coverage > 0.0) {
                    // 3. Interior refracted body with distance-ramped blur and rim chromatic dispersion.
                    float innerAmt = max(-0.8 * size, -60.0);
                    float innerInvH = 1.0 / max(clamp(0.25 * size, 4.0, 20.0), 1e-4);
                    float innerOffset = lgCircularProfile(-distance, innerAmt, innerInvH);
                    float baseBlurDp = 2.0 + 4.5 * t;
                    float blurRamp = 1.0 - 0.5 * lgBlurInterval(innerOffset + distance, -0.5 * size, -1.0);
                    float innerLod = lgBlurLod(blurRamp * baseBlurDp * texelScale);
                    float2 innerPx = sampleAt + normalPx * innerOffset;

                    float abAmt = mix(1.35, 0.55, t);
                    float abInvH = 1.0 / clamp(0.18 * size, 6.0, 12.0);
                    float abOffset = lgCircularProfile(-distance, abAmt, abInvH);
                    float3 rgb;
                    if (abOffset > 0.04) {
                        const float COS15 = 0.965925826;
                        const float SIN15 = -0.258819045;
                        float2 rotN = float2(normal.x * COS15 - normal.y * SIN15,
                                             normal.x * SIN15 + normal.y * COS15);
                        float2 dispPx = float2(rotN.y, rotN.x) * (abOffset * density);
                        rgb = sampleAberrated(innerPx, dispPx, innerLod);
                    } else {
                        rgb = lgUnpremultiply(sampleBoxLod(innerPx, innerLod));
                    }

                    // 4. Blur fill (lgApplyBlurFill) for stable contrast over busy album artwork.
                    float fillLod = lgBlurLod(clamp(0.45 * size, 12.0, 28.0) * texelScale);
                    float fillShift = fillLod * 0.5;
                    float4 fillSample = 0.5 * (backdrop4(sampleAt + float2(fillShift), fillLod)
                                             + backdrop4(sampleAt - float2(fillShift), fillLod));
                    float3 fillRgb = lgUnpremultiply(fillSample);
                    float darkenOp = mix(0.0, 0.16, dark);
                    float lightenOp = mix(0.14, 0.0, dark);
                    float baseW = 1.0 - (darkenOp + lightenOp);
                    float3 fillBlended = min(rgb, fillRgb) * darkenOp + max(rgb, fillRgb) * lightenOp + rgb * baseW;
                    rgb = mix(fillBlended, fillRgb, 0.08);

                    // 5. Outer refraction lip (lgApplyOuterRefraction).
                    float outerOpacity = lgBlurInterval(distance, -1.0, 0.0) * 0.30;
                    if (outerOpacity > 0.001) {
                        float outerOffset = lgCircularProfile(-distance, 0.2 * size, 1.0 / max(0.125 * size, 1e-4));
                        float outerRamp = 1.0 - 0.5 * lgBlurInterval(outerOffset + distance, -0.5 * size, -1.0);
                        float3 outerRgb = lgUnpremultiply(backdrop4(sampleAt + normalPx * outerOffset,
                                                                    lgBlurLod(outerRamp * baseBlurDp * texelScale)));
                        rgb = mix(rgb, outerRgb, outerOpacity);
                    }

                    // 6. Face color treatment + luma compression (lgApplyFaceTreatment).
                    // Small floating bars (t = 0) stay clearer and more liquid-like; large panels/sidebars (t = 1) keep stronger frosting.
                    float lightBlackPt = mix(0.36, 0.50, t);
                    float lightSat = mix(1.20, 1.08, t);
                    float lightFillAlpha = mix(0.22, 0.34, t);
                    float darkWhitePt = mix(0.72, 0.62, t);
                    float darkBlackPt = mix(0.10, 0.16, t);
                    float darkSat = mix(1.26, 1.15, t);
                    float darkFillAlpha = mix(0.20, 0.34, t);
                    float3 lightFace = applyFaceYcc(lgCompressLuma(rgb, mix(0.08, 0.12, t)), 1.03, lightBlackPt, lightSat, lightFillAlpha, 1.0);
                    float3 darkFace = applyFaceYcc(rgb, darkWhitePt, darkBlackPt, darkSat, darkFillAlpha, 0.0);
                    float3 face = mix(lightFace, darkFace, dark);

                    // 7. Ambient edge bleed (lgApplyEdgeBleed).
                    if (t > 0.001) {
                        float bleedOff = lgCircularProfile(-distance, 0.35 * size, 1.0 / max(0.35 * size, 1e-4));
                        float bleedBlurDp = min(0.7 * size, 160.0) * 0.25;
                        float3 brgb = lgUnpremultiply(backdrop4(sampleAt + normalPx * bleedOff,
                                                                lgBlurLod(bleedBlurDp * texelScale)));
                        float3 ambientLight = applyFaceYcc(brgb, 1.0, 0.90, 1.20, 0.0, 0.0);
                        float3 ambientDark = applyFaceYcc(brgb, 0.50, 0.0, 1.0, 0.0, 0.0);
                        float3 ambient = mix(ambientLight, ambientDark, dark);
                        float luma = lgSaturate(dot(face, float3(0.2125, 0.7154, 0.0721)));
                        float k = mix(luma, 1.0 - luma, dark);
                        float ramp = 1.0 - lgBlurInterval(-distance, 0.0, max(0.45 * size, 16.0));
                        float w = k * k * mix(0.65, 1.0, ramp);
                        face = mix(face, ambient, w * w * t * mix(0.45, 0.75, dark));
                    }

                    // Tint the face only, leaving the selection, rim, controls and transition alpha intact.
                    face = mix(face, rgb, max(-tint, 0.0));
                    float3 solid = float3(mix(1.0, 0.08, dark));
                    // Keep standalone circles in the midtones for both light and dark artwork-selected icons.
                    if (tint > 0.0 && extent.y <= 64.0 * density && abs(extent.x - extent.y) <= density
                            && 2.0 * cornerRadius >= min(extent.x, extent.y)) {
                        solid = applyFaceYcc(fillRgb, 0.54, 0.38, 0.4, 0.0, 0.0);
                    }
                    face = mix(face, solid, max(tint, 0.0));

                    // 8. Resting tab selection capsule (tab-lens.wgsl restingSelection vibrancy).
                    if (selectionAlpha > 0.001 && selectionBox.z > 1.0 && selectionBox.w > 1.0) {
                        float3 selField = lgCapsuleField(pos - selectionBox.xy, selectionBox.zw * 0.5, 0.5);
                        float selCov = lgSaturate(0.5 - selField.x / aaWidth) * selectionAlpha;
                        if (selCov > 0.0) {
                            float3 selLight = clamp(face * 0.90 + float3(0.015), 0.0, 1.0);
                            float3 selDark = clamp(face * 1.15 + float3(0.095), 0.0, 1.0);
                            face = mix(face, mix(selLight, selDark, dark), selCov);
                        }
                    }

                    if (!button) face = clamp(face + interaction * mix(-0.035, 0.07, dark), 0.0, 1.0);
                    body = float4(face, 1.0);
                }

                // 9. Composite body over shadow, ring shadow, inline highlight, hue-preserving clamp, and SDF rim.
                float4 composed = mix(shadowColor, body, coverage);
                composed = composed * (1.0 - ringShadowAlpha) + float4(0.0, 0.0, 0.0, ringShadowAlpha);

                float inlineW = inlineKeyFillWeight(distance, aaWidth, normal, lightDir, 1.25, 0.25, 0.5);
                if (inlineW > 1e-5 && composed.a > 1e-4) {
                    float3 baseRgb = composed.rgb / max(composed.a, 1e-4);
                    float bias = mix(0.18, 0.34, dark) * inlineW;
                    float3 boosted = baseRgb * (1.0 + bias * (3.0 - 2.0 * baseRgb));
                    composed.rgb = boosted * composed.a;
                }

                if (composed.a > 1e-4) {
                    float3 clamped = lgClampPreserveHue(composed.rgb / composed.a, 1.0);
                    composed.rgb = clamped * composed.a;
                }

                if (coverage > 0.0) {
                    float rimW = evaluateSdfRimWeight(distance, aaWidth, normal, lightDir, 1.25, clamp(0.14 * size, 5.0, 8.0));
                    float rimA = lgSaturate(rimW * mix(0.36, 0.28, dark)) * coverage;
                    float4 rim = float4(float3(rimA), rimA);
                    composed = lgOver(rim, composed);
                }

                float finalA = lgSaturate(composed.a);
                return half4(clamp(composed.rgb, 0.0, finalA), finalA) * half(button ? fade : 1.0);
            }
            """;

    static final String REGULAR = SURFACE + PYRAMID_SAMPLER + OPTICS;
    static final String HAZE = SURFACE + HAZE_SAMPLER + OPTICS;

    // tab-lens.wgsl Stages 1 & 2: belowGlass + glassBody.
    // Outputs over(glassBody, plate) inside the padded lens region so downstream
    // passes read the exact equivalent of previousOverPlate.
    static final String LENS_BODY = COMMON + """
            uniform shader plate;
            uniform float2 extent;
            uniform float2 center;
            uniform float density;
            uniform float lift;
            uniform float dark;

            float4 sampleBelow(float2 pxPt, float2 halfSize) {
                float2 pos = (pxPt - center) / density;
                float3 f = lgCapsuleField(pos, halfSize, 0.5);
                float cov = lgSaturate(0.5 - f.x * density);
                float depth = -f.x;
                float radius = min(halfSize.x, halfSize.y);
                // Smoothly taper displacement at the capsule medial axis so opposite normals join seamlessly.
                float taper = smoothstep(0.0, min(6.0, radius * 0.25), radius - depth);
                float edgeMask = lgSaturate(0.5 + (36.0 + f.x) * density);
                float2 dispDp = f.yz * lgCircularProfile(depth, 9.0 * lift * taper, 1.0 / 36.0) * edgeMask;
                float2 boxHalfPx = extent * 0.5 - float2(0.5);
                float2 srcPx = clamp(pxPt + dispDp * density, center - boxHalfPx, center + boxHalfPx);
                float4 basePlate = float4(plate.eval(pxPt));
                float4 warped = float4(plate.eval(srcPx));
                return mix(basePlate, warped, cov);
            }

            float inlineHighlightWeight(float3 f, float density) {
                float shifted = f.x - (2.0 / 3.0);
                float progress = lgSaturate(-shifted);
                float profile = mix(progress < 1.0 ? 1.0 : 0.0, 1.0 - progress, 0.75);
                float edge = lgSaturate(0.5 - shifted * density) * lgSaturate(0.5 + (shifted + 1.0) * density);
                float2 lobes = lgSaturate2((float2(f.z, -f.z) + float2(0.5)) / 1.5) * (profile * edge);
                float2 weighted = lobes / (float2(1.0) + 0.5 * (float2(1.0) - lobes));
                return weighted.x + weighted.y;
            }

            half4 main(float2 px) {
                float2 halfSize = (extent * 0.5) / density;
                float2 pos = (px - center) / density;
                float3 f = lgCapsuleField(pos, halfSize, 0.5);
                float cov = lgSaturate(0.5 - f.x * density);
                float4 backdrop = float4(plate.eval(px));
                if (cov <= 0.0) {
                    return half4(backdrop);
                }

                float refrDp = lgCircularProfile(-f.x, -10.5 * lift, 1.0 / 7.0);
                float4 face = sampleBelow(px + f.yz * (refrDp * density), halfSize) * cov;
                float4 below = sampleBelow(px, halfSize) * cov;

                const float INV_RING_SIGMA = 1.0 / (3.0 * 1.41421356);
                float ringD = lgCapsuleField(pos - float2(0.0, 8.0), halfSize, 0.5).x * INV_RING_SIGMA;
                float ringA = 0.10 * lgSaturate(lgGaussianCdf(ringD) - lgGaussianCdf(ringD + 4.0 * INV_RING_SIGMA));

                float4 body = lgOver(float4(0.0, 0.0, 0.0, ringA * cov), lgOver(face, below));

                float hl = inlineHighlightWeight(f, density);
                float3 baseColor = lgOver(body, backdrop).rgb;
                float3 hlColor = baseColor * (1.0 - 0.30 * hl * (3.0 - 2.0 * baseColor));
                float alpha = lgSaturate(body.a + (1.0 - body.a) * hl);
                float4 litBody = float4(max(float3(0.0), hlColor - backdrop.rgb * (1.0 - alpha)), alpha);

                float4 outColor = lgOver(litBody, backdrop);
                return half4(clamp(outColor.rgb, 0.0, 1.0), 1.0);
            }
            """;

    // tab-lens.wgsl Stage 3: warpMaterialInk (portal refraction + lifted tab ink scale).
    static final String LENS_INK = COMMON + """
            uniform shader scene;
            uniform float2 extent;
            uniform float2 center;
            uniform float density;
            uniform float lift;

            half4 main(float2 px) {
                float2 halfSize = (extent * 0.5) / density;
                float2 pos = (px - center) / density;
                float3 f = lgCapsuleField(pos, halfSize, 0.5);
                float cov = lgSaturate(0.5 - f.x * density);
                if (cov <= 0.0) return half4(0.0);

                float edgeMask = lgSaturate(0.5 + (11.2 + f.x) * density);
                float2 portalDp = f.yz * lgCircularProfile(-f.x, 14.0 * lift, 1.0 / 11.2) * edgeMask;
                float scale = mix(1.0, 1.08, lift);
                float2 samplePx = center + (px - center) / scale - portalDp * density;
                half4 ink = scene.eval(samplePx);
                return ink * half(cov);
            }
            """;

    // tab-lens.wgsl Stage 4: 7-tap oblique -15° chromatic dispersion over glass body + warped ink.
    static final String LENS_DISPERSION = COMMON + """
            uniform shader previous;
            uniform float2 extent;
            uniform float2 center;
            uniform float density;
            uniform float lift;

            half4 main(float2 px) {
                float2 halfSize = (extent * 0.5) / density;
                float2 pos = (px - center) / density;
                float3 f = lgCapsuleField(pos, halfSize, 0.5);
                float cov = lgSaturate(0.5 - f.x * density);
                float mask = lgSaturate((f.x + 14.0) / 14.0) * cov * lift;
                float4 body = float4(previous.eval(px));
                if (mask <= 0.001) return half4(body);

                const float COS15 = 0.965925826;
                const float SIN15 = -0.258819045;
                float2 rotN = float2(f.y * COS15 - f.z * SIN15, f.y * SIN15 + f.z * COS15);
                float aspect = min(extent.x / max(extent.y, 1.0), 1.6);
                float2 axisPx = float2(rotN.y * aspect, rotN.x / aspect) * (2.35 * density);

                float4 sum = float4(0.0);
                for (int i = 0; i < 7; i++) {
                    float tap = float(3 - i) / 3.0;
                    float4 c = float4(previous.eval(px + tap * axisPx));
                    float3 weights = float3(
                        max(tap, 0.0) * 0.5,
                        (1.0 - abs(tap)) / 3.0,
                        max(-tap, 0.0) * 0.5
                    );
                    sum += float4(lgUnpremultiply(c) * weights, c.a / 7.0);
                }

                float alpha = sum.a * mask;
                float4 outColor = lgOver(float4(sum.rgb * alpha, alpha), body);
                return half4(clamp(outColor.rgb, 0.0, 1.0), 1.0);
            }
            """;

    // tab-lens.wgsl Stages 5 & 6: dual-lobe vibrant rimHighlight + gamma-2.4 innerShadow
    // + external contact/drop shadow mask.
    static final String LENS_FINISH = COMMON + """
            uniform shader previous;
            uniform float2 extent;
            uniform float2 center;
            uniform float density;
            uniform float lift;
            uniform float dark;

            float rimLobes(float3 f, float density, float height, float threshold, float curvature, float amount) {
                float depth = -f.x;
                float progress = lgSaturate(depth / height);
                float profile = mix(progress < 1.0 ? 1.0 : 0.0, 1.0 - progress, curvature);
                float edge = lgSaturate(0.5 - f.x * density) * lgSaturate(0.5 + (height - depth) * density);
                float2 lobes = lgSaturate2((float2(f.z, -f.z) - float2(threshold)) / (1.0 - threshold)) * (profile * edge);
                float2 weighted = lobes / (float2(1.0) + amount * (float2(1.0) - lobes));
                return weighted.x + weighted.y;
            }

            half4 main(float2 px) {
                float2 halfSize = (extent * 0.5) / density;
                float2 pos = (px - center) / density;
                float3 fLens = lgCapsuleField(pos, halfSize, 0.5);
                float cov = lgSaturate(0.5 - fLens.x * density);

                // Outside-lens shadow (ring shadow + soft drop shadow).
                float outShadowAlpha = 0.0;
                if (cov < 1.0) {
                    const float INV_RING_SIGMA = 1.0 / (3.0 * 1.41421356);
                    float ringD = lgCapsuleField(pos - float2(0.0, 8.0), halfSize, 0.5).x * INV_RING_SIGMA;
                    float ringA = 0.10 * lgSaturate(lgGaussianCdf(ringD) - lgGaussianCdf(ringD + 4.0 * INV_RING_SIGMA));
                    float dropD = lgCapsuleField(pos - float2(0.0, 7.0), halfSize, 0.5).x;
                    float dropA = mix(0.14, 0.22, dark) * lgGaussianCdf(dropD / 8.0);
                    outShadowAlpha = lgSaturate((ringA + dropA * (1.0 - ringA)) * lift);
                }

                if (cov <= 0.0) {
                    return half4(0.0, 0.0, 0.0, outShadowAlpha);
                }

                float4 glass = float4(previous.eval(px));

                // Stage 5: Dual-lobe rim highlight with QuartzCore RIM_VIBRANCY matrix.
                float3 fRim = lgCapsuleField(pos, halfSize, 0.0);
                float specular = rimLobes(fRim, density, 1.0, 0.173648, 0.75, 0.5);
                float diffuse = rimLobes(fRim, density, 8.0, 0.615661, 1.0, 0.15);
                float weight = (1.27 * specular + 0.57 * diffuse * diffuse * diffuse) * lift;
                if (weight > 0.001) {
                    float3 rgb = lgUnpremultiply(glass);
                    float3 highlighted = clamp(
                        float3(
                            dot(rgb, float3(1.1202, -0.1894, -0.0190)),
                            dot(rgb, float3(-0.0563, 0.9871, -0.0191)),
                            dot(rgb, float3(-0.0563, -0.1893, 1.1574))
                        ) + float3(0.1471),
                        0.0, 1.0
                    );
                    float3 color = clamp(mix(rgb, highlighted, max(1.0, weight)), 0.0, 1.0);
                    float alpha = lgSaturate(weight) * glass.a;
                    glass = lgOver(float4(color * alpha, alpha), glass);
                }

                // Stage 6: Gamma-2.4 top inner shadow.
                float innerD = lgCapsuleField(pos - float2(0.0, 7.0), halfSize, 0.5).x;
                float innerShadow = 0.06 * cov * (1.0 - lgGaussianCdf(innerD / 3.0)) * lift;
                float innerAlpha = 1.0 - pow(max(1.0 - innerShadow, 1e-5), 1.0 / 2.4);
                glass = lgOver(float4(0.0, 0.0, 0.0, innerAlpha), glass);

                float4 inside = float4(clamp(glass.rgb, 0.0, 1.0), 1.0);
                float4 outside = float4(0.0, 0.0, 0.0, outShadowAlpha);
                float4 result = mix(outside, inside, cov);
                float finalA = lgSaturate(result.a);
                return half4(clamp(result.rgb, 0.0, finalA), finalA);
            }
            """;
}
