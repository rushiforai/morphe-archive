package app.morphe.extension.shared.patches.backup;

import java.util.Locale;

/**
 * Pure rules for the "Decouple DCIM folders" switch: which stored camera-folder flag a local file
 * should carry for a given switch position. Mirrors the patched folder check in the app, so the
 * rows already in the Photos library can be brought in line right after the switch is flipped
 * instead of waiting for Photos to rescan each folder.
 */
public final class DcimFlagPlanner {
    private DcimFlagPlanner() {}

    /** Flag value Photos stores for "not decided"; such rows are never touched. */
    public static final int FLAG_UNKNOWN = -1;

    /** Parent directory of a file path, or the path itself when it has no separator. */
    public static String parentDir(String filePath) {
        if (filePath == null) return "";
        int i = filePath.lastIndexOf('/');
        return i > 0 ? filePath.substring(0, i) : filePath;
    }

    /**
     * True when the switch changes how this directory is treated: a subfolder under DCIM that is
     * not the camera roll itself (same conditions as the patched folder check).
     */
    public static boolean isDecouplableDir(String dir) {
        if (dir == null) return false;
        String p = dir.toLowerCase(Locale.US);
        return p.contains("/dcim/") && !p.contains("/camera") && !p.contains("/100")
                && !p.endsWith("/dcim") && !p.contains("/mars_files/");
    }

    /**
     * The flag a row should have, or {@link #FLAG_UNKNOWN} when the row must be left alone
     * (not a decouplable folder, or Photos has not decided its flag yet).
     */
    public static int expectedFlag(String filePath, int currentFlag, boolean decoupled) {
        if (currentFlag != 0 && currentFlag != 1) return FLAG_UNKNOWN;
        if (!isDecouplableDir(parentDir(filePath))) return FLAG_UNKNOWN;
        return decoupled ? 0 : 1;
    }

    public static boolean needsChange(String filePath, int currentFlag, boolean decoupled) {
        int want = expectedFlag(filePath, currentFlag, decoupled);
        return want != FLAG_UNKNOWN && want != currentFlag;
    }
}
