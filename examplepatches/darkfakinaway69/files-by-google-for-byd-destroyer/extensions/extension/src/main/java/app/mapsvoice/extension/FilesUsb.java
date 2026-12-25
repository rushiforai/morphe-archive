package app.mapsvoice.extension;

import android.content.Context;
import android.os.Process;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

/**
 * Files by Google, "USB drives" patch: writes to Android's log what Files' USB drive lookup found, and every storage
 * volume Android reports (with the hidden details Files itself uses: disk type, state, user). The "Patch log" patch
 * records it, so a drive that doesn't show can be checked. Each different result is written once.
 */
@SuppressWarnings("unused")
public final class FilesUsb {
    private static final String TAG = "FilesUsb";
    private static String last;
    private static int reports;

    private FilesUsb() {
    }

    /** Injection point: right after Files' USB drive lookup, with its result (an Optional). */
    public static void report(Object result) {
        try {
            String found = describe(result, 0);
            synchronized (FilesUsb.class) {
                if (found.equals(last) || reports >= 20) return;
                last = found;
                reports++;
            }
            Log.i(TAG, "USB drive lookup found: " + found + " (Android user " + Process.myUserHandle() + ")");
            Context context = context();
            if (context == null) return;
            StorageManager storage = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            if (storage == null) return;
            for (StorageVolume volume : storage.getStorageVolumes()) {
                Log.i(TAG, "volume: " + volume.getDescription(context) + ", uuid " + volume.getUuid() + ", "
                        + volume.getState() + ", removable " + volume.isRemovable() + ", primary " + volume.isPrimary()
                        + ", path " + call(volume, "getPath"));
            }
            try {
                List<?> volumes = (List<?>) StorageManager.class.getMethod("getVolumes").invoke(storage);
                if (volumes != null) {
                    for (Object info : volumes) {
                        Log.i(TAG, "volume info: " + oneLine(info));
                        Object disk = field(info, "disk");
                        if (disk != null) Log.i(TAG, "  disk: " + oneLine(disk));
                    }
                }
            } catch (Throwable error) {
                Log.i(TAG, "hidden volume list not available: " + error);
            }
        } catch (Throwable error) {
            Log.w(TAG, "report failed", error);
        }
    }

    /**
     * Injection point: Files' own USB drive lookup found nothing. Files only counts a drive as USB when Android's
     * hidden disk details say so (and gives up if reading them fails); some head units mount a USB stick without
     * that flag. Like other file managers, this looks at the system's mounts instead: a mounted public volume on a
     * SCSI disk (block major 8, "public:8,N") is a USB drive.
     *
     * @return {fsUuid, path} of the drive, or null.
     */
    public static String[] usbVolume() {
        try {
            String[] found = fromMounts();
            if (found == null) found = fromStorageVolumes();
            Log.i(TAG, "fallback USB drive lookup found: "
                    + (found == null ? "nothing" : found[0] + " at " + found[1]));
            return found;
        } catch (Throwable error) {
            Log.w(TAG, "fallback USB drive lookup failed", error);
            return null;
        }
    }

    private static boolean devicesLogged;

    /**
     * Injection point: the start of Files' "is a USB drive plugged in?" check (1.13458: quz.az(Context)), which gates
     * the "USB storage" entry. Files looks in Android's USB device list for a mass storage device with a product
     * name; on head units the drive is often behind the car's own USB hub, or listed without a name, so Files hides a
     * drive it has already found. While a USB drive is mounted this returns its name (its label, such as the one
     * Android's settings show), and Files shows it; otherwise null, and Files' own check runs.
     */
    public static String usbDriveName(Context context) {
        try {
            if (!devicesLogged) {
                devicesLogged = true;
                logUsbDevices(context);
            }
            String[] drive = fromMounts();
            if (drive == null) drive = fromStorageVolumes();
            if (drive == null) return null;
            String name = null;
            Context c = context != null ? context : context();
            StorageManager storage = c == null ? null
                    : (StorageManager) c.getSystemService(Context.STORAGE_SERVICE);
            if (storage != null) {
                for (StorageVolume volume : storage.getStorageVolumes()) {
                    if (drive[0].equalsIgnoreCase(String.valueOf(volume.getUuid()))) {
                        name = volume.getDescription(c);
                        break;
                    }
                }
            }
            if (name == null || name.trim().isEmpty()) name = "USB drive";
            Log.i(TAG, "USB storage entry: " + name + " (" + drive[0] + ")");
            return name;
        } catch (Throwable error) {
            Log.w(TAG, "USB drive name failed", error);
            return null;
        }
    }

    /** What Android's USB device list shows Files (once): the check Files itself uses. */
    private static void logUsbDevices(Context context) {
        try {
            android.hardware.usb.UsbManager usb = context == null ? null
                    : (android.hardware.usb.UsbManager) context.getSystemService(Context.USB_SERVICE);
            if (usb == null) {
                Log.i(TAG, "USB devices: no USB service");
                return;
            }
            java.util.Map<String, android.hardware.usb.UsbDevice> devices = usb.getDeviceList();
            Log.i(TAG, "USB devices: " + (devices == null ? "none" : devices.size()));
            if (devices == null) return;
            for (android.hardware.usb.UsbDevice device : devices.values()) {
                StringBuilder classes = new StringBuilder();
                for (int i = 0; i < device.getInterfaceCount(); i++) {
                    if (i > 0) classes.append(',');
                    classes.append(device.getInterface(i).getInterfaceClass());
                }
                Log.i(TAG, "  " + device.getDeviceName() + " product " + device.getProductName()
                        + ", class " + device.getDeviceClass() + ", interface classes " + classes
                        + " (8 = mass storage)");
            }
        } catch (Throwable error) {
            Log.i(TAG, "USB devices not readable: " + error);
        }
    }

    /** SCSI disk block majors (sd*): USB mass storage. 179 is an SD card (mmc). */
    private static boolean usbMajor(int major) {
        return major == 8 || (major >= 65 && major <= 71) || (major >= 128 && major <= 135);
    }

    /** "/dev/block/vold/public:8,1 /mnt/media_rw/1234-ABCD vfat ..." */
    private static String[] fromMounts() {
        java.io.BufferedReader in = null;
        try {
            in = new java.io.BufferedReader(new java.io.FileReader("/proc/mounts"));
            String line;
            while ((line = in.readLine()) != null) {
                String[] part = line.trim().split("\\s+");
                if (part.length < 2 || !part[0].startsWith("/dev/block/vold/public:")) continue;
                String id = part[0].substring("/dev/block/vold/public:".length());
                int comma = id.indexOf(',');
                int major;
                try {
                    major = Integer.parseInt(comma < 0 ? id : id.substring(0, comma));
                } catch (NumberFormatException ignored) {
                    continue;
                }
                String mount = part[1];
                String uuid = mount.substring(mount.lastIndexOf('/') + 1);
                Log.i(TAG, "mount: public:" + id + " at " + mount + (usbMajor(major) ? " (USB disk)" : ""));
                if (usbMajor(major) && !uuid.isEmpty()) return new String[] { uuid, folder(uuid) };
            }
        } catch (Throwable error) {
            Log.i(TAG, "mounts not readable: " + error);
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Android's public volume list: a mounted removable drive whose id (if readable) isn't an SD card. */
    private static String[] fromStorageVolumes() {
        Context context = context();
        if (context == null) return null;
        StorageManager storage = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
        if (storage == null) return null;
        for (StorageVolume volume : storage.getStorageVolumes()) {
            String uuid = volume.getUuid();
            if (volume.isPrimary() || !volume.isRemovable() || uuid == null
                    || !"mounted".equals(volume.getState())) continue;
            Object id = call(volume, "getId");   // "public:8,1"; hidden, "?" if blocked
            if (id instanceof String && ((String) id).startsWith("public:")) {
                String rest = ((String) id).substring("public:".length());
                int comma = rest.indexOf(',');
                try {
                    if (!usbMajor(Integer.parseInt(comma < 0 ? rest : rest.substring(0, comma)))) continue;
                } catch (NumberFormatException ignored) {
                    // Unknown form: keep it.
                }
            }
            return new String[] { uuid, folder(uuid) };
        }
        return null;
    }

    /**
     * The drive's folder: /storage/..., where Android shows drives to apps; the raw mount only if just that one can be
     * read. The same answer while the drive is still getting ready (neither can be read yet), because Files keeps it.
     */
    private static String folder(String uuid) {
        String shown = "/storage/" + uuid;
        String raw = "/mnt/media_rw/" + uuid;
        return !readable(shown) && readable(raw) ? raw : shown;
    }

    /**
     * Injection point: Files has just written [file] (a copy, a move or an extracted file; for a move, before it deletes
     * the original), [size] bytes. On a removable drive the data may still only be in Android's memory: a drive that is
     * unplugged then (or loses power with the car) keeps an empty file. So it is written out now, and its size checked;
     * Files gets a failure otherwise.
     */
    public static void written(java.io.File file, long size) {
        if (file == null || !onDrive(file.getPath())) return;
        long start = android.os.SystemClock.elapsedRealtime();
        java.io.IOException problem = null;
        try (java.io.RandomAccessFile open = new java.io.RandomAccessFile(file, "rw")) {
            try {
                android.system.Os.fsync(open.getFD());
            } catch (android.system.ErrnoException error) {
                // Not every file system can do it; any other error means the data didn't get there.
                if (error.errno != android.system.OsConstants.EINVAL && error.errno != android.system.OsConstants.ENOSYS) {
                    problem = new java.io.IOException("not written to the drive: " + file, error);
                }
            }
            if (problem == null && open.length() != size) {
                problem = new java.io.IOException("only " + open.length() + " of " + size + " bytes on the drive: " + file);
            }
        } catch (java.io.IOException error) {
            if (problem == null) problem = new java.io.IOException("could not check on the drive: " + file, error);
        }
        if (problem != null) FilesUsb.<RuntimeException>raise(problem);
        Log.i(TAG, "written to the drive: " + file.getName() + ", " + size + " bytes, "
                + (android.os.SystemClock.elapsedRealtime() - start) + " ms");
    }

    private static boolean onDrive(String path) {
        return path.startsWith("/mnt/media_rw/")
                || path.startsWith("/storage/") && !path.startsWith("/storage/emulated") && !path.startsWith("/storage/self");
    }

    /** Files' copying catches an IOException, and reports the file as failed. */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void raise(Throwable error) throws T {
        throw (T) error;
    }

    /** Injection point: a failed file operation, with Files' own code for it (1: "Error unknown"). Logs the reason. */
    public static void failed(Throwable error, int code) {
        try {
            StringBuilder text = new StringBuilder();
            Throwable cause = error;
            for (int i = 0; cause != null && i < 5; i++, cause = cause.getCause()) {
                if (i > 0) text.append(" <- ");
                text.append(cause.getClass().getSimpleName()).append(": ").append(cause.getMessage());
            }
            Log.w(TAG, "file operation failed (" + code + "): " + text, error);
        } catch (Throwable ignored) {
        }
    }

    public static void failed(Throwable error) {
        failed(error, 1);
    }

    /** How long a drive that was just plugged in gets to become readable. */
    private static final long READY_MS = 4_000;
    private static String waitedFor;

    /**
     * Whether the drive's folder can be read. A drive is listed as mounted a moment before apps can read it, so the
     * first time it is waited for (not on the main thread, and once per drive until it is unplugged).
     */
    private static synchronized boolean ready(String uuid, String path) {
        if (readable(path)) {
            waitedFor = uuid;
            return true;
        }
        if (uuid.equals(waitedFor) || android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return false;
        Context context = context();
        if (context == null || context.checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") != 0) return false;
        waitedFor = uuid;
        long start = android.os.SystemClock.elapsedRealtime();
        try {
            while (android.os.SystemClock.elapsedRealtime() - start < READY_MS) {
                Thread.sleep(200);
                if (readable(path)) {
                    Log.i(TAG, uuid + " readable after " + (android.os.SystemClock.elapsedRealtime() - start) + " ms");
                    return true;
                }
            }
            Log.i(TAG, uuid + " not readable after " + READY_MS + " ms");
        } catch (InterruptedException stop) {
            waitedFor = null;
            Thread.currentThread().interrupt();
        }
        return false;
    }

    private static boolean readable(String path) {
        try {
            return new java.io.File(path).list() != null;
        } catch (Throwable error) {
            return false;
        }
    }

    private static String lastAccess;

    /**
     * Injection point: how Files gets to the drive (1.13458: qez.e()). [android12] is its own check: from Android 12
     * on it opens the drive by its path, before that it needs the folder access given in Android's folder picker,
     * and says "Access denied" without it. True: by path, when there is no such access but the folder can be read.
     */
    public static boolean openByPath(boolean android12) {
        if (android12) return true;
        try {
            String[] drive = fromMounts();
            if (drive == null) drive = fromStorageVolumes();
            boolean granted = drive != null && granted(drive[0]);
            if (drive == null) {
                synchronized (FilesUsb.class) {
                    waitedFor = null;
                }
            }
            boolean byPath = drive != null && !granted && ready(drive[0], drive[1]);
            String access = drive == null ? "no drive" : drive[0] + " at " + drive[1]
                    + (granted ? ", folder access given" : byPath ? ", opened by path" : ", needs folder access");
            if (!access.equals(lastAccess)) {
                lastAccess = access;
                Log.i(TAG, "access: " + access);
            }
            return byPath;
        } catch (Throwable error) {
            Log.w(TAG, "access check failed", error);
            return false;
        }
    }

    private static boolean granted(String uuid) {
        Context context = context();
        if (context == null) return false;
        for (android.content.UriPermission permission : context.getContentResolver().getPersistedUriPermissions()) {
            android.net.Uri uri = permission.getUri();
            if ("com.android.externalstorage.documents".equals(uri.getAuthority())
                    && String.valueOf(uri.getLastPathSegment()).equalsIgnoreCase(uuid + ":")) return true;
        }
        return false;
    }

    /**
     * Injection point: the folder picker request (1.13458: qez.i()). Files only takes a folder from Android's own
     * storage, so the request goes to the system's picker, not to another app that offers one.
     */
    public static android.content.Intent systemPicker(android.content.Intent request) {
        try {
            Context context = context();
            if (context == null) return request;
            for (android.content.pm.ResolveInfo app : context.getPackageManager().queryIntentActivities(request, 0)) {
                if ((app.activityInfo.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) {
                    return request.setPackage(app.activityInfo.packageName);
                }
            }
        } catch (Throwable error) {
            Log.w(TAG, "system folder picker not found", error);
        }
        return request;
    }

    /** Injection point: Files is about to ask for access to the drive (1.13458: kmp.d()). Logs why. */
    public static void asking(android.content.Intent request) {
        try {
            Context context = context();
            StringBuilder text = new StringBuilder("USB: ").append(lastAccess);
            String[] drive = fromMounts();
            text.append("; mount ").append(drive == null ? "none" : drive[1]);
            if (context != null) {
                text.append("; pickers");
                for (android.content.pm.ResolveInfo app : context.getPackageManager().queryIntentActivities(
                        new android.content.Intent("android.intent.action.OPEN_DOCUMENT_TREE"), 0)) {
                    text.append(' ').append(app.activityInfo.packageName);
                }
                text.append("; storage permission ").append(context.checkSelfPermission(
                        "android.permission.READ_EXTERNAL_STORAGE") == 0 ? "yes" : "no");
            }
            text.append("; asks ").append(request == null ? "nobody" : request.getPackage());
            Log.i(TAG, text.toString());
        } catch (Throwable error) {
            Log.w(TAG, "could not describe the access request", error);
        }
    }

    /** Files' own objects have short obfuscated names: show their fields instead of a hash. */
    private static String describe(Object value, int depth) {
        if (value == null) return "null";
        Class<?> type = value.getClass();
        if (depth > 3 || type.getName().contains(".")) return String.valueOf(value);
        StringBuilder text = new StringBuilder("{");
        for (Class<?> c = type; c != null && !c.getName().contains("."); c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    if (text.length() > 1) text.append(", ");
                    text.append(describe(field.get(value), depth + 1));
                } catch (Throwable ignored) {
                }
            }
        }
        return text.append("}").toString();
    }

    private static String oneLine(Object value) {
        return String.valueOf(value).trim().replace("\n", " | ").replaceAll("\\s+", " ");
    }

    private static Object field(Object owner, String name) {
        try {
            Field field = owner.getClass().getField(name);
            return field.get(owner);
        } catch (Throwable error) {
            return null;
        }
    }

    private static Object call(Object owner, String name) {
        try {
            return owner.getClass().getMethod(name).invoke(owner);
        } catch (Throwable error) {
            return "?";
        }
    }

    private static Context context() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (Throwable error) {
            return null;
        }
    }
}
