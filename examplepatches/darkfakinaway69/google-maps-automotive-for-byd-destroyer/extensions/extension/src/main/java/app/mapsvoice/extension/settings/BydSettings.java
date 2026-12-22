package app.mapsvoice.extension.settings;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.VoiceEngineSettings;
import app.mapsvoice.extension.livecard.nowplaying.NowPlayingSettings;
import app.mapsvoice.extension.maps.byd.BydGps;
import app.mapsvoice.extension.maps.byd.BydNavigationVoice;
import app.mapsvoice.extension.maps.byd.HybridBattery;
import app.mapsvoice.extension.maps.byd.VehicleIcon;
import app.mapsvoice.extension.maps.display.DisplaySize;

/**
 * "BYD Settings": the one row this bundle adds to Maps' Settings (before About & help). It opens a page in
 * Maps' own look, in groups (Voice, Live cards, Battery, GPS, Display) with each patch's settings that is in this Maps.
 * <p>
 * Each patch that has settings says so by turning its {@code patched()} on (the patches change its body), so the page
 * lists only the patches in this Maps. The row itself is added once, by the first such patch.
 */
public final class BydSettings {
    public static final String TITLE = "BYD Settings";
    private static final String TAG = "BydSettings";

    private BydSettings() {
    }

    /** Turned on by the patches when they add the row (so it is added once). */
    public static boolean patched() {
        return false;
    }

    // Injection points: the row's title, summary and click action.

    public static String getSettingsTitle(Context context) {
        return TITLE;
    }

    public static String getSettingsSummary(Context context) {
        try {
            return String.join(", ", groups());
        } catch (Throwable t) {
            return "";
        }
    }

    public static Runnable getSettingsAction(Context context, View container) {
        return () -> {
            Activity host = activity(context);
            if (host == null && container != null) host = activity(container.getContext());
            if (host == null || host.isFinishing()) {
                Log.w(TAG, "no activity for the settings");
                return;
            }
            open(host, container);
        };
    }

    /**
     * The categories, each on a page of its own with its settings in groups (owner, 2026-12-18: neatly organized, like
     * BYD Destroyer Assistant's settings).
     */
    private static void open(Activity host, View sample) {
        SettingsPage.open(host, sample, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            if (VoiceEngineSettings.patched() || BydNavigationVoice.patched()) {
                String engine = VoiceEngineSettings.patched() ? VoiceEngineSettings.getSettingsSummary(host) : "";
                String volume = BydNavigationVoice.patched() ? BydNavigationVoice.summary(host) : "";
                rows.add(SettingsPage.Row.open("Voice", engine.isEmpty() ? volume : volume.isEmpty() ? engine : engine + " · " + volume,
                        () -> SettingsPage.open(host, null, "Voice", () -> {
                            List<SettingsPage.Row> voice = new ArrayList<>();
                            if (VoiceEngineSettings.patched()) VoiceEngineSettings.addRows(host, voice);
                            if (BydNavigationVoice.patched()) {
                                voice.add(SettingsPage.Row.header("Volume"));
                                BydNavigationVoice.addRows(host, voice);
                            }
                            return voice;
                        })));
            }
            if (NowPlayingSettings.patched()) rows.add(SettingsPage.Row.open(NowPlayingSettings.TITLE,
                    NowPlayingSettings.getSettingsSummary(host), () -> NowPlayingSettings.openPage(host)));
            if (HybridBattery.patched()) rows.add(SettingsPage.Row.open(HybridBattery.TITLE, HybridBattery.summary(host),
                    () -> HybridBattery.openPage(host)));
            if (VehicleIcon.patched()) rows.add(SettingsPage.Row.open(VehicleIcon.TITLE, VehicleIcon.summary(host),
                    () -> VehicleIcon.openPage(host)));
            if (BydGps.patched()) rows.add(SettingsPage.Row.open("GPS", BydGps.summary(host), () -> BydGps.openPage(host)));
            if (DisplaySize.patched()) rows.add(SettingsPage.Row.open("Display", "Density: " + DisplaySize.summary(host),
                    () -> DisplaySize.openPage(host)));
            if (rows.isEmpty()) rows.add(SettingsPage.Row.info("No settings", "None of the patches here has settings"));
            return rows;
        });
    }

    /** The groups on the page, for the row's summary in Maps' Settings. */
    private static List<String> groups() {
        List<String> list = new ArrayList<>();
        if (VoiceEngineSettings.patched() || BydNavigationVoice.patched()) list.add("Voice");
        if (NowPlayingSettings.patched()) list.add(NowPlayingSettings.TITLE);
        if (HybridBattery.patched()) list.add(HybridBattery.TITLE);
        if (VehicleIcon.patched()) list.add(VehicleIcon.TITLE);
        if (BydGps.patched()) list.add("GPS");
        if (DisplaySize.patched()) list.add("Display");
        return list;
    }

    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
