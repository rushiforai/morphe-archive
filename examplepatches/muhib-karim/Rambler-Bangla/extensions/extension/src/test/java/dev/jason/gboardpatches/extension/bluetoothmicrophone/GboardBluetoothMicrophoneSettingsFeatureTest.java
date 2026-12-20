package dev.jason.gboardpatches.extension.bluetoothmicrophone;
import org.junit.*;
import java.util.List;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardBluetoothMicrophoneSettingsFeatureTest {
    @Test public void flatScreenShowsPersistedOnToggleWithExactCopy() {
        GboardBluetoothMicrophoneSettingsFeature feature = new GboardBluetoothMicrophoneSettingsFeature("Use Bluetooth microphone", "Voice typing -> Use Bluetooth microphone", "Gboard", "Bluetooth microphone unavailable", "Unable to load settings.", "Behavior");
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(true, value -> { });
        assertEquals("Use Bluetooth microphone", feature.getEntryTitle());
        assertEquals("Voice typing -> Use Bluetooth microphone", feature.getEntrySummary());
        assertEquals("Use Bluetooth microphone", screen.getToolbarTitle()); assertEquals("Use Bluetooth microphone", screen.getHeaderTitle());
        assertEquals("", screen.getHeaderSummary()); assertEquals(GboardPatchesSettingsContract.PanelStyle.FLAT, screen.getPanelStyle());
        assertEquals(1, screen.getSections().size()); List<GboardPatchesSettingsContract.Row> rows = screen.getRows(); assertEquals(1, rows.size());
        assertTrue(rows.get(0) instanceof GboardPatchesSettingsContract.ToggleRow);
        GboardPatchesSettingsContract.ToggleRow toggleRow = (GboardPatchesSettingsContract.ToggleRow) rows.get(0);
        assertEquals("Use Bluetooth microphone", toggleRow.getTitle()); assertEquals("Voice typing -> Use Bluetooth microphone", toggleRow.getSummary());
        assertTrue(toggleRow.isChecked()); assertTrue(toggleRow.isEnabled());
    }
}
