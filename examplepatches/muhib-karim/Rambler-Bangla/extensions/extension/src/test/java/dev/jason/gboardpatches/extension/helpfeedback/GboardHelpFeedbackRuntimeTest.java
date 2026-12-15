package dev.jason.gboardpatches.extension.helpfeedback;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;

import org.junit.Assert;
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
    }

    @Test
    public void nullContextIsNoOp() {
        GboardHelpFeedbackRuntime.openGitHubIssues(null);
        Assert.assertNull(Shadows.shadowOf(app).getNextStartedActivity());
    }

    @Test
    public void opensGitHubIssuesWithActionViewAndNewTaskFlag() {
        GboardHelpFeedbackRuntime.openGitHubIssues(app);

        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull("Expected browser intent for GitHub Issues", started);
        Assert.assertEquals(Intent.ACTION_VIEW, started.getAction());
        Assert.assertEquals(
                Uri.parse(GboardHelpFeedbackRuntime.GITHUB_ISSUES_URL),
                started.getData());
        Assert.assertTrue(
                "Expected FLAG_ACTIVITY_NEW_TASK on launched intent",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void containsActivityNotFoundExceptionAndUnexpectedErrors() {
        Context missingBrowserContext = new ContextWrapper(app) {
            @Override
            public void startActivity(Intent intent) {
                throw new ActivityNotFoundException("No browser installed");
            }
        };
        GboardHelpFeedbackRuntime.openGitHubIssues(missingBrowserContext);

        Context deniedContext = new ContextWrapper(app) {
            @Override
            public void startActivity(Intent intent) {
                throw new SecurityException("Activity launch denied");
            }
        };
        GboardHelpFeedbackRuntime.openGitHubIssues(deniedContext);
    }
}
