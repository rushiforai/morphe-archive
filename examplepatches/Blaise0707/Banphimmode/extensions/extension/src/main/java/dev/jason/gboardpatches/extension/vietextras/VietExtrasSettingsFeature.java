package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.Intent;

import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** Entry in Gboard's settings under Patches that opens the screen for this package. */
public final class VietExtrasSettingsFeature implements GboardPatchesSettingsContract.Feature {
    @Override
    public String getEntryTitle() {
        return "Gboard Việt+";
    }

    @Override
    public String getEntrySummary() {
        return "Gõ và vuốt tiếng Việt, sticker, gõ tắt, máy tính, sao lưu";
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.KEYBOARD;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasAnyFeature(context,
                ExtrasSettings.FEATURE_STICKERS, ExtrasSettings.FEATURE_SWIPE,
                ExtrasSettings.FEATURE_SHORTCUTS, ExtrasSettings.FEATURE_SHAKE,
                ExtrasSettings.FEATURE_LANGUAGE_KEY, ExtrasSettings.FEATURE_TRACKPAD);
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        open(host);
    }

    /** Only reached through the settings search. */
    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        List<GboardPatchesSettingsContract.Row> rows = Collections.singletonList(
                new GboardPatchesSettingsContract.CommandRow(
                        "Mở cài đặt Gboard Việt+", getEntrySummary(), true, () -> open(host)));
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), "GBOARD", getEntryTitle(), getEntrySummary(),
                Collections.emptyList(),
                Collections.singletonList(
                        new GboardPatchesSettingsContract.Section(null, rows)));
    }

    private static void open(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        context.startActivity(new Intent(context, GboardVietExtrasSettingsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}
