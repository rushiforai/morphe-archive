package app.morphe.extension.syncforreddit.ui.images;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Point;
import android.net.Uri;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.search.NativeLens;

/**
 * Lets a picture be dragged out of the viewer into another app.
 *
 * <p>A long press on the picture already belongs to Sync: it shows or hides the viewer's
 * controls. So a long press still does exactly that, and only if the finger then moves is the
 * picture picked up, with the controls put back as they were. Most useful beside another app in
 * split screen or on a foldable, where it can be dropped into a message or a folder.
 *
 * <p>The viewer decodes the picture from a file in Sync's own cache, which no other app can read.
 * It is copied into the external cache, which the app's file provider publishes, and handed over
 * as a content address with a read grant, the same way {@link NativeLens} hands one to Lens.
 *
 * @noinspection unused
 */
public final class PictureDrag {
    /** The folder in the external cache the picture is copied into, emptied on each drag. */
    private static final String FOLDER = "sync_up_dragged";

    /** The longest side of the picture drawn under the finger while dragging. */
    private static final int SHADOW_SIDE = 360;

    private PictureDrag() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** In place of the viewer's {@code setOnLongClickListener} on a still picture. */
    @SuppressLint("ClickableViewAccessibility")
    public static void listen(View picture, @Nullable View.OnLongClickListener sync) {
        if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            picture.setOnLongClickListener(sync);
            return;
        }
        final float[] pressedAt = new float[2];
        final boolean[] armed = {false};
        final int slop = ViewConfiguration.get(picture.getContext()).getScaledTouchSlop() * 2;

        picture.setOnLongClickListener(view -> {
            armed[0] = true;
            return sync == null || sync.onLongClick(view);
        });
        picture.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressedAt[0] = event.getX();
                    pressedAt[1] = event.getY();
                    armed[0] = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (armed[0] && Math.hypot(event.getX() - pressedAt[0],
                            event.getY() - pressedAt[1]) > slop) {
                        armed[0] = false;
                        if (pickUp(view)) {
                            // The long press showed or hid the controls; a drag is not that.
                            if (sync != null) sync.onLongClick(view);
                            return true;
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    armed[0] = false;
                    break;
            }
            return false;
        });
    }

    @SuppressLint("NewApi")
    private static boolean pickUp(View view) {
        try {
            Context context = view.getContext();
            File original = sourceOf(view);
            if (original == null) {
                Logger.printInfo(() -> "drag: the picture has no file to hand over");
                return false;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(original.getPath(), bounds);
            String kind = bounds.outMimeType == null ? "image/jpeg" : bounds.outMimeType;

            File copy = copied(context, original, kind);
            Uri address = copy == null ? null : NativeLens.shareable(context, copy);
            if (address == null) {
                Logger.printInfo(() -> "drag: the picture could not be published");
                return false;
            }
            ClipData clip = new ClipData(new ClipDescription("Picture", new String[]{kind}),
                    new ClipData.Item(address));
            boolean started = view.startDragAndDrop(clip, new Shadow(view, original, bounds),
                    null, View.DRAG_FLAG_GLOBAL | View.DRAG_FLAG_GLOBAL_URI_READ);
            if (started) {
                app.morphe.extension.syncforreddit.ui.haptics.Haptics.perform(view,
                        app.morphe.extension.syncforreddit.ui.haptics.Haptics.DRAG_START,
                        app.morphe.extension.syncforreddit.ui.haptics.Haptics.DRAG_OUT);
            }
            Logger.printInfo(() -> "drag: picked up " + kind + ": " + started);
            return started;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "drag: could not pick the picture up: " + ex);
            return false;
        }
    }

    /** @return The file the viewer is showing, read off its own address by type. */
    @Nullable
    static File sourceOf(View view) {
        for (Class<?> type = view.getClass(); type != null && type != View.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != Uri.class) continue;
                try {
                    field.setAccessible(true);
                    Uri address = (Uri) field.get(view);
                    if (address != null && "file".equals(address.getScheme())
                            && address.getPath() != null) {
                        File file = new File(address.getPath());
                        if (file.isFile()) return file;
                    }
                } catch (Throwable ignored) {
                    // Another field of the same type; keep looking.
                }
            }
        }
        return null;
    }

    /** @return A copy where the file provider publishes it, named for what it is. */
    @Nullable
    private static File copied(Context context, File original, String kind) throws Exception {
        File cache = context.getExternalCacheDir();
        if (cache == null) return null;
        File folder = new File(cache, FOLDER);
        File[] left = folder.listFiles();
        if (left != null) {
            for (File old : left) old.delete();
        }
        if (!folder.isDirectory() && !folder.mkdirs()) return null;

        String ending = kind.startsWith("image/") ? kind.substring(6) : "jpg";
        if (ending.equals("jpeg")) ending = "jpg";
        File copy = new File(folder, "picture." + ending);
        try (InputStream in = new java.io.FileInputStream(original);
             OutputStream out = new FileOutputStream(copy)) {
            byte[] block = new byte[64 * 1024];
            int read;
            while ((read = in.read(block)) > 0) out.write(block, 0, read);
        }
        return copy;
    }

    /** The picture itself, small, under the finger. */
    private static final class Shadow extends View.DragShadowBuilder {
        @Nullable private final Bitmap small;

        Shadow(View view, File original, BitmapFactory.Options bounds) {
            super(view);
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            BitmapFactory.Options sampled = new BitmapFactory.Options();
            sampled.inSampleSize = 1;
            while (longest / (sampled.inSampleSize * 2) >= SHADOW_SIDE) sampled.inSampleSize *= 2;
            Bitmap decoded = BitmapFactory.decodeFile(original.getPath(), sampled);
            if (decoded != null) {
                float scale = (float) SHADOW_SIDE / Math.max(decoded.getWidth(), decoded.getHeight());
                small = Bitmap.createScaledBitmap(decoded,
                        Math.max(1, Math.round(decoded.getWidth() * Math.min(1f, scale))),
                        Math.max(1, Math.round(decoded.getHeight() * Math.min(1f, scale))), true);
            } else {
                small = null;
            }
        }

        @Override
        public void onProvideShadowMetrics(Point size, Point touch) {
            if (small == null) {
                super.onProvideShadowMetrics(size, touch);
                return;
            }
            size.set(small.getWidth(), small.getHeight());
            touch.set(small.getWidth() / 2, small.getHeight() / 2);
        }

        @Override
        public void onDrawShadow(Canvas canvas) {
            if (small == null) {
                super.onDrawShadow(canvas);
                return;
            }
            canvas.drawBitmap(small, 0, 0, null);
        }
    }
}
