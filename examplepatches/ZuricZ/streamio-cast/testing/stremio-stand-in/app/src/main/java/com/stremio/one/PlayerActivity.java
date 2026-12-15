package com.stremio.one;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.VideoView;

import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;

import is.xyz.mpv.MPVLib;

/** Stremio's own player, with either player library stub. The cast button appears over it. */
public class PlayerActivity extends Activity {
    static final String EXTRA_MPV = "mpv";

    private MediaPlayer vlc;
    private boolean mpv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        VideoView video = new VideoView(this);
        root.addView(video, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(root);

        Uri uri = getIntent().getData();
        mpv = getIntent().getBooleanExtra(EXTRA_MPV, false);
        if (mpv) {
            MPVLib.create(video);
            MPVLib.command(new String[]{"loadfile", uri.toString()});
        } else {
            vlc = new MediaPlayer(video);
            vlc.setMedia(new Media(null, uri));
            vlc.play();
        }
    }

    @Override
    protected void onDestroy() {
        if (mpv) MPVLib.destroy();
        if (vlc != null) vlc.release();
        super.onDestroy();
    }
}
