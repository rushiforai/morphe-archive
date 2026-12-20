package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Shared package-private helpers for keyboard settings features. */
final class GboardKeyboardFeatureSupport {
    static final String UNUSED_CUSTOM_VALUE = "__unused__";

    private GboardKeyboardFeatureSupport() { }

    static String t(Context c, int resId) { return GboardSettingsText.get(c, resId); }
    static Context ctx(GboardPatchesSettingsContract.FeatureHost host, Context fallback) {
        return host == null ? fallback : host.getContext();
    }

    static GboardPatchesSettingsContract.Screen emptyScreen(Context c, int titleRes, int summaryRes) {
        String title = t(c, titleRes);
        return new GboardPatchesSettingsContract.Screen(title, t(c, R.string.gboard_patches_header_badge),
                title, t(c, summaryRes), Collections.emptyList());
    }

    static GboardPatchesSettingsContract.Screen screen(Context c, int titleRes, int summaryRes,
            List<GboardPatchesSettingsContract.StatusBlock> status,
            List<GboardPatchesSettingsContract.Section> sections) {
        String title = t(c, titleRes);
        return new GboardPatchesSettingsContract.Screen(title, t(c, R.string.gboard_patches_header_badge),
                title, t(c, summaryRes), status, sections);
    }

    static GboardPatchesSettingsContract.ToggleRow toggle(Context c, GboardPatchesSettingsContract.FeatureHost host,
            int titleRes, int summaryRes, boolean enabled, boolean checked,
            GboardPatchesSettingsContract.ToggleAction onToggle) {
        return new GboardPatchesSettingsContract.ToggleRow(t(c, titleRes), t(c, summaryRes),
                enabled, checked, value -> { onToggle.accept(value); GboardPatchesSettingsContract.refresh(host); });
    }

    static void openRambler(GboardPatchesSettingsContract.FeatureHost host, Context textCtx, String section) {
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx(host, textCtx), section)) {
            GboardPatchesSettingsContract.showMessage(host, t(textCtx, R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    static void showChoice(GboardPatchesSettingsContract.FeatureHost host, String title, String[] labels,
            String[] values, String current, java.util.function.Consumer<String> onSelected) {
        GboardPatchesSettingsContract.showChoiceDialog(host, title, labels, values, current,
                UNUSED_CUSTOM_VALUE, () -> { }, selected -> {
                    onSelected.accept(selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }
}
