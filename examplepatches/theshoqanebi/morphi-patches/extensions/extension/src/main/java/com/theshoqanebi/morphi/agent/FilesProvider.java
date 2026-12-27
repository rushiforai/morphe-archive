package com.theshoqanebi.morphi.agent;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import android.util.Log;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Gives Data Explorer, and nothing else, this app's own directories, so that it
 * can show them in ZArchiver. It lives in the agent's process, which Android
 * starts when it is asked for something, so the app itself does not have to be open.
 *
 * <p>Paths are {@code <directory id>/<path>}. Failures are thrown as {@link
 * IllegalStateException} or {@link FileNotFoundException}, which Android passes
 * on to the caller together with the message.
 */
public final class FilesProvider extends ContentProvider {
    private static final String[] COLUMNS = {"name", "type", "size", "modifiedMs", "isLink"};

    private static volatile boolean used;

    private Settings settings;
    private Directories directories;
    private FileWrites writes;

    /** Whether ZArchiver uses this process, so it must not be ended. */
    static boolean isUsed() {
        return used;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    /** Lists a directory, or describes one item if the selection is "item". */
    @Override
    public Cursor query(
            Uri uri, String[] projection, String selection, String[] arguments, String order) {
        open();
        try {
            Location location = locate(pathOf(uri));
            MatrixCursor result = new MatrixCursor(COLUMNS);
            if ("item".equals(selection)) {
                File item =
                        location.path.isEmpty()
                                ? directories.resolve(location.root, "")
                                : directories.resolveForChange(location.root, location.path);
                addRow(result, location, location.path, item);
                return result;
            }
            File directory = directories.resolve(location.root, location.path);
            if (!OsConstants.S_ISDIR(Os.stat(directory.getPath()).st_mode)) {
                throw new Refused("This is not a directory");
            }
            String[] names = directory.list();
            if (names == null) throw new Refused("Cannot open this directory");
            for (String name : names) {
                File item = new File(directory, name);
                if (!Directories.isSafeName(name) || directories.isOwn(item)) continue;
                if (writes.isTemporary(item)) continue;
                try {
                    String prefix = location.path.isEmpty() ? "" : location.path + "/";
                    addRow(result, location, prefix + name, item);
                } catch (ErrnoException e) {
                    // Deleted meanwhile.
                }
            }
            return result;
        } catch (Refused | ErrnoException | IOException e) {
            throw new IllegalStateException(Refused.describe(e));
        }
    }

    private void addRow(MatrixCursor result, Location location, String path, File item)
            throws ErrnoException {
        StructStat stat = Os.lstat(item.getPath());
        boolean link = OsConstants.S_ISLNK(stat.st_mode);
        if (link) {
            try {
                stat = Os.stat(directories.resolve(location.root, path).getPath());
            } catch (Refused | IOException | ErrnoException e) {
                // Leads outside or nowhere. It is shown as what it is.
            }
        }
        boolean regular = OsConstants.S_ISREG(stat.st_mode);
        String type =
                regular ? "file" : OsConstants.S_ISDIR(stat.st_mode) ? "directory" : "other";
        result.addRow(
                new Object[] {
                    item.getName(),
                    type,
                    regular ? stat.st_size : 0,
                    Directories.millis(stat),
                    link ? 1 : 0
                });
    }

    @Override
    public Bundle call(String method, String path, Bundle extras) {
        open();
        Bundle result = new Bundle();
        try {
            if (method.equals("describe")) {
                result.putBoolean("writable", settings.writable);
                result.putStringArrayList(
                        "directories", new ArrayList<>(directories.labels().keySet()));
                return result;
            }
            requireWritable();
            Location location = locate(path == null ? "" : path);
            File item = directories.resolveForChange(location.root, location.path);
            switch (method) {
                case "createDirectory":
                    Os.mkdir(item.getPath(), 0700);
                    break;
                case "delete":
                    if (!writes.wasJustDiscarded(item)) directories.delete(item);
                    break;
                case "rename":
                    String destination = extras == null ? null : extras.getString("destination");
                    Location target = locate(destination == null ? "" : destination);
                    if (!target.root.equals(location.root)) {
                        throw new Refused("Cannot move between these directories");
                    }
                    rename(item, directories.resolveForChange(target.root, target.path));
                    break;
                case "finishWrite":
                    writes.finish(item);
                    break;
                default:
                    throw new Refused("This agent does not support that operation");
            }
            return result;
        } catch (Refused | ErrnoException | IOException e) {
            throw new IllegalStateException(Refused.describe(e));
        }
    }

    private void rename(File from, File to) throws Refused, ErrnoException {
        StructStat stat = Os.lstat(from.getPath());
        try {
            Os.lstat(to.getPath());
        } catch (ErrnoException e) {
            if (e.errno != OsConstants.ENOENT) throw e;
            Os.rename(from.getPath(), to.getPath());
            if (OsConstants.S_ISREG(stat.st_mode)) writes.wasRenamed(from, stat.st_mode & 0777);
            return;
        }
        throw new Refused("An item with this name exists");
    }

    /**
     * Mode "r" reads. Mode "w" writes a new version, which replaces the file when
     * it is complete; the query parameter "size" tells its length if it is known.
     */
    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        open();
        try {
            Location location = locate(pathOf(uri));
            if (mode.equals("r")) {
                // Opening a pipe would block for ever, so the type is checked first.
                File file = directories.resolve(location.root, location.path);
                Directories.requireRegular(Os.stat(file.getPath()));
                return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            }
            if (!mode.equals("w")) throw new Refused("This agent does not support that operation");
            requireWritable();
            String size = uri.getQueryParameter("size");
            return writes.open(
                    directories.resolveForChange(location.root, location.path),
                    size == null ? FileWrites.UNKNOWN_SIZE : Long.parseLong(size));
        } catch (Refused | ErrnoException | IOException | NumberFormatException e) {
            throw new FileNotFoundException(Refused.describe(e));
        }
    }

    /** Every request starts here: only Data Explorer may go on. */
    private synchronized void open() {
        Context context = getContext();
        String caller = getCallingPackage();
        try {
            if (settings == null) settings = Settings.read(context);
            if (Build.VERSION.SDK_INT < 29 || !settings.isExplorer(context, caller)) {
                Log.w(AgentProvider.TAG, "Refused to show files to " + caller);
                throw new SecurityException("This app does not accept your build of Data Explorer");
            }
        } catch (PackageManager.NameNotFoundException e) {
            throw new SecurityException("The agent is incomplete");
        }
        if (directories == null) {
            directories = new Directories(context);
            writes = new FileWrites();
        }
        used = true;
    }

    private void requireWritable() throws Refused {
        if (!settings.writable) throw new Refused("This agent was added as read-only");
    }

    private static final class Location {
        final File root;
        final String path;

        Location(File root, String path) {
            this.root = root;
            this.path = path;
        }
    }

    private Location locate(String fullPath) throws Refused {
        int slash = fullPath.indexOf('/');
        return slash < 0
                ? new Location(directories.root(fullPath), "")
                : new Location(
                        directories.root(fullPath.substring(0, slash)),
                        fullPath.substring(slash + 1));
    }

    private static String pathOf(Uri uri) {
        String path = uri.getPath();
        if (path == null || path.isEmpty()) return "";
        return path.substring(1);
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] arguments) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] arguments) {
        throw new UnsupportedOperationException();
    }
}
