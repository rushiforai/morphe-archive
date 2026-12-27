package com.theshoqanebi.morphi.agent;

import android.content.Context;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * This app's own directories and the rules for paths in them. Links are
 * resolved first and the real path has to stay inside the requested root.
 */
final class Directories {
    private static final int MAX_PATH = 1024;
    private static final int MAX_DEPTH = 256;

    private final Map<String, File> roots = new LinkedHashMap<>();
    private final Map<String, String> labels = new LinkedHashMap<>();

    /** Holds the agent's secret, so it is never shown or changed. */
    private final File ownDirectory;

    Directories(Context context) {
        this.ownDirectory = ownDirectory(context);
        addRoot("data", "Private data", context.getDataDir());
        File external = null;
        try {
            external = context.getExternalFilesDir(null);
        } catch (RuntimeException e) {
            // No shared storage on this device or profile.
        }
        if (external != null) addRoot("external", "External app files", external.getParentFile());
        addRoot(
                "device_protected",
                "Device-protected data",
                context.createDeviceProtectedStorageContext().getDataDir());
    }

    static File ownDirectory(Context context) {
        return new File(context.getNoBackupFilesDir(), "morphi-agent");
    }

    private void addRoot(String id, String label, File directory) {
        if (directory == null || roots.containsValue(directory)) return;
        roots.put(id, directory);
        labels.put(id, label);
    }

    /** Ids and names of the directories this app has. */
    Map<String, String> labels() {
        return Collections.unmodifiableMap(labels);
    }

    File root(String id) throws Refused {
        File root = roots.get(id);
        if (root == null) throw new Refused("Unknown directory");
        return root;
    }

    File resolve(File root, String path) throws Refused, IOException {
        checkPath(path);
        File base = root.getCanonicalFile();
        if (path.isEmpty()) return base;
        File real = new File(base, path).getCanonicalFile();
        if (!real.getPath().startsWith(base.getPath() + "/")) {
            throw new Refused("This item is outside the directory");
        }
        if (isOwn(real)) throw new Refused("The agent needs this item");
        return real;
    }

    /** Resolves only the parent, so a change applies to a link itself. */
    File resolveForChange(File root, String path) throws Refused, IOException {
        checkPath(path);
        if (path.isEmpty()) throw new Refused("The top directory cannot be changed");
        int slash = path.lastIndexOf('/');
        File parent = resolve(root, slash < 0 ? "" : path.substring(0, slash));
        File item = new File(parent, path.substring(slash + 1));
        if (isOwn(item)) throw new Refused("The agent needs this item");
        return item;
    }

    boolean isOwn(File item) {
        try {
            String own = ownDirectory.getCanonicalPath();
            String path = new File(item.getParentFile().getCanonicalFile(), item.getName()).getPath();
            return path.equals(own) || path.startsWith(own + "/");
        } catch (IOException e) {
            return true;
        }
    }

    private static void checkPath(String path) throws Refused {
        if (path.isEmpty()) return;
        if (path.length() > MAX_PATH) throw new Refused("Path is too long");
        for (String segment : path.split("/", -1)) {
            if (!isSafeName(segment)) throw new Refused("Path contains an unsafe segment");
        }
    }

    static boolean isSafeName(String name) {
        if (name.isEmpty() || name.length() > 255 || name.equals(".") || name.equals("..")) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c < 0x20 || c == 0x7f || c == '/') return false;
        }
        return true;
    }

    static void requireRegular(StructStat stat) throws Refused {
        if (!OsConstants.S_ISREG(stat.st_mode)) throw new Refused("This is not a regular file");
    }

    static long millis(StructStat stat) {
        return Math.max(0, stat.st_mtim.tv_sec * 1000 + stat.st_mtim.tv_nsec / 1000000);
    }

    void delete(File item) throws Refused, ErrnoException {
        delete(item, 0);
    }

    private void delete(File item, int depth) throws Refused, ErrnoException {
        if (depth > MAX_DEPTH) throw new Refused("Folders are nested too deeply");
        if (isOwn(item)) throw new Refused("The agent needs this item");
        // lstat: a link is removed, never followed.
        if (OsConstants.S_ISDIR(Os.lstat(item.getPath()).st_mode)) {
            String[] children = item.list();
            if (children != null) {
                for (String child : children) delete(new File(item, child), depth + 1);
            }
        }
        Os.remove(item.getPath());
    }
}
