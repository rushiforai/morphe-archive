package app.tweakbox.extension.reddit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compile-time flags for optional patches that share settings or runtime plumbing.
 * <p>
 * In a patched APK, {@code tweakboxSettingsPatch} replaces {@link #patchActive()} with {@code return true}, and
 * each installed patch replaces its own method below with {@code return true}. Any patch that was not selected
 * falls through to {@code !patchActive()}, returning {@code false} at runtime while keeping unpatched JVM unit
 * tests defaulting to {@code true}.
 */
public final class InstalledPatches {
    private static volatile Map<String, Boolean> testOverrides;

    private InstalledPatches() {}

    /** Replaced with {@code return true} by {@code tweakboxSettingsPatch} in patched APKs. */
    public static boolean patchActive() { return false; }

    public static boolean chatSearch() { return flag("chatSearch"); }
    public static boolean chatUnread() { return flag("chatUnread"); }
    public static boolean chatPrivacy() { return flag("chatPrivacy"); }
    public static boolean recovery() { return flag("recovery"); }
    public static boolean profileFilters() { return flag("profileFilters"); }
    public static boolean personalLists() { return flag("personalLists"); }
    public static boolean profileTabs() { return flag("profileTabs"); }
    public static boolean detailedComments() { return flag("detailedComments"); }

    synchronized static void setForTest(String flag, Boolean value) {
        Map<String, Boolean> map = testOverrides;
        if (map == null) {
            map = new ConcurrentHashMap<>();
            testOverrides = map;
        }
        if (value == null) {
            map.remove(flag);
        } else {
            map.put(flag, value);
        }
    }

    synchronized static void clearForTest() {
        testOverrides = null;
    }

    private static boolean flag(String name) {
        Map<String, Boolean> map = testOverrides;
        if (map != null) {
            Boolean override = map.get(name);
            if (override != null) return override;
        }
        return !patchActive();
    }
}
