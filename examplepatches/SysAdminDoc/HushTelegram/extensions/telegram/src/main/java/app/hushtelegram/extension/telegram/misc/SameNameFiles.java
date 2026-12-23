/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Two documents with the same name and size. Telegram keeps a document under its own name in
 * Telegram Files and counts it as downloaded when a file of that name and size is there already,
 * so the second of two such documents opens the first one's file. Telegram's own list says which
 * document each saved file belongs to, and it only checks there for a document it has no saved
 * path for. With {@link Settings#SAME_NAME_FILES} on, a file on that list belongs to some other
 * document, so {@link #exists} tells Telegram there's nothing at that name yet. The download then
 * goes the way Telegram already has for a name that's taken, into "report (1).pdf". A file that
 * isn't on the list (after a logout or a reinstall) can't be told apart and counts as downloaded.
 */
public final class SameNameFiles {
    /** How long a load or a chat row waits for the list. Telegram's own reads of it wait without a limit. */
    static long waitMs = 2000;
    /** How far a free "name (n).ext" is looked for. Telegram's own numbering, done when the download ends, has no limit. */
    static final int MAX_COPIES = 1000;

    /** What the extension reads from Telegram's download and its list of saved files, swapped out in tests. */
    interface Telegram {
        /** The account a download runs under. */
        int account(Object operation);

        /** The size Telegram expects for a document it has no saved path for, or 0 for any other download. */
        long expected(Object operation);

        /** Sets the file a download will end up in. */
        void keepAs(Object operation, File file);

        /** The thread that owns an account's list of saved files. */
        Thread queue(int account);

        void post(Thread queue, Runnable task);

        /** Whether an account's list has a document saved at [path]. Runs on {@link #queue}. */
        boolean recorded(int account, String path);

        /** The account the app is showing, or -1. */
        int selected();
    }

    static Telegram telegram = new Telegram() {
        @Override public int account(Object operation) { return SameNameFiles.account(operation); }
        @Override public long expected(Object operation) { return SameNameFiles.expected(operation); }
        @Override public void keepAs(Object operation, File file) { SameNameFiles.keepAs(operation, file); }
        @Override public Thread queue(int account) { return SameNameFiles.queue(account); }
        @Override public void post(Thread queue, Runnable task) { SameNameFiles.post(queue, task); }
        @Override public boolean recorded(int account, String path) { return SameNameFiles.recorded(account, path); }
        @Override public int selected() { return Accounts.selected(); }
    };

    private SameNameFiles() {}

    /**
     * In place of {@code cacheFileFinal.exists()} in FileLoadOperation.start, whose yes makes
     * Telegram finish without downloading when the size fits too. Another document's file gives
     * no, and the operation points at the first free numbered name instead, since cancelling a
     * download deletes the file it points at. Anything else gets the plain answer.
     */
    public static boolean exists(File file, Object operation) {
        HookStatus.invoked(FamilyNames.SAVE_DOWNLOADS);
        if (!file.exists()) return false;
        try {
            if (!Settings.SAME_NAME_FILES.get()) return true;
            long size = telegram.expected(operation);
            if (size <= 0 || file.length() != size) return true;
            if (!anothers(telegram.account(operation), file)) return true;
            File free = free(file);
            if (free == null) return true;
            telegram.keepAs(operation, free);
            HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "same-name file");
            return false;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "same-name file", t);
            return true;
        }
    }

    /**
     * Whether [file], found by name and size for a document that has no file of its own yet, is
     * another document's. Recognize files you already have asks before it shows one as downloaded.
     */
    static boolean takenByAnother(File file) throws InterruptedException {
        if (!Settings.SAME_NAME_FILES.get()) return false;
        int account = telegram.selected();
        return account >= 0 && anothers(account, file);
    }

    /** Whether [account]'s list has [file]. No answer in time counts as no, which leaves Telegram's own. */
    private static boolean anothers(int account, File file) throws InterruptedException {
        String path = file.toString();
        Thread queue = telegram.queue(account);
        // A build the hook didn't go into, with the switch on from another build's backup.
        if (queue == null) return false;
        if (queue == Thread.currentThread()) return telegram.recorded(account, path);
        AtomicBoolean answer = new AtomicBoolean();
        CountDownLatch done = new CountDownLatch(1);
        telegram.post(queue, () -> {
            try {
                answer.set(telegram.recorded(account, path));
            } catch (Throwable t) {
                HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "same-name file", t);
            } finally {
                done.countDown();
            }
        });
        return done.await(waitMs, TimeUnit.MILLISECONDS) && answer.get();
    }

    /** The first "name (1).ext", "name (2).ext" next to [file] that isn't there, the way Telegram numbers them, or null. */
    static File free(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        for (int n = 1; n <= MAX_COPIES; n++) {
            File copy = new File(file.getParentFile(), dot > 0
                    ? name.substring(0, dot) + " (" + n + ")" + name.substring(dot) : name + " (" + n + ")");
            if (!copy.exists()) return copy;
        }
        return null;
    }

    // Stubs: the patch writes their bodies, which read Telegram's own objects.

    /** {@code operation.currentAccount}. */
    public static int account(Object operation) { return 0; }

    /** {@code operation.pathSaveData == null || operation.ungzip ? 0 : operation.totalBytesCount}. */
    public static long expected(Object operation) { return 0L; }

    /** {@code operation.cacheFileFinal = file}. */
    public static void keepAs(Object operation, File file) {}

    /** {@code FileLoader.getInstance(account).filePathDatabase.dispatchQueue}, made if it isn't there yet. */
    public static Thread queue(int account) { return null; }

    /** {@code queue.postRunnable(task)}. */
    public static void post(Thread queue, Runnable task) {}

    /** Whether {@code SELECT document_id FROM paths WHERE path = ?} finds a row in the account's list. */
    public static boolean recorded(int account, String path) { return false; }
}
