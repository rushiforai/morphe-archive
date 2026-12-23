/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Two documents with one name and size each keep a file of their own. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SameNameFilesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    /** The thread an account's list of saved files is read on. */
    private static final class Queue extends Thread {
        final BlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();

        Queue() {
            super("files_database_queue_1");
            setDaemon(true);
        }

        @Override public void run() {
            try {
                while (true) tasks.take().run();
            } catch (InterruptedException done) {
                // The test is over.
            }
        }
    }

    /** A download: what Telegram expects of it, and the file it ends up in. */
    private static final class Load {
        final long expected;
        File file;

        Load(long expected, File file) {
            this.expected = expected;
            this.file = file;
        }
    }

    private final Queue queue = new Queue();
    private final Set<String> list = Collections.synchronizedSet(new HashSet<>());
    private final List<Thread> askedOn = Collections.synchronizedList(new ArrayList<>());
    private boolean answers = true;
    private boolean broken;
    private boolean hooked = true;
    private int selected = 1;

    private final SameNameFiles.Telegram fake = new SameNameFiles.Telegram() {
        @Override public int account(Object operation) { return 1; }
        @Override public long expected(Object operation) { return ((Load) operation).expected; }
        @Override public void keepAs(Object operation, File file) { ((Load) operation).file = file; }
        @Override public Thread queue(int account) {
            assertEquals(1, account);
            return hooked ? queue : null;
        }
        @Override public void post(Thread to, Runnable task) {
            assertSame(queue, to);
            if (answers) queue.tasks.add(task);
        }
        @Override public boolean recorded(int account, String path) {
            assertEquals(1, account);
            askedOn.add(Thread.currentThread());
            if (broken) throw new IllegalStateException("changed");
            return list.contains(path);
        }
        @Override public int selected() { return selected; }
    };

    private SameNameFiles.Telegram savedTelegram;
    private KnownFiles.Telegram savedKnown;
    private long savedWait;
    private File root;
    private File files;

    @Before public void setUp() throws IOException {
        HookStatus.clear();
        PauseForTests.resume();
        Settings.SAME_NAME_FILES.resetToDefault();
        Settings.KNOWN_FILES.resetToDefault();
        StorageFolder.moved = null;
        savedTelegram = SameNameFiles.telegram;
        savedKnown = KnownFiles.telegram;
        savedWait = SameNameFiles.waitMs;
        SameNameFiles.telegram = fake;
        // Long enough for a busy build machine. The one case that waits it out sets its own.
        SameNameFiles.waitMs = 60_000;
        root = temporary.newFolder("Telegram");
        files = new File(root, KnownFiles.FILES);
        queue.start();
    }

    @After public void restore() {
        queue.interrupt();
        SameNameFiles.telegram = savedTelegram;
        SameNameFiles.waitMs = savedWait;
        KnownFiles.telegram = savedKnown;
        StorageFolder.moved = null;
        Settings.SAME_NAME_FILES.resetToDefault();
        Settings.KNOWN_FILES.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
    }

    private File write(String name, int size) throws IOException {
        File file = new File(files, name);
        files.mkdirs();
        Files.write(file.toPath(), new byte[size]);
        return file;
    }

    /** What start is told about [file], the one Telegram settled on for a document of [expected] bytes. */
    private static boolean exists(Load load) {
        return SameNameFiles.exists(load.file, load);
    }

    @Test public void offByDefaultTheFileCountsAsDownloadedLikeInTelegram() throws IOException {
        assertFalse(Settings.SAME_NAME_FILES.defaultValue);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        Load second = new Load(7, first);
        assertTrue(exists(second));
        assertSame(first, second.file);
        assertFalse(exists(new Load(7, new File(files, "other.pdf"))));
        assertTrue(askedOn.isEmpty());
    }

    @Test public void anotherDocumentsFileIsLeftAloneAndTheDownloadGetsTheNextNumber() throws IOException {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        Load second = new Load(7, first);
        assertFalse(exists(second));
        assertEquals(new File(files, "report (1).pdf"), second.file);
        assertEquals("asked on the list's own thread", Collections.singletonList(queue), askedOn);
        assertTrue(String.join("\n", HookStatus.report()).contains("same-name file"));
        // Its own file is there and on the list, so a third one takes the next number.
        list.add(write("report (1).pdf", 7).toString());
        Load third = new Load(7, first);
        assertFalse(exists(third));
        assertEquals(new File(files, "report (2).pdf"), third.file);
        // A name without an extension gets its number at the end.
        File plain = write("notes", 4);
        list.add(plain.toString());
        Load notes = new Load(4, plain);
        assertFalse(exists(notes));
        assertEquals(new File(files, "notes (1)"), notes.file);
        assertTrue("the first files stay", first.isFile() && plain.isFile());
    }

    @Test public void aFileNobodyIsListedForCountsAsDownloaded() throws IOException {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        Load load = new Load(7, first);
        assertTrue(exists(load));
        assertSame(first, load.file);
        assertEquals(1, askedOn.size());
    }

    @Test public void otherSizesAndOtherDownloadsNeverAsk() throws IOException {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        // Telegram asks the same question itself when the size is wrong.
        assertTrue(exists(new Load(8, first)));
        // A document with a saved path of its own, a photo or a sticker.
        assertTrue(exists(new Load(0, first)));
        assertFalse(exists(new Load(7, new File(files, "missing.pdf"))));
        assertTrue(askedOn.isEmpty());
    }

    @Test public void theListsOwnThreadAsksWithoutWaitingForItself() throws Exception {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        Load second = new Load(7, first);
        BlockingQueue<Boolean> told = new LinkedBlockingQueue<>();
        queue.tasks.add(() -> told.add(exists(second)));
        assertEquals(Boolean.FALSE, told.take());
        assertEquals(new File(files, "report (1).pdf"), second.file);
    }

    @Test public void noAnswerAFailureOrABuildWithoutTheHookKeepsTelegramsOwn() throws IOException {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        Load load = new Load(7, first);
        hooked = false;
        assertTrue(exists(load));
        hooked = true;
        answers = false;
        SameNameFiles.waitMs = 50;
        assertTrue(exists(load));
        assertTrue(askedOn.isEmpty());
        SameNameFiles.waitMs = 60_000;
        answers = true;
        broken = true;
        assertTrue(exists(load));
        assertSame(first, load.file);
        assertTrue(String.join("\n", HookStatus.missing()).contains("'same-name file' hook (it threw java.lang.IllegalStateException)"));
    }

    @Test public void pausedItIsTelegramsOwn() throws IOException {
        Settings.SAME_NAME_FILES.save(true);
        File first = write("report.pdf", 7);
        list.add(first.toString());
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertTrue(exists(new Load(7, first)));
        assertTrue(askedOn.isEmpty());
        assertFalse(Settings.SAME_NAME_FILES.get());
    }

    /** Recognize files you already have goes by name and size too, so it leaves another document's file alone. */
    @Test public void anotherDocumentsFileIsNotOneYouAlreadyHave() throws IOException {
        KnownFiles.telegram = new KnownFiles.Telegram() {
            @Override public String documentName(Object attach) { return "report.pdf"; }
            @Override public long size(Object attach) { return 7; }
        };
        Settings.KNOWN_FILES.save(true);
        File path = new File(new File(root, KnownFiles.DOCUMENTS), "5_123456789.pdf");
        File first = write("report.pdf", 7);
        list.add(first.toString());
        assertEquals("on its own it goes by name and size", first, KnownFiles.knownFile(new Object(), path));
        assertTrue(askedOn.isEmpty());
        Settings.SAME_NAME_FILES.save(true);
        assertSame(path, KnownFiles.knownFile(new Object(), path));
        // One nobody is listed for, from another account or before a reinstall, still counts.
        File unlisted = write("report (1).pdf", 7);
        assertEquals(unlisted, KnownFiles.knownFile(new Object(), path));
        selected = -1;
        assertEquals(first, KnownFiles.knownFile(new Object(), path));
    }

    @Test public void theNumberGoesBeforeTheLastExtension() throws IOException {
        File first = write("report.tar.gz", 1);
        assertEquals(new File(files, "report.tar (1).gz"), SameNameFiles.free(first));
        assertEquals(new File(files, ".hidden (1)"), SameNameFiles.free(new File(files, ".hidden")));
    }
}
