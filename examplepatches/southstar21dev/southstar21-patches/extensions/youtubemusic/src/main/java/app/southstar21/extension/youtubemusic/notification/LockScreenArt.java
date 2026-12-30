package app.southstar21.extension.youtubemusic.notification;

import android.app.Activity;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.ExifInterface;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.concurrent.CopyOnWriteArraySet;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.player.AudioQuality;
import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Notification tweaks: the album art on the lock screen.
 * <p>
 * The patch adds a live wallpaper to YouTube Music ({@link AlbumArtWallpaper}), which the person
 * sets once, with the system's own picker. While the phone is locked it shows the playing song's
 * album art while YouTube Music has a song loaded (greyed while paused); otherwise a picture they
 * pick (or black): on the home screen, after the music stops, or once YouTube Music is closed.
 * Phones like Samsung's only set a live wallpaper on both screens, so it tells them apart by
 * whether the phone is locked.
 * The wallpaper itself is never changed, so there's nothing to put back (phones like Samsung's
 * can't take that: clearing the lock screen's wallpaper leaves it black).
 * <p>
 * This class follows what plays: the art comes from the metadata YouTube Music gives its media
 * session (before Hide album art swaps it), and the session's controller tells when the music
 * plays, pauses or stops. The wallpaper listens here, and draws its pictures with
 * {@link #render}.
 */
final class LockScreenArt {
    /** The styles, by stored value. */
    static final String[] STYLE_NAMES = {"Blurred backdrop", "Fill the screen"};
    private static final int STYLE_FILL = 1;

    /** Stopped this long (not just between two songs), the picture shows instead of the art. */
    private static final long ENDED_DELAY_MS = 3_000;

    private static final String PICTURE_FILE = "southstar21_lock_screen_picture.jpg";
    /** The picked picture is kept no bigger than this on its longer side. */
    private static final int PICTURE_MAX_SIDE = 2560;

    /** The darkening over the blurred backdrop, so the clock stays readable. */
    private static final int BACKDROP_SHADE = 0x4D000000;
    /**
     * The sharp art's width on the blurred backdrop, in percent of the screen's, and its middle, in
     * percent of the screen's height (the clock is above it): the settings' own defaults.
     */
    static final int ART_WIDTH = 78, ART_CENTER_Y = 45;
    /** The audio quality's letters, as a share of the screen's width. */
    private static final float QUALITY_TEXT = 0.032f;
    private static final int QUALITY_UNDER = 0xA6000000;

    interface Listener {
        /** Something to show changed. Called on the main thread. */
        void changed();
    }

    /** What to draw: the art (for a song) or the picture, or neither for black. */
    static final class Target {
        final String key;
        final Bitmap art;
        final int style;
        final boolean picture;
        /** The sharp art's width and middle, in percent of the screen's width and height. */
        final int size, place;
        /** The song's audio quality, or null for none. */
        final String quality;

        private Target(String key, Bitmap art, int style, boolean picture, int size, int place, String quality) {
            this.key = key;
            this.art = art;
            this.style = style;
            this.picture = picture;
            this.size = size;
            this.place = place;
            this.quality = quality;
        }

        private Target(String key, boolean picture) {
            this(key, null, 0, picture, ART_WIDTH, ART_CENTER_Y, null);
        }
    }

    private static final CopyOnWriteArraySet<Listener> listeners = new CopyOnWriteArraySet<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Handler worker;

    /** Set by the hooks (any thread). */
    private static volatile WeakReference<MediaSession> latestSession = new WeakReference<>(null);
    private static volatile Bitmap latestArt;
    private static volatile String latestSong;
    private static volatile int state = PlaybackState.STATE_NONE;
    /**
     * Nothing to show the art for: no song has played yet, or the music stopped a while ago. A
     * song YouTube Music loads paused as it starts (the last one from before) doesn't count: the
     * art waits until something plays.
     */
    private static volatile boolean ended = true;
    private static volatile int pictureRevision;

    // The main thread's own (target() runs there too).
    private static MediaController controller;
    private static MediaSession watched;

    private static final Runnable END = () -> {
        ended = true;
        notifyChanged();
    };

    private static final MediaController.Callback CALLBACK = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState playbackState) {
            stateChanged(playbackState == null ? PlaybackState.STATE_NONE : playbackState.getState());
        }

        @Override
        public void onSessionDestroyed() {
            if (controller != null) controller.unregisterCallback(this);
            controller = null;
            watched = null;
            stateChanged(PlaybackState.STATE_NONE);
        }
    };

    private LockScreenArt() {
    }

    static synchronized Handler worker() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("southstar21-lock-art", Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    static void addListener(Listener listener) {
        listeners.add(listener);
    }

    static void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    /** Tells the wallpaper to look again (a song, the state, the style or the picture changed). */
    static void notifyChanged() {
        main.post(() -> {
            for (Listener listener : listeners) listener.changed();
        });
    }

    static {
        AudioQuality.onChange(() -> {
            if (Settings.lockArtQuality()) notifyChanged();
        });
    }

    /** The player can turn to a song a moment after its metadata came: its quality is looked at again then. */
    private static final long QUALITY_DELAY_MS = 1_000;
    private static final Runnable QUALITY = LockScreenArt::notifyChanged;

    // region Hooks

    /** The session whose metadata comes next. */
    static void session(MediaSession session) {
        if (session != null && latestSession.get() != session) latestSession = new WeakReference<>(session);
    }

    /** YouTube Music's own metadata, art and all, before anything else changes it. */
    static void metadata(MediaMetadata metadata) {
        if (metadata == null) return;
        Bitmap art = null;
        for (String key : new String[]{MediaMetadata.METADATA_KEY_ART, MediaMetadata.METADATA_KEY_ALBUM_ART,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON}) {
            if (art == null && metadata.containsKey(key)) art = metadata.getBitmap(key);
        }
        String id = metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
        String song = id != null ? id : metadata.getString(MediaMetadata.METADATA_KEY_TITLE) + "\n"
                + metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        // The art can come later than the song, or sharper: a new picture to draw.
        if (art != null) song += "\n" + art.getWidth() + "x" + art.getHeight();
        latestArt = art;
        latestSong = song;
        main.post(() -> {
            watch();
            notifyChanged();
            main.removeCallbacks(QUALITY);
            if (Settings.lockArtQuality()) main.postDelayed(QUALITY, QUALITY_DELAY_MS);
        });
    }

    // endregion

    /** Listens to the session the metadata came from, once per session. On the main thread. */
    private static void watch() {
        MediaSession session = latestSession.get();
        if (session == null || session == watched) return;
        if (controller != null) controller.unregisterCallback(CALLBACK);
        controller = session.getController();
        watched = session;
        controller.registerCallback(CALLBACK, main);
        PlaybackState playbackState = controller.getPlaybackState();
        stateChanged(playbackState == null ? PlaybackState.STATE_NONE : playbackState.getState());
    }

    private static void stateChanged(int newState) {
        state = newState;
        boolean stopped = newState == PlaybackState.STATE_NONE || newState == PlaybackState.STATE_STOPPED
                || newState == PlaybackState.STATE_ERROR;
        if (stopped) {
            main.removeCallbacks(END);
            if (!ended) main.postDelayed(END, ENDED_DELAY_MS);
        } else {
            main.removeCallbacks(END);
            // Only playing starts it; paused and buffering keep what was (the art, greyed, once a
            // song has played; nothing for a song only loaded).
            if (playing(newState)) ended = false;
        }
        notifyChanged();
    }

    private static boolean playing(int state) {
        switch (state) {
            case PlaybackState.STATE_PLAYING:
            case PlaybackState.STATE_FAST_FORWARDING:
            case PlaybackState.STATE_REWINDING:
            case PlaybackState.STATE_SKIPPING_TO_NEXT:
            case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
            case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                return true;
            default:
                return false;
        }
    }

    /** Whether the art, where it shows, is greyed: a song is loaded but paused. */
    static boolean paused() {
        return !ended && state == PlaybackState.STATE_PAUSED && latestArt != null;
    }

    /** What the wallpaper should show now: the art only where {@code art} says it may. */
    static Target target(Context context, boolean art) {
        Bitmap latest = latestArt;
        if (art && !ended && latest != null && !latest.isRecycled()) {
            int style = Settings.lockScreenArtStyle();
            int size = Settings.lockArtSize(), place = Settings.lockArtPlace();
            String quality = Settings.lockArtQuality() ? quality() : null;
            return new Target("art\n" + latestSong + "\n" + style + "\n" + size + "\n" + place + "\n" + quality,
                    latest, style, false, size, place, quality);
        }
        if (hasPicture(context)) return new Target("picture\n" + pictureRevision, true);
        return new Target("black", false);
    }

    /** The playing song's audio quality, or null when it isn't known: not on this phone's player (casting), say. */
    private static String quality() {
        MediaController c = controller;
        MediaController.PlaybackInfo info = c == null ? null : c.getPlaybackInfo();
        if (info != null && info.getPlaybackType() == MediaController.PlaybackInfo.PLAYBACK_TYPE_REMOTE) return null;
        return AudioQuality.now();
    }

    // region The wallpaper

    private static ComponentName component(Context context) {
        return new ComponentName(context, AlbumArtWallpaper.class);
    }

    /** Whether the album art wallpaper is on the lock screen now (alone or on both screens). */
    static boolean isActive(Context context) {
        if (context == null) return false;
        try {
            WallpaperManager manager = WallpaperManager.getInstance(context);
            WallpaperInfo info = Build.VERSION.SDK_INT >= 34
                    ? manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK) : manager.getWallpaperInfo();
            return info != null && component(context).equals(info.getComponent());
        } catch (Throwable t) {
            return false;
        }
    }

    /** Opens the system's preview of the album art wallpaper, where it's set. */
    static void openChooser(Activity activity) {
        Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component(activity));
        try {
            activity.startActivity(intent);
        } catch (Throwable t) {
            try {
                activity.startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
                Toast.makeText(activity, Tr.t("Pick YouTube Music album art from the list."), Toast.LENGTH_LONG).show();
            } catch (Throwable t2) {
                Toast.makeText(activity, Tr.t("Your phone has no way to pick a live wallpaper."), Toast.LENGTH_LONG).show();
            }
        }
    }

    // endregion

    // region The picture

    static File pictureFile(Context context) {
        return new File(context.getFilesDir(), PICTURE_FILE);
    }

    static boolean hasPicture(Context context) {
        return context != null && pictureFile(context).length() > 0;
    }

    /** Opens the system's photo picker for the picture shown when nothing plays. */
    static void pickPicture(Activity activity) {
        activity.startActivity(new Intent(activity, LockScreenPicturePicker.class));
    }

    /**
     * Copies the picked picture into YouTube Music's own files, smaller and upright, then runs
     * {@code done} on the main thread (the picker may only read it while it's open).
     */
    static void savePicture(Context context, Uri uri, Runnable done) {
        Context app = context.getApplicationContext();
        worker().post(() -> {
            boolean saved = false;
            try {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (InputStream in = app.getContentResolver().openInputStream(uri)) {
                    BitmapFactory.decodeStream(in, null, bounds);
                }
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 1;
                while (Math.max(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2) >= PICTURE_MAX_SIDE) {
                    options.inSampleSize *= 2;
                }
                Bitmap bitmap;
                try (InputStream in = app.getContentResolver().openInputStream(uri)) {
                    bitmap = BitmapFactory.decodeStream(in, null, options);
                }
                if (bitmap != null) {
                    int rotation = 0;
                    try (InputStream in = app.getContentResolver().openInputStream(uri)) {
                        if (in != null) rotation = rotation(new ExifInterface(in).getAttributeInt(
                                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL));
                    } catch (Throwable ignored) {
                        // No orientation: as it is.
                    }
                    if (rotation != 0) {
                        Matrix matrix = new Matrix();
                        matrix.postRotate(rotation);
                        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                        if (rotated != bitmap) bitmap.recycle();
                        bitmap = rotated;
                    }
                    File target = pictureFile(app);
                    File temporary = new File(target.getParentFile(), PICTURE_FILE + ".tmp");
                    try (FileOutputStream out = new FileOutputStream(temporary)) {
                        saved = bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
                    } catch (java.io.IOException e) {
                        saved = false;
                        Log.e(YouTubeMusicHooks.TAG, "Lock screen picture not written", e);
                    }
                    bitmap.recycle();
                    // Only a whole picture takes the last one's place (the storage may be full).
                    saved = saved && temporary.renameTo(target);
                    //noinspection ResultOfMethodCallIgnored
                    if (!saved) temporary.delete();
                }
            } catch (Throwable t) {
                Log.e(YouTubeMusicHooks.TAG, "Lock screen picture", t);
            }
            if (saved) {
                pictureRevision++;
                notifyChanged();
            } else {
                main.post(() -> Toast.makeText(app, Tr.t("Couldn't open that picture."), Toast.LENGTH_LONG).show());
            }
            main.post(done);
        });
    }

    private static int rotation(int orientation) {
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return 90;
            case ExifInterface.ORIENTATION_ROTATE_180:
                return 180;
            case ExifInterface.ORIENTATION_ROTATE_270:
                return 270;
            default:
                return 0;
        }
    }

    static void clearPicture(Context context) {
        if (context == null) return;
        //noinspection ResultOfMethodCallIgnored
        pictureFile(context).delete();
        pictureRevision++;
        notifyChanged();
    }

    /** The picked picture's file, kept in memory while its removal can be undone; null without one. */
    static byte[] pictureBytes(Context context) {
        if (!hasPicture(context)) return null;
        try {
            return java.nio.file.Files.readAllBytes(pictureFile(context).toPath());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Lock screen picture not kept", t);
            return null;
        }
    }

    /** Puts a removed picture back, unless another one was picked since. */
    static void restorePicture(Context context, byte[] picture) {
        if (context == null || picture == null || hasPicture(context)) return;
        File target = pictureFile(context);
        File temporary = new File(target.getParentFile(), PICTURE_FILE + ".undo");
        try {
            java.nio.file.Files.write(temporary.toPath(), picture);
            if (!temporary.renameTo(target)) throw new java.io.IOException("Not renamed");
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Lock screen picture not put back", t);
            //noinspection ResultOfMethodCallIgnored
            temporary.delete();
            return;
        }
        pictureRevision++;
        notifyChanged();
    }

    // endregion

    // region Drawing

    /** Draws {@code target} for a width by height screen, or returns null for black. On the worker. */
    static Bitmap render(Context context, Target target, int width, int height) {
        if (target.picture) {
            Bitmap picture = decodePicture(context, width, height);
            if (picture == null) return null;
            Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            drawCovering(new Canvas(out), picture, new Rect(0, 0, picture.getWidth(), picture.getHeight()),
                    width, height, paint);
            picture.recycle();
            return out;
        }
        if (target.art == null || target.art.isRecycled()) return null;
        Bitmap art = target.art;
        if (art.getConfig() == Bitmap.Config.HARDWARE) art = art.copy(Bitmap.Config.ARGB_8888, false);
        return art == null ? null : compose(art, width, height, target);
    }

    private static Bitmap decodePicture(Context context, int width, int height) {
        File file = pictureFile(context);
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        // Still covering the screen once cropped.
        float needed = Math.max(width / (float) bounds.outWidth, height / (float) bounds.outHeight);
        while (needed * options.inSampleSize * 2 <= 1f) options.inSampleSize *= 2;
        return BitmapFactory.decodeFile(file.getPath(), options);
    }

    /** Where the sharp art goes, as {left, top, side}: whole on the screen, wherever it's put. */
    static float[] place(int width, int height, int size, int place) {
        float side = width * (size / 100f), centerY = height * (place / 100f);
        // As it has always been: the one place that isn't kept off the edges.
        if (size != ART_WIDTH || place != ART_CENTER_Y) {
            side = Math.min(side, height);
            centerY = Math.max(side / 2f, Math.min(height - side / 2f, centerY));
        }
        return new float[]{(width - side) / 2f, centerY - side / 2f, side};
    }

    private static Bitmap compose(Bitmap art, int width, int height, Target target) {
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        Rect square = centerSquare(art);
        if (target.style == STYLE_FILL) {
            drawCovering(canvas, art, square, width, height, paint);
            // Under the middle, where the sharp art would end.
            float[] at = place(width, height, ART_WIDTH, ART_CENTER_Y);
            if (target.quality != null) drawQuality(canvas, target.quality, width, at[1] + at[2]);
            return out;
        }
        Bitmap blurred = blurred(art, square);
        drawCovering(canvas, blurred, new Rect(0, 0, blurred.getWidth(), blurred.getHeight()), width, height, paint);
        blurred.recycle();
        canvas.drawColor(BACKDROP_SHADE);
        // The art itself, sharp, with rounded corners like YouTube Music's player.
        float[] at = place(width, height, target.size, target.place);
        float side = at[2];
        RectF place = new RectF(at[0], at[1], at[0] + side, at[1] + side);
        Matrix matrix = new Matrix();
        matrix.setRectToRect(new RectF(square), place, Matrix.ScaleToFit.FILL);
        BitmapShader shader = new BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shader.setLocalMatrix(matrix);
        paint.setShader(shader);
        float radius = side * 0.045f;
        canvas.drawRoundRect(place, radius, radius, paint);
        paint.setShader(null);
        if (target.quality != null) drawQuality(canvas, target.quality, width, place.bottom);
        return out;
    }

    /** The audio quality, white on a dark pill of its own (readable on any cover), just above {@code bottom}. */
    private static void drawQuality(Canvas canvas, String quality, int width, float bottom) {
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(width * QUALITY_TEXT);
        text.setColor(Color.WHITE);
        float high = text.getTextSize() * 1.9f, wide = text.measureText(quality) + text.getTextSize() * 1.6f;
        float gap = text.getTextSize() * 0.9f, middle = width / 2f;
        RectF pill = new RectF(middle - wide / 2f, bottom - gap - high, middle + wide / 2f, bottom - gap);
        Paint under = new Paint(Paint.ANTI_ALIAS_FLAG);
        under.setColor(QUALITY_UNDER);
        canvas.drawRoundRect(pill, high / 2f, high / 2f, under);
        canvas.drawText(quality, middle, pill.centerY() - (text.ascent() + text.descent()) / 2f, text);
    }

    /** The art's middle square (video thumbnails are wider than tall). */
    private static Rect centerSquare(Bitmap art) {
        int side = Math.min(art.getWidth(), art.getHeight());
        int left = (art.getWidth() - side) / 2, top = (art.getHeight() - side) / 2;
        return new Rect(left, top, left + side, top + side);
    }

    /** Draws {@code src} of {@code bitmap} over the whole canvas, cropping what doesn't fit. */
    private static void drawCovering(Canvas canvas, Bitmap bitmap, Rect src, int width, int height, Paint paint) {
        float scale = Math.max(width / (float) src.width(), height / (float) src.height());
        float w = src.width() * scale, h = src.height() * scale;
        RectF dst = new RectF((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f);
        canvas.drawBitmap(bitmap, src, dst, paint);
    }

    /** A heavily blurred copy of the art's middle square, small (it's scaled up when drawn). */
    private static Bitmap blurred(Bitmap art, Rect square) {
        final int n = 48;
        // Shrunk in two steps, so each pixel averages its area instead of sampling a point.
        Bitmap mid = Bitmap.createBitmap(n * 4, n * 4, Bitmap.Config.ARGB_8888);
        new Canvas(mid).drawBitmap(art, square, new Rect(0, 0, n * 4, n * 4), new Paint(Paint.FILTER_BITMAP_FLAG));
        Bitmap small = Bitmap.createScaledBitmap(mid, n, n, true);
        if (small != mid) mid.recycle();
        int[] pixels = new int[n * n];
        small.getPixels(pixels, 0, n, 0, 0, n, n);
        small.recycle();
        // Three box blurs each way come close to a gaussian.
        int[] scratch = new int[n * n];
        for (int pass = 0; pass < 3; pass++) {
            boxBlur(pixels, scratch, n, 4, true);
            boxBlur(scratch, pixels, n, 4, false);
        }
        Bitmap blurred = Bitmap.createBitmap(pixels, n, n, Bitmap.Config.ARGB_8888);
        // Scaled up once here too: two smooth steps leave no creases on a big screen.
        Bitmap smooth = Bitmap.createScaledBitmap(blurred, n * 4, n * 4, true);
        if (smooth != blurred) blurred.recycle();
        return smooth;
    }

    /** One box blur pass of an n by n picture, along rows or columns, edges held. */
    private static void boxBlur(int[] in, int[] out, int n, int radius, boolean rows) {
        int count = radius * 2 + 1;
        for (int line = 0; line < n; line++) {
            int r = 0, g = 0, b = 0;
            for (int k = -radius; k <= radius; k++) {
                int p = in[index(line, Math.max(0, Math.min(n - 1, k)), n, rows)];
                r += (p >> 16) & 0xFF;
                g += (p >> 8) & 0xFF;
                b += p & 0xFF;
            }
            for (int i = 0; i < n; i++) {
                out[index(line, i, n, rows)] = 0xFF000000 | (r / count) << 16 | (g / count) << 8 | (b / count);
                int leaving = in[index(line, Math.max(0, i - radius), n, rows)];
                int coming = in[index(line, Math.min(n - 1, i + radius + 1), n, rows)];
                r += ((coming >> 16) & 0xFF) - ((leaving >> 16) & 0xFF);
                g += ((coming >> 8) & 0xFF) - ((leaving >> 8) & 0xFF);
                b += (coming & 0xFF) - (leaving & 0xFF);
            }
        }
    }

    private static int index(int line, int i, int n, boolean rows) {
        return rows ? line * n + i : i * n + line;
    }

    // endregion
}
