package app.voidhack.extension.applemusic.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.util.LruCache;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

public final class GlassHaze {
    public interface Node {
        void glassRefreshHaze();
    }

    private static final Set<Node> nodes = Collections.newSetFromMap(new WeakHashMap<>());
    private static final LruCache<List<?>, RenderEffect> effects = new LruCache<>(16);

    private GlassHaze() {}

    public static void track(Node node) {
        nodes.add(node);
    }

    static void refresh() {
        for (Node node : nodes) node.glassRefreshHaze();
    }

    public static RenderEffect create(Context context, float blurDp, float scale, long size, long offset) {
        if (Build.VERSION.SDK_INT < 33 || !Float.isFinite(scale) || scale <= 0f) return null;
        float density = context.getResources().getDisplayMetrics().density;
        float width = Float.intBitsToFloat((int) (size >>> 32));
        float height = Float.intBitsToFloat((int) size);
        float left = Float.intBitsToFloat((int) (offset >>> 32));
        float top = Float.intBitsToFloat((int) offset);
        if (!GlassTabletPolicy.isHazeControl(blurDp, width / density, height / density)
                || !Float.isFinite(left) || !Float.isFinite(top)) return null;
        boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return effect(width * scale, height * scale, left * scale, top * scale, density * scale, dark,
                GlassPreferences.load(context));
    }

    static RenderEffect effect(float width, float height, float left, float top, float pixels, boolean dark,
                               GlassAppearance appearance) {
        if (Build.VERSION.SDK_INT < 33) return null;
        List<?> key = List.of(width, height, left, top, pixels, dark, appearance);
        RenderEffect cached = effects.get(key);
        if (cached != null) return cached;
        try {
            RuntimeShader shader = new RuntimeShader(GlassShaders.HAZE);
            shader.setFloatUniform("extent", width, height);
            shader.setFloatUniform("captureSize", width + left, height + top);
            shader.setFloatUniform("center", left + width / 2f, top + height / 2f);
            shader.setFloatUniform("cornerRadius", Math.min(width, height) / 2f);
            shader.setFloatUniform("density", pixels);
            shader.setFloatUniform("dark", dark ? 1f : 0f);
            shader.setFloatUniform("blurScale", appearance.blurScale);
            shader.setFloatUniform("tint", appearance.tint);
            shader.setFloatUniform("light", -0.35f, -0.85f);
            float blur = 2f * pixels * appearance.blurScale;
            RenderEffect effect = RenderEffect.createRuntimeShaderEffect(shader, "scene");
            if (blur > 0f) {
                effect = RenderEffect.createChainEffect(effect, RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP));
            }
            effects.put(key, effect);
            return effect;
        } catch (IllegalArgumentException exception) {
            PatchLog.w(LiquidGlass.TAG, "Using native control background", exception);
            return null;
        }
    }
}
