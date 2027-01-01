package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@SuppressWarnings("deprecation")
public final class SmartPlaylistArtwork extends Fragment {
    private static final String TAG = "VoidhackSmartPlaylistArtwork";
    private static final String STORAGE = "voidhack_smart_artwork";
    private static final int PICK = 0x5643;
    private static final int MAX_BYTES = 32 * 1024 * 1024;
    private static final int SIZE = 1024;
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, String> accents = new ConcurrentHashMap<>();
    // Main thread only. A reset or newer selection invalidates an unfinished import.
    private static final Map<String, Object> imports = new ConcurrentHashMap<>();
    private static final Map<String, AtomicLong> generations = new ConcurrentHashMap<>();

    private static long bump(String id) {
        return generations.computeIfAbsent(id, ignored -> new AtomicLong()).incrementAndGet();
    }

    static long generation(String id) {
        return generations.getOrDefault(id, new AtomicLong()).get();
    }

    static long bumpGeneration(String id) { return bump(id); }

    private String pendingId;
    private Runnable pendingChanged;

    static void pick(Activity activity, SmartPlaylist rule, Runnable changed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        FragmentManager manager = activity.getFragmentManager();
        SmartPlaylistArtwork picker = (SmartPlaylistArtwork) manager.findFragmentByTag(TAG);
        if (picker == null) picker = new SmartPlaylistArtwork();
        if (picker.pendingId != null) return;
        bump(rule.id);
        try {
            if (!picker.isAdded()) manager.beginTransaction().add(picker, TAG).commitNow();
            picker.pendingId = rule.id;
            picker.pendingChanged = changed;
            picker.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), PICK);
        } catch (RuntimeException error) {
            picker.pendingId = null;
            picker.pendingChanged = null;
            failed(activity, error);
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) pendingId = state.getString("id");
    }

    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("id", pendingId);
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK) return;
        String id = pendingId;
        Runnable changed = pendingChanged;
        pendingId = null;
        pendingChanged = null;
        Activity activity = getActivity();
        if (activity == null || id == null || result != Activity.RESULT_OK) return;
        Context context = activity.getApplicationContext();
        Uri uri = data == null ? null : data.getData();
        if (uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            failed(context, new IOException("Missing image document"));
            return;
        }
        submit(context, activity, id, () -> prepare(context, uri), true, null,
                generations.getOrDefault(id, new AtomicLong()).get(), changed);
    }

    private interface ImageSource {
        File stage() throws IOException;
    }

    /** Takes ownership of the bitmap. Call on the main thread with a dedicated render. */
    static void publishBitmap(Context context, String id, Bitmap bitmap, Runnable changed) {
        publishBitmap(context, id, bitmap, null, changed);
    }

    static void publishBitmap(Context context, String id, Bitmap bitmap, SmartPlaylist.CoverStyle style,
                              Runnable changed) {
        publishBitmap(context, id, bitmap, style, style != null, changed);
    }

    static void publishBitmap(Context context, String id, Bitmap bitmap, SmartPlaylist.CoverStyle style,
                              boolean updateCover, Runnable changed) {
        Context app = context.getApplicationContext();
        Activity activity = context instanceof Activity ? (Activity) context : null;
        long generation = bump(id);
        submit(app, activity, id, () -> {
            try {
                return stageJpeg(app, bitmap);
            } finally {
                bitmap.recycle();
            }
        }, updateCover, style, generation, changed);
    }

    private static void submit(Context context, Activity activity, String id, ImageSource source, Runnable changed) {
        submit(context, activity, id, source, false, null,
                generations.getOrDefault(id, new AtomicLong()).get(), changed);
    }

    private static void submit(Context context, Activity activity, String id, ImageSource source,
                               boolean updateCover, SmartPlaylist.CoverStyle style, long generation,
                               Runnable changed) {
        Object token = new Object();
        imports.put(id, token);
        WORKER.execute(() -> {
            try {
                File staged = source.stage();
                boolean posted = MAIN.post(() -> {
                    try {
                        if (!imports.remove(id, token) || generations.getOrDefault(id, new AtomicLong()).get() != generation
                                || !publish(context, id, staged, updateCover, style)) return;
                    } catch (IOException | RuntimeException error) {
                        failed(context, error);
                        return;
                    } finally {
                        staged.delete();
                    }
                    if (changed != null && (activity == null || (!activity.isDestroyed() && !activity.isFinishing()))) {
                        changed.run();
                    } else {
                        // A restored picker has the rule ID but no callback to the original screen.
                        SmartPlaylistStore.artworkChanged();
                    }
                });
                if (!posted) staged.delete();
            } catch (IOException | RuntimeException | OutOfMemoryError error) {
                MAIN.post(() -> {
                    if (imports.remove(id, token)) failed(context, error);
                });
            }
        });
    }

    private static SharedPreferences artwork(Context context) {
        return context.getSharedPreferences(STORAGE, Context.MODE_PRIVATE);
    }

    static File file(Context context, String id) {
        String name = artwork(context).getString(id, null);
        if (name == null || name.contains("/") || !name.endsWith(".jpg")) return null;
        File image = new File(new File(context.getFilesDir(), STORAGE), name);
        return image.isFile() ? image : null;
    }

    // Only the results worker decodes artwork. Every published square has a unique filename.
    static String accentColor(Context context, String id) {
        File image = file(context, id);
        if (image == null) return null;
        String name = image.getName();
        String cached = accents.get(name);
        if (cached != null) return cached;
        Bitmap sample = null;
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(image.getPath(), options);
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, Integer.highestOneBit(options.outWidth / 64));
            sample = BitmapFactory.decodeFile(image.getPath(), options);
            if (sample == null) return null;
            int width = sample.getWidth(), height = sample.getHeight();
            int[] pixels = new int[width * height];
            sample.getPixels(pixels, 0, width, 0, 0, width, height);
            String accent = SmartPlaylistCoverPalette.extractAccentFromPixels(pixels, width, height);
            if (accent != null) accents.put(name, accent);
            if (!image.equals(file(context, id))) accents.remove(name);
            return accent;
        } catch (RuntimeException | OutOfMemoryError error) {
            PatchLog.w(TAG, "Cannot sample cover", error);
            return null;
        } finally {
            if (sample != null) sample.recycle();
        }
    }

    private static File portraits(Context context) {
        return new File(new File(context.getFilesDir(), STORAGE), "portrait");
    }

    static File ensurePortrait(Context context, SmartPlaylist rule) {
        if (rule.cover == null) return null;
        File square = file(context, rule.id);
        if (square == null) return null;
        File staged = null;
        Bitmap portrait = null;
        try {
            String key = rule.id + ":" + rule.cover.expression + ":" + rule.cover.colors + ":" + rule.name;
            File directory = portraits(context);
            File target = new File(directory, square.getName() + "-"
                    + UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)) + ".jpg");
            if (target.isFile() && target.length() > 0) return target;
            if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) return null;
            portrait = SmartPlaylistCoverRenderer.renderPortrait(context, rule.cover.expression,
                    rule.cover.colors, rule.name, 1080, 1440);
            staged = stageJpeg(context, portrait);
            if (!staged.renameTo(target)) throw new IOException("Cannot publish portrait");
            if (!square.equals(file(context, rule.id))) {
                target.delete();
                return null;
            }
            deletePortraits(context, square.getName(), target);
            return target;
        } catch (IOException | RuntimeException | LinkageError | OutOfMemoryError error) {
            PatchLog.w(TAG, "Cannot render portrait", error);
            return null;
        } finally {
            if (portrait != null) portrait.recycle();
            if (staged != null) staged.delete();
        }
    }

    private static void deletePortraits(Context context, String name, File keep) {
        File[] files = portraits(context).listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.getName().startsWith(name + "-") && !file.equals(keep)) file.delete();
        }
    }

    private static void discard(Context context, String name) {
        if (name == null || name.contains("/") || !name.endsWith(".jpg")) return;
        accents.remove(name);
        deletePortraits(context, name, null);
        new File(new File(context.getFilesDir(), STORAGE), name).delete();
    }

    static void remove(Context context, String id) {
        bump(id);
        imports.remove(id);
        String previous = artwork(context).getString(id, null);
        artwork(context).edit().remove(id).apply();
        discard(context, previous);
    }

    // Restore publishes on the main thread after writing the rules. Caller cleans up unclaimed staging files.
    static boolean publishStaged(Context context, String id, File staged) throws IOException {
        imports.remove(id);
        return publish(context, id, staged);
    }

    static void pruneOrphans(Context context, Set<String> keepIds) {
        imports.keySet().retainAll(keepIds);
        SharedPreferences prefs = artwork(context);
        SharedPreferences.Editor editor = prefs.edit();
        Set<String> keepFiles = new HashSet<>();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (keepIds.contains(entry.getKey()) && entry.getValue() instanceof String) {
                keepFiles.add((String) entry.getValue());
            } else {
                editor.remove(entry.getKey());
            }
        }
        editor.apply();
        accents.keySet().retainAll(keepFiles);
        File[] cached = portraits(context).listFiles();
        if (cached != null) for (File portrait : cached) {
            String name = portrait.getName();
            int end = name.indexOf(".jpg-");
            if (end >= 0 && !keepFiles.contains(name.substring(0, end + 4))) portrait.delete();
        }
        File[] files = new File(context.getFilesDir(), STORAGE).listFiles();
        if (files == null) return;
        for (File file : files) {
            String name = file.getName();
            if (name.endsWith(".jpg") && !keepFiles.contains(name) && file.isFile()) file.delete();
        }
    }

    // Check and publish on the same thread as rule edits and deletions.
    private static boolean publish(Context context, String id, File staged) throws IOException {
        return publish(context, id, staged, false, null);
    }

    private static boolean publish(Context context, String id, File staged, boolean updateCover,
                                   SmartPlaylist.CoverStyle style) throws IOException {
        for (SmartPlaylist rule : SmartPlaylistStore.saved(context)) {
            if (!rule.id.equals(id)) continue;
            String previousName = artwork(context).getString(id, null);
            // Apple Music caches by URL, so every replacement needs a fresh path.
            File image = new File(staged.getParentFile(), staged.getName().replace(".tmp", ".jpg"));
            if (!staged.renameTo(image)) throw new IOException("Cannot save artwork");
            if (!artwork(context).edit().putString(id, image.getName()).commit()) {
                image.delete();
                throw new IOException("Cannot save artwork preferences");
            }
            if (updateCover && SmartPlaylistStore.updateById(context, id, r -> r.withCover(style)) == null) {
                SharedPreferences.Editor rollback = artwork(context).edit();
                if (previousName == null) rollback.remove(id); else rollback.putString(id, previousName);
                rollback.commit();
                image.delete();
                throw new IOException("Cannot save cover preference");
            }
            discard(context, previousName);
            return true;
        }
        return false;
    }

    private static File prepare(Context context, Uri uri) throws IOException {
        // Snapshot even a non-seekable provider stream before inspecting the image.
        File source = File.createTempFile("artwork", ".tmp", context.getCacheDir());
        try {
            try (InputStream input = context.getContentResolver().openInputStream(uri);
                 FileOutputStream output = new FileOutputStream(source)) {
                if (input == null) throw new IOException("Cannot open artwork");
                byte[] buffer = new byte[16384];
                int total = 0;
                for (int count; (count = input.read(buffer)) != -1;) {
                    total += count;
                    if (total > MAX_BYTES) throw new IOException("Artwork exceeds 32 MB");
                    output.write(buffer, 0, count);
                }
            }
            if (isValidSquareJpeg(source)) return copyToStage(context, source);
            return decodeAndStage(context, source, false);
        } finally {
            source.delete();
        }
    }

    static File stageEncodedImage(Context context, byte[] encodedBytes) throws IOException {
        if (encodedBytes == null || encodedBytes.length == 0 || encodedBytes.length > MAX_BYTES) {
            throw new IOException("Invalid artwork size");
        }
        File source = File.createTempFile("artwork", ".tmp", context.getCacheDir());
        try {
            try (FileOutputStream output = new FileOutputStream(source)) {
                output.write(encodedBytes);
            }
            if (isValidSquareJpeg(source)) return copyToStage(context, source);
            return decodeAndStage(context, source, true);
        } catch (RuntimeException error) {
            throw new IOException("Invalid artwork", error);
        } finally {
            source.delete();
        }
    }

    static final class JpegMarkers {
        static boolean valid(File source) throws IOException {
            try (RandomAccessFile input = new RandomAccessFile(source, "r")) {
                long length = input.length();
                if (length < 4 || length > MAX_BYTES || input.readUnsignedShort() != 0xffd8) return false;
                input.seek(length - 2);
                return input.readUnsignedShort() == 0xffd9;
            }
        }
    }

    private static boolean isValidSquareJpeg(File source) {
        try {
            if (!JpegMarkers.valid(source)) return false;
            ExifInterface exif = new ExifInterface(source.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
            if (orientation != ExifInterface.ORIENTATION_UNDEFINED && orientation != ExifInterface.ORIENTATION_NORMAL) return false;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(source.getAbsolutePath(), options);
            return options.outWidth >= 1 && options.outWidth <= SIZE && options.outWidth == options.outHeight;
        } catch (IOException | RuntimeException ignored) { return false; }
    }

    private static File copyToStage(Context context, File source) throws IOException {
        File directory = new File(context.getFilesDir(), STORAGE);
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) throw new IOException("No artwork directory");
        File staged = File.createTempFile("cover", ".tmp", directory);
        try (InputStream input = new java.io.FileInputStream(source); FileOutputStream output = new FileOutputStream(staged)) {
            byte[] buffer = new byte[16384];
            for (int count; (count = input.read(buffer)) != -1;) {
                output.write(buffer, 0, count);
            }
            return staged;
        } catch (IOException | RuntimeException error) { staged.delete(); throw error; }
    }

    private static File decodeAndStage(Context context, File source, boolean normalizeSize) throws IOException {
        Bitmap bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(source),
                (decoder, info, src) -> crop(decoder, info.getSize().getWidth(), info.getSize().getHeight()));
        Bitmap square = bitmap;
        try {
            // Upscale only after cropping to avoid allocating an unbounded panorama.
            if (normalizeSize && bitmap.getWidth() != SIZE) {
                square = Bitmap.createScaledBitmap(bitmap, SIZE, SIZE, true);
            }
            return stageJpeg(context, square);
        } finally {
            if (square != bitmap) square.recycle();
            bitmap.recycle();
        }
    }

    private static File stageJpeg(Context context, Bitmap bitmap) throws IOException {
        File directory = new File(context.getFilesDir(), STORAGE);
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("No artwork directory");
        }
        File staged = File.createTempFile("cover", ".tmp", directory);
        try (FileOutputStream out = new FileOutputStream(staged)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)) throw new IOException("JPEG failed");
            return staged;
        } catch (IOException | RuntimeException | OutOfMemoryError error) {
            staged.delete();
            throw error;
        }
    }

    private static void crop(ImageDecoder decoder, int width, int height) {
        if (width <= 0 || height <= 0 || Math.max(width, height) > 16384
                || (long) width * height > 128_000_000L) {
            throw new IllegalArgumentException("Invalid artwork dimensions");
        }
        // ImageDecoder applies EXIF orientation. Crop in scaled, oriented coordinates.
        float scale = Math.min(1f, Math.min((float) SIZE / Math.min(width, height),
                2f * SIZE / Math.max(width, height)));
        int w = Math.max(1, Math.round(width * scale)), h = Math.max(1, Math.round(height * scale));
        int side = Math.min(w, h), x = (w - side) / 2, y = (h - side) / 2;
        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        decoder.setTargetSize(w, h);
        decoder.setCrop(new Rect(x, y, x + side, y + side));
    }

    private static void failed(Context context, Throwable error) {
        PatchLog.w("SmartPlaylists", "Cannot import artwork", error);
        Toast.makeText(context, LibraryStrings.text(context, "smart_artwork_failed"), Toast.LENGTH_LONG).show();
    }
}
