package app.template.extension;

import android.os.Bundle;

/** Braves offizielle Richtlinien, je eine Methode pro Patch (siehe PolicyPatches.kt). */
@SuppressWarnings("unused")
public final class EinkPolicies {
    private EinkPolicies() {}

    /** Vorhandene Werte (echte Geraeteverwaltung) haben Vorrang. */
    private static Bundle with(Bundle original, String id, String policy, boolean value) {
        if (!EinkConfig.on(id)) return original;
        Bundle result = original == null ? new Bundle() : new Bundle(original);
        if (!result.containsKey(policy)) result.putBoolean(policy, value);
        return result;
    }

    public static Bundle rewards(Bundle b) { return with(b, "rewards", "BraveRewardsDisabled", true); }
    public static Bundle wallet(Bundle b) { return with(b, "wallet", "BraveWalletDisabled", true); }
    public static Bundle news(Bundle b) { return with(b, "news", "BraveNewsDisabled", true); }
    public static Bundle vpn(Bundle b) { return with(b, "vpn", "BraveVPNDisabled", true); }
    public static Bundle talk(Bundle b) { return with(b, "talk", "BraveTalkDisabled", true); }
    public static Bundle leo(Bundle b) { return with(b, "leo", "BraveAIChatEnabled", false); }
    public static Bundle playlist(Bundle b) { return with(b, "playlist", "BravePlaylistEnabled", false); }
    public static Bundle p3a(Bundle b) { return with(b, "p3a", "BraveP3AEnabled", false); }
    public static Bundle statsPing(Bundle b) { return with(b, "statsPing", "BraveStatsPingEnabled", false); }
    public static Bundle webDiscovery(Bundle b) { return with(b, "webDiscovery", "BraveWebDiscoveryEnabled", false); }
}
