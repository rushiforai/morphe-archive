package app.larptok.extension.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.util.Size;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

import java.io.File;

import app.larptok.extension.LarptokLog;

/**
 * The background under a TikTok window: a color, a pattern, a picture or GIF, or a muted looping
 * video, at the chosen opacity, scale and position. Never takes a touch.
 */
public final class BackgroundView extends FrameLayout {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private String type = "none";
    private Drawable picture;
    private String pictureFor;
    private TextureView video;
    /** The file the video layer plays (path + modified time), to restart it when the choice changes. */
    private String videoFor;
    private MediaPlayer player;
    private int videoWidth;
    private int videoHeight;
    private boolean shown;
    /** The TikTok surface this layer replaces (0 = not known yet); the opacity blends with it. */
    private int surface;
    private int alpha = 255;

    public BackgroundView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }

    /** The surface color this layer stands in for; changes the blend and the default ground. */
    public void setSurface(int color) {
        color |= 0xFF000000;
        if (color == surface) return;
        surface = color;
        reload();
    }

    public void reload() {
        type = Backgrounds.type();
        alpha = Math.round(Backgrounds.opacity() * 2.55f);
        setVisibility("none".equals(type) ? GONE : VISIBLE);
        paint.setShader(null);
        if ("pattern".equals(type)) paint.setShader(pattern(Backgrounds.pattern(), Backgrounds.color(), Backgrounds.color2(surface)));
        if ("image".equals(type)) {
            File file = Backgrounds.file();
            String key = file == null ? null : file.getPath() + file.lastModified();
            if (key == null || !key.equals(pictureFor)) {
                picture = file == null ? null : loadPicture(file, getResources().getDisplayMetrics().widthPixels * 2);
                pictureFor = key;
                if (picture != null) picture.setCallback(this);
            }
        } else {
            picture = null;
            pictureFor = null;
        }
        if ("video".equals(type)) startVideo();
        else stopVideo();
        invalidate();
    }

    @Override
    protected boolean verifyDrawable(Drawable who) {
        return who == picture || super.verifyDrawable(who);
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        shown = visibility == VISIBLE;
        try {
            // A hidden window lets its decoder go (each window has its own layer, and phones only
            // have a few decoders); it starts again, with the current file, when it shows again.
            if ("video".equals(type)) {
                if (shown) startVideo();
                else stopVideo();
            }
            if (Build.VERSION.SDK_INT >= 28 && picture instanceof AnimatedImageDrawable) {
                if (shown) ((AnimatedImageDrawable) picture).start();
                else ((AnimatedImageDrawable) picture).stop();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopVideo();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        placeVideo();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if ("none".equals(type)) return;
        // Under the chosen opacity lies the surface TikTok would have shown, not the window behind.
        if (surface != 0 && alpha < 255) canvas.drawColor(surface);
        int layer = alpha < 255 ? canvas.saveLayerAlpha(0, 0, getWidth(), getHeight(), alpha) : -1;
        drawContent(canvas);
        if (layer >= 0) canvas.restoreToCount(layer);
    }

    private void drawContent(Canvas canvas) {
        switch (type) {
            case "color":
                canvas.drawColor(Backgrounds.color());
                break;
            case "pattern":
                canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
                break;
            case "image":
                if (picture != null) drawPlaced(canvas, picture);
                break;
            default:
                break;
        }
    }

    /** Center-crops [d] to the view, then applies the chosen zoom and shift. */
    private void drawPlaced(Canvas canvas, Drawable d) {
        int iw = Math.max(1, d.getIntrinsicWidth());
        int ih = Math.max(1, d.getIntrinsicHeight());
        Matrix matrix = placement(iw, ih, getWidth(), getHeight());
        d.setBounds(0, 0, iw, ih);
        canvas.save();
        canvas.concat(matrix);
        d.draw(canvas);
        canvas.restore();
    }

    /** The transform that fits a [cw] x [ch] picture into [w] x [h] with the chosen placement. */
    static Matrix placement(int cw, int ch, int w, int h) {
        float cover = Math.max(w / (float) cw, h / (float) ch) * Backgrounds.scale();
        float dw = cw * cover;
        float dh = ch * cover;
        float x = (w - dw) / 2f + Backgrounds.dx() * w;
        float y = (h - dh) / 2f + Backgrounds.dy() * h;
        Matrix matrix = new Matrix();
        matrix.setScale(cover, cover);
        matrix.postTranslate(x, y);
        return matrix;
    }

    /** A picture or GIF, decoded no larger than [maxSide] pixels; animated ones play. */
    public static Drawable loadPicture(File file, final int maxSide) {
        if (!file.isFile() || Build.VERSION.SDK_INT < 28) return null;
        try {
            Drawable drawable = ImageDecoder.decodeDrawable(ImageDecoder.createSource(file),
                    new ImageDecoder.OnHeaderDecodedListener() {
                        @Override
                        public void onHeaderDecoded(ImageDecoder decoder, ImageDecoder.ImageInfo info, ImageDecoder.Source source) {
                            Size size = info.getSize();
                            int longest = Math.max(size.getWidth(), size.getHeight());
                            if (longest > maxSide) {
                                float f = maxSide / (float) longest;
                                decoder.setTargetSize(Math.max(1, Math.round(size.getWidth() * f)),
                                        Math.max(1, Math.round(size.getHeight() * f)));
                            }
                        }
                    });
            if (drawable instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) drawable).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                ((AnimatedImageDrawable) drawable).start();
            }
            return drawable;
        } catch (Throwable t) {
            LarptokLog.e("Could not read the background picture", t);
            return null;
        }
    }

    private void startVideo() {
        final File file = Backgrounds.file();
        if (file == null || !file.isFile()) {
            stopVideo();
            return;
        }
        String key = file.getPath() + file.lastModified();
        if (video != null && key.equals(videoFor)) {
            video.setAlpha(alpha / 255f);
            placeVideo();
            return;
        }
        stopVideo();
        if (getWindowVisibility() != VISIBLE) return; // Started when the window shows.
        shown = true;
        videoFor = key;
        video = new TextureView(getContext());
        video.setAlpha(alpha / 255f);
        addView(video, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        video.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
                try {
                    player = new MediaPlayer();
                    player.setDataSource(file.getPath());
                    player.setSurface(new Surface(texture));
                    player.setLooping(true);
                    player.setVolume(0f, 0f);
                    player.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() {
                        @Override
                        public void onVideoSizeChanged(MediaPlayer mp, int w, int h) {
                            videoWidth = w;
                            videoHeight = h;
                            placeVideo();
                        }
                    });
                    player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                        @Override
                        public boolean onError(MediaPlayer mp, int what, int extra) {
                            LarptokLog.w("Background video stopped: error " + what + "/" + extra);
                            return true;
                        }
                    });
                    player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                        @Override
                        public void onPrepared(MediaPlayer mp) {
                            if (shown) mp.start();
                        }
                    });
                    player.prepareAsync();
                } catch (Throwable t) {
                    LarptokLog.e("Could not play the background video", t);
                }
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
                placeVideo();
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
                releasePlayer();
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture texture) {
            }
        });
    }

    /** The TextureView stretches the video to its size; this matrix makes it a placed center-crop. */
    private void placeVideo() {
        if (video == null || videoWidth == 0 || videoHeight == 0 || getWidth() == 0) return;
        int w = getWidth();
        int h = getHeight();
        Matrix matrix = placement(videoWidth, videoHeight, w, h);
        matrix.preScale(videoWidth / (float) w, videoHeight / (float) h);
        video.setTransform(matrix);
    }

    private void stopVideo() {
        releasePlayer();
        if (video != null) {
            removeView(video);
            video = null;
        }
        videoFor = null;
        videoWidth = 0;
        videoHeight = 0;
    }

    /**
     * Released off the main thread: release() waits for the decoder, and the decoder can wait for
     * the render thread that is drawing this window, which waits for the main thread (a freeze).
     */
    private void releasePlayer() {
        final MediaPlayer old = player;
        player = null;
        if (old == null) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    old.release();
                } catch (Throwable ignored) {
                }
            }
        }, "Larptok-bg-release").start();
    }

    /** A repeating tile of [name] in [fg] on [bg]. */
    private BitmapShader pattern(String name, int fg, int bg) {
        int tile = Math.round(40 * density);
        Bitmap bitmap = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(bg);
        Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        ink.setColor(fg);
        float t = tile;
        switch (name) {
            case "stripes":
                canvas.drawRect(0, 0, t, t / 2f, ink);
                break;
            case "checker":
                canvas.drawRect(0, 0, t / 2f, t / 2f, ink);
                canvas.drawRect(t / 2f, t / 2f, t, t, ink);
                break;
            case "grid":
                ink.setStyle(Paint.Style.STROKE);
                ink.setStrokeWidth(density * 1.5f);
                canvas.drawRect(0, 0, t, t, ink);
                break;
            case "waves": {
                ink.setStyle(Paint.Style.STROKE);
                ink.setStrokeWidth(density * 3);
                Path path = new Path();
                path.moveTo(0, t / 2f);
                path.cubicTo(t / 4f, t / 4f, t / 4f, t / 4f, t / 2f, t / 2f);
                path.cubicTo(3 * t / 4f, 3 * t / 4f, 3 * t / 4f, 3 * t / 4f, t, t / 2f);
                canvas.drawPath(path, ink);
                break;
            }
            case "diagonal":
                ink.setStyle(Paint.Style.STROKE);
                ink.setStrokeWidth(density * 6);
                canvas.drawLine(-t, t * 2, t * 2, -t, ink);
                canvas.drawLine(-t / 2f, t * 1.5f, t * 1.5f, -t / 2f, ink);
                canvas.drawLine(t / 2f, t * 2.5f, t * 2.5f, t / 2f, ink);
                break;
            default: // dots
                canvas.drawCircle(t / 2f, t / 2f, t * 0.16f, ink);
                break;
        }
        return new BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }
}
