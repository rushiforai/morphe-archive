package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

/** The "Advanced" folds must never hide something a user changed or searched for. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerAdvancedFoldTest {
    private boolean cursorFeature;
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        cursorFeature = RamblerDynamicConfig.FEATURE_CURSOR_EDITING;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = cursorFeature;
    }

    private RamblerEnhancementsActivity openBehavior(String highlightKey) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        if (highlightKey != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY, highlightKey);
        }
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                .setup()
                .get();
    }

    private static int foldVisibility(RamblerEnhancementsActivity activity) {
        View body = activity.getContentContainerForTesting()
                .findViewWithTag("advanced_body_behavior");
        assertNotNull(body);
        return body.getVisibility();
    }

    @Test
    public void foldedByDefaultAndOpensOnTap() {
        RamblerEnhancementsActivity activity = openBehavior(null);
        assertEquals(View.GONE, foldVisibility(activity));

        activity.findRegisteredRowForTesting("advanced_behavior").performClick();
        assertEquals(View.VISIBLE, foldVisibility(activity));
    }

    @Test
    public void staysClosedButSaysHowManySettingsInsideWereChanged() {
        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(
                context, !RamblerEnhancementsSettings.DEFAULT_SMART_CURSOR_AFTER_EDIT);

        RamblerEnhancementsActivity activity = openBehavior(null);

        assertEquals(View.GONE, foldVisibility(activity));
        assertTrue(hasText(activity.findRegisteredRowForTesting("advanced_behavior"), "1 changed"));
    }

    @Test
    public void opensForASearchResultInside() {
        assertEquals(View.VISIBLE, foldVisibility(openBehavior("reselect_after_edit")));
    }

    private View openServiceWindow() {
        RamblerWritingToolsDialogs.showByokConfigDialog(
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get(), () -> { });
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        return Shadows.shadowOf(dialog).getView();
    }

    @Test
    public void serviceWindowHidesServerFieldsForAStandardSetup() {
        assertEquals(View.GONE,
                openServiceWindow().findViewWithTag("byok_advanced").getVisibility());
    }

    @Test
    public void serviceWindowStaysClosedButSaysACustomModelIsInside() {
        RamblerWritingToolsByokClient.writeConfig(context, new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "key",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                "some-other-model",
                true));

        View window = openServiceWindow();

        assertEquals(View.GONE, window.findViewWithTag("byok_advanced").getVisibility());
        TextView toggle = window.findViewWithTag("byok_advanced_toggle");
        assertTrue(toggle.getText().toString().endsWith("changed"));
        toggle.performClick();
        assertEquals(View.VISIBLE, window.findViewWithTag("byok_advanced").getVisibility());
    }

    private static boolean hasText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasText(group.getChildAt(i), text)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    public void spokenTemplatesAreBackOnScreenUnderAdvanced() {
        boolean productivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        try {
            RamblerEnhancementsActivity activity = Robolectric.buildActivity(
                    RamblerEnhancementsActivity.class,
                    new Intent(context, RamblerEnhancementsActivity.class)
                            .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                                    RamblerEnhancementsActivity.SECTION_POST_AI)
                            .putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY,
                                    "spoken_templates"))
                    .setup()
                    .get();

            assertEquals(View.VISIBLE, activity.getContentContainerForTesting()
                    .findViewWithTag("advanced_body_templates").getVisibility());
            assertNotNull(activity.findRegisteredRowForTesting("spoken_templates"));
        } finally {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = productivity;
        }
    }

    @Test
    public void searchStillFindsSettingsByTheirOldNames() {
        String[] oldNames = {
                "voice snippet", "send suffix", "search suffix", "auto-search", "auto-sync contact",
                "auto-learn", "waveform presets", "find & replace", "smart hybrid", "strict word guard",
                "survive rotation", "max duration", "export", "sandbox", "report a problem",
                "\u0441\u043d\u0438\u043f\u043f\u0435\u0442", "\u0441\u043d\u0456\u043f\u0435\u0442"};
        boolean[] saved = {
                RamblerDynamicConfig.FEATURE_WAVEFORM,
                RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS,
                RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                RamblerDynamicConfig.FEATURE_CONTACT_NAMES,
                RamblerDynamicConfig.FEATURE_CURSOR_EDITING,
                RamblerDynamicConfig.FEATURE_APP_CONTEXT,
                RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS,
                RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON,
                RamblerDynamicConfig.FEATURE_ROTATION_GRACE};
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(true);
        RamblerDynamicConfig.FEATURE_ROTATION_GRACE = true;
        try {
            for (String name : oldNames) {
                assertTrue(name, !RamblerSettingsCatalog.filterSettings(name).isEmpty());
            }
        } finally {
            RamblerDynamicConfig.FEATURE_WAVEFORM = saved[0];
            RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = saved[1];
            RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = saved[2];
            RamblerDynamicConfig.FEATURE_CONTACT_NAMES = saved[3];
            RamblerDynamicConfig.FEATURE_CURSOR_EDITING = saved[4];
            RamblerDynamicConfig.FEATURE_APP_CONTEXT = saved[5];
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = saved[6];
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = saved[7];
            RamblerDynamicConfig.FEATURE_ROTATION_GRACE = saved[8];
        }
    }
}
