package app.template.extension.waze;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import app.template.extension.waze.MapStyles.Theme;

/** Exports and imports the colors, widths and labels of the map. Opened from the "Ursus patch settings" page. */
public final class MapStylesActivity extends PatchPageActivity {
    private static final int IMPORT = 1;
    private static final int EXPORT = 2;
    private static final int EDIT = 3;
    private static final String CHOSEN_THEME = "chosen_theme";

    /** The theme that a file is chosen for. Android can restart this page in the meantime. */
    private Theme chosenTheme = Theme.LIGHT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            chosenTheme = Theme.values()[savedInstanceState.getInt(CHOSEN_THEME)];
        }
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(CHOSEN_THEME, chosenTheme.ordinal());
    }

    /** Reads the styles, so not on the main thread. */
    private void refresh() {
        ThemePacks.EXECUTOR.execute(() -> {
            Map<Theme, Map<String, String>> styles = new EnumMap<>(Theme.class);
            Map<Theme, Integer> changes = new EnumMap<>(Theme.class);
            for (Theme theme : Theme.values()) {
                changes.put(theme, MapStyles.changeCount(this, theme));
                try {
                    styles.put(theme, MapStyles.valuesInUse(this, theme));
                } catch (Exception e) {
                    // The card is then without a sample map.
                    Log.e(MapStyles.TAG, "Could not read the style " + theme.id, e);
                    styles.put(theme, new HashMap<>());
                }
            }
            runOnUiThread(() -> {
                if (!isDestroyed()) show(styles, changes);
            });
        });
    }

    private void show(Map<Theme, Map<String, String>> styles, Map<Theme, Integer> changes) {
        content.removeAllViews();
        header("Map Styles Editor", "Edit the main colors and widths here. To change everything, export the "
                + "style, change the file and import it again. A higher zoom number is "
                + "further out.");
        for (Theme theme : Theme.values()) addCard(theme, styles.get(theme), changes.get(theme));
    }

    private void addCard(Theme theme, Map<String, String> values, int changes) {
        LinearLayout card = card();
        card.addView(label(theme.title, 18, textColor, true));
        TextView details = label(changes == 0 ? "Original style" : count(changes) + " changed", 14,
                faintColor, false);
        details.setPadding(0, dp(2), 0, dp(12));
        card.addView(details);

        if (!values.isEmpty()) {
            card.addView(withZoom(new MapStylePreview(this, values)));
        }

        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(0, dp(16), 0, 0);
        buttons.addView(iconButton("Edit", PatchIcon.EDIT, 0xFF0075E3, 0xFFFFFFFF, () -> edit(theme)),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        buttons.addView(smallButton("Import", PatchIcon.OPEN_FROM, textColor, () -> importFile(theme)));
        buttons.addView(smallButton("Export", PatchIcon.COPY_TO, textColor, () -> exportFile(theme)));
        if (changes > 0) {
            buttons.addView(smallButton("Reset to original", PatchIcon.RESTORE, deleteColor,
                    () -> askToReset(theme, changes)));
        }
        card.addView(buttons);
    }

    private void edit(Theme theme) {
        chosenTheme = theme;
        start(new Intent(this, MapStyleEditorActivity.class)
                .putExtra(MapStyleEditorActivity.THEME, theme.name()), EDIT);
    }

    private void importFile(Theme theme) {
        chosenTheme = theme;
        // Some file apps don't know the type of a JSON file, so all files can be chosen.
        start(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), IMPORT);
    }

    private void exportFile(Theme theme) {
        chosenTheme = theme;
        start(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, theme.id + ".json"), EXPORT);
    }

    private void askToReset(Theme theme, int changes) {
        new AlertDialog.Builder(this)
                .setTitle("Reset \"" + theme.title + "\"?")
                .setMessage("This removes " + count(changes) + " that you changed. Export the style "
                        + "first if you want to keep them.")
                .setPositiveButton("Reset", (dialog, button) -> run(() -> {
                    MapStyles.reset(this, theme);
                    changed("\"" + theme.title + "\" is the original style again.");
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == EDIT && result == RESULT_OK) {
            changed("\"" + chosenTheme.title + "\" is saved.");
            return;
        }
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri file = data.getData();
        Theme theme = chosenTheme;
        if (request == IMPORT) {
            run(() -> {
                boolean wasChanged = MapStyles.changeCount(this, theme) > 0;
                int changes = MapStyles.importStyle(this, theme, file);
                if (changes == 0 && !wasChanged) {
                    ThemePacks.toast("The file has the original values, so nothing changes");
                } else {
                    changed("\"" + theme.title + "\" now has " + count(changes) + " changed.");
                }
            });
        } else if (request == EXPORT) {
            run(() -> {
                MapStyles.exportStyle(this, theme, file);
                ThemePacks.toast("Exported \"" + theme.title + "\"");
            });
        }
    }

    private void changed(String message) {
        runOnUiThread(() -> {
            if (isDestroyed() || isFinishing()) return;
            refresh();
            PatchSettings.askToRestart(this, message);
        });
    }

    private interface Action {
        void run() throws Exception;
    }

    /** Reads and writes files, so not on the main thread. */
    private void run(Action action) {
        ThemePacks.EXECUTOR.execute(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                Log.e(MapStyles.TAG, "Could not change the map style", t);
                ThemePacks.toast("Nothing was changed. " + ThemePacks.message(t));
            }
        });
    }

    private static String count(int values) {
        return values == 1 ? "1 value" : values + " values";
    }
}
