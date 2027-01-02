package dev.jason.gboardpatches.extension.helpfeedback;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardHelpFeedbackRuntimeTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        GboardPatchesSettings.writeHelpFeedbackIncludeAnonymousLogs(app, true);
        GboardAnonymousDiagnosticsCollector.setTestOverridesForTesting(
                cmd -> Collections.singletonList("W/RamblerScriptFix(1): fallback warning"),
                ctx -> Collections.emptyList(),
                Runnable::run);
    }

    @After
    public void tearDown() {
        GboardAnonymousDiagnosticsCollector.resetTestOverridesForTesting();
    }

    @Test
    public void nullContextIsNoOp() {
        GboardHelpFeedbackRuntime.openGitHubIssues(null);
        assertNull(Shadows.shadowOf(app).getNextStartedActivity());
    }

    @Test
    public void launchesHelpFeedbackSettingsScreenWhenRegistered() {
        ComponentName component = new ComponentName(app.getPackageName(), GboardPatchesSettingsActivity.class.getName());
        Shadows.shadowOf(app.getPackageManager()).addActivityIfNotPresent(component);

        GboardHelpFeedbackRuntime.openGitHubIssues(app);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull("Expected in-app Help & feedback settings activity launch", started);
        assertEquals(component, started.getComponent());
        List<String> navPath = started.getStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH);
        assertEquals(Collections.singletonList(GboardHelpFeedbackRuntime.HELP_FEEDBACK_FEATURE_CLASS), navPath);
        assertTrue("Expected EXTRA_EXIT_ON_BACK on direct Help & feedback launch",
                started.getBooleanExtra(GboardPatchesSettingsActivity.EXTRA_EXIT_ON_BACK, false));
        assertTrue("Expected FLAG_ACTIVITY_NEW_TASK on non-Activity context",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void fallsBackToPrefilledBugReportUrlAndRespectsToggleWhenSettingsUnavailable() {
        GboardHelpFeedbackRuntime.openGitHubIssues(app);
        Intent withLogs = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull("Expected fallback browser intent for GitHub Issues", withLogs);
        assertEquals(Intent.ACTION_VIEW, withLogs.getAction());
        Uri uriWithLogs = withLogs.getData();
        assertNotNull(uriWithLogs);
        assertEquals(GboardIssueReportUrlBuilder.TEMPLATE_BUG, uriWithLogs.getQueryParameter("template"));
        assertNotNull(uriWithLogs.getQueryParameter("logs"));
        assertTrue(uriWithLogs.getQueryParameter("logs").contains("fallback warning"));
        assertTrue("Expected FLAG_ACTIVITY_NEW_TASK on launched intent",
                (withLogs.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

        GboardPatchesSettings.writeHelpFeedbackIncludeAnonymousLogs(app, false);
        GboardHelpFeedbackRuntime.openGitHubIssues(app);
        Intent withoutLogs = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull(withoutLogs);
        assertNotNull(withoutLogs.getData());
        assertEquals(GboardIssueReportUrlBuilder.TEMPLATE_BUG, withoutLogs.getData().getQueryParameter("template"));
        assertNull(withoutLogs.getData().getQueryParameter("logs"));
    }

    @Test
    public void containsActivityNotFoundExceptionAndUnexpectedErrors() {
        Context missingBrowserContext = new ContextWrapper(app) {
            @Override public void startActivity(Intent intent) { throw new ActivityNotFoundException("No browser installed"); }
        };
        GboardHelpFeedbackRuntime.openGitHubIssues(missingBrowserContext);
        Context deniedContext = new ContextWrapper(app) {
            @Override public void startActivity(Intent intent) { throw new SecurityException("Activity launch denied"); }
        };
        GboardHelpFeedbackRuntime.openGitHubIssues(deniedContext);
    }
}
