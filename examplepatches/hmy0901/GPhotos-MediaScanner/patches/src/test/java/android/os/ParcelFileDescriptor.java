package android.os;

import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

public class ParcelFileDescriptor implements Closeable {
    public static final int MODE_READ_ONLY = 0x10000000;
    public static final int MODE_WRITE_ONLY = 0x20000000;
    public static final int MODE_READ_WRITE = 0x30000000;

    private final File file;
    private final RandomAccessFile raf;

    private ParcelFileDescriptor(File file, String rafMode) throws FileNotFoundException {
        this.file = file;
        this.raf = new RandomAccessFile(file, rafMode);
    }

    public static int parseMode(String mode) {
        if ("rw".equals(mode) || "rwt".equals(mode)) return MODE_READ_WRITE;
        if ("w".equals(mode) || "wt".equals(mode) || "wa".equals(mode)) return MODE_WRITE_ONLY;
        return MODE_READ_ONLY;
    }

    public static ParcelFileDescriptor open(File file, int mode) throws FileNotFoundException {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException(file != null ? file.getAbsolutePath() : "null");
        }
        String rafMode = (mode == MODE_READ_WRITE || mode == MODE_WRITE_ONLY) ? "rw" : "r";
        return new ParcelFileDescriptor(file, rafMode);
    }

    public File getFile() {
        return file;
    }

    public long getStatSize() {
        return file != null ? file.length() : -1L;
    }

    public FileDescriptor getFileDescriptor() {
        try {
            return raf.getFD();
        } catch (IOException e) {
            return new FileDescriptor();
        }
    }

    @Override
    public void close() throws IOException {
        raf.close();
    }
}
