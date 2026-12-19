package app.tweakbox.extension.reddit;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;

/** The active account's saved history. Every method runs on the directory writer. */
final class ChatStorage {
    /** Leave the phone usable, whatever limit the user chose. */
    private static final long FREE_RESERVE = 200L << 20;

    private final long budget;
    private File file;
    private ChatHistoryDatabase database;
    private ChatHistoryStore store;
    /** The user's limits. Zero means none. */
    private long bytes, age;
    /** Messages sent before this are not saved. */
    private long kept;
    private int unchecked;
    /** Also save what Reddit has cached. */
    private boolean copying;
    private ChatCacheCopy copy = new ChatCacheCopy();
    private boolean restored;
    private boolean listed;
    /** Saving stopped. Downloads then stay in memory for this session. */
    volatile boolean error;

    ChatStorage(long budget) { this.budget = budget; }

    static File[] files(Context context) {
        File[] files = context.getNoBackupFilesDir().listFiles(
                (folder, name) -> name.startsWith("chat-search-") && name.endsWith(".db"));
        return files == null ? new File[0] : files;
    }

    /** Remove saved history of every account on this device. Close the open file first. */
    static boolean deleteAll(Context context) {
        boolean deleted = true;
        for (File file : files(context)) deleted &= SQLiteDatabase.deleteDatabase(file);
        return deleted;
    }

    boolean saving() { return store != null; }

    void open(Context context, String me) {
        if (store != null) return;
        file = new File(context.getNoBackupFilesDir(), ChatHistoryStore.filename(me));
        requireSpace();
        database = new ChatHistoryDatabase(file, false);
        store = new ChatHistoryStore(database);
        error = false;
        limits(context);
    }

    private void limits(Context context) {
        bytes = (long) ChatPreferences.megabytes(context) << 20;
        age = ChatPreferences.days(context) * 86_400_000L;
        copying = ChatPreferences.copies(context);
    }

    /** Use changed limits now, also for accounts that are not active. */
    void limit(Context context, ChatCatalog catalog) {
        limits(context);
        if (store != null) {
            enforce(catalog);
            if (restored) copy.refresh(catalog);
        }
        for (File other : files(context)) {
            if (store != null && other.equals(file)) continue;
            try (ChatHistoryDatabase closed = new ChatHistoryDatabase(other, false)) {
                prune(new ChatHistoryStore(closed), new ChatCatalog(), bytes, age);
            }
        }
    }

    private void enforce(ChatCatalog catalog) {
        unchecked = 0;
        kept = prune(store, catalog, bytes, age);
        for (ChatHistory history : catalog.histories.values()) history.kept = kept;
    }

    /**
     * Delete what the limits no longer allow, oldest first. Returns the time from which messages may be saved. Search
     * can load the deleted ones again, but then keeps them in memory only.
     */
    static long prune(ChatHistoryStore store, ChatCatalog catalog, long bytes, long age) {
        long cut = age == 0 ? 0 : System.currentTimeMillis() - age;
        if (cut > 0 && store.deleteBefore(catalog, cut)) store.compact();
        if (bytes == 0) return cut;
        long used = store.used();
        // Leave room to grow, so the file is not rewritten for every page.
        if (used > bytes) return Math.max(cut, store.shrink(catalog, bytes / 100 * 85));
        // A nearly full file was cut before. Saving older messages again would only push out newer ones.
        return used > bytes / 100 * 80 ? Math.max(cut, store.oldest()) : cut;
    }

    private void requireSpace() {
        if (file.getParentFile().getUsableSpace() < FREE_RESERVE) throw new IllegalStateException();
    }

    /** Once per opened file, before this session's live sources are applied. */
    void directory(ChatCatalog catalog, ChatRoomPages pages) {
        if (store == null || listed) return;
        store.directory(catalog.rooms, catalog.names, pages, System.currentTimeMillis());
        listed = true;
    }

    void preload(ChatCatalog catalog) {
        if (restored || store == null) return;
        catalog.seedRooms();
        store.restore(catalog, budget);
        catalog.suppressLocalRemovals();
    }

    /** Save the rooms and names changed so far and where the traversal continues. */
    void saveDirectory(ChatCatalog catalog, ChatRoomPages pages) {
        if (store != null) store.saveDirectory(catalog.rooms, catalog.names, pages);
    }

    void sync(ChatCatalog catalog, ChatRoomPages pages) {
        if (store == null) return;
        store.reconcile(catalog);
        if (!restored) {
            store.restore(catalog, budget);
            restored = pages.resting();
        }
        catalog.suppressLocalRemovals();
        enforce(catalog);
        store.saveAll(catalog);
        catalog.trim(budget);
        saveDirectory(catalog, pages);
        copy.refresh(catalog);
    }

    /** Save a little more of Reddit's cache. Returns false when nothing is left to do. */
    boolean copy(ChatCatalog catalog) {
        if (store == null || !copying || copy.done()) return false;
        requireSpace();
        int written = copy.step(catalog, store, kept);
        if (written > 0 && bytes > 0 && (++unchecked >= 25 || copy.done())) enforce(catalog);
        return !copy.done();
    }

    /** Start saving in the middle of a session. The file may be new, so write every room and name once. */
    void begin(Context context, String me, ChatCatalog catalog, ChatRoomPages pages) {
        open(context, me);
        listed = true;
        catalog.rooms.rewrite();
        catalog.names.rewrite();
        sync(catalog, pages);
    }

    void savePage(ChatCatalog catalog, ChatHistory history) {
        if (store == null) return;
        requireSpace();
        history.kept = kept;
        store.savePage(history);
        if (bytes > 0 && ++unchecked >= 25) enforce(catalog);
        catalog.trim(history);
        catalog.trim(budget);
    }

    void purge(ChatCatalog catalog, ChatRoomPages pages) {
        if (store == null) return;
        store.reconcile(catalog);
        saveDirectory(catalog, pages);
    }

    /** Null while everything saved also fits in memory. */
    ChatCache.Stored older(ChatCatalog catalog) {
        ChatHistoryStore open = store;
        long floor = catalog.floor;
        return open == null || floor == 0 ? null : new ChatCache.Stored() {
            @Override public void read(String room, ChatQuery query,
                                       java.util.function.Predicate<ChatSearchIndex.Message> visitor) {
                // Rows at the boundary can be in both places. The index decides.
                open.older(floor + 1, room, query, visitor);
            }

            @Override public int count(String room) { return open.countOlder(floor, room); }
            @Override public long floor() { return floor; }
        };
    }

    void failure() {
        error = true;
        ChatSearch.logFailure("Chat history storage unavailable", null);
        close();
    }

    void close() {
        store = null;
        restored = listed = false;
        copy = new ChatCacheCopy();
        if (database != null) {
            database.close();
            database = null;
        }
    }
}
