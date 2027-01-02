package dev.jason.gboardpatches.extension.settings;
import static org.junit.Assert.*;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import dev.jason.gboardpatches.extension.helpfeedback.GboardHelpFeedbackRuntime;
import dev.jason.gboardpatches.extension.keyboard.GboardHelpFeedbackSettingsFeature;
import java.lang.reflect.Method;
import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 35) public class GboardSettingsNavigationIntentTest {
    private static final String STATE_NAVIGATION_PATH = "dev.jason.gboardpatches.extension.state.NAVIGATION_PATH";
    private static final String STATE_EXIT_ON_EMPTY_BACK_STACK = "dev.jason.gboardpatches.extension.state.EXIT_ON_EMPTY_BACK_STACK";

    @Test public void consumedTilePathCannotBeReplayedByLocaleRecreation() throws Exception {
        Intent intent = new Intent()
                .putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, new ArrayList<>(List.of("unavailable-feature")))
                .putExtra(GboardPatchesSettingsActivity.EXTRA_EXIT_ON_BACK, true);
        var consume = GboardPatchesSettingsActivity.class.getDeclaredMethod("restoreNavigationPathFromIntent", Intent.class); consume.setAccessible(true);
        var first = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get(); consume.invoke(first, intent);
        assertFalse(intent.hasExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH));
        assertFalse(intent.hasExtra(GboardPatchesSettingsActivity.EXTRA_EXIT_ON_BACK));
        var recreated = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get(); assertEquals(false, consume.invoke(recreated, intent));
    }

    @Test public void directHelpFeedbackLaunchFinishesOnBackPressedAndToolbarUp() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        ActivityController<GboardPatchesSettingsActivity> backController =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class, GboardHelpFeedbackRuntime.buildHelpFeedbackScreenIntent(app)).setup();
        try {
            GboardPatchesSettingsActivity activity = backController.get();
            awaitCurrentFeature(activity, GboardHelpFeedbackSettingsFeature.class);
            assertTrue(orchestratorState(activity).isExitOnEmptyBackStack());
            activity.onBackPressed();
            assertTrue("System back from direct Help & feedback launch must finish activity", activity.isFinishing());
            assertTrue(orchestratorState(activity).getCurrent() instanceof GboardHelpFeedbackSettingsFeature);
        } finally {
            backController.pause().stop().destroy();
        }

        ActivityController<GboardPatchesSettingsActivity> upController =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class, GboardHelpFeedbackRuntime.buildHelpFeedbackScreenIntent(app)).setup();
        try {
            GboardPatchesSettingsActivity activity = upController.get();
            awaitCurrentFeature(activity, GboardHelpFeedbackSettingsFeature.class);
            Method goBackOrFinish = GboardPatchesSettingsActivity.class.getDeclaredMethod("goBackOrFinish");
            goBackOrFinish.setAccessible(true);
            goBackOrFinish.invoke(activity);
            assertTrue("Toolbar back arrow from direct Help & feedback launch must finish activity", activity.isFinishing());
        } finally {
            upController.pause().stop().destroy();
        }
    }

    @Test public void directHelpFeedbackExitOnBackSurvivesRecreation() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        ActivityController<GboardPatchesSettingsActivity> firstController =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class, GboardHelpFeedbackRuntime.buildHelpFeedbackScreenIntent(app)).setup();
        Bundle savedState = new Bundle();
        try {
            GboardPatchesSettingsActivity first = firstController.get();
            awaitCurrentFeature(first, GboardHelpFeedbackSettingsFeature.class);
            firstController.saveInstanceState(savedState);
            assertTrue("Expected exit-on-empty-back-stack flag in savedInstanceState",
                    savedState.getBoolean(STATE_EXIT_ON_EMPTY_BACK_STACK, false));
            ArrayList<String> savedPath = savedState.getStringArrayList(STATE_NAVIGATION_PATH);
            assertNotNull(savedPath);
            assertTrue(savedPath.contains(GboardHelpFeedbackSettingsFeature.class.getName()));
        } finally {
            firstController.pause().stop().destroy();
        }

        ActivityController<GboardPatchesSettingsActivity> recreatedController =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class).create(savedState).start().resume();
        try {
            GboardPatchesSettingsActivity recreated = recreatedController.get();
            awaitCurrentFeature(recreated, GboardHelpFeedbackSettingsFeature.class);
            assertTrue(orchestratorState(recreated).isExitOnEmptyBackStack());
            recreated.onBackPressed();
            assertTrue("Recreated direct Help & feedback launch must still finish on back", recreated.isFinishing());
        } finally {
            recreatedController.pause().stop().destroy();
        }
    }

    @Test public void helpFeedbackOpenedFromPatchesRootReturnsToPatchesRootOnBack() throws Exception {
        ActivityController<GboardPatchesSettingsActivity> controller =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class).setup();
        try {
            GboardPatchesSettingsActivity activity = controller.get();
            awaitInitialRender(activity);
            activity.openFeature(new GboardHelpFeedbackSettingsFeature(activity));
            awaitCurrentFeature(activity, GboardHelpFeedbackSettingsFeature.class);
            assertFalse(orchestratorState(activity).isExitOnEmptyBackStack());
            activity.onBackPressed();
            assertFalse("Back from Help & feedback opened inside Patches must return to Patches root", activity.isFinishing());
            assertNull(orchestratorState(activity).getCurrent());
            activity.onBackPressed();
            assertTrue("Second back from Patches root must finish activity", activity.isFinishing());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test public void navigationPathWithoutExitOnBackStillReturnsToPatchesRoot() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        Intent intent = new Intent(app, GboardPatchesSettingsActivity.class)
                .putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH,
                        new ArrayList<>(List.of(GboardHelpFeedbackSettingsFeature.class.getName())));
        ActivityController<GboardPatchesSettingsActivity> controller =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class, intent).setup();
        try {
            GboardPatchesSettingsActivity activity = controller.get();
            awaitCurrentFeature(activity, GboardHelpFeedbackSettingsFeature.class);
            assertFalse(orchestratorState(activity).isExitOnEmptyBackStack());
            activity.onBackPressed();
            assertFalse("Navigation path without EXTRA_EXIT_ON_BACK must return to Patches root", activity.isFinishing());
            assertNull(orchestratorState(activity).getCurrent());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test public void unflaggedNewIntentClearsLiveExitOnEmptyBackStackPolicy() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        ActivityController<GboardPatchesSettingsActivity> controller =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class, GboardHelpFeedbackRuntime.buildHelpFeedbackScreenIntent(app)).setup();
        try {
            GboardPatchesSettingsActivity activity = controller.get();
            awaitCurrentFeature(activity, GboardHelpFeedbackSettingsFeature.class);
            assertTrue(orchestratorState(activity).isExitOnEmptyBackStack());

            Intent unflaggedIntent = new Intent(app, GboardPatchesSettingsActivity.class)
                    .putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH,
                            new ArrayList<>(List.of(GboardHelpFeedbackSettingsFeature.class.getName())));
            controller.newIntent(unflaggedIntent);
            ShadowLooper.idleMainLooper();

            assertFalse("Unflagged newIntent must clear live exit-on-empty-back-stack policy",
                    orchestratorState(activity).isExitOnEmptyBackStack());
            Bundle savedState = new Bundle();
            controller.saveInstanceState(savedState);
            assertFalse("Saved state must reflect cleared exit-on-empty-back-stack policy",
                    savedState.getBoolean(STATE_EXIT_ON_EMPTY_BACK_STACK, false));
            activity.onBackPressed();
            assertFalse("Back after unflagged newIntent must return to Patches root", activity.isFinishing());
            assertNull(orchestratorState(activity).getCurrent());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @SuppressWarnings("unchecked")
    private static GboardPatchesSettingsOrchestrator.State<GboardPatchesSettingsContract.Feature> orchestratorState(
            GboardPatchesSettingsActivity activity) {
        GboardPatchesSettingsOrchestrator<GboardPatchesSettingsContract.Feature, GboardPatchesSettingsContract.Intent> orchestrator =
                ReflectionHelpers.getField(activity, "settingsOrchestrator");
        return orchestrator.snapshot();
    }

    private static void awaitInitialRender(GboardPatchesSettingsActivity activity) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 3000L;
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            Boolean handled = ReflectionHelpers.getField(activity, "initialFeatureFromIntentHandled");
            if (Boolean.TRUE.equals(handled)) return;
            Thread.sleep(20L);
        }
        fail("Timed out waiting for initial patches settings render");
    }

    private static void awaitCurrentFeature(
            GboardPatchesSettingsActivity activity,
            Class<? extends GboardPatchesSettingsContract.Feature> expected) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 3000L;
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            Object current = orchestratorState(activity).getCurrent();
            if (expected.isInstance(current)) return;
            Thread.sleep(20L);
        }
        fail("Timed out waiting for current feature " + expected.getSimpleName()
                + " (actual=" + orchestratorState(activity).getCurrent() + ")");
    }
}
