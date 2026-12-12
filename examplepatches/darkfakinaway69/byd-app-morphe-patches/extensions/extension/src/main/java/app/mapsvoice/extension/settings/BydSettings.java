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
import app.mapsvoice.extension.maps.display.DisplaySize;

/**
 * "Morphe BYD Settings": the one row this bundle adds to Maps' Settings (before About & help). It opens a page in
 * Maps' own look with a row for each of this bundle's patches in this Maps that has settings; each opens that
 * patch's page.
 * <p>
 * Each patch that has settings says so by turning its {@code patched()} on (the patches change its body), so the page
 * lists only the patches in this Maps. The row itself is added once, by the first such patch.
 */
public final class BydSettings {
    public static final String TITLE = "Morphe BYD Settings";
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
            StringBuilder text = new StringBuilder();
            for (Entry entry : entries()) {
                if (text.length() > 0) text.append(", ");
                text.append(entry.title);
            }
            return text.toString();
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

    private static void open(Activity host, View sample) {
        SettingsPage.open(host, sample, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            for (Entry entry : entries()) {
                rows.add(SettingsPage.Row.open(entry.title, entry.summary(host), () -> entry.open(host)));
            }
            if (rows.isEmpty()) rows.add(SettingsPage.Row.info("No settings", "None of the patches here has settings"));
            return rows;
        });
    }

    /** A patch's settings. */
    private abstract static class Entry {
        final String title;

        Entry(String title) {
            this.title = title;
        }

        abstract String summary(Context context);

        abstract void open(Activity host);
    }

    /** The patches in this Maps with settings, in the order shown. */
    private static List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        if (VoiceEngineSettings.patched()) list.add(new Entry(VoiceEngineSettings.TITLE) {
            String summary(Context c) {
                return VoiceEngineSettings.getSettingsSummary(c);
            }

            void open(Activity host) {
                VoiceEngineSettings.openPage(host);
            }
        });
        if (NowPlayingSettings.patched()) list.add(new Entry(NowPlayingSettings.TITLE) {
            String summary(Context c) {
                return NowPlayingSettings.getSettingsSummary(c);
            }

            void open(Activity host) {
                NowPlayingSettings.openPage(host);
            }
        });
        if (BydGps.patched()) list.add(new Entry(BydGps.TITLE) {
            String summary(Context c) {
                return BydGps.summary(c);
            }

            void open(Activity host) {
                BydGps.openPage(host);
            }
        });
        if (BydNavigationVoice.patched()) list.add(new Entry(BydNavigationVoice.TITLE) {
            String summary(Context c) {
                return BydNavigationVoice.summary(c);
            }

            void open(Activity host) {
                BydNavigationVoice.openPage(host);
            }
        });
        if (DisplaySize.patched()) list.add(new Entry(DisplaySize.TITLE) {
            String summary(Context c) {
                return DisplaySize.summary(c);
            }

            void open(Activity host) {
                DisplaySize.openPage(host);
            }
        });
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
