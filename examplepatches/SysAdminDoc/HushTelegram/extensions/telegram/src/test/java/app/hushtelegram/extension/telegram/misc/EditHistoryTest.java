/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Environment;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class EditHistoryTest {
    private static final EditMedia.Worker REAL_WORKER = EditMedia.worker;
    private static final long SELF = 99;
    private static final long CHAT = 5;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> screen;

    @Before public void aScreen() {
        restore();
        EditMedia.worker = work -> {
            work.run();
            return true;
        };
        Settings.KEEP_EDIT_HISTORY.save(true);
        screen = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void restore() {
        if (screen != null) screen.close();
        screen = null;
        KeepEdits.clear();
        KeepEdits.forgetAllForTests();
        EditMedia.worker = REAL_WORKER;
        Settings.KEEP_EDIT_HISTORY.resetToDefault();
        ShadowDialog.reset();
        HookStatus.clear();
    }

    /** Keeps [text] with a photo of its own as what the edit at [when] replaced. */
    private static EditMedia.Kept keepPhoto(int id, String text, int when) throws IOException {
        EditMedia.Kept kept = new EditMedia.Kept(EditMedia.PHOTO, SELF + "_" + CHAT + "_" + id + "_" + when + "_p1.jpg", "image/jpeg", "");
        assertTrue(KeepEdits.keep(SELF, CHAT, id, new KeepEdits.Version(text, when, kept)));
        assertTrue(EditMedia.folder().isDirectory() || EditMedia.folder().mkdirs());
        try (FileOutputStream out = new FileOutputStream(new File(EditMedia.folder(), kept.file))) {
            assertTrue(Bitmap.createBitmap(8, 6, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, out));
        }
        return kept;
    }

    private static List<View> views(View root) {
        List<View> out = new ArrayList<>();
        out.add(root);
        if (root instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) root).getChildCount(); i++) out.addAll(views(((ViewGroup) root).getChildAt(i)));
        }
        return out;
    }

    private static List<String> texts(Dialog dialog) {
        List<String> out = new ArrayList<>();
        for (View view : views(dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && ((TextView) view).length() > 0) out.add(String.valueOf(((TextView) view).getText()));
        }
        return out;
    }

    private static View named(Dialog dialog, String text) {
        for (View view : views(dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) return view;
        }
        throw new AssertionError(text + " isn't in " + texts(dialog));
    }

    private Dialog open(int... ids) {
        List<long[]> messages = new ArrayList<>();
        for (int id : ids) messages.add(new long[] {SELF, CHAT, id});
        EditHistory.open(screen.get(), messages);
        shadowOf(Looper.getMainLooper()).idle();
        return ShadowDialog.getLatestDialog();
    }

    @Test public void everyVersionShowsOldestFirstWithItsPhoto() throws Exception {
        KeepEdits.remember(SELF, CHAT, 7, "first", 1_790_000_100);
        keepPhoto(7, "with a photo", 1_790_000_300);
        KeepEdits.remember(SELF, CHAT, 8, "its album mate", 1_790_000_200);
        Dialog dialog = open(7, 8);
        List<String> shown = texts(dialog);
        assertEquals("Edit history", shown.get(0));
        assertTrue(shown.toString(), shown.indexOf("first") > 0 && shown.indexOf("first") < shown.indexOf("its album mate")
                && shown.indexOf("its album mate") < shown.indexOf("with a photo"));
        assertTrue("an earlier text can be selected", ((TextView) named(dialog, "first")).isTextSelectable());
        ImageView preview = null;
        for (View view : views(dialog.getWindow().getDecorView())) {
            if (view instanceof ImageView && "Photo".contentEquals(String.valueOf(view.getContentDescription()))) preview = (ImageView) view;
        }
        assertNotNull(preview);
        assertNotNull("the photo is drawn", preview.getDrawable());

        // A tap opens it over the whole screen, inside the app, and another closes it.
        preview.performClick();
        shadowOf(Looper.getMainLooper()).idle();
        Dialog whole = ShadowDialog.getLatestDialog();
        assertNotSame(dialog, whole);
        assertNull("no other app is asked", shadowOf(screen.get()).getNextStartedActivity());
        views(whole.getWindow().getDecorView()).stream().filter(view -> view instanceof ImageView).findFirst().get().performClick();
        assertFalse(whole.isShowing());
        assertTrue(dialog.isShowing());
    }

    @Test public void saveCopiesThePhotoToDownloads() throws Exception {
        EditMedia.Kept kept = keepPhoto(7, "", 1_790_000_300);
        Dialog dialog = open(7);
        named(dialog, "Save").performClick();
        shadowOf(Looper.getMainLooper()).idle();
        File saved = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Telegram/photo_1790000300.jpg");
        assertArrayEquals(Files.readAllBytes(kept.onPhone().toPath()), Files.readAllBytes(saved.toPath()));
        assertTrue(saved.delete());
    }

    /** A copy that never arrived or was cleared for space is named, with nothing to tap. */
    @Test public void mediaWithNoCopySaysSo() {
        assertTrue(KeepEdits.keep(SELF, CHAT, 7, new KeepEdits.Version("", 100,
                new EditMedia.Kept(EditMedia.VIDEO, "99_5_7_100_d1.mp4", "video/mp4", ""))));
        List<String> shown = texts(open(7));
        assertTrue(shown.toString(), shown.contains("Video (no copy on this phone)"));
        assertFalse(shown.contains("Save"));
        assertTrue(texts(open(8)).contains("There's no edit history to show."));
    }

    @Test public void aCopyKeepsTheNameItWasSentUnder() {
        EditMedia.Kept bill = new EditMedia.Kept(EditMedia.FILE, "99_5_7_100_d1.pdf", "application/pdf", "bills/june.pdf");
        assertEquals("bills_june.pdf", EditHistory.name(bill, 100));
        assertEquals("video_100.mp4", EditHistory.name(new EditMedia.Kept(EditMedia.VIDEO, "99_5_7_100_d1.mp4", "video/mp4", ""), 100));
        List<String> parts = Arrays.asList(EditMedia.Kept.of(bill.saved()).name, EditMedia.Kept.of(bill.saved()).mime);
        assertEquals(Arrays.asList("bills/june.pdf", "application/pdf"), parts);
        assertThrows(IllegalArgumentException.class, () -> EditMedia.Kept.of("photo"));
    }
}
