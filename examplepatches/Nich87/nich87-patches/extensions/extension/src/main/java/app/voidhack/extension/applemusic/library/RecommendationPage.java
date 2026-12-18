package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;
import app.voidhack.extension.applemusic.recommendations.ListeningProfile;
import app.voidhack.extension.applemusic.recommendations.RecommendationFeedback;
import app.voidhack.extension.applemusic.recommendations.SongFeed;
import app.voidhack.extension.applemusic.recommendations.SongFeed.Mix;
import app.voidhack.extension.applemusic.recommendations.SongFeed.Pick;

final class RecommendationPage extends LibraryPlaybackPage {
    private final LinearLayout body;
    private final LinearLayout profile = column();
    private final LinearLayout tracks = column();
    private final TextView status = text("", 15, false, secondary);
    private final TextView discogs = button(label("connect"), this::configureDiscogs);
    private final TextView resetRatings = button(label("reset_ratings"), this::confirmReset);
    private final List<SongRow> rows = new ArrayList<>();
    private final SharedPreferences mixes = activity.getSharedPreferences("voidhack_recommendations", Activity.MODE_PRIVATE);
    private String token = "";
    private String store;
    private RecommendationFeedback feedback;
    private ListeningProfile history;
    private int round;
    private int pending;
    private AlertDialog prompt;

    RecommendationPage(Activity activity) {
        super(activity, "rec_");
        body = createScrollBody();
        body.addView(profile);
        body.addView(tracks);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(22), 0, dp(12));
        body.addView(status);
        body.addView(refreshButton(this::refresh));
        body.addView(discogs);
        body.addView(text(label("feedback_hint"), 13, false, secondary));
        resetRatings.setVisibility(View.GONE);
        body.addView(resetRatings);
        body.addView(text(label("privacy"), 13, false, secondary));
        addPlayer();
        refresh();
    }

    @Override void onClosed() {
        if (prompt != null) prompt.dismiss();
        token = "";
    }

    @Override void updateRows() {
        for (SongRow row : rows) row.target.updatePlayback();
    }

    private AtomicBoolean beginLoad() {
        tracks.removeAllViews();
        rows.clear();
        ((View) body.getParent()).scrollTo(0, 0);
        status.setVisibility(View.VISIBLE);
        return restart();
    }

    private void refresh() {
        AtomicBoolean stop = beginLoad();
        profile.removeAllViews();
        selectors.removeAllViews();
        resetRatings.setVisibility(View.GONE);
        status.setText(label("loading"));
        worker.execute(() -> {
            ListeningProfile history = new ListeningProfile();
            try {
                String region = RecommendationHistory.load(stop, history);
                post(stop, () -> populate(history, region, stop));
            } catch (ReflectiveOperationException | IOException | RuntimeException failure) {
                post(stop, () -> status.setText(label("unavailable")));
            }
        });
    }

    private void populate(ListeningProfile history, String region, AtomicBoolean stop) {
        this.history = history;
        store = region.toLowerCase(Locale.ROOT);
        feedback = new RecommendationFeedback(mixes.getString(store + "_feedback", ""));
        resetRatings.setVisibility(feedback.isEmpty() ? View.GONE : View.VISIBLE);
        if (history.isEmpty()) {
            status.setText(label("empty"));
            return;
        }
        List<String> genres = history.frequentGenres();
        if (!genres.isEmpty()) {
            profile.addView(sectionHeader(label("genres")));
            for (String genre : genres) addGenre(genre, history.genreShare(genre));
        }
        if (!history.artists().isEmpty()) {
            profile.addView(sectionHeader(label("artists")));
            profile.addView(text(String.join("  ·  ", history.artists()), 16, false, primary));
        }
        showMix(mixes.getInt(store + "_round", 0), stop);
    }

    private void showMix(int selected, AtomicBoolean stop) {
        round = selected;
        status.setText(label("finding"));
        String credential = token;
        int next = round >= Integer.MAX_VALUE - Mix.values().length ? 0 : round + 1;
        mixes.edit().putInt(store + "_round", next).apply();
        Set<String> previous = mixes.getStringSet(store + "_last", Collections.emptySet());
        Set<String> older = mixes.getStringSet(store + "_older", Collections.emptySet());
        Set<String> shown = new HashSet<>();
        SongFeed feed = new SongFeed(history, store, activity.getCacheDir(), round, previous, older, feedback,
                picks -> post(stop, () -> {
                    append(picks);
                    for (Pick pick : picks) pick.song.rememberIn(shown);
                    // Ignore cancelled batches and record partial lists if the listener leaves early.
                    mixes.edit().putStringSet(store + "_older", previous)
                            .putStringSet(store + "_last", new HashSet<>(shown)).apply();
                }));
        selectors.removeAllViews();
        addSegments(selectors, new int[]{Mix.GENRES.ordinal(), Mix.ARTISTS.ordinal(), Mix.DISCOVERY.ordinal()},
                new String[]{label("tab_genres"), label("tab_artists"), label("tab_discovery")},
                feed.mix.ordinal(), target -> {
                    if (feed.mix.ordinal() == target) return;
                    int distance = Math.floorMod(target - next, Mix.values().length);
                    showMix(next + distance, beginLoad());
                });
        LinearLayout heading = new LinearLayout(activity);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = sectionHeader(label("mix_" + feed.mix.name().toLowerCase(Locale.ROOT)));
        title.setPaddingRelative(dp(4), 0, dp(4), 0);
        heading.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(button(label("next_mix"), () -> showMix(next, beginLoad())));
        tracks.addView(heading);
        pending = 2;
        for (boolean related : new boolean[]{false, true}) {
            worker.execute(() -> {
                try {
                    if (!related) feed.fromHistory();
                    else if (feed.fromRelatedArtists(credential)) {
                        post(stop, () -> Toast.makeText(activity, label("discogs_failed"), Toast.LENGTH_LONG).show());
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    post(stop, () -> {
                        if (--pending != 0) return;
                        if (rows.isEmpty()) status.setText(label("no_matches"));
                        else status.setVisibility(View.GONE);
                    });
                }
            });
        }
    }

    private void addGenre(String genre, double share) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(32));
        row.addView(line(genre, 15, primary), new LinearLayout.LayoutParams(0, -2, 0.4f));
        LinearLayout bar = new LinearLayout(activity);
        bar.setBackground(round(cardFill, 3));
        bar.setWeightSum(1);
        View fill = new View(activity);
        fill.setBackground(round(accent, 3));
        bar.addView(fill, new LinearLayout.LayoutParams(0, -1, (float) share));
        row.addView(bar, new LinearLayout.LayoutParams(0, dp(6), 0.6f));
        TextView percent = text(NumberFormat.getPercentInstance().format(share), 14, false, secondary);
        percent.setGravity(Gravity.END);
        percent.setMinWidth(dp(54));
        row.addView(percent);
        profile.addView(row);
    }

    private void play(Song selected) {
        List<String> ids = new ArrayList<>();
        for (SongRow row : rows) {
            if (row.song == selected || (!ids.isEmpty() && feedback.rating(row.song) >= 0)) ids.add(row.song.id);
        }
        playIds(ids);
    }

    private void confirmReset() {
        prompt = new AlertDialog.Builder(activity).setTitle(label("reset_ratings")).setMessage(label("reset_message"))
                .setOnDismissListener(ignored -> prompt = null)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(label("reset"), (d, i) -> {
                    mixes.edit().remove(store + "_feedback").apply();
                    feedback = new RecommendationFeedback("");
                    resetRatings.setVisibility(View.GONE);
                    if (!history.isEmpty()) showMix(round, beginLoad());
                }).show();
    }

    private final class SongRow {
        final Song song;
        final LinearLayout row = new LinearLayout(activity);
        final TrackView target = new TrackView();
        final ImageButton like = iconButton("thumb_up_unfilled", label("like"), () -> rate(1));
        final ImageButton dislike = iconButton("thumb_down_unfilled", label("dislike"), () -> rate(-1));

        SongRow(Pick pick) {
            song = pick.song;
            row.setGravity(Gravity.CENTER_VERTICAL);
            target.bind(song.id, song.title, song.artist, reason(pick), song.artwork);
            target.setBackground(ripple(null));
            target.setFocusable(true);
            target.setOnClickListener(v -> play(song));
            row.addView(target, new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(like);
            row.addView(dislike);
            updateRating();
        }

        private void rate(int value) {
            feedback.rate(song, feedback.rating(song) == value ? 0 : value);
            mixes.edit().putString(store + "_feedback", feedback.encode()).apply();
            resetRatings.setVisibility(feedback.isEmpty() ? View.GONE : View.VISIBLE);
            updateRating();
        }

        private void updateRating() {
            int rating = feedback.rating(song);
            target.setAlpha(rating < 0 ? 0.55f : 1f);
            setVote(like, "thumb_up", "like", rating > 0);
            setVote(dislike, "thumb_down", "dislike", rating < 0);
        }

        private void setVote(ImageButton button, String image, String description, boolean selected) {
            button.setSelected(selected);
            button.setImageResource(icon(image + (selected ? "_filled" : "_unfilled")));
            button.setImageTintList(ColorStateList.valueOf(selected ? accent : secondary));
            button.setContentDescription(label(description) + " " + song.title);
        }
    }

    private void append(List<Pick> picks) {
        for (Pick pick : picks) {
            SongRow row = new SongRow(pick);
            rows.add(row);
            tracks.addView(row.row);
            if (pick.relation != null && !pick.relation.album.isEmpty()) {
                TextView link = text("Data provided by Discogs.", 13, false, accent);
                link.setMinimumHeight(dp(48));
                link.setGravity(Gravity.CENTER_VERTICAL);
                link.setOnClickListener(view -> open(pick.relation.url));
                tracks.addView(link);
            }
            tracks.addView(separator(), new LinearLayout.LayoutParams(-1, 1));
        }
    }

    private String reason(Pick pick) {
        if (pick.genre) return label("genre", pick.seed);
        if (pick.relation == null) return label(pick.likedArtist ? "liked_artist" : "artist", pick.seed);
        if (!pick.relation.album.isEmpty()) return label("credit", pick.seed, pick.relation.reason);
        String reason = pick.relation.reason;
        if (reason.equals("member of band") || reason.equals("subgroup")
                || reason.equals("collaboration") || reason.endsWith("supporting musician")) {
            return label("related", pick.seed);
        }
        return label("tags", pick.seed, reason);
    }

    private void configureDiscogs() {
        if (!token.isEmpty()) {
            token = "";
            discogs.setText(label("connect"));
            refresh();
            return;
        }
        EditText input = new EditText(activity);
        input.setHint(label("token"));
        input.setSingleLine();
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        prompt = new AlertDialog.Builder(activity).setTitle("Discogs").setMessage(label("session"))
                .setOnDismissListener(ignored -> prompt = null)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, i) -> {
                    token = input.getText().toString().trim();
                    if (token.isEmpty()) return;
                    discogs.setText(label("disconnect"));
                    refresh();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(label("get_token"), (d, i) -> open("https://www.discogs.com/settings/developers"))
                .show();
    }

    private void open(String url) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(activity, url, Toast.LENGTH_LONG).show();
        }
    }
}
