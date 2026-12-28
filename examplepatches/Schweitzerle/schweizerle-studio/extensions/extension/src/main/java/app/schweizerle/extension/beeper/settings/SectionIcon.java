package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Hand-drawn line icons on a shared 24-unit grid. */
final class SectionIcon extends View {
    enum Glyph {
        LOOKS, INBOX, CHAT, MENU, PICTURE, HEADER, LIST, DECOR, BUBBLES, MOMENTS, DETAILS, TILES, POPUP,
        UNDO, REDO, NEXT, THEME
    }

    private final Glyph glyph;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    SectionIcon(Context context, Glyph glyph) {
        super(context);
        this.glyph = glyph;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(1.7f);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(Math.min(getWidth(), getHeight()), 23 * getResources().getDisplayMetrics().density);
        canvas.save();
        canvas.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
        canvas.scale(size / 24, size / 24);
        line.setColor(isSelected() ? Palette.ACCENT : Palette.MUTED);
        path.rewind();
        switch (glyph) {
            case LOOKS:
                canvas.drawCircle(8, 14, 6, line);
                canvas.drawCircle(16, 14, 6, line);
                canvas.drawCircle(12, 8, 6, line);
                break;
            case LIST:
                for (int i = 0; i < 3; i++) {
                    float y = 5 + i * 7;
                    canvas.drawCircle(4, y, 1.4f, line);
                    canvas.drawLine(10, y, i == 2 ? 17 : 21, y, line);
                }
                break;
            case HEADER:
                rect.set(3, 3, 21, 21);
                canvas.drawRoundRect(rect, 4, 4, line);
                canvas.drawLine(3, 10, 21, 10, line);
                canvas.drawLine(7, 6.5f, 12, 6.5f, line);
                break;
            case DECOR:
                // A blossom with five petals.
                canvas.drawCircle(12, 12, 1.6f, line);
                for (int i = 0; i < 5; i++) {
                    canvas.drawOval(9.2f, 2.4f, 14.8f, 9.4f, line);
                    canvas.rotate(72, 12, 12);
                }
                break;
            case DETAILS:
                // A message with a reaction at its corner, and somebody typing in it.
                rect.set(2.5f, 3.5f, 21.5f, 16);
                canvas.drawRoundRect(rect, 4, 4, line);
                for (int i = 0; i < 3; i++) canvas.drawCircle(8 + 4 * i, 9.6f, .5f, line);
                canvas.drawCircle(8, 19.2f, 2.8f, line);
                break;
            case MOMENTS:
                // The sun over the horizon of a new day.
                canvas.drawLine(2.5f, 17, 21.5f, 17, line);
                canvas.drawArc(7, 9.5f, 17, 19.5f, 180, 180, false, line);
                canvas.drawLine(12, 3, 12, 6, line);
                canvas.drawLine(4.6f, 7, 6.7f, 9.1f, line);
                canvas.drawLine(19.4f, 7, 17.3f, 9.1f, line);
                canvas.drawLine(7.5f, 21, 16.5f, 21, line);
                break;
            case TILES:
                for (int i = 0; i < 3; i++) canvas.drawRoundRect(3, 3 + 6.6f * i, 21, 7.6f + 6.6f * i, 2, 2, line);
                break;
            case POPUP:
                rect.set(8, 3, 21, 19);
                canvas.drawRoundRect(rect, 3.5f, 3.5f, line);
                canvas.drawLine(11.5f, 8, 17.5f, 8, line);
                canvas.drawLine(11.5f, 13.5f, 17.5f, 13.5f, line);
                canvas.drawLine(3, 6, 3, 21, line);
                break;
            case INBOX:
                // A tray with a dip in the middle.
                rect.set(3, 4, 21, 20);
                canvas.drawRoundRect(rect, 4, 4, line);
                path.moveTo(3, 13.5f);
                path.lineTo(8, 13.5f);
                path.cubicTo(8.8f, 17, 15.2f, 17, 16, 13.5f);
                path.lineTo(21, 13.5f);
                break;
            case CHAT:
                // A speech bubble with its tail at the lower left.
                path.moveTo(7, 20.5f);
                path.lineTo(7, 17);
                path.cubicTo(1.5f, 16, 1.5f, 4, 9, 4);
                path.lineTo(15, 4);
                path.cubicTo(23, 4, 23, 17, 15, 17);
                path.lineTo(11, 17);
                path.close();
                break;
            case MENU:
                canvas.drawLine(4, 6, 20, 6, line);
                canvas.drawLine(4, 12, 20, 12, line);
                canvas.drawLine(4, 18, 14, 18, line);
                break;
            case NEXT:
                path.moveTo(9.5f, 6.5f);
                path.lineTo(15, 12);
                path.lineTo(9.5f, 17.5f);
                break;
            case BUBBLES:
                rect.set(2, 4, 16, 11);
                canvas.drawRoundRect(rect, 3.5f, 3.5f, line);
                rect.set(8, 14, 22, 21);
                canvas.drawRoundRect(rect, 3.5f, 3.5f, line);
                break;
            case PICTURE:
                rect.set(2, 3, 22, 21);
                canvas.drawRoundRect(rect, 4, 4, line);
                canvas.drawCircle(8, 9, 2, line);
                path.moveTo(5, 20);
                path.lineTo(15, 10);
                path.lineTo(22, 17);
                break;
            case UNDO:
            case REDO:
                if (glyph == Glyph.REDO) canvas.scale(-1, 1, 12, 12);
                path.moveTo(8, 4);
                path.lineTo(3, 9);
                path.lineTo(8, 14);
                path.moveTo(3, 9);
                path.lineTo(15, 9);
                path.cubicTo(22, 9, 22, 19, 15, 19);
                path.lineTo(10, 19);
                break;
            case THEME:
                // A sun by day, a crescent by night. Selected means dark.
                if (isSelected()) {
                    path.moveTo(20, 14.2f);
                    path.cubicTo(13, 17.5f, 6.5f, 11, 9.8f, 4);
                    path.cubicTo(-.5f, 8, 3, 21, 12.4f, 21);
                    path.cubicTo(16, 21, 19, 18, 20, 14.2f);
                    path.close();
                } else {
                    canvas.drawCircle(12, 12, 4.2f, line);
                    for (int i = 0; i < 8; i++) {
                        canvas.drawLine(12, 2.6f, 12, 4.6f, line);
                        canvas.rotate(45, 12, 12);
                    }
                }
                break;
        }
        canvas.drawPath(path, line);
        canvas.restore();
    }
}
