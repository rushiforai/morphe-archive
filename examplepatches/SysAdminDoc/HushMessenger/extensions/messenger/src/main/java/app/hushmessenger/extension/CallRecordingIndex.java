package app.hushmessenger.extension;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The calls this phone recorded (#443), one line each in a file of Messenger's own: when the call started, how long the
 * recording ran, the chat it was with when that was known, the name the call screen showed, and where its file went.
 * A recording's file name only carries the name and the time, so this is what lets the Calls list, a chat's menu and
 * its details page find that person's recordings. Nothing in it leaves the phone. Each entry keeps its file's full
 * address, so a recording saved before the folder was changed is still found where it went.
 */
final class CallRecordingIndex {
    static final String FILE = "hush_call_recordings.tsv";
    /** There once the recordings saved before the list was kept have been looked over. */
    static final String FILLED = "hush_call_recordings.filled";
    /** The newest this many are kept. A phone that records every call for years still reads it in a blink. */
    static final int MAX = 1000;
    /** How far a recording's start can be from its call's: it starts once the call's sound does, or later with a tap. */
    static final long SLACK_MS = 2 * 60_000;
    /** A person's or a chat's id, as it shows in a chat key like ONE_TO_ONE:123:456. Shorter numbers are kinds and flags. */
    private static final Pattern ID = Pattern.compile("\\d{5,}");
    /** "Call with Alex Kim 2026-10-31 14.05.33.wav", or "Call 2026-10-31 14.05.33.wav" when the screen named nobody. */
    private static final Pattern NAMED = Pattern.compile("^Call (?:with (.+) )?(\\d{4}-\\d{2}-\\d{2} \\d{2}\\.\\d{2}\\.\\d{2})\\.[A-Za-z0-9]+$");

    /** One recording. Every field but the time and the file may be empty. */
    static final class Entry {
        /** When it started, by the wall clock. */
        final long time;
        /** How long it ran, holds left out, or 0 when that isn't known. */
        final long millis;
        /** The chat or the person it was with, as the incoming call named it. Empty when nothing did. */
        final String chat;
        /** Who the call screen said it was with. */
        final String name;
        final String uri;
        final String file;

        Entry(long time, long millis, String chat, String name, String uri, String file) {
            this.time = time;
            this.millis = Math.max(0, millis);
            this.chat = clean(chat);
            this.name = clean(name);
            this.uri = clean(uri);
            this.file = clean(file);
        }

        Uri address() {
            return Uri.parse(uri);
        }

        String mime() {
            return CallRecordings.mimeOf(file);
        }

        Entry withChat(String newChat) {
            return new Entry(time, millis, newChat, name, uri, file);
        }

        String line() {
            return time + "\t" + millis + "\t" + chat + "\t" + name + "\t" + uri + "\t" + file;
        }

        static Entry of(String line) {
            String[] parts = line.split("\t", -1);
            if (parts.length != 6 || parts[4].isEmpty()) return null;
            try {
                return new Entry(Long.parseLong(parts[0]), Long.parseLong(parts[1]), parts[2], parts[3], parts[4], parts[5]);
            } catch (NumberFormatException damaged) {
                return null;
            }
        }
    }

    private static final Object LOCK = new Object();
    /** Newest first, as last read or written. Guarded by LOCK. */
    private static List<Entry> cache;
    private static File cachedFrom;

    private CallRecordingIndex() {}

    static void resetForTests() {
        synchronized (LOCK) {
            cache = null;
            cachedFrom = null;
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE);
    }

    /** Every recording, newest first. Never throws: a file that can't be read reads as none. */
    static List<Entry> all(Context context) {
        synchronized (LOCK) {
            return new ArrayList<>(load(context));
        }
    }

    private static List<Entry> load(Context context) {
        File from = file(context);
        if (cache != null && from.equals(cachedFrom)) return cache;
        List<Entry> read = new ArrayList<>();
        if (from.exists()) {
            try {
                for (String line : new String(Files.readAllBytes(from.toPath()), StandardCharsets.UTF_8).split("\n")) {
                    Entry entry = Entry.of(line);
                    if (entry != null) read.add(entry);
                }
            } catch (IOException | RuntimeException unreadable) {
                Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't read the list of recordings", unreadable);
            }
        }
        read.sort((a, b) -> Long.compare(b.time, a.time));
        cache = read;
        cachedFrom = from;
        return cache;
    }

    /** Writes [entries] and keeps them as the list. One write and move at a time, through a file of its own. */
    private static void save(Context context, List<Entry> entries) {
        List<Entry> kept = new ArrayList<>(entries);
        kept.sort((a, b) -> Long.compare(b.time, a.time));
        if (kept.size() > MAX) kept = new ArrayList<>(kept.subList(0, MAX));
        StringBuilder text = new StringBuilder();
        for (Entry entry : kept) text.append(entry.line()).append('\n');
        File target = file(context);
        File temp = new File(target.getPath() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(text.toString().getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | RuntimeException unwritable) {
            temp.delete();
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't save the list of recordings", unwritable);
        }
        cache = kept;
        cachedFrom = target;
    }

    /** Adds a recording just saved. One already listed at the same address is replaced. */
    static void add(Context context, Entry entry) {
        if (context == null || entry == null || entry.uri.isEmpty()) return;
        synchronized (LOCK) {
            List<Entry> now = new ArrayList<>(load(context));
            now.removeIf(old -> old.uri.equals(entry.uri));
            now.add(entry);
            save(context, now);
        }
    }

    /** Takes the recording at [uri] off the list, once its file is gone. */
    static void remove(Context context, String uri) {
        if (context == null || uri == null) return;
        synchronized (LOCK) {
            List<Entry> now = new ArrayList<>(load(context));
            if (now.removeIf(old -> old.uri.equals(uri))) save(context, now);
        }
    }

    /** Takes off the recordings started before [before] whose files Keep recordings has just deleted. Moved or renamed ones stay. */
    static void removeBefore(Context context, long before) {
        if (context == null) return;
        for (Entry old : all(context)) if (old.time < before && !exists(context, old)) remove(context, old.uri);
    }

    /** Notes the chat a recording was with, once the Calls list has said whose call it was. */
    static void learnChat(Context context, String uri, String chat) {
        if (context == null || uri == null || chat == null || chat.isEmpty()) return;
        synchronized (LOCK) {
            List<Entry> now = new ArrayList<>(load(context));
            boolean changed = false;
            for (int i = 0; i < now.size(); i++) {
                Entry old = now.get(i);
                if (old.uri.equals(uri) && old.chat.isEmpty()) {
                    now.set(i, old.withChat(chat));
                    changed = true;
                }
            }
            if (changed) save(context, now);
        }
    }

    /** Whether a recording on the list is inside the folder [tree], so letting go of the folder would lose it. */
    static boolean inside(Context context, Uri tree) {
        if (context == null || tree == null) return false;
        String treeId;
        try {
            treeId = DocumentsContract.getTreeDocumentId(tree);
        } catch (RuntimeException notATree) {
            return false;
        }
        String prefix = DocumentsContract.buildDocumentUriUsingTree(tree, treeId).toString();
        String sameTree = DocumentsContract.buildTreeDocumentUri(tree.getAuthority(), treeId).toString();
        synchronized (LOCK) {
            for (Entry entry : load(context)) {
                if (entry.uri.startsWith(prefix) || entry.uri.startsWith(sameTree + "/")) return true;
            }
        }
        return false;
    }

    /** The ids in chat keys and ids like ONE_TO_ONE:123:456, each number long enough to be a person or a chat. */
    static Set<String> ids(Collection<String> keys) {
        Set<String> found = new LinkedHashSet<>();
        for (String key : keys) {
            if (key == null) continue;
            Matcher number = ID.matcher(key);
            while (number.find()) found.add(number.group());
        }
        return found;
    }

    /**
     * The chat a recording was with: the one the ring decision named for the call [ringing], unless the calls it named
     * before ([recent], {chat, name} pairs) give that chat another name than the call screen's [with]. With nothing
     * ringing, the one recent chat that goes by [with]. Null when it can't be told, which an outgoing call usually can't.
     */
    static String chatFor(String ringing, String with, List<String[]> recent) {
        boolean named = with != null && !CallRecording.fileSafe(with).isEmpty();
        if (ringing != null && !ringing.trim().isEmpty()) {
            if (named) for (String[] entry : recent)
                if (entry[0].equals(ringing) && !entry[1].trim().isEmpty() && !sameName(entry[1], with)) return null;
            return ringing.trim();
        }
        if (!named) return null;
        String found = null;
        for (String[] entry : recent) {
            if (!sameName(entry[1], with)) continue;
            if (found != null && !found.equals(entry[0])) return null;
            found = entry[0];
        }
        return found;
    }

    /** Whether two names are one, the way a file's name writes them. Empty never matches. */
    static boolean sameName(String a, String b) {
        String one = CallRecording.fileSafe(a);
        return !one.isEmpty() && one.equalsIgnoreCase(CallRecording.fileSafe(b));
    }

    /**
     * The recordings of calls with one person or chat, newest first: those whose chat is one of [ids], and those that
     * know only a name, when it's one of [names] or the name of a recording the ids found.
     */
    static List<Entry> forPerson(List<Entry> all, Set<String> ids, Collection<String> names) {
        Set<String> known = new LinkedHashSet<>();
        for (String name : names) if (name != null && !name.trim().isEmpty()) known.add(name.trim());
        for (Entry entry : all) {
            if (!entry.chat.isEmpty() && !entry.name.isEmpty() && !Collections.disjoint(ids(List.of(entry.chat)), ids)) known.add(entry.name);
        }
        List<Entry> found = new ArrayList<>();
        for (Entry entry : all) {
            boolean byId = !entry.chat.isEmpty() && !Collections.disjoint(ids(List.of(entry.chat)), ids);
            boolean byName = false;
            if (!byId && entry.chat.isEmpty()) for (String name : known) byName |= sameName(name, entry.name);
            if (byId || byName) found.add(entry);
        }
        return found;
    }

    /** The recordings made during one call, which started at [start] and ran [millis], newest first. */
    static List<Entry> forCall(List<Entry> all, long start, long millis) {
        List<Entry> found = new ArrayList<>();
        if (start <= 0) return found;
        long end = start + Math.max(0, millis);
        for (Entry entry : all) {
            if (entry.time >= start - SLACK_MS && entry.time <= end + SLACK_MS) found.add(entry);
        }
        return found;
    }

    /**
     * An entry read back from a recording's own name, for one saved before this list existed: the name and the time,
     * with no chat and no length. Null for a name this patch didn't write.
     */
    static Entry fromName(String file, Uri uri) {
        if (file == null || uri == null) return null;
        Matcher named = NAMED.matcher(file);
        if (!named.matches()) return null;
        try {
            long time = new SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.ROOT).parse(named.group(2)).getTime();
            return new Entry(time, 0, "", named.group(1), uri.toString(), file);
        } catch (ParseException unreadable) {
            return null;
        }
    }

    /**
     * Fills the list once from the recordings already saved, read off their names, the first time it's asked for. A
     * call recorded before then is on the list already and keeps what it knew. Runs off the main thread: it reads
     * MediaStore and the folder picked.
     */
    static void fillFromSaved(Context context) {
        if (context == null || new File(context.getFilesDir(), FILLED).exists()) return;
        // Read before taking the lock, so a list asked for on Messenger's thread meanwhile doesn't wait on the store.
        List<Entry> found = new ArrayList<>();
        try {
            found.addAll(saved(context, VoiceMessages.SharedAudio.collection(), CallRecording.SharedAudio.folder()));
            found.addAll(saved(context, CallRecording.SharedVideo.collection(), CallRecording.SharedVideo.folder()));
            found.addAll(savedInFolder(context, CallRecordings.folder()));
        } catch (RuntimeException | LinkageError unreadable) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't look over the saved recordings", unreadable);
        }
        synchronized (LOCK) {
            List<Entry> now = new ArrayList<>(load(context));
            for (Entry entry : found) {
                boolean listed = false;
                for (Entry old : now) listed |= old.uri.equals(entry.uri);
                if (!listed) now.add(entry);
            }
            save(context, now);
            try {
                new File(context.getFilesDir(), FILLED).createNewFile();
            } catch (IOException | RuntimeException unwritable) {
                // Looked over again next time, which finds the same files and adds nothing twice.
            }
        }
    }

    private static List<Entry> saved(Context context, Uri collection, String folder) {
        List<Entry> found = new ArrayList<>();
        String[] columns = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.RELATIVE_PATH};
        try (Cursor rows = context.getContentResolver().query(collection, columns,
                MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?", new String[] {CallRecordings.PREFIX + "%"}, null)) {
            if (rows == null) return found;
            while (rows.moveToNext()) {
                String path = rows.getString(2);
                if (path != null && path.endsWith("/")) path = path.substring(0, path.length() - 1);
                if (!folder.equals(path)) continue;
                Entry entry = fromName(rows.getString(1), ContentUris.withAppendedId(collection, rows.getLong(0)));
                if (entry != null) found.add(entry);
            }
        }
        return found;
    }

    private static List<Entry> savedInFolder(Context context, Uri tree) {
        List<Entry> found = new ArrayList<>();
        if (tree == null) return found;
        ContentResolver resolver = context.getContentResolver();
        Uri inside = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
        String[] columns = {DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME};
        try (Cursor rows = resolver.query(inside, columns, null, null, null)) {
            if (rows == null) return found;
            while (rows.moveToNext()) {
                Entry entry = fromName(rows.getString(1), DocumentsContract.buildDocumentUriUsingTree(tree, rows.getString(0)));
                if (entry != null) found.add(entry);
            }
        } catch (RuntimeException gone) {
            // The folder may have been moved or taken away since it was picked.
        }
        return found;
    }

    /**
     * Whether the recording's file is still there to open. A file the phone won't say anything about, because Messenger
     * lost its access, counts as there, so the list never forgets a recording it merely can't see right now.
     */
    static boolean exists(Context context, Entry entry) {
        try (Cursor rows = context.getContentResolver().query(entry.address(), null, null, null, null)) {
            return rows != null && rows.getCount() > 0;
        } catch (SecurityException noAccess) {
            return true;
        } catch (RuntimeException gone) {
            return false;
        }
    }

    /** Deletes the recording's file and takes it off the list. True when the file went, or was already gone. */
    static boolean delete(Context context, Entry entry) {
        boolean gone;
        try {
            Uri address = entry.address();
            if (DocumentsContract.isDocumentUri(context, address)) gone = DocumentsContract.deleteDocument(context.getContentResolver(), address);
            else gone = context.getContentResolver().delete(address, null, null) > 0;
        } catch (IOException | RuntimeException refused) {
            gone = false;
        }
        if (!gone && !exists(context, entry)) gone = true;
        if (gone) remove(context, entry.uri);
        return gone;
    }
}
