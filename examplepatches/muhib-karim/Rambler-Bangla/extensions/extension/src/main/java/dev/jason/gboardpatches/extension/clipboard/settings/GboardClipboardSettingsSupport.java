package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

final class GboardClipboardSettingsSupport {
    private GboardClipboardSettingsSupport() { }

    static String readSelectionValue(SharedPreferences preferences, String key, String defaultValue) {
        return GboardClipboardSettings.readStringPreference(preferences, key, defaultValue);
    }

    static String formatCustomMinutesLabel(Context context, int minutes) {
        String label = GboardSettingsText.quantity(context, R.plurals.gboard_patches_minutes, minutes)
                .replace(Integer.toString(minutes), "").trim();
        return GboardSettingsText.format(context, R.string.gboard_patches_custom_minutes_value, minutes, label);
    }

    static String formatCustomCountLabel(Context context, int count) {
        return GboardSettingsText.format(context, R.string.gboard_patches_custom_count_value, count);
    }

    static GboardPatchesSettingsContract.PreviewSpec preview(Context ctx, int titleRes,
            GboardPatchesSettingsContract.PreviewLayout layout, String path1, int cap1, String path2, int cap2) {
        return new GboardPatchesSettingsContract.PreviewSpec(GboardSettingsText.get(ctx, titleRes), "", layout,
                new GboardPatchesSettingsContract.PreviewImage(path1, GboardSettingsText.get(ctx, cap1)),
                new GboardPatchesSettingsContract.PreviewImage(path2, GboardSettingsText.get(ctx, cap2)));
    }

    static GboardPatchesSettingsContract.PreviewSpec singlePreview(Context ctx, int titleRes, String path, int capRes) {
        return new GboardPatchesSettingsContract.PreviewSpec(GboardSettingsText.get(ctx, titleRes), "",
                new GboardPatchesSettingsContract.PreviewImage(path, GboardSettingsText.get(ctx, capRes)));
    }
}
