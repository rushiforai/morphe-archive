package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import java.lang.reflect.Field;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class SupportRowTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        // The report lists every hook error on record, so one an earlier class left in this JVM mustn't count here.
        Settings.hookErrors.clear();
    }

    /** Activity hands every launch to this hidden method, and a launch Android refuses throws SecurityException from it. */
    public static final class DenyingInstrumentation extends Instrumentation {
        public Instrumentation.ActivityResult execStartActivity(Context who, IBinder contextThread, IBinder token,
                Activity target, Intent intent, int requestCode, Bundle options) {
            throw new SecurityException("Permission Denial: private launch detail");
        }
    }

    /** Makes [activity]'s launches fail the way a refused one does, until the returned undo runs. */
    static Runnable denyLaunches(Activity activity) throws Exception {
        Field field = Activity.class.getDeclaredField("mInstrumentation");
        field.setAccessible(true);
        Object original = field.get(activity);
        field.set(activity, new DenyingInstrumentation());
        return () -> {
            try {
                field.set(activity, original);
            } catch (IllegalAccessException e) {
                throw new AssertionError(e);
            }
        };
    }

    @Test public void theSupportRowOpensKoFiInTheBrowser() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            View support = root.findViewWithTag("support");
            // The row is its title alone, with no line of text under it.
            assertEquals("Support HushMessenger", support.getContentDescription().toString());
            assertSame(support, CategoryRows.title((android.widget.LinearLayout) support).getParent());
            assertTrue(support.isFocusable());
            support.performClick();
            Intent opened = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(Intent.ACTION_VIEW, opened.getAction());
            assertEquals("https://ko-fi.com/X8K126YVER", opened.getDataString());
            assertTrue(opened.hasCategory(Intent.CATEGORY_BROWSABLE));
        }
    }

    @Test public void reportAProblemOpensTheBottomRowsAndAFilledReport() throws Exception {
        Settings.preferences.edit().putBoolean("people", true).putBoolean("stories", true).putBoolean("typing", true).commit();
        // #241: People has been used, Stories hasn't yet, and Typing's hook failed with nothing working since.
        long now = System.currentTimeMillis();
        Settings.activeAt.put("people", now);
        Settings.hookErrors.put("typing", "java.lang.IllegalStateException at TypingIndicator.hide:7|" + now);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            View report = root.findViewWithTag("report_problem");
            View support = root.findViewWithTag("support");
            // HushGram's order: Report a problem opens the main page's bottom rows and Ko-fi ends them.
            android.view.ViewGroup bottom = root.findViewWithTag("home_bottom");
            assertSame(bottom.getChildAt(0), report.getParent());
            int supportCard = bottom.indexOfChild((View) support.getParent());
            assertTrue(supportCard > 0);
            // Ko-fi is the last row; only the license lines follow it.
            for (int i = supportCard + 1; i < bottom.getChildCount(); i++)
                assertTrue(bottom.getChildAt(i) instanceof android.widget.TextView && !bottom.getChildAt(i).isClickable());
            assertEquals("Report a problem. Opens a public GitHub report with your versions and the controls you have on filled in."
                + " Look it over and add what happened.", report.getContentDescription().toString());
            report.performClick();
            Intent opened = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(Intent.ACTION_VIEW, opened.getAction());
            assertTrue(opened.hasCategory(Intent.CATEGORY_BROWSABLE));
            String url = opened.getDataString();
            String prefix = ProblemReport.NEW_ISSUE + "?title=&body=";
            assertTrue(url, url.startsWith(prefix));
            assertTrue(url.length() <= ProblemReport.MAX_LENGTH);
            String body = java.net.URLDecoder.decode(url.substring(prefix.length()), "UTF-8");
            assertTrue(body, body.startsWith("Versions: HushMessenger " + BuildConfig.VERSION_NAME + " on Messenger "));
            assertTrue(body, body.contains("\nErrors: Hide typing indicator (java.lang.IllegalStateException at TypingIndicator.hide:7)\n"
                + "Controls on: Hide People You May Know, Hide stories and notes (not used yet), Hide typing indicator\n"));
            assertTrue(body, body.endsWith("What happened:\n\n\nWhat I expected:\n\n"));
            // No package name, so a clone install's name stays private too.
            assertFalse(body, body.contains(screen.get().getPackageName()));
        } finally {
            Settings.activeAt.remove("people");
            Settings.hookErrors.remove("typing");
        }
    }

    /**
     * #267: a report with Allow screenshots on couldn't say whether the Save button under it was on. The switches under
     * a control that are on follow its title, and one under a control that's off isn't listed.
     */
    @Test public void theReportNamesTheSwitchesUnderAControlThatAreOn() throws Exception {
        Settings.preferences.edit().putBoolean("allow_screenshot", true).putBoolean(ViewOnceSave.KEY, true)
            .putBoolean(HomeHeader.KEY, true).putBoolean(HomeHeader.CENTER, true).putBoolean(TabSlide.KEY, true).commit();
        long now = System.currentTimeMillis();
        Settings.activeAt.put("allow_screenshot", now);
        Settings.activeAt.put(HomeHeader.KEY, now);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("report_problem").performClick();
            Intent opened = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            String prefix = ProblemReport.NEW_ISSUE + "?title=&body=";
            String body = java.net.URLDecoder.decode(opened.getDataString().substring(prefix.length()), "UTF-8");
            String controls = body.substring(body.indexOf("Controls on: "), body.indexOf("\n\nWhat happened:"));
            assertTrue(controls, controls.contains("Allow screenshots (with Save button on view-once media)"));
            assertTrue(controls, controls.contains("Your own home header (with Center it)"));
            assertFalse(controls, controls.contains("Swipe between tabs"));
        } finally {
            Settings.activeAt.remove("allow_screenshot");
            Settings.activeAt.remove(HomeHeader.KEY);
        }
    }

    @Test public void withoutABrowserTheRowSaysSo() {
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).checkActivities(true);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("support").performClick();
            assertNull(Shadows.shadowOf(screen.get()).getNextStartedActivity());
            assertEquals("No web browser found on this phone", ShadowToast.getTextOfLatestToast());
        }
    }

    /** A launch Android refuses leaves settings open with a short note, and nothing about the page in the log. */
    @Test public void aRefusedPageLaunchKeepsSettingsOpenAndSaysSo() throws Exception {
        ShadowLog.clear();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            Runnable undo = denyLaunches(screen.get());
            try {
                for (String tag : new String[] {"report_problem", "support"}) {
                    ShadowToast.reset();
                    root.findViewWithTag(tag).performClick();
                    assertEquals(tag, "Your phone didn't allow opening that page", ShadowToast.getTextOfLatestToast());
                }
                // Source and licenses opens in the app, and only its Source code button leaves for a page.
                ShadowToast.reset();
                root.findViewWithTag("source_licenses").performClick();
                assertNull(ShadowToast.getTextOfLatestToast());
                screen.get().licensesSheet().findViewWithTag("licenses_source").performClick();
                assertEquals("Your phone didn't allow opening that page", ShadowToast.getTextOfLatestToast());
                screen.get().licensesSheet().dialog.dismiss();
            } finally {
                undo.run();
            }
            assertFalse(screen.get().isFinishing());
            // The same row works once launches are allowed again.
            root.findViewWithTag("support").performClick();
            assertEquals("https://ko-fi.com/X8K126YVER", Shadows.shadowOf(screen.get()).getNextStartedActivity().getDataString());
        }
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag("HushMessenger")) {
            assertFalse(item.msg, item.msg.contains("http") || item.msg.contains("private launch detail"));
            assertFalse(item.throwable != null && String.valueOf(item.throwable.getMessage()).contains("private launch detail"));
        }
    }
}
