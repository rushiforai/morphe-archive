package app.morphe.extension.syncforreddit.ui.missing;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;

/**
 * Says why a picture, GIF, or video would not load, where Sync shows a general error.
 *
 * <p>Sync's viewer and its peek show a failure in one place each, {@code ImageViewerFragment.q4}
 * and {@code ImagePeekDialogFragment.X3}, both handed the address and one of Sync's error numbers,
 * which {@code h8/b.a} turns into fixed words such as "Error connecting to Redgifs" or "Could not
 * load video". Both are called through here first. Where a {@link Cause} recognizes the address,
 * it asks the service once, off the drawing thread, why it failed, and the words on the screen
 * are replaced with the answer.
 *
 * <p>Asking after the failure, rather than reading the original answer, is deliberate: the same
 * failure can come from Sync's Volley client, from Glide's, or from ExoPlayer's own connection,
 * and asking again needs none of them. It costs one request, and only when something already
 * failed. Anything that already knows why, such as the Imgur undelete interceptor finding no
 * archived copy, can say so with {@link #note} and nothing is asked.
 *
 * <p>Adding a service is one {@link Cause} in {@link #CAUSES}.
 *
 * @noinspection unused
 */
public final class MissingMedia {
    private MissingMedia() {}

    /** Services that can say why their media is missing, asked in order. */
    private static final List<Cause> CAUSES = Collections.unmodifiableList(Arrays.asList(
            new RedgifsCause(),
            new RedditCause(),
            new ImgurCause(),
            new StreamableCause()
    ));

    /**
     * Sync's numbers that mean the connection failed rather than the media: an SSL exception,
     * a timeout, and an unknown host. Asking the service again then fails for the same reason,
     * and the words Sync already shows are the right ones.
     */
    private static final int SSL = 24;
    private static final int TIMED_OUT = 26;
    private static final int UNKNOWN_HOST = 27;

    /** What each piece of media is known to have become, by the key its cause gives it. */
    private static final Map<String, String> KNOWN = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 200;
        }
    };

    private static final ExecutorService ASKING = Executors.newSingleThreadExecutor(job -> {
        Thread thread = new Thread(job, "sync-up-missing-media");
        thread.setDaemon(true);
        return thread;
    });

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /**
     * Called at the top of each screen's error method, before Sync writes its own words.
     *
     * @param screen The viewer or the peek: whichever holds {@code mErrorMessage}.
     * @param url    The address Sync was showing.
     * @param code   Sync's error number.
     */
    public static void failed(Object screen, @Nullable String url, int code) {
        try {
            if (url == null || code == SSL || code == TIMED_OUT || code == UNKNOWN_HOST) {
                return;
            }
            Uri uri = Uri.parse(url);
            Cause cause = causeFor(uri);
            if (cause == null) {
                return;
            }
            String key = cause.key(uri);
            if (key == null) {
                return;
            }

            // Sync writes its words after this returns. Whatever is said goes in after that, so
            // even an answer already known is posted rather than written now.
            String known;
            synchronized (KNOWN) {
                known = KNOWN.get(key);
            }
            if (known != null) {
                MAIN.post(() -> say(screen, known, url));
                return;
            }

            ASKING.execute(() -> {
                String why;
                try {
                    why = cause.find(uri);
                } catch (Exception ex) {
                    Logger.printInfo(() -> "missing media: could not ask why " + url
                            + " failed: " + ex);
                    return;
                }
                if (why == null) {
                    Logger.printInfo(() -> "missing media: " + url + " (" + code
                            + ") is still there, so Sync's words stand");
                    return;
                }
                remember(key, why);
                MAIN.post(() -> say(screen, why, url));
            });
        } catch (Exception ex) {
            Logger.printInfo(() -> "missing media: failed to look into " + url, ex);
        }
    }

    /**
     * Says what happened to a piece of media without asking, for code that already knows.
     *
     * @param url Any address of it that its cause recognizes.
     * @param why The words to show.
     */
    public static void note(String url, String why) {
        try {
            Uri uri = Uri.parse(url);
            Cause cause = causeFor(uri);
            String key = cause == null ? null : cause.key(uri);
            if (key != null) {
                remember(key, why);
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "missing media: could not note " + url, ex);
        }
    }

    private static void remember(String key, String why) {
        synchronized (KNOWN) {
            // A note said by code that knew more is not replaced by a plainer answer.
            String before = KNOWN.get(key);
            if (before == null || why.length() > before.length()) {
                KNOWN.put(key, why);
            }
        }
    }

    @Nullable
    private static Cause causeFor(Uri uri) {
        String host = uri.getHost();
        if (host == null) {
            return null;
        }
        for (Cause cause : CAUSES) {
            if (cause.claims(uri)) {
                return cause;
            }
        }
        return null;
    }

    private static void say(Object screen, String why, String url) {
        TextView message = messageOf(screen);
        if (message == null) {
            return;
        }
        // The screen may have moved on to something else, or loaded after all, by the time the
        // answer arrives; only a message still being shown is replaced.
        if (message.getVisibility() != android.view.View.VISIBLE) {
            return;
        }
        message.setText(why);
        Logger.printInfo(() -> "missing media: " + url + " -> " + why);
    }

    @Nullable
    private static TextView messageOf(Object screen) {
        // ButterKnife binds it, so the name survives the minifier on both screens.
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("mErrorMessage");
                field.setAccessible(true);
                Object value = field.get(screen);
                return value instanceof TextView ? (TextView) value : null;
            } catch (NoSuchFieldException ignored) {
                // Try the class above.
            } catch (Exception ex) {
                Logger.printInfo(() -> "missing media: could not reach the message", ex);
                return null;
            }
        }
        return null;
    }
}
