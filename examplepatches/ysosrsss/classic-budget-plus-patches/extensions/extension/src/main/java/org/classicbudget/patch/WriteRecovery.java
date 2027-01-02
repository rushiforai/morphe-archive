package org.classicbudget.patch;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.*;
import java.util.*;
import org.json.*;

/**
 * This phone's own registration after an interrupted sync with a folder, Koofr or WebDAV.
 *
 * Every sync starts with the engine comparing the number of its last published change in that file with the one in its
 * database; when they differ, it takes the budget for changed elsewhere and closes it for editing. A write of ours that
 * was cut off leaves exactly such a difference: the file has the newer number, the database did not record it. Only that
 * one is hidden from the engine here. It then sends the same changes again, or more when the user went on entering, and
 * both agree. Any other difference is shown as it is. The database is only read.
 */
public final class WriteRecovery {
    private WriteRecovery() { }

    /** What the budget's database says about this phone. */
    private static final class Local {
        String letter;
        int current, exported, published;    // counters version, lastSyncedVersion and lastPublishedKnowledge
        final Map<String, Integer> known = new TreeMap<String, Integer>();
    }

    static byte[] readOwnMetadata(Context context, WriteJournal journal, PublishTransport writer, String path, byte[] remote) throws IOException {
        if (!WritePolicy.devicePath(path)) return remote;
        JSONObject pinned = journal.entry(path);
        if (pinned == null) return remote;
        try {
            if (!"device".equals(pinned.getString("mode"))) throw new IOException("RECOVERY_METADATA_MODE");
            JSONObject file = new JSONObject(new String(remote, WritePolicy.UTF8));
            String payload = pinned.getString("payload"), letter = letter(path);
            // Another phone has the letter now, or the budget is only being loaded: there is nothing of ours to explain.
            if (!WritePolicy.ownGuid(context).equals(file.optString("deviceGUID"))) return remote;
            Local local = local(context);
            if (local == null || !letter.equals(local.letter)) return remote;

            journal.forgetSettled(path, letter, local.exported, local.current);
            Map<String, Integer> inFile = WritePolicy.knowledge(file.optString("knowledge"));
            int there = WritePolicy.number(inFile, letter);
            if (there == local.published && pinned.optBoolean("published")) {
                // Stored, and the database has caught up with it.
                if (!journal.diffPending(path)) journal.forget(path);
                return remote;
            }
            if (there == local.published) {
                Map<String, Integer> promised = WritePolicy.knowledge(new JSONObject(payload).optString("knowledge"));
                // Only the acknowledgement of an import is missing. It is sent now, because after a sync without new
                // changes nothing else would tell the other devices what this phone has read. With a change set waiting,
                // the export that follows writes a newer registration anyway.
                boolean acknowledgement = !journal.diffPending(path) && WritePolicy.number(promised, letter) == there
                    && WritePolicy.dominates(promised, inFile) && WritePolicy.dominates(local.known, promised);
                return acknowledgement && sent(journal, writer, path, pinned) ? payload.getBytes(WritePolicy.UTF8) : remote;
            }
            if (there < local.published || !journal.wroteRegistration(pinned, remote)) return remote;
            inFile.put(letter, local.published);
            return file.put("knowledge", WritePolicy.text(inFile)).toString().getBytes(WritePolicy.UTF8);
        } catch (JSONException error) { throw new IOException("RECOVERY_INVALID_JOURNAL", error); }
    }

    private static String letter(String devicePath) {
        return devicePath.substring(devicePath.lastIndexOf('/') + 1, devicePath.length() - ".ydevice".length());
    }

    /**
     * The database already has the number that this stored registration tells. After an import with an entry made meanwhile
     * it has not: the engine records it right after this write, and the journal keeps the registration until it did.
     * A budget that is being loaded again is saved as a whole, with this number, or not at all. The difference that is left
     * then is not one of an interrupted write (an older copy of the phone), so the journal must not explain it.
     */
    static boolean agreed(Context context, String path, String text) throws IOException {
        try {
            File file = WritePolicy.database(context);
            if (!file.isFile()) return true;
            if (BudgetFile.changing(file)) return true;
            Local local = BudgetFile.read(file, BudgetFile.AT_ONCE, WriteRecovery::local);
            return WritePolicy.number(WritePolicy.knowledge(new JSONObject(text).optString("knowledge")), letter(path)) == local.published;
        } catch (IOException problem) {
            throw problem;
        } catch (Exception unknown) { return false; }
    }

    /** False when the storage refused: the entry waits, and the next registration takes its place. Reading must not depend on it. */
    private static boolean sent(WriteJournal journal, PublishTransport writer, String path, JSONObject entry) throws IOException {
        try {
            while (true) try {
                if (!writer.publish(entry, true)) return false;
                break;
            } catch (PublishTransport.StagingMismatch mismatch) { journal.rotateStaging(entry, mismatch.observedHash); }
        } catch (IOException later) {
            DavProvider.diagnostic(later);
            return false;
        }
        journal.published(entry);
        journal.forget(path);
        return true;
    }

    /** Null while the budget has no database of its own yet. */
    private static Local local(Context context) throws IOException {
        File file = WritePolicy.database(context);
        if (!file.isFile()) return null;
        try {
            return BudgetFile.read(file, BudgetFile.PATIENCE, WriteRecovery::local);
        } catch (IOException | RuntimeException error) {
            throw error;
        } catch (Exception error) {
            throw new IOException("RECOVERY_DATABASE_UNREADABLE", error);
        }
    }

    private static Local local(SQLiteDatabase db) {
        Local local = new Local();
        Integer published = null;
        try (Cursor c = db.rawQuery("SELECT name, value FROM counters WHERE name IN ('deviceId', 'version', 'lastSyncedVersion', 'lastPublishedKnowledge')", null)) {
            while (c.moveToNext()) {
                if (c.isNull(1)) continue;
                if ("deviceId".equals(c.getString(0))) local.letter = c.getString(1);
                else if ("version".equals(c.getString(0))) local.current = c.getInt(1);
                else if ("lastSyncedVersion".equals(c.getString(0))) local.exported = c.getInt(1);
                else published = c.getInt(1);
            }
        }
        local.published = published == null ? local.exported : published;    // as the engine does
        try (Cursor c = db.rawQuery("SELECT name, version FROM versionVector", null)) {
            while (c.moveToNext()) local.known.put(c.getString(0), c.getInt(1));
        }
        return local;
    }
}
