package app.voidhack.extension.applemusic.smartplaylist;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** All symbols share a 20-unit view box and rounded stroke terminals. */
final class SmartPlaylistIcon extends Drawable {
    enum Symbol {
        BACK, HELP, SEARCH, CLEAR, PLAY, SHUFFLE, EDIT, DELETE, LIST, ADD, SMART, GEAR,
        COMBINE, SHARED, MINUS, NOTE, PHOTO, CHECK, SORT, PIN, UNPIN, BACKUP, RESTORE
    }

    private final Symbol symbol;
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path right = new Path();

    SmartPlaylistIcon(Symbol symbol, int color, int size) {
        this.symbol = symbol;
        pen.setColor(color);
        pen.setStrokeCap(Paint.Cap.ROUND);
        pen.setStrokeJoin(Paint.Join.ROUND);
        setBounds(0, 0, size, size);
    }

    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(getBounds().width() / 20f, getBounds().height() / 20f);
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(1.8f);
        path.rewind();
        switch (symbol) {
            case BACK:
                line(c, 3, 10, 17, 10);
                chevron(c, 3, 10, -6);
                break;
            case HELP:
                path.moveTo(6, 6);
                path.cubicTo(6, .8f, 14, .9f, 14, 6);
                path.cubicTo(14, 9.2f, 10, 9, 10, 12);
                c.drawPath(path, pen);
                pen.setStrokeWidth(2.5f);
                c.drawPoint(10, 16.5f, pen);
                break;
            case SEARCH:
                c.drawCircle(8.3f, 8.3f, 6.2f, pen);
                line(c, 13, 13, 18, 18);
                break;
            case CLEAR:
                line(c, 5, 5, 15, 15);
                line(c, 5, 15, 15, 5);
                break;
            case PLAY:
                path.moveTo(5, 3);
                path.lineTo(17, 10);
                path.lineTo(5, 17);
                path.close();
                pen.setStyle(Paint.Style.FILL_AND_STROKE);
                c.drawPath(path, pen);
                break;
            case SHUFFLE:
                for (int i = 0; i < 2; i++) {
                    path.moveTo(2, 5);
                    path.cubicTo(9, 5, 10, 15, 15, 15);
                    path.lineTo(18, 15);
                    c.drawPath(path, pen);
                    chevron(c, 18, 15, 2.7f);
                    c.scale(1, -1, 10, 10);
                    path.rewind();
                }
                break;
            case EDIT:
                path.moveTo(2, 18);
                path.lineTo(3, 14);
                path.lineTo(14.5f, 2.5f);
                path.quadTo(17.7f, 1, 18, 5.5f);
                path.lineTo(6, 17);
                path.close();
                c.drawPath(path, pen);
                line(c, 12, 5, 15, 8);
                break;
            case DELETE:
                line(c, 2.5f, 5, 17.5f, 5);
                line(c, 8, 2, 12, 2);
                path.moveTo(4.5f, 5);
                path.lineTo(5.4f, 17.5f);
                path.lineTo(14.6f, 17.5f);
                path.lineTo(15.5f, 5);
                path.close();
                c.drawPath(path, pen);
                line(c, 8.5f, 8.5f, 8.5f, 14);
                line(c, 11.5f, 8.5f, 11.5f, 14);
                break;
            case ADD:
            case LIST:
                for (int y = 4; y <= 14; y += 5) line(c, 1.5f, y, y == 4 ? 12 : 8, y);
                if (symbol == Symbol.ADD) {
                    line(c, 11, 13, 18, 13);
                    line(c, 14.5f, 9.5f, 14.5f, 16.5f);
                } else {
                    line(c, 15, 15, 15, 7);
                    line(c, 15, 7, 18.5f, 6);
                    pen.setStyle(Paint.Style.FILL);
                    c.drawOval(10, 13, 16, 18, pen);
                }
                break;
            case SMART:
            case GEAR:
                c.drawCircle(10, 10, 6.5f, pen);
                for (int i = 0; i < 8; i++) {
                    line(c, 10, 1.4f, 10, 3.3f);
                    c.rotate(45, 10, 10);
                }
                if (symbol == Symbol.GEAR) c.drawCircle(10, 10, 2.4f, pen);
                else {
                    line(c, 7.5f, 10, 12.5f, 10);
                    line(c, 10, 7.5f, 10, 12.5f);
                }
                break;
            case COMBINE:
            case SHARED:
                pen.setStrokeWidth(1.25f);
                path.addCircle(6.7f, 10, 5.9f, Path.Direction.CW);
                right.rewind();
                right.addCircle(13.3f, 10, 5.9f, Path.Direction.CW);
                c.drawPath(path, pen);
                c.drawPath(right, pen);
                path.op(right, symbol == Symbol.SHARED ? Path.Op.INTERSECT : Path.Op.UNION);
                pen.setStyle(Paint.Style.FILL);
                int alpha = pen.getAlpha();
                if (symbol == Symbol.COMBINE) pen.setAlpha(alpha / 3);
                c.drawPath(path, pen);
                pen.setAlpha(alpha);
                break;
            case MINUS:
                c.drawCircle(10, 10, 8, pen);
                line(c, 6, 10, 14, 10);
                break;
            case SORT:
                line(c, 5, 3, 5, 17);
                line(c, 2, 14, 5, 17);
                line(c, 8, 14, 5, 17);
                line(c, 10, 4, 18, 4);
                line(c, 10, 9, 16, 9);
                line(c, 10, 14, 14, 14);
                break;
            case PIN:
            case UNPIN:
                path.moveTo(5.5f, 2.5f);
                path.lineTo(14.5f, 2.5f);
                path.lineTo(13.5f, 8);
                path.quadTo(16, 9.5f, 16, 12);
                path.lineTo(4, 12);
                path.quadTo(4, 9.5f, 6.5f, 8);
                path.close();
                c.drawPath(path, pen);
                line(c, 10, 12, 10, 18);
                if (symbol == Symbol.UNPIN) line(c, 2, 2, 18, 18);
                break;
            case BACKUP:
            case RESTORE:
                path.moveTo(2.5f, 12);
                path.lineTo(2.5f, 15);
                path.quadTo(2.5f, 17.5f, 5, 17.5f);
                path.lineTo(15, 17.5f);
                path.quadTo(17.5f, 17.5f, 17.5f, 15);
                path.lineTo(17.5f, 12);
                c.drawPath(path, pen);
                if (symbol == Symbol.RESTORE) c.scale(1, -1, 10, 7.5f);
                line(c, 10, 2, 10, 13);
                line(c, 6, 6, 10, 2);
                line(c, 14, 6, 10, 2);
                break;
            case PHOTO:
                c.drawRoundRect(2, 3, 18, 17, 2, 2, pen);
                c.drawCircle(7, 8, 1.5f, pen);
                line(c, 3, 16, 12, 8);
                line(c, 12, 8, 18, 14);
                break;
            case NOTE:
                pen.setStyle(Paint.Style.FILL);
                path.moveTo(5.7f, 4.4f);
                path.lineTo(17.3f, 2.1f);
                path.lineTo(17.3f, 13.4f);
                path.lineTo(15.7f, 13.4f);
                path.lineTo(15.7f, 5.1f);
                path.lineTo(7.3f, 6.8f);
                path.lineTo(7.3f, 15.4f);
                path.lineTo(5.7f, 15.4f);
                path.close();
                c.drawPath(path, pen);
                for (int i = 0; i < 2; i++) {
                    c.save();
                    c.translate(4.7f + 10 * i, 15.6f - 2 * i);
                    c.rotate(-18);
                    c.drawOval(-2.6f, -1.95f, 2.6f, 1.95f, pen);
                    c.restore();
                }
                break;
            case CHECK:
                path.moveTo(3, 10);
                path.lineTo(8, 15);
                path.lineTo(17, 4.5f);
                pen.setStrokeWidth(2.3f);
                c.drawPath(path, pen);
                break;
        }
        c.restore();
    }

    private void line(Canvas canvas, float x, float y, float endX, float endY) {
        canvas.drawLine(x, y, endX, endY, pen);
    }

    private void chevron(Canvas canvas, float x, float y, float size) {
        line(canvas, x - size, y - size, x, y);
        line(canvas, x - size, y + size, x, y);
    }

    @Override public void setAlpha(int alpha) { pen.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { pen.setColorFilter(filter); invalidateSelf(); }
    @SuppressWarnings("deprecation") // Required by Drawable on older Android releases.
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
