package dev.materialtidal.extension.tidal.jam;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;

/**
 * Runtime configuration for MaterialTidal Jam Session (Variant A: Wi-Fi QR/Web UI,
 * Variant B: App-to-App Shared Queue over Wi-Fi discovery or optional WebSocket relay).
 *
 * <p>Patch-time option values are written into {@code default*()} methods via {@code returnEarly}
 * by {@code JamSessionPatch}. Public getters consult {@link PatchSettingsPrefs} so every option
 * can be updated live from Settings → MaterialTidal or inside the Jam bottom sheet.
 */
@SuppressWarnings("unused")
public final class JamConfig {

    private JamConfig() {
    }

    // ---- Patch-time default targets (replaced by JamSessionPatch) ----

    public static String defaultHostDisplayName() {
        return "";
    }

    public static boolean defaultAllowGuestPlaybackControl() {
        return true;
    }

    public static boolean defaultAllowGuestQueueEdit() {
        return true;
    }

    public static boolean defaultAllowGuestPlayNext() {
        return true;
    }

    public static boolean defaultRouteSwipesToJam() {
        return true;
    }

    public static String defaultRelayServerUrl() {
        return "";
    }

    public static int defaultPreferredPort() {
        return 8765;
    }

    // ---- Live runtime getters ----

    public static String getHostDisplayName() {
        String val = PatchSettingsPrefs.getString(
                PatchSettingsPrefs.OPT_JAM_HOST_NAME,
                defaultHostDisplayName()
        );
        return val != null ? val.trim() : "";
    }

    public static void setHostDisplayName(String name) {
        PatchSettingsPrefs.setString(
                PatchSettingsPrefs.OPT_JAM_HOST_NAME,
                name != null ? name.trim() : ""
        );
    }

    public static boolean isAllowGuestPlaybackControl() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_JAM_GUEST_PLAYBACK_CONTROL,
                defaultAllowGuestPlaybackControl()
        );
    }

    public static void setAllowGuestPlaybackControl(boolean allow) {
        PatchSettingsPrefs.setBoolean(PatchSettingsPrefs.OPT_JAM_GUEST_PLAYBACK_CONTROL, allow);
    }

    public static boolean isAllowGuestQueueEdit() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_JAM_GUEST_QUEUE_EDIT,
                defaultAllowGuestQueueEdit()
        );
    }

    public static void setAllowGuestQueueEdit(boolean allow) {
        PatchSettingsPrefs.setBoolean(PatchSettingsPrefs.OPT_JAM_GUEST_QUEUE_EDIT, allow);
    }

    public static boolean isAllowGuestPlayNext() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_JAM_GUEST_PLAY_NEXT,
                defaultAllowGuestPlayNext()
        );
    }

    public static void setAllowGuestPlayNext(boolean allow) {
        PatchSettingsPrefs.setBoolean(PatchSettingsPrefs.OPT_JAM_GUEST_PLAY_NEXT, allow);
    }

    public static boolean isRouteSwipesToJamEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_JAM_ROUTE_SWIPES,
                defaultRouteSwipesToJam()
        );
    }

    public static void setRouteSwipesToJamEnabled(boolean enabled) {
        PatchSettingsPrefs.setBoolean(PatchSettingsPrefs.OPT_JAM_ROUTE_SWIPES, enabled);
    }

    public static String getRelayServerUrl() {
        String val = PatchSettingsPrefs.getString(
                PatchSettingsPrefs.OPT_JAM_RELAY_URL,
                defaultRelayServerUrl()
        );
        return val != null ? val.trim() : "";
    }

    public static void setRelayServerUrl(String url) {
        PatchSettingsPrefs.setString(
                PatchSettingsPrefs.OPT_JAM_RELAY_URL,
                url != null ? url.trim() : ""
        );
    }

    public static int getPreferredPort() {
        int port = defaultPreferredPort();
        return (port >= 1024 && port <= 65535) ? port : 8765;
    }
}
