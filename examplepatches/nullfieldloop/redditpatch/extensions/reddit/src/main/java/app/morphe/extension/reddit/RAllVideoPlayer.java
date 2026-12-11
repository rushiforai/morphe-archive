/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

import java.util.Locale;

/**
 * Reddit-style video player: poster with a play button until started, tap to show/hide controls
 * (auto-hide while playing), centre play/pause, seek bar with times, mute and fullscreen buttons.
 * HLS (with audio) first, falling back to the MP4 stream. GIFs loop silently without a seek bar.
 * Never autoplays on its own; it starts when the user taps play or opens it full screen.
 */
final class RAllVideoPlayer extends FrameLayout {

    interface Listener {
        void onFullscreen(RAllVideoPlayer player);
        void onControlsVisible(boolean visible);
    }

    /** Shared across players, like Reddit's sticky mute. */
    private static boolean muted = false;

    private final VideoView video;
    private final ImageView poster;
    private final ProgressBar spinner;
    private final ImageView centerButton;
    private final LinearLayout bottomBar;
    private final SeekBar seek;
    private final TextView timeView;
    private final ImageView muteButton;
    private final ImageView fullscreenButton;
    private final String[] sources;
    private final boolean gif;
    private int sourceIndex;
    private MediaPlayer player;
    private boolean prepared;
    private boolean started;
    private boolean wantPlay;
    private int pendingSeekMs;
    private boolean controlsVisible = true;
    private boolean released;
    private Listener listener;

    private final Runnable hideControls = () -> setControlsVisible(false);
    private final Runnable progress = new Runnable() {
        @Override
        public void run() {
            if (released) return;
            if (prepared) {
                int pos = video.getCurrentPosition();
                int dur = video.getDuration();
                if (dur > 0 && !seekDragging) {
                    seek.setMax(dur);
                    seek.setProgress(pos);
                }
                timeView.setText(format(pos) + " / " + format(Math.max(dur, 0)));
            }
            postDelayed(this, 250);
        }
    };
    private boolean seekDragging;

    RAllVideoPlayer(Context ctx, String hlsUrl, String fallbackUrl, boolean isGif, boolean fullscreen,
                    RAllImageViewer.Loader loader, String posterUrl) {
        super(ctx);
        setBackgroundColor(Color.BLACK);
        gif = isGif;
        sources = new String[]{hlsUrl, fallbackUrl};
        sourceIndex = hlsUrl != null ? 0 : 1;

        video = new VideoView(ctx);
        addView(video, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
            Gravity.CENTER));

        poster = new ImageView(ctx);
        poster.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addView(poster, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (posterUrl != null && loader != null) loader.load(poster, posterUrl, getResources().getDisplayMetrics().widthPixels);

        spinner = new ProgressBar(ctx);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(Color.WHITE));
        spinner.setVisibility(GONE);
        addView(spinner, new LayoutParams(RAllUi.dp(ctx, 44), RAllUi.dp(ctx, 44), Gravity.CENTER));

        centerButton = RAllUi.icon(ctx, RAllUi.Icon.PLAY, Color.WHITE);
        int pad = RAllUi.dp(ctx, 16);
        centerButton.setPadding(pad, pad, pad, pad);
        centerButton.setBackground(RAllUi.ripple(RAllUi.circle(RAllUi.SCRIM)));
        centerButton.setOnClickListener(v -> togglePlay());
        addView(centerButton, new LayoutParams(RAllUi.dp(ctx, 64), RAllUi.dp(ctx, 64), Gravity.CENTER));

        bottomBar = new LinearLayout(ctx);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setPadding(RAllUi.dp(ctx, 12), RAllUi.dp(ctx, 16), RAllUi.dp(ctx, 4), RAllUi.dp(ctx, 4));
        bottomBar.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
            new int[]{Color.parseColor("#B3000000"), Color.TRANSPARENT}));
        timeView = RAllUi.text(ctx, 12, Color.WHITE, true);
        timeView.setText("0:00");
        bottomBar.addView(timeView);
        seek = new SeekBar(ctx);
        seek.setProgressTintList(ColorStateList.valueOf(Color.WHITE));
        seek.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        seek.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#66FFFFFF")));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) timeView.setText(format(p) + " / " + format(video.getDuration()));
            }

            @Override public void onStartTrackingTouch(SeekBar s) {
                seekDragging = true;
                removeCallbacks(hideControls);
            }

            @Override public void onStopTrackingTouch(SeekBar s) {
                seekDragging = false;
                if (prepared) video.seekTo(s.getProgress());
                scheduleHide();
            }
        });
        bottomBar.addView(seek, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        muteButton = RAllUi.iconButton(ctx, muted ? RAllUi.Icon.VOLUME_OFF : RAllUi.Icon.VOLUME_ON, Color.WHITE);
        muteButton.setOnClickListener(v -> {
            muted = !muted;
            applyVolume();
            scheduleHide();
        });
        bottomBar.addView(muteButton);
        fullscreenButton = RAllUi.iconButton(ctx, fullscreen ? RAllUi.Icon.FULLSCREEN_EXIT : RAllUi.Icon.FULLSCREEN,
            Color.WHITE);
        fullscreenButton.setOnClickListener(v -> {
            if (listener != null) listener.onFullscreen(this);
        });
        bottomBar.addView(fullscreenButton);
        addView(bottomBar, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM));
        if (gif) {
            seek.setVisibility(INVISIBLE);
            timeView.setVisibility(GONE);
            muteButton.setVisibility(GONE);
        }

        setOnClickListener(v -> {
            if (!started) togglePlay();
            else setControlsVisible(!controlsVisible);
        });

        video.setOnPreparedListener(mp -> {
            player = mp;
            prepared = true;
            mp.setLooping(gif);
            applyVolume();
            if (pendingSeekMs > 0) {
                video.seekTo(pendingSeekMs);
                pendingSeekMs = 0;
            }
            if (wantPlay) video.start();
            updatePlayIcon();
            spinner.setVisibility(GONE);
        });
        video.setOnInfoListener((mp, what, extra) -> {
            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) poster.setVisibility(GONE);
            else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) spinner.setVisibility(VISIBLE);
            else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) spinner.setVisibility(GONE);
            return false;
        });
        video.setOnCompletionListener(mp -> {
            if (!gif) {
                wantPlay = false;
                updatePlayIcon();
                setControlsVisible(true);
            }
        });
        video.setOnErrorListener((mp, what, extra) -> {
            if (sourceIndex == 0 && sources[1] != null) {
                sourceIndex = 1;
                pendingSeekMs = Math.max(pendingSeekMs, safePosition());
                prepared = false;
                video.setVideoURI(Uri.parse(sources[1]));
                return true;
            }
            spinner.setVisibility(GONE);
            timeView.setVisibility(VISIBLE);
            timeView.setText("Can't play this video here — use ↗ to open it in Reddit");
            return true;
        });
        updatePlayIcon();
        post(progress);
    }

    void setListener(Listener l) {
        listener = l;
    }

    /** Starts playback (loading the stream on first use), optionally from a position. */
    void play(int fromMs) {
        if (released) return;
        wantPlay = true;
        if (!started) {
            started = true;
            pendingSeekMs = fromMs;
            spinner.setVisibility(VISIBLE);
            video.setVideoURI(Uri.parse(sources[sourceIndex]));
        } else if (prepared) {
            if (fromMs > 0) video.seekTo(fromMs);
            video.start();
        }
        updatePlayIcon();
        scheduleHide();
    }

    void pause() {
        wantPlay = false;
        try {
            if (prepared) video.pause();
        } catch (Throwable ignored) {
        }
        updatePlayIcon();
        setControlsVisible(true);
    }

    boolean isPlaying() {
        return wantPlay;
    }

    int safePosition() {
        try {
            return prepared ? video.getCurrentPosition() : pendingSeekMs;
        } catch (Throwable t) {
            return 0;
        }
    }

    void release() {
        released = true;
        removeCallbacks(progress);
        removeCallbacks(hideControls);
        try {
            video.stopPlayback();
        } catch (Throwable ignored) {
        }
    }

    private void togglePlay() {
        if (wantPlay) pause();
        else play(0);
    }

    private void applyVolume() {
        RAllUi.setIcon(muteButton, muted ? RAllUi.Icon.VOLUME_OFF : RAllUi.Icon.VOLUME_ON, Color.WHITE);
        try {
            if (player != null) {
                float v = muted || gif ? 0f : 1f;
                player.setVolume(v, v);
            }
        } catch (Throwable ignored) {
        }
    }

    private void updatePlayIcon() {
        RAllUi.setIcon(centerButton, wantPlay ? RAllUi.Icon.PAUSE : RAllUi.Icon.PLAY, Color.WHITE);
    }

    private void scheduleHide() {
        removeCallbacks(hideControls);
        if (wantPlay) postDelayed(hideControls, 2500);
    }

    private void setControlsVisible(boolean visible) {
        controlsVisible = visible;
        float a = visible ? 1f : 0f;
        centerButton.animate().alpha(a).setDuration(150).start();
        bottomBar.animate().alpha(a).setDuration(150).start();
        centerButton.setEnabled(visible);
        if (listener != null) listener.onControlsVisible(visible);
        if (visible) scheduleHide();
    }

    private static String format(int ms) {
        int s = Math.max(0, ms / 1000);
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(progress);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!released) {
            removeCallbacks(progress);
            post(progress);
        }
    }

}
