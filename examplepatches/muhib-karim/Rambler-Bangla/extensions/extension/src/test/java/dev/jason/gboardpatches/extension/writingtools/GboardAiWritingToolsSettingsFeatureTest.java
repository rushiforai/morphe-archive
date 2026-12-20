package dev.jason.gboardpatches.extension.writingtools;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.util.List;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsSettingsFeatureTest {
    @Test public void buildScreenShowsExactlyMasterAllKeyboardsAndBackendRows() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardAiWritingToolsSettingsFeature(null).buildScreen(host);
        assertEquals("AI Writing Tools", screen.getToolbarTitle()); assertEquals("AI Writing Tools", screen.getHeaderTitle());
        assertEquals("", screen.getHeaderSummary());
        GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "Enable AI Writing Tools");
        GboardPatchesSettingsContract.ToggleRow allKeyboardsRow = findToggleRow(screen.getRows(), "Support All Keyboards");
        GboardPatchesSettingsContract.SelectorRow backendRow = findSelectorRow(screen.getRows(), "Backend type"); assertNotNull(enabledRow);
        assertNotNull(allKeyboardsRow); assertNotNull(backendRow); assertEquals(3, screen.getRows().size());
        assertEquals("Force-show Corrections & suggestions > Writing tools > Show writing tools icon " + "in suggestion strip while typing. Force-stop and restart Gboard for " + "changes to take effect.", enabledRow.getSummary());
        assertEquals("When enabled, force writing tools to work on every keyboard. Force-stop " + "and restart Gboard for the change to take effect.", allKeyboardsRow.getSummary());
        assertEquals("If you select AI CORE or ASTREA, your account or device must be eligible to " + "enable it.", backendRow.getSummary());
        assertTrue(enabledRow.isChecked()); assertTrue(allKeyboardsRow.isChecked()); assertTrue(allKeyboardsRow.isEnabled());
        assertTrue(backendRow.isEnabled()); assertEquals("GBOARD_SERVER", backendRow.getCurrentValue());
    }
    @Test public void enablingFeatureUnlocksAllKeyboardsToggle() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen initialScreen = new GboardAiWritingToolsSettingsFeature(null).buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(initialScreen.getRows(), "Enable AI Writing Tools");
        enabledRow.getToggleAction().accept(true);
        GboardPatchesSettingsContract.Screen updatedScreen = new GboardAiWritingToolsSettingsFeature(null).buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow allKeyboardsRow = findToggleRow(updatedScreen.getRows(), "Support All Keyboards");
        assertTrue(allKeyboardsRow.isEnabled()); allKeyboardsRow.getToggleAction().accept(true);
        assertTrue(GboardAiWritingToolsSettings.readAllKeyboardsEnabled(preferences));
    }
    @Test public void masterOffDisablesAllKeyboardsAndBackendSelector() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        GboardAiWritingToolsSettings.writeEnabled(preferences, false); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardAiWritingToolsSettingsFeature(null).buildScreen(host);
        assertFalse(findToggleRow(screen.getRows(), "Support All Keyboards").isEnabled());
        assertFalse(findSelectorRow(screen.getRows(), "Backend type").isEnabled());
    }
    @Test public void backendSelectorOffersExactValuesPersistsChoiceAndRefreshes() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.SelectorRow backendRow = findSelectorRow(new GboardAiWritingToolsSettingsFeature(null).buildScreen(host).getRows(), "Backend type");
        backendRow.getAction().run();
        assertArrayEquals(new String[]{
            "GBOARD_SERVER", "PRIVATE_INFERENCE_AICORE", "PRIVATE_INFERENCE_ASTREA"
        }, host.choiceValues);
        assertEquals("GBOARD_SERVER", host.choiceCurrent); host.choiceConsumer.accept("PRIVATE_INFERENCE_ASTREA");
        assertEquals("PRIVATE_INFERENCE_ASTREA", GboardAiWritingToolsSettings.readBackendType(preferences)); assertEquals(1, host.refreshes);
    }
    private static GboardPatchesSettingsContract.ToggleRow findToggleRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.ToggleRow toggleRow && title.contentEquals(toggleRow.getTitle())) { return toggleRow; }
        }
        return null;
    }
    private static GboardPatchesSettingsContract.SelectorRow findSelectorRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.SelectorRow selectorRow && title.contentEquals(selectorRow.getTitle())) {
                return selectorRow;
            }
        }
        return null;
    }
}
