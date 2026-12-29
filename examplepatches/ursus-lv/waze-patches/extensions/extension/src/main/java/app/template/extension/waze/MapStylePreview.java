package app.template.extension.waze;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * A small drawn map with the colors, widths and labels of a map style. The places on it are made up.
 * The zoom can be changed, because a style has other values for each step of it.
 */
@SuppressLint("ViewConstructor")
final class MapStylePreview extends View {
    /** The most that Waze's map zooms out. A style can have a step after it, which is never used. */
    private static final int MAX_ZOOM = 8192;

    // The map is this wide, and is stretched to the width of the view.
    private static final float WIDTH = 320;
    private static final float HEIGHT = 160;

    private static final Path CITY = shape(0, 0, 205, 0, 190, 70, 215, 160, 0, 160);
    private static final Path PARK = shape(14, 12, 74, 12, 74, 56, 14, 56);
    private static final Path PARKING_LOT = shape(100, 112, 134, 112, 134, 146, 100, 146);
    private static final Path LAKE = curve(262, 26, 290, 6, 335, 10, 330, 45, 325, 72, 268, 74, 256, 56,
            250, 46, 252, 34, 262, 26);
    private static final Path RIVER = curve(280, 60, 272, 90, 300, 120, 292, 170);
    private static final Path FERRY = curve(262, 44, 280, 34, 305, 40, 330, 30);
    private static final Path RAILROAD = curve(-10, 152, 90, 150, 150, 158, 330, 100);
    private static final Path WALKWAY = curve(14, 20, 40, 24, 44, 50, 74, 48);
    private static final Path[] STREETS = {curve(88, -10, 88, 40, 88, 110, 88, 170),
            curve(146, -10, 146, 40, 146, 110, 146, 170), curve(-10, 104, 40, 104, 90, 104, 146, 104)};
    private static final Path SECONDARY = curve(38, 66, 38, 100, 34, 130, 38, 170);
    private static final Path PRIMARY = curve(-10, 66, 80, 66, 160, 66, 232, 84);
    private static final Path FREEWAY = curve(196, -10, 214, 40, 246, 100, 250, 170);
    /** On the primary road and then on the freeway. */
    private static final Path ROUTE = curve(88, 170, 88, 130, 88, 90, 88, 66, 130, 66, 180, 71, 232, 84,
            243, 112, 249, 140, 250, 170);

    private Map<String, String> values;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final Path line = new Path();
    private final Matrix size = new Matrix();
    private final float density;
    /** The steps where the width of a road changes. The first one is close up. */
    private final List<Integer> steps;
    private int step;
    /** There is no room for all types of roads, so one line is for the type that is edited. */
    private String changingRoad = "roads/secondary";

    /** The values are those of {@link MapStyles#valuesInUse}. */
    MapStylePreview(Context context, Map<String, String> values) {
        super(context);
        this.values = values;
        density = getResources().getDisplayMetrics().density;
        paint.setStrokeJoin(Paint.Join.ROUND);
        TreeSet<Integer> found = new TreeSet<>();
        for (String key : values.keySet()) {
            String[] parts = key.split("/");
            if (parts.length != 4 || !parts[3].equals("width")) continue;
            if (!parts[0].equals("roads") && !parts[1].equals("navigation")) continue;
            int zoom = Integer.parseInt(parts[2]);
            if (zoom <= MAX_ZOOM) found.add(zoom);
        }
        steps = new ArrayList<>(found);
        setContentDescription("Sample map");
    }

    int zoom() {
        return steps.isEmpty() ? 0 : steps.get(step);
    }

    /** Whether the map can go this many steps out, or in if it is negative. */
    boolean canZoom(int change) {
        return step + change >= 0 && step + change < steps.size();
    }

    void zoom(int change) {
        if (!canZoom(change)) return;
        step += change;
        invalidate();
    }

    void setValues(Map<String, String> values) {
        this.values = values;
        invalidate();
    }

    /** Makes sure that a road is on the map, such as "roads/alleys". */
    void showRoad(String object) {
        boolean isOnMap = object.equals("routes/navigation") || object.equals("roads/ferry")
                || object.equals("roads/walkway") || object.equals("roads/railroads")
                || object.equals("roads/street") || object.equals("roads/primary")
                || object.equals("roads/freeways");
        changingRoad = isOnMap ? "roads/secondary" : object;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(HEIGHT * density));
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        size.setScale(width / WIDTH, height / HEIGHT);
        clip.reset();
        clip.addRoundRect(new RectF(0, 0, width, height), 12 * density, 12 * density, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int saved = canvas.save();
        canvas.clipPath(clip);
        canvas.drawColor(color(values.get("map_background")));
        area(canvas, "cities", CITY);
        area(canvas, "parks", PARK);
        area(canvas, "parking_lots", PARKING_LOT);
        area(canvas, "lakes", LAKE);
        // Waze has rivers as areas.
        stroke(canvas, RIVER, 9, color(value("areas/rivers", "color")));

        line(canvas, "roads/ferry", FERRY);
        line(canvas, "roads/walkway", WALKWAY);
        line(canvas, "roads/railroads", RAILROAD);
        line(canvas, "roads/street", STREETS);
        line(canvas, changingRoad, SECONDARY);
        line(canvas, "roads/primary", PRIMARY);
        line(canvas, "roads/freeways", FREEWAY);
        line(canvas, "routes/navigation", ROUTE);

        text(canvas, "areas/parks", "Park", 44, 34);
        text(canvas, "areas/lakes", "Lake", 294, 56);
        text(canvas, "areas/cities", "City", 172, 26);
        text(canvas, "roads/primary", "Main St", 38, 66);
        text(canvas, "roads/street", "Oak St", 118, 104);
        canvas.restoreToCount(saved);
    }

    private void area(Canvas canvas, String name, Path shape) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color(value("areas/" + name, "color")));
        shape.transform(size, line);
        canvas.drawPath(line, paint);
    }

    /** All outlines come first, so that lines of the same type are open where they meet. */
    private void line(Canvas canvas, String object, Path... paths) {
        float width = number(object, "width");
        if (width <= 0) return;
        float outline = number(object, "outline_width");
        if (outline > 0) {
            int color = color(value(object, "outline_color"));
            for (Path path : paths) stroke(canvas, path, width + 2 * outline, color);
        }
        int color = color(value(object, "color"));
        for (Path path : paths) stroke(canvas, path, width, color);
    }

    private void stroke(Canvas canvas, Path path, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width * density);
        paint.setColor(color);
        path.transform(size, line);
        canvas.drawPath(line, paint);
    }

    private void text(Canvas canvas, String object, String text, float x, float y) {
        String visibility = value(object, "label_visibility");
        float labelSize = number(object, "label_size");
        String color = value(object, "label_color");
        if (visibility != null && !visibility.equals("all") || labelSize <= 0 || color == null) return;
        if ("true".equals(value(object, "label_uppercase"))) text = text.toUpperCase(Locale.ROOT);
        paint.setTypeface("true".equals(value(object, "label_bold")) ? Typeface.DEFAULT_BOLD
                : Typeface.DEFAULT);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(labelSize * density);
        float left = x * getWidth() / WIDTH;
        float base = y * getHeight() / HEIGHT - (paint.ascent() + paint.descent()) / 2;
        String outline = value(object, "label_outline_color");
        if (outline != null) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setColor(color(outline));
            canvas.drawText(text, left, base, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color(color));
        canvas.drawText(text, left, base, paint);
    }

    private String value(String object, String field) {
        String key = keyInUse(object, field);
        return key == null ? null : values.get(key);
    }

    /** A step only has the values that differ from the step before it. */
    String keyInUse(String object, String field) {
        String found = null;
        int foundStep = -1;
        for (Map.Entry<String, String> value : values.entrySet()) {
            String key = value.getKey();
            if (!key.startsWith(object + "/") || !key.endsWith("/" + field)) continue;
            String name = key.substring(object.length() + 1, key.length() - field.length() - 1);
            if (name.endsWith("%")) continue;
            int number = Integer.parseInt(name);
            if (number > foundStep && number <= zoom()) {
                foundStep = number;
                found = key;
            }
        }
        return found;
    }

    private float number(String object, String field) {
        String value = value(object, field);
        return value == null ? 0 : Float.parseFloat(value);
    }

    private static int color(String value) {
        return value == null ? 0 : MapStyleColors.toInt(value);
    }

    private static Path shape(float... points) {
        Path path = new Path();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.close();
        return path;
    }

    /** A start, and then two control points and an end for each part. */
    private static Path curve(float... points) {
        Path path = new Path();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 6) {
            path.cubicTo(points[i], points[i + 1], points[i + 2], points[i + 3], points[i + 4],
                    points[i + 5]);
        }
        return path;
    }
}
