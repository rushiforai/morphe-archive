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
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Utils;

/**
 * The page that makes or changes a smart mix. Every condition is one row: a tap steps through its choices, or opens a
 * list for the artists and the downloaded lists. The count under the name follows every change.
 */
final class MixRuleEditor {
    /** Song lengths: from, to; 0 leaves that end open. */
    private static final long[][] LENGTHS = {{0, 0}, {0, 180_000}, {180_000, 300_000}, {300_000, 0}};
    private static final int[] ADDED_DAYS = {0, 7, 30, 90};
    /** Play counts: at least, at most; -1 leaves the top open. */
    private static final int[][] PLAYS = {{0, -1}, {0, 0}, {1, -1}, {3, -1}, {10, -1}};
    private static final int[] NOT_PLAYED_DAYS = {0, 7, 30, 90};
    /** Sizes: songs, minutes; a size in minutes takes as many songs as fit. */
    private static final int[][] SIZES = {{25, 0}, {50, 0}, {100, 0}, {100, 60}, {100, 120}, {100, 180}};

    private final Activity activity;
    private final MixLibrary.Snapshot library;
    private final Dialog dialog;
    private final LinearLayout rows;
    private final TextView matches;
    private final EditText name;
    private MixRule rule;

    private MixRuleEditor(Activity activity, MixLibrary.Snapshot library, MixRule rule, Consumer<MixRule> onSave,
                          @Nullable Runnable onDelete) {
        this.activity = activity;
        this.library = library;
        this.rule = rule;
        dialog = MixViews.dialog(activity);
        matches = new TextView(activity);
        rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);

        LinearLayout page = MixViews.page(activity);
        Button save = CustomDialog.createButton(activity, null, str("morphe_music_mixes_save"),
                () -> save(onSave), true, false);
        String title = str(onDelete == null ? "morphe_music_mixes_create" : "morphe_music_mixes_edit_title");
        page.addView(MixViews.header(activity, title, matches, dialog, save));

        name = CustomDialog.createEditText(activity);
        name.setSingleLine(true);
        name.setHint(str("morphe_music_mixes_name"));
        name.setText(rule.name());
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameParams.setMargins(Utils.dipToPixels(16), Utils.dipToPixels(4), Utils.dipToPixels(16),
                Utils.dipToPixels(12));
        page.addView(name, nameParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(rows);
        if (onDelete != null) {
            content.addView(MixViews.card(activity, str("morphe_music_mixes_delete"), "", "", () -> {
                dialog.dismiss();
                onDelete.run();
            }, null));
        }
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        render();
        MixViews.show(dialog, page);
    }

    /**
     * @param onSave   Gets the mix when the user saves it.
     * @param onDelete Deletes the mix, or null for a new mix, which has nothing to delete.
     */
    static void show(Activity activity, MixLibrary.Snapshot library, MixRule rule, Consumer<MixRule> onSave,
                     @Nullable Runnable onDelete) {
        new MixRuleEditor(activity, library, rule, onSave, onDelete);
    }

    private void save(Consumer<MixRule> onSave) {
        String entered = name.getText().toString().trim();
        if (entered.isEmpty()) {
            Utils.showToastShort(str("morphe_music_mixes_name_missing"));
            return;
        }
        dialog.dismiss();
        onSave.accept(rule.withName(entered));
    }

    private void render() {
        rows.removeAllViews();
        boolean history = MixHistory.enabled();
        matches.setText(rule.needsHistory() && !history ? str("morphe_music_mixes_needs_history")
                : str("morphe_music_mixes_matches", MixViews.songsText(
                        rule.matches(library.songs(), library.plays(), System.currentTimeMillis()).size())));

        option("morphe_music_mixes_rule_artists", chosen(rule.artists().size()), this::pickArtists);
        option("morphe_music_mixes_rule_lists", chosen(rule.lists().size()), this::pickLists);

        int length = indexOf(LENGTHS, rule.minDurationMs(), rule.maxDurationMs());
        option("morphe_music_mixes_rule_length", str("morphe_music_mixes_rule_length_" + length), () -> {
            long[] next = LENGTHS[(length + 1) % LENGTHS.length];
            change(rule.withLength(next[0], next[1]));
        });

        int added = indexOf(ADDED_DAYS, rule.addedWithinDays());
        option("morphe_music_mixes_rule_added", daysText("morphe_music_mixes_rule_added_days", ADDED_DAYS[added]),
                () -> change(rule.withAddedWithinDays(ADDED_DAYS[(added + 1) % ADDED_DAYS.length])));

        int plays = indexOf(PLAYS, rule.minPlays(), rule.maxPlays());
        option("morphe_music_mixes_rule_plays", playsText(PLAYS[plays]), () -> {
            int[] next = PLAYS[(plays + 1) % PLAYS.length];
            change(rule.withPlays(next[0], next[1]));
        });

        int rested = indexOf(NOT_PLAYED_DAYS, rule.notPlayedDays());
        option("morphe_music_mixes_rule_rested",
                daysText("morphe_music_mixes_rule_rested_days", NOT_PLAYED_DAYS[rested]),
                () -> change(rule.withNotPlayedDays(NOT_PLAYED_DAYS[(rested + 1) % NOT_PLAYED_DAYS.length])));

        MixRule.Order[] orders = MixRule.Order.values();
        option("morphe_music_mixes_rule_order", str("morphe_music_mixes_rule_order_" + rule.order().ordinal()),
                () -> change(rule.withOrder(orders[(rule.order().ordinal() + 1) % orders.length])));

        int size = indexOf(SIZES, rule.limitSongs(), rule.limitMinutes());
        option("morphe_music_mixes_rule_size", SIZES[size][1] > 0 ? MixViews.lengthText(SIZES[size][1])
                : MixViews.songsText(SIZES[size][0]), () -> {
            int[] next = SIZES[(size + 1) % SIZES.length];
            change(rule.withSize(next[0], next[1]));
        });
    }

    private void option(String label, String value, Runnable onClick) {
        rows.addView(MixViews.card(activity, str(label), "", value, onClick, null));
    }

    private void change(MixRule changed) {
        rule = changed;
        render();
    }

    private static String chosen(int count) {
        return count == 0 ? str("morphe_music_mixes_rule_any") : str("morphe_music_mixes_rule_chosen", count);
    }

    private static String daysText(String key, int days) {
        return days == 0 ? str("morphe_music_mixes_rule_any") : str(key, days);
    }

    private static String playsText(int[] plays) {
        if (plays[1] == 0) return str("morphe_music_mixes_rule_plays_never");
        return plays[0] == 0 ? str("morphe_music_mixes_rule_any") : str("morphe_music_mixes_rule_plays_min", plays[0]);
    }

    private void pickArtists() {
        List<MixPicker.Entry> entries = new ArrayList<>();
        for (MixEngine.Artist artist : MixEngine.artists(library.songs())) {
            entries.add(new MixPicker.Entry(artist.key(), artist.name(), MixViews.songsText(artist.songs())));
        }
        MixPicker.chooseMany(activity, str("morphe_music_mixes_rule_artists"), entries,
                new HashSet<>(rule.artists()), marked -> change(rule.withArtists(new ArrayList<>(marked))));
    }

    private void pickLists() {
        List<MixPicker.Entry> entries = new ArrayList<>();
        for (Map.Entry<String, String> list : library.lists().entrySet()) {
            entries.add(new MixPicker.Entry(list.getKey(), list.getValue(), ""));
        }
        Set<String> known = new HashSet<>(rule.lists());
        known.retainAll(library.lists().keySet());
        MixPicker.chooseMany(activity, str("morphe_music_mixes_rule_lists"), entries, known,
                marked -> change(rule.withLists(new ArrayList<>(marked))));
    }

    private static int indexOf(int[] values, int value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) return i;
        }
        return 0;
    }

    private static int indexOf(int[][] pairs, int first, int second) {
        for (int i = 0; i < pairs.length; i++) {
            if (pairs[i][0] == first && pairs[i][1] == second) return i;
        }
        return 0;
    }

    private static int indexOf(long[][] pairs, long first, long second) {
        for (int i = 0; i < pairs.length; i++) {
            if (pairs[i][0] == first && pairs[i][1] == second) return i;
        }
        return 0;
    }
}
