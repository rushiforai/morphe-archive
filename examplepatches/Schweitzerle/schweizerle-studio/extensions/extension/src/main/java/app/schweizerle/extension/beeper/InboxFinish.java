package app.schweizerle.extension.beeper;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import static app.schweizerle.extension.beeper.RowGlass.alpha;

/**
 * The decor of the inbox: one picture behind header and list, drawn on the window. Rows lie on top of
 * it and never carry a piece of their own, so nothing ends or repeats at their edges. Light and
 * materials come from {@link DecorShaders}, cherry petals from the pictures that float in the air.
 */
public final class InboxFinish {
    public static final String NONE = "none", PAPER = "paper", FELT = "felt", NEON = "neon", ASTRAL = "astral",
            SAKURA = "sakura", REEF = "reef", FIREFLY = "firefly", EMBER = "ember", SNOW = "snow";
    /** Height of Beeper's toolbar, and how far its floating bar covers the foot of the list, in dp. */
    static final float TOOLBAR = 64f, DOCK = 64f;
    private static final int TILE = 192, FIBRES = 7000;
    private static final float TILE_SCALE = .5f;
    /** Paper and felt are things, not light. They only get thin at the very end of the scale. */
    private static final float SOLID = 2.2f;
    /** A landscape is made for the foot of a screen. A header on its own gets a smaller one. */
    private static final float SMALL = .42f;
    private static final float SNOW_REACH = 1.45f;
    /** Moment at which the waves of the reef were caught. */
    private static final float CLOCK = .9f, ARRIVAL_MS = 520f;

    /** Compiled once. Drawing takes a copy of the uniforms, so all pictures can share one. */
    private static final Map<String, RuntimeShader> SHADERS = new HashMap<>();
    private static final Paint LIGHT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);

    /** What there is to show. Set once, then changed with the options or the theme. */
    public static final class Look {
        public String header = NONE, list = NONE;
        public float headerDetail, listDetail;
        public int base, accent;
        /** Lower edge of the header and height the ground stands at, from the top, in dp. */
        public float split, ground;
        /** Runs on another thread once a picture that was missing can be drawn. */
        public Runnable redraw = () -> { };

        boolean isEmpty() {
            return (NONE.equals(header) || headerDetail <= 0) && (NONE.equals(list) || listDetail <= 0);
        }

        /** Cherry blossoms are made of pictures that may still be on their way. */
        boolean isReady() {
            boolean blossoms = SAKURA.equals(header) || SAKURA.equals(list);
            return !blossoms || Sprites.isReady(SAKURA, !SchemeColors.isDark(base), redraw);
        }

        int state(float width, float height) {
            return Objects.hash(header, list, headerDetail, listDetail, base, accent, split, ground, width, height);
        }
    }

    private RenderNode node;
    private int state;
    private long since;

    /** Whether something of this decor also floats in the air. */
    public static boolean animated(String kind) {
        return ASTRAL.equals(kind) || SAKURA.equals(kind) || REEF.equals(kind)
                || FIREFLY.equals(kind) || EMBER.equals(kind) || SNOW.equals(kind);
    }

    /** Grows from the foot of what it decorates. */
    public static boolean isGround(String kind) {
        return SNOW.equals(kind) || EMBER.equals(kind) || FIREFLY.equals(kind);
    }

    /**
     * Fills width by height pixels. The picture stands still, so the graphics chip keeps it as a
     * texture and scrolling or falling petals cost no more than without it. It fades in when it is
     * there for the first time. Returns whether that is still going on.
     */
    boolean drawKept(Canvas c, Look look, int width, int height, float dp) {
        if (look.isEmpty() || !c.isHardwareAccelerated() || Build.VERSION.SDK_INT < 33 || !look.isReady()) return false;
        long now = SystemClock.uptimeMillis();
        if (since == 0) since = now;
        int wanted = look.state(width, height);
        if (node == null || wanted != state || !node.hasDisplayList()) {
            if (node == null) node = new RenderNode("Inbox decor");
            state = wanted;
            node.setPosition(0, 0, width, height);
            node.setUseCompositingLayer(true, null);
            Canvas recording = node.beginRecording();
            try {
                recording.scale(dp, dp);
                draw(recording, look, width / dp, height / dp);
            } finally {
                node.endRecording();
            }
        }
        float shown = Landscape.motion(true) ? Math.min(1, (now - since) / ARRIVAL_MS) : 1;
        node.setAlpha(shown);
        c.drawRenderNode(node);
        return shown < 1;
    }

    /** Fills width by height dp. */
    public static void draw(Canvas c, Look look, float width, float height) {
        if (look.isEmpty() || !look.isReady()) return;
        if (look.header.equals(look.list)) {
            picture(c, look, look.list, width, height, look.headerDetail, look.listDetail);
            return;
        }
        picture(c, look, look.list, width, height, 0, look.listDetail);
        picture(c, look, look.header, width, height, look.headerDetail, 0);
    }

    private static void picture(Canvas c, Look look, String kind, float width, float height, float above, float below) {
        if (NONE.equals(kind) || above <= 0 && below <= 0) return;
        if (SAKURA.equals(kind)) {
            Blossom.draw(c, look, width, height, above, below);
            return;
        }
        if (Build.VERSION.SDK_INT < 33 || !c.isHardwareAccelerated()) return;
        RuntimeShader shader = SHADERS.computeIfAbsent(kind, InboxFinish::compile);
        if (shader == null) return;
        boolean small = below <= 0 && isGround(kind);
        float scale = small ? SMALL : 1;
        float solid = PAPER.equals(kind) || FELT.equals(kind) ? SOLID : SNOW.equals(kind) ? SNOW_REACH : 1;
        shader.setFloatUniform("uSize", width / scale, height / scale);
        shader.setFloatUniform("uPlace", look.split / scale, (small ? look.split : look.ground) / scale, CLOCK,
                SchemeColors.isDark(look.base) ? 0 : 1);
        shader.setFloatUniform("uMode", Math.min(1, above * solid), Math.min(1, below * solid));
        int accent = ChatTone.vivid(look.accent);
        rgb(shader, "uTone", accent);
        rgb(shader, "uEcho", ChatTone.counter(accent));
        rgb(shader, "uBase", look.base);
        LIGHT.setShader(shader);
        c.save();
        c.scale(scale, scale);
        c.drawRect(0, 0, width / scale, (below > 0 ? height : look.split + 30) / scale, LIGHT);
        c.restore();
        LIGHT.setShader(null);
    }

    private static void rgb(RuntimeShader shader, String name, int color) {
        shader.setFloatUniform(name, Color.red(color) / 255f, Color.green(color) / 255f, Color.blue(color) / 255f);
    }

    private static RuntimeShader compile(String kind) {
        switch (kind) {
            case NEON:
                return new RuntimeShader(DecorShaders.NEON);
            case ASTRAL:
                return new RuntimeShader(DecorShaders.ASTRAL);
            case REEF:
                return new RuntimeShader(DecorShaders.REEF);
            case SNOW:
                return new RuntimeShader(DecorShaders.SNOW);
            case EMBER:
                return new RuntimeShader(DecorShaders.EMBER);
            case FIREFLY:
                return new RuntimeShader(DecorShaders.MEADOW);
            case PAPER:
                return relief(DecorShaders.PAPER, 3);
            case FELT:
                return relief(DecorShaders.FELT, 8);
            default:
                return null;
        }
    }

    private static RuntimeShader relief(String source, float fibre) {
        RuntimeShader shader = new RuntimeShader(source);
        BitmapShader tile = new BitmapShader(fibres(fibre), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        tile.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
        Matrix scale = new Matrix();
        scale.setScale(TILE_SCALE, TILE_SCALE);
        tile.setLocalMatrix(scale);
        shader.setInputShader("uTile", tile);
        return shader;
    }

    /** A height map of tangled fibres that repeats without a visible seam. */
    private static Bitmap fibres(float longest) {
        Bitmap tile = Bitmap.createBitmap(TILE, TILE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(tile);
        c.drawColor(0xff808080);
        Random random = new Random(912);
        Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < FIBRES; i++) {
            float x = random.nextFloat() * TILE, y = random.nextFloat() * TILE, length = 1 + random.nextFloat() * longest;
            double turn = random.nextFloat() * Math.PI * 2;
            float dx = (float) Math.cos(turn) * length, dy = (float) Math.sin(turn) * length;
            brush.setColor(alpha(random.nextBoolean() ? 0xffffff : 0, random.nextFloat() * .27f));
            brush.setStrokeWidth(.5f + random.nextFloat());
            float acrossX = x + dx < 0 ? TILE : x + dx > TILE ? -TILE : 0, acrossY = y + dy < 0 ? TILE : y + dy > TILE ? -TILE : 0;
            c.drawLine(x, y, x + dx, y + dy, brush);
            if (acrossX != 0 || acrossY != 0) c.drawLine(x + acrossX, y + acrossY, x + dx + acrossX, y + dy + acrossY, brush);
        }
        return tile;
    }
}
