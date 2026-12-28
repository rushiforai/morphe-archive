package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;
import android.graphics.RuntimeShader;
import android.os.SystemClock;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * What moves over a chat's scene: light that follows the scroll, waves around a finger or a new
 * message, and the opening from the profile picture. Runs on Beeper's own shader clock.
 */
public final class ChatMotion {
    public static final String WAVES_OFF = "off", WAVES_MESSAGES = "messages", WAVES_TOUCH = "touch";

    /** Adds the motion to a scene, whose own main has been renamed to wallpaper. */
    static final String PASS = """
            uniform float2 uImpulse;
            // A ring is x, y, age and strength. The iris is x, y, opening and the size of one dp.
            uniform float4 uRingA, uRingB, uIris;
            void ring(float2 at, float4 r, inout float2 push, inout float crest) {
                if (r.w <= 0.) return;
                float2 d = at - r.xy;
                float len = length(d) + .01;
                float rest = (1. - r.z) * (1. - r.z);
                float front = (len - (14. + 340. * (1. - rest)) * uIris.w) / (uIris.w * (22. + 46. * r.z));
                float swell = exp(-front * front) * r.w * rest;
                push += d / len * swell * sin(front * 2.6) * 17. * uIris.w;
                crest += swell * cos(front * 2.6) * (.62 - .38 * (d.x + d.y) / len);
            }
            half4 look(float2 p) {
                float2 at = p + float2(0., uWindow.y - iResolution.y);
                float2 push = float2(0.);
                float crest = 0.;
                ring(at, uRingA, push, crest);
                ring(at, uRingB, push, crest);
                float3 rgb = wallpaper(p + push).rgb;
                float3 lit = mix(min(float3(1.), rgb * 1.35 + float3(.46, .51, .56)), rgb * float3(.38, .58, .80), uDay);
                float2 uv = at / max(uWindow, float2(1.));
                float beam = uv.y + .26 * uv.x - (.61 + .34 * uImpulse.x);
                float shine = (1. - smoothstep(0., .26, abs(beam))) * abs(uImpulse.x);
                float halo = 1. - smoothstep(0., 1., length((uv - float2(.24, .89)) * float2(1.43, 4.4)));
                rgb = mix(rgb, lit, clamp(.087 * shine + .18 * halo * uImpulse.y + .17 * crest, 0., 1.));
                if (uIris.z < 1.) {
                    float len = length(at - uIris.xy);
                    float soft = uIris.w * (70. + 90. * uIris.z);
                    float far = length(max(uIris.xy, uWindow - uIris.xy)) + soft;
                    float edge = (uIris.z * far - len) / soft;
                    float ringLight = exp(-14. * (edge - .16) * (edge - .16)) * (1. - uIris.z);
                    rgb = mix(uBase, mix(rgb, lit, .55 * ringLight), smoothstep(0., .8, edge));
                }
                return half4(rgb, 1.);
            }
            """;
    static final String MAIN = "half4 main(float2 p) { return look(p); }";

    static final Motion CHAT = new Motion();
    private static final float TOUCH = .42f, RECEIVED = 1f, SENT = .8f;
    private static volatile Field first;
    private static Field index, consumed, message, own;
    private static Method timestamp;
    private static volatile boolean unsupported;
    private static String waves;
    private static float width, height;

    private ChatMotion() {}

    static void resetSettings() {
        waves = null;
    }

    /** The scene and its motion, ready for any main that calls look(p). */
    static String scene(String source) {
        return source.replace(" main(", " wallpaper(") + "\n" + PASS;
    }

    static String wrap(String source) {
        return scene(source) + MAIN;
    }

    static void begin(boolean enabled) {
        CHAT.begin(enabled);
    }

    static void window(float w, float h) {
        width = w;
        height = h;
    }

    private static String waves() {
        if (waves == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) return WAVES_OFF;
            waves = preferences.getString(PatchSettings.KEY_WAVES, PatchSettings.DEFAULT_WAVES);
        }
        return waves;
    }

    /** A finger touches the picture at a point of the window. */
    static void touch(float x, float y) {
        if (CHAT.running && WAVES_TOUCH.equals(waves())) CHAT.drop(x, y, TOUCH);
    }

    // Only 4.64.0, guarded by ConversationViewportFingerprint. No message bodies or keys.
    public static void sample(Object layout, Object latest) {
        if (!CHAT.running || unsupported || layout == null) return;
        try {
            if (first == null) {
                Field item = layout.getClass().getDeclaredField("a");
                index = item.getType().getDeclaredField("a");
                consumed = layout.getClass().getDeclaredField("d");
                index.setAccessible(true);
                consumed.setAccessible(true);
                item.setAccessible(true);
                timestamp = Class.forName("lx2", false, layout.getClass().getClassLoader()).getMethod("j");
                first = item;
            }
            Object visible = first.get(layout);
            if (visible == null) return;
            long time = timestamp.getDeclaringClass().isInstance(latest) ? (Long) timestamp.invoke(latest) : 0;
            boolean arrived = CHAT.sample(index.getInt(visible), consumed.getFloat(layout), time);
            if (arrived && !WAVES_OFF.equals(waves())) {
                boolean mine = sentByMe(latest);
                CHAT.drop(width * (mine ? .84f : .16f), height * .84f, mine ? SENT : RECEIVED);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            unsupported = true;
        }
    }

    /** An item of the timeline holds its message (zx8) in one field. Its w says isSentByMe. */
    private static boolean sentByMe(Object item) {
        try {
            if (message == null || message.getDeclaringClass() != item.getClass()) {
                message = null;
                for (Field field : item.getClass().getDeclaredFields()) {
                    if (!field.getType().getName().equals("zx8")) continue;
                    own = field.getType().getDeclaredField("w");
                    own.setAccessible(true);
                    field.setAccessible(true);
                    message = field;
                }
            }
            Object content = message == null ? null : message.get(item);
            return content != null && own.getBoolean(content);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** The state of one moving scene. Timeline and drawing run on different threads. */
    public static final class Motion {
        private final Envelope light = new Envelope();
        private final Ring[] rings = {new Ring(), new Ring()};
        private volatile boolean running;

        public synchronized void begin(boolean enabled) {
            running = enabled;
            light.reset();
            for (Ring ring : rings) ring.strength = 0;
        }

        /** Something falls into the picture at x, y. */
        public synchronized void drop(float x, float y, float strength) {
            Ring older = rings[0].start <= rings[1].start ? rings[0] : rings[1];
            older.start(x, y, strength, SystemClock.uptimeMillis());
        }

        synchronized boolean sample(int firstIndex, float scroll, long stamp) {
            return light.sample(SystemClock.uptimeMillis(), System.currentTimeMillis(), firstIndex, scroll, stamp);
        }

        synchronized void bind(RuntimeShader shader, boolean animate, float dp, float eyeX, float eyeY, float opening) {
            long now = SystemClock.uptimeMillis();
            boolean on = running && Landscape.motion(true), glides = on && animate;
            shader.setFloatUniform("uImpulse", glides ? light.sweep(now) : 0, glides ? light.arrival(now) : 0);
            rings[0].bind(shader, "uRingA", now, on);
            rings[1].bind(shader, "uRingB", now, on);
            shader.setFloatUniform("uIris", eyeX, eyeY, opening, dp);
        }

        /** Whether the picture changes faster than its slow drift. */
        public synchronized boolean lively() {
            long now = SystemClock.uptimeMillis();
            return running && (Math.abs(light.sweep(now)) > .002f || light.arrival(now) > .002f
                    || rings[0].strength(now) > 0 || rings[1].strength(now) > 0);
        }
    }

    /** One wave. It widens fast at first and has faded before it reaches the far edge. */
    static final class Ring {
        static final float LIFE_MS = 1250f;
        float x, y, strength;
        long start;

        void start(float x, float y, float strength, long now) {
            this.x = x;
            this.y = y;
            this.strength = strength;
            start = now;
        }

        float age(long now) {
            return Math.min(1f, Math.max(0, now - start) / LIFE_MS);
        }

        float strength(long now) {
            return age(now) >= 1f ? 0 : strength;
        }

        private void bind(RuntimeShader shader, String name, long now, boolean on) {
            shader.setFloatUniform(name, x, y, age(now), on ? strength(now) : 0);
        }
    }

    /** Monotonic time for animation, epoch milliseconds only for rejecting old history. */
    static final class Envelope {
        long newest, moved, received;
        float speed;

        void reset() {
            newest = moved = received = 0;
            speed = 0;
        }

        /** Returns true when this sample shows a message that has just arrived. */
        boolean sample(long now, long wall, int firstIndex, float scroll, long stamp) {
            if (Math.abs(scroll) > .5f) {
                speed = Math.max(-1f, Math.min(1f, .66f*sweep(now) + scroll/58f));
                moved = now;
            }
            if (stamp <= newest) return false;
            boolean arrived = newest != 0 && firstIndex == 0 && wall-stamp >= -2000 && wall-stamp < 10000;
            if (arrived) received = now;
            newest = stamp;
            return arrived;
        }

        float sweep(long now) {
            float t = Math.max(0, 1f-(now-moved)/490f);
            return speed*t*t;
        }

        float arrival(long now) {
            if (received == 0) return 0;
            float t = Math.min(1, (now-received)/850f);
            return 6.75f*t*(1-t)*(1-t);
        }
    }
}
