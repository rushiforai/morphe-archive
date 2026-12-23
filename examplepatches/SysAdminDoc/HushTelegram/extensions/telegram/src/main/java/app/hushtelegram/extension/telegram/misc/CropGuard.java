/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram's photo editor applies a crop by drawing the photo it shows into a new, cropped copy.
 * When that photo isn't loaded, or drawing the copy fails, Telegram gives up on the crop without a
 * word: Done closes the crop view and Send goes on, so the photo goes out whole, cropped-out part
 * included. With the switch on, either failure stops the crop where it is instead. Done and Send
 * leave the editor open and say to try again, and the next tap runs the crop from the start.
 * Videos are cropped as they're sent, so they're left as they are. A live photo's still is a
 * cropped copy like a photo's, so a copy that fails holds it too, and so does a still that can't
 * be read from its file.
 *
 * <p>A held photo reads as uncropped, in the view when the editor is cancelled next as well as when
 * it's sent. Its drawing and filter live only in the edited copy Telegram deletes before it draws
 * the new one, so that copy is set aside first and given back when the crop fails. A copy an
 * earlier crop had cut is drawn again whole.
 */
public final class CropGuard {
    private CropGuard() {}

    // Set by a failed crop and read right after it, both on the main thread.
    private static boolean failed;

    // Set from the start of a crop's apply, main thread like the rest.
    private static boolean cropping;
    private static Aside aside;

    /** The longest side of a photo's thumbnail, as Telegram makes it. */
    private static final int THUMB_SIDE = 512;

    /** The photo's earlier edited copy and its thumbnail, with what it takes to draw them again. */
    private static final class Aside {
        final String image;
        final String thumb;
        final Bitmap photo;
        final int[] turn;

        Aside(String image, String thumb, Bitmap photo, int[] turn) {
            this.image = image;
            this.thumb = thumb;
            this.photo = photo;
            this.turn = turn;
        }
    }

    /** Called as Telegram starts applying an edit, so an older failure isn't read as this one's. */
    public static void begin() {
        HookStatus.invoked(FamilyNames.CROP_GUARD);
        failed = false;
        cropping = false;
        dropAside();
    }

    /** Called as the edit turns out to be a crop. A drawing or a filter goes through the same method. */
    public static void cropping() {
        cropping = on();
    }

    /**
     * Called for a still right before Telegram deletes its earlier edited copy and thumbnail to make
     * room for the cropped ones. Takes both off the photo, so there's nothing for it to delete.
     *
     * @param edit  the photo's edit state
     * @param photo the whole photo, filter included, that the crop is drawn from
     * @param turn  how far the photo is turned and whether it's flipped, or null when it's upright
     */
    public static void setAside(Object edit, Bitmap photo, int[] turn) {
        if (!cropping || edit == null) return;
        try {
            Field image = HostNames.field(edit.getClass(), "imagePath");
            Field thumb = HostNames.field(edit.getClass(), "thumbPath");
            Aside kept = new Aside((String) image.get(edit), (String) thumb.get(edit), photo, turn);
            image.set(edit, null);
            thumb.set(edit, null);
            aside = kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CROP_GUARD, "set aside", failure);
        }
    }

    /**
     * Called as a failed crop is taken back off the photo, while it still says whether an earlier
     * crop had gone through. An edited copy that was never cropped goes back on as it was. One that
     * was is drawn again whole when it holds a drawing or a filter, and deleted when it doesn't,
     * since the photo itself is then what's sent.
     *
     * @param edit the photo's edit state
     */
    public static void keepEdits(Object edit) {
        Aside kept = aside;
        aside = null;
        if (edit == null) return;
        try {
            Class<?> type = edit.getClass();
            Field imageField = HostNames.field(type, "imagePath");
            Field thumbField = HostNames.field(type, "thumbPath");
            // A still that couldn't be read fails before Telegram gets to the copy, so it's still on the photo.
            String image = kept != null ? kept.image : (String) imageField.get(edit);
            String thumb = kept != null ? kept.thumb : (String) thumbField.get(edit);
            if (HostNames.field(type, "isCropped").getBoolean(edit)) {
                boolean drawn = HostNames.field(type, "paintPath").get(edit) != null;
                boolean edited = drawn || HostNames.field(type, "filterPath").get(edit) != null;
                String[] whole = {null, null};
                if (edited) whole = whole(kept, drawn, (String) HostNames.field(type, "fullPaintPath").get(edit));
                if (whole != null) {
                    dropCopy(image);
                    dropCopy(thumb);
                    image = whole[0];
                    thumb = whole[1];
                } else {
                    // The edits only exist in the cropped copy now, so that's the one that stays.
                    HookStatus.counted(FamilyNames.CROP_GUARD, "whole copy not made");
                }
            }
            imageField.set(edit, image);
            thumbField.set(edit, thumb);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CROP_GUARD, "keep edits", failure);
        }
    }

    /**
     * Called as a failed crop is taken back, so the crop button stops saying the photo is cropped.
     *
     * @param button the editor's crop button
     */
    public static void untint(ImageView button) {
        if (button != null) button.clearColorFilter();
    }

    /**
     * The edited copy and its thumbnail drawn again without a crop, or null when they can't be.
     *
     * @param drawn   whether the photo has a drawing, which has to come along
     * @param drawing the file of the drawing over the whole photo
     */
    private static String[] whole(Aside kept, boolean drawn, String drawing) {
        if (kept == null || kept.image == null || kept.photo == null || kept.photo.isRecycled()) return null;
        File folder = new File(kept.image).getParentFile();
        // A crop mostly fails for want of memory, so a smaller copy comes after a full one that didn't fit.
        for (int shrink = 1; shrink <= 4; shrink *= 2) {
            Bitmap over = null;
            Bitmap whole = null;
            Bitmap small = null;
            try {
                if (drawn) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = shrink;
                    over = drawing == null ? null : BitmapFactory.decodeFile(drawing, options);
                    if (over == null) return null;
                }
                whole = draw(kept.photo, kept.turn, over, shrink);
                float fit = Math.min(1f, THUMB_SIDE / (float) Math.max(whole.getWidth(), whole.getHeight()));
                small = Bitmap.createScaledBitmap(whole, Math.max(1, Math.round(whole.getWidth() * fit)),
                        Math.max(1, Math.round(whole.getHeight() * fit)), true);
                boolean clear = kept.photo.hasAlpha();
                String image = save(whole, folder, clear, 87);
                String thumb = image == null ? null : save(small, folder, clear, 83);
                if (thumb != null) return new String[]{image, thumb};
                dropCopy(image);
                return null;
            } catch (OutOfMemoryError tight) {
                HookStatus.counted(FamilyNames.CROP_GUARD, "whole copy too large");
            } finally {
                if (over != null) over.recycle();
                if (small != null && small != whole) small.recycle();
                if (whole != null) whole.recycle();
            }
        }
        return null;
    }

    /** The whole photo set upright the way Telegram's crop does it, with the drawing over all of it. */
    private static Bitmap draw(Bitmap photo, int[] turn, Bitmap over, int shrink) {
        int degrees = turn == null || turn.length == 0 ? 0 : turn[0];
        int flip = turn == null || turn.length < 2 ? 0 : turn[1];
        boolean sideways = degrees % 180 != 0;
        int width = Math.max(1, (sideways ? photo.getHeight() : photo.getWidth()) / shrink);
        int height = Math.max(1, (sideways ? photo.getWidth() : photo.getHeight()) / shrink);
        Bitmap whole = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Matrix place = new Matrix();
        place.postTranslate(-photo.getWidth() / 2f, -photo.getHeight() / 2f);
        if (flip == 1) place.postScale(-1, 1);
        else if (flip == 2) place.postScale(1, -1);
        place.postRotate(degrees);
        place.postScale(1f / shrink, 1f / shrink);
        place.postTranslate(width / 2f, height / 2f);
        Canvas canvas = new Canvas(whole);
        Paint smooth = new Paint(Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(photo, place, smooth);
        if (over != null) canvas.drawBitmap(over, null, new Rect(0, 0, width, height), smooth);
        return whole;
    }

    /** Saves {@code copy} next to the one it replaces, under a new name since Telegram remembers pictures by it. */
    private static String save(Bitmap copy, File folder, boolean clear, int quality) {
        File file = null;
        try {
            file = File.createTempFile("crop", "_temp.jpg", folder);
            boolean saved;
            try (FileOutputStream out = new FileOutputStream(file)) {
                saved = copy.compress(clear ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG, quality, out);
            }
            if (saved) return file.getPath();
        } catch (IOException failure) {
            HookStatus.counted(FamilyNames.CROP_GUARD, "whole copy not saved");
        }
        if (file != null) dropCopy(file.getPath());
        return null;
    }

    /** Deletes what was set aside once it's no longer needed, the way Telegram meant to. */
    private static void dropAside() {
        Aside kept = aside;
        aside = null;
        if (kept == null) return;
        dropCopy(kept.image);
        dropCopy(kept.thumb);
    }

    /**
     * Asked before a photo's crop is applied.
     *
     * @param photo the photo the editor shows, or null when it isn't loaded
     * @return true to stop the crop, leaving the photo and its edits as they were
     */
    public static boolean missing(Bitmap photo) {
        if (photo != null && !photo.isRecycled()) return false;
        return fail("photo not loaded");
    }

    /**
     * Asked once the cropped copy of a photo is drawn.
     *
     * @param cropped the copy, or null when Telegram couldn't draw it
     * @return true to stop the crop before the copy is used and take the crop back off the photo
     */
    public static boolean notMade(Bitmap cropped) {
        if (cropped == null && fail("cropped copy not made")) return true;
        dropAside();
        return false;
    }

    /**
     * Asked as a live photo's still is read from its file, which happens after Telegram has set the
     * new crop on the photo.
     *
     * @param still the still, or null when the file couldn't be read
     * @return true to stop the crop there and take it back off the photo
     */
    public static boolean stillUnread(Bitmap still) {
        if (still != null) return false;
        return fail("still not read");
    }

    /**
     * Called as a failed crop is taken back off the photo, for the drawing Telegram cropped for it.
     * The photo no longer points at it, so it's deleted here instead of left in the cache.
     *
     * @param path the file, or null when the photo has none
     */
    public static void dropCopy(String path) {
        if (path == null) return;
        try {
            File file = new File(path);
            if (!file.delete() && file.exists()) HookStatus.counted(FamilyNames.CROP_GUARD, "file not deleted");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CROP_GUARD, "file", failure);
        }
    }

    /**
     * Asked by Done and Send right after the edit is applied.
     *
     * @return true when the crop failed, so they keep the editor open
     */
    public static boolean held() {
        // A photo Telegram found no crop to draw for never got as far as a copy.
        dropAside();
        if (!failed) return false;
        failed = false;
        try {
            Utils.showToastShort(L10n.t("Couldn't crop the photo. Try again."));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CROP_GUARD, "toast", failure);
        }
        return true;
    }

    private static boolean fail(String why) {
        if (!on()) return false;
        failed = true;
        HookStatus.counted(FamilyNames.CROP_GUARD, why);
        return true;
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.CROP_GUARD.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.CROP_GUARD, "switch", failure);
            return false;
        }
    }
}
