package android.system;

import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.RandomAccessFile;

public final class Os {
    public static volatile boolean mockForceEexist = false;

    public static FileDescriptor open(String path, int flags, int mode) throws ErrnoException {
        if (mockForceEexist) {
            throw new ErrnoException("Os.open mocked EEXIST", OsConstants.EEXIST);
        }
        File file = new File(path);
        boolean creatExcl = (flags & (OsConstants.O_CREAT | OsConstants.O_EXCL)) == (OsConstants.O_CREAT | OsConstants.O_EXCL);
        try {
            if (creatExcl && !file.createNewFile()) {
                throw new ErrnoException("File exists: " + path, OsConstants.EEXIST);
            }
            @SuppressWarnings("resource")
            RandomAccessFile raf = new RandomAccessFile(file, "rw");
            return raf.getFD();
        } catch (ErrnoException e) {
            throw e;
        } catch (IOException e) {
            throw new ErrnoException("Os.open failed: " + e.getMessage(), 5);
        }
    }
}
