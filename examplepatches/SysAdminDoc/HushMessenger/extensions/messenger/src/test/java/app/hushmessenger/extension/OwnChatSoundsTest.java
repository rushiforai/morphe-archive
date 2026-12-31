package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.content.res.Resources;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.TextView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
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
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/**
 * #224: Messenger opens its send, sent and in-app message sounds through the hook, which answers with a picked copy
 * only while the switch is in effect and Messenger's own open in every other case.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OwnChatSoundsTest {
    private static final int SEND = 0x7f130101, SENT = 0x7f130102, IN_APP = 0x7f130103, OTHER = 0x7f130104,
        NOT_RAW = 0x7f080105, RENAMED = 0x7f130106, UNKNOWN = 0x7f130107, HUGE = 0x7f130108,
        SEEN = 0x7f130109, GROUP_SEEN = 0x7f13010a, TYPING = 0x7f13010b, RENAMED_GROUP_SEEN = 0x7f13010c,
        RENAMED_TYPING = 0x7f13010d, KEYBOARD = 0x7f13010e, RENAMED_KEYBOARD = 0x7f13010f;
    private static final byte[] STOCK_KEYBOARD = "the stock keyboard pop".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] STOCK = "stock!!".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] RENAMED_SENT = "the stock sent sound".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] STOCK_GROUP_SEEN = "the stock group seen sound".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] STOCK_TYPING = "the stock typing sound".getBytes(StandardCharsets.US_ASCII);

    @Rule public final TemporaryFolder folder = new TemporaryFolder();
    private Context app;
    private Predicate<File> playCheck;
    private String[] stockHashes;
    private java.util.function.Function<Context, Resources> resources;
    private OwnChatSounds.Player player;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences("hushmessenger", Context.MODE_PRIVATE).edit().clear().commit();
        Settings.initialize(app);
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ShadowToast.reset();
        ChoiceFilesTest.clearFiles(app);
        playCheck = OwnChatSounds.playCheck;
        stockHashes = OwnChatSounds.stockHashes.clone();
        OwnChatSounds.playCheck = copy -> true;
        resources = OwnChatSounds.resources;
        player = OwnChatSounds.player;
        OwnChatSounds.forget();
    }

    @After public void restore() {
        ChoiceFilesTest.clearFiles(app);
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        OwnChatSounds.playCheck = playCheck;
        OwnChatSounds.stockHashes = stockHashes;
        OwnChatSounds.resources = resources;
        OwnChatSounds.player = player;
        OwnChatSounds.forget();
    }

    /** Messenger's resources with its sounds under the names and files a build gives them. */
    private final class SoundResources extends Resources {
        final Map<Integer, String> names = new HashMap<>();
        final Map<Integer, byte[]> files = new HashMap<>();
        final File stock;
        int stockOpens;
        RuntimeException broken;

        SoundResources() throws Exception {
            super(app.getAssets(), app.getResources().getDisplayMetrics(), app.getResources().getConfiguration());
            stock = folder.newFile("stock.ogg");
            Files.write(stock.toPath(), STOCK);
            names.put(SEND, "raw/sound_send");
            names.put(SENT, "raw/sound_sent");
            names.put(IN_APP, "raw/in_app_notification");
            names.put(OTHER, "raw/sound_like");
            names.put(NOT_RAW, "drawable/sound_send");
            files.put(RENAMED, RENAMED_SENT);
            files.put(UNKNOWN, "some other sound".getBytes(StandardCharsets.US_ASCII));
            files.put(HUGE, new byte[(int) OwnChatSounds.MAX_BYTES + 1]);
            names.put(SEEN, "raw/sound_seen");
            names.put(GROUP_SEEN, "raw/group_read");
            names.put(TYPING, "raw/sound_typing");
            files.put(RENAMED_GROUP_SEEN, STOCK_GROUP_SEEN);
            files.put(RENAMED_TYPING, STOCK_TYPING);
            names.put(KEYBOARD, "raw/orca_composer_tab_selected");
            files.put(RENAMED_KEYBOARD, STOCK_KEYBOARD);
        }

        private String part(int id, int index) {
            if (broken != null) throw broken;
            String name = names.get(id);
            if (name == null) throw new Resources.NotFoundException("No name for " + id);
            return name.split("/")[index];
        }

        @Override public String getResourceTypeName(int id) {
            return part(id, 0);
        }

        @Override public String getResourceEntryName(int id) {
            return part(id, 1);
        }

        @Override public InputStream openRawResource(int id) {
            byte[] bytes = files.get(id);
            if (bytes == null) throw new Resources.NotFoundException("No file for " + id);
            return new ByteArrayInputStream(bytes);
        }

        @Override public AssetFileDescriptor openRawResourceFd(int id) {
            stockOpens++;
            try {
                return new AssetFileDescriptor(ParcelFileDescriptor.open(stock, ParcelFileDescriptor.MODE_READ_ONLY), 0, stock.length());
            } catch (FileNotFoundException missing) {
                throw new Resources.NotFoundException("No stock file");
            }
        }
    }

    private static byte[] ogg(String tail) {
        return ("OggS" + tail).getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] played(AssetFileDescriptor sound) throws Exception {
        assertNotNull(sound);
        assertEquals(0, sound.getStartOffset());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream input = new ParcelFileDescriptor.AutoCloseInputStream(sound.getParcelFileDescriptor())) {
            byte[] buffer = new byte[4096];
            for (int read; (read = input.read(buffer)) != -1; ) out.write(buffer, 0, read);
        }
        assertEquals(out.size(), sound.getLength());
        return out.toByteArray();
    }

    private void pick(String sound, byte[] bytes) throws Exception {
        OwnChatSounds.copy(new ByteArrayInputStream(bytes), OwnChatSounds.file(app, sound), () -> true);
    }

    private static String sha256(byte[] bytes) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) hex.append(String.format("%02x", b & 0xff));
        return hex.toString();
    }

    @Test public void offPauseAndSafeModePlayMessengersOwnSound() throws Exception {
        SoundResources resources = new SoundResources();
        byte[] mine = ogg(" my send sound");
        pick("send", mine);
        assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, SEND)));
        assertEquals(1, resources.stockOpens);
        assertTrue("off isn't a use", Settings.activeAt.isEmpty());

        for (String state : new String[] {"paused", "safe"}) {
            Settings.initialize(app);
            Settings.preferences.edit().clear().putBoolean(OwnChatSounds.KEY, true)
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(app);
            Settings.activeAt.clear();
            assertArrayEquals(state, STOCK, played(OwnChatSounds.rawSound(resources, SEND)));
            assertTrue(state, Settings.activeAt.isEmpty());
        }
        assertEquals(3, resources.stockOpens);

        Settings.initialize(app);
        Settings.preferences.edit().clear().putBoolean(OwnChatSounds.KEY, true).commit();
        CrashGuard.resetForTests();
        Settings.activeAt.clear();
        assertArrayEquals(mine, played(OwnChatSounds.rawSound(resources, SEND)));
        assertEquals("the picked copy plays instead", 3, resources.stockOpens);
        assertTrue(Settings.activeAt.containsKey(OwnChatSounds.KEY));
        // Nothing picked for these, so they stay Messenger's.
        assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, SENT)));
        assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, IN_APP)));
        assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, OTHER)));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void eachSoundIsKnownByItsNameOrByItsStockFile() throws Exception {
        SoundResources resources = new SoundResources();
        OwnChatSounds.stockHashes = new String[] {sha256(STOCK), sha256(RENAMED_SENT), sha256(resources.files.get(HUGE))};
        assertEquals(0, OwnChatSounds.soundOf(resources, SEND));
        assertEquals(1, OwnChatSounds.soundOf(resources, SENT));
        assertEquals(2, OwnChatSounds.soundOf(resources, IN_APP));
        assertEquals("another raw sound", -1, OwnChatSounds.soundOf(resources, OTHER));
        assertEquals("the name on a picture", -1, OwnChatSounds.soundOf(resources, NOT_RAW));
        assertEquals("a renamed sound by its file", 1, OwnChatSounds.soundOf(resources, RENAMED));
        assertEquals(-1, OwnChatSounds.soundOf(resources, UNKNOWN));
        assertEquals("a file past the limit isn't read whole", -1, OwnChatSounds.soundOf(resources, HUGE));

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        byte[] mine = ogg(" my sent sound");
        pick("sent", mine);
        assertArrayEquals(mine, played(OwnChatSounds.rawSound(resources, RENAMED)));
        assertArrayEquals(mine, played(OwnChatSounds.rawSound(resources, SENT)));
        assertEquals(0, resources.stockOpens);
    }

    /** Messenger plays its seen sound (a group chat has a file of its own) and its typing sound through the same open. */
    @Test public void seenAndTypingAreKnownByNameOrByStockFileAndPlayYours() throws Exception {
        SoundResources resources = new SoundResources();
        String[] hashes = new String[6];
        Arrays.fill(hashes, "none");
        hashes[4] = sha256(STOCK_GROUP_SEEN);
        hashes[5] = sha256(STOCK_TYPING);
        OwnChatSounds.stockHashes = hashes;
        assertEquals("seen", sound(resources, SEEN));
        assertEquals("a group chat's seen sound is Seen too", "seen", sound(resources, GROUP_SEEN));
        assertEquals("typing", sound(resources, TYPING));
        assertEquals("a renamed group seen sound by its file", "seen", sound(resources, RENAMED_GROUP_SEEN));
        assertEquals("a renamed typing sound by its file", "typing", sound(resources, RENAMED_TYPING));
        assertEquals("the first three keep their places", "in_app", sound(resources, IN_APP));

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        byte[] seen = ogg(" my seen sound"), typing = ogg(" my typing sound");
        pick("seen", seen);
        pick("typing", typing);
        assertArrayEquals(seen, played(OwnChatSounds.rawSound(resources, SEEN)));
        assertArrayEquals(seen, played(OwnChatSounds.rawSound(resources, GROUP_SEEN)));
        assertArrayEquals(typing, played(OwnChatSounds.rawSound(resources, TYPING)));
        assertEquals(0, resources.stockOpens);
        assertArrayEquals("nothing picked for it", STOCK, played(OwnChatSounds.rawSound(resources, SEND)));
    }

    @Test public void theKeyboardPopIsKnownByNameOrStockFileAndCanBeYoursOrQuiet() throws Exception {
        SoundResources resources = new SoundResources();
        String[] hashes = new String[7];
        Arrays.fill(hashes, "none");
        hashes[6] = sha256(STOCK_KEYBOARD);
        OwnChatSounds.stockHashes = hashes;
        assertEquals("keyboard", sound(resources, KEYBOARD));
        assertEquals("a renamed keyboard pop by its file", "keyboard", sound(resources, RENAMED_KEYBOARD));
        assertEquals("delivered keeps its place", "delivered", OwnChatSounds.SOUNDS[6]);

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        assertArrayEquals("Messenger's own pop until one is picked", STOCK, played(OwnChatSounds.rawSound(resources, KEYBOARD)));
        byte[] pop = ogg(" my keyboard pop");
        pick("keyboard", pop);
        assertArrayEquals(pop, played(OwnChatSounds.rawSound(resources, KEYBOARD)));
        assertTrue(OwnChatSounds.silence(app, "keyboard"));
        assertQuiet(played(OwnChatSounds.rawSound(resources, KEYBOARD)));
        OwnChatSounds.resources = context -> resources;
        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "media").commit();
        assertEquals(android.media.AudioManager.STREAM_MUSIC, OwnChatSounds.stream(KEYBOARD, android.media.AudioManager.STREAM_SYSTEM));
    }

    @Test public void noSoundKeepsOneQuietAndUndoPutsBackWhatItHad() throws Exception {
        SoundResources resources = new SoundResources();
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        byte[] mine = ogg(" my send sound");
        pick("send", mine);
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            View root = activity.getWindow().getDecorView();
            for (String sound : new String[] {"send", "sent", "in_app", "seen", "typing"})
                assertNotNull("No sound for " + sound, root.findViewWithTag("own_chat_sounds_silent_" + sound));

            root.findViewWithTag("own_chat_sounds_silent_send").performClick();
            assertEquals("That sound is off now.", ShadowToast.getTextOfLatestToast());
            assertTrue(label(root, "send"), label(root, "send").endsWith("No sound"));
            assertNull("quiet already", root.findViewWithTag("own_chat_sounds_silent_send"));
            assertNotNull("Remove gives Messenger's back", root.findViewWithTag("own_chat_sounds_remove_send"));
            assertQuiet(played(OwnChatSounds.rawSound(resources, SEND)));
            assertArrayEquals("Sent keeps its sound", STOCK, played(OwnChatSounds.rawSound(resources, SENT)));
            assertEquals("the quiet copy plays in place of Messenger's", 1, resources.stockOpens);

            View undo = root.findViewWithTag("undo");
            assertEquals(View.VISIBLE, undo.getVisibility());
            undo.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertArrayEquals("Undo puts the picked sound back", mine, Files.readAllBytes(OwnChatSounds.file(activity, "send").toPath()));
            assertTrue(label(root, "send").endsWith("Your sound"));

            root.findViewWithTag("own_chat_sounds_silent_typing").performClick();
            assertTrue(label(root, "typing").endsWith("No sound"));
            assertQuiet(played(OwnChatSounds.rawSound(resources, TYPING)));
            root.findViewWithTag("undo").performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse("Undo with nothing picked before gives Messenger's back", OwnChatSounds.file(activity, "typing").exists());
            assertTrue(label(root, "typing").endsWith("Messenger's sound"));

            root.findViewWithTag("own_chat_sounds_silent_sent").performClick();
            root.findViewWithTag("own_chat_sounds_remove_sent").performClick();
            assertEquals("Back to Messenger's sound.", ShadowToast.getTextOfLatestToast());
            assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, SENT)));
        }
    }

    @Test public void aSavedChoicesFileCarriesSeenTypingAndNoSound() throws Exception {
        byte[] seen = ogg(" seen"), typing = ogg(" typing");
        pick("seen", seen);
        pick("typing", typing);
        Set<String> installed = Settings.installed;
        String text = ChoiceCodec.encode(Settings.preferences, installed);
        ChoiceFiles.Backup backup = ChoiceFiles.unzip(new ByteArrayInputStream(
            ChoiceFilesTest.zipped(app, text, installed)));
        assertEquals(new HashSet<>(Arrays.asList(ChoiceFiles.CHAT_SOUND + "seen", ChoiceFiles.CHAT_SOUND + "typing")),
            backup.files.keySet());

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            screen.get().getWindow().getDecorView().findViewWithTag("own_chat_sounds_silent_send").performClick();
        }
        text = ChoiceCodec.encode(Settings.preferences, installed);
        backup = ChoiceFiles.unzip(new ByteArrayInputStream(ChoiceFilesTest.zipped(app, text, installed)));
        ChoiceFilesTest.clearFiles(app);
        ChoiceFiles.Result result = ChoiceFiles.restore(app, Settings.preferences, backup.files, installed);
        assertEquals(3, result.total);
        assertEquals(3, result.changed);
        assertEquals("the quiet copy passes the checks a picked sound does", 0, result.damaged);
        assertArrayEquals(seen, Files.readAllBytes(OwnChatSounds.file(app, "seen").toPath()));
        assertArrayEquals(typing, Files.readAllBytes(OwnChatSounds.file(app, "typing").toPath()));
        assertQuiet(Files.readAllBytes(OwnChatSounds.file(app, "send").toPath()));
    }

    @Test public void aCopyThatCantPlayOrAFailureFallsBackToMessengersOwn() throws Exception {
        SoundResources resources = new SoundResources();
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        Files.write(OwnChatSounds.file(app, "send").toPath(), new byte[0]);
        assertArrayEquals("an empty copy", STOCK, played(OwnChatSounds.rawSound(resources, SEND)));
        assertTrue(OwnChatSounds.file(app, "sent").mkdirs());
        assertArrayEquals("a folder where the copy goes", STOCK, played(OwnChatSounds.rawSound(resources, SENT)));
        assertTrue(Settings.activeAt.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());

        pick("in_app", ogg(" mine"));
        resources.broken = new IllegalStateException("table gone");
        assertArrayEquals(STOCK, played(OwnChatSounds.rawSound(resources, IN_APP)));
        assertTrue("the failure is recorded", Settings.hookErrors.containsKey(OwnChatSounds.KEY));
        assertEquals(3, resources.stockOpens);
    }

    @Test public void onlyASoundThatPlaysIsTaken() throws Exception {
        File target = OwnChatSounds.file(app, "send");
        byte[] first = ogg(" first");
        pick("send", first);
        assertArrayEquals(first, Files.readAllBytes(target.toPath()));

        Map<OwnChatSounds.Refusal, byte[]> refused = new LinkedHashMap<>();
        refused.put(OwnChatSounds.Refusal.NOT_A_SOUND, new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0});
        refused.put(OwnChatSounds.Refusal.TOO_LARGE, Arrays.copyOf(ogg(""), (int) OwnChatSounds.MAX_BYTES + 1));
        for (Map.Entry<OwnChatSounds.Refusal, byte[]> file : refused.entrySet()) {
            try {
                pick("send", file.getValue());
                fail(file.getKey().name());
            } catch (OwnChatSounds.Refused refusal) {
                assertEquals(file.getKey(), refusal.reason);
            }
        }
        try {
            pick("send", new byte[0]);
            fail("empty");
        } catch (OwnChatSounds.Refused refusal) {
            assertEquals(OwnChatSounds.Refusal.NOT_A_SOUND, refusal.reason);
        }
        OwnChatSounds.playCheck = copy -> false;
        try {
            pick("send", ogg(" starts like one and plays nothing"));
            fail("plays nothing");
        } catch (OwnChatSounds.Refused refusal) {
            assertEquals(OwnChatSounds.Refusal.NOT_A_SOUND, refusal.reason);
        }
        OwnChatSounds.playCheck = copy -> true;
        try {
            OwnChatSounds.copy(new ByteArrayInputStream(ogg(" late")), target, () -> false);
            fail("given up on");
        } catch (OwnChatSounds.Refused refusal) {
            assertEquals(OwnChatSounds.Refusal.NOT_SAVED, refusal.reason);
        }
        try {
            OwnChatSounds.copy(null, target, () -> true);
            fail("no stream");
        } catch (OwnChatSounds.Refused refusal) {
            assertEquals(OwnChatSounds.Refusal.UNREADABLE, refusal.reason);
        }
        assertArrayEquals("every refusal kept the sound there was", first, Files.readAllBytes(target.toPath()));
        assertFalse(HomeHeaderPicture.partial(target).exists());

        assertTrue(OwnChatSounds.looksLikeSound("ID3....".getBytes(StandardCharsets.US_ASCII)));
        assertTrue(OwnChatSounds.looksLikeSound(new byte[] {(byte) 0xFF, (byte) 0xFB, 0, 0}));
        assertTrue(OwnChatSounds.looksLikeSound("....ftypM4A ".getBytes(StandardCharsets.US_ASCII)));
        assertTrue(OwnChatSounds.looksLikeSound("RIFF....WAVEfmt ".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(OwnChatSounds.looksLikeSound("RIFF....AVI LIST".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(OwnChatSounds.looksLikeSound("Ogg".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test public void theSwitchSitsUnderSoundInTheOpenChatAndStartsOff() {
        int open = -1, own = -1;
        for (int i = 0; i < SettingsActivity.CONTROLS.length; i++) {
            if (SettingsActivity.CONTROLS[i][0].equals(OpenChatSound.KEY)) open = i;
            if (SettingsActivity.CONTROLS[i][0].equals(OwnChatSounds.KEY)) own = i;
        }
        assertEquals(open + 1, own);
        assertEquals("Your own chat sounds", SettingsActivity.CONTROLS[own][1]);
        assertEquals("notifications", SettingsActivity.CONTROLS[own][3]);
        assertTrue(Settings.installed.contains(OwnChatSounds.KEY));
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(OwnChatSounds.KEY));
        assertFalse(Settings.preferences.getBoolean(OwnChatSounds.KEY, false));
    }

    @Test public void theRowsChooseShowAndRemoveEachSound() throws Exception {
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            SettingsActivity activity = screen.get();
            View root = activity.getWindow().getDecorView();
            assertNotNull(root.findViewWithTag("own_chat_sounds_list"));
            for (String sound : OwnChatSounds.SOUNDS) {
                // Messenger has no Delivered sound, so nothing plays for it until one is picked.
                assertTrue(sound, label(root, sound).endsWith(sound.equals("delivered") ? "No sound" : "Messenger's sound"));
                assertNull(sound, root.findViewWithTag("own_chat_sounds_remove_" + sound));
            }
            assertTrue(label(root, "in_app").startsWith("In-app message"));
            assertTrue(label(root, "seen").startsWith("Seen"));
            assertTrue(label(root, "typing").startsWith("Typing"));

            choose(activity, root, "send");
            activity.onActivityResult(SettingsActivity.PICK_CHAT_SOUND, Activity.RESULT_CANCELED, null);
            assertNull(ShadowToast.getTextOfLatestToast());

            choose(activity, root, "send");
            activity.onActivityResult(SettingsActivity.PICK_CHAT_SOUND, Activity.RESULT_OK,
                new Intent().setData(Uri.parse("file:///sdcard/Ding.ogg")));
            assertEquals("A file path isn't a picker's grant", "Couldn't open that file.", ShadowToast.getTextOfLatestToast());

            Uri photo = Uri.parse("content://sounds/picked/photo.png");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(photo,
                new ByteArrayInputStream(new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0}));
            choose(activity, root, "send");
            activity.onActivityResult(SettingsActivity.PICK_CHAT_SOUND, Activity.RESULT_OK, new Intent().setData(photo));
            awaitSoundToast("That file won't play as a sound.");
            assertFalse(OwnChatSounds.file(activity, "send").exists());

            byte[] ding = ogg(" ding");
            Uri picked = Uri.parse("content://sounds/picked/Ding.ogg");
            Shadows.shadowOf(activity.getContentResolver()).registerInputStream(picked, new ByteArrayInputStream(ding));
            choose(activity, root, "send");
            activity.onActivityResult(SettingsActivity.PICK_CHAT_SOUND, Activity.RESULT_OK, new Intent().setData(picked));
            awaitSoundToast("Sound saved.");
            assertArrayEquals(ding, Files.readAllBytes(OwnChatSounds.file(activity, "send").toPath()));
            assertTrue(label(root, "send").endsWith("Your sound"));
            assertTrue("the other sounds stay Messenger's", label(root, "sent").endsWith("Messenger's sound"));
            assertFalse(OwnChatSounds.file(activity, "sent").exists());
            assertTrue(root.findViewWithTag("own_chat_sounds_choose_sent").isEnabled());

            root.findViewWithTag("own_chat_sounds_remove_send").performClick();
            assertEquals("Back to Messenger's sound.", ShadowToast.getTextOfLatestToast());
            assertFalse(OwnChatSounds.file(activity, "send").exists());
            assertTrue(label(root, "send").endsWith("Messenger's sound"));
            assertNull(root.findViewWithTag("own_chat_sounds_remove_send"));
            View undo = root.findViewWithTag("undo");
            assertEquals(View.VISIBLE, undo.getVisibility());
            undo.performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertArrayEquals(ding, Files.readAllBytes(OwnChatSounds.file(activity, "send").toPath()));
            assertTrue(label(root, "send").endsWith("Your sound"));
        }
    }

    @Test public void aSavedChoicesFileCarriesThePickedSounds() throws Exception {
        byte[] send = ogg(" send"), inApp = ogg(" in app");
        pick("send", send);
        pick("in_app", inApp);
        Set<String> installed = Settings.installed;
        assertTrue("a sound alone makes a zip", ChoiceFiles.any(app, Settings.preferences, installed));
        String text = ChoiceCodec.encode(Settings.preferences, installed);
        ChoiceFiles.Backup backup = ChoiceFiles.unzip(new ByteArrayInputStream(
            ChoiceFilesTest.zipped(app, text, installed)));
        assertEquals(new HashSet<>(Arrays.asList(ChoiceFiles.CHAT_SOUND + "send", ChoiceFiles.CHAT_SOUND + "in_app")),
            backup.files.keySet());

        ChoiceFilesTest.clearFiles(app);
        assertFalse(ChoiceFiles.any(app, Settings.preferences, installed));
        Set<String> without = new HashSet<>(installed);
        without.remove(OwnChatSounds.KEY);
        assertEquals(2, ChoiceFiles.restore(app, Settings.preferences, backup.files, without).unavailable);
        assertFalse(OwnChatSounds.anyPicked(app));

        ChoiceFiles.Result result = ChoiceFiles.restore(app, Settings.preferences, backup.files, installed);
        assertEquals(2, result.total);
        assertEquals(2, result.changed);
        assertEquals(0, result.damaged);
        assertArrayEquals(send, Files.readAllBytes(OwnChatSounds.file(app, "send").toPath()));
        assertArrayEquals(inApp, Files.readAllBytes(OwnChatSounds.file(app, "in_app").toPath()));
        ChoiceFiles.Result again = ChoiceFiles.restore(app, Settings.preferences, backup.files, installed);
        assertEquals(2, again.total);
        assertEquals(0, again.changed);

        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put(ChoiceFiles.TEXT, text.getBytes(StandardCharsets.UTF_8));
        entries.put(ChoiceFiles.CHAT_SOUND + "ringtone", ogg(" not a sound the page offers"));
        entries.put(ChoiceFiles.CHAT_SOUND + "sent", new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0});
        ChoiceFiles.Backup odd = ChoiceFiles.unzip(new ByteArrayInputStream(zipOf(entries)));
        assertEquals(1, odd.unknown);
        ChoiceFiles.Result damaged = ChoiceFiles.restore(app, Settings.preferences, odd.files, installed);
        assertEquals("the sound's own copy turns down what isn't a sound", 1, damaged.damaged);
        assertFalse(OwnChatSounds.file(app, "sent").exists());
    }

    /** The volume picked on the page moves every sound it lists, and only those, and only with the switch in effect. */
    @Test public void theVolumePickMovesEveryListedSoundAndNothingElse() throws Exception {
        SoundResources resources = new SoundResources();
        OwnChatSounds.resources = context -> resources;
        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "media").commit();
        assertEquals("off", AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(SEND, AudioManager.STREAM_SYSTEM));

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).remove(OwnChatSounds.VOLUME).commit();
        assertEquals("System volume until one is picked", AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(SEND, AudioManager.STREAM_SYSTEM));
        assertTrue(Settings.activeAt.isEmpty());

        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "media").commit();
        assertEquals(AudioManager.STREAM_MUSIC, OwnChatSounds.stream(SEND, AudioManager.STREAM_SYSTEM));
        assertEquals("Messenger's own sound moves too", AudioManager.STREAM_MUSIC, OwnChatSounds.stream(SENT, AudioManager.STREAM_SYSTEM));
        assertEquals(AudioManager.STREAM_MUSIC, OwnChatSounds.stream(GROUP_SEEN, AudioManager.STREAM_SYSTEM));
        assertEquals("another raw sound", AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(OTHER, AudioManager.STREAM_SYSTEM));
        assertEquals("the name on a picture", AudioManager.STREAM_RING, OwnChatSounds.stream(NOT_RAW, AudioManager.STREAM_RING));
        assertTrue(Settings.activeAt.containsKey(OwnChatSounds.KEY));

        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "notification").commit();
        assertEquals(AudioManager.STREAM_NOTIFICATION, OwnChatSounds.stream(TYPING, AudioManager.STREAM_SYSTEM));
        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "loud").commit();
        assertEquals("a volume this build doesn't offer", AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(TYPING, AudioManager.STREAM_SYSTEM));

        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "media").putBoolean("paused", true).commit();
        assertEquals("paused", AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(SEND, AudioManager.STREAM_SYSTEM));
        Settings.preferences.edit().putBoolean("paused", false).commit();

        resources.broken = new IllegalStateException("table gone");
        assertEquals(AudioManager.STREAM_SYSTEM, OwnChatSounds.stream(IN_APP, AudioManager.STREAM_SYSTEM));
        assertTrue("the failure is recorded", Settings.hookErrors.containsKey(OwnChatSounds.KEY));
    }

    /** Delivered plays only a file picked for it, on the picked volume, and never Messenger's or a quiet copy. */
    @Test public void theDeliveredSoundPlaysOnlyAPickedFileOnThePickedVolume() throws Exception {
        java.util.List<String> played = new java.util.ArrayList<>();
        OwnChatSounds.player = (file, stream) -> played.add(file.getName() + "@" + stream);
        pick("delivered", ogg(" delivered"));
        OwnChatSounds.delivered();
        assertTrue("off", played.isEmpty());

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        OwnChatSounds.delivered();
        assertEquals(java.util.List.of(OwnChatSounds.FILE + "delivered@" + AudioManager.STREAM_SYSTEM), played);
        assertTrue(Settings.activeAt.containsKey(OwnChatSounds.KEY));
        Settings.preferences.edit().putString(OwnChatSounds.VOLUME, "notification").commit();
        OwnChatSounds.delivered();
        assertEquals(OwnChatSounds.FILE + "delivered@" + AudioManager.STREAM_NOTIFICATION, played.get(1));

        assertTrue(OwnChatSounds.silence(app, "delivered"));
        OwnChatSounds.delivered();
        assertTrue(OwnChatSounds.file(app, "delivered").delete());
        OwnChatSounds.delivered();
        assertEquals("No sound and nothing picked play nothing", 2, played.size());

        pick("delivered", ogg(" delivered"));
        OwnChatSounds.player = (file, stream) -> { throw new java.io.IOException("no player"); };
        OwnChatSounds.delivered();
        assertTrue("the failure is recorded", Settings.hookErrors.containsKey(OwnChatSounds.KEY));
    }

    @Test public void theDeliveredRowStartsQuietAndTheVolumeChoiceSavesATap() throws Exception {
        pick("delivered", ogg(" delivered"));
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(label(root, "delivered").startsWith("Delivered"));
            assertTrue(label(root, "delivered").endsWith("Your sound"));
            assertNull("Remove is the way to quiet it", root.findViewWithTag("own_chat_sounds_silent_delivered"));
            root.findViewWithTag("own_chat_sounds_remove_delivered").performClick();
            assertEquals("That sound is off now.", ShadowToast.getTextOfLatestToast());
            assertTrue(label(root, "delivered").endsWith("No sound"));
            assertNull(root.findViewWithTag("own_chat_sounds_remove_delivered"));
            assertNotNull(root.findViewWithTag("own_chat_sounds_choose_delivered"));

            android.widget.RadioGroup group = root.findViewWithTag("own_chat_sounds_volume_choices");
            assertEquals(OwnChatSounds.VOLUMES.length, group.getChildCount());
            android.widget.RadioButton system = root.findViewWithTag(OwnChatSounds.VOLUME + "_system");
            assertTrue("System volume shows until one is picked", system.isChecked());
            android.widget.RadioButton media = root.findViewWithTag(OwnChatSounds.VOLUME + "_media");
            assertEquals("Media volume", media.getText().toString());
            media.performClick();
            assertEquals("media", Settings.preferences.getString(OwnChatSounds.VOLUME, null));
            assertTrue(media.isChecked());
            assertFalse(system.isChecked());
            assertEquals("Chat sounds: Media volume", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test public void aBackupCarriesTheVolumeOnlyWithTheSwitchAndDropsOneItDoesntOffer() {
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).putString(OwnChatSounds.VOLUME, "notification").commit();
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(OwnChatSounds.KEY));
        assertEquals("notification", ChoiceCodec.parse(backup).get(OwnChatSounds.VOLUME));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of("stories")).contains(OwnChatSounds.VOLUME));
        ChoiceCodec.Value spec = ChoiceCodec.value(OwnChatSounds.VOLUME);
        assertNotNull(spec);
        assertEquals("media", ChoiceCodec.clean(spec, "media"));
        assertNull("a volume this build doesn't offer", ChoiceCodec.clean(spec, "ring"));
    }

    /** The level turns every listed sound down from the volume Messenger sets, and leaves every other sound alone. */
    @Test public void theLevelTurnsDownEveryListedSoundAndNothingElse() throws Exception {
        SoundResources resources = new SoundResources();
        OwnChatSounds.resources = context -> resources;
        Settings.preferences.edit().putString(OwnChatSounds.LEVEL, "25").commit();
        assertEquals("off", 0.8f, OwnChatSounds.level(0.8f, SEND), 0f);

        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).remove(OwnChatSounds.LEVEL).commit();
        assertEquals("Full until one is picked", 0.8f, OwnChatSounds.level(0.8f, SEND), 0f);
        assertTrue(Settings.activeAt.isEmpty());

        Settings.preferences.edit().putString(OwnChatSounds.LEVEL, "50").commit();
        assertEquals(0.4f, OwnChatSounds.level(0.8f, SEND), 1e-6f);
        assertEquals("Messenger's own sound too", 0.5f, OwnChatSounds.level(1f, SENT), 1e-6f);
        assertEquals(0.5f, OwnChatSounds.level(1f, KEYBOARD), 1e-6f);
        assertEquals("another raw sound", 0.8f, OwnChatSounds.level(0.8f, OTHER), 0f);
        assertTrue(Settings.activeAt.containsKey(OwnChatSounds.KEY));
        Settings.preferences.edit().putString(OwnChatSounds.LEVEL, "75").commit();
        assertEquals(0.75f, OwnChatSounds.level(1f, TYPING), 1e-6f);
        Settings.preferences.edit().putString(OwnChatSounds.LEVEL, "10").commit();
        assertEquals("a level this build doesn't offer", 1f, OwnChatSounds.level(1f, TYPING), 0f);
        Settings.preferences.edit().putString(OwnChatSounds.LEVEL, "25").putBoolean("paused", true).commit();
        assertEquals("paused", 1f, OwnChatSounds.level(1f, SEND), 0f);
        Settings.preferences.edit().putBoolean("paused", false).commit();

        resources.broken = new IllegalStateException("table gone");
        assertEquals(1f, OwnChatSounds.level(1f, IN_APP), 0f);
        assertTrue("the failure is recorded", Settings.hookErrors.containsKey(OwnChatSounds.KEY));
    }

    @Test public void theLevelChoiceSavesATapAndABackupCarriesIt() throws Exception {
        Settings.preferences.edit().putBoolean(OwnChatSounds.KEY, true).commit();
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            android.widget.RadioGroup group = root.findViewWithTag("own_chat_sounds_level_choices");
            assertEquals(OwnChatSounds.LEVELS.length, group.getChildCount());
            android.widget.RadioButton full = root.findViewWithTag(OwnChatSounds.LEVEL + "_100");
            assertTrue("Full shows until one is picked", full.isChecked());
            android.widget.RadioButton quarter = root.findViewWithTag(OwnChatSounds.LEVEL + "_25");
            assertEquals("A quarter", quarter.getText().toString());
            quarter.performClick();
            assertEquals("25", Settings.preferences.getString(OwnChatSounds.LEVEL, null));
            assertTrue(quarter.isChecked());
            assertFalse(full.isChecked());
            assertEquals("Chat sound level: A quarter", ShadowToast.getTextOfLatestToast());
        }
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(OwnChatSounds.KEY));
        assertEquals("25", ChoiceCodec.parse(backup).get(OwnChatSounds.LEVEL));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of("stories")).contains(OwnChatSounds.LEVEL));
        ChoiceCodec.Value spec = ChoiceCodec.value(OwnChatSounds.LEVEL);
        assertEquals("75", ChoiceCodec.clean(spec, "75"));
        assertNull("a level this build doesn't offer", ChoiceCodec.clean(spec, "10"));
    }

    /** The name of the sound the raw resource [id] is, or null. */
    private static String sound(Resources resources, int id) {
        int sound = OwnChatSounds.soundOf(resources, id);
        return sound < 0 ? null : OwnChatSounds.SOUNDS[sound];
    }

    /** A PCM .wav, its header read the way the format lays it out, whose samples are all zero. */
    private static void assertQuiet(byte[] wave) {
        java.nio.ByteBuffer read = java.nio.ByteBuffer.wrap(wave).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        assertEquals("RIFF", new String(wave, 0, 4, StandardCharsets.US_ASCII));
        assertEquals(wave.length - 8, read.getInt(4));
        assertEquals("WAVE", new String(wave, 8, 4, StandardCharsets.US_ASCII));
        assertEquals("fmt ", new String(wave, 12, 4, StandardCharsets.US_ASCII));
        assertEquals(16, read.getInt(16));
        assertEquals("PCM", 1, read.getShort(20));
        int channels = read.getShort(22), rate = read.getInt(24), bits = read.getShort(34);
        assertTrue(channels > 0 && rate > 0 && bits % 8 == 0);
        assertEquals(rate * channels * bits / 8, read.getInt(28));
        assertEquals(channels * bits / 8, read.getShort(32));
        assertEquals("data", new String(wave, 36, 4, StandardCharsets.US_ASCII));
        int data = read.getInt(40);
        assertTrue("some quiet to play", data > 0);
        assertEquals(44 + data, wave.length);
        for (int i = 44; i < wave.length; i++) assertEquals("quiet at " + i, 0, wave[i]);
        assertTrue(OwnChatSounds.looksLikeSound(wave));
    }

    private static String label(View root, String sound) {
        android.view.ViewGroup row = root.findViewWithTag("own_chat_sounds_row_" + sound);
        assertNotNull(sound, row);
        return ((TextView) row.getChildAt(0)).getText().toString();
    }

    private static void choose(SettingsActivity activity, View root, String sound) {
        View choose = root.findViewWithTag("own_chat_sounds_choose_" + sound);
        assertTrue(sound, choose.isEnabled());
        choose.performClick();
        var request = Shadows.shadowOf(activity).getNextStartedActivityForResult();
        assertEquals(SettingsActivity.PICK_CHAT_SOUND, request.requestCode);
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, request.intent.getAction());
        assertTrue(request.intent.hasCategory(Intent.CATEGORY_OPENABLE));
        assertEquals("*/*", request.intent.getType());
        assertArrayEquals(OwnChatSoundsRow.SOUND_TYPES, request.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));
        ShadowToast.reset();
    }

    private static byte[] zipOf(Map<String, byte[]> entries) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue());
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private static void awaitSoundToast(String text) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 10_000;
        do {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            if (text.equals(ShadowToast.getTextOfLatestToast())) return;
            Thread.sleep(20);
        } while (System.currentTimeMillis() < deadline);
        fail("Missing chat sound result: " + text + "; latest toast: " + ShadowToast.getTextOfLatestToast());
    }
}
