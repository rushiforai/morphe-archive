package oto.lyrics;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class LyricsImport {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(2);
    private static final Map<Object, Future<?>> REQUESTS = new WeakHashMap<>();
    private static final Map<Object, Object> CURRENT = new WeakHashMap<>();

    private LyricsImport() {}

    public static boolean start(Object fragment, Object query) {
        try {
            View view = (View) fragment.getClass().getMethod("getView").invoke(fragment);
            if (view == null) return false;
            Context application = view.getContext().getApplicationContext();
            Object model = fragment.getClass().getMethod("a\u0324").invoke(fragment);
            Object song = model.getClass().getField("a\u0306").get(model);
            Object state = model.getClass().getField("a\u030a").get(model);
            Method publish = state.getClass().getMethod("a\u033f", Object.class);
            String title = (String) query.getClass().getMethod("getTitle").invoke(query);
            String artist = (String) query.getClass().getMethod("getArtist").invoke(query);
            String album = (String) song.getClass().getMethod("getAlbumName").invoke(song);
            long duration = ((Number) song.getClass().getMethod("getDuration").invoke(song)).longValue();
            ClassLoader loader = model.getClass().getClassLoader();
            Constructor<?> success = Class.forName("\u043e\u05c7", false, loader).getConstructor(Object.class);
            Constructor<?> failure = Class.forName("\u043e\u05c2", false, loader).getConstructor(Throwable.class);
            Object loading = Class.forName("\u043e\u05c5", false, loader).getField("a\u0300").get(null);
            List<LyricsOrder.Source> sources = LyricsSettings.sources(application);
            CURRENT.remove(state);
            Future<?> old = REQUESTS.remove(state);
            if (old != null) old.cancel(true);
            if (sources.isEmpty()) {
                if (old != null) publish.invoke(state, failure.newInstance(new IllegalStateException("No enabled sources")));
                Toast.makeText(application, "Attiva almeno una fonte dei testi nelle impostazioni", Toast.LENGTH_SHORT).show();
                return true;
            }
            publish.invoke(state, loading);
            LyricsClient.Track track = new LyricsClient.Track(title, artist, album, duration);
            final Object requestKey = new Object();
            // The main looper registers the request before it can process the result callback.
            Future<?> request = WORKERS.submit(() -> {
                LyricsClient.Result result = new LyricsClient().search(sources, track);
                if (Thread.currentThread().isInterrupted()) return;
                MAIN.post(() -> {
                    if (CURRENT.get(state) != requestKey) return;
                    CURRENT.remove(state);
                    REQUESTS.remove(state);
                    try {
                        if (result != null) {
                            publish.invoke(state, success.newInstance(result.text));
                            Toast.makeText(application, "Testo da " + result.source.label, Toast.LENGTH_SHORT).show();
                        } else {
                            publish.invoke(state, failure.newInstance(new IllegalStateException("No lyrics found")));
                        }
                    } catch (ReflectiveOperationException e) {
                        Log.w("OtoLyrics", "Unable to deliver native lyrics state", e);
                    }
                });
            });
            CURRENT.put(state, requestKey);
            REQUESTS.put(state, request);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w("OtoLyrics", "Native lyrics import hook unavailable", e);
            return false;
        }
    }

}
