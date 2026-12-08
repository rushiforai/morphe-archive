package dev.jason.gboardpatches.extension.suggestionslots;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class GboardSuggestionSlotsRuntimeTest {
    @Test public void stripsThatDoNotAskForThreeKeepTheirCount() {
        assertEquals(9, GboardSuggestionSlotsRuntime.count(null, 9));
        assertEquals(1, GboardSuggestionSlotsRuntime.count(null, 1));
    }

    @Test public void unreadableSettingsKeepGboardsThree() {
        assertEquals(3, GboardSuggestionSlotsRuntime.count(null, 3));
        assertEquals(3, GboardSuggestionSlotsRuntime.read(null));
    }
}
