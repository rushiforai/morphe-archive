package app.dutchpharaoh.extension.maps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationManager;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Locale;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * A globe of satellite pictures, laid over the map and under Maps' buttons. It takes no touches: they
 * go to the map below, whose camera this follows.
 */
final class SatelliteGlobe extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final int GRID = 24;
    private static final long POSITION_EVERY = 10000;

    /** latitude, longitude, bearing, tilt, zoom */
    private volatile double[] camera;
    private final float density;
    private final Tiles tiles;
    private final Labels.Label here = new Labels.Label("", 0, false, 0, 0);
    /** Sharp pictures this frame still lacks. */
    private int coming;
    private Labels.Label credit = new Labels.Label("", 0, false, 0, 0);
    private volatile double[] position;
    private long positionAsked = -POSITION_EVERY;
    private Labels labels;
    private Locale language;
    private int width, height, indices, sea, gridBuffer, borderBuffer, borderPoints;
    private int borderProgram, borderMatrix, borderEye, spriteProgram, spriteBox;
    private int tileProgram, skyProgram;
    private int tileMatrix, tilePlace, tilePart, tileCap, tileEye, skyEye, skyForward, skyRight, skyUp;

    SatelliteGlobe(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        tiles = new Tiles(context.getAssets(), context.getCacheDir(), this::requestRender,
                () -> postDelayed(this::requestRender, 5200));
        setEGLContextClientVersion(2);
        setPreserveEGLContextOnPause(true);
        setZOrderMediaOverlay(true);
        setRenderer(this);
        setRenderMode(RENDERMODE_WHEN_DIRTY);
    }

    void show(double[] camera) {
        this.camera = camera;
        long now = SystemClock.uptimeMillis();
        if (now - positionAsked >= POSITION_EVERY) {
            positionAsked = now;
            position = position();
        }
        requestRender();
    }

    /** The last place the phone was known to be, or null. Maps already has the permission for it, or nobody has. */
    private double[] position() {
        try {
            LocationManager manager = (LocationManager) getContext().getSystemService("location");
            Location newest = null;
            for (String provider : manager.getProviders(true)) {
                Location location = manager.getLastKnownLocation(provider);
                if (location != null && (newest == null || location.getTime() > newest.getTime())) newest = location;
            }
            return newest == null ? null : GlobeCamera.place(newest.getLatitude(), newest.getLongitude());
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        tiles.forgetTextures();
        tileProgram = program(Shaders.TILE_VERTEX, Shaders.TILE_FRAGMENT);
        tileMatrix = GLES20.glGetUniformLocation(tileProgram, "m");
        tilePlace = GLES20.glGetUniformLocation(tileProgram, "tile");
        tilePart = GLES20.glGetUniformLocation(tileProgram, "part");
        tileCap = GLES20.glGetUniformLocation(tileProgram, "cap");
        tileEye = GLES20.glGetUniformLocation(tileProgram, "eye");
        skyProgram = program(Shaders.SKY_VERTEX, Shaders.SKY_FRAGMENT);
        skyEye = GLES20.glGetUniformLocation(skyProgram, "eye");
        skyForward = GLES20.glGetUniformLocation(skyProgram, "forward");
        skyRight = GLES20.glGetUniformLocation(skyProgram, "right");
        skyUp = GLES20.glGetUniformLocation(skyProgram, "up");

        borderProgram = program(Shaders.BORDER_VERTEX, Shaders.BORDER_FRAGMENT);
        borderMatrix = GLES20.glGetUniformLocation(borderProgram, "m");
        borderEye = GLES20.glGetUniformLocation(borderProgram, "eye");
        spriteProgram = program(Shaders.SPRITE_VERTEX, Shaders.SPRITE_FRAGMENT);
        spriteBox = GLES20.glGetUniformLocation(spriteProgram, "box");
        // Pictures of names went with the old context too.
        language = null;
        here.texture = credit.texture = 0;

        // One grid of squares serves every tile, and its corners serve the sky.
        FloatBuffer points = ByteBuffer.allocateDirect((GRID + 1) * (GRID + 1) * 8).order(ByteOrder.nativeOrder()).asFloatBuffer();
        for (int y = 0; y <= GRID; y++) for (int x = 0; x <= GRID; x++) points.put(x / (float) GRID).put(y / (float) GRID);
        points.position(0);
        indices = GRID * GRID * 6;
        ShortBuffer order = ByteBuffer.allocateDirect(indices * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                int a = y * (GRID + 1) + x, b = a + 1, c = a + GRID + 1, d = c + 1;
                order.put((short) a).put((short) c).put((short) b).put((short) b).put((short) c).put((short) d);
            }
        }
        order.position(0);
        int[] buffers = new int[3];
        GLES20.glGenBuffers(3, buffers, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers[0]);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, (GRID + 1) * (GRID + 1) * 8, points, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, buffers[1]);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, indices * 2, order, GLES20.GL_STATIC_DRAW);
        gridBuffer = buffers[0];
        borderBuffer = buffers[2];
        float[] lines = Labels.borders();
        borderPoints = lines.length / 3;
        FloatBuffer borders = ByteBuffer.allocateDirect(lines.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        borders.put(lines).position(0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, borderBuffer);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, lines.length * 4, borders, GLES20.GL_STATIC_DRAW);
        GLES20.glEnableVertexAttribArray(0);

        Bitmap blue = Bitmap.createBitmap(new int[] {0xff0b1c3f}, 1, 1, Bitmap.Config.ARGB_8888);
        sea = Tiles.upload(blue);
        blue.recycle();
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        // Android's pictures have their colours multiplied by their opacity already.
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glCullFace(GLES20.GL_BACK);
        GLES20.glFrontFace(GLES20.GL_CCW);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        this.width = width;
        this.height = height;
        GLES20.glViewport(0, 0, width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClearColor(0.012f, 0.016f, 0.035f, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        double[] c = camera;
        if (c == null || width == 0 || height == 0) return;
        GlobeCamera view = new GlobeCamera(c[0], c[1], c[2], c[3], c[4], width, height, density);

        GLES20.glDisable(GLES20.GL_BLEND);
        points(gridBuffer, 2);
        GLES20.glUseProgram(skyProgram);
        vector(skyEye, view.eye, 1);
        vector(skyForward, view.forward, 1);
        vector(skyRight, view.right, view.halfWidth);
        vector(skyUp, view.up, view.halfHeight);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indices, GLES20.GL_UNSIGNED_SHORT, 0);

        GLES20.glUseProgram(tileProgram);
        GLES20.glUniformMatrix4fv(tileMatrix, 1, false, view.matrix, 0);
        vector(tileEye, view.eye, 1);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        tiles.startFrame();
        coming = 0;
        for (int y = 0; y < 2; y++) for (int x = 0; x < 2; x++) draw(view, 1, x, y);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glEnable(GLES20.GL_BLEND);
        drawBorders(view);
        points(gridBuffer, 2);
        drawNames(view, c[4]);
    }

    private static void points(int buffer, int size) {
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer);
        GLES20.glVertexAttribPointer(0, size, GLES20.GL_FLOAT, false, 0, 0);
    }

    private void drawBorders(GlobeCamera view) {
        points(borderBuffer, 3);
        GLES20.glUseProgram(borderProgram);
        GLES20.glUniformMatrix4fv(borderMatrix, 1, false, view.matrix, 0);
        vector(borderEye, view.eye, 1);
        GLES20.glLineWidth(Math.max(1, density * 0.6f));
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, borderPoints);
    }

    private void drawNames(GlobeCamera view, double zoom) {
        Locale now = Locale.getDefault();
        if (!now.equals(language)) {
            language = now;
            labels = new Labels(now);
        }
        GLES20.glUseProgram(spriteProgram);
        // The makers of the pictures ask to be named. Above Maps' own logo, clear of the sheet below.
        String by = tiles.credit() + (coming > 0 ? "  \u2193" + coming : "");
        if (!by.equals(credit.text)) {
            if (credit.texture != 0) GLES20.glDeleteTextures(1, new int[] {credit.texture}, 0);
            credit = new Labels.Label(by, 0, false, 0, 0);
        }
        size(credit);
        if (credit.texture == 0) credit.texture = write(credit);
        credit.x = 16 * density + credit.width / 2f;
        credit.y = height * 0.72f;
        double[] at = position;
        boolean seen = at != null && view.faces(at, 0);
        if (seen) {
            if (here.texture == 0) here.texture = dot(here);
            double[] spot = view.project(at);
            here.x = (float) (spot[0] + 1) / 2 * width;
            here.y = (float) (1 - spot[1]) / 2 * height;
        }
        for (Labels.Label label : labels.choose(view, zoom, width, height, 6 * density, seen ? here : null, this::size)) {
            if (Labels.touch(label, credit, 0)) continue;
            if (label.texture == 0) label.texture = write(label);
            sprite(label);
        }
        if (seen) sprite(here);
        sprite(credit);
    }

    private void sprite(Labels.Label label) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, label.texture);
        // On whole pixels, or the letters blur.
        float left = Math.round(label.x - label.width / 2f), top = Math.round(label.y - label.height / 2f);
        GLES20.glUniform4f(spriteBox, left / width * 2 - 1, 1 - top / height * 2, label.width * 2f / width, label.height * 2f / height);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indices, GLES20.GL_UNSIGNED_SHORT, 0);
    }

    private Paint paint(Labels.Label label) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize((label == credit ? 9 : label.sea ? 12 : label.from < 2.8 ? 14 : 12) * density);
        paint.setTypeface(Typeface.create(label == credit ? "sans-serif" : "sans-serif-medium", label.sea ? Typeface.ITALIC : Typeface.NORMAL));
        paint.setStrokeJoin(Paint.Join.ROUND);
        return paint;
    }

    private void size(Labels.Label label) {
        if (label.width != 0) return;
        Paint paint = paint(label);
        label.width = (int) Math.ceil(paint.measureText(label.text) + 4 * density);
        label.height = (int) Math.ceil(paint.descent() - paint.ascent() + 2 * density);
    }

    private int write(Labels.Label label) {
        Bitmap bitmap = Bitmap.createBitmap(label.width, label.height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = paint(label);
        float x = 2 * density, y = density - paint.ascent();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * density);
        paint.setColor(label.sea ? 0x80061a38 : 0xb0101418);
        canvas.drawText(label.text, x, y, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(label.sea ? 0xffa9c8f5 : 0xffffffff);
        canvas.drawText(label.text, x, y, paint);
        int texture = Tiles.upload(bitmap);
        bitmap.recycle();
        return texture;
    }

    private int dot(Labels.Label label) {
        label.width = label.height = Math.round(22 * density);
        Bitmap bitmap = Bitmap.createBitmap(label.width, label.height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float middle = label.width / 2f;
        paint.setColor(0x50000000);
        canvas.drawCircle(middle, middle, 10.5f * density, paint);
        paint.setColor(0xffffffff);
        canvas.drawCircle(middle, middle, 9 * density, paint);
        paint.setColor(0xff1a5cff);
        canvas.drawCircle(middle, middle, 6.5f * density, paint);
        int texture = Tiles.upload(bitmap);
        bitmap.recycle();
        return texture;
    }

    /** Goes down to the level that is sharp enough there, leaving out what is behind the horizon or beside the screen. */
    private void draw(GlobeCamera view, int level, int x, int y) {
        if (!view.sees(level, x, y)) return;
        if (level < Tiles.HIGHEST && !view.sharp(level, x, y)) {
            // The world in 16 tiles is always worth having, to fall back on.
            // So is a step in between, which comes in much sooner than the sharpest pictures.
            if (level == 2 || level == 4) tiles.texture(level, x, y, true);
            for (int i = 0; i < 4; i++) draw(view, level + 1, x * 2 + (i & 1), y * 2 + (i >> 1));
            return;
        }
        int texture = tiles.texture(level, x, y, true), above = 0;
        if (texture == 0) coming++;
        while (texture == 0 && level - ++above >= 2) texture = tiles.texture(level - above, x >> above, y >> above, false);
        if (texture == 0) {
            texture = sea;
            above = 0;
        }
        float size = 1f / (1 << above);
        int rest = (1 << above) - 1;
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glUniform3f(tilePlace, x, y, 1f / (1 << level));
        GLES20.glUniform4f(tilePart, (x & rest) * size, (y & rest) * size, size, size);
        piece(0);
        if (y == 0) piece(1);
        if (y == (1 << level) - 1) piece(-1);
    }

    private void piece(int cap) {
        GLES20.glUniform1f(tileCap, cap);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indices, GLES20.GL_UNSIGNED_SHORT, 0);
    }

    private static void vector(int place, double[] v, double size) {
        GLES20.glUniform3f(place, (float) (v[0] * size), (float) (v[1] * size), (float) (v[2] * size));
    }

    private static int program(String vertex, String fragment) {
        int program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER, vertex));
        GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER, fragment));
        GLES20.glBindAttribLocation(program, 0, "p");
        GLES20.glLinkProgram(program);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) android.util.Log.w("MapsGlobe", GLES20.glGetProgramInfoLog(program), null);
        return program;
    }

    private static int shader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) android.util.Log.w("MapsGlobe", GLES20.glGetShaderInfoLog(shader), null);
        return shader;
    }
}
