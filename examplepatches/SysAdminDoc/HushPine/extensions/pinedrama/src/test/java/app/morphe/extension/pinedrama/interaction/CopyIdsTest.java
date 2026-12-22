package app.morphe.extension.pinedrama.interaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ss.android.ugc.aweme.feed.model.Aweme;
import com.ss.android.ugc.aweme.profile.model.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.util.List;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "en")
public class CopyIdsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> owner;
    private Activity activity;
    private boolean previousStatus;

    /** A base package with renamed strings and no account or post, like BaseSharePackage. */
    public static class BasePackage {
        public String LJLJLJ = "aweme";
    }

    /** A video's package as 48.2.3 has it: the post in a renamed field, no itemType or aweme by name. */
    public static class VideoPackage extends BasePackage {
        public Aweme LJZI;
    }

    /** A profile's package as 48.2.3 has it: the account in a renamed field. */
    public static class ProfilePackage extends BasePackage {
        public static User shared;
        public User LJZL;
    }

    /** A post whose ID a test sets; the stub's own getter throws. */
    public static final class Video extends Aweme {
        private final String aid;

        Video(String aid) { this.aid = aid; }

        @Override public String getAid() { return aid; }
    }

    @Before public void setUp() {
        previousStatus = SettingsStatus.copyIdsEnabled;
        SettingsStatus.copyIdsEnabled = true;
        Settings.COPY_IDS.save(true);
        owner = Robolectric.buildActivity(Activity.class).setup();
        activity = owner.get();
    }

    @After public void tearDown() {
        Settings.COPY_IDS.resetToDefault();
        SettingsStatus.copyIdsEnabled = previousStatus;
        CopyIds.onSharePackage(null);
        if (owner != null) owner.close();
    }

    @Test public void theSwitchStartsOff() {
        Settings.COPY_IDS.resetToDefault();
        assertFalse(Settings.COPY_IDS.get());
        assertTrue(CopyIds.targetsOf(profile("6812345678901234567", "nasa", "NASA")).isEmpty());
    }

    @Test public void aProfileSheetCopiesTheNameUsernameAndUserIdAndAVideoSheetItsId() {
        List<CopyIds.Target> profile = CopyIds.targetsOf(profile("6812345678901234567", "nasa", "NASA"));
        assertEquals(3, profile.size());
        assertEquals(CopyIds.COPY_NAME, profile.get(0).label);
        assertEquals("NASA", profile.get(0).text);
        assertEquals(CopyIds.COPY_USERNAME, profile.get(1).label);
        assertEquals("nasa", profile.get(1).text);
        assertEquals(CopyIds.COPY_USER_ID, profile.get(2).label);
        assertEquals("6812345678901234567", profile.get(2).text);

        List<CopyIds.Target> video = CopyIds.targetsOf(video("7312345678901234567"));
        assertEquals(1, video.size());
        assertEquals(CopyIds.COPY_VIDEO_ID, video.get(0).label);
        assertEquals("7312345678901234567", video.get(0).text);

        assertTrue("a profile without an account", CopyIds.targetsOf(new ProfilePackage()).isEmpty());
        assertTrue("a static account isn't the sheet's", CopyIds.targetsOf(sharedOnly()).isEmpty());
        assertTrue("a sheet for something else", CopyIds.targetsOf(new BasePackage()).isEmpty());
        assertTrue(CopyIds.targetsOf(null).isEmpty());
    }

    @Test public void longPressingTheBioCopiesWhatItWasBoundWith() {
        TextView bio = new TextView(activity);
        bio.setText("Exploring the universe... more");
        activity.setContentView(bio);

        CopyIds.onBio(bio, "Exploring the universe and our home planet");
        assertTrue(bio.performLongClick());
        assertEquals("Exploring the universe and our home planet", clip());
        assertEquals("Bio copied", ShadowToast.getTextOfLatestToast());

        Settings.COPY_IDS.save(false);
        clipboard().setPrimaryClip(android.content.ClipData.newPlainText("before", "before"));
        assertFalse("the switch is read at the press", bio.performLongClick());
        assertEquals("before", clip());
    }

    @Test public void anOffSwitchLeavesTheBioAlone() {
        Settings.COPY_IDS.save(false);
        TextView bio = new TextView(activity);
        CopyIds.onBio(bio, "Hello");
        assertFalse(bio.isLongClickable());
    }

    @Test public void theSheetGetsAButtonRowThatMovesTheActionsUpAndGoesAwayAgain() {
        FrameLayout panel = frame("Report");
        activity.setContentView(panel);
        View actions = panel.getChildAt(0);

        CopyIds.onSharePackage(profile("6812345678901234567", "nasa", null));
        CopyIds.onSharePanel(panel);
        idle();

        assertEquals(2, panel.getChildCount());
        LinearLayout row = (LinearLayout) panel.getChildAt(1);
        assertEquals(CopyIds.ROW_TAG, row.getTag());
        assertEquals(2, row.getChildCount());
        assertEquals("Copy username", ((TextView) row.getChildAt(0)).getText().toString());
        assertTrue("the action list makes room for the row",
                ((ViewGroup.MarginLayoutParams) actions.getLayoutParams()).bottomMargin > 0);

        assertTrue(row.getChildAt(1).performClick());
        assertEquals("6812345678901234567", clip());
        assertEquals("User ID copied", ShadowToast.getTextOfLatestToast());

        // The same panel attached again for a video reuses the row.
        CopyIds.onSharePackage(video("7312345678901234567"));
        CopyIds.onSharePanel(panel);
        idle();
        assertEquals(2, panel.getChildCount());
        assertEquals(1, row.getChildCount());
        assertTrue(row.getChildAt(0).performClick());
        assertEquals("7312345678901234567", clip());
        assertEquals("Video ID copied", ShadowToast.getTextOfLatestToast());

        // A sheet with nothing to copy hides the row and gives the actions their margin back.
        CopyIds.onSharePackage(new BasePackage());
        CopyIds.onSharePanel(panel);
        idle();
        assertEquals(View.GONE, row.getVisibility());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) actions.getLayoutParams()).bottomMargin);
    }

    @Test public void aSheetWithoutActionsGetsTheRowUnderItsAppsAndHandsItOverWhenTheyCome() {
        LinearLayout sheet = new LinearLayout(activity);
        FrameLayout apps = frame("Copy link");
        sheet.addView(apps);
        activity.setContentView(sheet);

        CopyIds.onSharePackage(profile("6812345678901234567", "nasa", null));
        CopyIds.onAppsPanel(apps);
        idle();
        assertEquals(View.VISIBLE, apps.getChildAt(1).getVisibility());
        assertTrue("the apps make room for the row",
                ((ViewGroup.MarginLayoutParams) apps.getChildAt(0).getLayoutParams()).bottomMargin > 0);

        FrameLayout actions = frame("Report");
        sheet.addView(actions);
        CopyIds.onSharePanel(actions);
        idle();
        assertEquals(View.GONE, apps.getChildAt(1).getVisibility());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) apps.getChildAt(0).getLayoutParams()).bottomMargin);
        assertEquals(View.VISIBLE, actions.getChildAt(1).getVisibility());
    }

    @Test public void anOffSwitchAddsNoRow() {
        Settings.COPY_IDS.save(false);
        FrameLayout panel = frame("Report");
        activity.setContentView(panel);
        CopyIds.onSharePackage(video("7312345678901234567"));
        CopyIds.onSharePanel(panel);
        idle();
        assertEquals(1, panel.getChildCount());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) panel.getChildAt(0).getLayoutParams()).bottomMargin);
    }

    /** A panel holding one list, standing in for PineDrama's action or apps list. */
    private FrameLayout frame(String label) {
        FrameLayout panel = new FrameLayout(activity);
        TextView list = new TextView(activity);
        list.setText(label);
        panel.addView(list, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return panel;
    }

    private static ProfilePackage profile(String uid, String handle, String name) {
        ProfilePackage sharePackage = new ProfilePackage();
        sharePackage.LJZL = new User();
        sharePackage.LJZL.uid = uid;
        sharePackage.LJZL.uniqueId = handle;
        sharePackage.LJZL.nickname = name;
        return sharePackage;
    }

    private static ProfilePackage sharedOnly() {
        ProfilePackage.shared = new User();
        ProfilePackage.shared.uid = "6800000000000000001";
        return new ProfilePackage();
    }

    private static VideoPackage video(String aid) {
        VideoPackage sharePackage = new VideoPackage();
        sharePackage.LJZI = new Video(aid);
        return sharePackage;
    }

    private ClipboardManager clipboard() {
        return (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
    }

    private String clip() {
        return clipboard().getPrimaryClip().getItemAt(0).getText().toString();
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
