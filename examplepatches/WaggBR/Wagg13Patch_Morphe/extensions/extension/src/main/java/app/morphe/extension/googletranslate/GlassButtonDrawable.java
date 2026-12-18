/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from amfakh-fakh-patches (extensions/extension/.../shared/GlassCapsule.java,
 * app.fakh.extension.shared.GlassCapsule), GPL-3.0-only. Changes: single-shape capsule
 * (no sliding pill/layout), sphere mode for the dictation button, diagonal sheen, and
 * comments in Portuguese.
 */
package app.morphe.extension.googletranslate;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

/**
 * Fundo de vidro para um botão da tela principal do Tradutor (pílulas de idioma, bolhas
 * laterais e o botão de microfone), no visual da foto de referência: cápsula/círculo
 * translúcido sobre o fundo, com o backdrop desfoqueado dentro, faixa de luz ao longo da
 * borda, brilho especular no topo e um brilho diagonal no canto superior esquerdo.
 *
 * Modo esfera (microfone): preenchimento na cor primária mais opaco, com o brilho elevado
 * de uma bolha de vidro colorida por cima.
 */
final class GlassButtonDrawable extends Drawable {

    /** Por quanto tempo após um toque o backdrop acompanha a tela (além do fim de um fling). */
    private static final long STIR_MS = 2000;
    /** Opacidade do preenchimento simples (sem backdrop), 0 a 1. */
    private static final float FILL_ALPHA = 0.85f;
    /** Quantas camadas da faixa de luz interna do bisel são desenhadas, cada uma menos fundo. */
    private static final int BAND_STEPS = 4;
    /** Quanto a faixa alcança para dentro ao longo dos lados longos e curtos, em dp. */
    private static final float BAND_LONG_DP = 3.5f;
    private static final float BAND_SHORT_DP = 1;

    private final float density;
    private final boolean sphere;
    private final RectF rect = new RectF();
    private final Path shape = new Path();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path band = new Path();
    private final Path bandInner = new Path();
    private final RectF bandRect = new RectF();
    private final Paint bevelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleSheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleRim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint diagonal = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** A cor do preenchimento, opaca (a translucidez vem dos alphas de desenho). */
    private final int base;
    private final boolean light;
    private final LiquidGlassBackdrop glass;
    /** O botão cujos frames redesenham o backdrop; o listener não faz nada com o visual desligado. */
    private View watched;
    /** Até quando (uptime) o backdrop acompanha o que muda atrás do botão. */
    private long stirredUntil;
    /** Desenha o backdrop mais uma vez quando o tempo pós-toque acaba. */
    private final Runnable settle = this::invalidateSelf;

    GlassButtonDrawable(int base, float density, boolean sphere) {
        this.base = base | 0xFF000000;
        this.density = density;
        this.sphere = sphere;
        light = Color.red(base) + Color.green(base) + Color.blue(base) > 3 * 128;
        glass = new LiquidGlassBackdrop(density);
        fill.setColor(Color.argb(Math.round(255 * FILL_ALPHA),
                Color.red(base), Color.green(base), Color.blue(base)));
        fill.setShadowLayer(2 * density, 0, 1 * density, 0x14000000);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(density);
        bevelPaint.setStyle(Paint.Style.STROKE);
        bubbleRim.setStyle(Paint.Style.STROKE);
        bandPaint.setStyle(Paint.Style.FILL);
    }

    /** Faz o backdrop acompanhar a tela por {@link #STIR_MS}: um toque inicia rolagem/fling/página nova. */
    void stir() {
        View bar = watched;
        if (bar == null) return;
        stirredUntil = SystemClock.uptimeMillis() + STIR_MS;
        bar.removeCallbacks(settle);
        bar.postDelayed(settle, STIR_MS);
    }

    @Override
    public void draw(Canvas canvas) {
        rect.set(getBounds());
        if (rect.width() <= 0 || rect.height() <= 0) return;
        float radius = Math.min(rect.width(), rect.height()) / 2;

        View bar = getCallback() instanceof View ? (View) getCallback() : null;
        if (bar != null && bar != watched) {
            watched = bar;
            stir();
            bar.getViewTreeObserver().addOnPreDrawListener(() -> {
                if (SystemClock.uptimeMillis() < stirredUntil
                        && LiquidGlassBackdrop.behindChanged(bar)) {
                    bar.invalidate();
                }
                return true;
            });
        }

        boolean blurred = bar != null && glass.backdrop(canvas, bar, base, rect, radius);
        if (blurred) {
            glass.rim(canvas, rect, radius, getBounds().width(), getBounds().height());
            // Sobre o blur a tinta é mais leve, para o que está atrás aparecer através dela.
            tint.setColor(Color.argb(sphere ? 0xB8 : (light ? 0xA6 : 0x70),
                    Color.red(base), Color.green(base), Color.blue(base)));
            canvas.drawRoundRect(rect, radius, radius, tint);
        } else {
            canvas.drawRoundRect(rect, radius, radius, fill);
        }

        // Brilho diagonal no canto superior esquerdo, como na foto de referência.
        diagonal.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                new int[] {light ? 0x33FFFFFF : (sphere ? 0x59FFFFFF : 0x40FFFFFF), Color.TRANSPARENT},
                new float[] {0, 0.62f}, Shader.TileMode.CLAMP));
        int saved = canvas.save();
        shape.rewind();
        shape.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(shape);
        canvas.drawRect(rect, diagonal);
        canvas.restoreToCount(saved);

        // Sheen vertical: claro no topo sobre página escura, sombreia o fundo sobre página clara.
        sheen.setShader(sphere
                ? new LinearGradient(0, rect.top, 0, rect.centerY(),
                        light ? 0x66FFFFFF : 0x59FFFFFF, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                : new LinearGradient(0, rect.top, 0, rect.bottom, light
                        ? new int[] {0x33FFFFFF, 0x0A000000}
                        : new int[] {0x1FFFFFFF, Color.TRANSPARENT},
                        new float[] {0, 0.55f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, sheen);

        if (sphere) {
            bubble(canvas, radius);
        } else if (light) {
            hairline(canvas, radius);
        } else {
            band(canvas, radius);
            specular(canvas, radius);
        }
    }

    /** A espessura do bisel em página escura: faixa de luz dentro da borda, ao longo dos lados longos. */
    private void band(Canvas canvas, float radius) {
        float ratio = rect.width() / Math.max(1, rect.height());
        float wide = (ratio > 1.15f || ratio < 1 / 1.15f ? BAND_LONG_DP : (BAND_LONG_DP + BAND_SHORT_DP) / 2) * density;
        float narrow = (ratio > 1.15f || ratio < 1 / 1.15f ? BAND_SHORT_DP : (BAND_LONG_DP + BAND_SHORT_DP) / 2) * density;
        float across = ratio >= 1 ? 0 : wide;
        float along = ratio >= 1 ? wide : 0;
        bandPaint.setColor(Color.argb(0x14, 255, 255, 255));
        for (int i = 1; i <= BAND_STEPS; i++) {
            float x = across * i / BAND_STEPS;
            float y = along * i / BAND_STEPS;
            band.rewind();
            band.addRoundRect(rect, radius, radius, Path.Direction.CW);
            bandRect.set(rect.left + x, rect.top + y, rect.right - x, rect.bottom - y);
            float inner = Math.max(0, radius - Math.max(x, y));
            bandInner.rewind();
            bandInner.addRoundRect(bandRect, inner, inner, Path.Direction.CW);
            band.op(bandInner, Path.Op.DIFFERENCE);
            canvas.drawPath(band, bandPaint);
        }
    }

    /**
     * A luz pega na borda do vidro em página escura, como na foto: brilhante no canto superior
     * esquerdo, sumindo ao longo do topo, e um brilho azulado no canto inferior direito.
     */
    private void specular(Canvas canvas, float radius) {
        float stroke = Math.max(1f, density * 0.75f);
        float half = stroke / 2;
        bevelPaint.setStrokeWidth(stroke);
        bevelPaint.setColor(Color.WHITE);
        bevelPaint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                new int[] {0xD9FFFFFF, 0x59FFFFFF, 0x1FFFFFFF, 0x59A8C8FF},
                new float[] {0, 0.42f, 0.72f, 1}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect.left + half, rect.top + half, rect.right - half, rect.bottom - half,
                Math.max(0, radius - half), Math.max(0, radius - half), bevelPaint);
    }

    /** A borda do vidro em página clara: hairline cinza, mais fraca no topo onde a luz cai. */
    private void hairline(Canvas canvas, float radius) {
        float half = density / 2;
        bevelPaint.setStrokeWidth(density);
        bevelPaint.setColor(Color.BLACK);
        bevelPaint.setShader(new LinearGradient(0, rect.top, 0, rect.bottom, 0x0D000000, 0x1F000000, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect.left + half, rect.top + half, rect.right - half, rect.bottom - half,
                Math.max(0, radius - half), Math.max(0, radius - half), bevelPaint);
    }

    /** O visual elevado da bolha de vidro: luz no topo sumindo até o meio e rim branco degradê. */
    private void bubble(Canvas canvas, float radius) {
        float stroke = Math.max(1, 1.25f * density);
        bubbleRim.setStrokeWidth(stroke);
        bubbleRim.setShader(new LinearGradient(0, rect.top, 0, rect.bottom,
                light ? 0xE6FFFFFF : 0xB0FFFFFF, light ? 0x4DFFFFFF : 0x28FFFFFF, Shader.TileMode.CLAMP));
        float half = stroke / 2;
        RectF inner = new RectF(rect.left + half, rect.top + half, rect.right - half, rect.bottom - half);
        canvas.drawRoundRect(inner, Math.max(0, radius - half), Math.max(0, radius - half), bubbleRim);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
