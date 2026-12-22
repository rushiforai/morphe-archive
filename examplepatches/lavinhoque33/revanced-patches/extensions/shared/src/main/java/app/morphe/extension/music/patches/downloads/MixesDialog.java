/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The page of the offline mixes, opened by their row of the Downloads view: the offline radio of a song, the mixes
 * that are always there, the smart mixes the user saved, and the listening history some of them need. A tap makes
 * the mix anew from the downloads and plays it as a queue; nothing is downloaded and the network is not asked. Back
 * returns to the Downloads view.
 */
final class MixesDialog {
    private static final int[] TRIP_MINUTES = {30, 45, 60, 90, 120, 180, 240};

    private final Activity activity;
    private final Dialog dialog;
    private final LinearLayout cards;
    private final TextView count;
    private final Random random = new Random();
    private MixLibrary.Snapshot library;
    /** The song that plays, when it is a download: the radio of it is one tap away. */
    @Nullable private Song playing;

    private MixesDialog(Activity activity, MixLibrary.Snapshot library, @Nullable Song playing) {
        this.activity = activity;
        this.library = library;
        this.playing = playing;
        dialog = MixViews.dialog(activity);
        count = new TextView(activity);
        cards = new LinearLayout(activity);
        cards.setOrientation(LinearLayout.VERTICAL);
        cards.setPadding(0, Utils.dipToPixels(4), 0, Utils.dipToPixels(24));

        LinearLayout page = MixViews.page(activity);
        page.addView(MixViews.header(activity, str("morphe_music_mixes_title"), count, dialog, null));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(cards);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
        MixViews.show(dialog, page);
    }

    /** Reads the downloads, then shows the page. From any thread. */
    static void show() {
        load(null);
    }

    private static void load(@Nullable MixesDialog shown) {
        String current = VideoInformation.getVideoId();
        Utils.runOnBackgroundThread(() -> {
            try {
                MixLibrary.Snapshot library = MixLibrary.load();
                // Right after a launch no song has started yet: the app's restored queue still knows the song.
                String song = current.isEmpty() ? AppQueue.playingSong() : current;
                Song playing = song.isEmpty() ? null : library.song(OfflineReplay.canonicalCopyId(song));
                Utils.runOnMainThread(() -> {
                    if (shown != null) {
                        shown.library = library;
                        shown.playing = playing;
                        shown.render();
                        return;
                    }
                    Activity activity = Utils.getActivity();
                    if (activity == null || activity.isFinishing()) {
                        Logger.printDebug(() -> "MixesDialog: no activity to show the mixes in");
                        return;
                    }
                    new MixesDialog(activity, library, playing);
                });
            } catch (Exception ex) {
                Logger.printException(() -> "MixesDialog: could not read the downloads", ex);
            }
        });
    }

    private void render() {
        cards.removeAllViews();
        List<Song> songs = library.songs();
        Map<String, Play> plays = library.plays();
        boolean history = MixHistory.enabled();
        long now = System.currentTimeMillis();
        count.setText(MixViews.songsText(songs.size()));

        Song current = playing;
        if (current != null) {
            card("morphe_music_mixes_radio_current", current.title(), "", () -> radio(current));
        }
        card("morphe_music_mixes_radio", str("morphe_music_mixes_radio_summary"), "", this::pickRadioSong);

        List<Song> fresh = MixEngine.fresh(songs, plays, now);
        String freshSummary = history ? "morphe_music_mixes_fresh_summary" : "morphe_music_mixes_fresh_summary_all";
        card("morphe_music_mixes_fresh", str(freshSummary), MixViews.songsText(fresh.size()),
                () -> play("morphe_music_mixes_fresh",
                        () -> MixEngine.rotation(fresh, random, MixEngine.DEFAULT_SONGS)));

        List<Song> never = MixEngine.neverPlayed(songs, plays);
        historyCard("morphe_music_mixes_never", "morphe_music_mixes_never_summary", never.size(),
                () -> MixEngine.rotation(never, random, MixEngine.DEFAULT_SONGS));
        historyCard("morphe_music_mixes_forgotten", "morphe_music_mixes_forgotten_summary",
                MixEngine.forgotten(songs, plays, now).size(),
                () -> MixEngine.forgottenMix(songs, plays, now, random, MixEngine.DEFAULT_SONGS));

        card("morphe_music_mixes_artist", str("morphe_music_mixes_artist_summary"), "", this::pickArtist);
        List<List<String>> albums = library.albums();
        if (!albums.isEmpty()) {
            card("morphe_music_mixes_albums", str("morphe_music_mixes_albums_summary"),
                    str("morphe_music_mixes_albums_count", albums.size()),
                    () -> play("morphe_music_mixes_albums",
                            () -> MixEngine.albumShuffle(albums, random, MixEngine.DEFAULT_SONGS)));
        }
        card("morphe_music_mixes_trip", str("morphe_music_mixes_trip_summary"), "", this::pickTrip);

        cards.addView(MixViews.section(activity, str("morphe_music_mixes_custom")));
        List<MixRule> rules = MixLibrary.rules();
        for (MixRule rule : rules) {
            boolean waits = rule.needsHistory() && !history;
            String summary = waits ? str("morphe_music_mixes_needs_history")
                    : MixViews.songsText(rule.matches(songs, plays, now).size());
            cards.addView(MixViews.card(activity, rule.name(), summary, str("morphe_music_mixes_edit"), () -> {
                if (waits) askHistory();
                else start(rule.name(), rule.build(songs, plays, System.currentTimeMillis(), random));
            }, () -> edit(rule, rules)));
        }
        card("morphe_music_mixes_create", str("morphe_music_mixes_create_summary"), "+",
                () -> edit(MixRule.create(Long.toString(System.currentTimeMillis(), 36)), rules));

        cards.addView(MixViews.section(activity, str("morphe_music_mixes_history")));
        if (!MixHistory.knowsIncognito()) {
            card("morphe_music_mixes_history", str("morphe_music_mixes_history_unavailable"), "", null);
        } else if (history) {
            card("morphe_music_mixes_history", str("morphe_music_mixes_history_on", plays.size()),
                    str("morphe_music_mixes_on"), () -> setHistory(false));
        } else {
            card("morphe_music_mixes_history", str("morphe_music_mixes_history_off"),
                    str("morphe_music_mixes_off"), this::askHistory);
        }
        // What was counted stays when the history is turned off, so it can be cleared then too.
        if (library.storedPlays() > 0) card("morphe_music_mixes_history_clear", "", "", this::confirmClear);
    }

    private void card(String titleKey, String summary, String trailing, @Nullable Runnable onClick) {
        cards.addView(MixViews.card(activity, str(titleKey), summary, trailing, onClick, null));
    }

    /** A mix that is made from the plays the history counted: it asks for the history while that is off. */
    private void historyCard(String titleKey, String summaryKey, int songs, Supplier<List<String>> mix) {
        if (MixHistory.enabled()) {
            card(titleKey, str(summaryKey), MixViews.songsText(songs), () -> play(titleKey, mix));
        } else {
            card(titleKey, str("morphe_music_mixes_needs_history"), "", this::askHistory);
        }
    }

    private void play(String titleKey, Supplier<List<String>> mix) {
        start(str(titleKey), mix.get());
    }

    private void start(String title, List<String> order) {
        if (MixLibrary.play(title, order)) dialog.dismiss();
    }

    private void radio(Song seed) {
        start(str("morphe_music_mixes_radio_of", seed.title()),
                MixEngine.radio(library.songs(), seed.id(), random, MixEngine.DEFAULT_SONGS));
    }

    private void pickRadioSong() {
        List<MixPicker.Entry> entries = new ArrayList<>(library.songs().size());
        for (Song song : library.songs()) {
            entries.add(new MixPicker.Entry(song.id(), song.title(),
                    OfflineLibraryLogic.songSubtitle(song.artist(), song.durationMs())));
        }
        MixPicker.choose(activity, str("morphe_music_mixes_radio_pick"), entries, entry -> {
            Song seed = library.song(entry.id());
            if (seed != null) radio(seed);
        });
    }

    private void pickArtist() {
        List<MixPicker.Entry> entries = new ArrayList<>();
        for (MixEngine.Artist artist : MixEngine.artists(library.songs())) {
            entries.add(new MixPicker.Entry(artist.key(), artist.name(), MixViews.songsText(artist.songs())));
        }
        MixPicker.choose(activity, str("morphe_music_mixes_artist"), entries, entry -> start(entry.title(),
                MixEngine.rediscover(library.songs(), entry.id(), library.plays(), random, MixEngine.DEFAULT_SONGS)));
    }

    private void pickTrip() {
        List<MixPicker.Entry> entries = new ArrayList<>(TRIP_MINUTES.length);
        for (int minutes : TRIP_MINUTES) {
            entries.add(new MixPicker.Entry(Integer.toString(minutes), MixViews.lengthText(minutes), ""));
        }
        MixPicker.choose(activity, str("morphe_music_mixes_trip_pick"), entries, entry -> start(
                str("morphe_music_mixes_trip") + " \u00B7 " + entry.title(),
                MixEngine.roadTrip(library.songs(), Integer.parseInt(entry.id()) * 60_000L, random)));
    }

    private void edit(MixRule rule, List<MixRule> rules) {
        boolean saved = rules.contains(rule);
        MixRuleEditor.show(activity, library, rule, changed -> {
            List<MixRule> updated = new ArrayList<>(rules);
            int index = updated.indexOf(rule);
            if (index < 0) updated.add(changed);
            else updated.set(index, changed);
            MixLibrary.saveRules(updated);
            render();
        }, saved ? () -> {
            List<MixRule> updated = new ArrayList<>(rules);
            updated.remove(rule);
            MixLibrary.saveRules(updated);
            render();
        } : null);
    }

    private void askHistory() {
        if (!MixHistory.knowsIncognito()) {
            Utils.showToastShort(str("morphe_music_mixes_history_unavailable"));
            return;
        }
        CustomDialog.create(activity, str("morphe_music_mixes_history"), str("morphe_music_mixes_history_ask"), null,
                str("morphe_music_mixes_history_turn_on"), () -> setHistory(true), () -> {}, null, null,
                true).first.show();
    }

    private void setHistory(boolean on) {
        Settings.MIX_HISTORY.save(on);
        load(this);
    }

    private void confirmClear() {
        CustomDialog.create(activity, str("morphe_music_mixes_history_clear"),
                str("morphe_music_mixes_history_clear_ask"), null, str("morphe_music_mixes_history_clear"), () -> {
                    MixHistory.clear();
                    load(this);
                }, () -> {}, null, null, true).first.show();
    }
}
