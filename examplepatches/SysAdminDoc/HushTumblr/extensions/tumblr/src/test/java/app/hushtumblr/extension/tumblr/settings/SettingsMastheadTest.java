package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Rect;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.SettingsContextRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

/** The top of the screen: the logo, the name and the version, the warning card under them, and what's left at large text. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SettingsMastheadTest {
    private static final String PHONE = "w390dp-h844dp";
    @Rule public final SettingsContextRule context = new SettingsContextRule();
    private ActivityController<Activity> controller;

    @After public void tearDown() {
        SettingsDialog.failNextMount = null;
        if (controller != null) controller.close();
        PatchFamily.inBuildForTests = null;
        SettingsNavigation.RISK_NOTICE_DISMISSED.resetToDefault();
        RuntimeEnvironment.setFontScale(1f);
    }

    // A phone's height: at 480dp or less the header goes compact and the version and the notice wait.
    @Test @Config(qualifiers = PHONE)
    public void homeShowsTheLogoTheNameAsAHeadingAndBothVersions() {
        SettingsDialog dialog = show(1f);
        View header = dialog.getView().findViewWithTag(SettingsDialog.HEADER);
        assertNotNull("no header", header);
        assertTrue(header.isShown());
        ImageView logo = find(header, ImageView.class);
        assertNotNull("no logo", logo);
        assertNotNull(logo.getDrawable());
        assertEquals(dp(SettingsDialog.LOGO_DP), logo.getLayoutParams().width);
        assertEquals("the logo is read out", View.IMPORTANT_FOR_ACCESSIBILITY_NO, logo.getImportantForAccessibility());
        TextView title = text(header, "HushTumblr");
        assertNotNull(title);
        assertTrue(title.createAccessibilityNodeInfo().isHeading());
        assertEquals(22f, title.getTextSize() / title.getResources().getDisplayMetrics().scaledDensity, 0.01f);
        TextView version = text(header, L10n.f("Version %1$s for Tumblr %2$s",
                L10n.isolate(app.hushtumblr.extension.shared.Utils.getPatchesReleaseVersion()),
                L10n.isolate(app.hushtumblr.extension.shared.Utils.getAppVersionName())));
        assertNotNull("no version line", version);
        assertEquals(View.VISIBLE, version.getVisibility());
        // The name a screen reader announces the window by. The attributes' own title is the
        // window manager's debug name, which Window.setTitle never touches.
        assertEquals("HushTumblr", String.valueOf(ReflectionHelpers.<CharSequence>getField(
                dialog.getDialog().getWindow().getAttributes(), "accessibilityTitle")));
        // The way back is all the bar holds.
        ImageButton back = find(dialog.getView(), ImageButton.class);
        assertEquals(1, ((ViewGroup) back.getParent()).getChildCount());
    }

    @Test @Config(qualifiers = PHONE)
    public void theNoticeSaysOnlyWhatReportsShowAndGotItHidesItForGood() throws Exception {
        SettingsDialog dialog = show(1f);
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertNotNull("no warning card", notice);
        assertTrue(notice.isShown());
        // No HushTumblr user has reported a suspended or banned account, so the card makes no ban
        // claim and gives no spare-account advice, and it explains the red "!" its switches carry.
        assertNotNull(text(notice, L10n.t("About your Tumblr account")));
        assertNotNull(text(notice, L10n.t("Tumblr's terms don't allow changed versions of its app like this one, "
                + "but so far we haven't seen any reports of Tumblr accounts being suspended or banned for using "
                + "HushTumblr. Switches with a red ! change what the app tells Automattic, the company behind "
                + "Tumblr, so it can see when they're on.")));
        assertNull(text(notice, L10n.t("Your account could be suspended")));
        TextView gotIt = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE_DISMISS);
        assertEquals(L10n.t("Got it"), gotIt.getText().toString());
        AccessibilityNodeInfo node = gotIt.createAccessibilityNodeInfo();
        assertEquals(android.widget.Button.class.getName(), String.valueOf(node.getClassName()));
        assertTrue(gotIt.getMinHeight() >= dp(48));
        assertTrue(gotIt.isClickable());

        assertTrue(gotIt.performClick());
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, notice.getVisibility());
        assertTrue(SettingsNavigation.RISK_NOTICE_DISMISSED.get());
        assertTrue("the flag has to answer while paused", SettingsNavigation.RISK_NOTICE_DISMISSED.isKeptWhenPaused());
        assertFalse("a settings file carries the flag", SettingsBackup.create()
                .contains(SettingsNavigation.RISK_NOTICE_DISMISSED.key));

        // Gone for good: the next time the screen opens it stays away.
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        SettingsDialog again = SettingsL10nTest.show(controller.get());
        assertEquals(View.GONE, again.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).getVisibility());
        assertTrue(again.getView().findViewWithTag(SettingsDialog.HEADER).isShown());
    }

    @Test @Config(qualifiers = PHONE)
    public void theHeaderAndNoticeShowOnlyOnTheMainPage() {
        SettingsDialog dialog = show(1f);
        HushTumblrPreferenceFragment page = pageOf(dialog);
        View header = dialog.getView().findViewWithTag(SettingsDialog.HEADER);
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        EditText search = find(dialog.getView(), EditText.class);
        assertTrue(header.isShown());
        assertTrue(notice.isShown());
        assertTrue("Search is under the notice on the main page", search.isShown());

        page.navigation.navigate("Feed");
        assertFalse(header.isShown());
        assertFalse(notice.isShown());
        assertTrue("a category's page lost Search", search.isShown());

        page.navigation.navigate("");
        search.setText("ads");
        ShadowLooper.idleMainLooper();
        assertFalse("the header stayed over search results", header.isShown());
        search.setText("");
        ShadowLooper.idleMainLooper();
        assertTrue(header.isShown());
        assertTrue(notice.isShown());
    }

    @Test public void aResizedViewportKeepsBackSearchAndTheNativeListReachableAtTwiceTextSize() {
        SettingsDialog dialog = show(2f);
        ViewGroup root = (ViewGroup) dialog.getView();
        EditText search = find(root, EditText.class);
        assertNotNull(search);
        View notice = root.findViewWithTag(SettingsDialog.RISK_NOTICE);
        TextView version = versionLine(root);
        measure(root, 320, 360);

        ImageButton back = find(root, ImageButton.class);
        View list = root.findViewById(android.R.id.list);
        assertNotNull(back);
        assertNotNull(list);
        assertTrue(back.getHeight() >= dp(48));
        assertWithin(root, back);
        assertWithin(root, search);
        assertTrue("the header leaves no usable native list", list.getHeight() >= dp(48));
        // Tight: the version line and the notice wait for more room, the logo and name stay.
        assertEquals(View.GONE, version.getVisibility());
        assertEquals(View.GONE, notice.getVisibility());
        assertTrue(text(root, "HushTumblr").isShown());

        measure(root, 320, 800);
        assertEquals(View.VISIBLE, version.getVisibility());
        assertEquals(View.VISIBLE, notice.getVisibility());
        assertTrue(list.getHeight() >= dp(48));

        search.setText("word");
        ShadowLooper.idleMainLooper();
        measure(root, 320, 360);
        assertEquals("word", search.getText().toString());
        assertWithin(root, search);
        assertTrue(list.getHeight() >= dp(48));
    }

    // Real text measuring: the default lays every string out one pixel a letter on a single line,
    // so the header never grows tall enough to crowd the list.
    @Test @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void aNarrowViewportAtTwiceTextSizeKeepsTheNameWholeAndTheListUsable() {
        SettingsDialog dialog = show(2f);
        ViewGroup root = (ViewGroup) dialog.getView();
        measure(root, 220, 650);
        View list = root.findViewById(android.R.id.list);
        assertNotNull(list);
        assertTrue("the header leaves no usable native list", list.getHeight() >= dp(48));
        TextView heading = text(root, "HushTumblr");
        assertNotNull(heading);
        assertTrue("the name is clipped", heading.getLayout().getHeight()
                <= heading.getHeight() - heading.getCompoundPaddingTop() - heading.getCompoundPaddingBottom());
        assertWithin(root, find(root, ImageButton.class));

        measure(root, 360, 900);
        assertEquals(View.VISIBLE, versionLine(root).getVisibility());
        assertTrue(list.getHeight() >= dp(48));
    }

    @Test public void retryRestoresTheRequestedCategoryPage() {
        SettingsDialog dialog = show(1f);
        HushTumblrPreferenceFragment page = pageOf(dialog);
        page.navigation.navigate("Feed");
        assertNotNull(page.findPreference(Settings.HIDE_ADS.key));
        SettingsDialog.failNextMount = new IllegalStateException("injected mount failure");
        ReflectionHelpers.callInstanceMethod(dialog, "mountPage",
                ReflectionHelpers.ClassParameter.from(boolean.class, true));
        assertNotNull(dialog.getView().findViewWithTag(SettingsDialog.MOUNT_ERROR));
        assertFalse("the restart button sat over the error", dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR).isShown());

        View retry = dialog.getView().findViewWithTag(SettingsDialog.MOUNT_RETRY);
        retry.performClick();
        ShadowLooper.idleMainLooper();
        measure(dialog.getView(), 360, 800);

        assertNull(dialog.getView().findViewWithTag(SettingsDialog.MOUNT_ERROR));
        page = pageOf(dialog);
        assertEquals("Feed", page.navigation.route());
        assertEquals(L10n.t("Feed"), String.valueOf(ReflectionHelpers.<CharSequence>getField(
                dialog.getDialog().getWindow().getAttributes(), "accessibilityTitle")));
        TextView hideAds = text(dialog.getView(), L10n.t("Hide ads"));
        assertNotNull("Retry lost the Feed preferences", hideAds);
        assertTrue(hideAds.isShown());
        assertFalse("the main page's header came back over a category", dialog.getView()
                .findViewWithTag(SettingsDialog.HEADER).isShown());
        assertTrue("the chips didn't come back", dialog.getView().findViewWithTag(SettingsDialog.CHIPS).isShown());
        assertFalse(controller.get().isFinishing());
    }

    private SettingsDialog show(float fontScale) {
        RuntimeEnvironment.setFontScale(fontScale);
        PatchFamily.inBuildForTests = java.util.EnumSet.allOf(PatchFamily.class);
        controller = Robolectric.buildActivity(Activity.class).setup();
        SettingsDialog dialog = new SettingsDialog();
        dialog.show(controller.get().getFragmentManager(), "masthead_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        return dialog;
    }

    private static HushTumblrPreferenceFragment pageOf(SettingsDialog dialog) {
        HushTumblrPreferenceFragment page = (HushTumblrPreferenceFragment)
                dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertNotNull(page);
        return page;
    }

    /** The line under the name: the second text in the header. */
    private static TextView versionLine(View root) {
        ViewGroup names = (ViewGroup) text(root.findViewWithTag(SettingsDialog.HEADER), "HushTumblr").getParent();
        return (TextView) names.getChildAt(1);
    }

    private void measure(View root, int width, int height) {
        root.measure(View.MeasureSpec.makeMeasureSpec(dp(width), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(dp(height), View.MeasureSpec.EXACTLY));
        root.layout(0, 0, dp(width), dp(height));
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                RuntimeEnvironment.getApplication().getResources().getDisplayMetrics()));
    }

    private static void assertWithin(ViewGroup root, View child) {
        Rect bounds = new Rect();
        child.getDrawingRect(bounds);
        root.offsetDescendantRectToMyCoords(child, bounds);
        assertTrue("control is above the resized viewport", bounds.top >= 0);
        assertTrue("control is below the resized viewport", bounds.bottom <= root.getHeight());
    }

    private static TextView text(View view, String value) {
        if (view instanceof TextView && value.contentEquals(((TextView) view).getText())) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView result = text(group.getChildAt(i), value);
                if (result != null) return result;
            }
        }
        return null;
    }

    private static <T extends View> T find(View view, Class<T> kind) {
        if (kind.isInstance(view)) return kind.cast(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                T result = find(group.getChildAt(i), kind);
                if (result != null) return result;
            }
        }
        return null;
    }
}
