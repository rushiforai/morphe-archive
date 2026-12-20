package dev.jason.gboardpatches.extension.swipedismiss;

import android.content.Context;
import android.util.Log;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardSwipeDismissSettingsFeature implements Feature {
    private final String title, summary, badge, enabledTitle, enabledSummary, section;

    public GboardSwipeDismissSettingsFeature(Context c) {
        title = GboardSettingsText.get(c, R.string.gboard_patches_swipe_dismiss_title);
        summary = GboardSettingsText.get(c, R.string.gboard_patches_swipe_dismiss_summary);
        badge = GboardSettingsText.get(c, R.string.gboard_patches_header_badge);
        enabledTitle = GboardSettingsText.get(c, R.string.gboard_patches_swipe_dismiss_enabled_title);
        enabledSummary = GboardSettingsText.get(c, R.string.gboard_patches_swipe_dismiss_enabled_summary);
        section = GboardSettingsText.get(c, R.string.gboard_patches_swipe_dismiss_section);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return summary; }
    @Override public boolean isAvailable(Context c) {
        return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_SWIPE_DISMISS);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            Context c = host.getContext();
            return buildScreenForState(GboardSwipeDismissSettings.readEnabled(c), v -> GboardSwipeDismissSettings.writeEnabled(c, v));
        } catch (Throwable failure) { Log.w("GboardPatches", "Failed to render swipe dismiss settings", failure); return errorScreen(); }
    }

    Screen buildScreenForState(boolean enabled, ToggleAction toggleAction) {
        return new Screen(title, badge, title, summary, Collections.emptyList(), Collections.singletonList(
                new Section(section, Collections.singletonList(new ToggleRow(enabledTitle, enabledSummary, true, enabled, toggleAction)))));
    }

    private Screen errorScreen() {
        return new Screen(title, badge, title, summary,
                Collections.singletonList(new StatusBlock(title, summary, StatusTone.WARNING)), Collections.emptyList());
    }
}
