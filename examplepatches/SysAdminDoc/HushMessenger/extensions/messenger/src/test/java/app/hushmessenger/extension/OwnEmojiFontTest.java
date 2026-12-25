package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Arrays;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/**
 * D#255: an emoji font picked from the phone, checked to be a font with emoji of its own, copied into HushMessenger and
 * drawn wherever Use system emoji swaps Messenger's emoji font.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OwnEmojiFontTest {
    /** The color emoji font Robolectric's native runtime ships, the same set many phones draw with. */
    static final String EMOJI_FONT = "fonts/NotoColorEmoji.ttf";

    @Rule public final TemporaryFolder folder = new TemporaryFolder();
    private Context context;

    @Before public void reset() throws Exception {
        // Paint loads the native graphics runtime; Typeface's static setup fails if it comes first.
        new Paint();
        FontFile.testFolder = folder.newFolder();
        OwnFont.fileCheck = OwnFontTest::loadsCopy;
        context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences("hushmessenger", Context.MODE_PRIVATE).edit().clear().commit();
        Settings.initialize(context);
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        forgetEmoji();
    }

    @After public void restore() throws Exception {
        CustomFontSettingsTest.settle();
        forgetEmoji();
        Settings.preferences.edit().clear().commit();
        FontFile.testFolder = null;
        OwnFont.fileCheck = OwnFont::loads;
    }

    private static void forgetEmoji() {
        Settings.systemEmoji = null;
        Settings.systemEmojiMissing = false;
        Settings.systemEmojiSource = null;
        Settings.systemEmojiShaped = null;
        Settings.messengerEmojiFile = null;
        Settings.mergedEmojiFile = null;
        Settings.mergedEmoji = null;
        Settings.mergeTries = 0;
        Settings.likeWithoutFont = false;
        Settings.lastEmojiLog = null;
        if (Settings.preferences != null) Settings.preferences.edit().remove(Settings.EMOJI_FONT_PATH).commit();
        Settings.hookErrors.remove("use_system_emoji");
    }

    private File write(String name, byte[] bytes) throws Exception {
        File file = new File(folder.getRoot(), name);
        Files.write(file.toPath(), bytes);
        return file;
    }

    private static byte[] likeOnly() throws Exception {
        try (InputStream in = OwnEmojiFontTest.class.getResourceAsStream("/messenger-emoji/like-only.ttf")) {
            assertNotNull(in);
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) bytes.write(buffer, 0, count);
            return bytes.toByteArray();
        }
    }

    /** Picks [bytes] the way the row does: a checked copy into the emoji font's own file, then its name. */
    private File pick(byte[] bytes, String name) throws Exception {
        File copy = OwnEmojiFont.file(context);
        FontFile.copy(new ByteArrayInputStream(bytes), copy, OwnEmojiFont.check(null), FontFile.FILE_ONLY, OwnEmojiFont.MAX_BYTES);
        Settings.preferences.edit().putString(OwnEmojiFont.NAME_KEY, name).commit();
        return copy;
    }

    /** The font file Android draws a smiley from with [face]. */
    private static String drawnFrom(Typeface face) {
        Paint paint = new Paint();
        paint.setTypeface(face);
        String probe = Settings.EMOJI_PROBE;
        return android.graphics.text.TextRunShaper.shapeTextRun(probe, 0, probe.length(), 0, probe.length(), 0f, 0f, false, paint)
            .getFont(0).getFile().getAbsolutePath();
    }

    @Test public void onlyAFontWithEmojiOfItsOwnPassesTheCheck() throws Exception {
        File noto = write("NotoColorEmoji.ttf", FontFileTest.font(EMOJI_FONT));
        assertTrue(FontFile.hasEmoji(noto));
        assertTrue(OwnEmojiFont.check(null).loads(noto));

        // Rubik loads in Android, but it's a text font.
        File rubik = write("Rubik-Regular.ttf", FontFileTest.font(FontFileTest.STATIC_FONT));
        assertTrue(OwnFont.fileCheck.loads(rubik));
        assertFalse(FontFile.hasEmoji(rubik));
        boolean[] noEmoji = new boolean[1];
        assertFalse(OwnEmojiFont.check(noEmoji).loads(rubik));
        assertTrue("says why, so the row can too", noEmoji[0]);

        // Messenger's own font holds only its private Like, which isn't an emoji set either.
        assertFalse(FontFile.hasEmoji(write("like-only.ttf", likeOnly())));
        // A file cut off before its tables, one that isn't a font and one that isn't there.
        assertFalse(FontFile.hasEmoji(write("cut.ttf", Arrays.copyOf(FontFileTest.font(EMOJI_FONT), 64))));
        assertFalse(FontFile.hasEmoji(write("photo.png", new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0})));
        assertFalse(FontFile.hasEmoji(new File(folder.getRoot(), "missing.ttf")));
        // Starts like a TrueType font but nothing after the tag is real, so it neither loads nor maps anything.
        byte[] broken = new byte[4096];
        broken[1] = 1;
        File junk = write("junk.ttf", broken);
        assertFalse(FontFile.hasEmoji(junk));
        noEmoji[0] = false;
        assertFalse(OwnEmojiFont.check(noEmoji).loads(junk));
        assertFalse("a file that won't load is turned down for that, not for its emoji", noEmoji[0]);
    }

    @Test public void aFileOverTheEmojiLimitIsTurnedDownWhileUseYourOwnFontKeepsItsOwn() throws Exception {
        assertTrue("a color emoji font runs far past a text font's limit", OwnEmojiFont.MAX_BYTES > FontFile.MAX_BYTES);
        byte[] noto = FontFileTest.font(EMOJI_FONT);
        File target = new File(FontFile.testFolder, "small-limit");
        try {
            FontFile.copy(new ByteArrayInputStream(noto), target, file -> true, FontFile.FILE_ONLY, noto.length - 1);
            fail("a file one byte over the limit");
        } catch (FontFile.Refused refused) {
            assertEquals(FontFile.Refusal.TOO_LARGE, refused.reason);
        }
        assertFalse(target.exists());
        FontFile.copy(new ByteArrayInputStream(noto), target, file -> true, FontFile.FILE_ONLY, noto.length);
        assertEquals(noto.length, target.length());
    }

    @Test public void aPickedEmojiFontIsWhatUseSystemEmojiDrawsWith() throws Exception {
        File copy = pick(FontFileTest.font(EMOJI_FONT), "AppleColorEmoji.ttf");
        assertEquals(copy, OwnEmojiFont.picked(context));
        assertNotEquals("its own file, never Use your own font's", FontFile.file(context), copy);

        // Off: Messenger's typeface comes back untouched, picked font or not.
        Typeface messenger = Typeface.DEFAULT;
        Settings.preferences.edit().putBoolean("use_system_emoji", false).commit();
        assertSame(messenger, Settings.systemEmojiTypeface(messenger));

        Settings.preferences.edit().putBoolean("use_system_emoji", true).commit();
        Typeface own = Settings.systemEmojiTypeface();
        assertNotNull(own);
        assertEquals(copy.getPath(), Settings.systemEmojiSource);
        assertEquals("Android draws a smiley from the copy", copy.getAbsolutePath(), drawnFrom(own));
        assertNull(Settings.hookErrors.get("use_system_emoji"));

        // Messenger's font still sits behind it, so its own Like keeps drawing.
        File messengerFont = write("FacebookEmoji.ttf", likeOnly());
        Settings.messengerEmojiFont(messengerFont);
        Typeface merged = Settings.systemEmojiTypeface(messenger);
        assertNotSame(own, merged);
        assertEquals(copy.getAbsolutePath(), drawnFrom(merged));
        Paint paint = new Paint();
        paint.setTypeface(merged);
        assertTrue(paint.hasGlyph(new String(Character.toChars(0xF0000))));
        assertTrue("a report's logcat names the file", ShadowLog.getLogsForTag("HushMessenger").stream()
            .anyMatch(log -> log.msg.startsWith("use_system_emoji: your own emoji font") && log.msg.contains(copy.getPath())));
        assertNull(Settings.hookErrors.get("use_system_emoji"));
    }

    /** #349: an emoji sent on its own is drawn big, and Messenger then swaps in its own picture of it from this address. */
    @Test public void aBigEmojiStaysInYourEmojiFontWhileUseSystemEmojiIsOn() throws Exception {
        String meta = "emoji/1f602/128";
        Settings.preferences.edit().putBoolean("use_system_emoji", true).commit();
        assertNull("no picture of Meta's goes over the emoji drawn in your font", Settings.remoteEmojiPicture(meta));
        assertNull(Settings.remoteEmojiPicture(null));

        // Off, Pause and a font that didn't load hand Messenger its picture back.
        Settings.preferences.edit().putBoolean("use_system_emoji", false).commit();
        assertEquals(meta, Settings.remoteEmojiPicture(meta));
        Settings.preferences.edit().putBoolean("use_system_emoji", true).putBoolean("paused", true).commit();
        assertEquals(meta, Settings.remoteEmojiPicture(meta));
        Settings.preferences.edit().putBoolean("paused", false).commit();
        assertNull(Settings.remoteEmojiPicture(meta));
        Settings.systemEmojiMissing = true;
        assertEquals(meta, Settings.remoteEmojiPicture(meta));
        assertNull(Settings.hookErrors.get("use_system_emoji"));
    }

    @Test public void withNoPickOrACopyThatsGoneOrBrokenThePhonesEmojiStay() throws Exception {
        Settings.preferences.edit().putBoolean("use_system_emoji", true).commit();
        assertNotNull(Settings.systemEmojiTypeface());
        String phone = Settings.systemEmojiSource;
        assertNotNull(phone);
        assertNotEquals(OwnEmojiFont.file(context).getPath(), phone);
        assertEquals("", OwnEmojiFont.inUse(context));

        // A name whose copy is gone.
        forgetEmoji();
        Settings.preferences.edit().putString(OwnEmojiFont.NAME_KEY, "Gone.ttf").commit();
        assertNull(OwnEmojiFont.picked(context));
        assertEquals("nothing for a restart to pick up", "", OwnEmojiFont.inUse(context));
        assertNotNull(Settings.systemEmojiTypeface());
        assertEquals(phone, Settings.systemEmojiSource);

        // A copy no name points at isn't a choice either.
        forgetEmoji();
        Settings.preferences.edit().remove(OwnEmojiFont.NAME_KEY).commit();
        Files.write(OwnEmojiFont.file(context).toPath(), FontFileTest.font(FontFileTest.STATIC_FONT));
        assertNull(OwnEmojiFont.picked(context));
        assertNotNull(Settings.systemEmojiTypeface());
        assertEquals(phone, Settings.systemEmojiSource);

        // A copy that won't load leaves the phone's emoji, not a box.
        forgetEmoji();
        byte[] broken = new byte[4096];
        broken[1] = 1;
        Files.write(OwnEmojiFont.file(context).toPath(), broken);
        Settings.preferences.edit().putString(OwnEmojiFont.NAME_KEY, "Broken.ttf").commit();
        assertEquals(OwnEmojiFont.file(context), OwnEmojiFont.picked(context));
        assertNotNull(Settings.systemEmojiTypeface());
        assertEquals(phone, Settings.systemEmojiSource);
    }

    @Test public void theRowsPickCheckAndRemoveTheEmojiFont() throws Exception {
        Settings.preferences.edit().putBoolean("use_system_emoji", true).commit();
        OpenSections.all();
        byte[] noto = FontFileTest.font(EMOJI_FONT);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            View root = activity.getWindow().getDecorView();
            TextView status = root.findViewWithTag("emoji_font_status");
            assertNotNull(status);
            View remove = root.findViewWithTag("emoji_font_remove");
            View restart = org.robolectric.util.ReflectionHelpers.getField(activity, "restartRow");
            assertEquals("Emoji use the phone's own set. Choose a .ttf emoji font of up to 64 MB to use yours instead.",
                status.getText().toString());
            assertEquals(View.GONE, remove.getVisibility());
            assertEquals(View.GONE, restart.getVisibility());

            root.findViewWithTag("emoji_font_choose").performClick();
            var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
            assertEquals(SettingsActivity.PICK_EMOJI_FONT, request.requestCode);
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, request.intent.getAction());
            assertTrue(request.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            assertEquals("*/*", request.intent.getType());
            assertArrayEquals(FontFileRow.FONT_TYPES, request.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));

            activity.onActivityResult(SettingsActivity.PICK_EMOJI_FONT, Activity.RESULT_CANCELED, null);
            assertNull(ShadowToast.getTextOfLatestToast());
            activity.onActivityResult(SettingsActivity.PICK_EMOJI_FONT, Activity.RESULT_OK,
                new Intent().setData(Uri.parse("file:///sdcard/NotoColorEmoji.ttf")));
            assertEquals("A file path isn't a picker's grant", activity.text.get("font_file_unreadable"),
                ShadowToast.getTextOfLatestToast());

            // A text font loads in Android but has no emoji to show.
            Uri rubik = Uri.parse("content://fonts/picked/Rubik-Regular.ttf");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(rubik,
                new ByteArrayInputStream(FontFileTest.font(FontFileTest.STATIC_FONT)));
            activity.onActivityResult(SettingsActivity.PICK_EMOJI_FONT, Activity.RESULT_OK, new Intent().setData(rubik));
            awaitToast("That font has no emoji. Your emoji didn't change.");
            assertEquals("", Settings.preferences.getString(OwnEmojiFont.NAME_KEY, ""));
            assertFalse(OwnEmojiFont.file(activity).exists());

            Uri picked = Uri.parse("content://fonts/picked/NotoColorEmoji.ttf");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(picked, new ByteArrayInputStream(noto));
            activity.onActivityResult(SettingsActivity.PICK_EMOJI_FONT, Activity.RESULT_OK, new Intent().setData(picked));
            awaitToast("Emoji font saved.");
            assertEquals("NotoColorEmoji.ttf", Settings.preferences.getString(OwnEmojiFont.NAME_KEY, ""));
            assertArrayEquals(noto, Files.readAllBytes(OwnEmojiFont.file(activity).toPath()));
            assertEquals("Emoji use NotoColorEmoji.ttf.", status.getText().toString());
            assertEquals(View.VISIBLE, remove.getVisibility());
            assertTrue(root.findViewWithTag("emoji_font_choose").isEnabled());
            assertEquals("Messenger reads its emoji font as it starts", View.VISIBLE, restart.getVisibility());
            // Use your own font never took part.
            assertEquals("", Settings.preferences.getString(OwnFont.NAME_KEY, ""));
            assertFalse(FontFile.file(activity).exists());

            remove.performClick();
            assertFalse("no second remove while one runs", remove.isEnabled());
            CustomFontSettingsTest.settle();
            assertEquals("Emoji font removed.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.preferences.getString(OwnEmojiFont.NAME_KEY, null));
            assertFalse(OwnEmojiFont.file(activity).exists());
            assertTrue(status.getText().toString().startsWith("Emoji use the phone's own set."));
            assertEquals(View.GONE, remove.getVisibility());
            assertEquals("back as it started, nothing to restart for", View.GONE, restart.getVisibility());

            // With the file gone from under it, the line says so and Remove still clears the name.
            Settings.preferences.edit().putString(OwnEmojiFont.NAME_KEY, "NotoColorEmoji.ttf").commit();
            ((EmojiFontRow) org.robolectric.util.ReflectionHelpers.getField(activity, "emojiFont")).refresh();
            assertEquals("HushMessenger's copy of NotoColorEmoji.ttf is gone, so emoji use the phone's set. Choose the file again.",
                status.getText().toString());
            assertEquals(View.VISIBLE, remove.getVisibility());
            remove.performClick();
            CustomFontSettingsTest.settle();
            assertEquals("", Settings.preferences.getString(OwnEmojiFont.NAME_KEY, null));
            assertEquals(View.GONE, remove.getVisibility());
        }
    }

    private static void awaitToast(String prefix) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 20_000;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            String toast = ShadowToast.getTextOfLatestToast();
            if (toast != null && toast.startsWith(prefix)) return;
            Thread.sleep(20);
        } while (System.currentTimeMillis() < deadline);
        fail("Missing emoji font result: " + prefix + "; latest toast: " + ShadowToast.getTextOfLatestToast());
    }
}
