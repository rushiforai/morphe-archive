package app.morphe.extension.shared.patches;

public final class PhenotypeFlagManager {
    public static final String CUSTOM_FLAGS_KEY = "_morphe_custom_flag_ids";
    public static boolean sPatchIncluded = true;
    public static boolean sApplyCuratedPresets = true;

    public static boolean isPatchIncluded() {
        return sPatchIncluded;
    }

    public static boolean shouldApplyCuratedPresets() {
        return sApplyCuratedPresets;
    }
}
