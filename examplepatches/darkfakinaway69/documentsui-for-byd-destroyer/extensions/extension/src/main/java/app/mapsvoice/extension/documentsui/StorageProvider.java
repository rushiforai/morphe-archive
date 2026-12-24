package app.mapsvoice.extension.documentsui;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ProviderInfo;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.media.MediaScannerConnection;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.provider.DocumentsContract.Root;
import android.provider.DocumentsProvider;
import android.provider.MediaStore;
import android.util.Size;
import android.webkit.MimeTypeMap;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Internal storage, SD cards and USB drives for the app's own screens.
 *
 * The app shows files only through "document providers", and Android opens the system's (com.android.externalstorage)
 * only to its own file picker. An app may always read its own provider, so the patch adds this one and points the app
 * at it. A document's id is "volume:path", like the system's ("primary:Download/a.apk").
 */
public class StorageProvider extends DocumentsProvider {
    /** The names the patch gives the two providers in the manifest. */
    private static final String STORAGE_AUTHORITY = "com.google.android.documentsui.externalstorage";
    private static final String DOWNLOADS_AUTHORITY = "com.google.android.documentsui.downloads";
    private static final String PRIMARY = "primary";
    // Hidden constants of DocumentsContract.Root.
    private static final int FLAG_REMOVABLE_SD = 1 << 18;
    private static final int FLAG_REMOVABLE_USB = 1 << 19;

    private static final int MAX_RECENT = 64;
    private static final int MAX_FOUND = 500;
    private static final long SEARCH_MS = 10_000;

    private static final String[] ROOT_COLUMNS = {
            Root.COLUMN_ROOT_ID, Root.COLUMN_FLAGS, Root.COLUMN_TITLE, Root.COLUMN_DOCUMENT_ID,
            Root.COLUMN_AVAILABLE_BYTES, Root.COLUMN_CAPACITY_BYTES, Root.COLUMN_QUERY_ARGS,
    };
    private static final String[] DOCUMENT_COLUMNS = {
            Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE, Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS, Document.COLUMN_SIZE,
    };
    private static final String SEARCH_ARGS = DocumentsContract.QUERY_ARG_DISPLAY_NAME + "\n"
            + DocumentsContract.QUERY_ARG_FILE_SIZE_OVER + "\n"
            + DocumentsContract.QUERY_ARG_LAST_MODIFIED_AFTER + "\n"
            + DocumentsContract.QUERY_ARG_MIME_TYPES;

    /** A place in the side menu. */
    protected static final class Volume {
        final String id;
        final String title;
        final File folder;
        final int flags;

        Volume(String id, String title, File folder, int flags) {
            this.id = id;
            this.title = title;
            this.folder = folder;
            this.flags = flags;
        }
    }

    private String authority;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    public void attachInfo(Context context, ProviderInfo info) {
        authority = info.authority;
        super.attachInfo(context, info);
    }

    @Override
    public boolean onCreate() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_MEDIA_MOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_EJECT);
        filter.addAction(Intent.ACTION_MEDIA_REMOVED);
        filter.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
        filter.addDataScheme("file");
        getContext().registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                resolver().notifyChange(DocumentsContract.buildRootsUri(authority), null);
            }
        }, filter);
        return true;
    }

    /** Storage access was just given: everything shown so far was empty. */
    static void changed(Context context) {
        for (String authority : new String[]{STORAGE_AUTHORITY, DOWNLOADS_AUTHORITY}) {
            // Android passes a change of the authority on to every list under it.
            context.getContentResolver().notifyChange(Uri.parse("content://" + authority), null);
        }
    }

    // Volumes.

    protected List<Volume> volumes() {
        Map<String, Volume> found = new LinkedHashMap<>();
        StorageManager storage = (StorageManager) getContext().getSystemService(Context.STORAGE_SERVICE);
        for (StorageVolume volume : storage.getStorageVolumes()) {
            String state = volume.getState();
            if (!Environment.MEDIA_MOUNTED.equals(state) && !Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) continue;
            String title = volume.getDescription(getContext());
            if (volume.isPrimary()) {
                found.put(PRIMARY, new Volume(PRIMARY, title, Environment.getExternalStorageDirectory(),
                        Root.FLAG_SUPPORTS_RECENTS));
            } else if (volume.getUuid() != null) {
                add(found, volume.getUuid(), title);
            }
        }
        // Some head units mount a drive without listing it as a volume.
        File[] mounted = new File("/storage").listFiles();
        if (mounted != null) {
            for (File folder : mounted) {
                String name = folder.getName();
                if (name.equals("emulated") || name.equals("self") || found.containsKey(name)) continue;
                if (folder.list() != null) add(found, name, null);
            }
        }
        return new ArrayList<>(found.values());
    }

    private static void add(Map<String, Volume> found, String uuid, String title) {
        boolean usb = isUsb(uuid, title);
        File folder = new File("/storage/" + uuid);
        File raw = new File("/mnt/media_rw/" + uuid);
        if (folder.list() == null && raw.list() != null) folder = raw;
        String name = title != null && !title.trim().isEmpty() ? title : usb ? "USB drive" : "SD card";
        found.put(uuid, new Volume(uuid, name, folder, usb ? FLAG_REMOVABLE_USB : FLAG_REMOVABLE_SD));
    }

    /** USB drives are SCSI disks ("/dev/block/vold/public:8,1"), SD cards are not (179). */
    private static boolean isUsb(String uuid, String title) {
        try (BufferedReader mounts = new BufferedReader(new FileReader("/proc/mounts"))) {
            String line;
            while ((line = mounts.readLine()) != null) {
                String[] part = line.split(" ");
                int id = part[0].lastIndexOf("public:");
                if (part.length < 2 || id < 0 || !part[1].endsWith("/" + uuid)) continue;
                int major = Integer.parseInt(part[0].substring(id + 7).split(",")[0]);
                return major == 8 || (major >= 65 && major <= 71) || (major >= 128 && major <= 135);
            }
        } catch (IOException | NumberFormatException ignored) {
            // Not readable: go by the name.
        }
        return title != null && title.toLowerCase(Locale.ROOT).contains("usb");
    }

    private Volume volume(String id) throws FileNotFoundException {
        for (Volume volume : volumes()) {
            if (volume.id.equals(id)) return volume;
        }
        throw new FileNotFoundException("No storage " + id);
    }

    // Ids and files.

    private static String volumeOf(String documentId) throws FileNotFoundException {
        int colon = documentId.indexOf(':');
        if (colon < 0) throw new FileNotFoundException("Not a document: " + documentId);
        return documentId.substring(0, colon);
    }

    private File file(String documentId) throws FileNotFoundException {
        Volume volume = volume(volumeOf(documentId));
        File file = new File(volume.folder, documentId.substring(volume.id.length() + 1));
        try {
            // "..", or a link, must not lead out of the volume.
            if (!isInside(volume.folder.getCanonicalFile(), file.getCanonicalFile())) {
                throw new FileNotFoundException("Outside of " + volume.id + ": " + documentId);
            }
        } catch (FileNotFoundException error) {
            throw error;
        } catch (IOException error) {
            throw new FileNotFoundException("Not readable: " + documentId);
        }
        return file;
    }

    private File existing(String documentId) throws FileNotFoundException {
        File file = file(documentId);
        if (!file.exists()) throw new FileNotFoundException("Missing: " + documentId);
        return file;
    }

    private static boolean isInside(File folder, File file) {
        String parent = folder.getPath();
        return file.getPath().equals(parent) || file.getPath().startsWith(parent + "/");
    }

    private static String id(Volume volume, File file) {
        String path = file.getPath().substring(volume.folder.getPath().length());
        return volume.id + ":" + (path.startsWith("/") ? path.substring(1) : path);
    }

    private static String child(String parentId, String name) {
        return parentId.endsWith(":") ? parentId + name : parentId + "/" + name;
    }

    /** Null for the volume itself. */
    private static String parent(String documentId) {
        int slash = documentId.lastIndexOf('/');
        int colon = documentId.indexOf(':');
        if (slash > colon) return documentId.substring(0, slash);
        return colon == documentId.length() - 1 ? null : documentId.substring(0, colon + 1);
    }

    private static String mimeType(File file) {
        if (file.isDirectory()) return Document.MIME_TYPE_DIR;
        String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension(file.getName()));
        return type != null ? type : "application/octet-stream";
    }

    private static String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    // Lists.

    @Override
    public Cursor queryRoots(String[] projection) {
        MatrixCursor result = new MatrixCursor(projection != null ? projection : ROOT_COLUMNS);
        for (Volume volume : volumes()) {
            int flags = volume.flags | Root.FLAG_LOCAL_ONLY | Root.FLAG_SUPPORTS_IS_CHILD | Root.FLAG_SUPPORTS_SEARCH;
            if (volume.folder.canWrite()) flags |= Root.FLAG_SUPPORTS_CREATE;
            result.newRow()
                    .add(Root.COLUMN_ROOT_ID, volume.id)
                    .add(Root.COLUMN_FLAGS, flags)
                    .add(Root.COLUMN_TITLE, volume.title)
                    .add(Root.COLUMN_DOCUMENT_ID, volume.id + ":")
                    .add(Root.COLUMN_AVAILABLE_BYTES, volume.folder.getUsableSpace())
                    .add(Root.COLUMN_CAPACITY_BYTES, volume.folder.getTotalSpace())
                    .add(Root.COLUMN_QUERY_ARGS, SEARCH_ARGS);
        }
        result.setNotificationUri(resolver(), DocumentsContract.buildRootsUri(authority));
        return result;
    }

    @Override
    public Cursor queryDocument(String documentId, String[] projection) throws FileNotFoundException {
        MatrixCursor result = documents(projection);
        addRow(result, documentId, existing(documentId));
        return result;
    }

    @Override
    public Cursor queryChildDocuments(String parentId, String[] projection, String sortOrder)
            throws FileNotFoundException {
        MatrixCursor result = documents(projection);
        File[] files = file(parentId).listFiles();
        if (files != null) {
            for (File file : files) addRow(result, child(parentId, file.getName()), file);
        } else {
            Bundle extras = new Bundle();
            extras.putString(DocumentsContract.EXTRA_ERROR, Android10.hasStorage(getContext())
                    ? "Android doesn't let this app read this folder."
                    : "Files needs storage access. Allow it in the app's settings.");
            result.setExtras(extras);
        }
        result.setNotificationUri(resolver(), DocumentsContract.buildChildDocumentsUri(authority, parentId));
        return result;
    }

    @Override
    @SuppressWarnings("deprecation")
    public Cursor queryRecentDocuments(String rootId, String[] projection) throws FileNotFoundException {
        MatrixCursor result = documents(projection);
        if (!Android10.hasStorage(getContext())) return result;
        Volume volume = volume(rootId);
        String path = MediaStore.Files.FileColumns.DATA;
        try (Cursor files = resolver().query(MediaStore.Files.getContentUri("external"), new String[]{path},
                path + " LIKE ? AND " + MediaStore.Files.FileColumns.MIME_TYPE + " IS NOT NULL",
                new String[]{volume.folder.getPath() + "/%"},
                MediaStore.Files.FileColumns.DATE_MODIFIED + " DESC")) {
            while (files != null && files.moveToNext() && result.getCount() < MAX_RECENT) {
                File file = new File(files.getString(0));
                if (file.isFile() && !file.getPath().contains("/.")) addRow(result, id(volume, file), file);
            }
        }
        return result;
    }

    @Override
    public Cursor querySearchDocuments(String rootId, String[] projection, Bundle args) throws FileNotFoundException {
        MatrixCursor result = documents(projection);
        Volume volume = volume(rootId);
        String name = args.getString(DocumentsContract.QUERY_ARG_DISPLAY_NAME);
        String wanted = name == null ? "" : name.toLowerCase(Locale.getDefault());
        long larger = args.getLong(DocumentsContract.QUERY_ARG_FILE_SIZE_OVER, -1);
        long after = args.getLong(DocumentsContract.QUERY_ARG_LAST_MODIFIED_AFTER, -1);
        String[] types = args.getStringArray(DocumentsContract.QUERY_ARG_MIME_TYPES);

        long end = SystemClock.elapsedRealtime() + SEARCH_MS;
        ArrayDeque<File> folders = new ArrayDeque<>();
        folders.add(volume.folder);
        while (!folders.isEmpty() && result.getCount() < MAX_FOUND && SystemClock.elapsedRealtime() < end) {
            File[] files = folders.remove().listFiles();
            if (files == null) continue;
            for (File file : files) {
                if (file.getName().startsWith(".")) continue;
                boolean folder = file.isDirectory();
                if (folder && !isLink(file)) folders.add(file);
                if (!file.getName().toLowerCase(Locale.getDefault()).contains(wanted)) continue;
                if (larger >= 0 && (folder || file.length() <= larger)) continue;
                if (after >= 0 && file.lastModified() <= after) continue;
                if (types != null && types.length > 0 && !matches(types, mimeType(file))) continue;
                if (result.getCount() < MAX_FOUND) addRow(result, id(volume, file), file);
            }
        }
        return result;
    }

    private static boolean isLink(File file) {
        return java.nio.file.Files.isSymbolicLink(file.toPath());
    }

    private static boolean matches(String[] filters, String type) {
        for (String filter : filters) {
            if (filter.equals("*/*") || filter.equals(type)) return true;
            if (filter.endsWith("/*") && type.startsWith(filter.substring(0, filter.length() - 1))) return true;
        }
        return false;
    }

    private static MatrixCursor documents(String[] projection) {
        return new MatrixCursor(projection != null ? projection : DOCUMENT_COLUMNS);
    }

    private void addRow(MatrixCursor result, String documentId, File file) throws FileNotFoundException {
        String type = mimeType(file);
        boolean top = parent(documentId) == null;
        int flags = 0;
        if (file.canWrite()) {
            flags |= file.isDirectory() ? Document.FLAG_DIR_SUPPORTS_CREATE : Document.FLAG_SUPPORTS_WRITE;
            if (!top) flags |= Document.FLAG_SUPPORTS_DELETE | Document.FLAG_SUPPORTS_RENAME | Document.FLAG_SUPPORTS_MOVE;
        }
        if (type.startsWith("image/") || type.startsWith("video/") || type.startsWith("audio/")) {
            flags |= Document.FLAG_SUPPORTS_THUMBNAIL;
        }
        result.newRow()
                .add(Document.COLUMN_DOCUMENT_ID, documentId)
                .add(Document.COLUMN_MIME_TYPE, type)
                .add(Document.COLUMN_DISPLAY_NAME, top ? volume(volumeOf(documentId)).title : file.getName())
                .add(Document.COLUMN_LAST_MODIFIED, file.lastModified() > 0 ? file.lastModified() : null)
                .add(Document.COLUMN_FLAGS, flags)
                .add(Document.COLUMN_SIZE, file.isDirectory() ? null : file.length());
    }

    @Override
    public String getDocumentType(String documentId) throws FileNotFoundException {
        return mimeType(existing(documentId));
    }

    @Override
    public boolean isChildDocument(String parentId, String documentId) {
        try {
            return isInside(file(parentId).getCanonicalFile(), file(documentId).getCanonicalFile());
        } catch (IOException error) {
            return false;
        }
    }

    @Override
    public DocumentsContract.Path findDocumentPath(String parentId, String childId) throws FileNotFoundException {
        existing(childId);
        LinkedList<String> path = new LinkedList<>();
        for (String id = childId; id != null; id = parent(id)) {
            path.addFirst(id);
            if (id.equals(parentId)) break;
        }
        if (parentId != null && !path.getFirst().equals(parentId)) {
            throw new FileNotFoundException(childId + " is not in " + parentId);
        }
        return new DocumentsContract.Path(parentId == null ? volumeOf(childId) : null, path);
    }

    // Opening.

    @Override
    public ParcelFileDescriptor openDocument(String documentId, String mode, CancellationSignal signal)
            throws FileNotFoundException {
        File file = existing(documentId);
        int access = ParcelFileDescriptor.parseMode(mode);
        if (access == ParcelFileDescriptor.MODE_READ_ONLY) return ParcelFileDescriptor.open(file, access);
        try {
            return ParcelFileDescriptor.open(file, access, main, error -> changed(documentId, file));
        } catch (FileNotFoundException error) {
            throw error;
        } catch (IOException error) {
            throw new FileNotFoundException("Can't open " + documentId + ": " + error.getMessage());
        }
    }

    @Override
    public AssetFileDescriptor openDocumentThumbnail(String documentId, Point hint, CancellationSignal signal)
            throws FileNotFoundException {
        File file = existing(documentId);
        String type = mimeType(file);
        Size size = new Size(Math.max(1, hint.x), Math.max(1, hint.y));
        File saved = null;
        try {
            Bitmap picture = type.startsWith("video/") ? ThumbnailUtils.createVideoThumbnail(file, size, signal)
                    : type.startsWith("audio/") ? ThumbnailUtils.createAudioThumbnail(file, size, signal)
                    : ThumbnailUtils.createImageThumbnail(file, size, signal);
            saved = File.createTempFile("thumbnail", null, getContext().getCacheDir());
            try (FileOutputStream out = new FileOutputStream(saved)) {
                picture.compress(picture.hasAlpha() ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, 90, out);
            }
            return new AssetFileDescriptor(ParcelFileDescriptor.open(saved, ParcelFileDescriptor.MODE_READ_ONLY),
                    0, AssetFileDescriptor.UNKNOWN_LENGTH);
        } catch (IOException error) {
            throw new FileNotFoundException("No thumbnail: " + error.getMessage());
        } finally {
            // Stays readable through the open file.
            if (saved != null) saved.delete();
        }
    }

    // Changes.

    @Override
    public String createDocument(String parentId, String mimeType, String displayName) throws FileNotFoundException {
        File folder = existing(parentId);
        String name = safeName(displayName);
        boolean isFolder = Document.MIME_TYPE_DIR.equals(mimeType);
        if (!isFolder) {
            MimeTypeMap types = MimeTypeMap.getSingleton();
            String extension = types.getExtensionFromMimeType(mimeType);
            // "notes" as text/plain becomes "notes.txt"; "notes.txt" stays.
            if (extension != null && !mimeType.equals(types.getMimeTypeFromExtension(extension(name)))) {
                name += "." + extension;
            }
        }
        File file = free(folder, name, isFolder);
        try {
            if (!(isFolder ? file.mkdir() : file.createNewFile())) throw new IOException("refused");
        } catch (IOException error) {
            throw new FileNotFoundException("Can't create " + file.getName() + ": " + error.getMessage());
        }
        String documentId = child(parentId, file.getName());
        changed(documentId, file);
        return documentId;
    }

    @Override
    public String renameDocument(String documentId, String displayName) throws FileNotFoundException {
        String parentId = parent(documentId);
        if (parentId == null) throw new FileNotFoundException("Can't rename a storage");
        File from = existing(documentId);
        String name = safeName(displayName);
        if (name.equals(from.getName())) return null;
        // A change of upper and lower case only is the same file to some drives.
        File to = name.equalsIgnoreCase(from.getName()) ? new File(from.getParentFile(), name)
                : free(from.getParentFile(), name, from.isDirectory());
        if (!from.renameTo(to)) throw new FileNotFoundException("Can't rename to " + name);
        String renamed = child(parentId, to.getName());
        removed(documentId, from);
        changed(renamed, to);
        return renamed;
    }

    @Override
    public String moveDocument(String documentId, String fromParentId, String toParentId)
            throws FileNotFoundException {
        File from = existing(documentId);
        File to = free(existing(toParentId), from.getName(), from.isDirectory());
        // Fails between two storages: the app then copies and deletes instead.
        if (parent(documentId) == null || !from.renameTo(to)) {
            throw new IllegalStateException("Can't move " + documentId + " directly");
        }
        String moved = child(toParentId, to.getName());
        removed(documentId, from);
        changed(moved, to);
        return moved;
    }

    @Override
    public void deleteDocument(String documentId) throws FileNotFoundException {
        if (parent(documentId) == null) throw new FileNotFoundException("Can't delete a storage");
        File file = existing(documentId);
        boolean deleted = delete(file);
        removed(documentId, file);
        if (!deleted) throw new FileNotFoundException("Can't delete " + documentId);
        revokeDocumentPermission(documentId);
    }

    private static boolean delete(File file) {
        // A link is deleted itself, never what it points to.
        File[] files = file.isDirectory() && !isLink(file) ? file.listFiles() : null;
        boolean all = true;
        if (files != null) {
            for (File child : files) all &= delete(child);
        }
        return file.delete() && all;
    }

    private static String safeName(String name) throws FileNotFoundException {
        String safe = name == null ? "" : name.trim().replaceAll("[\\x00-\\x1f\\x7f\"*/:<>?\\\\|]", "_");
        if (safe.isEmpty() || safe.equals(".") || safe.equals("..")) throw new FileNotFoundException("Not a name");
        return safe;
    }

    /** "a.txt", or "a (1).txt" if there is one already. */
    private static File free(File folder, String name, boolean isFolder) {
        int dot = isFolder ? -1 : name.lastIndexOf('.');
        String start = dot > 0 ? name.substring(0, dot) : name;
        String end = dot > 0 ? name.substring(dot) : "";
        File file = new File(folder, name);
        for (int i = 1; file.exists(); i++) file = new File(folder, start + " (" + i + ")" + end);
        return file;
    }

    /** Updates the open lists, and Android's list of photos and music. */
    private void changed(String documentId, File file) {
        notifyParent(documentId);
        MediaScannerConnection.scanFile(getContext(), new String[]{file.getPath()}, null, null);
    }

    /**
     * Scanning a file that is gone takes it off Android's list. (Deleting it from the list instead would also delete
     * the file of that name, and storage ignores upper and lower case: renaming "a" to "A" would lose the file.)
     */
    private void removed(String documentId, File file) {
        changed(documentId, file);
    }

    private void notifyParent(String documentId) {
        String parentId = parent(documentId);
        if (parentId != null) {
            resolver().notifyChange(DocumentsContract.buildChildDocumentsUri(authority, parentId), null);
        }
    }

    private ContentResolver resolver() {
        return getContext().getContentResolver();
    }
}
