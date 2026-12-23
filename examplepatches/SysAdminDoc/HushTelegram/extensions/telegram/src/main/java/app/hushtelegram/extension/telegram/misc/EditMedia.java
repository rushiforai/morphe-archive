/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * The photos, videos and files Keep edit history keeps from before an edit replaced them. Each is a
 * copy in a folder of the app's own private files, where no gallery, file manager or backup looks.
 *
 * <p>Telegram deletes the old file once it has stored the edit, so the copy's source is opened on
 * the storage queue, ahead of that, and read out on a worker: a file that's already open reads to
 * its end whatever happens to its name. A photo whose best size isn't on the phone keeps the best
 * one that is, asks Telegram for the rest the way its own download does, and takes that when it lands.
 */
final class EditMedia {
    private EditMedia() {}

    static final String PHOTO = "photo";
    static final String VIDEO = "video";
    static final String FILE = "file";

    /** Everything kept together stays under this. Past it the oldest copies go. */
    static final long TOTAL = 500L * 1024 * 1024;

    static final String FOLDER = "hushtelegram_edits";

    /** What a copy being written is called, until it's whole. */
    static final String PART = ".part";

    /** How long after asking Telegram for a photo it's looked for, each wait counted from the last look. */
    static final long[] LOOKS = {2_000, 6_000, 20_000, 60_000};

    /** Takes a task for a worker. @return whether it was taken */
    interface Worker {
        boolean run(Runnable task);
    }

    /** Hands a task to a worker after a wait, in milliseconds. */
    interface Later {
        void run(Runnable task, long delay);
    }

    static Worker worker = Utils::runOnBackgroundThread;
    static Later later = (task, delay) -> Utils.runOnMainThreadDelayed(() -> worker.run(task), delay);

    /** The photo, video or file a stored message holds. */
    static final class Held {
        /** Telegram's own number for it, behind a letter that says photo or document. */
        final String key;
        final String kind;
        final String mime;
        final String name;
        final long size;

        Held(String key, String kind, String mime, String name, long size) {
            this.key = key;
            this.kind = kind;
            this.mime = mime == null ? "" : mime;
            this.name = name == null ? "" : name;
            this.size = size;
        }
    }

    /** What a replaced photo, video or file was, as the history remembers it. */
    static final class Kept {
        final String kind;
        /** The copy's name in {@link #folder()}. */
        final String file;
        final String mime;
        /** The name it was sent under, or empty. */
        final String name;

        Kept(String kind, String file, String mime, String name) {
            this.kind = kind;
            this.file = file;
            this.mime = mime;
            this.name = name;
        }

        /** Whether both are the same photo or file, whenever each was replaced: the name ends in its number. */
        boolean sameAs(Kept other) {
            return file.substring(file.lastIndexOf('_')).equals(other.file.substring(other.file.lastIndexOf('_')));
        }

        /** The four parts a line each, the name last with any line break of its own made a space. */
        String saved() {
            return kind + "\n" + file + "\n" + mime.replace('\n', ' ') + "\n" + name.replace('\n', ' ');
        }

        static Kept of(String saved) {
            String[] parts = saved.split("\n", -1);
            if (parts.length != 4) throw new IllegalArgumentException("unreadable earlier media");
            return new Kept(parts[0], parts[1], parts[2], parts[3]);
        }

        /** The copy on this phone, or null when it never landed or went to make room. */
        File onPhone() {
            File copy = copy(file);
            return copy != null && copy.isFile() ? copy : null;
        }
    }

    /** A file of Telegram's that holds a message's media, and whether it's the best size there is. */
    static final class OnPhone {
        final File file;
        final boolean best;

        OnPhone(File file, boolean best) {
            this.file = file;
            this.best = best;
        }
    }

    /** Whether the settings keep [held]: a photo always, anything else up to the size picked for it. */
    static boolean wanted(Held held) {
        if (PHOTO.equals(held.kind)) return true;
        return held.size > 0 && held.size <= Settings.KEEP_EDIT_FILES_MB.get() * 1024L * 1024L;
    }

    /** What the history remembers about [held], with a name for its copy nothing else has. */
    static Kept keptFor(long owner, long dialog, int id, int replaced, Held held) {
        return new Kept(held.kind, owner + "_" + dialog + "_" + id + "_" + replaced + "_" + held.key + ending(held), held.mime, held.name);
    }

    /** The ending a copy needs for other apps to know what it is. */
    static String ending(Held held) {
        int dot = held.name.lastIndexOf('.');
        String own = dot < 0 ? "" : held.name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!own.isEmpty() && own.length() <= 8 && own.chars().allMatch(c -> c >= 'a' && c <= 'z' || c >= '0' && c <= '9')) return "." + own;
        if (PHOTO.equals(held.kind)) return ".jpg";
        return VIDEO.equals(held.kind) ? ".mp4" : ".bin";
    }

    /**
     * Copies what [source] has of the message's media under [name]. Runs on the storage queue,
     * before Telegram stores the edit. The reading itself happens on a worker.
     *
     * @param wanted whether the history still has the version this copy belongs to
     */
    static void keep(KeepEdits.Source source, KeepEdits.Stored stored, String name, BooleanSupplier wanted) {
        try {
            OnPhone found = source.media(stored);
            // Opened here: once the edit is stored, Telegram deletes the file by its name.
            if (found != null) take(new FileInputStream(found.file), name, wanted);
            if (PHOTO.equals(stored.held.kind) && (found == null || !found.best)) {
                source.fetch(stored);
                look(source, stored, name, wanted, 0);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "keeping replaced media", failure);
        }
    }

    private static void take(InputStream open, String name, BooleanSupplier wanted) throws IOException {
        if (!worker.run(() -> write(open, name, wanted))) open.close();
    }

    /** Takes the photo's best size once Telegram's download has landed, or leaves what's kept after the last look. */
    private static void look(KeepEdits.Source source, KeepEdits.Stored stored, String name, BooleanSupplier wanted, int turn) {
        if (turn >= LOOKS.length) return;
        later.run(() -> {
            try {
                if (!wanted.getAsBoolean()) return;
                OnPhone found = source.media(stored);
                if (found != null && found.best) write(new FileInputStream(found.file), name, wanted);
                else look(source, stored, name, wanted, turn + 1);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "keeping replaced media", failure);
            }
        }, LOOKS[turn]);
    }

    private static void write(InputStream source, String name, BooleanSupplier wanted) {
        File target = copy(name);
        File part = target == null ? null : new File(target.getPath() + PART);
        try (InputStream in = source) {
            if (target == null || !wanted.getAsBoolean()) return;
            File folder = target.getParentFile();
            if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("no folder for replaced media");
            try (OutputStream out = new FileOutputStream(part)) {
                byte[] buffer = new byte[64 * 1024];
                for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
            }
            if (part.length() == 0) throw new IOException("the replaced media is empty");
            // The history's own lock, so a clear either sees this copy or stops it.
            synchronized (KeepEdits.class) {
                if (!wanted.getAsBoolean()) return;
                Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                trim(TOTAL);
            }
            HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "replaced media kept");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "keeping replaced media", failure);
        } finally {
            if (part != null) part.delete();
        }
    }

    /** Drops the oldest copies until the rest fit in [limit] bytes. The newest always stays. */
    static void trim(long limit) {
        List<File> copies = files();
        copies.sort((a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        long total = 0;
        for (File copy : copies) total += copy.length();
        for (int i = 0; i < copies.size() - 1 && total > limit; i++) {
            long size = copies.get(i).length();
            if (copies.get(i).delete()) total -= size;
        }
    }

    /** How many bytes the kept copies take. */
    static long bytes() {
        long total = 0;
        for (File copy : files()) total += copy.length();
        return total;
    }

    /** Deletes the copies [versions] had. One that won't go is reported and swept later. */
    static void delete(Collection<KeepEdits.Version> versions) {
        for (KeepEdits.Version version : versions) {
            File copy = version.media == null ? null : copy(version.media.file);
            if (copy != null) copy.delete();
        }
    }

    /** Deletes the copies no version names any more, one being written left alone. */
    static void deleteAllBut(Set<String> named) {
        for (File copy : files()) {
            if (!named.contains(copy.getName()) && !copy.getName().endsWith(PART)) copy.delete();
        }
    }

    /** Deletes every kept copy. @return whether none is left */
    static boolean clear() {
        boolean clean = true;
        for (File copy : files()) clean &= copy.delete() || !copy.exists();
        return clean;
    }

    private static List<File> files() {
        File folder = folder();
        File[] all = folder == null ? null : folder.listFiles(File::isFile);
        return all == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(all));
    }

    static File folder() {
        Context context = Utils.getContext();
        return context == null ? null : new File(context.getNoBackupFilesDir(), FOLDER);
    }

    /** The copy called [name], never one outside the folder. */
    static File copy(String name) {
        File folder = folder();
        boolean plain = !name.isEmpty() && name.indexOf('/') < 0 && name.indexOf(File.separatorChar) < 0 && !name.startsWith(".");
        return folder != null && plain ? new File(folder, name) : null;
    }
}
