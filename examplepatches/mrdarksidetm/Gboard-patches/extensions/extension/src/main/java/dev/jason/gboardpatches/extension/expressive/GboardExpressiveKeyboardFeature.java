package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Expressive Keyboard master toggle and full-feature Hub Page. */
public final class GboardExpressiveKeyboardFeature
        implements GboardPatchesSettingsContract.Feature {
    private final String title;
    private final String summary;
    private final String badge;
    private final String toggleTitle;
    private final String toggleSummary;
    private final List<GboardPatchesSettingsContract.Feature> subPages;

    public GboardExpressiveKeyboardFeature(Context context) {
        this.title = textOrFallback(context, R.string.gboard_patches_expressive_title,
                "Expressive Keyboard");
        this.summary = textOrFallback(context, R.string.gboard_patches_expressive_summary,
                "Material 3 Expressive styles, Liquid Glass, shapes, physics, sounds & JS mods");
        this.badge = "BETA";
        this.toggleTitle = textOrFallback(context,
                R.string.gboard_patches_expressive_enable_title,
                "Enable Expressive Keyboard");
        this.toggleSummary = textOrFallback(context,
                R.string.gboard_patches_expressive_enable_summary,
                "Transforms Gboard with Expressive styles, shapes, shaders, audio & plugins (takes priority over Frosted Glass while on)");
        this.subPages = Collections.unmodifiableList(
                ExpressiveSettingsSubPages.allSubPages(context));
    }

    @Override
    public String getEntryTitle() {
        return title;
    }

    @Override
    public String getEntrySummary() {
        return summary;
    }

    @Override
    public String getEntryBadge() {
        return "BETA";
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.PALETTE;
    }

    @Override
    public boolean hasRootEntryToggle() {
        return true;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(context,
                GboardPatchesFeatureAvailability.FEATURE_EXPRESSIVE_KEYBOARD);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return subPages;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        SharedPreferences prefs = ExpressiveSettings.preferences(context);
        ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);
        boolean enabled = snap.enabled;

        GboardPatchesSettingsContract.ToggleRow masterToggle =
                new GboardPatchesSettingsContract.ToggleRow(
                        toggleTitle,
                        toggleSummary,
                        true,
                        enabled,
                        next -> {
                            ExpressiveSettings.setEnabled(prefs, next);
                            GboardPatchesSettingsContract.refresh(host);
                        });

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(
                "Expressive Keyboard",
                Collections.singletonList(masterToggle)));

        if (!enabled) {
            sections.add(new GboardPatchesSettingsContract.Section(
                    "Status",
                    Collections.singletonList(new GboardPatchesSettingsContract.DetailRow(
                            "Enable the switch above to unlock all Expressive features",
                            "Includes 9 design styles, 36 Material 3 Expressive key shapes, AGSL Liquid Glass, custom photo/video backgrounds, fonts, synthesized sounds, OpenGL shaders, and QuickJS mods.",
                            true))));
            return new GboardPatchesSettingsContract.Screen(
                    title, badge, title, summary,
                    Collections.emptyList(), sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    null).setMasterToggleFirst(true);
        }

        sections.add(new GboardPatchesSettingsContract.Section(
                "Quick Style Picker · " + snap.designStyle.title,
                Collections.singletonList(new GboardPatchesSettingsContract.CustomViewRow(
                        ExpressiveStyleCarouselView::create))));

        List<GboardPatchesSettingsContract.Row> featureRows = new ArrayList<>();
        for (GboardPatchesSettingsContract.Feature subPage : subPages) {
            featureRows.add(new GboardPatchesSettingsContract.NavigationRow(
                    subPage.getEntryTitle(),
                    subPage.getEntrySummary(),
                    true,
                    () -> GboardPatchesSettingsContract.openFeature(host, subPage)));
        }
        sections.add(new GboardPatchesSettingsContract.Section(
                "All Expressive Features", featureRows));

        return new GboardPatchesSettingsContract.Screen(
                title, badge, title,
                "Active style: " + snap.designStyle.title + " · Shape: " + snap.shapePreset.title,
                Collections.emptyList(), sections,
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                null).setMasterToggleFirst(true);
    }

    private static String textOrFallback(Context context, int resId, String fallback) {
        try {
            String value = GboardSettingsText.get(context, resId);
            return value == null || value.isEmpty() ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
