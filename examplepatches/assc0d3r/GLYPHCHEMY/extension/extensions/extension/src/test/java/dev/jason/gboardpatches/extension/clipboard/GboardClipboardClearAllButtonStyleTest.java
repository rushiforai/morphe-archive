package dev.jason.gboardpatches.extension.clipboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsRuntime;
import dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsSettings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardClipboardClearAllButtonStyleTest {
    private Context context;
    private SharedPreferences preferences;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = context.getSharedPreferences("clipboard_chip_style_test", Context.MODE_PRIVATE);
        preferences.edit().clear()
                .putBoolean(
                        GboardToolbarRoundChipsSettings.PREF_KEY_TOOLBAR_ROUND_CHIPS_ENABLED,
                        true)
                .commit();
        GboardPatchesSettings.setStorage(ignored -> preferences);
        GboardToolbarRoundChipsSettings.invalidateCache();
    }

    @After
    public void tearDown() {
        GboardPatchesSettings.setStorage(null);
        GboardToolbarRoundChipsSettings.invalidateCache();
    }

    @Test
    public void clearAllButtonUsesTheToolbarChipColorAndCircularShape() {
        LinearLayout header = new LinearLayout(context);
        ImageButton button = new ImageButton(context);

        GboardClipboardClearAllButton.applySiblingChipStyle(header, button, android.graphics.Color.BLACK);

        assertTrue(GboardToolbarRoundChipsRuntime.isToolbarChipsEnabled(context));
        assertTrue(button.getBackground() instanceof GradientDrawable);
        GradientDrawable background = (GradientDrawable) button.getBackground();
        assertEquals(GradientDrawable.OVAL, background.getShape());
        assertEquals(
                GboardToolbarRoundChipsRuntime.resolveToolbarChipColor(header),
                background.getColor().getDefaultColor());
    }
}
