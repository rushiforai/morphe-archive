package tw.maps;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Says sentences with the voice guidance of Maps (bnhj), which has one thing at a time played, turns and traffic reports
 * alike: at the volume set for that, by the car's channel for directions, and not when muted. The sound of a sentence is
 * asked of Google's servers in the way Maps does it for its directions, so that all of it is one voice; for that the text
 * goes there. Where that takes too long or there is no network, it is made on this phone, by the engine that Maps then
 * uses as well.
 *
 * The names of 26.49 used here are checked by the patch, SpokenAlerts.kt. All but what Maps calls is for one thread.
 */
public final class MapsVoice {
    private static final String TAG = NativeCameraEvents.TAG, ENGINE = "com.google.android.tts", FOLDER = "pamogug_voice";
    /** A WAV file without any sound. */
    private static final int EMPTY = 44;
    /** So long the server has for a sentence, how often it is looked whether it is there, and how long it is left alone when it was not. */
    private static final long SERVER_MS = 1500, LOOK_MS = 50, REST_MS = 60_000;

    /** That of Maps (bnhj), made once. */
    private static volatile WeakReference<Object> guidance = new WeakReference<>(null);
    /** When Maps will speak next, in ms of elapsedRealtime. */
    private static volatile long next = Long.MAX_VALUE;

    private final Context app;
    private final Handler handler;
    private final Announcer to;
    private final File folder;
    private TextToSpeech speech;
    /** Whether that is ready, and null until it is known. */
    private Boolean ready;
    private Boolean chinese;
    private static final AtomicInteger count = new AtomicInteger();
    private int engines;
    /** What is being made, by its number. */
    private final Map<String, Announcer.Item> making = new HashMap<>();
    private final Map<String, String> texts = new HashMap<>();
    private Runnable waiting;
    /** Until when the server is not asked. */
    private long rests;

    MapsVoice(Context app, Handler handler, Announcer to) {
        this.app = app; this.handler = handler; this.to = to;
        folder = new File(app.getCacheDir(), FOLDER);
    }

    // ---- called by Maps ------------------------------------------------------------------

    /** The voice guidance is being made. */
    public static void made(Object voice) { guidance = new WeakReference<>(voice); }

    /** About once a second while navigating: when it speaks next (ms of elapsedRealtime). */
    public static void nextAt(long time) { next = time; }

    // ---- Maps' voice ---------------------------------------------------------------------

    /** Navigation has ended, and what it was about to say with it. */
    static void nothingNext() { next = Long.MAX_VALUE; }

    /** Whether Maps has a voice, and it is not muted. "Alerts only" is enough, as for its own traffic reports. */
    static boolean on() {
        Object voice = guidance.get();
        try {
            return voice != null && (boolean) voice.getClass().getMethod("I", Class.forName("bnks")).invoke(voice, kind());
        } catch (Throwable t) {
            Log.w(TAG, "voice not asked", t);
            return false;
        }
    }

    /** Whether Maps says nothing, has nothing waiting, and will not for so many [ms]. A second at once would push out the first. */
    static boolean free(long ms) {
        Object voice = guidance.get();
        long left = next - SystemClock.elapsedRealtime();
        if (left >= 0 && left < ms) return false;
        try {
            return voice != null && (boolean) voice.getClass().getMethod("D").invoke(voice);
        } catch (Throwable t) {
            Log.w(TAG, "voice not asked", t);
            return false;
        }
    }

    /** A constant of an enum of Maps', by the name it still has. */
    private static Object constant(String type, String name) throws ReflectiveOperationException {
        for (Object one : Class.forName(type).getEnumConstants()) if (((Enum<?>) one).name().equals(name)) return one;
        throw new NoSuchFieldException(type + " " + name);
    }

    private static Object kind() throws ReflectiveOperationException { return constant("bnks", "TRAFFIC_REPORT"); }

    // ---- making a sentence ----------------------------------------------------------------

    /** Takes a moment, so it is best begun before anything is to be said. */
    void prepare() {
        if (speech != null) return;
        ready = null;
        chinese = null;
        int engine = ++engines;
        // The answer may come before there is an object. Without that engine it is the phone's own.
        speech = new TextToSpeech(app, status -> handler.post(() -> {
            if (engine != engines) return;
            ready = status == TextToSpeech.SUCCESS && speech != null && speech.setOnUtteranceProgressListener(progress) == TextToSpeech.SUCCESS;
            Log.i(TAG, "speech engine: " + ready);
            Runnable wait = waiting;
            waiting = null;
            if (wait != null) wait.run();
        }), ENGINE);
    }

    void make(Announcer.Item item, String text) {
        prepare();
        long now = SystemClock.elapsedRealtime();
        if (now >= rests) try {
            Object voice = guidance.get(), server = voice == null ? null : voice.getClass().getMethod("J").invoke(voice);
            if (server != null) {
                Object spec = spec(text);
                String id = String.valueOf(count.incrementAndGet());
                making.put(id, item);
                Class<?> urgency = Class.forName("bmsa");
                server.getClass().getMethod("d", spec.getClass(), Class.forName("bnjv"), urgency, Class.forName("bnks")).invoke(server, spec, null, constant("bmsa", "SOON"), kind());
                look(id, server, spec, text, now);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "server not asked", t instanceof InvocationTargetException ? t.getCause() : t);
            making.values().remove(item);
        }
        makeHere(item, text);
    }

    /** Whether the sound has come from the server; it is among the files of Maps then. */
    private void look(String id, Object server, Object spec, String text, long since) {
        Announcer.Item item = making.get(id);
        if (item == null) return;
        long took = SystemClock.elapsedRealtime() - since;
        try {
            if ((boolean) server.getClass().getMethod("f", spec.getClass()).invoke(server, spec)) {
                Object sound = server.getClass().getMethod("a", spec.getClass()).invoke(server, spec);
                long ms = sound != null && (boolean) sound(sound, "f") ? (long) sound(sound, "j") : -1;
                if (ms > 0) {
                    Log.i(TAG, "voice of the server after " + took + " ms");
                    making.remove(id);
                    answer(item, new Announcer.Made(new Said(text, null, sound), ms));
                    return;
                }
            } else if (took < SERVER_MS) {
                handler.postDelayed(() -> look(id, server, spec, text, since), LOOK_MS);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "server not heard", t instanceof InvocationTargetException ? t.getCause() : t);
        }
        Log.i(TAG, "nothing from the server after " + took + " ms, so the phone's voice");
        making.remove(id);
        rests = SystemClock.elapsedRealtime() + REST_MS;
        makeHere(item, text);
    }

    private void makeHere(Announcer.Item item, String text) {
        if (ready == null) {
            waiting = () -> makeHere(item, text);
            return;
        }
        String id = null;
        try {
            if (!ready || !language()) {
                // Perhaps there is one the next time.
                end();
                answer(item, null);
                return;
            }
            if (!folder.isDirectory() && !folder.mkdirs()) throw new java.io.IOException("no folder");
            id = String.valueOf(count.incrementAndGet());
            making.put(id, item);
            texts.put(id, text);
            Bundle how = new Bundle();
            how.putString("com.google.android.tts:Mode", "LocalOnly");
            if (speech.synthesizeToFile(text, how, file(id), id) != TextToSpeech.SUCCESS) throw new java.io.IOException("refused");
        } catch (Throwable t) {
            Log.w(TAG, "sentence not made", t);
            making.remove(id);
            texts.remove(id);
            answer(item, null);
        }
    }

    private File file(String id) { return new File(folder, id + ".wav"); }

    private boolean language() {
        boolean now = NativeCameraEvents.chinese();
        if (chinese != null && chinese == now) return true;
        Locale phone = Locale.getDefault();
        Locale[] locales = now ? new Locale[] {new Locale("zh", phone.getCountry()), Locale.TAIWAN}
                : new Locale[] {phone.getLanguage().equals("en") ? new Locale("en", phone.getCountry()) : Locale.US, Locale.US};
        for (Locale locale : locales) {
            int answer = speech.setLanguage(locale);
            Log.i(TAG, "voice for " + locale + ": " + answer);
            if (answer < TextToSpeech.LANG_AVAILABLE) continue;
            chinese = now;
            return true;
        }
        chinese = null;
        return false;
    }

    private final UtteranceProgressListener progress = new UtteranceProgressListener() {
        @Override public void onStart(String id) {}
        @Override public void onDone(String id) { handler.post(() -> done(id, true)); }
        @Override public void onError(String id) { onError(id, 0); }
        @Override public void onError(String id, int code) {
            Log.w(TAG, "sentence not made: " + code);
            handler.post(() -> done(id, false));
        }
    };

    private void done(String id, boolean well) {
        Announcer.Item item = making.remove(id);
        String text = texts.remove(id);
        if (item == null) return;
        File file = file(id);
        Object sound = null;
        long ms = -1;
        try {
            Object voice = guidance.get();
            if (well && voice != null && file.length() > EMPTY) {
                // As bnkc has it done, at the volume the user has chosen for directions.
                Object player = NativeCameraEvents.declared(voice, "I").get(voice);
                Object loud = Class.forName("bnkz").getMethod("a", Class.forName("bagn")).invoke(null, NativeCameraEvents.get(voice, "e"));
                sound = open(player.getClass().getMethod("a", File.class, Class.forName("bnkz"), Class.forName("bnkj")))
                        .invoke(player, file, loud, constant("bnkj", "LOCAL"));
                if (sound != null && (boolean) sound(sound, "f")) ms = (long) sound(sound, "j");
            }
        } catch (Throwable t) {
            Log.w(TAG, "sentence not opened", t);
        }
        Said said = new Said(text, file, sound);
        if (ms <= 0) said.end();
        answer(item, ms <= 0 ? null : new Announcer.Made(said, ms));
    }

    private void answer(Announcer.Item item, Announcer.Made made) {
        // Not from within what asked for it.
        handler.post(() -> {
            to.made(item, made);
            SpeedCameraAlerts.goOn();
        });
    }

    private static Method open(Method method) {
        method.setAccessible(true);
        return method;
    }

    /** What Maps plays (bnkk): f prepares it, j is how long it is, l ends it. */
    private static Object sound(Object of, String name) throws ReflectiveOperationException {
        return open(Class.forName("bnkk").getMethod(name)).invoke(of);
    }

    private static final class Said {
        final String text;
        /** Null when it is one of Maps'. */
        private final File file;
        final Object sound;

        Said(String text, File file, Object sound) {
            this.text = text; this.file = file; this.sound = sound;
        }

        void end() {
            try {
                if (sound != null) sound(sound, "l");
            } catch (Throwable t) {
                Log.w(TAG, "sentence not closed", t);
            }
            if (file != null && !file.delete()) Log.i(TAG, "sentence not deleted");
        }
    }

    // ---- saying it ------------------------------------------------------------------------

    /** What Maps takes for a text to be spoken (bnlv). */
    private static Object spec(String text) throws ReflectiveOperationException {
        return Class.forName("bnlv").getConstructors()[0].newInstance(constant("bnlu", "OTHER"), null, text, null, null, null, -1, null, null, null, false);
    }

    void say(Announcer.Item item, Announcer.Made made) {
        Said said = (Said) made.sound;
        // Maps tells some of its answers from within, and only there.
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Object voice = guidance.get();
                Class<?> spec = Class.forName("bnlv"), kinds = Class.forName("bnks"), sound = Class.forName("bnkk"), answers = Class.forName("bnko");
                Object told = Proxy.newProxyInstance(answers.getClassLoader(), new Class<?>[] {answers}, (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return method.getName().equals("equals") ? proxy == args[0] : method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy) : "MapsVoice";
                    }
                    boolean begins = method.getName().equals("b");
                    Log.i(TAG, begins ? "says for " + args[0] + " ms: " + said.text : "said: " + ((Enum<?>) args[0]).name());
                    handler.post(() -> {
                        if (begins) to.begun(item, (long) args[0]); else to.ended(item);
                        SpeedCameraAlerts.goOn();
                    });
                    return null;
                });
                voice.getClass().getMethod("l", spec, kinds, sound, answers).invoke(voice, spec(said.text), kind(), said.sound, told);
            } catch (Throwable t) {
                Log.w(TAG, "sentence not said", t instanceof InvocationTargetException ? t.getCause() : t);
                handler.post(() -> {
                    to.ended(item);
                    SpeedCameraAlerts.goOn();
                });
            }
        });
    }

    void forget(Announcer.Made made) { ((Said) made.sound).end(); }

    void end() {
        if (speech != null) speech.shutdown();
        speech = null;
        ready = null;
        engines++;
        making.clear();
        texts.clear();
        waiting = null;
    }
}
