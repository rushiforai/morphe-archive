package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class SettingsActivityTest {
    @Test
    public void screenBuildsAndMasterToggleWritesPrefRceEnabled() {
        ActivityController<CustomEndpointSettingsActivity> c =
                Robolectric.buildActivity(CustomEndpointSettingsActivity.class).setup();
        CustomEndpointSettingsActivity a = c.get();
        assertFalse(CustomEndpointSettings.read(a).enabled);
        RadioButton custom = find(a.getWindow().getDecorView(), RadioButton.class, "Custom Self-Hosted Endpoint");
        assertNotNull(custom);
        custom.setChecked(true);
        assertTrue(CustomEndpointSettings.read(a).enabled);
        assertFalse(CustomEndpointSettings.read(a).fallbackToGoogle);
        android.widget.Switch fallback = find(a.getWindow().getDecorView(), android.widget.Switch.class,
                "Fall back to Google Rambler if gateway fails");
        assertNotNull(fallback);
        assertFalse(fallback.isChecked());
        fallback.setChecked(true);
        assertTrue(CustomEndpointSettings.read(a).fallbackToGoogle);
        assertNotNull(find(a.getWindow().getDecorView(), Button.class, "Test Connection"));
        c.pause().stop().destroy();
    }

    private static <T extends View> T find(View root, Class<T> type, String text) {
        if (type.isInstance(root) && root instanceof android.widget.TextView
                && text.contentEquals(((android.widget.TextView) root).getText())) {
            return type.cast(root);
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                T found = find(g.getChildAt(i), type, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
