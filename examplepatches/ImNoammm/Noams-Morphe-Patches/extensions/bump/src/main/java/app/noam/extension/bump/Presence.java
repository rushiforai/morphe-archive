package app.noam.extension.bump;

import android.system.ErrnoException;

import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * "In the app", the way friends see it: while Bump is open its core uploads that every 30 seconds, from a task it
 * starts by itself on "app opened". There is no way to ask it not to from Java.
 *
 * The core runs such a task through a table with the address of its "run" function. While Ghost mode is on, that one
 * address points at two instructions of the core that only say "finished". So the task ends before it asks the server
 * for anything, and a running one ends the next time it wakes up. Nothing fails, so nothing is tried again.
 *
 * Only this app's own copy of the table in memory changes, never a file. The table is found by what's in it, not by
 * where it is, and when anything looks different from what's expected nothing is touched.
 */
final class Presence {
    private static final byte[] OWNER = Core.ascii("mobile_api_user_info_impl::module_impl::Lifecycle");
    private static final byte[] UPLOAD = Core.ascii("upload_co_presence");
    /** mov w0, wzr */
    private static final int FINISHED = 0x2A1F03E0;

    /** Where the address of the upload's "run" function is, what belongs there, and what goes there when hidden. */
    private static long slot;
    private static long run;
    private static long finished;
    private static boolean unknown;

    private Presence() {
    }

    /** Stops or allows the upload. False when it couldn't be done, and then nothing was changed. */
    static synchronized boolean hide(boolean hidden) {
        // Never found and nothing to undo: Bump stays as it is.
        if (slot == 0 && !hidden) return true;
        if (unknown) return false;
        try (Core.Memory memory = new Core.Memory()) {
            if (slot == 0) find(memory);
            long wanted = hidden ? finished : run;
            long now = memory.word(slot);
            if (now != run && now != finished) throw new IOException("the upload's table changed");
            if (now != wanted) memory.write(slot, wanted);
            if (memory.word(slot) != wanted) throw new IOException("the change didn't stay");
            return true;
        } catch (Throwable error) {
            if (slot == 0) unknown = true;
            return false;
        }
    }

    private static void find(Core.Memory memory) throws IOException, ErrnoException {
        for (Core.Library library : Core.libraries(memory)) {
            long owner = memory.find(OWNER, library.base, library.codeEnd);
            if (owner == 0) continue;
            // The handlers of "app opened", "in use", "not in use" and "app closed" of the part that uploads it:
            // [cleanup, size, alignment, name, opened, in use, not in use, closed].
            ByteBuffer tables = memory.read(library.tables, (int) (library.tablesEnd - library.tables));
            long opened = 0;
            for (int at = 0; at + 64 <= tables.limit(); at += 8) {
                long size = tables.getLong(at + 8);
                if (tables.getLong(at + 16) != 8 || size <= 0 || size > Core.LARGEST_OBJECT) continue;
                if (!library.code(tables.getLong(at)) || !library.code(tables.getLong(at + 24))) continue;
                if (Core.address(memory.read(tables.getLong(at + 24), 8), 0, tables.getLong(at + 24)) != owner) continue;
                for (int method = 32; method < 64; method += 8) {
                    if (!library.code(tables.getLong(at + method))) throw new IOException("unexpected handlers");
                    // Only "app opened" does something; the others are the same few instructions.
                    boolean idle = memory.read(tables.getLong(at + method), 32).getInt(28) == Core.RETURN;
                    if (idle != (method > 32)) throw new IOException("unexpected handlers");
                }
                if (opened != 0) throw new IOException("two owners of the upload");
                opened = tables.getLong(at + 32);
            }
            if (opened == 0) throw new IOException("no owner of the upload");

            // "App opened" makes one task: its table is [cleanup, size, alignment, run].
            ByteBuffer code = memory.read(opened, 256);
            long task = 0;
            for (int at = 0; at + 8 <= code.limit() && code.getInt(at) != Core.RETURN; at += 4) {
                long table = Core.address(code, at, opened);
                if (table < library.tables || table + 32 > library.tablesEnd || (table & 7) != 0) continue;
                ByteBuffer words = memory.read(table, 32);
                if (words.getLong(16) != 8 || words.getLong(8) <= 0 || words.getLong(8) > Core.LARGEST_OBJECT
                        || !library.code(words.getLong(0)) || !library.code(words.getLong(24))) continue;
                if (task != 0) throw new IOException("two tasks");
                task = table;
            }
            if (task == 0) throw new IOException("no upload task");

            // And that task must be the one that writes "upload_co_presence" to the core's log when it fails.
            long body = memory.word(task + 24);
            ByteBuffer steps = memory.read(body, 4096);
            boolean uploads = false;
            for (int at = 0; at + 8 <= steps.limit() && !uploads; at += 4) {
                long text = Core.address(steps, at, body);
                if (text < library.base || text >= library.codeEnd - 32) continue;
                uploads = Core.indexOf(memory.read(text, 32).array(), UPLOAD, 32) >= 0;
            }
            if (!uploads) throw new IOException("the task isn't the upload");

            long nothing = 0;
            for (long at = body; at < library.codeEnd && nothing == 0; at += 1 << 20) {
                ByteBuffer part = memory.read(at, (int) Math.min((1 << 20) + 4, library.codeEnd - at));
                for (int i = 0; i + 8 <= part.limit(); i += 4) {
                    if (part.getInt(i) == FINISHED && part.getInt(i + 4) == Core.RETURN) {
                        nothing = at + i;
                        break;
                    }
                }
            }
            if (nothing == 0) throw new IOException("no way to finish the task");
            run = body;
            finished = nothing;
            slot = task + 24;
            return;
        }
        throw new IOException("the core has no such upload");
    }
}
