package app.mapsvoice.extension.maps.byd;

import app.mapsvoice.extension.StartsWithApp;

/**
 * Stands for the address Maps waits at for its energy model (Maps' package + {@link EnergyFeed#AUTHORITY_SUFFIX}): Android 8 and newer
 * refuse to watch an address no app has. The model doesn't come from here: Maps gets it from {@link EnergyFeed#model}.
 */
public final class EnergyModelProvider extends StartsWithApp {
    @Override
    protected void started() {
        try {
            ArrivalRows.start(getContext());   // before Maps' first screen
        } catch (Throwable ignored) {
        }
    }
}
