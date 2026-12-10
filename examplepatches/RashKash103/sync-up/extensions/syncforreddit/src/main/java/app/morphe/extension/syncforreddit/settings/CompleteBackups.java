package app.morphe.extension.syncforreddit.settings;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;

/**
 * Makes a backup carry every setting rather than only the ones that were ever changed.
 *
 * <p><b>A setting nobody has touched is not in the file at all.</b> Android only writes a key
 * once something sets it, and Sync's Backup writes out what the file holds — so a setting left at
 * its default is simply absent from the backup. Sync's Restore then adds what the backup holds on
 * top of what is already there, which means a setting the backup does not mention keeps whatever
 * the copy being restored into had. Restoring a backup into a copy that had been set up
 * differently therefore leaves part of that setup behind, and nothing says which part.
 *
 * <p>So what is missing is filled in with the default Sync itself reads it with, before the
 * backup is written. The defaults are read out of Sync's own code when the app is patched, never
 * from the settings screens: the two disagree in places, and it is the code's answer that is in
 * effect on the device.
 *
 * <p><b>Restore is left exactly as it was</b>, so a backup written without this — by an older
 * build, or by Sync itself — restores just as it always has.
 *
 * @noinspection unused
 */
public final class CompleteBackups {
    private CompleteBackups() {}

    /** Filled in when the app is patched: one setting a line, as key, kind, and default. */
    private static String table() {
        return "";
    }

    private static Map<String, Object> defaults;

    private static Map<String, Object> defaults() {
        if (defaults != null) return defaults;
        Map<String, Object> read = new HashMap<>();
        try {
            for (String line : table().split("\n")) {
                String[] parts = line.split("\t", 3);
                if (parts.length != 3) continue;
                Object value = valueOf(parts[1], parts[2]);
                if (value != null) read.put(parts[0], value);
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "complete backups: could not read the defaults", ex);
            read.clear();
        }
        defaults = read;
        return read;
    }

    private static Object valueOf(String kind, String written) {
        switch (kind) {
            case "b": return Boolean.valueOf(written);
            case "i": return Integer.valueOf(written);
            case "l": return Long.valueOf(written);
            case "f": return Float.valueOf(written);
            case "s": return written;
            default: return null;
        }
    }

    /**
     * Put in front of what writes a backup out.
     *
     * @return What is stored, with every setting that is not stored added at its default.
     *         Nothing stored is changed, and the map handed in is not written to.
     */
    public static Map<String, ?> withDefaults(Map<String, ?> stored) {
        try {
            Map<String, Object> missing = defaults();
            if (stored == null || missing.isEmpty()) return stored;

            Map<String, Object> whole = new HashMap<>(missing);
            whole.putAll(stored);
            // Asked again here as well as where the backup reads its settings, so that which of
            // the two hooks runs first can never decide whether a secret is written out.
            return PrivateSettings.withoutPrivate(whole);
        } catch (Exception ex) {
            Logger.printInfo(() -> "complete backups: wrote only what is stored", ex);
            return stored;
        }
    }
}
