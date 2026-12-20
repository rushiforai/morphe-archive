package dev.jason.gboardpatches.extension.flagsettings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.Collections;
import dev.jason.gboardpatches.extension.settings.*;

public class GboardBooleanFlagSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public interface SettingsStore {
        void ensureDefault(SharedPreferences preferences);
        boolean readEnabled(SharedPreferences preferences);
        boolean writeEnabled(SharedPreferences preferences, boolean enabled);
    }
    private static final String TAG = "GboardPatches";
    private final String featureMarker, entryTitle, entrySummary, toggleTitle, headerBadge, errorTitle, errorSummary, sectionTitle;
    private final GboardPatchesSettingsContract.PreviewSpec previewSpec;
    private final SettingsStore settingsStore;
    private String restartKey;

    public GboardBooleanFlagSettingsFeature(String fm, String et, String es, String tt, String hb, String errT, String errS, String st,
            GboardPatchesSettingsContract.PreviewSpec ps, SettingsStore ss) {
        featureMarker = fm; entryTitle = et; entrySummary = es; toggleTitle = tt; headerBadge = hb;
        errorTitle = errT; errorSummary = errS; sectionTitle = st; previewSpec = ps; settingsStore = ss;
    }

    protected final void declareRestartRequired(String preferenceKey) { this.restartKey = preferenceKey; }
    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, featureMarker); }

    @Override public Boolean isEntryActive(Context c) {
        if (c == null || settingsStore == null) return null;
        SharedPreferences p = GboardPatchesSettings.preferencesOrNull(c); if (p == null) return null;
        try { return settingsStore.readEnabled(p); } catch (Throwable ignored) { return null; }
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null || settingsStore == null) return buildErrorScreen();
            SharedPreferences p = GboardPatchesSettings.preferences(host.getContext());
            settingsStore.ensureDefault(p);
            return buildScreenForState(settingsStore.readEnabled(p), en -> settingsStore.writeEnabled(p, en));
        } catch (Throwable throwable) {
            try { Log.w(TAG, "Failed to render flag settings: " + featureMarker, throwable); } catch (Throwable ignored) {}
            return buildErrorScreen();
        }
    }

    public final GboardPatchesSettingsContract.Screen buildScreenForState(boolean enabled, GboardPatchesSettingsContract.ToggleAction toggleAction) {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "", Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(sectionTitle, Collections.singletonList(
                        new GboardPatchesSettingsContract.ToggleRow(toggleTitle, entrySummary, true, enabled, toggleAction, previewSpec).setRestartRequired(restartKey)))),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }
}
