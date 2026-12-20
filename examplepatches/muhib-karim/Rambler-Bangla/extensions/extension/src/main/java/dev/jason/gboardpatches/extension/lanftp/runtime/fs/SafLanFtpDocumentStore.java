package dev.jason.gboardpatches.extension.lanftp.runtime.fs;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.system.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpPath;

public final class SafLanFtpDocumentStore implements LanFtpDocumentStore {
    private static final int MAX_DIRECTORY_ENTRIES = LanFtpDocumentStore.MAX_DIRECTORY_ENTRIES;
    private static final int RANDOM_ACCESS_UNKNOWN = 0, RANDOM_ACCESS_SUPPORTED = 1, RANDOM_ACCESS_UNSUPPORTED = 2;
    private static final String[] PROJECTION = {
            DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED, DocumentsContract.Document.COLUMN_FLAGS
    };

    private final ContentResolver resolver;
    private final Uri treeUri, rootUri;
    private final boolean readOnly;
    private final Runnable grantFailureListener;
    private final AtomicBoolean grantFailureNotified = new AtomicBoolean();
    private final AtomicInteger randomAccessState = new AtomicInteger(RANDOM_ACCESS_UNKNOWN);

    public SafLanFtpDocumentStore(Context ctx, Uri treeUri, boolean readOnly) { this(ctx, treeUri, readOnly, null); }

    public SafLanFtpDocumentStore(Context ctx, Uri treeUri, boolean readOnly, Runnable grantFailureListener) {
        Objects.requireNonNull(ctx, "context"); Objects.requireNonNull(treeUri, "treeUri");
        Context app = ctx.getApplicationContext();
        this.resolver = (app == null ? ctx : app).getContentResolver();
        this.treeUri = treeUri;
        this.rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri));
        this.readOnly = readOnly;
        this.grantFailureListener = grantFailureListener == null ? () -> {} : grantFailureListener;
    }

    @Override public LanFtpDocument stat(String absolutePath) throws IOException {
        requirePersistedGrant(false);
        String p = canonicalPath(absolutePath); ResolvedDocument d = resolve(p);
        return d == null ? null : metadata(p, d);
    }

    @Override public List<LanFtpDocument> list(String absolutePath) throws IOException {
        requirePersistedGrant(false);
        String path = canonicalPath(absolutePath); ResolvedDocument parent = resolve(path);
        if (parent == null || !parent.isDirectory()) return Collections.emptyList();
        List<LanFtpDocument> children = new ArrayList<>();
        try (Cursor c = resolver.query(childrenUri(parent), PROJECTION, null, null, null)) {
            if (c == null) throw new IOException("Document provider returned no directory cursor");
            int visited = 0;
            while (c.moveToNext()) {
                if (visited++ >= MAX_DIRECTORY_ENTRIES) throw new IOException("Directory entry limit exceeded for " + path);
                ResolvedDocument child = readDocument(c, parent.uri);
                try { children.add(metadata(LanFtpPath.resolve(path, child.displayName), child)); } catch (IllegalArgumentException ignored) {}
            }
        } catch (RuntimeException e) { throw providerFailure("Unable to list SAF directory " + path, e); }
        return children;
    }

    private Uri childrenUri(ResolvedDocument d) { return DocumentsContract.buildChildDocumentsUriUsingTree(d.uri, d.documentId); }

    @Override public boolean createDirectory(String absolutePath) throws IOException {
        requireWritable(); requirePersistedGrant(true);
        String p = canonicalPath(absolutePath);
        if ("/".equals(p) || resolve(p) != null) return false;
        ResolvedDocument parent = resolveWritableParent(p);
        try { return DocumentsContract.createDocument(resolver, parent.uri, DocumentsContract.Document.MIME_TYPE_DIR, LanFtpPath.name(p)) != null; }
        catch (RuntimeException e) { throw providerFailure("Unable to create SAF directory " + p, e); }
    }
    @Override public boolean delete(String absolutePath) throws IOException {
        requireWritable(); requirePersistedGrant(true);
        String p = canonicalPath(absolutePath); if ("/".equals(p)) return false;
        ResolvedDocument d = resolve(p); if (d == null || !d.isRemovable()) return false;
        try { return DocumentsContract.deleteDocument(resolver, d.uri); } catch (RuntimeException e) { throw providerFailure("Unable to delete SAF document " + p, e); }
    }
    @Override public boolean move(String sourcePath, String destinationPath) throws IOException {
        requireWritable(); requirePersistedGrant(true);
        String src = canonicalPath(sourcePath), dst = canonicalPath(destinationPath);
        if ("/".equals(src) || src.equals(dst) || resolve(dst) != null) return false;
        ResolvedDocument sd = resolve(src); if (sd == null || sd.parentUri == null || (sd.isDirectory() && dst.startsWith(src + "/"))) return false;
        ResolvedDocument dp = resolveWritableParent(dst); String dstName = LanFtpPath.name(dst);
        try {
            Uri res = sd.uri;
            if (!sd.parentUri.equals(dp.uri) && (res = DocumentsContract.moveDocument(resolver, sd.uri, sd.parentUri, dp.uri)) == null) return false;
            if (!sd.displayName.equals(dstName)) res = DocumentsContract.renameDocument(resolver, res, dstName);
            return res != null;
        } catch (RuntimeException e) { throw providerFailure("Unable to move SAF document " + src + " to " + dst, e); }
    }
    @Override public boolean setLastModified(String absolutePath, long lastModified) throws IOException { requireWritable(); requirePersistedGrant(true); canonicalPath(absolutePath); return false; }
    @Override public InputStream openInputStream(String absolutePath, long offset) throws IOException {
        requirePersistedGrant(false); if (offset < 0L) throw new IOException("FTP transfer offset cannot be negative");
        String p = canonicalPath(absolutePath); ResolvedDocument d = resolve(p);
        if (d == null || d.isDirectory()) throw new IOException("SAF path is not a file: " + p);
        if (offset > d.size) throw new IOException("FTP restart offset exceeds file size: " + p);
        ParcelFileDescriptor pfd = openDescriptor(d.uri, "r", p);
        try { seekIfRequired(pfd, offset, p, false); return new ParcelFileDescriptor.AutoCloseInputStream(pfd); }
        catch (IOException e) { closeAfterFailure(pfd, e); throw e; }
    }
    @Override public OutputStream openOutputStream(String absolutePath, long offset) throws IOException {
        requireWritable(); requirePersistedGrant(true); if (offset < 0L) throw new IOException("FTP transfer offset cannot be negative");
        String p = canonicalPath(absolutePath); ResolvedDocument d = resolve(p);
        if (d == null) {
            if (offset != 0L) throw new IOException("Cannot resume a missing SAF document: " + p);
            ResolvedDocument parent = resolveWritableParent(p); Uri created;
            try { created = DocumentsContract.createDocument(resolver, parent.uri, "application/octet-stream", LanFtpPath.name(p)); }
            catch (RuntimeException e) { throw providerFailure("Unable to create SAF document " + p, e); }
            if (created == null) throw new IOException("Document provider did not create " + p);
            d = queryDocument(created, parent.uri);
        }
        if (d.isDirectory() || !d.isWritable()) throw new IOException("SAF path is not a writable file: " + p);
        if (offset > d.size) throw new IOException("FTP restart offset exceeds partial file size: " + p);
        ParcelFileDescriptor pfd = openDescriptor(d.uri, offset == 0L ? "rwt" : "rw", p);
        try { seekIfRequired(pfd, offset, p, true); return new ParcelFileDescriptor.AutoCloseOutputStream(pfd); }
        catch (IOException e) { closeAfterFailure(pfd, e); throw e; }
    }
    @Override public boolean supportsRandomAccess() { return randomAccessState.get() != RANDOM_ACCESS_UNSUPPORTED; }

    private ResolvedDocument resolve(String abs) throws IOException {
        ResolvedDocument cur = queryDocument(rootUri, null);
        if ("/".equals(abs)) return cur;
        for (String seg : abs.substring(1).split("/")) { if ((cur = findChild(cur, seg)) == null) return null; }
        return cur;
    }

    private ResolvedDocument findChild(ResolvedDocument parent, String name) throws IOException {
        if (!parent.isDirectory()) return null;
        String target = Normalizer.normalize(name, Normalizer.Form.NFC);
        ResolvedDocument match = null;
        try (Cursor c = resolver.query(childrenUri(parent), PROJECTION, null, null, null)) {
            if (c == null) throw new IOException("Document provider returned no child cursor");
            while (c.moveToNext()) {
                ResolvedDocument child = readDocument(c, parent.uri);
                if (Normalizer.normalize(child.displayName, Normalizer.Form.NFC).equals(target)) {
                    if (match != null) throw new IOException("Document provider returned ambiguous normalized names");
                    match = child;
                }
            }
        } catch (RuntimeException e) { throw providerFailure("Unable to resolve SAF child " + name, e); }
        return match;
    }

    private ResolvedDocument resolveWritableParent(String abs) throws IOException {
        ResolvedDocument p = resolve(LanFtpPath.parent(abs));
        if (p == null || !p.isDirectory() || !p.canCreateChildren()) throw new IOException("SAF parent is not writable: " + abs);
        return p;
    }

    private ResolvedDocument queryDocument(Uri uri, Uri parentUri) throws IOException {
        try (Cursor c = resolver.query(uri, PROJECTION, null, null, null)) {
            if (c == null || !c.moveToFirst()) throw new IOException("Document provider returned no metadata for " + uri);
            return readDocument(c, parentUri);
        } catch (RuntimeException e) { throw providerFailure("Unable to query SAF document " + uri, e); }
    }

    private ResolvedDocument readDocument(Cursor c, Uri parentUri) throws IOException {
        String id = reqStr(c, DocumentsContract.Document.COLUMN_DOCUMENT_ID), name = reqStr(c, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                mime = reqStr(c, DocumentsContract.Document.COLUMN_MIME_TYPE);
        return new ResolvedDocument(DocumentsContract.buildDocumentUriUsingTree(rootUri, id), parentUri, id, name, mime,
                optLong(c, DocumentsContract.Document.COLUMN_SIZE), optLong(c, DocumentsContract.Document.COLUMN_LAST_MODIFIED), optLong(c, DocumentsContract.Document.COLUMN_FLAGS));
    }

    private LanFtpDocument metadata(String path, ResolvedDocument d) {
        return new LanFtpDocument(path, d.isDirectory(), d.isDirectory() ? 0L : d.size, d.lastModified, true,
                !readOnly && (d.isDirectory() ? d.canCreateChildren() : d.isWritable()), !readOnly && !"/".equals(path) && d.isRemovable());
    }

    private ParcelFileDescriptor openDescriptor(Uri uri, String mode, String path) throws IOException {
        try {
            ParcelFileDescriptor pfd = resolver.openFileDescriptor(uri, mode);
            if (pfd == null) throw new IOException("Document provider returned no descriptor for " + path);
            return pfd;
        } catch (RuntimeException e) { throw providerFailure("Unable to open SAF document " + path, e); }
    }

    private void seekIfRequired(ParcelFileDescriptor pfd, long offset, String path, boolean truncate) throws IOException {
        if (offset == 0L) return;
        try {
            if (truncate) Os.ftruncate(pfd.getFileDescriptor(), offset);
            if (Os.lseek(pfd.getFileDescriptor(), offset, OsConstants.SEEK_SET) != offset) {
                throw new IOException("Document provider sought to an unexpected offset for " + path);
            }
            randomAccessState.set(RANDOM_ACCESS_SUPPORTED);
        } catch (ErrnoException e) {
            randomAccessState.set(RANDOM_ACCESS_UNSUPPORTED);
            throw new IOException("Document provider does not support seek at non-zero offset for " + path, e);
        }
    }

    private void requireWritable() throws IOException { if (readOnly) throw new IOException("FTP export is read-only"); }
    private void requirePersistedGrant(boolean requireWrite) throws IOException {
        boolean granted = false;
        try {
            for (UriPermission p : resolver.getPersistedUriPermissions()) {
                if (treeUri.equals(p.getUri()) && p.isReadPermission() && (!requireWrite || p.isWritePermission())) { granted = true; break; }
            }
        } catch (Throwable ignored) {}
        if (granted) return;
        if (grantFailureNotified.compareAndSet(false, true)) { try { grantFailureListener.run(); } catch (Throwable ignored) {} }
        throw new IOException(requireWrite ? "Persisted SAF write permission is unavailable" : "Persisted SAF read permission is unavailable");
    }
    private static String canonicalPath(String p) throws IOException { try { return LanFtpPath.resolve("/", p); } catch (IllegalArgumentException e) { throw new IOException("Unsafe FTP path", e); } }
    private static String reqStr(Cursor c, String col) throws IOException {
        int i = c.getColumnIndex(col); String v = i >= 0 && !c.isNull(i) ? c.getString(i) : null;
        if (v == null || v.isEmpty()) throw new IOException("Document provider omitted " + col); return v;
    }
    private static long optLong(Cursor c, String col) { int i = c.getColumnIndex(col); return i < 0 || c.isNull(i) ? 0L : c.getLong(i); }
    private IOException providerFailure(String msg, RuntimeException cause) {
        if (isProviderUnavailable(cause) && grantFailureNotified.compareAndSet(false, true)) { try { grantFailureListener.run(); } catch (Throwable ignored) {} }
        return new IOException(msg, cause);
    }
    private static boolean isProviderUnavailable(Throwable f) {
        for (Throwable c = f; c != null; c = c.getCause()) {
            String n = c.getClass().getName();
            if (n.contains("DeadObjectException") || n.contains("RemoteException") || c instanceof SecurityException) return true;
        }
        return false;
    }
    private static void closeAfterFailure(ParcelFileDescriptor pfd, IOException f) { try { pfd.close(); } catch (IOException e) { f.addSuppressed(e); } }

    private static final class ResolvedDocument {
        private final Uri uri, parentUri;
        private final String documentId, displayName, mimeType;
        private final long size, lastModified, flags;
        private ResolvedDocument(Uri u, Uri p, String id, String dn, String m, long s, long lm, long f) {
            uri = u; parentUri = p; documentId = id; displayName = dn; mimeType = m; size = s; lastModified = lm; flags = f;
        }
        private boolean isDirectory() { return DocumentsContract.Document.MIME_TYPE_DIR.equals(mimeType); }
        private boolean isWritable() { return (flags & DocumentsContract.Document.FLAG_SUPPORTS_WRITE) != 0L; }
        private boolean canCreateChildren() { return (flags & DocumentsContract.Document.FLAG_DIR_SUPPORTS_CREATE) != 0L; }
        private boolean isRemovable() { return (flags & DocumentsContract.Document.FLAG_SUPPORTS_DELETE) != 0L; }
    }
}
