package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/**
 * Regression test verifying that white-on-blue header labels and active white filter tab pills in
 * Light Mode never trick {@link ZaloUi#isDarkMode(android.content.Context, android.view.View)}
 * into returning Dark Mode.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ZaloUiDarkModeRobolectricTest {

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void whiteActionBarTitleOrActiveTabPillNeverFlipsLightModeToDarkMode() {
        activity.getResources().getConfiguration().uiMode =
            (activity.getResources().getConfiguration().uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | Configuration.UI_MODE_NIGHT_NO;

        FrameLayout header = new FrameLayout(activity);
        TextView whiteTitle = new TextView(activity);
        whiteTitle.setText("My Documents");
        whiteTitle.setTextColor(Color.WHITE);
        header.addView(whiteTitle);

        assertFalse("Light Mode context must stay light even when reference contains white header text",
            ZaloUi.isDarkMode(activity, header));
        assertFalse(ZaloUi.isDarkMode(activity, whiteTitle));
    }

    @Test
    public void studioDialogTextFollowsExplicitThemeEvenWhenHostIsOpposite() {
        for (boolean dark : new boolean[] {true, false}) {
            activity.setTheme(dark ? android.R.style.Theme_Material_Light : android.R.style.Theme_Material);
            AlertDialog dialog = new AlertDialog.Builder(activity, ZaloUi.dialogTheme(dark))
                    .setMessage("Studio").create();
            try {
                dialog.show();
                TextView message = dialog.findViewById(android.R.id.message);
                float luminance = Color.luminance(message.getCurrentTextColor());
                assertTrue(dark ? luminance > 0.7f : luminance < 0.3f);
            } finally {
                dialog.dismiss();
            }
        }
    }

    @Test
    public void nightConfigurationStillResolvesAsDarkMode() {
        activity.getResources().getConfiguration().uiMode =
            (activity.getResources().getConfiguration().uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | Configuration.UI_MODE_NIGHT_YES;

        FrameLayout container = new FrameLayout(activity);
        TextView darkText = new TextView(activity);
        darkText.setTextColor(Color.BLACK);
        container.addView(darkText);

        assertTrue("Night-mode configuration must still resolve as Dark Mode",
            ZaloUi.isDarkMode(activity, container));
    }
}
