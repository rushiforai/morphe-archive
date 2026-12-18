/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from amfakh-fakh-patches (extensions/extension/.../shared/LiquidGlass.java,
 * app.fakh.extension.shared.LiquidGlass), GPL-3.0-only — same license as this project.
 * Changes: package/class name, render-node names, and comments in Portuguese.
 */
package app.morphe.extension.googletranslate;

import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

/**
 * O visual Liquid Glass de um {@link GlassButtonDrawable}: o que está atrás do botão,
 * desenhado dentro dele como backdrop (blur, Android 12+), seu rim curvando esse backdrop
 * como a borda de um vidro real e uma lente que o amplia (ambos Android 13+). Tudo na GPU:
 * as views atrás do botão são gravadas num render node, nunca lidas da tela. Uma falha
 * desliga só a parte que falhou; o botão segue com o preenchimento simples.
 */
final class LiquidGlassBackdrop {
    /** Alcance do blur, que é também quanto a gravação do backdrop passa do botão. */
    private static final float BLUR_DP = 18;
    /** O backdrop é gravado a um quarto do tamanho: o blur esconde a perda e custa um décimo sexto. */
    private static final float DOWNSAMPLE = 4;
    /** Quanto a lente amplia no centro, e quanto mais sua borda curva o backdrop. */
    private static final float CENTER_MAGNIFY = 0.10f;
    private static final float RIM_BEND = 0.14f;
    /** Quanto a borda curva da lente alcança para dentro, como fração da meia-altura da pílula. */
    private static final float LENS_BAND = 0.6f;
    /** Quanto para dentro alcança o rim espelhado do botão, como fração da meia-altura. */
    private static final float RIM_BAND = 0.42f;

    /** A lente: o backdrop desenhado maior, curvando mais perto da borda da caixa arredondada. */
    private static final String LENS_SHADER = ""
            + "uniform shader content;\n"
            + "uniform float4 box;\n"
            + "uniform float radius;\n"
            + "uniform float center;\n"
            + "uniform float rim;\n"
            + "half4 main(float2 p) {\n"
            + "  float2 mid = (box.xy + box.zw) * 0.5;\n"
            + "  float2 hs = (box.zw - box.xy) * 0.5;\n"
            + "  float2 q = abs(p - mid) - (hs - float2(radius));\n"
            + "  float d = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - radius;\n"
            + "  float inside = clamp(0.5 - d, 0.0, 1.0);\n"
            + "  if (inside <= 0.0) return half4(0.0);\n"
            + "  float edge = 1.0 - clamp(-d / max(1.0, " + LENS_BAND + " * min(hs.x, hs.y)), 0.0, 1.0);\n"
            + "  float bend = 1.0 - sqrt(1.0 - edge * edge);\n"
            + "  float2 source = mid + (p - mid) * (1.0 - center - rim * bend);\n"
            + "  return content.eval(source) * inside;\n"
            + "}\n";

    /**
     * O rim: dentro de uma faixa na borda o backdrop é espelhado na linha interna da faixa,
     * então o que passa por baixo da borda aparece de cabeça para baixo e se move ao contrário,
     * como através da borda de um vidro de verdade.
     */
    private static final String RIM_SHADER = ""
            + "uniform shader content;\n"
            + "uniform float4 box;\n"
            + "uniform float radius;\n"
            + "uniform float band;\n"
            + "half4 main(float2 p) {\n"
            + "  float2 mid = (box.xy + box.zw) * 0.5;\n"
            + "  float2 hs = (box.zw - box.xy) * 0.5;\n"
            + "  float2 q = abs(p - mid) - (hs - float2(radius));\n"
            + "  float d = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - radius;\n"
            + "  float inside = clamp(0.5 - d, 0.0, 1.0);\n"
            + "  if (inside <= 0.0) return half4(0.0);\n"
            + "  float2 side = sign(p - mid);\n"
            + "  float2 normal = q.x > 0.0 && q.y > 0.0 ? normalize(q) * side\n"
            + "      : (q.x > q.y ? float2(side.x, 0.0) : float2(0.0, side.y));\n"
            + "  float depth = max(0.0, -d);\n"
            + "  float2 source = depth < band ? p - normal * (2.0 * (band - depth)) : p;\n"
            + "  return content.eval(source) * inside;\n"
            + "}\n";

    private final float density;
    private final Path clip = new Path();
    private RenderNode backdrop;
    private RenderNode lensNode;
    private RenderNode rimNode;
    private Object lensShader;
    private Object rimShader;
    /** Onde o nó do backdrop foi desenhado pela última vez, nas coordenadas do drawable. */
    private float nodeLeft;
    private float nodeTop;
    private boolean blurBroken;
    private boolean shadersBroken;
    /** Se o backdrop está sendo gravado, para uma view atrás do botão não recursar ao se redesenhar. */
    private boolean recording;

    LiquidGlassBackdrop(float density) {
        this.density = density;
    }

    /**
     * Desenha as views atrás de {@code bar} que {@code shape} cobre, desbotadas, recortadas em
     * {@code shape} com cantos de {@code radius}, sobre um preenchimento de {@code base} onde
     * faltar backdrop. Diz se desenhou: nunca antes do Android 12, num canvas de software,
     * ou depois de uma falha.
     */
    boolean backdrop(Canvas canvas, View bar, int base, RectF shape, float radius) {
        if (blurBroken || recording || Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()) {
            return false;
        }
        recording = true;
        try {
            float pad = BLUR_DP * density;
            float scale = 1 / DOWNSAMPLE;
            int width = Math.max(1, (int) Math.ceil((shape.width() + 2 * pad) * scale));
            int height = Math.max(1, (int) Math.ceil((shape.height() + 2 * pad) * scale));
            RenderNode node = backdrop;
            if (node == null) {
                node = new RenderNode("translate-glass-backdrop");
                // Um pouco mais de cor, como se o vidro puxasse cor do que está atrás dele.
                ColorMatrix saturate = new ColorMatrix();
                saturate.setSaturation(1.5f);
                float blur = pad * scale;
                node.setRenderEffect(RenderEffect.createChainEffect(
                        RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(saturate)),
                        RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP)));
                backdrop = node;
            }
            node.setPosition(0, 0, width, height);
            nodeLeft = shape.left - pad;
            nodeTop = shape.top - pad;
            Canvas into = node.beginRecording(width, height);
            try {
                into.scale(scale, scale);
                into.translate(-nodeLeft, -nodeTop);
                // Views totalmente fora da faixa que o vidro mostra são puladas na gravação.
                into.clipRect(nodeLeft, nodeTop, nodeLeft + width * DOWNSAMPLE, nodeTop + height * DOWNSAMPLE);
                into.drawColor(base);
                drawBehind(into, bar);
            } finally {
                node.endRecording();
            }
            clip.rewind();
            clip.addRoundRect(shape, radius, radius, Path.Direction.CW);
            int saved = canvas.save();
            canvas.clipPath(clip);
            canvas.translate(nodeLeft, nodeTop);
            canvas.scale(DOWNSAMPLE, DOWNSAMPLE);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(saved);
            return true;
        } catch (Throwable failure) {
            blurBroken = true;
            return false;
        } finally {
            recording = false;
        }
    }

    /** Curva o backdrop na borda de {@code shape}, como a borda de um vidro. Android 13+. */
    void rim(Canvas canvas, RectF shape, float radius, int width, int height) {
        RuntimeShader shader = shader(true);
        if (shader == null) return;
        shader.setFloatUniform("band", RIM_BAND * Math.min(shape.width(), shape.height()) / 2);
        rimNode = bend(canvas, rimNode, shader, shape, radius, width, height);
    }

    /** Amplia o backdrop sob {@code shape}, mais perto da borda, como uma lente. Android 13+. */
    void lens(Canvas canvas, RectF shape, float radius, int width, int height) {
        RuntimeShader shader = shader(false);
        if (shader == null) return;
        shader.setFloatUniform("center", CENTER_MAGNIFY);
        shader.setFloatUniform("rim", RIM_BEND);
        lensNode = bend(canvas, lensNode, shader, shape, radius, width, height);
    }

    /** O shader do rim ou da lente, criado uma vez; null onde shaders não rodam ou após falha. */
    private RuntimeShader shader(boolean rim) {
        if (shadersBroken || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null;
        try {
            if (rim && rimShader == null) rimShader = new RuntimeShader(RIM_SHADER);
            if (!rim && lensShader == null) lensShader = new RuntimeShader(LENS_SHADER);
            return (RuntimeShader) (rim ? rimShader : lensShader);
        } catch (Throwable failure) {
            shadersBroken = true;
            return null;
        }
    }

    /** Desenha o backdrop através de {@code shader} sobre {@code shape}, usando {@code layer} ou um nó novo. */
    private RenderNode bend(Canvas canvas, RenderNode layer, RuntimeShader shader, RectF shape, float radius,
            int width, int height) {
        if (width <= 0 || height <= 0) return layer;
        try {
            if (layer == null) layer = new RenderNode("translate-glass-bend");
            shader.setFloatUniform("box", shape.left, shape.top, shape.right, shape.bottom);
            shader.setFloatUniform("radius", Math.max(0, radius));
            layer.setPosition(0, 0, width, height);
            layer.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
            Canvas into = layer.beginRecording(width, height);
            try {
                into.translate(nodeLeft, nodeTop);
                into.scale(DOWNSAMPLE, DOWNSAMPLE);
                into.drawRenderNode(backdrop);
            } finally {
                layer.endRecording();
            }
            canvas.drawRenderNode(layer);
        } catch (Throwable failure) {
            shadersBroken = true;
        }
        return layer;
    }

    /**
     * Se uma view que a janela desenha antes de {@code bar} mudou desde o último desenho, então
     * o backdrop precisa ser gravado de novo. Só é perguntado por um tempo curto após um toque,
     * nunca numa tela parada.
     */
    static boolean behindChanged(View bar) {
        View branch = bar;
        while (branch.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) branch.getParent();
            int index = parent.indexOfChild(branch);
            for (int i = 0; i < index; i++) {
                View view = parent.getChildAt(i);
                if (view.getVisibility() == View.VISIBLE && view.isDirty()) return true;
            }
            branch = parent;
        }
        return false;
    }

    /**
     * Desenha em {@code canvas}, nas coordenadas de {@code bar}, toda view que a janela desenha
     * antes dele: em cada nível até a janela, os irmãos anteriores ao ramo do botão, do nível
     * mais externo ao mais interno como a janela os desenha. Um SurfaceView fica de fora, pois
     * seu vídeo é uma camada sob a janela que views não conseguem desenhar.
     */
    private static void drawBehind(Canvas canvas, View bar) {
        ArrayList<ViewGroup> parents = new ArrayList<>();
        ArrayList<View> branches = new ArrayList<>();
        for (View branch = bar; branch.getParent() instanceof ViewGroup; branch = (ViewGroup) branch.getParent()) {
            parents.add((ViewGroup) branch.getParent());
            branches.add(branch);
        }
        // Onde fica o canto superior esquerdo de cada pai, medido a partir do botão.
        float[] xs = new float[parents.size()];
        float[] ys = new float[parents.size()];
        float x = 0;
        float y = 0;
        for (int level = 0; level < parents.size(); level++) {
            x -= branches.get(level).getLeft() + branches.get(level).getTranslationX() - parents.get(level).getScrollX();
            y -= branches.get(level).getTop() + branches.get(level).getTranslationY() - parents.get(level).getScrollY();
            xs[level] = x;
            ys[level] = y;
        }
        for (int level = parents.size() - 1; level >= 0; level--) {
            ViewGroup parent = parents.get(level);
            int index = parent.indexOfChild(branches.get(level));
            for (int i = 0; i < index; i++) {
                View view = parent.getChildAt(i);
                if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0 || view instanceof SurfaceView) continue;
                int saved = canvas.save();
                canvas.translate(xs[level] + view.getLeft() - parent.getScrollX(),
                        ys[level] + view.getTop() - parent.getScrollY());
                if (!view.getMatrix().isIdentity()) canvas.concat(view.getMatrix());
                canvas.translate(-view.getScrollX(), -view.getScrollY());
                view.draw(canvas);
                canvas.restoreToCount(saved);
            }
        }
    }
}
