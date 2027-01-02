package app.lowmist.extension.telegramx.settings;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Adds a row to the settings of Telegram X that opens the settings of the patches.
 */
@SuppressWarnings("unused")
public final class SettingsPatch {

    private SettingsPatch() {
    }

    /**
     * @return The keys of the settings that belong to applied patches.
     */
    static List<String> getIncludedSettings() {
        List<String> keys = new ArrayList<>();
        addIncludedSettings(keys);
        return Collections.unmodifiableList(keys);
    }

    private static void addIncludedSettings(List<String> keys) {
        // Modified during patching.
    }

    /**
     * Creates a row of the app, which is an obfuscated class. The extension only gives it back to the app.
     */
    private static Object createRow(int viewId, int iconId, int titleId) {
        throw new IllegalStateException("Modified during patching");
    }

    /**
     * Creates the space between two groups of rows.
     */
    private static Object createSeparator() {
        throw new IllegalStateException("Modified during patching");
    }

    /**
     * Injection point.
     *
     * @param rows The rows of the settings so far. The last one is a normal row.
     */
    public static void addSettingsRow(List<Object> rows) {
        try {
            Object separator = createSeparator();
            Object row = createRow(
                    getRowId(),
                    ResourceUtils.getDrawableIdentifier("baseline_extension_24"),
                    ResourceUtils.getStringIdentifier("lowmist_settings_title")
            );
            // Only now, so nothing is added if one of them fails.
            rows.add(separator);
            rows.add(row);
        } catch (Exception ex) {
            Logger.printException(() -> "addSettingsRow failure", ex);
        }
    }

    /**
     * Injection point.
     *
     * @return If it was the row that is added above.
     */
    public static boolean onRowClicked(View view) {
        try {
            if (view.getId() != getRowId()) return false;

            Context context = view.getContext();
            context.startActivity(new Intent(context, LowMistSettingsActivity.class));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "onRowClicked failure", ex);
            return false;
        }
    }

    private static int getRowId() {
        return ResourceUtils.getIdIdentifier("lowmist_settings");
    }
}
