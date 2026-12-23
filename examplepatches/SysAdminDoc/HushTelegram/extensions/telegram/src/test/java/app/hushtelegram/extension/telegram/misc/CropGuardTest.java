/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CropGuardTest {
    private static final String TRY_AGAIN = "Couldn't crop the photo. Try again.";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder files = new TemporaryFolder();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.CROP_GUARD);
        Settings.CROP_GUARD.resetToDefault();
        CropGuard.begin();
        HookStatus.clear();
        ShadowToast.reset();
    }

    @Test public void onByDefaultAMissingPhotoHoldsTheEditorOnce() {
        assertTrue(Settings.CROP_GUARD.get());
        CropGuard.begin();
        assertTrue(CropGuard.missing(null));
        assertTrue(CropGuard.held());
        ShadowLooper.idleMainLooper();
        assertEquals(TRY_AGAIN, ShadowToast.getTextOfLatestToast());
        // Done or Send tapped again runs the crop again; nothing failed this time.
        CropGuard.begin();
        assertFalse(CropGuard.held());
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.CROP_GUARD));
    }

    @Test public void aLoadedPhotoAndAMadeCopyLetTheCropThrough() {
        Bitmap photo = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
        CropGuard.begin();
        assertFalse(CropGuard.missing(photo));
        assertFalse(CropGuard.notMade(photo));
        assertFalse(CropGuard.held());
        ShadowLooper.idleMainLooper();
        assertNull(ShadowToast.getTextOfLatestToast());
        // Diagnostics show the hook ran even though nothing failed.
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.CROP_GUARD));
    }

    @Test public void aRecycledPhotoOrNoCopyHoldsTheEditor() {
        Bitmap photo = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
        photo.recycle();
        CropGuard.begin();
        assertTrue(CropGuard.missing(photo));
        assertTrue(CropGuard.held());

        CropGuard.begin();
        assertTrue(CropGuard.notMade(null));
        assertTrue(CropGuard.held());
        assertFalse("held once per failure", CropGuard.held());
    }

    @Test public void aLivePhotoStillThatWasntReadHoldsTheEditor() {
        CropGuard.begin();
        assertFalse(CropGuard.stillUnread(Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)));
        assertFalse(CropGuard.held());

        CropGuard.begin();
        assertTrue(CropGuard.stillUnread(null));
        assertTrue(CropGuard.held());
        assertTrue(String.join("\n", HookStatus.report()).contains("still not read"));
    }

    @Test public void aFailureNobodyReadIsGoneWhenTheNextEditStarts() {
        // A crop applied from somewhere other than Done or Send fails, and nothing reads it there.
        assertTrue(CropGuard.notMade(null));
        CropGuard.begin();
        assertFalse(CropGuard.held());
    }

    @Test public void aHeldCropDeletesItsCroppedDrawing() throws Exception {
        File drawing = File.createTempFile("crop", "_temp.jpg");
        CropGuard.dropCopy(drawing.getPath());
        assertFalse(drawing.exists());
        // No drawing, or one already gone, is nothing to do.
        CropGuard.dropCopy(null);
        CropGuard.dropCopy(drawing.getPath());
        assertTrue(HookStatus.missing(FamilyNames.CROP_GUARD).isEmpty());
        assertFalse(String.join("\n", HookStatus.report()).contains("file not deleted"));

        // A file that stays (here a folder with something in it) is counted.
        File folder = Files.createTempDirectory("crop").toFile();
        File inside = new File(folder, "kept");
        assertTrue(inside.createNewFile());
        CropGuard.dropCopy(folder.getPath());
        assertTrue(folder.exists());
        assertTrue(String.join("\n", HookStatus.report()).contains("file not deleted"));
        assertTrue(inside.delete());
        assertTrue(folder.delete());
    }

    /** The fields of Telegram's edit state the guard reads and gives back. */
    public static class Edit {
        public String imagePath;
        public String thumbPath;
        public String paintPath;
        public String fullPaintPath;
        public String filterPath;
        public boolean isCropped;
    }

    private Edit edited(String... marks) throws Exception {
        Edit edit = new Edit();
        edit.imagePath = picture("image", Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888));
        edit.thumbPath = picture("thumb", Bitmap.createBitmap(2, 1, Bitmap.Config.ARGB_8888));
        for (String mark : marks) {
            if (mark.equals("cropped")) edit.isCropped = true;
            if (mark.equals("filtered")) edit.filterPath = "filter.jpg";
            if (mark.equals("drawn")) {
                Bitmap drawing = Bitmap.createBitmap(4, 8, Bitmap.Config.ARGB_8888);
                for (int x = 0; x < 4; x++) for (int y = 6; y < 8; y++) drawing.setPixel(x, y, Color.GREEN);
                edit.paintPath = edit.fullPaintPath = picture("drawing", drawing);
            }
        }
        return edit;
    }

    private String picture(String name, Bitmap picture) throws Exception {
        File file = files.newFile(name + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            assertTrue(picture.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        return file.getPath();
    }

    /** A photo stored on its side: 8 by 4 pixels, its left half red and the rest blue. */
    private static Bitmap sideways() {
        Bitmap photo = Bitmap.createBitmap(8, 4, Bitmap.Config.ARGB_8888);
        for (int x = 0; x < 8; x++) for (int y = 0; y < 4; y++) photo.setPixel(x, y, x < 4 ? Color.RED : Color.BLUE);
        return photo;
    }

    /** What Telegram's apply does to a photo's earlier copy when the crop is drawn from {@code photo}. */
    private static void crop(Edit edit, Bitmap photo, int[] turn) {
        CropGuard.begin();
        CropGuard.cropping();
        CropGuard.setAside(edit, photo, turn);
        for (String path : new String[]{edit.imagePath, edit.thumbPath}) if (path != null) assertTrue(new File(path).delete());
        edit.imagePath = null;
        edit.thumbPath = null;
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void aHeldCropGivesAnUncroppedPhotoItsEditsBack() throws Exception {
        Edit edit = edited("drawn", "filtered");
        String image = edit.imagePath, thumb = edit.thumbPath;
        crop(edit, sideways(), null);
        assertTrue(CropGuard.notMade(null));
        CropGuard.keepEdits(edit);
        assertEquals(image, edit.imagePath);
        assertEquals(thumb, edit.thumbPath);
        assertTrue(CropGuard.held());
        CropGuard.begin();
        assertTrue("the next apply leaves it alone", new File(image).exists() && new File(thumb).exists());
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void aHeldCropDrawsTheEditsOfACroppedPhotoAgainWhole() throws Exception {
        Edit edit = edited("cropped", "drawn");
        String image = edit.imagePath, thumb = edit.thumbPath;
        crop(edit, sideways(), new int[]{90, 0});
        assertTrue(CropGuard.notMade(null));
        CropGuard.keepEdits(edit);
        assertFalse(new File(image).exists());
        assertFalse(new File(thumb).exists());
        assertNotEquals(image, edit.imagePath);
        Bitmap whole = BitmapFactory.decodeFile(edit.imagePath);
        assertEquals("upright", 4, whole.getWidth());
        assertEquals(8, whole.getHeight());
        assertEquals("the photo's left is its top now", Color.RED, whole.getPixel(1, 1));
        assertEquals(Color.BLUE, whole.getPixel(1, 5));
        assertEquals("the drawing lies over it", Color.GREEN, whole.getPixel(1, 7));
        assertNotNull(BitmapFactory.decodeFile(edit.thumbPath));
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void aHeldCropOfACroppedPhotoWithNoEditsLeavesThePhotoItself() throws Exception {
        Edit edit = edited("cropped");
        String image = edit.imagePath, thumb = edit.thumbPath;
        crop(edit, sideways(), null);
        assertTrue(CropGuard.notMade(null));
        CropGuard.keepEdits(edit);
        assertNull(edit.imagePath);
        assertNull(edit.thumbPath);
        assertFalse(new File(image).exists());
        assertFalse(new File(thumb).exists());
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void editsThatCantBeDrawnAgainStayInTheCroppedCopy() throws Exception {
        // The drawing's file is gone, so a whole copy would lose it.
        Edit edit = edited("cropped", "drawn");
        assertTrue(new File(edit.fullPaintPath).delete());
        String image = edit.imagePath, thumb = edit.thumbPath;
        crop(edit, sideways(), null);
        assertTrue(CropGuard.notMade(null));
        CropGuard.keepEdits(edit);
        assertEquals(image, edit.imagePath);
        assertEquals(thumb, edit.thumbPath);
        assertTrue(String.join("\n", HookStatus.report()).contains("whole copy not made"));

        // A live photo's still that can't be read has nothing to draw from either, and stops before the copy is touched.
        CropGuard.begin();
        CropGuard.cropping();
        assertTrue(CropGuard.stillUnread(null));
        CropGuard.keepEdits(edit);
        assertEquals(image, edit.imagePath);
        assertTrue(new File(image).exists() && new File(thumb).exists());
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void aCropThatGoesThroughDeletesTheEarlierCopy() throws Exception {
        Edit edit = edited("drawn");
        String image = edit.imagePath, thumb = edit.thumbPath;
        crop(edit, sideways(), null);
        assertTrue(new File(image).exists());
        assertFalse(CropGuard.notMade(sideways()));
        assertFalse(new File(image).exists());
        assertFalse(new File(thumb).exists());
        assertNull(edit.imagePath);

        // A photo with no crop left to draw never asks about a copy; Done and Send ask right after.
        edit = edited("filtered");
        image = edit.imagePath;
        crop(edit, sideways(), null);
        assertFalse(CropGuard.held());
        assertFalse(new File(image).exists());
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void onlyACropWithTheSwitchOnTouchesTheEarlierCopy() throws Exception {
        Edit edit = edited("drawn");
        String image = edit.imagePath;
        // A drawing or a filter is applied through the same method, and Telegram deletes the copy itself.
        CropGuard.begin();
        CropGuard.setAside(edit, sideways(), null);
        assertEquals(image, edit.imagePath);

        Settings.CROP_GUARD.save(false);
        CropGuard.cropping();
        CropGuard.setAside(edit, sideways(), null);
        assertEquals(image, edit.imagePath);
        Settings.CROP_GUARD.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        CropGuard.cropping();
        CropGuard.setAside(edit, sideways(), null);
        assertEquals(image, edit.imagePath);
        assertTrue(new File(image).exists());
    }

    @Test public void theCropButtonLosesItsTint() {
        ImageView button = new ImageView(RuntimeEnvironment.getApplication());
        button.setColorFilter(Color.BLUE);
        CropGuard.untint(button);
        assertNull(button.getColorFilter());
        CropGuard.untint(null);
    }

    @Test public void offPausedOrUnreadableTelegramGoesOnAsBefore() {
        Settings.CROP_GUARD.save(false);
        assertFalse(CropGuard.missing(null));
        assertFalse(CropGuard.notMade(null));
        assertFalse(CropGuard.stillUnread(null));
        assertFalse(CropGuard.held());

        Settings.CROP_GUARD.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), CropGuard.missing(null));
            assertFalse(reason.name(), CropGuard.notMade(null));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertFalse(CropGuard.notMade(null)));
        SettingReadsForTests.breakReads(Settings.CROP_GUARD);
        assertFalse(CropGuard.missing(null));
        assertFalse(CropGuard.held());
        assertFalse(HookStatus.missing(FamilyNames.CROP_GUARD).isEmpty());
    }

    @Test public void theToastFitsTwoLinesInEveryLanguage() {
        assertFitsATwoLineToast("en", TRY_AGAIN);
        for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr"}) {
            String row = L10nTablesForTests.of(language).get(TRY_AGAIN);
            assertNotNull(language, row);
            assertFitsATwoLineToast(language, row);
        }
    }

    /** A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters. */
    private static void assertFitsATwoLineToast(String language, String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }
}
