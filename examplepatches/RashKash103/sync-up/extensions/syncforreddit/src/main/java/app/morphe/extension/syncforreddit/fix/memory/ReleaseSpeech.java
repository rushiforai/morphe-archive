package app.morphe.extension.syncforreddit.fix.memory;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;

/**
 * Shuts down the text-to-speech engine each thread makes, once the thread's screen is gone.
 *
 * <p>Sync's {@code TTSView}, the read-aloud bar in a thread, makes a {@link TextToSpeech} with the
 * screen as its context as it is built, and only ever stops it, never shuts it down. Android's
 * connection to the speech service is held from native code until it is shut down, and it holds
 * the engine, which holds the screen, so every thread opened and closed stayed in memory with
 * everything on it. Over a long session the heap filled and the app was killed for want of
 * memory, wherever it next happened to ask for some.
 *
 * <p>Shutting it down is not enough on its own. The connection is a binder object the speech
 * service holds a reference to, and it is the service that decides when to let go of it, so an
 * engine that has been shut down can still be held, and with it whatever it holds. So the engine
 * is made holding nothing of the screen's: it is given the application's context rather than the
 * screen's, and an init listener that hands the call on to Sync's once and then forgets it. Its
 * utterance listener, which is Sync's view, is taken off as the screen goes.
 *
 * <p>Not on the view's detaching: the bar is detached and attached again as a thread scrolls, and
 * reading aloud would stop working. The screen's destruction is the one moment it is certainly
 * done with, so each engine is noted against its screen and shut down then.
 *
 * @noinspection unused
 */
public final class ReleaseSpeech {
    private ReleaseSpeech() {}

    /** The engines each live screen has made, taken out as the screen is destroyed. */
    private static final Map<Activity, List<TextToSpeech>> made = new HashMap<>();
    private static boolean watching;

    /** Stands in for the screen's context as the engine is made: the application's instead. */
    public static Context context(Context screen) {
        try {
            Context app = screen.getApplicationContext();
            return app != null ? app : screen;
        } catch (Throwable ex) {
            return screen;
        }
    }

    /** Stands in for Sync's init listener as the engine is made: one that forgets it once used. */
    public static TextToSpeech.OnInitListener listener(TextToSpeech.OnInitListener sync) {
        return new Once(sync);
    }

    /** Hands the engine's one init call on to Sync's listener, then lets the listener go. */
    private static final class Once implements TextToSpeech.OnInitListener {
        private TextToSpeech.OnInitListener sync;

        Once(TextToSpeech.OnInitListener sync) {
            this.sync = sync;
        }

        @Override
        public void onInit(int status) {
            TextToSpeech.OnInitListener now = sync;
            sync = null;
            if (now != null) now.onInit(status);
        }
    }

    /** Called at the end of {@code TTSView}'s constructor, once the engine is made. */
    public static void made(View view) {
        try {
            TextToSpeech engine = engineOf(view);
            Activity screen = activityOf(view.getContext());
            if (engine == null || screen == null) return;
            watch(screen.getApplication());
            synchronized (made) {
                List<TextToSpeech> engines = made.get(screen);
                if (engines == null) {
                    engines = new ArrayList<>();
                    made.put(screen, engines);
                }
                engines.add(engine);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "memory: could not note a thread's speech engine: " + ex);
        }
    }

    private static void watch(Application app) {
        if (watching || app == null) return;
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityDestroyed(Activity activity) {
                List<TextToSpeech> engines;
                synchronized (made) {
                    engines = made.remove(activity);
                }
                if (engines == null) return;
                for (TextToSpeech engine : engines) {
                    try {
                        engine.stop();
                        engine.setOnUtteranceProgressListener(null);
                        engine.shutdown();
                    } catch (Throwable ex) {
                        Logger.printInfo(() -> "memory: could not shut a speech engine down: " + ex);
                    }
                }
                Logger.printDebug(() -> "memory: shut down " + engines.size()
                        + " speech engine(s) as " + activity.getClass().getSimpleName() + " closed");
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityResumed(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        });
    }

    /** The engine is the view's one field of its type, whose name the minifier chose. */
    private static TextToSpeech engineOf(View view) throws IllegalAccessException {
        for (Class<?> type = view.getClass(); type != null && type != View.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() == TextToSpeech.class) {
                    field.setAccessible(true);
                    return (TextToSpeech) field.get(view);
                }
            }
        }
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
