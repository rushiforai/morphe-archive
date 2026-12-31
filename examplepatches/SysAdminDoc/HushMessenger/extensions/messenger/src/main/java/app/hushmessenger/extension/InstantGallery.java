package app.hushmessenger.extension;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.Toast;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Sends a photo from the gallery as an Instant (#161). A press of the Instants shutter makes Messenger open a photo
 * operation and then start the camera's capture for it. With the switch on, the patch asks [shutter] before the capture
 * starts. It holds the operation and opens the gallery, so nothing is photographed (#375), and once a photo is picked it
 * hands the pick to Messenger's own sender, the one Messenger answers a waiting photo with when the camera closes.
 *
 * That sender is why the press is held this way. Opening the gallery closes the camera, and Messenger then answers every
 * photo still waiting with a frame of the camera's preview. [answer] keeps the held operation out of that, and a
 * back-out runs the sender with a failing read, which is Messenger's own drop of a capture it couldn't use, so nothing
 * is sent and the shutter is free.
 */
public final class InstantGallery {
    static final String KEY = "instant_gallery";
    private static final String TAG = "HushMessenger";
    /** The longest side a pick is decoded to, and the most a fitted pick is ever given. */
    static final int MAX_EDGE = 2048;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** One held press of the shutter: the Instants screen's controller and the photo operation it opened. */
    static final class Press {
        final Object owner, operation;

        Press(Object owner, Object operation) {
            this.owner = owner;
            this.operation = operation;
        }
    }

    /** The press waiting on the gallery. */
    private static Press held;
    /** The thread handing a held press its pick, so [answer] lets Messenger's sender run for it. */
    private static Thread sending;
    /** The thread dropping a held press. Its photo read fails. */
    private static Thread cancelling;

    /** One worker that decodes picks off the main thread. */
    static Executor work = background();
    /** Where held presses are answered: Messenger's sender posts its result from the thread it runs on. Tests swap it. */
    static Executor main = MAIN::post;

    private InstantGallery() {}

    private static Executor background() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), task -> {
            Thread thread = new Thread(task, "HushInstantGallery");
            thread.setDaemon(true);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    static synchronized void resetForTests() {
        held = null;
        sending = cancelling = null;
    }

    static synchronized boolean holding() { return held != null; }

    /**
     * Asked at the top of the shutter's capture, with Messenger's photo operation already open. 1 holds the press for the
     * gallery and the capture never starts. 0 lets the camera take the photo as it always does.
     *
     * With the gallery button chosen (#427), only the press the button made goes to the gallery, and a press of the
     * shutter itself is the camera's. The button's press never gets a 0: one that can't reach the gallery is dropped
     * instead, so a tap on the gallery button never sends a photo from the camera.
     */
    public static int shutter(Object owner, Object operation) {
        boolean button = InstantGalleryButton.takeArm();
        try {
            Press abandoned;
            synchronized (InstantGallery.class) {
                if (!Settings.enabled(KEY) || (!button && InstantGalleryButton.chosen())) {
                    drop();
                    return button ? stop(owner, operation) : 0;
                }
                abandoned = held;
                held = null;
            }
            // A press the gallery never answered (the pick screen was killed) gets dropped, so its slot frees up.
            if (abandoned != null) main.execute(() -> cancel(abandoned));
            Context context = Settings.appContext;
            Intent screen = context == null ? null : screenIntent(context);
            if (screen == null) {
                say(context, "gallery_missing");
                return button ? stop(owner, operation) : 0;
            }
            if (owner == null || operation == null || sender(owner.getClass(), operation) == null)
                throw new IllegalStateException("Messenger's Instant sender is gone");
            synchronized (InstantGallery.class) { held = new Press(owner, operation); }
            try {
                context.startActivity(screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException | SecurityException refused) {
                synchronized (InstantGallery.class) { held = null; }
                say(context, "gallery_missing");
                return button ? stop(owner, operation) : 0;
            }
            Log.i(TAG, button ? "instant_gallery: held the gallery button's press of the shutter and opened the gallery"
                : "instant_gallery: held the shutter before the camera's capture and opened the gallery");
            return 1;
        } catch (RuntimeException error) {
            synchronized (InstantGallery.class) { held = null; }
            Settings.hookFailedPrivately(KEY, "Couldn't open the gallery for an Instant", error);
            return button ? stop(owner, operation) : 0;
        }
    }

    /**
     * The gallery button's press when the gallery can't take it: 1, so the camera never starts, and the operation is
     * dropped through Messenger's own catch, as a back-out from the gallery is. Without a sender to drop it through, the
     * press stays held, which keeps the camera's preview frame from going out for it when the camera closes.
     */
    private static int stop(Object owner, Object operation) {
        try {
            if (owner == null || operation == null) return 1;
            Press press = new Press(owner, operation);
            if (sender(owner.getClass(), operation) != null) {
                main.execute(() -> cancel(press));
            } else {
                synchronized (InstantGallery.class) { held = press; }
            }
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailedPrivately(KEY, "Couldn't drop the gallery button's press", error);
        }
        return 1;
    }

    /**
     * Asked at the top of Messenger's sender. 1 for the operation a press is holding while the gallery is open, which
     * Messenger would otherwise answer with a frame of the camera's preview as the camera closes. 0 for everything else,
     * this class's own pick and drop included.
     */
    public static int answer(Object operation) {
        try {
            Thread current = Thread.currentThread();
            boolean keep;
            synchronized (InstantGallery.class) {
                keep = held != null && held.operation == operation && current != sending && current != cancelling;
            }
            if (keep) Log.i(TAG, "instant_gallery: kept the held Instant from the camera's preview while the gallery is open");
            return keep ? 1 : 0;
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Couldn't check a held Instant", error);
            return 0;
        }
    }

    /**
     * Each photo read where Messenger builds an Instant. A run that drops its press fails here, inside the sender's own
     * catch. Every other read gets its photo back as it is.
     */
    public static Bitmap frame(Bitmap photo) {
        synchronized (InstantGallery.class) {
            if (Thread.currentThread() == cancelling) throw new IllegalStateException("the gallery closed without a pick");
        }
        return photo;
    }

    /** The pick screen when Android knows it under this package's own name and a gallery app answers a photo pick, otherwise null. */
    static Intent screenIntent(Context context) {
        if (pickIntent(context) == null) return null;
        String own = context.getPackageName();
        Intent intent = new Intent().setClassName(own, InstantPickActivity.class.getName());
        ResolveInfo screen = context.getPackageManager().resolveActivity(intent, 0);
        // A Root Mount install keeps the stock manifest, so the screen isn't there and the camera takes the photo.
        if (screen == null || screen.activityInfo == null || !own.equals(screen.activityInfo.packageName)) return null;
        return intent;
    }

    /** A photo pick when a gallery app answers one, else a get-content for a photo, else null. One photo, never a video. */
    @android.annotation.SuppressLint("QueryPermissionsNeeded")
    static Intent pickIntent(Context context) {
        if (context == null) return null;
        PackageManager packages = context.getPackageManager();
        Intent photo = new Intent(Intent.ACTION_PICK).setType("image/*");
        if (packages.resolveActivity(photo, PackageManager.MATCH_DEFAULT_ONLY) != null) return photo;
        Intent content = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
        return packages.resolveActivity(content, PackageManager.MATCH_DEFAULT_ONLY) != null ? content : null;
    }

    /**
     * The pick screen's answer: the photo is decoded on the worker, then handed to the held press on the main thread.
     * [done] runs after, so the pick screen (whose read grant the decode needs) stays until then.
     */
    static void picked(Context context, Uri uri, Runnable done) {
        work.execute(() -> {
            Bitmap photo;
            try {
                photo = fitted(decode(context, uri));
            } catch (IOException | RuntimeException | OutOfMemoryError unreadable) {
                if (!(unreadable instanceof IOException)) Settings.hookFailedPrivately(KEY, "Couldn't read the picked photo", unreadable);
                say(context, "gallery_failed");
                main.execute(() -> {
                    try {
                        Press press = take();
                        if (press != null) cancel(press);
                    } finally {
                        done.run();
                    }
                });
                return;
            }
            main.execute(() -> {
                try {
                    Press press = take();
                    // The switch can go off, or Pause come on, while the gallery is open.
                    if (press == null || !Settings.wouldUse(KEY)) {
                        photo.recycle();
                        if (press != null) cancel(press);
                        return;
                    }
                    send(press, photo, false);
                } finally {
                    done.run();
                }
            });
        });
    }

    /** The pick screen closed with nothing picked: the held press is dropped and the shutter frees up. */
    static void canceled() {
        Press press = take();
        if (press != null) main.execute(() -> cancel(press));
    }

    private static synchronized Press take() {
        Press press = held;
        held = null;
        return press;
    }

    /** Off or paused: nothing is held. A held press is dropped through Messenger's own catch. */
    private static void drop() {
        Press press = held;
        held = null;
        if (press != null) main.execute(() -> cancel(press));
    }

    private static void cancel(Press press) { send(press, Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888), true); }

    /** Runs Messenger's sender on this thread with [photo] for [press]'s operation. A drop's photo read fails. */
    private static void send(Press press, Bitmap photo, boolean cancel) {
        Thread current = Thread.currentThread();
        synchronized (InstantGallery.class) {
            if (cancel) cancelling = current;
            else sending = current;
        }
        try {
            Method sender = sender(press.owner.getClass(), press.operation);
            if (sender == null) throw new IllegalStateException("Messenger's Instant sender is gone");
            sender.setAccessible(true);
            Object answered = sender.invoke(press.owner, photo, press.operation);
            Log.i(TAG, cancel ? "instant_gallery: dropped the held Instant, nothing was sent"
                : "instant_gallery: handed the picked photo to Messenger's sender (" + answered + ")");
        } catch (InvocationTargetException failed) {
            Settings.hookFailedPrivately(KEY, "The Instant didn't go out", failed.getCause() != null ? failed.getCause() : failed);
        } catch (ReflectiveOperationException | RuntimeException failed) {
            Settings.hookFailedPrivately(KEY, "Couldn't hand the photo to Messenger", failed);
        } finally {
            synchronized (InstantGallery.class) {
                if (cancel) cancelling = null;
                else sending = null;
            }
        }
    }

    /**
     * Messenger's sender on [type] or a superclass: the one instance method taking a Bitmap and something [operation]
     * fits that returns a boolean. Null when there isn't exactly one.
     */
    static Method sender(Class<?> type, Object operation) {
        Method found = null;
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            for (Method method : at.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (Modifier.isStatic(method.getModifiers()) || method.getReturnType() != boolean.class || parameters.length != 2 ||
                    parameters[0] != Bitmap.class || !parameters[1].isInstance(operation)) continue;
                if (found != null) return null;
                found = method;
            }
        }
        return found;
    }

    /** The picked photo, upright and no bigger than MAX_EDGE on its long side. */
    static Bitmap decode(Context context, Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = open(context, uri)) { BitmapFactory.decodeStream(input, null, bounds); }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new IOException("not a picture");
        if ((long) bounds.outWidth * bounds.outHeight > AutoReplyPicture.MAX_SOURCE_PIXELS) throw new IOException("too many pixels");
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream input = open(context, uri)) {
            orientation = new ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (IOException | RuntimeException noExif) {
            // A photo without readable EXIF goes out as it decodes.
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = AutoReplyPicture.sample(bounds.outWidth, bounds.outHeight, MAX_EDGE);
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decoded;
        try (InputStream input = open(context, uri)) { decoded = BitmapFactory.decodeStream(input, null, options); }
        if (decoded == null) throw new IOException("not a picture");
        Bitmap upright = AutoReplyPicture.upright(decoded, orientation);
        if (upright != decoded) decoded.recycle();
        return upright;
    }

    private static InputStream open(Context context, Uri uri) throws IOException {
        InputStream input = context.getContentResolver().openInputStream(uri);
        if (input == null) throw new IOException("the photo can't be opened");
        return input;
    }

    /** [pick] in the shape of the camera's preview, which fills the screen upright. Recycles [pick]. */
    static Bitmap fitted(Bitmap pick) {
        DisplayMetrics screen = Resources.getSystem().getDisplayMetrics();
        int shortSide = Math.min(screen.widthPixels, screen.heightPixels), longSide = Math.max(screen.widthPixels, screen.heightPixels);
        return fitted(pick, shortSide, longSide);
    }

    /**
     * [pick] cut to a [width] by [height] shape from its middle and sized like it (never over MAX_EDGE), as a new
     * ARGB_8888 bitmap Messenger can square, copy or recycle like a photo of its own. Recycles [pick].
     */
    static Bitmap fitted(Bitmap pick, int width, int height) {
        if (width <= 0 || height <= 0) {
            width = pick.getWidth();
            height = pick.getHeight();
        }
        int longest = Math.max(width, height);
        if (longest > MAX_EDGE) {
            width = Math.max(1, Math.round(width * (float) MAX_EDGE / longest));
            height = Math.max(1, Math.round(height * (float) MAX_EDGE / longest));
        }
        // The largest middle part of the pick with the target's shape.
        Rect from;
        if ((long) pick.getWidth() * height > (long) pick.getHeight() * width) {
            int cut = (int) ((long) pick.getHeight() * width / height);
            from = new Rect((pick.getWidth() - cut) / 2, 0, (pick.getWidth() - cut) / 2 + cut, pick.getHeight());
        } else {
            int cut = (int) ((long) pick.getWidth() * height / width);
            from = new Rect(0, (pick.getHeight() - cut) / 2, pick.getWidth(), (pick.getHeight() - cut) / 2 + cut);
        }
        Bitmap shaped = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        new Canvas(shaped).drawBitmap(pick, from, new Rect(0, 0, width, height), new Paint(Paint.FILTER_BITMAP_FLAG));
        pick.recycle();
        return shaped;
    }

    static void say(Context context, String message) {
        if (context == null) return;
        MAIN.post(() -> Toast.makeText(context, new SettingsText(context).get(message), Toast.LENGTH_LONG).show());
    }
}
