package app.showshin.extension.chesscom.misc;

import app.showshin.extension.chesscom.Features;

/** Runtime toggle for blocking background analytics and telemetry SDKs. */
public final class Telemetry {
    private Telemetry() {}

    public static boolean blocked() {
        return Features.telemetryPatched() && Features.isEnabled(Features.DISABLE_TELEMETRY);
    }

    public static boolean allowCollection(boolean original) {
        return !blocked() && original;
    }

    public static Boolean allowCollectionObj(Boolean original) {
        return blocked() ? Boolean.FALSE : original;
    }
}
