package app.template.extension.niagara;

/**
 * Implemented by Niagara's obfuscated weather repository through {@code addPatchInterface()},
 * which gives the extension a stable name to call.
 */
public interface WeatherRepositoryBridge {

    /** Runs Niagara's own refresh now, ignoring its refresh interval. */
    void patch_refreshNow();

    /**
     * Gives Niagara a forecast payload exactly as its own fetch would: it is parsed, cached and
     * stored, and the home screen and agenda are told to redraw. Throws if the payload is
     * invalid.
     */
    void patch_applyWeather(String json);
}
