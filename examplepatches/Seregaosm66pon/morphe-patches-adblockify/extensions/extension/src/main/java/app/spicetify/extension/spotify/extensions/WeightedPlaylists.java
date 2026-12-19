package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Weighted Playlists, after mwaterman29's desktop extension: a song gets a weight from its menu, and a
 * playlist's Weighted shuffle plays the list in an order that leans on the weights. It reads and plays
 * the list as Shuffle+ does. Desktop keeps weights per playlist and draws each next song on its own,
 * so one can repeat; here a song's weight holds in every playlist, and every song plays once.
 */
final class WeightedPlaylists extends Port {
    static final String ID = "weighted_playlists";
    private static final String SHUFFLE = "Weighted shuffle";
    /** Desktop's slider runs from 0.25 to 10 unless the user changes it. */
    private static final float[] WEIGHTS = {0.25f, 0.5f, 1, 2, 5, 10};

    WeightedPlaylists() {
        super(ID, "mwaterman29/spicetify-weighted-playlists/weighted-playlists.js", "Weighted Playlists",
                "Give songs a weight in their menu, then choose Weighted shuffle in a playlist's menu: heavier songs"
                        + " tend to play sooner.");
    }

    @Override
    List<Action> trackActions(String uri) {
        if (!uri.startsWith("spotify:track:")) return Collections.emptyList();
        String title = "Shuffle weight: " + label(weight(Extensions.appContext(), uri));
        return Collections.singletonList(new Action(title, activity -> choose(activity, uri)));
    }

    @Override
    List<Action> playlistActions(String uri) {
        return Collections.singletonList(new Action(SHUFFLE,
                activity -> shuffle(activity, uri, RandomSong.LOADING_RETRY_MILLIS, ShufflePlus.RANDOM)));
    }

    static void shuffle(Context context, String uri, long loadingRetryMillis, Random random) {
        Context app = context.getApplicationContext();
        ShufflePlus.shuffle(app, uri, loadingRetryMillis, random, ID, SHUFFLE,
                (uris, draws) -> order(uris, track -> weight(app, track), draws));
    }

    /**
     * Efraimidis and Spirakis' weighted shuffle: each song draws from an exponential distribution with
     * its weight as the rate, and the draws sort the list. So each next song is picked in proportion to
     * its weight among those left.
     */
    static void order(List<String> uris, ToDoubleFunction<String> weight, Random random) {
        List<Map.Entry<Double, String>> drawn = new ArrayList<>(uris.size());
        for (String uri : uris) {
            drawn.add(new SimpleEntry<>(-Math.log(1 - random.nextDouble()) / weight.applyAsDouble(uri), uri));
        }
        Collections.sort(drawn, (a, b) -> Double.compare(a.getKey(), b.getKey()));
        for (int i = 0; i < uris.size(); i++) uris.set(i, drawn.get(i).getValue());
    }

    static float weight(Context context, String uri) {
        return Extensions.preferences(context).getFloat(ID + ":" + uri, 1);
    }

    // ponytail: one preference per weighted song, in the file the switches share; a file of its own if that grows to thousands
    static void setWeight(Context context, String uri, float weight) {
        SharedPreferences.Editor editor = Extensions.preferences(context).edit();
        if (weight == 1) {
            editor.remove(ID + ":" + uri);
        } else {
            editor.putFloat(ID + ":" + uri, weight);
        }
        editor.apply();
    }

    private static String label(float weight) {
        return (weight == (int) weight ? String.valueOf((int) weight) : String.valueOf(weight)) + "x";
    }

    private static void choose(Activity activity, String uri) {
        float current = weight(activity, uri);
        SpotifySheet sheet = new SpotifySheet(activity, "Shuffle weight",
                "In a weighted shuffle, a song with twice the weight is twice as likely to come next.");
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        for (float weight : WEIGHTS) {
            SpotifyStyle.actionRow(rows, label(weight), weight == current ? "Current" : null, view -> {
                try {
                    sheet.dismiss();
                    setWeight(activity, uri, weight);
                    RandomSong.tell(activity.getApplicationContext(), ID, "Shuffle weight " + label(weight));
                } catch (Throwable e) {
                    Log.w("Spicetify", "Couldn't set a shuffle weight", e);
                    Extensions.status(ID, "Couldn't set the weight: " + e);
                }
            });
        }
        sheet.scrolling(rows).secondary("Cancel").show();
    }
}
