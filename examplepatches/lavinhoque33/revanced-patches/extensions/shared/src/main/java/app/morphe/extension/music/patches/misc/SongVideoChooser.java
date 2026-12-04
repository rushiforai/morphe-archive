/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.shared.utils.BaseThemeUtils.getAppForegroundColor;
import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Pair;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Track;
import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Asks which of several versions of a track is the one to switch to: an official video and an official audio, or
 * the same song on an album and on a compilation.
 */
final class SongVideoChooser {
    private static final long POLL_MILLISECONDS = 500;
    private static final long MAX_WAIT_MILLISECONDS = 120_000;
    private static final long WAIT_FOR_DISMISS_MILLISECONDS = 2_000;
    private static final int DETAIL_ALPHA = 0xB3;

    private SongVideoChooser() {
    }

    /**
     * Shows the versions and waits for the answer, so it must not run on the main thread.
     *
     * @param context      The screen to show the question on, or the one the app shows now when it is not a screen.
     * @param toVideo      If the music video is the one asked for, otherwise the song.
     * @param stillCurrent Whether the track still plays: the question goes away when it does not.
     * @return The version chosen, or null when the user dismissed the question or nothing could be shown.
     */
    @Nullable
    static Track choose(Context context, Track current, List<Track> versions, boolean toVideo,
                        BooleanSupplier stillCurrent) throws InterruptedException {
        Activity activity = context instanceof Activity screen ? screen : Utils.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Track> chosen = new AtomicReference<>();
        AtomicReference<Dialog> shown = new AtomicReference<>();
        Utils.runOnMainThread(() -> show(activity, current, versions, toVideo, chosen, shown, finished));

        long deadline = SystemClock.uptimeMillis() + MAX_WAIT_MILLISECONDS;
        while (!finished.await(POLL_MILLISECONDS, TimeUnit.MILLISECONDS)) {
            if (stillCurrent.getAsBoolean() && SystemClock.uptimeMillis() < deadline) continue;

            Utils.runOnMainThread(() -> dismiss(shown));
            finished.await(WAIT_FOR_DISMISS_MILLISECONDS, TimeUnit.MILLISECONDS);
            break;
        }
        return chosen.get();
    }

    private static void show(Activity activity, Track current, List<Track> versions, boolean toVideo,
                             AtomicReference<Track> chosen, AtomicReference<Dialog> shown,
                             CountDownLatch finished) {
        try {
            Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                    activity,
                    str(toVideo
                            ? "morphe_music_audio_video_switch_choose_video_title"
                            : "morphe_music_audio_video_switch_choose_song_title"),
                    null,
                    null,
                    null,
                    null,
                    () -> {
                    },
                    null,
                    null,
                    false
            );
            Dialog dialog = dialogPair.first;
            LinearLayout layout = dialogPair.second;

            ListView list = new ListView(activity);
            list.setDividerHeight(0);
            list.setAdapter(new VersionsAdapter(activity, versions));
            list.setOnItemClickListener((parent, view, position, id) -> {
                chosen.set(versions.get(position));
                dialog.dismiss();
            });

            // After the title, before the buttons.
            layout.addView(messageView(activity, current, versions.size() == 1), 1);
            layout.addView(list, layout.getChildCount() - 1,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

            dialog.setOnDismissListener(ignored -> finished.countDown());
            shown.set(dialog);
            // The glass panel when glass menus are on, otherwise the dialog keeps its solid fill.
            if (GlassMenusPatch.isPatchIncluded()) GlassMenusPatch.onSlideDialog(dialog, layout, activity);
            dialog.show();
        } catch (Exception ex) {
            Logger.printException(() -> "Could not show the version chooser", ex);
            finished.countDown();
        }
    }

    private static void dismiss(AtomicReference<Dialog> shown) {
        Dialog dialog = shown.get();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    private static TextView messageView(Context context, Track current, boolean unsure) {
        TextView message = new TextView(context);
        message.setText(str(unsure
                ? "morphe_music_audio_video_switch_confirm_message"
                : "morphe_music_audio_video_switch_choose_message", current.title()));
        message.setTextSize(14);
        message.setTextColor(getAppForegroundColor());
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, 0, 0, Dim.dp12);
        return message;
    }

    /** The artists, what the listing says after them (album or views) and the length of each version. */
    static String detailLine(Track version) {
        StringBuilder detail = new StringBuilder(TextUtils.join(", ", version.artists()));
        if (!version.detail().isEmpty()) {
            if (detail.length() > 0) detail.append(" \u2022 ");
            detail.append(version.detail());
        }
        if (version.seconds() > 0) {
            if (detail.length() > 0) detail.append(" \u2022 ");
            detail.append(length(version.seconds()));
        }
        return detail.toString();
    }

    private static String length(int seconds) {
        int hours = seconds / 3600;
        int minutes = seconds % 3600 / 60;
        return hours > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60)
                : String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
    }

    private static final class VersionsAdapter extends BaseAdapter {
        private final Context context;
        private final List<Track> versions;

        VersionsAdapter(Context context, List<Track> versions) {
            this.context = context;
            this.versions = versions;
        }

        @Override
        public int getCount() {
            return versions.size();
        }

        @Override
        public Track getItem(int position) {
            return versions.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, @Nullable View convertView, ViewGroup parent) {
            Track version = versions.get(position);

            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(Dim.dp8, Dim.dp10, Dim.dp8, Dim.dp10);
            row.addView(line(version.title(), 16, getAppForegroundColor(), Typeface.DEFAULT_BOLD));
            row.addView(line(detailLine(version), 13,
                    (getAppForegroundColor() & 0x00FFFFFF) | (DETAIL_ALPHA << 24), Typeface.DEFAULT));
            return row;
        }

        private TextView line(String text, int size, int color, Typeface typeface) {
            TextView view = new TextView(context);
            view.setText(text);
            view.setTextSize(size);
            view.setTextColor(color);
            view.setTypeface(typeface);
            view.setSingleLine(false);
            view.setMaxLines(2);
            view.setEllipsize(TextUtils.TruncateAt.END);
            view.setBackgroundColor(Color.TRANSPARENT);
            return view;
        }
    }
}
