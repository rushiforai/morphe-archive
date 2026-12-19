package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Star Ratings, after brimell's desktop extension: rate a song from its menu and see the rated songs.
 * The ratings stay on the phone. Desktop keeps them in rating playlists, with half stars, and also
 * likes, skips and shuffles by rating; none of that is ported.
 */
final class StarRatings extends Port {
    static final String ID = "star_ratings";
    private static final int MAX = 5000;
    static final LocalData RATINGS = new LocalData(ID, MAX, false);
    private static final String STARS = "stars";
    private static final String NAME = "name";
    private static final String BY = "by";
    private static final int LISTED = 300;

    StarRatings() {
        super(ID, "brimell/spicetify-star-ratings/dist/star-ratings.js", "Star Ratings",
                "Rate songs from 1 to 5 stars from their menu, and see the songs you've rated here."
                        + " Ratings stay on this phone.");
    }

    @Override
    List<Action> trackActions(String uri) {
        Context context = Extensions.appContext();
        if (context == null || !(uri.startsWith("spotify:track:") || uri.startsWith("spotify:local:"))) {
            return Collections.emptyList();
        }
        JSONObject rated = RATINGS.get(context, uri);
        String title = rated == null ? "Rate this song"
                : "Change rating (" + LocalData.count(rated.optInt(STARS), "star") + ")";
        return Collections.singletonList(new Action(title, activity -> rate(activity, uri, () -> {})));
    }

    /** A sheet of the five ratings for {@code uri}, and Remove for a rated one. {@code changed} runs after either. */
    private static void rate(Context context, String uri, Runnable changed) {
        JSONObject rated = RATINGS.get(context, uri);
        String[] label = rated == null ? ExtensionMenus.label(uri)
                : new String[] {rated.optString(NAME), rated.optString(BY, null)};
        SpotifySheet sheet = new SpotifySheet(context, "Rate this song",
                label[1] == null ? label[0] : label[0] + " by " + label[1]);
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        for (int i = 5; i >= 1; i--) {
            int stars = i;
            String shown = "★★★★★".substring(0, stars) + "☆☆☆☆☆".substring(stars);
            // The words are the title, which is what a screen reader says.
            SpotifyStyle.actionRow(rows, LocalData.count(stars, "star"), shown, view -> Skips.tap(ID, () -> {
                sheet.dismiss();
                save(context, uri, stars, label);
                changed.run();
            }));
        }
        if (rated != null) {
            SpotifyStyle.actionRow(rows, "Remove rating", null, view -> Skips.tap(ID, () -> {
                sheet.dismiss();
                RATINGS.remove(context, uri);
                RandomSong.tell(context, ID, "Removed the rating of " + label[0]);
                changed.run();
            }));
        }
        sheet.scrolling(rows).secondary("Cancel").show();
    }

    private static void save(Context context, String uri, int stars, String[] label) {
        try {
            JSONObject entry = new JSONObject().put(STARS, stars).put(NAME, label[0]).put(BY, label[1]);
            RandomSong.tell(context, ID, RATINGS.put(context, uri, entry)
                    ? "Rated " + label[0] + ": " + LocalData.count(stars, "star")
                    : "You've rated " + MAX + " songs, the most this keeps. Remove some ratings first.");
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout holder = SpotifyStyle.column(rows.getContext());
        rows.addView(holder);
        draw(holder);
    }

    private static void draw(LinearLayout holder) {
        Context context = holder.getContext();
        holder.removeAllViews();
        SpotifyStyle.actionRow(holder, "Rated songs", LocalData.count(RATINGS.all(context).size(), "song"),
                view -> Skips.tap(ID, () -> list(context, () -> draw(holder))));
        LocalData.clearRow(holder, ID, "Delete all ratings", "Your songs will have no ratings.", () -> {
            RATINGS.clear(context);
            draw(holder);
        });
    }

    /** The rated songs, the most stars first, then the latest rated. A tap changes one's rating. */
    private static void list(Context context, Runnable changed) {
        SpotifySheet sheet = new SpotifySheet(context, "Rated songs", null);
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        listRows(rows, changed);
        sheet.scrolling(rows).secondary("Close").show();
    }

    private static void listRows(LinearLayout rows, Runnable changed) {
        Context context = rows.getContext();
        rows.removeAllViews();
        List<Map.Entry<String, JSONObject>> rated = new ArrayList<>(RATINGS.all(context).entrySet());
        Collections.reverse(rated);
        rated.sort((a, b) -> b.getValue().optInt(STARS) - a.getValue().optInt(STARS)); // a stable sort
        if (rated.isEmpty()) SpotifyStyle.infoRow(rows, "No ratings yet", "Rate a song from its menu.");
        for (Map.Entry<String, JSONObject> entry : rated.subList(0, Math.min(LISTED, rated.size()))) {
            JSONObject song = entry.getValue();
            String by = song.optString(BY);
            SpotifyStyle.actionRow(rows, song.optString(NAME),
                    LocalData.count(song.optInt(STARS), "star") + (by.isEmpty() ? "" : " · " + by),
                    view -> Skips.tap(ID, () -> rate(context, entry.getKey(), () -> {
                        listRows(rows, changed);
                        changed.run();
                    })));
        }
        if (rated.size() > LISTED) {
            SpotifyStyle.infoRow(rows, (rated.size() - LISTED) + " more", "Their ratings are in their menus.");
        }
    }
}
