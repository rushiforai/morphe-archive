package io.github.sabopura.violatv.playback;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.json.JSONObject;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Guard;

/**
 * Twitch's GQL as the player features ask it: without the account (only the app's public Client-ID, as the
 * stitched ads' second session asks), off the main thread, with the answer back on the main thread. An answer longer
 * than [MOST_BYTES] is not read, and counts as none.
 */
final class Gql {
    /** One thread for every ask, started at the first. */
    static Executor io = Executors.newSingleThreadExecutor();
    /** The longest answer read; the player features' answers are a few kilobytes. */
    static final int MOST_BYTES = 1 << 20;
    /** Where answers go: the main thread, as views and notes need. */
    static Executor main = work -> OnScreen.main().post(work);

    private Gql() {
    }

    /** Reads what a feature needs out of GQL's "data"; null or a throw means the answer has none of it. */
    interface Read<T> {
        T from(JSONObject data) throws Exception;
    }

    /** What to do with a read answer, on the main thread. */
    interface Done<T> {
        void with(T value);
    }

    /**
     * Asks [query] with its one variable [name] set to [value]. On the main thread, [done] gets what [read] found,
     * or [failed] runs when the network, the answer or [read] fails. A throw there turns [feature] off.
     */
    static <T> void ask(int feature, String query, String name, String value, Read<T> read, Done<T> done, Runnable failed) {
        io.execute(() -> {
            T answer = null;
            try {
                String body = new JSONObject().put("query", query).put("variables", new JSONObject().put(name, value)).toString();
                answer = read.from(new JSONObject(StitchedAds.fetchText(StitchedAds.GQL, body, MOST_BYTES)).getJSONObject("data"));
            } catch (Exception unanswered) {
                // A slow or refused network is the viewer's to retry; it is no failure of the feature.
            }
            T found = answer;
            main.execute(() -> {
                try {
                    if (found == null) failed.run();
                    else done.with(found);
                } catch (Throwable error) {
                    Guard.failed(feature, error);
                }
            });
        });
    }
}
