package dev.jason.gboardpatches.extension.manualincognito;
import org.junit.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardManualIncognitoSettingsFeatureTest {
    @Test public void screenKeepsMasterPreviewAndDisablesChildrenWhenMasterIsOff() {
        GboardPatchesSettingsContract.Screen screen = feature().buildScreenForState(new GboardManualIncognitoSettings.RequestedPolicy(false, false, true, true), value -> { }, value -> { }, value -> { });
        assertEquals("Incognito mode", screen.getToolbarTitle()); assertEquals(1, screen.getSections().size());
        assertEquals("Behavior", screen.getSections().get(0).getTitle()); assertEquals(3, screen.getSections().get(0).getItems().size());
        GboardPatchesSettingsContract.ToggleRow master = toggle(screen, 0); GboardPatchesSettingsContract.ToggleRow clipboard = toggle(screen, 1);
        GboardPatchesSettingsContract.ToggleRow voice = toggle(screen, 2); assertTrue(master.isEnabled()); assertFalse(master.isChecked());
        assertFalse(clipboard.isEnabled()); assertFalse(voice.isEnabled()); assertTrue(clipboard.isChecked()); assertTrue(voice.isChecked());
        GboardPatchesSettingsContract.PreviewSpec preview = master.getPreviewSpec(); assertNotNull(preview);
        assertEquals(1, preview.getMediaItems().size()); assertTrue(preview.getMediaItems().get(0) instanceof GboardPatchesSettingsContract.PreviewImage);
        assertEquals("settings-previews/manualincognito/access_point.png", ((GboardPatchesSettingsContract.PreviewImage) preview.getMediaItems().get(0)).getAssetPath());
    }
    @Test public void toggleActionsForwardExactValues() {
        AtomicReference<Boolean> master = new AtomicReference<>(); AtomicReference<Boolean> clipboard = new AtomicReference<>();
        AtomicReference<Boolean> voice = new AtomicReference<>();
        GboardPatchesSettingsContract.Screen screen = feature().buildScreenForState(new GboardManualIncognitoSettings.RequestedPolicy(true, false, false, false), master::set, clipboard::set, voice::set);
        toggle(screen, 0).getToggleAction().accept(false); toggle(screen, 1).getToggleAction().accept(true);
        toggle(screen, 2).getToggleAction().accept(true); assertEquals(Boolean.FALSE, master.get()); assertEquals(Boolean.TRUE, clipboard.get());
        assertEquals(Boolean.TRUE, voice.get());
    }
    @Test public void previewAssetExists() {
        assertTrue(Files.exists(Path.of("..", "..", "patches", "src", "main", "resources", "settings-previews", "manualincognito", "access_point.png")));
    }
    private static GboardPatchesSettingsContract.ToggleRow toggle(GboardPatchesSettingsContract.Screen screen, int index) {
        return (GboardPatchesSettingsContract.ToggleRow) screen.getSections().get(0).getItems().get(index);
    }
    private static GboardManualIncognitoSettingsFeature feature() {
        return new GboardManualIncognitoSettingsFeature("Incognito mode", "Configure manual incognito.", "Gboard", "Behavior", "Add Incognito button", "Adds a toolbar button.", "Enable clipboard in incognito", "Allow clipboard.", "Enable voice typing in incognito", "Allow voice.", "Incognito settings unavailable", "Try again.");
    }
}
