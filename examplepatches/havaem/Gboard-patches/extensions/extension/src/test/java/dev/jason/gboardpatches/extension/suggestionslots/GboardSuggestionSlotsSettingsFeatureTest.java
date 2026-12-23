package dev.jason.gboardpatches.extension.suggestionslots;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardSuggestionSlotsSettingsFeatureTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test public void switchPicksFiveOrGboardsThree() throws Exception {
        assertFalse(toggle().isChecked());
        toggle().getToggleAction().accept(true);
        assertEquals(5, GboardSuggestionSlotsRuntime.count(context, 3));
        assertTrue(toggle().isChecked());
        toggle().getToggleAction().accept(false);
        assertEquals(3, GboardSuggestionSlotsRuntime.count(context, 3));
    }

    private GboardPatchesSettingsContract.ToggleRow toggle() {
        return (GboardPatchesSettingsContract.ToggleRow)
                new GboardSuggestionSlotsSettingsFeature(context)
                        .buildScreen(new GboardPatchesSettingsTestHost(context))
                        .getRows().get(0);
    }
}
