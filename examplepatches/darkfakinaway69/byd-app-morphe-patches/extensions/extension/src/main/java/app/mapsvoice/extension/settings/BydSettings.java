package app.mapsvoice.extension.settings;

import static app.mapsvoice.words.Words.t;

import app.mapsvoice.words.Words;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.VoiceEngineSettings;
import app.mapsvoice.extension.livecard.nowplaying.NowPlayingSettings;
import app.mapsvoice.extension.maps.byd.BydGps;
import app.mapsvoice.extension.maps.byd.BydNavigationVoice;
import app.mapsvoice.extension.patchlog.PatchLog;
import app.mapsvoice.extension.maps.byd.HybridBattery;
import app.mapsvoice.extension.maps.display.DisplaySize;
import app.mapsvoice.extension.maps.speed.FasterMaps;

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

    // ---- The row in Maps' Settings ----

    /** The Settings screen as Maps last made it: its context, and the view it goes in. */
    private static WeakReference<Context> place = new WeakReference<>(null);
    private static WeakReference<View> frame = new WeakReference<>(null);
    /** About & help's item, while Maps adds ours. */
    private static Object about;

    /** Injection points: Maps makes its Settings screen. */
    public static void screen(View container) {
        frame = new WeakReference<>(container);
    }

    public static void screen(Context context) {
        place = new WeakReference<>(context);
    }

    /** Injection point: Maps is about to add About & help. The item for our row, to add first, or null to add none. */
    public static Object beforeAbout(Object item) {
        about = item;
        try {
            return newItem(item, t(TITLE), BydSettings::open, String.join(", ", groups()));
        } catch (Throwable t) {
            Log.w(TAG, "no row in Maps' Settings", t);
            return null;
        }
    }

    /** Injection point: About & help's own item, which Maps adds next. */
    public static Object about() {
        Object item = about;
        about = null;
        return item;
    }

    /** An item of Maps' Settings like [like], with a row that has this title, action and text. The patch writes it. */
    private static Object newItem(Object like, CharSequence title, Runnable open, CharSequence text) {
        throw new IllegalStateException("not patched");
    }

    private static void open() {
        View container = frame.get();
        Activity host = activityOf(place.get());
        if (host == null && container != null) host = activityOf(container.getContext());
        if (host == null || host.isFinishing()) Log.w(TAG, "no activity for the settings");
        else open(host, container);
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
            if (BydGps.patched()) rows.add(SettingsPage.Row.open("GPS", BydGps.summary(host), () -> BydGps.openPage(host)));
            if (DisplaySize.patched()) rows.add(SettingsPage.Row.open("Display", t("Density: {0}", DisplaySize.summary(host)),
                    () -> DisplaySize.openPage(host)));
            if (FasterMaps.patched()) rows.add(SettingsPage.Row.open(FasterMaps.TITLE, FasterMaps.summary(host),
                    () -> FasterMaps.openPage(host)));
            if (PatchLog.patched()) rows.add(SettingsPage.Row.open("Patch log", PatchLog.summary(host), () -> PatchLog.openMenu(host)));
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
        if (BydGps.patched()) list.add("GPS");
        if (DisplaySize.patched()) list.add("Display");
        if (FasterMaps.patched()) list.add(FasterMaps.TITLE);
        if (PatchLog.patched()) list.add("Patch log");
        list.replaceAll(Words::t);
        return list;
    }

    /** The activity a context belongs to: itself, or one it was made from. */
    private static Activity activityOf(Context context) {
        if (context == null || context instanceof Activity) return (Activity) context;
        return context instanceof ContextWrapper ? activityOf(((ContextWrapper) context).getBaseContext()) : null;
    }
}
