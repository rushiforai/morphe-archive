package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/** Pure-Java virtual file interface inside the LAN FTP root jail. */
public interface FtpFile {
    String getAbsolutePath();

    String getName();

    boolean isHidden();

    boolean isDirectory();

    boolean isFile();

    boolean doesExist();

    boolean isReadable();

    boolean isWritable();

    boolean isRemovable();

    String getOwnerName();

    String getGroupName();

    int getLinkCount();

    long getLastModified();

    boolean setLastModified(long lastModified);

    long getSize();

    Object getPhysicalFile();

    boolean mkdir();

    boolean delete();

    boolean move(FtpFile destination);

    List<? extends FtpFile> listFiles();

    OutputStream createOutputStream(long offset) throws IOException;

    InputStream createInputStream(long offset) throws IOException;
}
