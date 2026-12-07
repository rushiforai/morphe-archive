package app.instatube.extension;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Ícones das abas no modo Instagram, desenhados em código.
 *
 * A extensão do patch é só código (não leva arquivos de recurso), então os ícones
 * são desenhados com Canvas numa grade de 24x24, como um vector drawable.
 *
 * A cor é sempre a cor ATUAL do rótulo da aba: o YouTube troca o tema da barra
 * (escura no Shorts, clara no Início) e a seleção, e o rótulo acompanha. Guardar
 * uma cor fixa deixava o ícone branco numa barra branca (invisível).
 */
final class TabIconDrawable extends Drawable {

    static final int REELS = 0;
    static final int CHAT = 1;

    private final int kind;
    private final int sizePx;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    private ColorStateList colors;
    private int alpha = 255;
    private final java.lang.ref.WeakReference<android.widget.TextView> labelRef;

    TabIconDrawable(int kind, int sizePx, ColorStateList fallbackColors, android.widget.TextView label) {
        this.kind = kind;
        this.labelRef = new java.lang.ref.WeakReference<>(label);
        this.sizePx = sizePx;
        this.colors = fallbackColors != null
                ? fallbackColors
                : ColorStateList.valueOf(0xFFFFFFFF);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.8f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
        updateColor(getState());
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        android.widget.TextView label = labelRef.get();
        if (label != null) applyColor(label.getCurrentTextColor());

        canvas.save();
        canvas.translate(b.left, b.top);
        canvas.scale(b.width() / 24f, b.height() / 24f);

        if (kind == REELS) {
            // Quadrado arredondado tipo claquete, com faixa no topo e "play" no meio.
            rect.set(3f, 3f, 21f, 21f);
            canvas.drawRoundRect(rect, 4f, 4f, stroke);
            canvas.drawLine(3.5f, 8.5f, 20.5f, 8.5f, stroke);
            canvas.drawLine(8.5f, 3.5f, 11f, 8.5f, stroke);
            canvas.drawLine(13.5f, 3.5f, 16f, 8.5f, stroke);
            path.reset();
            path.moveTo(10f, 11.5f);
            path.lineTo(10f, 17.5f);
            path.lineTo(15f, 14.5f);
            path.close();
            canvas.drawPath(path, fill);
        } else {
            // Balão de conversa com três pontinhos.
            path.reset();
            rect.set(3f, 3.5f, 21f, 19.5f);
            path.addArc(rect, 140f, 340f);
            path.lineTo(4f, 20.5f);
            path.close();
            canvas.drawPath(path, stroke);
            canvas.drawCircle(8f, 11.5f, 1.2f, fill);
            canvas.drawCircle(12f, 11.5f, 1.2f, fill);
            canvas.drawCircle(16f, 11.5f, 1.2f, fill);
        }
        canvas.restore();
    }

    private void updateColor(int[] state) {
        applyColor(colors.getColorForState(state, colors.getDefaultColor()));
    }

    private void applyColor(int color) {
        int a = (alphaOf(color) * alpha) / 255;
        int c = (color & 0x00FFFFFF) | (a << 24);
        stroke.setColor(c);
        fill.setColor(c);
    }

    private static int alphaOf(int color) {
        return color >>> 24;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        updateColor(state);
        invalidateSelf();
        return true;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    public void setTintList(ColorStateList tint) {
        if (tint != null) {
            colors = tint;
            updateColor(getState());
            invalidateSelf();
        }
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        updateColor(getState());
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        stroke.setColorFilter(colorFilter);
        fill.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return sizePx;
    }

    @Override
    public int getIntrinsicHeight() {
        return sizePx;
    }
}
