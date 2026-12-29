package dev.jason.gboardpatches.extension.customstickers;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import java.util.regex.Pattern;

/**
 * Sticker packs live as image files under the app's files directory, with one small JSON index.
 * Images stay out of SharedPreferences so the keyboard process never loads them as text.
 */
public final class GboardCustomStickersStore {
    public static final int MAX_IMPORT_BYTES = 8 * 1024 * 1024;
    static final String DIRECTORY = "gboard_patches_custom_stickers";
    static final String INDEX_FILE = "packs.json";
    static final int MAX_STICKER_EDGE_PX = 512;
    static final int MAX_STICKER_BYTES = 1024 * 1024;
    static final int MAX_NAME_LENGTH = 60;
    /** Outline width for a 512 px sticker. */
    static final int MAX_OUTLINE_WIDTH = 32;
    public static final int MAX_ARCHIVE_BYTES = 64 * 1024 * 1024;
    private static final int MAX_ARCHIVE_ENTRIES = 2000;
    private static final String ARCHIVE_INDEX = "pack.json";
    private static final long MAX_SOURCE_PIXELS = 40_000_000L;
    // Ids and file names come back from disk; only these shapes may become paths.
    private static final Pattern PACK_ID = Pattern.compile("[0-9a-f]{32}");
    // Gboard picks the shared MIME type from the extension, so it must match the file's format.
    private static final Pattern STICKER_FILE = Pattern.compile("[0-9a-f]{32}\\.(png|webp|gif)");

    private GboardCustomStickersStore() { }

    /** How a pack's stickers are ordered where they are shown; MANUAL is the dragged order. */
    public enum Sort { MANUAL, NEWEST, OLDEST, USED }

    public static final class Pack {
        public final String id;
        public final String name;
        public final List<String> stickers;
        /** The pack's cover sticker; the first sticker when none was chosen. Null if empty. */
        public final String cover;
        /** Edited stickers by shown file name: their original image and settings. */
        public final Map<String, Edited> edited;
        /** Edits applied automatically to newly added stickers. */
        public final Edits defaults;
        /**
         * Typing suggestion tags by original image file, so tags survive edits; comma-separated
         * words as the person typed them.
         */
        public final Map<String, String> tags;
        public final Sort sort;

        Pack(String id, String name, List<String> stickers, String cover,
                Map<String, Edited> edited, Edits defaults) {
            this(id, name, stickers, cover, edited, defaults, Collections.emptyMap());
        }

        Pack(String id, String name, List<String> stickers, String cover,
                Map<String, Edited> edited, Edits defaults, Map<String, String> tags) {
            this(id, name, stickers, cover, edited, defaults, tags, Sort.MANUAL);
        }

        Pack(String id, String name, List<String> stickers, String cover,
                Map<String, Edited> edited, Edits defaults, Map<String, String> tags, Sort sort) {
            this.id = id;
            this.sort = sort;
            this.name = name;
            this.defaults = defaults == null ? Edits.NONE : defaults;
            this.stickers = Collections.unmodifiableList(new ArrayList<>(stickers));
            this.cover = cover != null && stickers.contains(cover) ? cover
                    : stickers.isEmpty() ? null : stickers.get(0);
            Map<String, Edited> kept = new LinkedHashMap<>();
            for (Map.Entry<String, Edited> entry : edited.entrySet()) {
                String source = entry.getValue().source;
                if (stickers.contains(entry.getKey()) && STICKER_FILE.matcher(source).matches()
                        && !source.equals(entry.getKey())) {
                    kept.put(entry.getKey(), entry.getValue());
                }
            }
            this.edited = Collections.unmodifiableMap(kept);
            java.util.Set<String> sources = new java.util.HashSet<>();
            for (String sticker : stickers) sources.add(sourceOf(sticker));
            Map<String, String> keptTags = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : tags.entrySet()) {
                String value = cleanTags(entry.getValue());
                if (sources.contains(entry.getKey()) && !value.isEmpty()) {
                    keptTags.put(entry.getKey(), value);
                }
            }
            this.tags = Collections.unmodifiableMap(keptTags);
        }

        /** The sticker's tags, or an empty string. */
        public String tagsOf(String fileName) {
            String value = tags.get(sourceOf(fileName));
            return value == null ? "" : value;
        }

        public Edits editsOf(String fileName) {
            Edited record = edited.get(fileName);
            return record == null ? Edits.NONE : record.edits;
        }

        /** The unedited image behind a shown sticker. */
        public String sourceOf(String fileName) {
            Edited record = edited.get(fileName);
            return record == null ? fileName : record.source;
        }

        Pack withStickers(List<String> stickers, String cover, Map<String, Edited> edited) {
            return new Pack(id, name, stickers, cover, edited, defaults, tags, sort);
        }

        Pack withName(String newName) {
            return new Pack(id, newName, stickers, cover, edited, defaults, tags, sort);
        }

        Pack withDefaults(Edits newDefaults) {
            return new Pack(id, name, stickers, cover, edited, newDefaults, tags, sort);
        }

        Pack withTags(Map<String, String> newTags) {
            return new Pack(id, name, stickers, cover, edited, defaults, newTags, sort);
        }

        Pack withSort(Sort newSort) {
            return new Pack(id, name, stickers, cover, edited, defaults, tags, newSort);
        }
    }

    public static final class Edited {
        public final String source;
        public final Edits edits;

        Edited(String source, Edits edits) {
            this.source = source;
            this.edits = edits;
        }
    }

    // Parsed index and the file stamp it came from; Packs are immutable, so sharing is safe.
    private static List<Pack> cachedPacks;
    private static String cachedStamp;

    public static synchronized List<Pack> load(Context context) {
        File index = indexFile(context);
        if (!index.isFile()) return Collections.emptyList();
        // shortcut: the stamp misses a same-size rewrite within the file system's mtime
        // granularity from another process; in-process writes refresh the cache directly.
        String stamp = index.lastModified() + ":" + index.length();
        if (stamp.equals(cachedStamp)) return cachedPacks;
        try {
            byte[] bytes = new AtomicFile(index).readFully();
            List<Pack> packs = Collections.unmodifiableList(
                    fromJson(new String(bytes, StandardCharsets.UTF_8)));
            cachedPacks = packs;
            cachedStamp = stamp;
            return packs;
        } catch (IOException | JSONException ignored) {
            return Collections.emptyList();
        }
    }

    public static synchronized Pack findPack(Context context, String packId) {
        for (Pack pack : load(context)) {
            if (pack.id.equals(packId)) return pack;
        }
        return null;
    }

    public static synchronized Pack createPack(Context context, String name) throws IOException {
        String cleaned = cleanName(name);
        if (cleaned.isEmpty()) throw new IOException("Pack name is empty");
        List<Pack> packs = new ArrayList<>(load(context));
        Pack pack = new Pack(newId(), cleaned, Collections.emptyList(), null,
                Collections.emptyMap(), Edits.NONE);
        packs.add(pack);
        save(context, packs);
        return pack;
    }

    public static synchronized void renamePack(Context context, String packId, String name)
            throws IOException {
        String cleaned = cleanName(name);
        if (cleaned.isEmpty()) throw new IOException("Pack name is empty");
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = packs.get(index);
        packs.set(index, old.withName(cleaned));
        save(context, packs);
    }

    public static synchronized void setDefaults(Context context, String packId, Edits defaults)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        packs.set(index, packs.get(index).withDefaults(defaults));
        save(context, packs);
    }

    /** Gives every listed sticker the same tags; empty tags remove them. */
    public static synchronized void setTags(Context context, String packId,
            List<String> fileNames, String tags) throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = packs.get(index);
        Map<String, String> updated = new LinkedHashMap<>(old.tags);
        for (String fileName : fileNames) {
            if (!old.stickers.contains(fileName)) continue;
            updated.put(old.sourceOf(fileName), tags == null ? "" : tags);
        }
        packs.set(index, old.withTags(updated));
        save(context, packs);
    }

    static final int MAX_TAGS_LENGTH = 200;

    /** Trims each comma-separated tag and drops empty ones; capped in length. */
    static String cleanTags(String tags) {
        if (tags == null) return "";
        StringBuilder out = new StringBuilder();
        for (String tag : tags.split("[,\n]")) {
            String trimmed = tag.trim();
            if (trimmed.isEmpty()) continue;
            if (out.length() > 0) out.append(", ");
            out.append(trimmed);
        }
        return out.length() > MAX_TAGS_LENGTH ? out.substring(0, MAX_TAGS_LENGTH) : out.toString();
    }

    public static synchronized void setSort(Context context, String packId, Sort sort)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        packs.set(index, packs.get(index).withSort(sort));
        save(context, packs);
    }

    /**
     * The pack with its stickers in the order they are shown.
     * shortcut: the added time is the original image's file time, so stickers of an imported
     * pack count as added in archive order; store a time per sticker if that is not enough.
     */
    static Pack sorted(Context context, Pack pack) {
        if (pack.sort == Sort.MANUAL) return pack;
        SharedPreferences uses = uses(context);
        Map<String, Long> ranks = new java.util.HashMap<>();
        for (String sticker : pack.stickers) {
            String source = pack.sourceOf(sticker);
            ranks.put(sticker, pack.sort == Sort.USED ? -(long) uses.getInt(source, 0)
                    : stickerFile(context, pack.id, source).lastModified());
        }
        List<String> stickers = new ArrayList<>(pack.stickers);
        stickers.sort(java.util.Comparator.comparing(ranks::get));
        if (pack.sort == Sort.NEWEST) Collections.reverse(stickers);
        return pack.withStickers(stickers, pack.cover, pack.edited);
    }

    /**
     * Where a sticker sent earlier as {@code <packId>/<file>} is now: moving keeps its file
     * name, and an edited one is found by its original. Null when it is gone; ids that are not
     * ours come back unchanged.
     */
    static String currentId(Context context, String id) {
        int slash = id == null ? -1 : id.indexOf('/');
        if (slash < 0 || !PACK_ID.matcher(id.substring(0, slash)).matches()) return id;
        String fileName = id.substring(slash + 1);
        List<Pack> packs = new ArrayList<>();
        // Two packs can hold the same file name after an import; its own pack goes first.
        Pack own = findPack(context, id.substring(0, slash));
        if (own != null) packs.add(own);
        packs.addAll(load(context));
        for (Pack pack : packs) {
            for (String sticker : pack.stickers) {
                if (sticker.equals(fileName) || pack.sourceOf(sticker).equals(fileName)) {
                    return pack.id + "/" + sticker;
                }
            }
        }
        return null;
    }

    /** Counts one use of a sticker, by its original image so edits keep the count. */
    static void recordUse(Context context, String packId, String fileName) {
        Pack pack = findPack(context, packId);
        if (pack == null || !pack.stickers.contains(fileName)) return;
        SharedPreferences uses = uses(context);
        String source = pack.sourceOf(fileName);
        uses.edit().putInt(source, uses.getInt(source, 0) + 1).apply();
    }

    /**
     * shortcut: counts of deleted stickers stay, some 50 bytes each; prune if that adds up.
     */
    private static SharedPreferences uses(Context context) {
        return context.getSharedPreferences(DIRECTORY + "_uses", Context.MODE_PRIVATE);
    }

    /** The "+" image that opens the sticker settings; drawn once, readable on light and dark. */
    static synchronized File settingsTile(Context context) throws IOException {
        File tile = new File(rootDirectory(context), "settings_tile.png");
        if (tile.isFile()) return tile;
        int size = 256;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x3380868B);
        canvas.drawCircle(size / 2f, size / 2f, size * 0.4f, paint);
        paint.setColor(0xFF80868B);
        paint.setStrokeWidth(size * 0.07f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(size * 0.32f, size / 2f, size * 0.68f, size / 2f, paint);
        canvas.drawLine(size / 2f, size * 0.32f, size / 2f, size * 0.68f, paint);
        File directory = rootDirectory(context);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Sticker folder could not be created");
        }
        AtomicFile file = new AtomicFile(tile);
        FileOutputStream output = file.startWrite();
        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
            file.failWrite(output);
            throw new IOException("Settings tile could not be saved");
        }
        file.finishWrite(output);
        return tile;
    }

    /**
     * Moves stickers, keeping their relative order, so the first lands at {@code target}.
     * A sorted pack keeps the order it was shown in and becomes manually ordered.
     */
    public static synchronized void moveStickers(Context context, String packId,
            List<String> fileNames, int target) throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = sorted(context, packs.get(index)).withSort(Sort.MANUAL);
        List<String> moving = new ArrayList<>();
        for (String sticker : old.stickers) {
            if (fileNames.contains(sticker)) moving.add(sticker);
        }
        List<String> stickers = new ArrayList<>(old.stickers);
        stickers.removeAll(moving);
        stickers.addAll(clamp(target, 0, stickers.size()), moving);
        packs.set(index, old.withStickers(stickers, old.cover, old.edited));
        save(context, packs);
    }

    /**
     * Moves stickers to the end of another pack with their originals, edits, tags, added times
     * and use counts. Nothing changes if it fails. Off the UI thread.
     */
    public static synchronized void moveToPack(Context context, String packId,
            List<String> fileNames, String targetId) throws IOException {
        if (packId.equals(targetId)) return;
        List<Pack> packs = new ArrayList<>(load(context));
        int from = indexOf(packs, packId);
        int to = indexOf(packs, targetId);
        Pack old = packs.get(from);
        Pack target = packs.get(to);
        List<String> left = new ArrayList<>(old.stickers);
        List<String> stickers = new ArrayList<>(target.stickers);
        Map<String, Edited> edited = new LinkedHashMap<>(target.edited);
        Map<String, String> tags = new LinkedHashMap<>(target.tags);
        List<File> copies = new ArrayList<>();
        List<File> moved = new ArrayList<>();
        try {
            for (String fileName : fileNames) {
                if (!left.remove(fileName)) continue;
                String source = old.sourceOf(fileName);
                String newSource = copyTo(context, packId, source, targetId, copies);
                moved.add(stickerFile(context, packId, source));
                String shown = newSource;
                if (!source.equals(fileName)) {
                    shown = copyTo(context, packId, fileName, targetId, copies);
                    moved.add(stickerFile(context, packId, fileName));
                    edited.put(shown, new Edited(newSource, old.editsOf(fileName)));
                }
                stickers.add(shown);
                tags.put(newSource, old.tagsOf(fileName));
            }
            packs.set(from, old.withStickers(left, old.cover, old.edited));
            packs.set(to, target.withStickers(stickers, target.cover, edited).withTags(tags));
            save(context, packs);
        } catch (IOException | RuntimeException failure) {
            for (File copy : copies) {
                //noinspection ResultOfMethodCallIgnored
                copy.delete();
            }
            throw failure;
        }
        for (File file : moved) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** Keeps the file name, which use counts go by, unless a twice imported pack took it. */
    private static String copyTo(Context context, String packId, String fileName,
            String targetId, List<File> copies) throws IOException {
        File directory = packDirectory(context, targetId);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Sticker folder could not be created");
        }
        File copy = new File(directory, fileName);
        if (copy.exists()) {
            copy = new File(directory, newId() + fileName.substring(fileName.lastIndexOf('.')));
        }
        copies.add(copy);
        java.nio.file.Files.copy(stickerFile(context, packId, fileName).toPath(), copy.toPath(),
                java.nio.file.StandardCopyOption.COPY_ATTRIBUTES);
        // The original is deleted next, so the copy must survive a power loss.
        try (java.io.RandomAccessFile written = new java.io.RandomAccessFile(copy, "rw")) {
            written.getFD().sync();
        }
        return copy.getName();
    }

    public static synchronized void movePack(Context context, String packId, int target)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        Pack pack = packs.remove(indexOf(packs, packId));
        packs.add(clamp(target, 0, packs.size()), pack);
        save(context, packs);
    }

    public static synchronized void setCover(Context context, String packId, String fileName)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = packs.get(index);
        if (!old.stickers.contains(fileName)) throw new IOException("Unknown sticker");
        packs.set(index, old.withStickers(old.stickers, fileName, old.edited));
        save(context, packs);
    }

    public static synchronized void deletePack(Context context, String packId) throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        packs.remove(indexOf(packs, packId));
        save(context, packs);
        deleteRecursively(packDirectory(context, packId));
    }

    /**
     * Called off the UI thread with the picked document's bytes. The pack's default edits are
     * applied to the new sticker, keeping the import as its original.
     */
    public static synchronized void addSticker(Context context, String packId, byte[] source)
            throws IOException {
        addEncoded(context, packId, keptOrEncoded(source));
    }

    /** Like {@link #addSticker}, but returns false if the pack already has the same image. */
    static synchronized boolean addIfNew(Context context, String packId, byte[] source)
            throws IOException {
        Encoded encoded = keptOrEncoded(source);
        List<Pack> packs = load(context);
        if (hasImage(context, packs.get(indexOf(packs, packId)), encoded.bytes, null)) {
            return false;
        }
        addEncoded(context, packId, encoded);
        return true;
    }

    /** Whether the pack has exactly this original image, with these edits unless null. */
    private static boolean hasImage(Context context, Pack pack, byte[] bytes, Edits edits)
            throws IOException {
        for (String sticker : pack.stickers) {
            if (edits != null && !edits.equals(pack.editsOf(sticker))) continue;
            File image = stickerFile(context, pack.id, pack.sourceOf(sticker));
            if (image.length() == bytes.length && java.util.Arrays.equals(bytes,
                    java.nio.file.Files.readAllBytes(image.toPath()))) {
                return true;
            }
        }
        return false;
    }

    private static void addEncoded(Context context, String packId, Encoded encoded)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack pack = packs.get(index);
        String added = insertSticker(context, packs, index, pack.stickers.size(), encoded);
        if (!pack.defaults.isEmpty()) saveEdited(context, packId, added, pack.defaults);
    }

    /** Deletes several stickers; returns how many could not be deleted. */
    public static int deleteStickers(Context context, String packId, List<String> fileNames) {
        int failed = 0;
        for (String fileName : fileNames) {
            try {
                deleteSticker(context, packId, fileName);
            } catch (IOException | RuntimeException failure) {
                failed++;
            }
        }
        return failed;
    }

    /** Editor settings; outline width is given for a 512 px sticker and scaled to its size. */
    public static final class Edits {
        public final int backgroundTolerance;
        /** 0 to 100; 100 rounds the shorter side fully. */
        public final int cornerPercent;
        public final int outlineWidth;
        public final int outlineColor;

        public Edits(int backgroundTolerance, int cornerPercent, int outlineWidth,
                int outlineColor) {
            this.backgroundTolerance = backgroundTolerance;
            this.cornerPercent = cornerPercent;
            this.outlineWidth = outlineWidth;
            this.outlineColor = outlineColor;
        }

        public static final Edits NONE = new Edits(0, 0, 0, 0xFFFFFFFF);

        public boolean isEmpty() {
            return backgroundTolerance <= 0 && cornerPercent <= 0 && outlineWidth <= 0;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Edits)) return false;
            Edits that = (Edits) other;
            if (isEmpty() && that.isEmpty()) return true;
            return backgroundTolerance == that.backgroundTolerance
                    && cornerPercent == that.cornerPercent
                    && outlineWidth == that.outlineWidth
                    && (outlineWidth == 0 || outlineColor == that.outlineColor);
        }

        @Override public int hashCode() {
            return isEmpty() ? 0 : java.util.Objects.hash(
                    backgroundTolerance, cornerPercent, outlineWidth,
                    outlineWidth == 0 ? 0 : outlineColor);
        }
    }

    public static final class Rendered {
        public final Bitmap bitmap;
        /** Background removal was asked for but the edges had no plain colour. */
        public final boolean backgroundNotFound;

        Rendered(Bitmap bitmap, boolean backgroundNotFound) {
            this.bitmap = bitmap;
            this.backgroundNotFound = backgroundNotFound;
        }
    }

    /** Decoded pixels of a source image, optionally after background removal. */
    private static final class Stage {
        final String key;
        final int[] pixels;
        final int width;
        final int height;
        final boolean backgroundNotFound;

        Stage(String key, int[] pixels, int width, int height, boolean backgroundNotFound) {
            this.key = key;
            this.pixels = pixels;
            this.width = width;
            this.height = height;
            this.backgroundNotFound = backgroundNotFound;
        }
    }

    private static final Object STAGE_LOCK = new Object();
    // One decoded source and one background-removal result: dragging the corner or outline
    // slider re-renders without decoding the file or repeating the flood fill.
    private static Stage sourceStage;
    private static Stage backgroundStage;

    private static Stage stage(File file, int tolerance) throws IOException {
        String sourceKey = file.getPath() + "@" + file.lastModified() + ":" + file.length();
        synchronized (STAGE_LOCK) {
            if (sourceStage == null || !sourceStage.key.equals(sourceKey)) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                Bitmap source = BitmapFactory.decodeFile(file.getPath(), options);
                if (source == null) throw new IOException("Sticker could not be decoded");
                int width = source.getWidth();
                int height = source.getHeight();
                int[] pixels = new int[width * height];
                source.getPixels(pixels, 0, width, 0, 0, width, height);
                source.recycle();
                sourceStage = new Stage(sourceKey, pixels, width, height, false);
                backgroundStage = null;
            }
            if (tolerance <= 0) return sourceStage;
            String backgroundKey = sourceKey + "#" + tolerance;
            if (backgroundStage == null || !backgroundStage.key.equals(backgroundKey)) {
                int[] pixels = sourceStage.pixels.clone();
                int removed = GboardCustomStickersBackgroundRemover.remove(
                        pixels, sourceStage.width, sourceStage.height, tolerance);
                boolean notFound = removed == 0 || removed == pixels.length;
                backgroundStage = new Stage(backgroundKey, notFound ? sourceStage.pixels : pixels,
                        sourceStage.width, sourceStage.height, notFound);
            }
            return backgroundStage;
        }
    }

    /** Applies the edits to a sticker file; used for both the live preview and saving. */
    public static Rendered render(File file, Edits edits) throws IOException {
        Stage stage = stage(file, edits.backgroundTolerance);
        int width = stage.width;
        int height = stage.height;
        // Later steps edit in place; the cached stage must stay untouched.
        int[] pixels = stage.pixels.clone();
        boolean backgroundNotFound = stage.backgroundNotFound;
        // Drop empty transparent margins so the content fills the sticker after scaling below.
        int[] bounds = GboardCustomStickersBackgroundRemover.visibleBounds(pixels, width, height);
        if (bounds != null && (bounds[2] - bounds[0] < width || bounds[3] - bounds[1] < height)) {
            int croppedWidth = bounds[2] - bounds[0];
            int croppedHeight = bounds[3] - bounds[1];
            int[] cropped = new int[croppedWidth * croppedHeight];
            for (int y = 0; y < croppedHeight; y++) {
                System.arraycopy(pixels, (bounds[1] + y) * width + bounds[0],
                        cropped, y * croppedWidth, croppedWidth);
            }
            pixels = cropped;
            width = croppedWidth;
            height = croppedHeight;
        }
        if (edits.cornerPercent > 0) {
            GboardCustomStickersCorners.round(pixels, width, height, edits.cornerPercent);
        }
        if (edits.outlineWidth > 0) {
            int radius = Math.max(1, Math.round(
                    edits.outlineWidth * Math.max(width, height) / (float) MAX_STICKER_EDGE_PX));
            pixels = GboardCustomStickersOutline.apply(
                    pixels, width, height, radius, edits.outlineColor);
            width += 2 * radius;
            height += 2 * radius;
        }
        Bitmap result = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
        // Edited stickers always fill the 512 px box, enlarging small or cropped content.
        float scale = (float) MAX_STICKER_EDGE_PX / Math.max(width, height);
        if (scale != 1f) {
            Bitmap scaled = Bitmap.createScaledBitmap(result,
                    Math.max(1, Math.round(width * scale)),
                    Math.max(1, Math.round(height * scale)), true);
            result.recycle();
            result = scaled;
        }
        return new Rendered(result, backgroundNotFound);
    }

    /**
     * Re-renders the sticker from its original image with {@code edits}, in place: it keeps its
     * position and cover role, and the original stays on disk so it can be edited again.
     * Empty edits restore the original, and so does any edit of an animated original: edits
     * render one still frame, so animated stickers always stay as they are. Returns the
     * sticker's new file name. Off the UI thread.
     */
    public static synchronized String saveEdited(Context context, String packId, String fileName,
            Edits edits) throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = packs.get(index);
        int position = old.stickers.indexOf(fileName);
        if (position < 0) throw new IOException("Unknown sticker");
        String source = old.sourceOf(fileName);
        if (!edits.isEmpty() && isAnimated(stickerFile(context, packId, source))) {
            edits = Edits.NONE;
        }
        if (old.editsOf(fileName).equals(edits)) return fileName;
        Map<String, Edited> edited = new LinkedHashMap<>(old.edited);
        edited.remove(fileName);
        File written = null;
        String shown = source;
        if (!edits.isEmpty()) {
            Rendered rendered = render(stickerFile(context, packId, source), edits);
            try {
                written = writeSticker(context, packId, encodeBitmap(rendered.bitmap));
            } finally {
                rendered.bitmap.recycle();
            }
            shown = written.getName();
            edited.put(shown, new Edited(source, edits));
        }
        List<String> stickers = new ArrayList<>(old.stickers);
        stickers.set(position, shown);
        String cover = fileName.equals(old.cover) ? shown : old.cover;
        packs.set(index, old.withStickers(stickers, cover, edited));
        if (written != null) {
            saveOrDelete(context, packs, written);
        } else {
            save(context, packs);
        }
        // The previous render is no longer referenced; the original is never deleted here.
        if (!fileName.equals(source)) {
            //noinspection ResultOfMethodCallIgnored
            stickerFile(context, packId, fileName).delete();
        }
        return shown;
    }

    private static String insertSticker(Context context, List<Pack> packs, int index,
            int position, Encoded encoded) throws IOException {
        Pack old = packs.get(index);
        File target = writeSticker(context, old.id, encoded);
        List<String> stickers = new ArrayList<>(old.stickers);
        stickers.add(position, target.getName());
        packs.set(index, old.withStickers(stickers, old.cover, old.edited));
        saveOrDelete(context, packs, target);
        return target.getName();
    }

    private static File writeSticker(Context context, String packId, Encoded encoded)
            throws IOException {
        File directory = packDirectory(context, packId);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Sticker folder could not be created");
        }
        File target = new File(directory, newId() + "." + encoded.extension);
        try (FileOutputStream output = new FileOutputStream(target)) {
            output.write(encoded.bytes);
        }
        return target;
    }

    private static void saveOrDelete(Context context, List<Pack> packs, File written)
            throws IOException {
        try {
            save(context, packs);
        } catch (IOException failure) {
            //noinspection ResultOfMethodCallIgnored
            written.delete();
            throw failure;
        }
    }

    public static synchronized void deleteSticker(Context context, String packId, String fileName)
            throws IOException {
        List<Pack> packs = new ArrayList<>(load(context));
        int index = indexOf(packs, packId);
        Pack old = packs.get(index);
        List<String> stickers = new ArrayList<>(old.stickers);
        if (!stickers.remove(fileName)) throw new IOException("Unknown sticker");
        Map<String, Edited> edited = new LinkedHashMap<>(old.edited);
        edited.remove(fileName);
        packs.set(index, old.withStickers(stickers, old.cover, edited));
        save(context, packs);
        //noinspection ResultOfMethodCallIgnored
        stickerFile(context, packId, fileName).delete();
        String source = old.sourceOf(fileName);
        if (!source.equals(fileName)) {
            //noinspection ResultOfMethodCallIgnored
            stickerFile(context, packId, source).delete();
        }
    }

    /** A zip with {@code pack.json} and every shown and original image of the pack. */
    public static void exportPack(Context context, String packId, java.io.OutputStream output)
            throws IOException {
        Pack pack = findPack(context, packId);
        if (pack == null) throw new IOException("Unknown sticker pack");
        // Streamed file by file so a large pack never sits in memory at once.
        ZipOutputStream zip = new ZipOutputStream(output);
        writePack(context, zip, pack, "");
        // The caller owns and closes the output stream.
        zip.finish();
    }

    /** Every pack in one zip, each in a {@code <packId>/} folder laid out like exportPack. */
    public static void exportAll(Context context, java.io.OutputStream output) throws IOException {
        List<Pack> packs = load(context);
        if (packs.isEmpty()) throw new IOException("No sticker packs");
        ZipOutputStream zip = new ZipOutputStream(output);
        for (Pack pack : packs) writePack(context, zip, pack, pack.id + "/");
        zip.finish();
    }

    private static void writePack(Context context, ZipOutputStream zip, Pack pack, String prefix)
            throws IOException {
        try {
            zip.putNextEntry(new ZipEntry(prefix + ARCHIVE_INDEX));
            zip.write(toJson(Collections.singletonList(pack)).getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        } catch (JSONException failure) {
            throw new IOException("Sticker pack could not be exported", failure);
        }
        java.util.Set<String> files = new java.util.LinkedHashSet<>(pack.stickers);
        for (Edited record : pack.edited.values()) files.add(record.source);
        for (String file : files) {
            File image = stickerFile(context, pack.id, file);
            if (!image.isFile()) continue;
            zip.putNextEntry(new ZipEntry(prefix + file));
            java.nio.file.Files.copy(image.toPath(), zip);
            zip.closeEntry();
        }
    }

    /** One pack being read out of an archive; its images go straight to its new folder. */
    private static final class Incoming {
        final String packId = newId();
        final java.util.Set<String> images = new java.util.LinkedHashSet<>();
        String json;
        String title;
    }

    /**
     * Adds the packs of an archive as new packs and returns them. Accepts a single exported
     * pack, an {@link #exportAll} backup, and plain zips of images such as WhatsApp
     * {@code .wastickers} files: a folder without {@code pack.json} becomes one pack named by
     * its {@code title.txt}, else {@code fallbackName}. Untrusted input: entry names never
     * reach the file system, and sizes and entry counts are capped. Off the UI thread.
     */
    public static synchronized List<Pack> importArchive(Context context, byte[] archive,
            String fallbackName) throws IOException {
        Map<String, Incoming> folders = new LinkedHashMap<>();
        try {
            long total = 0;
            int entries = 0;
            try (ZipInputStream zip =
                         new ZipInputStream(new java.io.ByteArrayInputStream(archive))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (++entries > MAX_ARCHIVE_ENTRIES) throw new IOException("Too many entries");
                    if (entry.isDirectory()) continue;
                    String name = entry.getName();
                    int slash = name.lastIndexOf('/');
                    String folder = slash < 0 ? "" : name.substring(0, slash);
                    String base = name.substring(slash + 1);
                    if (base.startsWith(".") || name.startsWith("__MACOSX/")) continue;
                    byte[] bytes = readLimited(zip, MAX_IMPORT_BYTES);
                    total += bytes.length;
                    if (total > MAX_ARCHIVE_BYTES) throw new IOException("Archive is too large");
                    Incoming pack = folders.computeIfAbsent(folder, key -> new Incoming());
                    if (ARCHIVE_INDEX.equals(base)) {
                        pack.json = new String(bytes, StandardCharsets.UTF_8);
                    } else if ("title.txt".equalsIgnoreCase(base)) {
                        pack.title = new String(bytes, StandardCharsets.UTF_8).trim();
                    } else if (STICKER_FILE.matcher(base).matches() && isKeptAs(base, bytes)) {
                        // An exported pack: keep the name its index refers to.
                        if (pack.images.add(base)) write(context, pack, base, bytes);
                    } else if (!base.toLowerCase(java.util.Locale.ROOT).startsWith("tray")) {
                        // A plain image; WhatsApp's tray icon is skipped.
                        Encoded encoded;
                        try {
                            encoded = keptOrEncoded(bytes);
                        } catch (IOException notAnImage) {
                            continue;
                        }
                        String file = newId() + "." + encoded.extension;
                        pack.images.add(file);
                        write(context, pack, file, encoded.bytes);
                    }
                }
            }
            List<Pack> added = new ArrayList<>();
            for (Incoming incoming : folders.values()) {
                Pack pack = incoming.json != null ? fromExport(incoming)
                        : fromImages(incoming, fallbackName);
                if (pack == null) {
                    deleteRecursively(packDirectory(context, incoming.packId));
                } else {
                    added.add(pack);
                }
            }
            if (added.isEmpty()) throw new IOException("Not a sticker pack");
            List<Pack> packs = new ArrayList<>(load(context));
            packs.addAll(added);
            save(context, packs);
            for (Pack pack : added) dropUnreferenced(context, pack);
            return added;
        } catch (IOException | RuntimeException failure) {
            for (Incoming incoming : folders.values()) {
                deleteRecursively(packDirectory(context, incoming.packId));
            }
            throw failure;
        }
    }

    /**
     * Adds the stickers of an archive to an existing pack, skipping images it already has.
     * Stickers without edits of their own get the pack's default edits. Returns how many were
     * added and how many skipped. Off the UI thread, and not synchronized as a whole: rendering
     * many edits under one lock would freeze the keyboard while it waits to load the packs.
     */
    public static int[] importInto(Context context, String targetId, byte[] archive)
            throws IOException {
        int[] counts = new int[2];
        List<Pack> imported = importArchive(context, archive, "Import");
        try {
            for (Pack pack : imported) {
                // Read again for each pack, so it includes what the previous one added.
                List<Pack> packs = load(context);
                Pack target = packs.get(indexOf(packs, targetId));
                List<String> moving = new ArrayList<>();
                for (String sticker : pack.stickers) {
                    boolean edited = pack.edited.containsKey(sticker);
                    File image = stickerFile(context, pack.id, pack.sourceOf(sticker));
                    if (hasImage(context, target,
                            java.nio.file.Files.readAllBytes(image.toPath()),
                            edited ? pack.editsOf(sticker) : null)) {
                        counts[1]++;
                        continue;
                    }
                    String shown = sticker;
                    if (!edited && !target.defaults.isEmpty()) {
                        try {
                            shown = saveEdited(context, pack.id, sticker, target.defaults);
                        } catch (IOException | RuntimeException failure) {
                            // One image that cannot be edited must not stop the others.
                            android.util.Log.w("GboardPatches",
                                    "Failed to apply default sticker edits", failure);
                        }
                    }
                    moving.add(shown);
                }
                moveToPack(context, pack.id, moving, targetId);
                counts[0] += moving.size();
            }
        } finally {
            // Only the temporary packs; the picked file still has anything that was not moved.
            for (Pack pack : imported) deletePack(context, pack.id);
        }
        return counts;
    }

    private static void write(Context context, Incoming pack, String file, byte[] bytes)
            throws IOException {
        File directory = packDirectory(context, pack.packId);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Sticker folder could not be created");
        }
        try (FileOutputStream output = new FileOutputStream(new File(directory, file))) {
            output.write(bytes);
        }
    }

    /** The exported pack under a new id, keeping only what the archive really holds. */
    private static Pack fromExport(Incoming incoming) throws IOException {
        Pack exported;
        try {
            List<Pack> parsed = fromJson(incoming.json);
            if (parsed.isEmpty()) return null;
            exported = parsed.get(0);
        } catch (JSONException failure) {
            throw new IOException("Not a sticker pack", failure);
        }
        List<String> stickers = new ArrayList<>();
        for (String sticker : exported.stickers) {
            if (incoming.images.contains(sticker)) stickers.add(sticker);
        }
        Map<String, Edited> edited = new LinkedHashMap<>();
        for (Map.Entry<String, Edited> record : exported.edited.entrySet()) {
            if (incoming.images.contains(record.getValue().source)) {
                edited.put(record.getKey(), record.getValue());
            }
        }
        return new Pack(incoming.packId, exported.name, stickers, exported.cover, edited,
                exported.defaults, exported.tags, exported.sort);
    }

    private static Pack fromImages(Incoming incoming, String fallbackName) {
        if (incoming.images.isEmpty()) return null;
        String name = cleanName(incoming.title == null ? "" : incoming.title);
        if (name.isEmpty()) name = cleanName(fallbackName == null ? "" : fallbackName);
        if (name.isEmpty()) name = "Stickers";
        return new Pack(incoming.packId, name, new ArrayList<>(incoming.images), null,
                Collections.emptyMap(), Edits.NONE);
    }

    /** Deletes images in the pack folder that its index does not reference. */
    private static void dropUnreferenced(Context context, Pack pack) {
        java.util.Set<String> needed = new java.util.HashSet<>(pack.stickers);
        for (Edited record : pack.edited.values()) needed.add(record.source);
        File[] files = packDirectory(context, pack.id).listFiles();
        if (files == null) return;
        for (File file : files) {
            //noinspection ResultOfMethodCallIgnored
            if (!needed.contains(file.getName())) file.delete();
        }
    }

    private static byte[] readLimited(java.io.InputStream input, int limit) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            if (output.size() + read > limit) throw new IOException("Archive entry is too large");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    /**
     * A PNG, WebP or GIF that already fits every sticker limit, stored as it is so animated
     * WebP and GIF stay animated; null for anything else.
     */
    private static Encoded kept(byte[] bytes) {
        if (bytes.length > MAX_STICKER_BYTES) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        String extension = "image/png".equals(bounds.outMimeType) ? "png"
                : "image/webp".equals(bounds.outMimeType) ? "webp"
                : "image/gif".equals(bounds.outMimeType) ? "gif" : null;
        boolean fits = bounds.outWidth > 0 && bounds.outWidth <= MAX_STICKER_EDGE_PX
                && bounds.outHeight > 0 && bounds.outHeight <= MAX_STICKER_EDGE_PX;
        return extension != null && fits ? new Encoded(bytes, extension) : null;
    }

    /** Whether {@code fileName} can hold {@code bytes} as they are, under a matching extension. */
    private static boolean isKeptAs(String fileName, byte[] bytes) {
        Encoded kept = kept(bytes);
        return kept != null && fileName.endsWith("." + kept.extension);
    }

    /** Kept as it is when it fits the sticker limits, otherwise re-encoded as a still image. */
    static Encoded keptOrEncoded(byte[] source) throws IOException {
        Encoded kept = source == null ? null : kept(source);
        return kept != null ? kept : encodeSticker(source);
    }

    static boolean isAnimated(byte[] bytes) {
        try {
            return isAnimated(new java.io.ByteArrayInputStream(bytes));
        } catch (IOException unreadable) {
            return false;
        }
    }

    /** Reads only up to the second frame, so it is cheap enough for the settings UI thread. */
    static boolean isAnimated(File file) {
        try (java.io.InputStream input =
                     new java.io.BufferedInputStream(new java.io.FileInputStream(file))) {
            return isAnimated(input);
        } catch (IOException unreadable) {
            return false;
        }
    }

    /** An animated WebP (VP8X animation flag) or a GIF with more than one frame. */
    private static boolean isAnimated(java.io.InputStream input) throws IOException {
        java.io.DataInputStream in = new java.io.DataInputStream(input);
        byte[] head = new byte[6];
        in.readFully(head);
        String signature = new String(head, StandardCharsets.ISO_8859_1);
        if (signature.startsWith("RIFF")) {
            // RIFF size (4 bytes, 2 of them already read), "WEBP", "VP8X", chunk size, flags.
            byte[] rest = new byte[15];
            in.readFully(rest);
            return new String(rest, 2, 8, StandardCharsets.ISO_8859_1).equals("WEBPVP8X")
                    && (rest[14] & 0x02) != 0;
        }
        if (!signature.equals("GIF87a") && !signature.equals("GIF89a")) return false;
        skip(in, 4);
        int packed = in.readUnsignedByte();
        skip(in, 2);
        if ((packed & 0x80) != 0) skip(in, 3 << ((packed & 7) + 1));
        int frames = 0;
        while (true) {
            int block = in.read();
            if (block == 0x2C) {
                if (++frames > 1) return true;
                skip(in, 8);
                int local = in.readUnsignedByte();
                if ((local & 0x80) != 0) skip(in, 3 << ((local & 7) + 1));
                skip(in, 1);
                skipSubBlocks(in);
            } else if (block == 0x21) {
                skip(in, 1);
                skipSubBlocks(in);
            } else {
                // Trailer, end of file or a broken block.
                return false;
            }
        }
    }

    private static void skipSubBlocks(java.io.DataInputStream in) throws IOException {
        for (int size = in.readUnsignedByte(); size > 0; size = in.readUnsignedByte()) {
            skip(in, size);
        }
    }

    private static void skip(java.io.DataInputStream in, int count) throws IOException {
        if (in.skipBytes(count) != count) throw new java.io.EOFException();
    }

    public static File stickerFile(Context context, String packId, String fileName) {
        return new File(packDirectory(context, packId), fileName);
    }

    static String toJson(List<Pack> packs) throws JSONException {
        JSONArray array = new JSONArray();
        for (Pack pack : packs) {
            JSONArray stickers = new JSONArray();
            for (String sticker : pack.stickers) stickers.put(sticker);
            JSONObject item = new JSONObject()
                    .put("id", pack.id)
                    .put("name", pack.name)
                    .put("stickers", stickers);
            if (pack.cover != null) item.put("cover", pack.cover);
            if (pack.sort != Sort.MANUAL) item.put("sort", pack.sort.name());
            if (!pack.edited.isEmpty()) {
                JSONObject edited = new JSONObject();
                for (Map.Entry<String, Edited> entry : pack.edited.entrySet()) {
                    edited.put(entry.getKey(), editsToJson(entry.getValue().edits)
                            .put("source", entry.getValue().source));
                }
                item.put("edited", edited);
            }
            if (!pack.defaults.isEmpty()) item.put("defaults", editsToJson(pack.defaults));
            if (!pack.tags.isEmpty()) {
                JSONObject tags = new JSONObject();
                for (Map.Entry<String, String> entry : pack.tags.entrySet()) {
                    tags.put(entry.getKey(), entry.getValue());
                }
                item.put("tags", tags);
            }
            array.put(item);
        }
        return new JSONObject().put("version", 1).put("packs", array).toString();
    }

    private static JSONObject editsToJson(Edits edits) throws JSONException {
        return new JSONObject()
                .put("background", edits.backgroundTolerance)
                .put("corners", edits.cornerPercent)
                .put("outline", edits.outlineWidth)
                .put("color", edits.outlineColor);
    }

    /** Clamped: these values size buffers when a sticker is rendered. */
    private static Edits editsFromJson(JSONObject json) {
        return new Edits(
                clamp(json.optInt("background"), 0, 255),
                clamp(json.optInt("corners"), 0, 100),
                clamp(json.optInt("outline"), 0, MAX_OUTLINE_WIDTH),
                json.optInt("color", 0xFFFFFFFF));
    }

    /** Drops entries whose id or file name could escape the sticker folder. */
    static List<Pack> fromJson(String json) throws JSONException {
        JSONArray array = new JSONObject(json).optJSONArray("packs");
        if (array == null) return Collections.emptyList();
        List<Pack> packs = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "");
            String name = cleanName(item.optString("name", ""));
            if (!PACK_ID.matcher(id).matches() || name.isEmpty()) continue;
            List<String> stickers = new ArrayList<>();
            JSONArray files = item.optJSONArray("stickers");
            for (int j = 0; files != null && j < files.length(); j++) {
                String file = files.optString(j, "");
                if (STICKER_FILE.matcher(file).matches()) stickers.add(file);
            }
            Map<String, Edited> edited = new LinkedHashMap<>();
            JSONObject editedJson = item.optJSONObject("edited");
            if (editedJson != null) {
                java.util.Iterator<String> keys = editedJson.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject record = editedJson.optJSONObject(key);
                    if (record == null) continue;
                    edited.put(key, new Edited(record.optString("source", ""),
                            editsFromJson(record)));
                }
            }
            JSONObject defaults = item.optJSONObject("defaults");
            Map<String, String> tags = new LinkedHashMap<>();
            JSONObject tagsJson = item.optJSONObject("tags");
            if (tagsJson != null) {
                java.util.Iterator<String> keys = tagsJson.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    tags.put(key, tagsJson.optString(key, ""));
                }
            }
            // Pack keeps only a cover, edit records and tags that point at its sticker files.
            packs.add(new Pack(id, name, stickers, item.optString("cover", null), edited,
                    defaults == null ? Edits.NONE : editsFromJson(defaults), tags,
                    sortFromJson(item.optString("sort", ""))));
        }
        return packs;
    }

    private static Sort sortFromJson(String name) {
        for (Sort sort : Sort.values()) {
            if (sort.name().equals(name)) return sort;
        }
        return Sort.MANUAL;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    static String cleanName(String name) {
        String trimmed = name == null ? "" : name.trim();
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }

    private static void save(Context context, List<Pack> packs) throws IOException {
        File directory = rootDirectory(context);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Sticker folder could not be created");
        }
        AtomicFile file = new AtomicFile(indexFile(context));
        FileOutputStream output = file.startWrite();
        try {
            output.write(toJson(packs).getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (IOException | JSONException | RuntimeException failure) {
            file.failWrite(output);
            cachedStamp = null;
            throw new IOException("Sticker packs could not be saved", failure);
        }
        File index = indexFile(context);
        cachedPacks = Collections.unmodifiableList(new ArrayList<>(packs));
        cachedStamp = index.lastModified() + ":" + index.length();
    }

    private static int indexOf(List<Pack> packs, String packId) throws IOException {
        for (int i = 0; i < packs.size(); i++) {
            if (packs.get(i).id.equals(packId)) return i;
        }
        throw new IOException("Unknown sticker pack");
    }

    private static File rootDirectory(Context context) {
        return new File(context.getFilesDir(), DIRECTORY);
    }

    private static File indexFile(Context context) {
        return new File(rootDirectory(context), INDEX_FILE);
    }

    private static File packDirectory(Context context, String packId) {
        return new File(rootDirectory(context), packId);
    }

    private static String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteRecursively(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    static final class Encoded {
        final byte[] bytes;
        final String extension;

        Encoded(byte[] bytes, String extension) {
            this.bytes = bytes;
            this.extension = extension;
        }
    }

    /** Fits the image inside MAX_STICKER_EDGE_PX, keeping alpha; never enlarges. */
    static Encoded encodeSticker(byte[] source) throws IOException {
        if (source == null || source.length == 0 || source.length > MAX_IMPORT_BYTES) {
            throw new IOException("Image is empty or too large");
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(source, 0, source.length, bounds);
        if (!("image/png".equals(bounds.outMimeType)
                || "image/jpeg".equals(bounds.outMimeType)
                || "image/webp".equals(bounds.outMimeType)
                || "image/gif".equals(bounds.outMimeType))
                || bounds.outWidth <= 0 || bounds.outHeight <= 0
                || (long) bounds.outWidth * bounds.outHeight > MAX_SOURCE_PIXELS) {
            throw new IOException("Unsupported image or dimensions");
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inSampleSize = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2)
                >= MAX_STICKER_EDGE_PX * 2) {
            options.inSampleSize *= 2;
        }
        Bitmap decoded = BitmapFactory.decodeByteArray(source, 0, source.length, options);
        if (decoded == null) throw new IOException("Image could not be decoded");
        Bitmap scaled = decoded;
        try {
            float scale = Math.min(1f, (float) MAX_STICKER_EDGE_PX
                    / Math.max(decoded.getWidth(), decoded.getHeight()));
            if (scale < 1f) {
                scaled = Bitmap.createScaledBitmap(decoded,
                        Math.max(1, Math.round(decoded.getWidth() * scale)),
                        Math.max(1, Math.round(decoded.getHeight() * scale)), true);
            }
            return encodeBitmap(scaled);
        } finally {
            if (scaled != decoded) scaled.recycle();
            decoded.recycle();
        }
    }

    /** Lossless PNG when it fits MAX_STICKER_BYTES, otherwise lossy WebP keeping alpha. */
    private static Encoded encodeBitmap(Bitmap bitmap) throws IOException {
        byte[] png = compress(bitmap, Bitmap.CompressFormat.PNG, 100);
        if (png != null && png.length <= MAX_STICKER_BYTES) return new Encoded(png, "png");
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        for (int quality = 90; quality >= 50; quality -= 10) {
            byte[] encoded = compress(bitmap, webp, quality);
            if (encoded != null && encoded.length <= MAX_STICKER_BYTES) {
                return new Encoded(encoded, "webp");
            }
        }
        throw new IOException("Image could not be saved");
    }

    private static byte[] compress(Bitmap bitmap, Bitmap.CompressFormat format, int quality) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        return bitmap.compress(format, quality, output) ? output.toByteArray() : null;
    }
}
