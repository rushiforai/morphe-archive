/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.hushpinterest.extension.pinterest.actions.FileSizesForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ImageSizeLineTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private static final long OCT_12_2026 = 1_791_806_400_000L;
    private static final int CHEVRON_ID = 0x7f0b1234;
    private static final char TIMES = (char) 0xD7;
    private static final char DOT = (char) 0xB7;
    private static final char ISOLATE_START = (char) 0x2068, ISOLATE_END = (char) 0x2069;

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Json { String value(); String[] alternate() default {}; }

    /** Stands in for Pinterest's pin model, with the fields the media lookup reads. */
    static final class Pin {
        @Json("id") String id = "123456789";
        @Json("images") Object images;
        @Json("videos") Object videos;
        @Json("created_at") Object createdAt;
    }

    private static Map<String, Object> image(String size, Object width, Object height) {
        Map<String, Object> image = new HashMap<>();
        image.put("url", "https://i.pinimg.com/" + size + "/aa/bb/cc/aabbcc.jpg");
        image.put("width", width);
        image.put("height", height);
        return image;
    }

    /** A picture pin carrying a small and a large copy, as the app's API sends them. */
    private static Pin picture() {
        Pin pin = new Pin();
        Map<String, Object> images = new HashMap<>();
        images.put("236x", image("236x", 236, 354));
        images.put("736x", image("736x", 736, 1104));
        pin.images = images;
        return pin;
    }

    private static Pin video() {
        Pin pin = picture();
        Map<String, Object> clip = new HashMap<>();
        clip.put("url", "https://v1.pinimg.com/videos/mc/720p/aa/bb/cc/aabbcc.mp4");
        clip.put("width", 720);
        clip.put("height", 1280);
        pin.videos = Collections.singletonMap("video_list", Collections.singletonMap("V_720P", clip));
        return pin;
    }

    private static Context pinterest() {
        Context app = RuntimeEnvironment.getApplication();
        Resources base = app.getResources();
        @SuppressWarnings("deprecation")
        Resources resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) {
                return PostedDate.TITLE_CHEVRON.equals(name) && "id".equals(type) ? CHEVRON_ID : super.getIdentifier(name, type, owner);
            }
        };
        return new ContextWrapper(app) {
            @Override public Resources getResources() {
                return resources;
            }
        };
    }

    private static LinearLayout module() {
        Context pinterest = pinterest();
        LinearLayout module = new LinearLayout(pinterest);
        LinearLayout row = new LinearLayout(pinterest);
        row.addView(new TextView(pinterest));
        View chevron = new View(pinterest);
        chevron.setId(CHEVRON_ID);
        row.addView(chevron);
        module.addView(row);
        return module;
    }

    private static TextView line(LinearLayout module) {
        return module.findViewWithTag(PostedDate.LINE_TAG);
    }

    private static String shown(LinearLayout module) {
        return line(module).getText().toString().replace(String.valueOf(ISOLATE_START), "").replace(String.valueOf(ISOLATE_END), "");
    }

    /** The line for a copy whose address ends in .jpg, as every pin here comes with unless it says otherwise. */
    private static String size(String dimensions, String megapixels) {
        return size(dimensions, megapixels, "JPEG");
    }

    private static String size(String dimensions, String megapixels, String type) {
        return dimensions.replace('x', TIMES) + " " + DOT + " " + megapixels + " MP" + (type == null ? "" : " " + DOT + " " + type);
    }

    private static final String LARGEST = "https://i.pinimg.com/736x/aa/bb/cc/aabbcc.jpg";
    private static final String OTHER = "https://i.pinimg.com/736x/dd/ee/ff/ddeeff.jpg";
    private final List<Runnable> asks = new ArrayList<>();
    private final Map<String, Long> sizes = new HashMap<>();

    private static String plain(String text) {
        return text.replace(String.valueOf(ISOLATE_START), "").replace(String.valueOf(ISOLATE_END), "");
    }

    /** Another picture pin of the same size, at another address. */
    private static Pin otherPicture() {
        Pin pin = new Pin();
        Map<String, Object> large = image("736x", 736, 1104);
        large.put("url", OTHER);
        pin.images = Collections.singletonMap("736x", large);
        return pin;
    }

    @After public void restore() {
        FileSizesForTests.restore();
        PostedDate.SIZE_SHOWS.resetToDefault();
        PauseForTests.resume();
        Settings.SHOW_IMAGE_SIZE.resetToDefault();
        Settings.SHOW_POSTED_DATE.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultTheModuleStaysAsPinterestBuiltIt() {
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertEquals(1, module.getChildCount());
        assertEquals(LinearLayout.HORIZONTAL, module.getOrientation());
    }

    @Test public void onItShowsTheLargestCopysSizeAndCountsIt() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertEquals(size("736 x 1104", "0.8"), shown(module));
        assertEquals(View.VISIBLE, line(module).getVisibility());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("image size shown"));
    }

    /** The type comes from the address alone: nothing is asked, and an address that doesn't tell adds nothing. */
    @Test public void theLineNamesTheTypeThePicturesAddressGives() {
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        String[][] types = {{"jpeg", "JPEG"}, {"png", "PNG"}, {"webp", "WebP"}, {"gif", "GIF"}, {"PNG?x=1.gif", "PNG"}};
        for (String[] type : types) {
            Map<String, Object> large = image("736x", 736, 1104);
            large.put("url", "https://i.pinimg.com/736x/aa/bb/cc/aabbcc." + type[0]);
            Pin pin = new Pin();
            pin.images = Collections.singletonMap("736x", large);
            LinearLayout module = module();
            PostedDate.showSize(module, pin);
            assertEquals(size("736 x 1104", "0.8", type[1]), shown(module));
        }
        assertTrue("nothing waits to be asked", asks.isEmpty());
        assertEquals(size("736 x 1104", "0.8", null), plain(PostedDate.sizeLine(new int[] {736, 1104}, null, "", -1)));
    }

    @Test public void aTinyImageLeavesOutTheMegapixels() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        Pin pin = new Pin();
        pin.images = Collections.singletonMap("75x", image("75x", 75, 75));
        LinearLayout module = module();
        PostedDate.showSize(module, pin);
        assertEquals("75 x 75".replace('x', TIMES) + " " + DOT + " JPEG", shown(module));
    }

    @Test public void itSitsBesideThePostedDateInEitherOrder() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        Settings.SHOW_POSTED_DATE.save(true);
        Pin pin = picture();
        pin.createdAt = new Date(OCT_12_2026);
        String expected = "Oct 12, 2026 " + DOT + " " + size("736 x 1104", "0.8");

        LinearLayout dateFirst = module();
        PostedDate.show(dateFirst, pin);
        PostedDate.showSize(dateFirst, pin);
        assertEquals(expected, shown(dateFirst));

        LinearLayout sizeFirst = module();
        PostedDate.showSize(sizeFirst, pin);
        PostedDate.show(sizeFirst, pin);
        assertEquals(expected, shown(sizeFirst));
        assertEquals("one line for both", 2, sizeFirst.getChildCount());
    }

    @Test public void itStillShowsWithThePostedDateOff() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        Pin pin = picture();
        pin.createdAt = new Date(OCT_12_2026);
        LinearLayout module = module();
        PostedDate.show(module, pin);
        PostedDate.showSize(module, pin);
        assertEquals(size("736 x 1104", "0.8"), shown(module));
    }

    @Test public void turningItOffLeavesTheDateAlone() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        Settings.SHOW_POSTED_DATE.save(true);
        Pin pin = picture();
        pin.createdAt = new Date(OCT_12_2026);
        LinearLayout module = module();
        PostedDate.show(module, pin);
        PostedDate.showSize(module, pin);
        Settings.SHOW_IMAGE_SIZE.save(false);
        PostedDate.showSize(module, pin);
        assertEquals("Oct 12, 2026", shown(module));
        assertEquals(View.VISIBLE, line(module).getVisibility());
    }

    @Test public void theLineGoesWhenNeitherHasAnythingToShow() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        PostedDate.showSize(module, video());
        assertEquals(View.GONE, line(module).getVisibility());
    }

    @Test public void aVideoOrAPinWithoutSizesAddsNoLine() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        Pin sizeless = new Pin();
        sizeless.images = Collections.singletonMap("736x", image("736x", null, null));
        Pin zero = new Pin();
        zero.images = Collections.singletonMap("736x", image("736x", 0, 0));
        for (Object pin : new Object[] {video(), sizeless, zero, new Pin(), "not a pin", null}) {
            LinearLayout module = module();
            PostedDate.showSize(module, pin);
            assertNull(String.valueOf(pin), line(module));
        }
    }

    @Test public void pausedNothingIsAdded() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertNull(line(module));
    }

    @Test public void widthAndHeightAreTheDefaultAndAskNothing() {
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertEquals(size("736 x 1104", "0.8"), shown(module));
        assertTrue("nothing waits to be asked", asks.isEmpty());
    }

    /** #55: the file size of the copy shown comes from the media host, once per address. */
    @Test public void aFileSizeShowsOnceTheMediaHostAnswers() {
        sizes.put(LARGEST, 245_678L);
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.FILE_SIZE);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertNull("no line until the size is known", line(module));
        FileSizesForTests.runAsks(asks);
        assertEquals("JPEG " + DOT + " 246 kB", shown(module));
        assertEquals(Collections.singletonList(LARGEST), FileSizesForTests.ASKED);
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("file size shown"));

        LinearLayout again = module();
        PostedDate.showSize(again, picture());
        assertEquals("a known size shows right away", "JPEG " + DOT + " 246 kB", shown(again));
        assertTrue("and isn't asked for again", asks.isEmpty());
    }

    @Test public void bothShowTheWidthAndHeightUntilTheFileSizeComes() {
        sizes.put(LARGEST, 2_345_678L);
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        Settings.SHOW_POSTED_DATE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.BOTH);
        Pin pin = picture();
        pin.createdAt = new Date(OCT_12_2026);
        LinearLayout module = module();
        PostedDate.show(module, pin);
        PostedDate.showSize(module, pin);
        assertEquals("Oct 12, 2026 " + DOT + " " + size("736 x 1104", "0.8"), shown(module));
        FileSizesForTests.runAsks(asks);
        assertEquals("Oct 12, 2026 " + DOT + " " + size("736 x 1104", "0.8") + " " + DOT + " 2.3 MB", shown(module));
    }

    @Test public void aLateAnswerForThePinThatWasThereBeforeIsDropped() {
        sizes.put(LARGEST, 1_000_000L);
        sizes.put(OTHER, 500_000L);
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.BOTH);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        PostedDate.showSize(module, otherPicture());
        FileSizesForTests.runAsks(asks);
        assertEquals(size("736 x 1104", "0.8") + " " + DOT + " 500 kB", shown(module));
    }

    @Test public void noAnswerTurningItOffOrAVideoShowsNoFileSize() {
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.BOTH);
        LinearLayout unanswered = module();
        PostedDate.showSize(unanswered, picture());
        FileSizesForTests.runAsks(asks);
        assertEquals("the host gave no size", size("736 x 1104", "0.8"), shown(unanswered));

        sizes.put(OTHER, 4_096L);
        PostedDate.SIZE_SHOWS.save(PostedDate.FILE_SIZE);
        LinearLayout turnedOff = module();
        PostedDate.showSize(turnedOff, otherPicture());
        Settings.SHOW_IMAGE_SIZE.save(false);
        FileSizesForTests.runAsks(asks);
        assertNull("off before the answer came", line(turnedOff));

        Settings.SHOW_IMAGE_SIZE.save(true);
        FileSizesForTests.ASKED.clear();
        PostedDate.showSize(module(), video());
        assertTrue("a video asks nothing", asks.isEmpty() && FileSizesForTests.ASKED.isEmpty());
    }

    @Test public void pausedTheFileSizeIsntAskedFor() {
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.FILE_SIZE);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertNull(line(module));
        assertTrue(asks.isEmpty());
    }

    @Test public void fileSizesReadInDecimalUnits() {
        assertEquals("1 kB", plain(PostedDate.fileSizeText(1)));
        assertEquals("1 kB", plain(PostedDate.fileSizeText(1_499)));
        assertEquals("999 kB", plain(PostedDate.fileSizeText(999_499)));
        assertEquals("1.0 MB", plain(PostedDate.fileSizeText(999_500)));
        assertEquals("12.3 MB", plain(PostedDate.fileSizeText(12_345_678)));
    }

    @Test public void aModuleWithoutTheTitleRowGetsNoLine() {
        Settings.SHOW_IMAGE_SIZE.save(true);
        LinearLayout module = new LinearLayout(pinterest());
        module.addView(new LinearLayout(module.getContext()));
        PostedDate.showSize(module, picture());
        assertNull(line(module));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("image size skipped: module holds no title row"));
    }

    /** A picture pin that came with its original upload as images.orig, as Original-quality images asks for. */
    private static Pin withOriginal() {
        Pin pin = picture();
        @SuppressWarnings("unchecked")
        Map<String, Object> images = (Map<String, Object>) pin.images;
        images.put("orig", image("originals", 3000, 4000));
        return pin;
    }

    private static final String ORIGINAL_URL = "https://i.pinimg.com/originals/aa/bb/cc/aabbcc.jpg";

    /** #67: the size of a supplied original says it's the original, with any of the first three choices. */
    @Test public void aSuppliedOriginalIsMarkedAsTheOriginal() {
        sizes.put(ORIGINAL_URL, 8_123_456L);
        FileSizesForTests.answer(sizes, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        LinearLayout module = module();
        PostedDate.showSize(module, withOriginal());
        assertEquals("Original " + size("3000 x 4000", "12.0"), shown(module));

        PostedDate.SIZE_SHOWS.save(PostedDate.BOTH);
        LinearLayout both = module();
        PostedDate.showSize(both, withOriginal());
        FileSizesForTests.runAsks(asks);
        assertEquals("Original " + size("3000 x 4000", "12.0") + " " + DOT + " 8.1 MB", shown(both));
        assertEquals(Collections.singletonList(ORIGINAL_URL), FileSizesForTests.ASKED);

        PostedDate.SIZE_SHOWS.save("");
        LinearLayout served = module();
        PostedDate.showSize(served, picture());
        assertEquals("a display size isn't marked", size("736 x 1104", "0.8"), shown(served));
    }

    /**
     * #67: the original choice shows the file a download saves, checked from its start: the served
     * copy until the check answers, then the original's width, height, megapixels and file size.
     */
    @Test public void theOriginalChoiceShowsTheFileADownloadSaves() {
        Map<String, app.hushpinterest.extension.pinterest.actions.FileSizes.Checked> files = new HashMap<>();
        files.put(LARGEST, FileSizesForTests.checked(4000, 6000, 8_100_000L, true, "PNG"));
        FileSizesForTests.answerFiles(files, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.ORIGINAL);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        assertEquals("the served copy until the check answers", size("736 x 1104", "0.8"), shown(module));
        FileSizesForTests.runAsks(asks);
        assertEquals("the saved file's own type", "Original " + size("4000 x 6000", "24.0", "PNG") + " " + DOT + " 8.1 MB",
                shown(module));
        assertEquals(1, FileSizesForTests.CHECKED.size());
        assertTrue("no plain file size lookup", FileSizesForTests.ASKED.isEmpty());
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("original size shown"));

        LinearLayout again = module();
        PostedDate.showSize(again, picture());
        assertEquals("a checked file shows right away", "Original " + size("4000 x 6000", "24.0", "PNG") + " " + DOT + " 8.1 MB",
                shown(again));
        assertTrue("and isn't checked again", asks.isEmpty());
    }

    /** #67: with no original on the media host, a download saves the supplied size, so the line isn't marked. */
    @Test public void theOriginalChoiceWithoutAnOriginalShowsTheSavedCopyUnmarked() {
        Map<String, app.hushpinterest.extension.pinterest.actions.FileSizes.Checked> files = new HashMap<>();
        files.put(LARGEST, FileSizesForTests.checked(736, 1104, 98_765L, false, "JPEG"));
        FileSizesForTests.answerFiles(files, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.ORIGINAL);
        LinearLayout module = module();
        PostedDate.showSize(module, picture());
        FileSizesForTests.runAsks(asks);
        assertEquals(size("736 x 1104", "0.8") + " " + DOT + " 99 kB", shown(module));
    }

    /** #67: a check that fails, or that answers after the switch went off or the module took another pin, changes nothing. */
    @Test public void theOriginalChoiceKeepsTheServedCopyWhenTheCheckFailsOrComesLate() {
        Map<String, app.hushpinterest.extension.pinterest.actions.FileSizes.Checked> files = new HashMap<>();
        files.put(OTHER, FileSizesForTests.checked(2000, 3000, 1_000_000L, true, "JPEG"));
        FileSizesForTests.answerFiles(files, asks);
        Settings.SHOW_IMAGE_SIZE.save(true);
        PostedDate.SIZE_SHOWS.save(PostedDate.ORIGINAL);
        LinearLayout failed = module();
        PostedDate.showSize(failed, picture());
        FileSizesForTests.runAsks(asks);
        assertEquals("no answer for this pin", size("736 x 1104", "0.8"), shown(failed));

        LinearLayout moved = module();
        PostedDate.showSize(moved, otherPicture());
        PostedDate.showSize(moved, video());
        FileSizesForTests.runAsks(asks);
        assertEquals("the module holds a video now", View.GONE, line(moved).getVisibility());

        FileSizesForTests.answerFiles(files, asks);
        LinearLayout off = module();
        PostedDate.showSize(off, otherPicture());
        Settings.SHOW_IMAGE_SIZE.save(false);
        FileSizesForTests.runAsks(asks);
        assertEquals(size("736 x 1104", "0.8"), shown(off));
    }
}
