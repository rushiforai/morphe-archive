package oto.sources;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import java.io.IOException;

final class CanvasVideo extends TextureView implements TextureView.SurfaceTextureListener {
    private static final long FADE_MS = 180;
    private final String source;
    private final Runnable onFailure;
    private MediaPlayer player;
    private Surface surface;
    private boolean ready;
    private boolean playing;
    private boolean rendered;
    private boolean fadingOut;
    private View fadeTarget = this;

    CanvasVideo(Context context, String source, Runnable onFailure) {
        super(context);
        this.source = source;
        this.onFailure = onFailure;
        setOpaque(false);
        setAlpha(0f);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setSurfaceTextureListener(this);
    }

    String source() { return source; }

    void fadeTogether(View container) {
        fadeTarget = container;
        fadeTarget.setAlpha(0f);
        setAlpha(1f);
    }

    void setPlaying(boolean playing) {
        if (this.playing == playing) return;
        this.playing = playing;
        syncPlaying();
    }

    void show() {
        if (!fadingOut) return;
        fadingOut = false;
        fadeTarget.animate().cancel();
        if (rendered) fadeTarget.animate().alpha(1f).setDuration(FADE_MS).start();
    }

    void fadeOut(Runnable onHidden) {
        fadeOut(FADE_MS, onHidden);
    }

    void fadeOut(long duration, Runnable onHidden) {
        if (fadingOut) return;
        fadingOut = true;
        fadeTarget.animate().cancel();
        if (fadeTarget.getAlpha() == 0f) {
            onHidden.run();
        } else {
            fadeTarget.animate().alpha(0f).setDuration(duration).withEndAction(onHidden).start();
        }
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
            video.setOnInfoListener((current, what, extra) -> {
                if (current != player || what != MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) return false;
                if (!rendered && !fadingOut) fadeTarget.animate().alpha(1f).setDuration(FADE_MS).start();
                rendered = true;
                return true;
            });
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
        float scale = Math.max((float) getWidth() / width, (float) getHeight() / height);
        Matrix transform = new Matrix();
        transform.setScale(width * scale / getWidth(), height * scale / getHeight(),
                getWidth() / 2f, getHeight() / 2f);
        setTransform(transform);
    }

    private void fail(String reason) {
        Log.w("OtoSources", "Riproduzione Canvas non riuscita: " + reason);
        release();
        setVisibility(INVISIBLE);
        onFailure.run();
    }

    void release() {
        fadeTarget.animate().cancel();
        fadeTarget.setAlpha(0f);
        ready = false;
        rendered = false;
        fadingOut = false;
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
