package com.theshoqanebi.morphi.agent;

import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import android.util.Base64;
import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Answers Data Explorer's file requests for this app's own directories. */
final class FileServer {
    private static final int MAX_CHUNK = 256 * 1024;
    private static final int MAX_ENTRIES = 2000;

    /** Data Explorer recognises this exact text. */
    private static final String CONFLICT =
            "The file was changed by something else since you opened it";

    private final boolean writable;
    private final Directories directories;

    /** Null inside the app itself, which cannot stop itself and still answer. */
    private final AppStopper stopper;

    FileServer(Directories directories, boolean writable, AppStopper stopper) {
        this.stopper = stopper;
        this.writable = writable;
        this.directories = directories;
    }

    JSONArray describeRoots() throws JSONException {
        JSONArray result = new JSONArray();
        for (Map.Entry<String, String> root : directories.labels().entrySet()) {
            result.put(new JSONObject().put("id", root.getKey()).put("label", root.getValue()));
        }
        return result;
    }

    JSONObject answer(JSONObject request) throws JSONException {
        JSONObject result = new JSONObject().put("requestId", request.getString("id"));
        try {
            if (request.getString("type").equals("stopApp")) {
                requireWritable();
                stopApp();
                return result.put("done", true);
            }
            File root = directories.root(request.getString("root"));
            String path = request.optString("path", "");
            switch (request.getString("type")) {
                case "list":
                    return result.put("listing", list(root, path));
                case "read":
                    return result.put("chunk", read(root, path, request));
                case "append":
                    requireWritable();
                    append(root, path, request);
                    return result.put("done", true);
                case "move":
                    requireWritable();
                    move(root, path, request);
                    return result.put("done", true);
                case "createDirectory":
                    requireWritable();
                    Os.mkdir(directories.resolveForChange(root, path).getPath(), 0700);
                    return result.put("done", true);
                case "delete":
                    requireWritable();
                    directories.delete(directories.resolveForChange(root, path));
                    return result.put("done", true);
                default:
                    throw new Refused("This agent does not support that operation");
            }
        } catch (Refused | ErrnoException | IOException | IllegalArgumentException e) {
            return result.put("error", Refused.describe(e));
        }
    }

    private void stopApp() throws Refused {
        if (stopper == null) {
            throw new Refused("Connect without opening the app first");
        }
        try {
            if (stopper.stop()) return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        throw new Refused("The app is still running or was started again");
    }

    private void requireWritable() throws Refused {
        if (!writable) throw new Refused("This agent was added as read-only");
    }

    private JSONObject list(File root, String path)
            throws Refused, IOException, ErrnoException, JSONException {
        File directory = directories.resolve(root, path);
        if (!OsConstants.S_ISDIR(Os.stat(directory.getPath()).st_mode)) {
            throw new Refused("This is not a directory");
        }
        String[] names = directory.list();
        if (names == null) throw new Refused("Cannot open this directory");
        JSONArray entries = new JSONArray();
        boolean truncated = false;
        for (String name : names) {
            File item = new File(directory, name);
            if (!Directories.isSafeName(name) || directories.isOwn(item)) continue;
            if (entries.length() == MAX_ENTRIES) {
                truncated = true;
                break;
            }
            StructStat stat;
            try {
                stat = Os.lstat(item.getPath());
            } catch (ErrnoException e) {
                continue; // Deleted meanwhile.
            }
            boolean regular = OsConstants.S_ISREG(stat.st_mode);
            entries.put(
                    new JSONObject()
                            .put("name", name)
                            .put(
                                    "type",
                                    regular
                                            ? "file"
                                            : OsConstants.S_ISDIR(stat.st_mode)
                                                    ? "directory"
                                                    : OsConstants.S_ISLNK(stat.st_mode)
                                                            ? "symlink"
                                                            : "other")
                            .put("size", regular ? stat.st_size : 0)
                            .put("modifiedMs", Directories.millis(stat)));
        }
        return new JSONObject().put("entries", entries).put("truncated", truncated);
    }

    private JSONObject read(File root, String path, JSONObject request)
            throws Refused, IOException, ErrnoException, JSONException {
        long offset = request.getLong("offset");
        int length = request.getInt("length");
        if (offset < 0 || length < 0 || length > MAX_CHUNK) throw new Refused("Invalid range");
        // Opening a pipe would block for ever, so the type is checked first.
        File file = directories.resolve(root, path);
        Directories.requireRegular(Os.stat(file.getPath()));
        FileDescriptor descriptor =
                Os.open(file.getPath(), OsConstants.O_RDONLY | OsConstants.O_NOFOLLOW, 0);
        try {
            StructStat stat = Os.fstat(descriptor);
            Directories.requireRegular(stat);
            if (stat.st_size > request.getLong("maxFileBytes")) {
                throw new Refused("The file is larger than the size limit");
            }
            byte[] buffer = new byte[(int) Math.max(0, Math.min(length, stat.st_size - offset))];
            int done = 0;
            while (done < buffer.length) {
                int n = Os.pread(descriptor, buffer, done, buffer.length - done, offset + done);
                if (n <= 0) break;
                done += n;
            }
            return new JSONObject()
                    .put("offset", offset)
                    .put("size", stat.st_size)
                    .put("modifiedMs", Directories.millis(stat))
                    .put("data", Base64.encodeToString(buffer, 0, done, Base64.NO_WRAP))
                    .put("eof", offset + done >= stat.st_size);
        } finally {
            Os.close(descriptor);
        }
    }

    private void append(File root, String path, JSONObject request)
            throws Refused, IOException, ErrnoException, JSONException {
        long offset = request.getLong("offset");
        byte[] data = Base64.decode(request.getString("data"), Base64.DEFAULT);
        int flags = OsConstants.O_WRONLY | OsConstants.O_APPEND | OsConstants.O_NOFOLLOW;
        // A new file must not exist yet, so this can never overwrite one.
        if (offset == 0) flags |= OsConstants.O_CREAT | OsConstants.O_EXCL;
        FileDescriptor descriptor =
                Os.open(directories.resolveForChange(root, path).getPath(), flags, 0600);
        try {
            StructStat stat = Os.fstat(descriptor);
            Directories.requireRegular(stat);
            if (stat.st_size != offset) throw new Refused("The upload is out of order");
            for (int done = 0; done < data.length; ) {
                done += Os.write(descriptor, data, done, data.length - done);
            }
            Os.fsync(descriptor);
        } finally {
            Os.close(descriptor);
        }
    }

    private void move(File root, String path, JSONObject request)
            throws Refused, IOException, ErrnoException, JSONException {
        File from = directories.resolveForChange(root, path);
        File to = directories.resolveForChange(root, request.getString("destination"));
        StructStat source = Os.lstat(from.getPath());
        StructStat target = null;
        try {
            target = Os.lstat(to.getPath());
        } catch (ErrnoException e) {
            if (e.errno != OsConstants.ENOENT) throw e;
        }
        JSONObject expected = request.optJSONObject("expected");
        if (expected != null
                && (target == null
                        || !OsConstants.S_ISREG(target.st_mode)
                        || target.st_size != expected.getLong("size")
                        || Directories.millis(target) != expected.getLong("modifiedMs"))) {
            throw new Refused(CONFLICT);
        }
        if (target != null) {
            if (!request.optBoolean("overwrite")) {
                throw new Refused("An item with this name exists");
            }
            if (!OsConstants.S_ISREG(target.st_mode) || !OsConstants.S_ISREG(source.st_mode)) {
                throw new Refused("Only a file can replace a file");
            }
            // The app may depend on the permissions its own file had.
            Os.chmod(from.getPath(), target.st_mode & 0777);
        }
        Os.rename(from.getPath(), to.getPath());
    }
}
