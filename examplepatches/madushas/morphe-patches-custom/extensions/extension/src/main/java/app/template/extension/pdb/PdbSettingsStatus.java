package app.template.extension.pdb;

/**
 * Which Pdb Morphe patches were actually installed into this build.
 *
 * Every patch rewrites its public no-arg boolean getter to return {@code true}
 * at patch time. Hooks and the settings screen combine this status with the
 * saved setting and pause state, so an unselected patch never appears active.
 */
public final class PdbSettingsStatus {
    private static boolean removeAds;
    private static boolean proUnlock;
    private static boolean profileIds;
    private static boolean soulHistory;
    private static boolean visitorLimit;
    private static boolean firstPartyAnalytics;
    private static boolean trackers;
    private static boolean integrityGate;
    private static boolean pairip;

    private PdbSettingsStatus() {}

    public static boolean removeAds() { return removeAds; }
    public static boolean proUnlock() { return proUnlock; }
    public static boolean profileIds() { return profileIds; }
    public static boolean soulHistory() { return soulHistory; }
    public static boolean visitorLimit() { return visitorLimit; }
    public static boolean firstPartyAnalytics() { return firstPartyAnalytics; }
    public static boolean trackers() { return trackers; }
    public static boolean integrityGate() { return integrityGate; }
    public static boolean pairip() { return pairip; }

    /** Test-only hook; installed builds have the getters rewritten at patch time. */
    public static void setInstalledForTests(String name, boolean installed) {
        switch (name) {
            case "removeAds": removeAds = installed; break;
            case "proUnlock": proUnlock = installed; break;
            case "profileIds": profileIds = installed; break;
            case "soulHistory": soulHistory = installed; break;
            case "visitorLimit": visitorLimit = installed; break;
            case "firstPartyAnalytics": firstPartyAnalytics = installed; break;
            case "trackers": trackers = installed; break;
            case "integrityGate": integrityGate = installed; break;
            case "pairip": pairip = installed; break;
            default: throw new IllegalArgumentException("Unknown Pdb status: " + name);
        }
    }
}
