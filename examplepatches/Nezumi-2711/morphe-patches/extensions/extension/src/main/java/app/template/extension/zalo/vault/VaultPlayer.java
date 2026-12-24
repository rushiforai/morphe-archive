package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

import java.io.File;

import app.template.extension.zalo.ui.ZaloUi;

/** Plays a video or voice message: the picture, a play button and a position bar. Starts by itself. */
final class VaultPlayer extends LinearLayout {
    private final boolean vi;
    private final Runnable tick = this::follow;
    private final VideoView player;
    private final SeekBar position;
    private final TextView play;

    VaultPlayer(Context context, boolean dark, boolean vi, File file, Runnable onError) {
        super(context);
        this.vi = vi;
        setOrientation(LinearLayout.VERTICAL);
        FrameLayout screen = new FrameLayout(context);
        player = new VideoView(context);
        // A black box until it has a picture, so tiny till then; it needs some size to load.
        screen.addView(player, new FrameLayout.LayoutParams(1, 1, Gravity.CENTER));
        addView(screen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        play = ZaloUi.button(context, "", false, dark);
        play.setOnClickListener(view -> {
            if (player.isPlaying()) player.pause();
            else player.start();
            showPlaying();
        });
        position = new SeekBar(context);
        position.setContentDescription(vi ? "Vị trí phát" : "Position");
        position.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) player.seekTo(progress);
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { }

            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        addView(controls(dark, play, position));
        player.setOnPreparedListener(media -> {
            // VideoView itself squeezes a tall video into the screen's width.
            if (media.getVideoWidth() > 0 && media.getVideoHeight() > 0) {
                float scale = Math.min((float) screen.getWidth() / media.getVideoWidth(), (float) screen.getHeight() / media.getVideoHeight());
                player.setLayoutParams(new FrameLayout.LayoutParams(Math.round(media.getVideoWidth() * scale),
                    Math.round(media.getVideoHeight() * scale), Gravity.CENTER));
            } else {
                int color = VaultCharts.kindColors(dark)[VaultEntry.Kind.VOICE.ordinal()];
                screen.addView(ZVaultSettings.iconTile(context, VaultLabels.icon(VaultEntry.Kind.VOICE), dark, 120, 24,
                    ZVaultSettings.blend(color, ZaloUi.surface(context, dark), 0.16f), color, 56),
                    new FrameLayout.LayoutParams(ZaloUi.px(context, 120), ZaloUi.px(context, 120), Gravity.CENTER));
            }
            position.setMax(Math.max(1, player.getDuration()));
            player.start();
            follow();
        });
        player.setOnCompletionListener(media -> showPlaying());
        player.setOnErrorListener((media, what, extra) -> {
            VaultServices.MAIN.removeCallbacks(tick);
            onError.run();
            return true;
        });
        showPlaying();
        player.setVideoPath(file.getPath());
    }

    /** The line under the picture. */
    static LinearLayout controls(boolean dark, TextView play, SeekBar position) {
        Context context = play.getContext();
        LinearLayout controls = new LinearLayout(context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8), ZaloUi.px(context, 12), 0);
        controls.addView(play);
        ColorStateList accent = ColorStateList.valueOf(ZaloUi.accentColor(dark));
        position.setProgressTintList(accent);
        position.setThumbTintList(accent);
        controls.addView(position, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return controls;
    }

    private void follow() {
        position.setProgress(player.getCurrentPosition());
        showPlaying();
        VaultServices.MAIN.postDelayed(tick, 250);
    }

    private void showPlaying() {
        play.setText(player.isPlaying() ? (vi ? "Dừng" : "Pause") : (vi ? "Phát" : "Play"));
    }

    void stop() {
        VaultServices.MAIN.removeCallbacks(tick);
        player.stopPlayback();
    }
}
