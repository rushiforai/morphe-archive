package app.schweizerle.extension.beeper;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.SystemClock;

/**
 * Paints one scene and the glass that bends it. The open chat, the inbox and the studio share this
 * code, so a preview shows exactly what Beeper will show.
 */
public final class ScenePainter {
    public static final String PHOTO = Landscape.PHOTO, RAIN = "rain", NORD = "nord", INK = "ink";
    public static final String OPAL = Opal.SCENE, FJORD = Landscape.FJORD, DUNE = Landscape.DUNE;
    /** The inbox names its northern lights by the option that used to be three soft lights. */
    public static final String AURORA = "aurora";
    public static final String NONE = "solid";

    private static final float TURN = (float) (2 * Math.PI);
    private static final float PHOTO_CLOCK_S = 3600f;
    /** Drops are lenses of their own. Behind them only a soft picture reads as a window. */
    private static final float RAIN_BLUR = .86f;

    /** Everything a scene can be told. */
    public static final class Look {
        public int base = Color.BLACK, warm = 0xff62e6c0, cool = 0xff9b7bff;
        /** Share of the scene over the base colour. */
        public float opacity = 1f;
        public float grain, blur = 1f, saturation = 1f, brightness = 1f;
        public boolean drift = true;
        /** Minute of the day for the landscapes, or negative for now. */
        public float minutes = -1f;
        /** Clock in milliseconds, or negative for the running one. */
        public long clock = -1L;

        /** Lights in the two main colours of a picture. */
        public void lightFrom(Bitmap picture, int accent) {
            int[] lights = ChatTone.lights(picture, accent);
            warm = lights[0];
            cool = lights[1];
        }

        /** Lights in the theme's accent and its neighbour. */
        public void lightFrom(int accent) {
            warm = ChatTone.vivid(accent);
            cool = ChatTone.counter(warm);
        }
    }

    private String scene;
    private RuntimeShader shader, rim;
    private final Paint paint = new Paint();
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap original;
    private float originalBlur = -1f;
    private BitmapShader picture;
    private float pictureSide = 1f;

    static String source(String scene) {
        if (RAIN.equals(scene)) return Scenes.RAIN;
        if (NORD.equals(scene) || AURORA.equals(scene)) return Scenes.NORD;
        if (INK.equals(scene)) return Scenes.INK;
        if (OPAL.equals(scene)) return Opal.SOURCE;
        return Landscape.isPrint(scene) ? Landscape.SOURCE : AvatarBackdrop.PHOTO;
    }

    public static boolean needsPicture(String scene) {
        return PHOTO.equals(scene) || RAIN.equals(scene);
    }

    static float blur(String scene, float wanted) {
        return RAIN.equals(scene) ? Math.max(RAIN_BLUR, wanted) : wanted;
    }

    /** Textures a new shader needs before its first frame. */
    static void prepare(RuntimeShader target, String scene) {
        if (Landscape.isPrint(scene)) Landscape.bind(target, scene);
        else if (needsPicture(scene)) bindPicture(target, placeholder(), 1f);
    }

    static void bindPicture(RuntimeShader target, BitmapShader image, float side) {
        target.setInputShader("uAvatar", image);
        target.setFloatUniform("uAvatarSize", side, side);
    }

    static BitmapShader pictureShader(Bitmap bitmap) {
        BitmapShader image = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        image.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
        return image;
    }

    private static BitmapShader placeholder() {
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        pixel.eraseColor(SchemeColors.baseColor());
        return new BitmapShader(pixel, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
    }

    /** One turn of a scene's clock. Rain needs time to run, light may breathe faster. */
    private static float phase(Look look, long period) {
        if (!Landscape.motion(look.drift)) return .9f;
        long clock = look.clock < 0 ? SystemClock.uptimeMillis() : look.clock;
        return (clock % period) * (TURN / period);
    }

    static void uniforms(RuntimeShader target, String scene, Look look, float w, float h) {
        target.setFloatUniform("uWindow", w, h);
        target.setFloatUniform("uDay", SchemeColors.isDark(look.base) ? 0f : 1f);
        Landscape.color(target, "uBase", look.base);
        if (Landscape.isPrint(scene)) {
            target.setFloatUniform("uClock", phase(look, 42_000L));
            target.setFloatUniform("uStrength", look.opacity);
            target.setFloatUniform("uGrain", look.grain);
            Landscape.hour(target, look.minutes);
            return;
        }
        if (PHOTO.equals(scene)) {
            long clock = look.clock < 0 ? SystemClock.uptimeMillis() : look.clock;
            target.setFloatUniform("uClock", (clock / 1000f) % PHOTO_CLOCK_S);
            target.setFloatUniform("uBlur", look.blur);
            target.setFloatUniform("uStrength", look.opacity);
            target.setFloatUniform("uDrift", Landscape.motion(look.drift) ? 1f : 0f);
        } else {
            target.setFloatUniform("uLight", look.opacity);
            target.setFloatUniform("uPhase", phase(look, RAIN.equals(scene) ? 64_000L : OPAL.equals(scene) ? 36_000L : 52_000L));
        }
        if (needsPicture(scene)) {
            target.setFloatUniform("uSaturation", look.saturation);
            target.setFloatUniform("uBrightness", look.brightness);
        }
        if (NORD.equals(scene) || INK.equals(scene) || AURORA.equals(scene)) {
            Landscape.color(target, "uWarm", look.warm);
            Landscape.color(target, "uCool", look.cool);
        }
    }

    /** The profile picture for previews. Beeper's chats bind their own. */
    public void portrait(Bitmap bitmap) {
        if (original == bitmap) return;
        original = bitmap;
        originalBlur = -1f;
    }

    /** A picture that has already been blurred. */
    void picture(BitmapShader image, float side) {
        if (picture == image) return;
        picture = image;
        pictureSide = side;
        if (shader != null) bindPicture(shader, image, side);
        if (rim != null) bindPicture(rim, image, side);
    }

    /** Whether the painter already has the picture the scene needs. */
    boolean holds(String wanted, BitmapShader image) {
        return !needsPicture(wanted) || image != null && picture == image;
    }

    private void select(String wanted, Look look) {
        if (!wanted.equals(scene)) {
            scene = wanted;
            shader = new RuntimeShader(ChatMotion.wrap(source(wanted)));
            rim = null;
            prepare(shader, wanted);
            if (needsPicture(wanted) && picture != null) bindPicture(shader, picture, pictureSide);
        }
        float amount = blur(wanted, look.blur);
        if (needsPicture(wanted) && original != null && originalBlur != amount) {
            originalBlur = amount;
            Bitmap soft = Blur.soften(original, amount);
            picture(pictureShader(soft), soft.getWidth());
        }
    }

    /** Fills w by h with the scene. The iris opens it from a point, 1 is fully open. */
    public void draw(Canvas canvas, String wanted, Look look, float w, float h, float dp,
                     ChatMotion.Motion motion, float eyeX, float eyeY, float opening) {
        select(wanted, look);
        shader.setFloatUniform("iResolution", w, h);
        shader.setFloatUniform("iTime", 0f);
        uniforms(shader, wanted, look, w, h);
        motion.bind(shader, look.drift, dp, eyeX, eyeY, opening);
        paint.setShader(shader);
        canvas.drawRect(0, 0, w, h, paint);
    }

    /** What a pane needs to know about itself: corner radius, strength and whether colours split. */
    public static final class Pane {
        public float radius, depth;
        public boolean prism;
    }

    /**
     * Draws the bent rim of a pane. The pane's own corner lies at atX, atY of the scene that the
     * last call of {@link #scene} described.
     */
    public void bend(Canvas canvas, Path shape, RectF box, Pane pane, float atX, float atY) {
        rim.setFloatUniform("uAt", atX, atY);
        rim.setFloatUniform("uBox", box.left, box.top, box.width(), box.height());
        rim.setFloatUniform("uPane", pane.radius, .35f + .65f * pane.depth, pane.prism ? 1f : 0f, pane.prism ? 0f : 1f);
        rimPaint.setShader(rim);
        canvas.drawPath(shape, rimPaint);
    }

    /** Prepares {@link #bend} for the panes of one frame. */
    public void scene(String wanted, Look look, float w, float h, float dp,
                      ChatMotion.Motion motion, float eyeX, float eyeY, float opening) {
        select(wanted, look);
        if (rim == null) {
            rim = new RuntimeShader(BubbleGlass.PLACE + ChatMotion.scene(source(wanted)) + BubbleGlass.RIM);
            prepare(rim, wanted);
            if (needsPicture(wanted) && picture != null) bindPicture(rim, picture, pictureSide);
        }
        rim.setFloatUniform("iResolution", w, h);
        rim.setFloatUniform("iTime", 0f);
        uniforms(rim, wanted, look, w, h);
        motion.bind(rim, look.drift, dp, eyeX, eyeY, opening);
    }
}
