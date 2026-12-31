package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** #450: with the switch on, a Facebook web link Messenger would show in its browser opens in the Facebook app. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class FacebookLinksAppTest {
    private static final ComponentName FACEBOOK_SCREEN =
        new ComponentName("com.facebook.katana", "com.facebook.deeplinking.aliasactivity.CatchAllUriAliasActivity");
    private Application app;

    @Before public void setUp() throws Exception {
        app = RuntimeEnvironment.getApplication();
        PackageManager packages = app.getPackageManager();
        var info = packages.getPackageInfo(app.getPackageName(), PackageManager.GET_META_DATA);
        info.applicationInfo.metaData = new Bundle();
        info.applicationInfo.metaData.putBoolean("hush.feature." + FacebookLinksApp.KEY, true);
        shadowOf(packages).installPackage(info);
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        CrashGuard.resetForTests();
    }

    @After public void tearDown() {
        Settings.preferences.edit().clear().commit();
        CrashGuard.resetForTests();
    }

    /** The Facebook app takes [link] the way a browser hands it on. */
    private void facebookTakes(String link) {
        Intent asked = new Intent(Intent.ACTION_VIEW, Uri.parse(link)).addCategory(Intent.CATEGORY_BROWSABLE).setPackage(FACEBOOK_SCREEN.getPackageName());
        ResolveInfo screen = new ResolveInfo();
        screen.activityInfo = new ActivityInfo();
        screen.activityInfo.packageName = FACEBOOK_SCREEN.getPackageName();
        screen.activityInfo.name = FACEBOOK_SCREEN.getClassName();
        shadowOf(app.getPackageManager()).addResolveInfoForIntent(asked, screen);
    }

    /** The launch target Messenger's strategy gets for [link]. */
    private static Intent target(String link) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(link));
    }

    @Test public void aFacebookLinkOpensInTheFacebookAppOnlyWhenItsOnAndTheAppTakesIt() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity screen = controller.get();
            String story = "https://m.facebook.com/story.php?story_fbid=1&id=2";
            facebookTakes(story);
            assertFalse("Off leaves the link to Messenger's browser", FacebookLinksApp.openInApp(screen, target(story)));
            assertNull(shadowOf(screen).getNextStartedActivity());

            Settings.preferences.edit().putBoolean(FacebookLinksApp.KEY, true).commit();
            assertTrue(FacebookLinksApp.openInApp(screen, target(story)));
            Intent opened = shadowOf(screen).getNextStartedActivity();
            assertEquals("Facebook's screen is named, so Android doesn't ask which", FACEBOOK_SCREEN, opened.getComponent());
            assertEquals(Uri.parse(story), opened.getData());
            assertTrue((opened.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

            String watch = "https://fb.watch/abc123/";
            assertFalse("No Facebook screen takes it, so Messenger's browser does", FacebookLinksApp.openInApp(screen, target(watch)));
            facebookTakes(watch);
            assertTrue(FacebookLinksApp.openInApp(screen, target(watch)));
            assertEquals(FACEBOOK_SCREEN, shadowOf(screen).getNextStartedActivity().getComponent());

            for (String other : new String[] {"https://example.com/facebook.com", "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com", "fb://feed"}) {
                facebookTakes(other);
                assertFalse(other, FacebookLinksApp.openInApp(screen, target(other)));
            }
            assertFalse("Messenger resumes the strategy with nothing", FacebookLinksApp.openInApp(null, null));
            assertFalse(FacebookLinksApp.openInApp(screen, new Intent()));

            Settings.preferences.edit().putBoolean("paused", true).commit();
            assertFalse("Pause leaves the link to Messenger's browser", FacebookLinksApp.openInApp(screen, target(story)));
            assertNull(shadowOf(screen).getNextStartedActivity());
        }
    }
}
