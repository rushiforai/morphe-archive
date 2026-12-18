package dev.jason.gboardpatches.extension.frostedglass;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Standalone settings entry for the true AMOLED pure-black dark theme mode. */
public final class GboardAmoledBlackSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;

    public GboardAmoledBlackSettingsFeature(Context context) {
        entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_amoled_black_title);
        entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_amoled_black_summary);
        headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && GboardPatchesFeatureAvailability.hasFeature(
                        context, GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host == null ? null : host.getContext();
        if (context == null) {
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle, headerBadge, entryTitle, entrySummary,
                    Collections.emptyList(), Collections.emptyList());
        }
        boolean enabled = GboardPatchesSettings.readRuntimeSetting(
                context,
                GboardFrostedGlassSettings::readAmoledBlackEnabled,
                false);
        GboardPatchesSettingsContract.ToggleRow toggleRow =
                new GboardPatchesSettingsContract.ToggleRow(
                        entryTitle,
                        entrySummary,
                        true,
                        enabled,
                        value -> {
                            if (!GboardFrostedGlassSettings.writeAmoledBlackEnabled(context, value)) {
                                Log.w(TAG, "Failed to persist AMOLED black theme state");
                            }
                            GboardPatchesSettingsContract.refresh(host);
                        });
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        null, Collections.singletonList(toggleRow))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }
}
