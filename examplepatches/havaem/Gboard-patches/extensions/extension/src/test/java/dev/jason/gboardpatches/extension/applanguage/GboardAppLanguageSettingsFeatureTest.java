package dev.jason.gboardpatches.extension.applanguage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Looper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardAppLanguageSettingsFeatureTest {
    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
    private final SharedPreferences preferences =
            GboardPatchesSettings.preferencesOrNull(activity);

    @Test public void noAppsLeavesNothingToForget() {
        assertEquals(1, rows().size());
        assertTrue(rows().get(0) instanceof GboardPatchesSettingsContract.InfoRow);
    }

    @Test public void tappingAnAppForgetsItOnlyAfterConfirming() {
        GboardAppLanguageSettings.writeApps(preferences, Map.of("com.zing.zalo",
                new GboardAppLanguageSettings.Entry(1, "Zalo", "Tiếng Việt")));
        assertEquals("Tiếng Việt", rows().get(0).getSummary());

        tapFirstAppThen(AlertDialog.BUTTON_NEGATIVE);
        assertEquals(1, GboardAppLanguageSettings.apps(preferences).size());
        tapFirstAppThen(AlertDialog.BUTTON_POSITIVE);
        assertTrue(GboardAppLanguageSettings.apps(preferences).isEmpty());
    }

    private void tapFirstAppThen(int button) {
        ((GboardPatchesSettingsContract.ActionRow) rows().get(0)).getAction().run();
        ShadowAlertDialog.getLatestAlertDialog().getButton(button).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private List<GboardPatchesSettingsContract.Row> rows() {
        return new GboardAppLanguageSettingsFeature(activity)
                .buildScreen(new GboardPatchesSettingsTestHost(activity))
                .getSections().get(1).getItems();
    }
}
