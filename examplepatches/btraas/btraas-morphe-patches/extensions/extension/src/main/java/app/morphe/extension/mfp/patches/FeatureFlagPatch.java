package app.morphe.extension.mfp.patches;

@SuppressWarnings("unused")
public final class FeatureFlagPatch {

    /**
     * Injection point. Called at the start of the remote feature flag lookup.
     *
     * @return A treatment to use instead of the remote value, or null to use the original.
     */
    public static String overrideFlag(String flagName) {
        AdContainerHider.ensureRegistered();
        if (flagName == null) return null;
        if (HideAdsPatch.isAdFlag(flagName) || HidePremiumPromotionsPatch.isPromoFlag(flagName)) {
            return "off";
        }
        return null;
    }
}
