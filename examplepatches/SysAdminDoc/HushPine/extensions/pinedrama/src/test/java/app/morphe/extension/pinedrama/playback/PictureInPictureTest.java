/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.RemoteAction;
import android.content.Intent;
import android.os.Looper;
import android.util.Rational;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.wellbeing.SessionPlaybackHold;
import app.morphe.extension.shared.settings.Setting;

import com.ss.android.ugc.aweme.main.MainActivity;

import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;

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
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

/**
 * Picture-in-picture opens Android's own small window for a feed video as the reader leaves, and
 * only through its patch and its switch. A window PineDrama opens itself is left to PineDrama.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class PictureInPictureTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> owner;
    private View decor;
    private TextureView video;
    private TextView caption;
    private ActivityController<MainActivity> feed;
    private TextView feedCaption;
    private boolean patched;

    @Before public void setUp() {
        patched = SettingsStatus.pictureInPictureEnabled;
        SettingsStatus.pictureInPictureEnabled = true;
        owner = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = owner.get();
        video = new TextureView(activity);
        caption = new TextView(activity);
        decor = showVideo(activity, video, caption);

        feed = Robolectric.buildActivity(MainActivity.class).setup().visible();
        feedCaption = new TextView(feed.get());
        showVideo(feed.get(), new TextureView(feed.get()), feedCaption);
    }

    @After public void tearDown() {
        PictureInPicture.bringBack();
        ReflectionHelpers.setStaticField(PictureInPicture.class, "opened", new WeakReference<Activity>(null));
        ReflectionHelpers.setStaticField(PictureInPicture.class, "toggle", null);
        ReflectionHelpers.setStaticField(SessionPlaybackHold.class, "current", null);
        ReflectionHelpers.setStaticField(SessionPlaybackHold.class, "nativeForTests", null);
        setPaused(false);
        SettingsStatus.pictureInPictureEnabled = patched;
        Settings.PICTURE_IN_PICTURE.resetToDefault();
        feed.pause().stop().destroy();
        owner.pause().stop().destroy();
    }

    /** A cell like the feed's: the video, with a caption over it. */
    private static View showVideo(Activity activity, TextureView video, TextView caption) {
        FrameLayout content = new FrameLayout(activity);
        content.addView(video, new FrameLayout.LayoutParams(400, 700));
        content.addView(caption, new FrameLayout.LayoutParams(400, 100));
        activity.setContentView(content);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 800);
        return decor;
    }

    @Test public void offByDefault() {
        assertFalse(Settings.PICTURE_IN_PICTURE.defaultValue);
        assertFalse(PictureInPicture.enabled());
    }

    @Test public void onWhenTheSwitchIs() {
        Settings.PICTURE_IN_PICTURE.save(true);
        assertTrue(PictureInPicture.enabled());
    }

    @Test public void pausedLeavesPineDramaAsBefore() {
        Settings.PICTURE_IN_PICTURE.save(true);
        setPaused(true);
        assertFalse(PictureInPicture.enabled());
    }

    /** A switch saved on by an earlier bundle does nothing after a repatch without the patch. */
    @Test public void aSavedSwitchDoesNothingWithoutItsPatch() {
        Settings.PICTURE_IN_PICTURE.save(true);
        SettingsStatus.pictureInPictureEnabled = false;
        assertFalse(PictureInPicture.enabled());
    }

    /** A plain activity isn't a feed window, so leaving it opens nothing, switch on or off. */
    @Test public void leavingAnotherScreenOpensNothing() {
        Settings.PICTURE_IN_PICTURE.save(true);
        PictureInPicture.onUserLeaveHint(owner.get());
        assertFalse(owner.get().isInPictureInPictureMode());
        assertEquals(View.VISIBLE, caption.getVisibility());
    }

    /** Leaving the feed while its video plays opens the window, which shows only the video until it closes. */
    @Test public void leavingTheFeedWhileAVideoPlaysOpensTheWindow() throws Exception {
        Settings.PICTURE_IN_PICTURE.save(true);
        reportPlaying(true);
        MainActivity activity = feed.get();
        PictureInPicture.onUserLeaveHint(activity);
        assertTrue(activity.isInPictureInPictureMode());

        PictureInPicture.onModeChanged(activity, true);
        assertEquals(View.INVISIBLE, feedCaption.getVisibility());
        PictureInPicture.onModeChanged(activity, false);
        assertEquals(View.VISIBLE, feedCaption.getVisibility());
    }

    /** Leaving the feed on a paused video leaves PineDrama the way it always did. */
    @Test public void leavingTheFeedOnAPausedVideoOpensNothing() throws Exception {
        Settings.PICTURE_IN_PICTURE.save(true);
        reportPlaying(false);
        PictureInPicture.onUserLeaveHint(feed.get());
        assertFalse(feed.get().isInPictureInPictureMode());
    }

    @Test public void leavingTheFeedWithTheSwitchOffOpensNothing() throws Exception {
        reportPlaying(true);
        PictureInPicture.onUserLeaveHint(feed.get());
        assertFalse(feed.get().isInPictureInPictureMode());
    }

    /** A window this class didn't open, such as the one PineDrama's widget guide opens, is PineDrama's. */
    @Test public void aWindowPineDramaOpensItselfIsLeftAlone() {
        Settings.PICTURE_IN_PICTURE.save(true);
        PictureInPicture.onModeChanged(owner.get(), true);
        assertEquals(View.VISIBLE, caption.getVisibility());
        PictureInPicture.onModeChanged(owner.get(), false);
        assertEquals(View.VISIBLE, caption.getVisibility());
    }

    @Test public void onlyTheWindowsOwnButtonCanPauseOrPlay() {
        Activity activity = owner.get();
        RemoteAction button = PictureInPicture.actions(activity, true).get(0);
        Intent sent = Shadows.shadowOf(button.getActionIntent()).getSavedIntent();
        assertTrue(PictureInPicture.fromTheButton(sent));

        // Another app sending the action, before Android 13 let a receiver refuse it.
        Intent bare = new Intent(PictureInPicture.ACTION_TOGGLE).setPackage(activity.getPackageName());
        assertFalse(PictureInPicture.fromTheButton(bare));
        assertFalse(PictureInPicture.fromTheButton(new Intent(bare).putExtra(PictureInPicture.EXTRA_TOKEN, "guess")));
        assertFalse(PictureInPicture.fromTheButton(null));
    }

    /** The video's own shape, held inside what Android takes for a picture-in-picture window. */
    @Test public void theWindowTakesTheVideosShapeWithinAndroidsLimits() {
        assertEquals(new Rational(9, 16), PictureInPicture.shape(1080, 1920));
        assertSame(PictureInPicture.NARROWEST, PictureInPicture.shape(100, 1000));
        assertSame(PictureInPicture.WIDEST, PictureInPicture.shape(3000, 100));
        assertNull(PictureInPicture.shape(0, 1920));
    }

    @Test public void theWindowShowsOnlyTheVideoAndEverythingComesBack() {
        PictureInPicture.setAside(decor);
        assertEquals(View.VISIBLE, video.getVisibility());
        assertEquals(View.INVISIBLE, caption.getVisibility());
        PictureInPicture.bringBack();
        assertEquals(View.VISIBLE, caption.getVisibility());
    }

    /** A post with the id PineDrama's player reports, and the player's manager. Named as the dex names them. */
    public static final class Post {
        private final String aid;
        Post(String aid) { this.aid = aid; }
        public String getAid() { return aid; }
    }

    public static final class Manager {
        boolean playing;
        public boolean isPlaying() { return playing; }
    }

    /** The feed's player reports its video, playing or paused, the way the session playback bridge does. */
    private static void reportPlaying(boolean playing) throws Exception {
        Manager manager = new Manager();
        manager.playing = playing;
        Post post = new Post("7");
        Class<?> controls = Class.forName(SessionPlaybackHold.class.getName() + "$NativeControls");
        Object fake = Proxy.newProxyInstance(controls.getClassLoader(), new Class<?>[] {controls},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "currentAweme": return post;
                        case "manager": return manager;
                        case "pause": manager.playing = false; return null;
                        case "resume": manager.playing = true; return null;
                        case "hashCode": return System.identityHashCode(proxy);
                        case "equals": return proxy == args[0];
                        default: return "fake controls";
                    }
                });
        ReflectionHelpers.setStaticField(SessionPlaybackHold.class, "nativeForTests", fake);
        SessionPlaybackHold.onPlayerProgress(PLAYER, "7");
    }

    private static final Object PLAYER = new Object();

    private static void setPaused(boolean value) {
        ReflectionHelpers.callStaticMethod(Setting.class, "setPausedForProcess",
                ClassParameter.from(boolean.class, value));
    }
}
