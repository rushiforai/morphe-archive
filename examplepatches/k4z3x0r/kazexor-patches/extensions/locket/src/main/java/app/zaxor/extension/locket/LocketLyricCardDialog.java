/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import app.zaxor.aurora.AuroraI18n;
import java.io.IOException;
import java.util.function.Consumer;

/** Plays a document selected by the user and captures the visible lyric as a still image caption. */
final class LocketLyricCardDialog {
    private final Activity activity;
    private final Bitmap source;
    private final Consumer<LocketStudioEffects.Caption> onApply;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::updatePosition;
    private MediaPlayer player;
    private boolean ready;
    private boolean seeking;
    private boolean dragging;
    private boolean released;
    private LocketLyricTimeline timeline = LocketLyricTimeline.parse("");
    private AlertDialog dialog;
    private EditText input;
    private TextView line;
    private SeekBar seek;
    private Button play;

    private LocketLyricCardDialog(Activity activity, Bitmap source, Consumer<LocketStudioEffects.Caption> onApply) {
        this.activity = activity;
        this.source = source;
        this.onApply = onApply;
    }

    static AlertDialog show(Activity activity, Uri audio, Bitmap source, Consumer<LocketStudioEffects.Caption> onApply) {
        return new LocketLyricCardDialog(activity, source, onApply).open(audio);
    }

    private AlertDialog open(Uri audio) {
        LinearLayout fields = new LinearLayout(activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        input = new EditText(activity);
        input.setHint(AuroraI18n.localize("Paste timed lyrics, for example [00:12.50] Your line",
                "Dán lời có mốc, ví dụ [00:12.50] Dòng của bạn"));
        input.setMaxLines(5);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(LocketLyricTimeline.MAX_INPUT)});
        input.setSaveEnabled(false);
        fields.addView(input);
        seek = new SeekBar(activity);
        seek.setEnabled(false);
        seek.setContentDescription(AuroraI18n.localize("Track position", "Vị trí trong bài"));
        fields.addView(seek);
        play = new Button(activity);
        play.setText(AuroraI18n.localize("Play", "Phát"));
        play.setEnabled(false);
        fields.addView(play);
        line = new TextView(activity);
        line.setText(AuroraI18n.localize("Loading audio…", "Đang đọc âm thanh…"));
        fields.addView(line);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(fields);
        dialog = new AlertDialog.Builder(activity)
                .setTitle(AuroraI18n.localize("Timed lyrics card", "Thẻ lời nhạc theo mốc"))
                .setView(scroll).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Use current line", "Dùng dòng hiện tại"), null).show();
        dialog.setOnDismissListener(d -> release());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> applyCurrentLine());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                try {
                    timeline = LocketLyricTimeline.parse(s.toString());
                    input.setError(null);
                } catch (IllegalArgumentException invalid) {
                    timeline = LocketLyricTimeline.parse("");
                    input.setError(AuroraI18n.localize("Too many time markers", "Có quá nhiều mốc thời gian"));
                }
                if (ready) displayLine(seek.getProgress());
            }
        });
        play.setOnClickListener(v -> togglePlayback());
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                seekPlayer(bar.getProgress());
            }
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) {
                if (!user || !ready) return;
                displayLine(value);
                if (!dragging) seekPlayer(value);
            }
        });
        prepare(audio);
        return dialog;
    }

    private void prepare(Uri audio) {
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setOnPreparedListener(p -> {
                if (released) return;
                int duration = p.getDuration();
                if (duration <= 0) { failPlayback(); return; }
                ready = true;
                seek.setMax(duration);
                seek.setEnabled(true);
                play.setEnabled(true);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                updatePosition();
            });
            player.setOnSeekCompleteListener(p -> {
                seeking = false;
                updatePosition();
            });
            player.setOnCompletionListener(p -> updatePosition());
            player.setOnErrorListener((p, what, extra) -> { failPlayback(); return true; });
            player.setDataSource(activity, audio);
            player.prepareAsync();
        } catch (IOException | RuntimeException unavailable) {
            failPlayback();
        }
    }

    private void seekPlayer(int position) {
        if (!ready || !active()) return;
        try {
            seeking = true;
            player.seekTo(position);
        } catch (RuntimeException unavailable) {
            failPlayback();
        }
    }

    private void togglePlayback() {
        if (!ready || !active()) return;
        try {
            if (player.isPlaying()) player.pause();
            else player.start();
            updatePosition();
        } catch (RuntimeException unavailable) {
            failPlayback();
        }
    }

    private void updatePosition() {
        main.removeCallbacks(tick);
        if (!ready || !active()) return;
        try {
            if (!dragging && !seeking) seek.setProgress(player.getCurrentPosition());
            displayLine(seek.getProgress());
            boolean playing = player.isPlaying();
            play.setText(playing ? AuroraI18n.localize("Pause", "Tạm dừng") : AuroraI18n.localize("Play", "Phát"));
            main.postDelayed(tick, playing ? 100L : 350L);
        } catch (RuntimeException unavailable) {
            failPlayback();
        }
    }

    private boolean active() {
        if (!LocketSettings.isActive(LocketPatchFeature.GALLERY_IMPORT) || activity.isFinishing() || activity.isDestroyed()) {
            if (dialog.isShowing()) dialog.dismiss();
            return false;
        }
        return !released;
    }

    private void displayLine(int position) {
        String lyric = timeline.at(position);
        line.setText(lyric.isEmpty() ? AuroraI18n.localize("No lyric at this position", "Chưa có lời ở vị trí này") : lyric);
    }

    private void applyCurrentLine() {
        if (!ready || !active()) return;
        // Match the exact line the UI showed, including while the thumb is being moved.
        String lyric = timeline.at(seek.getProgress());
        LocketStudioEffects.Caption caption = LocketStudioEffects.Caption.compose(source, lyric, true);
        if (caption == null) {
            input.setError(AuroraI18n.localize("Choose a timed line that fits the card", "Chọn dòng có mốc vừa với thẻ ảnh"));
            return;
        }
        dialog.dismiss();
        onApply.accept(caption);
    }

    private void failPlayback() {
        release();
        seek.setEnabled(false);
        play.setEnabled(false);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        line.setText(AuroraI18n.localize("Could not play that audio", "Không phát được tệp âm thanh này"));
    }

    private void release() {
        if (released) return;
        released = true;
        ready = false;
        main.removeCallbacks(tick);
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
