package app.morphe.extension.maps.patches;

/**
 * The calls that need Maps' own classes. The patch writes these bodies with the types it proved in the APK
 * (BydBatteryPatch.kt); as built they do nothing. They have a class of their own so that, if Maps' types ever disagree,
 * only this class fails to load: its callers catch that and Maps stays as it is.
 */
final class BydMapsBridge {
    /** {@link #arrival}'s results; {@link #OTHER_SCREEN} is not the guidance screen whose time text gets the battery. */
    static final int OTHER_SCREEN = -1, NO_NAVIGATION = 0, NO_ARRIVAL = 1, ARRIVAL = 2;
    /** {@link #arrival}'s values: which fields are set (the masks below), then the fields. */
    static final int BITS = 0, ENERGY_WH = 1, CAPACITY_WH = 2, DEFICIT_WH = 3, VALUES = 4;
    static final int ENERGY_SET = 4, CAPACITY_SET = 16, DEFICIT_SET = 512;

    private BydMapsBridge() {
    }

    /** Maps' energy model from the car model an Android Auto car would send, marked as a car's own. */
    static Object model(byte[] car) {
        return null;
    }

    /** What Maps' provider publishes: the model with its age counted from now. */
    static Object envelope(Object model) {
        return null;
    }

    /** Has the provider publish again; it asks {@link BydBatteryPatch#envelope} what. */
    static void publish(Object provider) {
    }

    /** Fills {@code values} with the battery Maps expects at the next stop of the route being driven. */
    static int arrival(Object screen, Object state, int[] values) {
        return NO_NAVIGATION;
    }

    /** The width Maps allows for its remaining-time text in px, 0 when it has none. */
    static int timeWidth(Object view) {
        return 0;
    }
}
