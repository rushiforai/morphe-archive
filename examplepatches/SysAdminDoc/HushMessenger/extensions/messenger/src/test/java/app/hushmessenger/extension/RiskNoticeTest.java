package app.hushmessenger.extension;

import android.content.Intent;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** HushGram's notice about the account on the main page, and the suspended row that opens its steps in place. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class RiskNoticeTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void theNoticeSitsOverSearchOnTheMainPageUntilGotItPutsItAwayForGood() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            SettingsText text = new SettingsText(screen.get());
            View notice = root.findViewWithTag(RiskNotice.TAG);
            assertTrue(notice.isShown());
            assertEquals("About your account", words(root, "risk_notice_title"));
            assertEquals(text.get("risk_summary"), words(root, "risk_notice_summary"));
            assertEquals(text.get("got_it"), words(root, RiskNotice.GOT_IT));
            ViewGroup content = (ViewGroup) notice.getParent();
            View searchRow = (View) root.findViewWithTag("find_control").getParent();
            assertSame(content, searchRow.getParent());
            assertTrue("Under the header, over Search", content.indexOfChild(notice) < content.indexOfChild(searchRow));
            // A category's page and a search leave it out.
            root.findViewWithTag("category_privacy").performClick();
            assertFalse(notice.isShown());
            screen.get().onBackPressed();
            assertTrue(notice.isShown());
            ((android.widget.EditText) root.findViewWithTag("find_control")).setText("Stickers");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(notice.isShown());
            ((android.widget.EditText) root.findViewWithTag("find_control")).setText("");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(notice.isShown());
            root.findViewWithTag(RiskNotice.GOT_IT).performClick();
            assertNull("Gone at once", root.findViewWithTag(RiskNotice.TAG));
            assertTrue(RiskNotice.dismissed(Settings.preferences));
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertNull("And never back", screen.get().getWindow().getDecorView().findViewWithTag(RiskNotice.TAG));
        }
    }

    @Test public void theSuspendedRowOpensItsStepsInPlaceAndLinksFacebooksHelpPage() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = lay(screen.get().getWindow().getDecorView());
            LinearLayout row = root.findViewWithTag(RiskNotice.SUSPENDED);
            View steps = root.findViewWithTag(RiskNotice.SUSPENDED_STEPS);
            assertSame("In the suspended row's own card", row.getParent(), steps.getParent());
            assertFalse(steps.isShown());
            assertTrue("Its chevron points down while shut", pointsDown(row));
            assertTrue(row.createAccessibilityNodeInfo().getActionList().contains(AccessibilityAction.ACTION_EXPAND));
            row.performClick();
            lay(root);
            assertTrue(steps.isShown());
            for (String[] step : RiskNotice.STEPS) assertTrue(step[0], root.findViewWithTag(step[0]).isShown());
            assertFalse("and up while open", pointsDown(row));
            assertTrue(row.createAccessibilityNodeInfo().getActionList().contains(AccessibilityAction.ACTION_COLLAPSE));
            // TalkBack's own collapse and expand work the same as a tap.
            assertTrue(row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_COLLAPSE, null));
            assertFalse(steps.isShown());
            assertTrue(row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_EXPAND, null));
            assertTrue(steps.isShown());
            root.findViewWithTag(RiskNotice.SUSPENDED_LINK).performClick();
            Intent opened = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(Intent.ACTION_VIEW, opened.getAction());
            assertEquals("https://www.facebook.com/help/103873106370583", opened.getDataString());
        }
    }

    private static String words(View root, String tag) { return ((TextView) root.findViewWithTag(tag)).getText().toString(); }

    /** Whether the row's chevron points down: its tip sits below its two ends, which are level. */
    private static boolean pointsDown(LinearLayout row) {
        float[] points = ((Chevron) ((ImageView) row.getChildAt(2)).getDrawable()).points();
        assertEquals("It points up or down, not along the row", points[1], points[5], 0.01f);
        assertNotEquals(points[1], points[3], 0.01f);
        return points[3] > points[1];
    }

    private static View lay(View root) {
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(411, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(914, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 411, 914);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return root;
    }
}
