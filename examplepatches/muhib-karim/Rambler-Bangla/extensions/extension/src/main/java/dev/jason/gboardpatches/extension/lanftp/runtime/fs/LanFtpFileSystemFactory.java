package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.IOException;
import java.util.Objects;

import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpUserManager;

public final class LanFtpFileSystemFactory implements FtpFileSystemFactory {
    private final LanFtpDocumentStore store;
    private final String ownerName;
    private final boolean readOnly;
    private final boolean allowAnonymous;

    public LanFtpFileSystemFactory(LanFtpDocumentStore store, String ownerName,
            boolean readOnly) {
        this(store, ownerName, readOnly, false);
    }

    public LanFtpFileSystemFactory(LanFtpDocumentStore store, String ownerName,
            boolean readOnly, boolean allowAnonymous) {
        this.store = Objects.requireNonNull(store, "store");
        this.ownerName = Objects.requireNonNull(ownerName, "ownerName");
        this.readOnly = readOnly;
        this.allowAnonymous = allowAnonymous;
    }

    @Override
    public FtpFileSystemView createFileSystemView(FtpUser user) throws IOException {
        if (user == null || (!ownerName.equals(user.getName())
                && !(allowAnonymous
                        && LanFtpUserManager.ANONYMOUS_USERNAME.equals(user.getName())))) {
            throw new IOException("FTP user does not match the configured filesystem owner");
        }
        return new LanFtpFileSystemView(store, ownerName, readOnly);
    }
}
