package app.showshin.extension.chesscom.stockfish;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/** Reads both a process pipe and a socket without letting a silent engine block its caller. */
final class UciOutput implements AutoCloseable {
    private static final Object END = new Object();
    private final BlockingQueue<Object> lines = new ArrayBlockingQueue<>(256);
    private final Thread worker;

    UciOutput(BufferedReader reader) {
        worker = new Thread(() -> {
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    // Drop noisy info lines without a score in the reader thread to cut queue wakeups/GC.
                    if (line.startsWith("info ")
                        && (line.startsWith("info string") || line.indexOf(" score ") < 0)) {
                        continue;
                    }
                    lines.put(line);
                }
                lines.put(END);
            } catch (InterruptedException ignored) {
                // The owner closed the output while the queue was full.
            } catch (IOException error) {
                try {
                    lines.put(error);
                } catch (InterruptedException ignored) {
                    // The owner closed the output while the queue was full.
                }
            }
        }, "MorpheStockfishOutput");
        worker.setDaemon(true);
        worker.start();
    }

    static long deadline(int timeoutMs) {
        return System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
    }

    String read(long deadline) throws IOException {
        try {
            long remaining = deadline - System.nanoTime();
            Object next = remaining > 0 ? lines.poll(remaining, TimeUnit.NANOSECONDS) : null;
            if (next == null) throw new SocketTimeoutException("Stockfish did not answer in time");
            if (next == END) return null;
            if (next instanceof IOException) throw (IOException) next;
            return (String) next;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Stockfish analysis was interrupted");
        }
    }

    boolean await(String token, int timeoutMs) throws IOException {
        long deadline = deadline(timeoutMs);
        String line;
        while ((line = read(deadline)) != null) {
            if (line.equals(token)) return true;
        }
        return false;
    }

    /** The owner also tears down the underlying process or socket to unblock readLine(). */
    @Override
    public void close() {
        worker.interrupt();
        lines.clear();
        lines.offer(END);
    }
}
