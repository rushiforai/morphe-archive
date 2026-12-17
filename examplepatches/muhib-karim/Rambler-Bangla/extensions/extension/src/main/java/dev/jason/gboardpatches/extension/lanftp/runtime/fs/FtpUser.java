package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

/** Pure-Java representation of an authenticated LAN FTP session user. */
public interface FtpUser {
    String getName();

    boolean isEnabled();

    int getMaxIdleTime();

    boolean canWrite();

    int getMaxConcurrentLogins();
}
