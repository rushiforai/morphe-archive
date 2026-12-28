package app.schweizerle.extension.beeper;

import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RuntimeShader;
import android.graphics.Shader;

import java.util.Random;

/**
 * Two original prints that live through the day. The land is drawn once; sky, sun, moon, stars and
 * the light on the water follow the clock on the GPU.
 */
public final class Landscape {
    public static final String FJORD = "fjord";
    public static final String DUNE = "dune";
    public static final String PHOTO = "photo";
    private static final int WIDTH = 640, HEIGHT = 1280, NOISE = 128, STARS = 170;
    private static final Shader.TileMode CLAMP = Shader.TileMode.CLAMP;
    private static final Print[] PRINTS = new Print[2];
    private static BitmapShader paper;
    private static long minuteStamp = -1;
    private static int minuteOfDay;

    // Beeper supplies iResolution in chat-local pixels. The window and the chat must agree
    // on the crop, including when the keyboard changes the height of the chat.
    static final String SOURCE = """
            uniform float2 iResolution, uWindow;
            uniform float iTime, uClock, uGrain, uStrength, uNorth, uDay;
            uniform float3 uBase, uSky, uGlow;
            // Place of sun or moon in the print, then how much of the night is there.
            uniform float3 uOrb;
            uniform shader uPrint, uMask, uPaper;
            half4 main(float2 p) {
                p.y += uWindow.y - iResolution.y;
                float2 uv = p / max(uWindow, float2(1));
                float t = uClock + 0. * iTime;
                float2 q = (uv - .5) * .96 + .5;
                q.x += .018 * sin(t) * (1. - uv.y);
                float aspect = clamp(uWindow.y / max(1., uWindow.x), .5, 2.4);
                float squash = .32 + aspect * .34;
                q.y = (q.y - .45) * squash + .45;
                float2 px = q * float2(640, 1280);
                float3 ink = uPrint.eval(px).rgb;
                // Red is land, green is water, blue are the stars.
                float3 mask = uMask.eval(px).rgb;
                float air = 1. - mask.r, night = uOrb.z;
                float value = dot(ink, float3(.30, .59, .11));
                float3 lit = mix(uSky, uGlow, .45 * (1. - night) * smoothstep(.20, .46, q.y) * air);
                float3 col = mix(ink, lit * (.10 + 1.48 * value), .62 + .20 * air) * mix(1.05, .58 + .30 * uDay, night);
                float2 off = (q - uOrb.xy) * float2(1., aspect / squash);
                float dist = length(off);
                float r = mix(mix(.082, .058, uNorth), .046, night);
                float disc = 1. - smoothstep(r - .0015, r + .0015, dist);
                disc *= 1. - night * (1. - smoothstep(r * .94, r * .94 + .003, length(off - float2(.44, -.24) * r)));
                float halo = .40 * exp(-6. * max(0., dist - r)) + .13 * exp(-1.9 * dist);
                col += uGlow * halo * (1. - .60 * mask.r) * mix(1., .55, night);
                col = mix(col, max(col, mix(uGlow, float3(1.), .55)), disc * air);
                col = mix(col, uGlow, .34 * air * (1. - smoothstep(.0004, .0025, abs(dist - r - .022))) * (1. - night));
                col += mask.b * air * night * (.72 + .28 * sin(3. * t + 60. * q.x)) * float3(.85, .92, 1.);
                // Broken light on the water, widening towards the shore.
                float below = max(0., q.y - .545);
                float side = (q.x - uOrb.x) / (.035 + .34 * below);
                float path = exp(-side * side) * exp(-3.2 * below);
                float dash = .5 + .5 * sin(px.y * 1.9 + 3. * sin(px.x * .061 + 2. * t) + 2. * sin(px.x * .017 - t));
                col += uGlow * mask.g * path * smoothstep(.42, .95, dash) * mix(.75, .45, night);
                float beam = .36 + .32 * sin(t * 2.) - .28 * uv.y;
                col *= .90 + .14 * smoothstep(0., .42, .42 - abs(uv.x - beam)) * (1. - night);
                col = clamp(col, 0., 1.);
                // Haze over the same print on a light theme.
                float3 vivid = clamp(mix(float3(dot(col, float3(.30, .59, .11))), col, 1.45), 0., 1.);
                col = mix(col, 1. - (1. - vivid) * (.31 + .13 * uv.y), uDay);
                float grain = (uPaper.eval(p * .75).r - .5) * uGrain * .12;
                return half4(mix(uBase, col + grain, uStrength), 1);
            }
            """;

    /** The land in colour, and where land, water and stars are. */
    private static final class Print {
        final BitmapShader ink, mask;

        Print(boolean north) {
            Bitmap picture = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
            Bitmap areas = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
            areas.eraseColor(Color.BLACK);
            illustrate(new Canvas(picture), new Canvas(areas), north);
            ink = shader(picture);
            mask = shader(areas);
        }

        private static BitmapShader shader(Bitmap bitmap) {
            BitmapShader shader = new BitmapShader(bitmap, CLAMP, CLAMP);
            shader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
            return shader;
        }
    }

    private Landscape() {
    }

    public static boolean isPrint(String value) {
        return FJORD.equals(value) || DUNE.equals(value);
    }

    public static boolean motion(boolean requested) {
        return requested && ValueAnimator.areAnimatorsEnabled();
    }

    static void bind(RuntimeShader target, String scene) {
        int index = FJORD.equals(scene) ? 0 : 1;
        if (PRINTS[index] == null) PRINTS[index] = new Print(index == 0);
        if (paper == null) {
            Random random = new Random(85);
            int[] values = new int[NOISE * NOISE];
            for (int i = 0; i < values.length; i++) {
                int grey = random.nextInt(256);
                values[i] = Color.rgb(grey, grey, grey);
            }
            paper = new BitmapShader(Bitmap.createBitmap(values, NOISE, NOISE, Bitmap.Config.ARGB_8888),
                    Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        }
        target.setFloatUniform("uNorth", index == 0 ? 1f : 0f);
        target.setInputShader("uPrint", PRINTS[index].ink);
        target.setInputShader("uMask", PRINTS[index].mask);
        target.setInputShader("uPaper", paper);
    }

    /** Sky, sun and moon at a minute of the day, or right now for a negative value. */
    static void hour(RuntimeShader target, float minutes) {
        float at = minutes < 0 ? now() : minutes;
        float path = Sky.path(at);
        color(target, "uSky", Sky.color(at, true));
        color(target, "uGlow", Sky.glow(at, true));
        target.setFloatUniform("uOrb", .13f + .74f * path,
                .415f - .20f * (float) Math.sin(Math.PI * path), Sky.night(at));
    }

    private static int now() {
        long minute = System.currentTimeMillis() / 60_000L;
        if (minute != minuteStamp) {
            minuteStamp = minute;
            minuteOfDay = Sky.minutes(System.currentTimeMillis());
        }
        return minuteOfDay;
    }

    static void color(RuntimeShader target, String name, int color) {
        target.setFloatUniform(name, Color.red(color) / 255f, Color.green(color) / 255f, Color.blue(color) / 255f);
    }

    private static void illustrate(Canvas c, Canvas areas, boolean north) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random rand = new Random(184);
        p.setShader(new LinearGradient(0, 0, 0, 730, north
                ? new int[]{0xff123052, 0xff2b7690, 0xff74d8ca}
                : new int[]{0xff3b2347, 0xffa44d52, 0xffffbd76}, null, CLAMP));
        c.drawPaint(p);
        p.setShader(null);
        for (int i = 0; i < STARS; i++) {
            p.setColor(Color.rgb(0, 0, 90 + rand.nextInt(166)));
            areas.drawCircle(rand.nextInt(WIDTH), rand.nextInt(560), .5f + rand.nextFloat() * 1.3f, p);
        }
        p.setStrokeWidth(1.4f);
        if (north) fjord(c, areas, p, rand);
        else dunes(c, areas, p);
    }

    private static void fjord(Canvas c, Canvas areas, Paint p, Random rand) {
        ridge(c, areas, p, 0xff428698, 0,535, 95,421, 185,574, 272,500, 372,603, 566,455, 640,518);
        ridge(c, areas, p, 0xff28617a, 0,424, 52,468, 140,389, 199,487, 251,515, 304,600, 440,676, 640,720);
        ridge(c, areas, p, 0x8879d1c9, 58,463, 140,389, 199,487, 145,433, 152,465, 126,428, 89,455);
        ridge(c, areas, p, 0xff183c5b, 0,645, 221,701, 392,626, 512,552, 545,557, 640,467);
        ridge(c, areas, p, 0xff10263e, 0,503, 94,551, 167,639, 305,700, 640,704);
        p.setShader(new LinearGradient(0, 698, 0, 1140, 0xff368792, 0xff09152c, CLAMP));
        c.drawRect(0, 698, WIDTH, HEIGHT, p);
        p.setShader(null);
        p.setColor(0xffffff00);
        areas.drawRect(0, 698, WIDTH, HEIGHT, p);
        ridge(c, areas, p, 0xff0a1930, 0,764, 95,801, 252,944, 419,1012, 546,891, 640,843);
        for (int i = 0; i < 90; i++) {
            float x = rand.nextFloat() * 660;
            float y = 1040 - Math.abs(358 - x) * .72f;
            float height = 24 + rand.nextFloat() * 115;
            for (int j = 0; j < 5; j++) {
                float r = height * (.08f + .035f * j);
                float top = y - height + j * height * .16f;
                ridge(c, areas, p, 0xff0a1930, x,top, x-r,top+height*.48f, x+r,top+height*.48f);
            }
        }
    }

    private static void dunes(Canvas c, Canvas areas, Paint p) {
        dune(c, areas, p, 0xffbf6051, 0xff9a4046, 482, 428, 710, 501);
        dune(c, areas, p, 0xff973949, 0xff622840, 566, 822, 372, 584);
        dune(c, areas, p, 0xff682d48, 0xff361b36, 621, 519, 891, 768);
        dune(c, areas, p, 0xff44203b, 0xff21172e, 918, 954, 618, 657);
        dune(c, areas, p, 0xff251932, 0xff100f1f, 803, 664, 1114, 975);
    }

    private static void ridge(Canvas c, Canvas areas, Paint p, int color, float... xy) {
        Path path = new Path();
        path.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i + 1]);
        if (xy[0] == 0 && xy[xy.length - 2] == 640) {
            path.lineTo(640, 1280);
            path.lineTo(0, 1280);
        }
        path.close();
        p.setColor(color);
        c.drawPath(path, p);
        p.setColor(Color.RED);
        areas.drawPath(path, p);
    }

    private static void dune(Canvas c, Canvas areas, Paint p, int a, int b, int left, int first, int second, int right) {
        Path path = new Path();
        path.moveTo(0, left);
        path.cubicTo(225, first, 422, second, 640, right);
        path.lineTo(640, 1280);
        path.lineTo(0, 1280);
        path.close();
        p.setAlpha(255);
        p.setShader(new LinearGradient(0, Math.min(first, second), 0, Math.max(first, second), a, b, CLAMP));
        c.drawPath(path, p);
        p.setShader(null);
        p.setColor(Color.RED);
        areas.drawPath(path, p);
        p.setStyle(Paint.Style.STROKE);
        c.save();
        for (int i = 0; i < 17; i++) {
            p.setColor(Color.argb(i == 0 ? 105 : 36 - 2 * i, 255, 188, 135));
            c.drawPath(path, p);
            c.translate(0, 4 + i);
        }
        c.restore();
        p.setStyle(Paint.Style.FILL);
    }
}
