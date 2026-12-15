package app.template.extension.extension;

import app.template.extension.BuildConfig;

final class ApiKeys {
    // Flightradar24's dedicated key stopped authorizing on 11.16.1
    // (Maps SDK: INVALID_ARGUMENT), so use the same shared key as the other
    // map-based patches.
    static final String SHARED_MAPS = BuildConfig.SHARED_MAPS_API_KEY;

    private ApiKeys() {
    }
}
