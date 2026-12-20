package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

final class LanFtpTransferProgress {
    private static final int BUFFER_BYTES = 256 * 1024;

    private LanFtpTransferProgress() {}

    static OutputStream output(LanFtpSession session, OutputStream delegate) {
        return new BufferedOutputStream(delegate, BUFFER_BYTES) {
            private final ProgressCounter progress = new ProgressCounter(session);
            @Override public void write(int value) throws IOException { super.write(value); progress.add(1L); }
            @Override public void write(byte[] b, int off, int len) throws IOException { super.write(b, off, len); progress.add(len); }
            @Override public void flush() throws IOException { super.flush(); progress.finish(); }
        };
    }

    static InputStream input(LanFtpSession session, InputStream delegate) {
        return new BufferedInputStream(delegate, BUFFER_BYTES) {
            private final ProgressCounter progress = new ProgressCounter(session);
            @Override public int read() throws IOException {
                int v = super.read();
                if (v >= 0) progress.add(1L); else progress.finish();
                return v;
            }
            @Override public int read(byte[] b, int off, int len) throws IOException {
                int count = super.read(b, off, len);
                if (count > 0) progress.add(count); else if (count < 0) progress.finish();
                return count;
            }
        };
    }

    private static final class ProgressCounter {
        private final LanFtpSession session;
        private long transferred, lastPublished;
        private ProgressCounter(LanFtpSession session) { this.session = session; }
        private void add(long count) {
            transferred += count;
            if (transferred - lastPublished >= BUFFER_BYTES) { session.publishTransferredBytes(transferred); lastPublished = transferred; }
        }
        private void finish() {
            if (transferred != lastPublished) { session.publishTransferredBytes(transferred); lastPublished = transferred; }
        }
    }
}
