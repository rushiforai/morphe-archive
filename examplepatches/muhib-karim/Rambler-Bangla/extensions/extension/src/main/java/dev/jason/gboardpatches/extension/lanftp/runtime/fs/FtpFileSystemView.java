package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.IOException;

/** Pure-Java per-session filesystem view rooted at {@code /}. */
public interface FtpFileSystemView {
    FtpFile getHomeDirectory();

    FtpFile getWorkingDirectory();

    boolean changeWorkingDirectory(String requestedPath) throws IOException;

    FtpFile getFile(String requestedPath) throws IOException;

    boolean isRandomAccessible();

    void dispose();
}
