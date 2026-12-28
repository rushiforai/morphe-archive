package app.schweizerle.extension.beeper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.WindowInsets;

import app.schweizerle.extension.beeper.settings.PatchSettingsActivity;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Shows a local print or the blurred avatar of the open chat behind the whole window.
 *
 * The app draws a background shader in the message area only. That shader is replaced by one that
 * samples the avatar, and the same picture is drawn as the window background, which shows through
 * the top bar once the patch "Translucent surfaces" makes it transparent. Both use window
 * coordinates, so the two layers line up.
 *
 * The avatar is read from the screen (the header of the chat). Obfuscation hides where the app
 * keeps the image, and a blurred backdrop does not need more than those few pixels.
 */
@SuppressWarnings("unused")
public final class AvatarBackdrop {

    private static final String SHADER_NAME = "schweizerle-avatar-backdrop";

    static final String PHOTO = """
            uniform float2 iResolution;
            uniform float iTime;
            uniform shader uAvatar;
            uniform float2 uAvatarSize, uWindow;
            uniform float uClock, uStrength, uSaturation, uBrightness, uDrift, uBlur, uDay;
            uniform float3 uBase;
            // Night dims the picture toward black, day lifts it toward white by the same measure.
            float3 tone(float2 at) {
                float3 c = uAvatar.eval(at).rgb;
                c = clamp(mix(float3(dot(c, float3(.299, .587, .114))), c, uSaturation), 0., 1.);
                return mix(c * uBrightness, 1. - (1. - c) * uBrightness * .74, uDay);
            }
            half4 main(float2 p) {
                // The message area ends at the bottom of the window; shift to window coordinates.
                float2 at = p + float2(0., uWindow.y - iResolution.y);
                float2 uv = at / max(uWindow, float2(1.));
                float t = uClock + iTime * 0.;
                float2 c = at - .5 * uWindow;
                float a = uDrift * .10 * sin(t * .13);
                c = float2(c.x * cos(a) - c.y * sin(a), c.x * sin(a) + c.y * cos(a));
                c += uDrift * .03 * uWindow * float2(sin(t * .11), cos(t * .09));
                // A blurred portrait breathes: two slow swells carry its colours around.
                c += uDrift * uBlur * uWindow * .055 * float2(sin(3.1 * uv.y + t * .21), sin(2.6 * uv.x - t * .17));
                float scale = (1.13 + .15 * uBlur) * max(uWindow.x / uAvatarSize.x, uWindow.y / uAvatarSize.y);
                float3 img = tone(c / scale + .5 * uAvatarSize);
                float rim = smoothstep(.16, .68, length((uv - .5) * float2(.91, 1.26)));
                // The corners borrow colour from the same portrait. Leave sharp photos intact.
                img = mix(img, tone((.13 + .74 * uv) * uAvatarSize), .56 * rim * uBlur);
                float lamp = 1. - smoothstep(0., .75, length((uv - float2(.18 + .10 * sin(t * .15), .05)) * float2(1., .8)));
                img = mix(img, mix(1. - (1. - img) * (1. - img), img * img, uDay * .5), .30 * lamp * uBlur);
                return half4(mix(uBase, img, uStrength * (1. - .27 * uBlur * (1. - rim))), 1.);
            }
            """;

    /** Header avatar: centre in dp from the left edge and from the bottom of the status bar. */
    private static final float AVATAR_CENTER_X_DP = 75.4f;
    private static final float AVATAR_CENTER_Y_DP = 32f;
    /** Half the side of the square that fits inside the round avatar. */
    private static final float AVATAR_SAMPLE_HALF_DP = 13f;

    private static final int SAMPLE_SIZE_PX = 48;
    /** The avatar loads after the screen opens, so it is read a few times. */
    private static final long[] CAPTURE_DELAYS_MS = {300L, 900L, 2500L};

    private static final long CHAT_CLOSED_AFTER_MS = 350L;
    private static final long CLOSE_CHECK_MARGIN_MS = 20L;
    private static final Runnable CLOSE_CHECK = AvatarBackdrop::redrawBackground;
    private static final float OPEN_MS = 680f, CLOSE_MS = 380f;
    private static final float MIN_BRIGHTNESS = 0.12f;
    /** The inbox scene drifts this long after a touch, and the last part of it is the way to rest. */
    private static final long AWAKE_MS = 4200L, REST_MS = 1600L;
    private static final long SETTLE_MS = 900L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final AvatarLibrary LIBRARY = new AvatarLibrary();

    private static Boolean enabled;
    private static boolean glassBars;
    private static String chatScene;
    private static String listScene;
    private static final ScenePainter.Look chatLook = new ScenePainter.Look();
    private static final ScenePainter.Look listLook = new ScenePainter.Look();
    private static final ChatMotion.Motion STILL = new ChatMotion.Motion();
    private static ScenePainter chatPainter = new ScenePainter();
    private static ScenePainter listPainter = new ScenePainter();
    private static float chatOpacity;
    private static boolean fromFile;

    private static WeakReference<RuntimeShader> currentShader = new WeakReference<>(null);
    private static Bitmap avatar;
    private static BitmapShader avatarShader;
    private static BitmapShader boundShader;
    private static float windowWidth, windowHeight, density, eyeX, eyeY;
    private static float iris, closingFrom;
    private static long openedMs, awakeUntil, listStamp, rimStamp;
    private static double listClock;
    private static WeakReference<BackdropDrawable> drawable = new WeakReference<>(null);
    private static long lastContentDrawMs;
    private static boolean nativeChat;
    private static float fade;
    private static long lastFadeStepMs;

    static void resetSettings() {
        MAIN.removeCallbacks(CLOSE_CHECK);
        currentShader.clear();
        ChatMotion.begin(false);
        drawable.clear();
        avatar = null;
        avatarShader = null;
        boundShader = null;
        lastContentDrawMs = 0;
        nativeChat = false;
        fade = iris = closingFrom = 0;
        rimStamp = 0;
        enabled = null;
        chatPainter = new ScenePainter();
        listPainter = new ScenePainter();
    }

    private AvatarBackdrop() {
    }

    // region Hooks

    /** Makes the name of the selected shader non-empty, so the app continues to the lookup. */
    public static String shaderName(String name) {
        if (isEnabled()) return SHADER_NAME;
        // A stock background can be static, with no shader frames to observe.
        if (glassBars && !nativeChat) {
            nativeChat = true;
            redrawBackground();
        }
        return name;
    }

    static void inboxComposed() {
        if (nativeChat) {
            nativeChat = false;
            redrawBackground();
        }
    }

    /** Replaces the source the app found for the selected shader. */
    public static Object shaderSource(Object source) {
        return isEnabled() ? sourceCode() : source;
    }

    private static String sourceCode() {
        return ChatMotion.wrap(ScenePainter.source(chatScene));
    }

    /** Called when the app prepares a new background shader, which happens when a chat opens. */
    public static void onShaderSetup(RuntimeShader shader) {
        try {
            if (shader == null || !isEnabled() || currentShader.get() == shader) {
                return;
            }
            currentShader = new WeakReference<>(shader);
            redrawBackground();
            ChatMotion.begin(true);
            boundShader = null;
            fromFile = false;
            avatar = null;
            avatarShader = null;
            openedMs = SystemClock.uptimeMillis();
            ChatTone.reset();
            ScenePainter.prepare(shader, chatScene);
            for (long delay : CAPTURE_DELAYS_MS) {
                MAIN.postDelayed(() -> capture(shader), delay);
            }
        } catch (RuntimeException e) {
            // A shader that is not the backdrop shader, such as a preview. Leave it alone.
        }
    }

    /** Called before every frame of the message area. */
    public static void onDraw(RuntimeShader shader) {
        try {
            if (shader == null || !isEnabled() || currentShader.get() != shader) {
                return;
            }
            if (lastContentDrawMs == 0L) Log.i("SchweizerlePatches", "Glass pass backdrop ready");
            lastContentDrawMs = SystemClock.uptimeMillis();
            Activity activity = Host.resumedActivity();
            if (activity == null || activity instanceof PatchSettingsActivity) {
                return;
            }
            View decor = activity.getWindow().getDecorView();
            BackdropDrawable background = ensureDrawable(activity);
            measure(decor);
            stepFade();
            if (avatarShader != null && boundShader != avatarShader) {
                ScenePainter.bindPicture(shader, avatarShader, avatar.getWidth());
                boundShader = avatarShader;
            }
            describeChat();
            ScenePainter.uniforms(shader, chatScene, chatLook, windowWidth, windowHeight);
            ChatMotion.CHAT.bind(shader, chatLook.drift, density, eyeX, eyeY, iris);
            background.invalidateSelf();
            BubbleGlass.sceneMoved(Landscape.motion(chatLook.drift),
                    iris < 1f || ChatMotion.CHAT.lively() || lastContentDrawMs - openedMs < SETTLE_MS
                            || ChatTone.isChanging());
            // When the chat closes, nothing draws the window background again. This check after the
            // last chat frame starts the fade-out; every new chat frame pushes it back.
            MAIN.removeCallbacks(CLOSE_CHECK);
            MAIN.postDelayed(CLOSE_CHECK, CHAT_CLOSED_AFTER_MS + CLOSE_CHECK_MARGIN_MS);
        } catch (RuntimeException e) {
            // Never let the backdrop break the chat.
        }
    }

    // endregion

    private static boolean isEnabled() {
        if (android.os.Build.VERSION.SDK_INT < 33) return false;
        if (enabled == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return false;
            }
            chatScene = preferences.getString(PatchSettings.KEY_CHAT_SCENE, Landscape.PHOTO);
            listScene = preferences.getString(PatchSettings.KEY_LIST_BACKGROUND, PatchSettings.DEFAULT_LIST_BACKGROUND);
            readLooks(preferences);
            enabled = preferences.getBoolean(PatchSettings.KEY_BACKDROP, true);
            glassBars = PatchSettings.glassBars(preferences);
            Log.i("SchweizerlePatches", "Glass pass setup: backdrop=" + enabled
                    + " glass=" + Surfaces.isGlass() + " optics=" + Optics.enabled());
            Host.ensureTracking();
        }
        return enabled;
    }

    private static void readLooks(SharedPreferences preferences) {
        boolean picture = ScenePainter.needsPicture(chatScene);
        chatOpacity = picture
                ? preferences.getFloat(PatchSettings.KEY_BACKDROP_STRENGTH, PatchSettings.DEFAULT_BACKDROP_STRENGTH)
                : preferences.getFloat(PatchSettings.KEY_PRINT_OPACITY, PatchSettings.DEFAULT_PRINT_OPACITY);
        chatLook.grain = listLook.grain = preferences.getFloat(PatchSettings.KEY_GRAIN, PatchSettings.DEFAULT_GRAIN);
        chatLook.saturation = preferences.getFloat(PatchSettings.KEY_BACKDROP_SATURATION, PatchSettings.DEFAULT_BACKDROP_SATURATION);
        chatLook.brightness = preferences.getFloat(PatchSettings.KEY_BACKDROP_BRIGHTNESS, PatchSettings.DEFAULT_BACKDROP_BRIGHTNESS);
        chatLook.blur = ScenePainter.blur(chatScene,
                preferences.getFloat(PatchSettings.KEY_BACKDROP_BLUR, PatchSettings.DEFAULT_BACKDROP_BLUR));
        chatLook.drift = preferences.getBoolean(PatchSettings.KEY_BACKDROP_DRIFT, true);
        listLook.opacity = preferences.getFloat(PatchSettings.KEY_LIST_OPACITY,
                preferences.getFloat(PatchSettings.KEY_PRINT_OPACITY, PatchSettings.DEFAULT_LIST_OPACITY));
    }

    /** Colours can change with every frame: the theme, or a picture that has just been read. */
    private static void describeChat() {
        chatLook.base = SchemeColors.baseColor();
        chatLook.opacity = chatOpacity * (chatIsOpen() || closingFrom <= 0f ? 1f : fade / closingFrom);
        chatLook.warm = ChatTone.warm();
        chatLook.cool = ChatTone.cool();
    }

    /** Window size and the place of the profile picture in the header, where a chat's scene opens. */
    private static void measure(View decor) {
        windowWidth = decor.getWidth();
        windowHeight = decor.getHeight();
        density = decor.getResources().getDisplayMetrics().density;
        WindowInsets insets = decor.getRootWindowInsets();
        int top = insets == null ? 0 : insets.getInsets(WindowInsets.Type.statusBars()).top;
        eyeX = AVATAR_CENTER_X_DP * density;
        eyeY = top + AVATAR_CENTER_Y_DP * density;
        ChatMotion.window(windowWidth, windowHeight);
    }

    // region Glass above the scene

    /** Draws the scene as the rim of a pane at atX, atY of the window sees it. */
    static void bend(Canvas canvas, android.graphics.Path shape, android.graphics.RectF box, ScenePainter.Pane pane,
                     float atX, float atY) {
        if (!Boolean.TRUE.equals(enabled) || !chatIsOpen() || currentShader.get() == null || iris <= 0f) return;
        if (!chatPainter.holds(chatScene, avatarShader)) return;
        long now = SystemClock.uptimeMillis();
        if (now != rimStamp) {
            rimStamp = now;
            describeChat();
            chatPainter.scene(chatScene, chatLook, windowWidth, windowHeight, density, ChatMotion.CHAT, eyeX, eyeY, iris);
        }
        chatPainter.bend(canvas, shape, box, pane, atX, atY);
    }

    static boolean onScreen(float y, float height) {
        return y < windowHeight && y + height > 0;
    }

    /** 0 at the lower edge of the window, 1 at the upper one. */
    static float rise(float y) {
        return windowHeight <= 0 ? Optics.MIDDLE : Math.max(0f, Math.min(1f, 1f - y / windowHeight));
    }

    /** Beeper's root view gets a touch. Only its place is used, and only for the picture behind. */
    static void touch(MotionEvent event) {
        if (chatIsOpen()) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) ChatMotion.touch(event.getRawX(), event.getRawY());
            return;
        }
        boolean asleep = SystemClock.uptimeMillis() > awakeUntil - REST_MS;
        awakeUntil = SystemClock.uptimeMillis() + AWAKE_MS;
        if (asleep) redrawBackground();
    }

    // endregion

    static void invalidateInbox() {
        BackdropDrawable current = drawable.get();
        Activity owner = current == null ? Host.resumedActivity() : current.activity.get();
        if (owner != null && !owner.isDestroyed()) owner.getWindow().getDecorView().postInvalidateOnAnimation();
    }

    static void redrawBackground() {
        BackdropDrawable current = drawable.get();
        if (current != null) {
            current.invalidateSelf();
        }
    }

    /** Whether a chat is open or its backdrop is still fading out. */
    static boolean showsChat() {
        return chatIsOpen() || fade > 0f;
    }

    static boolean inConversation() {
        return nativeChat || showsChat();
    }

    private static boolean chatIsOpen() {
        return SystemClock.uptimeMillis() - lastContentDrawMs < CHAT_CLOSED_AFTER_MS;
    }

    /** Moves the fade toward 1 while a chat with a ready scene is open, toward 0 otherwise. */
    private static void stepFade() {
        long now = SystemClock.uptimeMillis();
        long passed = Math.min(64L, now - lastFadeStepMs);
        lastFadeStepMs = now;
        boolean open = chatIsOpen();
        float target = open && (avatarShader != null || !ScenePainter.needsPicture(chatScene)) ? 1f : 0f;
        if (open) closingFrom = 0f;
        else if (closingFrom == 0f) closingFrom = fade;
        if (!Landscape.motion(true)) {
            fade = iris = target;
            return;
        }
        fade = target > fade ? Math.min(target, fade + passed / OPEN_MS) : Math.max(target, fade - passed / CLOSE_MS);
        // The scene opens from the profile picture. On the way back the open part fades as a whole.
        if (open) iris = fade * fade * (3f - 2f * fade);
    }

    /** Installs the window background on an activity of the app. Called when one comes to the front. */
    static void attach(Activity activity) {
        // The aurora alone also needs the window background; isEnabled() runs first for its setup.
        if (activity instanceof PatchSettingsActivity) return;
        InboxFlow.attach(activity.getWindow().getDecorView());
        if (!isEnabled() && !glassBars) {
            return;
        }
        BackdropDrawable current = drawable.get();
        if (current != null && current.getCallback() == null) drawable.clear();
        ensureDrawable(activity).invalidateSelf();
    }

    private static BackdropDrawable ensureDrawable(Activity activity) {
        BackdropDrawable current = drawable.get();
        if (current == null || current.activity.get() != activity) {
            current = new BackdropDrawable(activity);
            activity.getWindow().setBackgroundDrawable(current);
            drawable = new WeakReference<>(current);
        }
        return current;
    }

    // region Avatar capture

    private static void capture(RuntimeShader shader) {
        Activity activity = Host.resumedActivity();
        if (activity == null || currentShader.get() != shader || !chatIsOpen()) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null || decor.getWidth() == 0) {
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        int centerX = Math.round(AVATAR_CENTER_X_DP * density);
        int centerY = insets.getInsets(WindowInsets.Type.statusBars()).top + Math.round(AVATAR_CENTER_Y_DP * density);
        int half = Math.round(AVATAR_SAMPLE_HALF_DP * density);
        Rect area = new Rect(centerX - half, centerY - half, centerX + half, centerY + half);

        Bitmap sample = Bitmap.createBitmap(SAMPLE_SIZE_PX, SAMPLE_SIZE_PX, Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(activity.getWindow(), area, sample, result -> {
                if (result == PixelCopy.SUCCESS && currentShader.get() == shader && isBrightEnough(sample)) {
                    ChatTone.read(sample);
                    if (!ScenePainter.needsPicture(chatScene)) return;
                    Bitmap sharp = sample.copy(Bitmap.Config.ARGB_8888, false);
                    if (!fromFile) {
                        Blur.sample(sample, chatLook.blur);
                        show(sample);
                    }
                    Context context = activity.getApplicationContext();
                    WORKER.execute(() -> loadFromFile(context, shader, sharp));
                }
            }, MAIN);
        } catch (IllegalArgumentException e) {
            // The window has no surface right now. A later attempt may succeed.
        }
    }

    private static void show(Bitmap picture) {
        avatar = picture;
        avatarShader = ScenePainter.pictureShader(picture);
        chatPainter.picture(avatarShader, picture.getWidth());
    }

    /**
     * Background thread: replaces the small screen sample by the avatar's own file, blurred as
     * much as the blur option says. With no blur the picture is shown as it is.
     */
    private static void loadFromFile(Context context, RuntimeShader shader, Bitmap sample) {
        try {
            File file = LIBRARY.find(context, sample);
            if (file == null) {
                return;
            }
            // More blur needs fewer pixels: the picture is shrunk first, then blurred a little.
            Bitmap decoded = AvatarLibrary.decode(file, Blur.side(chatLook.blur));
            if (decoded == null) {
                return;
            }
            Bitmap picture = Blur.soften(decoded, chatLook.blur);
            MAIN.post(() -> {
                if (currentShader.get() == shader) {
                    fromFile = true;
                    show(picture);
                }
            });
        } catch (RuntimeException | OutOfMemoryError e) {
            Log.w("SchweizerlePatches", "Avatar file not usable", e);
        }
    }

    /** An empty header is as dark as the bar. Such a sample is not an avatar. */
    private static boolean isBrightEnough(Bitmap sample) {
        int[] pixels = Blur.pixels(sample);
        float[] hsv = new float[3];
        float brightest = 0f;
        for (int pixel : pixels) {
            Color.colorToHSV(pixel, hsv);
            brightest = Math.max(brightest, hsv[2]);
        }
        return brightest >= MIN_BRIGHTNESS;
    }

    // endregion

    /** Window background: the base color of the app, and over it the same picture as the chat. */
    private static final class BackdropDrawable extends Drawable {

        final WeakReference<Activity> activity;
        private final InboxHeader header = new InboxHeader();
        private long revealStart;
        private final float light, reach;
        private final InboxFinish decor = new InboxFinish();
        private final InboxFinish.Look look = new InboxFinish.Look();

        private void drawHeader(Canvas c, Rect bounds) {
            Activity owner = activity.get();
            if (owner == null || !glassBars) return;
            float dp = owner.getResources().getDisplayMetrics().density;
            WindowInsets insets = owner.getWindow().getDecorView().getRootWindowInsets();
            int top = insets == null ? Math.round(24*dp) : insets.getInsets(WindowInsets.Type.statusBars()).top;
            long now = SystemClock.uptimeMillis();
            if (revealStart == 0) {
                revealStart = now;
                Log.i("SchweizerlePatches", "Glass pass header " + Surfaces.barStyle());
            }
            float progress = Surfaces.BARS_FADE.equals(Surfaces.barStyle()) && Landscape.motion(true)
                    ? Math.min(1f,(now-revealStart)/780f) : 1f;
            header.draw(c, bounds.width(), top, dp, SchemeColors.baseColor(), SchemeColors.primaryColor(),
                    Surfaces.barStyle(), progress, InboxFlow.left, InboxFlow.right, light, reach);
            look.base = SchemeColors.baseColor();
            look.accent = SchemeColors.primaryColor();
            look.split = top/dp + InboxFinish.TOOLBAR;
            look.ground = bounds.height()/dp - InboxFinish.DOCK;
            if (decor.drawKept(c, look, bounds.width(), bounds.height(), dp)) invalidateSelf();
            if (progress < 1f) invalidateSelf();
        }

        BackdropDrawable(Activity activity) {
            this.activity = new WeakReference<>(activity);
            SharedPreferences prefs = PatchSettings.preferences(activity);
            light = prefs.getFloat(PatchSettings.KEY_HEADER_LIGHT,PatchSettings.DEFAULT_LIGHT);
            reach = prefs.getFloat(PatchSettings.KEY_HEADER_REACH,PatchSettings.DEFAULT_REACH);
            boolean link = prefs.getBoolean(PatchSettings.KEY_LINK_FINISH,true);
            look.redraw = () -> MAIN.post(AvatarBackdrop::redrawBackground);
            look.list = prefs.getString(PatchSettings.KEY_INBOX_FINISH, InboxFinish.NONE);
            look.listDetail = prefs.getFloat(PatchSettings.KEY_INBOX_DETAIL, PatchSettings.DEFAULT_DETAIL);
            look.header = link ? look.list : prefs.getString(PatchSettings.KEY_HEADER_FINISH, InboxFinish.NONE);
            look.headerDetail = link ? look.listDetail
                    : prefs.getFloat(PatchSettings.KEY_HEADER_DETAIL, PatchSettings.DEFAULT_DETAIL);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawColor(SchemeColors.baseColor());

            if (!chatIsOpen()) {
                // Pre-draw saw the previous fade. Schedule one more pass at zero so
                // returning to a stationary inbox restores the header and particles.
                boolean closing = fade > 0;
                stepFade();
                if (closing && fade == 0) invalidateSelf();
            }
            Rect bounds = getBounds();
            if (chatIsOpen()) revealStart = 0;
            if (fade <= 0f) {
                if (chatIsOpen() || nativeChat) return;
                if (glassBars && !ScenePainter.NONE.equals(listScene) && drawInbox(canvas, bounds)) invalidateSelf();
                if (InboxFlow.mounted()) drawHeader(canvas, bounds);
                return;
            }
            describeChat();
            chatPainter.draw(canvas, chatScene, chatLook, bounds.width(), bounds.height(), density,
                    ChatMotion.CHAT, eyeX, eyeY, iris);
            if (!chatIsOpen()) {
                invalidateSelf();
            }
        }

        /** Returns whether the scene is still drifting. */
        private boolean drawInbox(Canvas canvas, Rect bounds) {
            long now = SystemClock.uptimeMillis();
            float speed = Landscape.motion(InboxFlow.mounted())
                    ? Math.max(0f, Math.min(1f, (awakeUntil - now) / (float) REST_MS)) : 0f;
            listClock += Math.min(64L, now - listStamp) * speed;
            listStamp = now;
            listLook.base = SchemeColors.baseColor();
            listLook.warm = ChatTone.accent();
            listLook.cool = ChatTone.counter(listLook.warm);
            listLook.clock = (long) listClock;
            listPainter.draw(canvas, listScene, listLook, bounds.width(), bounds.height(), 1f, STILL, 0, 0, 1f);
            return speed > 0f;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
