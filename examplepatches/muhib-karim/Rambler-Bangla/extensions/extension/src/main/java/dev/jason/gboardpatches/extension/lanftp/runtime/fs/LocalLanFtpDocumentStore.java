package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpPath;

public final class LocalLanFtpDocumentStore implements LanFtpDocumentStore {
    private final File root;
    private final String rootPath, rootPrefix;
    private final boolean readOnly;
    private final int maxDirectoryEntries;
    private final DirectoryStreamOpener directoryStreamOpener;

    public LocalLanFtpDocumentStore(File rootDir, boolean readOnly) throws IOException { this(rootDir, readOnly, LanFtpDocumentStore.MAX_DIRECTORY_ENTRIES); }
    LocalLanFtpDocumentStore(File rootDir, boolean readOnly, int maxEntries) throws IOException { this(rootDir, readOnly, maxEntries, Files::newDirectoryStream); }

    LocalLanFtpDocumentStore(File rootDir, boolean readOnly, int maxEntries, DirectoryStreamOpener opener) throws IOException {
        Objects.requireNonNull(rootDir, "rootDirectory");
        if (maxEntries < 1) throw new IllegalArgumentException("maxDirectoryEntries must be positive");
        root = rootDir.getCanonicalFile();
        if (!root.isDirectory()) throw new IOException("Local FTP root is not a directory: " + root);
        rootPath = root.getPath(); rootPrefix = rootPath.endsWith(File.separator) ? rootPath : rootPath + File.separator;
        this.readOnly = readOnly; this.maxDirectoryEntries = maxEntries;
        this.directoryStreamOpener = Objects.requireNonNull(opener, "directoryStreamOpener");
    }

    @Override public LanFtpDocument stat(String abs) throws IOException { Resolved r = resolve(abs); return r.file.exists() ? metadata(r) : null; }

    @Override public List<LanFtpDocument> list(String abs) throws IOException {
        Resolved dir = resolve(abs);
        if (!dir.file.exists() || !dir.file.isDirectory()) return Collections.emptyList();
        List<Path> children = new ArrayList<>(Math.min(maxDirectoryEntries, 64));
        try (DirectoryStream<Path> stream = directoryStreamOpener.open(dir.file.toPath())) {
            for (Path child : stream) {
                if (children.size() >= maxDirectoryEntries) throw new IOException("Directory entry limit exceeded for " + dir.ftpPath);
                children.add(child);
            }
        } catch (AccessDeniedException | SecurityException opaque) { return Collections.emptyList(); }
        catch (DirectoryIteratorException e) {
            if (e.getCause() instanceof AccessDeniedException) return Collections.emptyList();
            throw new IOException("Unable to list local FTP directory: " + dir.ftpPath, e.getCause());
        }
        children.sort(Comparator.comparing(p -> p.getFileName().toString()));
        List<LanFtpDocument> result = new ArrayList<>(children.size());
        for (Path child : children) {
            String cp = "/".equals(dir.ftpPath) ? "/" + child.getFileName() : dir.ftpPath + "/" + child.getFileName();
            try { Resolved r = resolve(cp); if (r.file.exists()) result.add(metadata(r)); } catch (IOException ignored) {}
        }
        return result;
    }

    @Override public boolean createDirectory(String abs) throws IOException {
        requireWritable(); Resolved t = resolve(abs); if (t.isRoot() || t.file.exists()) return false;
        File p = t.file.getParentFile(); return p != null && p.isDirectory() && p.canWrite() && t.file.mkdir();
    }

    @Override public boolean delete(String abs) throws IOException {
        requireWritable(); Resolved t = resolve(abs); return !t.isRoot() && t.file.exists() && t.file.delete();
    }

    @Override public boolean move(String srcPath, String dstPath) throws IOException {
        requireWritable(); Resolved s = resolve(srcPath), d = resolve(dstPath);
        if (s.isRoot() || d.isRoot() || !s.file.exists() || d.file.exists()) return false;
        if (s.file.isDirectory() && isSameOrDescendant(d.file.getPath(), s.file.getPath())) return false;
        File p = d.file.getParentFile(); return p != null && p.isDirectory() && p.canWrite() && s.file.renameTo(d.file);
    }

    @Override public boolean setLastModified(String abs, long lm) throws IOException { requireWritable(); Resolved t = resolve(abs); return t.file.exists() && t.file.setLastModified(lm); }

    @Override public InputStream openInputStream(String abs, long offset) throws IOException {
        if (offset < 0L) throw new IOException("FTP transfer offset cannot be negative");
        Resolved t = resolve(abs);
        if (!t.file.isFile() || !t.file.canRead()) throw new IOException("Local FTP path is not a readable file: " + t.ftpPath);
        if (offset > t.file.length()) throw new IOException("FTP restart offset exceeds file size: " + t.ftpPath);
        FileInputStream in = new FileInputStream(t.file);
        try { in.getChannel().position(offset); return in; } catch (IOException e) { throw closeAndSuppress(in, e); }
    }

    @Override public OutputStream openOutputStream(String abs, long offset) throws IOException {
        requireWritable(); if (offset < 0L) throw new IOException("FTP transfer offset cannot be negative");
        Resolved t = resolve(abs);
        if (t.isRoot() || t.file.isDirectory()) throw new IOException("Local FTP path is not a writable file: " + t.ftpPath);
        File parent = t.file.getParentFile();
        if (parent == null || !parent.isDirectory() || !parent.canWrite()) throw new IOException("Local FTP parent is not writable: " + t.ftpPath);
        if (offset == 0L) return new FileOutputStream(t.file, false);
        if (!t.file.isFile() || !t.file.canWrite()) throw new IOException("Cannot resume a missing local FTP file: " + t.ftpPath);
        if (offset > t.file.length()) throw new IOException("FTP restart offset exceeds file size: " + t.ftpPath);
        RandomAccessFile out = new RandomAccessFile(t.file, "rw");
        try { out.setLength(offset); out.seek(offset); return new RandomAccessOutputStream(out); } catch (IOException e) { throw closeAndSuppress(out, e); }
    }

    private static IOException closeAndSuppress(Closeable c, IOException e) { try { c.close(); } catch (IOException cf) { e.addSuppressed(cf); } return e; }

    @Override public boolean supportsRandomAccess() { return true; }

    private Resolved resolve(String abs) throws IOException {
        if (abs == null || !abs.startsWith("/")) throw new IOException("Local FTP path must be absolute");
        String ftpPath; try { ftpPath = LanFtpPath.resolve("/", abs); } catch (IllegalArgumentException e) { throw new IOException("Local FTP path escapes the export root", e); }
        File cur = root;
        if (!"/".equals(ftpPath)) {
            for (String seg : ftpPath.substring(1).split("/")) {
                File a = new File(cur, seg).getAbsoluteFile(), c = a.getCanonicalFile();
                requireContained(c);
                if (!samePath(a.getPath(), c.getPath())) throw new IOException("Local FTP path contains a symbolic link: " + ftpPath);
                cur = c;
            }
        }
        requireContained(cur);
        return new Resolved(ftpPath, cur);
    }

    private LanFtpDocument metadata(Resolved r) {
        File p = r.file.getParentFile();
        return new LanFtpDocument(r.ftpPath, r.file.isDirectory(), r.file.isDirectory() ? 0L : r.file.length(),
                r.file.lastModified(), r.file.canRead(), !readOnly && r.file.canWrite(), !readOnly && !r.isRoot() && p != null && p.canWrite());
    }

    private void requireContained(File c) throws IOException {
        if (!samePath(c.getPath(), rootPath) && !startsWithPath(c.getPath(), rootPrefix)) throw new IOException("Local FTP path escapes the export root");
    }

    private void requireWritable() throws IOException { if (readOnly) throw new IOException("FTP export is read-only"); }
    private static boolean startsWithPath(String v, String p) { return File.separatorChar == '\\' ? v.regionMatches(true, 0, p, 0, p.length()) : v.startsWith(p); }
    private static boolean samePath(String a, String b) { return File.separatorChar == '\\' ? a.equalsIgnoreCase(b) : a.equals(b); }
    private static boolean isSameOrDescendant(String c, String d) { return samePath(c, d) || startsWithPath(c, d.endsWith(File.separator) ? d : d + File.separator); }

    private static final class Resolved {
        private final String ftpPath; private final File file;
        private Resolved(String ftpPath, File file) { this.ftpPath = ftpPath; this.file = file; }
        private boolean isRoot() { return "/".equals(ftpPath); }
    }

    @FunctionalInterface interface DirectoryStreamOpener { DirectoryStream<Path> open(Path directory) throws IOException; }

    private static final class RandomAccessOutputStream extends OutputStream {
        private final RandomAccessFile out;
        private RandomAccessOutputStream(RandomAccessFile out) { this.out = out; }
        @Override public void write(int v) throws IOException { out.write(v); }
        @Override public void write(byte[] b, int o, int l) throws IOException { out.write(b, o, l); }
        @Override public void close() throws IOException { out.close(); }
    }
}
