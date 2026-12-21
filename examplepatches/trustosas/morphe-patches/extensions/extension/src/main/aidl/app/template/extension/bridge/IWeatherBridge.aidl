package app.template.extension.bridge;

/**
 * Pull interface exposed by the patched WeatherMaster and consumed by the patched Niagara Launcher.
 *
 * Only add methods at the end and never reorder them: both apps are patched independently,
 * so transaction codes must stay stable between releases.
 */
interface IWeatherBridge {
    /** Bridge protocol version, currently 1. */
    int getVersion();

    /**
     * Latest forecast of the default WeatherMaster location, encoded as the OpenWeatherMap
     * One Call style payload Niagara deserializes. Null when WeatherMaster has no data yet.
     */
    String getWeatherJson();

    /**
     * Like getWeatherJson, but when WeatherMaster's data is older than minAgeMillis it first
     * refreshes it (WeatherMaster still applies its own limit on web requests) and waits for
     * the result, for a bounded time. Added in protocol version 2.
     */
    String refreshAndGetWeatherJson(long minAgeMillis);
}
