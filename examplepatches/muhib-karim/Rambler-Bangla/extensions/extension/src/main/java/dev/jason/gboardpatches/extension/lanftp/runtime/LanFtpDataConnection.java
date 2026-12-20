package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;

final class LanFtpDataConnection implements AutoCloseable {
    private static final int BUFFER_BYTES = 256 * 1024;
    private final Socket socket;
    private final AtomicBoolean closed = new AtomicBoolean();

    LanFtpDataConnection(Socket socket) { this.socket = socket; }

    long transferToClient(InputStream input) throws IOException {
        return copy(input, socket.getOutputStream(), "FTP download interrupted");
    }

    long transferFromClient(OutputStream output) throws IOException {
        return copy(socket.getInputStream(), output, "FTP upload interrupted");
    }

    private long copy(InputStream input, OutputStream output, String interruptedMsg) throws IOException {
        try {
            byte[] buf = new byte[BUFFER_BYTES];
            long total = 0L;
            int count;
            while ((count = input.read(buf)) >= 0) {
                if (Thread.currentThread().isInterrupted()) throw new IOException(interruptedMsg);
                if (count > 0) { output.write(buf, 0, count); total += count; }
            }
            output.flush();
            return total;
        } finally { close(); }
    }

    void sendBytes(byte[] payload) throws IOException {
        try {
            OutputStream output = socket.getOutputStream();
            if (payload.length > 0) output.write(payload);
            output.flush();
        } finally { close(); }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}
