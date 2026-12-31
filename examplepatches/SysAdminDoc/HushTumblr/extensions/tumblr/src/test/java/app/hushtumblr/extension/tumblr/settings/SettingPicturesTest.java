package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.settings.BooleanSetting;

/**
 * The drawn Off and On pictures in the "?" sheet of every option that changes how Tumblr looks:
 * each one belongs to a real row, draws without failing and shows a difference, sits over the
 * description with labels and one line for a screen reader, and turns round right to left.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SettingPicturesTest {
    private static final String DESCRIPTION = "Draws Tumblr's backgrounds in black.";

    @Rule public final SettingsContextRule context = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTumblrPreferenceFragment page;

    @After public void close() {
        if (controller != null) controller.close();
        DescriptionInfo.searching = false;
        PatchFamily.inBuildForTests = null;
        SettingPictures.forgetFailuresForTests();
    }

    private Activity activity() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        return controller.get();
    }

    private void openSettings() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        activity();
        dialog = new SettingsDialog();
        dialog.show(controller.get().getFragmentManager(), "hushtumblr_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = (HushTumblrPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertNotNull(page);
    }

    private ListView list() {
        return dialog.getView().findViewById(android.R.id.list);
    }

    @Test public void everySketchBelongsToARealRowOnAPage() {
        openSettings();
        Set<String> onPages = new HashSet<>();
        for (Preference section : page.sections()) {
            PreferenceCategory category = (PreferenceCategory) section;
            for (int i = 0; i < category.getPreferenceCount(); i++) {
                String key = category.getPreference(i).getKey();
                if (key != null) onPages.add(key);
            }
        }
        assertFalse(Sketches.keys().isEmpty());
        for (String key : Sketches.keys()) {
            assertTrue(key + " has a picture but no row", onPages.contains(key));
            assertTrue(SettingPictures.has(key));
        }
        // A row that hides posts or stops a popup has nothing on screen to picture.
        assertFalse(SettingPictures.has(Settings.HIDE_ADS.key));
        assertFalse(SettingPictures.has(null));
    }

    /**
     * The switches that change how a post's header, a blog's page, the dashboard's header or a long
     * text post looks show it in their sheet. The feed filters beside them hide whole posts, which
     * leaves nothing to picture.
     */
    @Test public void theNewerVisualSwitchesHavePictures() {
        for (BooleanSetting setting : new BooleanSetting[] {Settings.HIDE_JOIN_BUTTONS, Settings.HIDE_BLOG_HEADER_IMAGES,
                Settings.HIDE_SIDE_MENU, Settings.PLAIN_POST_TEXT, Settings.FILL_READER_NAME, Settings.QUICK_TAGS, Settings.UNFOLD_LONG_TEXT, Settings.HIDE_FOR_YOU_TAB, Settings.HIDE_DASHBOARD_TAB_ROW,
                Settings.ONE_NOTES_COUNT, Settings.PAUSE_ANIMATED_AVATARS, Settings.START_TAB, Settings.DIM_SEEN_POSTS,
                Settings.HIDE_NAME_BADGES, Settings.SHOW_FILTERED_POST_TAGS, Settings.MARK_REBLOGGED_POSTS,
                Settings.FOOTER_BUTTONS_RIGHT, Settings.SQUARE_AVATARS}) {
            assertTrue(setting.key + " has no picture", SettingPictures.has(setting.key));
            AlertDialog sheet = DescriptionInfo.show(activity(), "Title", DESCRIPTION, setting.key);
            assertTrue(setting.key + ": no picture in its sheet", DescriptionInfo.picture(sheet) instanceof PicturePair);
            sheet.dismiss();
            controller.close();
            controller = null;
        }
        for (BooleanSetting setting : new BooleanSetting[] {Settings.HIDE_COMMUNITY_POSTS,
                Settings.HIDE_UNJOINED_COMMUNITY_POSTS, Settings.TEXT_POSTS_ONLY_FOLLOWED, Settings.HIDE_COMMUNITY_TEXT_POSTS}) {
            assertFalse(setting.key + " hides posts, which has nothing to picture", SettingPictures.has(setting.key));
        }
    }

    /** Off and On draw without failing, and a reader can see where they differ. */
    @Test @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void everySketchDrawsTwoFramesThatDiffer() {
        PicturePair.Palette palette = SettingPictures.palette(ScreenColors.DEFAULT);
        int width = 168;
        int height = Math.round(PicturePair.phoneHeight(width));
        for (String key : Sketches.keys()) {
            Bitmap off = frame(key, false, palette, width, height);
            Bitmap on = frame(key, true, palette, width, height);
            int differ = 0;
            int drawn = 0;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (off.getPixel(x, y) != on.getPixel(x, y)) differ++;
                    int pixel = off.getPixel(x, y);
                    if (pixel != palette.screen && pixel != palette.edge && pixel != 0) drawn++;
                }
            }
            assertTrue(key + ": Off and On look the same (" + differ + " pixels apart)", differ >= 40);
            assertTrue(key + ": the phone is empty", drawn >= width * 4);
        }
    }

    private static Bitmap frame(String key, boolean on, PicturePair.Palette palette, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        PicturePair.drawPhone(new Canvas(bitmap), new RectF(0, 0, width, height), Sketches.of(key), on, palette);
        return bitmap;
    }

    @Test public void aSwitchsSheetShowsItsPictureOverItsDescription() {
        AlertDialog sheet = DescriptionInfo.show(activity(), "Dark background", DESCRIPTION, Settings.DARK_BACKGROUND.key);
        assertTrue(sheet.isShowing());
        View picture = DescriptionInfo.picture(sheet);
        assertTrue("no picture in the sheet", picture instanceof PicturePair);
        PicturePair pair = (PicturePair) picture;
        assertFalse(pair.failed());
        assertEquals("Off", pair.firstLabel().getText().toString());
        assertEquals("On", pair.secondLabel().getText().toString());
        // One stop for a screen reader, which says both frames and their labels.
        assertEquals("Picture: Dark background, Off, then On", String.valueOf(pair.getContentDescription()));
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, pair.getImportantForAccessibility());
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS, pair.frames().getImportantForAccessibility());
        TextView text = sheet.getWindow().getDecorView().findViewWithTag(DescriptionInfo.TEXT);
        assertNotNull("no description under the picture", text);
        assertEquals(DESCRIPTION, text.getText().toString());
        assertEquals(ScreenColors.DEFAULT.summary, text.getCurrentTextColor());
        // The text is said once, under the picture, not in the sheet's own message as well.
        TextView message = sheet.findViewById(android.R.id.message);
        assertTrue(message == null || message.getVisibility() != View.VISIBLE || TextUtils.isEmpty(message.getText()));
    }

    @Test public void aSwitchWithoutAPictureShowsItsDescriptionAlone() {
        AlertDialog sheet = DescriptionInfo.show(activity(), "Hide ads", "Takes ads out of the feed.", Settings.HIDE_ADS.key);
        assertNull(DescriptionInfo.picture(sheet));
        assertNull(sheet.getWindow().getDecorView().findViewWithTag(DescriptionInfo.TEXT));
        assertEquals("Takes ads out of the feed.", ((TextView) sheet.findViewById(android.R.id.message)).getText().toString());
    }

    /** A row of choices has no description of its own: its sheet is the picture, labeled with the two ends. */
    @Test public void aRowOfChoicesIsLabeledWithItsTwoEnds() {
        AlertDialog sheet = DescriptionInfo.show(activity(), "Size", null, HushTumblrPreferenceFragment.TEXT_SIZE_ROW);
        PicturePair pair = (PicturePair) DescriptionInfo.picture(sheet);
        assertNotNull(pair);
        String smallest = HushTumblrPreferenceFragment.textSizeShown(TextSettings.TEXT_SIZES.get(0));
        String largest = HushTumblrPreferenceFragment.textSizeShown(TextSettings.TEXT_SIZES.get(TextSettings.TEXT_SIZES.size() - 1));
        assertEquals(smallest, pair.firstLabel().getText().toString());
        assertEquals(largest, pair.secondLabel().getText().toString());
        assertEquals("Picture: Size, " + smallest + ", then " + largest, String.valueOf(pair.getContentDescription()));
        assertNull(sheet.getWindow().getDecorView().findViewWithTag(DescriptionInfo.TEXT));
    }

    /**
     * Collapsed post length and Size say their choice in place, with no description to hide, and
     * still carry the "?" so their picture is a tap away.
     */
    @Test public void aPicturedRowOfChoicesKeepsItsMarkAndOpensThePicture() {
        openSettings();
        for (String key : new String[] {HushTumblrPreferenceFragment.TEXT_SIZE_ROW, HushTumblrPreferenceFragment.LONG_POST_SIZE_ROW}) {
            Preference row = page.findPreference(key);
            assertNotNull(key, row);
            assertTrue(page.navigation.open(row));
            int at = -1;
            for (int i = 0; i < list().getCount(); i++) if (list().getItemAtPosition(i) == row) at = i;
            assertTrue(key + " isn't on its page", at >= 0);
            View view = list().getAdapter().getView(at, null, list());
            view.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
            TextView title = view.findViewById(android.R.id.title);
            TextView summary = view.findViewById(android.R.id.summary);
            assertEquals(key, DescriptionInfo.TAG, title.getTag());
            assertTrue(title.getCompoundDrawablesRelative()[2] instanceof DescriptionInfo.Mark);
            assertEquals("the choice it holds stays in sight", View.VISIBLE, summary.getVisibility());
            assertEquals(String.valueOf(row.getSummary()), summary.getText().toString());
            tapEnd(title);
            AlertDialog sheet = (AlertDialog) ShadowDialog.getLatestDialog();
            assertNotNull(sheet);
            assertTrue(sheet.isShowing());
            assertTrue(key + ": no picture in its sheet", DescriptionInfo.picture(sheet) instanceof PicturePair);
            sheet.dismiss();
            ShadowLooper.idleMainLooper();
            assertTrue(page.navigation.back());
        }
    }

    /** A search shows rows as Android drew them, so the picture's "?" waits for the page. */
    @Test public void aSearchShowsARowOfChoicesWithoutTheMark() {
        DescriptionInfo.searching = true;
        assertFalse(DescriptionInfo.pictured(activity(), HushTumblrPreferenceFragment.TEXT_SIZE_ROW));
        DescriptionInfo.searching = false;
        assertTrue(DescriptionInfo.pictured(controller.get(), HushTumblrPreferenceFragment.TEXT_SIZE_ROW));
        assertFalse(DescriptionInfo.pictured(controller.get(), Settings.HIDE_ADS.key));
    }

    /** Right to left, Off sits on the right under its label, and each phone is turned round. */
    @Test @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void rightToLeftMirrorsThePair() {
        Activity activity = activity();
        PicturePair.Palette palette = SettingPictures.palette(ScreenColors.DEFAULT);
        Sketches.Sketch sketch = Sketches.of(Settings.HIDE_SIDE_MENU.key);
        PicturePair ltr = new PicturePair(activity, sketch, palette, "Off", "On", "Picture", null);
        PicturePair rtl = new PicturePair(activity, sketch, palette, "Off", "On", "Picture", null);
        rtl.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Bitmap left = draw(ltr);
        Bitmap right = draw(rtl);
        int width = left.getWidth();
        int height = left.getHeight();
        int mirrored = 0;
        int symmetric = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!near(left.getPixel(x, y), right.getPixel(width - 1 - x, y))) mirrored++;
                if (!near(left.getPixel(x, y), left.getPixel(width - 1 - x, y))) symmetric++;
            }
        }
        assertTrue("the pair isn't its own mirror image, so the check means something", symmetric > width * height / 200);
        assertTrue("right to left isn't the mirror image (" + mirrored + " pixels)", mirrored <= width * height / 1000);
        assertTrue(ltr.firstLabel().getLeft() < ltr.secondLabel().getLeft());
        assertTrue("Off's label isn't on the right", rtl.firstLabel().getLeft() > rtl.secondLabel().getLeft());
    }

    private static Bitmap draw(PicturePair pair) {
        int width = PicturePair.dp(pair.getContext(), PicturePair.HALF_DP * 2);
        pair.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        pair.layout(0, 0, pair.getMeasuredWidth(), pair.getMeasuredHeight());
        View frames = pair.frames();
        Bitmap bitmap = Bitmap.createBitmap(frames.getWidth(), frames.getHeight(), Bitmap.Config.ARGB_8888);
        frames.draw(new Canvas(bitmap));
        assertFalse(pair.failed());
        return bitmap;
    }

    private static boolean near(int a, int b) {
        for (int shift = 0; shift <= 24; shift += 8) {
            if (Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)) > 24) return false;
        }
        return true;
    }

    /** A sketch that throws hides the pair instead of the sheet, and says so once. */
    @Test public void aSketchThatFailsHidesOnlyThePicture() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        Sketches.Sketch broken = new Sketches.Sketch((phone, on) -> {
            throw new IllegalStateException("broken sketch");
        }, null, null);
        int[] heard = {0};
        PicturePair pair = new PicturePair(activity, broken, SettingPictures.palette(ScreenColors.DEFAULT),
                "Off", "On", "Picture", failure -> heard[0]++);
        android.widget.FrameLayout holder = new android.widget.FrameLayout(activity);
        holder.addView(pair);
        pair.measure(View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        pair.layout(0, 0, pair.getMeasuredWidth(), pair.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, pair.frames().getWidth()), Math.max(1, pair.frames().getHeight()),
                Bitmap.Config.ARGB_8888);
        pair.frames().draw(new Canvas(bitmap));
        pair.frames().draw(new Canvas(bitmap));
        assertTrue(pair.failed());
        assertEquals("told once", 1, heard[0]);
        // It hides once it's on a window, as in the sheet, where what it posts runs.
        activity.setContentView(holder);
        ShadowLooper.idleMainLooper();
        assertEquals("the picture hides", View.GONE, pair.getVisibility());
        assertEquals("the sheet stays", View.VISIBLE, holder.getVisibility());
    }

    private static void tapEnd(TextView title) {
        float x = title.getWidth() - title.getPaddingRight() - 2;
        float y = title.getHeight() / 2f;
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, x, y, 0);
        title.dispatchTouchEvent(down);
        title.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        ShadowLooper.idleMainLooper();
    }
}
