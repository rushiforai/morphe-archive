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

/** The top of the screen: the bar with the logo and the name, the warning card under it, and what's left at large text. */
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

    // A phone's height: at 480dp or less the bar goes compact and the notice waits.
    @Test @Config(qualifiers = PHONE)
    public void homeShowsTheLogoAndTheNameInTheBarWithSearchAtItsEnd() {
        SettingsDialog dialog = show(1f);
        View header = dialog.getView().findViewWithTag(SettingsDialog.HEADER);
        assertNotNull("no logo and name", header);
        assertTrue(header.isShown());
        ImageButton back = find(dialog.getView(), ImageButton.class);
        assertEquals("the logo and name sit in the bar beside Back", back.getParent(), header.getParent());
        ImageView logo = find(header, ImageView.class);
        assertNotNull("no logo", logo);
        assertNotNull(logo.getDrawable());
        assertEquals(dp(SettingsDialog.LOGO_DP), logo.getLayoutParams().width);
        assertEquals("the logo is read out", View.IMPORTANT_FOR_ACCESSIBILITY_NO, logo.getImportantForAccessibility());
        TextView title = text(header, "HushTumblr");
        assertNotNull(title);
        assertTrue(title.createAccessibilityNodeInfo().isHeading());
        assertEquals(20f, title.getTextSize() / title.getResources().getDisplayMetrics().scaledDensity, 0.01f);
        assertEquals("a version line came back beside the name", 2, ((ViewGroup) header).getChildCount());
        // The name a screen reader announces the window by. The attributes' own title is the
        // window manager's debug name, which Window.setTitle never touches.
        assertEquals("HushTumblr", String.valueOf(ReflectionHelpers.<CharSequence>getField(
                dialog.getDialog().getWindow().getAttributes(), "accessibilityTitle")));
        assertFalse(dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME).isShown());
        assertFalse(dialog.getView().findViewWithTag(SettingsDialog.SEARCH_TITLE).isShown());
        // The search button at the bar's end, and the field folded until it's tapped.
        ImageButton find = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        assertTrue(find.isShown());
        assertEquals(back.getParent(), find.getParent());
        assertEquals(L10n.t("Search settings"), String.valueOf(find.getContentDescription()));
        assertEquals(android.widget.Button.class.getName(),
                String.valueOf(find.createAccessibilityNodeInfo().getClassName()));
        assertTrue(find.getLayoutParams().width >= dp(48));
        assertTrue(dialog.searchFolded());
        assertFalse(find(dialog.getView(), EditText.class).isShown());
    }

    @Test @Config(qualifiers = PHONE)
    public void theNoticeSaysOnlyWhatReportsShowAndGotItHidesItForGood() throws Exception {
        SettingsDialog dialog = show(1f);
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertNotNull("no warning card", notice);
        assertTrue(notice.isShown());
        // No HushTumblr user has reported a suspended or banned account, so the card makes no ban
        // claim and gives no spare-account advice. Its one line explains the red "!" its switches carry.
        assertNotNull(text(notice, L10n.t("About your Tumblr account")));
        assertNotNull(text(notice, "Tumblr can see the switches with a red !, so leave those off if you'd rather keep that private."));
        assertFalse("the card still talks about bans", allText(notice).contains("banned"));
        assertNull(text(notice, L10n.t("Your account could be suspended")));
        TextView seeThem = dialog.getView().findViewWithTag(SettingsDialog.RISK_SEE_THEM);
        TextView gotIt = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE_DISMISS);
        assertEquals("See them", seeThem.getText().toString());
        assertTrue(seeThem.isShown());
        assertEquals("See them sits beside Got it", seeThem.getParent(), gotIt.getParent());
        assertEquals(L10n.t("Got it"), gotIt.getText().toString());
        for (TextView action : new TextView[] {seeThem, gotIt}) {
            AccessibilityNodeInfo node = action.createAccessibilityNodeInfo();
            assertEquals(android.widget.Button.class.getName(), String.valueOf(node.getClassName()));
            assertTrue(action.getMinHeight() >= dp(48));
            assertTrue(action.isClickable());
        }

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

    /**
     * See them opens Search with the red line, which lists exactly the switches Tumblr can see, and
     * the whole note waits under About for good.
     */
    @Test @Config(qualifiers = PHONE)
    public void seeThemListsTheRedSwitchesAndAboutKeepsTheWholeNote() {
        SettingsDialog dialog = show(1f);
        TextView seeThem = dialog.getView().findViewWithTag(SettingsDialog.RISK_SEE_THEM);
        assertTrue(seeThem.performClick());
        ShadowLooper.idleMainLooper();
        EditText search = find(dialog.getView(), EditText.class);
        assertTrue("the search field stayed folded", search.isShown());
        assertEquals(TumblrSees.line(), search.getText().toString());
        android.widget.ListView list = dialog.getView().findViewById(android.R.id.list);
        java.util.Set<String> found = new java.util.HashSet<>();
        for (int i = 0; i < list.getCount(); i++) {
            Object item = list.getItemAtPosition(i);
            if (item instanceof android.preference.SwitchPreference) found.add(((android.preference.Preference) item).getKey());
        }
        assertEquals(TumblrSees.KEYS, found);

        HushTumblrPreferenceFragment page = pageOf(dialog);
        android.preference.Preference account = page.findPreference(HushTumblrPreferenceFragment.ABOUT_ACCOUNT);
        assertNotNull("no About your Tumblr account row", account);
        assertEquals(L10n.t("About your Tumblr account"), String.valueOf(account.getTitle()));
        account.getOnPreferenceClickListener().onPreferenceClick(account);
        ShadowLooper.idleMainLooper();
        android.app.AlertDialog note = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(note);
        assertTrue(note.isShowing());
        String message = String.valueOf(org.robolectric.Shadows.shadowOf(note).getMessage());
        assertEquals(SettingsDialog.riskText(), message);
        assertTrue(message.contains("haven't seen any reports of Tumblr accounts being suspended or banned"));
        note.dismiss();
    }

    private static String allText(View view) {
        StringBuilder all = new StringBuilder();
        if (view instanceof TextView) all.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) all.append(allText(group.getChildAt(i)));
        }
        return all.toString();
    }

    @Test @Config(qualifiers = PHONE)
    public void theBarNamesEachPageAndBackFoldsTheSearchBeforeLeaving() {
        SettingsDialog dialog = show(1f);
        HushTumblrPreferenceFragment page = pageOf(dialog);
        View header = dialog.getView().findViewWithTag(SettingsDialog.HEADER);
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        TextView pageName = dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
        View searchTitle = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_TITLE);
        View find = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        EditText search = find(dialog.getView(), EditText.class);
        assertTrue(header.isShown());
        assertTrue(notice.isShown());
        assertFalse("the main page's search isn't folded", search.isShown());

        page.navigation.navigate("Feed");
        assertFalse(header.isShown());
        assertFalse(notice.isShown());
        assertTrue("the bar doesn't name the page", pageName.isShown());
        assertEquals(L10n.t("Feed"), pageName.getText().toString());
        assertTrue(pageName.createAccessibilityNodeInfo().isHeading());
        assertTrue("a category's page lost the search button", find.isShown());
        assertFalse(search.isShown());

        assertTrue(find.performClick());
        ShadowLooper.idleMainLooper();
        assertTrue("the button didn't open the field", search.isShown());
        assertTrue(search.isFocused());
        search.setText("ads");
        ShadowLooper.idleMainLooper();
        assertTrue("the bar doesn't say a search is on", searchTitle.isShown());
        assertFalse(pageName.isShown());
        assertFalse("the header stayed over search results", header.isShown());

        // Back ends the search and folds the field, on the page it started from.
        dialog.getDialog().onBackPressed();
        ShadowLooper.idleMainLooper();
        assertEquals("", search.getText().toString());
        assertTrue(dialog.searchFolded());
        assertEquals("Feed", page.navigation.route());
        assertTrue(pageName.isShown());
        // An open field with nothing in it folds before Back leaves the page.
        assertTrue(find.performClick());
        dialog.getDialog().onBackPressed();
        ShadowLooper.idleMainLooper();
        assertTrue(dialog.searchFolded());
        assertEquals("Feed", page.navigation.route());
        dialog.getDialog().onBackPressed();
        ShadowLooper.idleMainLooper();
        assertEquals("", page.navigation.route());
        assertTrue(header.isShown());
        assertTrue(notice.isShown());
        assertTrue(dialog.getDialog().isShowing());

        // Clearing the words with the field's own X keeps it open for new ones.
        assertTrue(find.performClick());
        search.setText("ads");
        search.setText("");
        ShadowLooper.idleMainLooper();
        assertFalse(dialog.searchFolded());
        // Another page starts folded.
        page.navigation.navigate("Posts");
        assertTrue(dialog.searchFolded());
    }

    @Test public void aResizedViewportKeepsBackSearchAndTheNativeListReachableAtTwiceTextSize() {
        SettingsDialog dialog = show(2f);
        ViewGroup root = (ViewGroup) dialog.getView();
        EditText search = find(root, EditText.class);
        assertNotNull(search);
        View notice = root.findViewWithTag(SettingsDialog.RISK_NOTICE);
        View find = root.findViewWithTag(SettingsDialog.SEARCH_BUTTON);
        measure(root, 320, 360);

        ImageButton back = find(root, ImageButton.class);
        View list = root.findViewById(android.R.id.list);
        assertNotNull(back);
        assertNotNull(list);
        assertTrue(back.getHeight() >= dp(48));
        assertWithin(root, back);
        assertWithin(root, find);
        assertTrue("the bar leaves no usable native list", list.getHeight() >= dp(48));
        // Tight: the notice waits for more room, the name stays.
        assertEquals(View.GONE, notice.getVisibility());
        assertTrue(text(root, "HushTumblr").isShown());
        // Past 130% text the logo steps aside so the name keeps its room.
        assertEquals(View.GONE, find(root.findViewWithTag(SettingsDialog.HEADER), ImageView.class).getVisibility());

        measure(root, 320, 800);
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
        assertFalse("the main page's logo and name came back over a category", dialog.getView()
                .findViewWithTag(SettingsDialog.HEADER).isShown());
        TextView pageName = dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
        assertTrue(pageName.isShown());
        assertEquals(L10n.t("Feed"), pageName.getText().toString());
        assertTrue("the tabs didn't come back", dialog.getView().findViewWithTag(SettingsDialog.CHIPS).isShown());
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
