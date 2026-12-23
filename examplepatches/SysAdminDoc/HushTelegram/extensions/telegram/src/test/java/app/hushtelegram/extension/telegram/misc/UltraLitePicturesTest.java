/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Which pictures keep their placeholder while Ultra lite mode is on, and how they come back (#138). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UltraLitePicturesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder files = new TemporaryFolder();

    private static final int CACHE = 4;
    private static final int PHOTOS = 0;

    private final List<Runnable> waiting = new ArrayList<>();
    private final List<Long> waits = new ArrayList<>();
    private File cache;
    private File photos;

    @Before public void setUp() throws IOException {
        reset();
        cache = files.newFolder("cache");
        photos = files.newFolder("photos");
        FileLoader.FOLDERS.put(CACHE, cache);
        FileLoader.FOLDERS.put(PHOTOS, photos);
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE);
        Settings.ULTRA_LITE.save(true);
        UltraLite.main = Runnable::run;
        UltraLite.later = (millis, task) -> {
            waits.add(millis);
            waiting.add(task);
        };
        UltraLite.on();
    }

    @After public void reset() {
        FileLoader.FOLDERS.clear();
        ImageLoader.LOADED.clear();
        PatchFamilyForTests.resetCapabilities();
        Settings.ULTRA_LITE.resetToDefault();
        UltraLite.reset();
        HookStatus.clear();
    }

    private static boolean waits(ImageReceiver place, String url, ImageLocation location) {
        return UltraLite.skipPicture(place, "80_80", url, "jpg", location);
    }

    private static ImageLocation photo() {
        return ImageLocation.getForPhoto(new TLRPC.TL_photoSize(), new TLRPC.TL_photo());
    }

    private static ImageLocation profile(TLRPC.PhotoSize size) {
        return ImageLocation.getForPeer(size, new TLRPC.TL_inputPeerUser());
    }

    private static ImageReceiver inAMessage() {
        return new ImageReceiver().of(new MessageObject());
    }

    /** One look at the phone's files, the way it's put off. */
    private void look() {
        List<Runnable> now = new ArrayList<>(waiting);
        waiting.clear();
        for (Runnable each : now) each.run();
    }

    private static void arrives(File folder, String name) throws IOException {
        assertTrue(new File(folder, name).createNewFile());
    }

    @Test public void offIsStock() {
        Settings.ULTRA_LITE.save(false);
        assertFalse(waits(inAMessage(), "1_2.jpg", photo()));
        assertFalse(waits(new ImageReceiver(), "1_3.jpg", profile(new TLRPC.TL_photoSize())));
    }

    @Test public void profilePhotosMessagePicturesAndLinkPicturesWait() {
        assertTrue("a profile photo", waits(new ImageReceiver(), "1.jpg", profile(new TLRPC.TL_photoSize())));
        assertTrue("one shown for a person", waits(new ImageReceiver().of(new TLRPC.TL_user()), "2.jpg", photo()));
        assertTrue("or a channel", waits(new ImageReceiver().of(new TLRPC.TL_channel()), "3.jpg", photo()));
        assertTrue("a message's photo, cover or sticker", waits(inAMessage(), "4.jpg", photo()));
        assertTrue("a link's picture from the web", waits(inAMessage(), "5.jpg", ImageLocation.getForPath("https://example.com/5.jpg")));
    }

    @Test public void customEmojiInTextWaitsAndTheOnesInAPanelDont() {
        TLRPC.Document emoji = new TLRPC.TL_document();
        assertTrue("in running text", waits(new ImageReceiver().of(emoji), "1.tgs", photo()));
        for (String prefix : UltraLitePictures.IN_TEXT) {
            assertTrue(prefix, waits(new ImageReceiver().of(emoji).prefixed(prefix), prefix + "1.tgs", photo()));
        }
        for (String prefix : new String[]{"2_", "3_", "sticker"}) {
            assertFalse("the panels, where someone went to look for one: " + prefix,
                    waits(new ImageReceiver().of(emoji).prefixed(prefix), "2.tgs", photo()));
        }
    }

    @Test public void whateverTheModeDoesntKnowLoads() {
        assertFalse("a wallpaper, a story, a sticker pack's cover", waits(new ImageReceiver().of("wallpaper"), "1.jpg", photo()));
        assertFalse(waits(new ImageReceiver(), "2.jpg", photo()));
        assertFalse(waits(inAMessage(), null, photo()));
        assertFalse(waits(inAMessage(), "3.jpg", null));
        assertFalse(UltraLite.skipPicture(null, "k", "u", "jpg", photo()));
    }

    @Test public void whatIsAlreadyHereIsShown() throws IOException {
        assertFalse("the blurred preview inside the message", waits(inAMessage(), "1.jpg",
                ImageLocation.getForPhoto(new TLRPC.TL_photoStrippedSize(), new TLRPC.TL_photo())));
        assertFalse("a sticker's outline", waits(inAMessage(), "2.webp",
                ImageLocation.getForDocument(new TLRPC.TL_photoPathSize(), new TLRPC.TL_document())));
        assertFalse("a file picked on this phone", waits(inAMessage(), "3.jpg", ImageLocation.getForPath("/storage/emulated/0/3.jpg")));
        assertFalse("a minimized blurred picture", UltraLite.skipPicture(inAMessage(), "q_1", "4.jpg", "jpg", photo()));

        assertTrue(waits(inAMessage(), "5.jpg", photo()));
        arrives(cache, "5.jpg");
        assertFalse("one in the cache", waits(inAMessage(), "5.jpg", photo()));
        arrives(cache, "6.jpg.enc");
        assertFalse("one from a secret chat", waits(inAMessage(), "6.jpg", photo()));
        arrives(photos, "7.jpg");
        assertFalse("one Telegram saved with the photos", waits(inAMessage(), "7.jpg", photo()));
    }

    @Test public void aTapLoadsThatOne() {
        assertTrue(waits(inAMessage(), "1.jpg", photo()));
        assertFalse(waits(inAMessage().tapped(), "1.jpg", photo()));
        assertTrue("and only that one", waits(inAMessage(), "2.jpg", photo()));
    }

    /** The viewer and a long press's preview put up a window of their own, unlike a screen or a dialog. */
    @Test public void whatOpensInAWindowOfItsOwnLoads() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View onScreen = new View(activity);
        activity.setContentView(onScreen);
        FrameLayout viewer = new FrameLayout(activity);
        View shown = new View(activity);
        viewer.addView(shown);
        activity.getWindowManager().addView(viewer, new WindowManager.LayoutParams());

        assertTrue(waits(inAMessage().in(onScreen), "1.jpg", photo()));
        assertFalse(waits(inAMessage().in(shown), "1.jpg", photo()));
        assertTrue("a view that isn't on screen yet says nothing", waits(inAMessage().in(new View(activity)), "2.jpg", photo()));
    }

    @Test public void aPictureOpenedElsewhereFillsThePlacesThatWaitedForIt() throws IOException {
        ImageReceiver here = inAMessage();
        ImageReceiver other = inAMessage();
        assertTrue(waits(here, "1.jpg", photo()));
        assertTrue(waits(other, "2.jpg", photo()));
        assertFalse(waits(new ImageReceiver().of("viewer"), "1.jpg", photo()));
        assertEquals("nothing to give it yet", 1, waiting.size());
        look();
        assertTrue(ImageLoader.LOADED.isEmpty());
        arrives(photos, "1.jpg");
        look();
        assertEquals(Collections.singletonList(here), ImageLoader.LOADED);
        assertTrue("it doesn't look again", waiting.isEmpty());
        assertFalse("and it's here now", waits(here, "1.jpg", photo()));
        assertTrue("the other one still waits", waits(other, "2.jpg", photo()));
    }

    @Test public void aPictureThatNeverComesIsLookedForAFewTimes() {
        assertTrue(waits(inAMessage(), "1.jpg", photo()));
        assertFalse(waits(new ImageReceiver().of("viewer"), "1.jpg", photo()));
        for (int i = 0; i < 10 && !waiting.isEmpty(); i++) look();
        assertTrue(waiting.isEmpty());
        assertEquals(UltraLitePictures.LOOKS_MS.length, waits.size());
        assertTrue(ImageLoader.LOADED.isEmpty());
    }

    @Test public void turningTheModeOffLoadsWhatIsOnScreen() {
        ImageReceiver one = inAMessage();
        ImageReceiver two = new ImageReceiver().of(new TLRPC.TL_user());
        ImageReceiver gone = inAMessage();
        assertTrue(waits(one, "1.jpg", photo()));
        assertTrue(waits(two, "2.jpg", photo()));
        assertTrue(waits(gone, "3.jpg", photo()));
        gone.leave();
        Settings.ULTRA_LITE.save(false);
        UltraLite.switched();
        assertEquals("a place that left the screen asks by itself when it's back",
                new HashSet<>(Arrays.asList(one, two)), new HashSet<>(ImageLoader.LOADED));
        assertEquals("each once", 2, ImageLoader.LOADED.size());
        assertFalse(waits(one, "1.jpg", photo()));
    }
}
