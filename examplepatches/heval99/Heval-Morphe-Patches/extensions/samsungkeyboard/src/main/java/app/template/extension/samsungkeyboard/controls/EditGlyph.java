package app.template.extension.samsungkeyboard.controls;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/**
 * The icons of the text editing buttons, drawn as lines like the keyboard's own toolbar icons: a 22 x 22 grid shown at
 * 22 dp, round ends, outlines of 1.5 and details of 1.2. Strokes are separated by spaces; each is a list of "x,y"
 * points joined by "-", a third number rounds that corner, and a leading "~" makes the stroke a detail.
 */
final class EditGlyph extends Drawable {
    static final String CLOSE = "5.5,5.5-16.5,16.5 16.5,5.5-5.5,16.5";
    static final String LEFT = "17.5,11-4.5,11 9.5,6-4.5,11-9.5,16";
    static final String RIGHT = "4.5,11-17.5,11 12.5,6-17.5,11-12.5,16";
    static final String START = "4,5-4,17 18,11-7.5,11 12,6.5-7.5,11-12,15.5";
    static final String END = "18,5-18,17 4,11-14.5,11 10,6.5-14.5,11-10,15.5";
    /** A text cursor next to a selected word. */
    static final String SELECT = "3.5,4-7.5,4 5.5,4-5.5,18 3.5,18-7.5,18 14,7-18.5,7,1.5-18.5,15,1.5-9.5,15,1.5-9.5,7,1.5-14,7";
    /** A dashed selection frame around everything. */
    static final String SELECT_ALL = "3.5,6.5-3.5,3.5,2-6.5,3.5 15.5,3.5-18.5,3.5,2-18.5,6.5 18.5,15.5-18.5,18.5,2-15.5,18.5 "
            + "6.5,18.5-3.5,18.5,2-3.5,15.5 9.8,3.5-12.2,3.5 9.8,18.5-12.2,18.5 3.5,9.8-3.5,12.2 18.5,9.8-18.5,12.2 "
            + "11,7.5-14.5,7.5,1-14.5,14.5,1-7.5,14.5,1-7.5,7.5,1-11,7.5";
    static final String COPY = "13,7.5-18,7.5,2-18,18.5,2-8,18.5,2-8,7.5,2-13,7.5 13.5,3.5-4,3.5,2-4,14.5";
    static final String PASTE = "7.5,4.5-4.5,4.5,2-4.5,18.5,2-17.5,18.5,2-17.5,4.5,2-14.5,4.5 "
            + "11,3-14.5,3,1-14.5,6.3,1-7.5,6.3,1-7.5,3,1-11,3 ~8,10.5-14,10.5 ~8,14-12,14";
    /** An arrow that turns back to the left, and the same one to the right. */
    static final String UNDO = "8,4.5-4,8.5-8,12.5 4,8.5-18,8.5,4.5-18,17.5,4.5-9,17.5";
    static final String REDO = "14,4.5-18,8.5-14,12.5 18,8.5-4,8.5,4.5-4,17.5,4.5-13,17.5";
    /** "Aa". */
    static final String CHANGE_CASE = "3,17.5-7.5,5.5-12,17.5 4.6,13.3-10.4,13.3 "
            + "18.5,10-18.5,17.5 16,10-13.5,10,2.5-13.5,17.5,2.5-18.5,17.5,2.5-18.5,10,2.5-16,10";

    /** The "move up" and "move down" buttons of the settings page. */
    static final String UP = "6,13.5-11,8.5-16,13.5";
    static final String DOWN = "6,8.5-11,13.5-16,8.5";

    static final float GRID = 22f;
    static final int SIZE_DP = 22;
    private static final float OUTLINE = 1.5f;
    private static final float DETAIL = 1.2f;

    private final Path outlines = new Path();
    private final Path details = new Path();
    private final Paint outline;
    private final Paint detail;
    private final int size;
    private final boolean mirrored;

    /** [mirrored] flips the icon for a right-to-left language. */
    EditGlyph(String strokes, int color, int size, boolean mirrored) {
        this.size = size;
        this.mirrored = mirrored;
        for (String stroke : strokes.split(" ")) add(isDetail(stroke) ? details : outlines, points(stroke));
        outline = paint(color, OUTLINE);
        detail = paint(color, DETAIL);
    }

    private static Paint paint(int color, float width) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        return paint;
    }

    static boolean isDetail(String stroke) {
        return stroke.startsWith("~");
    }

    /** The points of one stroke: x, y and the corner's radius (0 for a sharp one). */
    static float[][] points(String stroke) {
        String[] parts = (isDetail(stroke) ? stroke.substring(1) : stroke).split("-");
        float[][] points = new float[parts.length][];
        for (int i = 0; i < parts.length; i++) {
            String[] numbers = parts[i].split(",");
            points[i] = new float[] {Float.parseFloat(numbers[0]), Float.parseFloat(numbers[1]),
                    numbers.length > 2 ? Float.parseFloat(numbers[2]) : 0f};
        }
        return points;
    }

    private static void add(Path path, float[][] points) {
        path.moveTo(points[0][0], points[0][1]);
        for (int i = 1; i < points.length; i++) {
            float[] corner = points[i];
            if (corner[2] == 0f || i == points.length - 1) {
                path.lineTo(corner[0], corner[1]);
                continue;
            }
            float[] in = towards(corner, points[i - 1]), out = towards(corner, points[i + 1]);
            path.lineTo(in[0], in[1]);
            path.quadTo(corner[0], corner[1], out[0], out[1]);
        }
    }

    /** The point on the line from [corner] to [next] where the rounding of the corner starts or ends. */
    static float[] towards(float[] corner, float[] next) {
        float x = next[0] - corner[0], y = next[1] - corner[1];
        float part = corner[2] / (float) Math.hypot(x, y);
        return new float[] {corner[0] + x * part, corner[1] + y * part};
    }

    @Override
    public void draw(Canvas canvas) {
        int save = canvas.save();
        canvas.translate(getBounds().left, getBounds().top);
        canvas.scale(getBounds().width() / GRID, getBounds().height() / GRID);
        if (mirrored) canvas.scale(-1f, 1f, GRID / 2f, 0f);
        canvas.drawPath(outlines, outline);
        canvas.drawPath(details, detail);
        canvas.restoreToCount(save);
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    @Override
    public void setAlpha(int alpha) {
        outline.setAlpha(alpha);
        detail.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        outline.setColorFilter(filter);
        detail.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
