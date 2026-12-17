package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.IOException;

/** Pure-Java factory creating rooted filesystem views for authenticated FTP users. */
@FunctionalInterface
public interface FtpFileSystemFactory {
    FtpFileSystemView createFileSystemView(FtpUser user) throws IOException;
}
