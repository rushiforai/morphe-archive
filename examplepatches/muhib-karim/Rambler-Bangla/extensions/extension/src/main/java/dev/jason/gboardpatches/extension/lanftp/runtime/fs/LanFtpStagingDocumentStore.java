package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpPath;

public final class LanFtpStagingDocumentStore implements LanFtpDocumentStore, LanFtpUploadLifecycle {
    private static final String INTERNAL_PREFIX = ".gboardftp-", STAGING_SUFFIX = ".part", BACKUP_SUFFIX = ".backup",
            LEGACY_META = ".meta", LEGACY_NEXT = ".meta.next";
    private final LanFtpDocumentStore delegate;
    private final Object writeLock = new Object();
    private final Set<String> activeWrites = new HashSet<>();

    public LanFtpStagingDocumentStore(LanFtpDocumentStore delegate) { this.delegate = Objects.requireNonNull(delegate, "delegate"); }

    @Override public LanFtpDocument stat(String abs) throws IOException {
        String p = logicalPath(abs); synchronized (writeLock) { recoverLocked(p); } return delegate.stat(p);
    }

    @Override public List<LanFtpDocument> list(String abs) throws IOException {
        List<LanFtpDocument> visible = new ArrayList<>();
        for (LanFtpDocument child : delegate.list(logicalPath(abs))) if (!isInternalPath(child.absolutePath())) visible.add(child);
        return visible;
    }

    @Override public boolean createDirectory(String abs) throws IOException { return delegate.createDirectory(logicalPath(abs)); }

    @Override public boolean delete(String abs) throws IOException {
        String p = logicalPath(abs);
        synchronized (writeLock) {
            if (activeWrites.contains(p)) return false;
            recoverLocked(p); boolean deleted = delegate.delete(p); discardArtifactsLocked(p); return deleted;
        }
    }

    @Override public boolean move(String sourcePath, String destinationPath) throws IOException {
        String src = logicalPath(sourcePath), dst = logicalPath(destinationPath);
        synchronized (writeLock) {
            if (src.equals(dst) || activeWrites.contains(src) || activeWrites.contains(dst)) return false;
            recoverLocked(src); recoverLocked(dst);
            LanFtpDocument s = delegate.stat(src), d = delegate.stat(dst);
            if (s == null) return false;
            if (d == null) return delegate.move(src, dst);
            if (s.isDirectory() || d.isDirectory()) return false;
            discardArtifactsLocked(dst); replaceFileSafely(src, dst); return true;
        }
    }

    @Override public boolean setLastModified(String abs, long lm) throws IOException { return delegate.setLastModified(logicalPath(abs), lm); }

    @Override public InputStream openInputStream(String abs, long off) throws IOException {
        String p = logicalPath(abs); synchronized (writeLock) { recoverLocked(p); } return delegate.openInputStream(p, off);
    }

    @Override public OutputStream openOutputStream(String abs, long offset) throws IOException {
        String p = logicalPath(abs);
        if (offset != 0L) throw new IOException("FTP upload resume is not supported; restart the upload from byte 0");
        if ("/".equals(p)) throw new IOException("Cannot upload to the FTP root");
        synchronized (writeLock) {
            if (!activeWrites.add(p)) throw new IOException("FTP path is already being uploaded: " + p);
            try {
                recoverLocked(p); discardArtifactsLocked(p);
                return new FilterOutputStream(delegate.openOutputStream(internalPath(p, STAGING_SUFFIX), 0L)) {
                    private boolean closed;
                    @Override public void write(byte[] b, int o, int l) throws IOException { out.write(b, o, l); }
                    @Override public void close() throws IOException { if (!closed) { closed = true; super.close(); } }
                };
            } catch (Throwable t) {
                activeWrites.remove(p);
                if (t instanceof IOException io) throw io; if (t instanceof RuntimeException re) throw re; if (t instanceof Error err) throw err;
                throw new IOException("Unexpected FTP upload setup failure", t);
            }
        }
    }

    @Override public boolean supportsRandomAccess() { return delegate.supportsRandomAccess(); }

    @Override public void completeUpload(String abs) throws IOException {
        String p = logicalPath(abs);
        synchronized (writeLock) {
            if (!activeWrites.contains(p)) throw new IOException("No active FTP upload exists for " + p);
            try {
                String staging = internalPath(p, STAGING_SUFFIX);
                LanFtpDocument staged = delegate.stat(staging);
                if (staged == null || staged.isDirectory()) throw new IOException("FTP staging document disappeared: " + p);
                recoverLocked(p);
                LanFtpDocument cur = delegate.stat(p);
                if (cur != null && cur.isDirectory()) throw new IOException("FTP upload target is a directory: " + p);
                replaceFileSafely(staging, p); discardLegacyLocked(p);
            } finally { activeWrites.remove(p); }
        }
    }

    @Override public void abortUpload(String abs) throws IOException {
        String p = logicalPath(abs);
        synchronized (writeLock) { try { discardArtifactsLocked(p); recoverLocked(p); } finally { activeWrites.remove(p); } }
    }
    @Override public boolean isUploadIncomplete(String abs) throws IOException { String p = logicalPath(abs); synchronized (writeLock) { return activeWrites.contains(p); } }

    private void replaceFileSafely(String src, String dst) throws IOException {
        if (delegate.stat(dst) == null) { if (!delegate.move(src, dst)) throw new IOException("Unable to promote FTP document: " + dst); return; }
        String backup = internalPath(dst, BACKUP_SUFFIX);
        deleteIfPresent(backup, "Unable to clear stale FTP replacement backup");
        if (!delegate.move(dst, backup)) throw new IOException("Document provider cannot safely replace FTP target: " + dst);
        if (!delegate.move(src, dst)) {
            boolean restored = delegate.move(backup, dst);
            throw new IOException("Unable to promote FTP replacement; old target " + (restored ? "was restored: " : "requires recovery: ") + dst);
        }
        delegate.delete(backup);
    }

    private void recoverLocked(String p) throws IOException {
        String backup = internalPath(p, BACKUP_SUFFIX);
        if (delegate.stat(backup) == null) return;
        if (delegate.stat(p) != null) { delegate.delete(backup); return; }
        if (!delegate.move(backup, p)) throw new IOException("Unable to recover interrupted FTP replacement: " + p);
    }

    private void discardArtifactsLocked(String p) throws IOException { deleteIfPresent(internalPath(p, STAGING_SUFFIX), "Unable to discard interrupted FTP upload"); discardLegacyLocked(p); }
    private void discardLegacyLocked(String p) throws IOException {
        deleteIfPresent(internalPath(p, LEGACY_META), "Unable to discard legacy FTP upload metadata");
        deleteIfPresent(internalPath(p, LEGACY_NEXT), "Unable to discard legacy FTP upload metadata");
    }
    private void deleteIfPresent(String p, String msg) throws IOException { if (delegate.stat(p) != null && !delegate.delete(p)) throw new IOException(msg + ": " + p); }

    private static String logicalPath(String abs) throws IOException {
        final String p; try { p = LanFtpPath.resolve("/", abs); } catch (IllegalArgumentException e) { throw new IOException("Unsafe FTP path", e); }
        if (isInternalPath(p)) throw new IOException("FTP path uses a server-reserved staging name");
        return p;
    }

    private static boolean isInternalPath(String p) {
        String n; try { n = LanFtpPath.name(p); } catch (IllegalArgumentException e) { return true; }
        return n.startsWith(INTERNAL_PREFIX) && (n.endsWith(STAGING_SUFFIX) || n.endsWith(BACKUP_SUFFIX) || n.endsWith(LEGACY_META) || n.endsWith(LEGACY_NEXT));
    }

    private static String internalPath(String p, String suffix) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(p.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(d.length * 2);
            for (byte item : d) hex.append(Character.forDigit((item >>> 4) & 0x0f, 16)).append(Character.forDigit(item & 0x0f, 16));
            String name = INTERNAL_PREFIX + hex + suffix, parent = LanFtpPath.parent(p);
            return "/".equals(parent) ? "/" + name : parent + "/" + name;
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 is unavailable", e); }
    }
}
