package dev.jason.gboardpatches.extension.vietextras;

import android.content.ClipDescription;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/** Sticker files in Gboard's private storage. Every sticker is a 512x512 PNG, plus the raw GIF if animated. */
final class StickerStore {
    static final String AUTHORITY_SUFFIX = ".vietextras.stickers";
    static final String PICTURES = "Gboard Viet";
    static final String MIME_WASTICKER = "image/webp.wasticker";

    private static final int SIZE = 512;
    /** Zalo only treats a picture with transparent edges as a sticker. */
    private static final int MARGIN = 16;
    /** Width of the white edge. */
    private static final int OUTLINE = 12;
    /** Ends of the names of what is sent; to be changed when it is drawn in another way. */
    private static final String ROUNDED = "-r2";
    private static final String OUTLINED = "-o2";
    /** An empty file that says that this sticker is to have a white edge. */
    private static final String MARK = ".outline";
    /** An empty file that says that this one was made from typed words, for sending only once. */
    private static final String ONCE = ".once";
    private static final int KEPT_ONCE = 30;
    private static final int ID_LENGTH = 36;
    private static final int MAX_BYTES = 20 * 1024 * 1024;
    private static final int MAX_WEBP_BYTES = 100 * 1024;
    private static final Pattern ID = Pattern.compile("[0-9a-f-]{" + ID_LENGTH + "}");
    /** Stickers that need no second look at their margin. */
    private static final Set<String> CHECKED = ConcurrentHashMap.newKeySet();

    private StickerStore() {
    }

    /** Variant order is preference order when the target app accepts several types. */
    enum Variant {
        WASTICKER("wasticker", MIME_WASTICKER, ".webp"),
        GIF("gif", "image/gif", ".gif"),
        PNG("png", "image/png", ".png"),
        WEBP("webp", "image/webp", ".webp"),
        JPEG("jpeg", "image/jpeg", ".jpg");

        final String path;
        final String mime;
        final String extension;

        Variant(String path, String mime, String extension) {
            this.path = path;
            this.mime = mime;
            this.extension = extension;
        }

        static Variant fromPath(String path) {
            for (Variant variant : values()) {
                if (variant.path.equals(path)) return variant;
            }
            return null;
        }
    }

    static boolean isValidId(String id) {
        return id != null && ID.matcher(id).matches();
    }

    private static File directory(Context context) {
        File dir = new File(context.getFilesDir(), "viet_extras_stickers");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    /** The name is an id, or what {@link #name} makes of it. */
    static File file(Context context, String name, Variant variant) {
        return new File(directory(context), name + variant.extension);
    }

    /** The sticker as it was added. Corners and edges only ever change copies of it. */
    private static File png(Context context, String id) {
        return file(context, id, Variant.PNG);
    }

    private static boolean isAnimated(Context context, String id) {
        return file(context, id, Variant.GIF).isFile();
    }

    /**
     * What this sticker is sent as. It differs with the look, since chat apps remember pictures by
     * their address. Animated ones are sent as they are, so they stay plain everywhere.
     */
    static String name(Context context, String id) {
        if (isAnimated(context, id)) return id;
        return id + (new File(directory(context), id + MARK).isFile() ? OUTLINED : ROUNDED);
    }

    static boolean isValidName(String name) {
        if (name == null || name.length() < ID_LENGTH) return false;
        String look = name.substring(ID_LENGTH);
        return isValidId(name.substring(0, ID_LENGTH))
                && (look.isEmpty() || look.equals(ROUNDED) || look.equals(OUTLINED));
    }

    static Set<String> animated(Context context) {
        return idsWith(context, Variant.GIF.extension);
    }

    static Set<String> outlined(Context context) {
        return idsWith(context, MARK);
    }

    private static Set<String> idsWith(Context context, String end) {
        Set<String> ids = new HashSet<>();
        String[] names = directory(context).list(
                (dir, name) -> name.length() == ID_LENGTH + end.length() && name.endsWith(end));
        if (names == null) return ids;
        for (String name : names) ids.add(name.substring(0, ID_LENGTH));
        return ids;
    }

    /** With or without a white edge from now on. */
    static void setOutlined(Context context, String id, boolean outlined) throws IOException {
        File mark = new File(directory(context), id + MARK);
        if (outlined) mark.createNewFile();
        else mark.delete();
    }

    /** Most recently used first. */
    static List<String> list(Context context) {
        Set<String> once = idsWith(context, ONCE);
        List<String> ids = everything(context);
        ids.removeAll(once);
        return ids;
    }

    private static List<String> everything(Context context) {
        File[] files = directory(context).listFiles(
                (dir, name) -> name.length() == ID_LENGTH + 4 && name.endsWith(".png"));
        List<String> ids = new ArrayList<>();
        if (files == null) return ids;
        // Snapshot the timestamps: sorting on a live lastModified() can break the comparator contract.
        List<Object[]> entries = new ArrayList<>();
        for (File file : files) {
            entries.add(new Object[]{file.getName(), file.lastModified()});
        }
        Collections.sort(entries, (a, b) -> Long.compare((Long) b[1], (Long) a[1]));
        for (Object[] entry : entries) {
            String name = (String) entry[0];
            String id = name.substring(0, name.length() - 4);
            if (isValidId(id)) ids.add(id);
        }
        return ids;
    }

    static void markUsed(Context context, String id) {
        png(context, id).setLastModified(System.currentTimeMillis());
    }

    /** The first of these will be the first of all. */
    static void moveToFront(Context context, List<String> ids) {
        long now = System.currentTimeMillis();
        // Whole seconds, in case the file system keeps no more than that. But with many of them,
        // one that is used next would not get to the front for a long time.
        long first = ids.size() <= 60 ? now + ids.size() * 1000L : now;
        for (int i = 0; i < ids.size(); i++) {
            png(context, ids.get(i)).setLastModified(first - i * 1000L);
        }
    }

    /** Copies a sticker to where the gallery finds it. Call off the main thread. */
    static void saveToPictures(Context context, String id) throws IOException {
        if (Build.VERSION.SDK_INT < 29) throw new IOException("Needs Android 10");
        Variant variant = isAnimated(context, id) ? Variant.GIF : Variant.PNG;
        String name = name(context, id);
        prepare(context, name, variant);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "sticker-" + id + variant.extension);
        values.put(MediaStore.MediaColumns.MIME_TYPE, variant.mime);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/" + PICTURES);
        ContentResolver resolver = context.getContentResolver();
        Uri target = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (target == null) throw new IOException("No place for the picture");
        try (InputStream input = new FileInputStream(file(context, name, variant));
                OutputStream output = resolver.openOutputStream(target)) {
            if (output == null) throw new IOException("Cannot write the picture");
            byte[] buffer = new byte[16 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        } catch (IOException e) {
            resolver.delete(target, null, null);
            throw e;
        }
    }

    static void delete(Context context, String id) {
        if (!isValidId(id)) return;
        File[] files = directory(context).listFiles((dir, name) -> name.startsWith(id));
        if (files == null) return;
        for (File file : files) file.delete();
        StickerWords.set(context, id, "");
    }

    /** Removes copies to be made anew: all of them, or only those of earlier versions. */
    private static void removeCopies(Context context, String id, boolean all) {
        File[] files = directory(context).listFiles((dir, name) -> name.startsWith(id));
        if (files == null) return;
        for (File file : files) {
            String end = file.getName().substring(ID_LENGTH);
            boolean original = end.equals(Variant.PNG.extension)
                    || end.equals(Variant.GIF.extension) || end.equals(MARK)
                    || end.equals(ONCE);
            boolean current = end.startsWith(ROUNDED) || end.startsWith(OUTLINED);
            if (!original && (all || !current)) file.delete();
        }
    }

    static boolean acceptsImages(String[] acceptedMimes) {
        for (Variant variant : Variant.values()) {
            if (accepts(acceptedMimes, variant)) return true;
        }
        return false;
    }

    static Variant choose(Context context, String id, String[] acceptedMimes) {
        if (isAnimated(context, id) && accepts(acceptedMimes, Variant.GIF)) return Variant.GIF;
        for (Variant variant : Variant.values()) {
            if (variant != Variant.GIF && accepts(acceptedMimes, variant)) return variant;
        }
        return null;
    }

    private static boolean accepts(String[] acceptedMimes, Variant variant) {
        if (acceptedMimes == null) return false;
        for (String accepted : acceptedMimes) {
            if (accepted == null) continue;
            // A wildcard does not mean the app understands WhatsApp's private sticker type.
            if (variant == Variant.WASTICKER
                    ? MIME_WASTICKER.equals(accepted)
                    : ClipDescription.compareMimeTypes(variant.mime, accepted)) {
                return true;
            }
        }
        return false;
    }

    /** Creates the file for a variant if it does not exist yet. Call off the main thread. */
    static synchronized void prepare(Context context, String name, Variant variant)
            throws IOException {
        String id = name.substring(0, ID_LENGTH);
        if (variant != Variant.GIF && CHECKED.add(id)) {
            removeCopies(context, id, false);
            ensureMargin(context, id);
        }
        File target = file(context, name, variant);
        if (target.isFile()) return;
        Bitmap bitmap = BitmapFactory.decodeFile(png(context, id).getPath());
        if (bitmap == null) throw new IOException("Unreadable sticker " + id);
        if (!name.equals(id)) bitmap = shape(bitmap, name.endsWith(OUTLINED));
        if (variant == Variant.PNG) {
            write(target, encode(bitmap, Bitmap.CompressFormat.PNG, 100));
            return;
        }
        if (variant == Variant.JPEG) {
            Bitmap flat = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(flat);
            canvas.drawColor(Color.WHITE);
            canvas.drawBitmap(bitmap, 0, 0, null);
            write(target, encode(flat, Bitmap.CompressFormat.JPEG, 90));
            return;
        }
        byte[] data = null;
        for (int quality = 90; quality >= 10; quality -= 10) {
            data = encode(bitmap, webpFormat(), quality);
            if (data.length <= MAX_WEBP_BYTES) break;
        }
        write(target, data);
    }

    /** Stickers from the first version reach the edges. */
    private static void ensureMargin(Context context, String id) throws IOException {
        File file = png(context, id);
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath());
        Rect bounds = bitmap == null ? null : opaqueBounds(bitmap);
        if (bounds == null || bounds.left >= MARGIN - 2 && bounds.top >= MARGIN - 2
                && bounds.right <= SIZE - MARGIN + 2 && bounds.bottom <= SIZE - MARGIN + 2) {
            return;
        }
        long used = file.lastModified();
        write(file, encode(normalize(bitmap, SIZE, MARGIN), Bitmap.CompressFormat.PNG, 100));
        file.setLastModified(used);
        removeCopies(context, id, true);
    }

    @SuppressWarnings("deprecation")
    private static Bitmap.CompressFormat webpFormat() {
        return Build.VERSION.SDK_INT >= 30
                ? Bitmap.CompressFormat.WEBP_LOSSY
                : Bitmap.CompressFormat.WEBP;
    }

    /** Copies an image into the store. Call off the main thread. */
    static void add(Context context, Uri uri) throws IOException {
        refuseOwn(context, uri);
        byte[] raw = read(context, uri);
        Bitmap sticker = normalize(decode(raw), SIZE, MARGIN);
        String id = UUID.randomUUID().toString();
        if (isGif(raw)) write(file(context, id, Variant.GIF), raw);
        // The PNG goes last: list() only shows stickers whose PNG exists.
        write(png(context, id), encode(sticker, Bitmap.CompressFormat.PNG, 100));
    }

    /** The import screen is exported: another app must not point it at this app's own files. */
    static void refuseOwn(Context context, Uri uri) throws IOException {
        if (uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            throw new IOException("Only content URIs are accepted");
        }
        String authority = uri.getAuthority();
        if (authority == null || authority.contains(context.getPackageName())) {
            throw new IOException("Refusing internal URI");
        }
    }

    /** One from a pack or a backup, which has an id already. {@code gif} can be null. */
    static void addAs(Context context, String id, byte[] raw, byte[] gif) throws IOException {
        if (!isValidId(id)) throw new IOException("Not an id");
        Bitmap bitmap = decode(raw);
        boolean ready = bitmap.getWidth() == SIZE && bitmap.getHeight() == SIZE
                && raw.length > 4 && raw[1] == 'P' && raw[2] == 'N' && raw[3] == 'G';
        if (gif != null && isGif(gif)) write(file(context, id, Variant.GIF), gif);
        write(png(context, id), ready ? raw
                : encode(normalize(bitmap, SIZE, MARGIN), Bitmap.CompressFormat.PNG, 100));
    }

    /** Adds a picture that was drawn here and returns its id. Call off the main thread. */
    static String add(Context context, Bitmap drawn, boolean once) throws IOException {
        String id = UUID.randomUUID().toString();
        if (once) {
            new File(directory(context), id + ONCE).createNewFile();
            // The app that got one may still be loading it, so the last ones stay for a while.
            List<String> old = everything(context);
            old.retainAll(idsWith(context, ONCE));
            for (String last : old.subList(Math.min(old.size(), KEPT_ONCE), old.size())) {
                delete(context, last);
            }
        }
        write(png(context, id),
                encode(normalize(drawn, SIZE, MARGIN), Bitmap.CompressFormat.PNG, 100));
        return id;
    }

    /** The picture of a sticker as it looks when it is sent, or null. */
    static Bitmap picture(Context context, String id) throws IOException {
        Bitmap bitmap = BitmapFactory.decodeFile(png(context, id).getPath());
        return bitmap == null ? null : shape(bitmap, outlined(context).contains(id));
    }

    private static boolean isGif(byte[] raw) {
        return raw.length > 6 && raw[0] == 'G' && raw[1] == 'I' && raw[2] == 'F' && raw[3] == '8';
    }

    private static byte[] read(Context context, Uri uri) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) throw new IOException("Cannot open image");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
                if (output.size() > MAX_BYTES) throw new IOException("Image is too large");
            }
            return output.toByteArray();
        }
    }

    private static Bitmap decode(byte[] raw) throws IOException {
        Bitmap bitmap;
        if (Build.VERSION.SDK_INT >= 28) {
            bitmap = ImageDecoder.decodeBitmap(
                    ImageDecoder.createSource(java.nio.ByteBuffer.wrap(raw)),
                    (decoder, info, source) -> {
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        int longest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                        decoder.setTargetSampleSize(Math.max(1, longest / (SIZE * 2)));
                    });
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(raw, 0, raw.length, options);
            options.inSampleSize = Math.max(
                    1, Math.max(options.outWidth, options.outHeight) / (SIZE * 2));
            options.inJustDecodeBounds = false;
            bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.length, options);
        }
        if (bitmap == null) throw new IOException("Not an image");
        return bitmap;
    }

    /** A small picture for the grid, looking like what will be sent. Null if there is none. */
    static Bitmap thumbnail(Context context, String id, boolean outlined) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;
        Bitmap bitmap = BitmapFactory.decodeFile(png(context, id).getPath(), options);
        return bitmap == null || isAnimated(context, id) ? bitmap : shape(bitmap, outlined);
    }

    /** With rounded corners, and a white edge if wanted. That makes it a bit smaller. */
    private static Bitmap shape(Bitmap source, boolean outlined) throws IOException {
        int size = source.getWidth();
        if (source.getHeight() != size) return source;
        Bitmap placed = outlined
                ? normalize(source, size, (MARGIN + OUTLINE) * size / SIZE) : source;
        int[] pixels = new int[size * size];
        placed.getPixels(pixels, 0, size, 0, 0, size, size);
        boolean rounded = StickerShape.round(pixels, size, size);
        if (!rounded && !outlined) return source;
        if (outlined) StickerShape.outline(pixels, size, size, (float) OUTLINE * size / SIZE);
        Bitmap result = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        result.setPixels(pixels, 0, size, 0, 0, size, size);
        return result;
    }

    /** Trims transparent borders and centers the image on a transparent square canvas. */
    private static Bitmap normalize(Bitmap source, int size, int margin) throws IOException {
        Rect bounds = opaqueBounds(source);
        if (bounds == null) throw new IOException("Image is fully transparent");
        int inner = size - 2 * margin;
        float scale = Math.min((float) inner / bounds.width(), (float) inner / bounds.height());
        int width = Math.max(1, Math.round(bounds.width() * scale));
        int height = Math.max(1, Math.round(bounds.height() * scale));
        int left = (size - width) / 2;
        int top = (size - height) / 2;
        Bitmap result = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        new Canvas(result).drawBitmap(
                source,
                bounds,
                new Rect(left, top, left + width, top + height),
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG));
        return result;
    }

    private static Rect opaqueBounds(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (!source.hasAlpha()) return new Rect(0, 0, width, height);
        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;
        int[] row = new int[width];
        for (int y = 0; y < height; y++) {
            source.getPixels(row, 0, width, 0, y, width, 1);
            for (int x = 0; x < width; x++) {
                if ((row[x] >>> 24) > 8) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    maxY = y;
                }
            }
        }
        return maxX < 0 ? null : new Rect(minX, minY, maxX + 1, maxY + 1);
    }

    private static byte[] encode(Bitmap bitmap, Bitmap.CompressFormat format, int quality)
            throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!bitmap.compress(format, quality, output)) throw new IOException("Encoding failed");
        return output.toByteArray();
    }

    private static void write(File target, byte[] data) throws IOException {
        File temp = new File(target.getPath() + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temp)) {
            output.write(data);
        }
        if (!temp.renameTo(target)) {
            temp.delete();
            throw new IOException("Cannot save " + target.getName());
        }
    }
}
