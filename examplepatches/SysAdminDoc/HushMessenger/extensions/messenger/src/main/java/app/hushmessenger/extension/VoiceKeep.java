package app.hushmessenger.extension;

import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Keeps a voice message playing after you leave its chat or Messenger (#308). Messenger pauses the clip that's playing
 * as the chat screen pauses or the app stops, through its voice player manager, and again as each bubble leaves the
 * screen, through the bubble's controller. Right after the composer's pause, the chat's own pause handler (and a chat
 * opened as its own screen) also calls the manager's stop, which stops and releases the player: 0.35.0 skipped only
 * the pauses, so the kept clip died half a second later. The patch asks {@link #keep} at the start of all three. With
 * the switch on, a pause or stop that comes from a screen's onPause or onStop while a clip plays is skipped, and
 * {@link VoiceKeepService} takes the clip under a media playback notification with Pause and Stop. The bubbles' pauses
 * and the manager's stops for that clip are skipped too while it's kept. Every other pause, a tap on the bubble, a
 * recording starting or another app taking the sound, goes through as before, and the service lets go once the clip
 * isn't playing.
 *
 * <p>Messenger's player is reached by what it can do, not by name: the object within two fields of the manager or the
 * controller that answers isPlaying, pause, start, getCurrentPosition, getDuration and seekTo, the way a MediaPlayer does.
 */
public final class VoiceKeep {
    private VoiceKeep() {}

    static final String KEY = "voice_keep_playing";
    /** The screen calls whose pause means the clip's screen is going away. */
    static final Set<String> LEAVING = Set.of("onPause", "onStop");
    /**
     * How far above the hooked pause or stop a screen's onPause or onStop is looked for. The composer pauses straight
     * from its onPause, but the chat's pause handler stops the clip a few listener calls below the fragment's onPause.
     */
    static final int LEAVING_FRAMES = 12;
    /** How many fields down from the manager or controller the player is looked for. */
    static final int DEPTH = 2;
    /** How many objects that look may read at most. */
    static final int READS = 96;

    /** The clip being kept, or null. */
    static volatile Player kept;
    private static volatile boolean logged;

    /** Called by the patch as a voice pause starts. True skips the pause and keeps the clip playing. */
    public static boolean keep(Object owner) {
        try {
            if (owner == null || !Settings.voiceKeepPlaying()) return false;
            List<Player> players = playersIn(owner);
            Player current = kept;
            if (current != null) {
                for (Player player : players) if (player.target == current.target) return true;
            }
            if (!leaving(new Throwable().getStackTrace())) return false;
            Player playing = null;
            for (Player player : players) {
                if (!player.playing()) continue;
                if (playing != null && playing.target != player.target) return false;
                playing = player;
            }
            Context context = Settings.appContext;
            if (playing == null || context == null) return false;
            kept = playing;
            if (!VoiceKeepService.start(context)) {
                kept = null;
                return false;
            }
            if (!logged) {
                logged = true;
                android.util.Log.i("HushMessenger", "voice_keep_playing: a voice message keeps playing after its screen closed");
            }
            return true;
        } catch (Throwable error) {
            kept = null;
            Settings.hookFailedPrivately(KEY, "Can't keep the voice message playing", error);
            return false;
        }
    }

    /** Whether the pause or stop that called keep runs inside a screen's onPause or onStop, within [LEAVING_FRAMES] calls. */
    static boolean leaving(StackTraceElement[] stack) {
        for (int i = 0; i + 2 < stack.length; i++) {
            if (VoiceKeep.class.getName().equals(stack[i].getClassName()) && "keep".equals(stack[i].getMethodName())) {
                for (int up = i + 2; up < stack.length && up <= i + 1 + LEAVING_FRAMES; up++) {
                    if (LEAVING.contains(stack[up].getMethodName())) return true;
                }
                return false;
            }
        }
        return false;
    }

    /** Every object within [DEPTH] fields of [owner] that plays like a MediaPlayer, nearest first. */
    static List<Player> playersIn(Object owner) throws IllegalAccessException {
        List<Player> found = new ArrayList<>();
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        ArrayDeque<Object[]> queue = new ArrayDeque<>();
        queue.add(new Object[] {owner, 0});
        seen.add(owner);
        int reads = 0;
        while (!queue.isEmpty() && reads++ < READS) {
            Object[] next = queue.poll();
            Object object = next[0];
            int depth = (Integer) next[1];
            for (Field field : object.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object value = field.get(object);
                if (value == null || !seen.add(value) || skipped(value.getClass())) continue;
                Player player = Player.of(value);
                if (player != null) found.add(player);
                else if (depth + 1 < DEPTH) queue.add(new Object[] {value, depth + 1});
            }
        }
        return found;
    }

    /** The platform's and the language's own objects hold no voice player, a MediaPlayer aside. */
    private static boolean skipped(Class<?> type) {
        if (type == android.media.MediaPlayer.class) return false;
        String name = type.getName();
        return type.isArray() || name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("kotlin.")
            || name.startsWith("android.") || name.startsWith("androidx.") || name.startsWith("com.google.");
    }

    /** One player, driven by the calls a MediaPlayer answers. */
    static final class Player {
        final Object target;
        private final Method isPlaying, pause, start, position, duration, seekTo;

        private Player(Object target, Method isPlaying, Method pause, Method start, Method position, Method duration, Method seekTo) {
            this.target = target;
            this.isPlaying = isPlaying;
            this.pause = pause;
            this.start = start;
            this.position = position;
            this.duration = duration;
            this.seekTo = seekTo;
        }

        /** [target] as a player, or null when it doesn't answer all six calls. */
        static Player of(Object target) {
            Class<?> type = target.getClass();
            try {
                Method isPlaying = type.getMethod("isPlaying"), pause = type.getMethod("pause"), start = type.getMethod("start"),
                    position = type.getMethod("getCurrentPosition"), duration = type.getMethod("getDuration"),
                    seekTo = type.getMethod("seekTo", int.class);
                if (isPlaying.getReturnType() != boolean.class || position.getReturnType() != int.class || duration.getReturnType() != int.class) return null;
                for (Method method : new Method[] {isPlaying, pause, start, position, duration, seekTo}) method.setAccessible(true);
                return new Player(target, isPlaying, pause, start, position, duration, seekTo);
            } catch (NoSuchMethodException | SecurityException notOne) {
                return null;
            }
        }

        boolean playing() throws ReflectiveOperationException { return (Boolean) isPlaying.invoke(target); }
        void pause() throws ReflectiveOperationException { pause.invoke(target); }
        void start() throws ReflectiveOperationException { start.invoke(target); }
        int duration() throws ReflectiveOperationException { return (Integer) duration.invoke(target); }
        int position() throws ReflectiveOperationException { return (Integer) position.invoke(target); }

        /**
         * Stops the clip by letting it reach its end, so Messenger's player finishes it its own way and its bubble shows
         * it played. A player that can't say how long the clip is just pauses.
         */
        void toEnd() throws ReflectiveOperationException {
            int length = duration();
            if (length <= 0) {
                pause();
                return;
            }
            if (!playing()) start();
            seekTo.invoke(target, Math.max(0, length - 50));
        }
    }

    static void resetForTests() {
        kept = null;
        logged = false;
    }
}
