package app.morphe.extension.swiftkey.mods.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceConfig;
import java.util.List;
import org.junit.Test;

public class SwiftKeyConflictDetectorTest {

    @Test
    public void noConflictsWhenNativeSettingsAreCompatible() {
        SwiftKeyConflictDetector.NativeState clean = new SwiftKeyConflictDetector.NativeState(
                true, true, false, false, false, true, false, false);
        assertTrue(SwiftKeyConflictDetector.detectAppearanceConflicts(clean, true, true, false).isEmpty());
        assertTrue(SwiftKeyConflictDetector.detectLayoutStudioConflicts(clean, 5, true).isEmpty());
        assertTrue(SwiftKeyConflictDetector.detectGigaAmConflicts(clean, GigaAmVoiceConfig.ENGINE_GIGAAM).isEmpty());
    }

    @Test
    public void detectsAppearanceConflicts() {
        SwiftKeyConflictDetector.NativeState state = new SwiftKeyConflictDetector.NativeState(
                false, false, false, false, false, true, false, false);
        List<String> warnings = SwiftKeyConflictDetector.detectAppearanceConflicts(state, true, true, true);
        assertEquals(3, warnings.size());
    }

    @Test
    public void detectsLayoutStudioConflictsOnlyWhenRelevant() {
        SwiftKeyConflictDetector.NativeState state = new SwiftKeyConflictDetector.NativeState(
                true, true, true, true, true, true, false, false);
        // Only built-in arrows + native arrow row is a real conflict
        assertEquals(1, SwiftKeyConflictDetector.detectLayoutStudioConflicts(state, 5, true).size());
        assertTrue(SwiftKeyConflictDetector.detectLayoutStudioConflicts(state, 5, false).isEmpty());
    }

    @Test
    public void detectsGigaAmConflicts() {
        SwiftKeyConflictDetector.NativeState state = new SwiftKeyConflictDetector.NativeState(
                true, true, false, false, false, false, true, false);
        // System engine + stock whisper ON + stripped model + voice OFF => 2 warnings
        assertEquals(2, SwiftKeyConflictDetector.detectGigaAmConflicts(state, GigaAmVoiceConfig.ENGINE_SYSTEM).size());
        // GigaAM engine => only voice OFF warning (1)
        assertEquals(1, SwiftKeyConflictDetector.detectGigaAmConflicts(state, GigaAmVoiceConfig.ENGINE_GIGAAM).size());
    }
}
