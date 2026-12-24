package app.hushgram.extension.instagram.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.preference.SwitchPreference;
import android.widget.Switch;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import app.hushgram.extension.shared.SettingsContextRule;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("deprecation")
public class LivePreviewTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    @Test public void previewNeverCommitsTheSwitch() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SwitchPreference row = new SwitchPreference(activity);
        row.setTitle("Sample");
        row.setKey(Settings.ADAPTIVE_REFRESH.key);
        row.setOnPreferenceChangeListener((ignored, value) -> { throw new AssertionError(); });
        AlertDialog dialog = LivePreview.show(activity, row);
        Switch control = dialog.getWindow().getDecorView().findViewWithTag("preview_toggle");
        control.performClick();
        assertTrue(control.isChecked());
        assertFalse(row.isChecked());
        dialog.dismiss();
    }
}
