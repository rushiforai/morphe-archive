/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.SystemClock;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.Set;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinks.Action;
import app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinks.Mode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * What happens to a video link that another app opens, for every mode and every origin.
 * The URL activity of the app asks these questions on a cold start and on a warm one alike.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinksRoutingTest")
public class GhostExternalLinksRoutingTest {
    private static final String ID = "dQw4w9WgXcQ";
    private static final String OTHER_ID = "abcdefghijk";
    private static final String LINK = "https://youtu.be/" + ID + "?t=42";
    private static final String EXTRA_LINK = "morphe_ghost_link";

    private final Uri otherApp = Uri.parse("android-app://com.example.browser");

    private String ownPackage;
    private Uri ownApp;

    @Before
    public void setUp() throws Exception {
        Context application = RuntimeEnvironment.getApplication();
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        ownPackage = application.getPackageName();
        var packageInfo = new PackageInfo();
        packageInfo.packageName = ownPackage;
        packageInfo.applicationInfo = application.getApplicationInfo();
        packageInfo.versionName = "21.39.525";
        shadowOf(application.getPackageManager()).installPackage(packageInfo);
        ownApp = Uri.parse("android-app://" + ownPackage);

        // The session is not reset by the first check of the test process.
        Settings.GHOST_PLAY_PERSIST_MODE.save(true);
        Settings.GHOST_PLAY_MODE_ACTIVE.save(false);
        Settings.GHOST_PLAY_AUTO_SHORTS.save(false);
    }

    @After
    public void tearDown() {
        GhostPlayPatch.cancelGhostLaunch(ID);
        GhostPlayPatch.cancelGhostLaunch(OTHER_ID);
        // The prompt state outlives the activities of a test, as it is static.
        GhostExternalLinks.onPromptDestroyed(null);
        Settings.GHOST_PLAY_AUTO_SHORTS.save(false);
    }

    private static Activity newActivity() {
        return Robolectric.buildActivity(Activity.class).create().get();
    }

    private static Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    private boolean resolve(Activity activity, Intent intent, Uri referrer, Mode mode, boolean sessionGhost) {
        return GhostExternalLinks.resolve(activity, intent, referrer, mode, sessionGhost);
    }

    private static Intent startedPrompt(Activity activity) {
        return shadowOf(activity).getNextStartedActivity();
    }

    @Test
    public void decisionMatrix() {
        for (boolean alreadyGhost : new boolean[]{false, true}) {
            assertEquals(Action.NATIVE, GhostExternalLinks.decide(Mode.NORMAL, alreadyGhost));
        }
        assertEquals(Action.ASK, GhostExternalLinks.decide(Mode.ASK, false));
        assertEquals(Action.GHOST, GhostExternalLinks.decide(Mode.GHOST, false));
        assertEquals(Action.NATIVE, GhostExternalLinks.decide(Mode.ASK, true));
        assertEquals(Action.NATIVE, GhostExternalLinks.decide(Mode.GHOST, true));
    }

    @Test
    public void normalModeLeavesEveryLinkToTheApp() {
        Activity activity = newActivity();

        assertTrue(resolve(activity, view(LINK), otherApp, Mode.NORMAL, false));

        assertNull(startedPrompt(activity));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
        assertFalse(GhostExternalLinks.shouldBlockStart(activity));
    }

    @Test
    public void askModeShowsThePromptAndKeepsTheAppFromOpening() {
        Activity activity = newActivity();

        assertFalse(resolve(activity, view(LINK), otherApp, Mode.ASK, false));

        Intent prompt = startedPrompt(activity);
        assertNotNull(prompt);
        assertEquals(GhostLinkActivity.class.getName(), prompt.getComponent().getClassName());
        // Only the link goes to the prompt, with its time, and nothing of the intent of the other app.
        assertEquals(LINK, prompt.getStringExtra(EXTRA_LINK));
        assertEquals(Set.of(EXTRA_LINK), prompt.getExtras().keySet());
        assertTrue(GhostExternalLinks.shouldBlockStart(activity));
        assertFalse(GhostExternalLinks.shouldBlockStart(newActivity()));
        // Asking opens nothing in Ghost mode until the user chooses.
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
    }

    @Test
    public void unavailableAskPromptDoesNotOpenTheVideoNormally() {
        Activity activity = Robolectric.buildActivity(MissingPromptActivity.class).create().get();

        assertFalse(resolve(activity, view(LINK), otherApp, Mode.ASK, false));
        assertTrue(GhostExternalLinks.shouldBlockStart(activity));
        assertNull(startedPrompt(activity));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
    }

    @Test
    public void unacceptedRuntimeHandoffNeverOpensItsUrl() {
        Activity activity = Robolectric.buildActivity(MountedUrlActivity.class).create().get();
        activity.setIntent(view(GhostProtocol.HANDOFF_DATA + "9bc96136-f005-4cec-857c-4764c199368c"));

        assertFalse(GhostExternalLinks.onResolveLink(activity));
        assertTrue(GhostExternalLinks.shouldBlockStart(activity));
        assertNull(startedPrompt(activity));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
    }

    public static class MountedUrlActivity extends Activity {
        @Override
        public String getPackageName() {
            return RuntimeProtocol.YOUTUBE;
        }
    }

    public static class MissingPromptActivity extends Activity {
        @Override
        public void startActivity(Intent intent) {
            throw new ActivityNotFoundException();
        }
    }

    @Test
    public void ghostModeMarksOnlyTheLinkedVideo() {
        Activity activity = newActivity();

        assertTrue(resolve(activity, view(LINK), otherApp, Mode.GHOST, false));

        assertTrue(GhostPlayPatch.isGhostLaunchPending(ID));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(OTHER_ID));
        assertNull(startedPrompt(activity));
        assertFalse(GhostExternalLinks.shouldBlockStart(activity));
    }

    @Test
    public void shortsAndLiveLinksAreVideoLinksToo() {
        String[] videoLinks = {"https://www.youtube.com/shorts/" + ID, "https://www.youtube.com/live/" + ID};
        for (String url : videoLinks) {
            Activity activity = newActivity();
            assertFalse(url, resolve(activity, view(url), otherApp, Mode.ASK, false));
            assertNotNull(url, startedPrompt(activity));
            GhostExternalLinks.onPromptDestroyed(null);

            assertTrue(url, resolve(activity, view(url), otherApp, Mode.GHOST, false));
            assertTrue(url, GhostPlayPatch.isGhostLaunchPending(ID));
            GhostPlayPatch.cancelGhostLaunch(ID);
        }
    }

    @Test
    public void linkThatPlaysInGhostModeAnywayIsNeitherAskedAboutNorMarked() {
        // A Ghost session or timer.
        Activity session = newActivity();
        assertTrue(resolve(session, view(LINK), otherApp, Mode.ASK, true));
        assertTrue(resolve(session, view(LINK), otherApp, Mode.GHOST, true));
        assertNull(startedPrompt(session));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));

        // Shorts of the automatic Ghost mode for Shorts, but not the other videos.
        Settings.GHOST_PLAY_AUTO_SHORTS.save(true);
        Activity shorts = newActivity();
        assertTrue(resolve(shorts, view("https://www.youtube.com/shorts/" + ID), otherApp, Mode.ASK, false));
        assertNull(startedPrompt(shorts));
        Activity watch = newActivity();
        assertFalse(resolve(watch, view("https://www.youtube.com/watch?v=" + ID), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(watch));
        GhostExternalLinks.onPromptDestroyed(null);

        // The same video that already waits to play in Ghost mode.
        GhostPlayPatch.prepareExternalGhostLaunch(ID);
        Activity pending = newActivity();
        assertTrue(resolve(pending, view(LINK), otherApp, Mode.ASK, false));
        assertNull(startedPrompt(pending));
    }

    @Test
    public void pendingGhostLaunchOfAnotherVideoDoesNotCount() {
        GhostPlayPatch.prepareExternalGhostLaunch(OTHER_ID);
        Activity activity = newActivity();

        assertFalse(resolve(activity, view(LINK), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(activity));
        GhostExternalLinks.onPromptDestroyed(null);

        assertTrue(resolve(newActivity(), view(LINK), otherApp, Mode.GHOST, false));
        assertTrue(GhostPlayPatch.isGhostLaunchPending(ID));
    }

    @Test
    public void linksOfTheAppItselfAreLeftAlone() {
        Activity activity = newActivity();

        // The internal alias cannot be started by another app, which is also true when the app starts cold.
        Intent internal = view(LINK).setComponent(new ComponentName(ownPackage,
                GhostExternalLinks.INTERNAL_URL_ACTIVITY));
        assertTrue(resolve(activity, internal, null, Mode.ASK, false));
        assertTrue(resolve(activity, internal, otherApp, Mode.GHOST, false));

        // The system reports the app as the sender of its own links that use the public alias.
        assertTrue(resolve(activity, view(LINK), ownApp, Mode.ASK, false));
        assertTrue(resolve(activity, view(LINK), ownApp, Mode.GHOST, false));

        assertNull(startedPrompt(activity));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
    }

    @Test
    public void unknownOrForgedOriginCountsAsAnotherApp() {
        // Nothing says where the link comes from.
        assertTrue(GhostExternalLinks.isExternalOrigin(view(LINK), null, ownPackage));
        assertTrue(GhostExternalLinks.isExternalOrigin(view(LINK), otherApp, ownPackage));
        // A referrer of the intent replaces the one of the system, so another app can claim to be this app.
        assertTrue(GhostExternalLinks.isExternalOrigin(
                view(LINK).putExtra(Intent.EXTRA_REFERRER, ownApp), ownApp, ownPackage));
        assertTrue(GhostExternalLinks.isExternalOrigin(
                view(LINK).putExtra(Intent.EXTRA_REFERRER_NAME, "android-app://" + ownPackage), ownApp, ownPackage));
        // Another package with the name of this one only in its path.
        assertTrue(GhostExternalLinks.isExternalOrigin(
                view(LINK), Uri.parse("android-app://com.example/" + ownPackage), ownPackage));

        Activity activity = newActivity();
        Intent forged = view(LINK).putExtra(Intent.EXTRA_REFERRER, ownApp);
        assertFalse(resolve(activity, forged, ownApp, Mode.ASK, false));
        assertNotNull(startedPrompt(activity));
    }

    @Test
    public void nothingButAViewOfAVideoLinkIsTouched() {
        Activity activity = newActivity();

        assertTrue(resolve(activity, null, otherApp, Mode.ASK, false));
        assertTrue(resolve(activity, new Intent(Intent.ACTION_SEND, Uri.parse(LINK)), otherApp, Mode.ASK, false));
        assertTrue(resolve(activity, new Intent(Intent.ACTION_VIEW), otherApp, Mode.ASK, false));
        for (String url : new String[]{
                "https://www.youtube.com/@handle",
                "https://www.youtube.com/playlist?list=PLabcdefghijk",
                "https://music.youtube.com/watch?v=" + ID,
                "https://youtube.com.example.com/watch?v=" + ID,
                "https://example.com/watch?v=" + ID,
                "market://details?id=com.google.android.youtube",
        }) {
            assertTrue(url, resolve(activity, view(url), otherApp, Mode.GHOST, false));
            assertTrue(url, resolve(activity, view(url), otherApp, Mode.ASK, false));
        }

        assertNull(startedPrompt(activity));
        assertFalse(GhostPlayPatch.isGhostLaunchPending(ID));
        assertFalse(GhostExternalLinks.shouldBlockStart(activity));
    }

    @Test
    public void sameLinkOpenedTwiceAsksOnlyOnce() {
        Activity first = newActivity();
        Activity duplicate = newActivity();

        assertFalse(resolve(first, view(LINK), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(first));

        // A second tap, or the same link on a warm start, waits for the same prompt.
        assertFalse(resolve(duplicate, view(LINK), otherApp, Mode.ASK, false));
        assertNull(startedPrompt(duplicate));
        assertTrue(GhostExternalLinks.shouldBlockStart(first));
        assertTrue(GhostExternalLinks.shouldBlockStart(duplicate));
    }

    @Test
    public void anotherLinkAsksAgainAndALinkAsksAgainAfterItsPrompt() {
        Activity first = newActivity();
        assertFalse(resolve(first, view(LINK), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(first));

        Activity another = newActivity();
        assertFalse(resolve(another, view("https://youtu.be/" + OTHER_ID), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(another));

        // The prompt is gone, with or without a choice.
        GhostExternalLinks.onPromptDestroyed(null);
        Activity again = newActivity();
        assertFalse(resolve(again, view("https://youtu.be/" + OTHER_ID), otherApp, Mode.ASK, false));
        assertNotNull(startedPrompt(again));
    }

    @Test
    public void promptForALinkIsPendingOnlyForThatLinkAndWhileItWaits() {
        Activity first = newActivity();
        assertFalse(resolve(first, view(LINK), otherApp, Mode.ASK, false));

        assertTrue(GhostExternalLinks.isPromptPending(LINK, SystemClock.elapsedRealtime()));
        assertFalse(GhostExternalLinks.isPromptPending("https://youtu.be/" + OTHER_ID,
                SystemClock.elapsedRealtime()));
        // A prompt that never starts does not keep the link waiting for good.
        assertFalse(GhostExternalLinks.isPromptPending(LINK, SystemClock.elapsedRealtime() + 60_000));
    }

    @Test
    public void replayIsAFreshIntentWithOnlyTheLink() {
        Context context = RuntimeEnvironment.getApplication();

        Intent replay = GhostExternalLinks.createReplayIntent(context, LINK);

        assertEquals(Intent.ACTION_VIEW, replay.getAction());
        // The time of the link stays.
        assertEquals(LINK, replay.getDataString());
        assertEquals(ownPackage, replay.getComponent().getPackageName());
        // Nothing of the intent of another app comes along: no extra, no flag, no category, no referrer.
        assertNull(replay.getExtras());
        assertEquals(0, replay.getFlags());
        assertNull(replay.getCategories());
        assertNull(replay.getType());
        // Started from the app, the system reports the app as its sender, so it is never decided on again.
        assertFalse(GhostExternalLinks.isExternalOrigin(replay, ownApp, ownPackage));
    }

    @Test
    public void replayUsesTheInternalAliasWhenTheAppHasIt() {
        Context context = RuntimeEnvironment.getApplication();
        // Without the alias, which only the real app has, the exported one is used. The app is the referrer then.
        assertEquals(GhostExternalLinks.URL_ACTIVITY,
                GhostExternalLinks.createReplayIntent(context, LINK).getComponent().getClassName());

        shadowOf(context.getPackageManager()).addActivityIfNotPresent(
                new ComponentName(ownPackage, GhostExternalLinks.INTERNAL_URL_ACTIVITY));

        assertEquals(GhostExternalLinks.INTERNAL_URL_ACTIVITY,
                GhostExternalLinks.createReplayIntent(context, LINK).getComponent().getClassName());
    }

    @Test
    public void shareTargetFollowsTheSetting() {
        Context context = RuntimeEnvironment.getApplication();
        ComponentName component = new ComponentName(context, GhostShareActivity.class);
        shadowOf(context.getPackageManager()).addActivityIfNotPresent(component);
        PackageManager packageManager = context.getPackageManager();

        GhostExternalLinks.setShareTargetEnabled(context, true);
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                packageManager.getComponentEnabledSetting(component));

        GhostExternalLinks.setShareTargetEnabled(context, false);
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                packageManager.getComponentEnabledSetting(component));

        // No context yet, as very early in the process.
        GhostExternalLinks.setShareTargetEnabled(null, true);
    }
}
