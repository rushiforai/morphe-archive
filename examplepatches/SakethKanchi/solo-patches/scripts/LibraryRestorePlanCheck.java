package app.saketh.extension.library;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class LibraryRestorePlanCheck {
    public static void main(String[] args) {
        LibraryBackupFile.Book alreadySaved = book(1, 9001);
        LibraryBackupFile.Book first = book(9007199254740993L, 200);
        LibraryBackupFile.Book laterDuplicate = book(first.id, 100);
        LibraryBackupFile.Book second = book(3, 0);
        List<LibraryBackupFile.Book> backup = Arrays.asList(alreadySaved, first, laterDuplicate, second);
        Set<Long> saved = Collections.singleton(alreadySaved.id);
        List<LibraryBackupFile.Book> newBooks = LibraryRestorePlan.missingBooks(backup, saved);
        if (!newBooks.equals(Arrays.asList(first, second))) {
            throw new AssertionError("Restore must keep source order and use the first copy of each missing book");
        }
        if (!LibraryRestorePlan.missingBooks(backup, Set.of(alreadySaved.id, first.id, second.id)).isEmpty()) {
            throw new AssertionError("Restoring the same backup twice must not import existing books again");
        }
        System.out.println("PASS: restore skips existing books and repeated IDs without replacing progress");
    }

    private static LibraryBackupFile.Book book(long id, long chapter) {
        return new LibraryBackupFile.Book(id, 0, "Book", "Author", 0, chapter, 0, 1, 0, 0, 0, "", 0);
    }
}
