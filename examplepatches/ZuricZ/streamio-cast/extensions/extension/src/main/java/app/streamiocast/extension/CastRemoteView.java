package app.streamiocast.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * The cast screen, laid out like Stremio's player: black, a top bar with back, title and the cast
 * icon (device list), "Casting to …" in the middle, skip back / play-pause / skip forward, and a
 * seek bar with times at the bottom. It uses Stremio's own icons (play, pause, skip_back,
 * skip_forward, chevron_back) and font when the app has them, and plain text otherwise.
 * Framework views only: the patched app has none of the libraries' layouts.
 */
final class CastRemoteView extends LinearLayout {
    /** Stremio's accent purple. */
    static final int ACCENT = 0xFF7B5BF5;
    static final int BACKGROUND = 0xFF0C0B11;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0x99FFFFFF;

    interface Listener {
        void onBack();

        void onDevices();

        void onPlayPause();

        void onSkip(long deltaMs);

        void onSeekTo(long positionMs);

        void onStopCasting();

        void onPlayOnPhone();

        void onUseStremioReceiver();
    }

    private final Listener listener;
    private final long skipMs;
    private final Typeface regular;
    private final Typeface bold;

    private final TextView title;
    private final ImageView castIcon;
    private final TextView castingTo;
    private final TextView status;
    private final ProgressBar spinner;
    private final ImageView playPause;
    private final TextView playPauseText;
    private final SeekBar seekBar;
    private final TextView position;
    private final TextView duration;
    private final TextView receiverButton;

    private boolean playing;
    private boolean dragging;
    /** Where the last drag seeked to, until the receiver reports a position near it; -1 for none. */
    private long pendingSeekMs = -1;
    private long pendingSeekSince;
    private long durationMs;

    CastRemoteView(Context context, long skipMs, Listener listener) {
        super(context);
        this.listener = listener;
        this.skipMs = skipMs;
        regular = font(context, "plusjakartasans_medium", Typeface.DEFAULT);
        bold = font(context, "plusjakartasans_bold", Typeface.DEFAULT_BOLD);
        setBackgroundColor(BACKGROUND);
        setFitsSystemWindows(true);
        setOrientation(VERTICAL);

        // Top bar: back, title, cast icon.
        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(8), dp(8), dp(8), dp(8));
        top.addView(iconButton("chevron_back", "‹", "Back", 48, v -> listener.onBack()));
        title = text(18, TEXT, bold);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(dp(8), 0, dp(8), 0);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        top.addView(iconButton("streamiocast_cast", "Cast", "Cast devices", 48, v -> listener.onDevices()));
        addView(top, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Middle: what plays where, then the transport controls.
        LinearLayout middle = new LinearLayout(context);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER_HORIZONTAL);
        castIcon = image("streamiocast_cast", ACCENT);
        middle.addView(castIcon, new LinearLayout.LayoutParams(dp(56), dp(56)));
        castingTo = text(16, TEXT, bold);
        castingTo.setGravity(Gravity.CENTER);
        castingTo.setPadding(dp(24), dp(12), dp(24), 0);
        middle.addView(castingTo);
        status = text(13, TEXT_DIM, regular);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(24), dp(4), dp(24), dp(20));
        middle.addView(status);

        LinearLayout transport = new LinearLayout(context);
        transport.setOrientation(LinearLayout.HORIZONTAL);
        transport.setGravity(Gravity.CENTER);
        transport.addView(skipButton("skip_back", -skipMs));
        FrameLayout center = new FrameLayout(context);
        playPause = image("pause", TEXT);
        int pad = dp(18);
        playPause.setPadding(pad, pad, pad, pad);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ACCENT);
        playPause.setBackground(circle);
        playPause.setContentDescription("Play or pause");
        playPause.setOnClickListener(v -> listener.onPlayPause());
        center.addView(playPause, new FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER));
        // Shown when Stremio has no play/pause icons.
        playPauseText = text(26, TEXT, bold);
        playPauseText.setGravity(Gravity.CENTER);
        playPauseText.setClickable(false);
        playPauseText.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        center.addView(playPauseText, new FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER));
        spinner = new ProgressBar(context);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(TEXT));
        spinner.setVisibility(GONE);
        center.addView(spinner, new FrameLayout.LayoutParams(dp(84), dp(84), Gravity.CENTER));
        LinearLayout.LayoutParams centerParams = new LinearLayout.LayoutParams(dp(88), dp(88));
        centerParams.leftMargin = dp(28);
        centerParams.rightMargin = dp(28);
        transport.addView(center, centerParams);
        transport.addView(skipButton("skip_forward", skipMs));
        middle.addView(transport);
        // Between the top and bottom bars, centred; scrolls instead of overlapping when short.
        ScrollView middleScroll = new ScrollView(context);
        middleScroll.setFillViewport(true);
        FrameLayout middleFrame = new FrameLayout(context);
        middleFrame.addView(middle, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        middleScroll.addView(middleFrame);
        addView(middleScroll, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        // Bottom: seek bar with times, then the casting actions.
        LinearLayout bottom = new LinearLayout(context);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(dp(16), 0, dp(16), dp(12));
        LinearLayout seekRow = new LinearLayout(context);
        seekRow.setOrientation(LinearLayout.HORIZONTAL);
        seekRow.setGravity(Gravity.CENTER_VERTICAL);
        position = text(13, TEXT, regular);
        seekRow.addView(position);
        seekBar = new SeekBar(context);
        seekBar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        seekBar.setThumbTintList(ColorStateList.valueOf(ACCENT));
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(0x40FFFFFF));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) position.setText(format(progress * 1000L));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                dragging = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                pendingSeekMs = bar.getProgress() * 1000L;
                pendingSeekSince = android.os.SystemClock.uptimeMillis();
                listener.onSeekTo(pendingSeekMs);
            }
        });
        seekRow.addView(seekBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        duration = text(13, TEXT, regular);
        seekRow.addView(duration);
        bottom.addView(seekRow);

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(0, dp(8), 0, 0);
        actions.addView(pill("Play on this phone", false, v -> listener.onPlayOnPhone()));
        View gap = new View(context);
        actions.addView(gap, new LinearLayout.LayoutParams(dp(12), 1));
        actions.addView(pill("Stop casting", true, v -> listener.onStopCasting()));
        bottom.addView(actions);
        receiverButton = text(13, ACCENT, regular);
        receiverButton.setText("Use Stremio's receiver again");
        receiverButton.setGravity(Gravity.CENTER);
        receiverButton.setMinHeight(dp(48));
        receiverButton.setOnClickListener(v -> listener.onUseStremioReceiver());
        receiverButton.setVisibility(GONE);
        bottom.addView(receiverButton);
        addView(bottom, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setProgress(0, 0);
        setPlaying(false);
        fitOrientation(context.getResources().getConfiguration());
    }

    @Override
    protected void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        fitOrientation(config);
    }

    /** Landscape is short: the big cast icon goes, so the controls keep clear of the seek bar. */
    private void fitOrientation(Configuration config) {
        castIcon.setVisibility(config.orientation == Configuration.ORIENTATION_LANDSCAPE ? GONE : VISIBLE);
    }

    void setTitle(String text) {
        title.setText(text);
    }

    /** @param device The Cast device, or null while none is connected. */
    void setDevice(String device) {
        castingTo.setText(device == null ? "Not casting" : "Casting to " + device);
        castIcon.setAlpha(device == null ? 0.4f : 1f);
    }

    void setStatus(String text) {
        status.setText(text);
    }

    void setPlaying(boolean playing) {
        this.playing = playing;
        setIcon(playPause, playing ? "pause" : "play", null);
        playPause.setContentDescription(playing ? "Pause" : "Play");
        playPauseText.setText(playPause.getDrawable() == null ? (playing ? "II" : "▶") : "");
    }

    void setBuffering(boolean buffering) {
        spinner.setVisibility(buffering ? VISIBLE : GONE);
    }

    void setProgress(long positionMs, long durationMs) {
        this.durationMs = durationMs;
        if (pendingSeekMs >= 0) {
            // Until the receiver has seeked (or 5 s passed), older positions would move the thumb back.
            boolean arrived = Math.abs(positionMs - pendingSeekMs) < 3000;
            if (arrived || android.os.SystemClock.uptimeMillis() - pendingSeekSince > 5000) pendingSeekMs = -1;
            else positionMs = pendingSeekMs;
        }
        if (!dragging) {
            seekBar.setMax((int) Math.max(1, durationMs / 1000));
            seekBar.setProgress((int) (positionMs / 1000));
            position.setText(format(positionMs));
        }
        seekBar.setEnabled(durationMs > 0);
        duration.setText(durationMs > 0 ? format(durationMs) : "--:--");
    }

    void setReceiverButtonVisible(boolean visible) {
        receiverButton.setVisibility(visible ? VISIBLE : GONE);
    }

    // region Building blocks

    private View skipButton(String icon, long deltaMs) {
        // Like Stremio's player: the skip icon with the step under it ("10s").
        LinearLayout column = new LinearLayout(getContext());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(iconButton(icon, deltaMs < 0 ? "«" : "»", deltaMs < 0 ? "Back" : "Forward", 56,
                v -> listener.onSkip(deltaMs)));
        TextView seconds = text(12, TEXT_DIM, bold);
        seconds.setText(Math.abs(deltaMs) / 1000 + "s");
        column.addView(seconds);
        return column;
    }

    private View iconButton(String icon, String fallback, String description, int sizeDp, OnClickListener click) {
        ImageView view = image(icon, TEXT);
        int pad = dp(sizeDp / 4);
        view.setPadding(pad, pad, pad, pad);
        view.setContentDescription(description);
        view.setOnClickListener(click);
        if (view.getDrawable() == null) {
            TextView text = text(sizeDp / 2, TEXT, bold);
            text.setText(fallback);
            text.setGravity(Gravity.CENTER);
            text.setContentDescription(description);
            text.setOnClickListener(click);
            text.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return text;
        }
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return view;
    }

    private ImageView image(String icon, int tint) {
        ImageView view = new ImageView(getContext());
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImageTintList(ColorStateList.valueOf(tint));
        setIcon(view, icon, null);
        return view;
    }

    private void setIcon(ImageView view, String icon, String fallback) {
        int id = getResources().getIdentifier(icon, "drawable", getContext().getPackageName());
        if (id != 0) {
            try {
                view.setImageResource(id);
                return;
            } catch (RuntimeException e) {
                Log.w(CastHook.TAG, "Icon " + icon + " failed", e);
            }
        }
        view.setImageDrawable(null);
        if (fallback != null) view.setContentDescription(fallback);
    }

    private TextView pill(String label, boolean filled, OnClickListener click) {
        TextView view = text(14, TEXT, bold);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(18), dp(10), dp(18), dp(10));
        view.setMinHeight(dp(48));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        if (filled) {
            shape.setColor(ACCENT);
        } else {
            shape.setColor(Color.TRANSPARENT);
            shape.setStroke(dp(1), 0x66FFFFFF);
        }
        view.setBackground(shape);
        view.setOnClickListener(click);
        return view;
    }

    private TextView text(int sp, int color, Typeface typeface) {
        TextView view = new TextView(getContext());
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(typeface);
        return view;
    }

    private static Typeface font(Context context, String name, Typeface fallback) {
        try {
            int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
            if (id != 0) return context.getResources().getFont(id);
        } catch (RuntimeException e) {
            Log.w(CastHook.TAG, "Font " + name + " failed", e);
        }
        return fallback;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    static String format(long ms) {
        long s = Math.max(0, ms / 1000);
        return s >= 3600
                ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60)
                : String.format(java.util.Locale.ROOT, "%d:%02d", s / 60, s % 60);
    }

    // endregion
}
