package android.content.res;

import android.os.ParcelFileDescriptor;
import java.io.Closeable;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class AssetFileDescriptor implements Closeable {
    public static final long UNKNOWN_LENGTH = -1L;

    private final ParcelFileDescriptor pfd;
    private final long startOffset;
    private final long length;

    public AssetFileDescriptor(ParcelFileDescriptor fd, long startOffset, long length) {
        this.pfd = fd;
        this.startOffset = startOffset;
        this.length = length;
    }

    public ParcelFileDescriptor getParcelFileDescriptor() {
        return pfd;
    }

    public long getStartOffset() {
        return startOffset;
    }

    public long getLength() {
        return length;
    }

    public InputStream createInputStream() throws IOException {
        if (pfd != null && pfd.getFile() != null) {
            return new FileInputStream(pfd.getFile());
        }
        return new FileInputStream(pfd.getFileDescriptor());
    }

    @Override
    public void close() throws IOException {
        if (pfd != null) {
            pfd.close();
        }
    }
}
