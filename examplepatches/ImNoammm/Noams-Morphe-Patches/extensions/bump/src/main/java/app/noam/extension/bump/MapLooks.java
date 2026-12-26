package app.noam.extension.bump;

import android.system.ErrnoException;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * The look the core reports by itself: when the map opens (or goes back to its first view), the core picks the friends
 * that view shows and tells the server you looked at every one of them. Java only gets the list of friends.
 *
 * That report is a task of its own, started next to the list and waited for by nobody. The core runs a task through a
 * table that starts with the address of its "run" function and also has the one that cancels it. While looks are
 * hidden, "run" is the cancel function: the task is dropped, the core's own way, before it asks the server for
 * anything. The list, and so the map, comes from somewhere else and stays as it was.
 *
 * As with {@link Presence}, only this app's memory changes, the tables are found by what's in them, and nothing is
 * touched when anything looks different from what's expected.
 */
final class MapLooks {
    private static final byte[] REPORT = Core.ascii("/api.front.watcher.Service/FocusFriendBatch");
    /** Where the cancel function is in a task's table. */
    private static final int CANCEL = 6 * 8;
    /** The parts of one feature lie close together in the core. */
    private static final int NEAR = 1 << 20;

    /** The report's tables, one for each of the core's two ways to run tasks, and what belongs in them. */
    private static long[] tables;
    private static long[] run;
    private static long[] cancel;
    private static boolean unknown;

    private MapLooks() {
    }

    /** Stops or allows the report. False when it couldn't be done. */
    static synchronized boolean hide(boolean hidden) {
        // Never found and nothing to undo: Bump stays as it is.
        if (tables == null && !hidden) return true;
        if (unknown) return false;
        try (Core.Memory memory = new Core.Memory()) {
            if (tables == null) find(memory);
            for (int i = 0; i < tables.length; i++) {
                long wanted = hidden ? cancel[i] : run[i];
                long now = memory.word(tables[i]);
                if (now != run[i] && now != cancel[i]) throw new IOException("the report's table changed");
                if (now != wanted) memory.write(tables[i], wanted);
                if (memory.word(tables[i]) != wanted) throw new IOException("the change didn't stay");
            }
            return true;
        } catch (Throwable error) {
            if (tables == null) unknown = true;
            return false;
        }
    }

    private static void find(Core.Memory memory) throws IOException, ErrnoException {
        for (Core.Library library : Core.libraries(memory)) {
            long name = memory.find(REPORT, library.base, library.codeEnd);
            if (name == 0) continue;
            ByteBuffer words = memory.read(library.tables, (int) (library.tablesEnd - library.tables));

            // The steps that ask the server, by the name of the call in them: [cleanup, size, alignment, run].
            List<Long> requests = new ArrayList<>();
            for (int at = 0; at + 32 <= words.limit(); at += 8) {
                long size = words.getLong(at + 8);
                if (words.getLong(at + 16) != 8 || size <= 0 || size > Core.LARGEST_OBJECT) continue;
                if (!library.code(words.getLong(at)) || !library.code(words.getLong(at + 24))) continue;
                if (names(memory, words.getLong(at + 24), 512, name)) requests.add(library.tables + at);
            }

            // The tasks that make such a step: [run, schedule, clean up, read the result, drop its handle, drop its
            // abort handle, cancel, then four offsets of which the last three are always 32, 40 and 48].
            List<Integer> found = new ArrayList<>();
            for (int at = 0; at + 88 <= words.limit(); at += 8) {
                if (words.getLong(at + 64) != 0x20 || words.getLong(at + 72) != 0x28 || words.getLong(at + 80) != 0x30) continue;
                boolean code = true;
                for (int i = 0; i <= CANCEL; i += 8) code &= library.code(words.getLong(at + i));
                if (code && reports(memory, words.getLong(at), requests)) found.add(at);
            }
            if (found.isEmpty() || found.size() > 2) throw new IOException(found.size() + " reports");
            long[] places = new long[found.size()], runs = new long[places.length], cancels = new long[places.length];
            for (int i = 0; i < places.length; i++) {
                places[i] = library.tables + found.get(i);
                runs[i] = words.getLong(found.get(i));
                cancels[i] = words.getLong(found.get(i) + CANCEL);
                // It asks whether the task may be canceled, and goes one of two ways on the answer: tbz w0, #0.
                ByteBuffer start = memory.read(cancels[i], 32);
                boolean asks = false;
                for (int step = 0; step < 32; step += 4) asks |= (start.getInt(step) & 0xFFF8001F) == 0x36000000;
                if (!asks) throw new IOException("no way to cancel the report");
            }
            run = runs;
            cancel = cancels;
            tables = places;
            return;
        }
        throw new IOException("the core has no such report");
    }

    /** Whether a task's "run" calls something that makes one of the requests. */
    private static boolean reports(Core.Memory memory, long run, List<Long> requests) throws IOException, ErrnoException {
        ByteBuffer steps = null;
        for (long request : requests) {
            long asks = memory.word(request + 24);
            if (Math.abs(run - asks) > NEAR) continue;
            if (steps == null) steps = memory.read(run, 256);
            for (int at = 0; at < steps.limit() && steps.getInt(at) != Core.RETURN; at += 4) {
                int call = steps.getInt(at);
                if ((call & 0xFC000000) != 0x94000000) continue; // bl
                long target = run + at + ((long) (call << 6) >> 4);
                if (Math.abs(target - asks) <= NEAR && names(memory, target, 1024, request)) return true;
            }
        }
        return false;
    }

    /** Whether the code at {@code start} makes the address {@code wanted}. */
    private static boolean names(Core.Memory memory, long start, int length, long wanted) throws IOException, ErrnoException {
        ByteBuffer code = memory.read(start, length);
        for (int at = 0; at + 8 <= length; at += 4) if (Core.address(code, at, start) == wanted) return true;
        return false;
    }
}
