package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpPath;

public final class LanFtpFile implements FtpFile {
    private final LanFtpDocumentStore store;
    private final LanFtpUploadLifecycle uploadLifecycle;
    private final String absolutePath, ownerName;
    private final boolean readOnly;
    private final LanFtpDocument listingSnapshot;

    public LanFtpFile(LanFtpDocumentStore store, String absolutePath, String ownerName, boolean readOnly) {
        this(store, absolutePath, ownerName, readOnly, null);
    }

    LanFtpFile(LanFtpDocumentStore store, String absolutePath, String ownerName,
            boolean readOnly, LanFtpDocument listingSnapshot) {
        this.store = Objects.requireNonNull(store, "store");
        this.uploadLifecycle = store instanceof LanFtpUploadLifecycle l ? l : null;
        this.absolutePath = LanFtpPath.resolve("/", absolutePath);
        this.ownerName = Objects.requireNonNull(ownerName, "ownerName");
        this.readOnly = readOnly;
        this.listingSnapshot = listingSnapshot;
    }

    @Override public String getAbsolutePath() { return absolutePath; }
    @Override public String getName() { String n = LanFtpPath.name(absolutePath); return n.isEmpty() ? "/" : n; }
    @Override public boolean isHidden() { return getName().startsWith(".") && !"/".equals(getName()); }
    @Override public boolean isDirectory() { LanFtpDocument d = document(); return d != null && d.isDirectory(); }
    @Override public boolean isFile() { LanFtpDocument d = document(); return d != null && !d.isDirectory(); }
    @Override public boolean doesExist() { return document() != null; }
    @Override public boolean isReadable() { LanFtpDocument d = document(); return d != null && d.isReadable(); }
    @Override public String getOwnerName() { return ownerName; }
    @Override public String getGroupName() { return ownerName; }
    @Override public int getLinkCount() { return isDirectory() ? 3 : 1; }
    @Override public long getLastModified() { LanFtpDocument d = document(); return d == null ? 0L : d.lastModified(); }
    @Override public long getSize() { LanFtpDocument d = document(); return d == null || d.isDirectory() ? 0L : d.size(); }
    @Override public Object getPhysicalFile() { return absolutePath; }

    @Override
    public boolean isWritable() {
        if (readOnly) return false;
        LanFtpDocument d = document();
        if (d != null) return d.isWritable();
        LanFtpDocument parent = document(LanFtpPath.parent(absolutePath));
        return parent != null && parent.isDirectory() && parent.isWritable();
    }

    @Override
    public boolean isRemovable() {
        LanFtpDocument d = document();
        return !readOnly && !"/".equals(absolutePath) && d != null && d.isRemovable();
    }

    @Override
    public boolean setLastModified(long lastModified) {
        if (!isWritable()) return false;
        try { return store.setLastModified(absolutePath, lastModified); } catch (IOException ignored) { return false; }
    }

    @Override
    public boolean mkdir() {
        if (!isWritable() || doesExist()) return false;
        try { return store.createDirectory(absolutePath); } catch (IOException ignored) { return false; }
    }

    @Override
    public boolean delete() {
        if (!isRemovable()) return false;
        try { return store.delete(absolutePath); } catch (IOException ignored) { return false; }
    }

    @Override
    public boolean move(FtpFile destination) {
        if (readOnly || !(destination instanceof LanFtpFile target)) return false;
        if (store != target.store || target.readOnly || !doesExist() || !isReadable() || !target.isWritable()) return false;
        try { return store.move(absolutePath, target.absolutePath); } catch (IOException ignored) { return false; }
    }

    @Override
    public List<? extends FtpFile> listFiles() {
        LanFtpDocument doc = document();
        if (doc == null || !doc.isDirectory() || !doc.isReadable()) return null;
        try {
            List<FtpFile> res = new ArrayList<>();
            for (LanFtpDocument child : store.list(absolutePath)) {
                try { res.add(new LanFtpFile(store, child.absolutePath(), ownerName, readOnly, child)); }
                catch (IllegalArgumentException ignored) {}
            }
            return res;
        } catch (IOException ignored) { return null; }
    }

    @Override
    public OutputStream createOutputStream(long offset) throws IOException {
        if (readOnly) throw new IOException("FTP export is read-only");
        if (!isWritable() || isDirectory()) throw new IOException("FTP path is not writable: " + absolutePath);
        return store.openOutputStream(absolutePath, offset);
    }

    @Override
    public InputStream createInputStream(long offset) throws IOException {
        if (!isFile() || !isReadable()) throw new IOException("FTP path is not a readable file: " + absolutePath);
        return store.openInputStream(absolutePath, offset);
    }

    public void completeUpload() throws IOException { if (uploadLifecycle != null) uploadLifecycle.completeUpload(absolutePath); }

    public boolean abortUpload() {
        if (uploadLifecycle == null) return true;
        try { uploadLifecycle.abortUpload(absolutePath); return true; } catch (IOException ignored) { return false; }
    }

    public boolean isUploadIncomplete() {
        if (uploadLifecycle == null) return false;
        try { return uploadLifecycle.isUploadIncomplete(absolutePath); } catch (IOException ignored) { return false; }
    }

    private LanFtpDocument document() { return listingSnapshot != null ? listingSnapshot : document(absolutePath); }
    private LanFtpDocument document(String path) { try { return store.stat(path); } catch (IOException ignored) { return null; } }
}
