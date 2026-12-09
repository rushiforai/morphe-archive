package app.morphe.extension.sabp;

import android.content.Context;
import android.net.Uri;

import app.morphe.extension.sabp.read.SpeechSync;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Other devices' positions in the book folder, brought by a folder-sync app (docs/adr/0002). Each device writes its
 * own {@code position.<device>.json}: phones and tablets through eppy (docs/adr/0005), the PC through the PC
 * read-along helper (docs/adr/0004). SABP's own {@code position.sabp.dat} is still read for a device on an older
 * eppy. eppy offers the most recently played one another device wrote. Part of the "Sync between devices" patch.
 */
public final class OtherDevicePosition {
    public static final String FILE = "position.sabp.dat";
    static final int MIN_GAP_SECONDS = 30;
    private static final String SABP = "ak.alizandro.smartaudiobookplayer.";

    public final String fileName;
    public final int seconds;
    public final long lastPlayed;
    /** "phone", "tablet" or "PC" for a device's own file; null for SABP's file. */
    public final String device;
    /** The phone's or tablet's name, or null. */
    public final String name;
    /** True for this device's own file. */
    public final boolean mine;

    /** SABP's file. */
    OtherDevicePosition(String fileName, int seconds, long lastPlayed) {
        this(fileName, seconds, lastPlayed, null, null, false);
    }

    OtherDevicePosition(String fileName, int seconds, long lastPlayed, String device, String name, boolean mine) {
        this.fileName = fileName;
        this.seconds = seconds;
        this.lastPlayed = lastPlayed;
        this.device = device;
        this.name = name;
        this.mine = mine;
    }

    /** "The tablet", "The PC", or "Another device" for SABP's file. */
    public String label() {
        return device == null ? "Another device" : "The " + device;
    }

    /** "Tablet (Galaxy Tab A9)", "PC", or "Another device" for SABP's file. */
    public String fullName() {
        return fullName(device, name);
    }

    /** "Phone (Pixel 8)" for a device of that kind and name, "PC", or "Another device" with no kind. */
    public static String fullName(String device, String name) {
        if (device == null || device.isEmpty()) return "Another device";
        String kind = Character.toUpperCase(device.charAt(0)) + device.substring(1);
        return name == null ? kind : kind + " (" + name + ")";
    }

    /** True when the "Sync between devices" patch is applied. */
    public static boolean enabled(Context c) {
        return "on".equals(EppyTheme.configString(c, "eppy_device_sync", "off"));
    }

    /** What the book folder's position says compared with this device: no file, written here, the same place, or an offer. */
    public static final int NONE = 0, MINE = 1, SAME_PLACE = 2, OFFER = 3;

    /**
     * OFFER when another device played there since this device last saved, in another file or more than 30 s from
     * here. A device's own file was played since when its stamp is later than this device's last save (recorded by
     * {@link #onSaved}); SABP's file was written here when its stamp is that save's. (Comparing with this device's
     * last-played time doesn't work: SABP stamps it with "now" as soon as a book is opened.) With no save recorded
     * yet, only the place decides.
     */
    public static int compare(String hereFile, int hereSeconds, Long savedHere, OtherDevicePosition there) {
        if (there == null || there.fileName == null) return NONE;
        if (there.mine) return MINE;
        if (savedHere != null && (there.device == null ? there.lastPlayed == savedHere : there.lastPlayed <= savedHere)) return MINE;
        return !there.fileName.equals(hereFile) || Math.abs(there.seconds - hereSeconds) > MIN_GAP_SECONDS ? OFFER : SAME_PLACE;
    }

    private static android.content.SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("eppy_sync", Context.MODE_PRIVATE);
    }

    /** The last-played stamp of this device's last save of the book's position file, or null. */
    public static Long savedHere(Context c, String folderUri) {
        android.content.SharedPreferences p = prefs(c);
        return p.contains("saved:" + folderUri) ? p.getLong("saved:" + folderUri, 0) : null;
    }

    /**
     * Hook (Sync between devices patch): SABP is about to write position.sabp.dat for this BookData. Records the save
     * and writes this device's own position file next to it (docs/adr/0005).
     */
    public static void onSaved(Context c, Object bookData) {
        try {
            Object folder = field(bookData, "mFolderUri"), at = field(bookData, "mLastPlaybackTime");
            if (!(folder instanceof String) || !(at instanceof Long)) return;
            prefs(c).edit().putLong("saved:" + folder, (Long) at).apply();
            // The same values SABP copies into position.sabp.dat (mFilePosition is in seconds there too).
            Object file = field(bookData, "mFileName"), seconds = field(bookData, "mFilePosition");
            if (!(file instanceof String) || !(seconds instanceof Number)) return;
            String[] me = thisDevice(c);
            byte[] data = json((String) file, ((Number) seconds).intValue(), (Long) at, me[0], me[1]).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            SpeechSync.writeFile(c, (String) folder, me[2], "application/json", data);
        } catch (Throwable t) {
            EppyDiag.log("sync", "position file not written: " + t.getClass().getSimpleName());
        }
    }

    /** "tablet" when the screen's smallest width is 600 dp or more, else "phone". */
    static String kind(int smallestWidthDp) {
        return smallestWidthDp >= 600 ? "tablet" : "phone";
    }

    /** position.&lt;kind&gt;-&lt;name as lowercase letters, digits and dashes&gt;.json, or position.&lt;kind&gt;.json when nothing is left of the name. */
    static String fileName(String kind, String name) {
        String slug = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return "position." + kind + (slug.isEmpty() ? "" : "-" + slug) + ".json";
    }

    /** This device's position file: the PC's keys (docs/adr/0004) plus the device's kind and name. */
    static String json(String file, int seconds, long lastPlayed, String kind, String name) throws org.json.JSONException {
        org.json.JSONObject o = new org.json.JSONObject().put("v", 1).put("file", file).put("seconds", Math.max(0, seconds))
                .put("lastPlayed", lastPlayed).put("device", kind);
        if (name != null) o.put("name", name);
        return o.toString();
    }

    /** {kind, name, file name} of this device, decided the first time and kept, so its file keeps its name. */
    public static String[] thisDevice(Context c) {
        android.content.SharedPreferences p = prefs(c);
        String kind = p.getString("device_kind", null), name = p.getString("device_name", null);
        if (kind == null) {
            kind = kind(c.getResources().getConfiguration().smallestScreenWidthDp);
            name = android.provider.Settings.Global.getString(c.getContentResolver(), android.provider.Settings.Global.DEVICE_NAME);
            if (name == null || name.trim().isEmpty()) name = android.os.Build.MODEL;
            if (name != null) name = name.trim();
            p.edit().putString("device_kind", kind).putString("device_name", name).apply();
        }
        return new String[]{kind, name, fileName(kind, name)};
    }

    /** The position to compare with this device: see {@link #pick}. Null when there is none. Not on the main thread. */
    public static OtherDevicePosition read(Context c, String folderUri) {
        return pick(readAll(c, folderUri), savedHere(c, folderUri));
    }

    /**
     * SABP's position.sabp.dat and every device's position.*.json in the book folder, this device's own included;
     * files that can't be read are left out. Not on the main thread.
     */
    public static List<OtherDevicePosition> readAll(Context c, String folderUri) {
        List<OtherDevicePosition> all = new ArrayList<>();
        Map<String, Object> files;
        try {
            files = SpeechSync.children(c, folderUri, null);
        } catch (Throwable t) {
            EppyDiag.log("sync", "book folder unreadable: " + t.getClass().getSimpleName());
            return all;
        }
        String own = thisDevice(c)[2];
        for (Map.Entry<String, Object> e : files.entrySet()) {
            String name = e.getKey();
            boolean sabp = FILE.equals(name);
            // Syncthing's conflict copies are older versions of a file that's read anyway.
            if (!sabp && (!name.startsWith("position.") || !name.endsWith(".json") || name.contains(".sync-conflict-"))) continue;
            Object f = e.getValue();
            try (InputStream in = f instanceof File ? new FileInputStream((File) f) : c.getContentResolver().openInputStream((Uri) f)) {
                OtherDevicePosition p = in == null ? null : sabp ? parse(in) : parseJson(in, name.equals(own));
                if (p != null) all.add(p);
            } catch (Throwable t) {
                EppyDiag.log("sync", name + " unreadable: " + t.getClass().getSimpleName());
            }
        }
        return all;
    }

    /**
     * True when p is where another device played since this device last saved, by that device's clock. SABP's file
     * counts only while it's newer than every phone's and tablet's own file: then a device on an older eppy wrote it.
     */
    public static boolean counts(OtherDevicePosition p, List<OtherDevicePosition> all, Long savedHere) {
        if (p.fileName == null || p.mine) return false;
        if (p.device != null) return savedHere == null || p.lastPlayed > savedHere;
        if (savedHere != null && p.lastPlayed == savedHere) return false;
        for (OtherDevicePosition o : all) if (o.device != null && !"PC".equals(o.device) && o.lastPlayed >= p.lastPlayed) return false;
        return true;
    }

    /**
     * The most recently played position that {@link #counts}; with none, the most recently played of all, so
     * {@link #compare} can say there's nothing newer. A device's own file wins a tie with SABP's. Null for none.
     */
    static OtherDevicePosition pick(List<OtherDevicePosition> all, Long savedHere) {
        OtherDevicePosition best = null, newest = null;
        for (OtherDevicePosition p : all) {
            if (newer(p, newest)) newest = p;
            if (counts(p, all, savedHere) && newer(p, best)) best = p;
        }
        return best != null ? best : newest;
    }

    private static boolean newer(OtherDevicePosition p, OtherDevicePosition than) {
        return than == null || p.lastPlayed > than.lastPlayed || p.lastPlayed == than.lastPlayed && than.device == null && p.device != null;
    }

    /** Parses a device's own position file; null if it isn't one this version knows. A file without a device is the PC's. */
    static OtherDevicePosition parseJson(InputStream in, boolean mine) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int r;
        while ((r = in.read(buf)) > 0 && out.size() < 65536) out.write(buf, 0, r);
        org.json.JSONObject o = new org.json.JSONObject(out.toString("UTF-8"));
        if (o.optInt("v", 0) != 1) return null;
        String file = o.optString("file", "");
        long at = o.optLong("lastPlayed", 0);
        if (file.isEmpty() || at <= 0) return null;
        String device = o.optString("device", "").trim(), name = o.optString("name", "").trim();
        return new OtherDevicePosition(file, Math.max(0, o.optInt("seconds", 0)), at, device.isEmpty() ? "PC" : device,
                name.isEmpty() ? null : name, mine);
    }

    /** Parses SABP's BookDataBackup (Java serialization), or returns null if the file holds something else. */
    static OtherDevicePosition parse(InputStream in) throws Exception {
        try (ObjectInputStream o = new ObjectInputStream(in) {
            @Override
            protected Class<?> resolveClass(ObjectStreamClass d) throws IOException, ClassNotFoundException {
                // The file arrives from another device: only SABP's own classes and plain Java values.
                if (!allowed(d.getName())) throw new InvalidClassException(d.getName(), "not allowed in " + FILE);
                return Class.forName(d.getName(), false, OtherDevicePosition.class.getClassLoader());
            }
        }) {
            Object b = o.readObject();
            if (b == null || !b.getClass().getName().equals(SABP + "BookDataBackup")) return null;
            Object file = field(b, "mFileName"), pos = field(b, "mFilePosition"), at = field(b, "mLastPlaybackTime");
            if (!(file instanceof String) || !(pos instanceof Integer) || !(at instanceof Long)) return null;
            return new OtherDevicePosition((String) file, Math.max(0, (Integer) pos), (Long) at);
        }
    }

    static boolean allowed(String name) {
        if (name.startsWith(SABP) || name.startsWith("[L" + SABP)) return true;
        if (name.length() == 2 && name.charAt(0) == '[' && "ZBCSIJFD".indexOf(name.charAt(1)) >= 0) return true;
        switch (name) {
            case "java.lang.Enum":
            case "java.lang.Number":
            case "java.lang.Integer":
            case "java.lang.Long":
            case "java.lang.Float":
            case "java.lang.Double":
            case "java.lang.Boolean":
            case "java.util.Date":
            case "java.util.ArrayList":
                return true;
            default:
                return false;
        }
    }

    private static Object field(Object o, String name) {
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(o);
        } catch (Throwable t) {
            return null;
        }
    }
}
