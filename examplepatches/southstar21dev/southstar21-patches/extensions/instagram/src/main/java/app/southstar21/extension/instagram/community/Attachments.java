package app.southstar21.extension.instagram.community;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Screenshots for a bug report: picked from the gallery or files, shrunk to fit. */
final class Attachments {
    /** The photo picker (Android 13 and later); named here so it builds against any SDK. */
    private static final String ACTION_PICK_IMAGES = "android.provider.action.PICK_IMAGES";
    private static final String EXTRA_PICK_IMAGES_MAX = "android.provider.extra.PICK_IMAGES_MAX";
    private static final String TAG = "southstar21_bug_shots";
    private static final int REQUEST = 0x5b21;
    /** Where picked pictures are copied, so sending never depends on a grant that ran out. */
    private static final String DIR = "southstar21_bug_shots";
    private static final int THUMB_PX = 360;
    /** A decoded picture's longest side while shrinking, to keep the bitmap a sane size. */
    private static final int SHRINK_PX = 4096;

    private Attachments() {
    }

    static final class Shot {
        final Uri uri;
        final String name, mime;
        final long bytes;
        Bitmap thumb;

        Shot(Uri uri, String name, String mime, long bytes) {
            this.uri = uri;
            this.name = name;
            this.mime = mime;
            this.bytes = bytes;
        }
    }

    /**
     * Opens the system picker for images (gallery: the photo picker; files: open document), up to
     * {@code room} of them, and answers with the picked shots, shrunk under 10 MB, with thumbnails.
     * Nothing picked answers an empty list. The result comes back to a fragment without a view,
     * added to {@code activity} for as long as the picker is open, so no manifest change is needed.
     */
    @SuppressWarnings("deprecation")
    static void pick(Activity activity, boolean gallery, int room, Api.Callback<List<Shot>> callback) {
        if (room <= 0) {
            callback.done(new ArrayList<>(), null);
            return;
        }
        Intent intent;
        if (gallery && Build.VERSION.SDK_INT >= 33) {
            intent = new Intent(ACTION_PICK_IMAGES).setType("image/*");
            // The picker refuses a max of 1: one picture is its single mode, without the extra.
            int max = Math.min(room, pickLimit());
            if (max > 1) intent.putExtra(EXTRA_PICK_IMAGES_MAX, max);
        } else {
            intent = new Intent(gallery ? Intent.ACTION_GET_CONTENT : Intent.ACTION_OPEN_DOCUMENT)
                    .setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            if (room > 1) intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        try {
            Picker picker = new Picker();
            picker.intent = intent;
            picker.room = room;
            picker.callback = callback;
            FragmentManager fm = activity.getFragmentManager();
            Fragment old = fm.findFragmentByTag(TAG);
            android.app.FragmentTransaction t = fm.beginTransaction();
            if (old != null) t.remove(old);
            t.add(picker, TAG).commitAllowingStateLoss();
        } catch (Throwable t) {
            callback.done(null, "Couldn't open the picker. Try again.");
        }
    }

    /** The headless fragment that opens the picker and gets its answer. */
    @SuppressWarnings("deprecation")
    public static final class Picker extends Fragment {
        Intent intent;
        int room;
        Api.Callback<List<Shot>> callback;

        public Picker() {
        }

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            // Kept through a rotation while the picker is open, so the answer still has somewhere to go.
            setRetainInstance(true);
            if (callback == null || intent == null) {
                // Made again by Android after Instagram was closed: nobody is waiting for it.
                leave();
                return;
            }
            try {
                startActivityForResult(intent, REQUEST);
            } catch (Throwable t) {
                answer(null, "Couldn't open the picker. Try the other button.");
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            if (requestCode != REQUEST) return;
            Activity activity = getActivity();
            if (resultCode != Activity.RESULT_OK || data == null || activity == null) {
                answer(new ArrayList<>(), null);
                return;
            }
            List<Uri> uris = new ArrayList<>();
            ClipData clip = data.getClipData();
            for (int i = 0; clip != null && i < clip.getItemCount(); i++) {
                Uri uri = clip.getItemAt(i).getUri();
                if (uri != null && !uris.contains(uri)) uris.add(uri);
            }
            if (uris.isEmpty() && data.getData() != null) uris.add(data.getData());
            while (uris.size() > room) uris.remove(uris.size() - 1);
            Api.Callback<List<Shot>> waiting = callback;
            callback = null;
            leave();
            if (waiting == null) return;
            Context app = activity.getApplicationContext();
            Api.async(() -> load(app, uris), waiting);
        }

        private void answer(List<Shot> shots, String error) {
            Api.Callback<List<Shot>> waiting = callback;
            callback = null;
            leave();
            if (waiting != null) waiting.done(shots, error);
        }

        private void leave() {
            try {
                if (isAdded()) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            } catch (Throwable ignored) {
                // The activity is going anyway.
            }
        }
    }

    /** How many pictures the photo picker lets you choose at once. */
    private static int pickLimit() {
        try {
            Object limit = android.provider.MediaStore.class.getMethod("getPickImagesMaxLimit").invoke(null);
            return limit instanceof Integer ? (Integer) limit : Bugs.MAX_SHOTS;
        } catch (Throwable t) {
            return Bugs.MAX_SHOTS;
        }
    }

    // region Reading what was picked

    /** Copies each picture into the cache, shrunk if it's too big or a kind GitHub won't show. */
    private static List<Shot> load(Context context, List<Uri> uris) throws Api.Failure {
        File dir = new File(context.getCacheDir(), DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new Api.Failure(0, "Couldn't add the pictures. Try again.");
        clean(dir, 24 * 60 * 60 * 1000L);
        ContentResolver resolver = context.getContentResolver();
        List<Shot> shots = new ArrayList<>();
        int failed = 0;
        for (int i = 0; i < uris.size(); i++) {
            try {
                Shot shot = load(resolver, uris.get(i), dir, i);
                if (shot != null) shots.add(shot);
                else failed++;
            } catch (Throwable t) {
                failed++;
            }
        }
        if (shots.isEmpty() && failed > 0) {
            throw new Api.Failure(0, failed == 1 ? "That picture couldn't be read. Try another."
                    : "Those pictures couldn't be read. Try others.");
        }
        return shots;
    }

    private static Shot load(ContentResolver resolver, Uri uri, File dir, int index) throws IOException {
        String name = null;
        long size = -1;
        try (Cursor c = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE},
                null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int s = c.getColumnIndex(OpenableColumns.SIZE);
                if (n >= 0 && !c.isNull(n)) name = c.getString(n);
                if (s >= 0 && !c.isNull(s)) size = c.getLong(s);
            }
        } catch (Throwable ignored) {
            // Read from the picture itself below.
        }
        String mime = resolver.getType(uri);
        mime = mime == null ? "" : mime.toLowerCase(Locale.US);
        if ("image/jpg".equals(mime)) mime = "image/jpeg";
        if (name == null || name.trim().isEmpty()) name = "Screenshot " + (index + 1);
        String stamp = System.currentTimeMillis() + "-" + index;

        boolean kept = "image/png".equals(mime) || "image/jpeg".equals(mime) || "image/webp".equals(mime);
        // A photo its EXIF turns is saved again the right way up below: without the EXIF it'd lie sideways.
        if (kept && "image/jpeg".equals(mime) && rotation(resolver, uri) != 0) kept = false;
        if (kept && size <= Bugs.MAX_SHOT_BYTES) {
            File file = new File(dir, "shot-" + stamp + "." + ext(mime));
            if (copy(resolver, uri, file) && stripMetadata(file, mime)) {
                Bitmap thumb = thumbnail(file);
                if (thumb == null) {
                    // Says it's an image but isn't one.
                    delete(file);
                    return null;
                }
                Shot shot = new Shot(Uri.fromFile(file), name, mime, file.length());
                shot.thumb = thumb;
                return shot;
            }
            delete(file);
        }
        // Too big, turned, unreadable metadata, or HEIC, GIF and the like: a JPEG under the limit, saved
        // again from the pixels alone, so it carries no metadata either.
        File file = new File(dir, "shot-" + stamp + ".jpg");
        if (!shrink(resolver, uri, file)) {
            delete(file);
            return null;
        }
        Shot shot = new Shot(Uri.fromFile(file), name, "image/jpeg", file.length());
        shot.thumb = thumbnail(file);
        return shot;
    }

    /** Copies the picture; false if it turns out over the limit (sizes reported can be wrong). */
    private static boolean copy(ContentResolver resolver, Uri uri, File to) throws IOException {
        try (InputStream in = resolver.openInputStream(uri); OutputStream out = new FileOutputStream(to)) {
            if (in == null) throw new IOException("Can't open " + uri);
            byte[] buf = new byte[64 * 1024];
            long total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > Bugs.MAX_SHOT_BYTES) return false;
                out.write(buf, 0, n);
            }
            return total > 0;
        }
    }

    /**
     * Takes the picture's metadata out of the copy (where and when it was taken, the phone), the
     * pixels as they were; false if it can't be read that way.
     */
    private static boolean stripMetadata(File file, String mime) {
        try {
            byte[] bytes = new byte[(int) file.length()];
            try (InputStream in = new java.io.FileInputStream(file)) {
                int at = 0, n;
                while (at < bytes.length && (n = in.read(bytes, at, bytes.length - at)) > 0) at += n;
                if (at != bytes.length) return false;
            }
            byte[] clean = Metadata.strip(bytes, mime);
            if (clean == null) return false;
            if (clean.length == bytes.length) return true;
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(clean);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Decodes smaller, turns it the right way up and saves a JPEG, halving again until it fits. */
    private static boolean shrink(ContentResolver resolver, Uri uri, File to) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) return false;
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false;
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > SHRINK_PX) sample *= 2;
        int degrees = rotation(resolver, uri);
        for (int attempt = 0; attempt < 4; attempt++, sample *= 2) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            Bitmap bitmap;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in == null) return false;
                bitmap = BitmapFactory.decodeStream(in, null, options);
            } catch (OutOfMemoryError e) {
                continue;
            }
            if (bitmap == null) return false;
            if (degrees != 0) {
                Matrix m = new Matrix();
                m.postRotate(degrees);
                try {
                    Bitmap turned = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
                    if (turned != bitmap) bitmap.recycle();
                    bitmap = turned;
                } catch (OutOfMemoryError ignored) {
                    // Sideways is better than nothing.
                }
            }
            try (OutputStream out = new FileOutputStream(to)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out);
            } finally {
                bitmap.recycle();
            }
            if (to.length() > 0 && to.length() <= Bugs.MAX_SHOT_BYTES) return true;
        }
        return false;
    }

    /** A photo's EXIF turn, which is lost once it's saved again. */
    private static int rotation(ContentResolver resolver, Uri uri) {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) return 0;
            int o = new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_90) return 90;
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_180) return 180;
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_270) return 270;
        } catch (Throwable ignored) {
            // As it is.
        }
        return 0;
    }

    /** A small copy for the form, or null if the file isn't a picture. */
    private static Bitmap thumbnail(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= THUMB_PX) sample *= 2;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getPath(), options);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String ext(String mime) {
        return "image/png".equals(mime) ? "png" : "image/webp".equals(mime) ? "webp" : "jpg";
    }

    // endregion

    // region Cleaning up

    /** Deletes the copies of {@code shots}, once they're sent or no longer wanted. */
    static void forget(List<Shot> shots) {
        if (shots == null) return;
        for (Shot shot : shots) {
            if (shot == null || shot.uri == null || !"file".equals(shot.uri.getScheme())) continue;
            String path = shot.uri.getPath();
            // Only ever the copies made here.
            if (path != null && path.contains("/" + DIR + "/")) delete(new File(path));
        }
    }

    /**
     * Copies of forms that were left, when a new one starts: none of them can be sent any more.
     * Not the last half hour's, which a send still under way may be reading.
     */
    static void forgetLeftOver(Context context) {
        try {
            clean(new File(context.getCacheDir(), DIR), 30 * 60 * 1000L);
        } catch (Throwable ignored) {
            // Cleared with the cache.
        }
    }

    /** Copies older than {@code ageMs}: a report that was never sent. */
    private static void clean(File dir, long ageMs) {
        File[] files = dir.listFiles();
        if (files == null) return;
        long old = System.currentTimeMillis() - ageMs;
        for (File f : files) if (f.lastModified() < old) delete(f);
    }

    private static void delete(File file) {
        try {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        } catch (Throwable ignored) {
            // Cleared with the cache.
        }
    }

    // endregion
}
