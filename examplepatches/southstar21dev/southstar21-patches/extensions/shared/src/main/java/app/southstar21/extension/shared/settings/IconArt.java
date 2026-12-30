package app.southstar21.extension.shared.settings;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Draws the menu's icons from small SVG snippets on a 24 unit grid: the patches' colored tiles
 * (a soft squircle with a two-tone white shape) and thin line icons. Each app keeps its own
 * shapes (PatchIcons) and hands them in here with a key the parsed shapes are cached under.
 */
public final class IconArt {
    private IconArt() {
    }

    /**
     * A tile in {@code color}, {@code size} px square, with the shape {@code svg}. In the Material
     * look it's one of Material's shapes in one of the menu's own tones instead.
     */
    public static Drawable tile(String key, String svg, int color, float density, int size) {
        MaterialControls.Colors m = Fluid.materialNow();
        if (m != null) {
            // The same shape and tone for an icon wherever it's shown.
            int mixed = (key.hashCode() ^ color * 0x9E3779B1) * 0x85EBCA6B;
            int pick = (mixed ^ mixed >>> 15) >>> 8;
            int tone = pick / 7 % 3;
            return new Tile(key, svg, tone == 0 ? m.primary : tone == 1 ? m.tertiaryContainer : m.secondaryContainer,
                    density, size, SHAPES[pick % SHAPES.length],
                    tone == 0 ? m.onPrimary : tone == 1 ? m.onTertiaryContainer : m.onSurface);
        }
        return new Tile(key, svg, color, density, size, -1, Color.WHITE);
    }

    private static final int[] SHAPES = {ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_4, ExpressiveShapes.SUNNY,
            ExpressiveShapes.CLOVER, ExpressiveShapes.COOKIE_7};

    /** A thin line icon in {@code color}, {@code size} px square, {@code stroke} wide on the grid. */
    public static Drawable line(String key, String svg, int color, int size, float stroke) {
        return new Line(key, svg, color, size, stroke, false);
    }

    /**
     * Like {@link #line}, and when {@code mirrors} it turns around when laid out right to left:
     * for an icon that points, such as back or the chevron.
     */
    public static Drawable line(String key, String svg, int color, int size, float stroke, boolean mirrors) {
        return new Line(key, svg, color, size, stroke, mirrors);
    }

    // region Drawing

    /** One shape of an icon: what it is, and how it's painted. */
    private static final class Shape {
        Path path;
        /** For tiles: 'W', 'w' or 'C'; 0 for none. */
        char fill, stroke;
        float strokeWidth = 2f, strokeOpacity = 1f;
        DashPathEffect dash;
        /** For line icons: filled with the icon's color rather than stroked. */
        boolean solid;
    }

    private static final Pattern ELEMENT = Pattern.compile("<(path|circle|rect)\\s([^>]*?)/>");
    private static final Pattern ATTR = Pattern.compile("([a-zA-Z-]+)=\"([^\"]*)\"");
    private static final Map<String, List<Shape>> PARSED = new HashMap<>();

    private static synchronized List<Shape> shapes(String key, String svg) {
        List<Shape> cached = PARSED.get(key);
        if (cached != null) return cached;
        List<Shape> list = new ArrayList<>();
        Matcher m = ELEMENT.matcher(svg);
        while (m.find()) {
            Map<String, String> a = new HashMap<>();
            Matcher am = ATTR.matcher(m.group(2));
            while (am.find()) a.put(am.group(1), am.group(2));
            Shape s = new Shape();
            switch (m.group(1)) {
                case "circle":
                    s.path = new Path();
                    s.path.addCircle(f(a, "cx"), f(a, "cy"), f(a, "r"), Path.Direction.CW);
                    break;
                case "rect": {
                    s.path = new Path();
                    float x = f(a, "x"), y = f(a, "y"), rx = f(a, "rx");
                    s.path.addRoundRect(new RectF(x, y, x + f(a, "width"), y + f(a, "height")), rx, rx, Path.Direction.CW);
                    break;
                }
                default:
                    s.path = SvgPath.parse(a.get("d"));
                    break;
            }
            String fill = a.get("fill"), stroke = a.get("stroke");
            s.fill = fill != null && !fill.isEmpty() ? fill.charAt(0) : 0;
            s.stroke = stroke != null && !stroke.isEmpty() ? stroke.charAt(0) : 0;
            s.solid = "1".equals(fill);
            if (a.containsKey("stroke-width")) s.strokeWidth = f(a, "stroke-width");
            if (a.containsKey("stroke-opacity")) s.strokeOpacity = f(a, "stroke-opacity");
            if (a.containsKey("stroke-dasharray")) {
                String[] parts = a.get("stroke-dasharray").trim().split("\\s+");
                float[] dash = new float[parts.length];
                for (int i = 0; i < parts.length; i++) dash[i] = Float.parseFloat(parts[i]);
                s.dash = new DashPathEffect(dash, 0f);
            }
            list.add(s);
        }
        PARSED.put(key, list);
        return list;
    }

    private static float f(Map<String, String> a, String name) {
        String v = a.get(name);
        return v == null ? 0f : Float.parseFloat(v);
    }

    public static int lighten(int color, float t) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb(Math.round(r + (255 - r) * t), Math.round(g + (255 - g) * t), Math.round(b + (255 - b) * t));
    }

    /** A patch's icon: the soft squircle with its two-tone white shape. */
    private static final class Tile extends Drawable {
        private final String key, svg;
        private final int color, size;
        private final float density;
        /** One of Material's shapes, or -1 for the squircle. */
        private final int material;
        private final int on;
        private final List<Shape> shapes;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path squircle = new Path(), light = new Path(), shade = new Path();
        private final RectF rect = new RectF();
        private int alpha = 255;
        private int builtFor = -1;

        Tile(String key, String svg, int color, float density, int size, int material, int on) {
            this.material = material;
            this.on = on;
            this.key = key;
            this.svg = svg;
            this.color = color;
            this.density = density;
            this.size = size;
            this.shapes = shapes(key, svg);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
        }

        private void build(Rect b) {
            float s = Math.min(b.width(), b.height());
            if (Math.round(s) == builtFor) return;
            builtFor = Math.round(s);
            if (material >= 0) {
                ExpressiveShapes.path(squircle, material, material, 0f, s / 2f, s / 2f, s / 2f, 0f);
                fill.setColor(color);
                return;
            }
            rect.set(0, 0, s, s);
            float r = s * 0.3f;
            squircle.reset();
            squircle.addRoundRect(rect, r, r, Path.Direction.CW);
            // Light falls from a soft tint at the top to the color: the CSS 170deg gradient.
            double a = Math.toRadians(170);
            float dx = (float) Math.sin(a), dy = (float) -Math.cos(a);
            float len = s * (Math.abs(dx) + Math.abs(dy)) / 2f;
            fill.setShader(new LinearGradient(s / 2 - dx * len, s / 2 - dy * len, s / 2 + dx * len, s / 2 + dy * len,
                    new int[]{lighten(color, 0.28f), color, color}, new float[]{0f, 0.7f, 1f}, Shader.TileMode.CLAMP));
            // A thin light along the top edge and a faint shade along the bottom, inside the shape.
            Path moved = new Path();
            squircle.offset(0, Math.max(1f, density), moved);
            light.reset();
            light.op(squircle, moved, Path.Op.DIFFERENCE);
            squircle.offset(0, -1.2f * density, moved);
            shade.reset();
            shade.op(squircle, moved, Path.Op.DIFFERENCE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            build(b);
            float s = Math.min(b.width(), b.height());
            int save = canvas.save();
            canvas.translate(b.left + (b.width() - s) / 2f, b.top + (b.height() - s) / 2f);
            fill.setAlpha(alpha);
            canvas.drawPath(squircle, fill);
            if (material < 0) {
                ink.setStyle(Paint.Style.FILL);
                ink.setColor(Color.WHITE);
                ink.setAlpha(Math.round(alpha * 0.35f));
                canvas.drawPath(light, ink);
                ink.setColor(Color.BLACK);
                ink.setAlpha(Math.round(alpha * 0.07f));
                canvas.drawPath(shade, ink);
            }

            // The shapes are narrower than the squircle between their points.
            float g = s * (material < 0 ? 0.68f : 0.54f);
            canvas.translate((s - g) / 2f, (s - g) / 2f);
            canvas.scale(g / 24f, g / 24f);
            for (Shape shape : shapes) {
                if (shape.fill != 0) {
                    ink.setStyle(Paint.Style.FILL);
                    setInk(shape.fill, 1f);
                    canvas.drawPath(shape.path, ink);
                }
                if (shape.stroke != 0) {
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(shape.strokeWidth);
                    setInk(shape.stroke, shape.strokeOpacity);
                    canvas.drawPath(shape.path, ink);
                }
            }
            canvas.restoreToCount(save);
        }

        private void setInk(char kind, float opacity) {
            int c = kind == 'C' ? color : on;
            float a = kind == 'w' ? 0.52f : 1f;
            ink.setColor(c);
            ink.setAlpha(Math.round(alpha * a * opacity));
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
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public ConstantState getConstantState() {
            return new ConstantState() {
                @Override
                public Drawable newDrawable() {
                    return new Tile(key, svg, color, density, size, material, on);
                }

                @Override
                public int getChangingConfigurations() {
                    return 0;
                }
            };
        }
    }

    /** A thin line icon. */
    private static final class Line extends Drawable {
        private final String key, svg;
        private final int color, size;
        private final float stroke;
        private final boolean mirrors;
        private final List<Shape> shapes;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Line(String key, String svg, int color, int size, float stroke, boolean mirrors) {
            this.mirrors = mirrors;
            this.key = key;
            this.svg = svg;
            this.color = color;
            this.size = size;
            this.stroke = stroke;
            this.shapes = shapes(key, svg);
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float s = Math.min(b.width(), b.height());
            int save = canvas.save();
            canvas.translate(b.left + (b.width() - s) / 2f, b.top + (b.height() - s) / 2f);
            canvas.scale(s / 24f, s / 24f);
            if (mirrors && getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL) {
                canvas.translate(24f, 0f);
                canvas.scale(-1f, 1f);
            }
            for (Shape shape : shapes) {
                paint.setStyle(shape.solid ? Paint.Style.FILL : Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setPathEffect(shape.dash);
                canvas.drawPath(shape.path, paint);
            }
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
            paint.setAlpha(Math.round(Color.alpha(color) * alpha / 255f));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public ConstantState getConstantState() {
            return new ConstantState() {
                @Override
                public Drawable newDrawable() {
                    return new Line(key, svg, color, size, stroke, mirrors);
                }

                @Override
                public int getChangingConfigurations() {
                    return 0;
                }
            };
        }
    }

    // endregion

    // region SVG path data

    /** Reads SVG path data (M L H V C S Q T A Z, absolute and relative) into a {@link Path}. */
    public static final class SvgPath {
        private final String d;
        private int i;

        private SvgPath(String d) {
            this.d = d;
        }

        public static Path parse(String d) {
            Path path = new Path();
            if (d != null) new SvgPath(d).run(path);
            return path;
        }

        private void skip() {
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c == ' ' || c == ',' || c == '\n' || c == '\t') i++;
                else break;
            }
        }

        private float num() {
            skip();
            int start = i;
            if (i < d.length() && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
            boolean dot = false, exp = false;
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c >= '0' && c <= '9') {
                    i++;
                } else if (c == '.' && !dot && !exp) {
                    dot = true;
                    i++;
                } else if ((c == 'e' || c == 'E') && !exp) {
                    exp = true;
                    i++;
                    if (i < d.length() && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
                } else {
                    break;
                }
            }
            return Float.parseFloat(d.substring(start, i));
        }

        private boolean flag() {
            skip();
            return d.charAt(i++) == '1';
        }

        private void run(Path p) {
            float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0;
            char cmd = 0, last = 0;
            while (true) {
                skip();
                if (i >= d.length()) break;
                char c = d.charAt(i);
                if (Character.isLetter(c) && c != 'e' && c != 'E') {
                    cmd = c;
                    i++;
                } else if (cmd == 'M') {
                    cmd = 'L';
                } else if (cmd == 'm') {
                    cmd = 'l';
                }
                boolean rel = Character.isLowerCase(cmd);
                float ox = rel ? x : 0, oy = rel ? y : 0;
                switch (Character.toUpperCase(cmd)) {
                    case 'M':
                        x = ox + num();
                        y = oy + num();
                        p.moveTo(x, y);
                        sx = x;
                        sy = y;
                        break;
                    case 'L':
                        x = ox + num();
                        y = oy + num();
                        p.lineTo(x, y);
                        break;
                    case 'H':
                        x = ox + num();
                        p.lineTo(x, y);
                        break;
                    case 'V':
                        y = (rel ? y : 0) + num();
                        p.lineTo(x, y);
                        break;
                    case 'C': {
                        float x1 = ox + num(), y1 = oy + num(), x2 = ox + num(), y2 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.cubicTo(x1, y1, x2, y2, x, y);
                        cx = x2;
                        cy = y2;
                        break;
                    }
                    case 'S': {
                        boolean smooth = last == 'C' || last == 'S';
                        float x1 = smooth ? 2 * x - cx : x, y1 = smooth ? 2 * y - cy : y;
                        float x2 = ox + num(), y2 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.cubicTo(x1, y1, x2, y2, x, y);
                        cx = x2;
                        cy = y2;
                        break;
                    }
                    case 'Q': {
                        float x1 = ox + num(), y1 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.quadTo(x1, y1, x, y);
                        cx = x1;
                        cy = y1;
                        break;
                    }
                    case 'T': {
                        boolean smooth = last == 'Q' || last == 'T';
                        float x1 = smooth ? 2 * x - cx : x, y1 = smooth ? 2 * y - cy : y;
                        x = ox + num();
                        y = oy + num();
                        p.quadTo(x1, y1, x, y);
                        cx = x1;
                        cy = y1;
                        break;
                    }
                    case 'A': {
                        float rx = num(), ry = num(), rot = num();
                        boolean large = flag(), sweep = flag();
                        float nx = ox + num(), ny = oy + num();
                        arc(p, x, y, nx, ny, rx, ry, rot, large, sweep);
                        x = nx;
                        y = ny;
                        break;
                    }
                    case 'Z':
                        p.close();
                        x = sx;
                        y = sy;
                        break;
                    default:
                        return;
                }
                last = Character.toUpperCase(cmd);
            }
        }

        /** An SVG elliptical arc as cubic curves (SVG spec, appendix F.6). */
        private static void arc(Path p, float x0, float y0, float x, float y, float rx, float ry, float angle,
                                boolean large, boolean sweep) {
            if (rx == 0 || ry == 0) {
                p.lineTo(x, y);
                return;
            }
            rx = Math.abs(rx);
            ry = Math.abs(ry);
            double phi = Math.toRadians(angle);
            double cos = Math.cos(phi), sin = Math.sin(phi);
            double dx = (x0 - x) / 2.0, dy = (y0 - y) / 2.0;
            double x1 = cos * dx + sin * dy, y1 = -sin * dx + cos * dy;
            double l = (x1 * x1) / (rx * rx) + (y1 * y1) / (ry * ry);
            if (l > 1) {
                rx *= Math.sqrt(l);
                ry *= Math.sqrt(l);
            }
            double num = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1;
            double den = rx * rx * y1 * y1 + ry * ry * x1 * x1;
            double k = Math.sqrt(Math.max(0, num / den)) * (large == sweep ? -1 : 1);
            double cxp = k * rx * y1 / ry, cyp = -k * ry * x1 / rx;
            double cx = cos * cxp - sin * cyp + (x0 + x) / 2.0, cy = sin * cxp + cos * cyp + (y0 + y) / 2.0;
            double t1 = Math.atan2((y1 - cyp) / ry, (x1 - cxp) / rx);
            double t2 = Math.atan2((-y1 - cyp) / ry, (-x1 - cxp) / rx);
            double dt = t2 - t1;
            if (sweep && dt < 0) dt += 2 * Math.PI;
            else if (!sweep && dt > 0) dt -= 2 * Math.PI;
            int segments = (int) Math.ceil(Math.abs(dt) / (Math.PI / 2) - 1e-6);
            if (segments < 1) segments = 1;
            double step = dt / segments;
            double alpha = 4.0 / 3.0 * Math.tan(step / 4);
            double t = t1;
            for (int s = 0; s < segments; s++) {
                double c1 = Math.cos(t), s1 = Math.sin(t), c2 = Math.cos(t + step), s2 = Math.sin(t + step);
                double ex1 = c1 - alpha * s1, ey1 = s1 + alpha * c1;
                double ex2 = c2 + alpha * s2, ey2 = s2 - alpha * c2;
                p.cubicTo((float) (cx + rx * (cos * ex1) - ry * (sin * ey1)), (float) (cy + rx * (sin * ex1) + ry * (cos * ey1)),
                        (float) (cx + rx * (cos * ex2) - ry * (sin * ey2)), (float) (cy + rx * (sin * ex2) + ry * (cos * ey2)),
                        (float) (cx + rx * (cos * c2) - ry * (sin * s2)), (float) (cy + rx * (sin * c2) + ry * (cos * s2)));
                t += step;
            }
        }
    }

    // endregion
}
