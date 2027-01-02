package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.app.AlertDialog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Delete buttons look the same everywhere: plain, not red on one page and white on another. */
@RunWith(RobolectricTestRunner.class)
public class RamblerDeleteButtonTest {
    @Test
    @Config(sdk = 34, qualifiers = "en-rUS-night")
    public void deleteInADialogIsWhiteInDarkMode() {
        assertPlain();
    }

    @Test
    @Config(sdk = 34, qualifiers = "en-rUS-notnight")
    public void deleteInADialogIsDarkInLightMode() {
        assertPlain();
    }

    private static void assertPlain() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Edit")
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .setNeutralButton(
                        RamblerText.get(activity, R.string.rambler_common_delete), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
        assertEquals(
                RamblerWaveformDialogs.palette(dialog.getContext()).primary,
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).getCurrentTextColor());
        dialog.dismiss();
    }
}
