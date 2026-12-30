package app.morphe.extension.tiktok.stickers;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Durable storage for immutable sticker generations and last-complete favourite snapshots.
 *
 * <p>All behavioural state lives under {@code noBackupFilesDir}. The provider reads the single
 * atomic root index and an immutable generation manifest, so it is safe in a cold process that
 * has never initialized TikTok's own services.
 */
final class StickerStore {
    private static final String TAG = "MorpheStickers";
    private static final String ROOT_NAME = "morphe_stickers";
    private static final String INDEX_NAME = "index.json";
    private static final String GENERATIONS_DIR = "generations";
    private static final String SNAPSHOTS_DIR = "snapshots";
    private static final String CACHE_DIR = "cache";
    private static final String CACHE_KEY_PREFIX = "tiktok-stickers-cache-v1\n";
    private static final String MANIFEST_NAME = "manifest.json";
    private static final int VERSION = 1;

    private static final Pattern HEX_ID = Pattern.compile("[a-f0-9]{16,64}");
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9_-]{1,128}");
    private static final Pattern SAFE_FILE = Pattern.compile("[A-Za-z0-9._-]{1,128}");

    private static final Object CACHE_LOCK = new Object();
    private static String cachedIndexKey;
    private static String cachedGenerationKey;
    private static Generation cachedGeneration;

    private StickerStore() {}

    static final class Index {
        final String salt;
        final String activeGenerationId;
        final String activeAccountScope;
        final long updatedAt;

        Index(String salt, String activeGenerationId, String activeAccountScope, long updatedAt) {
            this.salt = salt;
            this.activeGenerationId = activeGenerationId;
            this.activeAccountScope = activeAccountScope;
            this.updatedAt = updatedAt;
        }
    }

    static final class StickerRow {
        final String fileName;
        final String emoji;
        final String accessibility;

        StickerRow(String fileName, String emoji, String accessibility) {
            this.fileName = fileName;
            this.emoji = emoji;
            this.accessibility = accessibility;
        }
    }

    static final class Pack {
        final String id;
        final String name;
        final String version;
        final String trayFile;
        final boolean animated;
        final List<StickerRow> stickers;

        Pack(String id, String name, String version, String trayFile, boolean animated, List<StickerRow> stickers) {
            this.id = id;
            this.name = name;
            this.version = version;
            this.trayFile = trayFile;
            this.animated = animated;
            this.stickers = stickers;
        }
    }

    static final class Generation {
        final String generationId;
        final String accountScope;
        final long createdAt;
        final File directory;
        final List<Pack> packs;

        Generation(String generationId, String accountScope, long createdAt, File directory, List<Pack> packs) {
            this.generationId = generationId;
            this.accountScope = accountScope;
            this.createdAt = createdAt;
            this.directory = directory;
            this.packs = packs;
        }
    }

    static final class PackSummary {
        final String id;
        final String name;
        final String version;
        final int stickerCount;

        PackSummary(String id, String name, String version, int stickerCount) {
            this.id = id;
            this.name = name;
            this.version = version;
            this.stickerCount = stickerCount;
        }
    }

    static final class SnapshotItem {
        final String id;
        final int stickerType;
        final long favTime;

        SnapshotItem(String id, int stickerType, long favTime) {
            this.id = id;
            this.stickerType = stickerType;
            this.favTime = favTime;
        }

        String identity() {
            return id + "\u0000" + stickerType;
        }
    }

    static final class Snapshot {
        final String accountScope;
        final long completedAt;
        final String contentVersion;
        final List<SnapshotItem> items;

        Snapshot(String accountScope, long completedAt, String contentVersion, List<SnapshotItem> items) {
            this.accountScope = accountScope;
            this.completedAt = completedAt;
            this.contentVersion = contentVersion;
            this.items = items;
        }
    }

    static File root(Context context) {
        File base = context.getNoBackupFilesDir();
        if (base == null) base = context.getFilesDir();
        return new File(base, ROOT_NAME);
    }

    static File indexFile(Context context) {
        return new File(root(context), INDEX_NAME);
    }

    static File generationsDir(Context context) {
        return new File(root(context), GENERATIONS_DIR);
    }

    static File snapshotsDir(Context context) {
        return new File(root(context), SNAPSHOTS_DIR);
    }

    static File cacheDir(Context context, String accountScope) throws IOException {
        if (accountScope == null || !SAFE_ID.matcher(accountScope).matches()) {
            throw new IOException("bad account scope");
        }
        return new File(new File(root(context), CACHE_DIR), accountScope);
    }

    static File cacheStickerFile(File cacheDir, String identity) {
        String key = StickerUtil.sha256Hex(CACHE_KEY_PREFIX + (identity == null ? "" : identity));
        return new File(cacheDir, key + ".webp");
    }

    static File cacheStickerFile(Context context, String accountScope, String identity) throws IOException {
        return cacheStickerFile(cacheDir(context, accountScope), identity);
    }

    /** Returns previously converted, validated WebP bytes, or null if this entry is unusable. */
    static byte[] readCachedSticker(File file) {
        if (file == null || !file.isFile()) return null;
        try {
            long length = file.length();
            if (length <= 0 || length > StickerContract.MAX_ANIMATED_WEBP_BYTES) return null;
            byte[] data = StickerUtil.readFile(file, StickerContract.MAX_ANIMATED_WEBP_BYTES);
            if (data.length == 0 || !WebpWriter.check(data).ok()) return null;
            return data;
        } catch (Throwable error) {
            return null;
        }
    }

    static void writeCachedSticker(File file, byte[] data) throws IOException {
        if (file == null || data == null || data.length == 0
                || data.length > StickerContract.MAX_ANIMATED_WEBP_BYTES
                || !WebpWriter.check(data).ok()) {
            throw new IOException("invalid cached sticker");
        }
        StickerUtil.writeAtomicFast(file, data);
    }

    /** Deletes cache entries for stickers that are no longer in the current saved set. */
    static void pruneCache(File cacheDir, Set<String> activeFiles) {
        if (cacheDir == null || activeFiles == null) return;
        try {
            File[] children = cacheDir.listFiles();
            if (children == null) return;
            for (File child : children) {
                if (!child.isFile()) continue;
                String name = child.getName();
                if (name.endsWith(".webp")) {
                    if (!activeFiles.contains(name)) {
                        //noinspection ResultOfMethodCallIgnored
                        child.delete();
                    }
                } else if (name.startsWith(".") && name.contains(".tmp-")) {
                    //noinspection ResultOfMethodCallIgnored
                    child.delete();
                }
            }
        } catch (Throwable error) {
            Log.w(TAG, "Unable to prune sticker cache: " + error.getClass().getSimpleName());
        }
    }

    static synchronized Index loadOrCreateIndex(Context context) throws IOException {
        File indexFile = indexFile(context);
        Index existing = readIndexStrict(indexFile);
        if (existing != null && existing.salt != null && !existing.salt.isEmpty()) return existing;

        String salt = existing != null && existing.salt != null && !existing.salt.isEmpty()
                ? existing.salt
                : StickerUtil.randomHex(16);
        Index created = new Index(
                salt,
                existing != null ? existing.activeGenerationId : null,
                existing != null ? existing.activeAccountScope : null,
                System.currentTimeMillis());
        writeIndex(context, created);
        return created;
    }

    private static Index readIndexStrict(File file) throws IOException {
        if (file == null || !file.exists()) return null;
        try {
            byte[] bytes = StickerUtil.readFile(file, 256 * 1024);
            JSONObject json = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            int version = json.optInt("version", -1);
            if (version != VERSION) throw new IOException("unsupported index version");
            String salt = json.optString("salt", "");
            if (!HEX_ID.matcher(salt).matches()) throw new IOException("bad salt");
            String activeGenerationId = json.isNull("activeGenerationId")
                    ? null : json.optString("activeGenerationId", null);
            String activeAccountScope = json.isNull("activeAccountScope")
                    ? null : json.optString("activeAccountScope", null);
            if (activeGenerationId != null && !HEX_ID.matcher(activeGenerationId).matches()) {
                throw new IOException("bad generation id");
            }
            if (activeAccountScope != null && !SAFE_ID.matcher(activeAccountScope).matches()) {
                throw new IOException("bad account scope");
            }
            return new Index(salt, activeGenerationId, activeAccountScope,
                    json.optLong("updatedAt", 0L));
        } catch (JSONException | IOException error) {
            throw new IOException("invalid sticker index", error);
        }
    }

    static void writeIndex(Context context, Index index) throws IOException {
        try {
            JSONObject json = new JSONObject();
            json.put("version", VERSION);
            json.put("salt", index.salt);
            json.put("activeGenerationId", index.activeGenerationId == null
                    ? JSONObject.NULL : index.activeGenerationId);
            json.put("activeAccountScope", index.activeAccountScope == null
                    ? JSONObject.NULL : index.activeAccountScope);
            json.put("updatedAt", index.updatedAt);
            StickerUtil.writeAtomic(indexFile(context),
                    json.toString().getBytes(StandardCharsets.UTF_8));
        } catch (JSONException impossible) {
            throw new IOException("could not encode index", impossible);
        }
    }

    static Index readIndexLenient(Context context) {
        try {
            return readIndexStrict(indexFile(context));
        } catch (Throwable error) {
            Log.w(TAG, "Sticker index is unavailable: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static File newStagingDir(Context context) throws IOException {
        File generations = generationsDir(context);
        if (!generations.exists() && !generations.mkdirs() && !generations.isDirectory()) {
            throw new IOException("could not create generations directory");
        }
        File staging = new File(generations, ".staging-" + StickerUtil.randomHex(8));
        if (!staging.mkdirs()) throw new IOException("could not create staging directory");
        return staging;
    }

    static void writeManifest(File stagingDir, Generation generation) throws IOException {
        try {
            JSONObject root = new JSONObject();
            root.put("version", VERSION);
            root.put("generationId", generation.generationId);
            root.put("accountScope", generation.accountScope);
            root.put("createdAt", generation.createdAt);
            JSONArray packs = new JSONArray();
            for (Pack pack : generation.packs) {
                JSONObject item = new JSONObject();
                item.put("id", pack.id);
                item.put("name", pack.name);
                item.put("version", pack.version);
                item.put("tray", pack.trayFile);
                item.put("animated", pack.animated);
                JSONArray stickers = new JSONArray();
                for (StickerRow row : pack.stickers) {
                    JSONObject sticker = new JSONObject();
                    sticker.put("file", row.fileName);
                    sticker.put("emoji", row.emoji);
                    sticker.put("accessibility", row.accessibility);
                    stickers.put(sticker);
                }
                item.put("stickers", stickers);
                packs.put(item);
            }
            root.put("packs", packs);
            StickerUtil.writeFile(new File(stagingDir, MANIFEST_NAME),
                    root.toString().getBytes(StandardCharsets.UTF_8));
        } catch (JSONException impossible) {
            throw new IOException("could not encode manifest", impossible);
        }
    }

    /**
     * Verifies a staged generation: the manifest parses strictly and every listed sticker/tray
     * file exists inside the staging root with unique, bounded, correctly signed content.
     */
    static void validateStaging(File stagingDir, Generation generation) throws IOException {
        File base = stagingDir.getCanonicalFile();
        if (!base.isDirectory()) throw new IOException("staging directory missing");
        if (generation == null || generation.generationId == null
                || !HEX_ID.matcher(generation.generationId).matches()) {
            throw new IOException("bad generation id");
        }
        if (generation.accountScope == null || !SAFE_ID.matcher(generation.accountScope).matches()) {
            throw new IOException("bad account scope");
        }
        Index temp = new Index("validate", generation.generationId, generation.accountScope, 0L);
        Generation parsed = readManifest(base, temp);
        if (parsed == null) throw new IOException("manifest validation failed");
        if (parsed.packs.isEmpty() || parsed.packs.size() != generation.packs.size()) {
            throw new IOException("manifest pack count changed");
        }
        Set<String> files = new HashSet<>();
        for (Pack pack : parsed.packs) {
            if (pack.stickers.size() < StickerContract.MIN_STICKERS_PER_PACK
                    || pack.stickers.size() > StickerContract.MAX_STICKERS_PER_PACK) {
                throw new IOException("pack sticker count out of range");
            }
            File tray = checkedStagingFile(base, pack.trayFile, files);
            checkMagicAndSize(tray, true);
            for (StickerRow row : pack.stickers) {
                File sticker = checkedStagingFile(base, row.fileName, files);
                checkMagicAndSize(sticker, false);
            }
        }
    }

    private static File checkedStagingFile(File base, String name, Set<String> files) throws IOException {
        if (!isSafeFileName(name) || !files.add(name)) throw new IOException("duplicate or unsafe file name");
        File file = new File(base, name).getCanonicalFile();
        if (!file.getPath().startsWith(base.getPath() + File.separator)) {
            throw new IOException("file escaped staging directory");
        }
        if (!file.isFile()) throw new IOException("staged file missing");
        return file;
    }

    private static void checkMagicAndSize(File file, boolean tray) throws IOException {
        long length = file.length();
        long max = tray ? StickerContract.MAX_TRAY_BYTES : StickerContract.MAX_ANIMATED_WEBP_BYTES;
        if (length <= 0 || length > max) throw new IOException("staged file size out of range");
        byte[] head = new byte[12];
        int read;
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            read = in.read(head);
        }
        if (tray) {
            if (read < 8 || (head[0] & 0xff) != 0x89 || head[1] != 'P' || head[2] != 'N' || head[3] != 'G') {
                throw new IOException("staged tray is not PNG");
            }
        } else {
            if (read < 12 || head[0] != 'R' || head[1] != 'I' || head[2] != 'F' || head[3] != 'F'
                    || head[8] != 'W' || head[9] != 'E' || head[10] != 'B' || head[11] != 'P') {
                throw new IOException("staged sticker is not WebP");
            }
        }
    }

    /**
     * Moves the complete staging directory into an immutable generation and atomically swaps the
     * root index. Any failure before the index rename leaves the previous index/generation intact.
     */
    static void publish(Context context, File stagingDir, Generation generation) throws IOException {
        Index current = loadOrCreateIndex(context);
        String previousGenerationId = current.activeGenerationId;
        File finalDir = new File(generationsDir(context), generation.generationId);
        File generations = generationsDir(context);
        if (!finalDir.getCanonicalPath().startsWith(generations.getCanonicalPath() + File.separator)) {
            throw new IOException("generation path escaped root");
        }
        if (finalDir.exists()) throw new IOException("generation already exists");
        if (!StickerUtil.renameAtomic(stagingDir, finalDir)) {
            throw new IOException("could not publish generation");
        }

        Index next = new Index(current.salt, generation.generationId,
                generation.accountScope, System.currentTimeMillis());
        try {
            writeIndex(context, next);
        } catch (IOException error) {
            // The old index still points at the old generation. Remove the unreferenced new one.
            StickerUtil.deleteRecursively(finalDir);
            throw error;
        }

        invalidateCache();
        cleanupGenerations(generations, generation.generationId, previousGenerationId);
    }

    private static void cleanupGenerations(File generations, String activeId, String previousId) {
        File[] children = generations.listFiles();
        if (children == null) return;
        for (File child : children) {
            String name = child.getName();
            if (name.equals(activeId) || name.equals(previousId) || name.startsWith(".staging-")) continue;
            if (HEX_ID.matcher(name).matches()) {
                StickerUtil.deleteRecursively(child);
            }
        }
    }

    static Generation readActiveGeneration(Context context) {
        try {
            Index index = readIndexStrict(indexFile(context));
            if (index == null || index.activeGenerationId == null) {
                invalidateCacheIfIndexChanged(context, null);
                return null;
            }
            return readGeneration(context, index);
        } catch (Throwable error) {
            Log.w(TAG, "Unable to read active sticker generation: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static Generation loadGenerationForAccount(Context context, String uid) {
        if (uid == null || uid.isEmpty()) return null;
        try {
            Index index = readIndexStrict(indexFile(context));
            if (index == null || index.activeGenerationId == null || index.activeAccountScope == null) {
                return null;
            }
            String scope = StickerContract.accountScope(index.salt, uid);
            if (!scope.equals(index.activeAccountScope)) return null;
            Generation generation = readGeneration(context, index);
            if (generation == null || !scope.equals(generation.accountScope)) return null;
            return generation;
        } catch (Throwable error) {
            Log.w(TAG, "Unable to restore sticker packs: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static List<PackSummary> summaries(Generation generation) {
        List<PackSummary> out = new ArrayList<>();
        if (generation == null) return out;
        for (Pack pack : generation.packs) {
            out.add(new PackSummary(pack.id, pack.name, pack.version, pack.stickers.size()));
        }
        return out;
    }

    private static void invalidateCache() {
        synchronized (CACHE_LOCK) {
            cachedIndexKey = null;
            cachedGenerationKey = null;
            cachedGeneration = null;
        }
    }

    private static void invalidateCacheIfIndexChanged(Context context, String indexKey) {
        synchronized (CACHE_LOCK) {
            if (indexKey == null || cachedIndexKey == null || !cachedIndexKey.equals(indexKey)) {
                cachedIndexKey = indexKey;
                cachedGenerationKey = null;
                cachedGeneration = null;
            }
        }
    }

    private static Generation readGeneration(Context context, Index index) throws IOException {
        String indexKey = index.salt + ":" + index.activeGenerationId + ":" + index.activeAccountScope;
        File generationDir = new File(generationsDir(context), index.activeGenerationId);
        File manifestFile = new File(generationDir, MANIFEST_NAME);
        String generationKey = indexKey + ":" + manifestFile.lastModified() + ":" + manifestFile.length();
        synchronized (CACHE_LOCK) {
            if (generationKey.equals(cachedGenerationKey)) {
                cachedIndexKey = indexKey;
                return cachedGeneration;
            }
        }
        Generation generation = readManifest(generationDir, index);
        synchronized (CACHE_LOCK) {
            cachedIndexKey = indexKey;
            cachedGenerationKey = generationKey;
            cachedGeneration = generation;
        }
        return generation;
    }

    private static Generation readManifest(File generationDir, Index index) throws IOException {
        File manifestFile = new File(generationDir, MANIFEST_NAME);
        if (!manifestFile.isFile()) return null;
        try {
            byte[] bytes = StickerUtil.readFile(manifestFile, 4 * 1024 * 1024);
            JSONObject root = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            if (root.optInt("version", -1) != VERSION) return null;
            String generationId = root.optString("generationId", "");
            if (!index.activeGenerationId.equals(generationId)) return null;
            String accountScope = root.optString("accountScope", "");
            if (accountScope.isEmpty() || !SAFE_ID.matcher(accountScope).matches()) return null;
            if (index.activeAccountScope != null && !accountScope.equals(index.activeAccountScope)) {
                return null;
            }
            JSONArray packsArray = root.optJSONArray("packs");
            if (packsArray == null || packsArray.length() == 0) return null;
            List<Pack> packs = new ArrayList<>();
            Set<String> packIds = new HashSet<>();
            for (int i = 0; i < packsArray.length(); i++) {
                JSONObject packJson = packsArray.getJSONObject(i);
                String id = packJson.getString("id");
                String name = packJson.getString("name");
                String version = packJson.getString("version");
                String tray = packJson.getString("tray");
                boolean animated = packJson.optBoolean("animated", true);
                if (!SAFE_ID.matcher(id).matches() || !packIds.add(id)) return null;
                if (name == null || name.isEmpty() || name.length() > 128) return null;
                if (version == null || version.isEmpty() || version.length() > 128) return null;
                if (!isSafeFileName(tray)) return null;
                JSONArray stickersArray = packJson.getJSONArray("stickers");
                int count = stickersArray.length();
                if (count < StickerContract.MIN_STICKERS_PER_PACK
                        || count > StickerContract.MAX_STICKERS_PER_PACK) {
                    return null;
                }
                List<StickerRow> stickers = new ArrayList<>();
                Set<String> files = new HashSet<>();
                for (int j = 0; j < count; j++) {
                    JSONObject stickerJson = stickersArray.getJSONObject(j);
                    String file = stickerJson.getString("file");
                    String emoji = stickerJson.optString("emoji", StickerContract.DEFAULT_EMOJI);
                    String accessibility = stickerJson.optString("accessibility", "");
                    if (!isSafeFileName(file) || !files.add(file)) return null;
                    if (file.equals(tray)) return null;
                    if (accessibility.length() > 250) return null;
                    stickers.add(new StickerRow(file, emoji, accessibility));
                }
                packs.add(new Pack(id, name, version, tray, animated, stickers));
            }
            return new Generation(index.activeGenerationId, accountScope,
                    root.optLong("createdAt", 0L), generationDir, packs);
        } catch (JSONException | IOException error) {
            Log.w(TAG, "Malformed sticker manifest: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static boolean isSafeFileName(String name) {
        return name != null && SAFE_FILE.matcher(name).matches() && !name.contains("..");
    }

    static File snapshotFile(Context context, String accountScope) {
        return new File(snapshotsDir(context), accountScope + ".json");
    }

    static void writeSnapshot(Context context, Snapshot snapshot) throws IOException {
        File dir = snapshotsDir(context);
        if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
            throw new IOException("could not create snapshots directory");
        }
        if (!SAFE_ID.matcher(snapshot.accountScope).matches()) {
            throw new IOException("bad account scope");
        }
        try {
            JSONObject root = new JSONObject();
            root.put("version", VERSION);
            root.put("accountScope", snapshot.accountScope);
            root.put("completedAt", snapshot.completedAt);
            root.put("contentVersion", snapshot.contentVersion);
            JSONArray items = new JSONArray();
            for (SnapshotItem item : snapshot.items) {
                JSONObject json = new JSONObject();
                json.put("id", item.id);
                json.put("type", item.stickerType);
                json.put("favTime", item.favTime);
                items.put(json);
            }
            root.put("items", items);
            StickerUtil.writeAtomic(snapshotFile(context, snapshot.accountScope),
                    root.toString().getBytes(StandardCharsets.UTF_8));
        } catch (JSONException impossible) {
            throw new IOException("could not encode snapshot", impossible);
        }
    }

    static Snapshot readSnapshot(Context context, String accountScope) {
        if (accountScope == null || !SAFE_ID.matcher(accountScope).matches()) return null;
        File file = snapshotFile(context, accountScope);
        if (!file.isFile()) return null;
        try {
            byte[] bytes = StickerUtil.readFile(file, 8 * 1024 * 1024);
            JSONObject root = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            if (root.optInt("version", -1) != VERSION) return null;
            if (!accountScope.equals(root.optString("accountScope", ""))) return null;
            long completedAt = root.optLong("completedAt", 0L);
            if (completedAt <= 0) return null;
            String contentVersion = root.optString("contentVersion", "");
            if (contentVersion.isEmpty()) return null;
            JSONArray array = root.optJSONArray("items");
            if (array == null) return null;
            List<SnapshotItem> items = new ArrayList<>();
            Set<String> identities = new HashSet<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject json = array.getJSONObject(i);
                String id = json.getString("id");
                if (id.isEmpty()) return null;
                int type = json.getInt("type");
                long favTime = json.optLong("favTime", 0L);
                SnapshotItem item = new SnapshotItem(id, type, favTime);
                if (!identities.add(item.identity())) return null;
                items.add(item);
            }
            return new Snapshot(accountScope, completedAt, contentVersion, items);
        } catch (JSONException | IOException error) {
            Log.w(TAG, "Sticker snapshot is unreadable: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static String snapshotContentVersion(List<SnapshotItem> items) {
        StringBuilder builder = new StringBuilder();
        for (SnapshotItem item : items) {
            builder.append(item.identity()).append('\n').append(item.favTime).append('\n');
        }
        return StickerUtil.sha256Hex(builder.toString());
    }
}
