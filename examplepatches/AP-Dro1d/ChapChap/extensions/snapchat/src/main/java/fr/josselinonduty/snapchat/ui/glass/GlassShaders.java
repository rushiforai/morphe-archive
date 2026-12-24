package fr.josselinonduty.snapchat.ui.glass;

import android.annotation.TargetApi;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.util.Log;

/** AGSL shader helpers ported from hxreborn/morphe-patches shared glass (GPL-3.0). */
final class GlassShaders {
    static final String ROUNDED_RECT_FUNCTIONS =
            "float sdRoundedRect(float2 point, float2 halfSize, float cornerRadius) {\n" +
            "    float2 corner = abs(point) - (halfSize - float2(cornerRadius));\n" +
            "    return length(max(corner, 0.0)) - cornerRadius + min(max(corner.x, corner.y), 0.0);\n" +
            "}\n" +
            "float2 gradRoundedRect(float2 point, float2 halfSize, float cornerRadius) {\n" +
            "    float2 corner = abs(point) - (halfSize - float2(cornerRadius));\n" +
            "    if (corner.x >= 0.0 || corner.y >= 0.0) {\n" +
            "        float2 outside = max(corner, 0.0);\n" +
            "        float reach = length(outside);\n" +
            "        return (reach > 0.0) ? sign(point) * outside / reach : float2(0.0);\n" +
            "    }\n" +
            "    float alongX = step(corner.y, corner.x);\n" +
            "    return sign(point) * float2(alongX, 1.0 - alongX);\n" +
            "}\n";

    private static final String LOG_TAG = "ChapChapGlass";

    private GlassShaders() {}

    static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    static RuntimeShader compile(String program) {
        try {
            return new RuntimeShader(program);
        } catch (Throwable ex) {
            Log.w(LOG_TAG, "Glass shader did not compile, drawing without it", ex);
            return null;
        }
    }
}
