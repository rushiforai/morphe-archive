package io.github.sabopura.violatv.appearance;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.layout.Amoled;
import io.github.sabopura.violatv.layout.ScreenWatch;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Feature interface.stream_tint: while a stream fills the stream screen, the screen around it takes on a faint tint
 * of the stream's own colour. Once every 5 seconds (each second until a first colour is known), and only while the
 * screen has the window's focus, the last frame of the stream's video is copied into a 24 by 14 bitmap on a thread of
 * its own (PixelCopy of the TextureView's surface) and its main colour read (TintColor). The backgrounds whose colour is
 * one of the screen's own named colours (its screen, surfaces, lines and accent fills, as the screen's theme gives
 * them: Nocturne's or Twitch's, by night or by day) then move to that colour's hue at their own lightness, over 1.2
 * seconds; at night a glow of it lies under the video. Text keeps its contrast (TintColor.safe), and chatters' names
 * made readable are made so on the lightest the tint can show (under). Each background changed is remembered with
 * what it was: when the stream screen goes, the switch goes off or the strength is 0, the colours move back and every
 * background is given back as it was, and nothing of the screen is held. A grey stream tints nothing; a protected
 * (secure SurfaceView) or black frame keeps the colour there is. Parts drawn by Compose or React Native are left as
 * they are.
 */
public final class StreamTint {
    private static final int FEATURE = Features.INTERFACE_STREAM_TINT;
    static final String VIDEO = "video_presenter_container";
    static final long SAMPLE_MILLIS = 5_000;
    static final long FIRST_MILLIS = 1_000;
    /** A video unreadable this many times in a row is read every 5 seconds, not each second. */
    static final int MISSES = 10;
    static final long MOVE_MILLIS = 1_200;
    static final int SAMPLE_WIDTH = 24;
    static final int SAMPLE_HEIGHT = 14;
    /** The glow fades out this far under the video. */
    static final int GLOW_DP = 360;
    /** A video narrower than this share of the screen is the mini player, over another screen. */
    static final float FULL = 0.6f;
    /** ViolaTV's own views (a second stream's, say) are never the stream's video. */
    static final String OWN = "io.github.sabopura.violatv.";
    /** The screen's named colours each role takes. */
    static final String[] SCREENS = {"background_body", "background_base", "transparent_background"};
    static final String[] SURFACES = {"background_alt", "background_alt2", "background_float", "message_input_view_bg_color"};
    static final String[] LINES = {"border_base", "elevation_divider", "list_divider_color"};
    /** The texts that lie on the screen and its surfaces. */
    static final String[] TEXTS = {"text_base", "text_alt", "text_alt_2", "text_link"};
    /** The brand button's fills, which carry its own text colour. */
    static final String[] BRAND = {"background_button_brand", "fill_brand"};
    static final String[] BRAND_TEXTS = {"text_button_brand"};
    /** The deeper accent Twitch puts white on (the callout above the chat). */
    static final String[] CALLOUT = {"background_accent", "twitch_purple"};
    /** Modal sheets inside the stream container (player options, chat sheets) that keep their own colours (QA 1.1.0, Q19-2). */
    static final String[] OVERLAYS = {"bottom_sheet_behavior_coordinator_layout", "bottom_sheet", "stream_settings_container"};
    static final int WHITE = 0xFFFFFFFF;

    /** The stream screen being tinted, or null. Only the main thread reads or changes it. */
    static Session session;
    /** The stream's colour of a screen made anew for a turn of the phone, for the new one to start in; or null. */
    static double[] carried;
    /** The thread frames are read on, made at the first read. */
    static Handler reader;
    /** Backgrounds of chatters' names, as the tint can show them at its weakest for a name (see under). */
    static final Map<Integer, Integer> UNDER = new ConcurrentHashMap<>();

    private StreamTint() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts and when it comes back. */
    public static void start(Application app) {
        ScreenWatch.add(app, new Watch());
    }

    /** The screens' watch: a look after each layout, and the end of a screen. */
    static final class Watch implements ScreenWatch.Look {
        @Override
        public void look(Activity activity, View decor) {
            StreamTint.look(activity, decor);
        }

        @Override
        public void gone(Activity activity) {
            StreamTint.gone(activity);
        }
    }

    /** A look at [activity]'s screen ([decor]): starts, follows or ends the tint of its stream. */
    static void look(Activity activity, View decor) {
        try {
            Session now = session;
            if (now != null && now.decor() != decor) {
                // Another screen: the tinted one stays tinted until it comes back, unless it has gone.
                if (now.decor() != null && now.decor().isAttachedToWindow()) return;
                now.end();
                now = null;
            }
            View stage = on() ? stage(decor) : null;
            if (now != null && now.black != (now.night && amoled())) {
                // Let AMOLED see the original drawables even before the first video frame.
                carried = stage == null ? null : now.stream;
                now.end();
                now = null;
                Amoled.paint(activity, decor);
            }
            if (stage == null) {
                if (now != null) now.leave();
                return;
            }
            if (now == null) {
                now = new Session(activity, decor);
                session = now;
                // Keep the stream's colour across rotation and changes to the black background.
                double[] carry = carried;
                carried = null;
                if (carry != null) now.retarget(carry, strength(), SystemClock.uptimeMillis(), true);
            }
            now.follow(stage, strength());
        } catch (Throwable error) {
            fail(error);
        }
    }

    /** [activity] is destroyed: its tint goes with it, its colour kept for a screen made anew for a turn of the phone. */
    static void gone(Activity activity) {
        try {
            Session now = session;
            if (now == null || now.decor() != activity.getWindow().getDecorView()) return;
            carried = activity.isChangingConfigurations() ? now.stream : null;
            now.end();
        } catch (Throwable error) {
            fail(error);
        }
    }

    /** The colour Clear Stage's buttons draw a face of [base] in: tinted as the backgrounds are now. */
    static int face(int base) {
        try {
            Session now = session;
            return now == null ? base : now.shown(base);
        } catch (Throwable error) {
            fail(error);
            return base;
        }
    }

    /**
     * For Readable names: the background a chatter's name on [background] must read on while the tint is on (the one
     * of the colours the tint and its glow can show there, at any strength and in any hue, it stands out from least),
     * so a name made before the stream's colour or the slider changed still reads. [background] while it is off.
     */
    public static int under(int background) {
        try {
            if (!on()) return background;
            Integer known = UNDER.get(background);
            if (known != null) return known;
            int weakest = TintColor.weakest(background, 1);
            // A chat has a background or two: a few are kept.
            if (UNDER.size() >= 16) UNDER.clear();
            UNDER.put(background, weakest);
            return weakest;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return background;
        }
    }

    /** The stream of the settings' preview: the warm end of its dusk. */
    static final int PREVIEW = 0xFFC46A5A;

    /**
     * For the settings' preview: [color], playing [role] (TintColor's screen 0, surface 1 or accent 2) under [texts], as the
     * tint at the slider's strength shows it on the preview's stream, by [night] or by day.
     */
    public static int preview(int color, int role, boolean night, int... texts) {
        double[] stream = stream(PREVIEW);
        return TintColor.tint(color, role, stream, TintColor.safe(color, role, stream, strength(), night, texts, color), night);
    }

    /** For the settings' preview: its glow at its brightest over [surface] under [texts] (its alpha the opacity), or 0. */
    public static int previewGlow(int surface, boolean night, int... texts) {
        double[] stream = stream(PREVIEW);
        int glow = TintColor.glow(stream);
        double opacity = TintColor.safeGlow(glow, TintColor.glowOpacity(stream, strength(), night), new int[] {surface}, new int[] {surface}, texts);
        return (int) Math.round(opacity * 255) << 24 | glow & 0xFFFFFF;
    }

    /** OKLab's a and b of [color]: its colour as a stream's. */
    static double[] stream(int color) {
        double[] lab = ReadableNames.oklab(color);
        return new double[] {lab[1], lab[2]};
    }

    /** Stops the feature after [error] and gives every background back at once. */
    static void fail(Throwable error) {
        Guard.failed(FEATURE, error);
        Session now = session;
        if (now != null) now.end();
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && strength() > 0;
    }

    /** Whether AMOLED black background is active, so screen bases and under-video glow stay black (QA 1.1.0, Q20-2). */
    static boolean amoled() {
        return Settings.working(Features.INTERFACE_AMOLED) && !Guard.failed(Features.INTERFACE_AMOLED);
    }

    /** The strength the slider is set to, 0 to 1. */
    static double strength() {
        // The choice holds one of its offered values, whole numbers (the registry checks a slider's).
        return Integer.parseInt(Settings.choice(Features.CHOICE_INTERFACE_STREAM_TINT_STRENGTH)) / 100.0;
    }

    /**
     * The stream screen in [decor] (Twitch's video container, which holds the player, the channel's row and the chat)
     * while it is on screen and its video fills the screen's width (not the mini player over another screen), or null.
     */
    static View stage(View decor) {
        int id = StageColors.id(decor.getContext(), "id", VIDEO);
        View stage = id == 0 ? null : decor.findViewById(id);
        if (stage == null || !stage.isShown()) return null;
        View player = player(stage);
        return (player == null ? stage : player).getWidth() < decor.getWidth() * FULL ? null : stage;
    }

    /**
     * The view the stream's video plays in on [stage]: a TextureView, or a SurfaceView for a protected video; null for
     * none yet. It is looked for first in the player the player hooks saw take the stream screen, then in [stage]
     * (without them), never in ViolaTV's own views: a second stream's video is not the stream's.
     */
    static View player(View stage) {
        View main = Tools.player();
        if (main != null && within(main, stage)) {
            View found = video(main);
            if (found != null) return found;
        }
        return video(stage);
    }

    /** Whether [view] lies in [stage] (or is it). */
    static boolean within(View view, View stage) {
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
            if (at == stage) return true;
        }
        return false;
    }

    /** The first TextureView or SurfaceView under [view], ViolaTV's own views left out, or null. */
    static View video(View view) {
        if (view.getClass().getName().startsWith(OWN)) return null;
        if (view instanceof TextureView || view instanceof SurfaceView) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = video(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /** The TextureView the video plays in on [stage], or null (a protected video's SurfaceView cannot be read). */
    static TextureView playback(View stage) {
        View player = player(stage);
        return player instanceof TextureView ? (TextureView) player : null;
    }

    /** Whether the phone lets things move: with animations off, colours change at once. */
    static boolean animate() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    /** The thread frames are read on, made the first time. */
    static synchronized Handler reader() {
        if (reader == null) {
            HandlerThread thread = new HandlerThread("ViolaTV Stream Tint");
            thread.start();
            reader = new Handler(thread.getLooper());
        }
        return reader;
    }

    /** One named colour of the screen: what it is, the role it plays, the texts on it, where it moves from and to, and what shows now. */
    static final class Entry {
        final int base;
        final int role;
        int[] reading;
        int from;
        int to;
        int shown;

        Entry(int base, int role, int[] reading) {
            this.base = base;
            this.role = role;
            this.reading = reading;
            from = to = shown = base;
        }
    }

    /** The tint of one stream screen. */
    static final class Session {
        private final WeakReference<View> decor;
        final boolean night;
        final boolean black;
        final float density;
        final Map<Integer, Entry> entries = new HashMap<>();
        /** The screen's own colour, which the surfaces that are not opaque show over. */
        final int screen;
        final int[] texts;
        /** View ids of modal sheets inside the stream container that must not take the stream's tint or glow. */
        final int[] overlays;
        /** Backgrounds replaced by a tinted one, the gradients recoloured (with the colour they had), Clear Stage's buttons. */
        final Map<View, Tinted> surfaces = new WeakHashMap<>();
        final Map<Drawable, Integer> painted = new WeakHashMap<>();
        final Map<View, Boolean> faces = new WeakHashMap<>();
        Handler main = new Handler(Looper.getMainLooper());
        private final Runnable tick = this::tick;
        private final Runnable frame = () -> frame(SystemClock.uptimeMillis());
        /** The window's focus coming back (a sheet or the notifications closed) starts the reading again. */
        final ViewTreeObserver.OnWindowFocusChangeListener focus = this::focused;
        private WeakReference<View> stage = new WeakReference<>(null);
        private WeakReference<TextureView> playing = new WeakReference<>(null);
        /** Whether the video playing now has shown a colour yet, and how many reads of it in a row showed none. */
        boolean settled;
        int misses;
        /** How many backgrounds were tinted when the log last said, and the longest read so far (ms). */
        private int noted;
        long slowest;
        /** The stream's colour as last read (null until one is), and the strength the colours were worked out for. */
        double[] stream;
        double strength;
        /** The glow's colour (its alpha the opacity at its brightest) as it moves, and the video's bottom in the window. */
        int glowFrom;
        int glowTo;
        int glowShown;
        float videoBottom;
        long moveStart;
        boolean moving;
        boolean leaving;
        boolean ticking;
        boolean reading;
        /** Ended: every background given back, and what still draws for it draws what it stands in for. */
        boolean ended;

        Session(Context context, View decor) {
            this.decor = new WeakReference<>(decor);
            Resources resources = context.getResources();
            night = (resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            black = night && amoled();
            density = resources.getDisplayMetrics().density;
            texts = colors(context, TEXTS);
            overlays = ids(context, OVERLAYS);
            name(context, SCREENS, TintColor.SCREEN, texts);
            name(context, SURFACES, TintColor.SURFACE, texts);
            name(context, LINES, TintColor.LINE, new int[0]);
            name(context, BRAND, TintColor.ACCENT, colors(context, BRAND_TEXTS));
            name(context, CALLOUT, TintColor.ACCENT, new int[] {WHITE});
            Integer body = color(context, SCREENS[0]);
            screen = body == null ? (night ? 0xFF000000 : WHITE) : body | 0xFF000000;
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) observer.addOnWindowFocusChangeListener(focus);
        }

        /**
         * Notes the colours [names] have on this screen as playing [role] under [reading]. A colour two names share
         * keeps its first role, and the texts of both where both are fills; a clear colour is no background.
         */
        private void name(Context context, String[] names, int role, int[] reading) {
            for (String name : names) {
                Integer color = color(context, name);
                if (color == null || color >>> 24 == 0) continue;
                Entry known = entries.get(color);
                if (known == null) {
                    entries.put(color, new Entry(color, role, reading));
                } else if (known.role == role && known.reading != reading) {
                    int[] both = new int[known.reading.length + reading.length];
                    System.arraycopy(known.reading, 0, both, 0, known.reading.length);
                    System.arraycopy(reading, 0, both, known.reading.length, reading.length);
                    known.reading = both;
                }
            }
        }

        private static int[] ids(Context context, String[] names) {
            List<Integer> found = new ArrayList<>();
            for (String name : names) {
                int id = StageColors.id(context, "id", name);
                if (id != 0) found.add(id);
            }
            return ints(found);
        }

        private boolean overlay(View view) {
            int id = view.getId();
            if (id == View.NO_ID) return false;
            for (int each : overlays) {
                if (each == id) return true;
            }
            return false;
        }

        private static int[] colors(Context context, String[] names) {
            List<Integer> found = new ArrayList<>();
            for (String name : names) {
                Integer color = color(context, name);
                if (color != null) found.add(color);
            }
            return ints(found);
        }

        private static Integer color(Context context, String name) {
            int id = StageColors.id(context, "color", name);
            if (id == 0) return null;
            try {
                return context.getColor(id);
            } catch (Resources.NotFoundException none) {
                return null;
            }
        }

        View decor() {
            return decor.get();
        }

        /** What a background of [base] shows now. */
        int shown(int base) {
            Entry entry = entries.get(base);
            return entry == null ? base : entry.shown;
        }

        /** A look while the stream is on screen ([stage]): its backgrounds laid out since take the tint, and the colour is read. */
        void follow(View stage, double strength) {
            boolean back = leaving;
            leaving = false;
            this.stage = new WeakReference<>(stage);
            View player = player(stage);
            if (player != null) {
                int[] at = new int[2];
                player.getLocationInWindow(at);
                videoBottom = at[1] + player.getHeight();
            }
            paint(stage, player);
            int tinted = surfaces.size() + painted.size();
            if (tinted != noted) {
                noted = tinted;
                Trace.note(FEATURE, surfaces.size() + " backgrounds and " + painted.size() + " shapes of " + entries.size() + " named colours");
            }
            if (stream != null && (back || strength != this.strength)) retarget(stream, strength, SystemClock.uptimeMillis(), false);
            resume();
        }

        /** Starts reading the stream's colour, unless it is being read. */
        private void resume() {
            if (ticking) return;
            ticking = true;
            main.post(tick);
        }

        /** The window gained or lost the focus: gained, the reading starts again (it stopped without it). */
        void focused(boolean has) {
            try {
                if (has && session == this && !leaving) resume();
            } catch (Throwable error) {
                fail(error);
            }
        }

        /**
         * Asks for the stream's colour when the screen has the focus (the answer looks again in a while); stops when it
         * hasn't, and ends when the screen has gone.
         */
        void tick() {
            try {
                View top = decor();
                if (session != this || top == null || !top.isAttachedToWindow()) {
                    ticking = false;
                    if (session == this) end();
                    return;
                }
                View shown = stage.get();
                if (shown == null || !shown.isAttachedToWindow() || !top.hasWindowFocus()) {
                    // Behind a sheet, another window or app: nothing is read until the focus or a look starts it again.
                    ticking = false;
                    return;
                }
                if (reading) return;
                TextureView texture = playback(shown);
                // A new video (another stream) is read each second until it shows a colour, then every 5 seconds.
                if (texture != playing.get()) {
                    playing = new WeakReference<>(texture);
                    settled = false;
                    misses = 0;
                    Trace.note(FEATURE, texture == null ? "the video plays in no TextureView (a protected video, or none yet)" : "reading a new video");
                }
                if (!ask(texture)) took(texture, null, 0, null);
            } catch (Throwable error) {
                fail(error);
            }
        }

        /**
         * Asks the reading thread for the last frame [texture] shows, its answer coming to [took] on this thread;
         * false when there is nothing to read (no video, not shown yet).
         */
        boolean ask(TextureView texture) {
            SurfaceTexture frames = texture == null || !texture.isAvailable() ? null : texture.getSurfaceTexture();
            if (frames == null) return false;
            Surface surface;
            try {
                surface = new Surface(frames);
            } catch (RuntimeException released) {
                // The video let its frames go a moment ago: nothing to read this time.
                return false;
            }
            Bitmap bitmap = Bitmap.createBitmap(SAMPLE_WIDTH, SAMPLE_HEIGHT, Bitmap.Config.ARGB_8888);
            reading = true;
            Handler thread = reader();
            thread.post(() -> copy(texture, surface, bitmap, thread));
            return true;
        }

        /** On the reading thread: copies the frame [surface] shows last into [bitmap], and reads its colour. */
        void copy(TextureView texture, Surface surface, Bitmap bitmap, Handler thread) {
            long asked = SystemClock.uptimeMillis();
            try {
                PixelCopy.request(surface, bitmap, result -> copied(texture, surface, bitmap, result, asked), thread);
            } catch (Throwable error) {
                // A surface that went the moment it was asked of is refused (Android checks it is valid): nothing read
                // this time. Anything else is the feature's own failure, told to the main thread.
                try {
                    surface.release();
                } finally {
                    answer(texture, null, 0, error instanceof IllegalArgumentException ? null : error);
                }
            }
        }

        /** On the reading thread: the copy is done with [result]; its colour (null for none) goes to the main thread. */
        void copied(TextureView texture, Surface surface, Bitmap bitmap, int result, long asked) {
            long took = SystemClock.uptimeMillis() - asked;
            try {
                surface.release();
                double[] read = null;
                if (result == PixelCopy.SUCCESS) {
                    int[] pixels = new int[SAMPLE_WIDTH * SAMPLE_HEIGHT];
                    bitmap.getPixels(pixels, 0, SAMPLE_WIDTH, 0, 0, SAMPLE_WIDTH, SAMPLE_HEIGHT);
                    read = TintColor.dominant(pixels);
                }
                bitmap.recycle();
                answer(texture, read, took, null);
            } catch (Throwable error) {
                answer(texture, null, took, error);
            }
        }

        private void answer(TextureView texture, double[] read, long took, Throwable error) {
            main.post(() -> took(texture, read, took, error));
        }

        /**
         * On the main thread: [texture]'s frame read as [read] (null when nothing could be) in [took] ms, or the read
         * failed with [error]. A new colour moves in; the next read is asked for.
         */
        void took(TextureView texture, double[] read, long took, Throwable error) {
            try {
                reading = false;
                if (error != null) throw error;
                if (session != this || leaving || !ticking) return;
                if (took > slowest) {
                    slowest = took;
                    Trace.note(FEATURE, "a frame read in " + took + " ms, off the main thread");
                }
                if (texture == playing.get()) {
                    if (read == null) {
                        misses++;
                    } else {
                        settled = true;
                        misses = 0;
                        if (TintColor.differs(stream, read)) {
                            Trace.note(FEATURE, TintColor.grey(read) ? "the stream is grey" : String.format(Locale.ROOT,
                                "the stream's colour: hue %.0f, chroma %.3f", Math.toDegrees(Math.atan2(read[1], read[0])), Math.hypot(read[0], read[1])));
                            retarget(read, strength(), SystemClock.uptimeMillis(), false);
                        }
                    }
                }
                main.postDelayed(tick, settled || misses >= MISSES ? SAMPLE_MILLIS : FIRST_MILLIS);
            } catch (Throwable failure) {
                fail(failure);
            }
        }

        /**
         * Starts moving every colour to [next] at [strength] (a grey stream: back to the screen's own) at [now], or puts
         * them there [atOnce].
         */
        void retarget(double[] next, double strength, long now, boolean atOnce) {
            stream = next;
            this.strength = strength;
            List<Integer> bases = new ArrayList<>();
            List<Integer> tinted = new ArrayList<>();
            int tintedScreen = screen;
            for (Entry entry : entries.values()) {
                entry.from = entry.shown;
                if (black && entry.role == TintColor.SCREEN) {
                    entry.to = entry.base & 0xFF000000;
                } else {
                    double safe = TintColor.safe(entry.base, entry.role, next, strength, night, entry.reading, screen);
                    entry.to = TintColor.tint(entry.base, entry.role, next, safe, night);
                }
                if (entry.base == screen) tintedScreen = entry.to;
            }
            // The glow lies on the screen and the surfaces under their texts (as they show over the screen).
            for (Entry entry : entries.values()) {
                if (entry.role == TintColor.SCREEN || entry.role == TintColor.SURFACE) {
                    bases.add(TintColor.seen(entry.base, screen));
                    tinted.add(TintColor.seen(entry.to, tintedScreen));
                }
            }
            int glow = TintColor.glow(next);
            double opacity = black ? 0 : TintColor.safeGlow(glow, TintColor.glowOpacity(next, strength, night), ints(bases), ints(tinted), texts);
            glowFrom = glowShown;
            glowTo = (int) Math.round(opacity * 255) << 24 | glow & 0xFFFFFF;
            moveStart = atOnce ? now - MOVE_MILLIS : now;
            move(now);
        }

        private static int[] ints(List<Integer> list) {
            int[] out = new int[list.size()];
            for (int i = 0; i < out.length; i++) out[i] = list.get(i);
            return out;
        }

        /** Takes the colours back to the screen's own, then gives every background back and lets the screen go. */
        void leave() {
            if (leaving) return;
            leaving = true;
            main.removeCallbacks(tick);
            ticking = false;
            for (Entry entry : entries.values()) {
                entry.from = entry.shown;
                entry.to = entry.base;
            }
            glowFrom = glowShown;
            glowTo = glowShown & 0xFFFFFF;
            long now = SystemClock.uptimeMillis();
            moveStart = now;
            move(now);
        }

        /** The first frame of a move now, and the next ones on the screen's frames (one move at a time). */
        private void move(long now) {
            View top = decor();
            if (top != null) top.removeCallbacks(frame);
            moving = true;
            frame(now);
        }

        /** One frame of a move at [now]: each colour so far along it, and the backgrounds drawn again. */
        void frame(long now) {
            try {
                if (!moving) return;
                View top = decor();
                boolean shown = top != null && top.isAttachedToWindow();
                // Without a screen to draw on, the move is over.
                double t = shown && animate() ? (now - moveStart) / (double) MOVE_MILLIS : 1;
                double eased = TintColor.ease(t);
                for (Entry entry : entries.values()) entry.shown = TintColor.mix(entry.from, entry.to, eased);
                glowShown = glowFrom >>> 24 == 0 ? glowTo & 0xFFFFFF | mixAlpha(0, glowTo >>> 24, eased) << 24
                    : TintColor.mix(glowFrom, glowTo, eased);
                apply();
                if (t < 1) {
                    top.postOnAnimation(frame);
                    return;
                }
                moving = false;
                if (leaving || !shown) end();
            } catch (Throwable error) {
                fail(error);
            }
        }

        private static int mixAlpha(int from, int to, double amount) {
            return (int) Math.round(from + (to - from) * amount);
        }

        /** Shows the colours as they are now: the gradients take theirs, the rest draws again. */
        private void apply() {
            for (Map.Entry<Drawable, Integer> each : painted.entrySet()) {
                ((GradientDrawable) each.getKey()).setColor(shown(each.getValue()));
            }
            for (Tinted surface : surfaces.values()) surface.invalidateSelf();
            for (View face : faces.keySet()) face.invalidate();
        }

        /** Tints the backgrounds under [view] that show one of the screen's named colours, leaving modal sheets alone. */
        void paint(View view, View player) {
            if (view.getVisibility() != View.VISIBLE || overlay(view)) return;
            boolean behind = player != null && within(player, view);
            Drawable background = view.getBackground();
            Tinted mine = surfaces.get(view);
            if (mine != null && background != mine) {
                // Twitch set a background of its own: it is Twitch's.
                surfaces.remove(view);
                mine = null;
            }
            if (background instanceof Tinted && (mine == null || mine.stale())) {
                // One not this view's now (an earlier screen's, or one whose colour Twitch changed under it): what it
                // stands in for goes back, and is looked at again.
                surfaces.remove(view);
                background = ((Tinted) background).original;
                view.setBackground(background);
            }
            if (background instanceof Tinted) {
                ((Tinted) background).place(view, behind);
            } else if (background instanceof ColorDrawable) {
                Entry entry = entries.get(((ColorDrawable) background).getColor());
                if (entry != null) {
                    Tinted surface = new Tinted((ColorDrawable) background, entry, this);
                    surface.place(view, behind);
                    view.setBackground(surface);
                    surfaces.put(view, surface);
                }
            } else if (background instanceof GradientDrawable) {
                paintShape((GradientDrawable) background);
            }
            if (view instanceof StageButton) faces.put(view, Boolean.TRUE);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) paint(group.getChildAt(i), player);
            }
        }

        /** A shape (the message box, a button) of a named colour takes the tint as its own colour. */
        private void paintShape(GradientDrawable shape) {
            Integer base = painted.get(shape);
            if (base == null) {
                ColorStateList colors = shape.getColor();
                if (colors == null || colors.isStateful() || !entries.containsKey(colors.getDefaultColor())) return;
                base = colors.getDefaultColor();
                // Its own copy, so other views drawn from the same resource keep theirs.
                shape.mutate();
                painted.put(shape, base);
            }
            int shown = shown(base);
            ColorStateList now = shape.getColor();
            if (now == null || now.getDefaultColor() != shown) shape.setColor(shown);
        }

        /** Gives every background back as it was and lets the screen go; one that fails to go back keeps none of the tint. */
        void end() {
            ended = true;
            ticking = false;
            moving = false;
            if (session == this) session = null;
            try {
                main.removeCallbacks(tick);
                View top = decor();
                if (top != null) {
                    top.removeCallbacks(frame);
                    ViewTreeObserver observer = top.getViewTreeObserver();
                    if (observer != null && observer.isAlive()) observer.removeOnWindowFocusChangeListener(focus);
                }
                for (Map.Entry<View, Tinted> each : surfaces.entrySet()) {
                    try {
                        if (each.getKey().getBackground() == each.getValue()) each.getKey().setBackground(each.getValue().original);
                    } catch (Throwable error) {
                        Guard.failed(FEATURE, error);
                    }
                }
                for (Map.Entry<Drawable, Integer> each : painted.entrySet()) {
                    try {
                        ((GradientDrawable) each.getKey()).setColor(each.getValue());
                    } catch (Throwable error) {
                        Guard.failed(FEATURE, error);
                    }
                }
                for (View face : faces.keySet()) face.invalidate();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            } finally {
                surfaces.clear();
                painted.clear();
                faces.clear();
                for (Entry entry : entries.values()) entry.from = entry.to = entry.shown = entry.base;
                glowFrom = glowTo = glowShown = 0;
                stage.clear();
                playing.clear();
                decor.clear();
            }
        }
    }

    /**
     * A background of one of the screen's named colours, tinted: its colour as it is now, and at night the glow from the
     * video's bottom fading over 360dp. It keeps the background it stands in for, to give it back; once its screen's
     * tint has ended, or Twitch changed that background's colour, it draws that background as it is.
     */
    static final class Tinted extends Drawable {
        final ColorDrawable original;
        final Entry entry;
        private final Session session;
        private final Paint paint = new Paint();
        private final Paint glow = new Paint();
        /** Where the video's bottom lies in this background (its top is 0). */
        float videoAt;
        /** Whether the under-video glow may draw here: behind the video or at/below its bottom, never over the video. */
        boolean glowAllowed;
        private int shader = 0;
        private float shaderAt = Float.NaN;

        Tinted(ColorDrawable original, Entry entry, Session session) {
            this.original = original;
            this.entry = entry;
            this.session = session;
        }

        /** Whether what it stands in for is no longer its colour: its screen's tint ended, or Twitch changed that colour. */
        boolean stale() {
            return session.ended || original.getColor() != entry.base;
        }

        /** Notes where [view] lies under the video, and whether it sits [behind] the video (an ancestor of the player). */
        void place(View view, boolean behind) {
            int[] at = new int[2];
            view.getLocationInWindow(at);
            videoAt = session.videoBottom - at[1];
            glowAllowed = behind || videoAt <= 1f;
        }

        @Override
        public void draw(Canvas canvas) {
            try {
                Rect box = getBounds();
                if (stale()) {
                    original.setBounds(box);
                    original.draw(canvas);
                    return;
                }
                paint.setColor(entry.shown);
                canvas.drawRect(box, paint);
                int color = session.glowShown;
                if (!glowAllowed || color >>> 24 == 0 || entry.role == TintColor.ACCENT) return;
                float reach = GLOW_DP * session.density;
                float top = box.top + Math.max(0, videoAt);
                float end = box.top + videoAt + reach;
                if (end <= top || top >= box.bottom) return;
                // The glow's share of this background's own opacity (the chat's veil is not quite opaque).
                int alpha = Math.round((color >>> 24) * (entry.shown >>> 24) / 255f);
                int start = alpha << 24 | color & 0xFFFFFF;
                if (start != shader || videoAt != shaderAt) {
                    glow.setShader(new LinearGradient(0, box.top + videoAt, 0, end, start, color & 0xFFFFFF, Shader.TileMode.CLAMP));
                    shader = start;
                    shaderAt = videoAt;
                }
                canvas.drawRect(box.left, top, box.right, Math.min(end, box.bottom), glow);
            } catch (Throwable error) {
                fail(error);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            // The colour carries its own alpha, as the colour it stands in for did.
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            // Twitch sets none on a plain colour background.
        }

        /** Opaque as the colour it stands in for was (the chat's veil is not), so Android draws as much under it as before. */
        @Override
        public int getOpacity() {
            return entry.shown >>> 24 == 0xFF ? PixelFormat.OPAQUE : PixelFormat.TRANSLUCENT;
        }
    }
}
