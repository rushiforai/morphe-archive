package app.zaxor.extension.maps;

/**
 * Runtime controller for Android Auto travel modes and private car-service connection:
 *  - allowAnyTravelMode(): stops Android Auto from rejecting driving/two-wheeler routes
 *    with "switch to driving directions".
 *  - overrideSupportedMode(): optionally defaults Android Auto route search to two-wheeler
 *    (motorcycle) mode when AA_ALWAYS_TWO_WHEELER is toggled ON.
 *  - shouldSkipPrivateCarConnection(): skips CarConnectionHandler.onCarConnected's private
 *    Google-only car service call so re-signed Maps never crashes with SecurityException.
 */
public final class MapsCarModes {
    private static volatile Object cachedTwoWheeler;

    private MapsCarModes() {}

    public static boolean allowAnyTravelMode() {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.AA_ANY_MODE) {
            ZaxorMapsPrefs.recordHit("car.any_travel_mode");
            return true;
        }
        return false;
    }

    /** Zero-extra-register return filter for Ltrw;->h(Lckmg;)Z (regs=2, params=2). */
    public static boolean filterMismatchGuard(boolean originalMismatch) {
        return allowAnyTravelMode() ? false : originalMismatch;
    }

    public static Object resolveSessionSupportedMode(Object supportedMode, Object sessionMode) {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.AA_ANY_MODE && sessionMode != null) {
            ZaxorMapsPrefs.recordHit("car.session_mode_accept");
            return sessionMode;
        }
        return supportedMode;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object overrideSupportedMode(Object currentMode) {
        if (currentMode == null || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER) {
            return currentMode;
        }
        try {
            Object tw = cachedTwoWheeler;
            if (tw == null || tw.getClass() != currentMode.getClass()) {
                if (currentMode instanceof Enum<?>) {
                    tw = Enum.valueOf((Class) currentMode.getClass(), "TWO_WHEELER");
                    cachedTwoWheeler = tw;
                }
            }
            if (tw != null) {
                ZaxorMapsPrefs.recordHit("car.force_two_wheeler");
                return tw;
            }
        } catch (Throwable ignored) {}
        return currentMode;
    }

    public static Object overrideSupportedMode(Object currentMode, Object twoWheelerEnum) {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER && twoWheelerEnum != null) {
            ZaxorMapsPrefs.recordHit("car.force_two_wheeler");
            return twoWheelerEnum;
        }
        return currentMode;
    }

    public static boolean shouldSkipPrivateCarConnection() {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.AA_SKIP_PRIVATE_CAR) {
            ZaxorMapsPrefs.recordHit("car.skip_private_conn");
            return true;
        }
        return false;
    }
}
