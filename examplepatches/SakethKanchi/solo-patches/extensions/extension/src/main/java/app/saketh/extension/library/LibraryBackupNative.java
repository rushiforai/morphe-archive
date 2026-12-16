package app.saketh.extension.library;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import app.saketh.extension.library.LibraryBackupFile.Book;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Reads and merges the active WebNovel 8.26.0 shelf without importing credentials or access state. */
public final class LibraryBackupNative {
    private static final String BOOK = "book";
    private static final int SHELF_LIMIT = 3000;
    private static final String[] BACKUP_COLUMNS = {"QDBookId", "ItemType", "BookName", "Author", "BookCoverId",
            "Position", "Position2", "Position3", "Position4", "StartScrollY", "ReadIndex", "LastReadChapterName",
            "LastReadTime", "Type"};
    private static final String[] EXISTING_COLUMNS = {"QDBookId", "Status", "CategoryId", "Position", "ItemType", "Type",
            "LastReadTime"};

    private LibraryBackupNative() {}

    public static List<Book> exportBooks() throws Exception {
        Session session = new Session();
        List<Book> books = new ArrayList<>();
        try (Cursor rows = session.database.query(BOOK, BACKUP_COLUMNS,
                "QDUserId=? AND Status>=-2 AND CategoryId<>-100 AND QDBookId>0 AND BookName<>''",
                session.owner, null, null, "QDBookId")) {
            while (rows.moveToNext()) {
                int type = itemType(rows.getInt(1), rows.getString(13));
                long chapterId = Math.max(0, rows.getLong(5));
                books.add(new Book(rows.getLong(0), type, rows.getString(2), text(rows.getString(3)), Math.max(0, rows.getLong(4)),
                        chapterId, Math.max(0, rows.getLong(6)), Math.max(0, rows.getLong(7)), Math.max(0, rows.getLong(8)),
                        Math.max(0, rows.getInt(9)), Math.max(0, rows.getInt(10)), text(rows.getString(11)), Math.max(0, rows.getLong(12))));
            }
        }
        session.requireCurrent();
        return books;
    }

    public static Result importBooks(List<Book> backup) throws Exception {
        Session session = new Session();
        Class<?> manager = Class.forName("com.qidian.QDReader.components.book.i1");
        Object shelf = manager.getMethod("H").invoke(null);
        Method reload = manager.getDeclaredMethod("Z");
        reload.setAccessible(true);
        Class<?> sync = Class.forName("com.qidian.QDReader.components.book.QDBookShelfSyncManager");
        Method syncManager = sync.getMethod("m");
        Method syncShelf = sync.getMethod("f", Class.forName(sync.getName() + "$c"));
        Class<?> item = Class.forName("com.qidian.QDReader.components.entity.BookItem");
        Constructor<?> newItem = item.getConstructor();
        String translating = (String) item.getField("STATUS_TRANSLATING").get(null);
        Method contentValues = item.getMethod("getContentValues");

        Result result;
        SQLiteDatabase db = session.database;
        db.beginTransactionNonExclusive();
        try {
            session.requireCurrent();
            Set<Long> saved = new HashSet<>();
            Map<Long, ExistingBook> offShelf = new HashMap<>();
            int shelfSize = readExisting(session, saved, offShelf);
            List<Book> missing = LibraryRestorePlan.missingBooks(backup, saved);
            int added = 0, failed = 0, progressNotRestored = 0;
            long operationTime = System.currentTimeMillis();
            for (Book book : missing) {
                ExistingBook existing = offShelf.get(book.id);
                if (shelfSize >= SHELF_LIMIT || (existing != null && existing.type != book.type)) {
                    failed++;
                    continue;
                }
                ContentValues values;
                if (existing == null) {
                    values = (ContentValues) contentValues.invoke(newItem.newInstance());
                    values.remove("BookId");
                    values.put("QDUserId", session.userId);
                    values.put("QDBookId", book.id);
                    values.put("ItemType", book.type);
                    values.put("Type", book.type == 100 ? "comic" : book.type == 200 ? "epub" : "qd");
                    values.put("Author", book.author);
                    values.put("BookCoverId", book.coverId);
                    values.put("BookStatus", translating);
                } else {
                    values = new ContentValues();
                }
                values.put("BookName", book.title);
                values.put("CategoryId", 0);
                values.put("Status", -1);
                values.put("AddedTime", operationTime);
                values.put("OpTime", operationTime);
                values.put("SortTime", operationTime);
                boolean restoreProgress = book.chapterId > 0 && (existing == null || !existing.hasProgress);
                if (restoreProgress) putReadingPosition(values, book);
                boolean restored;
                if (existing == null) {
                    restored = db.insertWithOnConflict(BOOK, null, values, SQLiteDatabase.CONFLICT_IGNORE) >= 0;
                } else {
                    restored = db.update(BOOK, values, "QDUserId=? AND QDBookId=? AND Status IN (-4,-3)",
                            new String[]{session.owner[0], Long.toString(book.id)}) == 1;
                }
                if (restored) {
                    added++;
                    if (existing == null || existing.status == -4) shelfSize++;
                    if (book.chapterId > 0 && !restoreProgress) progressNotRestored++;
                } else {
                    failed++;
                }
            }
            session.requireCurrent();
            db.setTransactionSuccessful();
            result = new Result(added, backup.size() - missing.size(), failed, progressNotRestored);
        } finally {
            db.endTransaction();
        }
        if (result.added > 0 && session.current()) {
            // The normal sync reads the refreshed shelf and sends only its pending membership changes.
            reload.invoke(shelf);
            if (session.current()) syncShelf.invoke(syncManager.invoke(null), (Object) null);
        }
        return result;
    }

    private static int readExisting(Session session, Set<Long> saved, Map<Long, ExistingBook> offShelf) {
        int size = 0;
        try (Cursor rows = session.database.query(BOOK, EXISTING_COLUMNS, "QDUserId=?",
                session.owner, null, null, null)) {
            while (rows.moveToNext()) {
                long id = rows.getLong(0);
                int status = rows.getInt(1);
                if (rows.getInt(2) == -100) {
                    saved.add(id);
                    continue;
                }
                if (status != -4) size++;
                if (status == -4 || status == -3) {
                    boolean hasProgress = rows.getLong(3) > 0 || rows.getLong(6) > 0;
                    offShelf.put(id, new ExistingBook(status, hasProgress, itemType(rows.getInt(4), rows.getString(5))));
                } else {
                    saved.add(id);
                }
            }
        }
        return size;
    }

    private static void putReadingPosition(ContentValues values, Book book) {
        values.put("Position", book.chapterId);
        values.put("Position2", book.offset);
        values.put("Position3", book.position3);
        values.put("Position4", book.position4);
        values.put("StartScrollY", book.scrollY);
        values.put("ReadIndex", book.chapterIndex);
        values.put("LastReadChapterName", book.chapterTitle);
        values.put("LastReadTime", book.lastReadTime);
    }

    private static int itemType(int type, String legacy) {
        if (type == 100 || type == 200) return type;
        if (type != 0) return -1;
        if ("comic".equalsIgnoreCase(legacy)) return 100;
        if ("epub".equalsIgnoreCase(legacy)) return 200;
        return "qd".equalsIgnoreCase(legacy) ? 0 : -1;
    }

    private static String text(String value) { return value == null ? "" : value; }

    private static final class ExistingBook {
        final int status, type;
        final boolean hasProgress;

        ExistingBook(int status, boolean hasProgress, int type) {
            this.status = status;
            this.type = type;
            this.hasProgress = hasProgress;
        }
    }

    private static final class Session {
        final Method sessionIsCurrent, getUserId;
        final Object users;
        final long epoch, userId;
        final String[] owner;
        final SQLiteDatabase database;

        Session() throws Exception {
            Class<?> epochs = Class.forName("ks.j");
            epoch = (long) epochs.getMethod("b").invoke(null);
            sessionIsCurrent = epochs.getMethod("c", long.class);
            Class<?> userManager = Class.forName("com.qidian.QDReader.components.user.QDUserManager");
            users = userManager.getMethod("getInstance").invoke(null);
            getUserId = userManager.getMethod("l");
            userId = (long) getUserId.invoke(users);
            owner = new String[]{Long.toString(userId)};
            Class<?> databaseManager = Class.forName("fs.f0");
            database = (SQLiteDatabase) databaseManager.getMethod("x").invoke(databaseManager.getMethod("y").invoke(null));
            requireCurrent();
        }

        boolean current() throws ReflectiveOperationException {
            return (long) getUserId.invoke(users) == userId && (boolean) sessionIsCurrent.invoke(null, epoch);
        }

        void requireCurrent() throws Exception {
            if (!current()) throw new IOException("The active account changed. Try again from Patch controls.");
        }
    }

    public static final class Result {
        public final int added, skipped, failed, progressNotRestored;

        Result(int added, int skipped, int failed, int progressNotRestored) {
            this.added = added;
            this.skipped = skipped;
            this.failed = failed;
            this.progressNotRestored = progressNotRestored;
        }
    }
}
