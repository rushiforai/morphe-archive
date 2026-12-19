package app.template.extension.bridge;

/** Names shared by the WeatherMaster and Niagara Launcher sides of the weather bridge. */
public final class BridgeConstants {

    public static final String NIAGARA_PACKAGE = "bitpit.launcher";

    /** GitHub/F-Droid build first, then the Play Store build. */
    public static final String[] WEATHERMASTER_PACKAGES = {
        "com.pranshulgg.weather_master_app",
        "com.pranshulgg.weather_master"
    };

    /** Bound by Niagara to pull data (AIDL, see IWeatherBridge). */
    public static final String SERVICE_CLASS =
        "app.template.extension.weathermaster.WeatherBridgeService";
    public static final String ACTION_BIND =
        "app.template.extension.bridge.action.WEATHER_BRIDGE";

    /** Explicit broadcast WeatherMaster sends to Niagara when it has new data. Carries no data. */
    public static final String ACTION_WEATHER_UPDATED =
        "app.template.extension.bridge.action.WEATHER_UPDATED";

    public static final String RECEIVER_CLASS =
        "app.template.extension.niagara.WeatherUpdateReceiver";

    public static final int VERSION = 1;

    private BridgeConstants() {
    }
}
