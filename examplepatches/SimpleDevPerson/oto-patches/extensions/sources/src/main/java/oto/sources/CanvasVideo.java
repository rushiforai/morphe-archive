package oto.sources;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import java.io.IOException;

final class CanvasVideo extends TextureView implements TextureView.SurfaceTextureListener {
    private final String source;
    private MediaPlayer player;
    private Surface surface;
    private boolean ready;
    private boolean playing;

    CanvasVideo(Context context, String source) {
        super(context);
        this.source = source;
        setOpaque(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setSurfaceTextureListener(this);
    }

    String source() { return source; }

    void setPlaying(boolean playing) {
        this.playing = playing;
        syncPlaying();
    }

    private void prepare() {
        if (!isAvailable() || player != null || getVisibility() != VISIBLE) return;
        MediaPlayer video = new MediaPlayer();
        player = video;
        try {
            surface = new Surface(getSurfaceTexture());
            video.setSurface(surface);
            if (source.startsWith("content://")) {
                video.setDataSource(getContext(), Uri.parse(source));
            } else {
                video.setDataSource(source);
            }
            video.setVolume(0f, 0f);
            video.setLooping(true);
            video.setOnVideoSizeChangedListener((current, width, height) -> {
                if (current == player) fit(width, height);
            });
            video.setOnPreparedListener(current -> {
                if (current != player) return;
                ready = true;
                fit(current.getVideoWidth(), current.getVideoHeight());
                syncPlaying();
            });
            video.setOnErrorListener((current, what, extra) -> {
                if (current == player) fail("MediaPlayer " + what + "/" + extra);
                return true;
            });
            video.prepareAsync();
        } catch (IOException | RuntimeException error) {
            fail(error.getClass().getSimpleName());
        }
    }

    private void syncPlaying() {
        if (!ready || player == null) return;
        try {
            if (playing && !player.isPlaying()) player.start();
            if (!playing && player.isPlaying()) player.pause();
        } catch (IllegalStateException error) {
            fail(error.getClass().getSimpleName());
        }
    }

    private void fit(int width, int height) {
        if (getWidth() <= 0 || getHeight() <= 0 || width <= 0 || height <= 0) return;
        float scale = Math.min((float) getWidth() / width, (float) getHeight() / height);
        Matrix transform = new Matrix();
        transform.setScale(width * scale / getWidth(), height * scale / getHeight(),
                getWidth() / 2f, getHeight() / 2f);
        setTransform(transform);
    }

    private void fail(String reason) {
        Log.w("OtoSources", "Riproduzione Canvas non riuscita: " + reason);
        release();
        setVisibility(INVISIBLE);
    }

    void release() {
        ready = false;
        if (player != null) {
            player.release();
            player = null;
        }
        if (surface != null) {
            surface.release();
            surface = null;
        }
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) { prepare(); }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
        if (ready && player != null) fit(player.getVideoWidth(), player.getVideoHeight());
    }

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
        release();
        return true;
    }

    @Override public void onSurfaceTextureUpdated(SurfaceTexture texture) {}
}
