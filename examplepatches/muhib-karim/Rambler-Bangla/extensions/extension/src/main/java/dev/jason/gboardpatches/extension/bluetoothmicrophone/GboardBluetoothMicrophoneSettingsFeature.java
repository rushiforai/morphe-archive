package dev.jason.gboardpatches.extension.bluetoothmicrophone;

import android.content.*;
import android.util.Log;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardBluetoothMicrophoneSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches";
    private final String entryTitle, entrySummary, headerBadge, errorTitle, errorSummary, sectionTitle;

    public GboardBluetoothMicrophoneSettingsFeature(Context ctx) {
        this(GboardSettingsText.get(ctx, R.string.gboard_patches_bluetooth_microphone_title),
                GboardSettingsText.get(ctx, R.string.gboard_patches_bluetooth_microphone_summary),
                GboardSettingsText.get(ctx, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(ctx, R.string.gboard_patches_bluetooth_microphone_error_title),
                GboardSettingsText.get(ctx, R.string.gboard_patches_bluetooth_microphone_error_summary),
                GboardSettingsText.get(ctx, R.string.gboard_patches_bluetooth_microphone_section_behavior));
    }
    GboardBluetoothMicrophoneSettingsFeature(String t, String s, String b, String et, String es, String st) {
        this.entryTitle = t; this.entrySummary = s; this.headerBadge = b; this.errorTitle = et; this.errorSummary = es; this.sectionTitle = st;
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_BLUETOOTH_MICROPHONE);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errScreen();
            SharedPreferences p = GboardPatchesSettings.preferences(host.getContext());
            GboardBluetoothMicrophoneSettings.ensureDefault(p);
            return buildScreenForState(GboardBluetoothMicrophoneSettings.readEnabled(p), v -> GboardBluetoothMicrophoneSettings.writeEnabled(p, v));
        } catch (Throwable t) { Log.w(TAG, "Failed to render Bluetooth microphone settings", t); return errScreen(); }
    }

    Screen buildScreenForState(boolean enabled, ToggleAction action) {
        return new Screen(entryTitle, headerBadge, entryTitle, "", Collections.emptyList(),
                Collections.singletonList(new Section(sectionTitle, Collections.singletonList(
                        new ToggleRow(entryTitle, entrySummary, true, enabled, action)))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    private Screen errScreen() {
        return new Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new StatusBlock(errorTitle, errorSummary, StatusTone.WARNING)), Collections.emptyList());
    }
}
