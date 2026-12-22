package dev.utaa.linimal.extension.features.font;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import dev.utaa.linimal.extension.config.LinimalConfigHealth;
import dev.utaa.linimal.extension.status.PatchStatus;

public final class FontSettingsEntryHooksTest {
    @Test
    public void requiresHealthyConfigAndBothFeatures() {
        for (PatchStatus status : PatchStatus.values()) {
            assertEquals(status == PatchStatus.OK,
                    FontSettingsEntryHooks.canShow(LinimalConfigHealth.OK, true, status));
        }
        assertFalse(FontSettingsEntryHooks.canShow(LinimalConfigHealth.OK, true, null));
        assertFalse(FontSettingsEntryHooks.canShow(LinimalConfigHealth.OK, false, PatchStatus.OK));
        assertFalse(FontSettingsEntryHooks.canShow(LinimalConfigHealth.ERROR, true, PatchStatus.OK));
        assertNull(FontSettingsEntryHooks.wrap(null));
    }
}
