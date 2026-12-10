package app.saketh.extension.library;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class LibraryRestorePlan {
    private LibraryRestorePlan() {}

    static List<LibraryBackupFile.Book> missingBooks(List<LibraryBackupFile.Book> backup, Set<Long> saved) {
        Set<Long> seen = new HashSet<>(saved);
        List<LibraryBackupFile.Book> missing = new ArrayList<>();
        for (LibraryBackupFile.Book book : backup) {
            if (seen.add(book.id)) missing.add(book);
        }
        return missing;
    }
}
