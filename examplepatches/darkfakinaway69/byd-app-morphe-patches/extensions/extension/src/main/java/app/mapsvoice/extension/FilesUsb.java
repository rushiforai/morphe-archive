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
     * Injection point: the start of Files' "is a USB drive plugged in?" check (1.13298: qtz.aI(Context)), which gates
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
                if (usbMajor(major) && !uuid.isEmpty()) return new String[] { uuid, "/mnt/media_rw/" + uuid };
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
            return new String[] { uuid, "/mnt/media_rw/" + uuid };
        }
        return null;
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
