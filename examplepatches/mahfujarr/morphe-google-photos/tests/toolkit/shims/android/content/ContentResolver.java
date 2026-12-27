package android.content;

import android.net.Uri;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ContentResolver {
    public static final class PublishedEntry {
        public final String uri;
        public final String displayName;
        public final String mimeType;
        public final String relativePath;
        public volatile int isPending;
        public volatile long dateTaken;
        public volatile long dateAdded;
        public volatile long dateModified;
        public volatile boolean deleted;
        public volatile byte[] bytes = new byte[0];

        PublishedEntry(String uri, String displayName, String mimeType, String relativePath, int isPending,
                       long dateTaken, long dateAdded, long dateModified) {
            this.uri = uri;
            this.displayName = displayName;
            this.mimeType = mimeType;
            this.relativePath = relativePath;
            this.isPending = isPending;
            this.dateTaken = dateTaken;
            this.dateAdded = dateAdded;
            this.dateModified = dateModified;
        }
    }

    private final AtomicInteger seq = new AtomicInteger(1);
    public final Map<String, PublishedEntry> entries = new ConcurrentHashMap<>();
    public volatile boolean failNextInsert = false;
    public volatile boolean rejectDuplicateDisplayName = false;
    public volatile boolean failNextCommit = false;
    public volatile int failCommitCount = 0;
    public volatile long writeDelayMsPerChunk = 0L;
    public volatile IOException writeException = null;

    public Uri insert(Uri url, ContentValues values) {
        if (failNextInsert) {
            failNextInsert = false;
            return null;
        }
        String name = values.getAsString("_display_name");
        String relPath = values.getAsString("relative_path");
        if (rejectDuplicateDisplayName && name != null) {
            for (PublishedEntry existing : entries.values()) {
                if (!existing.deleted
                        && name.equals(existing.displayName)
                        && java.util.Objects.equals(relPath, existing.relativePath)) {
                    return null;
                }
            }
        }
        String uri = url.toString() + "/" + seq.getAndIncrement();
        String mime = values.getAsString("mime_type");
        Integer pending = values.getAsInteger("is_pending");
        Long dt = values.getAsLong("datetaken");
        Long da = values.getAsLong("date_added");
        Long dm = values.getAsLong("date_modified");
        entries.put(uri, new PublishedEntry(
                uri, name, mime, relPath, pending != null ? pending : 0,
                dt != null ? dt : 0L, da != null ? da : 0L, dm != null ? dm : 0L));
        return Uri.parse(uri);
    }

    public OutputStream openOutputStream(Uri uri) {
        PublishedEntry e = entries.get(uri.toString());
        if (e == null) return null;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        return new FilterOutputStream(baos) {
            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                if (writeException != null) {
                    IOException ex = writeException;
                    writeException = null;
                    throw ex;
                }
                if (writeDelayMsPerChunk > 0L) {
                    try { Thread.sleep(writeDelayMsPerChunk); } catch (InterruptedException ignored) {}
                }
                baos.write(b, off, len);
            }

            @Override
            public void write(int b) throws IOException {
                if (writeException != null) {
                    IOException ex = writeException;
                    writeException = null;
                    throw ex;
                }
                if (writeDelayMsPerChunk > 0L) {
                    try { Thread.sleep(writeDelayMsPerChunk); } catch (InterruptedException ignored) {}
                }
                baos.write(b);
            }

            @Override
            public void close() throws IOException {
                e.bytes = baos.toByteArray();
                super.close();
            }
        };
    }

    public int update(Uri uri, ContentValues values, String where, String[] selectionArgs) {
        if (failNextCommit) {
            failNextCommit = false;
            return 0;
        }
        if (failCommitCount > 0) {
            failCommitCount--;
            return 0;
        }
        PublishedEntry e = entries.get(uri.toString());
        if (e == null) return 0;
        Integer p = values.getAsInteger("is_pending");
        if (p != null) e.isPending = p;
        return 1;
    }

    public int delete(Uri uri, String where, String[] selectionArgs) {
        PublishedEntry e = entries.get(uri.toString());
        if (e != null) {
            e.deleted = true;
            return 1;
        }
        return 0;
    }

    public final Map<String, byte[]> mockReadableUris = new ConcurrentHashMap<>();

    public InputStream openInputStream(Uri uri) {
        if (uri == null) return null;
        byte[] data = mockReadableUris.get(uri.toString());
        return data != null ? new ByteArrayInputStream(data) : null;
    }

    public java.util.List<UriPermission> getPersistedUriPermissions() {
        return java.util.Collections.emptyList();
    }

    public void releasePersistableUriPermission(Uri uri, int modeFlags) {}
}
