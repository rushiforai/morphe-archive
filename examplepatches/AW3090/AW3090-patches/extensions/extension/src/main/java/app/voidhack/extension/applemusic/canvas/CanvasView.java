package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Surface;
import android.view.TextureView;

/** Video lặp, tắt tiếng, cắt giữa để lấp đầy màn hình. */
final class CanvasView extends TextureView implements TextureView.SurfaceTextureListener {
    private final String url;
    private MediaPlayer player;
    private Surface surface;
    boolean playing;
    Runnable onFrame;
    private boolean prepared, wanted = true;

    int videoWidth() {
        return player == null ? 0 : player.getVideoWidth();
    }

    int videoHeight() {
        return player == null ? 0 : player.getVideoHeight();
    }

    void setPlaying(boolean on) {
        if (wanted == on) return;
        wanted = on;
        if (player == null || !prepared) return;
        if (on) player.start(); else player.pause();
    }

    CanvasView(Context c, String url) {
        super(c);
        this.url = url;
        // An opaque TextureView ignores the edge mask's alpha and leaves a bright haze.
        setOpaque(false);
        setAlpha(0f);
        setSurfaceTextureListener(this);
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture t, int w, int h) {
        try {
            surface = new Surface(t);
            player = new MediaPlayer();
            player.setDataSource(getContext(), Uri.parse(url));
            player.setSurface(surface);
            player.setLooping(true);
            player.setVolume(0, 0);
            player.setOnVideoSizeChangedListener((p, vw, vh) -> crop(1f, 1f));
            player.setOnPreparedListener(p -> {
                prepared = true;
                if (wanted) p.start(); else p.seekTo(0);
                animate().alpha(1f);
            });
            player.prepareAsync();
        } catch (Exception e) {
            android.util.Log.w("Canvas", "playback failed", e);
        }
    }

    /**
     * Cắt giữa hình cho khung đang thấy, khi view đang bị scale sx, sy (1, 1 là bình thường).
     * Bù lại hai hệ số này nên hình trên màn hình luôn giữ đúng tỉ lệ.
     */
    void crop(float sx, float sy) {
        float w = getWidth(), h = getHeight(), vw = videoWidth(), vh = videoHeight();
        if (vw == 0 || vh == 0 || w == 0 || h == 0 || sx <= 0 || sy <= 0) return;
        float s = Math.max(w * sx / vw, h * sy / vh);
        Matrix m = new Matrix();
        m.setScale(vw * s / (w * sx), vh * s / (h * sy), w / 2, h / 2);
        setTransform(m);
        invalidate();
    }

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture t) {
        if (player != null) player.release();
        if (surface != null) surface.release();
        player = null;
        playing = false;
        prepared = false;
        return true;
    }
    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture t, int w, int h) {
        crop(1f, 1f);
    }
    @Override public void onSurfaceTextureUpdated(SurfaceTexture t) {
        playing = true;
        if (onFrame != null) onFrame.run();
    }
}
