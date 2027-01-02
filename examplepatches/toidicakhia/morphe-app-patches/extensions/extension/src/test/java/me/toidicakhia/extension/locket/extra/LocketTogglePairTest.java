package me.toidicakhia.extension.locket.extra;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static me.toidicakhia.extension.locket.extra.LocketTogglePair.GHOST;
import static me.toidicakhia.extension.locket.extra.LocketTogglePair.REMINDERS;
import static org.junit.jupiter.api.Assertions.*;

class LocketTogglePairTest {
    private static final String[] FEATURES = {"ghostLockets", "ghostChat", "streakSilencer", "dailyReminderSilencer"};
    private final InMemorySharedPreferences prefs = new InMemorySharedPreferences();
    private Field cache;
    private Object previous;

    @BeforeEach
    void bind() throws ReflectiveOperationException {
        cache = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cache.setAccessible(true);
        previous = cache.get(null);
        cache.set(null, prefs);
        for (String feature : FEATURES) LocketSettings.markApplied(feature);
    }

    @AfterEach
    void unbind() throws ReflectiveOperationException {
        cache.set(null, previous);
        for (String feature : FEATURES) LocketSettings.unmarkApplied(feature);
    }

    @Test
    void firstEnableAndLastTarget() {
        assertEquals(0, GHOST.selected());
        GHOST.setEnabled(null, true);
        assertEquals(3, GHOST.selected());
        GHOST.setTarget(null, 1, false);
        GHOST.setTarget(null, 2, false);
        assertEquals(0, GHOST.selected());
        GHOST.setEnabled(null, true);
        assertEquals(2, GHOST.selected());
    }

    @Test
    void legacySelectionSurvivesPauseAndOff() {
        prefs.edit().putBoolean(LocketSettings.GHOST_LOCKETS.key(), true)
                .putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertEquals(1, GHOST.selected());
        assertFalse(prefs.contains(LocketSettings.GHOST_CHAT.key()));
        GHOST.setEnabled(null, false);
        assertFalse(LocketSettings.GHOST_LOCKETS.get());
        GHOST.setEnabled(null, true);
        assertTrue(LocketSettings.GHOST_LOCKETS.get());
        assertFalse(LocketSettings.GHOST_CHAT.get());
    }

    @Test
    void reducedBuildRestrictsWrites() {
        LocketSettings.unmarkApplied("ghostChat");
        GHOST.setEnabled(null, true);
        assertEquals(1, GHOST.selected());
        assertFalse(prefs.contains(LocketSettings.GHOST_CHAT.key()));
        GHOST.setEnabled(null, false);
        LocketSettings.unmarkApplied("ghostLockets");
        assertEquals(0, GHOST.installed());
        LocketSettings.markApplied("ghostChat");
        GHOST.setEnabled(null, true);
        assertEquals(2, GHOST.selected());
        assertFalse(LocketSettings.GHOST_LOCKETS.get());
    }

    @Test
    void asymmetricDefaultsAndReset() {
        assertEquals(2, REMINDERS.selected());
        REMINDERS.setEnabled(null, false);
        assertFalse(LocketSettings.DAILY_REMINDER_SILENCER.get());
        REMINDERS.setEnabled(null, true);
        assertEquals(2, REMINDERS.selected());
        REMINDERS.setTarget(null, 1, true);
        REMINDERS.setEnabled(null, false);
        prefs.edit().clear().apply();
        assertEquals(2, REMINDERS.selected());
        assertFalse(prefs.contains("locket_extra_reminders_last_targets"));
    }
}
