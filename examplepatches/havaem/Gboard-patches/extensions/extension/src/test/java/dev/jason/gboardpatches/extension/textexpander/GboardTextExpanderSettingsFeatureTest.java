package dev.jason.gboardpatches.extension.textexpander;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardTextExpanderSettingsFeatureTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);

    @Test public void addIsAlwaysInReachAndExportNeedsAShortcut() {
        assertEquals("Add shortcut", screen().getPrimaryAction().getTitle());
        assertTrue(titles().contains("No shortcuts yet"));
        assertFalse(titles().contains("Export shortcuts"));

        GboardTextExpanderSettings.writeShortcuts(preferences, Map.of(";a", "Hanoi"));
        assertEquals("Add shortcut", screen().getPrimaryAction().getTitle());
        assertFalse(titles().contains("No shortcuts yet"));
        assertTrue(titles().contains("Export shortcuts"));
    }

    @Test public void deletingAsksFirstAndCancelKeepsTheEditorOpen() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<Map<String, String>> saved = new ArrayList<>();
        GboardTextExpanderEditDialog.show(new GboardPatchesSettingsTestHost(activity),
                Map.of(";a", "Hanoi"), Map.of(), ";a", saved::add);
        AlertDialog editor = ShadowAlertDialog.getLatestAlertDialog();

        press(editor, AlertDialog.BUTTON_NEUTRAL);
        press(ShadowAlertDialog.getLatestAlertDialog(), AlertDialog.BUTTON_NEGATIVE);
        assertTrue(saved.isEmpty());
        assertTrue(editor.isShowing());

        press(editor, AlertDialog.BUTTON_NEUTRAL);
        press(ShadowAlertDialog.getLatestAlertDialog(), AlertDialog.BUTTON_POSITIVE);
        assertEquals(List.of(Map.of()), saved);
        assertFalse(editor.isShowing());
    }

    @Test public void newShortcutIsSavedForEveryApp() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<Map<String, String>> saved = new ArrayList<>();
        GboardTextExpanderEditDialog.show(new GboardPatchesSettingsTestHost(activity),
                Map.of(), Map.of("com.zing.zalo", "Zalo"), null, saved::add);
        AlertDialog editor = ShadowAlertDialog.getLatestAlertDialog();
        List<EditText> fields = new ArrayList<>();
        collectFields(editor.getWindow().getDecorView(), fields);

        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertTrue(editor.isShowing());
        fields.get(0).setText(";a");
        fields.get(1).setText("Hanoi");
        press(editor, AlertDialog.BUTTON_POSITIVE);
        assertEquals(List.of(Map.of(";a", "Hanoi")), saved);
        assertFalse(editor.isShowing());
    }

    private static void collectFields(View view, List<EditText> fields) {
        if (view instanceof EditText field) fields.add(field);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                collectFields(group.getChildAt(i), fields);
            }
        }
    }

    private static void press(AlertDialog dialog, int button) {
        dialog.getButton(button).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private GboardPatchesSettingsContract.Screen screen() {
        return new GboardTextExpanderSettingsFeature(context)
                .buildScreen(new GboardPatchesSettingsTestHost(context));
    }

    private List<String> titles() {
        List<String> titles = new ArrayList<>();
        for (GboardPatchesSettingsContract.Row row : screen().getRows()) {
            titles.add(String.valueOf(row.getTitle()));
        }
        return titles;
    }
}
