/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 0de4af51e (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.Setting;

/**
 * The help sheet's pictures of what a switch that changes how Pinterest looks does: each one is a
 * real switch on its page with a "?" that opens it, every sketch draws with its two frames
 * different, right to left mirrors it, and a sketch that fails leaves the sheet as it was.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w320dp-h480dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class SettingPicturesTest {
    private static final String DESCRIPTION = "Hides Create in the bottom bar and at the top of Home.";
    /** The choices with a picture, by their rows' keys: Pinterest's own choice, then the one drawn. */
    private static final Map<String, String[]> CHOICES = new HashMap<>();

    static {
        CHOICES.put("action_ai_label", new String[]{"Pinterest's label", "AI"});
        CHOICES.put("action_image_size_shows", new String[]{"Width and height", "Width, height and file size"});
        CHOICES.put("action_board_tab_position", new String[]{"Where Pinterest puts it", "Top center"});
        CHOICES.put("action_board_sheet_size", new String[]{"Pinterest's own height", "Full screen"});
        CHOICES.put("action_nav_badge_color", new String[]{"Pinterest's red", "Your color"});
        CHOICES.put("action_save_button_color", new String[]{"Pinterest's red", "Your color"});
    }

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;

    @Before
    public void everyPatchIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        SettingPictures.forgetFailuresForTests();
    }

    @After
    public void restore() {
        ShadowAlertDialog.reset();
        if (controller != null) controller.close();
        PatchFamily.inBuildForTests = null;
        SettingPictures.forgetFailuresForTests();
    }

    private Activity activity() {
        if (controller == null) controller = Robolectric.buildActivity(Activity.class).setup();
        return controller.get();
    }

    private static HushPinterestPreferenceFragment page(SettingsDialog dialog) {
        Object page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no settings page in the dialog", page instanceof HushPinterestPreferenceFragment);
        return (HushPinterestPreferenceFragment) page;
    }

    private static ListView laidOut(SettingsDialog dialog) {
        ShadowLooper.idleMainLooper();
        ListView list = dialog.getView().findViewById(android.R.id.list);
        assertNotNull("no list in the dialog", list);
        list.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 320, 480);
        return list;
    }

    /** Row [position] of [list] as its adapter draws it at the test screen's width. */
    private static View render(ListView list, int position) {
        View row = list.getAdapter().getView(position, null, list);
        return laidOut(row, 320);
    }

    private static View laidOut(View view, int width) {
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        return view;
    }

    /** Whether [title] ends in the "?". */
    private static boolean badged(TextView title) {
        if (!(title.getText() instanceof Spanned)) return false;
        Spanned text = (Spanned) title.getText();
        for (ImageSpan span : text.getSpans(0, text.length(), ImageSpan.class)) {
            if (span.getDrawable() instanceof DescriptionInfo.Mark) return true;
        }
        return false;
    }

    /** A tap on the "?" at the end of [title], where its own touch handling looks for it. */
    private static boolean pressMark(TextView title) {
        Layout layout = title.getLayout();
        assertNotNull("the title is laid out", layout);
        int last = title.getText().length() - 1;
        int size = Math.round(title.getTextSize());
        float edge = layout.getPrimaryHorizontal(last) + title.getTotalPaddingLeft();
        float x = layout.isRtlCharAt(last) ? edge - size / 2f : edge + size / 2f;
        int line = layout.getLineForOffset(last);
        float y = (layout.getLineTop(line) + layout.getLineBottom(line)) / 2f + title.getTotalPaddingTop();
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, x, y, 0);
        boolean taken = title.dispatchTouchEvent(down);
        title.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        ShadowLooper.idleMainLooper();
        return taken;
    }

    /**
     * Each sketched row is a real switch on its page with a "?" that opens its picture over its
     * description, and the switches without one open their sheet as before.
     */
    @Test
    public void everyPictureIsARealSwitchOnItsPageWithAQuestionMarkThatOpensIt() {
        SettingsDialog dialog = SettingsL10nTest.show(activity());
        HushPinterestPreferenceFragment page = page(dialog);
        Set<String> found = new TreeSet<>();
        Set<String> opened = new TreeSet<>();
        int plain = 0;
        for (Preference section : page.sections()) {
            assertTrue("can't open " + section.getTitle(), page.jumpTo(section));
            ListView list = laidOut(dialog);
            ListAdapter adapter = list.getAdapter();
            for (int i = 0; i < adapter.getCount(); i++) {
                if (!(adapter.getItem(i) instanceof Preference)) continue;
                Preference row = (Preference) adapter.getItem(i);
                String key = row.getKey();
                if (key == null || TextUtils.isEmpty(row.getTitle())) continue;
                if (!SettingPictures.has(key)) {
                    if (row instanceof TwoStatePreference && !TextUtils.isEmpty(row.getSummary())) plain++;
                    continue;
                }
                String[] labels = CHOICES.get(key);
                if (labels == null) {
                    assertTrue(key + " is a switch", row instanceof TwoStatePreference);
                    assertNotNull(key + " is a setting", Setting.getSettingFromPath(key));
                    labels = new String[]{"Off", "On"};
                } else {
                    assertFalse(key + " is a choice, not a switch", row instanceof TwoStatePreference);
                }
                found.add(key);
                if (!row.isEnabled()) continue;
                TextView title = render(list, i).findViewById(android.R.id.title);
                assertTrue(section.getTitle() + ": " + row.getTitle() + " has its ?", badged(title));
                assertTrue(row.getTitle() + "'s ? takes the tap", pressMark(title));
                AlertDialog sheet = ShadowAlertDialog.getLatestAlertDialog();
                assertNotNull(row.getTitle() + "'s ? opens the sheet", sheet);
                assertSheet(sheet, row.getTitle().toString(), String.valueOf(row.getSummary()), labels[0], labels[1]);
                sheet.dismiss();
                ShadowAlertDialog.reset();
                opened.add(key);
            }
            assertTrue(page.backFromJump());
        }
        Set<String> sketched = new TreeSet<>();
        for (String key : Sketches.keys()) sketched.add(key);
        assertEquals("every picture's switch is on a page", sketched, found);
        assertEquals("every picture opens from its switch's ?", sketched, opened);
        assertTrue("only " + plain + " plain switches", plain > 15);
    }

    /** [sheet] for a switch titled [title]: its picture between the title and [text]. */
    private static void assertSheet(AlertDialog sheet, String title, String text) {
        assertSheet(sheet, title, text, "Off", "On");
    }

    /** [sheet] for a row titled [title]: its picture, labeled [first] and [second], between the title and [text]. */
    private static void assertSheet(AlertDialog sheet, String title, String text, String first, String second) {
        assertEquals(title, HelpSheet.title(sheet).getText().toString());
        View picture = HelpSheet.picture(sheet);
        assertNotNull(title + "'s sheet shows its picture", picture);
        assertTrue(picture instanceof PicturePair);
        assertEquals(View.VISIBLE, picture.getVisibility());
        String said = String.valueOf(picture.getContentDescription());
        assertEquals("Picture: " + title + ", " + first + ", then " + second, said);
        TextView body = HelpSheet.text(sheet);
        ViewGroup column = (ViewGroup) picture.getParent();
        assertSame("the picture sits in the sheet with the text", column, body.getParent());
        assertTrue("under the title", column.indexOfChild(HelpSheet.title(sheet)) < column.indexOfChild(picture));
        assertTrue("over the text", column.indexOfChild(picture) < column.indexOfChild(body));
        assertEquals(View.VISIBLE, body.getVisibility());
        assertEquals(text, body.getText().toString());
    }

    /** A sketched switch shows its "?" with no description too, and its sheet is the picture alone. */
    @Test
    public void aSketchedSwitchHasItsQuestionMarkEvenWithNoDescription() {
        Activity activity = activity();
        FrameLayout parent = new FrameLayout(activity);
        SwitchPreference described = SettingsRows.toggle(activity, Settings.HIDE_NAV_CREATE,
                "Hide Create button", DESCRIPTION);
        described.setPersistent(false);
        assertTrue(DescriptionInfo.behindInfo(described));
        TextView title = laidOut(described.getView(null, parent), 320).findViewById(android.R.id.title);
        assertTrue(badged(title));
        assertTrue(pressMark(title));
        AlertDialog sheet = ShadowAlertDialog.getLatestAlertDialog();
        assertSheet(sheet, "Hide Create button", DESCRIPTION);
        PicturePair pair = (PicturePair) HelpSheet.picture(sheet);
        assertEquals("Off", pair.firstLabel().toString());
        assertEquals("On", pair.secondLabel().toString());
        sheet.dismiss();

        SwitchPreference bare = SettingsRows.toggle(activity, Settings.HIDE_NAV_CREATE,
                "Hide Create button", "");
        bare.setPersistent(false);
        assertTrue("a picture alone earns the ?", DescriptionInfo.behindInfo(bare));
    }

    /**
     * A choice with a picture ends its title in a ? too, keeps its summary in sight since that names
     * what's picked, offers Show description to a screen reader, and its sheet names both choices.
     * A choice with no picture is as before.
     */
    @Test
    public void aChoiceWithAPictureKeepsItsSummaryAndOpensItsPicture() {
        Activity activity = activity();
        FrameLayout parent = new FrameLayout(activity);
        BoardSheetSizePreference row = new BoardSheetSizePreference(activity);
        assertTrue(DescriptionInfo.behindInfo(row));
        View view = laidOut(row.getView(null, parent), 320);
        TextView title = view.findViewById(android.R.id.title);
        assertTrue("the choice has its ?", badged(title));
        assertEquals("Board list height", String.valueOf(title.getContentDescription()));
        assertEquals("the choice still says what's picked", View.VISIBLE,
                view.findViewById(android.R.id.summary).getVisibility());
        AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain();
        view.onInitializeAccessibilityNodeInfo(info);
        assertEquals(Button.class.getName(), String.valueOf(info.getClassName()));
        boolean described = false;
        for (AccessibilityNodeInfo.AccessibilityAction action : info.getActionList()) {
            if (action.getId() == DescriptionInfo.SHOW_ACTION) described = true;
        }
        assertTrue("a screen reader can open the picture", described);
        assertTrue(pressMark(title));
        AlertDialog sheet = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("the ? opens the sheet", sheet);
        assertSheet(sheet, "Board list height", String.valueOf(row.getSummary()), "Pinterest's own height", "Full screen");
        sheet.dismiss();

        LandingTabPreference plain = new LandingTabPreference(activity);
        assertFalse("no picture, no ?", DescriptionInfo.behindInfo(plain));
        TextView plainTitle = laidOut(plain.getView(null, parent), 320).findViewById(android.R.id.title);
        assertFalse(badged(plainTitle));
    }

    /** A switch with no picture: its sheet is the title and the text, as before. */
    @Test
    public void aSwitchWithNoPictureIsAsBefore() {
        Activity activity = activity();
        assertFalse(SettingPictures.has(Settings.STRIP_LINK_TRACKING.key));
        assertFalse(SettingPictures.has(null));
        assertNull(SettingPictures.view(activity, Settings.STRIP_LINK_TRACKING.key, "Strip link tracking"));
        SwitchPreference bare = SettingsRows.toggle(activity, Settings.STRIP_LINK_TRACKING, "Strip link tracking", "");
        assertFalse("no description and no picture, no ?", DescriptionInfo.behindInfo(bare));

        AlertDialog sheet = HelpSheet.show(activity, "Strip link tracking", DESCRIPTION, Settings.STRIP_LINK_TRACKING.key);
        assertNull("no picture", HelpSheet.picture(sheet));
        assertEquals(DESCRIPTION, HelpSheet.text(sheet).getText().toString());
        assertEquals(View.VISIBLE, HelpSheet.text(sheet).getVisibility());
        sheet.dismiss();
    }

    private static int differing(Bitmap a, Bitmap b) {
        int count = 0;
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (distance(a.getPixel(x, y), b.getPixel(x, y)) > 24) count++;
            }
        }
        return count;
    }

    private static int distance(int a, int b) {
        return Math.abs(Color.red(a) - Color.red(b)) + Math.abs(Color.green(a) - Color.green(b))
                + Math.abs(Color.blue(a) - Color.blue(b));
    }

    private static Bitmap drawn(View view, int background) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(background);
        view.draw(canvas);
        return bitmap;
    }

    /**
     * Every sketch draws, its Off and On frames differ, and the pair as the sheet shows it is saved
     * under build/pictures to look at.
     */
    @Test
    public void everySketchDrawsAndItsFramesDiffer() throws Exception {
        Activity activity = activity();
        File folder = new File("build/pictures");
        assertTrue(folder.isDirectory() || folder.mkdirs());
        List<String> keys = new ArrayList<>();
        for (String key : Sketches.keys()) keys.add(key);
        assertTrue("about seventy switches", keys.size() >= 60);
        for (String key : keys) {
            PicturePair pair = (PicturePair) SettingPictures.view(activity, key, key);
            assertNotNull(key, pair);
            int width = 168;
            int height = Math.round(width * PicturePair.SCREEN_HEIGHT_DP / (float) PicturePair.SCREEN_WIDTH_DP);
            int changed = differing(pair.render(false, width, height), pair.render(true, width, height));
            assertTrue(key + ": off and on differ in " + changed + " px", changed >= 20);
            int wide = 2 * PicturePair.SCREEN_WIDTH_DP + PicturePair.GAP_DP;
            Bitmap picture = drawn(laidOut(pair, wide), ScreenColors.DEFAULT.dialog);
            assertFalse(key + " drew", pair.failed());
            try (FileOutputStream png = new FileOutputStream(new File(folder, key + ".png"))) {
                assertTrue(picture.compress(Bitmap.CompressFormat.PNG, 100, png));
            }
        }
    }

    /** The changed part is the page's heading blue, and the rest takes the page's own colors. */
    @Test
    public void thePictureTakesThePagesColors() {
        ScreenColors colors = ScreenColors.DEFAULT;
        PicturePair.Palette palette = SettingPictures.palette(colors);
        assertEquals(colors.background, palette.screen);
        assertEquals(colors.heading, palette.changed);
        assertEquals(colors.summary, palette.label);
        assertNotEquals("quiet shapes show on the screen", palette.screen, palette.quiet);
        assertNotEquals(palette.quiet, palette.changed);
        assertTrue("the middle shapes are louder than the quiet ones",
                Math.abs(luminance(palette.mid) - luminance(palette.screen))
                        > Math.abs(luminance(palette.quiet) - luminance(palette.screen)));
    }

    private static double luminance(int color) {
        return 0.2126 * Color.red(color) + 0.7152 * Color.green(color) + 0.0722 * Color.blue(color);
    }

    /** Right to left, the pair reads the other way: what's on the left in LTR is on the right. */
    @Test
    public void rightToLeftMirrorsThePicture() {
        Activity activity = activity();
        activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        String key = Settings.HIDE_NAV_CREATE.key;
        int width = 2 * PicturePair.SCREEN_WIDTH_DP + PicturePair.GAP_DP;
        PicturePair ltr = (PicturePair) SettingPictures.view(activity, key, "Hide Create button");
        PicturePair rtl = (PicturePair) SettingPictures.view(activity, key, "Hide Create button");
        FrameLayout left = new FrameLayout(activity);
        FrameLayout right = new FrameLayout(activity);
        left.addView(ltr);
        right.addView(rtl);
        right.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        laidOut(left, width);
        laidOut(right, width);
        assertEquals(View.LAYOUT_DIRECTION_RTL, rtl.getLayoutDirection());
        Bitmap a = drawn(ltr, Color.BLACK);
        Bitmap b = drawn(rtl, Color.BLACK);
        // The phones only: the labels under them are words, which never mirror.
        int phones = a.getHeight() - PicturePair.LABEL_DP;
        int mirrored = 0, same = 0, total = a.getWidth() * phones;
        for (int y = 0; y < phones; y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (distance(a.getPixel(x, y), b.getPixel(a.getWidth() - 1 - x, y)) > 48) mirrored++;
                if (distance(a.getPixel(x, y), b.getPixel(x, y)) > 48) same++;
            }
        }
        assertTrue("the right to left phones are the mirror image: " + mirrored + " of " + total + " px differ",
                mirrored < total / 100);
        assertTrue("and not the same picture: " + same + " px differ", same > total / 100);
        assertEquals("On", rtl.firstLabel().toString());
        assertEquals("Off", rtl.secondLabel().toString());
        assertEquals("Off", ltr.firstLabel().toString());
    }

    /** A sketch that throws is reported once and hidden, and the sheet stays with its text. */
    @Test
    public void aSketchThatFailsHidesItselfAndTheSheetStays() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        Sketches.Sketch broken = (pen, on) -> {
            throw new IllegalStateException("a sketch that fails");
        };
        assertNull("one that throws at once never reaches the sheet",
                SettingPictures.pictureOf(activity, "broken", "Broken", broken));

        List<Throwable> heard = new ArrayList<>();
        boolean[] drawnOnce = {false};
        Sketches.Sketch later = (pen, on) -> {
            if (drawnOnce[0]) throw new IllegalStateException("a sketch that fails later");
        };
        PicturePair pair = new PicturePair(activity, later, SettingPictures.palette(ScreenColors.DEFAULT),
                "Off", "On", "Picture: broken, Off, then On", heard::add);
        pair.tryDraw();
        drawnOnce[0] = true;
        FrameLayout holder = new FrameLayout(activity);
        holder.addView(pair);
        laidOut(holder, 2 * PicturePair.SCREEN_WIDTH_DP + PicturePair.GAP_DP);
        drawn(holder, Color.BLACK);
        assertTrue(pair.failed());
        assertEquals(1, heard.size());
        // It hides once it's on a window, as in the sheet, where what it posts runs.
        activity.setContentView(holder);
        ShadowLooper.idleMainLooper();
        assertEquals("the picture hides", View.GONE, pair.getVisibility());
        pair.draw(new Canvas(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)));
        assertEquals("and doesn't try again", 1, heard.size());

        AlertDialog sheet = HelpSheet.show(activity, "Hide Create button", DESCRIPTION, Settings.HIDE_NAV_CREATE.key);
        assertNotNull(sheet);
        assertTrue(sheet.isShowing());
        assertEquals(DESCRIPTION, HelpSheet.text(sheet).getText().toString());
        sheet.dismiss();
    }
}
