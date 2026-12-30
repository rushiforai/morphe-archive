package app.template.extension.zalo.call;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.IOException;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Plays one recording: position and length, 10 second jumps, speed. Starts by itself; pauses when the
 * screen is left or another app takes the sound. Main thread only.
 */
final class RecordingPlayer extends LinearLayout {
    private static final String TAG = "RecordingPlayer";
    private static final int JUMP_MS = 10_000;
    private static final float[] SPEEDS = { 1f, 1.5f, 2f };

    private final boolean dark;
    private final boolean vi;
    private final Runnable onError;
    private final AudioManager audio;
    private final AudioFocusRequest focus;
    private final Runnable tick = this::follow;
    private final PlayIcon playIcon = new PlayIcon();
    private final ImageView play;
    private final SeekBar position;
    private final TextView elapsed;
    private final TextView total;
    private final LinearLayout actions;
    private final TextView speedValue;
    private final View speedButton;
    /** Null after {@link #release} or an error. */
    private MediaPlayer media = new MediaPlayer();
    private boolean prepared;
    private boolean dragging;
    private float speed = SPEEDS[0];

    /** {@code picture}: where a video is shown, null for a voice recording. */
    RecordingPlayer(Context context, boolean dark, boolean vi, Uri file, FrameLayout picture, Runnable onError) {
        super(context);
        this.dark = dark;
        this.vi = vi;
        this.onError = onError;
        setOrientation(VERTICAL);
        AudioAttributes speech = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
        audio = context.getSystemService(AudioManager.class);
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(speech)
            .setWillPauseWhenDucked(true).setOnAudioFocusChangeListener(change -> {
                if (change < 0) pause();
            }).build();

        position = new SeekBar(context);
        position.setContentDescription(vi ? "Vị trí phát" : "Position");
        ColorStateList accent = ColorStateList.valueOf(ZaloUi.accentColor(dark));
        position.setProgressTintList(accent);
        position.setThumbTintList(accent);
        position.setProgressBackgroundTintList(ColorStateList.valueOf(dark ? 0xFF8A9099 : 0xFFA6ADB7));
        position.setPadding(px(12), px(14), px(12), px(14));
        position.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                showTime(progress);
                // Keyboard and accessibility steps come without a drag.
                if (fromUser && !dragging) seek(progress);
            }

            @Override public void onStartTrackingTouch(SeekBar bar) {
                dragging = true;
            }

            @Override public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                seek(bar.getProgress());
            }
        });
        addView(position);
        LinearLayout times = new LinearLayout(context);
        times.setPadding(px(12), 0, px(12), 0);
        elapsed = small("", 13);
        total = small("", 13);
        times.addView(elapsed, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        times.addView(total);
        addView(times);

        LinearLayout buttons = new LinearLayout(context);
        buttons.setGravity(Gravity.CENTER);
        buttons.addView(jump(vi ? "Lùi 10 giây" : "Back 10 seconds", -JUMP_MS), beside());
        play = new ImageView(context);
        playIcon.paint.setColor(ZaloUi.onAccentColor(dark));
        play.setImageDrawable(playIcon);
        play.setPadding(px(18), px(18), px(18), px(18));
        play.setBackground(filled(GradientDrawable.OVAL, ZaloUi.accentColor(dark)));
        play.setOnClickListener(view -> toggle());
        buttons.addView(play, new LayoutParams(px(72), px(72)));
        buttons.addView(jump(vi ? "Tới 10 giây" : "Forward 10 seconds", JUMP_MS), beside());
        LayoutParams buttonParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = px(8);
        addView(buttons, buttonParams);
        actions = new LinearLayout(context);
        LayoutParams actionParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        actionParams.topMargin = px(20);
        addView(actions, actionParams);
        speedValue = small("", 15);
        speedValue.setTypeface(Typeface.create(speedValue.getTypeface(), Typeface.BOLD));
        speedValue.setGravity(Gravity.CENTER);
        speedButton = addTile(speedValue, vi ? "Tốc độ" : "Speed", false, () -> setSpeed(nextSpeed(speed)));
        showSpeed();

        showTime(0);
        showPlaying();
        if (picture != null) showPicture(picture);
        media.setAudioAttributes(speech);
        media.setOnPreparedListener(ready -> {
            prepared = true;
            position.setMax(Math.max(1, ready.getDuration()));
            total.setText(clock(ready.getDuration()));
            play();
        });
        media.setOnCompletionListener(done -> {
            audio.abandonAudioFocusRequest(focus);
            follow();
        });
        media.setOnErrorListener((failed, what, extra) -> {
            fail("error " + what + "/" + extra, null);
            return true;
        });
        try {
            media.setDataSource(context, file);
            media.prepareAsync();
        } catch (IOException | RuntimeException failure) {
            fail("cannot open", failure);
        }
    }

    private void fail(String what, Exception failure) {
        NezumiLog.w(Patch.CALL_RECORDING, TAG, "playing the recording failed: " + what, failure);
        release();
        onError.run();
    }

    // ---- playback ----

    private void toggle() {
        if (!prepared) return;
        if (media.isPlaying()) pause();
        else play();
    }

    private void play() {
        // Refused during a phone call.
        if (audio.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_FAILED) return;
        media.start();
        applySpeed();
        follow();
    }

    void pause() {
        if (!prepared || !media.isPlaying()) return;
        media.pause();
        audio.abandonAudioFocusRequest(focus);
        follow();
    }

    private void seek(int to) {
        if (!prepared) return;
        int target = Math.max(0, Math.min(to, media.getDuration()));
        media.seekTo(target, MediaPlayer.SEEK_CLOSEST);
        position.setProgress(target);
    }

    private void setSpeed(float next) {
        speed = next;
        showSpeed();
        // Setting it on a paused player would start it.
        if (prepared && media.isPlaying()) applySpeed();
    }

    private void applySpeed() {
        try {
            media.setPlaybackParams(new PlaybackParams().setSpeed(speed));
        } catch (RuntimeException failure) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "speed " + speed + " not possible", failure);
        }
    }

    static float nextSpeed(float current) {
        for (int index = 0; index < SPEEDS.length - 1; index++) if (SPEEDS[index] == current) return SPEEDS[index + 1];
        return SPEEDS[0];
    }

    void release() {
        removeCallbacks(tick);
        audio.abandonAudioFocusRequest(focus);
        prepared = false;
        setKeepScreenOn(false);
        if (media != null) media.release();
        media = null;
        showPlaying();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE) pause();
    }

    // ---- what is shown ----

    /** Shows where playback is, again and again while it plays. */
    private void follow() {
        removeCallbacks(tick);
        if (!prepared) return;
        boolean playing = media.isPlaying();
        if (!dragging) position.setProgress(media.getCurrentPosition());
        setKeepScreenOn(playing);
        showPlaying();
        if (playing) postDelayed(tick, 200);
    }

    private void showPlaying() {
        boolean playing = prepared && media.isPlaying();
        playIcon.setPlaying(playing);
        play.setAlpha(prepared ? 1f : 0.5f);
        play.setContentDescription(playing ? (vi ? "Tạm dừng" : "Pause") : vi ? "Phát" : "Play");
    }

    private void showTime(int ms) {
        elapsed.setText(clock(ms));
    }

    private void showSpeed() {
        String value = (speed == (int) speed ? String.valueOf((int) speed) : String.valueOf(speed)) + "×";
        speedValue.setText(value);
        speedButton.setContentDescription((vi ? "Tốc độ " : "Speed ") + value);
    }

    private static String clock(int ms) {
        return DateUtils.formatElapsedTime(Math.max(0, ms) / 1000);
    }

    // ---- video ----

    private void showPicture(FrameLayout stage) {
        TextureView picture = new TextureView(getContext());
        stage.addView(picture, new FrameLayout.LayoutParams(1, 1, Gravity.CENTER));
        stage.setOnClickListener(view -> toggle());
        stage.setContentDescription(vi ? "Phát hoặc tạm dừng" : "Play or pause");
        Runnable fit = () -> {
            if (media == null) return;
            int[] size = fit(media.getVideoWidth(), media.getVideoHeight(), stage.getWidth(), stage.getHeight());
            ViewGroup.LayoutParams params = picture.getLayoutParams();
            if (size == null || params.width == size[0] && params.height == size[1]) return;
            params.width = size[0];
            params.height = size[1];
            picture.setLayoutParams(params);
        };
        media.setOnVideoSizeChangedListener((changed, width, height) -> fit.run());
        stage.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) view.post(fit);
        });
        picture.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            private Surface surface;

            @Override public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
                if (media == null) return;
                surface = new Surface(texture);
                media.setSurface(surface);
                // Back on the screen while paused: draws the frame again.
                if (prepared) media.seekTo(media.getCurrentPosition(), MediaPlayer.SEEK_CLOSEST);
            }

            @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
                if (media != null) media.setSurface(null);
                if (surface != null) surface.release();
                surface = null;
                return true;
            }

            @Override public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) { }

            @Override public void onSurfaceTextureUpdated(SurfaceTexture texture) { }
        });
    }

    /** The largest {width, height} of a picture inside a box, null while one of them has no size. */
    static int[] fit(int width, int height, int boxWidth, int boxHeight) {
        if (width <= 0 || height <= 0 || boxWidth <= 0 || boxHeight <= 0) return null;
        float scale = Math.min((float) boxWidth / width, (float) boxHeight / height);
        return new int[] { Math.round(width * scale), Math.round(height * scale) };
    }

    // ---- views ----

    /** A curved arrow over "10"; the forward one is the back one mirrored. */
    private View jump(String description, int by) {
        LinearLayout button = new LinearLayout(getContext());
        button.setOrientation(VERTICAL);
        button.setGravity(Gravity.CENTER);
        ImageView arrow = new ImageView(getContext());
        Drawable icon = ZaloUi.icon(getContext(), "auto_counter_clockwise", dark);
        if (icon != null) icon.setTint(ZaloUi.primaryText(getContext(), dark));
        arrow.setImageDrawable(icon);
        if (by > 0) arrow.setScaleX(-1);
        button.addView(arrow, new LayoutParams(px(22), px(22)));
        TextView seconds = small("10", 12);
        seconds.setTextColor(ZaloUi.primaryText(getContext(), dark));
        button.addView(seconds, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        button.setBackground(filled(GradientDrawable.OVAL, tone(dark)));
        button.setContentDescription(description);
        button.setOnClickListener(view -> {
            if (prepared) seek(media.getCurrentPosition() + by);
        });
        return button;
    }

    private LayoutParams beside() {
        LayoutParams params = new LayoutParams(px(56), px(56));
        params.leftMargin = px(24);
        params.rightMargin = px(24);
        return params;
    }

    /** Adds a button next to the speed button; {@code danger} for one that deletes. */
    void addAction(String icon, String label, boolean danger, Runnable run) {
        ImageView image = new ImageView(getContext());
        Drawable drawable = ZaloUi.icon(getContext(), icon, dark);
        if (drawable != null) drawable.setTint(danger ? ZaloForm.ERROR_COLOR : ZaloUi.primaryText(getContext(), dark));
        image.setImageDrawable(drawable);
        addTile(image, label, danger, run);
    }

    private View addTile(View top, String label, boolean danger, Runnable run) {
        LinearLayout tile = new LinearLayout(getContext());
        tile.setOrientation(VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(px(2), px(10), px(2), px(10));
        tile.setBackground(filled(GradientDrawable.RECTANGLE,
            danger ? ZaloForm.ERROR_COLOR & 0x00FFFFFF | 0x24000000 : tone(dark)));
        tile.addView(top, new LayoutParams(LayoutParams.MATCH_PARENT, px(22)));
        TextView text = small(label, 12);
        text.setGravity(Gravity.CENTER);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        int color = danger ? ZaloForm.ERROR_COLOR : ZaloUi.primaryText(getContext(), dark);
        text.setTextColor(color);
        if (top instanceof TextView) ((TextView) top).setTextColor(color);
        LayoutParams textParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        textParams.topMargin = px(4);
        tile.addView(text, textParams);
        tile.setOnClickListener(view -> run.run());
        LayoutParams params = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        params.leftMargin = px(4);
        params.rightMargin = px(4);
        actions.addView(tile, params);
        return tile;
    }

    /** The fill of the buttons beside play, the grey of {@link ZaloUi#button}. */
    private static int tone(boolean dark) {
        return dark ? 0xFF34363A : 0xFFEAEDF0;
    }

    private Drawable filled(int shape, int fill) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(shape);
        background.setColor(fill);
        if (shape == GradientDrawable.RECTANGLE) background.setCornerRadius(px(14));
        return new RippleDrawable(ColorStateList.valueOf(0x33808080), background, null);
    }

    private TextView small(String value, float sp) {
        TextView text = ZaloUi.text(getContext(), value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(ZaloUi.secondaryText(dark));
        return text;
    }

    private int px(float dp) {
        return ZaloUi.px(getContext(), dp);
    }

    /** A filled triangle, or two bars while playing. */
    static final class PlayIcon extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path triangle = new Path();
        private boolean playing;

        PlayIcon() {
            paint.setStyle(Paint.Style.FILL_AND_STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setPlaying(boolean now) {
            if (playing == now) return;
            playing = now;
            invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            float unit = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(unit, unit);
            paint.setStrokeWidth(2);
            if (playing) {
                canvas.drawRect(6, 5, 9, 19, paint);
                canvas.drawRect(15, 5, 18, 19, paint);
            } else {
                triangle.rewind();
                triangle.moveTo(8, 5);
                triangle.lineTo(19, 12);
                triangle.lineTo(8, 19);
                triangle.close();
                canvas.drawPath(triangle, paint);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
