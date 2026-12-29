package app.morphe.extension.swiftkey;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 35)
public class ToolbarSettingsActivityTest {
    private SharedPreferences prefs;
    private final Locale defaultLocale = Locale.getDefault();
    @Before public void setup() {
        Locale.setDefault(Locale.ENGLISH);
        Application app = RuntimeEnvironment.getApplication();
        prefs = app.getSharedPreferences(ToolbarHooks.PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().putString("order", "2,4,0").apply();
    }
    @After public void restoreLocale() {
        Locale.setDefault(defaultLocale);
    }
    private List<View> flatten(View view) {
        List<View> result = new ArrayList<>(); result.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) result.addAll(flatten(group.getChildAt(i)));
        }
        return result;
    }
    private View find(ToolbarSettingsActivity activity, String label) {
        return flatten(activity.findViewById(android.R.id.content)).stream()
            .filter(view -> view instanceof TextView && label.contentEquals(((TextView) view).getText()))
            .findFirst().orElseThrow();
    }
    @Test public void editorSavesUserSelectionInsideAppPreferences() {
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            CheckBox check = (CheckBox) flatten(activity.findViewById(android.R.id.content)).stream()
                .filter(view -> view instanceof CheckBox && "Hide: GIF".contentEquals(view.getContentDescription()))
                .findFirst().orElseThrow();
            check.performClick();
            find(activity, "Save changes").performClick();
            assertEquals("2,0", prefs.getString("order", "")); assertTrue(prefs.getBoolean("enabled", false));
        }
    }
    @Test public void selectionIsDraftUntilSaved() {
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            find(controller.get(), "Themes").performClick();
            assertEquals("2,4,0", prefs.getString("order", ""));
        }
    }
    @Test public void reorderingPersistsInTheChosenOrder() {
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            flatten(activity.findViewById(android.R.id.content)).stream()
                .filter(view -> "Move Settings up".equals(view.getContentDescription()))
                .findFirst().orElseThrow().performClick();
            find(activity, "Save changes").performClick();
            assertEquals("2,0,4", prefs.getString("order", ""));
        }
    }
    @Test public void cannotRemoveLastShortcut() {
        prefs.edit().putString("order", "2").apply();
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            flatten(activity.findViewById(android.R.id.content)).stream()
                .filter(view -> "Hide: Clipboard".equals(view.getContentDescription()))
                .findFirst().orElseThrow().performClick();
            find(activity, "Save changes").performClick();
            assertEquals("2", prefs.getString("order", ""));
        }
    }
    @Test public void restoringNativeToolbarRequiresExplicitConfirmation() {
        prefs.edit().putBoolean("enabled", true).apply();
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            find(controller.get(), "Reset SwiftKey toolbar").performClick();
            assertTrue(prefs.getBoolean("enabled", false));
            ShadowAlertDialog.getLatestAlertDialog().getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertFalse(prefs.getBoolean("enabled", true)); assertFalse(prefs.contains("order"));
        }
    }
    @Test public void nativeScreenMeasuresOnNarrowDisplay() {
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            View root = controller.get().findViewById(android.R.id.content);
            root.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 320, 640);
            Button save = (Button) find(controller.get(), "Save changes");
            assertTrue(save.getMeasuredWidth() > 0); assertTrue(save.getMeasuredHeight() >= 48);
            assertTrue(save.getBottom() <= 640);
        }
    }
    @Test public void stockReorderEntryOpensVariableCountEditor() {
        Application app = RuntimeEnvironment.getApplication();
        View entry = new View(app);
        boolean[] originalOpened = {false};
        ToolbarHooks.bindEditor(entry, clicked -> originalOpened[0] = true);
        entry.performClick();
        Intent intent = org.robolectric.Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull(intent);
        assertEquals(ToolbarSettingsActivity.class.getName(), intent.getComponent().getClassName());
        assertTrue((intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertFalse(originalOpened[0]);
    }
    @Test public void userCanReduceSixNativeShortcutsToTwoWithoutRefilling() {
        prefs.edit().putString("order", "29,44,2,10,47,4").putBoolean("enabled", false).apply();
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            for (String label : List.of("Copilot", "Media", "Translator", "Search")) {
                flatten(activity.findViewById(android.R.id.content)).stream()
                    .filter(view -> ("Hide: " + label).equals(view.getContentDescription()))
                    .findFirst().orElseThrow().performClick();
            }
            find(activity, "Items selected: 2");
            find(activity, "Save changes").performClick();
            assertEquals("2,4", prefs.getString("order", ""));
            assertTrue(prefs.getBoolean("enabled", false));
            java.util.LinkedHashMap<Integer, String> available = new java.util.LinkedHashMap<>();
            for (int id : List.of(29, 44, 2, 10, 47, 4, 16)) available.put(id, String.valueOf(id));
            assertEquals(List.of("2", "4", "16"), ToolbarSelection.choose(available,
                ToolbarSelection.parse(prefs.getString("order", "")), 7));
        }
    }
    @Test public void editorFollowsTheDeviceLanguage() {
        Locale.setDefault(new Locale("ru", "RU"));
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            find(controller.get(), "Сохранить изменения");
            find(controller.get(), "Темы");
        }
        Locale.setDefault(new Locale("es", "ES"));
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            find(controller.get(), "Guardar cambios");
            find(controller.get(), "Temas");
        }
    }
    @Test public void topBarSizingControlsLiveInToolbarSettingsAndReset() {
        Application app = RuntimeEnvironment.getApplication();
        SharedPreferences modPrefs = ModSettings.preferences(app);
        modPrefs.edit()
            .putBoolean(ModSettings.SHOW_CANDIDATE_STRIP, false)
            .putInt(ModSettings.TOOLBAR_HEIGHT, 130)
            .putInt(ModSettings.TOOLBAR_ICON_SIZE, 120)
            .apply();
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            find(activity, "Top bars (candidates & toolbar)");
            find(activity, "Show candidate bar");
            find(activity, "Toolbar height");
            find(activity, "Toolbar icon size");
            find(activity, "Reset top bar sizes").performClick();
            assertTrue(modPrefs.getBoolean(ModSettings.SHOW_CANDIDATE_STRIP, false));
            assertEquals(ModSettings.TOOLBAR_HEIGHT_DEFAULT,
                modPrefs.getInt(ModSettings.TOOLBAR_HEIGHT, 0));
            assertEquals(ModSettings.TOOLBAR_ICON_SIZE_DEFAULT,
                modPrefs.getInt(ModSettings.TOOLBAR_ICON_SIZE, 0));
        }
    }
    @Test public void overflowSummaryAndManualMaxIconsPersistOnSave() {
        prefs.edit()
            .putString("order", "1,2,3,4,5,10")
            .putInt(ToolbarHooks.PREF_MAX_ICONS, 4)
            .putBoolean("enabled", true)
            .apply();
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            find(activity, "Items selected: 6");
            find(activity, "First 4 shown on bar, 2 more → “More”");
            find(activity, "+").performClick();
            find(activity, "First 5 shown on bar, 1 more → “More”");
            find(activity, "Save changes").performClick();
            assertEquals(5, prefs.getInt(ToolbarHooks.PREF_MAX_ICONS, 0));
        }
    }
    @Test public void overflowOnlySelectedTogglePersistsOnSave() {
        try (var controller = Robolectric.buildActivity(ToolbarSettingsActivity.class).setup()) {
            ToolbarSettingsActivity activity = controller.get();
            find(activity, "Show only selected in “More”").performClick();
            find(activity, "Save changes").performClick();
            assertTrue(prefs.getBoolean(ToolbarHooks.PREF_OVERFLOW_ONLY_SELECTED, false));
        }
    }
}
