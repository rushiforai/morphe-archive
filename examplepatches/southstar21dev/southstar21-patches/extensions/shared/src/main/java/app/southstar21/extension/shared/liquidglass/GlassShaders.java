package app.southstar21.extension.shared.liquidglass;

/**
 * AGSL pieces the glass bars' shaders in both apps are put together from. Each is a whole
 * function, or a block of a main body that names the variables it reads and writes.
 */
public final class GlassShaders {
    private GlassShaders() {
    }

    /** {@code sdRoundRect(p, b, r)}: distance from {@code p} to a rounded rect of half size b, corner radius r. */
    public static final String SD_ROUND_RECT =
            "float sdRoundRect(float2 p, float2 b, float r) {\n" +
            "  float2 q = abs(p) - b + r;\n" +
            "  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
            "}\n";

    /**
     * Kyant0/AndroidLiquidGlass's (Apache-2.0) {@code sdRoundedRect}, {@code gradSdRoundedRect}
     * and {@code circleMap}, for its lens.
     */
    public static final String KYANT_ROUNDED_RECT =
            "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {\n" +
            "  float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n" +
            "  float outside = length(max(cornerCoord, 0.0)) - radius;\n" +
            "  float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);\n" +
            "  return outside + inside;\n" +
            "}\n" +

            // As Kyant's, but never zero length: on the drop's center row (coord.y == 0) Kyant's
            // normalizes a zero vector and sign(0) is 0, and the NaN drew a black line.
            "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {\n" +
            "  float2 s = float2(coord.x < 0.0 ? -1.0 : 1.0, coord.y < 0.0 ? -1.0 : 1.0);\n" +
            "  float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n" +
            "  float2 outside = max(cornerCoord, 0.0);\n" +
            "  float len = length(outside);\n" +
            "  if ((cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) && len > 1e-4) {\n" +
            "    return s * (outside / len);\n" +
            "  }\n" +
            "  float gradX = step(cornerCoord.y, cornerCoord.x);\n" +
            "  return s * float2(gradX, 1.0 - gradX);\n" +
            "}\n" +

            "float circleMap(float x) {\n" +
            "  return 1.0 - sqrt(1.0 - x * x);\n" +
            "}\n";

    /**
     * Kyant's refraction with seven-tap dispersion (its RoundedRectRefractionWithDispersion
     * shader), as a block of main: reads {@code content}, {@code c}, {@code sd}, {@code base},
     * {@code grad}, {@code halfSize} and the uniforms {@code band}, {@code amount} and
     * {@code chromaticAberration}; declares and fills {@code half4 color}.
     */
    public static final String KYANT_REFRACTION =
            "  half4 color = half4(0.0);\n" +
            "  if (-sd >= band) {\n" +
            "    color = content.eval(base);\n" +
            "  } else {\n" +
            "    float d = circleMap(1.0 - -min(sd, 0.0) / band) * amount;\n" +
            "    float2 refracted = base + d * grad;\n" +
            "    float intensity = chromaticAberration * ((c.x * c.y) / (halfSize.x * halfSize.y));\n" +
            "    float2 dispersed = d * grad * intensity;\n" +
            "    half4 red = content.eval(refracted + dispersed);\n" +
            "    color.r += red.r / 3.5; color.a += red.a / 7.0;\n" +
            "    half4 orange = content.eval(refracted + dispersed * (2.0 / 3.0));\n" +
            "    color.r += orange.r / 3.5; color.g += orange.g / 7.0; color.a += orange.a / 7.0;\n" +
            "    half4 yellow = content.eval(refracted + dispersed * (1.0 / 3.0));\n" +
            "    color.r += yellow.r / 3.5; color.g += yellow.g / 3.5; color.a += yellow.a / 7.0;\n" +
            "    half4 green = content.eval(refracted);\n" +
            "    color.g += green.g / 3.5; color.a += green.a / 7.0;\n" +
            "    half4 cyan = content.eval(refracted - dispersed * (1.0 / 3.0));\n" +
            "    color.g += cyan.g / 3.5; color.b += cyan.b / 3.0; color.a += cyan.a / 7.0;\n" +
            "    half4 blue = content.eval(refracted - dispersed * (2.0 / 3.0));\n" +
            "    color.b += blue.b / 3.0; color.a += blue.a / 7.0;\n" +
            "    half4 purple = content.eval(refracted - dispersed);\n" +
            "    color.r += purple.r / 7.0; color.b += purple.b / 3.0; color.a += purple.a / 7.0;\n" +
            "  }\n";
}
