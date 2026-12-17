package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;

/** Pure-Java passive data socket wrapper that closes cleanly to delimit EOF. */
final class LanFtpDataConnection implements AutoCloseable {
    private static final int BUFFER_BYTES = 256 * 1024;
    private final Socket socket;
    private final AtomicBoolean closed = new AtomicBoolean();

    LanFtpDataConnection(Socket socket) {
        this.socket = socket;
    }

    long transferToClient(InputStream input) throws IOException {
        try {
            OutputStream output = socket.getOutputStream();
            byte[] buffer = new byte[BUFFER_BYTES];
            long total = 0L;
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new IOException("FTP download interrupted");
                }
                if (count > 0) {
                    output.write(buffer, 0, count);
                    total += count;
                }
            }
            output.flush();
            return total;
        } finally {
            close();
        }
    }

    long transferFromClient(OutputStream output) throws IOException {
        try {
            InputStream input = socket.getInputStream();
            byte[] buffer = new byte[BUFFER_BYTES];
            long total = 0L;
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new IOException("FTP upload interrupted");
                }
                if (count > 0) {
                    output.write(buffer, 0, count);
                    total += count;
                }
            }
            output.flush();
            return total;
        } finally {
            close();
        }
    }

    void sendBytes(byte[] payload) throws IOException {
        try {
            OutputStream output = socket.getOutputStream();
            if (payload.length > 0) {
                output.write(payload);
            }
            output.flush();
        } finally {
            close();
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Closing the data socket is fail-closed.
            }
        }
    }
}
